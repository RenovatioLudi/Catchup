package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Invert Mouse X: turns the horizontal look around as it is handed to the player. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @ModifyArg(method = "turnPlayer", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private double catchup$invertX(double x) {
        return Catchup.settings.invertMouseXOption && Catchup.settings.invertMouseX ? -x : x;
    }
}
