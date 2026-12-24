package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.worldselection.ExperimentsScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Experiments has a dirt panel of its own: drawn as a list area here. */
@Mixin(ExperimentsScreen.class)
public abstract class MenuExperimentsMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void catchup$panel(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int w,
            int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (NewMenus.on()) {
            NewMenus.listShade(graphics, x, y, x + w, y + h);
            NewMenus.headerLine(graphics, x, x + w, y - 2);
            NewMenus.footerLine(graphics, x, x + w, y + h);
        } else {
            original.call(graphics, texture, x, y, u, v, w, h, textureWidth, textureHeight);
        }
    }
}
