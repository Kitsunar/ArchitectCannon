package com.architectcannon.construction;

public class PlacementSelector {

    public BlockPlacement selectNextPlacement(ConstructionPlan plan) {
        if (plan == null) {
            return null;
        }

        for (BlockPlacement placement : plan.getReadyPlacements()) {
            if (plan.reservePlacement(placement)) {
                return placement;
            }
        }

        return null;
    }
}