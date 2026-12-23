package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.InGameRulesScreen;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 1.20.1 draws the title at a fixed height; with the search box under it, it moves up. */
@Mixin(EditGameRulesScreen.class)
public abstract class EditGameRulesMixin {

    @ModifyArg(method = "render", index = 3, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawCenteredString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"))
    private int catchup$title(int y) {
        return (Object) this instanceof InGameRulesScreen ? 4 : y;
    }
}
