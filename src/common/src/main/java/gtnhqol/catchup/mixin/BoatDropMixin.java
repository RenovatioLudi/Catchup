package gtnhqol.catchup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.Catchup;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** And is still renamed when broken, as renamed minecarts already are. */
@Mixin(Boat.class)
public abstract class BoatDropMixin {

    @WrapOperation(method = "destroy", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/Boat;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemEntity catchup$named(Boat boat, ItemLike item, Operation<ItemEntity> original) {
        if (!Catchup.settings.vehicleNames || !boat.hasCustomName()) return original.call(boat, item);
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(boat.getCustomName());
        return boat.spawnAtLocation(stack);
    }
}
