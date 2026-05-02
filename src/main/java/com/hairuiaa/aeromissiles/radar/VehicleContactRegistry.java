package com.hairuiaa.aeromissiles.radar;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class VehicleContactRegistry {
    private static final int EXPIRE_TICKS = 60;
    private static final Map<ResourceKey<Level>, Map<UUID, VehicleContact>> CONTACTS = new ConcurrentHashMap<>();

    private VehicleContactRegistry() {
    }

    public static void upsert(VehicleContact contact) {
        CONTACTS.computeIfAbsent(contact.dimension(), ignored -> new ConcurrentHashMap<>()).put(contact.id(), contact);
    }

    public static Collection<VehicleContact> contacts(ResourceKey<Level> dimension) {
        return CONTACTS.getOrDefault(dimension, Map.of()).values();
    }

    public static Optional<VehicleContact> get(ResourceKey<Level> dimension, UUID id) {
        return Optional.ofNullable(CONTACTS.getOrDefault(dimension, Map.of()).get(id));
    }

    public static Optional<VehicleContact> nearest(ResourceKey<Level> dimension, net.minecraft.world.phys.Vec3 origin, double range, boolean fullOnly) {
        double rangeSqr = range * range;
        return contacts(dimension).stream()
                .filter(contact -> !fullOnly || contact.fullContact())
                .filter(contact -> contact.position().distanceToSqr(origin) <= rangeSqr)
                .min(Comparator.comparingDouble(contact -> contact.position().distanceToSqr(origin)));
    }

    public static void prune(int serverTick) {
        for (Map<UUID, VehicleContact> contacts : CONTACTS.values()) {
            contacts.values().removeIf(contact -> serverTick - contact.lastSeenTick() > EXPIRE_TICKS);
        }
    }
}
