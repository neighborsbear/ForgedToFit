package com.neighborsbear.forgedtofit.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ForgedToFit;
import com.neighborsbear.forgedtofit.ModTags;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;

/**
 * The kinds of weapon that fight by a rule of their own. An item of any mod is one of them when it is in the tag;
 * it keeps its own damage, speed, reach and looks. Scythes, daggers and rapiers are also known by their name.
 * What is in {@code #forgedtofit:keeps_own_rules} is never one of them.
 */
public enum Weapon {
    /** Thrown with a right click, harder from behind, faster in pairs. */
    DAGGER(ModTags.DAGGERS, Feature.DAGGER, true),
    /** A right click held halves the damage taken; quick hits all count. */
    GAUNTLET(ModTags.GAUNTLETS, Feature.GAUNTLET, false),
    /** Ignores more armour the more the target wears. */
    RAPIER(ModTags.RAPIERS, Feature.RAPIER, true),
    /** Hits everyone in front until a shield stops it, and cuts grass and ripe crops 3x3. */
    SCYTHE(ModTags.SCYTHES, Feature.SCYTHE, true),
    /** Smashes from a fall, like a weaker mace. */
    HAMMER(ModTags.HAMMERS, Feature.HAMMER, false),
    /** A right click held spins it and pushes everyone away. */
    STAFF(ModTags.STAVES, Feature.STAFF, false),
    /** Hits without hurting. */
    PILLOW(ModTags.PILLOWS, Feature.PILLOW, false);

    private final TagKey<Item> tag;
    private final Feature feature;
    /** Words that mean the same thing in every mod. "Hammer" and "staff" do not: those are often mining tools and magic. */
    private final boolean byName;
    private final Map<Item, Boolean> named = new ConcurrentHashMap<>();

    Weapon(TagKey<Item> tag, Feature feature, boolean byName) {
        this.tag = tag;
        this.feature = feature;
        this.byName = byName;
    }

    public TagKey<Item> tag() {
        return this.tag;
    }

    /** Whether this item fights by this rule, and the rule is switched on. */
    public boolean is(ItemStack stack) {
        return !stack.isEmpty() && this.feature.on() && !stack.is(ModTags.KEEPS_OWN_RULES)
                && (stack.is(this.tag) || this.byName && Feature.OTHER_MODS.on() && this.named.computeIfAbsent(stack.getItem(), this::isNamed));
    }

    private boolean isNamed(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        String word = this.name().toLowerCase(java.util.Locale.ROOT);
        return item instanceof TieredItem && !id.getNamespace().equals("minecraft") && !id.getNamespace().equals(ForgedToFit.ID)
                && (id.getPath().equals(word) || id.getPath().endsWith("_" + word));
    }

    /** Whether the item already does something of its own with a right click. That is always left alone. */
    public static boolean hasOwnUse(ItemStack stack) {
        return OWN_USE.get(stack.getItem().getClass());
    }

    private static final ClassValue<Boolean> OWN_USE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                return type.getMethod("use", Level.class, Player.class, InteractionHand.class).getDeclaringClass() != Item.class;
            } catch (NoSuchMethodException e) {
                return true;
            }
        }
    };
}
