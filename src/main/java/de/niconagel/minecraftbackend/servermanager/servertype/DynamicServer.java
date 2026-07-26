package de.niconagel.minecraftbackend.servermanager.servertype;

public class DynamicServer implements CloudServer{
    @Override
    public String getName() {
        return "";
    }

    @Override
    public String getHost() {
        return "";
    }

    @Override
    public int getPort() {
        return 0;
    }

    @Override
    public boolean isRunning() {
        return false;
    }

    @Override
    public void startServer() {

    }
}
