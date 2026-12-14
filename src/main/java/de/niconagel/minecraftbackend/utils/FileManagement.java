package de.niconagel.minecraftbackend.utils;

import dev.comgaming.framework.Framework;
import dev.comgaming.framework.utils.filemanager.DirectoryHandler;
import dev.comgaming.framework.utils.filemanager.FileManager;
import lombok.Getter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

public final class FileManagement {

    public FileManagement() {}

    @Getter
    private static final FileManager fileManager = new FileManager("server.properties");
    @Getter
    private static final DirectoryHandler templatesDirHandler = new DirectoryHandler("templates");
    @Getter
    private static final DirectoryHandler modulesDirHandler = new DirectoryHandler("modules");
    @Getter
    private static final DirectoryHandler tempDirHandler = new DirectoryHandler("temp");
    @Getter
    private static final DirectoryHandler proxyTemplateDirHandler = new DirectoryHandler("templates/proxy");
    @Getter
    private static final DirectoryHandler lobbyTemplateDirHandler = new DirectoryHandler("templates/lobby");
    @Getter
    private static final FileManager proxxyFileHandler = new FileManager("templates/proxy/template.yml");
    @Getter
    private static final FileManager lobbyFileHandler = new FileManager("templates/lobby/template.yml");
    @Getter
    private static final FileManager bungeeFileHandler = new FileManager("templates/proxy/BungeeCord.jar");
    @Getter
    private static final FileManager paperFileHandler = new FileManager("templates/lobby/paper.jar");
    @Getter
    private static final DirectoryHandler proxyTempFileHandler = new DirectoryHandler("temp/proxy");

    public static void setupFiles() {
        Framework.getLogger().info("FileManagement", tempDirHandler.generateDirectory());
        Framework.getLogger().info("FileManagement", modulesDirHandler.generateDirectory());
        Framework.getLogger().info("FileManagement", templatesDirHandler.generateDirectory());
        Framework.getLogger().info("FileManagement", proxyTemplateDirHandler.generateDirectory());
        Framework.getLogger().info("FileManagement", lobbyTemplateDirHandler.generateDirectory());
        Framework.getLogger().info("FileManagement", proxyTempFileHandler.generateDirectory());

        if(!proxxyFileHandler.exists()){
            proxxyFileHandler.createFile();
            proxxyFileHandler.writeInNextFreeLine("motd: 'new Cloudserver'");
            proxxyFileHandler.writeInNextFreeLine("forgesupport: false");
            proxxyFileHandler.writeInNextFreeLine("host: 127.0.0.1:25565");
            proxxyFileHandler.writeInNextFreeLine("max_players: 50");
            proxxyFileHandler.writeInNextFreeLine("minProxys: 1");
            proxxyFileHandler.writeInNextFreeLine("maxProxys: 3");
            proxxyFileHandler.writeInNextFreeLine("AverageUtilisationNewProxy: 80");
        }

        if(!bungeeFileHandler.exists()){
            try {
                download("https://hub.spigotmc.org/jenkins/job/BungeeCord/2085/artifact/bootstrap/target/BungeeCord.jar", Path.of("/home/Netzwerk/backend/templates/proxy/BungeeCord.jar"));
                System.out.println("Download abgeschlossen.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if(!paperFileHandler.exists()){
            try {
                download("https://fill-data.papermc.io/v1/objects/defe82c1c89067186895de34cf32983e9f5a2ea387cfe7597c020faebb98ca16/paper-26.2-84.jar", Path.of("/home/Netzwerk/backend/templates/lobby/paper.jar"));
                System.out.println("Download abgeschlossen.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void download(String url, Path destination) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        client.send(request, HttpResponse.BodyHandlers.ofFile(destination));
    }
}
