package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.item.DaggerItem;
import com.neighborsbear.forgedtofit.api.Weapon;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;
import com.neighborsbear.forgedtofit.spear.ThrowRules;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Throwing daggers and knives. */
public final class Blades {
    private static final int THROW_INTERVAL = 10;

    private Blades() {
    }

    /** Throws at once. With a blade in both hands the off hand's goes first. */
    public static InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        InteractionHand from = hand == InteractionHand.MAIN_HAND && canThrow(player, player.getOffhandItem()) ? InteractionHand.OFF_HAND : hand;
        ItemStack blade = player.getItemInHand(from);
        if (!canThrow(player, blade) || player.getCooldowns().isOnCooldown(blade.getItem())) {
            return InteractionResultHolder.pass(held);
        }
        for (ItemStack each : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
            if (isBlade(each)) {
                player.getCooldowns().addCooldown(each.getItem(), THROW_INTERVAL);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(blade.getItem()));
        if (player instanceof ServerPlayer thrower) {
            throwBlade(thrower, from, blade);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** What goes in a sheath, and is thrown unless a right click does something else. */
    public static boolean isBlade(ItemStack stack) {
        return !stack.is(ModTags.KEEPS_OWN_RULES) && (stack.is(ModTags.SHEATHABLE) || Weapon.DAGGER.is(stack));
    }

    private static boolean canThrow(Player player, ItemStack stack) {
        return isBlade(stack) && (stack.getItem() instanceof DaggerItem || !Weapon.hasOwnUse(stack)) && (player.hasInfiniteMaterials() || !ThrowRules.isLastDurability(stack));
    }

    private static void throwBlade(ServerPlayer player, InteractionHand hand, ItemStack stack) {
        ItemStack thrown = stack.copyWithCount(1);
        thrown.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        ThrownBlade blade = new ThrownBlade(player.serverLevel(), player, thrown);
        blade.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, Weapon.DAGGER.is(thrown) ? 1.6F : 0.85F, 0.5F);
        if (player.hasInfiniteMaterials()) {
            blade.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            blade.pickup = AbstractArrow.Pickup.ALLOWED;
            stack.shrink(1);
            if (stack.isEmpty()) {
                player.setItemInHand(hand, Sheaths.draw(player));
            }
        }
        player.serverLevel().addFreshEntity(blade);
        player.serverLevel().playSound(null, blade, ModContent.BLADE_THROW.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
