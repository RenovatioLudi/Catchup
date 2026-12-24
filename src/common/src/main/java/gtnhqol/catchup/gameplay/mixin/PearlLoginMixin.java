package gtnhqol.catchup.gameplay.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import gtnhqol.catchup.gameplay.PearlCarrier;
import gtnhqol.catchup.gameplay.Pearls;
import java.util.List;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PearlLoginMixin {

    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void catchup$restorePearls(CallbackInfo ci,
            @Local(argsOnly = true) ServerPlayer player) {
        ListTag pearls = ((PearlCarrier) player).catchup$takePearls();
        if (pearls != null) Pearls.restore(player, pearls);
    }

    @Inject(method = "remove", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/server/players/PlayerList;save(Lnet/minecraft/server/level/ServerPlayer;)V"))
    private void catchup$takePearlsAlong(ServerPlayer player, CallbackInfo ci) {
        Pearls.leave(player);
    }

    /** A stopping server may not get to {@code remove} for everyone before the chunks are saved. */
    @Inject(method = "removeAll", at = @At("HEAD"))
    private void catchup$takeAllPearlsAlong(CallbackInfo ci) {
        for (ServerPlayer player : List.copyOf(((PlayerList) (Object) this).getPlayers())) Pearls.leave(player);
    }
}
