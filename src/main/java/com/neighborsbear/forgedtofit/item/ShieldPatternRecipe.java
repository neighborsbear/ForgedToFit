package com.neighborsbear.forgedtofit.item;

import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/** Puts a banner on this mod's shields, as the vanilla recipe does on the vanilla one. */
public class ShieldPatternRecipe extends CustomRecipe {
    public ShieldPatternRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack shield = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof BannerItem && banner.isEmpty()) {
                banner = stack;
            } else if (stack.is(ModTags.SHIELDS) && shield.isEmpty()
                    && stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().isEmpty()) {
                shield = stack;
            } else {
                return false;
            }
        }
        return !shield.isEmpty() && !banner.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack shield = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.getItem() instanceof BannerItem) {
                banner = stack;
            } else if (stack.is(ModTags.SHIELDS)) {
                shield = stack.copy();
            }
        }
        if (!shield.isEmpty() && banner.getItem() instanceof BannerItem item) {
            shield.set(DataComponents.BANNER_PATTERNS, banner.get(DataComponents.BANNER_PATTERNS));
            shield.set(DataComponents.BASE_COLOR, item.getColor());
        }
        return shield;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModContent.SHIELD_PATTERN.get();
    }
}
