package de.niconagel.minecraftbackend.servermanager.servertype;

public interface CloudServer {

    String type = "";
    String host = "";
    int port = 0;
    String name = "";
    boolean savingAfterStopping = false;

    String getType();
    String getName();
    String getHost();
    int getPort();
    boolean isRunning();
    void startServer();
}
