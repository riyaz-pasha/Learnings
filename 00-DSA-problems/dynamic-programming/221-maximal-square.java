import java.util.Arrays;

public class MaximalSquare {

    /*
     * ============================================================
     * PROBLEM: MAXIMAL SQUARE
     * LEETCODE 221
     * ============================================================
     *
     * Given a binary matrix containing '0' and '1',
     * find the largest square containing only '1's.
     *
     * Return the AREA of the largest square.
     *
     * AREA = SIDE LENGTH * SIDE LENGTH
     *
     *
     * CORE DP IDEA:
     *
     * Instead of checking every possible square independently,
     * we calculate the largest square ending at each cell.
     *
     *
     * STATE:
     *
     * dp[row][col] = side length of the largest square
     *                containing only '1's whose
     *                bottom-right corner is (row, col).
     *
     *
     * EXAMPLE:
     *
     * Matrix:
     *
     * 1 1 1
     * 1 1 1
     * 1 1 1
     *
     * DP:
     *
     * 1 1 1
     * 1 2 2
     * 1 2 3
     *
     * The largest square has side length 3.
     *
     * Answer = 3 * 3 = 9.
     *
     *
     * TRANSITION:
     *
     * If matrix[row][col] == '0':
     *
     *     dp[row][col] = 0
     *
     * If matrix[row][col] == '1':
     *
     *     dp[row][col] =
     *         1 + min(
     *             dp[row - 1][col],
     *             dp[row][col - 1],
     *             dp[row - 1][col - 1]
     *         )
     *
     *
     * WHY MINIMUM OF THREE NEIGHBORS?
     *
     * To extend a square of side length L into the current cell,
     * we need:
     *
     *     1. A square of sufficient size above.
     *     2. A square of sufficient size to the left.
     *     3. A square of sufficient size diagonally above-left.
     *
     * The smallest neighbor limits how large the square
     * can safely become.
     *
     *
     * FINAL ANSWER:
     *
     * Track the maximum side length across all cells.
     *
     * Return maxSide * maxSide.
     */


    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * STATE:
     *
     * squareEndingAt(row, col)
     *
     * Returns the largest square side length whose
     * bottom-right corner is (row, col).
     *
     *
     * BASE CASES:
     *
     * If row < 0 or col < 0:
     *
     *     The cell is outside the matrix.
     *     Return 0.
     *
     * If the current cell is '0':
     *
     *     No square of '1's can end here.
     *     Return 0.
     *
     * If the current cell is '1' and lies on the first
     * row or first column:
     *
     *     It can only support a square of side 1.
     *
     *
     * TRANSITION:
     *
     * squareEndingAt(row, col) =
     *
     *     1 + min(
     *         squareEndingAt(row - 1, col),
     *         squareEndingAt(row, col - 1),
     *         squareEndingAt(row - 1, col - 1)
     *     )
     *
     *
     * IMPORTANT:
     *
     * The recursive function calculates the square ending
     * at one specific cell.
     *
     * To find the largest square anywhere in the matrix,
     * we call it for every cell and track the maximum.
     *
     *
     * TIME COMPLEXITY:
     *
     * Exponential in the worst case due to repeated calls
     * to overlapping subproblems.
     *
     * A rough upper bound is O(3^(m+n)).
     *
     * SPACE COMPLEXITY:
     *
     * O(m + n) recursion stack.
     *
     * This approach is useful for deriving the recurrence,
     * but not suitable for large matrices.
     */
    public static int maximalSquareRecursive(char[][] matrix) {

        int rows = matrix.length;
        int cols = matrix[0].length;

        int maxSide = 0;

        // Every cell could potentially be the bottom-right
        // corner of the maximal square.
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int currentSide =
                        squareEndingAtRecursive(
                                matrix,
                                row,
                                col
                        );

                maxSide = Math.max(maxSide, currentSide);
            }
        }

        // Problem asks for area, not side length.
        return maxSide * maxSide;
    }

    private static int squareEndingAtRecursive(
            char[][] matrix,
            int row,
            int col) {

        // Outside the matrix.
        if (row < 0 || col < 0) {
            return 0;
        }

        // A square of '1's cannot end at a zero cell.
        if (matrix[row][col] == '0') {
            return 0;
        }

        // First row or first column:
        // A '1' can only form a square of side length 1.
        if (row == 0 || col == 0) {
            return 1;
        }

        // Largest square ending directly above.
        int above =
                squareEndingAtRecursive(
                        matrix,
                        row - 1,
                        col
                );

        // Largest square ending directly to the left.
        int left =
                squareEndingAtRecursive(
                        matrix,
                        row,
                        col - 1
                );

        // Largest square ending diagonally above-left.
        int diagonal =
                squareEndingAtRecursive(
                        matrix,
                        row - 1,
                        col - 1
                );

        // The smallest neighbor determines the maximum
        // square that can be extended into the current cell.
        return 1 + Math.min(
                above,
                Math.min(left, diagonal)
        );
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (MEMOIZATION)
     * ============================================================
     *
     * Pure recursion calculates the same states repeatedly.
     *
     * A state is uniquely identified by:
     *
     *     row
     *     col
     *
     * Therefore:
     *
     * memo[row][col] = largest square side length
     *                  ending at (row, col).
     *
     *
     * INITIALIZATION:
     *
     * Fill memo with -1.
     *
     * Since valid side lengths are >= 0,
     * -1 safely represents an uncomputed state.
     *
     *
     * TRANSITION:
     *
     * If current cell is '0':
     *
     *     memo[row][col] = 0
     *
     * If it is '1':
     *
     *     memo[row][col] =
     *         1 + min(above, left, diagonal)
     *
     *
     * TIME COMPLEXITY:
     *
     * O(m * n)
     *
     * Every cell is calculated at most once.
     *
     * SPACE COMPLEXITY:
     *
     * O(m * n) memo table
     * O(m + n) recursion stack
     */
    public static int maximalSquareMemoization(char[][] matrix) {

        int rows = matrix.length;
        int cols = matrix[0].length;

        int[][] memo = new int[rows][cols];

        // -1 means that the state has not been calculated.
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        int maxSide = 0;

        // Calculate the state for every cell.
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int currentSide =
                        squareEndingAtMemoization(
                                matrix,
                                row,
                                col,
                                memo
                        );

                maxSide = Math.max(maxSide, currentSide);
            }
        }

        return maxSide * maxSide;
    }

    private static int squareEndingAtMemoization(
            char[][] matrix,
            int row,
            int col,
            int[][] memo) {

        // Outside the matrix.
        if (row < 0 || col < 0) {
            return 0;
        }

        // Return the cached result if already calculated.
        if (memo[row][col] != -1) {
            return memo[row][col];
        }

        // A zero cell cannot be part of a square of '1's
        // whose bottom-right corner is this cell.
        if (matrix[row][col] == '0') {

            memo[row][col] = 0;

            return 0;
        }

        // First row or first column.
        if (row == 0 || col == 0) {

            memo[row][col] = 1;

            return 1;
        }

        // Largest square ending above.
        int above =
                squareEndingAtMemoization(
                        matrix,
                        row - 1,
                        col,
                        memo
                );

        // Largest square ending to the left.
        int left =
                squareEndingAtMemoization(
                        matrix,
                        row,
                        col - 1,
                        memo
                );

        // Largest square ending diagonally above-left.
        int diagonal =
                squareEndingAtMemoization(
                        matrix,
                        row - 1,
                        col - 1,
                        memo
                );

        // Calculate and cache the current state.
        memo[row][col] =
                1 + Math.min(
                        above,
                        Math.min(left, diagonal)
                );

        return memo[row][col];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * We convert the recursive recurrence into a DP table.
     *
     *
     * STATE:
     *
     * dp[row][col] = side length of the largest square
     *                ending at (row, col).
     *
     *
     * DEPENDENCIES:
     *
     * dp[row][col] depends on:
     *
     *     dp[row - 1][col]       -> Above
     *     dp[row][col - 1]       -> Left
     *     dp[row - 1][col - 1]   -> Diagonal
     *
     *
     * ITERATION ORDER:
     *
     * Rows:
     *     Top to bottom.
     *
     * Columns:
     *     Left to right.
     *
     * When calculating dp[row][col], all three neighbors
     * have already been calculated.
     *
     *
     * BASE CASES:
     *
     * First row:
     *
     *     dp[0][col] = 1 if matrix[0][col] == '1'
     *     dp[0][col] = 0 otherwise
     *
     * First column:
     *
     *     dp[row][0] = 1 if matrix[row][0] == '1'
     *     dp[row][0] = 0 otherwise
     *
     * For the remaining cells, apply the recurrence.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(m * n)
     *
     * Every cell is visited a constant number of times.
     *
     * SPACE COMPLEXITY:
     *
     * O(m * n)
     */
    public static int maximalSquareTabulation(char[][] matrix) {

        int rows = matrix.length;
        int cols = matrix[0].length;

        int[][] dp = new int[rows][cols];

        // Tracks the maximum square SIDE LENGTH.
        int maxSide = 0;


        // --------------------------------------------------------
        // BASE CASE: FIRST ROW
        // --------------------------------------------------------

        // Every '1' in the first row can form a square of side 1.
        // A '0' cannot form any square.
        for (int col = 0; col < cols; col++) {

            dp[0][col] =
                    matrix[0][col] == '1' ? 1 : 0;

            maxSide =
                    Math.max(maxSide, dp[0][col]);
        }


        // --------------------------------------------------------
        // BASE CASE: FIRST COLUMN
        // --------------------------------------------------------

        // Every '1' in the first column can form a square of side 1.
        for (int row = 0; row < rows; row++) {

            dp[row][0] =
                    matrix[row][0] == '1' ? 1 : 0;

            maxSide =
                    Math.max(maxSide, dp[row][0]);
        }


        // --------------------------------------------------------
        // CALCULATE INTERIOR CELLS
        // --------------------------------------------------------

        // Start from row 1 because row 0 is already initialized.
        for (int row = 1; row < rows; row++) {

            // Start from col 1 because col 0 is already initialized.
            for (int col = 1; col < cols; col++) {

                // If current cell is '0', no square can end here.
                if (matrix[row][col] == '0') {

                    dp[row][col] = 0;

                    continue;
                }

                // Largest square ending above.
                int above =
                        dp[row - 1][col];

                // Largest square ending to the left.
                int left =
                        dp[row][col - 1];

                // Largest square ending diagonally above-left.
                int diagonal =
                        dp[row - 1][col - 1];

                /*
                 * The minimum of the three neighbors limits
                 * the square that can be extended into
                 * the current cell.
                 *
                 * Add 1 because the current cell itself
                 * contributes one additional row and column.
                 */
                dp[row][col] =
                        1 + Math.min(
                                above,
                                Math.min(left, diagonal)
                        );

                // Update the global maximum SIDE LENGTH.
                maxSide =
                        Math.max(maxSide, dp[row][col]);
            }
        }

        // Convert the maximum side length to area.
        return maxSide * maxSide;
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP
     * ============================================================
     *
     * OBSERVATION:
     *
     * The recurrence only needs:
     *
     *     dp[row - 1][col]       -> Above
     *     dp[row][col - 1]       -> Left
     *     dp[row - 1][col - 1]   -> Diagonal
     *
     * We do not need to retain the entire 2D DP table.
     *
     * We can use a single 1D array of size cols.
     *
     *
     * STATE:
     *
     * dp[col] = largest square side length for column col
     *           in the row currently being processed.
     *
     *
     * BEFORE UPDATING dp[col]:
     *
     * dp[col]:
     *     Contains the value from the previous row.
     *
     *     This is the ABOVE neighbor.
     *
     * dp[col - 1]:
     *     Has already been updated for the current row.
     *
     *     This is the LEFT neighbor.
     *
     * previousDiagonal:
     *     Stores the previous row's value at col - 1.
     *
     *     This is the DIAGONAL neighbor.
     *
     *
     * IMPORTANT:
     *
     * We process columns LEFT TO RIGHT.
     *
     * This allows dp[col - 1] to contain the current row's
     * left neighbor.
     *
     * But when dp[col] is overwritten, we lose its previous
     * row value.
     *
     * Therefore, we save the old dp[col] in a temporary
     * variable before overwriting it.
     *
     *
     * UPDATE ORDER:
     *
     * 1. Save old dp[col] as above.
     * 2. Calculate current dp[col] using above, left,
     *    and previousDiagonal.
     * 3. Set previousDiagonal = above.
     *
     * Why previousDiagonal = above?
     *
     * At the next column:
     *
     * The current column's old value becomes the
     * previous row's diagonal value for the next cell.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(m * n)
     *
     * SPACE COMPLEXITY:
     *
     * O(n)
     *
     * This is the practical optimal solution.
     */
    public static int maximalSquareSpaceOptimized(char[][] matrix) {

        int rows = matrix.length;
        int cols = matrix[0].length;

        // Stores the DP values for the current/previous row.
        int[] dp = new int[cols];

        // Tracks the maximum square side length.
        int maxSide = 0;

        // Process matrix rows from top to bottom.
        for (int row = 0; row < rows; row++) {

            /*
             * Stores the previous row's diagonal value.
             *
             * At the beginning of each row, the diagonal
             * outside the matrix is 0.
             */
            int previousDiagonal = 0;

            // Process columns from left to right.
            for (int col = 0; col < cols; col++) {

                /*
                 * Before updating dp[col], it contains
                 * the value from the previous row.
                 *
                 * Save it because it will become the
                 * diagonal value for the next column.
                 */
                int above = dp[col];

                // If current cell is '0', no square ends here.
                if (matrix[row][col] == '0') {

                    dp[col] = 0;

                } else {

                    // First row or first column:
                    // A '1' can only form a square of side 1.
                    if (row == 0 || col == 0) {

                        dp[col] = 1;

                    } else {

                        /*
                         * above:
                         *     Previous row, current column.
                         *
                         * dp[col - 1]:
                         *     Current row, previous column.
                         *
                         * previousDiagonal:
                         *     Previous row, previous column.
                         */
                        int left = dp[col - 1];

                        int diagonal = previousDiagonal;

                        // Apply the standard maximal-square recurrence.
                        dp[col] =
                                1 + Math.min(
                                        above,
                                        Math.min(left, diagonal)
                                );
                    }
                }

                // Update the maximum side length.
                maxSide =
                        Math.max(maxSide, dp[col]);

                /*
                 * Move the diagonal window forward.
                 *
                 * The old value of dp[col] becomes
                 * the previous row's value for col,
                 * which is the diagonal neighbor
                 * for the next column.
                 */
                previousDiagonal = above;
            }
        }

        // The problem asks for AREA.
        return maxSide * maxSide;
    }


    /*
     * ============================================================
     * MAIN METHOD: TEST ALL APPROACHES
     * ============================================================
     */
    public static void main(String[] args) {

        char[][] matrix1 = {
                {'1', '0', '1', '0', '0'},
                {'1', '0', '1', '1', '1'},
                {'1', '1', '1', '1', '1'},
                {'1', '0', '0', '1', '0'}
        };

        char[][] matrix2 = {
                {'0', '1'},
                {'1', '0'}
        };

        char[][] matrix3 = {
                {'1'}
        };

        System.out.println("Example 1:");

        System.out.println(
                "Recursion      : "
                + maximalSquareRecursive(matrix1)
        );

        System.out.println(
                "Memoization    : "
                + maximalSquareMemoization(matrix1)
        );

        System.out.println(
                "Tabulation     : "
                + maximalSquareTabulation(matrix1)
        );

        System.out.println(
                "Space Optimized: "
                + maximalSquareSpaceOptimized(matrix1)
        );

        System.out.println();

        System.out.println("Example 2:");

        System.out.println(
                "Space Optimized: "
                + maximalSquareSpaceOptimized(matrix2)
        );

        System.out.println();

        System.out.println("Example 3:");

        System.out.println(
                "Space Optimized: "
                + maximalSquareSpaceOptimized(matrix3)
        );
    }
}















































class Solution {

    // Time Complexity: O(m * n) — You visit each cell exactly once.
    // Space Complexity: O(m * n) — for the dp array.
    public int maximalSquare(char[][] matrix) {
        int rows = matrix.length;
        int cols = matrix[0].length;
        int[][] dp = new int[rows][cols];
        int max = 0;

        for (int col = 0; col < cols; col++) {
            dp[0][col] = matrix[0][col] == '1' ? 1 : 0;
            max = Math.max(max, dp[0][col]);
        }

        for (int row = 0; row < rows; row++) {
            dp[row][0] = matrix[row][0] == '1' ? 1 : 0;
            max = Math.max(max, dp[row][0]);
        }

        for (int row = 1; row < rows; row++) {
            for (int col = 1; col < cols; col++) {
                if (matrix[row][col] == '0') {
                    dp[row][col] = 0;
                    continue;
                }
                dp[row][col] = Math.min(dp[row][col - 1],
                        Math.min(dp[row - 1][col], dp[row - 1][col - 1])) + 1;
                max = Math.max(max, dp[row][col]);
            }
        }

        return max * max;
    }

    public int maximalSquare2(char[][] matrix) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0)
            return 0;

        int rows = matrix.length;
        int cols = matrix[0].length;

        int[] dp = new int[cols + 1]; // 1 extra column for simpler boundary handling
        int max = 0;
        int prev = 0; // stores dp[j-1] from the previous row

        for (int i = 1; i <= rows; i++) {
            prev = 0;
            for (int j = 1; j <= cols; j++) {
                int temp = dp[j]; // save current dp[j] before overwriting
                if (matrix[i - 1][j - 1] == '1') {
                    dp[j] = Math.min(Math.min(dp[j - 1], dp[j]), prev) + 1;
                    max = Math.max(max, dp[j]);
                } else {
                    dp[j] = 0;
                }
                prev = temp; // update prev for next j
            }
        }

        return max * max;
    }

}
