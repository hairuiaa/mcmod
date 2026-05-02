package com.hairuiaa.aeromissiles;

import com.hairuiaa.aeromissiles.radar.VehicleContactRegistry;
import com.hairuiaa.aeromissiles.missile.MissileSpecReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class ServerEvents {
    @SubscribeEvent
    public void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new MissileSpecReloadListener());
    }

    @SubscribeEvent
    public void onServerPostTick(ServerTickEvent.Post event) {
        VehicleContactRegistry.prune(event.getServer().getTickCount());
    }
}
