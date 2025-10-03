package org.smerski.population;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;

import java.util.*;

/**
 * KMeanGenerator is a population generator that uses the K-Means clustering algorithm
 * to initialize individuals for evolutionary algorithms, particularly for problems like
 * Electric Vehicle Routing Problem (EVRP).
 * <p>
 * The generator clusters customer and charging station nodes into groups based on spatial proximity,
 * with each cluster corresponding to a vehicle route. Centroids are randomly initialized and iteratively
 * updated until convergence or a maximum number of iterations is reached. Each cluster is then converted
 * into a route, starting and ending at the depot, and shuffled to introduce diversity.
 * </p>
 *
 * <ul>
 *   <li>Clusters nodes using K-Means, where K = vehicleCount.</li>
 *   <li>Each cluster forms a route for one vehicle, including the depot at start and end.</li>
 *   <li>Routes are shuffled to provide genetic diversity in the population.</li>
 *   <li>Returns a list of Individuals, each representing a possible solution.</li>
 * </ul>
 * @see PopulationGenerator
 */
public class KMeanGenerator extends PopulationGenerator {

    public KMeanGenerator(List<Node> allNodes, int vehicleCount) {
        super(allNodes, vehicleCount);
    }

    @Override
    public List<Individual> generate(int size) {
        List<Individual> population = new ArrayList<>();
        Random rnd = new Random();

        for (int i = 0; i < size; i++) {
            // 1. Przygotuj punkty do klastrowania (klienci + stacje)
            List<Node> points = new ArrayList<>();
            points.addAll(customers);
            points.addAll(chargingStations);

            // 2. Losowa inicjalizacja centroidów
            List<double[]> centroids = new ArrayList<>();
            for (int k = 0; k < vehicleCount; k++) {
                Node n = points.get(rnd.nextInt(points.size()));
                centroids.add(new double[]{n.x(), n.y()});
            }

            // 3. KMeans clustering
            Map<Integer, List<Node>> clusters = new HashMap<>();
            boolean changed = true;
            int maxIter = 100;
            int iter = 0;

            while (changed && iter++ < maxIter) {
                changed = false;
                clusters.clear();
                for (int k = 0; k < vehicleCount; k++) clusters.put(k, new ArrayList<>());

                // Przypisz punkty do najbliższego centroidu
                for (Node node : points) {
                    int best = 0;
                    double bestDist = Double.MAX_VALUE;
                    for (int k = 0; k < vehicleCount; k++) {
                        double dx = node.x() - centroids.get(k)[0];
                        double dy = node.y() - centroids.get(k)[1];
                        double dist = dx * dx + dy * dy;
                        if (dist < bestDist) {
                            bestDist = dist;
                            best = k;
                        }
                    }
                    clusters.get(best).add(node);
                }

                // Przelicz centroidy
                for (int k = 0; k < vehicleCount; k++) {
                    List<Node> cluster = clusters.get(k);
                    if (cluster.isEmpty()) continue;
                    double sx = 0, sy = 0;
                    for (Node n : cluster) {
                        sx += n.x();
                        sy += n.y();
                    }
                    double[] newCentroid = new double[]{sx / cluster.size(), sy / cluster.size()};
                    if (newCentroid[0] != centroids.get(k)[0] || newCentroid[1] != centroids.get(k)[1]) {
                        changed = true;
                        centroids.set(k, newCentroid);
                    }
                }
            }

            // 4. Tworzenie genomu: lista tras (Route)
            List<Route> genome = new ArrayList<>();
            for (int k = 0; k < vehicleCount; k++) {
                List<Node> routeNodes = new ArrayList<>();
                routeNodes.add(depot);
                List<Node> cluster = clusters.get(k);
                List<Node> shuffled = new ArrayList<>(cluster);
                Collections.shuffle(shuffled, rnd);
                routeNodes.addAll(shuffled);
                routeNodes.add(depot);
                if (routeNodes.size() > 2) {
                    double distance = 0.0;
                    for (int j = 1; j < routeNodes.size(); j++) {
                        distance += routeNodes.get(j - 1)
                                .distanceTo(routeNodes.get(j));
                    }
                    genome.add(new Route(routeNodes, distance));
                }
            }

            population.add(new Individual(genome));
        }
        return population;
    }
}
