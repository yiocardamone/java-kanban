package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AppConfigValidator {

    private AppConfigValidator() {

    }

    public static void fileExistenceCheck(String filePathDefinition) {
        try {
            Files.createFile(Path.of(filePathDefinition));
        } catch (IOException ignored) {

        }
    }
}
