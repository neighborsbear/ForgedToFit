package com.neighborsbear.forgedtofit;

import com.neighborsbear.forgedtofit.api.Weapon;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.neighborsbear.forgedtofit.item.GunItem;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** The new enchantments, which items take which, and which go together. */
public final class Enchants {
    public static final ResourceKey<Enchantment> IMPACT = key("impact");
    public static final ResourceKey<Enchantment> BACKSTABBING = key("backstabbing");
    public static final ResourceKey<Enchantment> FARMERS_BACKSTABBING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("farmersdelight", "backstabbing"));
    public static final ResourceKey<Enchantment> FULL_CHARGE = key("full_charge");
    public static final ResourceKey<Enchantment> FROST = key("frost");
    public static final ResourceKey<Enchantment> FROST_ASPECT = key("frost_aspect");
    public static final ResourceKey<Enchantment> OBLIGE = key("oblige");

    private Enchants() {
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ForgedToFit.id(name));
    }

    /** Works where no registry is at hand, and while the enchantment is switched off or its mod is missing. */
    public static int level(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getTagEnchantments().entrySet()) {
            if (entry.getKey().is(enchantment)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    // ---- Which item takes what, besides what the tags say. By base class, so that items of other mods are in as well ----

    public static boolean alsoSupports(ItemStack stack, Holder<Enchantment> enchantment) {
        Item item = stack.getItem();
        boolean gun = item instanceof GunItem;
        boolean crossbow = !gun && (item instanceof CrossbowItem || stack.is(Tags.Items.TOOLS_CROSSBOW));
        boolean bow = item instanceof BowItem || stack.is(Tags.Items.TOOLS_BOW);
        if (enchantment.is(Enchantments.INFINITY)) {
            return bow || crossbow && Feature.RANGED_ENCHANTMENTS.on() || Feature.INFINITE_BUCKETS.on() && canBeEndless(stack);
        }
        if (enchantment.is(Enchantments.FLAME)) {
            return bow || crossbow && Feature.RANGED_ENCHANTMENTS.on();
        }
        if (enchantment.is(FROST)) {
            return bow || crossbow;
        }
        if (enchantment.is(Enchantments.KNOCKBACK)) {
            return stack.is(ModTags.PILLOWS);
        }
        if (enchantment.is(BACKSTABBING) || enchantment.is(FARMERS_BACKSTABBING)) {
            return Weapon.DAGGER.is(stack);
        }
        if (enchantment.is(FULL_CHARGE)) {
            return gun;
        }
        if (enchantment.is(IMPACT)) {
            return item instanceof MaceItem || stack.is(Tags.Items.TOOLS_MACE);
        }
        return enchantment.is(Enchantments.THORNS) && Feature.SHIELD_THORNS.on() && (item instanceof ShieldItem || stack.is(Tags.Items.TOOLS_SHIELD));
    }

    // ---- Which go together ----

    /** Null where vanilla's own answer stands. */
    public static Boolean compatible(Holder<Enchantment> one, Holder<Enchantment> other) {
        if (!Feature.COMBINE_ENCHANTMENTS.on() || !isKnown(one) || !isKnown(other)) {
            return null;
        }
        return !one.equals(other) && !both(one, other, ModTags.ONE_CREATURE) && !both(one, other, ModTags.ONE_ARROW_ELEMENT)
                && !both(one, other, ModTags.ONE_MELEE_ELEMENT) && !both(one, other, ModTags.ONE_RETURN) && !both(one, other, ModTags.ONE_SHARPNESS);
    }

    private static boolean both(Holder<Enchantment> one, Holder<Enchantment> other, TagKey<Enchantment> tag) {
        return one.is(tag) && other.is(tag);
    }

    /** Enchantments of other mods keep their own rules. */
    private static boolean isKnown(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(key -> key.location().getNamespace()).filter(name -> name.equals("minecraft") || name.equals(ForgedToFit.ID)).isPresent();
    }

    // ---- Endless buckets ----

    public static boolean canBeEndless(ItemStack stack) {
        Item item = stack.getItem();
        return !(item instanceof MobBucketItem) && (item instanceof BucketItem || item instanceof SolidBucketItem || item instanceof MilkBucketItem);
    }

    public static boolean isEndless(ItemStack stack) {
        return Feature.INFINITE_BUCKETS.on() && canBeEndless(stack) && level(stack, Enchantments.INFINITY) > 0;
    }

    /** What a furnace leaves of an endless lava bucket: an endless empty one. */
    public static ItemStack emptied(ItemStack stack) {
        return stack.transmuteCopy(Items.BUCKET, 1);
    }

    /** An endless water bucket would keep its water and lose the fish. */
    @SubscribeEvent
    static void onCatch(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Bucketable && isEndless(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    // ---- Effects used by the enchantment files ----

    /** Freezes as powder snow does, for a time. */
    public record Freeze(LevelBasedValue seconds) implements EnchantmentEntityEffect {
        public static final MapCodec<Freeze> CODEC = LevelBasedValue.CODEC.fieldOf("seconds").xmap(Freeze::new, Freeze::seconds);

        @Override
        public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
            if (entity instanceof LivingEntity living && living.canFreeze() && !living.isOnFire()) {
                living.addEffect(new MobEffectInstance(ModContent.FREEZING, (int) (this.seconds.calculate(enchantmentLevel) * 20.0F)), item.owner());
            }
        }

        @Override
        public MapCodec<Freeze> codec() {
            return CODEC;
        }
    }

    /** Vanilla's lightning, stronger if the level says so. */
    public record Lightning(LevelBasedValue damage) implements EnchantmentEntityEffect {
        public static final MapCodec<Lightning> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                LevelBasedValue.CODEC.fieldOf("damage").forGetter(Lightning::damage)).apply(i, Lightning::new));

        @Override
        public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
            BlockPos pos = BlockPos.containing(origin);
            if (!Level.isInSpawnableBounds(pos)) {
                return;
            }
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.spawn(level, pos, MobSpawnType.TRIGGERED);
            if (bolt != null) {
                if (item.owner() instanceof ServerPlayer player) {
                    bolt.setCause(player);
                }
                // The first three levels are about the weather; only levels beyond them, given with commands, hit harder.
                bolt.setDamage(this.damage.calculate(Math.max(1, enchantmentLevel - 2)));
                bolt.moveTo(origin.x, origin.y, origin.z, bolt.getYRot(), bolt.getXRot());
            }
        }

        @Override
        public MapCodec<Lightning> codec() {
            return CODEC;
        }
    }
}
