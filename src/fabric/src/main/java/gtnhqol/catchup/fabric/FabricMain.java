package gtnhqol.catchup.fabric;

import gtnhqol.catchup.Catchup;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Runs on both sides, before the client's entry point: the settings a server needs too. */
public final class FabricMain implements ModInitializer {

    @Override
    public void onInitialize() {
        Catchup.init(FabricLoader.getInstance().getConfigDir());
    }
}
