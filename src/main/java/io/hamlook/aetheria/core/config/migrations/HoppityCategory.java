package io.hamlook.aetheria.core.config.migrations;

import io.hamlook.aetheria.core.config.ConfigFixContext;
import io.hamlook.aetheria.core.config.ConfigMigrationHandler;

public final class HoppityCategory implements ConfigMigrationHandler {

    @Override
    public int version() {
        return 5;
    }

    @Override
    public void apply(ConfigFixContext ctx) {
        ctx.move("misc.hoppityHighlight", "hoppity.highlight.enabled");
    }
}
