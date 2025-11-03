package utils;

import org.knowm.xchart.*;
import org.knowm.xchart.style.markers.SeriesMarkers;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

public class Plotter {

    public static void main(String[] args) throws Exception {
        String file = args.length > 0 ? args[0] : "data/output.json";
        String outFile = "data/performance_plot.png";

        String json = Files.readString(Paths.get(file));
        JsonElement elem = JsonParser.parseString(json);

        // 1
        if (elem.isJsonObject()) {
            JsonObject obj = elem.getAsJsonObject();
            int n = obj.get("n").getAsInt();
            double t = obj.get("time_ms").getAsDouble();
            createPlot(
                    new int[]{n},
                    new double[]{t},
                    "Heap/Graph Performance",
                    outFile
            );
            return;
        }

        // 2 (array)
        JsonArray arr = elem.getAsJsonArray();
        List<Integer> nList = new ArrayList<>();
        List<Double> tList = new ArrayList<>();

        for (JsonElement e : arr) {
            JsonObject o = e.getAsJsonObject();
            nList.add(o.get("n").getAsInt());
            tList.add(o.get("time_ms").getAsDouble());
        }

        int[] nArr = nList.stream().mapToInt(i -> i).toArray();
        double[] tArr = tList.stream().mapToDouble(i -> i).toArray();

        createPlot(nArr, tArr, "Runtime vs Graph Size", outFile);
    }

    private static void createPlot(int[] n, double[] time, String title, String outFile) throws Exception {
        double[] nAsDouble = new double[n.length];
        for (int i = 0; i < n.length; i++) {
            nAsDouble[i] = n[i];
        }

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(600)
                .title(title)
                .xAxisTitle("Vertices (n)")
                .yAxisTitle("Time (ms)")
                .build();

        XYSeries series = chart.addSeries("Runtime", nAsDouble, time);
        series.setMarker(SeriesMarkers.CIRCLE);

        BitmapEncoder.saveBitmap(chart, outFile, BitmapEncoder.BitmapFormat.PNG);
        System.out.println("Saved plot to " + outFile);
    }

}
