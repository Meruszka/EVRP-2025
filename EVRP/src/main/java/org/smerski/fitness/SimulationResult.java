package org.smerski.fitness;

/**
 * Represents the result of a simulation for an electric vehicle routing problem.
 * Stores the total distance traveled, total charging time, and whether the route violates the vehicle's range.
 *
 * <p>
 * Fields:
 * <ul>
 *   <li><b>totalDistance</b>: The total distance traveled during the simulation (in kilometers).</li>
 *   <li><b>totalChargingTime</b>: The total time spent charging during the simulation (in hours).</li>
 *   <li><b>violatesRange</b>: Indicates if the route violates the vehicle's range constraints.</li>
 * </ul>
 * </p>
 */
class SimulationResult {
    double totalDistance;
    double totalChargingTime;
    boolean violatesRange;

    SimulationResult(double totalDistance, double totalChargingTime, boolean violatesRange) {
        this.totalDistance = totalDistance;
        this.totalChargingTime = totalChargingTime;
        this.violatesRange = violatesRange;
    }
}
