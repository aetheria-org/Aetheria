// SPDX-License-Identifier: LGPL-3.0-only
// Derived from MoulConfig (https://github.com/NotEnoughUpdates/MoulConfig)

package io.hamlook.aetheria.core.moulconfig.editors;

import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigProcessor;
import io.hamlook.aetheria.utils.KeybindHelper;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.Utils;
import io.hamlook.aetheria.utils.compat.DrawContextUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.GuiScreenUtils;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import io.hamlook.aetheria.utils.compat.MouseCompat;
import io.hamlook.aetheria.utils.render.TextRenderUtils;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;

import static io.hamlook.aetheria.Resources.DELETE;

public class GuiOptionEditorDraggableList extends GuiOptionEditor {

    private final String[] exampleText;
    private final List<Integer> activeText;
    private int currentDragging = -1;
    private int dragStartIndex = -1;

    private long trashHoverTime = -1;

    private int dragOffsetX = -1;
    private int dragOffsetY = -1;

    private boolean dropdownOpen = false;

    public GuiOptionEditorDraggableList(ConfigProcessor.ProcessedOption option, String[] exampleText) {
        super(option);
        this.exampleText = exampleText;
        this.activeText = (List<Integer>) option.get();
    }

    private List<Integer> remainingOptions() {
        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < exampleText.length; i++) {
            remaining.add(i);
        }
        remaining.removeAll(activeText);
        return remaining;
    }

    private static int clampOrigin(int value, int size, int limit) {
        int max = Math.max(4, limit - size - 4);
        return Math.max(4, Math.min(value, max));
    }

    @Override
    public int getHeight() {
        int height = super.getHeight() + 13;

        for (int strIndex : activeText) {
            if (strIndex < 0 || strIndex >= exampleText.length) {
                continue;
            }
            String str = exampleText[strIndex];
            height += 10 * str.split("\n").length;
        }

        return height;
    }

    @Override
    public void render(int x, int y, int width) {
        super.render(x, y, width);

        int height = getHeight();

        ThemeContext.texturedButton(MinecraftCompat.getFontRenderer(), "Add",
                controlLeft(x, width, ThemeContext.TEXTURED_BUTTON_W),
                controlY(y, 45, ThemeContext.TEXTURED_BUTTON_H), 44);

        long currentTime = System.currentTimeMillis();
        if (trashHoverTime < 0) {
            float greenBlue = LerpUtils.clampZeroOne((currentTime + trashHoverTime) / 250f);
            GlStateManagerCompat.color(1, greenBlue, greenBlue, 1);
        } else {
            float greenBlue = LerpUtils.clampZeroOne((250 + trashHoverTime - currentTime) / 250f);
            GlStateManagerCompat.color(1, greenBlue, greenBlue, 1);
        }
        int deleteX = controlCenterX(x, width) + 27;
        TextureCompat.drawBoundTextured(DELETE, deleteX, controlY(y, 45, 14), 11, 14, 0, 0, 1, 1);
        GlStateManagerCompat.resetColor();

        ThemeContext.inset(x + 5, y + 45, width - 10, height - 50);

        int i = 0;
        int yOff = 0;
        for (int strIndex : activeText) {
            if (strIndex < 0 || strIndex >= exampleText.length) {
                i++;
                continue;  // Skip invalid indices
            }
            String str = exampleText[strIndex];

            String[] multilines = str.split("\n");

            int ySize = multilines.length * 10;

            if (i++ != dragStartIndex) {
                for (int multilineIndex = 0; multilineIndex < multilines.length; multilineIndex++) {
                    String line = multilines[multilineIndex];
                    Utils.drawStringScaledMaxWidth(line + EnumChatFormatting.RESET, MinecraftCompat.getFontRenderer(), x + 20, y + 50 + yOff + multilineIndex * 10, true, width - 20, ThemeContext.TEXT);
                }
                DrawContextUtils.drawText(MinecraftCompat.getFontRenderer(), "≡", x + 10, y + 50 + yOff + ySize / 2 - 4, ThemeContext.ACCENT, true);
            }

            yOff += ySize;
        }
    }

    @Override
    public void renderOverlay(int x, int y, int width) {
        super.renderOverlay(x, y, width);

        if (dropdownOpen) {
            List<Integer> remaining = remainingOptions();

            FontRenderer fr = MinecraftCompat.getFontRenderer();
            int dropdownWidth = Math.min(width / 2 - 10, 150);
            int left = dragOffsetX;
            int top = dragOffsetY;

            int dropdownHeight = -1 + 12 * remaining.size();

            int main = ThemeContext.PANEL;
            int outline = ThemeContext.ACCENT;
            DrawContextUtils.fill(left, top, left + 1, top + dropdownHeight, outline); //Left
            DrawContextUtils.fill(left + 1, top, left + dropdownWidth, top + 1, outline); //Top
            DrawContextUtils.fill(left + dropdownWidth - 1, top + 1, left + dropdownWidth, top + dropdownHeight, outline); //Right
            DrawContextUtils.fill(left + 1, top + dropdownHeight - 1, left + dropdownWidth - 1, top + dropdownHeight, outline); //Bottom
            DrawContextUtils.fill(left + 1, top + 1, left + dropdownWidth - 1, top + dropdownHeight - 1, main); //Middle

            int dropdownY = -1;
            for (int strIndex : remaining) {
                String str = exampleText[strIndex];
                if (str.isEmpty()) {
                    str = "<NONE>";
                }
                TextRenderUtils.drawStringScaledMaxWidth(str.replaceAll("(\n.*)+", " ..."), fr, left + 3, top + 3 + dropdownY, false, dropdownWidth - 6, ThemeContext.TEXT);
                dropdownY += 12;
            }
        } else if (currentDragging >= 0) {
            int opacity = 0x80;
            long currentTime = System.currentTimeMillis();
            if (trashHoverTime < 0) {
                float greenBlue = LerpUtils.clampZeroOne((currentTime + trashHoverTime) / 250f);
                opacity = (int) (opacity * greenBlue);
            } else {
                float greenBlue = LerpUtils.clampZeroOne((250 + trashHoverTime - currentTime) / 250f);
                opacity = (int) (opacity * greenBlue);
            }

            if (opacity < 20) return;

            int[] mouse = KeybindHelper.getMouseCoords(GuiScreenUtils.getScaledWindowWidth(), GuiScreenUtils.getScaledWindowHeight());
            int mouseX = mouse[0], mouseY = mouse[1];

            String str = exampleText[currentDragging];

            String[] multilines = str.split("\n");

            GlStateManagerCompat.enableBlend();
            for (int multilineIndex = 0; multilineIndex < multilines.length; multilineIndex++) {
                String line = multilines[multilineIndex];
                Utils.drawStringScaledMaxWidth(line + EnumChatFormatting.RESET, MinecraftCompat.getFontRenderer(), dragOffsetX + mouseX + 10, dragOffsetY + mouseY + multilineIndex * 10, true, width - 20, 0xffffff | (opacity << 24));
            }

            int ySize = multilines.length * 10;

            DrawContextUtils.drawText(MinecraftCompat.getFontRenderer(), "\u2261", dragOffsetX + mouseX, dragOffsetY + mouseY + ySize / 2 - 4, 0xffffff, true);
        }
    }

    @Override
    public boolean mouseInput(int x, int y, int width, int mouseX, int mouseY) {
        return mouseInput(x, y, width, mouseX, mouseY, MouseCompat.getEventButton(), MouseCompat.getEventButtonState());
    }

    @Override
    public boolean mouseInput(int x, int y, int width, int mouseX, int mouseY, int button, boolean pressed) {
        if (!pressed && !dropdownOpen && dragStartIndex >= 0 && button == 0 && mouseX >= controlCenterX(x, width) + 27 - 3 && mouseX <= controlCenterX(x, width) + 27 + 11 + 3 && mouseY >= controlY(y, 45, 14) - 3 && mouseY <= controlY(y, 45, 14) + 14 + 3) {
            activeText.remove(dragStartIndex);
            currentDragging = -1;
            dragStartIndex = -1;
            return false;
        }

        if (!MouseCompat.isButtonDown(0) || dropdownOpen) {
            currentDragging = -1;
            dragStartIndex = -1;
            if (trashHoverTime > 0) trashHoverTime = -System.currentTimeMillis();
        } else if (currentDragging >= 0 && mouseX >= controlCenterX(x, width) + 27 - 3 && mouseX <= controlCenterX(x, width) + 27 + 11 + 3 && mouseY >= controlY(y, 45, 14) - 3 && mouseY <= controlY(y, 45, 14) + 14 + 3) {
            if (trashHoverTime < 0) trashHoverTime = System.currentTimeMillis();
        } else {
            if (trashHoverTime > 0) trashHoverTime = -System.currentTimeMillis();
        }

        if (pressed) {
            int height = getHeight();

            if (dropdownOpen) {
                List<Integer> remaining = remainingOptions();

                int dropdownWidth = Math.min(width / 2 - 10, 150);
                int left = dragOffsetX;
                int top = dragOffsetY;

                int dropdownHeight = -1 + 12 * remaining.size();

                if (mouseX > left && mouseX < left + dropdownWidth && mouseY > top && mouseY < top + dropdownHeight) {
                    int dropdownY = -1;
                    for (int strIndex : remaining) {
                        if (mouseY < top + dropdownY + 12) {
                            activeText.add(strIndex);
                            if (remaining.size() == 1) dropdownOpen = false;
                            return true;
                        }

                        dropdownY += 12;
                    }
                }

                dropdownOpen = false;
                return true;
            }

            int addX = controlLeft(x, width, ThemeContext.TEXTURED_BUTTON_W);
            int addY = controlY(y, 45, ThemeContext.TEXTURED_BUTTON_H);
            if (activeText.size() < exampleText.length && mouseX > addX && mouseX < addX + ThemeContext.TEXTURED_BUTTON_W && mouseY > addY && mouseY < addY + ThemeContext.TEXTURED_BUTTON_H) {
                dropdownOpen = !dropdownOpen;
                int dropdownWidth = Math.min(width / 2 - 10, 150);
                int dropdownHeight = -1 + 12 * remainingOptions().size();
                dragOffsetX = clampOrigin(mouseX, dropdownWidth, GuiScreenUtils.getScaledWindowWidth());
                dragOffsetY = clampOrigin(mouseY, dropdownHeight, GuiScreenUtils.getScaledWindowHeight());
                return true;
            }

            if (button == 0 && mouseX > x + 5 && mouseX < x + width - 5 && mouseY > y + 45 && mouseY < y + height - 6) {
                int yOff = 0;
                int i = 0;
                for (int strIndex : activeText) {
                    if (strIndex < 0 || strIndex >= exampleText.length) {
                        i++;
                        continue;
                    }
                    int ySize = 10 * exampleText[strIndex].split("\n").length;
                    if (mouseY < y + 50 + yOff + ySize) {
                        dragOffsetX = x + 10 - mouseX;
                        dragOffsetY = y + 50 + yOff - mouseY;

                        currentDragging = strIndex;
                        dragStartIndex = i;
                        break;
                    }
                    yOff += ySize;
                    i++;
                }
            }
        } else if (button == -1 && currentDragging >= 0) {
            int yOff = 0;
            int i = 0;
            for (int strIndex : activeText) {
                if (strIndex < 0 || strIndex >= exampleText.length) {
                    i++;
                    continue;
                }
                if (dragOffsetY + mouseY + 4 < y + 50 + yOff + 10) {
                    activeText.remove(dragStartIndex);
                    activeText.add(i, currentDragging);

                    dragStartIndex = i;
                    break;
                }
                yOff += 10 * exampleText[strIndex].split("\n").length;
                i++;
            }
        }

        return false;
    }

    @Override
    public boolean keyboardInput() {
        return false;
    }

    @Override
    public void resetTransientState() {
        currentDragging = -1;
        dragStartIndex = -1;
        dragOffsetX = -1;
        dragOffsetY = -1;
        dropdownOpen = false;
        trashHoverTime = -1;
    }
}
