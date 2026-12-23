package gtnhqol.catchup.mixin;

import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The layout, to make the header tall enough for the search box. */
@Mixin(EditGameRulesScreen.class)
public interface EditGameRulesAccessor {

    @Accessor("layout")
    HeaderAndFooterLayout catchup$layout();
}
