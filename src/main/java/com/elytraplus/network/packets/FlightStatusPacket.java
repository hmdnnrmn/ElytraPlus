package com.elytraplus.network.packets;

import com.elytraplus.network.NetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FlightStatusPacket {
    private final boolean isFlying;
    private final int flightTicks;

    public FlightStatusPacket(boolean isFlying, int flightTicks) {
        this.isFlying = isFlying;
        this.flightTicks = flightTicks;
    }

    public static void encode(FlightStatusPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.isFlying);
        buffer.writeInt(packet.flightTicks);
    }

    public static FlightStatusPacket decode(FriendlyByteBuf buffer) {
        return new FlightStatusPacket(buffer.readBoolean(), buffer.readInt());
    }

    public static void handle(FlightStatusPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // Handle packet on server side
            // This could be used for logging, statistics, or server-side validation
        });
        context.setPacketHandled(true);
    }
}
