package com.praktickum.yandex.service.historyManagers;

import com.praktickum.yandex.model.Task;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHistoryManager implements HistoryManager {

    private final CustomLinkedList historyManager;
    private final Map<Integer, Node<Task>> ManageNodeIsRemove;

    public InMemoryHistoryManager() {

        historyManager = new CustomLinkedList();
        ManageNodeIsRemove = new HashMap<>();

    }

    @Override
    public void add(Task task) {
        int id = task.getId();
        // linkLast(task) можно продублировать в if/else
        Node<Task> lastNode = historyManager.linkLast(task);

        if (ManageNodeIsRemove.containsKey(id)) {
            historyManager.removeNode(ManageNodeIsRemove.get(id));
        }

        ManageNodeIsRemove.put(id, lastNode);
    }

    @Override
    public List<Task> getHistory() {
        return historyManager.getTasks();
    }

    @Override
    public void remove(int id) {
        historyManager.removeNode(ManageNodeIsRemove.get(id));
        ManageNodeIsRemove.remove(id);
    }
}

