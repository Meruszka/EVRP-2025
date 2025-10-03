package org.smerski.crossover;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.NodeType;
import org.smerski.domain.Route;

import java.util.*;

/**
 * CustomCrossover implements a specialized crossover operator for evolutionary algorithms
 * in the context of vehicle routing problems (EVRP). This operator combines two parent individuals
 * to produce a child individual by inheriting and repairing routes, ensuring all customers are served
 * exactly once and each route starts and ends at the depot.
 * <p>
 * The crossover process involves:
 * <ul>
 *   <li>Initial route inheritance based on punishment status and random selection.</li>
 *   <li>Repairing the child genome to ensure all customers are present and no duplicates exist.</li>
 *   <li>Redistributing customers to avoid empty routes.</li>
 *   <li>Ensuring each route starts and ends with the depot node.</li>
 * </ul>
 * Helper methods are provided to check route punishment status and to clone routes.
 * <p>
 * This operator is designed to maintain feasibility and diversity in the population
 * during the evolutionary process.
 */
public class CustomCrossover implements CrossoverOperator {

    @Override
    public Individual crossover(Individual parent1, Individual parent2) {
        List<Route> genome1 = parent1.getGenome();
        List<Route> genome2 = parent2.getGenome();
        List<Route> childGenome = new ArrayList<>();
        Random rand = new Random();

        // 1. Initial route inheritance
        for (int i = 0; i < Math.min(genome1.size(), genome2.size()); i++) {
            Route r1 = genome1.get(i);
            Route r2 = genome2.get(i);

            Route chosen;
            // If the route from parent1 is not punished, choose it
            if (!parent1.isPunished() && isNotPunished(r1)) {
                chosen = r1;
            }
            // If the route from parent2 is not punished, choose it
            else if (!parent2.isPunished() && isNotPunished(r2)) {
                chosen = r2;
            }
            // Otherwise, randomly choose a route from parent 1 or 2
            else {
                chosen = rand.nextBoolean() ? r1 : r2;
            }

            // If the chosen route is empty, try to use an alternative or create one with a random customer
            if (chosen.getNodes() == null || chosen.getNodes()
                    .isEmpty()) {
                Route alt = (chosen == r1) ? r2 : r1;
                if (alt.getNodes() != null && !alt.getNodes()
                        .isEmpty()) {
                    chosen = alt;
                } else {
                    List<Node> fallbackNodes = new ArrayList<>();
                    if (r1.getNodes() != null && !r1.getNodes()
                            .isEmpty()) {
                        fallbackNodes.add(r1.getNodes()
                                .get(rand.nextInt(r1.getNodes()
                                        .size())));
                    } else if (r2.getNodes() != null && !r2.getNodes()
                            .isEmpty()) {
                        fallbackNodes.add(r2.getNodes()
                                .get(rand.nextInt(r2.getNodes()
                                        .size())));
                    }
                    childGenome.add(new Route(fallbackNodes, 0));
                    continue;
                }
            }

            childGenome.add(cloneRoute(chosen));
        }

        // 2. Collect all customers from both parents
        Set<Node> allClients = new HashSet<>();
        for (Route r : genome1) {
            for (Node n : r.getNodes()) {
                if (n.type() == NodeType.CUSTOMER) {
                    allClients.add(n);
                }
            }
        }
        for (Route r : genome2) {
            for (Node n : r.getNodes()) {
                if (n.type() == NodeType.CUSTOMER) {
                    allClients.add(n);
                }
            }
        }

        // 3. Count customers in the child routes
        Map<Node, Integer> clientCount = new HashMap<>();
        for (Route r : childGenome) {
            for (Node n : r.getNodes()) {
                if (n.type() == NodeType.CUSTOMER) {
                    clientCount.put(n, clientCount.getOrDefault(n, 0) + 1);
                }
            }
        }

        // 4. Find missing and duplicated clients
        Set<Node> missingClients = new HashSet<>();
        Set<Node> duplicatedClients = new HashSet<>();
        for (Node client : allClients) {
            int count = clientCount.getOrDefault(client, 0);
            if (count == 0)
                missingClients.add(client);
            if (count > 1)
                duplicatedClients.add(client);
        }

        // 5. Remove duplicated clients from routes (keep one occurrence)
        for (Node dup : duplicatedClients) {
            int left = 1;
            for (Route r : childGenome) {
                List<Node> nodes = r.getNodes();
                for (Iterator<Node> it = nodes.iterator(); it.hasNext();) {
                    Node n = it.next();
                    if (n.type() == NodeType.CUSTOMER && n.equals(dup)) {
                        if (left > 0) {
                            left--;
                        } else {
                            it.remove();
                        }
                    }
                }
            }
        }

        // 6. Add missing clients to routes with the fewest clients
        for (Node missing : missingClients) {
            Route minRoute = null;
            int minClients = Integer.MAX_VALUE;
            for (Route r : childGenome) {
                int clients = 0;
                for (Node n : r.getNodes()) {
                    if (n.type() == NodeType.CUSTOMER)
                        clients++;
                }
                if (clients < minClients) {
                    minClients = clients;
                    minRoute = r;
                }
            }
            if (minRoute != null) {
                minRoute.getNodes()
                        .add(missing);
            }
        }

        // 7. Ensure no route is empty (move a customer from the longest route)
        for (Route r : childGenome) {
            if (r.getNodes()
                    .isEmpty()) {
                // Find the route with the most customers
                Route donor = null;
                int maxClients = 0;
                for (Route other : childGenome) {
                    int clients = 0;
                    for (Node n : other.getNodes()) {
                        if (n.type() == NodeType.CUSTOMER)
                            clients++;
                    }
                    if (clients > maxClients) {
                        maxClients = clients;
                        donor = other;
                    }
                }
                if (donor != null) {
                    // Move one customer
                    for (Iterator<Node> it = donor.getNodes()
                            .iterator(); it.hasNext();) {
                        Node n = it.next();
                        if (n.type() == NodeType.CUSTOMER) {
                            r.getNodes()
                                    .add(n);
                            it.remove();
                            break;
                        }
                    }
                }
            }
        }

        // 8. Final check: if any route is still empty, create it with a random customer from other routes
        for (Route r : childGenome) {
            if (r.getNodes()
                    .isEmpty()) {
                for (Route donor : childGenome) {
                    if (donor != r) {
                        for (Iterator<Node> it = donor.getNodes()
                                .iterator(); it.hasNext();) {
                            Node n = it.next();
                            if (n.type() == NodeType.CUSTOMER) {
                                r.getNodes()
                                        .add(n);
                                it.remove();
                                break;
                            }
                        }
                        if (!r.getNodes()
                                .isEmpty())
                            break;
                    }
                }
            }
        }

        // 9. Find the depot (start/end point) in the parent genomes
        Node depot = null;
        outer: for (Route r : parent1.getGenome()) {
            for (Node n : r.getNodes()) {
                if (n.type() == NodeType.DEPOT) {
                    depot = n;
                    break outer;
                }
            }
        }
        if (depot == null) {
            for (Route r : parent2.getGenome()) {
                for (Node n : r.getNodes()) {
                    if (n.type() == NodeType.DEPOT) {
                        depot = n;
                        break;
                    }
                }
                if (depot != null)
                    break;
            }
        }

        // 10. Ensure each route starts and ends with the depot
        if (depot != null) {
            for (Route r : childGenome) {
                List<Node> nodes = r.getNodes();
                // Remove all occurrences of depot except for the beginning and end
                nodes.removeIf(n -> n.type() == NodeType.DEPOT);
                // Add depot to the beginning and end
                nodes.addFirst(depot);
                nodes.add(depot);
            }
        }

        return new Individual(childGenome);
    }

   
    /**
     * Checks if the specified {@link Route} is not punished.
     * <p>
     * This method returns {@code true} if the route has not been marked as punished,
     * otherwise returns {@code false}.
     *
     * @param route the {@link Route} to check
     * @return {@code true} if the route is not punished, {@code false} otherwise
     */
    private boolean isNotPunished(Route route) {
        return !route.isPunished();
    }

    
    /**
     * Creates a deep copy of the given {@link Route} object.
     * The cloned route will have a new list of nodes and the same distance as the original.
     *
     * @param route the {@link Route} to clone
     * @return a new {@link Route} instance with copied nodes and distance
     */
    private Route cloneRoute(Route route) {
        return new Route(new ArrayList<>(route.getNodes()), route.getDistance());
    }
}
