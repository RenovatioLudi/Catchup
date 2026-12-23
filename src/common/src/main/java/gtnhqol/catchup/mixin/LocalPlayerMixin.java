package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The window for a double tap of forward: the first 7 in aiStep (the second is for flying). */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @ModifyConstant(method = "aiStep", constant = @Constant(intValue = 7, ordinal = 0))
    private int catchup$sprintWindow(int vanilla) {
        return Catchup.settings.sprintWindowOption ? Catchup.settings.sprintWindow : vanilla;
    }
}
