package com.praktickum.yandex.service;

import com.praktickum.yandex.model.Task;

import java.util.ArrayList;
import java.util.List;

public class InMemoryHistoryManager implements HistoryManager {

    private final List<Task> history = new ArrayList<>();

    @Override
    public void addTaskHistory(Task individualTask) {
        if (history.size() >= 10) {
            history.remove(0);
        }
        history.add(individualTask);
    }

    @Override
    public List<Task> getHistory() {
        return history;
    }
}
