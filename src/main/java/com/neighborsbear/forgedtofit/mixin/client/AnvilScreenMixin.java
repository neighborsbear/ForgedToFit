package com.neighborsbear.forgedtofit.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.neighborsbear.forgedtofit.Feature;

import net.minecraft.client.gui.screens.inventory.AnvilScreen;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin {
    @ModifyConstant(method = "renderLabels", constant = @Constant(intValue = 40))
    private int forgedtofit$noLimit(int limit) {
        return Feature.ANVIL_COST.on() ? Integer.MAX_VALUE : limit;
    }
}
