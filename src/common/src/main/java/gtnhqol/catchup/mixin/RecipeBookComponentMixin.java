package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.KeyButton;
import gtnhqol.catchup.client.KeySlot;
import gtnhqol.catchup.client.Keys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.GhostRecipe;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
//#if 1.20.1
import net.minecraft.world.item.crafting.Recipe;
//#else
import net.minecraft.world.item.crafting.RecipeHolder;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Space, Enter or the repeat key in the open recipe book places the recipe clicked last once more. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {

    @Shadow @Final protected GhostRecipe ghostRecipe;
    @Shadow @Final private RecipeBookPage recipeBookPage;
    @Shadow protected Minecraft minecraft;
    //#if 1.20.1
    @Unique private Recipe<?> catchup$recipe;
    //#else
    @Unique private RecipeHolder<?> catchup$recipe;
    //#endif
    @Unique private RecipeCollection catchup$collection;

    @Shadow public abstract boolean isVisible();

    @Inject(method = "mouseClicked", at = @At(value = "INVOKE",
            //#if 1.20.1
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handlePlaceRecipe(ILnet/minecraft/world/item/crafting/Recipe;Z)V"))
            //#else
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handlePlaceRecipe(ILnet/minecraft/world/item/crafting/RecipeHolder;Z)V"))
            //#endif
    private void catchup$remember(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        catchup$recipe = recipeBookPage.getLastClickedRecipe();
        catchup$collection = recipeBookPage.getLastClickedRecipeCollection();
    }

    // at RETURN, so that Esc, the search box and the chat key have had the key first
    @Inject(method = "keyPressed", at = @At("RETURN"), cancellable = true)
    private void catchup$repeatKey(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        // Space, Enter, keypad Enter; or the Repeat Recipe/Trade key
        boolean selection = Catchup.settings.repeatLastRecipe && (key == 32 || key == 257 || key == 335)
                && KeySlot.focused() == null && KeyButton.focused() == null;
        if (!selection && !(Keys.repeatOn() && Keys.repeat().matches(key, scanCode))) return;
        if (catchup$repeat()) cir.setReturnValue(true);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void catchup$repeatButton(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (Keys.repeatOn() && Keys.repeat().matchesMouse(button) && catchup$repeat()) cir.setReturnValue(true);
    }

    /** Places the recipe clicked last once more; true when that used the input up. */
    @Unique
    private boolean catchup$repeat() {
        if (catchup$recipe == null) return false;
        if (!isVisible() || minecraft.player == null || minecraft.player.isSpectator()) return false;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        if (!catchup$collection.isCraftable(catchup$recipe) && ghostRecipe.getRecipe() == catchup$recipe) return false;
        ghostRecipe.clear();
        minecraft.gameMode.handlePlaceRecipe(minecraft.player.containerMenu.containerId, catchup$recipe,
                Screen.hasShiftDown());
        return true;
    }
}
