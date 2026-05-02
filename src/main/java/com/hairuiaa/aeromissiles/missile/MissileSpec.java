package com.hairuiaa.aeromissiles.missile;

public record MissileSpec(
        double boostAcceleration,
        int boostTicks,
        double cruiseSpeed,
        double maxTurnDegreesPerTick,
        double activeRange,
        double seekerRange,
        double seekerCosHalfAngle,
        int maxLifeTicks,
        float explosionPower
) {
    public static final MissileSpec DEFAULT_ACTIVE_RADAR = new MissileSpec(
            0.16,
            45,
            3.2,
            5.0,
            180.0,
            420.0,
            Math.cos(Math.toRadians(35.0)),
            20 * 30,
            4.0f
    );
}
