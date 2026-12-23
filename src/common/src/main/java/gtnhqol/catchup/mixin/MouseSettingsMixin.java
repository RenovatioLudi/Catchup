package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.NewOptions;
import net.minecraft.client.OptionInstance;
//#if 1.20.1
import net.minecraft.client.gui.screens.MouseSettingsScreen;
//#else
import net.minecraft.client.gui.screens.options.MouseSettingsScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** "Invert Mouse X" before "Invert Mouse Y" in Mouse Settings. */
@Mixin(MouseSettingsScreen.class)
public abstract class MouseSettingsMixin {

    // two calls: with and without raw input
    //#if 1.20.1
    @ModifyArg(method = "init", at = @At(value = "INVOKE",
    //#else
    @ModifyArg(method = "addOptions", at = @At(value = "INVOKE",
    //#endif
            target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
    private OptionInstance<?>[] catchup$invertX(OptionInstance<?>[] list) {
        return NewOptions.mouse(list);
    }
}
