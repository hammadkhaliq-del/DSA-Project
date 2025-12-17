package com.dsa.visualizer.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Dynamic array with sorting algorithms
 */
public class Array {
    private List<Integer> data;

    public Array() {
        this.data = new ArrayList<>();
    }

    public Array(List<Integer> data) {
        this.data = new ArrayList<>(data);
    }

    public int get(int index) {
        return data.get(index);
    }

    public void set(int index, int value) {
        data.set(index, value);
    }

    public int size() {
        return data. size();
    }

    public boolean isEmpty() {
        return data. isEmpty();
    }

    public void add(int value) {
        data.add(value);
    }

    public void clear() {
        data.clear();
    }

    public List<Integer> getData() {
        return new ArrayList<>(data);
    }

    public void swap(int i, int j) {
        if (i >= 0 && i < data. size() && j >= 0 && j < data.size()) {
            int temp = data.get(i);
            data.set(i, data.get(j));
            data.set(j, temp);
        }
    }

    // Sorting algorithms
    public List<SwapOperation> bubbleSort() {
        List<SwapOperation> operations = new ArrayList<>();
        int n = data.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                operations.add(new SwapOperation(j, j + 1, SwapOperation.Type.COMPARE));
                if (data.get(j) > data.get(j + 1)) {
                    swap(j, j + 1);
                    operations.add(new SwapOperation(j, j + 1, SwapOperation.Type.SWAP));
                }
            }
        }

        return operations;
    }

    public List<SwapOperation> selectionSort() {
        List<SwapOperation> operations = new ArrayList<>();
        int n = data. size();

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                operations.add(new SwapOperation(minIdx, j, SwapOperation. Type.COMPARE));
                if (data.get(j) < data.get(minIdx)) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                swap(i, minIdx);
                operations.add(new SwapOperation(i, minIdx, SwapOperation.Type.SWAP));
            }
        }

        return operations;
    }

    public List<SwapOperation> insertionSort() {
        List<SwapOperation> operations = new ArrayList<>();
        int n = data.size();

        for (int i = 1; i < n; i++) {
            int j = i;
            while (j > 0) {
                operations.add(new SwapOperation(j - 1, j, SwapOperation.Type.COMPARE));
                if (data.get(j - 1) > data.get(j)) {
                    swap(j - 1, j);
                    operations. add(new SwapOperation(j - 1, j, SwapOperation.Type.SWAP));
                    j--;
                } else {
                    break;
                }
            }
        }

        return operations;
    }

    public List<SwapOperation> quickSort() {
        List<SwapOperation> operations = new ArrayList<>();
        quickSortHelper(0, data.size() - 1, operations);
        return operations;
    }

    private void quickSortHelper(int low, int high, List<SwapOperation> operations) {
        if (low < high) {
            int pivot = data.get(high);
            int i = low - 1;

            for (int j = low; j < high; j++) {
                operations.add(new SwapOperation(j, high, SwapOperation.Type.COMPARE));
                if (data.get(j) < pivot) {
                    i++;
                    swap(i, j);
                    operations.add(new SwapOperation(i, j, SwapOperation.Type. SWAP));
                }
            }
            swap(i + 1, high);
            operations.add(new SwapOperation(i + 1, high, SwapOperation.Type. SWAP));
            int pi = i + 1;

            quickSortHelper(low, pi - 1, operations);
            quickSortHelper(pi + 1, high, operations);
        }
    }

    public static Array random(int size, int minVal, int maxVal) {
        Random rand = new Random();
        List<Integer> data = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            data.add(minVal + rand.nextInt(maxVal - minVal + 1));
        }
        return new Array(data);
    }

    public static class SwapOperation {
        public enum Type {
            COMPARE, SWAP
        }

        public final int index1;
        public final int index2;
        public final Type type;

        public SwapOperation(int index1, int index2, Type type) {
            this.index1 = index1;
            this.index2 = index2;
            this.type = type;
        }
    }
}