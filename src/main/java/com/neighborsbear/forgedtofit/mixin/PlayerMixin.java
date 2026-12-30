package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.damagesource.DamageSource;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.neighborsbear.forgedtofit.combat.Combat;
import com.neighborsbear.forgedtofit.combat.Shields;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Mixin(Player.class)
public abstract class PlayerMixin {
    /** Puts the hand that hits, or the gauntlet, in place of the main hand while vanilla attacks. */
    @WrapMethod(method = "attack")
    private void forgedtofit$attack(Entity target, Operation<Void> original) {
        Combat.attack((Player) (Object) this, target, () -> original.call(target));
    }

    /** Hammers of other mods smash like ours. */
    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getAttackDamageBonus(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F"))
    private float forgedtofit$smash(float bonus, @Local(argsOnly = true) Entity target, @Local DamageSource source) {
        return Combat.smashBonus(((Player) (Object) this).getWeaponItem(), target, source, bonus);
    }

    /** Better shields are back up sooner. */
    @ModifyConstant(method = "disableShield", constant = @Constant(intValue = 100))
    private int forgedtofit$disabledTicks(int ticks) {
        return Shields.disabledTicks(((Player) (Object) this).getUseItem(), ticks);
    }
}
