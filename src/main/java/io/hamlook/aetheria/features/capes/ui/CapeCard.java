package io.hamlook.aetheria.features.capes.ui;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.features.capes.Cape;
import io.hamlook.aetheria.features.capes.CapeManager;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.compat.DrawContextUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import io.hamlook.aetheria.utils.render.MarqueeUtils;
import io.hamlook.aetheria.utils.render.PlayerRenderer;
import net.minecraft.client.gui.FontRenderer;

public final class CapeCard {

    public static final float SCALE = 0.95f;
    public static final float TURN = 56f;
    public static final float OFFSET_X = 15f;
    public static final float MARQUEE_SPEED = 60f;
    public static final long MARQUEE_HOLD_MS = 600L;
    private static final int PADDING = 4;
    private static final int WINDOW_GAP = 4;
    private static final int NAME_H = 10;
    private static final int BUTTON_H = 20;
    private static final int WINDOW_UNITS_W = 12;
    private static final int WINDOW_UNITS_H = 21;
    private static final float FEET_BELOW_WINDOW = 6f;
    private static final float MODEL_BASE_SCALE = 0.9375f;
    private static final float BADGE_SLIDE = 3f;

    private final Cape cape;
    private final LerpUtils.LerpingFloat hover = new LerpUtils.LerpingFloat(0f, 140);
    private final LerpUtils.LerpingFloat wornAmount = new LerpUtils.LerpingFloat(0f, ThemeContext.POP_MS);
    private boolean firstDraw = true;

    public CapeCard(Cape cape) {
        this.cape = cape;
    }

    public static int heightForWidth(int cardW) {
        int windowW = cardW - 2 * PADDING;
        int windowH = Math.round(windowW * (float) WINDOW_UNITS_H / WINDOW_UNITS_W);
        return PADDING + windowH + WINDOW_GAP + NAME_H + WINDOW_GAP + BUTTON_H + PADDING;
    }

    private static void drawWornOutline(int x, int y, int w, int h, float progress) {
        if (progress <= 0f) return;
        int thickness = 2;
        if (progress > 0.05f) ThemeContext.rect(x, y + h - thickness, w, thickness, ThemeContext.ACCENT);
        float grown = (h - 2 * thickness) * progress;
        int whole = (int) grown;
        int sideY = y + h - thickness - whole;
        if (whole > 0) {
            ThemeContext.rect(x, sideY, thickness, whole, ThemeContext.ACCENT);
            ThemeContext.rect(x + w - thickness, sideY, thickness, whole, ThemeContext.ACCENT);
        }
        float fraction = grown - whole;
        if (fraction > 0f) {
            int faded = ThemeContext.withAlpha(ThemeContext.ACCENT, fraction);
            ThemeContext.rect(x, sideY - 1, thickness, 1, faded);
            ThemeContext.rect(x + w - thickness, sideY - 1, thickness, 1, faded);
        }
        if (progress >= 1f) ThemeContext.rect(x, y, w, thickness, ThemeContext.ACCENT);
    }

    public static void drawThumbnail(Cape cape, int x, int y, int w, int h) {
        int textureW = cape.textureW > 0 ? cape.textureW : 64;
        int textureH = cape.textureH > 0 ? cape.textureH : 32;
        boolean legacyFormat = textureW == 22 && textureH == 17;
        float u0 = legacyFormat ? 12f / 22f : 12f / 64f;
        float v0 = legacyFormat ? 1f / 17f : 1f / 32f;
        float u1 = legacyFormat ? 1f : 22f / 64f;
        float v1 = legacyFormat ? 1f : 17f / 32f;

        int unit = Math.max(1, Math.min(w / 14, h / 20));
        int capeW = 10 * unit;
        int capeH = 16 * unit;
        int capeX = x + (w - capeW) / 2;
        int capeY = y + (h - capeH) / 2;

        TextureCompat.drawBoundTextured(cape.resourceLocation, capeX, capeY, capeW, capeH, u0, v0, u1, v1);
    }

    public Cape cape() {
        return cape;
    }

    public void draw(int x, int y, int w, boolean hovering, boolean worn, String playerName, float partialTicks, float yaw, FontRenderer font, ThemeContext.HitList hits, float cascade) {
        float target = hovering ? 1f : 0f;
        if (hover.getTarget() != target) {
            hover.resetTimer();
            hover.setTarget(target);
        }
        hover.tick();

        float wornTarget = worn ? 1f : 0f;
        if (firstDraw) {
            wornAmount.setValue(wornTarget);
            firstDraw = false;
        } else if (wornAmount.getTarget() != wornTarget) {
            wornAmount.resetTimer();
            wornAmount.setTarget(wornTarget);
        }
        wornAmount.tick();
        float wornProgress = wornAmount.getValue();

        float amount = LerpUtils.sigmoidZeroOne(hover.getValue());
        float rise = 2f * amount + 6f * (1f - cascade);
        int wholeRise = (int) rise;
        int cardY = y - wholeRise;
        int height = heightForWidth(w);

        int windowX = x + PADDING;
        int windowY = cardY + PADDING;
        int windowW = w - 2 * PADDING;
        int windowH = Math.round(windowW * (float) WINDOW_UNITS_H / WINDOW_UNITS_W);

        DrawContextUtils.pushMatrix();
        DrawContextUtils.translate(0f, -(rise - wholeRise), 0f);
        try {
            ThemeContext.rect(x, cardY, w, height, ThemeContext.SURFACE_LIFT);
            ThemeContext.rect(x, cardY, w, height, ThemeContext.withAlpha(CapePalette.CARD_HOVER, amount));
            ThemeContext.outline(x, cardY, w, height, 1, CapePalette.CARD_BORDER);
            drawWornOutline(x, cardY, w, height, wornProgress);

            ThemeContext.rect(windowX, windowY, windowW, windowH, ThemeContext.SURFACE_DEEP);
            ThemeContext.softShadow(windowX + windowW / 2, windowY + windowH - 5, (int) (windowW * 0.7f), 10);

            boolean hasPlayer = playerName != null && !playerName.isEmpty();
            if (!cape.isLoaded()) {
                ThemeContext.shimmer(windowX, windowY, windowW, windowH, ThemeContext.TEXT);
            } else if (!hasPlayer) {
                drawThumbnail(cape, windowX, windowY, windowW, windowH);
            } else {
                drawModel(windowX, windowY, windowW, windowH, playerName, partialTicks, yaw);
            }
            ThemeContext.outline(windowX, windowY, windowW, windowH, 1, CapePalette.WINDOW_EDGE);

            if (wornProgress > 0f) {
                int badgeX = windowX + 3;
                int badgeY = windowY + 3;
                int centerX = badgeX + (ThemeContext.width(font, "Worn") + 10) / 2;
                int centerY = badgeY + 6;
                float alpha = ThemeContext.popAlpha(wornProgress);
                float scale = ThemeContext.popScale(wornProgress, 0.72f);
                float offset = ThemeContext.popOffset(wornProgress, BADGE_SLIDE);
                GlStateManagerCompat.pushMatrix();
                try {
                    GlStateManagerCompat.translate(0f, offset, 0f);
                    GlStateManagerCompat.translate(centerX, centerY, 0.0);
                    GlStateManagerCompat.scale(scale, scale, 1f);
                    GlStateManagerCompat.translate(-centerX, -centerY, 0.0);
                    ThemeContext.pill(font, "Worn", badgeX, badgeY, ThemeContext.withAlpha(ThemeContext.ACCENT, alpha), ThemeContext.withAlpha(ThemeContext.ACCENT_ON, alpha));
                } finally {
                    GlStateManagerCompat.popMatrix();
                }
            }

            int nameY = windowY + windowH + WINDOW_GAP;
            MarqueeUtils.drawCentered(font, capeName(), windowX + windowW / 2, nameY, windowW, ThemeContext.TEXT, false, MARQUEE_SPEED, MARQUEE_HOLD_MS);

            int buttonY = nameY + NAME_H + WINDOW_GAP;
            if (!hasPlayer) {
                ThemeContext.buttonDisabled(font, "Join a world to equip", windowX, buttonY, windowW, BUTTON_H);
            } else if (!cape.isLoaded()) {
                ThemeContext.buttonDisabled(font, "Loading cape...", windowX, buttonY, windowW, BUTTON_H);
            } else if (worn) {
                ThemeContext.ghostButton(font, hits, "Unequip", windowX, buttonY, windowW, BUTTON_H, ThemeContext.DANGER, () -> CapeManager.removeCape(playerName));
            } else {
                ThemeContext.outlineButton(font, hits, "Equip", windowX, buttonY, windowW, BUTTON_H, ThemeContext.ACCENT, () -> CapeManager.equipCape(playerName, cape));
            }
            if (cascade < 1f) {
                ThemeContext.rect(x, cardY, w, height, ThemeContext.withAlpha(CapePalette.PANEL, 1f - cascade));
            }
        } finally {
            DrawContextUtils.popMatrix();
        }
    }

    private void drawModel(int windowX, int windowY, int windowW, int windowH, String playerName, float partialTicks, float yaw) {
        float unitPx = windowW / (float) WINDOW_UNITS_W * SCALE;
        float centerX = windowX + windowW / 2f + OFFSET_X;
        float baseY = windowY + windowH + FEET_BELOW_WINDOW * unitPx;
        float scale = unitPx * 16f / MODEL_BASE_SCALE;

        DrawContextUtils.enableScissor(windowX, windowY, windowW, windowH);
        GlStateManagerCompat.enableDepth();
        try {
            PlayerRenderer.renderCapePreview(playerName, cape, Math.round(centerX), Math.round(baseY), Math.round(scale), yaw, partialTicks, true);
        } finally {
            GlStateManagerCompat.disableDepth();
            GlStateManagerCompat.resetColor();
            GlStateManagerCompat.disableLighting();
            DrawContextUtils.disableScissor();
        }
    }

    private String capeName() {
        return cape.name == null || cape.name.trim().isEmpty() ? cape.id : cape.name;
    }
}
