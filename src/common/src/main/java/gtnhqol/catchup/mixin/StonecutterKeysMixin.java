package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.KeyButtons;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.StonecutterMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The recipe grid for the keyboard. */
@Mixin(StonecutterScreen.class)
public abstract class StonecutterKeysMixin extends AbstractContainerScreen<StonecutterMenu> implements KeyButtons {

    @Shadow private int startIndex;
    @Shadow private boolean displayRecipes;

    protected StonecutterKeysMixin(StonecutterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public int catchup$buttons() {
        //#if <=1.21.1
        int all = menu.getNumRecipes();
        //#else
        int all = menu.getNumberOfVisibleRecipes();
        //#endif
        return displayRecipes ? Math.max(0, Math.min(12, all - startIndex)) : 0;
    }

    @Override
    public ScreenRectangle catchup$button(int index) {
        return new ScreenRectangle(leftPos + 52 + index % 4 * 16, topPos + 14 + index / 4 * 18, 16, 18);
    }

    @Override
    public Component catchup$buttonName(int index) {
        return Component.translatable("catchup.narration.option", startIndex + index + 1);
    }

    @Override
    public boolean catchup$scroll(int index, boolean down) {
        if (down ? index / 4 != 2 : index / 4 != 0) return false;
        int before = startIndex;
        //#if 1.20.1
        mouseScrolled(0, 0, down ? -1 : 1);
        //#else
        mouseScrolled(0, 0, 0, down ? -1 : 1);
        //#endif
        return startIndex != before;
    }
}
