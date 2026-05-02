package com.hairuiaa.aeromissiles.content.blockentity;

import com.hairuiaa.aeromissiles.content.AeroBlocks;
import com.hairuiaa.aeromissiles.content.block.DirectionalEntityBlock;
import com.hairuiaa.aeromissiles.radar.RadarTrack;
import com.hairuiaa.aeromissiles.radar.VehicleContact;
import com.hairuiaa.aeromissiles.radar.VehicleContactRegistry;
import com.hairuiaa.aeromissiles.sable.SableBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class RadarBlockEntity extends BlockEntity {
    public static final double RANGE = 640.0;
    private static final double COS_HALF_CONE = Math.cos(Math.toRadians(55.0));
    private final List<RadarTrack> tracks = new ArrayList<>();
    private UUID lockedTarget;

    public RadarBlockEntity(BlockPos pos, BlockState state) {
        super(AeroBlocks.RADAR_BE.get(), pos, state);
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, RadarBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel) || serverLevel.getGameTime() % 5 != 0) {
            return;
        }
        be.scan(serverLevel, state, (int) serverLevel.getGameTime());
    }

    public Optional<RadarTrack> lockedTrack() {
        if (lockedTarget == null) {
            return Optional.empty();
        }
        return tracks.stream().filter(track -> track.targetId().equals(lockedTarget)).findFirst();
    }

    public void cycleLock(Player player) {
        if (tracks.isEmpty()) {
            lockedTarget = null;
            player.displayClientMessage(Component.translatable("message.aeromissiles.radar.no_tracks"), true);
            setChanged();
            return;
        }

        lockedTarget = tracks.stream()
                .filter(track -> track.fullContact())
                .max(Comparator.comparingDouble(RadarTrack::signalStrength))
                .map(RadarTrack::targetId)
                .orElse(null);

        player.displayClientMessage(lockedTarget == null
                ? Component.translatable("message.aeromissiles.radar.no_lockable_tracks")
                : Component.translatable("message.aeromissiles.radar.locked"), true);
        setChanged();
    }

    private void scan(ServerLevel level, BlockState state, int tick) {
        tracks.clear();
        Vec3 origin = Vec3.atCenterOf(worldPosition);
        Direction facing = state.getValue(DirectionalEntityBlock.FACING);
        Vec3 forward = Vec3.atLowerCornerOf(facing.getNormal()).normalize();

        for (VehicleContact contact : VehicleContactRegistry.contacts(level.dimension())) {
            addIfInCone(origin, forward, tick, contact);
        }

        List<UUID> registeredSubLevels = VehicleContactRegistry.contacts(level.dimension()).stream()
                .map(VehicleContact::subLevelId)
                .toList();
        for (VehicleContact contact : SableBridge.unknownSubLevelContacts(level, origin, RANGE, tick)) {
            if (!registeredSubLevels.contains(contact.subLevelId())) {
                addIfInCone(origin, forward, tick, contact);
            }
        }

        AABB bounds = AABB.ofSize(origin, RANGE * 2.0, RANGE * 2.0, RANGE * 2.0);
        for (Entity entity : level.getEntities((Entity) null, bounds, entity -> entity instanceof LivingEntity && !entity.isSpectator())) {
            Vec3 target = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
            Vec3 offset = target.subtract(origin);
            double distance = offset.length();
            if (distance <= 0.001 || distance > RANGE || offset.normalize().dot(forward) < COS_HALF_CONE) {
                continue;
            }
            tracks.add(new RadarTrack(entity.getUUID(), target, entity.getDeltaMovement(), 1.0 / Math.max(1.0, distance), false, tick));
        }

        if (lockedTarget == null || tracks.stream().noneMatch(track -> track.targetId().equals(lockedTarget))) {
            lockedTarget = tracks.stream()
                    .filter(RadarTrack::fullContact)
                    .max(Comparator.comparingDouble(RadarTrack::signalStrength))
                    .map(RadarTrack::targetId)
                    .orElse(null);
        }
        setChanged();
    }

    private void addIfInCone(Vec3 origin, Vec3 forward, int tick, VehicleContact contact) {
        Vec3 offset = contact.position().subtract(origin);
        double distance = offset.length();
        if (distance <= 0.001 || distance > RANGE || offset.normalize().dot(forward) < COS_HALF_CONE) {
            return;
        }
        double signal = contact.signature() / Math.max(1.0, distance * distance);
        tracks.add(new RadarTrack(contact.id(), contact.position(), contact.velocity(), signal, contact.fullContact(), tick));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (lockedTarget != null) {
            tag.putUUID("LockedTarget", lockedTarget);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lockedTarget = tag.hasUUID("LockedTarget") ? tag.getUUID("LockedTarget") : null;
    }
}
