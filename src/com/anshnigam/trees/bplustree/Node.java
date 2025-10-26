package com.anshnigam.trees.bplustree;

import java.util.NoSuchElementException;

import static com.anshnigam.trees.bplustree.util.NodeArrayUtils.*;

public class Node {

    private final int m;
    private final int[] keys;
    private final Node[] children;
    private final int[] values;

    private int keyCount;
    private boolean leafNode;
    private Node parent;
    private Node rightSibling;

    public Node(int branchingFactor, boolean isLeaf, Node parent) {
        this.m = branchingFactor;
        this.keys = new int[branchingFactor-1];
        this.children = new Node[branchingFactor];
        this.values = new int[branchingFactor-1];
        this.keyCount = 0;
        this.leafNode = isLeaf;
        this.parent = parent;
        this.rightSibling = null;
    }

    public int getKeyCount() {
        return keyCount;
    }

    public boolean isLeafNode() {
        return leafNode;
    }

    public Node getParent() {
        return parent;
    }

    public Node getLeftSibling() {
        if (parent == null) return null;
        int myIndex = findMyPositionInParent();
        return (myIndex > 0) ? parent.children[myIndex-1] : null;
    }

    public Node getRightSibling() {
        return rightSibling;
    }

    public int getKey(int position) {
        return keys[position];
    }

    public int getValue(int position) {
        return values[position];
    }

    public Node getChild(int position) {
        return children[position];
    }

    public void setParent(Node parentToBeSet) {
        parent = parentToBeSet;
    }

    public void updateValue(int position, int value) {
        values[position] = value;
    }

    public void setKeyCount(int count) {
        this.keyCount = count;
    }

    public void setRightSibling(Node sibling) {
        this.rightSibling = sibling;
    }

    public boolean isOverflow() {
        return keyCount >= m;
    }

    public boolean isUnderflow() {
        return keyCount < (m >> 1);
    }

    public int get(int key) {
        for (int i = 0 ; i < keyCount ; i++) {
            if (keys[i] == key) {
                return values[i];
            }
        }
        throw new NoSuchElementException("No value associated with %s".formatted(String.valueOf(key)));
    }

    public Node getChildWithValuesGreaterThanOrEqualTo(int key) {
        int i = 0;
        while ( i < keyCount && key >= keys[i]) {
            i++;
        }
        return children[i];
    }

    public int removeEntry(int key) {
        int keyPosition = 0;
        while ( keyPosition < keyCount && key != keys[keyPosition]) {
            keyPosition++;
        }
        if (keyPosition == keyCount) {
            throw new NoSuchElementException("No value associated with %s".formatted(String.valueOf(key)));
        }
        int value = values[keyPosition];
        shrink(keys, keyCount, keyPosition);
        shrink(values, keyCount, keyPosition);
        keyCount -= 1;
        return value;
    }

    public boolean canBorrowFromLeft() {
        Node leftSibling = getLeftSibling();
        return leftSibling != null && leftSibling.keyCount > (m >> 1);
    }

    public void borrowFromLeft() {
        Node leftSibling = getLeftSibling();
        int borrowedKey = leftSibling.keys[leftSibling.keyCount - 1];
        int borrowedValue = leftSibling.values[leftSibling.keyCount - 1];
        leftSibling.keyCount--;

        expand(keys, keyCount, 0);
        expand(values, keyCount, 0);

        keys[0] = borrowedKey;
        values[0] = borrowedValue;
        keyCount++;

        int myIndex = findMyPositionInParent();
        parent.keys[myIndex - 1] = borrowedKey;
    }

    public boolean canBorrowFromRight() {
        Node rightSibling = getRightSibling();
        return rightSibling != null && rightSibling.keyCount > (m >> 1);
    }

    public void borrowFromRight() {
        Node rightSibling = getRightSibling();
        int borrowedKey = rightSibling.keys[0];
        int borrowedValue = rightSibling.values[0];

        shrink(rightSibling.keys, rightSibling.getKeyCount(), 0);
        shrink(rightSibling.values, rightSibling.getKeyCount(), 0);
        rightSibling.keyCount--;

        keys[keyCount] = borrowedKey;
        values[keyCount] = borrowedValue;
        keyCount++;

        int myIndex = findMyPositionInParent();
        parent.keys[myIndex] = rightSibling.keys[0];
    }

    public void mergeWithRight() {
        Node rightSibling = getRightSibling();
        if (rightSibling == null) {
            throw new IllegalStateException("No right sibling to merge with");
        }

        for (int i = 0; i < rightSibling.keyCount; i++) {
            this.keys[this.keyCount + i] = rightSibling.keys[i];
            this.values[this.keyCount + i] = rightSibling.values[i];
        }
        this.keyCount += rightSibling.keyCount;

        this.rightSibling = rightSibling.rightSibling;

        rightSibling.keyCount = 0;
        rightSibling.parent = null;
    }

    public Node delinkParent() {
        Node parent = this.parent;
        int myPosition = findMyPositionInParent();
        shrink(parent.children, myPosition);

        int keyToRemove = (myPosition == 0) ? 0 : myPosition - 1;
        shrink(parent.keys, parent.getKeyCount(), keyToRemove);
        parent.keyCount--;
        return parent;
    }

    public void insertKeyValue(int key, int value) {
        int pos = 0;
        while (pos < keyCount && keys[pos] < key) {
            pos++;
        }

        expand(keys, keyCount, pos);
        expand(values, keyCount, pos);

        keys[pos] = key;
        values[pos] = value;
        keyCount++;
    }

    public void insertKeyAndChild(int key, Node child) {
        // Find insertion position based on key
        int pos = 0;
        while (pos < keyCount && keys[pos] < key) {
            pos++;
        }

        // Shift keys and children
        expand(keys, keyCount, pos);
        expand(children, keyCount + 1, pos + 1);

        // Insert new key and child
        keys[pos] = key;
        children[pos + 1] = child;
        child.setParent(this);
        keyCount++;
    }

    public void insertKeyAndChildren(int key, Node leftChild, Node rightChild) {
        keys[0] = key;
        children[0] = leftChild;
        children[1] = rightChild;
        keyCount = 1;
    }

    public void copyKeysValuesTo(Node dest, int startIndex, int endIndex) {
        int destIndex = 0;
        for (int i = startIndex; i < endIndex; i++) {
            dest.keys[destIndex] = this.keys[i];
            dest.values[destIndex] = this.values[i];
            destIndex++;
        }
        dest.keyCount = destIndex;
    }

    public void copyKeysChildrenTo(Node dest, int startIndex, int endIndex) {
        int destIndex = 0;
        for (int i = startIndex; i < endIndex; i++) {
            dest.keys[destIndex] = this.keys[i];
            destIndex++;
        }

        // Copy children (one more than keys)
        destIndex = 0;
        for (int i = startIndex; i <= endIndex; i++) {
            dest.children[destIndex] = this.children[i];
            destIndex++;
        }
        dest.keyCount = endIndex - startIndex;
    }

    public void updateChildrenParent() {
        for (int i = 0; i <= keyCount; i++) {
            if (children[i] != null) {
                children[i].setParent(this);
            }
        }
    }

    private int findMyPositionInParent() {
        if (parent == null) {
            return -1;
        }

        for (int i = 0; i <= parent.keyCount; i++) {
            if (parent.children[i] == this) {
                return i;
            }
        }

        return -1;
    }
}
