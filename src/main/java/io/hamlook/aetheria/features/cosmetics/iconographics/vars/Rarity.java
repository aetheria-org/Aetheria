package io.hamlook.aetheria.features.cosmetics.iconographics.vars;

import io.hamlook.aetheria.Aetheria;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum Rarity {

    UNKNOWN("UNKNOWN",0xFFFFFF),
    COMMON("COMMON",0xFFFFFF),
    UNCOMMON("UNCOMMON",0x55FF55),
    RARE("RARE",0x5555FF),
    EPIC("EPIC",0xAA00AA),
    LEGENDARY("LEGENDARY",0xFFAA00),
    MYTHIC("MYTHIC",0xFF55FF),
    DIVINE("DIVINE",0x55FFFF),
    SPECIAL("SPECIAL",0xFF5555),
    VERY_SPECIAL("VERY SPECIAL",0xFF5555),
    ;
    public final String name;
    public final int color;

    public static Rarity get(String rarity) {
        for(Rarity rar : Rarity.values()) {
            if(rar.name.equalsIgnoreCase(rarity)) return rar;
        }
        return Rarity.UNKNOWN;
    }
}
