/**
 * ============================================================================
 * SNAKES AND LADDERS - STUDY NOTES
 * ============================================================================
 *
 * 1. CLARIFYING QUESTIONS (To ask the interviewer)
 * ------------------------------------------------
 * Q: If a ladder takes me to a cell that has another ladder/snake, do I take that one too?
 *    -> Why: Prevents infinite loops. (Rule: No, only one jump per move).
 * Q: Can I choose NOT to take a snake or ladder to set up a better roll next time?
 *    -> Why: Clarifies rules. (Rule: No, forced moves).
 * Q: Do I need an exact roll to land on the final square (n^2)? 
 *    -> Why: Affects the bounds check of our dice roll loop. (Rule: No, just a roll that gets you there).
 * Q: Are squares 1 and n^2 guaranteed NOT to be the start of a snake or ladder?
 *    -> Why: Prevents edge cases right at the start or end of the game.
 * Q: How is the board represented? Is board[row][col] the destination square number or an offset?
 *    -> Why: Clarifies how to parse the matrix. (Rule: It's the exact 1-indexed destination square).
 *
 * 
 * 2. THE REASONING JOURNEY
 * ------------------------------------------------
 * The core challenge: We are finding the shortest path in an unweighted directed graph, where nodes 
 * are squares (1 to n^2), edges are dice rolls (1-6), and the 2D matrix introduces a complex 
 * "boustrophedon" (ox-plowing) coordinate mapping. The binding constraint is reaching the end in 
 * the MINIMUM moves, which dictates our algorithm choice.
 * 
 * Approach 1: The Brute Force (DFS / Backtracking)
 * - What I'd try: Start at square 1. Recursively try rolling 1, 2, 3, 4, 5, 6. If I land on a ladder/snake, 
 *   take it. Keep track of the minimum rolls to reach n^2.
 * - Why it works: It exhaustively explores every possible sequence of dice rolls.
 * - Why it's too slow: The graph has cycles (snakes going backwards). To avoid infinite loops, we'd need a 
 *   'visited' set, but DFS on an unweighted graph with visited sets struggles to find the *shortest* path 
 *   without exploring massive numbers of sub-optimal paths. Time complexity becomes O(6^(N^2)) in the worst 
 *   case of revisiting nodes with different path lengths. Space is O(N^2) for the recursion stack.
 * - What work is repeated: We might reach square 15 in 10 moves, explore its branches, then later reach 
 *   square 15 in 3 moves, and have to re-explore all its branches with the new shorter path context.
 * 
 * Approach 2: Dijkstra's Algorithm
 * - What I'd try: Treat it as a shortest path problem. Use a PriorityQueue ordered by `moves`.
 * - Why it works: Dijkstra's guarantees the shortest path. 
 * - Why it's overkill: Every edge (dice roll) has the exact same weight (1 move). Dijkstra's adds an O(log V) 
 *   overhead to every insertion/extraction via the PriorityQueue. 
 * - Time: O(V + E log V) -> O(N^2 + 6*N^2 * log(N^2)). Space: O(N^2).
 * 
 * Approach 3: Level-by-Level Breadth-First Search (The Optimum)
 * - Observation: Since every edge costs exactly 1 move, the *first* time we reach a node in a breadth-first 
 *   search, we are guaranteed to have found the absolute shortest path to it.
 * - What I'd try: Use a standard FIFO Queue. Push square 1. Process all reachable squares in "Wave 1", 
 *   then "Wave 2". The moment we dequeue n^2 (or enqueue it), we return the wave number.
 * - Time: O(N^2). We visit each of the N^2 squares at most once. For each, we check up to 6 next moves.
 * - Space: O(N^2). The Queue and the `visited` array both scale linearly with the total number of squares.
 * - Decision: This is what I'd write in a 45-minute interview. It maps perfectly to the problem constraints 
 *   and avoids the logarithmic overhead of Dijkstra.
 *
 * 
 * 3. ADDITIONAL INSIGHTS
 * ------------------------------------------------
 * Key Insight:
 * Separating the "Graph Traversal" from the "Coordinate Mapping" is crucial. Don't try to traverse the 
 * 2D array using row/col increments. Traverse logically from `curr = 1` to `curr = n^2`, and use a helper 
 * method `getCoordinates(square)` strictly to check for snakes/ladders. 
 * 
 * Pitfalls (Common Traps):
 * 1. Array index out of bounds: The squares are 1-indexed (1 to n^2), but arrays are 0-indexed. 
 * 2. Marking 'visited' at the wrong time: In BFS, mark nodes as visited the moment they are ENQUEUED, 
 *    not when they are dequeued. Otherwise, multiple nodes might queue the same target, bloating the queue.
 * 3. Double jumping: If a ladder takes you to a snake, you stop there. You don't take the snake.
 * 4. Coordinate math: Boustrophedon logic is notoriously easy to get off-by-one.
 * 
 * Edge Cases to Consider:
 * - n = 2 (The smallest board, 4 squares).
 * - A board completely filled with snakes leading back to 1 (Unreachable, must return -1).
 * - Landing on a ladder that perfectly drops you on n^2.
 * 
 * Pattern Recognition: 
 * - Minimum steps/moves + Unweighted choices (dice rolls, knight moves) -> BFS. 
 * - Similar problems: "Knight Dialer", "Word Ladder", "Minimum Genetic Mutation".
 * 
 * Dry Run (BFS on a 3x3 board):
 * Board:
 * [ -1, -1, -1]  <- squares 7, 8, 9 (row 0)
 * [ -1,  3, -1]  <- squares 6, 5, 4 (row 1, reversed!) -> square 5 is a snake to 3
 * [ -1, -1, -1]  <- squares 1, 2, 3 (row 2)
 * 
 * Q = [1], visited = {1}
 * Move 0:
 *   Pop 1: Roll 1..6.
 *   - Roll 1 (sq 2): No ladder. dest = 2. Q = [2], visited={1,2}
 *   - Roll 2 (sq 3): No ladder. dest = 3. Q = [2,3], visited={1,2,3}
 *   - Roll 3 (sq 4): No ladder. dest = 4. Q = [2,3,4], visited={1,2,3,4}
 *   - Roll 4 (sq 5): Snake to 3! dest = 3. 3 is visited. Ignore.
 *   - Roll 5 (sq 6): No ladder. dest = 6. Q = [2,3,4,6], visited={1,2,3,4,6}
 *   - Roll 6 (sq 7): No ladder. dest = 7. Q = [2,3,4,6,7], visited={1...7}
 * Move 1:
 *   Pop 2..7. When we pop 4, we roll 5 to get to square 9. We hit n^2! Return moves + 1 = 2.
 * 
 * Interview Script Snippet:
 * "Since we want the minimum number of rolls and every roll counts as exactly one move, this is 
 * fundamentally a shortest-path problem on an unweighted directed graph. I'll use Breadth-First 
 * Search. I'll represent my position by the 1D square number (1 to N^2) rather than 2D coordinates 
 * to make the dice-roll logic trivial (`curr + 1` to `curr + 6`). I'll isolate the messy 1D-to-2D 
 * Boustrophedon transformation into a pure helper method. That keeps the BFS clean."
 * 
 * 5. SUMMARY
 * ------------------------------------------------
 * - Core pattern: BFS for unweighted shortest path.
 * - Key observation: Map 1D logical game state to 2D physical board state on demand.
 * - Memorize: Boustrophedon mapping: `rowFromBottom = (id - 1) / n`, `col = (id - 1) % n`. Reverse `col` if `rowFromBottom` is odd.
 * - One-line trigger: "Unweighted minimum moves -> Queue-based BFS with Enqueue-time visited checks."
 */

import java.util.LinkedList;
import java.util.Queue;

public class SnakesAndLadders {

    // Record to hold our 2D coordinates cleanly (Java 14+ feature)
    record Coordinate(int row, int col) {}

    /**
     * Optimal Approach: Breadth-First Search
     * Time Complexity: O(N^2) - We visit each cell at most once.
     * Space Complexity: O(N^2) - For the visited array and Queue.
     */
    public int snakesAndLadders(int[][] board) {
        int n = board.length;
        int target = n * n;
        
        // 1-indexed visited array maps cleanly to the square numbers (1 to n^2)
        boolean[] visited = new boolean[target + 1];
        Queue<Integer> queue = new LinkedList<>();
        
        // Start at square 1
        queue.offer(1);
        visited[1] = true;
        
        int moves = 0;
        
        // Standard BFS level-by-level traversal
        while (!queue.isEmpty()) {
            int size = queue.size();
            
            // Process all squares at the current "move" depth
            for (int i = 0; i < size; i++) {
                int curr = queue.poll();
                
                // If we've reached the end, return the number of moves taken to get here
                if (curr == target) {
                    return moves;
                }
                
                // Roll the dice: 1 through 6
                for (int dice = 1; dice <= 6; dice++) {
                    int nextSquare = curr + dice;
                    
                    // Don't fall off the board
                    if (nextSquare > target) {
                        break;
                    }
                    
                    // Translate logical 1D square to 2D board coordinates
                    Coordinate coord = getCoordinates(nextSquare, n);
                    
                    // Determine where we actually land (taking snake/ladder if present)
                    int destination = board[coord.row()][coord.col()] != -1 
                                      ? board[coord.row()][coord.col()] 
                                      : nextSquare;
                    
                    // IMPORTANT: Check visited on the DESTINATION, not the intermediate 'nextSquare'
                    // Mark visited upon ENQUEUE to prevent duplicate work
                    if (!visited[destination]) {
                        visited[destination] = true;
                        queue.offer(destination);
                    }
                }
            }
            // Increment move counter after completing a full "wave" of possibilities
            moves++;
        }
        
        // If the queue exhausts and we haven't hit target, it's unreachable
        return -1;
    }

    /**
     * Converts a 1-indexed board square number to its 2D matrix coordinates.
     * Handles the "boustrophedon" (alternating left-right / right-left) layout.
     */
    private Coordinate getCoordinates(int square, int n) {
        // Convert to 0-indexed for easier math
        int zeroIndexedId = square - 1;
        
        // Which row are we in, counting from the bottom? (0 is the very bottom row)
        int rowFromBottom = zeroIndexedId / n;
        
        // Which col are we in, counting strictly left-to-right?
        int col = zeroIndexedId % n;
        
        // If the row from bottom is odd, the board goes right-to-left. Reverse the column.
        if (rowFromBottom % 2 == 1) {
            col = n - 1 - col;
        }
        
        // Map "row from bottom" to standard 2D array row (0 is the very top row)
        int actualRow = n - 1 - rowFromBottom;
        
        return new Coordinate(actualRow, col);
    }

    // ============================================================================
    // MAIN METHOD - TEST CASES
    // ============================================================================
    public static void main(String[] args) {
        SnakesAndLadders solver = new SnakesAndLadders();

        // Test Case 1: Standard Example
        // -1, -1, -1, -1, -1, -1
        // -1, -1, -1, -1, -1, -1
        // -1, -1, -1, -1, -1, -1
        // -1, 35, -1, -1, 13, -1
        // -1, -1, -1, -1, -1, -1
        // -1, 15, -1, -1, -1, -1
        int[][] board1 = {
            {-1, -1, -1, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1},
            {-1, -1, -1, -1, -1, -1},
            {-1, 35, -1, -1, 13, -1},
            {-1, -1, -1, -1, -1, -1},
            {-1, 15, -1, -1, -1, -1}
        };
        System.out.println("Test Case 1 (Expected 4): " + solver.snakesAndLadders(board1));

        // Test Case 2: Minimal Board (2x2)
        int[][] board2 = {
            {-1, -1},
            {-1,  3}
        };
        System.out.println("Test Case 2 (Expected 1): " + solver.snakesAndLadders(board2));

        // Test Case 3: Unreachable Board (Snakes trap you)
        // Square 2 drops to 1, square 3 drops to 1. Cannot progress.
        int[][] board3 = {
            {-1, -1, -1},
            {-1, -1, -1},
            {-1,  1,  1} 
        };
        System.out.println("Test Case 3 (Expected -1): " + solver.snakesAndLadders(board3));

        // Test Case 4: Chained Snakes/Ladders (Testing rules)
        // Problem states we only take the FIRST snake/ladder.
        // E.g. Land on 2 -> go to 5. 5 has a ladder to 8. We DO NOT take 5->8 in the same turn.
        int[][] board4 = {
            {-1, -1, -1}, // sq 7, 8, 9 
            {-1,  8, -1}, // sq 6, 5, 4 (5 goes to 8)
            {-1,  5, -1}  // sq 1, 2, 3 (2 goes to 5)
        };
        // Move 1: Roll 1 -> sq 2 -> Ladder to 5.
        // Move 2: From 5, roll 4 -> sq 9. (Total 2 moves).
        System.out.println("Test Case 4 (Expected 2): " + solver.snakesAndLadders(board4));
    }
}











































import java.util.*;

/**
 * ============================================================
 *              SNAKES AND LADDERS (FULL GUIDE)
 * ============================================================
 *
 * 🎯 Problem Type:
 * - Shortest Path in Unweighted Graph
 *
 * 🎯 Core Mapping:
 * - Each square = node
 * - Dice roll (1–6) = edges
 * - Snake/Ladder = forced jump (single edge redirection)
 *
 * 🎯 Best Approach:
 * - BFS (because each move costs 1)
 *
 * 🎯 Why not DFS?
 * - DFS explores deep paths first → NOT shortest guaranteed
 *
 * ------------------------------------------------------------
 * 🔥 This file contains:
 * 1. BFS with Flattening (Optimal, clean, interview-ready)
 * 2. DFS (Brute force with pruning, for understanding)
 * ------------------------------------------------------------
 */
public class SnakesAndLaddersFullGuide {

    /**
     * ============================================================
     *  🚀 APPROACH 1: BFS + FLATTENING (BEST SOLUTION)
     * ============================================================
     *
     * 🧠 IDEA:
     * - Convert 2D board → 1D array
     * - Run BFS from square 1 → n²
     *
     * WHY FLATTEN?
     * - Avoid repeated row/col computation
     * - Simplifies logic → fewer bugs
     *
     * TIME:  O(n^2)
     * SPACE: O(n^2)
     */
    public int snakesAndLadders_BFS(int[][] board) {
        int n = board.length;

        // Step 1: Flatten board into 1D array
        int[] flat = flattenBoard(board);

        // Step 2: BFS setup
        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[n * n + 1];

        queue.offer(1);      // Start from square 1
        visited[1] = true;

        int moves = 0;       // Number of dice throws

        /**
         * BFS Level Order:
         * Each level = 1 dice throw
         */
        while (!queue.isEmpty()) {
            int size = queue.size();

            for (int i = 0; i < size; i++) {
                int curr = queue.poll();

                // 🎯 Reached destination
                if (curr == n * n) {
                    return moves;
                }

                /**
                 * Try all possible dice rolls (1 → 6)
                 */
                for (int dice = 1; dice <= 6; dice++) {
                    int next = curr + dice;

                    if (next > n * n) break;

                    /**
                     * Apply snake/ladder ONLY ONCE
                     * (Important: No chaining)
                     */
                    if (flat[next] != -1) {
                        next = flat[next];
                    }

                    /**
                     * Avoid cycles (VERY IMPORTANT)
                     */
                    if (!visited[next]) {
                        visited[next] = true;
                        queue.offer(next);
                    }
                }
            }

            moves++; // One dice throw completed
        }

        return -1; // Not reachable
    }

    /**
     * ============================================================
     * 🔥 FLATTEN BOARD (2D → 1D)
     * ============================================================
     *
     * 🧠 KEY OBSERVATION:
     * - Board is zig-zag (boustrophedon)
     * - Bottom row: left → right
     * - Next row: right → left
     *
     * 🎯 Goal:
     * - Create mapping:
     *   flat[i] = destination if snake/ladder exists
     *           = -1 otherwise
     *
     * Example:
     * square 1 → board[n-1][0]
     *
     * TIME: O(n^2)
     */
    private int[] flattenBoard(int[][] board) {
        int n = board.length;

        int[] flat = new int[n * n + 1]; // 1-based indexing

        int index = 1;
        boolean leftToRight = true;

        /**
         * Traverse from bottom row → top row
         */
        for (int r = n - 1; r >= 0; r--) {

            if (leftToRight) {
                for (int c = 0; c < n; c++) {
                    flat[index++] = board[r][c];
                }
            } else {
                for (int c = n - 1; c >= 0; c--) {
                    flat[index++] = board[r][c];
                }
            }

            // Flip direction for next row
            leftToRight = !leftToRight;
        }

        return flat;
    }

    /**
     * ============================================================
     * ⚠️ APPROACH 2: DFS (NOT OPTIMAL)
     * ============================================================
     *
     * 🧠 WHY DFS FAILS:
     * - DFS explores deep paths first
     * - May find non-optimal solution first
     *
     * BUT:
     * - Useful to understand problem as graph traversal
     * - Can be used with pruning (still inefficient)
     *
     * TIME: Exponential (Worst case)
     * SPACE: O(n^2) recursion + visited
     */
    public int snakesAndLadders_DFS(int[][] board) {
        int n = board.length;
        int[] flat = flattenBoard(board);

        boolean[] visited = new boolean[n * n + 1];

        // Use array to simulate "global min"
        int[] result = new int[]{Integer.MAX_VALUE};

        dfs(1, flat, visited, 0, result, n * n);

        return result[0] == Integer.MAX_VALUE ? -1 : result[0];
    }

    /**
     * DFS Helper
     *
     * @param curr     current square
     * @param flat     flattened board
     * @param visited  to avoid cycles
     * @param moves    current moves count
     * @param result   global minimum (mutable)
     * @param target   destination (n^2)
     */
    private void dfs(int curr, int[] flat, boolean[] visited,
                     int moves, int[] result, int target) {

        /**
         * 🎯 BASE CASE: reached destination
         */
        if (curr == target) {
            result[0] = Math.min(result[0], moves);
            return;
        }

        /**
         * ✂️ PRUNING:
         * If already worse than best answer → stop
         */
        if (moves >= result[0]) return;

        visited[curr] = true;

        /**
         * Explore all dice possibilities
         */
        for (int dice = 1; dice <= 6; dice++) {
            int next = curr + dice;

            if (next > target) break;

            if (flat[next] != -1) {
                next = flat[next];
            }

            if (!visited[next]) {
                dfs(next, flat, visited, moves + 1, result, target);
            }
        }

        /**
         * BACKTRACK
         */
        visited[curr] = false;
    }

    /**
     * ============================================================
     * 🧠 INTERVIEW SUMMARY
     * ============================================================
     *
     * If interviewer asks:
     *
     * Q: Why BFS?
     * A: Because all edges have equal weight → shortest path
     *
     * Q: Why flatten?
     * A: Avoid repeated coordinate calculations → cleaner code
     *
     * Q: Why visited[]?
     * A: Prevent infinite loops due to snakes
     *
     * Q: Why no chaining?
     * A: Problem explicitly says only one jump per move
     *
     * ============================================================
     */
}












































/**
 * ============================================================
 * 🚀 GRAPH COMPRESSION VERSION (INTERVIEW ADVANCED)
 * ============================================================
 *
 * Key Idea:
 * ----------
 * Precompute final landing for each square
 *
 * final[i] = i (normal)
 * final[i] = destination (snake/ladder)
 *
 * Then BFS becomes super clean:
 * curr → final[curr + dice]
 *
 * ------------------------------------------------------------
 * Time:  O(n^2)
 * Space: O(n^2)
 * ------------------------------------------------------------
 */
public class SnakesAndLaddersCompressed {

    public int snakesAndLadders(int[][] board) {
        int n = board.length;

        int[] flat = flatten(board);

        /**
         * 🔥 GRAPH COMPRESSION STEP
         */
        int[] nextState = new int[n * n + 1];

        for (int i = 1; i <= n * n; i++) {
            nextState[i] = (flat[i] == -1) ? i : flat[i];
        }

        /**
         * Standard BFS
         */
        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[n * n + 1];

        queue.offer(1);
        visited[1] = true;

        int moves = 0;

        while (!queue.isEmpty()) {
            int size = queue.size();

            for (int i = 0; i < size; i++) {
                int curr = queue.poll();

                if (curr == n * n) return moves;

                /**
                 * Only logic left: transitions
                 */
                for (int dice = 1; dice <= 6; dice++) {
                    int next = curr + dice;

                    if (next > n * n) break;

                    // 🔥 Single lookup instead of condition
                    next = nextState[next];

                    if (!visited[next]) {
                        visited[next] = true;
                        queue.offer(next);
                    }
                }
            }

            moves++;
        }

        return -1;
    }

    /**
     * Flatten board (same as before)
     */
    private int[] flatten(int[][] board) {
        int n = board.length;

        int[] flat = new int[n * n + 1];
        int idx = 1;
        boolean leftToRight = true;

        for (int r = n - 1; r >= 0; r--) {
            if (leftToRight) {
                for (int c = 0; c < n; c++) {
                    flat[idx++] = board[r][c];
                }
            } else {
                for (int c = n - 1; c >= 0; c--) {
                    flat[idx++] = board[r][c];
                }
            }
            leftToRight = !leftToRight;
        }

        return flat;
    }
}
















































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * LeetCode 909 - Snakes and Ladders
 *
 * Java 21+
 *
 * =====================================================================================
 * 1. PROBLEM STATEMENT
 * =====================================================================================
 *
 * We are given an n x n board containing:
 *
 *      -1  -> No snake or ladder.
 *      x   -> A snake or ladder that takes us to square x.
 *
 * The squares are numbered from 1 to n*n in BOUSTROPHEDON order:
 *
 *      - Start at the bottom-left corner.
 *      - Move left to right in the bottom row.
 *      - Move right to left in the next row.
 *      - Continue alternating directions for every row.
 *
 * We start at square 1.
 *
 * On each dice roll, we can choose a destination square:
 *
 *      nextSquare = currentSquare + 1 ... currentSquare + 6
 *
 * We cannot move beyond n*n.
 *
 * After choosing the landing square:
 *
 *      1. If it contains a snake or ladder, we MUST take it.
 *      2. Otherwise, we stay on the landing square.
 *      3. We follow at most ONE snake or ladder per dice roll.
 *
 * Return the minimum number of dice rolls required to reach square n*n.
 *
 * Return -1 if reaching the destination is impossible.
 *
 *
 * =====================================================================================
 * 2. IMPORTANT DIFFERENCES FROM LEETCODE 1091 - SHORTEST PATH IN BINARY MATRIX
 * =====================================================================================
 *
 * Both problems are shortest-path problems on graphs.
 *
 * However, there are important differences.
 *
 * LeetCode 1091:
 *
 *      - Every open cell is a graph vertex.
 *      - Each movement costs 1.
 *      - Eight-directional movement.
 *      - Answer counts visited cells.
 *
 * LeetCode 909:
 *
 *      - Every numbered square is a graph vertex.
 *      - Each dice roll is an edge.
 *      - There are at most six outgoing edges per square.
 *      - Snakes and ladders can move us forwards OR backwards.
 *      - Answer counts dice rolls, not visited squares.
 *
 * MOST IMPORTANT:
 *
 *      In this problem, starting at square 1 means:
 *
 *          diceRolls = 0
 *
 *      Not 1.
 *
 *      The first movement adds one dice roll.
 *
 *
 * =====================================================================================
 * 3. GRAPH MODELING
 * =====================================================================================
 *
 * This is a SINGLE-SOURCE SHORTEST-PATH problem.
 *
 * Model the board as a directed, unweighted graph.
 *
 * VERTICES:
 *
 *      Every square from 1 to n*n is a vertex.
 *
 * EDGES:
 *
 *      From a current square, we can roll a number from 1 to 6.
 *
 *      For each possible landing square:
 *
 *          landingSquare = currentSquare + diceValue
 *
 *      Apply at most one snake or ladder:
 *
 *          nextSquare =
 *              boardValue(landingSquare), if boardValue != -1
 *              landingSquare, otherwise
 *
 *      Add a directed edge:
 *
 *          currentSquare -> nextSquare
 *
 * EXAMPLE:
 *
 *      Suppose:
 *
 *          currentSquare = 1
 *
 *          Square 2 has a ladder to square 15.
 *
 *      Rolling a 1 gives:
 *
 *          1 -> 2 -> 15
 *
 *      In the GRAPH, this is simply:
 *
 *          1 -> 15
 *
 *      It represents exactly ONE dice roll.
 *
 *      We do NOT create separate edges for moving to square 2 and
 *      subsequently moving to square 15.
 *
 *
 * GRAPH PROPERTIES:
 *
 *      V = n*n
 *
 *      Every vertex has at most 6 outgoing edges.
 *
 *      E <= 6*(n*n)
 *
 *      Therefore:
 *
 *          E = O(V)
 *
 *      This is a directed, unweighted, sparse graph.
 *
 * WHY DIRECTED?
 *
 *      Suppose square 5 has a snake to square 2.
 *
 *      We have an edge:
 *
 *          4 -> 2
 *
 *      if rolling from 4 lands on 5.
 *
 *      That does NOT imply an edge:
 *
 *          2 -> 4
 *
 *      The graph is not necessarily symmetric.
 *
 *
 * =====================================================================================
 * 4. THE MOST IMPORTANT PART: BOUSTROPHEDON COORDINATE CONVERSION
 * =====================================================================================
 *
 * This is the trickiest implementation detail of the problem.
 *
 * We are given a square label, but the board is represented using:
 *
 *      board[row][col]
 *
 * We need to convert a square number into its corresponding matrix
 * coordinates.
 *
 *
 * EXAMPLE: n = 6
 *
 * Square numbering:
 *
 *      Row 0: 36  35  34  33  32  31
 *      Row 1: 25  26  27  28  29  30
 *      Row 2: 24  23  22  21  20  19
 *      Row 3: 13  14  15  16  17  18
 *      Row 4: 12  11  10   9   8   7
 *      Row 5:  1   2   3   4   5   6
 *
 * Notice that:
 *
 *      Bottom row  -> Left to right.
 *      Next row    -> Right to left.
 *      Next row    -> Left to right.
 *
 *
 * DERIVATION:
 *
 * Given square = s:
 *
 * Step 1: Convert to zero-based square numbering.
 *
 *      zeroBasedSquare = s - 1
 *
 * Step 2: Find which row we are in, counting from the bottom.
 *
 *      rowFromBottom = (s - 1) / n
 *
 * Step 3: Find the offset within that row.
 *
 *      offset = (s - 1) % n
 *
 * Step 4: Convert to the actual Java matrix row.
 *
 *      row = n - 1 - rowFromBottom
 *
 * Step 5: Determine the column based on direction.
 *
 *      If rowFromBottom is EVEN:
 *
 *          col = offset
 *
 *      If rowFromBottom is ODD:
 *
 *          col = n - 1 - offset
 *
 *
 * FINAL FORMULA:
 *
 *      int rowFromBottom = (square - 1) / n;
 *      int offset = (square - 1) % n;
 *
 *      int row = n - 1 - rowFromBottom;
 *
 *      int col = (rowFromBottom % 2 == 0)
 *              ? offset
 *              : n - 1 - offset;
 *
 *
 * EXAMPLE:
 *
 *      n = 6
 *      square = 8
 *
 *      rowFromBottom = (8 - 1) / 6 = 1
 *
 *      offset = (8 - 1) % 6 = 1
 *
 *      row = 6 - 1 - 1 = 4
 *
 *      rowFromBottom is odd, so:
 *
 *      col = 6 - 1 - 1 = 4
 *
 *      Therefore:
 *
 *          square 8 -> board[4][4]
 *
 *      Looking at the board:
 *
 *          Row 4: 12  11  10   9   8   7
 *
 *      Correct!
 *
 *
 * =====================================================================================
 * 5. SNAKE / LADDER RESOLUTION - IMPORTANT RULE
 * =====================================================================================
 *
 * Suppose:
 *
 *      Square 2 -> 3
 *      Square 3 -> 4
 *
 * If we roll a 1 from square 1:
 *
 *      1 -> 2 -> 3
 *
 * We MUST STOP at square 3.
 *
 * We must NOT continue:
 *
 *      1 -> 2 -> 3 -> 4
 *
 * Why?
 *
 * The problem explicitly says that we take at most one snake or ladder
 * per dice roll.
 *
 * Therefore, the resolution logic must use only ONE lookup:
 *
 *      int destination = board[row][col];
 *
 *      return destination == -1
 *              ? landingSquare
 *              : destination;
 *
 * Do NOT use a while loop to follow consecutive snakes or ladders.
 *
 *
 * =====================================================================================
 * 6. APPROACH SUMMARY AND COMPLEXITIES
 * =====================================================================================
 *
 * Let:
 *
 *      n = board dimension
 *      V = n*n = total number of squares
 *      E <= 6*V = total number of directed edges
 *
 * +------+--------------------------------+--------------------------+------------------+
 * | #    | Approach                       | Time Complexity          | Space Complexity |
 * +------+--------------------------------+--------------------------+------------------+
 * | 1    | DFS - Brute Force               | O(6^V), upper bound       | O(V)             |
 * | 2    | BFS - Distance Array            | O(V + E) = O(V)           | O(V)             |
 * | 3    | BFS - Level Order               | O(V + E) = O(V)           | O(V)             |
 * | 4    | BFS - Primitive Array Queue      | O(V + E) = O(V)           | O(V)             |
 * | 5    | Explicit Graph + BFS             | O(V + E) = O(V)           | O(V + E)         |
 * | 6    | Bidirectional BFS                | O(V + E) = O(V)           | O(V + E)         |
 * | 7    | Dijkstra                         | O((V+E) log V)            | O(V + E)         |
 * +------+--------------------------------+--------------------------+------------------+
 *
 * Since:
 *
 *      V = n*n
 *      E = O(V)
 *
 * We get:
 *
 *      BFS:       O(n^2)
 *
 *      Dijkstra:  O(n^2 log n)
 *
 * The validation and square-mapping preprocessing are O(n^2).
 *
 *
 * =====================================================================================
 * 7. APPROACH 1: DFS - BRUTE FORCE
 * =====================================================================================
 *
 * IDEA:
 *
 * Explore every possible simple path from square 1 to square n*n.
 *
 * A simple path does not visit the same square twice.
 *
 * For every square:
 *
 *      1. Try every valid dice result from 1 to 6.
 *      2. Resolve the snake/ladder, if present.
 *      3. Recursively explore that destination.
 *      4. Keep the minimum number of dice rolls.
 *
 *
 * WHY DO WE NEED A VISITED ARRAY?
 *
 * Snakes can move us backwards.
 *
 * This creates cycles.
 *
 * Example:
 *
 *      Square 2 -> 10
 *      Square 11 -> 3
 *
 * We might encounter:
 *
 *      1 -> 10 -> 3 -> 10 -> 3 -> ...
 *
 * Without tracking visited squares on the current recursive path,
 * recursion may never terminate.
 *
 * We therefore use:
 *
 *      visitedOnCurrentPath[square]
 *
 * IMPORTANT:
 *
 * We mark before recursion and unmark after recursion.
 *
 * This is BACKTRACKING.
 *
 * Why unmark?
 *
 * Because a square can be part of different independent paths.
 *
 * We only want to prevent cycles within the current path.
 *
 *
 * WHY IS DFS NOT SUFFICIENTLY EFFICIENT?
 *
 * DFS does not explore paths in increasing order of length.
 *
 * It may find a path requiring 15 dice rolls before discovering one
 * that requires only 4 dice rolls.
 *
 * It must continue exploring alternative paths to prove that the
 * minimum has been found.
 *
 *
 * TIME COMPLEXITY:
 *
 *      Each square has at most 6 outgoing edges.
 *
 *      A simple path can visit at most V squares.
 *
 *      Coarse upper bound:
 *
 *          O(6^V)
 *
 *      This is an exponential upper bound, not an exact count of
 *      all simple paths.
 *
 * SPACE COMPLEXITY:
 *
 *      Visited array: O(V)
 *      Recursion stack: O(V)
 *
 *      Total: O(V)
 *
 *      Since V = n*n:
 *
 *          O(n^2)
 *
 * This is an educational brute-force solution, not the final solution.
 *
 *
 * =====================================================================================
 * APPROACH 2: BFS - DISTANCE ARRAY
 * =====================================================================================
 *
 * IDEA:
 *
 * Since all dice rolls have the same cost:
 *
 *      One dice roll = one edge = cost 1.
 *
 * This is an unweighted shortest-path problem.
 *
 * Therefore, BFS is sufficient.
 *
 * Maintain:
 *
 *      distance[square]
 *
 * Meaning:
 *
 *      Minimum dice rolls required to reach this square from square 1.
 *
 * Initialization:
 *
 *      distance[1] = 0
 *
 *      All other distances = -1 (unvisited).
 *
 * For every valid dice result:
 *
 *      nextSquare = resolve(landingSquare)
 *
 * If unvisited:
 *
 *      distance[nextSquare] = distance[currentSquare] + 1
 *
 *      Add nextSquare to the queue.
 *
 *
 * WHY IS THE FIRST DISCOVERY OPTIMAL?
 *
 * BFS explores vertices in nondecreasing distance order.
 *
 * All paths of 1 dice roll are explored before paths of 2 rolls.
 *
 * All paths of 2 rolls are explored before paths of 3 rolls.
 *
 * Therefore, the first time we discover a square, we have found its
 * minimum number of dice rolls.
 *
 *
 * WHY MARK VISITED WHEN ENQUEUING?
 *
 * Consider:
 *
 *      Two different squares can reach the same destination.
 *
 * If we mark the destination only when dequeuing, both squares
 * might enqueue it.
 *
 * This creates duplicate queue entries.
 *
 * Instead:
 *
 *      distance[nextSquare] = candidateDistance
 *
 * BEFORE:
 *
 *      queue.offer(nextSquare)
 *
 * This guarantees that every square enters the queue at most once.
 *
 *
 * COMPLEXITIES:
 *
 *      Time:  O(V + E) = O(n^2)
 *
 *      Space: O(V) = O(n^2)
 *
 *
 * =====================================================================================
 * APPROACH 3: BFS - LEVEL ORDER TRAVERSAL
 * =====================================================================================
 *
 * This is another implementation of BFS.
 *
 * Instead of maintaining the distance of every square, process the
 * queue level by level.
 *
 * All vertices in the current queue level require the same number of
 * dice rolls to reach.
 *
 * Start:
 *
 *      diceRolls = 0
 *
 * After processing one complete level:
 *
 *      diceRolls++
 *
 *
 * EXAMPLE:
 *
 *      Consider:
 *
 *      board = [
 *          [-1, -1, -1, -1, -1, -1],
 *          [-1, -1, -1, -1, -1, -1],
 *          [-1, -1, -1, -1, -1, -1],
 *          [-1, 35, -1, -1, 13, -1],
 *          [-1, -1, -1, -1, -1, -1],
 *          [-1, 15, -1, -1, -1, -1]
 *      ]
 *
 * One shortest route:
 *
 *      Square 1
 *          |
 *          | Roll 1, land on 2, ladder to 15
 *          v
 *      Square 15
 *          |
 *          | Roll 2, land on 17, snake to 13
 *          v
 *      Square 13
 *          |
 *          | Roll 1, land on 14, ladder to 35
 *          v
 *      Square 35
 *          |
 *          | Roll 1, land on 36
 *          v
 *      Square 36
 *
 *      Total dice rolls = 4
 *
 *
 * LEVEL PROCESSING:
 *
 *      Level 0:
 *          Square 1
 *
 *      Level 1:
 *          Squares reachable using one dice roll.
 *
 *      Level 2:
 *          Squares reachable using two dice rolls.
 *
 *      Level 3:
 *          Squares reachable using three dice rolls.
 *
 *      Level 4:
 *          Destination 36.
 *
 * Answer = 4.
 *
 *
 * WHY queue.size()?
 *
 *      int levelSize = queue.size();
 *
 * We capture the current number of queued squares before processing
 * the level.
 *
 * While processing, new squares are inserted into the queue.
 *
 * Those new entries belong to the NEXT level.
 *
 * By using the captured levelSize, we do not accidentally process
 * newly inserted entries during the current level.
 *
 * COMPLEXITIES:
 *
 *      Time:  O(V + E) = O(n^2)
 *
 *      Space: O(V) = O(n^2)
 *
 *
 * =====================================================================================
 * APPROACH 4: BFS - PRIMITIVE ARRAY QUEUE
 * =====================================================================================
 *
 * Same algorithm as level-order BFS.
 *
 * However, instead of:
 *
 *      Queue<Integer>
 *
 * We use:
 *
 *      int[] queue
 *
 * Why?
 *
 *      - Avoid Integer boxing.
 *      - Avoid allocating separate queue nodes.
 *      - Avoid additional object overhead.
 *
 * Since every square is inserted at most once, an array of size V
 * is sufficient.
 *
 * Maintain:
 *
 *      head = index of next square to remove.
 *
 *      tail = index where next square will be inserted.
 *
 *      Current queue size = tail - head.
 *
 * COMPLEXITIES:
 *
 *      Time:  O(n^2)
 *      Space: O(n^2)
 *
 *
 * =====================================================================================
 * APPROACH 5: EXPLICIT GRAPH + BFS
 * =====================================================================================
 *
 * Instead of generating the six possible transitions every time
 * we process a square, build the graph first.
 *
 * Maintain:
 *
 *      adjacencyList[square]
 *
 * For every square, generate its possible dice-roll destinations.
 *
 * Example:
 *
 *      adjacencyList[1] = [15, 3, 4, 5, 6, 7]
 *
 * The actual entries depend on the snakes/ladders in the board.
 *
 * Once the graph is constructed, perform ordinary BFS.
 *
 * WHY USE AN EXPLICIT GRAPH?
 *
 * It separates:
 *
 *      1. Board-to-graph transformation.
 *      2. Graph shortest-path computation.
 *
 * Useful when:
 *
 *      - You want to inspect the graph.
 *      - You want to run several graph algorithms on the same board.
 *      - You want to construct a reverse graph for bidirectional BFS.
 *
 * For one BFS query, implicit graph generation is simpler.
 *
 * COMPLEXITIES:
 *
 *      Graph construction: O(V + E)
 *      BFS:                O(V + E)
 *
 *      Total:              O(V + E) = O(n^2)
 *
 *      Space:              O(V + E) = O(n^2)
 *
 *
 * =====================================================================================
 * APPROACH 6: BIDIRECTIONAL BFS
 * =====================================================================================
 *
 * IDEA:
 *
 * Ordinary BFS searches from:
 *
 *      Square 1 --------------------------> Square n*n
 *
 * Bidirectional BFS searches from both ends:
 *
 *      Square 1 -------------> <------------ Square n*n
 *
 * Stop when the two explored regions meet.
 *
 * WHY CAN THIS HELP?
 *
 * In a suitable search space, the number of explored vertices can
 * be reduced substantially.
 *
 * However, there is an important complication here.
 *
 * OUR GRAPH IS DIRECTED.
 *
 * Snakes and ladders can create one-way transitions.
 *
 * Therefore, we CANNOT simply start a normal BFS from n*n and use
 * the original adjacency list.
 *
 * We need a REVERSE GRAPH.
 *
 *
 * FORWARD GRAPH:
 *
 *      If:
 *
 *          A -> B
 *
 *      then adjacency[A] contains B.
 *
 * REVERSE GRAPH:
 *
 *      adjacencyReverse[B] contains A.
 *
 * This allows us to search backwards from the destination.
 *
 *
 * MAINTAIN:
 *
 *      forwardQueue:
 *          Search from square 1 using original edges.
 *
 *      backwardQueue:
 *          Search from square n*n using reversed edges.
 *
 *      distanceFromStart[]:
 *          Distance from square 1.
 *
 *      distanceFromDestination[]:
 *          Distance to square n*n in the original graph.
 *
 *
 * WHEN THE SEARCHES MEET:
 *
 *      answer =
 *          distanceFromStart[meetingSquare]
 *          +
 *          distanceFromDestination[meetingSquare]
 *
 * Both distances count edges/dice rolls.
 *
 * Unlike LeetCode 1091, we do NOT subtract 1 because our distances
 * count edges, not visited cells.
 *
 * Example:
 *
 *      distanceFromStart[10] = 3
 *      distanceFromDestination[10] = 2
 *
 *      Total dice rolls = 3 + 2 = 5
 *
 *
 * WHY EXPAND THE SMALLER FRONTIER?
 *
 * At every iteration, expand one COMPLETE BFS level from the queue
 * containing fewer vertices.
 *
 * This attempts to reduce the work performed.
 *
 * IMPORTANT:
 *
 * We expand a complete level, not just one individual vertex.
 *
 * We also maintain independent distance arrays.
 *
 * This prevents the common implementation mistake of using one
 * shared steps variable for both search directions.
 *
 *
 * COMPLEXITIES:
 *
 *      Time:  O(V + E) = O(n^2) worst case.
 *
 *      Space: O(V + E) = O(n^2)
 *
 * This is an optional optimization, not necessary for n <= 20.
 *
 *
 * =====================================================================================
 * APPROACH 7: DIJKSTRA
 * =====================================================================================
 *
 * Dijkstra finds shortest paths in graphs with non-negative edge weights.
 *
 * For this problem:
 *
 *      Every dice roll has weight 1.
 *
 * So we can model every edge as:
 *
 *      weight = 1
 *
 * Use:
 *
 *      PriorityQueue
 *
 * Always process the state with the smallest number of dice rolls.
 *
 *
 * WHY DOES DIJKSTRA WORK?
 *
 * All edge weights are non-negative.
 *
 * When the destination is removed from the min-heap with its
 * current best distance, its shortest distance is final.
 *
 *
 * COMPLEXITIES:
 *
 * General graph:
 *
 *      O((V + E) log V)
 *
 * Here E = O(V):
 *
 *      O(V log V)
 *
 *      O(n^2 log n)
 *
 * Space:
 *
 *      O(V + E) = O(n^2)
 *
 *
 * IS DIJKSTRA BETTER THAN BFS HERE?
 *
 * NO.
 *
 * Every edge has identical weight 1.
 *
 * BFS already processes vertices in increasing distance order.
 *
 * Dijkstra adds unnecessary priority-queue overhead.
 *
 *
 * =====================================================================================
 * 8. WHAT ABOUT A*, 0-1 BFS, BELLMAN-FORD, FLOYD-WARSHALL, UNION-FIND?
 * =====================================================================================
 *
 * A*:
 *
 *      A* requires a useful admissible heuristic.
 *
 *      A tempting heuristic is:
 *
 *          ceil((destination - currentSquare) / 6)
 *
 *      However, this is NOT admissible in the presence of ladders.
 *
 *      Example:
 *
 *          A square far away from the destination may have a ladder
 *          that takes us directly to the destination.
 *
 *      The actual remaining cost could be 1 even though the proposed
 *      heuristic is greater than 1.
 *
 *      An admissible heuristic of zero is always possible, but A*
 *      then behaves like Dijkstra.
 *
 *      Therefore, A* is not a useful choice for this problem.
 *
 * 0-1 BFS:
 *
 *      Used when edge weights are either 0 or 1.
 *
 *      Here every dice roll has weight 1.
 *
 *      Ordinary BFS is sufficient.
 *
 * Bellman-Ford:
 *
 *      Used for graphs with negative edge weights.
 *
 *      We do not have negative weights.
 *
 * Floyd-Warshall:
 *
 *      Computes all-pairs shortest paths.
 *
 *      We only need one source-to-destination answer.
 *
 * Union-Find:
 *
 *      Useful for connectivity and component queries.
 *
 *      It does not directly solve shortest-path distance.
 *
 * DFS:
 *
 *      Can find paths through exhaustive search.
 *
 *      It does not naturally guarantee the shortest number of dice rolls.
 *
 *
 * =====================================================================================
 * 9. INPUT VALIDATION POLICY
 * =====================================================================================
 *
 * LeetCode guarantees:
 *
 *      2 <= n <= 20
 *      board is square.
 *      Every value is -1 or between 1 and n*n.
 *      Squares 1 and n*n are not starting points of snakes/ladders.
 *
 * For defensive programming, this class also handles:
 *
 *      null board             -> -1
 *      empty board            -> -1
 *      n < 2                  -> -1
 *      null row               -> -1
 *      non-square board       -> -1
 *      invalid board value    -> -1
 *      starting square portal -> -1
 *      destination portal     -> -1
 *
 * In an actual production API, throwing IllegalArgumentException
 * for invalid input may be preferable because invalid input is
 * different from a valid board with no possible path.
 *
 *
 * =====================================================================================
 * 10. IMPLEMENTATION
 * =====================================================================================
 */
public class Solution {

    /**
     * Immutable coordinates for mapping square labels to matrix cells.
     *
     * Java records are ideal for lightweight data carriers.
     */
    private record Cell(int row, int col) {
    }

    /**
     * Explicit directed graph representation.
     *
     * adjacency:
     *      Original graph: square -> possible next squares.
     *
     * reverseAdjacency:
     *      Reversed graph: destination square -> predecessor squares.
     *
     * The reverse graph is needed for bidirectional BFS.
     */
    private record Graph(
            List<Integer>[] adjacency,
            List<Integer>[] reverseAdjacency
    ) {
    }

    /**
     * Priority queue entry for Dijkstra.
     *
     * square:
     *      Current square.
     *
     * diceRolls:
     *      Number of dice rolls required to reach this square.
     */
    private record DijkstraState(
            int square,
            int diceRolls
    ) {
    }


    // =================================================================================
    // COMMON VALIDATION METHODS
    // =================================================================================

    /**
     * Validates the board.
     *
     * Time Complexity:  O(n^2)
     * Space Complexity: O(1)
     *
     * We validate:
     *
     *      1. Non-null board.
     *      2. Valid dimension.
     *      3. All rows have length n.
     *      4. All entries are -1 or valid square numbers.
     *      5. Square 1 is not the start of a snake/ladder.
     *      6. Square n*n is not the start of a snake/ladder.
     */
    private boolean isValidBoard(int[][] board) {

        if (board == null || board.length < 2) {
            return false;
        }

        int n = board.length;

        int totalSquares = n * n;

        /*
         * Check dimensions and values.
         */
        for (int[] row : board) {

            if (row == null || row.length != n) {
                return false;
            }

            for (int value : row) {

                if (value != -1 &&
                        (value < 1 || value > totalSquares)) {

                    return false;
                }
            }
        }

        /*
         * Verify that square 1 is not a snake/ladder starting point.
         */
        Cell startingCell = squareToCell(1, n);

        if (board[startingCell.row()][startingCell.col()] != -1) {
            return false;
        }

        /*
         * Verify that square n*n is not a snake/ladder starting point.
         */
        Cell destinationCell = squareToCell(totalSquares, n);

        return board[destinationCell.row()][destinationCell.col()] == -1;
    }


    // =================================================================================
    // COMMON HELPER: SQUARE NUMBER -> MATRIX COORDINATES
    // =================================================================================

    /**
     * Converts a 1-based square number to matrix coordinates.
     *
     * Example:
     *
     *      n = 6
     *      square = 8
     *
     *      rowFromBottom = (8 - 1) / 6 = 1
     *
     *      offset = (8 - 1) % 6 = 1
     *
     *      row = 6 - 1 - 1 = 4
     *
     *      Since rowFromBottom is odd:
     *
     *          col = 6 - 1 - 1 = 4
     *
     *      Result: Cell(4, 4)
     *
     * Time Complexity:  O(1)
     * Space Complexity: O(1)
     */
    private Cell squareToCell(int square, int n) {

        /*
         * Which row are we in, counting from the bottom?
         *
         * Example:
         *
         *      n = 6
         *
         *      Squares 1-6   -> rowFromBottom = 0
         *      Squares 7-12  -> rowFromBottom = 1
         *      Squares 13-18 -> rowFromBottom = 2
         */
        int rowFromBottom = (square - 1) / n;

        /*
         * Position within that row.
         *
         * This ranges from 0 to n-1.
         */
        int offset = (square - 1) % n;

        /*
         * Convert bottom-based row numbering into Java matrix indexing.
         *
         * Java matrix row 0 is at the top.
         */
        int row = n - 1 - rowFromBottom;

        /*
         * The direction alternates for every row.
         *
         * Even rowFromBottom:
         *      Left to right.
         *
         * Odd rowFromBottom:
         *      Right to left.
         */
        int col = (rowFromBottom % 2 == 0)
                ? offset
                : n - 1 - offset;

        return new Cell(row, col);
    }


    // =================================================================================
    // COMMON HELPER: PRECOMPUTE SNAKE/LADDER DESTINATIONS
    // =================================================================================

    /**
     * Creates a mapping:
     *
     *      resolvedDestination[square]
     *
     * Meaning:
     *
     *      If we LAND on this square after a dice roll, where do we
     *      end up after taking at most one snake or ladder?
     *
     *
     * EXAMPLE:
     *
     *      Square 2 -> 15
     *      Square 3 -> 20
     *      Square 4 -> -1
     *
     * Then:
     *
     *      resolvedDestination[2] = 15
     *      resolvedDestination[3] = 20
     *      resolvedDestination[4] = 4
     *
     *
     * IMPORTANT:
     *
     * This method performs ONLY ONE lookup.
     *
     * Suppose:
     *
     *      Square 2 -> 3
     *      Square 3 -> 4
     *
     * Then:
     *
     *      resolvedDestination[2] = 3
     *      resolvedDestination[3] = 4
     *
     * We do not set resolvedDestination[2] = 4.
     *
     * We must obey the one-snake-or-ladder-per-roll rule.
     *
     *
     * WHY PRECOMPUTE?
     *
     * Every BFS state can have up to six landing possibilities.
     *
     * Without preprocessing, we would repeatedly convert square labels
     * into coordinates and inspect the board.
     *
     * With preprocessing, every transition becomes an O(1) array lookup.
     *
     * Time Complexity:  O(V) = O(n^2)
     * Space Complexity: O(V) = O(n^2)
     */
    private int[] buildResolvedDestinations(int[][] board) {

        int n = board.length;

        int totalSquares = n * n;

        /*
         * Square numbering starts from 1.
         *
         * Index 0 is unused.
         */
        int[] resolvedDestination = new int[totalSquares + 1];

        for (int square = 1; square <= totalSquares; square++) {

            /*
             * Find the board cell corresponding to this square.
             */
            Cell cell = squareToCell(square, n);

            /*
             * Read the snake/ladder destination.
             */
            int boardDestination =
                    board[cell.row()][cell.col()];

            /*
             * If there is no snake/ladder:
             *
             *      We remain on the landing square.
             *
             * Otherwise:
             *
             *      We move to its destination.
             *
             * No chaining.
             */
            resolvedDestination[square] =
                    boardDestination == -1
                            ? square
                            : boardDestination;
        }

        return resolvedDestination;
    }


    // =================================================================================
    // APPROACH 1: DFS - BRUTE FORCE
    // =================================================================================

    /**
     * DFS brute-force solution.
     *
     * LeetCode-compatible alternative method.
     *
     * IDEA:
     *
     * Explore all possible simple paths from square 1 to square n*n.
     *
     * For every square:
     *
     *      Try every possible dice roll:
     *
     *          1, 2, 3, 4, 5, 6
     *
     *      Stop when we would go beyond n*n.
     *
     *      Resolve the snake/ladder.
     *
     *      Explore the resulting square recursively.
     *
     *      Keep the minimum number of dice rolls.
     *
     *
     * WHY DO WE NEED BACKTRACKING?
     *
     * Snakes may take us backwards.
     *
     * This can form cycles.
     *
     * For example:
     *
     *      1 -> 8 -> 3 -> 8 -> 3 -> ...
     *
     * We use:
     *
     *      visitedOnCurrentPath[]
     *
     * to prevent a cycle within the same recursive path.
     *
     * We unmark after returning so that another path can explore
     * the same square.
     *
     *
     * WHY IS A SHARED GLOBAL VISITED ARRAY WRONG HERE?
     *
     * Consider:
     *
     *      Path A reaches square 10 using 8 rolls.
     *
     *      Path B reaches square 10 using 3 rolls.
     *
     * If DFS globally marks square 10 after exploring Path A,
     * Path B may be incorrectly prevented from exploring it.
     *
     * We only want to prevent cycles on the CURRENT path.
     *
     *
     * WHY IS THIS EXPONENTIAL?
     *
     * Every square has at most six outgoing transitions.
     *
     * A simple path can contain at most V squares.
     *
     * A coarse upper bound:
     *
     *      O(6^V)
     *
     * SPACE:
     *
     *      Visited array: O(V)
     *      Recursion stack: O(V)
     *
     *      Total: O(V)
     *
     * This is not suitable for the final solution.
     */
    public int snakesAndLaddersDfsBruteForce(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        boolean[] visitedOnCurrentPath =
                new boolean[totalSquares + 1];

        /*
         * The starting square is already part of our current path.
         *
         * Starting at square 1 requires zero dice rolls.
         */
        visitedOnCurrentPath[1] = true;

        /*
         * Mutable holder for the best solution found so far.
         *
         * Initially, no complete path has been found.
         */
        int[] bestDiceRolls = {Integer.MAX_VALUE};

        dfsExploreAllPaths(
                1,
                0,
                totalSquares,
                resolvedDestination,
                visitedOnCurrentPath,
                bestDiceRolls
        );

        return bestDiceRolls[0] == Integer.MAX_VALUE
                ? -1
                : bestDiceRolls[0];
    }


    /**
     * Recursive DFS helper.
     *
     * currentSquare:
     *      Square where we are currently positioned.
     *
     * diceRollsUsed:
     *      Number of dice rolls taken so far.
     *
     * visitedOnCurrentPath:
     *      Prevents revisiting a square within the current recursive path.
     *
     * bestDiceRolls:
     *      Best complete path found so far.
     */
    private void dfsExploreAllPaths(
            int currentSquare,
            int diceRollsUsed,
            int totalSquares,
            int[] resolvedDestination,
            boolean[] visitedOnCurrentPath,
            int[] bestDiceRolls
    ) {

        /*
         * BASE CASE:
         *
         * Destination reached.
         *
         * Update the minimum answer.
         */
        if (currentSquare == totalSquares) {

            bestDiceRolls[0] = Math.min(
                    bestDiceRolls[0],
                    diceRollsUsed
            );

            return;
        }

        /*
         * PRUNING:
         *
         * If the current path has already used at least as many rolls
         * as our best known complete path, it cannot improve the answer.
         */
        if (diceRollsUsed >= bestDiceRolls[0]) {
            return;
        }

        /*
         * Try every possible dice result.
         */
        for (int diceValue = 1; diceValue <= 6; diceValue++) {

            int landingSquare = currentSquare + diceValue;

            /*
             * The dice cannot take us beyond the final square.
             */
            if (landingSquare > totalSquares) {
                break;
            }

            /*
             * Apply at most one snake/ladder.
             *
             * This lookup does not recursively follow another portal.
             */
            int nextSquare = resolvedDestination[landingSquare];

            /*
             * Skip cycles in the current recursive path.
             */
            if (visitedOnCurrentPath[nextSquare]) {
                continue;
            }

            /*
             * Mark before recursion.
             */
            visitedOnCurrentPath[nextSquare] = true;

            /*
             * One dice roll has been used.
             */
            dfsExploreAllPaths(
                    nextSquare,
                    diceRollsUsed + 1,
                    totalSquares,
                    resolvedDestination,
                    visitedOnCurrentPath,
                    bestDiceRolls
            );

            /*
             * BACKTRACK:
             *
             * Allow another independent path to use this square.
             */
            visitedOnCurrentPath[nextSquare] = false;
        }
    }


    // =================================================================================
    // APPROACH 2: BFS - DISTANCE ARRAY
    // =================================================================================

    /**
     * BFS with a distance array.
     *
     * This is a clean graph shortest-path implementation.
     *
     * DATA STRUCTURES:
     *
     *      int[] distance
     *      Queue<Integer>
     *
     * Meaning:
     *
     *      distance[square] =
     *          Minimum dice rolls needed to reach this square.
     *
     *
     * INITIALIZATION:
     *
     *      distance[1] = 0
     *
     *      Every other square = -1
     *
     *
     * TRANSITION:
     *
     *      landingSquare = currentSquare + diceValue
     *
     *      nextSquare = resolvedDestination[landingSquare]
     *
     *      distance[nextSquare] =
     *          distance[currentSquare] + 1
     *
     *
     * IMPORTANT:
     *
     * Mark visited when ENQUEUING, not when DEQUEUING.
     *
     * A square enters the queue at most once.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      Distance array: O(V)
     *      Queue:          O(V)
     *
     *      Total: O(V) = O(n^2)
     */
    public int snakesAndLaddersBfsWithDistance(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        /*
         * -1 represents an unvisited square.
         *
         * A valid distance can be 0, 1, 2, ...
         */
        int[] distance = new int[totalSquares + 1];

        Arrays.fill(distance, -1);

        Queue<Integer> queue = new ArrayDeque<>();

        /*
         * Initial state:
         *
         *      Square = 1
         *      Dice rolls = 0
         */
        distance[1] = 0;

        queue.offer(1);

        while (!queue.isEmpty()) {

            int currentSquare = queue.poll();

            /*
             * We have reached the destination.
             *
             * BFS guarantees that its first discovered distance is optimal.
             */
            if (currentSquare == totalSquares) {
                return distance[currentSquare];
            }

            /*
             * Try every possible dice roll.
             */
            for (int diceValue = 1; diceValue <= 6; diceValue++) {

                int landingSquare = currentSquare + diceValue;

                /*
                 * Cannot go beyond the board.
                 */
                if (landingSquare > totalSquares) {
                    break;
                }

                /*
                 * Take at most one snake or ladder.
                 */
                int nextSquare = resolvedDestination[landingSquare];

                /*
                 * Already discovered?
                 */
                if (distance[nextSquare] != -1) {
                    continue;
                }

                /*
                 * We discovered this square for the first time.
                 *
                 * Add exactly one dice roll.
                 */
                distance[nextSquare] =
                        distance[currentSquare] + 1;

                /*
                 * Mark visited before enqueueing.
                 */
                queue.offer(nextSquare);
            }
        }

        /*
         * Queue is empty and destination was never reached.
         */
        return -1;
    }


    // =================================================================================
    // APPROACH 3: BFS - LEVEL ORDER TRAVERSAL
    // =================================================================================

    /**
     * BFS using level-order traversal.
     *
     * THIS IS THE RECOMMENDED INTERVIEW IMPLEMENTATION.
     *
     * Instead of storing distance for every square, we process the
     * queue level by level.
     *
     *
     * OBSERVATION:
     *
     * Every square in the current queue level requires the same number
     * of dice rolls to reach from square 1.
     *
     * Therefore, we maintain one variable:
     *
     *      diceRolls
     *
     * Initially:
     *
     *      diceRolls = 0
     *
     * After processing one complete level:
     *
     *      diceRolls++
     *
     *
     * HOW DOES queue.size() HELP?
     *
     *      int currentLevelSize = queue.size();
     *
     * It captures exactly how many squares belong to the current level.
     *
     * During this level, we may add new squares to the queue.
     *
     * They belong to the next level, not the current one.
     *
     * Therefore, we process only currentLevelSize elements.
     *
     *
     * EXAMPLE:
     *
     *      Level 0: Square 1
     *      Level 1: All squares reachable using one roll
     *      Level 2: All squares reachable using two rolls
     *      Level 3: All squares reachable using three rolls
     *
     * When the destination is found at Level 3:
     *
     *      Answer = 3
     *
     *
     * IMPORTANT:
     *
     * Unlike the previous binary-matrix problem, we start with:
     *
     *      diceRolls = 0
     *
     * Because the number of dice rolls is the number of EDGES traversed.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      O(V) = O(n^2)
     */
    public int snakesAndLaddersBfsLevelOrder(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        /*
         * A boolean array is sufficient for tracking visited squares.
         */
        boolean[] visited = new boolean[totalSquares + 1];

        Queue<Integer> queue = new ArrayDeque<>();

        /*
         * Start at square 1.
         */
        queue.offer(1);

        visited[1] = true;

        /*
         * Starting position requires zero dice rolls.
         */
        int diceRolls = 0;

        while (!queue.isEmpty()) {

            /*
             * Capture the size of the current level.
             *
             * New elements inserted during this loop will be processed
             * only in the next iteration of the while loop.
             */
            int currentLevelSize = queue.size();

            /*
             * Process all squares reachable with exactly diceRolls
             * dice rolls, considering their shortest known routes.
             */
            for (int index = 0; index < currentLevelSize; index++) {

                int currentSquare = queue.poll();

                /*
                 * If we reach the destination at the current level,
                 * the current diceRolls value is the shortest answer.
                 */
                if (currentSquare == totalSquares) {
                    return diceRolls;
                }

                /*
                 * Simulate all possible dice results.
                 */
                for (int diceValue = 1; diceValue <= 6; diceValue++) {

                    int landingSquare = currentSquare + diceValue;

                    /*
                     * Cannot move beyond n*n.
                     */
                    if (landingSquare > totalSquares) {
                        break;
                    }

                    /*
                     * Apply at most one snake or ladder.
                     */
                    int nextSquare = resolvedDestination[landingSquare];

                    /*
                     * If we have already reached this square,
                     * a new route cannot improve its BFS distance.
                     */
                    if (visited[nextSquare]) {
                        continue;
                    }

                    /*
                     * Mark visited before enqueueing.
                     *
                     * This prevents multiple paths from inserting
                     * the same square into the queue.
                     */
                    visited[nextSquare] = true;

                    queue.offer(nextSquare);
                }
            }

            /*
             * We finished processing one entire BFS level.
             *
             * All newly enqueued squares require one additional
             * dice roll compared with the previous level.
             */
            diceRolls++;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 4: BFS - PRIMITIVE ARRAY QUEUE
    // =================================================================================

    /**
     * Performance-oriented BFS.
     *
     * Same logic as level-order BFS, but instead of:
     *
     *      Queue<Integer>
     *
     * we use:
     *
     *      int[] queue
     *
     *
     * WHY?
     *
     * Integer is an object type.
     *
     * Queue<Integer> involves boxing primitive int values into Integer
     * references.
     *
     * Using a primitive int[]:
     *
     *      - Avoids Integer boxing.
     *      - Avoids queue-node object overhead.
     *      - Gives predictable array-based storage.
     *
     *
     * WHY IS AN ARRAY OF SIZE totalSquares ENOUGH?
     *
     * Because every square is inserted at most once.
     *
     * There are exactly totalSquares possible states.
     *
     *
     * QUEUE VARIABLES:
     *
     *      queueHead:
     *          Index of the next element to remove.
     *
     *      queueTail:
     *          Index where the next element is inserted.
     *
     *      Current queue size:
     *
     *          queueTail - queueHead
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      O(n^2)
     *
     * This is a useful optimization, but the ArrayDeque solution
     * is often easier to communicate during an interview.
     */
    public int snakesAndLaddersBfsPrimitiveQueue(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        /*
         * Each square enters the queue at most once.
         */
        int[] queue = new int[totalSquares];

        boolean[] visited = new boolean[totalSquares + 1];

        int queueHead = 0;
        int queueTail = 0;

        /*
         * Enqueue starting square.
         */
        queue[queueTail++] = 1;

        visited[1] = true;

        int diceRolls = 0;

        while (queueHead < queueTail) {

            /*
             * Number of elements in the current level.
             */
            int currentLevelSize = queueTail - queueHead;

            for (int index = 0; index < currentLevelSize; index++) {

                int currentSquare = queue[queueHead++];

                if (currentSquare == totalSquares) {
                    return diceRolls;
                }

                for (int diceValue = 1; diceValue <= 6; diceValue++) {

                    int landingSquare = currentSquare + diceValue;

                    if (landingSquare > totalSquares) {
                        break;
                    }

                    int nextSquare = resolvedDestination[landingSquare];

                    if (visited[nextSquare]) {
                        continue;
                    }

                    visited[nextSquare] = true;

                    /*
                     * Every square is enqueued at most once.
                     *
                     * Therefore, queueTail cannot exceed totalSquares.
                     */
                    queue[queueTail++] = nextSquare;
                }
            }

            /*
             * Completed one BFS level.
             */
            diceRolls++;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 5: EXPLICIT GRAPH CONSTRUCTION + BFS
    // =================================================================================

    /**
     * Builds an explicit directed graph from the board.
     *
     * Every square is a vertex.
     *
     * Every possible dice roll creates a directed edge.
     *
     * For each current square:
     *
     *      for diceValue = 1 to 6:
     *
     *          landingSquare = currentSquare + diceValue
     *
     *          nextSquare = resolvedDestination[landingSquare]
     *
     *          adjacency[currentSquare].add(nextSquare)
     *
     *
     * WHY DO WE ALSO BUILD A REVERSE GRAPH?
     *
     * Bidirectional BFS needs to explore backwards from the destination.
     *
     * Because the graph is directed:
     *
     *      A -> B
     *
     * Does not imply:
     *
     *      B -> A
     *
     * Therefore, we maintain:
     *
     *      reverseAdjacency[B].add(A)
     *
     *
     * COMPLEXITIES:
     *
     *      Time: O(V + E)
     *      Space: O(V + E)
     *
     * For this problem:
     *
     *      E <= 6*V
     *
     * Therefore:
     *
     *      Time:  O(n^2)
     *      Space: O(n^2)
     */
    @SuppressWarnings("unchecked")
    private Graph buildGraph(
            int totalSquares,
            int[] resolvedDestination
    ) {

        /*
         * Java does not allow direct creation of generic arrays:
         *
         *      new List<Integer>[size]
         *
         * We create a wildcard array and perform one controlled cast.
         */
        List<Integer>[] adjacency =
                (List<Integer>[]) new List<?>[totalSquares + 1];

        List<Integer>[] reverseAdjacency =
                (List<Integer>[]) new List<?>[totalSquares + 1];

        /*
         * Initialize the adjacency lists.
         */
        for (int square = 0; square <= totalSquares; square++) {

            adjacency[square] = new ArrayList<>();
            reverseAdjacency[square] = new ArrayList<>();
        }

        /*
         * The final square does not need outgoing edges.
         */
        for (int currentSquare = 1;
             currentSquare < totalSquares;
             currentSquare++) {

            /*
             * Generate up to six outgoing transitions.
             */
            for (int diceValue = 1; diceValue <= 6; diceValue++) {

                int landingSquare = currentSquare + diceValue;

                if (landingSquare > totalSquares) {
                    break;
                }

                /*
                 * Resolve at most one snake or ladder.
                 */
                int nextSquare = resolvedDestination[landingSquare];

                /*
                 * Original directed edge:
                 *
                 *      currentSquare -> nextSquare
                 */
                adjacency[currentSquare].add(nextSquare);

                /*
                 * Reverse directed edge:
                 *
                 *      nextSquare -> currentSquare
                 */
                reverseAdjacency[nextSquare].add(currentSquare);
            }
        }

        return new Graph(adjacency, reverseAdjacency);
    }


    /**
     * BFS on the explicitly constructed graph.
     *
     * This separates graph construction and traversal.
     *
     * We use the distance-array implementation.
     *
     * TIME:
     *
     *      Graph construction: O(V + E)
     *      BFS:                O(V + E)
     *
     *      Total: O(V + E) = O(n^2)
     *
     * SPACE:
     *
     *      Graph:   O(V + E)
     *      Visited: O(V)
     *      Queue:   O(V)
     *
     *      Total: O(V + E) = O(n^2)
     */
    public int snakesAndLaddersExplicitGraphBfs(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        Graph graph = buildGraph(
                totalSquares,
                resolvedDestination
        );

        int[] distance = new int[totalSquares + 1];

        Arrays.fill(distance, -1);

        Queue<Integer> queue = new ArrayDeque<>();

        distance[1] = 0;

        queue.offer(1);

        while (!queue.isEmpty()) {

            int currentSquare = queue.poll();

            if (currentSquare == totalSquares) {
                return distance[currentSquare];
            }

            /*
             * Every item in adjacency[currentSquare] represents
             * one possible dice roll from currentSquare.
             */
            for (int nextSquare : graph.adjacency()[currentSquare]) {

                /*
                 * Already visited.
                 */
                if (distance[nextSquare] != -1) {
                    continue;
                }

                /*
                 * One graph edge = one dice roll.
                 */
                distance[nextSquare] =
                        distance[currentSquare] + 1;

                queue.offer(nextSquare);
            }
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 6: BIDIRECTIONAL BFS
    // =================================================================================

    /**
     * Bidirectional BFS on the directed graph.
     *
     * This is an optional graph-search optimization.
     *
     *
     * TWO SEARCHES:
     *
     *      Forward:
     *
     *          Start at square 1.
     *          Use original adjacency lists.
     *
     *      Backward:
     *
     *          Start at square n*n.
     *          Use reverse adjacency lists.
     *
     *
     * DISTANCE ARRAYS:
     *
     *      distanceFromStart[square]:
     *          Minimum number of dice rolls from square 1 to square.
     *
     *      distanceToDestination[square]:
     *          Minimum number of edges from square to n*n in the
     *          original graph.
     *
     * The second distance is calculated by BFS over the reverse graph.
     *
     *
     * MEETING CONDITION:
     *
     * If both searches have discovered square X:
     *
     *      answer = distanceFromStart[X]
     *             + distanceToDestination[X]
     *
     *
     * WHY IS THERE NO -1?
     *
     * These arrays count DICE ROLLS / GRAPH EDGES.
     *
     * They do not count visited squares.
     *
     * Therefore, the two path segments share no edge or roll that
     * needs to be subtracted.
     *
     *
     * WHY MUST WE USE THE REVERSE GRAPH?
     *
     * Because snakes and ladders make the graph directed.
     *
     * Suppose:
     *
     *      10 -> 4
     *
     * In the reverse graph:
     *
     *      reverse[4] contains 10.
     *
     * Starting from the destination and following reverse edges
     * discovers all squares that can eventually reach the destination.
     *
     *
     * WHY EXPAND THE SMALLER FRONTIER?
     *
     * We choose the queue with fewer entries and expand its entire
     * current level.
     *
     * This aims to reduce the amount of exploration.
     *
     *
     * IMPORTANT:
     *
     * Each side has its own distance array.
     *
     * Do not use one global diceRolls variable for both sides.
     *
     * A global level counter would not represent the distance
     * from either endpoint when the two searches alternate.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) worst case.
     *
     *      O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      Graph:             O(V + E)
     *      Two distance arrays: O(V)
     *      Two queues:          O(V)
     *
     *      Total: O(V + E) = O(n^2)
     */
    public int snakesAndLaddersBidirectionalBfs(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        /*
         * We need both original and reversed edges.
         */
        Graph graph = buildGraph(
                totalSquares,
                resolvedDestination
        );

        /*
         * Forward and backward BFS queues.
         */
        Queue<Integer> forwardQueue = new ArrayDeque<>();
        Queue<Integer> backwardQueue = new ArrayDeque<>();

        /*
         * -1 means not visited from that search direction.
         *
         * Distances represent dice rolls.
         */
        int[] distanceFromStart = new int[totalSquares + 1];

        int[] distanceToDestination = new int[totalSquares + 1];

        Arrays.fill(distanceFromStart, -1);
        Arrays.fill(distanceToDestination, -1);

        /*
         * Forward search begins at square 1.
         */
        forwardQueue.offer(1);
        distanceFromStart[1] = 0;

        /*
         * Backward search begins at the destination.
         */
        backwardQueue.offer(totalSquares);
        distanceToDestination[totalSquares] = 0;

        while (!forwardQueue.isEmpty() && !backwardQueue.isEmpty()) {

            int answer;

            /*
             * Expand the smaller current frontier.
             *
             * It is important that the helper expands the COMPLETE level.
             */
            if (forwardQueue.size() <= backwardQueue.size()) {

                answer = expandOneBidirectionalLevel(
                        forwardQueue,
                        graph.adjacency(),
                        distanceFromStart,
                        distanceToDestination
                );

            } else {

                answer = expandOneBidirectionalLevel(
                        backwardQueue,
                        graph.reverseAdjacency(),
                        distanceToDestination,
                        distanceFromStart
                );
            }

            if (answer != -1) {
                return answer;
            }
        }

        return -1;
    }


    /**
     * Expands one complete BFS level from one side of a bidirectional search.
     *
     * frontier:
     *      Queue belonging to the side being expanded.
     *
     * ownAdjacency:
     *      Original adjacency for the forward side.
     *      Reverse adjacency for the backward side.
     *
     * ownDistance:
     *      Distances from this side.
     *
     * otherDistance:
     *      Distances discovered from the opposite side.
     *
     * Returns:
     *
     *      Combined shortest distance if the searches meet.
     *      -1 otherwise.
     */
    private int expandOneBidirectionalLevel(
            Queue<Integer> frontier,
            List<Integer>[] ownAdjacency,
            int[] ownDistance,
            int[] otherDistance
    ) {

        /*
         * Capture exactly one level.
         */
        int currentLevelSize = frontier.size();

        for (int index = 0; index < currentLevelSize; index++) {

            int currentSquare = frontier.poll();

            /*
             * Explore all outgoing edges for the current direction.
             */
            for (int nextSquare : ownAdjacency[currentSquare]) {

                /*
                 * Already visited by this side.
                 */
                if (ownDistance[nextSquare] != -1) {
                    continue;
                }

                /*
                 * Distance from the current search direction.
                 */
                ownDistance[nextSquare] =
                        ownDistance[currentSquare] + 1;

                /*
                 * Did the opposite search already discover this square?
                 */
                if (otherDistance[nextSquare] != -1) {

                    /*
                     * Both distances count graph edges / dice rolls.
                     */
                    return ownDistance[nextSquare]
                            + otherDistance[nextSquare];
                }

                /*
                 * Continue searching.
                 */
                frontier.offer(nextSquare);
            }
        }

        return -1;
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
     * Use a min-heap to process the square with the smallest known
     * number of dice rolls.
     *
     * Maintain:
     *
     *      distance[square]
     *
     * Priority queue:
     *
     *      PriorityQueue<DijkstraState>
     *
     * Every edge represents one dice roll:
     *
     *      candidateDistance = currentDistance + 1
     *
     *
     * STALE ENTRIES:
     *
     * A square might have multiple entries in a lazy priority queue.
     *
     * When we remove an entry, check:
     *
     *      current.diceRolls() != distance[current.square()]
     *
     * If true, this is an outdated entry.
     *
     *
     * WHY DOES DIJKSTRA WORK?
     *
     * All edges are non-negative.
     *
     * Once the destination is removed from the min-heap with its
     * current best distance, the shortest distance is finalized.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O((V + E) log V)
     *
     *      Since E = O(V):
     *
     *      O(V log V)
     *
     *      O(n^2 log n)
     *
     * SPACE COMPLEXITY:
     *
     *      Distance array: O(V)
     *      Priority queue: O(E) in a lazy implementation.
     *      Graph: O(V + E)
     *
     *      Total: O(V + E) = O(n^2)
     *
     *
     * WHY NOT THE FINAL SOLUTION?
     *
     * All dice-roll edges have weight 1.
     *
     * BFS is simpler and faster for this particular graph.
     */
    public int snakesAndLaddersDijkstra(int[][] board) {

        if (!isValidBoard(board)) {
            return -1;
        }

        int totalSquares = board.length * board.length;

        int[] resolvedDestination = buildResolvedDestinations(board);

        Graph graph = buildGraph(
                totalSquares,
                resolvedDestination
        );

        /*
         * Infinity means that the square has not been reached yet.
         */
        int[] distance = new int[totalSquares + 1];

        Arrays.fill(distance, Integer.MAX_VALUE);

        /*
         * Min-heap ordered by number of dice rolls.
         *
         * The square is used as a tie-breaker for deterministic ordering.
         */
        Comparator<DijkstraState> comparator =
                Comparator.comparingInt(DijkstraState::diceRolls)
                        .thenComparingInt(DijkstraState::square);

        PriorityQueue<DijkstraState> minHeap =
                new PriorityQueue<>(comparator);

        /*
         * Starting square requires zero rolls.
         */
        distance[1] = 0;

        minHeap.offer(
                new DijkstraState(1, 0)
        );

        while (!minHeap.isEmpty()) {

            DijkstraState currentState = minHeap.poll();

            int currentSquare = currentState.square();

            int currentDiceRolls = currentState.diceRolls();

            /*
             * Ignore stale heap entries.
             */
            if (currentDiceRolls != distance[currentSquare]) {
                continue;
            }

            /*
             * Destination removed from the min-heap:
             *
             * Its shortest distance is finalized.
             */
            if (currentSquare == totalSquares) {
                return currentDiceRolls;
            }

            /*
             * Explore every possible next square.
             *
             * Each edge costs exactly one dice roll.
             */
            for (int nextSquare : graph.adjacency()[currentSquare]) {

                int candidateDistance = currentDiceRolls + 1;

                /*
                 * Relaxation.
                 *
                 * Update only when we find a better path.
                 */
                if (candidateDistance < distance[nextSquare]) {

                    distance[nextSquare] = candidateDistance;

                    minHeap.offer(
                            new DijkstraState(
                                    nextSquare,
                                    candidateDistance
                            )
                    );
                }
            }
        }

        return -1;
    }


    // =================================================================================
    // RECOMMENDED LEETCODE ENTRY POINT
    // =================================================================================

    /**
     * LeetCode expected method signature.
     *
     * We use level-order BFS.
     *
     * WHY THIS IS THE BEST STANDARD INTERVIEW ANSWER:
     *
     *      1. The problem asks for the shortest number of dice rolls.
     *      2. Each dice roll has equal cost.
     *      3. The resulting graph is unweighted.
     *      4. BFS finds shortest paths in unweighted graphs.
     *      5. Every square is discovered at most once.
     *      6. Every square has at most six outgoing transitions.
     *      7. No priority queue is necessary.
     *      8. We do not need to construct an explicit graph.
     *
     * FINAL COMPLEXITIES:
     *
     *      V = n*n
     *      E <= 6*V
     *
     *      Time:  O(V + E) = O(n^2)
     *      Space: O(V)     = O(n^2)
     */
    public int snakesAndLadders(int[][] board) {

        return snakesAndLaddersBfsLevelOrder(board);
    }


    // =================================================================================
    // 11. EXAMPLES AND EDGE CASES
    // =================================================================================

    /*
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 1: ORIGINAL LEETCODE EXAMPLE
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      int[][] board = {
     *          {-1, -1, -1, -1, -1, -1},
     *          {-1, -1, -1, -1, -1, -1},
     *          {-1, -1, -1, -1, -1, -1},
     *          {-1, 35, -1, -1, 13, -1},
     *          {-1, -1, -1, -1, -1, -1},
     *          {-1, 15, -1, -1, -1, -1}
     *      };
     *
     * Output:
     *
     *      4
     *
     * Explanation:
     *
     *      1 -> 2  -> 15
     *      15 -> 17 -> 13
     *      13 -> 14 -> 35
     *      35 -> 36
     *
     *      Total dice rolls = 4.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 2: DIRECT DESTINATION
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      int[][] board = {
     *          {-1, -1},
     *          {-1,  3}
     *      };
     *
     * Output:
     *
     *      1
     *
     * Explanation:
     *
     *      n = 2
     *      destination = 4
     *
     *      From square 1, we can roll a 3 and directly reach square 4.
     *
     *      Only one dice roll is required.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 3: NO SNAKES OR LADDERS
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      int[][] board = {
     *          {-1, -1},
     *          {-1, -1}
     *      };
     *
     * Output:
     *
     *      1
     *
     * Explanation:
     *
     *      There are four squares.
     *
     *      From square 1, we can directly roll a 3 and reach square 4.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 4: CONSECUTIVE SNAKES/LADDERS - ONLY ONE IS FOLLOWED
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      int[][] board = {
     *          {-1,  4},
     *          {-1,  3}
     *      };
     *
     * Explanation:
     *
     *      n = 2
     *
     *      Square 2 -> 3
     *      Square 3 -> 4
     *
     *      From square 1, choose square 2.
     *
     *      We follow:
     *
     *          1 -> 2 -> 3
     *
     *      We STOP at square 3.
     *
     *      We do not follow the second ladder to square 4 during
     *      the same dice roll.
     *
     *      However, in this example, we could also directly choose
     *      square 4 from square 1.
     *
     *      Answer = 1.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 5: SNAKES TAKING US BACKWARDS
     * ---------------------------------------------------------------------------------
     *
     * A snake may take us to a smaller square number.
     *
     * Example transition:
     *
     *      15 -> 4
     *
     * This is perfectly valid.
     *
     * Our graph must allow edges that move both forwards and backwards.
     *
     * This is also why we cannot assume the graph is a DAG.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 6: CYCLES
     * ---------------------------------------------------------------------------------
     *
     * Suppose different snakes/ladders create:
     *
     *      3 -> 10
     *      11 -> 4
     *
     * Depending on the available dice rolls, we may have:
     *
     *      2 -> 10 -> 4 -> ...
     *
     * Or transitions that bring us back to previously visited squares.
     *
     * BFS handles cycles using the visited array.
     *
     * DFS brute force handles them using visitedOnCurrentPath.
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 7: DESTINATION UNREACHABLE
     * ---------------------------------------------------------------------------------
     *
     * A board may contain snakes and ladders that prevent reaching
     * the final square.
     *
     * BFS explores every reachable state.
     *
     * If the queue becomes empty before reaching n*n:
     *
     *      return -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 8: NULL INPUT
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      null
     *
     * Output:
     *
     *      -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 9: EMPTY INPUT
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      new int[0][0]
     *
     * Output:
     *
     *      -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 10: NON-SQUARE BOARD
     * ---------------------------------------------------------------------------------
     *
     * Input:
     *
     *      int[][] board = {
     *          {-1, -1, -1},
     *          {-1, -1}
     *      };
     *
     * Output:
     *
     *      -1
     *
     *
     * ---------------------------------------------------------------------------------
     * EXAMPLE 11: INVALID DESTINATION VALUE
     * ---------------------------------------------------------------------------------
     *
     * For n = 2, there are only four squares.
     *
     * A board entry of 5 is invalid.
     *
     * Output:
     *
     *      -1
     *
     *
     * =================================================================================
     * IMPORTANT EDGE-CASE CHECKLIST
     * =================================================================================
     *
     *      [x] Null board.
     *      [x] Empty board.
     *      [x] Null row.
     *      [x] Non-square matrix.
     *      [x] Invalid board values.
     *      [x] Starting square cannot contain a snake or ladder.
     *      [x] Destination square cannot contain a snake or ladder.
     *      [x] No snakes or ladders.
     *      [x] One direct dice roll to destination.
     *      [x] Ladder moves us forward.
     *      [x] Snake moves us backward.
     *      [x] Consecutive snakes/ladders.
     *      [x] Only one snake/ladder per roll.
     *      [x] Cyclic transitions.
     *      [x] Multiple dice choices reach the same square.
     *      [x] Unreachable destination.
     *      [x] Do not overshoot the final square.
     *
     *
     * =====================================================================================
     * 12. INTERVIEW REASONING: HOW TO RECOGNIZE THIS PATTERN
     * =====================================================================================
     *
     * INTERVIEW QUESTION:
     *
     *      Find the minimum number of dice rolls required to reach
     *      the final square.
     *
     *
     * STEP 1: Identify the state.
     *
     *      Current square number.
     *
     *      The future possibilities depend only on the current square.
     *
     *
     * STEP 2: Identify possible transitions.
     *
     *      From each square, we have at most six possible dice outcomes.
     *
     *      Each outcome may be followed by one forced snake/ladder move.
     *
     *
     * STEP 3: Identify the transition cost.
     *
     *      Every dice roll costs exactly 1.
     *
     *
     * STEP 4: Identify the requirement.
     *
     *      We need the minimum cost from square 1 to square n*n.
     *
     *
     * STEP 5: Choose the algorithm.
     *
     *      Unweighted graph + shortest path = BFS.
     *
     *
     * STEP 6: Explain why BFS is optimal.
     *
     *      BFS explores paths in increasing number of edges.
     *
     *      Each edge represents one dice roll.
     *
     *      Therefore, the first time we reach square n*n, the number
     *      of dice rolls is minimal.
     *
     *
     * STEP 7: Explain complexity.
     *
     *      V = n*n
     *
     *      Each vertex has at most six outgoing edges.
     *
     *      E <= 6*V
     *
     *      Time:
     *
     *          O(V + E) = O(n^2)
     *
     *      Space:
     *
     *          O(V) = O(n^2)
     *
     *
     * =====================================================================================
     * 13. USEFUL GRAPH PATTERN COMPARISON
     * =====================================================================================
     *
     * PROBLEM REQUIREMENT                         ALGORITHM
     * ----------------------------------------------------------------
     *
     * Shortest path in unweighted graph           BFS
     *
     * Shortest path in unweighted directed graph  BFS
     *
     * Shortest path with weights 0 and 1          0-1 BFS
     *
     * Shortest path with non-negative weights     Dijkstra
     *
     * Shortest path with negative weights         Bellman-Ford
     *
     * All-pairs shortest paths                    Floyd-Warshall
     *
     * Single-target search with a useful
     * admissible heuristic                        A*
     *
     * Shortest path in an appropriate
     * single-source/single-target graph           Bidirectional BFS
     *
     * Reachability / connected components         DFS or BFS
     *
     *
     * FOR SNAKES AND LADDERS:
     *
     *      Unweighted directed graph
     *              |
     *              v
     *             BFS
     *
     *
     * =====================================================================================
     * 14. FINAL INTERVIEW RECOMMENDATION
     * =====================================================================================
     *
     * PROPOSE IN THIS ORDER:
     *
     * 1. Explain the graph representation.
     *
     *      Squares are vertices.
     *      Dice outcomes are directed edges.
     *      Snakes/ladders are resolved before defining the destination state.
     *
     * 2. Explain why the graph is unweighted.
     *
     *      Every dice roll costs exactly one.
     *
     * 3. Propose BFS.
     *
     *      It guarantees the minimum number of dice rolls.
     *
     * 4. Explain the square-to-coordinate conversion.
     *
     *      This is the most error-prone implementation detail.
     *
     * 5. Explain the one-teleport rule.
     *
     *      Never chain multiple snakes/ladders in one dice roll.
     *
     * 6. Explain visited handling.
     *
     *      Mark visited when enqueueing.
     *
     * 7. State complexity.
     *
     *      Time:  O(n^2)
     *      Space: O(n^2)
     *
     *
     * FINAL TAKEAWAY:
     *
     *      Snakes and Ladders is essentially a shortest-path problem
     *      disguised as a board-game simulation.
     *
     *      The important skill is converting the game rules into
     *      graph vertices and edges.
     *
     *      Once the graph is correctly modeled, BFS solves the problem.
     *
     *      The two details to master are:
     *
     *          1. Boustrophedon square-to-matrix conversion.
     *          2. Applying exactly one snake or ladder per dice roll.
     *
     *      Optimal standard solution:
     *
     *          Algorithm: BFS
     *          Time:      O(n^2)
     *          Space:     O(n^2)
     */
}
