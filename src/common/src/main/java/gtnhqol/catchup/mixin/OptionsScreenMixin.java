package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.WorldOptionsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
//#if 1.20.1
import net.minecraft.client.gui.screens.OptionsScreen;
//#else
import net.minecraft.client.gui.screens.options.OptionsScreen;
//#endif
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In a world the player hosts with commands allowed, "World Options..." stands where the difficulty button was. */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin {

    @Inject(method = "createOnlineButton", at = @At("HEAD"), cancellable = true)
    private void catchup$worldOptions(CallbackInfoReturnable<LayoutElement> cir) {
        if (!Catchup.settings.gameRules || !WorldOptionsScreen.allowed()) return;
        OptionsScreen self = (OptionsScreen) (Object) this;
        cir.setReturnValue(Button.builder(Component.translatable("catchup.worldOptions.button"),
                button -> Minecraft.getInstance().setScreen(new WorldOptionsScreen(self))).width(150).build());
    }
}
