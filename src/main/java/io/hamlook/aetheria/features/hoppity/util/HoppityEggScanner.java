package io.hamlook.aetheria.features.hoppity.util;

import io.hamlook.aetheria.features.hoppity.data.ActiveEgg;
import io.hamlook.aetheria.features.hoppity.data.HoppityData;
import io.hamlook.aetheria.features.hoppity.data.HoppityEggType;
import io.hamlook.aetheria.utils.compat.EntityCompat;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.WorldCompat;
import io.hamlook.aetheria.utils.data.SkyblockData;
import io.hamlook.aetheria.utils.item.ItemUtils;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class HoppityEggScanner {

    private static final double STAND_XZ_OFFSET = 0.5;
    private static final double STAND_Y_OFFSET = -1.44;
    private static final double XZ_TOLERANCE = 1.0;
    private static final double Y_TOLERANCE = 1.5;

    private HoppityEggScanner() {
    }

    public static List<ActiveEgg> scan(SkyblockData.Location island, HoppityEggType only) {
        List<ActiveEgg> result = new ArrayList<>();
        WorldClient world = MinecraftCompat.getLocalWorld();
        if (world == null) return result;

        List<HoppityData.EggLocation> spots = HoppityData.forIsland(island);
        if (spots.isEmpty()) return result;

        for (Entity entity : WorldCompat.getAllEntities(world)) {
            if (!(entity instanceof EntityLivingBase)) continue;

            ItemStack head = EntityCompat.getEquipmentInSlot((EntityLivingBase) entity, 4);
            if (head == null) continue;

            ItemUtils.SkullIdentity identity = ItemUtils.skullIdentity(head);
            if (identity == null) continue;

            HoppityEggType type = HoppityEggType.fromTexture(identity.textureValue);
            if (type == null || (only != null && only != type)) continue;

            double x = EntityCompat.getPosX(entity);
            double y = EntityCompat.getPosY(entity);
            double z = EntityCompat.getPosZ(entity);
            if (findSpot(spots, x, y, z) == null) continue;

            result.add(new ActiveEgg(type, x, y, z));
        }
        return result;
    }

    private static HoppityData.EggLocation findSpot(List<HoppityData.EggLocation> spots, double x, double y, double z) {
        for (HoppityData.EggLocation spot : spots) {
            if (Math.abs(x - (spot.x + STAND_XZ_OFFSET)) > XZ_TOLERANCE) continue;
            if (Math.abs(z - (spot.z + STAND_XZ_OFFSET)) > XZ_TOLERANCE) continue;
            if (Math.abs(y - (spot.y + STAND_Y_OFFSET)) > Y_TOLERANCE) continue;
            return spot;
        }
        return null;
    }
}
