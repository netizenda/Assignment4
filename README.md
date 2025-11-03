# Assignment 4

# Overview 

this project implements 3 core algorithms for directed weighted graphs:

1. SCC - Tarjan approach, finds clusters of mutually reachable vertices
2. Topological Sort - Kahn’s algorithm on the condensed DAG of SCCs
3. Shortest & Longest Paths in DAG - single source relaxation using topological order

each algorithm runs on input graphs described in JSON (`tasks.json` or `inputs.json`).
if a graph has an empty edge list, random edges are generated automatically to ensure connectivity.

# layout

src/
├─ graph/
│ ├─ Main.java → Entry point
│ ├─ scc/SCCFinder
│ ├─ topo/TopologicalSort
│ ├─ dagsp/DAGShortestPath
├─ utils/
│ ├─ GraphLoader.java - json
│ ├─ Metrics.java - operation counters, timing
data/
├─ tasks.json - input graph
└─ output.json - results (auto-generated)

# Depth & Allocation Control
- All recursive calls are bounded by `O(V)` (DFS stack in SCC)
- The rest of the algorithms are iterative (Kahn, DAG relaxations)
- Objects are preallocated (arrays & edge lists) to minimize GC overhead

# example plot

![Performance Plot](data/performance_plot.png)

(time vs n, approximately linear trend)

# Summary

All algorithms behave as expected with O(V + E) time complexity.
Experimental results align with theory runtime grows linearly with graph size.
Constant-factor differences arise mainly from edge density and JVM allocation.
Code is modular, reusable, and supports both manual and generated graphs



