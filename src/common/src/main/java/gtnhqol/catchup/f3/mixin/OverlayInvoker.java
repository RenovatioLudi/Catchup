package gtnhqol.catchup.f3.mixin;

import java.util.List;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The game's lines, for the entries that show with F3 closed. */
@Mixin(DebugScreenOverlay.class)
public interface OverlayInvoker {

    @Invoker("getGameInformation")
    List<String> catchup$gameInformation();

    @Invoker("getSystemInformation")
    List<String> catchup$systemInformation();

    @Accessor("block")
    void catchup$setBlock(HitResult hit);

    @Accessor("liquid")
    void catchup$setLiquid(HitResult hit);
}
