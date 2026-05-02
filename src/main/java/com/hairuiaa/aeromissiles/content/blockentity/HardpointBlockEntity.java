package com.hairuiaa.aeromissiles.content.blockentity;

import com.hairuiaa.aeromissiles.content.AeroBlocks;
import com.hairuiaa.aeromissiles.content.block.DirectionalEntityBlock;
import com.hairuiaa.aeromissiles.content.entity.ActiveRadarMissileEntity;
import com.hairuiaa.aeromissiles.radar.RadarTrack;
import com.hairuiaa.aeromissiles.sable.SableBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public final class HardpointBlockEntity extends BlockEntity {
    private boolean loaded;
    private int cooldownTicks;

    public HardpointBlockEntity(BlockPos pos, BlockState state) {
        super(AeroBlocks.HARDPOINT_BE.get(), pos, state);
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, HardpointBlockEntity be) {
        if (be.cooldownTicks > 0) {
            be.cooldownTicks--;
        }
    }

    public boolean loadMissile() {
        if (loaded) {
            return false;
        }
        loaded = true;
        setChanged();
        return true;
    }

    public void fire(Player player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!loaded) {
            player.displayClientMessage(Component.translatable("message.aeromissiles.hardpoint.empty"), true);
            return;
        }
        if (cooldownTicks > 0) {
            player.displayClientMessage(Component.translatable("message.aeromissiles.hardpoint.cooldown"), true);
            return;
        }

        Optional<RadarBlockEntity> radar = findNearbyRadar(serverLevel);
        Optional<RadarTrack> track = radar.flatMap(RadarBlockEntity::lockedTrack);
        if (track.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.aeromissiles.hardpoint.no_lock"), true);
            return;
        }

        BlockState state = getBlockState();
        Direction facing = state.getValue(DirectionalEntityBlock.FACING);
        Vec3 forward = Vec3.atLowerCornerOf(facing.getNormal()).normalize();
        Vec3 spawn = SableBridge.projectOut(serverLevel, this, Vec3.atCenterOf(worldPosition).add(forward.scale(0.85)));
        Vec3 inheritedVelocity = SableBridge.velocityAt(serverLevel, this, spawn);

        ActiveRadarMissileEntity missile = ActiveRadarMissileEntity.create(serverLevel, spawn, forward, inheritedVelocity, track.get().targetId());
        serverLevel.addFreshEntity(missile);
        loaded = false;
        cooldownTicks = 20;
        setChanged();
        player.displayClientMessage(Component.translatable("message.aeromissiles.hardpoint.fired"), true);
    }

    private Optional<RadarBlockEntity> findNearbyRadar(ServerLevel level) {
        AABB bounds = AABB.ofSize(Vec3.atCenterOf(worldPosition), 48.0, 48.0, 48.0);
        return BlockPos.betweenClosedStream(
                        (int) bounds.minX, (int) bounds.minY, (int) bounds.minZ,
                        (int) bounds.maxX, (int) bounds.maxY, (int) bounds.maxZ)
                .map(BlockPos::immutable)
                .filter(pos -> level.getBlockEntity(pos) instanceof RadarBlockEntity)
                .map(pos -> (RadarBlockEntity) level.getBlockEntity(pos))
                .min(Comparator.comparingDouble(radar -> radar.getBlockPos().distSqr(worldPosition)));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Loaded", loaded);
        tag.putInt("CooldownTicks", cooldownTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loaded = tag.getBoolean("Loaded");
        cooldownTicks = tag.getInt("CooldownTicks");
    }
}
