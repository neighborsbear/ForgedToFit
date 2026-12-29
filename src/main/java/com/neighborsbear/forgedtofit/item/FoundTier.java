package com.neighborsbear.forgedtofit.item;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Like another tier, with its own durability. Weapons that are found cannot be repaired with material. */
public record FoundTier(Tier like, int uses) implements Tier {
    @Override
    public int getUses() {
        return this.uses;
    }

    @Override
    public float getSpeed() {
        return this.like.getSpeed();
    }

    @Override
    public float getAttackDamageBonus() {
        return this.like.getAttackDamageBonus();
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this.like.getIncorrectBlocksForDrops();
    }

    @Override
    public int getEnchantmentValue() {
        return this.like.getEnchantmentValue();
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.EMPTY;
    }
}
