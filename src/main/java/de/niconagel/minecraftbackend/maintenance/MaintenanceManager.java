package de.niconagel.minecraftbackend.maintenance;

import de.niconagel.minecraftbackend.network.Packet;
import de.niconagel.minecraftbackend.network.PacketType;
import de.niconagel.minecraftbackend.servermanager.*;
import dev.comgaming.framework.Framework;
import lombok.Getter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MaintenanceManager {

    private final ServerManager serverManager;
    private final Map<String, String> serverMaintenance = new ConcurrentHashMap<>();
    @Getter
    private volatile boolean globalMaintenance;
    private volatile String globalMessage = "The network is currently under maintenance.";

    public MaintenanceManager(ServerManager serverManager) {
        this.serverManager = serverManager;
    }

    public void setGlobalMaintenance(boolean enabled, String message) {
        globalMaintenance = enabled;
        if (message != null && !message.isBlank()) {
            globalMessage = message;
        }

        broadcast(new Packet(PacketType.MAINTENANCE_GLOBAL).put("enabled", enabled).put("message", globalMessage));
        Framework.getLogger().info("Maintenance","Global maintenance: " + enabled);
    }

    public void setGroupMaintenance(String groupName, boolean enabled, String message) {

        serverManager.getGroup(groupName).ifPresent(group -> {
            group.setMaintenance(enabled, message);
            Packet packet = new Packet(PacketType.MAINTENANCE_GROUP).put("group", groupName).put("enabled", enabled).put("message", message);
            group.getServers().forEach(server -> {
                if (server.getConnection() != null) {
                    server.getConnection().send(String.valueOf(packet));
                }
            });
        });
    }

    public void setServerMaintenance(String serverName, boolean enabled, String message) {
        serverManager.getServer(serverName).ifPresent(server -> {
            if (enabled) {
                serverMaintenance.put(serverName.toLowerCase(), message == null || message.isBlank() ? "This server is under maintenance." : message);
            } else {
                serverMaintenance.remove(serverName.toLowerCase());
            }

            if (server.getConnection() != null) {
                server.getConnection().send(String.valueOf(new Packet(PacketType.MAINTENANCE_SERVER).put("enabled", enabled).put("message", getServerMessage(serverName))));
            }
        });
    }

    public boolean isServerInMaintenance(String serverName) {
        if (globalMaintenance) {
            return true;
        }
        if (serverMaintenance.containsKey(serverName.toLowerCase())) {
            return true;
        }

        return serverManager.getServer(serverName).flatMap(server -> serverManager.getGroup(server.getGroupName())).map(ServerGroup::isMaintenance).orElse(false);
    }

    public String getServerMessage(String serverName) {
        if (globalMaintenance) {
            return globalMessage;
        }

        String message = serverMaintenance.get(serverName.toLowerCase());
        if (message != null) {
            return message;
        }

        return serverManager.getServer(serverName).flatMap(server -> serverManager.getGroup(server.getGroupName())).filter(ServerGroup::isMaintenance).map(ServerGroup::getMaintenanceMessage).orElse(globalMessage);
    }

    public void broadcast(Packet packet) {
        serverManager.getServers().forEach(server -> {
            if (server.getConnection() != null) {
                server.getConnection().send(String.valueOf(packet));
            }
        });
    }

    public void clear() {
        globalMaintenance = false;
        serverMaintenance.clear();

        serverManager.getGroups().forEach(group ->
                group.setMaintenance(false, null)
        );
    }
}
