package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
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

/** Space or Enter in the open recipe book places the recipe clicked last once more. */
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
    private void catchup$repeat(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        // Space, Enter, keypad Enter
        if (cir.getReturnValueZ() || (key != 32 && key != 257 && key != 335)) return;
        if (!Catchup.settings.repeatLastRecipe || catchup$recipe == null) return;
        if (!isVisible() || minecraft.player == null || minecraft.player.isSpectator()) return;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        if (!catchup$collection.isCraftable(catchup$recipe) && ghostRecipe.getRecipe() == catchup$recipe) return;
        ghostRecipe.clear();
        minecraft.gameMode.handlePlaceRecipe(minecraft.player.containerMenu.containerId, catchup$recipe,
                Screen.hasShiftDown());
        cir.setReturnValue(true);
    }
}
