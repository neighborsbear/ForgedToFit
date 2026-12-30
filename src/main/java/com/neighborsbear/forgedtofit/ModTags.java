package com.neighborsbear.forgedtofit;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

/** The weapon tags. Items of other mods can join them. */
public final class ModTags {
    public static final TagKey<Item> DAGGERS = item("daggers");
    /** What the dagger sheath holds: daggers and Farmer's Delight knives. */
    public static final TagKey<Item> SHEATHABLE = item("sheathable");
    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives"));
    public static final TagKey<Item> GAUNTLETS = item("gauntlets");
    public static final TagKey<Item> RAPIERS = item("rapiers");
    public static final TagKey<Item> SCYTHES = item("scythes");
    public static final TagKey<Item> STAVES = item("staves");
    public static final TagKey<Item> HAMMERS = item("hammers");
    public static final TagKey<Item> PILLOWS = item("pillows");
    public static final TagKey<Item> GUNS = item("guns");
    public static final TagKey<Item> CARTRIDGES = item("cartridges");
    public static final TagKey<Item> SHIELDS = item("shields");
    public static final TagKey<Block> SCYTHE_CUTS = TagKey.create(Registries.BLOCK, ForgedToFit.id("scythe_cuts"));

    /** Items that none of the weapon rules touch, whatever they are called and whichever tag they are in. */
    public static final TagKey<Item> KEEPS_OWN_RULES = item("keeps_own_rules");

    /** Enchantments of which only one goes on an item, even with COMBINE_ENCHANTMENTS on. */
    public static final TagKey<Enchantment> ONE_CREATURE = enchantment("one_creature");
    public static final TagKey<Enchantment> ONE_ARROW_ELEMENT = enchantment("one_arrow_element");
    public static final TagKey<Enchantment> ONE_MELEE_ELEMENT = enchantment("one_melee_element");
    public static final TagKey<Enchantment> ONE_RETURN = enchantment("one_return");

    public static final TagKey<Enchantment> ONE_SHARPNESS = enchantment("one_sharpness");

    private ModTags() {
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, ForgedToFit.id(name));
    }

    private static TagKey<Enchantment> enchantment(String name) {
        return TagKey.create(Registries.ENCHANTMENT, ForgedToFit.id("exclusive/" + name));
    }
}
