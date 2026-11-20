package io.hamlook.aetheria.utils.hooks;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.utils.data.SkyblockData;

public final class PotionEffectsHook {

    private PotionEffectsHook() {
    }

    public static boolean shouldHide() {
        return ATHRConfig.feature != null
                && ATHRConfig.feature.qol.hidePotionEffects
                && SkyblockData.isOnSkyblock();
    }
}
