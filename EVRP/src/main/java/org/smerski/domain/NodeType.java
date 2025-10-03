package org.smerski.domain;

/**
 * Represents the type of a node in the EVRP (Electric Vehicle Routing Problem) domain.
 * <ul>
 *   <li>{@code DEPOT} - The starting or ending point for vehicles.</li>
 *   <li>{@code CUSTOMER} - A customer location to be visited.</li>
 *   <li>{@code STATION} - A charging station for electric vehicles.</li>
 * </ul>
 */
public enum NodeType {
    DEPOT,
    CUSTOMER,
    STATION,
}
