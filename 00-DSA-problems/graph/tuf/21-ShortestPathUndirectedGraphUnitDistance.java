import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

class ShortestPathUndirectedGraphUnitDistance {

    public int[] shortestPath(int n, List<List<Integer>> adj, int src) {
        int[] dist = new int[n];
        Arrays.fill(dist, -1);

        Queue<Integer> queue = new ArrayDeque<>();
        queue.offer(src);
        dist[src] = 0;

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int neighbor : adj.get(current)) {
                if (dist[neighbor] == -1) {
                    dist[neighbor] = dist[current] + 1;
                    queue.offer(neighbor);
                }
            }
        }

        return dist;
    }

}




































































import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * SHORTEST PATH IN AN UNDIRECTED UNWEIGHTED GRAPH
 * USING BFS
 *
 * PROBLEM:
 *
 * Given an undirected graph with N vertices, an adjacency list,
 * and a source vertex (src), find the shortest distance from
 * the source to every other vertex.
 *
 * Return an array where:
 *
 *     dist[i] = Minimum number of edges required to reach vertex i
 *               from the source.
 *
 *     dist[i] = -1 if vertex i is unreachable from the source.
 *
 *
 * IMPORTANT:
 *
 *     This approach works for:
 *
 *         1. Undirected unweighted graphs.
 *         2. Directed unweighted graphs as well, provided the
 *            adjacency list represents outgoing edges.
 *         3. Graphs where every edge has the same weight.
 *
 *     It does NOT work for graphs with arbitrary edge weights.
 *     For weighted graphs, consider Dijkstra's algorithm
 *     or another suitable shortest-path algorithm.
 *
 *
 * CORE INTUITION:
 *
 *     BFS explores vertices level by level.
 *
 *     Level 0:
 *         Source vertex.
 *
 *     Level 1:
 *         All vertices reachable from the source using exactly
 *         one edge.
 *
 *     Level 2:
 *         All vertices reachable using exactly two edges.
 *
 *     Level 3:
 *         All vertices reachable using exactly three edges.
 *
 *     And so on...
 *
 *     Since BFS explores vertices in increasing order of distance,
 *     the FIRST time we visit a vertex, we have found its
 *     shortest distance from the source.
 *
 *
 * EXAMPLE:
 *
 *         0 -------- 1
 *         |          |
 *         |          |
 *         2 -------- 3 -------- 4
 *
 *     Source = 0
 *
 *     Adjacency list:
 *
 *         0 -> [1, 2]
 *         1 -> [0, 3]
 *         2 -> [0, 3]
 *         3 -> [1, 2, 4]
 *         4 -> [3]
 *
 *
 *     BFS LEVELS:
 *
 *         Level 0:
 *
 *             [0]
 *
 *         Level 1:
 *
 *             [1, 2]
 *
 *         Level 2:
 *
 *             [3]
 *
 *         Level 3:
 *
 *             [4]
 *
 *
 *     SHORTEST DISTANCES:
 *
 *         dist[0] = 0
 *         dist[1] = 1
 *         dist[2] = 1
 *         dist[3] = 2
 *         dist[4] = 3
 *
 *     Result:
 *
 *         [0, 1, 1, 2, 3]
 *
 *
 * ---------------------------------------------------------------
 * WHY IS BFS GUARANTEED TO FIND THE SHORTEST DISTANCE?
 * ---------------------------------------------------------------
 *
 *     BFS uses a FIFO queue.
 *
 *     FIFO means First In, First Out.
 *
 *     Vertices discovered at distance K are processed before
 *     vertices discovered at distance K + 1.
 *
 *     Therefore, when a vertex is discovered for the first time,
 *     no shorter path to that vertex can remain undiscovered.
 *
 *     This property holds because every edge contributes
 *     exactly one unit of distance.
 *
 *
 * ---------------------------------------------------------------
 * WHY DO WE INITIALIZE dist[] WITH -1?
 * ---------------------------------------------------------------
 *
 *     Arrays in Java are initialized with 0 by default.
 *
 *     However, distance 0 is meaningful:
 *
 *         dist[src] = 0
 *
 *     Therefore, we use -1 as a special marker.
 *
 *         -1 = Not visited / Unreachable so far.
 *
 *          0 = Source vertex.
 *
 *         >0 = Shortest distance from source.
 *
 *     This allows us to use dist[] as BOTH:
 *
 *         1. Distance tracking.
 *         2. Visited tracking.
 *
 *     Consequently, a separate visited[] array is unnecessary.
 *
 *
 * ---------------------------------------------------------------
 * ALGORITHM:
 * ---------------------------------------------------------------
 *
 *     STEP 1:
 *
 *         Create dist[] of size N.
 *
 *         Initialize every element to -1.
 *
 *     STEP 2:
 *
 *         Create a queue.
 *
 *         Insert the source vertex.
 *
 *         Set:
 *
 *             dist[src] = 0
 *
 *     STEP 3:
 *
 *         While the queue is not empty:
 *
 *             a. Remove the front vertex.
 *
 *             b. Explore all its neighbors.
 *
 *             c. If a neighbor has not been visited:
 *
 *                    dist[neighbor] = dist[current] + 1
 *
 *             d. Add that neighbor to the queue.
 *
 *     STEP 4:
 *
 *         Return dist[].
 *
 *         Any vertex that is still -1 is unreachable from src.
 *
 *
 * ---------------------------------------------------------------
 * TIME COMPLEXITY:
 * ---------------------------------------------------------------
 *
 *     Let:
 *
 *         V = Number of vertices.
 *         E = Number of edges.
 *
 *     1. Initialize dist[]:
 *
 *         Arrays.fill(dist, -1)
 *
 *         Visits all V elements.
 *
 *         O(V)
 *
 *
 *     2. Initialize BFS:
 *
 *         queue.offer(src)
 *
 *         O(1) amortized.
 *
 *
 *     3. BFS traversal:
 *
 *         Every vertex is inserted into the queue at most once.
 *
 *         Why?
 *
 *         We insert a neighbor only when:
 *
 *             dist[neighbor] == -1
 *
 *         Immediately after insertion, its distance is updated.
 *
 *         Therefore, it cannot be inserted again.
 *
 *         Total vertex processing:
 *
 *             O(V)
 *
 *         Every edge is examined when processing its source vertex.
 *
 *         In an undirected graph, each edge appears twice in the
 *         adjacency list:
 *
 *             u -> v
 *             v -> u
 *
 *         Total adjacency-list entries = 2E.
 *
 *         Total edge processing:
 *
 *             O(2E) = O(E)
 *
 *
 *     OVERALL TIME COMPLEXITY:
 *
 *         O(V) + O(V) + O(E)
 *
 *         = O(V + E)
 *
 *
 * ---------------------------------------------------------------
 * SPACE COMPLEXITY:
 * ---------------------------------------------------------------
 *
 *     1. Distance array:
 *
 *         int[V]
 *
 *         O(V)
 *
 *     2. Queue:
 *
 *         In the worst case, all V vertices might be inserted
 *         before they are processed.
 *
 *         O(V)
 *
 *     TOTAL AUXILIARY SPACE:
 *
 *         O(V)
 *
 *     The input adjacency list is not included.
 *
 *
 * NOTE:
 *
 *     BFS does not use recursion.
 *     Therefore, there is no recursive call-stack overhead.
 */
class ShortestPathUndirectedGraphUnitDistance {

    public int[] shortestPath(int n, List<List<Integer>> adj, int src) {

        /*
         * STEP 1: INITIALIZE DISTANCE ARRAY
         *
         * dist[i] represents the shortest distance from src to i.
         *
         * Initially, we do not know whether a vertex is reachable.
         * So initialize every distance to -1.
         *
         * -1 means:
         *     Vertex has not been discovered yet.
         *
         *      0 means:
         *     Source vertex.
         *
         *     >0 means:
         *     Distance from source in number of edges.
         *
         */
        int[] dist = new int[n];

        Arrays.fill(dist, -1);

        /*
         * STEP 2: INITIALIZE BFS QUEUE
         *
         * ArrayDeque is used as a FIFO queue.
         *
         * offer() -> Insert at the back.
         * poll()  -> Remove from the front.
         *
         * Both operations take O(1) amortized time.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        /*
         * Source is the starting point.
         *
         * Distance from source to itself is always 0.
         */
        queue.offer(src);

        dist[src] = 0;

        /*
         * STEP 3: BFS TRAVERSAL
         *
         * Process vertices level by level.
         *
         * Since the queue is FIFO, vertices with smaller distances
         * are processed before vertices with larger distances.
         */
        while (!queue.isEmpty()) {

            /*
             * Remove the next vertex from the queue.
             *
             * This vertex has already been assigned its
             * shortest distance from the source.
             */
            int current = queue.poll();

            /*
             * Explore all outgoing neighbors of current.
             *
             * In an undirected graph, the adjacency list contains
             * both directions of every edge.
             */
            for (int neighbor : adj.get(current)) {

                /*
                 * CHECK WHETHER THE NEIGHBOR WAS VISITED.
                 *
                 * We use dist[neighbor] == -1 instead of maintaining
                 * a separate visited[] array.
                 *
                 * If distance is -1:
                 *
                 *     This vertex has not been discovered yet.
                 *
                 * Since BFS processes vertices level by level,
                 * the first discovery always gives the shortest
                 * possible distance.
                 */
                if (dist[neighbor] == -1) {

                    /*
                     * Calculate shortest distance.
                     *
                     * To reach neighbor:
                     *
                     *     1. Reach current.
                     *     2. Traverse one additional edge.
                     *
                     * Therefore:
                     *
                     *     dist[neighbor] = dist[current] + 1
                     */
                    dist[neighbor] = dist[current] + 1;

                    /*
                     * Add the newly discovered neighbor to the queue.
                     *
                     * It will be processed later to explore its
                     * own neighbors.
                     */
                    queue.offer(neighbor);
                }

                /*
                 * If dist[neighbor] != -1:
                 *
                 *     This neighbor has already been discovered.
                 *
                 *     We do not update its distance or insert it
                 *     into the queue again.
                 *
                 *     BFS guarantees that its first assigned
                 *     distance is already the shortest distance.
                 */
            }
        }

        /*
         * STEP 4: RETURN SHORTEST DISTANCES
         *
         * Every reachable vertex has its shortest distance.
         *
         * Unreachable vertices retain -1.
         */
        return dist;
    }
}


/*
 * ================================================================
 * INTERVIEW TAKEAWAYS
 * ================================================================
 *
 * 1. WHY BFS AND NOT DFS?
 *
 *    DFS does not necessarily explore vertices in increasing
 *    distance order.
 *
 *    Therefore, the first time DFS reaches a vertex, it might
 *    not have found the shortest path.
 *
 *    BFS guarantees level-order exploration, making it suitable
 *    for shortest paths in unweighted graphs.
 *
 *
 * 2. WHY IS A SEPARATE visited[] ARRAY NOT REQUIRED?
 *
 *    Because we initialize dist[] with -1.
 *
 *    Once a vertex is discovered, we immediately assign its distance.
 *
 *    Therefore:
 *
 *         dist[node] == -1  -> Not discovered.
 *         dist[node] != -1  -> Already discovered.
 *
 *
 * 3. WHY DO WE ASSIGN THE DISTANCE BEFORE ADDING TO THE QUEUE?
 *
 *    dist[neighbor] = dist[current] + 1;
 *    queue.offer(neighbor);
 *
 *    This guarantees that the neighbor is marked as discovered
 *    immediately.
 *
 *    If we waited until the neighbor was removed from the queue
 *    to mark it as visited, multiple vertices could enqueue the
 *    same neighbor.
 *
 *
 * 4. WHAT IF THE GRAPH IS DISCONNECTED?
 *
 *    BFS only explores vertices reachable from src.
 *
 *    Vertices belonging to other disconnected components
 *    remain -1.
 *
 *
 * 5. WHAT IF WE NEED THE ACTUAL SHORTEST PATH, NOT JUST DISTANCE?
 *
 *    Maintain a parent[] array.
 *
 *    Whenever we discover a neighbor:
 *
 *         parent[neighbor] = current;
 *
 *    After BFS, reconstruct the path by following parent pointers
 *    backward from the destination to the source.
 *
 *
 * 6. WHAT IF THE GRAPH HAS WEIGHTS?
 *
 *    BFS is suitable when every edge has the same weight.
 *
 *    For arbitrary non-negative edge weights:
 *
 *         Use Dijkstra's algorithm.
 *
 *    For graphs with negative edge weights:
 *
 *         Consider Bellman-Ford, subject to its assumptions.
 *
 *
 * 7. CAN WE USE THIS FOR A DIRECTED GRAPH?
 *
 *    Yes.
 *
 *    The implementation traverses the adjacency list as provided.
 *
 *    For a directed graph, adj.get(u) must contain only the
 *    outgoing neighbors of u.
 */
