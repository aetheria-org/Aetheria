package io.hamlook.aetheria.utils.hooks;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.Config;
import io.hamlook.aetheria.utils.data.SkyblockData;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;

public final class OffhandHook {

    private static final int OFFHAND_INDEX = 40;

    private OffhandHook() {
    }

    public static boolean shouldHideSlot(Slot slot) {
        if (slot == null || !active()) return false;
        return slot.inventory instanceof PlayerInventory && slot.getIndex() == OFFHAND_INDEX;
    }

    public static boolean shouldHideHeld() {
        return active();
    }

    public static boolean shouldHideInGui() {
        return active();
    }

    public static boolean shouldHideHud() {
        return active();
    }

    private static boolean active() {
        Config feature = ATHRConfig.feature;
        return feature != null && feature.misc.disableOffhandInSkyblock && SkyblockData.isOnSkyblock();
    }
}
