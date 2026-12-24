package gtnhqol.catchup.client;

import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/** One container slot as something the arrow keys can reach. The mouse does not see it. */
public final class KeySlot implements GuiEventListener {

    /** Where the slots' screen is; its left edge moves when the recipe book opens. */
    public interface Place {
        int catchup$left();

        int catchup$top();
    }

    /** Where the focused slot's tooltip is asked for, so that it can be told apart from the mouse's. */
    public static int tooltipX = Integer.MIN_VALUE;
    public static int tooltipY = Integer.MIN_VALUE;

    private static double anchorX = Double.NaN;
    private static double anchorY;

    public final Slot slot;
    private final Place place;
    private boolean focused;

    KeySlot(Slot slot, Place place) {
        this.slot = slot;
        this.place = place;
    }

    /** The slot the keyboard is on, or null: none, or the mouse was used since. */
    public static Slot focused() {
        Screen screen = ClientCompat.screen();
        // the creative screen swaps its slots under the focus
        return screen instanceof AbstractContainerScreen<?> container && leaf(screen) instanceof KeySlot key
                && key.slot.isActive() && container.getMenu().slots.contains(key.slot) ? key.slot : null;
    }

    /** What the keyboard is on, or null while the mouse is in use. */
    static GuiEventListener leaf(Screen screen) {
        if (screen == null || !Minecraft.getInstance().getLastInputType().isKeyboard()) return null;
        ComponentPath path = screen.getCurrentFocusPath();
        while (path instanceof ComponentPath.Path step) path = step.childPath();
        return path == null ? null : path.component();
    }

    /** Each frame: as in 26.4, moving the mouse more than 7 pixels hands the screen back to it. */
    public static void watchMouse(Screen screen) {
        Minecraft minecraft = Minecraft.getInstance();
        GuiEventListener leaf = leaf(screen);
        if (!(leaf instanceof KeySlot || leaf instanceof KeyButton)) {
            anchorX = Double.NaN;
            return;
        }
        double scale = (double) minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        double x = minecraft.mouseHandler.xpos() * scale;
        double y = minecraft.mouseHandler.ypos() * scale;
        if (Double.isNaN(anchorX)) {
            anchorX = x;
            anchorY = y;
        } else if ((x - anchorX) * (x - anchorX) + (y - anchorY) * (y - anchorY) > 49) {
            anchorX = Double.NaN;
            minecraft.setLastInputType(InputType.MOUSE);
        }
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        return !focused && slot.isActive() ? ComponentPath.leaf(this) : null;
    }

    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(place.catchup$left() + slot.x - 1, place.catchup$top() + slot.y - 1, 18, 18);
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
