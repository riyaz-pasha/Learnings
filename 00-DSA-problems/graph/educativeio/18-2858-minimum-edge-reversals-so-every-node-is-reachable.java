/**
 * ============================================================================
 * MINIMUM EDGE REVERSALS SO EVERY NODE IS REACHABLE - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Are the reversals calculated independently for each starting node? 
 *    -> Why: Clarifies whether we are finding one global graph configuration, or computing a separate "what-if" scenario for every single node. (Rule: Independent scenarios).
 * Q: Is the graph guaranteed to be a single connected tree if we ignore directions?
 *    -> Why: Prevents us from needing to handle isolated, unreachable components where the answer would be impossible. (Constraint says yes).
 * Q: The constraints state N can be up to 10^5. Should I be cautious about recursion depth?
 *    -> Why: Demonstrates knowledge of JVM limits. A straight-line tree of 100,000 nodes will cause a `StackOverflowError` in a standard Java DFS. (Points toward an iterative BFS approach).
 * Q: Do I need to return the actual edges to reverse, or just the count?
 *    -> Why: Dictates whether we store heavy collections of edges or just lightweight integer counters.
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: For a single node to reach all other nodes in a tree, edges must point strictly "outward" 
 * from that root. Reversing an inward-pointing edge costs 1. We must find this total cost for *every* node 
 * acting as the root. The binding constraint is time: with N = 100,000, running a full traversal for every 
 * single node takes O(N^2) time, which will immediately Time Limit Exceed (TLE).
 *
 * Approach 1: Brute Force (N Independent Traversals)
 * - What I'd try: Iterate through every node from 0 to N-1. For each node, treat it as the root and run a 
 *   standard Breadth-First Search (BFS). If we traverse an edge against its original direction, add 1 to the cost.
 * - Why it works: In a tree, there is exactly one path between any two nodes. Exhaustively traversing from 
 *   each root guarantees we count the exact number of required reversals for that specific root.
 * - Why it's too slow: It does massive amounts of redundant work. If node 0 and node 1 are connected, the 
 *   paths from node 1 to the rest of the graph are 99.9% identical to the paths from node 0.
 * - Time Complexity: O(N^2) — For each of the N nodes, we traverse all N-1 edges in a full BFS.
 * - Space Complexity: O(N) — We store the adjacency list of size 2*(N-1) and a BFS queue of size up to N.
 *
 * Approach 2: Memoized DFS on Directed Edges (Subtree DP)
 * - What work is being repeated: Evaluating the cost of traversing a specific subtree over and over.
 * - What property removes the bottleneck: We can break the problem into overlapping subproblems. Let 
 *   `dp(u, v)` be the cost to orient all edges in the subtree of `v` away from `v`, assuming we came from `u`. 
 *   We can cache this. Since it's a tree, there are exactly 2*(N-1) directed edges, meaning only 200,000 
 *   states to ever calculate!
 * - What I'd try: A recursive DFS that returns the cost. If `memo.containsKey("u,v")`, return it. Else, compute 
 *   it by summing the costs of all branches from `v` (except going back to `u`), cache it, and return.
 * - Time Complexity: O(N) — We compute the cost for each of the 2*(N-1) directed edges exactly once.
 * - Space Complexity: O(N) — We store the cache Map, the adjacency list, and the recursion stack.
 *   *Wait, why is this not the optimum?* Because in Java, hashing 200,000 String keys or Object Pairs creates 
 *   massive constant-factor overhead, garbage collection lag, and risks `StackOverflowError`.
 *
 * Approach 3: Algebraic Re-rooting / 2-Pass Tree DP (The Optimum)
 * - What property removes the bottleneck: We don't need a heavy cache at all. We just need to observe 
 *   the *mathematical differential* when the root shifts by one node. 
 *   If we know the total cost when node A is the root (`ans[A]`), and we shift the root to its neighbor B, 
 *   what changes? *Only the edge between A and B!* Every other edge in the graph maintains its exact same 
 *   "outward" relationship relative to the root.
 * - What I'd try: 
 *   1. Do one standard BFS from node 0 to find `ans[0]`. 
 *   2. Do a second BFS starting from 0 to "push" the answers down to its neighbors using a simple formula:
 *      `ans[neighbor] = ans[current] + (cost to traverse neighbor->current) - (cost to traverse current->neighbor)`.
 * - Time Complexity: O(N) — We process every node and edge exactly twice using pure O(1) arithmetic.
 * - Space Complexity: O(N) — Adjacency list and Queue. No expensive HashMaps, no recursion stack.
 * - Decision: Approach 3 is what I'd write in an interview. It's the pinnacle of "Tree DP", completely 
 *   sidestepping recursion limits and memory overhead while remaining brilliantly elegant.
 *
 *
 * 3. EDGE CASES
 * ------------------------------------------------
 * - The Star Graph (Outward): Node 0 is center, all edges point away from 0. `ans[0] = 0`. All leaf nodes 
 *   will have `ans[leaf] = 1` because only the edge connecting them to 0 needs to be reversed.
 * - The Star Graph (Inward): Node 0 is center, all edges point toward 0. `ans[0] = N - 1`. All leaf nodes 
 *   will have `ans[leaf] = N - 2`.
 * - The Line Graph: 0 -> 1 -> 2 -> ... -> N-1. `ans` array will be `[0, 1, 2, ..., N-1]`.
 * - N = 2: The absolute minimum graph (1 edge). The logic naturally holds without special base cases.
 *
 *
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: "The Differential Shift". 
 * Moving the root from `u` to `v` only alters the perspective of the single edge connecting them. 
 * Because `cost(u->v) + cost(v->u) = 1` (one direction is free, the other costs 1), the math simplifies:
 * `ans[v] = ans[u] + 1 - 2 * cost(u->v)`
 *
 * ASCII Diagram & Dry Run:
 * Original graph: 0 -> 1 <- 2
 *
 * Pass 1 (Root is 0):
 * - Traverse 0 to 1. Edge is 0->1. Points away from 0 (good!). Cost = 0.
 * - Traverse 1 to 2. Edge is 1<-2. Points toward 0 (bad!). Cost = 1.
 * - Total cost for root 0: `ans[0] = 1`.
 *
 * Pass 2 (Pushing down from 0):
 * - Push from 0 to 1:
 *   - `ans[1] = ans[0] + 1 - 2 * cost(0->1)`
 *   - `ans[1] = 1 + 1 - 2*(0) = 2`. (Manual check: if 1 is root, 1->0 costs 1, 1->2 costs 1. Total 2. Correct!).
 * - Push from 1 to 2:
 *   - `ans[2] = ans[1] + 1 - 2 * cost(1->2)`
 *   - `ans[2] = 2 + 1 - 2*(1) = 1`. (Manual check: if 2 is root, 2->1 costs 0, 1->0 costs 1. Total 1. Correct!).
 * 
 * Result array: [1, 2, 1]
 *
 * Pitfalls:
 * - DFS Stack Overflow: LeetCode test cases for Tree DP often include a linked-list shaped tree of 100,000 nodes 
 *   specifically to crash Java DFS solutions. Implementing the 2 passes using Iterative BFS with a Queue completely 
 *   immunizes your code against this.
 *
 * Pattern Recognition: 
 * - When you see: "Do X for EVERY node in a tree" where X is a global property (distances, path sums, reversals).
 * - Think: "Tree DP / Re-rooting". Calculate the answer for an arbitrary root (node 0), then derive the answers 
 *   for its neighbors based on what changes across the connecting edge.
 * - Transfers to: "Sum of Distances in Tree", "Difference Between Maximum and Minimum Price Sum".
 *
 *
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if reversing edges wasn't a flat cost of 1, but each edge had a specific `weight[i]` to reverse?
 *  -> The differential formula naturally adapts! 
 *     `ans[v] = ans[u] + cost(v->u) - cost(u->v)`. We just sum the actual weights instead of +/- 1.
 * 
 * F2: What if we only want to return the nodes that require the *absolute minimum* number of reversals?
 *  -> Generate the `ans` array identically. Then, do a single O(N) pass to find the minimum value, and a 
 *     second pass to collect all node indices that match that minimum into a List.
 * 
 * F3: What if the graph is NOT a tree, but contains cycles?
 *  -> Re-rooting completely fails. In a cyclic graph, shifting the root doesn't just change one edge; it 
 *     can fundamentally alter the optimal shortest paths for the entire network. You would have to use 
 *     Dijkstra's Algorithm (or Floyd-Warshall if N is small) to solve it.
 */

import java.util.*;

public class MinimumEdgeReversals {

    // Record to store graph edges clearly. 
    // `cost` is 0 if traversing this edge aligns with the original directed edge, 1 if it opposes it.
    record Edge(int to, int cost) {}

    /**
     * OPTIMAL APPROACH: 2-Pass Tree DP (Algebraic Re-rooting via Iterative BFS)
     * Time Complexity: O(N) — We process all nodes and edges exactly twice.
     * Space Complexity: O(N) — Adjacency list and BFS Queue. No recursion stack.
     */
    public int[] minEdgeReversals(int n, int[][] edges) {
        // Step 1: Build the Adjacency List
        List<Edge>[] graph = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }
        
        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];
            
            // Moving u -> v is moving WITH the original direction. Cost = 0.
            graph[u].add(new Edge(v, 0));
            
            // Moving v -> u is moving AGAINST the original direction. Cost = 1.
            graph[v].add(new Edge(u, 1));
        }
        
        // Array to store the final answers for each node
        int[] ans = new int[n];
        
        // Step 2: First Pass (BFS) - Calculate the total reversals if Node 0 is the root.
        Queue<Integer> queue = new LinkedList<>();
        boolean[] visited = new boolean[n];
        
        queue.offer(0);
        visited[0] = true;
        
        int ansForZero = 0;
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            
            for (Edge edge : graph[curr]) {
                if (!visited[edge.to()]) {
                    visited[edge.to()] = true;
                    ansForZero += edge.cost();
                    queue.offer(edge.to());
                }
            }
        }
        
        ans[0] = ansForZero;
        
        // Step 3: Second Pass (BFS) - Push the answer down to all other nodes.
        // We reuse the queue and reset the visited array.
        queue.offer(0);
        Arrays.fill(visited, false);
        visited[0] = true;
        
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            
            for (Edge edge : graph[curr]) {
                int neighbor = edge.to();
                
                if (!visited[neighbor]) {
                    visited[neighbor] = true;
                    
                    // The Differential Shift Formula:
                    // If moving curr -> neighbor costs 0, moving neighbor -> curr would cost 1. 
                    // So neighbor pays 1 more than curr. (+1)
                    // If moving curr -> neighbor costs 1, moving neighbor -> curr would cost 0. 
                    // So neighbor pays 1 less than curr. (-1)
                    // Math: ans[curr] + 1 - 2 * cost(curr -> neighbor)
                    ans[neighbor] = ans[curr] + 1 - 2 * edge.cost();
                    
                    queue.offer(neighbor);
                }
            }
        }
        
        return ans;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        MinimumEdgeReversals solver = new MinimumEdgeReversals();

        System.out.println("--- Testing Minimum Edge Reversals ---");

        // Test Case 1: Standard Example (From Dry Run)
        // 0 -> 1 <- 2
        int n1 = 3;
        int[][] edges1 = {{0, 1}, {2, 1}};
        // Expected: [1, 2, 1]
        System.out.println("Test Case 1: " + Arrays.toString(solver.minEdgeReversals(n1, edges1)));

        // Test Case 2: Outward Star Graph
        // 0 -> 1, 0 -> 2, 0 -> 3
        int n2 = 4;
        int[][] edges2 = {{0, 1}, {0, 2}, {0, 3}};
        // Expected: [0, 1, 1, 1]
        System.out.println("Test Case 2: " + Arrays.toString(solver.minEdgeReversals(n2, edges2)));

        // Test Case 3: Inward Star Graph
        // 1 -> 0, 2 -> 0, 3 -> 0
        int n3 = 4;
        int[][] edges3 = {{1, 0}, {2, 0}, {3, 0}};
        // Expected: [3, 2, 2, 2]
        System.out.println("Test Case 3: " + Arrays.toString(solver.minEdgeReversals(n3, edges3)));

        // Test Case 4: Line Graph
        // 0 -> 1 -> 2 -> 3
        int n4 = 4;
        int[][] edges4 = {{0, 1}, {1, 2}, {2, 3}};
        // Expected: [0, 1, 2, 3]
        System.out.println("Test Case 4: " + Arrays.toString(solver.minEdgeReversals(n4, edges4)));
        
        // Test Case 5: Complex Tree
        // 0 -> 1, 1 <- 2, 2 -> 3, 3 <- 4
        int n5 = 5;
        int[][] edges5 = {{0, 1}, {2, 1}, {2, 3}, {4, 3}};
        // 0 visits 1 (cost 0), 1 visits 2 (cost 1), 2 visits 3 (cost 0), 3 visits 4 (cost 1). ans[0] = 2.
        // Push 0 to 1: ans[1] = 2 + 1 - 0 = 3.
        // Push 1 to 2: ans[2] = 3 + 1 - 2(1) = 2.
        // Expected: [2, 3, 2, 3, 2]
        System.out.println("Test Case 5: " + Arrays.toString(solver.minEdgeReversals(n5, edges5)));
    }
}









































import java.util.*;

/**
 * 🔥 GOOGLE INTERVIEW LEVEL SOLUTION
 *
 * Problem:
 * For every node, find minimum edge reversals so that all nodes
 * are reachable starting from that node.
 *
 * ------------------------------------------------------------
 * 🧠 INTERVIEW THINKING PROCESS (WHAT YOU SHOULD SAY)
 * ------------------------------------------------------------
 *
 * Step 1: Brute Force Idea
 * --------------------------------
 * For each node:
 *   - Try to reach all nodes
 *   - Count reversals needed
 *
 * Time Complexity: O(n^2) ❌ (Too slow for n = 1e5)
 *
 *
 * Step 2: Observation
 * --------------------------------
 * - Graph is a TREE (n nodes, n-1 edges)
 * - Only ONE path between any two nodes
 *
 * → This is important because:
 *   We don't have multiple choices → decisions are deterministic
 *
 *
 * Step 3: Reframe the Problem
 * --------------------------------
 * Instead of solving for every node independently:
 *
 * 👉 Solve for ONE node (root = 0)
 * 👉 Then reuse that result for others
 *
 *
 * Step 4: Key Trick (MOST IMPORTANT)
 * --------------------------------
 * Convert directed edge into:
 *
 *   u → v (cost = 0)   // already correct direction
 *   v → u (cost = 1)   // needs reversal
 *
 * WHY?
 * Because now:
 *   → Problem becomes: count how many "wrong edges" we traverse
 *
 *
 * Step 5: Compute answer[0]
 * --------------------------------
 * DFS from node 0:
 *   - If we use edge with cost=1 → reversal needed
 *
 * This gives:
 *   answer[0] = total reversals needed when root = 0
 *
 *
 * Step 6: Re-rooting (CORE IDEA)
 * --------------------------------
 * Now move root from parent → child
 *
 * Suppose we move root from u → v:
 *
 * Case 1: edge was u → v (cost = 0)
 *   - Earlier: correct direction
 *   - Now: wrong direction
 *   → Need +1 reversal
 *
 * Case 2: edge was v → u (cost = 1)
 *   - Earlier: wrong direction
 *   - Now: correct direction
 *   → Need -1 reversal
 *
 * 👉 Formula:
 *   if cost == 0 → answer[v] = answer[u] + 1
 *   if cost == 1 → answer[v] = answer[u] - 1
 *
 *
 * Step 7: Final Plan
 * --------------------------------
 * 1. Build graph with cost edges
 * 2. DFS → compute answer[0]
 * 3. DFS → re-root and fill all answers
 *
 *
 * ------------------------------------------------------------
 * ⏱ Complexity
 * ------------------------------------------------------------
 * Time: O(n)
 * Space: O(n)
 *
 */
public class MinEdgeReversalGoogleStyle {

    /**
     * Java 16+ record (clean representation of edge)
     */
    record Edge(int node, int cost) {}

    public int[] minEdgeReversals(int n, int[][] edges) {

        // Step 1: Build graph
        List<List<Edge>> graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int[] e : edges) {
            int u = e[0];
            int v = e[1];

            // Original direction
            graph.get(u).add(new Edge(v, 0)); // no reversal
            graph.get(v).add(new Edge(u, 1)); // reversal needed
        }

        int[] answer = new int[n];

        // Step 2: Compute answer for root = 0
        boolean[] visited = new boolean[n];
        answer[0] = dfsCount(0, graph, visited);

        // Step 3: Re-rooting DFS
        Arrays.fill(visited, false);
        dfsReroot(0, graph, visited, answer);

        return answer;
    }

    /**
     * DFS to compute answer[0]
     *
     * Idea:
     * Count how many edges we traverse with cost=1
     */
    private int dfsCount(int node, List<List<Edge>> graph, boolean[] visited) {
        visited[node] = true;

        int reversals = 0;

        for (Edge nei : graph.get(node)) {
            if (!visited[nei.node]) {

                /**
                 * If cost = 1 → we need to reverse this edge
                 */
                reversals += nei.cost;

                /**
                 * Continue DFS
                 */
                reversals += dfsCount(nei.node, graph, visited);
            }
        }

        return reversals;
    }

    /**
     * Re-rooting DFS
     *
     * Core idea:
     * Move root from parent → child and adjust answer
     */
    private void dfsReroot(int node, List<List<Edge>> graph,
                           boolean[] visited, int[] answer) {

        visited[node] = true;

        for (Edge nei : graph.get(node)) {
            if (!visited[nei.node]) {

                /**
                 * Transition logic:
                 *
                 * If edge was:
                 *   node → nei.node (cost=0)
                 *   → becomes WRONG → +1
                 *
                 * If edge was:
                 *   nei.node → node (cost=1)
                 *   → becomes CORRECT → -1
                 */
                if (nei.cost == 0) {
                    answer[nei.node] = answer[node] + 1;
                } else {
                    answer[nei.node] = answer[node] - 1;
                }

                dfsReroot(nei.node, graph, visited, answer);
            }
        }
    }

    /**
     * 🔍 Dry Run Example (you can explain this in interview)
     *
     * Input:
     * n = 5
     * edges = [[0,1],[2,1],[3,2],[3,4]]
     *
     * Step 1:
     * Compute answer[0]
     *
     * Step 2:
     * Re-root step by step
     *
     * Output:
     * [2,3,2,1,2]
     */
    public static void main(String[] args) {
        MinEdgeReversalGoogleStyle sol = new MinEdgeReversalGoogleStyle();

        int n = 5;
        int[][] edges = {
                {0,1},
                {2,1},
                {3,2},
                {3,4}
        };

        System.out.println(Arrays.toString(sol.minEdgeReversals(n, edges)));
    }
}








































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * LeetCode 2858 - Minimum Edge Reversals So Every Node Is Reachable
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * We are given:
 *
 *      n       -> Number of nodes, labeled from 0 to n-1.
 *
 *      edges   -> Directed edges.
 *
 * Every edge:
 *
 *      edges[i] = [u, v]
 *
 * represents:
 *
 *      u -----> v
 *
 * The IMPORTANT property is:
 *
 *      If we ignore edge directions, the graph forms a TREE.
 *
 * Therefore:
 *
 *      Number of edges = n - 1.
 *
 *      The underlying undirected graph is connected.
 *
 *      There is exactly one undirected path between any two nodes.
 *
 *
 * TASK:
 *
 * For EVERY node i, independently calculate the minimum number
 * of edge reversals required so that node i can reach every
 * other node in the graph.
 *
 * Return:
 *
 *      answer[i] = Minimum reversals required when i is the source.
 *
 *
 * IMPORTANT:
 *
 * We are not reversing edges once and finding one configuration
 * that works for all starting nodes.
 *
 * Every node is considered independently.
 *
 * For example:
 *
 *      answer[0] = Minimum reversals when source = 0.
 *
 *      answer[1] = Minimum reversals when source = 1.
 *
 *      answer[2] = Minimum reversals when source = 2.
 *
 *
 * =====================================================================================
 * 2. EXAMPLE 1
 * =====================================================================================
 *
 * Input:
 *
 *      n = 4
 *
 *      edges = [
 *          [2, 0],
 *          [2, 1],
 *          [1, 3]
 *      ]
 *
 *
 * ORIGINAL DIRECTED GRAPH:
 *
 *                 2
 *                / \
 *               v   v
 *               0   1
 *                   |
 *                   v
 *                   3
 *
 * Original directed edges:
 *
 *      2 -> 0
 *      2 -> 1
 *      1 -> 3
 *
 *
 * EXPECTED OUTPUT:
 *
 *      [1, 1, 0, 2]
 *
 *
 * SOURCE = 0
 * ----------
 *
 * We need every node to be reachable from 0.
 *
 * Required orientation:
 *
 *      0 -> 2 -> 1 -> 3
 *
 * Original:
 *
 *      2 -> 0
 *
 * Must reverse:
 *
 *      0 -> 2
 *
 * Total reversals = 1.
 *
 *
 * SOURCE = 1
 * ----------
 *
 * Required orientation:
 *
 *      1 -> 2 -> 0
 *      |
 *      v
 *      3
 *
 * Original:
 *
 *      2 -> 1
 *
 * Must reverse:
 *
 *      1 -> 2
 *
 * Total reversals = 1.
 *
 *
 * SOURCE = 2
 * ----------
 *
 * Original orientation already allows reaching every node:
 *
 *      2 -> 0
 *      2 -> 1 -> 3
 *
 * Total reversals = 0.
 *
 *
 * SOURCE = 3
 * ----------
 *
 * Required orientation:
 *
 *      3 -> 1 -> 2 -> 0
 *
 * Must reverse:
 *
 *      1 -> 3
 *      2 -> 1
 *
 * Total reversals = 2.
 *
 *
 * =====================================================================================
 * 3. THE MOST IMPORTANT OBSERVATION: UNDERLYING GRAPH IS A TREE
 * =====================================================================================
 *
 * Ignore the directions temporarily.
 *
 * The graph becomes:
 *
 *                 2
 *                / \
 *               0   1
 *                   |
 *                   3
 *
 * This is an undirected tree.
 *
 * Therefore:
 *
 *      1. There is exactly one path between any two nodes.
 *
 *      2. There are no cycles.
 *
 *      3. Every edge is a bridge.
 *
 *      4. Removing any edge disconnects the tree into two components.
 *
 *
 * NOW CONSIDER A PARTICULAR SOURCE ROOT.
 *
 * Suppose we select node 0 as the root.
 *
 * To make node 0 reach every other node, what must happen?
 *
 * Every edge must point AWAY FROM THE ROOT.
 *
 * Why?
 *
 * Because there is exactly one path from the root to every node.
 *
 * We cannot use an alternative path to bypass an incorrectly
 * oriented edge.
 *
 *
 * EXAMPLE:
 *
 * Original:
 *
 *      2 -----> 0
 *
 * If 0 is the root:
 *
 *      0 -----> 2
 *
 * We must reverse that edge.
 *
 *
 * GENERAL RULE:
 *
 * Root the underlying undirected tree at source r.
 *
 * For every parent-child relationship:
 *
 *      parent -> child
 *
 * The original edge should point:
 *
 *      parent -----> child
 *
 * If it points:
 *
 *      child -----> parent
 *
 * We must reverse it.
 *
 *
 * THEREFORE:
 *
 *      Minimum reversals for root r =
 *
 *      Number of edges that point TOWARDS the root
 *      instead of AWAY FROM the root.
 *
 *
 * THIS IS THE CORE INSIGHT OF THE PROBLEM.
 *
 *
 * =====================================================================================
 * 4. APPROACH SUMMARY AND COMPLEXITIES
 * =====================================================================================
 *
 * Let:
 *
 *      V = n
 *      E = n - 1
 *
 * Because the underlying graph is a tree:
 *
 *      E = O(V)
 *
 * +------+--------------------------------+-------------------------+------------------+
 * | #    | Approach                       | Time Complexity         | Space Complexity |
 * +------+--------------------------------+-------------------------+------------------+
 * | 1    | DFS from Every Possible Root    | O(V^2)                  | O(V + E)         |
 * | 2    | BFS from Every Possible Root    | O(V^2)                  | O(V + E)         |
 * | 3    | Recursive DFS + Rerooting DP    | O(V)                    | O(V + E)         |
 * | 4    | Iterative DFS + Rerooting DP    | O(V)                    | O(V + E)         |
 * | 5    | Iterative BFS + Rerooting DP    | O(V)                    | O(V + E)         |
 * +------+--------------------------------+-------------------------+------------------+
 *
 *
 * RECOMMENDED INTERVIEW ORDER:
 *
 *      1. Brute force: DFS from every possible root.
 *
 *      2. Identify repeated work between different roots.
 *
 *      3. Recognize the REROOTING DP pattern.
 *
 *      4. Calculate answer for root 0.
 *
 *      5. Derive how the answer changes when moving the root
 *         across one edge.
 *
 *      6. Implement iterative rerooting to avoid recursion-depth issues.
 *
 *
 * =====================================================================================
 * 5. APPROACH 1: BRUTE FORCE - DFS FROM EVERY ROOT
 * =====================================================================================
 *
 * IDEA:
 *
 * Since we need an answer for every node, try every node as a root.
 *
 * For each root:
 *
 *      1. Traverse the entire undirected tree.
 *
 *      2. Treat the current node as the parent and the next node
 *         as its child.
 *
 *      3. Check the original direction of that edge.
 *
 *      4. If the edge points from child to parent, count one reversal.
 *
 *      5. Continue until every node has been visited.
 *
 *
 * HOW DO WE REPRESENT EDGE DIRECTIONS?
 *
 * Suppose original input contains:
 *
 *      u -> v
 *
 * Construct the undirected adjacency entries:
 *
 *      From u to v:
 *
 *          Arc(v, 0)
 *
 *      From v to u:
 *
 *          Arc(u, 1)
 *
 * Meaning:
 *
 *      reversalCost = 0:
 *
 *          If we traverse this edge from the current parent
 *          towards its child, the original direction is already correct.
 *
 *      reversalCost = 1:
 *
 *          If we traverse this edge from the current parent
 *          towards its child, the original direction is incorrect.
 *
 *
 * EXAMPLE:
 *
 *      Original edge:
 *
 *          2 -> 0
 *
 * Undirected adjacency representation:
 *
 *      graph[2] contains Arc(0, 0)
 *
 *      graph[0] contains Arc(2, 1)
 *
 *
 * WHY?
 *
 * Suppose we choose root 2.
 *
 * Traversal:
 *
 *      2 -> 0
 *
 * Original direction is already correct.
 *
 * Reversals = 0.
 *
 *
 * Suppose we choose root 0.
 *
 * Traversal:
 *
 *      0 -> 2
 *
 * Original direction is 2 -> 0.
 *
 * We need one reversal.
 *
 * Reversals = 1.
 *
 *
 * DFS FROM EVERY ROOT:
 *
 *      for root = 0 to n-1:
 *
 *          reversals = 0
 *
 *          DFS(root)
 *
 *          answer[root] = reversals
 *
 *
 * COMPLEXITIES:
 *
 * For one root:
 *
 *      DFS visits every node and edge:
 *
 *          O(V + E)
 *
 * For all V roots:
 *
 *      O(V * (V + E))
 *
 * Since E = V - 1:
 *
 *      O(V^2)
 *
 * SPACE:
 *
 *      Adjacency list: O(V + E)
 *      DFS stack:      O(V)
 *      Answer array:   O(V)
 *
 *      Auxiliary space excluding output:
 *
 *          O(V + E)
 *
 *
 * WHY IS THIS NOT OPTIMAL?
 *
 * We repeat almost the same tree traversal n times.
 *
 * But the answers for different roots are highly related.
 *
 * We can reuse the previous root's answer to calculate the
 * next root's answer in O(1).
 *
 * This leads to REROOTING DP.
 *
 *
 * =====================================================================================
 * 6. APPROACH 2: BRUTE FORCE - BFS FROM EVERY ROOT
 * =====================================================================================
 *
 * BFS can also solve the brute-force version.
 *
 * For each possible root:
 *
 *      1. Initialize a queue with that root.
 *
 *      2. Traverse the underlying undirected tree.
 *
 *      3. For every parent -> child traversal, add the
 *         corresponding reversal cost.
 *
 *      4. Store the total for that root.
 *
 *
 * IMPORTANT:
 *
 * Because the underlying graph is a tree, DFS and BFS visit
 * exactly the same set of edges from a given root.
 *
 * The traversal order is different, but the reversal count
 * is identical.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(V * (V + E)) = O(V^2)
 *
 * SPACE COMPLEXITY:
 *
 *      O(V + E)
 *
 *
 * WHY DISCUSS BOTH DFS AND BFS?
 *
 * It reinforces the fact that this is fundamentally a tree
 * traversal problem.
 *
 * Neither DFS nor BFS alone removes the repeated-work problem.
 *
 * Rerooting DP does.
 *
 *
 * =====================================================================================
 * 7. APPROACH 3: RECURSIVE DFS + REROOTING DP
 * =====================================================================================
 *
 * THIS IS THE CORE OPTIMAL ALGORITHM.
 *
 * Instead of calculating the answer independently for every node,
 * calculate one answer and derive all the remaining answers.
 *
 *
 * OBSERVATION:
 *
 * Suppose we already know:
 *
 *      answer[u]
 *
 * What happens when we move the root from u to its neighbor v?
 *
 * Since the underlying graph is a tree, the edge u-v separates
 * the tree into exactly two components.
 *
 * When we move the root across this edge:
 *
 *      The orientation requirement changes ONLY for edge u-v.
 *
 * All other edges keep the same parent-child relationship.
 *
 *
 * THERE ARE TWO CASES.
 *
 *
 * CASE 1: ORIGINAL EDGE IS u -> v
 * --------------------------------
 *
 * Original:
 *
 *      u -----> v
 *
 * Suppose the current root is u.
 *
 * Required orientation:
 *
 *      u -----> v
 *
 * No reversal is required for this edge.
 *
 * Now move the root from u to v.
 *
 * Required orientation:
 *
 *      v -----> u
 *
 * But the original direction is:
 *
 *      u -----> v
 *
 * Therefore, we must reverse this edge.
 *
 * The answer increases by 1.
 *
 *      answer[v] = answer[u] + 1
 *
 *
 * CASE 2: ORIGINAL EDGE IS v -> u
 * --------------------------------
 *
 * Original:
 *
 *      v -----> u
 *
 * Suppose the current root is u.
 *
 * Required orientation:
 *
 *      u -----> v
 *
 * The edge must be reversed.
 *
 * Now move the root from u to v.
 *
 * Required orientation:
 *
 *      v -----> u
 *
 * This is already the original direction.
 *
 * We no longer need to reverse it.
 *
 * The answer decreases by 1.
 *
 *      answer[v] = answer[u] - 1
 *
 *
 * =====================================================================================
 * 8. THE MOST IMPORTANT REROOTING FORMULA
 * =====================================================================================
 *
 * Let:
 *
 *      u = Current root.
 *
 *      v = New root.
 *
 *      u and v are adjacent.
 *
 * Then:
 *
 * CASE 1:
 *
 *      Original edge is u -> v:
 *
 *          answer[v] = answer[u] + 1
 *
 *
 * CASE 2:
 *
 *      Original edge is v -> u:
 *
 *          answer[v] = answer[u] - 1
 *
 *
 * USING OUR ADJACENCY REPRESENTATION:
 *
 * Recall:
 *
 *      Arc(v, 0):
 *
 *          Current -> Neighbor is already the original direction.
 *
 *      Arc(u, 1):
 *
 *          Current -> Neighbor is opposite to the original direction.
 *
 * Therefore, when traversing from parent to child:
 *
 *      if (arc.reversalCost() == 0):
 *
 *          answer[child] = answer[parent] + 1;
 *
 *      else:
 *
 *          answer[child] = answer[parent] - 1;
 *
 *
 * A COMPACT FORMULA:
 *
 *      answer[child] =
 *
 *          answer[parent]
 *          +
 *          (reversalCost == 0 ? 1 : -1);
 *
 *
 * THIS IS THE CENTRAL EQUATION OF THE PROBLEM.
 *
 *
 * =====================================================================================
 * 9. HOW DO WE CALCULATE answer[0]?
 * =====================================================================================
 *
 * We arbitrarily select node 0 as the initial root.
 *
 * Root the underlying undirected tree at node 0.
 *
 * For every parent-child edge:
 *
 *      parent -> child
 *
 * Add:
 *
 *      0 if original direction is parent -> child.
 *
 *      1 if original direction is child -> parent.
 *
 * Sum all these costs.
 *
 * This gives:
 *
 *      answer[0]
 *
 *
 * EXAMPLE 1:
 *
 *      edges = [
 *          [2,0],
 *          [2,1],
 *          [1,3]
 *      ]
 *
 * Root = 0.
 *
 * Rooted tree:
 *
 *      0
 *      |
 *      2
 *      |
 *      1
 *      |
 *      3
 *
 *
 * ROOT 0 -> 2:
 *
 *      Original direction = 2 -> 0
 *
 *      Traversal direction = 0 -> 2
 *
 *      Reversal cost = 1
 *
 *
 * ROOT 2 -> 1:
 *
 *      Original direction = 2 -> 1
 *
 *      Traversal direction = 2 -> 1
 *
 *      Reversal cost = 0
 *
 *
 * ROOT 1 -> 3:
 *
 *      Original direction = 1 -> 3
 *
 *      Traversal direction = 1 -> 3
 *
 *      Reversal cost = 0
 *
 *
 * Therefore:
 *
 *      answer[0] = 1 + 0 + 0
 *
 *                 = 1
 *
 *
 * =====================================================================================
 * 10. SECOND DFS: CALCULATE ALL OTHER ANSWERS
 * =====================================================================================
 *
 * Once we know:
 *
 *      answer[0] = 1
 *
 * We do not need to recalculate the entire tree for node 1,
 * node 2, node 3, and so on.
 *
 * Use the rerooting formula.
 *
 *
 * EXAMPLE 1:
 *
 *      Original edges:
 *
 *          2 -> 0
 *          2 -> 1
 *          1 -> 3
 *
 *      answer[0] = 1
 *
 *
 * MOVE ROOT FROM 0 TO 2:
 *
 *      Original edge = 2 -> 0
 *
 *      Current root = 0
 *
 *      New root = 2
 *
 *      This edge currently requires one reversal.
 *
 *      After rerooting, it requires zero reversals.
 *
 *      answer[2] = answer[0] - 1
 *
 *                 = 0
 *
 *
 * MOVE ROOT FROM 2 TO 1:
 *
 *      Original edge = 2 -> 1
 *
 *      Current root = 2
 *
 *      New root = 1
 *
 *      This edge currently requires zero reversals.
 *
 *      After rerooting, it requires one reversal.
 *
 *      answer[1] = answer[2] + 1
 *
 *                 = 1
 *
 *
 * MOVE ROOT FROM 1 TO 3:
 *
 *      Original edge = 1 -> 3
 *
 *      Current root = 1
 *
 *      New root = 3
 *
 *      This edge currently requires zero reversals.
 *
 *      After rerooting, it requires one reversal.
 *
 *      answer[3] = answer[1] + 1
 *
 *                 = 2
 *
 *
 * FINAL ANSWER:
 *
 *      answer = [1, 1, 0, 2]
 *
 *
 * =====================================================================================
 * 11. WHY IS THIS CALLED REROOTING DP?
 * =====================================================================================
 *
 * Normally, tree DP chooses one root and calculates information
 * about its subtrees.
 *
 * But here we need answers for EVERY possible root.
 *
 * Recomputing the tree DP separately for every root would be expensive.
 *
 * Rerooting DP reuses the answer of one root to calculate the answer
 * of an adjacent root.
 *
 *
 * GENERAL REROOTING PATTERN:
 *
 *      1. Choose an arbitrary root.
 *
 *      2. Calculate the answer for that root.
 *
 *      3. Traverse the tree again.
 *
 *      4. Derive child answer from parent answer.
 *
 *      5. Continue until all roots have answers.
 *
 *
 * COMPLEXITY:
 *
 *      First DFS:  O(V)
 *
 *      Second DFS: O(V)
 *
 *      Total:      O(V)
 *
 *      Space:      O(V)
 *
 *
 * =====================================================================================
 * 12. APPROACH 4: ITERATIVE DFS + REROOTING DP
 * =====================================================================================
 *
 * The recursive implementation is conceptually simple.
 *
 * However, the problem permits:
 *
 *      n <= 100,000
 *
 * Consider a chain:
 *
 *      0 -> 1 -> 2 -> 3 -> ... -> 99999
 *
 * A recursive DFS might reach a recursion depth close to 100,000.
 *
 * Java may throw:
 *
 *      StackOverflowError
 *
 * Therefore, iterative traversal is safer.
 *
 *
 * ITERATIVE VERSION:
 *
 * PASS 1:
 *
 *      Start from node 0.
 *
 *      Build:
 *
 *          parent[node]
 *
 *          reversalCostFromParent[node]
 *
 *          traversalOrder[]
 *
 *      While traversing, calculate answer[0].
 *
 *
 * PASS 2:
 *
 *      Visit nodes in parent-before-child order.
 *
 *      Use:
 *
 *          answer[child] =
 *
 *              answer[parent]
 *              + (cost == 0 ? 1 : -1)
 *
 *
 * WHY DOES THIS ORDER WORK?
 *
 * During BFS, every parent is processed before its children.
 *
 * Therefore, when we calculate:
 *
 *      answer[child]
 *
 * We already know:
 *
 *      answer[parent]
 *
 *
 * WHY USE AN int[] AS THE BFS QUEUE?
 *
 * We know there are exactly n nodes.
 *
 * Every node is visited once.
 *
 * Therefore:
 *
 *      int[] traversalOrder = new int[n]
 *
 * is sufficient.
 *
 * Maintain:
 *
 *      head = next node to process.
 *
 *      tail = next insertion position.
 *
 * This avoids Integer boxing and queue-node allocations.
 *
 *
 * TIME:
 *
 *      O(V + E) = O(n)
 *
 * SPACE:
 *
 *      O(V + E) = O(n)
 *
 *
 * THIS IS THE IMPLEMENTATION RECOMMENDED FOR LEETCODE.
 *
 *
 * =====================================================================================
 * 13. IMPLEMENTATION
 * =====================================================================================
 */
public class Solution {

    /**
     * Directed edge representation in the undirected adjacency list.
     *
     * to:
     *      Neighboring node.
     *
     * reversalCost:
     *      Cost of orienting this edge from the CURRENT node
     *      towards the neighbor, assuming current is the parent.
     *
     *
     * IMPORTANT:
     *
     * Original directed edge:
     *
     *      u -> v
     *
     * We insert:
     *
     *      graph[u].add(new Arc(v, 0))
     *
     *      graph[v].add(new Arc(u, 1))
     *
     *
     * WHY?
     *
     * If the root is on the u side and we traverse u -> v:
     *
     *      Original direction is already correct.
     *
     *      Cost = 0.
     *
     * If the root is on the v side and we traverse v -> u:
     *
     *      Original direction is opposite to the required direction.
     *
     *      Cost = 1.
     *
     *
     * This single record represents both:
     *
     *      - Original edge direction.
     *      - Cost of orienting the edge away from a chosen root.
     */
    private record Arc(
            int to,
            int reversalCost
    ) {
    }


    /**
     * Used by iterative DFS/BFS traversals.
     *
     * node:
     *      Current node.
     *
     * parent:
     *      Previous node in the traversal.
     *
     * Since the underlying graph is a tree, skipping the parent
     * prevents us from traversing the edge backwards.
     */
    private record TraversalState(
            int node,
            int parent
    ) {
    }


    // =================================================================================
    // COMMON HELPER 1: INPUT VALIDATION
    // =================================================================================

    /**
     * Validates the basic input structure.
     *
     * Checks:
     *
     *      1. n is positive.
     *
     *      2. edges is not null.
     *
     *      3. Number of edges is n-1.
     *
     *      4. Every edge has exactly two elements.
     *
     *      5. Node indices are valid.
     *
     *      6. No self-loops.
     *
     * The problem guarantees that the undirected graph is a tree.
     *
     * This helper relies on that graph property.
     *
     * For malformed input, we throw IllegalArgumentException
     * because the method cannot meaningfully produce the requested
     * result for a graph that violates the problem contract.
     *
     * Time Complexity:  O(E)
     * Space Complexity: O(1)
     */
    private void validateInput(
            int n,
            int[][] edges
    ) {

        if (n <= 0) {

            throw new IllegalArgumentException(
                    "Number of nodes must be positive."
            );
        }

        if (edges == null) {

            throw new IllegalArgumentException(
                    "Edges must not be null."
            );
        }

        /*
         * A tree with n nodes must contain exactly n-1 edges.
         */
        if (edges.length != n - 1) {

            throw new IllegalArgumentException(
                    "A tree with n nodes must contain exactly n-1 edges."
            );
        }

        for (int[] edge : edges) {

            if (edge == null || edge.length != 2) {

                throw new IllegalArgumentException(
                        "Every edge must contain exactly two nodes."
                );
            }

            int from = edge[0];

            int to = edge[1];

            if (from < 0 || from >= n
                    || to < 0 || to >= n) {

                throw new IllegalArgumentException(
                        "Edge contains an invalid node index."
                );
            }

            if (from == to) {

                throw new IllegalArgumentException(
                        "Self-loops are not allowed."
                );
            }
        }
    }


    // =================================================================================
    // COMMON HELPER 2: BUILD UNDIRECTED ADJACENCY LIST
    // =================================================================================

    /**
     * Builds an undirected adjacency list while preserving
     * the original direction information.
     *
     *
     * ORIGINAL EDGE:
     *
     *      u -> v
     *
     * ADJACENCY ENTRIES:
     *
     *      graph[u] contains Arc(v, 0)
     *
     *      graph[v] contains Arc(u, 1)
     *
     *
     * INTERPRETATION:
     *
     *      Arc(v,0):
     *
     *          Traversing from u to v is already consistent
     *          with the original direction.
     *
     *      Arc(u,1):
     *
     *          Traversing from v to u requires one reversal.
     *
     *
     * EXAMPLE:
     *
     *      edges = [[2,0]]
     *
     *      graph[2] = [Arc(0,0)]
     *
     *      graph[0] = [Arc(2,1)]
     *
     *
     * WHY AN UNDIRECTED ADJACENCY LIST?
     *
     * We must explore the underlying tree irrespective of its
     * original edge directions.
     *
     * We use the reversalCost field to determine whether the
     * edge needs to be reversed for the current root.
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
    private List<List<Arc>> buildAdjacencyList(
            int n,
            int[][] edges
    ) {

        /*
         * Allocate one adjacency list per node.
         *
         * Nodes are numbered from 0 to n-1.
         */
        List<List<Arc>> graph = new ArrayList<>(n);

        for (int node = 0; node < n; node++) {

            graph.add(new ArrayList<>());
        }

        /*
         * Process every original directed edge.
         */
        for (int[] edge : edges) {

            int from = edge[0];

            int to = edge[1];

            /*
             * Original direction:
             *
             *      from -> to
             *
             * If we traverse from 'from' to 'to' while rooting
             * the tree at the 'from' side, no reversal is required.
             */
            graph.get(from).add(
                    new Arc(to, 0)
            );

            /*
             * Reverse traversal:
             *
             *      to -> from
             *
             * If we traverse from 'to' to 'from' while rooting
             * the tree at the 'to' side, the original direction
             * is incorrect.
             *
             * We must reverse this edge.
             */
            graph.get(to).add(
                    new Arc(from, 1)
            );
        }

        return graph;
    }


    // =================================================================================
    // APPROACH 1: BRUTE FORCE - DFS FROM EVERY POSSIBLE ROOT
    // =================================================================================

    /**
     * Brute-force DFS implementation.
     *
     *
     * IDEA:
     *
     * Try every node as a possible root.
     *
     * For each root:
     *
     *      1. Traverse the entire underlying undirected tree.
     *
     *      2. For every parent -> child traversal:
     *
     *             Add arc.reversalCost().
     *
     *      3. Sum all reversal costs.
     *
     *
     * WHY DOES THIS WORK?
     *
     * When a tree is rooted at a node, every other node becomes
     * a descendant.
     *
     * To make the root reach every descendant, every tree edge
     * must point from parent to child.
     *
     * Therefore, we sum the reversal cost of every edge while
     * traversing away from the root.
     *
     *
     * WHY DO WE NOT NEED A VISITED ARRAY?
     *
     * The underlying graph is a tree.
     *
     * There are no cycles.
     *
     * We only need to avoid returning to the immediate parent.
     *
     * Maintain:
     *
     *      currentNode
     *      parentNode
     *
     *
     * IMPLEMENTATION:
     *
     * We use an explicit stack instead of recursive DFS.
     *
     * This prevents StackOverflowError for a chain-shaped tree
     * containing up to 100,000 nodes.
     *
     *
     * TIME COMPLEXITY:
     *
     * One DFS:
     *
     *      O(V + E)
     *
     * Repeated for every root:
     *
     *      O(V * (V + E))
     *
     * Since E = V-1:
     *
     *      O(V^2)
     *
     *
     * SPACE COMPLEXITY:
     *
     *      Graph: O(V + E)
     *      Stack: O(V)
     *      Answer: O(V)
     *
     *      Auxiliary space excluding output:
     *
     *          O(V + E)
     *
     *
     * WHY IS THIS INEFFICIENT?
     *
     * Every root performs almost the same traversal again.
     *
     * We can remove this repeated work using rerooting DP.
     */
    public int[] minEdgeReversalsBruteForceDfs(
            int n,
            int[][] edges
    ) {

        validateInput(n, edges);

        List<List<Arc>> graph = buildAdjacencyList(n, edges);

        int[] answer = new int[n];

        /*
         * Try every possible node as the root.
         */
        for (int root = 0; root < n; root++) {

            answer[root] = countReversalsFromRootDfs(
                    root,
                    graph
            );
        }

        return answer;
    }


    /**
     * Calculates the number of edge reversals needed for ONE root.
     *
     * Iterative DFS using an explicit stack.
     *
     * Every traversal follows:
     *
     *      parent -> child
     *
     * For each such traversal, add the corresponding reversal cost.
     */
    private int countReversalsFromRootDfs(
            int root,
            List<List<Arc>> graph
    ) {

        /*
         * Explicit DFS stack.
         */
        Deque<TraversalState> stack = new ArrayDeque<>();

        /*
         * Start from the selected root.
         *
         * Parent = -1 means no parent.
         */
        stack.push(
                new TraversalState(root, -1)
        );

        int reversalCount = 0;

        while (!stack.isEmpty()) {

            TraversalState currentState = stack.pop();

            int currentNode = currentState.node();

            int parentNode = currentState.parent();

            /*
             * Explore all adjacent nodes.
             */
            for (Arc arc : graph.get(currentNode)) {

                int nextNode = arc.to();

                /*
                 * Do not traverse back to the parent.
                 *
                 * Because the underlying graph is a tree,
                 * this is sufficient to avoid revisiting nodes.
                 */
                if (nextNode == parentNode) {
                    continue;
                }

                /*
                 * We are traversing:
                 *
                 *      currentNode -> nextNode
                 *
                 * If reversalCost = 1, the original direction
                 * is opposite to the required direction.
                 *
                 * Add one reversal.
                 */
                reversalCount += arc.reversalCost();

                /*
                 * Continue DFS.
                 *
                 * Current node becomes the next node's parent.
                 */
                stack.push(
                        new TraversalState(
                                nextNode,
                                currentNode
                        )
                );
            }
        }

        return reversalCount;
    }


    // =================================================================================
    // APPROACH 2: BRUTE FORCE - BFS FROM EVERY POSSIBLE ROOT
    // =================================================================================

    /**
     * Same brute-force idea, implemented using BFS.
     *
     *
     * IDEA:
     *
     * Try every possible node as the root.
     *
     * For every root:
     *
     *      1. Start a queue from that root.
     *
     *      2. Traverse the underlying tree level by level.
     *
     *      3. For every parent -> child edge, add reversalCost.
     *
     *      4. Store the total reversal count.
     *
     *
     * IMPORTANT:
     *
     * The answer is independent of traversal order.
     *
     * DFS and BFS both traverse every underlying tree edge
     * exactly once from parent to child.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V * (V + E)) = O(V^2)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     *
     *
     * INTERVIEW OBSERVATION:
     *
     * Switching from DFS to BFS does not solve the repeated-work problem.
     *
     * Both methods still calculate every root independently.
     */
    public int[] minEdgeReversalsBruteForceBfs(
            int n,
            int[][] edges
    ) {

        validateInput(n, edges);

        List<List<Arc>> graph = buildAdjacencyList(n, edges);

        int[] answer = new int[n];

        for (int root = 0; root < n; root++) {

            answer[root] = countReversalsFromRootBfs(
                    root,
                    graph
            );
        }

        return answer;
    }


    /**
     * Calculates reversal count for one selected root using BFS.
     */
    private int countReversalsFromRootBfs(
            int root,
            List<List<Arc>> graph
    ) {

        Queue<TraversalState> queue = new ArrayDeque<>();

        queue.offer(
                new TraversalState(root, -1)
        );

        int reversalCount = 0;

        while (!queue.isEmpty()) {

            TraversalState currentState = queue.poll();

            int currentNode = currentState.node();

            int parentNode = currentState.parent();

            for (Arc arc : graph.get(currentNode)) {

                int nextNode = arc.to();

                /*
                 * Avoid immediately returning to the parent.
                 */
                if (nextNode == parentNode) {
                    continue;
                }

                /*
                 * Add one if the edge points towards the parent
                 * rather than away from the selected root.
                 */
                reversalCount += arc.reversalCost();

                queue.offer(
                        new TraversalState(
                                nextNode,
                                currentNode
                        )
                );
            }
        }

        return reversalCount;
    }


    // =================================================================================
    // APPROACH 3: RECURSIVE DFS + REROOTING DP
    // =================================================================================

    /**
     * Optimal rerooting DP using two recursive DFS traversals.
     *
     *
     * THIS IS THE CLEANEST WAY TO UNDERSTAND THE REROOTING FORMULA.
     *
     *
     * PASS 1:
     *
     *      Calculate answer[0].
     *
     *      Root the tree at 0.
     *
     *      Count all edges that need reversal to point away from 0.
     *
     *
     * PASS 2:
     *
     *      Calculate every other answer using:
     *
     *          answer[child] =
     *
     *              answer[parent]
     *              + (reversalCost == 0 ? 1 : -1)
     *
     *
     * WHY TWO DFS TRAVERSALS?
     *
     * First DFS:
     *
     *      Finds the answer for the initial root.
     *
     * Second DFS:
     *
     *      Propagates that answer to all other nodes.
     *
     *
     * EXAMPLE:
     *
     *      Original edge:
     *
     *          2 -> 0
     *
     * Root 0:
     *
     *          0 -> 2
     *
     *          Requires one reversal.
     *
     * Root 2:
     *
     *          2 -> 0
     *
     *          Requires zero reversals.
     *
     * Therefore:
     *
     *          answer[2] = answer[0] - 1
     *
     *
     * TIME COMPLEXITY:
     *
     *      First DFS:  O(V)
     *      Second DFS: O(V)
     *
     *      Total: O(V + E) = O(n)
     *
     * SPACE COMPLEXITY:
     *
     *      Adjacency list: O(V + E)
     *      Recursion stack: O(V)
     *      Answer array: O(V)
     *
     *      Total: O(V + E)
     *
     *
     * IMPORTANT LIMITATION:
     *
     * A chain of 100,000 nodes may cause StackOverflowError.
     *
     * Use the iterative rerooting implementation for production
     * or for the LeetCode maximum constraints.
     */
    public int[] minEdgeReversalsRerootingRecursive(
            int n,
            int[][] edges
    ) {

        validateInput(n, edges);

        List<List<Arc>> graph = buildAdjacencyList(n, edges);

        int[] answer = new int[n];

        /*
         * PASS 1:
         *
         * Calculate the minimum number of reversals when
         * node 0 is the root.
         */
        answer[0] = countReversalsRecursive(
                0,
                -1,
                graph
        );

        /*
         * PASS 2:
         *
         * Propagate the answer from node 0 to every other node.
         *
         * This is the actual rerooting DP.
         */
        propagateRerootingAnswers(
                0,
                -1,
                graph,
                answer
        );

        return answer;
    }


    /**
     * FIRST DFS:
     *
     * Calculates the reversal count when the selected root is node 0.
     *
     * currentNode:
     *      Current node.
     *
     * parentNode:
     *      Parent in the tree rooted at 0.
     *
     * Return:
     *
     *      Total reversal cost of the subtree rooted at currentNode,
     *      excluding the edge connecting currentNode to its parent.
     */
    private int countReversalsRecursive(
            int currentNode,
            int parentNode,
            List<List<Arc>> graph
    ) {

        int reversalCount = 0;

        /*
         * Explore all children.
         */
        for (Arc arc : graph.get(currentNode)) {

            int child = arc.to();

            /*
             * Skip the parent edge.
             */
            if (child == parentNode) {
                continue;
            }

            /*
             * Cost of orienting the edge from currentNode to child.
             */
            reversalCount += arc.reversalCost();

            /*
             * Add the reversal requirements of the child's subtree.
             */
            reversalCount += countReversalsRecursive(
                    child,
                    currentNode,
                    graph
            );
        }

        return reversalCount;
    }


    /**
     * SECOND DFS:
     *
     * Propagates root answers using the rerooting equation.
     *
     *
     * For every parent -> child traversal:
     *
     *      If reversalCost == 0:
     *
     *          Original edge is parent -> child.
     *
     *          Rerooting at child introduces one new reversal.
     *
     *          answer[child] = answer[parent] + 1
     *
     *
     *      If reversalCost == 1:
     *
     *          Original edge is child -> parent.
     *
     *          Rerooting at child removes one required reversal.
     *
     *          answer[child] = answer[parent] - 1
     */
    private void propagateRerootingAnswers(
            int currentNode,
            int parentNode,
            List<List<Arc>> graph,
            int[] answer
    ) {

        for (Arc arc : graph.get(currentNode)) {

            int child = arc.to();

            if (child == parentNode) {
                continue;
            }

            /*
             * Calculate the child's answer from the parent's answer.
             */
            if (arc.reversalCost() == 0) {

                /*
                 * Original direction:
                 *
                 *      currentNode -> child
                 *
                 * Parent root:
                 *
                 *      No reversal required.
                 *
                 * Child root:
                 *
                 *      One reversal required.
                 */
                answer[child] = answer[currentNode] + 1;

            } else {

                /*
                 * Original direction:
                 *
                 *      child -> currentNode
                 *
                 * Parent root:
                 *
                 *      One reversal required.
                 *
                 * Child root:
                 *
                 *      No reversal required.
                 */
                answer[child] = answer[currentNode] - 1;
            }

            /*
             * Continue rerooting into the child's subtree.
             */
            propagateRerootingAnswers(
                    child,
                    currentNode,
                    graph,
                    answer
            );
        }
    }


    // =================================================================================
    // APPROACH 4: ITERATIVE DFS + REROOTING DP
    // =================================================================================

    /**
     * Optimal rerooting DP using iterative traversal.
     *
     *
     * WHY USE THIS?
     *
     * Recursive DFS may fail for a long chain:
     *
     *      0 - 1 - 2 - 3 - 4 - ... - 99999
     *
     * Java does not guarantee sufficient call-stack capacity
     * for such deep recursion.
     *
     * We can avoid recursive calls by using an explicit stack
     * and a traversal-order array.
     *
     *
     * TWO PASSES:
     *
     * PASS 1:
     *
     *      Start at node 0.
     *
     *      Build the parent relationship and traversal order.
     *
     *      Calculate answer[0].
     *
     * PASS 2:
     *
     *      Process nodes in parent-before-child order.
     *
     *      Apply the rerooting formula.
     *
     *
     * DATA STRUCTURES:
     *
     *      parent[node]
     *
     *          Parent of node in tree rooted at 0.
     *
     *      reversalCostFromParent[node]
     *
     *          Cost of orienting the parent -> node edge.
     *
     *      traversalOrder[]
     *
     *          Parent nodes appear before children.
     *
     *
     * WHY DOES THE TRAVERSAL ORDER MATTER?
     *
     * We must know answer[parent] before calculating answer[child].
     *
     * A DFS traversal order with parent-before-child ordering
     * guarantees this.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n)
     *
     * SPACE COMPLEXITY:
     *
     *      Graph: O(V + E)
     *      Parent array: O(V)
     *      Reversal-cost array: O(V)
     *      Traversal order: O(V)
     *      Answer: O(V)
     *
     *      Total: O(V + E)
     *
     *
     * NOTE:
     *
     * This is an optimal implementation.
     *
     * It avoids recursion and is safe for long chain-shaped trees.
     */
    public int[] minEdgeReversalsRerootingIterativeDfs(
            int n,
            int[][] edges
    ) {

        validateInput(n, edges);

        List<List<Arc>> graph = buildAdjacencyList(n, edges);

        /*
         * Parent information for the tree rooted at node 0.
         *
         * -2 means undiscovered.
         *
         * -1 means root.
         */
        int[] parent = new int[n];

        Arrays.fill(parent, -2);

        parent[0] = -1;

        /*
         * For every non-root node, stores the reversal cost
         * of traversing its parent -> child edge.
         */
        int[] reversalCostFromParent = new int[n];

        /*
         * Stores nodes in parent-before-child order.
         *
         * Here, we use an explicit DFS stack-like traversal order.
         */
        int[] traversalOrder = new int[n];

        int orderSize = 0;

        /*
         * Starting root.
         */
        traversalOrder[orderSize++] = 0;

        /*
         * Calculate answer[0] while building the rooted tree.
         */
        int reversalsForRootZero = 0;

        /*
         * PASS 1:
         *
         * Iterative DFS.
         *
         * We use the traversalOrder array as a stack.
         *
         * Whenever we discover a node:
         *
         *      - Set its parent.
         *      - Record the parent edge's reversal cost.
         *      - Add the cost to answer[0].
         *      - Push the node into traversalOrder.
         */
        while (orderSize > 0) {

            /*
             * Pop the last discovered node.
             *
             * This makes the traversal depth-first.
             */
            int currentNode = traversalOrder[--orderSize];

            /*
             * Explore all adjacent nodes.
             */
            for (Arc arc : graph.get(currentNode)) {

                int nextNode = arc.to();

                /*
                 * Do not traverse the parent edge backwards.
                 */
                if (nextNode == parent[currentNode]) {
                    continue;
                }

                /*
                 * Defensive cycle detection.
                 *
                 * The problem guarantees a tree, so every other
                 * neighbor must be undiscovered.
                 */
                if (parent[nextNode] != -2) {

                    throw new IllegalArgumentException(
                            "The underlying undirected graph must be a tree."
                    );
                }

                /*
                 * Root this neighbor under currentNode.
                 */
                parent[nextNode] = currentNode;

                /*
                 * Store the cost of orienting:
                 *
                 *      currentNode -> nextNode
                 *
                 * relative to root 0.
                 */
                reversalCostFromParent[nextNode] =
                        arc.reversalCost();

                /*
                 * Accumulate the reversals required for root 0.
                 */
                reversalsForRootZero += arc.reversalCost();

                /*
                 * Add the discovered child to the DFS stack.
                 */
                traversalOrder[orderSize++] = nextNode;
            }
        }

        /*
         * Verify connectivity.
         *
         * The problem guarantees a tree, but this check catches
         * malformed disconnected input.
         *
         * We temporarily use orderSize above as a stack pointer,
         * so connectivity is checked through the parent array.
         */
        for (int node = 0; node < n; node++) {

            if (parent[node] == -2) {

                throw new IllegalArgumentException(
                        "The underlying undirected graph must be connected."
                );
            }
        }

        /*
         * Reconstruct a parent-before-child processing order.
         *
         * The DFS stack above consumed traversalOrder.
         *
         * We can reconstruct a valid order by repeatedly selecting
         * nodes whose parent has already been processed.
         *
         * A more efficient way is to perform a second iterative
         * traversal using the parent array.
         */
        int[] processingOrder = new int[n];

        int head = 0;

        int tail = 0;

        processingOrder[tail++] = 0;

        /*
         * Build BFS order using the already established parents.
         *
         * Since the tree is rooted at 0, every child can be identified
         * by checking whether parent[neighbor] == currentNode.
         */
        while (head < tail) {

            int currentNode = processingOrder[head++];

            for (Arc arc : graph.get(currentNode)) {

                int child = arc.to();

                if (parent[child] == currentNode) {

                    processingOrder[tail++] = child;
                }
            }
        }

        /*
         * Final answer array.
         */
        int[] answer = new int[n];

        /*
         * Root 0's answer was calculated during the first traversal.
         */
        answer[0] = reversalsForRootZero;

        /*
         * PASS 2:
         *
         * Process each node after its parent.
         */
        for (int index = 1; index < tail; index++) {

            int currentNode = processingOrder[index];

            int parentNode = parent[currentNode];

            int reversalCost =
                    reversalCostFromParent[currentNode];

            /*
             * Apply the rerooting transition.
             *
             * Parent -> child edge:
             *
             *      Cost 0:
             *          Rerooting introduces one reversal.
             *
             *      Cost 1:
             *          Rerooting removes one reversal.
             */
            if (reversalCost == 0) {

                answer[currentNode] = answer[parentNode] + 1;

            } else {

                answer[currentNode] = answer[parentNode] - 1;
            }
        }

        return answer;
    }


    // =================================================================================
    // APPROACH 5: ITERATIVE BFS + REROOTING DP (CLEAN RECOMMENDED VERSION)
    // =================================================================================

    /**
     * RECOMMENDED FINAL IMPLEMENTATION.
     *
     * Iterative BFS + Rerooting DP.
     *
     *
     * WHY IS THIS VERSION CLEANER?
     *
     * We use a primitive int[] as a BFS queue AND traversal order.
     *
     * Because BFS naturally processes parents before children,
     * we do not need:
     *
     *      - Recursive DFS.
     *      - Separate DFS stack.
     *      - A second traversal to reconstruct the processing order.
     *
     *
     * PASS 1:
     *
     *      Run BFS from node 0.
     *
     *      Record:
     *
     *          parent[node]
     *
     *          reversalCostFromParent[node]
     *
     *          traversalOrder[node]
     *
     *      Accumulate:
     *
     *          answer[0]
     *
     *
     * PASS 2:
     *
     *      Iterate over traversalOrder starting from index 1.
     *
     *      Calculate each node's answer from its parent.
     *
     *
     * WHY IS AN ARRAY ENOUGH FOR THE QUEUE?
     *
     * Every node is discovered once.
     *
     * Maximum number of inserted nodes = n.
     *
     * Therefore:
     *
     *      int[] traversalOrder = new int[n]
     *
     * is sufficient.
     *
     *
     * COMPLEXITIES:
     *
     *      Time:  O(V + E) = O(n)
     *
     *      Space: O(V + E) = O(n)
     *
     *
     * THIS IS THE SOLUTION USED BY THE LEETCODE ENTRY POINT.
     */
    public int[] minEdgeReversalsRerootingBfs(
            int n,
            int[][] edges
    ) {

        validateInput(n, edges);

        /*
         * Build the direction-aware undirected adjacency list.
         */
        List<List<Arc>> graph = buildAdjacencyList(n, edges);

        /*
         * parent[node]:
         *
         *      Parent of node in the tree rooted at 0.
         *
         * Initialization:
         *
         *      -2 = Not discovered.
         *      -1 = Root.
         */
        int[] parent = new int[n];

        Arrays.fill(parent, -2);

        parent[0] = -1;

        /*
         * Stores the reversal cost of the edge:
         *
         *      parent[node] -> node
         *
         * The cost is evaluated in the direction away from root 0.
         *
         * Example:
         *
         *      If original edge is parent -> node:
         *
         *          cost = 0
         *
         *      If original edge is node -> parent:
         *
         *          cost = 1
         */
        int[] reversalCostFromParent = new int[n];

        /*
         * Primitive BFS queue and traversal order.
         *
         * Every node is inserted exactly once.
         */
        int[] traversalOrder = new int[n];

        /*
         * BFS queue indices.
         *
         * head:
         *      Next node to process.
         *
         * tail:
         *      Next free insertion position.
         */
        int head = 0;

        int tail = 0;

        /*
         * Initialize BFS with root 0.
         */
        traversalOrder[tail++] = 0;

        /*
         * Since root 0 has no parent, its answer will be the sum
         * of reversal costs for all parent-child edges in the
         * tree rooted at 0.
         */
        int reversalsForRootZero = 0;

        /*
         * =================================================================================
         * PASS 1: ROOT THE TREE AT NODE 0 AND CALCULATE answer[0]
         * =================================================================================
         *
         * BFS discovers each node from its parent.
         *
         * For every newly discovered child:
         *
         *      1. Set its parent.
         *      2. Store the parent-to-child reversal cost.
         *      3. Add the cost to the initial root answer.
         *      4. Enqueue the child.
         */
        while (head < tail) {

            /*
             * Remove the next node from the BFS queue.
             */
            int currentNode = traversalOrder[head++];

            /*
             * Explore all neighbors.
             */
            for (Arc arc : graph.get(currentNode)) {

                int nextNode = arc.to();

                /*
                 * Skip the edge leading back to the parent.
                 *
                 * The underlying graph is a tree, so there are
                 * no other cycles.
                 */
                if (nextNode == parent[currentNode]) {
                    continue;
                }

                /*
                 * Defensive check:
                 *
                 * In a valid tree, every other neighbor must
                 * be undiscovered.
                 */
                if (parent[nextNode] != -2) {

                    throw new IllegalArgumentException(
                            "The underlying undirected graph must be a tree."
                    );
                }

                /*
                 * Record the parent relationship.
                 *
                 * We are rooting the undirected tree at node 0.
                 */
                parent[nextNode] = currentNode;

                /*
                 * Store the cost of making the edge point:
                 *
                 *      currentNode -> nextNode
                 *
                 * This is the direction required when root = 0.
                 */
                reversalCostFromParent[nextNode] =
                        arc.reversalCost();

                /*
                 * Add the required reversal count for this edge.
                 *
                 * Every non-root node contributes exactly one
                 * parent-child edge.
                 */
                reversalsForRootZero += arc.reversalCost();

                /*
                 * Add the child to the BFS queue.
                 *
                 * Because it is inserted after its parent,
                 * parent always appears before child in traversalOrder.
                 */
                traversalOrder[tail++] = nextNode;
            }
        }

        /*
         * Verify that all nodes were reached.
         *
         * The problem guarantees connectivity, but this check
         * protects the implementation against malformed input.
         */
        if (tail != n) {

            throw new IllegalArgumentException(
                    "The underlying undirected graph must be connected."
            );
        }

        /*
         * =================================================================================
         * PASS 2: REROOTING DP
         * =================================================================================
         *
         * We already know:
         *
         *      answer[0]
         *
         * Now calculate the answers for all other nodes.
         *
         * Since BFS guarantees that parents appear before children
         * in traversalOrder, we can process the array from index 1.
         *
         *
         * IMPORTANT:
         *
         * We do NOT traverse the entire subtree again for every root.
         *
         * Each child answer takes O(1) time to calculate from its parent.
         */
        int[] answer = new int[n];

        /*
         * Initial root answer.
         */
        answer[0] = reversalsForRootZero;

        /*
         * Process every non-root node.
         */
        for (int index = 1; index < n; index++) {

            int currentNode = traversalOrder[index];

            int parentNode = parent[currentNode];

            /*
             * This is the cost of orienting the edge:
             *
             *      parentNode -> currentNode
             *
             * relative to root 0.
             */
            int reversalCost =
                    reversalCostFromParent[currentNode];

            /*
             * CASE 1:
             *
             * reversalCost == 0
             *
             * Original edge:
             *
             *      parentNode -> currentNode
             *
             * When root = parentNode:
             *
             *      No reversal is necessary.
             *
             * When root = currentNode:
             *
             *      We now need:
             *
             *          currentNode -> parentNode
             *
             *      Therefore, this edge must be reversed.
             *
             * Answer increases by one.
             */
            if (reversalCost == 0) {

                answer[currentNode] =
                        answer[parentNode] + 1;

            }

            /*
             * CASE 2:
             *
             * reversalCost == 1
             *
             * Original edge:
             *
             *      currentNode -> parentNode
             *
             * When root = parentNode:
             *
             *      This edge must be reversed.
             *
             * When root = currentNode:
             *
             *      Its original direction is already correct.
             *
             * We save one reversal.
             *
             * Answer decreases by one.
             */
            else {

                answer[currentNode] =
                        answer[parentNode] - 1;
            }
        }

        /*
         * Every node now has its minimum reversal count.
         */
        return answer;
    }


    // =================================================================================
    // 15. LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode expected method signature:
     *
     *      public int[] minEdgeReversals(int n, int[][] edges)
     *
     *
     * RECOMMENDED SOLUTION:
     *
     *      Iterative BFS + Rerooting DP.
     *
     *
     * WHY?
     *
     *      1. The underlying graph is a tree.
     *
     *      2. Every edge must point away from the selected root.
     *
     *      3. We can calculate answer[0] with one traversal.
     *
     *      4. Changing the root across one edge changes the
     *         reversal count by exactly +1 or -1.
     *
     *      5. Every remaining answer can be calculated in O(1)
     *         from its parent's answer.
     *
     *      6. Iterative BFS avoids recursive stack overflow.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E) = O(n)
     */
    public int[] minEdgeReversals(
            int n,
            int[][] edges
    ) {

        return minEdgeReversalsRerootingBfs(n, edges);
    }


    // =====================================================================================
    // 16. EXAMPLE 1 - COMPLETE DRY RUN
    // =====================================================================================

    /*
     *
     * INPUT:
     *
     *      n = 4
     *
     *      edges = {
     *          {2, 0},
     *          {2, 1},
     *          {1, 3}
     *      };
     *
     *
     * ORIGINAL GRAPH:
     *
     *                 2
     *                / \
     *               v   v
     *               0   1
     *                   |
     *                   v
     *                   3
     *
     *
     * STEP 1: BUILD UNDIRECTED ADJACENCY LIST
     * ---------------------------------------
     *
     * Original edge:
     *
     *      2 -> 0
     *
     * Insert:
     *
     *      graph[2].add(Arc(0, 0))
     *
     *      graph[0].add(Arc(2, 1))
     *
     *
     * Original edge:
     *
     *      2 -> 1
     *
     * Insert:
     *
     *      graph[2].add(Arc(1, 0))
     *
     *      graph[1].add(Arc(2, 1))
     *
     *
     * Original edge:
     *
     *      1 -> 3
     *
     * Insert:
     *
     *      graph[1].add(Arc(3, 0))
     *
     *      graph[3].add(Arc(1, 1))
     *
     *
     * RESULT:
     *
     *      graph[0] = [
     *          Arc(2, 1)
     *      ]
     *
     *      graph[1] = [
     *          Arc(2, 1),
     *          Arc(3, 0)
     *      ]
     *
     *      graph[2] = [
     *          Arc(0, 0),
     *          Arc(1, 0)
     *      ]
     *
     *      graph[3] = [
     *          Arc(1, 1)
     *      ]
     *
     *
     * STEP 2: ROOT AT NODE 0
     * ----------------------
     *
     * Initial:
     *
     *      parent[0] = -1
     *
     *      traversalOrder = [0]
     *
     *      reversalsForRootZero = 0
     *
     *
     * Process node 0:
     *
     *      Neighbor 2
     *
     *      Arc(2,1)
     *
     *      parent[2] = 0
     *
     *      reversalCostFromParent[2] = 1
     *
     *      reversalsForRootZero = 1
     *
     *      traversalOrder = [0,2]
     *
     *
     * Process node 2:
     *
     *      Neighbor 0:
     *
     *          Skip because it is the parent.
     *
     *      Neighbor 1:
     *
     *          Arc(1,0)
     *
     *          parent[1] = 2
     *
     *          reversalCostFromParent[1] = 0
     *
     *          reversalsForRootZero = 1
     *
     *          traversalOrder = [0,2,1]
     *
     *
     * Process node 1:
     *
     *      Neighbor 2:
     *
     *          Skip because it is the parent.
     *
     *      Neighbor 3:
     *
     *          Arc(3,0)
     *
     *          parent[3] = 1
     *
     *          reversalCostFromParent[3] = 0
     *
     *          reversalsForRootZero = 1
     *
     *          traversalOrder = [0,2,1,3]
     *
     *
     * Process node 3:
     *
     *      Neighbor 1:
     *
     *          Skip because it is the parent.
     *
     *
     * FINAL ROOT INFORMATION:
     *
     *      parent:
     *
     *          Node 0 -> -1
     *          Node 1 -> 2
     *          Node 2 -> 0
     *          Node 3 -> 1
     *
     *
     *      reversalCostFromParent:
     *
     *          Node 0 -> -
     *          Node 1 -> 0
     *          Node 2 -> 1
     *          Node 3 -> 0
     *
     *
     *      traversalOrder:
     *
     *          [0,2,1,3]
     *
     *
     *      answer[0] = 1
     *
     *
     * STEP 3: REROOTING DP
     * -------------------
     *
     * Initially:
     *
     *      answer[0] = 1
     *
     *
     * PROCESS NODE 2:
     *
     *      parent = 0
     *
     *      reversalCostFromParent[2] = 1
     *
     *      answer[2] = answer[0] - 1
     *
     *      answer[2] = 1 - 1
     *
     *      answer[2] = 0
     *
     *
     * PROCESS NODE 1:
     *
     *      parent = 2
     *
     *      reversalCostFromParent[1] = 0
     *
     *      answer[1] = answer[2] + 1
     *
     *      answer[1] = 0 + 1
     *
     *      answer[1] = 1
     *
     *
     * PROCESS NODE 3:
     *
     *      parent = 1
     *
     *      reversalCostFromParent[3] = 0
     *
     *      answer[3] = answer[1] + 1
     *
     *      answer[3] = 1 + 1
     *
     *      answer[3] = 2
     *
     *
     * FINAL:
     *
     *      answer = [1, 1, 0, 2]
     *
     *
     * =====================================================================================
     * 17. EXAMPLE 2 - COMPLETE DRY RUN
     * =====================================================================================
     *
     * INPUT:
     *
     *      n = 3
     *
     *      edges = {
     *          {1, 2},
     *          {2, 0}
     *      };
     *
     *
     * ORIGINAL GRAPH:
     *
     *      1 -----> 2 -----> 0
     *
     *
     * STEP 1: BUILD ADJACENCY LIST
     * ----------------------------
     *
     * For edge 1 -> 2:
     *
     *      graph[1] = Arc(2,0)
     *
     *      graph[2] = Arc(1,1)
     *
     *
     * For edge 2 -> 0:
     *
     *      graph[2] = Arc(0,0)
     *
     *      graph[0] = Arc(2,1)
     *
     *
     * STEP 2: ROOT AT NODE 0
     * ---------------------
     *
     * Rooted tree:
     *
     *      0
     *      |
     *      2
     *      |
     *      1
     *
     *
     * From node 0 to node 2:
     *
     *      Original direction = 2 -> 0
     *
     *      Reversal cost = 1
     *
     *
     * From node 2 to node 1:
     *
     *      Original direction = 1 -> 2
     *
     *      Reversal cost = 1
     *
     *
     * Therefore:
     *
     *      answer[0] = 1 + 1 = 2
     *
     *
     * STEP 3: REROOT
     * --------------
     *
     * Root 0 -> Root 2:
     *
     *      reversalCost = 1
     *
     *      answer[2] = answer[0] - 1
     *
     *                  = 2 - 1
     *
     *                  = 1
     *
     *
     * Root 2 -> Root 1:
     *
     *      reversalCost = 1
     *
     *      answer[1] = answer[2] - 1
     *
     *                  = 1 - 1
     *
     *                  = 0
     *
     *
     * FINAL:
     *
     *      answer = [2, 0, 1]
     *
     *
     * =====================================================================================
     * 18. WHY THE REROOTING FORMULA IS CORRECT
     * =====================================================================================
     *
     * This is the key proof to understand for interviews.
     *
     *
     * SUPPOSE:
     *
     *      We have an undirected tree.
     *
     *      We currently root the tree at u.
     *
     *      We move the root to an adjacent node v.
     *
     *
     * IMPORTANT TREE PROPERTY:
     *
     *      Removing edge u-v separates the tree into two components:
     *
     *          Component A contains u.
     *
     *          Component B contains v.
     *
     *
     * WHEN ROOT CHANGES FROM u TO v:
     *
     * The parent-child relationship of edge u-v changes.
     *
     * But all other edges retain their relative parent-child
     * relationship.
     *
     * WHY?
     *
     * Every other edge lies entirely inside either component A
     * or component B.
     *
     * Moving the root across u-v does not change the direction
     * in which those components are rooted internally.
     *
     * Therefore:
     *
     *      Only one edge's reversal requirement changes.
     *
     *
     * CASE A: ORIGINAL u -> v
     *
     *      Previously: 0 reversals.
     *
     *      After rerooting: 1 reversal.
     *
     *      Delta = +1.
     *
     *
     * CASE B: ORIGINAL v -> u
     *
     *      Previously: 1 reversal.
     *
     *      After rerooting: 0 reversals.
     *
     *      Delta = -1.
     *
     *
     * Therefore:
     *
     *      answer[v] = answer[u] + delta
     *
     * This proves the rerooting recurrence.
     *
     *
     * =====================================================================================
     * 19. WHY IS THIS NOT A DIJKSTRA / 0-1 BFS PROBLEM?
     * =====================================================================================
     *
     * We might notice that every adjacency entry has a cost:
     *
     *      0 or 1.
     *
     * This may suggest:
     *
     *      0-1 BFS.
     *
     * But be careful.
     *
     * WHAT DOES 0-1 BFS CALCULATE?
     *
     * It calculates the minimum sum of edge traversal costs
     * from one source to every other vertex.
     *
     * WHAT DOES THIS PROBLEM ASK?
     *
     * It asks for the total number of edges that need to be
     * reversed so that the selected source reaches every node.
     *
     * These are related but not identical objectives.
     *
     * For one selected root, the underlying tree has exactly
     * one path from the root to every node.
     *
     * We need to count the required reversal of each tree edge
     * exactly once.
     *
     * A DFS or BFS traversal can do this directly.
     *
     * Running 0-1 BFS would add unnecessary shortest-path machinery.
     *
     *
     * =====================================================================================
     * 20. WHY NOT USE A MAXIMUM SPANNING TREE / MST?
     * =====================================================================================
     *
     * The graph is already a tree.
     *
     * There are exactly n-1 edges.
     *
     * No edge selection is required.
     *
     * The problem is about reorienting edges, not selecting edges.
     *
     * MST algorithms are irrelevant.
     *
     *
     * =====================================================================================
     * 21. IMPORTANT EDGE CASES
     * =====================================================================================
     *
     *
     * CASE 1: n = 1 (GENERALIZED CASE)
     * --------------------------------
     *
     * Input:
     *
     *      n = 1
     *
     *      edges = []
     *
     * Only one node exists.
     *
     * It can reach every other node because there are no other nodes.
     *
     * Output:
     *
     *      [0]
     *
     *
     * CASE 2: ALL EDGES ALREADY POINT AWAY FROM NODE 0
     * ------------------------------------------------
     *
     * Input:
     *
     *      0 -> 1
     *      1 -> 2
     *      1 -> 3
     *
     * Output:
     *
     *      [0, 1, 2, 2]
     *
     * Node 0 can already reach all nodes.
     *
     *
     * CASE 3: ALL EDGES POINT TOWARDS NODE 0
     * --------------------------------------
     *
     * Input:
     *
     *      1 -> 0
     *      2 -> 1
     *      3 -> 1
     *
     * Output:
     *
     *      [3, 2, 1, 3]
     *
     * Node 0 requires all three edges to be reversed.
     *
     *
     * CASE 4: A LONG CHAIN
     * --------------------
     *
     *      0 -> 1 -> 2 -> 3 -> 4
     *
     * The answer for each possible root depends on the
     * orientation of the chain.
     *
     * Recursive traversal may reach depth n.
     *
     * The iterative rerooting solution avoids StackOverflowError.
     *
     *
     * CASE 5: STAR-SHAPED TREE
     * -----------------------
     *
     *      0
     *     /|\
     *    1 2 3
     *
     * Rerooting across each edge changes exactly one reversal.
     *
     *
     * CASE 6: MIXED DIRECTIONS
     * ------------------------
     *
     * Edges point in different directions.
     *
     * The algorithm works without needing special handling.
     *
     *
     * CASE 7: NULL INPUT
     * ------------------
     *
     * The defensive implementation throws IllegalArgumentException.
     *
     * LeetCode guarantees a valid edge array.
     *
     *
     * CASE 8: INVALID EDGE
     * --------------------
     *
     * For example:
     *
     *      edges = [[0, 5]]
     *
     * When n = 4, node 5 is invalid.
     *
     * The defensive implementation throws IllegalArgumentException.
     *
     *
     * EDGE-CASE CHECKLIST:
     *
     *      [x] Single node (generalized case).
     *      [x] Chain-shaped tree.
     *      [x] Star-shaped tree.
     *      [x] All edges point away from root 0.
     *      [x] All edges point towards root 0.
     *      [x] Mixed edge directions.
     *      [x] Every node as a possible root.
     *      [x] Long tree with 100,000 nodes.
     *      [x] Null input.
     *      [x] Invalid edge endpoints.
     *      [x] Incorrect edge count.
     *      [x] Disconnected or cyclic input (outside the contract).
     *
     *
     * =====================================================================================
     * 22. COMPLEXITY ANALYSIS IN DETAIL
     * =====================================================================================
     *
     * Let:
     *
     *      V = n
     *      E = n - 1
     *
     *
     * BRUTE FORCE:
     * ------------
     *
     * For every root:
     *
     *      One complete DFS/BFS costs O(V + E).
     *
     * There are V possible roots.
     *
     * Therefore:
     *
     *      O(V * (V + E))
     *
     * Since E = V - 1:
     *
     *      O(V^2)
     *
     *
     * REROOTING DP:
     * -------------
     *
     * Build adjacency list:
     *
     *      O(V + E)
     *
     * First traversal:
     *
     *      O(V + E)
     *
     * Second traversal:
     *
     *      O(V)
     *
     * Total:
     *
     *      O(V + E)
     *
     * Since E = V - 1:
     *
     *      O(V)
     *
     *
     * SPACE:
     *
     * Adjacency list:
     *
     *      O(V + E)
     *
     * Parent array:
     *
     *      O(V)
     *
     * Reversal-cost array:
     *
     *      O(V)
     *
     * Traversal order:
     *
     *      O(V)
     *
     * Answer:
     *
     *      O(V)
     *
     * Total:
     *
     *      O(V + E) = O(V)
     *
     *
     * =====================================================================================
     * 23. IMPORTANT COMPARISON: DFS FROM EVERY ROOT VS REROOTING DP
     * =====================================================================================
     *
     * +----------------------+-------------------------+--------------------------+
     * | Property             | Brute Force              | Rerooting DP             |
     * +----------------------+-------------------------+--------------------------+
     * | Starting roots       | Every node               | One arbitrary root       |
     * | Traversals           | n                         | 2                        |
     * | Repeated work        | Yes                       | No                       |
     * | Time                 | O(n^2)                    | O(n)                     |
     * | Space                | O(n)                      | O(n)                     |
     * | Root answers         | Calculated independently | Derived from parent      |
     * +----------------------+-------------------------+--------------------------+
     *
     *
     * =====================================================================================
     * 24. THE GENERAL REROOTING DP PATTERN
     * =====================================================================================
     *
     * This problem is a valuable introduction to tree rerooting.
     *
     * GENERAL PROBLEM SHAPE:
     *
     *      We need an answer for every possible tree root.
     *
     * NAIVE APPROACH:
     *
     *      For every node:
     *
     *          Make it the root.
     *
     *          Run DFS.
     *
     *          Calculate the answer.
     *
     *      Complexity: O(n^2).
     *
     *
     * OPTIMIZED APPROACH:
     *
     *      1. Select an arbitrary root.
     *
     *      2. Calculate its answer.
     *
     *      3. Determine the contribution/change when moving the root
     *         across an edge.
     *
     *      4. Propagate answers to child nodes.
     *
     *      5. Calculate every answer in linear time.
     *
     *
     * OTHER IMPORTANT REROOTING DP PROBLEMS:
     *
     *      - Sum of Distances in Tree.
     *      - Minimum Height Trees.
     *      - Tree Distances I / Tree Distances II.
     *      - All Roots' Subtree or Aggregate Answers.
     *      - Maximum Distance from Every Node.
     *      - Count of Nodes at Distance K from Every Root.
     *
     * The exact transition formula depends on what information
     * each root needs.
     *
     *
     * =====================================================================================
     * 25. INTERVIEW REASONING: HOW TO DERIVE THE SOLUTION
     * =====================================================================================
     *
     * STEP 1: IDENTIFY THE TREE.
     *
     *      n nodes and n-1 edges.
     *
     *      Underlying undirected graph is a tree.
     *
     *
     * STEP 2: ROOT THE TREE AT AN ARBITRARY NODE.
     *
     *      Choose node 0.
     *
     *
     * STEP 3: IDENTIFY THE REQUIREMENT.
     *
     *      Every edge must point from parent to child.
     *
     *
     * STEP 4: CALCULATE answer[0].
     *
     *      Count edges that point from child to parent.
     *
     *
     * STEP 5: ASK HOW THE ANSWER CHANGES WHEN THE ROOT MOVES.
     *
     *      Move from parent u to child v.
     *
     *
     * STEP 6: DERIVE THE TWO CASES.
     *
     *      Original u -> v:
     *
     *          answer[v] = answer[u] + 1.
     *
     *      Original v -> u:
     *
     *          answer[v] = answer[u] - 1.
     *
     *
     * STEP 7: PROPAGATE.
     *
     *      Use DFS or BFS in parent-before-child order.
     *
     *
     * STEP 8: OPTIMIZE IMPLEMENTATION.
     *
     *      Use iterative traversal to avoid recursion stack overflow.
     *
     *
     * STEP 9: COMPLEXITY.
     *
     *      Time: O(n).
     *
     *      Space: O(n).
     *
     *
     * =====================================================================================
     * 26. FINAL INTERVIEW TAKEAWAY
     * =====================================================================================
     *
     * Recognize this pattern:
     *
     *      Tree
     *       +
     *      Answer required for every possible root
     *       +
     *      Moving the root across an edge changes the answer
     *      by a small, predictable amount
     *                  |
     *                  v
     *             REROOTING DP
     *
     *
     * MOST IMPORTANT FORMULA:
     *
     *      answer[child] =
     *
     *          answer[parent]
     *          +
     *          (original edge points parent -> child ? 1 : -1)
     *
     *
     * RECOMMENDED SOLUTION:
     *
     *      Iterative BFS + Rerooting DP.
     *
     *
     * COMPLEXITIES:
     *
     *      Time:  O(n)
     *
     *      Space: O(n)
     *
     *
     * CONCEPTS TO MASTER:
     *
     *      1. Directed edges represented in undirected adjacency lists.
     *
     *      2. Edge reversal cost depending on traversal direction.
     *
     *      3. Rooting an undirected tree.
     *
     *      4. Parent-child relationships.
     *
     *      5. Initial answer calculation.
     *
     *      6. Rerooting DP.
     *
     *      7. Deriving +1 and -1 transitions.
     *
     *      8. Iterative DFS/BFS for large trees.
     *
     *
     * THE BIGGEST LESSON:
     *
     *      Do not calculate every root independently.
     *
     *      Calculate one root's answer and reuse it to derive
     *      every other root's answer.
     *
     *      That changes O(n^2) into O(n).
     *
     * =====================================================================================
     */
}
