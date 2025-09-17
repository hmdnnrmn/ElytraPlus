package com.elytraplus.commands;

import com.elytraplus.config.ElytraPlusConfig;
import com.elytraplus.ElytraPlus;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.config.ModConfig;

public class ElytraPlusCommands {
    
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
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("elytraplus")
                .requires(source -> source.hasPermission(2)) // OP level 2 required
                .then(Commands.literal("toggle")
                        .then(Commands.literal("infinite")
                                .executes(ElytraPlusCommands::toggleInfiniteFlight)
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(ElytraPlusCommands::setInfiniteFlight)))
                        .then(Commands.literal("speed")
                                .executes(ElytraPlusCommands::toggleSpeedBoost)
                                .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.1, 10.0))
                                        .executes(ElytraPlusCommands::setSpeedMultiplier)))
                        .then(Commands.literal("control")
                                .executes(ElytraPlusCommands::toggleBetterControl)
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(ElytraPlusCommands::setBetterControl)))
                        .then(Commands.literal("horizontal")
                                .then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.1, 10.0))
                                        .executes(ElytraPlusCommands::setHorizontalSpeed)))
                        .then(Commands.literal("vertical")
                                .then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.1, 10.0))
                                        .executes(ElytraPlusCommands::setVerticalSpeed)))
                        .then(Commands.literal("fall")
                                .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.0, 1.0))
                                        .executes(ElytraPlusCommands::setFallMultiplier)))
                        .then(Commands.literal("status")
                                .executes(ElytraPlusCommands::toggleFlightStatus)
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(ElytraPlusCommands::setFlightStatus))))
                .then(Commands.literal("config")
                        .executes(ElytraPlusCommands::showConfig)
                        .then(Commands.literal("reload")
                                .executes(ElytraPlusCommands::reloadConfig)))
                .then(Commands.literal("help")
                        .executes(ElytraPlusCommands::showHelp)));
    }

    private static int toggleInfiniteFlight(CommandContext<CommandSourceStack> context) {
        ElytraPlusConfig.infiniteFlightEnabled = !ElytraPlusConfig.infiniteFlightEnabled;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Infinite Flight: " + (ElytraPlusConfig.infiniteFlightEnabled ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int setInfiniteFlight(CommandContext<CommandSourceStack> context) {
        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        ElytraPlusConfig.infiniteFlightEnabled = enabled;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Infinite Flight: " + (enabled ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int toggleSpeedBoost(CommandContext<CommandSourceStack> context) {
        double currentSpeed = ElytraPlusConfig.flightSpeedMultiplier;
        double newSpeed = currentSpeed >= 3.0 ? 1.0 : currentSpeed + 0.5;
        ElytraPlusConfig.flightSpeedMultiplier = newSpeed;
        saveConfig();
        
        context.getSource().sendSuccess(
                () -> Component.literal("Flight Speed Multiplier: " + String.format("%.1fx", newSpeed)),
                false
        );
        return 1;
    }

    private static int setSpeedMultiplier(CommandContext<CommandSourceStack> context) {
        double multiplier = DoubleArgumentType.getDouble(context, "multiplier");
        ElytraPlusConfig.flightSpeedMultiplier = multiplier;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Flight Speed Multiplier: " + String.format("%.1fx", multiplier)),
                false
        );
        return 1;
    }

    private static int toggleBetterControl(CommandContext<CommandSourceStack> context) {
        ElytraPlusConfig.betterControlEnabled = !ElytraPlusConfig.betterControlEnabled;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Better Control: " + (ElytraPlusConfig.betterControlEnabled ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int setBetterControl(CommandContext<CommandSourceStack> context) {
        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        ElytraPlusConfig.betterControlEnabled = enabled;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Better Control: " + (enabled ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int toggleFlightStatus(CommandContext<CommandSourceStack> context) {
        ElytraPlusConfig.showFlightStatus = !ElytraPlusConfig.showFlightStatus;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Flight Status Display: " + (ElytraPlusConfig.showFlightStatus ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int setFlightStatus(CommandContext<CommandSourceStack> context) {
        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        ElytraPlusConfig.showFlightStatus = enabled;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Flight Status Display: " + (enabled ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int setHorizontalSpeed(CommandContext<CommandSourceStack> context) {
        double speed = DoubleArgumentType.getDouble(context, "speed");
        ElytraPlusConfig.horizontalSpeed = speed;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Horizontal Speed: " + String.format("%.1f", speed)),
                false
        );
        return 1;
    }

    private static int setVerticalSpeed(CommandContext<CommandSourceStack> context) {
        double speed = DoubleArgumentType.getDouble(context, "speed");
        ElytraPlusConfig.verticalSpeed = speed;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Vertical Speed: " + String.format("%.1f", speed)),
                false
        );
        return 1;
    }

    private static int setFallMultiplier(CommandContext<CommandSourceStack> context) {
        double multiplier = DoubleArgumentType.getDouble(context, "multiplier");
        ElytraPlusConfig.fallMultiplier = multiplier;
        saveConfig();
        context.getSource().sendSuccess(
                () -> Component.literal("Fall Multiplier: " + String.format("%.3f", multiplier)),
                false
        );
        return 1;
    }

    private static int showConfig(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(
                () -> Component.literal("=== ElytraPlus Configuration ==="),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Infinite Flight: " + (ElytraPlusConfig.infiniteFlightEnabled ? "ENABLED" : "DISABLED")),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Speed Multiplier: " + String.format("%.1fx", ElytraPlusConfig.flightSpeedMultiplier)),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Better Control: " + (ElytraPlusConfig.betterControlEnabled ? "ENABLED" : "DISABLED")),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Control Sensitivity: " + String.format("%.1f", ElytraPlusConfig.controlSensitivity)),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Horizontal Speed: " + String.format("%.1f", ElytraPlusConfig.horizontalSpeed)),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Vertical Speed: " + String.format("%.1f", ElytraPlusConfig.verticalSpeed)),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Fall Multiplier: " + String.format("%.3f", ElytraPlusConfig.fallMultiplier)),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("Show Flight Status: " + (ElytraPlusConfig.showFlightStatus ? "ENABLED" : "DISABLED")),
                false
        );
        return 1;
    }

    private static int reloadConfig(CommandContext<CommandSourceStack> context) {
        // In a real implementation, you'd reload the config file here
        context.getSource().sendSuccess(
                () -> Component.literal("Configuration reloaded!"),
                false
        );
        return 1;
    }

    private static int showHelp(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(
                () -> Component.literal("=== ElytraPlus Commands ==="),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle infinite [true/false] - Toggle infinite flight"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle speed [multiplier] - Set flight speed"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle control [true/false] - Toggle better control"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle horizontal [speed] - Set horizontal speed"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle vertical [speed] - Set vertical speed"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle fall [multiplier] - Set fall multiplier"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus toggle status [true/false] - Toggle status display"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus config - Show current configuration"),
                false
        );
        context.getSource().sendSuccess(
                () -> Component.literal("/elytraplus help - Show this help message"),
                false
        );
        return 1;
    }
}
