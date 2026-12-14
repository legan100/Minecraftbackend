
package de.niconagel.minecraftbackend.network;

import de.niconagel.minecraftbackend.servermanager.ClientConnection;
import dev.comgaming.framework.Framework;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PacketManager {

    private final Map<PacketType, PacketHandler> handlers =
            new ConcurrentHashMap<>();

    public void register(PacketType type, PacketHandler handler) {
        handlers.put(type, handler);
    }

    public void unregister(PacketType type) {
        handlers.remove(type);
    }

    public void handle(ClientConnection client, Packet packet) {
        if (packet == null || packet.getType() == null) {client.send(new Packet(PacketType.ERROR).put("message", "Invalid packet"));
            return;
        }

        PacketHandler handler = handlers.get(packet.getType());
        if (handler == null) {
            client.send(new Packet(PacketType.ERROR)
                    .put("message", "Unknown packet type"));
            return;
        }

        try {
            handler.handle(client, packet);
        } catch (Exception e) {
            Framework.getLogger().error("PacketManager", "Packet error [" + packet.getType() + "]: " + e.getMessage()
            );

            client.send(new Packet(PacketType.ERROR).put("message", "Packet processing failed"));
        }
    }
}
