package com.neighborsbear.forgedtofit.client;

import com.neighborsbear.forgedtofit.Network;
import com.neighborsbear.forgedtofit.combat.Combat;
import com.neighborsbear.forgedtofit.combat.Gauntlets;
import com.neighborsbear.forgedtofit.item.SheathContents;
import com.neighborsbear.forgedtofit.item.SheathItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Clicks that mean something else with the new weapons. */
public final class Input {
    private static boolean nextIsOffhand;
    private static boolean guarding;

    private Input() {
    }

    @SubscribeEvent
    static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft game = Minecraft.getInstance();
        LocalPlayer player = game.player;
        if (!event.isAttack() || player == null || game.hitResult == null) {
            return;
        }
        if (Gauntlets.isGuarding(player)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        boolean gauntlets = !Gauntlets.visible(player).isEmpty() && (player.getMainHandItem().isEmpty() || player.getMainHandItem() == Gauntlets.visible(player));
        boolean both = Combat.isDual(player) || gauntlets && player.getOffhandItem().isEmpty();
        if (both && game.hitResult.getType() != HitResult.Type.BLOCK) {
            if (Combat.isDual(player)) {
                Gauntlets.setOffhandStrike(player, nextIsOffhand);
                PacketDistributor.sendToServer(new Network.Strike(nextIsOffhand));
            }
            event.setSwingHand(false);
            player.swing(nextIsOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            nextIsOffhand = !nextIsOffhand;
        } else if (Combat.isDual(player)) {
            Gauntlets.setOffhandStrike(player, false);
            PacketDistributor.sendToServer(new Network.Strike(false));
        }
        // Too far for a short weapon: a miss, as when nothing was there at all.
        if (game.hitResult instanceof EntityHitResult hit && !Combat.inReach(player, hit.getEntity(), 0.0)) {
            event.setCanceled(true);
            player.resetAttackStrengthTicker();
        }
    }

    /** With a gauntlet worn, the bare hand guards while the right button is down, unless it has something to use in front of it. */
    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        Minecraft game = Minecraft.getInstance();
        LocalPlayer player = game.player;
        if (player == null) {
            guarding = false;
            return;
        }
        boolean can = game.screen == null && game.options.keyUse.isDown() && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()
                && !Gauntlets.worn(player).isEmpty() && !player.isSpectator();
        boolean free = guarding || game.hitResult == null || game.hitResult.getType() == HitResult.Type.MISS
                || game.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof net.minecraft.world.entity.monster.Enemy;
        boolean now = can && free;
        if (now != guarding) {
            guarding = now;
            Gauntlets.setGuarding(player, now);
            PacketDistributor.sendToServer(new Network.Guard(now));
        }
    }

    /** As slow as with a raised shield. */
    @SubscribeEvent
    static void onMove(MovementInputUpdateEvent event) {
        if (guarding) {
            event.getInput().leftImpulse *= 0.2F;
            event.getInput().forwardImpulse *= 0.2F;
        }
    }

    // ---- The wheel on a dagger sheath ----

    @SubscribeEvent
    static void onScreenScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen) {
            Slot slot = screen.getSlotUnderMouse();
            if (slot != null && slot.container instanceof Inventory && scroll(slot.getItem(), slot.getContainerSlot(), event.getScrollDeltaY())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    static void onScroll(InputEvent.MouseScrollingEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.isShiftKeyDown() && scroll(player.getMainHandItem(), player.getInventory().selected, event.getScrollDeltaY())) {
            event.setCanceled(true);
            SheathContents contents = SheathContents.of(player.getMainHandItem());
            player.displayClientMessage(contents.chosen().getHoverName(), true);
        }
    }

    private static boolean scroll(ItemStack stack, int slot, double wheel) {
        if (!(stack.getItem() instanceof SheathItem) || wheel == 0.0) {
            return false;
        }
        SheathContents contents = SheathContents.of(stack);
        if (contents.entries().size() < 2) {
            return !contents.isEmpty();
        }
        int chosen = Math.floorMod(contents.selected() - (int) Math.signum(wheel), contents.entries().size());
        stack.set(com.neighborsbear.forgedtofit.ModContent.SHEATH_CONTENTS.get(), contents.choosing(chosen));
        PacketDistributor.sendToServer(new Network.ChooseBlade(slot, chosen));
        return true;
    }
}
