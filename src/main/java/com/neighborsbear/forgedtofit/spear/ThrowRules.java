package com.neighborsbear.forgedtofit.spear;

import com.neighborsbear.forgedtofit.spear.compat.SpearCompat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;

// 던지기 규칙. 클라이언트와 서버가 같은 규칙을 쓰도록 한 곳에 둔다
public class ThrowRules {
    // 던지기 차징이 이 틱(20틱 = 1초) 이상이어야 던져진다 (바닐라 삼지창 기준값)
    public static final int MIN_THROW_CHARGE_TICKS = 10;

    // 창 기능이 입혀진 삼지창인지. 창 모드가 없거나 기능을 껐으면 삼지창은 바닐라 그대로다
    public static boolean isTrident(ItemStack stack) {
        return stack.getItem() instanceof TridentItem && SpearCompat.active();
    }

    // 던질 수 있는 아이템: 삼지창, 또는 창을 주는 모드의 창
    public static boolean isThrowable(ItemStack stack) {
        return !stack.isEmpty() && SpearCompat.active() && (isTrident(stack) || SpearCompat.get().isSpear(stack));
    }

    // 내구도가 마지막 1칸인지 (바닐라 삼지창은 이때 던질 수 없다)
    public static boolean isLastDurability(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    // 급류를 쓰려고 하지만 물이나 비 밖이라 아무것도 못 하는 경우. 쉬프트 급류를 켜면 그럴 때 그냥 던진다
    public static boolean isRiptideOutOfWater(Player player, ItemStack stack) {
        return SpearRiptide.strength(player, stack) > 0.0F && !player.isInWaterOrRain();
    }
}
