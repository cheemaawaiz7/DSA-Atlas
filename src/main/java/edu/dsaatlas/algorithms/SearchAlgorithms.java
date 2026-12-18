package edu.dsaatlas.algorithms;

import java.util.Objects;

/** Common searching algorithms for integer arrays. */
public final class SearchAlgorithms {
    private SearchAlgorithms() { }

    /** Returns the first matching index, or -1 if the target is absent. */
    public static int linearSearch(int[] values, int target) {
        Objects.requireNonNull(values, "values");
        for (int index = 0; index < values.length; index++) {
            if (values[index] == target) return index;
        }
        return -1;
    }

    /** Binary search for a sorted ascending array. Returns -1 when absent. */
    public static int binarySearch(int[] sortedValues, int target) {
        Objects.requireNonNull(sortedValues, "sortedValues");
        for (int i = 1; i < sortedValues.length; i++) {
            if (sortedValues[i - 1] > sortedValues[i]) {
                throw new IllegalArgumentException("Binary search requires ascending sorted values.");
            }
        }

        int low = 0;
        int high = sortedValues.length - 1;
        while (low <= high) {
            int middle = low + (high - low) / 2;
            if (sortedValues[middle] == target) return middle;
            if (sortedValues[middle] < target) low = middle + 1;
            else high = middle - 1;
        }
        return -1;
    }
}
