package gtnhqol.catchup.mixin;

import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The name on a category's heading row, which another mod may have made its own. */
@Mixin(EditGameRulesScreen.CategoryRuleEntry.class)
public interface CategoryRuleEntryAccessor {

    @Accessor("label")
    Component catchup$label();
}
