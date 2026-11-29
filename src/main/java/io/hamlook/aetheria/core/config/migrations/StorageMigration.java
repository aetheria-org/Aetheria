package io.hamlook.aetheria.core.config.migrations;

import io.hamlook.aetheria.core.config.ConfigFixContext;
import io.hamlook.aetheria.core.config.ConfigMigrationHandler;

public final class StorageMigration implements ConfigMigrationHandler {

    @Override
    public int version() {
        return 4;
    }

    @Override
    public void apply(ConfigFixContext ctx) {
        ctx.move("storage.scrollSpeed", "storage.overlay.scrollSpeed");
        ctx.move("storage.overlayStyle", "storage.overlay.overlayStyle");
        ctx.move("storage.activeContainerStyle", "storage.overlay.activeContainerStyle");
        ctx.move("storage.autoScrollToActive", "storage.overlay.autoScrollToActive");
    }
}
