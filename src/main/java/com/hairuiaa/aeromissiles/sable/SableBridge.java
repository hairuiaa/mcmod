package com.hairuiaa.aeromissiles.sable;

import com.hairuiaa.aeromissiles.AeroMissiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import com.hairuiaa.aeromissiles.radar.VehicleContact;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;

public final class SableBridge {
    private static final Object COMPANION = companion();
    private static final Class<?> SUB_LEVEL_ACCESS = classOrNull("dev.ryanhcode.sable.companion.SubLevelAccess");
    private static final Class<?> BOUNDING_BOX_3D = classOrNull("dev.ryanhcode.sable.companion.math.BoundingBox3d");

    private SableBridge() {
    }

    public static Object containingSubLevel(BlockEntity blockEntity) {
        if (COMPANION == null) {
            return null;
        }
        try {
            Method method = COMPANION.getClass().getMethod("getContaining", BlockEntity.class);
            return method.invoke(COMPANION, blockEntity);
        } catch (ReflectiveOperationException error) {
            return null;
        }
    }

    public static Vec3 projectOut(Level level, BlockEntity owner, Vec3 fallback) {
        if (COMPANION == null) {
            return fallback;
        }
        try {
            Method method = COMPANION.getClass().getMethod("projectOutOfSubLevel", Level.class, Position.class);
            Object value = method.invoke(COMPANION, level, fallback);
            return value instanceof Vec3 vec3 ? vec3 : fallback;
        } catch (ReflectiveOperationException error) {
            AeroMissiles.LOGGER.debug("Unable to project sub-level position for {}", owner.getBlockPos(), error);
            return fallback;
        }
    }

    public static Vec3 velocityAt(Level level, BlockEntity owner, Vec3 position) {
        if (COMPANION == null) {
            return Vec3.ZERO;
        }
        try {
            Method method = COMPANION.getClass().getMethod("getVelocity", Level.class, Position.class);
            Object value = method.invoke(COMPANION, level, position);
            return value instanceof Vec3 vec3 ? vec3 : Vec3.ZERO;
        } catch (ReflectiveOperationException error) {
            AeroMissiles.LOGGER.debug("Unable to query sub-level velocity for {}", owner == null ? position : owner.getBlockPos(), error);
            return Vec3.ZERO;
        }
    }

    public static Optional<UUID> subLevelId(Object subLevel) {
        if (subLevel == null) {
            return Optional.empty();
        }
        try {
            Object value = subLevel.getClass().getMethod("getUniqueId").invoke(subLevel);
            return value instanceof UUID uuid ? Optional.of(uuid) : Optional.empty();
        } catch (ReflectiveOperationException error) {
            return Optional.empty();
        }
    }

    public static Optional<String> subLevelName(Object subLevel) {
        if (subLevel == null) {
            return Optional.empty();
        }
        try {
            Object value = subLevel.getClass().getMethod("getName").invoke(subLevel);
            return value instanceof String name && !name.isBlank() ? Optional.of(name) : Optional.empty();
        } catch (ReflectiveOperationException error) {
            return Optional.empty();
        }
    }

    public static Optional<Vec3> firstSolidIncludingSubLevels(Level level, Vec3 start, Vec3 end) {
        if (COMPANION == null || SUB_LEVEL_ACCESS == null) {
            return Optional.empty();
        }

        int samples = Math.max(2, (int) Math.ceil(start.distanceTo(end) * 2.0));
        for (int i = 0; i <= samples; i++) {
            Vec3 point = start.lerp(end, i / (double) samples);
            Optional<BlockPos> localHit = blockAtIncludingSubLevels(level, point);
            if (localHit.isPresent()) {
                return Optional.of(Vec3.atCenterOf(localHit.get()));
            }
        }
        return Optional.empty();
    }

    public static void explode(Level level, Vec3 hitLocation, float power) {
        Optional<BlockPos> subLevelHit = blockAtIncludingSubLevels(level, hitLocation);
        Vec3 explosionPos = subLevelHit.map(Vec3::atCenterOf).orElse(hitLocation);
        level.explode(null, explosionPos.x, explosionPos.y, explosionPos.z, power, Level.ExplosionInteraction.TNT);
    }

    public static List<VehicleContact> unknownSubLevelContacts(Level level, Vec3 origin, double range, int tick) {
        if (COMPANION == null || BOUNDING_BOX_3D == null) {
            return List.of();
        }
        try {
            AABB aabb = AABB.ofSize(origin, range * 2.0, range * 2.0, range * 2.0);
            Object bounds = BOUNDING_BOX_3D.getConstructor(AABB.class).newInstance(aabb);
            Method method = COMPANION.getClass().getMethod("getAllIntersecting", Level.class, Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3dc"));
            Object iterable = method.invoke(COMPANION, level, bounds);
            if (!(iterable instanceof Iterable<?> subLevels)) {
                return List.of();
            }

            List<VehicleContact> contacts = new ArrayList<>();
            for (Object subLevel : subLevels) {
                UUID id = subLevelId(subLevel).orElse(UUID.randomUUID());
                Vec3 center = subLevelCenter(subLevel).orElse(origin);
                Vec3 velocity = velocityAt(level, null, center);
                contacts.add(new VehicleContact(
                        id,
                        level.dimension(),
                        center,
                        velocity,
                        false,
                        true,
                        id,
                        subLevelName(subLevel).orElse("Unknown Sub-level"),
                        subLevelSignature(subLevel).orElse(12.0),
                        tick
                ));
            }
            return contacts;
        } catch (ReflectiveOperationException | LinkageError error) {
            return List.of();
        }
    }

    private static Optional<BlockPos> blockAtIncludingSubLevels(Level level, Vec3 point) {
        if (COMPANION == null || SUB_LEVEL_ACCESS == null) {
            return Optional.empty();
        }
        try {
            Method method = COMPANION.getClass().getMethod("runIncludingSubLevels", Level.class, Position.class, boolean.class, SUB_LEVEL_ACCESS, BiFunction.class);
            BiFunction<Object, BlockPos, BlockPos> converter = (subLevel, pos) -> {
                if (!level.getBlockState(pos).isAir()) {
                    return pos.immutable();
                }
                return null;
            };
            Object value = method.invoke(COMPANION, level, point, true, null, converter);
            return value instanceof BlockPos pos ? Optional.of(pos) : Optional.empty();
        } catch (ReflectiveOperationException | LinkageError error) {
            return Optional.empty();
        }
    }

    private static Optional<Vec3> subLevelCenter(Object subLevel) {
        try {
            Object box = subLevel.getClass().getMethod("boundingBox").invoke(subLevel);
            double minX = (double) box.getClass().getMethod("minX").invoke(box);
            double minY = (double) box.getClass().getMethod("minY").invoke(box);
            double minZ = (double) box.getClass().getMethod("minZ").invoke(box);
            double maxX = (double) box.getClass().getMethod("maxX").invoke(box);
            double maxY = (double) box.getClass().getMethod("maxY").invoke(box);
            double maxZ = (double) box.getClass().getMethod("maxZ").invoke(box);
            return Optional.of(new Vec3((minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5));
        } catch (ReflectiveOperationException error) {
            return Optional.empty();
        }
    }

    private static Optional<Double> subLevelSignature(Object subLevel) {
        try {
            Object box = subLevel.getClass().getMethod("boundingBox").invoke(subLevel);
            double dx = (double) box.getClass().getMethod("lengthX").invoke(box);
            double dy = (double) box.getClass().getMethod("lengthY").invoke(box);
            double dz = (double) box.getClass().getMethod("lengthZ").invoke(box);
            return Optional.of(Math.max(6.0, Math.sqrt(dx * dx + dy * dy + dz * dz)));
        } catch (ReflectiveOperationException error) {
            return Optional.empty();
        }
    }

    private static Object companion() {
        try {
            Class<?> type = Class.forName("dev.ryanhcode.sable.companion.SableCompanion");
            Field field = type.getField("INSTANCE");
            return field.get(null);
        } catch (ReflectiveOperationException | LinkageError error) {
            return null;
        }
    }

    private static Class<?> classOrNull(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException | LinkageError error) {
            return null;
        }
    }
}
