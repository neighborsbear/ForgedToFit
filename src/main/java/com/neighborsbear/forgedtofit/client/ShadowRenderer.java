package com.neighborsbear.forgedtofit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.neighborsbear.forgedtofit.item.ShadowItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** The thrown spear itself, dark and see-through. */
final class ShadowRenderer implements IClientItemExtensions {
    private BlockEntityWithoutLevelRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (this.renderer == null) {
            Minecraft game = Minecraft.getInstance();
            this.renderer = new BlockEntityWithoutLevelRenderer(game.getBlockEntityRenderDispatcher(), game.getEntityModels()) {
                @Override
                public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
                    ShadowItem.Link link = ShadowItem.link(stack);
                    if (link != null) {
                        draw(link.spear(), context, pose, buffer, light, overlay);
                    }
                }
            };
        }
        return this.renderer;
    }

    private static void draw(ItemStack spear, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        ItemRenderer items = Minecraft.getInstance().getItemRenderer();
        BakedModel model = items.getModel(spear, null, null, 0);
        pose.pushPose();
        // The caller moved to the corner of the block already; the item starts from the middle again.
        pose.translate(0.5F, 0.5F, 0.5F);
        MultiBufferSource dark = type -> new Tinted(buffer.getBuffer(type.format() == RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS).format() && context == ItemDisplayContext.GUI
                ? RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS) : type));
        boolean left = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        items.render(spear, context, left, pose, dark, light, overlay, model);
        pose.popPose();
    }

    /** Everything nearly black, half see-through where the material allows it. */
    private record Tinted(VertexConsumer to) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.to.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.to.setColor(38, 44, 66, alpha * 170 / 255);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.to.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.to.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.to.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.to.setNormal(x, y, z);
            return this;
        }
    }
}
