package io.hamlook.aetheria.utils.party;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.party.PartyConfig;
import io.hamlook.aetheria.utils.chat.ChatUtils;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class PartyLists {

    private PartyLists() {
    }

    public static boolean isWhitelisted(String name) {
        PartyConfig cfg = cfg();
        return read(cfg.whitelistText, cfg.whitelist).contains(normalize(name));
    }

    public static boolean isBlacklisted(String name) {
        PartyConfig cfg = cfg();
        return read(cfg.blacklistText, cfg.blacklist).contains(normalize(name));
    }

    public static String toggleWhitelist(String name) {
        PartyConfig cfg = cfg();
        return toggle(cfg, read(cfg.whitelistText, cfg.whitelist), name, true);
    }

    public static String toggleBlacklist(String name) {
        PartyConfig cfg = cfg();
        return toggle(cfg, read(cfg.blacklistText, cfg.blacklist), name, false);
    }

    public static void addWhitelist(String name) {
        add(cfg(), true, name);
    }

    public static void removeWhitelist(String name) {
        remove(cfg(), true, name);
    }

    public static void addBlacklist(String name) {
        add(cfg(), false, name);
    }

    public static void removeBlacklist(String name) {
        remove(cfg(), false, name);
    }

    public static void clearWhitelist() {
        write(cfg(), new LinkedHashSet<>(), true);
        ChatUtils.sendMessage("§b[ASM]§7 Cleared the party command whitelist.");
    }

    public static void clearBlacklist() {
        write(cfg(), new LinkedHashSet<>(), false);
        ChatUtils.sendMessage("§b[ASM]§7 Cleared the party command blacklist.");
    }

    public static void listWhitelist() {
        list(cfg(), true);
    }

    public static void listBlacklist() {
        list(cfg(), false);
    }

    private static PartyConfig cfg() {
        return ATHRConfig.feature.party;
    }

    private static Set<String> read(String text, Set<String> saved) {
        Set<String> names = new LinkedHashSet<>();
        if (text != null && !text.trim().isEmpty()) {
            for (String part : text.split("[,;\\s]+")) {
                String name = normalize(part);
                if (!name.isEmpty()) names.add(name);
            }
        } else if (saved != null) {
            for (String name : saved) names.add(normalize(name));
        }
        return names;
    }

    private static String toggle(PartyConfig cfg, Set<String> names, String name, boolean whitelist) {
        String key = normalize(name);
        boolean added = names.add(key);
        if (!added) names.remove(key);
        write(cfg, names, whitelist);
        String label = whitelist ? "whitelist" : "blacklist";
        return "§b[ASM]§7 " + (added ? "Added " : "Removed ") + name + (added ? " to " : " from ") + "the party command " + label + ".";
    }

    private static void add(PartyConfig cfg, boolean whitelist, String name) {
        Set<String> names = read(whitelist ? cfg.whitelistText : cfg.blacklistText,
                whitelist ? cfg.whitelist : cfg.blacklist);
        if (names.add(normalize(name))) write(cfg, names, whitelist);
        ChatUtils.sendMessage("§b[ASM]§7 Added " + name + " to the party command "
                + (whitelist ? "whitelist" : "blacklist") + ".");
    }

    private static void remove(PartyConfig cfg, boolean whitelist, String name) {
        Set<String> names = read(whitelist ? cfg.whitelistText : cfg.blacklistText,
                whitelist ? cfg.whitelist : cfg.blacklist);
        if (names.remove(normalize(name))) write(cfg, names, whitelist);
        ChatUtils.sendMessage("§b[ASM]§7 Removed " + name + " from the party command "
                + (whitelist ? "whitelist" : "blacklist") + ".");
    }

    private static void write(PartyConfig cfg, Set<String> names, boolean whitelist) {
        String text = String.join(", ", names);
        if (whitelist) {
            cfg.whitelistText = text;
            cfg.whitelist.clear();
            cfg.whitelist.addAll(names);
        } else {
            cfg.blacklistText = text;
            cfg.blacklist.clear();
            cfg.blacklist.addAll(names);
        }
        ATHRConfig.saveConfig();
    }

    private static void list(PartyConfig cfg, boolean whitelist) {
        String label = whitelist ? "whitelist" : "blacklist";
        Set<String> names = read(whitelist ? cfg.whitelistText : cfg.blacklistText,
                whitelist ? cfg.whitelist : cfg.blacklist);
        if (names.isEmpty()) {
            ChatUtils.sendMessage("§b[ASM]§7 The party command " + label + " is empty.");
            return;
        }
        ChatUtils.sendMessage("§b[ASM]§7 Party command " + label + ": §f" + String.join(", ", names));
    }

    private static String normalize(String name) {
        return name == null ? "" : name.toLowerCase(Locale.ROOT);
    }
}
