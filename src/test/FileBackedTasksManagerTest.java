package test;

import exceptions.ManagerSaveException;
import managers.FileBackedTasksManager;
import managers.Managers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import utils.AppConfigValidator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FileBackedTasksManagerTest extends TasksManagerTest<FileBackedTasksManager>{
    private static final Path file = Paths.get("src/resources/results.csv");

    @BeforeEach
    public void loadInitialConditions() {

        AppConfigValidator.fileExistenceCheck(file);
        manager = Managers.getDefaultFileBackedManager(file);

    }

    @Test
    public void loadTest() {
        Task task = manager.addNewTask(verifiableTask());
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask subtask = manager.addNewSubtask(verifiableSubtask(epic));

        manager.getTask(task.getId());
        manager.getEpic(epic.getId());
        manager.getSubtask(subtask.getId());
        FileBackedTasksManager.load(file);

        assertEquals(Map.of(task.getId(), task), manager.getTasks());
        assertEquals(Map.of(epic.getId(), epic), manager.getEpics());
        assertEquals(Map.of(subtask.getId(), subtask), manager.getSubtasks());
        assertEquals(List.of(task, epic, subtask), manager.getHistory());
    }

    @Test
    public void throwManagerSaveExceptionTest() {
        Path incorrectFilePath = Path.of("crash");
        assertThrows(ManagerSaveException.class, () -> FileBackedTasksManager.load(incorrectFilePath));
    }
}