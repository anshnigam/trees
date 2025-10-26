package com.anshnigam.trees.bplustree;

import com.anshnigam.trees.Tree;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class BPlusTree implements Tree {

    private final int m;

    private Node root;

    public BPlusTree(int branchingFactor) {
        this.m = branchingFactor;
        this.root = new Node(branchingFactor, true, null);
    }

    @Override
    public void put(int key, int value) {
        Node leaf = root;
        while (!leaf.isLeafNode()) {
            leaf = leaf.getChildWithValuesGreaterThanOrEqualTo(key);
        }

        for (int i = 0; i < leaf.getKeyCount(); i++) {
            if (leaf.getKey(i) == key) {
                leaf.updateValue(i, value);
                return;
            }
        }

        leaf.insertKeyValue(key, value);

        if (leaf.isOverflow()) {
            split(leaf);
        }
    }

    @Override
    public int get(int key) throws NoSuchElementException {
        Node current = root;
        while (!current.isLeafNode()) {
            current = current.getChildWithValuesGreaterThanOrEqualTo(key);
        }
        return current.get(key);
    }

    @Override
    public List<Integer> get(int lowerBound, int upperBound) throws IllegalArgumentException {
        if (lowerBound > upperBound) {
            throw new IllegalArgumentException("LowerBound is greater than UpperBound");
        }

        Node current = root;
        int i = 0;

        while (!current.isLeafNode()) {
            current = current.getChildWithValuesGreaterThanOrEqualTo(lowerBound);
        }

        int keyCount = current.getKeyCount();

        while (i < keyCount && lowerBound > current.getKey(i)) {
            i++;
        }

        List<Integer> values = new ArrayList<>();

        while (true) {
            if (i < current.getKeyCount() && current.getKey(i) <= upperBound) {
                values.add(current.getValue(i));
                i++;
            } else if (i < current.getKeyCount() && current.getKey(i) > upperBound) {
                break;
            } else if (current.getRightSibling() != null) {
                current = current.getRightSibling();
                i = 0;
            } else {
                break;
            }
        }
        return values;
    }

    @Override
    public int delete(int key) throws NoSuchElementException {
        Node current = root;
        while (!current.isLeafNode()) {
            current = current.getChildWithValuesGreaterThanOrEqualTo(key);
        }
        return delete(current, key);
    }

    private int delete(Node node, int key) {
        int value = node.removeEntry(key);

        if (!node.isUnderflow()) {
            return value;
        }

        if (node.canBorrowFromLeft()) {
            node.borrowFromLeft();
        } else if (node.canBorrowFromRight()) {
            node.borrowFromRight();
        } else {
            Node nodeToRemove;

            if (node.getRightSibling() != null) {
                node.mergeWithRight();
                nodeToRemove = node.getRightSibling();
            } else {
                Node leftSibling = node.getLeftSibling();
                leftSibling.mergeWithRight();
                nodeToRemove = node;
            }

            if (nodeToRemove.getParent() != null && nodeToRemove.getParent() != root) {
                removeChildFromParent(nodeToRemove);
            } else if (nodeToRemove.getParent() == root && root.getKeyCount() == 0) {
                if (root.getChild(0) != null) {
                    root = root.getChild(0);
                    root.setParent(null);
                }
            }
        }

        return value;
    }

    private void removeChildFromParent(Node childToRemove) {
        Node parent = childToRemove.delinkParent();
        if (parent.isUnderflow() && parent != root) {
            delete(parent, parent.getKey(0));
        }
    }

    private void split(Node node) {
        Node newNode = new Node(m, node.isLeafNode(), node.getParent());

        int midIndex = (node.getKeyCount() + 1) / 2;

        if (node.isLeafNode()) {
            splitLeaf(node, newNode, midIndex);
        } else {
            splitInternal(node, newNode, midIndex);
        }

        int separatorKey = newNode.getKey(0);

        if (node.getParent() == null) {
            Node newRoot = new Node(m, false, null);
            newRoot.insertKeyAndChildren(separatorKey, node, newNode);
            node.setParent(newRoot);
            newNode.setParent(newRoot);
            root = newRoot;
        } else {
            Node parent = node.getParent();
            parent.insertKeyAndChild(separatorKey, newNode);

            if (parent.isOverflow()) {
                split(parent);
            }
        }
    }

    private void splitLeaf(Node node, Node newNode, int midIndex) {
        node.copyKeysValuesTo(newNode, midIndex, node.getKeyCount());
        node.setKeyCount(midIndex);
        newNode.setRightSibling(node.getRightSibling());
        node.setRightSibling(newNode);
    }

    private void splitInternal(Node node, Node newNode, int midIndex) {
        node.copyKeysChildrenTo(newNode, midIndex + 1, node.getKeyCount());
        node.setKeyCount(midIndex);
        newNode.updateChildrenParent();
    }
}
