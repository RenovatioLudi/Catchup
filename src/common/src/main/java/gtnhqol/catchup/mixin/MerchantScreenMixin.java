package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.TradeRepeat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers that a trade was clicked, so that the repeat key can select it again. */
@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin implements TradeRepeat {

    @Unique private boolean catchup$picked;

    @Shadow private void postButtonClick() {
        throw new AssertionError();
    }

    @Inject(method = "postButtonClick", at = @At("HEAD"))
    private void catchup$remember(CallbackInfo ci) {
        catchup$picked = true;
    }

    @Override
    public boolean catchup$repeatTrade() {
        if (!catchup$picked) return false;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        postButtonClick();
        return true;
    }
}
