package gtnhqol.catchup.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import gtnhqol.catchup.client.Fog;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sets the added fog's values whenever a shader that has them is put to use. */
@Mixin(ShaderInstance.class)
public abstract class ShaderFogMixin {

    @Shadow @Final private int programId;
    @Shadow @Final private String name;

    @Unique private boolean catchup$looked;
    @Unique private int catchup$haze;
    @Unique private int catchup$edge;
    @Unique private int catchup$sky;

    @Inject(method = "apply", at = @At("TAIL"))
    private void catchup$fog(CallbackInfo ci) {
        // another renderer draws the terrain, and one of them (VulkanMod) has no OpenGL to ask
        if (Fog.otherRenderer) return;
        if (!catchup$looked) {
            catchup$looked = true;
            catchup$haze = GL20.glGetUniformLocation(programId, "CatchupHaze");
            catchup$edge = GL20.glGetUniformLocation(programId, "CatchupEdge");
            catchup$sky = GL20.glGetUniformLocation(programId, "CatchupSky");
        }
        if (catchup$haze >= 0) {
            // far clouds would vanish into the haze; the newer game leaves them out of it too
            boolean clouds = name.endsWith("clouds");
            GL20.glUniform2f(catchup$haze, clouds ? 0 : Fog.hazeStart, clouds ? 0 : Fog.hazeEnd);
        }
        if (catchup$edge < 0) return;
        // only the terrain fades into the sky
        boolean on = Fog.edge && Fog.skyTexture() != -1 && (name.endsWith("rendertype_solid")
                || name.endsWith("rendertype_cutout") || name.endsWith("rendertype_cutout_mipped")
                || name.endsWith("rendertype_translucent") || name.endsWith("rendertype_tripwire"));
        GL20.glUniform1f(catchup$edge, on ? 1 : 0);
        GL20.glUniform1i(catchup$sky, 11);
        if (on) {
            int active = GlStateManager._getActiveTexture();
            RenderSystem.activeTexture(GL13.GL_TEXTURE0 + 11);
            RenderSystem.bindTexture(Fog.skyTexture());
            RenderSystem.activeTexture(active);
        }
    }
}
