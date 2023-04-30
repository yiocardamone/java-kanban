package com.praktickum.yandex.service.historyManagers;

public class Node<V> {
    public V data;
    public Node<V> next;
    public Node<V> prev;

    public Node(V data, Node<V> next, Node<V> prev) {
        this.data = data;
        this.next = next;
        this.prev = prev;
    }
}
