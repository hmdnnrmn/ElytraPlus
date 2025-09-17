package com.elytraplus.commands;

import com.elytraplus.ElytraPlus;
import com.elytraplus.config.ElytraPlusConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElytraPlus.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientElytraPlusCommands {

    private static void saveConfig() {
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

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("elytraplus")
            .then(Commands.literal("toggle")
                .then(Commands.literal("mod")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            ElytraPlusConfig.modEnabled = BoolArgumentType.getBool(ctx, "enabled");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("ElytraPlus: " + (ElytraPlusConfig.modEnabled ? "ENABLED" : "DISABLED")), false);
                            return 1;
                        }))
                    .executes(ctx -> {
                        ElytraPlusConfig.modEnabled = !ElytraPlusConfig.modEnabled;
                        saveConfig();
                        ctx.getSource().sendSuccess(() -> Component.literal("ElytraPlus: " + (ElytraPlusConfig.modEnabled ? "ENABLED" : "DISABLED")), false);
                        return 1;
                    })
                )
                .then(Commands.literal("infinite")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            ElytraPlusConfig.infiniteFlightEnabled = BoolArgumentType.getBool(ctx, "enabled");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Infinite Flight: " + (ElytraPlusConfig.infiniteFlightEnabled ? "ENABLED" : "DISABLED")), false);
                            return 1;
                        }))
                    .executes(ctx -> {
                        ElytraPlusConfig.infiniteFlightEnabled = !ElytraPlusConfig.infiniteFlightEnabled;
                        saveConfig();
                        ctx.getSource().sendSuccess(() -> Component.literal("Infinite Flight: " + (ElytraPlusConfig.infiniteFlightEnabled ? "ENABLED" : "DISABLED")), false);
                        return 1;
                    })
                )
                .then(Commands.literal("speed")
                    .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.1, 10.0))
                        .executes(ctx -> {
                            ElytraPlusConfig.flightSpeedMultiplier = DoubleArgumentType.getDouble(ctx, "multiplier");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Flight Speed Multiplier: " + String.format("%.1fx", ElytraPlusConfig.flightSpeedMultiplier)), false);
                            return 1;
                        }))
                    .executes(ctx -> {
                        double current = ElytraPlusConfig.flightSpeedMultiplier;
                        double next = current >= 3.0 ? 1.0 : current + 0.5;
                        ElytraPlusConfig.flightSpeedMultiplier = next;
                        saveConfig();
                        ctx.getSource().sendSuccess(() -> Component.literal("Flight Speed Multiplier: " + String.format("%.1fx", next)), false);
                        return 1;
                    })
                )
                .then(Commands.literal("control")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            ElytraPlusConfig.betterControlEnabled = BoolArgumentType.getBool(ctx, "enabled");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Better Control: " + (ElytraPlusConfig.betterControlEnabled ? "ENABLED" : "DISABLED")), false);
                            return 1;
                        }))
                    .executes(ctx -> {
                        ElytraPlusConfig.betterControlEnabled = !ElytraPlusConfig.betterControlEnabled;
                        saveConfig();
                        ctx.getSource().sendSuccess(() -> Component.literal("Better Control: " + (ElytraPlusConfig.betterControlEnabled ? "ENABLED" : "DISABLED")), false);
                        return 1;
                    })
                )
                .then(Commands.literal("status")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            ElytraPlusConfig.showFlightStatus = BoolArgumentType.getBool(ctx, "enabled");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Flight Status Display: " + (ElytraPlusConfig.showFlightStatus ? "ENABLED" : "DISABLED")), false);
                            return 1;
                        }))
                    .executes(ctx -> {
                        ElytraPlusConfig.showFlightStatus = !ElytraPlusConfig.showFlightStatus;
                        saveConfig();
                        ctx.getSource().sendSuccess(() -> Component.literal("Flight Status Display: " + (ElytraPlusConfig.showFlightStatus ? "ENABLED" : "DISABLED")), false);
                        return 1;
                    })
                )
                .then(Commands.literal("horizontal")
                    .then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.1, 10.0))
                        .executes(ctx -> {
                            ElytraPlusConfig.horizontalSpeed = DoubleArgumentType.getDouble(ctx, "speed");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Horizontal Speed: " + String.format("%.1f", ElytraPlusConfig.horizontalSpeed)), false);
                            return 1;
                        }))
                )
                .then(Commands.literal("vertical")
                    .then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.1, 10.0))
                        .executes(ctx -> {
                            ElytraPlusConfig.verticalSpeed = DoubleArgumentType.getDouble(ctx, "speed");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Vertical Speed: " + String.format("%.1f", ElytraPlusConfig.verticalSpeed)), false);
                            return 1;
                        }))
                )
                .then(Commands.literal("fall")
                    .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.0, 1.0))
                        .executes(ctx -> {
                            ElytraPlusConfig.fallMultiplier = DoubleArgumentType.getDouble(ctx, "multiplier");
                            saveConfig();
                            ctx.getSource().sendSuccess(() -> Component.literal("Fall Multiplier: " + String.format("%.3f", ElytraPlusConfig.fallMultiplier)), false);
                            return 1;
                        }))
                )
            )
            .then(Commands.literal("config")
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("=== ElytraPlus Configuration (Client) ==="), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Enabled: " + (ElytraPlusConfig.modEnabled ? "ENABLED" : "DISABLED")), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Infinite Flight: " + (ElytraPlusConfig.infiniteFlightEnabled ? "ENABLED" : "DISABLED")), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Speed Multiplier: " + String.format("%.1fx", ElytraPlusConfig.flightSpeedMultiplier)), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Horizontal Speed: " + String.format("%.1f", ElytraPlusConfig.horizontalSpeed)), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Vertical Speed: " + String.format("%.1f", ElytraPlusConfig.verticalSpeed)), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Fall Multiplier: " + String.format("%.3f", ElytraPlusConfig.fallMultiplier)), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Better Control: " + (ElytraPlusConfig.betterControlEnabled ? "ENABLED" : "DISABLED")), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("Show Flight Status: " + (ElytraPlusConfig.showFlightStatus ? "ENABLED" : "DISABLED")), false);
                    return 1;
                })
            )
            .then(Commands.literal("help")
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("=== ElytraPlus (Client) Commands ==="), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle mod [true/false]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle infinite [true/false]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle speed [multiplier]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle control [true/false]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle status [true/false]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle horizontal [speed]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle vertical [speed]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus toggle fall [multiplier]"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus config"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal("/elytraplus help"), false);
                    return 1;
                })
            )
        );
    }
}


