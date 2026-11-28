package io.hamlook.aetheria.features.mining.forge;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.mining.ForgeConfig;
import io.hamlook.aetheria.events.ASMTickEvent;
import io.hamlook.aetheria.events.InventoryClosedEvent;
import io.hamlook.aetheria.events.InventoryFullyOpenedEvent;
import io.hamlook.aetheria.events.InventoryUpdatedEvent;
import io.hamlook.aetheria.events.TickPhase;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.ColorUtils;
import io.hamlook.aetheria.utils.SoundUtils;
import io.hamlook.aetheria.utils.chat.ChatUtils;
import io.hamlook.aetheria.utils.data.SkyblockData;
import io.hamlook.aetheria.utils.item.ItemUtils;
import io.hamlook.aetheria.utils.time.TimeFormatter;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RegisterEvents
public class ForgeTracker {

    private static final String PREFIX = "§b[ASM]§7 ";
    private static final String MENU_TITLE = "Forge";
    private static final int FIRST_MENU_SLOT = 10;
    private static final int FORGE_SLOT_COUNT = 7;
    private static final long TIME_TOLERANCE_MS = 1_500L;
    private static final long SAVE_INTERVAL_MS = 30_000L;
    private static final String[] SOUND_IDS = {
            "note.pling", "mob.enderdragon.growl", "mob.cat.meow", "random.orb", "random.levelup"
    };

    private static final Set<Integer> wasRunning = new HashSet<>();
    private static Object trackedData;
    private static boolean menuOpen;
    private static boolean dirty;
    private static long lastSaveMs;

    public static ForgeConfig config() {
        if (ATHRConfig.feature == null) return null;
        return ATHRConfig.feature.mining.forge;
    }

    public static void applyTabSlots(Map<Integer, String[]> parsed) {
        ForgeConfig cfg = config();
        if (cfg == null || !cfg.enabled || menuOpen || parsed.isEmpty()) return;
        syncDataIdentity();

        long now = System.currentTimeMillis();
        boolean changed = false;

        for (Map.Entry<Integer, String[]> entry : parsed.entrySet()) {
            int slot = entry.getKey();
            String name = entry.getValue()[0];
            String status = ColorUtils.stripColor(entry.getValue()[1]).trim();

            if (status.equals("EMPTY") || status.equals("LOCKED")) {
                changed |= clearSlot(slot);
                continue;
            }

            if (status.equals("Ready!")) {
                changed |= updateSlot(slot, new SlotUpdate(name, now));
                markReady(slot);
                continue;
            }

            long duration = TimeFormatter.parseDurationMs(status);
            if (duration < 0) continue;
            changed |= updateSlot(slot, new SlotUpdate(name, now + duration));
            wasRunning.add(slot);
        }

        markDirty(changed);
    }

    @HandleEvent
    public void onInventoryFullyOpened(InventoryFullyOpenedEvent event) {
        if (!MENU_TITLE.equals(event.getInventoryName())) return;
        menuOpen = true;
        applyMenuSlots(event.getInventoryItems(), -1);
    }

    @HandleEvent
    public void onInventoryUpdated(InventoryUpdatedEvent event) {
        if (!MENU_TITLE.equals(event.getInventoryName())) return;
        menuOpen = true;
        applyMenuSlots(event.getInventoryItems(), event.getChangedSlot());
    }

    @HandleEvent
    public void onInventoryClosed(InventoryClosedEvent event) {
        if (MENU_TITLE.equals(event.getInventoryName())) menuOpen = false;
    }

    private static void applyMenuSlots(Map<Integer, ItemStack> items, int changedSlot) {
        ForgeConfig cfg = config();
        if (cfg == null || !cfg.enabled || items == null) return;
        syncDataIdentity();

        long now = System.currentTimeMillis();
        boolean changed = false;

        for (int slot = 1; slot <= FORGE_SLOT_COUNT; slot++) {
            int containerSlot = slot + FIRST_MENU_SLOT - 1;
            if (changedSlot >= 0 && changedSlot != containerSlot) continue;

            SlotUpdate update = parseMenuSlot(items.get(containerSlot), now);
            if (update == null) {
                changed |= clearSlot(slot);
                continue;
            }

            changed |= updateSlot(slot, update);
            if (update.endTimeMs <= now) {
                markReady(slot);
            } else {
                wasRunning.add(slot);
            }
        }

        markDirty(changed);
    }

    private static SlotUpdate parseMenuSlot(ItemStack stack, long now) {
        if (stack == null) return null;

        String timeLine = ItemUtils.getLoreLine(stack, "Time Remaining:");
        if (timeLine == null) return null;

        String nameLine = ItemUtils.getLoreLine(stack, "Currently making:");
        String name = nameLine == null
                ? ItemUtils.getDisplayName(stack)
                : after(nameLine, "Currently making:");

        String status = ColorUtils.stripColor(after(timeLine, "Time Remaining:")).trim();
        if (status.startsWith("Completed")) return new SlotUpdate(name, now);

        long duration = TimeFormatter.parseDurationMs(status);
        if (duration < 0) return null;
        return new SlotUpdate(name, now + duration);
    }

    private static String after(String line, String marker) {
        int index = line.indexOf(marker);
        return index < 0 ? "" : line.substring(index + marker.length()).trim();
    }

    private static boolean updateSlot(int slot, SlotUpdate update) {
        ForgeStorage storage = ForgeStorage.getInstance();
        ForgeSlot current = storage.get(slot);
        if (current == null) {
            storage.put(slot, new ForgeSlot(slot, update.name, update.endTimeMs));
            return true;
        }

        boolean changed = false;
        if (update.name != null && !update.name.equals(current.name)) {
            current.name = update.name;
            changed = true;
        }
        if (Math.abs(current.endTimeMs - update.endTimeMs) > TIME_TOLERANCE_MS) {
            current.endTimeMs = update.endTimeMs;
            changed = true;
        }
        return changed;
    }

    private static boolean clearSlot(int slot) {
        boolean removed = ForgeStorage.getInstance().get(slot) != null;
        if (removed) ForgeStorage.getInstance().remove(slot);
        wasRunning.remove(slot);
        return removed;
    }

    private static void markReady(int slot) {
        if (!wasRunning.remove(slot)) return;
        ForgeSlot current = ForgeStorage.getInstance().get(slot);
        if (current != null) fireReady(Collections.singletonList(current));
    }

    private static void markDirty(boolean changed) {
        if (changed) dirty = true;
    }

    @HandleEvent
    public void onTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END) return;
        ForgeConfig cfg = config();
        if (cfg == null || !cfg.enabled) return;
        syncDataIdentity();

        long now = System.currentTimeMillis();
        List<ForgeSlot> ready = new ArrayList<>();
        for (ForgeSlot slot : ForgeStorage.getInstance().slots().values()) {
            if (slot.isReady(now) && wasRunning.remove(slot.slot)) ready.add(slot);
        }
        if (!ready.isEmpty()) fireReady(ready);

        if (dirty && now - lastSaveMs >= SAVE_INTERVAL_MS) {
            ForgeStorage.getInstance().save();
            dirty = false;
            lastSaveMs = now;
        }
    }

    public static void reset() {
        wasRunning.clear();
        ForgeStorage.getInstance().clear();
        ForgeStorage.getInstance().save();
        dirty = false;
    }

    public static List<String> scoreboardLines() {
        List<String> lines = new ArrayList<>();
        ForgeConfig cfg = config();
        if (cfg == null || !cfg.enabled || !SkyblockData.isOnSkyblock()) return lines;
        List<ForgeSlot> slots = sortedSlots(cfg.overlay.sortByTime);
        if (slots.isEmpty()) return lines;

        long now = System.currentTimeMillis();
        int maxUnits = cfg.firstUnitOnly ? 1 : 2;
        lines.add("§9§lForge");
        for (ForgeSlot slot : slots) {
            String value = slot.isReady(now)
                    ? "§aReady!"
                    : "§a" + formatDisplay(slot.endTimeMs - now, maxUnits);
            lines.add(" §7- §fSlot " + slot.slot + "§7: " + value);
        }
        return lines;
    }

    public static List<String> overlayLines(boolean preview) {
        List<String> lines = new ArrayList<>();
        ForgeConfig cfg = config();
        if (cfg == null || !cfg.enabled || !SkyblockData.isOnSkyblock()) return lines;
        if (preview) {
            lines.add("§9§lForge");
            lines.add(" §f1) §6Divan's Drill §7- §a2h 14m 3s");
            lines.add(" §f2) §aReady!");
            return lines;
        }

        List<ForgeSlot> slots = sortedSlots(cfg.overlay.sortByTime);
        if (slots.isEmpty()) return lines;
        int maxUnits = cfg.firstUnitOnly ? 1 : 4;
        lines.add("§9§lForge");
        long now = System.currentTimeMillis();
        for (ForgeSlot slot : slots) {
            String value = slot.isReady(now)
                    ? "§aReady!"
                    : "§a" + formatDisplay(slot.endTimeMs - now, maxUnits);
            lines.add(" §f" + slot.slot + ") " + nameFor(slot) + " §7- " + value);
        }
        return lines;
    }

    private static List<ForgeSlot> sortedSlots(boolean byTime) {
        List<ForgeSlot> slots = new ArrayList<>(ForgeStorage.getInstance().slots().values());
        if (byTime) {
            slots.sort(Comparator.comparingLong((ForgeSlot s) -> s.endTimeMs).thenComparingInt(s -> s.slot));
        } else {
            slots.sort(Comparator.comparingInt((ForgeSlot s) -> s.slot));
        }
        return slots;
    }

    private static void fireReady(List<ForgeSlot> slots) {
        ForgeConfig cfg = config();
        if (cfg == null) return;

        if (cfg.chatMessage) {
            if (slots.size() == 1) {
                ChatUtils.sendMessage(PREFIX + "Forge slot §f" + slots.get(0).slot + "§7 ready: "
                        + nameFor(slots.get(0)) + "§7!");
            } else {
                StringBuilder message = new StringBuilder(PREFIX).append("Forge slots ");
                for (int i = 0; i < slots.size(); i++) {
                    message.append("§f").append(slots.get(i).slot).append("§7");
                    message.append(i + 1 == slots.size() ? " are ready!" : ", ");
                }
                ChatUtils.sendMessage(message.toString());
            }
        }
        if (cfg.playSound) {
            SoundUtils.playSound(SOUND_IDS[Math.max(0, Math.min(SOUND_IDS.length - 1, cfg.alertSound))]);
        }
    }

    private static String nameFor(ForgeSlot slot) {
        return slot.name == null || slot.name.isEmpty() ? "§fitem" : slot.name;
    }

    private static String formatDisplay(long remainingMs, int maxUnits) {
        return TimeFormatter.trimUnits(TimeFormatter.formatCountdown(remainingMs, false), maxUnits);
    }

    private static void syncDataIdentity() {
        Object current = ForgeStorage.getInstance().getData();
        if (current == trackedData) return;
        trackedData = current;
        wasRunning.clear();
    }

    private static final class SlotUpdate {
        final String name;
        final long endTimeMs;

        SlotUpdate(String name, long endTimeMs) {
            this.name = name;
            this.endTimeMs = endTimeMs;
        }
    }
}
