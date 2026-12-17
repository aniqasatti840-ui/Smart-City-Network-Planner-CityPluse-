import java.io.*;
import java.util.*;

/** City graph: adjacency list + adjacency matrix + hash table of location names. */
public class Graph {
    public static final double INF = Double.POSITIVE_INFINITY;

    public static class Edge {
        int to; double w;
        Edge(int to, double w) { this.to = to; this.w = w; }
    }

    ArrayList<String> names = new ArrayList<>();
    ArrayList<Boolean> hospital = new ArrayList<>();
    ArrayList<Boolean> active = new ArrayList<>();          // false = deleted location
    ArrayList<ArrayList<Edge>> adj = new ArrayList<>();
    double[][] matrix = new double[0][0];
    LocationTable table = new LocationTable(23);
    double[][] fd;   // Floyd-Warshall distances
    int[][] nxt;     // Floyd-Warshall next-hop

    // ---------- locations ----------
    public int addLocation(String name, boolean isHospital) {
        if (table.get(name) != -1) return -1;
        int idx = names.size();
        names.add(name); hospital.add(isHospital); active.add(true);
        adj.add(new ArrayList<>());
        table.put(name, idx);
        rebuildMatrix();
        return idx;
    }

    public void removeLocation(int idx) {
        for (Edge e : adj.get(idx)) adj.get(e.to).removeIf(x -> x.to == idx);
        adj.get(idx).clear();
        active.set(idx, false);
        table.remove(names.get(idx));
        rebuildMatrix();
    }

    // ---------- roads ----------
    public double getWeight(int a, int b) {
        for (Edge e : adj.get(a)) if (e.to == b) return e.w;
        return -1;
    }

    public boolean addRoad(int a, int b, double w) {
        if (a == b || w <= 0 || getWeight(a, b) != -1) return false;
        adj.get(a).add(new Edge(b, w));
        adj.get(b).add(new Edge(a, w));
        rebuildMatrix();
        return true;
    }

    public boolean removeRoad(int a, int b) {
        if (getWeight(a, b) == -1) return false;
        adj.get(a).removeIf(e -> e.to == b);
        adj.get(b).removeIf(e -> e.to == a);
        rebuildMatrix();
        return true;
    }

    public void rebuildMatrix() {
        int n = names.size();
        matrix = new double[n][n];
        for (double[] row : matrix) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) {
            matrix[i][i] = 0;
            for (Edge e : adj.get(i)) matrix[i][e.to] = e.w;
        }
    }

    public int countLocations() {
        int c = 0;
        for (boolean a : active) if (a) c++;
        return c;
    }

    public int countRoads() {
        int c = 0;
        for (ArrayList<Edge> l : adj) c += l.size();
        return c / 2;
    }

    // ---------- file loading ----------
    public void load(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            ArrayList<String> lines = new ArrayList<>();
            String s;
            while ((s = br.readLine()) != null) if (!s.trim().isEmpty()) lines.add(s.trim());
            String[] first = lines.get(0).split("\\s+");
            int n = Integer.parseInt(first[0]), m = Integer.parseInt(first[1]);
            if (lines.size() < 1 + n + m) throw new IOException("file has fewer lines than expected");
            for (int i = 1; i <= n; i++) {
                String[] p = lines.get(i).split("\\s+");
                if (addLocation(p[0], p[1].equalsIgnoreCase("H")) == -1)
                    throw new IOException("duplicate location " + p[0]);
            }
            for (int i = n + 1; i <= n + m; i++) {
                String[] p = lines.get(i).split("\\s+");
                int a = table.get(p[0]), b = table.get(p[1]);   // hash table: name -> index
                if (a == -1 || b == -1) throw new IOException("unknown location in road: " + lines.get(i));
                addRoad(a, b, Double.parseDouble(p[2]));
            }
        }
    }

    // ---------- BFS / DFS ----------
    public ArrayList<Integer> bfs(int s) {
        boolean[] seen = new boolean[names.size()];
        ArrayList<Integer> order = new ArrayList<>();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        seen[s] = true; q.add(s);
        while (!q.isEmpty()) {
            int u = q.poll(); order.add(u);
            for (Edge e : adj.get(u)) if (!seen[e.to]) { seen[e.to] = true; q.add(e.to); }
        }
        return order;
    }

    public ArrayList<Integer> dfs(int s) {
        ArrayList<Integer> order = new ArrayList<>();
        dfsVisit(s, new boolean[names.size()], order);
        return order;
    }

    private void dfsVisit(int u, boolean[] seen, ArrayList<Integer> order) {
        seen[u] = true; order.add(u);
        for (Edge e : adj.get(u)) if (!seen[e.to]) dfsVisit(e.to, seen, order);
    }

    public ArrayList<ArrayList<Integer>> components() {
        boolean[] seen = new boolean[names.size()];
        ArrayList<ArrayList<Integer>> comps = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            if (!active.get(i) || seen[i]) continue;
            ArrayList<Integer> c = bfs(i);
            for (int v : c) seen[v] = true;
            comps.add(c);
        }
        return comps;
    }

    /** Path with the fewest roads (BFS), or null if unreachable. */
    public ArrayList<Integer> fewestRoads(int a, int b) {
        int[] parent = new int[names.size()];
        Arrays.fill(parent, -2);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        parent[a] = -1; q.add(a);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (Edge e : adj.get(u)) if (parent[e.to] == -2) { parent[e.to] = u; q.add(e.to); }
        }
        if (parent[b] == -2) return null;
        ArrayList<Integer> path = new ArrayList<>();
        for (int v = b; v != -1; v = parent[v]) path.add(0, v);
        return path;
    }

    // ---------- Dijkstra ----------
    /** Fills parent[] (-1 = none) and returns dist[] from src. */
    public double[] dijkstra(int src, int[] parent) {
        int n = names.size();
        double[] dist = new double[n];
        Arrays.fill(dist, INF); Arrays.fill(parent, -1);
        boolean[] done = new boolean[n];
        MinHeap pq = new MinHeap();
        dist[src] = 0; pq.insert(src, 0, -1);
        while (!pq.isEmpty()) {
            MinHeap.Item it = pq.extractMin();
            int u = it.v;
            if (done[u]) continue;
            done[u] = true;
            for (Edge e : adj.get(u)) {
                if (dist[u] + e.w < dist[e.to]) {
                    dist[e.to] = dist[u] + e.w;
                    parent[e.to] = u;
                    pq.insert(e.to, dist[e.to], u);
                }
            }
        }
        return dist;
    }

    // ---------- Floyd-Warshall ----------
    public void floyd() {
        int n = names.size();
        fd = new double[n][n]; nxt = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                fd[i][j] = matrix[i][j];
                nxt[i][j] = (matrix[i][j] < INF) ? j : -1;
            }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (fd[i][k] + fd[k][j] < fd[i][j]) {
                        fd[i][j] = fd[i][k] + fd[k][j];
                        nxt[i][j] = nxt[i][k];
                    }
    }

    public ArrayList<Integer> floydPath(int u, int v) {
        if (fd[u][v] == INF) return null;
        ArrayList<Integer> p = new ArrayList<>();
        p.add(u);
        while (u != v) { u = nxt[u][v]; p.add(u); }
        return p;
    }
}
