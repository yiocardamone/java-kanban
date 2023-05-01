package com.praktickum.yandex.utils;

import com.praktickum.yandex.model.enums.Status;
import com.praktickum.yandex.model.Epic;
import com.praktickum.yandex.model.Subtask;
import com.praktickum.yandex.model.Task;
import com.praktickum.yandex.service.historyManagers.HistoryManager;
import com.praktickum.yandex.service.taskManagers.TaskManager;
import com.praktickum.yandex.model.enums.TaskType;

import java.util.ArrayList;
import java.util.List;

public class Formatter {

    // Преобразование истории в строки.
    public static String historyToString(HistoryManager manager) { //+

        StringBuilder sb = new StringBuilder();

        for (Task task : manager.getHistory())
            sb.append(task.getId()).append(",");

        return sb.toString();

    }

    // Получение истории из строк
    public static List<Integer> historyFromString(String value) { //+

        List<Integer> history = new ArrayList<>();

        for (var line : value.split(","))
            history.add(Integer.parseInt(line));

        return history;

    }

    // Запись списка с задачами в строковую переменную.
    public static String tasksToString(TaskManager tasksManager) { //+
        List<Task> allTasks = new ArrayList<>();
        StringBuilder result = new StringBuilder();

        allTasks.addAll(tasksManager.getTasks().values());
        allTasks.addAll(tasksManager.getSubtasks().values());
        allTasks.addAll(tasksManager.getEpics().values());

        for (Task task : allTasks)
            result.append(task.toString()).append("\n");

        return result.toString();
    }


    // Метод создания задачи из строки.
    public static Task tasksFromString(String value) { //+
        Task task = null;

        String[] lineFieldsTask = value.split(",");

        // Такая запись + switch позволяет компилятору указать на отсутствие какого-либо перечисления в case.
        TaskType type = TaskType.valueOf(lineFieldsTask[1]);

        String name = lineFieldsTask[2];
        String description = lineFieldsTask[4];
        Status stage = Status.valueOf(lineFieldsTask[3]);

        switch (type) {
            case TASK:
                task = new Task(name, description);
                task.setStatus(stage);
                break;
            case SUBTASK:
                int epicId = Integer.parseInt(lineFieldsTask[5]);
                task = new Subtask(name, description, epicId);
                task.setStatus(stage);
                break;
            case EPIC:
                task = new Epic(name, description);
                task.setStatus(stage);
                break;
        }

        return task;
    }
}
