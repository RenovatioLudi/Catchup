package gtnhqol.catchup.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/** A screen's picture buttons, before its slots in the Tab order. */
public final class KeyButtonGroup implements ContainerEventHandler, NarratableEntry {

    private final KeyButtons screen;
    private final List<KeyButton> buttons = new ArrayList<>();
    private GuiEventListener focused;
    private boolean dragging;

    public KeyButtonGroup(KeyButtons screen) {
        this.screen = screen;
    }

    @Override
    public List<GuiEventListener> children() {
        int count = screen.catchup$buttons();
        while (buttons.size() < count) buttons.add(new KeyButton(screen, buttons.size()));
        return new ArrayList<>(buttons.subList(0, count));
    }

    @Override
    public ScreenRectangle getRectangle() {
        if (focused != null) return focused.getRectangle();
        int left = Integer.MAX_VALUE;
        int top = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (GuiEventListener child : children()) {
            ScreenRectangle r = child.getRectangle();
            left = Math.min(left, r.left());
            top = Math.min(top, r.top());
            right = Math.max(right, r.right());
            bottom = Math.max(bottom, r.bottom());
        }
        return left > right ? ScreenRectangle.empty() : new ScreenRectangle(left, top, right - left, bottom - top);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return false;
    }

    @Override
    public GuiEventListener getFocused() {
        return focused;
    }

    @Override
    public void setFocused(GuiEventListener focused) {
        if (this.focused != null && this.focused != focused) this.focused.setFocused(false);
        if (focused != null) focused.setFocused(true);
        this.focused = focused;
    }

    @Override
    public boolean isDragging() {
        return dragging;
    }

    @Override
    public void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    @Override
    public NarrationPriority narrationPriority() {
        return focused != null ? NarrationPriority.FOCUSED : NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput output) {
        if (focused instanceof KeyButton button) {
            output.add(NarratedElementType.TITLE, screen.catchup$buttonName(button.index));
        }
    }
}
