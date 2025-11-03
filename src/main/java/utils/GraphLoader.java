package utils;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

public class GraphLoader {
    public static class GraphData {
        public boolean directed;
        public int n;
        public List<Edge> edges;
        public Integer source;
        public String weight_model;
    }
    public static class Edge { int u,v,w; }

    public static GraphData load(String path) throws IOException {
        String s = new String(Files.readAllBytes(Paths.get(path)));
        Gson gson = new Gson();
        return gson.fromJson(s, GraphData.class);
    }

    public static List<int[]> toIntEdges(List<Edge> edges) {
        List<int[]> res = new ArrayList<>();
        for (Edge e: edges) res.add(new int[]{e.u, e.v, e.w});
        return res;
    }
}
