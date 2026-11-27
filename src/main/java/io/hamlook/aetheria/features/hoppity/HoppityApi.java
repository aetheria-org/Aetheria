package io.hamlook.aetheria.features.hoppity;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.events.*;
import io.hamlook.aetheria.features.hoppity.data.ActiveEgg;
import io.hamlook.aetheria.features.hoppity.data.HoppityChat;
import io.hamlook.aetheria.features.hoppity.data.HoppityData;
import io.hamlook.aetheria.features.hoppity.data.HoppityEggType;
import io.hamlook.aetheria.features.hoppity.util.HoppityEggScanner;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.chat.ChatUtils;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.data.SkyblockCalendar;
import io.hamlook.aetheria.utils.data.SkyblockData;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RegisterEvents
public class HoppityApi {

    private static final Map<HoppityEggType, ActiveEgg> ACTIVE_EGGS = new ConcurrentHashMap<>();
    private static final Map<HoppityEggType, Integer> COLLECTED_EGGS = new ConcurrentHashMap<>();
    private static final Set<Long> FIRED_SPAWNS = ConcurrentHashMap.newKeySet();

    public static boolean isEventActive() {
        return isEventActive(SkyblockCalendar.now());
    }

    public static NextEgg nextEgg() {
        SkyblockCalendar.Snapshot snapshot = SkyblockCalendar.now();
        HoppityEggType best = null;
        long remaining = Long.MAX_VALUE;

        for (HoppityEggType type : HoppityEggType.values()) {
            long ms = snapshot.millisUntilHour(type.hour());
            if (ms < remaining) {
                remaining = ms;
                best = type;
            }
        }
        return new NextEgg(best, remaining);
    }

    public static Map<HoppityEggType, ActiveEgg> activeEggs() {
        return Collections.unmodifiableMap(new HashMap<>(ACTIVE_EGGS));
    }

    public static List<Alert> drainAlerts(long leadMs) {
        List<Alert> drained = new ArrayList<>();
        if (!isEventActive()) return drained;
        if (leadMs <= 0) return drained;

        SkyblockCalendar.Snapshot snapshot = SkyblockCalendar.now();
        long now = System.currentTimeMillis();

        for (HoppityEggType type : HoppityEggType.values()) {
            long spawnMs = SkyblockCalendar.nextHourMs(snapshot, type.hour());
            long remaining = spawnMs - now;
            if (remaining > 0 && remaining <= leadMs && FIRED_SPAWNS.add(spawnMs)) {
                drained.add(new Alert(type, spawnMs));
            }
        }

        FIRED_SPAWNS.removeIf(spawn -> spawn < now - 60_000L);
        return drained;
    }

    public static void scanNow() {
        if (!isEventActive()) return;
        SkyblockData.Location island = SkyblockData.getCurrentLocation();
        if (HoppityData.forIsland(island).isEmpty()) return;

        for (ActiveEgg egg : HoppityEggScanner.scan(island, null)) {
            if (isCollected(egg.type)) continue;
            ACTIVE_EGGS.put(egg.type, egg);
        }
    }

    private static boolean isCollected(HoppityEggType type) {
        Integer claimed = COLLECTED_EGGS.get(type);
        return claimed != null && claimed == eggNumber(type);
    }

    private static int eggNumber(HoppityEggType type) {
        return (int) ((SkyblockCalendar.sbHours() - type.hour()) / 24L);
    }

    private static boolean isEventActive(SkyblockCalendar.Snapshot snapshot) {
        long startMs = SkyblockCalendar.realMs(snapshot.year, HoppityData.eventStartMonth(), HoppityData.eventStartDay());
        long now = System.currentTimeMillis();
        return now >= startMs && now < startMs + HoppityData.eventDurationMs();
    }

    private static void clearState() {
        ACTIVE_EGGS.clear();
        COLLECTED_EGGS.clear();
        FIRED_SPAWNS.clear();
    }

    private static void clearActiveEggs() {
        ACTIVE_EGGS.clear();
    }

    @HandleEvent
    public void onTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END) return;
        if (MinecraftCompat.getLocalPlayer() == null) return;
        if (!isEventActive()) clearState();
    }

    @HandleEvent(priority = HandleEvent.HIGHEST)
    public void onRenderWorld(ASMRenderWorldEvent event) {
        scanNow();
    }

    @HandleEvent
    public void onChat(ASMChatEvent event) {
        if (!ChatUtils.isFromServer(event)) return;
        String cleaned = ChatUtils.clean(event);
        if (ChatUtils.isPlayerChat(cleaned)) return;

        HoppityEggType spawned = HoppityChat.parseSpawn(cleaned);
        if (spawned != null) {
            COLLECTED_EGGS.remove(spawned);
            ACTIVE_EGGS.remove(spawned);
            if (SkyblockData.getCurrentLocation() != SkyblockData.Location.HUB) ACTIVE_EGGS.clear();
            return;
        }

        HoppityChat.Found found = HoppityChat.parseFound(cleaned);
        if (found != null) {
            COLLECTED_EGGS.put(found.type, eggNumber(found.type));
            ACTIVE_EGGS.remove(found.type);
            return;
        }

        HoppityEggType collected = HoppityChat.parseAlreadyCollected(cleaned);
        if (collected != null) {
            COLLECTED_EGGS.put(collected, eggNumber(collected));
            ACTIVE_EGGS.remove(collected);
        }
    }

    @HandleEvent
    public void onWorldUnload(ASMWorldUnloadEvent event) {
        clearActiveEggs();
    }

    public static final class Alert {
        public final HoppityEggType meal;
        public final long spawnMs;

        Alert(HoppityEggType meal, long spawnMs) {
            this.meal = meal;
            this.spawnMs = spawnMs;
        }
    }

    public static final class NextEgg {
        public final HoppityEggType meal;
        public final long millis;

        NextEgg(HoppityEggType meal, long millis) {
            this.meal = meal;
            this.millis = millis;
        }
    }
}