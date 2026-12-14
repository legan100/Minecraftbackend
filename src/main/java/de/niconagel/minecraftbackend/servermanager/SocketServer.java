package de.niconagel.minecraftbackend.servermanager;

import de.niconagel.minecraftbackend.MinecraftbackendApplication;
import dev.comgaming.framework.Framework;
import lombok.Getter;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class SocketServer {

    private static final int PORT = 10000;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final AtomicBoolean maintenance = new AtomicBoolean(false);
    private ServerSocket serverSocket;
    private volatile boolean running;
    @Getter
    private final Set<ClientConnection> clients = ConcurrentHashMap.newKeySet();
    @Getter
    private final Set<Server> registeredServers = ConcurrentHashMap.newKeySet();
    @Getter
    private final ServerManager serverManager;

    public SocketServer(ServerManager serverManager) {
        this.serverManager = serverManager;
    }

    public boolean isMaintenance() {
        return maintenance.get();
    }

    public void setMaintenance(boolean value) {
        maintenance.set(value);
        broadcast(value ? "maintenance_enabled" : "maintenance_disabled");
    }

    public void toggleMaintenance() {
        setMaintenance(!maintenance.get());
    }

    public void start() {
        if (running) {
            Framework.getLogger().info("console", "SocketServer is already running.");
            return;
        }

        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            Framework.getLogger().info("console","SocketServer started on port " + PORT);
            executor.submit(this::acceptConnections);
        } catch (IOException e) {
            Framework.getLogger().error("console", "Could not start SocketServer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void acceptConnections() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                socket.setKeepAlive(true);
                socket.setTcpNoDelay(true);
                ClientConnection client = new ClientConnection(socket,this);
                clients.add(client);
                Framework.getLogger().info("console", "Client connected: "+ socket.getInetAddress());
                executor.submit(client);
            } catch (IOException e) {
                if (running) {
                    Framework.getLogger().error("console", "Error accepting client: "+ e.getMessage());
                }
            }
        }
    }

    public void handleIncomingMessage(ClientConnection client, String message) {

        if (message == null || message.isBlank())
            return;

        try {
            if (isMaintenance()) {boolean allowed = message.startsWith("maintenance_bypass") || message.startsWith("statsport_");
                if (!allowed) {
                    client.send("server_in_maintenance");
                    return;
                }
            }

            if (message.startsWith("statsport_")) {
                registerServer(client, message);
                return;
            }

            if (message.equals("bc_backendrestart")) {
                broadcast("bc_backendrestart");
                MinecraftbackendApplication.onStop();
                return;
            }

            if (message.startsWith("bc_globalbroadcast")) {
                String text = message.substring( "bc_globalbroadcast".length()).trim();
                broadcast("gbc_" + text);
            }
        } catch (Exception e) {
            Framework.getLogger().error("console","Error handling message: "+ message);
            e.printStackTrace();
        }
    }

    private void registerServer(ClientConnection client, String message) {
        try {
            String data = message.substring("statsport_".length());
            String[] parts =data.split("_");
            if (parts.length != 2) {
                Framework.getLogger().error("clientmanagement","Invalid server registration: " + message);
                return;
            }

            String name = parts[0];
            int port = Integer.parseInt(parts[1]);
            client.setServerInfo(name,port);
            registeredServers.removeIf(server -> server.getName().equalsIgnoreCase(name));

            Server server = new Server(name, port);
            registeredServers.add(server);

            Framework.getLogger().info("clientmanagement","Registered server: " + name + ":" + port);

            String groupName = extractGroupName(name);

            if (groupName != null) {
                if (!serverManager.hasServerGroup(groupName)) {
                    serverManager.createServerGroup(
                            groupName
                    );
                    Framework.getLogger().info("clientmanagement","Automatically created "+ "server group: " + groupName);
                }
            }
        } catch (NumberFormatException e) {
            Framework.getLogger().error("clientmanagement","Invalid port in server registration: " + message);
        } catch (Exception e) {
            Framework.getLogger().error("clientmanagement","Invalid server registration: " + message);
            e.printStackTrace();
        }
    }

    private String extractGroupName(String serverName) {

        if (serverName == null ||serverName.isBlank()) {
            return null;
        }

        int separator = serverName.lastIndexOf("-");

        if (separator <= 0) {
            return serverName;
        }

        String suffix = serverName.substring(separator + 1);

        if (suffix.matches("\\d+")) {
            return serverName.substring(0, separator);
        }
        return serverName;
    }

    public void broadcast(String message) {

        if (message == null ||message.isBlank()) {
            return;
        }

        clients.forEach(client -> {
            try {
                client.send(message);
            } catch (Exception ignored) {}
        });
    }

    public void broadcastToGroup(String groupName,String message) {
        if (groupName == null || message == null) {
            return;
        }

        clients.forEach(client -> {
            Server server = getRegisteredServer(client);
            if (server == null) {
                return;
            }

            String clientGroup = extractGroupName(server.getName());

            if (!groupName.equalsIgnoreCase(clientGroup)) {
                return;
            }

            try {
                client.send(message);
            } catch (Exception ignored) {}
        });
    }

    private Server getRegisteredServer(ClientConnection client) {
        if (client.getServerName() == null) {
            return null;
        }
        return registeredServers.stream().filter(server ->server.getName().equalsIgnoreCase(client.getServerName())).findFirst().orElse(null);
    }

    public void removeClient(ClientConnection client) {
        clients.remove(client);
        String serverName = client.getServerName();

        if (serverName != null) {
            registeredServers.removeIf(
                    server -> server.getName().equalsIgnoreCase(serverName)
            );
        }

        Framework.getLogger().info("console", "Client disconnected. Online: "+ clients.size());
    }

    public int getOnlineClients() {
        return clients.size();
    }

    public int getRegisteredServerCount() {
        return registeredServers.size();
    }

    public void stop() {
        if (!running) {
            return;
        }

        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
        clients.forEach(ClientConnection::disconnect);
        clients.clear();
        registeredServers.clear();
        executor.shutdownNow();
        Framework.getLogger().info("console","SocketServer stopped");
    }
}