package io.hamlook.aetheria.features.dungeons.mobhighlights;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.events.ASMWorldUnloadEvent;
import io.hamlook.aetheria.events.DungeonRoomEvent;
import io.hamlook.aetheria.features.dungeons.rooms.DungeonRoom;
import io.hamlook.aetheria.features.dungeons.rooms.DungeonRoomDetector;
import io.hamlook.aetheria.features.dungeons.rooms.secret.SecretRoom;
import io.hamlook.aetheria.features.dungeons.rooms.secret.SecretTracker;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.compat.EntityCompat;
import io.hamlook.aetheria.utils.compat.ItemCompatKt;
import io.hamlook.aetheria.utils.compat.SkullProfile;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RegisterEvents
public final class FelSkull {

    private static final String TEXTURE_HTTP =
            "e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2E1OWJiMGE3YTMyOTY1YjNkOTBkOGVhZmE4OTlkMTgzNWY0MjQ1MDllYWRkNGU2YjcwOWFkYTUwYjljZiJ9fX0=";
    private static final String TEXTURE_HTTPS =
            "e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHBzOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdhNTliYjBhN2EzMjk2NWIzZDkwZDhlYWZhODk5ZDE4MzVmNDI0NTA5ZWFkZDRlNmI3MDlhZGE1MGI5Y2YifX19";
    private static final int MIN_SKULL_Y = 61;
    private static final int MAX_SKULL_Y = 73;
    private static final Map<BlockPos, Boolean> SKULLS = new ConcurrentHashMap<>();
    private static final Map<BlockPos, Boolean> STARRED = new ConcurrentHashMap<>();

    public static boolean matches(ItemStack stack) {
        SkullProfile profile = ItemCompatKt.skullProfile(stack);
        if (profile == null) return false;
        return TEXTURE_HTTP.equals(profile.textureValue) || TEXTURE_HTTPS.equals(profile.textureValue);
    }

    public static boolean isSkull(EntityArmorStand stand) {
        return Boolean.TRUE.equals(SKULLS.get(key(stand)));
    }

    public static void remember(EntityArmorStand stand) {
        BlockPos pos = key(stand);
        SKULLS.put(pos, Boolean.TRUE);
        STARRED.put(pos, predictedStarred(pos));
    }

    public static boolean isStarred(EntityArmorStand stand) {
        Boolean starred = STARRED.get(key(stand));
        return starred == null || starred;
    }

    @HandleEvent
    public void onRoomCleared(DungeonRoomEvent event) {
        if (event.type != DungeonRoomEvent.Type.ROOM_CLEARED) return;
        STARRED.entrySet().removeIf(entry -> Boolean.TRUE.equals(entry.getValue())
                && event.room.contains(entry.getKey().getX(), entry.getKey().getZ()));
    }

    @HandleEvent
    public void onWorldUnload(ASMWorldUnloadEvent event) {
        clear();
    }

    public static void clear() {
        SKULLS.clear();
        STARRED.clear();
    }

    private static boolean predictedStarred(BlockPos pos) {
        if (pos.getY() < MIN_SKULL_Y || pos.getY() > MAX_SKULL_Y) return false;

        DungeonRoom room = roomAt(pos.getX(), pos.getZ());
        if (room != null && room.isMinibossRoom) return false;

        SecretRoom secretRoom = SecretTracker.roomAt(pos.getX(), pos.getZ());
        return secretRoom == null || !secretRoom.cleared();
    }

    private static DungeonRoom roomAt(double x, double z) {
        for (DungeonRoom room : DungeonRoomDetector.getVisitedRooms()) {
            if (room.contains(x, z)) return room;
        }
        return null;
    }

    private static BlockPos key(EntityArmorStand stand) {
        return new BlockPos((int) Math.floor(EntityCompat.getPosX(stand)),
                (int) Math.floor(EntityCompat.getPosY(stand)),
                (int) Math.floor(EntityCompat.getPosZ(stand)));
    }
}
