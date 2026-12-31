package de.niconagel.minecraftbackend;

import de.niconagel.minecraftbackend.commands.*;
import de.niconagel.minecraftbackend.maintenance.MaintenanceManager;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import de.niconagel.minecraftbackend.servermanager.SocketServer;
import de.niconagel.minecraftbackend.utils.FileManagement;
import dev.comgaming.framework.Framework;

import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class MinecraftbackendApplication {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AtomicBoolean shuttingDown = new AtomicBoolean(false);
    private static SocketServer socketServer;

    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        Framework framework = new Framework();
        framework.init();
        Framework.getLogger().info("console", "====================================");
        Framework.getLogger().info("console", "     MINECRAFT NETWORK BACKEND");
        Framework.getLogger().info("console", "====================================");
        FileManagement.setupFiles();
        socketServer = new SocketServer();
        socketServer.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> shutdown(false)));
        Framework.getLogger().info("console", "Backend started in " + (System.currentTimeMillis() - start) + " ms.");
        startConsole();
    }

    private static void startConsole() {
        while (!shuttingDown.get()) {
            try {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    onStop();
                    break;
                }

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                handleCommand(input);
            } catch (Exception e) {
                if (!shuttingDown.get()) {
                    Framework.getLogger().error("console", e);
                }
            }
        }
    }

    private static void handleCommand(String input) {
        String[] split = input.split("\\s+", 2);
        String command = split[0].toLowerCase();
        String arguments = split.length > 1 ? split[1].trim() : "";
        String[] args = arguments.isEmpty() ? new String[0] : arguments.split("\\s+", 2);

        switch (command) {
            case "help" -> CMD_Help.onCommand();
            case "clear", "cls" -> CMD_Clear.onCommand();
            case "status" -> CMD_Status.onCommand();
            case "servers", "server" -> CMD_ShowServer.onCommand();
            case "stats" -> CMD_stats.onCommand();
            case "stats-players" -> CMD_stats_players.onCommand();
            case "stop", "end", "shutdown" -> onStop();

            case "serverinfo" -> {
                if (arguments.isEmpty()) {
                    Framework.getLogger().warn("console", "Usage: serverinfo <server>");
                    return;
                }
                CMD_ShowServerinfo.onCommand(arguments);
            }
            case "broadcast", "bc" -> {
                if (arguments.isEmpty()) {
                    Framework.getLogger().warn("console", "Usage: broadcast <message>");
                    return;
                }
                socketServer.broadcastGlobal(arguments);
            }
            case "broadcast-group" -> {
                if (args.length < 2) {
                    Framework.getLogger().warn("console", "Usage: broadcast-group <group> <message>");
                    return;
                }
                socketServer.broadcastToGroup(args[0], args[1]);
            }
            case "broadcast-server" -> {
                if (args.length < 2) {
                    Framework.getLogger().warn("console", "Usage: broadcast-server <server> <message>");
                    return;
                }
                socketServer.broadcastToServer(args[0], args[1]);
            }
            case "maintenance" -> CMD_Maintance.onCommand(arguments);
            case "maintenance-group" -> CMD_maintenance_group.onCommand(args);
            case "maintenance-server" -> CMD_maintenance_server.onCommand(args);
            case "restartserver" -> {
                if (arguments.isEmpty()) {
                    Framework.getLogger().warn("console", "Usage: restartserver <server>");
                    return;
                }
                CMD_restartserver.onCommand(arguments);
            }
            default -> Framework.getLogger().warn("console", "Unknown command. Use 'help'.");
        }
    }

    public static SocketServer getSocketServer() {
        return socketServer;
    }

    public static ServerManager getServerManager() {
        return socketServer != null ? socketServer.getServerManager() : null;
    }

    public static MaintenanceManager getMaintenanceManager() {
        return socketServer != null ? socketServer.getMaintenanceManager() : null;
    }

    public static void onStop() {
        shutdown(true);
    }

    private static void shutdown(boolean exit) {
        if (!shuttingDown.compareAndSet(false, true)) {
            return;
        }
        Framework.getLogger().info("console", "Backend is stopping...");
        try {
            if (socketServer != null) {
                socketServer.stop();
            }
        } catch (Exception e) {
            Framework.getLogger().error("console", e);
        }

        Framework.getLogger().info("console", "Backend stopped.");
        if (exit) {
            System.exit(0);
        }
    }
}
