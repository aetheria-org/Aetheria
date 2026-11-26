package io.hamlook.aetheria.features.hoppity;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.features.hoppity.HoppityConfig;
import io.hamlook.aetheria.events.ASMTickEvent;
import io.hamlook.aetheria.events.TickPhase;
import io.hamlook.aetheria.features.hoppity.data.HoppityEggType;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.SoundUtils;
import io.hamlook.aetheria.utils.Utils;
import io.hamlook.aetheria.utils.chat.ChatUtils;

import java.util.List;

@RegisterEvents
public class HoppityAlerts {

    private static final long FLASH_MS = 3000L;
    private static final String[] SOUND_IDS = {"note.pling", "mob.enderdragon.growl", "mob.cat.meow", "random.orb", "random.levelup"};

    private static volatile long flashUntilMs;
    private static volatile String flashText;

    public static String flashText() {
        if (flashText == null || System.currentTimeMillis() >= flashUntilMs) return null;

        HoppityConfig config = HoppityConfig.get();
        if (config == null || !config.enabled || !config.alert.enabled || !config.alert.scoreboardLine) {
            return null;
        }
        return flashText;
    }

    @HandleEvent
    public void onTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END) return;

        HoppityConfig config = HoppityConfig.get();
        if (config == null || !config.enabled || !config.alert.enabled) return;
        if (!HoppityApi.isEventActive()) return;

        List<HoppityApi.Alert> alerts = HoppityApi.drainAlerts(config.alert.secondsBefore * 1000L);
        for (HoppityApi.Alert alert : alerts) {
            if (config.alert.chatMessage) {
                ChatUtils.sendMessage("§b[ASM] " + alert.meal.color() + alert.meal.shortName() + " §7egg spawns in " + config.alert.secondsBefore + "s");
            }
            if (config.alert.playSound) {
                SoundUtils.playSound(SOUND_IDS[Math.max(0, Math.min(SOUND_IDS.length - 1, config.alert.alertSound))]);
            }
            if (config.alert.scoreboardLine) {
                long remainingMs = Math.max(0, alert.spawnMs - System.currentTimeMillis());
                flashText = config.alert.flashText.replace("{meal}", alert.meal.color() + alert.meal.shortName()).replace("{time}", Utils.formatClock(remainingMs));
                flashUntilMs = System.currentTimeMillis() + FLASH_MS;
            }
        }
    }
}
