package graph.topo;

import java.util.*;
import utils.Metrics;

public class TopologicalSort {
    private int n;
    private List<int[]> edges;
    private List<List<Integer>> adj;
    private Metrics metrics;
    public TopologicalSort(int n, List<int[]> edges, Metrics metrics) {
        this.n = n; this.edges = edges; this.metrics = metrics; buildAdj();
    }
    private void buildAdj() {
        adj = new ArrayList<>();
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int[] e: edges) adj.get(e[0]).add(e[1]);
    }
    public List<Integer> kahnOrder() {
        int[] indeg = new int[n];
        for (int i=0;i<n;i++) for (int v: adj.get(i)) indeg[v]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i=0;i<n;i++) if (indeg[i]==0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.remove();
            order.add(u);
            metrics.inc("kahn_pops");
            for (int v: adj.get(u)) {
                metrics.inc("kahn_edge_visits");
                indeg[v]--;
                if (indeg[v]==0) q.add(v);
            }
        }
        if (order.size() != n) return Collections.emptyList(); // cycle
        return order;
    }
}
