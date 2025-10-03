package org.smerski.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Represents a route consisting of a sequence of nodes, along with its
 * associated distance,
 * fitness value, and punishment status.
 * <p>
 * The Route class is used to model a path taken in a network, typically for
 * optimization
 * or routing problems. It stores the list of nodes visited, the total distance
 * of the route,
 * a fitness score for evaluation purposes, and a flag indicating whether the
 * route has been
 * punished (e.g., for constraint violations).
 * </p>
 */
@Getter
@Setter
public class Route {

    private List<Node> nodes;
    private double distance;
    private double fitness;
    private boolean punished;

    public Route(List<Node> nodes, double distance) {
        this.nodes = nodes;
        this.distance = distance;
    }
}
