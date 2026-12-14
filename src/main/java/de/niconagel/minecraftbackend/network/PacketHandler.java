
package de.niconagel.minecraftbackend.network;

import de.niconagel.minecraftbackend.servermanager.ClientConnection;

@FunctionalInterface
public interface PacketHandler {

    void handle(ClientConnection client, Packet packet) throws InterruptedException;
}
