package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.forgedtofit.Enchants;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;

@Mixin(BucketItem.class)
public abstract class BucketItemMixin {
    @Inject(method = "getEmptySuccessItem", at = @At("HEAD"), cancellable = true)
    private static void forgedtofit$keepFull(ItemStack bucket, Player player, CallbackInfoReturnable<ItemStack> cir) {
        if (Enchants.isEndless(bucket)) {
            cir.setReturnValue(bucket);
        }
    }
}
