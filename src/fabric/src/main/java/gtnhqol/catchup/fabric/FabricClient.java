package gtnhqol.catchup.fabric;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.Keys;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//#endif
import gtnhqol.catchup.f3.F3;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
//#if <=1.21.1
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import gtnhqol.catchup.client.Clouds;
import gtnhqol.catchup.client.Fog;
import gtnhqol.catchup.clouds.FarClouds;
import gtnhqol.catchup.f3.legacy.LegacyF3;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.resources.ResourceLocation;
//#endif
//#if 1.20.1
import gtnhqol.catchup.menus.BoxBlur;
//#endif

/** The Fabric entry point (fabric.mod.json, "client"). */
public final class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricLoader loader = FabricLoader.getInstance();
        Catchup.load("the F3 panels", () -> F3.init(loader.isModLoaded("f3backport")));
        Catchup.load("the repeat key", () -> {
            if (Keys.repeatOn()) {
                //#if <=1.21.1
                KeyBindingHelper.registerKeyBinding(Keys.repeat());
                //#else
                KeyMappingHelper.registerKeyMapping(Keys.repeat());
                //#endif
            }
        });
        //#if <=1.21.1
        boolean otherRenderer = loader.isModLoaded("sodium") || loader.isModLoaded("embeddium")
                || loader.isModLoaded("vulkanmod");
        Fog.otherRenderer = otherRenderer;
        Catchup.load("the F3 entries shown with F3 closed", () ->
                HudRenderCallback.EVENT.register((graphics, delta) -> LegacyF3.drawAlwaysOn(graphics, 0F)));
        Catchup.load("the clouds", () -> {
            Clouds.init(otherRenderer);
            CoreShaderRegistrationCallback.EVENT.register(context ->
                    context.register(cloudShader(), DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL, FarClouds::setShader));
        });
        //#endif
        //#if 1.20.1
        Catchup.load("the menu blur", () -> BoxBlur.init(loader.isModLoaded("blur")));
        //#endif
    }
    //#if 1.20.1

    private static ResourceLocation cloudShader() {
        return new ResourceLocation(Catchup.MODID, "clouds");
    }
    //#elif 1.21.1

    private static ResourceLocation cloudShader() {
        return ResourceLocation.fromNamespaceAndPath(Catchup.MODID, "clouds");
    }
    //#endif
}
