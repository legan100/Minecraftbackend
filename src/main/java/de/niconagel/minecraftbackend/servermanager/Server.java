package de.niconagel.minecraftbackend.servermanager;

import de.niconagel.minecraftbackend.monitoring.ServerMetrics;

import java.util.Locale;
import java.util.Objects;

public class Server {

    public enum Status {ONLINE, OFFLINE, STARTING, STOPPING}
    private final String name;
    private final int port;
    private final String groupName;
    private volatile Status status = Status.ONLINE;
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

        this.name = name.trim();
        this.port = port;
        this.groupName = extractGroupName(this.name);
    }

    private String extractGroupName(String name) {
        int separator = name.lastIndexOf("-");
        if (separator <= 0) {
            return name;
        }

        String suffix = name.substring(separator + 1);
        if (suffix.matches("\\d+")) {
            return name.substring(0, separator);
        }

        return name;
    }

    public void updateHeartbeat() {
        lastHeartbeat = System.currentTimeMillis();
    }

    public long getUptime() {
        return Math.max(0, System.currentTimeMillis() - registeredAt);
    }

    public long getTimeSinceLastHeartbeat() {
        return Math.max(0, System.currentTimeMillis() - lastHeartbeat);
    }

    public boolean hasTimedOut(long timeout) {
        if (timeout < 0) {
            return false;
        }
        return getTimeSinceLastHeartbeat() > timeout;
    }

    public boolean isOnline() {
        return status == Status.ONLINE;
    }

    public boolean isConnected() {
        ClientConnection current = connection;
        return current != null && current.isConnected();
    }

    public String getName() {
        return name;
    }

    public int getPort() {
        return port;
    }

    public String getGroupName() {
        return groupName;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status, "Server status cannot be null");
    }

    public ClientConnection getConnection() {
        return connection;
    }

    public void setConnection(ClientConnection connection) {
        this.connection = connection;
    }

    public ServerMetrics getMetrics() {
        return metrics;
    }

    public long getRegisteredAt() {
        return registeredAt;
    }

    public long getLastHeartbeat() {
        return lastHeartbeat;
    }

    public String getNormalizedName() {
        return name.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Server server)) {
            return false;
        }
        return name.equalsIgnoreCase(server.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return "Server{" + "name='" + name + '\'' + ", port=" + port + ", groupName='" + groupName + '\'' + ", status=" + status + ", connected=" + isConnected() + ", uptime=" + getUptime() + '}';
    }
}