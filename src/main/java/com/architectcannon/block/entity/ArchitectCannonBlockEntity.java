package com.architectcannon.block.entity;

import com.architectcannon.construction.*;

import com.architectcannon.item.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ArchitectCannonBlockEntity extends BlockEntity implements Container {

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

    private final SimpleContainer inventory = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            ArchitectCannonBlockEntity.this.setChanged();
        }
    };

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

        inventory.storeAsItemList(
                output.list("Inventory", ItemStack.CODEC)
        );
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

        inventory.fromItemList(
                input.listOrEmpty("Inventory", ItemStack.CODEC)
        );
    }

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

    public void pauseConstruction() {
        constructionManager.pauseConstruction();
        updateCannonStatus();
        setChanged();
    }

    public void resumeConstruction() {
        constructionManager.resumeConstruction();
        updateCannonStatus();
        setChanged();
    }

    public void stopConstruction() {
        constructionManager.stopConstruction();

        status = CannonStatus.IDLE;
        completedBlocks = 0;
        tickCounter = 0;

        setChanged();
    }

    public void tickConstruction(Level level) {
        if (level.isClientSide()) {
            return;
        }

        if (constructionManager.getStatus()
                != ConstructionStatus.BUILDING) {
            return;
        }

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

    public long getTotalBlocks() {
        ConstructionPlan plan = constructionManager.getConstructionPlan();

        return plan == null ? 0 : plan.getTotalBlocks();
    }

    public String getSchematicId() {
        return schematicId;
    }

    public ConstructionManager getConstructionManager() {
        return constructionManager;
    }

    public Container getInventory() {
        return this;
    }

    // Inventaire du canon

    @Override
    public int getContainerSize() {
        return inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = inventory.removeItemNoUpdate(slot);
        setChanged();
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inventory.setItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.is(ModItems.SHEMAS_UPLOAD.get());
            case 1 -> stack.is(ModItems.CLIP_BOARD.get());
            case 2 -> stack.is(Items.GUNPOWDER);
            default -> false;
        };
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void clearContent() {
        inventory.clearContent();
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void setChanged() {
        super.setChanged();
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