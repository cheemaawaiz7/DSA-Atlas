package edu.dsaatlas.structures.tree;

import java.util.ArrayList;
import java.util.List;

/** Self-balancing AVL search tree for integer values. */
public final class AvlTree {
    private Node root;

    private static final class Node {
        int value;
        int height = 1;
        Node left;
        Node right;
        Node(int value) { this.value = value; }
    }

    public void insert(int value) { root = insert(root, value); }

    private Node insert(Node node, int value) {
        if (node == null) return new Node(value);
        if (value < node.value) node.left = insert(node.left, value);
        else if (value > node.value) node.right = insert(node.right, value);
        else return node;
        return rebalance(updateHeight(node));
    }

    public void delete(int value) { root = delete(root, value); }

    private Node delete(Node node, int value) {
        if (node == null) return null;
        if (value < node.value) node.left = delete(node.left, value);
        else if (value > node.value) node.right = delete(node.right, value);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = minimum(node.right);
            node.value = successor.value;
            node.right = delete(node.right, successor.value);
        }
        return rebalance(updateHeight(node));
    }

    public boolean contains(int value) {
        Node current = root;
        while (current != null) {
            if (value == current.value) return true;
            current = value < current.value ? current.left : current.right;
        }
        return false;
    }

    public List<Integer> inOrder() {
        List<Integer> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    public int height() { return height(root); }

    private void inOrder(Node node, List<Integer> result) {
        if (node == null) return;
        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }

    private Node minimum(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private Node updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
        return node;
    }

    private Node rebalance(Node node) {
        int balance = balanceFactor(node);
        if (balance > 1) {
            if (balanceFactor(node.left) < 0) node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1) {
            if (balanceFactor(node.right) > 0) node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateRight(Node oldRoot) {
        Node newRoot = oldRoot.left;
        Node movedSubtree = newRoot.right;
        newRoot.right = oldRoot;
        oldRoot.left = movedSubtree;
        updateHeight(oldRoot);
        return updateHeight(newRoot);
    }

    private Node rotateLeft(Node oldRoot) {
        Node newRoot = oldRoot.right;
        Node movedSubtree = newRoot.left;
        newRoot.left = oldRoot;
        oldRoot.right = movedSubtree;
        updateHeight(oldRoot);
        return updateHeight(newRoot);
    }

    private int balanceFactor(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private int height(Node node) { return node == null ? 0 : node.height; }
}
