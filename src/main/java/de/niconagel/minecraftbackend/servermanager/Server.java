package de.niconagel.minecraftbackend.servermanager;

import de.niconagel.minecraftbackend.monitoring.ServerMetrics;
import lombok.Getter;
import lombok.Setter;
import java.util.Locale;

@Getter
public class Server {

    public enum Status {ONLINE, OFFLINE, STARTING, STOPPING}
    private final String name;
    private final int port;
    private final String groupName;
    @Setter
    private volatile Status status = Status.ONLINE;
    @Setter
    private volatile ClientConnection connection;
    private final ServerMetrics metrics = new ServerMetrics();
    private final long registeredAt = System.currentTimeMillis();
    private volatile long lastHeartbeat = System.currentTimeMillis();

    public Server(String name, int port) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid server name");
        }

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid server port");
        }

        this.name = name;
        this.port = port;
        this.groupName = extractGroupName(name);
    }

    private String extractGroupName(String name) {
        int separator = name.lastIndexOf("-");
        if (separator <= 0) {
            return name;
        }
        String suffix = name.substring(separator + 1);
        return suffix.matches("\\d+") ? name.substring(0, separator) : name;
    }

    public void updateHeartbeat() {
        lastHeartbeat = System.currentTimeMillis();
    }

    public long getUptime() {
        return Math.max(0, System.currentTimeMillis() - registeredAt);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Server server)) return false;
        return name.equalsIgnoreCase(server.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return "Server{name='" + name + "', port=" + port + ", status=" + status + "}";
    }
}