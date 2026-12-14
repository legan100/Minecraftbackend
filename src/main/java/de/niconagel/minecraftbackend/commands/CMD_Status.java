package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

public class CMD_Status {

    public static void onCommand(){
        ServerManager manager = MinecraftbackendApplication.getSocketServer().getServerManager();

        Framework.getLogger().info("console", "========== BACKEND STATUS ==========");
        Framework.getLogger().info("console", "SocketServer: " + MinecraftbackendApplication.getSocketServer().isRunning());
        Framework.getLogger().info("console", "Clients: " + MinecraftbackendApplication.getSocketServer().getOnlineClients());
        Framework.getLogger().info("console", "Servers: " + manager.getServers().size());
        Framework.getLogger().info("console", "Online servers: " + manager.getOnlineServers());
        Framework.getLogger().info("console", "Players: " + manager.getTotalPlayers());
        Framework.getLogger().info("console", "Maintenance: " + MinecraftbackendApplication.getSocketServer().isMaintenance());
        Framework.getLogger().info("console", "====================================");
    }
}
