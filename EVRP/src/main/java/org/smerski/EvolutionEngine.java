package org.smerski;

import org.smerski.crossover.CrossoverOperator;
import org.smerski.domain.Individual;
import org.smerski.domain.Node;
import org.smerski.fitness.FitnessEvaluator;
import org.smerski.helper.Logger;
import org.smerski.helper.StatsCollector;
import org.smerski.mutation.MutationOperator;
import org.smerski.population.PopulationGenerator;
import org.smerski.selection.SelectionStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * The {@code EvolutionEngine} class orchestrates the evolutionary algorithm process,
 * managing the population generation, selection, crossover, mutation, evaluation,
 * and statistics collection for each generation.
 * <p>
 * This engine is designed to be flexible and modular, allowing different strategies
 * and operators to be injected for population generation, selection, crossover,
 * mutation, and fitness evaluation.
 * </p>
 *
 * <p>
 * Typical usage involves constructing an {@code EvolutionEngine} with the desired
 * components and invoking {@link #runEvolution(int, int, int, double, List)} to
 * execute the evolutionary process.
 * </p>
 *
 * <ul>
 *   <li><b>PopulationGenerator</b>: Responsible for creating the initial population.</li>
 *   <li><b>SelectionStrategy</b>: Defines how parents are selected for reproduction.</li>
 *   <li><b>CrossoverOperator</b>: Handles the crossover operation between parents.</li>
 *   <li><b>MutationOperator</b>: Applies mutation to offspring.</li>
 *   <li><b>FitnessEvaluator</b>: Evaluates the fitness of individuals.</li>
 *   <li><b>StatsCollector</b>: Collects and exports statistics during evolution.</li>
 *   <li><b>Logger</b>: Logs information such as known optimal values.</li>
 * </ul>
 */
public class EvolutionEngine {
    private final PopulationGenerator populationGenerator;
    private final SelectionStrategy selectionStrategy;
    private final CrossoverOperator crossoverOperator;
    private final List<MutationOperator> mutationOperators;
    private final FitnessEvaluator evaluator;
    private final StatsCollector statsCollector;
    private final Logger logger;

    public EvolutionEngine(PopulationGenerator pg,
                           SelectionStrategy ss,
                           CrossoverOperator co,
                           List<MutationOperator> mos,
                           FitnessEvaluator fe,
                           StatsCollector sc,
                           Logger lg) {
        this.populationGenerator = pg;
        this.selectionStrategy = ss;
        this.crossoverOperator = co;
        this.mutationOperators = mos;
        this.evaluator = fe;
        this.statsCollector = sc;
        this.logger = lg;
    }

    public void runEvolution(int generations, int populationSize, int optimalValue, double mutationRate,
                             List<Node> nodes) {
        List<Individual> population = populationGenerator.generate(populationSize);
        population.parallelStream()
                .forEach(evaluator::evaluate);

        statsCollector.exportInitialToCSV("initial_population.csv", population);
        for (int g = 0; g < generations; g++) {
            List<Individual> nextGen = new ArrayList<>();

            while (nextGen.size() < populationSize) {
                Individual parent1 = selectionStrategy.select(population);
                Individual parent2 = selectionStrategy.select(population);

                Individual child = crossoverOperator.crossover(parent1, parent2);
                if (Math.random() < mutationRate) {
                    mutate(child);
                }
                nextGen.add(child);
            }

            nextGen.parallelStream()
                    .forEach(evaluator::evaluate);
            population = nextGen;
            statsCollector.collect(population, nodes);
        }

        statsCollector.printSummary();
        logger.logKnownOptimalValue(optimalValue);
    }

    /**
     * Performs random mutation on the individual.
     * */
    private void mutate(Individual individual) {
        int mutationIndex = (int) (Math.random() * mutationOperators.size());
        MutationOperator mutationOperator = mutationOperators.get(mutationIndex);
        mutationOperator.mutate(individual);
    }
}

