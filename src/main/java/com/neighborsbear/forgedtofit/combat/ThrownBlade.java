package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.api.Weapon;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;
import com.neighborsbear.forgedtofit.spear.ThrowDamage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** A dagger or knife in the air. It hits one target and has to be picked up. */
public class ThrownBlade extends AbstractArrow implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(ThrownBlade.class, EntityDataSerializers.ITEM_STACK);
    private boolean hit;

    public ThrownBlade(EntityType<? extends ThrownBlade> type, Level level) {
        super(type, level);
    }

    public ThrownBlade(Level level, LivingEntity owner, ItemStack stack) {
        super(ModContent.THROWN_BLADE.get(), owner, level, stack, stack);
        this.entityData.set(ITEM, stack.copy());
    }

    /** Two thirds of what a stab does, half for a knife. Enchantments count the same way. */
    public static float share(ItemStack stack) {
        return Weapon.DAGGER.is(stack) ? 2.0F / 3.0F : 0.5F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ITEM, ItemStack.EMPTY);
    }

    @Override
    public ItemStack getItem() {
        return this.entityData.get(ITEM);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.STICK);
    }

    @Override
    public ItemStack getWeaponItem() {
        return this.level().isClientSide ? this.getItem() : this.getPickupItemStackOrigin();
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return ModContent.BLADE_HIT.get();
    }

    public boolean isStuck() {
        return this.inGround;
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4) {
            this.hit = true;
        }
        super.tick();
    }

    @Override
    protected EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        return this.hit ? null : super.findHitEntity(start, end);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        this.hit = true;
        if (this.level() instanceof ServerLevel level) {
            ItemStack stack = this.getWeaponItem();
            DamageSource source = this.damageSources().thrown(this, owner == null ? this : owner);
            float damage = EnchantmentHelper.modifyDamage(level, stack, target, source, 1.0F + ThrowDamage.added(stack)) * share(stack);
            if (target.hurt(source, damage)) {
                if (target.getType() == EntityType.ENDERMAN) {
                    return;
                }
                EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, source, stack);
                if (target instanceof LivingEntity living) {
                    this.doKnockback(living, source);
                    this.doPostHurtEffects(living);
                }
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        this.playSound(ModContent.BLADE_HIT.get(), 1.0F, 1.0F);
    }

    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    protected boolean tryPickup(Player player) {
        return this.pickup == Pickup.ALLOWED && Sheaths.store(player, this.getPickupItem()) || super.tryPickup(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Hit", this.hit);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.hit = tag.getBoolean("Hit");
        this.entityData.set(ITEM, this.getPickupItemStackOrigin().copy());
    }
}
