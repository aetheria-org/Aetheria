package io.hamlook.aetheria.mixins.renderer;

import io.hamlook.aetheria.utils.hooks.PaneHitboxHook;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PaneBlock.class)
public abstract class MixinPaneCameraShape {

    @Inject(method = "getCameraCollisionShape(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
            at = @At("HEAD"), cancellable = true)
    private void ATHR$fullCameraShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context,
                                      CallbackInfoReturnable<VoxelShape> cir) {
        VoxelShape shape = PaneHitboxHook.fullShape((Block) (Object) this);
        if (shape != null) cir.setReturnValue(shape);
    }
}
