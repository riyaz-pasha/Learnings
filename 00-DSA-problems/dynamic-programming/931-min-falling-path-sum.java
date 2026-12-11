import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Minimum Falling Path Sum (LeetCode 931)
 * Given an `n x n` array of integers `matrix`, return the minimum sum of any
 * falling path through `matrix`.
 * 
 * A falling path starts at ANY element in the first row (`row = 0`) and
 * chooses an element in the next row (`row + 1`) that is either directly below
 * or diagonally left/right:
 *   - `(row + 1, col - 1)` (down-left)
 *   - `(row + 1, col)`     (straight down)
 *   - `(row + 1, col + 1)` (down-right)
 * 
 * Constraints:
 * n == matrix.length == matrix[i].length
 * 1 <= n <= 100
 * -100 <= matrix[i][j] <= 100
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this 2D Grid DP problem tests two important details:
 * handling negative values safely in memoization sentinels, and weighing the
 * engineering trade-off between O(N) non-mutating space and O(1) in-place mutation.
 * 
 * Q: "Can `matrix[i][j]` contain negative numbers, and what sentinel value
 *     should we use for our memoization table?"
 * A: CRITICAL SENIOR INSIGHT — NEGATIVE VALUE SENTINEL TRAP:
 *    Because `-100 <= matrix[i][j] <= 100` and `1 <= n <= 100`, any path sum
 *    lies strictly inside `[-10,000, +10,000]`.
 *    Using `-1` or `0` as an "unvisited" sentinel in `memoTable` is a classic
 *    bug because `-1` and `0` are completely valid falling path sums! Instead,
 *    we must use a sentinel outside the reachable range—such as `Integer.MAX_VALUE`
 *    (or `UNVISITED = 1_000_000`)—so cached negative results are never confused
 *    with uncomputed states.
 * 
 * Q: "Are we allowed to modify the input `matrix` in place to achieve O(1)
 *     auxiliary space?"
 * A: In production code, mutating caller-owned input arrays causes hidden side
 *    effects and is unsafe under concurrency. In an interview, present the
 *    non-mutating O(N) 1D rolling-array DP as your primary clean solution, and
 *    explicitly mention that if input mutation is permitted, the exact same
 *    recurrence runs in-place in O(1) auxiliary space.
 * 
 * Q: "What if `n == 1` (a 1 x 1 matrix)?"
 * A: A single row means the falling path starts and ends on row 0; the answer
 *    is simply `matrix[0][0]`.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "To land on cell `(row, col)` (for `row >= 1`), the falling path must have
 * stepped down from one of at most three valid parent cells in `row - 1`:
 *   1. Top-left parent:     `(row - 1, col - 1)` (valid if `col > 0`)
 *   2. Directly above:      `(row - 1, col)`     (always valid)
 *   3. Top-right parent:    `(row - 1, col + 1)` (valid if `col < n - 1`)
 * 
 * Let `minSumToReach[row][col]` be the minimum falling path sum starting from
 * anywhere in row 0 and ending specifically at `(row, col)`:
 * 
 * - BASE CASE (`row = 0`):
 *   `minSumToReach[0][col] = matrix[0][col]` for all `0 <= col < n`.
 * 
 * - RECURRENCE (`row >= 1`):
 *   `minSumToReach[row][col] = matrix[row][col] + min(
 *       minSumToReach[row - 1][col - 1],   // if col > 0
 *       minSumToReach[row - 1][col],
 *       minSumToReach[row - 1][col + 1]    // if col < n - 1
 *   )`
 * 
 * - FINAL ANSWER:
 *   `min_{0 <= col < n} minSumToReach[n - 1][col]`
 * 
 * Because row `row` depends strictly on row `row - 1`, we can collapse the
 * 2D `N x N` table into a 1D rolling array of size `N`."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D & 1D Rolling Array)
 * ----------------------------------------------------------------------------
 * Example: matrix = [
 *   [2, 1, 3],
 *   [6, 5, 4],
 *   [7, 8, 9]
 * ]
 * 
 * Row 0 (Base Case):
 *   [ 2,  1,  3 ]
 * 
 * Row 1 transitions (add current cell to min of valid upper neighbors):
 *   - col 0 (val 6): 6 + min(above=2, topRight=1)            = 6 + 1 = 7
 *   - col 1 (val 5): 5 + min(topLeft=2, above=1, topRight=3) = 5 + 1 = 6
 *   - col 2 (val 4): 4 + min(topLeft=1, above=3)             = 4 + 1 = 5
 *   -> Row 1 DP: [ 7,  6,  5 ]
 * 
 * Row 2 transitions:
 *   - col 0 (val 7): 7 + min(above=7, topRight=6)            = 7 + 6 = 13
 *   - col 1 (val 8): 8 + min(topLeft=7, above=6, topRight=5) = 8 + 5 = 13
 *   - col 2 (val 9): 9 + min(topLeft=6, above=5)             = 9 + 5 = 14
 *   -> Row 2 DP: [ 13, 13, 14 ]
 * 
 * Final Answer: min(13, 13, 14) = 13.
 */
public class MinimumFallingPathSum {

    /**
     * Sentinel representing an out-of-bounds path or an uncomputed DP state.
     * Safe against negative matrix values because actual path sums lie in [-10,000, 10,000].
     */
    private static final int INVALID_OR_UNVISITED = Integer.MAX_VALUE;

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Try starting at every column `startCol` in row 0. From each cell
     * `(currentRow, currentCol)`, recursively branch into the three possible
     * moves in `currentRow + 1` (down-left, straight down, down-right), add
     * `matrix[currentRow][currentCol]`, and return the minimum path sum.
     * 
     * TIME COMPLEXITY REASONING: O(N * 3^N)
     * - There are `N` possible starting columns in row 0.
     * - From each starting cell, the recursion tree has depth `N - 1`, and each
     *   interior cell branches into 3 recursive calls (`col - 1`, `col`, `col + 1`),
     *   producing up to O(3^N) recursive calls per starting column.
     * - Multiplying `N` starting points by O(3^N) calls (each doing O(1) work)
     *   yields O(N * 3^N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No auxiliary heap arrays are allocated.
     * - Each recursive step advances `currentRow` by 1 from `0` to `N - 1`,
     *   creating a maximum recursion call stack depth of `N` frames -> O(N) space.
     */
    public int minFallingPathSumRecursive(int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return 0;
        }

        int gridSize = matrix.length;
        int globalMinPathSum = Integer.MAX_VALUE;

        // Try initiating a falling path from every column in the top row (row = 0)
        for (int startCol = 0; startCol < gridSize; startCol++) {
            int pathSumFromStartCol = solveFromCellRecursive(matrix, 0, startCol);

            if (pathSumFromStartCol < globalMinPathSum) {
                globalMinPathSum = pathSumFromStartCol;
            }
        }

        return globalMinPathSum;
    }

    /**
     * Recursive helper returning the minimum falling path sum starting at
     * `(currentRow, currentCol)` and reaching the bottom row (`gridSize - 1`).
     */
    private int solveFromCellRecursive(int[][] matrix, int currentRow, int currentCol) {
        int gridSize = matrix.length;

        // BASE CASE 1 (Out of Column Bounds): Stepped off the left or right edge
        boolean isColOutOfBounds = (currentCol < 0) || (currentCol >= gridSize);
        if (isColOutOfBounds) {
            return INVALID_OR_UNVISITED;
        }

        int currentCellValue = matrix[currentRow][currentCol];

        // BASE CASE 2 (Destination Row): Reached the bottom row; no further steps needed
        int lastRowIndex = gridSize - 1;
        if (currentRow == lastRowIndex) {
            return currentCellValue;
        }

        int nextRow = currentRow + 1;

        // Branch 1: Fall diagonally down-left to `(currentRow + 1, currentCol - 1)`
        int downLeftBestSum = solveFromCellRecursive(matrix, nextRow, currentCol - 1);

        // Branch 2: Fall straight down to `(currentRow + 1, currentCol)`
        int straightDownBestSum = solveFromCellRecursive(matrix, nextRow, currentCol);

        // Branch 3: Fall diagonally down-right to `(currentRow + 1, currentCol + 1)`
        int downRightBestSum = solveFromCellRecursive(matrix, nextRow, currentCol + 1);

        // Select the cheapest valid continuation among the three downward directions
        int minNextRowSum = Math.min(downLeftBestSum, Math.min(straightDownBestSum, downRightBestSum));

        return currentCellValue + minNextRowSum;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different paths from row 0 frequently converge on the exact same
     * intermediate cell `(currentRow, currentCol)`. By caching the minimum
     * falling path sum from `(currentRow, currentCol)` to the bottom row in
     * `memoTable[currentRow][currentCol]`, every cell is solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are `N * N` unique `(currentRow, currentCol)` states in `memoTable`.
     * - Thanks to memoization, the recursive body executes once per cell and
     *   returns in O(1) time on all subsequent visits.
     * - Each cell performs O(1) work (three recursive lookups and two `Math.min`
     *   calls) -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `memoTable` allocates an `N x N` primitive integer matrix -> O(N^2) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack
     *   space, which is dominated by O(N^2).
     */
    public int minFallingPathSumMemo(int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return 0;
        }

        int gridSize = matrix.length;

        // memoTable[row][col] caches the min falling path sum from `(row, col)` to row `N - 1`
        int[][] memoTable = new int[gridSize][gridSize];

        // Fill with `INVALID_OR_UNVISITED` (Integer.MAX_VALUE) rather than -1,
        // because negative numbers are valid falling path sums!
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, INVALID_OR_UNVISITED);
        }

        int globalMinPathSum = Integer.MAX_VALUE;

        for (int startCol = 0; startCol < gridSize; startCol++) {
            int pathSumFromStartCol = solveFromCellMemo(matrix, 0, startCol, memoTable);

            if (pathSumFromStartCol < globalMinPathSum) {
                globalMinPathSum = pathSumFromStartCol;
            }
        }

        return globalMinPathSum;
    }

    /**
     * Top-down memoized helper returning the minimum falling path sum from
     * `(currentRow, currentCol)` to the bottom row.
     */
    private int solveFromCellMemo(int[][] matrix, int currentRow, int currentCol, int[][] memoTable) {
        int gridSize = matrix.length;

        // Out-of-bounds guard
        boolean isColOutOfBounds = (currentCol < 0) || (currentCol >= gridSize);
        if (isColOutOfBounds) {
            return INVALID_OR_UNVISITED;
        }

        // Cache Hit: Return the already-computed minimum path sum in O(1) time
        if (memoTable[currentRow][currentCol] != INVALID_OR_UNVISITED) {
            return memoTable[currentRow][currentCol];
        }

        int currentCellValue = matrix[currentRow][currentCol];
        int lastRowIndex = gridSize - 1;

        // Base Case: Bottom row cell's minimum path sum to the bottom is just its own value
        if (currentRow == lastRowIndex) {
            memoTable[currentRow][currentCol] = currentCellValue;
            return currentCellValue;
        }

        int nextRow = currentRow + 1;

        int downLeftBestSum = solveFromCellMemo(matrix, nextRow, currentCol - 1, memoTable);
        int straightDownBestSum = solveFromCellMemo(matrix, nextRow, currentCol, memoTable);
        int downRightBestSum = solveFromCellMemo(matrix, nextRow, currentCol + 1, memoTable);

        int minNextRowSum = Math.min(downLeftBestSum, Math.min(straightDownBestSum, downRightBestSum));
        int totalSumFromHere = currentCellValue + minNextRowSum;

        // Save result in `memoTable` before returning
        memoTable[currentRow][currentCol] = totalSumFromHere;
        return totalSumFromHere;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Eliminate recursion stack overhead by filling an `N x N` table
     * `minPathSumDP[row][col]` iteratively from `row = 0` down to `row = N - 1`,
     * without mutating the input `matrix`.
     * 
     * `minPathSumDP[row][col]` represents the minimum falling path sum starting
     * anywhere in row 0 and ending at `(row, col)`.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Copying row 0 takes O(N) time.
     * - The nested loops visit the remaining `(N - 1) * N` cells once each,
     *   performing at most 3 array lookups and 2 `Math.min` comparisons per cell
     *   -> O(N^2) total time.
     * - Scanning the final row takes O(N) time -> overall O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `minPathSumDP` allocates an `N x N` primitive integer array (~40 KB for
     *   N = 100) -> O(N^2) heap space.
     * - Recursion stack space is O(1).
     */
    public int minFallingPathSumTabulation2D(int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return 0;
        }

        int gridSize = matrix.length;

        // minPathSumDP[row][col] = min falling path sum from row 0 down to `(row, col)`
        int[][] minPathSumDP = new int[gridSize][gridSize];

        // Base Case: Initialize row 0 directly from the top row of `matrix`
        for (int col = 0; col < gridSize; col++) {
            minPathSumDP[0][col] = matrix[0][col];
        }

        // Populate subsequent rows top-to-bottom
        for (int row = 1; row < gridSize; row++) {
            int prevRow = row - 1;

            for (int col = 0; col < gridSize; col++) {
                // Parent 1: Cell directly above `(row - 1, col)` (always within bounds)
                int bestParentSum = minPathSumDP[prevRow][col];

                // Parent 2: Upper-left diagonal cell `(row - 1, col - 1)` if not on left edge
                if (col > 0) {
                    int upperLeftSum = minPathSumDP[prevRow][col - 1];
                    bestParentSum = Math.min(bestParentSum, upperLeftSum);
                }

                // Parent 3: Upper-right diagonal cell `(row - 1, col + 1)` if not on right edge
                if (col < gridSize - 1) {
                    int upperRightSum = minPathSumDP[prevRow][col + 1];
                    bestParentSum = Math.min(bestParentSum, upperRightSum);
                }

                // Combine the cheapest valid parent path with the current cell's value
                minPathSumDP[row][col] = matrix[row][col] + bestParentSum;
            }
        }

        // Find the minimum falling path sum across all landing columns in the bottom row
        int lastRowIndex = gridSize - 1;
        int globalMinPathSum = Integer.MAX_VALUE;

        for (int col = 0; col < gridSize; col++) {
            if (minPathSumDP[lastRowIndex][col] < globalMinPathSum) {
                globalMinPathSum = minPathSumDP[lastRowIndex][col];
            }
        }

        return globalMinPathSum;
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 1D Rolling Array DP (L4/L5 Clean Target)
     * ========================================================================
     * Idea: In 2D Tabulation, computing row `row` ONLY ever reads values from
     * row `row - 1` (`col - 1`, `col`, and `col + 1`).
     * 
     * Instead of allocating an entire `N x N` matrix, we maintain a single 1D
     * array `prevRowBestSums` of length `N` representing the optimal path sums
     * ending at each column of the previous row, and compute `currRowBestSums`
     * for the current row—preserving caller input immutability in O(N) space!
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Copying row 0 takes O(N) time.
     * - Outer loop runs `N - 1` times; inner loop runs `N` times with O(1) work
     *   per column -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `prevRowBestSums` and `currRowBestSums` each use `N` integers -> O(N)
     *   auxiliary heap space (400 bytes for N = 100), leaving `matrix` untouched.
     */
    public int minFallingPathSumSpaceOptimized1D(int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return 0;
        }

        int gridSize = matrix.length;

        // prevRowBestSums[col] = min falling path sum ending at `col` in the previous row
        int[] prevRowBestSums = Arrays.copyOf(matrix[0], gridSize);

        for (int row = 1; row < gridSize; row++) {
            int[] currRowBestSums = new int[gridSize];

            for (int col = 0; col < gridSize; col++) {
                // Start with the cell directly above `(row - 1, col)`
                int bestParentSum = prevRowBestSums[col];

                // Check upper-left diagonal neighbor `(row - 1, col - 1)`
                if (col > 0) {
                    int upperLeftSum = prevRowBestSums[col - 1];
                    bestParentSum = Math.min(bestParentSum, upperLeftSum);
                }

                // Check upper-right diagonal neighbor `(row - 1, col + 1)`
                if (col < gridSize - 1) {
                    int upperRightSum = prevRowBestSums[col + 1];
                    bestParentSum = Math.min(bestParentSum, upperRightSum);
                }

                currRowBestSums[col] = matrix[row][col] + bestParentSum;
            }

            // Advance the rolling row reference to the newly computed row
            prevRowBestSums = currRowBestSums;
        }

        // Minimum value in the final row is the minimum falling path sum
        int globalMinPathSum = Integer.MAX_VALUE;
        for (int finalColSum : prevRowBestSums) {
            if (finalColSum < globalMinPathSum) {
                globalMinPathSum = finalColSum;
            }
        }

        return globalMinPathSum;
    }

    /**
     * ========================================================================
     * APPROACH 5: In-Place Bottom-Up DP (O(1) Auxiliary Space — When Mutation Allowed)
     * ========================================================================
     * Idea: If the interviewer confirms that mutating the input `matrix` is
     * acceptable, we can store the DP results directly inside `matrix[row][col]`
     * as we sweep from `row = 1` down to `gridSize - 1`, using ZERO extra arrays!
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Visits `(N - 1) * N` cells once each in O(1) time per cell -> O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(1) Auxiliary Space
     * - Reuses `matrix` itself for DP storage and uses only scalar primitive
     *   variables -> O(1) extra space.
     */
    public int minFallingPathSumInPlace(int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return 0;
        }

        int gridSize = matrix.length;

        for (int row = 1; row < gridSize; row++) {
            int prevRow = row - 1;

            for (int col = 0; col < gridSize; col++) {
                int bestParentSum = matrix[prevRow][col];

                if (col > 0) {
                    bestParentSum = Math.min(bestParentSum, matrix[prevRow][col - 1]);
                }
                if (col < gridSize - 1) {
                    bestParentSum = Math.min(bestParentSum, matrix[prevRow][col + 1]);
                }

                matrix[row][col] += bestParentSum;
            }
        }

        int lastRowIndex = gridSize - 1;
        int globalMinPathSum = Integer.MAX_VALUE;

        for (int col = 0; col < gridSize; col++) {
            if (matrix[lastRowIndex][col] < globalMinPathSum) {
                globalMinPathSum = matrix[lastRowIndex][col];
            }
        }

        return globalMinPathSum;
    }

    /**
     * Helper method to deep-copy a 2D matrix so our test runner can safely test
     * the in-place method without corrupting the test fixture for other checks.
     */
    private static int[][] deepCopyMatrix(int[][] sourceMatrix) {
        int[][] copy = new int[sourceMatrix.length][];
        for (int row = 0; row < sourceMatrix.length; row++) {
            copy[row] = Arrays.copyOf(sourceMatrix[row], sourceMatrix[row].length);
        }
        return copy;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new MinimumFallingPathSum();

        record TestCase(int[][] matrix, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[][]{
                {2, 1, 3},
                {6, 5, 4},
                {7, 8, 9}
            }, 13),                                         // Example 1: 1 -> 5 -> 7 or 1 -> 4 -> 8
            new TestCase(new int[][]{
                {-19, 57},
                {-40, -5}
            }, -59),                                        // Example 2: -19 -> -40
            new TestCase(new int[][]{
                {-48}
            }, -48),                                        // Edge case: 1 x 1 negative matrix
            new TestCase(new int[][]{
                {-1, -2, -3},
                {-4, -5, -6},
                {-7, -8, -9}
            }, -18),                                        // All negative numbers (tests sentinel safety)
            new TestCase(new int[][]{
                {100, -42, -46, -41},
                {31, 97, 10, -10},
                {-58, -51, 82, 89},
                {51, 81, 69, -51}
            }, -36)                                         // Multi-step diagonal zigzag (-46 -> -10 -> 82 -> -51? No: -42 -> 10 -> -51 -> 51? Wait: -46 -> 10 -> -51 -> 51 = -36)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Matrix   : " + Arrays.deepToString(tc.matrix));
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential O(N * 3^N) blowup on large grids
            if (tc.matrix.length <= 10) {
                System.out.println("Recursive (Brute)  : " + solver.minFallingPathSumRecursive(tc.matrix));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(N * 3^N) for N > 10)");
            }

            System.out.println("Memoization        : " + solver.minFallingPathSumMemo(tc.matrix));
            System.out.println("Tabulation 2D      : " + solver.minFallingPathSumTabulation2D(tc.matrix));
            System.out.println("Space Optimized 1D : " + solver.minFallingPathSumSpaceOptimized1D(tc.matrix));
            System.out.println("In-Place O(1) Space: " + solver.minFallingPathSumInPlace(deepCopyMatrix(tc.matrix)));
            System.out.println();
        }
    }
}









































import java.util.Arrays;

public class MinimumFallingPathSum {

    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * State:
     *
     *     solve(matrix, row, col)
     *
     *     = minimum falling path sum from the first row
     *       to the cell (row, col).
     *
     * Instead of asking which cell we should visit next,
     * we ask:
     *
     *     What is the minimum path sum that reaches this cell?
     *
     * Possible previous cells:
     *
     *     (row - 1, col - 1)  upper-left
     *     (row - 1, col)      directly above
     *     (row - 1, col + 1)  upper-right
     *
     * Recurrence:
     *
     *     solve(row, col) =
     *         matrix[row][col]
     *         + min(
     *               solve(row - 1, col - 1),
     *               solve(row - 1, col),
     *               solve(row - 1, col + 1)
     *           )
     *
     * Boundary:
     *
     *     If col < 0 or col >= n, this path is invalid.
     *
     *     Return a large value so that Math.min() will
     *     never select an invalid path.
     *
     * Base case:
     *
     *     row == 0
     *
     *     We have reached the first row.
     *     Since we can start anywhere in this row,
     *     the path sum is simply matrix[0][col].
     *
     * Final answer:
     *
     *     Try reaching every cell in the last row.
     *     Return the minimum among them.
     *
     * Time Complexity:
     *     O(3^n) per starting endpoint in the loose bound.
     *     There are n possible endpoints in the last row.
     *
     * Space Complexity:
     *     O(n) recursion stack.
     */
    public static int minFallingPathSumRecursion(int[][] matrix) {

        int n = matrix.length;

        int minimumPathSum = Integer.MAX_VALUE;

        // We can finish at any cell in the last row.
        for (int col = 0; col < n; col++) {

            minimumPathSum = Math.min(
                    minimumPathSum,
                    solveRecursion(matrix, n - 1, col)
            );
        }

        return minimumPathSum;
    }

    private static int solveRecursion(
            int[][] matrix,
            int row,
            int col
    ) {

        int n = matrix.length;

        // Invalid column: this path cannot reach this cell.
        if (col < 0 || col >= n) {
            return Integer.MAX_VALUE;
        }

        // Base case: reached the first row.
        // We can start at any first-row cell.
        if (row == 0) {
            return matrix[0][col];
        }

        // Calculate the minimum path sum from the three
        // possible cells in the previous row.
        int upperLeft = solveRecursion(
                matrix,
                row - 1,
                col - 1
        );

        int directlyAbove = solveRecursion(
                matrix,
                row - 1,
                col
        );

        int upperRight = solveRecursion(
                matrix,
                row - 1,
                col + 1
        );

        int minimumPreviousPath = Math.min(
                upperLeft,
                Math.min(directlyAbove, upperRight)
        );

        // Add the value of the current cell.
        return matrix[row][col] + minimumPreviousPath;
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (MEMOIZATION)
     * ============================================================
     *
     * The recursive solution repeatedly calculates the
     * same (row, col) state.
     *
     * For example, multiple paths may reach the same cell.
     * Once we know the minimum path sum to that cell,
     * we do not need to calculate it again.
     *
     * memo[row][col] =
     *     minimum falling path sum ending at (row, col)
     *
     * -1 means the state has not been calculated.
     *
     * NOTE:
     * Matrix values can be negative, so we cannot use
     * zero to represent an uncomputed state.
     *
     * Time Complexity:
     *     O(n^2)
     *
     * Space Complexity:
     *     O(n^2) memo + O(n) recursion stack
     *     Overall O(n^2).
     */
    public static int minFallingPathSumMemoization(int[][] matrix) {

        int n = matrix.length;

        int[][] memo = new int[n][n];

        // Every state is initially uncomputed.
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        int minimumPathSum = Integer.MAX_VALUE;

        // Try every possible destination in the last row.
        for (int col = 0; col < n; col++) {

            minimumPathSum = Math.min(
                    minimumPathSum,
                    solveMemo(matrix, n - 1, col, memo)
            );
        }

        return minimumPathSum;
    }

    private static int solveMemo(
            int[][] matrix,
            int row,
            int col,
            int[][] memo
    ) {

        int n = matrix.length;

        if (col < 0 || col >= n) {
            return Integer.MAX_VALUE;
        }

        if (row == 0) {
            return matrix[0][col];
        }

        // Return the already calculated answer.
        if (memo[row][col] != -1) {
            return memo[row][col];
        }

        int upperLeft = solveMemo(
                matrix,
                row - 1,
                col - 1,
                memo
        );

        int directlyAbove = solveMemo(
                matrix,
                row - 1,
                col,
                memo
        );

        int upperRight = solveMemo(
                matrix,
                row - 1,
                col + 1,
                memo
        );

        int minimumPreviousPath = Math.min(
                upperLeft,
                Math.min(directlyAbove, upperRight)
        );

        memo[row][col] =
                matrix[row][col] + minimumPreviousPath;

        return memo[row][col];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * State:
     *
     *     dp[row][col] =
     *         minimum falling path sum ending at (row, col)
     *
     * Base case:
     *
     *     dp[0][col] = matrix[0][col]
     *
     * Transition:
     *
     *     dp[row][col] =
     *         matrix[row][col]
     *         + min(
     *               dp[row - 1][col - 1],
     *               dp[row - 1][col],
     *               dp[row - 1][col + 1]
     *           )
     *
     * We calculate row by row from top to bottom.
     *
     * Why?
     *
     * The current row depends only on the previous row.
     * Therefore, the previous row must be ready first.
     *
     * Time Complexity:
     *     O(n^2)
     *
     * Space Complexity:
     *     O(n^2)
     */
    public static int minFallingPathSumTabulation(int[][] matrix) {

        int n = matrix.length;

        int[][] dp = new int[n][n];

        // First row: any cell can be the starting position.
        for (int col = 0; col < n; col++) {
            dp[0][col] = matrix[0][col];
        }

        // Calculate minimum path sums for every later row.
        for (int row = 1; row < n; row++) {

            for (int col = 0; col < n; col++) {

                // Initialize with the directly-above path.
                int minimumPreviousPath = dp[row - 1][col];

                // Check upper-left if it exists.
                if (col > 0) {
                    minimumPreviousPath = Math.min(
                            minimumPreviousPath,
                            dp[row - 1][col - 1]
                    );
                }

                // Check upper-right if it exists.
                if (col < n - 1) {
                    minimumPreviousPath = Math.min(
                            minimumPreviousPath,
                            dp[row - 1][col + 1]
                    );
                }

                // Include the current cell's value.
                dp[row][col] =
                        matrix[row][col] + minimumPreviousPath;
            }
        }

        // We can end at any column of the final row.
        int minimumPathSum = Integer.MAX_VALUE;

        for (int col = 0; col < n; col++) {
            minimumPathSum = Math.min(
                    minimumPathSum,
                    dp[n - 1][col]
            );
        }

        return minimumPathSum;
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP
     * ============================================================
     *
     * Observe:
     *
     *     dp[row][col] depends only on dp[row - 1][...]
     *
     * We do not need to retain every previous row.
     *
     * Maintain:
     *
     *     previousRow[col] = minimum path sum ending
     *                        at the previous row's column
     *
     *     currentRow[col] = minimum path sum ending
     *                       at the current row's column
     *
     * After processing a row:
     *
     *     previousRow = currentRow
     *
     * This reduces DP space from O(n^2) to O(n).
     *
     * Time Complexity:
     *     O(n^2)
     *
     * Space Complexity:
     *     O(n)
     */
    public static int minFallingPathSumSpaceOptimized(int[][] matrix) {

        int n = matrix.length;

        // Initially, the first row is the previous row.
        int[] previousRow = matrix[0].clone();

        // Reusable storage for the next row.
        int[] currentRow = new int[n];

        for (int row = 1; row < n; row++) {

            for (int col = 0; col < n; col++) {

                // Directly above is always a valid predecessor.
                int minimumPreviousPath = previousRow[col];

                // Upper-left predecessor.
                if (col > 0) {
                    minimumPreviousPath = Math.min(
                            minimumPreviousPath,
                            previousRow[col - 1]
                    );
                }

                // Upper-right predecessor.
                if (col < n - 1) {
                    minimumPreviousPath = Math.min(
                            minimumPreviousPath,
                            previousRow[col + 1]
                    );
                }

                currentRow[col] =
                        matrix[row][col] + minimumPreviousPath;
            }

            // The current row becomes the previous row
            // for the next iteration.
            int[] temp = previousRow;
            previousRow = currentRow;
            currentRow = temp;
        }

        // previousRow now contains the DP values for the last row.
        int minimumPathSum = Integer.MAX_VALUE;

        for (int col = 0; col < n; col++) {
            minimumPathSum = Math.min(
                    minimumPathSum,
                    previousRow[col]
            );
        }

        return minimumPathSum;
    }


    /*
     * ============================================================
     * APPROACH 5: IN-PLACE DP
     * ============================================================
     *
     * We can use matrix itself as the DP table.
     *
     * After processing:
     *
     *     matrix[row][col] =
     *         minimum path sum ending at (row, col)
     *
     * This eliminates the extra DP array.
     *
     * IMPORTANT:
     *
     * This approach modifies the input matrix.
     *
     * Time Complexity:
     *     O(n^2)
     *
     * Extra Space Complexity:
     *     O(1)
     */
    public static int minFallingPathSumInPlace(int[][] matrix) {

        int n = matrix.length;

        for (int row = 1; row < n; row++) {

            for (int col = 0; col < n; col++) {

                int minimumPreviousPath = matrix[row - 1][col];

                if (col > 0) {
                    minimumPreviousPath = Math.min(
                            minimumPreviousPath,
                            matrix[row - 1][col - 1]
                    );
                }

                if (col < n - 1) {
                    minimumPreviousPath = Math.min(
                            minimumPreviousPath,
                            matrix[row - 1][col + 1]
                    );
                }

                // Overwrite current cell with the DP result.
                matrix[row][col] += minimumPreviousPath;
            }
        }

        // The final row now stores the minimum path sum
        // ending at each possible destination.
        int minimumPathSum = Integer.MAX_VALUE;

        for (int col = 0; col < n; col++) {
            minimumPathSum = Math.min(
                    minimumPathSum,
                    matrix[n - 1][col]
            );
        }

        return minimumPathSum;
    }


    public static void main(String[] args) {

        int[][] matrix1 = {
                {2, 1, 3},
                {6, 5, 4},
                {7, 8, 9}
        };

        System.out.println(
                minFallingPathSumRecursion(matrix1)
        ); // 13

        System.out.println(
                minFallingPathSumMemoization(matrix1)
        ); // 13

        System.out.println(
                minFallingPathSumTabulation(matrix1)
        ); // 13

        System.out.println(
                minFallingPathSumSpaceOptimized(matrix1)
        ); // 13

        int[][] matrix2 = {
                {-19, 57},
                {-40, -5}
        };

        System.out.println(
                minFallingPathSumSpaceOptimized(matrix2)
        ); // -59
    }
}

















































class MinFallingPathSum {

    public int minFallingPathSum(int[][] matrix) {
        int n = matrix.length;
        int[][] dp = new int[n][n];
        for (int row = n - 2; row >= 0; row--) {
            for (int col = 0; col < n; col++) {
                if (col == 0) {
                    dp[row][col] = matrix[row][col]
                            + Math.min(dp[row + 1][col], dp[row + 1][col + 1]);
                } else if (col == n - 1) {
                    dp[row][col] = matrix[row][col]
                            + Math.min(dp[row + 1][col], dp[row + 1][col - 1]);
                } else {
                    dp[row][col] = matrix[row][col]
                            + Math.min(dp[row + 1][col],
                                    Math.min(dp[row + 1][col - 1], dp[row + 1][col + 1]));
                }
            }
        }

        int min = Integer.MAX_VALUE;
        for (int col : dp[0]) {
            if (col < min)
                min = col;
        }

        return min;
    }

    // Time: O(n^2) — visit each cell once
    // Space: O(n^2) — for the DP table
    public int minFallingPathSum2(int[][] matrix) {
        int n = matrix.length;
        int[][] dp = new int[n][n];

        // Base case: first row is the same
        for (int j = 0; j < n; j++) {
            dp[0][j] = matrix[0][j];
        }

        // Fill the dp table
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int minAbove = dp[i - 1][j]; // directly above

                if (j > 0) {
                    minAbove = Math.min(minAbove, dp[i - 1][j - 1]); // diagonally left
                }

                if (j < n - 1) {
                    minAbove = Math.min(minAbove, dp[i - 1][j + 1]); // diagonally right
                }

                dp[i][j] = matrix[i][j] + minAbove;
            }
        }

        // The answer is the min value in the last row
        int result = Integer.MAX_VALUE;
        for (int j = 0; j < n; j++) {
            result = Math.min(result, dp[n - 1][j]);
        }

        return result;
    }

    // Time: O(n²) – All n x n elements are processed once.
    // Space: O(n) – Only two rows are stored at a time: prev and curr.
    public int minFallingPathSum3(int[][] matrix) {
        int n = matrix.length;
        int[] prev = new int[n];

        // Initialize with the first row
        for (int j = 0; j < n; j++) {
            prev[j] = matrix[0][j];
        }

        // DP for each row starting from the second
        for (int i = 1; i < n; i++) {
            int[] curr = new int[n];
            for (int j = 0; j < n; j++) {
                int minAbove = prev[j];

                if (j > 0) {
                    minAbove = Math.min(minAbove, prev[j - 1]);
                }

                if (j < n - 1) {
                    minAbove = Math.min(minAbove, prev[j + 1]);
                }

                curr[j] = matrix[i][j] + minAbove;
            }
            prev = curr; // Move to the next row
        }

        // Final answer is the min in the last processed row
        int result = Integer.MAX_VALUE;
        for (int val : prev) {
            result = Math.min(result, val);
        }

        return result;
    }

}
