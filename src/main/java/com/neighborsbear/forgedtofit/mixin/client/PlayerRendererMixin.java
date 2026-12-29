package com.neighborsbear.forgedtofit.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.neighborsbear.forgedtofit.client.GauntletLayer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

/** Gauntlets on the arms seen in first person. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void forgedtofit$gauntlet(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player, ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        PlayerRenderer self = (PlayerRenderer) (Object) this;
        GauntletLayer.renderArm(poseStack, buffer, light, player, self.getModel(), arm == self.getModel().rightArm);
    }
}
