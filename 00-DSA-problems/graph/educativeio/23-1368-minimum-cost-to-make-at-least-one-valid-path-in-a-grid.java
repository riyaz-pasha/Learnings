/**
 * ============================================================================
 * MINIMUM COST TO MAKE AT LEAST ONE VALID PATH IN A GRID - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Are the edge weights exactly and strictly 0 and 1?
 *    -> Why: This defines our algorithm choice. If weights are only 0 and 1, we can use 0-1 BFS instead of a heavy PriorityQueue.
 * Q: Can the original grid contain signs pointing completely out of bounds (e.g., an 'Up' sign at row 0)?
 *    -> Why: Prevents out-of-bounds exceptions when following the "0-cost" natural path. (Rule: Yes, they can).
 * Q: Can we visit the same cell multiple times if we find a cheaper path to it later?
 *    -> Why: Dictates how we track the "visited" state. A standard boolean array isn't enough; we need a cost array to allow cheaper re-entries.
 * Q: Will the grid always be at least 1x1?
 *    -> Why: Establishes our base case `(m == 1 && n == 1)`. 
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need to find a path from top-left to bottom-right. Following the grid's arrow 
 * costs 0. Going against the arrow costs 1. We are minimizing total cost. The binding constraint is 
 * avoiding the O(V log V) overhead of Dijkstra's algorithm on a dense grid where weights are extremely constrained.
 *
 * Approach 1: Dijkstra's Algorithm (Priority Queue)
 * - What I'd naturally try: Model the grid as a graph. Edges following the arrow have weight 0, other valid 
 *   adjacent cells have weight 1. Push `(0, 0, cost=0)` into a `PriorityQueue`. Always pop the cell with the 
 *   lowest current cost, evaluate its neighbors, and push them to the PQ.
 * - Why it works: Dijkstra is the standard algorithm for Single-Source Shortest Path (SSSP) with non-negative weights.
 * - Why it's suboptimal: A `PriorityQueue` takes O(log N) time to insert/extract. In a grid of size M*N, this 
 *   adds logarithmic overhead to every single move.
 * - Time Complexity: O(M * N * log(M * N)) — because we process M*N cells, and heap operations take log(V).
 * - Space Complexity: O(M * N) — because the `PriorityQueue` and `cost` tracking array scale with grid size.
 *
 * Approach 2: 0-1 BFS with a Deque (The Optimum)
 * - What property removes the bottleneck: The edge weights are STRICTLY 0 or 1. If we are at cost `C`, the only 
 *   possible next costs are `C` or `C + 1`. We don't need a heavy PriorityQueue to sort values like `C + 50`. 
 *   We just need a Double-Ended Queue (`Deque`). 
 * - What I'd try: Push `(0,0)` to a Deque. When evaluating neighbors:
 *   - If the move costs 0 (following the arrow), push it to the FRONT of the deque.
 *   - If the move costs 1 (changing the arrow), push it to the BACK of the deque.
 *   This beautifully guarantees that the deque is ALWAYS sorted by cost. We naturally process all 0-cost reachable 
 *   cells before touching the 1-cost cells.
 * - Time Complexity: O(M * N) — because each cell is processed and updated at most a constant number of times. 
 *   Pushing/popping from a Deque is strictly O(1).
 * - Space Complexity: O(M * N) — because we store a `cost` array of size M*N and the Deque holds at most O(M*N) elements.
 * - Decision: Approach 2 (0-1 BFS) is the undisputed champion here. It demonstrates mastery of advanced graph 
 *   traversal techniques specifically tuned to the constraints of the problem.
 *
 *
 * 3. EDGE CASES
 * ------------------------------------------------
 * - Grid is 1x1: The start is the target. Requires 0 moves/changes. Return 0 instantly.
 * - Perfect Path: The arrows natively guide you from start to finish. Returns 0.
 * - Spiral/Serpentine trap: A long winding 0-cost path exists, but a 1-cost shortcut exists. 0-1 BFS correctly 
 *   takes the long winding 0-cost path because 0-cost moves are always bumped to the front of the queue!
 * - Arrows pointing off the board: Evaluated safely. We calculate the theoretical out-of-bounds coordinate, 
 *   the bounds check rejects it, and we proceed to check the 1-cost valid neighbors.
 *
 *
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: "The 0-1 BFS Priority Illusion"
 * By adding 0-cost moves to the front of the queue, you are effectively teleporting to the end of a free path. 
 * It ensures you explore every single cell you can reach for "free" before you spend 1 dollar to break a wall.
 *
 * ASCII Diagram (The 0-cost Teleportation):
 * Grid: 
 * [Right(1), Right(1), Down(3)]
 * [Left(2),  Left(2),  Right(1)]
 * 
 * If we pop (0,0), we push (0,1) to the FRONT (cost 0) and (1,0) to the BACK (cost 1).
 * Deque: [(0,1|c=0), (1,0|c=1)]
 * We immediately process (0,1), which pushes (0,2) to the FRONT.
 * Deque: [(0,2|c=0), (1,0|c=1)]
 * We've explored the whole top row without ever touching the 1-cost move at the back!
 *
 * Dry Run:
 * Grid 2x2:
 * [1, 1]  (R, R) -> (0,1) points R (off board).
 * [2, 2]  (L, L) -> Target is (1,1).
 * 
 * Init: Deque = [(0,0)], cost = [[0, ∞], [∞, ∞]]
 * 1. Pop (0,0). Cost = 0.
 *    - Dir 1 (R): Matches grid. Cost 0. Next (0,1). cost[0][1]=0. Add FRONT. 
 *    - Dir 2 (L): Out of bounds.
 *    - Dir 3 (D): Cost 1. Next (1,0). cost[1][0]=1. Add BACK.
 *    - Dir 4 (U): Out of bounds.
 *    Deque: [(0,1), (1,0)]
 * 2. Pop (0,1). Cost = 0.
 *    - Dir 1 (R): Out of bounds.
 *    - Dir 2 (L): Cost 1. Next (0,0). cost[0][0] is 0. 1 < 0 is False. Ignore.
 *    - Dir 3 (D): Cost 1. Next (1,1). cost[1][1]=1. Add BACK.
 *    - Dir 4 (U): Out of bounds.
 *    Deque: [(1,0), (1,1)]
 * 3. Pop (1,0). Cost = 1.
 *    - All directions evaluated. No cheaper paths found.
 * 4. Pop (1,1). Cost = 1. TARGET REACHED! (Wait, cost to (1,1) is 1. Correct).
 *
 * Pitfalls:
 * - Marking a cell as "visited" with a boolean array upon popping. Since we can reach a cell via a 5-cost path 
 *   and later via a 2-cost path, we MUST use a `cost[][]` integer array and only enqueue if `new_cost < cost[r][c]`.
 * - Forgetting that the problem is 1-indexed for directions (1=R, 2=L, 3=D, 4=U) but arrays are 0-indexed.
 *
 * Pattern Recognition: 
 * - When you see: "Grid or Graph with edge weights strictly 0 and 1."
 * - Think: 0-1 BFS using a Deque.
 *
 *
 * 5. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if the modification cost was variable (e.g., changing to Left costs 2, changing to Down costs 5)?
 *  -> 0-1 BFS breaks because weights are no longer just 0 and 1. We must revert to Dijkstra's Algorithm with a PriorityQueue.
 * 
 * F2: What if we have a maximum budget `K` and want to find the shortest path in terms of steps?
 *  -> The graph state expands to 3D: `(row, col, budget)`. We use a standard BFS where we only queue valid neighbors 
 *     if they don't exceed `K` modifications, and we return the first path to hit the target.
 */

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

public class MinCostValidPath {

    /**
     * OPTIMAL APPROACH: 0-1 Breadth-First Search
     * Time Complexity: O(M * N) — Every cell is added to the Deque at most a few times, and operations are O(1).
     * Space Complexity: O(M * N) — For the minCost tracking array and the Deque.
     */
    public int minCost(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        
        // Edge Case: 1x1 grid requires no movement.
        if (m == 1 && n == 1) {
            return 0;
        }
        
        // Map directions exactly as stated in the problem description:
        // Index 0 -> 1: Right (0, 1)
        // Index 1 -> 2: Left (0, -1)
        // Index 2 -> 3: Down (1, 0)
        // Index 3 -> 4: Up (-1, 0)
        int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        
        // minCost[r][c] keeps track of the absolute minimum cost found so far to reach cell (r, c).
        // Initialized to infinity (or a sufficiently large number like Integer.MAX_VALUE).
        // e.g., On a 2x2 grid, minCost will start as [[MAX, MAX], [MAX, MAX]]
        int[][] minCost = new int[m][n];
        for (int[] row : minCost) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        
        // Deque stores the coordinates we need to process.
        // We use an int[] array where index 0 is row, index 1 is col.
        Deque<int[]> deque = new ArrayDeque<>();
        
        // Start at top-left corner
        deque.offerFirst(new int[]{0, 0});
        minCost[0][0] = 0;
        
        while (!deque.isEmpty()) {
            int[] current = deque.pollFirst();
            int r = current[0];
            int c = current[1];
            
            // Try all 4 possible directions
            for (int d = 0; d < 4; d++) {
                int nextR = r + dirs[d][0];
                int nextC = c + dirs[d][1];
                
                // Bounds check: if it points off the grid, we simply ignore this path
                if (nextR >= 0 && nextR < m && nextC >= 0 && nextC < n) {
                    
                    // The cost is 0 if the grid's sign (which is 1-indexed) matches our direction index (d + 1).
                    // Otherwise, we have to pay 1 to change the sign.
                    int costToMove = (grid[r][c] == d + 1) ? 0 : 1;
                    int newCost = minCost[r][c] + costToMove;
                    
                    // If we found a strictly cheaper way to reach the neighboring cell...
                    if (newCost < minCost[nextR][nextC]) {
                        minCost[nextR][nextC] = newCost;
                        
                        // THE 0-1 BFS MAGIC:
                        // If it's a free move, teleport it to the FRONT of the queue to evaluate it immediately.
                        // If it costs 1, put it at the BACK so we evaluate it only after exhausting all free moves.
                        if (costToMove == 0) {
                            deque.offerFirst(new int[]{nextR, nextC});
                        } else {
                            deque.offerLast(new int[]{nextR, nextC});
                        }
                    }
                }
            }
        }
        
        return minCost[m - 1][n - 1];
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        MinCostValidPath solver = new MinCostValidPath();

        System.out.println("--- Testing Min Cost to Make At Least One Valid Path ---");

        // Test Case 1: Standard snake path requiring 3 modifications
        // Grid:
        // [1, 1, 1, 1]
        // [2, 2, 2, 2]
        // [1, 1, 1, 1]
        // [2, 2, 2, 2]
        int[][] grid1 = {
            {1, 1, 1, 1},
            {2, 2, 2, 2},
            {1, 1, 1, 1},
            {2, 2, 2, 2}
        };
        // Expected: 3 (Modify end of row 0 to Down, end of row 1 to Down, end of row 2 to Down)
        System.out.println("Test Case 1 (Expected 3): " + solver.minCost(grid1));

        // Test Case 2: Perfect path exists naturally
        // [1, 1, 3]
        // [3, 2, 2]
        // [1, 1, 4] -> Target at (2,2)
        int[][] grid2 = {
            {1, 1, 3},
            {3, 2, 2},
            {1, 1, 4}
        };
        // Expected: 0 (The path naturally winds to the end)
        System.out.println("Test Case 2 (Expected 0): " + solver.minCost(grid2));

        // Test Case 3: 1x1 grid (Base case)
        int[][] grid3 = {{1}};
        // Expected: 0
        System.out.println("Test Case 3 (Expected 0): " + solver.minCost(grid3));

        // Test Case 4: The 0-cost Teleportation Trap
        // [1, 1]
        // [2, 2]
        int[][] grid4 = {
            {1, 1},
            {2, 2}
        };
        // Expected: 1 (Modify (0,1) to Down)
        System.out.println("Test Case 4 (Expected 1): " + solver.minCost(grid4));
    }
}














































/*
 * LeetCode 1368 - Minimum Cost to Make at Least One Valid Path in a Grid
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given an m x n grid.
 *
 * Every cell contains a direction:
 *
 *     1 = RIGHT  -> (row, col + 1)
 *     2 = LEFT   -> (row, col - 1)
 *     3 = DOWN   -> (row + 1, col)
 *     4 = UP     -> (row - 1, col)
 *
 * We start at:
 *
 *     (0, 0)
 *
 * We need to reach:
 *
 *     (m - 1, n - 1)
 *
 * We can modify the direction of any cell at a cost of 1.
 *
 * We can modify a particular cell's direction at most once.
 *
 * Return the minimum cost required to create at least one valid path
 * from the top-left cell to the bottom-right cell.
 *
 *
 * Constraints:
 *
 *     1 <= m, n <= 100
 *     1 <= grid[i][j] <= 4
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * Consider:
 *
 *     grid = [
 *         [1, 2],
 *         [4, 3]
 *     ]
 *
 * Directions:
 *
 *     1 = RIGHT
 *     2 = LEFT
 *     3 = DOWN
 *     4 = UP
 *
 * Represent the grid:
 *
 *          RIGHT       LEFT
 *
 *       (0,0) ------> (0,1)
 *         |              |
 *         |              |
 *         |              |
 *         v              v
 *
 *       (1,0) <------ (1,1)
 *          UP          DOWN
 *
 *
 * We start at (0,0).
 *
 * The direction at (0,0) is RIGHT.
 *
 * Therefore, we can move:
 *
 *     (0,0) -> (0,1)
 *
 * without modifying anything.
 *
 * Cost = 0.
 *
 * At (0,1), the direction is LEFT.
 *
 * But we need to move DOWN to reach (1,1).
 *
 * Therefore, we must modify the sign at (0,1).
 *
 * Modification cost = 1.
 *
 * Final path:
 *
 *     (0,0) -> (0,1) -> (1,1)
 *
 * Total cost:
 *
 *     0 + 1 = 1
 *
 * Answer = 1.
 *
 *
 * ========================================================================
 * 2. THE MOST IMPORTANT OBSERVATION
 * ========================================================================
 *
 * We are not trying to minimize the number of cells visited.
 *
 * We are trying to minimize the number of direction modifications.
 *
 * Consider standing at any cell (r, c).
 *
 * We can move to any of its valid adjacent cells:
 *
 *     RIGHT
 *     LEFT
 *     DOWN
 *     UP
 *
 * There are two possibilities for each move:
 *
 *     CASE 1: The current cell's sign already points to the neighbor.
 *
 *         Modification cost = 0.
 *
 *     CASE 2: The current cell's sign points in another direction.
 *
 *         We must modify the current cell's sign.
 *
 *         Modification cost = 1.
 *
 * Therefore, we can transform the grid into a weighted directed graph.
 *
 *
 * GRAPH MODEL:
 *
 *     Each cell = A vertex.
 *
 *     Each valid movement to an adjacent cell = A directed edge.
 *
 *     Edge weight:
 *
 *         0 -> Movement follows the current cell's sign.
 *
 *         1 -> Movement requires modifying the current cell's sign.
 *
 *
 * Example:
 *
 *     grid = [
 *         [1, 2],
 *         [4, 3]
 *     ]
 *
 * From cell (0,0), whose sign is RIGHT:
 *
 *     (0,0) -> (0,1)   Weight = 0
 *
 *     (0,0) -> (1,0)   Weight = 1
 *
 * Why?
 *
 *     Moving right follows the existing sign.
 *     Moving down requires changing RIGHT to DOWN.
 *
 * From cell (0,1), whose sign is LEFT:
 *
 *     (0,1) -> (0,0)   Weight = 0
 *
 *     (0,1) -> (1,1)   Weight = 1
 *
 * From cell (1,0), whose sign is UP:
 *
 *     (1,0) -> (0,0)   Weight = 0
 *
 *     (1,0) -> (1,1)   Weight = 1
 *
 * From cell (1,1), whose sign is DOWN:
 *
 *     Moving DOWN would leave the grid.
 *
 *     Therefore, only its valid adjacent moves can be considered,
 *     and both available moves require a modification.
 *
 *
 * IMPORTANT:
 *
 * This is a SHORTEST PATH problem with edge weights of either 0 or 1.
 *
 * We need to find:
 *
 *     Minimum sum of edge weights
 *
 * from:
 *
 *     (0,0)
 *
 * to:
 *
 *     (m-1,n-1)
 *
 *
 * ========================================================================
 * 3. WHY DOES THE EDGE-WEIGHT MODEL RESPECT "MODIFY ONCE ONLY"?
 * ========================================================================
 *
 * This is an important detail in the problem statement.
 *
 * Suppose a path visits the same cell multiple times and leaves it using
 * different directions.
 *
 * A single fixed sign cannot support two different outgoing directions.
 *
 * So, can our graph model incorrectly count such a path?
 *
 * No, because an optimal path can always be chosen to be SIMPLE:
 *
 *     A simple path does not visit the same vertex more than once.
 *
 * WHY?
 *
 * Every edge has a non-negative cost (0 or 1).
 *
 * If a path revisits a cell, the portion between the two occurrences
 * forms a cycle.
 *
 * We can remove that cycle and continue directly using the outgoing
 * edge from the later occurrence.
 *
 * The remaining path is valid, and removing the cycle cannot increase
 * the total cost.
 *
 * Therefore, there is always an optimal path without repeated cells.
 *
 * On such a path, every cell has only one outgoing direction.
 *
 * Consequently:
 *
 *     Each cell needs to be modified at most once.
 *
 * So our edge-weight model correctly represents the minimum number
 * of required sign modifications.
 *
 *
 * ========================================================================
 * 4. WHICH SHORTEST-PATH ALGORITHM SHOULD WE USE?
 * ========================================================================
 *
 * Our graph has:
 *
 *     Edge weights = 0 or 1.
 *
 * Consider the common shortest-path algorithms:
 *
 *
 * APPROACH A: ORDINARY BFS
 * ------------------------
 *
 * Ordinary BFS finds the shortest path when every edge has the same
 * weight.
 *
 * Here, edge weights can be different:
 *
 *     0 or 1.
 *
 * Therefore, ordinary BFS cannot guarantee the minimum modification cost.
 *
 * It might prefer a path containing fewer movements even though that path
 * requires more sign modifications.
 *
 * NOT SUITABLE.
 *
 *
 * APPROACH B: DIJKSTRA
 * --------------------
 *
 * Dijkstra handles non-negative edge weights.
 *
 * Our edge weights are 0 or 1, so Dijkstra is absolutely valid.
 *
 * However, a priority queue introduces additional overhead.
 *
 * Time Complexity:
 *
 *     O((V + E) log V)
 *
 * This works for the constraints, but we can do better.
 *
 *
 * APPROACH C: 0-1 BFS
 * ------------------
 *
 * This is the best algorithm for this problem.
 *
 * 0-1 BFS is a specialized version of Dijkstra for graphs where
 * all edge weights are either 0 or 1.
 *
 * Instead of a PriorityQueue, it uses a Deque.
 *
 * Time Complexity:
 *
 *     O(V + E)
 *
 * Since every grid cell has at most four outgoing edges:
 *
 *     V = m * n
 *
 *     E <= 4 * m * n
 *
 * Therefore:
 *
 *     O(V + E) = O(m * n)
 *
 * This is optimal for the implicit grid graph.
 *
 *
 * ========================================================================
 * 5. APPROACH 1: 0-1 BFS - RECOMMENDED
 * ========================================================================
 *
 * CORE IDEA:
 *
 * Maintain:
 *
 *     distance[r][c]
 *
 * This represents the minimum modification cost required to reach
 * cell (r, c) from (0,0).
 *
 * Initially:
 *
 *     distance[0][0] = 0
 *
 *     All other cells = INF
 *
 * We use a Deque instead of a normal queue.
 *
 *
 * WHY A DEQUE?
 *
 * In ordinary BFS:
 *
 *     Every edge has the same weight.
 *
 *     We simply add all newly discovered nodes to the back.
 *
 * In 0-1 BFS:
 *
 *     An edge can have weight 0 or 1.
 *
 * Therefore:
 *
 *     If edge weight = 0:
 *
 *         The new distance is equal to the current distance.
 *
 *         Add the neighbor to the FRONT of the deque.
 *
 *     If edge weight = 1:
 *
 *         The new distance is current distance + 1.
 *
 *         Add the neighbor to the BACK of the deque.
 *
 *
 * THIS IS THE MOST IMPORTANT 0-1 BFS RULE:
 *
 *     Weight 0 -> addFirst()
 *
 *     Weight 1 -> addLast()
 *
 *
 * WHY DOES THIS WORK?
 *
 * Suppose the current distance is 3.
 *
 * From the current cell, we discover:
 *
 *     Neighbor A through an edge of weight 0.
 *
 *         distance[A] = 3
 *
 *     Neighbor B through an edge of weight 1.
 *
 *         distance[B] = 4
 *
 * Clearly, Neighbor A should be processed before Neighbor B because
 * its current path cost is smaller.
 *
 * So:
 *
 *     A goes to the front.
 *
 *     B goes to the back.
 *
 * This maintains the non-decreasing distance order needed by
 * Dijkstra's algorithm without a priority queue.
 *
 *
 * ------------------------------------------------------------------------
 * STEP-BY-STEP ALGORITHM
 * ------------------------------------------------------------------------
 *
 * STEP 1: Initialize distance[][]
 *
 *     distance[r][c] = INF
 *
 *     distance[0][0] = 0
 *
 *
 * STEP 2: Initialize deque
 *
 *     Add (0,0) to the front.
 *
 *
 * STEP 3: Process cells
 *
 *     While deque is not empty:
 *
 *         current = deque.pollFirst()
 *
 *         For each of the four directions:
 *
 *             Calculate the next cell.
 *
 *             If next cell is outside the grid:
 *                 Skip it.
 *
 *             Calculate movement cost:
 *
 *                 If current cell's sign matches this direction:
 *                     movementCost = 0
 *
 *                 Otherwise:
 *                     movementCost = 1
 *
 *             Calculate candidate distance:
 *
 *                 newDistance =
 *                     distance[current] + movementCost
 *
 *             If newDistance < distance[next]:
 *
 *                 Update distance[next].
 *
 *                 If movementCost == 0:
 *
 *                     deque.addFirst(next)
 *
 *                 Else:
 *
 *                     deque.addLast(next)
 *
 *
 * STEP 4: Return:
 *
 *     distance[m-1][n-1]
 *
 *
 * ========================================================================
 * 6. DRY RUN - EXAMPLE 3
 * ========================================================================
 *
 * Input:
 *
 *     grid = [
 *         [1, 2],
 *         [4, 3]
 *     ]
 *
 *     m = 2
 *     n = 2
 *
 * Direction mapping:
 *
 *     1 = RIGHT
 *     2 = LEFT
 *     3 = DOWN
 *     4 = UP
 *
 *
 * INITIAL DISTANCES:
 *
 *     distance = [
 *         [0,   INF],
 *         [INF, INF]
 *     ]
 *
 * Deque:
 *
 *     [(0,0), cost=0]
 *
 *
 * ITERATION 1:
 *
 *     Remove (0,0), cost = 0.
 *
 *     Current cell sign = 1 = RIGHT.
 *
 *     Valid neighbors:
 *
 *         (0,1) -> RIGHT
 *
 *             Sign matches.
 *
 *             Edge cost = 0.
 *
 *             newDistance = 0 + 0 = 0.
 *
 *             Update distance[0][1] = 0.
 *
 *             Add (0,1) to FRONT.
 *
 *
 *         (1,0) -> DOWN
 *
 *             Sign does not match RIGHT.
 *
 *             Edge cost = 1.
 *
 *             newDistance = 0 + 1 = 1.
 *
 *             Update distance[1][0] = 1.
 *
 *             Add (1,0) to BACK.
 *
 *
 * Distances:
 *
 *     [
 *         [0,   0],
 *         [1, INF]
 *     ]
 *
 * Deque:
 *
 *     [(0,1), cost=0]
 *     [(1,0), cost=1]
 *
 *
 * ITERATION 2:
 *
 *     Remove (0,1), cost = 0.
 *
 *     Current cell sign = 2 = LEFT.
 *
 *     Valid neighbors:
 *
 *         (0,0) -> LEFT
 *
 *             Edge cost = 0.
 *
 *             Candidate distance = 0.
 *
 *             distance[0][0] is already 0.
 *
 *             No improvement.
 *
 *
 *         (1,1) -> DOWN
 *
 *             Sign does not match LEFT.
 *
 *             Edge cost = 1.
 *
 *             Candidate distance = 0 + 1 = 1.
 *
 *             Update distance[1][1] = 1.
 *
 *             Add (1,1) to BACK.
 *
 *
 * Distances:
 *
 *     [
 *         [0, 0],
 *         [1, 1]
 *     ]
 *
 * Deque:
 *
 *     [(1,0), cost=1]
 *     [(1,1), cost=1]
 *
 *
 * ITERATION 3:
 *
 *     Remove (1,0), cost = 1.
 *
 *     Current cell sign = 4 = UP.
 *
 *     Valid neighbors:
 *
 *         (0,0) -> UP
 *
 *             Edge cost = 0.
 *
 *             Candidate distance = 1.
 *
 *             Existing distance = 0.
 *
 *             No improvement.
 *
 *
 *         (1,1) -> RIGHT
 *
 *             Edge cost = 1.
 *
 *             Candidate distance = 2.
 *
 *             Existing distance = 1.
 *
 *             No improvement.
 *
 *
 * ITERATION 4:
 *
 *     Remove (1,1), cost = 1.
 *
 *     This is our destination.
 *
 *     Minimum cost = 1.
 *
 * RESULT = 1.
 *
 *
 * ========================================================================
 * 7. WHY DO WE NEED DISTANCE RELAXATION?
 * ========================================================================
 *
 * This is another very important detail.
 *
 * A common mistake is to use:
 *
 *     boolean[][] visited
 *
 * and mark a cell visited as soon as we add it to the deque.
 *
 * That is NOT generally correct for 0-1 BFS.
 *
 * WHY?
 *
 * A cell may first be discovered using a path costing 1.
 *
 * Later, another path may reach the same cell with cost 0.
 *
 * We must allow the distance to improve.
 *
 *
 * Consider:
 *
 *     Source -> A
 *
 * Suppose we discover A with cost 1.
 *
 * Later, another route reaches A with cost 0.
 *
 * If A was permanently marked visited during the first discovery,
 * we would ignore the better path.
 *
 * Therefore:
 *
 *     We use distance[] and relax edges.
 *
 *     We do not permanently mark a node visited when it is enqueued.
 *
 *
 * DO WE NEED A VISITED ARRAY AT ALL?
 *
 * No.
 *
 * The distance array is sufficient.
 *
 * A relaxation happens only when:
 *
 *     newDistance < distance[next]
 *
 * We also store the distance at the time a state was inserted.
 *
 * When removing a state from the deque, we skip it if it is stale:
 *
 *     state.cost != distance[state.cell]
 *
 * This prevents processing an outdated queue entry after a better
 * path to that cell has been found.
 *
 *
 * ========================================================================
 * 8. WHY CAN WE RETURN WHEN THE DESTINATION IS REMOVED FROM THE DEQUE?
 * ========================================================================
 *
 * 0-1 BFS maintains the same shortest-distance processing order as
 * Dijkstra's algorithm.
 *
 * The deque processes the non-stale states in non-decreasing distance
 * order.
 *
 * Therefore, when the destination is removed from the front with a
 * non-stale distance, its minimum possible cost has been finalized.
 *
 * We can safely return at that point.
 *
 * Notice the distinction:
 *
 *     Returning when destination is DISCOVERED:
 *
 *         Not safe.
 *
 *     Returning when destination is REMOVED from the deque with a
 *     non-stale distance:
 *
 *         Safe.
 *
 *
 * ========================================================================
 * 9. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     V = m * n
 *
 * Every cell is a vertex.
 *
 * Every cell has at most four outgoing edges.
 *
 * Therefore:
 *
 *     E <= 4 * m * n
 *
 *
 * TIME COMPLEXITY:
 *
 * 1. Initialize distance:
 *
 *     O(m * n)
 *
 * 2. Process deque:
 *
 *     0-1 BFS runs in:
 *
 *         O(V + E)
 *
 *     Since E = O(V):
 *
 *         O(V)
 *
 *     Therefore:
 *
 *         O(m * n)
 *
 * TOTAL:
 *
 *     O(m * n)
 *
 *
 * SPACE COMPLEXITY:
 *
 * distance[][]:
 *
 *     O(m * n)
 *
 * Deque:
 *
 *     O(m * n)
 *
 * No explicit adjacency list is needed.
 *
 * We generate the four neighbors directly.
 *
 * TOTAL:
 *
 *     O(m * n)
 *
 * With m,n <= 100:
 *
 *     Maximum number of cells = 10,000.
 *
 * This is easily manageable.
 *
 *
 * ========================================================================
 * 10. APPROACH 2: DIJKSTRA'S ALGORITHM
 * ========================================================================
 *
 * 0-1 BFS is the specialized algorithm for this problem.
 *
 * But Dijkstra is also completely valid.
 *
 * WHY?
 *
 * Dijkstra works for any graph with non-negative edge weights.
 *
 * Our weights are:
 *
 *     0 and 1.
 *
 * So Dijkstra can solve the problem directly.
 *
 *
 * CORE IDEA:
 *
 * Maintain:
 *
 *     distance[r][c]
 *
 * Use a PriorityQueue ordered by minimum distance.
 *
 * Every state contains:
 *
 *     row
 *     col
 *     currentCost
 *
 * Algorithm:
 *
 *     1. Initialize distance[0][0] = 0.
 *
 *     2. Add (0,0,0) to the min-heap.
 *
 *     3. Poll the state with the smallest cost.
 *
 *     4. If it is stale, skip it.
 *
 *     5. Relax all valid neighboring cells.
 *
 *     6. Add improved states to the priority queue.
 *
 *     7. Return when the destination is removed from the heap
 *        with its current minimum distance.
 *
 *
 * TIME COMPLEXITY:
 *
 *     O((V + E) log V)
 *
 * Since E = O(V):
 *
 *     O(V log V)
 *
 *     O(m * n * log(m * n))
 *
 *
 * SPACE COMPLEXITY:
 *
 *     O(V + E) including the lazy priority queue.
 *
 * Since E = O(V):
 *
 *     O(m * n)
 *
 *
 * WHEN SHOULD WE USE DIJKSTRA?
 *
 * Use Dijkstra when:
 *
 *     - Edge weights are arbitrary non-negative values.
 *     - We need a general-purpose weighted shortest-path algorithm.
 *
 * Use 0-1 BFS when:
 *
 *     - Every edge weight is exactly 0 or 1.
 *
 * For this problem, 0-1 BFS is better.
 *
 *
 * ========================================================================
 * 11. OTHER APPROACHES AND WHY THEY ARE NOT PREFERRED
 * ========================================================================
 *
 * ORDINARY BFS:
 *
 *     Not suitable because edge weights are different.
 *
 *     BFS minimizes the number of edges, not the sum of edge weights.
 *
 *
 * DFS:
 *
 *     DFS can explore paths, but it does not naturally guarantee
 *     the minimum total modification cost.
 *
 *     Enumerating all simple paths can be exponential.
 *
 *
 * BELLMAN-FORD:
 *
 *     It supports negative edge weights, so it can solve this problem.
 *
 *     However, its time complexity is:
 *
 *         O(V * E)
 *
 *     With up to 10,000 vertices and approximately 40,000 edges,
 *     this is unnecessarily expensive.
 *
 *
 * FLOYD-WARSHALL:
 *
 *     O(V^3)
 *
 *     This is not practical for 10,000 cells.
 *
 *
 * ========================================================================
 * 12. INTERVIEW TAKEAWAY - RECOGNIZING 0-1 BFS
 * ========================================================================
 *
 * Whenever a shortest-path problem has edge weights restricted to:
 *
 *     0 or 1
 *
 * Think about 0-1 BFS.
 *
 * The template:
 *
 *     Deque<State> deque;
 *
 *     distance[source] = 0;
 *
 *     deque.addFirst(source);
 *
 *     while (!deque.isEmpty()) {
 *
 *         State current = deque.pollFirst();
 *
 *         for (neighbor : neighbors(current)) {
 *
 *             int weight = edgeWeight(current, neighbor);
 *
 *             int newDistance = distance[current] + weight;
 *
 *             if (newDistance < distance[neighbor]) {
 *
 *                 distance[neighbor] = newDistance;
 *
 *                 if (weight == 0) {
 *                     deque.addFirst(neighbor);
 *                 } else {
 *                     deque.addLast(neighbor);
 *                 }
 *             }
 *         }
 *     }
 *
 *
 * REMEMBER:
 *
 *     Ordinary BFS:
 *
 *         All edges have equal weight.
 *
 *     0-1 BFS:
 *
 *         All edges have weight 0 or 1.
 *
 *     Dijkstra:
 *
 *         All edges have non-negative weights.
 *
 * This distinction is extremely useful in graph interviews.
 */


import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.PriorityQueue;


class Solution {

    /*
     * Direction indexes:
     *
     *     0 -> RIGHT
     *     1 -> LEFT
     *     2 -> DOWN
     *     3 -> UP
     *
     * The corresponding grid sign is:
     *
     *     directionIndex + 1
     *
     * For example:
     *
     *     directionIndex = 0
     *     grid sign = 1 = RIGHT
     */
    private static final int[] ROW_DELTA = {
            0, 0, 1, -1
    };

    private static final int[] COL_DELTA = {
            1, -1, 0, 0
    };

    private static final int INF = Integer.MAX_VALUE;


    /*
     * A state represents one cell and the cost with which we reached it.
     *
     * We store the cost at insertion time because a cell can be added
     * to the deque multiple times with different tentative distances.
     *
     * If a better path is found later, an older state becomes stale.
     *
     * Java record (Java 16+):
     *
     *     State(int row, int col, int cost)
     */
    private record State(int row, int col, int cost) {
    }


    /*
     * =====================================================================
     * APPROACH 1: 0-1 BFS
     * =====================================================================
     *
     * RECOMMENDED SOLUTION
     *
     * Time Complexity:
     *
     *     O(m * n)
     *
     * Space Complexity:
     *
     *     O(m * n)
     *
     * LeetCode method:
     *
     *     minCost(int[][] grid)
     */
    public int minCost(int[][] grid) {

        int m = grid.length;

        int n = grid[0].length;

        /*
         * ---------------------------------------------------------------
         * STEP 1: INITIALIZE DISTANCE ARRAY
         * ---------------------------------------------------------------
         *
         * distance[row][col]:
         *
         * Minimum modification cost required to reach this cell
         * from the starting cell (0,0).
         *
         * Initially, every cell is unreachable.
         *
         * So initialize all distances to INF.
         */
        int[][] distance = new int[m][n];

        for (int row = 0; row < m; row++) {

            Arrays.fill(distance[row], INF);
        }

        /*
         * We start at (0,0).
         *
         * No sign modification is needed just to stand at the source.
         */
        distance[0][0] = 0;


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE DEQUE
         * ---------------------------------------------------------------
         *
         * We use ArrayDeque because it supports:
         *
         *     addFirst()
         *     addLast()
         *     pollFirst()
         *
         * These operations are efficient.
         *
         * The deque replaces the PriorityQueue used by Dijkstra.
         */
        Deque<State> deque = new ArrayDeque<>();

        /*
         * Start from the top-left cell with cost zero.
         */
        deque.addFirst(new State(0, 0, 0));


        /*
         * ---------------------------------------------------------------
         * STEP 3: PROCESS THE DEQUE
         * ---------------------------------------------------------------
         */
        while (!deque.isEmpty()) {

            /*
             * Remove the state having the smallest current distance.
             *
             * In 0-1 BFS, the deque ordering ensures that non-stale
             * states are processed in non-decreasing distance order.
             */
            State current = deque.pollFirst();

            int row = current.row();

            int col = current.col();

            int currentCost = current.cost();


            /*
             * -----------------------------------------------------------
             * STALE STATE CHECK
             * -----------------------------------------------------------
             *
             * A cell may be inserted into the deque multiple times.
             *
             * Example:
             *
             *     First discovery:
             *
             *         distance[1][2] = 3
             *
             *         Insert State(1,2,3).
             *
             *     Later discovery:
             *
             *         distance[1][2] = 2
             *
             *         Insert State(1,2,2).
             *
             * The old state with cost 3 is now stale.
             *
             * When it is eventually removed from the deque:
             *
             *     currentCost = 3
             *
             *     distance[1][2] = 2
             *
             * Since they differ, skip this state.
             *
             * This avoids processing outdated information.
             */
            if (currentCost != distance[row][col]) {
                continue;
            }


            /*
             * -----------------------------------------------------------
             * EARLY EXIT
             * -----------------------------------------------------------
             *
             * We have removed the destination from the front of the deque
             * with a non-stale distance.
             *
             * Because 0-1 BFS processes states in non-decreasing
             * shortest-distance order, this distance is final.
             *
             * We can safely return it.
             */
            if (row == m - 1 && col == n - 1) {

                return currentCost;
            }


            /*
             * -----------------------------------------------------------
             * STEP 4: EXPLORE FOUR POSSIBLE DIRECTIONS
             * -----------------------------------------------------------
             *
             * directionIndex:
             *
             *     0 -> RIGHT
             *     1 -> LEFT
             *     2 -> DOWN
             *     3 -> UP
             */
            for (int directionIndex = 0;
                 directionIndex < 4;
                 directionIndex++) {

                /*
                 * Calculate the neighboring cell.
                 */
                int nextRow =
                        row + ROW_DELTA[directionIndex];

                int nextCol =
                        col + COL_DELTA[directionIndex];


                /*
                 * Ignore moves outside the grid.
                 *
                 * Notice that a cell's original sign might point
                 * outside the grid.
                 *
                 * We do not follow that direction because it does not
                 * lead to a valid cell.
                 *
                 * We only consider valid neighboring cells.
                 */
                if (nextRow < 0
                        || nextRow >= m
                        || nextCol < 0
                        || nextCol >= n) {

                    continue;
                }


                /*
                 * -------------------------------------------------------
                 * STEP 5: CALCULATE EDGE WEIGHT
                 * -------------------------------------------------------
                 *
                 * The current cell contains:
                 *
                 *     grid[row][col]
                 *
                 * Its original direction is:
                 *
                 *     1 = RIGHT
                 *     2 = LEFT
                 *     3 = DOWN
                 *     4 = UP
                 *
                 * The direction we are currently choosing is:
                 *
                 *     directionIndex + 1
                 *
                 * If they match:
                 *
                 *     No modification is needed.
                 *
                 *     edgeCost = 0
                 *
                 * Otherwise:
                 *
                 *     We need to modify the current cell's sign.
                 *
                 *     edgeCost = 1
                 */
                int edgeCost =
                        (grid[row][col] == directionIndex + 1)
                                ? 0
                                : 1;


                /*
                 * -------------------------------------------------------
                 * STEP 6: RELAX THE EDGE
                 * -------------------------------------------------------
                 *
                 * Candidate cost to reach the neighboring cell:
                 *
                 *     currentCost + edgeCost
                 *
                 * Remember:
                 *
                 *     edgeCost = 0:
                 *
                 *         We follow the existing sign.
                 *
                 *     edgeCost = 1:
                 *
                 *         We modify the current cell's sign.
                 */
                int newDistance = currentCost + edgeCost;


                /*
                 * Only update when we have found a strictly better path.
                 *
                 * This condition is important.
                 *
                 * It prevents repeatedly adding states when the new
                 * path does not improve the current best distance.
                 */
                if (newDistance < distance[nextRow][nextCol]) {

                    /*
                     * Update the best known distance to the neighbor.
                     */
                    distance[nextRow][nextCol] = newDistance;


                    /*
                     * ---------------------------------------------------
                     * STEP 7: CHOOSE DEQUE POSITION
                     * ---------------------------------------------------
                     *
                     * This is the central 0-1 BFS operation.
                     *
                     * If edgeCost == 0:
                     *
                     *     The distance did not increase.
                     *
                     *     This state should be processed before states
                     *     requiring an additional modification.
                     *
                     *     Add it to the FRONT.
                     *
                     * If edgeCost == 1:
                     *
                     *     The distance increased by one.
                     *
                     *     Add it to the BACK.
                     */
                    State nextState = new State(
                            nextRow,
                            nextCol,
                            newDistance
                    );

                    if (edgeCost == 0) {

                        deque.addFirst(nextState);

                    } else {

                        deque.addLast(nextState);
                    }
                }
            }
        }


        /*
         * In this problem, every grid cell can be reached from every
         * other grid cell by changing signs as necessary.
         *
         * Therefore, the destination is always reachable for a
         * non-empty rectangular grid.
         *
         * We still return the distance value for completeness.
         */
        return distance[m - 1][n - 1];
    }


    /*
     * =====================================================================
     * APPROACH 2: DIJKSTRA'S ALGORITHM
     * =====================================================================
     *
     * Time Complexity:
     *
     *     O((V + E) log V)
     *
     *     O(m * n * log(m * n))
     *
     * Space Complexity:
     *
     *     O(m * n)
     *
     * This is also a correct solution.
     *
     * Dijkstra works for any non-negative edge weights.
     *
     * Since this problem only has weights 0 and 1, 0-1 BFS is faster.
     */
    public int minCostUsingDijkstra(int[][] grid) {

        int m = grid.length;

        int n = grid[0].length;


        /*
         * Minimum cost to reach every cell.
         *
         * Initially, every cell is unreachable.
         */
        int[][] distance = new int[m][n];

        for (int row = 0; row < m; row++) {

            Arrays.fill(distance[row], INF);
        }


        /*
         * Source has distance zero.
         */
        distance[0][0] = 0;


        /*
         * PriorityQueue orders states by their current cost.
         *
         * Comparator.comparingInt is preferred over subtraction-based
         * comparators because subtraction can overflow in general.
         */
        PriorityQueue<State> minHeap = new PriorityQueue<>(
                Comparator.comparingInt(State::cost)
        );


        /*
         * Add the source.
         */
        minHeap.offer(new State(0, 0, 0));


        /*
         * Dijkstra.
         */
        while (!minHeap.isEmpty()) {

            /*
             * Remove the state with the smallest tentative distance.
             */
            State current = minHeap.poll();

            int row = current.row();

            int col = current.col();

            int currentCost = current.cost();


            /*
             * Ignore outdated states.
             *
             * A cell might have been inserted with a higher cost and
             * improved later.
             */
            if (currentCost != distance[row][col]) {
                continue;
            }


            /*
             * The destination has been removed from the min-heap
             * with its final minimum distance.
             *
             * We can return immediately.
             */
            if (row == m - 1 && col == n - 1) {

                return currentCost;
            }


            /*
             * Explore all four valid neighboring cells.
             */
            for (int directionIndex = 0;
                 directionIndex < 4;
                 directionIndex++) {

                int nextRow =
                        row + ROW_DELTA[directionIndex];

                int nextCol =
                        col + COL_DELTA[directionIndex];


                /*
                 * Ignore out-of-bounds cells.
                 */
                if (nextRow < 0
                        || nextRow >= m
                        || nextCol < 0
                        || nextCol >= n) {

                    continue;
                }


                /*
                 * Determine whether we need to modify the current cell.
                 *
                 * Matching direction -> 0
                 * Different direction -> 1
                 */
                int edgeCost =
                        (grid[row][col] == directionIndex + 1)
                                ? 0
                                : 1;


                /*
                 * Calculate the new path cost.
                 */
                int newDistance = currentCost + edgeCost;


                /*
                 * Relax the edge if we found a cheaper path.
                 */
                if (newDistance < distance[nextRow][nextCol]) {

                    distance[nextRow][nextCol] = newDistance;


                    /*
                     * Dijkstra always inserts into the priority queue.
                     *
                     * The heap determines which state should be
                     * processed next.
                     */
                    minHeap.offer(
                            new State(
                                    nextRow,
                                    nextCol,
                                    newDistance
                            )
                    );
                }
            }
        }


        return distance[m - 1][n - 1];
    }


    /*
     * =====================================================================
     * APPROACH COMPARISON
     * =====================================================================
     *
     * Let:
     *
     *     V = m * n
     *
     *     E <= 4 * m * n
     *
     *
     * Algorithm                  Time Complexity       Space Complexity
     * ------------------------------------------------------------------
     *
     * Ordinary BFS               Not suitable          -
     *
     * DFS enumeration            Exponential            O(V) recursion
     *
     * Bellman-Ford               O(V * E)               O(V)
     *
     * Dijkstra                   O((V+E) log V)         O(V+E)
     *
     * 0-1 BFS                    O(V + E)               O(V)
     *
     *
     * FINAL RECOMMENDATION:
     *
     * Use minCost(), which implements 0-1 BFS.
     *
     * Why?
     *
     *     - The graph has edge weights restricted to 0 and 1.
     *     - 0-1 BFS is specifically designed for this situation.
     *     - It avoids the overhead of a PriorityQueue.
     *     - It runs in linear time relative to the number of vertices
     *       and edges.
     *
     *
     * THE MOST IMPORTANT TEMPLATE TO REMEMBER:
     *
     *     if (newDistance < distance[next]) {
     *
     *         distance[next] = newDistance;
     *
     *         if (edgeWeight == 0) {
     *
     *             deque.addFirst(next);
     *
     *         } else {
     *
     *             deque.addLast(next);
     *         }
     *     }
     *
     *
     * This pattern applies to many shortest-path problems where
     * edge weights are only 0 or 1.
     */
}
