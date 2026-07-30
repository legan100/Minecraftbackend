package de.niconagel.minecraftbackend;

import de.niconagel.minecraftbackend.commands.*;
import de.niconagel.minecraftbackend.servermanager.ServerManager;
import de.niconagel.minecraftbackend.servermanager.SocketServer;
import de.niconagel.minecraftbackend.utils.FileManagement;
import dev.comgaming.framework.Framework;
import dev.comgaming.framework.utils.DatabaseManager;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Scanner;

public class MinecraftbackendApplication {

    @Getter
    private static final Scanner scanner = new Scanner(System.in);

    @Getter
    private static SocketServer socketServer;

    private static DatabaseManager databaseManager;

    public static void main(String[] args) {

        long timeStart = System.currentTimeMillis();
        Framework framework = new Framework();
        framework.init();
        Framework.getLogger().info("console", "Backend is starting");

        FileManagement fileManager2 = new FileManagement();
        FileManagement.setupFiles();

        socketServer = new SocketServer();
        socketServer.start();

        ServerManager serverManager = new ServerManager();
        serverManager.copyProxy();
        serverManager.copyLobby();
        long timeEnd = System.currentTimeMillis();

        Framework.getLogger().info("console","Starttime: " + (timeEnd - timeStart) + " ms.\n");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            handleCommand(input);
        }
    }

    private static void handleCommand(String input) {

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            if(input.charAt(i) != ' '){
                builder.append(input.charAt(i));
            }else{
                break;
            }
        }

        switch (builder.toString()) {

            //TODO:
            //wartung für ein Template
            //globalwartung

            case "clear", "cls" -> CMD_Clear.onCommand();
            case "help" -> CMD_Help.onCommand();
            case "server" -> CMD_Server.onCommand();
            case "stop", "end" -> CMD_Stop.onCommand();
            default -> Framework.getLogger().info("console", "Unknown command. Use 'help'.");
        }
    }

    public static void onStop() {
        Framework.getLogger().info("console", "Backend is stopping");
        try {
            if (socketServer != null) {
                socketServer.stop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Framework.getLogger().info("console", "Backend stopped");
        System.exit(0);
    }
}