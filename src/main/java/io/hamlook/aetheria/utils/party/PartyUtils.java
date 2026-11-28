package io.hamlook.aetheria.utils.party;

import io.hamlook.aetheria.utils.chat.ChatUtils;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.TextCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class PartyUtils {

    private static final Set<String> MEMBERS = new LinkedHashSet<>();
    private static final Set<String> DISCONNECTED = new HashSet<>();
    private static String leader;

    private PartyUtils() {
    }

    public static void apply(ChatUtils.PartyMessage message) {
        if (message == null) return;
        switch (message.event) {
            case SELF_INVITED:
                if (!message.names.isEmpty()) {
                    add(message.names.get(0));
                    if (leader == null) leader = message.names.get(0);
                }
                break;
            case INVITED:
                if (!message.names.isEmpty() && isSelf(message.names.get(0))) leader = message.names.get(0);
                for (String name : message.names) add(name);
                break;
            case JOINED:
            case PARTYING_WITH:
            case LIST_MEMBERS:
                for (String name : message.names) add(name);
                break;
            case SELF_JOINED:
                for (String name : message.names) add(name);
                if (!message.names.isEmpty()) leader = message.names.get(0);
                break;
            case TRANSFER:
                for (String name : message.names) add(name);
                if (message.names.size() >= 2) leader = message.names.get(1);
                break;
            case TRANSFER_ON_LEAVE:
                if (!message.names.isEmpty()) {
                    add(message.names.get(0));
                    leader = message.names.get(0);
                }
                if (message.names.size() >= 2) remove(message.names.get(1));
                break;
            case DISCONNECTED:
                for (String name : message.names) markDisconnected(name);
                break;
            case REJOINED:
                for (String name : message.names) {
                    DISCONNECTED.remove(name);
                    add(name);
                }
                break;
            case KICK_OFFLINE:
                MEMBERS.removeAll(DISCONNECTED);
                DISCONNECTED.clear();
                break;
            case KICKED_BY:
            case REMOVED:
                for (String name : message.names) remove(name);
                break;
            case LIST_LEADER:
                if (!message.names.isEmpty()) leader = message.names.get(0);
                for (String name : message.names) add(name);
                break;
            case LIST_HEADER:
                MEMBERS.clear();
                DISCONNECTED.clear();
                leader = null;
                break;
            case KICKED_SELF:
            case DISBANDED:
            case YOU_LEFT:
                clear();
                break;
        }
    }

    public static void clear() {
        MEMBERS.clear();
        DISCONNECTED.clear();
        leader = null;
    }

    public static boolean isPartyMember(String name) {
        return name != null && MEMBERS.contains(name.toLowerCase(Locale.ROOT));
    }

    public static boolean isSelf(String name) {
        return name != null && name.equalsIgnoreCase(ownName());
    }

    public static boolean isLeader() {
        return leader != null && leader.equals(ownName());
    }

    public static List<String> getPartyMembers() {
        return Collections.unmodifiableList(new ArrayList<>(MEMBERS));
    }

    private static void add(String name) {
        if (name == null || name.isEmpty() || name.equals(ownName())) return;
        MEMBERS.add(name);
    }

    private static void markDisconnected(String name) {
        if (name == null || name.isEmpty()) return;
        DISCONNECTED.add(name);
        add(name);
    }

    private static void remove(String name) {
        if (name == null) return;
        MEMBERS.remove(name);
        DISCONNECTED.remove(name);
    }

    private static String ownName() {
        if (MinecraftCompat.getLocalPlayer() == null) return "";
        return TextCompat.getUnformattedText(MinecraftCompat.getLocalPlayer().getName()).toLowerCase(Locale.ROOT);
    }
}
