
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

class ShortestPathDirectedAcyclicGraph {

    record Edge(int to, int weight) {
    };

    public int[] shortestPathDAG(int n, List<List<Edge>> adj, int src) {
        // 1. topological sort
        boolean[] visited = new boolean[n];
        Stack<Integer> stack = new Stack<>();

        for (int node = 0; node < n; node++) {
            if (!visited[node]) {
                topoSort(adj, visited, stack, node);
            }
        }

        // 2. initialize distances
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[src] = 0;

        // 3. Relax edges in topo order
        while (!stack.isEmpty()) {
            int current = stack.pop();
            if (dist[current] != Integer.MAX_VALUE) {
                for (Edge edge : adj.get(current)) {
                    int neighbor = edge.to, w = edge.weight;
                    if (dist[current] + w < dist[neighbor]) {
                        dist[neighbor] = dist[current] + w;
                    }
                }
            }
        }

        return dist;
    }

    private void topoSort(List<List<Edge>> adj, boolean[] visited, Stack<Integer> stack, int node) {
        visited[node] = true;

        for (Edge edge : adj.get(node)) {
            if (!visited[edge.to]) {
                topoSort(adj, visited, stack, edge.to);
            }
        }

        stack.push(node);
    }

}
/*
 * 🚀 Key Idea
 * 
 * In a DAG, there are no cycles — which means you can use Topological Sorting
 * to compute shortest paths efficiently.
 * 
 * The algorithm works for weighted DAGs (both positive and negative weights),
 * unlike Dijkstra which fails for negatives.
 * 
 * 🧩 Algorithm Intuition
 * 
 * Topologically sort all vertices (order such that for every directed edge u →
 * v, u comes before v).
 * 
 * Initialize all distances to infinity except the source (dist[src] = 0).
 * 
 * Process vertices in topological order:
 * 
 * For each vertex u, relax all its outgoing edges u → v (i.e., update dist[v] =
 * min(dist[v], dist[u] + weight(u,v))).
 * 
 * Because of the topological order, each vertex is processed after all possible
 * shortest paths to it have been computed.
 */



















































import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * SHORTEST PATH IN A WEIGHTED DIRECTED ACYCLIC GRAPH (DAG)
 * USING TOPOLOGICAL SORT + EDGE RELAXATION.
 *
 * PROBLEM:
 *
 * Given a weighted directed graph represented by an adjacency list
 * and a source vertex, find the shortest distance from the source
 * to every other vertex.
 *
 * The graph must be a Directed Acyclic Graph (DAG).
 *
 *
 * EDGE REPRESENTATION:
 *
 *     record Edge(int to, int weight)
 *
 *     Each edge represents:
 *
 *         currentNode ----(weight)----> edge.to()
 *
 *     For example:
 *
 *         0 ----(5)----> 1
 *         0 ----(3)----> 2
 *         2 ----(-4)---> 1
 *
 *     This represents three directed weighted edges.
 *
 *
 * IMPORTANT:
 *
 *     1. The graph must be directed.
 *
 *     2. The graph must be acyclic.
 *
 *     3. Edge weights can be positive, zero, or negative.
 *
 *     4. The algorithm calculates shortest distances from ONE source.
 *
 *     5. Vertices unreachable from the source retain Long.MAX_VALUE.
 *
 *
 * ================================================================
 * CORE IDEA
 * ================================================================
 *
 * Why can we find shortest paths efficiently in a DAG?
 *
 * Because a DAG has no cycles, we can arrange its vertices in
 * topological order.
 *
 * Topological order guarantees:
 *
 *     For every directed edge u -> v:
 *
 *         u appears before v.
 *
 * This gives us an important property:
 *
 *     When we process a vertex u, all possible incoming paths
 *     to u have already been considered.
 *
 * Therefore, its shortest distance is finalized before we
 * relax its outgoing edges.
 *
 *
 * ================================================================
 * ALGORITHM OVERVIEW
 * ================================================================
 *
 * We divide the algorithm into THREE MAIN PHASES:
 *
 *     PHASE 1: TOPOLOGICAL SORTING
 *
 *         Find a topological ordering of all vertices.
 *
 *         Use DFS:
 *
 *             1. Visit each unvisited vertex.
 *             2. Explore all outgoing neighbors.
 *             3. Add the current vertex to a stack after
 *                processing all its neighbors.
 *             4. Pop the stack to obtain topological order.
 *
 *         We also maintain inPath[] to detect cycles.
 *
 *         If a cycle exists, throw an exception because
 *         topological sorting is impossible.
 *
 *
 *     PHASE 2: DISTANCE INITIALIZATION
 *
 *         Create a distance array.
 *
 *             dist[i] = Shortest distance from source to i.
 *
 *         Initially:
 *
 *             dist[i] = INFINITY
 *
 *         Except:
 *
 *             dist[src] = 0
 *
 *
 *     PHASE 3: EDGE RELAXATION
 *
 *         Process vertices in topological order.
 *
 *         For every vertex u:
 *
 *             1. If u is unreachable, skip it.
 *
 *             2. Otherwise, explore all outgoing edges u -> v.
 *
 *             3. Relax every edge:
 *
 *                    dist[v] = min(
 *                        dist[v],
 *                        dist[u] + weight(u, v)
 *                    )
 *
 *
 * ================================================================
 * UNDERSTANDING EDGE RELAXATION
 * ================================================================
 *
 * What does relaxation mean?
 *
 * Suppose we know:
 *
 *     dist[u] = 5
 *
 * And there is an edge:
 *
 *     u ----(3)----> v
 *
 * Then we have discovered a path to v with total cost:
 *
 *     dist[u] + weight(u, v)
 *
 *     = 5 + 3
 *     = 8
 *
 * Now compare this newly discovered path with the existing
 * shortest distance to v.
 *
 *     dist[v] = min(dist[v], 8)
 *
 * If the new path is cheaper, update dist[v].
 *
 * In code:
 *
 *     long newDistance = dist[u] + edge.weight();
 *
 *     if (newDistance < dist[v]) {
 *         dist[v] = newDistance;
 *     }
 *
 *
 * ================================================================
 * DRY RUN
 * ================================================================
 *
 * Consider this weighted DAG:
 *
 *         0 --------(2)--------> 1
 *         |                      |
 *         |                      |
 *         (1)                    (3)
 *         |                      |
 *         v                      v
 *         2 --------(-5)-------> 3
 *                                   \
 *                                    \ (2)
 *                                     \
 *                                      v
 *                                      4
 *
 * Edges:
 *
 *     0 -> 1, weight =  2
 *     0 -> 2, weight =  1
 *     1 -> 3, weight =  3
 *     2 -> 3, weight = -5
 *     3 -> 4, weight =  2
 *
 * Source = 0
 *
 *
 * PHASE 1: TOPOLOGICAL SORT
 *
 * One possible topological order:
 *
 *     [0, 2, 1, 3, 4]
 *
 * Notice:
 *
 *     Every source vertex of an edge appears before its destination.
 *
 *
 * PHASE 2: INITIALIZE DISTANCES
 *
 *     Source = 0
 *
 *     Initially:
 *
 *     dist[0] = 0
 *     dist[1] = INF
 *     dist[2] = INF
 *     dist[3] = INF
 *     dist[4] = INF
 *
 *     Distance array:
 *
 *         [0, INF, INF, INF, INF]
 *
 *
 * PHASE 3: RELAX EDGES IN TOPOLOGICAL ORDER
 *
 * ---------------------------------------------------------------
 * PROCESS NODE 0
 * ---------------------------------------------------------------
 *
 *     Current distance:
 *
 *         dist[0] = 0
 *
 *     Outgoing edges:
 *
 *         0 -> 1, weight = 2
 *         0 -> 2, weight = 1
 *
 *     Relax 0 -> 1:
 *
 *         dist[1] = min(INF, 0 + 2)
 *                 = 2
 *
 *     Relax 0 -> 2:
 *
 *         dist[2] = min(INF, 0 + 1)
 *                 = 1
 *
 *     Distance array:
 *
 *         [0, 2, 1, INF, INF]
 *
 *
 * ---------------------------------------------------------------
 * PROCESS NODE 2
 * ---------------------------------------------------------------
 *
 *     Current distance:
 *
 *         dist[2] = 1
 *
 *     Outgoing edge:
 *
 *         2 -> 3, weight = -5
 *
 *     Relax:
 *
 *         dist[3] = min(INF, 1 + (-5))
 *                 = -4
 *
 *     Distance array:
 *
 *         [0, 2, 1, -4, INF]
 *
 *
 * ---------------------------------------------------------------
 * PROCESS NODE 1
 * ---------------------------------------------------------------
 *
 *     Current distance:
 *
 *         dist[1] = 2
 *
 *     Outgoing edge:
 *
 *         1 -> 3, weight = 3
 *
 *     Relax:
 *
 *         dist[3] = min(-4, 2 + 3)
 *                 = min(-4, 5)
 *                 = -4
 *
 *     No update is required because we already found a cheaper path.
 *
 *     Distance array:
 *
 *         [0, 2, 1, -4, INF]
 *
 *
 * ---------------------------------------------------------------
 * PROCESS NODE 3
 * ---------------------------------------------------------------
 *
 *     Current distance:
 *
 *         dist[3] = -4
 *
 *     Outgoing edge:
 *
 *         3 -> 4, weight = 2
 *
 *     Relax:
 *
 *         dist[4] = min(INF, -4 + 2)
 *                 = -2
 *
 *     Distance array:
 *
 *         [0, 2, 1, -4, -2]
 *
 *
 * ---------------------------------------------------------------
 * PROCESS NODE 4
 * ---------------------------------------------------------------
 *
 *     Node 4 has no outgoing edges.
 *
 *     Nothing to relax.
 *
 *
 * FINAL DISTANCE ARRAY:
 *
 *     [0, 2, 1, -4, -2]
 *
 *
 * SHORTEST PATHS:
 *
 *     0 -> 0              Cost =  0
 *     0 -> 1              Cost =  2
 *     0 -> 2              Cost =  1
 *     0 -> 2 -> 3         Cost = -4
 *     0 -> 2 -> 3 -> 4    Cost = -2
 *
 *
 * ================================================================
 * WHY DOES TOPOLOGICAL ORDER MAKE THIS WORK?
 * ================================================================
 *
 * Consider:
 *
 *         0 ------> 1 ------> 3
 *          \                  ^
 *           \                 |
 *            v                |
 *             2 ---------------+
 *
 * Topological ordering ensures that nodes 0 and 2 are processed
 * before node 3.
 *
 * Therefore, by the time we process node 3, all its incoming
 * paths from reachable predecessors have already been considered.
 *
 * Consequently, dist[3] is already the shortest possible distance.
 *
 * We can safely relax all outgoing edges of node 3.
 *
 *
 * ================================================================
 * WHY DO WE SKIP UNREACHABLE NODES?
 * ================================================================
 *
 * Suppose:
 *
 *     dist[current] = INFINITY
 *
 * We must NOT calculate:
 *
 *     dist[current] + weight
 *
 * Because adding a weight to an infinity sentinel can cause
 * overflow or produce an incorrect value.
 *
 * Therefore:
 *
 *     if (dist[current] == INF) {
 *         continue;
 *     }
 *
 *
 * ================================================================
 * WHY CAN WE HANDLE NEGATIVE WEIGHTS?
 * ================================================================
 *
 * Dijkstra's algorithm relies on the property that finalizing
 * the shortest distance of a vertex is safe when all edge
 * weights are non-negative.
 *
 * Negative edge weights break this property.
 *
 * However, in a DAG, topological order guarantees that all
 * incoming paths to a vertex are processed before that vertex.
 *
 * Therefore, even with negative weights, we can safely finalize
 * the shortest distance when processing each vertex.
 *
 * A DAG cannot contain a directed cycle, so it also cannot
 * contain a negative-weight directed cycle.
 *
 *
 * ================================================================
 * TIME COMPLEXITY
 * ================================================================
 *
 * Let:
 *
 *     V = Number of vertices.
 *     E = Number of directed edges.
 *
 * PHASE 1: TOPOLOGICAL SORTING
 *
 *     1. Initializing visited[] and inPath[]:
 *            O(V)
 *
 *     2. DFS traversal:
 *            Every vertex is visited exactly once.
 *            Every directed edge is examined exactly once.
 *
 *            O(V + E)
 *
 *     3. Pushing each vertex onto the stack:
 *            O(V)
 *
 *     Total:
 *
 *            O(V + E)
 *
 *
 * PHASE 2: DISTANCE INITIALIZATION
 *
 *     Arrays.fill(dist, INFINITY):
 *
 *            O(V)
 *
 *     dist[src] = 0:
 *
 *            O(1)
 *
 *
 * PHASE 3: EDGE RELAXATION
 *
 *     Every vertex is removed from the topological stack exactly once.
 *
 *     Every directed edge is relaxed exactly once.
 *
 *     Vertex processing:
 *
 *            O(V)
 *
 *     Edge processing:
 *
 *            O(E)
 *
 *     Total:
 *
 *            O(V + E)
 *
 *
 * OVERALL TIME COMPLEXITY:
 *
 *     O(V + E) + O(V) + O(V + E)
 *
 *     = O(V + E)
 *
 *
 * ================================================================
 * SPACE COMPLEXITY
 * ================================================================
 *
 *     1. visited[]:
 *            O(V)
 *
 *     2. inPath[]:
 *            O(V)
 *
 *     3. Topological stack:
 *            O(V)
 *
 *     4. Distance array:
 *            O(V)
 *
 *     5. Recursive DFS call stack:
 *            O(V) in the worst case.
 *
 *     Total auxiliary space:
 *
 *            O(V)
 *
 *     Input adjacency list is not included.
 *
 *
 * ================================================================
 * IMPORTANT INTERVIEW TAKEAWAYS
 * ================================================================
 *
 *     1. Why topological sorting?
 *
 *        It guarantees that all predecessors of a vertex are
 *        processed before that vertex.
 *
 *     2. Why edge relaxation?
 *
 *        To determine whether a newly discovered path is cheaper
 *        than the previously known path.
 *
 *     3. Why skip INF vertices?
 *
 *        To avoid calculating distances from unreachable vertices.
 *
 *     4. Why does this support negative weights?
 *
 *        Because the DAG's topological order guarantees that
 *        all possible incoming paths are processed first.
 *
 *     5. Why not Dijkstra?
 *
 *        Dijkstra is not generally correct for graphs with
 *        negative edge weights.
 *
 *     6. What if the graph has a cycle?
 *
 *        Topological sorting is impossible.
 *        This implementation explicitly detects and rejects cycles.
 *
 *     7. What about unreachable vertices?
 *
 *        They retain Long.MAX_VALUE.
 *
 *     8. Why long[] instead of int[]?
 *
 *        Multiple edge weights are added together.
 *        Their sum can exceed the range of int.
 *
 *        Using long[] provides a larger range.
 *
 *     9. Can we use BFS instead of DFS for topological sorting?
 *
 *        Yes. Kahn's algorithm can generate the topological order.
 *        The same edge-relaxation phase can then be used.
 */
class ShortestPathDirectedAcyclicGraph {

    /*
     * Represents a directed weighted edge:
     *
     *     currentNode ----(weight)----> to
     *
     * Example:
     *
     *     new Edge(3, -5)
     *
     * Means:
     *
     *     Current node has an outgoing edge to node 3
     *     with weight -5.
     */
    record Edge(int to, int weight) {
    }

    public long[] shortestPathDAG(
            int n,
            List<List<Edge>> adj,
            int src) {

        // Validate the source and graph dimensions.
        if (n < 0 || adj == null || adj.size() != n) {
            throw new IllegalArgumentException("Invalid graph dimensions.");
        }

        if (src < 0 || src >= n) {
            throw new IllegalArgumentException("Invalid source vertex.");
        }

        /*
         * ============================================================
         * PHASE 1: TOPOLOGICAL SORTING
         * ============================================================
         *
         * We use DFS to calculate the topological ordering.
         *
         * visited[]:
         *     Tracks whether a vertex has been visited.
         *
         * inPath[]:
         *     Tracks whether a vertex is currently part of the
         *     active DFS recursion path.
         *
         * stack:
         *     Stores vertices in reverse DFS finishing order.
         *
         * Popping the stack gives topological order.
         */

        boolean[] visited = new boolean[n];

        boolean[] inPath = new boolean[n];

        /*
         * ArrayDeque is used as a stack.
         *
         * push() -> Adds at the front.
         * pop()  -> Removes from the front.
         *
         * Prefer ArrayDeque over the legacy Stack class.
         */
        Deque<Integer> stack = new ArrayDeque<>();

        /*
         * Process every vertex.
         *
         * This is important because the graph might be disconnected.
         *
         * Even disconnected vertices must be included in the
         * topological ordering.
         */
        for (int node = 0; node < n; node++) {

            if (!visited[node]) {

                /*
                 * If DFS returns false, the graph contains a cycle.
                 *
                 * A DAG is mandatory for this shortest-path algorithm.
                 */
                if (!topoSort(adj, visited, inPath, stack, node)) {

                    throw new IllegalArgumentException(
                            "Cycle detected! Shortest path DAG algorithm "
                                    + "requires a Directed Acyclic Graph."
                    );
                }
            }
        }

        /*
         * At this point, stack contains all vertices.
         *
         * Popping vertices gives a valid topological ordering.
         *
         * Example:
         *
         *     Stack finishing order: [3, 2, 1, 0]
         *
         *     Pop order:             [0, 1, 2, 3]
         *
         *
         * ============================================================
         * PHASE 2: INITIALIZE DISTANCES
         * ============================================================
         */

        /*
         * Long.MAX_VALUE represents infinity.
         *
         * A long[] is used instead of int[] because shortest-path
         * values are obtained by adding multiple edge weights.
         *
         * This avoids int overflow for large path costs.
         */
        long[] dist = new long[n];

        Arrays.fill(dist, Long.MAX_VALUE);

        /*
         * Distance from source to itself is always 0.
         */
        dist[src] = 0L;

        /*
         * ============================================================
         * PHASE 3: RELAX EDGES IN TOPOLOGICAL ORDER
         * ============================================================
         *
         * This is the most important part of the algorithm.
         *
         * Process each vertex in topological order.
         */
        while (!stack.isEmpty()) {

            /*
             * Get the next vertex in topological order.
             *
             * Every predecessor of current has already been processed.
             */
            int current = stack.pop();

            /*
             * If current is unreachable from the source:
             *
             *     dist[current] == Long.MAX_VALUE
             *
             * There is no reason to relax its outgoing edges.
             *
             * Also, never add an edge weight to the infinity sentinel.
             */
            if (dist[current] == Long.MAX_VALUE) {
                continue;
            }

            /*
             * Explore every outgoing edge of current.
             *
             * For every edge:
             *
             *     current ----(weight)----> neighbor
             *
             * Calculate the distance through current.
             */
            for (Edge edge : adj.get(current)) {

                // Destination vertex of the current edge.
                int neighbor = edge.to();

                // Weight of the current edge.
                int weight = edge.weight();

                /*
                 * Calculate the new possible distance.
                 *
                 * Example:
                 *
                 *     dist[current] = 5
                 *     weight        = 3
                 *
                 *     newDistance  = 8
                 *
                 * Since dist[] is long, the addition is performed
                 * using long arithmetic.
                 */
                long newDistance = dist[current] + weight;

                /*
                 * RELAXATION:
                 *
                 * Compare the newly discovered path with the
                 * currently known shortest distance.
                 *
                 * If the new path is shorter, update dist[neighbor].
                 */
                if (newDistance < dist[neighbor]) {

                    dist[neighbor] = newDistance;
                }
            }
        }

        /*
         * ============================================================
         * FINAL RESULT
         * ============================================================
         *
         * dist[i] contains the shortest distance from src to i.
         *
         * If dist[i] == Long.MAX_VALUE:
         *
         *     Vertex i is unreachable from src.
         */
        return dist;
    }

    /*
     * ================================================================
     * DFS-BASED TOPOLOGICAL SORT WITH CYCLE DETECTION
     * ================================================================
     *
     * Returns:
     *
     *     true  -> DFS completed successfully; no cycle detected.
     *
     *     false -> A directed cycle was detected.
     *
     *
     * DFS STATES:
     *
     *     visited[node] = false
     *     inPath[node]  = false
     *
     *         Node has not been visited.
     *
     *
     *     visited[node] = true
     *     inPath[node]  = true
     *
     *         Node is currently being explored.
     *
     *
     *     visited[node] = true
     *     inPath[node]  = false
     *
     *         Node has been completely processed.
     *
     *
     * CYCLE DETECTION:
     *
     *     If an edge points to a node that is already in the
     *     current DFS recursion path, we have found a cycle.
     *
     *     if (inPath[neighbor]) {
     *         return false;
     *     }
     *
     *
     * FINISHING ORDER:
     *
     *     Add a node to the stack only after processing
     *     all its outgoing neighbors.
     *
     *     This is what gives us topological ordering.
     */
    private boolean topoSort(
            List<List<Edge>> adj,
            boolean[] visited,
            boolean[] inPath,
            Deque<Integer> stack,
            int node) {

        // Mark current node as visited.
        visited[node] = true;

        // Mark current node as part of the active DFS recursion path.
        inPath[node] = true;

        // Explore all outgoing neighbors.
        for (Edge edge : adj.get(node)) {

            int neighbor = edge.to();

            // Validate the destination vertex.
            if (neighbor < 0 || neighbor >= visited.length) {
                throw new IllegalArgumentException(
                        "Invalid edge destination: " + neighbor
                );
            }

            /*
             * CASE 1: CYCLE DETECTED
             *
             * An edge to a node already present in the active
             * DFS recursion path is a back edge.
             *
             * Back edge => Directed cycle.
             *
             * Example:
             *
             *     0 -> 1 -> 2
             *     ^         |
             *     |_________|
             *
             * When processing node 2, we encounter node 0.
             *
             * Node 0 is still in the active recursion path.
             *
             * Therefore, a cycle exists.
             */
            if (inPath[neighbor]) {

                inPath[node] = false;

                return false;
            }

            /*
             * CASE 2: UNVISITED NEIGHBOR
             *
             * Recursively process the neighbor.
             *
             * If any recursive call detects a cycle,
             * propagate the failure to the caller.
             */
            if (!visited[neighbor]) {

                if (!topoSort(
                        adj,
                        visited,
                        inPath,
                        stack,
                        neighbor)) {

                    /*
                     * Remove current node from the active DFS path
                     * while unwinding recursion.
                     */
                    inPath[node] = false;

                    return false;
                }
            }

            /*
             * CASE 3: ALREADY PROCESSED NEIGHBOR
             *
             * visited[neighbor] == true
             * inPath[neighbor] == false
             *
             * The neighbor has already been completely processed.
             *
             * This is NOT a cycle.
             *
             * Nothing additional is required.
             */
        }

        /*
         * All outgoing neighbors have been successfully processed.
         *
         * Current node is no longer part of the active DFS path.
         */
        inPath[node] = false;

        /*
         * Add the current node after processing all neighbors.
         *
         * This produces DFS finishing order.
         *
         * Popping the stack later reverses this order and gives
         * the required topological ordering.
         */
        stack.push(node);

        return true;
    }
}


/*
 * ================================================================
 * COMPARISON WITH OTHER SHORTEST-PATH ALGORITHMS
 * ================================================================
 *
 * ---------------------------------------------------------------
 * 1. BFS - UNWEIGHTED GRAPH
 * ---------------------------------------------------------------
 *
 *     Suitable for:
 *
 *         Every edge has equal weight (typically 1).
 *
 *     Time:
 *
 *         O(V + E)
 *
 *
 * ---------------------------------------------------------------
 * 2. DIJKSTRA - NON-NEGATIVE WEIGHTED GRAPH
 * ---------------------------------------------------------------
 *
 *     Suitable for:
 *
 *         Directed or undirected graphs with non-negative weights.
 *
 *     Common implementation using adjacency lists and a priority
 *     queue:
 *
 *         O((V + E) log V)
 *
 *     depending on the implementation and graph representation.
 *
 *
 * ---------------------------------------------------------------
 * 3. BELLMAN-FORD - WEIGHTED GRAPH
 * ---------------------------------------------------------------
 *
 *     Suitable for:
 *
 *         Directed or undirected graphs with negative edge weights.
 *
 *     Can detect reachable negative-weight cycles.
 *
 *     Time:
 *
 *         O(V * E)
 *
 *
 * ---------------------------------------------------------------
 * 4. DAG SHORTEST PATH - TOPOLOGICAL SORT + RELAXATION
 * ---------------------------------------------------------------
 *
 *     Suitable for:
 *
 *         Directed Acyclic Graphs.
 *
 *         Positive, zero, and negative edge weights.
 *
 *     Time:
 *
 *         O(V + E)
 *
 *
 * ================================================================
 * FINAL INTERVIEW SUMMARY
 * ================================================================
 *
 *     Problem:
 *
 *         Shortest path from a single source in a weighted DAG.
 *
 *     Algorithm:
 *
 *         DFS Topological Sort + Edge Relaxation.
 *
 *     Topological sorting:
 *
 *         Determines the order in which vertices must be processed.
 *
 *     Edge relaxation:
 *
 *         Updates shortest distances using outgoing edges.
 *
 *     Cycle detection:
 *
 *         visited[] + inPath[].
 *
 *     Unreachable vertices:
 *
 *         Long.MAX_VALUE.
 *
 *     Time complexity:
 *
 *         O(V + E).
 *
 *     Auxiliary space complexity:
 *
 *         O(V).
 */




















































































/*
 * SHORTEST PATH IN A DIRECTED ACYCLIC GRAPH (DAG)
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * We are given:
 *
 *     n:
 *         Number of vertices.
 *
 *     adj:
 *         Weighted directed adjacency list.
 *
 *         adj[u] contains all outgoing edges from u.
 *
 *         Each Edge contains:
 *
 *             to     = Destination vertex.
 *             weight = Edge weight.
 *
 *     src:
 *         Source vertex.
 *
 * We need to calculate the shortest distance from src to every vertex.
 *
 * If a vertex is unreachable, its distance remains infinity.
 *
 *
 * ========================================================================
 * 2. WHY TOPOLOGICAL SORT WORKS FOR A DAG
 * ========================================================================
 *
 * A DAG is a Directed Acyclic Graph.
 *
 * It contains:
 *
 *     - Directed edges.
 *     - No directed cycles.
 *
 * A topological ordering is an ordering of vertices such that:
 *
 *     For every directed edge u -> v:
 *
 *         u appears before v.
 *
 *
 * EXAMPLE:
 *
 *         0 ----> 1 ----> 3
 *          \       \
 *           \       \
 *            v       v
 *             2 ----> 4
 *
 * One possible topological ordering:
 *
 *     [0, 1, 2, 3, 4]
 *
 * Another valid ordering:
 *
 *     [0, 2, 1, 4, 3]
 *
 * Both respect every directed edge.
 *
 *
 * WHY IS THIS USEFUL FOR SHORTEST PATHS?
 *
 * Consider:
 *
 *     0 -> 1 -> 3
 *      \       ^
 *       \-> 2 -/
 *
 * Suppose we want the shortest distance to node 3.
 *
 * We need to consider paths through:
 *
 *     1 -> 3
 *
 *     2 -> 3
 *
 * If we process nodes in topological order, both possible predecessor
 * nodes are processed before node 3.
 *
 * Therefore, by the time we reach node 3, all possible incoming
 * paths have already contributed to its distance.
 *
 * This is the key property.
 *
 *
 * ========================================================================
 * 3. THE THREE STEPS
 * ========================================================================
 *
 * STEP 1: TOPOLOGICAL SORT
 *
 *     Generate a topological ordering of all vertices.
 *
 * STEP 2: DISTANCE INITIALIZATION
 *
 *     dist[src] = 0
 *
 *     dist[all other nodes] = INF
 *
 * STEP 3: RELAX EDGES IN TOPOLOGICAL ORDER
 *
 *     For every vertex u in topological order:
 *
 *         For every outgoing edge u -> v:
 *
 *             dist[v] = min(dist[v], dist[u] + weight(u, v))
 *
 *
 * ========================================================================
 * 4. WHY DO WE NEED THE UNREACHABLE-NODE CHECK?
 * ========================================================================
 *
 * Suppose:
 *
 *     0 -> 1 -> 2
 *
 *     3 -> 4
 *
 * Source = 0
 *
 * Nodes 3 and 4 are disconnected from source.
 *
 * Their distances remain INF.
 *
 * We must NOT calculate:
 *
 *     dist[4] = dist[3] + weight(3, 4)
 *
 * because:
 *
 *     dist[3] = INF
 *
 * Instead, skip relaxation from unreachable vertices:
 *
 *     if (dist[current] == INF) {
 *         continue;
 *     }
 *
 * This avoids unnecessary calculations and potential overflow.
 *
 *
 * ========================================================================
 * 5. WHY DOES THIS WORK WITH NEGATIVE EDGE WEIGHTS?
 * ========================================================================
 *
 * Dijkstra's algorithm assumes that edge weights are non-negative.
 *
 * Negative edge weights can invalidate its greedy finalization logic.
 *
 * DAG shortest path does not have that restriction.
 *
 * Consider:
 *
 *     0 ----(4)----> 1
 *      \             |
 *       \            | (-6)
 *        \           v
 *         \----(1)-> 2
 *
 * Paths from 0 to 2:
 *
 *     Direct:
 *
 *         0 -> 2
 *
 *         Cost = 1
 *
 *     Through node 1:
 *
 *         0 -> 1 -> 2
 *
 *         Cost = 4 + (-6) = -2
 *
 * The shortest distance is -2.
 *
 * Topological relaxation correctly finds it.
 *
 * WHY?
 *
 * The graph has no directed cycle.
 *
 * Every vertex is processed after all its possible predecessors.
 *
 * We never need to revisit a processed vertex to account for a
 * later-discovered path.
 *
 * Therefore, negative edges are perfectly valid.
 *
 * IMPORTANT:
 *
 * A DAG cannot contain a directed cycle, so it cannot contain a
 * negative-weight directed cycle either.
 *
 *
 * ========================================================================
 * 6. APPROACH 1: DFS TOPOLOGICAL SORT + EDGE RELAXATION
 * ========================================================================
 *
 * This is the approach in your original implementation.
 *
 * DFS produces a topological ordering using postorder.
 *
 * HOW?
 *
 *     1. Start DFS from every unvisited vertex.
 *
 *     2. Visit all outgoing neighbors first.
 *
 *     3. After processing all neighbors, push the current vertex
 *        onto a stack.
 *
 *     4. Pop the stack to obtain topological order.
 *
 *
 * WHY PUSH AFTER PROCESSING NEIGHBORS?
 *
 * Consider:
 *
 *     0 -> 1 -> 2
 *
 * DFS:
 *
 *     Visit 0.
 *     Visit 1.
 *     Visit 2.
 *
 * Node 2 has no outgoing edges.
 *
 * Push 2.
 *
 * Return to node 1.
 *
 * Push 1.
 *
 * Return to node 0.
 *
 * Push 0.
 *
 * Stack insertion order:
 *
 *     2, 1, 0
 *
 * Stack pop order:
 *
 *     0, 1, 2
 *
 * This is the required topological ordering.
 *
 *
 * IMPORTANT:
 *
 * We must start DFS from every unvisited node.
 *
 * Why?
 *
 * The graph may be disconnected.
 *
 * A node in another component may not be reachable from the first
 * DFS starting point.
 *
 * The outer loop ensures every vertex is included.
 *
 *
 * ========================================================================
 * 7. APPROACH 2: KAHN'S ALGORITHM + EDGE RELAXATION
 * ========================================================================
 *
 * Kahn's algorithm is an iterative way to produce topological ordering.
 *
 * It uses:
 *
 *     - Indegree array.
 *     - Queue.
 *
 * Initially, add every node with indegree zero.
 *
 * Repeatedly:
 *
 *     1. Remove a node.
 *     2. Add it to the topological ordering.
 *     3. Decrement the indegree of its outgoing neighbors.
 *     4. Add a neighbor when its indegree becomes zero.
 *
 * Once we have the topological ordering, perform the same shortest-path
 * relaxation.
 *
 *
 * ADVANTAGES:
 *
 *     - No recursion.
 *     - No risk of StackOverflowError on a long DAG chain.
 *     - Can detect whether the graph actually contains a cycle.
 *
 * For general reusable Java code, I prefer this iterative implementation.
 *
 *
 * ========================================================================
 * 8. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     V = Number of vertices.
 *
 *     E = Number of directed edges.
 *
 * Topological sorting:
 *
 *     O(V + E)
 *
 * Edge relaxation:
 *
 *     Every vertex is processed once.
 *
 *     Every edge is relaxed once.
 *
 *     O(V + E)
 *
 * TOTAL TIME:
 *
 *     O(V + E)
 *
 * SPACE:
 *
 *     Adjacency list: O(V + E)
 *
 *     Distance array: O(V)
 *
 *     Topological order: O(V)
 *
 *     Queue / DFS stack: O(V)
 *
 * Auxiliary space excluding the input graph:
 *
 *     O(V)
 *
 *
 * ========================================================================
 * 9. REVIEW OF THE ORIGINAL IMPLEMENTATION
 * ========================================================================
 *
 * Your original algorithm is fundamentally CORRECT for a DAG.
 *
 * The three main steps are correct:
 *
 *     1. DFS topological sort.
 *     2. Initialize distances.
 *     3. Relax outgoing edges in topological order.
 *
 * A few improvements are worth making:
 *
 *
 * IMPROVEMENT 1: AVOID LEGACY STACK
 *
 *     java.util.Stack
 *
 * is a legacy synchronized collection.
 *
 * Prefer:
 *
 *     ArrayDeque<Integer>
 *
 * It provides efficient stack operations:
 *
 *     push()
 *     pop()
 *     isEmpty()
 *
 *
 * IMPROVEMENT 2: AVOID RECURSION FOR LARGE GRAPHS
 *
 * Your recursive topoSort can reach recursion depth O(V).
 *
 * For a chain:
 *
 *     0 -> 1 -> 2 -> 3 -> ... -> V-1
 *
 * The recursion depth can reach V.
 *
 * Java may throw StackOverflowError.
 *
 * Kahn's algorithm avoids this problem.
 *
 *
 * IMPROVEMENT 3: USE RECORD ACCESSORS
 *
 * For:
 *
 *     record Edge(int to, int weight) {}
 *
 * Prefer:
 *
 *     edge.to()
 *     edge.weight()
 *
 * instead of:
 *
 *     edge.to
 *     edge.weight
 *
 * The accessor methods are the standard way to access record components.
 *
 *
 * IMPROVEMENT 4: WATCH OUT FOR INTEGER OVERFLOW
 *
 * Your original code:
 *
 *     dist[current] + w
 *
 * uses int arithmetic.
 *
 * If the accumulated distance exceeds Integer.MAX_VALUE, it overflows.
 *
 * Use long[] for distances when weight constraints do not guarantee
 * that every path sum fits in int.
 *
 * The implementation below uses long distances.
 *
 *
 * IMPROVEMENT 5: CYCLE DETECTION
 *
 * Your original implementation assumes the graph is a DAG.
 *
 * The problem statement guarantees that.
 *
 * However, a reusable implementation can detect a cycle.
 *
 * Kahn's algorithm makes this easy:
 *
 *     If processedNodeCount != n:
 *
 *         The graph contains a cycle.
 *
 *         It is not a DAG.
 *
 *         We throw an IllegalArgumentException.
 *
 *
 * ========================================================================
 * 10. ALGORITHM COMPARISON
 * ========================================================================
 *
 * Algorithm                    Handles Negative Edges?    Time
 * ----------------------------------------------------------------
 * BFS                          No general weighting       O(V + E)
 *
 * Dijkstra                     No                         O((V+E)logV)
 *
 * Bellman-Ford                 Yes                        O(V * E)
 *
 * DAG + Topological Sort       Yes                        O(V + E)
 *
 * DAG shortest path is especially efficient because the graph is
 * guaranteed to have no directed cycles.
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;


public class ShortestPathDirectedAcyclicGraph {

    /*
     * An edge contains:
     *
     *     to:
     *         Destination vertex.
     *
     *     weight:
     *         Weight of the directed edge.
     *
     * We keep weight as int because edge weights are commonly supplied
     * as integers.
     *
     * However, accumulated distances are stored as long.
     */
    public record Edge(int to, int weight) {
    }


    /*
     * Use Long.MAX_VALUE to represent an unreachable vertex.
     */
    private static final long INF = Long.MAX_VALUE;


    /*
     * =====================================================================
     * APPROACH 1: KAHN'S ALGORITHM + SHORTEST PATH RELAXATION
     * =====================================================================
     *
     * RECOMMENDED IMPLEMENTATION.
     *
     * Time Complexity:
     *
     *     O(V + E)
     *
     * Auxiliary Space Complexity:
     *
     *     O(V)
     *
     * Input graph is not copied.
     *
     * Returns:
     *
     *     Distance from src to every vertex.
     *
     *     Long.MAX_VALUE represents an unreachable vertex.
     */
    public long[] shortestPathDAG(
            int n,
            List<List<Edge>> adj,
            int src) {

        /*
         * Validate the source vertex.
         */
        if (src < 0 || src >= n) {

            throw new IllegalArgumentException(
                    "Source vertex is outside the graph."
            );
        }


        /*
         * Validate the adjacency list.
         */
        if (adj == null || adj.size() != n) {

            throw new IllegalArgumentException(
                    "Adjacency list size must equal n."
            );
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: CALCULATE INDEGREE OF EVERY VERTEX
         * ---------------------------------------------------------------
         *
         * indegree[v] =
         *
         *     Number of incoming directed edges to vertex v.
         *
         * Example:
         *
         *     0 -> 2
         *     1 -> 2
         *
         *     indegree[2] = 2
         */
        int[] indegree = new int[n];


        /*
         * Traverse every outgoing edge.
         *
         * For each edge:
         *
         *     u -> v
         *
         * Increment indegree[v].
         */
        for (int node = 0; node < n; node++) {

            for (Edge edge : adj.get(node)) {

                int neighbor = edge.to();

                indegree[neighbor]++;
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE KAHN'S QUEUE
         * ---------------------------------------------------------------
         *
         * Nodes with indegree 0 have no incoming edges.
         *
         * They have no prerequisites in the topological ordering.
         *
         * Add all of them to the queue.
         */
        Queue<Integer> queue = new ArrayDeque<>();


        for (int node = 0; node < n; node++) {

            if (indegree[node] == 0) {

                queue.offer(node);
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: GENERATE TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         *
         * Store the topological ordering in a primitive array.
         *
         * This avoids boxing and provides efficient indexed access
         * during the relaxation phase.
         */
        int[] topologicalOrder = new int[n];

        int orderSize = 0;


        while (!queue.isEmpty()) {

            /*
             * Remove a vertex with no remaining incoming edges.
             */
            int currentNode = queue.poll();


            /*
             * Append it to the topological ordering.
             */
            topologicalOrder[orderSize++] = currentNode;


            /*
             * Remove all outgoing edges:
             *
             *     currentNode -> neighbor
             *
             * Each outgoing edge reduces the neighbor's indegree.
             */
            for (Edge edge : adj.get(currentNode)) {

                int neighbor = edge.to();


                /*
                 * One incoming edge has effectively been removed.
                 */
                indegree[neighbor]--;


                /*
                 * When indegree reaches zero, the neighbor is ready
                 * to enter the topological ordering.
                 */
                if (indegree[neighbor] == 0) {

                    queue.offer(neighbor);
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: CHECK WHETHER THE GRAPH IS A DAG
         * ---------------------------------------------------------------
         *
         * If every vertex was processed:
         *
         *     orderSize == n
         *
         * The graph is acyclic.
         *
         * Otherwise:
         *
         *     A directed cycle exists.
         *
         *     A topological ordering does not exist.
         */
        if (orderSize != n) {

            throw new IllegalArgumentException(
                    "The graph contains a directed cycle; it is not a DAG."
            );
        }


        /*
         * ---------------------------------------------------------------
         * STEP 5: INITIALIZE SHORTEST DISTANCES
         * ---------------------------------------------------------------
         *
         * Initially, every vertex is unreachable.
         *
         * Therefore:
         *
         *     dist[node] = INF
         *
         * The source has distance zero:
         *
         *     dist[src] = 0
         */
        long[] dist = new long[n];

        Arrays.fill(dist, INF);

        dist[src] = 0;


        /*
         * ---------------------------------------------------------------
         * STEP 6: RELAX EDGES IN TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         *
         * This is the actual DAG shortest-path algorithm.
         *
         * Important:
         *
         *     Topological order guarantees that all predecessors of
         *     currentNode have already been processed.
         *
         * Therefore, dist[currentNode] is final when we reach it.
         */
        for (int index = 0; index < n; index++) {

            /*
             * Get the next vertex in topological order.
             */
            int currentNode = topologicalOrder[index];


            /*
             * -----------------------------------------------------------
             * UNREACHABLE VERTEX CHECK
             * -----------------------------------------------------------
             *
             * If currentNode cannot be reached from src:
             *
             *     dist[currentNode] == INF
             *
             * We cannot relax its outgoing edges because no valid
             * source-to-currentNode path exists.
             */
            if (dist[currentNode] == INF) {

                continue;
            }


            /*
             * Explore all outgoing edges.
             */
            for (Edge edge : adj.get(currentNode)) {

                /*
                 * Destination vertex.
                 */
                int neighbor = edge.to();


                /*
                 * Edge weight.
                 */
                int weight = edge.weight();


                /*
                 * -------------------------------------------------------
                 * EDGE RELAXATION
                 * -------------------------------------------------------
                 *
                 * Current known distance:
                 *
                 *     dist[currentNode]
                 *
                 * Cost of the edge:
                 *
                 *     weight
                 *
                 * Candidate distance:
                 *
                 *     dist[currentNode] + weight
                 *
                 * We need the minimum distance:
                 *
                 *     dist[neighbor] =
                 *
                 *         min(
                 *             dist[neighbor],
                 *             dist[currentNode] + weight
                 *         )
                 *
                 * We cast weight to long so that the addition uses
                 * long arithmetic.
                 *
                 * This avoids int overflow for accumulated path costs.
                 */
                long newDistance =
                        dist[currentNode] + (long) weight;


                /*
                 * Update only if we found a shorter path.
                 */
                if (newDistance < dist[neighbor]) {

                    dist[neighbor] = newDistance;
                }
            }
        }


        /*
         * Return shortest distances from the source.
         *
         * Unreachable vertices contain Long.MAX_VALUE.
         */
        return dist;
    }


    /*
     * =====================================================================
     * APPROACH 2: DFS TOPOLOGICAL SORT + SHORTEST PATH RELAXATION
     * =====================================================================
     *
     * This is the same approach used in your original implementation.
     *
     * Time Complexity:
     *
     *     O(V + E)
     *
     * Auxiliary Space Complexity:
     *
     *     O(V)
     *
     * WARNING:
     *
     * Recursive DFS can cause StackOverflowError for a very deep graph.
     *
     * For large DAGs, prefer shortestPathDAG(), which uses Kahn's algorithm.
     */
    public long[] shortestPathDAGUsingDfs(
            int n,
            List<List<Edge>> adj,
            int src) {

        if (src < 0 || src >= n) {

            throw new IllegalArgumentException(
                    "Source vertex is outside the graph."
            );
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: GENERATE DFS TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         *
         * We use:
         *
         *     state[node] = 0 -> Unvisited.
         *
         *     state[node] = 1 -> Currently visiting.
         *
         *     state[node] = 2 -> Completely processed.
         *
         * The three states allow us to detect directed cycles as well.
         */
        int[] state = new int[n];


        /*
         * DFS adds each node after processing its outgoing neighbors.
         *
         * The resulting list is reverse topological order.
         *
         * We reverse it after DFS.
         */
        List<Integer> postorder = new ArrayList<>();


        /*
         * The graph may contain disconnected components.
         *
         * Therefore, start DFS from every unvisited node.
         */
        for (int node = 0; node < n; node++) {

            if (state[node] == 0) {

                boolean acyclic = dfsTopologicalSort(
                        node,
                        adj,
                        state,
                        postorder
                );


                /*
                 * If DFS encounters a VISITING node:
                 *
                 * A directed cycle exists.
                 */
                if (!acyclic) {

                    throw new IllegalArgumentException(
                            "The graph contains a directed cycle; it is not a DAG."
                    );
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: REVERSE POSTORDER
         * ---------------------------------------------------------------
         *
         * DFS produces:
         *
         *     [last, ..., first]
         *
         * Reverse it to get:
         *
         *     [first, ..., last]
         *
         * which is topological order.
         */
        java.util.Collections.reverse(postorder);


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE DISTANCES
         * ---------------------------------------------------------------
         */
        long[] dist = new long[n];

        Arrays.fill(dist, INF);

        dist[src] = 0;


        /*
         * ---------------------------------------------------------------
         * STEP 4: RELAX EDGES IN TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         */
        for (int currentNode : postorder) {


            /*
             * Skip unreachable vertices.
             */
            if (dist[currentNode] == INF) {

                continue;
            }


            /*
             * Relax all outgoing edges.
             */
            for (Edge edge : adj.get(currentNode)) {

                int neighbor = edge.to();

                int weight = edge.weight();


                /*
                 * Calculate the candidate distance using long arithmetic.
                 */
                long newDistance =
                        dist[currentNode] + (long) weight;


                /*
                 * Keep the minimum distance.
                 */
                if (newDistance < dist[neighbor]) {

                    dist[neighbor] = newDistance;
                }
            }
        }


        return dist;
    }


    /*
     * =====================================================================
     * RECURSIVE DFS HELPER FOR TOPOLOGICAL SORT
     * =====================================================================
     *
     * Returns:
     *
     *     true  -> No cycle found.
     *
     *     false -> A directed cycle was found.
     *
     *
     * DFS STATE:
     *
     *     0 = UNVISITED
     *
     *     1 = VISITING
     *
     *     2 = COMPLETED
     */
    private boolean dfsTopologicalSort(
            int currentNode,
            List<List<Edge>> adj,
            int[] state,
            List<Integer> postorder) {


        /*
         * This node has already been completely processed.
         */
        if (state[currentNode] == 2) {

            return true;
        }


        /*
         * This node is already in the current recursion path.
         *
         * Reaching it again means a directed cycle exists.
         */
        if (state[currentNode] == 1) {

            return false;
        }


        /*
         * Mark current node as VISITING.
         */
        state[currentNode] = 1;


        /*
         * Visit every outgoing neighbor.
         */
        for (Edge edge : adj.get(currentNode)) {

            int neighbor = edge.to();


            /*
             * If a cycle is found in any descendant,
             * propagate failure immediately.
             */
            if (!dfsTopologicalSort(
                    neighbor,
                    adj,
                    state,
                    postorder)) {

                return false;
            }
        }


        /*
         * All outgoing neighbors have been processed.
         *
         * Mark the current node as COMPLETED.
         */
        state[currentNode] = 2;


        /*
         * Add the current node to postorder.
         *
         * This happens AFTER processing all outgoing neighbors.
         */
        postorder.add(currentNode);


        return true;
    }


    /*
     * =====================================================================
     * HELPER: BUILD AN EMPTY WEIGHTED ADJACENCY LIST
     * =====================================================================
     *
     * Example:
     *
     *     List<List<Edge>> graph = createGraph(4);
     *
     *     graph.get(0).add(new Edge(1, 5));
     *     graph.get(0).add(new Edge(2, 2));
     *
     *     graph.get(1).add(new Edge(3, 3));
     */
    public static List<List<Edge>> createGraph(int n) {

        List<List<Edge>> graph = new ArrayList<>(n);


        for (int node = 0; node < n; node++) {

            graph.add(new ArrayList<>());
        }


        return graph;
    }


    /*
     * =====================================================================
     * EXAMPLE USAGE
     * =====================================================================
     */
    public static void main(String[] args) {

        int n = 5;

        /*
         * Create an adjacency list.
         */
        List<List<Edge>> graph = createGraph(n);


        /*
         * Add weighted directed edges.
         *
         *     0 -> 1 (weight 2)
         *     0 -> 2 (weight 1)
         *     1 -> 3 (weight 3)
         *     2 -> 3 (weight 2)
         *     3 -> 4 (weight 4)
         */
        graph.get(0).add(new Edge(1, 2));

        graph.get(0).add(new Edge(2, 1));

        graph.get(1).add(new Edge(3, 3));

        graph.get(2).add(new Edge(3, 2));

        graph.get(3).add(new Edge(4, 4));


        int source = 0;


        /*
         * Create the algorithm object.
         */
        ShortestPathDirectedAcyclicGraph solver =
                new ShortestPathDirectedAcyclicGraph();


        /*
         * Run Kahn-based DAG shortest path.
         */
        long[] distances = solver.shortestPathDAG(
                n,
                graph,
                source
        );


        /*
         * Print distances.
         */
        System.out.println(
                "Shortest distances using Kahn's algorithm:"
        );

        for (int node = 0; node < n; node++) {

            System.out.println(
                    "Source -> " + node + " = "
                    + (distances[node] == INF
                            ? "UNREACHABLE"
                            : distances[node])
            );
        }


        /*
         * Expected shortest distances:
         *
         *     Node 0 = 0
         *
         *     Node 1 = 2
         *
         *     Node 2 = 1
         *
         *     Node 3 = min(2 + 3, 1 + 2)
         *            = min(5, 3)
         *            = 3
         *
         *     Node 4 = 3 + 4
         *            = 7
         *
         * Result:
         *
         *     [0, 2, 1, 3, 7]
         */
    }
}

