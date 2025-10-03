package org.smerski.selection;

import org.smerski.domain.Individual;

import java.util.List;
import java.util.Random;


/**
 * Implements the tournament selection strategy for evolutionary algorithms.
 * <p>
 * In tournament selection, a subset of individuals from the population is randomly chosen,
 * and the individual with the best fitness (lowest value) among them is selected.
 * The tournament size is determined as the maximum of 2 and one-tenth of the population size.
 * </p>
 *
 * <p>
 * Usage:
 * <ul>
 *   <li>Randomly selects {@code tournamentSize} individuals from the population.</li>
 *   <li>Returns the individual with the lowest fitness value among the selected candidates.</li>
 * </ul>
 * </p>
 */
public class TournamentSelection implements SelectionStrategy {
    @Override
    public Individual select(List<Individual> population) {
        int tournamentSize = Math.max(2, population.size() / 10);
        Random rand = new Random();
        Individual best = null;
        for (int i = 0; i < tournamentSize; i++) {
            Individual candidate = population.get(rand.nextInt(population.size()));
            if (best == null || candidate.getFitness() < best.getFitness()) {
                best = candidate;
            }
        }
        return best;
    }
}
