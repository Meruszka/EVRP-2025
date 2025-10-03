package org.smerski.helper;

import org.smerski.domain.Node;
import org.smerski.domain.NodeType;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for loading and parsing EVRP (Electric Vehicle Routing Problem)
 * data files.
 * <p>
 * The {@code GraphLoader} provides methods to read EVRP instance files and
 * extract relevant
 * information such as nodes, demands, stations, depot, vehicle and energy
 * parameters.
 * </p>
 *
 * <h2>EVRPData Structure</h2>
 * <ul>
 * <li>{@code nodes}: List of all nodes (customers, stations, depot) with
 * coordinates and type.</li>
 * <li>{@code demand}: Map of node IDs to their demand values.</li>
 * <li>{@code stations}: List of station node IDs.</li>
 * <li>{@code depot}: ID of the depot node.</li>
 * <li>{@code vehicles}: Number of vehicles available.</li>
 * <li>{@code dimension}: Total number of nodes.</li>
 * <li>{@code stationsCount}: Number of stations.</li>
 * <li>{@code capacity}: Vehicle capacity.</li>
 * <li>{@code energyCapacity}: Vehicle energy capacity.</li>
 * <li>{@code energyConsumption}: Energy consumption per unit distance.</li>
 * <li>{@code name}, {@code comment}, {@code edgeWeightType}: Metadata from the
 * EVRP file.</li>
 * <li>{@code optimalValue}: Known optimal value for the instance, or
 * {@code Integer.MAX_VALUE} if unknown.</li>
 * </ul>
 *
 * <h2>Usage</h2>
 * 
 * <pre>
 * GraphLoader.EVRPData data = GraphLoader.parseEVRPFile("path/to/evrp/file");
 * </pre>
 *
 * <h2>File Format</h2>
 * The parser expects the EVRP file to contain sections such as:
 * <ul>
 * <li>NAME, COMMENT, OPTIMAL_VALUE, VEHICLES, DIMENSION, STATIONS, CAPACITY,
 * ENERGY_CAPACITY, ENERGY_CONSUMPTION, EDGE_WEIGHT_TYPE</li>
 * <li>NODE_COORD_SECTION: Coordinates of nodes</li>
 * <li>DEMAND_SECTION: Demand values for nodes</li>
 * <li>STATIONS_COORD_SECTION: IDs of station nodes</li>
 * <li>DEPOT_SECTION: ID of the depot node</li>
 * </ul>
 *
 * <h2>Exceptions</h2>
 * Throws {@link RuntimeException} if the file cannot be read.
 *
 * @author GitHub Copilot
 */
public class GraphLoader {

    // Data structure to hold parsed EVRP data
    public static class EVRPData {
        public List<Node> nodes = new ArrayList<>();
        public Map<Integer, Integer> demand = new HashMap<>();
        public List<Integer> stations = new ArrayList<>();
        public int depot = -1;
        public int vehicles, dimension, stationsCount, capacity, energyCapacity;
        public double energyConsumption;
        public String name, comment, edgeWeightType;
        public int optimalValue;
    }

    public static EVRPData parseEVRPFile(String filePath) {
        EVRPData data = new EVRPData();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean inNodeSection = false, inDemandSection = false, inStationsSection = false, inDepotSection = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty())
                    continue;
                if (line.startsWith("NAME:"))
                    data.name = line.substring(5).trim();
                else if (line.startsWith("COMMENT:"))
                    data.comment = line.substring(8).trim();
                else if (line.startsWith("OPTIMAL_VALUE:")) {
                    String optimalValueStr = line.substring(15).trim();
                    if (optimalValueStr.equals("-")) {
                        data.optimalValue = Integer.MAX_VALUE;
                    } else {
                        try {
                            double val = Double.parseDouble(optimalValueStr.split(" ")[0]);
                            data.optimalValue = (int) val;
                        } catch (NumberFormatException e) {
                            data.optimalValue = Integer.MAX_VALUE;
                        }
                    }
                } else if (line.startsWith("VEHICLES:"))
                    data.vehicles = Integer.parseInt(line.substring(9).trim());
                else if (line.startsWith("DIMENSION:"))
                    data.dimension = Integer.parseInt(line.substring(10).trim());
                else if (line.startsWith("STATIONS:"))
                    data.stationsCount = Integer.parseInt(line.substring(9).trim());
                else if (line.startsWith("CAPACITY:"))
                    data.capacity = Integer.parseInt(line.substring(9).trim());
                else if (line.startsWith("ENERGY_CAPACITY:"))
                    data.energyCapacity = Integer.parseInt(line.substring(16).trim());
                else if (line.startsWith("ENERGY_CONSUMPTION:"))
                    data.energyConsumption = Double.parseDouble(line.substring(19).trim());
                else if (line.startsWith("EDGE_WEIGHT_TYPE:"))
                    data.edgeWeightType = line.substring(17).trim();
                else if (line.startsWith("NODE_COORD_SECTION")) {
                    inNodeSection = true;
                    inDemandSection = false;
                    inStationsSection = false;
                    inDepotSection = false;
                } else if (line.startsWith("DEMAND_SECTION")) {
                    inNodeSection = false;
                    inDemandSection = true;
                    inStationsSection = false;
                    inDepotSection = false;
                } else if (line.startsWith("STATIONS_COORD_SECTION")) {
                    inNodeSection = false;
                    inDemandSection = false;
                    inStationsSection = true;
                    inDepotSection = false;
                } else if (line.startsWith("DEPOT_SECTION")) {
                    inNodeSection = false;
                    inDemandSection = false;
                    inStationsSection = false;
                    inDepotSection = true;
                } else if (line.startsWith("EOF")) {
                    break;
                } else if (inNodeSection) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 3) {
                        int id = Integer.parseInt(parts[0]);
                        double x = Double.parseDouble(parts[1]);
                        double y = Double.parseDouble(parts[2]);
                        NodeType type = NodeType.CUSTOMER;
                        data.nodes.add(new Node(id, x, y, type));
                    }
                } else if (inDemandSection) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2) {
                        int id = Integer.parseInt(parts[0]);
                        int dem = Integer.parseInt(parts[1]);
                        data.demand.put(id, dem);
                    }
                } else if (inStationsSection) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 1 && !parts[0].isEmpty()) {
                        int id = Integer.parseInt(parts[0]);
                        data.stations.add(id);
                    }
                } else if (inDepotSection) {
                    if (line.equals("-1"))
                        continue;
                    data.depot = Integer.parseInt(line);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + filePath, e);
        }
        // Mark node types
        for (Node n : data.nodes) {
            if (n.id() == data.depot)
                n.setType(NodeType.DEPOT);
            else if (data.stations.contains(n.id()))
                n.setType(NodeType.STATION);
            else
                n.setType(NodeType.CUSTOMER);
        }
        return data;
    }
}
