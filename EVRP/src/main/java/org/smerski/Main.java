package org.smerski;

import org.smerski.crossover.CustomMeanCrossover;
import org.smerski.domain.DistanceMatrix;
import org.smerski.fitness.DistanceTimeFitnessEvaluator;
import org.smerski.helper.GraphLoader;
import org.smerski.helper.Logger;
import org.smerski.helper.StatsCollector;
import org.smerski.mutation.*;
import org.smerski.population.KMeanGenerator;
import org.smerski.selection.RankSelection;

import java.util.List;

public class Main {

        public static void main(String[] args) {
                if (args.length == 0) {
                        System.out.println(
                                        "Please provide the path to the EVRP instance file as a command-line argument.");
                }
                GraphLoader.EVRPData data = GraphLoader.parseEVRPFile(args.length > 0 ? args[0]
                                : "data/E-n29-k4-s7.evrp");
                DistanceMatrix distMatrix = new DistanceMatrix(data.nodes);
                StatsCollector stats = new StatsCollector("main");

                List<MutationOperator> mutationOperators = List.of(
                                new InternalRouteSwap(),
                                new ExternalRouteSwap(),
                                new ChargeMutation(),
                                new InversionMutation());

                EvolutionEngine engine = new EvolutionEngine(
                                new KMeanGenerator(data.nodes, data.vehicles),
                                new RankSelection(),
                                new CustomMeanCrossover(),
                                mutationOperators,
                                new DistanceTimeFitnessEvaluator(distMatrix, data.energyCapacity,
                                                data.energyConsumption),
                                stats,
                                new Logger(true));

                engine.runEvolution(1000, 100, data.optimalValue, 0.6, data.nodes);
                stats.exportToCsv("results.csv");
        }
}
