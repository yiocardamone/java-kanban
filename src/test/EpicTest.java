package test;

import managers.FileBackedTasksManager;
import managers.Managers;
import managers.TaskManager;
import tasks.Epic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tasks.Subtask;
import tasks.TaskStatus;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class EpicTest {
    private TaskManager inMemoryTaskManager;
    Epic epic;

    @BeforeEach
    public void beforeEach() {
        inMemoryTaskManager = Managers.getDefault();

        inMemoryTaskManager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1"));
        epic = inMemoryTaskManager.getEpics().get(1);

        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", epic.getId()));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", epic.getId()));
    }

    @Test
    public void epicStatusWithoutSubtasks() {
        inMemoryTaskManager.deleteSubtasks();

        assertEquals(TaskStatus.NEW, epic.getStatus(), "Неверно определен статус эпика без подзадач.");
    }

    @Test
    public void epicStatusWithOnlyNewSubtasks() {
        assertEquals(TaskStatus.NEW, epic.getStatus(), "Неверно определен статус эпика только с новыми подзадачами.");
    }

    @Test
    public void epicStatusWithOnlyCompletedSubtasks() {
        inMemoryTaskManager.updateSubtask(new Subtask(2, "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, epic.getId(), Instant.now(), 1));
        inMemoryTaskManager.updateSubtask(new Subtask(3, "Подзадача 2", "Описание подзадачи 2", TaskStatus.DONE, epic.getId(), Instant.now().plusSeconds(10000), 30));

        assertEquals(TaskStatus.DONE, epic.getStatus(), "Неверно определен статус эпика только с завершенными подзадачами.");

    }

    @Test
    public void epicStatusWithNewAndCompletedSubtasks() {
        inMemoryTaskManager.updateSubtask(new Subtask(2, "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, epic.getId(), Instant.now(), 30));

        assertEquals(TaskStatus.IN_PROGRESS, epic.getStatus(), "Неверно определен статус эпика.");
    }

    @Test
    public void epicStatusWithSubtasksInProgress() {
        inMemoryTaskManager.updateSubtask(new Subtask(2, "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, epic.getId(), Instant.now(), 30));
        inMemoryTaskManager.updateSubtask(new Subtask(3, "Подзадача 2", "Описание подзадачи 2", TaskStatus.DONE, epic.getId(), Instant.now(), 30));

        assertEquals(TaskStatus.IN_PROGRESS, epic.getStatus(), "Неверно определен статус эпика.");
    }
}