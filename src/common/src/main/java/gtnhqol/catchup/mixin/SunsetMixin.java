package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sunrise and sunset colours dim in rain and thunder (1.21.11). */
@Mixin(DimensionSpecialEffects.class)
public abstract class SunsetMixin {

    @Inject(method = "getSunriseColor", at = @At("RETURN"))
    private void catchup$weather(float timeOfDay, float partialTicks, CallbackInfoReturnable<float[]> cir) {
        float[] color = cir.getReturnValue();
        ClientLevel level = Minecraft.getInstance().level;
        if (color == null || level == null || !Catchup.settings.rainSunset) return;
        float thunder = level.getThunderLevel(partialTicks);
        float rain = Math.max(0F, level.getRainLevel(partialTicks) - thunder);
        color[0] *= (1F - 0.5F * rain) * (1F - 0.75F * thunder);
        color[1] *= (1F - 0.5F * rain) * (1F - 0.75F * thunder);
        color[2] *= (1F - 0.4F * rain) * (1F - 0.7F * thunder);
    }
}
