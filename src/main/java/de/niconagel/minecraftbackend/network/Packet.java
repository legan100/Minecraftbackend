package de.niconagel.minecraftbackend.network;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class Packet {

    private String id;
    private PacketType type;
    private String sender;
    private long timestamp;
    private Map<String, Object> data;

    public Packet() {
        this.id = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.data = new LinkedHashMap<>();
    }

    public Packet(PacketType type) {
        this();
        this.type = type;
    }

    public Packet(PacketType type, String sender) {
        this(type);
        this.sender = sender;
    }

    public Packet put(String key, Object value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Packet key cannot be null or blank");
        }

        if (data == null) {
            data = new LinkedHashMap<>();
        }

        data.put(key, value);
        return this;
    }

    public boolean has(String key) {
        return data != null
                && data.containsKey(key)
                && data.get(key) != null;
    }

    public Object get(String key) {
        return data == null ? null : data.get(key);
    }

    public String getString(String key) {
        Object value = get(key);
        return value == null ? null : String.valueOf(value);
    }

    public int getInt(String key) {
        Object value = get(key);

        if (value instanceof Number number) {
            return number.intValue();
        }

        if (value instanceof String string) {
            try {
                return Integer.parseInt(string);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }

        return 0;
    }

    public long getLong(String key) {
        Object value = get(key);

        if (value instanceof Number number) {
            return number.longValue();
        }

        if (value instanceof String string) {
            try {
                return Long.parseLong(string);
            } catch (NumberFormatException ignored) {
                return 0L;
            }
        }

        return 0L;
    }

    public double getDouble(String key) {
        Object value = get(key);

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        if (value instanceof String string) {
            try {
                double parsed = Double.parseDouble(string);
                return Double.isFinite(parsed) ? parsed : 0.0;
            } catch (NumberFormatException ignored) {
                return 0.0;
            }
        }

        return 0.0;
    }

    public boolean getBoolean(String key) {
        Object value = get(key);

        if (value instanceof Boolean bool) {
            return bool;
        }

        if (value instanceof String string) {
            return Boolean.parseBoolean(string);
        }

        return false;
    }

    public boolean isValid() {
        return id != null
                && !id.isBlank()
                && type != null
                && timestamp > 0;
    }

    public String getId() {
        return id;
    }

    public PacketType getType() {
        return type;
    }

    public String getSender() {
        return sender;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public Map<String, Object> getData() {
        return data == null ? Collections.emptyMap() : Collections.unmodifiableMap(data);
    }

    public void setData(Map<String, Object> data) {
        this.data = data == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(data);
    }
}