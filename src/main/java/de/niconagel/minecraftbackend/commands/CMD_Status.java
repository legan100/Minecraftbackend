package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import de.niconagel.minecraftbackend.servermanager.SocketServer;
import dev.comgaming.framework.Framework;

public class CMD_Status {

    public static void onCommand() {
        SocketServer socketServer = MinecraftbackendApplication.getSocketServer();
        if (socketServer == null) {
            Framework.getLogger().warn("console", "SocketServer is not initialized.");
            return;
        }

        ServerManager manager = socketServer.getServerManager();

        Framework.getLogger().info("console", "========== BACKEND STATUS ==========");
        Framework.getLogger().info("console", "SocketServer: " + socketServer.isRunning());
        Framework.getLogger().info("console", "Clients: " + socketServer.getOnlineClients());
        Framework.getLogger().info("console", "Servers: " + manager.getServers().size());
        Framework.getLogger().info("console", "Online servers: " + manager.getOnlineServers());
        Framework.getLogger().info("console", "Players: " + manager.getTotalPlayers());
        Framework.getLogger().info("console", "Maintenance: " + socketServer.isMaintenance());
        Framework.getLogger().info("console", "====================================");
    }
}
