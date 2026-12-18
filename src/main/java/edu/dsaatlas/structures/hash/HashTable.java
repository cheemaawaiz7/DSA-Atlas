package edu.dsaatlas.structures.hash;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Integer hash table with chaining or linear probing collision handling. */
public final class HashTable {
    public enum CollisionStrategy { CHAINING, LINEAR_PROBING }

    private static final Object DELETED = new Object();
    private final CollisionStrategy strategy;
    private final Object[] slots;

    public HashTable(int capacity, CollisionStrategy strategy) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive.");
        this.strategy = strategy;
        this.slots = new Object[capacity];
        if (strategy == CollisionStrategy.CHAINING) {
            for (int i = 0; i < capacity; i++) slots[i] = new LinkedHashSet<Integer>();
        }
    }

    public int capacity() { return slots.length; }
    public int hash(int key) { return Math.floorMod(key, slots.length); }

    /** Inserts a key. Returns false when the key is already present or the table is full. */
    public boolean insert(int key) {
        return strategy == CollisionStrategy.CHAINING ? insertChained(key) : insertProbed(key);
    }

    @SuppressWarnings("unchecked")
    private boolean insertChained(int key) {
        Set<Integer> bucket = (Set<Integer>) slots[hash(key)];
        return bucket.add(key);
    }

    private boolean insertProbed(int key) {
        int firstDeleted = -1;
        int start = hash(key);
        for (int offset = 0; offset < slots.length; offset++) {
            int index = (start + offset) % slots.length;
            Object current = slots[index];
            if (current instanceof Integer value && value == key) return false;
            if (current == DELETED && firstDeleted < 0) firstDeleted = index;
            if (current == null) {
                slots[firstDeleted >= 0 ? firstDeleted : index] = key;
                return true;
            }
        }
        if (firstDeleted >= 0) {
            slots[firstDeleted] = key;
            return true;
        }
        return false;
    }

    public boolean contains(int key) {
        if (strategy == CollisionStrategy.CHAINING) {
            @SuppressWarnings("unchecked") Set<Integer> bucket = (Set<Integer>) slots[hash(key)];
            return bucket.contains(key);
        }
        int start = hash(key);
        for (int offset = 0; offset < slots.length; offset++) {
            Object current = slots[(start + offset) % slots.length];
            if (current == null) return false;
            if (current instanceof Integer value && value == key) return true;
        }
        return false;
    }

    public boolean remove(int key) {
        if (strategy == CollisionStrategy.CHAINING) {
            @SuppressWarnings("unchecked") Set<Integer> bucket = (Set<Integer>) slots[hash(key)];
            return bucket.remove(key);
        }
        int start = hash(key);
        for (int offset = 0; offset < slots.length; offset++) {
            int index = (start + offset) % slots.length;
            Object current = slots[index];
            if (current == null) return false;
            if (current instanceof Integer value && value == key) {
                slots[index] = DELETED;
                return true;
            }
        }
        return false;
    }

    public List<List<Integer>> chainingBuckets() {
        List<List<Integer>> result = new ArrayList<>();
        if (strategy != CollisionStrategy.CHAINING) return result;
        for (Object slot : slots) {
            @SuppressWarnings("unchecked") Set<Integer> bucket = (Set<Integer>) slot;
            result.add(List.copyOf(bucket));
        }
        return List.copyOf(result);
    }

    public List<String> linearProbingSlots() {
        List<String> result = new ArrayList<>();
        if (strategy != CollisionStrategy.LINEAR_PROBING) return result;
        for (Object slot : slots) {
            if (slot == null) result.add("empty");
            else if (slot == DELETED) result.add("deleted");
            else result.add(slot.toString());
        }
        return List.copyOf(result);
    }
}
