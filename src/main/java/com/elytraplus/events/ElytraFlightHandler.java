package com.elytraplus.events;

import com.elytraplus.config.ElytraPlusConfig;
import com.elytraplus.ElytraPlus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(modid = ElytraPlus.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ElytraFlightHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Minecraft mc = Minecraft.getInstance();
    private static boolean isElytraFlying = false;
    private static int flightTicks = 0;
    private static boolean wasFlyingLastTick = false;
    private static double velX = 0, velY = 0, velZ = 0;
    private static Vec3 forward = Vec3.ZERO;
    private static Vec3 right = Vec3.ZERO;


    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        
        // Master toggle - if mod is disabled, do nothing
        if (!ElytraPlusConfig.modEnabled) return;
        
        LocalPlayer player = mc.player;
        if (player == null) return;

        // Check if player is wearing elytra
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        ResourceLocation registryName = ForgeRegistries.ITEMS.getKey(chestplate.getItem());

        boolean isVanillaElytra = chestplate.is(Items.ELYTRA);
        boolean isCustomElytra = false;

        if (registryName != null) {
            String registryNameString = registryName.toString();
            isCustomElytra = ElytraPlusConfig.elytraItems.contains(registryNameString);
            LOGGER.debug("Checking chestplate item: {}. Is custom elytra: {}", registryNameString, isCustomElytra);
        }

        if (!isVanillaElytra && !isCustomElytra) {
            if (isElytraFlying) {
                LOGGER.info("Elytra removed, stopping flight.");
            }
            isElytraFlying = false;
            flightTicks = 0;
            return;
        }

        // Check if player is flying with elytra
        boolean currentlyFlying = player.isFallFlying();
        
        if (currentlyFlying) {
            if (!wasFlyingLastTick) {
                // Just started flying
                isElytraFlying = true;
                flightTicks = 0;
                velX = 0;
                velY = 0;
                velZ = 0;
            }
            
            flightTicks++;
            handleElytraFlight(player);
        } else {
            if (wasFlyingLastTick) {
                // Just stopped flying
                isElytraFlying = false;
                flightTicks = 0;
                velX = 0;
                velY = 0;
                velZ = 0;
            }
        }
        
        wasFlyingLastTick = currentlyFlying;
    }

    private static void handleElytraFlight(LocalPlayer player) {
        if (!isElytraFlying) return;

        // Calculate forward and right vectors
        float yaw = player.getYRot();
        forward = Vec3.directionFromRotation(0, yaw).scale(0.1);
        right = Vec3.directionFromRotation(0, yaw + 90).scale(0.1);

        // Reset velocities
        velX = 0;
        velY = player.getDeltaMovement().y;
        velZ = 0;

        // Handle infinite flight
        if (ElytraPlusConfig.infiniteFlightEnabled) {
            player.fallDistance = 0.0f;
            
            // Prevent falling
            if (velY < 0) {
                velY *= ElytraPlusConfig.fallMultiplier;
            } else if (velY > 0) {
                velY = 0;
            }
        }

        // Handle movement input
        handleMovementInput();

        // Apply speed multiplier
        if (ElytraPlusConfig.flightSpeedMultiplier > 1.0) {
            velX *= ElytraPlusConfig.flightSpeedMultiplier;
            velZ *= ElytraPlusConfig.flightSpeedMultiplier;
        }

        // Apply better control
        if (ElytraPlusConfig.betterControlEnabled) {
            applyBetterControl();
        }

        // Height limit check
        if (ElytraPlusConfig.maxFlightHeight > 0 && player.getY() > ElytraPlusConfig.maxFlightHeight) {
            velY = -0.5;
        }

        // Apply the calculated movement
        player.setDeltaMovement(velX, velY, velZ);
    }

    private static void handleMovementInput() {
        boolean forwardPressed = mc.options.keyUp.isDown();
        boolean backwardPressed = mc.options.keyDown.isDown();
        boolean leftPressed = mc.options.keyLeft.isDown();
        boolean rightPressed = mc.options.keyRight.isDown();
        boolean jumpPressed = mc.options.keyJump.isDown();
        boolean sneakPressed = mc.options.keyShift.isDown();

        // Horizontal movement
        boolean a = false;
        boolean b = false;

        if (forwardPressed) {
            velX += forward.x * ElytraPlusConfig.horizontalSpeed * 10;
            velZ += forward.z * ElytraPlusConfig.horizontalSpeed * 10;
            a = true;
        } else if (backwardPressed) {
            velX -= forward.x * ElytraPlusConfig.horizontalSpeed * 10;
            velZ -= forward.z * ElytraPlusConfig.horizontalSpeed * 10;
            a = true;
        }

        if (rightPressed) {
            velX += right.x * ElytraPlusConfig.horizontalSpeed * 10;
            velZ += right.z * ElytraPlusConfig.horizontalSpeed * 10;
            b = true;
        } else if (leftPressed) {
            velX -= right.x * ElytraPlusConfig.horizontalSpeed * 10;
            velZ -= right.z * ElytraPlusConfig.horizontalSpeed * 10;
            b = true;
        }

        // Diagonal movement normalization
        if (a && b) {
            double diagonal = 1 / Math.sqrt(2);
            velX *= diagonal;
            velZ *= diagonal;
        }

        // Vertical movement
        if (jumpPressed) {
            velY += 0.5 * ElytraPlusConfig.verticalSpeed;
        } else if (sneakPressed) {
            velY -= 0.5 * ElytraPlusConfig.verticalSpeed;
        }
    }

    private static void applyBetterControl() {
        // Enhanced control responsiveness
        double sensitivity = ElytraPlusConfig.controlSensitivity;
        
        // Apply smoothing for better control
        Vec3 currentMotion = new Vec3(velX, velY, velZ);
        if (currentMotion.length() > 0.1) {
            Vec3 smoothedMotion = currentMotion.scale(0.95).add(currentMotion.normalize().scale(0.05));
            velX = smoothedMotion.x;
            velY = smoothedMotion.y;
            velZ = smoothedMotion.z;
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (!ElytraPlusConfig.showFlightStatus) return;
        
        LocalPlayer player = mc.player;
        if (player == null || !player.isFallFlying()) return;

        // Calculate actual speed being used
        double actualSpeed = ElytraPlusConfig.horizontalSpeed * ElytraPlusConfig.flightSpeedMultiplier;
        
        // Render only speed on screen (bottom right)
        String status = String.format("Speed: %.1fx", actualSpeed);

        // Get screen dimensions and position text in bottom right
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int textWidth = mc.font.width(status);
        int x = screenWidth - textWidth - 10;
        int y = screenHeight - 20;

        // Draw with smaller scale (0.7x size)
        event.getGuiGraphics().drawString(mc.font, status, x, y, 0xFFFFFF, false);
    }

    public static boolean isElytraFlying() {
        return isElytraFlying;
    }

    public static int getFlightTicks() {
        return flightTicks;
    }
}
