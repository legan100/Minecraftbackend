package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.servermanager.SocketServer;
import dev.comgaming.framework.Framework;

public class CMD_Maintance {

    public static void onCommand(String arguments) {
        SocketServer socketServer = MinecraftbackendApplication.getSocketServer();
        if (socketServer == null) {
            Framework.getLogger().warn("console", "SocketServer is not initialized.");
            return;
        }

        if (arguments == null || arguments.isBlank()) {
            boolean nextState = !socketServer.isMaintenance();
            socketServer.setMaintenance(nextState);
            Framework.getLogger().info("console", "Global maintenance set to: " + (nextState ? "ON" : "OFF"));
            return;
        }

        String[] parts = arguments.trim().split("\\s+", 2);
        String state = parts[0];
        String message = parts.length > 1 ? parts[1] : null;

        if (state.equalsIgnoreCase("on")) {
            socketServer.setMaintenance(true, message);
            Framework.getLogger().info("console", "Global maintenance set to: ON");
        } else if (state.equalsIgnoreCase("off")) {
            socketServer.setMaintenance(false, message);
            Framework.getLogger().info("console", "Global maintenance set to: OFF");
        } else {
            Framework.getLogger().warn("console", "Usage: maintenance [on|off] [message]");
        }
    }
}
