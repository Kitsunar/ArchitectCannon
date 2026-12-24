package com.architectcannon.block.entity;

import com.architectcannon.construction.*;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.architectcannon.construction.ConstructionStatus;

public class ArchitectCannonBlockEntity extends BlockEntity {

    public enum CannonStatus {
        IDLE,
        BUILDING,
        PAUSED,
        WAITING,
        COMPLETED,
        ERROR
    }

    private CannonStatus status = CannonStatus.IDLE;

    private long completedBlocks = 0;

    private String schematicId = "";

    // Gestionnaire temporaire du moteur de construction.
    private final ConstructionManager constructionManager =
            new ConstructionManager();

    private final PlacementSelector placementSelector =
            new PlacementSelector();

    private final TestConstructionFactory testConstructionFactory =
            new TestConstructionFactory();

    private int tickCounter = 0;

    public ArchitectCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCHITECT_CANNON.get(), pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.putString("Status", status.name());
        output.putLong("CompletedBlocks", completedBlocks);
        output.putString("SchematicId", schematicId);
    }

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

    /**
     * Démarre la structure de test à côté du canon.
     */
    public boolean startTestConstruction(Level level) {
        ConstructionPlan plan =
                testConstructionFactory.create(level, worldPosition);

        constructionManager.startConstruction(plan);

        if (constructionManager.getStatus() == ConstructionStatus.ERROR) {
            status = CannonStatus.ERROR;
            setChanged();
            return false;
        }

        completedBlocks = 0;
        schematicId = "test_structure";
        status = CannonStatus.BUILDING;
        tickCounter = 0;

        setChanged();
        return true;
    }

    /**
     * Appelé par le ticker serveur.
     */
    public void tickConstruction(Level level) {
        if (level.isClientSide()) {
            return;
        }

        if (constructionManager.getStatus()
                != com.architectcannon.construction.ConstructionStatus.BUILDING) {
            return;
        }

        // Laisser un petit délai entre chaque bloc pour visualiser la construction.
        tickCounter++;

        if (tickCounter < 4) {
            return;
        }

        tickCounter = 0;

        ConstructionPlan plan =
                constructionManager.getConstructionPlan();

        if (plan == null) {
            constructionManager.failConstruction();
            status = CannonStatus.ERROR;
            setChanged();
            return;
        }

        BlockPlacement placement =
                placementSelector.selectNextPlacement(plan);

        if (placement == null) {
            constructionManager.updateProgress();
            updateCannonStatus();
            setChanged();
            return;
        }

        BlockPos target = placement.getPosition();

        // Nouvelle vérification pour éviter d'écraser un bloc posé entre-temps.
        if (!level.getBlockState(target).isAir()) {
            placement.setStatus(PlacementStatus.BLOCKED);
            constructionManager.failConstruction();
            status = CannonStatus.ERROR;
            setChanged();
            return;
        }

        boolean placed = level.setBlock(
                target,
                placement.getBlockState(),
                3
        );

        if (placed) {
            plan.markPlacementAsPlaced(placement);
            completedBlocks = plan.getPlacedBlocks();
            constructionManager.updateProgress();
            updateCannonStatus();
        } else {
            placement.setStatus(PlacementStatus.ERROR);
            constructionManager.failConstruction();
            status = CannonStatus.ERROR;
        }

        setChanged();
    }

    private void updateCannonStatus() {
        switch (constructionManager.getStatus()) {
            case BUILDING -> status = CannonStatus.BUILDING;
            case COMPLETED -> status = CannonStatus.COMPLETED;
            case ERROR -> status = CannonStatus.ERROR;
            case PAUSED -> status = CannonStatus.PAUSED;
            default -> status = CannonStatus.WAITING;
        }
    }

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            ArchitectCannonBlockEntity cannon
    ) {
        if (!level.isClientSide()) {
            cannon.tickConstruction(level);
        }
    }

    public CannonStatus getStatus() {
        return status;
    }

    public long getCompletedBlocks() {
        return completedBlocks;
    }

    public String getSchematicId() {
        return schematicId;
    }

    public ConstructionManager getConstructionManager() {
        return constructionManager;
    }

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