package org.infrastructure;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.infrastructure.database.DatabaseManagement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AppPaths {
    //private AppPaths() {}

    public static final Path DATA_DIR =
            Path.of(System.getProperty("user.home"), "savings_analyzer");

    private static final Logger log = LogManager.getLogger(AppPaths.class.getName());


    public static void createFolders() throws IOException {
        Files.createDirectories(DATA_DIR.resolve("csv"));
        Files.createDirectories(DATA_DIR.resolve("database"));
        Files.createDirectories(DATA_DIR.resolve("logs"));

        log.info("Folders have been created!");
        }

    public static Path getCSVFolder(){
        return DATA_DIR.resolve("csv");
    }

    public static Path getDBFolder(){
        return DATA_DIR.resolve("database");
    }

}