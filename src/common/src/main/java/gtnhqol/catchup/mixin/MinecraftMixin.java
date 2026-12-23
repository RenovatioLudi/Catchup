package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.ChatDrafts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Gives the kept chat line to the chat screens that the game itself opens. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @ModifyArg(method = "openChatScreen", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private Screen catchup$keyed(Screen screen, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) String prefix) {
        if (Catchup.settings.chatDrafts) ChatDrafts.restore(screen, prefix);
        return screen;
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private Screen catchup$inBed(Screen screen) {
        if (Catchup.settings.chatDrafts && screen instanceof InBedChatScreen) ChatDrafts.restore(screen, "");
        return screen;
    }
}
