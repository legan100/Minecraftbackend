package de.niconagel.minecraftbackend.servermanager;

import dev.comgaming.framework.Framework;
import dev.comgaming.framework.utils.filemanager.DirectoryHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerManager {

    private final AtomicInteger proxyCounter = new AtomicInteger(0);
    private final AtomicInteger lobbyCounter = new AtomicInteger(0);

    public void copyProxy() {
        int proxyId = proxyCounter.getAndIncrement();
        Path proxyDir = Paths.get("/home/Netzwerk/backend/temp/proxy/proxy-" + proxyId);
        Path sourceJar = Paths.get("/home/Netzwerk/backend/templates/proxy/BungeeCord.jar");
        Path targetJar = proxyDir.resolve("BungeeCord.jar");
        try {
            DirectoryHandler directoryHandler = new DirectoryHandler();
            directoryHandler.generateDirectory(proxyDir.toString());
            Files.copy(sourceJar, targetJar, StandardCopyOption.REPLACE_EXISTING);
            Framework.getLogger().info("ProxyManager", "Proxy-" + proxyId + " wurde erstellt.");
        } catch (IOException e) {
            Framework.getLogger().error("ProxyManager","Fehler beim Erstellen von Proxy-" + proxyId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void copyLobby() {
        int lobbyID = lobbyCounter.getAndIncrement();
        Path lobbyDir = Paths.get("/home/Netzwerk/backend/temp/lobby/lobby-" + lobbyID);
        Path sourceJar = Paths.get("/home/Netzwerk/backend/templates/lobby/paper.jar");
        Path targetJar = lobbyDir.resolve("paper.jar");
        try {
            DirectoryHandler directoryHandler = new DirectoryHandler();
            directoryHandler.generateDirectory(lobbyDir.toString());
            Files.copy(sourceJar, targetJar, StandardCopyOption.REPLACE_EXISTING);
            Framework.getLogger().info("ProxyManager", "lobby-" + lobbyID + " wurde erstellt.");
        } catch (IOException e) {
            Framework.getLogger().error("ProxyManager","Fehler beim Erstellen von Proxy-" + lobbyID + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}