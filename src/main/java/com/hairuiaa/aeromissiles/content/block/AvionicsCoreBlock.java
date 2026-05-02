package com.hairuiaa.aeromissiles.content.block;

import com.hairuiaa.aeromissiles.content.AeroBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class AvionicsCoreBlock extends DirectionalEntityBlock {
    public static final MapCodec<AvionicsCoreBlock> CODEC = simpleCodec(AvionicsCoreBlock::new);

    public AvionicsCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends AvionicsCoreBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new com.hairuiaa.aeromissiles.content.blockentity.AvionicsCoreBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, AeroBlocks.AVIONICS_CORE_BE.get(), com.hairuiaa.aeromissiles.content.blockentity.AvionicsCoreBlockEntity::serverTick);
    }
}
