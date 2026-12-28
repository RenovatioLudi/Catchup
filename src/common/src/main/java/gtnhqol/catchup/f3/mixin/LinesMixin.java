package gtnhqol.catchup.f3.mixin;

import gtnhqol.catchup.f3.F3;
import gtnhqol.catchup.f3.legacy.LegacyF3;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws panels in place of the two columns. Forge 1.20.1 draws the columns itself and is handled by its event, but
 * Embeddium there sends Forge's columns back through this method, also with F3 closed.
 */
@Mixin(DebugScreenOverlay.class)
public abstract class LinesMixin {

    @Unique private List<String> catchup$left = List.of();

    @Inject(method = "renderLines", at = @At("HEAD"), cancellable = true)
    private void catchup$panels(GuiGraphics graphics, List<String> lines, boolean alignLeft, CallbackInfo ci) {
        if (!F3.panelsOn() || LegacyF3.columnsFromEvent) return;
        if (alignLeft) {
            catchup$left = lines;
            ci.cancel();
        } else if (LegacyF3.draw(graphics, catchup$left, lines)) {
            ci.cancel();
        }
    }
}
