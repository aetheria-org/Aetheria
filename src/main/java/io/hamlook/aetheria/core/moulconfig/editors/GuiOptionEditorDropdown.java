// SPDX-License-Identifier: LGPL-3.0-only
// Derived from MoulConfig (https://github.com/NotEnoughUpdates/MoulConfig)

package io.hamlook.aetheria.core.moulconfig.editors;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigProcessor;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.compat.DrawContextUtils;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.MouseCompat;
import io.hamlook.aetheria.utils.render.TextRenderUtils;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.List;

public class GuiOptionEditorDropdown extends GuiOptionEditor {

    protected final String[] values;
    private final boolean useOrdinal;
    protected int selected;
    protected boolean open = false;
    private final LerpUtils.LerpingFloat openAmount = new LerpUtils.LerpingFloat(0f, 140);

    public GuiOptionEditorDropdown(ConfigProcessor.ProcessedOption option, String[] values, int selected, boolean useOrdinal) {
        super(option);
        this.values = values;
        this.selected = Math.max(0, Math.min(values.length - 1, selected));
        this.useOrdinal = useOrdinal;
    }

    protected int dropdownWidth(int width) {
        return Math.min(width / 3 - 10, 80);
    }

    protected int dropdownLeft(int x, int width) {
        return controlCenterX(x, width) - dropdownWidth(width) / 2;
    }

    protected int dropdownTop(int y, int height) {
        return controlY(y, height, 14);
    }

    protected List<Integer> visibleOrdinals() {
        List<Integer> ordinals = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            if (i != selected) ordinals.add(i);
        }
        return ordinals;
    }

    protected boolean overlayActive() {
        return open || openAmount.getValue() > 0f;
    }

    protected int overlayShownHeight() {
        return Math.max(14, Math.round((16 + 12 * visibleOrdinals().size()) * openAmount.getValue()));
    }

    protected void closeOverlay() {
        open = false;
        openAmount.setTarget(0f);
        openAmount.resetTimer();
    }

    protected boolean isOverHeader(int x, int y, int width, int mouseX, int mouseY) {
        int left = dropdownLeft(x, width);
        int top = dropdownTop(y, getHeight());
        return mouseX >= left && mouseX <= left + dropdownWidth(width)
                && mouseY >= top && mouseY <= top + 14;
    }

    protected int overlayOrdinalAt(int x, int y, int width, int mouseX, int mouseY, int shownHeight) {
        int left = dropdownLeft(x, width);
        if (mouseX < left || mouseX > left + dropdownWidth(width)) return -1;
        int top = dropdownTop(y, getHeight());
        List<Integer> ordinals = visibleOrdinals();
        for (int i = 0; i < ordinals.size(); i++) {
            int rowY = top + 16 + 12 * i;
            if (rowY + 12 > top + shownHeight) break;
            if (mouseY >= rowY && mouseY <= rowY + 12) return ordinals.get(i);
        }
        return -1;
    }

    private String selectedString() {
        if (selected >= 0 && selected < values.length) return values[selected];
        return " - Select - ";
    }

    @Override
    public void render(int x, int y, int width) {
        openAmount.tick();
        super.render(x, y, width);

        if (overlayActive()) return;

        FontRenderer fr = MinecraftCompat.getFontRenderer();
        int dropdownWidth = dropdownWidth(width);
        int left = dropdownLeft(x, width);
        int top = dropdownTop(y, getHeight());

        ThemeContext.inset(left, top, dropdownWidth, 14);
        TextRenderUtils.drawStringScaled("▼", fr, left + dropdownWidth - 10, top - 1, false, ThemeContext.ACCENT, 2);
        TextRenderUtils.drawStringScaledMaxWidth(selectedString(), fr, left + 3, top + 3, false, dropdownWidth - 16, ThemeContext.TEXT);
    }

    @Override
    public void renderOverlay(int x, int y, int width) {
        if (!overlayActive()) return;

        List<Integer> ordinals = visibleOrdinals();
        int rowCount = ordinals.size();
        int fullHeight = 16 + 12 * rowCount;
        int shownHeight = Math.max(14, Math.round(fullHeight * openAmount.getValue()));

        FontRenderer fr = MinecraftCompat.getFontRenderer();
        int dropdownWidth = dropdownWidth(width);
        int left = dropdownLeft(x, width);
        int top = dropdownTop(y, getHeight());

        int main = ThemeContext.PANEL;
        int blue = ThemeContext.ACCENT;
        DrawContextUtils.fill(left, top, left + 1, top + shownHeight, blue);
        DrawContextUtils.fill(left + 1, top, left + dropdownWidth, top + 1, blue);
        DrawContextUtils.fill(left + dropdownWidth - 1, top + 1, left + dropdownWidth, top + shownHeight, blue);
        DrawContextUtils.fill(left + 1, top + shownHeight - 1, left + dropdownWidth - 1, top + shownHeight, blue);
        DrawContextUtils.fill(left + 1, top + 1, left + dropdownWidth - 1, top + shownHeight - 1, main);
        DrawContextUtils.fill(left + 1, top + 14 - 1, left + dropdownWidth - 1, top + 14, blue);

        for (int i = 0; i < rowCount; i++) {
            int rowY = top + 16 + 12 * i;
            if (rowY + 12 > top + shownHeight) break;
            String option = values[ordinals.get(i)];
            if (option.isEmpty()) option = "<NONE>";
            TextRenderUtils.drawStringScaledMaxWidth(option, fr, left + 3, rowY, false, dropdownWidth - 6, ThemeContext.MUTED);
        }

        TextRenderUtils.drawStringScaled("▲", fr, left + dropdownWidth - 10, top - 1, false, ThemeContext.ACCENT, 2);
        TextRenderUtils.drawStringScaledMaxWidth(selectedString(), fr, left + 3, top + 3, false, dropdownWidth - 16, ThemeContext.TEXT);
    }

    @Override
    public boolean mouseInput(int x, int y, int width, int mouseX, int mouseY) {
        return mouseInput(x, y, width, mouseX, mouseY, MouseCompat.getEventButton(), MouseCompat.getEventButtonState());
    }

    @Override
    public boolean mouseInput(int x, int y, int width, int mouseX, int mouseY, int button, boolean pressed) {
        if (pressed && button == 0 && isOverHeader(x, y, width, mouseX, mouseY)) {
            open = !open;
            if (open) openAmount.setValue(Math.max(openAmount.getValue(), 0.001f));
            openAmount.setTarget(open ? 1f : 0f);
            openAmount.resetTimer();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseInputOverlay(int x, int y, int width, int mouseX, int mouseY) {
        return mouseInputOverlay(x, y, width, mouseX, mouseY, MouseCompat.getEventButton(), MouseCompat.getEventButtonState());
    }

    @Override
    public boolean mouseInputOverlay(int x, int y, int width, int mouseX, int mouseY, int button, boolean pressed) {
        if (!pressed || button != 0 || !overlayActive() || isOverHeader(x, y, width, mouseX, mouseY)) {
            return false;
        }

        boolean wasOpen = open;
        closeOverlay();
        if (!wasOpen) return true;

        int ordinal = overlayOrdinalAt(x, y, width, mouseX, mouseY, overlayShownHeight());
        if (ordinal < 0) return true;

        selected = ordinal;
        if (useOrdinal) {
            option.set(selected);
        } else {
            option.set(values[selected]);
        }
        return true;
    }

    @Override
    public void resetTransientState() {
        open = false;
        openAmount.setValue(0f);
    }

    @Override
    public boolean keyboardInput() {
        return false;
    }
}
