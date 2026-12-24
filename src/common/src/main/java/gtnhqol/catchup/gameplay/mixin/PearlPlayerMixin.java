package gtnhqol.catchup.gameplay.mixin;

import gtnhqol.catchup.gameplay.PearlCarrier;
import gtnhqol.catchup.gameplay.Pearls;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class PearlPlayerMixin implements PearlCarrier {

    @Unique
    private ListTag catchup$pearls;

    @Unique
    private final ListTag catchup$departed = new ListTag();

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void catchup$savePearls(CompoundTag data, CallbackInfo ci) {
        Pearls.save((ServerPlayer) (Object) this, data);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void catchup$readPearls(CompoundTag data, CallbackInfo ci) {
        catchup$pearls = Pearls.read(data);
    }

    @Override
    public ListTag catchup$takePearls() {
        ListTag pearls = catchup$pearls;
        catchup$pearls = null;
        return pearls;
    }

    @Override
    public ListTag catchup$departed() {
        return catchup$departed;
    }
}
