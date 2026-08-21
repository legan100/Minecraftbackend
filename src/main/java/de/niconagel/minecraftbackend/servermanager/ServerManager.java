package de.niconagel.minecraftbackend.servermanager;

import dev.comgaming.framework.Framework;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerManager {

    private final AtomicInteger serverCounter = new AtomicInteger(0);
    private final Path proxyBaseDir = Paths.get("/home/Netzwerk/backend/temp/proxy");
    private final Path lobbyBaseDir = Paths.get("/home/Netzwerk/backend/temp/lobby");
    private final Path proxyTemplate = Paths.get("/home/Netzwerk/backend/templates/proxy/BungeeCord.jar");
    private final Path lobbyTemplate = Paths.get("/home/Netzwerk/backend/templates/lobby/paper.jar");
    private final Map<Integer, ServerInstance> servers = new ConcurrentHashMap<>();
    private final Map<String, ServerGroup> serverGroups = new ConcurrentHashMap<>();

    public ServerGroup createServerGroup(String groupName) {
        validateGroupName(groupName);
        String normalizedName = normalizeGroupName(groupName);
        ServerGroup group = new ServerGroup(normalizedName);
        ServerGroup existing = serverGroups.putIfAbsent(normalizedName, group);

        if (existing != null) {
            throw new IllegalArgumentException("Die Servergruppe '" + normalizedName + "' existiert bereits."
            );
        }

        logInfo("Servergruppe '" + normalizedName +"' wurde erstellt.");
        return group;
    }

    public boolean deleteServerGroup(String groupName) {
        String normalizedName = normalizeGroupName(groupName);
        ServerGroup group = serverGroups.get(normalizedName);

        if (group == null) {
            return false;
        }

        if (!group.getServers().isEmpty()) {
            throw new IllegalStateException("Die Servergruppe '" + normalizedName + "' enthält noch Server. " + "Stoppe zuerst die Gruppe.");
        }

        serverGroups.remove(normalizedName);
        logInfo("Servergruppe '" + normalizedName + "' wurde gelöscht.");
        return true;
    }

    public ServerGroup getServerGroup(String groupName) {
        if (groupName == null) {
            return null;
        }
        return serverGroups.get(normalizeGroupName(groupName));
    }

    public boolean hasServerGroup(String groupName) {
        return getServerGroup(groupName) != null;
    }

    public Collection<ServerGroup> getServerGroups() {
        return Collections.unmodifiableCollection(new ArrayList<>(serverGroups.values()));
    }

    public ServerInstance createProxy(String groupName) {
        return createServer(ServerType.PROXY, groupName);
    }

    public ServerInstance createLobby(String groupName) {
        return createServer(ServerType.LOBBY, groupName);
    }

    private ServerInstance createServer(ServerType type, String groupName) {

        String normalizedGroupName = normalizeGroupName(groupName);
        ServerGroup group = serverGroups.get(normalizedGroupName);

        if (group == null) {
            throw new IllegalArgumentException("Die Servergruppe '" + normalizedGroupName + "' existiert nicht.");
        }

        int id = serverCounter.getAndIncrement();
        String serverName = type.getDisplayName().toLowerCase() + "-" + id;
        Path baseDirectory = getBaseDirectory(type);
        Path serverDirectory = baseDirectory.resolve(serverName);
        Path jarPath = serverDirectory.resolve(type.getJarName());

        try {
            Files.createDirectories(serverDirectory);
            Files.copy(getTemplate(type), jarPath, StandardCopyOption.REPLACE_EXISTING);

            ServerInstance server = new ServerInstance(id, serverName, type, normalizedGroupName, serverDirectory, jarPath);
            servers.put(id, server);
            group.addServer(server);
            logInfo(serverName + " wurde für Servergruppe '" + normalizedGroupName + "' erstellt.");
            return server;
        } catch (IOException e) {
            logError("Fehler beim Erstellen von " + serverName + ": " + e.getMessage());
            return null;
        }
    }

    public void startServer(int serverId) {
        ServerInstance server = servers.get(serverId);
        if (server == null) {
            throw new IllegalArgumentException("Server mit ID " + serverId + " wurde nicht gefunden.");
        }

        startServer(server);
    }


    public void startServer(ServerInstance server) {

        if (server == null) {
            return;
        }

        if (server.isRunning()) {
            logInfo(server.getName() + " läuft bereits.");
            return;
        }

        try {
            ProcessBuilder processBuilder = new ProcessBuilder("java", "-jar", server.getJarPath().getFileName().toString());
            processBuilder.directory(server.getDirectory().toFile()).redirectErrorStream(true);
            Process process = processBuilder.start();
            server.setProcess(process);
            server.setRunning(true);
            logInfo(server.getName() + " wurde gestartet.");

        } catch (IOException e) {
            logError("Fehler beim Starten von " + server.getName() + ": " + e.getMessage());
        }
    }

    public void stopServer(int serverId) {
        ServerInstance server = servers.get(serverId);
        if (server == null) {
            return;
        }

        stopServer(server);
    }

    public void stopServer(ServerInstance server) {
        if (server == null) {
            return;
        }

        Process process = server.getProcess();

        if (process != null && process.isAlive()) {
            logInfo(server.getName() + " wird gestoppt.");
            process.destroy();
            try {
                boolean stopped = process.waitFor(10, TimeUnit.SECONDS);
                if (!stopped) {
                    logInfo(server.getName() + " reagiert nicht. " + "Prozess wird erzwungen beendet.");
                    process.destroyForcibly();
                    process.waitFor(5, TimeUnit.SECONDS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                process.destroyForcibly();
            }
        }
        server.setRunning(false);
        server.setProcess(null);
        deleteServerDirectory(server);
        servers.remove(server.getId());
        ServerGroup group = getServerGroup(server.getGroupName());
        if (group != null) {
            group.removeServer(server);
        }
        logInfo(server.getName() + " wurde gestoppt und gelöscht.");
    }

    public void startServerGroup(String groupName) {
        ServerGroup group = getRequiredServerGroup(groupName);
        for (ServerInstance server :group.getServers()) {
            startServer(server);
        }

        logInfo("Servergruppe '" + group.getName() + "' wurde gestartet.");
    }

    public void stopServerGroup(String groupName) {
        ServerGroup group = getRequiredServerGroup(groupName);
        List<ServerInstance> instances = new ArrayList<>(group.getServers());
        logInfo("Stoppe Servergruppe '" + group.getName() + "' mit " + instances.size() + " Servern.");
        for (ServerInstance server : instances) {
            stopServer(server);
        }
        logInfo("Servergruppe '" +group.getName() + "' wurde vollständig gestoppt.");
    }

    public void destroyServerGroup(String groupName) {
        ServerGroup group = getRequiredServerGroup(groupName);
        stopServerGroup(group.getName());
        serverGroups.remove(group.getName());

        logInfo("Servergruppe '" + group.getName() + "' wurde vollständig zerstört.");
    }

    public ServerInstance getServer(int serverId) {
        return servers.get(serverId);
    }

    public Collection<ServerInstance> getServers() {
        return Collections.unmodifiableCollection(
                new ArrayList<>(servers.values())
        );
    }

    public int getServerCount() {
        return servers.size();
    }

    private void deleteServerDirectory(ServerInstance server) {
        Path directory = server.getDirectory();

        if (!Files.exists(directory)) {
            return;
        }

        try (var paths =Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new RuntimeException("Fehler beim Löschen von: " + path, e);
                }
            });
        } catch (IOException | RuntimeException e) {
            logError("Fehler beim Löschen von " +server.getName() +": " +e.getMessage());
        }
    }

    private Path getBaseDirectory(ServerType type) {
        return type == ServerType.PROXY ? proxyBaseDir : lobbyBaseDir;
    }

    private Path getTemplate(ServerType type) {
        return type == ServerType.PROXY ? proxyTemplate : lobbyTemplate;
    }

    private ServerGroup getRequiredServerGroup(String groupName) {
        ServerGroup group = getServerGroup(groupName);

        if (group == null) {
            throw new IllegalArgumentException("Die Servergruppe '" + groupName + "' existiert nicht.");
        }
        return group;
    }

    private String normalizeGroupName(String groupName) {
        if (groupName == null) {
            throw new IllegalArgumentException("Der Gruppenname darf nicht null sein.");
        }
        return groupName.trim();
    }

    private void validateGroupName(String groupName) {
        String name =normalizeGroupName(groupName);
        if (name.isBlank()) {
            throw new IllegalArgumentException("Der Gruppenname darf nicht leer sein.");
        }
        if (!name.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Der Gruppenname darf nur " + "Buchstaben, Zahlen, '_' und '-' enthalten.");
        }
    }

    private void logInfo(String message) {
        Framework.getLogger().info("ServerManager", message);
    }

    private void logError(String message) {
        Framework.getLogger().error("ServerManager", message);
    }
}