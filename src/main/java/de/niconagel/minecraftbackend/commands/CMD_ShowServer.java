package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.servermanager.Server;
import de.niconagel.minecraftbackend.servermanager.ServerGroup;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

public class CMD_ShowServer {

    public static void onCommand(){

        Framework.getLogger().info("console", "========== REGISTERED SERVERS ==========");
        for (ServerGroup group : MinecraftbackendApplication.getServerManager().getGroups()) {
            Framework.getLogger().info("console", "GROUP: " + group.getName());
            for (Server server : group.getServers()) {
                Framework.getLogger().info("console", "  " + server.getName() + " | " + server.getStatus() + " | Port: " + server.getPort() + " | Players: " + server.getMetrics().getOnlinePlayers());
            }
        }
        Framework.getLogger().info("console", "========================================");
    }
}
