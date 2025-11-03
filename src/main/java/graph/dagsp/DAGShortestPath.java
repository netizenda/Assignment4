package graph.dagsp;

import java.util.*;
import utils.Metrics;

public class DAGShortestPath {
    private int n;
    private List<int[]> edges;
    private List<List<int[]>> adj;
    private Metrics metrics;

    public DAGShortestPath(int n, List<int[]> edges, Metrics metrics) {
        this.n = n; this.edges = edges; this.metrics = metrics;
        buildAdj();
    }

    private void buildAdj() {
        adj = new ArrayList<>();
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int[] e: edges) {
            adj.get(e[0]).add(new int[]{e[1], e[2]});
        }
    }

    public long[] shortestFrom(int source, List<Integer> topo) {
        final long INF = Long.MAX_VALUE/4;
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[source]=0;
        for (int u: topo) {
            if (dist[u]==INF) continue;
            for (int[] p: adj.get(u)) {
                int v = p[0], w = p[1];
                metrics.inc("relaxations");
                if (dist[u] + w < dist[v]) dist[v] = dist[u] + w;
            }
        }
        return dist;
    }

    public long[] longestFrom(int source, List<Integer> topo) {
        final long NEG = Long.MIN_VALUE/4;
        long[] dist = new long[n];
        Arrays.fill(dist, NEG);
        dist[source]=0;
        for (int u: topo) {
            if (dist[u]==NEG) continue;
            for (int[] p: adj.get(u)) {
                int v = p[0], w = p[1];
                metrics.inc("relaxations");
                if (dist[u] + w > dist[v]) dist[v] = dist[u] + w;
            }
        }
        return dist;
    }

    public List<Integer> reconstructPath(int source, int target, long[] dist, List<Integer> topo) {
        // naive backtracking using parent map - we build parents via relaxation pass
        Map<Integer,Integer> parent = new HashMap<>();
        final long INF = Long.MAX_VALUE/4;
        long[] d = new long[n]; Arrays.fill(d, INF); d[source]=0;
        for (int u: topo) {
            if (d[u]==INF) continue;
            for (int[] p: adj.get(u)) {
                int v=p[0], w=p[1];
                if (d[u]+w < d[v]) {
                    d[v]=d[u]+w; parent.put(v,u);
                }
            }
        }
        if (!parent.containsKey(target) && target!=source) return Collections.emptyList();
        LinkedList<Integer> path = new LinkedList<>();
        int cur = target; path.addFirst(cur);
        while (cur!=source) { cur = parent.get(cur); path.addFirst(cur); }
        return path;
    }
}
