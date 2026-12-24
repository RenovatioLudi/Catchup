package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Create New World draws its own dirt: the shade starts under the tabs, which sit on the background itself. */
@Mixin(CreateWorldScreen.class)
public abstract class MenuCreateWorldMixin {

    @WrapOperation(method = "renderDirtBackground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V"))
    private void catchup$dirt(GuiGraphics graphics, ResourceLocation texture, int x, int y, int z, float u, float v,
            int w, int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (!NewMenus.on()) {
            original.call(graphics, texture, x, y, z, u, v, w, h, textureWidth, textureHeight);
            return;
        }
        Screen self = (Screen) (Object) this;
        NewMenus.panoramaBehind(graphics, self.width, self.height);
        graphics.fill(0, 24, self.width, self.height, 0x40000000);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void catchup$footer(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int w,
            int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (NewMenus.on()) {
            NewMenus.footerLine(graphics, x, x + w, y);
        } else {
            original.call(graphics, texture, x, y, u, v, w, h, textureWidth, textureHeight);
        }
    }
}
