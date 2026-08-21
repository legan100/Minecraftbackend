package de.niconagel.minecraftbackend;

import de.niconagel.minecraftbackend.commands.*;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import de.niconagel.minecraftbackend.servermanager.SocketServer;
import de.niconagel.minecraftbackend.utils.FileManagement;
import dev.comgaming.framework.Framework;
import lombok.Getter;
import java.util.Scanner;

public class MinecraftbackendApplication {

    @Getter
    private static final Scanner scanner = new Scanner(System.in);
    @Getter
    private static SocketServer socketServer;
    @Getter
    private static final ServerManager serverManager = new ServerManager();

    public static void main(String[] args) {

        long timeStart = System.currentTimeMillis();
        Framework framework = new Framework();
        framework.init();
        Framework.getLogger().info("console", "Backend is starting...");
        FileManagement.setupFiles();
        socketServer = new SocketServer(serverManager);
        socketServer.start();
        long timeEnd = System.currentTimeMillis();

        Framework.getLogger().info("console", "Starttime: " + (timeEnd - timeStart) + " ms.");


        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (socketServer != null) {
                onStop();
            }
        }));

        while (true) {
            try {
                System.out.print("> ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                handleCommand(input);

            } catch (Exception e) {
                Framework.getLogger().error("console", "Error while reading console input: " + e.getMessage());
                break;
            }
        }
    }

    private static void handleCommand(String input) {

        String[] args = input.split("\\s+");
        String command = args[0].toLowerCase();

        //TODO:
        //wartung für ein Template
        //globalwartung

        switch (command) {
            case "clear", "cls" -> CMD_Clear.onCommand();
            case "help" -> CMD_Help.onCommand();
            case "server" -> CMD_Server.onCommand();
            case "stop", "end" -> {onStop();}
            default -> Framework.getLogger().info("console", "Unknown command. Use 'help'.");
        }
    }

    public static void onStop() {
        Framework.getLogger().info("console", "Backend is stopping...");
        try {
            if (socketServer != null) {
                socketServer.stop();
            }

            for (var server : serverManager.getServers()) {
                try {
                    serverManager.stopServer(server);
                } catch (Exception e) {
                    Framework.getLogger().error("console", "Could not stop server " + server.getName() + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            Framework.getLogger().error("console", "Error while stopping backend: " + e.getMessage());
        }

        Framework.getLogger().info("console", "Backend stopped.");
        System.exit(0);
    }
}