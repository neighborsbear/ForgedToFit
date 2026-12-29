package com.neighborsbear.forgedtofit.client;

import com.neighborsbear.forgedtofit.item.GunItem;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** One small mark on the icon for each shot, bright while it is loaded. */
final class GunShots {
    private GunShots() {
    }

    static boolean draw(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        if (!(stack.getItem() instanceof GunItem gun)) {
            return false;
        }
        int shots = GunItem.shots(stack);
        int capacity = gun.capacity(stack);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        for (int i = 0; i < Math.max(shots, capacity); i++) {
            int top = y + 1 + i * 3;
            graphics.fill(x + 1, top, x + 4, top + 2, 0xFF1B1B1B);
            graphics.fill(x + 1, top, x + 3, top + 1, i < shots ? 0xFFFFD75E : 0xFF6A6A6A);
        }
        graphics.pose().popPose();
        return false;
    }
}
