package com.neighborsbear.forgedtofit.client;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.neighborsbear.forgedtofit.ForgedToFit;
import com.neighborsbear.forgedtofit.combat.Gauntlets;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The gauntlets on a player's two arms. */
public class GauntletLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ModelLayerLocation WIDE = new ModelLayerLocation(ForgedToFit.id("gauntlets"), "main");
    static final ModelLayerLocation SLIM = new ModelLayerLocation(ForgedToFit.id("gauntlets_slim"), "main");
    private static ModelPart wide;
    private static ModelPart slim;

    public GauntletLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    /** A glove over the lower half of the arm and a wider cuff above it. The texture is 32 by 32, for both arms. */
    static LayerDefinition create(boolean thin) {
        MeshDefinition mesh = new MeshDefinition();
        for (boolean left : new boolean[] {false, true}) {
            float x = left ? -1.0F : thin ? -2.0F : -3.0F;
            float width = thin ? 3.0F : 4.0F;
            mesh.getRoot().addOrReplaceChild(left ? "left_arm" : "right_arm", CubeListBuilder.create().mirror(left)
                    .texOffs(0, 0).addBox(x, 6.0F, -2.0F, width, 4.0F, 4.0F, new CubeDeformation(0.4F))
                    .texOffs(0, 8).addBox(x, 4.0F, -2.0F, width, 2.0F, 4.0F, new CubeDeformation(0.7F))
                    .texOffs(16, 0).addBox(left ? x + width - 0.6F : x - 0.4F, 6.2F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.45F)),
                    PartPose.offset(left ? 5.0F : -5.0F, 2.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 32, 32);
    }

    static void bake(EntityModelSet models) {
        wide = models.bakeLayer(WIDE);
        slim = models.bakeLayer(SLIM);
    }

    private static ResourceLocation texture(ItemStack gauntlet) {
        ResourceLocation own = BuiltInRegistries.ITEM.getKey(gauntlet.getItem()).withPath(path -> "textures/entity/gauntlet/" + path + ".png");
        // A gauntlet of another mod may come without a picture for the arm.
        return Minecraft.getInstance().getResourceManager().getResource(own).isPresent() ? own : ForgedToFit.id("textures/entity/gauntlet/iron_gauntlet.png");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
            float partialTick, float age, float headYaw, float headPitch) {
        if (!player.isInvisible()) {
            renderArm(pose, buffer, light, player, this.getParentModel(), true);
            renderArm(pose, buffer, light, player, this.getParentModel(), false);
        }
    }

    public static void renderArm(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, boolean right) {
        ItemStack gauntlet = Gauntlets.visible(player);
        if (gauntlet.isEmpty() || wide == null) {
            return;
        }
        ModelPart arm = (player.getSkin().model() == PlayerSkin.Model.SLIM ? slim : wide).getChild(right ? "right_arm" : "left_arm");
        arm.copyFrom(right ? model.rightArm : model.leftArm);
        arm.render(pose, ItemRenderer.getArmorFoilBuffer(buffer, RenderType.armorCutoutNoCull(texture(gauntlet)), gauntlet.hasFoil()), light, OverlayTexture.NO_OVERLAY);
    }
}
