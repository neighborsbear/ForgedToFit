package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ModTags;

import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Knives of Farmer's Delight, thrown like daggers. Blocks and animals come first, as they are asked before this. */
public final class Projectiles {
    private Projectiles() {
    }

    @SubscribeEvent
    static void onUse(PlayerInteractEvent.RightClickItem event) {
        if (Feature.KNIVES.on() && event.getItemStack().is(ModTags.KNIVES) && !event.getItemStack().is(ModTags.DAGGERS)) {
            InteractionResultHolder<ItemStack> result = Blades.use(event.getLevel(), event.getEntity(), event.getHand());
            if (result.getResult().consumesAction()) {
                event.setCancellationResult(result.getResult());
                event.setCanceled(true);
            }
        }
    }
}
