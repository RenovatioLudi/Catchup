package gtnhqol.catchup.menus.mixin;

import gtnhqol.catchup.menus.NewMenus;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While resources load, the screen behind is drawn by the overlay: each of its frames is a frame here too. */
@Mixin(LoadingOverlay.class)
public abstract class MenuOverlayMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void catchup$frame(CallbackInfo ci) {
        NewMenus.newFrame();
    }
}
