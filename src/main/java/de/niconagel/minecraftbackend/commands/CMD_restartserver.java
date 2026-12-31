package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.network.Packet;
import de.niconagel.minecraftbackend.network.PacketType;
import de.niconagel.minecraftbackend.servermanager.Server;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

public class CMD_restartserver {

    public static void onCommand(String arguments) {
        if (arguments == null || arguments.isBlank()) {
            Framework.getLogger().warn("console", "Usage: restartserver <name>");
            return;
        }

        ServerManager serverManager = MinecraftbackendApplication.getServerManager();
        if (serverManager == null) {
            Framework.getLogger().warn("console", "ServerManager is not initialized.");
            return;
        }

        serverManager.getServer(arguments.trim()).ifPresentOrElse(server -> {
            if (server.getConnection() != null && server.getConnection().isConnected()) {
                server.setStatus(Server.Status.STOPPING);
                server.getConnection().send(
                        new Packet(PacketType.SERVER_RESTART, "Backend").put("server", server.getName())
                );
                Framework.getLogger().info("console", "Restart requested: " + server.getName());
            } else {
                Framework.getLogger().warn("console", "Server is not connected: " + server.getName());
            }
        }, () -> Framework.getLogger().warn("console", "Server not found: " + arguments));
    }
}
