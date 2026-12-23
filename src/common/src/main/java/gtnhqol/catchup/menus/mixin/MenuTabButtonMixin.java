package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The newer look of a tab button. */
@Mixin(TabButton.class)
public abstract class MenuTabButtonMixin {

    @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitNineSliced(Lnet/minecraft/resources/ResourceLocation;IIIIIIIIIIII)V"))
    private void catchup$tab(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height,
            int left, int top, int right, int bottom, int uWidth, int vHeight, int u, int v,
            Operation<Void> original) {
        if (!NewMenus.on()) {
            original.call(graphics, texture, x, y, width, height, left, top, right, bottom, uWidth, vHeight, u, v);
            return;
        }
        TabButton self = (TabButton) (Object) this;
        NewMenus.tab(graphics, x, y, width, height, self.isSelected(), self.isHoveredOrFocused());
    }
}
