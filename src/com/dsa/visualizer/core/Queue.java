package com.dsa.visualizer.core;

import java.util.LinkedList;
import java.util. List;

/**
 * Queue data structure (FIFO)
 */
public class Queue<T> {
    private LinkedList<T> data;

    public Queue() {
        this.data = new LinkedList<>();
    }

    public void enqueue(T value) {
        data.addLast(value);
    }

    public T dequeue() {
        if (isEmpty()) {
            throw new RuntimeException("Queue underflow");
        }
        return data.removeFirst();
    }

    public T front() {
        if (isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }
        return data.getFirst();
    }

    public T back() {
        if (isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }
        return data.getLast();
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public int size() {
        return data.size();
    }

    public void clear() {
        data.clear();
    }

    public List<T> getData() {
        return new LinkedList<>(data);
    }

    public T get(int index) {
        return data.get(index);
    }
}