package com.hairuiaa.aeromissiles.content.blockentity;

import com.hairuiaa.aeromissiles.content.AeroBlocks;
import com.hairuiaa.aeromissiles.radar.VehicleContact;
import com.hairuiaa.aeromissiles.radar.VehicleContactRegistry;
import com.hairuiaa.aeromissiles.sable.SableBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class AvionicsCoreBlockEntity extends BlockEntity {
    private UUID vehicleId = UUID.randomUUID();
    private Vec3 lastPosition = Vec3.ZERO;

    public AvionicsCoreBlockEntity(BlockPos pos, BlockState state) {
        super(AeroBlocks.AVIONICS_CORE_BE.get(), pos, state);
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, AvionicsCoreBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel) || serverLevel.getGameTime() % 5 != 0) {
            return;
        }

        Vec3 globalPosition = SableBridge.projectOut(serverLevel, be, Vec3.atCenterOf(pos));
        Vec3 velocity = SableBridge.velocityAt(serverLevel, be, globalPosition);
        if (velocity.lengthSqr() < 0.0001 && be.lastPosition != Vec3.ZERO) {
            velocity = globalPosition.subtract(be.lastPosition).scale(20.0 / 5.0);
        }
        be.lastPosition = globalPosition;

        Object subLevel = SableBridge.containingSubLevel(be);
        VehicleContact contact = new VehicleContact(
                be.vehicleId,
                serverLevel.dimension(),
                globalPosition,
                velocity,
                true,
                subLevel != null,
                SableBridge.subLevelId(subLevel).orElse(be.vehicleId),
                SableBridge.subLevelName(subLevel).orElse("Avionics Core"),
                24.0,
                (int) serverLevel.getGameTime()
        );
        VehicleContactRegistry.upsert(contact);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putUUID("VehicleId", vehicleId);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.hasUUID("VehicleId")) {
            vehicleId = tag.getUUID("VehicleId");
        }
    }
}
