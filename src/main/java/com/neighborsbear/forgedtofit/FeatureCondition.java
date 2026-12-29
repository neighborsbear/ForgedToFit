package com.neighborsbear.forgedtofit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.common.conditions.ICondition;

/** Leaves a recipe, enchantment or loot change out while its feature is switched off. */
public record FeatureCondition(Feature feature) implements ICondition {
    public static final MapCodec<FeatureCondition> CODEC = Codec.STRING
            .xmap(name -> Feature.valueOf(name.toUpperCase(java.util.Locale.ROOT)), Feature::key)
            .fieldOf("feature").xmap(FeatureCondition::new, FeatureCondition::feature);

    @Override
    public boolean test(IContext context) {
        return Settings.local(this.feature);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
