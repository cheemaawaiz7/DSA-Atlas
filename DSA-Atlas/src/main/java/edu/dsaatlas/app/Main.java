package edu.dsaatlas.app;

import edu.dsaatlas.algorithms.SearchAlgorithms;
import edu.dsaatlas.algorithms.SortAlgorithms;
import edu.dsaatlas.structures.graph.Graph;
import edu.dsaatlas.structures.hash.HashTable;
import edu.dsaatlas.structures.tree.AvlTree;
import edu.dsaatlas.structures.tree.BinaryHeap;
import edu.dsaatlas.structures.tree.BinarySearchTree;

import java.util.Arrays;

/** Small console walkthrough of the syllabus modules. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        demonstrateSearchingAndSorting();
        demonstrateTreesAndHeaps();
        demonstrateGraphs();
        demonstrateHashing();
    }

    private static void demonstrateSearchingAndSorting() {
        int[] values = {42, 18, 67, 31, 85, 53};
        int[] sorted = SortAlgorithms.mergeSort(values);
        System.out.println("\n=== SEARCHING AND SORTING ===");
        System.out.println("Original:       " + Arrays.toString(values));
        System.out.println("Linear search 53 index: " + SearchAlgorithms.linearSearch(values, 53));
        System.out.println("Binary search 53 index: " + SearchAlgorithms.binarySearch(sorted, 53));
        System.out.println("Bubble sort:    " + Arrays.toString(SortAlgorithms.bubbleSort(values)));
        System.out.println("Insertion sort: " + Arrays.toString(SortAlgorithms.insertionSort(values)));
        System.out.println("Selection sort: " + Arrays.toString(SortAlgorithms.selectionSort(values)));
        System.out.println("Merge sort:     " + Arrays.toString(sorted));
        System.out.println("Quick sort:     " + Arrays.toString(SortAlgorithms.quickSort(values)));
    }

    private static void demonstrateTreesAndHeaps() {
        System.out.println("\n=== TREES AND HEAPS ===");
        BinarySearchTree bst = new BinarySearchTree();
        AvlTree avl = new AvlTree();
        for (int value : new int[]{30, 20, 10, 25, 28}) { bst.insert(value); avl.insert(value); }
        System.out.println("BST in-order: " + bst.inOrder());
        System.out.println("AVL in-order: " + avl.inOrder() + " (height " + avl.height() + ")");
        avl.delete(20);
        System.out.println("AVL after deleting 20: " + avl.inOrder());

        BinaryHeap maxHeap = new BinaryHeap(BinaryHeap.Order.MAX);
        BinaryHeap minHeap = new BinaryHeap(BinaryHeap.Order.MIN);
        for (int value : new int[]{12, 7, 25, 3, 18}) { maxHeap.insert(value); minHeap.insert(value); }
        System.out.println("Max heap array: " + maxHeap.toArrayOrder() + ", root=" + maxHeap.removeRoot());
        System.out.println("Min heap array: " + minHeap.toArrayOrder() + ", root=" + minHeap.removeRoot());
    }

    private static void demonstrateGraphs() {
        System.out.println("\n=== GRAPHS ===");
        Graph graph = new Graph();
        graph.addEdge("A", "B"); graph.addEdge("A", "C");
        graph.addEdge("B", "D"); graph.addEdge("B", "E"); graph.addEdge("C", "F");
        System.out.println("Adjacency list: " + graph.adjacencyList());
        System.out.println("BFS from A: " + graph.breadthFirstSearch("A"));
        System.out.println("DFS from A: " + graph.depthFirstSearch("A"));
        System.out.println("Adjacency matrix rows: " + graph.adjacencyMatrix().length);
    }

    private static void demonstrateHashing() {
        System.out.println("\n=== HASHING ===");
        HashTable chaining = new HashTable(7, HashTable.CollisionStrategy.CHAINING);
        chaining.insert(10); chaining.insert(17); chaining.insert(24);
        System.out.println("h(10), h(17), h(24): " + chaining.hash(10) + ", " + chaining.hash(17) + ", " + chaining.hash(24));
        System.out.println("Chaining buckets: " + chaining.chainingBuckets());

        HashTable probing = new HashTable(7, HashTable.CollisionStrategy.LINEAR_PROBING);
        probing.insert(10); probing.insert(17); probing.insert(24);
        System.out.println("Linear probing slots: " + probing.linearProbingSlots());
        probing.remove(17);
        System.out.println("After removing 17, 24 still found: " + probing.contains(24));
    }
}
