
package de.niconagel.minecraftbackend.servermanager;

import de.niconagel.minecraftbackend.network.Packet;
import de.niconagel.minecraftbackend.network.PacketSerializer;
import de.niconagel.minecraftbackend.network.PacketType;
import dev.comgaming.framework.Framework;
import lombok.Getter;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

@Getter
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

    // --------------------------------------------------
    // CONNECTION
    // --------------------------------------------------

    @Override
    public void run() {

        try {
            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            out = new PrintWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            StandardCharsets.UTF_8
                    ),
                    true
            );

            String line;

            while (running && (line = in.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                if (line.length() > MAX_PACKET_SIZE) {
                    sendError("Packet too large");
                    break;
                }

                try {
                    Packet packet = PacketSerializer.deserialize(line);

                    if (packet == null || !packet.isValid()) {
                        sendError("Invalid packet");
                        continue;
                    }

                    socketServer.getPacketManager().handle(this, packet);

                } catch (Exception e) {

                    Framework.getLogger().warn(
                            "ClientConnection",
                            "Invalid packet from "
                                    + socket.getInetAddress()
                    );

                    sendError("Invalid JSON packet");
                }
            }

        } catch (IOException e) {

            if (running) {
                Framework.getLogger().warn(
                        "ClientConnection",
                        "Connection lost: " + e.getMessage()
                );
            }

        } finally {
            disconnect();
        }
    }

    // --------------------------------------------------
    // SEND PACKET
    // --------------------------------------------------

    public void send(Packet packet) {

        if (packet == null) {
            return;
        }

        try {
            send(PacketSerializer.serialize(packet));
        } catch (Exception e) {

            Framework.getLogger().warn(
                    "ClientConnection",
                    "Could not serialize packet: " + e.getMessage()
            );

            disconnect();
        }
    }

    // --------------------------------------------------
    // SEND RAW JSON
    // --------------------------------------------------

    public synchronized void send(String packet) {

        if (!isConnected() || out == null || packet == null) {
            return;
        }

        if (packet.isBlank() || packet.length() > MAX_PACKET_SIZE) {
            return;
        }

        out.println(packet);

        if (out.checkError()) {
            disconnect();
        }
    }

    // --------------------------------------------------
    // ERROR
    // --------------------------------------------------

    public void sendError(String message) {

        send(new Packet(
                PacketType.ERROR,
                "Backend"
        ).put("message", message));
    }

    // --------------------------------------------------
    // SERVER INFORMATION
    // --------------------------------------------------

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

    // --------------------------------------------------
    // DISCONNECT
    // --------------------------------------------------

    public void disconnect() {

        if (!disconnected.compareAndSet(false, true)) {
            return;
        }

        running = false;

        try {
            socket.close();
        } catch (IOException ignored) {
        }

        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException ignored) {
        }

        if (out != null) {
            out.close();
        }

        socketServer.removeClient(this);

        Framework.getLogger().info(
                "ClientConnection",
                "Connection closed: " + socket.getInetAddress()
        );
    }

    // --------------------------------------------------
    // STATUS
    // --------------------------------------------------

    public boolean isConnected() {

        return running
                && !disconnected.get()
                && socket.isConnected()
                && !socket.isClosed();
    }
}
