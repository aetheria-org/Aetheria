package io.hamlook.aetheria.core.config.migrations;

import io.hamlook.aetheria.core.config.ConfigFixContext;
import io.hamlook.aetheria.core.config.ConfigMigrationHandler;

public final class MobHighlightsCategory implements ConfigMigrationHandler {

    @Override
    public int version() {
        return 6;
    }

    @Override
    public void apply(ConfigFixContext ctx) {
        ctx.move("dungeons.bloodMobHighlight", "dungeons.mobHighlights.blood.highlight");
        ctx.move("dungeons.bloodMobColor", "dungeons.mobHighlights.blood.color");
        ctx.move("dungeons.bossHighlight", "dungeons.mobHighlights.bossHighlight");
    }
}
