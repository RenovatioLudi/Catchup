package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.KeyButtons;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The pattern grid for the keyboard. */
@Mixin(LoomScreen.class)
public abstract class LoomKeysMixin extends AbstractContainerScreen<LoomMenu> implements KeyButtons {

    @Shadow private int startRow;
    @Shadow private boolean displayPatterns;

    protected LoomKeysMixin(LoomMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public int catchup$buttons() {
        int all = menu.getSelectablePatterns().size();
        return displayPatterns ? Math.max(0, Math.min(16, all - startRow * 4)) : 0;
    }

    @Override
    public ScreenRectangle catchup$button(int index) {
        return new ScreenRectangle(leftPos + 60 + index % 4 * 14, topPos + 13 + index / 4 * 14, 14, 14);
    }

    @Override
    public Component catchup$buttonName(int index) {
        return Component.translatable("catchup.narration.option", startRow * 4 + index + 1);
    }

    @Override
    public boolean catchup$scroll(int index, boolean down) {
        if (down ? index / 4 != 3 : index / 4 != 0) return false;
        int before = startRow;
        //#if 1.20.1
        mouseScrolled(0, 0, down ? -1 : 1);
        //#else
        mouseScrolled(0, 0, 0, down ? -1 : 1);
        //#endif
        return startRow != before;
    }
}
