package gtnhqol.catchup.mixin;

//#if <=1.21.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.Util;
//#else
import net.minecraft.util.Util;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//#endif
import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.KeyButton;
import gtnhqol.catchup.client.KeyButtonGroup;
import gtnhqol.catchup.client.KeyButtons;
import gtnhqol.catchup.client.KeySlot;
import gtnhqol.catchup.client.KeySlotGroup;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if <=1.21.1
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4's keyboard control of container screens: arrows and Tab move between slots, Space and Enter click them (Ctrl for
 * the other button, Shift to move the stack across), and the hotbar, offhand, drop and pick keys act on the slot.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class KeyboardSlotsMixin extends Screen implements KeySlot.Place {

    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow @Final protected AbstractContainerMenu menu;
    @Shadow protected Slot hoveredSlot;
    @Shadow @Final protected Set<Slot> quickCraftSlots;
    @Shadow protected boolean isQuickCrafting;
    @Shadow private int quickCraftingType;
    @Shadow private int quickCraftingButton;
    @Shadow private boolean skipNextRelease;
    @Shadow private ItemStack lastQuickMoved;

    @Unique private final Set<Integer> catchup$held = new HashSet<>();
    /** Selection keys already down when the screen opened: their repeats are not for this screen. */
    @Unique private final Set<Integer> catchup$ignored = new HashSet<>();
    @Unique private final List<KeySlotGroup> catchup$groups = new ArrayList<>();
    @Unique private boolean catchup$doublePress;
    @Unique private boolean catchup$spreading;
    @Unique private Slot catchup$lastSlot;
    @Unique private int catchup$lastKey;
    @Unique private long catchup$lastTime;
    @Unique private float catchup$carriedX;
    @Unique private float catchup$carriedY;
    @Unique private long catchup$carriedTime;

    protected KeyboardSlotsMixin(Component title) {
        super(title);
    }

    @Shadow private void recalculateQuickCraftRemaining() {
        throw new AssertionError();
    }

    //#if <=1.21.1
    @Shadow protected void slotClicked(Slot slot, int slotId, int button, ClickType type) {
    //#else
    @Shadow protected void slotClicked(Slot slot, int slotId, int button, ContainerInput type) {
    //#endif
        throw new AssertionError();
    }

    @Override
    public int catchup$left() {
        return leftPos;
    }

    @Override
    public int catchup$top() {
        return topPos;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void catchup$slots(CallbackInfo ci) {
        catchup$held.clear();
        catchup$ignored.clear();
        catchup$groups.clear();
        if (catchup$spreading) {
            catchup$spreading = false;
            isQuickCrafting = false;
            quickCraftSlots.clear();
        }
        if (!Catchup.settings.keyboardInventory) return;
        for (int key : new int[] {InputConstants.KEY_SPACE, InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER}) {
            //#if <=1.21.1
            boolean down = InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key);
            //#elif 26.1.2
            boolean down = InputConstants.isKeyDown(minecraft.getWindow(), key);
            //#elif 26.2
            boolean down = InputConstants.isKeyDown(minecraft.getWindow(), key);
            //#else
            boolean down = InputConstants.isKeyDown(key);
            //#endif
            if (down) catchup$ignored.add(key);
        }
        if ((Object) this instanceof KeyButtons buttons) addWidget(new KeyButtonGroup(buttons));
        for (KeySlotGroup group : KeySlotGroup.all(menu, this)) {
            catchup$groups.add(group);
            addWidget(group);
        }
    }

    // ---- as in 26.4, a clicked slot is where the arrows go on from

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    //#if <=1.21.1
    private void catchup$follow(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
    //#else
    private void catchup$follow(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
    //#endif
        GuiEventListener at = getFocused();
        // never take the focus from a text box
        if (minecraft.getLastInputType() != InputType.MOUSE || hoveredSlot == null
                || at != null && !(at instanceof KeySlotGroup)) {
            return;
        }
        for (KeySlotGroup group : catchup$groups) {
            for (GuiEventListener child : group.children()) {
                if (((KeySlot) child).slot != hoveredSlot) continue;
                ComponentPath old = getCurrentFocusPath();
                if (old != null) old.applyFocus(false);
                ComponentPath.path(this, ComponentPath.path(group, ComponentPath.leaf(child))).applyFocus(true);
                return;
            }
        }
    }

    // ---- keys

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //#if <=1.21.1
    private void catchup$press(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        boolean selection = key == 32 || key == 257 || key == 335;
    //#else
    private void catchup$press(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        boolean selection = event.isSelection();
        int key = event.key();
    //#endif
        if (selection && catchup$ignored.contains(key)) {
            cir.setReturnValue(true);
            return;
        }
        KeyButton picture = KeyButton.focused();
        if (picture != null) {
            if (selection) {
                if (catchup$held.add(key)) catchup$press(picture);
                cir.setReturnValue(true);
                return;
            }
            //#if <=1.21.1
            boolean down = key == InputConstants.KEY_DOWN;
            boolean up = key == InputConstants.KEY_UP;
            //#else
            boolean down = event.isDown();
            boolean up = event.isUp();
            //#endif
            if ((down || up) && picture.screen.catchup$scroll(picture.index, down)) cir.setReturnValue(true);
            return;
        }
        Slot slot = KeySlot.focused();
        if (!selection || slot == null) return;
        //#if <=1.21.1
        boolean shift = hasShiftDown();
        boolean control = hasControlDown();
        boolean alt = hasAltDown();
        //#else
        boolean shift = event.hasShiftDown();
        boolean control = event.hasControlDown();
        boolean alt = event.hasAltDown();
        //#endif
        int button = control ? 1 : 0;
        if (catchup$held.add(key)) {
            skipNextRelease = false;
            long now = Util.getMillis();
            catchup$doublePress = catchup$lastSlot == slot && now - catchup$lastTime < 250L && catchup$lastKey == key;
            catchup$lastTime = now;
            catchup$lastSlot = slot;
            catchup$lastKey = key;
            if (!isQuickCrafting) {
                boolean cloning = alt && minecraft.player.getAbilities().instabuild;
                if (menu.getCarried().isEmpty()) {
                    if (cloning) {
                        catchup$click(slot, button, 3);
                    } else {
                        catchup$click(slot, button, shift ? 1 : 0);
                    }
                    skipNextRelease = true;
                } else {
                    // held down, the stack is spread over the slots the arrows pass
                    isQuickCrafting = true;
                    catchup$spreading = true;
                    quickCraftingButton = button;
                    quickCraftSlots.clear();
                    quickCraftingType = control ? 1 : cloning ? 2 : 0;
                }
            }
        }
        catchup$spread();
        cir.setReturnValue(true);
    }

    /** A click in the middle of the focused picture button. */
    @Unique
    private void catchup$press(KeyButton picture) {
        catchup$doublePress = false;
        catchup$lastSlot = null;
        int x = picture.getRectangle().left() + picture.getRectangle().width() / 2;
        int y = picture.getRectangle().top() + picture.getRectangle().height() / 2;
        //#if <=1.21.1
        mouseClicked(x, y, 0);
        //#else
        mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        //#endif
    }

    @Inject(method = "keyPressed", at = @At("RETURN"))
    //#if <=1.21.1
    private void catchup$moved(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
    //#else
    private void catchup$moved(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
    //#endif
        if (catchup$spreading) catchup$spread();
    }

    @Override
    //#if <=1.21.1
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        if (catchup$ignored.remove(key)) return true;
        boolean ours = catchup$held.remove(key);
    //#else
    public boolean keyReleased(KeyEvent event) {
        if (catchup$ignored.remove(event.key())) return true;
        boolean ours = catchup$held.remove(event.key());
    //#endif
        if (!ours) {
            //#if <=1.21.1
            return super.keyReleased(key, scanCode, modifiers);
            //#else
            return super.keyReleased(event);
            //#endif
        }
        //#if <=1.21.1
        boolean shift = hasShiftDown();
        int button = hasControlDown() ? 1 : 0;
        //#else
        boolean shift = event.hasShiftDown();
        int button = event.hasControlDown() ? 1 : 0;
        //#endif
        Slot slot = KeySlot.focused();
        boolean spread = catchup$spreading;
        catchup$spreading = false;
        if (slot != null && catchup$doublePress && button == 0
                && menu.canTakeItemForPickAll(ItemStack.EMPTY, slot)) {
            catchup$doublePress = false;
            isQuickCrafting = false;
            if (!shift) {
                catchup$click(slot, button, 6);
            } else if (!lastQuickMoved.isEmpty()) {
                for (Slot other : menu.slots) {
                    if (other.mayPickup(minecraft.player) && other.hasItem() && other.container == slot.container
                            && AbstractContainerMenu.canItemQuickReplace(other, lastQuickMoved, true)) {
                        catchup$click(other, button, 1);
                    }
                }
            }
            return true;
        }
        if (skipNextRelease) {
            skipNextRelease = false;
            return true;
        }
        if (spread && isQuickCrafting && !quickCraftSlots.isEmpty()) {
            catchup$drag(null, -999, AbstractContainerMenu.getQuickcraftMask(0, quickCraftingType));
            for (Slot each : quickCraftSlots) {
                catchup$drag(each, each.index, AbstractContainerMenu.getQuickcraftMask(1, quickCraftingType));
            }
            catchup$drag(null, -999, AbstractContainerMenu.getQuickcraftMask(2, quickCraftingType));
        } else if (slot != null && !menu.getCarried().isEmpty()) {
            catchup$click(slot, button, shift ? 1 : 0);
        }
        isQuickCrafting = false;
        return true;
    }

    /** {@code how}: 0 pick up, 1 quick move, 3 clone, 6 collect all. */
    @Unique
    private void catchup$click(Slot slot, int button, int how) {
        if (how == 1) lastQuickMoved = slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
        //#if <=1.21.1
        ClickType type = how == 1 ? ClickType.QUICK_MOVE : how == 3 ? ClickType.CLONE
                : how == 6 ? ClickType.PICKUP_ALL : ClickType.PICKUP;
        //#else
        ContainerInput type = how == 1 ? ContainerInput.QUICK_MOVE : how == 3 ? ContainerInput.CLONE
                : how == 6 ? ContainerInput.PICKUP_ALL : ContainerInput.PICKUP;
        //#endif
        slotClicked(slot, slot.index, button, type);
    }

    @Unique
    private void catchup$drag(Slot slot, int slotId, int mask) {
        //#if <=1.21.1
        slotClicked(slot, slotId, mask, ClickType.QUICK_CRAFT);
        //#else
        slotClicked(slot, slotId, mask, ContainerInput.QUICK_CRAFT);
        //#endif
    }

    /** Adds the slot the keyboard is on to the spread, as dragging the mouse over it would. */
    @Unique
    private void catchup$spread() {
        Slot slot = KeySlot.focused();
        ItemStack carried = menu.getCarried();
        if (catchup$spreading && isQuickCrafting && slot != null && !catchup$doublePress && !carried.isEmpty()
                && (carried.getCount() > quickCraftSlots.size() || quickCraftingType == 2)
                && AbstractContainerMenu.canItemQuickReplace(slot, carried, true) && slot.mayPlace(carried)
                && menu.canDragTo(slot) && quickCraftSlots.add(slot)) {
            recalculateQuickCraftRemaining();
        }
    }

    // ---- what is drawn

    /** Notes where the focused slot's tooltip is asked for; false when the mouse's is shown. */
    @Unique
    private boolean catchup$anchor() {
        Slot slot = KeySlot.focused();
        boolean ours = slot != null && slot == hoveredSlot;
        KeySlot.tooltipX = ours ? leftPos + slot.x - 1 : Integer.MIN_VALUE;
        KeySlot.tooltipY = ours ? topPos + slot.y - 1 : Integer.MIN_VALUE;
        return ours;
    }

    /** Where the carried stack is drawn next to the focused slot, gliding after the keyboard. */
    @Unique
    private void catchup$glide(Slot slot) {
        long now = Util.getMillis();
        float x = slot.x + 1;
        float y = slot.y - 3;
        float step = now - catchup$carriedTime > 200 ? 1F
                : 1F - (float) Math.exp(-(now - catchup$carriedTime) / 50.0F);
        catchup$carriedX += (x - catchup$carriedX) * step;
        catchup$carriedY += (y - catchup$carriedY) * step;
        catchup$carriedTime = now;
    }
    //#if <=1.21.1

    // with the keyboard in use the focused slot is the only one under it: highlight, tooltip and keys follow
    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z"))
    private boolean catchup$hovered(AbstractContainerScreen<?> screen, Slot slot, double x, double y,
            Operation<Boolean> original) {
        Slot focused = KeySlot.focused();
        if (focused != null) return slot == focused;
        return KeyButton.focused() == null && original.call(screen, slot, x, y);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderFloatingItem(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void catchup$carried(AbstractContainerScreen<?> screen, GuiGraphics graphics, ItemStack stack, int x, int y,
            String count, Operation<Void> original) {
        Slot slot = KeySlot.focused();
        if (slot != null) {
            catchup$glide(slot);
            x = Math.round(catchup$carriedX);
            y = Math.round(catchup$carriedY);
        }
        original.call(screen, graphics, stack, x, y, count);
    }

    // the tooltip sits under the slot rather than by the mouse (TooltipPlaceMixin)
    @ModifyVariable(method = "renderTooltip", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int catchup$tooltipX(int mouseX) {
        return catchup$anchor() ? KeySlot.tooltipX : mouseX;
    }

    @ModifyVariable(method = "renderTooltip", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private int catchup$tooltipY(int mouseY) {
        return KeySlot.tooltipY != Integer.MIN_VALUE ? KeySlot.tooltipY : mouseY;
    }
    //#else

    // with the keyboard in use the focused slot is the only one under it: highlight, tooltip and keys follow
    @ModifyExpressionValue(method = "extractContents", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;"))
    private Slot catchup$hovered(Slot hovered) {
        Slot focused = KeySlot.focused();
        if (focused != null) return focused;
        return KeyButton.focused() == null ? hovered : null;
    }

    @ModifyVariable(method = "extractCarriedItem", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int catchup$carriedX(int mouseX) {
        Slot slot = KeySlot.focused();
        if (slot == null) return mouseX;
        catchup$glide(slot);
        return leftPos + Math.round(catchup$carriedX) + 8;
    }

    @ModifyVariable(method = "extractCarriedItem", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private int catchup$carriedY(int mouseY) {
        return KeySlot.focused() == null ? mouseY : topPos + Math.round(catchup$carriedY) + 8;
    }

    @ModifyVariable(method = "extractTooltip", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int catchup$tooltipX(int mouseX) {
        return catchup$anchor() ? KeySlot.tooltipX : mouseX;
    }

    @ModifyVariable(method = "extractTooltip", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private int catchup$tooltipY(int mouseY) {
        return KeySlot.tooltipY != Integer.MIN_VALUE ? KeySlot.tooltipY : mouseY;
    }
    //#endif
}
