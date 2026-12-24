package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.KeySlot;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
//#if >1.21.1
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The creative screen: its search box lets the keyboard leave, and the arrows scroll the item grid. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeKeysMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow private EditBox searchBox;
    @Shadow private float scrollOffs;

    @Shadow public abstract boolean isInventoryOpen();

    protected CreativeKeysMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //#if <=1.21.1
    private void catchup$keys(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        boolean escape = key == 256;
        boolean down = key == 264;
        boolean up = key == 265;
        boolean tab = key == 258;
    //#else
    private void catchup$keys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        boolean escape = event.isEscape();
        boolean down = event.isDown();
        boolean up = event.isUp();
        boolean tab = event.isCycleFocus();
    //#endif
        if (!Catchup.settings.keyboardInventory || escape) return;
        Slot slot = KeySlot.focused();
        // the grid is the first 45 slots of every tab but the inventory's
        if (slot != null && !isInventoryOpen() && slot.index < 45 && !(slot.container instanceof Inventory)) {
            int row = slot.getContainerSlot() / 9;
            if (down && row >= 3 || up && row < 2) {
                float before = scrollOffs;
                //#if 1.20.1
                mouseScrolled(0, 0, down ? -1 : 1);
                //#else
                mouseScrolled(0, 0, 0, down ? -1 : 1);
                //#endif
                if (scrollOffs != before) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
        if (searchBox.isVisible() && (slot != null || down || up || tab)) {
            //#if <=1.21.1
            cir.setReturnValue(super.keyPressed(key, scanCode, modifiers));
            //#else
            cir.setReturnValue(super.keyPressed(event));
            //#endif
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    //#if <=1.21.1
    private void catchup$typed(char character, int modifiers, CallbackInfoReturnable<Boolean> cir) {
    //#else
    private void catchup$typed(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
    //#endif
        if (KeySlot.focused() != null) cir.setReturnValue(false);
    }
}
