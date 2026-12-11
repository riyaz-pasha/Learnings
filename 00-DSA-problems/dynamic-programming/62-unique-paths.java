import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Unique Paths (LeetCode 62)
 * There is a robot on an `m x n` grid. The robot starts at the top-left corner 
 * `grid[0][0]` and tries to reach the bottom-right corner `grid[m - 1][n - 1]`. 
 * The robot can only move either DOWN or RIGHT at any point in time.
 * 
 * Given the two integers `m` and `n`, return the number of possible unique 
 * paths that the robot can take to reach the bottom-right corner.
 * 
 * Constraints:
 * 1 <= m, n <= 100
 * The test cases are generated so that the answer <= 2 * 10^9.
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, Unique Paths is the foundational 2D Grid DP problem. 
 * Showing how it evolves from exponential recursion to O(min(m, n)) space DP, 
 * and finally to O(1) space Combinatorics, demonstrates deep algorithmic mastery.
 * 
 * Q: "Can the total number of paths overflow a 32-bit signed integer?"
 * A: The problem guarantees the final answer is <= 2 * 10^9, which fits inside 
 *    a signed 32-bit `int` (max ~2.14 * 10^9). However, if we compute the answer 
 *    using the Combinatorics formula (nCr), intermediate numerator products 
 *    WILL exceed 2^31 - 1, so we must use `long` during intermediate math.
 * 
 * Q: "What if the grid has only 1 row (`m = 1`) or 1 column (`n = 1`)?"
 * A: There is strictly 1 unique path (moving straight right or straight down). 
 *    Even a 1 x 1 grid (`m = 1, n = 1`) has 1 trivial path (already at target).
 * 
 * CRITICAL SENIOR INSIGHT - WHY DP WORKS & HOW TO PICK THE SMALLER DIMENSION:
 * "Because the robot only moves DOWN and RIGHT, the movement graph is a 
 * Directed Acyclic Graph (DAG)—the robot can never revisit a cell or form a 
 * cycle. Furthermore, when optimizing 2D Tabulation down to a 1D rolling array, 
 * always allocate the 1D array using `Math.min(m, n)` rather than blindly 
 * picking `n`. For a 1000 x 2 grid, that drops space from 1000 ints to 2 ints."
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "To land on cell `(row, col)`, the robot must have stepped either:
 *   1. DOWN from the cell directly above: `(row - 1, col)`
 *   2. RIGHT from the cell directly to the left: `(row, col - 1)`
 * 
 * Since these two sets of paths are completely disjoint, the total number of 
 * ways to reach `(row, col)` is simply their sum:
 *   `paths[row][col] = paths[row - 1][col] + paths[row][col - 1]`
 * 
 * Base Cases:
 * - Every cell in the top row `(0, col)` can only be reached by moving strictly 
 *   RIGHT from `(0, 0)` -> 1 way.
 * - Every cell in the leftmost column `(row, 0)` can only be reached by moving 
 *   strictly DOWN from `(0, 0)` -> 1 way."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D & 1D Rolling Array)
 * ----------------------------------------------------------------------------
 * Example: totalRows = 3, totalCols = 4
 * 
 * 2D Grid Construction:
 *        col 0   col 1   col 2   col 3
 * row 0 [  1,      1,      1,      1  ]   <- Base case: only RIGHT moves
 * row 1 [  1,      2,      3,      4  ]   <- e.g., (1,2) = top(1) + left(2) = 3
 * row 2 [  1,      3,      6,     10  ]   <- Target (2,3) = top(4) + left(6) = 10
 * 
 * 1D Rolling Array Trace (array size = 4):
 * - Init (Row 0): [ 1, 1, 1, 1 ]
 * - Row 1 update:
 *     col 1: 1 (above) + 1 (left) = 2  -> [ 1, 2, 1, 1 ]
 *     col 2: 1 (above) + 2 (left) = 3  -> [ 1, 2, 3, 1 ]
 *     col 3: 1 (above) + 3 (left) = 4  -> [ 1, 2, 3, 4 ]
 * - Row 2 update:
 *     col 1: 2 (above) + 1 (left) = 3  -> [ 1, 3, 3, 4 ]
 *     col 2: 3 (above) + 3 (left) = 6  -> [ 1, 3, 6, 4 ]
 *     col 3: 4 (above) + 6 (left) = 10 -> [ 1, 3, 6, 10 ]
 * 
 * Final Answer: 10.
 */
public class UniquePaths {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Start at `(0, 0)` and recursively explore both valid moves (DOWN 
     * and RIGHT) until reaching the target `(totalRows - 1, totalCols - 1)` 
     * or stepping out of grid boundaries.
     * 
     * TIME COMPLEXITY REASONING: O(2^(M + N))
     * - Every valid path from `(0, 0)` to `(M - 1, N - 1)` takes exactly 
     *   `(M - 1)` down steps and `(N - 1)` right steps, for a total path 
     *   length of `M + N - 2` steps.
     * - At each step, the recursion branches into 2 sub-calls, forming a 
     *   binary recursion tree of depth `M + N - 2`.
     * - Specifically, the recursion tree has C(M + N - 2, M - 1) leaves, 
     *   which grows exponentially as O(2^(M + N)).
     * 
     * SPACE COMPLEXITY REASONING: O(M + N)
     * - No auxiliary heap data structures are allocated.
     * - The recursion call stack reaches a maximum depth equal to the number 
     *   of steps to the target: `(M - 1) + (N - 1) + 1 = O(M + N)`.
     */
    public int uniquePathsRecursive(int totalRows, int totalCols) {
        // Defensive check for invalid grid dimensions
        if (totalRows <= 0 || totalCols <= 0) {
            return 0;
        }

        // Start exploring from the top-left origin cell (0, 0)
        return countPathsRecursive(0, 0, totalRows, totalCols);
    }

    /**
     * Recursive helper that returns the number of unique paths from 
     * `(currentRow, currentCol)` to `(totalRows - 1, totalCols - 1)`.
     */
    private int countPathsRecursive(int currentRow, int currentCol, int totalRows, int totalCols) {
        int targetRow = totalRows - 1;
        int targetCol = totalCols - 1;

        // BASE CASE 1 (Success): We arrived at the bottom-right destination.
        // This represents 1 complete, valid path.
        if (currentRow == targetRow && currentCol == targetCol) {
            return 1;
        }

        // BASE CASE 2 (Out of Bounds): The robot stepped off the bottom or right edge.
        // No valid path can continue from outside the grid.
        if (currentRow > targetRow || currentCol > targetCol) {
            return 0;
        }

        // Universe 1: Move one cell DOWN and count all valid paths from there
        int pathsGoingDown = countPathsRecursive(currentRow + 1, currentCol, totalRows, totalCols);

        // Universe 2: Move one cell RIGHT and count all valid paths from there
        int pathsGoingRight = countPathsRecursive(currentRow, currentCol + 1, totalRows, totalCols);

        // Total paths from `(currentRow, currentCol)` is the sum of both choices
        int totalPathsFromCell = pathsGoingDown + pathsGoingRight;
        return totalPathsFromCell;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Stepping DOWN then RIGHT lands on the exact same cell `(1, 1)` as 
     * stepping RIGHT then DOWN. Instead of recomputing the remaining paths from 
     * `(1, 1)` repeatedly, cache the result for every `(currentRow, currentCol)` 
     * in a 2D `memoTable`.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - There are `M * N` unique `(currentRow, currentCol)` states in the grid.
     * - Because each state's result is cached in `memoTable`, the body of 
     *   `countPathsMemo` executes at most once per cell.
     * - Each cell performs O(1) work (two recursive lookups + one addition), 
     *   resulting in O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `memoTable` stores `M * N` integers -> O(M * N) heap memory.
     * - The recursion call stack adds O(M + N) stack frames, which is 
     *   asymptotically dominated by O(M * N).
     */
    public int uniquePathsMemo(int totalRows, int totalCols) {
        if (totalRows <= 0 || totalCols <= 0) {
            return 0;
        }

        // Allocate a 2D cache where `memoTable[row][col]` stores the number of 
        // unique paths from `(row, col)` to the bottom-right corner.
        int[][] memoTable = new int[totalRows][totalCols];

        // Fill with -1 to signify that no cell has been computed yet
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, -1);
        }

        return countPathsMemo(0, 0, totalRows, totalCols, memoTable);
    }

    /**
     * Top-down memoized helper to compute paths from `(currentRow, currentCol)`.
     */
    private int countPathsMemo(int currentRow, int currentCol, int totalRows, int totalCols, int[][] memoTable) {
        int targetRow = totalRows - 1;
        int targetCol = totalCols - 1;

        // Base Case 1: Reached destination
        if (currentRow == targetRow && currentCol == targetCol) {
            return 1;
        }

        // Base Case 2: Stepped outside grid boundaries
        if (currentRow > targetRow || currentCol > targetCol) {
            return 0;
        }

        // Cache Hit: Return the already-computed path count in O(1) time
        if (memoTable[currentRow][currentCol] != -1) {
            return memoTable[currentRow][currentCol];
        }

        // Cache Miss: Compute paths via DOWN and RIGHT transitions
        int pathsGoingDown = countPathsMemo(currentRow + 1, currentCol, totalRows, totalCols, memoTable);
        int pathsGoingRight = countPathsMemo(currentRow, currentCol + 1, totalRows, totalCols, memoTable);

        int totalPathsFromCell = pathsGoingDown + pathsGoingRight;

        // Store the computed result in `memoTable` before returning
        memoTable[currentRow][currentCol] = totalPathsFromCell;
        return totalPathsFromCell;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Eliminate recursion stack overhead by filling an `M x N` DP grid 
     * iteratively from top-left `(0, 0)` to bottom-right `(M - 1, N - 1)`.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - Initializing the first column takes O(M) iterations.
     * - Initializing the first row takes O(N) iterations.
     * - The nested loops visit the remaining `(M - 1) * (N - 1)` interior cells 
     *   once each, performing O(1) work per cell -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `pathsGrid` allocates a 2D primitive array of size `M * N` -> O(M * N) space.
     * - Unlike Memoization, recursion stack space is O(1).
     */
    public int uniquePathsTabulation2D(int totalRows, int totalCols) {
        if (totalRows <= 0 || totalCols <= 0) {
            return 0;
        }

        // pathsGrid[row][col] = total unique paths from (0, 0) to (row, col)
        int[][] pathsGrid = new int[totalRows][totalCols];

        // Base Case 1: Every cell in column 0 can only be reached by moving strictly DOWN
        for (int row = 0; row < totalRows; row++) {
            pathsGrid[row][0] = 1;
        }

        // Base Case 2: Every cell in row 0 can only be reached by moving strictly RIGHT
        for (int col = 0; col < totalCols; col++) {
            pathsGrid[0][col] = 1;
        }

        // Populate interior cells row-by-row, left-to-right
        for (int row = 1; row < totalRows; row++) {
            for (int col = 1; col < totalCols; col++) {
                // Paths arriving from the cell directly above
                int pathsFromAbove = pathsGrid[row - 1][col];

                // Paths arriving from the cell directly to the left
                int pathsFromLeft = pathsGrid[row][col - 1];

                // Sum both incoming directions to get total paths to (row, col)
                pathsGrid[row][col] = pathsFromAbove + pathsFromLeft;
            }
        }

        // The bottom-right cell holds the total paths across the entire grid
        return pathsGrid[totalRows - 1][totalCols - 1];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 1D Tabulation (L4/L5 DP Target)
     * ========================================================================
     * Idea: Notice that computing row `i` ONLY ever reads values from row `i - 1` 
     * (`pathsFromAbove`) and the newly updated element to its left (`pathsFromLeft`). 
     * We can collapse the 2D `M x N` table into a single 1D rolling array!
     * 
     * Furthermore, because `uniquePaths(m, n) == uniquePaths(n, m)` by symmetry, 
     * we size the 1D array using `Math.min(totalRows, totalCols)` so even a 
     * tall, narrow grid (e.g., 1000 x 2) uses minimal memory.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - The outer loop runs `max(M, N)` times and the inner loop runs `min(M, N)` 
     *   times, visiting every cell in the `M x N` grid once -> O(M * N) time.
     * 
     * SPACE COMPLEXITY REASONING: O(min(M, N))
     * - `rollingRowPaths` allocates a single 1D integer array of length 
     *   `min(M, N)` -> O(min(M, N)) auxiliary space.
     */
    public int uniquePathsSpaceOptimized1D(int totalRows, int totalCols) {
        if (totalRows <= 0 || totalCols <= 0) {
            return 0;
        }

        // Ensure the 1D array always spans the SMALLER dimension for optimal memory
        int outerSteps = Math.max(totalRows, totalCols);
        int innerWidth = Math.min(totalRows, totalCols);

        // `rollingRowPaths[col]` represents the number of paths to reach `col` 
        // in the current row being processed
        int[] rollingRowPaths = new int[innerWidth];

        // Initialize all entries to 1 (representing the first row/column base case)
        Arrays.fill(rollingRowPaths, 1);

        // Process each subsequent slice from index 1 up to `outerSteps - 1`
        for (int step = 1; step < outerSteps; step++) {
            // Start at `col = 1` because `rollingRowPaths[0]` is always 1 (leftmost edge)
            for (int col = 1; col < innerWidth; col++) {
                // Before overwriting `rollingRowPaths[col]`, it holds the value from the previous slice
                int pathsFromAbove = rollingRowPaths[col];

                // `rollingRowPaths[col - 1]` was already updated in this loop iteration
                int pathsFromLeft = rollingRowPaths[col - 1];

                // Update the current cell with the sum of top and left incoming paths
                rollingRowPaths[col] = pathsFromAbove + pathsFromLeft;
            }
        }

        // The last element in the rolling array contains the answer for the destination
        return rollingRowPaths[innerWidth - 1];
    }

    /**
     * ========================================================================
     * APPROACH 5: Combinatorics / Closed-Form Math (L5 Optimal Target)
     * ========================================================================
     * Idea: Every valid path from `(0, 0)` to `(m - 1, n - 1)` is a sequence of 
     * exact length `totalMoves = (m - 1) + (n - 1)`, consisting of `(m - 1)` DOWN 
     * moves and `(n - 1)` RIGHT moves.
     * 
     * Once we choose WHICH `(m - 1)` positions out of `totalMoves` are DOWN moves, 
     * the remaining `(n - 1)` positions are forced to be RIGHT moves.
     * Therefore, the answer is simply the binomial coefficient:
     *   C(m + n - 2, m - 1) = C(totalMoves, min(m - 1, n - 1))
     * 
     * To compute `C(N, K)` without factorial overflow:
     *   C(N, K) = [ (N - K + 1) * (N - K + 2) * ... * N ] / [ 1 * 2 * ... * K ]
     * Multiplying by `(N - K + i)` and dividing by `i` at each step `i = 1..K` 
     * is mathematically guaranteed to produce an exact integer at every iteration 
     * (because any `i` consecutive integers contain a multiple of `i!`).
     * 
     * TIME COMPLEXITY REASONING: O(min(M, N))
     * - The loop executes `K = min(M - 1, N - 1)` iterations, performing one 
     *   multiplication and one division in O(1) time per step -> O(min(M, N)).
     * 
     * SPACE COMPLEXITY REASONING: O(1)
     * - Uses only a constant number of primitive scalar variables (`long` and `int`).
     */
    public int uniquePathsCombinatorics(int totalRows, int totalCols) {
        if (totalRows <= 0 || totalCols <= 0) {
            return 0;
        }

        int downMovesRequired = totalRows - 1;
        int rightMovesRequired = totalCols - 1;

        // Total steps required to travel from top-left to bottom-right
        int totalMoves = downMovesRequired + rightMovesRequired;

        // Exploit symmetry C(N, K) == C(N, N - K) to minimize loop iterations
        int smallerMoveCount = Math.min(downMovesRequired, rightMovesRequired);

        // Use 64-bit `long` to prevent intermediate multiplication overflow before division
        long combinations = 1L;

        for (int step = 1; step <= smallerMoveCount; step++) {
            int numeratorFactor = totalMoves - smallerMoveCount + step;
            combinations = (combinations * numeratorFactor) / step;
        }

        return (int) combinations;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new UniquePaths();

        record TestCase(int m, int n, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(3, 7, 28),             // Example 1
            new TestCase(3, 2, 3),              // Example 2
            new TestCase(1, 1, 1),              // Edge case: 1x1 grid (already at destination)
            new TestCase(1, 10, 1),             // Edge case: single row
            new TestCase(10, 1, 1),             // Edge case: single column
            new TestCase(10, 10, 48620),        // Square grid
            new TestCase(51, 9, 1916797311)     // Near 2 * 10^9 limit (tests intermediate long overflow)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Grid     : " + tc.m + " x " + tc.n);
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential blowup on larger grids
            if (tc.m + tc.n <= 20) {
                System.out.println("Recursive (Brute)  : " + solver.uniquePathsRecursive(tc.m, tc.n));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^(M+N)) for M+N > 20)");
            }

            System.out.println("Memoization        : " + solver.uniquePathsMemo(tc.m, tc.n));
            System.out.println("Tabulation 2D      : " + solver.uniquePathsTabulation2D(tc.m, tc.n));
            System.out.println("Space Optimized 1D : " + solver.uniquePathsSpaceOptimized1D(tc.m, tc.n));
            System.out.println("Combinatorics O(1) : " + solver.uniquePathsCombinatorics(tc.m, tc.n));
            System.out.println();
        }
    }
}
















































import java.util.Arrays;

class UniquePaths {
    // O(m x n) time and space complexity
    public int uniquePaths(int m, int n) {
        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 || j == 0) {
                    dp[i][j] = 1;
                } else {
                    dp[i][j] = dp[i - 1][j] + dp[i][j - 1];
                }
            }
        }
        return dp[m - 1][n - 1];
    }

    public int uniquePaths1(int m, int n) {
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                dp[j] = dp[j] + dp[j - 1];
            }
        }
        return dp[n - 1];
    }

    // Time Complexity: O(m * n)
    // Space Complexity: O(m * n)
    public int uniquePaths2(int m, int n) {
        int[][] dp = new int[m][n];

        // Initialize the first column (i.e., dp[i][0])
        for (int i = 0; i < m; i++) {
            dp[i][0] = 1;
        }

        // Initialize the first row (i.e., dp[0][j])
        for (int j = 0; j < n; j++) {
            dp[0][j] = 1;
        }

        // Fill the rest of the dp table
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                dp[i][j] = dp[i - 1][j] + dp[i][j - 1];
            }
        }

        return dp[m - 1][n - 1];
    }

    public int uniquePathsRec(int m, int n) {
        if (m <= 0 || n <= 0)
            return 0;
        if (m == 1 || n == 1)
            return 1;
        return uniquePathsRec(m - 1, n) + uniquePathsRec(m, n - 1);
    }
}
