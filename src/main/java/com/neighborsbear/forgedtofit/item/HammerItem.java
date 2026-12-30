package com.neighborsbear.forgedtofit.item;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

/** A mace that can be made. Falling on someone hurts only part as much as with the real one. */
public class HammerItem extends MaceItem {
    private final Tier tier;

    public HammerItem(Tier tier, Item.Properties properties) {
        super(properties.durability(tier.getUses()));
        this.tier = tier;
    }

    /** 20% of the mace's for wood and gold, then 30, 40, 50 and 55%. */
    public float smashShare() {
        return smashShare(this.tier);
    }

    public static float smashShare(Tier tier) {
        float bonus = tier.getAttackDamageBonus();
        return bonus >= 4.0F ? 0.55F : 0.2F + 0.1F * bonus;
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        return super.getAttackDamageBonus(target, damage, source) * this.smashShare();
    }

    @Override
    public int getEnchantmentValue() {
        return this.tier.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return this.tier.getRepairIngredient().test(repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Tips.add(lines, "hammer");
    }
}
