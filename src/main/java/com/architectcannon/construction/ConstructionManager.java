package com.architectcannon.construction;

public class ConstructionManager {

    private ConstructionPlan constructionPlan;
    private ConstructionStatus status = ConstructionStatus.IDLE;

    public void startConstruction(ConstructionPlan plan) {
        constructionPlan = plan;

        if (plan == null || plan.getTotalBlocks() == 0) {
            status = ConstructionStatus.ERROR;
            return;
        }

        if (plan.getRemainingBlocks() == 0) {
            status = ConstructionStatus.COMPLETED;
            return;
        }

        status = ConstructionStatus.BUILDING;
    }

    public void pauseConstruction() {
        if (status == ConstructionStatus.BUILDING) {
            status = ConstructionStatus.PAUSED;
        }
    }

    public void resumeConstruction() {
        if (status == ConstructionStatus.PAUSED) {
            if (constructionPlan == null) {
                status = ConstructionStatus.ERROR;
            } else if (constructionPlan.getRemainingBlocks() == 0) {
                status = ConstructionStatus.COMPLETED;
            } else {
                status = ConstructionStatus.BUILDING;
            }
        }
    }

    public void stopConstruction() {
        constructionPlan = null;
        status = ConstructionStatus.IDLE;
    }

    public void failConstruction() {
        status = ConstructionStatus.ERROR;
    }

    public void updateProgress() {
        if (constructionPlan == null) {
            return;
        }

        if (constructionPlan.getRemainingBlocks() == 0
                && status == ConstructionStatus.BUILDING) {
            status = ConstructionStatus.COMPLETED;
        }
    }

    public ConstructionPlan getConstructionPlan() {
        return constructionPlan;
    }

    public ConstructionStatus getStatus() {
        return status;
    }
}