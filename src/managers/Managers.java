package managers;

import java.nio.file.Path;

public class Managers {
    public static TaskManager getDefault() {
        return new InMemoryTasksManager();
    }

    public static HistoryManager getDefaultHistory() {
        return new InMemoryHistoryManager();
    }

    public static FileBackedTasksManager getDefaultFileBackedManager(String filePathDefinition) {
        return new FileBackedTasksManager(filePathDefinition);
    }

    public static TaskManager getDefaultHttpManager(String filePathDefinition) {
        return new HttpTasksManager(filePathDefinition);
    }
}