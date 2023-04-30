package com.praktickum.yandex.service.historyManagers;

import com.praktickum.yandex.model.Task;

import java.util.List;

public interface HistoryManager {
    List<Task> getHistory();

    void remove(int id);

    void add(Task task);
}
