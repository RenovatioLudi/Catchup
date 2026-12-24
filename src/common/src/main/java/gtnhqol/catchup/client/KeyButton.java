package gtnhqol.catchup.client;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;

/** One of a screen's picture buttons as something the keyboard can reach. The mouse does not see it. */
public final class KeyButton implements GuiEventListener {

    public final KeyButtons screen;
    public final int index;
    private boolean focused;

    KeyButton(KeyButtons screen, int index) {
        this.screen = screen;
        this.index = index;
    }

    public static KeyButton focused() {
        Screen screen = ClientCompat.screen();
        return KeySlot.leaf(screen) instanceof KeyButton button && button.index < button.screen.catchup$buttons()
                ? button : null;
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        return !focused && index < screen.catchup$buttons() ? ComponentPath.leaf(this) : null;
    }

    @Override
    public ScreenRectangle getRectangle() {
        return screen.catchup$button(index);
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }
}
