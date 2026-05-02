package com.hairuiaa.aeromissiles.content.block;

import com.hairuiaa.aeromissiles.content.AeroBlocks;
import com.hairuiaa.aeromissiles.content.AeroItems;
import com.hairuiaa.aeromissiles.content.blockentity.HardpointBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class HardpointBlock extends DirectionalEntityBlock {
    public static final MapCodec<HardpointBlock> CODEC = simpleCodec(HardpointBlock::new);

    public HardpointBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HardpointBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HardpointBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(AeroItems.ACTIVE_RADAR_MISSILE.get()) && level.getBlockEntity(pos) instanceof HardpointBlockEntity hardpoint) {
            if (!level.isClientSide && hardpoint.loadMissile()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof HardpointBlockEntity hardpoint) {
            hardpoint.fire(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, AeroBlocks.HARDPOINT_BE.get(), HardpointBlockEntity::serverTick);
    }
}
