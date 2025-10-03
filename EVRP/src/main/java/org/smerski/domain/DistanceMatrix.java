package org.smerski.domain;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a matrix of distances between nodes, indexed by node IDs.
 * 
 * <p>This class constructs a distance matrix from a list of {@link Node} objects,
 * allowing efficient lookup of the distance between any two nodes by their IDs.
 * It maintains an internal mapping from node IDs to matrix indices.</p>
 *
 * <p>Usage:</p>
 * <pre>
 *     DistanceMatrix dm = new DistanceMatrix(nodes);
 *     double distance = dm.get(fromId, toId);
 * </pre>
 *
 * <ul>
 *   <li>{@code get(int fromId, int toId)}: Returns the distance between two nodes by their IDs.</li>
 *   <li>{@code getSize()}: Returns the number of nodes in the matrix.</li>
 *   <li>{@code toString()}: Returns a string representation of the distance matrix.</li>
 * </ul>
 *
 * <p>Throws {@link IndexOutOfBoundsException} if an invalid node ID is provided to {@code get}.</p>
 */
public class DistanceMatrix {
    private final double[][] matrix;
    private final Map<Integer, Integer> idToIndex;

    public DistanceMatrix(List<Node> nodes) {
        int size = nodes.size();
        matrix = new double[size][size];
        idToIndex = new HashMap<>();
        for (int i = 0; i < size; i++) {
            idToIndex.put(nodes.get(i)
                                  .id(), i);
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                matrix[i][j] = nodes.get(i).distanceTo(nodes.get(j));
            }
        }
    }

    public double get(int fromId, int toId) {
        Integer fromIdx = idToIndex.get(fromId);
        Integer toIdx = idToIndex.get(toId);
        if (fromIdx == null || toIdx == null) {
            throw new IndexOutOfBoundsException(
                "DistanceMatrix.get: fromId=" + fromId + ", toId=" + toId + ", matrix size=" + matrix.length
            );
        }
        return matrix[fromIdx][toIdx];
    }

    public int getSize() {
        return matrix.length;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (double[] row : matrix) {
            for (double value : row) {
                sb.append((int) value).append(" ");
            }
            sb.append("\n");
        }
        sb.append("DistanceMatrix size: ").append(matrix.length).append("\n");
        return sb.toString();
    }
}
