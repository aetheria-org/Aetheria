package io.hamlook.aetheria.mixins.gui;

import io.hamlook.aetheria.utils.hooks.PotionEffectsHook;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(InventoryEffectRenderer.class)
public class MixinInventoryEffectRenderer {

    @ModifyVariable(method = "updateActivePotionEffects", at = @At("STORE"))
    private boolean athr$hidePotionEffects(boolean hasVisibleEffect) {
        return PotionEffectsHook.shouldHide() ? false : hasVisibleEffect;
    }
}
