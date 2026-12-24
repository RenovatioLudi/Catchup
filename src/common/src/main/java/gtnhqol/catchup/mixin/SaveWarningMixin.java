package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.DiskSpace;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** After the world was saved onto a nearly full disk. */
@Mixin(MinecraftServer.class)
public abstract class SaveWarningMixin {

    @Inject(method = "saveEverything", at = @At("RETURN"))
    private void catchup$warn(boolean suppressLog, boolean flush, boolean forced,
            CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof IntegratedServer) DiskSpace.warnIfLow();
    }
}
