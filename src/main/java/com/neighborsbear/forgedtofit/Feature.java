package com.neighborsbear.forgedtofit;

import java.util.Locale;

/** Everything the mod does, one switch each. The order is part of the network format. */
public enum Feature {
    DAGGER("Daggers: thrown with a right click, faster with one in each hand, and the dagger sheath"),
    GAUNTLET("Gauntlets: very fast, a right click halves the damage taken"),
    RAPIER("Rapiers: ignore more armour the more armour the target wears"),
    SCYTHE("Scythes: hit everything in front, stopped by a raised shield, harvest 3x3"),
    STAFF("Staves: hold the right click to spin and push everyone away"),
    HAMMER("Hammers: craftable, weaker maces"),
    PILLOW("Pillow: hits without any damage"),
    SHIELDS("Shields of wood, gold, copper, diamond and netherite"),
    GUN("Musket and paper cartridges"),
    HIDDEN_WEAPONS("Weapons that can only be found"),
    KNIVES("Farmer's Delight knives can be thrown, and reach less far"),
    CROSSBOW_BREAKS_SHIELDS("Crossbow arrows disable shields like an axe"),
    SPEARS("Spears and tridents work the same way: jab, charge and throw. Needs a mod that adds spears"),
    RIPTIDE_SNEAK("Riptide only launches while sneaking; otherwise the trident or spear is thrown"),
    CHANNELING_LEVELS("Channeling has three levels: thunderstorm, rain, any weather"),
    OBLIGE("The Oblige enchantment: fly to the thrown spear"),
    IMPACT("The Impact enchantment, Sharpness for blunt weapons"),
    BACKSTABBING("The Backstabbing enchantment for daggers (Farmer's Delight's own is used when present)"),
    FROST("The Frost and Frost Aspect enchantments"),
    RANGED_ENCHANTMENTS("Infinity and Flame on crossbows"),
    INFINITE_BUCKETS("Infinity on buckets, from a book on the anvil"),
    SHIELD_THORNS("Thorns on shields"),
    COMBINE_ENCHANTMENTS("Vanilla enchantments that exclude each other go together, except Smite, Bane of Arthropods and Impaling"),
    ANVIL_COST("The anvil never gets more expensive with use, and has no 40 level limit"),
    OTHER_MODS("Scythes, daggers and rapiers of other mods fight like the ones here, known by their name. Items in the tags always do");

    public final String comment;

    Feature(String comment) {
        this.comment = comment;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean on() {
        return Settings.on(this);
    }
}
