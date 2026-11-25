package io.hamlook.aetheria.utils.hooks;

import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.Config;
import io.hamlook.aetheria.core.features.misc.SwordBlockingFixConfig;
import io.hamlook.aetheria.utils.data.SkyblockData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;

public final class SwordBlockingHook {

    private SwordBlockingHook() {
    }

    private static SwordBlockingFixConfig config() {
        Config feature = ATHRConfig.feature;
        return feature == null ? null : feature.misc.bugFixes.swordBlockingFix;
    }

    private static boolean active() {
        SwordBlockingFixConfig config = config();
        if (config == null || !config.enabled) return false;
        return !config.onlyOnSkyblock || SkyblockData.isOnSkyblock();
    }

    public static ItemStack fakeOffhandShield(PlayerEntity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.getCurrentServerEntry() == null) return null;
        if (entity != client.player || !active()) return null;
        if (!entity.getInventory().getMainHandStack().isIn(ItemTags.SWORDS)) return null;
        if (!entity.getInventory().offHand.get(0).isEmpty()) return null;
        return new ItemStack(Items.SHIELD);
    }

    public static boolean shouldHideShield(ItemStack stack, ModelTransformationMode mode) {
        if (!firstPerson(mode) || !active()) return false;
        SwordBlockingFixConfig config = config();
        return config.hideShield && stack.isOf(Items.SHIELD);
    }

    public static boolean shouldApplyBlockingPose(LivingEntity entity, ItemStack stack, ModelTransformationMode mode) {
        if (!firstPerson(mode) || !(entity instanceof ClientPlayerEntity player) || !active()) return false;
        SwordBlockingFixConfig config = config();
        if (!config.blockAnimation || !stack.isIn(ItemTags.SWORDS)) return false;
        return isBlockingWithSword(player);
    }

    public static void applyBlockingPose(MatrixStack matrices, LivingEntity entity) {
        Arm arm = entity instanceof PlayerEntity player ? player.getMainArm() : Arm.RIGHT;
        int direction = arm == Arm.RIGHT ? 1 : -1;
        matrices.translate(direction * -0.14142136F, 0.08F, 0.14142136F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-102.25F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 13.365F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(direction * 78.05F));
    }

    public static boolean shouldSkipItemAnimations() {
        if (!active()) return false;
        SwordBlockingFixConfig config = config();
        if (!config.blockAnimation) return false;
        ClientPlayerEntity player = localPlayer();
        return player != null && isBlockingWithSword(player);
    }

    private static boolean isBlockingWithSword(ClientPlayerEntity player) {
        return holdingSword(player) && player.isUsingItem() && player.getActiveItem().isOf(Items.SHIELD);
    }

    private static boolean holdingSword(ClientPlayerEntity player) {
        return player.getMainHandStack().isIn(ItemTags.SWORDS);
    }

    private static ClientPlayerEntity localPlayer() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client == null ? null : client.player;
    }

    private static boolean firstPerson(ModelTransformationMode mode) {
        return mode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND
                || mode == ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
    }
}
