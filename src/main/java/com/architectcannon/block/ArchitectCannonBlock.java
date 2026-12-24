
package com.architectcannon.block;

import com.architectcannon.block.entity.ArchitectCannonBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ArchitectCannonBlock extends BaseEntityBlock {

    public static final MapCodec<ArchitectCannonBlock> CODEC =
            simpleCodec(ArchitectCannonBlock::new);

    public ArchitectCannonBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArchitectCannonBlockEntity(pos, state);
    }


    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof ArchitectCannonBlockEntity cannon) {

            if (cannon.getSchematicId().isEmpty()) {

                cannon.setStatus(ArchitectCannonBlockEntity.CannonStatus.BUILDING);
                cannon.setCompletedBlocks(1234);
                cannon.setSchematicId("test_schematic");

                player.sendSystemMessage(
                        Component.literal("Architect Cannon : données de test enregistrées !")
                );

            } else {

                player.sendSystemMessage(
                        Component.literal(
                                "Sauvegarde : "
                                        + cannon.getStatus()
                                        + " | Blocs : "
                                        + cannon.getCompletedBlocks()
                                        + " | Schématique : "
                                        + cannon.getSchematicId()
                        )
                );
            }
        }

        return InteractionResult.SUCCESS;
    }
}
