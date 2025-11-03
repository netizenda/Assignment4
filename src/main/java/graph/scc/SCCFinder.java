package graph.scc;

import java.util.*;
import utils.Metrics;


public class SCCFinder {
    private int n;
    private List<int[]> edges;
    private List<List<Integer>> adj;
    private int[] index, lowlink;
    private boolean[] onStack;
    private Deque<Integer> stack;
    private int idx;
    private List<List<Integer>> components;
    private Metrics metrics;

    public SCCFinder(int n, List<int[]> edges, Metrics metrics) {
        this.n = n;
        this.edges = edges;
        this.metrics = metrics;
        buildAdj();
    }

    private void buildAdj() {
        adj = new ArrayList<>();
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int[] e: edges) {
            adj.get(e[0]).add(e[1]);
        }
    }

    public List<List<Integer>> run() {
        index = new int[n]; Arrays.fill(index, -1);
        lowlink = new int[n];
        onStack = new boolean[n];
        stack = new ArrayDeque<>();
        components = new ArrayList<>();
        idx = 0;
        for (int v=0; v<n; v++) {
            if (index[v] == -1) strongconnect(v);
        }
        return components;
    }

    private void strongconnect(int v) {
        index[v] = idx;
        lowlink[v] = idx;
        idx++;
        stack.push(v);
        onStack[v] = true;
        metrics.inc("dfs_calls");
        for (int w: adj.get(v)) {
            metrics.inc("edge_visits");
            if (index[w] == -1) {
                strongconnect(w);
                lowlink[v] = Math.min(lowlink[v], lowlink[w]);
            } else if (onStack[w]) {
                lowlink[v] = Math.min(lowlink[v], index[w]);
            }
        }
        if (lowlink[v] == index[v]) {
            List<Integer> comp = new ArrayList<>();
            int w;
            do {
                w = stack.pop();
                onStack[w] = false;
                comp.add(w);
            } while (w != v);
            components.add(comp);
        }
    }
}
