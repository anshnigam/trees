package com.anshnigam.trees;

import java.util.List;
import java.util.NoSuchElementException;

public interface Tree {
    void put(int key, int value);
    int get(int key) throws NoSuchElementException;
    List<Integer> get(int lowerBound, int upperBound) throws IllegalArgumentException;
    int delete(int key) throws NoSuchElementException;
}
