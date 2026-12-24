package gtnhqol.catchup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.Catchup;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** "Hide Splash Texts". */
@Mixin(TitleScreen.class)
public abstract class SplashMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/SplashRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/client/gui/Font;I)V"))
    private void catchup$splash(SplashRenderer splash, GuiGraphics graphics, int width, Font font, int alpha,
            Operation<Void> original) {
        if (Catchup.settings.hideSplashOption && Catchup.settings.hideSplashTexts) return;
        original.call(splash, graphics, width, font, alpha);
    }
}
