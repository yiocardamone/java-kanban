package managers;

import client.KVTaskClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import utils.Formatter;

import java.util.List;
import java.util.Map;

public class HttpTasksManager extends FileBackedTasksManager {
    private final KVTaskClient client;
    private final Gson gson;

    public HttpTasksManager(String filePathDefinition) {
        super(filePathDefinition);
        client = new KVTaskClient();
        gson = Formatter.createGson();
    }

    @Override
    public void save() {
        var prioritizedTasks = gson.toJson(getPrioritizedTasks());
        client.save("tasks", prioritizedTasks);

        var history = gson.toJson(getHistory());
        client.save("tasks/history", history);

        var tasks = gson.toJson(getTasks());
        client.save("tasks/task", tasks);

        var subtasks = gson.toJson(getSubtasks());
        client.save("tasks/subtask", subtasks);

        var epics = gson.toJson(getEpics());
        client.save("tasks/epic", epics);
    }

    public void loadingFromStorage() {

        var jsonTasks = client.load("tasks/task");
        var taskType = new TypeToken<Map<Integer, Task>>(){}.getType();
        Map<Integer, Task> tasks = gson.fromJson(jsonTasks, taskType);
        getTasks().putAll(tasks);

        var jsonSubtasks = client.load("tasks/subtask");
        var subtaskType = new TypeToken<Map<Integer, Subtask>>(){}.getType();
        Map<Integer, Subtask> subtasks = gson.fromJson(jsonSubtasks, subtaskType);
        getSubtasks().putAll(subtasks);

        var jsonEpics = client.load("tasks/epic");
        var epicType = new TypeToken<Map<Integer, Epic>>(){}.getType();
        Map<Integer, Epic> epics = gson.fromJson(jsonEpics, epicType);
        getEpics().putAll(epics);

        var gsonHistory = client.load("tasks/history");
        var historyType = new TypeToken<List<Task>>(){}.getType();
        List<Task> history = gson.fromJson(gsonHistory, historyType);
        getHistory().addAll(history);

        var jsonPrioritizedTasks = client.load("tasks");
        var prioritizedTaskType = new TypeToken<List<Task>>(){}.getType();
        List<Task> priorityTasks = gson.fromJson(jsonPrioritizedTasks, prioritizedTaskType);
        getPrioritizedTasks().addAll(priorityTasks);

    }
}
