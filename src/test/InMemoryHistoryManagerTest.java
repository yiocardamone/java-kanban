package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import managers.HistoryManager;
import managers.Managers;
import tasks.Task;
import tasks.TaskStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

class InMemoryHistoryManagerTest {
    private final List<Task> emptyList = new ArrayList<>();
    private HistoryManager manager;
    private Task twoLeft;
    private Task oneTaskLeft;
    private Task allTasksCreated;

    @BeforeEach
    public void loadInitialConditions() {
        manager = Managers.getDefaultHistory();

        twoLeft = new Task(1, "Task", "Description", TaskStatus.NEW, Instant.EPOCH, 0);
        oneTaskLeft = new Task(2, "Task", "Description", TaskStatus.NEW, Instant.EPOCH, 0);
        allTasksCreated = new Task(3, "Task", "Description", TaskStatus.NEW, Instant.EPOCH, 0);
    }

    @Test
    public void addTasksToHistoryTest() {
        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);

        assertEquals(List.of(twoLeft, oneTaskLeft, allTasksCreated), manager.getHistory());
    }

    @Test
    public void clearHistoryTest() {
        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);

        manager.clear();

        assertEquals(emptyList, manager.getHistory());

    }

    @Test
    public void removeTask() {
        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);

        manager.remove(oneTaskLeft.getId());

        assertEquals(List.of(twoLeft, allTasksCreated), manager.getHistory());

    }

    @Test
    public void noDuplicatesTest() {
        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);

        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);
        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);

        assertEquals(List.of(twoLeft, oneTaskLeft, allTasksCreated), manager.getHistory());

    }

    @Test
    public void noTaskRemoveIfIncorrectIDTest() {
        manager.add(twoLeft);
        manager.add(oneTaskLeft);
        manager.add(allTasksCreated);

        manager.remove(42);
        manager.remove(17);
        manager.remove(9);

        assertEquals(List.of(twoLeft, oneTaskLeft, allTasksCreated), manager.getHistory());

    }
}