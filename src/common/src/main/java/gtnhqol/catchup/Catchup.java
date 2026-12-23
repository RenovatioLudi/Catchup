package gtnhqol.catchup;

import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import org.slf4j.Logger;

/**
 * State shared by every loader. The loader modules (fabric/, neoforge/, and forge/ for 1.20.1) call {@link #init};
 * the features themselves are mostly mixins.
 */
public final class Catchup {

    public static final String MODID = "catchup";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Replaced by {@link #init}; the defaults until then. */
    public static volatile Settings settings = new Settings();

    private Catchup() {
    }

    public static void init(Path configFolder) {
        settings = Settings.load(configFolder.resolve(MODID + ".properties"), LOGGER::warn);
    }

    /** Sets one feature up. One that fails, say on a game update, is logged and the rest still load. */
    public static void load(String feature, Runnable setUp) {
        try {
            setUp.run();
        } catch (Exception | LinkageError e) {
            LOGGER.error("Could not load {}; the rest of Catchup still works", feature, e);
        }
    }
}
