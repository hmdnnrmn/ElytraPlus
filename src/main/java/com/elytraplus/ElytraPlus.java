package com.elytraplus;

import com.elytraplus.config.ElytraPlusConfig;
import com.elytraplus.events.ElytraFlightHandler;
import com.elytraplus.keybinds.KeyBindings;
import com.elytraplus.commands.ElytraPlusCommands;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

@Mod(ElytraPlus.MODID)
public class ElytraPlus {
    public static final String MODID = "elytraplus";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ElytraPlus() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register the setup method for modloading
        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::doClientStuff);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);

        // Register config
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ElytraPlusConfig.SPEC);
    }

    private void setup(final FMLCommonSetupEvent event) {
        LOGGER.info("ElytraPlus setup starting...");
        // NetworkHandler.init(); // Removed - client-side only mod
        LOGGER.info("ElytraPlus setup complete!");
    }

    private void doClientStuff(final FMLClientSetupEvent event) {
        LOGGER.info("ElytraPlus client setup starting...");
        KeyBindings.init();
        LOGGER.info("ElytraPlus client setup complete!");
    }

    private void registerCommands(RegisterCommandsEvent event) {
        ElytraPlusCommands.register(event.getDispatcher());
    }
}
