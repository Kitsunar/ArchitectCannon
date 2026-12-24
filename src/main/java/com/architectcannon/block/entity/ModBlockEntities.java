
package com.architectcannon.block.entity;

import com.architectcannon.ExampleMod;
import com.architectcannon.block.ModBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExampleMod.MODID);

    public static final Supplier<BlockEntityType<ArchitectCannonBlockEntity>> ARCHITECT_CANNON =
            BLOCK_ENTITIES.register("architect_cannon",
                    () -> new BlockEntityType<>(
                            ArchitectCannonBlockEntity::new,
                            ModBlocks.ARCHITECT_CANNON.get()
                    )
            );

    private ModBlockEntities() {
    }
}
