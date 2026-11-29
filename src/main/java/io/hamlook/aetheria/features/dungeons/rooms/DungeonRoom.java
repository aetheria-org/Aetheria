package io.hamlook.aetheria.features.dungeons.rooms;

import net.minecraft.util.BlockPos;

/**
 * Simple immutable holder for a visited dungeon room.
 * Stores the room name, its short alias, its hash, the origin (minimum corner), the centre block position,
 * the dimensions in blocks, and whether the repo flags this room as a miniboss room.
 */
public class DungeonRoom {
    public final String name;
    public final String alias;
    public final String hash;
    public final BlockPos origin;
    public final BlockPos center;
    public final int width;
    public final int height;
    public final boolean isMinibossRoom;

    public DungeonRoom(String name, String alias, String hash, BlockPos origin, BlockPos center,
                       int width, int height, boolean isMinibossRoom) {
        this.name = name;
        this.alias = alias;
        this.hash = hash;
        this.origin = origin;
        this.center = center;
        this.width = width;
        this.height = height;
        this.isMinibossRoom = isMinibossRoom;
    }

    // room bounds include the wall blocks, so allow one extra block on the far side
    public boolean contains(double x, double z) {
        return x >= origin.getX() && x <= origin.getX() + width + 1
                && z >= origin.getZ() && z <= origin.getZ() + height + 1;
    }
}
