package org.smerski.mutation;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mutation operator that swaps nodes between two different routes within an individual's genome.
 * <p>
 * The operator randomly selects two distinct routes from the individual's genome. If both routes
 * contain more than two nodes, it randomly selects one node (excluding the first and last node,
 * which are typically depot nodes) from each route and swaps them.
 * </p>
 * <p>
 * This mutation is useful in evolutionary algorithms for vehicle routing problems, as it introduces
 * diversity by exchanging customers between routes, potentially leading to better solutions.
 * </p>
 *
 * @author szymo
 */
public class InternalRouteSwap extends MutationOperator {


    @Override
    public void mutate(Individual individual) {
        List<Route> genome = individual.getGenome();
        if (genome.size() < 2) return;

        int routeIdx1 = ThreadLocalRandom.current()
                .nextInt(genome.size());
        int routeIdx2;
        do {
            routeIdx2 = ThreadLocalRandom.current()
                    .nextInt(genome.size());
        } while (routeIdx1 == routeIdx2);

        Route route1 = genome.get(routeIdx1);
        Route route2 = genome.get(routeIdx2);

        List<Node> nodes1 = route1.getNodes();
        List<Node> nodes2 = route2.getNodes();

        if (nodes1.size() > 2 && nodes2.size() > 2) {
            int idx1 = ThreadLocalRandom.current()
                    .nextInt(1, nodes1.size() - 1);
            int idx2 = ThreadLocalRandom.current()
                    .nextInt(1, nodes2.size() - 1);

            Node nodeFromRoute2 = nodes2.get(idx2);
            Node nodeFromRoute1 = nodes1.get(idx1);

            nodes1.set(idx1, nodeFromRoute2);
            nodes2.set(idx2, nodeFromRoute1);
        }
    }
}
