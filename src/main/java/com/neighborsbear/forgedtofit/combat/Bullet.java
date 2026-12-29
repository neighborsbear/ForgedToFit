package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.ModContent;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** A bullet: fast, nearly straight, and gone once it hits. Raised shields stop it. */
public class Bullet extends AbstractArrow {
    private static final int LIFE = 60;
    private float damage = 6.0F;

    public Bullet(EntityType<? extends Bullet> type, Level level) {
        super(type, level);
    }

    public Bullet(Level level, LivingEntity owner, ItemStack ammo, ItemStack gun, float damage) {
        super(ModContent.BULLET.get(), owner, level, ammo.copyWithCount(1), gun);
        this.damage = damage;
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModContent.CARTRIDGE.get());
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > LIFE && !this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        if (this.level() instanceof ServerLevel level) {
            Entity owner = this.getOwner();
            DamageSource source = this.damageSources().arrow(this, owner == null ? this : owner);
            ItemStack gun = this.getWeaponItem();
            if (owner instanceof LivingEntity living) {
                living.setLastHurtMob(target);
            }
            float amount = gun == null ? this.damage : EnchantmentHelper.modifyDamage(level, gun, target, source, this.damage);
            if (target.hurt(source, amount) && target instanceof LivingEntity living) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, source, gun);
                this.doKnockback(living, source);
            }
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SMOKE, result.getLocation().x, result.getLocation().y, result.getLocation().z, 4, 0.05, 0.05, 0.05, 0.01);
            this.discard();
        }
    }

    @Override
    protected float getWaterInertia() {
        return 0.5F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("BulletDamage", this.damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.damage = tag.getFloat("BulletDamage");
    }
}
