package gtnhqol.catchup.menus.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The row of tabs: no black bar, and the line under it stops at the buttons. */
@Mixin(TabNavigationBar.class)
public abstract class MenuTabsMixin {

    @Shadow @Final private ImmutableList<TabButton> tabButtons;

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private void catchup$bar(GuiGraphics graphics, int left, int top, int right, int bottom, int color,
            Operation<Void> original) {
        if (!NewMenus.on()) original.call(graphics, left, top, right, bottom, color);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    private void catchup$line(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int w,
            int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (!NewMenus.on() || tabButtons.isEmpty()) {
            original.call(graphics, texture, x, y, u, v, w, h, textureWidth, textureHeight);
            return;
        }
        NewMenus.headerLine(graphics, 0, tabButtons.get(0).getX(), y);
        TabButton last = tabButtons.get(tabButtons.size() - 1);
        NewMenus.headerLine(graphics, last.getX() + last.getWidth(), w, y);
    }
}
