package de.niconagel.minecraftbackend.servermanager.servertype;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Proxyserver implements CloudServer {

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
