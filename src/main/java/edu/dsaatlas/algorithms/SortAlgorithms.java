package edu.dsaatlas.algorithms;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Sorting algorithms. Each method returns a sorted copy and preserves its input. */
public final class SortAlgorithms {
    private SortAlgorithms() { }

    /**
     * Runs a named sorting algorithm and records a snapshot after each
     * comparison, move, swap, or merge operation for the browser visualizer.
     */
    public static List<Map<String, Object>> sortWithSteps(String algorithm, int[] values) {
        Objects.requireNonNull(values, "values");
        int[] work = Arrays.copyOf(values, values.length);
        List<Map<String, Object>> steps = new ArrayList<>();
        switch (algorithm) {
            case "Bubble Sort" -> bubbleSortSteps(work, steps);
            case "Insertion Sort" -> insertionSortSteps(work, steps);
            case "Selection Sort" -> selectionSortSteps(work, steps);
            case "Merge Sort" -> mergeSortSteps(work, 0, work.length, steps);
            case "Quick Sort" -> quickSortSteps(work, 0, work.length - 1, steps);
            default -> throw new IllegalArgumentException("Unknown sorting algorithm: " + algorithm);
        }
        steps.add(step(work, new int[0], allIndices(work.length),
                "Complete. Sorted result: " + Arrays.toString(work) + "."));
        return steps;
    }

    private static void bubbleSortSteps(int[] values, List<Map<String, Object>> steps) {
        for (int end = values.length - 1; end > 0; end--) {
            boolean changed = false;
            for (int i = 0; i < end; i++) {
                steps.add(step(values, new int[]{i, i + 1}, new int[0],
                        "Compare " + values[i] + " and " + values[i + 1] + "."));
                if (values[i] > values[i + 1]) {
                    swap(values, i, i + 1);
                    changed = true;
                    steps.add(step(values, new int[]{i, i + 1}, new int[0],
                            "Swap the adjacent values."));
                }
            }
            if (!changed) break;
        }
    }

    private static void insertionSortSteps(int[] values, List<Map<String, Object>> steps) {
        for (int i = 1; i < values.length; i++) {
            int current = values[i];
            int j = i - 1;
            while (j >= 0 && values[j] > current) {
                steps.add(step(values, new int[]{j, i}, new int[0],
                        "Move " + values[j] + " one position to the right."));
                values[j + 1] = values[j];
                j--;
            }
            values[j + 1] = current;
            steps.add(step(values, new int[]{j + 1, i}, new int[0],
                    "Insert " + current + " at index " + (j + 1) + "."));
        }
    }

    private static void selectionSortSteps(int[] values, List<Map<String, Object>> steps) {
        for (int start = 0; start < values.length - 1; start++) {
            int smallest = start;
            for (int i = start + 1; i < values.length; i++) {
                steps.add(step(values, new int[]{smallest, i}, new int[0],
                        "Compare current minimum " + values[smallest] + " with " + values[i] + "."));
                if (values[i] < values[smallest]) smallest = i;
            }
            if (smallest != start) {
                swap(values, start, smallest);
                steps.add(step(values, new int[]{start, smallest}, new int[0],
                        "Place " + values[start] + " in sorted position " + start + "."));
            }
        }
    }

    private static void mergeSortSteps(int[] values, int left, int right, List<Map<String, Object>> steps) {
        if (right - left < 2) return;
        int middle = left + (right - left) / 2;
        mergeSortSteps(values, left, middle, steps);
        mergeSortSteps(values, middle, right, steps);
        int[] first = Arrays.copyOfRange(values, left, middle);
        int[] second = Arrays.copyOfRange(values, middle, right);
        int i = 0, j = 0, k = left;
        while (i < first.length && j < second.length) {
            values[k] = first[i] <= second[j] ? first[i++] : second[j++];
            steps.add(step(values, new int[]{k}, new int[0], "Merge the next smallest value at index " + k + "."));
            k++;
        }
        while (i < first.length) {
            values[k] = first[i++];
            steps.add(step(values, new int[]{k}, new int[0], "Copy a remaining value to index " + k + "."));
            k++;
        }
        while (j < second.length) {
            values[k] = second[j++];
            steps.add(step(values, new int[]{k}, new int[0], "Copy a remaining value to index " + k + "."));
            k++;
        }
    }

    private static void quickSortSteps(int[] values, int low, int high, List<Map<String, Object>> steps) {
        if (low >= high) return;
        int pivot = values[high];
        int boundary = low;
        for (int i = low; i < high; i++) {
            steps.add(step(values, new int[]{i, high}, new int[0],
                    "Compare " + values[i] + " with pivot " + pivot + "."));
            if (values[i] <= pivot) swap(values, boundary++, i);
        }
        swap(values, boundary, high);
        steps.add(step(values, new int[]{boundary}, new int[0],
                "Place pivot " + pivot + " at index " + boundary + "."));
        quickSortSteps(values, low, boundary - 1, steps);
        quickSortSteps(values, boundary + 1, high, steps);
    }

    private static Map<String, Object> step(int[] values, int[] active, int[] done, String message) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("arr", Arrays.copyOf(values, values.length));
        item.put("active", active);
        item.put("done", done);
        item.put("msg", message);
        return item;
    }

    private static int[] allIndices(int length) {
        int[] result = new int[length];
        for (int i = 0; i < length; i++) result[i] = i;
        return result;
    }

    public static int[] bubbleSort(int[] values) {
        int[] result = copy(values);
        for (int end = result.length - 1; end > 0; end--) {
            boolean changed = false;
            for (int i = 0; i < end; i++) {
                if (result[i] > result[i + 1]) {
                    swap(result, i, i + 1);
                    changed = true;
                }
            }
            if (!changed) break;
        }
        return result;
    }

    public static int[] insertionSort(int[] values) {
        int[] result = copy(values);
        for (int i = 1; i < result.length; i++) {
            int current = result[i];
            int j = i - 1;
            while (j >= 0 && result[j] > current) {
                result[j + 1] = result[j];
                j--;
            }
            result[j + 1] = current;
        }
        return result;
    }

    public static int[] selectionSort(int[] values) {
        int[] result = copy(values);
        for (int start = 0; start < result.length - 1; start++) {
            int smallest = start;
            for (int i = start + 1; i < result.length; i++) {
                if (result[i] < result[smallest]) smallest = i;
            }
            swap(result, start, smallest);
        }
        return result;
    }

    public static int[] mergeSort(int[] values) {
        int[] result = copy(values);
        int[] buffer = new int[result.length];
        mergeSort(result, buffer, 0, result.length - 1);
        return result;
    }

    private static void mergeSort(int[] values, int[] buffer, int left, int right) {
        if (left >= right) return;
        int middle = left + (right - left) / 2;
        mergeSort(values, buffer, left, middle);
        mergeSort(values, buffer, middle + 1, right);
        merge(values, buffer, left, middle, right);
    }

    private static void merge(int[] values, int[] buffer, int left, int middle, int right) {
        int i = left, j = middle + 1, k = left;
        while (i <= middle && j <= right) {
            buffer[k++] = values[i] <= values[j] ? values[i++] : values[j++];
        }
        while (i <= middle) buffer[k++] = values[i++];
        while (j <= right) buffer[k++] = values[j++];
        for (int index = left; index <= right; index++) values[index] = buffer[index];
    }

    public static int[] quickSort(int[] values) {
        int[] result = copy(values);
        quickSort(result, 0, result.length - 1);
        return result;
    }

    private static void quickSort(int[] values, int low, int high) {
        if (low >= high) return;
        int pivotIndex = partition(values, low, high);
        quickSort(values, low, pivotIndex - 1);
        quickSort(values, pivotIndex + 1, high);
    }

    /** Uses the last value as pivot and places smaller values before it. */
    private static int partition(int[] values, int low, int high) {
        int pivot = values[high];
        int boundary = low;
        for (int i = low; i < high; i++) {
            if (values[i] <= pivot) swap(values, boundary++, i);
        }
        swap(values, boundary, high);
        return boundary;
    }

    private static int[] copy(int[] values) {
        Objects.requireNonNull(values, "values");
        return Arrays.copyOf(values, values.length);
    }

    private static void swap(int[] values, int first, int second) {
        int temporary = values[first];
        values[first] = values[second];
        values[second] = temporary;
    }
}
