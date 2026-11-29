package io.hamlook.aetheria.mixins.network;

import io.hamlook.aetheria.utils.hooks.SwordBlockingHook;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class MixinClientSideOffhandShield {

    @Inject(method = "getEquippedStack", at = @At("HEAD"), cancellable = true)
    private void athr$clientSideShield(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        if (slot != EquipmentSlot.OFFHAND) return;
        ItemStack shield = SwordBlockingHook.fakeOffhandShield((PlayerEntity) (Object) this);
        if (shield != null) cir.setReturnValue(shield);
    }
}
