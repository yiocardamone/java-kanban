package com.praktickum.yandex.service;

import com.praktickum.yandex.service.historyManagers.HistoryManager;
import com.praktickum.yandex.service.historyManagers.InMemoryHistoryManager;
import com.praktickum.yandex.service.taskManagers.FileBackedTasksManager;
import com.praktickum.yandex.service.taskManagers.InMemoryTaskManager;
import com.praktickum.yandex.service.taskManagers.TaskManager;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Managers {
    public static TaskManager getDefault() {
        return new InMemoryTaskManager();
    }

    public static HistoryManager getDefaultHistory() {
        return new InMemoryHistoryManager();
    }

    public static FileBackedTasksManager getDefaultFileBackedManager(Path filePathDefinition) {
        return new FileBackedTasksManager(filePathDefinition);
    }
}
