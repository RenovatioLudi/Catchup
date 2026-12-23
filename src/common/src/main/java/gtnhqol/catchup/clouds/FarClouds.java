package gtnhqol.catchup.clouds;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.client.Clouds;
//#if 1.20.1
import com.mojang.blaze3d.vertex.BufferBuilder;
//#else
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
//#endif
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

/**
 * Clouds out to the Cloud Distance, fading to nothing there, as from 1.21.6. The game's cloud layer and texture
 * stay; only how far it is built and how it fades change.
 */
public final class FarClouds {

    /** The cloud layer's own size: cells of 12 by 4 by 12 blocks, built in squares of 8 by 8 cells. */
    private static final int CELL = 12;
    private static final int TILE = 8;
    private static final float TEXEL = 1.0F / 256.0F;
    private static final float INSET = 1.0F / 1024.0F;

    /** Set by the loader when the shader is (re)loaded. Null until then, and the game's clouds are used. */
    private static ShaderInstance shader;
    private static int builtDistance = -1;

    private FarClouds() {
    }

    public static void setShader(ShaderInstance loaded) {
        shader = loaded;
    }

    public static boolean active() {
        return shader != null && Catchup.settings.cloudsToHorizon && Clouds.available() && !ShaderPacks.inUse();
    }

    /** How far the clouds reach, in blocks. */
    public static float reach() {
        return Catchup.settings.cloudDistance * 16.0F;
    }

    /** True when the cloud mesh was built for another setting, so has to be built again. */
    public static boolean stale() {
        int distance = active() ? Catchup.settings.cloudDistance : 0;
        boolean changed = distance != builtDistance;
        builtDistance = distance;
        return changed;
    }

    /** The shader to draw the clouds with, set up for this frame. */
    public static ShaderInstance shader(ShaderInstance vanilla) {
        if (!active()) return vanilla;
        shader.safeGetUniform("CloudEnd").set(fadeEnd());
        return shader;
    }

    // blindness, darkness, boss fog and being inside a fluid draw the clouds in as they do the world
    private static float fadeEnd() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean fogged = minecraft.gameRenderer.getMainCamera().getFluidInCamera() != FogType.NONE
                || minecraft.gui.getBossOverlay().shouldCreateWorldFog()
                || minecraft.player != null && (minecraft.player.hasEffect(MobEffects.BLINDNESS)
                        || minecraft.player.hasEffect(MobEffects.DARKNESS));
        return fogged ? Math.min(reach(), RenderSystem.getShaderFogEnd()) : reach();
    }

    //#if 1.20.1
    public static BufferBuilder.RenderedBuffer build(BufferBuilder builder, double cellX, double height,
            double cellZ, Vec3 color) {
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        mesh(builder, cellX, height, cellZ, color);
        return builder.end();
    }
    //#else
    public static MeshData build(Tesselator tesselator, double cellX, double height, double cellZ, Vec3 color) {
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        mesh(builder, cellX, height, cellZ, color);
        return builder.buildOrThrow();
    }
    //#endif

    private static void mesh(BufferBuilder builder, double cellX, double height, double cellZ, Vec3 color) {
        int radius = Mth.ceil(reach() / CELL);
        int tiles = Mth.ceil(radius / (float) TILE);
        float bottom = (float) Math.floor(height / 4.0) * 4.0F;
        float u = Mth.floor(cellX) * TEXEL;
        float v = Mth.floor(cellZ) * TEXEL;
        float r = (float) color.x;
        float g = (float) color.y;
        float b = (float) color.z;
        boolean fancy = Minecraft.getInstance().options.getCloudsType() == CloudStatus.FANCY;
        Quads quads = new Quads(builder, u, v, r, g, b);

        for (int tx = -tiles; tx < tiles; tx++) {
            for (int tz = -tiles; tz < tiles; tz++) {
                float x = tx * TILE;
                float z = tz * TILE;
                // the nearest point of the square has to be inside the circle
                float nx = Math.max(x, Math.min(0, x + TILE));
                float nz = Math.max(z, Math.min(0, z + TILE));
                if (nx * nx + nz * nz > radius * radius) continue;

                if (!fancy) {
                    quads.flat(x, bottom, z, 1.0F, -1);
                    continue;
                }
                if (bottom > -5.0F) quads.flat(x, bottom, z, 0.7F, -1);
                if (bottom <= 5.0F) quads.flat(x, bottom + 4.0F - INSET, z, 1.0F, 1);
                // the walls, cell by cell, on the sides of this square that can face the camera
                for (int i = 0; i < TILE; i++) {
                    if (tx > -1) quads.wallX(x + i, bottom, z, x + i, -1);
                    if (tx <= 1) quads.wallX(x + i + 1.0F - INSET, bottom, z, x + i, 1);
                    if (tz > -1) quads.wallZ(x, bottom, z + i, z + i, -1);
                    if (tz <= 1) quads.wallZ(x, bottom, z + i + 1.0F - INSET, z + i, 1);
                }
            }
        }
    }

    /** Writes the faces; a wall takes the colour of the one texel its row of cells has along it. */
    private record Quads(BufferBuilder builder, float u, float v, float r, float g, float b) {

        void flat(float x, float y, float z, float shade, int up) {
            vertex(x, y, z + TILE, x, z + TILE, shade, 0, up, 0);
            vertex(x + TILE, y, z + TILE, x + TILE, z + TILE, shade, 0, up, 0);
            vertex(x + TILE, y, z, x + TILE, z, shade, 0, up, 0);
            vertex(x, y, z, x, z, shade, 0, up, 0);
        }

        void wallX(float x, float y, float z, float cell, int side) {
            float at = cell + 0.5F;
            vertex(x, y, z + TILE, at, z + TILE, 0.9F, side, 0, 0);
            vertex(x, y + 4.0F, z + TILE, at, z + TILE, 0.9F, side, 0, 0);
            vertex(x, y + 4.0F, z, at, z, 0.9F, side, 0, 0);
            vertex(x, y, z, at, z, 0.9F, side, 0, 0);
        }

        void wallZ(float x, float y, float z, float cell, int side) {
            float at = cell + 0.5F;
            vertex(x, y + 4.0F, z, x, at, 0.8F, 0, 0, side);
            vertex(x + TILE, y + 4.0F, z, x + TILE, at, 0.8F, 0, 0, side);
            vertex(x + TILE, y, z, x + TILE, at, 0.8F, 0, 0, side);
            vertex(x, y, z, x, at, 0.8F, 0, 0, side);
        }

        private void vertex(float x, float y, float z, float cellX, float cellZ, float shade, int nx, int ny, int nz) {
            //#if 1.20.1
            builder.vertex(x, y, z).uv(cellX * TEXEL + u, cellZ * TEXEL + v)
                    .color(r * shade, g * shade, b * shade, 0.8F).normal(nx, ny, nz).endVertex();
            //#else
            builder.addVertex(x, y, z).setUv(cellX * TEXEL + u, cellZ * TEXEL + v)
                    .setColor(r * shade, g * shade, b * shade, 0.8F).setNormal(nx, ny, nz);
            //#endif
        }
    }
}
