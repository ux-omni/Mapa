package ux.omni.vanillalib.api.network;

import net.minecraft.client.Minecraft;
import net.minecraft.core.net.packet.PacketCustomPayload;
import ux.omni.vanillalib.api.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Modern-style Network API for BTA.
 * Uses PacketCustomPayload (0xFA) for compatibility with vanilla BTA servers.
 */
public class NetworkManager {
    private static final Map<Identifier, Consumer<PacketByteBuf>> CLIENT_RECEIVERS = new HashMap<>();

    public static void registerClientReceiver(Identifier id, Consumer<PacketByteBuf> receiver) {
        CLIENT_RECEIVERS.put(id, receiver);
    }

    /**
     * Sends a custom payload packet to the server.
     * Compatible with standard BTA servers that handle PacketCustomPayload.
     */
    public static void sendToServer(Identifier id, PacketByteBuf buf) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getSendQueue() != null) {
            mc.getSendQueue().addToSendQueue(
                new PacketCustomPayload(id.toString(), buf.array())
            );
        }
    }

    /**
     * Entry point for handling incoming PacketCustomPayload packets.
     * Should be called from the BTA packet handling hook.
     */
    public static void handlePayload(String channel, byte[] data) {
        try {
            Identifier id = Identifier.of(channel);
            Consumer<PacketByteBuf> receiver = CLIENT_RECEIVERS.get(id);
            if (receiver != null) {
                receiver.accept(new PacketByteBuf(data));
            }
        } catch (Exception e) {
            // Log error in packet handling to prevent client crash
            System.err.println("Error handling custom payload on channel " + channel);
            e.printStackTrace();
        }
    }
}
