package io.hamlook.aetheria.features.hoppity.data;

import io.hamlook.aetheria.utils.item.ItemUtils;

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
        String hash = ItemUtils.textureHash(texture);
        if (hash == null) return null;
        for (HoppityEggType type : values()) {
            if (hash.equals(type.texture())) return type;
        }
        return null;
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
