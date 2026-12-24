package gtnhqol.catchup.client;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

/** A screen with things to click that the game did not make widgets of. */
public interface KeyButtons {

    int catchup$buttons();

    /** In screen pixels. */
    ScreenRectangle catchup$button(int index);

    Component catchup$buttonName(int index);

    /** An arrow pressed on the first or last visible row; true when the list moved instead of the focus. */
    default boolean catchup$scroll(int index, boolean down) {
        return false;
    }
}
