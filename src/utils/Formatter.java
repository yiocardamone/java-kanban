package utils;

import tasks.*;
import managers.TaskManager;
import managers.HistoryManager;

import java.util.*;

public class Formatter {
    // Преобразование истории в строку.
    public static String historyToString(HistoryManager history) {

        StringBuilder sb = new StringBuilder();

        for (Task task : history.getHistory())
            sb.append(task.getId()).append(",");

        return sb.toString();

    }

    // Получение истории из строки.
    public static List<Integer> historyFromString(String identifiers) {

        List<Integer> history = new ArrayList<>();

        for (String identifier : identifiers.split(","))
            history.add(Integer.parseInt(identifier));

        return history;

    }

    // Преобразование списка всех видов задач в строку.
    // После вызова любого из методов манипуляции со списком
    // вызывается метод save, который затем вызывает этот метод.
    // Строка формируется на основе всех объектов.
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
//
//            InMemoryTaskManager.historyManager.remove(id);
        }

        return result.toString();
    }

    // Метод создания задачи из строки.
    public static Task taskFromString(String taskFromCsvFile) {
        Task task = null;

        String[] lineFieldsTask = taskFromCsvFile.split(",");

        // Такая запись + switch позволяет компилятору указать на отсутствие какого-либо перечисления в case.
        TaskType type = TaskType.valueOf(lineFieldsTask[1]);

        int id = Integer.parseInt(lineFieldsTask[0]);
        String name = lineFieldsTask[2];
        String description = lineFieldsTask[4];
        TaskStatus taskStatus = TaskStatus.valueOf(lineFieldsTask[3]);

        // Использую второй конструктор - int id, String name, String description, TaskStatus taskStatus
        switch (type) {
            case TASK:
                task = new Task(id, name, description, taskStatus);
                break;
            case SUBTASK:
                int epicId = Integer.parseInt(lineFieldsTask[5]);
                task = new Subtask(id, name, description, taskStatus, epicId);
                break;
            case EPIC:
                task = new Epic(id, name, description, taskStatus);
                break;
        }

        return task;
    }

}
