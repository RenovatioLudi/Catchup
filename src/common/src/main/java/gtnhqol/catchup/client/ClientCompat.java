package gtnhqol.catchup.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** The few calls that moved between versions. */
public final class ClientCompat {

    private ClientCompat() {
    }

    public static Screen screen() {
        //#if <=26.1.2
        return Minecraft.getInstance().screen;
        //#else
        return Minecraft.getInstance().gui.screen();
        //#endif
    }

    public static void setScreen(Screen screen) {
        //#if <=26.1.2
        Minecraft.getInstance().setScreen(screen);
        //#else
        Minecraft.getInstance().gui.setScreen(screen);
        //#endif
    }
}
