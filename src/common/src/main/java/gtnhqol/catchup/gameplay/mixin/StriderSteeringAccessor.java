package gtnhqol.catchup.gameplay.mixin;

import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.monster.Strider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Strider.class)
public interface StriderSteeringAccessor {

    @Accessor("steering")
    ItemBasedSteering catchup$steering();
}
