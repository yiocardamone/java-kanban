package com.praktickum.yandex.service.taskManagers;

import com.praktickum.yandex.model.Epic;
import com.praktickum.yandex.model.Subtask;
import com.praktickum.yandex.model.Task;

import java.util.List;
import java.util.Map;

public interface TaskManager {

    List<Task> getHistory();

    void printHistory();

    void setIds(int id);

    Map<Integer, Task> getTasks();

    Map<Integer, Subtask> getSubtasks();

    Map<Integer, Epic> getEpics();

    List<Subtask> getEpicSubtasks(int epicId);

    Task getTask(int id);

    Subtask getSubtask(int id);

    Epic getEpic(int id);

    void addNewTask(Task task);

    void addNewEpic(Epic epic);

    void addNewSubtask(Subtask subtask);

    void updateTask(int id, Task task);

    void updateEpic(int id, Epic epic);

    void updateSubtask(int id, Subtask subtask);

    void updateEpicStatus(int epicId);

    void removeTask(int id);

    void removeEpic(int id);

    void removeSubtask(int id);

    void deleteTasks();

    void deleteEpics();

    void deleteSubtasks();
}
