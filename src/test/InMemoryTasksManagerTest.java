package test;

import managers.InMemoryTasksManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryTasksManagerTest extends TasksManagerTest<InMemoryTasksManager> {
    @BeforeEach
    public void loadInitialConditions() {

        manager = new InMemoryTasksManager();

    }

    @Test
    public void checkingTheCreationManagerTest() {
        Assertions.assertNotNull(manager);
    }

    @Test
    public void getTasksTest() {
        Assertions.assertEquals(manager.getTasks().size(), 0);
    }

    @Test
    public void getSubtasksTest() {
        Assertions.assertEquals(manager.getSubtasks().size(), 0);
    }

    @Test
    public void getEpicsTest() {
        Assertions.assertEquals(manager.getEpics().size(), 0);
    }
}