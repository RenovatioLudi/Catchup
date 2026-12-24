package gtnhqol.catchup.gameplay.mixin;

import gtnhqol.catchup.gameplay.Leads;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#if 1.21.1
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
//#endif

/**
 * What isn't a mob but has leads: a fence knot, a player who is leading, and on 1.21.1 a boat. A chest boat doesn't
 * pass a sneaking click on, so it is named here too.
 */
@Mixin({LeashFenceKnotEntity.class, ChestBoat.class, Entity.class})
public abstract class HolderInteractMixin {

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void catchup$leads(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Entity target = (Entity) (Object) this;
        boolean holds = target instanceof LeashFenceKnotEntity || target instanceof Player;
        //#if 1.21.1
        holds |= target instanceof Leashable && !(target instanceof Mob);
        //#endif
        if (!holds) return;
        InteractionResult result = Leads.interact(target, player, hand);
        if (result != null) cir.setReturnValue(result);
    }
}
