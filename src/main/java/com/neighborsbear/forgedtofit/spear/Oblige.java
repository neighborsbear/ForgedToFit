package com.neighborsbear.forgedtofit.spear;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.neighborsbear.forgedtofit.Enchants;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.item.ShadowItem;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// 책무: 충성의 반대. 창이 돌아오는 대신, 던진 사람이 창으로 날아간다.
// 던지면 손에 창의 그림자가 남는다. 그림자를 버리거나 옮기면 창이 돌아온다
public final class Oblige {
    private static final double SPEED = 1.3;
    private static final double RIPTIDE_SPEED_PER_LEVEL = 0.5;
    private static final double ARRIVED = 1.6;
    private static final int LONGEST_FLIGHT = 100;
    private static final int REMEMBERED = 256;

    private Oblige() {
    }

    public static boolean has(ItemStack stack) {
        return Enchants.level(stack, Enchants.OBLIGE) > 0;
    }

    // ---- 던지기 ----

    static void onThrown(ServerPlayer player, InteractionHand hand, ThrownSpear spear, ItemStack stack) {
        if (!has(stack)) {
            return;
        }
        ItemStack shadow = new ItemStack(ModContent.SPEAR_SHADOW.get());
        shadow.set(ModContent.SHADOW_LINK.get(), new ShadowItem.Link(spear.getUUID(), stack.copy()));
        if (player.getItemInHand(hand).isEmpty()) {
            player.setItemInHand(hand, shadow);
        } else if (!player.getInventory().add(shadow)) {
            return;
        }
        spear.pickup = AbstractArrow.Pickup.ALLOWED;
        spear.setOblige();
    }

    // 창에 닿거나 창이 돌아왔을 때: 그림자가 있던 칸에 창이 들어간다
    static boolean pickUp(Player player, ThrownSpear spear) {
        int slot = find(player.getInventory(), spear.getUUID());
        if (slot < 0) {
            return false;
        }
        player.getInventory().setItem(slot, spear.takeItem());
        if (player instanceof ServerPlayer) {
            player.getData(ModContent.OBLIGE).slots.remove(spear.getUUID());
        }
        return true;
    }

    private static int find(Inventory inventory, UUID spear) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ShadowItem.Link link = ShadowItem.link(inventory.getItem(slot));
            if (link != null && link.entity().equals(spear)) {
                return slot;
            }
        }
        return -1;
    }

    // 창이 어디에 있든 그림자를 창으로 되돌린다. 창이 있는 곳이 로드되지 않았으면, 나중에 로드될 때 사라지게 기억해 둔다
    public static ItemStack takeBack(MinecraftServer server, ShadowItem.Link link) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(link.entity()) instanceof ThrownSpear spear) {
                ItemStack stack = spear.takeItem();
                spear.discard();
                return stack;
            }
        }
        List<UUID> returned = server.overworld().getData(ModContent.RETURNED_SPEARS);
        returned.add(link.entity());
        if (returned.size() > REMEMBERED) {
            returned.removeFirst();
        }
        server.overworld().setData(ModContent.RETURNED_SPEARS, returned);
        return link.spear().copy();
    }

    @SubscribeEvent
    static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity() instanceof ThrownSpear spear && event.getLevel() instanceof ServerLevel level
                && level.getServer().overworld().getData(ModContent.RETURNED_SPEARS).remove(spear.getUUID())) {
            event.setCanceled(true);
        }
    }

    // ---- 그림자를 옮기거나 버렸는지 ----

    @SubscribeEvent
    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ObligeState state = player.getData(ModContent.OBLIGE);
        Inventory inventory = player.getInventory();
        List<UUID> seen = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ShadowItem.Link link = ShadowItem.link(inventory.getItem(slot));
            if (link == null) {
                continue;
            }
            seen.add(link.entity());
            Integer before = state.slots.put(link.entity(), slot);
            ThrownSpear spear = player.serverLevel().getEntity(link.entity()) instanceof ThrownSpear found ? found : null;
            if (spear == null) {
                // 다른 차원이거나, 너무 멀어 로드되지 않았거나, 사라졌다. 바로 창으로 되돌려 잃지 않게 한다
                inventory.setItem(slot, takeBack(player.server, link));
                state.slots.remove(link.entity());
            } else if (before != null && before != slot) {
                spear.recall();
            }
        }
        if (state.slots.size() > seen.size()) {
            for (UUID gone : new ArrayList<>(state.slots.keySet())) {
                if (!seen.contains(gone) && !isCarried(player, gone)) {
                    state.slots.remove(gone);
                    leftInventory(player, gone);
                }
            }
        }
        flyTick(player, state);
        noFallTick(player, state);
    }

    private static boolean isCarried(ServerPlayer player, UUID spear) {
        ShadowItem.Link link = ShadowItem.link(player.containerMenu.getCarried());
        return link != null && link.entity().equals(spear);
    }

    // 상자 같은 곳에 옮겼으면 그 칸에서 창이 되고, 어디에도 없으면 창이 주인에게 돌아온다
    private static void leftInventory(ServerPlayer player, UUID spear) {
        for (Slot slot : player.containerMenu.slots) {
            ShadowItem.Link link = ShadowItem.link(slot.getItem());
            if (link != null && link.entity().equals(spear)) {
                slot.set(takeBack(player.server, link));
                return;
            }
        }
        if (player.serverLevel().getEntity(spear) instanceof ThrownSpear thrown) {
            thrown.recall();
        }
    }

    @SubscribeEvent
    static void onToss(ItemTossEvent event) {
        ShadowItem.Link link = ShadowItem.link(event.getEntity().getItem());
        if (link != null && event.getPlayer() instanceof ServerPlayer player) {
            event.setCanceled(true);
            if (player.serverLevel().getEntity(link.entity()) instanceof ThrownSpear spear) {
                spear.recall();
            } else {
                ItemStack back = takeBack(player.server, link);
                if (!player.getInventory().add(back)) {
                    player.spawnAtLocation(back);
                }
            }
        }
    }

    @SubscribeEvent
    static void onDrops(LivingDropsEvent event) {
        for (ItemEntity drop : event.getDrops()) {
            ShadowItem.Link link = ShadowItem.link(drop.getItem());
            if (link != null && drop.getServer() != null) {
                drop.setItem(takeBack(drop.getServer(), link));
            }
        }
    }

    // ---- 창으로 날아가기 ----

    public static void fly(ServerPlayer player, ShadowItem.Link link) {
        if (!(player.serverLevel().getEntity(link.entity()) instanceof ThrownSpear spear)) {
            return;
        }
        ObligeState state = player.getData(ModContent.OBLIGE);
        state.target = link.entity();
        state.flightTicks = 0;
        state.stuckTicks = 0;
        player.stopRiding();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                spins(player, spear) ? SoundEvents.TRIDENT_RIPTIDE_2.value() : SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    // 급류도 붙어 있고 물속이나 비 속이면 급류로 날아간다
    private static boolean spins(ServerPlayer player, ThrownSpear spear) {
        return Enchants.level(spear.getWeaponItem(), Enchantments.RIPTIDE) > 0 && player.isInWaterOrRain();
    }

    private static void flyTick(ServerPlayer player, ObligeState state) {
        if (state.target == null) {
            return;
        }
        if (!player.isAlive() || state.flightTicks++ > LONGEST_FLIGHT || state.stuckTicks > 8
                || !(player.serverLevel().getEntity(state.target) instanceof ThrownSpear spear)) {
            state.target = null;
            return;
        }
        Vec3 way = spear.position().subtract(player.position().add(0, player.getBbHeight() * 0.5, 0));
        if (way.length() < ARRIVED) {
            state.target = null;
            player.setDeltaMovement(player.getDeltaMovement().scale(0.2));
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            if (pickUp(player, spear)) {
                player.take(spear, 1);
                spear.discard();
            }
            return;
        }
        double speed = SPEED;
        if (spins(player, spear)) {
            speed += RIPTIDE_SPEED_PER_LEVEL * Enchants.level(spear.getWeaponItem(), Enchantments.RIPTIDE);
            if (!player.isAutoSpinAttack()) {
                player.startAutoSpinAttack(20, ThrowDamage.fromStack(spear.getWeaponItem()), spear.getWeaponItem().copy());
            }
            state.noFall = true;
            state.noFallTicks = 0;
        }
        if (state.flightTicks > 2 && player.getDeltaMovement().length() < 0.05) {
            state.stuckTicks++;
        }
        player.setDeltaMovement(way.normalize().scale(Math.min(speed, way.length())));
        player.hurtMarked = true;
    }

    // ---- 책무와 급류가 함께면 낙하 피해 없음 ----

    public static void onRiptide(Player player, ItemStack stack) {
        if (player instanceof ServerPlayer && has(stack)) {
            ObligeState state = player.getData(ModContent.OBLIGE);
            state.noFall = true;
            state.noFallTicks = 0;
        }
    }

    private static void noFallTick(ServerPlayer player, ObligeState state) {
        if (state.noFall && state.noFallTicks++ > 10 && (player.onGround() || player.isInWater())) {
            state.noFall = false;
        }
    }

    @SubscribeEvent
    static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getData(ModContent.OBLIGE).noFall) {
            event.setDamageMultiplier(0.0F);
            player.getData(ModContent.OBLIGE).noFall = false;
        }
    }
}
