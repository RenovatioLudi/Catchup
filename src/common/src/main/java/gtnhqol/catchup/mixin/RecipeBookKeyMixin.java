package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.KeyButton;
import gtnhqol.catchup.client.KeySlot;
import gtnhqol.catchup.client.Keys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Repeat Recipe/Trade key in the open recipe book. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookKeyMixin {

    @Shadow protected Minecraft minecraft;
    @Shadow private RecipeDisplayId lastRecipe;
    @Shadow private RecipeCollection lastRecipeCollection;

    @Shadow public abstract boolean isVisible();

    @Shadow private boolean tryPlaceRecipe(RecipeCollection collection, RecipeDisplayId recipe, boolean useMaxItems) {
        throw new AssertionError();
    }

    // the game's book takes Space and Enter before the screen does
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void catchup$leaveToSlot(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event.isSelection() && (KeySlot.focused() != null || KeyButton.focused() != null)) {
            cir.setReturnValue(false);
        }
    }

    // at RETURN, so that Esc, the search box and the chat key have had the key first
    @Inject(method = "keyPressed", at = @At("RETURN"), cancellable = true)
    private void catchup$repeatKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && Keys.repeatOn() && Keys.repeat().matches(event)
                && catchup$repeat(event.hasShiftDown())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void catchup$repeatButton(MouseButtonEvent event, boolean doubleClick,
            CallbackInfoReturnable<Boolean> cir) {
        if (Keys.repeatOn() && Keys.repeat().matchesMouse(event) && catchup$repeat(event.hasShiftDown())) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private boolean catchup$repeat(boolean useMaxItems) {
        if (lastRecipe == null || lastRecipeCollection == null) return false;
        if (!isVisible() || minecraft.player == null || minecraft.player.isSpectator()) return false;
        AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
        return tryPlaceRecipe(lastRecipeCollection, lastRecipe, useMaxItems);
    }
}
