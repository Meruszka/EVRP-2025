package org.smerski.selection;

import org.smerski.domain.Individual;

import java.util.List;

/**
 * Represents a strategy for selecting an {@link Individual} from a population.
 * Implementations of this interface define the selection mechanism used in evolutionary algorithms,
 * such as tournament selection, roulette wheel selection, or rank selection.
 */
public interface SelectionStrategy {
    Individual select(List<Individual> population);
}
