package com.neighborsbear.forgedtofit.item;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.neoforge.common.Tags;

/** Blocks as much as any shield. The better ones last longer and are back up sooner after an axe. */
public class TieredShieldItem extends ShieldItem {
    private final String material;
    private final int disabledTicks;
    private final int enchantability;

    public TieredShieldItem(Item.Properties properties, String material, int disabledTicks, int enchantability) {
        super(properties);
        this.material = material;
        this.disabledTicks = disabledTicks;
        this.enchantability = enchantability;
    }

    /** Names the textures of the shield. */
    public String material() {
        return this.material;
    }

    /** How long an axe or a crossbow takes it down. The vanilla shield's is 100. */
    public int disabledTicks() {
        return this.disabledTicks;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantability;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return switch (this.material) {
            case "wooden" -> repair.is(ItemTags.PLANKS);
            case "golden" -> repair.is(Tags.Items.INGOTS_GOLD);
            case "copper" -> repair.is(Tags.Items.INGOTS_COPPER);
            case "diamond" -> repair.is(Tags.Items.GEMS_DIAMOND);
            case "netherite" -> repair.is(Items.NETHERITE_INGOT);
            default -> false;
        };
    }
}
