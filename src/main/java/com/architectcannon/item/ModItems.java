
package com.architectcannon.item;

import com.architectcannon.ExampleMod;
import com.architectcannon.block.ModBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ExampleMod.MODID);

    public static final DeferredItem<BlockItem> ARCHITECT_CANNON =
            ITEMS.registerSimpleBlockItem("architect_cannon", ModBlocks.ARCHITECT_CANNON);

    public static final DeferredItem<Item> SHEMAS_UPLOAD =
            ITEMS.registerSimpleItem("shemas_upload");

    public static final DeferredItem<Item> EMPTY_SHEMA =
            ITEMS.registerSimpleItem("empty_shema");

    public static final DeferredItem<Item> CLIP_BOARD =
            ITEMS.registerSimpleItem("clip_board");

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExampleMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARCHITECT_CANNON_TAB =
            CREATIVE_MODE_TABS.register("main", () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.architectcannon"))
                            .icon(() -> ARCHITECT_CANNON.get().getDefaultInstance())
                            .displayItems((parameters, output) -> {
                                output.accept(ARCHITECT_CANNON.get());
                                output.accept(SHEMAS_UPLOAD.get());
                                output.accept(EMPTY_SHEMA.get());
                                output.accept(CLIP_BOARD.get());
                            })
                            .build()
            );

    private ModItems() {
    }
}
