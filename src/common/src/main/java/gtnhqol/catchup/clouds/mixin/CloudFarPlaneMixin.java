package gtnhqol.catchup.clouds.mixin;

import gtnhqol.catchup.clouds.FarClouds;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The far plane has to lie beyond the clouds, or they are cut off at four times the render distance. */
@Mixin(GameRenderer.class)
public abstract class CloudFarPlaneMixin {

    @Inject(method = "getDepthFar", at = @At("RETURN"), cancellable = true)
    private void catchup$farClouds(CallbackInfoReturnable<Float> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !FarClouds.active()) return;
        if (minecraft.options.getCloudsType() == CloudStatus.OFF) return;
        if (Float.isNaN(minecraft.level.effects().getCloudHeight())) return;
        cir.setReturnValue(Math.max(cir.getReturnValueF(), FarClouds.reach()));
    }
}
