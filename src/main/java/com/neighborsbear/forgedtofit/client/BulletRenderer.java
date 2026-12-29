package com.neighborsbear.forgedtofit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.neighborsbear.forgedtofit.ForgedToFit;
import com.neighborsbear.forgedtofit.combat.Bullet;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** A small ball. */
final class BulletRenderer extends EntityRenderer<Bullet> {
    private static final ResourceLocation TEXTURE = ForgedToFit.id("textures/entity/bullet.png");

    BulletRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Bullet bullet, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        if (bullet.tickCount < 1) {
            return;
        }
        pose.pushPose();
        pose.translate(0.0F, 0.1F, 0.0F);
        pose.scale(0.16F, 0.16F, 0.16F);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        PoseStack.Pose last = pose.last();
        for (int i = 0; i < 4; i++) {
            float x = i == 1 || i == 2 ? 0.5F : -0.5F;
            float y = i > 1 ? 0.5F : -0.5F;
            consumer.addVertex(last, x, y, 0.0F).setColor(-1).setUv(x + 0.5F, 0.5F - y).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, 0.0F, 1.0F, 0.0F);
        }
        pose.popPose();
        super.render(bullet, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Bullet bullet) {
        return TEXTURE;
    }
}
