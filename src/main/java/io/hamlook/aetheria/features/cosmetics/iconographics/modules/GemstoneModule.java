package io.hamlook.aetheria.features.cosmetics.iconographics.modules;

import io.hamlook.aetheria.features.cosmetics.iconographics.IconoGraphic;
import io.hamlook.aetheria.features.cosmetics.iconographics.IconographicContext;
import io.hamlook.aetheria.utils.ColorUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.item.ItemUtils;
import io.hamlook.aetheria.utils.render.RenderUtils;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Renders item gemstone slots as compact cards beneath the stat section. */
public final class GemstoneModule implements IconographicModule {
    private static final List<String> VALID_ICONS = Arrays.asList(
            "❤", "❈", "☘", "✎", "⸕", "✧", "❁", "❂", "☠", "☂", "⚔", "☤", "✦"
    );
    private static final Pattern BRACKET_PATTERN = Pattern.compile("\\[([^\\]]*)\\]");
    private static final Pattern COLOR_CODE = Pattern.compile("§([0-9a-f])", Pattern.CASE_INSENSITIVE);

    private static final class Gemstone {
        final String icon;
        final String name;
        final Color gemstoneColor;
        final Color tierColor;
        final boolean locked;
        final boolean unused;

        Gemstone(String icon, String name, Color gemstoneColor, Color tierColor,
                 boolean locked, boolean unused) {
            this.icon = icon;
            this.name = name;
            this.gemstoneColor = gemstoneColor;
            this.tierColor = tierColor;
            this.locked = locked;
            this.unused = unused;
        }
    }

    @Override
    public int render(IconographicContext context) {
        List<String> lore = ItemUtils.getLoreLines(context.stack);
        List<Gemstone> gemstones = parseGemstones(lore, context.accent);
        if (gemstones.isEmpty()) return 0;

        IconoGraphic.fontRenderer.drawCenteredString("GEMSTONES",context.x + context.width/2,context.y+2,new Color(0xAAAAAA));

        final int maxCardWidth = 33; // 75% of a 44x30 primary stat card.
        final int gap = 4;
        int cardWidth = Math.min(maxCardWidth,
                (context.width - 12 - gap * (gemstones.size() - 1)) / gemstones.size());
        cardWidth = Math.max(14, cardWidth);
        int labelWidth = Math.max(1, cardWidth - 4);
        List<List<String>> labels = new ArrayList<>();
        int cardHeight = 23;
        for (Gemstone gemstone : gemstones) {
            String label = gemstone.locked ? "LOCKED"
                    : (gemstone.unused ? "EMPTY" : gemstone.name);
            List<String> lines = wrapWords(label, labelWidth);
            labels.add(lines);
            cardHeight = Math.max(cardHeight, 17 + lines.size() * 6);
        }
        int groupWidth = cardWidth * gemstones.size() + gap * (gemstones.size() - 1);
        int x = context.x + (context.width - groupWidth) / 2;
        int y = context.y + 8;

        for (int i = 0; i < gemstones.size(); i++) {
            drawGemstoneCard(gemstones.get(i), labels.get(i), x, y, cardWidth, cardHeight);
            x += cardWidth + gap;
        }
        return cardHeight + 13;
    }

    private static List<Gemstone> parseGemstones(List<String> lore, Color accent) {
        List<Gemstone> gemstones = new ArrayList<>();
        if (lore == null) return gemstones;

        // Slot symbols share one bracketed lore line; skip all other bracketed
        // text and preserve the formatting codes that tint each symbol.
        for (String line : lore) {
            if (line == null) continue;
            Matcher brackets = BRACKET_PATTERN.matcher(line);
            boolean foundOnLine = false;
            while (brackets.find()) {
                Gemstone gemstone = parseGemstone(brackets.group(1),
                        line.substring(0, brackets.start()), accent);
                if (gemstone != null) {
                    gemstones.add(gemstone);
                    foundOnLine = true;
                }
            }
            if (foundOnLine) break;
        }
        return gemstones;
    }

    private static Gemstone parseGemstone(String rawContents, String prefix, Color accent) {
        String plain = ColorUtils.stripColor(rawContents);
        String icon = null;
        int iconIndex = -1;
        for (int i = 0; i < plain.length(); i++) {
            String candidate = String.valueOf(plain.charAt(i));
            if (VALID_ICONS.contains(candidate)) {
                icon = candidate;
                iconIndex = i;
                break;
            }
        }
        if (icon == null) return null;

        String iconCode = colorBeforeGlyph(rawContents, iconIndex);
        String tierCode = lastColorCode(prefix);
        Color tierColor = tierCode == null ? accent : colorCodeToColor(tierCode);
        Color gemstoneColor = iconCode == null ? Color.WHITE : colorCodeToColor(iconCode);
        boolean darkTier = isColor(tierColor, 0x555555);
        boolean locked = darkTier && isColor(gemstoneColor, 0x555555);
        boolean unused = isColor(gemstoneColor, 0xAAAAAA);
        String name = locked || unused ? "" : codeToName(iconCode);
        return new Gemstone(icon, name, gemstoneColor, tierColor, locked, unused);
    }

    private static String colorBeforeGlyph(String raw, int plainIndex) {
        int plainPos = 0;
        String lastColor = null;
        for (int i = 0; i < raw.length();) {
            if (raw.charAt(i) == '§' && i + 1 < raw.length()) {
                String code = String.valueOf(raw.charAt(i + 1));
                if (code.matches("(?i)[0-9a-f]")) lastColor = code;
                i += 2;
                continue;
            }
            if (plainPos == plainIndex) return lastColor;
            plainPos++;
            i++;
        }
        return lastColor;
    }

    private static String lastColorCode(String text) {
        Matcher matcher = COLOR_CODE.matcher(text);
        String color = null;
        while (matcher.find()) color = matcher.group(1);
        return color;
    }

    private static void drawGemstoneCard(Gemstone gemstone, List<String> labelLines,
                                         int x, int y, int width, int height) {
        int rgb = gemstone.tierColor.getRGB() & 0x00FFFFFF;
        RenderUtils.drawRoundedRect(x, y, width, height, 3, 0xAA100B16);
        RenderUtils.drawRoundedBorder(x, y, x + width, y + height, 3, 0x78000000 | rgb);
        RenderUtils.drawRoundedRect(x + 4, y + 1, Math.max(1, width - 8), 1, 0,
                0xCC000000 | rgb);

        // The icon is the focal point; scale it modestly while centering its
        // visible glyph in the smaller-than-stat slot card.
        GlStateManagerCompat.pushMatrix();
        try {
            GlStateManagerCompat.translate(x + width / 2f, y + 6f, 0f);
            GlStateManagerCompat.scale(1.25f, 1.25f, 1f);
            GlStateManagerCompat.translate(-(x + width / 2f), -(y + 6f), 0f);
            IconoGraphic.fontRenderer.drawCenteredString(gemstone.icon,
                    x + width / 2, y + 6, gemstone.gemstoneColor);
        } finally {
            GlStateManagerCompat.popMatrix();
        }
        if (!labelLines.isEmpty()) {
            Color labelColor = gemstone.locked || gemstone.unused
                    ? new Color(0xAAAAAA) : gemstone.gemstoneColor;
            int lineHeight = 6;
            int contentHeight = 9 + 3 + labelLines.size() * lineHeight;
            int cursorY = y + (height - contentHeight) / 2 + 9 + 3;
            for (String line : labelLines) {
                drawCenteredFit(line, x + width / 2, cursorY + lineHeight / 2,
                        labelColor, width - 4, 0.72f);
                cursorY += lineHeight;
            }
        }
    }

    private static List<String> wrapWords(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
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
        float scale = Math.min(preferredScale,
                (float) maxWidth / IconoGraphic.fontRenderer.getTextWidth(text));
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

    private static boolean isColor(Color color, int rgb) {
        return (color.getRGB() & 0x00FFFFFF) == rgb;
    }

    private static String codeToName(String code) {
        if (code == null) return "Gemstone";
        switch (code.toLowerCase()) {
            case "c": return "Ruby";
            case "5": return "Amethyst";
            case "a": return "Jade";
            case "b": return "Sapphire";
            case "6": return "Amber";
            case "e": return "Topaz";
            case "d": return "Jasper";
            case "f": return "Opal";
            case "8": return "Onyx";
            case "3": return "Aquamarine";
            case "4": return "Citrine";
            case "2": return "Peridot";
            default: return "Gemstone";
        }
    }

    private static Color colorCodeToColor(String code) {
        if (code == null || code.isEmpty()) return Color.WHITE;
        switch (code.toLowerCase()) {
            case "0": return new Color(0x000000);
            case "1": return new Color(0x0000AA);
            case "2": return new Color(0x00AA00);
            case "3": return new Color(0x00AAAA);
            case "4": return new Color(0xAA0000);
            case "5": return new Color(0xAA00AA);
            case "6": return new Color(0xFFAA00);
            case "7": return new Color(0xAAAAAA);
            case "8": return new Color(0x555555);
            case "9": return new Color(0x5555FF);
            case "a": return new Color(0x55FF55);
            case "b": return new Color(0x55FFFF);
            case "c": return new Color(0xFF5555);
            case "d": return new Color(0xFF55FF);
            case "e": return new Color(0xFFFF55);
            default: return Color.WHITE;
        }
    }
}
