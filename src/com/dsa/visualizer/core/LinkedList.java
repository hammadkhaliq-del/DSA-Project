package com.dsa.visualizer. core;

/**
 * Singly linked list implementation
 */
public class LinkedList {

    public static class Node {
        public int data;
        public Node next;
        public float x, y; // For visualization

        public Node(int data) {
            this. data = data;
            this. next = null;
        }
    }

    private Node head;
    private int size;

    public LinkedList() {
        this.head = null;
        this.size = 0;
    }

    public void insertFront(int value) {
        Node newNode = new Node(value);
        newNode.next = head;
        head = newNode;
        size++;
    }

    public void insertBack(int value) {
        Node newNode = new Node(value);

        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current. next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }

    public void deleteFront() {
        if (head != null) {
            head = head.next;
            size--;
        }
    }

    public void deleteBack() {
        if (head == null) return;

        if (head.next == null) {
            head = null;
            size--;
            return;
        }

        Node current = head;
        while (current.next. next != null) {
            current = current.next;
        }
        current.next = null;
        size--;
    }

    public Node search(int value) {
        Node current = head;
        while (current != null) {
            if (current.data == value) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    public Node getHead() {
        return head;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }
}