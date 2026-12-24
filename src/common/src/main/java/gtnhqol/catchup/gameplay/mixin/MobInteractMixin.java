package gtnhqol.catchup.gameplay.mixin;

import gtnhqol.catchup.gameplay.Leads;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ahead of the game's own handling, in the order 1.21.6 has: tying, cutting, shearing off, then the rest. */
@Mixin(Mob.class)
public abstract class MobInteractMixin {

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void catchup$leads(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = Leads.interact((Mob) (Object) this, player, hand);
        if (result != null) cir.setReturnValue(result);
    }
}
