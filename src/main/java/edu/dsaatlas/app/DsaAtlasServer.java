package edu.dsaatlas.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import edu.dsaatlas.algorithms.SearchAlgorithms;
import edu.dsaatlas.algorithms.SortAlgorithms;
import edu.dsaatlas.structures.graph.Graph;
import edu.dsaatlas.structures.hash.HashTable;
import edu.dsaatlas.structures.tree.AvlTree;
import edu.dsaatlas.structures.tree.BinaryHeap;
import edu.dsaatlas.structures.tree.BinarySearchTree;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Local web server. It serves the interface and runs the syllabus algorithms in Java. */
public final class DsaAtlasServer {
    private static final int PORT = 8000;
    private static final Path WEB_ROOT = Path.of(".").toAbsolutePath().normalize();

    private DsaAtlasServer() { }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/", DsaAtlasServer::handleApi);
        server.createContext("/", DsaAtlasServer::serveFile);
        server.setExecutor(null);
        server.start();
        System.out.println("DSA Atlas running at http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop the server.");
    }

    private static void handleApi(HttpExchange exchange) throws IOException {
        try {
            Map<String, String> q = queryParameters(exchange.getRequestURI().getRawQuery());
            String path = exchange.getRequestURI().getPath();
            String json = switch (path) {
                case "/api/algorithm" -> runAlgorithm(q);
                case "/api/tree" -> runTree(q);
                case "/api/graph" -> runGraph(q);
                case "/api/hash" -> runHash(q);
                default -> "{\"error\":\"Unknown API route\"}";
            };
            send(exchange, 200, "application/json; charset=utf-8", json);
        } catch (IllegalArgumentException ex) {
            send(exchange, 400, "application/json; charset=utf-8", object("error", ex.getMessage()));
        } catch (Exception ex) {
            send(exchange, 500, "application/json; charset=utf-8", object("error", "Java operation failed: " + ex.getMessage()));
        }
    }

    private static String runAlgorithm(Map<String, String> q) {
        String algorithm = required(q, "algorithm");
        int[] input = intArray(q.getOrDefault("values", ""));
        Map<String, Object> response = new LinkedHashMap<>();
        if (algorithm.endsWith("Search")) {
            int target = integer(q, "target");
            int[] searchable = input;
            if (algorithm.equals("Binary Search")) searchable = SortAlgorithms.mergeSort(input);
            int index = algorithm.equals("Linear Search")
                    ? SearchAlgorithms.linearSearch(searchable, target)
                    : SearchAlgorithms.binarySearch(searchable, target);
            response.put("values", searchable);
            response.put("index", index);
            response.put("found", index >= 0);
            response.put("message", index >= 0
                    ? "Java " + algorithm + " found " + target + " at index " + index + "."
                    : "Java " + algorithm + " did not find " + target + ".");
        } else {
            int[] result = switch (algorithm) {
                case "Bubble Sort" -> SortAlgorithms.bubbleSort(input);
                case "Insertion Sort" -> SortAlgorithms.insertionSort(input);
                case "Selection Sort" -> SortAlgorithms.selectionSort(input);
                case "Merge Sort" -> SortAlgorithms.mergeSort(input);
                case "Quick Sort" -> SortAlgorithms.quickSort(input);
                default -> throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
            };
            response.put("values", result);
            response.put("steps", SortAlgorithms.sortWithSteps(algorithm, input));
            response.put("message", "Java " + algorithm + " complete. Result: " + Arrays.toString(result));
        }
        return toJson(response);
    }

    private static String runTree(Map<String, String> q) {
        String kind = q.getOrDefault("kind", "Binary Search Tree");
        String operation = q.getOrDefault("operation", "insert");
        List<Integer> values = new ArrayList<>(integerList(q.getOrDefault("values", "")));
        int value = q.containsKey("value") ? integer(q, "value") : 0;
        List<Integer> traversal;
        if (kind.contains("Heap")) {
            BinaryHeap.Order order = kind.contains("Max") ? BinaryHeap.Order.MAX : BinaryHeap.Order.MIN;
            BinaryHeap heap = new BinaryHeap(order);
            values.forEach(heap::insert);
            if (operation.equals("insert")) heap.insert(value);
            else if (operation.equals("delete")) heap.removeValue(value);
            traversal = heap.toArrayOrder();
            values = new ArrayList<>(traversal);
        } else if (kind.equals("AVL Tree")) {
            AvlTree tree = new AvlTree();
            values.forEach(tree::insert);
            if (operation.equals("insert")) { tree.insert(value); values.add(value); }
            else if (operation.equals("delete")) { tree.delete(value); values.remove(Integer.valueOf(value)); }
            traversal = tree.inOrder();
        } else {
            BinarySearchTree tree = new BinarySearchTree();
            values.forEach(tree::insert);
            if (operation.equals("insert")) { tree.insert(value); if (!values.contains(value)) values.add(value); }
            else if (operation.equals("delete")) { tree.delete(value); values.remove(Integer.valueOf(value)); }
            traversal = tree.inOrder();
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("values", values);
        response.put("traversal", traversal);
        response.put("message", switch (operation) {
            case "insert" -> "Java inserted " + value + " into " + kind + ".";
            case "delete" -> "Java applied delete operation to " + kind + ".";
            default -> "Java traversal: " + traversal;
        });
        return toJson(response);
    }

    private static String runGraph(Map<String, String> q) {
        Graph graph = sampleGraph();
        String start = q.getOrDefault("start", "A");
        String traversal = q.getOrDefault("traversal", "BFS");
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("order", traversal.equals("DFS") ? graph.depthFirstSearch(start) : graph.breadthFirstSearch(start));
        response.put("adjacencyList", graph.adjacencyList());
        response.put("adjacencyMatrix", graph.adjacencyMatrix());
        return toJson(response);
    }

    private static Graph sampleGraph() {
        Graph graph = new Graph();
        graph.addEdge("A", "B"); graph.addEdge("A", "C"); graph.addEdge("B", "D");
        graph.addEdge("B", "E"); graph.addEdge("C", "F"); graph.addEdge("D", "F");
        return graph;
    }

    private static String runHash(Map<String, String> q) {
        int capacity = q.containsKey("capacity") ? integer(q, "capacity") : 7;
        String mode = q.getOrDefault("strategy", "Chaining");
        HashTable.CollisionStrategy strategy = mode.equals("Linear Probing")
                ? HashTable.CollisionStrategy.LINEAR_PROBING : HashTable.CollisionStrategy.CHAINING;
        HashTable table = new HashTable(capacity, strategy);
        for (int key : intArray(q.getOrDefault("values", ""))) table.insert(key);
        String operation = q.getOrDefault("operation", "insert");
        int key = q.containsKey("key") ? integer(q, "key") : 0;
        boolean result = switch (operation) {
            case "insert" -> table.insert(key);
            case "search" -> table.contains(key);
            case "delete" -> table.remove(key);
            default -> throw new IllegalArgumentException("Unknown hash operation: " + operation);
        };
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("hash", table.hash(key));
        response.put("result", result);
        if (strategy == HashTable.CollisionStrategy.CHAINING) response.put("buckets", table.chainingBuckets());
        else response.put("slots", table.linearProbingSlots());
        return toJson(response);
    }

    private static void serveFile(HttpExchange exchange) throws IOException {
        String requested = exchange.getRequestURI().getPath();
        if (requested.equals("/")) requested = "/index.html";
        Path file = WEB_ROOT.resolve("." + requested).normalize();
        if (!file.startsWith(WEB_ROOT) || !Files.isRegularFile(file)) {
            send(exchange, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }
        String type = requested.endsWith(".html") ? "text/html; charset=utf-8"
                : requested.endsWith(".css") ? "text/css; charset=utf-8"
                : requested.endsWith(".js") ? "text/javascript; charset=utf-8"
                : "application/octet-stream";
        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static Map<String, String> queryParameters(String rawQuery) {
        Map<String, String> result = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) return result;
        for (String pair : rawQuery.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            result.put(key, value);
        }
        return result;
    }

    private static String required(Map<String, String> q, String key) {
        String value = q.get(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing parameter: " + key);
        return value;
    }

    private static int integer(Map<String, String> q, String key) {
        try { return Integer.parseInt(required(q, key)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Parameter " + key + " must be an integer."); }
    }

    private static int[] intArray(String raw) {
        return integerList(raw).stream().mapToInt(Integer::intValue).toArray();
    }

    private static List<Integer> integerList(String raw) {
        List<Integer> values = new ArrayList<>();
        if (raw == null || raw.isBlank()) return values;
        for (String item : raw.split("[,\\s]+")) {
            try { values.add(Integer.parseInt(item)); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Values must be integers."); }
        }
        return values;
    }

    private static String object(String key, String value) {
        return "{\"" + escape(key) + "\":\"" + escape(value) + "\"}";
    }

    private static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String text) return "\"" + escape(text) + "\"";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map<?, ?> map) {
            List<String> parts = new ArrayList<>();
            map.forEach((key, item) -> parts.add(toJson(key.toString()) + ":" + toJson(item)));
            return "{" + String.join(",", parts) + "}";
        }
        if (value instanceof Iterable<?> iterable) {
            List<String> parts = new ArrayList<>();
            for (Object item : iterable) parts.add(toJson(item));
            return "[" + String.join(",", parts) + "]";
        }
        if (value.getClass().isArray()) {
            List<String> parts = new ArrayList<>();
            for (int i = 0; i < java.lang.reflect.Array.getLength(value); i++) parts.add(toJson(java.lang.reflect.Array.get(value, i)));
            return "[" + String.join(",", parts) + "]";
        }
        return toJson(value.toString());
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
