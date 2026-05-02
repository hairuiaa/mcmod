package com.hairuiaa.aeromissiles.content;

import com.hairuiaa.aeromissiles.AeroMissiles;
import com.hairuiaa.aeromissiles.content.entity.ActiveRadarMissileEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AeroEntityTypes {
    private AeroEntityTypes() {
    }

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, AeroMissiles.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ActiveRadarMissileEntity>> ACTIVE_RADAR_MISSILE =
            ENTITY_TYPES.register("active_radar_missile", () -> EntityType.Builder
                    .of(ActiveRadarMissileEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .build("active_radar_missile"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
