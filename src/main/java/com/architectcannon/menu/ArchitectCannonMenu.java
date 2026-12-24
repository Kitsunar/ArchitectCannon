package com.architectcannon.menu;

import com.architectcannon.block.ModBlocks;
import com.architectcannon.block.entity.ArchitectCannonBlockEntity;
import com.architectcannon.item.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;

public class ArchitectCannonMenu extends AbstractContainerMenu {

    private final ContainerLevelAccess access;
    private final BlockPos pos;
    private final ArchitectCannonBlockEntity cannon;
    private final ContainerData data;

    // Constructeur client
    public ArchitectCannonMenu(
            int containerId,
            Inventory playerInventory,
            RegistryFriendlyByteBuf buffer
    ) {
        this(
                containerId,
                playerInventory,
                new SimpleContainer(3),
                ContainerLevelAccess.NULL,
                buffer.readBlockPos(),
                null,
                new SimpleContainerData(3)
        );
    }

    // Constructeur serveur
    public ArchitectCannonMenu(
            int containerId,
            Inventory playerInventory,
            ArchitectCannonBlockEntity cannon,
            BlockPos pos
    ) {
        this(
                containerId,
                playerInventory,
                cannon,
                ContainerLevelAccess.create(cannon.getLevel(), pos),
                pos,
                cannon,
                createData(cannon)
        );
    }

    private ArchitectCannonMenu(
            int containerId,
            Inventory playerInventory,
            Container container,
            ContainerLevelAccess access,
            BlockPos pos,
            ArchitectCannonBlockEntity cannon,
            ContainerData data
    ) {
        super(ModMenuTypes.ARCHITECT_CANNON.get(), containerId);

        checkContainerSize(container, 3);

        this.access = access;
        this.pos = pos;
        this.cannon = cannon;
        this.data = data;

        // SLOT 1 : SCHEMA
        addSlot(new Slot(container, 0, 42, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.SHEMAS_UPLOAD.get());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // SLOT 2 : CLIP BOARD
        addSlot(new Slot(container, 1, 142, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.CLIP_BOARD.get());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // SLOT 3 : GUNPOWDER
        addSlot(new Slot(container, 2, 242, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.GUNPOWDER);
            }
        });

        addDataSlots(data);

        // Inventaire du joueur
        // 3 rangées + barre rapide
        addStandardInventorySlots(playerInventory, 69, 163);
        // Applique le fond de slot vanilla à tout l'inventaire du joueur.
        for (int i = 3; i < slots.size(); i++) {
            slots.get(i).setBackground(
                    Identifier.withDefaultNamespace("container/slot")
            );
        }
    }

    private static ContainerData createData(
            ArchitectCannonBlockEntity cannon
    ) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> (int) Math.min(
                            Integer.MAX_VALUE,
                            cannon.getCompletedBlocks()
                    );
                    case 1 -> (int) Math.min(
                            Integer.MAX_VALUE,
                            cannon.getTotalBlocks()
                    );
                    case 2 -> cannon.getStatus().ordinal();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                // Calculé par le serveur
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
    }

    public int getCompletedBlocks() {
        return data.get(0);
    }

    public int getTotalBlocks() {
        return data.get(1);
    }

    public int getStatusId() {
        return data.get(2);
    }

    public BlockPos getBlockPos() {
        return pos;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (cannon == null || player.level().isClientSide()) {
            return false;
        }

        switch (id) {
            case 0 -> {
                if (cannon.getStatus()
                        == ArchitectCannonBlockEntity.CannonStatus.BUILDING
                        || cannon.getStatus()
                        == ArchitectCannonBlockEntity.CannonStatus.PAUSED) {
                    return false;
                }

                return cannon.startTestConstruction(player.level());
            }

            case 1 -> {
                if (cannon.getStatus()
                        == ArchitectCannonBlockEntity.CannonStatus.BUILDING) {
                    cannon.pauseConstruction();
                    return true;
                }

                if (cannon.getStatus()
                        == ArchitectCannonBlockEntity.CannonStatus.PAUSED) {
                    cannon.resumeConstruction();
                    return true;
                }

                return false;
            }

            case 2 -> {
                cannon.stopConstruction();
                return true;
            }

            default -> {
                return false;
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;

        if (index < 0 || index >= slots.size()) {
            return empty;
        }

        Slot slot = slots.get(index);

        if (!slot.hasItem()) {
            return empty;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < 3) {
            if (!moveItemStackTo(stack, 3, 39, true)) {
                return empty;
            }
        } else {
            boolean moved = false;

            if (stack.is(ModItems.SHEMAS_UPLOAD.get())) {
                moved = moveItemStackTo(stack, 0, 1, false);
            } else if (stack.is(ModItems.CLIP_BOARD.get())) {
                moved = moveItemStackTo(stack, 1, 2, false);
            } else if (stack.is(Items.GUNPOWDER)) {
                moved = moveItemStackTo(stack, 2, 3, false);
            }

            if (!moved) {
                return empty;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        if (cannon == null) {
            return true;
        }

        return stillValid(
                access,
                player,
                ModBlocks.ARCHITECT_CANNON.get()
        );
    }
}