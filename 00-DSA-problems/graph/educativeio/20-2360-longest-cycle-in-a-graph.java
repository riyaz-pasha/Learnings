/**
 * ============================================================================
 * LONGEST CYCLE IN A GRAPH - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Can a node have a self-loop (an edge pointing to itself)?
 *    -> Why: Establishes the minimum possible cycle length. (Constraint says edges[i] != i, so no self-loops, min cycle length is 2).
 * Q: Are there completely disconnected components in the graph?
 *    -> Why: Confirms we can't just start from node 0 and expect to see everything; we must iterate through all nodes.
 * Q: Is it possible for a node to have NO outgoing edge?
 *    -> Why: Determines if we need to check for null/dead-end pointers. (Constraint says edges[i] == -1 for no edge).
 * Q: Can the graph have multiple independent cycles?
 *    -> Why: Confirms we need to keep a running maximum, not just return the first cycle we find.
 *
 * 
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We are given a directed graph where every node has *at most one* outgoing edge 
 * (a "pseudoforest" or "functional graph"). Because no node splits into two paths, paths can merge, 
 * but they never diverge. We need to find the longest cycle without re-traversing the "tails" 
 * (long chains of nodes leading into a cycle) over and over, which is the binding constraint.
 *
 * Approach 1: Naive Path Tracing (Brute Force)
 * - What I'd naturally try: Start a `while` loop from node 0. Keep track of the path using a `HashSet`. 
 *   If we hit a node already in the set, calculate the cycle length. Clear the set, then move to node 1, 
 *   node 2, etc., and repeat the exact same process.
 * - Why it works: It exhaustively traces the path from every single node until it hits a cycle or a dead end.
 * - Why it's too slow: It repeats massive amounts of work. If 1,000 nodes form a long line that eventually 
 *   flows into a cycle, we will traverse that cycle 1,000 separate times. 
 * - Time Complexity: O(N^2) — because for each of the N nodes, we might traverse up to N nodes before finding a cycle.
 * - Space Complexity: O(N) — because we store up to N nodes in a Set for the current path.
 *
 * Approach 2: Kahn's Algorithm / Topological Peeling (The "Elimination" Method)
 * - What work is being repeated in Brute Force: Tracing paths through nodes that we *already know* cannot 
 *   possibly be part of a cycle (like leaves/starting nodes).
 * - What property removes the bottleneck: In a graph where max out-degree is 1, a node with an in-degree of 0 
 *   is definitively a "tail" — it can NEVER be part of a cycle. If we remove it, the node it points to loses an 
 *   incoming edge. If that node's in-degree drops to 0, it's also a tail. 
 * - What I'd try: Count all in-degrees. Put all nodes with in-degree 0 in a Queue. Process the Queue, decrementing 
 *   neighbor in-degrees and queuing them if they hit 0. When the Queue is empty, the ONLY nodes left with 
 *   in-degrees > 0 are nodes strictly inside cycles! Then, just iterate through them to measure the cycle sizes.
 * - Time Complexity: O(N) — because we calculate in-degrees O(N), process the queue O(N), and measure the remaining cycles O(N).
 * - Space Complexity: O(N) — because we store an `inDegree` array of size N and a Queue that can hold up to N elements.
 * 
 * Approach 3: The Global Timer (The Optimum)
 * - What property improves the bottleneck further: Kahn's algorithm requires 3 separate phases (count degrees, 
 *   peel leaves, measure cycles). We can do this in exactly ONE phase if we can just tell the difference between 
 *   "I hit a cycle on my current walk" vs "I merged into a path from a previous walk".
 * - What I'd try: Maintain a single `time` array and a global `timer`. Iterate through all nodes. When walking a path, 
 *   assign `time[curr] = timer++`. If we hit a node that already has a timestamp, we check: 
 *   Was this timestamp assigned *before* I started my current walk? If yes, it's an old path (no new cycle). 
 *   If no, I just hit my own tail! The cycle length is exactly `timer - time[curr]`.
 * - Time Complexity: O(N) — because the global `timer` only ticks up when we visit a completely new node, 
 *   meaning each of the N nodes is visited and timestamped exactly once.
 * - Space Complexity: O(N) — because we only need a single integer array `time` of size N. No HashMaps, 
 *   no Sets, no Queues, no recursion stack.
 * - Decision: Approach 3 is what I'd write in a 45-minute interview. It is mathematically elegant, incredibly 
 *   fast (pure array lookups), and completely avoids the `StackOverflowError` risks of recursive DFS on large constraints.
 *
 *
 * 3. EDGE CASES
 * ------------------------------------------------
 * - No Cycles: A straight line `0 -> 1 -> 2 -> -1`. Returns -1.
 * - Massive Single Cycle: `0 -> 1 -> 2 ... -> 99999 -> 0`. Fails naive recursive DFS immediately (StackOverflow). 
 *   The Iterative Global Timer handles this perfectly.
 * - Multiple Disjoint Cycles: Graph has a cycle of length 3 and a cycle of length 10. `maxCycle` tracks the 10.
 * - Dead Ends (-1): Checked safely in the `while` loop (`curr != -1`).
 *
 * 
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: "The Functional Graph Merge"
 * Because every node has at most one outgoing edge, two paths can merge, but they can never diverge. 
 * Therefore, if you start a walk and hit a previously visited node, you are entirely done with the current walk. 
 * You either just closed a brand new cycle, or you merged onto a highway you already explored.
 *
 * ASCII Diagram (The Merge vs The Cycle):
 *    0 ---> 1 ---> 2 ---> 3
 *                  ^      |
 *                  |      v
 *                  5 <--- 4
 * 
 * Dry Run (Using Approach 3: Global Timer):
 * edges = [1, 2, 3, 4, 5, 2]
 * init: time = [0,0,0,0,0,0], timer = 1, maxCycle = -1
 * 
 * i = 0 (startTimer = 1)
 * - visit 0: time[0]=1. curr=1
 * - visit 1: time[1]=2. curr=2
 * - visit 2: time[2]=3. curr=3
 * - visit 3: time[3]=4. curr=4
 * - visit 4: time[4]=5. curr=5
 * - visit 5: time[5]=6. curr=2
 * - hit 2! time[2] is 3. 
 * - Check: is 3 >= startTimer(1)? YES! We hit our own path. 
 * - Cycle length = timer(7) - time[2](3) = 4. maxCycle = 4.
 * 
 * i = 1 (startTimer = 7)
 * - time[1] is already 2 (visited). Loop skips.
 *
 * Pitfalls:
 * - Using standard DFS recursion. With N=100,000, a cycle of length 100,000 will result in 100,000 frames 
 *   on the call stack, blowing up the JVM. Always trace functional graphs iteratively.
 * - Using a `HashSet` to track the current path. Clearing/allocating new Sets for every single node iteration 
 *   will trigger massive Garbage Collection overhead and easily Time Limit Exceed.
 *
 * Pattern Recognition: 
 * - When you see: "At most one outgoing edge" or "edges[i]".
 * - Think: Functional Graph. Use Topological Peeling (Kahn's) or a Global Timestamp array to find cycles in O(N).
 * - Transfers to: "Maximum Employees to Be Invited to a Meeting", "Find Closest Node to Given Two Nodes".
 *
 * 
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if a node could have MULTIPLE outgoing edges?
 *  -> The graph is no longer a functional graph. Paths can diverge, meaning a simple timestamp array isn't enough. 
 *     We would need to use Tarjan's Algorithm or Kosaraju's Algorithm to find Strongly Connected Components (SCCs).
 * 
 * F2: How would you return the actual nodes inside the longest cycle, instead of just the length?
 *  -> When a cycle is detected (`time[curr] >= startTimer`), `curr` is guaranteed to be a node inside the cycle. 
 *     We can simply do a `do-while` loop starting from `curr`, following the edges and adding them to a List, 
 *     until we reach `curr` again.
 *
 * F3: What if we want to find the node that leads to the longest cycle in the shortest amount of steps?
 *  -> We would reverse the graph (creating edges from the cycle outward) and run a Multi-Source BFS starting 
 *     simultaneously from all nodes belonging to the longest cycle.
 */

public class LongestCycle {

    /**
     * OPTIMAL APPROACH: Global Timer (Timestamp Array)
     * Time Complexity: O(N) — Every node is visited and assigned a timestamp exactly once.
     * Space Complexity: O(N) — Only one integer array of size N is used. Zero recursion stack.
     */
    public int longestCycle(int[] edges) {
        int n = edges.length;
        
        // `time[i]` stores the exact global tick when node `i` was visited.
        int[] time = new int[n];
        int timer = 1;
        int maxCycle = -1;
        
        for (int i = 0; i < n; i++) {
            // If the node has already been visited in ANY previous walk, skip it.
            if (time[i] > 0) {
                continue;
            }
            
            int curr = i;
            // Record the timer value exactly when this specific walk started.
            // This allows us to distinguish between merging into an old path vs hitting our own tail.
            int startTimer = timer;
            
            // Walk the path until we hit a dead end (-1) or a previously visited node.
            while (curr != -1 && time[curr] == 0) {
                time[curr] = timer++;
                curr = edges[curr];
            }
            
            // If we didn't hit a dead end, we hit a visited node.
            // Was it visited during THIS specific walk?
            if (curr != -1 && time[curr] >= startTimer) {
                // We closed a cycle!
                // The length is the difference between the current time and the time we first saw the node.
                int cycleLength = timer - time[curr];
                maxCycle = Math.max(maxCycle, cycleLength);
            }
        }
        
        return maxCycle;
    }

    /**
     * ALTERNATIVE APPROACH: Kahn's Algorithm (Topological Peeling)
     * Included to demonstrate the elimination technique, which is excellent for handling functional graphs.
     * Time Complexity: O(N)
     * Space Complexity: O(N)
     */
    public int longestCycleKahns(int[] edges) {
        int n = edges.length;
        int[] inDegree = new int[n];
        
        // Step 1: Count in-degrees
        for (int i = 0; i < n; i++) {
            if (edges[i] != -1) {
                inDegree[edges[i]]++;
            }
        }
        
        // Step 2: Peel away the "tails" (nodes with in-degree 0)
        // Note: Using an array as a queue is a fast, lightweight alternative to LinkedList.
        int[] queue = new int[n];
        int head = 0, tail = 0;
        
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue[tail++] = i;
            }
        }
        
        boolean[] visited = new boolean[n];
        while (head < tail) {
            int curr = queue[head++];
            visited[curr] = true; // Mark non-cycle nodes as visited
            
            int next = edges[curr];
            if (next != -1) {
                inDegree[next]--;
                if (inDegree[next] == 0) {
                    queue[tail++] = next;
                }
            }
        }
        
        // Step 3: Anything left unvisited is strictly part of a cycle. Measure them.
        int maxCycle = -1;
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                int curr = i;
                int length = 0;
                
                // Traverse the cycle
                while (!visited[curr]) {
                    visited[curr] = true;
                    curr = edges[curr];
                    length++;
                }
                
                maxCycle = Math.max(maxCycle, length);
            }
        }
        
        return maxCycle;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        LongestCycle solver = new LongestCycle();
        
        System.out.println("--- Testing Longest Cycle in a Graph ---");

        // Test Case 1: Standard Example with a tail and a cycle (From Dry Run)
        // 0 -> 1 -> 2 -> 3 -> 4 -> 5 -> 2 (Cycle 2-3-4-5 is length 4)
        int[] edges1 = {1, 2, 3, 4, 5, 2};
        System.out.println("Test Case 1 (Expected 4): " + solver.longestCycle(edges1));
        
        // Test Case 2: No Cycles (Straight Line to Dead End)
        // 0 -> 1 -> 2 -> -1
        int[] edges2 = {1, 2, -1};
        System.out.println("Test Case 2 (Expected -1): " + solver.longestCycle(edges2));
        
        // Test Case 3: Multiple Disjoint Cycles
        // Cycle 1: 0 -> 1 -> 0 (Length 2)
        // Cycle 2: 2 -> 3 -> 4 -> 2 (Length 3)
        int[] edges3 = {1, 0, 3, 4, 2};
        System.out.println("Test Case 3 (Expected 3): " + solver.longestCycle(edges3));

        // Test Case 4: Merging into a previously visited cycle
        // 0 -> 1 -> 2 -> 0 (Length 3)
        // 3 -> 1 (Tail merging into cycle)
        // 4 -> 3 (Tail merging into tail)
        int[] edges4 = {1, 2, 0, 1, 3};
        System.out.println("Test Case 4 (Expected 3): " + solver.longestCycle(edges4));
        
        // Test Case 5: Verification of Kahn's Alternative implementation
        System.out.println("Test Case 1 via Kahn's (Expected 4): " + solver.longestCycleKahns(edges1));
    }
}












































import java.util.*;

/**
 * Longest Cycle in a Directed Graph
 *
 * ================================================================
 * PROBLEM
 * ================================================================
 *
 * We are given a directed graph represented by:
 *
 *     edges[i] = j
 *
 * This means:
 *
 *     i -> j
 *
 * If:
 *
 *     edges[i] == -1
 *
 * then node `i` has no outgoing edge.
 *
 *
 * Important property:
 * -------------------
 *
 * Every node has AT MOST ONE outgoing edge.
 *
 * For example:
 *
 *     0 -> 1
 *     1 -> 2
 *     2 -> 0
 *
 *     3 -> 4
 *     4 -> -1
 *
 *
 * This type of graph is called a:
 *
 *     Functional Graph
 *
 *
 * We need to find the length of the LONGEST cycle.
 *
 * If there is no cycle:
 *
 *     return -1
 *
 *
 * ================================================================
 * KEY OBSERVATION
 * ================================================================
 *
 * In a normal directed graph, a node can have many outgoing edges.
 *
 * Here every node has at most ONE outgoing edge.
 *
 * Therefore, starting from any node gives us a single chain:
 *
 *
 *     A -> B -> C -> D -> ...
 *
 *
 * Eventually one of two things happens:
 *
 *     1. We reach -1
 *
 *             A -> B -> C -> -1
 *
 *
 *     2. We reach a node we have already seen.
 *
 *             A -> B -> C
 *                  ^    |
 *                  |____|
 *
 *
 * If we reach a node that appeared DURING THE CURRENT TRAVERSAL,
 * then we found a cycle.
 *
 *
 * ================================================================
 * IMPORTANT: GLOBAL VISITED VS CURRENT PATH
 * ================================================================
 *
 * This is the most important concept in this problem.
 *
 *
 * Suppose:
 *
 *     0 -> 1 -> 2 -> 3 -> 1
 *
 *
 * Starting from 0:
 *
 *     0 -> 1 -> 2 -> 3 -> 1
 *
 * When we reach 1 again, we know:
 *
 *     1 -> 2 -> 3 -> 1
 *
 * is a cycle.
 *
 * Its length is:
 *
 *     3
 *
 *
 * But imagine that we later start from another node that eventually
 * reaches node 2.
 *
 * We do NOT want to process the whole chain again.
 *
 * Therefore we maintain:
 *
 *     globallyVisited[node]
 *
 * to mean:
 *
 *     "This node has already been completely processed by some
 *      previous traversal."
 *
 *
 * Separately, we need:
 *
 *     visitTime[node]
 *
 * to tell us whether the node belongs to the CURRENT traversal.
 *
 *
 * ================================================================
 * WHY TIMESTAMPS?
 * ================================================================
 *
 * Instead of creating a new HashMap for every starting node,
 * we give every visited node a timestamp.
 *
 * Example:
 *
 * Traversal starting from node 0:
 *
 *     node:       0   1   2   3
 *     visitTime:  1   2   3   4
 *
 *
 * Suppose we encounter node 2 again.
 *
 * Current time = 5
 *
 * node 2 was first seen at time 3.
 *
 * Therefore:
 *
 *     cycleLength = 5 - 3
 *                 = 2
 *
 * More generally:
 *
 *     cycleLength = currentTime - visitTime[cycleStart]
 *
 *
 * ================================================================
 * WHY CAN WE DETECT A CYCLE USING visitTime?
 * ================================================================
 *
 * Suppose the traversal is:
 *
 *     A -> B -> C -> D -> B
 *
 * We recorded:
 *
 *     A = time 1
 *     B = time 2
 *     C = time 3
 *     D = time 4
 *
 * Now we reach B again at time 5.
 *
 * The cycle is:
 *
 *     B -> C -> D -> B
 *
 * Number of nodes:
 *
 *     5 - 2 = 3
 *
 *
 * ================================================================
 * EXAMPLE
 * ================================================================
 *
 * edges =
 *
 *     [3, 3, 4, 2, 3]
 *
 * Graph:
 *
 *     0 -> 3
 *     1 -> 3
 *     2 -> 4
 *     3 -> 2
 *     4 -> 3
 *
 *
 * Starting from 0:
 *
 *     0 -> 3 -> 2 -> 4 -> 3
 *
 * Cycle:
 *
 *     3 -> 2 -> 4 -> 3
 *
 * Length:
 *
 *     3
 *
 *
 * ================================================================
 * WHY O(n)?
 * ================================================================
 *
 * Each node becomes globally visited only once.
 *
 * Once:
 *
 *     globallyVisited[node] == true
 *
 * we never traverse from that node again.
 *
 * Therefore, across ALL starting points, the total number of
 * node visits is at most O(n).
 *
 * Time:
 *
 *     O(n)
 *
 * Space:
 *
 *     O(n)
 *
 *
 * ================================================================
 */
public class LongestCycleInGraph {

    /**
     * Finds the length of the longest cycle in the graph.
     *
     * @param edges
     *        edges[i] = destination of node i
     *        -1 means node i has no outgoing edge
     *
     * @return length of the longest cycle, or -1 if no cycle exists
     */
    public int longestCycle(int[] edges) {

        int numberOfNodes = edges.length;


        /*
         * ============================================================
         * STEP 1: GLOBAL VISITED ARRAY
         * ============================================================
         *
         * globallyVisited[node] tells us whether this node has
         * already been processed as part of some previous traversal.
         *
         * Example:
         *
         *     globallyVisited[3] = true
         *
         * means:
         *
         *     "We have already followed the graph starting from
         *      some node and processed node 3."
         *
         *
         * Why do we need this?
         *
         * Without it, we might repeatedly traverse the same chain.
         *
         * Example:
         *
         *     0 -> 1 -> 2 -> 3 -> -1
         *
         * Starting from 0 processes:
         *
         *     0,1,2,3
         *
         * Starting from 1 would unnecessarily process:
         *
         *     1,2,3
         *
         * Starting from 2:
         *
         *     2,3
         *
         * etc.
         *
         * Global visited prevents all of this.
         */
        boolean[] globallyVisited =
                new boolean[numberOfNodes];


        /*
         * ============================================================
         * STEP 2: VISIT TIMESTAMP ARRAY
         * ============================================================
         *
         * visitTime[node] stores the timestamp at which this node
         * was visited DURING ITS CURRENT TRAVERSAL.
         *
         * Example:
         *
         *     visitTime[0] = 10
         *     visitTime[1] = 11
         *     visitTime[2] = 12
         *
         *
         * IMPORTANT:
         *
         * We use the timestamp to determine whether a repeated node
         * belongs to the CURRENT traversal.
         *
         *
         * Why not just use globallyVisited?
         *
         * Because:
         *
         *     globallyVisited[node] == true
         *
         * only tells us:
         *
         *     "This node was seen sometime in the past."
         *
         * It does NOT tell us whether the node is part of the
         * current path.
         *
         *
         * Example:
         *
         *     Previous traversal:
         *
         *         5 -> 6 -> 7 -> -1
         *
         * Later:
         *
         *         0 -> 5
         *
         * When we reach 5, it is globally visited.
         *
         * But that does NOT mean:
         *
         *     0 -> 5
         *
         * contains a cycle.
         *
         * It simply reaches a chain that was already processed.
         */
        int[] visitTime =
                new int[numberOfNodes];


        /*
         * Stores the longest cycle discovered so far.
         *
         * -1 means:
         *
         *     "No cycle has been found yet."
         */
        int longestCycleLength = -1;


        /*
         * A monotonically increasing timestamp.
         *
         * Every time we visit a new node, we assign the current
         * timestamp to it and then increment the timestamp.
         *
         * Starting from 1 makes the default value:
         *
         *     visitTime[node] == 0
         *
         * mean:
         *
         *     "This node has never received a timestamp."
         */
        int currentTime = 1;


        /*
         * ============================================================
         * STEP 3: START A TRAVERSAL FROM EVERY UNPROCESSED NODE
         * ============================================================
         */
        for (int startingNode = 0;
             startingNode < numberOfNodes;
             startingNode++) {


            /*
             * If this node was already processed as part of an
             * earlier traversal, there is no reason to start again.
             */
            if (globallyVisited[startingNode]) {
                continue;
            }


            /*
             * `currentNode` represents the node we are currently
             * following.
             *
             * Because every node has at most one outgoing edge,
             * there is no need for a DFS stack or recursive DFS.
             *
             * We can simply follow:
             *
             *     currentNode -> edges[currentNode]
             */
            int currentNode = startingNode;


            /*
             * ========================================================
             * STEP 4: FOLLOW THE CHAIN
             * ========================================================
             *
             * Continue while:
             *
             *     1. We haven't reached -1.
             *     2. We haven't reached a globally processed node.
             *
             *
             * Why stop at a globally visited node?
             *
             * Because any cycle involving that node would already
             * have been discovered when that node was processed.
             */
            while (currentNode != -1 &&
                   !globallyVisited[currentNode]) {


                /*
                 * Mark this node as globally processed.
                 */
                globallyVisited[currentNode] = true;


                /*
                 * Record the timestamp at which this node was
                 * encountered in this traversal.
                 */
                visitTime[currentNode] = currentTime;


                /*
                 * Move to the only possible next node.
                 */
                currentNode = edges[currentNode];


                /*
                 * Increment the timestamp for the next node.
                 */
                currentTime++;
            }


            /*
             * ========================================================
             * STEP 5: DETERMINE WHY THE TRAVERSAL STOPPED
             * ========================================================
             *
             * There are two possibilities.
             *
             * --------------------------------------------------------
             * Case 1:
             *
             *     currentNode == -1
             *
             * We reached the end of a chain.
             *
             * Example:
             *
             *     0 -> 1 -> 2 -> -1
             *
             * There is no cycle.
             *
             *
             * --------------------------------------------------------
             * Case 2:
             *
             *     currentNode != -1
             *
             * We encountered a node that was already globally visited.
             *
             * But this alone does NOT necessarily mean we found a
             * cycle in the current traversal.
             *
             * The node could have been visited during an EARLIER
             * traversal.
             *
             * Therefore we need one more check.
             */
            if (currentNode != -1) {


                /*
                 * ====================================================
                 * STEP 6: CHECK WHETHER THE NODE BELONGS TO CURRENT
                 *         TRAVERSAL
                 * ====================================================
                 *
                 * We compare the timestamp of the node against the
                 * timestamps belonging to the current traversal.
                 *
                 *
                 * Since `currentTime` has been incremented after
                 * visiting each node, the current traversal contains
                 * timestamps in the range:
                 *
                 *     [startTime, currentTime - 1]
                 *
                 *
                 * We need to know where this traversal started.
                 *
                 * The easiest way is to derive the starting timestamp
                 * from the timestamp assigned to `startingNode`.
                 *
                 * However, a cleaner implementation is to capture
                 * the timestamp BEFORE starting the traversal.
                 */
            }
        }

        return longestCycleLength;
    }
}






































import java.util.*;

/**
 * Longest Cycle in a Directed Graph
 *
 * ---------------------------------------------------------------
 * Graph Structure
 * ---------------------------------------------------------------
 *
 * edges[i] = j
 *
 * means:
 *
 *     i -> j
 *
 * If:
 *
 *     edges[i] == -1
 *
 * then node i has no outgoing edge.
 *
 * Every node has AT MOST one outgoing edge.
 *
 *
 * Example:
 *
 *     edges = [3, 3, 4, 2, 3]
 *
 * gives:
 *
 *     0 -> 3
 *     1 -> 3
 *     2 -> 4
 *     3 -> 2
 *     4 -> 3
 *
 *
 * Cycle:
 *
 *     3 -> 2 -> 4 -> 3
 *
 * Length = 3
 *
 *
 * ---------------------------------------------------------------
 * Core Idea
 * ---------------------------------------------------------------
 *
 * Starting from any node produces a single chain:
 *
 *     A -> B -> C -> D -> ...
 *
 * Eventually:
 *
 *     A. We reach -1
 *
 *        A -> B -> C -> -1
 *
 *     OR
 *
 *     B. We reach a node already seen in the CURRENT traversal
 *
 *        A -> B -> C
 *             ^    |
 *             |____|
 *
 * The second case means we found a cycle.
 *
 *
 * ---------------------------------------------------------------
 * Two kinds of information
 * ---------------------------------------------------------------
 *
 * 1. globallyVisited
 *
 *    Tells us whether a node has already been completely processed
 *    by some traversal.
 *
 *    This prevents repeatedly walking the same chains.
 *
 *
 * 2. visitTime
 *
 *    Stores when the node was visited.
 *
 *    This allows us to calculate the cycle length:
 *
 *        cycleLength =
 *            currentTime - visitTime[cycleStart]
 *
 *
 * ---------------------------------------------------------------
 * Why timestamps?
 * ---------------------------------------------------------------
 *
 * Suppose the traversal is:
 *
 *     5 -> 7 -> 2 -> 9 -> 7
 *
 * Assign timestamps:
 *
 *     5 -> 10
 *     7 -> 11
 *     2 -> 12
 *     9 -> 13
 *
 * We reach 7 again at time 14.
 *
 * Cycle starts at timestamp 11.
 *
 * Therefore:
 *
 *     cycleLength = 14 - 11 = 3
 *
 * The cycle is:
 *
 *     7 -> 2 -> 9 -> 7
 *
 *
 * ---------------------------------------------------------------
 * Complexity
 * ---------------------------------------------------------------
 *
 * Each node is globally processed at most once.
 *
 * Time:
 *
 *     O(n)
 *
 * Space:
 *
 *     O(n)
 */
public class LongestCycleInGraph {

    public int longestCycle(int[] edges) {

        int numberOfNodes = edges.length;


        /*
         * -----------------------------------------------------------
         * globallyVisited[node]
         *
         * true means:
         *
         *     This node has already been processed during an earlier
         *     traversal.
         *
         * This prevents us from repeatedly walking the same chain.
         * -----------------------------------------------------------
         */
        boolean[] globallyVisited =
                new boolean[numberOfNodes];


        /*
         * -----------------------------------------------------------
         * visitTime[node]
         *
         * Stores the timestamp at which the node was visited.
         *
         * Example:
         *
         *     visitTime[5] = 10
         *     visitTime[7] = 11
         *     visitTime[2] = 12
         *
         * A value of 0 means the node has never been assigned a
         * timestamp.
         * -----------------------------------------------------------
         */
        int[] visitTime =
                new int[numberOfNodes];


        /*
         * Longest cycle found so far.
         *
         * -1 means no cycle has been found.
         */
        int longestCycleLength = -1;


        /*
         * Global timestamp.
         *
         * It keeps increasing throughout the entire algorithm.
         *
         * We deliberately DO NOT reset this for every starting node.
         */
        int currentTime = 1;


        /*
         * Try starting a traversal from every node.
         */
        for (int startingNode = 0;
             startingNode < numberOfNodes;
             startingNode++) {


            /*
             * This node has already been processed as part of an
             * earlier traversal.
             *
             * Therefore, everything reachable from it has already
             * been handled as well.
             */
            if (globallyVisited[startingNode]) {
                continue;
            }


            /*
             * Remember the timestamp at which THIS traversal starts.
             *
             * This is extremely important.
             *
             * Later, if we encounter a globally visited node, we need
             * to distinguish:
             *
             *     "Was it visited during THIS traversal?"
             *
             * from:
             *
             *     "Was it visited during an EARLIER traversal?"
             */
            int traversalStartTime = currentTime;


            /*
             * Start following the chain.
             */
            int currentNode = startingNode;


            /*
             * --------------------------------------------------------
             * Follow the graph.
             * --------------------------------------------------------
             *
             * Because every node has at most one outgoing edge,
             * there is only one possible next node:
             *
             *     currentNode -> edges[currentNode]
             */
            while (currentNode != -1 &&
                   !globallyVisited[currentNode]) {

                /*
                 * Mark node as globally processed.
                 */
                globallyVisited[currentNode] = true;


                /*
                 * Record when this node was reached in this traversal.
                 */
                visitTime[currentNode] = currentTime;


                /*
                 * Move to the next node.
                 */
                currentNode = edges[currentNode];


                /*
                 * Advance the timestamp.
                 */
                currentTime++;
            }


            /*
             * --------------------------------------------------------
             * Why did we stop?
             * --------------------------------------------------------
             *
             * If:
             *
             *     currentNode == -1
             *
             * then we reached the end of a chain.
             *
             * No cycle.
             */
            if (currentNode == -1) {
                continue;
            }


            /*
             * --------------------------------------------------------
             * We reached a globally visited node.
             *
             * Does this mean there is a cycle?
             *
             * NOT NECESSARILY.
             *
             * It could be a node visited by an earlier traversal.
             *
             * Example:
             *
             *     First traversal:
             *
             *         5 -> 6 -> 7 -> -1
             *
             *     Second traversal:
             *
             *         0 -> 5
             *
             * When second traversal reaches 5:
             *
             *     globallyVisited[5] == true
             *
             * But there is no cycle.
             *
             * --------------------------------------------------------
             */


            /*
             * Check whether the node was visited during THIS traversal.
             *
             * If:
             *
             *     visitTime[currentNode] >= traversalStartTime
             *
             * then the node was encountered after this traversal began.
             *
             * Therefore it belongs to the current path.
             *
             * That means we found a cycle.
             */
            if (visitTime[currentNode] >= traversalStartTime) {

                /*
                 * Example:
                 *
                 *     traversalStartTime = 10
                 *
                 *     Node timestamps:
                 *
                 *         A = 10
                 *         B = 11
                 *         C = 12
                 *         D = 13
                 *
                 *     We reach B again.
                 *
                 *     currentTime = 14
                 *
                 * Cycle:
                 *
                 *         B -> C -> D -> B
                 *
                 * Cycle length:
                 *
                 *         14 - 11 = 3
                 */
                int cycleLength =
                        currentTime - visitTime[currentNode];


                /*
                 * Keep the largest cycle found.
                 */
                longestCycleLength =
                        Math.max(
                                longestCycleLength,
                                cycleLength
                        );
            }
        }


        /*
         * Return:
         *
         *     longest cycle length
         *
         * or:
         *
         *     -1 if no cycle exists.
         */
        return longestCycleLength;
    }
}































































/*
 * LeetCode 2360 - Longest Cycle in a Graph
 *
 * Difficulty: Hard
 *
 * --------------------------------------------------------------------------
 * PROBLEM STATEMENT
 * --------------------------------------------------------------------------
 *
 * We are given a directed graph containing n nodes numbered from 0 to n - 1.
 *
 * Each node has AT MOST ONE outgoing edge.
 *
 * The graph is represented by an integer array edges:
 *
 *     edges[i] = j  =>  There is a directed edge from node i to node j.
 *     edges[i] = -1 =>  Node i has no outgoing edge.
 *
 * Return the length of the longest directed cycle.
 *
 * Return -1 if the graph does not contain any cycle.
 *
 * Constraints:
 *
 *     2 <= n <= 100,000
 *     -1 <= edges[i] < n
 *     edges[i] != i
 *
 *
 * --------------------------------------------------------------------------
 * 1. UNDERSTANDING THE GRAPH
 * --------------------------------------------------------------------------
 *
 * The most important observation is:
 *
 *     EVERY NODE HAS AT MOST ONE OUTGOING EDGE.
 *
 * This is a special type of directed graph, often called a functional graph
 * (more precisely, a partial functional graph because some nodes have no
 * outgoing edge).
 *
 * Unlike a general directed graph, we do not have multiple outgoing choices
 * from a node.
 *
 * For example:
 *
 *     edges = [3, 3, 4, 2, 3]
 *
 *     0 -> 3
 *     1 -> 3
 *     2 -> 4
 *     3 -> 2
 *     4 -> 3
 *
 * Graphically:
 *
 *          0       1
 *           \     /
 *             3
 *            / \
 *           2   |
 *           |   |
 *           4 <-+
 *
 * The cycle is:
 *
 *     3 -> 2 -> 4 -> 3
 *
 * Cycle length = 3.
 *
 * Nodes 0 and 1 are not part of the cycle. They are simply paths leading
 * into the cycle.
 *
 *
 * --------------------------------------------------------------------------
 * 2. IMPORTANT PROPERTIES OF THIS GRAPH
 * --------------------------------------------------------------------------
 *
 * Because every node has at most one outgoing edge:
 *
 * 1. Starting from any node, there is only one possible direction to follow.
 *
 * 2. A traversal can:
 *
 *      a. Reach -1:
 *             The path terminates. No cycle was found in this traversal.
 *
 *      b. Reach an already visited node:
 *             We need to determine whether that node belongs to the
 *             CURRENT traversal or an earlier traversal.
 *
 *      c. Reach a node currently in the traversal:
 *             We have found a cycle.
 *
 * 3. A cycle can have incoming paths (tails), but those incoming nodes
 *    must not contribute to the cycle length.
 *
 * 4. Different graph components can contain different cycles.
 *    We need the maximum cycle length across the entire graph.
 *
 * 5. We must distinguish between:
 *
 *      - A node visited during the current traversal.
 *      - A node visited during an earlier, completed traversal.
 *
 * This distinction is the key to solving the problem efficiently.
 *
 *
 * --------------------------------------------------------------------------
 * 3. APPROACH 1: BRUTE FORCE - START A NEW TRAVERSAL FROM EVERY NODE
 * --------------------------------------------------------------------------
 *
 * INTUITION:
 *
 * Start from every node independently.
 *
 * For each starting node:
 *
 *     1. Follow the outgoing edges.
 *     2. Maintain a HashMap storing the first step at which each node
 *        was visited.
 *     3. Stop when:
 *
 *           - We reach -1, or
 *           - We encounter a node already present in the HashMap.
 *
 *     4. If we encounter an already visited node, a cycle exists.
 *
 *        Suppose:
 *
 *             firstSeenStep[node] = 2
 *             currentStep = 5
 *
 *        Then:
 *
 *             cycleLength = 5 - 2 = 3
 *
 * WHY?
 *
 * The node was first encountered at step 2.
 * We came back to that same node at step 5.
 *
 * The nodes between those two occurrences form the cycle.
 *
 *
 * EXAMPLE:
 *
 *     edges = [3, 3, 4, 2, 3]
 *
 * Starting from node 0:
 *
 *     0 -> 3 -> 2 -> 4 -> 3
 *
 * Step:
 *
 *     Node 0: first seen at step 0
 *     Node 3: first seen at step 1
 *     Node 2: first seen at step 2
 *     Node 4: first seen at step 3
 *
 * We encounter node 3 again at step 4.
 *
 * Therefore:
 *
 *     cycleLength = 4 - 1 = 3
 *
 *
 * TIME COMPLEXITY:
 *
 * For each starting node, we may traverse O(n) nodes.
 *
 * We repeat this for n starting nodes.
 *
 *     O(n * n) = O(n^2)
 *
 * SPACE COMPLEXITY:
 *
 * The HashMap can contain up to n nodes.
 *
 *     O(n)
 *
 * This approach is easy to understand, but it is too slow for n = 100,000.
 *
 *
 * --------------------------------------------------------------------------
 * APPROACH 2: ITERATIVE DFS USING VISITED STATES - RECOMMENDED
 * --------------------------------------------------------------------------
 *
 * This is the approach I recommend for interviews and for the actual
 * LeetCode constraints.
 *
 * CORE IDEA:
 *
 * Instead of starting a completely independent traversal from every node,
 * globally remember which nodes have already been processed.
 *
 * Maintain a state array:
 *
 *     state[node] = 0  =>  Node has not been visited.
 *
 *     state[node] = 1  =>  Node is part of the CURRENT traversal.
 *
 *     state[node] = 2  =>  Node has already been completely processed.
 *
 *
 * WHY DO WE NEED THREE STATES?
 *
 * Consider this graph:
 *
 *     0 -> 3 -> 2 -> 4 -> 3
 *
 * Starting at node 0:
 *
 *     0 -> 3 -> 2 -> 4 -> 3
 *
 * When we encounter node 3 again, we know that it is part of the current
 * traversal because its state is 1.
 *
 * Hence, we found a cycle.
 *
 * Now suppose we start from node 1:
 *
 *     1 -> 3
 *
 * Node 3 has already been processed.
 *
 * Its state is 2, not 1.
 *
 * Therefore, we must NOT consider this as a newly discovered cycle.
 *
 *
 * HOW DO WE CALCULATE THE CYCLE LENGTH?
 *
 * We maintain another array:
 *
 *     positionInPath[node]
 *
 * This stores the index at which the node was added to the current path.
 *
 * We also maintain:
 *
 *     path[]
 *
 * This stores the nodes visited in the current traversal.
 *
 * Suppose the traversal is:
 *
 *     0 -> 3 -> 2 -> 4 -> 3
 *
 * The path array is:
 *
 *     Index:  0  1  2  3
 *     Node:   0  3  2  4
 *
 * When we encounter node 3 again:
 *
 *     positionInPath[3] = 1
 *     pathSize = 4
 *
 * Therefore:
 *
 *     cycleLength = pathSize - positionInPath[3]
 *
 *                 = 4 - 1
 *
 *                 = 3
 *
 * Notice that node 0 is excluded because it is not part of the cycle.
 *
 *
 * IMPLEMENTATION STEPS:
 *
 * 1. Iterate through all nodes.
 *
 * 2. If state[start] is not 0, skip it.
 *    The node has already been processed.
 *
 * 3. Otherwise, start following outgoing edges.
 *
 * 4. While:
 *
 *       - Current node is not -1.
 *       - Current node has state 0.
 *
 *    Mark the node as state 1, record its position in the path, and move
 *    to its outgoing neighbor.
 *
 * 5. When traversal stops:
 *
 *       Case A: current == -1
 *           We reached the end of a path.
 *           No cycle was found in this traversal.
 *
 *       Case B: state[current] == 2
 *           We reached a previously completed node.
 *           No new cycle was found in this traversal.
 *
 *       Case C: state[current] == 1
 *           We encountered a node in the current path.
 *           A cycle exists.
 *
 * 6. Calculate the cycle length if a cycle was found.
 *
 * 7. Mark every node in the current path as state 2.
 *    This is important because we do not want to process these nodes again.
 *
 *
 * WHY IS AN ITERATIVE APPROACH PREFERRED?
 *
 * A path can contain up to 100,000 nodes.
 *
 * Recursive DFS can create a call stack containing up to 100,000 calls.
 * Java may throw StackOverflowError for such a deep recursion.
 *
 * Iterative DFS avoids this problem.
 *
 *
 * TIME COMPLEXITY:
 *
 * Every node is:
 *
 *     - Added to a path at most once.
 *     - Marked as completely processed exactly once.
 *
 * Every outgoing edge is followed at most once during the main traversal.
 *
 * Therefore:
 *
 *     O(n)
 *
 * SPACE COMPLEXITY:
 *
 *     state[]             = O(n)
 *     positionInPath[]    = O(n)
 *     path[]              = O(n)
 *
 * Total:
 *
 *     O(n)
 *
 *
 * --------------------------------------------------------------------------
 * APPROACH 3: KAHN'S ALGORITHM - INDEGREE / TOPOLOGICAL PRUNING
 * --------------------------------------------------------------------------
 *
 * This is another excellent O(n) solution.
 *
 * It uses a completely different observation.
 *
 * CORE IDEA:
 *
 * Every node in a directed cycle has at least one incoming edge from
 * another node in that same cycle.
 *
 * We can repeatedly remove nodes having indegree 0.
 *
 * After removing all such nodes, the nodes remaining in this particular
 * graph are exactly the nodes belonging to cycles.
 *
 *
 * WHAT IS INDEGREE?
 *
 * Indegree of a node = Number of incoming edges to that node.
 *
 * Example:
 *
 *     edges = [3, 3, 4, 2, 3]
 *
 * The edges are:
 *
 *     0 -> 3
 *     1 -> 3
 *     2 -> 4
 *     3 -> 2
 *     4 -> 3
 *
 * Indegrees:
 *
 *     Node 0: 0
 *     Node 1: 0
 *     Node 2: 1
 *     Node 3: 3
 *     Node 4: 1
 *
 *
 * STEP 1: ADD ALL NODES WITH INDEGREE 0 TO A QUEUE.
 *
 * Initially:
 *
 *     Queue = [0, 1]
 *
 *
 * STEP 2: REMOVE NODES FROM THE QUEUE.
 *
 * Remove node 0:
 *
 *     0 -> 3
 *
 * Removing node 0 means removing its outgoing edge.
 *
 * Therefore:
 *
 *     indegree[3] = 3 - 1 = 2
 *
 * Remove node 1:
 *
 *     1 -> 3
 *
 * Therefore:
 *
 *     indegree[3] = 2 - 1 = 1
 *
 * Nodes 2, 3, and 4 still have positive indegrees.
 *
 * They form:
 *
 *     3 -> 2 -> 4 -> 3
 *
 * No more nodes can be removed.
 *
 * These remaining nodes are exactly the cycle nodes.
 *
 * STEP 3: COUNT THE CYCLES.
 *
 * Traverse each remaining, unvisited node.
 *
 * Count the number of nodes until we return to an already visited node.
 *
 * Keep the maximum cycle length.
 *
 *
 * WHY DOES THIS WORK?
 *
 * Consider a path that eventually terminates:
 *
 *     0 -> 1 -> 2 -> -1
 *
 * Node 0 has indegree 0, so we remove it.
 *
 * After removing node 0, node 1 has indegree 0.
 *
 * We remove node 1.
 *
 * Now node 2 has indegree 0.
 *
 * We remove node 2.
 *
 * Thus, nodes that do not belong to cycles are eventually eliminated.
 *
 * For a cycle:
 *
 *     0 -> 1 -> 2 -> 0
 *
 * Every node has at least one incoming edge from another cycle node.
 *
 * Removing nodes outside the cycle cannot remove these cycle edges.
 *
 * Therefore, the cycle nodes remain.
 *
 *
 * IMPORTANT:
 *
 * This simple interpretation of the remaining nodes relies on the
 * special constraint that every node has at most one outgoing edge.
 *
 * In a general directed graph, removing indegree-zero nodes can leave
 * additional non-cycle nodes downstream of cycles.
 *
 *
 * TIME COMPLEXITY:
 *
 * Building indegree:
 *
 *     O(n)
 *
 * Processing the queue:
 *
 *     Every node is inserted and removed at most once.
 *
 *     O(n)
 *
 * Counting remaining cycles:
 *
 *     Every remaining node is visited once.
 *
 *     O(n)
 *
 * Total:
 *
 *     O(n)
 *
 * SPACE COMPLEXITY:
 *
 *     indegree[]  = O(n)
 *     queue       = O(n)
 *     visited[]   = O(n)
 *
 * Total:
 *
 *     O(n)
 *
 *
 * --------------------------------------------------------------------------
 * APPROACH 4: RECURSIVE DFS USING THREE COLORS
 * --------------------------------------------------------------------------
 *
 * This is conceptually similar to iterative DFS.
 *
 * We use three states:
 *
 *     0 = UNVISITED
 *     1 = VISITING
 *     2 = COMPLETED
 *
 * During DFS, maintain the depth of each node in the current recursion path.
 *
 * Suppose:
 *
 *     0 -> 3 -> 2 -> 4 -> 3
 *
 * Depths:
 *
 *     depth[0] = 0
 *     depth[3] = 1
 *     depth[2] = 2
 *     depth[4] = 3
 *
 * When node 4 points to node 3:
 *
 *     depth[4] = 3
 *     depth[3] = 1
 *
 * Cycle length:
 *
 *     depth[4] - depth[3] + 1
 *
 *         = 3 - 1 + 1
 *
 *         = 3
 *
 * If the next node has state 1, it is an ancestor in the current DFS path.
 *
 * If the next node has state 2, it belongs to a previously completed path.
 *
 * This approach also takes O(n) time and O(n) auxiliary space.
 *
 * HOWEVER:
 *
 * Recursion depth can reach 100,000.
 *
 * Java may throw StackOverflowError.
 *
 * So this implementation is useful for understanding DFS cycle detection,
 * but the iterative DFS implementation is safer for these constraints.
 *
 *
 * --------------------------------------------------------------------------
 * 4. WHICH APPROACH SHOULD WE USE?
 * --------------------------------------------------------------------------
 *
 * Approach                         Time       Space
 * ---------------------------------------------------
 * Brute force from every node      O(n^2)     O(n)
 * Iterative DFS with states        O(n)       O(n)
 * Kahn's algorithm                 O(n)       O(n)
 * Recursive DFS with states        O(n)       O(n)
 *
 * MY RECOMMENDATION:
 *
 * 1. Learn iterative DFS with three states.
 *    It is a natural solution for cycle detection and avoids stack overflow.
 *
 * 2. Learn Kahn's algorithm as an alternative.
 *    It gives a useful way to identify cycle nodes through indegree pruning.
 *
 * 3. Understand recursive DFS because the same three-state cycle-detection
 *    concept is useful in many general directed-graph problems.
 *
 *
 * --------------------------------------------------------------------------
 * 5. EDGE CASES TO REMEMBER
 * --------------------------------------------------------------------------
 *
 * Case 1: No cycle
 *
 *     edges = [2, -1, 3, 1]
 *
 *     0 -> 2 -> 3 -> 1 -> -1
 *
 *     Result = -1
 *
 *
 * Case 2: One cycle containing all nodes
 *
 *     edges = [1, 2, 0]
 *
 *     0 -> 1 -> 2 -> 0
 *
 *     Result = 3
 *
 *
 * Case 3: A tail leading into a cycle
 *
 *     edges = [1, 2, 3, 1]
 *
 *     0 -> 1 -> 2 -> 3 -> 1
 *
 *     Cycle = 1 -> 2 -> 3 -> 1
 *
 *     Result = 3
 *
 *     Node 0 must NOT be counted.
 *
 *
 * Case 4: Multiple independent cycles
 *
 *     edges = [1, 0, 3, 4, 2]
 *
 *     Cycle 1: 0 -> 1 -> 0       Length = 2
 *     Cycle 2: 2 -> 3 -> 4 -> 2  Length = 3
 *
 *     Result = 3
 *
 *
 * Case 5: All nodes terminate
 *
 *     edges = [-1, -1, -1]
 *
 *     Result = -1
 *
 *
 * Case 6: A path enters a previously processed cycle
 *
 *     edges = [2, 2, 3, 1]
 *
 *     Start from node 0:
 *
 *         0 -> 2 -> 3 -> 1 -> 2
 *
 *     The cycle is:
 *
 *         2 -> 3 -> 1 -> 2
 *
 *     Later, starting from another node must not count this cycle again.
 *
 *
 * --------------------------------------------------------------------------
 * 6. FINAL INTERVIEW TAKEAWAY
 * --------------------------------------------------------------------------
 *
 * Whenever a directed graph has at most one outgoing edge per node,
 * think about following the unique outgoing path.
 *
 * The key question is:
 *
 *     "Have I reached a node from the CURRENT traversal,
 *      or a node from an EARLIER traversal?"
 *
 * That distinction leads directly to the three-state DFS solution.
 *
 * For this problem, use:
 *
 *     state = 0 -> Unvisited
 *     state = 1 -> Currently in traversal
 *     state = 2 -> Fully processed
 *
 * When we encounter state 1, calculate:
 *
 *     cycleLength = currentPathSize - positionInPath[cycleEntry]
 *
 * This gives an O(n) solution.
 */

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

class Solution {

    /*
     * ======================================================================
     * RECOMMENDED SOLUTION
     * ITERATIVE DFS WITH THREE STATES
     * ======================================================================
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(n)
     *
     * This is the method LeetCode invokes.
     */
    public int longestCycle(int[] edges) {

        int n = edges.length;

        /*
         * State of every node:
         *
         * 0 = UNVISITED
         *
         * 1 = CURRENTLY VISITING
         *     The node belongs to the current traversal path.
         *
         * 2 = COMPLETED
         *     The node has already been fully processed.
         */
        int[] state = new int[n];

        /*
         * positionInPath[node] tells us the index at which this node
         * appears in the current traversal path.
         *
         * We only use this value when state[node] == 1.
         *
         * Therefore, we do not need to initialize this array to -1.
         */
        int[] positionInPath = new int[n];

        /*
         * Stores the nodes visited in the current traversal.
         *
         * We use an int[] instead of ArrayList<Integer> to avoid:
         *
         *     - Integer boxing.
         *     - Additional ArrayList object overhead.
         *
         * A traversal cannot visit more than n nodes.
         */
        int[] path = new int[n];

        /*
         * -1 means no cycle has been found so far.
         */
        int longestCycle = -1;

        /*
         * Try every node as a starting point.
         *
         * However, we only start a traversal from an unvisited node.
         *
         * This is the optimization that prevents repeated traversal
         * of already processed paths.
         */
        for (int startNode = 0; startNode < n; startNode++) {

            /*
             * Already processed:
             *
             * No need to start another traversal from this node.
             *
             * Its outgoing path has already been completely explored.
             */
            if (state[startNode] != 0) {
                continue;
            }

            /*
             * pathSize:
             *
             * Number of nodes currently stored in the path array.
             *
             * path[0] is the first node visited in this traversal.
             * path[1] is the second node.
             * And so on.
             */
            int pathSize = 0;

            /*
             * Start following outgoing edges.
             */
            int currentNode = startNode;

            /*
             * Continue while:
             *
             * 1. We have not reached -1.
             * 2. The current node has never been visited before.
             *
             * If state[currentNode] is:
             *
             *     1 => A cycle may have been found in this traversal.
             *
             *     2 => We reached a previously completed traversal.
             */
            while (currentNode != -1 && state[currentNode] == 0) {

                /*
                 * Mark the node as currently visiting.
                 */
                state[currentNode] = 1;

                /*
                 * Record the position of this node in the current path.
                 *
                 * Example:
                 *
                 *     path = [0, 3, 2, 4]
                 *
                 *     positionInPath[0] = 0
                 *     positionInPath[3] = 1
                 *     positionInPath[2] = 2
                 *     positionInPath[4] = 3
                 */
                positionInPath[currentNode] = pathSize;

                /*
                 * Add the node to the current path.
                 */
                path[pathSize] = currentNode;

                pathSize++;

                /*
                 * Follow the unique outgoing edge.
                 *
                 * If edges[currentNode] == -1, the next iteration stops.
                 */
                currentNode = edges[currentNode];
            }

            /*
             * We have stopped traversing.
             *
             * There are three possibilities:
             *
             * 1. currentNode == -1
             *
             *    We reached the end of a path.
             *    No cycle found.
             *
             * 2. state[currentNode] == 2
             *
             *    We reached a previously processed node.
             *    No new cycle found.
             *
             * 3. state[currentNode] == 1
             *
             *    We encountered a node in the current path.
             *    A cycle has been found.
             */

            if (currentNode != -1 && state[currentNode] == 1) {

                /*
                 * The cycle starts at currentNode.
                 *
                 * Its position in the current path is:
                 *
                 *     positionInPath[currentNode]
                 *
                 * The total number of nodes in the path is:
                 *
                 *     pathSize
                 *
                 * Therefore:
                 *
                 *     cycleLength =
                 *         pathSize - positionInPath[currentNode]
                 *
                 *
                 * Example:
                 *
                 *     edges = [3, 3, 4, 2, 3]
                 *
                 *     Traversal:
                 *
                 *         0 -> 3 -> 2 -> 4 -> 3
                 *
                 *     Current path:
                 *
                 *         Index:  0  1  2  3
                 *         Node:   0  3  2  4
                 *
                 *     currentNode = 3
                 *
                 *     positionInPath[3] = 1
                 *     pathSize = 4
                 *
                 *     cycleLength = 4 - 1 = 3
                 *
                 *     Cycle:
                 *
                 *         3 -> 2 -> 4 -> 3
                 *
                 *     Notice that node 0 is not counted.
                 */
                int cycleLength = pathSize - positionInPath[currentNode];

                /*
                 * We want the longest cycle across the entire graph.
                 */
                longestCycle = Math.max(longestCycle, cycleLength);
            }

            /*
             * IMPORTANT: MARK THE ENTIRE CURRENT PATH AS COMPLETED.
             *
             * We must do this regardless of whether we found a cycle.
             *
             * Why?
             *
             * Consider:
             *
             *     0 -> 3 -> 2 -> 4 -> 3
             *
             * After processing the traversal starting from node 0,
             * nodes 0, 3, 2, and 4 have been completely explored.
             *
             * If we later start from node 1:
             *
             *     1 -> 3
             *
             * Node 3 must be recognized as a completed node, not a node
             * in the current traversal.
             *
             * This prevents counting the same cycle again.
             *
             * Every node stored in path[] belongs to this traversal.
             */
            for (int i = 0; i < pathSize; i++) {

                int node = path[i];

                state[node] = 2;
            }
        }

        return longestCycle;
    }


    /*
     * ======================================================================
     * APPROACH 2: KAHN'S ALGORITHM - INDEGREE PRUNING
     * ======================================================================
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(n)
     *
     * This is an alternative optimal solution.
     *
     * Instead of detecting cycles while traversing paths, we first remove
     * all nodes that cannot belong to a cycle.
     *
     * After removing all indegree-zero nodes, the remaining nodes are
     * exactly the nodes belonging to cycles in this graph.
     */
    public int longestCycleUsingKahnsAlgorithm(int[] edges) {

        int n = edges.length;

        /*
         * Step 1:
         * Calculate the indegree of every node.
         *
         * indegree[v] = Number of nodes having an outgoing edge to v.
         */
        int[] indegree = new int[n];

        for (int node = 0; node < n; node++) {

            int nextNode = edges[node];

            /*
             * -1 means there is no outgoing edge.
             */
            if (nextNode != -1) {

                indegree[nextNode]++;
            }
        }

        /*
         * Step 2:
         * Add every node having indegree 0 to the queue.
         *
         * Such a node cannot be part of a directed cycle because a node
         * in a cycle must have an incoming edge from its previous cycle node.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        for (int node = 0; node < n; node++) {

            if (indegree[node] == 0) {

                queue.offer(node);
            }
        }

        /*
         * Step 3:
         * Repeatedly remove indegree-zero nodes.
         *
         * Removing a node also removes its outgoing edge.
         *
         * Therefore, we decrement the indegree of its outgoing neighbor.
         */
        while (!queue.isEmpty()) {

            int currentNode = queue.poll();

            int nextNode = edges[currentNode];

            /*
             * This node has no outgoing edge.
             * Nothing needs to be updated.
             */
            if (nextNode == -1) {
                continue;
            }

            /*
             * Remove the edge:
             *
             *     currentNode -> nextNode
             *
             * This reduces the indegree of nextNode by one.
             */
            indegree[nextNode]--;

            /*
             * If nextNode now has indegree 0, it can also be removed.
             */
            if (indegree[nextNode] == 0) {

                queue.offer(nextNode);
            }
        }

        /*
         * Step 4:
         * All nodes remaining with positive indegree belong to cycles.
         *
         * We now traverse these cycle nodes to calculate cycle lengths.
         */
        boolean[] visited = new boolean[n];

        int longestCycle = -1;

        for (int startNode = 0; startNode < n; startNode++) {

            /*
             * indegree == 0:
             * This node was removed by Kahn's algorithm.
             *
             * visited == true:
             * This cycle has already been counted.
             *
             * Therefore, we only process remaining unvisited nodes.
             */
            if (indegree[startNode] == 0 || visited[startNode]) {
                continue;
            }

            int cycleLength = 0;

            int currentNode = startNode;

            /*
             * Traverse the cycle.
             *
             * The remaining nodes form cycles, so we eventually encounter
             * a node that has already been visited.
             */
            while (currentNode != -1 && !visited[currentNode]) {

                visited[currentNode] = true;

                cycleLength++;

                currentNode = edges[currentNode];
            }

            /*
             * This traversal has counted one complete cycle.
             */
            longestCycle = Math.max(longestCycle, cycleLength);
        }

        return longestCycle;
    }


    /*
     * ======================================================================
     * APPROACH 3: BRUTE FORCE - INDEPENDENT TRAVERSAL FROM EVERY NODE
     * ======================================================================
     *
     * Time Complexity:  O(n^2)
     * Space Complexity: O(n)
     *
     * Useful for understanding the basic cycle-length calculation.
     *
     * Do not use this approach for the given constraints.
     */
    public int longestCycleBruteForce(int[] edges) {

        int n = edges.length;

        int longestCycle = -1;

        /*
         * Start a new independent traversal from every node.
         */
        for (int startNode = 0; startNode < n; startNode++) {

            /*
             * Stores the first step at which each node was visited
             * in this particular traversal.
             *
             * We create a new map for every starting node.
             */
            Map<Integer, Integer> firstSeenStep = new HashMap<>();

            int currentNode = startNode;

            int currentStep = 0;

            /*
             * Continue until:
             *
             * 1. We reach -1, or
             * 2. We encounter a node already seen in this traversal.
             */
            while (currentNode != -1 && !firstSeenStep.containsKey(currentNode)) {

                /*
                 * Store when we first encountered this node.
                 */
                firstSeenStep.put(currentNode, currentStep);

                currentStep++;

                /*
                 * Follow the outgoing edge.
                 */
                currentNode = edges[currentNode];
            }

            /*
             * If currentNode == -1:
             *
             *     The path terminated without a cycle.
             *
             * Otherwise:
             *
             *     We found a node that was already visited in this traversal.
             */
            if (currentNode != -1) {

                /*
                 * Calculate the number of nodes between the first occurrence
                 * and the repeated occurrence.
                 */
                int cycleStartStep = firstSeenStep.get(currentNode);

                int cycleLength = currentStep - cycleStartStep;

                longestCycle = Math.max(longestCycle, cycleLength);
            }
        }

        return longestCycle;
    }


    /*
     * ======================================================================
     * APPROACH 4: RECURSIVE DFS WITH THREE STATES
     * ======================================================================
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(n)
     *
     * This is included to demonstrate recursive directed-graph cycle
     * detection.
     *
     * WARNING:
     *
     * The maximum recursion depth can be 100,000.
     * Java may throw StackOverflowError.
     *
     * Prefer longestCycle(), the iterative DFS implementation, for
     * the actual problem constraints.
     */

    private int[] recursiveState;

    private int[] recursionDepth;

    private int recursiveLongestCycle;


    public int longestCycleUsingRecursiveDfs(int[] edges) {

        int n = edges.length;

        /*
         * 0 = UNVISITED
         * 1 = VISITING
         * 2 = COMPLETED
         */
        recursiveState = new int[n];

        /*
         * Stores the depth of each node in the current DFS path.
         *
         * Only meaningful for nodes whose state is 1.
         */
        recursionDepth = new int[n];

        recursiveLongestCycle = -1;

        /*
         * Visit every unvisited node.
         */
        for (int node = 0; node < n; node++) {

            if (recursiveState[node] == 0) {

                dfs(node, 0, edges);
            }
        }

        return recursiveLongestCycle;
    }


    private void dfs(int currentNode, int currentDepth, int[] edges) {

        /*
         * Mark this node as currently visiting.
         */
        recursiveState[currentNode] = 1;

        /*
         * Record its depth in the current recursion path.
         */
        recursionDepth[currentNode] = currentDepth;

        int nextNode = edges[currentNode];

        /*
         * No outgoing edge:
         *
         * This path terminates here.
         */
        if (nextNode != -1) {

            if (recursiveState[nextNode] == 0) {

                /*
                 * Case 1:
                 *
                 * The next node is unvisited.
                 *
                 * Continue DFS.
                 */
                dfs(nextNode, currentDepth + 1, edges);

            } else if (recursiveState[nextNode] == 1) {

                /*
                 * Case 2:
                 *
                 * The next node is currently being visited.
                 *
                 * Therefore, it belongs to the current recursion path.
                 *
                 * We found a cycle.
                 *
                 * Example:
                 *
                 *     0 -> 3 -> 2 -> 4 -> 3
                 *
                 *     recursionDepth[3] = 1
                 *     currentDepth at node 4 = 3
                 *
                 *     cycleLength = 3 - 1 + 1 = 3
                 */
                int cycleLength =
                        currentDepth - recursionDepth[nextNode] + 1;

                recursiveLongestCycle =
                        Math.max(recursiveLongestCycle, cycleLength);
            }

            /*
             * Case 3:
             *
             * If recursiveState[nextNode] == 2:
             *
             * The next node was already completely processed.
             *
             * It does not indicate a new cycle in the current DFS path.
             */
        }

        /*
         * This node has finished processing.
         *
         * Mark it as completed.
         */
        recursiveState[currentNode] = 2;
    }
}






























