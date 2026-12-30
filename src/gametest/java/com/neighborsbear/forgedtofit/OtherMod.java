package com.neighborsbear.forgedtofit;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Items of a mod that is not this one, made for the game tests, and the data pack that tags them. */
@EventBusSubscriber(modid = ForgedToFit.ID, bus = EventBusSubscriber.Bus.MOD)
public final class OtherMod {
    private static final String NAMESPACE = "othermod";

    private OtherMod() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }

    private static SwordItem sword() {
        return new SwordItem(Tiers.IRON, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.0F)));
    }

    @SubscribeEvent
    static void onRegister(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> {
            for (String name : new String[] {"moon_scythe", "moon_dagger", "moon_rapier", "kept_scythe", "war_hammer", "untagged_hammer", "fists", "pole", "cushion"}) {
                helper.register(id(name), sword());
            }
            helper.register(id("use_dagger"), new SwordItem(Tiers.IRON, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.0F))) {
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    return InteractionResultHolder.pass(player.getItemInHand(hand));
                }
            });
            helper.register(id("round_shield"), new ShieldItem(new Item.Properties().durability(100)));
        });
    }

    @SubscribeEvent
    static void onPacks(AddPackFindersEvent event) {
        event.addPackFinders(ForgedToFit.id("testpack/othermod"), PackType.SERVER_DATA, Component.literal("other mod"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
