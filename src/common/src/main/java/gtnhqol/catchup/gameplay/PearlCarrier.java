package gtnhqol.catchup.gameplay;

import net.minecraft.nbt.ListTag;

/** A player holding saved pearls: those read and not yet put in the world, and those that left with the player. */
public interface PearlCarrier {

    ListTag catchup$takePearls();

    ListTag catchup$departed();
}
