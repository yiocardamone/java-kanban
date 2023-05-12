package test;

import managers.InMemoryTasksManager;
import org.junit.jupiter.api.BeforeEach;

class InMemoryTasksManagerTest extends TasksManagerTest<InMemoryTasksManager> {
    @BeforeEach
    public void loadInitialConditions() {

        manager = new InMemoryTasksManager();

    }
}