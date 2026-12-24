package com.architectcannon.construction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class TestConstructionFactory {

    public ConstructionPlan create(Level level, BlockPos cannonPos) {
        ConstructionPlan plan = new ConstructionPlan();

        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 2; y++) {

                BlockPos target = cannonPos.offset(2 + x, y, 0);

                // Ne jamais remplacer un bloc déjà présent.
                if (!level.getBlockState(target).isAir()) {
                    continue;
                }

                var blockState = y == 0
                        ? Blocks.STONE.defaultBlockState()
                        : Blocks.OAK_PLANKS.defaultBlockState();

                BlockPlacement placement =
                        new BlockPlacement(target, blockState);

                placement.setStatus(PlacementStatus.READY);
                plan.addPlacement(placement);
            }
        }

        return plan;
    }
}