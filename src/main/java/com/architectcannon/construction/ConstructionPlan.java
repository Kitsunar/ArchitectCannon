package com.architectcannon.construction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConstructionPlan {

    private final List<BlockPlacement> placements = new ArrayList<>();
    private int placedBlocks = 0;

    public void addPlacement(BlockPlacement placement) {
        if (placement == null || placements.contains(placement)) {
            return;
        }

        placements.add(placement);
    }

    public List<BlockPlacement> getPlacements() {
        return Collections.unmodifiableList(placements);
    }

    public int getTotalBlocks() {
        return placements.size();
    }

    public int getPlacedBlocks() {
        return placedBlocks;
    }

    public int getRemainingBlocks() {
        return placements.size() - placedBlocks;
    }

    public List<BlockPlacement> getReadyPlacements() {
        return placements.stream()
                .filter(placement -> placement.getStatus() == PlacementStatus.READY)
                .toList();
    }

    public boolean reservePlacement(BlockPlacement placement) {
        if (placements.contains(placement)
                && placement.getStatus() == PlacementStatus.READY) {

            placement.setStatus(PlacementStatus.RESERVED);
            return true;
        }

        return false;
    }

    public void releasePlacement(BlockPlacement placement) {
        if (placements.contains(placement)
                && placement.getStatus() == PlacementStatus.RESERVED) {

            placement.setStatus(PlacementStatus.READY);
        }
    }

    public void markPlacementAsPlaced(BlockPlacement placement) {
        if (placements.contains(placement)
                && placement.getStatus() == PlacementStatus.RESERVED) {

            placement.setStatus(PlacementStatus.PLACED);
            placedBlocks++;
        }
    }
}