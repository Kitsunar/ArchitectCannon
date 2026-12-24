package com.architectcannon.client;

import com.architectcannon.block.entity.ArchitectCannonBlockEntity;
import com.architectcannon.menu.ArchitectCannonMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class ArchitectCannonScreen
        extends AbstractContainerScreen<ArchitectCannonMenu> {

    private static final int PANEL = 0xFF17191D;
    private static final int PANEL_LIGHT = 0xFF22262C;
    private static final int BORDER = 0xFF555D68;

    // Apparence des emplacements
    private static final int SLOT_BACKGROUND = 0xFF292D33;
    private static final int SLOT_BORDER = 0xFF626A75;

    private static final int GREEN = 0xFF55D879;
    private static final int BAR_BACKGROUND = 0xFF30343A;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB0B6BF;

    public ArchitectCannonScreen(
            ArchitectCannonMenu menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title, 300, 250);

        this.titleLabelX = 12;
        this.titleLabelY = 7;

        this.inventoryLabelX = 18;
        this.inventoryLabelY = 1000;
    }

    @Override
    protected void init() {
        super.init();

        // COMMANDES
        addRenderableWidget(
                Button.builder(
                        Component.literal("DEMARRER"),
                        button -> sendCommand(0)
                ).bounds(leftPos + 18, topPos + 77, 78, 20).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("PAUSE / REPRISE"),
                        button -> sendCommand(1)
                ).bounds(leftPos + 102, topPos + 77, 96, 20).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("ARRETER"),
                        button -> sendCommand(2)
                ).bounds(leftPos + 204, topPos + 77, 78, 20).build()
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
        // FOND GENERAL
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

        // PANNEAU SCHEMA
        drawPanel(graphics, 10, 18, 80, 52);

        // PANNEAU CLIP BOARD
        drawPanel(graphics, 110, 18, 80, 52);

        // PANNEAU POUDRE
        drawPanel(graphics, 210, 18, 80, 52);

        // PANNEAU COMMANDES
        drawPanel(graphics, 10, 74, 280, 27);

        // PANNEAU ETAT / PROGRESSION
        drawPanel(graphics, 10, 103, 280, 43);

        // PANNEAU INVENTAIRE
        drawPanel(graphics, 10, 149, 280, 94);

        // FONDS SOMBRES DES EMPLACEMENTS
        drawDarkSlots(graphics);

// RENDU NATIF MINECRAFT
// Minecraft dessine ensuite les slots, les objets et les quantités.
        super.extractRenderState(
                graphics,
                mouseX,
                mouseY,
                partialTick
        );

        // TITRES DES TROIS SLOTS
        graphics.text(
                font,
                "SCHEMA",
                leftPos + 30,
                topPos + 25,
                WHITE
        );

        graphics.text(
                font,
                "CLIP BOARD",
                leftPos + 116,
                topPos + 25,
                WHITE
        );

        graphics.text(
                font,
                "POUDRE",
                leftPos + 231,
                topPos + 25,
                WHITE
        );

        // SOUS-TITRES
        graphics.text(
                font,
                "IMPORT",
                leftPos + 31,
                topPos + 59,
                MUTED
        );

        graphics.text(
                font,
                "MATERIAUX",
                leftPos + 117,
                topPos + 59,
                MUTED
        );

        graphics.text(
                font,
                "CARBURANT",
                leftPos + 222,
                topPos + 59,
                MUTED
        );

        // ETAT DU CANON
        graphics.text(
                font,
                "ETAT :",
                leftPos + 18,
                topPos + 109,
                WHITE
        );

        graphics.text(
                font,
                getStatusText(),
                leftPos + 62,
                topPos + 109,
                getStatusColor()
        );

        // PROGRESSION
        graphics.text(
                font,
                "PROGRESSION",
                leftPos + 18,
                topPos + 128,
                WHITE
        );

        int completed = menu.getCompletedBlocks();
        int total = menu.getTotalBlocks();

        float progress = total <= 0
                ? 0.0F
                : Math.max(
                0.0F,
                Math.min(1.0F, (float) completed / total)
        );

        int barX = leftPos + 110;
        int barY = topPos + 127;
        int barWidth = 170;
        int barHeight = 9;

        graphics.fill(
                barX,
                barY,
                barX + barWidth,
                barY + barHeight,
                BAR_BACKGROUND
        );

        if (progress > 0.0F) {
            graphics.fill(
                    barX,
                    barY,
                    barX + (int) (barWidth * progress),
                    barY + barHeight,
                    GREEN
            );
        }

        graphics.text(
                font,
                completed + " / " + total + " blocs",
                leftPos + 110,
                topPos + 137,
                WHITE
        );

        // TITRE INVENTAIRE
        graphics.text(
                font,
                "INVENTAIRE DU JOUEUR",
                leftPos + 18,
                topPos + 151,
                WHITE
        );
    }

    /**
     * Applique le même fond sombre et le même contour
     * à tous les emplacements du canon et du joueur.
     */
    /**
     * Dessine uniquement les fonds des emplacements.
     * Le rendu des objets reste entièrement géré par Minecraft.
     */
    private void drawDarkSlots(GuiGraphicsExtractor graphics) {

        for (Slot slot : menu.slots) {

            int x = leftPos + slot.x;
            int y = topPos + slot.y;

            // Fond sombre
            graphics.fill(
                    x - 1,
                    y - 1,
                    x + 17,
                    y + 17,
                    SLOT_BACKGROUND
            );

            // Contour
            graphics.outline(
                    x - 1,
                    y - 1,
                    18,
                    18,
                    SLOT_BORDER
            );
        }
    }

    private void drawPanel(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height
    ) {
        graphics.fill(
                leftPos + x,
                topPos + y,
                leftPos + x + width,
                topPos + y + height,
                PANEL_LIGHT
        );

        graphics.outline(
                leftPos + x,
                topPos + y,
                width,
                height,
                BORDER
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

    private int getStatusColor() {
        int status = menu.getStatusId();

        if (status < 0
                || status >= ArchitectCannonBlockEntity.CannonStatus.values().length) {
            return MUTED;
        }

        return switch (
                ArchitectCannonBlockEntity.CannonStatus.values()[status]
                ) {
            case IDLE -> MUTED;
            case BUILDING -> GREEN;
            case PAUSED -> 0xFFFFC857;
            case WAITING -> 0xFFFFC857;
            case COMPLETED -> GREEN;
            case ERROR -> 0xFFFF5555;
        };
    }
}