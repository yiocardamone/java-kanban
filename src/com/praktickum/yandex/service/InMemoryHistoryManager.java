package com.praktickum.yandex.service;

import com.praktickum.yandex.model.Task;

import java.util.LinkedList;
import java.util.List;

public class InMemoryHistoryManager implements HistoryManager {

    private final List<Task> history = new LinkedList<>();

    private static final int CAPACITY = 10;

    @Override
    public void addTaskHistory(Task task) {
        if (history.size() >= CAPACITY) {
            history.remove(0);
        }
        history.add(task);
    }

    @Override
    public List<Task> getHistory() {
        return history;
    }
}
