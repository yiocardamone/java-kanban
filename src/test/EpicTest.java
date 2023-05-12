package test;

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
    private static TaskManager inMemoryTaskManager;
    private static Epic firstEpic;

    @BeforeEach
    public void beforeEach() {
        inMemoryTaskManager = Managers.getDefault();

        firstEpic = inMemoryTaskManager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1"));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", firstEpic.getId()));
        inMemoryTaskManager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", firstEpic.getId()));

    }

    @Test
    public void epicStatusWithoutSubtasks() {
        inMemoryTaskManager.deleteSubtasks();

        assertEquals(TaskStatus.NEW, firstEpic.getStatus(), "Неверно определен статус эпика без подзадач.");
    }

    @Test
    public void epicStatusWithOnlyNewSubtasks() {
        assertEquals(TaskStatus.NEW, firstEpic.getStatus(), "Неверно определен статус эпика только с новыми подзадачами.");
    }

    @Test
    public void epicStatusWithOnlyCompletedSubtasks() {
        // int id, String name, String description, TaskStatus taskStatus, int epicId, Instant startTime, int duration
        inMemoryTaskManager.updateSubtask(new Subtask(2, "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, firstEpic.getId(), Instant.now(), 30));
        inMemoryTaskManager.updateSubtask(new Subtask(3, "Подзадача 2", "Описание подзадачи 2", TaskStatus.DONE, firstEpic.getId(), Instant.now().plusSeconds(3000), 30));

        assertEquals(TaskStatus.DONE, firstEpic.getStatus(), "Неверно определен статус эпика только с завершенными подзадачами.");
    }

    @Test
    public void epicStatusWithNewAndCompletedSubtasks() {
        inMemoryTaskManager.updateSubtask(new Subtask(2, "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, firstEpic.getId(), Instant.now(), 30));

        assertEquals(TaskStatus.IN_PROGRESS, firstEpic.getStatus(), "Неверно определен статус эпика.");
    }

    @Test
    public void epicStatusWithSubtasksInProgress() {
        inMemoryTaskManager.updateSubtask(new Subtask(2, "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, firstEpic.getId(), Instant.now(), 30));
        inMemoryTaskManager.updateSubtask(new Subtask(3, "Подзадача 2", "Описание подзадачи 2", TaskStatus.DONE, firstEpic.getId(), Instant.now(), 30));

        assertEquals(TaskStatus.IN_PROGRESS, firstEpic.getStatus(), "Неверно определен статус эпика.");
    }
}