/**
 * ============================================================================
 * SHORTEST PATH IN A GRID WITH OBSTACLES ELIMINATION - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Can we move diagonally?
 *    -> Why: Determines the branching factor of our traversal. (Rule: No, only 4-directional).
 * Q: Are the start (0,0) and end (m-1,n-1) guaranteed to be empty (0)?
 *    -> Why: Prevents instant failure conditions at the exact boundaries. (Rule: Yes, guaranteed 0).
 * Q: Is k always positive, and does it have an upper bound?
 *    -> Why: If k is massively large, we might not need to search at all. (Rule: 1 <= k <= m*n).
 * Q: Can we revisit cells if we come back with a better remaining 'k'?
 *    -> Why: Clarifies how "visited" states work. A cell isn't just visited; it's visited *with a specific budget*.
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need the shortest path in an unweighted grid, which normally screams BFS. 
 * However, the binding constraint is the "budget" of k obstacles. A standard BFS fails because arriving 
 * at a cell via a longer path might actually be *better* if that path preserves more of the 'k' budget 
 * for future walls. 
 *
 * Approach 1: Depth-First Search (DFS) with Backtracking
 * - What I'd try: Start at (0,0). Recursively try all 4 directions. Pass along the `steps` taken and the 
 *   `k` remaining. Keep track of the minimum steps to reach the end.
 * - Why it works: It exhaustively explores every possible path and obstacle-breaking combination.
 * - Why it's too slow: It blindly explores the same cells repeatedly through different meandering paths.
 * - Time Complexity: O(4^(m*n)) — because at each of the m*n cells, we can branch in 4 directions, leading 
 *   to exponential path combinations.
 * - Space Complexity: O(m*n) — because the deepest the recursion stack can go is visiting every cell once 
 *   in a snake-like pattern.
 *
 * Approach 2: State-Space BFS (3D Boolean Array)
 * - What work is being repeated in DFS: We recalculate paths from a cell even if we've already reached 
 *   that exact cell with the exact same budget of `k`.
 * - What property removes the bottleneck: The graph state isn't just 2D `(row, col)`. It's 3D: `(row, col, k)`. 
 *   If we use a Queue for BFS and a `boolean[m][n][k+1]` visited array, the *first* time we reach any state 
 *   `(r, c, current_k)`, it is mathematically guaranteed to be the shortest path to that specific state.
 * - What I'd try: Push `(0, 0, initial_k)` to a Queue. Expand level by level. Mark `visited[r][c][current_k] = true`.
 * - Time Complexity: O(m * n * k) — because the total number of unique states in our 3D graph is m * n * k, 
 *   and we process each state exactly once (exploring 4 neighbors).
 * - Space Complexity: O(m * n * k) — because we store a 3D boolean array of this size, and the Queue can 
 *   hold up to O(m * n * k) elements in the worst-case wide graph.
 *
 * Approach 3: Optimized State-Space BFS (2D int Array & Manhattan Early Exit) - THE OPTIMUM
 * - What property removes the bottleneck: We don't actually care about reaching a cell with *every* possible `k`. 
 *   If we reach `(r, c)` with `k=3`, we absolutely don't care if we later reach it with `k=1` in the same number 
 *   of steps. We only ever want to process a cell if the `k` we bring to it is *strictly greater* than the best 
 *   `k` we've ever brought to it before. 
 *   Furthermore, if our starting `k` is large enough to blast through every wall in a straight line, we don't 
 *   need to search at all!
 * - What I'd try: Use an `int[][] visited` array initialized to -1. It stores the *maximum k* we had when we 
 *   arrived at `(r, c)`. We only push to the Queue if `next_k > visited[r][c]`. Also, add an O(1) early exit 
 *   if `k >= m + n - 2` (the Manhattan distance).
 * - Time Complexity: O(m * n * k) — because although heavily pruned, in a worst-case maze, we might visit a 
 *   cell multiple times if a longer path yields a strictly higher `k`.
 * - Space Complexity: O(m * n) — because we compressed the 3D boolean array into a 2D integer array, drastically 
 *   saving memory. The queue is also implicitly kept much smaller by the aggressive pruning.
 * - Decision: Approach 3 is what I'd write in an interview. The 2D array is much cleaner to initialize and 
 *   reason about, and the Manhattan shortcut shows strong problem-awareness.
 *
 *
 * 3. EDGE CASES
 * ------------------------------------------------
 * - Grid is 1x1: Start is the target. Needs 0 steps. Must be handled before any queue processing.
 * - Infinite Power (k >= m + n - 2): We have enough k to take the literal shortest geometric path, ignoring 
 *   all obstacles. Return `m + n - 2` instantly.
 * - Complete Blockade: A thick wall of 1s (e.g., 2 cells thick) and we only have k=1. Queue exhausts, returns -1.
 * - Zero Budget: k=0 initially. We can only walk on 0s. (Constraints say k>=1, but good to handle logically).
 *
 *
 * 4. KEY INSIGHT, DIAGRAM & DRY RUN
 * ------------------------------------------------
 * Key Insight: A standard BFS prevents revisiting a cell. A "State-Space" BFS prevents revisiting a *state*. 
 * By defining the state as "reaching cell (X, Y) with K power remaining", we map a complex conditional 
 * problem into a simple 3D unweighted graph. 
 *
 * ASCII Diagram (Why standard BFS fails):
 * [0, 1, 0, 0]
 * [0, 1, 0, 0]
 * [0, 0, 0, Target]
 * 
 * If k=1.
 * Path A (smash wall): (0,0) -> (0,1) -> (0,2) -> (0,3). Reaches (0,2) in 2 steps, k=0.
 * Path B (go around): (0,0) -> (1,0) -> (2,0) -> (2,1) -> (2,2) -> (1,2) -> (0,2). Reaches (0,2) in 6 steps, k=1.
 * 
 * If the target is heavily walled later, Path A fails because it has no `k` left. 
 * Path B succeeds. We MUST allow Path B to revisit (0,2) because it brings a better `k` (1 vs 0).
 *
 * Dry Run: 
 * Grid 3x3, k=1.
 * [0, 1, 1]
 * [1, 1, 1]
 * [1, 1, 0] Target is (2,2).
 * 
 * Init: visited = [[-1,-1,-1], [-1,-1,-1], [-1,-1,-1]]. Queue = [{r:0, c:0, k:1, steps:0}]. visited[0][0] = 1.
 * 1. Pop (0,0, k=1, steps=0). 
 *    - Go right to (0,1). It's a 1. next_k = 1 - 1 = 0. 0 > visited[0][1](-1). Push (0,1, k=0, steps=1). visited[0][1] = 0.
 *    - Go down to (1,0). It's a 1. next_k = 1 - 1 = 0. 0 > visited[1][0](-1). Push (1,0, k=0, steps=1). visited[1][0] = 0.
 * 2. Pop (0,1, k=0, steps=1).
 *    - Go right to (0,2). It's a 1. next_k = 0 - 1 = -1. Ignore (out of budget).
 * 3. Pop (1,0, k=0, steps=1).
 *    - Go down to (2,0). It's a 1. next_k = 0 - 1 = -1. Ignore.
 * Queue empty. Target not reached. Return -1.
 * 
 * 
 * 5. PITFALLS & PATTERN RECOGNITION
 * ------------------------------------------------
 * - Pitfall 1: Using `boolean[][] visited`. It wrongly assumes all visits to a cell are functionally equal.
 * - Pitfall 2: Using a `Set<String>` for state like `visited.add(r + "," + c + "," + k)`. String concatenation 
 *   in a BFS loop creates immense garbage collection overhead and easily causes Time Limit Exceeded (TLE).
 * - Pitfall 3: Not using `next_k > visited[r][c]`. If you use `next_k >= visited[r][c]`, you invite infinite 
 *   loops back and forth between empty cells with the same `k`.
 * 
 * Pattern Recognition: "Shortest path + constrained resource (budget, stamina, wall-breaks)" 
 * -> State-Space BFS.
 * - Similar Problems: "Cheapest Flights Within K Stops" (State = Node + Stops), "Path With Maximum Gold".
 *
 *
 * 6. FOLLOW-UPS
 * ------------------------------------------------
 * F1: What if the grid is massive (1000x1000), but obstacles are rare?
 *  -> Standard BFS explores radically in a circle. We should use A* Search (PriorityQueue). Our heuristic 
 *     would be the Manhattan distance to the target. This directs the search straight toward the end.
 * 
 * F2: What if breaking an obstacle isn't a hard limit 'k', but costs a specific amount of time/money?
 *  -> The graph becomes weighted. We drop the Queue and use Dijkstra's Algorithm (Min-Heap), where the state 
 *     is `(row, col)` and the weight is the total cost spent so far.
 * 
 * F3: How do we return the actual shortest path taken, not just the number of steps?
 *  -> We modify the queue payload to store a reference to its parent state. `class State { int r, c, k; State parent; }`.
 *     When we reach the end, we traverse `parent` references backward to (0,0) to reconstruct the path.
 */

import java.util.LinkedList;
import java.util.Queue;
import java.util.Arrays;

public class ShortestPathObstacles {

    // Using a record to keep the Queue payload clean and readable
    record State(int row, int col, int k, int steps) {}

    /**
     * OPTIMAL APPROACH: State-Space BFS with 2D Visited Array & Early Exit
     * Time Complexity: O(m * n * k)
     * Space Complexity: O(m * n)
     */
    public int shortestPath(int[][] grid, int k) {
        int m = grid.length;
        int n = grid[0].length;
        
        // Edge Case: 1x1 grid. We are already at the target.
        if (m == 1 && n == 1) {
            return 0;
        }
        
        // Optimization: Manhattan Distance Early Exit
        // The absolute shortest path on an empty grid takes (m - 1) + (n - 1) = m + n - 2 steps.
        // If our budget 'k' is greater than or equal to this distance, we can just walk blindly 
        // in an L-shape or stair-step directly to the target, smashing every obstacle in our way.
        if (k >= m + n - 2) {
            return m + n - 2;
        }
        
        // visited[r][c] stores the MAXIMUM 'k' (budget) remaining when we arrived at cell (r, c).
        // Initialized to -1 because a valid 'k' can be 0.
        int[][] visited = new int[m][n];
        for (int[] row : visited) {
            Arrays.fill(row, -1);
        }
        
        Queue<State> queue = new LinkedList<>();
        queue.offer(new State(0, 0, k, 0));
        visited[0][0] = k;
        
        // Standard 4-directional offsets: Up, Down, Left, Right
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        
        while (!queue.isEmpty()) {
            State curr = queue.poll();
            
            // Explore all 4 neighbors
            for (int[] dir : directions) {
                int nextR = curr.row() + dir[0];
                int nextC = curr.col() + dir[1];
                
                // Bounds check
                if (nextR >= 0 && nextR < m && nextC >= 0 && nextC < n) {
                    
                    // Deduct 1 from budget if the next cell is an obstacle (1), else deduct 0
                    int nextK = curr.k() - grid[nextR][nextC];
                    
                    // Are we at the target? 
                    // (Checked here before adding to queue saves one full queue pop cycle)
                    if (nextR == m - 1 && nextC == n - 1 && nextK >= 0) {
                        return curr.steps() + 1;
                    }
                    
                    // Pruning Condition:
                    // 1. nextK >= 0 -> We haven't overspent our budget.
                    // 2. nextK > visited[nextR][nextC] -> This is the magic check. We only process this 
                    //    path if it brings a STRICTLY BETTER budget to this cell than any previous path.
                    if (nextK >= 0 && nextK > visited[nextR][nextC]) {
                        visited[nextR][nextC] = nextK; // Record our new best budget for this cell
                        queue.offer(new State(nextR, nextC, nextK, curr.steps() + 1));
                    }
                }
            }
        }
        
        // Queue exhausted, never reached bottom-right
        return -1;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        ShortestPathObstacles solver = new ShortestPathObstacles();

        System.out.println("--- Testing Shortest Path with Obstacles Elimination ---");

        // Test Case 1: Standard routing around and through walls
        // Path can blast through one wall to save steps.
        int[][] grid1 = {
            {0, 1, 0, 0},
            {0, 1, 0, 1},
            {0, 0, 0, 0}
        };
        int k1 = 1;
        System.out.println("Test Case 1 (Expected 5): " + solver.shortestPath(grid1, k1));

        // Test Case 2: Insufficient budget
        // Requires breaking 2 walls, but k=1. Unreachable.
        int[][] grid2 = {
            {0, 1, 1},
            {1, 1, 1},
            {1, 1, 0}
        };
        int k2 = 1;
        System.out.println("Test Case 2 (Expected -1): " + solver.shortestPath(grid2, k2));

        // Test Case 3: Early Exit Manhattan logic
        // Heavily walled, but we have massive budget k=10.
        int[][] grid3 = {
            {0, 1, 1},
            {1, 1, 1},
            {1, 1, 0}
        };
        int k3 = 10; 
        System.out.println("Test Case 3 (Expected 4): " + solver.shortestPath(grid3, k3));
        
        // Test Case 4: Re-visiting cell with better 'k' requirement
        // (Diagrammed in the study notes)
        int[][] grid4 = {
            {0, 1, 0, 0, 0},
            {0, 1, 0, 1, 0},
            {0, 0, 0, 1, 0}
        };
        int k4 = 1;
        // Optimal is actually walking around the first wall, saving k=1 to blast the second wall.
        // If we blasted the first wall, we'd fail at the second.
        System.out.println("Test Case 4 (Expected 6): " + solver.shortestPath(grid4, k4));

        // Test Case 5: 1x1 Edge Case
        int[][] grid5 = {{0}};
        int k5 = 1;
        System.out.println("Test Case 5 (Expected 0): " + solver.shortestPath(grid5, k5));
    }
}












































import java.util.*;

/**
 * Shortest Path in a Grid with Obstacle Elimination
 *
 * Problem:
 * --------
 * We are given a grid where:
 *
 *     0 = empty cell
 *     1 = obstacle
 *
 * We start at:
 *
 *     (0, 0)
 *
 * and need to reach:
 *
 *     (rows - 1, cols - 1)
 *
 * We can move up, down, left, or right.
 *
 * We are allowed to eliminate at most `k` obstacles.
 *
 * Return the minimum number of steps required to reach the destination.
 *
 * If the destination cannot be reached, return -1.
 *
 *
 * ---------------------------------------------------------------
 * Key Observation
 * ---------------------------------------------------------------
 *
 * A normal BFS on `(row, col)` is NOT enough.
 *
 * Why?
 *
 * Consider reaching the same cell:
 *
 *     (2, 3)
 *
 * in two different ways:
 *
 *     Path A -> reached (2, 3) with 0 eliminations remaining
 *
 *     Path B -> reached (2, 3) with 2 eliminations remaining
 *
 * These are NOT equivalent states.
 *
 * From Path B, we can still eliminate obstacles.
 *
 * From Path A, we cannot.
 *
 *
 * Therefore, our BFS state must contain:
 *
 *     (row, col, remainingEliminations)
 *
 *
 * So instead of thinking:
 *
 *     visited[row][col]
 *
 * we need:
 *
 *     visited[row][col][remainingEliminations]
 *
 *
 * ---------------------------------------------------------------
 * Why BFS?
 * ---------------------------------------------------------------
 *
 * Every move has exactly the same cost:
 *
 *     1 step
 *
 * BFS explores the grid level by level:
 *
 *     Level 0 -> starting position
 *     Level 1 -> positions reachable in 1 step
 *     Level 2 -> positions reachable in 2 steps
 *     ...
 *
 * Therefore, the first time we reach the destination,
 * we have found the shortest possible path.
 *
 *
 * ---------------------------------------------------------------
 * State Representation
 * ---------------------------------------------------------------
 *
 * State:
 *
 *     (row, col, remainingEliminations)
 *
 * Example:
 *
 *     (2, 3, 1)
 *
 * means:
 *
 *     "We are at row 2, column 3 and can still eliminate
 *      1 obstacle."
 *
 *
 * ---------------------------------------------------------------
 * Time Complexity
 * ---------------------------------------------------------------
 *
 * Number of possible states:
 *
 *     rows * cols * (k + 1)
 *
 * Each state has at most 4 neighbors.
 *
 * Therefore:
 *
 *     Time:  O(rows * cols * k)
 *
 *     Space: O(rows * cols * k)
 *
 * ---------------------------------------------------------------
 */
public class Solution {

    /**
     * Represents one BFS state.
     *
     * A state is more than just a grid position.
     *
     * We also need to know how many obstacle eliminations
     * are still available.
     */
    record State(
            int row,
            int col,
            int remainingEliminations
    ) {}

    /**
     * Four possible movement directions:
     *
     *     up
     *     down
     *     right
     *     left
     */
    private static final int[][] DIRECTIONS = {
            {-1, 0}, // up
            {1, 0},  // down
            {0, 1},  // right
            {0, -1}  // left
    };

    public int shortestPath(int[][] grid, int k) {

        int rows = grid.length;
        int columns = grid[0].length;


        /*
         * ============================================================
         * STEP 1: HANDLE THE START == DESTINATION CASE
         * ============================================================
         *
         * If the grid contains only one cell:
         *
         *     [0]
         *
         * we are already at the destination.
         *
         * Therefore, the number of steps is 0.
         */
        if (rows == 1 && columns == 1) {
            return 0;
        }


        /*
         * ============================================================
         * STEP 2: CREATE THE VISITED ARRAY
         * ============================================================
         *
         * This is a 3-dimensional array:
         *
         *     visited[row][column][remainingEliminations]
         *
         *
         * Why 3 dimensions?
         *
         * Because the following two states are different:
         *
         *     (2, 3, 0)
         *     (2, 3, 2)
         *
         * Both are at the same cell, but the second state has
         * more resources available.
         *
         *
         * Example:
         *
         *     visited[2][3][2] = true
         *
         * means:
         *
         *     "We have already reached (2,3) with 2 eliminations
         *      remaining."
         *
         *
         * We use `boolean` because we only need to know whether
         * a particular state has already been explored.
         */
        boolean[][][] visited =
                new boolean[rows][columns][k + 1];


        /*
         * ============================================================
         * STEP 3: CREATE THE BFS QUEUE
         * ============================================================
         *
         * BFS uses a FIFO queue:
         *
         *     First In -> First Out
         *
         * Each element in the queue represents:
         *
         *     (row, column, remaining eliminations)
         */
        Queue<State> queue = new ArrayDeque<>();


        /*
         * ============================================================
         * STEP 4: ADD THE STARTING STATE
         * ============================================================
         *
         * We start at:
         *
         *     (0, 0)
         *
         * and initially have all `k` eliminations available.
         *
         * So the starting state is:
         *
         *     (0, 0, k)
         */
        queue.offer(new State(0, 0, k));

        /*
         * Mark the starting state as visited.
         *
         * This means:
         *
         *     "We have already reached (0,0) with k eliminations
         *      remaining."
         */
        visited[0][0][k] = true;


        /*
         * `steps` represents the BFS level.
         *
         * Initially:
         *
         *     steps = 0
         *
         * because we have not moved anywhere yet.
         */
        int steps = 0;


        /*
         * ============================================================
         * STEP 5: START BFS
         * ============================================================
         */
        while (!queue.isEmpty()) {

            /*
             * ========================================================
             * PROCESS ONE BFS LEVEL
             * ========================================================
             *
             * Every state currently in the queue represents a
             * position reachable in exactly `steps` moves.
             *
             * We capture the current queue size so that we process
             * exactly one BFS level at a time.
             */
            int statesInCurrentLevel = queue.size();


            /*
             * Process every state at this distance.
             */
            for (int i = 0; i < statesInCurrentLevel; i++) {

                State currentState = queue.poll();

                int currentRow = currentState.row();
                int currentColumn = currentState.col();
                int remainingEliminations =
                        currentState.remainingEliminations();


                /*
                 * ====================================================
                 * STEP 6: CHECK DESTINATION
                 * ====================================================
                 *
                 * Because BFS processes states level by level,
                 * the first time we reach the destination,
                 * `steps` is guaranteed to be the shortest distance.
                 */
                if (currentRow == rows - 1 &&
                        currentColumn == columns - 1) {

                    return steps;
                }


                /*
                 * ====================================================
                 * STEP 7: EXPLORE FOUR DIRECTIONS
                 * ====================================================
                 *
                 * From the current cell, try:
                 *
                 *     up
                 *     down
                 *     left
                 *     right
                 */
                for (int[] direction : DIRECTIONS) {

                    int nextRow =
                            currentRow + direction[0];

                    int nextColumn =
                            currentColumn + direction[1];


                    /*
                     * =================================================
                     * STEP 8: CHECK BOUNDS
                     * =================================================
                     *
                     * Ignore positions outside the grid.
                     *
                     * Valid row:
                     *
                     *     0 <= row < rows
                     *
                     * Valid column:
                     *
                     *     0 <= column < columns
                     */
                    if (nextRow < 0 ||
                            nextColumn < 0 ||
                            nextRow >= rows ||
                            nextColumn >= columns) {

                        continue;
                    }


                    /*
                     * =================================================
                     * STEP 9: CALCULATE REMAINING ELIMINATIONS
                     * =================================================
                     *
                     * The value of the next cell is either:
                     *
                     *     0 -> empty cell
                     *     1 -> obstacle
                     *
                     *
                     * If it is an empty cell:
                     *
                     *     newRemaining = remaining - 0
                     *                    = remaining
                     *
                     *
                     * If it is an obstacle:
                     *
                     *     newRemaining = remaining - 1
                     *
                     *
                     * So we can calculate both cases with:
                     *
                     *     remaining - grid[nextRow][nextColumn]
                     */
                    int newRemainingEliminations =
                            remainingEliminations
                                    - grid[nextRow][nextColumn];


                    /*
                     * If the value becomes negative, we don't have
                     * enough eliminations to enter this cell.
                     *
                     * Example:
                     *
                     *     remaining = 0
                     *     next cell = obstacle (1)
                     *
                     *     newRemaining = 0 - 1 = -1
                     *
                     * Therefore, this move is invalid.
                     */
                    if (newRemainingEliminations < 0) {
                        continue;
                    }


                    /*
                     * =================================================
                     * STEP 10: CHECK WHETHER THIS STATE WAS VISITED
                     * =================================================
                     *
                     * IMPORTANT:
                     *
                     * We do NOT check only:
                     *
                     *     visited[nextRow][nextColumn]
                     *
                     *
                     * We check:
                     *
                     *     visited[nextRow]
                     *             [nextColumn]
                     *             [newRemainingEliminations]
                     *
                     *
                     * Because reaching the same cell with different
                     * numbers of remaining eliminations represents
                     * different states.
                     *
                     * Example:
                     *
                     *     (2,3,0)
                     *     (2,3,2)
                     *
                     * These must be treated separately.
                     */
                    if (visited[nextRow]
                            [nextColumn]
                            [newRemainingEliminations]) {

                        continue;
                    }


                    /*
                     * =================================================
                     * STEP 11: MARK STATE AS VISITED
                     * =================================================
                     *
                     * Mark it BEFORE adding it to the queue.
                     *
                     * This prevents the same state from being added
                     * multiple times by different paths.
                     */
                    visited[nextRow]
                            [nextColumn]
                            [newRemainingEliminations] = true;


                    /*
                     * Add the newly discovered state to BFS.
                     *
                     * The next state contains:
                     *
                     *     new row
                     *     new column
                     *     updated remaining eliminations
                     */
                    queue.offer(
                            new State(
                                    nextRow,
                                    nextColumn,
                                    newRemainingEliminations
                            )
                    );
                }
            }


            /*
             * ========================================================
             * STEP 12: MOVE TO THE NEXT BFS LEVEL
             * ========================================================
             *
             * We have finished processing every state that was
             * reachable in `steps` moves.
             *
             * Everything we just added to the queue requires
             * exactly one additional move.
             *
             * Therefore:
             *
             *     steps++
             */
            steps++;
        }


        /*
         * ============================================================
         * STEP 13: DESTINATION WAS NEVER REACHED
         * ============================================================
         *
         * If the queue becomes empty, there are no more states
         * to explore.
         *
         * Therefore, there is no valid path from start to destination
         * using at most `k` obstacle eliminations.
         */
        return -1;
    }
}









































import java.util.*;

/**
 * Shortest Path in a Grid with Obstacle Elimination
 * --------------------------------------------------
 *
 * A* Search Solution
 *
 * Problem:
 * --------
 * We have a grid where:
 *
 *     0 = empty cell
 *     1 = obstacle
 *
 * We start at (0, 0) and want to reach:
 *
 *     (rows - 1, columns - 1)
 *
 * We can move:
 *
 *     up
 *     down
 *     left
 *     right
 *
 * We can eliminate at most `k` obstacles.
 *
 * Return the minimum number of steps required.
 *
 * If the destination cannot be reached, return -1.
 *
 *
 * ================================================================
 * 1. WHY NOT JUST USE visited[row][col]?
 * ================================================================
 *
 * Because the remaining number of obstacle eliminations matters.
 *
 * Consider:
 *
 *     State A = (2, 3, 0)
 *     State B = (2, 3, 2)
 *
 * Both states are at the same cell.
 *
 * But they are NOT equivalent.
 *
 * State A:
 *     No obstacle eliminations left.
 *
 * State B:
 *     Two obstacle eliminations still available.
 *
 * Therefore our state is:
 *
 *     (row, column, remainingEliminations)
 *
 * and visited must be:
 *
 *     visited[row][column][remainingEliminations]
 *
 *
 * ================================================================
 * 2. BFS VS A*
 * ================================================================
 *
 * BFS explores states according to:
 *
 *     "How far have I travelled?"
 *
 * So BFS effectively prioritizes:
 *
 *     smaller g(n)
 *
 * where:
 *
 *     g(n) = distance from start
 *
 *
 * A* uses:
 *
 *     f(n) = g(n) + h(n)
 *
 * where:
 *
 *     g(n) = cost from start to current state
 *
 *     h(n) = estimated cost from current state to destination
 *
 *     f(n) = estimated total cost of the complete path
 *
 *
 * A* therefore tries to answer:
 *
 *     "Which state looks most promising if I consider
 *      both the distance I've already travelled and the
 *      estimated distance remaining?"
 *
 *
 * ================================================================
 * 3. OUR HEURISTIC
 * ================================================================
 *
 * For a grid where we can move only up/down/left/right,
 * the Manhattan distance is:
 *
 *     |currentRow - targetRow|
 *     +
 *     |currentColumn - targetColumn|
 *
 * Example:
 *
 *     Current = (2, 3)
 *     Target  = (5, 7)
 *
 * Manhattan distance:
 *
 *     |2 - 5| + |3 - 7|
 *     = 3 + 4
 *     = 7
 *
 *
 * Why is this a useful heuristic?
 *
 * Because even in the BEST possible case, we need at least
 * 7 moves to reach the target.
 *
 * We cannot reach the target in fewer than 7 moves because
 * every move changes either the row or column by exactly 1.
 *
 *
 * Obstacles can only make the actual path longer.
 *
 * Therefore:
 *
 *     Manhattan distance <= actual remaining distance
 *
 * This means the heuristic is ADMISSIBLE.
 *
 *
 * ================================================================
 * 4. IMPORTANT: OBSTACLE ELIMINATION DOES NOT CHANGE THE HEURISTIC
 * ================================================================
 *
 * We might think:
 *
 *     "Should h(n) also consider how many obstacles remain?"
 *
 * For this simple A* implementation, no.
 *
 * Manhattan distance is still a valid LOWER BOUND.
 *
 * It ignores obstacles completely.
 *
 * Therefore it may underestimate the actual cost, but it will
 * never overestimate it.
 *
 * Example:
 *
 *     Manhattan distance = 5
 *
 * Actual shortest path might be:
 *
 *     5 moves
 *
 * or:
 *
 *     8 moves because obstacles force a detour
 *
 * But it can never be:
 *
 *     4 moves
 *
 * So Manhattan distance remains admissible.
 *
 *
 * ================================================================
 * 5. WHY A* CAN RETURN WHEN IT POPS THE DESTINATION
 * ================================================================
 *
 * The priority queue is ordered by:
 *
 *     f(n) = g(n) + h(n)
 *
 * When we remove the destination from the priority queue,
 * its heuristic is:
 *
 *     h(destination) = 0
 *
 * Therefore:
 *
 *     f(destination) = g(destination)
 *
 * With an admissible heuristic, the first destination state
 * removed from the priority queue has the optimal shortest-path
 * cost.
 *
 *
 * ================================================================
 * Complexity
 * ================================================================
 *
 * Number of possible states:
 *
 *     rows * columns * (k + 1)
 *
 * Every state has at most 4 transitions.
 *
 * Therefore the number of states is:
 *
 *     O(rows * columns * k)
 *
 * Each state may be inserted into the priority queue.
 *
 * Priority queue operations cost approximately:
 *
 *     O(log(rows * columns * k))
 *
 * So a practical bound is:
 *
 *     Time:
 *     O(rows * columns * k * log(rows * columns * k))
 *
 *     Space:
 *     O(rows * columns * k)
 *
 *
 * Note:
 * A* does NOT have a universally better worst-case complexity
 * than BFS for this problem. Its advantage is that a good heuristic
 * can make it explore fewer states in practice.
 */
public class Solution {

    /**
     * Represents one state in the A* search.
     *
     * row:
     *     Current row.
     *
     * column:
     *     Current column.
     *
     * remainingEliminations:
     *     Number of obstacles we can still eliminate.
     *
     * stepsFromStart:
     *     Actual number of moves made from the starting cell.
     *
     * estimatedTotalCost:
     *     f(n) = g(n) + h(n)
     *
     *     where:
     *
     *         g(n) = stepsFromStart
     *         h(n) = Manhattan distance to target
     */
    record State(
            int row,
            int column,
            int remainingEliminations,
            int stepsFromStart,
            int estimatedTotalCost
    ) {}

    /**
     * Four possible movement directions:
     *
     *     up
     *     down
     *     right
     *     left
     */
    private static final int[][] DIRECTIONS = {
            {-1, 0}, // up
            {1, 0},  // down
            {0, 1},  // right
            {0, -1}  // left
    };

    public int shortestPath(int[][] grid, int k) {

        int rows = grid.length;
        int columns = grid[0].length;

        int targetRow = rows - 1;
        int targetColumn = columns - 1;


        /*
         * ============================================================
         * STEP 1: START == DESTINATION
         * ============================================================
         *
         * If the grid has only one cell:
         *
         *     [0]
         *
         * we are already at the destination.
         *
         * Therefore:
         *
         *     answer = 0
         */
        if (rows == 1 && columns == 1) {
            return 0;
        }


        /*
         * ============================================================
         * STEP 2: TRACK THE BEST DISTANCE FOR EACH STATE
         * ============================================================
         *
         * We need to distinguish between:
         *
         *     (row, column, remainingEliminations)
         *
         * states.
         *
         * Therefore:
         *
         *     bestSteps[row][column][remainingEliminations]
         *
         * represents the minimum number of steps with which we
         * have reached this exact state.
         *
         *
         * Why not simply use boolean visited[][][]?
         *
         * We could.
         *
         * But A* naturally works with the idea:
         *
         *     "Have we already reached this state with a
         *      cheaper g(n)?"
         *
         * So storing the best distance makes the logic explicit.
         */
        int[][][] bestSteps =
                new int[rows][columns][k + 1];

        /*
         * Initialize all distances to Integer.MAX_VALUE.
         *
         * MAX_VALUE means:
         *
         *     "We haven't reached this state yet."
         */
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                Arrays.fill(
                        bestSteps[row][column],
                        Integer.MAX_VALUE
                );
            }
        }


        /*
         * ============================================================
         * STEP 3: CREATE THE A* PRIORITY QUEUE
         * ============================================================
         *
         * A* prioritizes:
         *
         *     f(n) = g(n) + h(n)
         *
         * Therefore the state with the LOWEST estimated total cost
         * should be processed first.
         *
         * This means we use a MIN-HEAP.
         */
        PriorityQueue<State> priorityQueue =
                new PriorityQueue<>(
                        Comparator.comparingInt(
                                State::estimatedTotalCost
                        )
                );


        /*
         * ============================================================
         * STEP 4: INITIALIZE THE START STATE
         * ============================================================
         *
         * At the starting position:
         *
         *     row = 0
         *     column = 0
         *     remaining eliminations = k
         *
         * We have made:
         *
         *     g(n) = 0
         *
         * steps.
         *
         *
         * Calculate:
         *
         *     h(n) = Manhattan distance from start to target.
         */
        int startHeuristic =
                manhattanDistance(
                        0,
                        0,
                        targetRow,
                        targetColumn
                );

        /*
         * Therefore:
         *
         *     f(n) = g(n) + h(n)
         *
         *           = 0 + startHeuristic
         */
        int startEstimatedTotalCost =
                startHeuristic;


        /*
         * The starting state requires zero steps.
         */
        bestSteps[0][0][k] = 0;


        /*
         * Add the starting state to A*.
         */
        priorityQueue.offer(
                new State(
                        0,
                        0,
                        k,
                        0,
                        startEstimatedTotalCost
                )
        );


        /*
         * ============================================================
         * STEP 5: A* SEARCH
         * ============================================================
         */
        while (!priorityQueue.isEmpty()) {

            /*
             * Remove the state with the LOWEST:
             *
             *     f(n) = g(n) + h(n)
             *
             * from the priority queue.
             */
            State currentState = priorityQueue.poll();

            int currentRow = currentState.row();
            int currentColumn = currentState.column();

            int remainingEliminations =
                    currentState.remainingEliminations();

            int currentSteps =
                    currentState.stepsFromStart();


            /*
             * ========================================================
             * STEP 6: IGNORE OUTDATED STATES
             * ========================================================
             *
             * The same state can potentially be inserted multiple
             * times.
             *
             * Example:
             *
             *     (2, 3, 1)
             *
             * might first be reached in:
             *
             *     10 steps
             *
             * and later in:
             *
             *     8 steps
             *
             * We only care about the better value:
             *
             *     8
             *
             * Therefore, if the state currently being processed
             * is worse than our recorded best distance, ignore it.
             */
            if (currentSteps >
                    bestSteps
                            [currentRow]
                            [currentColumn]
                            [remainingEliminations]) {

                continue;
            }


            /*
             * ========================================================
             * STEP 7: CHECK DESTINATION
             * ========================================================
             *
             * This is different from BFS.
             *
             * A* doesn't process states simply in increasing number
             * of steps.
             *
             * It processes them according to:
             *
             *     f(n) = g(n) + h(n)
             *
             *
             * When we reach the destination:
             *
             *     h(destination) = 0
             *
             * Therefore:
             *
             *     f(destination) = g(destination)
             *
             *
             * Since our Manhattan heuristic is admissible, the first
             * destination state removed from the priority queue has
             * the shortest possible path.
             */
            if (currentRow == targetRow &&
                    currentColumn == targetColumn) {

                return currentSteps;
            }


            /*
             * ========================================================
             * STEP 8: EXPLORE NEIGHBORS
             * ========================================================
             */
            for (int[] direction : DIRECTIONS) {

                int nextRow =
                        currentRow + direction[0];

                int nextColumn =
                        currentColumn + direction[1];


                /*
                 * ----------------------------------------------------
                 * Check whether the next position is inside the grid.
                 * ----------------------------------------------------
                 */
                if (nextRow < 0 ||
                        nextColumn < 0 ||
                        nextRow >= rows ||
                        nextColumn >= columns) {

                    continue;
                }


                /*
                 * ====================================================
                 * STEP 9: CALCULATE REMAINING ELIMINATIONS
                 * ====================================================
                 *
                 * grid[nextRow][nextColumn] is:
                 *
                 *     0 -> empty cell
                 *     1 -> obstacle
                 *
                 *
                 * Therefore:
                 *
                 *     newRemaining =
                 *         remaining - grid[nextRow][nextColumn]
                 *
                 *
                 * Example 1:
                 *
                 *     remaining = 2
                 *     next cell = 0
                 *
                 *     newRemaining = 2 - 0 = 2
                 *
                 *
                 * Example 2:
                 *
                 *     remaining = 2
                 *     next cell = 1
                 *
                 *     newRemaining = 2 - 1 = 1
                 */
                int newRemainingEliminations =
                        remainingEliminations
                                - grid[nextRow][nextColumn];


                /*
                 * If this becomes negative, we don't have enough
                 * eliminations to enter the obstacle.
                 */
                if (newRemainingEliminations < 0) {
                    continue;
                }


                /*
                 * ====================================================
                 * STEP 10: CALCULATE g(n)
                 * ====================================================
                 *
                 * Moving from the current cell to the next cell
                 * costs exactly one step.
                 *
                 * Therefore:
                 *
                 *     newG = currentG + 1
                 */
                int newStepsFromStart =
                        currentSteps + 1;


                /*
                 * ====================================================
                 * STEP 11: CHECK WHETHER THIS STATE IS BETTER
                 * ====================================================
                 *
                 * Our state is:
                 *
                 *     (nextRow,
                 *      nextColumn,
                 *      newRemainingEliminations)
                 *
                 *
                 * We only care about this state if we have found
                 * a shorter way to reach it.
                 */
                if (newStepsFromStart >=
                        bestSteps
                                [nextRow]
                                [nextColumn]
                                [newRemainingEliminations]) {

                    continue;
                }


                /*
                 * We found a better way to reach this exact state.
                 */
                bestSteps
                        [nextRow]
                        [nextColumn]
                        [newRemainingEliminations]
                        = newStepsFromStart;


                /*
                 * ====================================================
                 * STEP 12: CALCULATE h(n)
                 * ====================================================
                 *
                 * Estimate the remaining distance using Manhattan
                 * distance.
                 *
                 *     h(n) =
                 *
                 *     |row - targetRow|
                 *     +
                 *     |column - targetColumn|
                 */
                int heuristicCost =
                        manhattanDistance(
                                nextRow,
                                nextColumn,
                                targetRow,
                                targetColumn
                        );


                /*
                 * ====================================================
                 * STEP 13: CALCULATE f(n)
                 * ====================================================
                 *
                 * A* uses:
                 *
                 *     f(n) = g(n) + h(n)
                 *
                 *
                 * g(n):
                 *     Actual cost from start.
                 *
                 * h(n):
                 *     Estimated cost to destination.
                 *
                 * f(n):
                 *     Estimated total cost of a path through
                 *     this state.
                 */
                int estimatedTotalCost =
                        newStepsFromStart + heuristicCost;


                /*
                 * Add the improved state to the priority queue.
                 *
                 * A* will decide when to process it based on
                 * its estimated total cost.
                 */
                priorityQueue.offer(
                        new State(
                                nextRow,
                                nextColumn,
                                newRemainingEliminations,
                                newStepsFromStart,
                                estimatedTotalCost
                        )
                );
            }
        }


        /*
         * ============================================================
         * STEP 14: NO VALID PATH
         * ============================================================
         *
         * If the priority queue becomes empty, every reachable
         * state has been explored and the destination was never
         * reached.
         */
        return -1;
    }


    /**
     * Calculates Manhattan distance between two cells.
     *
     * Manhattan distance is appropriate because movement is limited
     * to the four cardinal directions:
     *
     *     up
     *     down
     *     left
     *     right
     *
     * Formula:
     *
     *     |row1 - row2| + |column1 - column2|
     *
     * Example:
     *
     *     current = (2, 3)
     *     target  = (5, 7)
     *
     *     distance =
     *
     *         |2 - 5| + |3 - 7|
     *         = 3 + 4
     *         = 7
     */
    private int manhattanDistance(
            int row1,
            int column1,
            int row2,
            int column2) {

        return Math.abs(row1 - row2)
                + Math.abs(column1 - column2);
    }
}











































import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * LeetCode 1293 - Shortest Path in a Grid with Obstacles Elimination
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * Given an m x n binary grid:
 *
 *      0 -> Empty cell.
 *      1 -> Obstacle.
 *
 * Start at:
 *
 *      (0, 0)
 *
 * Destination:
 *
 *      (m - 1, n - 1)
 *
 * We can move in FOUR directions:
 *
 *      UP      = (-1,  0)
 *      DOWN    = (+1,  0)
 *      LEFT    = ( 0, -1)
 *      RIGHT   = ( 0, +1)
 *
 * Every movement costs exactly ONE step.
 *
 * We are allowed to eliminate at most k obstacles.
 *
 * When moving into an obstacle:
 *
 *      remainingEliminations = remainingEliminations - 1
 *
 * Return the minimum number of steps needed to reach the destination.
 *
 * Return -1 if no valid path exists.
 *
 *
 * =====================================================================================
 * 2. EXAMPLES
 * =====================================================================================
 *
 * EXAMPLE 1:
 *
 *      grid = [
 *          [0, 0, 0],
 *          [1, 1, 0],
 *          [0, 0, 0],
 *          [0, 1, 1],
 *          [0, 0, 0]
 *      ]
 *
 *      k = 1
 *
 *      Output = 6
 *
 *      Shortest path:
 *
 *          (0,0)
 *          (0,1)
 *          (0,2)
 *          (1,2)
 *          (2,2)
 *          (3,2)  <-- Eliminate obstacle.
 *          (4,2)
 *
 *      Total moves = 6
 *
 *
 * EXAMPLE 2:
 *
 *      grid = [
 *          [0, 1, 1],
 *          [1, 1, 1],
 *          [1, 0, 0]
 *      ]
 *
 *      k = 1
 *
 *      Output = -1
 *
 *      At least two obstacles must be eliminated to reach the destination.
 *
 *
 * =====================================================================================
 * 3. GRAPH MODELING
 * =====================================================================================
 *
 * At first glance, this looks like an ordinary grid shortest-path problem.
 *
 * However, there is an additional constraint:
 *
 *      We have a limited obstacle-elimination budget.
 *
 * This changes the graph modeling.
 *
 *
 * ORDINARY GRID GRAPH:
 *
 *      Every cell is a vertex.
 *
 *      Every valid movement is an edge.
 *
 *      State:
 *
 *          (row, col)
 *
 *
 * WHY IS THAT INSUFFICIENT HERE?
 *
 * Consider reaching the same cell through two different paths.
 *
 * PATH A:
 *
 *      Reaches (2,2) in 5 steps.
 *      Remaining eliminations = 0.
 *
 * PATH B:
 *
 *      Reaches (2,2) in 6 steps.
 *      Remaining eliminations = 2.
 *
 * Are these states equivalent?
 *
 * NO.
 *
 * Path A is faster, but has no obstacle-elimination budget left.
 *
 * Path B is slower, but can potentially cross two more obstacles.
 *
 * Therefore, the same cell can represent different search states.
 *
 *
 * CORRECT GRAPH MODEL:
 *
 * Every state consists of THREE dimensions:
 *
 *      (row, col, remainingEliminations)
 *
 * A vertex is:
 *
 *      State(row, col, remainingK)
 *
 * An edge exists when we move to one of the four neighboring cells
 * and have enough eliminations to enter it.
 *
 *
 * STATE TRANSITION:
 *
 * Suppose the current state is:
 *
 *      (row, col, remainingK)
 *
 * Move to:
 *
 *      (nextRow, nextCol)
 *
 * If:
 *
 *      grid[nextRow][nextCol] == 0
 *
 * Then:
 *
 *      nextRemainingK = remainingK
 *
 * Otherwise:
 *
 *      nextRemainingK = remainingK - 1
 *
 * The next state becomes:
 *
 *      (nextRow, nextCol, nextRemainingK)
 *
 * Reject the transition if:
 *
 *      nextRemainingK < 0
 *
 *
 * =====================================================================================
 * 4. THE MOST IMPORTANT OBSERVATION
 * =====================================================================================
 *
 * Every movement costs exactly ONE step.
 *
 * Therefore, the expanded state graph is UNWEIGHTED.
 *
 * The original grid may be small, but the state graph has more vertices.
 *
 * Let:
 *
 *      m = Number of rows.
 *      n = Number of columns.
 *      k = Obstacle-elimination budget.
 *
 * Maximum number of states:
 *
 *      V = m * n * (k + 1)
 *
 * Why k + 1?
 *
 * Because remaining eliminations can be:
 *
 *      0, 1, 2, ..., k
 *
 * Every state has at most four outgoing transitions.
 *
 * Therefore:
 *
 *      E <= 4 * V
 *
 *      E = O(V)
 *
 * So:
 *
 *      UNWEIGHTED EXPANDED GRAPH + SHORTEST PATH = BFS
 *
 *
 * IMPORTANT:
 *
 * Ordinary BFS with only (row,col) as the state is incorrect.
 *
 * BFS must distinguish different remaining-elimination budgets.
 *
 *
 * =====================================================================================
 * 5. APPROACH SUMMARY
 * =====================================================================================
 *
 * Let:
 *
 *      V = m * n * (k + 1)
 *
 *      E = O(V)
 *
 * +------+--------------------------------+-------------------------+------------------+
 * | #    | Approach                       | Time Complexity         | Space Complexity |
 * +------+--------------------------------+-------------------------+------------------+
 * | 1    | DFS - Brute Force               | O(4^(m*n)), upper bound  | O(m*n)           |
 * | 2    | BFS - 3D Visited                | O(m*n*k)                | O(m*n*k)         |
 * | 3    | BFS - 2D Dominance Pruning      | O(m*n*k)                | O(m*n*k)         |
 * | 4    | A* - Manhattan Heuristic        | O(V log V)              | O(V)             |
 * | 5    | Dijkstra - Expanded State       | O(V log V)              | O(V)             |
 * +------+--------------------------------+-------------------------+------------------+
 *
 * Here:
 *
 *      V = m * n * (k + 1)
 *
 * The queue in the dominance-based BFS may also contain O(V) states.
 *
 *
 * INTERVIEW PRIORITY:
 *
 *      1. Understand why the state must contain remaining eliminations.
 *      2. BFS with 3D visited.
 *      3. BFS with dominance pruning.
 *      4. A* with Manhattan distance.
 *      5. Understand why ordinary BFS and ordinary grid DFS are insufficient.
 *
 *
 * =====================================================================================
 * 6. APPROACH 1: DFS - BRUTE FORCE + BACKTRACKING
 * =====================================================================================
 *
 * IDEA:
 *
 * Explore every possible simple path from start to destination.
 *
 * Maintain:
 *
 *      row
 *      col
 *      remainingEliminations
 *      steps
 *
 * At every cell:
 *
 *      1. Explore four directions.
 *      2. Check boundaries.
 *      3. Calculate the remaining elimination budget.
 *      4. Reject if the budget becomes negative.
 *      5. Recursively explore the next cell.
 *      6. Backtrack.
 *
 *
 * WHY DO WE NEED BACKTRACKING?
 *
 * The grid contains cycles.
 *
 * For example:
 *
 *      (0,0) -> (0,1) -> (1,1) -> (1,0) -> (0,0)
 *
 * Without visited tracking, DFS can continue exploring cycles.
 *
 * Maintain:
 *
 *      onCurrentPath[row][col]
 *
 * This prevents visiting a cell more than once on the current path.
 *
 *
 * WHY IS IT SAFE TO PREVENT REVISITING A CELL?
 *
 * Consider a path that visits a cell twice:
 *
 *      A -> B -> C -> D -> B -> E
 *
 * The section:
 *
 *      B -> C -> D -> B
 *
 * is a cycle.
 *
 * We can remove the cycle:
 *
 *      A -> B -> E
 *
 * Removing it:
 *
 *      - Reduces the number of steps.
 *      - Does not increase the obstacle-elimination requirement.
 *
 * Therefore, a shortest feasible path can always be represented
 * as a simple path without repeated cells.
 *
 *
 * IMPORTANT: DIFFERENT PATHS CAN HAVE DIFFERENT BUDGETS.
 *
 * We do not use a permanent global visited[][].
 *
 * We mark a cell only while exploring the current recursive path.
 *
 * After returning, we unmark it.
 *
 *
 * PRUNING 1: OBSTACLE BUDGET
 *
 * If:
 *
 *      remainingEliminations < 0
 *
 * Stop immediately.
 *
 *
 * PRUNING 2: BEST ANSWER
 *
 * Suppose:
 *
 *      bestSteps = 10
 *
 *      currentSteps = 7
 *
 *      Manhattan distance to destination = 4
 *
 * Minimum possible completion:
 *
 *      7 + 4 = 11
 *
 * This branch cannot beat the current best answer.
 *
 * Prune when:
 *
 *      currentSteps + ManhattanDistance >= bestSteps
 *
 *
 * TIME COMPLEXITY:
 *
 * Let:
 *
 *      C = m * n
 *
 * A coarse upper bound on the number of simple paths is:
 *
 *      O(4^C)
 *
 * After the first move, immediate reversal is prohibited, so
 * a tighter coarse branching bound is possible, but O(4^C)
 * is simpler and safe.
 *
 * SPACE COMPLEXITY:
 *
 *      Current path: O(m*n)
 *      Recursion stack: O(m*n)
 *
 *      Total: O(m*n)
 *
 *
 * WHY NOT PROPOSE THIS AS THE FINAL SOLUTION?
 *
 * It is exponential.
 *
 * BFS explores the expanded graph much more efficiently.
 *
 *
 * =====================================================================================
 * 7. APPROACH 2: BFS - THREE-DIMENSIONAL VISITED ARRAY
 * =====================================================================================
 *
 * THIS IS THE FUNDAMENTAL CORRECT BFS SOLUTION.
 *
 *
 * KEY OBSERVATION:
 *
 * A cell alone does not identify a unique state.
 *
 * We must track:
 *
 *      (row, col, remainingEliminations)
 *
 *
 * DATA STRUCTURE:
 *
 *      boolean[][][] visited
 *
 * Dimensions:
 *
 *      visited[rows][cols][k + 1]
 *
 * Meaning:
 *
 *      visited[row][col][remaining]
 *
 * tells us whether this exact state has already been discovered.
 *
 *
 * INITIALIZATION:
 *
 *      Start = (0,0)
 *
 *      Remaining eliminations = k
 *
 *      Steps = 0
 *
 *
 * TRANSITION:
 *
 *      For each neighboring cell:
 *
 *          nextRemaining =
 *              remaining - grid[nextRow][nextCol]
 *
 *      If nextRemaining < 0:
 *
 *          Reject.
 *
 *      Otherwise:
 *
 *          nextState = (
 *              nextRow,
 *              nextCol,
 *              nextRemaining
 *          )
 *
 *      Enqueue it if not visited.
 *
 *
 * WHY DOES THIS WORK?
 *
 * BFS explores the state graph level by level.
 *
 *      Level 0 -> 0 steps.
 *      Level 1 -> 1 step.
 *      Level 2 -> 2 steps.
 *      ...
 *
 * Every transition costs exactly one step.
 *
 * Therefore, the first time the destination is reached,
 * the answer is optimal.
 *
 *
 * WHY CAN WE VISIT THE SAME CELL MULTIPLE TIMES?
 *
 * Because the remaining elimination budgets may differ.
 *
 * Example:
 *
 *      (2,2,0)
 *
 *      (2,2,2)
 *
 * These are different states.
 *
 * The second state has more flexibility for future movements.
 *
 *
 * WHY MARK VISITED WHEN ENQUEUING?
 *
 * Suppose two different cells can reach the same state.
 *
 * If we mark visited only when dequeuing, both may enqueue
 * duplicate copies.
 *
 * So we mark the state immediately before adding it to the queue.
 *
 *
 * TIME COMPLEXITY:
 *
 * Maximum states:
 *
 *      O(m*n*(k+1))
 *
 * Each state examines at most four neighbors.
 *
 * Therefore:
 *
 *      O(m*n*k)
 *
 * SPACE COMPLEXITY:
 *
 *      3D visited array: O(m*n*k)
 *      Queue:            O(m*n*k)
 *
 *      Total: O(m*n*k)
 *
 *
 * =====================================================================================
 * 8. APPROACH 3: BFS - DOMINANCE PRUNING WITH A 2D ARRAY
 * =====================================================================================
 *
 * THIS IS A VERY IMPORTANT OPTIMIZATION.
 *
 * The 3D visited array tracks every possible remaining budget.
 *
 * But we can observe that some states are DOMINATED by others.
 *
 *
 * EXAMPLE:
 *
 * Suppose we reach cell (2,2):
 *
 *      State A:
 *
 *          Steps = 5
 *          Remaining eliminations = 1
 *
 *      State B:
 *
 *          Steps = 6
 *          Remaining eliminations = 3
 *
 * Is State B useful?
 *
 * It is slower and has more remaining eliminations.
 *
 * Neither state dominates the other.
 *
 * State A is faster.
 *
 * State B has more resources.
 *
 * We need to preserve both possibilities.
 *
 *
 * NOW CONSIDER:
 *
 *      State A:
 *
 *          Steps = 5
 *          Remaining eliminations = 3
 *
 *      State B:
 *
 *          Steps = 6
 *          Remaining eliminations = 1
 *
 * State A is BETTER in both dimensions:
 *
 *      - Fewer steps.
 *      - More remaining eliminations.
 *
 * Therefore, State B is DOMINATED.
 *
 * We can safely discard State B.
 *
 *
 * DOMINANCE RULE:
 *
 * At the same cell, State A dominates State B if:
 *
 *      A.steps <= B.steps
 *
 * AND:
 *
 *      A.remaining >= B.remaining
 *
 *
 * IMPORTANT BFS OBSERVATION:
 *
 * BFS processes states in nondecreasing step count.
 *
 * Therefore, when generating a new state, every previously
 * discovered state at the same cell was reached in an equal
 * or smaller number of steps.
 *
 * So we only need to track:
 *
 *      maxRemainingEliminations[row][col]
 *
 * Meaning:
 *
 *      Maximum remaining eliminations among states at this cell
 *      that have already been discovered by BFS.
 *
 *
 * PRUNING:
 *
 * If:
 *
 *      nextRemaining <= maxRemainingEliminations[nextRow][nextCol]
 *
 * We can discard the new state.
 *
 * WHY?
 *
 * An already discovered state:
 *
 *      - Reached the same cell in no more steps.
 *      - Has at least as many remaining eliminations.
 *
 * It can perform every future move that the new state can perform,
 * and it has already spent no more steps.
 *
 * Therefore, the new state cannot improve the answer.
 *
 *
 * IMPLEMENTATION DETAIL:
 *
 * We do NOT skip a queued state merely because a larger remaining
 * budget was discovered at the same cell later.
 *
 * Why?
 *
 * A later state might have been discovered using MORE steps.
 *
 * It would not dominate an earlier, faster state.
 *
 * We only apply dominance pruning WHEN GENERATING NEW STATES.
 *
 *
 * DATA STRUCTURE:
 *
 *      int[][] maxRemainingEliminations
 *
 * Initialization:
 *
 *      Fill with -1.
 *
 *      maxRemainingEliminations[0][0] = k
 *
 *
 * TIME COMPLEXITY:
 *
 * A cell can have at most k+1 accepted remaining-budget values.
 *
 * Therefore:
 *
 *      O(m*n*k)
 *
 * SPACE COMPLEXITY:
 *
 *      Dominance matrix: O(m*n)
 *      Queue:            O(m*n*k) worst case
 *
 *      Total: O(m*n*k) worst case
 *
 * NOTE:
 *
 * The 2D dominance matrix reduces the visited bookkeeping memory,
 * but the queue may still contain multiple nondominated states
 * for the same cell.
 *
 *
 * =====================================================================================
 * 9. IMPORTANT OPTIMIZATION: MANHATTAN SHORTCUT
 * =====================================================================================
 *
 * This is one of the most useful optimizations for this problem.
 *
 * Suppose there are no obstacles.
 *
 * The minimum number of steps from:
 *
 *      (0,0)
 *
 * to:
 *
 *      (m-1,n-1)
 *
 * is:
 *
 *      ManhattanDistance = (m-1) + (n-1)
 *
 *                     = m + n - 2
 *
 *
 * HOW MANY OBSTACLES CAN A SHORTEST MANHATTAN PATH CONTAIN?
 *
 * A shortest Manhattan path has:
 *
 *      m + n - 2 movements.
 *
 * It enters:
 *
 *      m + n - 2 cells.
 *
 * The destination is guaranteed to be empty.
 *
 * Therefore, the maximum number of obstacles among the entered
 * cells is:
 *
 *      m + n - 3
 *
 *
 * IF:
 *
 *      k >= m + n - 3
 *
 * We can always choose a Manhattan-shortest route and eliminate
 * every obstacle on it.
 *
 * Therefore:
 *
 *      Answer = m + n - 2
 *
 * We can return immediately without running BFS.
 *
 *
 * EXAMPLE:
 *
 *      m = 5
 *      n = 5
 *
 *      Manhattan distance = 8
 *
 *      Maximum possible obstacles on a shortest Manhattan path:
 *
 *          5 + 5 - 3 = 7
 *
 *      If k >= 7:
 *
 *          Answer = 8
 *
 *
 * IMPORTANT:
 *
 * This shortcut is valid because BOTH endpoints are guaranteed
 * to be empty.
 *
 * It is not a general rule for grids with arbitrary start/end values.
 *
 *
 * =====================================================================================
 * 10. APPROACH 4: A* SEARCH - MANHATTAN HEURISTIC
 * =====================================================================================
 *
 * A* is a goal-directed shortest-path algorithm.
 *
 * Instead of exploring all reachable states uniformly like BFS,
 * A* prioritizes states that appear closer to the destination.
 *
 *
 * A* FORMULA:
 *
 *      f(state) = g(state) + h(state)
 *
 * Where:
 *
 *      g(state):
 *          Actual steps from the starting position.
 *
 *      h(state):
 *          Estimated minimum remaining steps to the destination.
 *
 *      f(state):
 *          Estimated total path length.
 *
 *
 * WHAT HEURISTIC SHOULD WE USE?
 *
 * Movement is allowed in four directions.
 *
 * The Manhattan distance is:
 *
 *      h(row,col) =
 *
 *          abs(targetRow - row)
 *          +
 *          abs(targetCol - col)
 *
 *
 * EXAMPLE:
 *
 *      Current = (2,3)
 *
 *      Destination = (6,7)
 *
 *      h = abs(6-2) + abs(7-3)
 *
 *        = 4 + 4
 *
 *        = 8
 *
 * At least eight additional movements are necessary.
 *
 * Obstacles can increase the required steps, but cannot reduce
 * the Manhattan distance.
 *
 *
 * WHY IS THE HEURISTIC ADMISSIBLE?
 *
 * It never overestimates the actual remaining number of steps.
 *
 * WHY IS IT CONSISTENT?
 *
 * Every movement changes Manhattan distance by at most one.
 *
 * Therefore:
 *
 *      h(current) <= 1 + h(next)
 *
 * Since every movement costs one:
 *
 *      h(current) <= edgeCost + h(next)
 *
 * This is the consistency property.
 *
 *
 * A* STATE:
 *
 *      (row, col, remainingEliminations)
 *
 * Same expanded graph as BFS.
 *
 *
 * DATA STRUCTURES:
 *
 *      PriorityQueue<AStarState>
 *
 *      int[][][] bestSteps
 *
 * bestSteps[r][c][remaining]:
 *
 *      Best actual number of steps discovered for this exact state.
 *
 *
 * PROCESS:
 *
 *      1. Poll the state with the smallest f value.
 *      2. Skip stale states.
 *      3. If destination is reached, return g.
 *      4. Generate four neighbors.
 *      5. Consume elimination budget if necessary.
 *      6. Relax the next state.
 *      7. Insert it with f = g + h.
 *
 *
 * WHY DOES A* FIND THE OPTIMAL ANSWER?
 *
 * Manhattan distance is admissible and consistent.
 *
 * Therefore, when the destination is removed from the priority
 * queue with its current best state, its actual path length is optimal.
 *
 *
 * TIME COMPLEXITY:
 *
 * Let:
 *
 *      V = m*n*(k+1)
 *
 *      E = O(V)
 *
 * Worst case:
 *
 *      O((V+E) log V)
 *
 *      O(m*n*k * log(m*n*k))
 *
 * SPACE COMPLEXITY:
 *
 *      O(m*n*k)
 *
 *
 * WHEN TO USE A*?
 *
 *      - Large search space.
 *      - Single destination.
 *      - Useful admissible heuristic.
 *
 * BFS remains the natural solution for this problem.
 *
 *
 * =====================================================================================
 * 11. APPROACH 5: DIJKSTRA ON THE EXPANDED STATE GRAPH
 * =====================================================================================
 *
 * This is another possible graph formulation.
 *
 * Construct the same state:
 *
 *      (row, col, remainingEliminations)
 *
 * Every transition costs:
 *
 *      1
 *
 * Therefore, the expanded graph is an unweighted graph.
 *
 * Dijkstra can solve it.
 *
 * Maintain:
 *
 *      bestSteps[row][col][remaining]
 *
 * Use a min-heap ordered by steps.
 *
 * However:
 *
 *      Every edge costs exactly 1.
 *
 * BFS already processes states in increasing distance order.
 *
 * So using Dijkstra only adds heap overhead.
 *
 *
 * TIME:
 *
 *      O(V log V)
 *
 * SPACE:
 *
 *      O(V)
 *
 * This is mathematically valid but not the preferred solution.
 *
 *
 * =====================================================================================
 * 12. WHY ORDINARY BFS IS INCORRECT
 * =====================================================================================
 *
 * Suppose we use:
 *
 *      boolean[][] visited
 *
 * As soon as we visit a cell, we never visit it again.
 *
 * This is incorrect because two paths reaching the same cell
 * can have different remaining elimination budgets.
 *
 * Example:
 *
 *      Cell = (2,3)
 *
 *      Path A:
 *
 *          5 steps
 *          0 remaining eliminations
 *
 *      Path B:
 *
 *          7 steps
 *          2 remaining eliminations
 *
 * If we only store:
 *
 *      visited[2][3] = true
 *
 * We lose one of these states.
 *
 * That can cause us to reject a valid shortest continuation.
 *
 * CORRECT:
 *
 *      Either:
 *
 *          boolean[][][] visited
 *
 *      Or:
 *
 *          int[][] maxRemainingEliminations
 *
 *          with valid dominance pruning.
 *
 *
 * =====================================================================================
 * 13. IMPLEMENTATION
 * =====================================================================================
 */
public class Solution {

    /**
     * Immutable BFS state.
     *
     * row:
     *      Current row.
     *
     * col:
     *      Current column.
     *
     * remainingEliminations:
     *      Number of obstacles that can still be removed.
     *
     * The same cell with different remaining elimination budgets
     * represents different states.
     */
    private record BfsState(
            int row,
            int col,
            int remainingEliminations
    ) {
    }


    /**
     * Immutable A* state.
     *
     * row:
     *      Current row.
     *
     * col:
     *      Current column.
     *
     * remainingEliminations:
     *      Remaining obstacle budget.
     *
     * steps:
     *      Actual path cost g(state).
     *
     * estimatedTotalSteps:
     *      f(state) = g(state) + h(state).
     */
    private record AStarState(
            int row,
            int col,
            int remainingEliminations,
            int steps,
            int estimatedTotalSteps
    ) {
    }


    /**
     * Immutable Dijkstra state.
     *
     * This represents one vertex in the expanded state graph.
     */
    private record DijkstraState(
            int row,
            int col,
            int remainingEliminations,
            int steps
    ) {
    }


    /**
     * Four possible movement directions.
     *
     * Each pair:
     *
     *      {rowOffset, colOffset}
     *
     * UP:
     *      {-1, 0}
     *
     * DOWN:
     *      {1, 0}
     *
     * LEFT:
     *      {0, -1}
     *
     * RIGHT:
     *      {0, 1}
     */
    private static final int[][] DIRECTIONS = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
    };


    // =================================================================================
    // COMMON HELPER 1: INPUT VALIDATION
    // =================================================================================

    /**
     * Validates the input grid and obstacle budget.
     *
     * Checks:
     *
     *      1. Grid is not null.
     *      2. Grid is non-empty.
     *      3. Every row is non-null.
     *      4. Every row has the same number of columns.
     *      5. Every cell is either 0 or 1.
     *      6. k is non-negative.
     *      7. Start and destination are empty.
     *
     * LeetCode guarantees these conditions.
     *
     * Returning false is a defensive choice for this reusable class.
     *
     * Time Complexity:  O(m*n)
     * Space Complexity: O(1)
     */
    private boolean isValidInput(
            int[][] grid,
            int k
    ) {

        if (grid == null || grid.length == 0 || k < 0) {
            return false;
        }

        int rows = grid.length;

        if (grid[0] == null || grid[0].length == 0) {
            return false;
        }

        int cols = grid[0].length;

        for (int[] row : grid) {

            if (row == null || row.length != cols) {
                return false;
            }

            for (int cell : row) {

                if (cell != 0 && cell != 1) {
                    return false;
                }
            }
        }

        /*
         * The problem guarantees that both endpoints are empty.
         */
        if (grid[0][0] != 0) {
            return false;
        }

        if (grid[rows - 1][cols - 1] != 0) {
            return false;
        }

        return true;
    }


    // =================================================================================
    // COMMON HELPER 2: BOUNDARY CHECK
    // =================================================================================

    /**
     * Checks whether a coordinate belongs to the grid.
     *
     * Valid row:
     *
     *      0 <= row < rows
     *
     * Valid column:
     *
     *      0 <= col < cols
     *
     * Time:  O(1)
     * Space: O(1)
     */
    private boolean isInsideGrid(
            int row,
            int col,
            int rows,
            int cols
    ) {

        return row >= 0
                && row < rows
                && col >= 0
                && col < cols;
    }


    // =================================================================================
    // COMMON HELPER 3: MANHATTAN DISTANCE
    // =================================================================================

    /**
     * Calculates the Manhattan distance from a cell to the destination.
     *
     * Formula:
     *
     *      abs(destinationRow - row)
     *      +
     *      abs(destinationCol - col)
     *
     *
     * WHY IS THIS USEFUL?
     *
     * The grid allows only horizontal and vertical movements.
     *
     * Therefore, at least the Manhattan distance number of steps
     * must be taken.
     *
     * This is:
     *
     *      1. An admissible A* heuristic.
     *      2. A lower bound for DFS pruning.
     *
     * Time:  O(1)
     * Space: O(1)
     */
    private int manhattanDistance(
            int row,
            int col,
            int rows,
            int cols
    ) {

        return Math.abs(rows - 1 - row)
                + Math.abs(cols - 1 - col);
    }


    // =================================================================================
    // COMMON HELPER 4: MANHATTAN SHORTEST-PATH SHORTCUT
    // =================================================================================

    /**
     * Checks whether k is large enough to guarantee that we can
     * follow a Manhattan-shortest path.
     *
     * A shortest path without obstacles requires:
     *
     *      (rows - 1) + (cols - 1)
     *
     * steps.
     *
     * There are:
     *
     *      steps - 1
     *
     * intermediate cells, excluding the starting cell and destination.
     *
     * Both endpoints are guaranteed to be empty.
     *
     * Therefore, a Manhattan-shortest path can have at most:
     *
     *      rows + cols - 3
     *
     * obstacles.
     *
     * If:
     *
     *      k >= rows + cols - 3
     *
     * We can eliminate every obstacle on a Manhattan-shortest path.
     *
     * So:
     *
     *      Answer = rows + cols - 2
     *
     * Return:
     *
     *      -1 if shortcut does not apply.
     *
     *      Otherwise, the answer.
     *
     * Time:  O(1)
     * Space: O(1)
     */
    private int shortestPathWithEnoughEliminations(
            int rows,
            int cols,
            int k
    ) {

        int minimumStepsWithoutObstacles =
                rows + cols - 2;

        int maximumObstaclesOnManhattanPath =
                minimumStepsWithoutObstacles - 1;

        if (k >= maximumObstaclesOnManhattanPath) {

            return minimumStepsWithoutObstacles;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 1: DFS - BRUTE FORCE + BACKTRACKING
    // =================================================================================

    /**
     * Brute-force DFS.
     *
     *
     * IDEA:
     *
     * Explore all possible simple paths from start to destination.
     *
     * Maintain:
     *
     *      currentRow
     *      currentCol
     *      remainingEliminations
     *      currentSteps
     *
     * For every neighbor:
     *
     *      1. Check bounds.
     *      2. Determine whether it is an obstacle.
     *      3. Consume one elimination if needed.
     *      4. Reject if the budget becomes negative.
     *      5. Avoid cycles in the current path.
     *      6. Recurse.
     *      7. Backtrack.
     *
     *
     * WHY IS A BOOLEAN[][] SUFFICIENT FOR DFS BACKTRACKING?
     *
     * A simple shortest path never needs to revisit the same cell.
     *
     * If a path revisits a cell, the segment between its two visits
     * is a cycle.
     *
     * Removing the cycle:
     *
     *      - Reduces the number of steps.
     *      - Never requires more obstacle eliminations.
     *
     * Therefore, it cannot make the path worse.
     *
     * We only need to prevent revisiting cells on the current path.
     *
     *
     * IMPORTANT:
     *
     * We do not use a permanent visited[][].
     *
     * Different independent paths must be allowed to explore
     * the same cell.
     *
     *
     * PRUNING:
     *
     * If:
     *
     *      currentSteps + ManhattanDistance >= bestSteps
     *
     * We cannot improve the current best answer.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(4^(m*n)), coarse upper bound.
     *
     * SPACE COMPLEXITY:
     *
     *      O(m*n) for visited and recursion.
     *
     * Educational solution only.
     */
    public int shortestPathDfsBruteForce(
            int[][] grid,
            int k
    ) {

        if (!isValidInput(grid, k)) {
            return -1;
        }

        int rows = grid.length;

        int cols = grid[0].length;

        /*
         * Generalized edge case:
         *
         * Starting position is already the destination.
         */
        if (rows == 1 && cols == 1) {
            return 0;
        }

        /*
         * Apply the Manhattan shortcut first.
         */
        int shortcutAnswer = shortestPathWithEnoughEliminations(
                rows,
                cols,
                k
        );

        if (shortcutAnswer != -1) {
            return shortcutAnswer;
        }

        /*
         * Track cells only on the current DFS path.
         */
        boolean[][] onCurrentPath = new boolean[rows][cols];

        /*
         * Starting cell is part of the current path.
         */
        onCurrentPath[0][0] = true;

        /*
         * Mutable holder for the minimum answer found so far.
         */
        int[] bestSteps = {Integer.MAX_VALUE};

        dfsExplorePaths(
                grid,
                0,
                0,
                k,
                0,
                onCurrentPath,
                bestSteps
        );

        return bestSteps[0] == Integer.MAX_VALUE
                ? -1
                : bestSteps[0];
    }


    /**
     * Recursive DFS helper.
     *
     * remainingEliminations:
     *      Obstacles that can still be eliminated.
     *
     * currentSteps:
     *      Moves taken from (0,0) to the current cell.
     *
     * onCurrentPath:
     *      Prevents cycles in the current recursive branch.
     *
     * bestSteps:
     *      Best complete path found so far.
     */
    private void dfsExplorePaths(
            int[][] grid,
            int row,
            int col,
            int remainingEliminations,
            int currentSteps,
            boolean[][] onCurrentPath,
            int[] bestSteps
    ) {

        int rows = grid.length;

        int cols = grid[0].length;

        /*
         * BASE CASE:
         *
         * Destination reached.
         */
        if (row == rows - 1 && col == cols - 1) {

            bestSteps[0] = Math.min(
                    bestSteps[0],
                    currentSteps
            );

            return;
        }

        /*
         * PRUNING 1:
         *
         * No remaining elimination budget is possible for this branch.
         */
        if (remainingEliminations < 0) {
            return;
        }

        /*
         * PRUNING 2:
         *
         * Even the obstacle-free Manhattan completion cannot
         * beat the best known answer.
         */
        int minimumRemainingSteps = manhattanDistance(
                row,
                col,
                rows,
                cols
        );

        if (currentSteps + minimumRemainingSteps >= bestSteps[0]) {
            return;
        }

        /*
         * Explore four directions.
         */
        for (int[] direction : DIRECTIONS) {

            int nextRow = row + direction[0];

            int nextCol = col + direction[1];

            /*
             * Reject out-of-bounds neighbors.
             */
            if (!isInsideGrid(nextRow, nextCol, rows, cols)) {
                continue;
            }

            /*
             * Reject cells that are already part of the current path.
             *
             * Revisiting a cell creates a removable cycle.
             */
            if (onCurrentPath[nextRow][nextCol]) {
                continue;
            }

            /*
             * Determine the remaining obstacle budget.
             *
             * Moving into an empty cell:
             *
             *      Budget stays unchanged.
             *
             * Moving into an obstacle:
             *
             *      Consume one elimination.
             */
            int nextRemainingEliminations =
                    remainingEliminations - grid[nextRow][nextCol];

            /*
             * Cannot enter an obstacle when no eliminations remain.
             */
            if (nextRemainingEliminations < 0) {
                continue;
            }

            /*
             * Mark before recursion.
             */
            onCurrentPath[nextRow][nextCol] = true;

            /*
             * Explore the next cell.
             *
             * One movement adds exactly one step.
             */
            dfsExplorePaths(
                    grid,
                    nextRow,
                    nextCol,
                    nextRemainingEliminations,
                    currentSteps + 1,
                    onCurrentPath,
                    bestSteps
            );

            /*
             * BACKTRACK:
             *
             * Let other independent paths use this cell.
             */
            onCurrentPath[nextRow][nextCol] = false;
        }
    }


    // =================================================================================
    // APPROACH 2: BFS - 3D VISITED ARRAY
    // =================================================================================

    /**
     * BFS with three-dimensional visited tracking.
     *
     * THIS IS THE MOST STRAIGHTFORWARD CORRECT BFS SOLUTION.
     *
     *
     * STATE:
     *
     *      (row, col, remainingEliminations)
     *
     * DATA STRUCTURE:
     *
     *      boolean[][][] visited
     *
     *
     * WHY THREE DIMENSIONS?
     *
     * Because reaching the same cell with different remaining
     * elimination budgets represents different states.
     *
     *
     * INITIALIZATION:
     *
     *      visited[0][0][k] = true
     *
     *      Queue contains (0,0,k).
     *
     *      Steps = 0.
     *
     *
     * LEVEL ORDER:
     *
     *      Level 0 -> Start.
     *
     *      Level 1 -> Positions reachable in one step.
     *
     *      Level 2 -> Positions reachable in two steps.
     *
     *      ...
     *
     * The first time we dequeue the destination, the current
     * level is the minimum number of steps.
     *
     *
     * IMPORTANT:
     *
     * The starting cell does NOT contribute one step.
     *
     * Therefore:
     *
     *      Initial steps = 0.
     *
     *
     * TIME COMPLEXITY:
     *
     *      Number of states:
     *
     *          O(m*n*(k+1))
     *
     *      Maximum outgoing edges per state = 4.
     *
     *      Time:
     *
     *          O(m*n*k)
     *
     * SPACE:
     *
     *          O(m*n*k)
     */
    public int shortestPathBfs3D(
            int[][] grid,
            int k
    ) {

        if (!isValidInput(grid, k)) {
            return -1;
        }

        int rows = grid.length;

        int cols = grid[0].length;

        if (rows == 1 && cols == 1) {
            return 0;
        }

        /*
         * If the obstacle budget is sufficient for any Manhattan
         * shortest route, return immediately.
         */
        int shortcutAnswer = shortestPathWithEnoughEliminations(
                rows,
                cols,
                k
        );

        if (shortcutAnswer != -1) {
            return shortcutAnswer;
        }

        /*
         * 3D visited array.
         *
         * Dimensions:
         *
         *      [row][col][remainingEliminations]
         *
         * remainingEliminations ranges from 0 to k.
         */
        boolean[][][] visited =
                new boolean[rows][cols][k + 1];

        Queue<BfsState> queue = new ArrayDeque<>();

        /*
         * Initialize the starting state.
         */
        queue.offer(
                new BfsState(0, 0, k)
        );

        visited[0][0][k] = true;

        /*
         * The starting position requires zero movements.
         */
        int steps = 0;

        while (!queue.isEmpty()) {

            /*
             * Capture the current BFS level size.
             *
             * New states inserted during this loop belong to
             * the next level.
             */
            int currentLevelSize = queue.size();

            /*
             * Process every state requiring exactly 'steps'
             * movements from the source.
             */
            for (int index = 0; index < currentLevelSize; index++) {

                BfsState currentState = queue.poll();

                int row = currentState.row();

                int col = currentState.col();

                int remainingEliminations =
                        currentState.remainingEliminations();

                /*
                 * DESTINATION CHECK:
                 *
                 * The first time we reach the destination,
                 * BFS guarantees the minimum number of steps.
                 */
                if (row == rows - 1 && col == cols - 1) {
                    return steps;
                }

                /*
                 * Explore all four neighbors.
                 */
                for (int[] direction : DIRECTIONS) {

                    int nextRow = row + direction[0];

                    int nextCol = col + direction[1];

                    /*
                     * Check matrix boundaries.
                     */
                    if (!isInsideGrid(
                            nextRow,
                            nextCol,
                            rows,
                            cols
                    )) {

                        continue;
                    }

                    /*
                     * Calculate the remaining elimination budget.
                     *
                     * grid[nextRow][nextCol] is either 0 or 1.
                     */
                    int nextRemainingEliminations =
                            remainingEliminations
                                    - grid[nextRow][nextCol];

                    /*
                     * Cannot enter this cell without enough budget.
                     */
                    if (nextRemainingEliminations < 0) {
                        continue;
                    }

                    /*
                     * The exact state may already have been discovered.
                     *
                     * Notice that remainingEliminations is part
                     * of the visited key.
                     */
                    if (visited[nextRow][nextCol]
                            [nextRemainingEliminations]) {

                        continue;
                    }

                    /*
                     * Mark this exact state before enqueueing.
                     */
                    visited[nextRow][nextCol]
                            [nextRemainingEliminations] = true;

                    queue.offer(
                            new BfsState(
                                    nextRow,
                                    nextCol,
                                    nextRemainingEliminations
                            )
                    );
                }
            }

            /*
             * Completed one entire BFS level.
             *
             * Every state added during this level requires
             * one additional movement.
             */
            steps++;
        }

        /*
         * No feasible state reaches the destination.
         */
        return -1;
    }


    // =================================================================================
    // APPROACH 3: BFS - DOMINANCE PRUNING
    // =================================================================================

    /**
     * OPTIMIZED BFS USING A 2D DOMINANCE ARRAY.
     *
     *
     * IMPORTANT CONCEPT:
     *
     * A state can be discarded when another state at the same cell
     * has already been reached:
     *
     *      In no more steps.
     *
     *      With at least as many remaining eliminations.
     *
     *
     * STATE DOMINANCE:
     *
     * Suppose:
     *
     *      State A:
     *
     *          Cell = (r,c)
     *          Steps = 5
     *          Remaining = 3
     *
     *      State B:
     *
     *          Cell = (r,c)
     *          Steps = 7
     *          Remaining = 2
     *
     * State A dominates State B.
     *
     * Why?
     *
     * Both are at the same cell.
     *
     * State A:
     *
     *      - Already used fewer steps.
     *      - Has more obstacle eliminations remaining.
     *
     * Any future route available to B is also available to A.
     *
     * A will always produce an equal or better result.
     *
     *
     * DATA STRUCTURE:
     *
     *      int[][] maxRemainingEliminations
     *
     * Meaning:
     *
     *      Maximum remaining elimination budget among states
     *      already discovered at this cell.
     *
     *
     * INITIALIZATION:
     *
     *      Fill every entry with -1.
     *
     *      maxRemainingEliminations[0][0] = k
     *
     *
     * WHEN GENERATING A NEIGHBOR:
     *
     *      if (nextRemaining <= maxRemainingEliminations[nextRow][nextCol])
     *
     *          Skip.
     *
     *      Otherwise:
     *
     *          Update maxRemainingEliminations.
     *
     *          Enqueue the new state.
     *
     *
     * WHY IS THIS SAFE?
     *
     * BFS processes states in nondecreasing number of steps.
     *
     * When a new state is generated, all states previously discovered
     * at the same cell were reached in equal or fewer steps.
     *
     * If one of those states also has at least as much remaining
     * elimination budget, the new state is dominated.
     *
     *
     * IMPORTANT IMPLEMENTATION DETAIL:
     *
     * Do NOT discard an already queued state simply because
     * maxRemainingEliminations was subsequently increased.
     *
     * A later state with more remaining eliminations might have
     * been reached using MORE steps.
     *
     * That later state does not necessarily dominate the earlier one.
     *
     * Therefore, we apply dominance pruning when GENERATING
     * new states, not by blindly filtering the queue on dequeue.
     *
     *
     * COMPLEXITIES:
     *
     *      Time:  O(m*n*k)
     *
     *      Space: O(m*n*k) worst case due to queued states.
     *
     * The dominance matrix itself uses only O(m*n) space.
     *
     *
     * WHY USE THIS VERSION?
     *
     * It avoids storing a complete 3D visited array.
     *
     * It also eliminates many states that provide no benefit.
     *
     * This is a commonly used optimization for this problem.
     */
    public int shortestPathBfsWithDominance(
            int[][] grid,
            int k
    ) {

        if (!isValidInput(grid, k)) {
            return -1;
        }

        int rows = grid.length;

        int cols = grid[0].length;

        if (rows == 1 && cols == 1) {
            return 0;
        }

        /*
         * Global Manhattan shortcut.
         */
        int shortcutAnswer = shortestPathWithEnoughEliminations(
                rows,
                cols,
                k
        );

        if (shortcutAnswer != -1) {
            return shortcutAnswer;
        }

        /*
         * Stores the maximum remaining obstacle budget
         * among previously discovered states at each cell.
         *
         * -1 means no state has been discovered yet.
         */
        int[][] maxRemainingEliminations =
                new int[rows][cols];

        for (int row = 0; row < rows; row++) {

            Arrays.fill(
                    maxRemainingEliminations[row],
                    -1
            );
        }

        Queue<BfsState> queue = new ArrayDeque<>();

        /*
         * Initial state:
         *
         *      Position = (0,0)
         *      Remaining budget = k
         */
        queue.offer(
                new BfsState(0, 0, k)
        );

        maxRemainingEliminations[0][0] = k;

        /*
         * Start position is zero steps away.
         */
        int steps = 0;

        while (!queue.isEmpty()) {

            int currentLevelSize = queue.size();

            for (int index = 0; index < currentLevelSize; index++) {

                BfsState currentState = queue.poll();

                int row = currentState.row();

                int col = currentState.col();

                int remainingEliminations =
                        currentState.remainingEliminations();

                /*
                 * Destination reached.
                 *
                 * We process states in BFS level order,
                 * so this is the shortest number of steps.
                 */
                if (row == rows - 1 && col == cols - 1) {
                    return steps;
                }

                /*
                 * Generate four possible next positions.
                 */
                for (int[] direction : DIRECTIONS) {

                    int nextRow = row + direction[0];

                    int nextCol = col + direction[1];

                    /*
                     * Reject out-of-bounds neighbors.
                     */
                    if (!isInsideGrid(
                            nextRow,
                            nextCol,
                            rows,
                            cols
                    )) {

                        continue;
                    }

                    /*
                     * Consume an elimination if the next cell
                     * contains an obstacle.
                     */
                    int nextRemainingEliminations =
                            remainingEliminations
                                    - grid[nextRow][nextCol];

                    /*
                     * Insufficient budget.
                     */
                    if (nextRemainingEliminations < 0) {
                        continue;
                    }

                    /*
                     * DOMINANCE CHECK:
                     *
                     * An already discovered state at the same cell
                     * has at least as much remaining budget.
                     *
                     * Since BFS discovery is ordered by steps,
                     * that existing state was reached in equal
                     * or fewer steps.
                     *
                     * Therefore, this new state cannot improve
                     * the answer.
                     */
                    if (nextRemainingEliminations
                            <= maxRemainingEliminations[nextRow][nextCol]) {

                        continue;
                    }

                    /*
                     * This state is not dominated.
                     *
                     * Record the improved remaining budget.
                     */
                    maxRemainingEliminations[nextRow][nextCol] =
                            nextRemainingEliminations;

                    /*
                     * Enqueue the new state.
                     */
                    queue.offer(
                            new BfsState(
                                    nextRow,
                                    nextCol,
                                    nextRemainingEliminations
                            )
                    );
                }
            }

            /*
             * Completed one complete BFS level.
             */
            steps++;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 4: A* SEARCH - MANHATTAN HEURISTIC
    // =================================================================================

    /**
     * A* search on the expanded state graph.
     *
     *
     * A* FORMULA:
     *
     *      f(state) = g(state) + h(state)
     *
     * Where:
     *
     *      g(state) = Actual steps taken.
     *
     *      h(state) = Manhattan distance to destination.
     *
     *
     * STATE:
     *
     *      (row, col, remainingEliminations)
     *
     *
     * DATA STRUCTURES:
     *
     *      PriorityQueue<AStarState>
     *
     *      int[][][] bestSteps
     *
     *
     * PRIORITY:
     *
     *      Lowest estimatedTotalSteps first.
     *
     *      On ties, prefer states with more remaining eliminations.
     *
     *
     * WHY STORE bestSteps?
     *
     * A particular expanded state might be discovered multiple times.
     *
     * We only need to keep the best known actual number of steps
     * for each exact state.
     *
     * Stale entries are skipped when polled.
     *
     *
     * WHY DOES MANHATTAN WORK?
     *
     * It never overestimates the number of remaining steps.
     *
     * Every legal movement changes Manhattan distance by at most one.
     *
     * So it is admissible and consistent.
     *
     *
     * OPTIMALITY:
     *
     * With an admissible consistent heuristic, A* returns an
     * optimal path when the destination is removed from the
     * priority queue with its current best entry.
     *
     *
     * TIME COMPLEXITY:
     *
     * Let:
     *
     *      V = rows * cols * (k+1)
     *
     *      E = O(V)
     *
     * Time:
     *
     *      O((V+E) log V)
     *
     *      O(rows * cols * k * log(rows * cols * k))
     *
     * Space:
     *
     *      O(rows * cols * k)
     *
     *
     * WHEN TO USE?
     *
     * Useful when a strong target-directed heuristic can reduce
     * the explored search region.
     *
     * BFS is simpler for the given problem.
     */
    public int shortestPathAStar(
            int[][] grid,
            int k
    ) {

        if (!isValidInput(grid, k)) {
            return -1;
        }

        int rows = grid.length;

        int cols = grid[0].length;

        if (rows == 1 && cols == 1) {
            return 0;
        }

        /*
         * Apply the guaranteed Manhattan shortcut.
         */
        int shortcutAnswer = shortestPathWithEnoughEliminations(
                rows,
                cols,
                k
        );

        if (shortcutAnswer != -1) {
            return shortcutAnswer;
        }

        /*
         * bestSteps[row][col][remaining]:
         *
         * Best known actual number of steps to reach this exact state.
         */
        int[][][] bestSteps =
                new int[rows][cols][k + 1];

        /*
         * Initially, every state is unreachable.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                Arrays.fill(
                        bestSteps[row][col],
                        Integer.MAX_VALUE
                );
            }
        }

        /*
         * A* priority order:
         *
         *      1. Lowest f = g + h.
         *
         *      2. Higher remaining budget when f values are equal.
         *
         * The second condition is a tie-breaking strategy.
         * It does not affect correctness.
         */
        Comparator<AStarState> comparator =
                Comparator.comparingInt(
                                AStarState::estimatedTotalSteps
                        )
                        .thenComparing(
                                Comparator.comparingInt(
                                        AStarState::remainingEliminations
                                ).reversed()
                        )
                        .thenComparingInt(
                                AStarState::steps
                        );

        PriorityQueue<AStarState> openSet =
                new PriorityQueue<>(comparator);

        /*
         * Starting state:
         *
         *      g = 0
         *
         *      h = Manhattan distance from (0,0) to destination.
         */
        int startSteps = 0;

        int startHeuristic = manhattanDistance(
                0,
                0,
                rows,
                cols
        );

        int startEstimatedTotal =
                startSteps + startHeuristic;

        bestSteps[0][0][k] = 0;

        openSet.offer(
                new AStarState(
                        0,
                        0,
                        k,
                        startSteps,
                        startEstimatedTotal
                )
        );

        while (!openSet.isEmpty()) {

            /*
             * Remove the state with the smallest estimated total cost.
             */
            AStarState currentState = openSet.poll();

            int row = currentState.row();

            int col = currentState.col();

            int remainingEliminations =
                    currentState.remainingEliminations();

            int currentSteps = currentState.steps();

            /*
             * STALE ENTRY CHECK:
             *
             * A better path to this exact state may have been
             * discovered after this state was inserted.
             */
            if (currentSteps !=
                    bestSteps[row][col][remainingEliminations]) {

                continue;
            }

            /*
             * Destination reached optimally.
             *
             * Manhattan heuristic is consistent.
             */
            if (row == rows - 1 && col == cols - 1) {
                return currentSteps;
            }

            /*
             * Explore all four neighbors.
             */
            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];

                int nextCol = col + direction[1];

                if (!isInsideGrid(
                        nextRow,
                        nextCol,
                        rows,
                        cols
                )) {

                    continue;
                }

                /*
                 * Calculate the next remaining budget.
                 */
                int nextRemainingEliminations =
                        remainingEliminations
                                - grid[nextRow][nextCol];

                if (nextRemainingEliminations < 0) {
                    continue;
                }

                /*
                 * Actual cost:
                 *
                 * One additional movement.
                 */
                int candidateSteps = currentSteps + 1;

                /*
                 * The same expanded state may have been discovered
                 * through another path.
                 *
                 * Only accept an improvement.
                 */
                if (candidateSteps >=
                        bestSteps[nextRow][nextCol][nextRemainingEliminations]) {

                    continue;
                }

                /*
                 * Record the new best actual distance.
                 */
                bestSteps[nextRow][nextCol][nextRemainingEliminations] =
                        candidateSteps;

                /*
                 * Estimate the remaining distance using Manhattan.
                 */
                int estimatedRemainingSteps = manhattanDistance(
                        nextRow,
                        nextCol,
                        rows,
                        cols
                );

                /*
                 * A*:
                 *
                 *      f = g + h
                 */
                int estimatedTotalSteps =
                        candidateSteps + estimatedRemainingSteps;

                openSet.offer(
                        new AStarState(
                                nextRow,
                                nextCol,
                                nextRemainingEliminations,
                                candidateSteps,
                                estimatedTotalSteps
                        )
                );
            }
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 5: DIJKSTRA ON THE EXPANDED STATE GRAPH
    // =================================================================================

    /**
     * Dijkstra using:
     *
     *      (row, col, remainingEliminations)
     *
     * as the vertex representation.
     *
     *
     * WHY IS THIS VALID?
     *
     * Every expanded-state transition has cost 1.
     *
     * Dijkstra supports non-negative edge weights.
     *
     * Therefore, it can solve this problem.
     *
     *
     * WHY IS IT NOT THE PREFERRED SOLUTION?
     *
     * Every edge has identical cost 1.
     *
     * BFS already processes states in nondecreasing distance order.
     *
     * Dijkstra adds unnecessary PriorityQueue operations.
     *
     *
     * DATA STRUCTURES:
     *
     *      int[][][] bestSteps
     *
     *      PriorityQueue<DijkstraState>
     *
     *
     * RELAXATION:
     *
     *      candidateSteps = currentSteps + 1
     *
     * Update the exact state if the candidate is shorter.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V log V)
     *
     *      V = m*n*(k+1)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V)
     */
    public int shortestPathDijkstraExpandedState(
            int[][] grid,
            int k
    ) {

        if (!isValidInput(grid, k)) {
            return -1;
        }

        int rows = grid.length;

        int cols = grid[0].length;

        if (rows == 1 && cols == 1) {
            return 0;
        }

        int shortcutAnswer = shortestPathWithEnoughEliminations(
                rows,
                cols,
                k
        );

        if (shortcutAnswer != -1) {
            return shortcutAnswer;
        }

        /*
         * Best number of steps for every expanded state.
         */
        int[][][] bestSteps =
                new int[rows][cols][k + 1];

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                Arrays.fill(
                        bestSteps[row][col],
                        Integer.MAX_VALUE
                );
            }
        }

        /*
         * Dijkstra min-heap:
         *
         * Smallest number of steps first.
         */
        PriorityQueue<DijkstraState> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingInt(
                                DijkstraState::steps
                        )
                );

        /*
         * Initial state.
         */
        bestSteps[0][0][k] = 0;

        minHeap.offer(
                new DijkstraState(
                        0,
                        0,
                        k,
                        0
                )
        );

        while (!minHeap.isEmpty()) {

            DijkstraState currentState = minHeap.poll();

            int row = currentState.row();

            int col = currentState.col();

            int remainingEliminations =
                    currentState.remainingEliminations();

            int currentSteps = currentState.steps();

            /*
             * Skip outdated priority queue entries.
             */
            if (currentSteps !=
                    bestSteps[row][col][remainingEliminations]) {

                continue;
            }

            /*
             * Destination removed with its final minimum cost.
             */
            if (row == rows - 1 && col == cols - 1) {
                return currentSteps;
            }

            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];

                int nextCol = col + direction[1];

                if (!isInsideGrid(
                        nextRow,
                        nextCol,
                        rows,
                        cols
                )) {

                    continue;
                }

                int nextRemainingEliminations =
                        remainingEliminations
                                - grid[nextRow][nextCol];

                if (nextRemainingEliminations < 0) {
                    continue;
                }

                int candidateSteps = currentSteps + 1;

                /*
                 * Relax the next expanded state.
                 */
                if (candidateSteps <
                        bestSteps[nextRow][nextCol][nextRemainingEliminations]) {

                    bestSteps[nextRow][nextCol][nextRemainingEliminations] =
                            candidateSteps;

                    minHeap.offer(
                            new DijkstraState(
                                    nextRow,
                                    nextCol,
                                    nextRemainingEliminations,
                                    candidateSteps
                            )
                    );
                }
            }
        }

        return -1;
    }


    // =================================================================================
    // LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode-compatible method.
     *
     * Recommended solution:
     *
     *      BFS + Dominance Pruning + Manhattan Shortcut.
     *
     *
     * WHY THIS SOLUTION?
     *
     *      1. The graph is unweighted.
     *
     *      2. Every movement costs one step.
     *
     *      3. The state includes the remaining elimination budget.
     *
     *      4. BFS guarantees the minimum number of steps.
     *
     *      5. Dominance pruning removes unnecessary states.
     *
     *      6. Manhattan shortcut handles large elimination budgets
     *         in O(1) time.
     *
     *
     * WORST-CASE COMPLEXITY:
     *
     *      Time:  O(m*n*k)
     *
     *      Space: O(m*n*k)
     */
    public int shortestPath(int[][] grid, int k) {

        return shortestPathBfsWithDominance(grid, k);
    }


    // =================================================================================
    // 14. DETAILED EXAMPLES AND EDGE CASES
    // =================================================================================

    /*
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 1: LEETCODE EXAMPLE 1
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0, 0, 0},
     *          {1, 1, 0},
     *          {0, 0, 0},
     *          {0, 1, 1},
     *          {0, 0, 0}
     *      };
     *
     *      k = 1
     *
     * Output:
     *
     *      6
     *
     *
     * ONE SHORTEST PATH:
     *
     *      (0,0)
     *          |
     *      (0,1)
     *          |
     *      (0,2)
     *          |
     *      (1,2)
     *          |
     *      (2,2)
     *          |
     *      (3,2)  <-- eliminate obstacle
     *          |
     *      (4,2)
     *
     * Total moves:
     *
     *      6
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 2: LEETCODE EXAMPLE 2
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0, 1, 1},
     *          {1, 1, 1},
     *          {1, 0, 0}
     *      };
     *
     *      k = 1
     *
     * Output:
     *
     *      -1
     *
     *
     * REASON:
     *
     * Every possible path requires eliminating at least two obstacles.
     *
     * The available budget is only one.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 3: SINGLE CELL
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0}
     *      };
     *
     *      k = 1
     *
     * Output:
     *
     *      0
     *
     * REASON:
     *
     * Start and destination are the same cell.
     *
     * No movement is required.
     *
     * IMPORTANT:
     *
     * Do not return 1.
     *
     * The problem asks for the number of movements, not visited cells.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 4: DIRECT PATH, NO OBSTACLES
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0, 0},
     *          {0, 0}
     *      };
     *
     *      k = 0
     *
     * Output:
     *
     *      2
     *
     * One shortest path:
     *
     *      (0,0) -> (0,1) -> (1,1)
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 5: ENOUGH ELIMINATIONS FOR MANHATTAN SHORTEST PATH
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0, 1, 1},
     *          {1, 1, 0},
     *          {1, 0, 0}
     *      };
     *
     *      k = 3
     *
     * Manhattan distance:
     *
     *      (3 - 1) + (3 - 1) = 4
     *
     * Maximum obstacles on a Manhattan-shortest path:
     *
     *      3 + 3 - 3 = 3
     *
     * Since k >= 3:
     *
     *      Answer = 4
     *
     * BFS is unnecessary.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 6: SAME CELL, DIFFERENT REMAINING BUDGETS
     * ---------------------------------------------------------------------------------
     *
     * Suppose BFS reaches cell (2,2) through two paths:
     *
     *      State A:
     *
     *          Steps = 4
     *          Remaining = 1
     *
     *      State B:
     *
     *          Steps = 5
     *          Remaining = 2
     *
     * Neither state dominates the other.
     *
     * State A:
     *
     *      Fewer steps.
     *
     * State B:
     *
     *      More eliminations.
     *
     * We must preserve both possibilities.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 7: DOMINATED STATE
     * ---------------------------------------------------------------------------------
     *
     * Suppose:
     *
     *      State A:
     *
     *          Cell = (2,2)
     *          Steps = 4
     *          Remaining = 3
     *
     *      State B:
     *
     *          Cell = (2,2)
     *          Steps = 5
     *          Remaining = 1
     *
     * State A is strictly better.
     *
     * It has:
     *
     *      - Fewer steps.
     *      - More remaining eliminations.
     *
     * State B can safely be discarded.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 8: DEAD END
     * ---------------------------------------------------------------------------------
     *
     * The search may reach cells from which all four neighbors:
     *
     *      - Are outside the grid.
     *      - Have already been visited in the exact state.
     *      - Require more obstacle eliminations than remain.
     *
     * Such states produce no outgoing transitions.
     *
     * BFS continues with other queued states.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 9: SINGLE ROW
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0, 1, 0, 1, 0}
     *      };
     *
     *      k = 2
     *
     * Output:
     *
     *      4
     *
     * We must move through the row from left to right.
     *
     * Two obstacles must be eliminated.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 10: SINGLE COLUMN
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = {
     *          {0},
     *          {1},
     *          {0},
     *          {1},
     *          {0}
     *      };
     *
     *      k = 2
     *
     * Output:
     *
     *      4
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 11: NULL GRID
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = null
     *
     * Output:
     *
     *      -1
     *
     * Defensive handling outside the LeetCode constraints.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 12: EMPTY GRID
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      grid = new int[0][0]
     *
     * Output:
     *
     *      -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 13: INVALID BUDGET
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      k = -1
     *
     * Output:
     *
     *      -1
     *
     *
     * IMPORTANT EDGE-CASE CHECKLIST:
     *
     *      [x] Null grid.
     *      [x] Empty grid.
     *      [x] Null row.
     *      [x] Ragged matrix.
     *      [x] Invalid cell value.
     *      [x] Start equals destination.
     *      [x] No obstacles.
     *      [x] No eliminations available.
     *      [x] More than enough eliminations.
     *      [x] Exactly enough eliminations.
     *      [x] One fewer elimination than required.
     *      [x] Multiple paths to the same cell.
     *      [x] Same cell with different budgets.
     *      [x] Dominated state.
     *      [x] Dead ends.
     *      [x] Single row.
     *      [x] Single column.
     *      [x] Destination unreachable.
     *
     *
     * =====================================================================================
     * 15. WHY THE BFS SOLUTION IS CORRECT
     * =====================================================================================
     *
     * We model every state as:
     *
     *      (row, col, remainingEliminations)
     *
     * An edge connects two states when:
     *
     *      - We move to an adjacent cell.
     *      - The next cell is within grid boundaries.
     *      - We have enough eliminations to enter it.
     *
     * Every edge costs exactly one movement.
     *
     * Therefore, the expanded graph is unweighted.
     *
     * BFS explores states in nondecreasing distance from the
     * starting state.
     *
     * So:
     *
     *      The first time we reach any destination state,
     *      its number of steps is minimum.
     *
     * There might be multiple destination states:
     *
     *      (m-1, n-1, 0)
     *
     *      (m-1, n-1, 1)
     *
     *      ...
     *
     *      (m-1, n-1, k)
     *
     * We do not care which budget remains.
     *
     * We only need the first destination state reached.
     *
     * This proves the optimality of BFS.
     *
     *
     * =====================================================================================
     * 16. WHY THE DOMINANCE OPTIMIZATION IS CORRECT
     * =====================================================================================
     *
     * At the same cell, consider two states:
     *
     *      A = (row, col, remainingA, stepsA)
     *
     *      B = (row, col, remainingB, stepsB)
     *
     * Suppose:
     *
     *      stepsA <= stepsB
     *
     * AND:
     *
     *      remainingA >= remainingB
     *
     * Then A dominates B.
     *
     * WHY?
     *
     * Both are at exactly the same position.
     *
     * Any continuation available to B requires some number of:
     *
     *      - Movements.
     *      - Obstacle eliminations.
     *
     * A has:
     *
     *      - Already used no more movements.
     *      - At least as many remaining eliminations.
     *
     * Thus A can perform every continuation available to B.
     *
     * Its total path length will be no greater.
     *
     * Therefore B can never give a better solution.
     *
     * BFS provides the important ordering:
     *
     *      States are discovered in nondecreasing steps.
     *
     * So for a newly generated state, previously discovered
     * states at that cell have been reached in equal or fewer steps.
     *
     * Tracking only the maximum previously discovered remaining
     * budget is sufficient for this pruning rule.
     *
     *
     * =====================================================================================
     * 17. WHY ORDINARY BFS IS NOT ENOUGH
     * =====================================================================================
     *
     * Ordinary grid BFS generally uses:
     *
     *      boolean[][] visited
     *
     * This works when the future possibilities depend only
     * on the current position.
     *
     * But here:
     *
     *      Future possibilities depend on BOTH:
     *
     *          1. Current position.
     *          2. Remaining elimination budget.
     *
     * Therefore, a cell can be revisited under a different
     * elimination budget.
     *
     * Correct state:
     *
     *      (row, col, remainingEliminations)
     *
     * This is a general pattern known as:
     *
     *      BFS WITH ADDITIONAL STATE
     *
     *
     * =====================================================================================
     * 18. WHEN ARE THE OTHER GRAPH ALGORITHMS RELEVANT?
     * =====================================================================================
     *
     * BFS:
     *
     *      Equal-cost transitions.
     *
     *      Correct algorithm here.
     *
     * Dijkstra:
     *
     *      Non-negative, potentially different transition costs.
     *
     *      Can solve the expanded graph, but is unnecessary because
     *      all movements cost one.
     *
     * 0-1 BFS:
     *
     *      Only when expanded-state edge weights are 0 or 1.
     *
     *      Not needed here.
     *
     * Bellman-Ford:
     *
     *      Negative-weight or general weighted shortest paths.
     *
     *      Unnecessary here.
     *
     * A*:
     *
     *      Useful when there is a good admissible heuristic
     *      towards the destination.
     *
     *      Manhattan distance works here.
     *
     * Bidirectional BFS:
     *
     *      Not a straightforward optimization here.
     *
     *      The remaining-elimination resource must be represented
     *      on BOTH search directions, and the meeting condition
     *      must combine resource consumption correctly.
     *
     *      Ordinary bidirectional BFS on just (row,col) would be wrong.
     *
     *
     * =====================================================================================
     * 19. COMPARISON WITH PREVIOUS GRAPH PROBLEMS
     * =====================================================================================
     *
     * +--------------------------------------+-------------------------------+
     * | Problem                              | State                          |
     * +--------------------------------------+-------------------------------+
     * | 1091. Shortest Path Binary Matrix     | (row, col)                    |
     * | 909. Snakes and Ladders               | (square)                      |
     * | 1197. Minimum Knight Moves            | (x, y)                        |
     * | 743. Network Delay Time               | (node)                        |
     * | 1514. Path with Maximum Probability   | (node)                        |
     * | 1293. Grid with Obstacles Elimination | (row, col, remainingBudget)   |
     * +--------------------------------------+-------------------------------+
     *
     *
     * IMPORTANT INSIGHT:
     *
     * When the future possible actions depend on something beyond
     * the current vertex, that information must become part of the
     * graph state.
     *
     * Examples:
     *
     *      Position + Remaining Fuel
     *
     *      Position + Remaining Obstacles
     *
     *      Node + Number of Stops
     *
     *      Position + Keys Collected
     *
     *      Position + Time Modulo Period
     *
     *      Node + Remaining Coupons
     *
     *      Position + Direction / Facing
     *
     * These are all examples of expanded-state BFS or graph search.
     *
     *
     * =====================================================================================
     * 20. HOW TO DERIVE THIS SOLUTION IN AN INTERVIEW
     * =====================================================================================
     *
     * STEP 1: IDENTIFY THE BASIC GRAPH.
     *
     *      Each cell is a node.
     *
     *      Four-directional movement creates edges.
     *
     *
     * STEP 2: IDENTIFY THE ADDITIONAL CONSTRAINT.
     *
     *      We have a limited number of obstacle eliminations.
     *
     *
     * STEP 3: ASK WHETHER (ROW,COL) IS A SUFFICIENT STATE.
     *
     *      No.
     *
     *      The remaining obstacle budget affects future possibilities.
     *
     *
     * STEP 4: EXPAND THE STATE.
     *
     *      (row, col, remainingEliminations)
     *
     *
     * STEP 5: IDENTIFY EDGE COST.
     *
     *      Every movement costs one step.
     *
     *
     * STEP 6: CHOOSE BFS.
     *
     *      Expanded graph is unweighted.
     *
     *
     * STEP 7: IMPLEMENT 3D BFS.
     *
     *      Use boolean[m][n][k+1].
     *
     *
     * STEP 8: OPTIMIZE.
     *
     *      - Manhattan shortcut.
     *      - Dominance pruning.
     *
     *
     * STEP 9: STATE COMPLEXITIES.
     *
     *      V = m*n*(k+1)
     *
     *      Each state has at most four transitions.
     *
     *      Time:  O(m*n*k)
     *
     *      Space: O(m*n*k)
     *
     *
     * =====================================================================================
     * 21. WHICH SOLUTIONS SHOULD YOU PROPOSE IN AN INTERVIEW?
     * =====================================================================================
     *
     * FIRST: BRUTE-FORCE DFS
     *
     *      Explain why we need backtracking and why cycles can be removed.
     *
     *      Mention exponential complexity.
     *
     *
     * SECOND: BFS WITH 3D VISITED
     *
     *      This is the fundamental optimal graph-search solution.
     *
     *      Explain why the state has three dimensions.
     *
     *
     * THIRD: BFS WITH DOMINANCE PRUNING
     *
     *      Explain why a state with fewer steps and more resources
     *      dominates a state at the same position.
     *
     *      This is the optimized implementation.
     *
     *
     * FOURTH: A* WITH MANHATTAN DISTANCE
     *
     *      Useful advanced extension.
     *
     *      Explain admissibility and consistency.
     *
     *
     * FINAL RECOMMENDATION:
     *
     * For LeetCode 1293, propose:
     *
     *      BFS + (row, col, remainingEliminations)
     *
     * Then optimize using:
     *
     *      1. Manhattan shortcut.
     *      2. Dominance pruning.
     *
     *
     * FINAL COMPLEXITIES:
     *
     *      Time:
     *
     *          O(m * n * k)
     *
     *      Space:
     *
     *          O(m * n * k)
     *
     * =====================================================================================
     */
}
