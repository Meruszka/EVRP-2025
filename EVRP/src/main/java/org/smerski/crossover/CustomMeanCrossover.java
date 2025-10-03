package org.smerski.crossover;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.NodeType;
import org.smerski.domain.Route;

import java.util.*;


/**
 * CustomMeanCrossover is a crossover operator for evolutionary algorithms solving the Electric Vehicle Routing Problem (EVRP).
 * <p>
 * This operator creates a child individual by combining routes from two parent individuals, aiming to preserve feasible and unpunished routes,
 * ensure all customers are served exactly once, and balance the number of customers across all routes. It also maintains the integrity of depot and station nodes.
 * <p>
 * Main steps of the crossover:
 * <ol>
 *     <li>Inherit non-punished routes from parents, otherwise select randomly.</li>
 *     <li>Ensure all customers from both parents are present in the child, without duplication.</li>
 *     <li>Balance the number of customers in each route (difference at most 1), while preserving station nodes.</li>
 *     <li>Guarantee each route starts and ends with a depot node.</li>
 *     <li>Handle edge cases such as empty routes by redistributing customers.</li>
 * </ol>
 * <p>
 * Helper methods:
 * <ul>
 *     <li>{@code evenOutRoutesWithStations(List<Route> routes)}: Balances customer distribution across routes, preserving stations.</li>
 *     <li>{@code isNotPunished(Route route)}: Checks if a route is not punished.</li>
 *     <li>{@code cloneRoute(Route route)}: Creates a deep copy of a route.</li>
 * </ul>
 * <p>
 * This operator is designed to maintain feasibility and diversity in the population, while respecting problem-specific constraints.
 */
public class CustomMeanCrossover implements CrossoverOperator {

    @Override
    public Individual crossover(Individual parent1, Individual parent2) {
        List<Route> genome1 = parent1.getGenome();
        List<Route> genome2 = parent2.getGenome();
        List<Route> childGenome = new ArrayList<>();
        Random rand = new Random();

        // 1. Inherit routes from parents, preferring non-punished ones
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

        // 3. Count customers in child routes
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
            if (count == 0) missingClients.add(client);
            if (count > 1) duplicatedClients.add(client);
        }

        // 5. Remove duplicated clients from routes (keep one occurrence)
        for (Node dup : duplicatedClients) {
            int left = 1;
            for (Route r : childGenome) {
                List<Node> nodes = r.getNodes();
                for (Iterator<Node> it = nodes.iterator(); it.hasNext(); ) {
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
                    if (n.type() == NodeType.CUSTOMER) clients++;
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
                        if (n.type() == NodeType.CUSTOMER) clients++;
                    }
                    if (clients > maxClients) {
                        maxClients = clients;
                        donor = other;
                    }
                }
                if (donor != null) {
                    // Move one customer
                    for (Iterator<Node> it = donor.getNodes()
                            .iterator(); it.hasNext(); ) {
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
                                .iterator(); it.hasNext(); ) {
                            Node n = it.next();
                            if (n.type() == NodeType.CUSTOMER) {
                                r.getNodes()
                                        .add(n);
                                it.remove();
                                break;
                            }
                        }
                        if (!r.getNodes()
                                .isEmpty()) break;
                    }
                }
            }
        }

        // 9. Find depot (start/end point) in parent genomes
        Node depot = null;
        outer:
        for (Route r : parent1.getGenome()) {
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
                if (depot != null) break;
            }
        }

        // 10. Ensure each route starts and ends with the depot
        if (depot != null) {
            for (Route r : childGenome) {
                List<Node> nodes = r.getNodes();
                // Remove all occurrences of depot except for the beginning and end, DO NOT remove stations
                nodes.removeIf(n -> n.type() == NodeType.DEPOT);
                // Add depot to the beginning and end
                nodes.add(0, depot);
                nodes.add(depot);
            }
        }

        // 11. Even out the number of customers in routes (max difference 1), keeping stations on routes
        evenOutRoutesWithStations(childGenome);

        // 12. Ensure each route starts and ends with the depot (again, after any changes)
        if (depot != null) {
            for (Route r : childGenome) {
                List<Node> nodes = r.getNodes();
                // Remove all occurrences of depot except for the beginning and end, DO NOT remove stations
                nodes.removeIf(n -> n.type() == NodeType.DEPOT);
                nodes.add(0, depot);
                nodes.add(depot);
            }
        }

        return new Individual(childGenome);
    }

    /**
     * Even out the number of customers in each route (max difference 1), keeping stations on routes.
     * Move customers from the longest routes to the shortest, without touching the stations.
     */
    private void evenOutRoutesWithStations(List<Route> routes) {
        // Collect customers and stations separately for each route
        List<List<Node>> clientLists = new ArrayList<>();
        List<List<Node>> stationLists = new ArrayList<>();
        for (Route r : routes) {
            List<Node> clients = new ArrayList<>();
            List<Node> stations = new ArrayList<>();
            for (Node n : r.getNodes()) {
                if (n.type() == NodeType.CUSTOMER) {
                    clients.add(n);
                } else if (n.type() == NodeType.STATION) {
                    stations.add(n);
                }
            }
            clientLists.add(clients);
            stationLists.add(stations);
        }

        int totalClients = clientLists.stream()
                .mapToInt(List::size)
                .sum();
        int numRoutes = routes.size();
        int minClients = totalClients / numRoutes;
        int maxClients = minClients + (totalClients % numRoutes == 0 ? 0 : 1);

        // Move customers from the longest routes to the shortest
        boolean changed;
        do {
            changed = false;
            int maxIdx = -1, minIdx = -1;
            int maxCount = Integer.MIN_VALUE, minCount = Integer.MAX_VALUE;
            for (int i = 0; i < clientLists.size(); i++) {
                int size = clientLists.get(i)
                        .size();
                if (size > maxCount) {
                    maxCount = size;
                    maxIdx = i;
                }
                if (size < minCount) {
                    minCount = size;
                    minIdx = i;
                }
            }
            if (maxCount > maxClients || (maxCount - minCount) > 1) {
                if (!clientLists.get(maxIdx)
                        .isEmpty()) {
                    Node moved = clientLists.get(maxIdx)
                            .remove(0);
                    clientLists.get(minIdx)
                            .add(moved);
                    changed = true;
                }
            }
        } while (changed);

        // Update child routes: keep original station order on the route
        for (int i = 0; i < routes.size(); i++) {
            Route r = routes.get(i);
            List<Node> newNodes = new ArrayList<>();
            // Add customers (after balancing)
            newNodes.addAll(clientLists.get(i));
            // Add stations in original order and positions (if you want to keep exact positions, this requires more advanced logic)
            newNodes.addAll(stationLists.get(i));
            r.setNodes(newNodes);
        }
    }

   
    /**
     * Checks if the given route is not punished.
     *
     * @param route the {@link Route} to check
     * @return {@code true} if the route is not punished; {@code false} otherwise
     */
    private boolean isNotPunished(Route route) {
        return !route.isPunished();
    }

    
    /**
     * Creates a deep copy of the given {@link Route} object.
     * The cloned route will have a new list of nodes and the same distance value as the original.
     *
     * @param route the {@link Route} to be cloned
     * @return a new {@link Route} instance with copied nodes and distance
     */
    private Route cloneRoute(Route route) {
        return new Route(new ArrayList<>(route.getNodes()), route.getDistance());
    }
}
