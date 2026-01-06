import java.util.*;

class Station {
    String name;
    Map<Station, Edge> connections;

    public Station(String name) {
        this.name = name;
        this.connections = new HashMap<>();
    }

    public void addConnection(Station to, Edge edge) {
        connections.put(to, edge);
    }
}

class Edge {
    double distance; // kilometers
    double cost;     // Malaysian Ringgit (RM)
    double time;     // minutes

    public Edge(double distance, double cost, double time) {
        this.distance = distance;
        this.cost = cost;
        this.time = time;
    }
}

class PathResult {
    List<Station> path;
    double totalDistance;
    double totalCost;
    double totalTime;
    boolean isBus;

    public PathResult(List<Station> path, double totalDistance, double totalCost, double totalTime, boolean isBus) {
        this.path = path;
        this.totalDistance = totalDistance;
        this.totalCost = totalCost;
        this.totalTime = totalTime;
        this.isBus = isBus;
    }

    public void print(String title) {
        System.out.println("\n" + title + " : ");
        System.out.print("Path: ");

        int totalStations = path.size();

        if (isBus) {
            int stationsPerLine = (int) Math.ceil(totalStations / 6.0);
            for (int i = 0; i < totalStations; i++) {
                System.out.print(path.get(i).name);
                if (i < totalStations - 1) {
                    System.out.print(" --> ");
                }
                if ((i + 1) % stationsPerLine == 0 && i < totalStations - 1) {
                    System.out.println();
                    System.out.print("      ");
                }
            }
        } else {
            int stationsPerLine = (int) Math.ceil(totalStations / 2.0);
            for (int i = 0; i < totalStations; i++) {
                System.out.print(path.get(i).name);
                if (i < totalStations - 1) {
                    System.out.print(" --> ");
                }
                if ((i + 1) % stationsPerLine == 0 && i < totalStations - 1) {
                    System.out.println();
                    System.out.print("      ");
                }
            }
        }

        System.out.println();
        System.out.printf("Total Cost: RM%.2f%n", totalCost);
        System.out.printf("Total Time: %.0f hour %.0f min%n",
                Math.floor(totalTime / 60),
                totalTime % 60);
        System.out.printf("Total Distance: %.3f km%n", totalDistance);
        System.out.println("=".repeat(140));
    }
}

class TransportationGraph {
    Map<String, Station> stations;
    String transportType; // "metro" or "bus"

    public TransportationGraph(String transportType) {
        this.stations = new HashMap<>();
        this.transportType = transportType;
    }

    public void addStation(String name) {
        stations.putIfAbsent(name, new Station(name));
    }

    public void addConnection(String from, String to, double distanceMeters, double timeMinutes) {
        Station fromStation = stations.get(from);
        Station toStation = stations.get(to);

        if (fromStation == null || toStation == null) {
            System.out.println("Error: Station not found!");
            return;
        }

        double distanceKm = distanceMeters / 1000.0;

        double cost = 0.0;

        Edge edge = new Edge(distanceKm, cost, timeMinutes);
        fromStation.addConnection(toStation, edge);
    }

    public PathResult dijkstra(String start, String end, String criteria) {
        Station startStation = stations.get(start);
        Station endStation = stations.get(end);

        if (startStation == null || endStation == null) {
            return null;
        }

        Map<Station, Double> distances = new HashMap<>();
        Map<Station, Double> costs = new HashMap<>();
        Map<Station, Double> times = new HashMap<>();
        Map<Station, Station> previous = new HashMap<>();
        Set<Station> visited = new HashSet<>();

        PriorityQueue<Station> queue = new PriorityQueue<>(Comparator.comparingDouble(s -> {
            switch (criteria) {
                case "distance": return distances.getOrDefault(s, Double.MAX_VALUE);
                case "cost": return costs.getOrDefault(s, Double.MAX_VALUE);
                case "time": return times.getOrDefault(s, Double.MAX_VALUE);
                default: return distances.getOrDefault(s, Double.MAX_VALUE);
            }
        }));

        for (Station station : stations.values()) {
            distances.put(station, Double.MAX_VALUE);
            costs.put(station, Double.MAX_VALUE);
            times.put(station, Double.MAX_VALUE);
        }

        distances.put(startStation, 0.0);
        costs.put(startStation, 0.0);
        times.put(startStation, 0.0);
        queue.add(startStation);

        while (!queue.isEmpty()) {
            Station current = queue.poll();

            if (current == endStation) break;
            if (visited.contains(current)) continue;
            visited.add(current);

            for (Map.Entry<Station, Edge> entry : current.connections.entrySet()) {
                Station neighbor = entry.getKey();
                Edge edge = entry.getValue();

                if (visited.contains(neighbor)) continue;

                double newDistance = distances.get(current) + edge.distance;
                double newCost = costs.get(current) + edge.cost;
                double newTime = times.get(current) + edge.time;

                boolean shouldUpdate = false;
                switch (criteria) {
                    case "distance":
                        shouldUpdate = newDistance < distances.get(neighbor);
                        break;
                    case "cost":
                        shouldUpdate = newCost < costs.get(neighbor);
                        break;
                    case "time":
                        shouldUpdate = newTime < times.get(neighbor);
                        break;
                }

                if (shouldUpdate) {
                    distances.put(neighbor, newDistance);
                    costs.put(neighbor, newCost);
                    times.put(neighbor, newTime);
                    previous.put(neighbor, current);

                    queue.remove(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        List<Station> path = new ArrayList<>();
        Station current = endStation;
        while (current != null) {
            path.add(0, current);
            current = previous.get(current);
        }

        if (path.get(0) != startStation) {
            return null;
        }

        double totalCost;
        if (transportType.equals("metro")) {
            totalCost = 4.0 * 0.58;
        } else {
            totalCost = 6.0 * 0.58;
        }

        return new PathResult(path,
                distances.get(endStation),
                totalCost,
                times.get(endStation),
                transportType.equals("bus"));
    }

    public void calculateAllPaths(String start, String end) {
        System.out.println("\nRoute analysis from " + start + " to " + end + ":");
        System.out.println("Transport Type: " + (transportType.equals("metro") ? "Metro" : "Bus"));
        System.out.println("=".repeat(140));

        PathResult shortest = dijkstra(start, end, "distance");
        if (shortest != null) {
            shortest.print("Shortest Path (Least Distance)");
        } else {
            System.out.println("No path found for shortest distance.");
        }

        PathResult fastest = dijkstra(start, end, "time");
        if (fastest != null) {
            fastest.print("Fastest Path (Least Time)");
        } else {
            System.out.println("No path found for fastest time.");
        }

        PathResult cheapest = dijkstra(start, end, "cost");
        if (cheapest != null) {
            cheapest.print("Cheapest Path (Least Cost)");
        } else {
            System.out.println("No path found for cheapest cost.");
        }
    }
}

public class MetroBusRoutePlanner {

    private static TransportationGraph createMetroGraph() {
        TransportationGraph metro = new TransportationGraph("metro");
        String[] metroStations = {
                "Shanghai Library",
                "South Shaanxi Road",
                "West Nanjing Road",
                "People's Square",
                "East Nanjing Road",
                "Lujiazui",
                "South Pudong Road",
                "Century Avenue",
                "Shanghai Science Technology Museum",
                "Century Park",
                "Xintiandi",
                "Laoximen",
                "Yuyuan Garden",
                "Jiashan Road",
                "Dapuqiao",
                "Madang Road",
                "Lujiabang Road",
                "Xiaonanmen",
                "Shangcheng Road"
        };

        for (String station : metroStations) {
            metro.addStation(station);
        }

        // Metro Route 1
        metro.addConnection("Shanghai Library", "South Shaanxi Road", 1600, 2);
        metro.addConnection("South Shaanxi Road", "West Nanjing Road", 1400, 5);
        metro.addConnection("West Nanjing Road", "People's Square", 1300, 8);
        metro.addConnection("People's Square", "East Nanjing Road", 1100, 2);
        metro.addConnection("East Nanjing Road", "Lujiazui", 1800, 3);
        metro.addConnection("Lujiazui", "South Pudong Road", 1400, 2);
        metro.addConnection("South Pudong Road", "Century Avenue", 1200, 3);
        metro.addConnection("Century Avenue", "Shanghai Science Technology Museum", 2000, 3);
        metro.addConnection("Shanghai Science Technology Museum", "Century Park", 1300, 2);

        // Metro Route 2
        metro.addConnection("Shanghai Library", "South Shaanxi Road", 1600, 2);
        metro.addConnection("South Shaanxi Road", "Xintiandi", 1600, 3);
        metro.addConnection("Xintiandi", "Laoximen", 870, 2);
        metro.addConnection("Laoximen", "Yuyuan Garden", 1400, 3);
        metro.addConnection("Yuyuan Garden", "East Nanjing Road", 1200, 6);
        metro.addConnection("East Nanjing Road", "Lujiazui", 1800, 3);
        metro.addConnection("Lujiazui", "South Pudong Road", 1400, 2);
        metro.addConnection("South Pudong Road", "Century Avenue", 1200, 3);
        metro.addConnection("Century Avenue", "Shanghai Science Technology Museum", 2000, 3);
        metro.addConnection("Shanghai Science Technology Museum", "Century Park", 1300, 2);

        // Metro Route 3
        metro.addConnection("Shanghai Library", "South Shaanxi Road", 1600, 2);
        metro.addConnection("South Shaanxi Road", "Jiashan Road", 1600, 5);
        metro.addConnection("Jiashan Road", "Dapuqiao", 870, 4);
        metro.addConnection("Dapuqiao", "Madang Road", 899, 3);
        metro.addConnection("Madang Road", "Lujiabang Road", 1800, 2);
        metro.addConnection("Lujiabang Road", "Xiaonanmen", 1500, 3);
        metro.addConnection("Xiaonanmen", "Shangcheng Road", 2500, 3);
        metro.addConnection("Shangcheng Road", "Century Avenue", 1100, 5);
        metro.addConnection("Century Avenue", "Shanghai Science Technology Museum", 2000, 3);
        metro.addConnection("Shanghai Science Technology Museum", "Century Park", 1300, 2);

        return metro;
    }

    private static TransportationGraph createBusGraph() {
        TransportationGraph bus = new TransportationGraph("bus");

        // Add all bus stations
        String[] busStations = {
                "Shanghai Library",
                "Middle Huaihai Road and Gao'an Road",
                "Middle Huaihai Road and Urumqi Middle Road",
                "Middle Huaihai Road and Changshu Road",
                "Middle Huaihai Road and South Shaanxi Road",
                "Middle Huaihai Road and Ruijin Second Road",
                "Middle Huaihai Road and Sinan Road",
                "Middle Huaihai Road and South Chongqing Road",
                "Middle Huaihai Road and Songshan Road",
                "Huaihai East Road and Xizang South Road",
                "Pudong South Road and Dongchang Road",
                "Zhangyang Road and Pudong South Road",
                "Zhangyang Road and Dongfang Road",
                "Zhangyang Road and Fushan Road",
                "Zhangyang Road and Yuanshen Road",
                "Zhangyang Road and Taolin Road",
                "Zhangyang Road and Minsheng Road",
                "Zhangyang Road and Juye Road",
                "Minsheng Road and Zhangyang Road",
                "Minsheng Road and Lingshan Road",
                "Minsheng Road and Dingxiang Road",
                "Minsheng Road and Jinxiu Road",
                "Century Park",
                "Century Avenue",
                "Century Avenue and Pudian Road",
                "Century Avenue and Dingxiang Road"
        };

        for (String station : busStations) {
            bus.addStation(station);
        }

        // Bus Route 1
        bus.addConnection("Shanghai Library", "Middle Huaihai Road and Gao'an Road", 287, 5);
        bus.addConnection("Middle Huaihai Road and Gao'an Road", "Middle Huaihai Road and Urumqi Middle Road", 850, 2);
        bus.addConnection("Middle Huaihai Road and Urumqi Middle Road", "Middle Huaihai Road and Changshu Road", 550, 3);
        bus.addConnection("Middle Huaihai Road and Changshu Road", "Middle Huaihai Road and South Shaanxi Road", 700, 2);
        bus.addConnection("Middle Huaihai Road and South Shaanxi Road", "Middle Huaihai Road and Ruijin Second Road", 750, 3);
        bus.addConnection("Middle Huaihai Road and Ruijin Second Road", "Middle Huaihai Road and Sinan Road", 240, 2);
        bus.addConnection("Middle Huaihai Road and Sinan Road", "Middle Huaihai Road and South Chongqing Road", 450, 1);
        bus.addConnection("Middle Huaihai Road and South Chongqing Road", "Middle Huaihai Road and Songshan Road", 700, 4);
        bus.addConnection("Middle Huaihai Road and Songshan Road", "Huaihai East Road and Xizang South Road", 1300, 3);
        bus.addConnection("Huaihai East Road and Xizang South Road", "Pudong South Road and Dongchang Road", 3800, 7);
        bus.addConnection("Pudong South Road and Dongchang Road", "Zhangyang Road and Pudong South Road", 700, 4);
        bus.addConnection("Zhangyang Road and Pudong South Road", "Zhangyang Road and Dongfang Road", 650, 2);
        bus.addConnection("Zhangyang Road and Dongfang Road", "Zhangyang Road and Fushan Road", 450, 4);
        bus.addConnection("Zhangyang Road and Fushan Road", "Zhangyang Road and Yuanshen Road", 500, 2);
        bus.addConnection("Zhangyang Road and Yuanshen Road", "Zhangyang Road and Taolin Road", 450, 2);
        bus.addConnection("Zhangyang Road and Taolin Road", "Zhangyang Road and Minsheng Road", 500, 2);
        bus.addConnection("Zhangyang Road and Minsheng Road", "Zhangyang Road and Juye Road", 450, 2);
        bus.addConnection("Zhangyang Road and Juye Road", "Minsheng Road and Zhangyang Road", 279, 4);
        bus.addConnection("Minsheng Road and Zhangyang Road", "Minsheng Road and Lingshan Road", 400, 3);
        bus.addConnection("Minsheng Road and Lingshan Road", "Minsheng Road and Dingxiang Road", 600, 5);
        bus.addConnection("Minsheng Road and Dingxiang Road", "Minsheng Road and Jinxiu Road", 650, 2);
        bus.addConnection("Minsheng Road and Jinxiu Road", "Century Park", 174, 3);

        // Bus Route 2
        bus.addConnection("Shanghai Library", "Middle Huaihai Road and Gao'an Road", 287, 5);
        bus.addConnection("Middle Huaihai Road and Gao'an Road", "Middle Huaihai Road and Urumqi Middle Road", 850, 2);
        bus.addConnection("Middle Huaihai Road and Urumqi Middle Road", "Middle Huaihai Road and Changshu Road", 550, 3);
        bus.addConnection("Middle Huaihai Road and Changshu Road", "Middle Huaihai Road and South Shaanxi Road", 700, 2);
        bus.addConnection("Middle Huaihai Road and South Shaanxi Road", "Middle Huaihai Road and Ruijin Second Road", 750, 3);
        bus.addConnection("Middle Huaihai Road and Ruijin Second Road", "Middle Huaihai Road and Sinan Road", 240, 2);
        bus.addConnection("Middle Huaihai Road and Sinan Road", "Middle Huaihai Road and South Chongqing Road", 450, 1);
        bus.addConnection("Middle Huaihai Road and South Chongqing Road", "Middle Huaihai Road and Songshan Road", 700, 4);
        bus.addConnection("Middle Huaihai Road and Songshan Road", "Huaihai East Road and Xizang South Road", 1300, 3);
        bus.addConnection("Huaihai East Road and Xizang South Road", "Pudong South Road and Dongchang Road", 3800, 7);
        bus.addConnection("Pudong South Road and Dongchang Road", "Zhangyang Road and Pudong South Road", 700, 4);
        bus.addConnection("Zhangyang Road and Pudong South Road", "Zhangyang Road and Dongfang Road", 650, 2);
        bus.addConnection("Zhangyang Road and Dongfang Road", "Century Avenue", 347, 5);
        bus.addConnection("Century Avenue", "Century Avenue and Pudian Road", 700, 3);
        bus.addConnection("Century Avenue and Pudian Road", "Century Avenue and Dingxiang Road", 700, 3);
        bus.addConnection("Century Avenue and Dingxiang Road", "Century Park", 740, 11);

        return bus;
    }

    private static void compareAndPrint(String start, String end) {
        System.out.println("\nCOMPARISON ANALYSIS (" + start + " -> " + end + ")");
        System.out.println("=".repeat(140));
        TransportationGraph metro = createMetroGraph();
        TransportationGraph bus = createBusGraph();

        PathResult metroDist = metro.dijkstra(start, end, "distance");
        PathResult metroTime = metro.dijkstra(start, end, "time");
        PathResult metroCost = metro.dijkstra(start, end, "cost");

        PathResult busDist = bus.dijkstra(start, end, "distance");
        PathResult busTime = bus.dijkstra(start, end, "time");
        PathResult busCost = bus.dijkstra(start, end, "cost");

        if (metroDist == null && busDist == null) {
            System.out.println("No path found for either Metro or Bus.");
            return;
        }

        System.out.println("\nCATEGORY 1: SHORTEST DISTANCE");
        if (busDist == null || (metroDist != null && metroDist.totalDistance < busDist.totalDistance)) {
            System.out.println("TRANSPORTATION TYPE: METRO (Shorter by " +
                    String.format("%.3f", (busDist == null ? 0 : busDist.totalDistance - metroDist.totalDistance)) + " km)");
            metroDist.print("Best Path for Distance (Metro)");
        } else {
            System.out.println("TRANSPORTATION TYPE: BUS (Shorter by " +
                    String.format("%.3f", metroDist.totalDistance - busDist.totalDistance) + " km)");
            busDist.print("Best Path for Distance (Bus)");
        }

        System.out.println("\nCATEGORY 2: FASTEST TIME");
        if (busTime == null || (metroTime != null && metroTime.totalTime < busTime.totalTime)) {
            System.out.println("TRANSPORTATION TYPE: METRO (Faster by " +
                    String.format("%.0f", (busTime == null ? 0 : busTime.totalTime - metroTime.totalTime)) + " mins)");
            metroTime.print("Best Path for Time (Metro)");
        } else {
            System.out.println("TRANSPORTATION TYPE: BUS (Faster by " +
                    String.format("%.0f", metroTime.totalTime - busTime.totalTime) + " mins)");
            busTime.print("Best Path for Time (Bus)");
        }

        System.out.println("\nCATEGORY 3: CHEAPEST COST");
        if (busCost == null || (metroCost != null && metroCost.totalCost < busCost.totalCost)) {
            System.out.println("TRANSPORTATION TYPE: METRO (Cheaper by RM" +
                    String.format("%.2f", (busCost == null ? 0 : busCost.totalCost - metroCost.totalCost)) + ")");
            metroCost.print("Best Path for Cost (Metro)");
        } else {
            System.out.println("TRANSPORTATION TYPE: BUS (Cheaper by RM" +
                    String.format("%.2f", metroCost.totalCost - busCost.totalCost) + ")");
            busCost.print("Best Path for Cost (Bus)");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=".repeat(55));
        System.out.println("\t\tSHANGHAI TRANSPORTATION ROUTE PLANNER");
        System.out.println("=".repeat(55));

        int choice;
        String start = "Shanghai Library";
        String end = "Century Park";

        do {
            System.out.println("\nMAIN MENU:");
            System.out.println("1. Metro Routes");
            System.out.println("2. Bus Routes");
            System.out.println("3. Comparison (Metro vs Bus)");
            System.out.println("4. Exit Program");
            System.out.print("Enter your choice (1-4): ");

            while (!scanner.hasNextInt()) {
                System.out.print("Invalid input. Please enter a number (1-4): ");
                scanner.next();
            }

            choice = scanner.nextInt();
            scanner.nextLine();
            TransportationGraph graph;
            switch (choice) {
                case 1:
                    System.out.println("\nYou selected Metro Routes");
                    System.out.println("Starting Point: " + start);
                    System.out.println("Destination: " + end);
                    graph = createMetroGraph();
                    graph.calculateAllPaths(start, end);
                    break;

                case 2:
                    System.out.println("\nYou selected Bus Routes");
                    System.out.println("Starting Point: " + start);
                    System.out.println("Destination: " + end);
                    graph = createBusGraph();
                    graph.calculateAllPaths(start, end);
                    break;

                case 3:
                    System.out.println("\nYou selected Comparison Analysis");
                    System.out.println("Starting Point: " + start);
                    System.out.println("Destination: " + end);
                    compareAndPrint(start, end);
                    break;

                case 4:
                    System.out.println("\nThank you for using the Transportation Route Planner!");
                    System.out.println("Exiting program...");
                    break;

                default:
                    System.out.println("\nInvalid choice! Please enter 1, 2, 3, or 4.");
                    break;
            }

            if (choice != 4) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }

        } while (choice != 4);
        scanner.close();
    }
}