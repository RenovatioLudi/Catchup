package gtnhqol.catchup.gameplay.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sneaking onto slime takes no fall damage (1.21.2). */
@Mixin(SlimeBlock.class)
public abstract class SlimeBlockMixin {

    @Inject(method = "fallOn", at = @At("HEAD"), cancellable = true)
    private void catchup$softLanding(Level level, BlockState state, BlockPos pos, Entity entity, float distance,
            CallbackInfo ci) {
        if (Catchup.settings.slimeSneak && entity.isSuppressingBounce()) ci.cancel();
    }
}
