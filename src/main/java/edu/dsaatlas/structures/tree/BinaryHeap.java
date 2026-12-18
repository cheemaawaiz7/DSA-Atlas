package edu.dsaatlas.structures.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** Array-backed max heap or min heap. */
public final class BinaryHeap {
    public enum Order { MIN, MAX }

    private final Order order;
    private final List<Integer> values = new ArrayList<>();

    public BinaryHeap(Order order) { this.order = order; }

    public int size() { return values.size(); }
    public boolean isEmpty() { return values.isEmpty(); }

    public int peek() {
        if (isEmpty()) throw new NoSuchElementException("Heap is empty.");
        return values.get(0);
    }

    public void insert(int value) {
        values.add(value);
        siftUp(values.size() - 1);
    }

    /** Removes and returns the max/min root according to the heap order. */
    public int removeRoot() {
        if (isEmpty()) throw new NoSuchElementException("Heap is empty.");
        int root = values.get(0);
        removeAt(0);
        return root;
    }

    /** Removes a matching value and restores the heap property. */
    public boolean removeValue(int value) {
        int index = values.indexOf(value);
        if (index < 0) return false;
        removeAt(index);
        return true;
    }

    public List<Integer> toArrayOrder() { return List.copyOf(values); }

    private void siftUp(int child) {
        while (child > 0) {
            int parent = (child - 1) / 2;
            if (!higherPriority(values.get(child), values.get(parent))) break;
            swap(child, parent);
            child = parent;
        }
    }

    private void siftDown(int parent) {
        while (true) {
            int left = 2 * parent + 1;
            int right = left + 1;
            int best = parent;
            if (left < values.size() && higherPriority(values.get(left), values.get(best))) best = left;
            if (right < values.size() && higherPriority(values.get(right), values.get(best))) best = right;
            if (best == parent) return;
            swap(parent, best);
            parent = best;
        }
    }

    private void removeAt(int index) {
        int last = values.remove(values.size() - 1);
        if (index >= values.size()) return;
        values.set(index, last);
        if (index > 0 && higherPriority(values.get(index), values.get((index - 1) / 2))) siftUp(index);
        else siftDown(index);
    }

    private boolean higherPriority(int first, int second) {
        return order == Order.MAX ? first > second : first < second;
    }

    private void swap(int first, int second) {
        int temporary = values.get(first);
        values.set(first, values.get(second));
        values.set(second, temporary);
    }
}
