package de.niconagel.minecraftbackend.commands;

import dev.comgaming.framework.Framework;

public class CMD_Help {

    public static void onCommand() {
        Framework.getLogger().info("console", "========== COMMANDS ==========");
        Framework.getLogger().info("console", "help");
        Framework.getLogger().info("console", "clear");
        Framework.getLogger().info("console", "status");
        Framework.getLogger().info("console", "servers");
        Framework.getLogger().info("console", "serverinfo <name>");
        Framework.getLogger().info("console", "broadcast <message>");
        Framework.getLogger().info("console", "broadcast-group <group> <message>");
        Framework.getLogger().info("console", "broadcast-server <server> <message>");
        Framework.getLogger().info("console", "maintenance [on|off] [message]");
        Framework.getLogger().info("console", "maintenance-group <group> <on|off> [message]");
        Framework.getLogger().info("console", "maintenance-server <server> <on|off> [message]");
        Framework.getLogger().info("console", "stats");
        Framework.getLogger().info("console", "stats-players");
        Framework.getLogger().info("console", "restartserver <name>");
        Framework.getLogger().info("console", "stop");
        Framework.getLogger().info("console", "==============================");
    }
}
