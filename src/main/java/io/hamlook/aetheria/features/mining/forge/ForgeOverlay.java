package io.hamlook.aetheria.features.mining.forge;

import io.hamlook.aetheria.core.features.mining.ForgeConfig;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.Position;
import io.hamlook.aetheria.utils.data.SkyblockData;
import io.hamlook.aetheria.utils.overlay.Overlay;
import lombok.Getter;

import java.util.List;

@RegisterEvents
public class ForgeOverlay extends Overlay {

    @Getter
    private static ForgeOverlay instance;

    public ForgeOverlay() {
        super(130, 40);
        instance = this;
    }

    private static ForgeConfig.OverlayConfig config() {
        ForgeConfig cfg = ForgeTracker.config();
        return cfg == null ? null : cfg.overlay;
    }

    @Override
    public List<String> getLines(boolean preview) {
        return ForgeTracker.overlayLines(preview);
    }

    @Override
    public Position getPosition() {
        ForgeConfig.OverlayConfig cfg = config();
        return cfg == null ? new Position(-11, 40) : cfg.position;
    }

    @Override
    public float getScale() {
        ForgeConfig.OverlayConfig cfg = config();
        return cfg == null ? 1f : cfg.scale;
    }

    @Override
    public int getBgColor() {
        ForgeConfig.OverlayConfig cfg = config();
        return cfg == null ? 0 : ChromaColour.specialToChromaRGB(cfg.bgColor);
    }

    @Override
    public int getCornerRadius() {
        ForgeConfig.OverlayConfig cfg = config();
        return cfg == null ? 0 : (int) cfg.cornerRadius;
    }

    @Override
    protected boolean isEnabled() {
        ForgeConfig cfg = ForgeTracker.config();
        return cfg != null && cfg.enabled && cfg.displayMode == 1 && SkyblockData.isOnSkyblock();
    }
}
