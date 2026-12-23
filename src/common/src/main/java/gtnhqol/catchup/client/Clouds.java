package gtnhqol.catchup.client;

/** Whether this mod may draw the clouds: not when a mod that replaces the game's cloud renderer is installed. */
public final class Clouds {

    private static boolean available = true;

    private Clouds() {
    }

    /** Call once from each loader's client start. */
    public static void init(boolean otherCloudRenderer) {
        available = !otherCloudRenderer;
    }

    public static boolean available() {
        return available;
    }
}
