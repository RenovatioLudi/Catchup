package gtnhqol.catchup.menus.mixin;

import gtnhqol.catchup.client.NewOptions;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** "Menu Background Blur" under Accessibility Settings. */
@Mixin(SimpleOptionsSubScreen.class)
public abstract class MenuAccessibilityMixin {

    @ModifyArg(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
    private OptionInstance<?>[] catchup$blurSlider(OptionInstance<?>[] list) {
        if (!((Object) this instanceof AccessibilityOptionsScreen)) return list;
        return NewOptions.accessibility(list);
    }
}
