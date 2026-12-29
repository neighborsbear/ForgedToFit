package com.neighborsbear.forgedtofit.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.neighborsbear.forgedtofit.Enchants;
import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;
import com.neighborsbear.forgedtofit.combat.Bullet;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Loads several shots at once and fires them one by one. Other mods can extend it for guns of their own.
 * It is a crossbow, so whoever knows how to handle those takes it: the MineColonies marksman, for one.
 */
public class GunItem extends CrossbowItem {
    public GunItem(Item.Properties properties) {
        super(properties.component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY));
    }

    // ---- What a gun of another mod may change ----

    /** Shots in a full load, before Full Charge. */
    protected int baseShots() {
        return 3;
    }

    protected float damage() {
        return 6.0F;
    }

    /** The same however many shots go in. */
    protected int reloadTicks() {
        return 60;
    }

    protected int ticksBetweenShots() {
        return 14;
    }

    protected float bulletSpeed() {
        return 4.0F;
    }

    // ---- State ----

    public int capacity(ItemStack gun) {
        return this.baseShots() + Enchants.level(gun, Enchants.FULL_CHARGE);
    }

    public static int shots(ItemStack gun) {
        return gun.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).getItems().size();
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> stack.is(ModTags.CARTRIDGES);
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return this.getAllSupportedProjectiles();
    }

    @Override
    public ItemStack getDefaultCreativeAmmo(Player player, ItemStack gun) {
        return new ItemStack(ModContent.CARTRIDGE.get());
    }

    // ---- Use ----

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (!Feature.GUN.on()) {
            return InteractionResultHolder.pass(gun);
        }
        int shots = shots(gun);
        boolean topUp = player.isShiftKeyDown() && shots < this.capacity(gun) && !player.getProjectile(gun).isEmpty();
        if (shots > 0 && !topUp) {
            if (player.isEyeInFluid(FluidTags.WATER)) {
                level.playSound(player, player.getX(), player.getY(), player.getZ(), ModContent.GUN_CLICK.get(), player.getSoundSource(), 0.6F, 1.0F);
                player.getCooldowns().addCooldown(this, this.ticksBetweenShots());
                return InteractionResultHolder.consume(gun);
            }
            this.fire(level, player, hand, gun);
            player.getCooldowns().addCooldown(this, this.ticksBetweenShots());
            return InteractionResultHolder.consume(gun);
        }
        if (player.getProjectile(gun).isEmpty()) {
            return InteractionResultHolder.fail(gun);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(gun);
    }

    /** Fires one shot. */
    public void fire(Level level, LivingEntity shooter, InteractionHand hand, ItemStack gun) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        List<ItemStack> loaded = new ArrayList<>(gun.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).getItems());
        ItemStack cartridge = loaded.removeLast();
        gun.set(DataComponents.CHARGED_PROJECTILES, loaded.isEmpty() ? ChargedProjectiles.EMPTY : ChargedProjectiles.of(loaded));
        Bullet bullet = new Bullet(level, shooter, cartridge, gun, this.damage());
        Vec3 look = shooter.getLookAngle();
        bullet.shoot(look.x, look.y, look.z, this.bulletSpeed(), 0.6F);
        server.addFreshEntity(bullet);
        Vec3 muzzle = shooter.getEyePosition().add(look.scale(1.3)).add(0, -0.15, 0);
        server.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 5, 0.06, 0.06, 0.06, 0.02);
        server.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 10, 0.08, 0.08, 0.08, 0.03);
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), ModContent.GUN_SHOOT.get(), shooter.getSoundSource(), 2.0F, 0.95F + level.random.nextFloat() * 0.1F);
        gun.hurtAndBreak(1, shooter, LivingEntity.getSlotForHand(hand));
        if (shooter instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack gun, int remaining) {
        int used = this.getUseDuration(gun, user) - remaining;
        if (!level.isClientSide && used % 15 == 5) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), ModContent.GUN_LOAD.get(), user.getSoundSource(), 0.6F, 0.8F + used * 0.006F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack gun, Level level, LivingEntity user) {
        if (!level.isClientSide) {
            this.load(user, gun);
            level.playSound(null, user.getX(), user.getY(), user.getZ(), ModContent.GUN_LOADED.get(), user.getSoundSource(), 0.8F, 1.0F);
        }
        return gun;
    }

    /** As many as fit, or as many as there are. */
    public void load(LivingEntity user, ItemStack gun) {
        List<ItemStack> loaded = new ArrayList<>(gun.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).getItems());
        while (loaded.size() < this.capacity(gun)) {
            ItemStack ammo = user.getProjectile(gun);
            if (ammo.isEmpty()) {
                break;
            }
            loaded.add(ammo.copyWithCount(1));
            if (!user.hasInfiniteMaterials()) {
                ammo.shrink(1);
                if (ammo.isEmpty() && user instanceof Player player) {
                    Inventory inventory = player.getInventory();
                    inventory.removeItem(ammo);
                }
            }
        }
        gun.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(loaded));
    }

    /** Letting go early loads nothing. */
    @Override
    public void releaseUsing(ItemStack gun, Level level, LivingEntity user, int remaining) {
    }

    @Override
    public boolean useOnRelease(ItemStack gun) {
        return false;
    }

    @Override
    public int getUseDuration(ItemStack gun, LivingEntity user) {
        return this.reloadTicks();
    }

    @Override
    public void appendHoverText(ItemStack gun, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.forgedtofit.musket.shots", shots(gun), this.capacity(gun)).withStyle(ChatFormatting.GRAY));
        Tips.add(lines, "musket");
    }
}
