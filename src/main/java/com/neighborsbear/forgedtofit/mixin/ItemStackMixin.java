package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.neighborsbear.forgedtofit.Enchants;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;

/** NeoForge asks the stack; the stack asks the item. Items that are not ours get a few more enchantments on the way. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {
    @Override
    public boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        return Enchants.alsoSupports((ItemStack) (Object) this, enchantment) || IItemStackExtension.super.supportsEnchantment(enchantment);
    }

    @Override
    public boolean isPrimaryItemFor(Holder<Enchantment> enchantment) {
        ItemStack self = (ItemStack) (Object) this;
        // Buckets take Infinity from a book only.
        boolean bucket = enchantment.is(Enchantments.INFINITY) && Enchants.canBeEndless(self);
        return !bucket && Enchants.alsoSupports(self, enchantment) || IItemStackExtension.super.isPrimaryItemFor(enchantment);
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return Enchants.isEndless((ItemStack) (Object) this) || IItemStackExtension.super.hasCraftingRemainingItem();
    }

    @Override
    public ItemStack getCraftingRemainingItem() {
        ItemStack self = (ItemStack) (Object) this;
        return Enchants.isEndless(self) ? Enchants.emptied(self) : IItemStackExtension.super.getCraftingRemainingItem();
    }
}
