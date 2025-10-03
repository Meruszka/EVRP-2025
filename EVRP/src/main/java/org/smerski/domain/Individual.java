package org.smerski.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Represents an individual in an evolutionary algorithm, characterized by a genome consisting of a list of {@link Route} objects.
 * Stores fitness and distance values, as well as a punishment flag for constraint handling.
 *
 * <p>
 * Fields:
 * <ul>
 *   <li>{@code genome} - The list of routes representing the individual's genome.</li>
 *   <li>{@code fitness} - The fitness value of the individual.</li>
 *   <li>{@code distance} - The total distance associated with the individual's genome.</li>
 *   <li>{@code isPunished} - Indicates whether the individual has been penalized.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>
 *     List<Route> genome = ...;
 *     Individual individual = new Individual(genome);
 *     individual.setFitness(123.45);
 *     individual.setDistance(678.90);
 *     individual.setPunished(true);
 * </pre>
 * </p>
 */
@Getter
public class Individual {
    private final List<Route> genome;
    @Setter
    private double fitness;
    @Setter
    private double distance;
    @Setter
    private boolean isPunished = false;

    public Individual(List<Route> genome) {
        this.genome = genome;
    }

    @Override
    public String toString() {
        return "Individual{" +
                "genome=" + genome +
                ", fitness=" + fitness +
                '}';
    }
}
