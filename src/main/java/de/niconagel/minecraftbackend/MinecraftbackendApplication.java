package de.niconagel.minecraftbackend;

import de.niconagel.minecraftbackend.commands.*;
import de.niconagel.minecraftbackend.servermanager.*;
import de.niconagel.minecraftbackend.utils.FileManagement;
import dev.comgaming.framework.Framework;
import lombok.Getter;

import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class MinecraftbackendApplication {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AtomicBoolean shuttingDown = new AtomicBoolean(false);
    @Getter
    private static SocketServer socketServer;
    @Getter
    private static ServerManager serverManager;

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
                if (input.isEmpty()) continue;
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
        String arguments = split.length > 1 ? split[1] : "";

        String[] args = arguments.split("\\s+", 2);

        if(arguments.isBlank()|| arguments.equalsIgnoreCase("")|| arguments.equalsIgnoreCase(" ")){
            Framework.getLogger().info("console", "not allowd argument");
        }

        switch (command) {

            case "help" -> CMD_Help.onCommand();
            case "clear", "cls" -> CMD_Clear.onCommand();
            case "status" -> CMD_Status.onCommand();
            case "servers", "server" -> CMD_ShowServer.onCommand();
            case "serverinfo" -> CMD_ShowServerinfo.onCommand(arguments);
            case "broadcast", "bc" -> socketServer.broadcastGlobal(arguments);
            case "broadcast-group" -> socketServer.broadcastToGroup(args[0], args[1]);
            case "broadcast-server" -> socketServer.broadcastToServer(args[0], args[1]);
            case "maintenance" -> CMD_Maintance.onCommand();
            case "maintenance-group" -> CMD_maintenance_group.onCommand();
            case "maintenance-server" -> CMD_maintenance_server.onCommand();
            case "stats" -> CMD_stats.onCommand();
            case "stats-players" -> CMD_stats_players.onCommand();
            case "restartserver" -> CMD_restartserver.onCommand(arguments);
            case "stop", "end", "shutdown" -> onStop();
            default -> Framework.getLogger().warn("console", "Unknown command. Use 'help'.");
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 0) return "Unavailable";
        return String.format("%.2f MB", bytes / 1024.0 / 1024.0);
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

        scanner.close();
        Framework.getLogger().info("console", "Backend stopped.");
        if (exit) {
            System.exit(0);
        }
    }
}