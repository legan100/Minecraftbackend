package de.niconagel.minecraftbackend.servermanager;

import de.niconagel.minecraftbackend.maintenance.MaintenanceManager;
import de.niconagel.minecraftbackend.monitoring.*;
import de.niconagel.minecraftbackend.network.*;
import dev.comgaming.framework.Framework;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class SocketServer {

    private static final int PORT = 10000;
    private static final int HEARTBEAT_TIMEOUT = 45000;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final Set<ClientConnection> clients = ConcurrentHashMap.newKeySet();
    private final ServerManager serverManager = new ServerManager();
    private final PacketManager packetManager = new PacketManager();
    private final MaintenanceManager maintenanceManager = new MaintenanceManager(serverManager);
    private final HeartbeatManager heartbeatManager = new HeartbeatManager(serverManager, HEARTBEAT_TIMEOUT);
    private volatile ExecutorService executor;
    private volatile ServerSocket serverSocket;

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }

        try {
            executor = Executors.newCachedThreadPool();
            serverSocket = new ServerSocket(PORT);
            registerPacketHandlers();
            heartbeatManager.start();
            executor.submit(this::acceptConnections);
            Framework.getLogger().info("SocketServer", "SocketServer started on port " + PORT);
        } catch (IOException e) {
            running.set(false);
            closeServerSocket();
            shutdownExecutor();
            Framework.getLogger().error("SocketServer", "Could not start SocketServer: " + e.getMessage());
        }
    }

    public void stop() {
        if (!running.compareAndSet(true, false)) {
            return;
        }
        broadcastToAll(new Packet(PacketType.BACKEND_SHUTDOWN, "Backend").put("message", "Backend is shutting down"));
        heartbeatManager.stop();
        Set<Server> servers = Set.copyOf(serverManager.getServers());
        servers.forEach(server -> server.setStatus(Server.Status.OFFLINE));
        closeServerSocket();
        clients.forEach(ClientConnection::disconnect);
        clients.clear();
        maintenanceManager.clear();
        shutdownExecutor();
        Framework.getLogger().info("SocketServer", "SocketServer stopped.");
    }

    private void closeServerSocket() {
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {}
        }
    }

    private void shutdownExecutor() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    private void acceptConnections() {
        while (running.get()) {
            try {
                Socket socket = serverSocket.accept();
                socket.setKeepAlive(true);
                socket.setTcpNoDelay(true);
                ClientConnection client = new ClientConnection(socket, this);
                if (!clients.add(client)) {
                    client.disconnect();
                    continue;
                }
                Framework.getLogger().info("SocketServer", "Client connected: " + socket.getInetAddress());
                executor.submit(client);
            } catch (IOException e) {
                if (running.get()) {
                    Framework.getLogger().error("SocketServer", "Accept error: " + e.getMessage());
                }
            } catch (RejectedExecutionException e) {
                if (running.get()) {
                    Framework.getLogger().error("SocketServer", "Could not execute client connection: " + e.getMessage());
                }
            }
        }
    }

    public void removeClient(ClientConnection client) {
        if (client == null) {
            return;
        }

        clients.remove(client);
        String name = client.getServerName();

        if (name != null) {
            Server server = serverManager.getServer(name).orElse(null);
            if (server != null && server.getConnection() == client) {
                serverManager.unregisterServer(name);
            }
            Framework.getLogger().info("SocketServer", "Server disconnected: " + name);
        } else {
            Framework.getLogger().info("SocketServer", "Unregistered client disconnected.");
        }
    }

    private void registerPacketHandlers() {
        packetManager.register(PacketType.REGISTER, this::handleRegister);
        packetManager.register(PacketType.METRICS_REQUEST, this::handleMetricsRequest);
        packetManager.register(PacketType.HEARTBEAT, (client, packet) -> {
            Server server = getClientServer(client);
            if (server == null) {
                client.sendError("Server not registered");
                return;
            }
            server.updateHeartbeat();
            client.send(new Packet(PacketType.HEARTBEAT_RESPONSE, "Backend"));
        });

        packetManager.register(PacketType.METRICS_UPDATE, (client, packet) -> {
            Server server = getClientServer(client);
            if (server == null) {
                client.sendError("Server not registered");
                return;
            }

            try {
                ServerMetrics metrics = server.getMetrics();
                metrics.update(packet.getInt("players"), packet.getInt("maxPlayers"), packet.getDouble("tps"), packet.getDouble("ramUsed"), packet.getDouble("ramMax"), packet.getDouble("cpuUsage"), packet.getLong("uptime"));
                server.updateHeartbeat();
            } catch (Exception e) {
                client.sendError("Invalid metrics data");
                Framework.getLogger().error("SocketServer", "Invalid metrics from " + client.getServerName());
            }
        });

        packetManager.register(PacketType.SERVER_STATUS, (client, packet) -> {
            Server server = getClientServer(client);
            if (server == null) {
                client.sendError("Server not registered");
                return;
            }

            try {
                String status = packet.getString("status");
                if (status == null || status.isBlank()) {
                    throw new IllegalArgumentException();
                }
                server.setStatus(Server.Status.valueOf(status.trim().toUpperCase()));
            } catch (Exception e) {
                client.sendError("Invalid server status");
            }
        });

        packetManager.register(PacketType.BROADCAST_RECEIVED, (client, packet) -> Framework.getLogger().info("SocketServer", "Broadcast acknowledged by " + client.getServerName() + ": " + packet.getString("id")));

        packetManager.register(PacketType.SERVER_STOP, (client, packet) -> {
            Server server = getClientServer(client);
            if (server != null) {
                server.setStatus(Server.Status.STOPPING);
                serverManager.unregisterServer(server.getName());
            }
        });

        packetManager.register(PacketType.PING, (client, packet) -> client.send(new Packet(PacketType.PONG, "Backend").put("timestamp", packet.getLong("timestamp") > 0 ? packet.getLong("timestamp") : System.currentTimeMillis())));

        packetManager.register(PacketType.PONG, (client, packet) -> {
            Server server = getClientServer(client);
            if (server != null) {
                long sent = packet.getLong("timestamp");
                if (sent > 0) {
                    server.getMetrics().updateLatency(System.currentTimeMillis() - sent);
                }
            }
        });
    }

    private void handleRegister(ClientConnection client, Packet packet) {
        String name = packet.getString("name");
        int port = packet.getInt("port");

        if (name == null || name.isBlank() || port < 1 || port > 65535) {
            client.send(new Packet(PacketType.REGISTER_FAILED, "Backend").put("reason", "Invalid server information"));
            return;
        }

        if (client.getServerName() != null) {
            client.send(new Packet(PacketType.REGISTER_FAILED, "Backend").put("reason", "Already registered"));
            return;
        }

        synchronized (serverManager) {
            if (serverManager.getServer(name).isPresent()) {
                client.send(new Packet(PacketType.REGISTER_FAILED, "Backend").put("reason", "Server already registered"));
                return;
            }

            Server server = serverManager.registerServer(name, port);
            if (server == null) {
                client.send(new Packet(PacketType.REGISTER_FAILED, "Backend").put("reason", "Could not register server"));
                return;
            }
            server.setConnection(client);
            client.setServerInfo(name, port);
        }
        client.send(new Packet(PacketType.REGISTER_SUCCESS, "Backend").put("name", name));
        Framework.getLogger().info("SocketServer", "Server connected: " + name);
    }
    private void handleMetricsRequest(ClientConnection client, Packet packet) {
        Server server = getClientServer(client);
        if (server == null) {
            client.sendError("Server not registered");
            return;
        }
        ServerMetrics metrics = server.getMetrics();
        Packet response = new Packet(PacketType.METRICS_RESPONSE, "Backend").put("players", metrics.getOnlinePlayers()).put("maxPlayers", metrics.getMaxPlayers()).put("tps", metrics.getTps()).put("ramUsed", metrics.getRamUsed()).put("ramMax", metrics.getRamMax()).put("cpuUsage", metrics.getCpuUsage()).put("latency", metrics.getLatency()).put("uptime", metrics.getUptime());
        client.send(response);
    }
    private Server getClientServer(ClientConnection client) {
        if (client == null || client.getServerName() == null) {
            return null;
        }
        return serverManager.getServer(client.getServerName()).filter(server -> server.getConnection() == client).orElse(null);
    }

    public void broadcastGlobal(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        broadcastToAll(new Packet(PacketType.GLOBAL_BROADCAST, "Backend").put("message", message));
    }
    public void broadcastToAll(Packet packet) {
        if (packet == null) {
            return;
        }
        clients.forEach(client -> {
            if (client.isConnected()) {
                client.send(packet);
            }
        });
    }
    public void broadcastToGroup(String group, String message) {
        if (group == null || group.isBlank() || message == null || message.isBlank()) {
            return;
        }
        serverManager.getGroup(group).ifPresent(serverGroup -> {
            Packet packet = new Packet(PacketType.GROUP_BROADCAST, "Backend").put("group", serverGroup.getName()).put("message", message);
            serverGroup.getServers().forEach(server -> {
                ClientConnection connection = server.getConnection();
                if (connection != null && connection.isConnected()) {
                    connection.send(packet);
                }
            });
        });
    }
    public void broadcastToServer(String name, String message) {
        if (name == null || name.isBlank() || message == null || message.isBlank()) {
            return;
        }
        serverManager.getServer(name).ifPresent(server -> {
            ClientConnection connection = server.getConnection();
            if (connection != null && connection.isConnected()) {
                connection.send(new Packet(PacketType.SERVER_BROADCAST, "Backend").put("name", server.getName()).put("server", server.getName()).put("message", message));
            }
        });
    }
    public boolean restartServer(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return serverManager.getServer(name).map(server -> {
            ClientConnection connection = server.getConnection();
            if (connection != null && connection.isConnected()) {
                connection.send(new Packet(PacketType.SERVER_RESTART, "Backend").put("server", server.getName()));
                return true;
            }
            return false;
        }).orElse(false);
    }
    public void notifyBackendRestart() {
        broadcastToAll(new Packet(PacketType.BACKEND_RESTART, "Backend")
                .put("message", "Backend is restarting"));
    }

    public void setMaintenance(boolean enabled) {
        maintenanceManager.setGlobalMaintenance(enabled, null);
    }
    public void setMaintenance(boolean enabled, String message) {
        maintenanceManager.setGlobalMaintenance(enabled, message);
    }
    public boolean isMaintenance() {
        return maintenanceManager.isGlobalMaintenance();
    }
    public boolean isRunning() {
        return running.get();
    }
    public int getOnlineClients() {
        return clients.size();
    }
    public int getRegisteredServerCount() {
        return serverManager.getServers().size();
    }
    public Set getClients() {
        return Set.copyOf(clients);
    }
    public ServerManager getServerManager() {
        return serverManager;
    }
    public PacketManager getPacketManager() {
        return packetManager;
    }
    public MaintenanceManager getMaintenanceManager() {
        return maintenanceManager;
    }
    public HeartbeatManager getHeartbeatManager() {
        return heartbeatManager;
    }

    void handleClientCommand(ClientConnection client, String input) {

        if (input == null || input.isBlank()) {
            return;
        }

        String[] parts = input.trim().split("_", 3);
        String command = parts[0].toLowerCase();
        switch (command) {
            case "register" -> {
                if (parts.length < 2 || parts[1].isBlank()) {
                    client.send("verification_error_invalid_uuid");
                    return;
                }
                String uuid = parts[1];

                try {
                    UUID.fromString(uuid);
                } catch (IllegalArgumentException e) {
                    client.send("verification_error_invalid_uuid");
                    return;
                }

                int randomNumber = ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000);
                client.send("verification_" + uuid + "_" + randomNumber);
            }

            case "globalrestart" -> {
                String message = input.substring(4);
                if (message.isBlank()) {
                    return;
                }
                clients.forEach(connection -> {
                    if (connection.isConnected()) {
                        connection.send("bc_globalrestart_allow");
                    }
                });
            }

            default -> {
                client.send("command_error_unknown");
                Framework.getLogger().warn("SocketServer", "Unknown client command: " + input);
            }
        }
    }

}