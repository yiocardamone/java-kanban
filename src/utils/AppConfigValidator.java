package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AppConfigValidator {

    private AppConfigValidator() {

    }

    public static void fileExistenceCheck(String filePathDefinition) {
        System.out.println("Creating a file to store serialized tasks and history");

        try {
            Files.createFile(Path.of(filePathDefinition));
        } catch (IOException e) {
            System.out.print("File results.csv already exists");
        }
    }
}
