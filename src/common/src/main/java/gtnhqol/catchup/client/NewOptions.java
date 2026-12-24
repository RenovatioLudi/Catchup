package gtnhqol.catchup.client;

import gtnhqol.catchup.Catchup;
//#if 1.20.1
import gtnhqol.catchup.menus.BoxBlur;
//#endif
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * The options newer Minecraft has and this version lacks, built like the game's own so that they sit in its settings
 * screens. Their values are kept in config/catchup.properties. Made new for each screen, as each screen is.
 */
public final class NewOptions {

    private NewOptions() {
    }

    public static OptionInstance<Boolean> saveChatDrafts() {
        return OptionInstance.createBoolean("catchup.options.chatDrafts",
                OptionInstance.cachedConstantTooltip(Component.translatable("catchup.options.chatDrafts.tooltip")),
                Catchup.settings.saveChatDrafts, on -> Catchup.settings.set("saveChatDrafts", on));
    }

    public static OptionInstance<Integer> sprintWindow() {
        return new OptionInstance<>("catchup.options.sprintWindow",
                OptionInstance.cachedConstantTooltip(Component.translatable("catchup.options.sprintWindow.tooltip")),
                (caption, ticks) -> Options.genericValueLabel(caption,
                        ticks == 0 ? CommonComponents.OPTION_OFF : Component.literal(String.valueOf(ticks))),
                new OptionInstance.IntRange(0, 10), Catchup.settings.sprintWindow,
                ticks -> Catchup.settings.set("sprintWindow", ticks));
    }

    public static OptionInstance<Boolean> invertMouseX() {
        return OptionInstance.createBoolean("catchup.options.invertMouseX", Catchup.settings.invertMouseX,
                on -> Catchup.settings.set("invertMouseX", on));
    }

    /** The game's own "Invert Mouse" under the name it has once there are two of them. */
    private static OptionInstance<Boolean> invertMouseY(OptionInstance<Boolean> vanilla) {
        return OptionInstance.createBoolean("catchup.options.invertMouseY", vanilla.get(), vanilla::set);
    }

    public static OptionInstance<Integer> cloudDistance() {
        return new OptionInstance<>("catchup.options.cloudDistance", OptionInstance.noTooltip(),
                (caption, chunks) -> Options.genericValueLabel(caption,
                        Component.translatable("options.chunks", chunks)),
                new OptionInstance.IntRange(2, 128), Catchup.settings.cloudDistance,
                chunks -> Catchup.settings.set("cloudDistance", chunks));
    }

    public static OptionInstance<Integer> weatherRadius() {
        return new OptionInstance<>("catchup.options.weatherRadius",
                OptionInstance.cachedConstantTooltip(Component.translatable("catchup.options.weatherRadius.tooltip")),
                (caption, blocks) -> Options.genericValueLabel(caption,
                        Component.translatable("catchup.options.blocks", blocks)),
                new OptionInstance.IntRange(Weather.MIN, Weather.MAX), Weather.shown(),
                blocks -> Catchup.settings.set("weatherRadius", blocks));
    }

    public static OptionInstance<Boolean> improvedFog() {
        return OptionInstance.createBoolean("catchup.options.improvedFog",
                OptionInstance.cachedConstantTooltip(Component.translatable("catchup.options.improvedFog.tooltip")),
                Catchup.settings.improvedFog, value -> Catchup.settings.set("improvedFog", value));
    }

    //#if 1.20.1
    public static OptionInstance<Boolean> hideSplashTexts() {
        return OptionInstance.createBoolean("catchup.options.hideSplashTexts",
                OptionInstance.cachedConstantTooltip(Component.translatable("catchup.options.hideSplashTexts.tooltip")),
                Catchup.settings.hideSplashTexts, on -> Catchup.settings.set("hideSplashTexts", on));
    }

    public static OptionInstance<Integer> menuBackgroundBlur() {
        return new OptionInstance<>("catchup.options.menuBlur",
                OptionInstance.cachedConstantTooltip(Component.translatable("catchup.options.menuBlur.tooltip")),
                (caption, value) -> Options.genericValueLabel(caption,
                        value == 0 ? CommonComponents.OPTION_OFF : Component.literal(String.valueOf(value))),
                new OptionInstance.IntRange(0, 10), Catchup.settings.menuBackgroundBlur,
                value -> Catchup.settings.set("menuBackgroundBlur", value));
    }

    /** Before "Text Background Opacity", where 1.20.5 has it. */
    public static OptionInstance<?>[] accessibility(OptionInstance<?>[] list) {
        if (Catchup.settings.newerMenus && BoxBlur.available()) {
            list = insert(list, options().textBackgroundOpacity(), menuBackgroundBlur());
        }
        if (Catchup.settings.hideSplashOption) {
            // after "Panorama Scroll Speed", the last one here
            list = insert(list, null, hideSplashTexts());
        }
        return list;
    }

    //#endif
    private static Options options() {
        return Minecraft.getInstance().options;
    }

    /** {@code list} with {@code added} put in before {@code before}, or at the end when that isn't there. */
    private static OptionInstance<?>[] insert(OptionInstance<?>[] list, OptionInstance<?> before,
            OptionInstance<?> added) {
        List<OptionInstance<?>> out = new ArrayList<>(Arrays.asList(list));
        int at = before == null ? -1 : out.indexOf(before);
        out.add(at < 0 ? out.size() : at, added);
        return out.toArray(new OptionInstance<?>[0]);
    }

    public static OptionInstance<?>[] chat(OptionInstance<?>[] list) {
        return Catchup.settings.chatDrafts ? insert(list, null, saveChatDrafts()) : list;
    }

    public static OptionInstance<?>[] controls(OptionInstance<?>[] list) {
        return Catchup.settings.sprintWindowOption ? insert(list, options().operatorItemsTab(), sprintWindow()) : list;
    }

    public static OptionInstance<?>[] mouse(OptionInstance<?>[] list) {
        if (!Catchup.settings.invertMouseXOption) return list;
        OptionInstance<Boolean> vanilla = options().invertYMouse();
        OptionInstance<?>[] out = insert(list, vanilla, invertMouseX());
        for (int i = 0; i < out.length; i++) {
            if (out[i] == vanilla) out[i] = invertMouseY(vanilla);
        }
        return out;
    }

    public static OptionInstance<?>[] video(OptionInstance<?>[] list) {
        // after the Clouds option, in 26.4's order: Cloud Distance, then Weather Effect Radius
        int clouds = Arrays.asList(list).indexOf(options().cloudStatus());
        OptionInstance<?> next = clouds >= 0 && clouds + 1 < list.length ? list[clouds + 1] : null;
        if (Catchup.settings.cloudsToHorizon && Clouds.available()) list = insert(list, next, cloudDistance());
        if (Catchup.settings.weatherRadiusOption) list = insert(list, next, weatherRadius());
        // last but one in 26.4, and the last one here
        if (Catchup.settings.improvedFogOption && !Fog.otherRenderer) list = insert(list, null, improvedFog());
        return list;
    }
}
