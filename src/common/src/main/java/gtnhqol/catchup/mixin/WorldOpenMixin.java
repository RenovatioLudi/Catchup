package gtnhqol.catchup.mixin;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.DiskSpace;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Asks before opening a world on a nearly full disk. */
@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenMixin {

    @Unique private boolean catchup$goOn;

    @Shadow public abstract void loadLevel(Screen parent, String levelId);

    @Inject(method = "loadLevel", at = @At("HEAD"), cancellable = true)
    private void catchup$warn(Screen parent, String levelId, CallbackInfo ci) {
        if (catchup$goOn || !Catchup.settings.lowDiskWarning || !DiskSpace.low()) return;
        ci.cancel();
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new ConfirmScreen(go -> {
            if (!go) {
                minecraft.setScreen(parent);
                return;
            }
            catchup$goOn = true;
            try {
                loadLevel(parent, levelId);
            } finally {
                catchup$goOn = false;
            }
        }, Component.translatable("catchup.disk.title").withStyle(ChatFormatting.RED),
                Component.translatable("catchup.disk.description"),
                CommonComponents.GUI_CONTINUE, CommonComponents.GUI_BACK));
    }
}
