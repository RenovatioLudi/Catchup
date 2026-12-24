package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The background every menu asks for. Calls are wrapped, not replaced, and the priority is below the default so that
 * these wraps sit inside other mods': a mod that leaves the background out (Offscreen, in its windows) still can.
 */
@Mixin(value = Screen.class, priority = 900)
public abstract class MenuScreenMixin {

    @Shadow public int width;
    @Shadow public int height;

    @Inject(method = "renderWithTooltip", at = @At("HEAD"))
    private void catchup$frame(CallbackInfo ci) {
        NewMenus.newFrame();
    }

    @Inject(method = "renderBackground", at = @At("HEAD"))
    private void catchup$asked(CallbackInfo ci) {
        NewMenus.asked((Screen) (Object) this);
    }

    // over the world, in place of the gray gradient
    @WrapOperation(method = "renderBackground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V"))
    private void catchup$overWorld(GuiGraphics graphics, int left, int top, int right, int bottom, int from, int to,
            Operation<Void> original) {
        if (NewMenus.on() && (Object) this instanceof DeathScreen.TitleConfirmScreen) {
            // "Are you sure you want to quit?" after dying stays on the red of the death screen
            graphics.fillGradient(0, 0, width, height, 0x60500000, 0xA0803030);
        } else if (NewMenus.on() && !NewMenus.keepsGradient((Screen) (Object) this)) {
            NewMenus.overWorld(graphics, width, height);
        } else {
            original.call(graphics, left, top, right, bottom, from, to);
        }
    }

    // in place of the dirt
    @WrapOperation(method = "renderDirtBackground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V"))
    private void catchup$dirt(GuiGraphics graphics, ResourceLocation texture, int x, int y, int z, float u, float v,
            int w, int h, int textureWidth, int textureHeight, Operation<Void> original) {
        if (!NewMenus.on()) {
            original.call(graphics, texture, x, y, z, u, v, w, h, textureWidth, textureHeight);
        } else if (Minecraft.getInstance().level != null && !((Object) this instanceof ReceivingLevelScreen)
                && !((Object) this instanceof GenericDirtMessageScreen)) {
            NewMenus.overWorld(graphics, width, height);
        } else {
            NewMenus.cover(graphics, width, height);
        }
    }
}
