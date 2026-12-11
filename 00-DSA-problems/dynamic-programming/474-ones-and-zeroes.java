import java.util.Arrays;

public class OnesAndZeroes {

    /*
     * LeetCode 474: Ones and Zeroes
     *
     * Pattern:
     *   0/1 Knapsack with TWO resource constraints.
     *
     * Every string is an item:
     *   - Cost in resource 1 = number of zeroes
     *   - Cost in resource 2 = number of ones
     *   - Value = 1, because selecting a string increases the answer by 1
     *
     * We want to maximize the number of selected strings while keeping:
     *   Total zeroes <= m
     *   Total ones   <= n
     *
     * Every string can be selected AT MOST ONCE.
     *
     * Approaches:
     *   1. Pure Recursion
     *   2. Top-Down DP (Memoization)
     *   3. Bottom-Up DP (2D Tabulation)
     *
     * Recommended:
     *   Bottom-Up 2D DP with descending iteration.
     */

    // ============================================================
    // HELPER: COUNT ZEROES AND ONES IN A STRING
    // ============================================================

    private static int[] countZeroesAndOnes(String str) {

        int zeroes = 0;
        int ones = 0;

        for (char ch : str.toCharArray()) {

            if (ch == '0') {
                zeroes++;
            } else {
                ones++;
            }
        }

        return new int[]{zeroes, ones};
    }


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public static int findMaxFormRecursion(
            String[] strs,
            int m,
            int n) {

        return solveRecursively(strs, 0, m, n);
    }

    /*
     * State:
     *
     * solveRecursively(index, remainingZeroes, remainingOnes)
     *
     * Returns the maximum number of strings we can select
     * from strs[index ... end], using at most:
     *
     *   remainingZeroes zeroes
     *   remainingOnes   ones
     *
     * At every string, we have two choices:
     *
     *   1. Skip it
     *   2. Take it, if enough resources are available
     */

    private static int solveRecursively(
            String[] strs,
            int index,
            int remainingZeroes,
            int remainingOnes) {

        // No strings remain to process.
        // Therefore, we cannot select any additional strings.
        if (index == strs.length) {
            return 0;
        }

        // --------------------------------------------------------
        // CHOICE 1: SKIP THE CURRENT STRING
        // --------------------------------------------------------

        // We move to the next string without consuming resources.
        int skip = solveRecursively(
                strs,
                index + 1,
                remainingZeroes,
                remainingOnes
        );

        // --------------------------------------------------------
        // CHOICE 2: TAKE THE CURRENT STRING
        // --------------------------------------------------------

        int[] counts = countZeroesAndOnes(strs[index]);

        int zeroes = counts[0];
        int ones = counts[1];

        int take = 0;

        // We can take this string only if both resource
        // constraints are satisfied.
        if (zeroes <= remainingZeroes && ones <= remainingOnes) {

            // Select the current string:
            //   - Answer increases by 1
            //   - Resources decrease by its zeroes and ones
            //   - Move to the next string
            take = 1 + solveRecursively(
                    strs,
                    index + 1,
                    remainingZeroes - zeroes,
                    remainingOnes - ones
            );
        }

        // Choose the option that selects more strings.
        return Math.max(skip, take);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // ============================================================

    public static int findMaxFormMemoization(
            String[] strs,
            int m,
            int n) {

        /*
         * memo[index][zeroes][ones]
         *
         * Stores the maximum number of strings that can be selected
         * from index onward with the given resource capacities.
         *
         * -1 means the state has not yet been calculated.
         *
         * Number of states:
         *   strs.length * (m + 1) * (n + 1)
         */

        int[][][] memo = new int[strs.length][m + 1][n + 1];

        // Initialize every state as not computed.
        for (int[][] layer : memo) {
            for (int[] row : layer) {
                Arrays.fill(row, -1);
            }
        }

        return solveMemoized(strs, 0, m, n, memo);
    }

    private static int solveMemoized(
            String[] strs,
            int index,
            int remainingZeroes,
            int remainingOnes,
            int[][][] memo) {

        // No strings remain.
        if (index == strs.length) {
            return 0;
        }

        // Return the cached result if this state was already solved.
        if (memo[index][remainingZeroes][remainingOnes] != -1) {
            return memo[index][remainingZeroes][remainingOnes];
        }

        // --------------------------------------------------------
        // CHOICE 1: SKIP
        // --------------------------------------------------------

        int skip = solveMemoized(
                strs,
                index + 1,
                remainingZeroes,
                remainingOnes,
                memo
        );

        // --------------------------------------------------------
        // CHOICE 2: TAKE
        // --------------------------------------------------------

        int[] counts = countZeroesAndOnes(strs[index]);

        int zeroes = counts[0];
        int ones = counts[1];

        int take = 0;

        if (zeroes <= remainingZeroes && ones <= remainingOnes) {

            take = 1 + solveMemoized(
                    strs,
                    index + 1,
                    remainingZeroes - zeroes,
                    remainingOnes - ones,
                    memo
            );
        }

        // Store the optimal result for this state.
        memo[index][remainingZeroes][remainingOnes] =
                Math.max(skip, take);

        return memo[index][remainingZeroes][remainingOnes];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP (2D TABULATION)
    // ============================================================

    public static int findMaxFormTabulation(
            String[] strs,
            int m,
            int n) {

        /*
         * dp[zeroes][ones]
         *
         * Represents the maximum number of strings we can select
         * using at most:
         *
         *   zeroes zeroes
         *   ones   ones
         *
         * Initially, we have selected no strings.
         * Therefore, every DP state is 0.
         */

        int[][] dp = new int[m + 1][n + 1];

        // Process strings one by one.
        for (String str : strs) {

            // Calculate the resources consumed by this string.
            int[] counts = countZeroesAndOnes(str);

            int zeroes = counts[0];
            int ones = counts[1];

            /*
             * DESCENDING ITERATION IS CRITICAL.
             *
             * This is a 0/1 Knapsack problem.
             * We must not use the current string more than once.
             *
             * By iterating backwards, dp[zeroes][ones] reads states
             * that have not yet been updated using the current string.
             *
             * If we iterate forwards, the current string may be
             * reused multiple times in the same iteration.
             */

            // Available zeroes go from m down to the string's zero count.
            for (int availableZeroes = m;
                 availableZeroes >= zeroes;
                 availableZeroes--) {

                // Available ones go from n down to the string's one count.
                for (int availableOnes = n;
                     availableOnes >= ones;
                     availableOnes--) {

                    /*
                     * CHOICE 1: SKIP
                     *
                     * Keep the current dp value.
                     *
                     * dp[availableZeroes][availableOnes]
                     */

                    /*
                     * CHOICE 2: TAKE
                     *
                     * If we take the current string:
                     *
                     *   1. We gain one selected string.
                     *   2. We consume its zeroes.
                     *   3. We consume its ones.
                     *
                     * The previous state is:
                     *
                     * dp[availableZeroes - zeroes]
                     *   [availableOnes - ones]
                     *
                     * Therefore:
                     *
                     * take = 1 + previous state
                     */

                    int take = 1 + dp[
                            availableZeroes - zeroes
                    ][
                            availableOnes - ones
                    ];

                    /*
                     * Keep whichever choice selects more strings.
                     *
                     * The existing dp value represents skipping
                     * the current string.
                     *
                     * The take value represents selecting it.
                     */
                    dp[availableZeroes][availableOnes] =
                            Math.max(
                                    dp[availableZeroes][availableOnes],
                                    take
                            );
                }
            }
        }

        // Maximum number of strings within the full capacities.
        return dp[m][n];
    }


    // ============================================================
    // MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        String[] strs = {
                "10",
                "0001",
                "111001",
                "1",
                "0"
        };

        int m = 5;
        int n = 3;

        System.out.println(
                "Recursion: " +
                findMaxFormRecursion(strs, m, n)
        );

        System.out.println(
                "Memoization: " +
                findMaxFormMemoization(strs, m, n)
        );

        System.out.println(
                "Tabulation: " +
                findMaxFormTabulation(strs, m, n)
        );

        // Expected output:
        //
        // Recursion: 4
        // Memoization: 4
        // Tabulation: 4
    }
}











































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Ones and Zeroes (LeetCode 474)
 * You are given an array of binary strings `strs` and two integers `m` and `n`.
 * Return the size of the largest subset of `strs` such that there are at most 
 * `m` '0's and `n` '1's in the subset.
 * 
 * A set `x` is a subset of a set `y` if all elements of `x` are also elements 
 * of `y`.
 * 
 * Constraints:
 * 1 <= strs.length <= 600
 * 1 <= strs[i].length <= 100
 * strs[i] consists only of digits '0' and '1'.
 * 1 <= m, n <= 100
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, recognizing this problem's underlying structure in 
 * the first 30 seconds sets the tone for the entire session.
 * 
 * Q: "Is this a Multi-Dimensional 0/1 Knapsack problem?"
 * A: Yes! Every binary string `strs[i]` is an **item**:
 *      - Its **value** is `1` (because adding it increases our subset size by 1).
 *      - It has **two weights**: the count of `'0'`s and the count of `'1'`s.
 *    We have a knapsack with two independent weight capacities (`m` zeros and 
 *    `n` ones), and each string can be picked **at most once** (0/1 choice).
 * 
 * Q: "Can a greedy approach (e.g., sorting strings by shortest length first) 
 *     solve this in O(L log L)?"
 * A: CRITICAL SENIOR INSIGHT — WHY GREEDY FAILS:
 *    Suppose `strs = ["000", "111", "0011"]`, `m = 3`, `n = 3`.
 *    - Shortest-first picks `"000"` (length 3, uses all 3 zeros) and `"111"` 
 *      (length 3, uses all 3 ones) -> subset size = 2.
 *    - Now suppose `strs = ["0011", "000", "111"]`, `m = 4`, `n = 2`.
 *      Shortest-first picks `"000"` (uses 3 zeros) and `"111"` (fails: needs 3 ones).
 *      Subset size = 1. Meanwhile, `"0011"` uses 2 zeros and 2 ones -> size = 1.
 *    - Even worse: `strs = ["01", "01", "000111"]`, `m = 2`, `n = 2` vs skewed 
 *      capacities `m = 10, n = 2` with `strs = ["000001", "000001", "11"]`:
 *      Sorting by length picks `"11"` (length 2, consumes ALL 2 ones!), leaving 
 *      0 ones for the two `"000001"` strings -> size = 1, whereas skipping `"11"` 
 *      lets us take BOTH `"000001"` strings -> size = 2!
 *    Because two separate resource budgets interact non-linearly, we must use 
 *    Dynamic Programming.
 * 
 * Q: "Should we precompute the `(zeroCount, oneCount)` pair for each string?"
 * A: Yes! Counting zeros and ones inside recursive calls would repeatedly scan 
 *    strings up to length 100. Precomputing a `counts[L][2]` array upfront in 
 *    O(L * S) time turns every item weight lookup into an O(1) array read.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "First, precompute `(zeroCount, oneCount)` for every string in `strs`.
 * 
 * For each string at `stringIndex` with weights `(zerosNeeded, onesNeeded)`, 
 * and remaining capacities `(remainingZeros, remainingOnes)`:
 *  1. SKIP THIS STRING: Move to `stringIndex + 1` with capacities unchanged.
 *     `skipValue = solve(stringIndex + 1, remainingZeros, remainingOnes)`
 *  2. INCLUDE THIS STRING (only if `zerosNeeded <= remainingZeros` AND 
 *     `onesNeeded <= remainingOnes`):
 *     Gain `1` item and subtract both weights from our capacities:
 *     `takeValue = 1 + solve(stringIndex + 1, remainingZeros - zerosNeeded, remainingOnes - onesNeeded)`
 * 
 * Take `Math.max(skipValue, takeValue)`.
 * 
 * In Bottom-Up Tabulation, `dp[z][o]` represents the largest subset size 
 * achievable using at most `z` zeros and `o` ones. By iterating `z` and `o` 
 * BACKWARD for each string, we collapse the 3D table `dp[L][m][n]` into a 
 * 2D `dp[m][n]` table."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Space-Optimized 2D Knapsack)
 * ----------------------------------------------------------------------------
 * Example: strs = ["10", "0", "1"], m = 1, n = 1
 * Precomputed weights:
 *   "10" -> (zeros = 1, ones = 1)
 *   "0"  -> (zeros = 1, ones = 0)
 *   "1"  -> (zeros = 0, ones = 1)
 * 
 * Initial 2D DP Grid `dp[zeros][ones]` (size 2 x 2, all 0s):
 *          ones=0  ones=1
 * zeros=0 [   0,      0   ]
 * zeros=1 [   0,      0   ]
 * 
 * Process item 0: "10" (zeros = 1, ones = 1):
 *   - Only cell (1, 1) has enough capacity: dp[1][1] = max(0, 1 + dp[0][0]) = 1
 *          ones=0  ones=1
 * zeros=0 [   0,      0   ]
 * zeros=1 [   0,      1   ]
 * 
 * Process item 1: "0" (zeros = 1, ones = 0):
 *   - Cell (1, 1): max(1, 1 + dp[0][1]) = max(1, 1 + 0) = 1
 *   - Cell (1, 0): max(0, 1 + dp[0][0]) = 1
 *          ones=0  ones=1
 * zeros=0 [   0,      0   ]
 * zeros=1 [   1,      1   ]
 * 
 * Process item 2: "1" (zeros = 0, ones = 1):
 *   - Cell (1, 1): max(1, 1 + dp[1][0]) = max(1, 1 + 1) = 2!  (Combines "0" and "1")
 *   - Cell (0, 1): max(0, 1 + dp[0][0]) = 1
 *          ones=0  ones=1
 * zeros=0 [   0,      1   ]
 * zeros=1 [   1,      2   ]
 * 
 * Final Answer: dp[1][1] = 2.
 */
public class OnesAndZeroes {

    /**
     * Helper method to precompute the number of '0's and '1's in each binary string.
     * Returning `int[numStrings][2]` where:
     *   - `counts[i][0]` = count of '0's in `binaryStrings[i]`
     *   - `counts[i][1]` = count of '1's in `binaryStrings[i]`
     */
    private int[][] precomputeDigitCounts(String[] binaryStrings) {
        int totalStrings = binaryStrings.length;
        int[][] digitCounts = new int[totalStrings][2];

        for (int stringIndex = 0; stringIndex < totalStrings; stringIndex++) {
            String currentString = binaryStrings[stringIndex];
            int zeroCount = 0;
            int oneCount = 0;

            for (int charIndex = 0; charIndex < currentString.length(); charIndex++) {
                char digit = currentString.charAt(charIndex);
                if (digit == '0') {
                    zeroCount++;
                } else {
                    oneCount++;
                }
            }

            digitCounts[stringIndex][0] = zeroCount;
            digitCounts[stringIndex][1] = oneCount;
        }

        return digitCounts;
    }

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: At each string index, explore both universes: skipping the string 
     * or including it (if remaining zero and one budgets allow).
     * 
     * TIME COMPLEXITY REASONING: O(L * S + 2^L)
     * - Where `L = binaryStrings.length` and `S = average string length`.
     * - Precomputing digit counts scans every character once -> O(L * S).
     * - For each of the `L` strings, the recursion branches into up to 2 calls 
     *   (skip vs. take), forming a binary recursion tree of depth `L` -> O(2^L) 
     *   nodes, each doing O(1) work.
     * 
     * SPACE COMPLEXITY REASONING: O(L)
     * - `digitCounts` stores `2 * L` integers -> O(L) heap memory.
     * - The recursion call stack reaches a maximum depth of `L` frames -> O(L) stack space.
     */
    public int findMaxFormRecursive(String[] binaryStrings, int maxZerosAllowed, int maxOnesAllowed) {
        if (binaryStrings == null || binaryStrings.length == 0) {
            return 0;
        }

        int[][] digitCounts = precomputeDigitCounts(binaryStrings);
        return solveRecursive(digitCounts, 0, maxZerosAllowed, maxOnesAllowed);
    }

    /**
     * Recursive helper returning the maximum subset size achievable from 
     * `digitCounts[currentIndex ... end]` within `(remainingZeros, remainingOnes)`.
     */
    private int solveRecursive(int[][] digitCounts, int currentIndex, int remainingZeros, int remainingOnes) {
        // BASE CASE 1: All binary strings have been considered; no more items can be added
        if (currentIndex == digitCounts.length) {
            return 0;
        }

        // BASE CASE 2: Both zero and one capacities are completely exhausted
        if (remainingZeros == 0 && remainingOnes == 0) {
            return 0;
        }

        // Universe 1: Skip the current binary string and advance to the next index
        int subsetSizeIfSkipped = solveRecursive(
            digitCounts,
            currentIndex + 1,
            remainingZeros,
            remainingOnes
        );

        // Universe 2: Include the current binary string (only valid if budgets suffice)
        int zerosRequired = digitCounts[currentIndex][0];
        int onesRequired = digitCounts[currentIndex][1];

        int subsetSizeIfIncluded = 0;
        boolean canFitInBudget = (zerosRequired <= remainingZeros) && (onesRequired <= remainingOnes);

        if (canFitInBudget) {
            int nextRemainingZeros = remainingZeros - zerosRequired;
            int nextRemainingOnes = remainingOnes - onesRequired;

            subsetSizeIfIncluded = 1 + solveRecursive(
                digitCounts,
                currentIndex + 1,
                nextRemainingZeros,
                nextRemainingOnes
            );
        }

        // Choose whichever decision produces the larger subset
        return Math.max(subsetSizeIfSkipped, subsetSizeIfIncluded);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different subsets of earlier strings often consume the exact same 
     * total number of `'0'`s and `'1'`s, landing on the exact same state 
     * `(currentIndex, remainingZeros, remainingOnes)`. Caching each state in a 
     * 3D `memoTable` avoids recomputing overlapping subproblems.
     * 
     * TIME COMPLEXITY REASONING: O(L * S + L * M * N)
     * - Where `L = binaryStrings.length`, `S = average string length`, 
     *   `M = maxZerosAllowed`, and `N = maxOnesAllowed`.
     * - Precomputing `digitCounts` takes O(L * S) time.
     * - There are `L * (M + 1) * (N + 1)` unique states in `memoTable`.
     * - Each state is computed once and transitions in O(1) time -> O(L * M * N).
     * 
     * SPACE COMPLEXITY REASONING: O(L * M * N)
     * - `memoTable` allocates a 3D array of size `L * (M + 1) * (N + 1)` -> O(L * M * N).
     * - `digitCounts` takes O(L) and the recursion call stack reaches depth O(L), 
     *   both dominated by O(L * M * N).
     */
    public int findMaxFormMemo(String[] binaryStrings, int maxZerosAllowed, int maxOnesAllowed) {
        if (binaryStrings == null || binaryStrings.length == 0) {
            return 0;
        }

        int totalStrings = binaryStrings.length;
        int[][] digitCounts = precomputeDigitCounts(binaryStrings);

        // Allocate 3D cache: memoTable[stringIndex][remainingZeros][remainingOnes]
        int[][][] memoTable = new int[totalStrings][maxZerosAllowed + 1][maxOnesAllowed + 1];

        // Fill with -1 to mark every state as uncomputed
        for (int[][] twoDGrid : memoTable) {
            for (int[] oneDRow : twoDGrid) {
                Arrays.fill(oneDRow, -1);
            }
        }

        return solveMemo(digitCounts, 0, maxZerosAllowed, maxOnesAllowed, memoTable);
    }

    /**
     * Top-down memoized helper to compute the optimal subset size for a given state.
     */
    private int solveMemo(
        int[][] digitCounts,
        int currentIndex,
        int remainingZeros,
        int remainingOnes,
        int[][][] memoTable
    ) {
        if (currentIndex == digitCounts.length) {
            return 0;
        }

        if (remainingZeros == 0 && remainingOnes == 0) {
            return 0;
        }

        // Cache Hit: Return the previously computed optimal value in O(1) time
        if (memoTable[currentIndex][remainingZeros][remainingOnes] != -1) {
            return memoTable[currentIndex][remainingZeros][remainingOnes];
        }

        // Choice 1: Skip current string
        int subsetSizeIfSkipped = solveMemo(
            digitCounts,
            currentIndex + 1,
            remainingZeros,
            remainingOnes,
            memoTable
        );

        // Choice 2: Include current string if capacities permit
        int zerosRequired = digitCounts[currentIndex][0];
        int onesRequired = digitCounts[currentIndex][1];

        int subsetSizeIfIncluded = 0;
        boolean canFitInBudget = (zerosRequired <= remainingZeros) && (onesRequired <= remainingOnes);

        if (canFitInBudget) {
            int nextRemainingZeros = remainingZeros - zerosRequired;
            int nextRemainingOnes = remainingOnes - onesRequired;

            subsetSizeIfIncluded = 1 + solveMemo(
                digitCounts,
                currentIndex + 1,
                nextRemainingZeros,
                nextRemainingOnes,
                memoTable
            );
        }

        int bestSubsetSize = Math.max(subsetSizeIfSkipped, subsetSizeIfIncluded);

        // Store result in cache before returning
        memoTable[currentIndex][remainingZeros][remainingOnes] = bestSubsetSize;
        return bestSubsetSize;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 3D)
     * ========================================================================
     * Idea: Build a 3D table `dp[itemCount][zeroCap][oneCap]` iteratively from 
     * `itemCount = 1` up to `totalStrings`, eliminating recursion stack overhead.
     * 
     * `dp[i][z][o]` represents the maximum subset size using the first `i` 
     * strings with at most `z` zeros and `o` ones.
     * 
     * TIME COMPLEXITY REASONING: O(L * S + L * M * N)
     * - Precomputing digit counts takes O(L * S) time.
     * - Three nested loops run `L * (M + 1) * (N + 1)` iterations total, 
     *   performing O(1) comparisons and array operations per iteration -> O(L * M * N).
     * 
     * SPACE COMPLEXITY REASONING: O(L * M * N)
     * - `dp` allocates `(L + 1) * (M + 1) * (N + 1)` integers (~24 MB for L=600, M=100, N=100).
     * - Recursion stack space is O(1).
     */
    public int findMaxFormTabulation3D(String[] binaryStrings, int maxZerosAllowed, int maxOnesAllowed) {
        if (binaryStrings == null || binaryStrings.length == 0) {
            return 0;
        }

        int totalStrings = binaryStrings.length;
        int[][] digitCounts = precomputeDigitCounts(binaryStrings);

        // dp[i][z][o] = max subset size from the first `i` strings using <= z zeros and <= o ones.
        // Row `i = 0` (0 strings considered) is initialized to 0 by default in Java.
        int[][][] dp = new int[totalStrings + 1][maxZerosAllowed + 1][maxOnesAllowed + 1];

        for (int itemCount = 1; itemCount <= totalStrings; itemCount++) {
            // Retrieve zero and one weights for the current string (0-indexed at `itemCount - 1`)
            int zerosRequired = digitCounts[itemCount - 1][0];
            int onesRequired = digitCounts[itemCount - 1][1];

            for (int zeroCap = 0; zeroCap <= maxZerosAllowed; zeroCap++) {
                for (int oneCap = 0; oneCap <= maxOnesAllowed; oneCap++) {
                    // Option 1: Do not include the current string; inherit best from `itemCount - 1`
                    int bestWithoutCurrent = dp[itemCount - 1][zeroCap][oneCap];

                    // Option 2: Include the current string if both capacities are large enough
                    int bestWithCurrent = 0;
                    boolean canFitInKnapsack = (zerosRequired <= zeroCap) && (onesRequired <= oneCap);

                    if (canFitInKnapsack) {
                        int prevZeroCap = zeroCap - zerosRequired;
                        int prevOneCap = oneCap - onesRequired;
                        bestWithCurrent = 1 + dp[itemCount - 1][prevZeroCap][prevOneCap];
                    }

                    dp[itemCount][zeroCap][oneCap] = Math.max(bestWithoutCurrent, bestWithCurrent);
                }
            }
        }

        return dp[totalStrings][maxZerosAllowed][maxOnesAllowed];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 2D Knapsack DP (L4/L5 Interview Target)
     * ========================================================================
     * Idea: In 3D Tabulation, layer `itemCount` ONLY ever reads values from 
     * layer `itemCount - 1`. We can collapse the 3D array into a single 2D 
     * matrix `dp[zeroCap][oneCap]` of size `(M + 1) x (N + 1)`!
     * 
     * CRITICAL 0/1 KNAPSACK INVARIANT — BACKWARD ITERATION:
     * Because each string can be used AT MOST ONCE, we MUST iterate `zeroCap` 
     * backward from `maxZerosAllowed` down to `zerosRequired`, and `oneCap` 
     * backward from `maxOnesAllowed` down to `onesRequired`.
     * - Iterating backward guarantees that when we read `dp[zeroCap - zerosRequired][oneCap - onesRequired]`, 
     *   that cell has NOT been updated yet during the current string's pass—meaning 
     *   it still holds the pure state from `itemCount - 1`!
     * - (If we iterated forward, a single string would be picked multiple times, 
     *   turning 0/1 Knapsack into Unbounded Knapsack.)
     * 
     * Notice also that bounding the loops at `>= zerosRequired` and `>= onesRequired` 
     * naturally skips all smaller capacities where the current string cannot fit anyway!
     * 
     * TIME COMPLEXITY REASONING: O(L * S + L * M * N)
     * - Precomputing digit counts takes O(L * S) time.
     * - Outer loop runs `L` times; inner loops run up to `(M + 1) * (N + 1)` times, 
     *   performing O(1) work per cell -> O(L * M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `dp` allocates a single 2D primitive array of size `(M + 1) * (N + 1)` 
     *   (~40 KB for M = 100, N = 100 — a 600x memory reduction over 3D Tabulation!).
     * - We can even count zeros and ones on the fly inside the outer loop to 
     *   eliminate the O(L) `digitCounts` auxiliary array completely, keeping 
     *   auxiliary space strictly O(M * N).
     */
    public int findMaxFormSpaceOptimized(String[] binaryStrings, int maxZerosAllowed, int maxOnesAllowed) {
        if (binaryStrings == null || binaryStrings.length == 0) {
            return 0;
        }

        // dp[z][o] = max subset size achievable using at most `z` zeros and `o` ones
        int[][] dp = new int[maxZerosAllowed + 1][maxOnesAllowed + 1];

        // Process each binary string one by one as a 0/1 Knapsack item
        for (String currentString : binaryStrings) {
            // Count the '0's and '1's in the current string on the fly
            int zerosRequired = 0;
            int onesRequired = 0;

            for (int charIndex = 0; charIndex < currentString.length(); charIndex++) {
                if (currentString.charAt(charIndex) == '0') {
                    zerosRequired++;
                } else {
                    onesRequired++;
                }
            }

            // Pruning: If this string alone exceeds total allowed zeros or ones, 
            // it can never belong to any valid subset—skip it immediately
            if (zerosRequired > maxZerosAllowed || onesRequired > maxOnesAllowed) {
                continue;
            }

            // Iterate BACKWARD over both capacities so each string is used at most once
            for (int zeroCap = maxZerosAllowed; zeroCap >= zerosRequired; zeroCap--) {
                for (int oneCap = maxOnesAllowed; oneCap >= onesRequired; oneCap--) {
                    // Remaining capacities after paying the weight of `currentString`
                    int prevZeroCap = zeroCap - zerosRequired;
                    int prevOneCap = oneCap - onesRequired;

                    // Subset size if we include `currentString`
                    int subsetSizeWithCurrent = 1 + dp[prevZeroCap][prevOneCap];

                    // Keep the better of excluding `currentString` (current `dp[zeroCap][oneCap]`) 
                    // vs. including `currentString`
                    if (subsetSizeWithCurrent > dp[zeroCap][oneCap]) {
                        dp[zeroCap][oneCap] = subsetSizeWithCurrent;
                    }
                }
            }
        }

        return dp[maxZerosAllowed][maxOnesAllowed];
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new OnesAndZeroes();

        record TestCase(String[] strs, int m, int n, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new String[]{"10", "0001", "111001", "1", "0"}, 5, 3, 4), // Example 1
            new TestCase(new String[]{"10", "0", "1"}, 1, 1, 2),                    // Example 2
            new TestCase(new String[]{"111", "000"}, 2, 2, 0),                      // Edge case: no item fits
            new TestCase(new String[]{"0", "0", "1", "1"}, 2, 2, 4),                // Exact capacity fit for all items
            new TestCase(new String[]{"000001", "000001", "11"}, 10, 2, 2)          // Breaks shortest-string greedy
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Strings  : " + Arrays.toString(tc.strs));
            System.out.println("Limits   : m (zeros) = " + tc.m + ", n (ones) = " + tc.n);
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential blowup on larger inputs
            if (tc.strs.length <= 15) {
                System.out.println("Recursive (Brute)  : " + solver.findMaxFormRecursive(tc.strs, tc.m, tc.n));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^L) for L > 15)");
            }

            System.out.println("Memoization        : " + solver.findMaxFormMemo(tc.strs, tc.m, tc.n));
            System.out.println("Tabulation 3D      : " + solver.findMaxFormTabulation3D(tc.strs, tc.m, tc.n));
            System.out.println("Space Optimized 2D : " + solver.findMaxFormSpaceOptimized(tc.strs, tc.m, tc.n));
            System.out.println();
        }
    }
}

















































class OnesAndZeros {

    public int findMaxForm(String[] strs, int m, int n) {
        // Initialize 3D memo array: index x m x n
        int[][][] memo = new int[strs.length][m + 1][n + 1];
        for (int i = 0; i < strs.length; i++) {
            for (int j = 0; j <= m; j++) {
                for (int k = 0; k <= n; k++) {
                    memo[i][j][k] = -1;
                }
            }
        }
        return helper(strs, m, n, 0, memo);
    }

    private int helper(String[] strs, int m, int n, int idx, int[][][] memo) {
        if (idx >= strs.length)
            return 0;

        if (memo[idx][m][n] != -1) {
            return memo[idx][m][n];
        }

        int count0 = 0, count1 = 0;
        for (char ch : strs[idx].toCharArray()) {
            if (ch == '0')
                count0++;
            else
                count1++;
        }

        // Skip current string
        int skip = helper(strs, m, n, idx + 1, memo);

        // Pick current string if within limits
        int pick = 0;
        if (count0 <= m && count1 <= n) {
            pick = 1 + helper(strs, m - count0, n - count1, idx + 1, memo);
        }

        return memo[idx][m][n] = Math.max(pick, skip);
    }

}

class OnesAndZeros3 {

    // Time Complexity: O(L × m × n), where L is the number of strings
    // Space Complexity: O(m × n)
    public int findMaxForm(String[] strs, int m, int n) {
        int[][] dp = new int[m + 1][n + 1];
        for (String str : strs) {
            int zeros = 0, ones = 0;
            for (char ch : str.toCharArray()) {
                if (ch == '0')
                    zeros++;
                else
                    ones++;
            }
            for (int i = m; i >= zeros; i--) {
                for (int j = n; j >= ones; j--) {
                    dp[i][j] = Math.max(dp[i][j], 1 + dp[i - zeros][j - ones]);
                }
            }
        }
        return dp[m][n];
    }

        // Tracing with strs = {"10", "0001", "111001", "1", "0"}, m = 3, n = 3:

        // Initial dp array (all zeros):
        // dp = {
        //   {0, 0, 0, 0},  // m=0
        //   {0, 0, 0, 0},  // m=1
        //   {0, 0, 0, 0},  // m=2
        //   {0, 0, 0, 0}   // m=3
        // }
        // (rows represent 0s (i), columns represent 1s (j))


        // Process string "10": zeros = 1, ones = 1
        //   i loop from m (3) down to zeros (1):
        //     i = 3:
        //       j loop from n (3) down to ones (1):
        //         j = 3: dp[3][3] = Math.max(dp[3][3], 1 + dp[3-1][3-1]) = Math.max(0, 1 + dp[2][2]) = 1 (since dp[2][2] is 0)
        //         j = 2: dp[3][2] = Math.max(dp[3][2], 1 + dp[2][1]) = 1
        //         j = 1: dp[3][1] = Math.max(dp[3][1], 1 + dp[2][0]) = 1
        //     i = 2:
        //       j loop from n (3) down to ones (1):
        //         j = 3: dp[2][3] = Math.max(dp[2][3], 1 + dp[1][2]) = 1
        //         j = 2: dp[2][2] = Math.max(dp[2][2], 1 + dp[1][1]) = 1
        //         j = 1: dp[2][1] = Math.max(dp[2][1], 1 + dp[1][0]) = 1
        //     i = 1:
        //       j loop from n (3) down to ones (1):
        //         j = 3: dp[1][3] = Math.max(dp[1][3], 1 + dp[0][2]) = 1
        //         j = 2: dp[1][2] = Math.max(dp[1][2], 1 + dp[0][1]) = 1
        //         j = 1: dp[1][1] = Math.max(dp[1][1], 1 + dp[0][0]) = 1
        // dp array after "10":
        // {
        //   {0, 0, 0, 0},
        //   {0, 1, 1, 1},
        //   {0, 1, 1, 1},
        //   {0, 1, 1, 1}
        // }


        // Process string "0001": zeros = 3, ones = 1
        //   i loop from m (3) down to zeros (3):
        //     i = 3:
        //       j loop from n (3) down to ones (1):
        //         j = 3: dp[3][3] = Math.max(dp[3][3], 1 + dp[3-3][3-1]) = Math.max(1, 1 + dp[0][2]) = Math.max(1, 1 + 0) = 1
        //         j = 2: dp[3][2] = Math.max(dp[3][2], 1 + dp[0][1]) = Math.max(1, 1 + 0) = 1
        //         j = 1: dp[3][1] = Math.max(dp[3][1], 1 + dp[0][0]) = Math.max(1, 1 + 0) = 1
        // dp array after "0001" (no change as no new combinations):
        // {
        //   {0, 0, 0, 0},
        //   {0, 1, 1, 1},
        //   {0, 1, 1, 1},
        //   {0, 1, 1, 1}
        // }


        // Process string "111001": zeros = 2, ones = 4 (This string needs 2 zeros and 4 ones. Since n=3, it cannot be formed)
        //   i loop from m (3) down to zeros (2):
        //     i = 3:
        //       j loop from n (3) down to ones (4): Loop does not run as j (max 3) cannot be >= ones (4).
        //     i = 2:
        //       j loop from n (3) down to ones (4): Loop does not run.
        // dp array after "111001" (no change):
        // {
        //   {0, 0, 0, 0},
        //   {0, 1, 1, 1},
        //   {0, 1, 1, 1},
        //   {0, 1, 1, 1}
        // }


        // Process string "1": zeros = 0, ones = 1
        //   i loop from m (3) down to zeros (0):
        //     i = 3:
        //       j loop from n (3) down to ones (1):
        //         j = 3: dp[3][3] = Math.max(dp[3][3], 1 + dp[3-0][3-1]) = Math.max(1, 1 + dp[3][2]) = Math.max(1, 1 + 1) = 2 (using "10" and "1")
        //         j = 2: dp[3][2] = Math.max(dp[3][2], 1 + dp[3][1]) = Math.max(1, 1 + 1) = 2
        //         j = 1: dp[3][1] = Math.max(dp[3][1], 1 + dp[3][0]) = Math.max(1, 1 + 0) = 1 (dp[3][0] is 0)
        //     i = 2:
        //       j = 3: dp[2][3] = Math.max(dp[2][3], 1 + dp[2][2]) = Math.max(1, 1 + 1) = 2
        //       j = 2: dp[2][2] = Math.max(dp[2][2], 1 + dp[2][1]) = Math.max(1, 1 + 1) = 2
        //       j = 1: dp[2][1] = Math.max(dp[2][1], 1 + dp[2][0]) = Math.max(1, 1 + 0) = 1
        //     i = 1:
        //       j = 3: dp[1][3] = Math.max(dp[1][3], 1 + dp[1][2]) = Math.max(1, 1 + 1) = 2
        //       j = 2: dp[1][2] = Math.max(dp[1][2], 1 + dp[1][1]) = Math.max(1, 1 + 1) = 2
        //       j = 1: dp[1][1] = Math.max(dp[1][1], 1 + dp[1][0]) = Math.max(1, 1 + 0) = 1
        //     i = 0:
        //       j = 3: dp[0][3] = Math.max(dp[0][3], 1 + dp[0][2]) = Math.max(0, 1 + 0) = 1
        //       j = 2: dp[0][2] = Math.max(dp[0][2], 1 + dp[0][1]) = Math.max(0, 1 + 0) = 1
        //       j = 1: dp[0][1] = Math.max(dp[0][1], 1 + dp[0][0]) = Math.max(0, 1 + 0) = 1
        // dp array after "1":
        // {
        //   {0, 1, 1, 1},
        //   {0, 1, 2, 2},
        //   {0, 1, 2, 2},
        //   {0, 1, 2, 2}
        // }


        // Process string "0": zeros = 1, ones = 0
        //   i loop from m (3) down to zeros (1):
        //     i = 3:
        //       j loop from n (3) down to ones (0):
        //         j = 3: dp[3][3] = Math.max(dp[3][3], 1 + dp[3-1][3-0]) = Math.max(2, 1 + dp[2][3]) = Math.max(2, 1 + 2) = 3 (using "10", "1", "0")
        //         j = 2: dp[3][2] = Math.max(dp[3][2], 1 + dp[2][2]) = Math.max(2, 1 + 2) = 3
        //         j = 1: dp[3][1] = Math.max(dp[3][1], 1 + dp[2][1]) = Math.max(2, 1 + 1) = 2
        //         j = 0: dp[3][0] = Math.max(dp[3][0], 1 + dp[2][0]) = Math.max(0, 1 + 0) = 1
        //     i = 2:
        //       j = 3: dp[2][3] = Math.max(dp[2][3], 1 + dp[1][3]) = Math.max(2, 1 + 2) = 3
        //       j = 2: dp[2][2] = Math.max(dp[2][2], 1 + dp[1][2]) = Math.max(2, 1 + 2) = 3
        //       j = 1: dp[2][1] = Math.max(dp[2][1], 1 + dp[1][1]) = Math.max(1, 1 + 1) = 2
        //       j = 0: dp[2][0] = Math.max(dp[2][0], 1 + dp[1][0]) = Math.max(0, 1 + 0) = 1
        //     i = 1:
        //       j = 3: dp[1][3] = Math.max(dp[1][3], 1 + dp[0][3]) = Math.max(2, 1 + 1) = 2
        //       j = 2: dp[1][2] = Math.max(dp[1][2], 1 + dp[0][2]) = Math.max(2, 1 + 1) = 2
        //       j = 1: dp[1][1] = Math.max(dp[1][1], 1 + dp[0][1]) = Math.max(1, 1 + 1) = 2
        //       j = 0: dp[1][0] = Math.max(dp[1][0], 1 + dp[0][0]) = Math.max(0, 1 + 0) = 1
        // dp array after "0":
        // {
        //   {0, 1, 1, 1},
        //   {1, 2, 2, 2},
        //   {1, 2, 3, 3},
        //   {1, 2, 3, 3}
        // }

        // Final result: dp[m][n] = dp[3][3] = 3

}
