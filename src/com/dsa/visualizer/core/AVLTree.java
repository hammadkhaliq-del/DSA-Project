package com.dsa.visualizer. core;

/**
 * AVL Tree implementation with rotation animations
 */
public class AVLTree {

    public static class Node {
        public int data;
        public int height;
        public Node left;
        public Node right;
        public float x, y; // For visualization
        public float targetX, targetY;

        public Node(int data) {
            this.data = data;
            this.height = 1;
        }
    }

    public enum RotationType {
        NONE, LEFT_LEFT, RIGHT_RIGHT, LEFT_RIGHT, RIGHT_LEFT
    }

    private Node root;

    public AVLTree() {
        this.root = null;
    }

    public void insert(int value) {
        root = insertHelper(root, value);
    }

    private Node insertHelper(Node node, int value) {
        if (node == null) {
            return new Node(value);
        }

        if (value < node.data) {
            node.left = insertHelper(node.left, value);
        } else if (value > node.data) {
            node.right = insertHelper(node.right, value);
        } else {
            return node;
        }

        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        int balance = getBalance(node);

        // Left Left
        if (balance > 1 && value < node.left.data) {
            return rightRotate(node);
        }

        // Right Right
        if (balance < -1 && value > node.right.data) {
            return leftRotate(node);
        }

        // Left Right
        if (balance > 1 && value > node.left.data) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // Right Left
        if (balance < -1 && value < node. right.data) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    public void delete(int value) {
        root = deleteHelper(root, value);
    }

    private Node deleteHelper(Node node, int value) {
        if (node == null) return null;

        if (value < node.data) {
            node.left = deleteHelper(node.left, value);
        } else if (value > node. data) {
            node.right = deleteHelper(node.right, value);
        } else {
            if (node.left == null || node.right == null) {
                Node temp = node.left != null ? node.left : node. right;
                node = temp;
            } else {
                Node temp = minValueNode(node.right);
                node.data = temp.data;
                node.right = deleteHelper(node.right, temp. data);
            }
        }

        if (node == null) return null;

        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        int balance = getBalance(node);

        // Left Left
        if (balance > 1 && getBalance(node. left) >= 0) {
            return rightRotate(node);
        }

        // Left Right
        if (balance > 1 && getBalance(node. left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // Right Right
        if (balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }

        // Right Left
        if (balance < -1 && getBalance(node. right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math. max(getHeight(y.left), getHeight(y.right)) + 1;
        x. height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;

        return x;
    }

    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(getHeight(x. left), getHeight(x.right)) + 1;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;

        return y;
    }

    private int getHeight(Node node) {
        return node == null ? 0 :  node.height;
    }

    private int getBalance(Node node) {
        return node == null ? 0 : getHeight(node.left) - getHeight(node.right);
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    public Node search(int value) {
        Node current = root;
        while (current != null) {
            if (value == current.data) {
                return current;
            } else if (value < current.data) {
                current = current. left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    public void clear() {
        root = null;
    }

    public Node getRoot() {
        return root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public int height() {
        return getHeight(root);
    }
}