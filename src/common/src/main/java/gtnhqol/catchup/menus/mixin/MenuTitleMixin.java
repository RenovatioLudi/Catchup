package gtnhqol.catchup.menus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The title screen turns the same panorama as the menus. */
@Mixin(TitleScreen.class)
public abstract class MenuTitleMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/PanoramaRenderer;render(FF)V"))
    private void catchup$panorama(PanoramaRenderer own, float delta, float alpha, Operation<Void> original) {
        if (NewMenus.on()) {
            NewMenus.panorama(delta, alpha);
        } else {
            original.call(own, delta, alpha);
        }
    }
}
