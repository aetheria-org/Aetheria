package io.hamlook.aetheria.features.party;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.command.brigadier.CommandCategory;
import io.hamlook.aetheria.command.brigadier.CommandRegistrationEvent;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.party.PartyConfig;
import io.hamlook.aetheria.events.ASMChatEvent;
import io.hamlook.aetheria.events.ASMTickEvent;
import io.hamlook.aetheria.events.TickPhase;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.chat.ChatUtils;
import io.hamlook.aetheria.utils.compat.TextCompat;
import io.hamlook.aetheria.utils.party.PartyLists;
import io.hamlook.aetheria.utils.party.PartyUtils;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RegisterEvents
public class PartyActionCommands {

    private static final String PREFIX = "§b[ASM]§7 ";
    private static final int FEEDBACK_DELAY_TICKS = 5;
    private static final Pattern FLOOR = Pattern.compile("^([fm])([1-7])$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z0-9_]{1,16}$");
    private static final Map<String, Pending> PENDING = new ConcurrentHashMap<>();
    private static final Queue<DelayedChat> FEEDBACK = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger NEXT_TOKEN = new AtomicInteger(1);
    private static int tick;

    private enum Type { WARP, TRANSFER, KICK, JOIN, INVITE }

    @HandleEvent
    public void onChat(ASMChatEvent event) {
        PartyConfig cfg = config();
        if (cfg == null || !cfg.enabled) return;

        ChatUtils.Message message = event.parsed();
        if (message == null || message.type != ChatUtils.MessageType.PARTY) return;
        if (message.body == null || !message.body.startsWith("!")) return;

        prune(cfg);
        boolean fromSelf = PartyUtils.isSelf(message.sender);
        Request request = parse(message.body.substring(1), message.sender);

        if (request == null) return;
        if (request.problem != null) {
            if (fromSelf) queue(PREFIX + request.problem);
            return;
        }
        if (!PartyUtils.isLeader()) return;
        if (!enabled(cfg, request.type)) return;

        handle(cfg, request, message.sender, fromSelf);
    }

    @HandleEvent
    public void onTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END) return;
        tick++;
        DelayedChat item;
        while ((item = FEEDBACK.peek()) != null && item.dueTick <= tick) {
            FEEDBACK.poll();
            ChatUtils.sendMessage(item.message);
        }
    }

    @HandleEvent
    public void onCommandRegistration(CommandRegistrationEvent event) {
        event.registerBrigadier("asmparty", builder -> {
            builder.description = "Party command access control";
            builder.setCategory(CommandCategory.USERS_ACTIVE);
            builder.legacyCallbackArgs(PartyActionCommands::dispatch);
        });
    }

    private static PartyConfig config() {
        return ATHRConfig.feature == null ? null : ATHRConfig.feature.party;
    }

    private static Request parse(String text, String sender) {
        String[] parts = text.trim().split("\\s+");
        String label = parts[0].toLowerCase(Locale.ROOT);
        switch (label) {
            case "w":
            case "warp":
                return new Request(Type.WARP, "warp", "Warping all party members.", "/p warp");
            case "ptme":
                return new Request(Type.TRANSFER, "ptme", "Transferring party to " + sender + ".",
                        "/p transfer " + sender.toLowerCase(Locale.ROOT));
            case "pt":
            case "transfer":
            case "invite": {
                String raw = parts.length > 1 ? parts[1] : null;
                if (raw == null || !NAME.matcher(raw).matches()) {
                    return Request.problem(label, "!invite needs a player name.");
                }
                String target = raw.toLowerCase(Locale.ROOT);
                return new Request(Type.INVITE, "invite", "Inviting " + target + " to the party.",
                        "/party invite " + target);
            }
            case "k":
            case "kick": {
                boolean kick = label.equals("k") || label.equals("kick");
                String raw = parts.length > 1 ? parts[1] : (kick ? null : sender);
                if (raw == null || !NAME.matcher(raw).matches()) {
                    return Request.problem(label, "!" + label + " needs a player name.");
                }
                String target = matchMember(raw);
                if (target == null) {
                    return Request.problem(label, "Couldn't find " + raw + " in the party list.");
                }
                return kick
                        ? new Request(Type.KICK, label, "Kicking " + target + " from the party.", "/p kick " + target)
                        : new Request(Type.TRANSFER, label, "Transferring party to " + target + ".", "/p transfer " + target);
            }
        }

        Matcher floor = FLOOR.matcher(label);
        if (floor.matches()) {
            String name = label.toUpperCase(Locale.ROOT);
            String command = "/joindungeon " + floor.group(2) + (floor.group(1).equals("m") ? " MASTER" : "");
            return new Request(Type.JOIN, name, "Joining " + name + ".", command);
        }
        return null;
    }

    private static String matchMember(String raw) {
        String lower = raw.toLowerCase(Locale.ROOT);
        List<String> members = PartyUtils.getPartyMembers();
        for (String member : members) {
            if (member.equals(lower)) return member;
        }
        for (String member : members) {
            if (member.startsWith(lower)) return member;
        }
        String best = null;
        for (String member : members) {
            if (member.contains(lower) && (best == null || member.length() < best.length())) best = member;
        }
        return best;
    }

    private static boolean enabled(PartyConfig cfg, Type type) {
        if (type == null) return false;
        switch (type) {
            case WARP: return cfg.warpCommand;
            case TRANSFER: return cfg.transferCommand;
            case KICK: return cfg.kickCommand;
            case JOIN: return cfg.joinDungeonCommand;
            case INVITE: return cfg.inviteCommand;
            default: return false;
        }
    }

    private void handle(PartyConfig cfg, Request request, String sender, boolean fromSelf) {
        if (fromSelf) {
            execute(cfg, request);
            return;
        }
        if (PartyLists.isBlacklisted(sender)) {
            queue(PREFIX + "Ignored command from §f" + sender + "§7 (blacklisted).");
            return;
        }
        if (PartyLists.isWhitelisted(sender) || !cfg.requireConfirmation) {
            execute(cfg, request);
            return;
        }
        askConfirmation(request, sender);
    }

    private static void execute(PartyConfig cfg, Request request) {
        if (cfg.announceActions) queue(PREFIX + request.announcement);
        ChatUtils.queueCommand(request.command);
    }

    private static void askConfirmation(Request request, String sender) {
        String token = Integer.toString(NEXT_TOKEN.getAndIncrement());
        PENDING.put(token, new Pending(sender, request, System.currentTimeMillis()));

        IChatComponent root = TextCompat.createText("");
        TextCompat.appendSibling(root, TextCompat.fromFormatted(PREFIX + "§e" + sender
                + " §7requested §f!" + request.label + "§7. "));
        IChatComponent confirm = TextCompat.fromFormatted("§a[Confirm]");
        ChatStyle style = TextCompat.setClickRunCommand(TextCompat.getChatStyle(confirm), "/asmparty confirm " + token);
        style = TextCompat.setHoverShowText(style, "§eClick to " + request.announcement.toLowerCase(Locale.ROOT));
        TextCompat.setChatStyle(confirm, style);
        TextCompat.appendSibling(root, confirm);
        queue(root);
    }

    private static void queue(String text) {
        queue(TextCompat.fromFormatted(text));
    }

    private static void queue(IChatComponent message) {
        FEEDBACK.add(new DelayedChat(message, tick + FEEDBACK_DELAY_TICKS));
    }

    private static void prune(PartyConfig cfg) {
        long timeout = cfg.confirmTimeoutSec * 1000L;
        long now = System.currentTimeMillis();
        PENDING.entrySet().removeIf(entry -> now - entry.getValue().atMs > timeout);
    }

    private static void dispatch(String[] args) {
        if (args.length == 0) {
            usage();
            return;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "confirm":
                if (args.length == 2) confirm(args[1]);
                else usage();
                break;
            case "whitelist":
                lists(args, true);
                break;
            case "blacklist":
                lists(args, false);
                break;
            default:
                usage();
        }
    }

    private static void lists(String[] args, boolean whitelist) {
        if (args.length < 2) {
            usage();
            return;
        }
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "add":
                if (args.length == 3) {
                    if (whitelist) PartyLists.addWhitelist(args[2]);
                    else PartyLists.addBlacklist(args[2]);
                } else usage();
                break;
            case "remove":
                if (args.length == 3) {
                    if (whitelist) PartyLists.removeWhitelist(args[2]);
                    else PartyLists.removeBlacklist(args[2]);
                } else usage();
                break;
            case "list":
                if (whitelist) PartyLists.listWhitelist();
                else PartyLists.listBlacklist();
                break;
            case "clear":
                if (whitelist) PartyLists.clearWhitelist();
                else PartyLists.clearBlacklist();
                break;
            default:
                usage();
        }
    }

    private static void confirm(String token) {
        PartyConfig cfg = config();
        if (cfg == null) return;
        Pending pending = PENDING.remove(token);
        if (pending == null || System.currentTimeMillis() - pending.atMs > cfg.confirmTimeoutSec * 1000L) {
            queue(PREFIX + "Confirmation expired or already used.");
            return;
        }
        if (PartyLists.isBlacklisted(pending.sender)) {
            queue(PREFIX + "Ignored command from §f" + pending.sender + "§7 (blacklisted).");
            return;
        }
        if (!PartyUtils.isLeader() || !enabled(cfg, pending.request.type)) {
            queue(PREFIX + "Command is no longer available.");
            return;
        }
        execute(cfg, pending.request);
    }

    private static void usage() {
        queue(PREFIX + "Usage: /asmparty confirm <token> | whitelist|blacklist add|remove|list|clear <player>");
    }

    private static final class Request {
        final Type type;
        final String label;
        final String announcement;
        final String command;
        final String problem;

        Request(Type type, String label, String announcement, String command) {
            this(type, label, announcement, command, null);
        }

        private Request(Type type, String label, String announcement, String command, String problem) {
            this.type = type;
            this.label = label;
            this.announcement = announcement;
            this.command = command;
            this.problem = problem;
        }

        static Request problem(String label, String text) {
            return new Request(null, label, "", "", text);
        }
    }

    private static final class Pending {
        final String sender;
        final Request request;
        final long atMs;

        Pending(String sender, Request request, long atMs) {
            this.sender = sender;
            this.request = request;
            this.atMs = atMs;
        }
    }

    private static final class DelayedChat {
        final IChatComponent message;
        final int dueTick;

        DelayedChat(IChatComponent message, int dueTick) {
            this.message = message;
            this.dueTick = dueTick;
        }
    }
}
