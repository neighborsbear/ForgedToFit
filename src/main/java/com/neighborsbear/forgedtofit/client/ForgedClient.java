package com.neighborsbear.forgedtofit.client;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ForgedToFit;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.Settings;
import com.neighborsbear.forgedtofit.item.GunItem;
import com.neighborsbear.forgedtofit.item.SheathContents;
import com.neighborsbear.forgedtofit.item.TieredShieldItem;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** What the client needs to show it all. */
@Mod(value = ForgedToFit.ID, dist = Dist.CLIENT)
public final class ForgedClient {
    public ForgedClient(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener(ForgedClient::setup);
        bus.addListener(ForgedClient::renderers);
        bus.addListener(ForgedClient::layerDefinitions);
        bus.addListener(ForgedClient::layers);
        bus.addListener(ForgedClient::extensions);
        bus.addListener((RegisterClientTooltipComponentFactoriesEvent event) -> event.register(SheathContents.class, SheathTooltip::new));
        bus.addListener((RegisterItemDecorationsEvent event) -> event.register(ModContent.MUSKET.get(), GunShots::draw));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> Settings.forget());
        NeoForge.EVENT_BUS.register(Input.class);
        NeoForge.EVENT_BUS.register(Hands.class);
    }

    private static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item item : BuiltInRegistries.ITEM) {
                if (item instanceof TieredShieldItem) {
                    ItemProperties.register(item, ResourceLocation.withDefaultNamespace("blocking"),
                            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                }
            }
            Item bow = ModContent.SKY_BOW.get();
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) ->
                    entity == null || entity.getUseItem() != stack ? 0.0F : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, seed) ->
                    entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            Item crossbow = ModContent.BALLISTA.get();
            ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) ->
                    entity == null || CrossbowItem.isCharged(stack) ? 0.0F : (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / CrossbowItem.getChargeDuration(stack, entity));
            ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, seed) ->
                    entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
            ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("charged"), (stack, level, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
            ItemProperties.register(crossbow, ResourceLocation.withDefaultNamespace("firework"), (stack, level, entity, seed) ->
                    stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).contains(Items.FIREWORK_ROCKET) ? 1.0F : 0.0F);
        });
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModContent.THROWN_BLADE.get(), ThrownBladeRenderer::new);
        event.registerEntityRenderer(ModContent.BULLET.get(), BulletRenderer::new);
    }

    private static void layerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GauntletLayer.WIDE, () -> GauntletLayer.create(false));
        event.registerLayerDefinition(GauntletLayer.SLIM, () -> GauntletLayer.create(true));
    }

    private static void layers(EntityRenderersEvent.AddLayers event) {
        GauntletLayer.bake(event.getEntityModels());
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new GauntletLayer(renderer));
            }
        }
    }

    private static void extensions(RegisterClientExtensionsEvent event) {
        ShieldRenderer shields = new ShieldRenderer();
        ShadowRenderer shadows = new ShadowRenderer();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof TieredShieldItem) {
                event.registerItem(shields, item);
            }
        }
        event.registerItem(shadows, ModContent.SPEAR_SHADOW.get());
    }
}
