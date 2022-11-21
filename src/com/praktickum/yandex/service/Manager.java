package com.praktickum.yandex.service;

import com.praktickum.yandex.Status;
import com.praktickum.yandex.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Manager {

    int identifier = 0;

    private final Map<Integer, Task> tasks = new HashMap<>();
    private final Map<Integer, Epic> epics = new HashMap<>();
    private final Map<Integer, Subtask> subtasks = new HashMap<>();

    public List<Task> getTasks() {
        return new ArrayList<>(tasks.values());
    }

    public List<Subtask> getSubtasks() {
        return new ArrayList<>(subtasks.values());
    }

    public List<Epic> getEpics() {
        return new ArrayList<>(epics.values());
    }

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

    public Task getTask(int id) {
        Task individualTask = null;
        if (tasks.containsKey(id)) {
            individualTask = tasks.get(id);
        }
        return individualTask;
    }

    public Subtask getSubtask(int id) {
        Subtask individualTask = null;
        if (subtasks.containsKey(id)) {
            individualTask = subtasks.get(id);
        }
        return individualTask;
    }

    public Epic getEpic(int id) {
        Epic individualTask = null;
        if (epics.containsKey(id)) {
            individualTask = epics.get(id);
        }
        return individualTask;
    }

    public void addNewTask(Task task) {
        if (task != null) {
            task.setId(++identifier);
            tasks.put(identifier, task);
        }
    }

    public void addNewEpic(Epic epic) {
        if (epic != null) {
            epic.setId(++identifier);
            epics.put(identifier, epic);
        }
    }

    public void addNewSubtask(Subtask subtask) {
        if (subtask != null) {
            int epicId = subtask.getEpicId();
            if (epics.get(epicId) != null) {
                subtask.setId(++identifier);
                epics.get(epicId).addSubtaskIds(identifier);
                subtasks.put(identifier, subtask);
                updateEpicStatus(epicId);
            }
        }
    }

    public void updateTask(int id, Task task) {
        if (task != null && tasks.containsKey(id)) {
            tasks.replace(id, task);
        }
    }

    public void updateEpic(int id, Epic epic) {
        if (epic != null && epics.containsKey(id)) {
            tasks.replace(id, epic);
        }
    }

    public void updateSubtask(int id, Subtask subtask) {
        if (subtask != null && subtasks.containsKey(id)) {
            subtasks.replace(id, subtask);
            updateEpicStatus(subtask.getEpicId());
        }
    }

    private void updateEpicStatus(int epicId) {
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

    public void removeTask(int id) {
        tasks.remove(id);
    }

    public void removeEpic(int id) {
        if (epics.containsKey(id)) {
            for (int idSub : epics.get(id).getSubtaskIds()) {
                removeSubtask(idSub);
            }
            epics.remove(id);
        }
    }

    public void removeSubtask(int id) {
        if (subtasks.containsKey(id)) {
            int epicId = subtasks.get(id).getEpicId();

            epics.get(epicId).getSubtaskIds().remove(Integer.valueOf(id));
            subtasks.remove(id);
            updateEpicStatus(epicId);
        }
    }

    public void deleteTasks() {
        tasks.clear();
    }

    public void deleteEpics() {
        epics.clear();
        subtasks.clear();
    }

    public void deleteSubtasks() {
        subtasks.clear();
        for (Epic epic : epics.values()) {
            epic.getSubtaskIds().clear();
            updateEpicStatus(epic.getId());
        }
    }
}

