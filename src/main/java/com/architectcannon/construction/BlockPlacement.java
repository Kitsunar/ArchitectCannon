package com.architectcannon.construction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

public class BlockPlacement {

    private final BlockPos position;
    private final BlockState blockState;
    private PlacementStatus status = PlacementStatus.PENDING;

    public BlockPlacement(BlockPos position, BlockState blockState) {
        this.position = Objects.requireNonNull(position);
        this.blockState = Objects.requireNonNull(blockState);
    }

    public BlockPos getPosition() {
        return position;
    }

    public BlockState getBlockState() {
        return blockState;
    }

    public PlacementStatus getStatus() {
        return status;
    }

    public void setStatus(PlacementStatus status) {
        this.status = Objects.requireNonNull(status);
    }
}