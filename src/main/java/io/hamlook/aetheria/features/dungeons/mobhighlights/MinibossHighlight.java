package io.hamlook.aetheria.features.dungeons.mobhighlights;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.dungeons.MinibossConfig;
import io.hamlook.aetheria.init.RegisterEvents;

@RegisterEvents
public final class MinibossHighlight extends MobTypeHighlight {

    @Override
    protected boolean enabled(int mode) {
        if (ATHRConfig.feature == null) return false;
        MinibossConfig cfg = ATHRConfig.feature.dungeons.mobHighlights.minibosses;
        return cfg.enabled && cfg.mode == mode;
    }

    @Override
    protected boolean matches(MobType type) {
        return type != null && type.isMiniboss();
    }
}
