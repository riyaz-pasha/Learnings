import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class TriangleMinPathSum {

    /*
     * ============================================================
     * PROBLEM: TRIANGLE - MINIMUM PATH SUM (LeetCode 120)
     * ============================================================
     *
     * Given a triangle, find the minimum path sum from the top
     * to the bottom.
     *
     * From an element at (row, col), we can move to:
     *
     * 1. (row + 1, col)       -> Directly below
     * 2. (row + 1, col + 1)   -> Diagonally below-right
     *
     * Example:
     *
     *          2
     *         3 4
     *        6 5 7
     *       4 1 8 3
     *
     * Minimum path:
     *
     * 2 -> 3 -> 5 -> 1
     *
     * Minimum sum = 11
     *
     * ------------------------------------------------------------
     * CORE DP IDEA
     * ------------------------------------------------------------
     *
     * At every position, we have two possible choices:
     *
     * 1. Move to the element directly below.
     * 2. Move to the element diagonally below-right.
     *
     * We want the minimum possible sum.
     *
     * Therefore:
     *
     * minimumPath(row, col) =
     *
     * triangle[row][col] +
     * min(
     *     minimumPath(row + 1, col),
     *     minimumPath(row + 1, col + 1)
     * )
     *
     * ------------------------------------------------------------
     * BASE CASE
     * ------------------------------------------------------------
     *
     * If we reach the last row, there is no further movement.
     *
     * The minimum path sum starting from that element is simply
     * the element's own value.
     *
     * minimumPath(lastRow, col) = triangle[lastRow][col]
     *
     * ------------------------------------------------------------
     * APPROACHES
     * ------------------------------------------------------------
     *
     * 1. Pure Recursion
     * 2. Top-Down DP (Memoization)
     * 3. Bottom-Up DP (2D Tabulation)
     * 4. Bottom-Up DP (1D Space Optimization)
     *
     * The 1D bottom-up approach is optimal:
     *
     * Time:  O(n^2)
     * Space: O(n)
     *
     * Here n is the number of rows.
     */


    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * STATE:
     *
     * minimumPathRecursive(row, col)
     *
     * represents the minimum path sum starting from triangle[row][col]
     * and continuing all the way to the bottom row.
     *
     * At every element:
     *
     * 1. Recursively calculate the minimum path through the child
     *    directly below.
     *
     * 2. Recursively calculate the minimum path through the
     *    diagonally below-right child.
     *
     * 3. Choose the smaller result.
     *
     * WHY DOES THIS WORK?
     *
     * Every valid path must choose one of these two children.
     *
     * If we know the minimum path sum from each child to the bottom,
     * then taking the smaller one gives the optimal path from the
     * current element.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(2^n)
     *
     * At every level, recursion can branch into two calls.
     *
     * The recursion tree can contain exponentially many calls.
     *
     * Many positions are recalculated repeatedly.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * Maximum recursion depth is the number of rows.
     *
     * No memoization table is allocated.
     */

    public int minimumTotalRecursive(List<List<Integer>> triangle) {

        int totalRows = triangle.size();

        // Start from the top element at row 0, column 0.
        return minimumPathRecursive(
                triangle,
                0,
                0,
                totalRows
        );
    }

    private int minimumPathRecursive(
            List<List<Integer>> triangle,
            int row,
            int col,
            int totalRows
    ) {

        // BASE CASE:
        //
        // We reached the last row.
        //
        // There are no more children to explore.
        // The path sum from this element to the bottom
        // is simply its own value.
        if (row == totalRows - 1) {
            return triangle.get(row).get(col);
        }

        // OPTION 1:
        //
        // Move to the element directly below.
        //
        // Current position: (row, col)
        // Next position:    (row + 1, col)
        int minimumPathThroughLeftChild = minimumPathRecursive(
                triangle,
                row + 1,
                col,
                totalRows
        );

        // OPTION 2:
        //
        // Move to the element diagonally below-right.
        //
        // Current position: (row, col)
        // Next position:    (row + 1, col + 1)
        int minimumPathThroughRightChild = minimumPathRecursive(
                triangle,
                row + 1,
                col + 1,
                totalRows
        );

        // Choose the child that gives the smaller path sum.
        //
        // Add the current element's value because every path
        // starting here must include this element.
        return triangle.get(row).get(col)
                + Math.min(
                        minimumPathThroughLeftChild,
                        minimumPathThroughRightChild
                );
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
     * ============================================================
     *
     * The pure recursive solution repeatedly calculates the
     * minimum path sum from the same triangle position.
     *
     * For example, different paths can eventually reach the same
     * position (row, col).
     *
     * But the answer from that position is always the same:
     *
     * Minimum path sum from triangle[row][col] to the bottom.
     *
     * So we calculate each position only once and cache the result.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * memo[row][col] =
     *
     * Minimum path sum starting from triangle[row][col]
     * and continuing to the bottom row.
     *
     * ------------------------------------------------------------
     * INITIALIZATION
     * ------------------------------------------------------------
     *
     * We use a separate boolean array to track whether a state
     * has been calculated.
     *
     * Why not initialize memo with -1?
     *
     * Because triangle values may be negative in a generalized
     * version of the problem.
     *
     * A valid minimum path sum could also be -1.
     *
     * Using a boolean array avoids confusing a valid answer
     * with an uncomputed state.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2)
     *
     * A triangle with n rows contains:
     *
     * 1 + 2 + 3 + ... + n
     *
     * = n * (n + 1) / 2
     *
     * = O(n^2) elements.
     *
     * Each position is calculated only once.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2) for memoization and computed arrays.
     * O(n) for the recursion stack.
     *
     * Total: O(n^2)
     */

    public int minimumTotalMemoization(List<List<Integer>> triangle) {

        int totalRows = triangle.size();

        // memo[row][col] stores the minimum path sum
        // starting from position (row, col).
        int[][] memo = new int[totalRows][totalRows];

        // computed[row][col] tells us whether memo[row][col]
        // has already been calculated.
        boolean[][] computed = new boolean[totalRows][totalRows];

        // Start from the top element.
        return minimumPathMemoization(
                triangle,
                0,
                0,
                totalRows,
                memo,
                computed
        );
    }

    private int minimumPathMemoization(
            List<List<Integer>> triangle,
            int row,
            int col,
            int totalRows,
            int[][] memo,
            boolean[][] computed
    ) {

        // BASE CASE:
        //
        // At the last row, the minimum path sum is the
        // current element itself.
        if (row == totalRows - 1) {
            return triangle.get(row).get(col);
        }

        // If this state was already calculated,
        // return the cached answer.
        if (computed[row][col]) {
            return memo[row][col];
        }

        // Calculate the minimum path through the child
        // directly below.
        int minimumPathThroughLeftChild = minimumPathMemoization(
                triangle,
                row + 1,
                col,
                totalRows,
                memo,
                computed
        );

        // Calculate the minimum path through the child
        // diagonally below-right.
        int minimumPathThroughRightChild = minimumPathMemoization(
                triangle,
                row + 1,
                col + 1,
                totalRows,
                memo,
                computed
        );

        // Add the current element to the smaller child path sum.
        int minimumPathSum = triangle.get(row).get(col)
                + Math.min(
                        minimumPathThroughLeftChild,
                        minimumPathThroughRightChild
                );

        // Store the answer so future calls can reuse it.
        memo[row][col] = minimumPathSum;
        computed[row][col] = true;

        return minimumPathSum;
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (2D TABULATION)
     * ============================================================
     *
     * Instead of starting from the top and recursively exploring
     * children, we start from the bottom row.
     *
     * The bottom row is easy:
     *
     * Minimum path sum from an element in the bottom row
     * is the element itself.
     *
     * We then calculate the minimum path sums for the row above.
     *
     * Once a row is calculated, it can be used to calculate
     * the row above it.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * dp[row][col] =
     *
     * Minimum path sum starting from triangle[row][col]
     * and continuing to the bottom row.
     *
     * This is the same state definition as memoization.
     *
     * ------------------------------------------------------------
     * BASE CASE
     * ------------------------------------------------------------
     *
     * The last row contains no children.
     *
     * Therefore:
     *
     * dp[lastRow][col] = triangle[lastRow][col]
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * For every element except those in the last row:
     *
     * dp[row][col] =
     *
     * triangle[row][col] +
     * min(
     *     dp[row + 1][col],
     *     dp[row + 1][col + 1]
     * )
     *
     * ------------------------------------------------------------
     * WHY ITERATE FROM BOTTOM TO TOP?
     * ------------------------------------------------------------
     *
     * The current state depends on the two children in the
     * next row:
     *
     * dp[row + 1][col]
     * dp[row + 1][col + 1]
     *
     * Therefore, the next row must already be calculated
     * before we calculate the current row.
     *
     * We process rows in this order:
     *
     * n - 1
     * n - 2
     * n - 3
     * ...
     * 0
     *
     * ------------------------------------------------------------
     * WHY RETURN dp[0][0]?
     * ------------------------------------------------------------
     *
     * dp[0][0] represents the minimum path sum starting
     * from the top element and continuing to the bottom.
     *
     * This is exactly the answer.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2)
     *
     * Every triangle element is processed once.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2)
     *
     * We store the DP result for every triangle element.
     */

    public int minimumTotalTabulation(List<List<Integer>> triangle) {

        int totalRows = triangle.size();

        // dp[row][col] represents the minimum path sum
        // starting at (row, col) and going to the bottom.
        int[][] dp = new int[totalRows][totalRows];

        // BASE CASE:
        //
        // Copy the last row into the DP table.
        //
        // From any element in the last row, there is
        // no further movement.
        int lastRowIndex = totalRows - 1;

        for (int col = 0; col <= lastRowIndex; col++) {

            dp[lastRowIndex][col] =
                    triangle.get(lastRowIndex).get(col);
        }

        // Calculate the remaining rows from bottom to top.
        //
        // The last row is already initialized.
        // Therefore, start from the row above it.
        for (int row = totalRows - 2; row >= 0; row--) {

            // A row with index row contains row + 1 elements.
            //
            // Valid columns:
            //
            // 0, 1, 2, ..., row
            for (int col = 0; col <= row; col++) {

                // Child directly below:
                //
                // Position (row + 1, col)
                int minimumPathThroughLeftChild =
                        dp[row + 1][col];

                // Child diagonally below-right:
                //
                // Position (row + 1, col + 1)
                int minimumPathThroughRightChild =
                        dp[row + 1][col + 1];

                // Choose the smaller child path and add
                // the current triangle element.
                dp[row][col] =
                        triangle.get(row).get(col)
                                + Math.min(
                                        minimumPathThroughLeftChild,
                                        minimumPathThroughRightChild
                                );
            }
        }

        // The top element contains the minimum path sum
        // from the top to the bottom.
        return dp[0][0];
    }


    /*
     * ============================================================
     * APPROACH 4: BOTTOM-UP DP (1D SPACE OPTIMIZATION)
     * ============================================================
     *
     * The 2D tabulation solution stores all calculated states.
     *
     * But observe the transition:
     *
     * dp[row][col] depends only on:
     *
     * dp[row + 1][col]
     * dp[row + 1][col + 1]
     *
     * Both values belong to the NEXT ROW.
     *
     * We do not need to keep every previously calculated row.
     *
     * We only need to keep the row immediately below the
     * row currently being calculated.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * dp[col] =
     *
     * Minimum path sum starting from the element at column col
     * in the row currently represented by dp,
     * and continuing to the bottom.
     *
     * ------------------------------------------------------------
     * INITIALIZATION
     * ------------------------------------------------------------
     *
     * Initially, dp represents the last row of the triangle.
     *
     * For the last row:
     *
     * dp[col] = triangle[lastRow][col]
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * When processing a row above the current DP row:
     *
     * dp[col] =
     *
     * triangle[row][col] +
     * min(dp[col], dp[col + 1])
     *
     * Before updating:
     *
     * dp[col]     = minimum path sum through the child below
     * dp[col + 1] = minimum path sum through the right child
     *
     * After updating:
     *
     * dp[col] = minimum path sum starting from current row
     *           at column col.
     *
     * ------------------------------------------------------------
     * WHY ITERATE COLUMNS FROM LEFT TO RIGHT?
     * ------------------------------------------------------------
     *
     * This is important.
     *
     * We are processing rows from bottom to top.
     *
     * For the current row, dp[col] and dp[col + 1] still
     * represent values from the row below.
     *
     * We update dp[col] using dp[col] and dp[col + 1].
     *
     * If we iterate from LEFT TO RIGHT:
     *
     * dp[col + 1] has not yet been overwritten.
     *
     * Therefore, it still represents the correct child
     * path sum from the row below.
     *
     * This allows us to safely update dp[col].
     *
     * ------------------------------------------------------------
     * WHY NOT ITERATE RIGHT TO LEFT?
     * ------------------------------------------------------------
     *
     * If we iterate from right to left:
     *
     * dp[col + 1] may already have been overwritten
     * with a value from the current row.
     *
     * We would then mix values from different rows
     * and potentially calculate an incorrect result.
     *
     * Therefore, LEFT TO RIGHT is the correct direction.
     *
     * ------------------------------------------------------------
     * WHY dp[0] IS THE ANSWER
     * ------------------------------------------------------------
     *
     * After processing all rows:
     *
     * dp[0] represents the minimum path sum starting
     * from the top element.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2)
     *
     * We process every triangle element once.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * We store only one row of DP values.
     *
     * This is the optimal standard DP solution.
     */

    public int minimumTotalSpaceOptimized(List<List<Integer>> triangle) {

        int totalRows = triangle.size();

        // The triangle's last row contains totalRows elements.
        //
        // We only need an array of that size because
        // no row contains more elements than the last row.
        int[] dp = new int[totalRows];

        // BASE CASE:
        //
        // Initialize dp with the values from the last row.
        //
        // Initially, dp[col] represents the minimum path sum
        // from the last-row element at column col to the bottom.
        int lastRowIndex = totalRows - 1;

        for (int col = 0; col < totalRows; col++) {

            dp[col] = triangle.get(lastRowIndex).get(col);
        }

        // Process all rows above the last row.
        //
        // We move bottom-up because the current row's answer
        // depends on the row immediately below it.
        for (int row = totalRows - 2; row >= 0; row--) {

            // Current row contains row + 1 elements.
            //
            // Valid columns:
            //
            // 0 through row
            //
            // Iterate LEFT TO RIGHT to preserve dp[col + 1]
            // as the value from the row below.
            for (int col = 0; col <= row; col++) {

                // Before updating:
                //
                // dp[col] represents the minimum path sum
                // through the child directly below.
                //
                // dp[col + 1] represents the minimum path sum
                // through the diagonally below-right child.
                //
                // Both values still belong to the row below,
                // because we are iterating from left to right.

                int currentTriangleValue =
                        triangle.get(row).get(col);

                int minimumChildPathSum =
                        Math.min(dp[col], dp[col + 1]);

                // Overwrite dp[col] with the minimum path sum
                // starting from the current row at this column.
                //
                // After this update:
                //
                // dp[col] represents the current row's answer.
                dp[col] =
                        currentTriangleValue + minimumChildPathSum;
            }
        }

        // After all rows are processed:
        //
        // dp[0] contains the minimum path sum
        // from the top element to the bottom.
        return dp[0];
    }
}













































import java.util.ArrayList;
import java.util.List;

class TriangleMinPathSum {

    // Time: O(n^2) — visiting each element once
    // Space: O(n) — storing one row at a time (1D DP)
    public int minimumTotal(List<List<Integer>> triangle) {
        int n = triangle.size();
        int[] dp = new int[n];

        // Start with the last row
        for (int i = 0; i < n; i++) {
            dp[i] = triangle.get(n - 1).get(i);
        }

        // Bottom-up DP
        for (int layer = n - 2; layer >= 0; layer--) {
            for (int i = 0; i <= layer; i++) {
                dp[i] = triangle.get(layer).get(i) + Math.min(dp[i], dp[i + 1]);
            }
        }

        return dp[0]; // top element now contains the minimum path sum
    }

    public int minimumTotal3(List<List<Integer>> triangle) {
        int n = triangle.size();
        List<Integer> lastRow = new ArrayList<>(triangle.getLast());
        List<Integer> current;
        int len;
        for (int row = n - 2; row >= 0; row--) {
            current = triangle.get(row);
            len = current.size();
            for (int i = 0; i < len; i++) {
                lastRow.set(i, current.get(i) + Math.min(lastRow.get(i), lastRow.get(i + 1)));
            }
        }
        return lastRow.get(0);
    }

    public int minimumTotal2(List<List<Integer>> triangle) {
        int n = triangle.size();
        List<List<Integer>> pathSums = new ArrayList<>();
        pathSums.add(triangle.get(0));

        for (int i = 1; i < n; i++) {
            List<Integer> currentRow = triangle.get(i);
            List<Integer> prevRow = pathSums.get(i - 1);
            List<Integer> row = new ArrayList<>();
            row.add(currentRow.get(0) + prevRow.get(0));
            int len = triangle.get(i).size();
            for (int col = 1; col < len - 1; col++) {
                row.add(currentRow.get(col) + Math.min(prevRow.get(col - 1), prevRow.get(col)));
            }
            if (len - 1 >= 0) {
                row.add(currentRow.get(len - 1) + prevRow.get(len - 1));
            }
            pathSums.add(row);
        }
        int min = Integer.MAX_VALUE;
        for (Integer sum : pathSums.get(pathSums.size() - 1)) {
            if (sum < min)
                min = sum;
        }
        return min;
    }

}
