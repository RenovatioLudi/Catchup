package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.ChatDrafts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Waking up: a line being typed carries on in a normal chat screen; one only restored stays kept. */
@Mixin(InBedChatScreen.class)
public abstract class InBedChatScreenMixin {

    @Inject(method = "onPlayerWokeUp", at = @At("HEAD"), cancellable = true)
    private void catchup$wake(CallbackInfo ci) {
        if (!Catchup.settings.chatDrafts) return;
        ChatDrafts.Screen chat = (ChatDrafts.Screen) this;
        if (chat.catchup$isDraft()) {
            chat.catchup$closedForPlayer();
            Minecraft.getInstance().setScreen(null);
            ci.cancel();
        } else {
            // the line, if any, moves to the new screen, so this one keeps nothing
            chat.catchup$done();
        }
    }
}
