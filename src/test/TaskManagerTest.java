package test;

import managers.TaskManager;
import org.junit.jupiter.api.Test;
import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import tasks.TaskStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

abstract class TasksManagerTest<T extends TaskManager> {
    protected T manager;

    protected Task verifiableTask() {
        return new Task("Task", "Description");
    }

    protected Subtask verifiableSubtask(Epic epic) {
        return new Subtask("Subtask", "Description", epic.getId());
    }

    protected Epic verifiableEpic() {
        return new Epic("Epic", "Description");
    }


    @Test
    public void getEpicIDTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask subtask = manager.addNewSubtask(verifiableSubtask(epic));

        assertEquals(epic.getId(), subtask.getEpicId());
    }

    @Test
    public void addNewTaskTest() {
        Task task = manager.addNewTask(verifiableTask());

        assertEquals(manager.getTasks(), Map.of(task.getId(), task));
    }

    @Test
    public void addNewSubtaskTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask subtask = manager.addNewSubtask(verifiableSubtask(epic));

        assertEquals(manager.getSubtasks(), Map.of(subtask.getId(), subtask));
    }

    @Test
    public void addNewEpicTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());

        assertEquals(manager.getEpics(), Map.of(epic.getId(), epic));
    }

    @Test
    public void addNewNULLTaskTest() {
        assertNull(manager.addNewTask(null));
    }

    @Test
    public void addNewNULLSubtaskTest() {
        assertNull(manager.addNewSubtask(null));
    }

    @Test
    public void addNewNULLEpicTest() {
        assertNull(manager.addNewEpic(null));
    }

    @Test
    public void getTaskTest() {
        Task task = manager.addNewTask(verifiableTask());

        assertEquals(task, manager.getTask(task.getId()));
    }

    @Test
    public void getSubtaskTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask subtask = manager.addNewSubtask(verifiableSubtask(epic));

        assertEquals(subtask, manager.getSubtask(subtask.getId()));
    }

    @Test
    public void getEpicTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());

        assertEquals(epic, manager.getEpic(epic.getId()));
    }

    @Test
    public void getEpicSubtasksTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask one = manager.addNewSubtask(new Subtask("Subtask-first", "Description", epic.getId()));
        Subtask two = manager.addNewSubtask(new Subtask("Subtask-second", "Description", epic.getId()));

        List<Subtask> list = manager.getEpicSubtasks(epic.getId());
        assertTrue(list.contains(one));
        assertTrue(list.contains(two));
    }

    @Test
    public void getIncorrectIDTaskTest() {
        assertNull(manager.getTask(0));
    }

    @Test
    public void getIncorrectIDSubtaskTest() {
        assertNull(manager.getSubtask(0));
    }

    @Test
    public void getIncorrectIDEpicTest() {
        assertNull(manager.getEpic(0));
    }

    @Test
    public void getIncorrectIDEpicSubtasksTest() {
        assertNull(manager.getEpicSubtasks(0));
    }

    @Test
    public void updateTaskTest() {
        Task task = manager.addNewTask(verifiableTask());
        //int id, String name, String description, TaskStatus taskStatus, Instant startTime, int duration
        manager.updateTask(new Task(task.getId(), "Задача", "Описание задачи", TaskStatus.NEW, Instant.now(), 30));

        assertNotNull(manager.getTasks().get(task.getId()));
    }

    @Test
    public void updateSubtaskTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask subtask = manager.addNewSubtask(verifiableSubtask(epic));
        //int id, String name, String description, TaskStatus taskStatus, int epicId, Instant startTime, int duration
        manager.updateSubtask(new Subtask(subtask.getId(), "Подзадача 1", "Описание подзадачи 1", TaskStatus.DONE, epic.getId(), Instant.now(), 30));

        assertNotNull(manager.getSubtasks().get(subtask.getId()));
    }

    @Test
    public void updateEpicTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        manager.updateEpic(new Epic("Эпик 1", "Описание эпика 1"));

        assertNotNull(manager.getEpics().get(epic.getId()));
    }

    @Test
    public void removeTaskTest() {
        Task task = manager.addNewTask(verifiableTask());
        manager.removeTask(task.getId());

        assertNull(manager.getTasks().get(task.getId()));
    }

    @Test
    public void removeSubtaskTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        Subtask subtask = manager.addNewSubtask(verifiableSubtask(epic));
        manager.removeSubtask(subtask.getId());

        assertNull(manager.getSubtasks().get(subtask.getId()));
    }

    @Test
    public void removeEpicTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        manager.removeEpic(epic.getId());

        assertNull(manager.getEpics().get(epic.getId()));
    }

    @Test
    public void deleteTasksTest() {
        manager.addNewTask(verifiableTask());
        assertEquals(manager.getTasks().size(), 1);
        manager.deleteTasks();
        assertEquals(manager.getTasks().size(), 0);
    }

    @Test
    public void deleteSubtasksTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        manager.addNewSubtask(verifiableSubtask(epic));
        assertEquals(manager.getSubtasks().size(), 1);
        manager.deleteSubtasks();
        assertEquals(manager.getSubtasks().size(), 0);
    }

    // Проверяется работа и удаления истории и удаления списка приоритетных задач.
    @Test
    public void deleteEpicsTest() {
        Epic epic = manager.addNewEpic(verifiableEpic());
        manager.addNewSubtask(verifiableSubtask(epic));

        manager.getEpic(1);
        List<Task> listHistoryBefore = manager.getHistory();
        List<Task> listPrioritizedTaskBefore = manager.getPrioritizedTasks();
        assertEquals(manager.getEpics().size(), 1);

        manager.deleteEpics();
        List<Task> listHistoryAfter = manager.getHistory();
        List<Task> listPrioritizedTaskAfter = manager.getPrioritizedTasks();
        assertEquals(manager.getEpics().size(), 0);

        assertEquals(listHistoryBefore.size(), 1);
        assertEquals(listHistoryAfter.size(), 0);
        assertEquals(listPrioritizedTaskBefore.size(), 1);
        assertEquals(listPrioritizedTaskAfter.size(), 0);
    }

}