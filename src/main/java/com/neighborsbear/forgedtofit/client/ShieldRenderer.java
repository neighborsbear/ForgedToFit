package com.neighborsbear.forgedtofit.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.neighborsbear.forgedtofit.ForgedToFit;
import com.neighborsbear.forgedtofit.item.TieredShieldItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** The vanilla shield in other materials, banners included. */
final class ShieldRenderer implements IClientItemExtensions {
    private final Map<String, Material> materials = new HashMap<>();
    private Renderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (this.renderer == null) {
            this.renderer = new Renderer();
        }
        return this.renderer;
    }

    private Material material(String name) {
        return this.materials.computeIfAbsent(name, key -> new Material(Sheets.SHIELD_SHEET, ForgedToFit.id("entity/shield/" + key)));
    }

    private final class Renderer extends BlockEntityWithoutLevelRenderer {
        private final ShieldModel model;

        Renderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            this.model = new ShieldModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.SHIELD));
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            if (!(stack.getItem() instanceof TieredShieldItem shield)) {
                return;
            }
            BannerPatternLayers patterns = stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
            DyeColor color = stack.get(DataComponents.BASE_COLOR);
            boolean banner = !patterns.layers().isEmpty() || color != null;
            Material material = ShieldRenderer.this.material(shield.material() + (banner ? "_base" : ""));
            pose.pushPose();
            pose.scale(1.0F, -1.0F, -1.0F);
            VertexConsumer consumer = material.sprite().wrap(ItemRenderer.getFoilBufferDirect(buffer, this.model.renderType(material.atlasLocation()), true, stack.hasFoil()));
            this.model.handle().render(pose, consumer, light, overlay);
            if (banner) {
                BannerRenderer.renderPatterns(pose, buffer, light, overlay, this.model.plate(), material, false, Objects.requireNonNullElse(color, DyeColor.WHITE), patterns, stack.hasFoil());
            } else {
                this.model.plate().render(pose, consumer, light, overlay);
            }
            pose.popPose();
        }
    }
}
