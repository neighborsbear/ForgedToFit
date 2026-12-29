package com.neighborsbear.forgedtofit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.neighborsbear.forgedtofit.combat.ThrownBlade;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/** Turns over in the air and sticks where it lands, point first. */
final class ThrownBladeRenderer extends EntityRenderer<ThrownBlade> {
    private final ItemRenderer items;

    ThrownBladeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(ThrownBlade blade, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, blade.yRotO, blade.getYRot()) - 90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, blade.xRotO, blade.getXRot())));
        // The point of an item icon looks up and to the right.
        pose.mulPose(Axis.ZP.rotationDegrees(blade.isStuck() ? -45.0F : -45.0F - (blade.tickCount + partialTick) * 48.0F));
        if (blade.isStuck()) {
            pose.translate(-0.15F, -0.15F, 0.0F);
        }
        pose.scale(0.8F, 0.8F, 0.8F);
        this.items.renderStatic(blade.getItem(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffer, blade.level(), blade.getId());
        pose.popPose();
        super.render(blade, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownBlade blade) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
