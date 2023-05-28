package utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import tasks.*;
import managers.TaskManager;
import managers.HistoryManager;

import java.time.Instant;
import java.util.*;

public final class Formatter {

    private Formatter() {

    }

    public static String historyToString(HistoryManager history) {

        StringBuilder sb = new StringBuilder();

        for (Task task : history.getHistory())
            sb.append(task.getId()).append(",");

        return sb.toString();

    }

    public static List<Integer> historyFromString(String identifiers) {

        List<Integer> history = new ArrayList<>();

        for (String identifier : identifiers.split(","))
            history.add(Integer.parseInt(identifier));

        return history;

    }

    public static String tasksToString(TaskManager tasksManager) {
        Set<Integer> allTasks = new TreeSet<>();
        StringBuilder result = new StringBuilder();

        Map<Integer, Task> tasks = tasksManager.getTasks();
        Map<Integer, Subtask> subtasks = tasksManager.getSubtasks();
        Map<Integer, Epic> epics = tasksManager.getEpics();

        allTasks.addAll(tasks.keySet());
        allTasks.addAll(subtasks.keySet());
        allTasks.addAll(epics.keySet());

        for (Integer id : allTasks) {
            Task task = tasks.get(id);
            Task subtask = subtasks.get(id);
            Task epic = epics.get(id);

            if (task != null) {
                result.append(task.toString()).append("\n");
            } else if (subtask != null) {
                result.append(subtask.toString()).append("\n");
            } else if (epic != null) {
                result.append(epic.toString()).append("\n");
            }
        }

        return result.toString();
    }

    public static Task taskFromString(String taskFromCsvFile) {
        Task task;

        String[] lineFieldsTask = taskFromCsvFile.split(",");

        int id = Integer.parseInt(lineFieldsTask[0]);
        TaskType type = TaskType.valueOf(lineFieldsTask[1]);
        String name = lineFieldsTask[2];
        TaskStatus taskStatus = TaskStatus.valueOf(lineFieldsTask[3]);
        String description = lineFieldsTask[4];
        Instant startTime = Instant.parse(lineFieldsTask[5]);
        int duration = Integer.parseInt(lineFieldsTask[6]);
        Instant endTime = Instant.parse(lineFieldsTask[7]);

        switch (type) {
            case TASK:
                task = new Task(id, name, description, taskStatus, startTime, duration);
                break;
            case SUBTASK:
                int epicId = Integer.parseInt(lineFieldsTask[8]);
                task = new Subtask(id, name, description, taskStatus, epicId, startTime, duration);
                break;
            case EPIC:
                task = new Epic(name, description);
                task.setId(id);
                task.setStatus(taskStatus);
                task.setStartTime(startTime);
                task.setDuration(duration);
                task.setEndTime(endTime);
                break;
            default:
                throw new UnsupportedOperationException("enum '" + type + "' does not exist");
        }

        return task;
    }

    // преобразование в GSON
    public static Gson createGson() {
        return new GsonBuilder()
                //принимает в качестве аргументов класс, который нужно конвертировать, а также typeAdapter (от англ. «адаптер типа») — правила его конвертации.
                .registerTypeAdapter(Instant.class, new InstantAdapter())
                .create();
    }
}
