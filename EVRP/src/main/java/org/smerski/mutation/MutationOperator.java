package org.smerski.mutation;

import org.smerski.domain.Individual;

/**
 * Abstract base class for mutation operators used in evolutionary algorithms.
 * <p>
 * Implementations of this class define specific mutation strategies
 * by providing the logic for mutating an {@link Individual}.
 * </p>
 */
public abstract class MutationOperator {

    public abstract void mutate(Individual individual);

}
