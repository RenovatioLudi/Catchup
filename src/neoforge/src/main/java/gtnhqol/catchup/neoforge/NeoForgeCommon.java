package gtnhqol.catchup.neoforge;

import gtnhqol.catchup.Catchup;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/** Runs on both sides, before the client's entry point: the settings a server needs too. */
@Mod(Catchup.MODID)
public final class NeoForgeCommon {

    public NeoForgeCommon() {
        Catchup.init(FMLPaths.CONFIGDIR.get());
    }
}
