package com.hairuiaa.aeromissiles.radar;

import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public record RadarTrack(UUID targetId, Vec3 position, Vec3 velocity, double signalStrength, boolean fullContact, int lastSeenTick) {
    public Vec3 predictedPosition(double seconds) {
        return position.add(velocity.scale(seconds));
    }
}
