package gtnhqol.catchup.client;

import gtnhqol.catchup.Catchup;
import net.minecraft.client.Minecraft;

/** The Weather Effect Radius of 1.21.11. */
public final class Weather {

    public static final int MIN = 3;
    public static final int MAX = 10;

    private Weather() {
    }

    /** The radius the player chose, or {@code vanilla} while they haven't. */
    public static int radius(int vanilla) {
        int chosen = Catchup.settings.weatherRadius;
        if (!Catchup.settings.weatherRadiusOption || chosen == 0) return vanilla;
        return Math.max(MIN, Math.min(MAX, chosen));
    }

    /** What the slider shows before it is moved. */
    public static int shown() {
        return radius(Minecraft.useFancyGraphics() ? 10 : 5);
    }
}
