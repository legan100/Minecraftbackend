package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.servermanager.Server;
import de.niconagel.minecraftbackend.servermanager.ServerGroup;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

public class CMD_stats_players {

    public static void onCommand() {
        ServerManager manager = MinecraftbackendApplication.getServerManager();
        if (manager == null) {
            Framework.getLogger().warn("console", "ServerManager is not initialized.");
            return;
        }

        Framework.getLogger().info("console", "========== PLAYER STATS ==========");
        Framework.getLogger().info("console", "Network players: " + manager.getTotalPlayers());

        for (ServerGroup group : manager.getGroups()) {
            Framework.getLogger().info("console", "  Group " + group.getName() + ": " + group.getOnlinePlayers() + " players");
            for (Server server : group.getServers()) {
                if (server.isOnline()) {
                    Framework.getLogger().info("console", "    - " + server.getName() + ": " + server.getMetrics().getOnlinePlayers() + "/" + server.getMetrics().getMaxPlayers());
                }
            }
        }
        Framework.getLogger().info("console", "==================================");
    }
}
