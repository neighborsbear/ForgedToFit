package com.neighborsbear.forgedtofit.item;

import java.util.List;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.combat.Blades;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/** Thrown at once with a right click. Hits harder from behind, and faster with one in each hand. */
public class DaggerItem extends SwordItem implements ShortReach {
    /** What Farmer's Delight asks of a tool that cuts straw and cake like its knives do. */
    private static final List<ItemAbility> KNIFE = List.of(ItemAbility.get("knife_dig"), ItemAbility.get("knife_harvest"));

    public DaggerItem(Tier tier, Item.Properties properties) {
        super(tier, properties);
    }

    @Override
    public double attackReach() {
        return 2.0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return Feature.DAGGER.on() ? Blades.use(level, player, hand) : super.use(level, player, hand);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return ability != ItemAbilities.SWORD_SWEEP && (KNIFE.contains(ability) || super.canPerformAction(stack, ability));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Tips.add(lines, "dagger");
    }
}
