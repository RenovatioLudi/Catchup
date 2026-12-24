package gtnhqol.catchup.client;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
//#if <=1.21.1
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
//#endif
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;

/**
 * The slots of one part of a container screen, as 26.4 groups them: Tab goes from part to part, the arrow keys from
 * slot to slot. The slots are looked up each time, because the creative screen swaps them with its tabs.
 */
public final class KeySlotGroup implements ContainerEventHandler, NarratableEntry {

    private static final int EQUIPMENT = 1;
    private static final int CONTAINER = 2;
    private static final int INPUT = 4;
    private static final int SECOND_INPUT = 5;
    private static final int FUEL = 6;
    private static final int RESULT = 8;
    private static final int INVENTORY = 10;
    private static final int HOTBAR = 11;
    private static final int[] PARTS = {EQUIPMENT, CONTAINER, INPUT, SECOND_INPUT, FUEL, RESULT, INVENTORY, HOTBAR};

    private final int part;
    private final AbstractContainerMenu menu;
    private final KeySlot.Place place;
    private final Map<Slot, KeySlot> keys;
    private GuiEventListener focused;
    private boolean dragging;

    private KeySlotGroup(int part, AbstractContainerMenu menu, KeySlot.Place place, Map<Slot, KeySlot> keys) {
        this.part = part;
        this.menu = menu;
        this.place = place;
        this.keys = keys;
    }

    public static List<KeySlotGroup> all(AbstractContainerMenu menu, KeySlot.Place place) {
        Map<Slot, KeySlot> keys = new IdentityHashMap<>();
        List<KeySlotGroup> groups = new ArrayList<>(PARTS.length);
        for (int part : PARTS) groups.add(new KeySlotGroup(part, menu, place, keys));
        return groups;
    }

    private int part(Slot slot) {
        boolean creative = ClientCompat.screen() instanceof CreativeModeInventoryScreen screen
                && screen.isInventoryOpen();
        if (slot.container instanceof Inventory) {
            int index = slot.getContainerSlot();
            // the creative screen's inventory tab numbers its slots as the inventory menu does
            if (creative) return index >= 36 && index <= 44 ? HOTBAR : index >= 9 && index <= 35 ? INVENTORY : EQUIPMENT;
            return index < 9 ? HOTBAR : index < 36 ? INVENTORY : EQUIPMENT;
        }
        if (creative) return HOTBAR; // the slot that destroys items
        if (slot.container instanceof CraftingContainer) return INPUT;
        if (slot.container instanceof ResultContainer) return RESULT;
        int index = slot.index;
        if (menu instanceof AbstractFurnaceMenu) return index == 0 ? INPUT : index == 1 ? FUEL : RESULT;
        if (menu instanceof AnvilMenu || menu instanceof CartographyTableMenu) {
            return index == 0 ? INPUT : index == 1 ? SECOND_INPUT : RESULT;
        }
        if (menu instanceof BrewingStandMenu) return index < 3 ? RESULT : index == 3 ? INPUT : FUEL;
        if (menu instanceof MerchantMenu || menu instanceof GrindstoneMenu) return index < 2 ? INPUT : RESULT;
        if (menu instanceof LoomMenu) return index < 3 ? INPUT : RESULT;
        if (menu instanceof StonecutterMenu) return index == 0 ? INPUT : RESULT;
        if (menu instanceof SmithingMenu || menu instanceof EnchantmentMenu || menu instanceof BeaconMenu) return INPUT;
        return CONTAINER;
    }

    @Override
    public List<GuiEventListener> children() {
        List<GuiEventListener> out = new ArrayList<>();
        for (Slot slot : menu.slots) {
            // the creative screen parks the slots it hides far off to the side
            if (slot.x > -500 && slot.isActive() && part(slot) == part) {
                out.add(keys.computeIfAbsent(slot, s -> new KeySlot(s, place)));
            }
        }
        return out;
    }

    //#if <=1.21.1
    /** Entered with an arrow key: the slot in line with the one left, not the group's first. */
    private ComponentPath inLine(FocusNavigationEvent.ArrowNavigation arrow) {
        Slot from = KeySlot.focused();
        if (from == null || focused != null) return null;
        ScreenDirection to = arrow.direction();
        boolean vertical = to.getAxis() == ScreenAxis.VERTICAL;
        int sign = to == ScreenDirection.DOWN || to == ScreenDirection.RIGHT ? 1 : -1;
        GuiEventListener best = null;
        long bestScore = Long.MAX_VALUE;
        for (GuiEventListener child : children()) {
            Slot slot = ((KeySlot) child).slot;
            int along = (vertical ? slot.y - from.y : slot.x - from.x) * sign;
            int across = Math.abs(vertical ? slot.x - from.x : slot.y - from.y);
            if (along <= 0) continue;
            long score = across < 18 ? along : 10_000L + along + 4L * across;
            if (score < bestScore) {
                bestScore = score;
                best = child;
            }
        }
        if (best == null) return null;
        ComponentPath path = best.nextFocusPath(arrow);
        return path == null ? null : ComponentPath.path(this, path);
    }
    //#endif

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        //#if <=1.21.1
        if (event instanceof FocusNavigationEvent.ArrowNavigation arrow) {
            ComponentPath path = inLine(arrow);
            if (path != null) return path;
        }
        //#endif
        if (!(event instanceof FocusNavigationEvent.TabNavigation)) {
            return ContainerEventHandler.super.nextFocusPath(event);
        }
        if (focused != null) return null;
        for (GuiEventListener child : children()) {
            ComponentPath path = child.nextFocusPath(event);
            if (path != null) return ComponentPath.path(this, path);
        }
        return null;
    }

    @Override
    public ScreenRectangle getRectangle() {
        // moving on from a slot starts from that slot, not from the whole group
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
    public int getTabOrderGroup() {
        return part;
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
        if (focused instanceof KeySlot key) {
            output.add(NarratedElementType.TITLE, key.slot.hasItem()
                    ? Component.literal(key.slot.getItem().getCount() > 1 ? key.slot.getItem().getCount() + " " : "")
                            .append(key.slot.getItem().getHoverName())
                    : Component.translatable("catchup.narration.slot.empty"));
        }
    }
}
