package io.hamlook.aetheria.features.party;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.events.ASMServerDisconnectEvent;
import io.hamlook.aetheria.events.ASMServerJoinEvent;
import io.hamlook.aetheria.events.ASMTickEvent;
import io.hamlook.aetheria.events.TickPhase;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.chat.ChatUtils;

import java.util.Locale;

@RegisterEvents
public class PartyBootstrap {

    private static final long CHECK_DELAY_MS = 2000L;
    private static final long HIDE_WINDOW_MS = 5000L;

    private static boolean joinedOnce;
    private static long checkAtMs;
    private static long hideUntilMs;

    @HandleEvent
    public void onServerJoin(ASMServerJoinEvent event) {
        if (joinedOnce || !partyEnabled()) return;
        String address = event.manager == null ? "" : String.valueOf(event.manager.getRemoteAddress());
        if (!address.toLowerCase(Locale.ROOT).contains("fakepixel")) return;
        joinedOnce = true;
        checkAtMs = System.currentTimeMillis() + CHECK_DELAY_MS;
    }

    @HandleEvent
    public void onDisconnect(ASMServerDisconnectEvent event) {
        checkAtMs = 0;
        hideUntilMs = 0;
    }

    @HandleEvent
    public void onTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END) return;
        long now = System.currentTimeMillis();
        if (checkAtMs > 0 && now >= checkAtMs) {
            checkAtMs = 0;
            hideUntilMs = now + HIDE_WINDOW_MS;
            ChatUtils.queueCommand("/party list");
        }
        if (hideUntilMs > 0 && now >= hideUntilMs) hideUntilMs = 0;
    }

    public static boolean shouldHide(String plain) {
        if (hideUntilMs == 0 || !partyEnabled() || plain == null) return false;
        String text = plain.trim();
        if (text.isEmpty()) return true;
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.startsWith("party members (") || lower.startsWith("party leader:")
                || lower.startsWith("party moderators:") || lower.startsWith("party members:")) return true;
        if (lower.contains("you are not currently in a party") || lower.contains("you are not in a party")) return true;
        return text.matches("^-{5,}$");
    }

    private static boolean partyEnabled() {
        return ATHRConfig.feature != null && ATHRConfig.feature.party.enabled;
    }
}
