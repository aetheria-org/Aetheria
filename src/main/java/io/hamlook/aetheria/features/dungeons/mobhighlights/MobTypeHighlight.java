package io.hamlook.aetheria.features.dungeons.mobhighlights;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.events.ASMRenderWorldEvent;
import io.hamlook.aetheria.events.RenderEntityModelEvent;
import io.hamlook.aetheria.events.RenderEntityOutlineEvent;
import io.hamlook.aetheria.features.dungeons.DungeonStats;
import io.hamlook.aetheria.utils.render.EntityRenderUtils;
import net.minecraft.entity.EntityLivingBase;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public abstract class MobTypeHighlight {

    @HandleEvent(priority = HandleEvent.HIGH)
    public void onRenderEntityModel(RenderEntityModelEvent event) {
        if (!active(1)) return;
        EntityLivingBase entity = event.getEntity();
        MobType type = MobScanner.types().get(entity);
        if (!matches(type) || MobScanner.shouldSkip(entity)) return;
        EntityRenderUtils.renderOutline(event, MobScanner.color(type));
    }

    @HandleEvent
    public void onRenderOutline(RenderEntityOutlineEvent event) {
        if (!active(1)) return;
        for (Map.Entry<EntityLivingBase, MobType> entry : MobScanner.types().entrySet()) {
            MobType type = entry.getValue();
            if (!matches(type) || MobScanner.shouldSkip(entry.getKey())) continue;
            event.queue(entry.getKey(), MobScanner.argb(type));
        }
    }

    @HandleEvent
    public void onRenderWorldLast(ASMRenderWorldEvent event) {
        if (!active(0)) return;
        Map<EntityLivingBase, Color> targets = new HashMap<>();
        for (Map.Entry<EntityLivingBase, MobType> entry : MobScanner.types().entrySet()) {
            MobType type = entry.getValue();
            if (!matches(type) || MobScanner.shouldSkip(entry.getKey())) continue;
            targets.put(entry.getKey(), MobScanner.color(type));
        }
        EntityRenderUtils.renderBoxes(targets);
    }

    protected final boolean active(int mode) {
        return !DungeonStats.isInBossFight() && enabled(mode);
    }

    protected abstract boolean enabled(int mode);

    protected abstract boolean matches(MobType type);
}
