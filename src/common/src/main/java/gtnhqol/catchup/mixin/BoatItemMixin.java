package gtnhqol.catchup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.catchup.Catchup;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A renamed boat keeps its name when it is placed. */
@Mixin(BoatItem.class)
public abstract class BoatItemMixin {

    @WrapOperation(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean catchup$name(Level level, Entity boat, Operation<Boolean> original,
            @Local ItemStack stack) {
        if (Catchup.settings.vehicleNames && stack.hasCustomHoverName()) boat.setCustomName(stack.getHoverName());
        return original.call(level, boat);
    }
}
