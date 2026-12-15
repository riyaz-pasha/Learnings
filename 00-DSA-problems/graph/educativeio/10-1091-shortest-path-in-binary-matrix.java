import java.util.ArrayDeque;
import java.util.Queue;

/*
 * ==========================================================================================
 *            SHORTEST PATH IN BINARY MATRIX: THE REASONING JOURNEY
 * ==========================================================================================
 *
 * 1. THE ESSENCE AND THE BINDING CONSTRAINT
 * ------------------------------------------------------------------------------------------
 * What is actually being asked?
 * We are navigating a grid from top-left (0,0) to bottom-right (N-1, N-1). We can move in
 * 8 directions. We can only step on 0s. We need the MINIMUM number of steps.
 *
 * The binding constraint:
 * N is up to 100. This means the grid has up to 10,000 cells. While that sounds small,
 * the number of possible *paths* through 10,000 cells branching in 8 directions is
 * astronomically huge (exponential). Any algorithm that tries to explore "every possible
 * path" to find the shortest one will completely freeze on a grid this size.
 *
 *
 * 2. THE NATURAL TRY: BRUTE FORCE (DEPTH-FIRST SEARCH)
 * ------------------------------------------------------------------------------------------
 * What would I naturally try?
 * "I need to find a path. I'll start at (0,0), try going in a valid direction, and keep
 * walking. If I hit a dead end, I'll backtrack and try another direction. If I reach the
 * end, I'll write down how many steps it took. I'll do this for EVERY path and just pick
 * the smallest number."
 *
 * Why does it work?
 * It literally checks every possible way to reach the destination without looping.
 *
 * Why is it too slow?
 * Consider a completely empty 10x10 grid. From almost every cell, you have 7 valid options
 * (excluding the one you just came from). You will wander in zig-zags, spirals, and loops
 * before finally stumbling into the target. The time complexity is roughly O(8^(N^2)).
 *
 * What work is being repeated?
 * Imagine exploring a path that takes 50 zig-zag steps to reach cell (5,5), and then exploring
 * all possible paths from (5,5) to the end. Later, you find a straight line that reaches
 * (5,5) in just 7 steps. You will once again explore ALL possible paths from (5,5) to the end!
 * We are repeatedly exploring the grid from the same intermediate cells.
 *
 *
 * 3. THE PIVOT: DISCOVERING THE OPTIMAL APPROACH
 * ------------------------------------------------------------------------------------------
 * What property/observation removes that bottleneck?
 * The key property is that EVERY STEP COSTS EXACTLY 1.
 *
 * Think about dropping a stone in a calm pond. The ripples expand outward in perfect circles.
 * The ripple doesn't reach a point 5 meters away, then suddenly jump back to a point 2 meters
 * away. It expands uniformly.
 *
 * The Question to ask yourself:
 * "Since all steps cost the same, what if I explore all paths of length 1, then all paths
 * of length 2, and so on? What does that guarantee?"
 *
 * The Correctness Intuition:
 * If I expand outward uniformly (length 1, length 2, length 3...), the VERY FIRST TIME my
 * search touches a cell, it is mathematically impossible for there to be a shorter path to
 * that cell. Why? Because if there were a shorter path, my expanding ripple would have
 * touched it during an earlier step!
 *
 * How does this lead to the next approach?
 * Because the first time we touch a cell is guaranteed to be the shortest path to it,
 * we NEVER need to process a cell more than once. When we visit a cell, we mark it "visited".
 * If we see it again via another path, we just ignore it.
 * This drops our work from "exploring all paths" (Exponential) to "looking at each cell once"
 * (Linear relative to the grid size, O(N^2)).
 *
 * This level-by-level expansion is the essence of Breadth-First Search (BFS).
 *
 *
 * 4. TEMPTING WRONG APPROACHES & PITFALLS
 * ------------------------------------------------------------------------------------------
 * Pitfall 1: DFS with Memoization.
 * "I'll just use DFS but cache the shortest path from each cell!"
 * Why it fails: DFS memoization works on Directed Acyclic Graphs (DAGs) like trees or grids
 * where you can only move Right and Down. But here, you can move in 8 directions. You create
 * cyclic dependencies (A depends on B, B depends on C, C depends on A). You can't easily
 * memoize an undirected graph without complex state management.
 *
 * Pitfall 2: Marking visited when POPPING from the queue, instead of when ADDING to it.
 * Why it fails: If you wait to mark a cell visited until you process it, multiple neighbors
 * might see the same cell as "unvisited" and add it to the queue simultaneously. Your queue
 * will explode with duplicate cells, causing an OutOfMemoryError or Time Limit Exceeded.
 * Always mark visited the MOMENT you put it in the queue.
 *
 *
 * 5. ASCII DIAGRAM & DRY RUN OF THE "RIPPLE"
 * ------------------------------------------------------------------------------------------
 * Grid:      Step 1:      Step 2:      Step 3:
 * S 0 0      1 . .        1 2 2        1 2 2
 * 0 1 0  ->  2 x .   ->   2 x 3   ->   2 x 3
 * 0 0 E      2 . .        2 3 .        2 3 4(E)
 * (S=Start, E=End, x=Obstacle, numbers=distance)
 *
 * Notice how the wave of numbers flows around the obstacle. The moment we write '4'
 * on the target cell, we are done. We don't even need to explore the rest of the grid.
 *
 *
 * 6. INTERVIEW SCRIPT: TALKING IT OUT
 * ------------------------------------------------------------------------------------------
 * YOU: "Since we're looking for the shortest path in a grid where every move has the same
 * weight (1 step), this is a classic unweighted shortest-path problem. A Depth-First Search
 * would explore paths blindly and exponentially re-evaluate cells. Instead, I want to use
 * a Breadth-First Search. By exploring level-by-level, the first time we reach the bottom
 * right, we are mathematically guaranteed it's the shortest path."
 *
 * INTERVIEWER: "Makes sense. How will you track visited cells?"
 *
 * YOU: "I could use an N x N boolean array. But if I'm allowed to modify the input grid,
 * I can just flip the 0s to 1s as I visit them to save O(N^2) space. Let's assume for
 * cleanliness and immutability I'll use a visited array, or I can do it in-place. Which
 * do you prefer?" (Always ask before mutating input!)
 *
 *
 * 7. FOLLOW-UPS YOU MIGHT GET
 * ------------------------------------------------------------------------------------------
 * Q: What if some cells are "muddy" and cost 3 steps to cross instead of 1?
 * A: BFS no longer works because steps don't have uniform cost. We'd transition to
 *    Dijkstra's Algorithm, replacing our standard Queue with a PriorityQueue ordered by cost.
 *
 * Q: What if the grid is massive (10,000 x 10,000) and we just want to know if a path exists?
 * A: If the start and end are known, a Bi-directional BFS (searching from start and end
 *    simultaneously until they intersect) drastically cuts down the search space area.
 *    Alternatively, A* search using a heuristic (like Chebyshev distance for 8-way grids)
 *    would guide the search directly toward the target instead of expanding in all directions.
 *
 *
 * 8. THE REUSABLE PATTERN
 * ------------------------------------------------------------------------------------------
 * WHEN YOU SEE: "Shortest path", "Minimum steps", "Fewest operations"
 * AND: All moves/transitions have the SAME COST.
 * THINK: Breadth-First Search (BFS).
 * TRANSFERS TO:
 * - Word Ladder (shortest path between words changing one letter)
 * - Minimum Knight Moves (shortest path for a chess knight)
 * - Rotting Oranges (how long until all oranges rot - a multi-source BFS)
 */

public class ShortestPathBinaryMatrix {

    // 8 directions: Top-Left, Top, Top-Right, Left, Right, Bottom-Left, Bottom, Bottom-Right
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    /**
     * THE OPTIMAL APPROACH: BREADTH-FIRST SEARCH
     *
     * Complexity Analysis:
     * - Time Complexity: O(N^2). In the worst case, we visit every cell in the N x N grid
     *   exactly once. From each cell, we check 8 directions (constant time). So O(8 * N^2) -> O(N^2).
     * - Space Complexity: O(N^2). The Queue can hold at most O(N^2) elements (specifically,
     *   the maximum perimeter of the BFS wave, which scales with N). If we don't modify the
     *   input grid, a `visited` array also takes O(N^2).
     */
    public int shortestPathBinaryMatrix(int[][] grid) {
        int n = grid.length;

        // Base Case / Edge Case check:
        // If the start or end is blocked, it's impossible to traverse.
        if (grid[0][0] == 1 || grid[n - 1][n - 1] == 1) {
            return -1;
        }

        // We use an ArrayDeque for our Queue. It's faster than LinkedList for standard operations.
        // The array will store [row, col, current_path_length].
        Queue<int[]> queue = new ArrayDeque<>();

        // Start at top-left. The problem defines the starting cell as length 1.
        queue.offer(new int[]{0, 0, 1});

        // Mutating the grid to 1 serves as our "visited" set. This saves O(N^2) memory.
        // We mark it visited IMMEDIATELY upon putting it in the queue.
        grid[0][0] = 1;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int row = current[0];
            int col = current[1];
            int pathLength = current[2];

            // If we've reached the bottom-right corner, we are done.
            // Because this is BFS, we are mathematically guaranteed this is the shortest path.
            if (row == n - 1 && col == n - 1) {
                return pathLength;
            }

            // Explore all 8 adjacent neighbors (the "ripple" expanding)
            for (int[] dir : DIRECTIONS) {
                int nextRow = row + dir[0];
                int nextCol = col + dir[1];

                // Check boundaries and check if the cell is clear/unvisited (value 0)
                if (isValid(nextRow, nextCol, n) && grid[nextRow][nextCol] == 0) {

                    // CRITICAL: Mark visited immediately so other neighbors don't also add it
                    grid[nextRow][nextCol] = 1;

                    // Add the neighbor to the queue, incrementing the path length
                    queue.offer(new int[]{nextRow, nextCol, pathLength + 1});
                }
            }
        }

        // If the queue empties and we never reached (n-1, n-1), no path exists.
        return -1;
    }

    /**
     * Helper method to keep boundary checking clean.
     */
    private boolean isValid(int row, int col, int n) {
        return row >= 0 && row < n && col >= 0 && col < n;
    }

    /*
     * ==========================================================================================
     * SUMMARY & QUICK RECAP
     * ==========================================================================================
     * - CORE PATTERN: Shortest path on unweighted graph = BFS.
     * - KEY OBSERVATION: Expanding outward uniformly guarantees the first time we hit the target,
     *   it's the absolute shortest path, allowing us to never revisit cells.
     * - MEMORIZE VS UNDERSTAND: Don't memorize the while-loop; understand the "ripple" effect.
     *   If you understand the ripple, you will naturally know to use a Queue and track distances.
     * - MOST COMMON TRAP: Marking cells visited when POPPING them instead of when ADDING them.
     * - MENTAL TRIGGER: "Shortest path" + "Grid" = Queue + level-by-level search.
     */

    public static void main(String[] args) {
        ShortestPathBinaryMatrix solver = new ShortestPathBinaryMatrix();

        System.out.println("--- Testing Shortest Path in Binary Matrix ---");

        // Test 1: Simple clear path
        // 0 1
        // 1 0
        int[][] grid1 = {
                {0, 1},
                {1, 0}
        };
        // Expect 2 (Start (0,0) -> End (1,1) diagonally)
        System.out.println("Test 1 (Expected 2): " + solver.shortestPathBinaryMatrix(grid1));

        // Test 2: Blocked path
        // 0 0 0
        // 1 1 1
        // 0 0 0
        int[][] grid2 = {
                {0, 0, 0},
                {1, 1, 1},
                {0, 0, 0}
        };
        // Expect -1 (Wall blocks the way)
        System.out.println("Test 2 (Expected -1): " + solver.shortestPathBinaryMatrix(grid2));

        // Test 3: Winding path
        // 0 0 0
        // 0 1 0
        // 0 0 0
        int[][] grid3 = {
                {0, 0, 0},
                {0, 1, 0},
                {0, 0, 0}
        };
        // Expect 4
        System.out.println("Test 3 (Expected 4): " + solver.shortestPathBinaryMatrix(grid3));

        // Test 4: Edge case - Start is blocked
        int[][] grid4 = {
                {1, 0},
                {0, 0}
        };
        System.out.println("Test 4 (Expected -1): " + solver.shortestPathBinaryMatrix(grid4));

        // Test 5: Edge case - Grid is 1x1
        int[][] grid5 = {{0}};
        System.out.println("Test 5 (Expected 1): " + solver.shortestPathBinaryMatrix(grid5));
    }
}























































import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * LeetCode 1091 - Shortest Path in Binary Matrix
 *
 * =====================================================================================
 * PROBLEM STATEMENT
 * =====================================================================================
 *
 * Given an n x n binary matrix, find the length of the shortest clear path from:
 *
 *      START      = (0, 0)
 *      DESTINATION = (n - 1, n - 1)
 *
 * A cell is:
 *      0 -> Open cell. We can visit it.
 *      1 -> Blocked cell. We cannot visit it.
 *
 * Movement is allowed in all EIGHT directions:
 *
 *      (-1,-1)  (-1, 0)  (-1, 1)
 *      ( 0,-1)     X     ( 0, 1)
 *      ( 1,-1)  ( 1, 0)  ( 1, 1)
 *
 * A path length is the NUMBER OF VISITED CELLS, not the number of moves.
 *
 * For example:
 *
 *      grid = [
 *          [0, 1],
 *          [1, 0]
 *      ]
 *
 *      Path:
 *          (0,0) -> (1,1)
 *
 *      Number of visited cells = 2
 *      Answer = 2
 *
 *      Notice that diagonal movement is allowed even though the two adjacent
 *      orthogonal cells are blocked.
 *
 * Return:
 *      Shortest path length, if a path exists.
 *      -1, if no clear path exists.
 *
 *
 * =====================================================================================
 * CONSTRAINTS
 * =====================================================================================
 *
 *      1 <= n <= 100
 *      grid.length == grid[i].length
 *      grid[i][j] is either 0 or 1
 *
 *
 * =====================================================================================
 * IMPORTANT GRAPH MODELING
 * =====================================================================================
 *
 * Think of every OPEN cell as a graph vertex.
 *
 * Two vertices have an undirected edge between them if their cells are
 * adjacent in one of the eight directions.
 *
 * Let:
 *
 *      V = Number of vertices = Number of open cells <= n * n
 *      E = Number of edges
 *
 * Each cell has at most 8 neighbors.
 *
 * Therefore:
 *
 *      E <= 8 * V
 *
 * So:
 *
 *      E = O(V)
 *      V = O(n^2)
 *
 * The graph is:
 *
 *      1. Unweighted.
 *      2. Undirected.
 *      3. Sparse, because every vertex has at most 8 edges.
 *
 * MOST IMPORTANT OBSERVATION:
 *
 * Every movement has exactly the same cost: 1.
 *
 * Therefore, BFS is the natural shortest-path algorithm.
 *
 * BFS explores vertices level by level:
 *
 *      Level 0: Start cell
 *      Level 1: Cells reachable in one move
 *      Level 2: Cells reachable in two moves
 *      Level 3: Cells reachable in three moves
 *      ...
 *
 * The first time BFS reaches the destination, it has found a shortest path.
 *
 * We count the starting cell as distance 1, because the problem asks for
 * the number of visited cells rather than the number of edges.
 *
 *
 * =====================================================================================
 * APPROACH SUMMARY AND COMPLEXITIES
 * =====================================================================================
 *
 * Let:
 *
 *      V = n * n
 *      E = O(V)
 *      D = Number of vertices in a shortest path
 *
 * +------+-------------------------------+-------------------------+------------------+
 * | #    | Approach                      | Time Complexity         | Auxiliary Space  |
 * +------+-------------------------------+-------------------------+------------------+
 * | 1    | DFS - Brute Force              | O(8^V), upper bound      | O(V)             |
 * | 2    | Iterative Deepening DFS        | O(8^D), upper bound      | O(V + D)         |
 * | 3    | BFS - Distance Matrix          | O(V + E) = O(V)          | O(V)             |
 * | 4    | BFS - Level Order              | O(V + E) = O(V)          | O(V)             |
 * | 5    | BFS - In-place Visited         | O(V + E) = O(V)          | O(V)             |
 * | 6    | BFS - Flattened Primitive Queue | O(V + E) = O(V)          | O(V)             |
 * | 7    | Bidirectional BFS              | O(V + E) = O(V) worst   | O(V)             |
 * | 8    | Dijkstra                       | O((V+E) log V)           | O(V) for grid    |
 * | 9    | A* Search                      | O((V+E) log V) worst    | O(V) for grid    |
 * +------+-------------------------------+-------------------------+------------------+
 *
 * NOTE:
 *
 * The table uses V = n^2 as an upper bound. The actual graph may contain
 * fewer vertices because blocked cells are not vertices we can traverse.
 *
 * Since E = O(V) in this grid:
 *
 *      BFS:       O(V)       = O(n^2)
 *      Dijkstra:  O(V log V) = O(n^2 log n)
 *      A*:        O(V log V) = O(n^2 log n), worst case
 *
 *
 * =====================================================================================
 * HOW TO REASON ABOUT THIS PROBLEM IN AN INTERVIEW
 * =====================================================================================
 *
 * Step 1: Identify the graph.
 *
 *      Every open cell is a node.
 *      Every legal movement is an edge.
 *
 * Step 2: Identify edge weights.
 *
 *      Every movement costs exactly 1.
 *
 * Step 3: Identify the requirement.
 *
 *      We need the SHORTEST path.
 *
 * Step 4: Select the algorithm.
 *
 *      Unweighted graph + shortest path = BFS.
 *
 * Step 5: Handle the grid-specific details.
 *
 *      - Eight directions, not four.
 *      - Validate the start and destination.
 *      - Avoid visiting the same cell repeatedly.
 *      - Count the starting cell as distance 1.
 *      - Return -1 if the destination is unreachable.
 *
 *
 * =====================================================================================
 * INPUT VALIDATION POLICY USED IN THIS IMPLEMENTATION
 * =====================================================================================
 *
 * LeetCode guarantees a non-null, non-empty, square binary matrix.
 *
 * For completeness, the methods below also handle:
 *
 *      null grid                  -> -1
 *      empty grid                 -> -1
 *      null row                   -> -1
 *      non-square/ragged grid     -> -1
 *      values other than 0 or 1   -> -1
 *
 * This implementation returns -1 for invalid input because the required
 * LeetCode method returns an int and -1 is already its failure result.
 *
 * In a production API, throwing IllegalArgumentException for malformed input
 * may be a better contract because invalid input and unreachable destination
 * are different situations.
 *
 *
 * =====================================================================================
 * JAVA FEATURES USED
 * =====================================================================================
 *
 *      record:
 *          Lightweight immutable data carriers for queue and heap entries.
 *
 *      ArrayDeque:
 *          Efficient FIFO queue implementation. Prefer it over LinkedList
 *          for ordinary BFS queues.
 *
 *      PriorityQueue:
 *          Min-heap for Dijkstra and A*.
 *
 *      Comparator.comparingInt:
 *          Clean heap ordering without anonymous Comparator implementations.
 *
 *      Arrays.fill:
 *          Efficient initialization of primitive distance arrays.
 *
 * Collectors and Stream API are deliberately not used here.
 * They do not provide a meaningful advantage for grid traversal, where
 * direct loops are clearer and avoid unnecessary stream/boxing overhead.
 */
public class Solution {

    /*
     * All eight possible movements.
     *
     * Each pair represents:
     *
     *      {rowOffset, columnOffset}
     *
     * For example:
     *
     *      {-1, 0} -> Move one row up.
     *      { 1, 0} -> Move one row down.
     *      { 0,-1} -> Move one column left.
     *      { 0, 1} -> Move one column right.
     *      {-1,-1} -> Move diagonally up-left.
     *
     * IMPORTANT:
     *
     * Do not accidentally use only four directions.
     * This problem explicitly allows diagonal movement.
     */
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},           { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}
    };

    /*
     * A record is appropriate when we need a simple immutable data carrier.
     *
     * Instead of repeatedly creating and accessing int[] arrays:
     *
     *      new int[]{row, col}
     *
     * we can use:
     *
     *      new Cell(row, col)
     *
     * Access the values using:
     *
     *      cell.row()
     *      cell.col()
     *
     * Records are supported by modern Java versions, including Java 21 and 24.
     */
    private record Cell(int row, int col) {
    }

    /*
     * Dijkstra's priority queue entry.
     *
     * pathLength represents the number of visited cells from the start.
     */
    private record DijkstraState(
            int row,
            int col,
            int pathLength
    ) {
    }

    /*
     * A* priority queue entry.
     *
     * pathLength:
     *      Actual path length from the start to this cell.
     *
     * estimatedTotalLength:
     *      pathLength + estimated remaining moves.
     *
     * A* expands the entry with the smallest estimatedTotalLength first.
     */
    private record AStarState(
            int row,
            int col,
            int pathLength,
            int estimatedTotalLength
    ) {
    }


    // =================================================================================
    // COMMON VALIDATION AND HELPER METHODS
    // =================================================================================

    /**
     * Validates that the input is a non-empty square binary matrix.
     *
     * Time Complexity:  O(n^2)
     * Space Complexity: O(1)
     *
     * The validation cost does not change the asymptotic complexity of
     * the BFS, Dijkstra or A* solutions.
     */
    private static boolean isValidGrid(int[][] grid) {

        if (grid == null || grid.length == 0) {
            return false;
        }

        int n = grid.length;

        for (int[] row : grid) {

            if (row == null || row.length != n) {
                return false;
            }

            for (int cellValue : row) {

                if (cellValue != 0 && cellValue != 1) {
                    return false;
                }
            }
        }

        return true;
    }


    /**
     * Both endpoints must be open.
     *
     * We cannot start from a blocked cell.
     * We cannot finish on a blocked cell.
     */
    private static boolean areEndpointsOpen(int[][] grid) {

        int n = grid.length;

        return grid[0][0] == 0
                && grid[n - 1][n - 1] == 0;
    }


    /**
     * Checks whether a cell is inside the matrix.
     *
     * Valid row:
     *      0 <= row < n
     *
     * Valid column:
     *      0 <= col < n
     */
    private static boolean isInsideGrid(
            int row,
            int col,
            int n
    ) {

        return row >= 0
                && row < n
                && col >= 0
                && col < n;
    }


    /**
     * Returns the Chebyshev distance between two cells.
     *
     * For movement in eight directions, the minimum number of moves
     * in an obstacle-free grid is:
     *
     *      max(abs(row1 - row2), abs(col1 - col2))
     *
     * Example:
     *
     *      From (0, 0) to (4, 3):
     *
     *      Row difference    = 4
     *      Column difference = 3
     *
     *      Chebyshev distance = max(4, 3) = 4 moves.
     *
     * This is useful for A* and Iterative Deepening DFS.
     *
     * It is not the number of visited cells.
     * If we need a path length, the starting cell must also be counted.
     */
    private static int chebyshevDistance(
            int row1,
            int col1,
            int row2,
            int col2
    ) {

        return Math.max(
                Math.abs(row1 - row2),
                Math.abs(col1 - col2)
        );
    }


    // =================================================================================
    // APPROACH 1: DFS - BRUTE FORCE
    // =================================================================================

    /**
     * Brute-force DFS.
     *
     * METHOD:
     *
     * Explore every possible simple path from the starting cell to the
     * destination and keep the minimum path length.
     *
     * A simple path is a path that does not visit the same cell twice.
     *
     *
     * WHY DO WE NEED A VISITED ARRAY?
     *
     * Without visited:
     *
     *      (0,0) -> (0,1) -> (0,0) -> (0,1) -> ...
     *
     * DFS may keep going back and forth indefinitely.
     *
     * We therefore mark a cell before exploring it and unmark it after
     * returning from that recursive branch.
     *
     * This is BACKTRACKING.
     *
     *
     * REASONING:
     *
     * 1. Start at (0,0), with path length 1.
     * 2. Explore every valid unvisited neighbor.
     * 3. When destination is reached, update the minimum answer.
     * 4. Backtrack and explore other paths.
     * 5. Return the smallest path length found.
     *
     *
     * PRUNING:
     *
     * Suppose we have already discovered a path of length 8.
     *
     * If our current path has already reached length 8, extending it
     * cannot improve the answer.
     *
     * Therefore, stop exploring that branch.
     *
     *
     * WHY IS THIS NOT THE OPTIMAL SOLUTION?
     *
     * DFS does not explore paths in increasing order of length.
     *
     * It may discover a long path before discovering a shorter path.
     *
     * Consequently, it must continue exploring other possible paths
     * to establish that the minimum answer has been found.
     *
     *
     * EXAMPLE:
     *
     *      grid = [
     *          [0, 0, 0],
     *          [0, 0, 0],
     *          [0, 0, 0]
     *      ]
     *
     * DFS might first explore:
     *
     *      (0,0) -> (0,1) -> (0,2) -> (1,2) -> (2,2)
     *
     * Length = 5
     *
     * But a shorter path exists:
     *
     *      (0,0) -> (1,1) -> (2,2)
     *
     * Length = 3
     *
     * DFS has to explore alternatives to identify the minimum.
     *
     *
     * TIME COMPLEXITY:
     *
     * Let V = n * n.
     *
     * Every cell has at most 8 neighbors.
     *
     * A coarse upper bound on the number of explored paths is O(8^V).
     *
     * Therefore:
     *
     *      O(8^V)
     *
     * This is an exponential upper bound, not a tight count of the
     * number of simple paths in every grid.
     *
     * SPACE COMPLEXITY:
     *
     *      Visited matrix: O(V)
     *      Recursion stack: O(V)
     *
     *      Total: O(V)
     *
     * IMPORTANT:
     *
     * The recursion depth can reach O(n^2).
     * For large grids, this can cause StackOverflowError in Java.
     *
     * This is primarily an educational brute-force solution.
     * Do not propose it as the final solution when BFS is available.
     */
    public int shortestPathDfsBruteForce(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        boolean[][] visited = new boolean[n][n];

        /*
         * We use an array as a mutable integer holder.
         *
         * The recursive helper returns the best answer directly,
         * so a mutable holder is not strictly necessary here.
         *
         * We initialize the best answer to Integer.MAX_VALUE.
         */
        int bestPathLength = dfsFindMinimumPath(
                grid,
                visited,
                0,
                0,
                1,
                Integer.MAX_VALUE
        );

        return bestPathLength == Integer.MAX_VALUE
                ? -1
                : bestPathLength;
    }


    /**
     * Recursive DFS helper.
     *
     * currentPathLength:
     *      Number of cells visited on the current path.
     *
     * bestKnownPathLength:
     *      Best complete path found so far.
     *
     * Returning the best answer makes the recursion easier to follow
     * than maintaining a global mutable field.
     */
    private int dfsFindMinimumPath(
            int[][] grid,
            boolean[][] visited,
            int row,
            int col,
            int currentPathLength,
            int bestKnownPathLength
    ) {

        /*
         * PRUNING:
         *
         * We cannot improve the current best answer if the path has
         * already reached or exceeded its length.
         *
         * There is no reason to explore further.
         */
        if (currentPathLength >= bestKnownPathLength) {
            return bestKnownPathLength;
        }

        int n = grid.length;

        /*
         * BASE CASE:
         *
         * Destination reached.
         *
         * Since all visited cells are open and we only move through
         * unvisited cells, the current path is valid.
         */
        if (row == n - 1 && col == n - 1) {
            return currentPathLength;
        }

        /*
         * Mark the current cell as part of this DFS path.
         */
        visited[row][col] = true;

        int bestPathLength = bestKnownPathLength;

        /*
         * Explore all eight directions.
         */
        for (int[] direction : DIRECTIONS) {

            int nextRow = row + direction[0];
            int nextCol = col + direction[1];

            /*
             * Reject:
             *
             * 1. Out-of-bounds cells.
             * 2. Blocked cells.
             * 3. Cells already visited on the current path.
             */
            if (!isInsideGrid(nextRow, nextCol, n)) {
                continue;
            }

            if (grid[nextRow][nextCol] == 1) {
                continue;
            }

            if (visited[nextRow][nextCol]) {
                continue;
            }

            /*
             * Recursively explore this neighbor.
             *
             * The neighbor adds exactly one visited cell.
             *
             * Pass the best answer currently known so that later
             * branches can benefit from pruning.
             */
            bestPathLength = dfsFindMinimumPath(
                    grid,
                    visited,
                    nextRow,
                    nextCol,
                    currentPathLength + 1,
                    bestPathLength
            );
        }

        /*
         * BACKTRACKING:
         *
         * We have finished exploring paths that start from this cell
         * under the current recursion path.
         *
         * Unmark it so that other independent paths can use it.
         *
         * This is different from ordinary graph DFS reachability:
         * here we must explore different simple paths.
         */
        visited[row][col] = false;

        return bestPathLength;
    }


    // =================================================================================
    // APPROACH 2: ITERATIVE DEEPENING DFS (IDDFS)
    // =================================================================================

    /**
     * Iterative Deepening Depth-First Search.
     *
     * IDEA:
     *
     * Run depth-limited DFS repeatedly, increasing the maximum allowed
     * path length each time.
     *
     *      First search: maximum path length = 1
     *      Second search: maximum path length = 2
     *      Third search: maximum path length = 3
     *      ...
     *
     * The first depth limit that reaches the destination gives the
     * shortest path length.
     *
     *
     * WHY DOES THIS WORK?
     *
     * Every edge has equal cost.
     *
     * A path with fewer edges is always shorter than a path with
     * more edges.
     *
     * By checking depth limits in increasing order, we cannot find
     * a longer path before an undiscovered shorter path.
     *
     *
     * IMPROVEMENT:
     *
     * The Chebyshev distance gives a lower bound on the number of moves.
     *
     * For the top-left to bottom-right destination:
     *
     *      Minimum possible moves = n - 1
     *
     *      Minimum possible path length = n
     *
     * Therefore, we can start with a path-length limit of n instead
     * of starting from 1.
     *
     * Obstacles may force a longer path, but they cannot make the
     * shortest path shorter than this lower bound.
     *
     *
     * TIME COMPLEXITY:
     *
     * Let D be the shortest path length.
     *
     * A coarse worst-case upper bound is O(8^D).
     *
     * Repeated searches add work, but for a branching factor greater
     * than 1, the largest-depth search dominates this exponential bound.
     *
     * SPACE COMPLEXITY:
     *
     *      Path visited matrix: O(V)
     *      Recursion stack: O(D)
     *
     *      Total: O(V + D)
     *
     *
     * WHY NOT USE IT HERE?
     *
     * The algorithm repeats work.
     *
     * BFS solves this unweighted shortest-path problem directly in O(V).
     *
     * IDDFS is more useful when:
     *
     *      - The search depth is relatively small.
     *      - Memory usage of a full BFS frontier is a concern.
     *      - The branching factor and depth make repeated search acceptable.
     */
    public int shortestPathIterativeDeepeningDfs(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        /*
         * Lower bound on the number of moves:
         *
         * Chebyshev distance from (0,0) to (n-1,n-1).
         */
        int minimumMoves = chebyshevDistance(
                0,
                0,
                n - 1,
                n - 1
        );

        /*
         * Path length includes the starting cell.
         *
         * Therefore:
         *
         *      minimum path length = minimum moves + 1
         */
        int minimumPathLength = minimumMoves + 1;

        /*
         * A shortest path never needs to visit the same cell twice.
         *
         * Therefore, a simple path cannot contain more than n*n cells.
         */
        int maximumPossiblePathLength = n * n;

        for (
                int depthLimit = minimumPathLength;
                depthLimit <= maximumPossiblePathLength;
                depthLimit++
        ) {

            boolean[][] onCurrentPath = new boolean[n][n];

            onCurrentPath[0][0] = true;

            boolean pathFound = depthLimitedDfs(
                    grid,
                    onCurrentPath,
                    0,
                    0,
                    1,
                    depthLimit
            );

            if (pathFound) {
                /*
                 * Since limits are tested in increasing order,
                 * this is the shortest possible path length.
                 */
                return depthLimit;
            }
        }

        return -1;
    }


    /**
     * DFS constrained by a maximum allowed path length.
     *
     * Returns true when the destination can be reached within
     * the current depth limit.
     */
    private boolean depthLimitedDfs(
            int[][] grid,
            boolean[][] onCurrentPath,
            int row,
            int col,
            int currentPathLength,
            int maximumPathLength
    ) {

        int n = grid.length;

        /*
         * Destination reached.
         */
        if (row == n - 1 && col == n - 1) {
            return true;
        }

        /*
         * We cannot add another cell when the maximum allowed
         * path length has already been reached.
         */
        if (currentPathLength == maximumPathLength) {
            return false;
        }

        /*
         * Additional lower-bound pruning.
         *
         * Suppose:
         *
         *      Maximum allowed path length = 8
         *      Current path length = 6
         *
         * We have room for only 2 additional moves.
         *
         * If the Chebyshev distance to the destination is 3,
         * reaching the destination is impossible within this limit.
         *
         * This is a safe lower-bound optimization.
         */
        int remainingMovesAllowed =
                maximumPathLength - currentPathLength;

        int minimumRequiredMoves = chebyshevDistance(
                row,
                col,
                n - 1,
                n - 1
        );

        if (minimumRequiredMoves > remainingMovesAllowed) {
            return false;
        }

        for (int[] direction : DIRECTIONS) {

            int nextRow = row + direction[0];
            int nextCol = col + direction[1];

            if (!isInsideGrid(nextRow, nextCol, n)) {
                continue;
            }

            if (grid[nextRow][nextCol] == 1) {
                continue;
            }

            if (onCurrentPath[nextRow][nextCol]) {
                continue;
            }

            onCurrentPath[nextRow][nextCol] = true;

            boolean found = depthLimitedDfs(
                    grid,
                    onCurrentPath,
                    nextRow,
                    nextCol,
                    currentPathLength + 1,
                    maximumPathLength
            );

            if (found) {
                return true;
            }

            /*
             * Backtrack after an unsuccessful branch.
             */
            onCurrentPath[nextRow][nextCol] = false;
        }

        return false;
    }


    // =================================================================================
    // APPROACH 3: BFS USING A DISTANCE MATRIX
    // =================================================================================

    /**
     * BFS with an explicit distance matrix.
     *
     * This is one of the clearest ways to implement shortest-path BFS.
     *
     *
     * IDEA:
     *
     * Maintain:
     *
     *      distance[row][col]
     *
     * Meaning:
     *
     *      Shortest path length from (0,0) to this cell.
     *
     * Initialize:
     *
     *      distance[0][0] = 1
     *
     * Every time we discover an unvisited neighbor:
     *
     *      distance[nextRow][nextCol] =
     *          distance[row][col] + 1
     *
     *
     * HOW DO WE KNOW A CELL IS UNVISITED?
     *
     * We initialize the distance matrix to 0.
     *
     * A valid path length is always at least 1.
     *
     * Therefore:
     *
     *      distance[row][col] == 0 -> Not visited.
     *      distance[row][col] > 0  -> Already visited.
     *
     *
     * WHY MARK VISITED WHEN ENQUEUING?
     *
     * This is extremely important.
     *
     * Mark a cell as visited when it is inserted into the queue,
     * not when it is removed from the queue.
     *
     * If we wait until dequeue:
     *
     *      Multiple neighboring cells may enqueue the same cell.
     *
     * That creates duplicate queue entries and unnecessary work.
     *
     * Marking during enqueue guarantees that every cell enters the
     * queue at most once.
     *
     *
     * WHY IS THE FIRST DISTANCE FINAL?
     *
     * BFS processes cells in nondecreasing distance order.
     *
     * When we discover a cell for the first time, we have reached it
     * using the minimum possible number of movements.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2)
     *
     * Each cell is enqueued at most once.
     * Each cell examines at most eight neighbors.
     *
     * SPACE COMPLEXITY:
     *
     *      Distance matrix: O(V)
     *      Queue:           O(V)
     *
     *      Total: O(V)
     *
     *
     * INTERVIEW VALUE:
     *
     * This is a very good solution to explain first after identifying
     * that the problem is an unweighted shortest-path problem.
     */
    public int shortestPathBfsWithDistanceMatrix(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        /*
         * Primitive int[][] is preferable to Integer[][] here.
         *
         * Integer[][] stores references to Integer objects and has
         * additional memory overhead.
         *
         * We only need integer distances, so int[][] is sufficient.
         *
         * Default value is 0, which represents unvisited.
         */
        int[][] distance = new int[n][n];

        /*
         * ArrayDeque is a good general-purpose FIFO queue.
         *
         * We add at the end and remove from the beginning.
         */
        Queue<Cell> queue = new ArrayDeque<>();

        /*
         * Starting cell counts as one visited cell.
         */
        distance[0][0] = 1;

        queue.offer(new Cell(0, 0));

        while (!queue.isEmpty()) {

            Cell currentCell = queue.poll();

            int row = currentCell.row();
            int col = currentCell.col();

            /*
             * DESTINATION CHECK:
             *
             * When the destination is removed from the queue,
             * its shortest distance is already known.
             *
             * BFS guarantees that this distance is optimal.
             */
            if (row == n - 1 && col == n - 1) {
                return distance[row][col];
            }

            /*
             * Check all eight neighboring cells.
             */
            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                /*
                 * 1. Check matrix boundaries.
                 */
                if (!isInsideGrid(nextRow, nextCol, n)) {
                    continue;
                }

                /*
                 * 2. Check whether the cell is blocked.
                 */
                if (grid[nextRow][nextCol] == 1) {
                    continue;
                }

                /*
                 * 3. Check whether the cell was already discovered.
                 *
                 * distance == 0 means unvisited.
                 */
                if (distance[nextRow][nextCol] != 0) {
                    continue;
                }

                /*
                 * We discovered this cell for the first time.
                 *
                 * Its shortest path length is exactly one more than
                 * the current cell's shortest path length.
                 */
                distance[nextRow][nextCol] =
                        distance[row][col] + 1;

                /*
                 * Marking happens before enqueueing.
                 */
                queue.offer(new Cell(nextRow, nextCol));
            }
        }

        /*
         * Queue became empty.
         *
         * Every reachable cell has been explored, but destination
         * was never reached.
         */
        return -1;
    }


    // =================================================================================
    // APPROACH 4: BFS USING LEVEL-ORDER TRAVERSAL
    // =================================================================================

    /**
     * BFS with a visited matrix and explicit level counting.
     *
     * This is probably the most natural solution to propose in an interview.
     *
     *
     * DIFFERENCE FROM THE DISTANCE-MATRIX APPROACH:
     *
     * The previous approach stores the distance of every cell.
     *
     * Here, we do not need to remember every cell's distance.
     *
     * Instead, we process the queue one complete BFS level at a time.
     *
     * Maintain:
     *
     *      pathLength = 1
     *
     * All cells currently in the queue belong to the same BFS level.
     *
     * Process the complete level.
     *
     * Then increment:
     *
     *      pathLength++
     *
     *
     * EXAMPLE:
     *
     *      grid = [
     *          [0, 0, 0],
     *          [1, 1, 0],
     *          [1, 1, 0]
     *      ]
     *
     * BFS levels:
     *
     *      Level 1:
     *          (0,0)
     *
     *      Level 2:
     *          (0,1)
     *
     *      Level 3:
     *          (0,2), (1,2)
     *
     *      Level 4:
     *          (2,2)
     *
     * Answer = 4
     *
     *
     * IMPORTANT: WHY DO WE USE queue.size()?
     *
     * Consider:
     *
     *      int levelSize = queue.size();
     *
     * This captures the number of cells belonging to the current level.
     *
     * During the for loop, we may enqueue cells belonging to the NEXT level.
     *
     * But those new cells must not be processed during the current level.
     *
     * Therefore, capture queue.size() before starting the level.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      Visited matrix: O(V)
     *      Queue:          O(V)
     *
     *      Total: O(V)
     *
     *
     * INTERVIEW RECOMMENDATION:
     *
     * This is an excellent default implementation.
     *
     * It makes the relationship between BFS levels and shortest-path
     * length very clear.
     */
    public int shortestPathBfsLevelOrder(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        boolean[][] visited = new boolean[n][n];

        Queue<Cell> queue = new ArrayDeque<>();

        /*
         * Start with the top-left cell.
         */
        queue.offer(new Cell(0, 0));

        /*
         * Mark visited when enqueuing.
         *
         * This prevents duplicate queue entries.
         */
        visited[0][0] = true;

        /*
         * The starting cell itself contributes one to the path length.
         */
        int pathLength = 1;

        while (!queue.isEmpty()) {

            /*
             * Capture the current level size.
             *
             * Any cells added during this iteration belong to the next level.
             */
            int currentLevelSize = queue.size();

            /*
             * Process only cells from the current BFS level.
             */
            for (int index = 0; index < currentLevelSize; index++) {

                Cell currentCell = queue.poll();

                int row = currentCell.row();
                int col = currentCell.col();

                /*
                 * If destination is reached at this level,
                 * pathLength is the shortest number of visited cells.
                 */
                if (row == n - 1 && col == n - 1) {
                    return pathLength;
                }

                for (int[] direction : DIRECTIONS) {

                    int nextRow = row + direction[0];
                    int nextCol = col + direction[1];

                    if (!isInsideGrid(nextRow, nextCol, n)) {
                        continue;
                    }

                    if (grid[nextRow][nextCol] == 1) {
                        continue;
                    }

                    if (visited[nextRow][nextCol]) {
                        continue;
                    }

                    /*
                     * Mark before adding to the queue.
                     */
                    visited[nextRow][nextCol] = true;

                    queue.offer(new Cell(nextRow, nextCol));
                }
            }

            /*
             * We finished processing every cell from the current level.
             *
             * The queue now contains cells belonging to the next level.
             *
             * Therefore, increment the path length.
             */
            pathLength++;
        }

        /*
         * No path exists.
         */
        return -1;
    }


    // =================================================================================
    // APPROACH 5: BFS - MODIFY THE GRID TO MARK VISITED CELLS
    // =================================================================================

    /**
     * BFS using the input grid itself as the visited structure.
     *
     *
     * OBSERVATION:
     *
     * The original grid has only two values:
     *
     *      0 -> Open and not visited.
     *      1 -> Blocked.
     *
     * When we visit an open cell, we can change its value from 0 to 1.
     *
     * After that, the cell behaves like a blocked cell for future traversal.
     *
     * This eliminates the need for a separate boolean[][] visited matrix.
     *
     *
     * IMPORTANT TRADE-OFF:
     *
     * This method MODIFIES the input grid.
     *
     * For an interview:
     *
     *      Ask whether modifying the input is allowed.
     *
     * If modification is not allowed, use the previous BFS approach.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      No separate visited matrix.
     *      Queue: O(V)
     *
     *      Auxiliary space: O(V)
     *
     * The queue is still required, so this is not an O(1)-space solution.
     */
    public int shortestPathBfsInPlace(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        Queue<Cell> queue = new ArrayDeque<>();

        /*
         * Mark the starting cell as visited by changing 0 to 1.
         */
        grid[0][0] = 1;

        queue.offer(new Cell(0, 0));

        int pathLength = 1;

        while (!queue.isEmpty()) {

            int currentLevelSize = queue.size();

            for (int index = 0; index < currentLevelSize; index++) {

                Cell currentCell = queue.poll();

                int row = currentCell.row();
                int col = currentCell.col();

                if (row == n - 1 && col == n - 1) {
                    return pathLength;
                }

                for (int[] direction : DIRECTIONS) {

                    int nextRow = row + direction[0];
                    int nextCol = col + direction[1];

                    if (!isInsideGrid(nextRow, nextCol, n)) {
                        continue;
                    }

                    /*
                     * A value of 0 now means:
                     *
                     *      Open AND not visited.
                     *
                     * Values of 1 represent either:
                     *
                     *      - Originally blocked cells.
                     *      - Cells already visited by BFS.
                     */
                    if (grid[nextRow][nextCol] != 0) {
                        continue;
                    }

                    /*
                     * Mark visited before adding it to the queue.
                     */
                    grid[nextRow][nextCol] = 1;

                    queue.offer(new Cell(nextRow, nextCol));
                }
            }

            pathLength++;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 6: BFS - FLATTENED GRID + PRIMITIVE ARRAY QUEUE
    // =================================================================================

    /**
     * Performance-oriented BFS implementation.
     *
     *
     * IDEA:
     *
     * Instead of representing a cell as:
     *
     *      Cell(row, col)
     *
     * convert its coordinates into a single integer:
     *
     *      cellIndex = row * n + col
     *
     * Reverse the conversion:
     *
     *      row = cellIndex / n
     *      col = cellIndex % n
     *
     *
     * WHY DO THIS?
     *
     * We can use:
     *
     *      int[] queue
     *
     * rather than:
     *
     *      Queue<Cell>
     *
     * This avoids:
     *
     *      - Creating a Cell object for every queue insertion.
     *      - Queue node/object management.
     *      - Integer boxing when using Queue<Integer>.
     *
     * We also use a flattened boolean[] visited array.
     *
     *
     * QUEUE IMPLEMENTATION:
     *
     *      queueHead -> Index of the next element to remove.
     *      queueTail -> Index where the next element is inserted.
     *
     * Every cell enters the queue at most once.
     *
     * Therefore, a queue of size n*n is sufficient.
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2)
     *
     * SPACE COMPLEXITY:
     *
     *      Primitive queue: O(V)
     *      Visited array:   O(V)
     *
     *      Total: O(V)
     *
     *
     * WHEN WOULD I USE THIS?
     *
     * When performance and allocation overhead matter.
     *
     * For a normal interview, the ArrayDeque<Cell> implementation is
     * usually easier to explain and maintain.
     */
    public int shortestPathBfsFlattened(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        int totalCells = n * n;

        /*
         * Flattened representation:
         *
         *      Cell (row, col) -> row * n + col
         */
        int[] queue = new int[totalCells];

        boolean[] visited = new boolean[totalCells];

        int queueHead = 0;
        int queueTail = 0;

        /*
         * Starting cell:
         *
         *      (0,0) -> 0 * n + 0 = 0
         */
        int startIndex = 0;

        /*
         * Destination:
         *
         *      (n-1,n-1)
         *
         * Flattened:
         *
         *      (n-1) * n + (n-1)
         *      = n*n - 1
         */
        int destinationIndex = totalCells - 1;

        queue[queueTail++] = startIndex;

        visited[startIndex] = true;

        int pathLength = 1;

        while (queueHead < queueTail) {

            /*
             * Number of currently queued cells belonging to this level.
             *
             * Capture before adding next-level cells.
             */
            int currentLevelSize = queueTail - queueHead;

            for (int index = 0; index < currentLevelSize; index++) {

                int currentIndex = queue[queueHead++];

                /*
                 * Convert flattened index back into row and column.
                 */
                int row = currentIndex / n;
                int col = currentIndex % n;

                if (currentIndex == destinationIndex) {
                    return pathLength;
                }

                for (int[] direction : DIRECTIONS) {

                    int nextRow = row + direction[0];
                    int nextCol = col + direction[1];

                    if (!isInsideGrid(nextRow, nextCol, n)) {
                        continue;
                    }

                    if (grid[nextRow][nextCol] == 1) {
                        continue;
                    }

                    /*
                     * Convert neighbor coordinates into a flattened index.
                     */
                    int nextIndex = nextRow * n + nextCol;

                    if (visited[nextIndex]) {
                        continue;
                    }

                    /*
                     * Mark before enqueueing.
                     */
                    visited[nextIndex] = true;

                    /*
                     * The array has capacity n*n.
                     *
                     * Each cell is inserted at most once.
                     */
                    queue[queueTail++] = nextIndex;
                }
            }

            pathLength++;
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 7: BIDIRECTIONAL BFS
    // =================================================================================

    /**
     * Bidirectional BFS.
     *
     *
     * IDEA:
     *
     * Ordinary BFS starts from the source and explores outward:
     *
     *      START ---------------------------> DESTINATION
     *
     * Bidirectional BFS searches from both endpoints:
     *
     *      START -------------> <------------- DESTINATION
     *
     * The search stops when the two explored regions meet.
     *
     *
     * WHY CAN THIS HELP?
     *
     * Suppose the average branching factor is b and the shortest path
     * contains d edges.
     *
     * Ordinary BFS may explore roughly:
     *
     *      O(b^d)
     *
     * nodes in a tree-like search space.
     *
     * Bidirectional BFS may explore roughly:
     *
     *      O(b^(d/2))
     *
     * from each side.
     *
     * This can significantly reduce the explored search space in
     * suitable graphs.
     *
     * IMPORTANT:
     *
     * This is an intuitive branching-factor comparison, not a guarantee
     * that bidirectional BFS is faster for every graph.
     *
     * For this bounded two-dimensional grid, both ordinary BFS and
     * bidirectional BFS have O(n^2) worst-case time complexity.
     *
     *
     * IMPLEMENTATION:
     *
     * Maintain two queues:
     *
     *      startQueue:
     *          Search frontier originating from (0,0).
     *
     *      destinationQueue:
     *          Search frontier originating from (n-1,n-1).
     *
     * Maintain two distance matrices:
     *
     *      distanceFromStart:
     *          Shortest number of visited cells from the start.
     *
     *      distanceFromDestination:
     *          Shortest number of visited cells from the destination.
     *
     * Both distance matrices use -1 to represent unvisited.
     *
     *
     * WHY EXPAND THE SMALLER FRONTIER?
     *
     * At every iteration, expand one complete BFS level from whichever
     * frontier currently has fewer queued cells.
     *
     * This attempts to reduce the number of nodes explored.
     *
     * It is important to expand the COMPLETE current level rather
     * than just one node.
     *
     *
     * HOW DO WE CALCULATE THE ANSWER WHEN THE SEARCHES MEET?
     *
     * Suppose a meeting cell has:
     *
     *      distanceFromStart       = 4
     *      distanceFromDestination = 3
     *
     * Both distances include the meeting cell.
     *
     * Therefore:
     *
     *      answer = 4 + 3 - 1
     *             = 6
     *
     * We subtract 1 because the meeting cell is counted twice.
     *
     *
     * IMPORTANT CORRECTION TO A COMMON IMPLEMENTATION BUG:
     *
     * A common implementation maintains one global variable:
     *
     *      steps = 1
     *
     * Then it increments steps after expanding either frontier.
     *
     * This is incorrect when the algorithm alternates between the
     * start side and destination side.
     *
     * The global steps variable no longer represents the distance
     * from either endpoint.
     *
     * The implementation below avoids that problem by maintaining
     * independent distance matrices and calculating:
     *
     *      distanceFromStart + distanceFromDestination - 1
     *
     *
     * TIME COMPLEXITY:
     *
     *      O(V + E) = O(n^2) worst case.
     *
     * SPACE COMPLEXITY:
     *
     *      Two distance matrices: O(V)
     *      Two queues:            O(V)
     *
     *      Total: O(V)
     *
     *
     * INTERVIEW VALUE:
     *
     * This is a useful optimization to discuss after presenting
     * ordinary BFS.
     *
     * However, ordinary BFS is usually the simplest and safest final
     * answer for this problem's constraints.
     */
    public int shortestPathBidirectionalBfs(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        /*
         * Special case:
         *
         * Start and destination are the same cell.
         *
         * The single open cell is a valid path of length 1.
         *
         * Without this check, two independent searches would already
         * start at the same cell but would not necessarily discover
         * a neighbor through which to detect their intersection.
         */
        if (n == 1) {
            return 1;
        }

        Queue<Cell> startQueue = new ArrayDeque<>();
        Queue<Cell> destinationQueue = new ArrayDeque<>();

        /*
         * -1 means the cell has not been visited from that direction.
         */
        int[][] distanceFromStart = new int[n][n];
        int[][] distanceFromDestination = new int[n][n];

        for (int row = 0; row < n; row++) {
            Arrays.fill(distanceFromStart[row], -1);
            Arrays.fill(distanceFromDestination[row], -1);
        }

        /*
         * Initialize search from the starting cell.
         */
        startQueue.offer(new Cell(0, 0));
        distanceFromStart[0][0] = 1;

        /*
         * Initialize search from the destination.
         */
        destinationQueue.offer(new Cell(n - 1, n - 1));
        distanceFromDestination[n - 1][n - 1] = 1;

        while (!startQueue.isEmpty() && !destinationQueue.isEmpty()) {

            int shortestMeetingPath;

            /*
             * Expand the smaller frontier.
             *
             * We still expand one complete BFS level.
             */
            if (startQueue.size() <= destinationQueue.size()) {

                shortestMeetingPath = expandOneBidirectionalBfsLevel(
                        grid,
                        startQueue,
                        distanceFromStart,
                        distanceFromDestination
                );

            } else {

                shortestMeetingPath = expandOneBidirectionalBfsLevel(
                        grid,
                        destinationQueue,
                        distanceFromDestination,
                        distanceFromStart
                );
            }

            if (shortestMeetingPath != -1) {
                return shortestMeetingPath;
            }
        }

        /*
         * One frontier became empty without meeting the other.
         */
        return -1;
    }


    /**
     * Expands exactly one BFS level from one side of the bidirectional search.
     *
     * ownDistance:
     *      Distance matrix for the side being expanded.
     *
     * otherDistance:
     *      Distance matrix for the opposite side.
     *
     * Returns:
     *
     *      Combined shortest path length, if the frontiers meet.
     *      -1, otherwise.
     */
    private int expandOneBidirectionalBfsLevel(
            int[][] grid,
            Queue<Cell> queue,
            int[][] ownDistance,
            int[][] otherDistance
    ) {

        int n = grid.length;

        int currentLevelSize = queue.size();

        for (int index = 0; index < currentLevelSize; index++) {

            Cell currentCell = queue.poll();

            int row = currentCell.row();
            int col = currentCell.col();

            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                if (!isInsideGrid(nextRow, nextCol, n)) {
                    continue;
                }

                if (grid[nextRow][nextCol] == 1) {
                    continue;
                }

                /*
                 * Already explored from this side.
                 */
                if (ownDistance[nextRow][nextCol] != -1) {
                    continue;
                }

                /*
                 * Calculate this side's distance to the new cell.
                 */
                ownDistance[nextRow][nextCol] =
                        ownDistance[row][col] + 1;

                /*
                 * Check whether the opposite search has already reached
                 * this same cell.
                 */
                if (otherDistance[nextRow][nextCol] != -1) {

                    /*
                     * Both distances include the meeting cell.
                     *
                     * Subtract 1 to avoid counting it twice.
                     */
                    return ownDistance[nextRow][nextCol]
                            + otherDistance[nextRow][nextCol]
                            - 1;
                }

                /*
                 * No meeting yet. Continue exploring.
                 */
                queue.offer(new Cell(nextRow, nextCol));
            }
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 8: DIJKSTRA'S SHORTEST PATH ALGORITHM
    // =================================================================================

    /**
     * Dijkstra's algorithm using a PriorityQueue.
     *
     *
     * GENERAL IDEA:
     *
     * Dijkstra finds shortest paths in graphs with non-negative edge weights.
     *
     * It repeatedly selects the vertex with the smallest currently known
     * distance.
     *
     *
     * HOW DOES IT APPLY HERE?
     *
     * Treat every allowed movement as an edge with weight 1.
     *
     *      distance[next] = distance[current] + 1
     *
     * Use a min-heap to always process the cell with the smallest
     * known distance.
     *
     *
     * DATA STRUCTURES:
     *
     *      int[][] distance:
     *          Shortest known path length to every cell.
     *
     *      PriorityQueue<DijkstraState>:
     *          Processes the cell with the smallest path length first.
     *
     *
     * WHY DO WE NEED A PRIORITY QUEUE?
     *
     * Because Dijkstra's algorithm is designed to handle different
     * non-negative edge weights.
     *
     * The next cell to process must be the one with the smallest
     * known total distance.
     *
     *
     * STALE QUEUE ENTRIES:
     *
     * A cell may be inserted into the priority queue more than once
     * if a better distance is discovered later.
     *
     * When removing an entry:
     *
     *      if (current.pathLength() != distance[row][col])
     *
     * it is stale and can be skipped.
     *
     *
     * RELAXATION:
     *
     * For every neighboring cell:
     *
     *      candidateDistance = currentDistance + 1
     *
     * If:
     *
     *      candidateDistance < distance[nextRow][nextCol]
     *
     * update the distance and add the new state to the priority queue.
     *
     *
     * TIME COMPLEXITY:
     *
     * General graph:
     *
     *      O((V + E) log V)
     *
     * More commonly expressed for this implementation as:
     *
     *      O(E log V)
     *
     * Since E = O(V) for this grid:
     *
     *      O(V log V)
     *      O(n^2 log n)
     *
     * SPACE COMPLEXITY:
     *
     *      Distance matrix: O(V)
     *      Priority queue:  O(E) in the general lazy-heap implementation.
     *
     * For this bounded-degree grid, E = O(V), so:
     *
     *      O(V)
     *
     *
     * IS DIJKSTRA BETTER THAN BFS HERE?
     *
     * No.
     *
     * Every edge has the same weight: 1.
     *
     * BFS already processes vertices in nondecreasing distance order
     * without requiring a priority queue.
     *
     * Dijkstra adds heap overhead without providing any benefit.
     *
     * WHEN WOULD DIJKSTRA BECOME USEFUL?
     *
     * Suppose moving in different directions or entering different
     * cells had different non-negative costs.
     *
     * For example:
     *
     *      Moving horizontally costs 1.
     *      Moving diagonally costs 3.
     *      Entering a difficult cell costs 5.
     *
     * Then ordinary BFS would no longer guarantee the minimum-cost path.
     *
     * Dijkstra would be an appropriate algorithm.
     */
    public int shortestPathDijkstra(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        /*
         * MAX_VALUE means no path has been discovered yet.
         */
        int[][] distance = new int[n][n];

        for (int row = 0; row < n; row++) {
            Arrays.fill(distance[row], Integer.MAX_VALUE);
        }

        /*
         * PriorityQueue uses a min-heap according to pathLength.
         *
         * The smallest distance is removed first.
         *
         * Comparator.comparingInt is cleaner than writing a custom
         * Comparator implementation.
         */
        PriorityQueue<DijkstraState> minHeap = new PriorityQueue<>(
                Comparator.comparingInt(DijkstraState::pathLength)
        );

        /*
         * Starting cell counts as 1.
         */
        distance[0][0] = 1;

        minHeap.offer(
                new DijkstraState(0, 0, 1)
        );

        while (!minHeap.isEmpty()) {

            DijkstraState currentState = minHeap.poll();

            int row = currentState.row();
            int col = currentState.col();

            int currentPathLength = currentState.pathLength();

            /*
             * Ignore outdated entries.
             *
             * A better distance may have been discovered after this
             * state was inserted into the heap.
             */
            if (currentPathLength != distance[row][col]) {
                continue;
            }

            /*
             * In Dijkstra, once the destination is removed from the
             * min-heap with its current best distance, that distance
             * is final.
             */
            if (row == n - 1 && col == n - 1) {
                return currentPathLength;
            }

            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                if (!isInsideGrid(nextRow, nextCol, n)) {
                    continue;
                }

                if (grid[nextRow][nextCol] == 1) {
                    continue;
                }

                /*
                 * Every movement has cost 1.
                 */
                int candidateDistance = currentPathLength + 1;

                /*
                 * Relaxation:
                 *
                 * Update only when we have found a shorter path.
                 */
                if (candidateDistance < distance[nextRow][nextCol]) {

                    distance[nextRow][nextCol] = candidateDistance;

                    minHeap.offer(
                            new DijkstraState(
                                    nextRow,
                                    nextCol,
                                    candidateDistance
                            )
                    );
                }
            }
        }

        return -1;
    }


    // =================================================================================
    // APPROACH 9: A* SEARCH
    // =================================================================================

    /**
     * A* shortest-path search.
     *
     *
     * GENERAL IDEA:
     *
     * A* combines:
     *
     *      1. Actual cost from the start.
     *      2. Estimated remaining cost to the destination.
     *
     * It prioritizes cells that appear most promising.
     *
     *
     * THE A* FORMULA:
     *
     *      f(x) = g(x) + h(x)
     *
     * Where:
     *
     *      g(x):
     *          Actual cost from the start to the current cell.
     *
     *      h(x):
     *          Estimated cost from the current cell to the destination.
     *
     *      f(x):
     *          Estimated total cost of a path through the current cell.
     *
     *
     * WHAT HEURISTIC SHOULD WE USE HERE?
     *
     * This problem allows movement in eight directions.
     *
     * Therefore, the Chebyshev distance is a suitable heuristic:
     *
     *      h(row, col) =
     *
     *          max(
     *              abs(destinationRow - row),
     *              abs(destinationCol - col)
     *          )
     *
     *
     * EXAMPLE:
     *
     *      Current cell     = (2, 3)
     *      Destination      = (7, 5)
     *
     *      Row difference   = 5
     *      Column difference = 2
     *
     *      h = max(5, 2) = 5
     *
     * At least five moves are necessary to reach the destination
     * when diagonal movement is available.
     *
     * Obstacles can increase the actual number of moves, but they
     * cannot make it less than five.
     *
     *
     * IMPORTANT: WHY IS THIS HEURISTIC VALID?
     *
     * The heuristic never overestimates the actual remaining cost.
     *
     * It is therefore admissible.
     *
     * It is also consistent for eight-direction movement with
     * unit movement cost.
     *
     * The destination's heuristic is zero.
     *
     *
     * HOW DO WE CALCULATE f(x)?
     *
     * Remember that g(x) counts visited cells.
     *
     * The heuristic counts remaining MOVES.
     *
     * Thus:
     *
     *      f(x) = currentPathLength + chebyshevDistance
     *
     * Example:
     *
     *      Current path length = 4
     *      Estimated remaining moves = 3
     *
     *      Estimated total path length = 4 + 3 = 7
     *
     *
     * WHY A* MAY EXPLORE FEWER CELLS THAN BFS:
     *
     * BFS explores outward uniformly from the start.
     *
     * A* uses the heuristic to prioritize cells closer to the
     * destination in terms of the lower-bound remaining cost.
     *
     * This can focus the search toward the destination.
     *
     *
     * WHY IS THE ANSWER OPTIMAL?
     *
     * The Chebyshev heuristic is admissible and consistent.
     *
     * A* removes the smallest f-value entry from the priority queue.
     *
     * When the destination is removed with its current best distance,
     * its path length is optimal.
     *
     *
     * TIME COMPLEXITY:
     *
     * Worst case:
     *
     *      O((V + E) log V)
     *
     * Since E = O(V):
     *
     *      O(V log V)
     *      O(n^2 log n)
     *
     * A* may explore fewer cells in practice, but its worst-case
     * complexity is not better than BFS for this problem.
     *
     * SPACE COMPLEXITY:
     *
     *      Best-distance matrix: O(V)
     *      Priority queue:      O(E) entries in the lazy implementation.
     *
     * For this bounded-degree grid:
     *
     *      O(V)
     *
     *
     * WHEN WOULD I PROPOSE A*?
     *
     * When:
     *
     *      - The search space is large.
     *      - We have a useful heuristic.
     *      - We want to guide the search toward a particular target.
     *
     * For this specific problem with n <= 100, ordinary BFS is simpler
     * and is usually the preferred interview answer.
     */
    public int shortestPathAStar(int[][] grid) {

        if (!isValidGrid(grid) || !areEndpointsOpen(grid)) {
            return -1;
        }

        int n = grid.length;

        /*
         * bestDistance[row][col]:
         *
         * Best known path length from start to this cell.
         */
        int[][] bestDistance = new int[n][n];

        for (int row = 0; row < n; row++) {
            Arrays.fill(bestDistance[row], Integer.MAX_VALUE);
        }

        /*
         * A* orders entries by:
         *
         *      1. estimatedTotalLength (f value)
         *      2. pathLength (g value), as a tie-breaker
         *
         * The second criterion is optional but provides deterministic
         * tie-breaking behavior.
         */
        Comparator<AStarState> aStarComparator =
                Comparator.comparingInt(AStarState::estimatedTotalLength)
                        .thenComparingInt(AStarState::pathLength);

        PriorityQueue<AStarState> openSet = new PriorityQueue<>(
                aStarComparator
        );

        /*
         * Start:
         *
         *      g(start) = 1
         *      h(start) = n - 1
         *
         *      f(start) = 1 + (n - 1) = n
         *
         * For an empty grid, n is the shortest possible path length.
         */
        int startHeuristic = chebyshevDistance(
                0,
                0,
                n - 1,
                n - 1
        );

        int startPathLength = 1;

        int startEstimatedTotal =
                startPathLength + startHeuristic;

        bestDistance[0][0] = startPathLength;

        openSet.offer(
                new AStarState(
                        0,
                        0,
                        startPathLength,
                        startEstimatedTotal
                )
        );

        while (!openSet.isEmpty()) {

            AStarState currentState = openSet.poll();

            int row = currentState.row();
            int col = currentState.col();

            int currentPathLength = currentState.pathLength();

            /*
             * Skip stale entries.
             *
             * A better distance may have been recorded after this
             * state was inserted.
             */
            if (currentPathLength != bestDistance[row][col]) {
                continue;
            }

            /*
             * Since the heuristic is admissible and consistent,
             * the destination is optimal when removed from the
             * priority queue with its current best entry.
             */
            if (row == n - 1 && col == n - 1) {
                return currentPathLength;
            }

            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                if (!isInsideGrid(nextRow, nextCol, n)) {
                    continue;
                }

                if (grid[nextRow][nextCol] == 1) {
                    continue;
                }

                /*
                 * Actual cost:
                 *
                 * One additional cell is visited.
                 */
                int candidatePathLength = currentPathLength + 1;

                /*
                 * Only consider an improvement.
                 */
                if (candidatePathLength < bestDistance[nextRow][nextCol]) {

                    bestDistance[nextRow][nextCol] = candidatePathLength;

                    /*
                     * Estimated remaining moves using Chebyshev distance.
                     */
                    int estimatedRemainingMoves = chebyshevDistance(
                            nextRow,
                            nextCol,
                            n - 1,
                            n - 1
                    );

                    /*
                     * f(x) = g(x) + h(x)
                     */
                    int estimatedTotalLength =
                            candidatePathLength + estimatedRemainingMoves;

                    openSet.offer(
                            new AStarState(
                                    nextRow,
                                    nextCol,
                                    candidatePathLength,
                                    estimatedTotalLength
                            )
                    );
                }
            }
        }

        return -1;
    }


    // =================================================================================
    // RECOMMENDED INTERVIEW ENTRY POINT
    // =================================================================================

    /**
     * LeetCode-compatible method.
     *
     * This uses the level-order BFS solution.
     *
     * WHY THIS IS THE RECOMMENDED FINAL SOLUTION:
     *
     *      1. The graph is unweighted.
     *      2. BFS finds the shortest path in an unweighted graph.
     *      3. It visits each cell at most once.
     *      4. It examines at most eight neighbors per cell.
     *      5. Its time complexity is O(n^2).
     *      6. It does not require a priority queue.
     *      7. It does not modify the input grid.
     *      8. It is straightforward to explain and implement.
     *
     * Interview answer:
     *
     *      Time:  O(n^2)
     *      Space: O(n^2)
     */
    public int shortestPathBinaryMatrix(int[][] grid) {

        return shortestPathBfsLevelOrder(grid);
    }


    // =================================================================================
    // EXAMPLE INPUTS, OUTPUTS AND EDGE CASES
    // =================================================================================

    /*
     * EXAMPLE 1: SIMPLE DIAGONAL PATH
     *
     * Input:
     *
     *      [
     *          [0, 1],
     *          [1, 0]
     *      ]
     *
     * Path:
     *
     *      (0,0) -> (1,1)
     *
     * Output:
     *
     *      2
     *
     * Explanation:
     *
     * Diagonal movement is allowed.
     * We do not require the two orthogonal neighboring cells to be open.
     *
     *
     * EXAMPLE 2: PATH REQUIRES MULTIPLE MOVEMENTS
     *
     * Input:
     *
     *      [
     *          [0, 0, 0],
     *          [1, 1, 0],
     *          [1, 1, 0]
     *      ]
     *
     * One shortest path:
     *
     *      (0,0)
     *        |
     *      (0,1)
     *        |
     *      (0,2)
     *        |
     *      (1,2)
     *        |
     *      (2,2)
     *
     * Actually, the direct shortest route using diagonal movement is:
     *
     *      (0,0) -> (0,1) -> (1,2) -> (2,2)
     *
     * Output:
     *
     *      4
     *
     * The number of visited cells is 4.
     *
     *
     * EXAMPLE 3: BLOCKED START
     *
     * Input:
     *
     *      [
     *          [1, 0],
     *          [0, 0]
     *      ]
     *
     * Output:
     *
     *      -1
     *
     * The starting cell is blocked.
     *
     *
     * EXAMPLE 4: BLOCKED DESTINATION
     *
     * Input:
     *
     *      [
     *          [0, 0],
     *          [0, 1]
     *      ]
     *
     * Output:
     *
     *      -1
     *
     * The destination is blocked.
     *
     *
     * EXAMPLE 5: SINGLE OPEN CELL
     *
     * Input:
     *
     *      [
     *          [0]
     *      ]
     *
     * Output:
     *
     *      1
     *
     * The starting cell is also the destination.
     *
     * It is one visited cell.
     *
     *
     * EXAMPLE 6: SINGLE BLOCKED CELL
     *
     * Input:
     *
     *      [
     *          [1]
     *      ]
     *
     * Output:
     *
     *      -1
     *
     * The only cell is blocked.
     *
     *
     * EXAMPLE 7: NO POSSIBLE PATH
     *
     * Input:
     *
     *      [
     *          [0, 1, 1],
     *          [1, 1, 1],
     *          [1, 1, 0]
     *      ]
     *
     * Output:
     *
     *      -1
     *
     * Both endpoints are open, but no valid path connects them.
     *
     *
     * EXAMPLE 8: ALL CELLS OPEN
     *
     * Input:
     *
     *      [
     *          [0, 0, 0],
     *          [0, 0, 0],
     *          [0, 0, 0]
     *      ]
     *
     * One shortest path:
     *
     *      (0,0) -> (1,1) -> (2,2)
     *
     * Output:
     *
     *      3
     *
     *
     * EXAMPLE 9: NULL INPUT
     *
     * Input:
     *
     *      null
     *
     * Output:
     *
     *      -1
     *
     * This is defensive input handling, not part of LeetCode constraints.
     *
     *
     * EXAMPLE 10: EMPTY INPUT
     *
     * Input:
     *
     *      []
     *
     * Output:
     *
     *      -1
     *
     *
     * EXAMPLE 11: NON-SQUARE MATRIX
     *
     * Input:
     *
     *      [
     *          [0, 0, 0],
     *          [0, 0]
     *      ]
     *
     * Output:
     *
     *      -1
     *
     * The input violates the square-matrix requirement.
     *
     *
     * EXAMPLE 12: INVALID CELL VALUE
     *
     * Input:
     *
     *      [
     *          [0, 2],
     *          [0, 0]
     *      ]
     *
     * Output:
     *
     *      -1
     *
     * Only 0 and 1 are accepted.
     *
     *
     * IMPORTANT EDGE-CASE CHECKLIST:
     *
     *      [x] Null grid
     *      [x] Empty grid
     *      [x] Null row
     *      [x] Non-square matrix
     *      [x] Invalid binary values
     *      [x] Blocked starting cell
     *      [x] Blocked destination cell
     *      [x] Start equals destination
     *      [x] Direct diagonal path
     *      [x] Path requiring multiple levels
     *      [x] Destination unreachable
     *      [x] Multiple shortest paths
     *      [x] All cells open
     *      [x] Diagonal movement through blocked orthogonal neighbors
     *
     *
     * =================================================================================
     * WHICH SOLUTION SHOULD YOU PROPOSE IN AN INTERVIEW?
     * =================================================================================
     *
     * FIRST: Explain the graph model.
     *
     *      Every open cell is a vertex.
     *      Every eight-directional movement is an edge.
     *
     * SECOND: Identify the graph type.
     *
     *      It is an unweighted graph because every movement costs 1.
     *
     * THIRD: Explain the algorithm choice.
     *
     *      BFS finds the shortest path in an unweighted graph.
     *
     * FOURTH: Explain the visited structure.
     *
     *      A boolean[][] visited matrix prevents revisiting cells.
     *      Mark a cell when enqueueing, not when dequeuing.
     *
     * FIFTH: Explain path length.
     *
     *      The starting cell counts as 1.
     *      Process BFS level by level.
     *      Increment the path length after each complete level.
     *
     * SIXTH: State complexity.
     *
     *      V = n^2
     *      E = O(V), because every cell has at most eight neighbors.
     *
     *      Time:  O(V + E) = O(n^2)
     *      Space: O(V)     = O(n^2)
     *
     *
     * =================================================================================
     * WHEN ARE THE OTHER GRAPH ALGORITHMS RELEVANT?
     * =================================================================================
     *
     * BFS:
     *      All edges have equal weight.
     *      Best match for this problem.
     *
     * Bidirectional BFS:
     *      Single source and single destination.
     *      Can reduce explored nodes in suitable search spaces.
     *
     * Dijkstra:
     *      Non-negative edges with potentially different weights.
     *      Unnecessary overhead when all edges cost 1.
     *
     * A*:
     *      Single destination and a useful admissible heuristic.
     *      Can guide exploration toward the destination.
     *
     * DFS:
     *      Useful for reachability and exhaustive search.
     *      Not the natural shortest-path algorithm for an unweighted graph.
     *
     * 0-1 BFS:
     *      Useful when edge weights are only 0 or 1.
     *      Not applicable because every movement here costs 1.
     *
     * Bellman-Ford:
     *      Useful for shortest paths with negative edge weights.
     *      Not applicable here.
     *
     * Floyd-Warshall:
     *      Computes all-pairs shortest paths.
     *      Excessive for a single-source, single-destination query.
     *
     * Union-Find:
     *      Useful for connectivity queries.
     *      Does not directly calculate shortest path lengths.
     *
     *
     * =================================================================================
     * FINAL TAKEAWAY
     * =================================================================================
     *
     * For LeetCode 1091, the optimal standard solution is BFS.
     *
     *      Time Complexity:  O(n^2)
     *      Space Complexity: O(n^2)
     *
     * Learn to recognize this pattern:
     *
     *      Grid + shortest path + equal movement cost
     *                          |
     *                          v
     *                         BFS
     *
     * If movement costs become different:
     *
     *      Non-negative different costs -> Dijkstra
     *      Only 0/1 costs               -> 0-1 BFS
     *      Useful destination heuristic -> A*
     *
     * If you can clearly explain why BFS is correct, why visited cells
     * are marked during enqueue, why the starting distance is 1, and
     * why each cell is processed at most once, you have covered the
     * important interview reasoning for this problem.
     */
}

