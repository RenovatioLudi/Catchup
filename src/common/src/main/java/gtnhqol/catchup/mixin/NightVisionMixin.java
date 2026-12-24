package gtnhqol.catchup.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.catchup.Catchup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.effect.MobEffects;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Night vision as in 26.1: dark places are lifted to a gray, not every colour to full brightness. The game asks for a
 * colour's brightest part just before doing its own, and skips that when the answer is 1.
 */
@Mixin(LightTexture.class)
public abstract class NightVisionMixin {

    @Shadow @Final private Minecraft minecraft;

    @ModifyExpressionValue(method = "updateLightTexture",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", ordinal = 1))
    private float catchup$gray(float brightest, @Local(argsOnly = true) float partialTicks,
            @Local(ordinal = 1) Vector3f color) {
        LocalPlayer player = minecraft.player;
        if (!Catchup.settings.nightVisionLight || player == null || minecraft.level == null) return brightest;
        float strength = player.hasEffect(MobEffects.NIGHT_VISION)
                ? GameRenderer.getNightVisionScale(player, partialTicks)
                : player.getWaterVision();
        // 0.6 gray, less the little the older game already adds everywhere
        float gray = Math.max(0F, 0.6F * strength - 0.03F);
        color.add(gray, gray, gray);
        if (minecraft.level.effects().forceBrightLightmap()) {
            color.set(Math.min(1F, color.x()), Math.min(1F, color.y()), Math.min(1F, color.z()));
        }
        return 1F;
    }
}
