package io.hamlook.aetheria.utils.hooks;

import io.hamlook.aetheria.core.ATHRConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStainedGlassPane;
//$$ import net.minecraft.util.shape.VoxelShape;
//$$ import net.minecraft.util.shape.VoxelShapes;

public final class PaneHitboxHook {

    private PaneHitboxHook() {
    }

    public static boolean isEnabled() {
        return ATHRConfig.feature != null && ATHRConfig.feature.mining.fullBlockGlassPane;
    }

    //#if MC < 1.21
    public static boolean applyFullBounds(Block block) {
        if (!isEnabled()) return false;
        if (!(block instanceof BlockStainedGlassPane)) return false;
        block.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }
    //#else
    //$$ public static VoxelShape fullShape(Block block) {
    //$$     if (!isEnabled()) return null;
    //$$     if (!(block instanceof StainedGlassPaneBlock)) return null;
    //$$     return VoxelShapes.fullCube();
    //$$ }
    //#endif
}
