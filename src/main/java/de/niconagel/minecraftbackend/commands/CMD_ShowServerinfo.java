package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.monitoring.ServerMetrics;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

public class CMD_ShowServerinfo {

    public static void onCommand(String name) {
        ServerManager serverManager = MinecraftbackendApplication.getServerManager();
        if (serverManager == null) {
            Framework.getLogger().warn("console", "ServerManager is not initialized.");
            return;
        }

        serverManager.getServer(name).ifPresentOrElse(server -> {
            ServerMetrics metrics = server.getMetrics();

            Framework.getLogger().info("console", "========== SERVER INFO ==========");
            Framework.getLogger().info("console", "Name: " + server.getName());
            Framework.getLogger().info("console", "Group: " + server.getGroupName());
            Framework.getLogger().info("console", "Port: " + server.getPort());
            Framework.getLogger().info("console", "Status: " + server.getStatus());
            Framework.getLogger().info("console", "Players: " + metrics.getOnlinePlayers() + "/" + metrics.getMaxPlayers());
            Framework.getLogger().info("console", "TPS: " + metrics.getTps());
            Framework.getLogger().info("console", "RAM: " + metrics.getRamUsed() + "/" + metrics.getRamMax() + " MB");
            Framework.getLogger().info("console", "CPU: " + metrics.getCpuUsage() + "%");
            Framework.getLogger().info("console", "Latency: " + metrics.getLatency() + " ms");
            Framework.getLogger().info("console", "Uptime: " + metrics.getUptime() + " ms");
            Framework.getLogger().info("console", "=================================");
        }, () -> Framework.getLogger().warn("console", "Server not found: " + name));
    }
}

