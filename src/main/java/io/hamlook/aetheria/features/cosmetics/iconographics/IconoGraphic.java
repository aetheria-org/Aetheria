package io.hamlook.aetheria.features.cosmetics.iconographics;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.features.cosmetics.iconographics.modules.GemstoneModule;
import io.hamlook.aetheria.features.cosmetics.iconographics.modules.IconographicModule;
import io.hamlook.aetheria.features.cosmetics.iconographics.modules.ItemStackModule;
import io.hamlook.aetheria.features.cosmetics.iconographics.modules.StatsModule;
import io.hamlook.aetheria.features.cosmetics.iconographics.vars.Rarity;
import io.hamlook.aetheria.features.misc.itemList.ItemRegistry;
import io.hamlook.aetheria.features.misc.itemList.SkyblockItem;
import io.hamlook.aetheria.utils.StringUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.RenderHelperCompat;
import io.hamlook.aetheria.utils.item.ItemUtils;
import io.hamlook.aetheria.utils.render.NineSliceUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Tooltip shell and ordered module dispatcher for the iconographic renderer. */
public final class IconoGraphic {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("aetheria", "iconographic/background.png");
    public static final ResourceLocation FONT_RESOURCE =
            new ResourceLocation("aetheria", "iconographic/font.png");
    private static final int TOOLTIP_HEIGHT = 250;
    private static final List<IconographicModule> MODULES = new ArrayList<>(Arrays.asList(
            new ItemStackModule(),
            new StatsModule(),
            new GemstoneModule()
    ));

    public static final int SEPARATOR_BOTH = 0;
    public static final int SEPARATOR_LEFT = 1;
    public static final int SEPARATOR_RIGHT = 2;
    private static final ResourceLocation LEFT_SEPARATOR =
            new ResourceLocation("aetheria", "iconographic/left_separator.png");
    private static final ResourceLocation RIGHT_SEPARATOR =
            new ResourceLocation("aetheria", "iconographic/right_separator.png");

    public static final IconFontRenderer fontRenderer = new IconFontRenderer();

    private IconoGraphic() {
    }

    /** Add a tooltip section after the built-in item and stats modules. */
    public static void registerModule(IconographicModule module) {
        if (module != null && !MODULES.contains(module)) MODULES.add(module);
    }

    public static boolean apply(ItemStack stack, int x, int y) {
        if (!ATHRConfig.feature.cosmetics.iconoGraphicConfig.iconographicEnabled) return false;
        if (!ItemUtils.isSkyblockItem(stack) && !isValidItem(stack)) return false;

        GlStateManagerCompat.pushMatrix();
        try {
            GlStateManagerCompat.disableRescaleNormal();
            RenderHelperCompat.disableStandardItemLighting();
            GlStateManagerCompat.disableLighting();
            GlStateManagerCompat.disableDepth();
            GlStateManagerCompat.enableAlpha();
            GlStateManagerCompat.enableBlend();
            drawTooltip(stack, x, y, TOOLTIP_HEIGHT);
        } finally {
            GlStateManagerCompat.disableBlend();
            GlStateManagerCompat.disableAlpha();
            GlStateManagerCompat.enableLighting();
            GlStateManagerCompat.enableDepth();
            RenderHelperCompat.enableStandardItemLighting();
            GlStateManagerCompat.enableRescaleNormal();
            GlStateManagerCompat.disableLighting();
            GlStateManagerCompat.popMatrix();
        }
        return true;
    }

    private static boolean isValidItem(ItemStack stack) {
        return getRarity(ItemUtils.getLoreLines(stack)) != Rarity.UNKNOWN;
    }

    private static void drawTooltip(ItemStack stack, int x, int y, int height) {
        List<String> lore = ItemUtils.getLoreLines(stack);
        Color accent = new Color(getRarity(lore).color);
        SkyblockItem item = ItemRegistry.getItem(ItemUtils.getEffectiveItemId(stack));
        int width = Math.max(250, fontRenderer.getTextWidth(
                ItemStackModule.buildModalName(item, stack)) + 30);

        NineSliceUtils.draw(BACKGROUND, x, y, width, height, 6, 192, accent);

        int moduleY = y + 2;
        IconographicContext context = new IconographicContext(stack, item, x, moduleY, width, accent);
        for (IconographicModule module : MODULES) {
            int usedHeight = module.render(context.atY(moduleY));
            moduleY += Math.max(0, usedHeight);
        }
    }

    private static Rarity getRarity(@NotNull List<String> lore) {
        if (lore.isEmpty()) return Rarity.UNKNOWN;
        String line = lore.get(lore.size() - 1);
        if (line == null) return Rarity.UNKNOWN;
        String rarity = line.split(" ")[0];
        if (line.contains("§k")) {
            String[] words = line.split(" ");
            if (words.length >= 2) rarity = words[1];
        }
        return Rarity.get(StringUtils.cleanColour(rarity));
    }

    public static void drawSeparators(float center, float yPos, float separatorOffset,
                                      int width, int height, int type, Color tint) {
        if (type == SEPARATOR_BOTH || type == SEPARATOR_LEFT) {
            NineSliceUtils.drawHorizontalThreeSlice(LEFT_SEPARATOR,
                    Math.round(center - (width + separatorOffset)), Math.round(yPos),
                    width, height, 5, 50, 7, tint);
        }
        if (type == SEPARATOR_BOTH || type == SEPARATOR_RIGHT) {
            NineSliceUtils.drawHorizontalThreeSlice(RIGHT_SEPARATOR,
                    Math.round(center + separatorOffset), Math.round(yPos),
                    width, height, 5, 50, 7, tint);
        }
    }
}
