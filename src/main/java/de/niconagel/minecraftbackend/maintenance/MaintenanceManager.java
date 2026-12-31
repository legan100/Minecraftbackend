package de.niconagel.minecraftbackend.maintenance;

import de.niconagel.minecraftbackend.network.Packet;
import de.niconagel.minecraftbackend.network.PacketType;
import de.niconagel.minecraftbackend.servermanager.ServerGroup;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MaintenanceManager {

    private final ServerManager serverManager;
    private final Map<String, String> serverMaintenance = new ConcurrentHashMap<>();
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

        broadcast(new Packet(PacketType.MAINTENANCE_GLOBAL, "Backend").put("enabled", enabled).put("message", globalMessage));
        Framework.getLogger().info("Maintenance", "Global maintenance: " + enabled);
    }

    public void setGroupMaintenance(String groupName, boolean enabled, String message) {
        if (groupName == null || groupName.isBlank()) {
            return;
        }

        serverManager.getGroup(groupName).ifPresent(group -> {
            group.setMaintenance(enabled, message);
            Packet packet = new Packet(PacketType.MAINTENANCE_GROUP, "Backend").put("group", group.getName()).put("enabled", enabled).put("message", group.getMaintenanceMessage());
            group.getServers().forEach(server -> {
                if (server.getConnection() != null && server.getConnection().isConnected()) {
                    server.getConnection().send(packet);
                }
            });
        });
    }

    public void setServerMaintenance(String serverName, boolean enabled, String message) {
        if (serverName == null || serverName.isBlank()) {
            return;
        }

        String key = serverName.trim().toLowerCase(Locale.ROOT);
        serverManager.getServer(serverName).ifPresent(server -> {
            if (enabled) {
                serverMaintenance.put(key, (message == null || message.isBlank()) ? "This server is under maintenance." : message);
            } else {
                serverMaintenance.remove(key);
            }

            if (server.getConnection() != null && server.getConnection().isConnected()) {
                server.getConnection().send(new Packet(PacketType.MAINTENANCE_SERVER, "Backend").put("enabled", enabled).put("message", getServerMessage(serverName)));
            }
        });
    }

    public boolean isGlobalMaintenance() {
        return globalMaintenance;
    }

    public boolean isServerInMaintenance(String serverName) {
        if (globalMaintenance) {
            return true;
        }
        if (serverName == null || serverName.isBlank()) {
            return false;
        }

        String key = serverName.trim().toLowerCase(Locale.ROOT);
        if (serverMaintenance.containsKey(key)) {
            return true;
        }

        return serverManager.getServer(serverName).flatMap(server -> serverManager.getGroup(server.getGroupName())).map(ServerGroup::isMaintenance).orElse(false);
    }

    public String getServerMessage(String serverName) {
        if (globalMaintenance || serverName == null || serverName.isBlank()) {
            return globalMessage;
        }

        String key = serverName.trim().toLowerCase(Locale.ROOT);
        String message = serverMaintenance.get(key);
        if (message != null) {
            return message;
        }

        return serverManager.getServer(serverName).flatMap(server -> serverManager.getGroup(server.getGroupName())).filter(ServerGroup::isMaintenance).map(ServerGroup::getMaintenanceMessage).orElse(globalMessage);
    }

    public void broadcast(Packet packet) {
        if (packet == null) {
            return;
        }

        serverManager.getServers().forEach(server -> {
            if (server.getConnection() != null && server.getConnection().isConnected()) {
                server.getConnection().send(packet);
            }
        });
    }

    public void clear() {
        globalMaintenance = false;
        serverMaintenance.clear();
        serverManager.getGroups().forEach(group -> group.setMaintenance(false, null));
    }
}
