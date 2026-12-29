package com.neighborsbear.forgedtofit.spear;

import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ForgedToFit;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

// 클라이언트에서만 로드된다
@EventBusSubscriber(modid = ForgedToFit.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModRenderers {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 던진 창을 손에 든 모델로, 날아가는 방향에 맞춰 그린다
        event.registerEntityRenderer(ModContent.THROWN_SPEAR.get(), ThrownSpearRenderer::new);
    }
}