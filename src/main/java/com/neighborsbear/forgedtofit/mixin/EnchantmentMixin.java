package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.forgedtofit.Enchants;

import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
    @Inject(method = "areCompatible", at = @At("HEAD"), cancellable = true)
    private static void forgedtofit$compatible(Holder<Enchantment> one, Holder<Enchantment> other, CallbackInfoReturnable<Boolean> cir) {
        Boolean answer = Enchants.compatible(one, other);
        if (answer != null) {
            cir.setReturnValue(answer);
        }
    }
}
