package com.neighborsbear.forgedtofit;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Apart, so that it is only loaded with Curios. */
final class CuriosTest {
    static void wear(ServerPlayer player, ItemStack stack) {
        CuriosApi.getCuriosInventory(player).orElseThrow().setEquippedCurio("hands", 0, stack);
    }
}
