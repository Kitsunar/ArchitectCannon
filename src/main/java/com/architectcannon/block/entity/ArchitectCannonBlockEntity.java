
package com.architectcannon.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ArchitectCannonBlockEntity extends BlockEntity {

    public enum CannonStatus {
        IDLE,
        BUILDING,
        PAUSED,
        WAITING
    }

    private CannonStatus status = CannonStatus.IDLE;

    private long completedBlocks = 0;

    private String schematicId = "";

    public ArchitectCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCHITECT_CANNON.get(), pos, state);
    }

    // Save data
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.putString("Status", status.name());
        output.putLong("CompletedBlocks", completedBlocks);
        output.putString("SchematicId", schematicId);
    }

    // Load data
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        String savedStatus = input.getStringOr("Status", "IDLE");

        try {
            status = CannonStatus.valueOf(savedStatus);
        } catch (IllegalArgumentException exception) {
            status = CannonStatus.IDLE;
        }

        completedBlocks = Math.max(
                0L,
                input.getLongOr("CompletedBlocks", 0L)
        );

        schematicId = input.getStringOr("SchematicId", "");
    }

    // Getters

    public CannonStatus getStatus() {
        return status;
    }

    public long getCompletedBlocks() {
        return completedBlocks;
    }

    public String getSchematicId() {
        return schematicId;
    }

    // Setters

    public void setStatus(CannonStatus status) {
        this.status = status;
        setChanged();
    }

    public void setCompletedBlocks(long completedBlocks) {
        this.completedBlocks = Math.max(0L, completedBlocks);
        setChanged();
    }

    public void setSchematicId(String schematicId) {
        this.schematicId = schematicId == null ? "" : schematicId;
        setChanged();
    }
}
