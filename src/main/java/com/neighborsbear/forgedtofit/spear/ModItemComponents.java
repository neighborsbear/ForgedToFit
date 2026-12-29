package com.neighborsbear.forgedtofit.spear;

import com.neighborsbear.forgedtofit.ForgedToFit;
import java.util.Map;

import com.neighborsbear.forgedtofit.spear.compat.SpearCompat;
import com.neighborsbear.forgedtofit.spear.compat.SpearProvider;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입힌다
@EventBusSubscriber(modid = ForgedToFit.ID, bus = EventBusSubscriber.Bus.MOD)
public class ModItemComponents {

    // 창 모드와 다른 모드가 기본 컴포넌트를 바꾼 뒤의 값을 보도록 우선순위를 가장 낮게 둔다
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        if (!SpearCompat.active()) {
            return;
        }
        SpearProvider spears = SpearCompat.get();
        ForgedToFit.LOGGER.debug("[compat] spears provided by {}", spears.modId());

        event.modify(Items.TRIDENT, builder -> spears.applyToTrident(Items.TRIDENT, builder));
        ForgedToFit.LOGGER.debug("[trident] spear components applied to trident");
    }
}
