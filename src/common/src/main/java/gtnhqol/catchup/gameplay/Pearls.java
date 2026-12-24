package gtnhqol.catchup.gameplay;

import gtnhqol.catchup.Catchup;
import gtnhqol.catchup.gameplay.mixin.ProjectileOwnerAccessor;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.ChunkPos;

/**
 * Ender pearls keep their chunk loaded while their owner is online, and leave and come back with the owner, as in
 * 1.21.2. They are saved under the same names as there, so the world carries them on to a newer version.
 */
public final class Pearls {

    private static final String LIST = "ender_pearls";
    private static final String DIMENSION = "ender_pearl_dimension";

    /** How long one ticket lasts, in ticks; a flying or waiting pearl renews it before it runs out. */
    public static final int TICKET_TICKS = 40;

    private static final TicketType<ChunkPos> TICKET =
            TicketType.create("catchup_ender_pearl", Comparator.comparingLong(ChunkPos::toLong), TICKET_TICKS);

    private Pearls() {
    }

    /** The online player who threw this pearl, or null. */
    public static ServerPlayer owner(ThrownEnderpearl pearl) {
        UUID uuid = ((ProjectileOwnerAccessor) pearl).catchup$ownerUUID();
        MinecraftServer server = pearl.level().getServer();
        return uuid == null || server == null ? null : server.getPlayerList().getPlayer(uuid);
    }

    /** Loads the pearl's chunk and the ones around it, so the pearl itself keeps ticking. */
    public static void load(ServerLevel level, ChunkPos chunk) {
        level.resetEmptyTime();
        level.getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk);
    }

    private static List<? extends ThrownEnderpearl> of(ServerPlayer player, ServerLevel level) {
        UUID uuid = player.getUUID();
        return level.getEntities(EntityType.ENDER_PEARL,
                pearl -> !pearl.isRemoved() && uuid.equals(((ProjectileOwnerAccessor) pearl).catchup$ownerUUID()));
    }

    public static void save(ServerPlayer player, CompoundTag data) {
        if (!Catchup.settings.pearlChunks) return;
        ListTag list = inWorld(player);
        list.addAll(((PearlCarrier) player).catchup$departed());
        if (!list.isEmpty()) data.put(LIST, list);
    }

    private static ListTag inWorld(ServerPlayer player) {
        ListTag list = new ListTag();
        for (ServerLevel level : player.server.getAllLevels()) {
            for (ThrownEnderpearl pearl : of(player, level)) {
                CompoundTag saved = new CompoundTag();
                if (pearl.save(saved)) {
                    saved.putString(DIMENSION, level.dimension().location().toString());
                    list.add(saved);
                }
            }
        }
        return list;
    }

    /**
     * After the player is saved on the way out: their pearls leave the world with them. The player keeps a copy, so
     * a save that comes later still has them.
     */
    public static void leave(ServerPlayer player) {
        if (!Catchup.settings.pearlChunks) return;
        ((PearlCarrier) player).catchup$departed().addAll(inWorld(player));
        for (ServerLevel level : player.server.getAllLevels()) {
            for (ThrownEnderpearl pearl : List.copyOf(of(player, level))) {
                pearl.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER);
            }
        }
    }

    /** The saved pearls in a player's data, to be put back once the player is in the world. */
    public static ListTag read(CompoundTag data) {
        return data.getList(LIST, Tag.TAG_COMPOUND);
    }

    public static void restore(ServerPlayer player, ListTag pearls) {
        for (int i = 0; i < pearls.size(); i++) {
            CompoundTag saved = pearls.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(saved.getString(DIMENSION));
            ServerLevel level = id == null ? null
                    : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
            if (level == null) continue;
            Entity pearl = EntityType.loadEntityRecursive(saved, level, entity -> entity);
            if (pearl == null) {
                Catchup.LOGGER.warn("Could not bring back an ender pearl of {}", player.getScoreboardName());
                continue;
            }
            // 1.21.1 takes the owner to another dimension only while the pearl knows the player
            if (pearl instanceof Projectile projectile) projectile.setOwner(player);
            load(level, new ChunkPos(pearl.blockPosition()));
            level.addWithUUID(pearl);
        }
    }
}
