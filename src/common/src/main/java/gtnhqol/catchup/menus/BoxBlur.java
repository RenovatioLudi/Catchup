package gtnhqol.catchup.menus;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import gtnhqol.catchup.Catchup;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostPass;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/** The newer menu blur: a box blur across and down, three times, at the radius, half of it and a quarter. */
public final class BoxBlur {

    private static boolean available = true;
    private static RenderTarget swap;
    private static PostPass across;
    private static PostPass down;
    private static int builtWidth;
    private static int builtHeight;
    private static RenderTarget builtOn;

    private BoxBlur() {
    }

    /** Call once from each loader's client start: another blur mod does its own. */
    public static void init(boolean otherBlurMod) {
        available = !otherBlurMod;
    }

    public static boolean available() {
        return available;
    }

    /** Blurs the screen as drawn so far. */
    static void apply(int radius) {
        if (!available || radius < 1) return;
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getMainRenderTarget();
        int filter = main.filterMode;
        try {
            prepare(minecraft, main);
            // the state the game sets before its own post effects; the passes do not set it themselves
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            main.setFilterMode(GL11.GL_LINEAR);
            for (int divisor = 1; divisor <= 4; divisor *= 2) {
                float r = Math.round(radius / (float) divisor);
                run(across, r, 1.0F / main.width, 0.0F);
                run(down, r, 0.0F, 1.0F / main.height);
            }
        } catch (IOException | RuntimeException e) {
            Catchup.LOGGER.error("The menu blur failed and is off until the game restarts", e);
            available = false;
        } finally {
            main.setFilterMode(filter);
            main.bindWrite(true);
            RenderSystem.enableDepthTest();
        }
    }

    private static void run(PostPass pass, float radius, float x, float y) {
        pass.getEffect().safeGetUniform("Radius").set(radius);
        pass.getEffect().safeGetUniform("BlurDir").set(x, y);
        pass.process(0.0F);
    }

    private static void prepare(Minecraft minecraft, RenderTarget main) throws IOException {
        if (down != null && builtOn == main && main.width == builtWidth && main.height == builtHeight) return;
        close();
        swap = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        swap.setFilterMode(GL11.GL_LINEAR);
        across = pass(minecraft, main, swap);
        down = pass(minecraft, swap, main);
        builtOn = main;
        builtWidth = main.width;
        builtHeight = main.height;
    }

    private static PostPass pass(Minecraft minecraft, RenderTarget in, RenderTarget out) throws IOException {
        PostPass pass = new PostPass(minecraft.getResourceManager(), "catchup_box_blur", in, out);
        pass.setOrthoMatrix(new Matrix4f().setOrtho(0.0F, out.width, 0.0F, out.height, 0.1F, 1000.0F));
        return pass;
    }

    private static void close() {
        if (across != null) across.close();
        if (down != null) down.close();
        if (swap != null) swap.destroyBuffers();
        across = null;
        down = null;
        swap = null;
    }
}
