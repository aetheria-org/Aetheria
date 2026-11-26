package io.hamlook.aetheria.features.hoppity;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.core.features.hoppity.HoppityConfig;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;
import io.hamlook.aetheria.events.ASMRenderWorldEvent;
import io.hamlook.aetheria.features.hoppity.data.ActiveEgg;
import io.hamlook.aetheria.features.hoppity.data.HoppityEggType;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.compat.EntityCompat;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.render.SolidRender;
import io.hamlook.aetheria.utils.render.WorldRenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;

import java.awt.*;

@RegisterEvents
public class HoppityWaypoints {

    private static final double HEAD_WIDTH = 0.65;
    private static final double HEAD_HEIGHT = 0.6;
    private static final double HEAD_OFFSET = 1.75;
    private static final double BEAM_HEIGHT = 8.0;

    @HandleEvent
    public void onRenderWorld(ASMRenderWorldEvent event) {
        HoppityConfig config = HoppityConfig.get();
        if (config == null || !config.enabled || !config.waypoints.enabled) return;
        if (!HoppityApi.isEventActive()) return;

        Entity player = MinecraftCompat.getLocalPlayer();
        if (player == null) return;

        HoppityConfig.Waypoints waypoints = config.waypoints;
        Color headColor = ChromaColour.specialToColor(waypoints.highlightColor);
        Color beamColor = ChromaColour.specialToColor(waypoints.beamColor);
        float hideDistanceSq = waypoints.hideBeamDistance * waypoints.hideBeamDistance;

        for (ActiveEgg egg : HoppityApi.activeEggs().values()) {

            double headY = egg.y + HEAD_OFFSET;
            AxisAlignedBB box = new AxisAlignedBB(
                    egg.x - HEAD_WIDTH * 0.5, headY - HEAD_HEIGHT * 0.5, egg.z - HEAD_WIDTH * 0.5,
                    egg.x + HEAD_WIDTH * 0.5, headY + HEAD_HEIGHT * 0.5, egg.z + HEAD_WIDTH * 0.5);
            SolidRender.cube(box, headColor, true);

            double dx = EntityCompat.getPosX(player) - egg.x;
            double dy = EntityCompat.getPosY(player) - egg.y;
            double dz = EntityCompat.getPosZ(player) - egg.z;
            double distanceSq = dx * dx + dy * dy + dz * dz;
            if (waypoints.hideBeamNear && distanceSq <= hideDistanceSq) continue;

            WorldRenderUtils.drawBeaconBeam(egg.x, egg.y, egg.z, beamColor, event.partialTicks, BEAM_HEIGHT);
        }
    }
}