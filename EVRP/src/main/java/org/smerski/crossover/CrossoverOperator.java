package org.smerski.crossover;

import org.smerski.domain.Individual;

public interface CrossoverOperator {
    
    /**
     * Performs a crossover operation between two parent individuals to produce a new offspring individual.
     *
     * @param parent1 the first parent individual
     * @param parent2 the second parent individual
     * @return a new Individual resulting from the crossover of parent1 and parent2
     */
    Individual crossover(Individual parent1, Individual parent2);
}
