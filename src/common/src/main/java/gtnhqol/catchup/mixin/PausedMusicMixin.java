package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The next track can start while the game is paused, as the music now plays on. */
@Mixin(Minecraft.class)
public abstract class PausedMusicMixin {

    @Shadow private volatile boolean pause;
    @Shadow @Final private MusicManager musicManager;

    @Inject(method = "tick", at = @At("TAIL"))
    private void catchup$music(CallbackInfo ci) {
        if (pause && Catchup.settings.musicWhilePaused) musicManager.tick();
    }
}
