package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The credits scroll over dirt: the menu background from the title screen, black after the End. */
@Mixin(WinScreen.class)
public abstract class MenuCreditsMixin {

    @WrapOperation(method = "renderBg", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V"))
    private void catchup$dirt(GuiGraphics graphics, ResourceLocation texture, int x, int y, int z, float u, float v,
            int w, int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (!NewMenus.on()) {
            original.call(graphics, texture, x, y, z, u, v, w, h, textureWidth, textureHeight);
        } else if (Minecraft.getInstance().level == null) {
            NewMenus.cover(graphics, w, h);
        } else {
            graphics.fill(0, 0, w, h, 0xFF000000);
        }
    }
}
