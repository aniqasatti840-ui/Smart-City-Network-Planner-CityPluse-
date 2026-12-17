import java.util.*;

/** CityPulse - Smart City Network Planner (console menu + the six modules). */
public class Main {
    static final String PROJECT = "CityPulse";
    static Graph g = new Graph();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "data/city.txt";
        try {
            g.load(file);
        } catch (Exception e) {
            System.out.println("Could not load " + file + ": " + e.getMessage());
            return;
        }
        System.out.println("City loaded: " + g.countLocations() + " locations, " + g.countRoads() + " roads.");
        while (true) {
            System.out.println("\n===== " + PROJECT + " : Smart City Network Planner =====");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph Representation)");
            System.out.println("3. Network Check (BFS and DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal and Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            switch (readInt("Choose: ")) {
                case 1: module1(); break;
                case 2: module2(); break;
                case 3: module3(); break;
                case 4: module4(); break;
                case 5: module5(); break;
                case 6: module6(); break;
                case 0: System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ================= helpers =================
    static String readLine(String p) {
        System.out.print(p);
        if (!sc.hasNextLine()) { System.out.println(); System.exit(0); }
        return sc.nextLine().trim();
    }

    static int readInt(String p) {
        while (true) {
            try { return Integer.parseInt(readLine(p)); }
            catch (NumberFormatException e) { System.out.println("Please enter a whole number."); }
        }
    }

    static double readDouble(String p) {
        while (true) {
            try { return Double.parseDouble(readLine(p)); }
            catch (NumberFormatException e) { System.out.println("Please enter a number."); }
        }
    }

    /** Asks for a location name, looks it up in the hash table; returns -1 if not found. */
    static int readLoc(String p) {
        String n = readLine(p).replace(' ', '_');
        int i = g.table.get(n);
        if (i == -1) System.out.println("Location '" + n + "' not found.");
        return i;
    }

    static String pathString(List<Integer> p) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(g.names.get(p.get(i)));
        }
        return sb.toString();
    }

    static String km(double d) { return String.format("%.1f km", d); }

    // ================= Module 1 =================
    static void module1() {
        while (true) {
            System.out.println("\n--- Module 1: Location Directory (Hashing) ---");
            System.out.println("1. Search location\n2. Add location\n3. Delete location\n4. Display hash table\n0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                int i = readLoc("Location name: ");
                if (i != -1) showDetails(i);
            } else if (c == 2) {
                String n = readLine("New location name: ").replace(' ', '_');
                if (n.isEmpty()) { System.out.println("Name cannot be empty."); continue; }
                String t = readLine("Type (H = hospital, N = normal): ").toUpperCase();
                if (!t.equals("H") && !t.equals("N")) { System.out.println("Type must be H or N."); continue; }
                if (g.addLocation(n, t.equals("H")) == -1) System.out.println("'" + n + "' already exists.");
                else System.out.println("Added " + n + ". It has no roads yet - add roads in Module 2.");
            } else if (c == 3) {
                int i = readLoc("Location to delete: ");
                if (i != -1) {
                    String n = g.names.get(i);
                    g.removeLocation(i);
                    System.out.println("Deleted " + n + " and all its roads.");
                }
            } else if (c == 4) {
                g.table.display();
            } else System.out.println("Invalid choice.");
        }
    }

    static void showDetails(int i) {
        System.out.println("Name : " + g.names.get(i));
        System.out.println("Type : " + (g.hospital.get(i) ? "Hospital" : "Normal"));
        System.out.println("Roads (" + g.adj.get(i).size() + "):");
        if (g.adj.get(i).isEmpty()) System.out.println("  (none)");
        for (Graph.Edge e : g.adj.get(i))
            System.out.println("  " + g.names.get(i) + " <-> " + g.names.get(e.to) + " : " + km(e.w));
    }

    // ================= Module 2 =================
    static void module2() {
        while (true) {
            System.out.println("\n--- Module 2: City Map (Graph Representation) ---");
            System.out.println("1. Show adjacency list\n2. Show adjacency matrix\n3. Add road\n4. Remove road\n5. City statistics\n0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) showAdjList();
            else if (c == 2) showMatrix();
            else if (c == 3) {
                int a = readLoc("From location: ");
                if (a == -1) continue;
                int b = readLoc("To location: ");
                if (b == -1) continue;
                double w = readDouble("Distance in km: ");
                if (g.addRoad(a, b, w)) System.out.println("Road added.");
                else System.out.println("Cannot add road (same location, distance <= 0, or road already exists).");
            } else if (c == 4) {
                int a = readLoc("From location: ");
                if (a == -1) continue;
                int b = readLoc("To location: ");
                if (b == -1) continue;
                System.out.println(g.removeRoad(a, b) ? "Road removed." : "There is no road between them.");
            } else if (c == 5) stats();
            else System.out.println("Invalid choice.");
        }
    }

    static void showAdjList() {
        System.out.println("Adjacency list:");
        for (int i = 0; i < g.names.size(); i++) {
            if (!g.active.get(i)) continue;
            StringBuilder sb = new StringBuilder(g.names.get(i) + (g.hospital.get(i) ? " (H)" : "") + " : ");
            if (g.adj.get(i).isEmpty()) sb.append("(no roads)");
            for (Graph.Edge e : g.adj.get(i)) sb.append(g.names.get(e.to)).append("(").append(e.w).append(") ");
            System.out.println(sb);
        }
    }

    static void showMatrix() {
        System.out.println("Adjacency matrix (INF = no direct road):");
        legend();
        printTable(g.matrix);
    }

    static void legend() {
        for (int i = 0; i < g.names.size(); i++)
            if (g.active.get(i)) System.out.println("  " + i + " = " + g.names.get(i));
    }

    static void printTable(double[][] m) {
        StringBuilder h = new StringBuilder(String.format("%5s", ""));
        for (int j = 0; j < m.length; j++) if (g.active.get(j)) h.append(String.format("%6d", j));
        System.out.println(h);
        for (int i = 0; i < m.length; i++) {
            if (!g.active.get(i)) continue;
            StringBuilder r = new StringBuilder(String.format("%4d ", i));
            for (int j = 0; j < m.length; j++) {
                if (!g.active.get(j)) continue;
                r.append(m[i][j] == Graph.INF ? String.format("%6s", "INF") : String.format("%6.1f", m[i][j]));
            }
            System.out.println(r);
        }
    }

    static void stats() {
        System.out.println("Locations: " + g.countLocations());
        System.out.println("Roads    : " + g.countRoads());
        int max = -1;
        for (int i = 0; i < g.names.size(); i++) if (g.active.get(i)) max = Math.max(max, g.adj.get(i).size());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < g.names.size(); i++)
            if (g.active.get(i) && g.adj.get(i).size() == max) sb.append(sb.length() > 0 ? ", " : "").append(g.names.get(i));
        System.out.println("Busiest junction: " + sb + " (" + max + " roads)");
    }

    // ================= Module 3 =================
    static void module3() {
        while (true) {
            System.out.println("\n--- Module 3: Network Check (BFS and DFS) ---");
            System.out.println("1. BFS and DFS order\n2. Is the whole city connected?\n3. Fewest roads between two locations\n0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                int s = readLoc("Start location: ");
                if (s == -1) continue;
                System.out.println("BFS order: " + pathString(g.bfs(s)));
                System.out.println("DFS order: " + pathString(g.dfs(s)));
            } else if (c == 2) {
                ArrayList<ArrayList<Integer>> comps = g.components();
                if (comps.size() == 1) System.out.println("The whole city is connected.");
                else {
                    System.out.println("The city is NOT connected. Separate areas: " + comps.size());
                    for (int i = 0; i < comps.size(); i++)
                        System.out.println("  Area " + (i + 1) + ": " + pathString(comps.get(i)));
                }
            } else if (c == 3) {
                int a = readLoc("From: ");
                if (a == -1) continue;
                int b = readLoc("To: ");
                if (b == -1) continue;
                ArrayList<Integer> p = g.fewestRoads(a, b);
                if (p == null) System.out.println("No route exists between them.");
                else System.out.println("Fewest roads: " + (p.size() - 1) + "\n" + pathString(p));
            } else System.out.println("Invalid choice.");
        }
    }

    // ================= Module 4 =================
    static void module4() {
        int start = readLoc("Central office (start location for Prim): ");
        if (start == -1) return;
        System.out.println("\n=== Kruskal's algorithm (Union-Find) ===");
        double kTotal = kruskal();
        System.out.println("\n=== Prim's algorithm (Min-Heap), central office = " + g.names.get(start) + " ===");
        double pTotal = prim(start);
        System.out.println("\nKruskal total cable: " + km(kTotal));
        System.out.println("Prim total cable   : " + km(pTotal));
        if (Math.abs(kTotal - pTotal) < 1e-9) System.out.println("Both totals are the same. MST verified.");
        else System.out.println("Totals differ: the city is not fully connected, so Prim only covers the central office's area.");
    }

    static double kruskal() {
        ArrayList<double[]> edges = new ArrayList<>();
        for (int i = 0; i < g.names.size(); i++)
            for (Graph.Edge e : g.adj.get(i)) if (i < e.to) edges.add(new double[]{i, e.to, e.w});
        edges.sort((x, y) -> Double.compare(x[2], y[2]));
        DisjointSet ds = new DisjointSet(g.names.size());
        double total = 0; int accepted = 0;
        for (double[] e : edges) {
            int a = (int) e[0], b = (int) e[1];
            String road = g.names.get(a) + " - " + g.names.get(b) + " (" + e[2] + " km)";
            if (ds.union(a, b)) {
                total += e[2]; accepted++;
                System.out.println("ACCEPTED: " + road + "  -> joins two separate groups");
            } else {
                System.out.println("REJECTED: " + road + "  -> already connected, would make a cycle");
            }
        }
        System.out.println("Roads selected: " + accepted);
        return total;
    }

    static double prim(int start) {
        int n = g.names.size();
        double[] key = new double[n]; Arrays.fill(key, Graph.INF);
        int[] par = new int[n]; Arrays.fill(par, -1);
        boolean[] in = new boolean[n];
        MinHeap pq = new MinHeap();
        key[start] = 0; pq.insert(start, 0, -1);
        double total = 0; int count = 0;
        while (!pq.isEmpty()) {
            MinHeap.Item it = pq.extractMin();
            int u = it.v;
            if (in[u]) continue;
            in[u] = true; count++;
            if (par[u] != -1) {
                total += key[u];
                System.out.println("SELECTED: " + g.names.get(par[u]) + " - " + g.names.get(u) + " (" + key[u] + " km)");
            }
            for (Graph.Edge e : g.adj.get(u))
                if (!in[e.to] && e.w < key[e.to]) { key[e.to] = e.w; par[e.to] = u; pq.insert(e.to, e.w, u); }
        }
        System.out.println("Roads selected: " + (count - 1));
        if (count < g.countLocations()) System.out.println("Warning: " + (g.countLocations() - count) + " location(s) cannot be reached from this office.");
        return total;
    }

    // ================= Module 5 =================
    static class Route { double dist; ArrayList<Integer> path; }

    /** Nearest hospital to the emergency (Dijkstra). Returns null if no hospital can reach it. */
    static Route nearestHospital(int emergency) {
        int[] parent = new int[g.names.size()];
        double[] dist = g.dijkstra(emergency, parent);
        int best = -1;
        for (int i = 0; i < g.names.size(); i++)
            if (g.active.get(i) && g.hospital.get(i) && dist[i] < Graph.INF && (best == -1 || dist[i] < dist[best])) best = i;
        if (best == -1) return null;
        Route r = new Route();
        r.dist = dist[best]; r.path = new ArrayList<>();
        for (int v = best; v != -1; v = parent[v]) r.path.add(v);   // hospital ... emergency
        return r;
    }

    static void printRoute(Route r) {
        if (r == null) System.out.println("No hospital can reach this location. Ambulance cannot be dispatched!");
        else System.out.println(pathString(r.path) + " : " + km(r.dist));
    }

    static void module5() {
        int e = readLoc("Emergency location: ");
        if (e == -1) return;
        Route r = nearestHospital(e);
        System.out.println("\nAmbulance route:");
        printRoute(r);
        String ans = readLine("\nClose a road and re-plan? (y/n): ");
        if (!ans.equalsIgnoreCase("y")) return;
        int a = readLoc("Road from: ");
        if (a == -1) return;
        int b = readLoc("Road to: ");
        if (b == -1) return;
        double w = g.getWeight(a, b);
        if (w == -1) { System.out.println("There is no such road."); return; }
        g.removeRoad(a, b);
        System.out.println("Road " + g.names.get(a) + " - " + g.names.get(b) + " is now CLOSED.");
        Route r2 = nearestHospital(e);
        System.out.println("\nNew ambulance route:");
        printRoute(r2);
        if (r != null && r2 != null) System.out.println("Extra distance because of the closure: " + km(r2.dist - r.dist));
        else if (r != null) System.out.println("The closure cuts the emergency location off completely.");
        if (!readLine("Keep this road closed? (y/n): ").equalsIgnoreCase("y")) {
            g.addRoad(a, b, w);
            System.out.println("Road re-opened.");
        }
    }

    // ================= Module 6 =================
    static void module6() {
        g.floyd();
        while (true) {
            System.out.println("\n--- Module 6: Fire Station Planner (Floyd-Warshall) ---");
            System.out.println("1. Shortest distance table (all pairs)\n2. Shortest path between two locations\n3. Recommend fire station location\n0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                System.out.println("All-pairs shortest distance in km (INF = no route):");
                legend();
                printTable(g.fd);
            } else if (c == 2) {
                int a = readLoc("From: ");
                if (a == -1) continue;
                int b = readLoc("To: ");
                if (b == -1) continue;
                ArrayList<Integer> p = g.floydPath(a, b);
                if (p == null) System.out.println("No route exists.");
                else System.out.println(pathString(p) + " : " + km(g.fd[a][b]));
            } else if (c == 3) recommend();
            else System.out.println("Invalid choice.");
        }
    }

    static void recommend() {
        int best = -1; double bestEcc = Graph.INF;
        System.out.println("Farthest distance from each location:");
        for (int i = 0; i < g.names.size(); i++) {
            if (!g.active.get(i)) continue;
            double ecc = 0;
            for (int j = 0; j < g.names.size(); j++) if (g.active.get(j) && j != i) ecc = Math.max(ecc, g.fd[i][j]);
            System.out.println("  " + String.format("%-22s", g.names.get(i)) + (ecc == Graph.INF ? "INF" : km(ecc)));
            if (ecc < bestEcc) { bestEcc = ecc; best = i; }
        }
        if (best == -1) System.out.println("No location can reach every other location (city is not connected).");
        else System.out.println("\nRecommended fire station: " + g.names.get(best) + " (farthest location is only " + km(bestEcc) + " away)");
    }
}
