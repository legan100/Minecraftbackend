package de.niconagel.minecraftbackend.servermanager;

import dev.comgaming.framework.utils.filemanager.FileManager;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Server {

    private final String fileLocation;
    private final String name;
    private final int port;

}