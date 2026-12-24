package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.KeySlot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
//#if >1.21.1
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The name box keeps every key to itself; Tab, up and down, and keys on a slot, leave it as in 26.4. */
@Mixin(AnvilScreen.class)
public abstract class AnvilKeysMixin extends AbstractContainerScreen<AnvilMenu> {

    protected AnvilKeysMixin(AnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //#if <=1.21.1
    private void catchup$leave(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        boolean escape = key == 256;
        boolean leaving = key == 258 || key == 264 || key == 265;
    //#else
    private void catchup$leave(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        boolean escape = event.isEscape();
        boolean leaving = event.isCycleFocus() || event.isUp() || event.isDown();
    //#endif
        if (!Catchup.settings.keyboardInventory || escape || !leaving && KeySlot.focused() == null) return;
        //#if <=1.21.1
        cir.setReturnValue(super.keyPressed(key, scanCode, modifiers));
        //#else
        cir.setReturnValue(super.keyPressed(event));
        //#endif
    }
}
