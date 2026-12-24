package gtnhqol.catchup.gameplay.mixin;

import gtnhqol.catchup.Catchup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
//#if 1.20.1
import net.minecraft.world.InteractionResult;
//#endif
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Horses, donkeys and mules eat carrots (1.21.6): 3 health, a minute of growth, 3 temper. Llamas and camels have
 * their own food and don't come through here.
 */
@Mixin(AbstractHorse.class)
public abstract class HorseCarrotMixin {

    @Shadow
    private void eating() {
    }
    //#if 1.20.1

    @Shadow
    protected abstract boolean handleEating(Player player, ItemStack stack);
    //#endif

    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    private void catchup$carrotIsFood(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        // the server's answer alone: a client on a server without this must not take the carrot itself
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (Catchup.settings.horseCarrots && stack.is(Items.CARROT) && !horse.level().isClientSide
                && !(horse instanceof ZombieHorse)) {
            cir.setReturnValue(true);
        }
    }
    //#if 1.20.1

    /** This version takes the food even when eating it did nothing; a carrot is only taken when it did. */
    @Inject(method = "fedFood", at = @At("HEAD"), cancellable = true)
    private void catchup$keepCarrot(Player player, ItemStack stack, CallbackInfoReturnable<InteractionResult> cir) {
        if (!Catchup.settings.horseCarrots || !stack.is(Items.CARROT)) return;
        AbstractHorse horse = (AbstractHorse) (Object) this;
        boolean used = handleEating(player, stack);
        if (used && !player.getAbilities().instabuild) stack.shrink(1);
        cir.setReturnValue(used ? InteractionResult.sidedSuccess(horse.level().isClientSide) : InteractionResult.PASS);
    }
    //#endif

    @Inject(method = "handleEating", at = @At("HEAD"), cancellable = true)
    private void catchup$eatCarrot(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!Catchup.settings.horseCarrots || !stack.is(Items.CARROT)) return;
        AbstractHorse horse = (AbstractHorse) (Object) this;
        boolean client = horse.level().isClientSide;
        boolean used = false;
        if (horse.getHealth() < horse.getMaxHealth()) {
            horse.heal(3F);
            used = true;
        }
        if (horse.isBaby()) {
            horse.level().addParticle(ParticleTypes.HAPPY_VILLAGER, horse.getRandomX(1), horse.getRandomY() + 0.5,
                    horse.getRandomZ(1), 0, 0, 0);
            if (!client) {
                horse.ageUp(60);
                used = true;
            }
        }
        if ((used || !horse.isTamed()) && horse.getTemper() < horse.getMaxTemper() && !client) {
            horse.modifyTemper(3);
            used = true;
        }
        if (used) {
            eating();
            horse.gameEvent(GameEvent.EAT);
        }
        cir.setReturnValue(used);
    }
}
