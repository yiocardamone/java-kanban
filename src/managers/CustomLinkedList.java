package managers;

import tasks.Task;

import java.util.ArrayList;
import java.util.List;

public class CustomLinkedList {

    private Node<Task> head;
    private Node<Task> tail;

    public Node<Task> linkLast(Task task) {

        Node<Task> newNode = new Node<>(task, null, tail);

        if (tail != null) {
            tail.next = newNode;
        } else {
            head = newNode;
        }
        tail = newNode;

        return tail;
    }

    public List<Task> getTasks() {

        List<Task> arrayHistory = new ArrayList<>();
        Node<Task> currentHead = this.head;

        while (currentHead != null) {
            arrayHistory.add(currentHead.data);
            currentHead = currentHead.next;
        }

        return arrayHistory;
    }

    public void removeNode(Node<Task> node) {

        if (node == null) {
            return;
        }

        if(node.equals(head)) {
            head = node.next;

            if (node.next != null) {
                node.next.prev = null;
            }
        } else {
            node.prev.next = node.next;

            if (node.next != null) {
                node.next.prev = node.prev;
            }
        }
    }

    public void clear() {
        head = null;
        tail = null;
    }
}