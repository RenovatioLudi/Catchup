package gtnhqol.catchup.mixin;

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
}
