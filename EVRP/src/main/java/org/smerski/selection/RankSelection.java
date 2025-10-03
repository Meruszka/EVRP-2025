package org.smerski.selection;

import org.smerski.domain.Individual;

import java.util.Comparator;
import java.util.List;


/**
 * Implements the rank-based selection strategy for evolutionary algorithms.
 * <p>
 * This strategy assigns selection probabilities to individuals based on their rank
 * in the sorted population (by fitness, descending). Higher-ranked individuals have
 * a greater chance of being selected, but all individuals have a non-zero probability.
 * </p>
 *
 * <p>
 * The selection process works as follows:
 * <ul>
 *   <li>Sorts the population by fitness in descending order.</li>
 *   <li>Calculates the total rank sum for probability distribution.</li>
 *   <li>Generates a random value and selects the individual whose cumulative rank
 *       meets or exceeds this value.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Throws {@link IllegalArgumentException} if the population is {@code null} or empty.
 * </p>
 *
 * @author szymo
 */
public class RankSelection implements SelectionStrategy {
    @Override
    public Individual select(List<Individual> population) {
        if (population == null || population.isEmpty()) {
            throw new IllegalArgumentException("Population cannot be null or empty");
        }

        population.sort(Comparator.comparingDouble(Individual::getFitness)
                                .reversed());

        int n = population.size();
        double totalRank = n * (n + 1) / 2.0;

        double randomValue = Math.random() * totalRank;
        double cumulativeRank = 0;

        for (int i = 0; i < n; i++) {
            cumulativeRank += (i + 1);
            if (cumulativeRank >= randomValue) {
                return population.get(i);
            }
        }

        return population.get(n - 1);
    }
}
