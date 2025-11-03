package graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import graph.scc.SCCFinder;
import utils.Metrics;
import java.util.*;

public class SCCFinderTest {
    @Test
    public void testSimpleCycle() {
        int n = 3;
        List<int[]> edges = Arrays.asList(
                new int[]{0,1,0}, new int[]{1,2,0}, new int[]{2,0,0});
        Metrics m = new Metrics();
        SCCFinder s = new SCCFinder(n, edges, m);
        List<List<Integer>> comps = s.run();
        assertEquals(1, comps.size());
        assertEquals(3, comps.get(0).size());
    }
}
