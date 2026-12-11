import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Uncrossed Lines (LeetCode 1035)
 * You are given two integer arrays `nums1` and `nums2`. We write the integers of
 * `nums1` and `nums2` (in the exact order they are given) on two separate
 * horizontal lines.
 * 
 * We may draw connecting lines—straight segments connecting `nums1[i]` and
 * `nums2[j]`—such that:
 *   1. `nums1[i] == nums2[j]`, AND
 *   2. The line we draw does not intersect any other connecting line (not even
 *      at the endpoints, meaning each element can belong to at most one line).
 * 
 * Return the maximum number of uncrossed connecting lines we can draw.
 * 
 * Constraints:
 * 1 <= nums1.length, nums2.length <= 500
 * 1 <= nums1[i], nums2[j] <= 2000
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, recognizing problem isomorphism within the first
 * 30 seconds is the primary signal being evaluated.
 * 
 * Q: "What does the geometric 'no-crossing lines' constraint mean algebraically?"
 * A: CRITICAL SENIOR INSIGHT — EXACT ISOMORPHISM TO LONGEST COMMON SUBSEQUENCE (LCS):
 *    Suppose we draw two connecting lines: `(i1, j1)` and `(i2, j2)` where `i1 < i2`.
 *    - If `j1 < j2`, the two segments move monotonically forward on both rows
 *      and NEVER intersect.
 *    - If `j1 >= j2`, the two segments either cross in the middle (`j1 > j2`) or
 *      share an endpoint (`j1 == j2`), both of which are forbidden.
 *    Therefore, a set of non-intersecting lines corresponds 1-to-1 with a strictly
 *    increasing sequence of matching index pairs `(i_1 < i_2 < ... < i_k)` and
 *    `(j_1 < j_2 < ... < j_k)` where `nums1[i_r] == nums2[j_r]`.
 *    That is literally the exact definition of **Longest Common Subsequence (LCS)**!
 * 
 * Q: "Can a Greedy approach (matching each element of `nums1` to its earliest
 *     available match in `nums2`) solve this in O(M + N)?"
 * A: No. Consider `nums1 = [1, 4, 2]` and `nums2 = [1, 2, 4]`.
 *    If `4` matches early, it blocks `2` (or vice versa), so choosing which
 *    element to skip requires evaluating both branches via Dynamic Programming.
 * 
 * Q: "How can we minimize memory usage in Bottom-Up DP?"
 * A: Row `i` in the 2D LCS table depends strictly on row `i - 1`. By always
 *    allocating our 1D rolling array along the SHORTER of the two input arrays,
 *    we reduce auxiliary memory from O(M * N) down to O(min(M, N)).
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `dp[i][j]` as the maximum number of uncrossed connecting lines we
 * can draw between the prefix `nums1[0 ... i - 1]` and the prefix `nums2[0 ... j - 1]`.
 * 
 * - BASE CASES:
 *   `dp[0][j] = 0` and `dp[i][0] = 0` (when either prefix is empty, 0 lines can
 *   be drawn).
 * 
 * - RECURRENCE (for `i >= 1, j >= 1`):
 *   - Case 1 (`nums1[i - 1] == nums2[j - 1]`):
 *     We can connect `nums1[i - 1]` and `nums2[j - 1]` without crossing any line
 *     drawn strictly before `(i - 1, j - 1)`. This adds `1` line to the optimal
 *     diagonal subproblem:
 *       `dp[i][j] = 1 + dp[i - 1][j - 1]`
 *   - Case 2 (`nums1[i - 1] != nums2[j - 1]`):
 *     These two elements cannot be connected. We take the better result from
 *     either ignoring `nums1[i - 1]` OR ignoring `nums2[j - 1]`:
 *       `dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1])`"
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D Tabulation)
 * ----------------------------------------------------------------------------
 * Example: nums1 = [2, 5, 1, 2, 5]
 *          nums2 = [10, 5, 2, 1, 5, 2]
 * 
 *            ""   10    5    2    1    5    2
 *      +-------------------------------------
 *   "" |      0    0    0    0    0    0    0
 *    2 |      0    0    0    1    1    1    1
 *    5 |      0    0    1    1    1    2    2
 *    1 |      0    0    1    1    2    2    2
 *    2 |      0    0    1    2    2    2    3
 *    5 |      0    0    1    2    2    3    3
 * 
 * One optimal set of 3 uncrossed lines:
 *   - `nums1[1] = 5`  <-->  `nums2[1] = 5`
 *   - `nums1[2] = 1`  <-->  `nums2[3] = 1`
 *   - `nums1[3] = 2`  <-->  `nums2[5] = 2`  (or `nums1[4] = 5` <--> `nums2[4] = 5`)
 * 
 * Final Answer: 3.
 */
public class UncrossedLines {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Starting at `(index1, index2)`, compare `firstArray[index1]` and
     * `secondArray[index2]`:
     *   - If they match, draw 1 connecting line and advance both indices.
     *   - If they differ, branch into two recursive subproblems (skip `index1`
     *     vs. skip `index2`) and return the larger line count.
     * 
     * TIME COMPLEXITY REASONING: O(2^(M + N))
     * - Let `M = firstArray.length` and `N = secondArray.length`.
     * - Each recursive call increments either `index1`, `index2`, or both by 1,
     *   bounding the maximum recursion tree depth to `M + N`.
     * - Whenever elements mismatch, the call branches into 2 recursive sub-calls,
     *   generating up to O(2^(M + N)) nodes in the worst case (when `firstArray`
     *   and `secondArray` share zero matching values), with O(1) work per node.
     * 
     * SPACE COMPLEXITY REASONING: O(M + N)
     * - No auxiliary heap data structures are allocated.
     * - The recursion call stack reaches a maximum depth of `M + N` frames
     *   (advancing one index per frame until an array ends) -> O(M + N) stack space.
     */
    public int maxUncrossedLinesRecursive(int[] firstArray, int[] secondArray) {
        if (firstArray == null || secondArray == null || firstArray.length == 0 || secondArray.length == 0) {
            return 0;
        }

        return solveRecursive(firstArray, secondArray, 0, 0);
    }

    /**
     * Recursive helper returning the maximum uncrossed lines obtainable from
     * `firstArray[index1 ... end]` and `secondArray[index2 ... end]`.
     */
    private int solveRecursive(int[] firstArray, int[] secondArray, int index1, int index2) {
        // BASE CASE: If either array has no elements left to pair, zero lines can be drawn
        boolean isFirstExhausted = (index1 == firstArray.length);
        boolean isSecondExhausted = (index2 == secondArray.length);
        if (isFirstExhausted || isSecondExhausted) {
            return 0;
        }

        int valueFromFirst = firstArray[index1];
        int valueFromSecond = secondArray[index2];

        // CASE 1 (Match): Draw 1 line connecting `index1` and `index2`, then advance both
        if (valueFromFirst == valueFromSecond) {
            int remainingLinesAfterMatch = solveRecursive(firstArray, secondArray, index1 + 1, index2 + 1);
            return 1 + remainingLinesAfterMatch;
        }

        // CASE 2 (Mismatch): Branch into skipping `firstArray[index1]` vs. skipping `secondArray[index2]`
        int linesIfSkipFirst = solveRecursive(firstArray, secondArray, index1 + 1, index2);
        int linesIfSkipSecond = solveRecursive(firstArray, secondArray, index1, index2 + 1);

        return Math.max(linesIfSkipFirst, linesIfSkipSecond);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different skip sequences frequently converge on the exact same suffix
     * pair `(index1, index2)`. Caching the result of every `(index1, index2)`
     * state in a 2D `memoTable` ensures each subproblem is solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - There are `M * N` unique `(index1, index2)` states in `memoTable`.
     * - Thanks to memoization, the recursive body runs once per state and returns
     *   in O(1) time on all subsequent visits.
     * - Each state executes O(1) work (at most two recursive lookups, one comparison,
     *   and one `Math.max`) -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `memoTable` allocates an `M x N` primitive integer matrix -> O(M * N) heap space.
     * - The recursion call stack reaches a maximum depth of `M + N` frames -> O(M + N)
     *   stack space, which is dominated by O(M * N).
     */
    public int maxUncrossedLinesMemo(int[] firstArray, int[] secondArray) {
        if (firstArray == null || secondArray == null || firstArray.length == 0 || secondArray.length == 0) {
            return 0;
        }

        int length1 = firstArray.length;
        int length2 = secondArray.length;

        // memoTable[i][j] caches the max uncrossed lines for `firstArray[i..]` and `secondArray[j..]`
        int[][] memoTable = new int[length1][length2];

        // Fill with -1 as the unvisited sentinel because 0 is a valid line count
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, -1);
        }

        return solveMemo(firstArray, secondArray, 0, 0, memoTable);
    }

    /**
     * Top-down memoized helper returning the maximum uncrossed lines for
     * `firstArray[index1 ... end]` and `secondArray[index2 ... end]`.
     */
    private int solveMemo(
        int[] firstArray,
        int[] secondArray,
        int index1,
        int index2,
        int[][] memoTable
    ) {
        if (index1 == firstArray.length || index2 == secondArray.length) {
            return 0;
        }

        // Cache Hit: Return the precomputed result in O(1) time
        if (memoTable[index1][index2] != -1) {
            return memoTable[index1][index2];
        }

        int valueFromFirst = firstArray[index1];
        int valueFromSecond = secondArray[index2];
        int computedMaxLines;

        if (valueFromFirst == valueFromSecond) {
            // Matching elements: connect them (+1) and advance both pointers
            int remainingLinesAfterMatch = solveMemo(firstArray, secondArray, index1 + 1, index2 + 1, memoTable);
            computedMaxLines = 1 + remainingLinesAfterMatch;
        } else {
            // Mismatching elements: pick the better of skipping from `firstArray` or `secondArray`
            int linesIfSkipFirst = solveMemo(firstArray, secondArray, index1 + 1, index2, memoTable);
            int linesIfSkipSecond = solveMemo(firstArray, secondArray, index1, index2 + 1, memoTable);
            computedMaxLines = Math.max(linesIfSkipFirst, linesIfSkipSecond);
        }

        // Store the result in `memoTable` before returning
        memoTable[index1][index2] = computedMaxLines;
        return computedMaxLines;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Build an `(M + 1) x (N + 1)` DP table iteratively from prefix length 0
     * up to `(M, N)`, completely eliminating recursion stack overhead.
     * 
     * `dp[prefixLen1][prefixLen2]` represents the maximum uncrossed lines between
     * `firstArray[0 ... prefixLen1 - 1]` and `secondArray[0 ... prefixLen2 - 1]`.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - The nested loops execute `M * N` iterations (`prefixLen1` from `1` to `M`,
     *   `prefixLen2` from `1` to `N`).
     * - Inside the inner loop, every operation (array lookup, equality check,
     *   `Math.max`, and assignment) runs in O(1) time -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `dp` allocates a 2D primitive integer array of size `(M + 1) * (N + 1)`
     *   (~1 MB for M = 500, N = 500) -> O(M * N) heap space.
     * - Recursion stack space is O(1).
     */
    public int maxUncrossedLinesTabulation2D(int[] firstArray, int[] secondArray) {
        if (firstArray == null || secondArray == null || firstArray.length == 0 || secondArray.length == 0) {
            return 0;
        }

        int length1 = firstArray.length;
        int length2 = secondArray.length;

        // dp[i][j] = max uncrossed lines between firstArray[0..i-1] and secondArray[0..j-1].
        // Row 0 and Column 0 remain 0 by default in Java (empty prefix base cases).
        int[][] dp = new int[length1 + 1][length2 + 1];

        for (int prefixLen1 = 1; prefixLen1 <= length1; prefixLen1++) {
            int valueFromFirst = firstArray[prefixLen1 - 1];

            for (int prefixLen2 = 1; prefixLen2 <= length2; prefixLen2++) {
                int valueFromSecond = secondArray[prefixLen2 - 1];

                if (valueFromFirst == valueFromSecond) {
                    // Connect matching pair and add 1 to the top-left diagonal subproblem
                    int previousDiagonalLines = dp[prefixLen1 - 1][prefixLen2 - 1];
                    dp[prefixLen1][prefixLen2] = 1 + previousDiagonalLines;
                } else {
                    // Take the better result from excluding either the current `firstArray`
                    // element (cell above) or the current `secondArray` element (cell to left)
                    int linesWithoutFirstElem = dp[prefixLen1 - 1][prefixLen2];
                    int linesWithoutSecondElem = dp[prefixLen1][prefixLen2 - 1];

                    dp[prefixLen1][prefixLen2] = Math.max(linesWithoutFirstElem, linesWithoutSecondElem);
                }
            }
        }

        return dp[length1][length2];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 1D Rolling Array DP (L4/L5 Interview Target)
     * ========================================================================
     * Idea: In 2D Tabulation, computing row `prefixLen1` ONLY reads values from:
     *   - `dp[prefixLen1 - 1][prefixLen2 - 1]` (top-left diagonal cell)
     *   - `dp[prefixLen1 - 1][prefixLen2]`     (cell directly above)
     *   - `dp[prefixLen1][prefixLen2 - 1]`     (cell directly to the left)
     * 
     * We collapse the `(M + 1) x (N + 1)` grid into a SINGLE 1D rolling array
     * `rollingRow` of length `min(M, N) + 1`, using a scalar variable
     * `prevDiagonalLines` to preserve the top-left diagonal value before
     * overwriting `rollingRow[col]`!
     * 
     * Always assigning the shorter array to `colArray` guarantees O(min(M, N))
     * memory even if one array has 500 elements and the other has 5.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - Outer loop runs `max(M, N)` times; inner loop runs `min(M, N)` times,
     *   executing O(1) operations per cell -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(min(M, N))
     * - `rollingRow` allocates a single 1D primitive `int[]` array of size
     *   `min(M, N) + 1` (~2 KB for N = 500 — a 500x memory reduction over 2D DP).
     */
    public int maxUncrossedLinesSpaceOptimized(int[] firstArray, int[] secondArray) {
        if (firstArray == null || secondArray == null || firstArray.length == 0 || secondArray.length == 0) {
            return 0;
        }

        // Ensure `colArray` is always the SHORTER array to bound memory at O(min(M, N))
        int[] rowArray = (firstArray.length >= secondArray.length) ? firstArray : secondArray;
        int[] colArray = (firstArray.length >= secondArray.length) ? secondArray : firstArray;

        int numRows = rowArray.length;
        int numCols = colArray.length;

        // rollingRow[col] stores the max uncrossed lines for the current prefix of `rowArray`
        // paired with `colArray[0 ... col - 1]`
        int[] rollingRow = new int[numCols + 1];

        for (int row = 1; row <= numRows; row++) {
            int currentRowValue = rowArray[row - 1];

            // At the start of each row (col = 0), the top-left diagonal `dp[row - 1][0]` is 0
            int prevDiagonalLines = 0;

            for (int col = 1; col <= numCols; col++) {
                int currentColValue = colArray[col - 1];

                // Save `rollingRow[col]` BEFORE overwriting it; right now it represents
                // `dp[row - 1][col]` (above), and for `col + 1` it becomes `prevDiagonalLines`!
                int linesFromAbove = rollingRow[col];

                if (currentRowValue == currentColValue) {
                    // Values match: connect them (+1) using the saved top-left diagonal state
                    rollingRow[col] = 1 + prevDiagonalLines;
                } else {
                    // Values mismatch: take the better of skipping `currentRowValue` (above)
                    // vs. skipping `currentColValue` (left, already updated at `rollingRow[col - 1]`)
                    int linesFromLeft = rollingRow[col - 1];
                    rollingRow[col] = Math.max(linesFromAbove, linesFromLeft);
                }

                // Advance `prevDiagonalLines` to the old value of `rollingRow[col]` for `col + 1`
                prevDiagonalLines = linesFromAbove;
            }
        }

        return rollingRow[numCols];
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new UncrossedLines();

        record TestCase(int[] nums1, int[] nums2, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[]{1, 4, 2}, new int[]{1, 2, 4}, 2),                     // Example 1
            new TestCase(new int[]{2, 5, 1, 2, 5}, new int[]{10, 5, 2, 1, 5, 2}, 3),     // Example 2
            new TestCase(new int[]{1, 3, 7, 1, 7, 5}, new int[]{1, 9, 2, 5, 1}, 2),      // Example 3
            new TestCase(new int[]{1, 2, 3}, new int[]{4, 5, 6}, 0),                     // Disjoint arrays -> 0 lines
            new TestCase(new int[]{7, 7, 7}, new int[]{7, 7, 7, 7}, 3),                  // Repeated identical elements
            new TestCase(new int[]{5}, new int[]{5}, 1)                                  // Single-element match
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("nums1    : " + Arrays.toString(tc.nums1));
            System.out.println("nums2    : " + Arrays.toString(tc.nums2));
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential O(2^(M+N)) blowup on larger inputs
            if (tc.nums1.length + tc.nums2.length <= 16) {
                System.out.println("Recursive (Brute)  : " + solver.maxUncrossedLinesRecursive(tc.nums1, tc.nums2));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^(M+N)) for M+N > 16)");
            }

            System.out.println("Memoization        : " + solver.maxUncrossedLinesMemo(tc.nums1, tc.nums2));
            System.out.println("Tabulation 2D      : " + solver.maxUncrossedLinesTabulation2D(tc.nums1, tc.nums2));
            System.out.println("Space Optimized 1D : " + solver.maxUncrossedLinesSpaceOptimized(tc.nums1, tc.nums2));
            System.out.println();
        }
    }
}




















































import java.util.Arrays;

class UncrossedLines {

    /*
     * LeetCode 1035: Uncrossed Lines
     *
     * KEY INSIGHT:
     *
     * Maximum number of uncrossed lines equals the length
     * of the Longest Common Subsequence (LCS).
     *
     * Why?
     *
     * Every line connects equal values from the two arrays.
     * If connecting lines do not cross, their endpoints must
     * preserve relative order in both arrays.
     *
     * Therefore, selected values must form a common subsequence.
     *
     * Approaches:
     * 1. Pure recursion
     * 2. Top-down memoization
     * 3. Bottom-up tabulation
     * 4. Bottom-up space optimization using two rows
     * 5. Bottom-up space optimization using one row
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    /*
     * STATE:
     *
     * solve(i, j) = maximum number of uncrossed lines possible
     * using nums1[0..i-1] and nums2[0..j-1].
     *
     * We use prefix lengths i and j instead of array indices.
     *
     * This makes the base cases simple:
     *
     * If i == 0 or j == 0, one array prefix is empty.
     * Therefore, no common elements can be matched.
     *
     * BASE CASE:
     *
     *     solve(0, j) = 0
     *     solve(i, 0) = 0
     *
     * TRANSITION:
     *
     * If the last elements of both prefixes match:
     *
     *     nums1[i - 1] == nums2[j - 1]
     *
     * We can connect them and add one line to the best answer
     * using the remaining prefixes:
     *
     *     solve(i, j) = 1 + solve(i - 1, j - 1)
     *
     * Otherwise, we cannot connect these two elements together.
     *
     * We can:
     *
     * 1. Ignore the last element of nums1.
     * 2. Ignore the last element of nums2.
     *
     *     solve(i, j) = max(
     *         solve(i - 1, j),
     *         solve(i, j - 1)
     *     )
     *
     * Time Complexity:
     * Exponential in the worst case.
     *
     * Space Complexity:
     * O(n + m) recursion stack.
     */

    public int maxUncrossedLinesRecursion(int[] nums1, int[] nums2) {

        return solveRecursion(nums1, nums2, nums1.length, nums2.length);
    }

    private int solveRecursion(
            int[] nums1,
            int[] nums2,
            int i,
            int j) {

        // If either prefix is empty, no match is possible.
        if (i == 0 || j == 0) {
            return 0;
        }

        // The last elements of the current prefixes match.
        if (nums1[i - 1] == nums2[j - 1]) {

            /*
             * Connect these two elements.
             *
             * Since their values match, we add one line.
             * Then solve the remaining prefixes.
             */
            return 1 + solveRecursion(
                    nums1,
                    nums2,
                    i - 1,
                    j - 1
            );
        }

        /*
         * The last elements do not match.
         *
         * Option 1:
         * Ignore nums1[i - 1].
         *
         * Option 2:
         * Ignore nums2[j - 1].
         *
         * Choose the option that produces more lines.
         */
        int skipNums1 = solveRecursion(
                nums1,
                nums2,
                i - 1,
                j
        );

        int skipNums2 = solveRecursion(
                nums1,
                nums2,
                i,
                j - 1
        );

        return Math.max(skipNums1, skipNums2);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================

    /*
     * The recursive solution repeatedly calculates the same
     * prefix states.
     *
     * For example, solve(i - 1, j) and solve(i, j - 1) may both
     * eventually call solve(i - 1, j - 1).
     *
     * We cache the result of each state.
     *
     * STATE:
     *
     * memo[i][j] = LCS length for prefixes of lengths i and j.
     *
     * Since the answer can be 0, we use -1 to indicate
     * an uncomputed state.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(n * m) memo + O(n + m) recursion stack.
     */

    public int maxUncrossedLinesMemoization(
            int[] nums1,
            int[] nums2) {

        int n = nums1.length;
        int m = nums2.length;

        int[][] memo = new int[n + 1][m + 1];

        // -1 means the state has not been computed yet.
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemo(nums1, nums2, n, m, memo);
    }

    private int solveMemo(
            int[] nums1,
            int[] nums2,
            int i,
            int j,
            int[][] memo) {

        // Empty prefix: no matches.
        if (i == 0 || j == 0) {
            return 0;
        }

        // Return cached result if already computed.
        if (memo[i][j] != -1) {
            return memo[i][j];
        }

        if (nums1[i - 1] == nums2[j - 1]) {

            memo[i][j] = 1 + solveMemo(
                    nums1,
                    nums2,
                    i - 1,
                    j - 1,
                    memo
            );

        } else {

            int skipNums1 = solveMemo(
                    nums1,
                    nums2,
                    i - 1,
                    j,
                    memo
            );

            int skipNums2 = solveMemo(
                    nums1,
                    nums2,
                    i,
                    j - 1,
                    memo
            );

            memo[i][j] = Math.max(skipNums1, skipNums2);
        }

        return memo[i][j];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP TABULATION
    // ============================================================

    /*
     * Convert the recursive state into an iterative DP table.
     *
     * STATE:
     *
     * dp[i][j] = LCS length using the first i elements of nums1
     * and the first j elements of nums2.
     *
     * BASE CASE:
     *
     * dp[0][j] = 0
     * dp[i][0] = 0
     *
     * Java initializes int arrays with 0, so no explicit
     * initialization is required.
     *
     * ITERATION DIRECTION:
     *
     * i goes from 1 to n.
     * j goes from 1 to m.
     *
     * Each state depends on:
     *
     * - dp[i - 1][j - 1]
     * - dp[i - 1][j]
     * - dp[i][j - 1]
     *
     * These states are already calculated when we move
     * from top to bottom and left to right.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(n * m)
     */

    public int maxUncrossedLinesTabulation(
            int[] nums1,
            int[] nums2) {

        int n = nums1.length;
        int m = nums2.length;

        int[][] dp = new int[n + 1][m + 1];

        // Prefix lengths start from 1.
        for (int i = 1; i <= n; i++) {

            for (int j = 1; j <= m; j++) {

                // Current elements match.
                if (nums1[i - 1] == nums2[j - 1]) {

                    /*
                     * Connect these two elements.
                     *
                     * Add one line to the best result using
                     * the prefixes before these elements.
                     */
                    dp[i][j] = 1 + dp[i - 1][j - 1];

                } else {

                    /*
                     * Current elements do not match.
                     *
                     * Option 1: Exclude nums1[i - 1].
                     * Option 2: Exclude nums2[j - 1].
                     *
                     * Choose the better result.
                     */
                    dp[i][j] = Math.max(
                            dp[i - 1][j],
                            dp[i][j - 1]
                    );
                }
            }
        }

        // Full prefixes of both arrays.
        return dp[n][m];
    }


    // ============================================================
    // APPROACH 4: SPACE OPTIMIZATION USING TWO ROWS
    // ============================================================

    /*
     * Notice that dp[i][j] depends only on:
     *
     * - Previous row: dp[i - 1][j - 1], dp[i - 1][j]
     * - Current row previous column: dp[i][j - 1]
     *
     * Therefore, we do not need to store the entire DP table.
     *
     * We only need:
     *
     * previousRow[] = results for prefix length i - 1
     * currentRow[]  = results for prefix length i
     *
     * After calculating the current row:
     *
     * previousRow = currentRow
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(m)
     */

    public int maxUncrossedLinesTwoRows(
            int[] nums1,
            int[] nums2) {

        int n = nums1.length;
        int m = nums2.length;

        int[] previousRow = new int[m + 1];
        int[] currentRow = new int[m + 1];

        for (int i = 1; i <= n; i++) {

            for (int j = 1; j <= m; j++) {

                if (nums1[i - 1] == nums2[j - 1]) {

                    currentRow[j] =
                            1 + previousRow[j - 1];

                } else {

                    currentRow[j] = Math.max(
                            previousRow[j],
                            currentRow[j - 1]
                    );
                }
            }

            /*
             * The current row becomes the previous row
             * for the next iteration.
             *
             * Swap references instead of copying array values.
             */
            int[] temp = previousRow;
            previousRow = currentRow;
            currentRow = temp;

            /*
             * Important:
             *
             * currentRow is now the old previousRow.
             * It must be cleared before the next iteration.
             *
             * Column 0 is already 0 by definition.
             */
            Arrays.fill(currentRow, 0);
        }

        return previousRow[m];
    }


    // ============================================================
    // APPROACH 5: SPACE OPTIMIZATION USING ONE ROW
    // ============================================================

    /*
     * We can optimize the two-row DP even further.
     *
     * We use a single array:
     *
     * dp[j] = LCS length for the current nums1 prefix
     *         and nums2 prefix of length j.
     *
     * The challenge is that each transition requires values
     * from the previous row and the current row.
     *
     * Before updating dp[j]:
     *
     * dp[j]       = previous row, same column
     * dp[j - 1]   = current row, previous column
     * diagonal    = previous row, previous column
     *
     * We maintain a variable called diagonal to preserve
     * the old dp[j - 1] value before it gets overwritten.
     *
     * INITIALIZATION:
     *
     * dp[] is initially all zeros.
     *
     * For every new nums1 element:
     *
     *     diagonal = 0
     *
     * because the previous row's column 0 is always 0.
     *
     * ITERATION:
     *
     * We must process j from left to right.
     *
     * Why?
     *
     * dp[j - 1] must represent the current row.
     *
     * If we processed right to left, dp[j - 1] would still
     * contain the previous row's value, which is incorrect
     * for the mismatch transition.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(m)
     */

    public int maxUncrossedLinesOneRow(
            int[] nums1,
            int[] nums2) {

        int n = nums1.length;
        int m = nums2.length;

        int[] dp = new int[m + 1];

        for (int i = 1; i <= n; i++) {

            /*
             * diagonal represents dp[i - 1][j - 1].
             *
             * At j = 1, the previous row's column 0 is 0.
             */
            int diagonal = 0;

            for (int j = 1; j <= m; j++) {

                /*
                 * Save the old dp[j].
                 *
                 * Before updating dp[j], it represents:
                 *
                 *     dp[i - 1][j]
                 *
                 * After updating, it will represent:
                 *
                 *     dp[i][j]
                 *
                 * The saved value becomes the diagonal
                 * for the next column.
                 */
                int previousRowSameColumn = dp[j];

                if (nums1[i - 1] == nums2[j - 1]) {

                    /*
                     * Match:
                     *
                     * dp[i][j] = dp[i - 1][j - 1] + 1
                     *
                     * diagonal is dp[i - 1][j - 1].
                     */
                    dp[j] = diagonal + 1;

                } else {

                    /*
                     * Mismatch:
                     *
                     * dp[i][j] = max(
                     *     dp[i - 1][j],
                     *     dp[i][j - 1]
                     * )
                     *
                     * dp[j]     is old previous row same column.
                     * dp[j - 1] is already updated current row.
                     */
                    dp[j] = Math.max(
                            dp[j],
                            dp[j - 1]
                    );
                }

                /*
                 * Advance the diagonal.
                 *
                 * For the next j:
                 *
                 * diagonal should be dp[i - 1][j],
                 * which is the value we saved before updating.
                 */
                diagonal = previousRowSameColumn;
            }
        }

        return dp[m];
    }
}























































import java.util.Arrays;

class UncrossedLines {

    public int maxUncrossedLines(int[] nums1, int[] nums2) {
        int m = nums1.length, n = nums2.length;
        int[][] memo = new int[m][n];
        for (int i = 0; i < m; i++) {
            Arrays.fill(memo[i], -1);
        }
        return helper(nums1, nums2, 0, 0, memo);
    }

    private int helper(int[] nums1, int[] nums2, int i, int j, int[][] memo) {
        if (i >= nums1.length || j >= nums2.length) {
            return 0;
        }
        if (memo[i][j] != -1) {
            return memo[i][j];
        }

        if (nums1[i] == nums2[j]) {
            memo[i][j] = 1 + helper(nums1, nums2, i + 1, j + 1, memo);
        } else {
            memo[i][j] = Math.max(
                    helper(nums1, nums2, i + 1, j, memo),
                    helper(nums1, nums2, i, j + 1, memo));
        }
        return memo[i][j];
    }

}

class UncrossedLines2 {

    // Time: O(m × n)
    // Space: O(m × n)
    public int maxUncrossedLines(int[] nums1, int[] nums2) {
        int m = nums1.length, n = nums2.length;

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (nums1[i - 1] == nums2[j - 1]) {
                    // Match found, extend the line (like LCS)
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    // Skip from either array and take the best
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[m][n];
    }

}
