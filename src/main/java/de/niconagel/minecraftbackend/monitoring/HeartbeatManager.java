package de.niconagel.minecraftbackend.monitoring;

import de.niconagel.minecraftbackend.network.Packet;
import de.niconagel.minecraftbackend.network.PacketType;
import de.niconagel.minecraftbackend.servermanager.Server;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

import java.util.concurrent.*;

public class HeartbeatManager {

    private final ServerManager serverManager;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final long timeout;

    public HeartbeatManager(ServerManager serverManager, long timeout) {
        this.serverManager = serverManager;
        this.timeout = timeout;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::checkServers, 10, 10, TimeUnit.SECONDS);
    }

    public void checkServers() {
        long now = System.currentTimeMillis();
        for (Server server : serverManager.getServers()) {
            if (server.getStatus() != Server.Status.ONLINE) {
                continue;
            }

            if (now - server.getLastHeartbeat() > timeout) {
                Framework.getLogger().warn("HeartbeatManager","Heartbeat timeout: " + server.getName());
                server.setStatus(Server.Status.OFFLINE);
                serverManager.unregisterServer(server.getName());
            }
        }
    }

    public void sendHeartbeatRequests() {
        for (Server server : serverManager.getServers()) {
            if (server.getConnection() != null) {
                server.getConnection().send(String.valueOf(new Packet(PacketType.PING, "Backend")));
            }
        }
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}
