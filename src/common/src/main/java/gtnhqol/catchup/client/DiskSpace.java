package gtnhqol.catchup.client;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.toasts.SystemToast;
import gtnhqol.catchup.Catchup;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;

/** The low disk space check of 1.20.5: under 64 MiB free where the worlds are. */
public final class DiskSpace {

    private DiskSpace() {
    }

    public static boolean low() {
        try {
            return Files.getFileStore(Minecraft.getInstance().getLevelSource().getBaseDir()).getUsableSpace()
                    < 64L * 1024 * 1024;
        } catch (IOException | SecurityException e) {
            return false;
        }
    }

    /** The toast after a world could not be read or written well on a nearly full disk. */
    public static void warnIfLow() {
        if (!Catchup.settings.lowDiskWarning || !low()) return;
        Minecraft minecraft = Minecraft.getInstance();
        // this id's toasts stay for ten seconds, as 26.4's does
        minecraft.execute(() -> SystemToast.addOrUpdate(minecraft.getToasts(),
                SystemToast.SystemToastIds.UNSECURE_SERVER_WARNING, Component.translatable("catchup.disk.toast"),
                Component.translatable("catchup.disk.toast.description")));
    }
}
