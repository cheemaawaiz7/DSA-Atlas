package edu.dsaatlas.structures.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Undirected graph stored as an adjacency list. */
public final class Graph {
    private final Map<String, Set<String>> adjacency = new LinkedHashMap<>();

    public void addVertex(String vertex) {
        adjacency.computeIfAbsent(vertex, ignored -> new LinkedHashSet<>());
    }

    public void addEdge(String first, String second) {
        addVertex(first);
        addVertex(second);
        adjacency.get(first).add(second);
        adjacency.get(second).add(first);
    }

    public Map<String, List<String>> adjacencyList() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        adjacency.forEach((vertex, neighbors) -> result.put(vertex, List.copyOf(neighbors)));
        return Collections.unmodifiableMap(result);
    }

    public int[][] adjacencyMatrix() {
        List<String> vertices = new ArrayList<>(adjacency.keySet());
        int[][] matrix = new int[vertices.size()][vertices.size()];
        for (int row = 0; row < vertices.size(); row++) {
            for (int column = 0; column < vertices.size(); column++) {
                if (adjacency.get(vertices.get(row)).contains(vertices.get(column))) matrix[row][column] = 1;
            }
        }
        return matrix;
    }

    public List<String> breadthFirstSearch(String start) {
        requireVertex(start);
        List<String> order = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        visited.add(start);
        queue.addLast(start);
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            order.add(current);
            for (String neighbor : adjacency.get(current)) {
                if (visited.add(neighbor)) queue.addLast(neighbor);
            }
        }
        return order;
    }

    public List<String> depthFirstSearch(String start) {
        requireVertex(start);
        List<String> order = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            String current = stack.pop();
            if (!visited.add(current)) continue;
            order.add(current);
            List<String> neighbors = new ArrayList<>(adjacency.get(current));
            for (int i = neighbors.size() - 1; i >= 0; i--) {
                if (!visited.contains(neighbors.get(i))) stack.push(neighbors.get(i));
            }
        }
        return order;
    }

    private void requireVertex(String vertex) {
        if (!adjacency.containsKey(vertex)) throw new IllegalArgumentException("Unknown vertex: " + vertex);
    }
}
