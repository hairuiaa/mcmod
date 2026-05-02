package com.hairuiaa.aeromissiles.missile;

public final class MissileSpecs {
    private static volatile MissileSpec activeRadar = MissileSpec.DEFAULT_ACTIVE_RADAR;

    private MissileSpecs() {
    }

    public static MissileSpec activeRadar() {
        return activeRadar;
    }

    public static void setActiveRadar(MissileSpec spec) {
        activeRadar = spec;
    }
}
