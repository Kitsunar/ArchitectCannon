
package com.architectcannon.block;

import com.architectcannon.ExampleMod;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ExampleMod.MODID);

    public static final DeferredBlock<ArchitectCannonBlock> ARCHITECT_CANNON =
            BLOCKS.registerBlock(
                    "architect_cannon",
                    ArchitectCannonBlock::new,
                    properties -> properties.strength(3.5f)
            );

    private ModBlocks() {
    }
}
