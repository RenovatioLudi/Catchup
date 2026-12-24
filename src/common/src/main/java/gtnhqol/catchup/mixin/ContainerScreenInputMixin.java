package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.Keys;
import gtnhqol.catchup.client.TradeRepeat;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//#if >1.21.1
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The repeat key on the trading screen. */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenInputMixin {

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //#if <=1.21.1
    private void catchup$key(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof TradeRepeat screen && Keys.repeatOn() && Keys.repeat().matches(key, scanCode)
    //#else
    private void catchup$key(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof TradeRepeat screen && Keys.repeatOn() && Keys.repeat().matches(event)
    //#endif
                && screen.catchup$repeatTrade()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    //#if <=1.21.1
    private void catchup$button(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof TradeRepeat screen && Keys.repeatOn() && Keys.repeat().matchesMouse(button)
    //#else
    private void catchup$button(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof TradeRepeat screen && Keys.repeatOn() && Keys.repeat().matchesMouse(event)
    //#endif
                && screen.catchup$repeatTrade()) {
            cir.setReturnValue(true);
        }
    }
}
