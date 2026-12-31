package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.servermanager.ServerManager;
import de.niconagel.minecraftbackend.servermanager.SocketServer;
import dev.comgaming.framework.Framework;

public class CMD_stats {

    public static void onCommand(){
        SocketServer socketServer = new SocketServer();
        ServerManager manager = socketServer.getServerManager();

        Framework.getLogger().info("console", "========== NETWORK STATISTICS ==========");
        Framework.getLogger().info("console", "Players: " + manager.getTotalPlayers());
        Framework.getLogger().info("console", "Online servers: " + manager.getOnlineServers());
        Framework.getLogger().info("console", "Total servers: " + manager.getServers().size());
        Framework.getLogger().info("console", "=========================================");
    }
}
