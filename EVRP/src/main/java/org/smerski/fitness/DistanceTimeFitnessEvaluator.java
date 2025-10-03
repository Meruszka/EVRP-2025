package org.smerski.fitness;

import org.smerski.domain.DistanceMatrix;
import org.smerski.domain.Individual;
import org.smerski.domain.Route;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates the fitness of an {@link Individual} based on the total distance traveled and total time taken,
 * considering battery constraints and charging times for electric vehicles.
 * <p>
 * The fitness is calculated as the sum of the total distance and total time (including charging and travel time).
 * If all routes violate the battery range, a penalty is applied by multiplying the fitness by 10 and marking
 * the individual as punished. If none of the routes violate the range, the fitness is reduced by dividing by 5.
 * </p>
 *
 * <ul>
 *   <li><b>AVG_SPEED</b>: Average speed used to convert distance to travel time (in km/h).</li>
 *   <li><b>evaluate</b>: Calculates fitness, distance, and punishment status for the given individual.</li>
 * </ul>
 *
 * @param distanceMatrix The matrix representing distances between nodes.
 * @param energyCapacity The energy capacity of the vehicle.
 * @param energyConsumption The energy consumption per unit distance.
 */
public class DistanceTimeFitnessEvaluator extends FitnessEvaluator {

    private static final double AVG_SPEED = 60.0; // Average speed in km/h

    public DistanceTimeFitnessEvaluator(DistanceMatrix distanceMatrix, double energyCapacity,
                                        double energyConsumption) {
        super(distanceMatrix, energyCapacity, energyConsumption);
    }

    @Override
    public void evaluate(Individual individual) {
        List<Route> genome = individual.getGenome();
        double totalDistance = 0.0;
        double totalTime = 0.0;
        List<Boolean> violatesRange = new ArrayList<>();

        for (Route route : genome) {
            SimulationResult result = simulateBatterySmart(route.getNodes());
            totalDistance += result.totalDistance;
            totalTime += result.totalChargingTime;
            if (result.violatesRange) {
                violatesRange.add(true);
            } else {
                violatesRange.add(false);
            }
        }

        double fitness = totalDistance;
        if (violatesRange.stream()
                .allMatch(v -> v)) {
            fitness *= 10.0;
            individual.setPunished(true);
        }
        if (violatesRange.stream()
                .noneMatch(v -> v)) {
            fitness /= 5.0;
        }

        totalTime += totalDistance / AVG_SPEED;
        fitness += totalTime;

        individual.setFitness(fitness);
        individual.setDistance(totalDistance);
    }
}
