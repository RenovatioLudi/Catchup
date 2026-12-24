package gtnhqol.catchup.gameplay.mixin;

import java.util.UUID;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Projectile.class)
public interface ProjectileOwnerAccessor {

    @Accessor("ownerUUID")
    UUID catchup$ownerUUID();
}
