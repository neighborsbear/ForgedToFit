package com.neighborsbear.forgedtofit;

import net.neoforged.neoforge.registries.datamaps.DataMapType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.neighborsbear.forgedtofit.combat.Bullet;
import com.neighborsbear.forgedtofit.combat.FreezingEffect;
import com.neighborsbear.forgedtofit.combat.ThrownBlade;
import com.neighborsbear.forgedtofit.item.*;
import com.neighborsbear.forgedtofit.spear.ObligeState;
import com.neighborsbear.forgedtofit.spear.ThrownSpear;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything that is registered. */
public final class ModContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ForgedToFit.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ForgedToFit.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ForgedToFit.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ForgedToFit.ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ForgedToFit.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ForgedToFit.ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ForgedToFit.ID);
    private static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_EFFECTS = DeferredRegister.create(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, ForgedToFit.ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ForgedToFit.ID);
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ForgedToFit.ID);
    private static final DeferredRegister<MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier>> LOOT = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ForgedToFit.ID);

    /** Items in the order of the creative tab, with the switch each belongs to. */
    private static final List<Map.Entry<Feature, DeferredItem<? extends Item>>> SHOWN = new ArrayList<>();

    // Data components
    public static final Supplier<DataComponentType<SheathContents>> SHEATH_CONTENTS = COMPONENTS.registerComponentType("sheath_contents",
            b -> b.persistent(SheathContents.CODEC).networkSynchronized(SheathContents.STREAM_CODEC).cacheEncoding());
    /** On the shadow of a thrown spear: the spear it stands for. */
    public static final Supplier<DataComponentType<ShadowItem.Link>> SHADOW_LINK = COMPONENTS.registerComponentType("shadow_link",
            b -> b.persistent(ShadowItem.Link.CODEC).networkSynchronized(ShadowItem.Link.STREAM_CODEC).cacheEncoding());

    // Weapons by tier
    public static final Map<Tiers, DeferredItem<DaggerItem>> DAGGERS = tiers("dagger", Feature.DAGGER, Tiers.values(),
            (tier, p) -> new DaggerItem(tier, p.attributes(SwordItem.createAttributes(tier, 1, -2.0F))));
    public static final DeferredItem<SheathItem> SHEATH = item("dagger_sheath", Feature.DAGGER, p -> new SheathItem(p.stacksTo(1)));
    public static final Map<Tiers, DeferredItem<GauntletItem>> GAUNTLETS = tiers("gauntlet", Feature.GAUNTLET, metals(),
            (tier, p) -> new GauntletItem(tier, p.attributes(GauntletItem.attributes(tier))));
    public static final Map<Tiers, DeferredItem<RapierItem>> RAPIERS = tiers("rapier", Feature.RAPIER, metals(),
            (tier, p) -> new RapierItem(tier, p.attributes(SwordItem.createAttributes(tier, 1, -2.4F))));
    public static final Map<Tiers, DeferredItem<ScytheItem>> SCYTHES = tiers("scythe", Feature.SCYTHE, Tiers.values(),
            (tier, p) -> new ScytheItem(tier, p.attributes(SwordItem.createAttributes(tier, 4, -3.0F))));
    public static final Map<Tiers, DeferredItem<HammerItem>> HAMMERS = tiers("hammer", Feature.HAMMER, Tiers.values(),
            (tier, p) -> new HammerItem(tier, p.attributes(SwordItem.createAttributes(tier, 0, -3.4F))));
    public static final DeferredItem<StaffItem> STAFF = item("staff", Feature.STAFF, p -> new StaffItem(p.durability(250).attributes(StaffItem.attributes(4))));
    public static final DeferredItem<PillowItem> PILLOW = item("pillow", Feature.PILLOW, p -> new PillowItem(p.durability(128).attributes(PillowItem.attributes())));

    public static final DeferredItem<TieredShieldItem> WOODEN_SHIELD = shield("wooden", 150, 100, 15);
    public static final DeferredItem<TieredShieldItem> GOLDEN_SHIELD = shield("golden", 120, 100, 22);
    public static final DeferredItem<TieredShieldItem> COPPER_SHIELD = shield("copper", 250, 100, 12);
    public static final DeferredItem<TieredShieldItem> DIAMOND_SHIELD = shield("diamond", 700, 80, 10);
    public static final DeferredItem<TieredShieldItem> NETHERITE_SHIELD = shield("netherite", 900, 60, 15);

    public static final DeferredItem<GunItem> MUSKET = item("musket", Feature.GUN, p -> new GunItem(p.durability(465)));
    public static final DeferredItem<Item> CARTRIDGE = item("paper_cartridge", Feature.GUN, Item::new);

    // Found, never made
    public static final DeferredItem<SwordItem> HOLY_SWORD = found("holy_sword", 250,
            p -> new SwordItem(new FoundTier(Tiers.NETHERITE, 250), p.attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.4F))));
    public static final DeferredItem<FoundRanged.Bow> SKY_BOW = found("sky_bow", 250, FoundRanged.Bow::new);
    public static final DeferredItem<FoundRanged.Crossbow> BALLISTA = found("ballista", 250, FoundRanged.Crossbow::new);
    public static final DeferredItem<ScytheItem> REAPER = found("reaper", 250,
            p -> new ScytheItem(new FoundTier(Tiers.NETHERITE, 250), p.attributes(SwordItem.createAttributes(Tiers.NETHERITE, 6, -3.0F))));
    public static final DeferredItem<StaffItem> ADAMANT_STAFF = found("adamant_staff", 250, p -> new StaffItem(p.attributes(StaffItem.attributes(7))));
    public static final DeferredItem<TieredShieldItem> WARDING_SHIELD = found("warding_shield", 500, p -> new TieredShieldItem(p, "warding", 20, 15));

    /** Stands in for a thrown spear with Oblige. Not in the creative tab. */
    public static final DeferredItem<ShadowItem> SPEAR_SHADOW = ITEMS.registerItem("spear_shadow", ShadowItem::new, new Item.Properties().stacksTo(1));

    // Entities
    public static final Supplier<EntityType<ThrownSpear>> THROWN_SPEAR = ENTITIES.register("thrown_spear",
            () -> EntityType.Builder.<ThrownSpear>of(ThrownSpear::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("thrown_spear"));
    public static final Supplier<EntityType<ThrownBlade>> THROWN_BLADE = ENTITIES.register("thrown_blade",
            () -> EntityType.Builder.<ThrownBlade>of(ThrownBlade::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(4).updateInterval(20).build("thrown_blade"));
    public static final Supplier<EntityType<Bullet>> BULLET = ENTITIES.register("bullet",
            () -> EntityType.Builder.<Bullet>of(Bullet::new, MobCategory.MISC).sized(0.2F, 0.2F).clientTrackingRange(6).updateInterval(20).build("bullet"));

    // Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN_SHOOT = sound("item.musket.shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN_LOAD = sound("item.musket.load");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN_LOADED = sound("item.musket.loaded");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN_CLICK = sound("item.musket.click");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADE_THROW = sound("item.dagger.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADE_HIT = sound("item.dagger.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BACKSTAB = sound("item.dagger.backstab");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUARD = sound("item.gauntlet.guard");
    public static final DeferredHolder<SoundEvent, SoundEvent> STAFF_SPIN = sound("item.staff.spin");
    public static final DeferredHolder<SoundEvent, SoundEvent> PILLOW_HIT = sound("item.pillow.hit");

    public static final DeferredHolder<MobEffect, FreezingEffect> FREEZING = EFFECTS.register("freezing", FreezingEffect::new);

    public static final Supplier<RecipeSerializer<ShieldPatternRecipe>> SHIELD_PATTERN = RECIPES.register("shield_pattern",
            () -> new SimpleCraftingRecipeSerializer<>(ShieldPatternRecipe::new));

    // Attachments
    /** Spears of this player that fly back when they are loaded again: they were given back already. */
    public static final Supplier<AttachmentType<ObligeState>> OBLIGE = ATTACHMENTS.register("oblige", () -> AttachmentType.builder(ObligeState::new).build());
    public static final Supplier<AttachmentType<List<java.util.UUID>>> RETURNED_SPEARS = ATTACHMENTS.register("returned_spears",
            () -> AttachmentType.<List<java.util.UUID>>builder(() -> new ArrayList<>()).serialize(UUIDUtil.CODEC.listOf().xmap(ArrayList::new, l -> l), l -> !l.isEmpty()).build());

    static {
        ENCHANTMENT_EFFECTS.register("freeze", () -> Enchants.Freeze.CODEC);
        ENCHANTMENT_EFFECTS.register("lightning", () -> Enchants.Lightning.CODEC);
        CONDITIONS.register("feature", () -> FeatureCondition.CODEC);
        LOOT.register("add_item", () -> AddItemModifier.CODEC);
        TABS.register("weapons", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.forgedtofit"))
                .icon(() -> new ItemStack(RAPIERS.get(Tiers.IRON).get()))
                .displayItems((parameters, output) -> SHOWN.stream().filter(e -> e.getKey().on()).forEach(e -> output.accept(e.getValue().get())))
                .build());
    }

    /** For shields of other mods: how many seconds they are down after an axe. */
    public static final DataMapType<Item, Float> SHIELD_DOWNTIME = DataMapType.builder(ForgedToFit.id("shield_downtime"), Registries.ITEM, Codec.floatRange(0.0F, 60.0F)).build();

    private ModContent() {
    }

    static void register(IEventBus bus) {
        for (DeferredRegister<?> register : List.of(COMPONENTS, ITEMS, ENTITIES, SOUNDS, EFFECTS, TABS, RECIPES, ENCHANTMENT_EFFECTS, ATTACHMENTS, CONDITIONS, LOOT)) {
            register.register(bus);
        }
    }

    public static List<Item> items(Feature feature) {
        return SHOWN.stream().filter(e -> e.getKey() == feature).<Item>map(e -> e.getValue().get()).toList();
    }

    private static Tiers[] metals() {
        return new Tiers[] {Tiers.IRON, Tiers.GOLD, Tiers.DIAMOND, Tiers.NETHERITE};
    }

    private interface Maker<T> {
        T make(Tier tier, Item.Properties properties);
    }

    private static <T extends Item> Map<Tiers, DeferredItem<T>> tiers(String kind, Feature feature, Tiers[] tiers, Maker<T> maker) {
        Map<Tiers, DeferredItem<T>> map = new EnumMap<>(Tiers.class);
        for (Tiers tier : new Tiers[] {Tiers.WOOD, Tiers.STONE, Tiers.IRON, Tiers.GOLD, Tiers.DIAMOND, Tiers.NETHERITE}) {
            if (List.of(tiers).contains(tier)) {
                String prefix = switch (tier) {
                    case WOOD -> "wooden";
                    case GOLD -> "golden";
                    default -> tier.name().toLowerCase(java.util.Locale.ROOT);
                };
                map.put(tier, item(prefix + "_" + kind, feature, p -> maker.make(tier, tier == Tiers.NETHERITE ? p.fireResistant() : p)));
            }
        }
        return map;
    }

    private static <T extends Item> DeferredItem<T> item(String name, Feature feature, java.util.function.Function<Item.Properties, T> maker) {
        DeferredItem<T> item = ITEMS.registerItem(name, maker);
        SHOWN.add(Map.entry(feature, item));
        return item;
    }

    private static <T extends Item> DeferredItem<T> found(String name, int durability, java.util.function.Function<Item.Properties, T> maker) {
        return item(name, Feature.HIDDEN_WEAPONS, p -> maker.apply(p.durability(durability).rarity(Rarity.EPIC)));
    }

    private static DeferredItem<TieredShieldItem> shield(String name, int durability, int disabledTicks, int enchantability) {
        return item(name + "_shield", Feature.SHIELDS, p -> new TieredShieldItem(
                (name.equals("netherite") ? p.fireResistant() : p).durability(durability), name, disabledTicks, enchantability));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ForgedToFit.id(name)));
    }
}
