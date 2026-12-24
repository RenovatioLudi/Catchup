package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.KeyButtons;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;

/** The three offers for the keyboard. */
@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentKeysMixin extends AbstractContainerScreen<EnchantmentMenu> implements KeyButtons {

    protected EnchantmentKeysMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public int catchup$buttons() {
        return 3;
    }

    @Override
    public ScreenRectangle catchup$button(int index) {
        return new ScreenRectangle(leftPos + 60, topPos + 14 + 19 * index, 108, 19);
    }

    @Override
    public Component catchup$buttonName(int index) {
        return Component.translatable("catchup.narration.option", index + 1);
    }
}
