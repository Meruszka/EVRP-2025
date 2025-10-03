package org.smerski.mutation;

import org.smerski.domain.Individual;
import org.smerski.domain.NodeType;

import java.util.Random;

/**
 * Mutation operator that modifies the charge values of station nodes within an individual's genome.
 * <p>
 * For each station node in every route of the individual's genome, this operator randomly decides to either:
 * <ul>
 *     <li>Assign a new charge value between {@code MIN_CHARGE} and {@code MAX_CHARGE}, or</li>
 *     <li>Flip the visited status of the node.</li>
 * </ul>
 * This introduces variability in the charging behavior of stations, which can be useful for evolutionary algorithms
 * dealing with electric vehicle routing problems.
 */
public class ChargeMutation extends MutationOperator {

    private static final double MIN_CHARGE = 50.0;
    private static final double MAX_CHARGE = 100.0;
    private final Random random = new Random();

    @Override
    public void mutate(Individual individual) {
        individual.getGenome()
                .forEach(route -> route.getNodes()
                        .stream()
                        .filter(node -> node != null && node.type() == NodeType.STATION)
                        .forEach(node -> {
                            if (random.nextBoolean()) {
                                double newCharge = MIN_CHARGE + (MAX_CHARGE - MIN_CHARGE) * random.nextDouble();
                                node.setChargeValue(newCharge);
                            } else {
                                node.flipVisited();
                            }
                        }));
    }
}