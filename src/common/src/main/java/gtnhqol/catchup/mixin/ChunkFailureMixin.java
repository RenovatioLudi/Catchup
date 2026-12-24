package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.DiskSpace;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A chunk that could not be saved or loaded may mean the disk is full. */
@Mixin(ChunkMap.class)
public abstract class ChunkFailureMixin {

    @Inject(method = "save", at = @At(value = "INVOKE", remap = false,
            target = "Lorg/slf4j/Logger;error(Ljava/lang/String;[Ljava/lang/Object;)V"))
    private void catchup$saveFailed(CallbackInfoReturnable<Boolean> cir) {
        if (Minecraft.getInstance().hasSingleplayerServer()) DiskSpace.warnIfLow();
    }

    @Inject(method = "handleChunkLoadFailure", at = @At("HEAD"))
    private void catchup$loadFailed(CallbackInfoReturnable<?> cir) {
        if (Minecraft.getInstance().hasSingleplayerServer()) DiskSpace.warnIfLow();
    }
}
