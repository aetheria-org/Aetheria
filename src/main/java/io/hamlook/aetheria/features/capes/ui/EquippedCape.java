package io.hamlook.aetheria.features.capes.ui;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.features.capes.Cape;
import io.hamlook.aetheria.features.capes.CapeManager;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.compat.DrawContextUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.render.MarqueeUtils;
import io.hamlook.aetheria.utils.render.PlayerRenderer;
import net.minecraft.client.gui.FontRenderer;

public final class EquippedCape {

    private static final int PAD = 14;
    private static final int NAME_TOP = 14;
    private static final int SWITCH_H = 24;
    private static final float SPIN_SPEED = 0.01f;
    private static final int BOOST_MS = 600;
    private static final int NAME_MS = 180;
    private static final int SLIDE_MS = 140;
    private static final int RULE_SETTLE_MS = 400;
    private static final long IDLE_MS = 6000L;
    private static final float COAST_TAU_MS = 220f;
    private static final float COAST_MIN = 0.002f;
    private static final float DRAG_SENSITIVITY = 0.45f;
    private static final float MAX_DRAG_VELOCITY = 0.6f;
    private static final float BUTTON_SLIDE = 4f;
    private final LerpUtils.LerpingFloat slide;
    private final LerpUtils.LerpingFloat unequipAmount = new LerpUtils.LerpingFloat(0f, ThemeContext.POP_MS);
    private int mode;
    private boolean firstUnequipDraw = true;
    private float yaw = 180f;
    private boolean dragging;
    private boolean coasting;
    private float dragVelocity;
    private float coastVelocity;
    private int lastDragX;
    private long lastDragMoveMs;
    private long lastTickMs;
    private long lastActivityMs;
    private long equipMs;
    private String lastName;

    private int x, y, w, h;
    private int modelX, modelY, modelW, modelH;
    private int switchY, buttonY;

    public EquippedCape() {
        mode = ATHRConfig.feature == null ? 1 : Math.max(0, Math.min(1, ATHRConfig.feature.cosmetics.capes.capePreviewMode));
        slide = new LerpUtils.LerpingFloat(mode, SLIDE_MS);
        lastActivityMs = System.currentTimeMillis();
    }

    public void layout(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;

        buttonY = y + h - PAD - ThemeContext.FIELD_H;
        switchY = buttonY - 6 - SWITCH_H;
        modelX = x + PAD;
        modelY = y + 50;
        modelW = Math.max(0, w - 2 * PAD);
        modelH = Math.max(0, switchY - 10 - modelY);
    }

    public void draw(FontRenderer font, ThemeContext.HitList hits, float partialTicks, String capeId, Cape cape, String playerName) {
        long now = System.currentTimeMillis();
        tick(now);

        ThemeContext.smoothRounded(x, y, w, h, 6, CapePalette.PANEL);
        ThemeContext.rect(x + 6, y, w - 12, 1, ThemeContext.withAlpha(ThemeContext.TEXT, 0.07f));
        drawBands();

        boolean hasWorld = playerName != null && !playerName.isEmpty();
        boolean hasCape = capeId != null;
        boolean loaded = cape != null && cape.isLoaded();
        float unequipTarget = hasCape && hasWorld ? 1f : 0f;
        if (firstUnequipDraw) {
            unequipAmount.setValue(unequipTarget);
            firstUnequipDraw = false;
        } else if (unequipAmount.getTarget() != unequipTarget) {
            unequipAmount.resetTimer();
            unequipAmount.setTarget(unequipTarget);
        }
        unequipAmount.tick();
        String name = !hasCape ? "No cape equipped" : loaded ? capeName(cape) : "Loading cape...";
        int nameColor = !hasCape || !loaded ? ThemeContext.MUTED : ThemeContext.TEXT;
        if (!name.equals(lastName)) {
            lastName = name;
            equipMs = now;
        }
        float local = LerpUtils.clampZeroOne((now - equipMs) / (float) NAME_MS);
        if (local > 0.02f) {
            float nameSlide = (1f - local) * 4f;
            int wholeSlide = (int) nameSlide;
            float scale = 1.5f;
            int windowUnits = (int) ((w - 2 * PAD) / scale);
            DrawContextUtils.pushMatrix();
            DrawContextUtils.translate(0f, -(nameSlide - wholeSlide), 0f);
            try {
                GlStateManagerCompat.pushMatrix();
                try {
                    GlStateManagerCompat.translate(x + PAD, y + NAME_TOP - wholeSlide, 0.0);
                    GlStateManagerCompat.scale(scale, scale, 1f);
                    MarqueeUtils.drawCentered(font, name, windowUnits / 2, 0, windowUnits, ThemeContext.withAlpha(nameColor, local), false, CapeCard.MARQUEE_SPEED, CapeCard.MARQUEE_HOLD_MS);
                } finally {
                    GlStateManagerCompat.popMatrix();
                }
            } finally {
                DrawContextUtils.popMatrix();
            }
        }
        if (loaded) {
            float settle = LerpUtils.clampZeroOne((now - equipMs) / (float) RULE_SETTLE_MS);
            ThemeContext.fadeRule(x + w / 2, y + NAME_TOP + 22, 120, ThemeContext.withAlpha(ThemeContext.ACCENT, 0.4f + 0.6f * (1f - settle)));
        }

        if (!hasWorld) {
            if (loaded) {
                CapeCard.drawThumbnail(cape, x + (w - 80) / 2, modelY + Math.max(0, modelH - 130) / 2, 80, 128);
            }
            ThemeContext.textCenter(font, "Join a world to see your model", x + w / 2, modelY + modelH - 16, ThemeContext.MUTED);
            drawUnequipButton(font, hits, playerName, unequipAmount.getValue());
            return;
        }

        DrawContextUtils.enableScissor(modelX, modelY, modelW, modelH);
        try {
            int centerX = x + w / 2;
            float baseY = modelY + modelH - 26;
            drawPedestal(centerX, baseY);
            float scale = Math.max(32f, Math.min(160f, (modelH - 60) / 1.875f));
            GlStateManagerCompat.enableDepth();
            try {
                if (loaded) {
                    PlayerRenderer.renderCapePreview(playerName, cape, centerX, Math.round(baseY), Math.round(scale), yaw, partialTicks);
                } else {
                    PlayerRenderer.renderPlayerModel(playerName, centerX, Math.round(baseY), Math.round(scale), yaw, partialTicks, false);
                }
            } finally {
                GlStateManagerCompat.disableDepth();
                GlStateManagerCompat.resetColor();
                GlStateManagerCompat.disableLighting();
            }

            String hint = mode == 0 ? "Drag to rotate" : "Spinning";
            ThemeContext.textCenter(font, hint, centerX, modelY + modelH - 14, ThemeContext.MUTED);
        } finally {
            DrawContextUtils.disableScissor();
        }

        ThemeContext.segmented(font, hits, x + PAD, switchY, w - 2 * PAD, SWITCH_H, "Drag", "Spin", mode, slide.getValue(), this::setDragMode, this::setSpinMode);
        drawUnequipButton(font, hits, playerName, unequipAmount.getValue());
    }

    private void drawBands() {
        int innerX = x + 1;
        int innerW = w - 2;
        int footerY = modelY + modelH;
        ThemeContext.rect(innerX, y + 1, innerW, modelY - y - 1, ThemeContext.SURFACE_LIFT);
        ThemeContext.rect(innerX, modelY, innerW, modelH, ThemeContext.SURFACE_DEEP);
        ThemeContext.rect(innerX, footerY, innerW, y + h - 1 - footerY, ThemeContext.SURFACE_LIFT);
        ThemeContext.rect(innerX, modelY, innerW, 1, ThemeContext.SURFACE_DIVIDER);
        ThemeContext.rect(innerX, footerY, innerW, 1, ThemeContext.SURFACE_DIVIDER);
    }

    private void drawUnequipButton(FontRenderer font, ThemeContext.HitList hits, String playerName, float amount) {
        if (amount <= 0f) return;
        int bx = x + PAD;
        int by = buttonY;
        int bw = w - 2 * PAD;
        int bh = ThemeContext.FIELD_H;
        int centerX = bx + bw / 2;
        int centerY = by + bh / 2;
        float alpha = ThemeContext.popAlpha(amount);
        float scale = ThemeContext.popScale(amount, 0.86f);
        float offset = ThemeContext.popOffset(amount, BUTTON_SLIDE);
        boolean hover = hits.hover(bx, by, bw, bh);
        GlStateManagerCompat.pushMatrix();
        try {
            GlStateManagerCompat.translate(0f, offset, 0f);
            GlStateManagerCompat.translate(centerX, centerY, 0.0);
            GlStateManagerCompat.scale(scale, scale, 1f);
            GlStateManagerCompat.translate(-centerX, -centerY, 0.0);
            int fill = ThemeContext.withAlpha(ThemeContext.withAlpha(ThemeContext.TEXT, hover ? 0.14f : 0.08f), alpha);
            ThemeContext.smoothRounded(bx, by, bw, bh, 5, fill);
            ThemeContext.textCenter(font, ThemeContext.fit(font, "Unequip cape", bw - 8), centerX, by + (bh - 8) / 2, ThemeContext.withAlpha(ThemeContext.DANGER, alpha));
        } finally {
            GlStateManagerCompat.popMatrix();
        }
        if (amount >= 0.5f) hits.add(bx, by, bw, bh, null, () -> CapeManager.removeCape(playerName));
    }

    private void drawPedestal(int centerX, float baseY) {
        ThemeContext.softShadow(centerX, Math.round(baseY), 120, 16);
    }

    private void tick(long now) {
        long elapsed = Math.max(0L, Math.min(100L, now - lastTickMs));
        lastTickMs = now;
        slide.tick();

        if (dragging) {
            dragVelocity *= (float) Math.exp(-elapsed / 120f);
            return;
        }
        if (coasting) {
            yaw = (yaw + coastVelocity * elapsed) % 360f;
            coastVelocity *= (float) Math.exp(-elapsed / COAST_TAU_MS);
            if (Math.abs(coastVelocity) < COAST_MIN) {
                coastVelocity = 0f;
                coasting = false;
            }
            return;
        }
        if (mode == 0 && now - lastActivityMs >= IDLE_MS) {
            setMode(1, true);
        }
        if (mode == 1) {
            float speed = SPIN_SPEED;
            long sinceEquip = now - equipMs;
            if (sinceEquip >= 0 && sinceEquip < BOOST_MS) {
                speed *= 1f + 3f * (1f - sinceEquip / (float) BOOST_MS);
            }
            yaw = (yaw + elapsed * speed) % 360f;
        }
    }

    public void mousePressed(int mouseX, int mouseY) {
        if (mouseX < modelX || mouseX >= modelX + modelW || mouseY < modelY || mouseY >= modelY + modelH) return;
        long now = System.currentTimeMillis();
        if (mode != 0) setMode(0, false);
        dragging = true;
        coasting = false;
        coastVelocity = 0f;
        dragVelocity = 0f;
        lastDragX = mouseX;
        lastDragMoveMs = now;
        lastActivityMs = now;
        lastTickMs = now;
    }

    public void mouseMoved(int mouseX) {
        if (!dragging) return;
        long now = System.currentTimeMillis();
        long deltaMs = Math.max(8L, Math.min(100L, now - lastDragMoveMs));
        float deltaYaw = -(mouseX - lastDragX) * DRAG_SENSITIVITY;
        float instant = Math.max(-MAX_DRAG_VELOCITY, Math.min(MAX_DRAG_VELOCITY, deltaYaw / deltaMs));
        dragVelocity = 0.6f * dragVelocity + 0.4f * instant;
        yaw = (yaw + deltaYaw) % 360f;
        if (yaw < 0f) yaw += 360f;
        lastDragX = mouseX;
        lastDragMoveMs = now;
        lastActivityMs = now;
    }

    public void mouseReleased() {
        if (!dragging) return;
        dragging = false;
        coastVelocity = dragVelocity;
        coasting = Math.abs(coastVelocity) > COAST_MIN;
        lastActivityMs = System.currentTimeMillis();
        lastTickMs = lastActivityMs;
    }

    private void setDragMode() {
        setMode(0, true);
    }

    private void setSpinMode() {
        setMode(1, true);
    }

    private void setMode(int value, boolean persist) {
        if (mode == value) return;
        mode = value;
        if (slide.getTarget() != value) {
            slide.resetTimer();
            slide.setTarget(value);
        }
        lastActivityMs = System.currentTimeMillis();
        coasting = false;
        coastVelocity = 0f;
        if (persist && ATHRConfig.feature != null) {
            ATHRConfig.feature.cosmetics.capes.capePreviewMode = mode;
            ATHRConfig.markConfigDirty();
        }
    }

    private String capeName(Cape cape) {
        return cape.name == null || cape.name.trim().isEmpty() ? cape.id : cape.name;
    }
}
