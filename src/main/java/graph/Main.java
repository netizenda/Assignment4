package graph;

import java.util.*;
import java.nio.file.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import graph.scc.SCCFinder;
import graph.topo.TopologicalSort;
import graph.dagsp.DAGShortestPath;
import utils.Metrics;
import utils.GraphLoader;

public class Main {
    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0] : "data/tasks.json";
        System.out.println("Loading " + path);

        GraphLoader.GraphData gd = GraphLoader.load(path);
        List<int[]> edges = GraphLoader.toIntEdges(gd.edges);

        if (edges == null || edges.isEmpty()) {
            edges = generateEdges(gd.n);
            System.out.println("Generated " + edges.size() + " random edges for n=" + gd.n);
        }

        long startTime = System.currentTimeMillis();
        Metrics m = new Metrics();

        SCCFinder scc = new SCCFinder(gd.n, edges, m);
        List<List<Integer>> comps = scc.run();
        int sccCount = comps.size();
        System.out.println("SCC count: " + sccCount);

        int[] compIndex = new int[gd.n];
        for (int i = 0; i < comps.size(); i++)
            for (int v : comps.get(i))
                compIndex[v] = i;

        List<int[]> condEdges = new ArrayList<>();
        for (int[] e : edges) {
            int cu = compIndex[e[0]], cv = compIndex[e[1]];
            if (cu != cv)
                condEdges.add(new int[] { cu, cv, e[2] });
        }

        TopologicalSort topo = new TopologicalSort(sccCount, condEdges, m);
        List<Integer> order = topo.kahnOrder();
        System.out.println("Topo order: " + order);

        DAGShortestPath dsp = new DAGShortestPath(sccCount, condEdges, m);
        int sourceComp = compIndex[0];
        long[] shortest = dsp.shortestFrom(sourceComp, order);
        long[] longest = dsp.longestFrom(sourceComp, order);

        long endTime = System.currentTimeMillis();
        long timeMs = endTime - startTime;

        System.out.println("Time: " + timeMs + " ms");
        System.out.println("Metrics: " + m);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("input_file", path);
        result.put("n", gd.n);
        result.put("scc_count", sccCount);
        result.put("topological_order", order);
        result.put("shortest", shortest);
        result.put("longest", longest);
        result.put("metrics", m.snapshot());
        result.put("time_ms", timeMs);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String jsonOut = gson.toJson(result);

        Files.write(Paths.get("data/output.json"), jsonOut.getBytes());
        System.out.println("Results saved");
    }

    private static List<int[]> generateEdges(int n) {
        Random rand = new Random(42);
        List<int[]> edges = new ArrayList<>();
        for (int i = 1; i < n; i++) {
            int u = rand.nextInt(i);
            int w = 1 + rand.nextInt(50);
            edges.add(new int[] { u, i, w });
        }
        int extra = Math.min(n * 3, 20000);
        for (int i = 0; i < extra; i++) {
            int u = rand.nextInt(n);
            int v = rand.nextInt(n);
            if (u != v)
                edges.add(new int[] { u, v, 1 + rand.nextInt(100) });
        }
        return edges;
    }
}
