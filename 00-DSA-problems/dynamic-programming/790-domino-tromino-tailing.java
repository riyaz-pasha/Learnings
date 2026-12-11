import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Domino and Tromino Tiling (LeetCode 790)
 * You have two types of tiles: a 2 x 1 domino shape and an L-shaped tromino
 * (3 squares). You may rotate these shapes freely.
 * 
 * Given an integer `n`, return the number of ways to tile a `2 x n` board.
 * Since the answer may be very large, return it modulo `10^9 + 7`.
 * 
 * In a valid tiling, every square on the board must be covered by a tile.
 * Two tilings are distinct if and only if there exist two 4-directionally
 * adjacent cells on the board such that in one tiling both squares are
 * occupied by the same tile, while in the other they are not.
 * 
 * Constraints:
 * 1 <= n <= 1000
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests your ability to model jagged
 * boundary profiles in a State Machine DP and then derive an algebraic or
 * matrix-exponentiation optimization.
 * 
 * Q: "Why can't we solve this using only completely filled `2 x k` rectangles?"
 * A: Placing a 3-square L-tromino onto a flat `2 x k` boundary leaves a
 *    jagged profile where column `k` has ONE square covered and ONE square
 *    empty. Therefore, our DP state must track both **flat** boundaries and
 *    **single-cell overhang** boundaries.
 * 
 * Q: "Do we need separate states for a top-cell overhang vs. a bottom-cell
 *     overhang?"
 * A: CRITICAL SENIOR INSIGHT — VERTICAL SYMMETRY:
 *    The board is completely symmetric across its horizontal midline. The
 *    number of ways to cover `2 x k` columns plus the TOP cell of column `k`
 *    is identical to the number of ways to cover `2 x k` columns plus the
 *    BOTTOM cell of column `k`. Thus, we only need TWO states per column `k`:
 *      1. `fullWays[k]`: ways to cover an exact `2 x k` rectangle (columns `0..k-1`).
 *      2. `partialWays[k]`: ways to cover `2 x k` columns PLUS one specific
 *         overhang cell (say, the top cell) in column `k` (`2k + 1` squares).
 * 
 * Q: "Can intermediate additions overflow a 32-bit `int` before taking modulo?"
 * A: Yes! `MODULO = 1_000_000_007`. Adding `2 * partialWays + fullWays` can
 *    reach `~3 * 10^9`, exceeding `Integer.MAX_VALUE` (`2.14 * 10^9`). Using
 *    64-bit `long` for all state variables and intermediate arithmetic avoids
 *    signed 32-bit overflow cleanly.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define two state functions for column index `k`:
 * 
 *  1. `fullWays[k]` (exact `2 x k` board covered, `2k` squares):
 *     - From `fullWays[k - 1]`: place 1 vertical domino in column `k - 1`.
 *     - From `fullWays[k - 2]`: place 2 horizontal dominoes across columns `k - 2` and `k - 1`.
 *     - From `partialWays[k - 2]`: place 1 L-tromino to fill the missing cell
 *       in column `k - 2` AND both cells in column `k - 1`. Because the overhang
 *       in column `k - 2` could be either top OR bottom, there are 2 symmetric ways:
 *       `fullWays[k] = fullWays[k - 1] + fullWays[k - 2] + 2 * partialWays[k - 2]`
 * 
 *  2. `partialWays[k]` (`2 x k` board covered PLUS top cell of column `k`, `2k + 1` squares):
 *     - From `fullWays[k - 1]`: place 1 L-tromino covering both cells of
 *       column `k - 1` and the top cell of column `k` (1 specific orientation).
 *     - From `partialWays[k - 1]` (which has bottom cell of `k - 1` covered):
 *       place 1 horizontal domino across the top cells of columns `k - 1` and `k`.
 *       `partialWays[k] = fullWays[k - 1] + partialWays[k - 1]`
 * 
 *  ALGEBRAIC REDUCTION (L5 Bonus):
 *  Subtracting `fullWays[k - 1]` from `fullWays[k]` telescopes the `partialWays`
 *  terms into the remarkably clean 1-state recurrence:
 *     `dp[k] = 2 * dp[k - 1] + dp[k - 3]`  (for `k >= 3`)"
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (2-State Machine Tabulation)
 * ----------------------------------------------------------------------------
 * Base Cases at `k = 0` and `k = 1`:
 *   k = 0: fullWays[0] = 1 (empty board), partialWays[0] = 0 (no overhang possible)
 *   k = 1: fullWays[1] = 1 (1 vertical domino), partialWays[1] = 1 (1 L-tromino)
 * 
 * Step k = 2:
 *   - fullWays[2]    = fullWays[1] + fullWays[0] + 2 * partialWays[0]
 *                    = 1 + 1 + 2(0) = 2  (2 vertical OR 2 horizontal dominoes)
 *   - partialWays[2] = fullWays[1] + partialWays[1]
 *                    = 1 + 1 = 2
 * 
 * Step k = 3:
 *   - fullWays[3]    = fullWays[2] + fullWays[1] + 2 * partialWays[1]
 *                    = 2 + 1 + 2(1) = 5  (Matches Example 1!)
 *   - partialWays[3] = fullWays[2] + partialWays[2]
 *                    = 2 + 2 = 4
 * 
 * Step k = 4:
 *   - fullWays[4]    = fullWays[3] + fullWays[2] + 2 * partialWays[2]
 *                    = 5 + 2 + 2(2) = 11
 */
public class DominoAndTrominoTiling {

    private static final int MODULO = 1_000_000_007;

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Directly translate the mutually recursive `fullWays(k)` and
     * `partialWays(k)` state transitions into recursive methods.
     * 
     * TIME COMPLEXITY REASONING: O(3^N) (Exponential)
     * - Each call to `solveFullRecursive(k)` spawns 3 recursive calls:
     *   `solveFullRecursive(k - 1)`, `solveFullRecursive(k - 2)`, and
     *   `solvePartialRecursive(k - 2)`.
     * - Each call to `solvePartialRecursive(k)` spawns 2 recursive calls:
     *   `solveFullRecursive(k - 1)` and `solvePartialRecursive(k - 1)`.
     * - Because overlapping subproblems are re-evaluated from scratch on every
     *   branch, the recursion tree grows exponentially (~O(2.6^N) to O(3^N)).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No heap cache arrays are allocated.
     * - Every recursive step decreases `remainingCols` by 1 or 2, creating a
     *   maximum recursion call stack depth of `N` frames -> O(N) stack space.
     */
    public int numTilingsRecursive(int boardWidth) {
        if (boardWidth <= 0) {
            return 0;
        }

        long totalWays = solveFullRecursive(boardWidth);
        return (int) (totalWays % MODULO);
    }

    /**
     * Recursive helper returning the number of ways to completely tile a
     * `2 x remainingCols` board with a flat right boundary.
     */
    private long solveFullRecursive(int remainingCols) {
        // Base Case 1: A 2 x 0 empty board has 1 valid tiling (place zero tiles)
        if (remainingCols == 0) {
            return 1L;
        }
        // Base Case 2: A 2 x 1 board can only be tiled with 1 vertical domino
        if (remainingCols == 1) {
            return 1L;
        }

        // Transition 1: End with 1 vertical domino covering column `remainingCols - 1`
        long waysWithVerticalDomino = solveFullRecursive(remainingCols - 1);

        // Transition 2: End with 2 stacked horizontal dominoes covering the last 2 columns
        long waysWithTwoHorizontalDominoes = solveFullRecursive(remainingCols - 2);

        // Transition 3: Complete a jagged overhang from `remainingCols - 2` using an L-tromino.
        // Multiplied by 2 because the overhang cell can be on either the top or bottom row.
        long waysWithClosingTromino = 2L * solvePartialRecursive(remainingCols - 2);

        long totalFullWays = (waysWithVerticalDomino + waysWithTwoHorizontalDominoes + waysWithClosingTromino) % MODULO;
        return totalFullWays;
    }

    /**
     * Recursive helper returning the number of ways to tile `2 x remainingCols`
     * columns PLUS one specific overhang square in column `remainingCols`.
     */
    private long solvePartialRecursive(int remainingCols) {
        // Base Case: Cannot form an overhang at column 0 without placing any tiles
        if (remainingCols <= 0) {
            return 0L;
        }

        // Transition 1: Start from a flat `2 x (remainingCols - 1)` board and place
        // 1 L-tromino protruding into the target overhang square
        long waysFromFlatBoard = solveFullRecursive(remainingCols - 1);

        // Transition 2: Start from a jagged board at `remainingCols - 1` (with the opposite
        // row protruding) and place 1 horizontal domino to shift the overhang forward
        long waysFromPreviousOverhang = solvePartialRecursive(remainingCols - 1);

        long totalPartialWays = (waysFromFlatBoard + waysFromPreviousOverhang) % MODULO;
        return totalPartialWays;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Cache the results of `solveFullMemo(k)` and `solvePartialMemo(k)`
     * in two 1D memoization arrays (`fullMemo` and `partialMemo`) so every
     * `(column, stateType)` pair is computed at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - There are `N + 1` states in `fullMemo` and `N + 1` states in `partialMemo`,
     *   giving `2 * (N + 1) = O(N)` total states.
     * - Each state is computed once and transitions in O(1) time (at most 3
     *   memoized lookups and modular additions) -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `fullMemo` and `partialMemo` each allocate `N + 1` 64-bit `long` elements
     *   -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack space.
     */
    public int numTilingsMemo(int boardWidth) {
        if (boardWidth <= 0) {
            return 0;
        }

        // Cache arrays initialized to -1 to represent unvisited states
        long[] fullMemo = new long[boardWidth + 1];
        long[] partialMemo = new long[boardWidth + 1];
        Arrays.fill(fullMemo, -1L);
        Arrays.fill(partialMemo, -1L);

        long totalWays = solveFullMemo(boardWidth, fullMemo, partialMemo);
        return (int) (totalWays % MODULO);
    }

    /**
     * Top-down memoized helper for exact `2 x remainingCols` tilings.
     */
    private long solveFullMemo(int remainingCols, long[] fullMemo, long[] partialMemo) {
        if (remainingCols == 0 || remainingCols == 1) {
            return 1L;
        }

        // Cache Hit: Return stored result in O(1) time
        if (fullMemo[remainingCols] != -1L) {
            return fullMemo[remainingCols];
        }

        long waysWithVerticalDomino = solveFullMemo(remainingCols - 1, fullMemo, partialMemo);
        long waysWithTwoHorizontalDominoes = solveFullMemo(remainingCols - 2, fullMemo, partialMemo);
        long waysWithClosingTromino = 2L * solvePartialMemo(remainingCols - 2, fullMemo, partialMemo);

        long totalFullWays = (waysWithVerticalDomino + waysWithTwoHorizontalDominoes + waysWithClosingTromino) % MODULO;

        fullMemo[remainingCols] = totalFullWays;
        return totalFullWays;
    }

    /**
     * Top-down memoized helper for `2 x remainingCols` tilings with a single-cell overhang.
     */
    private long solvePartialMemo(int remainingCols, long[] fullMemo, long[] partialMemo) {
        if (remainingCols <= 0) {
            return 0L;
        }

        // Cache Hit: Return stored result in O(1) time
        if (partialMemo[remainingCols] != -1L) {
            return partialMemo[remainingCols];
        }

        long waysFromFlatBoard = solveFullMemo(remainingCols - 1, fullMemo, partialMemo);
        long waysFromPreviousOverhang = solvePartialMemo(remainingCols - 1, fullMemo, partialMemo);

        long totalPartialWays = (waysFromFlatBoard + waysFromPreviousOverhang) % MODULO;

        partialMemo[remainingCols] = totalPartialWays;
        return totalPartialWays;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (2-State Machine Tabulation)
     * ========================================================================
     * Idea: Iteratively populate `fullWays[col]` and `partialWays[col]` from
     * `col = 2` up to `boardWidth`, eliminating recursion stack overhead.
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - Allocating and initializing the two arrays takes O(N) time.
     * - The single `for` loop executes `N - 1` iterations (`col` from `2` to `N`),
     *   performing a fixed number of array lookups and modular additions per step
     *   -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `fullWays` and `partialWays` allocate two 1D `long[]` arrays of size `N + 1`
     *   (~16 KB total for N = 1000) -> O(N) heap space.
     * - Recursion stack space is O(1).
     */
    public int numTilingsTabulation(int boardWidth) {
        if (boardWidth <= 0) {
            return 0;
        }
        if (boardWidth == 1) {
            return 1;
        }

        // fullWays[k]    = ways to tile an exact `2 x k` board
        // partialWays[k] = ways to tile `2 x k` columns plus 1 specific cell in column `k`
        long[] fullWays = new long[boardWidth + 1];
        long[] partialWays = new long[boardWidth + 1];

        // Base Cases for columns 0 and 1
        fullWays[0] = 1L;
        partialWays[0] = 0L;

        fullWays[1] = 1L;
        partialWays[1] = 1L;

        // Build solutions iteratively from column 2 up to `boardWidth`
        for (int col = 2; col <= boardWidth; col++) {
            long verticalDominoWays = fullWays[col - 1];
            long horizontalDominoPairWays = fullWays[col - 2];
            long closingTrominoWays = 2L * partialWays[col - 2];

            fullWays[col] = (verticalDominoWays + horizontalDominoPairWays + closingTrominoWays) % MODULO;

            long openingTrominoWays = fullWays[col - 1];
            long extendingHorizontalDominoWays = partialWays[col - 1];

            partialWays[col] = (openingTrominoWays + extendingHorizontalDominoWays) % MODULO;
        }

        return (int) fullWays[boardWidth];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized State Machine DP (O(1) Space — L4/L5 Target)
     * ========================================================================
     * Idea: In Approach 3, computing column `col` ONLY reads values from
     * columns `col - 1` and `col - 2`. Instead of keeping entire arrays of
     * length `N + 1`, we maintain four rolling scalar variables:
     *   - `fullTwoColsBack`    (`fullWays[col - 2]`)
     *   - `fullOneColBack`     (`fullWays[col - 1]`)
     *   - `partialTwoColsBack` (`partialWays[col - 2]`)
     *   - `partialOneColBack`  (`partialWays[col - 1]`)
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - The single loop runs `N - 1` iterations (`col` from `2` to `N`),
     *   performing O(1) modular arithmetic per step -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(1)
     * - Uses strictly a constant number of primitive `long` variables with
     *   zero heap allocations -> O(1) space.
     */
    public int numTilingsSpaceOptimized(int boardWidth) {
        if (boardWidth <= 0) {
            return 0;
        }
        if (boardWidth == 1) {
            return 1;
        }

        // Rolling state variables seeded with Base Cases for col = 0 and col = 1
        long fullTwoColsBack = 1L;    // fullWays[0]
        long fullOneColBack = 1L;     // fullWays[1]

        long partialTwoColsBack = 0L; // partialWays[0]
        long partialOneColBack = 1L;  // partialWays[1]

        for (int col = 2; col <= boardWidth; col++) {
            // Compute `fullWays[col]` from states at `col - 1` and `col - 2`
            long closingTrominoWays = 2L * partialTwoColsBack;
            long currentFullWays = (fullOneColBack + fullTwoColsBack + closingTrominoWays) % MODULO;

            // Compute `partialWays[col]` from states at `col - 1`
            long currentPartialWays = (fullOneColBack + partialOneColBack) % MODULO;

            // Slide both two-column windows forward for the next column
            fullTwoColsBack = fullOneColBack;
            fullOneColBack = currentFullWays;

            partialTwoColsBack = partialOneColBack;
            partialOneColBack = currentPartialWays;
        }

        return (int) fullOneColBack;
    }

    /**
     * ========================================================================
     * APPROACH 5: Matrix Exponentiation of Linear Recurrence (L5 O(log N) Bonus)
     * ========================================================================
     * Idea: By algebraically telescoping `partialWays` out of the 2-state
     * system, `fullWays[k]` satisfies the 3rd-order homogeneous linear recurrence:
     *   `dp[k] = 2 * dp[k - 1] + 0 * dp[k - 2] + 1 * dp[k - 3]`  (for `k >= 3`)
     *   with `dp[0] = 1, dp[1] = 1, dp[2] = 2`.
     * 
     * If an interviewer scales the constraint from `n <= 1000` to `n <= 10^18`,
     * any O(N) DP will Time Limit Exceed. Expressing the transition as a `3 x 3`
     * matrix multiplication and raising it to power `n - 2` via Binary
     * Exponentiation solves the problem in O(log N) time!
     * 
     * Transition Matrix `T`:
     *   | dp[k]     |   | 2  0  1 |   | dp[k - 1] |
     *   | dp[k - 1] | = | 1  0  0 | * | dp[k - 2] |
     *   | dp[k - 2] |   | 0  1  0 |   | dp[k - 3] |
     * 
     * TIME COMPLEXITY REASONING: O(log N)
     * - Binary exponentiation performs `O(log N)` squarings and multiplications
     *   of fixed `3 x 3` matrices. Each `3 x 3` matrix multiplication executes
     *   `3^3 = 27` scalar operations (O(1) time) -> O(log N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(1)
     * - Allocates only fixed-size `3 x 3` primitive `long` matrices -> O(1) space.
     */
    public int numTilingsMatrixExponentiation(int boardWidth) {
        if (boardWidth <= 0) {
            return 0;
        }
        if (boardWidth == 1) {
            return 1;
        }
        if (boardWidth == 2) {
            return 2;
        }

        // 3 x 3 recurrence transition matrix for `dp[k] = 2*dp[k-1] + 0*dp[k-2] + 1*dp[k-3]`
        long[][] transitionMatrix = {
            {2L, 0L, 1L},
            {1L, 0L, 0L},
            {0L, 1L, 0L}
        };

        // Raise `transitionMatrix` to the power `(boardWidth - 2)` to advance from
        // base state vector `[dp[2], dp[1], dp[0]]^T = [2, 1, 1]^T` to `[dp[n], dp[n-1], dp[n-2]]^T`
        long[][] poweredMatrix = matrixPower(transitionMatrix, boardWidth - 2);

        // Multiply top row of `poweredMatrix` with base state vector `[dp[2]=2, dp[1]=1, dp[0]=1]`
        long termFromDp2 = (poweredMatrix[0][0] * 2L) % MODULO;
        long termFromDp1 = (poweredMatrix[0][1] * 1L) % MODULO;
        long termFromDp0 = (poweredMatrix[0][2] * 1L) % MODULO;

        long result = (termFromDp2 + termFromDp1 + termFromDp0) % MODULO;
        return (int) result;
    }

    /**
     * Computes `baseMatrix ^ exponent` modulo `MODULO` using Binary Exponentiation.
     */
    private long[][] matrixPower(long[][] baseMatrix, int exponent) {
        // Initialize `resultMatrix` as the 3 x 3 Identity Matrix
        long[][] resultMatrix = {
            {1L, 0L, 0L},
            {0L, 1L, 0L},
            {0L, 0L, 1L}
        };

        long[][] currentPower = baseMatrix;
        int remainingExponent = exponent;

        while (remainingExponent > 0) {
            boolean isLowestBitSet = ((remainingExponent & 1) == 1);
            if (isLowestBitSet) {
                resultMatrix = multiply3x3Matrices(resultMatrix, currentPower);
            }

            currentPower = multiply3x3Matrices(currentPower, currentPower);
            remainingExponent >>= 1;
        }

        return resultMatrix;
    }

    /**
     * Multiplies two `3 x 3` matrices modulo `MODULO`.
     */
    private long[][] multiply3x3Matrices(long[][] leftMatrix, long[][] rightMatrix) {
        long[][] product = new long[3][3];

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                long cellSum = 0L;
                for (int k = 0; k < 3; k++) {
                    long termProduct = (leftMatrix[row][k] * rightMatrix[k][col]) % MODULO;
                    cellSum = (cellSum + termProduct) % MODULO;
                }
                product[row][col] = cellSum;
            }
        }

        return product;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new DominoAndTrominoTiling();

        record TestCase(int n, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(1, 1),             // Example 2: 1 vertical domino
            new TestCase(2, 2),             // 2 vertical or 2 horizontal dominoes
            new TestCase(3, 5),             // Example 1: 5 distinct tilings
            new TestCase(4, 11),            // 4th Domino-Tromino number
            new TestCase(5, 24),            // 5th Domino-Tromino number
            new TestCase(30, 312342182),    // Tests modulo 10^9 + 7 arithmetic
            new TestCase(1000, 979232805)   // Upper constraint boundary
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Board (2 x n) : 2 x " + tc.n);
            System.out.println("Expected      : " + tc.expected);

            // Guard plain recursion against exponential O(3^N) blowup on larger n
            if (tc.n <= 15) {
                System.out.println("Recursive (Brute)  : " + solver.numTilingsRecursive(tc.n));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(3^N) for n > 15)");
            }

            System.out.println("Memoization        : " + solver.numTilingsMemo(tc.n));
            System.out.println("Tabulation 1D      : " + solver.numTilingsTabulation(tc.n));
            System.out.println("Space Optimized    : " + solver.numTilingsSpaceOptimized(tc.n));
            System.out.println("Matrix Exp O(logN) : " + solver.numTilingsMatrixExponentiation(tc.n));
            System.out.println();
        }
    }
}









































import java.util.Arrays;

public class DominoAndTrominoTiling {

    private static final int MOD = 1_000_000_007;

    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * State:
     *
     *     solve(n) = number of ways to completely tile a 2 x n board
     *
     * Recurrence:
     *
     *     solve(n) = 2 * solve(n - 1) + solve(n - 3)
     *
     * Base cases:
     *
     *     solve(0) = 1
     *     solve(1) = 1
     *     solve(2) = 2
     *
     * Why n - 3?
     *
     * The final part of the tiling can be formed by:
     *
     *     1. Extending a complete board of width n - 1.
     *        There are two ways to extend certain arrangements,
     *        which leads to the factor 2 * solve(n - 1).
     *
     *     2. Extending a complete board of width n - 3 using
     *        the special tromino configurations.
     *
     * This is the compact recurrence derived from the
     * complete-board and gap-state DP.
     *
     * Time Complexity:
     *     Exponential due to repeated subproblems.
     *
     * Space Complexity:
     *     O(n) recursion stack.
     */
    public static int numTilingsRecursion(int n) {

        if (n == 0) {
            return 1;
        }

        if (n == 1) {
            return 1;
        }

        if (n == 2) {
            return 2;
        }

        long result =
                2L * numTilingsRecursion(n - 1)
                + numTilingsRecursion(n - 3);

        return (int) (result % MOD);
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (MEMOIZATION)
     * ============================================================
     *
     * Pure recursion repeatedly calculates the same values.
     *
     * For example:
     *
     *     solve(5) calls solve(4) and solve(2)
     *     solve(4) calls solve(3) and solve(1)
     *     solve(3) calls solve(2) and solve(0)
     *
     *     solve(2) is calculated multiple times.
     *
     * Store the answer for each n after calculating it.
     *
     * memo[n] = number of ways to tile a 2 x n board
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(n) memo + O(n) recursion stack
     *     Overall O(n).
     */
    public static int numTilingsMemoization(int n) {

        long[] memo = new long[n + 1];

        // -1 means the state has not been calculated yet.
        Arrays.fill(memo, -1);

        return (int) solveMemo(n, memo);
    }

    private static long solveMemo(int n, long[] memo) {

        if (n == 0) {
            return 1;
        }

        if (n == 1) {
            return 1;
        }

        if (n == 2) {
            return 2;
        }

        if (memo[n] != -1) {
            return memo[n];
        }

        memo[n] = (
                2L * solveMemo(n - 1, memo)
                + solveMemo(n - 3, memo)
        ) % MOD;

        return memo[n];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * dp[n] = number of ways to tile a 2 x n board
     *
     * Base cases:
     *
     *     dp[0] = 1
     *     dp[1] = 1
     *     dp[2] = 2
     *
     * Transition:
     *
     *     dp[n] = 2 * dp[n - 1] + dp[n - 3]
     *
     * We calculate from left to right because each state
     * depends on smaller values.
     *
     * MOD is required because the number of tilings grows
     * very rapidly and can exceed the int/long range.
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(n)
     */
    public static int numTilingsTabulation(int n) {

        long[] dp = new long[n + 1];

        dp[0] = 1;

        if (n >= 1) {
            dp[1] = 1;
        }

        if (n >= 2) {
            dp[2] = 2;
        }

        for (int width = 3; width <= n; width++) {

            // Multiply by 2 using long to avoid intermediate int overflow.
            dp[width] = (
                    2L * dp[width - 1]
                    + dp[width - 3]
            ) % MOD;
        }

        return (int) dp[n];
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP
     * ============================================================
     *
     * Recurrence:
     *
     *     dp[n] = 2 * dp[n - 1] + dp[n - 3]
     *
     * To calculate dp[n], we only need:
     *
     *     dp[n - 1]
     *     dp[n - 3]
     *
     * We do not need to keep the entire array.
     *
     * Maintain:
     *
     *     threeBack = dp[n - 3]
     *     oneBack   = dp[n - 1]
     *
     * We also need dp[n - 2] to correctly shift the variables
     * as the loop progresses.
     *
     * Variables:
     *
     *     dp0 = dp[width - 3]
     *     dp1 = dp[width - 2]
     *     dp2 = dp[width - 1]
     *
     * Current:
     *
     *     current = 2 * dp2 + dp0
     *
     * Shift:
     *
     *     dp0 = dp1
     *     dp1 = dp2
     *     dp2 = current
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(1)
     */
    public static int numTilingsSpaceOptimized(int n) {

        if (n == 0) {
            return 1;
        }

        if (n == 1) {
            return 1;
        }

        if (n == 2) {
            return 2;
        }

        // Initially these represent dp[0], dp[1], and dp[2].
        long dp0 = 1;
        long dp1 = 1;
        long dp2 = 2;

        for (int width = 3; width <= n; width++) {

            long current = (
                    2L * dp2 + dp0
            ) % MOD;

            // Shift the rolling window by one position.
            dp0 = dp1;
            dp1 = dp2;
            dp2 = current;
        }

        return (int) dp2;
    }


    /*
     * ============================================================
     * APPROACH 5: TWO-STATE DP WITH GAPS
     * ============================================================
     *
     * This approach is useful for understanding the geometry
     * of the problem rather than memorizing the compact recurrence.
     *
     * full[n] = number of ways to completely tile a 2 x n board
     *
     * gap[n] = number of ways to tile a 2 x n region while
     *          leaving one cell missing in the final column
     *
     * Base cases:
     *
     *     full[0] = 1
     *     full[1] = 1
     *     full[2] = 2
     *
     *     gap[1] = 1
     *
     * Gap transition:
     *
     *     gap[n] = full[n - 1] + gap[n - 1]
     *
     * Full transition:
     *
     *     full[n] = full[n - 1]
     *               + full[n - 2]
     *               + 2 * gap[n - 1]
     *
     * The factor 2 represents the two mirrored orientations
     * of the partial tromino configuration.
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(n)
     */
    public static int numTilingsTwoStateDP(int n) {

        long[] full = new long[n + 1];
        long[] gap = new long[n + 1];

        full[0] = 1;

        if (n >= 1) {
            full[1] = 1;
            gap[1] = 1;
        }

        if (n >= 2) {
            full[2] = 2;
        }

        for (int width = 2; width <= n; width++) {

            // A gap configuration can be extended from either
            // a complete board of width width - 1 or a prior gap.
            if (width >= 2) {
                gap[width] = (
                        full[width - 1]
                        + gap[width - 1]
                ) % MOD;
            }

            if (width >= 3) {

                // Complete the board by adding:
                // 1. A vertical domino
                // 2. Two horizontal dominoes
                // 3. One of the two mirrored gap completions
                full[width] = (
                        full[width - 1]
                        + full[width - 2]
                        + 2L * gap[width - 1]
                ) % MOD;
            }
        }

        return (int) full[n];
    }


    public static void main(String[] args) {

        System.out.println(numTilingsRecursion(3));             // 5
        System.out.println(numTilingsMemoization(3));           // 5
        System.out.println(numTilingsTabulation(3));             // 5
        System.out.println(numTilingsSpaceOptimized(3));         // 5
        System.out.println(numTilingsTwoStateDP(3));             // 5

        System.out.println(numTilingsSpaceOptimized(1));         // 1
        System.out.println(numTilingsSpaceOptimized(2));         // 2
        System.out.println(numTilingsSpaceOptimized(4));         // 11
        System.out.println(numTilingsSpaceOptimized(5));         // 24
    }
}


















































class DominoAndTrominoTiling1 {

    public int numTilings(int n) {
        final int MOD = 1_000_000_007;

        if (n == 1)
            return 1;
        if (n == 2)
            return 2;
        if (n == 3)
            return 5;

        long[] dp = new long[n + 1];
        dp[0] = 1;
        dp[1] = 1;
        dp[2] = 2;
        dp[3] = 5;

        for (int i = 4; i <= n; i++) {
            long verticalDominoOrTrominoExtension = dp[i - 1]; // covers vertical and part of tromino mirror logic
            long trominoShapes = dp[i - 3]; // trominoes that start fresh from 3-wide section

            dp[i] = (2 * verticalDominoOrTrominoExtension % MOD + trominoShapes) % MOD;
        }

        return (int) dp[n];
    }

}

class DominoAndTrominoTiling2 {

    final int MOD = 1_000_000_007;
    Long[][] memo;

    public int numTilings(int n) {
        // memo[i][0] = number of ways to tile from column i with no overhang
        // memo[i][1] = number of ways to tile from column i with overhang
        memo = new Long[n + 1][2];
        return (int) countTilings(0, n, false);
    }

    private long countTilings(int col, int n, boolean hasOverhang) {
        if (col == n) {
            return hasOverhang ? 0 : 1; // valid tiling only if no overhang left
        }
        if (col > n)
            return 0;

        int overhangFlag = hasOverhang ? 1 : 0;
        if (memo[col][overhangFlag] != null) {
            return memo[col][overhangFlag];
        }

        long totalWays = 0;

        if (hasOverhang) {
            // Complete the overhang in two ways:
            long fixWithHorizontalDomino = countTilings(col + 1, n, false);
            long extendOverhangWithTromino = countTilings(col + 1, n, true);
            totalWays = (fixWithHorizontalDomino + extendOverhangWithTromino) % MOD;
        } else {
            // 1. Place vertical domino
            long placeVerticalDomino = countTilings(col + 1, n, false);

            // 2. Place two horizontal dominoes
            long placeTwoHorizontals = countTilings(col + 2, n, false);

            // 3. Place L-tromino (two orientations), causing overhang
            long placeTrominoWithOverhang = (2 * countTilings(col + 2, n, true)) % MOD;

            totalWays = (placeVerticalDomino + placeTwoHorizontals + placeTrominoWithOverhang) % MOD;
        }

        memo[col][overhangFlag] = totalWays;
        return totalWays;
    }

}

class DominoAndTrominoTiling4 {

    private static final int MOD = 1_000_000_007;
    private Long[][] memo;

    public int numTilings(int n) {
        // memo[col][0] → no overhang
        // memo[col][1] → has overhang
        memo = new Long[n + 1][2];
        return (int) dfs(0, n, false);
    }

    private long dfs(int col, int n, boolean hasOverhang) {

        // ===== BASE CASES =====

        // Reached exactly the end
        if (col == n) {
            return hasOverhang ? 0 : 1;
        }

        // Overshot board
        if (col > n) return 0;

        int state = hasOverhang ? 1 : 0;
        if (memo[col][state] != null) {
            return memo[col][state];
        }

        long ways = 0;

        if (!hasOverhang) {
            // 1) Vertical domino
            ways = (ways + dfs(col + 1, n, false)) % MOD;

            // 2) Two horizontal dominoes
            ways = (ways + dfs(col + 2, n, false)) % MOD;

            // 3) Tromino (2 orientations) → creates overhang
            ways = (ways + 2 * dfs(col + 2, n, true)) % MOD;
        } else {
            // 1) Fix overhang using tromino
            ways = (ways + dfs(col + 1, n, false)) % MOD;

            // 2) Extend overhang using domino + tromino
            ways = (ways + dfs(col + 1, n, true)) % MOD;
        }

        memo[col][state] = ways;
        return ways;
    }
}


class DominoAndTrominoTiling3 {

    private static final int MOD = 1_000_000_007;
    private Long[][] memo;

    public int numTilings(int n) {
        // memo[col][0] = no overhang at column `col`
        // memo[col][1] = overhang exists at column `col`
        memo = new Long[n + 1][2];
        return (int) countTilingsFrom(0, false, n);
    }

    private long countTilingsFrom(int col, boolean hasOverhang, int boardWidth) {
        if (col == boardWidth)
            return hasOverhang ? 0 : 1;
        if (col > boardWidth)
            return 0;

        int overhangState = hasOverhang ? 1 : 0;
        if (memo[col][overhangState] != null)
            return memo[col][overhangState];

        long ways;
        if (hasOverhang) {
            ways = handleOverhangAt(col, boardWidth);
        } else {
            ways = handleFullyAlignedAt(col, boardWidth);
        }

        return memo[col][overhangState] = ways;
    }

    // 🧩 When there's an overhang, fix it with a horizontal domino or extend it
    // with a mirrored tromino
    private long handleOverhangAt(int col, int n) {
        long fixWithHorizontalDomino = countTilingsFrom(col + 1, false, n);
        long extendWithMirroredTromino = countTilingsFrom(col + 1, true, n);
        return (fixWithHorizontalDomino + extendWithMirroredTromino) % MOD;
    }

    // 🧩 When perfectly aligned, explore all placements: vertical domino,
    // horizontal pair, or tromino
    private long handleFullyAlignedAt(int col, int n) {
        long placeVerticalDomino = countTilingsFrom(col + 1, false, n);
        long placeTwoHorizontalDominoes = countTilingsFrom(col + 2, false, n);
        long placeLShapedTromino = (2 * countTilingsFrom(col + 2, true, n)) % MOD;

        return (placeVerticalDomino + placeTwoHorizontalDominoes + placeLShapedTromino) % MOD;
    }

}

/**
 * DOMINO AND TROMINO TILING
 * 
 * PROBLEM UNDERSTANDING:
 * ---------------------
 * We have a 2 x n board to tile using:
 * 1. DOMINO (2x1): Can be vertical or horizontal
 *    Vertical:  [#]    Horizontal: [##]
 *               [#]
 * 
 * 2. TROMINO (L-shape): Can be rotated 4 ways
 *    [#]     [##]    [#]     [##]
 *    [##]    [#]     [##]    [#]
 * 
 * Count ways to tile 2 x n board. Return answer modulo 10^9 + 7.
 * 
 * CRITICAL INSIGHT:
 * ----------------
 * This is a STATE-BASED DYNAMIC PROGRAMMING problem!
 * 
 * Unlike simple Fibonacci, we need to track the SHAPE of the boundary
 * between what's tiled and what's not.
 * 
 * KEY OBSERVATION:
 * When we tile from left to right, the boundary between filled and unfilled
 * can have different shapes:
 * 
 * STATE 0 (Fully Covered):      STATE 1 (Gap on Top):      STATE 2 (Gap on Bottom):
 *   [####|..]                      [###|...]                   [###|...]
 *   [####|..]                      [####|..]                   [###|...]
 *   ↑ boundary is flat            ↑ top needs 1 more          ↑ bottom needs 1 more
 * 
 * INTERVIEW APPROACH - HOW TO SOLVE THIS:
 * ---------------------------------------
 * 
 * Step 1: UNDERSTAND THE TILES
 * "Let me draw out what tiles we have:
 *  - Domino: 2x1 block (vertical or horizontal)
 *  - Tromino: L-shaped (4 orientations)
 *  
 *  The trominos are the tricky part - they create uneven boundaries!"
 * 
 * Step 2: RECOGNIZE THIS ISN'T SIMPLE FIBONACCI
 * "If we only had dominoes, this would be:
 *  - n=1: 1 way (vertical)
 *  - n=2: 2 ways (two vertical or two horizontal)
 *  - n=3: 3 ways (following Fibonacci)
 *  
 *  But trominos change everything! They create partial fills."
 * 
 * Step 3: IDENTIFY STATES
 * "The key insight: track the state of the rightmost edge:
 *  - State 0: Both cells in column are filled (flat edge)
 *  - State 1: Top cell extends 1 unit right, bottom is flush
 *  - State 2: Bottom cell extends 1 unit right, top is flush
 *  
 *  These states capture all possible boundary shapes."
 * 
 * Step 4: DEFINE TRANSITIONS
 * From each state, what tiles can we place?
 * 
 * From State 0 (flat edge):
 *   - Place vertical domino → State 0
 *   - Place two horizontal dominoes → State 0
 *   - Place tromino (4 orientations) → State 1 or State 2
 * 
 * From State 1 (gap on bottom):
 *   - Fill the gap + use tromino → State 0 or State 2
 * 
 * From State 2 (gap on top):
 *   - Fill the gap + use tromino → State 0 or State 1
 * 
 * Step 5: BUILD DP SOLUTION
 * dp[i][0] = ways to tile up to column i with flat edge
 * dp[i][1] = ways to tile up to column i with gap on top
 * dp[i][2] = ways to tile up to column i with gap on bottom
 */















































class DominoAndTrominoTiling {
    
    private static final int MOD = 1_000_000_007;
    
    /**
     * APPROACH 1: STATE-BASED DYNAMIC PROGRAMMING
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     * 
     * THIS IS THE STANDARD SOLUTION
     * 
     * STATES:
     * dp[i][0] = ways to completely fill 2 x i board
     * dp[i][1] = ways to fill with one cell protruding on top
     * dp[i][2] = ways to fill with one cell protruding on bottom
     * 
     * TRANSITIONS:
     * State 0 → State 0:
     *   - Place vertical domino (takes 1 column)
     *   - Place two horizontal dominoes (takes 2 columns)
     * 
     * State 0 → State 1/2:
     *   - Place tromino in upper-right orientation → State 1
     *   - Place tromino in lower-right orientation → State 2
     * 
     * State 1 → State 0:
     *   - Fill gap with tromino in lower-left orientation
     * 
     * State 1 → State 2:
     *   - Fill gap with horizontal domino, extend with tromino
     * 
     * State 2 → State 0:
     *   - Fill gap with tromino in upper-left orientation
     * 
     * State 2 → State 1:
     *   - Fill gap with horizontal domino, extend with tromino
     */
    public int numTilings(int n) {
        if (n == 1) return 1;
        if (n == 2) return 2;
        
        // dp[i][j] where j is the state (0, 1, or 2)
        long[][] dp = new long[n + 1][3];
        
        // Base cases
        dp[0][0] = 1; // Empty board: 1 way (do nothing)
        dp[1][0] = 1; // 2x1: one vertical domino
        dp[1][1] = 0; // Can't have partial fill with n=1
        dp[1][2] = 0;
        
        dp[2][0] = 2; // 2x2: two ways (VV or HH)
        dp[2][1] = 1; // 2x2 with gap on bottom: one tromino way
        dp[2][2] = 1; // 2x2 with gap on top: one tromino way
        
        // Fill the dp table
        for (int i = 3; i <= n; i++) {
            // State 0: Fully covered
            // Can come from:
            // - State 0 at i-1 + vertical domino
            // - State 0 at i-2 + two horizontal dominoes
            // - State 1 at i-1 + tromino to fill gap
            // - State 2 at i-1 + tromino to fill gap
            dp[i][0] = (dp[i-1][0] + dp[i-2][0] + dp[i-1][1] + dp[i-1][2]) % MOD;
            
            // State 1: Gap on top (bottom protrudes)
            // Can come from:
            // - State 0 at i-2 + tromino
            // - State 2 at i-1 + extend with domino + tromino
            dp[i][1] = (dp[i-2][0] + dp[i-1][2]) % MOD;
            
            // State 2: Gap on bottom (top protrudes)
            // Can come from:
            // - State 0 at i-2 + tromino
            // - State 1 at i-1 + extend with domino + tromino
            dp[i][2] = (dp[i-2][0] + dp[i-1][1]) % MOD;
        }
        
        return (int) dp[n][0];
    }
    
    /**
     * APPROACH 2: SPACE-OPTIMIZED VERSION
     * Time Complexity: O(n)
     * Space Complexity: O(1) - only store last two states
     * 
     * Since we only need dp[i-1] and dp[i-2], we can use variables
     */
    public int numTilingsSpaceOptimized(int n) {
        if (n == 1) return 1;
        if (n == 2) return 2;
        
        // prev2 = dp[i-2], prev1 = dp[i-1], curr = dp[i]
        long prev2_0 = 1, prev2_1 = 0, prev2_2 = 0;
        long prev1_0 = 2, prev1_1 = 1, prev1_2 = 1;
        
        for (int i = 3; i <= n; i++) {
            long curr_0 = (prev1_0 + prev2_0 + prev1_1 + prev1_2) % MOD;
            long curr_1 = (prev2_0 + prev1_2) % MOD;
            long curr_2 = (prev2_0 + prev1_1) % MOD;
            
            // Shift for next iteration
            prev2_0 = prev1_0;
            prev2_1 = prev1_1;
            prev2_2 = prev1_2;
            
            prev1_0 = curr_0;
            prev1_1 = curr_1;
            prev1_2 = curr_2;
        }
        
        return (int) prev1_0;
    }
    
    /**
     * APPROACH 3: MATHEMATICAL PATTERN (ADVANCED)
     * 
     * After working out the recurrence, we can derive:
     * f(n) = 2*f(n-1) + f(n-3)
     * 
     * Where f(n) is the number of ways to tile 2 x n board.
     * 
     * Base cases:
     * f(0) = 1
     * f(1) = 1
     * f(2) = 2
     * 
     * This comes from analyzing the state transitions and simplifying.
     * 
     * PROOF SKETCH:
     * If we track fully-filled states only and account for partial states
     * implicitly, we get this recurrence relation.
     */
    public int numTilingsMath(int n) {
        if (n == 0) return 1;
        if (n == 1) return 1;
        if (n == 2) return 2;
        
        long[] dp = new long[n + 1];
        dp[0] = 1;
        dp[1] = 1;
        dp[2] = 2;
        
        for (int i = 3; i <= n; i++) {
            dp[i] = (2 * dp[i-1] % MOD + dp[i-3]) % MOD;
        }
        
        return (int) dp[n];
    }
    
    /**
     * APPROACH 4: DETAILED STATE MACHINE VISUALIZATION
     * 
     * This approach makes the state transitions crystal clear
     * by explicitly naming each transition type.
     */
    public int numTilingsDetailed(int n) {
        if (n == 1) return 1;
        if (n == 2) return 2;
        
        long[][] dp = new long[n + 1][3];
        dp[0][0] = 1;
        dp[1][0] = 1;
        dp[2][0] = 2;
        dp[2][1] = 1;
        dp[2][2] = 1;
        
        for (int i = 3; i <= n; i++) {
            // To reach fully-covered state at column i:
            long fromPrevFullViaVertical = dp[i-1][0];      // Add vertical domino
            long fromPrev2FullViaHorizontal = dp[i-2][0];   // Add two horizontal dominoes
            long fromPrevTopGap = dp[i-1][1];               // Fill gap with tromino
            long fromPrevBottomGap = dp[i-1][2];            // Fill gap with tromino
            
            dp[i][0] = (fromPrevFullViaVertical + fromPrev2FullViaHorizontal + 
                        fromPrevTopGap + fromPrevBottomGap) % MOD;
            
            // To reach top-gap state at column i:
            long fromPrev2FullViaTromino = dp[i-2][0];      // Place tromino
            long fromPrevBottomGapExtend = dp[i-1][2];      // Extend with domino+tromino
            
            dp[i][1] = (fromPrev2FullViaTromino + fromPrevBottomGapExtend) % MOD;
            
            // To reach bottom-gap state at column i:
            long fromPrev2FullViaTromino2 = dp[i-2][0];     // Place tromino
            long fromPrevTopGapExtend = dp[i-1][1];         // Extend with domino+tromino
            
            dp[i][2] = (fromPrev2FullViaTromino2 + fromPrevTopGapExtend) % MOD;
        }
        
        return (int) dp[n][0];
    }
    
    /**
     * COMMON MISTAKES TO AVOID:
     * -------------------------
     * 
     * 1. TREATING THIS AS SIMPLE FIBONACCI
     *    ❌ f(n) = f(n-1) + f(n-2)
     *    ✓ Need to track partial states due to trominos
     *    
     * 2. FORGETTING TROMINO ROTATIONS
     *    - Trominos can be placed in 4 different orientations
     *    - Each creates different state transitions
     *    
     * 3. NOT TRACKING PARTIAL FILLS
     *    - After placing a tromino, one cell extends beyond
     *    - Must track these "gap" states
     *    
     * 4. WRONG BASE CASES
     *    ❌ dp[1][1] = 1 (can't have partial with n=1)
     *    ✓ dp[1][1] = 0
     *    ✓ dp[2][1] = 1 (one tromino creates this)
     *    
     * 5. MISSING STATE TRANSITIONS
     *    - Must consider ALL ways to reach each state
     *    - State 0 can come from States 0, 1, and 2
     *    
     * 6. FORGETTING MODULO
     *    - Apply modulo at every addition
     *    - Use long to prevent overflow before modulo
     *    
     * 7. INDEXING CONFUSION
     *    - dp[i] means "ways to tile first i columns"
     *    - Be consistent with 0-indexing vs 1-indexing
     */
    
    /**
     * INTERVIEW COMMUNICATION STRATEGY:
     * ---------------------------------
     * 
     * PHASE 1: UNDERSTAND THE PROBLEM (3-4 min)
     * "Let me make sure I understand the tiles:
     *  
     *  Domino (2x1):
     *    [#]     or    [##]
     *    [#]
     *  
     *  Tromino (L-shape, 4 rotations):
     *    [#]     [##]    [#]     [##]
     *    [##]    [#]     [##]    [#]
     *  
     *  For n=1: Only one vertical domino fits → 1 way
     *  For n=2: Two vertical OR two horizontal → 2 ways
     *  For n=3: This gets interesting with trominos..."
     * 
     * PHASE 2: RECOGNIZE THE PATTERN (4-5 min)
     * "Initially, this looks like Fibonacci (placing dominoes).
     *  But trominos create partial fills!
     *  
     *  The key insight: When we tile left-to-right, the boundary
     *  between filled and unfilled can have different shapes:
     *  
     *  State 0: Fully covered (flat boundary)
     *    [####|...]
     *    [####|...]
     *  
     *  State 1: Bottom cell protrudes (gap on top)
     *    [###|...]
     *    [####|..]
     *  
     *  State 2: Top cell protrudes (gap on bottom)
     *    [####|..]
     *    [###|...]
     *  
     *  We need to track these states!"
     * 
     * PHASE 3: EXPLAIN THE APPROACH (3 min)
     * "I'll use dynamic programming with state tracking:
     *  
     *  dp[i][0] = ways to fully tile first i columns
     *  dp[i][1] = ways to tile with gap on top at column i
     *  dp[i][2] = ways to tile with gap on bottom at column i
     *  
     *  Transitions:
     *  - State 0 can come from placing dominoes or filling gaps
     *  - States 1 and 2 come from placing trominos
     *  
     *  Time: O(n), Space: O(n) [can optimize to O(1)]"
     * 
     * PHASE 4: CODE (15-18 min)
     * - Set up base cases carefully
     * - Implement state transitions
     * - Apply modulo throughout
     * 
     * PHASE 5: TEST (4-5 min)
     * Walk through n=3:
     * - Calculate dp[3][0], dp[3][1], dp[3][2]
     * - Verify answer is 5
     */
    
    /**
     * DETAILED WALKTHROUGH: n = 3
     * ---------------------------
     * 
     * Base cases:
     * dp[0][0] = 1
     * dp[1][0] = 1, dp[1][1] = 0, dp[1][2] = 0
     * dp[2][0] = 2, dp[2][1] = 1, dp[2][2] = 1
     * 
     * For i = 3:
     * 
     * dp[3][0] (fully covered):
     *   = dp[2][0] + dp[1][0] + dp[2][1] + dp[2][2]
     *   = 2 + 1 + 1 + 1
     *   = 5
     * 
     * dp[3][1] (gap on top):
     *   = dp[1][0] + dp[2][2]
     *   = 1 + 1
     *   = 2
     * 
     * dp[3][2] (gap on bottom):
     *   = dp[1][0] + dp[2][1]
     *   = 1 + 1
     *   = 2
     * 
     * Answer: dp[3][0] = 5 ✓
     * 
     * The 5 ways for n=3:
     * 1. [V][V][V]         - Three vertical dominoes
     * 2. [V][HH]           - Vertical + two horizontal
     * 3. [HH][V]           - Two horizontal + vertical
     * 4. [Tromino1][Dom]   - Tromino + fill
     * 5. [Tromino2][Dom]   - Tromino + fill (different orientation)
     */
    
    /**
     * VISUAL EXPLANATION OF STATES:
     * -----------------------------
     * 
     * STATE 0 → STATE 0 (via vertical domino):
     *   [####][#]...        Add vertical domino
     *   [####][#]...
     * 
     * STATE 0 → STATE 0 (via two horizontal dominoes):
     *   [####][##]...       Add two horizontal
     *   [####][##]...
     * 
     * STATE 0 → STATE 1 (via tromino):
     *   [####][#]...        Place tromino
     *   [####][##]..        Bottom protrudes
     * 
     * STATE 0 → STATE 2 (via tromino):
     *   [####][##]..        Place tromino
     *   [####][#]...        Top protrudes
     * 
     * STATE 1 → STATE 0 (fill gap):
     *   [###.][##]..        Fill gap with tromino
     *   [####][#]...
     * 
     * STATE 1 → STATE 2 (extend):
     *   [###.][##]..        Fill + extend
     *   [####][##]..
     */
    
    /**
     * FOLLOW-UP QUESTIONS:
     * --------------------
     * 
     * Q1: Can you optimize space to O(1)?
     * A: Yes! We only need the last two columns' states.
     *    Use 6 variables: prev2[0,1,2] and prev1[0,1,2]
     * 
     * Q2: What if the board is 3 x n instead of 2 x n?
     * A: Much more complex! Need to track more states.
     *    Number of states grows exponentially with board height.
     * 
     * Q3: What if we had different tile shapes?
     * A: Would need to:
     *    - Identify all possible boundary states
     *    - Define transitions for each tile placement
     *    - May need more than 3 states
     * 
     * Q4: How did you derive the mathematical recurrence f(n) = 2*f(n-1) + f(n-3)?
     * A: By analyzing the state transitions and collapsing them:
     *    - States 1 and 2 are symmetric
     *    - Can eliminate intermediate states algebraically
     *    - Results in simpler recurrence
     * 
     * Q5: Can we use matrix exponentiation for very large n?
     * A: Yes! The recurrence can be expressed as matrix multiplication.
     *    Would give O(log n) time with matrix exponentiation.
     */
    
    /**
     * WHY STATE TRACKING IS NECESSARY:
     * --------------------------------
     * 
     * WITHOUT TROMINOS (only dominoes):
     * - Simple Fibonacci: f(n) = f(n-1) + f(n-2)
     * - n=1: 1 way (V)
     * - n=2: 2 ways (VV or HH)
     * - n=3: 3 ways (VVV, VHH, HHV)
     * 
     * WITH TROMINOS:
     * - n=3 should have 5 ways, not 3!
     * - Trominos create partial fills that dominoes can't capture
     * - Need to track these intermediate states
     * 
     * Example: After placing tromino at position 0-1:
     *   [#][#]....
     *   [##]....
     * The boundary is uneven - must track this!
     */
    
    /**
     * COMPARISON TO SIMILAR PROBLEMS:
     * -------------------------------
     * 
     * 1. FIBONACCI/CLIMBING STAIRS:
     *    - Simple state: just count ways
     *    - This problem: track boundary shape
     * 
     * 2. TILE RECTANGLE:
     *    - If only 1xn tiles, just Fibonacci
     *    - Different tile shapes require state tracking
     * 
     * 3. PAINT FENCE:
     *    - Track color of previous fence post
     *    - Similar idea of state-dependent transitions
     * 
     * 4. HOUSE ROBBER:
     *    - Track whether previous house robbed
     *    - Binary state vs our 3-state system
     */
    
    // ==================== TEST CASES ====================
    
    public static void main(String[] args) {
        DominoAndTrominoTiling solution = new DominoAndTrominoTiling();
        
        // Test Case 1: Small case
        System.out.println("Test 1: n = 1");
        System.out.println("Expected: 1");
        System.out.println("Result: " + solution.numTilings(1));
        System.out.println();
        
        // Test Case 2: Small case
        System.out.println("Test 2: n = 2");
        System.out.println("Expected: 2");
        System.out.println("Result: " + solution.numTilings(2));
        System.out.println();
        
        // Test Case 3: Example case
        System.out.println("Test 3: n = 3");
        System.out.println("Expected: 5");
        System.out.println("State-based: " + solution.numTilings(3));
        System.out.println("Math formula: " + solution.numTilingsMath(3));
        System.out.println("Space optimized: " + solution.numTilingsSpaceOptimized(3));
        System.out.println();
        
        // Test Case 4: Larger case
        System.out.println("Test 4: n = 4");
        System.out.println("Expected: 11");
        System.out.println("Result: " + solution.numTilings(4));
        System.out.println();
        
        // Test Case 5: Even larger
        System.out.println("Test 5: n = 5");
        System.out.println("Result: " + solution.numTilings(5));
        System.out.println();
        
        // Test Case 6: Test modulo for large n
        System.out.println("Test 6: n = 30");
        System.out.println("Result: " + solution.numTilings(30));
        System.out.println("(Testing modulo arithmetic)");
        System.out.println();
        
        // Test Case 7: Very large n
        System.out.println("Test 7: n = 1000");
        long start = System.currentTimeMillis();
        int result = solution.numTilings(1000);
        long time = System.currentTimeMillis() - start;
        System.out.println("Result: " + result);
        System.out.println("Time: " + time + "ms");
        System.out.println();
        
        // Detailed trace for n=3
        System.out.println("=== DETAILED TRACE FOR n=3 ===");
        traceStates(3);
        
        // Compare all approaches
        System.out.println("\n=== COMPARING APPROACHES ===");
        int n = 10;
        System.out.println("n = " + n);
        System.out.println("State-based: " + solution.numTilings(n));
        System.out.println("Math formula: " + solution.numTilingsMath(n));
        System.out.println("Space optimized: " + solution.numTilingsSpaceOptimized(n));
        System.out.println("Detailed: " + solution.numTilingsDetailed(n));
    }
    
    /**
     * Helper method to trace state transitions
     */
    private static void traceStates(int n) {
        if (n < 1) return;
        
        long[][] dp = new long[n + 1][3];
        dp[0][0] = 1;
        
        System.out.println("Base: dp[0][0] = 1");
        
        if (n >= 1) {
            dp[1][0] = 1;
            System.out.println("Base: dp[1] = [1, 0, 0]");
        }
        
        if (n >= 2) {
            dp[2][0] = 2;
            dp[2][1] = 1;
            dp[2][2] = 1;
            System.out.println("Base: dp[2] = [2, 1, 1]");
        }
        
        for (int i = 3; i <= n; i++) {
            dp[i][0] = (dp[i-1][0] + dp[i-2][0] + dp[i-1][1] + dp[i-1][2]) % MOD;
            dp[i][1] = (dp[i-2][0] + dp[i-1][2]) % MOD;
            dp[i][2] = (dp[i-2][0] + dp[i-1][1]) % MOD;
            
            System.out.println("\nCalculating dp[" + i + "]:");
            System.out.println("  State 0: " + dp[i-1][0] + " + " + dp[i-2][0] + 
                             " + " + dp[i-1][1] + " + " + dp[i-1][2] + " = " + dp[i][0]);
            System.out.println("  State 1: " + dp[i-2][0] + " + " + dp[i-1][2] + " = " + dp[i][1]);
            System.out.println("  State 2: " + dp[i-2][0] + " + " + dp[i-1][1] + " = " + dp[i][2]);
        }
        
        System.out.println("\nFinal answer: dp[" + n + "][0] = " + dp[n][0]);
    }
}

/**
 * FINAL INTERVIEW CHECKLIST:
 * --------------------------
 * ✓ Understand both tile types (domino and tromino)
 * ✓ Recognize need for state tracking (not simple Fibonacci)
 * ✓ Define three states (fully covered, gap on top, gap on bottom)
 * ✓ Identify all state transitions
 * ✓ Set correct base cases
 * ✓ Apply modulo at every addition
 * ✓ Test with small examples (n=1,2,3)
 * ✓ Discuss space optimization
 * 
 * TIME TO SOLVE: 30-35 minutes
 * - 4 min: Understanding tiles and problem
 * - 5 min: Recognizing need for states
 * - 3 min: Defining states and transitions
 * - 3 min: Explaining approach
 * - 15 min: Coding with careful state tracking
 * - 5 min: Testing and verification
 * 
 * DIFFICULTY: Medium-Hard
 * (Medium if you know state DP, Hard if trying Fibonacci first)
 * 
 * KEY TAKEAWAYS:
 * 1. Trominos create uneven boundaries - MUST track states
 * 2. Three states: fully covered, gap on top, gap on bottom
 * 3. State 0 is what we care about (fully tiled board)
 * 4. Can optimize space to O(1) using rolling variables
 * 5. Alternative: mathematical recurrence f(n) = 2*f(n-1) + f(n-3)
 * 
 * MOST IMPORTANT INSIGHT:
 * This is NOT simple Fibonacci because trominos create partial fills
 * that span column boundaries. State tracking is essential!
 */
