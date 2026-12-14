package de.niconagel.minecraftbackend.servermanager;

import dev.comgaming.framework.Framework;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ServerManager {

    private final Map<String, Server> servers = new ConcurrentHashMap<>();
    private final Map<String, ServerGroup> groups = new ConcurrentHashMap<>();

    public Server registerServer(String name, int port) {
        String key = normalize(name);
        Server existing = servers.get(key);
        if (existing != null) {
            unregisterServer(name);
        }
        Server server = new Server(name, port);
        servers.put(key, server);
        groups.computeIfAbsent(normalize(server.getGroupName()),ignored -> new ServerGroup(server.getGroupName())).addServer(server);
        Framework.getLogger().info("Server", "Registered server: " + name + ":" + port);
        return server;
    }

    public void unregisterServer(String name) {
        Server server = servers.remove(normalize(name));
        if (server == null) {
            return;
        }
        ServerGroup group = groups.get(normalize(server.getGroupName()));
        if (group != null) {

            group.removeServer(server);
            if (group.getServers().isEmpty()) {
                groups.remove(normalize(group.getName()));
            }
        }
        server.setStatus(Server.Status.OFFLINE);
        Framework.getLogger().info("server","Unregistered server: " + name);
    }

    public Optional<Server> getServer(String name) {
        return Optional.ofNullable(servers.get(normalize(name)));
    }

    public Optional<ServerGroup> getGroup(String name) {
        return Optional.ofNullable(groups.get(normalize(name)));
    }

    public Collection<Server> getServers() {
        return servers.values();
    }

    public Collection<ServerGroup> getGroups() {
        return groups.values();
    }

    public int getOnlineServers() {
        return (int) servers.values().stream().filter(server -> server.getStatus() == Server.Status.ONLINE).count();
    }

    public int getTotalPlayers() {
        return servers.values().stream().filter(server -> server.getStatus() == Server.Status.ONLINE).mapToInt(server -> server.getMetrics().getOnlinePlayers()).sum();
    }

    public void setStatus(String name, Server.Status status) {
        getServer(name).ifPresent(server -> server.setStatus(status));
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}