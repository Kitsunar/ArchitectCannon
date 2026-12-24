package com.architectcannon.client;

import com.architectcannon.block.entity.ArchitectCannonBlockEntity;
import com.architectcannon.menu.ArchitectCannonMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ArchitectCannonScreen
        extends AbstractContainerScreen<ArchitectCannonMenu> {

    private static final int PANEL = 0xFF17191D;
    private static final int BORDER = 0xFF454A52;
    private static final int GREEN = 0xFF55D879;
    private static final int BAR_BACKGROUND = 0xFF30343A;

    public ArchitectCannonScreen(
            ArchitectCannonMenu menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title, 300, 220);

        this.titleLabelX = 12;
        this.titleLabelY = 10;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 108;
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(
                Button.builder(
                        Component.literal("DEMARRER"),
                        button -> sendCommand(0)
                ).bounds(leftPos + 18, topPos + 78, 80, 20).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("PAUSE / REPRISE"),
                        button -> sendCommand(1)
                ).bounds(leftPos + 110, topPos + 78, 80, 20).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("ARRETER"),
                        button -> sendCommand(2)
                ).bounds(leftPos + 202, topPos + 78, 80, 20).build()
        );
    }

    private void sendCommand(int command) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(
                    menu.containerId,
                    command
            );
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        graphics.fill(
                leftPos,
                topPos,
                leftPos + imageWidth,
                topPos + imageHeight,
                PANEL
        );

        graphics.outline(
                leftPos,
                topPos,
                imageWidth,
                imageHeight,
                BORDER
        );

        super.extractRenderState(
                graphics,
                mouseX,
                mouseY,
                partialTick
        );

        graphics.text(
                font,
                "SHEMAS UPLOAD",
                leftPos + 15,
                topPos + 27,
                0xFFFFFFFF
        );

        graphics.text(
                font,
                "CLIP BOARD",
                leftPos + 125,
                topPos + 27,
                0xFFFFFFFF
        );

        graphics.text(
                font,
                "GUNPOWDER",
                leftPos + 231,
                topPos + 27,
                0xFFFFFFFF
        );

        graphics.text(
                font,
                "PROGRESSION",
                leftPos + 12,
                topPos + 105,
                0xFFFFFFFF
        );

        int completed = menu.getCompletedBlocks();
        int total = menu.getTotalBlocks();

        float progress = total <= 0
                ? 0.0F
                : Math.min(1.0F, (float) completed / total);

        int barX = leftPos + 110;
        int barY = topPos + 104;
        int barWidth = 175;

        graphics.fill(
                barX,
                barY,
                barX + barWidth,
                barY + 9,
                BAR_BACKGROUND
        );

        graphics.fill(
                barX,
                barY,
                barX + (int) (barWidth * progress),
                barY + 9,
                GREEN
        );

        graphics.text(
                font,
                completed + " / " + total + " blocs",
                leftPos + 110,
                topPos + 115,
                0xFFFFFFFF
        );

        graphics.text(
                font,
                "STATUT : " + getStatusText(),
                leftPos + 12,
                topPos + 96,
                GREEN
        );
    }

    private String getStatusText() {
        int status = menu.getStatusId();

        if (status < 0
                || status >= ArchitectCannonBlockEntity.CannonStatus.values().length) {
            return "INCONNU";
        }

        return switch (
                ArchitectCannonBlockEntity.CannonStatus.values()[status]
                ) {
            case IDLE -> "INACTIF";
            case BUILDING -> "CONSTRUCTION";
            case PAUSED -> "EN PAUSE";
            case WAITING -> "EN ATTENTE";
            case COMPLETED -> "TERMINE";
            case ERROR -> "ERREUR";
        };
    }
}