package com.neighborsbear.forgedtofit;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.neighborsbear.forgedtofit.combat.Combat;
import com.neighborsbear.forgedtofit.combat.Gauntlets;
import com.neighborsbear.forgedtofit.combat.Projectiles;
import com.neighborsbear.forgedtofit.combat.Shields;
import com.neighborsbear.forgedtofit.combat.Sheaths;
import com.neighborsbear.forgedtofit.spear.Oblige;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** Weapons that look like they were always there, and a gentler way to enchant. */
@Mod(ForgedToFit.ID)
public final class ForgedToFit {
    public static final String ID = "forgedtofit";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ForgedToFit(IEventBus bus, ModContainer container) {
        // STARTUP: the switches decide which recipes, enchantments and built-in packs load.
        container.registerConfig(ModConfig.Type.STARTUP, Settings.SPEC, ID + ".toml");
        ModContent.register(bus);
        bus.addListener(Network::register);
        bus.addListener(ForgedToFit::addPacks);
        bus.addListener((net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent event) -> event.register(ModContent.SHIELD_DOWNTIME));
        NeoForge.EVENT_BUS.addListener(Settings::onLogin);
        for (Class<?> each : new Class<?>[] {Combat.class, Gauntlets.class, Projectiles.class, Shields.class, Sheaths.class, Oblige.class, Enchants.class}) {
            NeoForge.EVENT_BUS.register(each);
        }
    }

    /** Changes to vanilla enchantments are packs of their own, because a skipped file would take the vanilla enchantment with it. */
    private static void addPacks(AddPackFindersEvent event) {
        if (Settings.local(Feature.CHANNELING_LEVELS)) {
            pack(event, "channeling_levels");
        }
        if (Settings.local(Feature.SPEARS) && com.neighborsbear.forgedtofit.spear.compat.SpearModMixinPlugin.selected() != null) {
            pack(event, "spears");
        }
    }

    private static void pack(AddPackFindersEvent event, String name) {
        event.addPackFinders(id("builtin/" + name), PackType.SERVER_DATA, Component.literal("Forged to Fit: " + name),
                PackSource.BUILT_IN, true, Pack.Position.TOP);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
