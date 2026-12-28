package gtnhqol.catchup.forge;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.Clouds;
import gtnhqol.catchup.client.Fog;
import gtnhqol.catchup.client.ConfigScreen;
import gtnhqol.catchup.client.Keys;
import gtnhqol.catchup.clouds.FarClouds;
import gtnhqol.catchup.f3.F3;
import gtnhqol.catchup.f3.legacy.LegacyF3;
import gtnhqol.catchup.menus.BoxBlur;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkConstants;

/** The Forge 1.20.1 entry point. A dedicated server only reads the settings, for the changes to the game's rules. */
@Mod(Catchup.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        // a server may have the mod or not: either way anyone can join
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (a, b) -> true));
        Catchup.init(FMLPaths.CONFIGDIR.get());
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        Client.init(FMLJavaModLoadingContext.get().getModEventBus());
    }

    /** Kept in its own class so a server never loads the client classes it names. */
    private static final class Client {
        static void init(IEventBus modBus) {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
            Catchup.load("the F3 panels", Client::f3);
            Catchup.load("the repeat key", () -> modBus.addListener((RegisterKeyMappingsEvent e) -> {
                if (Keys.repeatOn()) e.register(Keys.repeat());
            }));
            Fog.otherRenderer = ModList.get().isLoaded("embeddium") || ModList.get().isLoaded("rubidium");
            Catchup.load("the clouds", () -> {
                Clouds.init(ModList.get().isLoaded("embeddium") || ModList.get().isLoaded("rubidium"));
                modBus.addListener(Client::shaders);
            });
            Catchup.load("the menu blur", () -> BoxBlur.init(ModList.get().isLoaded("blur")));
        }

        private static void shaders(RegisterShadersEvent event) {
            FarClouds.setShader(null);
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(),
                        new ResourceLocation(Catchup.MODID, "clouds"),
                        DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), FarClouds::setShader);
            } catch (IOException e) {
                Catchup.LOGGER.error("Could not load the cloud shader; the game's own clouds are used", e);
            }
        }

        private static void f3() {
            F3.init(ModList.get().isLoaded("f3backport"));
            MinecraftForge.EVENT_BUS.addListener((RenderGuiEvent.Post e) ->
                    LegacyF3.drawAlwaysOn(e.getGuiGraphics(), e.getPartialTick()));
            // Forge draws the debug columns itself; take them last, with what other mods added
            LegacyF3.columnsFromEvent = true;
            MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (CustomizeGuiOverlayEvent.DebugText e) -> {
                if (LegacyF3.overlayOpen() && LegacyF3.draw(e.getGuiGraphics(), e.getLeft(), e.getRight())) {
                    e.getLeft().clear();
                    e.getRight().clear();
                }
            });
        }
    }
}
