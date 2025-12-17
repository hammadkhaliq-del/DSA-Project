package com.dsa.visualizer.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Stack data structure (LIFO)
 */
public class Stack<T> {
    private List<T> data;

    public Stack() {
        this.data = new ArrayList<>();
    }

    public void push(T value) {
        data.add(value);
    }

    public T pop() {
        if (isEmpty()) {
            throw new RuntimeException("Stack underflow");
        }
        return data.remove(data.size() - 1);
    }

    public T top() {
        if (isEmpty()) {
            throw new RuntimeException("Stack is empty");
        }
        return data.get(data. size() - 1);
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
        return new ArrayList<>(data);
    }
}