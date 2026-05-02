package com.hairuiaa.aeromissiles.missile;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hairuiaa.aeromissiles.AeroMissiles;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public final class MissileSpecReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();
    private static final ResourceLocation ACTIVE_RADAR = ResourceLocation.fromNamespaceAndPath(AeroMissiles.MOD_ID, "active_radar_missile");

    public MissileSpecReloadListener() {
        super(GSON, "missiles");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager resourceManager, ProfilerFiller profiler) {
        MissileSpec spec = MissileSpec.DEFAULT_ACTIVE_RADAR;
        JsonElement element = resources.get(ACTIVE_RADAR);
        if (element != null && element.isJsonObject()) {
            spec = parse(element.getAsJsonObject(), spec);
        }
        MissileSpecs.setActiveRadar(spec);
        AeroMissiles.LOGGER.info("Loaded active radar missile spec: {}", spec);
    }

    private static MissileSpec parse(JsonObject json, MissileSpec fallback) {
        return new MissileSpec(
                GsonHelper.getAsDouble(json, "boost_acceleration", fallback.boostAcceleration()),
                GsonHelper.getAsInt(json, "boost_ticks", fallback.boostTicks()),
                GsonHelper.getAsDouble(json, "cruise_speed", fallback.cruiseSpeed()),
                GsonHelper.getAsDouble(json, "max_turn_degrees_per_tick", fallback.maxTurnDegreesPerTick()),
                GsonHelper.getAsDouble(json, "active_range", fallback.activeRange()),
                GsonHelper.getAsDouble(json, "seeker_range", fallback.seekerRange()),
                Math.cos(Math.toRadians(GsonHelper.getAsDouble(json, "seeker_half_angle_degrees", Math.toDegrees(Math.acos(fallback.seekerCosHalfAngle()))))),
                GsonHelper.getAsInt(json, "max_life_ticks", fallback.maxLifeTicks()),
                GsonHelper.getAsFloat(json, "explosion_power", fallback.explosionPower())
        );
    }
}
