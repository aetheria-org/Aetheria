package io.hamlook.aetheria.features.cosmetics.iconographics.modules;

import io.hamlook.aetheria.features.cosmetics.iconographics.IconoGraphic;
import io.hamlook.aetheria.features.cosmetics.iconographics.IconographicContext;
import io.hamlook.aetheria.features.misc.itemList.ItemRegistry;
import io.hamlook.aetheria.features.misc.itemList.SkyblockItem;
import io.hamlook.aetheria.utils.ColorUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import io.hamlook.aetheria.utils.item.ItemUtils;
import io.hamlook.aetheria.utils.render.ItemRenderUtils;
import io.hamlook.aetheria.utils.render.NineSliceUtils;
import io.hamlook.aetheria.utils.render.RenderUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

/** Draws the item icon, title, separators, and dungeon stars. */
public final class ItemStackModule implements IconographicModule {
    private static final ResourceLocation ICON_BG =
            new ResourceLocation("aetheria", "iconographic/icon_bg.png");
    private static final ResourceLocation STAR_RESOURCE =
            new ResourceLocation("aetheria", "iconographic/dungeon_stars.png");

    @Override
    public int render(IconographicContext context) {
        float itemCenter = context.x + 12f;
        int y = context.y;

        GlStateManagerCompat.disableDepth();
        NineSliceUtils.draw(ICON_BG, Math.round(itemCenter - 10), y, 20, 20, 5, 15, context.accent);
        ItemRenderUtils.drawItemStack(context.stack, Math.round(itemCenter - 8), y + 2);
        // Item rendering can re-enable depth testing; keep the header above inventory contents.
        GlStateManagerCompat.disableDepth();

        String title = buildModalName(context.skyblockItem, context.stack);
        IconoGraphic.fontRenderer.drawString(title, Math.round(itemCenter) + 12, y + 5,
                context.accent.getRGB());
        drawStars(context.stack,
                itemCenter + 15 + IconoGraphic.fontRenderer.getTextWidth(title), y + 3);
        int separatorWidth = Math.max(0, context.width - 14);
        IconoGraphic.drawSeparators(itemCenter, y + 11, 10, separatorWidth,
                7, IconoGraphic.SEPARATOR_RIGHT, context.accent);
        return 24;
    }

    public static String buildModalName(SkyblockItem item, ItemStack stack) {
        if (item == null) return ColorUtils.stripColor(stack.getDisplayName());
        String modifier = getExtraAttribute(stack, "modifier", String.class);
        if (modifier == null) return ColorUtils.stripColor(item.displayName);
        return ColorUtils.stripColor(ItemRegistry.toTitleCase(modifier) + " " + item.displayName);
    }

    private static void drawStars(ItemStack stack, float x, int y) {
        Integer masterValue = getExtraAttribute(stack, "master_stars", Integer.class);
        int master = masterValue == null ? 0 : masterValue;
        Integer starsValue = getExtraAttribute(stack, "stars", Integer.class);
        int stars = starsValue == null ? 0 : starsValue;

        if (stars <= 0 && master <= 0) return;
        int xOffset = 0;
        if (stars > 0) xOffset += drawStar(stars, x, y, new Color(0xFFFF00));
        if (master > 0) drawStar(master, x + xOffset, y, new Color(0xFF0000));
    }

    private static int drawStar(int stars, float x, int y, Color color) {
        if (stars < 1 || stars > 5) return 0;
        TextureCompat.bindTexture(STAR_RESOURCE);
        float uStart = (stars - 1) * (11f / 55f);
        float uEnd = uStart + 11f / 55f;
        GlStateManagerCompat.color(color.getRed() / 255f, color.getGreen() / 255f,
                color.getBlue() / 255f, color.getAlpha() / 255f);
        RenderUtils.drawTexturedRect(x, y, 11f, 11f, uStart, uEnd, 0f, 1f, GL11.GL_NEAREST);
        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        return 12;
    }

    private static <T> T getExtraAttribute(ItemStack stack, String id, Class<T> type) {
        NBTTagCompound extra = ItemUtils.getExtraAttributes(stack);
        if (extra == null || !extra.hasKey(id)) return null;

        Object value;
        if (type == String.class && extra.hasKey(id, 8)) value = extra.getString(id);
        else if (type == Boolean.class && extra.hasKey(id, 1)) value = extra.getBoolean(id);
        else if (type == Byte.class && extra.hasKey(id, 1)) value = extra.getByte(id);
        else if (type == Short.class && extra.hasKey(id, 2)) value = extra.getShort(id);
        else if (type == Integer.class && extra.hasKey(id, 3)) value = extra.getInteger(id);
        else if (type == Long.class && extra.hasKey(id, 4)) value = extra.getLong(id);
        else if (type == Float.class && extra.hasKey(id, 5)) value = extra.getFloat(id);
        else if (type == Double.class && extra.hasKey(id, 6)) value = extra.getDouble(id);
        else if (type == NBTTagCompound.class && extra.hasKey(id, 10)) value = extra.getCompoundTag(id);
        else return null;
        return type.cast(value);
    }
}
