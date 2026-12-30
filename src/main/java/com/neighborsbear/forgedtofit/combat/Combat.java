package com.neighborsbear.forgedtofit.combat;

import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import com.neighborsbear.forgedtofit.item.HammerItem;
import com.neighborsbear.forgedtofit.api.Weapon;
import java.util.Comparator;
import java.util.List;

import com.neighborsbear.forgedtofit.Enchants;
import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ForgedToFit;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;
import com.neighborsbear.forgedtofit.item.DaggerItem;
import com.neighborsbear.forgedtofit.item.FastWeapon;
import com.neighborsbear.forgedtofit.item.PillowItem;
import com.neighborsbear.forgedtofit.item.RapierItem;
import com.neighborsbear.forgedtofit.item.ScytheItem;
import com.neighborsbear.forgedtofit.item.ShortReach;
import com.neighborsbear.forgedtofit.spear.ThrowDamage;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What happens when the new weapons hit. */
public final class Combat {
    private static final AttributeModifier DUAL_SPEED = new AttributeModifier(ForgedToFit.id("dual_daggers"), 1.0, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier.Operation ADD = AttributeModifier.Operation.ADD_VALUE;
    private static final float DUAL_DAMAGE = 5.0F / 6.0F;
    private static final int DUAL_HURT_PAUSE = 6;
    private static final int GAUNTLET_HURT_PAUSE = 4;
    /** Nobody is hurt again while more than this is left on the clock. */
    private static final int HURT_THRESHOLD = 10;
    private static boolean harvesting;

    private Combat() {
    }

    // ---- Reach ----

    /** How far this weapon hits, or 3 for all that are not special. */
    public static double reachOf(ItemStack weapon) {
        if (weapon.getItem() instanceof ShortReach shorter) {
            return shorter.attackReach();
        }
        return Feature.KNIVES.on() && weapon.is(ModTags.KNIVES) ? 2.0 : ShortReach.USUAL;
    }

    /** The weapon a left click uses: what is in the main hand, or the gauntlet worn on the bare hand. */
    public static ItemStack weapon(Player player) {
        ItemStack held = player.getMainHandItem();
        return held.isEmpty() ? Gauntlets.worn(player) : held;
    }

    public static boolean inReach(Player player, Entity target, double slack) {
        double shorter = ShortReach.USUAL - reachOf(weapon(player));
        return shorter <= 0.0 || player.isAutoSpinAttack()
                || target.getBoundingBox().distanceToSqr(player.getEyePosition()) <= Mth.square(player.entityInteractionRange() - shorter + slack);
    }

    @SubscribeEvent
    static void onAttack(AttackEntityEvent event) {
        // The client checked it exactly; the server allows for movement, as vanilla does.
        if (Gauntlets.isGuarding(event.getEntity()) || !inReach(event.getEntity(), event.getTarget(), 1.0)) {
            event.setCanceled(true);
        }
    }

    // ---- Two daggers ----

    public static boolean isDual(Player player) {
        return Weapon.DAGGER.is(player.getMainHandItem()) && Weapon.DAGGER.is(player.getOffhandItem());
    }

    @SubscribeEvent
    static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        Player player = event.getEntity();
        setModifier(player.getAttribute(Attributes.ATTACK_SPEED), DUAL_SPEED, isDual(player));
        ItemStack gauntlet = player.getMainHandItem().isEmpty() ? Gauntlets.worn(player) : ItemStack.EMPTY;
        setModifier(player.getAttribute(Attributes.ATTACK_DAMAGE),
                new AttributeModifier(ForgedToFit.id("worn_gauntlet"), gauntlet.isEmpty() ? 0.0 : ThrowDamage.added(gauntlet), ADD), !gauntlet.isEmpty());
    }

    private static void setModifier(AttributeInstance attribute, AttributeModifier modifier, boolean on) {
        AttributeModifier now = attribute.getModifier(modifier.id());
        if (on ? !modifier.equals(now) : now != null) {
            attribute.removeModifier(modifier.id());
            if (on) {
                attribute.addTransientModifier(modifier);
            }
        }
    }

    // ---- The attack itself, around the vanilla one ----

    public static void attack(Player player, Entity target, Runnable vanilla) {
        if (player.isAutoSpinAttack() || player.isSpectator()) {
            vanilla.run();
            return;
        }
        if (Weapon.PILLOW.is(player.getMainHandItem())) {
            hitWithPillow(player, target);
            return;
        }
        boolean otherHand = isDual(player) && Gauntlets.strikesWithOffhand(player);
        ItemStack worn = player.getMainHandItem().isEmpty() ? Gauntlets.worn(player) : ItemStack.EMPTY;
        if (!otherHand && worn.isEmpty()) {
            swing(player, target, vanilla);
            return;
        }
        // Vanilla asks the main hand for everything: enchantments, wear, loot. So the weapon that hits is there while it does.
        Inventory inventory = player.getInventory();
        ItemStack main = player.getMainHandItem();
        ItemStack weapon = otherHand ? player.getOffhandItem() : worn;
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeModifier difference = new AttributeModifier(ForgedToFit.id("other_hand"), otherHand ? ThrowDamage.added(weapon) - ThrowDamage.added(main) : 0.0, ADD);
        int slot = inventory.selected;
        inventory.items.set(slot, weapon);
        if (otherHand) {
            inventory.offhand.set(0, main);
            damage.addTransientModifier(difference);
        }
        try {
            swing(player, target, vanilla);
        } finally {
            // A gauntlet that broke is empty in its own slot too, as it is the same stack.
            ItemStack after = inventory.items.get(slot);
            inventory.items.set(slot, main);
            if (otherHand) {
                inventory.offhand.set(0, after);
                damage.removeModifier(difference.id());
            }
        }
    }

    private static void swing(Player player, Entity target, Runnable vanilla) {
        ItemStack weapon = player.getMainHandItem();
        if (Weapon.SCYTHE.is(weapon) && player.level() instanceof ServerLevel level && target instanceof LivingEntity primary
                && player.getAttackStrengthScale(0.5F) > 0.9F) {
            reap(player, level, weapon, primary, vanilla);
        } else {
            boolean smash = isForeignHammer(weapon) && MaceItem.canSmashAttack(player);
            vanilla.run();
            if (smash && target instanceof LivingEntity living && living.getLastHurtByMob() == player && living.hurtTime == living.hurtDuration) {
                Items.MACE.hurtEnemy(weapon, living, player);
                player.resetFallDistance();
            }
        }
    }

    /** A hammer of another mod that is no mace. Ours and any other mace smash by themselves. */
    private static boolean isForeignHammer(ItemStack weapon) {
        return Weapon.HAMMER.is(weapon) && !(weapon.getItem() instanceof MaceItem);
    }

    /** What the fall adds to a hit with such a hammer. */
    public static float smashBonus(ItemStack weapon, Entity target, DamageSource source, float vanilla) {
        if (!isForeignHammer(weapon)) {
            return vanilla;
        }
        float share = weapon.getItem() instanceof TieredItem tiered ? HammerItem.smashShare(tiered.getTier()) : 0.4F;
        return vanilla + Items.MACE.getAttackDamageBonus(target, 0.0F, source) * share;
    }

    /** Everyone in front, nearest first. A shield that blocks ends the swing. */
    private static void reap(Player player, ServerLevel level, ItemStack weapon, LivingEntity primary, Runnable vanilla) {
        double reach = player.entityInteractionRange();
        Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach), other -> other == primary
                || other != player && other.isAlive() && !other.isSpectator() && !player.isAlliedTo(other)
                && !(other instanceof ArmorStand stand && stand.isMarker())
                && !(other instanceof TamableAnimal pet && player.getUUID().equals(pet.getOwnerUUID()))
                && other.getBoundingBox().distanceToSqr(player.getEyePosition()) <= reach * reach
                && other.position().subtract(player.position()).multiply(1, 0, 1).normalize().dot(look) > 0.35
                && player.hasLineOfSight(other));
        targets.sort(Comparator.comparingDouble(player::distanceToSqr));
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        DamageSource source = player.damageSources().playerAttack(player);
        boolean hitPrimary = false;
        for (LivingEntity each : targets) {
            Shields.blockedNow = false;
            if (each == primary) {
                hitPrimary = true;
                vanilla.run();
            } else if (CommonHooks.onPlayerAttackTarget(player, each) && each.hurt(source, EnchantmentHelper.modifyDamage(level, weapon, each, source, damage))) {
                float knockback = EnchantmentHelper.modifyKnockback(level, weapon, each, source, (float) player.getAttributeValue(Attributes.ATTACK_KNOCKBACK));
                if (knockback > 0.0F) {
                    each.knockback(knockback * 0.5F, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
                }
                EnchantmentHelper.doPostAttackEffects(level, each, source);
            }
            if (Shields.blockedNow) {
                break;
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(), 1.0F, 0.8F);
        player.sweepAttack();
        if (!hitPrimary) {
            player.resetAttackStrengthTicker();
        }
    }

    private static void hitWithPillow(Player player, Entity target) {
        if (!CommonHooks.onPlayerAttackTarget(player, target)) {
            return;
        }
        float strength = player.getAttackStrengthScale(0.5F);
        player.resetAttackStrengthTicker();
        if (!(target instanceof LivingEntity living) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack pillow = player.getMainHandItem();
        level.playSound(null, target.getX(), target.getY(), target.getZ(), ModContent.PILLOW_HIT.get(), SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.3F);
        if (living instanceof ServerPlayer sleeper && sleeper.isSleeping()) {
            sleeper.stopSleepInBed(false, true);
        } else if (living.isSleeping()) {
            living.stopSleeping();
        }
        float knockback = EnchantmentHelper.modifyKnockback(level, pillow, living, player.damageSources().playerAttack(player), 1.0F);
        living.knockback(knockback * 0.4F * strength, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
        living.hurtMarked = true;
        if (living instanceof Animal animal) {
            flee(animal, player);
        }
        pillow.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    /** Startled, not angry: it was never hurt, so nothing remembers who did it. */
    private static void flee(PathfinderMob mob, Player from) {
        Vec3 away = DefaultRandomPos.getPosAway(mob, 14, 6, from.position());
        if (away != null) {
            mob.getNavigation().moveTo(away.x, away.y, away.z, 1.6);
        }
    }

    // ---- Damage ----

    @SubscribeEvent(priority = EventPriority.HIGH)
    static void onDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        LivingEntity target = event.getEntity();
        Gauntlets.guard(event);
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || source.getEntity() != attacker
                || !source.is(DamageTypes.PLAYER_ATTACK) && !source.is(DamageTypes.MOB_ATTACK)
                || attacker instanceof Player spinning && spinning.isAutoSpinAttack()) {
            return;
        }
        ItemStack weapon = attacker.getWeaponItem();
        if ((Weapon.DAGGER.is(weapon) || Feature.DAGGER.on() && weapon.is(ModTags.KNIVES)) && isBehind(target, source.getSourcePosition())) {
            float times = backstab(weapon);
            if (times > 1.0F) {
                event.setAmount(event.getAmount() * times);
                target.level().playSound(null, target.getX(), target.getY(), target.getZ(), ModContent.BACKSTAB.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
        if (attacker instanceof Player player && isDual(player)) {
            event.setAmount(event.getAmount() * DUAL_DAMAGE);
            event.setInvulnerabilityTicks(HURT_THRESHOLD + DUAL_HURT_PAUSE);
        } else if (weapon.getItem() instanceof FastWeapon fast) {
            event.setInvulnerabilityTicks(HURT_THRESHOLD + fast.hurtPause());
        } else if (Weapon.GAUNTLET.is(weapon)) {
            event.setInvulnerabilityTicks(HURT_THRESHOLD + GAUNTLET_HURT_PAUSE);
        }
        if (Weapon.RAPIER.is(weapon)) {
            float ignored = weapon.getItem() instanceof RapierItem rapier ? rapier.ignoredArmor(target.getArmorValue()) : RapierItem.usualShare(target.getArmorValue());
            event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> reduction * (1.0F - ignored));
        }
    }

    /** Every dagger hits 1.2 times as hard from behind, with the enchantment 1.4, 1.6 and 1.8. Farmer's Delight counts its own enchantment itself. */
    private static float backstab(ItemStack weapon) {
        int level = Enchants.level(weapon, Enchants.BACKSTABBING);
        if (level > 0) {
            return 1.2F + 0.2F * level;
        }
        return Weapon.DAGGER.is(weapon) && Enchants.level(weapon, Enchants.FARMERS_BACKSTABBING) == 0 ? 1.2F : 1.0F;
    }

    /** Behind as Farmer's Delight counts it: 120 degrees at the back. */
    public static boolean isBehind(LivingEntity target, Vec3 from) {
        if (from == null) {
            return false;
        }
        Vec3 direction = from.subtract(target.position()).normalize();
        return new Vec3(direction.x, 0, direction.z).dot(target.getViewVector(1.0F)) < -0.5;
    }

    // ---- Scythes on fields ----

    @SubscribeEvent
    static void onBreak(BlockEvent.BreakEvent event) {
        if (harvesting || !(event.getPlayer() instanceof ServerPlayer player)
                || !Weapon.SCYTHE.is(player.getMainHandItem()) || !cuts(event.getState())) {
            return;
        }
        ItemStack scythe = player.getMainHandItem();
        harvesting = true;
        try {
            for (BlockPos pos : BlockPos.betweenClosed(event.getPos().offset(-1, 0, -1), event.getPos().offset(1, 0, 1))) {
                if (!pos.equals(event.getPos()) && cuts(player.level().getBlockState(pos))) {
                    player.gameMode.destroyBlock(pos.immutable());
                }
            }
        } finally {
            harvesting = false;
        }
        scythe.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    /** Grass, and crops that are ripe. */
    public static boolean cuts(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        if (state.getBlock() instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
        }
        return state.is(ModTags.SCYTHE_CUTS);
    }

    static InteractionHand other(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }
}
