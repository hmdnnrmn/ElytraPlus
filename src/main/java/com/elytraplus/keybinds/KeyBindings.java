package com.elytraplus.keybinds;

import com.elytraplus.config.ElytraPlusConfig;
import com.elytraplus.ElytraPlus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyMapping TOGGLE_MOD;
    public static KeyMapping TOGGLE_INFINITE_FLIGHT;
    public static KeyMapping TOGGLE_SPEED_BOOST;
    public static KeyMapping TOGGLE_BETTER_CONTROL;
    public static KeyMapping TOGGLE_FLIGHT_STATUS;

    @Mod.EventBusSubscriber(modid = ElytraPlus.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class KeyRegistration {
        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            TOGGLE_MOD = new KeyMapping(
                    "key.elytraplus.toggle_mod",
                    GLFW.GLFW_KEY_R,
                    "key.categories.elytraplus"
            );
            
            TOGGLE_INFINITE_FLIGHT = new KeyMapping(
                    "key.elytraplus.toggle_infinite_flight",
                    GLFW.GLFW_KEY_F,
                    "key.categories.elytraplus"
            );
            
            TOGGLE_SPEED_BOOST = new KeyMapping(
                    "key.elytraplus.toggle_speed_boost",
                    GLFW.GLFW_KEY_G,
                    "key.categories.elytraplus"
            );
            
            TOGGLE_BETTER_CONTROL = new KeyMapping(
                    "key.elytraplus.toggle_better_control",
                    GLFW.GLFW_KEY_H,
                    "key.categories.elytraplus"
            );
            
            TOGGLE_FLIGHT_STATUS = new KeyMapping(
                    "key.elytraplus.toggle_flight_status",
                    GLFW.GLFW_KEY_J,
                    "key.categories.elytraplus"
            );

            event.register(TOGGLE_MOD);
            event.register(TOGGLE_INFINITE_FLIGHT);
            event.register(TOGGLE_SPEED_BOOST);
            event.register(TOGGLE_BETTER_CONTROL);
            event.register(TOGGLE_FLIGHT_STATUS);
        }
    }

    @Mod.EventBusSubscriber(modid = ElytraPlus.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class KeyHandler {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            if (TOGGLE_MOD.consumeClick()) {
                toggleMod(mc);
            }
            
            if (TOGGLE_INFINITE_FLIGHT.consumeClick()) {
                toggleInfiniteFlight(mc);
            }
            
            if (TOGGLE_SPEED_BOOST.consumeClick()) {
                toggleSpeedBoost(mc);
            }
            
            if (TOGGLE_BETTER_CONTROL.consumeClick()) {
                toggleBetterControl(mc);
            }
            
            if (TOGGLE_FLIGHT_STATUS.consumeClick()) {
                toggleFlightStatus(mc);
            }
        }
    }

    public static void init() {
        // Keybind initialization is handled by the event
    }

    private static void saveConfig() {
        // Save the config to file
        ElytraPlusConfig.MOD_ENABLED.set(ElytraPlusConfig.modEnabled);
        ElytraPlusConfig.INFINITE_FLIGHT_ENABLED.set(ElytraPlusConfig.infiniteFlightEnabled);
        ElytraPlusConfig.FLIGHT_SPEED_MULTIPLIER.set(ElytraPlusConfig.flightSpeedMultiplier);
        ElytraPlusConfig.BETTER_CONTROL_ENABLED.set(ElytraPlusConfig.betterControlEnabled);
        ElytraPlusConfig.CONTROL_SENSITIVITY.set(ElytraPlusConfig.controlSensitivity);
        ElytraPlusConfig.HORIZONTAL_SPEED.set(ElytraPlusConfig.horizontalSpeed);
        ElytraPlusConfig.VERTICAL_SPEED.set(ElytraPlusConfig.verticalSpeed);
        ElytraPlusConfig.FALL_MULTIPLIER.set(ElytraPlusConfig.fallMultiplier);
        ElytraPlusConfig.SHOW_FLIGHT_STATUS.set(ElytraPlusConfig.showFlightStatus);
        ElytraPlusConfig.PARTICLE_EFFECTS.set(ElytraPlusConfig.particleEffects);
        ElytraPlusConfig.AUTO_LAND_ON_DAMAGE.set(ElytraPlusConfig.autoLandOnDamage);
        ElytraPlusConfig.MAX_FLIGHT_HEIGHT.set(ElytraPlusConfig.maxFlightHeight);
    }

    private static void toggleMod(Minecraft mc) {
        ElytraPlusConfig.modEnabled = !ElytraPlusConfig.modEnabled;
        saveConfig();
        mc.player.displayClientMessage(
                Component.literal("ElytraPlus: " + (ElytraPlusConfig.modEnabled ? "ENABLED" : "DISABLED")),
                true
        );
    }

    private static void toggleInfiniteFlight(Minecraft mc) {
        ElytraPlusConfig.infiniteFlightEnabled = !ElytraPlusConfig.infiniteFlightEnabled;
        saveConfig();
        mc.player.displayClientMessage(
                Component.literal("Infinite Flight: " + (ElytraPlusConfig.infiniteFlightEnabled ? "ON" : "OFF")),
                true
        );
    }

    private static void toggleSpeedBoost(Minecraft mc) {
        double currentSpeed = ElytraPlusConfig.flightSpeedMultiplier;
        double newSpeed = currentSpeed >= 3.0 ? 1.0 : currentSpeed + 0.5;
        ElytraPlusConfig.flightSpeedMultiplier = newSpeed;
        saveConfig();
        
        mc.player.displayClientMessage(
                Component.literal("Flight Speed: " + String.format("%.1fx", newSpeed)),
                true
        );
    }

    private static void toggleBetterControl(Minecraft mc) {
        ElytraPlusConfig.betterControlEnabled = !ElytraPlusConfig.betterControlEnabled;
        saveConfig();
        mc.player.displayClientMessage(
                Component.literal("Better Control: " + (ElytraPlusConfig.betterControlEnabled ? "ON" : "OFF")),
                true
        );
    }

    private static void toggleFlightStatus(Minecraft mc) {
        ElytraPlusConfig.showFlightStatus = !ElytraPlusConfig.showFlightStatus;
        saveConfig();
        mc.player.displayClientMessage(
                Component.literal("Flight Status Display: " + (ElytraPlusConfig.showFlightStatus ? "ON" : "OFF")),
                true
        );
    }
}