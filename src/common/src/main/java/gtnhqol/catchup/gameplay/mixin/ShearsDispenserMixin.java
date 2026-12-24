package gtnhqol.catchup.gameplay.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.gameplay.Leads;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A dispenser with shears cuts the leads of what stands in front of it. */
@Mixin(ShearsDispenseItemBehavior.class)
public abstract class ShearsDispenserMixin {

    @Inject(method = "tryShearLivingEntity", at = @At("HEAD"), cancellable = true)
    private static void catchup$cut(CallbackInfoReturnable<Boolean> cir,
            // NeoForge gives the method a third argument, so these two are picked out by type
            @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos) {
        if (!Catchup.settings.shearsCut) return;
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
            if (Leads.cut(entity, null)) {
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
