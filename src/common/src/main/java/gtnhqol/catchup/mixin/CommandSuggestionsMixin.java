package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.ChatDrafts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A restored line is gray and italic until it is edited. */
@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {

    @Shadow @Final Screen screen;

    @Inject(method = "formatChat", at = @At("HEAD"), cancellable = true)
    private void catchup$draft(String text, int offset, CallbackInfoReturnable<FormattedCharSequence> cir) {
        if (screen instanceof ChatDrafts.Screen chat && chat.catchup$isDraft()) {
            cir.setReturnValue(FormattedCharSequence.forward(text,
                    Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true)));
        }
    }
}
