package de.niconagel.minecraftbackend.utils;

import dev.comgaming.framework.utils.filemanager.DirectoryHandler;
import dev.comgaming.framework.utils.filemanager.FileManager;
import lombok.Getter;

import javax.naming.spi.DirectoryManager;


@Getter
public class FileManagement {

    @Getter
    private static final FileManager fileManager = new FileManager("server.properties");
    @Getter
    private static final DirectoryHandler templatesDirHandler = new DirectoryHandler("templates");
    @Getter
    private static final DirectoryHandler modulesDirHandler = new DirectoryHandler("modules");
    @Getter
    private static final DirectoryHandler tempDirHandler = new DirectoryHandler("temp");
    @Getter
    private static final DirectoryHandler proxyTemplayteDirHandler = new DirectoryHandler("templates\\proxy");
    @Getter
    private static final FileManager proxyFileSetup = new FileManager(proxyTemplayteDirHandler.getPath() + "template.yml");
    @Getter
    private static final DirectoryHandler lobbyTemplayteDirHandler = new DirectoryHandler("templates\\lobby");
    @Getter
    private static final FileManager lobbyFileSetup = new FileManager(lobbyTemplayteDirHandler.getPath() + "template.yml");

    public void setupFiles(){

        tempDirHandler.generateDirectory();
        modulesDirHandler.generateDirectory();
        templatesDirHandler.generateDirectory();
        proxyTemplayteDirHandler.generateDirectory();
        lobbyTemplayteDirHandler.generateDirectory();

        proxyFileSetup.createFile();
        proxyFileSetup.writeInNextFreeLine("motd: 'new Cloudserver'");
        proxyFileSetup.writeInNextFreeLine("forgesupport: false");
        proxyFileSetup.writeInNextFreeLine("host: 0.0.0.0:25565");

    }


}
