package org.smerski.population;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * RandomPopulationGenerator is responsible for generating a population of Individuals
 * for evolutionary algorithms in the context of Electric Vehicle Routing Problems (EVRP).
 * <p>
 * It randomly shuffles the list of customers and charging stations, then divides them
 * among a specified number of vehicles, creating routes that start and end at the depot.
 * Each route's total distance is calculated, and the resulting genome (set of routes)
 * forms an Individual in the population.
 * </p>
 *
 * <p>
 * Usage:
 * <ul>
 *   <li>Instantiate with a list of all nodes and the number of vehicles.</li>
 *   <li>Call {@link #generate(int)} to produce a population of Individuals.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Note: The randomness is controlled by the inherited {@code random} field.
 * </p>
 */
public class RandomPopulationGenerator extends PopulationGenerator {
    public RandomPopulationGenerator(List<Node> allNodes, int vehicleCount) {
        super(allNodes, vehicleCount);
    }

    @Override
    public List<Individual> generate(int populationSize) {
        List<Individual> population = new ArrayList<>();

        for (int i = 0; i < populationSize; i++) {
            // Połącz klientów i stacje, przetasuj
            List<Node> shuffled = new ArrayList<>();
            shuffled.addAll(customers);
            shuffled.addAll(chargingStations);
            Collections.shuffle(shuffled, random);

            // Podziel na N tras (pojazdów)
            List<Route> genome = new ArrayList<>();
            int perRoute = (int) Math.ceil((double) shuffled.size() / vehicleCount);

            for (int v = 0; v < vehicleCount; v++) {
                List<Node> routeNodes = new ArrayList<>();
                routeNodes.add(depot);

                int from = v * perRoute;
                int to = Math.min(from + perRoute, shuffled.size());
                for (int j = from; j < to; j++) {
                    routeNodes.add(shuffled.get(j));
                }

                routeNodes.add(depot);
                if (routeNodes.size() > 2) {
                    double distance = 0.0;
                    for (int k = 1; k < routeNodes.size(); k++) {
                        distance += routeNodes.get(k - 1)
                                .distanceTo(routeNodes.get(k));
                    }
                    genome.add(new Route(routeNodes, distance));
                }
            }

            population.add(new Individual(genome));
        }

        return population;
    }
}
