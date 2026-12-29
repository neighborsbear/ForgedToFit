package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;
import com.neighborsbear.forgedtofit.item.SheathContents;
import com.neighborsbear.forgedtofit.item.SheathItem;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

/** Dagger sheaths carried anywhere in the inventory. */
public final class Sheaths {
    private Sheaths() {
    }

    /** The next blade for an empty hand: the chosen kind first. */
    static ItemStack draw(Player player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack sheath = inventory.getItem(slot);
            if (sheath.getItem() instanceof SheathItem) {
                SheathContents contents = SheathContents.of(sheath);
                if (!contents.isEmpty()) {
                    sheath.set(ModContent.SHEATH_CONTENTS.get(), contents.withoutOne());
                    return contents.chosen();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    /** Puts a blade away, if there is a sheath with room for it. */
    static boolean store(Player player, ItemStack blade) {
        if (!Feature.DAGGER.on() || !blade.is(ModTags.SHEATHABLE)) {
            return false;
        }
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack sheath = inventory.getItem(slot);
            if (sheath.getItem() instanceof SheathItem && SheathContents.of(sheath).room() > 0) {
                sheath.set(ModContent.SHEATH_CONTENTS.get(), SheathContents.of(sheath).with(blade));
                return true;
            }
        }
        return false;
    }

    /** From the client: another kind was chosen with the mouse wheel. */
    public static void choose(Player player, int slot, int chosen) {
        if (slot >= 0 && slot < player.getInventory().getContainerSize()) {
            ItemStack sheath = player.getInventory().getItem(slot);
            if (sheath.getItem() instanceof SheathItem) {
                sheath.set(ModContent.SHEATH_CONTENTS.get(), SheathContents.of(sheath).choosing(chosen));
            }
        }
    }

    @SubscribeEvent
    static void onPickup(ItemEntityPickupEvent.Pre event) {
        ItemEntity entity = event.getItemEntity();
        Player player = event.getPlayer();
        if (player.level().isClientSide || entity.hasPickUpDelay() || entity.getItem().getCount() != 1
                || entity.getTarget() != null && !entity.getTarget().equals(player.getUUID()) || !store(player, entity.getItem())) {
            return;
        }
        player.take(entity, 1);
        entity.discard();
        event.setCanPickup(TriState.FALSE);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.6F);
    }
}
