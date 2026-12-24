package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.ChatDrafts;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps the half-typed line when something other than the player closes chat. */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin implements ChatDrafts.Screen {

    @Shadow protected EditBox input;
    @Shadow private String initial;

    @Unique private boolean catchup$draft;
    @Unique private boolean catchup$onPurpose;
    @Unique private boolean catchup$sent;
    @Unique private boolean catchup$draftBeforeResize;

    @Override
    public void catchup$done() {
        catchup$sent = true;
    }

    @Override
    public void catchup$closedForPlayer() {
        catchup$onPurpose = false;
    }

    @Override
    public void catchup$restore(String text) {
        initial = text;
        catchup$draft = true;
    }

    @Override
    public boolean catchup$isDraft() {
        return catchup$draft;
    }

    // the screen calls this for Esc and Backspace only after the command suggestions have passed on the key
    @Inject(method = "keyPressed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(III)Z"), cancellable = true)
    private void catchup$keys(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (key == 256) catchup$onPurpose = true;
        if (catchup$draft && key == 259) {
            input.setValue("");
            catchup$draft = false;
            cir.setReturnValue(true);
        }
    }

    // at the method itself: the bed screen sends from its own key handling
    @Inject(method = "handleChatInput", at = @At("HEAD"))
    //#if 1.20.1
    private void catchup$send(String line, boolean remember, CallbackInfoReturnable<Boolean> cir) {
    //#else
    private void catchup$send(String line, boolean remember, CallbackInfo ci) {
    //#endif
        catchup$sent = true;
    }

    @Inject(method = "onEdited", at = @At("HEAD"))
    private void catchup$edited(String text, CallbackInfo ci) {
        catchup$draft = false;
        // a screen that stays open after sending starts a new line
        catchup$sent = false;
    }

    // resizing the window writes the line back into the box, which is not the player editing it
    @Inject(method = "resize", at = @At("HEAD"))
    private void catchup$beforeResize(CallbackInfo ci) {
        catchup$draftBeforeResize = catchup$draft;
    }

    @Inject(method = "resize", at = @At("TAIL"))
    private void catchup$afterResize(CallbackInfo ci) {
        catchup$draft = catchup$draftBeforeResize;
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void catchup$keep(CallbackInfo ci) {
        if (!Catchup.settings.chatDrafts || input == null) return;
        String text = input.getValue();
        boolean discard = catchup$sent || (catchup$onPurpose && !Catchup.settings.saveChatDrafts);
        if (discard || text.isBlank()) {
            ChatDrafts.discard();
        } else if (!catchup$draft) {
            ChatDrafts.save(text);
        }
        // a screen that comes back (after a link prompt) starts over
        catchup$onPurpose = false;
        catchup$sent = false;
    }
}
