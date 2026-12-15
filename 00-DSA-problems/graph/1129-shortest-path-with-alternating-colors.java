import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/*
 * You are given an integer n, the number of nodes in a directed graph
 * where the nodes are labeled from 0 to n - 1. 
 * Each edge is red or blue in this graph, and there could be self-edges and parallel edges.
 * 
 * You are given two arrays redEdges and blueEdges where:
 * 
 * redEdges[i] = [ai, bi] indicates that there is a directed red edge from node ai to node bi in the graph, and
 * blueEdges[j] = [uj, vj] indicates that there is a directed blue edge from node uj to node vj in the graph.
 * 
 * Return an array answer of length n, 
 * where each answer[x] is the length of the shortest path
 * from node 0 to node x such that the edge colors alternate along the path, 
 * or -1 if such a path does not exist.
 * 
 * Example 1:
 * 
 * Input: n = 3, redEdges = [[0,1],[1,2]], blueEdges = []
 * Output: [0,1,-1]
 * Example 2:
 * 
 * Input: n = 3, redEdges = [[0,1]], blueEdges = [[2,1]]
 * Output: [0,1,-1]
 * 
 */

class ShortestPathWithAlternatingColors {

    public int[] shortestAlternatingPaths(int n, int[][] redEdges, int[][] blueEdges) {
        List<Integer>[] redGraph = new ArrayList[n];
        List<Integer>[] blueGraph = new ArrayList[n];

        for (int i = 0; i < n; i++) {
            redGraph[i] = new ArrayList<>();
            blueGraph[i] = new ArrayList<>();
        }

        for (int[] edge : redEdges)
            redGraph[edge[0]].add(edge[1]);
        for (int[] edge : blueEdges)
            blueGraph[edge[0]].add(edge[1]);

        int[][] dist = new int[n][2]; // [][0]=red, [][1]=blue
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Integer.MAX_VALUE);
        }
        dist[0][0] = dist[0][1] = 0;

        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[] { 0, 0 }); // node, color (0 = red)
        queue.offer(new int[] { 0, 1 }); // node, color (1 = blue)

        boolean[][] visited = new boolean[n][2];

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int node = curr[0];
            int color = curr[1];
            if (visited[node][color])
                continue;
            visited[node][color] = true;

            List<Integer>[] nextGraph = (color == 0) ? blueGraph : redGraph;
            for (int neighbor : nextGraph[node]) {
                if (!visited[neighbor][1 - color]) {
                    dist[neighbor][1 - color] = Math.min(dist[neighbor][1 - color], dist[node][color] + 1);
                    queue.offer(new int[] { neighbor, 1 - color });
                }
            }
        }

        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            int minDist = Math.min(dist[i][0], dist[i][1]);
            res[i] = (minDist == Integer.MAX_VALUE) ? -1 : minDist;
        }
        return res;
    }

}

// Time Complexity: O(N + E) where N = nodes, E = total edges
// Space Complexity: O(N + E) for adjacency lists and visited array
class Solution {
    /*
     * APPROACH: BFS with State Tracking
     * 
     * Key Insights:
     * 1. We need alternating colors, so the state includes both node and last edge
     * color
     * 2. From each node, we can only take edges of the opposite color from how we
     * arrived
     * 3. We start from node 0 and can take either red or blue as first edge
     * 4. Use BFS to find shortest paths (BFS guarantees shortest path in unweighted
     * graphs)
     * 
     * State representation: (node, lastEdgeColor)
     * - lastEdgeColor: 0 = red, 1 = blue, -1 = no previous edge (start)
     * 
     * Algorithm:
     * 1. Build adjacency lists for red and blue edges separately
     * 2. Use BFS starting from (0, red) and (0, blue) simultaneously
     * 3. For each state (node, color), try all edges of opposite color
     * 4. Track minimum distance to reach each node regardless of last edge color
     */

    public int[] shortestAlternatingPaths(int n, int[][] redEdges, int[][] blueEdges) {
        // Build adjacency lists for red and blue edges
        List<List<Integer>> redGraph = new ArrayList<>();
        List<List<Integer>> blueGraph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            redGraph.add(new ArrayList<>());
            blueGraph.add(new ArrayList<>());
        }

        // Populate red edges
        for (int[] edge : redEdges) {
            redGraph.get(edge[0]).add(edge[1]);
        }

        // Populate blue edges
        for (int[] edge : blueEdges) {
            blueGraph.get(edge[0]).add(edge[1]);
        }

        // BFS with state: [node, lastEdgeColor, distance]
        // lastEdgeColor: 0 = red, 1 = blue
        Queue<int[]> queue = new LinkedList<>();

        // visited[node][color] = true if we've visited this node with this last edge
        // color
        boolean[][] visited = new boolean[n][2];

        // Result array - initialize with -1 (unreachable)
        int[] result = new int[n];
        Arrays.fill(result, -1);
        result[0] = 0; // Distance to node 0 is always 0

        // Start BFS from node 0 with both possible first edge colors
        // We can start with either red or blue edge from node 0
        queue.offer(new int[] { 0, 0, 0 }); // [node, lastColor=red, distance]
        queue.offer(new int[] { 0, 1, 0 }); // [node, lastColor=blue, distance]
        visited[0][0] = visited[0][1] = true;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int node = current[0];
            int lastColor = current[1]; // 0=red, 1=blue
            int distance = current[2];

            /*
             * From current state (node, lastColor), we can only take edges of opposite
             * color
             * - If lastColor was red (0), we can only take blue edges (1)
             * - If lastColor was blue (1), we can only take red edges (0)
             */

            // Try opposite color edges
            List<List<Integer>> nextGraph = (lastColor == 0) ? blueGraph : redGraph;
            int nextColor = 1 - lastColor; // Toggle color: 0->1, 1->0

            for (int neighbor : nextGraph.get(node)) {
                // If we haven't visited this neighbor with this edge color
                if (!visited[neighbor][nextColor]) {
                    visited[neighbor][nextColor] = true;

                    // Update result if this is first time reaching this neighbor
                    // or if we found a shorter path
                    if (result[neighbor] == -1) {
                        result[neighbor] = distance + 1;
                    }

                    queue.offer(new int[] { neighbor, nextColor, distance + 1 });
                }
            }
        }

        return result;
    }

}

// Alternative Solution: Cleaner BFS Implementation
// Time Complexity: O(N + E) where N = nodes, E = total edges
// Space Complexity: O(N + E) for adjacency lists and visited array
class Solution2 {
    /*
     * CLEANER APPROACH: Using custom class for better readability
     */

    class State {
        int node;
        int lastColor; // 0=red, 1=blue
        int distance;

        State(int node, int lastColor, int distance) {
            this.node = node;
            this.lastColor = lastColor;
            this.distance = distance;
        }
    }

    public int[] shortestAlternatingPaths(int n, int[][] redEdges, int[][] blueEdges) {
        // Build adjacency lists
        List<Integer>[][] graph = new List[n][2]; // graph[node][color]

        for (int i = 0; i < n; i++) {
            graph[i][0] = new ArrayList<>(); // red edges
            graph[i][1] = new ArrayList<>(); // blue edges
        }

        // Add red edges (color 0)
        for (int[] edge : redEdges) {
            graph[edge[0]][0].add(edge[1]);
        }

        // Add blue edges (color 1)
        for (int[] edge : blueEdges) {
            graph[edge[0]][1].add(edge[1]);
        }

        // BFS
        Queue<State> queue = new LinkedList<>();
        boolean[][] visited = new boolean[n][2];
        int[] result = new int[n];
        Arrays.fill(result, -1);
        result[0] = 0;

        // Start with both colors from node 0
        queue.offer(new State(0, 0, 0)); // Start with red
        queue.offer(new State(0, 1, 0)); // Start with blue
        visited[0][0] = visited[0][1] = true;

        while (!queue.isEmpty()) {
            State current = queue.poll();

            // Try opposite color edges
            int nextColor = 1 - current.lastColor;

            for (int neighbor : graph[current.node][nextColor]) {
                if (!visited[neighbor][nextColor]) {
                    visited[neighbor][nextColor] = true;

                    if (result[neighbor] == -1) {
                        result[neighbor] = current.distance + 1;
                    }

                    queue.offer(new State(neighbor, nextColor, current.distance + 1));
                }
            }
        }

        return result;
    }

}



























































/*
 * LeetCode 1129 - Shortest Path with Alternating Colors
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given a directed graph containing n nodes numbered from 0 to n-1.
 *
 * Every edge has one of two colors:
 *
 *     RED
 *     BLUE
 *
 * The graph is represented by:
 *
 *     redEdges[i] = [u, v]
 *
 *         Directed red edge from u to v.
 *
 *     blueEdges[i] = [u, v]
 *
 *         Directed blue edge from u to v.
 *
 * We need to calculate the shortest path from node 0 to every other node,
 * subject to this condition:
 *
 *     Consecutive edges in the path must have different colors.
 *
 * Return:
 *
 *     answer[node] = Minimum number of edges in a valid alternating
 *                    path from node 0 to node.
 *
 *     -1 if no such path exists.
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * Consider:
 *
 *     n = 3
 *
 *     redEdges = [
 *         [0, 1],
 *         [1, 2]
 *     ]
 *
 *     blueEdges = []
 *
 * Graph:
 *
 *     0 --RED--> 1 --RED--> 2
 *
 * Ordinary shortest paths:
 *
 *     0 -> 1 : Distance 1
 *     0 -> 2 : Distance 2
 *
 * But we need alternating edge colors.
 *
 * The path:
 *
 *     0 --RED--> 1 --RED--> 2
 *
 * is INVALID because two consecutive edges are red.
 *
 * Therefore:
 *
 *     answer = [0, 1, -1]
 *
 *
 * Another example:
 *
 *     redEdges = [
 *         [0, 1]
 *     ]
 *
 *     blueEdges = [
 *         [1, 2]
 *     ]
 *
 * Graph:
 *
 *     0 --RED--> 1 --BLUE--> 2
 *
 * This path is valid.
 *
 * Answer:
 *
 *     [0, 1, 2]
 *
 *
 * ========================================================================
 * 2. WHY ORDINARY BFS IS NOT SUFFICIENT
 * ========================================================================
 *
 * In an ordinary BFS, we generally maintain:
 *
 *     visited[node]
 *
 * Once we visit a node, we do not visit it again.
 *
 * That is NOT sufficient here.
 *
 *
 * Consider:
 *
 *         RED
 *     0 -------> 2
 *      \         ^
 *       \       /
 *      RED   BLUE
 *         \   /
 *          v /
 *          1
 *
 * Suppose we reach node 2 through:
 *
 *     Path A:
 *
 *         0 --RED--> 2
 *
 *     Path B:
 *
 *         0 --RED--> 1 --BLUE--> 2
 *
 * Both paths end at node 2.
 *
 * But the next possible moves are different:
 *
 *     After Path A:
 *
 *         Last edge was RED.
 *
 *         We can only take BLUE next.
 *
 *     After Path B:
 *
 *         Last edge was BLUE.
 *
 *         We can only take RED next.
 *
 * Therefore, these two states are not equivalent.
 *
 * Even though the current node is the same, the possible next moves
 * depend on the color of the edge used to reach it.
 *
 *
 * THE MOST IMPORTANT OBSERVATION:
 *
 *     The current node alone is not enough to represent a BFS state.
 *
 * We also need to remember:
 *
 *     The color of the last edge used.
 *
 *
 * ========================================================================
 * 3. STATE MODELING - EXPANDED GRAPH
 * ========================================================================
 *
 * Instead of thinking only about original graph nodes, think about
 * an expanded graph.
 *
 * Define a state:
 *
 *     (node, lastColor)
 *
 * Where:
 *
 *     node:
 *         Current original graph node.
 *
 *     lastColor:
 *         Color of the edge used to reach this node.
 *
 * Encoding:
 *
 *     0 = RED
 *     1 = BLUE
 *
 *
 * EXAMPLE:
 *
 *     (2, RED)
 *
 * means:
 *
 *     We are at node 2.
 *
 *     The last edge used was RED.
 *
 *     Therefore, the next edge must be BLUE.
 *
 *
 * Another state:
 *
 *     (2, BLUE)
 *
 * means:
 *
 *     We are at node 2.
 *
 *     The last edge used was BLUE.
 *
 *     Therefore, the next edge must be RED.
 *
 *
 * These are TWO DIFFERENT STATES.
 *
 *
 * ------------------------------------------------------------------------
 * HOW MANY STATES DO WE HAVE?
 * ------------------------------------------------------------------------
 *
 * There are n original graph nodes.
 *
 * Every node can be reached using:
 *
 *     RED as the last edge color.
 *
 *     BLUE as the last edge color.
 *
 * Therefore:
 *
 *     Total states = 2 * n
 *
 * Instead of searching the original graph with n nodes, we run BFS
 * over this expanded graph with 2n states.
 *
 *
 * ========================================================================
 * 4. CONSTRUCTING THE EXPANDED GRAPH
 * ========================================================================
 *
 * Suppose the original graph contains:
 *
 *     RED edge:
 *
 *         u --RED--> v
 *
 *     BLUE edge:
 *
 *         u --BLUE--> v
 *
 *
 * How do we represent these transitions in the expanded graph?
 *
 *
 * RED EDGE:
 *
 *     u --RED--> v
 *
 * We can use this edge only when the previous edge was NOT red.
 *
 * Therefore:
 *
 *     (u, BLUE) -> (v, RED)
 *
 *
 * BLUE EDGE:
 *
 *     u --BLUE--> v
 *
 * We can use this edge only when the previous edge was NOT blue.
 *
 * Therefore:
 *
 *     (u, RED) -> (v, BLUE)
 *
 *
 * This gives us a very simple transition:
 *
 *     From (node, lastColor):
 *
 *         If lastColor == RED:
 *
 *             Explore BLUE edges.
 *
 *         If lastColor == BLUE:
 *
 *             Explore RED edges.
 *
 *
 * IMPORTANT:
 *
 * Every transition in the expanded graph represents exactly ONE
 * original edge.
 *
 * Therefore, every expanded-graph edge has weight 1.
 *
 * This means:
 *
 *     ORDINARY BFS IS SUFFICIENT.
 *
 *
 * ========================================================================
 * 5. INITIALIZATION - WHY MULTI-SOURCE BFS?
 * ========================================================================
 *
 * We start at node 0.
 *
 * But we have NOT used any edge yet.
 *
 * Therefore, our first edge can be either:
 *
 *     RED
 *
 *     BLUE
 *
 * We need to represent both possibilities.
 *
 *
 * OPTION 1: INITIALIZE TWO STATES
 * -------------------------------
 *
 * Start BFS with:
 *
 *     (0, RED)
 *     (0, BLUE)
 *
 * Both have distance 0.
 *
 * These are artificial starting states.
 *
 * They do NOT mean we have actually used a red or blue edge.
 *
 * Instead, they represent the two possible choices for the first edge:
 *
 *     Starting from (0, RED):
 *
 *         Next edge must be BLUE.
 *
 *     Starting from (0, BLUE):
 *
 *         Next edge must be RED.
 *
 * Together, they allow either color as the first edge.
 *
 * Initialize:
 *
 *     dist[0][RED] = 0
 *     dist[0][BLUE] = 0
 *
 * Add both states to the same queue.
 *
 * This is MULTI-SOURCE BFS.
 *
 *
 * OPTION 2: USE AN EXPLICIT NONE COLOR
 * ------------------------------------
 *
 * We can instead define:
 *
 *     RED  = 0
 *     BLUE = 1
 *     NONE = 2
 *
 * Start with:
 *
 *     (0, NONE)
 *
 * From NONE, we can use either RED or BLUE.
 *
 * After using an edge, the state becomes either:
 *
 *     (neighbor, RED)
 *
 * or:
 *
 *     (neighbor, BLUE)
 *
 * This approach uses 3 states per original node, although only the
 * initial source state uses NONE.
 *
 * Both initialization techniques are correct.
 *
 * I will implement both.
 *
 *
 * ========================================================================
 * 6. APPROACH 1: MULTI-SOURCE BFS WITH TWO STATES PER NODE
 * ========================================================================
 *
 * RECOMMENDED SOLUTION.
 *
 * We use:
 *
 *     graph[node][RED]
 *
 *     graph[node][BLUE]
 *
 *     dist[node][RED]
 *
 *     dist[node][BLUE]
 *
 * State:
 *
 *     (node, lastColor)
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: BUILD TWO ADJACENCY LISTS
 * ------------------------------------------------------------------------
 *
 * We need to store red and blue edges separately.
 *
 * Example:
 *
 *     redEdges = [
 *         [0, 1],
 *         [1, 2]
 *     ]
 *
 *     blueEdges = [
 *         [0, 2]
 *     ]
 *
 * Graph:
 *
 *     graph[0][RED]  = [1]
 *     graph[1][RED]  = [2]
 *
 *     graph[0][BLUE] = [2]
 *
 * This lets us efficiently explore only the required color.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: INITIALIZE DISTANCE ARRAY
 * ------------------------------------------------------------------------
 *
 * We maintain:
 *
 *     dist[node][color]
 *
 * Meaning:
 *
 *     Minimum number of edges required to reach node when the last
 *     edge color is color.
 *
 * Initially:
 *
 *     dist[node][color] = -1
 *
 * -1 means that this state has not been reached.
 *
 * Initialize the two starting states:
 *
 *     dist[0][RED] = 0
 *     dist[0][BLUE] = 0
 *
 *
 * WHY CAN DISTANCE ALSO ACT AS VISITED?
 *
 * In BFS, the first time we discover a state, we discover it
 * using the minimum number of edges.
 *
 * Therefore:
 *
 *     dist[node][color] != -1
 *
 * means that the state has already been discovered with its
 * shortest distance.
 *
 * We do not need a separate visited array.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: INITIALIZE QUEUE
 * ------------------------------------------------------------------------
 *
 * Insert:
 *
 *     (0, RED)
 *     (0, BLUE)
 *
 * Both have distance 0.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: PROCESS BFS
 * ------------------------------------------------------------------------
 *
 * Remove:
 *
 *     (currentNode, lastColor)
 *
 * Determine the next color:
 *
 *     nextColor = 1 - lastColor
 *
 * If:
 *
 *     lastColor = RED (0)
 *
 * Then:
 *
 *     nextColor = BLUE (1)
 *
 * If:
 *
 *     lastColor = BLUE (1)
 *
 * Then:
 *
 *     nextColor = RED (0)
 *
 *
 * Explore every neighbor connected through nextColor.
 *
 * For each neighbor:
 *
 *     If dist[neighbor][nextColor] == -1:
 *
 *         dist[neighbor][nextColor] =
 *
 *             dist[currentNode][lastColor] + 1
 *
 *         Add:
 *
 *             (neighbor, nextColor)
 *
 *         to the queue.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 5: BUILD THE FINAL ANSWER
 * ------------------------------------------------------------------------
 *
 * A node can be reached with either last edge color.
 *
 * Therefore:
 *
 *     answer[node] =
 *
 *         min(
 *             dist[node][RED],
 *             dist[node][BLUE]
 *         )
 *
 * Special handling:
 *
 *     If both are -1:
 *
 *         answer[node] = -1
 *
 *     If only one is reachable:
 *
 *         Use the reachable distance.
 *
 *     If both are reachable:
 *
 *         Use the minimum.
 *
 * Node 0 always has answer 0 because the path from 0 to itself
 * requires zero edges.
 *
 *
 * ========================================================================
 * 7. DRY RUN - EXAMPLE 1
 * ========================================================================
 *
 * Input:
 *
 *     n = 3
 *
 *     redEdges = [
 *         [0, 1],
 *         [1, 2]
 *     ]
 *
 *     blueEdges = []
 *
 *
 * GRAPH:
 *
 *     0 --RED--> 1 --RED--> 2
 *
 *
 * INITIAL STATES:
 *
 *     dist[0][RED] = 0
 *     dist[0][BLUE] = 0
 *
 *     Queue:
 *
 *         (0, RED)
 *         (0, BLUE)
 *
 *
 * ITERATION 1:
 *
 *     Process (0, RED).
 *
 *     Last color = RED.
 *
 *     Next color must be BLUE.
 *
 *     But node 0 has no outgoing blue edges.
 *
 *     Nothing is added.
 *
 *
 * ITERATION 2:
 *
 *     Process (0, BLUE).
 *
 *     Last color = BLUE.
 *
 *     Next color must be RED.
 *
 *     Red neighbors of node 0:
 *
 *         [1]
 *
 *     Discover:
 *
 *         (1, RED)
 *
 *     Distance:
 *
 *         dist[1][RED] = dist[0][BLUE] + 1
 *
 *                      = 1
 *
 *     Queue:
 *
 *         (1, RED)
 *
 *
 * ITERATION 3:
 *
 *     Process (1, RED).
 *
 *     Last color = RED.
 *
 *     Next color must be BLUE.
 *
 *     Node 1 has no outgoing blue edges.
 *
 *     Nothing is added.
 *
 *
 * QUEUE IS EMPTY.
 *
 * Distances:
 *
 *     Node 0:
 *
 *         RED  = 0
 *         BLUE = 0
 *
 *     Node 1:
 *
 *         RED  = 1
 *         BLUE = -1
 *
 *     Node 2:
 *
 *         RED  = -1
 *         BLUE = -1
 *
 *
 * FINAL ANSWER:
 *
 *     [0, 1, -1]
 *
 *
 * ========================================================================
 * 8. DRY RUN - EXAMPLE 2
 * ========================================================================
 *
 * Input:
 *
 *     n = 3
 *
 *     redEdges = [
 *         [0, 1]
 *     ]
 *
 *     blueEdges = [
 *         [2, 1]
 *     ]
 *
 *
 * GRAPH:
 *
 *     0 --RED--> 1
 *
 *     2 --BLUE--> 1
 *
 * Notice that the blue edge starts at node 2.
 *
 * We cannot use it when arriving at node 1 because it is an incoming
 * edge, not an outgoing edge.
 *
 * Initial states:
 *
 *     (0, RED)
 *     (0, BLUE)
 *
 * Process (0, BLUE):
 *
 *     Next color = RED.
 *
 *     Reach node 1:
 *
 *         (1, RED)
 *
 *     Distance = 1.
 *
 * Process (1, RED):
 *
 *     Next color = BLUE.
 *
 *     No outgoing blue edges from node 1.
 *
 * Node 2 remains unreachable.
 *
 * Answer:
 *
 *     [0, 1, -1]
 *
 *
 * ========================================================================
 * 9. WHY DO WE MARK A STATE VISITED WHEN ENQUEUEING?
 * ========================================================================
 *
 * In BFS, the first discovery of a state gives its shortest distance.
 *
 * Therefore, we should mark a state as discovered immediately
 * when we enqueue it.
 *
 * In our implementation:
 *
 *     dist[neighbor][nextColor] != -1
 *
 * means that state has already been discovered.
 *
 * We skip it.
 *
 *
 * WHY NOT MARK IT ONLY WHEN DEQUEUING?
 *
 * Consider multiple incoming edges that discover the same state.
 *
 * If we mark only when dequeuing:
 *
 *     Multiple copies of the same state may enter the queue.
 *
 * This creates unnecessary queue entries.
 *
 * Your first implementation marks visited when dequeuing.
 *
 * It is better to use the distance array itself to prevent duplicate
 * enqueueing.
 *
 *
 * ========================================================================
 * 10. IS IT SAFE TO INITIALIZE BOTH SOURCE STATES AS VISITED?
 * ========================================================================
 *
 * YES.
 *
 * This is worth understanding carefully.
 *
 * We initialize:
 *
 *     dist[0][RED] = 0
 *
 *     dist[0][BLUE] = 0
 *
 * A path may eventually return to node 0 using a red or blue edge.
 *
 * Would marking these states as already discovered prevent us from
 * exploring a useful path?
 *
 * No.
 *
 * Consider reaching:
 *
 *     (0, RED)
 *
 * after traversing some positive-length path.
 *
 * From that state, the next edge must be BLUE.
 *
 * But the initial state:
 *
 *     (0, RED)
 *
 * already allows the exact same next moves, at cost zero.
 *
 * Therefore, the returned state is always dominated by the initial
 * state with the same last-color restriction.
 *
 * The same argument applies to:
 *
 *     (0, BLUE)
 *
 * Thus, initializing both source states at distance zero is safe.
 *
 *
 * ========================================================================
 * 11. CORRECTNESS PROOF
 * ========================================================================
 *
 * We prove that BFS over the expanded state graph finds the shortest
 * alternating path to every original node.
 *
 *
 * LEMMA 1:
 *
 * Every valid alternating path in the original graph corresponds
 * to a path in the expanded graph.
 *
 * Proof:
 *
 * Suppose the original path is:
 *
 *     0 --RED--> 1 --BLUE--> 2 --RED--> 3
 *
 * Its expanded-state representation is:
 *
 *     (0, BLUE)
 *         ->
 *     (1, RED)
 *         ->
 *     (2, BLUE)
 *         ->
 *     (3, RED)
 *
 * Each transition uses the opposite color from the previous state.
 *
 * Therefore, every valid alternating path is represented in
 * the expanded graph.
 *
 *
 * LEMMA 2:
 *
 * Every path in the expanded graph starting from one of the two
 * initial states represents a valid alternating path in the original
 * graph.
 *
 * Proof:
 *
 * The first transition can use either color because both initial
 * states are present.
 *
 * After that, every transition is allowed only through an edge
 * whose color is opposite to the previous edge color.
 *
 * Therefore, all consecutive edge colors alternate.
 *
 *
 * LEMMA 3:
 *
 * BFS finds the shortest path to every expanded state.
 *
 * Proof:
 *
 * Every transition has weight 1.
 *
 * BFS processes states in non-decreasing number of transitions.
 *
 * Therefore, the first time a state is discovered, it has the
 * minimum distance.
 *
 *
 * THEOREM:
 *
 * For every original node v:
 *
 *     min(dist[v][RED], dist[v][BLUE])
 *
 * is the shortest valid alternating path from node 0 to v.
 *
 * This follows from Lemmas 1, 2, and 3.
 *
 *
 * ========================================================================
 * 12. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     V = n
 *
 *     E = redEdges.length + blueEdges.length
 *
 *
 * ORIGINAL GRAPH:
 *
 *     V vertices.
 *
 *     E directed colored edges.
 *
 *
 * EXPANDED GRAPH:
 *
 *     Each original node creates two states:
 *
 *         (node, RED)
 *         (node, BLUE)
 *
 *     Therefore:
 *
 *         V' = 2V
 *
 * Every original red edge:
 *
 *     u --RED--> v
 *
 * creates exactly one expanded transition:
 *
 *     (u, BLUE) -> (v, RED)
 *
 * Every original blue edge:
 *
 *     u --BLUE--> v
 *
 * creates exactly one expanded transition:
 *
 *     (u, RED) -> (v, BLUE)
 *
 * Therefore:
 *
 *     E' = E
 *
 *
 * TIME COMPLEXITY:
 *
 * Building adjacency lists:
 *
 *     O(V + E)
 *
 * BFS:
 *
 *     O(V' + E')
 *
 *     = O(2V + E)
 *
 *     = O(V + E)
 *
 * Building the result:
 *
 *     O(V)
 *
 * TOTAL:
 *
 *     O(V + E)
 *
 *
 * SPACE COMPLEXITY:
 *
 * Adjacency lists:
 *
 *     O(V + E)
 *
 * Distance array:
 *
 *     O(2V) = O(V)
 *
 * Queue:
 *
 *     O(2V) = O(V)
 *
 * TOTAL:
 *
 *     O(V + E)
 *
 *
 * This is asymptotically optimal.
 *
 * We need O(V + E) time to inspect the graph and its edges.
 *
 *
 * ========================================================================
 * 13. APPROACH 2: BFS WITH AN EXPLICIT NONE COLOR STATE
 * ========================================================================
 *
 * This is another optimal implementation.
 *
 * Instead of starting with two artificial states:
 *
 *     (0, RED)
 *     (0, BLUE)
 *
 * We start with one state:
 *
 *     (0, NONE)
 *
 *
 * COLOR ENCODING:
 *
 *     0 = RED
 *
 *     1 = BLUE
 *
 *     2 = NONE
 *
 *
 * STATE:
 *
 *     (node, lastColor)
 *
 *
 * INITIALIZATION:
 *
 *     dist[0][NONE] = 0
 *
 *     Queue = [(0, NONE)]
 *
 *
 * TRANSITION:
 *
 * For every possible edge color:
 *
 *     If nextColor == lastColor:
 *
 *         Skip it.
 *
 *     Otherwise:
 *
 *         Explore edges of nextColor.
 *
 * Since NONE differs from both RED and BLUE:
 *
 *     The first move can use either color.
 *
 *
 * ADVANTAGE:
 *
 * This represents the initial condition very explicitly.
 *
 * We do not need to create two artificial source states.
 *
 * DISADVANTAGE:
 *
 * We maintain three distance slots per node instead of two.
 *
 * Complexity remains:
 *
 *     Time:  O(V + E)
 *
 *     Space: O(V + E)
 *
 *
 * ========================================================================
 * 14. APPROACH 3: DIJKSTRA ON THE EXPANDED GRAPH
 * ========================================================================
 *
 * Dijkstra is also applicable.
 *
 * Why?
 *
 * We transformed the problem into an expanded graph.
 *
 * Every expanded edge has weight 1.
 *
 * Dijkstra works for non-negative edge weights.
 *
 * Therefore, it correctly solves this problem.
 *
 *
 * STATE:
 *
 *     (node, lastColor)
 *
 * DISTANCE:
 *
 *     dist[node][lastColor]
 *
 *
 * TRANSITION:
 *
 *     If lastColor == RED:
 *
 *         Explore BLUE edges.
 *
 *     If lastColor == BLUE:
 *
 *         Explore RED edges.
 *
 * Edge weight:
 *
 *     1
 *
 * INITIALIZATION:
 *
 *     dist[0][RED] = 0
 *     dist[0][BLUE] = 0
 *
 * Add both states to a min-priority queue.
 *
 *
 * COMPLEXITY:
 *
 *     Expanded vertices = 2V.
 *
 *     Expanded edges = E.
 *
 *     Time:
 *
 *         O((V + E) log V)
 *
 *     Space:
 *
 *         O(V + E)
 *
 *
 * WHY NOT USE IT?
 *
 * Every transition has the same weight: 1.
 *
 * BFS already gives the shortest path in linear time.
 *
 * Dijkstra adds unnecessary priority-queue overhead.
 *
 * Use BFS here.
 *
 *
 * ========================================================================
 * 15. OTHER GRAPH ALGORITHMS - APPLICABILITY
 * ========================================================================
 *
 * ORDINARY BFS ON ORIGINAL NODES:
 *
 *     Not correct.
 *
 *     It does not remember the previous edge color.
 *
 *
 * BFS ON EXPANDED STATES:
 *
 *     Correct and optimal.
 *
 *     O(V + E).
 *
 *
 * MULTI-SOURCE BFS:
 *
 *     Correct.
 *
 *     This is the same expanded-state BFS initialized with both
 *     possible first-edge colors.
 *
 *
 * BFS WITH NONE STATE:
 *
 *     Correct.
 *
 *     Same asymptotic complexity.
 *
 *
 * DIJKSTRA ON EXPANDED STATES:
 *
 *     Correct.
 *
 *     Slower than BFS because all weights are 1.
 *
 *
 * BELLMAN-FORD ON EXPANDED STATES:
 *
 *     Correct in principle.
 *
 *     But unnecessary because there are no negative weights.
 *
 *     Time complexity is O(V' * E'), which is much worse.
 *
 *
 * DFS:
 *
 *     Does not naturally find shortest paths.
 *
 *     It can explore alternating paths, but finding the minimum
 *     length requires additional shortest-path logic.
 *
 *     BFS is the natural choice.
 *
 *
 * 0-1 BFS:
 *
 *     Not needed.
 *
 *     0-1 BFS is for edge weights 0 or 1.
 *
 *     Here, every expanded edge has weight 1.
 *
 *
 * TOPOLOGICAL SORT:
 *
 *     Not generally applicable.
 *
 *     The graph may contain cycles.
 *
 *     We are looking for shortest paths, not a dependency ordering.
 *
 *
 * ========================================================================
 * 16. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: One node
 *
 *     n = 1
 *
 *     redEdges = []
 *     blueEdges = []
 *
 *     Answer = [0]
 *
 *
 * CASE 2: Only red edges
 *
 *     0 --RED--> 1 --RED--> 2
 *
 *     Answer = [0, 1, -1]
 *
 *
 * CASE 3: Alternating red and blue edges
 *
 *     0 --RED--> 1 --BLUE--> 2 --RED--> 3
 *
 *     Answer = [0, 1, 2, 3]
 *
 *
 * CASE 4: Same-color consecutive edges
 *
 *     0 --RED--> 1 --RED--> 2
 *
 *     Cannot reach node 2 through this path.
 *
 *
 * CASE 5: Two different ways to reach the same node
 *
 *     One path may end with red.
 *
 *     Another path may end with blue.
 *
 *     These must be represented as different states.
 *
 *
 * CASE 6: Self-loop
 *
 *     redEdges = [[1, 1]]
 *
 * A self-loop is allowed.
 *
 * It may be useful to change the last-edge color state at a node.
 *
 * For example:
 *
 *     Arrive at node 1 through RED.
 *
 *     Traverse a BLUE self-loop.
 *
 *     Now the last edge is BLUE.
 *
 *     A RED outgoing edge can be used next.
 *
 * The expanded-state BFS handles this correctly.
 *
 *
 * CASE 7: Parallel edges
 *
 *     Multiple red or blue edges between the same pair are allowed.
 *
 * The adjacency list stores them.
 *
 * The distance array prevents the same expanded state from being
 * enqueued repeatedly.
 *
 *
 * CASE 8: A cycle in the original graph
 *
 *     Cycles are allowed.
 *
 *     BFS still works because it tracks the expanded states.
 *
 *     Each expanded state is discovered at most once.
 *
 *
 * ========================================================================
 * 17. REVIEW OF YOUR THREE IMPLEMENTATIONS
 * ========================================================================
 *
 * Your three implementations use the correct central idea:
 *
 *     State = (node, lastColor)
 *
 * All are based on BFS and are fundamentally correct.
 *
 * A few improvements:
 *
 *
 * IMPROVEMENT 1: FIRST IMPLEMENTATION MARKS VISITED TOO LATE
 *
 * Your first implementation:
 *
 *     visited[node][color] = true
 *
 * happens after removing a state from the queue.
 *
 * This can allow duplicate copies of the same state to be enqueued.
 *
 * Better:
 *
 *     Mark a state when it is first enqueued.
 *
 * Or use:
 *
 *     dist[node][color] != -1
 *
 * as the visited check.
 *
 * This prevents duplicate queue entries.
 *
 *
 * IMPROVEMENT 2: DISTANCE ARRAY ALREADY REPRESENTS VISITED
 *
 * Your first version maintains:
 *
 *     dist[n][2]
 *
 *     visited[n][2]
 *
 * These arrays store overlapping information.
 *
 * Since BFS guarantees that the first discovered state has minimum
 * distance, we can use:
 *
 *     dist[node][color] == -1
 *
 * to determine whether the state is undiscovered.
 *
 *
 * IMPROVEMENT 3: USE ARRAYDEQUE INSTEAD OF LINKEDLIST
 *
 * For BFS:
 *
 *     Queue<State> queue = new ArrayDeque<>();
 *
 * is generally preferable to:
 *
 *     Queue<State> queue = new LinkedList<>();
 *
 * ArrayDeque has efficient queue operations and avoids creating
 * a linked-list node object for each queue entry.
 *
 *
 * IMPROVEMENT 4: RECORD FOR BFS STATE
 *
 * Instead of:
 *
 *     int[] {node, color, distance}
 *
 * we can use:
 *
 *     record State(int node, int lastColor)
 *
 * The distance can be read from the distance array.
 *
 *
 * IMPROVEMENT 5: BUILD RESULT AFTER BFS
 *
 * Your second and third implementations update the result array
 * while discovering states.
 *
 * That is correct because BFS discovers states in shortest-distance
 * order.
 *
 * But it is slightly cleaner to calculate:
 *
 *     min(dist[node][RED], dist[node][BLUE])
 *
 * after BFS finishes.
 *
 *
 * IMPROVEMENT 6: DUPLICATE SOLUTION CLASS NAMES
 *
 * Your pasted code contains two classes named Solution.
 *
 * They cannot coexist in the same Java package.
 *
 * The implementations below are combined into one Solution class
 * with different method names.
 *
 *
 * ========================================================================
 * 18. APPROACH COMPARISON
 * ========================================================================
 *
 * Approach                          Time              Space
 * ----------------------------------------------------------------
 * Two-state multi-source BFS         O(V + E)           O(V + E)
 *
 * Explicit NONE-state BFS            O(V + E)           O(V + E)
 *
 * Dijkstra on expanded graph         O((V+E) log V)     O(V + E)
 *
 * Bellman-Ford on expanded graph     O(V * E)           O(V + E)
 *
 *
 * RECOMMENDATION:
 *
 *     Use two-state multi-source BFS.
 *
 *     It has the smallest expanded state space and optimal complexity.
 *
 *     Understand NONE-state BFS as an alternative initialization.
 *
 *     Dijkstra is valid but unnecessary.
 *
 *
 * ========================================================================
 * 19. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a shortest-path problem has a rule depending on the
 * PREVIOUS EDGE or PREVIOUS MOVE, ask:
 *
 *     "Does the current node contain enough information to determine
 *      the next possible transitions?"
 *
 * If not, expand the state.
 *
 * Here:
 *
 *     Current node alone is insufficient.
 *
 *     State = (node, lastColor).
 *
 * The original graph becomes a 2n-state graph.
 *
 * All transitions have weight 1.
 *
 * Therefore:
 *
 *     Multi-source BFS solves the problem optimally.
 *
 * KEY TRANSITION:
 *
 *     nextColor = 1 - lastColor
 *
 * KEY VISITED CHECK:
 *
 *     dist[nextNode][nextColor] == -1
 *
 * KEY RESULT:
 *
 *     min(dist[node][RED], dist[node][BLUE])
 *
 * COMPLEXITY:
 *
 *     O(V + E) time.
 *
 *     O(V + E) space.
 *
 * This is a classic STATE-SPACE BFS / PRODUCT-GRAPH problem.
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;


class Solution {

    /*
     * Color encoding.
     */
    private static final int RED = 0;

    private static final int BLUE = 1;

    /*
     * Used only in the explicit NONE-state implementation.
     */
    private static final int NONE = 2;


    /*
     * A BFS state.
     *
     * node:
     *     Current original graph node.
     *
     * lastColor:
     *     Color of the last edge used to reach this node.
     *
     * Distance is stored separately in dist[][].
     */
    private record State(int node, int lastColor) {
    }


    /*
     * Dijkstra state.
     *
     * We additionally store the current distance because the
     * priority queue orders states by distance.
     */
    private record DijkstraState(
            int node,
            int lastColor,
            int distance
    ) {
    }


    /*
     * =====================================================================
     * APPROACH 1: MULTI-SOURCE BFS WITH TWO STATES PER NODE
     * =====================================================================
     *
     * RECOMMENDED SOLUTION.
     *
     * Time Complexity:
     *
     *     O(n + E)
     *
     * Space Complexity:
     *
     *     O(n + E)
     *
     *
     * State:
     *
     *     (node, lastColor)
     *
     *     0 = RED
     *     1 = BLUE
     *
     *
     * INITIALIZATION:
     *
     *     Start from:
     *
     *         (0, RED) with distance 0.
     *
     *         (0, BLUE) with distance 0.
     *
     * These two artificial states collectively allow either color
     * as the first edge.
     *
     *
     * LeetCode method:
     *
     *     shortestAlternatingPaths(int n, int[][] redEdges,
     *                              int[][] blueEdges)
     */
    public int[] shortestAlternatingPaths(
            int n,
            int[][] redEdges,
            int[][] blueEdges) {


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD COLOR-SEPARATED ADJACENCY LISTS
         * ---------------------------------------------------------------
         *
         * graph[node][RED]:
         *
         *     All outgoing red neighbors of node.
         *
         * graph[node][BLUE]:
         *
         *     All outgoing blue neighbors of node.
         *
         * We use two adjacency lists per node because the next
         * permitted transition depends on the last edge color.
         */
        List<Integer>[][] graph = buildGraph(
                n,
                redEdges,
                blueEdges
        );


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE DISTANCE ARRAY
         * ---------------------------------------------------------------
         *
         * dist[node][color]:
         *
         * Minimum distance to reach:
         *
         *     node
         *
         * with:
         *
         *     color as the last edge color.
         *
         * -1 means this state has not been reached.
         */
        int[][] dist = new int[n][2];


        for (int node = 0; node < n; node++) {

            Arrays.fill(dist[node], -1);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE MULTI-SOURCE BFS
         * ---------------------------------------------------------------
         *
         * We start at node 0.
         *
         * The first edge can be either red or blue.
         *
         * Artificial starting state 1:
         *
         *     (0, RED)
         *
         * This allows BLUE as the next edge.
         *
         * Artificial starting state 2:
         *
         *     (0, BLUE)
         *
         * This allows RED as the next edge.
         *
         * Both have distance zero.
         *
         * IMPORTANT:
         *
         * We mark both states as discovered BEFORE enqueueing them.
         *
         * This prevents returning to the source and enqueueing
         * duplicate copies of these initial states.
         */
        Queue<State> queue = new ArrayDeque<>();


        /*
         * Initial state allowing the first edge to be BLUE.
         */
        dist[0][RED] = 0;

        queue.offer(new State(0, RED));


        /*
         * Initial state allowing the first edge to be RED.
         */
        dist[0][BLUE] = 0;

        queue.offer(new State(0, BLUE));


        /*
         * ---------------------------------------------------------------
         * STEP 4: BFS
         * ---------------------------------------------------------------
         */
        while (!queue.isEmpty()) {

            /*
             * Get the current expanded-graph state.
             */
            State current = queue.poll();


            int currentNode = current.node();

            int lastColor = current.lastColor();


            /*
             * -----------------------------------------------------------
             * STEP 5: DETERMINE THE NEXT REQUIRED COLOR
             * -----------------------------------------------------------
             *
             * Alternation rule:
             *
             *     RED -> BLUE
             *
             *     BLUE -> RED
             *
             * Therefore:
             *
             *     nextColor = 1 - lastColor
             */
            int nextColor = 1 - lastColor;


            /*
             * Only explore edges having the required next color.
             *
             * If lastColor was RED:
             *
             *     Explore graph[currentNode][BLUE].
             *
             * If lastColor was BLUE:
             *
             *     Explore graph[currentNode][RED].
             */
            for (int neighbor : graph[currentNode][nextColor]) {


                /*
                 * -------------------------------------------------------
                 * STEP 6: STATE VISITED CHECK
                 * -------------------------------------------------------
                 *
                 * A state is identified by:
                 *
                 *     (neighbor, nextColor)
                 *
                 * We do NOT use:
                 *
                 *     visited[neighbor]
                 *
                 * because the neighbor may be reached with different
                 * last-edge colors.
                 *
                 * We only skip the exact same expanded state.
                 *
                 * Since BFS discovers states in shortest-distance order,
                 * the first discovery is always optimal.
                 *
                 * Therefore, dist != -1 means already discovered.
                 */
                if (dist[neighbor][nextColor] != -1) {

                    continue;
                }


                /*
                 * -------------------------------------------------------
                 * STEP 7: CALCULATE THE NEW DISTANCE
                 * -------------------------------------------------------
                 *
                 * We are moving across exactly one edge.
                 *
                 * Therefore:
                 *
                 *     newDistance =
                 *
                 *         dist[currentNode][lastColor] + 1
                 *
                 * Every expanded-graph edge has weight 1.
                 */
                int newDistance =
                        dist[currentNode][lastColor] + 1;


                /*
                 * Record the shortest distance to this new state.
                 *
                 * This also marks the state as visited.
                 */
                dist[neighbor][nextColor] = newDistance;


                /*
                 * Add the newly discovered state to the queue.
                 *
                 * BFS will process it at the appropriate next level.
                 */
                queue.offer(
                        new State(
                                neighbor,
                                nextColor
                        )
                );
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 8: CONVERT STATE DISTANCES TO NODE DISTANCES
         * ---------------------------------------------------------------
         *
         * For an original node, we may have:
         *
         *     dist[node][RED]
         *
         *     dist[node][BLUE]
         *
         * We need the shortest valid path regardless of the last color.
         *
         * Therefore:
         *
         *     answer[node] =
         *
         *         min(
         *             dist[node][RED],
         *             dist[node][BLUE]
         *         )
         *
         * If both states are unreachable:
         *
         *     answer[node] = -1
         *
         * Node 0 naturally returns 0 because both initial state
         * distances are zero.
         */
        int[] answer = new int[n];


        for (int node = 0; node < n; node++) {

            int redDistance = dist[node][RED];

            int blueDistance = dist[node][BLUE];


            /*
             * Neither state is reachable.
             */
            if (redDistance == -1 && blueDistance == -1) {

                answer[node] = -1;
            }


            /*
             * Only the red-ending state is reachable.
             */
            else if (blueDistance == -1) {

                answer[node] = redDistance;
            }


            /*
             * Only the blue-ending state is reachable.
             */
            else if (redDistance == -1) {

                answer[node] = blueDistance;
            }


            /*
             * Both states are reachable.
             *
             * Choose the shorter path.
             */
            else {

                answer[node] = Math.min(
                        redDistance,
                        blueDistance
                );
            }
        }


        return answer;
    }


    /*
     * =====================================================================
     * APPROACH 2: BFS WITH AN EXPLICIT NONE COLOR STATE
     * =====================================================================
     *
     * This is an alternative optimal implementation.
     *
     * Time Complexity:
     *
     *     O(n + E)
     *
     * Space Complexity:
     *
     *     O(n + E)
     *
     *
     * DIFFERENCE FROM APPROACH 1:
     *
     * Instead of starting with two artificial states:
     *
     *     (0, RED)
     *     (0, BLUE)
     *
     * We start with:
     *
     *     (0, NONE)
     *
     * From NONE, either color is allowed.
     *
     *
     * STATE ENCODING:
     *
     *     RED  = 0
     *     BLUE = 1
     *     NONE = 2
     *
     * Therefore:
     *
     *     dist[node][NONE]
     *
     * is used only for the initial state at node 0.
     */
    public int[] shortestAlternatingPathsWithNoneState(
            int n,
            int[][] redEdges,
            int[][] blueEdges) {


        /*
         * Build adjacency lists.
         */
        List<Integer>[][] graph = buildGraph(
                n,
                redEdges,
                blueEdges
        );


        /*
         * Three possible last-color values:
         *
         *     0 = RED
         *     1 = BLUE
         *     2 = NONE
         *
         * -1 means that the state has not been reached.
         */
        int[][] dist = new int[n][3];


        for (int node = 0; node < n; node++) {

            Arrays.fill(dist[node], -1);
        }


        /*
         * Start at node 0 with no previous edge color.
         *
         * Distance = 0.
         */
        dist[0][NONE] = 0;


        /*
         * One initial state instead of two artificial starting states.
         */
        Queue<State> queue = new ArrayDeque<>();

        queue.offer(new State(0, NONE));


        /*
         * BFS.
         */
        while (!queue.isEmpty()) {

            State current = queue.poll();

            int currentNode = current.node();

            int lastColor = current.lastColor();


            /*
             * -----------------------------------------------------------
             * TRY BOTH POSSIBLE NEXT COLORS
             * -----------------------------------------------------------
             *
             * nextColor = RED
             *
             * nextColor = BLUE
             *
             * We can take an edge only if:
             *
             *     nextColor != lastColor
             *
             * When lastColor == NONE:
             *
             *     Both colors are allowed.
             *
             * When lastColor == RED:
             *
             *     Only BLUE is allowed.
             *
             * When lastColor == BLUE:
             *
             *     Only RED is allowed.
             */
            for (int nextColor = RED;
                 nextColor <= BLUE;
                 nextColor++) {


                /*
                 * Same color as the previous edge:
                 *
                 * This violates the alternating-color condition.
                 */
                if (nextColor == lastColor) {

                    continue;
                }


                /*
                 * Explore every outgoing edge having nextColor.
                 */
                for (int neighbor : graph[currentNode][nextColor]) {


                    /*
                     * The state after traversing this edge is:
                     *
                     *     (neighbor, nextColor)
                     *
                     * We process it only on its first discovery.
                     */
                    if (dist[neighbor][nextColor] != -1) {

                        continue;
                    }


                    /*
                     * Every transition traverses one edge.
                     */
                    dist[neighbor][nextColor] =
                            dist[currentNode][lastColor] + 1;


                    /*
                     * Enqueue the new expanded state.
                     */
                    queue.offer(
                            new State(
                                    neighbor,
                                    nextColor
                            )
                    );
                }
            }
        }


        /*
         * Build the final answer.
         *
         * For node 0:
         *
         *     The answer is zero.
         *
         * For all other nodes:
         *
         *     Take the minimum of the red-ending and blue-ending states.
         *
         * The NONE state is only an initial state and is not considered
         * a path that uses an edge.
         */
        int[] answer = new int[n];


        for (int node = 0; node < n; node++) {

            if (node == 0) {

                answer[node] = 0;

                continue;
            }


            int redDistance = dist[node][RED];

            int blueDistance = dist[node][BLUE];


            if (redDistance == -1 && blueDistance == -1) {

                answer[node] = -1;
            }

            else if (redDistance == -1) {

                answer[node] = blueDistance;
            }

            else if (blueDistance == -1) {

                answer[node] = redDistance;
            }

            else {

                answer[node] = Math.min(
                        redDistance,
                        blueDistance
                );
            }
        }


        return answer;
    }


    /*
     * =====================================================================
     * APPROACH 3: DIJKSTRA ON THE EXPANDED STATE GRAPH
     * =====================================================================
     *
     * VALID, BUT NOT RECOMMENDED.
     *
     * Why is it valid?
     *
     * We have converted the original graph into an expanded graph.
     *
     * Every edge in that expanded graph has weight 1.
     *
     * Dijkstra supports non-negative edge weights.
     *
     * Therefore, it can solve the problem.
     *
     *
     * Why is it unnecessary?
     *
     * All edge weights are equal to 1.
     *
     * BFS already solves unweighted shortest paths in O(V + E).
     *
     * Dijkstra introduces priority-queue overhead.
     *
     *
     * Time Complexity:
     *
     *     O((n + E) log n)
     *
     * Space Complexity:
     *
     *     O(n + E)
     */
    public int[] shortestAlternatingPathsUsingDijkstra(
            int n,
            int[][] redEdges,
            int[][] blueEdges) {


        /*
         * Build color-separated adjacency lists.
         */
        List<Integer>[][] graph = buildGraph(
                n,
                redEdges,
                blueEdges
        );


        /*
         * State-space distances:
         *
         *     dist[node][RED]
         *     dist[node][BLUE]
         */
        int[][] dist = new int[n][2];


        for (int node = 0; node < n; node++) {

            Arrays.fill(dist[node], Integer.MAX_VALUE);
        }


        /*
         * Two artificial source states.
         *
         * Both have distance zero.
         */
        dist[0][RED] = 0;

        dist[0][BLUE] = 0;


        /*
         * PriorityQueue orders states by smallest distance.
         */
        PriorityQueue<DijkstraState> minHeap = new PriorityQueue<>(
                Comparator.comparingInt(DijkstraState::distance)
        );


        minHeap.offer(
                new DijkstraState(0, RED, 0)
        );

        minHeap.offer(
                new DijkstraState(0, BLUE, 0)
        );


        /*
         * Dijkstra.
         */
        while (!minHeap.isEmpty()) {

            /*
             * Extract the state with the smallest distance.
             */
            DijkstraState current = minHeap.poll();


            int currentNode = current.node();

            int lastColor = current.lastColor();

            int currentDistance = current.distance();


            /*
             * -----------------------------------------------------------
             * STALE STATE CHECK
             * -----------------------------------------------------------
             *
             * A state may have been inserted into the priority queue
             * and subsequently improved.
             *
             * Ignore outdated states.
             */
            if (currentDistance != dist[currentNode][lastColor]) {

                continue;
            }


            /*
             * Only the opposite color is allowed next.
             */
            int nextColor = 1 - lastColor;


            /*
             * Explore all outgoing edges of that color.
             */
            for (int neighbor : graph[currentNode][nextColor]) {


                /*
                 * Every edge has weight 1.
                 */
                int newDistance = currentDistance + 1;


                /*
                 * Relax the expanded-state edge.
                 */
                if (newDistance < dist[neighbor][nextColor]) {

                    dist[neighbor][nextColor] = newDistance;


                    /*
                     * Insert the improved state into the min-heap.
                     */
                    minHeap.offer(
                            new DijkstraState(
                                    neighbor,
                                    nextColor,
                                    newDistance
                            )
                    );
                }
            }
        }


        /*
         * Combine the two possible ending colors for every node.
         */
        int[] answer = new int[n];


        for (int node = 0; node < n; node++) {

            int redDistance = dist[node][RED];

            int blueDistance = dist[node][BLUE];


            if (redDistance == Integer.MAX_VALUE
                    && blueDistance == Integer.MAX_VALUE) {

                answer[node] = -1;
            }

            else {

                answer[node] = Math.min(
                        redDistance,
                        blueDistance
                );
            }
        }


        return answer;
    }


    /*
     * =====================================================================
     * HELPER: BUILD COLOR-SEPARATED ADJACENCY LISTS
     * =====================================================================
     *
     * Returns:
     *
     *     graph[node][RED]
     *
     *         Outgoing red neighbors.
     *
     *     graph[node][BLUE]
     *
     *         Outgoing blue neighbors.
     *
     *
     * IMPORTANT:
     *
     * The original graph may contain:
     *
     *     - Self-loops.
     *     - Parallel edges.
     *
     * We preserve them in the adjacency lists.
     *
     * The BFS distance array prevents duplicate expanded states
     * from being enqueued multiple times.
     */
    @SuppressWarnings("unchecked")
    private List<Integer>[][] buildGraph(
            int n,
            int[][] redEdges,
            int[][] blueEdges) {


        /*
         * Two adjacency lists per node:
         *
         *     Index 0 = RED
         *     Index 1 = BLUE
         */
        List<Integer>[][] graph = new ArrayList[n][2];


        /*
         * Initialize both color lists for every node.
         */
        for (int node = 0; node < n; node++) {

            graph[node][RED] = new ArrayList<>();

            graph[node][BLUE] = new ArrayList<>();
        }


        /*
         * Add red edges.
         */
        for (int[] edge : redEdges) {

            int from = edge[0];

            int to = edge[1];


            graph[from][RED].add(to);
        }


        /*
         * Add blue edges.
         */
        for (int[] edge : blueEdges) {

            int from = edge[0];

            int to = edge[1];


            graph[from][BLUE].add(to);
        }


        return graph;
    }


    /*
     * =====================================================================
     * FINAL APPROACH COMPARISON
     * =====================================================================
     *
     * APPROACH 1:
     *
     *     Multi-source BFS with two states per node.
     *
     *     State:
     *
     *         (node, lastColor)
     *
     *     Initialization:
     *
     *         (0, RED), (0, BLUE)
     *
     *     Time:
     *
     *         O(n + E)
     *
     *     Space:
     *
     *         O(n + E)
     *
     *     RECOMMENDED.
     *
     *
     * APPROACH 2:
     *
     *     BFS with explicit NONE state.
     *
     *     State:
     *
     *         (node, lastColor)
     *
     *     Initialization:
     *
     *         (0, NONE)
     *
     *     Time:
     *
     *         O(n + E)
     *
     *     Space:
     *
     *         O(n + E)
     *
     *     Equally optimal and conceptually explicit.
     *
     *
     * APPROACH 3:
     *
     *     Dijkstra on the expanded graph.
     *
     *     State:
     *
     *         (node, lastColor)
     *
     *     Time:
     *
     *         O((n + E) log n)
     *
     *     Space:
     *
     *         O(n + E)
     *
     *     Correct but unnecessary.
     *
     *
     * =====================================================================
     * INTERVIEW RECOMMENDATION
     * =====================================================================
     *
     * I would explain the solution in this order:
     *
     *     1. Ordinary BFS with only node as the state is insufficient.
     *
     *     2. The next possible edge depends on the last edge color.
     *
     *     3. Expand the state to (node, lastColor).
     *
     *     4. There are only 2n possible states.
     *
     *     5. Start BFS from both possible first-color states at node 0.
     *
     *     6. For every state, explore only the opposite-colored edges.
     *
     *     7. Use BFS because every transition costs one edge.
     *
     *     8. For each original node, take the minimum distance across
     *        its two possible last-color states.
     *
     * The final complexity is:
     *
     *     O(V + E) time.
     *
     *     O(V + E) space.
     *
     * This is the optimal graph solution for the problem.
     */
}
