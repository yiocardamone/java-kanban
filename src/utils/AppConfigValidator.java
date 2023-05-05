package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AppConfigValidator {

    private AppConfigValidator() {

    }

    public static Path fileExistenceCheck(Path filePathDefinition) {
        try {
            Files.createFile(filePathDefinition);
        } catch (IOException ignored) {

        }
        return filePathDefinition;
    }
}
