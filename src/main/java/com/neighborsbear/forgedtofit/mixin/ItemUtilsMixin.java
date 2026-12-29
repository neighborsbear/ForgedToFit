package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.forgedtofit.Enchants;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;

/** An endless bucket stays as it is: an empty one only takes the liquid away, a full one keeps it. */
@Mixin(ItemUtils.class)
public abstract class ItemUtilsMixin {
    @Inject(method = "createFilledResult(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void forgedtofit$keepBucket(ItemStack held, Player player, ItemStack filled, boolean creative, CallbackInfoReturnable<ItemStack> cir) {
        if (Enchants.isEndless(held)) {
            cir.setReturnValue(held);
        }
    }
}
