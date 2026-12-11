import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Minimum ASCII Delete Sum for Two Strings (LeetCode 712)
 * Given two strings `s1` and `s2`, return the lowest ASCII sum of deleted
 * characters required to make the two strings equal.
 * 
 * Constraints:
 * 1 <= s1.length, s2.length <= 1000
 * s1 and s2 consist of lowercase English letters ('a' = 97 to 'z' = 122).
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests whether you can recognize a weighted
 * Edit Distance / Longest Common Subsequence (LCS) variant and optimize its
 * memory footprint down to O(min(M, N)).
 * 
 * Q: "Can the total ASCII delete sum overflow a 32-bit signed integer?"
 * A: No. Each lowercase letter has an ASCII value of at most 122 ('z'). With
 *    maximum string lengths of 1000 each, deleting every single character from
 *    both strings yields at most `2000 * 122 = 244,000`, which fits well
 *    within a 32-bit `int` (max ~2.14 * 10^9).
 * 
 * Q: "How does this relate to Longest Common Subsequence (LCS)?"
 * A: CRITICAL SENIOR INSIGHT — DUAL FORMULATION:
 *    Any characters we do NOT delete from `s1` and `s2` must form a Common
 *    Subsequence of both strings!
 *    Therefore:
 *      `Deleted ASCII Sum = totalAscii(s1) + totalAscii(s2) - 2 * commonSubseqAscii`
 *    Minimizing the deleted ASCII sum is mathematically equivalent to finding
 *    the Common Subsequence with the MAXIMUM total ASCII value!
 *    (Direct deletion DP is slightly cleaner because base cases sum remaining
 *    suffixes/prefixes directly without needing a separate total ASCII pass.)
 * 
 * Q: "Can we optimize the 2D DP table down to O(min(M, N)) space?"
 * A: Yes! Row `i` in the 2D table depends strictly on row `i - 1`. By always
 *    allocating our 1D rolling array along the SHORTER of the two strings, we
 *    keep auxiliary memory strictly bounded to O(min(M, N)).
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Let `dp[i][j]` represent the minimum ASCII delete sum to make the prefix
 * `s1[0 ... i - 1]` equal to the prefix `s2[0 ... j - 1]`.
 * 
 * - BASE CASES:
 *   1. `dp[0][0] = 0`: Two empty strings are already equal (0 deletions).
 *   2. `dp[i][0] = dp[i - 1][0] + s1.charAt(i - 1)`: To match an empty `s2`,
 *      we must delete every character in `s1[0 ... i - 1]`.
 *   3. `dp[0][j] = dp[0][j - 1] + s2.charAt(j - 1)`: To match an empty `s1`,
 *      we must delete every character in `s2[0 ... j - 1]`.
 * 
 * - RECURRENCE (for `i >= 1, j >= 1`):
 *   - Case 1 (`s1[i - 1] == s2[j - 1]`):
 *     The characters match! We keep both at zero deletion cost and inherit the
 *     diagonal subproblem: `dp[i][j] = dp[i - 1][j - 1]`.
 *   - Case 2 (`s1[i - 1] != s2[j - 1]`):
 *     The characters mismatch, so at least one of them MUST be deleted. We take
 *     the cheaper of deleting `s1[i - 1]` OR deleting `s2[j - 1]`:
 *     `dp[i][j] = Math.min(dp[i - 1][j] + s1[i - 1], dp[i][j - 1] + s2[j - 1])`"
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D Tabulation)
 * ----------------------------------------------------------------------------
 * Example: s1 = "sea" ('s'=115, 'e'=101, 'a'=97)
 *          s2 = "eat" ('e'=101, 'a'=97,  't'=116)
 * 
 *            ""     'e'(101)   'a'(97)    't'(116)
 *      +-------------------------------------------
 *   "" |      0        101        198        314
 *  's' |    115        216        313        429
 *  'e' |    216        115        212        328
 *  'a' |    313        212        115        231
 * 
 * Key Cell Walkthrough:
 * - Cell ('s', 'e'): 's' != 'e' -> min(top 101 + 115, left 115 + 101) = 216
 * - Cell ('e', 'e'): 'e' == 'e' -> diagonal ('s', "") = 115 (keep 'e', only 's' deleted)
 * - Cell ('a', 'a'): 'a' == 'a' -> diagonal ('e', 'e') = 115 (keep "ea", only 's' deleted)
 * - Cell ('a', 't'): 'a' != 't' -> min(top 328 + 97, left 115 + 116) = min(425, 231) = 231!
 * 
 * Final Answer: 231.
 */
public class MinimumASCIIDeleteSumForTwoStrings {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Compare characters starting at `(index1, index2)`. If they match,
     * advance both pointers without deleting anything. If they differ, branch
     * into two recursive universes (delete `s1[index1]` vs. delete `s2[index2]`)
     * and return the smaller total ASCII cost.
     * 
     * TIME COMPLEXITY REASONING: O(2^(M + N))
     * - Let `M = firstString.length()` and `N = secondString.length()`.
     * - Each recursive call advances either `index1`, `index2`, or both by 1,
     *   giving a maximum recursion tree depth of `M + N`.
     * - Whenever characters mismatch, the call branches into 2 recursive calls,
     *   generating up to O(2^(M + N)) nodes in the worst case (when `s1` and `s2`
     *   share zero characters), with O(1) work per node.
     * 
     * SPACE COMPLEXITY REASONING: O(M + N)
     * - No auxiliary heap arrays are allocated.
     * - The recursion call stack reaches a maximum depth of `M + N` frames
     *   (deleting one character per frame until both strings are exhausted)
     *   -> O(M + N) stack space.
     */
    public int minimumDeleteSumRecursive(String firstString, String secondString) {
        if (firstString == null || secondString == null) {
            return 0;
        }

        return solveRecursive(firstString, secondString, 0, 0);
    }

    /**
     * Recursive helper returning the minimum ASCII delete sum to equalize
     * `firstString[index1 ... end]` and `secondString[index2 ... end]`.
     */
    private int solveRecursive(String firstString, String secondString, int index1, int index2) {
        int length1 = firstString.length();
        int length2 = secondString.length();

        // BASE CASE 1: `firstString` is completely exhausted.
        // Every remaining character in `secondString[index2 ... length2 - 1]` must be deleted.
        if (index1 == length1) {
            int remainingAsciiSum2 = 0;
            for (int k = index2; k < length2; k++) {
                remainingAsciiSum2 += secondString.charAt(k);
            }
            return remainingAsciiSum2;
        }

        // BASE CASE 2: `secondString` is completely exhausted.
        // Every remaining character in `firstString[index1 ... length1 - 1]` must be deleted.
        if (index2 == length2) {
            int remainingAsciiSum1 = 0;
            for (int k = index1; k < length1; k++) {
                remainingAsciiSum1 += firstString.charAt(k);
            }
            return remainingAsciiSum1;
        }

        char charFromFirst = firstString.charAt(index1);
        char charFromSecond = secondString.charAt(index2);

        // CASE 1 (Match): Characters are equal; keep both at 0 cost and advance both indices
        if (charFromFirst == charFromSecond) {
            return solveRecursive(firstString, secondString, index1 + 1, index2 + 1);
        }

        // CASE 2 (Mismatch): Branch into deleting from `firstString` vs. deleting from `secondString`
        int costIfDeleteFirst = charFromFirst + solveRecursive(firstString, secondString, index1 + 1, index2);
        int costIfDeleteSecond = charFromSecond + solveRecursive(firstString, secondString, index1, index2 + 1);

        // Choose whichever deletion branch results in the lower total ASCII sum
        return Math.min(costIfDeleteFirst, costIfDeleteSecond);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different deletion orders (e.g., delete `s1[0]` then `s2[0]` vs.
     * delete `s2[0]` then `s1[0]`) land on the exact same suffix pair
     * `(index1, index2)`. Caching each `(index1, index2)` state in a 2D
     * `memoTable` guarantees every suffix pair is computed at most once.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - There are `(M + 1) * (N + 1)` unique `(index1, index2)` states.
     * - Each state is evaluated once and stored in `memoTable`.
     * - Computing an interior state performs O(1) work (two recursive lookups
     *   and a `Math.min`), while boundary base cases (`index1 == M` or `index2 == N`)
     *   take O(N) and O(M) total work across all boundary hits -> O(M * N).
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `memoTable` allocates an `(M + 1) x (N + 1)` integer matrix -> O(M * N) heap space.
     * - The recursion call stack reaches a maximum depth of `M + N` -> O(M + N),
     *   which is dominated by O(M * N).
     */
    public int minimumDeleteSumMemo(String firstString, String secondString) {
        if (firstString == null || secondString == null) {
            return 0;
        }

        int length1 = firstString.length();
        int length2 = secondString.length();

        // memoTable[i][j] caches the min ASCII delete sum for `s1[i..]` and `s2[j..]`
        int[][] memoTable = new int[length1 + 1][length2 + 1];
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, -1);
        }

        return solveMemo(firstString, secondString, 0, 0, memoTable);
    }

    /**
     * Top-down memoized helper returning the minimum ASCII delete sum for
     * `firstString[index1 ... end]` and `secondString[index2 ... end]`.
     */
    private int solveMemo(
        String firstString,
        String secondString,
        int index1,
        int index2,
        int[][] memoTable
    ) {
        // Cache Hit: Return the already-computed result in O(1) time
        if (memoTable[index1][index2] != -1) {
            return memoTable[index1][index2];
        }

        int length1 = firstString.length();
        int length2 = secondString.length();
        int computedCost;

        if (index1 == length1) {
            // Base Case 1: Delete all remaining characters in `secondString`
            int remainingSum = 0;
            for (int k = index2; k < length2; k++) {
                remainingSum += secondString.charAt(k);
            }
            computedCost = remainingSum;
        } else if (index2 == length2) {
            // Base Case 2: Delete all remaining characters in `firstString`
            int remainingSum = 0;
            for (int k = index1; k < length1; k++) {
                remainingSum += firstString.charAt(k);
            }
            computedCost = remainingSum;
        } else {
            char charFromFirst = firstString.charAt(index1);
            char charFromSecond = secondString.charAt(index2);

            if (charFromFirst == charFromSecond) {
                // Characters match: no deletion cost incurred
                computedCost = solveMemo(firstString, secondString, index1 + 1, index2 + 1, memoTable);
            } else {
                // Characters mismatch: delete from `firstString` OR delete from `secondString`
                int costIfDeleteFirst = charFromFirst
                        + solveMemo(firstString, secondString, index1 + 1, index2, memoTable);
                int costIfDeleteSecond = charFromSecond
                        + solveMemo(firstString, secondString, index1, index2 + 1, memoTable);

                computedCost = Math.min(costIfDeleteFirst, costIfDeleteSecond);
            }
        }

        // Save the computed cost in `memoTable` before returning
        memoTable[index1][index2] = computedCost;
        return computedCost;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Build an `(M + 1) x (N + 1)` DP table iteratively from prefix length 0
     * up to `(M, N)`, completely eliminating recursion stack overhead.
     * 
     * `dp[i][j]` represents the minimum ASCII delete sum to equalize the prefix
     * `firstString[0 ... i - 1]` and the prefix `secondString[0 ... j - 1]`.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - Initializing the first column takes O(M) iterations.
     * - Initializing the first row takes O(N) iterations.
     * - The nested loops visit `M * N` interior cells, performing O(1) character
     *   comparisons, array lookups, and `Math.min` per cell -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `dp` allocates a 2D primitive integer array of size `(M + 1) * (N + 1)`
     *   (~4 MB for M = 1000, N = 1000) -> O(M * N) heap space.
     * - Recursion stack space is O(1).
     */
    public int minimumDeleteSumTabulation2D(String firstString, String secondString) {
        if (firstString == null || secondString == null) {
            return 0;
        }

        int length1 = firstString.length();
        int length2 = secondString.length();

        // dp[i][j] = min ASCII delete sum to equalize firstString[0..i-1] and secondString[0..j-1]
        int[][] dp = new int[length1 + 1][length2 + 1];

        // Base Case 1: Empty `secondString` (j = 0) -> delete cumulative prefix of `firstString`
        for (int prefixLen1 = 1; prefixLen1 <= length1; prefixLen1++) {
            int deletedCharAscii = firstString.charAt(prefixLen1 - 1);
            dp[prefixLen1][0] = dp[prefixLen1 - 1][0] + deletedCharAscii;
        }

        // Base Case 2: Empty `firstString` (i = 0) -> delete cumulative prefix of `secondString`
        for (int prefixLen2 = 1; prefixLen2 <= length2; prefixLen2++) {
            int deletedCharAscii = secondString.charAt(prefixLen2 - 1);
            dp[0][prefixLen2] = dp[0][prefixLen2 - 1] + deletedCharAscii;
        }

        // Populate all interior prefix combinations row-by-row, column-by-column
        for (int prefixLen1 = 1; prefixLen1 <= length1; prefixLen1++) {
            char charFromFirst = firstString.charAt(prefixLen1 - 1);

            for (int prefixLen2 = 1; prefixLen2 <= length2; prefixLen2++) {
                char charFromSecond = secondString.charAt(prefixLen2 - 1);

                if (charFromFirst == charFromSecond) {
                    // Matching characters require 0 deletion cost; inherit diagonal state
                    dp[prefixLen1][prefixLen2] = dp[prefixLen1 - 1][prefixLen2 - 1];
                } else {
                    // Mismatching characters: choose the cheaper single-character deletion
                    int costDeleteFromFirst = dp[prefixLen1 - 1][prefixLen2] + charFromFirst;
                    int costDeleteFromSecond = dp[prefixLen1][prefixLen2 - 1] + charFromSecond;

                    dp[prefixLen1][prefixLen2] = Math.min(costDeleteFromFirst, costDeleteFromSecond);
                }
            }
        }

        return dp[length1][length2];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 1D Rolling Array DP (L4/L5 Interview Target)
     * ========================================================================
     * Idea: In 2D Tabulation, computing row `prefixLen1` ONLY ever reads values
     * from:
     *   - `dp[prefixLen1 - 1][prefixLen2 - 1]` (top-left diagonal cell)
     *   - `dp[prefixLen1 - 1][prefixLen2]`     (cell directly above)
     *   - `dp[prefixLen1][prefixLen2 - 1]`     (cell directly to the left)
     * 
     * Therefore, we can collapse the 2D `(M + 1) x (N + 1)` matrix into a
     * SINGLE 1D array `rollingRow` of length `min(M, N) + 1`, using a scalar
     * variable `prevDiagonalCost` to preserve the top-left diagonal value before
     * overwriting `rollingRow[col]`!
     * 
     * By ensuring `colString` is always the SHORTER of the two strings, we
     * guarantee O(min(M, N)) space even when one string is much longer than the other.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - Initializing `rollingRow` takes O(min(M, N)) time.
     * - The outer loop runs `max(M, N)` times and the inner loop runs `min(M, N)`
     *   times, performing O(1) operations per cell -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(min(M, N))
     * - `rollingRow` allocates a single 1D primitive `int[]` array of size
     *   `min(M, N) + 1` (~4 KB for N = 1000 — a 1000x memory reduction over 2D DP!).
     */
    public int minimumDeleteSumSpaceOptimized(String firstString, String secondString) {
        if (firstString == null || secondString == null) {
            return 0;
        }

        // Always make `colString` the shorter string so the 1D DP array uses O(min(M, N)) space
        String rowString = (firstString.length() >= secondString.length()) ? firstString : secondString;
        String colString = (firstString.length() >= secondString.length()) ? secondString : firstString;

        int numRows = rowString.length();
        int numCols = colString.length();

        // rollingRow[col] holds the min delete sum for the current prefix of `rowString`
        // against `colString[0 ... col - 1]`
        int[] rollingRow = new int[numCols + 1];

        // Initialize row 0 (empty `rowString` prefix): cumulative ASCII sum of `colString` prefixes
        for (int col = 1; col <= numCols; col++) {
            int deletedColCharAscii = colString.charAt(col - 1);
            rollingRow[col] = rollingRow[col - 1] + deletedColCharAscii;
        }

        // Iterate through each character of `rowString`
        for (int row = 1; row <= numRows; row++) {
            char currentRowChar = rowString.charAt(row - 1);

            // Before updating `rollingRow[0]`, save its old value—this serves as the
            // top-left diagonal `dp[row - 1][0]` when computing `col = 1`!
            int prevDiagonalCost = rollingRow[0];

            // Update column 0 (empty `colString` prefix): add current row character's ASCII
            rollingRow[0] += currentRowChar;

            for (int col = 1; col <= numCols; col++) {
                char currentColChar = colString.charAt(col - 1);

                // Save `rollingRow[col]` BEFORE overwriting it; this represents `dp[row - 1][col]`
                // (directly above) right now, and will become `prevDiagonalCost` for `col + 1`!
                int costFromAbove = rollingRow[col];

                if (currentRowChar == currentColChar) {
                    // Characters match: inherit the top-left diagonal value (`dp[row - 1][col - 1]`)
                    rollingRow[col] = prevDiagonalCost;
                } else {
                    // Characters mismatch: take min of deleting `currentRowChar` (from above)
                    // vs. deleting `currentColChar` (from left, already updated at `rollingRow[col - 1]`)
                    int costDeleteRowChar = costFromAbove + currentRowChar;
                    int costDeleteColChar = rollingRow[col - 1] + currentColChar;

                    rollingRow[col] = Math.min(costDeleteRowChar, costDeleteColChar);
                }

                // Advance `prevDiagonalCost` to the old value of `rollingRow[col]` for the next column
                prevDiagonalCost = costFromAbove;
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
        var solver = new MinimumASCIIDeleteSumForTwoStrings();

        record TestCase(String s1, String s2, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase("sea", "eat", 231),            // Example 1: delete 's'(115) + 't'(116)
            new TestCase("delete", "leet", 403),        // Example 2: equalize to "let"
            new TestCase("abc", "abc", 0),              // Edge case: already identical strings
            new TestCase("abc", "def", 597),            // Edge case: completely disjoint strings
            new TestCase("a", "b", 195),                // Single-character mismatch ('a'=97 + 'b'=98)
            new TestCase("ccaccjp", "fwosarcwge", 1399) // Asymmetric lengths (tests min(M,N) space)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("s1       : \"" + tc.s1 + "\"");
            System.out.println("s2       : \"" + tc.s2 + "\"");
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential O(2^(M+N)) blowup on longer strings
            if (tc.s1.length() + tc.s2.length() <= 14) {
                System.out.println("Recursive (Brute)  : " + solver.minimumDeleteSumRecursive(tc.s1, tc.s2));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^(M+N)) for M+N > 14)");
            }

            System.out.println("Memoization        : " + solver.minimumDeleteSumMemo(tc.s1, tc.s2));
            System.out.println("Tabulation 2D      : " + solver.minimumDeleteSumTabulation2D(tc.s1, tc.s2));
            System.out.println("Space Optimized 1D : " + solver.minimumDeleteSumSpaceOptimized(tc.s1, tc.s2));
            System.out.println();
        }
    }
}





































import java.util.Arrays;

/**
 * LeetCode 712: Minimum ASCII Delete Sum for Two Strings
 *
 * Problem:
 * Given two strings s1 and s2, find the minimum sum of ASCII values
 * of characters that must be deleted from both strings to make them equal.
 *
 * Example:
 * s1 = "sea"
 * s2 = "eat"
 *
 * Delete 's' from s1 -> ASCII 115
 * Delete 't' from s2 -> ASCII 116
 *
 * Remaining strings are "ea" and "ea".
 *
 * Answer = 115 + 116 = 231
 *
 * Constraints:
 * 1 <= s1.length, s2.length <= 1000
 * Both strings contain lowercase English letters.
 *
 *
 * ================================================================
 * CORE INTUITION
 * ================================================================
 *
 * We need to make two strings equal by deleting characters.
 *
 * We cannot rearrange characters.
 * Therefore, the characters we retain must preserve their original order.
 *
 * The retained characters must form a COMMON SUBSEQUENCE of both strings.
 *
 * There are two major ways to formulate this problem:
 *
 * 1. Direct Minimum Deletion DP:
 *    Decide whether to delete s1[i], delete s2[j], or keep both
 *    when they match.
 *
 * 2. Maximum ASCII Sum Common Subsequence:
 *    Find the common subsequence with the maximum ASCII sum.
 *    Keep that subsequence and delete everything else.
 *
 * We will explore:
 *
 * 1. Pure Recursion
 * 2. Top-Down Memoization
 * 3. Bottom-Up Tabulation
 * 4. Space-Optimized Tabulation
 * 5. Alternative Weighted LCS Formulation
 *
 *
 * ================================================================
 * APPROACH 1: PURE RECURSION
 * ================================================================
 *
 * STATE:
 *
 * solve(i, j) = minimum ASCII deletion sum required to make
 *               s1.substring(i) and s2.substring(j) equal.
 *
 * Here:
 * i = current index in s1
 * j = current index in s2
 *
 *
 * BASE CASES:
 *
 * Case 1:
 * If i == s1.length(), then s1 has no characters left.
 *
 * We must delete every remaining character from s2.
 *
 * Answer = ASCII sum of s2[j...end]
 *
 * Case 2:
 * If j == s2.length(), then s2 has no characters left.
 *
 * We must delete every remaining character from s1.
 *
 * Answer = ASCII sum of s1[i...end]
 *
 *
 * TRANSITIONS:
 *
 * Case 1: Characters match
 *
 * If s1.charAt(i) == s2.charAt(j):
 *
 * We can keep both characters.
 *
 * Since they are equal, keeping them does not create any deletion cost.
 *
 * We move both pointers:
 *
 * solve(i + 1, j + 1)
 *
 *
 * Case 2: Characters do not match
 *
 * We cannot keep both current characters as the same position
 * in the common subsequence.
 *
 * Option A:
 * Delete current character from s1.
 *
 * Cost =
 * ASCII(s1[i]) + solve(i + 1, j)
 *
 * Option B:
 * Delete current character from s2.
 *
 * Cost =
 * ASCII(s2[j]) + solve(i, j + 1)
 *
 * We choose the minimum:
 *
 * min(
 *     ASCII(s1[i]) + solve(i + 1, j),
 *     ASCII(s2[j]) + solve(i, j + 1)
 * )
 *
 *
 * TIME COMPLEXITY:
 *
 * In the worst case, the characters never match.
 *
 * At each state, we have two recursive choices:
 *
 *     delete from s1
 *     delete from s2
 *
 * The recursion can explore a large binary tree.
 *
 * A loose upper bound is O(2^(m+n)).
 *
 * More precisely, the number of paths through the recursion tree
 * can be bounded by a binomial sum, which is also exponential
 * in the combined string lengths.
 *
 * m = s1.length()
 * n = s2.length()
 *
 * SPACE COMPLEXITY:
 *
 * O(m + n) recursion stack in the worst case.
 *
 * There is no additional DP table.
 *
 * IMPORTANT:
 *
 * This approach is useful for understanding the recurrence,
 * but it is not efficient enough for the given constraints.
 */
class Solution {

    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public int minimumDeleteSumRecursive(String s1, String s2) {
        return solveRecursive(s1, s2, 0, 0);
    }

    private int solveRecursive(String s1, String s2, int i, int j) {

        int m = s1.length();
        int n = s2.length();

        // --------------------------------------------------------
        // BASE CASE 1:
        // s1 is exhausted.
        //
        // All remaining characters in s2 must be deleted.
        // --------------------------------------------------------

        if (i == m) {
            int deleteCost = 0;

            for (int index = j; index < n; index++) {
                deleteCost += s2.charAt(index);
            }

            return deleteCost;
        }

        // --------------------------------------------------------
        // BASE CASE 2:
        // s2 is exhausted.
        //
        // All remaining characters in s1 must be deleted.
        // --------------------------------------------------------

        if (j == n) {
            int deleteCost = 0;

            for (int index = i; index < m; index++) {
                deleteCost += s1.charAt(index);
            }

            return deleteCost;
        }

        // --------------------------------------------------------
        // CASE 1:
        // Current characters match.
        //
        // We can keep both characters.
        // No deletion cost is incurred.
        //
        // Move both pointers forward.
        // --------------------------------------------------------

        if (s1.charAt(i) == s2.charAt(j)) {
            return solveRecursive(s1, s2, i + 1, j + 1);
        }

        // --------------------------------------------------------
        // CASE 2:
        // Current characters do not match.
        //
        // Option A:
        // Delete current character from s1.
        // --------------------------------------------------------

        int deleteFromS1 =
                s1.charAt(i) + solveRecursive(s1, s2, i + 1, j);

        // --------------------------------------------------------
        // Option B:
        // Delete current character from s2.
        // --------------------------------------------------------

        int deleteFromS2 =
                s2.charAt(j) + solveRecursive(s1, s2, i, j + 1);

        // --------------------------------------------------------
        // Choose the deletion strategy with the minimum cost.
        // --------------------------------------------------------

        return Math.min(deleteFromS1, deleteFromS2);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP / MEMOIZATION
    // ============================================================
    //
    // The recursive approach repeatedly solves the same states.
    //
    // Example:
    //
    // solve(2, 3) may be reached through different deletion paths.
    //
    // The answer for solve(2, 3) is always the same.
    //
    // Therefore, we store the result of every state.
    //
    // memo[i][j] =
    // minimum ASCII deletion sum required to make
    // s1.substring(i) and s2.substring(j) equal.
    //
    // We use -1 to represent an uncomputed state.
    //
    //
    // TIME COMPLEXITY:
    //
    // There are (m + 1) * (n + 1) possible states.
    //
    // Each state performs O(1) work, excluding the base cases.
    //
    // We can improve the base cases by precomputing suffix sums,
    // making their lookup O(1).
    //
    // Total time = O(m * n)
    //
    //
    // SPACE COMPLEXITY:
    //
    // Memoization table = O(m * n)
    //
    // Recursion stack = O(m + n)
    //
    // Total = O(m * n)
    // ============================================================

    public int minimumDeleteSumMemoization(String s1, String s2) {

        int m = s1.length();
        int n = s2.length();

        // --------------------------------------------------------
        // Precompute suffix ASCII sums for s1.
        //
        // suffixSumS1[i] = ASCII sum of s1[i...end]
        //
        // suffixSumS1[m] = 0 because no characters remain.
        // --------------------------------------------------------

        int[] suffixSumS1 = new int[m + 1];

        for (int i = m - 1; i >= 0; i--) {
            suffixSumS1[i] = suffixSumS1[i + 1] + s1.charAt(i);
        }

        // --------------------------------------------------------
        // Precompute suffix ASCII sums for s2.
        //
        // suffixSumS2[j] = ASCII sum of s2[j...end]
        // --------------------------------------------------------

        int[] suffixSumS2 = new int[n + 1];

        for (int j = n - 1; j >= 0; j--) {
            suffixSumS2[j] = suffixSumS2[j + 1] + s2.charAt(j);
        }

        // --------------------------------------------------------
        // memo[i][j]:
        //
        // Minimum deletion sum for suffixes beginning at i and j.
        //
        // -1 means the state has not been computed yet.
        // --------------------------------------------------------

        int[][] memo = new int[m + 1][n + 1];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemoized(s1, s2, 0, 0, memo, suffixSumS1, suffixSumS2);
    }

    private int solveMemoized(
            String s1,
            String s2,
            int i,
            int j,
            int[][] memo,
            int[] suffixSumS1,
            int[] suffixSumS2) {

        int m = s1.length();
        int n = s2.length();

        // --------------------------------------------------------
        // BASE CASE 1:
        // s1 is exhausted.
        //
        // Delete all remaining characters of s2.
        //
        // Precomputed suffix sum makes this O(1).
        // --------------------------------------------------------

        if (i == m) {
            return suffixSumS2[j];
        }

        // --------------------------------------------------------
        // BASE CASE 2:
        // s2 is exhausted.
        //
        // Delete all remaining characters of s1.
        //
        // Precomputed suffix sum makes this O(1).
        // --------------------------------------------------------

        if (j == n) {
            return suffixSumS1[i];
        }

        // --------------------------------------------------------
        // Return the previously computed answer if available.
        // --------------------------------------------------------

        if (memo[i][j] != -1) {
            return memo[i][j];
        }

        // --------------------------------------------------------
        // CASE 1:
        // Characters match.
        //
        // Keep both and move both pointers.
        // --------------------------------------------------------

        if (s1.charAt(i) == s2.charAt(j)) {

            memo[i][j] = solveMemoized(
                    s1,
                    s2,
                    i + 1,
                    j + 1,
                    memo,
                    suffixSumS1,
                    suffixSumS2
            );

            return memo[i][j];
        }

        // --------------------------------------------------------
        // CASE 2:
        // Characters do not match.
        //
        // Option A:
        // Delete s1[i].
        // --------------------------------------------------------

        int deleteFromS1 =
                s1.charAt(i) + solveMemoized(
                        s1,
                        s2,
                        i + 1,
                        j,
                        memo,
                        suffixSumS1,
                        suffixSumS2
                );

        // --------------------------------------------------------
        // Option B:
        // Delete s2[j].
        // --------------------------------------------------------

        int deleteFromS2 =
                s2.charAt(j) + solveMemoized(
                        s1,
                        s2,
                        i,
                        j + 1,
                        memo,
                        suffixSumS1,
                        suffixSumS2
                );

        // --------------------------------------------------------
        // Store the optimal answer for this state.
        // --------------------------------------------------------

        memo[i][j] = Math.min(deleteFromS1, deleteFromS2);

        return memo[i][j];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP / TABULATION
    // ============================================================
    //
    // We convert the recursive recurrence into an iterative DP.
    //
    // STATE:
    //
    // dp[i][j] =
    // minimum ASCII deletion sum required to make
    // s1.substring(i) and s2.substring(j) equal.
    //
    // The table dimensions are:
    //
    // (m + 1) x (n + 1)
    //
    // The extra row and column represent exhausted strings.
    //
    //
    // BASE CASES:
    //
    // dp[m][j]:
    //
    // s1 is exhausted.
    // Delete all remaining characters of s2.
    //
    // dp[m][j] = ASCII sum of s2[j...end]
    //
    //
    // dp[i][n]:
    //
    // s2 is exhausted.
    // Delete all remaining characters of s1.
    //
    // dp[i][n] = ASCII sum of s1[i...end]
    //
    //
    // TRANSITIONS:
    //
    // If s1[i] == s2[j]:
    //
    // dp[i][j] = dp[i + 1][j + 1]
    //
    //
    // Otherwise:
    //
    // dp[i][j] = min(
    //     s1[i] + dp[i + 1][j],
    //     s2[j] + dp[i][j + 1]
    // )
    //
    //
    // ITERATION ORDER:
    //
    // The current state depends on:
    //
    // dp[i + 1][j]     -> next row
    // dp[i][j + 1]     -> current row, next column
    // dp[i + 1][j + 1] -> next row, next column
    //
    // Therefore:
    //
    // i must move from m - 1 to 0.
    // j must move from n - 1 to 0.
    //
    // This ensures all dependencies are already computed.
    //
    //
    // TIME COMPLEXITY:
    //
    // O(m * n)
    //
    // Every state is computed exactly once.
    //
    //
    // SPACE COMPLEXITY:
    //
    // O(m * n)
    //
    // The complete DP table is stored.
    // ============================================================

    public int minimumDeleteSumTabulation(String s1, String s2) {

        int m = s1.length();
        int n = s2.length();

        int[][] dp = new int[m + 1][n + 1];

        // --------------------------------------------------------
        // BASE CASE:
        // s1 is exhausted.
        //
        // Delete every remaining character of s2.
        //
        // dp[m][n] = 0 because both strings are exhausted.
        // --------------------------------------------------------

        for (int j = n - 1; j >= 0; j--) {
            dp[m][j] = s2.charAt(j) + dp[m][j + 1];
        }

        // --------------------------------------------------------
        // BASE CASE:
        // s2 is exhausted.
        //
        // Delete every remaining character of s1.
        // --------------------------------------------------------

        for (int i = m - 1; i >= 0; i--) {
            dp[i][n] = s1.charAt(i) + dp[i + 1][n];
        }

        // --------------------------------------------------------
        // Fill the DP table from bottom-right to top-left.
        //
        // We process suffix states before their parent states.
        // --------------------------------------------------------

        for (int i = m - 1; i >= 0; i--) {

            for (int j = n - 1; j >= 0; j--) {

                // ------------------------------------------------
                // CASE 1:
                // Current characters match.
                //
                // We keep both characters.
                // No deletion cost is added.
                //
                // Move diagonally to the next state.
                // ------------------------------------------------

                if (s1.charAt(i) == s2.charAt(j)) {

                    dp[i][j] = dp[i + 1][j + 1];
                }

                // ------------------------------------------------
                // CASE 2:
                // Current characters do not match.
                //
                // Option A:
                // Delete s1[i].
                //
                // Cost:
                // ASCII(s1[i]) + dp[i + 1][j]
                // ------------------------------------------------

                else {

                    int deleteFromS1 =
                            s1.charAt(i) + dp[i + 1][j];

                    // --------------------------------------------
                    // Option B:
                    // Delete s2[j].
                    //
                    // Cost:
                    // ASCII(s2[j]) + dp[i][j + 1]
                    // --------------------------------------------

                    int deleteFromS2 =
                            s2.charAt(j) + dp[i][j + 1];

                    // --------------------------------------------
                    // Choose the minimum deletion cost.
                    // --------------------------------------------

                    dp[i][j] = Math.min(deleteFromS1, deleteFromS2);
                }
            }
        }

        // --------------------------------------------------------
        // dp[0][0]:
        //
        // Minimum deletion cost to make the complete strings equal.
        // --------------------------------------------------------

        return dp[0][0];
    }


    // ============================================================
    // APPROACH 4: SPACE-OPTIMIZED TABULATION
    // ============================================================
    //
    // In the previous approach:
    //
    // dp[i][j] depends only on:
    //
    // dp[i + 1][j]
    // dp[i + 1][j + 1]
    // dp[i][j + 1]
    //
    // Therefore, we do not need to keep the entire DP table.
    //
    // We only need:
    //
    // nextRow[j] = dp[i + 1][j]
    //
    // currentRow[j] = dp[i][j]
    //
    // After finishing a row:
    //
    // currentRow becomes nextRow for the next iteration.
    //
    //
    // TIME COMPLEXITY:
    //
    // O(m * n)
    //
    //
    // SPACE COMPLEXITY:
    //
    // O(n)
    //
    // We store two arrays of size n + 1.
    //
    // We could also optimize using one array, but two arrays
    // make the dependency and overwrite behavior easier to understand.
    //
    // We can choose to store the shorter string in the column
    // dimension to get O(min(m, n)) space.
    // ============================================================

    public int minimumDeleteSumSpaceOptimized(String s1, String s2) {

        int m = s1.length();
        int n = s2.length();

        // --------------------------------------------------------
        // nextRow represents dp[i + 1][...]
        //
        // Initially, i = m.
        //
        // Therefore nextRow[j] represents dp[m][j]:
        // s1 is exhausted, so delete the remaining suffix of s2.
        // --------------------------------------------------------

        int[] nextRow = new int[n + 1];

        for (int j = n - 1; j >= 0; j--) {
            nextRow[j] = s2.charAt(j) + nextRow[j + 1];
        }

        // --------------------------------------------------------
        // Process s1 from the last character toward the first.
        // --------------------------------------------------------

        for (int i = m - 1; i >= 0; i--) {

            // ----------------------------------------------------
            // currentRow represents dp[i][...]
            // ----------------------------------------------------

            int[] currentRow = new int[n + 1];

            // ----------------------------------------------------
            // Base case:
            //
            // dp[i][n] = ASCII sum of s1[i...end]
            //
            // s2 is exhausted, so delete all remaining characters
            // from s1.
            // ----------------------------------------------------

            currentRow[n] = s1.charAt(i) + nextRow[n];

            // ----------------------------------------------------
            // Process s2 from right to left.
            //
            // currentRow[j + 1] is already computed.
            //
            // nextRow[j] and nextRow[j + 1] belong to the
            // previously computed row.
            // ----------------------------------------------------

            for (int j = n - 1; j >= 0; j--) {

                // -----------------------------------------------
                // CASE 1:
                // Characters match.
                //
                // Keep both and move diagonally.
                //
                // dp[i][j] = dp[i + 1][j + 1]
                // -----------------------------------------------

                if (s1.charAt(i) == s2.charAt(j)) {

                    currentRow[j] = nextRow[j + 1];
                }

                // -----------------------------------------------
                // CASE 2:
                // Characters do not match.
                //
                // Option A:
                // Delete s1[i].
                //
                // dp[i + 1][j] is stored in nextRow[j].
                // -----------------------------------------------

                else {

                    int deleteFromS1 =
                            s1.charAt(i) + nextRow[j];

                    // -------------------------------------------
                    // Option B:
                    // Delete s2[j].
                    //
                    // dp[i][j + 1] is stored in currentRow[j + 1].
                    // -------------------------------------------

                    int deleteFromS2 =
                            s2.charAt(j) + currentRow[j + 1];

                    // -------------------------------------------
                    // Choose the minimum.
                    // -------------------------------------------

                    currentRow[j] =
                            Math.min(deleteFromS1, deleteFromS2);
                }
            }

            // ----------------------------------------------------
            // The current row is now fully computed.
            //
            // For the next iteration, it becomes the next row.
            // ----------------------------------------------------

            nextRow = currentRow;
        }

        // --------------------------------------------------------
        // After processing i = 0:
        //
        // nextRow[0] represents dp[0][0].
        //
        // This is the answer for the complete strings.
        // --------------------------------------------------------

        return nextRow[0];
    }


    // ============================================================
    // APPROACH 5: MAXIMUM ASCII SUM COMMON SUBSEQUENCE
    // ============================================================
    //
    // This is an alternative formulation using a weighted
    // Longest Common Subsequence (LCS).
    //
    // Instead of directly minimizing deletion cost,
    // we maximize the ASCII sum of characters that we can keep.
    //
    //
    // KEY OBSERVATION:
    //
    // Let:
    //
    // totalSum1 = ASCII sum of all characters in s1
    // totalSum2 = ASCII sum of all characters in s2
    //
    // Suppose we keep a common subsequence with ASCII sum K.
    //
    // Since this subsequence exists in both strings:
    //
    // We keep K in s1 and delete the rest.
    // We keep K in s2 and delete the rest.
    //
    // Total deletion cost:
    //
    // (totalSum1 - K) + (totalSum2 - K)
    //
    // = totalSum1 + totalSum2 - 2 * K
    //
    // Therefore, to minimize deletion cost,
    // we must maximize K.
    //
    //
    // dp[i][j]:
    //
    // Maximum ASCII sum of a common subsequence of
    // s1.substring(i) and s2.substring(j).
    //
    //
    // TRANSITIONS:
    //
    // If characters match:
    //
    // We can keep the character.
    //
    // dp[i][j] =
    // ASCII(s1[i]) + dp[i + 1][j + 1]
    //
    //
    // If characters do not match:
    //
    // We can skip a character from either string.
    //
    // dp[i][j] = max(
    //     dp[i + 1][j],
    //     dp[i][j + 1]
    // )
    //
    //
    // BASE CASE:
    //
    // If either string is exhausted,
    // no more common characters can be retained.
    //
    // dp[m][j] = 0
    // dp[i][n] = 0
    //
    //
    // FINAL ANSWER:
    //
    // totalSum1 + totalSum2 - 2 * dp[0][0]
    //
    //
    // TIME COMPLEXITY:
    //
    // O(m * n)
    //
    //
    // SPACE COMPLEXITY:
    //
    // O(m * n)
    //
    // This formulation is mathematically elegant and connects
    // the problem to weighted LCS.
    // ============================================================

    public int minimumDeleteSumWeightedLCS(String s1, String s2) {

        int m = s1.length();
        int n = s2.length();

        // --------------------------------------------------------
        // Calculate the total ASCII sum of s1.
        // --------------------------------------------------------

        int totalSumS1 = 0;

        for (int i = 0; i < m; i++) {
            totalSumS1 += s1.charAt(i);
        }

        // --------------------------------------------------------
        // Calculate the total ASCII sum of s2.
        // --------------------------------------------------------

        int totalSumS2 = 0;

        for (int j = 0; j < n; j++) {
            totalSumS2 += s2.charAt(j);
        }

        // --------------------------------------------------------
        // dp[i][j]:
        //
        // Maximum ASCII sum of a common subsequence between
        // s1[i...] and s2[j...].
        //
        // If either string is exhausted, no common subsequence
        // can be formed from the remaining suffixes.
        //
        // Java initializes the entire table to zero,
        // so dp[m][j] and dp[i][n] are already zero.
        // --------------------------------------------------------

        int[][] dp = new int[m + 1][n + 1];

        // --------------------------------------------------------
        // Fill the table from bottom-right to top-left.
        // --------------------------------------------------------

        for (int i = m - 1; i >= 0; i--) {

            for (int j = n - 1; j >= 0; j--) {

                // ------------------------------------------------
                // CASE 1:
                // Characters match.
                //
                // We can keep this character in the common
                // subsequence and add its ASCII value.
                // ------------------------------------------------

                if (s1.charAt(i) == s2.charAt(j)) {

                    dp[i][j] =
                            s1.charAt(i) + dp[i + 1][j + 1];
                }

                // ------------------------------------------------
                // CASE 2:
                // Characters do not match.
                //
                // Option A:
                // Skip current character from s1.
                //
                // Option B:
                // Skip current character from s2.
                //
                // Keep the option that gives the maximum
                // common subsequence ASCII sum.
                // ------------------------------------------------

                else {

                    dp[i][j] = Math.max(
                            dp[i + 1][j],
                            dp[i][j + 1]
                    );
                }
            }
        }

        // --------------------------------------------------------
        // Maximum ASCII sum of a common subsequence.
        // --------------------------------------------------------

        int maximumCommonAsciiSum = dp[0][0];

        // --------------------------------------------------------
        // Total deletion cost:
        //
        // Delete everything except the common subsequence
        // from both strings.
        //
        // totalSumS1 - maximumCommonAsciiSum
        //     -> deletions from s1
        //
        // totalSumS2 - maximumCommonAsciiSum
        //     -> deletions from s2
        //
        // Add both deletion costs.
        // --------------------------------------------------------

        return totalSumS1 + totalSumS2 - 2 * maximumCommonAsciiSum;
    }


    // ============================================================
    // MAIN METHOD FOR TESTING
    // ============================================================

    public static void main(String[] args) {

        Solution solution = new Solution();

        String s1 = "sea";
        String s2 = "eat";

        System.out.println(
                "Pure Recursion: "
                        + solution.minimumDeleteSumRecursive(s1, s2)
        );

        System.out.println(
                "Memoization: "
                        + solution.minimumDeleteSumMemoization(s1, s2)
        );

        System.out.println(
                "Tabulation: "
                        + solution.minimumDeleteSumTabulation(s1, s2)
        );

        System.out.println(
                "Space Optimized: "
                        + solution.minimumDeleteSumSpaceOptimized(s1, s2)
        );

        System.out.println(
                "Weighted LCS: "
                        + solution.minimumDeleteSumWeightedLCS(s1, s2)
        );

        // Expected output for every approach:
        //
        // 231
        //
        // Because:
        //
        // s1 = "sea"
        // s2 = "eat"
        //
        // Keep common subsequence "ea".
        //
        // Delete 's' = 115
        // Delete 't' = 116
        //
        // Total = 231
    }
}


/*
====================================================================
COMPLEXITY SUMMARY
====================================================================

Let:
m = s1.length()
n = s2.length()


1. PURE RECURSION

Time:
O(2^(m+n)) as a loose exponential upper bound.

Space:
O(m+n) recursion stack.

Why:
Many overlapping states are solved repeatedly.


2. TOP-DOWN MEMOIZATION

Time:
O(m*n)

Space:
O(m*n) memoization table
O(m+n) recursion stack

Total auxiliary space:
O(m*n)

Why:
Each state (i,j) is computed at most once.


3. BOTTOM-UP TABULATION

Time:
O(m*n)

Space:
O(m*n)

Why:
Each DP cell is computed once.


4. SPACE-OPTIMIZED TABULATION

Time:
O(m*n)

Space:
O(n)

Why:
Only the current row and next row are needed.

If we orient the DP so that the shorter string is represented
by the column dimension, we can achieve:

O(min(m,n)) auxiliary space.


5. WEIGHTED LCS FORMULATION

Time:
O(m*n)

Space:
O(m*n)

Why:
We calculate the maximum ASCII sum of a common subsequence.


====================================================================
INTERVIEW TAKEAWAYS
====================================================================

1. This is a two-string DP problem.

2. The direct formulation minimizes deletion cost.

3. The weighted LCS formulation maximizes the ASCII sum
   of characters retained in both strings.

4. Unlike ordinary LCS, maximizing the number of characters
   is not sufficient.

   We need to maximize their ASCII sum.

5. A common subsequence is important because characters
   cannot be rearranged.

6. The direct recurrence is:

   If characters match:
       dp[i][j] = dp[i+1][j+1]

   Otherwise:
       dp[i][j] = min(
           s1[i] + dp[i+1][j],
           s2[j] + dp[i][j+1]
       )

7. The most practical solution is space-optimized tabulation:

   Time  = O(m*n)
   Space = O(n)

8. For the given constraints of strings up to 1000 characters,
   O(m*n) is efficient enough.

9. The ASCII values are small for lowercase English letters,
   so the total deletion sum fits safely within Java int
   under the given constraints.

10. This problem is a useful bridge between:
    - Minimum Deletion DP
    - Longest Common Subsequence
    - Weighted LCS
    - Edit-distance-style DP
====================================================================
*/















































class MinASCIIDeleteSum {

    public int minimumDeleteSum(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        int[][] memo = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) {
            for (int j = 0; j <= n; j++) {
                memo[i][j] = -1;
            }
        }
        return helper(s1, s2, 0, 0, memo);
    }

    private int helper(String s1, String s2, int i, int j, int[][] memo) {
        if (memo[i][j] != -1)
            return memo[i][j];
        if (i >= s1.length()) {
            int sum = 0;
            for (int k = j; k < s2.length(); k++) {
                sum += s2.charAt(k);
            }
            return memo[i][j] = sum;
        }
        if (j >= s2.length()) {
            int sum = 0;
            for (int k = i; k < s1.length(); k++) {
                sum += s1.charAt(k);
            }
            return memo[i][j] = sum;
        }
        if (s1.charAt(i) == s2.charAt(j)) {
            memo[i][j] = helper(s1, s2, i + 1, j + 1, memo);
        } else {
            int deleteS1 = s1.charAt(i) + helper(s1, s2, i + 1, j, memo);
            int deleteS2 = s2.charAt(j) + helper(s1, s2, i, j + 1, memo);
            memo[i][j] = Math.min(deleteS1, deleteS2);
        }
        return memo[i][j];
    }

    public int minimumDeleteSum2(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base cases: if one string is empty, delete all characters from the other
        for (int i = m - 1; i >= 0; i--) {
            dp[i][n] = dp[i + 1][n] + s1.charAt(i);
        }
        for (int j = n - 1; j >= 0; j--) {
            dp[m][j] = dp[m][j + 1] + s2.charAt(j);
        }

        // Fill DP table
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (s1.charAt(i) == s2.charAt(j)) {
                    dp[i][j] = dp[i + 1][j + 1]; // Characters match, no deletion
                } else {
                    dp[i][j] = Math.min(
                            s1.charAt(i) + dp[i + 1][j], // Delete from s1
                            s2.charAt(j) + dp[i][j + 1] // Delete from s2
                    );
                }
            }
        }

        return dp[0][0];
    }

    public int minimumDeleteSum3(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base cases
        for (int i = 1; i <= m; i++) {
            dp[i][0] = dp[i - 1][0] + s1.charAt(i - 1);
        }
        for (int j = 1; j <= n; j++) {
            dp[0][j] = dp[0][j - 1] + s2.charAt(j - 1);
        }

        // Fill the table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // Match, no delete
                } else {
                    dp[i][j] = Math.min(
                            s1.charAt(i - 1) + dp[i - 1][j], // Delete from s1
                            s2.charAt(j - 1) + dp[i][j - 1] // Delete from s2
                    );
                }
            }
        }

        return dp[m][n];
    }

}
