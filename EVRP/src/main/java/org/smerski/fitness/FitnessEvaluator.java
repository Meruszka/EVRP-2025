package org.smerski.fitness;

import org.smerski.domain.DistanceMatrix;
import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.NodeType;

import java.util.List;

/**
 * Abstract class for evaluating the fitness of an {@link Individual} in the context of electric vehicle routing problems.
 * Provides battery simulation logic and requires subclasses to implement the evaluation method.
 *
 * <p>
 * The evaluator uses a {@link DistanceMatrix} to calculate distances between nodes, and considers
 * vehicle energy capacity and consumption for battery simulation.
 * </p>
 *
 * <ul>
 *   <li>{@code distanceMatrix} - Matrix providing distances between nodes.</li>
 *   <li>{@code energyCapacity} - Maximum battery capacity of the vehicle.</li>
 *   <li>{@code energyConsumption} - Energy consumed per unit distance.</li>
 * </ul>
 *
 * <p>
 * The {@link #simulateBatterySmart(List)} method simulates battery usage and charging along a route,
 * accounting for visited charging stations and energy constraints.
 * </p>
 *
 * <p>
 * Subclasses must implement {@link #evaluate(Individual)} to assign fitness values based on simulation results.
 * </p>
 */
public abstract class FitnessEvaluator {
    protected final DistanceMatrix distanceMatrix;
    protected final double energyCapacity;
    protected final double energyConsumption;

    protected FitnessEvaluator(DistanceMatrix distanceMatrix, double energyCapacity, double energyConsumption) {
        this.distanceMatrix = distanceMatrix;
        this.energyCapacity = energyCapacity;
        this.energyConsumption = energyConsumption;
    }

    public abstract void evaluate(Individual individual);

    SimulationResult simulateBatterySmart(List<Node> routeNodes) {
        double battery = energyCapacity;
        double totalDistance = 0.0;
        double totalChargingTime = 0.0;
        boolean violated = false;

        int i = 0;
        while (i < routeNodes.size() - 1) {
            Node fromNode = routeNodes.get(i);

            // Find the next visited node (skip unvisited charging stations)
            int nextIdx = i + 1;
            while (nextIdx < routeNodes.size()) {
                Node nextNode = routeNodes.get(nextIdx);
                if (nextNode.type() != NodeType.STATION || nextNode.visited()) {
                    break;
                }
                nextIdx++;
            }
            if (nextIdx >= routeNodes.size()) break; // No more valid nodes

            Node toNode = routeNodes.get(nextIdx);

            double distance = distanceMatrix.get(fromNode.id(), toNode.id());
            totalDistance += distance;
            battery -= distance * this.energyConsumption;

            // Only charge at visited stations
            if (fromNode.type() == NodeType.STATION && fromNode.visited()) {
                double targetLevel = Math.min(energyCapacity, battery + fromNode.chargeValue());
                totalChargingTime += (targetLevel - battery);
                battery = targetLevel;
            }

            i = nextIdx;
        }

        if (battery < 0) {
            violated = true;
        }

        return new SimulationResult(totalDistance, totalChargingTime, violated);
    }
}
