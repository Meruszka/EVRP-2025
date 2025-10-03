package org.smerski.population;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.NodeType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Abstract class responsible for generating populations of individuals for evolutionary algorithms
 * in the context of Electric Vehicle Routing Problems (EVRP).
 * <p>
 * This class manages the depot, customers, and charging stations extracted from a list of nodes,
 * and provides utility methods for filtering nodes by type. Subclasses must implement the
 * {@link #generate(int)} method to create a population of individuals.
 * </p>
 *
 * <p>
 * Fields:
 * <ul>
 *   <li>{@code depot} - The depot node from which vehicles start and end their routes.</li>
 *   <li>{@code customers} - List of customer nodes to be visited.</li>
 *   <li>{@code chargingStations} - List of charging station nodes available for vehicles.</li>
 *   <li>{@code vehicleCount} - Number of vehicles available for routing.</li>
 *   <li>{@code random} - Random number generator for stochastic operations.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Constructor:
 * <ul>
 *   <li>{@code PopulationGenerator(List<Node> allNodes, int vehicleCount)} - Initializes the generator
 *   by extracting the depot, customers, and charging stations from the provided node list.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Abstract Methods:
 * <ul>
 *   <li>{@code List<Individual> generate(int size)} - Generates a population of individuals of the specified size.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Protected Utility Methods:
 * <ul>
 *   <li>{@code Node findDepot(List<Node> nodes)} - Finds and returns the depot node from the list.</li>
 *   <li>{@code List<Node> filterByType(List<Node> nodes, NodeType type)} - Filters nodes by the specified type.</li>
 * </ul>
 * </p>
 */
public abstract class PopulationGenerator {
    protected final Node depot;
    protected final List<Node> customers;
    protected final List<Node> chargingStations;
    protected final int vehicleCount;
    protected final Random random = new Random();

    public PopulationGenerator(List<Node> allNodes, int vehicleCount) {
        this.vehicleCount = vehicleCount;
        this.depot = findDepot(allNodes);
        this.customers = filterByType(allNodes, NodeType.CUSTOMER);
        this.chargingStations = filterByType(allNodes, NodeType.STATION);
    }

    public abstract List<Individual> generate(int size);

    protected Node findDepot(List<Node> nodes) {
        return nodes.stream()
                .filter(n -> n.type() == NodeType.DEPOT)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Brak wierzchołka typu DEPOT"));
    }

    protected List<Node> filterByType(List<Node> nodes, NodeType type) {
        List<Node> result = new ArrayList<>();
        for (Node node : nodes) {
            if (node.type() == type) {
                result.add(node);
            }
        }
        return result;
    }
}
