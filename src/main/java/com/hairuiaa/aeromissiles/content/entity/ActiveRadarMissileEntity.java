package com.hairuiaa.aeromissiles.content.entity;

import com.hairuiaa.aeromissiles.content.AeroEntityTypes;
import com.hairuiaa.aeromissiles.missile.MissileSpec;
import com.hairuiaa.aeromissiles.missile.MissileSpecs;
import com.hairuiaa.aeromissiles.radar.VehicleContact;
import com.hairuiaa.aeromissiles.radar.VehicleContactRegistry;
import com.hairuiaa.aeromissiles.sable.SableBridge;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public final class ActiveRadarMissileEntity extends Entity {
    private UUID targetId;
    private int lifeTicks;
    private boolean activeSeeker;
    private Vec3 lastKnownTargetPosition = Vec3.ZERO;
    private Vec3 lastKnownTargetVelocity = Vec3.ZERO;

    public ActiveRadarMissileEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static ActiveRadarMissileEntity create(ServerLevel level, Vec3 position, Vec3 forward, Vec3 inheritedVelocity, UUID targetId) {
        ActiveRadarMissileEntity missile = new ActiveRadarMissileEntity(AeroEntityTypes.ACTIVE_RADAR_MISSILE.get(), level);
        missile.targetId = targetId;
        missile.setPos(position);
        missile.setDeltaMovement(inheritedVelocity.add(forward.normalize().scale(1.6)));
        missile.setYRot((float) (Math.atan2(forward.z, forward.x) * 180.0 / Math.PI) - 90.0f);
        missile.setXRot((float) (-(Math.atan2(forward.y, Math.sqrt(forward.x * forward.x + forward.z * forward.z)) * 180.0 / Math.PI)));
        return missile;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            integrateMovement();
            return;
        }

        lifeTicks++;
        MissileSpec spec = MissileSpecs.activeRadar();
        if (lifeTicks > spec.maxLifeTicks()) {
            discard();
            return;
        }

        updateGuidance(spec);
        HitResult hit = findCollision();
        if (hit.getType() != HitResult.Type.MISS) {
            detonate(hit.getLocation());
            return;
        }
        integrateMovement();
    }

    private void updateGuidance(MissileSpec spec) {
        if (!(level() instanceof ServerLevel serverLevel) || targetId == null) {
            return;
        }

        Optional<VehicleContact> contact = VehicleContactRegistry.get(serverLevel.dimension(), targetId);
        contact.ifPresent(vehicleContact -> {
            lastKnownTargetPosition = vehicleContact.position();
            lastKnownTargetVelocity = vehicleContact.velocity();
        });

        if (lifeTicks > 10 && lastKnownTargetPosition != Vec3.ZERO && position().distanceTo(lastKnownTargetPosition) <= spec.activeRange()) {
            activeSeeker = true;
        }

        if (activeSeeker && contact.isEmpty()) {
            contact = VehicleContactRegistry.nearest(serverLevel.dimension(), position(), spec.seekerRange(), true)
                    .filter(candidate -> inSeekerCone(candidate.position()));
            contact.ifPresent(vehicleContact -> targetId = vehicleContact.id());
        }

        Vec3 target = contact.map(VehicleContact::position)
                .orElse(lastKnownTargetPosition.add(lastKnownTargetVelocity.scale(Math.min(2.0, lifeTicks / 20.0))));
        if (target == Vec3.ZERO) {
            return;
        }

        Vec3 desired = target.subtract(position()).normalize();
        Vec3 current = getDeltaMovement().lengthSqr() > 0.001 ? getDeltaMovement().normalize() : desired;
        Vec3 steered = steerToward(current, desired, Math.toRadians(spec.maxTurnDegreesPerTick()));
        double targetSpeed = lifeTicks <= spec.boostTicks()
                ? Math.min(spec.cruiseSpeed(), getDeltaMovement().length() + spec.boostAcceleration())
                : spec.cruiseSpeed();
        setDeltaMovement(steered.scale(targetSpeed));
    }

    private boolean inSeekerCone(Vec3 target) {
        Vec3 velocity = getDeltaMovement();
        if (velocity.lengthSqr() < 0.001) {
            return true;
        }
        return target.subtract(position()).normalize().dot(velocity.normalize()) >= MissileSpecs.activeRadar().seekerCosHalfAngle();
    }

    private Vec3 steerToward(Vec3 current, Vec3 desired, double maxRadians) {
        double dot = Math.max(-1.0, Math.min(1.0, current.dot(desired)));
        double angle = Math.acos(dot);
        if (angle <= maxRadians || angle < 0.0001) {
            return desired;
        }
        double t = maxRadians / angle;
        return current.scale(1.0 - t).add(desired.scale(t)).normalize();
    }

    private HitResult findCollision() {
        Vec3 start = position();
        Vec3 end = start.add(getDeltaMovement());
        BlockHitResult blockHit = level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 entityEnd = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
        EntityHitResult entityHit = findEntityHit(start, entityEnd);
        if (entityHit != null) {
            return entityHit;
        }
        Optional<Vec3> subLevelBlockHit = SableBridge.firstSolidIncludingSubLevels(level(), start, entityEnd);
        if (subLevelBlockHit.isPresent()) {
            Vec3 hit = subLevelBlockHit.get();
            return new BlockHitResult(hit, net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.containing(hit), false);
        }
        return blockHit;
    }

    private EntityHitResult findEntityHit(Vec3 start, Vec3 end) {
        AABB bounds = getBoundingBox().expandTowards(getDeltaMovement()).inflate(0.8);
        Entity bestEntity = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : level().getEntities(this, bounds, entity -> entity.isAlive() && entity.isPickable())) {
            AABB inflated = entity.getBoundingBox().inflate(0.35);
            Optional<Vec3> clip = inflated.clip(start, end);
            if (clip.isPresent()) {
                double distance = start.distanceToSqr(clip.get());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestEntity = entity;
                }
            }
        }
        return bestEntity == null ? null : new EntityHitResult(bestEntity);
    }

    private void integrateMovement() {
        Vec3 movement = getDeltaMovement();
        setPos(position().add(movement));
        if (movement.lengthSqr() > 0.001) {
            setYRot((float) (Math.atan2(movement.z, movement.x) * 180.0 / Math.PI) - 90.0f);
            setXRot((float) (-(Math.atan2(movement.y, Math.sqrt(movement.x * movement.x + movement.z * movement.z)) * 180.0 / Math.PI)));
        }
    }

    private void detonate(Vec3 hitLocation) {
        gameEvent(GameEvent.EXPLODE);
        SableBridge.explode(level(), hitLocation, MissileSpecs.activeRadar().explosionPower());
        discard();
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        lifeTicks = tag.getInt("LifeTicks");
        activeSeeker = tag.getBoolean("ActiveSeeker");
        if (tag.hasUUID("TargetId")) {
            targetId = tag.getUUID("TargetId");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LifeTicks", lifeTicks);
        tag.putBoolean("ActiveSeeker", activeSeeker);
        if (targetId != null) {
            tag.putUUID("TargetId", targetId);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }
}
