package io.hamlook.aetheria.mixins.renderer;

import io.hamlook.aetheria.utils.hooks.PaneHitboxHook;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockPane.class)
public class MixinPaneBounds {

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("HEAD"), cancellable = true)
    private void ATHR$fullPaneBounds(IBlockAccess worldIn, BlockPos pos, CallbackInfo ci) {
        if (PaneHitboxHook.applyFullBounds((Block) (Object) this)) ci.cancel();
    }
}
