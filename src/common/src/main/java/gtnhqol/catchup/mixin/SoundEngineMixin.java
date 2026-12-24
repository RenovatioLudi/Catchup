package gtnhqol.catchup.mixin;

import com.google.common.collect.Multimap;
import com.mojang.blaze3d.audio.Channel;
import gtnhqol.catchup.Catchup;
import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pausing leaves the music playing. */
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

    @Shadow private boolean loaded;
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;
    @Shadow @Final private Multimap<SoundSource, SoundInstance> instanceBySource;
    @Shadow @Final private Map<SoundInstance, Integer> soundDeleteTime;

    @Inject(method = "pause", at = @At("HEAD"), cancellable = true)
    private void catchup$keepMusic(CallbackInfo ci) {
        if (!Catchup.settings.musicWhilePaused) return;
        if (loaded) {
            instanceToChannel.forEach((sound, handle) -> {
                if (sound.getSource() != SoundSource.MUSIC) handle.execute(Channel::pause);
            });
        }
        ci.cancel();
    }

    /** A paused game doesn't drop finished sounds, so a track that ends would still count as playing. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void catchup$dropEndedMusic(boolean paused, CallbackInfo ci) {
        if (!paused || !Catchup.settings.musicWhilePaused) return;
        instanceToChannel.entrySet().removeIf(entry -> {
            SoundInstance sound = entry.getKey();
            if (sound.getSource() != SoundSource.MUSIC || !entry.getValue().isStopped()) return false;
            soundDeleteTime.remove(sound);
            instanceBySource.remove(SoundSource.MUSIC, sound);
            return true;
        });
    }
}
