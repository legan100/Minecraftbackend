package de.niconagel.minecraftbackend.servermanager;

import de.niconagel.minecraftbackend.network.*;
import dev.comgaming.framework.Framework;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public class ClientConnection implements Runnable {

    private static final int MAX_PACKET_SIZE = 65536;
    private final Socket socket;
    private final SocketServer socketServer;
    private BufferedReader in;
    private PrintWriter out;
    private volatile String serverName;
    private volatile int serverPort;
    private volatile boolean running = true;
    private final AtomicBoolean disconnected = new AtomicBoolean(false);

    public ClientConnection(Socket socket, SocketServer socketServer) {
        this.socket = socket;
        this.socketServer = socketServer;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            String line;
            while (running && (line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                if (line.length() > MAX_PACKET_SIZE) {
                    sendError("Packet too large");
                    break;
                }

                try {
                    if (line.startsWith("{")) {
                        Packet packet = PacketSerializer.deserialize(line);
                        if (packet == null || !packet.isValid()) {
                            sendError("Invalid packet");
                            continue;
                        }

                        socketServer.getPacketManager().handle(this, packet);
                    } else {
                        socketServer.handleClientCommand(this, line.trim());
                    }

                } catch (Exception e) {
                    Framework.getLogger().warn("ClientConnection", "Invalid message from " + socket.getInetAddress() + ": " + e.getMessage());
                    sendError("Invalid message");
                }
            }
        } catch (IOException e) {
            if (running) {
                Framework.getLogger().warn("ClientConnection", "Connection lost: " + e.getMessage());
            }
        } finally {
            disconnect();
        }
    }

    public void send(Packet packet) {
        if (packet == null) return;

        try {
            send(PacketSerializer.serialize(packet));
        } catch (Exception e) {
            Framework.getLogger().warn("ClientConnection", "Could not serialize packet: " + e.getMessage());
            disconnect();
        }
    }

    public synchronized void send(String packet) {
        if (!isConnected() || out == null || packet == null) return;
        if (packet.isBlank() || packet.length() > MAX_PACKET_SIZE) return;
        out.println(packet);
        if (out.checkError()) {
            disconnect();
        }
    }

    public void sendError(String message) {
        send(new Packet(PacketType.ERROR, "Backend").put("message", message));
    }

    public void setServerInfo(String name, int port) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid server name");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid server port");
        }
        this.serverName = name;
        this.serverPort = port;
    }

    public String getServerName() {
        return serverName;
    }

    public int getServerPort() {
        return serverPort;
    }

    public SocketServer getSocketServer() {
        return socketServer;
    }

    public Socket getSocket() {
        return socket;
    }

    public void disconnect() {
        if (!disconnected.compareAndSet(false, true)) return;

        running = false;

        try {
            socket.close();
        } catch (IOException ignored) {}

        try {
            if (in != null) in.close();
        } catch (IOException ignored) {}

        if (out != null) out.close();

        socketServer.removeClient(this);
        Framework.getLogger().info("ClientConnection", "Connection closed: " + socket.getInetAddress());
    }

    public boolean isConnected() {
        return running && !disconnected.get() && socket.isConnected() && !socket.isClosed();
    }
}
