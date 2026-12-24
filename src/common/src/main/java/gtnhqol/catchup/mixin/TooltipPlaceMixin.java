package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.KeySlot;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import org.joml.Vector2i;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The keyboard-focused slot's tooltip goes below the slot, or above when there is no room, as in 26.4. */
@Mixin(DefaultTooltipPositioner.class)
public abstract class TooltipPlaceMixin {

    @Inject(method = "positionTooltip(IIIIII)Lorg/joml/Vector2ic;", at = @At("HEAD"), cancellable = true)
    private void catchup$belowSlot(int screenWidth, int screenHeight, int x, int y, int width, int height,
            CallbackInfoReturnable<Vector2ic> cir) {
        if (x != KeySlot.tooltipX || y != KeySlot.tooltipY || KeySlot.focused() == null) return;
        int left = x + 3;
        int top = y + 18 + 4;
        if (top + height + 3 > screenHeight) top = y - height - 4;
        if (left + width > screenWidth) left = Math.max(x + 18 - width - 3, 4);
        cir.setReturnValue(new Vector2i(left, top));
    }
}
