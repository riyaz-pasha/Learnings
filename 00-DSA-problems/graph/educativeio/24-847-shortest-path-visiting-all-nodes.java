/**
 * ============================================================================
 * SHORTEST PATH VISITING ALL NODES - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: What is the maximum number of nodes in the graph?
 *    -> Why: This is the most critical question. A constraint of N <= 12 screams NP-Hard / Bitmask DP or BFS. If N were 100, we'd need an approximation algorithm like Christofides, as finding an exact shortest path covering all nodes (TSP variant) is impossible in polynomial time.
 * Q: Are the edges weighted?
 *    -> Why: Determines whether we can use a standard Queue (unweighted BFS) or must use a PriorityQueue (Dijkstra's). (Rule: Unweighted).
 * Q: Is revisiting nodes strictly required?
 *    -> Why: If the graph is a star graph (center node connected to all others), we MUST revisit the center node to reach every leaf.
 * Q: Can the start and end nodes be any node?
 *    -> Why: Dictates our initialization. We must evaluate paths starting from *every* node simultaneously to find the global minimum.
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need to find the shortest path that touches every node. Unlike standard shortest 
 * path problems, we are allowed (and often required) to revisit nodes. The binding constraint is avoiding 
 * infinite loops while allowing necessary backtracking. A standard `visited` array fails because marking a 
 * node as visited permanently blocks us from passing through it again to reach an unvisited part of the graph.
 *
 * Approach 1: Depth-First Search (DFS) / Backtracking (Brute Force)
 * - What I'd naturally try: Start from node 0. Recurse to all neighbors. Keep a `Set` of visited nodes. 
 *   If the Set size == N, record the path length. To allow revisiting, I'd allow the DFS to step onto already 
 *   visited nodes, perhaps capping the max path length to prevent infinite recursion. Repeat for all starting nodes.
 * - Why it works: It exhaustively tries every possible walk through the graph.
 * - Why it's too slow: Allowing revisits causes an exponential explosion in valid paths. The graph traversal 
 *   turns into an infinite random walk. Even with aggressive bounding, it explores massively redundant paths.
 * - Time Complexity: O(N!) or worse — because the branching factor remains near O(V) at every step, and path 
 *   lengths can exceed N.
 * - Space Complexity: O(N^2) — because the recursion stack can grow as deep as the maximum path length allowed.
 *
 * Approach 2: Floyd-Warshall + Traveling Salesperson DP (Alternative)
 * - What work is being repeated: Stepping through nodes just to travel between two unvisited nodes.
 * - What property removes the bottleneck: We can precompute the shortest distances between ALL pairs of nodes 
 *   using Floyd-Warshall. Then, the problem reduces to the classic Traveling Salesperson Problem (TSP) with 
 *   revisits allowed, solvable via Bitmask DP.
 * - Time Complexity: O(N^3 + N^2 * 2^N) — O(N^3) for Floyd-Warshall, then O(N^2 * 2^N) to process every state 
 *   (current_node, visited_mask) and attempt a transition to every other unvisited node.
 * - Space Complexity: O(N * 2^N) — For the DP memoization table `dp[node][mask]`.
 * - Why we keep looking: While perfectly valid, doing an all-pairs shortest path precomputation is overkill 
 *   when the edge weights are all exactly 1. We can merge the pathfinding and state-tracking into a single step.
 *
 * Approach 3: State-Space BFS with Bitmask (The Optimum)
 * - What property improves the bottleneck further: Since edge weights are 1, a level-by-level BFS is guaranteed 
 *   to find the shortest path first. To solve the infinite loop problem, we redefine our "visited" definition. 
 *   We don't care if we've visited Node 2 before. We care if we've visited Node 2 *with the exact same set of 
 *   previously visited nodes*. 
 * - What I'd try: Represent the set of visited nodes as an integer bitmask. The state becomes a tuple: 
 *   `(currentNode, visitedMask)`. We use a Queue to run a Multi-Source BFS, starting simultaneously from 
 *   all N nodes. If we reach a state we've seen before, we prune it. The moment any state reaches a mask 
 *   of all 1s, we return the steps taken!
 * - Time Complexity: O(N^2 * 2^N) — There are N * 2^N possible unique states. From each state, we can transition 
 *   to at most N neighbors, leading to our upper bound of operations. For N=12, 12^2 * 4096 ≈ 589,000 ops, well 
 *   within time limits.
 * - Space Complexity: O(N * 2^N) — For the `boolean[][] visited` array tracking which (node, mask) states 
 *   have been queued, and the Queue itself which can hold up to that many elements.
 * - Decision: Approach 3 is what I'd write in an interview. It's the cleanest and most direct application 
 *   of graph theory adapted to small N constraints.
 *
 *
 * 3. EDGE CASES
 * ------------------------------------------------
 * - N = 1 (Single Node Graph): We start at node 0 and have already visited all nodes. Returns 0 steps.
 * - The Star Graph: Center node connected to leaves. e.g. [[1,2,3], [0], [0], [0]].
 *   The BFS will smoothly travel 1 -> 0 -> 2 -> 0 -> 3. The state masks change every time we hit 0!
 * - The Line Graph: 0-1-2-3-4. BFS starts everywhere, but the branch starting at 0 or 4 will reach the 
 *   all-1s mask first.
 *
 *
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: "Bitmasks as Visited Sets"
 * When N <= 12, an integer (which has 32 bits) can easily represent the presence or absence of each node 
 * in our journey. 
 * Node 0 visited -> 0001 (Decimal 1)
 * Node 2 visited -> 0100 (Decimal 4)
 * Nodes 0 and 2 visited -> 0101 (Decimal 5)
 * A state `(Node 2, Mask 5)` is fundamentally different from `(Node 2, Mask 7)`.
 *
 * ASCII Diagram (The Multi-Source BFS Advantage):
 *   1 --- 0 --- 2
 * 
 * If we start BFS *only* at 0: 0 -> 1 -> 0 -> 2. (Steps: 3)
 * If we start BFS simultaneously everywhere, the branch starting at 1: 1 -> 0 -> 2. (Steps: 2)
 * The multi-source BFS evaluates the 1-start branch and finds the target mask one level earlier!
 *
 * Dry Run:
 * Graph: 0-1-2. Target mask: 111 (Binary) = 7.
 * Initial Queue:
 * [(Node:0, Mask:001), (Node:1, Mask:010), (Node:2, Mask:100)] (All distance 0)
 * 
 * Level 1 (Distance 1):
 * - Pop (0, 001): Neigh = [1]. New Mask = 001 | 010 = 011. Push (1, 011).
 * - Pop (1, 010): Neigh = [0,2]. New Masks = 011 and 110. Push (0, 011), (2, 110).
 * - Pop (2, 100): Neigh = [1]. New Mask = 100 | 010 = 110. Push (1, 110).
 * Queue: [(1, 011), (0, 011), (2, 110), (1, 110)]
 * 
 * Level 2 (Distance 2):
 * - Pop (1, 011): Neigh = [0,2].
 *   - Visit 0 -> Mask = 011 | 001 = 011. (State (0, 011) already visited!). Skip.
 *   - Visit 2 -> Mask = 011 | 100 = 111 (7). TARGET REACHED! Return distance 2.
 *
 * Pitfalls:
 * - Forgetting to use the bitwise OR `|` operator correctly to add a node to a mask: `mask | (1 << nextNode)`.
 * - Using a 1D `visited` array. If you mark `visited[node] = true`, you destroy the ability to revisit it. 
 *   You MUST use `visited[node][mask] = true`.
 * 
 * Pattern Recognition: 
 * - When you see: "Visit all nodes", "Shortest path", and "N <= 15".
 * - Think: BFS with Bitmask State.
 * - Transfers to: "Shortest Path to Get All Keys" (Where the mask represents keys collected).
 * 
 * Interview Script:
 * "Since we want the shortest path and edges are unweighted, I'll use BFS. However, because we are allowed to 
 * revisit nodes, a standard visited array would trap us. Since N is very small (max 12), I can represent the 
 * set of visited nodes as a bitmask. I'll expand the BFS state to be `(currentNode, visitedMask)`. 
 * To ensure I find the absolute shortest path, I'll initialize the queue with all N nodes, creating a 
 * multi-source BFS. The first path to reach a mask of `(1 << n) - 1` gives us the minimum steps. 
 * This runs in O(N^2 * 2^N) time and O(N * 2^N) space."
 *
 *
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if the edges had weights?
 *  -> We cannot use a simple FIFO Queue because paths with more nodes might actually have a smaller total weight. 
 *     We would replace the Queue with a PriorityQueue (Dijkstra's Algorithm). The state remains `(node, mask)`, 
 *     but we sort by total distance.
 * 
 * F2: What if N is 100?
 *  -> The exact solution becomes computationally impossible (NP-Hard Traveling Salesperson variant). 
 *     We would have to use approximation algorithms (like Minimum Spanning Tree heuristics or Christofides) 
 *     or heuristic search (Simulated Annealing, Genetic Algorithms) to find a "good enough" path.
 * 
 * F3: What if we are required to START at node 0?
 *  -> The algorithm remains exactly the same, but our initialization step changes. Instead of looping through 
 *     all nodes and adding them to the queue, we ONLY add `(0, 1 << 0, 0)` to the queue initially.
 */

import java.util.LinkedList;
import java.util.Queue;

public class ShortestPathVisitingAllNodes {

    // Using a record to tightly package our BFS state.
    // node: The current node we are standing on.
    // mask: A bitmask representing all the nodes we have stepped on so far.
    // dist: The number of edges we've traversed to get here.
    record State(int node, int mask, int dist) {}

    /**
     * OPTIMAL APPROACH: State-Space BFS with Bitmask
     * Time Complexity: O(N^2 * 2^N)
     * Space Complexity: O(N * 2^N)
     */
    public int shortestPathLength(int[][] graph) {
        int n = graph.length;
        
        // Edge Case: If there's only 1 node, we're already done!
        if (n == 1) {
            return 0;
        }

        // targetMask represents a state where every node from 0 to N-1 has been visited.
        // e.g., for N=3, targetMask is (1 << 3) - 1 = 8 - 1 = 7 (Binary 111).
        int targetMask = (1 << n) - 1;

        // visited[node][mask] ensures we never process the exact same scenario twice.
        // For example, visited[2][5] means: "We are currently standing on node 2, and our 
        // history of visited nodes is {0, 2} (because 5 in binary is 101)".
        boolean[][] visited = new boolean[n][1 << n];
        
        Queue<State> queue = new LinkedList<>();

        // Multi-Source Initialization:
        // We don't know which node is the optimal starting point. 
        // So, we start from ALL of them simultaneously!
        for (int i = 0; i < n; i++) {
            // The initial mask has exactly the i-th bit set to 1.
            int initialMask = 1 << i;
            queue.offer(new State(i, initialMask, 0));
            visited[i][initialMask] = true;
        }

        // Standard BFS
        while (!queue.isEmpty()) {
            State curr = queue.poll();

            // Check all neighbors of the current node
            for (int nextNode : graph[curr.node()]) {
                
                // Calculate what the bitmask will look like after stepping onto 'nextNode'.
                // The bitwise OR (|) safely turns the bit to 1 whether it was previously 0 or 1.
                int nextMask = curr.mask() | (1 << nextNode);

                // If this step causes us to have visited all nodes, we are completely done.
                // Because BFS evaluates level-by-level, this is guaranteed to be the shortest path.
                if (nextMask == targetMask) {
                    return curr.dist() + 1;
                }

                // If we've never been in this exact (node, mask) state before, queue it up.
                if (!visited[nextNode][nextMask]) {
                    visited[nextNode][nextMask] = true;
                    queue.offer(new State(nextNode, nextMask, curr.dist() + 1));
                }
            }
        }

        // Fallback (Should never be reached if graph is connected)
        return -1;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        ShortestPathVisitingAllNodes solver = new ShortestPathVisitingAllNodes();

        System.out.println("--- Testing Shortest Path Visiting All Nodes ---");

        // Test Case 1: Standard Graph
        // Graph structure: 0-1, 0-2, 0-3
        // Optimal Path: 1 -> 0 -> 2 -> 0 -> 3 (Length 4)
        int[][] graph1 = {{1, 2, 3}, {0}, {0}, {0}};
        System.out.println("Test Case 1 (Expected 4): " + solver.shortestPathLength(graph1));

        // Test Case 2: Ring with a tail
        // 0-1-2-3-4-0 (Ring), 0-5 (Tail)
        // Optimal starts at 5, goes to 0, then wraps around the ring.
        int[][] graph2 = {{1, 2, 5}, {0, 2}, {0, 1, 3}, {2, 4}, {3, 0}, {0}};
        // Wait, looking closely at graph2 provided in standard leetcode examples:
        // graph = [[1],[0,2,4],[1,3,4],[2],[1,2]]
        int[][] leetcodeGraph2 = {{1}, {0,2,4}, {1,3,4}, {2}, {1,2}};
        // Optimal path: 0 -> 1 -> 4 -> 2 -> 3 (Length 4)
        System.out.println("Test Case 2 (Expected 4): " + solver.shortestPathLength(leetcodeGraph2));

        // Test Case 3: N = 1 (Single Node)
        int[][] graph3 = {{}};
        System.out.println("Test Case 3 (Expected 0): " + solver.shortestPathLength(graph3));

        // Test Case 4: The Line Graph
        // 0 - 1 - 2
        // Optimal: 0 -> 1 -> 2 (or reverse). Length 2.
        int[][] graph4 = {{1}, {0, 2}, {1}};
        System.out.println("Test Case 4 (Expected 2): " + solver.shortestPathLength(graph4));
    }
}
















































/*
 * LeetCode 847 - Shortest Path Visiting All Nodes
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given an UNDIRECTED, CONNECTED graph containing n nodes:
 *
 *     0, 1, 2, ..., n - 1
 *
 * The graph is represented using an adjacency list:
 *
 *     graph[i] = All nodes directly connected to node i.
 *
 * We need to find the length of the shortest path that visits EVERY node.
 *
 * Important:
 *
 *     - We can start at ANY node.
 *     - We can end at ANY node.
 *     - We can revisit nodes.
 *     - We can reuse edges.
 *
 * Return the minimum number of edges traversed.
 *
 *
 * Constraints:
 *
 *     1 <= n <= 12
 *     0 <= graph[i].length < n
 *     Graph is undirected.
 *     Graph is connected.
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * Consider Example 1:
 *
 *     graph = [
 *         [1, 2, 3],
 *         [0],
 *         [0],
 *         [0]
 *     ]
 *
 * Graph:
 *
 *              1
 *              |
 *              |
 *          2---0---3
 *
 * We need to visit all four nodes.
 *
 * One possible path:
 *
 *     1 -> 0 -> 2 -> 0 -> 3
 *
 * Visited nodes:
 *
 *     1, 0, 2, 3
 *
 * Number of edges traversed:
 *
 *     4
 *
 * Answer = 4.
 *
 * Notice that we visited node 0 twice.
 *
 * This is allowed.
 *
 *
 * Example 2:
 *
 *     graph = [
 *         [1],
 *         [0, 2, 4],
 *         [1, 3, 4],
 *         [2],
 *         [1, 2]
 *     ]
 *
 * One possible shortest path:
 *
 *     0 -> 1 -> 4 -> 2 -> 3
 *
 * We visit all five nodes.
 *
 * Number of edges:
 *
 *     4
 *
 * Answer = 4.
 *
 *
 * ========================================================================
 * 2. THE MOST IMPORTANT OBSERVATION
 * ========================================================================
 *
 * This is NOT an ordinary shortest-path problem.
 *
 * In an ordinary shortest-path problem, we only care about:
 *
 *     currentNode
 *
 * For example:
 *
 *     Find the shortest path from node 0 to node 5.
 *
 * We only need to know where we currently are.
 *
 * But in this problem, we must also know:
 *
 *     Which nodes have already been visited?
 *
 * Consider:
 *
 *     0 ---- 1
 *     |      |
 *     |      |
 *     3 ---- 2
 *
 * Suppose we reach node 2 in two different ways.
 *
 * Path A:
 *
 *     0 -> 1 -> 2
 *
 * Visited:
 *
 *     {0, 1, 2}
 *
 * Path B:
 *
 *     3 -> 2
 *
 * Visited:
 *
 *     {2, 3}
 *
 * Both paths end at node 2.
 *
 * However, they are NOT equivalent.
 *
 * From Path A, the only unvisited node is 3.
 *
 * From Path B, the unvisited nodes are 0 and 1.
 *
 * Therefore:
 *
 *     currentNode alone is NOT sufficient to represent a state.
 *
 * We need:
 *
 *     (currentNode, visitedNodes)
 *
 * This is the central idea behind the solution.
 *
 *
 * ========================================================================
 * 3. STATE MODELING - NODE + BITMASK
 * ========================================================================
 *
 * We need to represent:
 *
 *     1. Current node.
 *
 *     2. Set of nodes already visited.
 *
 * Since:
 *
 *     n <= 12
 *
 * We can represent the visited set using an INTEGER BITMASK.
 *
 * Each bit represents whether a particular node has been visited.
 *
 *
 * ------------------------------------------------------------------------
 * HOW DOES BITMASKING WORK?
 * ------------------------------------------------------------------------
 *
 * Suppose:
 *
 *     n = 4
 *
 * We have four nodes:
 *
 *     0, 1, 2, 3
 *
 * Their corresponding bits:
 *
 *     Node 3   Node 2   Node 1   Node 0
 *
 *       0        0        0        0
 *
 * If we visit node 0:
 *
 *       0        0        0        1
 *
 * Binary:
 *
 *       0001
 *
 * If we visit nodes 0 and 2:
 *
 *       0        1        0        1
 *
 * Binary:
 *
 *       0101
 *
 * If we visit nodes 0, 1, and 2:
 *
 *       0        1        1        1
 *
 * Binary:
 *
 *       0111
 *
 *
 * ------------------------------------------------------------------------
 * HOW TO CHECK WHETHER A NODE IS VISITED?
 * ------------------------------------------------------------------------
 *
 * We use:
 *
 *     (mask & (1 << node)) != 0
 *
 * Explanation:
 *
 *     1 << node
 *
 * Creates a bitmask containing only the bit corresponding to node.
 *
 * Example:
 *
 *     node = 2
 *
 *     1 << 2 = 0100
 *
 * Suppose:
 *
 *     mask = 0111
 *
 * Then:
 *
 *     0111
 *   & 0100
 *   -------
 *     0100
 *
 * Result is non-zero.
 *
 * Therefore, node 2 has already been visited.
 *
 *
 * ------------------------------------------------------------------------
 * HOW TO MARK A NODE AS VISITED?
 * ------------------------------------------------------------------------
 *
 * Use bitwise OR:
 *
 *     newMask = mask | (1 << node)
 *
 * Example:
 *
 *     mask = 0011
 *
 *     We want to visit node 2:
 *
 *     1 << 2 = 0100
 *
 *     0011
 *   | 0100
 *   -------
 *     0111
 *
 * Now nodes 0, 1, and 2 are marked as visited.
 *
 *
 * ------------------------------------------------------------------------
 * HOW TO CHECK WHETHER ALL NODES ARE VISITED?
 * ------------------------------------------------------------------------
 *
 * We need a mask containing all n bits set to 1.
 *
 * Formula:
 *
 *     fullMask = (1 << n) - 1
 *
 * Example:
 *
 *     n = 4
 *
 *     1 << 4 = 10000
 *
 *     10000 - 1 = 01111
 *
 * Therefore:
 *
 *     fullMask = 1111
 *
 * When:
 *
 *     mask == fullMask
 *
 * all nodes have been visited.
 *
 *
 * ========================================================================
 * 4. THE COMPLETE STATE
 * ========================================================================
 *
 * Now our state becomes:
 *
 *     (currentNode, visitedMask)
 *
 * Example:
 *
 *     currentNode = 2
 *
 *     visitedMask = 0111
 *
 * This means:
 *
 *     We are currently at node 2.
 *
 *     Nodes 0, 1, and 2 have been visited.
 *
 *     Node 3 has not been visited.
 *
 *
 * HOW MANY POSSIBLE STATES ARE THERE?
 *
 * There are:
 *
 *     n possible current nodes.
 *
 * For each current node:
 *
 *     2^n possible visited masks.
 *
 * Therefore:
 *
 *     Total states = n * 2^n
 *
 * Given n <= 12:
 *
 *     12 * 2^12
 *
 *     = 12 * 4096
 *
 *     = 49,152 states.
 *
 * This is small enough for BFS.
 *
 *
 * ========================================================================
 * 5. APPROACH 1: MULTI-SOURCE BFS + BITMASK - RECOMMENDED
 * ========================================================================
 *
 * CORE IDEA:
 *
 * Run BFS over the expanded state space:
 *
 *     State = (currentNode, visitedMask)
 *
 * We need to find the minimum number of edges required to reach:
 *
 *     (anyNode, fullMask)
 *
 * Since every graph edge has equal weight 1, ordinary BFS is sufficient
 * on this expanded state graph.
 *
 *
 * ------------------------------------------------------------------------
 * WHY MULTI-SOURCE BFS?
 * ------------------------------------------------------------------------
 *
 * The problem allows us to start at ANY node.
 *
 * Therefore, we should start BFS from every node simultaneously.
 *
 * For every node i:
 *
 *     Initial state:
 *
 *         currentNode = i
 *
 *         visitedMask = 1 << i
 *
 * All initial states have distance 0.
 *
 * Example:
 *
 *     n = 4
 *
 * Initial states:
 *
 *     (0, 0001)
 *     (1, 0010)
 *     (2, 0100)
 *     (3, 1000)
 *
 * These are all inserted into the same BFS queue.
 *
 * Why?
 *
 * Because starting at any node costs zero edges.
 *
 * Multi-source BFS explores every possible starting point without
 * needing to run a separate BFS from each starting node.
 *
 *
 * ------------------------------------------------------------------------
 * BFS TRANSITION
 * ------------------------------------------------------------------------
 *
 * Suppose the current state is:
 *
 *     (currentNode, visitedMask)
 *
 * We can move to any neighbor of currentNode.
 *
 * For every neighbor:
 *
 *     nextNode = neighbor
 *
 *     nextMask = visitedMask | (1 << nextNode)
 *
 * The transition becomes:
 *
 *     (currentNode, visitedMask)
 *
 *             |
 *             | Move to neighbor
 *             |
 *             v
 *
 *     (nextNode, nextMask)
 *
 * Every move costs exactly 1.
 *
 *
 * ------------------------------------------------------------------------
 * WHEN DO WE FINISH?
 * ------------------------------------------------------------------------
 *
 * We finish when:
 *
 *     nextMask == fullMask
 *
 * This means we have visited every node.
 *
 * Since BFS explores states level by level, the first time we reach
 * a state whose mask equals fullMask, we have found the shortest path.
 *
 *
 * ------------------------------------------------------------------------
 * WHY DO WE NEED A VISITED ARRAY?
 * ------------------------------------------------------------------------
 *
 * We need to prevent processing the same state repeatedly.
 *
 * Use:
 *
 *     boolean[][] visited = new boolean[n][1 << n];
 *
 * Meaning:
 *
 *     visited[node][mask]
 *
 * is true if we have already discovered the state:
 *
 *     (node, mask)
 *
 * IMPORTANT:
 *
 * We must track visited states, NOT just visited nodes.
 *
 * A node can be visited multiple times with different masks.
 *
 * Example:
 *
 *     (2, 0011)
 *     (2, 0111)
 *
 * These are two different states.
 *
 * Both must be allowed.
 *
 *
 * ------------------------------------------------------------------------
 * DRY RUN - EXAMPLE 1
 * ------------------------------------------------------------------------
 *
 * Input:
 *
 *     graph = [
 *         [1, 2, 3],
 *         [0],
 *         [0],
 *         [0]
 *     ]
 *
 *     n = 4
 *
 *     fullMask = (1 << 4) - 1
 *
 *              = 1111
 *
 *
 * INITIALIZATION:
 *
 * Queue:
 *
 *     (0, 0001)
 *     (1, 0010)
 *     (2, 0100)
 *     (3, 1000)
 *
 * BFS distance = 0
 *
 * All starting states are at distance zero.
 *
 *
 * LEVEL 0:
 *
 * Process:
 *
 *     (0, 0001)
 *
 * Neighbors of node 0:
 *
 *     1, 2, 3
 *
 * Transitions:
 *
 *     (0, 0001) -> (1, 0011)
 *
 *     (0, 0001) -> (2, 0101)
 *
 *     (0, 0001) -> (3, 1001)
 *
 *
 * Process:
 *
 *     (1, 0010)
 *
 * Neighbor:
 *
 *     0
 *
 * Transition:
 *
 *     (1, 0010) -> (0, 0011)
 *
 *
 * Process:
 *
 *     (2, 0100)
 *
 * Neighbor:
 *
 *     0
 *
 * Transition:
 *
 *     (2, 0100) -> (0, 0101)
 *
 *
 * Process:
 *
 *     (3, 1000)
 *
 * Neighbor:
 *
 *     0
 *
 * Transition:
 *
 *     (3, 1000) -> (0, 1001)
 *
 *
 * All newly discovered states belong to LEVEL 1.
 *
 *
 * LEVEL 1:
 *
 * One possible state:
 *
 *     (1, 0011)
 *
 * We are at node 1.
 *
 * Visited:
 *
 *     {0, 1}
 *
 * Node 1 has neighbor 0.
 *
 * Transition:
 *
 *     (1, 0011) -> (0, 0011)
 *
 * However:
 *
 *     (0, 0011)
 *
 * was already discovered from another initial state.
 *
 * So we skip the duplicate state.
 *
 *
 * Process:
 *
 *     (2, 0101)
 *
 * We are at node 2.
 *
 * Visited:
 *
 *     {0, 2}
 *
 * Move to node 0:
 *
 *     (2, 0101) -> (0, 0101)
 *
 * This state was already discovered.
 *
 *
 * Process:
 *
 *     (3, 1001)
 *
 * We are at node 3.
 *
 * Visited:
 *
 *     {0, 3}
 *
 * Move to node 0:
 *
 *     (3, 1001) -> (0, 1001)
 *
 * Already discovered.
 *
 *
 * LEVEL 2:
 *
 * Consider:
 *
 *     (0, 0011)
 *
 * We are at node 0.
 *
 * Visited:
 *
 *     {0, 1}
 *
 * Move to node 2:
 *
 *     nextMask = 0011 | 0100
 *
 *              = 0111
 *
 * New state:
 *
 *     (2, 0111)
 *
 * Move to node 3:
 *
 *     nextMask = 0011 | 1000
 *
 *              = 1011
 *
 * New state:
 *
 *     (3, 1011)
 *
 *
 * Continue BFS.
 *
 * Eventually, we reach:
 *
 *     Path:
 *
 *         1 -> 0 -> 2 -> 0 -> 3
 *
 *     Visited:
 *
 *         {0, 1, 2, 3}
 *
 *     Mask:
 *
 *         1111
 *
 *     Number of edges:
 *
 *         4
 *
 * Answer = 4.
 *
 *
 * ========================================================================
 * 6. WHY DOES BFS GUARANTEE THE SHORTEST ANSWER?
 * ========================================================================
 *
 * We have transformed the original problem into a new unweighted graph.
 *
 * Original graph:
 *
 *     Nodes = Original graph nodes.
 *
 * Expanded graph:
 *
 *     Nodes = (currentNode, visitedMask) states.
 *
 * Every transition in the expanded graph represents traversing exactly
 * one original edge.
 *
 * Therefore:
 *
 *     Every expanded-graph edge has weight 1.
 *
 * BFS finds the shortest path in an unweighted graph.
 *
 * The initial states represent all possible starting nodes.
 *
 * The destination condition is:
 *
 *     visitedMask == fullMask
 *
 * Therefore, the first destination state reached by BFS has the minimum
 * number of original edges required to visit all nodes.
 *
 *
 * ========================================================================
 * 7. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     V = n
 *
 *     E = Number of edges in the original graph.
 *
 *     M = 2^n
 *
 *
 * NUMBER OF EXPANDED STATES:
 *
 *     V * M
 *
 *     = n * 2^n
 *
 *
 * EACH STATE:
 *
 * We process its adjacent original graph nodes.
 *
 * Therefore, the total number of transitions across all states is:
 *
 *     O(2^n * E)
 *
 * This is because every original edge can be considered for each
 * relevant visited mask.
 *
 *
 * TIME COMPLEXITY:
 *
 *     O(2^n * E)
 *
 * More explicitly, including state initialization:
 *
 *     O(n * 2^n + 2^n * E)
 *
 * Commonly expressed as:
 *
 *     O(2^n * (n + E))
 *
 *
 * SPACE COMPLEXITY:
 *
 * visited[node][mask]:
 *
 *     O(n * 2^n)
 *
 * Queue:
 *
 *     O(n * 2^n)
 *
 * Total:
 *
 *     O(n * 2^n)
 *
 *
 * MAXIMUM CONSTRAINT:
 *
 *     n = 12
 *
 *     Number of states:
 *
 *         12 * 4096 = 49,152
 *
 * This is very manageable.
 *
 *
 * ========================================================================
 * 8. APPROACH 2: BITMASK DP + ALL-PAIRS SHORTEST PATHS
 * ========================================================================
 *
 * This is an alternative solution using Dynamic Programming.
 *
 * It is useful because it connects this problem with:
 *
 *     - Bitmask DP.
 *     - Traveling Salesperson Problem (TSP).
 *     - Shortest path metric closure.
 *     - Held-Karp DP.
 *
 *
 * CORE IDEA:
 *
 * Instead of performing BFS directly over (node, mask), we first
 * calculate the shortest distance between every pair of nodes.
 *
 * Then we use bitmask DP to determine the minimum cost of visiting
 * every node in some order.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: CALCULATE ALL-PAIRS SHORTEST DISTANCES
 * ------------------------------------------------------------------------
 *
 * We need:
 *
 *     dist[u][v]
 *
 * This represents the shortest number of edges required to travel
 * from node u to node v.
 *
 * Since the graph is unweighted:
 *
 *     We can run BFS from every node.
 *
 * Complexity:
 *
 *     O(n * (n + E))
 *
 * Because n <= 12, this is small.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: DEFINE BITMASK DP
 * ------------------------------------------------------------------------
 *
 * Define:
 *
 *     dp[mask][endNode]
 *
 * Meaning:
 *
 *     Minimum path length for a walk that visits every node represented
 *     in mask as a designated waypoint and finishes at endNode.
 *
 * The starting node can be ANY node.
 *
 * Important:
 *
 *     The mask represents the nodes we have explicitly included
 *     as waypoints in our DP ordering.
 *
 *     A shortest path between two waypoints might also pass through
 *     other nodes incidentally. That is allowed.
 *
 *
 * INITIALIZATION:
 *
 * We can start at any node.
 *
 * Starting at node i costs zero:
 *
 *     dp[1 << i][i] = 0
 *
 * All other states initially have infinity.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: TRANSITION
 * ------------------------------------------------------------------------
 *
 * Suppose:
 *
 *     dp[mask][u]
 *
 * is known.
 *
 * We want to visit another node v that is not yet in mask.
 *
 * We can travel from u to v using the shortest path between them.
 *
 * The added cost is:
 *
 *     dist[u][v]
 *
 * Therefore:
 *
 *     nextMask = mask | (1 << v)
 *
 *     dp[nextMask][v] =
 *         min(
 *             dp[nextMask][v],
 *             dp[mask][u] + dist[u][v]
 *         )
 *
 *
 * EXAMPLE:
 *
 * Suppose:
 *
 *     mask = 0011
 *
 * This represents nodes 0 and 1.
 *
 * Current endpoint:
 *
 *     u = 1
 *
 * We want to include node 2.
 *
 *     nextMask = 0011 | 0100
 *
 *              = 0111
 *
 * Transition:
 *
 *     dp[0111][2] =
 *         min(
 *             dp[0111][2],
 *             dp[0011][1] + dist[1][2]
 *         )
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: FINAL ANSWER
 * ------------------------------------------------------------------------
 *
 * We need every node to be included.
 *
 * Therefore:
 *
 *     fullMask = (1 << n) - 1
 *
 * We can finish at ANY node.
 *
 * So:
 *
 *     answer = min over all u:
 *
 *         dp[fullMask][u]
 *
 *
 * WHY DOES THIS WORK?
 *
 * Imagine any valid walk that visits all nodes.
 *
 * We can look at the order in which it first visits the different nodes.
 *
 * That gives us an ordering of all vertices.
 *
 * Between two consecutive newly visited vertices, the walk uses
 * some path between them.
 *
 * Replacing that segment with the shortest path between those two
 * vertices cannot increase the total length.
 *
 * Therefore, there is an optimal walk represented by some ordering
 * of all vertices and shortest-path distances between consecutive
 * vertices in that ordering.
 *
 * The DP considers all such waypoint orderings.
 *
 * It also allows the shortest paths between waypoints to pass through
 * other vertices, which is valid because revisiting nodes is allowed.
 *
 *
 * TIME COMPLEXITY:
 *
 * All-pairs shortest paths using BFS:
 *
 *     O(n * (n + E))
 *
 * Bitmask DP:
 *
 *     Number of masks = 2^n.
 *
 *     For each mask:
 *
 *         Iterate over possible endpoints: O(n).
 *
 *         Try every possible next node: O(n).
 *
 *     Total:
 *
 *         O(2^n * n^2)
 *
 * Overall:
 *
 *     O(n * (n + E) + 2^n * n^2)
 *
 *
 * SPACE COMPLEXITY:
 *
 * All-pairs distances:
 *
 *     O(n^2)
 *
 * DP:
 *
 *     O(2^n * n)
 *
 * Total:
 *
 *     O(2^n * n)
 *
 *
 * ========================================================================
 * 9. COMPARING BFS AND BITMASK DP
 * ========================================================================
 *
 * Approach                     Time Complexity
 * -----------------------------------------------------------
 * Multi-source BFS + mask      O(2^n * (n + E))
 *
 * All-pairs BFS + DP           O(n * (n + E) + 2^n * n^2)
 *
 *
 * Both are valid for n <= 12.
 *
 * RECOMMENDATION:
 *
 * Use multi-source BFS + bitmask for this problem.
 *
 * Why?
 *
 *     - The original graph is unweighted.
 *     - We need the shortest path.
 *     - Multi-source BFS naturally handles all possible starting nodes.
 *     - The expanded state directly represents everything needed.
 *     - There is no need to calculate all-pairs distances first.
 *
 * Learn the DP approach as a valuable alternative for bitmask DP
 * and TSP-style problems.
 *
 *
 * ========================================================================
 * 10. WHY NOT ORDINARY BFS?
 * ========================================================================
 *
 * Suppose we run BFS using only:
 *
 *     currentNode
 *
 * And mark:
 *
 *     visited[currentNode] = true
 *
 * This is incorrect.
 *
 * A node can be reached with different visited-node combinations.
 *
 * Example:
 *
 *     State A:
 *
 *         Current node = 2
 *         Visited = {0, 1, 2}
 *
 *     State B:
 *
 *         Current node = 2
 *         Visited = {2, 3}
 *
 * These two states have different future possibilities.
 *
 * Marking node 2 as globally visited would incorrectly discard
 * one of these states.
 *
 * The correct visited structure is:
 *
 *     visited[node][mask]
 *
 *
 * ========================================================================
 * 11. WHY NOT DFS?
 * ========================================================================
 *
 * A simple DFS that enumerates paths may explore an enormous number
 * of possible walks.
 *
 * The graph allows:
 *
 *     - Revisiting nodes.
 *     - Reusing edges.
 *     - Different possible starting nodes.
 *
 * Without memoization and state tracking, the number of paths can
 * become extremely large.
 *
 * We could use memoization over:
 *
 *     (currentNode, visitedMask)
 *
 * But the shortest-path objective is more naturally handled by BFS
 * because every edge has equal cost.
 *
 *
 * ========================================================================
 * 12. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: Only one node
 *
 *     graph = [[]]
 *
 *     n = 1
 *
 *     We start at node 0.
 *
 *     Every node has already been visited.
 *
 *     Answer = 0.
 *
 *
 * CASE 2: Two connected nodes
 *
 *     graph = [[1], [0]]
 *
 *     Path:
 *
 *         0 -> 1
 *
 *     Answer = 1.
 *
 *
 * CASE 3: A line graph
 *
 *     0 -- 1 -- 2 -- 3
 *
 *     Start at 0:
 *
 *         0 -> 1 -> 2 -> 3
 *
 *     Answer = 3.
 *
 *
 * CASE 4: A star graph
 *
 *              1
 *              |
 *         2----0----3
 *
 *     One optimal path:
 *
 *         1 -> 0 -> 2 -> 0 -> 3
 *
 *     Answer = 4.
 *
 *
 * CASE 5: A complete graph
 *
 *     Every node is connected to every other node.
 *
 *     We can visit all nodes without revisiting any node.
 *
 *     Answer = n - 1.
 *
 *
 * ========================================================================
 * 13. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a problem asks for:
 *
 *     Shortest path that visits ALL nodes
 *
 * Think about:
 *
 *     BFS + Bitmask.
 *
 * The most important question is:
 *
 *     "Is the current node enough to describe my state?"
 *
 * If the problem's future possibilities depend on which nodes
 * have already been visited, include that information in the state.
 *
 * Use:
 *
 *     State = (currentNode, visitedMask)
 *
 * Number of states:
 *
 *     O(n * 2^n)
 *
 * Multi-source initialization:
 *
 *     Start BFS from every node with its corresponding one-bit mask.
 *
 * Transition:
 *
 *     nextMask = mask | (1 << neighbor)
 *
 * Goal:
 *
 *     mask == (1 << n) - 1
 *
 * Since all edges have weight 1, BFS guarantees the shortest answer.
 */


import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;


class Solution {

    /*
     * A BFS state contains:
     *
     *     node:
     *         The current graph node.
     *
     *     visitedMask:
     *         Bitmask representing all nodes visited so far.
     *
     * Java record:
     *
     *     State(int node, int visitedMask)
     *
     * We do not store distance inside the state because we process
     * BFS level by level.
     */
    private record State(int node, int visitedMask) {
    }


    /*
     * =====================================================================
     * APPROACH 1: MULTI-SOURCE BFS + BITMASK
     * =====================================================================
     *
     * RECOMMENDED SOLUTION
     *
     * Time Complexity:
     *
     *     O(2^n * (n + E))
     *
     * Space Complexity:
     *
     *     O(n * 2^n)
     *
     * LeetCode method:
     *
     *     shortestPathLength(int[][] graph)
     */
    public int shortestPathLength(int[][] graph) {

        int n = graph.length;


        /*
         * ---------------------------------------------------------------
         * EDGE CASE: ONLY ONE NODE
         * ---------------------------------------------------------------
         *
         * We can start at any node.
         *
         * If there is only one node, it is already visited at the start.
         *
         * No edge needs to be traversed.
         */
        if (n == 1) {
            return 0;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: CALCULATE THE FULL VISITED MASK
         * ---------------------------------------------------------------
         *
         * There are n nodes:
         *
         *     0, 1, 2, ..., n - 1
         *
         * We need all n bits set to 1.
         *
         * Formula:
         *
         *     fullMask = (1 << n) - 1
         *
         * Example:
         *
         *     n = 4
         *
         *     1 << 4 = 10000
         *
         *     10000 - 1 = 01111
         *
         * Therefore:
         *
         *     fullMask = 1111
         */
        int fullMask = (1 << n) - 1;


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE VISITED STATES
         * ---------------------------------------------------------------
         *
         * visited[node][mask]:
         *
         * true means the state:
         *
         *     (node, mask)
         *
         * has already been discovered.
         *
         * IMPORTANT:
         *
         * We cannot use:
         *
         *     boolean[] visited = new boolean[n];
         *
         * That would track only whether a node was visited.
         *
         * We need to distinguish:
         *
         *     (node = 2, mask = 0011)
         *
         * from:
         *
         *     (node = 2, mask = 0111)
         *
         * These are different states.
         *
         * Dimensions:
         *
         *     n nodes
         *
         *     2^n possible masks
         */
        boolean[][] visited =
                new boolean[n][1 << n];


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE MULTI-SOURCE BFS
         * ---------------------------------------------------------------
         *
         * Since we can start at ANY node, every node is a valid
         * starting point.
         *
         * For every node i:
         *
         *     Current node = i
         *
         *     Visited mask = 1 << i
         *
         *     Distance = 0
         *
         * Add all such states to the same queue.
         */
        Queue<State> queue = new ArrayDeque<>();


        /*
         * Start a separate initial state for every graph node.
         */
        for (int node = 0; node < n; node++) {

            /*
             * Only this node has been visited initially.
             *
             * Example:
             *
             *     node = 2
             *
             *     1 << 2 = 0100
             */
            int initialMask = 1 << node;


            /*
             * Mark this state visited.
             *
             * We mark states when inserting them into the queue,
             * not when removing them.
             *
             * This prevents duplicate insertion.
             */
            visited[node][initialMask] = true;


            /*
             * All initial states have distance zero because we can
             * start at any node without traversing an edge.
             */
            queue.offer(
                    new State(node, initialMask)
            );
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: BFS LEVEL BY LEVEL
         * ---------------------------------------------------------------
         *
         * Each BFS level represents a fixed number of edges traversed.
         *
         * Initially:
         *
         *     All starting states have distance = 0.
         *
         * After one BFS level:
         *
         *     All states reachable using one edge.
         *
         * After two BFS levels:
         *
         *     All states reachable using two edges.
         *
         * And so on.
         */
        int steps = 0;


        while (!queue.isEmpty()) {

            /*
             * Capture the number of states currently in the queue.
             *
             * We process only these states in this iteration.
             *
             * States added during this iteration belong to the
             * next BFS level.
             */
            int levelSize = queue.size();


            /*
             * Process every state at the current BFS distance.
             */
            for (int i = 0; i < levelSize; i++) {

                /*
                 * Get the current state.
                 */
                State currentState = queue.poll();

                /*
                 * Extract the current node and visited mask.
                 */
                int currentNode = currentState.node();

                int currentMask = currentState.visitedMask();


                /*
                 * -------------------------------------------------------
                 * STEP 5: EXPLORE ALL NEIGHBORS
                 * -------------------------------------------------------
                 *
                 * From currentNode, we can move to every adjacent node.
                 */
                for (int neighbor : graph[currentNode]) {

                    /*
                     * Mark the neighbor as visited.
                     *
                     * Bitwise OR ensures that an already visited node
                     * remains marked as visited.
                     *
                     * Example:
                     *
                     *     currentMask = 0011
                     *
                     *     neighbor = 2
                     *
                     *     1 << neighbor = 0100
                     *
                     *     nextMask = 0011 | 0100
                     *
                     *              = 0111
                     */
                    int nextMask =
                            currentMask | (1 << neighbor);


                    /*
                     * ---------------------------------------------------
                     * STEP 6: CHECK THE GOAL CONDITION
                     * ---------------------------------------------------
                     *
                     * If every node has been visited:
                     *
                     *     nextMask == fullMask
                     *
                     * We have reached the goal.
                     *
                     * The next transition requires exactly one
                     * additional edge.
                     *
                     * Therefore, the answer is:
                     *
                     *     steps + 1
                     *
                     * Why +1?
                     *
                     * The current state is at distance 'steps'.
                     *
                     * Moving from currentNode to neighbor adds one edge.
                     *
                     * So the new distance is steps + 1.
                     *
                     * Because BFS processes states level by level,
                     * this is the shortest possible answer.
                     */
                    if (nextMask == fullMask) {

                        return steps + 1;
                    }


                    /*
                     * ---------------------------------------------------
                     * STEP 7: CHECK WHETHER THIS STATE WAS VISITED
                     * ---------------------------------------------------
                     *
                     * A state is completely identified by:
                     *
                     *     (neighbor, nextMask)
                     *
                     * We do not care whether neighbor itself has
                     * been visited before.
                     *
                     * We only care whether this exact combination
                     * of current node and visited mask has been visited.
                     */
                    if (visited[neighbor][nextMask]) {

                        /*
                         * This exact state has already been discovered.
                         *
                         * Processing it again cannot improve the result
                         * because BFS has already discovered it with
                         * the minimum number of edges.
                         */
                        continue;
                    }


                    /*
                     * ---------------------------------------------------
                     * STEP 8: MARK STATE AND ADD TO QUEUE
                     * ---------------------------------------------------
                     *
                     * Mark the state before enqueueing it.
                     *
                     * This prevents multiple paths from inserting
                     * the same state.
                     */
                    visited[neighbor][nextMask] = true;


                    /*
                     * Add the new state to the BFS queue.
                     *
                     * Its distance is steps + 1.
                     *
                     * We do not need to store that distance because
                     * the next BFS level represents it.
                     */
                    queue.offer(
                            new State(neighbor, nextMask)
                    );
                }
            }


            /*
             * We have finished processing the current BFS level.
             *
             * Every transition from this level traverses exactly
             * one additional edge.
             *
             * Therefore, increment steps.
             */
            steps++;
        }


        /*
         * The graph is guaranteed to be connected.
         *
         * Therefore, visiting all nodes is always possible.
         *
         * This return is included for completeness in case the
         * implementation is reused with a disconnected graph.
         */
        return -1;
    }


    /*
     * =====================================================================
     * APPROACH 2: BITMASK DP + ALL-PAIRS SHORTEST PATHS
     * =====================================================================
     *
     * Alternative solution.
     *
     * This approach uses:
     *
     *     1. BFS from every node to calculate all-pairs shortest distances.
     *
     *     2. Bitmask DP to determine the cheapest order in which to
     *        visit all nodes.
     *
     * Time Complexity:
     *
     *     O(n * (n + E) + 2^n * n^2)
     *
     * Space Complexity:
     *
     *     O(2^n * n)
     *
     *
     * DP DEFINITION:
     *
     *     dp[mask][endNode]
     *
     * Minimum path length for a walk that visits all nodes represented
     * by mask as designated waypoints and ends at endNode.
     *
     * The starting node can be anywhere.
     *
     * The shortest paths between waypoints may pass through other
     * graph nodes. This is valid because nodes and edges may be reused.
     */
    public int shortestPathLengthUsingBitmaskDP(int[][] graph) {

        int n = graph.length;


        /*
         * Only one node:
         *
         * We have already visited it at the beginning.
         */
        if (n == 1) {
            return 0;
        }


        /*
         * All nodes must be represented in the final mask.
         */
        int fullMask = (1 << n) - 1;


        /*
         * ---------------------------------------------------------------
         * STEP 1: CALCULATE ALL-PAIRS SHORTEST DISTANCES
         * ---------------------------------------------------------------
         *
         * distance[u][v]:
         *
         * Shortest number of edges needed to travel from u to v.
         *
         * Since the graph is unweighted, run BFS from every source.
         */
        int[][] distance = new int[n][n];


        /*
         * Run one BFS for each starting node.
         */
        for (int source = 0; source < n; source++) {

            /*
             * Initially, all nodes are unreachable.
             */
            Arrays.fill(distance[source], -1);


            /*
             * Standard BFS queue.
             *
             * There are only n graph nodes, so an int[] is sufficient.
             */
            int[] queue = new int[n];

            int head = 0;

            int tail = 0;


            /*
             * Source distance is zero.
             */
            distance[source][source] = 0;

            queue[tail++] = source;


            /*
             * Standard BFS.
             */
            while (head < tail) {

                int currentNode = queue[head++];


                /*
                 * Explore every adjacent node.
                 */
                for (int neighbor : graph[currentNode]) {

                    /*
                     * Already discovered:
                     *
                     * BFS has already found its shortest distance.
                     */
                    if (distance[source][neighbor] != -1) {
                        continue;
                    }


                    /*
                     * Every edge has weight 1.
                     */
                    distance[source][neighbor] =
                            distance[source][currentNode] + 1;


                    /*
                     * Add the neighbor to the BFS queue.
                     */
                    queue[tail++] = neighbor;
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE BITMASK DP
         * ---------------------------------------------------------------
         *
         * There are:
         *
         *     2^n possible masks.
         *
         * For each mask, we store the minimum cost for every
         * possible ending node.
         *
         * INF represents an unreachable/uninitialized DP state.
         */
        int numberOfMasks = 1 << n;

        int INF = 1_000_000_000;

        int[][] dp = new int[numberOfMasks][n];


        /*
         * Initialize every DP state to INF.
         */
        for (int mask = 0; mask < numberOfMasks; mask++) {

            Arrays.fill(dp[mask], INF);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE STARTING STATES
         * ---------------------------------------------------------------
         *
         * We can start at any node.
         *
         * Starting at node i:
         *
         *     Visited mask = 1 << i
         *
         *     Current endpoint = i
         *
         *     Cost = 0
         *
         * Therefore:
         *
         *     dp[1 << i][i] = 0
         */
        for (int node = 0; node < n; node++) {

            int initialMask = 1 << node;

            dp[initialMask][node] = 0;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: BITMASK DP TRANSITIONS
         * ---------------------------------------------------------------
         *
         * Process masks in increasing numerical order.
         *
         * Adding a new bit always creates a numerically larger mask,
         * so every nextMask will be processed later.
         */
        for (int mask = 1; mask < numberOfMasks; mask++) {

            /*
             * Try every possible ending node.
             */
            for (int currentNode = 0;
                 currentNode < n;
                 currentNode++) {

                /*
                 * The current endpoint must be included in mask.
                 *
                 * Otherwise, this DP state is not valid.
                 */
                if ((mask & (1 << currentNode)) == 0) {
                    continue;
                }


                /*
                 * Minimum known cost for this state.
                 */
                int currentCost = dp[mask][currentNode];


                /*
                 * This state has not been reached.
                 */
                if (currentCost == INF) {
                    continue;
                }


                /*
                 * -------------------------------------------------------
                 * TRY ADDING EVERY NODE NOT YET IN THE MASK
                 * -------------------------------------------------------
                 *
                 * We can travel from currentNode to any other node.
                 *
                 * The cost of doing so is the precomputed shortest
                 * distance between these two nodes.
                 *
                 * Notice:
                 *
                 * We do NOT restrict the movement to direct neighbors.
                 *
                 * distance[currentNode][nextNode] may represent a
                 * multi-edge shortest path.
                 */
                for (int nextNode = 0;
                     nextNode < n;
                     nextNode++) {

                    /*
                     * Skip nodes that are already included in mask.
                     */
                    if ((mask & (1 << nextNode)) != 0) {
                        continue;
                    }


                    /*
                     * Add nextNode to the visited waypoint mask.
                     */
                    int nextMask =
                            mask | (1 << nextNode);


                    /*
                     * Cost of traveling from currentNode to nextNode.
                     *
                     * This is the shortest-path distance computed
                     * during Step 1.
                     */
                    int travelCost =
                            distance[currentNode][nextNode];


                    /*
                     * Candidate total cost:
                     *
                     *     Previously accumulated cost
                     *     +
                     *     Shortest distance to nextNode
                     */
                    int newCost = currentCost + travelCost;


                    /*
                     * Relax the DP state.
                     */
                    dp[nextMask][nextNode] =
                            Math.min(
                                    dp[nextMask][nextNode],
                                    newCost
                            );
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 5: FIND THE FINAL ANSWER
         * ---------------------------------------------------------------
         *
         * fullMask means every node has been visited.
         *
         * We can finish at ANY node.
         *
         * Therefore, take the minimum over all possible endpoints.
         */
        int answer = INF;

        for (int endNode = 0; endNode < n; endNode++) {

            answer = Math.min(
                    answer,
                    dp[fullMask][endNode]
            );
        }

        return answer;
    }


    /*
     * =====================================================================
     * FINAL APPROACH COMPARISON
     * =====================================================================
     *
     * Approach 1: Multi-source BFS + Bitmask
     *
     *     State:
     *
     *         (currentNode, visitedMask)
     *
     *     Time:
     *
     *         O(2^n * (n + E))
     *
     *     Space:
     *
     *         O(n * 2^n)
     *
     *     Best choice for this problem.
     *
     *
     * Approach 2: All-pairs BFS + Bitmask DP
     *
     *     First calculate:
     *
     *         distance[u][v]
     *
     *     Then calculate:
     *
     *         dp[mask][endNode]
     *
     *     Time:
     *
     *         O(n * (n + E) + 2^n * n^2)
     *
     *     Space:
     *
     *         O(n * 2^n)
     *
     *     Useful for understanding TSP-style DP and shortest-path
     *     metric closure.
     *
     *
     * FINAL INTERVIEW RECOMMENDATION:
     *
     * Start with the following reasoning:
     *
     *     1. We need the shortest path.
     *
     *     2. Every edge has equal weight.
     *
     *     3. We can start anywhere, so use multi-source BFS.
     *
     *     4. We must know which nodes have been visited.
     *
     *     5. n <= 12, so represent the visited set using a bitmask.
     *
     *     6. The state becomes (currentNode, visitedMask).
     *
     *     7. BFS over this expanded state space gives the answer.
     *
     * This is a classic example of:
     *
     *     SHORTEST PATH + BITMASK STATE + MULTI-SOURCE BFS.
     */
}
