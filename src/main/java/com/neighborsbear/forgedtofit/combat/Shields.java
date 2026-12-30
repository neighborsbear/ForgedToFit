package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.Enchants;
import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.item.GunItem;
import com.neighborsbear.forgedtofit.item.TieredShieldItem;

import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/** What happens on a raised shield. */
public final class Shields {
    /** Set when anything is blocked, for the scythe that asks right after its hit. */
    static boolean blockedNow;

    private Shields() {
    }

    /** How long this shield is down after an axe or a crossbow, in ticks. */
    public static int disabledTicks(ItemStack shield, int vanilla) {
        if (shield.getItem() instanceof TieredShieldItem tiered) {
            return tiered.disabledTicks();
        }
        Float seconds = shield.getItemHolder().getData(ModContent.SHIELD_DOWNTIME);
        return seconds != null ? Math.round(seconds * 20.0F) : vanilla;
    }

    @SubscribeEvent
    static void onBlock(LivingShieldBlockEvent event) {
        if (!event.getBlocked()) {
            return;
        }
        blockedNow = true;
        LivingEntity blocker = event.getEntity();
        Entity direct = event.getDamageSource().getDirectEntity();
        if (Feature.CROSSBOW_BREAKS_SHIELDS.on() && direct instanceof AbstractArrow arrow && arrow.getWeaponItem() != null
                && arrow.getWeaponItem().getItem() instanceof CrossbowItem crossbow && !(crossbow instanceof GunItem)) {
            event.setBlockedDamage(event.getOriginalBlockedDamage() * 0.5F);
            if (blocker instanceof ServerPlayer player) {
                // After this hit is done, or the shield would not wear from it.
                player.server.tell(new TickTask(player.server.getTickCount(), () -> {
                    if (player.isBlocking()) {
                        player.disableShield();
                    }
                }));
            }
        }
        // A blocked hit never reaches vanilla's thorns.
        ItemStack shield = blocker.getUseItem();
        int thorns = Feature.SHIELD_THORNS.on() ? Enchants.level(shield, Enchantments.THORNS) : 0;
        Entity attacker = event.getDamageSource().getEntity();
        if (thorns > 0 && attacker instanceof LivingEntity && direct == attacker && blocker.getRandom().nextFloat() < 0.15F * thorns) {
            attacker.hurt(blocker.damageSources().thorns(blocker), 1.0F + blocker.getRandom().nextInt(5));
            shield.hurtAndBreak(2, blocker, LivingEntity.getSlotForHand(blocker.getUsedItemHand()));
        }
    }
}
