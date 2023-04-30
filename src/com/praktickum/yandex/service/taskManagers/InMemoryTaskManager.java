package com.praktickum.yandex.service.taskManagers;

import com.praktickum.yandex.model.enums.Status;
import com.praktickum.yandex.model.*;
import com.praktickum.yandex.service.Managers;
import com.praktickum.yandex.service.historyManagers.HistoryManager;

import java.util.*;

public class InMemoryTaskManager implements TaskManager {
    public int identifier = 0;

    private final Map<Integer, Task> tasks = new HashMap<>();
    private final Map<Integer, Epic> epics = new HashMap<>();
    private final Map<Integer, Subtask> subtasks = new HashMap<>();

    protected static final HistoryManager historyManager = Managers.getDefaultHistory();

    private int generateId() {
        return ++identifier;
    }

    @Override
    public void setIds(int id) {
        identifier = id;
    }

    @Override
    public List<Task> getHistory() {
        return historyManager.getHistory();
    }

    @Override
    public void printHistory() {
        historyManager.getHistory().forEach(System.out::println);
    }

    @Override
    public Map<Integer, Task> getTasks() {
        return tasks;
    }

    @Override
    public Map<Integer, Subtask> getSubtasks() {
        return subtasks;
    }

    @Override
    public Map<Integer, Epic> getEpics() {
        return epics;
    }


    @Override
    public List<Subtask> getEpicSubtasks(int epicId) {
        List<Subtask> subtasksSegment = new ArrayList<>();
        Epic epic = epics.get(epicId);
        if (epic != null) {
            for (int id : epics.get(epicId).getSubtaskIds()) {
                subtasksSegment.add(subtasks.get(id));
            }
            return subtasksSegment;
        }
        return null;
    }

    @Override
    public Task getTask(int id) {
        Task task = null;
        if (tasks.containsKey(id)) {
            task = tasks.get(id);
            historyManager.add(task);
        }
        return task;
    }

    @Override
    public Subtask getSubtask(int id) {
        Subtask subtask = null;
        if (subtasks.containsKey(id)) {
            subtask = subtasks.get(id);
            historyManager.add(subtask);
        }
        return subtask;
    }

    @Override
    public Epic getEpic(int id) {
        Epic epic = null;
        if (epics.containsKey(id)) {
            epic = epics.get(id);
            historyManager.add(epic);
        }
        return epic;
    }

    @Override
    public void addNewTask(Task task) {
        if (task != null) {
            task.setId(generateId());
            tasks.put(identifier, task);
        }
    }

    @Override
    public void addNewEpic(Epic epic) {
        if (epic != null) {
            epic.setId(generateId());
            epics.put(identifier, epic);
        }
    }

    @Override
    public void addNewSubtask(Subtask subtask) {
        if (subtask != null) {
            int epicId = subtask.getEpicId();
            if (epics.get(epicId) != null) {
                subtask.setId(generateId());
                epics.get(epicId).addSubtaskIds(identifier);
                subtasks.put(identifier, subtask);
                updateEpicStatus(epicId);
            }
        }
    }

    @Override
    public void updateTask(int id, Task task) {
        if (task != null && tasks.containsKey(id)) {
            tasks.replace(id, task);
        }
    }

    @Override
    public void updateEpic(int id, Epic epic) {
        if (epic != null && epics.containsKey(id)) {
            tasks.replace(id, epic);
        }
    }

    @Override
    public void updateSubtask(int id, Subtask subtask) {
        if (subtask != null && subtasks.containsKey(id)) {
            subtasks.replace(id, subtask);
            updateEpicStatus(subtask.getEpicId());
        }
    }

    @Override
    public void updateEpicStatus(int epicId) {
        int[] arr = new int[2];
        Epic individualEpic = epics.get(epicId);
        List<Integer> list = individualEpic.getSubtaskIds();
        for (int subId : list) {
            Status status = subtasks.get(subId).getStatus();
            if (status == Status.NEW) {
                arr[0] += 1;
            } else if (status == Status.DONE) {
                arr[1] += 1;
            }
        }

        if (arr[0] == list.size()) {
            individualEpic.setStatus(Status.NEW);
        } else if (arr[1] == list.size()) {
            individualEpic.setStatus(Status.DONE);
        } else {
            individualEpic.setStatus(Status.IN_PROGRESS);
        }
    }

    @Override
    public void removeTask(int id) {
        tasks.remove(id);
        historyManager.remove(id);
    }

    @Override
    public void removeEpic(int id) {
        if (epics.containsKey(id)) {
            var epic = epics.get(id);

            for (int idSub : epic.getSubtaskIds()) {
                subtasks.remove(idSub);
                historyManager.remove(idSub);
            }

            epics.remove(id);
            historyManager.remove(id);
        }
    }

    @Override
    public void removeSubtask(int id) {
        if (subtasks.containsKey(id)) {
            int epicId = subtasks.get(id).getEpicId();
            epics.get(epicId).getSubtaskIds().remove(Integer.valueOf(id));
            subtasks.remove(id);
            updateEpicStatus(epicId);
            historyManager.remove(id);
        }
    }

    @Override
    public void deleteTasks() {
        tasks.clear();
    }

    @Override
    public void deleteEpics() {
        epics.clear();
        subtasks.clear();
    }

    @Override
    public void deleteSubtasks() {
        subtasks.clear();
        for (Epic epic : epics.values()) {
            epic.getSubtaskIds().clear();
            updateEpicStatus(epic.getId());
        }
    }
}

