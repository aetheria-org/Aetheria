package io.hamlook.aetheria.features.hoppity.data;

public final class HoppityChat {

    private static final String SPAWN_PREFIX = "HOPPITY'S HUNT A ";
    private static final String SPAWN_SUFFIX = " has appeared!";
    private static final String FOUND_PREFIX = "HOPPITY'S HUNT You found a ";
    private static final String COLLECTED_PREFIX = "You have already collected this ";

    private HoppityChat() {
    }

    public static HoppityEggType parseSpawn(String cleaned) {
        if (cleaned == null || !cleaned.startsWith(SPAWN_PREFIX) || !cleaned.endsWith(SPAWN_SUFFIX)) {
            return null;
        }
        String name = cleaned.substring(SPAWN_PREFIX.length(), cleaned.length() - SPAWN_SUFFIX.length());
        return HoppityEggType.fromChatName(name);
    }

    public static Found parseFound(String cleaned) {
        if (cleaned == null || !cleaned.startsWith(FOUND_PREFIX)) return null;

        for (HoppityEggType type : HoppityEggType.values()) {
            String prefix = FOUND_PREFIX + type.displayName() + " ";
            if (!cleaned.startsWith(prefix)) continue;

            String label = cleaned.substring(prefix.length()).trim();
            if (label.endsWith("!")) label = label.substring(0, label.length() - 1);
            return label.isEmpty() ? null : new Found(type, label);
        }
        return null;
    }

    public static HoppityEggType parseAlreadyCollected(String cleaned) {
        if (cleaned == null || !cleaned.startsWith(COLLECTED_PREFIX)) return null;

        String rest = cleaned.substring(COLLECTED_PREFIX.length());
        int end = rest.indexOf('!');
        if (end > 0) rest = rest.substring(0, end);
        return HoppityEggType.fromChatName(rest.trim());
    }

    public static final class Found {
        public final HoppityEggType type;
        public final String label;

        Found(HoppityEggType type, String label) {
            this.type = type;
            this.label = label;
        }
    }
}
