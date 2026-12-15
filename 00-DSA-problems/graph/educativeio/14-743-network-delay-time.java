/**
 * ============================================================================
 * NETWORK DELAY TIME - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Can the delay times (weights) be negative?
 *    -> Why: Determines if Dijkstra's algorithm is safe to use. Negative weights require Bellman-Ford. (Constraint says >= 0).
 * Q: Are all nodes guaranteed to be connected?
 *    -> Why: Tells us if we need to handle "unreachable" nodes. (Prompt says return -1 if not possible).
 * Q: Are there multiple edges between the same two nodes?
 *    -> Why: If so, we'd need to pre-process the graph to only keep the shortest edge between them to save time. (Constraint says unique pairs).
 * Q: If multiple signals arrive at a node, which one matters?
 *    -> Why: Clarifies the physical model. The signal is received the moment the *first* (fastest) signal arrives.
 * Q: Are the node labels 0-indexed or 1-indexed?
 *    -> Why: Prevents off-by-one errors when initializing graph arrays. (Constraint says 1 to n).
 *
 * 
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need to find the shortest path from a single source node `k` to *all* other nodes 
 * in a weighted directed graph. Because the signal travels simultaneously along all edges, the time it takes 
 * for *everyone* to get the signal is simply the maximum of these shortest paths. The binding constraint is 
 * that edges have varying weights, meaning a path with more nodes might take less time than a path with fewer nodes.
 *
 * Approach 1: Depth-First Search (DFS) / Backtracking
 * - What I'd try: Start at `k`. Recursively explore every outgoing edge. Maintain a `dist` array. If I reach a 
 *   node and my current elapsed time is strictly less than `dist[node]`, I update it and continue DFS from there.
 * - Why it works: It exhaustively explores every possible path, guaranteeing we eventually find the shortest ones.
 * - Why it's too slow: It eagerly dives deep into paths. If it takes a long, slow path first, it does a massive 
 *   amount of work exploring downstream nodes, only to realize later that a shorter path exists, forcing it to 
 *   re-explore that entire downstream subtree.
 * - Time Complexity: O(N!) — because in a dense graph, we end up exploring every possible permutation of paths 
 *   between nodes, leading to combinatorial explosion.
 * - Space Complexity: O(N + E) — because we store the graph as an adjacency list O(E), and the recursion stack 
 *   can go O(N) deep in the worst case (a single linear chain).
 *
 * Approach 2: Breadth-First Search (Queue) / SPFA (Shortest Path Faster Algorithm)
 * - What work is being repeated in DFS: We explore deep subtrees with sub-optimal starting times.
 * - What property removes the bottleneck: Exploring level-by-level (by edge count) is generally safer. We can 
 *   use a standard Queue. We push `(node, time)` and only push neighbors if we find a strictly shorter time.
 * - What I'd try: Start with `queue = [k]`, `dist[k] = 0`. Pop a node, check all its neighbors. If `dist[curr] + weight < dist[neighbor]`, 
 *   update `dist[neighbor]` and push the neighbor back into the queue.
 * - Why it works: It aggressively prunes paths that are clearly worse than what we've already found.
 * - Why it's too slow (for some graphs): A standard queue processes nodes based on "fewest edges", not "least time". 
 *   We could still reach a node in 2 edges (taking 100 seconds), process its neighbors, and later reach it in 
 *   5 edges (taking 10 seconds), forcing us to re-queue it and re-evaluate its neighbors.
 * - Time Complexity: O(N * E) — because in the worst-case (a graph crafted to trick BFS), a node might be pushed 
 *   back into the queue up to N-1 times, leading to repeated relaxations of its edges.
 * - Space Complexity: O(N + E) — because we store the adjacency list O(E), distance array O(N), and the queue O(N).
 *
 * Approach 3: Dijkstra's Algorithm (The Optimum)
 * - What property removes the SPFA bottleneck: If we always process the node with the absolute *smallest total time 
 *   seen so far*, we are guaranteed that its shortest path is permanently locked in. Why? Because all edge weights 
 *   are >= 0. No other path could possibly reach this node faster, because any detour would have to go through a 
 *   node that currently has an equal or greater time.
 * - What I'd try: Swap the standard `Queue` for a `PriorityQueue` (Min-Heap) ordered by total elapsed time. 
 *   Pop the smallest, lock in its time, and push its neighbors to the heap.
 * - Time Complexity: O(E log E) [or O(E log N)] — because each edge is processed exactly once, and pushing/popping 
 *   from the PriorityQueue takes logarithmic time. The heap can grow to size E if we don't aggressively remove 
 *   duplicates (lazy deletion).
 * - Space Complexity: O(N + E) — because we store the adjacency list O(E), the distance array O(N), and the 
 *   PriorityQueue can hold at most O(E) elements.
 * - Decision: I would write Approach 3 (Dijkstra). It is the canonical solution for Single-Source Shortest Path 
 *   with non-negative weights, avoids the worst-case O(N*E) of SPFA, and demonstrates mastery of heaps.
 *
 * 
 * 3. EDGE CASES
 * ------------------------------------------------
 * - Disconnected Graph / Unreachable nodes: Some nodes have no incoming paths. The `dist` array will remain at 
 *   INFINITY for them, triggering the -1 return condition.
 * - N = 1 (Technically excluded by constraint 1 <= k <= n <= 100 but logically valid): Returns 0, as the source 
 *   already has the signal.
 * - Dead-ends: Nodes with incoming edges but no outgoing edges. Handled naturally; they just don't add anything 
 *   to the queue.
 * - Cyclic graphs: Dijkstra naturally breaks cycles because going in a circle strictly increases time, so the 
 *   `time < dist[node]` check will fail, preventing infinite loops.
 * - 0-weight edges: Valid. The PriorityQueue will instantly pop these (0 delay), which logically simulates 
 *   instantaneous transmission.
 *
 * 
 * 4. KEY INSIGHT & DRY RUN
 * ------------------------------------------------
 * Key Insight: A standard BFS queue expands uniformly by *number of edges*. A PriorityQueue BFS expands uniformly 
 * by *elapsed time*. When edge weights vary, time is the only metric that matters.
 *
 * ASCII Diagram:
 * Consider k = 1.
 *         (4)
 *    1 ---------> 3
 *     \           ^
 *   (1)\         /(1)
 *       v       /
 *         2 ---
 *
 * Standard BFS might visit 3 directly from 1 (Time: 4), then visit 2 (Time: 1). 
 * Then from 2, it visits 3 again (Time: 1 + 1 = 2). It has to re-update node 3!
 * Dijkstra visits by absolute time:
 *
 * Dry Run (Dijkstra):
 * Initial: dist = [∞, ∞, ∞, ∞], PQ = [(node:1, time:0)]
 * 1. Pop (1, 0). dist[1] = 0.
 *    - Neighbors of 1:
 *      - Node 3, weight 4 -> dist[3] = 0+4 = 4. Push (3, 4).
 *      - Node 2, weight 1 -> dist[2] = 0+1 = 1. Push (2, 1).
 *    - PQ state: [(2, 1), (3, 4)]
 *
 * 2. Pop (2, 1). dist[2] = 1.  <-- Dijkstra picks node 2 because 1 < 4!
 *    - Neighbors of 2:
 *      - Node 3, weight 1 -> new time = 1+1 = 2.
 *      - 2 is < dist[3] (which is 4). Update dist[3] = 2. Push (3, 2).
 *    - PQ state: [(3, 2), (3, 4)]
 *
 * 3. Pop (3, 2). dist[3] = 2.
 *    - No outgoing edges.
 *    - PQ state: [(3, 4)]
 *
 * 4. Pop (3, 4). Current time 4 is NOT < dist[3] (which is 2).
 *    - Ignore (Lazy Deletion).
 *    - PQ state: []
 * 
 * Result array: [∞, 0, 1, 2]. Max is 2 (excluding index 0). Answer = 2.
 *
 *
 * 5. PITFALLS & PATTERN RECOGNITION
 * ------------------------------------------------
 * - Pitfall 1: Failing to initialize the `dist` array to a sufficiently large number (like `Integer.MAX_VALUE`).
 * - Pitfall 2: Using a `Set` to track visited nodes but adding them to the set when *pushed* to the queue. In 
 *   Dijkstra, a node is only finalized when it is *popped* from the priority queue. (In practice, tracking 
 *   `time < dist[node]` handles visited states perfectly without needing a Set).
 * - Pitfall 3: Not accounting for disconnected nodes. You must verify that the maximum value in `dist` is not 
 *   still infinity at the end.
 *
 * Pattern Recognition: "Find the minimum time/cost to reach all destinations" -> Single Source Shortest Path.
 * - When weights are non-negative -> Dijkstra (Priority Queue).
 * - When weights can be negative -> Bellman-Ford.
 * - When the graph is an unweighted grid -> Standard BFS (Queue).
 * - Similar Problems: "Path With Maximum Probability", "Cheapest Flights Within K Stops" (Modified Dijkstra).
 *
 * 
 * 6. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if the delay times could be negative? (e.g., a time-travel anomaly?)
 *  -> Dijkstra's algorithm would fail because it assumes a popped node's path is permanently optimal. We would 
 *     have to use the Bellman-Ford algorithm, which relaxes all edges V-1 times. Time complexity would shift 
 *     to O(N * E).
 * 
 * F2: What if the graph is extremely dense, meaning almost every node is connected to every other node (E ≈ V^2)?
 *  -> A PriorityQueue adds O(log E) overhead to every edge relaxation. For extremely dense graphs, a traditional 
 *     array-based Dijkstra (where we manually scan a boolean visited array to find the minimum unvisited node) 
 *     takes O(V^2) time, which can actually outperform the O(E log E) -> O(V^2 log V) heap implementation.
 *
 * F3: What if we needed to know the actual path the signal took to reach the slowest node?
 *  -> We would maintain a `parent[]` array. Whenever we successfully update `dist[neighbor]`, we also set 
 *     `parent[neighbor] = currNode`. At the end, we backtrack from the slowest node using the `parent` array 
 *     to reconstruct the path.
 *
 *
 * 7. SUMMARY
 * ------------------------------------------------
 * Core pattern: Single Source Shortest Path (SSSP) via Dijkstra's Algorithm.
 * Key observation: The total time for *all* nodes to receive the signal is the maximum of their individual 
 *                  shortest-path times from the source.
 * Most common trap: Popping a "stale" state from the Priority Queue without checking if we've already found a 
 *                   better path to that node. (Solved via lazy deletion: `if (currTime > dist[currNode]) continue;`)
 * One-line mental trigger: "Shortest path with weighted edges? Min-Heap Dijkstra."
 */

import java.util.*;

public class NetworkDelayTime {

    /**
     * OPTIMAL APPROACH: Dijkstra's Algorithm
     * Time Complexity: O(E log E) — Each of the E edges is processed at most once. Pushing/popping from 
     *                  the PriorityQueue takes O(log E) since it can grow to size E.
     * Space Complexity: O(N + E) — Adjacency list takes O(E). Distance array takes O(N). 
     *                   PriorityQueue takes O(E) in the worst case (lazy deletion).
     */
    public int networkDelayTimeDijkstra(int[][] times, int n, int k) {
        // Step 1: Build the Adjacency List
        // Map<SourceNode, List<int[]{TargetNode, DelayTime}>>
        Map<Integer, List<int[]>> graph = new HashMap<>();
        for (int i = 1; i <= n; i++) {
            graph.put(i, new ArrayList<>());
        }
        for (int[] edge : times) {
            int u = edge[0]; // source
            int v = edge[1]; // target
            int w = edge[2]; // weight / delay time
            graph.get(u).add(new int[]{v, w});
        }

        // Step 2: Initialize distance array
        // We use an array of size n+1 because node labels are 1-indexed.
        int[] dist = new int[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0; // Distance to the start node is 0

        // Step 3: Initialize Min-Heap (PriorityQueue)
        // PQ holds int arrays: {node, current_total_time}
        // Ordered by current_total_time (index 1) in ascending order.
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{k, 0});

        // Step 4: Process the Priority Queue
        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int currNode = current[0];
            int currTime = current[1];

            // Optimization (Lazy Deletion): 
            // If we've already found a strictly shorter path to currNode before pulling this 
            // specific state out of the PQ, we discard this stale state.
            if (currTime > dist[currNode]) {
                continue;
            }

            // Relax all outgoing edges
            for (int[] neighborEdge : graph.get(currNode)) {
                int nextNode = neighborEdge[0];
                int travelTime = neighborEdge[1];
                
                // If the path strictly through currNode is faster than the best known time to nextNode...
                if (currTime + travelTime < dist[nextNode]) {
                    dist[nextNode] = currTime + travelTime;
                    pq.offer(new int[]{nextNode, dist[nextNode]});
                }
            }
        }

        // Step 5: Find the maximum time across all nodes
        int maxTime = 0;
        for (int i = 1; i <= n; i++) {
            if (dist[i] == Integer.MAX_VALUE) {
                // If any node is still sitting at infinity, it means it's unreachable.
                return -1;
            }
            maxTime = Math.max(maxTime, dist[i]);
        }

        return maxTime;
    }


    /**
     * ALTERNATIVE APPROACH: SPFA (Shortest Path Faster Algorithm) / BFS with Queue
     * Included to demonstrate the intermediate evolutionary step. Valid, but mathematically slower.
     * Time Complexity: O(N * E) — A node can be re-added to the queue multiple times if shorter paths are found.
     * Space Complexity: O(N + E) — Adjacency list O(E) + Distance array O(N) + Queue O(N).
     */
    public int networkDelayTimeSPFA(int[][] times, int n, int k) {
        Map<Integer, List<int[]>> graph = new HashMap<>();
        for (int i = 1; i <= n; i++) graph.put(i, new ArrayList<>());
        for (int[] edge : times) graph.get(edge[0]).add(new int[]{edge[1], edge[2]});

        int[] dist = new int[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0;

        // Standard FIFO Queue instead of PriorityQueue
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(k);

        while (!queue.isEmpty()) {
            int currNode = queue.poll();

            for (int[] neighbor : graph.get(currNode)) {
                int nextNode = neighbor[0];
                int travelTime = neighbor[1];

                if (dist[currNode] + travelTime < dist[nextNode]) {
                    dist[nextNode] = dist[currNode] + travelTime;
                    // Push to queue to evaluate its downstream neighbors with this new shorter time
                    queue.offer(nextNode);
                }
            }
        }

        int max = 0;
        for (int i = 1; i <= n; i++) {
            if (dist[i] == Integer.MAX_VALUE) return -1;
            max = Math.max(max, dist[i]);
        }
        return max;
    }

    
    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        NetworkDelayTime solution = new NetworkDelayTime();

        // Test Case 1: Standard Example (From ASCII diagram in notes)
        // 1->3 (Time 4), 1->2 (Time 1), 2->3 (Time 1)
        int[][] times1 = {{1, 3, 4}, {1, 2, 1}, {2, 3, 1}};
        int n1 = 3;
        int k1 = 1;
        System.out.println("Test Case 1 (Expected 2): " + solution.networkDelayTimeDijkstra(times1, n1, k1));

        // Test Case 2: Disconnected graph (Node 4 is unreachable)
        int[][] times2 = {{1, 2, 1}, {2, 3, 2}};
        int n2 = 4;
        int k2 = 1;
        System.out.println("Test Case 2 (Expected -1): " + solution.networkDelayTimeDijkstra(times2, n2, k2));

        // Test Case 3: N = 1 (Source is the only node)
        int[][] times3 = {};
        int n3 = 1;
        int k3 = 1;
        System.out.println("Test Case 3 (Expected 0): " + solution.networkDelayTimeDijkstra(times3, n3, k3));

        // Test Case 4: Zero-weight edges
        int[][] times4 = {{1, 2, 0}, {2, 3, 0}};
        int n4 = 3;
        int k4 = 1;
        System.out.println("Test Case 4 (Expected 0): " + solution.networkDelayTimeDijkstra(times4, n4, k4));
        
        // Test Case 5: Verification of SPFA Alternative implementation
        System.out.println("Test Case 1 via SPFA (Expected 2): " + solution.networkDelayTimeSPFA(times1, n1, k1));
    }
}











































/**
 * Network Delay Time - All Approaches in One File
 *
 * Key Idea:
 * ----------
 * Find shortest path from source k to all nodes.
 * Then return the MAX distance among all nodes.
 * If any node is unreachable -> return -1
 */
public class NetworkDelayTime {

    /**
     * ================================
     * APPROACH 1: DIJKSTRA (MIN HEAP)
     * ================================
     *
     * Why Dijkstra?
     * - Graph has positive weights
     * - We need shortest path from single source
     *
     * Intuition:
     * ----------
     * Always expand the closest node first.
     *
     * Think:
     * "Signal spreads like waves → closest first"
     */
    public int networkDelayTime_Dijkstra(int[][] times, int n, int k) {

        // Step 1: Build adjacency list
        Map<Integer, List<int[]>> graph = new HashMap<>();

        for (int[] edge : times) {
            graph
                .computeIfAbsent(edge[0], x -> new ArrayList<>())
                .add(new int[]{edge[1], edge[2]}); // (neighbor, weight)
        }

        // Step 2: Min Heap -> (time, node)
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

        pq.offer(new int[]{0, k});

        // Step 3: Distance array
        int[] dist = new int[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0;

        // Step 4: Dijkstra
        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int currTime = current[0];
            int node = current[1];

            // Skip outdated entries (IMPORTANT optimization)
            if (currTime > dist[node]) continue;

            for (int[] neighbor : graph.getOrDefault(node, Collections.emptyList())) {
                int nextNode = neighbor[0];
                int weight = neighbor[1];

                // Relaxation step
                if (dist[nextNode] > currTime + weight) {
                    dist[nextNode] = currTime + weight;
                    pq.offer(new int[]{dist[nextNode], nextNode});
                }
            }
        }

        // Step 5: Find answer
        int answer = 0;

        for (int i = 1; i <= n; i++) {
            if (dist[i] == Integer.MAX_VALUE) return -1; // unreachable
            answer = Math.max(answer, dist[i]);
        }

        return answer;
    }

    /**
     * ===================================
     * APPROACH 2: DIJKSTRA (WITHOUT HEAP)
     * ===================================
     *
     * Uses array instead of heap
     * Pick minimum distance node manually
     *
     * Time: O(V^2)
     * Useful when V is small (n <= 100)
     */
    public int networkDelayTime_Dijkstra_Array(int[][] times, int n, int k) {

        // Build graph
        Map<Integer, List<int[]>> graph = new HashMap<>();
        for (int[] edge : times) {
            graph.computeIfAbsent(edge[0], x -> new ArrayList<>())
                 .add(new int[]{edge[1], edge[2]});
        }

        int[] dist = new int[n + 1];
        boolean[] visited = new boolean[n + 1];

        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0;

        for (int i = 1; i <= n; i++) {

            // Find minimum unvisited node
            int minNode = -1;
            int minDist = Integer.MAX_VALUE;

            for (int j = 1; j <= n; j++) {
                if (!visited[j] && dist[j] < minDist) {
                    minDist = dist[j];
                    minNode = j;
                }
            }

            // No reachable node left
            if (minNode == -1) break;

            visited[minNode] = true;

            // Relax neighbors
            for (int[] neighbor : graph.getOrDefault(minNode, Collections.emptyList())) {
                int next = neighbor[0];
                int weight = neighbor[1];

                if (dist[next] > dist[minNode] + weight) {
                    dist[next] = dist[minNode] + weight;
                }
            }
        }

        int answer = 0;

        for (int i = 1; i <= n; i++) {
            if (dist[i] == Integer.MAX_VALUE) return -1;
            answer = Math.max(answer, dist[i]);
        }

        return answer;
    }

    /**
     * =====================================
     * APPROACH 3: BELLMAN-FORD
     * =====================================
     *
     * Works even with negative weights (not needed here)
     *
     * Time: O(V * E)
     * Slower but simple
     */
    public int networkDelayTime_BellmanFord(int[][] times, int n, int k) {

        int[] dist = new int[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0;

        // Relax edges V-1 times
        for (int i = 1; i < n; i++) {
            boolean updated = false;

            for (int[] edge : times) {
                int u = edge[0], v = edge[1], w = edge[2];

                if (dist[u] != Integer.MAX_VALUE && dist[v] > dist[u] + w) {
                    dist[v] = dist[u] + w;
                    updated = true;
                }
            }

            // Optimization: stop early
            if (!updated) break;
        }

        int answer = 0;

        for (int i = 1; i <= n; i++) {
            if (dist[i] == Integer.MAX_VALUE) return -1;
            answer = Math.max(answer, dist[i]);
        }

        return answer;
    }

    /**
     * =====================================
     * APPROACH 4: FLOYD-WARSHALL (ALL PAIRS)
     * =====================================
     *
     * Overkill for this problem
     *
     * Time: O(n^3)
     * Space: O(n^2)
     */
    public int networkDelayTime_FloydWarshall(int[][] times, int n, int k) {

        int[][] dist = new int[n + 1][n + 1];

        // Initialize
        for (int i = 1; i <= n; i++) {
            Arrays.fill(dist[i], Integer.MAX_VALUE);
            dist[i][i] = 0;
        }

        for (int[] edge : times) {
            dist[edge[0]][edge[1]] = edge[2];
        }

        // Core logic
        for (int via = 1; via <= n; via++) {
            for (int i = 1; i <= n; i++) {
                for (int j = 1; j <= n; j++) {

                    if (dist[i][via] != Integer.MAX_VALUE &&
                        dist[via][j] != Integer.MAX_VALUE) {

                        dist[i][j] = Math.min(dist[i][j],
                                dist[i][via] + dist[via][j]);
                    }
                }
            }
        }

        int answer = 0;

        for (int i = 1; i <= n; i++) {
            if (dist[k][i] == Integer.MAX_VALUE) return -1;
            answer = Math.max(answer, dist[k][i]);
        }

        return answer;
    }

    /**
     * =============================
     * DRY RUN (IMPORTANT FOR INTERVIEW)
     * =============================
     *
     * times = [[2,1,1],[2,3,1],[3,4,1]], n=4, k=2
     *
     * Step 1:
     * dist = [∞, ∞, 0, ∞, ∞]
     *
     * Step 2:
     * From 2 → update 1 and 3
     * dist = [∞, 1, 0, 1, ∞]
     *
     * Step 3:
     * From 1 → nothing
     * From 3 → update 4
     * dist = [∞, 1, 0, 1, 2]
     *
     * Answer = max = 2
     */
}













































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * LeetCode 743 - Network Delay Time
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * We are given:
 *
 *      n       -> Number of nodes, labeled from 1 to n.
 *
 *      times   -> Directed, weighted edges.
 *
 *      k       -> Source node where the signal originates.
 *
 * Every edge is represented as:
 *
 *      times[i] = {source, destination, travelTime}
 *
 * A signal starts at node k and travels through the directed network.
 *
 * Return the minimum time required for ALL n nodes to receive the signal.
 *
 * If some node cannot receive the signal, return -1.
 *
 *
 * IMPORTANT:
 *
 * We are NOT looking for:
 *
 *      1. The longest path in the graph.
 *      2. The shortest path to only one destination.
 *      3. The sum of the shortest distances to all nodes.
 *
 * We need:
 *
 *      The shortest distance from k to EVERY node.
 *
 * Then return the maximum among these shortest distances.
 *
 *
 * =====================================================================================
 * 2. EXAMPLES
 * =====================================================================================
 *
 * Example 1:
 *
 *      Input:
 *
 *          times = [
 *              [2, 1, 1],
 *              [2, 3, 1],
 *              [3, 4, 1]
 *          ]
 *
 *          n = 4
 *          k = 2
 *
 *      Graph:
 *
 *                  1
 *                /
 *          2 -- 1
 *           \
 *            \ 1
 *             3 ----1----> 4
 *
 *      Shortest distances from node 2:
 *
 *          Node 1 = 1
 *          Node 2 = 0
 *          Node 3 = 1
 *          Node 4 = 2
 *
 *      Answer:
 *
 *          max(1, 0, 1, 2) = 2
 *
 *
 * Example 2:
 *
 *      Input:
 *
 *          times = [[1, 2, 1]]
 *
 *          n = 2
 *          k = 1
 *
 *      Shortest distances:
 *
 *          Node 1 = 0
 *          Node 2 = 1
 *
 *      Answer = 1
 *
 *
 * Example 3:
 *
 *      Input:
 *
 *          times = [[1, 2, 1]]
 *
 *          n = 2
 *          k = 2
 *
 *      Shortest distances:
 *
 *          Node 1 = INF (unreachable)
 *          Node 2 = 0
 *
 *      Since node 1 cannot receive the signal:
 *
 *          Answer = -1
 *
 *
 * =====================================================================================
 * 3. CONSTRAINTS
 * =====================================================================================
 *
 *      1 <= k <= n <= 100
 *      1 <= times.length <= 6000
 *
 *      times[i].length == 3
 *
 *      1 <= ui, vi <= n
 *      ui != vi
 *
 *      0 <= wi <= 100
 *
 *      All directed pairs (ui, vi) are unique.
 *
 *
 * IMPORTANT OBSERVATION:
 *
 * Edge weights can be ZERO.
 *
 * Therefore, this is a NON-NEGATIVE WEIGHTED GRAPH.
 *
 * Dijkstra supports zero-weight edges.
 *
 * Dijkstra does NOT require every edge weight to be strictly positive.
 *
 *
 * =====================================================================================
 * 4. GRAPH MODELING
 * =====================================================================================
 *
 * This is a SINGLE-SOURCE SHORTEST-PATH problem.
 *
 * GRAPH:
 *
 *      Vertices = Network nodes.
 *
 *      Directed edges = Signal transmission routes.
 *
 *      Edge weights = Transmission times.
 *
 *      Source = k.
 *
 *      Destination = Every other node.
 *
 *
 * GRAPH PROPERTIES:
 *
 *      1. Directed graph.
 *      2. Weighted graph.
 *      3. Non-negative edge weights.
 *      4. Cycles may exist.
 *      5. Graph may be disconnected.
 *      6. Maximum number of nodes = 100.
 *
 * We can represent it using:
 *
 *      1. Adjacency List.
 *      2. Adjacency Matrix.
 *
 *
 * ADJACENCY LIST:
 *
 *      graph[u] = list of outgoing edges from u.
 *
 * Example:
 *
 *      times = [
 *          [2, 1, 1],
 *          [2, 3, 1],
 *          [3, 4, 1]
 *      ]
 *
 *      graph[2] = [
 *          Edge(to=1, weight=1),
 *          Edge(to=3, weight=1)
 *      ]
 *
 *      graph[3] = [
 *          Edge(to=4, weight=1)
 *      ]
 *
 *      graph[1] = []
 *
 *      graph[4] = []
 *
 * Adjacency List Space:
 *
 *      O(V + E)
 *
 *
 * =====================================================================================
 * 5. THE MOST IMPORTANT OBSERVATION
 * =====================================================================================
 *
 * We need the shortest distance from ONE source to ALL other nodes.
 *
 * Every edge has a NON-NEGATIVE weight.
 *
 * Therefore:
 *
 *      SINGLE SOURCE + NON-NEGATIVE EDGE WEIGHTS
 *
 *                          |
 *                          v
 *
 *                       DIJKSTRA
 *
 *
 * Once we calculate:
 *
 *      distance[1]
 *      distance[2]
 *      ...
 *      distance[n]
 *
 * We check whether any node is unreachable.
 *
 * If:
 *
 *      distance[node] == INF
 *
 * Then return -1.
 *
 * Otherwise:
 *
 *      answer = max(distance[1], distance[2], ..., distance[n])
 *
 *
 * WHY MAXIMUM?
 *
 * Imagine:
 *
 *      Node 1 receives the signal after 1 second.
 *      Node 2 receives the signal after 3 seconds.
 *      Node 3 receives the signal after 2 seconds.
 *      Node 4 receives the signal after 7 seconds.
 *
 * All nodes have received the signal only after 7 seconds.
 *
 * Therefore:
 *
 *      Network Delay = 7
 *
 * It is the maximum of all shortest arrival times.
 *
 *
 * =====================================================================================
 * 6. APPROACH SUMMARY AND COMPLEXITIES
 * =====================================================================================
 *
 * Let:
 *
 *      V = Number of vertices = n
 *      E = Number of directed edges = times.length
 *
 *      C = Maximum edge weight (100 under the given constraints).
 *
 * +------+--------------------------------+-------------------------+------------------+
 * | #    | Approach                       | Time Complexity         | Space Complexity |
 * +------+--------------------------------+-------------------------+------------------+
 * | 1    | DFS - Brute Force               | O(V!) upper bound        | O(V + E)         |
 * | 2    | Bellman-Ford                    | O(V * E)                 | O(V + E)         |
 * | 3    | Dijkstra - Array + Matrix       | O(V^2 + E)               | O(V^2)           |
 * | 4    | Dijkstra - Adjacency List + PQ  | O((V+E) log V)           | O(V + E)         |
 * | 5    | Dijkstra - Early Termination    | O((V+E) log V)           | O(V + E)         |
 * | 6    | Dial's Algorithm                | O(E + V*C)               | O(E + V*C)       |
 * | 7    | Floyd-Warshall                  | O(V^3)                   | O(V^2)           |
 * | 8    | 0-1 BFS                         | O(V + E)                 | O(V + E)         |
 * +------+--------------------------------+-------------------------+------------------+
 *
 * IMPORTANT:
 *
 *      Approach 8 (0-1 BFS) applies only when every edge weight
 *      is either 0 or 1.
 *
 *      The current problem allows weights from 0 to 100.
 *
 *      Therefore, 0-1 BFS is NOT generally applicable.
 *
 *
 * INTERVIEW PRIORITY:
 *
 *      1. Dijkstra with adjacency list and PriorityQueue.
 *      2. Dijkstra with adjacency matrix / array scanning.
 *      3. Bellman-Ford.
 *      4. Floyd-Warshall.
 *      5. Dial's algorithm for bounded integer weights.
 *
 *
 * =====================================================================================
 * 7. APPROACH 1: DFS - BRUTE FORCE
 * =====================================================================================
 *
 * IDEA:
 *
 * Enumerate every possible simple path starting from k.
 *
 * Whenever we reach a node:
 *
 *      Update its minimum discovered distance.
 *
 * A simple path means:
 *
 *      A path that does not visit the same node more than once.
 *
 *
 * WHY CAN WE RESTRICT OURSELVES TO SIMPLE PATHS?
 *
 * All edge weights are non-negative.
 *
 * Suppose a path contains a cycle:
 *
 *      1 -> 2 -> 3 -> 2 -> 4
 *
 * We can remove the cycle:
 *
 *      1 -> 2 -> 4
 *
 * Removing a cycle cannot increase the total cost because
 * all edge weights are non-negative.
 *
 * Therefore, at least one shortest path to every reachable node
 * is a simple path.
 *
 *
 * IMPLEMENTATION:
 *
 *      1. Start at node k with cost 0.
 *      2. Mark the current node as part of the current path.
 *      3. Explore every outgoing edge.
 *      4. Do not revisit a node already in the current path.
 *      5. Update the best distance for every reached node.
 *      6. Backtrack after exploring all outgoing paths.
 *
 *
 * WHY BACKTRACK?
 *
 * We must allow different independent paths to use the same node.
 *
 * Example:
 *
 *      Path A:
 *
 *          1 -> 2 -> 3
 *
 *      Path B:
 *
 *          1 -> 4 -> 3
 *
 * The second path must be explored even after the first path
 * has visited node 3.
 *
 * Therefore, we use a CURRENT PATH visited array, not a permanent
 * global visited array.
 *
 *
 * TIME COMPLEXITY:
 *
 *      Number of simple paths in a dense directed graph can be factorial.
 *
 *      Coarse upper bound:
 *
 *          O(V!)
 *
 *      The exact number depends on the graph structure.
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency list: O(V + E)
 *      Best distances: O(V)
 *      Current path:   O(V)
 *
 *      Total: O(V + E)
 *
 *
 * WHY NOT PROPOSE THIS?
 *
 * It is exponentially expensive.
 *
 * Dijkstra solves this problem much more efficiently.
 *
 *
 * =====================================================================================
 * 8. APPROACH 2: BELLMAN-FORD
 * =====================================================================================
 *
 * IDEA:
 *
 * Bellman-Ford computes shortest paths from one source by repeatedly
 * relaxing every edge.
 *
 *
 * INITIALIZATION:
 *
 *      distance[k] = 0
 *
 *      distance[other nodes] = INF
 *
 *
 * RELAXATION:
 *
 * For every edge:
 *
 *      u -> v with weight w
 *
 * If u is reachable:
 *
 *      candidateDistance = distance[u] + w
 *
 * If:
 *
 *      candidateDistance < distance[v]
 *
 * Update:
 *
 *      distance[v] = candidateDistance
 *
 *
 * WHY DO WE REPEAT THIS V-1 TIMES?
 *
 * In a graph containing V vertices, a shortest simple path
 * contains at most V-1 edges.
 *
 * Each complete iteration relaxes all edges.
 *
 * After:
 *
 *      1 iteration:
 *          Shortest paths using at most 1 edge are accounted for.
 *
 *      2 iterations:
 *          Shortest paths using at most 2 edges are accounted for.
 *
 *      ...
 *
 *      V-1 iterations:
 *          Shortest paths using at most V-1 edges are accounted for.
 *
 * Therefore, all shortest paths are calculated.
 *
 *
 * EARLY TERMINATION:
 *
 * Suppose an entire iteration does not update any distance.
 *
 * No later iteration can improve anything.
 *
 * We can safely stop.
 *
 *
 * WHY IS BELLMAN-FORD RELEVANT?
 *
 * Bellman-Ford supports negative edge weights.
 *
 * It can also detect reachable negative-weight cycles.
 *
 * Dijkstra cannot correctly handle negative edge weights.
 *
 * However:
 *
 *      This problem guarantees non-negative weights.
 *
 * Therefore, Dijkstra is preferable.
 *
 *
 * TIME COMPLEXITY:
 *
 *      At most V-1 iterations.
 *
 *      Each iteration examines E edges.
 *
 *      O(V * E)
 *
 * SPACE COMPLEXITY:
 *
 *      Distance array: O(V)
 *      Edge list:      O(E)
 *
 *      Total: O(V + E)
 *
 *
 * =====================================================================================
 * 9. APPROACH 3: DIJKSTRA - ADJACENCY MATRIX + LINEAR SEARCH
 * =====================================================================================
 *
 * This is the basic implementation of Dijkstra.
 *
 * It does not use a PriorityQueue.
 *
 *
 * DATA STRUCTURES:
 *
 *      long[][] adjacencyMatrix
 *
 *      long[] distance
 *
 *      boolean[] visited
 *
 *
 * IDEA:
 *
 * Repeat V times:
 *
 *      1. Find the unvisited node with the smallest distance.
 *      2. Mark it visited.
 *      3. Relax all its outgoing edges.
 *
 *
 * STEP 1: INITIALIZE DISTANCES
 *
 *      distance[k] = 0
 *
 *      distance[other nodes] = INF
 *
 *
 * STEP 2: FIND THE CLOSEST UNVISITED NODE
 *
 *      Select:
 *
 *          u = argmin(distance[u])
 *
 *          among all unvisited nodes.
 *
 *
 * STEP 3: MARK IT VISITED
 *
 * Why?
 *
 * Because all edge weights are non-negative.
 *
 * Once the minimum-distance unvisited node is selected,
 * its shortest distance is finalized.
 *
 *
 * STEP 4: RELAX ITS OUTGOING EDGES
 *
 *      candidateDistance = distance[u] + weight[u][v]
 *
 * If this is smaller:
 *
 *      distance[v] = candidateDistance
 *
 *
 * WHY DOES THIS WORK?
 *
 * Suppose we select node u with the smallest unvisited distance.
 *
 * Since all remaining edge weights are non-negative, no alternative
 * path through another unvisited node can make the distance to u
 * smaller.
 *
 * Therefore, u is finalized.
 *
 *
 * TIME COMPLEXITY:
 *
 * Finding the next minimum node:
 *
 *      O(V)
 *
 * Repeated V times:
 *
 *      O(V^2)
 *
 * Relaxing all possible destinations:
 *
 *      O(V^2)
 *
 * Building the matrix:
 *
 *      O(V^2 + E)
 *
 * Overall:
 *
 *      O(V^2 + E) = O(V^2)
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency matrix: O(V^2)
 *      Distance array:   O(V)
 *      Visited array:    O(V)
 *
 *      Total: O(V^2)
 *
 *
 * WHEN IS THIS USEFUL?
 *
 * When:
 *
 *      - The graph is dense.
 *      - V is relatively small.
 *      - You want a simple implementation without heap overhead.
 *
 * Here:
 *
 *      n <= 100
 *
 * So this is a perfectly valid solution.
 *
 * However, the adjacency-list + PriorityQueue implementation is
 * the standard general-purpose Dijkstra solution.
 *
 *
 * =====================================================================================
 * 10. APPROACH 4: DIJKSTRA - ADJACENCY LIST + PRIORITY QUEUE
 * =====================================================================================
 *
 * THIS IS THE RECOMMENDED SOLUTION.
 *
 *
 * IDEA:
 *
 * Instead of scanning every unvisited node to find the smallest
 * distance, use a MIN-HEAP.
 *
 * The heap always returns the node with the smallest known distance.
 *
 *
 * DATA STRUCTURES:
 *
 *      List<List<Edge>> graph
 *
 *      long[] distance
 *
 *      PriorityQueue<NodeDistance> minHeap
 *
 *
 * INITIALIZATION:
 *
 *      distance[k] = 0
 *
 *      minHeap.offer(k, 0)
 *
 *
 * PROCESSING:
 *
 *      1. Remove the minimum-distance state from the heap.
 *
 *      2. Check whether it is stale.
 *
 *      3. Examine every outgoing edge.
 *
 *      4. Relax the destination's distance.
 *
 *      5. Insert the updated state into the heap.
 *
 *
 * IMPORTANT: WHY USE A PRIORITY QUEUE?
 *
 * Suppose we have:
 *
 *      distance:
 *
 *          Node 1 = 0
 *          Node 2 = 5
 *          Node 3 = 2
 *          Node 4 = 8
 *
 * A regular queue processes in insertion order.
 *
 * But Dijkstra must process the smallest-distance node first.
 *
 * The min-heap gives:
 *
 *      Node 1 -> 0
 *      Node 3 -> 2
 *      Node 2 -> 5
 *      Node 4 -> 8
 *
 *
 * IMPORTANT: JAVA PRIORITYQUEUE DOES NOT SUPPORT DECREASE-KEY
 * =================================================================
 *
 * Consider:
 *
 *      Node 3 is inserted with distance 10.
 *
 * Later, we discover:
 *
 *      Node 3 has distance 5.
 *
 * A typical indexed heap would update the existing entry using
 * decrease-key.
 *
 * Java's PriorityQueue does not offer a direct decrease-key operation.
 *
 * The standard Java solution is LAZY INSERTION:
 *
 *      Insert a new entry with distance 5.
 *
 *      Leave the old entry with distance 10 in the heap.
 *
 * When the old entry is eventually removed:
 *
 *      If (heapDistance != distance[node])
 *
 *          Skip it as a stale entry.
 *
 *
 * WHY STRICTLY USE candidateDistance < distance[next]?
 *
 * Zero-weight edges are allowed.
 *
 * Consider a zero-weight cycle:
 *
 *      1 -> 2 (0)
 *      2 -> 1 (0)
 *
 * If we enqueue whenever:
 *
 *      candidateDistance <= distance[next]
 *
 * equal-distance entries may be inserted repeatedly.
 *
 * Using strict improvement:
 *
 *      candidateDistance < distance[next]
 *
 * prevents unnecessary duplicate states.
 *
 *
 * TIME COMPLEXITY:
 *
 *      Building adjacency list: O(V + E)
 *
 *      Each edge is examined once per finalized node.
 *
 *      Priority queue operations:
 *
 *          O((V + E) log V)
 *
 * Therefore:
 *
 *      O((V + E) log V)
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency list: O(V + E)
 *      Distance array: O(V)
 *      Priority queue: O(E) in the lazy implementation.
 *
 *      Total: O(V + E)
 *
 *
 * INTERVIEW RECOMMENDATION:
 *
 * Always be comfortable implementing this version.
 *
 *
 * =====================================================================================
 * 11. APPROACH 5: DIJKSTRA WITH EARLY TERMINATION
 * =====================================================================================
 *
 * We need the maximum shortest distance across all nodes.
 *
 * There is an additional optimization.
 *
 * Dijkstra removes nodes from the min-heap in nondecreasing
 * shortest-distance order.
 *
 * Suppose:
 *
 *      We have finalized 3 out of 5 nodes.
 *
 *      Next finalized distances:
 *
 *          2
 *          4
 *          6
 *
 * The next node will have a shortest distance >= 6.
 *
 * When the last remaining node is finalized, its distance is
 * the maximum shortest distance among all nodes.
 *
 * Therefore:
 *
 *      If finalizedNodeCount == n:
 *
 *          return currentDistance
 *
 * We do not need to finish any additional processing.
 *
 * IMPORTANT:
 *
 * This is correct only after checking for stale heap entries
 * and counting each node as finalized exactly once.
 *
 * If the heap becomes empty before finalizing n nodes:
 *
 *      Some nodes are unreachable.
 *
 *      Return -1.
 *
 *
 * COMPLEXITY:
 *
 *      Same worst-case complexity as ordinary Dijkstra:
 *
 *      Time:  O((V + E) log V)
 *      Space: O(V + E)
 *
 *
 * =====================================================================================
 * 12. APPROACH 6: DIAL'S ALGORITHM
 * =====================================================================================
 *
 * This is an important specialized shortest-path algorithm.
 *
 * Dijkstra's algorithm uses a priority queue for arbitrary
 * non-negative weights.
 *
 * However, here:
 *
 *      0 <= weight <= 100
 *
 * Edge weights are NON-NEGATIVE INTEGERS with a SMALL UPPER BOUND.
 *
 * Dial's algorithm can exploit this.
 *
 *
 * IDEA:
 *
 * Instead of a min-heap, maintain buckets indexed by distance.
 *
 *      bucket[0]  -> States with distance 0.
 *      bucket[1]  -> States with distance 1.
 *      bucket[2]  -> States with distance 2.
 *      ...
 *
 * Always process the smallest current distance.
 *
 *
 * WHY DO WE KNOW THE MAXIMUM SHORTEST DISTANCE?
 *
 * With non-negative edge weights, a shortest path can be made simple.
 *
 * A simple path contains at most:
 *
 *      V - 1 edges.
 *
 * Maximum edge weight:
 *
 *      C
 *
 * Therefore:
 *
 *      Maximum possible shortest distance <= (V - 1) * C
 *
 * This gives us a finite bucket range.
 *
 *
 * COMPLEXITY:
 *
 *      O(E + V*C)
 *
 * Here C = 100.
 *
 * Therefore:
 *
 *      O(E + 100*V)
 *
 * SPACE:
 *
 *      O(E + V*C)
 *
 * Dial's algorithm is useful for bounded non-negative integer weights.
 *
 * Dijkstra with a PriorityQueue is more general and easier to reuse.
 *
 *
 * =====================================================================================
 * 13. APPROACH 7: FLOYD-WARSHALL
 * =====================================================================================
 *
 * Floyd-Warshall calculates SHORTEST PATHS BETWEEN ALL PAIRS OF NODES.
 *
 * It is not a single-source algorithm.
 *
 * It answers:
 *
 *      dist[i][j] = Shortest distance from i to j.
 *
 *
 * INITIALIZATION:
 *
 *      dist[i][i] = 0
 *
 *      dist[u][v] = minimum direct edge weight from u to v.
 *
 *      dist[i][j] = INF if no direct edge exists.
 *
 *
 * TRANSITION:
 *
 * For every possible intermediate node mid:
 *
 *      dist[i][j] = min(
 *
 *          dist[i][j],
 *
 *          dist[i][mid] + dist[mid][j]
 *
 *      )
 *
 *
 * WHY DOES THIS WORK?
 *
 * At each iteration, we allow one additional node as an
 * intermediate vertex.
 *
 * After considering all possible intermediate vertices,
 * we have the shortest distances between every pair.
 *
 *
 * FINAL ANSWER:
 *
 *      Find the row corresponding to source k.
 *
 *      answer = max(dist[k][1], ..., dist[k][n])
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(V^3)
 *
 * SPACE COMPLEXITY:
 *
 *      O(V^2)
 *
 *
 * IS IT VALID HERE?
 *
 * Yes.
 *
 * n <= 100.
 *
 * 100^3 = 1,000,000 iterations, which is entirely reasonable.
 *
 * But it computes all-pairs shortest paths even though we need
 * only one source.
 *
 * So Dijkstra is more appropriate.
 *
 *
 * =====================================================================================
 * 14. APPROACH 8: 0-1 BFS
 * =====================================================================================
 *
 * 0-1 BFS is a specialized shortest-path algorithm.
 *
 * It applies when every edge weight is either:
 *
 *      0
 *      1
 *
 * Instead of a PriorityQueue, it uses a Deque.
 *
 *
 * TRANSITION:
 *
 *      weight = 0:
 *
 *          Add the next state to the FRONT.
 *
 *      weight = 1:
 *
 *          Add the next state to the BACK.
 *
 *
 * WHY?
 *
 * Zero-weight edges do not increase the distance.
 *
 * One-weight edges increase the distance by exactly one.
 *
 * This maintains a suitable distance ordering using a deque.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(V + E)
 *
 * SPACE COMPLEXITY:
 *
 *      O(V + E)
 *
 *
 * IMPORTANT:
 *
 * The actual problem allows:
 *
 *      0 <= weight <= 100
 *
 * Therefore, ordinary 0-1 BFS is not generally applicable.
 *
 * It becomes applicable only for a modified problem in which
 * every edge has weight 0 or 1.
 *
 *
 * =====================================================================================
 * 15. WHY ORDINARY BFS IS NOT CORRECT
 * =====================================================================================
 *
 * BFS finds the path with the minimum NUMBER OF EDGES.
 *
 * Network Delay Time asks for the minimum TOTAL EDGE WEIGHT.
 *
 * These are different.
 *
 *
 * EXAMPLE:
 *
 *      1 -> 3, weight = 10
 *
 *      1 -> 2, weight = 1
 *      2 -> 3, weight = 1
 *
 * BFS might prefer:
 *
 *      1 -> 3
 *
 * because it uses only one edge.
 *
 * But the cost is:
 *
 *      10
 *
 * The actual shortest path is:
 *
 *      1 -> 2 -> 3
 *
 * Total cost:
 *
 *      1 + 1 = 2
 *
 * Therefore:
 *
 *      BFS is not suitable for arbitrary weighted edges.
 *
 *      Dijkstra is suitable for non-negative weighted edges.
 *
 *
 * =====================================================================================
 * 16. DETAILED JAVA IMPLEMENTATION
 * =====================================================================================
 */
public class Solution {

    /**
     * An outgoing edge in the adjacency list.
     *
     * Example:
     *
     *      Edge(to=4, weight=7)
     *
     * Means:
     *
     *      Current node -> 4
     *      Transmission cost = 7
     *
     * We use long for weights and distances internally to make
     * arithmetic safer.
     *
     * Record gives us immutable fields and generated accessors.
     */
    private record Edge(
            int to,
            long weight
    ) {
    }


    /**
     * Complete directed edge.
     *
     * Used by Bellman-Ford and other edge-list-based approaches.
     *
     * Example:
     *
     *      DirectedEdge(from=2, to=4, weight=7)
     */
    private record DirectedEdge(
            int from,
            int to,
            long weight
    ) {
    }


    /**
     * PriorityQueue entry for Dijkstra.
     *
     * node:
     *      Current node.
     *
     * distance:
     *      Known distance from the source to this node at insertion time.
     *
     * IMPORTANT:
     *
     * This distance is a snapshot.
     *
     * The latest distance is always maintained in distance[].
     *
     * We use the record to detect stale heap entries.
     */
    private record NodeDistance(
            int node,
            long distance
    ) {
    }


    /*
     * Represents infinity.
     *
     * We use a fraction of Long.MAX_VALUE so that adding ordinary
     * edge weights does not overflow.
     */
    private static final long INF = Long.MAX_VALUE / 4;


    // =================================================================================
    // COMMON VALIDATION
    // =================================================================================

    /**
     * Validates the network input.
     *
     * LeetCode guarantees valid input, but defensive validation
     * makes the implementations safer to reuse.
     *
     * Checks:
     *
     *      1. n >= 1.
     *      2. times is not null.
     *      3. Source k is in [1,n].
     *      4. Every edge has exactly three integers.
     *      5. Source and destination are valid nodes.
     *      6. No self-loop.
     *      7. All weights are non-negative.
     *
     * Empty edge list is accepted as a mathematically valid graph.
     *
     * For n = 1 and an empty edge list, answer = 0.
     *
     * Time:  O(E)
     * Space: O(1)
     */
    private boolean isValidInput(
            int[][] times,
            int n,
            int k
    ) {

        if (n < 1 || times == null) {
            return false;
        }

        if (k < 1 || k > n) {
            return false;
        }

        for (int[] time : times) {

            if (time == null || time.length != 3) {
                return false;
            }

            int from = time[0];
            int to = time[1];
            int weight = time[2];

            if (from < 1 || from > n) {
                return false;
            }

            if (to < 1 || to > n) {
                return false;
            }

            if (from == to) {
                return false;
            }

            if (weight < 0) {
                return false;
            }
        }

        return true;
    }


    // =================================================================================
    // COMMON HELPER: BUILD ADJACENCY LIST
    // =================================================================================

    /**
     * Builds the directed weighted graph using an adjacency list.
     *
     * We use:
     *
     *      List<List<Edge>>
     *
     * instead of:
     *
     *      List<Edge>[]
     *
     * Both are valid.
     *
     * The nested List approach avoids generic-array warnings.
     *
     *
     * INDEXING:
     *
     * Nodes are labeled from 1 to n.
     *
     * Therefore, we allocate n+1 lists.
     *
     * Index 0 remains unused.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     */
    private List<List<Edge>> buildAdjacencyList(
            int[][] times,
            int n
    ) {

        List<List<Edge>> graph = new ArrayList<>(n + 1);

        /*
         * Initialize an empty adjacency list for every node.
         */
        for (int node = 0; node <= n; node++) {
            graph.add(new ArrayList<>());
        }

        /*
         * Add all directed edges.
         */
        for (int[] time : times) {

            int from = time[0];
            int to = time[1];
            int weight = time[2];

            graph.get(from).add(
                    new Edge(to, weight)
            );
        }

        return graph;
    }


    // =================================================================================
    // COMMON HELPER: BUILD EDGE LIST
    // =================================================================================

    /**
     * Creates a flat list of directed edges.
     *
     * Useful for Bellman-Ford.
     *
     * Time Complexity:  O(E)
     * Space Complexity: O(E)
     */
    private List<DirectedEdge> buildEdgeList(int[][] times) {

        List<DirectedEdge> edges = new ArrayList<>(times.length);

        for (int[] time : times) {

            edges.add(
                    new DirectedEdge(
                            time[0],
                            time[1],
                            time[2]
                    )
            );
        }

        return edges;
    }


    // =================================================================================
    // COMMON HELPER: CALCULATE NETWORK DELAY FROM DISTANCE ARRAY
    // =================================================================================

    /**
     * Calculates the final network delay.
     *
     * Input:
     *
     *      distance[node] = shortest distance from source to node.
     *
     * Output:
     *
     *      Maximum shortest distance if every node is reachable.
     *
     *      -1 if at least one node is unreachable.
     *
     *
     * IMPORTANT:
     *
     * We check unreachable nodes before returning the maximum.
     */
    private int calculateNetworkDelay(
            long[] distance,
            int n
    ) {

        long networkDelay = 0;

        for (int node = 1; node <= n; node++) {

            /*
             * At least one node cannot receive the signal.
             */
            if (distance[node] == INF) {
                return -1;
            }

            /*
             * The signal reaches this node after distance[node].
             *
             * All nodes have received it after the maximum arrival time.
             */
            networkDelay = Math.max(
                    networkDelay,
                    distance[node]
            );
        }

        return (int) networkDelay;
    }


    // =================================================================================
    // APPROACH 1: DFS - BRUTE FORCE
    // =================================================================================

    /**
     * DFS brute-force solution.
     *
     *
     * IDEA:
     *
     * Enumerate every simple path from source k.
     *
     * Maintain:
     *
     *      bestDistance[node]
     *
     * Whenever we visit a node, update its best known distance.
     *
     *
     * WHY A BOOLEAN[] CURRENT PATH ARRAY?
     *
     * Cycles may exist.
     *
     * For example:
     *
     *      1 -> 2 -> 3 -> 1
     *
     * Without cycle prevention, recursive DFS may continue forever.
     *
     * We only prevent revisiting a node on the CURRENT recursive path.
     *
     * After returning from recursion, we unmark it.
     *
     *
     * WHY NOT A PERMANENT VISITED ARRAY?
     *
     * Consider:
     *
     *      Path A:
     *
     *          1 -> 2 -> 3
     *
     *      Path B:
     *
     *          1 -> 4 -> 3
     *
     * Both paths must be explored because Path B might have a
     * smaller total weight.
     *
     *
     * COMPLEXITY:
     *
     *      Time:  O(V!) upper bound in a dense graph.
     *      Space: O(V + E)
     *
     * This is not suitable as the final solution.
     */
    public int networkDelayTimeDfsBruteForce(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        List<List<Edge>> graph = buildAdjacencyList(times, n);

        long[] bestDistance = new long[n + 1];

        Arrays.fill(bestDistance, INF);

        boolean[] onCurrentPath = new boolean[n + 1];

        /*
         * Source has distance zero.
         */
        dfsEnumerateSimplePaths(
                k,
                0,
                graph,
                onCurrentPath,
                bestDistance
        );

        return calculateNetworkDelay(bestDistance, n);
    }


    /**
     * Recursive brute-force helper.
     *
     * currentDistance:
     *      Total weight of the current path.
     *
     * onCurrentPath:
     *      Prevents cycles within this particular recursive path.
     *
     * bestDistance:
     *      Minimum discovered distance to each node.
     */
    private void dfsEnumerateSimplePaths(
            int currentNode,
            long currentDistance,
            List<List<Edge>> graph,
            boolean[] onCurrentPath,
            long[] bestDistance
    ) {

        /*
         * Update the shortest known distance to the current node.
         */
        bestDistance[currentNode] = Math.min(
                bestDistance[currentNode],
                currentDistance
        );

        /*
         * Mark current node as part of this recursive path.
         */
        onCurrentPath[currentNode] = true;

        /*
         * Explore every outgoing edge.
         */
        for (Edge edge : graph.get(currentNode)) {

            int nextNode = edge.to();

            /*
             * Skip a node already present in the current path.
             */
            if (onCurrentPath[nextNode]) {
                continue;
            }

            /*
             * Non-negative weights guarantee that removing cycles
             * cannot make a shortest path worse.
             *
             * Therefore, enumerating simple paths is sufficient.
             */
            dfsEnumerateSimplePaths(
                    nextNode,
                    currentDistance + edge.weight(),
                    graph,
                    onCurrentPath,
                    bestDistance
            );
        }

        /*
         * BACKTRACKING:
         *
         * Allow other independent paths to visit this node.
         */
        onCurrentPath[currentNode] = false;
    }


    // =================================================================================
    // APPROACH 2: BELLMAN-FORD
    // =================================================================================

    /**
     * Bellman-Ford shortest-path algorithm.
     *
     *
     * WHY USE BELLMAN-FORD?
     *
     * It supports:
     *
     *      - Positive edge weights.
     *      - Zero edge weights.
     *      - Negative edge weights.
     *
     * It can also detect reachable negative cycles.
     *
     * The current problem has no negative edge weights, so Dijkstra
     * is usually preferable.
     *
     *
     * INITIALIZATION:
     *
     *      distance[k] = 0
     *
     *      distance[others] = INF
     *
     *
     * RELAXATION:
     *
     * For every edge u -> v with weight w:
     *
     *      if (distance[u] != INF)
     *
     *          candidate = distance[u] + w
     *
     *          if (candidate < distance[v])
     *
     *              distance[v] = candidate
     *
     *
     * WHY V-1 ITERATIONS?
     *
     * Any shortest path in a graph without negative cycles can
     * be represented as a simple path.
     *
     * A simple path contains at most V-1 edges.
     *
     * Therefore, V-1 complete relaxation passes are sufficient.
     *
     *
     * EARLY TERMINATION:
     *
     * If one complete pass does not update any distance,
     * the algorithm can stop.
     *
     *
     * TIME:
     *
     *      O(V * E)
     *
     * SPACE:
     *
     *      O(V + E)
     */
    public int networkDelayTimeBellmanFord(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        List<DirectedEdge> edges = buildEdgeList(times);

        long[] distance = new long[n + 1];

        Arrays.fill(distance, INF);

        distance[k] = 0;

        /*
         * At most V-1 relaxation passes.
         */
        for (int pass = 1; pass <= n - 1; pass++) {

            boolean updated = false;

            /*
             * Relax every edge.
             */
            for (DirectedEdge edge : edges) {

                int from = edge.from();
                int to = edge.to();

                long weight = edge.weight();

                /*
                 * We cannot relax from an unreachable source.
                 */
                if (distance[from] == INF) {
                    continue;
                }

                long candidateDistance =
                        distance[from] + weight;

                if (candidateDistance < distance[to]) {

                    distance[to] = candidateDistance;

                    updated = true;
                }
            }

            /*
             * No updates means all shortest distances are already final.
             */
            if (!updated) {
                break;
            }
        }

        return calculateNetworkDelay(distance, n);
    }


    // =================================================================================
    // APPROACH 3: DIJKSTRA - ADJACENCY MATRIX + LINEAR SEARCH
    // =================================================================================

    /**
     * Dijkstra without PriorityQueue.
     *
     * Uses:
     *
     *      Adjacency Matrix.
     *      Distance Array.
     *      Visited Array.
     *
     *
     * ALGORITHM:
     *
     * Repeat at most V times:
     *
     *      1. Find the unvisited node with minimum distance.
     *      2. If no reachable unvisited node exists, stop.
     *      3. Mark the selected node as visited.
     *      4. Relax all outgoing edges.
     *
     *
     * WHY DOES IT WORK?
     *
     * Because all weights are non-negative.
     *
     * Once the smallest-distance unvisited node is selected,
     * no other unvisited path can produce a smaller distance
     * to that node.
     *
     *
     * EDGE CASE:
     *
     * Zero-weight edges are valid.
     *
     * The selection condition:
     *
     *      distance[node] < minimumDistance
     *
     * works correctly with zero.
     *
     *
     * TIME:
     *
     *      Finding minimum node: O(V) per iteration.
     *      Relaxation:           O(V) per iteration.
     *      Iterations:           V.
     *
     *      Total: O(V^2 + E)
     *
     * SPACE:
     *
     *      O(V^2)
     *
     *
     * WHEN WOULD I PROPOSE THIS?
     *
     *      - Dense graphs.
     *      - Small number of vertices.
     *      - When a heap is unnecessary.
     *
     * Here n <= 100, so this is a perfectly acceptable solution.
     */
    public int networkDelayTimeDijkstraMatrix(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        /*
         * adjacencyMatrix[u][v]:
         *
         * Direct edge weight from u to v.
         *
         * INF means no direct edge exists.
         *
         * Nodes are 1-indexed.
         */
        long[][] adjacencyMatrix = new long[n + 1][n + 1];

        for (int node = 0; node <= n; node++) {
            Arrays.fill(adjacencyMatrix[node], INF);
        }

        /*
         * Build the directed adjacency matrix.
         */
        for (int[] time : times) {

            int from = time[0];
            int to = time[1];
            int weight = time[2];

            /*
             * Use minimum in case duplicate edges are supplied.
             *
             * The original constraints guarantee unique directed pairs.
             */
            adjacencyMatrix[from][to] = Math.min(
                    adjacencyMatrix[from][to],
                    weight
            );
        }

        long[] distance = new long[n + 1];

        Arrays.fill(distance, INF);

        boolean[] visited = new boolean[n + 1];

        /*
         * Source distance is zero.
         */
        distance[k] = 0;

        /*
         * Dijkstra's main loop.
         */
        for (int iteration = 1; iteration <= n; iteration++) {

            int closestNode = -1;

            long minimumDistance = INF;

            /*
             * STEP 1:
             *
             * Find the unvisited node having the smallest distance.
             *
             * This linear scan replaces PriorityQueue.
             */
            for (int node = 1; node <= n; node++) {

                if (!visited[node]
                        && distance[node] < minimumDistance) {

                    minimumDistance = distance[node];

                    closestNode = node;
                }
            }

            /*
             * No unvisited reachable node remains.
             *
             * Other nodes are unreachable.
             */
            if (closestNode == -1) {
                break;
            }

            /*
             * STEP 2:
             *
             * Finalize this node.
             */
            visited[closestNode] = true;

            /*
             * STEP 3:
             *
             * Relax every possible outgoing edge.
             *
             * An adjacency matrix requires examining all n possible
             * destinations, including non-neighbors.
             */
            for (int nextNode = 1; nextNode <= n; nextNode++) {

                long edgeWeight =
                        adjacencyMatrix[closestNode][nextNode];

                /*
                 * No direct edge exists.
                 */
                if (edgeWeight == INF) {
                    continue;
                }

                /*
                 * A visited node is already finalized.
                 */
                if (visited[nextNode]) {
                    continue;
                }

                long candidateDistance =
                        distance[closestNode] + edgeWeight;

                if (candidateDistance < distance[nextNode]) {

                    distance[nextNode] = candidateDistance;
                }
            }
        }

        return calculateNetworkDelay(distance, n);
    }


    // =================================================================================
    // APPROACH 4: DIJKSTRA - ADJACENCY LIST + PRIORITY QUEUE
    // =================================================================================

    /**
     * RECOMMENDED SOLUTION.
     *
     * Dijkstra using an adjacency list and min-heap.
     *
     *
     * WHY THIS IMPLEMENTATION?
     *
     * It combines:
     *
     *      1. Efficient sparse graph representation.
     *      2. Efficient selection of the minimum-distance node.
     *      3. Relaxation of only actual outgoing edges.
     *
     *
     * DATA STRUCTURES:
     *
     *      List<List<Edge>> graph
     *
     *      long[] distance
     *
     *      PriorityQueue<NodeDistance> minHeap
     *
     *
     * INITIALIZATION:
     *
     *      distance[k] = 0
     *
     *      distance[other nodes] = INF
     *
     *      minHeap = [(k, 0)]
     *
     *
     * PROCESSING:
     *
     *      1. Poll the minimum-distance entry.
     *
     *      2. Skip it if it is stale.
     *
     *      3. Traverse outgoing edges.
     *
     *      4. Calculate the candidate distance.
     *
     *      5. Relax if it improves the best known distance.
     *
     *      6. Insert the improved state into the heap.
     *
     *
     * IMPORTANT: ZERO-WEIGHT EDGES
     *
     * This implementation supports:
     *
     *      weight = 0
     *
     * because Dijkstra works with non-negative weights.
     *
     *
     * IMPORTANT: STALE PRIORITY QUEUE ENTRIES
     *
     * Suppose:
     *
     *      Node 3 inserted with distance 10.
     *
     * Later:
     *
     *      Node 3 discovered with distance 5.
     *
     * We insert another entry.
     *
     * When the old entry is removed:
     *
     *      state.distance() != distance[state.node()]
     *
     * We skip it.
     *
     *
     * WHY DOES THIS NOT CAUSE INCORRECT RESULTS?
     *
     * The distance array always stores the current best known distance.
     *
     * The priority queue is just a collection of candidate states.
     *
     * Outdated candidates are ignored.
     *
     *
     * TIME COMPLEXITY:
     *
     *      Build adjacency list: O(V + E)
     *
     *      Heap-based Dijkstra:
     *
     *          O((V + E) log V)
     *
     *      Total:
     *
     *          O((V + E) log V)
     *
     * SPACE COMPLEXITY:
     *
     *      Graph:           O(V + E)
     *      Distance array:  O(V)
     *      Priority queue:  O(E) in the lazy implementation.
     *
     *      Total:
     *
     *          O(V + E)
     *
     *
     * INTERVIEW:
     *
     * This is the solution I would propose as the primary answer.
     */
    public int networkDelayTimeDijkstra(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        List<List<Edge>> graph = buildAdjacencyList(times, n);

        long[] distance = new long[n + 1];

        Arrays.fill(distance, INF);

        /*
         * Create a min-heap ordered by distance.
         *
         * Comparator.comparingLong avoids:
         *
         *      (int) (a.distance() - b.distance())
         *
         * Subtraction-based comparators can overflow.
         */
        PriorityQueue<NodeDistance> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingLong(NodeDistance::distance)
                                .thenComparingInt(NodeDistance::node)
                );

        /*
         * Starting node has distance zero.
         */
        distance[k] = 0;

        minHeap.offer(
                new NodeDistance(k, 0)
        );

        while (!minHeap.isEmpty()) {

            /*
             * STEP 1:
             *
             * Remove the entry having the smallest distance.
             */
            NodeDistance currentState = minHeap.poll();

            int currentNode = currentState.node();

            long currentDistance = currentState.distance();

            /*
             * STEP 2:
             *
             * STALE ENTRY CHECK.
             *
             * If the distance stored in this heap entry does not
             * match the latest best distance, skip it.
             *
             * A better path was discovered after this entry
             * was inserted.
             */
            if (currentDistance != distance[currentNode]) {
                continue;
            }

            /*
             * STEP 3:
             *
             * Explore only actual outgoing neighbors.
             */
            for (Edge edge : graph.get(currentNode)) {

                int nextNode = edge.to();

                long edgeWeight = edge.weight();

                /*
                 * STEP 4:
                 *
                 * Calculate the distance through currentNode.
                 */
                long candidateDistance =
                        currentDistance + edgeWeight;

                /*
                 * STEP 5:
                 *
                 * RELAXATION.
                 *
                 * Update only when a strictly shorter path is found.
                 */
                if (candidateDistance < distance[nextNode]) {

                    distance[nextNode] = candidateDistance;

                    /*
                     * STEP 6:
                     *
                     * Insert the improved candidate.
                     *
                     * Java PriorityQueue does not have decrease-key.
                     *
                     * We use lazy insertion and discard stale entries
                     * when they are later removed.
                     */
                    minHeap.offer(
                            new NodeDistance(
                                    nextNode,
                                    candidateDistance
                            )
                    );
                }
            }
        }

        /*
         * Dijkstra has finished.
         *
         * Every reachable node has its shortest distance.
         *
         * Check for unreachable nodes and calculate the maximum.
         */
        return calculateNetworkDelay(distance, n);
    }


    // =================================================================================
    // APPROACH 5: DIJKSTRA - EARLY TERMINATION
    // =================================================================================

    /**
     * Optimized Dijkstra.
     *
     * Difference from the previous method:
     *
     * We stop immediately after all n nodes have been finalized.
     *
     *
     * WHY IS THIS POSSIBLE?
     *
     * Dijkstra extracts nodes in nondecreasing shortest-distance order.
     *
     * Suppose finalized distances are:
     *
     *      0, 1, 2, 5, 8
     *
     * The last finalized node has distance 8.
     *
     * Since all nodes are finalized, every node has received the signal.
     *
     * Therefore:
     *
     *      Network Delay = 8
     *
     * There is no need to calculate anything further.
     *
     *
     * IMPORTANT:
     *
     * We must count only finalized nodes.
     *
     * A node is finalized when:
     *
     *      1. Its heap entry is not stale.
     *      2. It is removed from the min-heap for the first time.
     *
     * With non-negative edge weights, that distance is final.
     *
     *
     * WHY IS A SEPARATE finalized ARRAY USEFUL?
     *
     * It makes the correctness condition explicit.
     *
     * Each node is counted at most once.
     *
     *
     * COMPLEXITY:
     *
     *      Same worst-case complexity:
     *
     *      Time:  O((V + E) log V)
     *      Space: O(V + E)
     */
    public int networkDelayTimeDijkstraEarlyTermination(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        List<List<Edge>> graph = buildAdjacencyList(times, n);

        long[] distance = new long[n + 1];

        Arrays.fill(distance, INF);

        boolean[] finalized = new boolean[n + 1];

        PriorityQueue<NodeDistance> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingLong(NodeDistance::distance)
                );

        distance[k] = 0;

        minHeap.offer(
                new NodeDistance(k, 0)
        );

        int finalizedCount = 0;

        while (!minHeap.isEmpty()) {

            NodeDistance currentState = minHeap.poll();

            int currentNode = currentState.node();

            long currentDistance = currentState.distance();

            /*
             * Ignore outdated heap entries.
             */
            if (currentDistance != distance[currentNode]) {
                continue;
            }

            /*
             * Additional protection against duplicate finalization.
             */
            if (finalized[currentNode]) {
                continue;
            }

            /*
             * The smallest current distance is now final.
             */
            finalized[currentNode] = true;

            finalizedCount++;

            /*
             * All nodes have received the signal.
             *
             * Because Dijkstra finalizes nodes in nondecreasing
             * shortest-distance order, this is the latest arrival time.
             */
            if (finalizedCount == n) {
                return (int) currentDistance;
            }

            /*
             * Relax outgoing edges.
             */
            for (Edge edge : graph.get(currentNode)) {

                int nextNode = edge.to();

                if (finalized[nextNode]) {
                    continue;
                }

                long candidateDistance =
                        currentDistance + edge.weight();

                if (candidateDistance < distance[nextNode]) {

                    distance[nextNode] = candidateDistance;

                    minHeap.offer(
                            new NodeDistance(
                                    nextNode,
                                    candidateDistance
                            )
                    );
                }
            }
        }

        /*
         * The heap became empty before all nodes were finalized.
         *
         * At least one node is unreachable.
         */
        return -1;
    }


    // =================================================================================
    // APPROACH 6: DIAL'S ALGORITHM
    // =================================================================================

    /**
     * Dial's algorithm for small non-negative integer edge weights.
     *
     *
     * WHY CONSIDER THIS?
     *
     * The problem guarantees:
     *
     *      0 <= weight <= 100
     *
     * This is a relatively small integer weight range.
     *
     * Instead of using a PriorityQueue, we maintain buckets
     * corresponding to possible distance values.
     *
     *
     * BUCKET REPRESENTATION:
     *
     *      buckets[0] -> Nodes with distance 0.
     *      buckets[1] -> Nodes with distance 1.
     *      buckets[2] -> Nodes with distance 2.
     *      ...
     *
     *
     * WHY IS THE BUCKET RANGE FINITE?
     *
     * A shortest path can always be represented as a simple path
     * because weights are non-negative.
     *
     * A simple path contains at most n-1 edges.
     *
     * Let:
     *
     *      C = maximum edge weight.
     *
     * Then:
     *
     *      Maximum shortest distance <= (n-1)*C
     *
     * Therefore, we can create:
     *
     *      (n-1)*C + 1
     *
     * buckets.
     *
     *
     * PROCESSING:
     *
     *      1. Start at distance 0.
     *      2. Process the current bucket.
     *      3. Relax its outgoing edges.
     *      4. Insert improvements into their distance buckets.
     *      5. Continue increasing the current distance.
     *
     *
     * STALE ENTRIES:
     *
     * A node might be inserted into a bucket with an older distance.
     *
     * When removing:
     *
     *      distance[node] != currentDistance
     *
     * Skip it.
     *
     *
     * IMPORTANT:
     *
     * This implementation uses a full bucket range rather than
     * circular buckets.
     *
     * That is easy to understand and sufficient for the constraints.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(E + V*C)
     *
     * SPACE COMPLEXITY:
     *
     *      O(E + V*C)
     *
     * With:
     *
     *      V <= 100
     *      C <= 100
     *
     * the bucket range is small.
     *
     *
     * WHEN TO USE?
     *
     * When edge weights are non-negative integers with a small
     * upper bound.
     */
    public int networkDelayTimeDial(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        List<List<Edge>> graph = buildAdjacencyList(times, n);

        /*
         * Find the maximum edge weight in this input.
         *
         * It is at most 100 under the problem constraints.
         */
        int maximumEdgeWeight = 0;

        for (int[] time : times) {

            maximumEdgeWeight = Math.max(
                    maximumEdgeWeight,
                    time[2]
            );
        }

        /*
         * Any shortest simple path has at most n-1 edges.
         *
         * Therefore, the maximum possible shortest path distance is:
         *
         *      (n-1)*maximumEdgeWeight
         */
        int maximumPossibleShortestDistance =
                (n - 1) * maximumEdgeWeight;

        /*
         * We use int distances because the given constraints
         * guarantee that the result is small.
         */
        int[] distance = new int[n + 1];

        Arrays.fill(distance, Integer.MAX_VALUE);

        /*
         * Create one bucket for every possible distance.
         *
         * ArrayList is used to manage the bucket collection.
         */
        List<ArrayDeque<Integer>> buckets =
                new ArrayList<>(maximumPossibleShortestDistance + 1);

        for (
                int index = 0;
                index <= maximumPossibleShortestDistance;
                index++
        ) {

            buckets.add(new ArrayDeque<>());
        }

        /*
         * Initialize source.
         */
        distance[k] = 0;

        buckets.get(0).offer(k);

        /*
         * Process buckets in increasing distance order.
         */
        for (
                int currentDistance = 0;
                currentDistance <= maximumPossibleShortestDistance;
                currentDistance++
        ) {

            ArrayDeque<Integer> currentBucket =
                    buckets.get(currentDistance);

            while (!currentBucket.isEmpty()) {

                int currentNode = currentBucket.poll();

                /*
                 * Ignore outdated bucket entries.
                 */
                if (distance[currentNode] != currentDistance) {
                    continue;
                }

                /*
                 * Relax outgoing edges.
                 */
                for (Edge edge : graph.get(currentNode)) {

                    int nextNode = edge.to();

                    int candidateDistance =
                            currentDistance + (int) edge.weight();

                    /*
                     * A shortest simple path cannot exceed the
                     * maximumPossibleShortestDistance.
                     *
                     * Candidates above this bound cannot produce
                     * a shortest distance for any node.
                     */
                    if (candidateDistance > maximumPossibleShortestDistance) {
                        continue;
                    }

                    if (candidateDistance < distance[nextNode]) {

                        distance[nextNode] = candidateDistance;

                        buckets.get(candidateDistance).offer(nextNode);
                    }
                }
            }
        }

        /*
         * Convert integer distance array into the standard
         * network delay result.
         */
        long[] longDistance = new long[n + 1];

        Arrays.fill(longDistance, INF);

        for (int node = 1; node <= n; node++) {

            if (distance[node] != Integer.MAX_VALUE) {
                longDistance[node] = distance[node];
            }
        }

        return calculateNetworkDelay(longDistance, n);
    }


    // =================================================================================
    // APPROACH 7: FLOYD-WARSHALL
    // =================================================================================

    /**
     * Floyd-Warshall all-pairs shortest-path algorithm.
     *
     *
     * IDEA:
     *
     * Calculate shortest distances between every pair of nodes.
     *
     * Maintain:
     *
     *      distance[i][j]
     *
     * Meaning:
     *
     *      Shortest known distance from i to j.
     *
     *
     * INITIALIZATION:
     *
     *      distance[i][i] = 0
     *
     *      distance[u][v] = edge weight
     *
     *      distance[i][j] = INF if no direct edge exists.
     *
     *
     * TRANSITION:
     *
     * Consider every node as an intermediate node.
     *
     * Suppose we are considering intermediate node mid.
     *
     * The shortest path from i to j can be:
     *
     *      1. The existing path i -> j.
     *
     *      2. A path i -> mid -> j.
     *
     * Therefore:
     *
     *      distance[i][j] = min(
     *
     *          distance[i][j],
     *
     *          distance[i][mid] + distance[mid][j]
     *
     *      )
     *
     *
     * LOOP ORDER:
     *
     *      mid -> i -> j
     *
     * Keep the intermediate node in the outermost loop.
     *
     *
     * FINAL ANSWER:
     *
     * We only need distances from source k.
     *
     *      distance[k][1]
     *      distance[k][2]
     *      ...
     *      distance[k][n]
     *
     * Return their maximum if every node is reachable.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V^3)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V^2)
     *
     *
     * WHEN WOULD I USE IT?
     *
     *      - When all-pairs shortest paths are needed.
     *      - When n is relatively small.
     *      - When a simple matrix-based solution is acceptable.
     *
     * For Network Delay Time, this computes more information
     * than necessary.
     */
    public int networkDelayTimeFloydWarshall(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        long[][] distance = new long[n + 1][n + 1];

        /*
         * Initialize all distances to infinity.
         */
        for (int node = 0; node <= n; node++) {
            Arrays.fill(distance[node], INF);
        }

        /*
         * Distance from every node to itself is zero.
         */
        for (int node = 1; node <= n; node++) {
            distance[node][node] = 0;
        }

        /*
         * Initialize direct edges.
         */
        for (int[] time : times) {

            int from = time[0];
            int to = time[1];
            int weight = time[2];

            /*
             * Use minimum in case duplicate edges are supplied.
             */
            distance[from][to] = Math.min(
                    distance[from][to],
                    weight
            );
        }

        /*
         * Floyd-Warshall:
         *
         * Consider every node as an intermediate node.
         */
        for (int intermediate = 1;
             intermediate <= n;
             intermediate++) {

            for (int from = 1; from <= n; from++) {

                /*
                 * If from cannot reach intermediate, there is
                 * no path through this intermediate node.
                 */
                if (distance[from][intermediate] == INF) {
                    continue;
                }

                for (int to = 1; to <= n; to++) {

                    /*
                     * If intermediate cannot reach to,
                     * we cannot construct this route.
                     */
                    if (distance[intermediate][to] == INF) {
                        continue;
                    }

                    /*
                     * Candidate path:
                     *
                     *      from -> intermediate -> to
                     */
                    long candidateDistance =
                            distance[from][intermediate]
                                    + distance[intermediate][to];

                    /*
                     * Keep the shorter of:
                     *
                     *      Existing route.
                     *      Route through intermediate.
                     */
                    if (candidateDistance < distance[from][to]) {

                        distance[from][to] = candidateDistance;
                    }
                }
            }
        }

        /*
         * Extract the source-to-all-nodes distances.
         */
        long[] sourceDistances = distance[k];

        return calculateNetworkDelay(sourceDistances, n);
    }


    // =================================================================================
    // APPROACH 8: 0-1 BFS - SPECIALIZED VARIANT
    // =================================================================================

    /**
     * Specialized 0-1 BFS implementation.
     *
     * IMPORTANT:
     *
     * This method is NOT generally applicable to the original
     * problem because the original weights can range from 0 to 100.
     *
     * Use only when every edge weight is either 0 or 1.
     *
     *
     * DATA STRUCTURES:
     *
     *      Deque<NodeDistance>
     *
     *
     * RULE:
     *
     *      If edge weight = 0:
     *
     *          Add next state to the FRONT.
     *
     *      If edge weight = 1:
     *
     *          Add next state to the BACK.
     *
     *
     * WHY DOES THIS WORK?
     *
     * A zero-weight edge does not increase the shortest distance.
     *
     * A one-weight edge increases it by exactly one.
     *
     * The deque maintains the required distance ordering.
     *
     *
     * TIME:
     *
     *      O(V + E)
     *
     * SPACE:
     *
     *      O(V + E)
     *
     *
     * VALIDATION:
     *
     * If an edge weight is greater than 1, this specialized method
     * throws IllegalArgumentException.
     */
    public int networkDelayTimeZeroOneBfs(
            int[][] times,
            int n,
            int k
    ) {

        if (!isValidInput(times, n, k)) {
            return -1;
        }

        /*
         * Verify the special 0/1 weight requirement.
         */
        for (int[] time : times) {

            if (time[2] != 0 && time[2] != 1) {

                throw new IllegalArgumentException(
                        "0-1 BFS requires every edge weight to be 0 or 1."
                );
            }
        }

        List<List<Edge>> graph = buildAdjacencyList(times, n);

        long[] distance = new long[n + 1];

        Arrays.fill(distance, INF);

        Deque<NodeDistance> deque = new ArrayDeque<>();

        distance[k] = 0;

        deque.offerFirst(
                new NodeDistance(k, 0)
        );

        while (!deque.isEmpty()) {

            NodeDistance currentState = deque.pollFirst();

            int currentNode = currentState.node();

            long currentDistance = currentState.distance();

            /*
             * Skip outdated entries.
             */
            if (currentDistance != distance[currentNode]) {
                continue;
            }

            for (Edge edge : graph.get(currentNode)) {

                int nextNode = edge.to();

                long candidateDistance =
                        currentDistance + edge.weight();

                if (candidateDistance < distance[nextNode]) {

                    distance[nextNode] = candidateDistance;

                    NodeDistance nextState = new NodeDistance(
                            nextNode,
                            candidateDistance
                    );

                    /*
                     * Zero-cost transitions are processed first.
                     */
                    if (edge.weight() == 0) {

                        deque.offerFirst(nextState);

                    } else {

                        deque.offerLast(nextState);
                    }
                }
            }
        }

        return calculateNetworkDelay(distance, n);
    }


    // =================================================================================
    // 17. LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode expects:
     *
     *      public int networkDelayTime(int[][] times, int n, int k)
     *
     * Recommended implementation:
     *
     *      Dijkstra + Adjacency List + PriorityQueue.
     *
     *
     * WHY?
     *
     *      - Single-source shortest paths.
     *      - All edge weights are non-negative.
     *      - Efficient for sparse and moderately dense graphs.
     *      - Works with zero-weight edges.
     *      - Avoids unnecessary all-pairs calculations.
     *
     *
     * COMPLEXITIES:
     *
     *      Time:  O((V + E) log V)
     *
     *      Space: O(V + E)
     */
    public int networkDelayTime(
            int[][] times,
            int n,
            int k
    ) {

        return networkDelayTimeDijkstra(times, n, k);
    }


    // =================================================================================
    // 18. EXAMPLES AND DRY RUNS
    // =================================================================================

    /*
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 1: BASIC NETWORK
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {2, 1, 1},
     *          {2, 3, 1},
     *          {3, 4, 1}
     *      };
     *
     *      n = 4
     *      k = 2
     *
     *
     * INITIAL STATE:
     *
     *      distance:
     *
     *          Node 1 = INF
     *          Node 2 = 0
     *          Node 3 = INF
     *          Node 4 = INF
     *
     *      PriorityQueue:
     *
     *          [(2,0)]
     *
     *
     * ITERATION 1:
     *
     *      Poll (2,0).
     *
     *      Outgoing edges:
     *
     *          2 -> 1, weight 1
     *          2 -> 3, weight 1
     *
     *      Relax:
     *
     *          distance[1] = 0 + 1 = 1
     *          distance[3] = 0 + 1 = 1
     *
     *      PriorityQueue:
     *
     *          [(1,1), (3,1)]
     *
     *
     * ITERATION 2:
     *
     *      Poll (1,1).
     *
     *      Node 1 has no outgoing edges.
     *
     *      PriorityQueue:
     *
     *          [(3,1)]
     *
     *
     * ITERATION 3:
     *
     *      Poll (3,1).
     *
     *      Outgoing edge:
     *
     *          3 -> 4, weight 1
     *
     *      Relax:
     *
     *          distance[4] = 1 + 1 = 2
     *
     *      PriorityQueue:
     *
     *          [(4,2)]
     *
     *
     * ITERATION 4:
     *
     *      Poll (4,2).
     *
     *      No outgoing edges.
     *
     *
     * FINAL DISTANCES:
     *
     *          distance[1] = 1
     *          distance[2] = 0
     *          distance[3] = 1
     *          distance[4] = 2
     *
     *      Network delay = max(1,0,1,2)
     *
     *      Answer = 2
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 2: UNREACHABLE NODE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {1, 2, 1}
     *      };
     *
     *      n = 2
     *      k = 2
     *
     *
     * INITIAL:
     *
     *      distance[1] = INF
     *      distance[2] = 0
     *
     *      PriorityQueue = [(2,0)]
     *
     *
     * PROCESS:
     *
     *      Poll node 2.
     *
     *      Node 2 has no outgoing edges.
     *
     *      Heap becomes empty.
     *
     *
     * FINAL:
     *
     *      distance[1] = INF
     *      distance[2] = 0
     *
     *      Node 1 is unreachable.
     *
     *      Answer = -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 3: DIRECT PATH IS NOT NECESSARILY SHORTEST
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {1, 3, 10},
     *          {1, 2, 1},
     *          {2, 3, 1}
     *      };
     *
     *      n = 3
     *      k = 1
     *
     * Possible paths to node 3:
     *
     *      Direct:
     *
     *          1 -> 3
     *
     *          Cost = 10
     *
     *      Indirect:
     *
     *          1 -> 2 -> 3
     *
     *          Cost = 1 + 1 = 2
     *
     * Shortest:
     *
     *      distance[3] = 2
     *
     * Final distances:
     *
     *      Node 1 = 0
     *      Node 2 = 1
     *      Node 3 = 2
     *
     * Answer = 2
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 4: ZERO-WEIGHT EDGE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {1, 2, 0},
     *          {2, 3, 5}
     *      };
     *
     *      n = 3
     *      k = 1
     *
     * Distances:
     *
     *      Node 1 = 0
     *      Node 2 = 0
     *      Node 3 = 5
     *
     * Answer = 5
     *
     * IMPORTANT:
     *
     * Dijkstra supports zero-weight edges.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 5: ZERO-WEIGHT CYCLE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {1, 2, 0},
     *          {2, 1, 0},
     *          {2, 3, 4}
     *      };
     *
     *      n = 3
     *      k = 1
     *
     * The graph contains:
     *
     *      1 -> 2 -> 1
     *
     * Both edges have weight zero.
     *
     * Dijkstra terminates correctly because we only insert
     * a new state when a STRICT improvement is found.
     *
     * Distances:
     *
     *      Node 1 = 0
     *      Node 2 = 0
     *      Node 3 = 4
     *
     * Answer = 4
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 6: MULTIPLE PATHS TO ONE NODE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {1, 2, 10},
     *          {1, 3, 2},
     *          {3, 2, 3},
     *          {2, 4, 1},
     *          {3, 4, 10}
     *      };
     *
     *      n = 4
     *      k = 1
     *
     * Shortest distances:
     *
     *      Node 1 = 0
     *      Node 3 = 2
     *      Node 2 = 5
     *      Node 4 = 6
     *
     * The best route to node 2 is:
     *
     *      1 -> 3 -> 2
     *
     * Cost = 2 + 3 = 5
     *
     * The best route to node 4 is:
     *
     *      1 -> 3 -> 2 -> 4
     *
     * Cost = 2 + 3 + 1 = 6
     *
     * Answer = 6
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 7: SOURCE HAS NO OUTGOING EDGES
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {
     *          {1, 2, 5}
     *      };
     *
     *      n = 2
     *      k = 2
     *
     * Node 2 is the source, but no edge leaves node 2.
     *
     * Node 1 cannot be reached.
     *
     * Answer = -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 8: SINGLE NODE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = {}
     *
     *      n = 1
     *      k = 1
     *
     * We are already at the only node.
     *
     * Distance:
     *
     *      distance[1] = 0
     *
     * Answer = 0
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 9: NULL INPUT
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = null
     *
     * Our defensive validation returns:
     *
     *      -1
     *
     * This is outside the LeetCode constraints.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 10: EMPTY EDGE LIST
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      times = new int[0][3]
     *      n = 3
     *      k = 1
     *
     * Only node 1 is reachable.
     *
     * Nodes 2 and 3 are unreachable.
     *
     * Answer = -1
     *
     *
     * =====================================================================================
     * 19. IMPORTANT EDGE-CASE CHECKLIST
     * =====================================================================================
     *
     *      [x] Null times array.
     *      [x] Empty edge list.
     *      [x] Single node.
     *      [x] Source is node 1.
     *      [x] Source is node n.
     *      [x] Source has no outgoing edges.
     *      [x] Some nodes unreachable.
     *      [x] All nodes reachable.
     *      [x] Direct edge to destination.
     *      [x] Indirect path is shorter than direct path.
     *      [x] Multiple paths to the same destination.
     *      [x] Zero-weight edge.
     *      [x] Zero-weight cycle.
     *      [x] Directed cycles.
     *      [x] Multiple incoming edges.
     *      [x] Multiple outgoing edges.
     *      [x] Dense graph.
     *      [x] Sparse graph.
     *      [x] Maximum weight 100.
     *      [x] Non-negative weights.
     *
     *
     * =====================================================================================
     * 20. WHY DIJKSTRA IS CORRECT
     * =====================================================================================
     *
     * The key property is:
     *
     *      All edge weights are non-negative.
     *
     * Suppose Dijkstra removes node u from the priority queue
     * with the minimum tentative distance.
     *
     * Assume for contradiction that there exists a shorter path
     * from source to u.
     *
     * Consider the first not-yet-finalized vertex along that
     * hypothetical shorter path.
     *
     * Its predecessor must already have been finalized.
     *
     * When that predecessor was processed, Dijkstra would have
     * relaxed the edge leading to this vertex.
     *
     * Because all remaining edges have non-negative weights,
     * the path cannot become cheaper by continuing beyond that
     * predecessor and then coming back to u.
     *
     * This contradicts the assumption that u was removed with
     * a non-optimal minimum distance.
     *
     * Therefore, when a node is removed with its current best
     * distance, its shortest distance is final.
     *
     * IMPORTANT:
     *
     * Zero-weight edges do not invalidate this proof.
     *
     * Non-negative is sufficient.
     *
     *
     * =====================================================================================
     * 21. IMPORTANT DIFFERENCES BETWEEN SHORTEST-PATH ALGORITHMS
     * =====================================================================================
     *
     * +----------------------+----------------------+-------------------------------+
     * | Algorithm            | Edge Weight Support  | Main Use                      |
     * +----------------------+----------------------+-------------------------------+
     * | BFS                  | Equal edge costs     | Unweighted shortest paths     |
     * | 0-1 BFS               | Only 0 and 1         | Binary-weight shortest paths  |
     * | Dial's Algorithm     | Small integer >= 0  | Bounded integer weights       |
     * | Dijkstra             | Non-negative        | Single-source shortest paths  |
     * | Bellman-Ford          | Negative allowed    | Negative-weight graphs        |
     * | Floyd-Warshall        | Negative allowed    | All-pairs shortest paths       |
     * +----------------------+----------------------+-------------------------------+
     *
     * ADDITIONAL PATTERNS:
     *
     * DAG SHORTEST PATH:
     *
     *      If the directed graph is guaranteed to be a DAG,
     *      topological sorting followed by edge relaxation
     *      solves shortest paths in O(V + E).
     *
     *      This problem does not guarantee that the graph is acyclic.
     *
     * SPFA:
     *
     *      Queue-based variant of Bellman-Ford.
     *
     *      Can be fast on some inputs, but has O(V*E) worst-case
     *      behavior and is not a preferable choice here.
     *
     * A*:
     *
     *      Mainly useful for a source-to-specific-target query
     *      when there is a suitable admissible heuristic.
     *
     *      Here we need shortest distances to ALL nodes, so
     *      ordinary Dijkstra is more suitable.
     *
     *
     * =====================================================================================
     * 22. WHEN TO USE WHICH DIJKSTRA VARIANT?
     * =====================================================================================
     *
     * +-----------------------------+-----------------------------------------------+
     * | Variant                     | When to use                                  |
     * +-----------------------------+-----------------------------------------------+
     * | Adjacency List + PQ         | General sparse or moderately dense graphs   |
     * | Adjacency Matrix + Scan     | Small or dense graphs                        |
     * | Early Termination           | Stop when all nodes are finalized            |
     * | Dial's Algorithm            | Small non-negative integer weights           |
     * | Indexed Priority Queue      | When decrease-key is available               |
     * | TreeSet-based Dijkstra      | Ordered-set alternative to a binary heap     |
     * +-----------------------------+-----------------------------------------------+
     *
     *
     * JAVA PRIORITYQUEUE BEST PRACTICES:
     *
     *      Use:
     *
     *          Comparator.comparingLong(NodeDistance::distance)
     *
     *      Avoid:
     *
     *          (a, b) -> (int) (a.distance() - b.distance())
     *
     *      because subtraction followed by narrowing can overflow.
     *
     *      Use immutable records for heap entries.
     *
     *      Do not mutate an object's priority while it is in the heap.
     *
     *      Use lazy insertion and stale-entry checks when using
     *      Java's standard PriorityQueue.
     *
     *
     * =====================================================================================
     * 23. HOW TO DERIVE THE SOLUTION IN AN INTERVIEW
     * =====================================================================================
     *
     * STEP 1: IDENTIFY THE GRAPH.
     *
     *      Nodes are vertices.
     *      Transmission routes are directed edges.
     *      Transmission times are edge weights.
     *
     *
     * STEP 2: IDENTIFY THE QUERY.
     *
     *      We need shortest distances from one source to every node.
     *
     *
     * STEP 3: CHECK EDGE WEIGHTS.
     *
     *      0 <= weight <= 100.
     *
     *      All weights are non-negative.
     *
     *
     * STEP 4: SELECT THE ALGORITHM.
     *
     *      Single source + non-negative weights = Dijkstra.
     *
     *
     * STEP 5: CHOOSE THE GRAPH REPRESENTATION.
     *
     *      Adjacency list is the standard choice.
     *
     *
     * STEP 6: EXPLAIN THE PRIORITY QUEUE.
     *
     *      Always process the node with the smallest tentative distance.
     *
     *
     * STEP 7: EXPLAIN RELAXATION.
     *
     *      candidate = distance[current] + edge.weight
     *
     *      Update only when candidate is smaller.
     *
     *
     * STEP 8: EXPLAIN STALE ENTRIES.
     *
     *      Java PriorityQueue does not have decrease-key.
     *
     *      Insert improved candidates.
     *
     *      Ignore outdated entries when polling.
     *
     *
     * STEP 9: EXPLAIN THE FINAL ANSWER.
     *
     *      If any distance is INF, return -1.
     *
     *      Otherwise return the maximum shortest distance.
     *
     *
     * STEP 10: STATE COMPLEXITY.
     *
     *      Time:
     *
     *          O((V + E) log V)
     *
     *      Space:
     *
     *          O(V + E)
     *
     *
     * =====================================================================================
     * 24. FINAL INTERVIEW TAKEAWAY
     * =====================================================================================
     *
     * Network Delay Time is a classic Dijkstra problem.
     *
     * Learn the following recognition pattern:
     *
     *      One source
     *          +
     *      Shortest distance to every node
     *          +
     *      Non-negative edge weights
     *          |
     *          v
     *       DIJKSTRA
     *
     *
     * MOST IMPORTANT CONCEPTS TO MASTER:
     *
     *      1. Directed weighted adjacency list.
     *      2. Distance array initialized with INF.
     *      3. Min-heap to select the next node.
     *      4. Edge relaxation.
     *      5. Lazy insertion in Java PriorityQueue.
     *      6. Stale heap entry detection.
     *      7. Handling zero-weight edges.
     *      8. Unreachable node detection.
     *      9. Maximum of all shortest distances.
     *
     *
     * RECOMMENDED FINAL SOLUTION:
     *
     *      Dijkstra + Adjacency List + PriorityQueue
     *
     *      Time:  O((V + E) log V)
     *
     *      Space: O(V + E)
     *
     * ADVANCED ALGORITHMS TO KNOW:
     *
     *      Bellman-Ford:
     *          Negative-weight shortest paths.
     *
     *      Floyd-Warshall:
     *          All-pairs shortest paths.
     *
     *      Dial's Algorithm:
     *          Small bounded non-negative integer weights.
     *
     *      0-1 BFS:
     *          Edge weights restricted to 0 and 1.
     *
     * =====================================================================================
     */
}
