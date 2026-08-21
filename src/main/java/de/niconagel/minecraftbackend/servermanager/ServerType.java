package de.niconagel.minecraftbackend.servermanager;

public enum ServerType {

    PROXY("Proxy", "BungeeCord.jar"),
    LOBBY("Lobby", "paper.jar");

    private final String displayName;
    private final String jarName;

    ServerType(String displayName, String jarName) {
        this.displayName = displayName;
        this.jarName = jarName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getJarName() {
        return jarName;
    }
}