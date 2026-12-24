package gtnhqol.catchup.gameplay;

import gtnhqol.catchup.Catchup;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
//#if 1.21.1
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Leashable;
//#endif

/**
 * Leads as in 1.21.6: what you're leading can be tied to a mob and taken back, and shears cut the leads. On 1.21.1
 * boats take leads too. The server does the work; a client only answers that the click was used.
 */
public final class Leads {

    /** How far a lead stretches before these versions break it. */
    private static final float REACH = 10F;

    private Leads() {
    }

    /** A right-click on a mob or on something else with leads; null when the game's own handling should go on. */
    public static InteractionResult interact(Entity target, Player player, InteractionHand hand) {
        if (!target.isAlive() || player.isSpectator()) return null;
        ItemStack held = player.getItemInHand(hand);
        // naming and spawn eggs come first, as they do there
        if (target instanceof Mob && (held.getItem() instanceof SpawnEggItem
                || held.is(Items.NAME_TAG) && named(held))) {
            return null;
        }
        boolean client = target.level().isClientSide;
        if (Catchup.settings.leashMobs && player.isSecondaryUseActive() && tie(target, player)) {
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(Items.SHEARS) && Catchup.settings.shearsCut) {
            if (client ? isLed(target) : cut(target, player)) {
                if (!client) Shears.wear(held, player, hand);
                return InteractionResult.sidedSuccess(client);
            }
            if (target instanceof Mob mob && !player.isSecondaryUseActive()
                    && Shears.takeOff(mob, player, hand, held)) {
                return InteractionResult.sidedSuccess(client);
            }
        } else if (held.is(Items.LEAD) && Catchup.settings.leashMobs && takeOver(target, player, held)) {
            return InteractionResult.sidedSuccess(client);
        }
        return null;
    }

    private static boolean named(ItemStack tag) {
        //#if 1.20.1
        return tag.hasCustomHoverName();
        //#else
        return tag.has(DataComponents.CUSTOM_NAME);
        //#endif
    }

    /** Ties everything the player is leading to this one; on a client, only says whether that would happen. */
    private static boolean tie(Entity holder, Player player) {
        if (holder instanceof LivingEntity living && living.isBaby() || !canBeLed(holder, player)) return false;
        List<Entity> led = ledBy(holder, player);
        led.removeIf(other -> other == holder || other.distanceTo(holder) > REACH);
        if (led.isEmpty()) return false;
        if (holder.level() instanceof ServerLevel level) {
            for (Entity other : led) lead(other, holder);
            holder.gameEvent(GameEvent.ENTITY_INTERACT, player);
            holder.playSound(SoundEvents.LEASH_KNOT_PLACE, 1F, 1F);
            // a client without Catchup has guessed at the old click: put its lead and its inventory right
            level.getChunkSource().broadcast(holder, new ClientboundSetEntityLinkPacket(holder, holderOf(holder)));
            player.containerMenu.sendAllDataToRemote();
        }
        return true;
    }

    private static boolean canBeLed(Entity entity, Player player) {
        //#if 1.20.1
        // the game's check also says no to a mob that is on a lead already
        return entity instanceof Mob mob && (mob.getLeashHolder() != null || mob.canBeLeashed(player));
        //#else
        return entity instanceof Leashable leashable && leashable.canBeLeashed();
        //#endif
    }

    /** A lead used on something tied to a fence or to a mob moves it to the player. */
    private static boolean takeOver(Entity target, Player player, ItemStack lead) {
        Entity holder = holderOf(target);
        if (holder == null || holder instanceof Player || target.distanceTo(player) > REACH) return false;
        if (target.level().isClientSide) return true;
        drop(target);
        lead(target, player);
        removeIfEmpty(holder);
        lead.shrink(1);
        target.playSound(SoundEvents.LEASH_KNOT_PLACE, 1F, 1F);
        return true;
    }

    /** Whether this entity is on a lead or holds one. */
    public static boolean isLed(Entity entity) {
        return holderOf(entity) != null || !ledBy(entity, entity).isEmpty();
    }

    /** Cuts this entity's own lead and every lead tied to it, on the server; the leads drop. */
    public static boolean cut(Entity entity, Player player) {
        List<Entity> led = ledBy(entity, entity);
        Entity holder = holderOf(entity);
        if (holder == null && led.isEmpty()) return false;
        if (holder != null) {
            drop(entity);
            removeIfEmpty(holder);
        }
        for (Entity other : led) drop(other);
        entity.gameEvent(GameEvent.SHEAR, player);
        entity.level().playSound(null, entity.blockPosition(), SoundEvents.SHEEP_SHEAR,
                player != null ? player.getSoundSource() : entity.getSoundSource(), 1F, 1F);
        removeIfEmpty(entity);
        return true;
    }

    /** A fence knot with nothing left on it goes. */
    private static void removeIfEmpty(Entity entity) {
        if (entity instanceof LeashFenceKnotEntity && ledBy(entity, entity).isEmpty()) entity.discard();
    }

    /** What's near {@code center} on a lead that {@code holder} has. */
    private static List<Entity> ledBy(Entity center, Entity holder) {
        AABB area = AABB.ofSize(center.getBoundingBox().getCenter(), 32, 32, 32);
        return center.level().getEntitiesOfClass(Entity.class, area, entity -> holderOf(entity) == holder);
    }

    private static Entity holderOf(Entity entity) {
        //#if 1.20.1
        return entity instanceof Mob mob ? mob.getLeashHolder() : null;
        //#else
        return entity instanceof Leashable leashable ? leashable.getLeashHolder() : null;
        //#endif
    }

    private static void lead(Entity entity, Entity holder) {
        //#if 1.20.1
        ((Mob) entity).setLeashedTo(holder, true);
        //#else
        ((Leashable) entity).setLeashedTo(holder, true);
        //#endif
    }

    private static void drop(Entity entity) {
        //#if 1.20.1
        ((Mob) entity).dropLeash(true, true);
        //#else
        ((Leashable) entity).dropLeash(true, true);
        //#endif
    }
}
