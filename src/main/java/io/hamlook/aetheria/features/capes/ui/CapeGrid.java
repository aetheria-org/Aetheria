package io.hamlook.aetheria.features.capes.ui;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.features.capes.Cape;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.compat.DrawContextUtils;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public final class CapeGrid {

    private static final int SCROLL_LANE = 8;
    private static final int GAP = 10;
    private static final int MIN_CARD_W = 72;
    private static final int TOP_PAD = 4;
    private static final int WHEEL_STEP = 44;
    private static final int FADE_H = 8;
    private static final float FADE_ALPHA = 0.32f;
    private static final int TRACK_W = 3;
    private static final int TRACK_PAD = 4;

    private final List<CapeCard> cards = new ArrayList<>();
    private final List<CapeCard> visible = new ArrayList<>();
    private final LerpUtils.LerpingFloat topFade = new LerpUtils.LerpingFloat(0f, 140);
    private final LerpUtils.LerpingFloat bottomFade = new LerpUtils.LerpingFloat(0f, 140);
    private String filter = "";
    private int viewX, viewY, viewW, viewH;
    private int columns = 1, cardW = MIN_CARD_W, cardH, maxScroll;
    private float scrollY, scrollTarget;
    private long lastScrollMs;
    private int thumbDragOffset;
    private boolean draggingThumb;
    private long openedMs;
    private boolean opened;

    private static float cascadeAt(long elapsed) {
        if (elapsed <= 0L) return 0f;
        if (elapsed >= 160L) return 1f;
        float t = elapsed / 160f;
        return t * (2f - t);
    }

    public void setCapes(Collection<Cape> values) {
        cards.clear();
        values.stream().filter(cape -> cape != null && cape.id != null).sorted(Comparator.comparing(cape -> cape.name == null ? cape.id : cape.name, String.CASE_INSENSITIVE_ORDER)).forEach(cape -> cards.add(new CapeCard(cape)));
        applyFilter(false);
        clampScroll();
    }

    public void markOpened() {
        openedMs = System.currentTimeMillis();
        opened = true;
    }

    public void setFilter(String query) {
        String next = query == null ? "" : query.trim().toLowerCase();
        if (next.equals(filter)) return;
        filter = next;
        applyFilter(true);
    }

    private void applyFilter(boolean resetScroll) {
        visible.clear();
        for (CapeCard card : cards) {
            Cape cape = card.cape();
            String name = cape.name == null ? cape.id : cape.name;
            if (filter.isEmpty() || name.toLowerCase().contains(filter) || cape.id.toLowerCase().contains(filter)) {
                visible.add(card);
            }
        }
        if (resetScroll) {
            scrollY = 0;
            scrollTarget = 0;
        }
        maxScroll = getMaxScroll();
    }

    private void clampScroll() {
        scrollY = Math.max(0f, Math.min(scrollY, maxScroll));
        scrollTarget = Math.max(0f, Math.min(scrollTarget, maxScroll));
    }

    public void layout(int x, int y, int w, int h) {
        viewX = x;
        viewY = y;
        viewW = Math.max(0, w);
        viewH = Math.max(0, h);

        int gridW = Math.max(0, viewW - SCROLL_LANE);
        columns = Math.max(3, Math.min(8, (gridW + GAP) / (MIN_CARD_W + GAP)));
        cardW = Math.max(1, (gridW - (columns - 1) * GAP) / columns);
        cardH = CapeCard.heightForWidth(cardW);

        maxScroll = getMaxScroll();
        clampScroll();
    }

    private int getMaxScroll() {
        if (visible.isEmpty()) return 0;
        int rows = (visible.size() + columns - 1) / columns;
        int contentH = TOP_PAD + rows * cardH + (rows - 1) * GAP;
        return Math.max(0, contentH - viewH);
    }

    public void scrollToWorn(String wornId) {
        if (wornId == null) {
            scrollY = 0;
            scrollTarget = 0;
            return;
        }
        for (int i = 0; i < visible.size(); i++) {
            if (!wornId.equals(visible.get(i).cape().id)) continue;
            int row = i / columns;
            float wanted = TOP_PAD + row * (cardH + GAP) - (viewH - cardH) / 2f;
            scrollTarget = Math.max(0f, Math.min(maxScroll, wanted));
            scrollY = scrollTarget;
            return;
        }
        scrollY = 0;
        scrollTarget = 0;
    }

    public boolean isEmpty() {
        return visible.isEmpty();
    }

    public boolean isInside(int mouseX, int mouseY) {
        return mouseX >= viewX && mouseX < viewX + viewW && mouseY >= viewY && mouseY < viewY + viewH;
    }

    public void handleWheel(float notches, int mouseX, int mouseY) {
        if (notches == 0f || !isInside(mouseX, mouseY)) return;
        float step = Math.max(-3f, Math.min(3f, notches));
        scrollTarget = Math.max(0f, Math.min(maxScroll, scrollTarget - step * WHEEL_STEP));
    }

    public boolean beginThumbDrag(int mouseX, int mouseY) {
        if (maxScroll <= 0) return false;
        int[] thumb = thumbRect();
        int trackX = viewX + viewW - TRACK_W;
        if (mouseX < trackX - 2 || mouseX > trackX + TRACK_W + 2) return false;
        if (mouseY < thumb[1] || mouseY > thumb[1] + thumb[2]) return false;
        thumbDragOffset = mouseY - thumb[1];
        draggingThumb = true;
        return true;
    }

    public void dragThumb(int mouseY) {
        if (!draggingThumb) return;
        int[] thumb = thumbRect();
        int travel = Math.max(1, viewH - 2 * TRACK_PAD - thumb[2]);
        float position = (mouseY - thumbDragOffset - viewY - TRACK_PAD) / (float) travel;
        scrollTarget = Math.max(0f, Math.min(maxScroll, position * maxScroll));
    }

    public void endThumbDrag() {
        draggingThumb = false;
    }

    private int[] thumbRect() {
        int trackH = Math.max(0, viewH - 2 * TRACK_PAD);
        int thumbH = Math.max(24, Math.round(viewH * viewH / (float) (viewH + maxScroll)));
        thumbH = Math.min(thumbH, trackH);
        int thumbY = viewY + TRACK_PAD + Math.round((trackH - thumbH) * (scrollY / maxScroll));
        return new int[]{viewX + viewW - TRACK_W, thumbY, thumbH};
    }

    public void draw(FontRenderer font, ThemeContext.HitList hits, int mouseX, int mouseY, float partialTicks, String playerName, String wornId) {
        long now = System.currentTimeMillis();
        if (lastScrollMs == 0L) lastScrollMs = now;
        long delta = Math.min(50L, Math.max(0L, now - lastScrollMs));
        lastScrollMs = now;
        float tau = draggingThumb ? 30f : 70f;
        float blend = 1f - (float) Math.exp(-delta / tau);
        scrollY += (scrollTarget - scrollY) * blend;
        if (Math.abs(scrollTarget - scrollY) < 0.3f) scrollY = scrollTarget;

        setFade(topFade, scrollY > 0.5f);
        setFade(bottomFade, scrollY < maxScroll - 0.5f && maxScroll > 0);

        DrawContextUtils.enableScissor(viewX, viewY, viewW, viewH);
        hits.clip(viewX, viewY, viewW, viewH);
        try {
            for (int i = 0; i < visible.size(); i++) {
                int col = i % columns;
                int row = i / columns;
                int cardX = viewX + col * (cardW + GAP);
                int cardY = viewY + TOP_PAD + row * (cardH + GAP) - (int) scrollY;
                if (cardY + cardH <= viewY || cardY >= viewY + viewH) continue;

                CapeCard card = visible.get(i);
                boolean hover = isInside(mouseX, mouseY) && mouseX >= cardX && mouseX < cardX + cardW && mouseY >= cardY && mouseY < cardY + cardH;
                boolean worn = wornId != null && wornId.equals(card.cape().id);
                float cascade = opened ? cascadeAt(now - openedMs - Math.min(i, 10) * 30L) : 1f;
                card.draw(cardX, cardY, cardW, hover, worn, playerName, partialTicks, 180f + CapeCard.TURN, font, hits, cascade);
            }
            if (opened && now - openedMs > 460L) opened = false;

            float top = LerpUtils.sigmoidZeroOne(topFade.getValue());
            float bottom = LerpUtils.sigmoidZeroOne(bottomFade.getValue());
            if (top > 0f) drawFade(true, top);
            if (bottom > 0f) drawFade(false, bottom);

            if (maxScroll > 0) {
                int[] thumb = thumbRect();
                ThemeContext.scrollbar(viewX + viewW - TRACK_W, viewY + TRACK_PAD, viewH - 2 * TRACK_PAD, thumb[1], thumb[2]);
            }
        } finally {
            hits.unclip();
            DrawContextUtils.disableScissor();
        }
    }

    private void drawFade(boolean top, float amount) {
        int y = top ? viewY : viewY + viewH - FADE_H;
        int near = ThemeContext.withAlpha(0xFF000000, FADE_ALPHA * amount);
        int far = ThemeContext.withAlpha(0xFF000000, 0f);
        ThemeContext.fillGradientV(viewX, y, viewW, FADE_H, top ? near : far, top ? far : near);
    }

    private void setFade(LerpUtils.LerpingFloat fade, boolean visible) {
        float target = visible ? 1f : 0f;
        if (fade.getTarget() != target) {
            fade.resetTimer();
            fade.setTarget(target);
        }
        fade.tick();
    }
}
