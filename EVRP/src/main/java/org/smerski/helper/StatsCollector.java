package org.smerski.helper;

import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.domain.Route;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The {@code StatsCollector} class is responsible for collecting, storing, and exporting
 * statistical data during the execution of evolutionary algorithms. It tracks the best and average
 * fitness values, the best genome, and the best distance for each generation. The class provides
 * methods to print summaries and export collected statistics to CSV files for further analysis.
 * <p>
 * Key functionalities include:
 * <ul>
 *     <li>Collecting per-generation statistics from a population of individuals.</li>
 *     <li>Storing the best and average fitness, best genome, and best distance per generation.</li>
 *     <li>Exporting statistics and initial population data to CSV files, creating directories as needed.</li>
 *     <li>Resetting collected statistics for new runs.</li>
 * </ul>
 * <p>
 * This class is intended to be used in evolutionary computation contexts, such as genetic algorithms,
 * where tracking the progress and results of the evolution process is essential.
 * </p>
 */
public class StatsCollector {
    private final String name;
    private final List<Double> bestFitnessPerGeneration = new ArrayList<>();
    private final List<Double> avgFitnessPerGeneration = new ArrayList<>();
    private final List<List<Route>> bestGenomePerGeneration = new ArrayList<>();
    private final List<Double> bestDistancePerGeneration = new ArrayList<>();

    public StatsCollector(String name) {
        this.name = name;
    }

    public void collect(List<Individual> population, List<Node> nodes) {
        double total = 0.0;
        double best = Double.MAX_VALUE;
        double bestDistance = Double.MAX_VALUE;
        List<Route> bestGenome = null;

        for (Individual ind : population) {
            total += ind.getFitness();
            if (ind.getFitness() < best && !ind.isPunished()) {
                best = ind.getFitness();
                bestGenome = ind.getGenome();
                bestDistance = ind.getDistance();
            }
        }

        bestFitnessPerGeneration.add(best);
        avgFitnessPerGeneration.add(total / population.size());
        bestGenomePerGeneration.add(cloneGenome(bestGenome));
        bestDistancePerGeneration.add(bestDistance);
    }

    public void printSummary() {
        System.out.println("=== Evolution Summary ===");
        System.out.println(this.name);
        for (int i = 0; i < bestFitnessPerGeneration.size(); i++) {
            System.out.printf("Gen %3d | Best: %.2f | Avg: %.2f | Dist: %.2f\n",
                    i,
                    bestFitnessPerGeneration.get(i),
                    avgFitnessPerGeneration.get(i),
                    bestDistancePerGeneration.get(i));
        }
    }

    /**
     * Exports the collected statistics to a CSV file.
     * <p>
     * The CSV file will contain the following columns: Generation, BestFitness, AvgFitness, Distance, and Genome.
     * If the parent directory of the specified filename does not exist, it will be created.
     * </p>
     *
     * @param filename the path to the CSV file where the statistics will be saved
     */
    public void exportToCsv(String filename) {
        Path path = Paths.get(filename).getParent();
        if (path != null && !Files.exists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                System.err.println("❌ Nie można utworzyć katalogu: " + e.getMessage());
                return;
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Generation;BestFitness;AvgFitness;Distance;Genome\n");
            for (int i = 0; i < bestFitnessPerGeneration.size(); i++) {
                writer.write(String.format(Locale.US,
                        "%d;%.5f;%.5f;%.5f;%s\n",
                        i,
                        bestFitnessPerGeneration.get(i),
                        avgFitnessPerGeneration.get(i),
                        bestDistancePerGeneration.get(i),
                        routesToString(bestGenomePerGeneration.get(i))));
            }
            System.out.println("✅ Wyniki zapisane do: " + filename);
        } catch (IOException e) {
            System.err.println("❌ Błąd zapisu CSV: " + e.getMessage());
        }
    }

    public void exportInitialToCSV(String filename, List<Individual> population) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Fitness;Genome\n");
            for (Individual ind : population) {
                writer.write(String.format(Locale.US, "%f;%s\n", ind.getFitness(), routesToString(ind.getGenome())));
            }
            System.out.println("✅ Wyniki zapisane do: " + filename);
        } catch (IOException e) {
            System.err.println("❌ Błąd zapisu CSV: " + e.getMessage());
        }
    }

    /**
     * Exports statistical data to a CSV file. If the file or its parent directories do not exist,
     * they are created as needed. The method appends a new line with the run index, duration,
     * best fitness, and best distance values. If the file is newly created, a header row is added.
     *
     * @param filename   the path to the CSV file where data should be exported
     * @param runIndex   the index of the current run
     * @param duration   the duration of the run in milliseconds
     */
    public void exportData(String filename, int runIndex, long duration) {
        Path path = Paths.get(filename).getParent();
        if (path != null && !Files.exists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                System.err.println("❌ Nie można utworzyć katalogu: " + e.getMessage());
                return;
            }
        }
        boolean fileExists = Files.exists(Paths.get(filename));
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            if (!fileExists) {
                writer.write("#;Duration;BestFitness;BestDistance;\n");
            }
            writer.write(String.format(Locale.US,
                    "%d;%d;%.5f;%.5f;\n",
                    runIndex,
                    duration,
                    java.util.Collections.min(bestFitnessPerGeneration),
                    java.util.Collections.min(bestDistancePerGeneration)));
            System.out.println("✅ Wyniki zapisane do: " + filename);
        } catch (IOException e) {
            System.err.println("❌ Błąd zapisu CSV: " + e.getMessage());
        }
    }

    public void reset() {
        bestFitnessPerGeneration.clear();
        avgFitnessPerGeneration.clear();
        bestGenomePerGeneration.clear();
        bestDistancePerGeneration.clear();
    }
    
    // Pomocnicza metoda do klonowania genomu (listy tras)
    private List<Route> cloneGenome(List<Route> genome) {
        if (genome == null)
            return null;
        List<Route> copy = new ArrayList<>();
        for (Route route : genome) {
            List<Node> nodesCopy = new ArrayList<>();
            for (Node n : route.getNodes()) {
                nodesCopy.add(n.clone());
            }
            copy.add(new Route(nodesCopy, route.getDistance()));
        }
        return copy;
    }

    // Zamienia listę tras na czytelną reprezentację tekstową
    private String routesToString(List<Route> routes) {
        if (routes == null)
            return "";
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (Route route : routes) {
            sb.append("[");
            for (Node node : route.getNodes()) {
                sb.append("(")
                        .append(node.x())
                        .append(",")
                        .append(node.y())
                        .append(",")
                        .append(node.type())
                        .append(")");
            }
            sb.append("] ");
        }
        sb.append("]");
        return sb.toString()
                .trim();
    }
}
