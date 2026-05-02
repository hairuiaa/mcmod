package com.hairuiaa.aeromissiles.radar;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public record VehicleContact(
        UUID id,
        ResourceKey<Level> dimension,
        Vec3 position,
        Vec3 velocity,
        boolean fullContact,
        boolean subLevelBacked,
        UUID subLevelId,
        String displayName,
        double signature,
        int lastSeenTick
) {
}
