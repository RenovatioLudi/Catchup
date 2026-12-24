package gtnhqol.catchup.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import gtnhqol.catchup.Catchup;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FogType;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * The newer fog on the older game, whose shaders only know one band at the render distance. Two things are added to
 * them as they are compiled: the thin haze of 1.21.6 that thickens in rain, and the far edge fading into the sky
 * behind it (26.4's "Improved Fog").
 */
public final class Fog {

    /** Set at start when another mod draws the terrain with its own shaders. */
    public static boolean otherRenderer;

    public static float hazeStart;
    public static float hazeEnd;
    public static boolean edge;

    private static float rain;
    private static double lastTime;
    private static ClientLevel lastLevel;
    private static RenderTarget sky;

    private Fog() {
    }

    /** Follows the game's own fog setup: {@code terrain} is false for the sky's and for no fog at all. */
    public static void setup(Camera camera, boolean terrain, boolean foggy, float partialTick) {
        hazeStart = 0;
        hazeEnd = 0;
        edge = false;
        if (!terrain || foggy || otherRenderer || camera.getFluidInCamera() != FogType.NONE) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || blinded(camera.getEntity())) return;
        edge = Catchup.settings.improvedFogOption && Catchup.settings.improvedFog;
        if (!Catchup.settings.newerFog || level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return;

        BlockPos pos = camera.getBlockPosition();
        float light = Math.max(0F, Math.min(1F, (level.getBrightness(LightLayer.SKY, pos) - 8F) / 7F));
        float target = level.getRainLevel(partialTick) * light
                * (level.getBiome(pos).value().hasPrecipitation() ? 1F : 0.5F);
        double now = level.getGameTime() + (double) partialTick;
        if (level != lastLevel) {
            rain = target;
        } else {
            rain += (target - rain) * (float) Math.max(0, Math.min(1, (now - lastTime) * 0.2));
        }
        lastLevel = level;
        lastTime = now;
        hazeStart = -160F * rain;
        hazeEnd = Math.max(96F, 1024F - 256F * rain);
    }

    private static boolean blinded(Entity entity) {
        return entity instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS));
    }

    /** Keeps a copy of the sky, taken before the terrain covers it. */
    public static void captureSky() {
        if (!edge) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        // a world drawn into another target (a portal, a camera) has no copy to fade into
        if (GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) != main.frameBufferId) {
            edge = false;
            return;
        }
        if (sky == null) {
            sky = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        } else if (sky.width != main.width || sky.height != main.height) {
            sky.resize(main.width, main.height, Minecraft.ON_OSX);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, sky.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);
    }

    public static int skyTexture() {
        return sky == null ? -1 : sky.getColorTextureId();
    }

    private static final String LINEAR_FOG =
            "vec4 linear_fog(vec4 inColor, float vertexDistance, float fogStart, float fogEnd, vec4 fogColor) {";
    private static final String FRAGMENT =
            "fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);";

    private static final String HAZE = """
            uniform vec2 CatchupHaze;
            vec4 linear_fog(vec4 inColor, float vertexDistance, float fogStart, float fogEnd, vec4 fogColor) {
                if (CatchupHaze.y > CatchupHaze.x) {
                    float band = vertexDistance <= fogStart ? 0.0
                            : vertexDistance < fogEnd ? smoothstep(fogStart, fogEnd, vertexDistance) : 1.0;
                    float haze = clamp((vertexDistance - CatchupHaze.x) / (CatchupHaze.y - CatchupHaze.x), 0.0, 1.0);
                    return vec4(mix(inColor.rgb, fogColor.rgb, max(band, haze) * fogColor.a), inColor.a);
                }
            """;

    private static final String EDGE = """
            uniform float CatchupEdge;
            uniform sampler2D CatchupSky;
            vec4 catchupEdge(vec4 fogColor, float vertexDistance) {
                if (CatchupEdge < 0.5) return fogColor;
                float band = vertexDistance <= FogStart ? 0.0
                        : vertexDistance < FogEnd ? smoothstep(FogStart, FogEnd, vertexDistance) : 1.0;
                if (CatchupHaze.y > CatchupHaze.x) {
                    float haze = clamp((vertexDistance - CatchupHaze.x) / (CatchupHaze.y - CatchupHaze.x), 0.0, 1.0);
                    band = max(band, smoothstep(0.9, 1.0, haze));
                }
                return vec4(mix(fogColor.rgb, texelFetch(CatchupSky, ivec2(gl_FragCoord.xy), 0).rgb, band), fogColor.a);
            }
            """;

    /** Adds the two to a shader's source, where it has the game's own fog in it. */
    public static void patch(List<String> source) {
        boolean haze = false;
        for (int i = 0; i < source.size(); i++) {
            String part = source.get(i);
            if (part.contains(LINEAR_FOG)) {
                part = part.replace(LINEAR_FOG, HAZE);
                haze = true;
            }
            if (haze && part.contains(FRAGMENT) && part.contains("void main()")) {
                part = part.replace("void main()", EDGE + "void main()").replace(FRAGMENT,
                        "fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, "
                                + "catchupEdge(FogColor, vertexDistance));");
            }
            source.set(i, part);
        }
    }
}
