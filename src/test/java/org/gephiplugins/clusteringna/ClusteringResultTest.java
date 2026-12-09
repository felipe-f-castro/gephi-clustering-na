package org.gephiplugins.clusteringna;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.CancellationException;

/** Dependency-free test entry point: run this class's main method. */
public final class ClusteringResultTest {
    public static void main(String[] args) {
        emptyAndSingleNeighbor();
        triangleWithLeafAndOpenWedge();
        directedTransitiveAndReciprocalArcs();
        compareRandomSnapshotsWithDefinition();
        recomputeChangedSnapshot();
        largeStar();
        cancellation();
        System.out.println("ClusteringResult tests passed");
    }

    private static void emptyAndSingleNeighbor() {
        expect(new int[0][], false);
        expect(new int[][] { {0}, {2, 2, 1}, {1}, null }, true,
                Double.NaN, Double.NaN, Double.NaN, Double.NaN);
    }

    private static void triangleWithLeafAndOpenWedge() {
        // Triangle 0-1-2, two additional neighbors of 0, a leaf on 3, and isolate 6.
        expect(new int[][] { {0, 1, 1, 2, 3, 4}, {0, 2}, {1}, {5}, {}, {}, {} }, false,
                1.0 / 6.0, 1, 1, 0, Double.NaN, Double.NaN, Double.NaN);
    }

    private static void directedTransitiveAndReciprocalArcs() {
        expect(new int[][] { {1, 2}, {2}, {} }, true, 0.5, 0.5, 0.5);
        expect(new int[][] { {1, 1, 2, 0}, {0, 2}, {} }, true, 0.5, 0.5, 1);
        expect(new int[][] { {1, 2}, {0, 2}, {0, 1} }, true, 1, 1, 1);
    }

    private static void compareRandomSnapshotsWithDefinition() {
        Random random = new Random(1964);
        for (int run = 0; run < 250; run++) {
            int size = 1 + random.nextInt(18);
            int[][] outgoing = new int[size][];
            boolean[][] arcs = new boolean[size][size];
            for (int source = 0; source < size; source++) {
                outgoing[source] = new int[random.nextInt(size * 2)];
                for (int index = 0; index < outgoing[source].length; index++) {
                    int target = random.nextInt(size);
                    outgoing[source][index] = target;
                    if (source != target) {
                        arcs[source][target] = true;
                    }
                }
            }
            for (boolean directed : new boolean[] {false, true}) {
                double[] expected = new double[size];
                for (int node = 0; node < size; node++) {
                    int degree = 0;
                    int links = 0;
                    for (int a = 0; a < size; a++) {
                        if (arcs[node][a] || arcs[a][node]) {
                            degree++;
                            for (int b = 0; b < size; b++) {
                                boolean neighbor = arcs[node][b] || arcs[b][node];
                                boolean linked = arcs[a][b] || (!directed && arcs[b][a]);
                                if (neighbor && linked) {
                                    links++;
                                }
                            }
                        }
                    }
                    expected[node] = degree < 2 ? Double.NaN : (double) links / (degree * (degree - 1));
                }
                expect(outgoing, directed, expected);
            }
        }
    }

    private static void recomputeChangedSnapshot() {
        int[][] snapshot = { {1, 2}, {2}, {} };
        expect(snapshot, false, 1, 1, 1);
        snapshot[1] = null;
        expect(snapshot, false, 0, Double.NaN, Double.NaN);
    }

    private static void largeStar() {
        int size = 100_001;
        int[][] star = new int[size][];
        star[0] = new int[size - 1];
        Arrays.setAll(star[0], index -> index + 1);
        ClusteringResult result = ClusteringResult.compute(star, false, () -> false);
        checkValue(result.value(0), 0);
        checkValue(result.value(size - 1), Double.NaN);
        checkValue(result.average(), 0);
        if (result.definedCount() != 1) {
            throw new AssertionError("Only the star center has two or more neighbors");
        }
    }

    private static void cancellation() {
        int[] checks = {0};
        try {
            ClusteringResult.compute(new int[][] { {1, 2}, {2}, {} }, true, () -> ++checks[0] == 3);
            throw new AssertionError("CancellationException expected");
        } catch (CancellationException expected) {
            // The metric stopped with no partial result.
        }
    }

    private static void expect(int[][] graph, boolean directed, double... expected) {
        ClusteringResult result = ClusteringResult.compute(graph, directed, () -> false);
        int count = 0;
        double sum = 0;
        for (int i = 0; i < expected.length; i++) {
            checkValue(result.value(i), expected[i]);
            if (!Double.isNaN(expected[i])) {
                sum += expected[i];
                count++;
            }
        }
        if (count != result.definedCount()) {
            throw new AssertionError("Expected " + count + " defined nodes, got " + result.definedCount());
        }
        checkValue(result.average(), count == 0 ? Double.NaN : sum / count);
    }

    private static void checkValue(double actual, double expected) {
        if (!(Double.compare(actual, expected) == 0 || Math.abs(actual - expected) < 1e-12)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
