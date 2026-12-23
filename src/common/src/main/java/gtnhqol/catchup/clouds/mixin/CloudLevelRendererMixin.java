package gtnhqol.catchup.clouds.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexBuffer;
import gtnhqol.catchup.clouds.FarClouds;
//#if 1.20.1
import com.mojang.blaze3d.vertex.BufferBuilder;
//#else
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
//#endif
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Builds the longer cloud layer and draws it with the shader that fades it out. */
@Mixin(LevelRenderer.class)
public abstract class CloudLevelRendererMixin {

    @Shadow private boolean generateClouds;

    @Inject(method = "renderClouds", at = @At("HEAD"))
    private void catchup$changed(CallbackInfo ci) {
        if (FarClouds.stale()) generateClouds = true;
    }

    @Inject(method = "buildClouds", at = @At("HEAD"), cancellable = true)
    //#if 1.20.1
    private void catchup$build(BufferBuilder source, double x, double y, double z, Vec3 color,
            CallbackInfoReturnable<BufferBuilder.RenderedBuffer> cir) {
    //#else
    private void catchup$build(Tesselator source, double x, double y, double z, Vec3 color,
            CallbackInfoReturnable<MeshData> cir) {
    //#endif
        if (FarClouds.active()) cir.setReturnValue(FarClouds.build(source, x, y, z, color));
    }

    @WrapOperation(method = "renderClouds", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"))
    private void catchup$draw(VertexBuffer buffer, Matrix4f view, Matrix4f projection, ShaderInstance shader,
            Operation<Void> original) {
        original.call(buffer, view, projection, FarClouds.shader(shader));
    }
}
