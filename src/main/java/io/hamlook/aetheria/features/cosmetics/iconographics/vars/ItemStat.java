package io.hamlook.aetheria.features.cosmetics.iconographics.vars;

import lombok.AllArgsConstructor;

import java.awt.Color;

/**
 * Display metadata for SkyBlock stats that can appear on item tooltips.
 * Symbols use readable Unicode characters so they also work outside the
 * Hypixel resource pack.
 */
@AllArgsConstructor
public enum ItemStat {

    // Combat
    DAMAGE("Damage", "⚔", new Color(0xFF5555)),
    STRENGTH("Strength", "❁", new Color(0xFF5555)),
    CRIT_CHANCE("Crit Chance", "☣", new Color(0x5555FF)),
    CRIT_DAMAGE("Crit Damage", "☠", new Color(0x5555FF)),
    ATTACK_SPEED("Bonus Attack Speed", "⚔", new Color(0xFFFF55)),
    FEROCITY("Ferocity", "⫽", new Color(0xFF5555)),
    SWING_RANGE("Swing Range", "Ⓢ", new Color(0xAAAAAA)),
    INTELLIGENCE("Intelligence", "✎", new Color(0x55FFFF)),
    ABILITY_DAMAGE("Ability Damage", "๑", new Color(0xFF55FF)),
    HEALTH("Health", "❤", new Color(0xFF5555)),
    DEFENSE("Defense", "❈", new Color(0x55FF55)),
    TRUE_DEFENSE("True Defense", "❂", new Color(0x00AAAA)),
    HEALTH_REGEN("Health Regen", "❣", new Color(0xFF5555)),
    VITALITY("Vitality", "♨", new Color(0x55FF55)),
    MENDING("Mending", "☄", new Color(0x55FFFF)),

    // Mining
    BREAKING_POWER("Breaking Power", "Ⓟ", new Color(0xFFAA00)),
    MINING_SPEED("Mining Speed", "⛏", new Color(0xFFFF55)),
    MINING_SPREAD("Mining Spread", "▧", new Color(0xAAAAAA)),
    GEMSTONE_SPREAD("Gemstone Spread", "◇", new Color(0xFF55FF)),
    PRISTINE("Pristine", "✧", new Color(0xFF55FF)),
    MINING_FORTUNE("Mining Fortune", "☘", new Color(0x55FF55)),
    ORE_FORTUNE("Ore Fortune", "☘", new Color(0x55FF55)),
    BLOCK_FORTUNE("Block Fortune", "☘", new Color(0x55FF55)),
    DWARVEN_METAL_FORTUNE("Dwarven Metal Fortune", "☘", new Color(0x55FF55)),
    GEMSTONE_FORTUNE("Gemstone Fortune", "☘", new Color(0x55FF55)),
    GLOBAL_FORTUNE("Global Fortune", "☘", new Color(0x55FF55)),

    // Farming
    BONUS_PEST_CHANCE("Bonus Pest Chance", "☣", new Color(0xFFAA00)),
    OVERBLOOM("Overbloom", "❀", new Color(0x55FF55)),
    FARMING_FORTUNE("Farming Fortune", "☘", new Color(0x55FF55)),
    CROP_FORTUNE("Crop Fortune", "☘", new Color(0x55FF55)),
    WHEAT_FORTUNE("Wheat Fortune", "☘", new Color(0x55FF55)),
    CARROT_FORTUNE("Carrot Fortune", "☘", new Color(0xFFAA00)),
    POTATO_FORTUNE("Potato Fortune", "☘", new Color(0xFFAA00)),
    PUMPKIN_FORTUNE("Pumpkin Fortune", "☘", new Color(0xFFAA00)),
    SUGAR_CANE_FORTUNE("Sugar Cane Fortune", "☘", new Color(0x55FF55)),
    MELON_SLICE_FORTUNE("Melon Slice Fortune", "☘", new Color(0x55FF55)),
    CACTUS_FORTUNE("Cactus Fortune", "☘", new Color(0x55FF55)),
    COCOA_BEANS_FORTUNE("Cocoa Beans Fortune", "☘", new Color(0xAA5500)),
    MUSHROOM_FORTUNE("Mushroom Fortune", "☘", new Color(0xFF5555)),
    NETHER_WART_FORTUNE("Nether Wart Fortune", "☘", new Color(0xAA00AA)),
    SUNFLOWER_FORTUNE("Sunflower Fortune", "☘", new Color(0xFFFF55)),
    MOONFLOWER_FORTUNE("Moonflower Fortune", "☘", new Color(0x5555FF)),
    WILD_ROSE_FORTUNE("Wild Rose Fortune", "☘", new Color(0xFF55FF)),

    // Foraging
    SWEEP("Sweep", "⚒", new Color(0xFFAA00)),
    TIMBER("Timber", "♣", new Color(0x55FF55)),
    FORAGING_FORTUNE("Foraging Fortune", "☘", new Color(0x55FF55)),
    FIG_FORTUNE("Fig Fortune", "☘", new Color(0xAA00AA)),
    MANGROVE_FORTUNE("Mangrove Fortune", "☘", new Color(0x55AA55)),
    HELIX_FORTUNE("Helix Fortune", "☘", new Color(0x55FFFF)),

    // Fishing
    FISHING_SPEED("Fishing Speed", "⚓", new Color(0x55FFFF)),
    SEA_CREATURE_CHANCE("Sea Creature Chance", "♆", new Color(0x5555FF)),
    DOUBLE_HOOK_CHANCE("Double Hook Chance", "⚓", new Color(0x55FFFF)),
    TROPHY_CHANCE("Trophy Chance", "♜", new Color(0xFFAA00)),
    TREASURE_CHANCE("Treasure Chance", "♜", new Color(0xFFFF55)),
    PULL("Pull", "↗", new Color(0x55FFFF)),

    // Hunting
    HUNTING_FORTUNE("Hunting Fortune", "☘", new Color(0x55FF55)),
    CHARM_CHANCE("Charm Chance", "❣", new Color(0xFF55FF)),
    TRACKING("Tracking", "⌖", new Color(0x55FFFF)),

    // Miscellaneous
    SPEED("Speed", "➤", new Color(0x55FF55)),
    MAGIC_FIND("Magic Find", "✯", new Color(0x55FFFF)),
    PET_LUCK("Pet Luck", "☘", new Color(0xFF55FF)),
    HEAT_RESISTANCE("Heat Resistance", "♨", new Color(0xFF5555)),
    COLD_RESISTANCE("Cold Resistance", "❄", new Color(0x55FFFF)),
    RESPIRATION("Respiration", "≋", new Color(0x55FFFF)),
    PRESSURE_RESISTANCE("Pressure Resistance", "◉", new Color(0x5555FF)),
    FEAR("Fear", "☠", new Color(0xAA00AA)),

    // Wisdom
    COMBAT_WISDOM("Combat Wisdom", "☯", new Color(0xAA00AA)),
    FARMING_WISDOM("Farming Wisdom", "☯", new Color(0xAA00AA)),
    FISHING_WISDOM("Fishing Wisdom", "☯", new Color(0xAA00AA)),
    MINING_WISDOM("Mining Wisdom", "☯", new Color(0xAA00AA)),
    FORAGING_WISDOM("Foraging Wisdom", "☯", new Color(0xAA00AA)),
    ENCHANTING_WISDOM("Enchanting Wisdom", "☯", new Color(0xAA00AA)),
    ALCHEMY_WISDOM("Alchemy Wisdom", "☯", new Color(0xAA00AA)),
    CARPENTRY_WISDOM("Carpentry Wisdom", "☯", new Color(0xAA00AA)),
    RUNECRAFTING_WISDOM("Runecrafting Wisdom", "☯", new Color(0xAA00AA)),
    TAMING_WISDOM("Taming Wisdom", "☯", new Color(0xAA00AA)),
    SOCIAL_WISDOM("Social Wisdom", "☯", new Color(0xAA00AA)),
    HUNTING_WISDOM("Hunting Wisdom", "☯", new Color(0xAA00AA)),

    // Rift
    RIFT_TIME("Rift Time", "⌛", new Color(0xFF55FF)),
    RIFT_DAMAGE("Rift Damage", "⚔", new Color(0xFF5555)),
    RIFT_INTELLIGENCE("Rift Intelligence", "✎", new Color(0x55FFFF)),
    MANA_REGEN("Mana Regen", "⚡", new Color(0x55FFFF)),
    RIFT_SPEED("Rift Speed", "➤", new Color(0x55FF55)),
    HEARTS("Hearts", "❤", new Color(0xFF5555)),

    // Other displayed or derived stats
    EFFECTIVE_HEALTH("Effective Health", "❤", new Color(0xFF5555)),
    MANA("Mana", "✎", new Color(0x55FFFF)),
    OVERFLOW_MANA("Overflow Mana", "✎", new Color(0x55FFFF)),
    SOULFLOW("Soulflow", "⸎", new Color(0x5555FF)),
    ABSORPTION("Absorption", "❤", new Color(0xFFFF55)),
    TRUE_DAMAGE("True Damage", "✷", new Color(0xFF5555)),
    HEAT("Heat", "♨", new Color(0xFF5555)),
    COLD("Cold", "❄", new Color(0x55FFFF)),
    KNOCKBACK("Knockback", "⬱", new Color(0xAAAAAA)),
    TRUE_KNOCKBACK("True Knockback", "⬱", new Color(0xAAAAAA)),
    CROP_GROWTH("Crop Growth", "❀", new Color(0x55FF55)),
    UNKNOWN("Unknown","❤",new Color(0xAAAAAA))
    ;
    public final String name;
    public final String icon;
    public final Color color;

    public static ItemStat get(String stat) {
        String normalized = stat == null ? "" : stat.trim();
        if (normalized.equalsIgnoreCase("Global Mining Fortune")
                || normalized.equalsIgnoreCase("Mining Fortune (Global)")) {
            return GLOBAL_FORTUNE;
        }
        for(ItemStat s : values()){
            if(s.name.equalsIgnoreCase(normalized)) return s;
        }
        return ItemStat.UNKNOWN;
    }
}
