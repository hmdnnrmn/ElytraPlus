package com.elytraplus.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import com.elytraplus.ElytraPlus;

import java.util.Collections;
import java.util.List;

@Mod.EventBusSubscriber(modid = ElytraPlus.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ElytraPlusConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // Flight Settings
    public static final ForgeConfigSpec.BooleanValue MOD_ENABLED = BUILDER
            .comment("Enable/disable ElytraPlus mod completely")
            .define("modEnabled", true);

    public static final ForgeConfigSpec.BooleanValue INFINITE_FLIGHT_ENABLED = BUILDER
            .comment("Enable infinite flight without rockets")
            .define("infiniteFlightEnabled", true);

    public static final ForgeConfigSpec.DoubleValue FLIGHT_SPEED_MULTIPLIER = BUILDER
            .comment("Flight speed multiplier (1.0 = vanilla speed, 2.0 = double speed)")
            .defineInRange("flightSpeedMultiplier", 2.0, 0.1, 10.0);

    public static final ForgeConfigSpec.BooleanValue BETTER_CONTROL_ENABLED = BUILDER
            .comment("Enable better control and stability")
            .define("betterControlEnabled", true);

    public static final ForgeConfigSpec.DoubleValue CONTROL_SENSITIVITY = BUILDER
            .comment("Control sensitivity (1.0 = vanilla, 2.0 = more responsive)")
            .defineInRange("controlSensitivity", 1.5, 0.1, 5.0);

    public static final ForgeConfigSpec.DoubleValue HORIZONTAL_SPEED = BUILDER
            .comment("Horizontal movement speed multiplier")
            .defineInRange("horizontalSpeed", 1.0, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue VERTICAL_SPEED = BUILDER
            .comment("Vertical movement speed multiplier")
            .defineInRange("verticalSpeed", 1.0, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue FALL_MULTIPLIER = BUILDER
            .comment("Fall speed multiplier (lower = slower falling)")
            .defineInRange("fallMultiplier", 0.01, 0.0, 1.0);

    // Visual Settings
    public static final ForgeConfigSpec.BooleanValue SHOW_FLIGHT_STATUS = BUILDER
            .comment("Show flight status on screen")
            .define("showFlightStatus", true);

    public static final ForgeConfigSpec.BooleanValue PARTICLE_EFFECTS = BUILDER
            .comment("Show particle effects while flying")
            .define("particleEffects", false);

    // Safety Settings
    public static final ForgeConfigSpec.BooleanValue AUTO_LAND_ON_DAMAGE = BUILDER
            .comment("Automatically land when taking damage")
            .define("autoLandOnDamage", false);

    public static final ForgeConfigSpec.DoubleValue MAX_FLIGHT_HEIGHT = BUILDER
            .comment("Maximum flight height (0 = unlimited)")
            .defineInRange("maxFlightHeight", 0.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ELYTRA_ITEMS = BUILDER
            .comment("Allows users to add item IDs for other elytras to be supported by the mod.")
            .defineList("elytraItems", Collections.emptyList(), obj -> obj instanceof String);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static boolean modEnabled;
    public static boolean infiniteFlightEnabled;
    public static double flightSpeedMultiplier;
    public static boolean betterControlEnabled;
    public static double controlSensitivity;
    public static double horizontalSpeed;
    public static double verticalSpeed;
    public static double fallMultiplier;
    public static boolean showFlightStatus;
    public static boolean particleEffects;
    public static boolean autoLandOnDamage;
    public static double maxFlightHeight;
    public static List<? extends String> elytraItems;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        modEnabled = MOD_ENABLED.get();
        infiniteFlightEnabled = INFINITE_FLIGHT_ENABLED.get();
        flightSpeedMultiplier = FLIGHT_SPEED_MULTIPLIER.get();
        betterControlEnabled = BETTER_CONTROL_ENABLED.get();
        controlSensitivity = CONTROL_SENSITIVITY.get();
        horizontalSpeed = HORIZONTAL_SPEED.get();
        verticalSpeed = VERTICAL_SPEED.get();
        fallMultiplier = FALL_MULTIPLIER.get();
        showFlightStatus = SHOW_FLIGHT_STATUS.get();
        particleEffects = PARTICLE_EFFECTS.get();
        autoLandOnDamage = AUTO_LAND_ON_DAMAGE.get();
        maxFlightHeight = MAX_FLIGHT_HEIGHT.get();
        elytraItems = ELYTRA_ITEMS.get();
    }
}
