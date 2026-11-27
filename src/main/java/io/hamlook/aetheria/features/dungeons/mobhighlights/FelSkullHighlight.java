package io.hamlook.aetheria.features.dungeons.mobhighlights;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.features.dungeons.FelConfig;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;
import io.hamlook.aetheria.events.ASMRenderWorldEvent;
import io.hamlook.aetheria.features.dungeons.DungeonStats;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.compat.EntityCompat;
import io.hamlook.aetheria.utils.render.SolidRender;
import io.hamlook.aetheria.utils.render.WorldRenderUtils;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.util.AxisAlignedBB;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

@RegisterEvents
public final class FelSkullHighlight {

    private static final double HEAD_HEIGHT = 1.75;
    private static final double HEAD_WIDTH = 0.8;
    private static final double HEAD_SIZE = 0.7;
    private static final float LINE_WIDTH = 2.5f;

    @HandleEvent
    public void onRenderWorldLast(ASMRenderWorldEvent event) {
        if (ATHRConfig.feature == null || DungeonStats.isInBossFight()) return;
        FelConfig cfg = ATHRConfig.feature.dungeons.mobHighlights.fels;
        if (!cfg.enabled || cfg.mode == 2 || MobScanner.felSkulls().isEmpty()) return;

        List<AxisAlignedBB> boxes = new ArrayList<>();
        for (EntityArmorStand stand : MobScanner.felSkulls()) {
            if (EntityCompat.isDead(stand)) continue;
            if (cfg.starredOnly && !FelSkull.isStarred(stand)) continue;
            double scale = stand.isSmall() ? 0.5 : 1.0;
            double width = HEAD_WIDTH * scale;
            double height = HEAD_SIZE * scale;
            double x = EntityCompat.getPosX(stand);
            double y = EntityCompat.getPosY(stand) + HEAD_HEIGHT * scale;
            double z = EntityCompat.getPosZ(stand);
            boxes.add(new AxisAlignedBB(
                    x - width * 0.5, y - height * 0.5, z - width * 0.5,
                    x + width * 0.5, y + height * 0.5, z + width * 0.5));
        }
        if (boxes.isEmpty()) return;

        Color color = ChromaColour.specialToColor(cfg.color);
        if (cfg.mode == 0) {
            WorldRenderUtils.drawEspBoxes(boxes, color, cfg.throughWalls, LINE_WIDTH);
        } else {
            for (AxisAlignedBB box : boxes) SolidRender.cube(box, color, cfg.throughWalls);
        }
    }
}
