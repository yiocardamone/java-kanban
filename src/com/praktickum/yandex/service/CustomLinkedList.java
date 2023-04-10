package com.praktickum.yandex.service;

import com.praktickum.yandex.model.Task;

import java.util.ArrayList;
import java.util.List;

public class CustomLinkedList {

    Node<Task> head;
    Node<Task> tail;

    public void linkLast(Task task) {

        if (tail != null) {
            Node<Task> previous = tail;
            tail.next = new Node<>(task, null, previous);
            tail = tail.next;
        } else {
            tail = new Node<>(task, null, null);
            head = tail;
        }
    }

    public List<Task> getTasks() {

        List<Task> arrayHistory = new ArrayList<>();
        Node<Task> head = this.head;

        while (head != null) {
            arrayHistory.add(head.data);
            head = head.next;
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
}