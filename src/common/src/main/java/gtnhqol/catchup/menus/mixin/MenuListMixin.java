package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lists: a shade and two thin lines where 1.20.1 has darker dirt, dirt bands above and below, and edge shadows. */
@Mixin(AbstractSelectionList.class)
public abstract class MenuListMixin {

    @Shadow protected int x0;
    @Shadow protected int x1;
    @Shadow protected int y0;
    @Shadow protected int y1;

    @Inject(method = "render", at = @At("HEAD"))
    private void catchup$background(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
            CallbackInfo ci) {
        if (NewMenus.on()) NewMenus.ensureBackground(graphics);
    }

    // the list's own dirt
    @WrapOperation(method = "render", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void catchup$body(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int w,
            int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (NewMenus.listsChange()) {
            NewMenus.listShade(graphics, x0, y0, x1, y1);
        } else {
            original.call(graphics, texture, x, y, u, v, w, h, textureWidth, textureHeight);
        }
    }

    // the band above
    @WrapOperation(method = "render", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void catchup$above(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int w,
            int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (NewMenus.listsChange()) {
            NewMenus.headerLine(graphics, x0, x1, y0 - 2);
        } else {
            original.call(graphics, texture, x, y, u, v, w, h, textureWidth, textureHeight);
        }
    }

    // the band below
    @WrapOperation(method = "render", at = @At(value = "INVOKE", ordinal = 2,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void catchup$below(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int w,
            int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (NewMenus.listsChange()) {
            NewMenus.footerLine(graphics, x0, x1, y1);
        } else {
            original.call(graphics, texture, x, y, u, v, w, h, textureWidth, textureHeight);
        }
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(Lnet/minecraft/client/renderer/RenderType;IIIIIII)V"))
    private void catchup$edges(GuiGraphics graphics, RenderType type, int left, int top, int right, int bottom,
            int from, int to, int z, Operation<Void> original) {
        if (!NewMenus.listsChange()) original.call(graphics, type, left, top, right, bottom, from, to, z);
    }
}
