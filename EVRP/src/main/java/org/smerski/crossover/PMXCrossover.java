package org.smerski.crossover;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;
import org.smerski.domain.NodeType;

import java.util.*;

/**
 * Implements the Partially Mapped Crossover (PMX) operator for genetic
 * algorithms.
 * PMX is commonly used for permutation-based problems, such as the Traveling
 * Salesman Problem (TSP).
 * This operator creates a child individual by combining segments from two
 * parent individuals,
 * ensuring that each node appears exactly once in the resulting genome.
 *
 * <p>
 * For each route in the parents' genomes:
 * <ul>
 * <li>If the route is too short to crossover, it is copied directly.</li>
 * <li>Otherwise, two crossover points are randomly selected.</li>
 * <li>The segment between these points is copied from the first parent.</li>
 * <li>Mapping is established between the corresponding segments of the
 * parents.</li>
 * <li>Remaining positions are filled from the second parent, resolving
 * conflicts using the mapping.</li>
 * <li>Any missing or duplicate nodes are corrected to ensure a valid
 * permutation.</li>
 * </ul>
 *
 * <p>
 * The resulting child genome is returned as a new {@link Individual}.
 */
public class PMXCrossover implements CrossoverOperator {
    @Override
    public Individual crossover(Individual parent1, Individual parent2) {
        List<Route> genome1 = parent1.getGenome();
        List<Route> genome2 = parent2.getGenome();

        List<Route> childGenome = new ArrayList<>();
        Random rand = new Random();

        // Zapisz depot dla każdej trasy
        List<Node> depotsStart = new ArrayList<>();
        List<Node> depotsEnd = new ArrayList<>();
        List<List<Node>> parents1NoDepot = new ArrayList<>();
        List<List<Node>> parents2NoDepot = new ArrayList<>();
        int routeCount = Math.max(genome1.size(), genome2.size());
        for (int r = 0; r < routeCount; r++) {
            List<Node> p1 = r < genome1.size() ? genome1.get(r).getNodes() : new ArrayList<>();
            List<Node> p2 = r < genome2.size() ? genome2.get(r).getNodes() : new ArrayList<>();
            Node depotStart = p1.isEmpty() ? null : p1.get(0);
            Node depotEnd = p1.size() > 1 ? p1.get(p1.size() - 1) : depotStart;
            depotsStart.add(depotStart);
            depotsEnd.add(depotEnd);
            // Usuń depot z początku i końca
            List<Node> p1NoDepot = p1.size() > 2 ? new ArrayList<>(p1.subList(1, p1.size() - 1)) : new ArrayList<>();
            List<Node> p2NoDepot = p2.size() > 2 ? new ArrayList<>(p2.subList(1, p2.size() - 1)) : new ArrayList<>();
            parents1NoDepot.add(p1NoDepot);
            parents2NoDepot.add(p2NoDepot);
        }

        // PMX na trasach bez depotów
        for (int r = 0; r < routeCount; r++) {
            List<Node> p1 = parents1NoDepot.get(r);
            List<Node> p2 = parents2NoDepot.get(r);
            int size = p1.size();
            // Jeśli trasa jest pusta po usunięciu depotów, twórz trasę z samymi depotami lub pustą
            if (size < 1) {
                List<Node> routeNodes = new ArrayList<>();
                Node depotStart = depotsStart.get(r);
                Node depotEnd = depotsEnd.get(r);
                if (depotStart != null) routeNodes.add(depotStart);
                if (depotEnd != null && (routeNodes.isEmpty() || routeNodes.get(routeNodes.size() - 1) != depotEnd)) routeNodes.add(depotEnd);
                childGenome.add(new Route(routeNodes, 0));
                continue;
            }
            int point1 = rand.nextInt(size);
            int point2 = rand.nextInt(size);
            if (point1 > point2) {
                int tmp = point1; point1 = point2; point2 = tmp;
            }
            List<Node> childNodes = new ArrayList<>(Collections.nCopies(size, null));
            for (int i = point1; i <= point2; i++) childNodes.set(i, p1.get(i));
            Map<Node, Node> mapping = new HashMap<>();
            for (int i = point1; i <= point2; i++) mapping.put(p2.get(i), p1.get(i));
            for (int i = 0; i < size; i++) {
                if (i >= point1 && i <= point2) continue;
                Node candidate = p2.get(i);
                Set<Node> visited = new HashSet<>();
                while (childNodes.subList(point1, point2 + 1).contains(candidate)) {
                    if (!mapping.containsKey(candidate) || !visited.add(candidate)) break;
                    candidate = mapping.get(candidate);
                }
                childNodes.set(i, candidate);
            }
            Set<Node> used = new HashSet<>(childNodes);
            List<Node> missing = new ArrayList<>();
            for (Node n : p1) if (!used.contains(n)) missing.add(n);
            for (int i = 0, m = 0; i < childNodes.size() && m < missing.size(); i++) {
                if (childNodes.get(i) == null) childNodes.set(i, missing.get(m++));
            }
            Set<Node> seen = new HashSet<>();
            for (int i = 0; i < childNodes.size(); i++) {
                Node n = childNodes.get(i);
                if (seen.contains(n)) {
                    for (Node miss : p1) {
                        if (!seen.contains(miss) && !childNodes.contains(miss)) {
                            childNodes.set(i, miss); seen.add(miss); break;
                        }
                    }
                } else seen.add(n);
            }
            childGenome.add(new Route(childNodes, 0));
        }

        // --- Poprawka: globalna unikalność węzłów w chromosomie ---
        Set<Node> allNodes = new HashSet<>();
        for (List<Node> p1 : parents1NoDepot) allNodes.addAll(p1);
        for (List<Node> p2 : parents2NoDepot) allNodes.addAll(p2);
        Set<Node> childNodesSet = new HashSet<>();
        Map<Node, Integer> nodeToRoute = new HashMap<>();
        for (int r = 0; r < childGenome.size(); r++) {
            List<Node> routeNodes = childGenome.get(r).getNodes();
            List<Node> duplicates = new ArrayList<>();
            for (Node n : routeNodes) {
                if (childNodesSet.contains(n)) {
                    duplicates.add(n);
                } else {
                    childNodesSet.add(n);
                    nodeToRoute.put(n, r);
                }
            }
            routeNodes.removeAll(duplicates);
        }
        for (Node n : allNodes) {
            if (!childNodesSet.contains(n)) {
                int idx = rand.nextInt(childGenome.size());
                childGenome.get(idx).getNodes().add(n);
                childNodesSet.add(n);
            }
        }

        // Dodaj depot na początek i koniec każdej trasy
        for (int r = 0; r < routeCount; r++) {
            if (r >= childGenome.size()) {
                // Dodaj pustą trasę jeśli brakuje
                childGenome.add(new Route(new ArrayList<>(), 0));
            }
            List<Node> routeNodes = childGenome.get(r).getNodes();
            Node depotStart = r < depotsStart.size() ? depotsStart.get(r) : null;
            Node depotEnd = r < depotsEnd.size() ? depotsEnd.get(r) : null;
            if (depotStart != null) routeNodes.add(0, depotStart);
            if (depotEnd != null && (routeNodes.size() == 1 || routeNodes.get(routeNodes.size() - 1) != depotEnd)) routeNodes.add(depotEnd);
        }

        return new Individual(childGenome);
    }
}