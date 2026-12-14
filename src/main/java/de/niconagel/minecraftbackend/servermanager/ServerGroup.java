package de.niconagel.minecraftbackend.servermanager;

import lombok.Getter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class ServerGroup {

    private final String name;
    private final Set<Server> servers = ConcurrentHashMap.newKeySet();
    private volatile boolean maintenance;
    private volatile String maintenanceMessage = "This server group is currently under maintenance.";

    public ServerGroup(String name) {
        this.name = name;
    }

    public void addServer(Server server) {
        servers.add(server);
    }

    public void removeServer(Server server) {
        servers.remove(server);
    }

    public void setMaintenance(boolean maintenance, String message) {
        this.maintenance = maintenance;

        if (message != null && !message.isBlank()) {
            this.maintenanceMessage = message;
        }
    }

    public int getOnlineServers() {
        return (int) servers.stream().filter(server -> server.getStatus() == Server.Status.ONLINE).count();
    }

    public int getOnlinePlayers() {
        return servers.stream().filter(server -> server.getStatus() == Server.Status.ONLINE).mapToInt(server -> server.getMetrics().getOnlinePlayers()).sum();
    }
}