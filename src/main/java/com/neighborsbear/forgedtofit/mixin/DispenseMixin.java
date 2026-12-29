package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.forgedtofit.Enchants;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;

/** Endless buckets are endless in dispensers too. */
@Mixin(DefaultDispenseItemBehavior.class)
public abstract class DispenseMixin {
    @Inject(method = "consumeWithRemainder", at = @At("HEAD"), cancellable = true)
    private void forgedtofit$keepBucket(BlockSource source, ItemStack stack, ItemStack remainder, CallbackInfoReturnable<ItemStack> cir) {
        if (Enchants.isEndless(stack)) {
            cir.setReturnValue(stack);
        }
    }
}
