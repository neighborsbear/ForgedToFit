package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.item.StaffItem;
import com.neighborsbear.forgedtofit.api.Weapon;
import java.util.Map;
import java.util.WeakHashMap;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.compat.Curio;
import com.neighborsbear.forgedtofit.item.GauntletItem;

import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Gauntlets in the hand or, with Curios, in the hands slot; the guard; and which hand hits next. */
public final class Gauntlets {
    /** Players who hold the right button without using an item, since which tick. Our own gauntlets and staves are simply used. */
    private static final Map<Player, Integer> GUARDING = new WeakHashMap<>();
    /** Whether the next hit comes from the off hand, as the client said just before it. */
    private static final Map<Player, Boolean> OFFHAND = new WeakHashMap<>();

    private Gauntlets() {
    }

    /** The gauntlet in the Curios slot, or nothing. */
    public static ItemStack worn(LivingEntity entity) {
        return Feature.GAUNTLET.on() ? Curio.gauntlet(entity) : ItemStack.EMPTY;
    }

    /** The gauntlet to draw on both hands. */
    public static ItemStack visible(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof GauntletItem ? entity.getMainHandItem() : worn(entity);
    }

    public static boolean isGuarding(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUseItem().getItem() instanceof GauntletItem
                || entity instanceof Player player && GUARDING.containsKey(player) && !isStaff(player.getMainHandItem());
    }

    /** Items of other mods that are not used with the right button themselves, so that holding it is followed here. */
    public static boolean isForeignGauntlet(ItemStack stack) {
        return Weapon.GAUNTLET.is(stack) && !Weapon.hasOwnUse(stack);
    }

    private static boolean isStaff(ItemStack stack) {
        return Weapon.STAFF.is(stack) && !Weapon.hasOwnUse(stack);
    }

    /** Whether the held right button means something here: a guard with the gauntlet worn or held, or a spinning staff. */
    public static boolean canHold(Player player) {
        ItemStack held = player.getMainHandItem();
        return held.isEmpty() ? !worn(player).isEmpty() : isForeignGauntlet(held) || isStaff(held);
    }

    public static boolean isSpinning(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUseItem().getItem() instanceof StaffItem
                || entity instanceof Player player && GUARDING.containsKey(player) && isStaff(player.getMainHandItem());
    }

    /** From the client: the bare hand's right button goes down or up. */
    public static void setGuarding(Player player, boolean on) {
        if (on && canHold(player)) {
            GUARDING.put(player, player.tickCount);
        } else {
            GUARDING.remove(player);
        }
    }

    public static void setOffhandStrike(Player player, boolean offhand) {
        OFFHAND.put(player, offhand);
    }

    static boolean strikesWithOffhand(Player player) {
        return OFFHAND.getOrDefault(player, false);
    }

    @SubscribeEvent
    static void onTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (GUARDING.containsKey(player) && (!player.isAlive() || !canHold(player))) {
            GUARDING.remove(player);
        }
        if (!player.level().isClientSide && GUARDING.containsKey(player) && isSpinning(player)) {
            StaffItem.spin(player.level(), player, player.getMainHandItem(), player.tickCount - GUARDING.get(player), EquipmentSlot.MAINHAND);
        }
    }

    /** Half of the damage, from any side, arrows too. What goes through shields goes through this as well. */
    static void guard(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (event.getSource().is(DamageTypeTags.BYPASSES_SHIELD) || event.getAmount() <= 0.0F || !isGuarding(entity)) {
            return;
        }
        event.setAmount(event.getAmount() * 0.5F);
        ItemStack gauntlet = Weapon.GAUNTLET.is(entity.getMainHandItem()) ? entity.getMainHandItem() : worn(entity);
        gauntlet.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModContent.GUARD.get(), SoundSource.PLAYERS, 0.8F, 0.9F + entity.getRandom().nextFloat() * 0.2F);
    }
}
