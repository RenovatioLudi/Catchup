package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.NewOptions;
import net.minecraft.client.OptionInstance;
//#if 1.20.1
import net.minecraft.client.gui.screens.VideoSettingsScreen;
//#else
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** "Cloud Distance" after "Clouds" in Video Settings. */
@Mixin(VideoSettingsScreen.class)
public abstract class VideoSettingsMixin {

    //#if 1.20.1
    @ModifyArg(method = "init", at = @At(value = "INVOKE",
    //#else
    @ModifyArg(method = "addOptions", at = @At(value = "INVOKE",
    //#endif
            target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
    private OptionInstance<?>[] catchup$cloudDistance(OptionInstance<?>[] list) {
        return NewOptions.video(list);
    }
}
