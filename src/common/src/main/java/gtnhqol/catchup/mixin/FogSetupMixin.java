package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.Fog;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogSetupMixin {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void catchup$fog(Camera camera, FogRenderer.FogMode mode, float distance, boolean foggy,
            float partialTick, CallbackInfo ci) {
        Fog.setup(camera, mode == FogRenderer.FogMode.FOG_TERRAIN, foggy, partialTick);
    }

    @Inject(method = "setupNoFog", at = @At("TAIL"))
    private static void catchup$none(CallbackInfo ci) {
        Fog.hazeStart = 0;
        Fog.hazeEnd = 0;
        Fog.edge = false;
    }
}
