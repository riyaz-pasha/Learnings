/**
 * ============================================================================
 * MINIMUM KNIGHT MOVES - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: Is the chessboard genuinely infinite, meaning I don't need to bounds-check against 8x8?
 *    -> Why: Confirms we only bounds-check for optimization, not for game rules.
 * Q: Can the coordinates (x, y) be negative? 
 *    -> Why: Dictates whether we need to handle all 4 quadrants or can simplify the space.
 * Q: Are we guaranteed that the target is reachable?
 *    -> Why: A knight can reach any square on an infinite board, but asking shows mathematical rigor.
 * Q: Do the x and y coordinates fit in standard integer limits?
 *    -> Why: Prevents integer overflow during distance or target calculations (Constraints say <= 300, so safe).
 *
 *
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The Core Challenge: We need the *shortest path* on an *unweighted graph* (all moves cost 1). 
 * The binding constraint isn't the board size, but the explosive branching factor. A knight has 
 * 8 possible moves. At depth D, we have 8^D paths. Unchecked, this causes Time Limit Exceeded (TLE) 
 * and memory exhaustion.
 *
 * Approach 1: Naive Breadth-First Search (BFS)
 * - What I'd try: A standard queue-based BFS starting at (0,0), exploring all 8 directions, 
 *   using a `Set<String>` for visited coordinates.
 * - Why it works: BFS inherently finds the shortest path in unweighted graphs.
 * - Why it's too slow: It searches radially outwards in all 360 degrees. To reach (300, 300), 
 *   it explores hundreds of thousands of squares going in the completely wrong direction (e.g., into 
 *   the negative quadrants). 
 * - What work is repeated: We spend time calculating paths moving *away* from the target.
 *
 * Approach 2: Pruned First-Quadrant BFS (The Iterative Sweet Spot)
 * - The Observation (Symmetry): A chessboard is symmetric across both axes and diagonals. Reaching 
 *   (-5, 7) takes the exact same moves as reaching (5, 7). 
 * - What I'd try: Immediately take `x = Math.abs(x)` and `y = Math.abs(y)`. Now our target is strictly 
 *   in the first quadrant. During BFS, we only enqueue next positions if they are >= -2. 
 *   (Why -2? To reach (1,1) in 2 moves, the knight must temporarily step slightly "out of bounds" 
 *   to (-1, 2) before coming back).
 * - Why it works: We eliminate 3 out of 4 quadrants from our search space.
 * - Time & Space: O(x * y) because we only explore a rectangle bounded roughly by the target coordinates.
 *
 * Approach 3: Top-Down DP / Depth-First Search with Memoization (The Optimum)
 * - The Observation (Work Backwards): Instead of starting at (0,0) and branching out, what if we start 
 *   at (x,y) and work *backwards* to (0,0)? If we only allow moves that take us *closer* to the origin, 
 *   our 8 choices collapse into just 2 choices: `(x-1, y-2)` and `(x-2, y-1)`.
 * - What I'd try: A recursive function `dfs(x, y) = 1 + min(dfs(x-1, y-2), dfs(x-2, y-1))`. 
 *   To handle the edge case where a knight temporarily overshoots the axes (e.g., reaching 0,0 from 1,1), 
 *   we use absolute values on the recursive calls: `Math.abs(x-1)`.
 * - Time & Space: O(x * y) worst case, but the constant factor is minuscule because we strictly move 
 *   towards the origin. The branching factor drops from 8 to 2. Space is O(x * y) for the memoization array.
 * - Decision: I would write Approach 3. It's incredibly elegant, requires far less code than a bounded BFS, 
 *   and shows a deep understanding of mathematical problem simplification.
 *
 *
 * 3. ADDITIONAL INSIGHTS
 * ------------------------------------------------
 * Key Insight - "The Folding Board":
 * By using `Math.abs()` on the coordinates in our recursive DFS calls, we don't just handle negative 
 * targets—we dynamically "fold" the infinite chessboard over itself. If a knight steps into the negative 
 * coordinates to make an optimal turn, `Math.abs()` instantly mirrors it back into the first quadrant. 
 * We never have to represent negative array indices!
 *
 * Base Cases & The Infinite Loop Pitfall:
 * You must define base cases carefully to stop the recursion.
 * 1. Target reached: `if (x == 0 && y == 0) return 0;`
 * 2. The Danger Zone: `if (x + y == 2) return 2;`
 *    -> Why? Consider reaching (1, 1). The shortest path is (0,0) -> (2,1) -> (1,1) (2 moves). 
 *       If we let the recursion run `dfs(1,1)`, it calls `dfs(abs(1-2), abs(1-1))` = `dfs(1,0)`.
 *       Then `dfs(1,0)` calls `dfs(abs(1-1), abs(0-2))` = `dfs(0,2)`.
 *       Then `dfs(0,2)` calls `dfs(abs(0-2), abs(2-1))` = `dfs(2,1)`... which mirrors back to `(1,2)`.
 *       The knight dances around the origin forever! Forcing `x+y == 2` to return 2 breaks this loop.
 *
 * Dry Run: dfs(2, 1)
 * 1. dfs(2, 1): x+y = 3. Not a base case.
 * 2. Branch 1: dfs(|2-1|, |1-2|) -> dfs(1, 1). 
 * 3. Branch 2: dfs(|2-2|, |1-1|) -> dfs(0, 0).
 * 4. Evaluate dfs(1, 1): x+y == 2. Returns 2.
 * 5. Evaluate dfs(0, 0): x+y == 0. Returns 0.
 * 6. dfs(2, 1) = 1 + min(2, 0) = 1. (Correct! (0,0) to (2,1) is exactly 1 knight move).
 *
 * Pattern Recognition:
 * - Deterministic, symmetric game states -> Work backwards (Top-Down DP) to aggressively prune branches.
 * - Similar Problems: "Word Ladder II" (working backwards from target), "Target Sum" (memoization).
 *
 * Interview Script Snippet:
 * "A standard BFS will explore radially and waste massive amounts of time moving away from the target. 
 * Since the board is symmetric, reaching (-X, Y) is the same as reaching (X, Y). I'll take the absolute 
 * value of the target to stay in Quadrant 1. Furthermore, instead of branching out 8 ways from the start, 
 * I'll work backwards from the target. By only considering the 2 moves that bring us closer to the origin, 
 * I reduce the branching factor from 8 to 2. I'll memoize the states in a 2D array to achieve O(x*y) time."
 *
 * 5. SUMMARY
 * ------------------------------------------------
 * - Core pattern: Top-Down DP / DFS with Memoization (working backwards).
 * - Key observation: Absolute values "fold" the board, allowing us to safely bounce off axes without 
 *   tracking negative coordinates.
 * - Most common trap: Missing the `x+y == 2` base case, causing an infinite recursion cycle near the origin.
 * - Mental trigger: "Infinite symmetric board -> Work backwards, use absolute values."
 */

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

public class MinimumKnightMoves {

    /**
     * OPTIMAL APPROACH: Top-Down DP (Memoization)
     * Time Complexity: O(|x| * |y|) - bounded by the rectangle between origin and target.
     * Space Complexity: O(|x| * |y|) - for the memoization array.
     */
    public int minKnightMoves(int x, int y) {
        // Exploit symmetry: target is mirrored into the first quadrant.
        x = Math.abs(x);
        y = Math.abs(y);
        
        // Since max x and y are 300, our coordinates going backwards will practically 
        // never exceed 302. Size 310 is exceptionally safe to prevent out-of-bounds.
        int[][] memo = new int[310][310];
        
        // Fill memo with -1 to denote uncalculated states
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        
        return dfs(x, y, memo);
    }

    private int dfs(int x, int y, int[][] memo) {
        // Base Case 1: We've reached the origin
        if (x + y == 0) {
            return 0;
        }
        
        // Base Case 2: The "Danger Zone" ring around the origin
        // Coordinates (1,1), (0,2), and (2,0) all take exactly 2 moves to reach.
        // Intercepting them here prevents the knight from infinitely dancing around the origin.
        if (x + y == 2) {
            return 2;
        }
        
        // Return cached result if we've already solved for this coordinate
        if (memo[x][y] != -1) {
            return memo[x][y];
        }
        
        // Recursive Step: We only evaluate the 2 directions that pull us CLOSER to (0,0).
        // Using Math.abs allows the knight to temporarily step slightly negative 
        // (which mathematically just bounces/mirrors it back into our valid array space).
        int path1 = dfs(Math.abs(x - 1), Math.abs(y - 2), memo);
        int path2 = dfs(Math.abs(x - 2), Math.abs(y - 1), memo);
        
        // Store the minimum of the two paths + 1 (for the current move)
        memo[x][y] = 1 + Math.min(path1, path2);
        
        return memo[x][y];
    }

    /**
     * ALTERNATIVE APPROACH: First-Quadrant Pruned BFS
     * (Included for completeness - this is often the expected answer if DP doesn't click)
     * Time Complexity: O(|x| * |y|)
     * Space Complexity: O(|x| * |y|)
     */
    public int minKnightMovesBFS(int x, int y) {
        x = Math.abs(x);
        y = Math.abs(y);
        
        Queue<int[]> queue = new LinkedList<>();
        // Visited array needs a +2 offset because our bounds allow dipping to -2
        boolean[][] visited = new boolean[310][310];
        
        // Start at 0,0. Note: offset coordinates by +2 in the visited array.
        queue.offer(new int[]{0, 0});
        visited[2][2] = true; // (0+2, 0+2)
        
        // All 8 possible knight moves
        int[][] directions = {{1,2},{2,1},{2,-1},{1,-2},{-1,-2},{-2,-1},{-2,1},{-1,2}};
        int moves = 0;
        
        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                int[] curr = queue.poll();
                int currX = curr[0];
                int currY = curr[1];
                
                if (currX == x && currY == y) {
                    return moves;
                }
                
                for (int[] dir : directions) {
                    int nextX = currX + dir[0];
                    int nextY = currY + dir[1];
                    
                    // Pruning: We only allow coords >= -2 to prevent searching negative quadrants.
                    // Max bound is arbitrarily ~305 since target <= 300.
                    if (nextX >= -2 && nextY >= -2 && nextX < 305 && nextY < 305) {
                        if (!visited[nextX + 2][nextY + 2]) {
                            visited[nextX + 2][nextY + 2] = true;
                            queue.offer(new int[]{nextX, nextY});
                        }
                    }
                }
            }
            moves++;
        }
        return -1;
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        MinimumKnightMoves solver = new MinimumKnightMoves();

        System.out.println("--- Testing Optimal Top-Down DP ---");

        // Test Case 1: Origin (0 moves)
        System.out.println("Target (0, 0) - Expected: 0, Got: " + solver.minKnightMoves(0, 0));

        // Test Case 2: One move away
        System.out.println("Target (2, 1) - Expected: 1, Got: " + solver.minKnightMoves(2, 1));

        // Test Case 3: The Danger Zone (Requires moving away to move closer)
        System.out.println("Target (1, 1) - Expected: 2, Got: " + solver.minKnightMoves(1, 1));

        // Test Case 4: General Example
        System.out.println("Target (5, 5) - Expected: 4, Got: " + solver.minKnightMoves(5, 5));

        // Test Case 5: Large Coordinates (Constraint limits)
        System.out.println("Target (300, 300) - Expected: 200, Got: " + solver.minKnightMoves(300, 300));
        
        // Test Case 6: Negative Coordinates (Symmetry handles this)
        System.out.println("Target (-2, -1) - Expected: 1, Got: " + solver.minKnightMoves(-2, -1));


        System.out.println("\n--- Testing Pruned BFS ---");
        System.out.println("Target (5, 5) - Expected: 4, Got: " + solver.minKnightMovesBFS(5, 5));
        System.out.println("Target (1, 1) - Expected: 2, Got: " + solver.minKnightMovesBFS(1, 1));
    }
}











































import java.util.*;

/**
 * ============================================================
 *              MINIMUM KNIGHT MOVES (ALL APPROACHES)
 * ============================================================
 *
 * Problem:
 * --------
 * Given (x, y), find minimum knight moves from (0,0)
 *
 * Knight moves:
 * (±2, ±1), (±1, ±2)
 *
 * Constraints:
 * -300 ≤ x, y ≤ 300
 *
 * ============================================================
 * 🧠 INTERVIEW THINKING FLOW
 * ============================================================
 *
 * Step 1: This is a graph problem
 *   → Each coordinate = node
 *   → Each move = edge
 *
 * Step 2: All edges have equal weight (1 move)
 *   → Use BFS for shortest path
 *
 * Step 3: Infinite board → optimize
 *   → Use symmetry (reduce to 1 quadrant)
 *   → Bound the search space
 *
 * Step 4: Advanced optimizations
 *   → Bidirectional BFS
 *   → Mathematical pattern
 *   → A* search
 *
 * ============================================================
 * 🚀 INCLUDED APPROACHES
 * ============================================================
 *
 * 1. BFS (Standard)
 * 2. Bidirectional BFS (Faster)
 * 3. Mathematical (O(1))
 * 4. A* Search (Heuristic based)
 *
 * ============================================================
 */
public class MinimumKnightMovesAll {

    // All 8 knight moves
    private static final int[][] DIRS = {
        {2, 1}, {1, 2}, {-1, 2}, {-2, 1},
        {-2, -1}, {-1, -2}, {1, -2}, {2, -1}
    };

    /* ============================================================
     * 🟢 APPROACH 1: BFS (Most Important for Interviews)
     * ============================================================
     *
     * Idea:
     * -----
     * Treat grid as graph and run BFS from (0,0)
     *
     * Optimizations:
     * --------------
     * 1. Symmetry: convert (x, y) → (abs(x), abs(y))
     * 2. Bound search space → avoid infinite expansion
     *
     * Time:  O(x * y)
     * Space: O(x * y)
     *
     * ============================================================
     */
    public int bfs(int x, int y) {

        // ---- Step 1: Symmetry ----
        x = Math.abs(x);
        y = Math.abs(y);

        Queue<int[]> queue = new ArrayDeque<>();
        queue.offer(new int[]{0, 0});

        Set<String> visited = new HashSet<>();
        visited.add("0,0");

        int steps = 0;

        while (!queue.isEmpty()) {

            int size = queue.size();

            // Process one BFS level (all nodes at same distance)
            for (int i = 0; i < size; i++) {

                int[] curr = queue.poll();
                int cx = curr[0];
                int cy = curr[1];

                // 🎯 Target reached
                if (cx == x && cy == y) {
                    return steps;
                }

                // Explore all 8 moves
                for (int[] d : DIRS) {
                    int nx = cx + d[0];
                    int ny = cy + d[1];

                    // ---- Pruning ----
                    // Don't go too far negative
                    if (nx < -2 || ny < -2) continue;

                    // Don't go too far positive
                    if (nx > x + 2 || ny > y + 2) continue;

                    String key = nx + "," + ny;

                    if (!visited.contains(key)) {
                        visited.add(key);
                        queue.offer(new int[]{nx, ny});
                    }
                }
            }

            steps++;
        }

        return -1;
    }

    /* ============================================================
     * 🔵 APPROACH 2: BIDIRECTIONAL BFS
     * ============================================================
     *
     * Idea:
     * -----
     * Start BFS from:
     *   → source (0,0)
     *   → target (x,y)
     *
     * Stop when both meet
     *
     * Why Faster?
     * ----------
     * Instead of exploring O(N²), we explore O(N)
     *
     * Time:  O(smaller search space)
     * Space: O(x * y)
     *
     * ============================================================
     */
    public int bidirectionalBFS(int x, int y) {

        x = Math.abs(x);
        y = Math.abs(y);

        Set<String> start = new HashSet<>();
        Set<String> end = new HashSet<>();
        Set<String> visited = new HashSet<>();

        start.add("0,0");
        end.add(x + "," + y);

        int steps = 0;

        while (!start.isEmpty()) {

            // Always expand smaller frontier
            if (start.size() > end.size()) {
                Set<String> temp = start;
                start = end;
                end = temp;
            }

            Set<String> next = new HashSet<>();

            for (String pos : start) {

                if (end.contains(pos)) return steps;

                String[] parts = pos.split(",");
                int cx = Integer.parseInt(parts[0]);
                int cy = Integer.parseInt(parts[1]);

                for (int[] d : DIRS) {
                    int nx = cx + d[0];
                    int ny = cy + d[1];

                    if (nx < -2 || ny < -2) continue;
                    if (nx > x + 2 || ny > y + 2) continue;

                    String key = nx + "," + ny;

                    if (!visited.contains(key)) {
                        visited.add(key);
                        next.add(key);
                    }
                }
            }

            start = next;
            steps++;
        }

        return -1;
    }

    /* ============================================================
     * 🟣 APPROACH 3: MATHEMATICAL SOLUTION (O(1))
     * ============================================================
     *
     * Key Insight:
     * ------------
     * Knight movement follows pattern
     *
     * Special Cases:
     * --------------
     * (1,0) → 3
     * (2,2) → 4
     *
     * Formula:
     * --------
     * d = max( (x+1)/2 , (x+y+2)/3 )
     *
     * Then adjust parity
     *
     * Time:  O(1)
     * Space: O(1)
     *
     * ============================================================
     */
    public int math(int x, int y) {

        x = Math.abs(x);
        y = Math.abs(y);

        // Ensure x >= y
        if (x < y) {
            int temp = x;
            x = y;
            y = temp;
        }

        // Special edge cases
        if (x == 1 && y == 0) return 3;
        if (x == 2 && y == 2) return 4;

        int d = Math.max((x + 1) / 2, (x + y + 2) / 3);

        // Parity correction
        if ((d % 2) != ((x + y) % 2)) {
            d++;
        }

        return d;
    }

    /* ============================================================
     * 🟡 APPROACH 4: A* SEARCH (HEURISTIC BASED)
     * ============================================================
     *
     * Idea:
     * -----
     * Use priority queue with heuristic
     *
     * f(n) = g(n) + h(n)
     *
     * g(n) = steps so far
     * h(n) = estimated distance to target
     *
     * Heuristic:
     * ----------
     * Use manhattan / max(dx, dy)
     *
     * Time: Faster than BFS in practice
     *
     * ============================================================
     */
    public int aStar(int x, int y) {

        x = Math.abs(x);
        y = Math.abs(y);

        record Node(int x, int y, int steps, int cost) {}

        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.cost));

        pq.offer(new Node(0, 0, 0, heuristic(0, 0, x, y)));

        Set<String> visited = new HashSet<>();

        while (!pq.isEmpty()) {

            Node curr = pq.poll();

            int cx = curr.x;
            int cy = curr.y;

            if (cx == x && cy == y) return curr.steps;

            String key = cx + "," + cy;
            if (visited.contains(key)) continue;
            visited.add(key);

            for (int[] d : DIRS) {
                int nx = cx + d[0];
                int ny = cy + d[1];

                if (nx < -2 || ny < -2) continue;
                if (nx > x + 2 || ny > y + 2) continue;

                int newSteps = curr.steps + 1;
                int cost = newSteps + heuristic(nx, ny, x, y);

                pq.offer(new Node(nx, ny, newSteps, cost));
            }
        }

        return -1;
    }

    // Heuristic function for A*
    private int heuristic(int x, int y, int tx, int ty) {
        int dx = Math.abs(tx - x);
        int dy = Math.abs(ty - y);

        // Simple heuristic
        return Math.max(dx, dy) / 2;
    }

    /* ============================================================
     * 🧪 TRACE EXAMPLE (VERY IMPORTANT FOR INTERVIEWS)
     * ============================================================
     *
     * Example: x = 2, y = 1
     *
     * Level 0:
     *   (0,0)
     *
     * Level 1:
     *   (2,1) ← FOUND
     *
     * Answer = 1
     *
     * ------------------------------------------------------------
     *
     * Example: x = 5, y = 5
     *
     * Level 0:
     *   (0,0)
     *
     * Level 1:
     *   8 positions
     *
     * Level 2:
     *   32 positions
     *
     * ...
     *
     * Eventually reaches (5,5)
     *
     * ============================================================
     */

    /* ============================================================
     * 🧾 FINAL NOTES
     * ============================================================
     *
     * BFS → safest for interview
     * Bidirectional BFS → optimization
     * Math → best performance (but harder to derive)
     * A* → good for large grids
     *
     * ============================================================
     */
}













































import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

/**
 * LeetCode 1197 - Minimum Knight Moves
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * We have an infinite chessboard.
 *
 * Initially, the knight is positioned at:
 *
 *      (0, 0)
 *
 * We are given a target coordinate:
 *
 *      (x, y)
 *
 * Return the minimum number of moves required for the knight to reach
 * the target.
 *
 * A knight can move in exactly EIGHT possible directions:
 *
 *       (+1, +2)       (+1, -2)
 *       (-1, +2)       (-1, -2)
 *       (+2, +1)       (+2, -1)
 *       (-2, +1)       (-2, -1)
 *
 * Equivalently:
 *
 *       (+-1, +-2)
 *       (+-2, +-1)
 *
 * The board is infinite, so there are no boundaries.
 *
 *
 * CONSTRAINTS:
 *
 *      -300 <= x <= 300
 *      -300 <= y <= 300
 *
 *
 * =====================================================================================
 * 2. EXAMPLES
 * =====================================================================================
 *
 * Example 1:
 *
 *      Input:  x = 2, y = 1
 *      Output: 1
 *
 *      Explanation:
 *
 *          (0,0) -> (2,1)
 *
 *          This is one valid knight move.
 *
 *
 * Example 2:
 *
 *      Input:  x = 5, y = 5
 *      Output: 4
 *
 *      Explanation:
 *
 *          (0,0)
 *          (2,1)
 *          (4,2)
 *          (3,4)
 *          (5,5)
 *
 *          Total = 4 moves.
 *
 *
 * Example 3:
 *
 *      Input:  x = 0, y = 0
 *      Output: 0
 *
 *      Explanation:
 *
 *          We are already at the destination.
 *
 *
 * Example 4:
 *
 *      Input:  x = 1, y = 0
 *      Output: 3
 *
 *      Explanation:
 *
 *          A knight cannot move directly to (1,0).
 *
 *          One shortest path:
 *
 *              (0,0) -> (2,1) -> (0,2) -> (1,0)
 *
 *
 * Example 5:
 *
 *      Input:  x = 2, y = 2
 *      Output: 4
 *
 *
 * =====================================================================================
 * 3. GRAPH MODELING
 * =====================================================================================
 *
 * This is a SHORTEST-PATH problem on an IMPLICIT, UNWEIGHTED GRAPH.
 *
 * VERTICES:
 *
 *      Every coordinate (x,y) is a vertex.
 *
 * EDGES:
 *
 *      There is an edge between two vertices if a knight can move
 *      from one coordinate to the other in a single move.
 *
 * GRAPH PROPERTIES:
 *
 *      1. Infinite number of vertices.
 *      2. Undirected graph.
 *      3. Every vertex has exactly 8 neighbors.
 *      4. Every edge has weight 1.
 *
 * Since every movement costs exactly one:
 *
 *      SHORTEST PATH IN AN UNWEIGHTED GRAPH = BFS
 *
 *
 * WHY IS THIS AN IMPLICIT GRAPH?
 *
 * We do not actually create an adjacency list for the entire graph.
 *
 * There are infinitely many possible coordinates.
 *
 * Instead, whenever we visit a coordinate, we generate its eight
 * neighboring coordinates dynamically.
 *
 * Example:
 *
 *      Current position = (0, 0)
 *
 *      Neighbors:
 *
 *          (1,2), (1,-2),
 *          (-1,2), (-1,-2),
 *          (2,1), (2,-1),
 *          (-2,1), (-2,-1)
 *
 * This is called an implicit graph.
 *
 * IMPORTANT:
 *
 * Unlike Snakes and Ladders, we cannot prebuild the entire graph
 * because the board is infinite.
 *
 *
 * =====================================================================================
 * 4. IMPORTANT OBSERVATION: SYMMETRY
 * =====================================================================================
 *
 * The knight's movement rules are symmetric across both axes.
 *
 * Therefore:
 *
 *      Distance(0,0 -> x,y)
 *
 * is identical to:
 *
 *      Distance(0,0 -> |x|,|y|)
 *
 * Examples:
 *
 *      (5,5)   has the same answer as (-5,5).
 *
 *      (5,5)   has the same answer as (5,-5).
 *
 *      (5,5)   has the same answer as (-5,-5).
 *
 * Therefore, we can normalize:
 *
 *      targetX = abs(x)
 *      targetY = abs(y)
 *
 * This reduces the target to the first quadrant.
 *
 * We do NOT need to restrict every intermediate coordinate to
 * the first quadrant.
 *
 * A valid shortest path may temporarily visit negative coordinates.
 *
 * We only normalize the target.
 *
 *
 * ADDITIONAL SYMMETRY:
 *
 * Swapping x and y also preserves the movement rules.
 *
 * Therefore:
 *
 *      Distance(x,y) = Distance(y,x)
 *
 * For mathematical solutions, we can also arrange:
 *
 *      x >= y >= 0
 *
 *
 * =====================================================================================
 * 5. APPROACH SUMMARY
 * =====================================================================================
 *
 * Let:
 *
 *      D = Minimum number of knight moves to the target.
 *
 *      M = max(abs(x), abs(y)).
 *
 * Since every move changes each coordinate by at most 2, every
 * coordinate explored within D moves lies in:
 *
 *      [-2D, 2D]
 *
 * Therefore, the number of distinct coordinates explored before
 * reaching the target is bounded by:
 *
 *      O(D^2)
 *
 * Each coordinate has only eight neighbors.
 *
 *
 * +------+--------------------------------+--------------------------+------------------+
 * | #    | Approach                       | Time Complexity          | Space Complexity |
 * +------+--------------------------------+--------------------------+------------------+
 * | 1    | DFS - Brute Force               | O(8^D), upper bound       | O(D)             |
 * | 2    | Iterative Deepening DFS         | O(8^D), upper bound       | O(D)             |
 * | 3    | BFS - Without Symmetry          | O(D^2)                   | O(D^2)           |
 * | 4    | BFS - With Symmetry             | O(D^2)                   | O(D^2)           |
 * | 5    | BFS - Distance Map              | O(D^2)                   | O(D^2)           |
 * | 6    | Bidirectional BFS               | O(D^2)                   | O(D^2)           |
 * | 7    | Dijkstra                        | O(D^2 log D)             | O(D^2)           |
 * | 8    | A* Search                       | O(D^2 log D), worst case | O(D^2)           |
 * | 9    | Mathematical Formula            | O(1)                     | O(1)             |
 * +------+--------------------------------+--------------------------+------------------+
 *
 * NOTE:
 *
 * Dijkstra and A* complexities are expressed for a lazy priority
 * queue and the finite search region explored before reaching
 * the target.
 *
 * HashSet and HashMap operations are expected O(1).
 *
 *
 * =====================================================================================
 * 6. APPROACH 1: DFS - BRUTE FORCE
 * =====================================================================================
 *
 * IDEA:
 *
 * Explore all possible paths from (0,0) to (x,y).
 *
 * For every current position:
 *
 *      1. Generate all eight possible knight moves.
 *      2. Recursively explore every valid next position.
 *      3. When the target is reached, update the minimum number
 *         of moves.
 *
 *
 * PROBLEM WITH ORDINARY DFS:
 *
 * The board is infinite.
 *
 * A simple recursive DFS without a depth limit may continue forever.
 *
 * For example:
 *
 *      (0,0) -> (1,2) -> (0,0) -> (1,2) -> ...
 *
 * We need to prevent cycles.
 *
 * Even with cycle prevention, there are infinitely many possible
 * simple paths on an infinite board.
 *
 * Therefore, a practical brute-force implementation requires
 * a DEPTH LIMIT.
 *
 * We can use Iterative Deepening DFS (IDDFS).
 *
 *
 * BRUTE FORCE COMPLEXITY:
 *
 *      Branching factor = 8.
 *      Maximum useful search depth = D.
 *
 *      Time:  O(8^D), coarse upper bound.
 *      Space: O(D) using current-path tracking.
 *
 * DFS is not the preferred solution here.
 *
 * The next implementation uses IDDFS, which is the useful
 * finite-depth version of brute-force DFS.
 *
 *
 * =====================================================================================
 * 7. APPROACH 2: ITERATIVE DEEPENING DFS (IDDFS)
 * =====================================================================================
 *
 * IDEA:
 *
 * Perform depth-limited DFS repeatedly.
 *
 *      First search:  Maximum depth = lower bound
 *      Second search: Maximum depth = lower bound + 1
 *      Third search:  Maximum depth = lower bound + 2
 *      ...
 *
 * The first depth limit that reaches the target is the shortest
 * possible number of moves.
 *
 *
 * WHY DOES THIS WORK?
 *
 * Every move has the same cost.
 *
 * We explore solutions in increasing path length.
 *
 * Consequently, the first successful depth limit is optimal.
 *
 *
 * IMPORTANT: LOWER-BOUND PRUNING
 *
 * We can calculate a lower bound for the remaining knight moves.
 *
 * This helps IDDFS avoid exploring paths that cannot reach the
 * destination within the remaining depth.
 *
 * We derive this lower bound in the A* section below.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(8^D), coarse upper bound.
 *
 * SPACE COMPLEXITY:
 *
 *      O(D)
 *
 * This approach is memory-efficient but can be very slow.
 *
 *
 * =====================================================================================
 * 8. APPROACH 3: BFS WITHOUT SYMMETRY
 * =====================================================================================
 *
 * IDEA:
 *
 * Start at (0,0) and explore all reachable coordinates level by level.
 *
 *      Level 0: (0,0)
 *
 *      Level 1: All positions reachable in one knight move.
 *
 *      Level 2: All positions reachable in two knight moves.
 *
 *      Level 3: All positions reachable in three knight moves.
 *
 * When the destination is reached for the first time, we have
 * found the minimum number of moves.
 *
 *
 * DATA STRUCTURES:
 *
 *      Queue<Position>
 *
 *      Set<Position> visited
 *
 * WHY A VISITED SET?
 *
 * Different paths may reach the same coordinate.
 *
 * For example:
 *
 *      Path A: (0,0) -> (2,1) -> (4,2)
 *
 *      Path B: (0,0) -> (1,2) -> (3,3) -> (4,2)
 *
 * Once we discover a coordinate using BFS, its shortest distance
 * is already known.
 *
 * We should not enqueue it again.
 *
 * IMPORTANT:
 *
 * Mark visited WHEN ENQUEUING, not when dequeuing.
 *
 * This guarantees that each coordinate enters the queue at most once.
 *
 *
 * WHY DOES BFS WORK ON AN INFINITE BOARD?
 *
 * This is a common question.
 *
 * Although the board is infinite, the destination is reachable
 * in a finite number D of moves.
 *
 * BFS processes all levels before D.
 *
 * Each level contains only finitely many reachable coordinates.
 *
 * In fact, after at most D moves, both coordinates are bounded
 * by 2D in absolute value.
 *
 * Therefore, only finitely many coordinates can be explored
 * before the destination is reached.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(D^2) expected.
 *
 * SPACE COMPLEXITY:
 *
 *      O(D^2)
 *
 *
 * =====================================================================================
 * 9. APPROACH 4: BFS WITH SYMMETRY
 * =====================================================================================
 *
 * This is an improvement over the previous implementation.
 *
 * Instead of searching towards:
 *
 *      (x,y)
 *
 * We search towards:
 *
 *      (abs(x), abs(y))
 *
 * WHY?
 *
 * The knight movement graph is symmetric with respect to horizontal
 * and vertical reflections.
 *
 * All four target quadrants have identical shortest distances.
 *
 * We only normalize the TARGET.
 *
 * IMPORTANT:
 *
 * Do not force every generated position to have non-negative
 * coordinates.
 *
 * For example, reaching (1,0) optimally may require:
 *
 *      (0,0) -> (2,1) -> (0,2) -> (1,0)
 *
 * All intermediate positions happen to be non-negative here,
 * but other optimal routes may temporarily use negative coordinates.
 *
 * The safe approach is:
 *
 *      Normalize target.
 *      Search the full infinite coordinate graph.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(D^2) expected.
 *
 * SPACE COMPLEXITY:
 *
 *      O(D^2)
 *
 *
 * =====================================================================================
 * 10. APPROACH 5: BFS WITH A DISTANCE MAP
 * =====================================================================================
 *
 * This is another clean BFS implementation.
 *
 * Instead of maintaining a separate level counter, maintain:
 *
 *      distance[position]
 *
 * Meaning:
 *
 *      Minimum number of knight moves needed to reach this coordinate.
 *
 * Initialization:
 *
 *      distance[(0,0)] = 0
 *
 * Transition:
 *
 *      distance[nextPosition] =
 *          distance[currentPosition] + 1
 *
 * If a coordinate is already in the distance map, do not visit it again.
 *
 * The first discovered distance is optimal because BFS processes
 * vertices in increasing distance order.
 *
 * TIME:
 *
 *      O(D^2) expected.
 *
 * SPACE:
 *
 *      O(D^2).
 *
 *
 * =====================================================================================
 * 11. APPROACH 6: BIDIRECTIONAL BFS
 * =====================================================================================
 *
 * IDEA:
 *
 * Ordinary BFS:
 *
 *      START ------------------------------> DESTINATION
 *
 * Bidirectional BFS:
 *
 *      START --------------> <-------------- DESTINATION
 *
 * Search simultaneously from:
 *
 *      Source      = (0,0)
 *      Destination = (abs(x), abs(y))
 *
 * Stop when the two explored regions meet.
 *
 *
 * WHY CAN IT BE FASTER?
 *
 * Suppose the branching factor is b and the shortest path length
 * is D.
 *
 * Ordinary tree-like search:
 *
 *      O(b^D)
 *
 * Bidirectional tree-like search:
 *
 *      O(b^(D/2))
 *
 * This is an intuitive search-space comparison.
 *
 * IMPORTANT:
 *
 * In a grid graph, visited-state deduplication means our actual
 * worst-case complexity is already polynomial in D.
 *
 * Bidirectional BFS still helps reduce the explored region in
 * suitable cases.
 *
 *
 * IMPLEMENTATION:
 *
 * Maintain:
 *
 *      sourceFrontier
 *      destinationFrontier
 *
 *      distanceFromSource
 *      distanceFromDestination
 *
 * Because the knight graph is UNDIRECTED, we can search backwards
 * from the destination using the same eight movements.
 *
 *
 * WHY EXPAND THE SMALLER FRONTIER?
 *
 * At every iteration, select the frontier containing fewer positions.
 *
 * Expand the COMPLETE current BFS level.
 *
 * This attempts to reduce the total number of explored positions.
 *
 *
 * HOW TO CALCULATE THE ANSWER?
 *
 * Suppose the searches meet at:
 *
 *      (a,b)
 *
 * And:
 *
 *      distanceFromSource[(a,b)] = 3
 *
 *      distanceFromDestination[(a,b)] = 2
 *
 * Then:
 *
 *      Answer = 3 + 2 = 5
 *
 * IMPORTANT:
 *
 * No subtraction is necessary.
 *
 * We count EDGES / knight moves, not visited vertices.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(D^2) worst case.
 *
 * SPACE COMPLEXITY:
 *
 *      O(D^2)
 *
 *
 * =====================================================================================
 * 12. APPROACH 7: DIJKSTRA
 * =====================================================================================
 *
 * Dijkstra finds shortest paths in graphs with non-negative weights.
 *
 * For this problem:
 *
 *      Every knight move costs exactly 1.
 *
 * Maintain:
 *
 *      bestDistance[position]
 *
 * Use:
 *
 *      PriorityQueue<SearchState>
 *
 * Always process the position with the smallest distance first.
 *
 *
 * RELAXATION:
 *
 *      candidateDistance = currentDistance + 1
 *
 * If:
 *
 *      candidateDistance < bestDistance[nextPosition]
 *
 * Update the distance and insert the new state into the priority queue.
 *
 *
 * WHY IS THIS NOT BETTER THAN BFS?
 *
 * All edges have equal weights.
 *
 * BFS already processes vertices in nondecreasing shortest distance.
 *
 * Dijkstra adds priority-queue overhead unnecessarily.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(D^2 log D) worst case.
 *
 * SPACE COMPLEXITY:
 *
 *      O(D^2)
 *
 * USE DIJKSTRA WHEN:
 *
 *      Movement costs become different but remain non-negative.
 *
 *
 * =====================================================================================
 * 13. APPROACH 8: A* SEARCH
 * =====================================================================================
 *
 * A* is a goal-directed shortest-path algorithm.
 *
 * It combines:
 *
 *      1. Actual cost from source.
 *      2. Estimated remaining cost to destination.
 *
 *
 * A* FORMULA:
 *
 *      f(n) = g(n) + h(n)
 *
 * Where:
 *
 *      g(n):
 *          Actual number of moves from (0,0) to current position.
 *
 *      h(n):
 *          Estimated minimum number of remaining moves.
 *
 *      f(n):
 *          Estimated total number of moves through the current position.
 *
 *
 * MOST IMPORTANT PART:
 *
 * We need a useful HEURISTIC.
 *
 * It must never overestimate the actual remaining cost.
 *
 * Otherwise, A* may lose its shortest-path guarantee.
 *
 *
 * =====================================================================================
 * 14. DERIVING THE A* HEURISTIC
 * =====================================================================================
 *
 * Suppose the current position is:
 *
 *      (currentX, currentY)
 *
 * The target is:
 *
 *      (targetX, targetY)
 *
 * Define:
 *
 *      dx = abs(targetX - currentX)
 *
 *      dy = abs(targetY - currentY)
 *
 *
 * LOWER BOUND 1: X-COORDINATE
 * ---------------------------
 *
 * In one knight move, the x-coordinate changes by at most 2.
 *
 * Therefore, to cover an x-distance of dx:
 *
 *      Minimum moves >= ceil(dx / 2)
 *
 * Integer implementation:
 *
 *      (dx + 1) / 2
 *
 *
 * LOWER BOUND 2: Y-COORDINATE
 * ---------------------------
 *
 * Similarly, the y-coordinate changes by at most 2.
 *
 * Therefore:
 *
 *      Minimum moves >= ceil(dy / 2)
 *
 * Integer implementation:
 *
 *      (dy + 1) / 2
 *
 *
 * LOWER BOUND 3: MANHATTAN DISTANCE
 * --------------------------------
 *
 * In every knight move:
 *
 *      One coordinate changes by 2.
 *      The other coordinate changes by 1.
 *
 * Therefore, the maximum total Manhattan-distance reduction
 * in a single move is:
 *
 *      2 + 1 = 3
 *
 * Manhattan distance:
 *
 *      dx + dy
 *
 * So:
 *
 *      Minimum moves >= ceil((dx + dy) / 3)
 *
 * Integer implementation:
 *
 *      (dx + dy + 2) / 3
 *
 *
 * COMBINE ALL THREE LOWER BOUNDS:
 *
 *      h(n) = max(
 *
 *          ceil(dx / 2),
 *
 *          ceil(dy / 2),
 *
 *          ceil((dx + dy) / 3)
 *
 *      )
 *
 *
 * FINAL HEURISTIC:
 *
 *      h(n) = max(
 *
 *          (dx + 1) / 2,
 *
 *          (dy + 1) / 2,
 *
 *          (dx + dy + 2) / 3
 *
 *      )
 *
 *
 * WHY IS THIS ADMISSIBLE?
 *
 * Each component represents a necessary lower bound.
 *
 * The actual number of moves cannot be smaller than any of them.
 *
 * Taking their maximum is therefore still a lower bound.
 *
 * WHY IS IT CONSISTENT?
 *
 * In a single knight move:
 *
 *      dx changes by at most 2.
 *      dy changes by at most 2.
 *      dx + dy changes by at most 3.
 *
 * Each individual lower-bound function can therefore change
 * by at most one per move.
 *
 * The maximum of these consistent lower bounds is also consistent.
 *
 * Therefore, this heuristic supports optimal A* graph search.
 *
 *
 * EXAMPLE:
 *
 *      Target = (10, 6)
 *
 *      Current = (2, 3)
 *
 *      dx = 8
 *      dy = 3
 *
 *      X lower bound:
 *
 *          ceil(8 / 2) = 4
 *
 *      Y lower bound:
 *
 *          ceil(3 / 2) = 2
 *
 *      Manhattan lower bound:
 *
 *          ceil(11 / 3) = 4
 *
 *      h = max(4, 2, 4) = 4
 *
 * At least four more moves are required.
 *
 *
 * A* COMPLEXITY:
 *
 *      Time:  O(D^2 log D) worst case.
 *      Space: O(D^2)
 *
 * In practice, A* may explore fewer positions than ordinary BFS
 * because it prioritizes promising directions.
 *
 * It is not guaranteed to be faster for every target.
 *
 *
 * =====================================================================================
 * 15. APPROACH 9: MATHEMATICAL O(1) SOLUTION
 * =====================================================================================
 *
 * This is an advanced alternative.
 *
 * It avoids BFS, DFS, queues, maps and priority queues entirely.
 *
 * We can calculate the minimum knight moves directly.
 *
 *
 * STEP 1: NORMALIZE THE TARGET
 *
 *      x = abs(x)
 *      y = abs(y)
 *
 * Because of symmetry, we can also swap the coordinates so:
 *
 *      x >= y >= 0
 *
 *
 * STEP 2: DERIVE LOWER BOUNDS
 *
 * Every knight move changes:
 *
 *      X-coordinate by at most 2.
 *      Manhattan distance by at most 3.
 *
 * Therefore:
 *
 *      moves >= ceil(x / 2)
 *
 *      moves >= ceil((x + y) / 3)
 *
 * Combine:
 *
 *      moves = max(
 *
 *          ceil(x / 2),
 *
 *          ceil((x + y) / 3)
 *
 *      )
 *
 * Integer implementation:
 *
 *      moves = max(
 *
 *          (x + 1) / 2,
 *
 *          (x + y + 2) / 3
 *
 *      )
 *
 *
 * STEP 3: PARITY CONSTRAINT
 *
 * Every knight move changes:
 *
 *      x + y
 *
 * by an ODD amount.
 *
 * Why?
 *
 * Possible changes are:
 *
 *      +1, -1, +3, -3
 *
 * All are odd.
 *
 * Therefore, every knight move flips the parity of x+y.
 *
 * Starting at:
 *
 *      (0,0)
 *
 * The starting parity is even.
 *
 * After k moves:
 *
 *      Parity of x+y = k % 2
 *
 * Consequently:
 *
 *      moves % 2 == (x + y) % 2
 *
 *
 * If the lower-bound answer has incorrect parity, increase it by 1.
 *
 *      if ((moves + x + y) % 2 != 0) {
 *          moves++;
 *      }
 *
 *
 * STEP 4: TWO EXCEPTIONAL POSITIONS
 *
 * There are two special cases where the lower-bound + parity
 * calculation is insufficient.
 *
 * CASE 1: (1,0)
 *
 *      The lower-bound calculation gives 1.
 *
 *      But a knight cannot move directly to (1,0).
 *
 *      Actual answer = 3.
 *
 *
 * CASE 2: (2,2)
 *
 *      The lower-bound calculation gives 2.
 *
 *      But no two-move knight path reaches (2,2).
 *
 *      Actual answer = 4.
 *
 *
 * FINAL FORMULA:
 *
 *      1. x = abs(x)
 *      2. y = abs(y)
 *      3. Swap to ensure x >= y.
 *      4. Handle (1,0) and (2,2).
 *      5. Calculate lower bound.
 *      6. Correct parity.
 *
 *
 * TIME COMPLEXITY:
 *
 *      O(1)
 *
 * SPACE COMPLEXITY:
 *
 *      O(1)
 *
 * IMPORTANT:
 *
 * The formula is a useful advanced mathematical characterization.
 *
 * However, BFS is usually the better first interview explanation
 * because the correctness follows directly from the unweighted
 * shortest-path property.
 *
 *
 * =====================================================================================
 * 16. IMPLEMENTATIONS
 * =====================================================================================
 */
public class Solution {

    /**
     * Immutable coordinate representation.
     *
     * Java record provides:
     *
     *      - Immutable fields.
     *      - Generated constructor.
     *      - Generated accessors.
     *      - equals().
     *      - hashCode().
     *
     * This makes Position suitable as a HashSet/HashMap key.
     *
     * We use long instead of int internally to avoid coordinate
     * overflow when taking absolute values of extreme int inputs.
     */
    private record Position(long x, long y) {
    }

    /**
     * Priority queue entry for Dijkstra.
     *
     * movesUsed:
     *      Actual number of knight moves from the source.
     */
    private record DijkstraState(
            Position position,
            int movesUsed
    ) {
    }

    /**
     * Priority queue entry for A*.
     *
     * movesUsed:
     *      Actual cost g(n).
     *
     * estimatedTotalMoves:
     *      f(n) = g(n) + h(n).
     */
    private record AStarState(
            Position position,
            int movesUsed,
            int estimatedTotalMoves
    ) {
    }


    /**
     * All eight possible knight moves.
     *
     * Each pair is:
     *
     *      {xOffset, yOffset}
     *
     * Exactly one coordinate changes by 2 and the other by 1.
     */
    private static final int[][] KNIGHT_MOVES = {

            { 1,  2},
            { 1, -2},

            {-1,  2},
            {-1, -2},

            { 2,  1},
            { 2, -1},

            {-2,  1},
            {-2, -1}
    };


    // =================================================================================
    // COMMON HELPER METHODS
    // =================================================================================

    /**
     * Normalize the destination using symmetry.
     *
     * For example:
     *
     *      (-5, 3) -> (5, 3)
     *      (5, -3) -> (5, 3)
     *      (-5,-3) -> (5, 3)
     *
     * Because the knight's movement is symmetric across both axes,
     * these destinations have the same shortest distance.
     *
     * Time:  O(1)
     * Space: O(1)
     */
    private Position normalizeTarget(int x, int y) {

        return new Position(
                Math.abs((long) x),
                Math.abs((long) y)
        );
    }


    /**
     * Returns the next position for a particular knight movement.
     *
     * This helper is used by graph-search algorithms.
     */
    private Position moveKnight(
            Position current,
            int[] direction
    ) {

        long nextX = current.x() + direction[0];

        long nextY = current.y() + direction[1];

        return new Position(nextX, nextY);
    }


    /**
     * Generates all eight neighbors of a position.
     *
     * Used by the recursive DFS implementation.
     *
     * The BFS and priority-queue implementations use direct loops
     * instead to avoid allocating a list at every visited position.
     */
    private Position[] getKnightNeighbors(Position current) {

        Position[] neighbors = new Position[8];

        for (int index = 0; index < KNIGHT_MOVES.length; index++) {

            neighbors[index] = moveKnight(
                    current,
                    KNIGHT_MOVES[index]
            );
        }

        return neighbors;
    }


    // =================================================================================
    // COMMON HELPER: ADMISSIBLE LOWER BOUND
    // =================================================================================

    /**
     * Calculates a lower bound on the minimum number of knight moves
     * needed to travel from current position to target.
     *
     * This is NOT always the exact answer.
     *
     * It is guaranteed not to overestimate the actual answer.
     *
     * Used by:
     *
     *      1. Iterative Deepening DFS for pruning.
     *      2. A* as its heuristic.
     *
     *
     * DERIVATION:
     *
     * Let:
     *
     *      dx = absolute horizontal distance.
     *      dy = absolute vertical distance.
     *
     * Bound 1:
     *
     *      At most 2 horizontal units per move.
     *
     *      Minimum moves >= ceil(dx / 2)
     *
     * Bound 2:
     *
     *      At most 2 vertical units per move.
     *
     *      Minimum moves >= ceil(dy / 2)
     *
     * Bound 3:
     *
     *      At most 3 units of Manhattan distance per move.
     *
     *      Minimum moves >= ceil((dx + dy) / 3)
     *
     *
     * FINAL:
     *
     *      max(
     *          ceil(dx / 2),
     *          ceil(dy / 2),
     *          ceil((dx + dy) / 3)
     *      )
     *
     *
     * Integer ceiling division:
     *
     *      ceil(a / b) = (a + b - 1) / b
     *
     * Time:  O(1)
     * Space: O(1)
     */
    private int knightMoveLowerBound(
            Position current,
            Position target
    ) {

        long dx = Math.abs(target.x() - current.x());

        long dy = Math.abs(target.y() - current.y());

        /*
         * Lower bound due to horizontal displacement.
         */
        long horizontalLowerBound = (dx + 1) / 2;

        /*
         * Lower bound due to vertical displacement.
         */
        long verticalLowerBound = (dy + 1) / 2;

        /*
         * Lower bound due to Manhattan displacement.
         */
        long manhattanLowerBound = (dx + dy + 2) / 3;

        return (int) Math.max(
                horizontalLowerBound,
                Math.max(
                        verticalLowerBound,
                        manhattanLowerBound
                )
        );
    }


    // =================================================================================
    // APPROACH 1 & 2: DFS / ITERATIVE DEEPENING DFS
    // =================================================================================

    /**
     * Iterative Deepening DFS.
     *
     * This is the practical depth-limited DFS version for this problem.
     *
     *
     * IDEA:
     *
     * Search using increasing depth limits.
     *
     *      Limit = lower bound
     *      Limit = lower bound + 1
     *      Limit = lower bound + 2
     *      ...
     *
     * The first successful limit is the shortest path length.
     *
     *
     * WHY DO WE NEED currentPath?
     *
     * The knight can move back and forth.
     *
     * Without tracking the current recursion path, DFS may enter cycles.
     *
     * We use a HashSet of positions currently in the recursion path.
     *
     * When entering a position:
     *
     *      currentPath.add(nextPosition)
     *
     * After returning:
     *
     *      currentPath.remove(nextPosition)
     *
     * This is BACKTRACKING.
     *
     *
     * WHY NOT USE A GLOBAL VISITED SET?
     *
     * Because the same position may be reached at different depths.
     *
     * Example:
     *
     *      Path A reaches (4,2) using 8 moves.
     *
     *      Path B reaches (4,2) using 3 moves.
     *
     * A permanent visited marker created by Path A could prevent
     * Path B from exploring the position.
     *
     * Therefore, for this brute-force implementation, we only
     * prevent revisiting positions on the CURRENT path.
     *
     *
     * PRUNING:
     *
     * Suppose:
     *
     *      Remaining allowed moves = 3
     *
     *      Lower bound to destination = 5
     *
     * We cannot reach the destination within the remaining depth.
     *
     * Stop exploring this branch.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(8^D) coarse upper bound.
     *
     * SPACE COMPLEXITY:
     *
     *      Recursion stack: O(D)
     *      Current path:   O(D)
     *
     *      Total: O(D)
     *
     *
     * WHEN TO USE:
     *
     *      Educational brute-force exploration.
     *
     *      Not recommended for the final interview solution because
     *      BFS is significantly more efficient.
     */
    public int minKnightMovesIterativeDeepeningDfs(int x, int y) {

        Position start = new Position(0, 0);

        Position target = normalizeTarget(x, y);

        /*
         * Already at the destination.
         */
        if (start.equals(target)) {
            return 0;
        }

        /*
         * A knight needs at least this many moves.
         *
         * Starting from the lower bound avoids unnecessary
         * depth-limited searches.
         */
        int minimumDepth = knightMoveLowerBound(start, target);

        /*
         * The loop eventually succeeds because every coordinate
         * on the infinite chessboard is reachable by a knight.
         *
         * There is no fixed board boundary or arbitrary maximum depth.
         */
        for (int depthLimit = minimumDepth; ; depthLimit++) {

            Set<Position> currentPath = new HashSet<>();

            currentPath.add(start);

            boolean found = depthLimitedDfs(
                    start,
                    target,
                    depthLimit,
                    currentPath
            );

            if (found) {
                return depthLimit;
            }
        }
    }


    /**
     * DFS constrained by remaining moves.
     *
     * Returns true if the target can be reached using at most
     * the specified remaining number of moves.
     */
    private boolean depthLimitedDfs(
            Position current,
            Position target,
            int remainingMoves,
            Set<Position> currentPath
    ) {

        /*
         * BASE CASE:
         *
         * Destination reached.
         */
        if (current.equals(target)) {
            return true;
        }

        /*
         * No moves remain.
         *
         * We already checked whether current is the destination.
         */
        if (remainingMoves == 0) {
            return false;
        }

        /*
         * HEURISTIC PRUNING:
         *
         * Even the theoretical minimum required moves exceed
         * the remaining allowed moves.
         *
         * This branch cannot succeed.
         */
        if (knightMoveLowerBound(current, target) > remainingMoves) {
            return false;
        }

        /*
         * Try all eight knight movements.
         */
        for (Position next : getKnightNeighbors(current)) {

            /*
             * Avoid cycles within the current path.
             */
            if (currentPath.contains(next)) {
                continue;
            }

            /*
             * Mark this position before recursion.
             */
            currentPath.add(next);

            boolean found = depthLimitedDfs(
                    next,
                    target,
                    remainingMoves - 1,
                    currentPath
            );

            /*
             * Backtrack.
             *
             * Remove this position so that other independent
             * paths may explore it.
             */
            currentPath.remove(next);

            if (found) {
                return true;
            }
        }

        return false;
    }


    // =================================================================================
    // APPROACH 3 & 4: BFS WITH LEVEL ORDER + SYMMETRY
    // =================================================================================

    /**
     * BFS using level-order traversal and target symmetry.
     *
     * THIS IS THE RECOMMENDED GRAPH-BASED INTERVIEW SOLUTION.
     *
     *
     * WHY BFS?
     *
     * The graph is unweighted.
     *
     * Every edge represents exactly one knight move.
     *
     * BFS explores all positions reachable with:
     *
     *      0 moves.
     *      1 move.
     *      2 moves.
     *      3 moves.
     *      ...
     *
     * The first time we remove the target from the queue,
     * we have found the shortest path.
     *
     *
     * IMPLEMENTATION:
     *
     *      Queue<Position>
     *      Set<Position> visited
     *
     * We use Java records for Position.
     *
     * Record-generated equals() and hashCode() make Position
     * convenient for HashSet.
     *
     *
     * WHY DO WE PROCESS LEVEL BY LEVEL?
     *
     * Every position in the current queue level has the same
     * shortest distance from the origin.
     *
     * Initially:
     *
     *      moves = 0
     *
     * After processing a complete level:
     *
     *      moves++
     *
     *
     * WHY queue.size()?
     *
     *      int currentLevelSize = queue.size();
     *
     * This captures the number of positions in the current level.
     *
     * While processing them, new positions are inserted.
     *
     * Those new positions belong to the NEXT level.
     *
     * Capturing queue size prevents processing those new positions
     * prematurely.
     *
     *
     * WHY MARK VISITED DURING ENQUEUE?
     *
     * Multiple positions can generate the same neighboring coordinate.
     *
     * If we mark only during dequeue, the queue may contain duplicates.
     *
     * Therefore:
     *
     *      visited.add(next)
     *
     * happens before:
     *
     *      queue.offer(next)
     *
     *
     * SYMMETRY:
     *
     * We normalize the target:
     *
     *      (x,y) -> (abs(x),abs(y))
     *
     * We do not artificially constrain intermediate positions.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(D^2) expected.
     *
     * SPACE COMPLEXITY:
     *
     *      O(D^2)
     *
     *
     * NOTE:
     *
     * Although the chessboard is infinite, BFS terminates because
     * every target coordinate is reachable in a finite number
     * of knight moves.
     */
    public int minKnightMovesBfsLevelOrder(int x, int y) {

        Position start = new Position(0, 0);

        /*
         * Normalize only the target.
         */
        Position target = normalizeTarget(x, y);

        /*
         * BASE CASE:
         *
         * Already at the destination.
         */
        if (start.equals(target)) {
            return 0;
        }

        Queue<Position> queue = new ArrayDeque<>();

        Set<Position> visited = new HashSet<>();

        /*
         * Initialize BFS.
         */
        queue.offer(start);

        visited.add(start);

        /*
         * Starting position requires zero moves.
         */
        int moves = 0;

        while (!queue.isEmpty()) {

            /*
             * Capture current BFS level size.
             *
             * Do not use queue.size() directly in the for-loop condition,
             * because newly enqueued positions belong to the next level.
             */
            int currentLevelSize = queue.size();

            /*
             * Process every position reachable using exactly
             * 'moves' knight moves.
             */
            for (int index = 0; index < currentLevelSize; index++) {

                Position current = queue.poll();

                /*
                 * DESTINATION CHECK:
                 *
                 * Every position at this level requires exactly
                 * 'moves' moves to reach from the starting position.
                 */
                if (current.equals(target)) {
                    return moves;
                }

                /*
                 * Generate all eight possible knight movements.
                 */
                for (int[] direction : KNIGHT_MOVES) {

                    Position next = moveKnight(
                            current,
                            direction
                    );

                    /*
                     * Skip positions already discovered.
                     */
                    if (!visited.add(next)) {
                        continue;
                    }

                    /*
                     * Marked visited successfully.
                     *
                     * Add to the next BFS level.
                     */
                    queue.offer(next);
                }
            }

            /*
             * Finished one complete BFS level.
             *
             * All newly enqueued positions require one additional
             * knight move.
             */
            moves++;
        }

        /*
         * Defensive fallback.
         *
         * The infinite knight graph is connected, so a valid integer
         * target is always reachable.
         */
        return -1;
    }


    // =================================================================================
    // APPROACH 5: BFS WITH DISTANCE MAP
    // =================================================================================

    /**
     * BFS with explicit distance tracking.
     *
     * DIFFERENCE FROM LEVEL-ORDER BFS:
     *
     * Level-order BFS:
     *
     *      Maintains one global moves variable.
     *
     * Distance-map BFS:
     *
     *      Maintains the shortest distance for every discovered position.
     *
     *
     * DATA STRUCTURES:
     *
     *      Queue<Position>
     *
     *      Map<Position, Integer> distance
     *
     *
     * INITIALIZATION:
     *
     *      distance[(0,0)] = 0
     *
     *
     * TRANSITION:
     *
     *      candidateDistance = distance[current] + 1
     *
     *      distance[next] = candidateDistance
     *
     *
     * VISITED CHECK:
     *
     *      distance.containsKey(next)
     *
     * If already present, do not insert it again.
     *
     *
     * WHY IS THIS USEFUL?
     *
     * It is particularly useful when you need to:
     *
     *      - Reconstruct the path.
     *      - Query distances for multiple discovered positions.
     *      - Explain the shortest-distance invariant explicitly.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(D^2) expected.
     *
     * SPACE COMPLEXITY:
     *
     *      O(D^2)
     */
    public int minKnightMovesBfsWithDistance(int x, int y) {

        Position start = new Position(0, 0);

        Position target = normalizeTarget(x, y);

        if (start.equals(target)) {
            return 0;
        }

        Queue<Position> queue = new ArrayDeque<>();

        /*
         * Stores the minimum number of knight moves needed
         * to reach every discovered coordinate.
         */
        Map<Position, Integer> distance = new HashMap<>();

        queue.offer(start);

        distance.put(start, 0);

        while (!queue.isEmpty()) {

            Position current = queue.poll();

            int currentDistance = distance.get(current);

            if (current.equals(target)) {
                return currentDistance;
            }

            for (int[] direction : KNIGHT_MOVES) {

                Position next = moveKnight(
                        current,
                        direction
                );

                /*
                 * A position already in the map has already been
                 * discovered using its shortest possible distance.
                 */
                if (distance.containsKey(next)) {
                    continue;
                }

                int candidateDistance = currentDistance + 1;

                distance.put(next, candidateDistance);

                queue.offer(next);
            }
        }

        return -1;
    }


    // =================================================================================
    // OPTIONAL: BFS WITHOUT TARGET SYMMETRY
    // =================================================================================

    /**
     * Demonstrates that symmetry is an optimization, not a requirement.
     *
     * We search for the original target coordinate directly.
     *
     * This implementation is still completely correct.
     *
     * For example:
     *
     *      target = (-5, 5)
     *
     * BFS explores towards (-5,5) instead of transforming it to (5,5).
     *
     * Complexity:
     *
     *      Time:  O(D^2) expected.
     *      Space: O(D^2)
     */
    public int minKnightMovesBfsWithoutSymmetry(int x, int y) {

        Position start = new Position(0, 0);

        Position target = new Position(x, y);

        if (start.equals(target)) {
            return 0;
        }

        Queue<Position> queue = new ArrayDeque<>();

        Set<Position> visited = new HashSet<>();

        queue.offer(start);

        visited.add(start);

        int moves = 0;

        while (!queue.isEmpty()) {

            int currentLevelSize = queue.size();

            for (int index = 0; index < currentLevelSize; index++) {

                Position current = queue.poll();

                if (current.equals(target)) {
                    return moves;
                }

                for (int[] direction : KNIGHT_MOVES) {

                    Position next = moveKnight(
                            current,
                            direction
                    );

                    if (!visited.add(next)) {
                        continue;
                    }

                    queue.offer(next);
                }
            }

            moves++;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 6: BIDIRECTIONAL BFS
    // =================================================================================

    /**
     * Bidirectional BFS.
     *
     *
     * IDEA:
     *
     * Run BFS simultaneously from both endpoints.
     *
     *      Search 1: (0,0)
     *
     *      Search 2: (abs(x),abs(y))
     *
     * Stop when the two explored regions intersect.
     *
     *
     * WHY DOES THIS WORK?
     *
     * The knight graph is undirected.
     *
     * If position A can reach B in one knight move, B can also
     * reach A in one knight move.
     *
     * Therefore, we can perform BFS from the destination using
     * the same eight movements.
     *
     *
     * DATA STRUCTURES:
     *
     *      frontierFromStart
     *      frontierFromTarget
     *
     *      distanceFromStart
     *      distanceFromTarget
     *
     *
     * DISTANCE MEANING:
     *
     *      distanceFromStart[p]:
     *
     *          Minimum moves from (0,0) to p.
     *
     *      distanceFromTarget[p]:
     *
     *          Minimum moves from target to p.
     *
     *
     * EXPAND THE SMALLER FRONTIER:
     *
     * We expand one complete BFS level from whichever frontier
     * currently contains fewer coordinates.
     *
     * This is a common bidirectional BFS optimization.
     *
     *
     * MEETING CONDITION:
     *
     * Suppose:
     *
     *      distanceFromStart[p] = 4
     *      distanceFromTarget[p] = 3
     *
     * Then:
     *
     *      Minimum path length = 4 + 3 = 7
     *
     *
     * IMPORTANT IMPLEMENTATION DETAIL:
     *
     * The helper below processes the entire current level and
     * calculates the minimum meeting distance found in that level.
     *
     * We do not immediately return the first intersection encountered
     * inside the loop.
     *
     * This ensures that we consider all possible meeting points
     * generated by the current level expansion.
     *
     *
     * WHY NOT USE ONE GLOBAL MOVES VARIABLE?
     *
     * We are expanding two independent searches.
     *
     * Their depths may differ because we always select the smaller
     * frontier.
     *
     * A single shared level counter would not represent the distance
     * from either endpoint.
     *
     * Maintain separate distance maps instead.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(D^2) worst case.
     *
     * SPACE COMPLEXITY:
     *
     *      O(D^2)
     */
    public int minKnightMovesBidirectionalBfs(int x, int y) {

        Position start = new Position(0, 0);

        Position target = normalizeTarget(x, y);

        if (start.equals(target)) {
            return 0;
        }

        /*
         * Frontiers containing the current BFS levels.
         *
         * HashSet avoids duplicate positions within a level.
         */
        Set<Position> startFrontier = new HashSet<>();

        Set<Position> targetFrontier = new HashSet<>();

        /*
         * Independent distance maps for both searches.
         */
        Map<Position, Integer> distanceFromStart = new HashMap<>();

        Map<Position, Integer> distanceFromTarget = new HashMap<>();

        /*
         * Initialize source search.
         */
        startFrontier.add(start);

        distanceFromStart.put(start, 0);

        /*
         * Initialize destination search.
         */
        targetFrontier.add(target);

        distanceFromTarget.put(target, 0);

        while (!startFrontier.isEmpty()
                && !targetFrontier.isEmpty()) {

            int shortestMeetingDistance;

            /*
             * Expand one entire level from the smaller frontier.
             */
            if (startFrontier.size() <= targetFrontier.size()) {

                shortestMeetingDistance =
                        expandBidirectionalBfsLevel(
                                startFrontier,
                                distanceFromStart,
                                distanceFromTarget
                        );

            } else {

                shortestMeetingDistance =
                        expandBidirectionalBfsLevel(
                                targetFrontier,
                                distanceFromTarget,
                                distanceFromStart
                        );
            }

            if (shortestMeetingDistance != -1) {
                return shortestMeetingDistance;
            }
        }

        /*
         * All integer coordinates are reachable on an infinite board.
         *
         * This is a defensive fallback.
         */
        return -1;
    }


    /**
     * Expands one COMPLETE BFS level from one side.
     *
     * currentFrontier:
     *      The current search frontier being expanded.
     *
     * ownDistance:
     *      Distances from this search's starting point.
     *
     * otherDistance:
     *      Distances discovered from the opposite search.
     *
     * Returns:
     *
     *      Minimum combined distance among all meeting points found
     *      during this level.
     *
     *      -1 if the searches do not meet during this level.
     */
    private int expandBidirectionalBfsLevel(
            Set<Position> currentFrontier,
            Map<Position, Integer> ownDistance,
            Map<Position, Integer> otherDistance
    ) {

        /*
         * New frontier for the next BFS level.
         */
        Set<Position> nextFrontier = new HashSet<>();

        int bestMeetingDistance = Integer.MAX_VALUE;

        /*
         * Process the entire current level.
         */
        for (Position current : currentFrontier) {

            int nextDistance = ownDistance.get(current) + 1;

            /*
             * Explore every knight movement.
             */
            for (int[] direction : KNIGHT_MOVES) {

                Position next = moveKnight(
                        current,
                        direction
                );

                /*
                 * Has this side already reached the next position?
                 *
                 * If not, discover it.
                 */
                if (!ownDistance.containsKey(next)) {

                    ownDistance.put(
                            next,
                            nextDistance
                    );

                    nextFrontier.add(next);
                }

                /*
                 * Check whether the opposite search has discovered
                 * the same position.
                 */
                Integer oppositeDistance = otherDistance.get(next);

                if (oppositeDistance != null) {

                    /*
                     * Distances count knight moves / graph edges.
                     *
                     * No subtraction is required.
                     */
                    int candidateMeetingDistance =
                            ownDistance.get(next) + oppositeDistance;

                    bestMeetingDistance = Math.min(
                            bestMeetingDistance,
                            candidateMeetingDistance
                    );
                }
            }
        }

        /*
         * Replace the old frontier with the newly discovered level.
         */
        currentFrontier.clear();

        currentFrontier.addAll(nextFrontier);

        return bestMeetingDistance == Integer.MAX_VALUE
                ? -1
                : bestMeetingDistance;
    }


    // =================================================================================
    // APPROACH 7: DIJKSTRA
    // =================================================================================

    /**
     * Dijkstra's shortest-path algorithm.
     *
     *
     * IDEA:
     *
     * Use a min-heap ordered by the minimum known number of knight moves.
     *
     * Maintain:
     *
     *      Map<Position, Integer> bestDistance
     *
     *      PriorityQueue<DijkstraState>
     *
     *
     * INITIALIZATION:
     *
     *      bestDistance[(0,0)] = 0
     *
     *
     * RELAXATION:
     *
     *      candidateDistance = currentDistance + 1
     *
     * If candidateDistance is smaller than the previously known
     * distance, update the map and insert a new heap entry.
     *
     *
     * STALE ENTRY HANDLING:
     *
     * A position may have multiple entries in the priority queue.
     *
     * When extracting:
     *
     *      if (current.movesUsed() != bestDistance.get(current.position()))
     *
     * skip the outdated entry.
     *
     *
     * WHY IS DIJKSTRA CORRECT?
     *
     * Every edge has a non-negative weight.
     *
     * Once the destination is removed from the min-heap with
     * its current best distance, the shortest distance is finalized.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(D^2 log D) worst case.
     *
     * SPACE COMPLEXITY:
     *
     *      O(D^2)
     *
     *
     * WHY NOT USE THIS AS THE FINAL SOLUTION?
     *
     * All knight moves have equal weight.
     *
     * BFS is simpler and avoids heap operations.
     */
    public int minKnightMovesDijkstra(int x, int y) {

        Position start = new Position(0, 0);

        Position target = normalizeTarget(x, y);

        if (start.equals(target)) {
            return 0;
        }

        /*
         * Best known distance from the source to every position.
         */
        Map<Position, Integer> bestDistance = new HashMap<>();

        /*
         * Min-heap ordered by movesUsed.
         */
        Comparator<DijkstraState> comparator =
                Comparator.comparingInt(DijkstraState::movesUsed);

        PriorityQueue<DijkstraState> minHeap =
                new PriorityQueue<>(comparator);

        bestDistance.put(start, 0);

        minHeap.offer(
                new DijkstraState(start, 0)
        );

        while (!minHeap.isEmpty()) {

            DijkstraState currentState = minHeap.poll();

            Position current = currentState.position();

            int currentMoves = currentState.movesUsed();

            /*
             * Ignore outdated entries.
             */
            if (currentMoves != bestDistance.get(current)) {
                continue;
            }

            /*
             * Destination removed from the min-heap:
             *
             * Its shortest distance is finalized.
             */
            if (current.equals(target)) {
                return currentMoves;
            }

            for (int[] direction : KNIGHT_MOVES) {

                Position next = moveKnight(
                        current,
                        direction
                );

                int candidateDistance = currentMoves + 1;

                Integer previousDistance = bestDistance.get(next);

                /*
                 * Relax only when a shorter path is found.
                 */
                if (previousDistance == null
                        || candidateDistance < previousDistance) {

                    bestDistance.put(
                            next,
                            candidateDistance
                    );

                    minHeap.offer(
                            new DijkstraState(
                                    next,
                                    candidateDistance
                            )
                    );
                }
            }
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 8: A* SEARCH
    // =================================================================================

    /**
     * A* shortest-path search.
     *
     *
     * FORMULA:
     *
     *      f(n) = g(n) + h(n)
     *
     *      g(n) = Actual moves from start.
     *
     *      h(n) = Admissible lower bound on remaining moves.
     *
     *      f(n) = Estimated total path length.
     *
     *
     * HEURISTIC:
     *
     *      max(
     *          ceil(dx / 2),
     *          ceil(dy / 2),
     *          ceil((dx + dy) / 3)
     *      )
     *
     *
     * WHY DOES A* HELP?
     *
     * BFS explores uniformly in every direction.
     *
     * A* prioritizes positions that have:
     *
     *      - A small actual path length.
     *      - A small estimated remaining distance.
     *
     * Consequently, it can focus its exploration towards the target.
     *
     *
     * IMPLEMENTATION DETAILS:
     *
     *      bestDistance:
     *          Best known g(n) for every coordinate.
     *
     *      openSet:
     *          Priority queue ordered by f(n).
     *
     *      stale entry:
     *          An entry whose g(n) no longer matches bestDistance.
     *
     *
     * WHY NOT MARK A POSITION PERMANENTLY VISITED?
     *
     * We maintain the best known distance and skip stale heap entries.
     *
     * This implementation supports relaxation rather than blindly
     * rejecting every previously encountered coordinate.
     *
     *
     * OPTIMALITY:
     *
     * The heuristic is admissible and consistent.
     *
     * A* is therefore guaranteed to find the shortest path.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(D^2 log D) worst case.
     *
     * SPACE COMPLEXITY:
     *
     *      O(D^2)
     *
     *
     * INTERVIEW VALUE:
     *
     * This is a useful advanced extension after explaining BFS.
     */
    public int minKnightMovesAStar(int x, int y) {

        Position start = new Position(0, 0);

        Position target = normalizeTarget(x, y);

        if (start.equals(target)) {
            return 0;
        }

        /*
         * Best actual path length g(n) for each position.
         */
        Map<Position, Integer> bestDistance = new HashMap<>();

        /*
         * Priority ordering:
         *
         *      1. Lowest estimated total moves f(n).
         *      2. Lowest actual moves g(n) as tie-breaker.
         *
         * The tie-breaker is optional.
         */
        Comparator<AStarState> comparator =
                Comparator.comparingInt(
                                AStarState::estimatedTotalMoves
                        )
                        .thenComparingInt(
                                AStarState::movesUsed
                        );

        PriorityQueue<AStarState> openSet =
                new PriorityQueue<>(comparator);

        int startMoves = 0;

        int startHeuristic =
                knightMoveLowerBound(start, target);

        int startEstimatedTotal =
                startMoves + startHeuristic;

        bestDistance.put(start, startMoves);

        openSet.offer(
                new AStarState(
                        start,
                        startMoves,
                        startEstimatedTotal
                )
        );

        while (!openSet.isEmpty()) {

            AStarState currentState = openSet.poll();

            Position current = currentState.position();

            int currentMoves = currentState.movesUsed();

            /*
             * Skip stale entries.
             *
             * A better path to this position may have been found
             * after the current state was inserted.
             */
            if (currentMoves != bestDistance.get(current)) {
                continue;
            }

            /*
             * Destination is removed from the priority queue.
             *
             * With our consistent heuristic, its distance is optimal.
             */
            if (current.equals(target)) {
                return currentMoves;
            }

            /*
             * Explore the eight possible knight movements.
             */
            for (int[] direction : KNIGHT_MOVES) {

                Position next = moveKnight(
                        current,
                        direction
                );

                /*
                 * Actual cost:
                 *
                 * One additional knight move.
                 */
                int candidateMoves = currentMoves + 1;

                Integer previousBest = bestDistance.get(next);

                /*
                 * We only insert a state when it improves g(n).
                 */
                if (previousBest != null
                        && candidateMoves >= previousBest) {

                    continue;
                }

                /*
                 * Record the new best actual cost.
                 */
                bestDistance.put(
                        next,
                        candidateMoves
                );

                /*
                 * Estimate the remaining moves.
                 *
                 * The heuristic is a lower bound, not an exact distance.
                 */
                int estimatedRemainingMoves =
                        knightMoveLowerBound(next, target);

                /*
                 * A*:
                 *
                 *      f(n) = g(n) + h(n)
                 */
                int estimatedTotalMoves =
                        candidateMoves + estimatedRemainingMoves;

                openSet.offer(
                        new AStarState(
                                next,
                                candidateMoves,
                                estimatedTotalMoves
                        )
                );
            }
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 9: MATHEMATICAL O(1) SOLUTION
    // =================================================================================

    /**
     * Mathematical solution without graph traversal.
     *
     * This is the most efficient solution in terms of asymptotic
     * time and space complexity.
     *
     *
     * STEP 1: ABSOLUTE COORDINATES
     *
     * Knight movement is symmetric.
     *
     * Convert:
     *
     *      x = abs(x)
     *      y = abs(y)
     *
     *
     * STEP 2: SWAP COORDINATES
     *
     * Because the knight movement is symmetric under coordinate swapping,
     * ensure:
     *
     *      x >= y
     *
     *
     * STEP 3: HANDLE ALREADY REACHED
     *
     *      (0,0) -> 0 moves.
     *
     *
     * STEP 4: HANDLE SPECIAL CASES
     *
     *      (1,0) -> 3 moves.
     *
     *      (2,2) -> 4 moves.
     *
     *
     * STEP 5: CALCULATE LOWER BOUND
     *
     *      ceil(x / 2)
     *
     *      ceil((x + y) / 3)
     *
     * Take the maximum.
     *
     *
     * STEP 6: CORRECT PARITY
     *
     * Each move flips the parity of x+y.
     *
     * Therefore:
     *
     *      moves % 2 == (x + y) % 2
     *
     * Increase the lower bound by one when its parity does not match.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(1)
     *
     * SPACE COMPLEXITY:
     *
     *      O(1)
     *
     *
     * NOTE:
     *
     * We use long to avoid overflow when taking absolute values
     * of Integer.MIN_VALUE.
     */
    public int minKnightMovesMathematical(int x, int y) {

        long targetX = Math.abs((long) x);

        long targetY = Math.abs((long) y);

        /*
         * Coordinate symmetry:
         *
         * Ensure targetX >= targetY.
         */
        if (targetX < targetY) {

            long temporary = targetX;

            targetX = targetY;

            targetY = temporary;
        }

        /*
         * BASE CASE:
         *
         * Already at the destination.
         */
        if (targetX == 0 && targetY == 0) {
            return 0;
        }

        /*
         * EXCEPTION 1:
         *
         * The lower-bound calculation does not capture the actual
         * geometry of this position.
         */
        if (targetX == 1 && targetY == 0) {
            return 3;
        }

        /*
         * EXCEPTION 2:
         *
         * The lower-bound calculation gives 2, but two knight moves
         * cannot reach (2,2).
         */
        if (targetX == 2 && targetY == 2) {
            return 4;
        }

        /*
         * Lower bound 1:
         *
         * A knight changes its x-coordinate by at most 2.
         */
        long horizontalLowerBound = (targetX + 1) / 2;

        /*
         * Lower bound 2:
         *
         * Each move changes total Manhattan distance by at most 3.
         */
        long manhattanLowerBound =
                (targetX + targetY + 2) / 3;

        /*
         * Choose the strongest lower bound.
         */
        long minimumMoves = Math.max(
                horizontalLowerBound,
                manhattanLowerBound
        );

        /*
         * Parity correction.
         *
         * After k moves, parity of x+y must equal parity of k.
         *
         * If the current lower bound has incorrect parity,
         * add exactly one move.
         */
        if ((minimumMoves & 1L)
                != ((targetX + targetY) & 1L)) {

            minimumMoves++;
        }

        return (int) minimumMoves;
    }


    // =================================================================================
    // 17. LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode expected method signature:
     *
     *      public int minKnightMoves(int x, int y)
     *
     *
     * RECOMMENDED DEFAULT:
     *
     * BFS with level-order traversal and symmetry normalization.
     *
     * Why choose BFS instead of the mathematical solution?
     *
     * For interview purposes, BFS demonstrates:
     *
     *      - Graph modeling.
     *      - Implicit graph traversal.
     *      - Unweighted shortest-path reasoning.
     *      - Visited-state tracking.
     *      - Level-order traversal.
     *      - Symmetry optimization.
     *
     * It is also easily adaptable to other shortest-path problems.
     *
     *
     * COMPLEXITIES:
     *
     *      Time:  O(D^2) expected.
     *      Space: O(D^2).
     *
     * Where D is the shortest number of knight moves.
     *
     * The mathematical implementation above is O(1), but BFS is
     * the more general algorithmic solution.
     */
    public int minKnightMoves(int x, int y) {

        return minKnightMovesBfsLevelOrder(x, y);
    }


    // =================================================================================
    // 18. IMPORTANT EXAMPLES AND EDGE CASES
    // =================================================================================

    /*
     *
     * ---------------------------------------------------------------------------------
     * CASE 1: START IS THE DESTINATION
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 0
     *      y = 0
     *
     * Output:
     *
     *      0
     *
     * There is no movement required.
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 2: DIRECT KNIGHT MOVE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 2
     *      y = 1
     *
     * Output:
     *
     *      1
     *
     * The target is one knight move away.
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 3: NEGATIVE X
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = -2
     *      y = 1
     *
     * Output:
     *
     *      1
     *
     * Symmetry:
     *
     *      (-2,1) and (2,1) have identical answers.
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 4: NEGATIVE Y
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 2
     *      y = -1
     *
     * Output:
     *
     *      1
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 5: BOTH COORDINATES NEGATIVE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = -2
     *      y = -1
     *
     * Output:
     *
     *      1
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 6: SYMMETRIC TARGET
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 5
     *      y = 5
     *
     * Output:
     *
     *      4
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 7: SPECIAL CASE (1,0)
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 1
     *      y = 0
     *
     * Output:
     *
     *      3
     *
     * This is one of the mathematical formula's exceptional cases.
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 8: SPECIAL CASE (2,2)
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 2
     *      y = 2
     *
     * Output:
     *
     *      4
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 9: AXIS TARGET
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 0
     *      y = 5
     *
     * Output:
     *
     *      3
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 10: TARGET WITH LARGE DISPLACEMENT
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      x = 300
     *      y = 300
     *
     * Mathematical solution:
     *
     *      ceil(300 / 2) = 150
     *
     *      ceil(600 / 3) = 200
     *
     *      Lower bound = 200
     *
     *      Parity is already correct.
     *
     *      Answer = 200
     *
     *
     * ---------------------------------------------------------------------------------
     * CASE 11: INVALID INPUT / NULL INPUT
     * ---------------------------------------------------------------------------------
     *
     * There is no null or empty input concept here because both inputs
     * are primitive integers.
     *
     * Every integer coordinate on the infinite board is reachable.
     *
     * Therefore, there is no unreachable destination for valid inputs.
     *
     * The problem constraints are:
     *
     *      -300 <= x <= 300
     *      -300 <= y <= 300
     *
     * The implementations use long for absolute-value normalization,
     * so they also avoid the Integer.MIN_VALUE absolute-value overflow.
     *
     *
     * IMPORTANT EDGE-CASE CHECKLIST:
     *
     *      [x] (0,0)
     *      [x] One direct knight move
     *      [x] Positive X and positive Y
     *      [x] Negative X
     *      [x] Negative Y
     *      [x] Both coordinates negative
     *      [x] One coordinate equal to zero
     *      [x] Both coordinates equal
     *      [x] Coordinate swapping symmetry
     *      [x] Special case (1,0)
     *      [x] Special case (2,2)
     *      [x] Large coordinates
     *      [x] No artificial board boundaries
     *
     *
     * =====================================================================================
     * 19. INTERVIEW REASONING: HOW TO DERIVE THE SOLUTION
     * =====================================================================================
     *
     * When the interviewer gives this problem, think in this order.
     *
     *
     * STEP 1: IDENTIFY THE STATE
     *
     *      Current knight coordinate (x,y).
     *
     *
     * STEP 2: IDENTIFY THE TRANSITIONS
     *
     *      Eight possible knight moves.
     *
     *
     * STEP 3: IDENTIFY THE COST
     *
     *      Every move costs exactly 1.
     *
     *
     * STEP 4: IDENTIFY THE REQUIREMENT
     *
     *      Minimum number of moves from source to target.
     *
     *
     * STEP 5: SELECT THE ALGORITHM
     *
     *      Unweighted graph + shortest path = BFS.
     *
     *
     * STEP 6: IDENTIFY OPTIMIZATIONS
     *
     *      - Symmetry: abs(x), abs(y).
     *      - Visited HashSet.
     *      - Bidirectional BFS.
     *      - A* with a valid heuristic.
     *      - Mathematical formula for O(1).
     *
     *
     * STEP 7: EXPLAIN WHY BFS IS OPTIMAL
     *
     *      BFS processes all coordinates reachable in k moves
     *      before processing coordinates requiring k+1 moves.
     *
     *      Therefore, when the destination is first reached,
     *      the shortest number of moves has been found.
     *
     *
     * STEP 8: COMPLEXITIES
     *
     *      D = shortest distance.
     *
     *      Every move changes each coordinate by at most 2.
     *
     *      Number of distinct positions explored:
     *
     *          O(D^2)
     *
     *      Each position has eight neighbors.
     *
     *      Time:  O(D^2)
     *      Space: O(D^2)
     *
     *
     * =====================================================================================
     * 20. COMPARISON WITH YOUR PREVIOUS GRAPH PROBLEMS
     * =====================================================================================
     *
     * PROBLEM                         GRAPH TYPE              RECOMMENDED ALGORITHM
     * -----------------------------------------------------------------------------
     *
     * 1091. Shortest Path Binary      Unweighted grid         BFS
     * Matrix
     *
     * 909. Snakes and Ladders         Directed unweighted     BFS
     *                                 implicit/explicit graph
     *
     * 1197. Minimum Knight Moves      Infinite unweighted     BFS
     *                                 implicit graph
     *
     *
     * IMPORTANT DIFFERENCES:
     *
     * 1091:
     *
     *      - Finite grid.
     *      - Eight-directional movement.
     *      - Blocked cells.
     *      - Path length counts visited cells.
     *
     * 909:
     *
     *      - Finite graph of numbered squares.
     *      - At most six possible dice transitions.
     *      - Directed transitions due to snakes/ladders.
     *      - Each edge represents one dice roll.
     *
     * 1197:
     *
     *      - Infinite coordinate graph.
     *      - Eight possible knight movements.
     *      - No blocked cells.
     *      - Requires careful handling of the infinite search space.
     *
     *
     * =====================================================================================
     * 21. WHICH SOLUTIONS SHOULD YOU PROPOSE IN AN INTERVIEW?
     * =====================================================================================
     *
     * FIRST: BFS
     *
     *      Explain the implicit graph and unweighted shortest-path property.
     *
     *      Time: O(D^2)
     *      Space: O(D^2)
     *
     * SECOND: BIDIRECTIONAL BFS
     *
     *      Explain how searching from both endpoints can reduce
     *      the explored search space.
     *
     *      Time: O(D^2) worst case.
     *      Space: O(D^2)
     *
     * THIRD: A*
     *
     *      Explain g(n) + h(n).
     *
     *      Derive the heuristic from coordinate displacement and
     *      Manhattan distance.
     *
     *      Explain admissibility and consistency.
     *
     * FOURTH: MATHEMATICAL SOLUTION
     *
     *      Explain:
     *
     *          1. Symmetry.
     *          2. Coordinate lower bounds.
     *          3. Manhattan lower bound.
     *          4. Parity constraint.
     *          5. Two exceptional coordinates.
     *
     *      Time: O(1)
     *      Space: O(1)
     *
     *
     * FINAL RECOMMENDATION:
     *
     *      Learn BFS first.
     *
     *      Then master bidirectional BFS and A*.
     *
     *      Finally understand the mathematical formula.
     *
     *      This problem is particularly valuable for mastering:
     *
     *          - Infinite implicit graphs.
     *          - BFS on coordinate spaces.
     *          - Symmetry reduction.
     *          - Bidirectional search.
     *          - A* heuristic derivation.
     *          - Mathematical lower bounds and parity.
     *
     *      Standard graph solution:
     *
     *          BFS
     *          Time:  O(D^2)
     *          Space: O(D^2)
     *
     *      Advanced mathematical solution:
     *
     *          O(1) time
     *          O(1) space
     *
     * =====================================================================================
     */
}
