package gtnhqol.catchup.mixin;

import java.util.List;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The hover text of a row on Edit Game Rules; its first line names the rule. Headings have none. */
@Mixin(EditGameRulesScreen.RuleEntry.class)
public interface RuleEntryAccessor {

    @Accessor("tooltip")
    List<FormattedCharSequence> catchup$tooltip();
}
