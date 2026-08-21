package de.niconagel.minecraftbackend.servermanager;

import lombok.Setter;

import java.nio.file.Path;

public class ServerInstance {

    private final int id;

    private final String name;

    private final ServerType type;

    private final String groupName;

    private final Path directory;

    private final Path jarPath;

    @Setter
    private volatile Process process;

    @Setter
    private volatile boolean running;


    public ServerInstance(
            int id,
            String name,
            ServerType type,
            String groupName,
            Path directory,
            Path jarPath
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.groupName = groupName;
        this.directory = directory;
        this.jarPath = jarPath;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ServerType getType() {
        return type;
    }

    public String getGroupName() {
        return groupName;
    }

    public Path getDirectory() {
        return directory;
    }

    public Path getJarPath() {
        return jarPath;
    }

    public Process getProcess() {
        return process;
    }

    public boolean isRunning() {
        return running;
    }
}