package gtnhqol.catchup.neoforge;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.ConfigScreen;
import gtnhqol.catchup.client.Keys;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import gtnhqol.catchup.f3.F3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#if 1.21.1
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import gtnhqol.catchup.client.Clouds;
import gtnhqol.catchup.client.Fog;
import gtnhqol.catchup.clouds.FarClouds;
import gtnhqol.catchup.f3.legacy.LegacyF3;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
//#endif

/** The NeoForge entry point: a client-only mod (it does nothing on a dedicated server). */
@Mod(value = Catchup.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(ModContainer container, IEventBus modBus) {
        Catchup.init(FMLPaths.CONFIGDIR.get());
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
        Catchup.load("the F3 panels", () -> F3.init(ModList.get().isLoaded("f3backport")));
        Catchup.load("the repeat key", () -> modBus.addListener((RegisterKeyMappingsEvent e) -> {
            if (Keys.repeatOn()) e.register(Keys.repeat());
        }));
        //#if 1.21.1
        Fog.otherRenderer = ModList.get().isLoaded("sodium") || ModList.get().isLoaded("embeddium");
        Catchup.load("the F3 entries shown with F3 closed", () -> NeoForge.EVENT_BUS.addListener(
                (RenderGuiEvent.Post e) -> LegacyF3.drawAlwaysOn(e.getGuiGraphics(), 0F)));
        Catchup.load("the clouds", () -> {
            Clouds.init(ModList.get().isLoaded("sodium") || ModList.get().isLoaded("embeddium"));
            modBus.addListener(NeoForgeClient::shaders);
        });
        //#endif
    }
    //#if 1.21.1

    private static void shaders(RegisterShadersEvent event) {
        FarClouds.setShader(null);
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(Catchup.MODID, "clouds"),
                    DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), FarClouds::setShader);
        } catch (IOException e) {
            Catchup.LOGGER.error("Could not load the cloud shader; the game's own clouds are used", e);
        }
    }
    //#endif
}
