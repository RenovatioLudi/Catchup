package gtnhqol.catchup.mixin;

import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import gtnhqol.catchup.client.Fog;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GlslPreprocessor.class)
public abstract class GlslFogMixin {

    @Inject(method = "process", at = @At("RETURN"))
    private void catchup$fog(String source, CallbackInfoReturnable<List<String>> cir) {
        if (!Fog.otherRenderer) Fog.patch(cir.getReturnValue());
    }
}
