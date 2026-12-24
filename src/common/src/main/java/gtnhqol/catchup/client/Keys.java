package gtnhqol.catchup.client;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.catchup.Catchup;
import net.minecraft.client.KeyMapping;

/** The keys newer Minecraft has and this version lacks. Each loader registers them. */
public final class Keys {

    /** A class of its own: asking whether the key is on must not create it. */
    private static final class Repeat {
        //#if <=1.21.1
        static final KeyMapping KEY = new KeyMapping("key.catchup.repeatRecipeOrTrade",
                InputConstants.Type.KEYSYM, InputConstants.KEY_R, "key.categories.inventory");
        //#else
        static final KeyMapping KEY = new KeyMapping("key.catchup.repeatRecipeOrTrade",
                InputConstants.KEY_R, KeyMapping.Category.INVENTORY);
        //#endif
    }

    private Keys() {
    }

    /** "Repeat Recipe/Trade" of 26.4; not made, unlisted and unbound while its switch is off. */
    public static KeyMapping repeat() {
        return Repeat.KEY;
    }

    public static boolean repeatOn() {
        return Catchup.settings.repeatKey;
    }
}
