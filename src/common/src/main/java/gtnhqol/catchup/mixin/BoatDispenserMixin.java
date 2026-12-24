package gtnhqol.catchup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.catchup.Catchup;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A dispenser places a renamed boat with its name too. */
@Mixin(BoatDispenseItemBehavior.class)
public abstract class BoatDispenserMixin {

    @WrapOperation(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean catchup$name(Level level, Entity boat, Operation<Boolean> original,
            @Local(argsOnly = true) ItemStack stack) {
        if (Catchup.settings.vehicleNames && stack.hasCustomHoverName()) boat.setCustomName(stack.getHoverName());
        return original.call(level, boat);
    }
}
