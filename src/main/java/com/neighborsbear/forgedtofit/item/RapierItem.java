package com.neighborsbear.forgedtofit.item;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/** Slips past armour: the more the target wears, the more of it is ignored. */
public class RapierItem extends SwordItem {
    public RapierItem(Tier tier, Item.Properties properties) {
        super(tier, properties);
    }

    /** The share of the armour's protection that is ignored: 2.5% a point, at most half. */
    public float ignoredArmor(double armor) {
        return usualShare(armor);
    }

    public static float usualShare(double armor) {
        return (float) Math.min(0.5, armor * 0.025);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return ability != ItemAbilities.SWORD_SWEEP && super.canPerformAction(stack, ability);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Tips.add(lines, "rapier");
    }
}
