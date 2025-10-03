package org.smerski.domain;

import java.util.Objects;

/**
 * Represents a node in the EVRP domain, which can be a station or another type.
 * Each node has a unique identifier, coordinates (x, y), a type, a visited flag, and a charge value.
 * <p>
 * The class provides methods for calculating distance to another node, flipping the visited state,
 * setting the charge value (only for stations), and cloning the node.
 * </p>
 *
 * <ul>
 *   <li><b>id</b>: Unique identifier for the node.</li>
 *   <li><b>x, y</b>: Coordinates of the node.</li>
 *   <li><b>type</b>: The type of the node (e.g., STATION).</li>
 *   <li><b>visited</b>: Indicates whether the node has been visited.</li>
 *   <li><b>chargeValue</b>: The charge value of the node (only relevant for stations).</li>
 * </ul>
 *
 * <p>
 * Implements {@link Cloneable} for deep copying.
 * </p>
 */
public final class Node implements Cloneable {
    private final int id;
    private final double x;
    private final double y;
    private NodeType type;
    private boolean visited;
    private double chargeValue;

    public Node(int id, double x, double y, NodeType type) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.type = type;
        this.visited = true;
        this.chargeValue = 100; // Random charge value between 0 and 100
    }

    public double distanceTo(Node other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public int id() {
        return id;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public NodeType type() {
        return type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public void flipVisited() {
        this.visited = !this.visited;
    }

    public void setChargeValue(double chargeValue) {
        if (type == NodeType.STATION) {
            this.chargeValue = chargeValue;
        }
    }

    public boolean visited() {
        return visited;
    }

    public double chargeValue() {
        return chargeValue;
    }

    @Override
    public Node clone() {
        try {
            Node cloned = (Node) super.clone();
            cloned.type = this.type;
            cloned.visited = this.visited;
            cloned.chargeValue = this.chargeValue;
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(); // Can't happen
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Node) obj;
        return this.id == that.id &&
                Double.doubleToLongBits(this.x) == Double.doubleToLongBits(that.x) &&
                Double.doubleToLongBits(this.y) == Double.doubleToLongBits(that.y) &&
                Objects.equals(this.type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, x, y, type);
    }

    @Override
    public String toString() {
        return String.format("(%f, %f)", x, y);
    }


}
