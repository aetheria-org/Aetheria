package io.hamlook.aetheria.features.storage;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.storage.Storage;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaStyle;
import io.hamlook.aetheria.events.RenderItemOverlayEvent;
import io.hamlook.aetheria.features.storage.utils.StorageParser;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.ContainerUtils;
import io.hamlook.aetheria.utils.compat.InventoryCompat;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.render.RenderUtils;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

@RegisterEvents
public class StorageSlotTips {

    private static final String STORAGE_TITLE = "Storage";

    private static boolean canRender() {
        if (ATHRConfig.feature == null) return false;
        if (StorageManager.isOverlayActive() || StorageManager.isTransitioning()) return false;
        return ContainerUtils.isInContainer(STORAGE_TITLE);
    }

    private static Tip tipFor(int slotIndex, ItemStack stack) {
        Storage.Tips tips = ATHRConfig.feature.storage.tips;

        int page = StorageParser.echestPage(slotIndex);
        if (page > 0) {
            if (!tips.enderChest.enabled) return null;
            if (tips.enderChest.hideLocked && StorageParser.isLockedEchest(StorageParser.echestTitle(stack)))
                return null;
            return new Tip(page, tips.enderChest.color, tips.enderChest.chromaMode, tips.enderChest.chromaSize);
        }

        page = StorageParser.backpackPage(slotIndex);
        if (page <= 0 || !tips.backpacks.enabled) return null;
        return new Tip(page, tips.backpacks.color, tips.backpacks.chromaMode, tips.backpacks.chromaSize);
    }

    private static int slotIndexAt(GuiContainer gui, int x, int y) {
        Container container = InventoryCompat.getContainer(gui);
        for (Object entry : InventoryCompat.ogetContainerSlots(container)) {
            Slot slot = (Slot) entry;
            if (slotX(slot) != x || slotY(slot) != y) continue;
            return ContainerUtils.isPlayerInventory(slot.inventory) ? -1 : slot.getSlotIndex();
        }
        return -1;
    }

    //#if MC < 1.21
    private static int slotX(Slot slot) {
        return slot.xDisplayPosition;
    }

    private static int slotY(Slot slot) {
        return slot.yDisplayPosition;
    }

    @HandleEvent
    public void onItemOverlay(RenderItemOverlayEvent event) {
        if (!canRender()) return;

        GuiScreen screen = MinecraftCompat.getCurrentScreen();
        if (!(screen instanceof GuiContainer)) return;

        Tip tip = tipFor(slotIndexAt((GuiContainer) screen, event.x, event.y), event.stack);
        if (tip == null) return;

        RenderUtils.drawTip(String.valueOf(tip.page), event.x, event.y, tip.color(event.x, event.y));
    }
    //#else
    //$$ private static int slotX(Slot slot) {
    //$$     return slot.x;
    //$$ }
    //$$ private static int slotY(Slot slot) {
    //$$     return slot.y;
    //$$ }
    //#endif

    private static final class Tip {
        private final int page;
        private final String color;
        private final int chromaMode;
        private final float chromaSize;

        private Tip(int page, String color, int chromaMode, float chromaSize) {
            this.page = page;
            this.color = color;
            this.chromaMode = chromaMode;
            this.chromaSize = chromaSize;
        }

        private int color(int x, int y) {
            if (ChromaColour.getSpeed(color) == 0) return ChromaColour.specialToSimpleRGB(color);
            return ChromaStyle.of(color, chromaMode, chromaSize).toArgb(x, y);
        }
    }
}