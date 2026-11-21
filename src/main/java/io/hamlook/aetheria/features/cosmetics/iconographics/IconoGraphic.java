package io.hamlook.aetheria.features.cosmetics.iconographics;

import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.features.cosmetics.iconographics.vars.ItemStat;
import io.hamlook.aetheria.features.cosmetics.iconographics.vars.Rarity;
import io.hamlook.aetheria.features.misc.itemList.ItemRegistry;
import io.hamlook.aetheria.features.misc.itemList.SkyblockItem;
import io.hamlook.aetheria.utils.ColorUtils;
import io.hamlook.aetheria.utils.StringUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.RenderHelperCompat;
import io.hamlook.aetheria.utils.item.ItemUtils;
import io.hamlook.aetheria.utils.render.ItemRenderUtils;
import io.hamlook.aetheria.utils.render.NineSliceUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.apache.commons.lang3.StringUtils.repeat;

public class IconoGraphic {

    private static final ResourceLocation BACKGROUND = new ResourceLocation("aetheria","iconographic/background.png");
    private static final ResourceLocation ICON_BG = new ResourceLocation("aetheria","iconographic/icon_bg.png");
    private static final ResourceLocation LEFT_SEPARATOR = new ResourceLocation("aetheria","iconographic/left_separator.png");
    private static final ResourceLocation RIGHT_SEPARATOR = new ResourceLocation("aetheria","iconographic/right_separator.png");

    public static final ResourceLocation FONT_RESOURCE = new ResourceLocation("aetheria","iconographic/font.png");
    public static IconFontRenderer fontRenderer = new IconFontRenderer();


    public static boolean apply(ItemStack stack,int x,int y){
        if(!ATHRConfig.feature.cosmetics.iconoGraphicConfig.iconographicEnabled) return false;
        if(!ItemUtils.isSkyblockItem(stack) && !isValidItem(stack)) return false;
        int height = 150;
        GlStateManagerCompat.pushMatrix();
        try {
            GlStateManagerCompat.disableRescaleNormal();
            RenderHelperCompat.disableStandardItemLighting();
            GlStateManagerCompat.disableLighting();
            GlStateManagerCompat.disableDepth();
            GlStateManagerCompat.enableAlpha();
            GlStateManagerCompat.enableBlend();

            drawTooltip(stack,x,y,height);
        }finally {
            GlStateManagerCompat.disableBlend();
            GlStateManagerCompat.disableAlpha();
            GlStateManagerCompat.enableLighting();
            GlStateManagerCompat.enableDepth();
            RenderHelperCompat.enableStandardItemLighting();
            GlStateManagerCompat.enableRescaleNormal();
            GlStateManagerCompat.disableLighting();
        }
        GlStateManagerCompat.popMatrix();
        return true;
    }

    private static boolean isValidItem(ItemStack stack) {
        return getRarity(ItemUtils.getLoreLines(stack)) != Rarity.UNKNOWN;
    }


    private static void drawTooltip(ItemStack stack, int x, int y, int height) {
        List<String> lore = ItemUtils.getLoreLines(stack);
        Color accent = new Color(getRarity(lore).color);
        String itemID = ItemUtils.getEffectiveItemId(stack);
        SkyblockItem item = ItemRegistry.getItem(itemID);
        int width = Math.max(120,fontRenderer.getTextWidth(buildModalName(item,stack)) + 30);

        // Background
        NineSliceUtils.draw(BACKGROUND,
                x,y,width,height,5,99,
                accent);

        // Item Render
        float itemRenderCenter = x + 12;
        int yOffset = 2;
        yOffset += drawStackSlot(item,stack,itemRenderCenter,(int)((x+width)-itemRenderCenter-2),y+yOffset,accent);
        yOffset += drawStats(stack,x + 4,y+yOffset);
    }

    private static Rarity getRarity(@NotNull List<String> lore) {
        String line = lore.get(lore.size()-1);
        String rarity = line.split(" ")[0];
        if(line.contains("§k")){
            rarity = line.split(" ")[1];
        }
        return Rarity.get(StringUtils.cleanColour(rarity));
    }

    private static int drawStackSlot(SkyblockItem stack,ItemStack itemStack,float center,int width, int y,Color accent) {
        GlStateManagerCompat.disableDepth();

        NineSliceUtils.draw(ICON_BG,
                (int) (center-10),y,20,20,5,15,accent);
        ItemRenderUtils.drawItemStack(itemStack,(int)(center-8),y+2);
        // Item rendering may enable depth testing again. Keep the title,
        // stars, separators, and stats above inventory depth-buffer contents.
        GlStateManagerCompat.disableDepth();
        // Stuff Derived from Name
        drawSeparators(center, y + 12, 10,width, 7, SEPARATOR_RIGHT, accent);
        fontRenderer.drawString(buildModalName(stack,itemStack),(int)center + 12,y+5,accent.getRGB());
        int yOffset = drawStars(itemStack,center,y);
        return 20 + yOffset;
    }

    private static int drawStats(ItemStack itemStack, float xStart, int y) {
        HashMap<ItemStat,String> statValues = new HashMap<>();
        String pattern = "([^:]+):([^:]+)";
        Pattern p = Pattern.compile(pattern);
        List<String> lore = ItemUtils.getLoreLines(itemStack);
        for(String line : lore){
            if(line.isEmpty()) break;
            Matcher matcher = p.matcher(line);
            if(matcher.matches()){
                String stat = ColorUtils.stripColor(matcher.group(1));
                ItemStat itemStat = ItemStat.get(stat);
                String value = matcher.group(2).trim();
                Aetheria.logger.info("Captured value: [" + value + "]");
                statValues.put(itemStat,value);
            }
        }

        int yOffset = 0;
        for(Map.Entry<ItemStat,String> stat : statValues.entrySet()){
            ItemStat stat1 = stat.getKey();
            String value = stat.getValue();
            String label = stat1.icon + " " + stat1.name + ": " + value;
            fontRenderer.drawString(label, xStart, y + yOffset, stat1.color.getRGB(), false);
            yOffset += 8;
        }
        return yOffset + 5;
    }

    private static int drawStars(ItemStack itemStack,float center,int y){
        boolean compactStars = ATHRConfig.feature.cosmetics.iconoGraphicConfig.compactStars;
        Integer masterValue = getExtraAttribute(itemStack, "master_stars", Integer.class);
        int master = masterValue == null ? 0 : masterValue;
        int offset = 12;
        if (master != 0) {
            String masterText = compactStars
                    ? "§c" + master + "✪"
                    : "§c" + repeat("✪", master);
            fontRenderer.drawString(masterText, (int) (center + offset), y + 19, -1);
            offset += fontRenderer.getStringWidth(masterText) + (compactStars ? 5 : 0);
        }

        Integer starsValue = getExtraAttribute(itemStack, "stars", Integer.class);
        int stars = starsValue == null ? 0 : starsValue;
        if (stars != 0) {
            String starsText = compactStars
                    ? "§e" + stars + "✪"
                    : "§e" + repeat("✪", stars);
            fontRenderer.drawString(starsText, (int) (center + offset), y + 19, -1);
            offset += fontRenderer.getStringWidth(starsText) + 5;
        }
        if(stars == 0 && master == 0) return 0;
        return IconFontRenderer.ICON_ADVANCE+5;
    }

    private static String buildModalName(SkyblockItem stack,ItemStack itemStack) {
        if(stack == null){
            return ColorUtils.stripColor(itemStack.getDisplayName());
        }
        String modifier = getExtraAttribute(itemStack,"modifier",String.class);
        if(modifier == null){
            return ColorUtils.stripColor(stack.displayName);
        }
        return ColorUtils.stripColor(ItemRegistry.toTitleCase(modifier) + " " + stack.displayName);
    }

    private static <T> T getExtraAttribute(ItemStack itemStack, String id, Class<T> type) {
        NBTTagCompound extra = ItemUtils.getExtraAttributes(itemStack);
        if (extra == null || !extra.hasKey(id)) return null;

        Object value;

        if (type == String.class && extra.hasKey(id, 8)) {
            value = extra.getString(id);
        } else if (type == Boolean.class && extra.hasKey(id, 1)) {
            value = extra.getBoolean(id);
        } else if (type == Byte.class && extra.hasKey(id, 1)) {
            value = extra.getByte(id);
        } else if (type == Short.class && extra.hasKey(id, 2)) {
            value = extra.getShort(id);
        } else if (type == Integer.class && extra.hasKey(id, 3)) {
            value = extra.getInteger(id);
        } else if (type == Long.class && extra.hasKey(id, 4)) {
            value = extra.getLong(id);
        } else if (type == Float.class && extra.hasKey(id, 5)) {
            value = extra.getFloat(id);
        } else if (type == Double.class && extra.hasKey(id, 6)) {
            value = extra.getDouble(id);
        } else if (type == NBTTagCompound.class && extra.hasKey(id, 10)) {
            value = extra.getCompoundTag(id);
        } else {
            return null;
        }

        return type.cast(value);
    }

    public static final int SEPARATOR_BOTH  = 0;
    public static final int SEPARATOR_LEFT  = 1;
    public static final int SEPARATOR_RIGHT = 2;
    private static void drawSeparators(float center,float yPos, float separatorOffset,
                                       int width,int height,int type,Color tint) {
        if (type == SEPARATOR_BOTH || type == SEPARATOR_LEFT) {
            NineSliceUtils.drawHorizontalThreeSlice(
                    LEFT_SEPARATOR,
                    Math.round(center - (width + separatorOffset)), Math.round(yPos),
                    width, height, 5, 50, 7, tint
            );
        }

        if (type == SEPARATOR_BOTH || type == SEPARATOR_RIGHT) {
            NineSliceUtils.drawHorizontalThreeSlice(
                    RIGHT_SEPARATOR,
                    Math.round(center + separatorOffset), Math.round(yPos),
                    width, height, 5, 50, 7, tint
            );
        }
    }

}
