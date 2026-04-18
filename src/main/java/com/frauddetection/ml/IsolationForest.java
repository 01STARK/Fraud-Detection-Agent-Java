package com.frauddetection.ml;

import java.io.Serializable;
import java.util.*;

public class IsolationForest implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int numTrees;
    private final int sampleSize;
    private final long seed;
    private List<IsolationTree> trees;

    public IsolationForest(int numTrees, int sampleSize, long seed) {
        this.numTrees = numTrees;
        this.sampleSize = sampleSize;
        this.seed = seed;
    }

    public void fit(double[][] data) {
        Random rng = new Random(seed);
        trees = new ArrayList<>(numTrees);
        int maxDepth = (int) Math.ceil(Math.log(sampleSize) / Math.log(2));
        for (int t = 0; t < numTrees; t++) {
            double[][] sample = sample(data, sampleSize, rng);
            trees.add(new IsolationTree(sample, maxDepth, rng));
        }
    }

    // Returns score in [0,1]; higher = more anomalous
    public double score(double[] point) {
        double avg = trees.stream().mapToDouble(t -> t.pathLength(point)).average().orElse(0);
        return Math.pow(2.0, -avg / c(sampleSize));
    }

    private double[][] sample(double[][] data, int size, Random rng) {
        int n = Math.min(size, data.length);
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < data.length; i++) idx.add(i);
        Collections.shuffle(idx, rng);
        double[][] s = new double[n][];
        for (int i = 0; i < n; i++) s[i] = data[idx.get(i)];
        return s;
    }

    static double c(int n) {
        if (n <= 1) return 1.0;
        double h = Math.log(n - 1) + 0.5772156649;
        return 2 * h - (2.0 * (n - 1) / n);
    }

    private static class IsolationTree implements Serializable {
        private static final long serialVersionUID = 1L;
        private final Node root;

        IsolationTree(double[][] data, int maxDepth, Random rng) {
            root = build(data, 0, maxDepth, rng);
        }

        double pathLength(double[] point) {
            return path(root, point, 0);
        }

        private double path(Node node, double[] point, int depth) {
            if (node.isLeaf) return depth + c(node.size);
            return point[node.feature] < node.split
                    ? path(node.left, point, depth + 1)
                    : path(node.right, point, depth + 1);
        }

        private Node build(double[][] data, int depth, int maxDepth, Random rng) {
            if (data.length <= 1 || depth >= maxDepth) return Node.leaf(data.length);
            int f = rng.nextInt(data[0].length);
            double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
            for (double[] row : data) {
                if (row[f] < min) min = row[f];
                if (row[f] > max) max = row[f];
            }
            if (min == max) return Node.leaf(data.length);
            double split = min + rng.nextDouble() * (max - min);
            List<double[]> L = new ArrayList<>(), R = new ArrayList<>();
            for (double[] row : data) (row[f] < split ? L : R).add(row);
            if (L.isEmpty() || R.isEmpty()) return Node.leaf(data.length);
            Node node = new Node();
            node.feature = f;
            node.split = split;
            node.left = build(L.toArray(new double[0][]), depth + 1, maxDepth, rng);
            node.right = build(R.toArray(new double[0][]), depth + 1, maxDepth, rng);
            return node;
        }
    }

    private static class Node implements Serializable {
        private static final long serialVersionUID = 1L;
        boolean isLeaf;
        int size, feature;
        double split;
        Node left, right;

        static Node leaf(int size) {
            Node n = new Node();
            n.isLeaf = true;
            n.size = size;
            return n;
        }
    }
}
