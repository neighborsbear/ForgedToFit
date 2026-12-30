package com.neighborsbear.forgedtofit.client;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import com.neighborsbear.forgedtofit.combat.Gauntlets;
import com.neighborsbear.forgedtofit.item.GauntletItem;
import com.neighborsbear.forgedtofit.item.StaffItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** First person: both fists with gauntlets, the guard, and the spinning staff. */
public final class Hands {
    private Hands() {
    }

    @SubscribeEvent
    static void onRender(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isScoping()) {
            return;
        }
        boolean main = event.getHand() == InteractionHand.MAIN_HAND;
        HumanoidArm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
        ItemInHandRenderer hands = Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer();
        ItemStack mainHand = player.getMainHandItem();
        boolean fists = mainHand.getItem() instanceof GauntletItem || mainHand.isEmpty() && !Gauntlets.worn(player).isEmpty();
        PoseStack pose = event.getPoseStack();
        if (fists && (main || event.getItemStack().isEmpty())) {
            event.setCanceled(true);
            if (player.isInvisible()) {
                return;
            }
            pose.pushPose();
            if (Gauntlets.isGuarding(player)) {
                float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
                pose.translate(side * -0.32F, 0.12F, -0.1F);
                pose.mulPose(Axis.ZP.rotationDegrees(side * 22.0F));
            }
            hands.renderPlayerArm(pose, event.getMultiBufferSource(), event.getPackedLight(), event.getEquipProgress(), event.getSwingProgress(), arm);
            pose.popPose();
            return;
        }
        if (Gauntlets.isSpinning(player) && (player.isUsingItem() ? player.getUsedItemHand() : InteractionHand.MAIN_HAND) == event.getHand()) {
            event.setCanceled(true);
            float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            pose.pushPose();
            pose.translate(side * 0.25F, -0.35F, -0.95F);
            pose.mulPose(Axis.ZP.rotationDegrees(-side * ((player.isUsingItem() ? player.getTicksUsingItem() : player.tickCount) + event.getPartialTick()) * 36.0F));
            // The icon lies on the diagonal, so its middle is the middle of the staff.
            pose.scale(1.1F, 1.1F, 1.1F);
            hands.renderItem(player, event.getItemStack(), ItemDisplayContext.FIXED, arm == HumanoidArm.LEFT, pose, event.getMultiBufferSource(), event.getPackedLight());
            pose.popPose();
        }
    }
}
