package de.niconagel.minecraftbackend.servermanager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServerGroup {

    private final String name;

    private final List<ServerInstance> servers =
            new CopyOnWriteArrayList<>();

    public ServerGroup(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addServer(ServerInstance server) {
        if (server == null) {
            return;
        }

        if (!servers.contains(server)) {
            servers.add(server);
        }
    }

    public void removeServer(ServerInstance server) {
        servers.remove(server);
    }

    public List<ServerInstance> getServers() {
        return Collections.unmodifiableList(
                new ArrayList<>(servers)
        );
    }

    public int getServerCount() {
        return servers.size();
    }

    public int getRunningServerCount() {
        int count = 0;

        for (ServerInstance server : servers) {
            if (server.isRunning()) {
                count++;
            }
        }

        return count;
    }

    public List<ServerInstance> getServers(ServerType type) {
        List<ServerInstance> result = new ArrayList<>();

        for (ServerInstance server : servers) {
            if (server.getType() == type) {
                result.add(server);
            }
        }

        return Collections.unmodifiableList(result);
    }

    public int getServerCount(ServerType type) {
        int count = 0;

        for (ServerInstance server : servers) {
            if (server.getType() == type) {
                count++;
            }
        }

        return count;
    }

    @Override
    public String toString() {
        return "ServerGroup{" +
                "name='" + name + '\'' +
                ", servers=" + servers.size() +
                '}';
    }
}