# Smart City Network Planner

A Java console application built for **Data Structures Lab (CS 216L)** that models a weighted, undirected city road network. It helps the City Development Authority manage locations, inspect road connectivity, plan minimum-cost fiber internet cabling, dispatch ambulances via the shortest route, and recommend an optimal location for a new fire station.

## Features (6 Modules)

1. **Location Directory (Hashing):** Custom string hash function (`djb2`-style polynomial hash) with separate chaining to map location names to graph indices, search/add/delete locations, and inspect buckets, collisions, and load factor.
2. **City Map (Graph Representation):** Displays both an adjacency list and an adjacency matrix, supports adding/removing roads, and reports total locations, total roads, and the busiest junction.
3. **Network Check (BFS & DFS):** Prints BFS and DFS traversal orders from a chosen location, checks overall city connectivity (listing separate components if disconnected), and finds the fewest roads (hop count) between two locations.
4. **Fibre Network Planner (Kruskal & Prim):** Computes the Minimum Spanning Tree (MST) using Kruskal's algorithm with a custom **Disjoint Set (Union-Find)** and Prim's algorithm with a custom **Min-Heap**, showing accepted/rejected edges and matching total cable lengths.
5. **Emergency Dispatch (Dijkstra):** Finds the nearest hospital (`H`) to an emergency location, prints the full route and distance, and supports closing a road to recalculate the detour and extra distance.
6. **Fire Station Planner (Floyd-Warshall):** Prints the all-pairs shortest distance matrix (`INF` if unreachable), displays the shortest path between any two locations, and recommends the location with the smallest maximum distance (eccentricity) to all other locations.

## City Graph

![City Graph](screenshots/city_graph.png)

> *Replace `screenshots/city_graph.png` with a picture or diagram of your 15-location, 25-road city graph.*

## Project Structure

```text
SmartCityNetworkPlanner/
├── data/
│   └── city.txt
├── src/
│   ├── Location.java
│   ├── Road.java
│   ├── LocationHashTable.java
│   ├── UnionFind.java
│   ├── MinHeap.java
│   ├── CityGraph.java
│   └── SmartCityPlannerApp.java
└── README.md
```

## How to Run

### Using Eclipse IDE
1. Open Eclipse and import or create a Java project named `SmartCityNetworkPlanner`.
2. Ensure `src/` contains all `.java` files and `data/city.txt` is placed at the project root (not inside `src/`).
3. Run `SmartCityPlannerApp.java` as a **Java Application**.

### Using Command Line
```bash
cd SmartCityNetworkPlanner
javac -d bin src/*.java
java -cp bin SmartCityPlannerApp
```

## Module Output Screenshots

### Module 1: Location Directory (Hashing)
<img width="689" height="288" alt="image" src="https://github.com/user-attachments/assets/da24574b-eee3-4bae-9875-c80d429879c0" />


### Module 2: City Map (Graph Representation)
<img width="669" height="486" alt="image" src="https://github.com/user-attachments/assets/706109a9-17fc-4710-a10e-81fcf58261fb" />
<img width="654" height="467" alt="image" src="https://github.com/user-attachments/assets/f86d7311-ee10-4d95-a4a4-71bfa0975498" />

### Module 3: Network Check (BFS & DFS)
<img width="665" height="346" alt="image" src="https://github.com/user-attachments/assets/74c3d16c-3c4c-4500-a9c0-125931518fcb" />


### Module 4: Fibre Network Planner (Kruskal & Prim)
<img width="505" height="425" alt="image" src="https://github.com/user-attachments/assets/0f018997-d887-475b-899d-4b2c0ffce1f5" />


### Module 5: Emergency Dispatch (Dijkstra)
<img width="702" height="296" alt="image" src="https://github.com/user-attachments/assets/48b16bbe-b355-4b98-a797-ea8a050d9f74" />


### Module 6: Fire Station Planner (Floyd-Warshall)
<img width="755" height="429" alt="image" src="https://github.com/user-attachments/assets/107b6c32-63d5-471b-aff0-849dce8e0fe7" />


## Time Complexity of Algorithms

Let $V$ be the number of locations (vertices) and $E$ be the number of roads (edges).

| Module / Algorithm | Data Structure Used | Time Complexity |
| :--- | :--- | :--- |
| **Hashing** (Insert / Search / Delete) | Separate Chaining Hash Table | $O(1)$ average, $O(V)$ worst case |
| **BFS** (Traversal & Fewest Roads) | Queue | $O(V + E)$ |
| **DFS** (Traversal & Components) | Recursion / Stack | $O(V + E)$ |
| **Kruskal's MST** | Custom Union-Find (Disjoint Set) | $O(E \log E)$ |
| **Prim's MST** | Custom Min-Heap | $O((V + E) \log V)$ |
| **Dijkstra's Shortest Path** | Priority Queue (per hospital) | $O((V + E) \log V)$ |
| **Floyd-Warshall All-Pairs** | 2D Distance & Next Matrices | $O(V^3)$ |
