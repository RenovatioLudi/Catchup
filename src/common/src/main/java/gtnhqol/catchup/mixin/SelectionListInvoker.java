package gtnhqol.catchup.mixin;

import java.util.Collection;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the game rules search show only the rows that match. */
@Mixin(AbstractSelectionList.class)
public interface SelectionListInvoker {

    @Invoker("replaceEntries")
    <E extends AbstractSelectionList.Entry<E>> void catchup$replaceEntries(Collection<E> entries);
}
