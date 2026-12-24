package gtnhqol.catchup.gameplay;

import gtnhqol.catchup.gameplay.mixin.HorseInventoryAccessor;
import gtnhqol.catchup.gameplay.mixin.PigSteeringAccessor;
import gtnhqol.catchup.gameplay.mixin.StriderSteeringAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gameevent.GameEvent;
//#if 1.20.1
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.Horse;
//#else
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
//#endif

/** Shears take off what a mob wears, as in 1.21.6: armor or carpet first, then the saddle. */
public final class Shears {

    private Shears() {
    }

    public static void wear(ItemStack shears, Player player, InteractionHand hand) {
        //#if 1.20.1
        shears.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        //#else
        shears.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        //#endif
    }

    /** Takes one thing off; false when there's nothing shears can take. */
    static boolean takeOff(Mob mob, Player player, InteractionHand hand, ItemStack shears) {
        // wolf armor has the game's own rule, and a ridden mob keeps its saddle
        if (mob instanceof Wolf || mob.isVehicle()) return false;
        boolean client = mob.level().isClientSide;
        ItemStack taken = null;
        SoundEvent sound = null;
        if (mob instanceof AbstractHorse horse) {
            if (client) return horse.isSaddled() || wearsArmor(horse);
            Container inventory = ((HorseInventoryAccessor) horse).catchup$inventory();
            //#if 1.20.1
            if (horse instanceof Horse || horse instanceof Llama) {
                ItemStack armor = inventory.getItem(1);
                if (removable(armor, player)) {
                    taken = armor.copy();
                    inventory.setItem(1, ItemStack.EMPTY);
                }
            }
            //#else
            ItemStack armor = horse.getBodyArmorItem();
            if (removable(armor, player)) {
                taken = armor.copy();
                horse.setBodyArmorItem(ItemStack.EMPTY);
            }
            //#endif
            if (taken != null) {
                //#if 1.20.1
                sound = horse instanceof Llama ? SoundEvents.LLAMA_SWAG : SoundEvents.HORSE_ARMOR;
                //#else
                sound = horse instanceof Llama ? SoundEvents.LLAMA_SWAG.value() : SoundEvents.HORSE_ARMOR;
                //#endif
            } else if (removable(inventory.getItem(0), player)) {
                taken = inventory.getItem(0).copy();
                inventory.setItem(0, ItemStack.EMPTY);
                sound = SoundEvents.HORSE_SADDLE;
            }
        } else if (mob instanceof Pig pig && pig.isSaddled()) {
            if (client) return true;
            ((PigSteeringAccessor) pig).catchup$steering().setSaddle(false);
            taken = new ItemStack(Items.SADDLE);
            sound = SoundEvents.PIG_SADDLE;
        } else if (mob instanceof Strider strider && strider.isSaddled()) {
            if (client) return true;
            ((StriderSteeringAccessor) strider).catchup$steering().setSaddle(false);
            taken = new ItemStack(Items.SADDLE);
            sound = SoundEvents.STRIDER_SADDLE;
        }
        if (taken == null) return false;
        wear(shears, player, hand);
        mob.gameEvent(GameEvent.SHEAR, player);
        mob.spawnAtLocation(taken, mob.getBbHeight());
        mob.playSound(sound, 1F, 1F);
        return true;
    }

    private static boolean wearsArmor(AbstractHorse horse) {
        //#if 1.20.1
        return horse instanceof Llama llama ? llama.getSwag() != null
                : !horse.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        //#else
        return !horse.getBodyArmorItem().isEmpty();
        //#endif
    }

    /** Curse of Binding holds it on, except for a creative player. */
    private static boolean removable(ItemStack stack, Player player) {
        if (stack.isEmpty()) return false;
        //#if 1.20.1
        return player.isCreative() || !EnchantmentHelper.hasBindingCurse(stack);
        //#else
        return player.isCreative() || !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
        //#endif
    }
}
