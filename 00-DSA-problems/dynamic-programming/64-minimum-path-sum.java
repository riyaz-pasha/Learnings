/**
 * LeetCode 64: Minimum Path Sum
 *
 * Problem:
 * Given an m x n grid containing non-negative integers,
 * find a path from the top-left cell (0, 0) to the
 * bottom-right cell (m - 1, n - 1) with the minimum sum.
 *
 * Movement:
 *     1. Right
 *     2. Down
 *
 * The path sum includes the values of both the starting
 * cell and the destination cell.
 *
 * Dynamic Programming Approaches:
 *
 *     1. Recursion (Top-Down, Without Memoization)
 *     2. Recursion + Memoization (Top-Down DP)
 *     3. Tabulation (Bottom-Up DP)
 *     4. Space-Optimized Tabulation (1D DP)
 *
 * DP Definition:
 *
 *     dp[row][col] = minimum path sum from (0, 0)
 *                    to (row, col)
 *
 * Base Case:
 *
 *     dp[0][0] = grid[0][0]
 *
 * Recurrence:
 *
 *     dp[row][col] =
 *         grid[row][col] +
 *         min(dp[row - 1][col], dp[row][col - 1])
 *
 * Explanation:
 *
 *     Every path reaching the current cell must come from:
 *
 *         1. The cell directly above.
 *         2. The cell directly to the left.
 *
 *     We choose the path with the smaller accumulated sum
 *     and add the value of the current cell.
 *
 * Note:
 *     This problem does not have obstacles.
 *     Every cell is traversable.
 */
class MinimumPathSum {

    // ================================================================
    // APPROACH 1: RECURSION (TOP-DOWN WITHOUT MEMOIZATION)
    // ================================================================

    /**
     * Start from the destination and recursively determine
     * the minimum path sum required to reach each cell.
     *
     * We recursively move UP and LEFT because we are calculating
     * the minimum path sum from the starting cell to the current cell.
     *
     * Base Cases:
     *
     * 1. Out of bounds:
     *    An invalid cell cannot contribute a valid path.
     *
     * 2. Starting cell:
     *    The minimum path sum to reach the starting cell
     *    is simply its own value.
     *
     * Recurrence:
     *
     *     minPathSum(row, col) =
     *         grid[row][col] +
     *         min(
     *             minPathSum(row - 1, col),
     *             minPathSum(row, col - 1)
     *         )
     *
     * Time Complexity:
     *     O(2^(rows + cols))
     *
     * Explanation:
     *     Every non-base recursive call can generate
     *     two recursive calls:
     *
     *         1. Move UP.
     *         2. Move LEFT.
     *
     *     The same cells are calculated repeatedly,
     *     resulting in an exponential recursion tree.
     *
     *     A tighter upper bound is O(C(rows + cols, rows)),
     *     which is also exponential.
     *
     * Space Complexity:
     *     O(rows + cols)
     *
     * Explanation:
     *     The maximum recursion depth is rows + cols - 1.
     *
     *     This space is used by the recursion call stack.
     */
    public int minPathSumRecursion(int[][] grid) {

        int rows = grid.length;
        int cols = grid[0].length;

        // Start recursion from the destination cell.
        return calculateMinimumPathRecursively(
                grid,
                rows - 1,
                cols - 1
        );
    }

    /**
     * Returns the minimum path sum from the starting cell
     * to the specified cell (row, col).
     */
    private int calculateMinimumPathRecursively(
            int[][] grid,
            int row,
            int col
    ) {

        // ------------------------------------------------------------
        // BASE CASE 1: OUT OF BOUNDS
        // ------------------------------------------------------------

        // If we move above the first row or left of the first column,
        // we have reached an invalid cell.
        //
        // Return a large value so that this invalid path
        // is never selected by Math.min().
        //
        // This is safe because grid values are non-negative
        // and valid path sums are assumed to fit in an int.
        if (row < 0 || col < 0) {
            return Integer.MAX_VALUE;
        }

        // ------------------------------------------------------------
        // BASE CASE 2: STARTING CELL
        // ------------------------------------------------------------

        // The minimum path sum to reach the starting cell
        // is the value of the starting cell itself.
        //
        // There is no previous cell to consider.
        if (row == 0 && col == 0) {
            return grid[0][0];
        }

        // ------------------------------------------------------------
        // RECURSIVE CASE
        // ------------------------------------------------------------

        // Minimum path sum if we arrive from the cell above.
        int minimumPathSumFromAbove =
                calculateMinimumPathRecursively(
                        grid,
                        row - 1,
                        col
                );

        // Minimum path sum if we arrive from the cell to the left.
        int minimumPathSumFromLeft =
                calculateMinimumPathRecursively(
                        grid,
                        row,
                        col - 1
                );

        // Select the smaller path sum from the two directions.
        int minimumPreviousPathSum = Math.min(
                minimumPathSumFromAbove,
                minimumPathSumFromLeft
        );

        // Add the current cell's value to the minimum
        // path sum of the previous cell.
        return grid[row][col] + minimumPreviousPathSum;
    }


    // ================================================================
    // APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
    // ================================================================

    /**
     * Improve the recursive approach by storing the result
     * of every cell in a memoization table.
     *
     * Memoization Definition:
     *
     *     memo[row][col] =
     *         minimum path sum from (0, 0) to (row, col)
     *
     * Initialization:
     *
     *     -1 -> Cell has not been calculated yet.
     *      0 or greater -> Calculated minimum path sum.
     *
     * Since grid values are non-negative, every valid path sum
     * is non-negative.
     *
     * Therefore, -1 is a safe sentinel for an uncalculated cell.
     *
     * Time Complexity:
     *     O(rows * cols)
     *
     * Explanation:
     *     Each cell is calculated only once.
     *
     *     Once calculated, its result is stored in memo.
     *
     *     Every subsequent call returns the cached value in O(1).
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
    public int minPathSumMemoization(int[][] grid) {

        int rows = grid.length;
        int cols = grid[0].length;

        // Memoization table:
        // memo[row][col] stores the minimum path sum
        // from the starting cell to the current cell.
        int[][] memo = new int[rows][cols];

        // Java initializes int arrays with zero.
        //
        // But zero can be a valid minimum path sum.
        //
        // Therefore, initialize all cells to -1
        // to indicate that they have not been calculated yet.
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                memo[row][col] = -1;
            }
        }

        // Calculate the minimum path sum to the destination.
        return calculateMinimumPathWithMemoization(
                grid,
                rows - 1,
                cols - 1,
                memo
        );
    }

    /**
     * Recursive function with memoization.
     *
     * Returns the minimum path sum from (0, 0)
     * to the specified cell (row, col).
     */
    private int calculateMinimumPathWithMemoization(
            int[][] grid,
            int row,
            int col,
            int[][] memo
    ) {

        // ------------------------------------------------------------
        // BASE CASE 1: OUT OF BOUNDS
        // ------------------------------------------------------------

        // An invalid cell cannot be part of a valid path.
        //
        // Return a large value so Math.min() never chooses
        // this invalid direction over a valid direction.
        if (row < 0 || col < 0) {
            return Integer.MAX_VALUE;
        }

        // ------------------------------------------------------------
        // BASE CASE 2: STARTING CELL
        // ------------------------------------------------------------

        // The minimum path sum to reach the starting cell
        // is the value of the starting cell itself.
        if (row == 0 && col == 0) {
            return grid[0][0];
        }

        // ------------------------------------------------------------
        // MEMOIZATION CHECK
        // ------------------------------------------------------------

        // If the minimum path sum for this cell was already calculated,
        // return the cached result.
        //
        // This avoids recalculating the same cell multiple times.
        if (memo[row][col] != -1) {
            return memo[row][col];
        }

        // ------------------------------------------------------------
        // RECURSIVE CASE
        // ------------------------------------------------------------

        // Minimum path sum from the cell above.
        int minimumPathSumFromAbove =
                calculateMinimumPathWithMemoization(
                        grid,
                        row - 1,
                        col,
                        memo
                );

        // Minimum path sum from the cell to the left.
        int minimumPathSumFromLeft =
                calculateMinimumPathWithMemoization(
                        grid,
                        row,
                        col - 1,
                        memo
                );

        // Choose the smaller accumulated path sum.
        int minimumPreviousPathSum = Math.min(
                minimumPathSumFromAbove,
                minimumPathSumFromLeft
        );

        // Add the current cell's value.
        int minimumPathSum =
                grid[row][col] + minimumPreviousPathSum;

        // ------------------------------------------------------------
        // STORE THE RESULT
        // ------------------------------------------------------------

        // Store the calculated result for future calls.
        memo[row][col] = minimumPathSum;

        return minimumPathSum;
    }


    // ================================================================
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // ================================================================

    /**
     * Instead of recursively calculating the answer from
     * the destination, calculate the minimum path sum
     * iteratively from the starting cell toward the destination.
     *
     * DP Definition:
     *
     *     dp[row][col] =
     *         minimum path sum from (0, 0) to (row, col)
     *
     * Base Case:
     *
     *     dp[0][0] = grid[0][0]
     *
     * Transition:
     *
     *     dp[row][col] =
     *         grid[row][col] +
     *         min(dp[row - 1][col], dp[row][col - 1])
     *
     * First Row:
     *
     *     We can only move RIGHT.
     *
     *     Therefore:
     *
     *         dp[0][col] =
     *             dp[0][col - 1] + grid[0][col]
     *
     * First Column:
     *
     *     We can only move DOWN.
     *
     *     Therefore:
     *
     *         dp[row][0] =
     *             dp[row - 1][0] + grid[row][0]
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
     *     We create a 2D DP table containing rows * cols elements.
     *
     *     The input grid is not counted as auxiliary space.
     */
    public int minPathSumTabulation(int[][] grid) {

        int rows = grid.length;
        int cols = grid[0].length;

        // dp[row][col] stores the minimum path sum
        // from the starting cell to the current cell.
        int[][] dp = new int[rows][cols];

        // ------------------------------------------------------------
        // BASE CASE: STARTING CELL
        // ------------------------------------------------------------

        // The starting cell is included in the path sum.
        //
        // There is only one way to reach it:
        // the path consisting of starting there.
        dp[0][0] = grid[0][0];

        // ------------------------------------------------------------
        // INITIALIZE FIRST ROW
        // ------------------------------------------------------------

        // In the first row, we can only move RIGHT.
        //
        // Every cell depends on the cell directly to its left.
        //
        // Therefore, the minimum path sum to each cell
        // is the accumulated sum of all cells before it.
        for (int col = 1; col < cols; col++) {

            dp[0][col] =
                    dp[0][col - 1] + grid[0][col];
        }

        // ------------------------------------------------------------
        // INITIALIZE FIRST COLUMN
        // ------------------------------------------------------------

        // In the first column, we can only move DOWN.
        //
        // Every cell depends on the cell directly above.
        //
        // Therefore, the minimum path sum to each cell
        // is the accumulated sum of all cells before it.
        for (int row = 1; row < rows; row++) {

            dp[row][0] =
                    dp[row - 1][0] + grid[row][0];
        }

        // ------------------------------------------------------------
        // FILL THE REMAINING DP TABLE
        // ------------------------------------------------------------

        // For every cell except the first row and first column:
        //
        // We can reach it from:
        //
        //     1. The cell directly above.
        //     2. The cell directly to its left.
        //
        // Choose the direction with the smaller path sum.
        //
        // Add the current cell's value to that minimum.
        for (int row = 1; row < rows; row++) {

            for (int col = 1; col < cols; col++) {

                // Minimum path sum if we arrive from above.
                int minimumPathSumFromAbove = dp[row - 1][col];

                // Minimum path sum if we arrive from the left.
                int minimumPathSumFromLeft = dp[row][col - 1];

                // Select the cheaper previous path
                // and add the current cell's value.
                dp[row][col] =
                        grid[row][col]
                                + Math.min(
                                        minimumPathSumFromAbove,
                                        minimumPathSumFromLeft
                                );
            }
        }

        // The destination contains the minimum total path sum.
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
     *     2. dp[row][col - 1] -> Value from the current row.
     *
     * We do not need the complete DP table.
     *
     * Therefore, we can use a single array:
     *
     *     dp[col] = minimum path sum to the current column
     *
     * Before updating dp[col]:
     *
     *     dp[col] contains the minimum path sum
     *     from the cell directly ABOVE.
     *
     * After updating dp[col]:
     *
     *     dp[col] contains the minimum path sum
     *     for the current row.
     *
     * Important:
     *
     *     dp[col]       -> Previous row's value before update.
     *     dp[col - 1]   -> Current row's value after update.
     *
     * Therefore:
     *
     *     dp[col] = grid[row][col]
     *               + min(dp[col], dp[col - 1])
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
     *     We maintain a single array of size cols.
     *
     *     No additional DP table is required.
     *
     *     If desired, the grid can be processed with the smaller
     *     dimension as the DP array length, achieving
     *     O(min(rows, cols)) auxiliary space.
     */
    public int minPathSumSpaceOptimized(int[][] grid) {

        int rows = grid.length;
        int cols = grid[0].length;

        // One-dimensional DP array.
        //
        // dp[col] stores the minimum path sum
        // to the current column.
        //
        // Initially, it will represent the first row.
        int[] dp = new int[cols];

        // ------------------------------------------------------------
        // BASE CASE: STARTING CELL
        // ------------------------------------------------------------

        // The minimum path sum to the starting cell
        // is the starting cell's own value.
        dp[0] = grid[0][0];

        // ------------------------------------------------------------
        // INITIALIZE FIRST ROW
        // ------------------------------------------------------------

        // In the first row, we can only move RIGHT.
        //
        // Therefore, each cell accumulates the path sum
        // from the cell directly to its left.
        //
        // At this point:
        //
        //     dp[col] = minimum path sum to (0, col)
        for (int col = 1; col < cols; col++) {

            dp[col] =
                    dp[col - 1] + grid[0][col];
        }

        // ------------------------------------------------------------
        // PROCESS REMAINING ROWS
        // ------------------------------------------------------------

        // We process the grid from top to bottom.
        //
        // Before processing a row:
        //
        //     dp[col] contains the previous row's minimum path sum.
        //
        // After processing a row:
        //
        //     dp[col] contains the current row's minimum path sum.
        for (int row = 1; row < rows; row++) {

            // --------------------------------------------------------
            // UPDATE FIRST COLUMN
            // --------------------------------------------------------

            // In the first column, we can only move DOWN.
            //
            // dp[0] contains the previous row's minimum path sum.
            //
            // Add the current cell's value to that accumulated sum.
            dp[0] += grid[row][0];

            // --------------------------------------------------------
            // UPDATE REMAINING COLUMNS
            // --------------------------------------------------------

            // Process columns from LEFT to RIGHT.
            //
            // This ordering is important because dp[col - 1]
            // must already contain the value for the current row.
            for (int col = 1; col < cols; col++) {

                // ----------------------------------------------------
                // VALUE FROM ABOVE
                // ----------------------------------------------------

                // dp[col] has NOT been updated for this row yet.
                //
                // Therefore, it still contains the minimum path sum
                // from the cell directly above.
                int minimumPathSumFromAbove = dp[col];

                // ----------------------------------------------------
                // VALUE FROM LEFT
                // ----------------------------------------------------

                // dp[col - 1] has ALREADY been updated for this row.
                //
                // Therefore, it contains the minimum path sum
                // from the cell directly to the left.
                int minimumPathSumFromLeft = dp[col - 1];

                // ----------------------------------------------------
                // TRANSITION
                // ----------------------------------------------------

                // Choose the cheaper previous path.
                int minimumPreviousPathSum = Math.min(
                        minimumPathSumFromAbove,
                        minimumPathSumFromLeft
                );

                // Add the current cell's value to the minimum
                // path sum from the two possible directions.
                //
                // This overwrites the previous row's value
                // with the current row's value.
                dp[col] =
                        grid[row][col] + minimumPreviousPathSum;
            }
        }

        // After processing the entire grid,
        // dp[cols - 1] contains the minimum path sum
        // to the bottom-right destination cell.
        return dp[cols - 1];
    }
}
















































class MinimumPathSum {

    // Time: O(m * n) — each cell is visited once.
    // Space: O(m * n) for full DP table
    public int minPathSum(int[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;
        int[][] dp = new int[rows][cols];

        dp[0][0] = grid[0][0];

        // fill first row
        for (int col = 1; col < cols; col++) {
            dp[0][col] = dp[0][col - 1] + grid[0][col];
        }

        // fill first col
        for (int row = 1; row < rows; row++) {
            dp[row][0] = dp[row - 1][0] + grid[row][0];
        }

        for (int row = 1; row < rows; row++) {
            for (int col = 1; col < cols; col++) {
                dp[row][col] = grid[row][col] + Math.min(dp[row - 1][col], dp[row][col - 1]);
            }
        }

        return dp[rows - 1][cols - 1];
    }

    // Time: O(m * n) — each cell is visited once.
    // Space: O(n) for optimized version.
    public int minPathSum2(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        int[] dp = new int[n];

        dp[0] = grid[0][0];

        // Fill first row
        for (int j = 1; j < n; j++) {
            dp[j] = dp[j - 1] + grid[0][j];
        }

        for (int i = 1; i < m; i++) {
            dp[0] += grid[i][0]; // update first column
            for (int j = 1; j < n; j++) {
                dp[j] = grid[i][j] + Math.min(dp[j], dp[j - 1]);
            }
        }

        return dp[n - 1];
    }

}
