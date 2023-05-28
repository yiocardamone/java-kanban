package test;

import managers.HttpTasksManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import storage.KVServer;
import tasks.Epic;
import tasks.Subtask;
import tasks.Task;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class HttpTasksManagerTest extends TasksManagerTest<HttpTasksManager> {

    protected KVServer server;

    @BeforeEach
    public void loadInitialConditions() throws IOException {

        server = new KVServer();
        server.start();

        manager = new HttpTasksManager("http://localhost:" + KVServer.PORT);

    }

    @AfterEach
    void serverStop() {
        server.stop();
    }

    @Test
    void loadFromServerTest() {

        Task task1 = manager.addNewTask(new Task("Задача 1", "Описание задачи 1"));
        Epic epic1 = manager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1"));
        Subtask subtask1 = manager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", 2));
        Subtask subtask2 = manager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", 2));

        manager.getTask(task1.getId());
        manager.getEpic(epic1.getId());
        manager.getSubtask(subtask1.getId());
        manager.getSubtask(subtask2.getId());

        manager.loadingFromStorage();
        var tasks = manager.getTasks();

        assertNotNull(tasks);
        assertEquals(1, tasks.size());

        var history = manager.getHistory();
        System.out.print("history = " + history);

        assertNotNull(history);
        assertEquals(4, history.size());

    }

}