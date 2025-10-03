package org.smerski.mutation;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * InversionMutation is a mutation operator that performs an inversion mutation on a randomly selected route
 * within an individual's genome. The inversion mutation selects a random subsequence of nodes within the route
 * (excluding the first and last node), and reverses the order of nodes in that subsequence.
 *
 * <p>
 * This operator is typically used in evolutionary algorithms for routing problems, such as the Electric Vehicle
 * Routing Problem (EVRP), to introduce diversity into the population by altering the order of nodes in a route.
 * </p>
 *
 * <p>
 * The mutation is only performed if the selected route contains more than three nodes. The start and end indices
 * for the inversion are chosen randomly, and the subsequence between these indices is reversed in-place.
 * </p>
 *
 * @author szymo
 */
public class InversionMutation extends MutationOperator {

    @Override
    public void mutate(Individual individual) {
        Route route = getRandomRoute(individual);
        List<Node> nodes = route.getNodes();

        if (nodes.size() <= 3) return;

        int size = nodes.size() - 1;
        int start = ThreadLocalRandom.current().nextInt(1, size);
        int end = ThreadLocalRandom.current().nextInt(1, size);

        if (start == end) return;

        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        for (int i = 0; i < (end - start + 1) / 2; i++) {
            int left = start + i;
            int right = end - i;
            Node temp = nodes.get(left);
            nodes.set(left, nodes.get(right));
            nodes.set(right, temp);
        }
    }

    private Route getRandomRoute(Individual individual) {
        List<Route> genome = individual.getGenome();
        int randomIndex = ThreadLocalRandom.current()
                .nextInt(genome.size());
        return genome.get(randomIndex);
    }
}
