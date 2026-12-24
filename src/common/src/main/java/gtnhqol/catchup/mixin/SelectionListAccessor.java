package gtnhqol.catchup.mixin;

import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.20.1 has no way to move a list's top once it is made. */
@Mixin(AbstractSelectionList.class)
public interface SelectionListAccessor {

    @Mutable
    @Accessor("y0")
    void catchup$setTop(int top);
}
