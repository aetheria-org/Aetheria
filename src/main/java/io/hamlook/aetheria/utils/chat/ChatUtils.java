package io.hamlook.aetheria.utils.chat;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.events.ASMChatEvent;
import io.hamlook.aetheria.events.ASMTickEvent;
import io.hamlook.aetheria.events.PacketEvent;
import io.hamlook.aetheria.events.TickPhase;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.ColorUtils;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.PacketCompat;
import io.hamlook.aetheria.utils.compat.TextCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@RegisterEvents
public class ChatUtils {

    public static final String COLOR_CODES = "0123456789abcdef";
    public static final long COMMAND_COOLDOWN_MS = 1500L;

    private static final Queue<String> COMMAND_QUEUE = new ConcurrentLinkedQueue<>();
    private static long lastCommandMs;
    public static final String FORMATTING_CODES = COLOR_CODES + "klmnor";
    public static final Pattern PLAYER_MSG_STRIPPED = Pattern.compile("^(?:\\[\\d+\\]\\s*)?" + "(?:\\S\\s+)?" + "(?:\\[[^\\]]*\\]\\s*)?" + "(\\w{1,16})" + "[^\\w:]*" + ":\\s*" + "(.+)$");
    private static final ScheduledExecutorService PARTY_MSG_EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ATHR-PartyMsg");
        t.setDaemon(true);
        return t;
    });
    private static final Pattern PARTY_MSG = Pattern.compile("^Party > (?:\\[[^]]*]\\s*)*(\\w{1,16})[^\\w:]*:\\s*(.+)$");
    private static final Pattern GUILD_MSG = Pattern.compile("^Guild > (?:\\[[^]]*])?\\s*(\\w{1,16}):\\s*(.+)$");
    private static final Pattern MSG_RECEIVED = Pattern.compile("^§.From (?:§.\\[[^\\]]*\\] )?§.(\\w{1,16}) §.to Me§.: §.(.+)§r$");
    private static final Pattern MSG_SENT = Pattern.compile("^§.From Me §.to (?:§.\\[[^\\]]*\\] )?§.(\\w{1,16})§.: §.(.+)§r$");
    private static final Pattern MSG_RECEIVED_STRIPPED = Pattern.compile("^From (?:\\[[^\\]]*\\] )?(\\w{1,16}) to Me: (.+)$");
    private static final Pattern MSG_SENT_STRIPPED = Pattern.compile("^From Me to (?:\\[[^\\]]*\\] )?(\\w{1,16}): (.+)$");
    private static final Pattern DONATE_MSG = Pattern.compile("^Donate Chat \\(/dc\\) ▶ (?:\\[[^]]*] )?(\\w{1,16}): (.+)$");
    private static final Pattern COOP_MSG = Pattern.compile("^Coop > (?:\\[[^]]*])?\\s*(\\w{1,16}):\\s*(.+)$");

    private static final Pattern RANK_PREFIX = Pattern.compile("^\\[[^]]*]\\s*");

    private static final Pattern PARTY_SELF_INVITED = Pattern.compile("^(.+?) has invited you to join their party!.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_JOINED_OTHER = Pattern.compile("^(.+?) joined the party\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_TRANSFER_LEADERSHIP = Pattern.compile("^(.+?) transferred party leadership to (.+?)\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_KICKED_BY = Pattern.compile("^(.+?) was kicked from the party by (.+?)\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_OFFLINE_KICK_DELAYED = Pattern.compile("^(.+?) was kicked from the party\\. They were offline for more than \\d+ minutes\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_KICKED_SELF = Pattern.compile("^You have been kicked from the party!$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_INVITE_BROADCAST = Pattern.compile("^(.+?) invited (.+?) to the party!.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_DISBANDED = Pattern.compile("^The party (?:has been|was) disbanded.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_LIST_HEADER = Pattern.compile("^Party members \\(\\d+\\)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_LIST_ROW = Pattern.compile("^Party (leader|moderators|members): (.+)$", Pattern.CASE_INSENSITIVE);

    private static final Pattern PARTY_SELF_JOINED = Pattern.compile("^You have joined (.+?)'s? party!$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTYING_WITH = Pattern.compile("^You'll be partying with: (.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_MEMBER_LEFT = Pattern.compile("^(.+?) has left the party\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_REMOVED = Pattern.compile("^(.+?) has been removed from the party\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_OFFLINE_KICK = Pattern.compile("^Kicked (.+?) because they were offline\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_DISCONNECTED = Pattern.compile("^(.+?) was removed from your party because they disconnected\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_TRANSFER_ON_LEAVE = Pattern.compile("^The party was transferred to (.+?) because (.+?) left\\.?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_DISBANDED_HYPIXEL = Pattern.compile("^.+ has disbanded the party!$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_YOU_LEFT = Pattern.compile("^You (?:have )?left the party[.!]$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_NOT_IN = Pattern.compile("^You are not (?:currently )?in a party\\.$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_KICKED_SELF_BY = Pattern.compile("^You have been kicked from the party by .+$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_TRANSFER_BY = Pattern.compile("^The party was transferred to (.+?) by (.+?)\\.?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_PROMOTED = Pattern.compile("^(.+?) has promoted (.+?) to Party Leader\\.?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_DISCONNECT_GRACE = Pattern.compile("^(.+?) has disconnected, they have \\d+ minutes to.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_REJOINED = Pattern.compile("^(.+?) is back in the party\\.?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PARTY_KICK_OFFLINE = Pattern.compile("^(.+?) kicked \\d+ offline players from the party!\\.?$", Pattern.CASE_INSENSITIVE);

    public ChatUtils() {
    }

    public static String clean(ASMChatEvent event) {
        return StringUtils.stripControlCodes(TextCompat.getFormattedTextWithResets(event.message)).trim();
    }

    public static boolean isChatOpen() {
        Minecraft mc = MinecraftCompat.getMinecraft();
        return mc != null && MinecraftCompat.getCurrentScreen() instanceof GuiChat;
    }

    public static boolean isFromServer(ASMChatEvent event) {
        return event.type == ASMChatEvent.Type.CHAT || event.type == ASMChatEvent.Type.SYSTEM;
    }

    public static boolean isPartyMessage(String msg) {
        return PARTY_MSG.matcher(msg).matches();
    }

    public static boolean isPlayerMessage(String msg) {
        if (isNpcDialogue(msg)) return false;
        return PLAYER_MSG_STRIPPED.matcher(msg).matches();
    }

    public static boolean isPlayerChat(String msg) {
        return isPartyMessage(msg) || isPlayerMessage(msg) || isMsgReceived(msg) || isMsgSent(msg) || isDonateMessage(msg) || isCoopMessage(msg);
    }

    public static boolean isMsgReceived(String msg) {
        return MSG_RECEIVED.matcher(msg).matches() || MSG_RECEIVED_STRIPPED.matcher(msg).matches();
    }

    public static boolean isMsgSent(String msg) {
        return MSG_SENT.matcher(msg).matches() || MSG_SENT_STRIPPED.matcher(msg).matches();
    }

    public static String getPartyBody(String msg) {
        Matcher m = PARTY_MSG.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    public static String getPartySender(String msg) {
        Matcher m = PARTY_MSG.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static String getPlayerMessageSender(String msg) {
        if (isNpcDialogue(msg)) return null;
        Matcher m = PLAYER_MSG_STRIPPED.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static String getPlayerMessageBody(String msg) {
        if (isNpcDialogue(msg)) return null;
        Matcher m = PLAYER_MSG_STRIPPED.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    /**
     * SkyBlock NPC dialogue ("[NPC] Trevor: ...") otherwise matches
     * {@link #PLAYER_MSG_STRIPPED}, which made every player-chat filter swallow
     * NPC lines and forced NPC-sensitive features to check above the filters.
     */
    private static boolean isNpcDialogue(String msg) {
        return msg != null && ColorUtils.stripColor(msg).trim().startsWith("[NPC] ");
    }

    public static String getGuildSender(String msg) {
        Matcher m = GUILD_MSG.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static String getGuildBody(String msg) {
        Matcher m = GUILD_MSG.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    public static String getMsgReceivedBody(String msg) {
        Matcher m = MSG_RECEIVED_STRIPPED.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    public static String getMsgSentBody(String msg) {
        Matcher m = MSG_SENT_STRIPPED.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    public static String getMsgReceivedSender(String msg) {
        Matcher m = MSG_RECEIVED_STRIPPED.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static String getMsgSentRecipient(String msg) {
        Matcher m = MSG_SENT_STRIPPED.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static boolean isCoopMessage(String msg) {
        return COOP_MSG.matcher(msg).matches();
    }

    public static String getCoopSender(String msg) {
        Matcher m = COOP_MSG.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static String getCoopBody(String msg) {
        Matcher m = COOP_MSG.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    public static boolean isDonateMessage(String msg) {
        return DONATE_MSG.matcher(msg).matches();
    }

    public static String getDonateSender(String msg) {
        Matcher m = DONATE_MSG.matcher(msg);
        return m.matches() ? m.group(1) : null;
    }

    public static String getDonateBody(String msg) {
        Matcher m = DONATE_MSG.matcher(msg);
        return m.matches() ? m.group(2).trim() : null;
    }

    public enum MessageType {
        PLAYER, PARTY, GUILD, MSG_RECEIVED, MSG_SENT, DONATE, COOP;

        static final MessageType[] VALUES = values();
    }

    public static final class Message {
        public final MessageType type;
        /** author, except MSG_SENT where it is the recipient. */
        public final String sender;
        public final String body;

        private Message(MessageType type, String sender, String body) {
            this.type = type;
            this.sender = sender;
            this.body = body;
        }
    }

    public enum PartyEvent {
        SELF_INVITED, INVITED, JOINED, SELF_JOINED, PARTYING_WITH, TRANSFER, TRANSFER_ON_LEAVE,
        KICKED_BY, REMOVED, KICKED_SELF, DISBANDED, YOU_LEFT,
        LIST_HEADER, LIST_LEADER, LIST_MEMBERS, DISCONNECTED, REJOINED, KICK_OFFLINE
    }

    public static final class PartyMessage {
        public final PartyEvent event;
        public final List<String> names;

        private PartyMessage(PartyEvent event, List<String> names) {
            this.event = event;
            this.names = names;
        }
    }

    // first type that matches, in the order every chat feature used before
    public static Message findMessage(String plain) {
        for (MessageType type : MessageType.VALUES) {
            String sender = senderOf(type, plain);
            if (sender != null) return new Message(type, sender, bodyOf(type, plain));
        }
        return null;
    }

    public static PartyMessage findPartyMessage(String plain) {
        if (plain == null) return null;
        String text = plain.replaceAll("\\s+", " ").trim();
        Matcher m;

        if ((m = PARTY_SELF_INVITED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.SELF_INVITED, partyNames(m.group(1)));
        if ((m = PARTY_JOINED_OTHER.matcher(text)).matches())
            return new PartyMessage(PartyEvent.JOINED, partyNames(m.group(1)));
        if ((m = PARTY_TRANSFER_LEADERSHIP.matcher(text)).matches())
            return new PartyMessage(PartyEvent.TRANSFER, partyNames(m.group(1), m.group(2)));
        if ((m = PARTY_TRANSFER_BY.matcher(text)).matches())
            return new PartyMessage(PartyEvent.TRANSFER, partyNames(m.group(2), m.group(1)));
        if ((m = PARTY_PROMOTED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.TRANSFER, partyNames(m.group(1), m.group(2)));
        if ((m = PARTY_REJOINED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.REJOINED, partyNames(m.group(1)));
        if ((m = PARTY_KICK_OFFLINE.matcher(text)).matches())
            return new PartyMessage(PartyEvent.KICK_OFFLINE, partyNames(m.group(1)));
        if ((m = PARTY_KICKED_BY.matcher(text)).matches())
            return new PartyMessage(PartyEvent.KICKED_BY, partyNames(m.group(1)));
        if ((m = PARTY_OFFLINE_KICK_DELAYED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.REMOVED, partyNames(m.group(1)));
        if (PARTY_KICKED_SELF.matcher(text).matches())
            return new PartyMessage(PartyEvent.KICKED_SELF, Collections.emptyList());
        if ((m = PARTY_INVITE_BROADCAST.matcher(text)).matches())
            return new PartyMessage(PartyEvent.INVITED, partyNames(m.group(1)));
        if (PARTY_DISBANDED.matcher(text).matches())
            return new PartyMessage(PartyEvent.DISBANDED, Collections.emptyList());
        if (PARTY_LIST_HEADER.matcher(text).matches())
            return new PartyMessage(PartyEvent.LIST_HEADER, Collections.emptyList());
        if ((m = PARTY_LIST_ROW.matcher(text)).matches()) {
            PartyEvent kind = "leader".equalsIgnoreCase(m.group(1)) ? PartyEvent.LIST_LEADER : PartyEvent.LIST_MEMBERS;
            return new PartyMessage(kind, partyNames(m.group(2)));
        }

        if ((m = PARTY_SELF_JOINED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.SELF_JOINED, partyNames(m.group(1)));
        if ((m = PARTYING_WITH.matcher(text)).matches())
            return new PartyMessage(PartyEvent.PARTYING_WITH, partyNames(m.group(1)));
        if ((m = PARTY_MEMBER_LEFT.matcher(text)).matches())
            return new PartyMessage(PartyEvent.REMOVED, partyNames(m.group(1)));
        if ((m = PARTY_REMOVED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.REMOVED, partyNames(m.group(1)));
        if ((m = PARTY_OFFLINE_KICK.matcher(text)).matches())
            return new PartyMessage(PartyEvent.REMOVED, partyNames(m.group(1)));
        if ((m = PARTY_DISCONNECTED.matcher(text)).matches())
            return new PartyMessage(PartyEvent.REMOVED, partyNames(m.group(1)));
        if ((m = PARTY_DISCONNECT_GRACE.matcher(text)).matches())
            return new PartyMessage(PartyEvent.DISCONNECTED, partyNames(m.group(1)));
        if ((m = PARTY_TRANSFER_ON_LEAVE.matcher(text)).matches())
            return new PartyMessage(PartyEvent.TRANSFER_ON_LEAVE, partyNames(m.group(1), m.group(2)));
        if (PARTY_DISBANDED_HYPIXEL.matcher(text).matches())
            return new PartyMessage(PartyEvent.DISBANDED, Collections.emptyList());
        if (PARTY_YOU_LEFT.matcher(text).matches() || PARTY_NOT_IN.matcher(text).matches()
                || PARTY_KICKED_SELF_BY.matcher(text).matches())
            return new PartyMessage(PartyEvent.YOU_LEFT, Collections.emptyList());

        return null;
    }

    private static List<String> partyNames(String first) {
        return partyNames(first, null);
    }

    private static List<String> partyNames(String first, String second) {
        List<String> names = new ArrayList<>();
        if (first != null) collectNames(first, names);
        if (second != null) collectNames(second, names);
        return names;
    }

    private static void collectNames(String raw, List<String> out) {
        for (String part : raw.split("[,•●]")) {
            String name = RANK_PREFIX.matcher(part.trim()).replaceFirst("").trim().toLowerCase(Locale.ROOT);
            if (!name.isEmpty()) out.add(name);
        }
    }

    private static String senderOf(MessageType type, String plain) {
        switch (type) {
            case PLAYER: return getPlayerMessageSender(plain);
            case PARTY: return getPartySender(plain);
            case GUILD: return getGuildSender(plain);
            case MSG_RECEIVED: return getMsgReceivedSender(plain);
            case MSG_SENT: return getMsgSentRecipient(plain);
            case DONATE: return getDonateSender(plain);
            case COOP: return getCoopSender(plain);
            default: return null;
        }
    }

    private static String bodyOf(MessageType type, String plain) {
        switch (type) {
            case PLAYER: return getPlayerMessageBody(plain);
            case PARTY: return getPartyBody(plain);
            case GUILD: return getGuildBody(plain);
            case MSG_RECEIVED: return getMsgReceivedBody(plain);
            case MSG_SENT: return getMsgSentBody(plain);
            case DONATE: return getDonateBody(plain);
            case COOP: return getCoopBody(plain);
            default: return null;
        }
    }

    public static boolean isFormattingCode(char c) {
        return FORMATTING_CODES.indexOf(Character.toLowerCase(c)) != -1;
    }

    public static Match findFirst(String text, String needle, boolean ignoreCase, int startIndex) {
        if (text == null || needle == null || needle.isEmpty()) return null;
        String haystack = ignoreCase ? text.toLowerCase(Locale.ROOT) : text;
        String target = ignoreCase ? needle.toLowerCase(Locale.ROOT) : needle;
        int start = Math.max(0, Math.min(startIndex, haystack.length()));
        int index = haystack.indexOf(target, start);
        return index < 0 ? null : split(text, index, index + needle.length());
    }

    public static Match split(String text, int start, int end) {
        String before = text.substring(0, start);
        String match = text.substring(start, end);
        String after = text.substring(end);
        return new Match(before, match, after, formatStateAt(text, start), formatStateAt(text, end));
    }

    public static String formatStateAt(String text, int endExclusive) {
        Character color = null;
        boolean bold = false, italic = false, underline = false, strike = false, obfuscated = false;

        int limit = Math.min(endExclusive, text.length()) - 1;
        for (int i = 0; i < limit; i++) {
            if (text.charAt(i) != '§') continue;
            char code = Character.toLowerCase(text.charAt(i + 1));
            if (code == 'r') {
                color = null;
                bold = italic = underline = strike = obfuscated = false;
            } else if (COLOR_CODES.indexOf(code) != -1) {
                color = code;
                bold = italic = underline = strike = obfuscated = false;
            } else if (code == 'l') bold = true;
            else if (code == 'o') italic = true;
            else if (code == 'n') underline = true;
            else if (code == 'm') strike = true;
            else if (code == 'k') obfuscated = true;
            i++;
        }

        StringBuilder out = new StringBuilder();
        if (color != null) out.append('§').append(color);
        if (bold) out.append("§l");
        if (italic) out.append("§o");
        if (underline) out.append("§n");
        if (obfuscated) out.append("§k");
        if (strike) out.append("§m");
        return out.toString();
    }

    public static boolean replaceFirst(IChatComponent root, String needle, boolean ignoreCase, int minFlatIndex, Function<ChatTextMatch, IChatComponent> replacement) {
        if (root == null || needle == null || needle.isEmpty()) return false;
        return replaceFirstIn(TextCompat.getSiblings(root), needle, ignoreCase, Math.max(0, minFlatIndex), new int[]{0}, replacement);
    }

    private static boolean replaceFirstIn(List<IChatComponent> siblings, String needle, boolean ignoreCase, int minFlatIndex, int[] flatOffset, Function<ChatTextMatch, IChatComponent> replacement) {
        for (int i = 0; i < siblings.size(); i++) {
            IChatComponent sibling = siblings.get(i);
            String own = TextCompat.getUnformattedTextForChat(sibling);
            int localStart = Math.max(0, minFlatIndex - flatOffset[0]);
            Match match = findFirst(own, needle, ignoreCase, localStart);
            if (match != null) {
                splitSibling(siblings, i, sibling, match, replacement);
                return true;
            }
            flatOffset[0] += own.length();
            if (replaceFirstIn(TextCompat.getSiblings(sibling), needle, ignoreCase, minFlatIndex, flatOffset, replacement)) {
                return true;
            }
        }
        return false;
    }

    private static void splitSibling(List<IChatComponent> siblings, int index, IChatComponent original, Match match, Function<ChatTextMatch, IChatComponent> replacement) {
        ChatStyle base = TextCompat.createDeepCopy(TextCompat.getChatStyle(original));

        IChatComponent before = TextCompat.fromFormatted(match.before, base);
        IChatComponent middle = replacement.apply(new ChatTextMatch(match, original));
        IChatComponent after = TextCompat.fromFormatted(match.formatAtEnd + match.after, base);

        for (IChatComponent child : TextCompat.getSiblings(original)) {
            TextCompat.appendSibling(after, child);
        }

        siblings.set(index, before);
        siblings.add(index + 1, middle);
        siblings.add(index + 2, after);
    }

    public static String flattenText(IChatComponent root) {
        StringBuilder out = new StringBuilder();
        out.append(TextCompat.getUnformattedTextForChat(root));
        for (IChatComponent child : TextCompat.getSiblings(root)) {
            appendFlat(child, out);
        }
        return out.toString();
    }

    private static void appendFlat(IChatComponent component, StringBuilder out) {
        out.append(TextCompat.getUnformattedTextForChat(component));
        for (IChatComponent child : TextCompat.getSiblings(component)) {
            appendFlat(child, out);
        }
    }

    public static IChatComponent ensureSiblings(IChatComponent component) {
        List<IChatComponent> siblings = TextCompat.getSiblings(component);
        String own = TextCompat.getUnformattedTextForChat(component);
        if (siblings.isEmpty()) {
            IChatComponent root = TextCompat.createText("");
            IChatComponent child = TextCompat.createText(own);
            TextCompat.setChatStyle(child, TextCompat.createDeepCopy(TextCompat.getChatStyle(component)));
            TextCompat.appendSibling(root, child);
            return root;
        }
        if (!own.isEmpty()) {
            IChatComponent root = TextCompat.createText("");
            IChatComponent child = TextCompat.createText(own);
            TextCompat.setChatStyle(child, TextCompat.createDeepCopy(TextCompat.getChatStyle(component)));
            TextCompat.appendSibling(root, child);
            for (IChatComponent sibling : siblings) {
                TextCompat.appendSibling(root, sibling);
            }
            return root;
        }
        //#if MC < 1.21
        return component;
        //#else
        //$$ return TextCompat.deepMutableCopy(component);
        //#endif
    }

    public static void sendMessage(String message) {
        TextCompat.addChatMessage(TextCompat.fromFormatted(message));
    }

    public static void sendMessage(IChatComponent component) {
        TextCompat.addChatMessage(component);
    }

    public static void simulateIncomingChat(IChatComponent message) {
        ASMChatEvent event = new ASMChatEvent(message, ASMChatEvent.Type.CHAT);
        event.post();
        if (!event.isCancelled()) sendMessage(event.message);
    }

    public static void sendMultilineMessage(String message) {
        for (String line : message.split("\n")) {
            TextCompat.addChatMessage(TextCompat.fromFormatted(line));
        }
    }

    public static void sendChatCommand(String message) {
        TextCompat.sendChatMessage(message);
    }

    public static void noteCommandSent() {
        lastCommandMs = System.currentTimeMillis();
    }

    public static boolean canSendCommand() {
        return System.currentTimeMillis() - lastCommandMs >= COMMAND_COOLDOWN_MS;
    }

    public static long commandCooldownRemainingMs() {
        return Math.max(0L, COMMAND_COOLDOWN_MS - (System.currentTimeMillis() - lastCommandMs));
    }

    public static void queueCommand(String command) {
        COMMAND_QUEUE.add(command);
    }

    @HandleEvent
    public void onPacketSend(PacketEvent.Send event) {
        String message = PacketCompat.commandOf(event.packet);
        if (message != null && message.startsWith("/")) noteCommandSent();
    }

    @HandleEvent
    public void onTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END || !canSendCommand()) return;
        String command = COMMAND_QUEUE.poll();
        if (command == null) return;
        sendChatCommand(command);
        noteCommandSent();
    }

    public static void sendPartyMessage(String message, long delayMs) {
        PARTY_MSG_EXECUTOR.schedule(() -> TextCompat.sendChatMessage("/pc " + message), delayMs, TimeUnit.MILLISECONDS);
    }

    public static void sendPartyMessage(String message) {
        sendPartyMessage(message, 1500);
    }

    public static void sendDonateMessage(String message) {
        sendChatCommand("/dc " + message);
    }

    public static final class Match {
        public final String before;
        public final String match;
        public final String after;
        public final String formatAtStart;
        public final String formatAtEnd;

        private Match(String before, String match, String after, String formatAtStart, String formatAtEnd) {
            this.before = before;
            this.match = match;
            this.after = after;
            this.formatAtStart = formatAtStart;
            this.formatAtEnd = formatAtEnd;
        }
    }

    public static final class ChatTextMatch {
        private final Match split;
        private final IChatComponent source;

        ChatTextMatch(Match split, IChatComponent source) {
            this.split = split;
            this.source = source;
        }

        public String matchText() {
            return split.match;
        }

        public String formatAtStart() {
            return split.formatAtStart;
        }

        public ChatStyle baseStyle() {
            return TextCompat.createDeepCopy(TextCompat.getChatStyle(source));
        }
    }
}
