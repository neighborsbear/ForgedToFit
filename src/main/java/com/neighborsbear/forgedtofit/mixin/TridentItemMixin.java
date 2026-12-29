package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.neighborsbear.forgedtofit.spear.Oblige;
import com.neighborsbear.forgedtofit.spear.ServerPayloadHandler;
import com.neighborsbear.forgedtofit.spear.SpearRiptide;
import com.neighborsbear.forgedtofit.spear.ThrowRules;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;

/** The vanilla way to throw, for when no spear mod is there. */
@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
    /** Without sneaking in water or rain, a trident with Riptide is thrown like any other. */
    @ModifyExpressionValue(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getTridentSpinAttackStrength(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)F"))
    private float forgedtofit$riptideOnRelease(float strength, @Local Player player) {
        return SpearRiptide.allowed(player) ? strength : 0.0F;
    }

    @ModifyExpressionValue(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getTridentSpinAttackStrength(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)F"))
    private float forgedtofit$riptideOnUse(float strength, @Local(argsOnly = true) Player player) {
        return SpearRiptide.allowed(player) ? strength : 0.0F;
    }

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void forgedtofit$oblige(ItemStack stack, Level level, LivingEntity user, int remaining, CallbackInfo ci) {
        if (user instanceof Player player && Oblige.has(stack) && stack.getUseDuration(user) - remaining >= ThrowRules.MIN_THROW_CHARGE_TICKS) {
            if (SpearRiptide.strength(player, stack) > 0.0F) {
                Oblige.onRiptide(player, stack);
            } else {
                if (player instanceof ServerPlayer thrower && !ThrowRules.isLastDurability(stack)) {
                    ServerPayloadHandler.throwNow(thrower, thrower.getUsedItemHand(), stack);
                }
                ci.cancel();
            }
        }
    }
}
