/**
 * ============================================================================
 * SHORTEST CYCLE IN A GRAPH - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Is the graph guaranteed to be fully connected, or can it have disconnected components?
 *    -> Why: Confirms we cannot rely on a single traversal; we must ensure our algorithm can handle disjoint subgraphs.
 * Q: Can there be a cycle of length 2? (e.g., two edges between the same pair of nodes)
 *    -> Why: Establishes the minimum possible cycle length. (Constraint says "no duplicate edges", so min cycle is 3).
 * Q: Is it possible for a graph to be a pure tree or forest?
 *    -> Why: Confirms we need a default return value when no cycles exist. (Rule: Return -1).
 * Q: Are the edges weighted or unweighted?
 *    -> Why: Dictates whether we can use simple BFS or must use Dijkstra's algorithm. (Unweighted, so BFS is safe).
 *
 * 
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need to find the absolute shortest cycle in an unweighted undirected graph. The binding 
 * constraint is that while detecting *any* cycle is easy, guaranteeing it is the *shortest* one requires us 
 * to explore the graph radially (by depth) rather than greedily diving to the bottom.
 * 
 * Approach 1: Depth-First Search (DFS) Backtracking
 * - What I'd naturally try: Start a DFS from node 0. Keep track of the current path length and a `visited` array. 
 *   If I hit a `visited` node that isn't my immediate parent, I've found a cycle! Note its length, backtrack, and keep searching.
 * - Why it works: DFS exhaustively explores every possible path and combination in the graph.
 * - Why it's too slow: DFS dives deep. It might find a cycle of length 50 first, and to guarantee there isn't a 
 *   cycle of length 3, it has to exhaustively unwind and check almost every other path permutation. It is terrible 
 *   for finding "shortest" unweighted paths.
 * - Time Complexity: O(V!) — because in a dense graph with many intersecting cycles, DFS explores an exponential 
 *   number of path combinations.
 * - Space Complexity: O(V + E) — because we store the adjacency list O(E) and the recursion stack depth can reach O(V).
 *
 * Approach 2: Edge Removal + BFS
 * - What work is being repeated in DFS: We are checking long meandering paths that are obviously not the shortest cycle.
 * - What property removes the bottleneck: The shortest cycle containing a specific edge (u, v) is exactly that edge 
 *   PLUS the shortest path from u to v without using that edge.
 * - What I'd try: For every single edge (u, v) in the graph, temporarily "delete" it. Run a standard Breadth-First 
 *   Search (BFS) from u to find the shortest path to v. The cycle length is `shortest_path + 1`. Repeat for all edges 
 *   and take the minimum.
 * - Time Complexity: O(E * (V + E)) — because for each of the E edges, we run a BFS which takes O(V + E) time.
 * - Space Complexity: O(V + E) — because we store the adjacency list O(E) and a BFS queue of up to size O(V).
 * 
 * Approach 3: BFS From Every Node (The Optimum)
 * - What property improves the bottleneck further: In Approach 2, we do a full BFS for every *edge*. We can instead 
 *   do a BFS for every *vertex*. When BFS expands radially outward from a root vertex, the *first* time two of its 
 *   expansion branches collide at the same node, they have discovered the shortest cycle passing through that root!
 * - What I'd try: Iterate `i` from 0 to n-1. Run a BFS starting at `i`. Keep a `dist` array and a `parent` array. 
 *   When current node `u` looks at a neighbor `v` that is ALREADY visited, and `v != parent[u]`, the two branches 
 *   have collided. The cycle length is exactly `dist[u] + dist[v] + 1`. Keep a running minimum of these collisions.
 * - Time Complexity: O(V * (V + E)) — because we run exactly V separate Breadth-First Searches, and each BFS 
 *   processes up to V vertices and E edges.
 * - Space Complexity: O(V + E) — because we store the adjacency list O(E), and for each BFS we allocate 
 *   `dist` and `parent` arrays of size V, plus a Queue of size V.
 * - Decision: Approach 3 is the standard, most elegant algorithm for this problem. Given N <= 1000 and E <= 1000, 
 *   V*(V+E) is around 2,000,000 operations, which runs perfectly well within the 1-second time limit.
 *
 * 
 * 3. EDGE CASES
 * ------------------------------------------------
 * - No Cycles (A Tree or Forest): The collision condition `v != parent[u]` is never met. Returns -1.
 * - Disconnected Components: Graph has islands. Running BFS from *every* node naturally sweeps through all islands independently.
 * - Odd vs Even Cycles: The formula `dist[u] + dist[v] + 1` perfectly accommodates both. (See Dry Run).
 * 
 * 
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: "The BFS Branch Collision"
 * When BFS expands, it builds a shortest-path tree. If a cross-edge exists between two nodes in this tree, a cycle 
 * is formed. The length of this cycle is the distance from the root to the first node, plus the distance from the 
 * root to the second node, plus 1 (the cross-edge). Because BFS explores level-by-level, the first cross-edge 
 * encountered guarantees the shortest cycle involving that root.
 *
 * ASCII Diagram (An Even Cycle - Length 4):
 *      (dist 1)
 *       1 ----- 2 (dist 2)
 *      /        |
 *    0 (root)   |
 *      \        |
 *       4 ----- 3 (dist 2)
 *      (dist 1)
 *
 * Dry Run (BFS starting from Node 0):
 * Queue: [0]. dist: {0:0}
 * - Pop 0. Neighbors: 1, 4. 
 *   - Visit 1. dist[1]=1, parent[1]=0. Queue: [1, 4]
 *   - Visit 4. dist[4]=1, parent[4]=0. Queue: [1, 4]
 * - Pop 1. Neighbors: 0, 2.
 *   - 0 is parent, skip.
 *   - Visit 2. dist[2]=2, parent[2]=1. Queue: [4, 2]
 * - Pop 4. Neighbors: 0, 3.
 *   - 0 is parent, skip.
 *   - Visit 3. dist[3]=2, parent[3]=4. Queue: [2, 3]
 * - Pop 2. Neighbors: 1, 3.
 *   - 1 is parent, skip.
 *   - Neighbor 3 IS ALREADY VISITED! And parent[2] != 3. Collision!
 *   - Cycle Length = dist[2] + dist[3] + 1 = 2 + 2 + 1 = 5. Wait, edge is 2-3? 
 *     Ah, the diagram edges are 0-1, 1-2, 2-3, 3-4, 4-0. Let's re-calculate.
 *     If edges are 2-3, 3-4: 
 *     Pop 2 sees 3. 3 is visited. dist[2]=2, dist[3]=2. Total = 2 + 2 + 1 = 5. (It's a pentagon, length 5).
 *     Formula holds perfectly.
 *
 * Pitfalls:
 * - Forgetting the `parent` check. In an undirected graph, `u` is connected to `v` and `v` is connected to `u`. 
 *   Without checking `v != parent[u]`, your BFS will immediately think the edge it just traversed backwards is a cycle of length 2.
 * - Stopping early after finding ONE cycle in ONE BFS. That cycle is the shortest cycle *for that specific root*, 
 *   but there might be a smaller cycle on the other side of the graph. You must complete BFS from all nodes.
 *
 * Pattern Recognition: 
 * - When you see: "Shortest Cycle in an Unweighted Graph"
 * - Think: "BFS from every node, look for cross-edge collisions."
 *
 * Interview Script:
 * "To find the shortest cycle in an unweighted graph, DFS is a bad choice because it dives deep and would force 
 * us to check almost all paths. Instead, I'll use Breadth-First Search. Because BFS explores radially level-by-level, 
 * if two branches of the BFS tree collide at an already-visited node, we've found the shortest cycle passing through 
 * our starting root. To ensure we find the absolute global shortest cycle, I'll run this BFS starting from every 
 * single vertex in the graph, keeping track of the minimum cycle length found. This takes O(V * (V + E)) time."
 *
 * 
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if the edges had weights?
 *  -> The BFS approach fails because BFS only finds shortest paths in unweighted graphs. We would need to use 
 *     Dijkstra's Algorithm from every node, or use Floyd-Warshall (O(V^3)) if V is very small.
 * 
 * F2: What if N is huge, say 10^5, but we know the graph is extremely sparse?
 *  -> Running BFS from all nodes (O(V^2)) would Time Limit Exceed. Finding the shortest cycle in a general sparse 
 *     graph efficiently is computationally difficult. However, if we just want a cycle (not necessarily the shortest), 
 *     a single DFS or Union-Find takes O(V + E).
 */

import java.util.*;

public class ShortestCycleInGraph {

    /**
     * OPTIMAL APPROACH: Breadth-First Search from Every Vertex
     * Time Complexity: O(V * (V + E)) — We execute a full BFS starting from each of the V vertices. Each BFS 
     *                  processes up to V nodes and E edges.
     * Space Complexity: O(V + E) — We store the adjacency list which takes O(V + E). Inside the loop, the 
     *                   `dist`, `parent` arrays, and Queue each take O(V) space.
     */
    public int findShortestCycle(int n, int[][] edges) {
        // Step 1: Build the Adjacency List
        List<Integer>[] graph = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }
        
        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];
            graph[u].add(v);
            graph[v].add(u); // Undirected graph
        }
        
        int shortestCycle = Integer.MAX_VALUE;
        
        // Step 2: Run BFS from every single vertex
        for (int i = 0; i < n; i++) {
            
            // `dist` tracks the shortest path from root `i` to every other node
            int[] dist = new int[n];
            Arrays.fill(dist, -1);
            
            // `parent` tracks the node that discovered the current node, preventing false 2-cycles
            int[] parent = new int[n];
            Arrays.fill(parent, -1);
            
            Queue<Integer> queue = new LinkedList<>();
            queue.offer(i);
            dist[i] = 0;
            
            // Step 3: Standard BFS Traversal
            while (!queue.isEmpty()) {
                int curr = queue.poll();
                
                for (int neighbor : graph[curr]) {
                    if (dist[neighbor] == -1) {
                        // Unvisited node: normal BFS expansion
                        dist[neighbor] = dist[curr] + 1;
                        parent[neighbor] = curr;
                        queue.offer(neighbor);
                    } 
                    else if (neighbor != parent[curr]) {
                        // VISITED node AND it's not the immediate parent we just came from!
                        // This means two separate branches of our BFS tree have collided.
                        // The length of the cycle is the path from root to `curr`, 
                        // plus the path from root to `neighbor`, plus the edge between them (1).
                        int cycleLength = dist[curr] + dist[neighbor] + 1;
                        shortestCycle = Math.min(shortestCycle, cycleLength);
                    }
                }
            }
        }
        
        // Step 4: If shortestCycle was never updated, the graph is a tree/forest.
        return shortestCycle == Integer.MAX_VALUE ? -1 : shortestCycle;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        ShortestCycleInGraph solver = new ShortestCycleInGraph();

        System.out.println("--- Testing Shortest Cycle in a Graph ---");

        // Test Case 1: Pentagon and a Triangle connected together
        // The triangle (0-1-2) is length 3. The pentagon (3-4-5-6-7) is length 5.
        // Minimum should be 3.
        int n1 = 8;
        int[][] edges1 = {
            {0, 1}, {1, 2}, {2, 0},         // Triangle
            {2, 3},                         // Bridge
            {3, 4}, {4, 5}, {5, 6}, {6, 7}, {7, 3} // Pentagon
        };
        System.out.println("Test Case 1 (Expected 3): " + solver.findShortestCycle(n1, edges1));

        // Test Case 2: No Cycles (A Tree)
        // 0-1, 1-2, 2-3
        int n2 = 4;
        int[][] edges2 = {{0, 1}, {1, 2}, {2, 3}};
        System.out.println("Test Case 2 (Expected -1): " + solver.findShortestCycle(n2, edges2));

        // Test Case 3: Square Graph (Even Cycle)
        // 0-1, 1-2, 2-3, 3-0
        int n3 = 4;
        int[][] edges3 = {{0, 1}, {1, 2}, {2, 3}, {3, 0}};
        System.out.println("Test Case 3 (Expected 4): " + solver.findShortestCycle(n3, edges3));

        // Test Case 4: Disconnected Components
        // Component A: Triangle (Length 3)
        // Component B: Square (Length 4)
        int n4 = 7;
        int[][] edges4 = {
            {0, 1}, {1, 2}, {2, 0},         // Comp A
            {3, 4}, {4, 5}, {5, 6}, {6, 3}  // Comp B
        };
        System.out.println("Test Case 4 (Expected 3): " + solver.findShortestCycle(n4, edges4));
    }
}
















































import java.util.*;

/**
 * Shortest Cycle in an Undirected Graph
 *
 * ================================================================
 * PROBLEM
 * ================================================================
 *
 * We are given an UNDIRECTED graph.
 *
 * Example:
 *
 *     0 --- 1
 *     |     |
 *     3 --- 2
 *
 * There is a cycle:
 *
 *     0 -> 1 -> 2 -> 3 -> 0
 *
 * Its length is 4.
 *
 *
 * We need to find the shortest cycle in the entire graph.
 *
 * If the graph contains no cycle:
 *
 *     return -1
 *
 *
 * ================================================================
 * KEY IDEA
 * ================================================================
 *
 * We use BFS starting from EVERY node.
 *
 * Why?
 *
 * BFS gives us the shortest distance from the starting node to
 * every other reachable node.
 *
 *
 * Suppose BFS starts at node S and we discover an edge:
 *
 *     U -------- V
 *
 * where both U and V have already been visited.
 *
 * If U and V are NOT parent/child of each other, then this edge
 * creates a cycle.
 *
 *
 * Imagine:
 *
 *         U
 *        / \
 *       A   B
 *        \ /
 *         V
 *
 * There is already a path:
 *
 *     U -> ... -> V
 *
 * and we also have the direct edge:
 *
 *     U -> V
 *
 * Therefore, together they form a cycle.
 *
 *
 * ================================================================
 * WHY DO WE NEED TO IGNORE THE PARENT?
 * ================================================================
 *
 * Consider a simple tree:
 *
 *     0 --- 1 --- 2
 *
 * BFS starts at 0:
 *
 *     0 -> 1 -> 2
 *
 * When processing node 1, we see node 0.
 *
 * But node 0 is already visited.
 *
 * Does that mean there is a cycle?
 *
 * NO.
 *
 * The edge:
 *
 *     0 --- 1
 *
 * is simply the edge we used to reach 1.
 *
 * Therefore, when processing U, if:
 *
 *     V == parent[U]
 *
 * we ignore that edge.
 *
 *
 * ================================================================
 * CYCLE LENGTH FORMULA
 * ================================================================
 *
 * Suppose we find an edge:
 *
 *     U ---- V
 *
 * and both nodes are already visited.
 *
 * BFS has recorded:
 *
 *     dist[U] = shortest distance from start to U
 *     dist[V] = shortest distance from start to V
 *
 * The cycle consists of:
 *
 *     shortest path from start to U
 *     +
 *     shortest path from start to V
 *     +
 *     edge U -> V
 *
 * Therefore:
 *
 *     cycleLength =
 *
 *         dist[U]
 *         +
 *         dist[V]
 *         +
 *         1
 *
 *
 * Example:
 *
 *     dist[U] = 2
 *     dist[V] = 2
 *
 * Then:
 *
 *     cycleLength = 2 + 2 + 1
 *                 = 5
 *
 *
 * ================================================================
 * WHY RUN BFS FROM EVERY NODE?
 * ================================================================
 *
 * A single BFS finds cycles relative to one starting point.
 *
 * But the shortest cycle might be somewhere else in the graph.
 *
 * Example:
 *
 *     0 --- 1 --- 2
 *
 *
 *     5 --- 6
 *     |     |
 *     8 --- 7
 *
 * A BFS starting near the first component won't discover the
 * shortest cycle in the second component.
 *
 * Therefore:
 *
 *     for every node:
 *         run BFS
 *         look for cycles
 *
 *
 * ================================================================
 * CORRECTNESS INTUITION
 * ================================================================
 *
 * For every starting node S:
 *
 *     BFS gives shortest distances from S.
 *
 * Every non-tree edge:
 *
 *     U ---- V
 *
 * that connects two already discovered nodes can form a cycle.
 *
 * We calculate the length of that cycle.
 *
 * Since we repeat this process for every possible starting node,
 * we consider every cycle in the graph.
 *
 * Taking the minimum gives the shortest cycle.
 *
 *
 * ================================================================
 * COMPLEXITY
 * ================================================================
 *
 * Let:
 *
 *     V = number of vertices
 *     E = number of edges
 *
 * One BFS:
 *
 *     O(V + E)
 *
 * We perform BFS from every vertex:
 *
 *     O(V * (V + E))
 *
 * With the given constraints:
 *
 *     V <= 1000
 *     E <= 1000
 *
 * this is completely reasonable.
 *
 *
 * Space:
 *
 *     O(V + E)
 *
 * for the graph, BFS queue, distance array, and parent array.
 */
public class ShortestCycleInGraph {

    /**
     * Finds the length of the shortest cycle in an undirected graph.
     *
     * @param numberOfVertices number of vertices in the graph
     * @param edges            undirected edges
     *
     * @return shortest cycle length, or -1 if no cycle exists
     */
    public int findShortestCycle(
            int numberOfVertices,
            int[][] edges) {


        /*
         * ============================================================
         * STEP 1: BUILD THE ADJACENCY LIST
         * ============================================================
         *
         * The input is an edge list.
         *
         * Example:
         *
         *     edges = [[0,1], [1,2], [2,0]]
         *
         * Because the graph is UNDIRECTED:
         *
         *     0 -> 1
         *     1 -> 0
         *
         * and so on.
         *
         * The adjacency list lets us efficiently find all neighbors
         * of a node.
         */

        List<List<Integer>> adjacencyList =
                new ArrayList<>();

        for (int vertex = 0;
             vertex < numberOfVertices;
             vertex++) {

            adjacencyList.add(new ArrayList<>());
        }


        /*
         * Add every edge in BOTH directions.
         *
         *     u -- v
         *
         * becomes:
         *
         *     u -> v
         *     v -> u
         */
        for (int[] edge : edges) {

            int firstVertex = edge[0];
            int secondVertex = edge[1];

            adjacencyList
                    .get(firstVertex)
                    .add(secondVertex);

            adjacencyList
                    .get(secondVertex)
                    .add(firstVertex);
        }


        /*
         * ============================================================
         * STEP 2: STORE THE BEST ANSWER
         * ============================================================
         *
         * We want the MINIMUM cycle length.
         *
         * Start with infinity so that the first discovered cycle
         * will automatically become our best answer.
         */
        int shortestCycleLength = Integer.MAX_VALUE;


        /*
         * ============================================================
         * STEP 3: RUN BFS FROM EVERY VERTEX
         * ============================================================
         *
         * Why every vertex?
         *
         * Because the shortest cycle could be located anywhere
         * in the graph.
         */
        for (int startVertex = 0;
             startVertex < numberOfVertices;
             startVertex++) {


            /*
             * ========================================================
             * STEP 4: DISTANCE ARRAY
             * ========================================================
             *
             * distance[v] represents:
             *
             *     shortest number of edges from startVertex to v.
             *
             *
             * Example:
             *
             *     start = 0
             *
             *     0 -- 1 -- 2
             *
             * distances:
             *
             *     distance[0] = 0
             *     distance[1] = 1
             *     distance[2] = 2
             *
             *
             * -1 means:
             *
             *     "This vertex has not been visited yet."
             */
            int[] distance =
                    new int[numberOfVertices];

            Arrays.fill(distance, -1);


            /*
             * ========================================================
             * STEP 5: PARENT ARRAY
             * ========================================================
             *
             * parent[v] tells us:
             *
             *     Which vertex did we use to reach v during BFS?
             *
             *
             * Example:
             *
             *     0 -> 1 -> 2
             *
             * then:
             *
             *     parent[1] = 0
             *     parent[2] = 1
             *
             *
             * We need this to distinguish:
             *
             *     normal BFS tree edge
             *
             * from:
             *
             *     an edge that creates a cycle.
             */
            int[] parent =
                    new int[numberOfVertices];

            Arrays.fill(parent, -1);


            /*
             * ========================================================
             * STEP 6: CREATE BFS QUEUE
             * ========================================================
             */
            Queue<Integer> queue =
                    new ArrayDeque<>();


            /*
             * ========================================================
             * STEP 7: INITIALIZE BFS
             * ========================================================
             *
             * We start at startVertex.
             *
             * Distance from start to itself is 0.
             */
            queue.offer(startVertex);
            distance[startVertex] = 0;


            /*
             * ========================================================
             * STEP 8: BFS
             * ========================================================
             */
            while (!queue.isEmpty()) {

                /*
                 * Remove the next vertex from the BFS queue.
                 */
                int currentVertex = queue.poll();


                /*
                 * Examine every neighbor of currentVertex.
                 */
                for (int neighborVertex :
                        adjacencyList.get(currentVertex)) {


                    /*
                     * =================================================
                     * CASE 1: NEIGHBOR HAS NOT BEEN VISITED
                     * =================================================
                     *
                     * This is normal BFS exploration.
                     */
                    if (distance[neighborVertex] == -1) {

                        /*
                         * The neighbor is one edge farther from
                         * the start.
                         */
                        distance[neighborVertex] =
                                distance[currentVertex] + 1;


                        /*
                         * Record how we reached this vertex.
                         */
                        parent[neighborVertex] =
                                currentVertex;


                        /*
                         * Add it to the BFS queue.
                         */
                        queue.offer(neighborVertex);
                    }


                    /*
                     * =================================================
                     * CASE 2: NEIGHBOR IS ALREADY VISITED
                     * =================================================
                     *
                     * This edge may indicate a cycle.
                     *
                     * But we must first make sure it is NOT simply
                     * the edge we used to reach currentVertex.
                     */
                    else if (parent[currentVertex] != neighborVertex) {


                        /*
                         * =================================================
                         * CYCLE FOUND
                         * =================================================
                         *
                         * We have an edge:
                         *
                         *     currentVertex -- neighborVertex
                         *
                         * Both vertices are already reachable from
                         * startVertex.
                         *
                         * The cycle length is:
                         *
                         *     distance[currentVertex]
                         *     +
                         *     distance[neighborVertex]
                         *     +
                         *     1
                         *
                         * The +1 represents the current edge:
                         *
                         *     currentVertex -- neighborVertex
                         */
                        int cycleLength =
                                distance[currentVertex]
                                + distance[neighborVertex]
                                + 1;


                        /*
                         * Keep the shortest cycle found so far.
                         */
                        shortestCycleLength =
                                Math.min(
                                        shortestCycleLength,
                                        cycleLength
                                );
                    }
                }
            }
        }


        /*
         * ============================================================
         * STEP 9: RETURN RESULT
         * ============================================================
         *
         * If shortestCycleLength was never changed, no cycle exists.
         *
         * Otherwise return the shortest cycle length.
         */
        return shortestCycleLength == Integer.MAX_VALUE
                ? -1
                : shortestCycleLength;
    }
}

































































/*
 * LeetCode 2608 - Shortest Cycle in a Graph
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given an UNDIRECTED graph containing n vertices numbered
 * from 0 to n - 1.
 *
 * The graph is represented by an edge list:
 *
 *     edges[i] = [u, v]
 *
 * This represents an undirected edge between u and v:
 *
 *     u <-> v
 *
 * Constraints:
 *
 *     2 <= n <= 1000
 *     1 <= edges.length <= 1000
 *     No self-loops.
 *     No repeated edges.
 *
 * Return the length of the SHORTEST cycle in the graph.
 *
 * Return -1 if no cycle exists.
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * We need to find the cycle containing the MINIMUM number of edges.
 *
 * A cycle:
 *
 *     0 -> 1 -> 2 -> 0
 *
 * has length 3 because it contains 3 edges.
 *
 * Consider:
 *
 *     0 ---- 1
 *      \    /
 *       \  /
 *        2
 *
 * There is a cycle:
 *
 *     0 -> 1 -> 2 -> 0
 *
 * Length = 3.
 *
 * Now consider:
 *
 *     0 ---- 1 ---- 2
 *
 * There is no cycle.
 *
 * Result = -1.
 *
 *
 * IMPORTANT OBSERVATIONS:
 *
 * 1. The graph is UNDIRECTED.
 *
 *    Every edge can be traversed in both directions.
 *
 * 2. Every edge has a weight of 1.
 *
 *    Therefore, BFS is appropriate for finding shortest paths.
 *
 * 3. There are no self-loops and no repeated edges.
 *
 *    Therefore, the smallest possible cycle has length 3.
 *
 * 4. We need the shortest cycle across the entire graph.
 *
 *    A graph can have multiple disconnected components, and each
 *    component may contain its own cycles.
 *
 * 5. DFS can tell us whether a cycle exists, but ordinary DFS does not
 *    guarantee that the cycle it discovers is the shortest one.
 *
 *    BFS is the natural choice for shortest paths in an unweighted graph.
 *
 *
 * ========================================================================
 * 2. APPROACH 1: BFS FROM EVERY NODE - RECOMMENDED
 * ========================================================================
 *
 * CORE IDEA:
 *
 * Start BFS independently from every node.
 *
 * During each BFS:
 *
 *     1. Maintain distance[] from the current source.
 *
 *     2. Maintain parent[] to remember how we reached each node.
 *
 *     3. Whenever we encounter an already visited neighbor that is NOT
 *        the current node's parent, we have discovered a cycle candidate.
 *
 *     4. Calculate its length:
 *
 *            cycleLength =
 *                distance[currentNode]
 *                + distance[neighbor]
 *                + 1
 *
 *     5. Update the global minimum.
 *
 *
 * WHY DO WE NEED THE PARENT ARRAY?
 *
 * Consider a simple path:
 *
 *     0 -------- 1 -------- 2
 *
 * Since the graph is undirected:
 *
 *     0 <-> 1
 *     1 <-> 2
 *
 * Start BFS from node 0:
 *
 *     distance[0] = 0
 *     distance[1] = 1
 *     distance[2] = 2
 *
 * When processing node 1, we encounter node 0 again.
 *
 * Node 0 is already visited.
 *
 * Does that indicate a cycle?
 *
 * NO.
 *
 * We simply traversed the same undirected edge in the reverse direction.
 *
 * This is why we need parent[].
 *
 * If:
 *
 *     neighbor == parent[currentNode]
 *
 * then this is the edge through which we reached the current node.
 *
 * We must ignore it.
 *
 * However, if:
 *
 *     neighbor != parent[currentNode]
 *
 * and the neighbor is already visited, we have found a cycle candidate.
 *
 *
 * HOW DO WE CALCULATE THE CYCLE LENGTH?
 *
 * Consider:
 *
 *       0
 *      / \
 *     1---2
 *
 * Start BFS from node 0:
 *
 *     distance[0] = 0
 *     distance[1] = 1
 *     distance[2] = 1
 *
 * While processing node 1, we encounter node 2.
 *
 * Node 2 has already been discovered.
 *
 * The cycle candidate is:
 *
 *     0 -> 1 -> 2 -> 0
 *
 * Its length:
 *
 *     distance[1] + distance[2] + 1
 *
 *         = 1 + 1 + 1
 *
 *         = 3
 *
 * WHY +1?
 *
 * Because:
 *
 *     distance[currentNode]
 *
 * represents the number of edges from the source to currentNode.
 *
 *     distance[neighbor]
 *
 * represents the number of edges from the source to neighbor.
 *
 * We need to include the additional edge connecting currentNode and
 * neighbor.
 *
 * Therefore, we add 1.
 *
 *
 * COMPLETE ALGORITHM:
 *
 * For every source node:
 *
 *     1. Initialize distance[] to -1.
 *
 *     2. Initialize parent[] to -1.
 *
 *     3. Set:
 *
 *            distance[source] = 0
 *
 *     4. Add source to the BFS queue.
 *
 *     5. While the queue is not empty:
 *
 *            currentNode = queue.poll()
 *
 *            For every neighbor:
 *
 *                If neighbor is not visited:
 *
 *                    distance[neighbor] =
 *                        distance[currentNode] + 1
 *
 *                    parent[neighbor] = currentNode
 *
 *                    Add neighbor to the queue.
 *
 *                Else if neighbor != parent[currentNode]:
 *
 *                    cycleLength =
 *                        distance[currentNode]
 *                        + distance[neighbor]
 *                        + 1
 *
 *                    Update the shortest cycle.
 *
 * Return the minimum cycle length, or -1 if none was found.
 *
 *
 * DRY RUN - EXAMPLE 1:
 *
 *     n = 7
 *
 *     edges = [
 *         [0, 1],
 *         [1, 2],
 *         [2, 0],
 *         [3, 4],
 *         [4, 5],
 *         [5, 6],
 *         [6, 3]
 *     ]
 *
 * Graph components:
 *
 *     Component 1:
 *
 *             0
 *            / \
 *           1---2
 *
 *     Component 2:
 *
 *             3
 *            / \
 *           4   6
 *            \ /
 *             5
 *
 * Component 1 contains a cycle of length 3.
 *
 * Component 2 contains a cycle of length 4.
 *
 *
 * BFS FROM NODE 0:
 *
 * Initial:
 *
 *     distance = [0, -1, -1, -1, -1, -1, -1]
 *
 * Process node 0:
 *
 *     Discover node 1:
 *         distance[1] = 1
 *         parent[1] = 0
 *
 *     Discover node 2:
 *         distance[2] = 1
 *         parent[2] = 0
 *
 * Queue = [1, 2]
 *
 * Process node 1:
 *
 *     Neighbor 0:
 *         Already visited.
 *         But parent[1] == 0.
 *         Ignore it.
 *
 *     Neighbor 2:
 *         Already visited.
 *         parent[1] != 2.
 *
 *         Cycle candidate:
 *
 *             distance[1] + distance[2] + 1
 *
 *                 = 1 + 1 + 1
 *
 *                 = 3
 *
 *     shortestCycle = 3
 *
 * The shortest possible cycle in a simple undirected graph is 3.
 *
 * We can immediately return 3.
 *
 * If we continue exploring all sources, the cycle in the second
 * component has length 4, so the answer remains 3.
 *
 *
 * DRY RUN - EXAMPLE 2:
 *
 *     n = 4
 *
 *     edges = [
 *         [0, 1],
 *         [0, 2]
 *     ]
 *
 * Graph:
 *
 *         1
 *        /
 *       0
 *        \
 *         2
 *
 * Node 3 is isolated.
 *
 * BFS from node 0:
 *
 *     0 -> 1
 *     0 -> 2
 *
 * No already visited neighbor other than the parent is found.
 *
 * BFS from nodes 1, 2, and 3 also finds no cycle.
 *
 * Result = -1.
 *
 *
 * TIME COMPLEXITY:
 *
 * We run BFS from every node.
 *
 * One BFS:
 *
 *     - Every vertex is visited at most once.
 *     - Every undirected edge is examined at most twice.
 *
 * Therefore:
 *
 *     O(V + E)
 *
 * We perform BFS from V different sources.
 *
 * Total:
 *
 *     O(V * (V + E))
 *
 * For this problem:
 *
 *     V <= 1000
 *     E <= 1000
 *
 * Approximately:
 *
 *     1000 * (1000 + 1000)
 *
 *     = 2,000,000
 *
 * This is efficient enough for the given constraints.
 *
 *
 * SPACE COMPLEXITY:
 *
 * Adjacency list:
 *
 *     O(V + E)
 *
 * distance[]:
 *
 *     O(V)
 *
 * parent[]:
 *
 *     O(V)
 *
 * BFS queue:
 *
 *     O(V)
 *
 * Total auxiliary space:
 *
 *     O(V)
 *
 * Total space including graph representation:
 *
 *     O(V + E)
 *
 *
 * ========================================================================
 * 3. APPROACH 2: REMOVE EACH EDGE AND RUN BFS
 * ========================================================================
 *
 * This is an alternative optimal approach for the given constraints.
 *
 * It is also very useful because its correctness is straightforward
 * to prove.
 *
 * CORE IDEA:
 *
 * Think about what makes a cycle.
 *
 * A cycle is formed when:
 *
 *     1. We have a path from u to v.
 *     2. There is an additional edge directly connecting u and v.
 *
 * For example:
 *
 *     0 ---- 1
 *      \    /
 *       \  /
 *        2
 *
 * Remove edge [0, 2].
 *
 * The remaining graph contains:
 *
 *     0 -> 1 -> 2
 *
 * Shortest path from 0 to 2:
 *
 *     0 -> 1 -> 2
 *
 * Path length = 2.
 *
 * Add back the removed edge:
 *
 *     2 -> 0
 *
 * Cycle length:
 *
 *     2 + 1 = 3
 *
 *
 * ALGORITHM:
 *
 * For every edge [u, v]:
 *
 *     1. Temporarily exclude this edge from the graph.
 *
 *     2. Run BFS from u to find the shortest path to v.
 *
 *     3. If v is reachable:
 *
 *            cycleLength = shortestPathLength + 1
 *
 *        The +1 represents the removed edge [u, v].
 *
 *     4. Update the global minimum.
 *
 *     5. Repeat for every edge.
 *
 *
 * WHY DOES THIS WORK?
 *
 * Let the shortest cycle in the original graph have length G.
 *
 * Consider any edge e belonging to that cycle.
 *
 * When we remove e, the remaining edges of the cycle form a path
 * between the endpoints of e.
 *
 * Therefore, BFS will find a shortest path whose length is at most:
 *
 *     G - 1
 *
 * Adding back the removed edge gives a candidate no longer than G.
 *
 * On the other hand, any path between the endpoints of the removed
 * edge, combined with that edge, creates a cycle.
 *
 * Therefore, no candidate can be shorter than the globally shortest
 * cycle G.
 *
 * Hence, taking the minimum over all removed edges gives exactly G.
 *
 *
 * IMPORTANT IMPLEMENTATION DETAIL:
 *
 * We need to distinguish individual edges.
 *
 * Therefore, each adjacency-list entry stores:
 *
 *     - Neighbor node.
 *     - Original edge ID.
 *
 * For example:
 *
 *     edges[0] = [0, 1]
 *     edges[1] = [1, 2]
 *
 * The adjacency list contains:
 *
 *     0 -> (1, edgeId=0)
 *     1 -> (0, edgeId=0)
 *     1 -> (2, edgeId=1)
 *     2 -> (1, edgeId=1)
 *
 * When removing edge ID 0, we skip both adjacency entries carrying ID 0.
 *
 *
 * TIME COMPLEXITY:
 *
 * We execute one BFS for every edge.
 *
 * Number of BFS executions:
 *
 *     E
 *
 * One BFS:
 *
 *     O(V + E)
 *
 * Total:
 *
 *     O(E * (V + E))
 *
 * Given:
 *
 *     V <= 1000
 *     E <= 1000
 *
 * Approximately:
 *
 *     1000 * 2000 = 2,000,000
 *
 * This is also efficient enough.
 *
 *
 * SPACE COMPLEXITY:
 *
 * Graph:
 *
 *     O(V + E)
 *
 * BFS distance[]:
 *
 *     O(V)
 *
 * BFS queue:
 *
 *     O(V)
 *
 * Total:
 *
 *     O(V + E)
 *
 *
 * WHEN WOULD I USE THIS APPROACH?
 *
 * This approach is especially useful when:
 *
 *     - We want a very straightforward correctness argument.
 *     - The number of edges is relatively small.
 *     - We want to understand the relationship between a cycle and
 *       a path between the endpoints of one of its edges.
 *
 *
 * ========================================================================
 * 4. COMPARISON OF THE TWO BFS APPROACHES
 * ========================================================================
 *
 * Approach                       Time Complexity
 * --------------------------------------------------
 * BFS from every vertex          O(V * (V + E))
 * Remove every edge + BFS        O(E * (V + E))
 *
 * Both are suitable for this problem's constraints.
 *
 * The first approach is the standard BFS-based solution.
 *
 * The second approach has a particularly simple correctness proof.
 *
 *
 * ========================================================================
 * 5. WHY NOT USE OTHER GRAPH ALGORITHMS?
 * ========================================================================
 *
 * DFS:
 *
 *     Ordinary DFS can discover a cycle, but the first cycle found is
 *     not necessarily the shortest.
 *
 *     Enumerating all simple cycles can take exponential time.
 *
 * Dijkstra:
 *
 *     All edges have equal weight 1.
 *
 *     BFS is simpler and more efficient.
 *
 * Floyd-Warshall:
 *
 *     O(V^3)
 *
 *     For V = 1000, this is approximately 1 billion operations.
 *
 *     It is unnecessarily expensive for these constraints.
 *
 * Kahn's Algorithm:
 *
 *     Kahn's algorithm is primarily used for topological ordering
 *     and detecting cycles in directed graphs.
 *
 *     It does not directly solve the shortest-cycle problem in an
 *     undirected graph.
 *
 *
 * ========================================================================
 * 6. INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a problem asks for the SHORTEST cycle in an UNWEIGHTED
 * undirected graph, consider:
 *
 *     BFS from every vertex.
 *
 * The important cycle-detection condition is:
 *
 *     Neighbor is already visited
 *     AND
 *     Neighbor is not the current node's parent.
 *
 * The standard candidate formula is:
 *
 *     cycleLength =
 *         distance[currentNode] + distance[neighbor] + 1
 *
 * An alternative is:
 *
 *     Remove each edge and run BFS between its endpoints.
 *
 * For this problem, both approaches are efficient under the constraints.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {

    /*
     * =====================================================================
     * APPROACH 1: BFS FROM EVERY NODE
     * =====================================================================
     *
     * This is the recommended solution.
     *
     * Time Complexity:
     *
     *     O(V * (V + E))
     *
     * Space Complexity:
     *
     *     O(V + E) including the graph.
     *     O(V) auxiliary space excluding the graph.
     *
     * LeetCode method signature:
     *
     *     findShortestCycle(int n, int[][] edges)
     */
    public int findShortestCycle(int n, int[][] edges) {

        /*
         * Step 1:
         * Build an undirected adjacency list.
         *
         * Since the graph is undirected:
         *
         *     u -> v
         *     v -> u
         *
         * Both directions must be added.
         */
        List<Integer>[] graph = buildGraph(n, edges);

        /*
         * The global minimum cycle length.
         *
         * -1 means that we have not found any cycle yet.
         */
        int shortestCycle = -1;

        /*
         * We run BFS independently from every vertex.
         *
         * Why every vertex?
         *
         * Because the shortest cycle can exist in any component,
         * and starting BFS from different vertices helps discover
         * cycles throughout the graph.
         */
        for (int source = 0; source < n; source++) {

            /*
             * distance[node]:
             *
             * Shortest distance from source to node.
             *
             * -1 means that the node has not been visited during
             * this BFS.
             *
             * We reset this array for every source because every
             * BFS must be independent.
             */
            int[] distance = new int[n];

            Arrays.fill(distance, -1);

            /*
             * parent[node]:
             *
             * The node from which we discovered this node.
             *
             * We use it to distinguish a normal reverse traversal
             * of an undirected edge from an actual cycle candidate.
             */
            int[] parent = new int[n];

            Arrays.fill(parent, -1);

            /*
             * We use a primitive int[] as a BFS queue.
             *
             * Benefits:
             *
             *     - No Integer boxing.
             *     - No ArrayDeque object overhead.
             *     - Each vertex enters the queue at most once.
             *
             * Therefore, a queue of size n is sufficient.
             */
            int[] queue = new int[n];

            int head = 0;
            int tail = 0;

            /*
             * Initialize BFS.
             *
             * Distance from source to itself is 0.
             */
            distance[source] = 0;

            queue[tail++] = source;

            /*
             * Process the BFS queue.
             */
            while (head < tail) {

                int currentNode = queue[head++];

                /*
                 * Explore all neighbors of currentNode.
                 */
                for (int neighbor : graph[currentNode]) {

                    /*
                     * CASE 1:
                     *
                     * The neighbor has not been visited yet.
                     *
                     * This means we have found a new shortest path
                     * from source to neighbor through currentNode.
                     */
                    if (distance[neighbor] == -1) {

                        /*
                         * BFS guarantees that this is the shortest
                         * distance from source to neighbor.
                         *
                         * Every edge has weight 1.
                         */
                        distance[neighbor] =
                                distance[currentNode] + 1;

                        /*
                         * Remember how we reached this neighbor.
                         */
                        parent[neighbor] = currentNode;

                        /*
                         * Add it to the BFS queue.
                         */
                        queue[tail++] = neighbor;
                    }

                    /*
                     * CASE 2:
                     *
                     * The neighbor has already been visited.
                     *
                     * We must check whether it is simply the parent
                     * of currentNode.
                     *
                     * If it is the parent, this is just the reverse
                     * direction of the same undirected edge.
                     *
                     * Otherwise, we have found a cycle candidate.
                     */
                    else if (neighbor != parent[currentNode]) {

                        /*
                         * Calculate the cycle candidate.
                         *
                         *     distance[currentNode]
                         *
                         *         Number of edges from source to currentNode.
                         *
                         *     distance[neighbor]
                         *
                         *         Number of edges from source to neighbor.
                         *
                         *     + 1
                         *
                         *         The edge connecting currentNode and neighbor.
                         *
                         * Formula:
                         *
                         *     cycleLength =
                         *         distance[currentNode]
                         *         + distance[neighbor]
                         *         + 1
                         *
                         * We use this candidate to update the global
                         * minimum cycle length.
                         */
                        int cycleLength =
                                distance[currentNode]
                                + distance[neighbor]
                                + 1;

                        /*
                         * First cycle discovered:
                         *
                         *     shortestCycle == -1
                         *
                         * Otherwise, keep the smaller cycle.
                         */
                        if (shortestCycle == -1
                                || cycleLength < shortestCycle) {

                            shortestCycle = cycleLength;
                        }

                        /*
                         * The graph is simple:
                         *
                         *     - No self-loops.
                         *     - No parallel edges.
                         *
                         * Therefore, the minimum possible cycle
                         * length is 3.
                         *
                         * We cannot improve an answer of 3.
                         */
                        if (shortestCycle == 3) {
                            return 3;
                        }
                    }
                }
            }
        }

        /*
         * Return:
         *
         *     Shortest cycle length, if one exists.
         *
         *     -1, if no cycle exists.
         */
        return shortestCycle;
    }


    /*
     * =====================================================================
     * APPROACH 2: REMOVE EACH EDGE AND RUN BFS
     * =====================================================================
     *
     * Alternative solution with a straightforward correctness proof.
     *
     * Time Complexity:
     *
     *     O(E * (V + E))
     *
     * Space Complexity:
     *
     *     O(V + E) including the graph.
     *     O(V) auxiliary space excluding the graph.
     *
     * We represent each adjacency-list entry using a record.
     *
     * The record stores:
     *
     *     neighbor:
     *         The node connected to the current node.
     *
     *     edgeId:
     *         The ID of the original edge.
     *
     * This lets us remove one particular edge while running BFS.
     */
    private record AdjacentEdge(int neighbor, int edgeId) {
    }


    public int findShortestCycleByRemovingEachEdge(
            int n,
            int[][] edges) {

        /*
         * Step 1:
         * Build an adjacency list containing the original edge ID.
         */
        List<AdjacentEdge>[] graph = buildGraphWithEdgeIds(n, edges);

        /*
         * Global minimum cycle length.
         */
        int shortestCycle = -1;

        /*
         * Try removing every original edge.
         *
         * If removing edge [u, v] still leaves a path from u to v,
         * then adding the removed edge back creates a cycle.
         */
        for (int removedEdgeId = 0;
             removedEdgeId < edges.length;
             removedEdgeId++) {

            /*
             * Original edge endpoints.
             */
            int source = edges[removedEdgeId][0];
            int target = edges[removedEdgeId][1];

            /*
             * Distance from source to every vertex after excluding
             * the current edge.
             *
             * -1 means unvisited or unreachable.
             */
            int[] distance = new int[n];

            Arrays.fill(distance, -1);

            /*
             * Primitive BFS queue.
             */
            int[] queue = new int[n];

            int head = 0;
            int tail = 0;

            /*
             * Start BFS from source.
             */
            distance[source] = 0;

            queue[tail++] = source;

            /*
             * Search for the shortest path from source to target
             * without using removedEdgeId.
             *
             * We can stop as soon as target is discovered because
             * BFS discovers nodes in non-decreasing distance order.
             */
            while (head < tail && distance[target] == -1) {

                int currentNode = queue[head++];

                /*
                 * Explore all adjacent edges.
                 */
                for (AdjacentEdge adjacentEdge : graph[currentNode]) {

                    int neighbor = adjacentEdge.neighbor();

                    int edgeId = adjacentEdge.edgeId();

                    /*
                     * Skip the edge currently being removed.
                     *
                     * Both directions of an undirected edge have
                     * the same edge ID, so this excludes the edge
                     * in both directions.
                     */
                    if (edgeId == removedEdgeId) {
                        continue;
                    }

                    /*
                     * We only need to visit each node once.
                     */
                    if (distance[neighbor] != -1) {
                        continue;
                    }

                    /*
                     * Calculate distance to neighbor.
                     */
                    distance[neighbor] =
                            distance[currentNode] + 1;

                    /*
                     * Add neighbor to the queue.
                     */
                    queue[tail++] = neighbor;

                    /*
                     * If target was just discovered, we have found
                     * its shortest path.
                     *
                     * The while condition will stop the BFS.
                     */
                    if (neighbor == target) {
                        break;
                    }
                }
            }

            /*
             * If target is reachable without the removed edge:
             *
             *     shortest path from source to target
             *     +
             *     the removed edge
             *
             * forms a cycle.
             */
            if (distance[target] != -1) {

                /*
                 * Add 1 for the original edge that we removed.
                 */
                int cycleLength = distance[target] + 1;

                /*
                 * Update the shortest cycle.
                 */
                if (shortestCycle == -1
                        || cycleLength < shortestCycle) {

                    shortestCycle = cycleLength;
                }

                /*
                 * No cycle can be shorter than 3 in this graph.
                 */
                if (shortestCycle == 3) {
                    return 3;
                }
            }
        }

        return shortestCycle;
    }


    /*
     * =====================================================================
     * GRAPH BUILDING HELPERS
     * =====================================================================
     */

    /*
     * Builds a normal undirected adjacency list.
     *
     * Example:
     *
     *     edges = [[0, 1], [1, 2]]
     *
     * Result:
     *
     *     graph[0] = [1]
     *     graph[1] = [0, 2]
     *     graph[2] = [1]
     */
    private List<Integer>[] buildGraph(int n, int[][] edges) {

        /*
         * Create an adjacency list for every vertex.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[n];

        for (int node = 0; node < n; node++) {

            graph[node] = new ArrayList<>();
        }

        /*
         * Add every undirected edge in both directions.
         */
        for (int[] edge : edges) {

            int u = edge[0];
            int v = edge[1];

            graph[u].add(v);
            graph[v].add(u);
        }

        return graph;
    }


    /*
     * Builds an adjacency list that also stores the original edge ID.
     *
     * This is needed for the edge-removal approach.
     *
     * Example:
     *
     *     edges = [
     *         [0, 1],  // edge ID 0
     *         [1, 2]   // edge ID 1
     *     ]
     *
     * Result:
     *
     *     graph[0] = [(1, 0)]
     *
     *     graph[1] = [(0, 0), (2, 1)]
     *
     *     graph[2] = [(1, 1)]
     *
     * When removing edge ID 0, we skip both:
     *
     *     0 -> (1, 0)
     *     1 -> (0, 0)
     */
    private List<AdjacentEdge>[] buildGraphWithEdgeIds(
            int n,
            int[][] edges) {

        @SuppressWarnings("unchecked")
        List<AdjacentEdge>[] graph = new ArrayList[n];

        for (int node = 0; node < n; node++) {

            graph[node] = new ArrayList<>();
        }

        /*
         * The loop index is the original edge ID.
         */
        for (int edgeId = 0; edgeId < edges.length; edgeId++) {

            int u = edges[edgeId][0];
            int v = edges[edgeId][1];

            /*
             * Add the edge in both directions.
             *
             * Both entries retain the same original edge ID.
             */
            graph[u].add(new AdjacentEdge(v, edgeId));

            graph[v].add(new AdjacentEdge(u, edgeId));
        }

        return graph;
    }


    /*
     * =====================================================================
     * FINAL RECOMMENDATION
     * =====================================================================
     *
     * For LeetCode 2608:
     *
     *     Use findShortestCycle().
     *
     * It uses BFS from every vertex and has:
     *
     *     Time:  O(V * (V + E))
     *     Space: O(V + E)
     *
     * Also understand findShortestCycleByRemovingEachEdge().
     *
     * It uses:
     *
     *     Time:  O(E * (V + E))
     *     Space: O(V + E)
     *
     * The second approach is particularly useful for understanding
     * how removing one edge from a cycle converts the remaining edges
     * into a path between that edge's endpoints.
     */
}
