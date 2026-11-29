package io.hamlook.aetheria.features.cosmetics.iconographics.modules;

import io.hamlook.aetheria.features.cosmetics.iconographics.IconoGraphic;
import io.hamlook.aetheria.features.cosmetics.iconographics.IconographicContext;
import io.hamlook.aetheria.features.cosmetics.iconographics.vars.ItemStat;
import io.hamlook.aetheria.features.cosmetics.iconographics.vars.PrimaryStats;
import io.hamlook.aetheria.utils.ColorUtils;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.KeyboardCompat;
import io.hamlook.aetheria.utils.render.RenderUtils;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses item lore and draws primary stat cards and expandable stat rows. */
public final class StatsModule implements IconographicModule {
    private static final LerpUtils.LerpingFloat SECONDARY_STATS_PROGRESS =
            new LerpUtils.LerpingFloat(0f, 180);
    private static final Pattern STAT_PATTERN = Pattern.compile("([^:]+):([^:]+)");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("[-+]?\\d+(?:\\.\\d+)?");
    private static final Pattern BREAKING_POWER_PATTERN =
            Pattern.compile("^Breaking Power\\s+([-+]?\\d+(?:\\.\\d+)?)$");

    @Override
    public int render(IconographicContext context) {
        LinkedHashMap<ItemStat, String> statValues = parseStats(context.stack);
        if (statValues.isEmpty()) return 5;

        LinkedHashMap<ItemStat, String> primary = getPrimaryStats(statValues);
        if (primary.isEmpty()) {
            int rowsHeight = 0;
            for (Map.Entry<ItemStat, String> entry : statValues.entrySet()) {
                rowsHeight += drawStat(context, rowsHeight, entry.getKey(), entry.getValue(), 1f);
            }
            return rowsHeight + 5;
        }

        int primaryCardsHeight = drawPrimaryCards(context, primary, statValues);
        boolean shiftHeld = KeyboardCompat.isKeyDown(Keyboard.KEY_LSHIFT)
                || KeyboardCompat.isKeyDown(Keyboard.KEY_RSHIFT);
        float target = (shiftHeld && !statValues.isEmpty()) ? 1f : 0f;
        if (SECONDARY_STATS_PROGRESS.getTarget() != target) {
            SECONDARY_STATS_PROGRESS.setTarget(target);
            SECONDARY_STATS_PROGRESS.resetTimer();
        }
        SECONDARY_STATS_PROGRESS.tick();
        float progress = Math.max(0f, Math.min(1f, SECONDARY_STATS_PROGRESS.getValue()));

        int hintHeight = 0;
        if (!statValues.isEmpty() && !shiftHeld && progress < 0.1f) {
            int hintAlpha = Math.round(190f * (1f - progress));
            Color hintColor = new Color(170, 164, 180, hintAlpha);
            IconoGraphic.fontRenderer.drawCenteredString("SHIFT TO SHOW ALL",
                    Math.round(context.x + context.width / 2f),
                    context.y + primaryCardsHeight + 10, hintColor);
            hintHeight = 12;
        }

        int rowIndex = 0;
        if (progress > 0.001f) {
            for (Map.Entry<ItemStat, String> entry : statValues.entrySet()) {
                int rowY = context.y + primaryCardsHeight + 4 + rowIndex * 12
                        + Math.round(progress * 13f);
                drawStat(context, rowY - context.y, entry.getKey(), entry.getValue(), progress);
                rowIndex++;
            }
        }
        int separatorY = primaryCardsHeight + 8 + hintHeight
                + Math.round(progress * (statValues.size() + 1) * 12f);
        IconoGraphic.drawSeparators(context.x + context.width / 2f, context.y + separatorY,
                0, context.width / 2, 7, IconoGraphic.SEPARATOR_BOTH, context.accent);
        return separatorY + 10;
    }

    private static LinkedHashMap<ItemStat, String> parseStats(ItemStack stack) {
        LinkedHashMap<ItemStat, String> values = new LinkedHashMap<>();
        List<String> lore = io.hamlook.aetheria.utils.item.ItemUtils.getLoreLines(stack);
        if (lore == null) return values;
        for (String line : lore) {
            if (line == null || line.isEmpty()) continue;
            Matcher breakingPower = BREAKING_POWER_PATTERN.matcher(ColorUtils.stripColor(line).trim());
            if (breakingPower.matches()) {
                values.put(ItemStat.BREAKING_POWER, breakingPower.group(1));
                continue;
            }
            Matcher matcher = STAT_PATTERN.matcher(line);
            if (!matcher.matches()) continue;
            ItemStat stat = ItemStat.get(ColorUtils.stripColor(matcher.group(1)).trim());
            if (stat != ItemStat.UNKNOWN) values.put(stat, matcher.group(2).trim());
        }
        return values;
    }

    private static int drawPrimaryCards(IconographicContext context,
                                        LinkedHashMap<ItemStat, String> primary,
                                        LinkedHashMap<ItemStat, String> allStats) {
        int contentWidth = Math.max(0, context.width - 12);
        int gap = 5;
        int cardWidth = Math.min(44, (contentWidth - gap * (primary.size() - 1)) / primary.size());
        int groupWidth = cardWidth * primary.size() + gap * (primary.size() - 1);
        float groupX = context.x + 4 + (contentWidth - groupWidth) / 2f;

        List<List<String>> labels = new ArrayList<>();
        List<List<String>> values = new ArrayList<>();
        int cardHeight = 30;
        int maxTextWidth = Math.max(1, cardWidth - 6);
        for (Map.Entry<ItemStat, String> entry : primary.entrySet()) {
            labels.add(wrapWords(entry.getKey().name, maxTextWidth));
            values.add(wrapWords(entry.getValue().trim().split("\\s+")[0], maxTextWidth));
            int contentHeight = (labels.get(labels.size() - 1).size()
                    + values.get(values.size() - 1).size()) * 7 + 3;
            cardHeight = Math.max(cardHeight, contentHeight + 6);
        }

        int index = 0;
        for (Map.Entry<ItemStat, String> entry : primary.entrySet()) {
            allStats.remove(entry.getKey());
            float cardX = groupX + (cardWidth + gap) * index;
            drawPrimaryStat(entry.getKey(), labels.get(index), values.get(index),
                    cardX, context.y, cardWidth, cardHeight);
            index++;
        }
        return cardHeight;
    }

    private static void drawPrimaryStat(ItemStat key, List<String> labelLines, List<String> valueLines,
                                        float xPos, float yPos, int cardWidth, int cardHeight) {
        int x = Math.round(xPos);
        int y = Math.round(yPos);
        int rgb = key.color.getRGB() & 0x00FFFFFF;
        RenderUtils.drawRoundedRect(x, y, cardWidth, cardHeight, 4, 0xAA100B16);
        RenderUtils.drawRoundedBorder(x, y, x + cardWidth, y + cardHeight, 4, 0x78000000 | rgb);
        RenderUtils.drawRoundedRect(x + 6, y + 1, cardWidth - 12, 1, 0, 0xCC000000 | rgb);

        int lineHeight = 7;
        int contentHeight = (labelLines.size() + valueLines.size()) * lineHeight + 3;
        int cursorY = y + (cardHeight - contentHeight) / 2;
        Color labelColor = new Color(190, 184, 200);
        for (String line : labelLines) {
            drawCenteredFit(line, x + cardWidth / 2, cursorY + lineHeight / 2,
                    labelColor, cardWidth - 6, 0.78f);
            cursorY += lineHeight;
        }
        cursorY += 3;
        for (String line : valueLines) {
            drawCenteredFit(line, x + cardWidth / 2, cursorY + lineHeight / 2,
                    key.color, cardWidth - 6, 0.82f);
            cursorY += lineHeight;
        }
    }

    private static List<String> wrapWords(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            if (word.isEmpty()) continue;
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && IconoGraphic.fontRenderer.getTextWidth(candidate) > maxWidth) {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            } else {
                if (line.length() > 0) line.append(' ');
                line.append(word);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    private static void drawCenteredFit(String text, int xCenter, int yCenter, Color color,
                                        int maxWidth, float preferredScale) {
        int textWidth = Math.max(1, IconoGraphic.fontRenderer.getTextWidth(text));
        float scale = Math.min(preferredScale, (float) maxWidth / textWidth);
        GlStateManagerCompat.pushMatrix();
        try {
            GlStateManagerCompat.translate(xCenter, yCenter, 0f);
            GlStateManagerCompat.scale(scale, scale, 1f);
            GlStateManagerCompat.translate(-xCenter, -yCenter, 0f);
            IconoGraphic.fontRenderer.drawCenteredString(text, xCenter, yCenter, color);
        } finally {
            GlStateManagerCompat.popMatrix();
        }
    }

    private static LinkedHashMap<ItemStat, String> getPrimaryStats(Map<ItemStat, String> statValues) {
        List<Map.Entry<ItemStat, String>> candidates = new ArrayList<>();
        List<Map.Entry<ItemStat, String>> miningCandidates = new ArrayList<>();
        List<Map.Entry<ItemStat, String>> otherCandidates = new ArrayList<>();
        Map.Entry<ItemStat, String> breakingPower = null;
        boolean hasMiningPrimary = false;
        for (Map.Entry<ItemStat, String> entry : statValues.entrySet()) {
            if (PrimaryStats.getPrimaryStat(entry.getKey()) == null) continue;
            if (isMiningPrimary(entry.getKey())) {
                miningCandidates.add(entry);
                hasMiningPrimary = true;
            } else if (entry.getKey() == ItemStat.BREAKING_POWER) {
                breakingPower = entry;
            } else {
                otherCandidates.add(entry);
            }
        }

        Comparator<Map.Entry<ItemStat, String>> byScore =
                (left, right) -> Float.compare(primaryScore(right), primaryScore(left));
        if (hasMiningPrimary) {
            miningCandidates.sort(byScore);
            candidates.addAll(miningCandidates);
            if (candidates.size() < 5 && breakingPower != null) candidates.add(breakingPower);
            otherCandidates.sort(byScore);
            candidates.addAll(otherCandidates);
        } else {
            if (breakingPower != null) otherCandidates.add(breakingPower);
            candidates.addAll(otherCandidates);
            candidates.sort(byScore);
        }

        LinkedHashMap<ItemStat, String> primary = new LinkedHashMap<>();
        for (Map.Entry<ItemStat, String> entry : candidates) {
            if (primary.size() == 5) break;
            primary.put(entry.getKey(), entry.getValue());
        }
        return primary;
    }

    private static boolean isMiningPrimary(ItemStat stat) {
        return stat == ItemStat.PRISTINE || stat == ItemStat.GEMSTONE_FORTUNE
                || stat == ItemStat.MINING_FORTUNE || stat == ItemStat.GLOBAL_FORTUNE
                || stat == ItemStat.MINING_SPEED;
    }

    private static float primaryScore(Map.Entry<ItemStat, String> entry) {
        PrimaryStats metadata = PrimaryStats.getPrimaryStat(entry.getKey());
        if (metadata == null || metadata.comparisonScale <= 0f) return 0f;
        Matcher number = NUMBER_PATTERN.matcher(entry.getValue().replace(",", ""));
        if (!number.find()) return 0f;
        try {
            return Math.abs(Float.parseFloat(number.group())) / metadata.comparisonScale;
        } catch (NumberFormatException ignored) {
            return 0f;
        }
    }

    private static int drawStat(IconographicContext context, int yOffset,
                                ItemStat stat, String value, float alpha) {
        String finalValue = value.split(" ")[0];
        int x = context.x + 4;
        int y = context.y + yOffset;
        int labelWidth = IconoGraphic.fontRenderer.getTextWidth(stat.name);
        int valueWidth = IconoGraphic.fontRenderer.getTextWidth(finalValue);
        int valueX = x + context.width - 10 - valueWidth;
        Color color = new Color(stat.color.getRed(), stat.color.getGreen(), stat.color.getBlue(),
                Math.max(0, Math.min(255, Math.round(255f * alpha))));
        int separatorStart = x + labelWidth + 4;
        int separatorWidth = valueX - 4 - separatorStart;
        if (separatorWidth > 0) {
            IconoGraphic.drawSeparators(separatorStart, y + 1, 0, separatorWidth, 7,
                    IconoGraphic.SEPARATOR_RIGHT, color);
        }
        IconoGraphic.fontRenderer.drawString(stat.name, x, y, color.getRGB());
        IconoGraphic.fontRenderer.drawString(finalValue, valueX, y, color.getRGB());
        return 12;
    }
}
