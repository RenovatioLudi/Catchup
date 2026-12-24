package gtnhqol.catchup.mixin;

//#if 1.20.1
import java.util.Set;
//#else
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
//#endif
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** What the search box needs from the game's Edit Game Rules screen. */
@Mixin(EditGameRulesScreen.class)
public interface EditGameRulesAccessor {

    //#if 1.20.1
    /** The boxes holding a number that can't be read. */
    @Accessor("invalidEntries")
    Set<?> catchup$invalid();
    //#else
    @Accessor("layout")
    HeaderAndFooterLayout catchup$layout();
    //#endif
}
