package org.smerski.helper;

import org.smerski.domain.Individual;

/**
 * Logger is a utility class for logging messages and information during program execution.
 * It supports verbose logging, which can be enabled or disabled via the constructor.
 * 
 * <p>
 * The Logger provides methods to log generic messages, generation statistics,
 * known optimal values, and details about individuals.
 * </p>
 * 
 * <ul>
 *   <li>{@link #log(String)} - Logs a generic message if verbose mode is enabled.</li>
 *   <li>{@link #logGeneration(int, Individual)} - Logs information about the current generation and its best individual.</li>
 *   <li>{@link #logKnownOptimalValue(int)} - Logs the known optimal value for comparison purposes.</li>
 *   <li>{@link #logIndividual(Individual)} - Logs details about a specific individual.</li>
 * </ul>
 * 
 * <p>
 * All logging output is sent to the standard output stream.
 * </p>
 */
public class Logger {
    private final boolean verbose;

    public Logger(boolean verbose) {
        this.verbose = verbose;
    }

    public void log(String message) {
        if (verbose) {
            System.out.println("[LOG] " + message);
        }
    }

    public void logGeneration(int generation, Individual best) {
        if (verbose) {
            if (best != null) {
                System.out.printf("[GEN %d] Best fitness: %.2f || Best distance: %.2f\n",
                                  generation,
                                  best.getFitness(),
                                  best.getDistance());
            } else {
                System.out.printf("[GEN %d] No best individual found.\n", generation);
            }
        }
    }


    public void logKnownOptimalValue(int optimalValue) {
        if (verbose) {
            System.out.printf("[OPTIMAL] Known optimal value: %d\n", optimalValue);
        }
    }

    public void logIndividual(Individual individual) {
        if (verbose) {
            System.out.println("[INDIVIDUAL] " + individual);
        }
    }
}

