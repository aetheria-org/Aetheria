package io.hamlook.aetheria.features.cosmetics.iconographics;

import io.hamlook.aetheria.features.misc.itemList.SkyblockItem;
import net.minecraft.item.ItemStack;

import java.awt.Color;

/** Shared input and layout data for one iconographic tooltip render. */
public final class IconographicContext {
    public final ItemStack stack;
    public final SkyblockItem skyblockItem;
    public final int x;
    public final int y;
    public final int width;
    public final Color accent;

    public IconographicContext(ItemStack stack, SkyblockItem skyblockItem,
                               int x, int y, int width, Color accent) {
        this.stack = stack;
        this.skyblockItem = skyblockItem;
        this.x = x;
        this.y = y;
        this.width = width;
        this.accent = accent;
    }

    public IconographicContext atY(int y) {
        return new IconographicContext(stack, skyblockItem, x, y, width, accent);
    }
}
