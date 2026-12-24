package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A renamed minecart or boat shows its name while looked at, as mobs do. */
@Mixin(EntityRenderer.class)
public abstract class NameTagMixin {

    @Shadow @Final protected EntityRenderDispatcher entityRenderDispatcher;

    @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true)
    private void catchup$lookedAt(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && Catchup.settings.vehicleNames && !(entity instanceof LivingEntity)
                && entity.hasCustomName() && entity == entityRenderDispatcher.crosshairPickEntity) {
            cir.setReturnValue(true);
        }
    }
}
