import java.io.FileNotFoundException;
import java.util.Scanner;

public class SmartCityPlannerApp {
    public static final String PROJECT_NAME = "Smart City Network Planner";

    public static void main(String[] args) {
        CityGraph graph = new CityGraph();
        try {
            graph.loadFromFile("data/city.txt");
        } catch (FileNotFoundException e) {
            System.out.println("Could not find data/city.txt");
            return;
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== " + PROJECT_NAME + " ===");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph Representation)");
            System.out.println("3. Network Check (BFS & DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal & Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            int choice = sc.nextInt();
            switch (choice) {
                case 1 -> {
                    System.out.println("a) Search  b) Add  c) Delete  d) Display Table");
                    String op = sc.next();
                    if (op.equals("a")) graph.searchLocation(sc.next());
                    else if (op.equals("b")) graph.addLocation(sc.next(), sc.next().charAt(0));
                    else if (op.equals("c")) graph.deleteLocation(sc.next());
                    else graph.getDirectory().display();
                }
                case 2 -> {
                    graph.displayCityMap();
                    System.out.print("Add/remove road? (add/rem/none): ");
                    String op = sc.next();
                    if (op.equals("add")) graph.addRoad(sc.next(), sc.next(), sc.nextDouble());
                    else if (op.equals("rem")) graph.removeRoad(sc.next(), sc.next());
                }
                case 3 -> {
                    System.out.print("Start location: ");
                    graph.bfsAndDfs(sc.next());
                    System.out.print("Hop-count query (from to): ");
                    graph.fewestRoads(sc.next(), sc.next());
                }
                case 4 -> {
                    System.out.print("Central office location: ");
                    graph.planFibreNetwork(sc.next());
                }
                case 5 -> {
                    System.out.print("Emergency location: ");
                    graph.dispatchAmbulance(sc.next(), sc);
                }
                case 6 -> graph.fireStationPlanner(sc);
                case 0 -> {
                    System.out.println("Exiting...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}