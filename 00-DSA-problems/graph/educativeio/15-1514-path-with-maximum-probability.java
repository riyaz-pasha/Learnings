/**
 * ============================================================================
 * PATH WITH MAXIMUM PROBABILITY - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Can the probability of an edge be exactly 0?
 *    -> Why: Determines if we can permanently discard certain paths immediately (multiplying by 0 makes the whole path 0).
 * Q: If there is no path between start and end, what should I return?
 *    -> Why: Establishes the default behavior for disconnected components. (Rule: Return 0).
 * Q: Are there multiple edges between the exact same pair of nodes?
 *    -> Why: If yes, we'd need to pre-process the graph to only keep the edge with the highest probability to save time. (Rule: No, at most one).
 * Q: Can paths contain cycles, and how should they be handled?
 *    -> Why: In probability, visiting a cycle of probabilities <= 1 will only shrink the probability. We must ensure our algorithm doesn't infinitely loop on cycles.
 * Q: Will floating-point underflow be an issue if the graph is huge and probabilities are very small?
 *    -> Why: A product of a thousand 0.1s might round to 0.0 in standard double precision. (Usually safe for LeetCode constraints, but shows deep domain knowledge).
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need to traverse a graph to find a specific path from A to B. But instead of the 
 * standard "minimize the sum of weights", we need to "maximize the product of weights", where all weights 
 * are probabilities (0.0 to 1.0). The binding constraint is that branching factors can be huge, so we need 
 * an algorithm that prunes sub-optimal paths immediately.
 * 
 * Approach 1: Depth-First Search (DFS) / Backtracking
 * - What I'd try: Start at the `start` node. Recursively traverse all neighbors, carrying a `running_prob`. 
 *   If we reach `end`, update `max_prob = max(max_prob, running_prob)`. Keep a `visited` set to avoid infinite loops.
 * - Why it works: Exhaustively explores every simple path in the graph, guaranteeing we see the best one.
 * - Why it's too slow: It blindly explores everything. A path might start with a 0.0001 probability and still 
 *   explore a massive subtree, even though we already found a path with 0.9 probability. 
 * - Time Complexity: O(V!) — because in a dense graph, DFS explores every possible permutation of paths 
 *   between nodes, leading to an exponential combinatorial explosion.
 * - Space Complexity: O(V + E) — because we store the adjacency list O(E) and the recursion stack can go O(V) 
 *   deep in the worst case.
 * 
 * Approach 2: Breadth-First Search (BFS) with Queue / SPFA
 * - What work is being repeated in DFS: We explore deep sub-graphs with terrible starting probabilities.
 * - What property removes the bottleneck: We can maintain an array `maxProb[i]` tracking the best probability 
 *   to reach node `i`. Using a Queue, we push `(node, current_prob)`. If `current_prob * edge_prob > maxProb[neighbor]`, 
 *   we update the neighbor and push it to the queue.
 * - Why it works: It prunes paths that are strictly worse than what we've already found.
 * - Why it's too slow (for some graphs): Standard BFS evaluates by "fewest edges", not "best probability". 
 *   We might reach node X via 1 edge (prob: 0.1) and process all its neighbors. Later, we reach node X via 
 *   4 edges (prob: 0.9). We have to update X and re-queue it, causing redundant downstream processing.
 * - Time Complexity: O(V * E) — because in a worst-case graph, a node can be updated and re-pushed to the 
 *   queue up to V-1 times.
 * - Space Complexity: O(V + E) — because we store the adjacency list O(E), the `maxProb` array O(V), and 
 *   the queue which can grow to O(V).
 * 
 * Approach 3: Dijkstra's Algorithm with a Max-Heap (The Optimum)
 * - What property removes the SPFA bottleneck: Multiplying a probability by another probability (<= 1) 
 *   *always* makes it smaller or equal. It can never grow. Therefore, if we always process the node with the 
 *   *highest probability seen so far*, its path is permanently optimal. No future path can possibly reach 
 *   it with a higher probability.
 * - What I'd try: Swap the Queue for a `PriorityQueue` (Max-Heap) ordered by probability descending. 
 *   Pop the node with the highest probability. Lock it in. Push its updated neighbors. The moment we pop 
 *   the `end` node, we can return immediately!
 * - Time Complexity: O(E log E) — because we process at most E edges, and each push/pop operation on the 
 *   Max-Heap takes O(log E) since the heap size is bounded by E.
 * - Space Complexity: O(V + E) — because the graph adjacency list requires O(E) space, the `maxProb` 
 *   array requires O(V) space, and the PriorityQueue holds up to O(E) elements in the worst case (lazy deletion).
 * - Decision: Approach 3 is the undisputed champion here. It beautifully maps the SSSP concept to probability, 
 *   and its greedy nature guarantees we never do redundant work.
 *
 * 
 * 3. EDGE CASES
 * ------------------------------------------------
 * - Disconnected components: Start and end have no path between them. `maxProb[end]` remains 0.0.
 * - Edges with 0.0 probability: Instantly zero-out the path. The heap will naturally push these to the 
 *   very bottom, preventing us from wasting time exploring them.
 * - Start == End: The constraint says `start != end`, but if it weren't, the answer is 1.0 (no edges needed).
 * - Sparse vs Dense graphs: Dijkstra handles both efficiently, but in extremely dense graphs, a classic array-based 
 *   Dijkstra (O(V^2)) might outperform the Heap-based O(E log E). Given constraints (E <= 2*10^4), Heap is perfect.
 * 
 * 
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight ("The Probability-Distance Isomorphism"): 
 * Why does Dijkstra work for multiplication? Dijkstra relies on paths strictly getting "longer" (monotonicity). 
 * When dealing with probabilities $P \in [0, 1]$, $P_1 \times P_2 \le P_1$. The product strictly shrinks. 
 * If you imagine $1.0$ as a distance of $0$, and $0.0$ as a distance of $\infty$, multiplying probabilities 
 * behaves exactly like adding distances! (Mathematically: $\max \prod P_i \iff \min \sum -\log(P_i)$).
 * 
 * ASCII Diagram & Dry Run:
 * Consider start = 0, end = 2.
 * 
 *       (0.5)
 *    0 ------- 1
 *     \       /
 * (0.2)\     /(0.5)
 *       \   /
 *         2
 * 
 * Arrays: maxProb = [1.0, 0.0, 0.0]
 * Max-Heap = [(node: 0, prob: 1.0)]
 * 
 * Step 1: Pop (0, 1.0).
 *         - Neighbor 1: 1.0 * 0.5 = 0.5. maxProb[1] = 0.5. Push (1, 0.5).
 *         - Neighbor 2: 1.0 * 0.2 = 0.2. maxProb[2] = 0.2. Push (2, 0.2).
 *         Heap: [(1, 0.5), (2, 0.2)]
 * 
 * Step 2: Pop (1, 0.5) <- Dijkstra optimally picks node 1 over node 2!
 *         - Neighbor 0: 0.5 * 0.5 = 0.25. (Worse than maxProb[0]=1.0). Ignore.
 *         - Neighbor 2: 0.5 * 0.5 = 0.25. (Better than maxProb[2]=0.2!). 
 *           maxProb[2] = 0.25. Push (2, 0.25).
 *         Heap: [(2, 0.25), (2, 0.2)]
 * 
 * Step 3: Pop (2, 0.25). 
 *         - Node 2 is the `end` node! Return 0.25 immediately.
 * 
 * 
 * 5. PITFALLS & PATTERN RECOGNITION
 * ------------------------------------------------
 * Pitfalls:
 * - Using a Min-Heap instead of a Max-Heap. Standard Dijkstra uses a Min-Heap for distances. Here we need a Max-Heap!
 * - Initializing `maxProb` with `Integer.MIN_VALUE`. Probability defaults to 0.0, and `maxProb[start]` must be 1.0.
 * - Missing the lazy deletion step: `if (curr.prob < maxProb[curr.node]) continue;` This prevents TLE when 
 *   a node gets added to the heap multiple times before being processed.
 * 
 * Pattern Recognition: 
 * - When you see: "Maximum product of numbers <= 1" OR "Shortest path but not sum of weights".
 * - Think: Dijkstra's with a Max-Heap (or taking negative logs to convert to standard Dijkstra).
 * - Transfers to: "Network Delay Time", "Cheapest Flights Within K Stops", "Path With Minimum Effort".
 * 
 * 
 * 6. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if the graph is huge, and multiplying 10,000 probabilities causes floating-point underflow (rounds to 0.0)?
 *  -> We transform the problem using logarithms. Since $\log(a \times b) = \log(a) + \log(b)$, we can maximize 
 *     the sum of logs. Even better, since probabilities $\le 1$, their logs are negative. We can negate them to make 
 *     them positive weights: $\text{Weight} = -\log(P)$. Now we can use a standard Min-Heap Dijkstra to minimize 
 *     the sum of these positive weights. This entirely prevents underflow.
 * 
 * F2: What if we want the path with the *maximum* probability, but in the event of a tie, we want the path 
 *     with the *fewest edges*?
 *  -> We expand our heap state to `(prob, distance, node)`. Our Max-Heap comparator would first check 
 *     `Double.compare(b.prob, a.prob)`. If they are equal, it falls back to `Integer.compare(a.distance, b.distance)`. 
 *     We also update our `maxProb` array tracking to allow updates if the prob is equal but distance is strictly less.
 * 
 * 
 * 7. SUMMARY
 * ------------------------------------------------
 * Core pattern: Dijkstra's Algorithm adapted for multiplication (Max-Heap).
 * Key observation: Multiplying values $\le 1.0$ is monotonic (strictly non-increasing).
 * Memorize: Java Max-Heap comparator syntax: `(a, b) -> Double.compare(b.prob, a.prob)`.
 * Most common trap: Forgetting to set `maxProb[start] = 1.0` (leaving it as 0.0 means all multiplications equal 0).
 */

import java.util.*;

public class PathWithMaximumProbability {

    // Record to clearly encapsulate graph edges and PriorityQueue states.
    // Using a record is clean, immutable, and ideal for graph node representations.
    record State(int node, double prob) {}

    /**
     * OPTIMAL APPROACH: Dijkstra's Algorithm (Max-Heap)
     * Time Complexity: O(E log E) — because we relax up to E edges, and each heap push/pop takes O(log E).
     * Space Complexity: O(V + E) — because we store the graph O(E), maxProb array O(V), and PQ up to O(E).
     */
    public double maxProbability(int n, int[][] edges, double[] succProb, int start, int end) {
        // Step 1: Build the Adjacency List
        // Map: Node -> List of (Neighbor, EdgeProbability)
        List<List<State>> graph = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        
        for (int i = 0; i < edges.length; i++) {
            int u = edges[i][0];
            int v = edges[i][1];
            double prob = succProb[i];
            
            // Undirected graph, so add edge in both directions
            graph.get(u).add(new State(v, prob));
            graph.get(v).add(new State(u, prob));
        }

        // Step 2: Initialize Tracking Array
        // maxProb[i] holds the max probability found so far to reach node i
        double[] maxProb = new double[n];
        maxProb[start] = 1.0; // Probability to reach start from start is 100%

        // Step 3: Initialize Priority Queue (Max-Heap)
        // We want the node with the HIGHEST probability at the top.
        PriorityQueue<State> pq = new PriorityQueue<>((a, b) -> Double.compare(b.prob(), a.prob()));
        pq.offer(new State(start, 1.0));

        // Step 4: Process the Graph
        while (!pq.isEmpty()) {
            State current = pq.poll();
            int currNode = current.node();
            double currProb = current.prob();

            // Early exit: First time we pop the target, it's guaranteed to be the max possible probability
            if (currNode == end) {
                return currProb;
            }

            // Lazy Deletion / Stale State Pruning:
            // If we've previously found a better path to this node before popping this state, discard it.
            if (currProb < maxProb[currNode]) {
                continue;
            }

            // Explore all neighbors
            for (State neighborState : graph.get(currNode)) {
                int nextNode = neighborState.node();
                double edgeProb = neighborState.prob();
                
                // Calculate the probability of reaching the neighbor through the current node
                double nextProb = currProb * edgeProb;

                // If this path is strictly better than the best known path to the neighbor...
                if (nextProb > maxProb[nextNode]) {
                    maxProb[nextNode] = nextProb;
                    pq.offer(new State(nextNode, nextProb));
                }
            }
        }

        // Step 5: If the queue exhausts and we never popped the 'end' node, it's unreachable.
        return 0.0;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        PathWithMaximumProbability solver = new PathWithMaximumProbability();

        System.out.println("--- Testing Path with Maximum Probability ---");

        // Test Case 1: Standard Example (From Dry Run Diagram)
        // Path 0->1->2 yields 0.5 * 0.5 = 0.25
        // Path 0->2 yields 0.2
        int n1 = 3;
        int[][] edges1 = {{0, 1}, {1, 2}, {0, 2}};
        double[] succProb1 = {0.5, 0.5, 0.2};
        int start1 = 0, end1 = 2;
        System.out.println("Test Case 1 (Expected 0.25): " + 
            solver.maxProbability(n1, edges1, succProb1, start1, end1));

        // Test Case 2: Direct path is better
        // Path 0->1->2 yields 0.5 * 0.5 = 0.25
        // Path 0->2 yields 0.3
        int n2 = 3;
        int[][] edges2 = {{0, 1}, {1, 2}, {0, 2}};
        double[] succProb2 = {0.5, 0.5, 0.3};
        int start2 = 0, end2 = 2;
        System.out.println("Test Case 2 (Expected 0.30): " + 
            solver.maxProbability(n2, edges2, succProb2, start2, end2));

        // Test Case 3: Disconnected graph / Unreachable target
        int n3 = 3;
        int[][] edges3 = {{0, 1}};
        double[] succProb3 = {0.5};
        int start3 = 0, end3 = 2;
        System.out.println("Test Case 3 (Expected 0.00): " + 
            solver.maxProbability(n3, edges3, succProb3, start3, end3));

        // Test Case 4: Long chain with 1.0 probabilities (simulating free moves)
        int n4 = 4;
        int[][] edges4 = {{0, 1}, {1, 2}, {2, 3}};
        double[] succProb4 = {1.0, 1.0, 1.0};
        int start4 = 0, end4 = 3;
        System.out.println("Test Case 4 (Expected 1.00): " + 
            solver.maxProbability(n4, edges4, succProb4, start4, end4));
            
        // Test Case 5: 0.0 Probability trap
        int n5 = 3;
        int[][] edges5 = {{0, 1}, {1, 2}, {0, 2}};
        double[] succProb5 = {0.5, 0.0, 0.1};
        int start5 = 0, end5 = 2;
        System.out.println("Test Case 5 (Expected 0.10): " + 
            solver.maxProbability(n5, edges5, succProb5, start5, end5));
    }
}








































import java.util.*;

/**
 * Maximum Probability Path
 *
 * Problem:
 * --------
 * We are given an undirected graph where every edge has a probability
 * of successfully traversing that edge.
 *
 * We need to find the path from `start` to `end` whose overall
 * probability of success is maximum.
 *
 * If a path contains edges with probabilities:
 *
 *     p1, p2, p3, ...
 *
 * then the probability of successfully completing the entire path is:
 *
 *     p1 * p2 * p3 * ...
 *
 *
 * Example:
 * --------
 *
 *     A --0.5-- B --0.8-- C
 *
 * Probability of A -> B -> C:
 *
 *     0.5 * 0.8 = 0.4
 *
 *
 * Approach:
 * ---------
 * This is essentially Dijkstra's algorithm with a small modification.
 *
 * Normal Dijkstra:
 *
 *     Find the path with MINIMUM total cost.
 *
 * Here:
 *
 *     Find the path with MAXIMUM total probability.
 *
 * Instead of ADDING edge weights, we MULTIPLY probabilities.
 *
 *
 * Why does Dijkstra work?
 * -----------------------
 *
 * Every probability is between 0 and 1.
 *
 * Therefore, multiplying by another probability can never increase
 * the current probability:
 *
 *     currentProbability * edgeProbability <= currentProbability
 *
 * For example:
 *
 *     0.8 * 0.9 = 0.72
 *     0.8 * 0.5 = 0.40
 *
 * So once the node with the highest probability is removed from
 * the max-heap, we know that we cannot later find a better path
 * to that node.
 *
 *
 * Important data structures:
 * --------------------------
 *
 * 1. adjacencyList
 *
 *    Stores all neighbors of every node along with the probability
 *    of traversing the corresponding edge.
 *
 *
 * 2. maxProbability
 *
 *    maxProbability[node] represents:
 *
 *        The highest probability we currently know for reaching
 *        `node` from `start`.
 *
 *
 * 3. priorityQueue
 *
 *    A MAX-HEAP containing nodes that we can explore next.
 *
 *    The node with the highest probability is always processed first.
 *
 *
 * Time Complexity:
 * ----------------
 *
 * Let:
 *
 *     V = number of vertices
 *     E = number of edges
 *
 * Building the graph:
 *
 *     O(V + E)
 *
 * Dijkstra:
 *
 *     O((V + E) log V)
 *
 * Overall:
 *
 *     O((V + E) log V)
 *
 *
 * Space Complexity:
 * -----------------
 *
 *     O(V + E)
 */
class Solution {

    /**
     * Represents one edge in the adjacency list.
     *
     * `destinationNode`
     *     The node this edge leads to.
     *
     * `edgeProbability`
     *     Probability of successfully traversing this edge.
     */
    record Edge(int destinationNode, double edgeProbability) {}

    /**
     * Represents one entry in the priority queue.
     *
     * `node`
     *     Current node.
     *
     * `pathProbability`
     *     Probability of reaching this node from `start`
     *     using the path represented by this state.
     */
    record State(int node, double pathProbability) {}

    public static double maxProbability(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end) {

        /*
         * ============================================================
         * STEP 1: BUILD THE GRAPH
         * ============================================================
         *
         * The input gives us an edge list:
         *
         *     edges[i] = [a, b]
         *
         * Because the graph is UNDIRECTED:
         *
         *     a -> b
         *     b -> a
         *
         * So we store both directions in the adjacency list.
         *
         * Example:
         *
         *     edges = [[0, 1], [1, 2]]
         *
         * becomes:
         *
         *     0 -> 1
         *     1 -> 0, 2
         *     2 -> 1
         */

        List<List<Edge>> adjacencyList = new ArrayList<>();

        // Create an empty neighbor list for every node.
        for (int node = 0; node < n; node++) {
            adjacencyList.add(new ArrayList<>());
        }

        /*
         * Add every undirected edge to the graph.
         */
        for (int edgeIndex = 0; edgeIndex < edges.length; edgeIndex++) {

            int firstNode = edges[edgeIndex][0];
            int secondNode = edges[edgeIndex][1];

            double edgeProbability = succProb[edgeIndex];

            // firstNode -> secondNode
            adjacencyList
                    .get(firstNode)
                    .add(new Edge(secondNode, edgeProbability));

            // secondNode -> firstNode
            adjacencyList
                    .get(secondNode)
                    .add(new Edge(firstNode, edgeProbability));
        }


        /*
         * ============================================================
         * STEP 2: TRACK THE BEST PROBABILITY FOR EACH NODE
         * ============================================================
         *
         * maxProbability[node] means:
         *
         *     "What is the maximum probability with which we
         *      currently know how to reach this node from start?"
         *
         * Initially, we don't know how to reach any node.
         *
         * So:
         *
         *     maxProbability[all nodes] = 0
         *
         * except for `start`.
         *
         *
         * Why is start = 1.0?
         *
         * We are already at the start node.
         *
         * There is no edge to traverse yet, so the probability
         * of being at start is 100%.
         *
         *     probability(start -> start) = 1.0
         */

        double[] maxProbability = new double[n];

        maxProbability[start] = 1.0;


        /*
         * ============================================================
         * STEP 3: CREATE A MAX-HEAP
         * ============================================================
         *
         * Normal Java PriorityQueue is a MIN-HEAP.
         *
         * But we need the node with the HIGHEST probability first.
         *
         * Therefore, we reverse the comparator and create a MAX-HEAP.
         *
         * Example:
         *
         *     Queue:
         *
         *     (node=3, probability=0.9)
         *     (node=5, probability=0.7)
         *     (node=2, probability=0.4)
         *
         * The queue will remove:
         *
         *     0.9 first
         *     0.7 second
         *     0.4 third
         */

        PriorityQueue<State> priorityQueue =
                new PriorityQueue<>(
                        Comparator.comparingDouble(State::pathProbability)
                                .reversed()
                );


        /*
         * Initially, we are at `start` with probability 1.0.
         *
         * This is better than putting all neighbors of start
         * into the queue manually.
         *
         * From start, we can then explore its neighbors exactly
         * like normal Dijkstra.
         */
        priorityQueue.offer(new State(start, 1.0));


        /*
         * ============================================================
         * STEP 4: DIJKSTRA / BEST-FIRST SEARCH
         * ============================================================
         */
        while (!priorityQueue.isEmpty()) {

            /*
             * Remove the state with the HIGHEST probability.
             *
             * This is the key idea of Dijkstra.
             */
            State currentState = priorityQueue.poll();

            int currentNode = currentState.node();
            double currentPathProbability =
                    currentState.pathProbability();


            /*
             * ========================================================
             * STEP 5: EARLY EXIT
             * ========================================================
             *
             * If we remove `end` from the MAX-HEAP, it means this
             * is currently the highest-probability path available.
             *
             * Could another path to `end` appear later?
             *
             * No.
             *
             * Why?
             *
             * Because every edge probability is <= 1.
             *
             * Any path extending from another state can only keep
             * or reduce its probability.
             *
             * Therefore, when `end` is the highest-probability state
             * in the queue, its probability is optimal.
             */
            if (currentNode == end) {
                return currentPathProbability;
            }


            /*
             * ========================================================
             * STEP 6: IGNORE OUTDATED STATES
             * ========================================================
             *
             * The same node can be inserted into the priority queue
             * multiple times.
             *
             * Example:
             *
             *     We first discover:
             *
             *         0 -> A = 0.4
             *
             *     Later, we discover a better path:
             *
             *         0 -> B -> A = 0.7
             *
             * Both states may exist in the priority queue:
             *
             *         A, 0.4
             *         A, 0.7
             *
             * Once 0.7 becomes the best known probability,
             * processing the 0.4 state is unnecessary.
             *
             * So we skip it.
             */
            if (currentPathProbability < maxProbability[currentNode]) {
                continue;
            }


            /*
             * ========================================================
             * STEP 7: EXPLORE NEIGHBORS
             * ========================================================
             *
             * Suppose:
             *
             *     currentNode = A
             *     probability of reaching A = 0.6
             *
             * and:
             *
             *     A -> B has probability 0.8
             *
             * Then:
             *
             *     probability of reaching B through A
             *
             *         = 0.6 * 0.8
             *         = 0.48
             */

            for (Edge edge : adjacencyList.get(currentNode)) {

                int neighborNode = edge.destinationNode();
                double edgeProbability = edge.edgeProbability();


                /*
                 * Calculate the probability of reaching the neighbor
                 * through the current node.
                 */
                double newPathProbability =
                        currentPathProbability * edgeProbability;


                /*
                 * ====================================================
                 * STEP 8: RELAXATION
                 * ====================================================
                 *
                 * This is the equivalent of "relaxation" in
                 * traditional Dijkstra.
                 *
                 * Normal Dijkstra asks:
                 *
                 *     "Did we find a shorter path?"
                 *
                 * Here we ask:
                 *
                 *     "Did we find a path with higher probability?"
                 *
                 * If yes:
                 *
                 *     1. Update the best probability.
                 *     2. Add the new state to the priority queue.
                 */

                if (newPathProbability > maxProbability[neighborNode]) {

                    // We found a better path to this neighbor.
                    maxProbability[neighborNode] = newPathProbability;

                    // Explore this improved state later.
                    priorityQueue.offer(
                            new State(
                                    neighborNode,
                                    newPathProbability
                            )
                    );
                }
            }
        }


        /*
         * If the priority queue becomes empty without reaching `end`,
         * there is no path from start to end.
         *
         * The problem asks us to return 0 in this case.
         */
        return 0.0;
    }
}















































import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * LeetCode 1514 - Path with Maximum Probability
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * We are given:
 *
 *      n          -> Number of nodes, labeled from 0 to n-1.
 *
 *      edges      -> Undirected edges connecting nodes.
 *
 *      succProb   -> Probability of successfully traversing each edge.
 *
 *      start      -> Starting node.
 *
 *      end        -> Destination node.
 *
 * We need to find a path from start to end whose SUCCESS PROBABILITY
 * is maximum.
 *
 * The probability of a path is the PRODUCT of the probabilities
 * of all edges along that path.
 *
 * Example:
 *
 *      Path A:
 *
 *          0 -> 1 -> 2
 *
 *          Probability = 0.5 * 0.5 = 0.25
 *
 *      Path B:
 *
 *          0 -> 2
 *
 *          Probability = 0.2
 *
 *      Maximum probability = max(0.25, 0.20) = 0.25
 *
 * Return:
 *
 *      Maximum probability of reaching end from start.
 *
 *      0, if no path exists.
 *
 *
 * IMPORTANT:
 *
 * We are NOT minimizing:
 *
 *      - Number of edges.
 *      - Sum of edge probabilities.
 *      - Sum of edge weights.
 *
 * We are MAXIMIZING THE PRODUCT OF EDGE PROBABILITIES.
 *
 *
 * =====================================================================================
 * 2. CONSTRAINTS
 * =====================================================================================
 *
 *      2 <= n <= 10^4
 *      0 <= start, end < n
 *      start != end
 *      0 <= edges.length <= 2 * 10^4
 *      0 <= succProb[i] <= 1
 *
 *      a != b
 *      At most one edge between any two nodes.
 *
 *
 * IMPORTANT OBSERVATIONS:
 *
 *      1. The graph is UNDIRECTED.
 *
 *      2. Edge probabilities are between 0 and 1.
 *
 *      3. Edge probabilities can be ZERO.
 *
 *      4. Edge probabilities can be ONE.
 *
 *      5. The graph may be disconnected.
 *
 *      6. The answer is a double, not an integer.
 *
 *
 * =====================================================================================
 * 3. GRAPH MODELING
 * =====================================================================================
 *
 * This is a SINGLE-SOURCE, SINGLE-DESTINATION, MAXIMUM-PROBABILITY
 * PATH problem.
 *
 * GRAPH:
 *
 *      Vertices = Nodes.
 *
 *      Edges = Connections between nodes.
 *
 *      Edge weights = Success probabilities.
 *
 *      Source = start.
 *
 *      Destination = end.
 *
 *
 * GRAPH PROPERTIES:
 *
 *      1. Undirected.
 *      2. Weighted.
 *      3. Edge weights are in [0,1].
 *      4. Cycles are possible.
 *      5. Graph may be disconnected.
 *
 *
 * ADJACENCY LIST:
 *
 * Because the graph is undirected, every edge must be inserted
 * in BOTH directions.
 *
 * Suppose:
 *
 *      edges = [[0,1], [1,2]]
 *
 *      succProb = [0.5, 0.8]
 *
 * Adjacency list:
 *
 *      graph[0] = [(1, 0.5)]
 *
 *      graph[1] = [(0, 0.5), (2, 0.8)]
 *
 *      graph[2] = [(1, 0.8)]
 *
 * Space:
 *
 *      O(V + E)
 *
 *
 * =====================================================================================
 * 4. THE MOST IMPORTANT OBSERVATION
 * =====================================================================================
 *
 * In an ordinary shortest-path problem:
 *
 *      candidateDistance = currentDistance + edgeWeight
 *
 * We want to MINIMIZE the result.
 *
 * Here:
 *
 *      candidateProbability =
 *          currentProbability * edgeProbability
 *
 * We want to MAXIMIZE the result.
 *
 *
 * PROBABILITY MULTIPLICATION:
 *
 * Suppose:
 *
 *      start -> A has probability 0.8.
 *
 *      A -> B has probability 0.9.
 *
 *      B -> end has probability 0.7.
 *
 * Then:
 *
 *      P = 0.8 * 0.9 * 0.7
 *
 *        = 0.504
 *
 *
 * WHY MULTIPLY?
 *
 * Assuming independent edge success events, the probability
 * that every edge traversal succeeds is the product of the
 * individual probabilities.
 *
 *
 * IMPORTANT MATHEMATICAL PROPERTY:
 *
 * Every edge probability satisfies:
 *
 *      0 <= p <= 1
 *
 * Therefore:
 *
 *      currentProbability * p <= currentProbability
 *
 * Traversing another edge can NEVER increase the probability.
 *
 * It can:
 *
 *      - Decrease the probability.
 *      - Keep it unchanged if p = 1.
 *      - Make it zero if p = 0.
 *
 * This property is what allows us to adapt Dijkstra's greedy strategy.
 *
 *
 * =====================================================================================
 * 5. APPROACH SUMMARY AND COMPLEXITIES
 * =====================================================================================
 *
 * Let:
 *
 *      V = Number of vertices = n
 *      E = Number of undirected edges
 *
 * +------+--------------------------------+-------------------------+------------------+
 * | #    | Approach                       | Time Complexity         | Space Complexity |
 * +------+--------------------------------+-------------------------+------------------+
 * | 1    | DFS - Brute Force               | O(V!), upper bound       | O(V + E)         |
 * | 2    | BFS - Ordinary                  | O(V + E)                 | O(V + E)         |
 * | 3    | Bellman-Ford - Max Product      | O(V * E)                 | O(V + E)         |
 * | 4    | Dijkstra - Max Heap             | O((V+E) log V)           | O(V + E)         |
 * | 5    | Dijkstra - Visited Array        | O((V+E) log V)           | O(V + E)         |
 * | 6    | Dijkstra - Log Transformation   | O((V+E) log V)           | O(V + E)         |
 * | 7    | Floyd-Warshall - Max Product    | O(V^3)                   | O(V^2)           |
 * +------+--------------------------------+-------------------------+------------------+
 *
 *
 * INTERVIEW PRIORITY:
 *
 *      1. DFS brute force.
 *      2. Explain why ordinary BFS does not work.
 *      3. Dijkstra using a max-heap.
 *      4. Dijkstra using logarithmic transformation.
 *      5. Bellman-Ford maximum-product relaxation.
 *
 *
 * =====================================================================================
 * 6. APPROACH 1: DFS - BRUTE FORCE
 * =====================================================================================
 *
 * IDEA:
 *
 * Explore every possible SIMPLE PATH from start to end.
 *
 * A simple path is a path that does not visit the same vertex twice.
 *
 * For every current node:
 *
 *      1. Explore every unvisited neighbor.
 *      2. Multiply the current probability by the edge probability.
 *      3. Continue recursively.
 *      4. When end is reached, update the maximum probability.
 *
 *
 * EXAMPLE:
 *
 *      0 --0.5--> 1 --0.5--> 2
 *       \                     ^
 *        \--------0.2---------|
 *
 * Possible paths:
 *
 *      Path A: 0 -> 1 -> 2
 *
 *          0.5 * 0.5 = 0.25
 *
 *      Path B: 0 -> 2
 *
 *          0.2
 *
 * Answer = 0.25
 *
 *
 * WHY DO WE NEED A VISITED ARRAY?
 *
 * Cycles may exist.
 *
 * Example:
 *
 *      0 --0.8-- 1 --0.7-- 2
 *       \       /
 *        \--0.6/
 *
 * Without tracking visited nodes, DFS might repeatedly traverse:
 *
 *      0 -> 1 -> 0 -> 1 -> 0 -> ...
 *
 * We therefore use:
 *
 *      onCurrentPath[node]
 *
 * This prevents revisiting a node in the CURRENT recursive path.
 *
 *
 * WHY BACKTRACK?
 *
 * Consider:
 *
 *      Path A:
 *
 *          0 -> 1 -> 3
 *
 *      Path B:
 *
 *          0 -> 2 -> 3
 *
 * After finishing Path A, DFS must allow Path B to explore node 3.
 *
 * Therefore, we mark before recursion and unmark after recursion.
 *
 *
 * IMPORTANT OPTIMIZATION: PRUNING
 *
 * Because every remaining edge probability is <= 1:
 *
 *      futureProbability <= currentProbability
 *
 * Suppose:
 *
 *      Current path probability = 0.4
 *
 *      Best complete path probability = 0.6
 *
 * No extension of the current path can produce a probability
 * greater than 0.4.
 *
 * Therefore, stop exploring this branch.
 *
 *
 * WHY CAN WE RESTRICT TO SIMPLE PATHS?
 *
 * Suppose a path contains a cycle:
 *
 *      A -> B -> C -> A -> D
 *
 * The probability of that cycle is:
 *
 *      p(A,B) * p(B,C) * p(C,A)
 *
 * Since every probability is <= 1:
 *
 *      Cycle probability <= 1
 *
 * Removing the cycle cannot decrease the path probability.
 *
 * It either:
 *
 *      - Improves the probability.
 *      - Keeps it unchanged if every edge in the cycle has probability 1.
 *
 * Therefore, at least one optimal path is simple.
 *
 *
 * TIME COMPLEXITY:
 *
 *      The number of simple paths in a dense graph can be factorial.
 *
 *      Coarse upper bound:
 *
 *          O(V!)
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency list: O(V + E)
 *      Current path:   O(V)
 *      Recursion stack: O(V)
 *
 *      Total: O(V + E)
 *
 *
 * WHY NOT THE FINAL SOLUTION?
 *
 * Enumerating every possible path is too expensive.
 *
 * We need a graph algorithm that avoids exploring every path.
 *
 *
 * =====================================================================================
 * 7. APPROACH 2: WHY ORDINARY BFS DOES NOT WORK
 * =====================================================================================
 *
 * This is an important interview discussion.
 *
 * BFS finds the path with the MINIMUM NUMBER OF EDGES.
 *
 * This problem asks for the MAXIMUM PRODUCT OF EDGE PROBABILITIES.
 *
 * These are different objectives.
 *
 *
 * EXAMPLE:
 *
 *      n = 4
 *
 *      Edges:
 *
 *          0 --0.9-- 1
 *
 *          1 --0.9-- 3
 *
 *          0 --0.7-- 3
 *
 *
 * PATH A:
 *
 *      0 -> 3
 *
 *      Number of edges = 1
 *
 *      Probability = 0.7
 *
 *
 * PATH B:
 *
 *      0 -> 1 -> 3
 *
 *      Number of edges = 2
 *
 *      Probability = 0.9 * 0.9 = 0.81
 *
 *
 * BFS prefers Path A because it uses fewer edges.
 *
 * But Path B has a higher success probability.
 *
 * Therefore:
 *
 *      ORDINARY BFS IS NOT CORRECT.
 *
 *
 * WHEN WOULD BFS BE APPLICABLE?
 *
 * If every edge had the same probability p:
 *
 *      Path probability = p^(number of edges)
 *
 * For 0 < p < 1, maximizing probability would be equivalent
 * to minimizing the number of edges.
 *
 * But the current problem allows different probabilities.
 *
 * So we cannot use ordinary BFS.
 *
 *
 * =====================================================================================
 * 8. APPROACH 3: BELLMAN-FORD - MAXIMUM PRODUCT VERSION
 * =====================================================================================
 *
 * Bellman-Ford is traditionally taught for MINIMUM ADDITIVE COST.
 *
 * But its relaxation principle can be adapted to MAXIMUM PRODUCT.
 *
 *
 * IDEA:
 *
 * Maintain:
 *
 *      bestProbability[node]
 *
 * Meaning:
 *
 *      Maximum known probability of reaching node from start.
 *
 *
 * INITIALIZATION:
 *
 *      bestProbability[start] = 1.0
 *
 *      bestProbability[other nodes] = 0.0
 *
 *
 * WHY 1.0 FOR THE SOURCE?
 *
 * We have not traversed any edge.
 *
 * The probability of an empty path is:
 *
 *      1.0
 *
 * Multiplying by the first edge gives:
 *
 *      1.0 * edgeProbability
 *
 *
 * WHY 0.0 FOR OTHER NODES?
 *
 * We have not discovered any path to them yet.
 *
 * A path probability is between 0 and 1.
 *
 *
 * RELAXATION:
 *
 * For each undirected edge u-v with probability p:
 *
 *      candidateProbability =
 *
 *          bestProbability[u] * p
 *
 * If:
 *
 *      candidateProbability > bestProbability[v]
 *
 * Update:
 *
 *      bestProbability[v] = candidateProbability
 *
 * Because the graph is undirected, also relax:
 *
 *      candidateProbability =
 *
 *          bestProbability[v] * p
 *
 * And potentially update bestProbability[u].
 *
 *
 * WHY V-1 ITERATIONS?
 *
 * We established that an optimal path can be simple.
 *
 * A simple path contains at most V-1 edges.
 *
 * Repeatedly relaxing all edges V-1 times is sufficient to
 * discover the maximum-probability path to every node.
 *
 *
 * EARLY TERMINATION:
 *
 * If one complete pass produces no improvements:
 *
 *      No better path can be discovered by additional passes.
 *
 * Stop.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(V * E)
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency/edge list: O(E)
 *      Best probabilities:  O(V)
 *
 *      Total: O(V + E)
 *
 *
 * WHEN IS IT USEFUL?
 *
 *      - As a general relaxation-based shortest/longest path pattern.
 *      - When explaining the relationship between Bellman-Ford
 *        and repeated relaxation.
 *
 * It is less efficient than Dijkstra for this problem.
 *
 *
 * =====================================================================================
 * 9. APPROACH 4: DIJKSTRA - MAX HEAP
 * =====================================================================================
 *
 * THIS IS THE RECOMMENDED SOLUTION.
 *
 *
 * IMPORTANT QUESTION:
 *
 * Dijkstra is normally used for shortest paths with non-negative
 * additive edge weights.
 *
 * Why can we use a Dijkstra-like algorithm here?
 *
 * Because the probability of every edge is between 0 and 1.
 *
 *
 * KEY PROPERTY:
 *
 *      currentProbability * edgeProbability
 *
 *      <= currentProbability
 *
 * Extending a path cannot increase its probability.
 *
 * This allows a greedy strategy:
 *
 * Always process the node having the HIGHEST known probability first.
 *
 *
 * DATA STRUCTURES:
 *
 *      List<List<ProbabilityEdge>> graph
 *
 *      double[] bestProbability
 *
 *      PriorityQueue<ProbabilityState> maxHeap
 *
 *
 * INITIALIZATION:
 *
 *      bestProbability[start] = 1.0
 *
 *      bestProbability[other nodes] = 0.0
 *
 *      maxHeap = [(start, 1.0)]
 *
 *
 * PROCESSING:
 *
 *      1. Remove the node with the highest probability.
 *
 *      2. Skip it if its probability is outdated.
 *
 *      3. Explore its neighbors.
 *
 *      4. Calculate the candidate probability.
 *
 *      5. Update only if the candidate is better.
 *
 *
 * RELAXATION FORMULA:
 *
 *      candidateProbability =
 *
 *          currentProbability * edgeProbability
 *
 * If:
 *
 *      candidateProbability > bestProbability[nextNode]
 *
 * Then:
 *
 *      bestProbability[nextNode] = candidateProbability
 *
 *      Add the improved state to the max-heap.
 *
 *
 * WHY MAX HEAP?
 *
 * Ordinary Dijkstra:
 *
 *      Minimum distance first.
 *
 * This problem:
 *
 *      Maximum probability first.
 *
 * Therefore, we reverse the comparator.
 *
 *
 * IMPORTANT: JAVA PRIORITYQUEUE
 * =====================================================================================
 *
 * Java PriorityQueue is a min-heap by default.
 *
 * For a maximum-probability search, use:
 *
 *      Comparator.comparingDouble(ProbabilityState::probability)
 *          .reversed()
 *
 * Avoid:
 *
 *      (a, b) -> (int)(b.probability() - a.probability())
 *
 * This is bad practice because:
 *
 *      - It converts a double difference into an int.
 *      - Small differences may become zero.
 *      - It can violate comparator ordering.
 *
 * Use Comparator.comparingDouble instead.
 *
 *
 * IMPORTANT: LAZY INSERTION / STALE ENTRY HANDLING
 * =====================================================================================
 *
 * Java PriorityQueue does not provide a direct decrease-key
 * or increase-key operation.
 *
 * Consider:
 *
 *      Node 3 is inserted with probability 0.40.
 *
 * Later, a better path is discovered:
 *
 *      Node 3 has probability 0.72.
 *
 * We insert another entry:
 *
 *      (3, 0.72)
 *
 * The older entry remains:
 *
 *      (3, 0.40)
 *
 * When the old entry is eventually removed:
 *
 *      if (currentProbability != bestProbability[node])
 *
 * Skip it.
 *
 * This is called LAZY INSERTION.
 *
 *
 * WHY CAN WE RETURN WHEN END IS POLLED?
 * =====================================================================================
 *
 * This is an important Dijkstra correctness property.
 *
 * We always remove the state with the highest currently known
 * probability.
 *
 * Suppose we remove the destination with probability P.
 *
 * Assume another path could reach the destination with probability
 * greater than P.
 *
 * That alternative path must come through some other node.
 *
 * Since every remaining edge probability is <= 1, the probability
 * at that intermediate node must be at least as large as the
 * eventual destination probability.
 *
 * Therefore, that intermediate node would have had a priority
 * greater than P and would have been processed first.
 *
 * Its outgoing edge would have already relaxed the destination.
 *
 * This contradicts our assumption.
 *
 * Hence, when END is removed from the max-heap using its current
 * best entry, its probability is optimal.
 *
 *
 * TIME COMPLEXITY:
 *
 *      Building graph: O(V + E)
 *
 *      Each vertex is finalized at most once.
 *
 *      Each edge is examined at most twice because the graph is undirected.
 *
 *      Heap operations:
 *
 *          O((V + E) log V)
 *
 *      Total:
 *
 *          O((V + E) log V)
 *
 * SPACE COMPLEXITY:
 *
 *      Adjacency list: O(V + E)
 *      Best probability array: O(V)
 *      Priority queue: O(E) in a lazy implementation.
 *
 *      Total:
 *
 *          O(V + E)
 *
 *
 * IMPORTANT:
 *
 * Zero-probability edges are valid.
 *
 * However:
 *
 *      candidateProbability = currentProbability * 0 = 0
 *
 * We initialize all undiscovered nodes to zero and update only
 * on strict improvement.
 *
 * Consequently, zero-probability transitions do not need to be
 * inserted into the heap.
 *
 * This does not affect the returned answer:
 *
 * If every possible path has probability zero, the answer is zero.
 *
 *
 * =====================================================================================
 * 10. APPROACH 5: DIJKSTRA WITH A VISITED / FINALIZED ARRAY
 * =====================================================================================
 *
 * This is another valid implementation of maximum-probability Dijkstra.
 *
 * Instead of relying only on stale-entry checks, we explicitly
 * finalize each node.
 *
 * Maintain:
 *
 *      boolean[] finalized
 *
 * When removing the highest-probability entry:
 *
 *      1. Skip it if already finalized.
 *      2. Finalize the node.
 *      3. Return if it is the destination.
 *      4. Relax outgoing edges.
 *
 *
 * WHY IS THIS SAFE?
 *
 * The maximum-probability Dijkstra greedy property guarantees
 * that the first valid maximum-heap extraction finalizes that node.
 *
 *
 * COMPLEXITY:
 *
 *      Time:  O((V + E) log V)
 *      Space: O(V + E)
 *
 * This version can be easier to explain when discussing
 * the distinction between discovered and finalized vertices.
 *
 *
 * =====================================================================================
 * 11. APPROACH 6: LOGARITHMIC TRANSFORMATION + DIJKSTRA
 * =====================================================================================
 *
 * This is a very important mathematical transformation.
 *
 * It converts a MAXIMUM PRODUCT problem into a
 * MINIMUM SUM problem.
 *
 *
 * ORIGINAL PROBLEM:
 *
 *      Maximize:
 *
 *          P = p1 * p2 * p3 * ... * pk
 *
 *
 * APPLY NEGATIVE LOGARITHM:
 *
 *      -log(P)
 *
 * Using the logarithm identity:
 *
 *      log(a * b) = log(a) + log(b)
 *
 * We get:
 *
 *      -log(P)
 *
 *      = -log(p1) - log(p2) - ... - log(pk)
 *
 *      = (-log(p1)) + (-log(p2)) + ... + (-log(pk))
 *
 *
 * NOW OBSERVE:
 *
 *      Maximize P
 *
 * Is equivalent to:
 *
 *      Minimize -log(P)
 *
 * Therefore:
 *
 *      MAXIMUM PRODUCT
 *
 *          |
 *          v
 *
 *      MINIMUM SUM
 *
 * We can transform every edge:
 *
 *      originalProbability = p
 *
 *      transformedWeight = -log(p)
 *
 *
 * WHY ARE TRANSFORMED WEIGHTS NON-NEGATIVE?
 *
 * Since:
 *
 *      0 < p <= 1
 *
 * We have:
 *
 *      log(p) <= 0
 *
 * Therefore:
 *
 *      -log(p) >= 0
 *
 * Dijkstra can now be applied in its ordinary form.
 *
 *
 * EXAMPLE:
 *
 *      Path A:
 *
 *          0 -> 1 -> 2
 *
 *          p1 = 0.5
 *          p2 = 0.5
 *
 *          Product = 0.25
 *
 *          Cost = -log(0.5) + -log(0.5)
 *
 *               = -log(0.25)
 *
 *
 *      Path B:
 *
 *          0 -> 2
 *
 *          Product = 0.2
 *
 *          Cost = -log(0.2)
 *
 * Since:
 *
 *      -log(0.25) < -log(0.2)
 *
 * The first path has the smaller transformed cost.
 *
 *
 * IMPORTANT: WHAT ABOUT p = 0?
 *
 *      -log(0) = positive infinity.
 *
 * We cannot use that as a normal finite edge weight.
 *
 * Therefore, we SKIP zero-probability edges.
 *
 * Why is this safe?
 *
 * Any path containing a zero-probability edge has total probability zero.
 *
 * Such a path cannot improve a positive-probability path.
 *
 * If no positive-probability path exists, returning zero is correct.
 *
 *
 * RECOVER THE ORIGINAL PROBABILITY:
 *
 * Suppose the shortest transformed distance is:
 *
 *      cost = -log(P)
 *
 * Then:
 *
 *      P = exp(-cost)
 *
 * So:
 *
 *      answer = Math.exp(-shortestCost)
 *
 *
 * WHY USE THIS APPROACH?
 *
 *      - Converts multiplication into addition.
 *      - Allows ordinary shortest-path reasoning.
 *      - Can avoid some intermediate-product underflow.
 *      - Makes the relationship with Dijkstra mathematically clear.
 *
 * DIRECT MAX-HEAP Dijkstra is usually simpler for this problem.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O((V + E) log V)
 *
 * SPACE COMPLEXITY:
 *
 *      O(V + E)
 *
 *
 * =====================================================================================
 * 12. APPROACH 7: FLOYD-WARSHALL - MAXIMUM PRODUCT
 * =====================================================================================
 *
 * Floyd-Warshall normally calculates minimum additive costs.
 *
 * We can adapt the same dynamic programming structure for
 * maximum-product paths.
 *
 *
 * Maintain:
 *
 *      bestProbability[i][j]
 *
 * Meaning:
 *
 *      Maximum probability of reaching j from i.
 *
 *
 * INITIALIZATION:
 *
 *      bestProbability[i][i] = 1.0
 *
 *      bestProbability[a][b] = succProb
 *
 *      bestProbability[b][a] = succProb
 *
 * Why initialize diagonal with 1.0?
 *
 * The probability of an empty path from a node to itself is 1.
 *
 *
 * TRANSITION:
 *
 * For every intermediate node mid:
 *
 *      bestProbability[from][to] =
 *
 *          max(
 *
 *              bestProbability[from][to],
 *
 *              bestProbability[from][mid]
 *                  * bestProbability[mid][to]
 *
 *          )
 *
 *
 * WHY?
 *
 * The maximum probability path from from to to can either:
 *
 *      1. Avoid mid.
 *
 *      2. Pass through mid.
 *
 *
 * FINAL ANSWER:
 *
 *      bestProbability[start][end]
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
 * IMPORTANT:
 *
 * n can be as large as 10^4.
 *
 * Floyd-Warshall is completely impractical for this constraint.
 *
 * It is an educational all-pairs variant, not an interview
 * solution to propose here.
 *
 *
 * =====================================================================================
 * 13. WHAT ABOUT A*, BIDIRECTIONAL BFS, UNION-FIND?
 * =====================================================================================
 *
 * A*:
 *
 *      A* is most useful when we have a meaningful heuristic
 *      estimating the remaining distance to one target.
 *
 *      Here, edge probabilities are arbitrary.
 *
 *      There is no generally useful geometric heuristic.
 *
 *      A* is not the natural choice.
 *
 *
 * BIDIRECTIONAL BFS:
 *
 *      The graph is undirected, but edge costs are not equal.
 *
 *      We cannot use ordinary bidirectional BFS because minimizing
 *      the number of edges is not the objective.
 *
 *      A bidirectional maximum-product search would require
 *      additional termination and distance-management reasoning.
 *
 *      It is unnecessary here.
 *
 *
 * UNION-FIND:
 *
 *      Can answer whether two nodes are connected.
 *
 *      Cannot determine the maximum-probability path.
 *
 *
 * MAXIMUM SPANNING TREE:
 *
 *      A maximum spanning tree maximizes bottleneck connectivity
 *      properties.
 *
 *      It does NOT generally maximize the PRODUCT of edge probabilities.
 *
 *      Therefore, do not replace this problem with a maximum
 *      spanning tree algorithm.
 *
 *
 * =====================================================================================
 * 14. JAVA IMPLEMENTATION
 * =====================================================================================
 */
public class Solution {

    /**
     * Immutable adjacency-list edge.
     *
     * to:
     *      Neighboring node.
     *
     * probability:
     *      Success probability of traversing this edge.
     *
     * Records provide:
     *
     *      - Immutable fields.
     *      - Generated accessors.
     *      - equals().
     *      - hashCode().
     *      - Clean constructor syntax.
     */
    private record ProbabilityEdge(
            int to,
            double probability
    ) {
    }


    /**
     * Immutable representation of an undirected edge.
     *
     * Used by Bellman-Ford.
     *
     * We store the edge once and relax it in both directions.
     */
    private record UndirectedEdge(
            int first,
            int second,
            double probability
    ) {
    }


    /**
     * PriorityQueue entry for maximum-probability Dijkstra.
     *
     * node:
     *      Current vertex.
     *
     * probability:
     *      Best known probability at the time this entry was inserted.
     *
     * This is an immutable snapshot.
     *
     * The latest best probability is stored separately in the array.
     */
    private record ProbabilityState(
            int node,
            double probability
    ) {
    }


    /**
     * PriorityQueue entry for logarithmic Dijkstra.
     *
     * cost:
     *      Sum of transformed edge costs:
     *
     *          -log(p1) + -log(p2) + ...
     */
    private record CostState(
            int node,
            double cost
    ) {
    }


    // =================================================================================
    // COMMON VALIDATION
    // =================================================================================

    /**
     * Validates the input.
     *
     * LeetCode guarantees valid inputs.
     *
     * We add defensive handling for:
     *
     *      - n <= 0
     *      - null edges
     *      - null probabilities
     *      - mismatched array lengths
     *      - invalid start/end nodes
     *      - malformed edge arrays
     *      - invalid node indices
     *      - self-loops
     *      - NaN or infinite probabilities
     *      - probabilities outside [0,1]
     *
     * For malformed input, this implementation returns 0.
     *
     * In a production API, throwing IllegalArgumentException
     * would often be preferable because invalid input is different
     * from a valid graph with no positive-probability path.
     *
     * Time:  O(E)
     * Space: O(1)
     */
    private boolean isValidInput(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (n <= 0 || edges == null || succProb == null) {
            return false;
        }

        if (edges.length != succProb.length) {
            return false;
        }

        if (start < 0 || start >= n) {
            return false;
        }

        if (end < 0 || end >= n) {
            return false;
        }

        for (int index = 0; index < edges.length; index++) {

            int[] edge = edges[index];

            if (edge == null || edge.length != 2) {
                return false;
            }

            int first = edge[0];
            int second = edge[1];

            if (first < 0 || first >= n) {
                return false;
            }

            if (second < 0 || second >= n) {
                return false;
            }

            if (first == second) {
                return false;
            }

            double probability = succProb[index];

            /*
             * Probabilities must be finite and belong to [0,1].
             */
            if (!Double.isFinite(probability)
                    || probability < 0.0
                    || probability > 1.0) {

                return false;
            }
        }

        return true;
    }


    // =================================================================================
    // COMMON HELPER 1: BUILD UNDIRECTED ADJACENCY LIST
    // =================================================================================

    /**
     * Builds an undirected weighted adjacency list.
     *
     * Example:
     *
     *      edges = [[0,1],[1,2]]
     *
     *      succProb = [0.5,0.8]
     *
     * Result:
     *
     *      graph[0] = [(1,0.5)]
     *
     *      graph[1] = [(0,0.5),(2,0.8)]
     *
     *      graph[2] = [(1,0.8)]
     *
     *
     * IMPORTANT:
     *
     * Every undirected edge must be inserted TWICE.
     *
     *      first -> second
     *
     *      second -> first
     *
     *
     * TIME:
     *
     *      O(V + E)
     *
     * SPACE:
     *
     *      O(V + E)
     */
    private List<List<ProbabilityEdge>> buildAdjacencyList(
            int n,
            int[][] edges,
            double[] succProb
    ) {

        List<List<ProbabilityEdge>> graph =
                new ArrayList<>(n);

        /*
         * Initialize an empty adjacency list for every node.
         */
        for (int node = 0; node < n; node++) {

            graph.add(new ArrayList<>());
        }

        /*
         * Add every undirected edge in both directions.
         */
        for (int index = 0; index < edges.length; index++) {

            int first = edges[index][0];

            int second = edges[index][1];

            double probability = succProb[index];

            /*
             * first -> second
             */
            graph.get(first).add(
                    new ProbabilityEdge(second, probability)
            );

            /*
             * second -> first
             */
            graph.get(second).add(
                    new ProbabilityEdge(first, probability)
            );
        }

        return graph;
    }


    // =================================================================================
    // COMMON HELPER 2: BUILD UNDIRECTED EDGE LIST
    // =================================================================================

    /**
     * Creates one entry per undirected edge.
     *
     * Used by maximum-product Bellman-Ford.
     *
     * Unlike the adjacency list, we store each undirected edge only once.
     *
     * During relaxation, we process both directions explicitly.
     *
     * TIME:
     *
     *      O(E)
     *
     * SPACE:
     *
     *      O(E)
     */
    private List<UndirectedEdge> buildUndirectedEdgeList(
            int[][] edges,
            double[] succProb
    ) {

        List<UndirectedEdge> edgeList =
                new ArrayList<>(edges.length);

        for (int index = 0; index < edges.length; index++) {

            edgeList.add(
                    new UndirectedEdge(
                            edges[index][0],
                            edges[index][1],
                            succProb[index]
                    )
            );
        }

        return edgeList;
    }


    // =================================================================================
    // APPROACH 1: DFS - BRUTE FORCE
    // =================================================================================

    /**
     * Maximum-probability path using brute-force DFS.
     *
     *
     * IDEA:
     *
     * Enumerate all simple paths from start to end.
     *
     * Maintain:
     *
     *      currentProbability
     *
     * The probability of the path explored so far.
     *
     *      bestProbability
     *
     * The best complete path probability found so far.
     *
     *
     * IMPORTANT:
     *
     * We use onCurrentPath[] rather than a permanent visited[].
     *
     * This is necessary because different independent paths may
     * visit the same intermediate node.
     *
     *
     * PRUNING:
     *
     * Since every future edge probability is <= 1:
     *
     *      Maximum achievable final probability
     *          <= currentProbability
     *
     * If:
     *
     *      currentProbability <= bestProbability
     *
     * This branch cannot improve the best answer.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V!) upper bound for a dense graph.
     *
     *      More precisely, proportional to the number of simple
     *      paths explored.
     *
     * SPACE COMPLEXITY:
     *
     *      Graph: O(V + E)
     *      Recursion: O(V)
     *      Current path: O(V)
     *
     *      Total: O(V + E)
     *
     *
     * EDUCATIONAL SOLUTION ONLY.
     */
    public double maxProbabilityDfsBruteForce(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (!isValidInput(n, edges, succProb, start, end)) {
            return 0.0;
        }

        /*
         * Generalized edge case.
         *
         * The probability of reaching the current position from
         * itself without traversing an edge is 1.
         *
         * LeetCode guarantees start != end.
         */
        if (start == end) {
            return 1.0;
        }

        List<List<ProbabilityEdge>> graph =
                buildAdjacencyList(n, edges, succProb);

        /*
         * Prevent revisiting vertices within the current DFS path.
         */
        boolean[] onCurrentPath = new boolean[n];

        /*
         * Mutable holder for the best completed probability.
         */
        double[] bestProbability = {0.0};

        /*
         * Start with probability 1 because no edge has been traversed.
         */
        dfsFindMaximumProbability(
                start,
                end,
                1.0,
                graph,
                onCurrentPath,
                bestProbability
        );

        return bestProbability[0];
    }


    /**
     * Recursive brute-force DFS helper.
     *
     * currentNode:
     *      Current vertex.
     *
     * currentProbability:
     *      Product of probabilities along the current path.
     *
     * onCurrentPath:
     *      Prevents cycles on the current recursion path.
     *
     * bestProbability:
     *      Maximum probability of all complete paths found so far.
     */
    private void dfsFindMaximumProbability(
            int currentNode,
            int end,
            double currentProbability,
            List<List<ProbabilityEdge>> graph,
            boolean[] onCurrentPath,
            double[] bestProbability
    ) {

        /*
         * BASE CASE:
         *
         * Destination reached.
         *
         * Update the maximum probability.
         */
        if (currentNode == end) {

            bestProbability[0] = Math.max(
                    bestProbability[0],
                    currentProbability
            );

            return;
        }

        /*
         * PRUNING:
         *
         * No future edge can increase the current probability.
         *
         * Therefore, if the current probability is already
         * less than or equal to the best complete answer,
         * this branch cannot improve the result.
         */
        if (currentProbability <= bestProbability[0]) {
            return;
        }

        /*
         * Mark the current vertex as part of this path.
         */
        onCurrentPath[currentNode] = true;

        /*
         * Explore all outgoing/adjacent edges.
         */
        for (ProbabilityEdge edge : graph.get(currentNode)) {

            /*
             * An already visited vertex would create a cycle.
             */
            if (onCurrentPath[edge.to()]) {
                continue;
            }

            /*
             * Extend the path by multiplying the edge probability.
             */
            double candidateProbability =
                    currentProbability * edge.probability();

            /*
             * Recursive exploration.
             */
            dfsFindMaximumProbability(
                    edge.to(),
                    end,
                    candidateProbability,
                    graph,
                    onCurrentPath,
                    bestProbability
            );
        }

        /*
         * BACKTRACKING:
         *
         * Other independent paths must be allowed to use this node.
         */
        onCurrentPath[currentNode] = false;
    }


    // =================================================================================
    // APPROACH 2: BELLMAN-FORD - MAXIMUM PRODUCT RELAXATION
    // =================================================================================

    /**
     * Bellman-Ford adapted for maximum-probability paths.
     *
     *
     * NORMAL BELLMAN-FORD:
     *
     *      candidateDistance = distance[u] + weight
     *
     *      Update when candidateDistance is smaller.
     *
     *
     * MAXIMUM-PROBABILITY VERSION:
     *
     *      candidateProbability =
     *
     *          bestProbability[u] * edgeProbability
     *
     *      Update when candidateProbability is larger.
     *
     *
     * INITIALIZATION:
     *
     *      bestProbability[start] = 1.0
     *
     *      bestProbability[other nodes] = 0.0
     *
     *
     * WHY V-1 PASSES?
     *
     * Since every edge probability is <= 1, an optimal path
     * can be represented as a simple path.
     *
     * A simple path contains at most V-1 edges.
     *
     * Repeated edge relaxation therefore discovers an optimal
     * probability using at most V-1 rounds.
     *
     *
     * IMPORTANT:
     *
     * The graph is undirected.
     *
     * For every input edge (u,v), relax:
     *
     *      u -> v
     *
     * AND:
     *
     *      v -> u
     *
     *
     * EARLY TERMINATION:
     *
     * If an entire pass produces no improvements, stop.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V * E)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V + E)
     *
     *
     * WHY NOT THE FINAL SOLUTION?
     *
     * Dijkstra can solve this problem in:
     *
     *      O((V + E) log V)
     *
     * Bellman-Ford is useful as an alternative relaxation pattern,
     * but is less efficient here.
     */
    public double maxProbabilityBellmanFord(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (!isValidInput(n, edges, succProb, start, end)) {
            return 0.0;
        }

        if (start == end) {
            return 1.0;
        }

        List<UndirectedEdge> edgeList =
                buildUndirectedEdgeList(edges, succProb);

        /*
         * Zero means no positive-probability path has been found yet.
         *
         * Source probability is 1.
         */
        double[] bestProbability = new double[n];

        bestProbability[start] = 1.0;

        /*
         * At most n-1 relaxation passes.
         */
        for (int pass = 1; pass <= n - 1; pass++) {

            boolean updated = false;

            /*
             * Relax every undirected edge in both directions.
             */
            for (UndirectedEdge edge : edgeList) {

                int first = edge.first();

                int second = edge.second();

                double probability = edge.probability();

                /*
                 * Direction 1:
                 *
                 *      first -> second
                 */
                if (bestProbability[first] > 0.0) {

                    double candidateProbability =
                            bestProbability[first] * probability;

                    if (candidateProbability > bestProbability[second]) {

                        bestProbability[second] = candidateProbability;

                        updated = true;
                    }
                }

                /*
                 * Direction 2:
                 *
                 *      second -> first
                 */
                if (bestProbability[second] > 0.0) {

                    double candidateProbability =
                            bestProbability[second] * probability;

                    if (candidateProbability > bestProbability[first]) {

                        bestProbability[first] = candidateProbability;

                        updated = true;
                    }
                }
            }

            /*
             * No improvement during this pass.
             *
             * Further relaxation cannot improve any result.
             */
            if (!updated) {
                break;
            }
        }

        /*
         * If end is unreachable, its probability remains zero.
         *
         * This also correctly handles paths whose total probability
         * is zero.
         */
        return bestProbability[end];
    }


    // =================================================================================
    // APPROACH 3: DIJKSTRA - MAX HEAP + LAZY INSERTION
    // =================================================================================

    /**
     * RECOMMENDED SOLUTION.
     *
     * Maximum-probability Dijkstra using a max-heap.
     *
     *
     * MAIN IDEA:
     *
     * Always process the node with the HIGHEST known probability.
     *
     *
     * DATA STRUCTURES:
     *
     *      List<List<ProbabilityEdge>> graph
     *
     *      double[] bestProbability
     *
     *      PriorityQueue<ProbabilityState> maxHeap
     *
     *
     * INITIALIZATION:
     *
     *      bestProbability[start] = 1.0
     *
     *      Other probabilities = 0.0
     *
     *      maxHeap = [(start, 1.0)]
     *
     *
     * RELAXATION:
     *
     *      candidateProbability =
     *
     *          currentProbability * edgeProbability
     *
     *      if (candidateProbability > bestProbability[nextNode])
     *
     *          bestProbability[nextNode] = candidateProbability
     *
     *          maxHeap.offer(nextNode, candidateProbability)
     *
     *
     * WHY MAX HEAP?
     *
     * Standard Dijkstra:
     *
     *      Poll smallest distance.
     *
     * Maximum-probability Dijkstra:
     *
     *      Poll largest probability.
     *
     *
     * WHY IS THIS CORRECT?
     *
     * Every edge probability is <= 1.
     *
     * Therefore, moving to another node cannot increase the
     * current path probability.
     *
     * When we remove the highest-probability node from the heap,
     * no unexplored path can later produce a better probability
     * for that node.
     *
     * This is the maximum-product counterpart of Dijkstra's
     * greedy property.
     *
     *
     * WHY CHECK STALE ENTRIES?
     *
     * Java PriorityQueue does not support directly updating
     * an existing entry's priority.
     *
     * We insert a new improved entry.
     *
     * Old entries remain in the heap.
     *
     * When polling:
     *
     *      if (state.probability() != bestProbability[state.node()])
     *
     *      skip it.
     *
     * This is LAZY INSERTION.
     *
     *
     * WHY STRICTLY GREATER THAN?
     *
     * Use:
     *
     *      candidateProbability > bestProbability[nextNode]
     *
     * Not:
     *
     *      candidateProbability >= bestProbability[nextNode]
     *
     * Equal probability does not improve the result.
     *
     * This is especially important with probability-1 cycles.
     *
     * Example:
     *
     *      0 --1.0-- 1
     *
     *      0 -> 1 -> 0 -> 1 -> ...
     *
     * If we enqueue equal probabilities repeatedly, we may
     * generate unnecessary duplicate states.
     *
     *
     * WHY RETURN WHEN END IS POLLED?
     *
     * The max-heap processes the highest achievable probability
     * first.
     *
     * Since further transitions cannot increase probability,
     * the first valid extraction of end is optimal.
     *
     *
     * ZERO-PROBABILITY EDGES:
     *
     * If:
     *
     *      candidateProbability = 0
     *
     * Then:
     *
     *      candidateProbability > bestProbability[nextNode]
     *
     * is false because the default value is also zero.
     *
     * We do not need to enqueue that state.
     *
     * The final answer remains zero if no positive-probability
     * route exists.
     *
     *
     * TIME COMPLEXITY:
     *
     *      Graph construction:
     *
     *          O(V + E)
     *
     *      Dijkstra:
     *
     *          O((V + E) log V)
     *
     *      Total:
     *
     *          O((V + E) log V)
     *
     * SPACE COMPLEXITY:
     *
     *      Graph:                 O(V + E)
     *      Best probability:      O(V)
     *      Priority queue:        O(E) lazy entries.
     *
     *      Total:
     *
     *          O(V + E)
     */
    public double maxProbabilityDijkstra(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (!isValidInput(n, edges, succProb, start, end)) {
            return 0.0;
        }

        /*
         * Generalized base case.
         *
         * Empty path has probability 1.
         */
        if (start == end) {
            return 1.0;
        }

        /*
         * Step 1:
         *
         * Build the undirected weighted graph.
         */
        List<List<ProbabilityEdge>> graph =
                buildAdjacencyList(n, edges, succProb);

        /*
         * Step 2:
         *
         * bestProbability[node] stores the best probability
         * discovered from start to node.
         *
         * Default value:
         *
         *      0.0
         *
         * This represents:
         *
         *      No positive-probability path discovered yet.
         */
        double[] bestProbability = new double[n];

        /*
         * Step 3:
         *
         * Construct a MAX HEAP.
         *
         * Java PriorityQueue is a min-heap by default.
         *
         * Reverse the probability comparator to poll the
         * largest probability first.
         */
        Comparator<ProbabilityState> maxHeapComparator =
                Comparator.comparingDouble(
                                ProbabilityState::probability
                        )
                        .reversed()
                        .thenComparingInt(
                                ProbabilityState::node
                        );

        PriorityQueue<ProbabilityState> maxHeap =
                new PriorityQueue<>(maxHeapComparator);

        /*
         * Starting node:
         *
         *      Probability = 1.0
         *
         * No edge has been traversed yet.
         */
        bestProbability[start] = 1.0;

        maxHeap.offer(
                new ProbabilityState(start, 1.0)
        );

        /*
         * Step 4:
         *
         * Process nodes in descending probability order.
         */
        while (!maxHeap.isEmpty()) {

            /*
             * Remove the state with the highest probability.
             */
            ProbabilityState currentState = maxHeap.poll();

            int currentNode = currentState.node();

            double currentProbability = currentState.probability();

            /*
             * Step 5:
             *
             * STALE ENTRY CHECK.
             *
             * If a better probability was discovered after this
             * entry was inserted, skip the outdated entry.
             *
             * Double.compare is used instead of an approximate
             * comparison because this value is the exact stored
             * double snapshot assigned to bestProbability.
             */
            if (Double.compare(
                    currentProbability,
                    bestProbability[currentNode]
            ) != 0) {

                continue;
            }

            /*
             * Step 6:
             *
             * Early termination.
             *
             * The destination has been removed from the max-heap
             * using its current best probability.
             *
             * Its probability is therefore optimal.
             */
            if (currentNode == end) {
                return currentProbability;
            }

            /*
             * Step 7:
             *
             * Explore all neighbors.
             */
            for (ProbabilityEdge edge : graph.get(currentNode)) {

                int nextNode = edge.to();

                double edgeProbability = edge.probability();

                /*
                 * Step 8:
                 *
                 * Calculate the probability of reaching nextNode
                 * through currentNode.
                 *
                 * Path probability = product of edge probabilities.
                 */
                double candidateProbability =
                        currentProbability * edgeProbability;

                /*
                 * Step 9:
                 *
                 * RELAXATION.
                 *
                 * Update only if we have discovered a BETTER
                 * success probability.
                 */
                if (candidateProbability > bestProbability[nextNode]) {

                    bestProbability[nextNode] = candidateProbability;

                    /*
                     * Step 10:
                     *
                     * Insert the improved state.
                     *
                     * We do not remove the older state.
                     *
                     * It will be ignored later using the stale-entry check.
                     */
                    maxHeap.offer(
                            new ProbabilityState(
                                    nextNode,
                                    candidateProbability
                            )
                    );
                }
            }
        }

        /*
         * The max-heap became empty.
         *
         * If a positive-probability path to end existed,
         * it would have been discovered.
         *
         * Therefore, the best probability is zero.
         *
         * This includes:
         *
         *      1. No path exists.
         *      2. Every possible path has probability zero.
         */
        return 0.0;
    }


    // =================================================================================
    // APPROACH 4: DIJKSTRA - MAX HEAP + FINALIZED ARRAY
    // =================================================================================

    /**
     * Alternative implementation of maximum-probability Dijkstra.
     *
     * DIFFERENCE FROM THE PREVIOUS IMPLEMENTATION:
     *
     * Instead of relying only on stale-entry checks, we explicitly
     * maintain:
     *
     *      boolean[] finalized
     *
     *
     * WHEN IS A NODE FINALIZED?
     *
     * When it is removed from the max-heap for the first time
     * with its current best probability.
     *
     * After that:
     *
     *      Its maximum probability is known.
     *
     *
     * PROCESS:
     *
     *      1. Poll maximum-probability node.
     *      2. Skip if already finalized.
     *      3. Skip if stale.
     *      4. Mark finalized.
     *      5. Return if destination.
     *      6. Relax neighbors.
     *
     *
     * WHY IS THIS VALID?
     *
     * The greedy property of maximum-product Dijkstra guarantees
     * that a valid maximum-heap extraction finalizes that node.
     *
     *
     * COMPLEXITY:
     *
     *      Time:  O((V + E) log V)
     *      Space: O(V + E)
     *
     *
     * INTERVIEW:
     *
     * Both variants are valid.
     *
     * The lazy-entry version above is sufficient.
     *
     * The finalized-array variant makes the concept of
     * finalization explicit.
     */
    public double maxProbabilityDijkstraWithVisited(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (!isValidInput(n, edges, succProb, start, end)) {
            return 0.0;
        }

        if (start == end) {
            return 1.0;
        }

        List<List<ProbabilityEdge>> graph =
                buildAdjacencyList(n, edges, succProb);

        double[] bestProbability = new double[n];

        boolean[] finalized = new boolean[n];

        PriorityQueue<ProbabilityState> maxHeap =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                        ProbabilityState::probability
                                )
                                .reversed()
                );

        bestProbability[start] = 1.0;

        maxHeap.offer(
                new ProbabilityState(start, 1.0)
        );

        while (!maxHeap.isEmpty()) {

            ProbabilityState currentState = maxHeap.poll();

            int currentNode = currentState.node();

            double currentProbability = currentState.probability();

            /*
             * Already finalized?
             */
            if (finalized[currentNode]) {
                continue;
            }

            /*
             * Ignore stale entries.
             */
            if (Double.compare(
                    currentProbability,
                    bestProbability[currentNode]
            ) != 0) {

                continue;
            }

            /*
             * The maximum probability for this node is finalized.
             */
            finalized[currentNode] = true;

            /*
             * Destination reached optimally.
             */
            if (currentNode == end) {
                return currentProbability;
            }

            for (ProbabilityEdge edge : graph.get(currentNode)) {

                int nextNode = edge.to();

                /*
                 * A finalized node cannot be improved.
                 */
                if (finalized[nextNode]) {
                    continue;
                }

                double candidateProbability =
                        currentProbability * edge.probability();

                if (candidateProbability > bestProbability[nextNode]) {

                    bestProbability[nextNode] = candidateProbability;

                    maxHeap.offer(
                            new ProbabilityState(
                                    nextNode,
                                    candidateProbability
                            )
                    );
                }
            }
        }

        return 0.0;
    }


    // =================================================================================
    // APPROACH 5: DIJKSTRA - LOGARITHMIC TRANSFORMATION
    // =================================================================================

    /**
     * Maximum probability using ordinary MINIMUM-DISTANCE Dijkstra.
     *
     * This is a mathematically important alternative.
     *
     *
     * TRANSFORMATION:
     *
     * Original objective:
     *
     *      MAXIMIZE:
     *
     *          p1 * p2 * p3 * ... * pk
     *
     *
     * Apply negative logarithm:
     *
     *      -log(p1 * p2 * ... * pk)
     *
     *      = -log(p1) - log(p2) - ... - log(pk)
     *
     *
     * Transform every edge:
     *
     *      transformedWeight = -log(edgeProbability)
     *
     *
     * Now the problem becomes:
     *
     *      MINIMIZE SUM OF TRANSFORMED EDGE WEIGHTS.
     *
     * All transformed weights are non-negative because:
     *
     *      0 < probability <= 1
     *
     * Therefore:
     *
     *      -log(probability) >= 0
     *
     *
     * STANDARD DIJKSTRA:
     *
     *      minDistance[start] = 0
     *
     *      Other distances = INFINITY
     *
     *      Min-heap ordered by transformed cost.
     *
     *
     * ZERO-PROBABILITY EDGES:
     *
     *      -log(0) = INFINITY
     *
     * Skip those edges.
     *
     * A path containing a zero-probability edge has total probability 0.
     *
     * Such a path is not needed to find a positive-probability optimum.
     *
     *
     * RECOVER ORIGINAL PROBABILITY:
     *
     *      transformedDistance = -log(originalProbability)
     *
     * Therefore:
     *
     *      originalProbability =
     *
     *          exp(-transformedDistance)
     *
     *      return Math.exp(-shortestCost)
     *
     *
     * WHY WOULD WE USE THIS?
     *
     * Multiplying many very small probabilities can cause
     * floating-point underflow.
     *
     * Working with logarithms changes repeated multiplication
     * into addition, which can make comparisons more stable.
     *
     * However, the final probability itself may still underflow
     * when converted back to double.
     *
     *
     * COMPLEXITY:
     *
     *      Time:  O((V + E) log V)
     *      Space: O(V + E)
     */
    public double maxProbabilityDijkstraLogarithmic(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (!isValidInput(n, edges, succProb, start, end)) {
            return 0.0;
        }

        if (start == end) {
            return 1.0;
        }

        List<List<ProbabilityEdge>> graph =
                buildAdjacencyList(n, edges, succProb);

        /*
         * Minimum transformed cost from start to every node.
         *
         * Infinity means no positive-probability path is known.
         */
        double[] minimumCost = new double[n];

        Arrays.fill(minimumCost, Double.POSITIVE_INFINITY);

        /*
         * Ordinary min-heap.
         */
        PriorityQueue<CostState> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingDouble(CostState::cost)
                                .thenComparingInt(CostState::node)
                );

        /*
         * Source has zero transformed cost.
         *
         * -log(1) = 0
         */
        minimumCost[start] = 0.0;

        minHeap.offer(
                new CostState(start, 0.0)
        );

        while (!minHeap.isEmpty()) {

            CostState currentState = minHeap.poll();

            int currentNode = currentState.node();

            double currentCost = currentState.cost();

            /*
             * Skip stale entries.
             */
            if (Double.compare(
                    currentCost,
                    minimumCost[currentNode]
            ) != 0) {

                continue;
            }

            /*
             * Destination finalized.
             *
             * Recover the original maximum probability.
             */
            if (currentNode == end) {

                return Math.exp(-currentCost);
            }

            for (ProbabilityEdge edge : graph.get(currentNode)) {

                int nextNode = edge.to();

                double edgeProbability = edge.probability();

                /*
                 * Probability zero corresponds to infinite transformed
                 * cost.
                 *
                 * Ignore it.
                 */
                if (edgeProbability == 0.0) {
                    continue;
                }

                /*
                 * Transform multiplicative probability into additive cost.
                 */
                double transformedEdgeCost =
                        -Math.log(edgeProbability);

                double candidateCost =
                        currentCost + transformedEdgeCost;

                /*
                 * Standard Dijkstra relaxation:
                 *
                 * We MINIMIZE transformed cost.
                 */
                if (candidateCost < minimumCost[nextNode]) {

                    minimumCost[nextNode] = candidateCost;

                    minHeap.offer(
                            new CostState(
                                    nextNode,
                                    candidateCost
                            )
                    );
                }
            }
        }

        /*
         * No positive-probability path exists.
         */
        return 0.0;
    }


    // =================================================================================
    // APPROACH 6: FLOYD-WARSHALL - MAXIMUM PRODUCT
    // =================================================================================

    /**
     * All-pairs maximum-probability path algorithm.
     *
     * This is the max-product counterpart of Floyd-Warshall.
     *
     *
     * DATA STRUCTURE:
     *
     *      double[][] bestProbability
     *
     * Meaning:
     *
     *      bestProbability[i][j] =
     *
     *          Maximum probability of reaching j from i.
     *
     *
     * INITIALIZATION:
     *
     *      bestProbability[i][i] = 1.0
     *
     *      Direct edges contain their given probabilities.
     *
     *      Non-existing edges remain 0.0.
     *
     * Because the graph is undirected:
     *
     *      bestProbability[a][b] = probability
     *
     *      bestProbability[b][a] = probability
     *
     *
     * TRANSITION:
     *
     * For every intermediate node:
     *
     *      candidateProbability =
     *
     *          bestProbability[from][intermediate]
     *          *
     *          bestProbability[intermediate][to]
     *
     * Then:
     *
     *      bestProbability[from][to] =
     *
     *          max(
     *              existingProbability,
     *              candidateProbability
     *          )
     *
     *
     * WHY?
     *
     * An optimal path from from to to either:
     *
     *      - Does not pass through intermediate.
     *
     *      - Passes through intermediate.
     *
     * We choose the better probability.
     *
     *
     * TIME:
     *
     *      O(V^3)
     *
     * SPACE:
     *
     *      O(V^2)
     *
     *
     * IMPORTANT:
     *
     * n can be as large as 10^4.
     *
     * An O(n^3) algorithm is not suitable for this problem.
     *
     * This is useful as an educational all-pairs graph variant only.
     */
    public double maxProbabilityFloydWarshall(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        if (!isValidInput(n, edges, succProb, start, end)) {
            return 0.0;
        }

        if (start == end) {
            return 1.0;
        }

        /*
         * Default values are zero.
         *
         * Zero represents no positive-probability path discovered.
         */
        double[][] bestProbability =
                new double[n][n];

        /*
         * Empty path has probability 1.
         */
        for (int node = 0; node < n; node++) {

            bestProbability[node][node] = 1.0;
        }

        /*
         * Initialize undirected direct edges.
         */
        for (int index = 0; index < edges.length; index++) {

            int first = edges[index][0];

            int second = edges[index][1];

            double probability = succProb[index];

            bestProbability[first][second] = Math.max(
                    bestProbability[first][second],
                    probability
            );

            bestProbability[second][first] = Math.max(
                    bestProbability[second][first],
                    probability
            );
        }

        /*
         * Floyd-Warshall:
         *
         * Consider every node as a possible intermediate.
         */
        for (int intermediate = 0; intermediate < n; intermediate++) {

            for (int from = 0; from < n; from++) {

                /*
                 * If from cannot reach intermediate with positive
                 * probability, no useful path can pass through it.
                 */
                if (bestProbability[from][intermediate] == 0.0) {
                    continue;
                }

                for (int to = 0; to < n; to++) {

                    /*
                     * If intermediate cannot reach to with positive
                     * probability, no useful path exists through it.
                     */
                    if (bestProbability[intermediate][to] == 0.0) {
                        continue;
                    }

                    double candidateProbability =
                            bestProbability[from][intermediate]
                                    * bestProbability[intermediate][to];

                    /*
                     * Keep the maximum probability.
                     */
                    if (candidateProbability >
                            bestProbability[from][to]) {

                        bestProbability[from][to] =
                                candidateProbability;
                    }
                }
            }
        }

        return bestProbability[start][end];
    }


    // =================================================================================
    // 15. LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode expected method signature:
     *
     *      public double maxProbability(
     *          int n,
     *          int[][] edges,
     *          double[] succProb,
     *          int start,
     *          int end
     *      )
     *
     *
     * RECOMMENDED SOLUTION:
     *
     *      Dijkstra using a MAX HEAP.
     *
     *
     * WHY?
     *
     *      1. We need one source-to-destination result.
     *
     *      2. Every probability is between zero and one.
     *
     *      3. Extending a path cannot increase its probability.
     *
     *      4. Therefore, the maximum-probability version of
     *         Dijkstra is applicable.
     *
     *      5. We can stop when the destination is removed
     *         from the max-heap with its current best entry.
     *
     *
     * TIME:
     *
     *      O((V + E) log V)
     *
     * SPACE:
     *
     *      O(V + E)
     */
    public double maxProbability(
            int n,
            int[][] edges,
            double[] succProb,
            int start,
            int end
    ) {

        return maxProbabilityDijkstra(
                n,
                edges,
                succProb,
                start,
                end
        );
    }


    // =================================================================================
    // 16. EXAMPLES AND DRY RUNS
    // =================================================================================

    /*
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 1: TWO POSSIBLE PATHS
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 3
     *
     *      edges = {
     *          {0, 1},
     *          {1, 2},
     *          {0, 2}
     *      };
     *
     *      succProb = {
     *          0.5,
     *          0.5,
     *          0.2
     *      };
     *
     *      start = 0
     *      end = 2
     *
     *
     * GRAPH:
     *
     *          0 -------0.5------- 1
     *           \                 /
     *            \               /
     *             0.2         0.5
     *               \         /
     *                  2
     *
     *
     * PATH A:
     *
     *      0 -> 1 -> 2
     *
     *      Probability:
     *
     *          0.5 * 0.5 = 0.25
     *
     *
     * PATH B:
     *
     *      0 -> 2
     *
     *      Probability:
     *
     *          0.2
     *
     *
     * ANSWER:
     *
     *      max(0.25, 0.20) = 0.25
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 2: DIRECT PATH IS BETTER
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 3
     *
     *      edges = {
     *          {0, 1},
     *          {1, 2},
     *          {0, 2}
     *      };
     *
     *      succProb = {
     *          0.5,
     *          0.5,
     *          0.3
     *      };
     *
     *      start = 0
     *      end = 2
     *
     *
     * PATH A:
     *
     *      0 -> 1 -> 2
     *
     *      Probability = 0.5 * 0.5 = 0.25
     *
     *
     * PATH B:
     *
     *      0 -> 2
     *
     *      Probability = 0.3
     *
     *
     * ANSWER:
     *
     *      max(0.25, 0.30) = 0.30
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 3: NO PATH
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 3
     *
     *      edges = {
     *          {0, 1}
     *      };
     *
     *      succProb = {
     *          0.5
     *      };
     *
     *      start = 0
     *      end = 2
     *
     * GRAPH:
     *
     *      0 ----0.5---- 1       2
     *
     * Node 2 is disconnected.
     *
     * ANSWER:
     *
     *      0.0
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 4: ZERO-PROBABILITY EDGE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 3
     *
     *      edges = {
     *          {0, 1},
     *          {1, 2},
     *          {0, 2}
     *      };
     *
     *      succProb = {
     *          0.0,
     *          0.9,
     *          0.3
     *      };
     *
     *      start = 0
     *      end = 2
     *
     *
     * PATH A:
     *
     *      0 -> 1 -> 2
     *
     *      Probability = 0.0 * 0.9 = 0.0
     *
     *
     * PATH B:
     *
     *      0 -> 2
     *
     *      Probability = 0.3
     *
     *
     * ANSWER:
     *
     *      0.3
     *
     *
     * IMPORTANT:
     *
     * Dijkstra must handle zero-probability edges correctly.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 5: ALL PATHS HAVE ZERO PROBABILITY
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 3
     *
     *      edges = {
     *          {0, 1},
     *          {1, 2}
     *      };
     *
     *      succProb = {
     *          0.0,
     *          0.8
     *      };
     *
     *      start = 0
     *      end = 2
     *
     *
     * The only path has:
     *
     *      0.0 * 0.8 = 0.0
     *
     * Answer = 0.0
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 6: PROBABILITY ONE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 3
     *
     *      edges = {
     *          {0, 1},
     *          {1, 2},
     *          {0, 2}
     *      };
     *
     *      succProb = {
     *          1.0,
     *          1.0,
     *          0.5
     *      };
     *
     *
     * PATH A:
     *
     *      0 -> 1 -> 2
     *
     *      Probability = 1.0 * 1.0 = 1.0
     *
     *
     * PATH B:
     *
     *      0 -> 2
     *
     *      Probability = 0.5
     *
     *
     * ANSWER = 1.0
     *
     *
     * IMPORTANT:
     *
     * Probability-1 cycles do not improve a path.
     *
     * Strict relaxation prevents unnecessary repeated heap entries.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 7: MULTIPLE PATHS
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      n = 4
     *
     *      edges = {
     *          {0, 1},
     *          {1, 3},
     *          {0, 2},
     *          {2, 3}
     *      };
     *
     *      succProb = {
     *          0.9,
     *          0.9,
     *          0.8,
     *          0.8
     *      };
     *
     *      start = 0
     *      end = 3
     *
     *
     * PATH A:
     *
     *      0 -> 1 -> 3
     *
     *      0.9 * 0.9 = 0.81
     *
     *
     * PATH B:
     *
     *      0 -> 2 -> 3
     *
     *      0.8 * 0.8 = 0.64
     *
     *
     * ANSWER = 0.81
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 8: SOURCE EQUALS DESTINATION
     * ---------------------------------------------------------------------------------
     *
     * The LeetCode constraints guarantee start != end.
     *
     * However, in a generalized version:
     *
     *      start = end
     *
     * The empty path has probability 1.
     *
     * Answer = 1.0
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 9: NULL INPUT
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      edges = null
     *
     * Defensive validation returns:
     *
     *      0.0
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
     *      n = 3
     *      edges = {}
     *      succProb = {}
     *      start = 0
     *      end = 2
     *
     * There are no connections.
     *
     * Answer = 0.0
     *
     *
     * =====================================================================================
     * 17. IMPORTANT EDGE-CASE CHECKLIST
     * =====================================================================================
     *
     *      [x] Start and end are directly connected.
     *
     *      [x] Multiple possible paths.
     *
     *      [x] Direct path has lower probability.
     *
     *      [x] Indirect path has higher probability.
     *
     *      [x] Disconnected destination.
     *
     *      [x] Zero-probability edges.
     *
     *      [x] Probability-one edges.
     *
     *      [x] Multiple paths reaching the same node.
     *
     *      [x] Cycles.
     *
     *      [x] Probability-one cycles.
     *
     *      [x] Paths with very small probabilities.
     *
     *      [x] Empty edge list.
     *
     *      [x] Null arrays.
     *
     *      [x] Source equals destination in generalized input.
     *
     *
     * =====================================================================================
     * 18. WHY MAX-PROBABILITY DIJKSTRA IS CORRECT
     * =====================================================================================
     *
     * This is the most important correctness concept to understand.
     *
     *
     * STEP 1:
     *
     * Every edge probability satisfies:
     *
     *      0 <= p <= 1
     *
     *
     * STEP 2:
     *
     * Extending a path gives:
     *
     *      newProbability = currentProbability * p
     *
     * Since p <= 1:
     *
     *      newProbability <= currentProbability
     *
     *
     * STEP 3:
     *
     * We maintain a max-heap.
     *
     * The node with the largest current probability is processed first.
     *
     *
     * STEP 4:
     *
     * Suppose node u is removed with probability P.
     *
     * Can another unexplored path reach u with probability greater than P?
     *
     * If so, that path must pass through another node v.
     *
     * Because edge probabilities are at most 1:
     *
     *      probability(v) >= probability(path reaching u)
     *
     * Therefore, v would have a priority greater than P.
     *
     * So v would have been processed before u.
     *
     * Its edge to u would already have relaxed u.
     *
     * This contradicts the assumption that u was removed with
     * a non-optimal probability.
     *
     *
     * CONCLUSION:
     *
     * When a node is removed from the max-heap using its current
     * best probability, that probability is final.
     *
     * This is the maximum-product equivalent of Dijkstra's
     * shortest-distance finalization property.
     *
     *
     * =====================================================================================
     * 19. INTERVIEW REASONING: HOW TO DERIVE THE SOLUTION
     * =====================================================================================
     *
     * STEP 1: IDENTIFY THE GRAPH.
     *
     *      Nodes are vertices.
     *
     *      Connections are undirected edges.
     *
     *      Success probabilities are edge weights.
     *
     *
     * STEP 2: IDENTIFY THE PATH COST.
     *
     *      Path probability = product of edge probabilities.
     *
     *
     * STEP 3: IDENTIFY THE OBJECTIVE.
     *
     *      Maximize path probability.
     *
     *
     * STEP 4: CHECK THE EDGE WEIGHT RANGE.
     *
     *      0 <= p <= 1.
     *
     *      Extending a path cannot increase its probability.
     *
     *
     * STEP 5: SELECT THE GREEDY STRATEGY.
     *
     *      Process the node with the highest known probability first.
     *
     *      Use a MAX HEAP.
     *
     *
     * STEP 6: DEFINE THE RELAXATION.
     *
     *      candidate =
     *
     *          bestProbability[current]
     *          *
     *          edgeProbability
     *
     *      Update only if candidate is greater.
     *
     *
     * STEP 7: HANDLE OLD HEAP ENTRIES.
     *
     *      Java PriorityQueue has no decrease-key/increase-key operation.
     *
     *      Use lazy insertion.
     *
     *      Skip stale entries when polling.
     *
     *
     * STEP 8: EARLY TERMINATION.
     *
     *      When the destination is removed from the max-heap
     *      with its current best entry, return its probability.
     *
     *
     * STEP 9: COMPLEXITIES.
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
     * 20. IMPORTANT GRAPH ALGORITHM COMPARISON
     * =====================================================================================
     *
     * PROBLEM OBJECTIVE                  ALGORITHM
     * ----------------------------------------------------------------
     *
     * Shortest path, equal edge costs   BFS
     *
     * Shortest path, weights 0 or 1     0-1 BFS
     *
     * Shortest path, non-negative       Dijkstra
     * additive weights
     *
     * Shortest path, negative weights   Bellman-Ford
     *
     * All-pairs shortest paths          Floyd-Warshall
     *
     * Maximum bottleneck path           Widest-path / modified Dijkstra
     *
     * Maximum product probability       Maximum-product Dijkstra
     *
     *
     * IMPORTANT DISTINCTION:
     *
     * MAXIMUM PRODUCT PATH:
     *
     *      Maximize:
     *
     *          p1 * p2 * p3 * ...
     *
     *
     * MAXIMUM BOTTLENECK PATH:
     *
     *      Maximize:
     *
     *          min(p1, p2, p3, ...)
     *
     * These are NOT the same problem.
     *
     *
     * =====================================================================================
     * 21. JAVA PRIORITY QUEUE BEST PRACTICES
     * =====================================================================================
     *
     * USE RECORDS:
     *
     *      record ProbabilityState(int node, double probability) {}
     *
     * Advantages:
     *
     *      - Immutable state.
     *      - Clear field names.
     *      - Generated accessors.
     *      - No need to repeatedly use int[] or double[].
     *
     *
     * USE COMPARATOR:
     *
     *      Comparator.comparingDouble(
     *          ProbabilityState::probability
     *      ).reversed()
     *
     * Avoid subtraction-based comparison.
     *
     *
     * USE LAZY INSERTION:
     *
     *      When a better probability is discovered, insert a new state.
     *
     *      Do not attempt to mutate the existing heap element.
     *
     *
     * USE STRICT RELAXATION:
     *
     *      candidateProbability > bestProbability[next]
     *
     * This avoids unnecessary equal-probability entries, especially
     * in probability-one cycles.
     *
     *
     * USE DOUBLE:
     *
     *      Probability must be represented using floating-point values.
     *
     * Do not use int or long for probability calculations.
     *
     *
     * =====================================================================================
     * 22. WHICH SOLUTIONS SHOULD YOU PROPOSE IN AN INTERVIEW?
     * =====================================================================================
     *
     * FIRST: BRUTE-FORCE DFS
     *
     *      Explain exhaustive path exploration.
     *
     *      Mention why a current-path visited array is required.
     *
     *      Mention pruning based on probability <= 1.
     *
     *
     * SECOND: MAX-PROBABILITY DIJKSTRA
     *
     *      This should be your main solution.
     *
     *      Explain:
     *
     *          - Undirected adjacency list.
     *          - Maximum probability array.
     *          - Max-heap.
     *          - Multiplication during relaxation.
     *          - Strict improvement.
     *          - Stale-entry checks.
     *          - Early termination.
     *
     *
     * THIRD: LOGARITHMIC TRANSFORMATION
     *
     *      Explain how:
     *
     *          Max(product)
     *
     *      becomes:
     *
     *          Min(sum of -log(probability))
     *
     *      This demonstrates strong mathematical understanding.
     *
     *
     * FOURTH: BELLMAN-FORD
     *
     *      Explain repeated maximum-product relaxation.
     *
     *
     * =====================================================================================
     * 23. FINAL TAKEAWAY
     * =====================================================================================
     *
     * Recognize this pattern:
     *
     *      Graph
     *        +
     *      Single source and destination
     *        +
     *      Maximize product of edge weights
     *        +
     *      Every edge weight belongs to [0,1]
     *                    |
     *                    v
     *          MAX-PROBABILITY DIJKSTRA
     *
     *
     * STANDARD SOLUTION:
     *
     *      Algorithm: Maximum-probability Dijkstra.
     *
     *      Data structure: Adjacency List + Max Heap.
     *
     *      Relaxation:
     *
     *          candidate =
     *              currentProbability * edgeProbability
     *
     *      Update:
     *
     *          candidate > bestProbability[next]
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
     * ADVANCED CONCEPTS TO MASTER:
     *
     *      1. Maximum-product Dijkstra.
     *
     *      2. Greedy finalization with probabilities.
     *
     *      3. Logarithmic transformation.
     *
     *      4. Bellman-Ford maximum-product relaxation.
     *
     *      5. Handling zero-probability edges.
     *
     *      6. Strict relaxation with probability-one cycles.
     *
     *      7. Lazy insertion in Java PriorityQueue.
     *
     *      8. Difference between maximum-product and
     *         maximum-bottleneck paths.
     *
     * =====================================================================================
     */
}
