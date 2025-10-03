package org.smerski.crossover;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;

import java.util.*;

/**
 * Implements the Order Crossover (OX) operator for evolutionary algorithms, specifically for vehicle routing problems.
 * The OX crossover works as follows:
 * <ol>
 *   <li>Selects a random route (excluding depots) from the first parent.</li>
 *   <li>Initializes child routes, copying the selected route and removing its nodes from the corresponding route in the second parent.</li>
 *   <li>Adds missing nodes from the second parent's selected route to the child's selected route, preserving order and uniqueness.</li>
 *   <li>Ensures all nodes from both parents are present in the child by adding any missing nodes to random routes.</li>
 *   <li>Restores depot nodes at the start and end of each route, and calculates route distances.</li>
 * </ol>
 * This operator maintains feasibility and diversity in the offspring by combining routes from both parents while avoiding duplicate nodes.
 */
public class OXCrossover implements CrossoverOperator {
    private final Random rand = new Random();

    @Override
    public Individual crossover(Individual parent1, Individual parent2) {
    List<Route> genome1 = parent1.getGenome();
    List<Route> genome2 = parent2.getGenome();
    int vehicleCount = genome1.size();
    int vehicleCount2 = genome2.size();
    int minVehicleCount = Math.min(vehicleCount, vehicleCount2);
    int selectedIndex = rand.nextInt(minVehicleCount);
    if (selectedIndex >= vehicleCount) selectedIndex = vehicleCount - 1;
    if (selectedIndex >= vehicleCount2) selectedIndex = vehicleCount2 - 1;

        // 1. Copy the selected route from parent1 (excluding depots)
        List<Node> selectedRouteNodes = new ArrayList<>();
        if (selectedIndex < genome1.size()) {
            selectedRouteNodes = new ArrayList<>(genome1.get(selectedIndex).getNodes());
            if (selectedRouteNodes.size() > 2) {
                selectedRouteNodes = selectedRouteNodes.subList(1, selectedRouteNodes.size() - 1);
            } else {
                selectedRouteNodes = new ArrayList<>();
            }
        }
        Set<Integer> selectedIds = new HashSet<>();
        for (Node n : selectedRouteNodes) selectedIds.add(n.id());

        // 2. Prepare child routes
        List<List<Node>> childRoutes = new ArrayList<>();
        for (int i = 0; i < vehicleCount; i++) {
            childRoutes.add(new ArrayList<>());
        }
        for (int i = 0; i < vehicleCount; i++) {
            if (i == selectedIndex) {
                childRoutes.set(i, new ArrayList<>(selectedRouteNodes));
            } else {
                if (i >= genome2.size()) continue; 
                List<Node> nodes = new ArrayList<>(genome2.get(i).getNodes());
                List<Node> inner = nodes.size() > 2 ? nodes.subList(1, nodes.size() - 1) : new ArrayList<>();
                List<Node> filtered = new ArrayList<>();
                for (Node n : inner) {
                    if (!selectedIds.contains(n.id())) filtered.add(n);
                }
                childRoutes.set(i, filtered);
            }
        }

        // 3. Add missing nodes from parent2 to the selected route
        if (selectedIndex >= 0 && selectedIndex < childRoutes.size() && selectedIndex < genome2.size()) {
            List<Node> parent2Selected = genome2.get(selectedIndex).getNodes();
            if (parent2Selected.size() > 2) {
                for (int i = 1; i < parent2Selected.size() - 1; i++) {
                    Node n = parent2Selected.get(i);
                    if (!selectedIds.contains(n.id())) {
                        childRoutes.get(selectedIndex).add(n);
                        selectedIds.add(n.id());
                    }
                }
            }
        }

        // 4. Ensure all nodes are present
        Set<Integer> allIds = new HashSet<>();
        for (Route r : genome1) {
            List<Node> nodes = r.getNodes();
            for (int i = 1; i < nodes.size() - 1; i++)
                allIds.add(nodes.get(i).id());
        }
        for (Route r : genome2) {
            List<Node> nodes = r.getNodes();
            for (int i = 1; i < nodes.size() - 1; i++)
                allIds.add(nodes.get(i).id());
        }
        Set<Integer> childIds = new HashSet<>();
    for (List<Node> route : childRoutes) for (Node n : route) childIds.add(n.id());

        // Add missing nodes to random routes
        for (Integer id : allIds) {
            if (!childIds.contains(id)) {
                // Find Node with this id in parent1 or parent2
                Node toAdd = null;
                outer:
                for (Route r : genome1) {
                    for (Node n : r.getNodes()) {
                        if (n.id() == id) {
                            toAdd = n;
                            break outer;
                        }
                    }
                }
                if (toAdd == null) {
                    outer:
                    for (Route r : genome2) {
                        for (Node n : r.getNodes()) {
                            if (n.id() == id) {
                                toAdd = n;
                                break outer;
                            }
                        }
                    }
                }
                if (toAdd != null) {
                    int idx = rand.nextInt(vehicleCount);
                    if (idx < childRoutes.size()) {
                        childRoutes.get(idx).add(toAdd);
                    }
                }
            }
        }

        // 5. Add depots at the beginning and end of each route
        List<Route> childGenome = new ArrayList<>();
        for (int v = 0; v < vehicleCount; v++) {
            if (v >= genome1.size() || v >= childRoutes.size()) continue;
            List<Node> routeNodes = new ArrayList<>();
            // Znajdź depot z parent1
            List<Node> parentNodes = genome1.get(v).getNodes();
            if (parentNodes.isEmpty()) continue;
            Node depot = parentNodes.getFirst();
            routeNodes.add(depot);
            routeNodes.addAll(childRoutes.get(v));
            routeNodes.add(depot);

            double distance = 0.0;
            for (int j = 1; j < routeNodes.size(); j++) {
                distance += routeNodes.get(j - 1).distanceTo(routeNodes.get(j));
            }
            childGenome.add(new Route(routeNodes, distance));
        }

        return new Individual(childGenome);
    }
}
