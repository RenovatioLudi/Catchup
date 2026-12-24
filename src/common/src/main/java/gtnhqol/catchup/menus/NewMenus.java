package gtnhqol.catchup.menus;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PopupScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;

/** The menu backgrounds of 1.20.5 and later: panorama, blur and a light shade where 1.20.1 has dirt. */
public final class NewMenus {

    /** Black over a whole background, and over a list. */
    private static final int SHADE = 0x40000000;
    private static final int LIST_SHADE = 0x70000000;
    private static final int LINE_LIGHT = 0x33FFFFFF;
    private static final int LINE_DARK = 0xBF000000;
    private static final ResourceLocation PANORAMA_OVERLAY =
            new ResourceLocation("textures/gui/title/background/panorama_overlay.png");

    private static PanoramaRenderer panorama;
    /** Whether the panorama has moved on this frame, and whether a background has been drawn. */
    private static boolean turned;
    private static boolean drawn;
    /** Whether a menu screen asked for its background this frame, even one another mod then left out. */
    private static boolean asked;

    private NewMenus() {
    }

    public static boolean on() {
        return Catchup.settings.newerMenus;
    }

    public static void newFrame() {
        turned = false;
        drawn = false;
        asked = false;
    }

    public static void asked(Screen screen) {
        if (!keepsGradient(screen)) asked = true;
    }

    /** One panorama for the title screen and every menu over it, so that it does not jump between them. */
    public static void panorama(float delta, float alpha) {
        if (panorama == null) panorama = new PanoramaRenderer(TitleScreen.CUBE_MAP);
        panorama.render(turned ? 0.0F : delta, alpha);
        turned = true;
    }

    /** Menus of this kind stay as they are: no blur, and the game's own gradient. */
    public static boolean keepsGradient(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> || screen instanceof BookViewScreen
                || screen instanceof BookEditScreen || screen instanceof AbstractSignEditScreen
                || screen instanceof AbstractCommandBlockEditScreen || screen instanceof StructureBlockEditScreen
                || screen instanceof JigsawBlockEditScreen || screen instanceof PopupScreen;
    }

    /** The panorama and its overlay, blurred: what covers everything behind a menu. */
    public static void panoramaBehind(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.flush();
        panorama(minecraft.getDeltaFrameTime(), 1.0F);
        graphics.blit(PANORAMA_OVERLAY, 0, 0, width, height, 0.0F, 0.0F, 16, 128, 16, 128);
        blur(graphics);
        drawn = true;
    }

    /** Over the world: blur it and shade it. */
    public static void overWorld(GuiGraphics graphics, int width, int height) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        blur(graphics);
        graphics.fill(0, 0, width, height, SHADE);
        drawn = true;
    }

    /** The whole background of a menu that covers what is behind it. */
    public static void cover(GuiGraphics graphics, int width, int height) {
        panoramaBehind(graphics, width, height);
        graphics.fill(0, 0, width, height, SHADE);
    }

    private static void blur(GuiGraphics graphics) {
        graphics.flush();
        BoxBlur.apply(Catchup.settings.menuBackgroundBlur);
    }

    /** Whether this frame has one of these backgrounds; a list on any other screen keeps the game's look. */
    public static boolean listsChange() {
        return on() && (drawn || asked);
    }

    /** Under the lists of the two screens that draw no background of their own. */
    public static void ensureBackground(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (drawn || !(minecraft.screen instanceof SelectWorldScreen
                || minecraft.screen instanceof EditGameRulesScreen)) {
            return;
        }
        if (minecraft.level != null) {
            overWorld(graphics, graphics.guiWidth(), graphics.guiHeight());
        } else {
            cover(graphics, graphics.guiWidth(), graphics.guiHeight());
        }
    }

    public static void listShade(GuiGraphics graphics, int left, int top, int right, int bottom) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.fill(left, top, right, bottom, LIST_SHADE);
    }

    /** The 2 pixel line above a list, or under tabs. */
    public static void headerLine(GuiGraphics graphics, int left, int right, int y) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.fill(left, y, right, y + 1, LINE_LIGHT);
        graphics.fill(left, y + 1, right, y + 2, LINE_DARK);
    }

    public static void footerLine(GuiGraphics graphics, int left, int right, int y) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.fill(left, y, right, y + 1, LINE_DARK);
        graphics.fill(left, y + 1, right, y + 2, LINE_LIGHT);
    }

    /** A tab button of 24 rows, drawn as the newer tab sprites look. */
    public static void tab(GuiGraphics graphics, int x, int y, int width, int height, boolean selected,
            boolean lit) {
        int right = x + width;
        int edge = lit ? 0xFFFFFFFF : LINE_LIGHT;
        if (selected) {
            graphics.fill(x, y, right, y + 1, LINE_DARK);
            graphics.fill(x, y + 1, x + 1, y + height - 2, LINE_DARK);
            graphics.fill(right - 1, y + 1, right, y + height - 2, LINE_DARK);
            graphics.fill(x + 1, y + 1, right - 1, y + 2, edge);
            graphics.fill(x + 1, y + 2, x + 2, y + height - 1, edge);
            graphics.fill(right - 2, y + 2, right - 1, y + height - 1, edge);
            // the line turns outwards at the foot of the tab
            graphics.fill(x, y + height - 2, x + 1, y + height - 1, LINE_LIGHT);
            graphics.fill(right - 1, y + height - 2, right, y + height - 1, LINE_LIGHT);
            graphics.fill(x, y + height - 1, x + 2, y + height, LINE_DARK);
            graphics.fill(right - 2, y + height - 1, right, y + height, LINE_DARK);
            graphics.fill(x + 2, y + 2, right - 2, y + height, SHADE);
            return;
        }
        int top = y + 4;
        int foot = y + height - 2;
        graphics.fill(x, top, right, top + 1, LINE_DARK);
        graphics.fill(x, top + 1, x + 1, foot, LINE_DARK);
        graphics.fill(right - 1, top + 1, right, foot, LINE_DARK);
        graphics.fill(x + 1, top + 1, right - 1, top + 2, edge);
        int inner = lit ? foot - 1 : foot;
        graphics.fill(x + 1, top + 2, x + 2, inner, edge);
        graphics.fill(right - 2, top + 2, right - 1, inner, edge);
        graphics.fill(x + 2, top + 2, right - 2, inner, 0xDB000000);
        if (lit) graphics.fill(x + 1, inner, right - 1, foot, edge);
        graphics.fill(x, foot, right, foot + 1, LINE_LIGHT);
        graphics.fill(x, foot + 1, right, foot + 2, LINE_DARK);
    }
}
