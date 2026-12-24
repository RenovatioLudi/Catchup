package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.Keys;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.20.1's inventory and crafting table give keys to the focused button only, so after clicking the recipe book's
 * button Space would press it again. Newer versions offer the key to the book first.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenKeysMixin {

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void catchup$recipeKeys(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        // Space, Enter, keypad Enter
        boolean repeat = Keys.repeatOn() && Keys.repeat().matches(key, scanCode);
        if ((key != 32 && key != 257 && key != 335 && !repeat)
                || !(self instanceof InventoryScreen || self instanceof CraftingScreen)) {
            return;
        }
        RecipeBookComponent book = ((RecipeUpdateListener) self).getRecipeBookComponent();
        // a focused book gets the key from the game itself
        if (((AbstractContainerScreen<?>) self).getFocused() != book && book.keyPressed(key, scanCode, modifiers)) {
            cir.setReturnValue(true);
        }
    }
}
