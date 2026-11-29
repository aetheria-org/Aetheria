package io.hamlook.aetheria.utils.hooks;

import io.hamlook.aetheria.core.ATHRConfig;

public final class LightningBoltHook {

    private LightningBoltHook() {
    }

    public static boolean shouldHide() {
        return ATHRConfig.feature != null && ATHRConfig.feature.qol.hideThunderlordBolt;
    }
}
