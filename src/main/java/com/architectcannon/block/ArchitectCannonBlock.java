package com.architectcannon.block;

import com.architectcannon.block.entity.ArchitectCannonBlockEntity;
import com.architectcannon.block.entity.ModBlockEntities;
import com.architectcannon.menu.ArchitectCannonMenu;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ArchitectCannonBlock extends BaseEntityBlock {

    public static final MapCodec<ArchitectCannonBlock> CODEC =
            simpleCodec(ArchitectCannonBlock::new);

    public ArchitectCannonBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArchitectCannonBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide()) {
            return null;
        }

        if (type == ModBlockEntities.ARCHITECT_CANNON.get()) {
            return (BlockEntityTicker<T>)
                    (BlockEntityTicker<ArchitectCannonBlockEntity>)
                            ArchitectCannonBlockEntity::serverTick;
        }

        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof ArchitectCannonBlockEntity cannon)) {
            return InteractionResult.PASS;
        }

        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, inventory, user) ->
                                new ArchitectCannonMenu(
                                        containerId,
                                        inventory,
                                        cannon,
                                        pos
                                ),
                        Component.literal("Architect Cannon")
                ),
                buffer -> buffer.writeBlockPos(pos)
        );

        return InteractionResult.SUCCESS;
    }
}