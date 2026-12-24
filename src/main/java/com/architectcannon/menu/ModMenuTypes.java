package com.architectcannon.menu;

import com.architectcannon.ExampleMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ExampleMod.MODID);

    public static final Supplier<MenuType<ArchitectCannonMenu>> ARCHITECT_CANNON =
            MENUS.register(
                    "architect_cannon",
                    () -> IMenuTypeExtension.create(ArchitectCannonMenu::new)
            );

    private ModMenuTypes() {
    }
}