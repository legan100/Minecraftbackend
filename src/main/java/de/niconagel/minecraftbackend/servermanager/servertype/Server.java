package de.niconagel.minecraftbackend.servermanager.servertype;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Server implements CloudServer{
    @Override
    public String getType() {
        return "";
    }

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
