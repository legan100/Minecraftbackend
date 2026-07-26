package de.niconagel.minecraftbackend.servermanager;

import lombok.Getter;

@Getter
public class Server {

    private final String fileLocation;
    private final String name;
    private final int port;

    public Server(String fileLocation, String name, int port) {
        this.fileLocation = fileLocation;
        this.name = name;
        this.port = port;
    }
}