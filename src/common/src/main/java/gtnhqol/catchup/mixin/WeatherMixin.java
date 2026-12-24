package gtnhqol.catchup.mixin;

import gtnhqol.catchup.client.Weather;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Rain and snow out to the chosen radius; the splashes on the ground follow it. */
@Mixin(LevelRenderer.class)
public abstract class WeatherMixin {

    // once a radius is chosen it decides the splashes, not the graphics setting's halving of the rain
    @ModifyConstant(method = "tickRain", constant = @Constant(floatValue = 2.0F, ordinal = 0))
    private float catchup$fastRain(float vanilla) {
        return Weather.radius(0) == 0 ? vanilla : 1.0F;
    }

    // the game's two radii: 5 for fast graphics, 10 otherwise
    @ModifyConstant(method = "renderSnowAndRain", constant = {@Constant(intValue = 5), @Constant(intValue = 10)})
    private int catchup$radius(int vanilla) {
        return Weather.radius(vanilla);
    }

    @ModifyConstant(method = "tickRain", constant = @Constant(floatValue = 100.0F))
    private float catchup$splashes(float vanilla) {
        int radius = Weather.radius(0);
        return radius == 0 ? vanilla : 0.225F * (2 * radius + 1) * (2 * radius + 1);
    }

    @ModifyConstant(method = "tickRain", constant = @Constant(intValue = 21))
    private int catchup$span(int vanilla) {
        return 2 * Weather.radius(10) + 1;
    }

    // only the two offsets; the later tens bound the height
    @ModifyConstant(method = "tickRain", constant = {@Constant(intValue = 10, ordinal = 0),
            @Constant(intValue = 10, ordinal = 1)})
    private int catchup$offset(int vanilla) {
        return Weather.radius(vanilla);
    }
}
