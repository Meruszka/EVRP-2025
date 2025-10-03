package org.smerski.fitness;

import org.smerski.domain.DistanceMatrix;
import org.smerski.domain.Individual;
import org.smerski.domain.Route;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates the fitness of an {@link Individual} based on the total distance traveled
 * across all routes in its genome, considering battery constraints and energy consumption.
 * <p>
 * The fitness is calculated as the sum of distances for all routes. If all routes violate
 * the battery range, the fitness is penalized by multiplying by 10 and the individual is marked as punished.
 * If none of the routes violate the range, the fitness is rewarded by dividing by 5.
 * Each route is also marked as punished if it violates the battery range.
 * </p>
 *
 * @see FitnessEvaluator
 * @see Individual
 * @see Route
 * @see DistanceMatrix
 */
public class DistanceFitnessEvaluator extends FitnessEvaluator {
    public DistanceFitnessEvaluator(DistanceMatrix distanceMatrix, double energyCapacity,
                                    double energyConsumption) {
        super(distanceMatrix, energyCapacity, energyConsumption);
    }

    @Override
    public void evaluate(Individual individual) {
        List<Route> genome = individual.getGenome();
        double totalDistance = 0.0;
        List<Boolean> violatesRange = new ArrayList<>();

        for (Route route : genome) {
            SimulationResult result = simulateBatterySmart(route.getNodes());
            totalDistance += result.totalDistance;
            if (result.violatesRange) {
                violatesRange.add(true);
            } else {
                violatesRange.add(false);
            }
        }

        for (int index = 0; index < violatesRange.size(); index++) {
            individual.getGenome()
                    .get(index)
                    .setPunished(violatesRange.get(index));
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
        individual.setFitness(fitness);
        individual.setDistance(totalDistance);
    }
}
