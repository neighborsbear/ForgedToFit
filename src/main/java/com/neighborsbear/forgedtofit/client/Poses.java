package com.neighborsbear.forgedtofit.client;

import com.neighborsbear.forgedtofit.combat.Gauntlets;
import com.neighborsbear.forgedtofit.item.StaffItem;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Third person: arms crossed in front with gauntlets, and the staff spun overhead. */
public final class Poses {
    private Poses() {
    }

    public static void apply(HumanoidModel<?> model, LivingEntity entity, float age) {
        if (!(entity instanceof Player player)) {
            return;
        }
        if (Gauntlets.isGuarding(player)) {
            model.rightArm.xRot = -1.75F + model.head.xRot * 0.3F;
            model.rightArm.yRot = -0.65F;
            model.rightArm.zRot = 0.0F;
            model.leftArm.xRot = -1.6F + model.head.xRot * 0.3F;
            model.leftArm.yRot = 0.65F;
            model.leftArm.zRot = 0.0F;
        } else if (player.isUsingItem() && player.getUseItem().getItem() instanceof StaffItem) {
            boolean right = (player.getUsedItemHand() == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
            ModelPart arm = right ? model.rightArm : model.leftArm;
            arm.xRot = -1.5F;
            arm.yRot = 0.0F;
            arm.zRot = age * (right ? 0.7F : -0.7F);
        }
    }
}
