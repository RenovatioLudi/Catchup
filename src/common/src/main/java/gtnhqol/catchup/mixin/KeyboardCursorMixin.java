package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.KeyButton;
import gtnhqol.catchup.client.KeySlot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Watches for the mouse taking over from the keyboard, and draws the screen as if the cursor were on the focused
 * picture button, so the screen's own hover look and tooltip show where the keyboard is.
 */
@Mixin(Screen.class)
public abstract class KeyboardCursorMixin {

    //#if <=1.21.1
    @ModifyVariable(method = "renderWithTooltip", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    //#else
    @ModifyVariable(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    //#endif
    private int catchup$cursorX(int mouseX) {
        if (!((Object) this instanceof AbstractContainerScreen<?>)) return mouseX;
        KeySlot.watchMouse((Screen) (Object) this);
        KeyButton button = KeyButton.focused();
        return button == null ? mouseX : button.getRectangle().left() + button.getRectangle().width() / 2;
    }

    //#if <=1.21.1
    @ModifyVariable(method = "renderWithTooltip", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    //#else
    @ModifyVariable(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    //#endif
    private int catchup$cursorY(int mouseY) {
        if (!((Object) this instanceof AbstractContainerScreen<?>)) return mouseY;
        KeyButton button = KeyButton.focused();
        return button == null ? mouseY : button.getRectangle().top() + button.getRectangle().height() / 2;
    }
}
