package com.neighborsbear.forgedtofit.combat;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** As if standing in powder snow: slower and slower, then hurt. Leather and fire keep it off, and what cannot freeze does not. */
public class FreezingEffect extends MobEffect {
    /** Vanilla thaws two ticks each tick outside of the snow, so this leaves one more. */
    private static final int PER_TICK = 3;

    public FreezingEffect() {
        super(MobEffectCategory.HARMFUL, 0xA9D8F5);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity.canFreeze() && !entity.isOnFire()) {
            entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 2, entity.getTicksFrozen() + PER_TICK));
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
