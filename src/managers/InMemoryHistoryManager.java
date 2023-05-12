package managers;

import tasks.Task;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHistoryManager implements HistoryManager {
    private final CustomLinkedList customLinkedList;
    private final Map<Integer, Node<Task>> ManageNodeIsRemove;

    public InMemoryHistoryManager() {

        customLinkedList = new CustomLinkedList();
        ManageNodeIsRemove = new HashMap<>();

    }

    @Override
    public void add(Task task) {
        int id = task.getId();
        // linkLast(task) можно продублировать в if/else
        Node<Task> lastNode = customLinkedList.linkLast(task);

        if (ManageNodeIsRemove.containsKey(id)) {
            customLinkedList.removeNode(ManageNodeIsRemove.get(id));
        }

        ManageNodeIsRemove.put(id, lastNode);
    }

    @Override
    public List<Task> getHistory() {
        return customLinkedList.getTasks();
    }

    @Override
    public void remove(int id) {
        customLinkedList.removeNode(ManageNodeIsRemove.get(id));
        ManageNodeIsRemove.remove(id);
    }

    //---
    @Override
    public void clear() {
        ManageNodeIsRemove.clear();
        customLinkedList.clear();
    }
}
