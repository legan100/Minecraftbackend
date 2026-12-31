package de.niconagel.minecraftbackend.commands;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import de.niconagel.minecraftbackend.maintenance.MaintenanceManager;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import dev.comgaming.framework.Framework;

public class CMD_maintenance_group {

    public static void onCommand(String[] args) {
        if (args == null || args.length < 2) {
            Framework.getLogger().warn("console", "Usage: maintenance-group <group> <on|off> [message]");
            return;
        }

        String groupName = args[0];
        String[] parts = args[1].split("\\s+", 2);
        String state = parts[0];

        if (!state.equalsIgnoreCase("on") && !state.equalsIgnoreCase("off")) {
            Framework.getLogger().warn("console", "Invalid state '" + state + "'. Use 'on' or 'off'.");
            return;
        }

        ServerManager serverManager = MinecraftbackendApplication.getServerManager();
        MaintenanceManager maintenanceManager = MinecraftbackendApplication.getMaintenanceManager();
        if (serverManager == null || maintenanceManager == null) {
            Framework.getLogger().warn("console", "Backend managers are not initialized.");
            return;
        }

        if (serverManager.getGroup(groupName).isEmpty()) {
            Framework.getLogger().warn("console", "Group not found: " + groupName);
            return;
        }

        boolean enabled = state.equalsIgnoreCase("on");
        String message = parts.length > 1 ? parts[1] : null;

        maintenanceManager.setGroupMaintenance(groupName, enabled, message);
        Framework.getLogger().info("console", "Group maintenance for '" + groupName + "' set to: " + (enabled ? "ON" : "OFF"));
    }
}
