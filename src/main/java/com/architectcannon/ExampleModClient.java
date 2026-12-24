package com.architectcannon;

import com.architectcannon.client.ArchitectCannonScreen;
import com.architectcannon.menu.ModMenuTypes;

import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ExampleMod.MODID, dist = Dist.CLIENT)
public class ExampleModClient {

    public ExampleModClient(
            IEventBus modEventBus,
            ModContainer container
    ) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new
        );

        modEventBus.addListener(this::registerScreens);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(
                ModMenuTypes.ARCHITECT_CANNON.get(),
                ArchitectCannonScreen::new
        );
    }
}