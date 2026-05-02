package com.hairuiaa.aeromissiles.client;

import com.hairuiaa.aeromissiles.AeroMissiles;
import com.hairuiaa.aeromissiles.content.AeroEntityTypes;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AeroMissiles.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {
    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AeroEntityTypes.ACTIVE_RADAR_MISSILE.get(), NoopRenderer::new);
    }
}
