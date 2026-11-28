package io.hamlook.aetheria.mixins.renderer;

import io.hamlook.aetheria.utils.hooks.LightningBoltHook;
import net.minecraft.client.renderer.entity.RenderLightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderLightningBolt.class)
public class MixinRenderLightningBolt {

    @Inject(method = "doRender(Lnet/minecraft/entity/effect/EntityLightningBolt;DDDFF)V", at = @At("HEAD"), cancellable = true)
    private void ATHR$hideBolt(CallbackInfo ci) {
        if (LightningBoltHook.shouldHide()) ci.cancel();
    }
}
