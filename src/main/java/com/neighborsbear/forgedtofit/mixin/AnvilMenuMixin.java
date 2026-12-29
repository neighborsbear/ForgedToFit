package com.neighborsbear.forgedtofit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.forgedtofit.Feature;

import net.minecraft.world.inventory.AnvilMenu;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    /** An item that has been on the anvil before costs no more than a new one. */
    @Inject(method = "calculateIncreasedRepairCost", at = @At("HEAD"), cancellable = true)
    private static void forgedtofit$sameCost(int cost, CallbackInfoReturnable<Integer> cir) {
        if (Feature.ANVIL_COST.on()) {
            cir.setReturnValue(0);
        }
    }

    /** No limit. A stack of several is still refused, as vanilla prices that at the limit itself. */
    @ModifyConstant(method = "createResult", constant = @Constant(intValue = 40))
    private int forgedtofit$noLimit(int limit) {
        return Feature.ANVIL_COST.on() ? Integer.MAX_VALUE : limit;
    }
}
