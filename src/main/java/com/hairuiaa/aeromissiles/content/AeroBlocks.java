package com.hairuiaa.aeromissiles.content;

import com.hairuiaa.aeromissiles.AeroMissiles;
import com.hairuiaa.aeromissiles.content.block.AvionicsCoreBlock;
import com.hairuiaa.aeromissiles.content.block.HardpointBlock;
import com.hairuiaa.aeromissiles.content.block.RadarBlock;
import com.hairuiaa.aeromissiles.content.blockentity.AvionicsCoreBlockEntity;
import com.hairuiaa.aeromissiles.content.blockentity.HardpointBlockEntity;
import com.hairuiaa.aeromissiles.content.blockentity.RadarBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AeroBlocks {
    private AeroBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AeroMissiles.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AeroMissiles.MOD_ID);

    public static final DeferredBlock<Block> AVIONICS_CORE = BLOCKS.register("avionics_core",
            () -> new AvionicsCoreBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f)));
    public static final DeferredBlock<Block> RADAR = BLOCKS.register("radar",
            () -> new RadarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f)));
    public static final DeferredBlock<Block> HARDPOINT = BLOCKS.register("hardpoint",
            () -> new HardpointBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f, 4.0f)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AvionicsCoreBlockEntity>> AVIONICS_CORE_BE =
            BLOCK_ENTITIES.register("avionics_core", () -> BlockEntityType.Builder.of(AvionicsCoreBlockEntity::new, AVIONICS_CORE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarBlockEntity>> RADAR_BE =
            BLOCK_ENTITIES.register("radar", () -> BlockEntityType.Builder.of(RadarBlockEntity::new, RADAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HardpointBlockEntity>> HARDPOINT_BE =
            BLOCK_ENTITIES.register("hardpoint", () -> BlockEntityType.Builder.of(HardpointBlockEntity::new, HARDPOINT.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
    }
}
