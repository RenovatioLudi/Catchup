package gtnhqol.catchup.gameplay.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.gameplay.Pearls;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEnderpearl.class)
public abstract class EnderPearlMixin {

    @Unique
    private int catchup$ticketTicks;

    @Unique
    private long catchup$ticketChunk;

    @Inject(method = "tick", at = @At("TAIL"))
    private void catchup$keepLoaded(CallbackInfo ci) {
        ThrownEnderpearl pearl = (ThrownEnderpearl) (Object) this;
        if (!Catchup.settings.pearlChunks || pearl.isRemoved() || !(pearl.level() instanceof ServerLevel level)) return;
        ChunkPos chunk = new ChunkPos(pearl.blockPosition());
        if (--catchup$ticketTicks > 0 && catchup$ticketChunk == chunk.toLong()) return;
        if (Pearls.owner(pearl) == null) return;
        Pearls.load(level, chunk);
        catchup$ticketChunk = chunk.toLong();
        catchup$ticketTicks = Pearls.TICKET_TICKS - 1;
    }
}
