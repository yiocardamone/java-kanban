import controller.HttpTaskServer;
import managers.*;

import tasks.Task;
import tasks.Subtask;
import tasks.Epic;

import java.io.IOException;
import storage.KVServer;

public class Main {
    public static void main(String[] args) throws IOException {
        new KVServer().start();

        var httpManager = Managers.getDefaultHttpManager("http://localhost:" + KVServer.PORT);
        var task1 = httpManager.addNewTask(new Task("Подзадача 1", "Описание подзадачи 1"));
        var epic1 = httpManager.addNewEpic(new Epic("Эпик 1", "Описание эпика 1"));
        var subtask1 = httpManager.addNewSubtask(new Subtask("Подзадача 1", "Описание подзадачи 1", 1));
        var subtask2 = httpManager.addNewSubtask(new Subtask("Подзадача 2", "Описание подзадачи 2", 1));

        httpManager.getHistory();
        httpManager.getTask(task1.getId());
        httpManager.getEpic(epic1.getId());
        httpManager.getSubtask(subtask1.getId());
        httpManager.getSubtask(subtask2.getId());

        var refreshedHttpManager = new HttpTasksManager("http://localhost:" + KVServer.PORT);
        refreshedHttpManager.loadingFromStorage();
        refreshedHttpManager.getPrioritizedTasks();

        HttpTaskServer httpTaskServer = new HttpTaskServer(httpManager);
        httpTaskServer.start();
    }
}