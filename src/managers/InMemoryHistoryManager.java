package managers;

import tasks.Task;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHistoryManager implements HistoryManager {
    private final CustomLinkedList customLinkedList;
    private final Map<Integer, Node<Task>> manageNodeIsRemove;

    public InMemoryHistoryManager() {

        customLinkedList = new CustomLinkedList();
        manageNodeIsRemove = new HashMap<>();

    }

    @Override
    public void add(Task task) {
        int id = task.getId();
        Node<Task> lastNode = customLinkedList.linkLast(task);

        if (manageNodeIsRemove.containsKey(id)) {
            customLinkedList.removeNode(manageNodeIsRemove.get(id));
        }

        manageNodeIsRemove.put(id, lastNode);
    }

    @Override
    public List<Task> getHistory() {
        return customLinkedList.getTasks();
    }

    @Override
    public void remove(int id) {
        customLinkedList.removeNode(manageNodeIsRemove.get(id));
        manageNodeIsRemove.remove(id);
    }

    @Override
    public void clear() {
        manageNodeIsRemove.clear();
        customLinkedList.clear();
    }
}
