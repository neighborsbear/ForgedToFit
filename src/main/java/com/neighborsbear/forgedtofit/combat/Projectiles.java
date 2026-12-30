package com.neighborsbear.forgedtofit.combat;

import com.neighborsbear.forgedtofit.api.Weapon;
import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ModTags;

import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Knives of Farmer's Delight and daggers of other mods, thrown like daggers. Blocks and animals come first, as they are asked before this. */
public final class Projectiles {
    private Projectiles() {
    }

    @SubscribeEvent
    static void onUse(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        // Our own daggers do it themselves.
        boolean dagger = Weapon.DAGGER.is(stack) && !Weapon.hasOwnUse(stack);
        if (dagger || Feature.KNIVES.on() && stack.is(ModTags.KNIVES) && !Weapon.DAGGER.is(stack)) {
            InteractionResultHolder<ItemStack> result = Blades.use(event.getLevel(), event.getEntity(), event.getHand());
            if (result.getResult().consumesAction()) {
                event.setCancellationResult(result.getResult());
                event.setCanceled(true);
            }
        }
    }
}
