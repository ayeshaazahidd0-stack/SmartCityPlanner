import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class CityGraph {
    private final List<Location> locations = new ArrayList<>();
    private final List<Road> roads = new ArrayList<>();
    private final LocationHashTable directory = new LocationHashTable(37);

    public void loadFromFile(String path) throws FileNotFoundException {
        Scanner sc = new Scanner(new File(path));
        int n = sc.nextInt();
        int m = sc.nextInt();

        locations.clear();
        roads.clear();

        for (int i = 0; i < n; i++) {
            String name = sc.next();
            char type = sc.next().charAt(0);
            locations.add(new Location(name, type));
        }
        directory.rebuild(locations);

        for (int i = 0; i < m; i++) {
            String fromName = sc.next();
            String toName = sc.next();
            double dist = sc.nextDouble();
            Integer u = directory.getIndex(fromName);
            Integer v = directory.getIndex(toName);
            if (u != null && v != null) {
                roads.add(new Road(u, v, dist));
            }
        }
        sc.close();
    }

    public LocationHashTable getDirectory() {
        return directory;
    }

    public int size() {
        return locations.size();
    }

    public Location getLocation(int idx) {
        return locations.get(idx);
    }

    public Integer indexOf(String name) {
        return directory.getIndex(name);
    }

    public void addLocation(String name, char type) {
        if (directory.getIndex(name) != null) {
            System.out.println("Location already exists.");
            return;
        }
        locations.add(new Location(name, type));
        directory.rebuild(locations);
        System.out.println("Added location: " + name);
    }

    public void deleteLocation(String name) {
        Integer idx = directory.getIndex(name);
        if (idx == null) {
            System.out.println("Location not found.");
            return;
        }
        roads.removeIf(r -> r.getU() == idx || r.getV() == idx);
        locations.remove((int) idx);
        List<Road> remapped = new ArrayList<>();
        for (Road r : roads) {
            int nu = r.getU() > idx ? r.getU() - 1 : r.getU();
            int nv = r.getV() > idx ? r.getV() - 1 : r.getV();
            Road nr = new Road(nu, nv, r.getWeight());
            nr.setClosed(r.isClosed());
            remapped.add(nr);
        }
        roads.clear();
        roads.addAll(remapped);
        directory.rebuild(locations);
        System.out.println("Deleted location: " + name);
    }

    public void addRoad(String from, String to, double km) {
        Integer u = directory.getIndex(from);
        Integer v = directory.getIndex(to);
        if (u == null || v == null || u.equals(v)) {
            System.out.println("Invalid road endpoints.");
            return;
        }
        roads.add(new Road(u, v, km));
        System.out.println("Added road: " + from + " <-> " + to + " (" + km + " km)");
    }

    public void removeRoad(String from, String to) {
        Integer u = directory.getIndex(from);
        Integer v = directory.getIndex(to);
        if (u == null || v == null) {
            System.out.println("Location not found.");
            return;
        }
        boolean removed = roads.removeIf(r ->
                (r.getU() == u && r.getV() == v) || (r.getU() == v && r.getV() == u));
        System.out.println(removed ? "Road removed." : "Road not found.");
    }

    public boolean setRoadClosed(String from, String to, boolean closed) {
        Integer u = directory.getIndex(from);
        Integer v = directory.getIndex(to);
        if (u == null || v == null) return false;
        for (Road r : roads) {
            if ((r.getU() == u && r.getV() == v) || (r.getU() == v && r.getV() == u)) {
                r.setClosed(closed);
                return true;
            }
        }
        return false;
    }

    public void searchLocation(String name) {
        Integer idx = directory.getIndex(name);
        if (idx == null) {
            System.out.println("Location not found.");
            return;
        }
        Location loc = locations.get(idx);
        System.out.println("Location: " + loc + " | Index: " + idx);
        System.out.println("Connected roads:");
        for (Road r : roads) {
            if (r.getU() == idx || r.getV() == idx) {
                int other = r.other(idx);
                System.out.printf("  -> %s (%.2f km)%s%n",
                        locations.get(other).getName(), r.getWeight(),
                        r.isClosed() ? " [CLOSED]" : "");
            }
        }
    }

    public void displayCityMap() {
        int n = locations.size();
        System.out.println("\nLocations: " + n + " | Roads: " + roads.size());

        int[] degree = new int[n];
        System.out.println("\n--- Adjacency List ---");
        for (int i = 0; i < n; i++) {
            System.out.print(locations.get(i).getName() + ": ");
            List<String> edges = new ArrayList<>();
            for (Road r : roads) {
                if (r.getU() == i || r.getV() == i) {
                    int nb = r.other(i);
                    degree[i]++;
                    edges.add(locations.get(nb).getName() + "(" + r.getWeight() + ")");
                }
            }
            System.out.println(String.join(", ", edges));
        }

        double[][] mat = new double[n][n];
        for (Road r : roads) {
            mat[r.getU()][r.getV()] = r.getWeight();
            mat[r.getV()][r.getU()] = r.getWeight();
        }
        System.out.println("\n--- Adjacency Matrix (km) ---");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                System.out.printf("%5.1f ", mat[i][j]);
            }
            System.out.println();
        }

        int busiest = 0;
        for (int i = 1; i < n; i++) {
            if (degree[i] > degree[busiest]) busiest = i;
        }
        if (n > 0) {
            System.out.println("Busiest junction: " + locations.get(busiest).getName()
                    + " (" + degree[busiest] + " roads)");
        }
    }

    public void bfsAndDfs(String startName) {
        Integer start = directory.getIndex(startName);
        if (start == null) {
            System.out.println("Location not found.");
            return;
        }
        int n = locations.size();
        boolean[] visited = new boolean[n];
        Queue<Integer> q = new LinkedList<>();
        List<String> bfsOrder = new ArrayList<>();
        visited[start] = true;
        q.add(start);
        while (!q.isEmpty()) {
            int u = q.poll();
            bfsOrder.add(locations.get(u).getName());
            for (Road r : roads) {
                if (r.isClosed()) continue;
                if (r.getU() == u || r.getV() == u) {
                    int v = r.other(u);
                    if (!visited[v]) {
                        visited[v] = true;
                        q.add(v);
                    }
                }
            }
        }
        System.out.println("BFS Order: " + String.join(" -> ", bfsOrder));

        boolean[] dfsVis = new boolean[n];
        List<String> dfsOrder = new ArrayList<>();
        dfsHelper(start, dfsVis, dfsOrder);
        System.out.println("DFS Order: " + String.join(" -> ", dfsOrder));

        List<List<String>> components = new ArrayList<>();
        boolean[] compVis = new boolean[n];
        for (int i = 0; i < n; i++) {
            if (!compVis[i]) {
                List<String> comp = new ArrayList<>();
                collectComponent(i, compVis, comp);
                components.add(comp);
            }
        }
        if (components.size() == 1) {
            System.out.println("Connectivity: Whole city is connected.");
        } else {
            System.out.println("Connectivity: Disconnected (" + components.size() + " areas):");
            for (int i = 0; i < components.size(); i++) {
                System.out.println("  Area " + (i + 1) + ": " + components.get(i));
            }
        }
    }

    private void dfsHelper(int u, boolean[] vis, List<String> order) {
        vis[u] = true;
        order.add(locations.get(u).getName());
        for (Road r : roads) {
            if (r.isClosed()) continue;
            if (r.getU() == u || r.getV() == u) {
                int v = r.other(u);
                if (!vis[v]) dfsHelper(v, vis, order);
            }
        }
    }

    private void collectComponent(int u, boolean[] vis, List<String> comp) {
        vis[u] = true;
        comp.add(locations.get(u).getName());
        for (Road r : roads) {
            if (r.isClosed()) continue;
            if (r.getU() == u || r.getV() == u) {
                int v = r.other(u);
                if (!vis[v]) collectComponent(v, vis, comp);
            }
        }
    }

    public void fewestRoads(String fromName, String toName) {
        Integer src = directory.getIndex(fromName);
        Integer dst = directory.getIndex(toName);
        if (src == null || dst == null) {
            System.out.println("Invalid location.");
            return;
        }
        int n = locations.size();
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        Queue<Integer> q = new LinkedList<>();
        dist[src] = 0;
        q.add(src);
        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == dst) break;
            for (Road r : roads) {
                if (r.isClosed()) continue;
                if (r.getU() == u || r.getV() == u) {
                    int v = r.other(u);
                    if (dist[v] == -1) {
                        dist[v] = dist[u] + 1;
                        q.add(v);
                    }
                }
            }
        }
        System.out.println(dist[dst] == -1
                ? "No path between " + fromName + " and " + toName
                : "Fewest roads from " + fromName + " to " + toName + ": " + dist[dst]);
    }

    public void planFibreNetwork(String centralOfficeName) {
        Integer start = directory.getIndex(centralOfficeName);
        if (start == null) {
            System.out.println("Central office not found.");
            return;
        }
        int n = locations.size();

        // Kruskal
        List<Road> sorted = new ArrayList<>(roads);
        Collections.sort(sorted);
        UnionFind uf = new UnionFind(n);
        double kruskalCost = 0;
        System.out.println("\n--- Kruskal's Algorithm ---");
        for (Road r : sorted) {
            String a = locations.get(r.getU()).getName();
            String b = locations.get(r.getV()).getName();
            if (uf.union(r.getU(), r.getV())) {
                kruskalCost += r.getWeight();
                System.out.printf("ACCEPTED: %s - %s (%.2f km)%n", a, b, r.getWeight());
            } else {
                System.out.printf("REJECTED: %s - %s (%.2f km) -> cycle%n", a, b, r.getWeight());
            }
        }
        System.out.printf("Kruskal Total Cable: %.2f km%n", kruskalCost);

        // Prim with custom MinHeap
        boolean[] inMst = new boolean[n];
        MinHeap heap = new MinHeap();
        inMst[start] = true;
        for (Road r : roads) {
            if (r.getU() == start || r.getV() == start) {
                heap.push(new MinHeap.EdgeNode(start, r.other(start), r.getWeight()));
            }
        }
        double primCost = 0;
        System.out.println("\n--- Prim's Algorithm (from " + centralOfficeName + ") ---");
        while (!heap.isEmpty()) {
            MinHeap.EdgeNode e = heap.pop();
            if (inMst[e.to]) continue;
            inMst[e.to] = true;
            primCost += e.weight;
            System.out.printf("SELECTED: %s - %s (%.2f km)%n",
                    locations.get(e.from).getName(), locations.get(e.to).getName(), e.weight);
            for (Road r : roads) {
                if (r.getU() == e.to || r.getV() == e.to) {
                    int nb = r.other(e.to);
                    if (!inMst[nb]) {
                        heap.push(new MinHeap.EdgeNode(e.to, nb, r.getWeight()));
                    }
                }
            }
        }
        System.out.printf("Prim Total Cable: %.2f km%n", primCost);
    }

    public DijkstraResult dijkstraFrom(int src) {
        int n = locations.size();
        double[] dist = new double[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        dist[src] = 0;

        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));
        pq.add(new double[]{src, 0});

        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int u = (int) cur[0];
            double d = cur[1];
            if (d > dist[u]) continue;
            for (Road r : roads) {
                if (r.isClosed()) continue;
                if (r.getU() == u || r.getV() == u) {
                    int v = r.other(u);
                    if (dist[u] + r.getWeight() < dist[v]) {
                        dist[v] = dist[u] + r.getWeight();
                        parent[v] = u;
                        pq.add(new double[]{v, dist[v]});
                    }
                }
            }
        }
        return new DijkstraResult(dist, parent);
    }

    public void dispatchAmbulance(String emergencyName, Scanner sc) {
        Integer target = directory.getIndex(emergencyName);
        if (target == null) {
            System.out.println("Emergency location not found.");
            return;
        }
        BestDispatch first = findNearestHospital(target);
        if (first == null) {
            System.out.println("Emergency location cannot be reached from any hospital.");
            return;
        }
        System.out.printf("Nearest Dispatch: %s: %.1f km%n", first.pathString, first.distance);

        System.out.print("Close a road for reroute test? (y/n): ");
        if (sc.next().equalsIgnoreCase("y")) {
            String a = sc.next();
            String b = sc.next();
            if (setRoadClosed(a, b, true)) {
                BestDispatch second = findNearestHospital(target);
                if (second == null) {
                    System.out.println("Location is now unreachable after closing that road.");
                } else {
                    System.out.printf("New Route: %s: %.1f km (+%.1f km longer)%n",
                            second.pathString, second.distance, second.distance - first.distance);
                }
                setRoadClosed(a, b, false);
            }
        }
    }

    private BestDispatch findNearestHospital(int target) {
        double bestDist = Double.POSITIVE_INFINITY;
        String bestPath = null;
        for (int h = 0; h < locations.size(); h++) {
            if (!locations.get(h).isHospital()) continue;
            DijkstraResult res = dijkstraFrom(h);
            if (res.dist[target] < bestDist) {
                bestDist = res.dist[target];
                bestPath = reconstructPath(res.parent, h, target);
            }
        }
        if (bestPath == null || Double.isInfinite(bestDist)) return null;
        return new BestDispatch(bestPath, bestDist);
    }

    private String reconstructPath(int[] parent, int src, int dst) {
        List<String> path = new ArrayList<>();
        for (int cur = dst; cur != -1; cur = parent[cur]) {
            path.add(locations.get(cur).getName());
            if (cur == src) break;
        }
        Collections.reverse(path);
        return String.join(" -> ", path);
    }

    public void fireStationPlanner(Scanner sc) {
        int n = locations.size();
        double INF = 1e9;
        double[][] dist = new double[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], INF);
            Arrays.fill(next[i], -1);
            dist[i][i] = 0;
            next[i][i] = i;
        }
        for (Road r : roads) {
            if (r.isClosed()) continue;
            int u = r.getU(), v = r.getV();
            if (r.getWeight() < dist[u][v]) {
                dist[u][v] = dist[v][u] = r.getWeight();
                next[u][v] = v;
                next[v][u] = u;
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        System.out.println("\n--- All-Pairs Shortest Distance Table ---");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                System.out.print(dist[i][j] >= INF / 2 ? "  INF " : String.format("%5.1f ", dist[i][j]));
            }
            System.out.println();
        }

        System.out.print("Enter from and to locations for shortest path: ");
        Integer u = directory.getIndex(sc.next());
        Integer v = directory.getIndex(sc.next());
        if (u != null && v != null && next[u][v] != -1) {
            List<String> path = new ArrayList<>();
            int cur = u;
            while (cur != v) {
                path.add(locations.get(cur).getName());
                cur = next[cur][v];
            }
            path.add(locations.get(v).getName());
            System.out.printf("Path: %s (%.1f km)%n", String.join(" -> ", path), dist[u][v]);
        }

        int bestNode = 0;
        double bestMax = Double.POSITIVE_INFINITY;
        for (int i = 0; i < n; i++) {
            double maxD = 0;
            for (int j = 0; j < n; j++) {
                if (dist[i][j] > maxD) maxD = dist[i][j];
            }
            if (maxD < bestMax) {
                bestMax = maxD;
                bestNode = i;
            }
        }
        System.out.printf("Recommended Fire Station: %s (farthest distance: %.1f km)%n",
                locations.get(bestNode).getName(), bestMax);
    }

    private static class DijkstraResult {
        final double[] dist;
        final int[] parent;

        DijkstraResult(double[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }
    }

    private static class BestDispatch {
        final String pathString;
        final double distance;

        BestDispatch(String pathString, double distance) {
            this.pathString = pathString;
            this.distance = distance;
        }
    }
}