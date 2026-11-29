package io.hamlook.aetheria.mixins.gui;

import io.hamlook.aetheria.utils.hooks.PotionEffectsHook;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractInventoryScreen.class)
public abstract class MixinAbstractInventoryScreen {

    @Inject(method = "drawStatusEffects", at = @At("HEAD"), cancellable = true)
    private void athr$hidePotionEffects(DrawContext context, int mouseX, int mouseY, CallbackInfo ci) {
        if (PotionEffectsHook.shouldHide()) ci.cancel();
    }
}
