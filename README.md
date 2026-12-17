# CityPulse – Smart City Network Planner

**Course:** Data Structures Lab (CS 216L) | **Language:** Java (Eclipse IDE) | **Type:** Individual
**Author:** _Aniqa Arshad, BSCS-14-F25-54_

## Description
CityPulse is a console program for the City Development Authority. The city is a weighted graph: locations (hospitals, sectors, markets, university, airport…) are nodes and two-way roads (length in km) are edges. The program lets the Authority look up locations fast (hash table), check the road network (BFS/DFS), lay internet cable at the lowest cost (Kruskal/Prim), send ambulances by the shortest route (Dijkstra) and choose the best place for a fire station (Floyd-Warshall).

Data structures written from scratch: string hash function + hash table (separate chaining), Disjoint Set (Union-Find), Min-Heap, adjacency list and adjacency matrix.

## City graph
![City graph](city_graph.png)

The city (`data/city.txt`) has **16 locations (3 hospitals) and 28 roads**.

## How to run
1. Eclipse → File → New → Java Project, name it `CityPulse`.
2. Copy the `src/` files and the `data/` folder into the project, then refresh.
3. Right-click `Main.java` → Run As → Java Application. (The program reads `data/city.txt` from the project folder.)
4. Command line: `javac -d bin src/*.java` then `java -cp bin Main data/city.txt`.

## Modules
| # | Module | What it does |
|---|--------|--------------|
| 1 | Location Directory | Hash table (own hash function, chaining): search, add, delete, display buckets, collisions, load factor |
| 2 | City Map | Adjacency list + matrix, add/remove road, number of locations/roads, busiest junction |
| 3 | Network Check | BFS/DFS order, connectivity and separate areas, fewest roads between two locations |
| 4 | Fibre Planner | Kruskal (Union-Find, accept/reject log) and Prim (Min-Heap), totals compared |
| 5 | Emergency Dispatch | Dijkstra: nearest hospital, full route, road closure re-planning, unreachable message |
| 6 | Fire Station Planner | Floyd-Warshall table, path between two locations, best fire station (min of max distance) |

## Screenshots
_Run each module in Eclipse and paste one screenshot per module here (a text copy of a full run is in `sample_output.txt`)._
- Module 1: `screenshots/module1.png`
- Module 2: `screenshots/module2.png`
- Module 3: `screenshots/module3.png`
- Module 4: `screenshots/module4.png`
- Module 5: `screenshots/module5.png`
- Module 6: `screenshots/module6.png`

## Time complexity
V = locations, E = roads, n = hash table entries, m = key length.

| Algorithm | Time | Space |
|-----------|------|-------|
| Hash put / get / remove | O(m) average (hash cost), O(m + chain length) | O(n) |
| BFS / DFS | O(V + E) | O(V) |
| Connected components | O(V + E) | O(V) |
| Fewest roads (BFS) | O(V + E) | O(V) |
| Kruskal (sort + Union-Find) | O(E log E) | O(V + E) |
| Prim (binary Min-Heap) | O(E log V) | O(V + E) |
| Dijkstra (binary Min-Heap) | O((V + E) log V) | O(V) |
| Floyd-Warshall | O(V³) | O(V²) |
| Adjacency matrix rebuild | O(V²) | O(V²) |

## Key results on the given city
- Kruskal and Prim both give a total cable length of **35.0 km** (15 roads).
- Busiest junction: **Saddar** (6 roads).
- Recommended fire station: **Metro_Station** (farthest location 8.9 km away).
