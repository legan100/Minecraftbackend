package de.niconagel.minecraftbackend.network;

import de.niconagel.minecraftbackend.servermanager.ClientConnection;
import dev.comgaming.framework.Framework;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PacketManager implements PacketHandler {

    private final Map<PacketType, PacketHandler> handlers = new ConcurrentHashMap<>();

    public void register(PacketType type, PacketHandler handler) {
        handlers.put(type, handler);
    }

    public void unregister(PacketType type) {
        handlers.remove(type);
    }

    @Override
    public void handle(ClientConnection client, Packet packet) {
        if (packet == null || packet.getType() == null) {
            client.sendError("Invalid packet");
            return;
        }

        PacketHandler handler = handlers.get(packet.getType());
        if (handler == null) {
            client.sendError("Unknown packet type: " + packet.getType());
            return;
        }

        try {
            handler.handle(client, packet);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Framework.getLogger().warn("PacketManager", "Packet handling interrupted [" + packet.getType() + "]");
        } catch (Exception e) {
            Framework.getLogger().error("PacketManager", "Packet error [" + packet.getType() + "]: " + e.getMessage());
            client.sendError("Packet processing failed");
        }
    }
}
