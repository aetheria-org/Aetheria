package io.hamlook.aetheria.features.dungeons.mobhighlights;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.dungeons.FelConfig;
import io.hamlook.aetheria.core.features.dungeons.MinibossConfig;
import io.hamlook.aetheria.core.features.dungeons.StarredMobConfig;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;
import io.hamlook.aetheria.events.ASMTickEvent;
import io.hamlook.aetheria.events.TickPhase;
import io.hamlook.aetheria.features.dungeons.DungeonStats;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.compat.EntityCompat;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.TextCompat;
import io.hamlook.aetheria.utils.compat.WorldCompat;
import io.hamlook.aetheria.utils.data.SkyblockData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;

import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@RegisterEvents
public final class MobScanner {

    private static final char STAR = '✮';
    private static final char ALT_STAR = '✯';
    private static final Pattern DYING1 = Pattern.compile("^§.\\[§.Lv\\d+§.\\] §.+ (?:§.)+0§f/.+§c❤$");
    private static final Pattern DYING2 = Pattern.compile("^.+ (?:§.)+0§c❤$");

    private static volatile Map<EntityLivingBase, MobType> types = new HashMap<>();
    private static volatile List<EntityArmorStand> felSkulls = new ArrayList<>();
    private static volatile Map<MobType, Color> colors = new EnumMap<>(MobType.class);

    private int tickCounter;

    public static Map<EntityLivingBase, MobType> types() {
        return types;
    }

    public static List<EntityArmorStand> felSkulls() {
        return felSkulls;
    }

    public static Color color(MobType type) {
        Color color = colors.get(type);
        return color != null ? color : Color.WHITE;
    }

    public static int argb(MobType type) {
        return color(type).getRGB();
    }

    public static boolean shouldSkip(EntityLivingBase mob) {
        return EntityCompat.isDead(mob) || mob.getHealth() <= 0.1f || mob.isInvisible();
    }

    @HandleEvent
    public void onClientTick(ASMTickEvent event) {
        if (event.phase != TickPhase.END) return;
        if (ATHRConfig.feature == null) {
            clear();
            return;
        }

        StarredMobConfig starred = ATHRConfig.feature.dungeons.mobHighlights.starred;
        MinibossConfig miniboss = ATHRConfig.feature.dungeons.mobHighlights.minibosses;
        FelConfig fel = ATHRConfig.feature.dungeons.mobHighlights.fels;
        boolean anyActive = starred.enabled && starred.highlight != 2
                || miniboss.enabled && miniboss.mode != 2
                || fel.enabled && fel.mode != 2;
        if (!anyActive || DungeonStats.isInBossFight()) {
            clear();
            return;
        }

        if (++tickCounter < 4) return;
        tickCounter = 0;

        if (!SkyblockData.isInDungeon() || MinecraftCompat.getLocalWorld() == null) {
            clear();
            return;
        }

        colors = resolveColors(starred, miniboss);
        Map<EntityLivingBase, MobType> found = new HashMap<>();
        List<EntityArmorStand> skulls = new ArrayList<>();
        for (Entity entity : WorldCompat.getAllEntities(MinecraftCompat.getLocalWorld())) {
            if (!(entity instanceof EntityArmorStand)) continue;
            EntityArmorStand stand = (EntityArmorStand) entity;

            if (FelSkull.isSkull(stand)) {
                skulls.add(stand);
            } else if (FelSkull.matches(EntityCompat.getHelmet(stand))) {
                FelSkull.remember(stand);
                skulls.add(stand);
            }

            String raw = EntityCompat.getName(stand);
            if (raw.indexOf(STAR) < 0 && raw.indexOf(ALT_STAR) < 0) continue;
            String name = TextCompat.getUnformattedText(raw);
            if (!name.endsWith("❤")) continue;

            int star = name.indexOf(STAR);
            if (star < 0) star = name.indexOf(ALT_STAR);
            if (star < 0) continue;

            EntityLivingBase mob = EntityCompat.findMobNearStand(
                    MinecraftCompat.getLocalWorld(), stand, 0.5, 3.0, 0.5);
            if (mob == null || shouldSkip(mob) || isDying(mob)) continue;
            found.put(mob, typeFor(mobName(name, star)));
        }
        types = found;
        felSkulls = skulls;
    }

    private static Map<MobType, Color> resolveColors(StarredMobConfig starred, MinibossConfig miniboss) {
        Map<MobType, Color> resolved = new EnumMap<>(MobType.class);
        resolved.put(MobType.STARRED, ChromaColour.specialToColor(starred.color));
        resolved.put(MobType.SHADOW_ASSASSIN, ChromaColour.specialToColor(miniboss.shadowAssassinColor));
        resolved.put(MobType.LOST_ADVENTURER, ChromaColour.specialToColor(miniboss.lostAdventurerColor));
        resolved.put(MobType.KING_MIDAS, ChromaColour.specialToColor(miniboss.kingMidasColor));
        resolved.put(MobType.ANGRY_ARCHEOLOGIST, ChromaColour.specialToColor(miniboss.angryArcheologistColor));
        resolved.put(MobType.FROZEN_ADVENTURER, ChromaColour.specialToColor(miniboss.frozenAdventurerColor));
        resolved.put(MobType.SKELETON_MASTER, ChromaColour.specialToColor(starred.colors.skeletonMaster));
        resolved.put(MobType.SKELETON_LORD, ChromaColour.specialToColor(starred.colors.skeletonLord));
        resolved.put(MobType.WITHERMANCER, ChromaColour.specialToColor(starred.colors.withermancer));
        resolved.put(MobType.ZOMBIE_COMMANDER, ChromaColour.specialToColor(starred.colors.zombieCommander));
        resolved.put(MobType.FELS, ChromaColour.specialToColor(starred.colors.fels));
        resolved.put(MobType.SNIPER, ChromaColour.specialToColor(starred.colors.sniper));
        resolved.put(MobType.ZOMBIE_KNIGHT, ChromaColour.specialToColor(starred.colors.zombieKnight));
        resolved.put(MobType.ZOMBIE_LORD, ChromaColour.specialToColor(starred.colors.zombieLord));
        return resolved;
    }

    private static void clear() {
        types = new HashMap<>();
        felSkulls = new ArrayList<>();
    }

    private static MobType typeFor(String name) {
        String plain = name.toLowerCase(Locale.ROOT);
        if (plain.contains("shadow assassin")) return MobType.SHADOW_ASSASSIN;
        if (plain.contains("lost adventurer")) return MobType.LOST_ADVENTURER;
        if (plain.contains("king midas")) return MobType.KING_MIDAS;
        if (plain.contains("angry archeologist")) return MobType.ANGRY_ARCHEOLOGIST;
        if (plain.contains("frozen adventurer")) return MobType.FROZEN_ADVENTURER;
        if (plain.contains("skeleton master")) return MobType.SKELETON_MASTER;
        if (plain.contains("skeleton lord")) return MobType.SKELETON_LORD;
        if (plain.contains("withermancer")) return MobType.WITHERMANCER;
        if (plain.contains("zombie commander")) return MobType.ZOMBIE_COMMANDER;
        if (plain.contains("fels")) return MobType.FELS;
        if (plain.contains("sniper")) return MobType.SNIPER;
        if (plain.contains("zombie knight")) return MobType.ZOMBIE_KNIGHT;
        if (plain.contains("zombie lord")) return MobType.ZOMBIE_LORD;
        return MobType.STARRED;
    }

    private static String mobName(String plain, int star) {
        int end = plain.indexOf('❤');
        if (end <= star + 1) return "";
        String between = plain.substring(star + 1, end).trim();
        int lastSpace = between.lastIndexOf(' ');
        return lastSpace < 0 ? between : between.substring(0, lastSpace);
    }

    private static boolean isDying(EntityLivingBase mob) {
        String text = TextCompat.getFormattedText(mob.getDisplayName());
        return DYING1.matcher(text).matches() || DYING2.matcher(text).matches();
    }
}
