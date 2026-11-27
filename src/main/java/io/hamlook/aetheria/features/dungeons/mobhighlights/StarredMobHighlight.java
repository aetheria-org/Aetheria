package io.hamlook.aetheria.features.dungeons.mobhighlights;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.dungeons.StarredMobConfig;
import io.hamlook.aetheria.init.RegisterEvents;

@RegisterEvents
public final class StarredMobHighlight extends MobTypeHighlight {

    @Override
    protected boolean enabled(int mode) {
        if (ATHRConfig.feature == null) return false;
        StarredMobConfig cfg = ATHRConfig.feature.dungeons.mobHighlights.starred;
        return cfg.enabled && cfg.highlight == mode;
    }

    @Override
    protected boolean matches(MobType type) {
        return type != null && !type.isMiniboss();
    }
}
