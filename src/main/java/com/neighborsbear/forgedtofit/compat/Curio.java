package com.neighborsbear.forgedtofit.compat;

import com.neighborsbear.forgedtofit.api.Weapon;
import java.util.Optional;

import com.neighborsbear.forgedtofit.item.GauntletItem;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/** Gauntlets in the Curios hands slot. Without Curios nothing here touches it. */
public final class Curio {
    private static final boolean LOADED = ModList.get().isLoaded("curios");

    private Curio() {
    }

    public static ItemStack gauntlet(LivingEntity entity) {
        return LOADED ? Inside.find(entity).map(SlotResult::stack).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
    }

    private static final class Inside {
        static Optional<SlotResult> find(LivingEntity entity) {
            return CuriosApi.getCuriosInventory(entity).flatMap(inventory -> inventory.findFirstCurio(Weapon.GAUNTLET::is));
        }
    }
}
