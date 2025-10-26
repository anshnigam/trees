package com.anshnigam.trees.bplustree.util;

import com.anshnigam.trees.bplustree.Node;

public class NodeArrayUtils {

    public static void shrink(int[] array, final int numberOfItems, int omissionIndex) {
        while (omissionIndex < numberOfItems) {
            array[omissionIndex] = array[omissionIndex + 1];
            omissionIndex++;
        }
    }

    public static void shrink(Node[] array, int omissionIndex) {
        while (omissionIndex < array.length && array[omissionIndex] != null) {
            array[omissionIndex] = array[omissionIndex + 1];
            omissionIndex++;
        }
        array[omissionIndex -1] = null;
    }

    public static void expand(int[] array, final int numberOfItems, int expansionIndex) {
        for (int i = numberOfItems - 1 ; i >= expansionIndex ; i--) {
            array[i + 1] = array[i];
        }
    }

    public static void expand(Node[] array, int numberOfItems, int expansionIndex) {
        for (int i = numberOfItems - 1; i >= expansionIndex; i--) {
            array[i + 1] = array[i];
        }
    }
}
