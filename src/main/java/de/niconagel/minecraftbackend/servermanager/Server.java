package de.niconagel.minecraftbackend.servermanager;

import lombok.Getter;

import java.util.Objects;

@Getter
public class Server {

    private final String name;
    private final int port;

    public Server(
            String name,
            int port
    ) {
        this.name = name;
        this.port = port;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof Server server)) {
            return false;
        }

        return port == server.port
                && Objects.equals(
                name,
                server.name
        );
    }

    @Override
    public int hashCode() {

        return Objects.hash(
                name,
                port
        );
    }

    @Override
    public String toString() {

        return name + ":" + port;
    }
}