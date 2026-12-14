
package de.niconagel.minecraftbackend.network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

public final class PacketSerializer {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private PacketSerializer() {}

    public static String serialize(Packet packet) {
        if (packet == null) {
            throw new IllegalArgumentException("Packet cannot be null");
        }

        if (!packet.isValid()) {
            throw new IllegalArgumentException("Invalid packet");
        }
        return GSON.toJson(packet);
    }

    public static Packet deserialize(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("JSON cannot be null or empty");
        }

        try {
            Packet packet = GSON.fromJson(json, Packet.class);
            if (packet == null || !packet.isValid()) {
                throw new IllegalArgumentException("Invalid packet structure");
            }
            return packet;
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Could not deserialize packet", e);
        }
    }
}