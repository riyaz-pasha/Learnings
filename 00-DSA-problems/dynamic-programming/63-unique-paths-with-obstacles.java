/**
 * LeetCode 63: Unique Paths II
 *
 * Problem:
 * A robot starts at the top-left cell (0, 0) and wants to reach the
 * bottom-right cell (rows - 1, cols - 1).
 *
 * It can only move:
 *   1. Right
 *   2. Down
 *
 * Grid values:
 *   0 -> Empty cell
 *   1 -> Obstacle
 *
 * Return the number of unique paths that avoid obstacles.
 *
 * Dynamic Programming Approaches:
 *
 * 1. Recursion (Top-Down, Without Memoization)
 * 2. Recursion + Memoization (Top-Down DP)
 * 3. Tabulation (Bottom-Up DP)
 * 4. Space-Optimized Tabulation (1D DP)
 *
 * Recurrence:
 *
 * If the current cell is an obstacle:
 *     paths(row, col) = 0
 *
 * If the current cell is the starting cell:
 *     paths(0, 0) = 1
 *
 * Otherwise:
 *     paths(row, col) =
 *         paths(row - 1, col) + paths(row, col - 1)
 *
 * Explanation:
 * Every path reaching the current cell must come from either:
 *   1. The cell directly above it.
 *   2. The cell directly to its left.
 *
 * Therefore, total paths = paths from above + paths from left.
 */
class UniquePathsWithObstacles {

    // ================================================================
    // APPROACH 1: RECURSION (TOP-DOWN WITHOUT MEMOIZATION)
    // ================================================================

    /**
     * Start from the destination and recursively calculate the number
     * of paths that can reach it from the starting cell.
     *
     * We recursively move UP and LEFT because we are calculating
     * the number of paths leading to the current cell.
     *
     * Base Cases:
     *
     * 1. Out of bounds:
     *    No valid path can come from an invalid cell.
     *
     * 2. Obstacle:
     *    We cannot enter an obstacle cell.
     *
     * 3. Starting cell:
     *    There is exactly one way to reach the starting cell:
     *    we are already there.
     *
     * Recurrence:
     *
     * paths(row, col) =
     *     paths(row - 1, col) + paths(row, col - 1)
     *
     * Time Complexity:
     *     O(2^(rows + cols))
     *
     * Explanation:
     *     Every non-base recursive call can generate two more calls:
     *     one for the cell above and one for the cell to the left.
     *
     *     The recursion tree contains exponentially many calls
     *     in the worst case.
     *
     *     A tighter upper bound for the number of recursive paths
     *     is O(C(rows + cols, rows)), which is also exponential.
     *
     * Space Complexity:
     *     O(rows + cols)
     *
     * Explanation:
     *     The maximum recursion depth is rows + cols - 1 because
     *     each recursive path moves only UP or LEFT.
     *
     *     This space is used by the recursion call stack.
     *
     * Note:
     *     This approach is inefficient because the same cells
     *     are recalculated repeatedly.
     */
    public int uniquePathsWithObstaclesRecursion(int[][] obstacleGrid) {

        int rows = obstacleGrid.length;
        int cols = obstacleGrid[0].length;

        // Start recursion from the destination cell.
        return countPathsRecursively(
                obstacleGrid,
                rows - 1,
                cols - 1
        );
    }

    /**
     * Returns the number of valid paths from (0, 0)
     * to the specified cell (row, col).
     */
    private int countPathsRecursively(
            int[][] obstacleGrid,
            int row,
            int col
    ) {

        // ------------------------------------------------------------
        // BASE CASE 1: OUT OF BOUNDS
        // ------------------------------------------------------------

        // If we move above the first row or left of the first column,
        // we have reached an invalid cell.
        //
        // Such a cell contributes zero valid paths.
        if (row < 0 || col < 0) {
            return 0;
        }

        // ------------------------------------------------------------
        // BASE CASE 2: OBSTACLE
        // ------------------------------------------------------------

        // We cannot enter a cell containing an obstacle.
        //
        // Therefore, no valid path can reach this cell.
        if (obstacleGrid[row][col] == 1) {
            return 0;
        }

        // ------------------------------------------------------------
        // BASE CASE 3: STARTING CELL
        // ------------------------------------------------------------

        // The starting cell has exactly one path to itself:
        // the path consisting of staying at the starting position.
        //
        // If it is an obstacle, the obstacle check above returns 0.
        if (row == 0 && col == 0) {
            return 1;
        }

        // ------------------------------------------------------------
        // RECURSIVE CASE
        // ------------------------------------------------------------

        // Number of paths coming from the cell directly above.
        int pathsFromAbove = countPathsRecursively(
                obstacleGrid,
                row - 1,
                col
        );

        // Number of paths coming from the cell directly to the left.
        int pathsFromLeft = countPathsRecursively(
                obstacleGrid,
                row,
                col - 1
        );

        // Every path reaching the current cell must come from
        // either above or the left.
        return pathsFromAbove + pathsFromLeft;
    }


    // ================================================================
    // APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
    // ================================================================

    /**
     * Same recursive approach, but we store the result of every cell
     * so that we never calculate the same cell more than once.
     *
     * Memoization:
     *
     * memo[row][col] stores the number of valid paths from
     * (0, 0) to (row, col).
     *
     * However, we are using the recursive function to calculate
     * the answer from the destination toward the starting cell.
     *
     * Therefore, memo[row][col] represents the number of paths
     * leading to that particular cell.
     *
     * Initialization:
     *
     *     -1 -> Cell has not been calculated yet.
     *      0 -> Cell has zero valid paths.
     *     >0 -> Cell has a calculated number of valid paths.
     *
     * Time Complexity:
     *     O(rows * cols)
     *
     * Explanation:
     *     Each valid cell is calculated only once.
     *
     *     After calculating a cell, its result is stored in memo.
     *     Every subsequent call for that cell returns the cached
     *     result in O(1).
     *
     *     Each cell performs constant work apart from its two
     *     recursive calls.
     *
     * Space Complexity:
     *     O(rows * cols)
     *
     * Explanation:
     *     Memoization table requires O(rows * cols) space.
     *
     *     Recursion stack requires O(rows + cols) additional space.
     *
     *     Total:
     *         O(rows * cols) + O(rows + cols)
     *         = O(rows * cols)
     */
    public int uniquePathsWithObstaclesMemoization(int[][] obstacleGrid) {

        int rows = obstacleGrid.length;
        int cols = obstacleGrid[0].length;

        // Memoization table:
        // memo[row][col] stores the number of paths to that cell.
        int[][] memo = new int[rows][cols];

        // Java initializes int arrays with 0.
        //
        // But zero is a valid answer for a cell, so we cannot use
        // zero to indicate that the cell has not been calculated.
        //
        // Initialize every cell with -1 to indicate "not calculated".
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                memo[row][col] = -1;
            }
        }

        // Calculate the answer for the destination using memoization.
        return countPathsWithMemoization(
                obstacleGrid,
                rows - 1,
                cols - 1,
                memo
        );
    }

    /**
     * Recursive function with memoization.
     *
     * Returns the number of valid paths to (row, col).
     */
    private int countPathsWithMemoization(
            int[][] obstacleGrid,
            int row,
            int col,
            int[][] memo
    ) {

        // ------------------------------------------------------------
        // BASE CASE 1: OUT OF BOUNDS
        // ------------------------------------------------------------

        if (row < 0 || col < 0) {
            return 0;
        }

        // ------------------------------------------------------------
        // BASE CASE 2: OBSTACLE
        // ------------------------------------------------------------

        if (obstacleGrid[row][col] == 1) {
            return 0;
        }

        // ------------------------------------------------------------
        // BASE CASE 3: STARTING CELL
        // ------------------------------------------------------------

        if (row == 0 && col == 0) {
            return 1;
        }

        // ------------------------------------------------------------
        // MEMOIZATION CHECK
        // ------------------------------------------------------------

        // If this cell has already been calculated,
        // return the stored result instead of recalculating it.
        if (memo[row][col] != -1) {
            return memo[row][col];
        }

        // ------------------------------------------------------------
        // RECURSIVE CASE
        // ------------------------------------------------------------

        // Calculate the number of paths coming from above.
        int pathsFromAbove = countPathsWithMemoization(
                obstacleGrid,
                row - 1,
                col,
                memo
        );

        // Calculate the number of paths coming from the left.
        int pathsFromLeft = countPathsWithMemoization(
                obstacleGrid,
                row,
                col - 1,
                memo
        );

        // Total number of paths reaching the current cell.
        int totalPaths = pathsFromAbove + pathsFromLeft;

        // ------------------------------------------------------------
        // STORE THE RESULT
        // ------------------------------------------------------------

        // Save the calculated result so that future calls
        // can reuse it directly.
        memo[row][col] = totalPaths;

        return totalPaths;
    }


    // ================================================================
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // ================================================================

    /**
     * Instead of starting from the destination and recursively
     * calculating previous cells, we calculate the answer
     * iteratively from the starting cell toward the destination.
     *
     * DP Definition:
     *
     *     dp[row][col] = number of valid paths to (row, col)
     *
     * Base Case:
     *
     *     dp[0][0] = 1, if the starting cell is empty.
     *     dp[0][0] = 0, if the starting cell is an obstacle.
     *
     * Transition:
     *
     *     If current cell is an obstacle:
     *         dp[row][col] = 0
     *
     *     Otherwise:
     *         dp[row][col] =
     *             dp[row - 1][col] + dp[row][col - 1]
     *
     * First Row:
     *
     *     Cells can only be reached from the left.
     *
     *     If an obstacle appears, all cells after it become
     *     unreachable because we cannot move around it.
     *
     * First Column:
     *
     *     Cells can only be reached from above.
     *
     *     If an obstacle appears, all cells below it become
     *     unreachable because we cannot move around it.
     *
     * Time Complexity:
     *     O(rows * cols)
     *
     * Explanation:
     *     Every cell is visited exactly once.
     *
     * Space Complexity:
     *     O(rows * cols)
     *
     * Explanation:
     *     We create a 2D DP array of size rows * cols.
     *
     *     The input obstacle grid is not counted as auxiliary space.
     */
    public int uniquePathsWithObstaclesTabulation(int[][] obstacleGrid) {

        int rows = obstacleGrid.length;
        int cols = obstacleGrid[0].length;

        // dp[row][col] stores the number of valid paths
        // from the starting cell to the current cell.
        int[][] dp = new int[rows][cols];

        // ------------------------------------------------------------
        // BASE CASE: STARTING CELL
        // ------------------------------------------------------------

        // If the starting cell is blocked, no path can exist.
        //
        // Otherwise, there is exactly one way to reach it:
        // the path consisting of starting there.
        dp[0][0] = obstacleGrid[0][0] == 1 ? 0 : 1;

        // ------------------------------------------------------------
        // INITIALIZE FIRST COLUMN
        // ------------------------------------------------------------

        // In the first column, we can only move DOWN.
        //
        // Therefore, every cell depends on the cell directly above.
        //
        // If the current cell is an obstacle:
        //     It cannot be reached, so dp[row][0] = 0.
        //
        // Otherwise:
        //     It inherits the path count from the cell above.
        //
        // If an obstacle appears above, the previous path count
        // becomes zero and all subsequent cells remain unreachable.
        for (int row = 1; row < rows; row++) {

            if (obstacleGrid[row][0] == 1) {
                dp[row][0] = 0;
            } else {
                dp[row][0] = dp[row - 1][0];
            }
        }

        // ------------------------------------------------------------
        // INITIALIZE FIRST ROW
        // ------------------------------------------------------------

        // In the first row, we can only move RIGHT.
        //
        // Therefore, every cell depends on the cell directly left.
        //
        // If the current cell is an obstacle:
        //     It cannot be reached, so dp[0][col] = 0.
        //
        // Otherwise:
        //     It inherits the path count from the cell to its left.
        //
        // If an obstacle appears before the current cell,
        // the previous path count is zero, so this cell
        // and every subsequent cell remain unreachable.
        for (int col = 1; col < cols; col++) {

            if (obstacleGrid[0][col] == 1) {
                dp[0][col] = 0;
            } else {
                dp[0][col] = dp[0][col - 1];
            }
        }

        // ------------------------------------------------------------
        // FILL THE REMAINING DP TABLE
        // ------------------------------------------------------------

        // For every cell except the first row and first column:
        //
        // We can reach it from:
        //     1. The cell directly above.
        //     2. The cell directly to its left.
        //
        // If the current cell is an obstacle, it contributes
        // zero paths regardless of its neighboring cells.
        for (int row = 1; row < rows; row++) {

            for (int col = 1; col < cols; col++) {

                // An obstacle cannot be entered.
                if (obstacleGrid[row][col] == 1) {

                    dp[row][col] = 0;

                } else {

                    // Paths coming from above.
                    int pathsFromAbove = dp[row - 1][col];

                    // Paths coming from the left.
                    int pathsFromLeft = dp[row][col - 1];

                    // Total paths reaching the current cell.
                    dp[row][col] = pathsFromAbove + pathsFromLeft;
                }
            }
        }

        // The destination cell contains the total number
        // of valid paths from the starting cell.
        return dp[rows - 1][cols - 1];
    }


    // ================================================================
    // APPROACH 4: BOTTOM-UP DP (SPACE OPTIMIZED)
    // ================================================================

    /**
     * Optimize the 2D DP table into a 1D array.
     *
     * Observation:
     *
     * While calculating dp[row][col], we only need:
     *
     *     1. dp[row - 1][col] -> Value from the previous row.
     *     2. dp[row][col - 1] -> Value already calculated
     *                             in the current row.
     *
     * We do not need the complete DP table.
     *
     * Therefore, we can use a single array:
     *
     *     dp[col] = number of paths to the current column
     *
     * Before updating dp[col]:
     *
     *     dp[col] contains the value from the previous row.
     *
     * After updating dp[col]:
     *
     *     dp[col] contains the value for the current row.
     *
     * Important:
     *
     *     dp[col]       -> Previous row's value before update.
     *     dp[col - 1]   -> Current row's value after update.
     *
     * This is why we can use:
     *
     *     dp[col] = dp[col] + dp[col - 1]
     *
     * The obstacle case:
     *
     *     dp[col] = 0
     *
     * Why?
     *
     *     An obstacle blocks every path entering that cell.
     *
     *     Setting dp[col] to zero also ensures that subsequent
     *     cells in the same row cannot use paths through it.
     *
     * Time Complexity:
     *     O(rows * cols)
     *
     * Explanation:
     *     Every cell is processed exactly once.
     *
     * Space Complexity:
     *     O(cols)
     *
     * Explanation:
     *     We maintain a single array containing cols elements.
     *
     *     No additional DP table is required.
     *
     *     If cols > rows, we can also transpose the grid logically
     *     or choose the smaller dimension for the array to achieve
     *     O(min(rows, cols)) auxiliary space.
     *
     * This is the most space-efficient of the four approaches
     * without changing the time complexity.
     */
    public int uniquePathsWithObstaclesSpaceOptimized(int[][] obstacleGrid) {

        int rows = obstacleGrid.length;
        int cols = obstacleGrid[0].length;

        // One-dimensional DP array.
        //
        // dp[col] stores the number of paths to the current column.
        //
        // Initially, it represents the first row as we process
        // the grid from top to bottom.
        int[] dp = new int[cols];

        // ------------------------------------------------------------
        // BASE CASE: STARTING CELL
        // ------------------------------------------------------------

        // If the starting cell is an obstacle, no path exists.
        //
        // Otherwise, there is one way to reach the starting cell.
        dp[0] = obstacleGrid[0][0] == 1 ? 0 : 1;

        // ------------------------------------------------------------
        // PROCESS EVERY ROW
        // ------------------------------------------------------------

        // We process the grid row by row, from top to bottom.
        for (int row = 0; row < rows; row++) {

            // Within each row, process columns from left to right.
            for (int col = 0; col < cols; col++) {

                // ----------------------------------------------------
                // CASE 1: CURRENT CELL IS AN OBSTACLE
                // ----------------------------------------------------

                // No valid path can enter this cell.
                //
                // Reset dp[col] to zero.
                //
                // This is important because dp[col] previously
                // contained the path count from the previous row.
                //
                // If we do not reset it, paths from the previous row
                // could incorrectly pass through the obstacle.
                if (obstacleGrid[row][col] == 1) {

                    dp[col] = 0;

                }

                // ----------------------------------------------------
                // CASE 2: CURRENT CELL IS NOT AN OBSTACLE
                // ----------------------------------------------------

                // For every column except the first column,
                // the current cell can receive paths from the left.
                //
                // dp[col] currently contains paths from ABOVE.
                //
                // dp[col - 1] already contains paths from the LEFT
                // in the current row because we process left to right.
                //
                // Therefore:
                //
                // dp[col] = pathsFromAbove + pathsFromLeft
                //
                // Notice that we do not explicitly initialize
                // the first row or first column.
                //
                // The same transition handles both boundaries.
                else if (col > 0) {

                    dp[col] = dp[col] + dp[col - 1];
                }

                // ----------------------------------------------------
                // SPECIAL CASE: FIRST COLUMN
                // ----------------------------------------------------

                // When col == 0, there is no cell to the left.
                //
                // Therefore, we do not add anything.
                //
                // If this cell is not an obstacle, dp[0] retains
                // the number of paths from the cell above.
                //
                // If this is the starting cell, dp[0] was already
                // initialized to 1.
            }
        }

        // After processing the entire grid,
        // dp[cols - 1] contains the number of paths
        // to the bottom-right destination cell.
        return dp[cols - 1];
    }
}

















































class UniquePathsWithObstacles {

    public int uniquePathsWithObstacles(int[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;
        int[][] dp = new int[rows][cols];
        dp[0][0] = grid[0][0] == 1 ? 0 : 1;

        for (int row = 1; row < rows; row++) {
            dp[row][0] = grid[row][0] == 1 ? 0 : dp[row - 1][0];
        }

        for (int col = 1; col < cols; col++) {
            dp[0][col] = grid[0][col] == 1 ? 0 : dp[0][col - 1];
        }

        for (int row = 1; row < rows; row++) {
            for (int col = 1; col < cols; col++) {
                dp[row][col] = grid[row][col] == 1 ? 0 : dp[row - 1][col] + dp[row][col - 1];
            }
        }

        return dp[rows - 1][cols - 1];
    }

    public int uniquePathsWithObstacles2(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[] dp = new int[cols];
        dp[0] = grid[0][0] == 1 ? 0 : 1;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grid[row][col] == 1) {
                    dp[col] = 0;
                } else if (col > 0) {
                    dp[col] += dp[col - 1];
                }
            }
        }

        return dp[cols - 1];
    }

    // 📦 Complexity:
    // Time: O(m * n)
    // Space: O(n) (space-optimized) or O(m * n) (full DP table)

}
