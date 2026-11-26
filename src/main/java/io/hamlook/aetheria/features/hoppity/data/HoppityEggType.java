package io.hamlook.aetheria.features.hoppity.data;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

public enum HoppityEggType {
    BREAKFAST, LUNCH, DINNER;

    public static HoppityEggType fromChatName(String name) {
        if (name == null) return null;
        for (HoppityEggType type : values()) {
            if (name.equals(type.displayName())) return type;
        }
        return null;
    }

    public static HoppityEggType fromTexture(String texture) {
        if (texture == null || texture.isEmpty()) return null;
        for (HoppityEggType type : values()) {
            if (texture.equals(type.texture())) return type;
        }
        String hash = textureHash(texture);
        if (hash == null) return null;
        for (HoppityEggType type : values()) {
            if (hash.equals(type.texture())) return type;
        }
        return null;
    }

    private static String textureHash(String texture) {
        try {
            String decoded = new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8);
            int start = decoded.indexOf("/texture/");
            if (start < 0) return null;

            start += "/texture/".length();
            StringBuilder hash = new StringBuilder();
            while (start < decoded.length()) {
                char c = decoded.charAt(start++);
                if (c == '"' || c == '\'' || c == '\\' || c == '?' || c == ' ') break;
                hash.append(c);
            }
            return hash.length() > 0 ? hash.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private HoppityData.Meal data() {
        return HoppityData.meal(name());
    }

    public int hour() {
        return data().hour;
    }

    public String displayName() {
        return data().displayName;
    }

    public String shortName() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }

    public String color() {
        return data().color;
    }

    public String texture() {
        return data().texture;
    }
}
