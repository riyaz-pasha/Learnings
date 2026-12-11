import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Longest Common Subsequence (LeetCode 1143)
 * Given two strings `text1` and `text2`, return the length of their longest
 * common subsequence. If there is no common subsequence, return `0`.
 * 
 * A subsequence of a string is a new string generated from the original string
 * with some characters (can be none) deleted without changing the relative
 * order of the remaining characters (e.g., `"ace"` is a subsequence of `"abcde"`).
 * A common subsequence of two strings is a subsequence common to both strings.
 * 
 * Constraints:
 * 1 <= text1.length, text2.length <= 1000
 * text1 and text2 consist of only lowercase English characters.
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, Longest Common Subsequence (LCS) is the canonical
 * two-sequence Dynamic Programming benchmark. Beyond writing the recurrence,
 * interviewers look for memory optimization and follow-up readiness.
 * 
 * Q: "What is the key difference between Longest Common Subsequence and
 *     Longest Common Substring?"
 * A: Substrings must be CONTIGUOUS—a character mismatch resets the running
 *    length back to `0`. Subsequences allow gaps—a character mismatch carries
 *    forward the best result found so far via `Math.max(dp[i - 1][j], dp[i][j - 1])`.
 * 
 * Q: "Can a Greedy two-pointer scan solve LCS in O(M + N) time?"
 * A: No. Consider `text1 = "abcb"` and `text2 = "bdcab"`. Matching `'b'` at
 *    index 1 of `text1` with index 0 of `text2` yields `"bab"` (length 3),
 *    whereas skipping that `'b'` to match `"bcb"` yields length 3, and on
 *    inputs like `text1 = "xab"` and `text2 = "abx"`, greedily matching `'x'`
 *    yields `"x"` (length 1) instead of `"ab"` (length 2). Because matching
 *    early can block longer matches later, we must evaluate both choices.
 * 
 * Q: "How can we minimize auxiliary memory in Bottom-Up DP?"
 * A: CRITICAL SENIOR INSIGHT — MIN-DIMENSION ROLLING ARRAY:
 *    Row `i` in the 2D table depends strictly on row `i - 1`. By assigning the
 *    SHORTER string to the column axis, our 1D rolling array uses only
 *    `O(min(M, N))` space instead of `O(M * N)` or `O(N)`.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `dp[i][j]` as the length of the longest common subsequence between
 * the prefix `text1[0 ... i - 1]` and the prefix `text2[0 ... j - 1]`.
 * 
 * - BASE CASES:
 *   `dp[0][j] = 0` and `dp[i][0] = 0` (an empty prefix shares 0 characters
 *   with any string).
 * 
 * - RECURRENCE (for `i >= 1, j >= 1`):
 *   - Case 1 (`text1.charAt(i - 1) == text2.charAt(j - 1)`):
 *     Both current characters match! We extend the longest common subsequence
 *     of the two shorter prefixes by 1:
 *       `dp[i][j] = 1 + dp[i - 1][j - 1]`
 *   - Case 2 (`text1.charAt(i - 1) != text2.charAt(j - 1)`):
 *     The current characters differ, so they cannot both appear at the end of
 *     a common subsequence. We take the larger LCS obtained by dropping either
 *     the current character of `text1` OR the current character of `text2`:
 *       `dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1])`"
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D Tabulation)
 * ----------------------------------------------------------------------------
 * Example: text1 = "abcde", text2 = "ace"
 * 
 *            ""    'a'   'c'   'e'
 *      +---------------------------
 *   "" |      0     0     0     0
 *  'a' |      0     1     1     1
 *  'b' |      0     1     1     1
 *  'c' |      0     1     2     2
 *  'd' |      0     1     2     2
 *  'e' |      0     1     2     3
 * 
 * Key Cell Walkthrough:
 * - ('a', 'a'): match -> 1 + dp[0][0] = 1
 * - ('b', 'c'): mismatch -> max(above=1, left=1) = 1
 * - ('c', 'c'): match -> 1 + dp['b']['a'] = 1 + 1 = 2  ("ac")
 * - ('d', 'e'): mismatch -> max(above=2, left=2) = 2
 * - ('e', 'e'): match -> 1 + dp['d']['c'] = 1 + 2 = 3  ("ace")
 * 
 * Final Answer: 3.
 */
public class LongestCommonSubsequence {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Compare characters starting at `(index1, index2)`:
     *   - If they match, count 1 matched character and advance both indices.
     *   - If they differ, branch into two recursive subproblems (advance `index1`
     *     vs. advance `index2`) and return the longer subsequence length.
     * 
     * TIME COMPLEXITY REASONING: O(2^(M + N))
     * - Let `M = firstText.length()` and `N = secondText.length()`.
     * - Each recursive call increments `index1`, `index2`, or both by 1, so the
     *   maximum recursion depth is `M + N`.
     * - On every character mismatch, the call splits into 2 recursive branches,
     *   producing up to O(2^(M + N)) recursive calls in the worst case (when
     *   `firstText` and `secondText` have no matching characters), with O(1)
     *   work per call.
     * 
     * SPACE COMPLEXITY REASONING: O(M + N)
     * - No auxiliary heap data structures are allocated.
     * - The recursion call stack reaches a maximum depth of `M + N` frames
     *   (advancing one character per frame until one string ends) -> O(M + N)
     *   stack space.
     */
    public int longestCommonSubsequenceRecursive(String firstText, String secondText) {
        if (firstText == null || secondText == null || firstText.isEmpty() || secondText.isEmpty()) {
            return 0;
        }

        return solveRecursive(firstText, secondText, 0, 0);
    }

    /**
     * Recursive helper returning the LCS length for `firstText[index1 ... end]`
     * and `secondText[index2 ... end]`.
     */
    private int solveRecursive(String firstText, String secondText, int index1, int index2) {
        // BASE CASE: If either string has no remaining characters, no further
        // common characters can be matched.
        boolean isFirstExhausted = (index1 == firstText.length());
        boolean isSecondExhausted = (index2 == secondText.length());
        if (isFirstExhausted || isSecondExhausted) {
            return 0;
        }

        char charFromFirst = firstText.charAt(index1);
        char charFromSecond = secondText.charAt(index2);

        // CASE 1 (Match): Both characters match; include this character (+1)
        // and recursively solve the remaining suffixes.
        if (charFromFirst == charFromSecond) {
            int remainingLcsAfterMatch = solveRecursive(firstText, secondText, index1 + 1, index2 + 1);
            return 1 + remainingLcsAfterMatch;
        }

        // CASE 2 (Mismatch): Explore skipping `charFromFirst` vs. skipping `charFromSecond`
        int lcsIfSkipFirstChar = solveRecursive(firstText, secondText, index1 + 1, index2);
        int lcsIfSkipSecondChar = solveRecursive(firstText, secondText, index1, index2 + 1);

        return Math.max(lcsIfSkipFirstChar, lcsIfSkipSecondChar);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different skip paths frequently arrive at the exact same suffix pair
     * `(index1, index2)`. Caching each `(index1, index2)` state in a 2D
     * `memoTable` ensures every suffix pair is computed at most once.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - There are `M * N` unique `(index1, index2)` states in `memoTable`.
     * - Once computed, subsequent queries for `(index1, index2)` return in O(1) time.
     * - Each state executes O(1) work (character comparison, at most two recursive
     *   lookups, and a `Math.max`) -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `memoTable` allocates an `M x N` primitive integer matrix -> O(M * N) heap space.
     * - The recursion call stack reaches a maximum depth of `M + N` frames -> O(M + N)
     *   stack space, which is dominated by O(M * N).
     */
    public int longestCommonSubsequenceMemo(String firstText, String secondText) {
        if (firstText == null || secondText == null || firstText.isEmpty() || secondText.isEmpty()) {
            return 0;
        }

        int length1 = firstText.length();
        int length2 = secondText.length();

        // memoTable[i][j] caches the LCS length for `firstText[i..]` and `secondText[j..]`
        int[][] memoTable = new int[length1][length2];

        // Fill with -1 as the unvisited sentinel because 0 is a valid LCS length
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, -1);
        }

        return solveMemo(firstText, secondText, 0, 0, memoTable);
    }

    /**
     * Top-down memoized helper returning the LCS length for `firstText[index1 ... end]`
     * and `secondText[index2 ... end]`.
     */
    private int solveMemo(
        String firstText,
        String secondText,
        int index1,
        int index2,
        int[][] memoTable
    ) {
        if (index1 == firstText.length() || index2 == secondText.length()) {
            return 0;
        }

        // Cache Hit: Return the precomputed LCS length in O(1) time
        if (memoTable[index1][index2] != -1) {
            return memoTable[index1][index2];
        }

        char charFromFirst = firstText.charAt(index1);
        char charFromSecond = secondText.charAt(index2);
        int computedLcsLength;

        if (charFromFirst == charFromSecond) {
            // Matching characters: extend diagonal suffix result by 1
            int remainingLcsAfterMatch = solveMemo(firstText, secondText, index1 + 1, index2 + 1, memoTable);
            computedLcsLength = 1 + remainingLcsAfterMatch;
        } else {
            // Mismatching characters: take the larger result from advancing either pointer
            int lcsIfSkipFirstChar = solveMemo(firstText, secondText, index1 + 1, index2, memoTable);
            int lcsIfSkipSecondChar = solveMemo(firstText, secondText, index1, index2 + 1, memoTable);
            computedLcsLength = Math.max(lcsIfSkipFirstChar, lcsIfSkipSecondChar);
        }

        // Store the result in `memoTable` before returning
        memoTable[index1][index2] = computedLcsLength;
        return computedLcsLength;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Build an `(M + 1) x (N + 1)` DP table iteratively from prefix length 0
     * up to `(M, N)`, removing recursion stack overhead completely.
     * 
     * `dp[prefixLen1][prefixLen2]` represents the LCS length between the prefix
     * `firstText[0 ... prefixLen1 - 1]` and the prefix `secondText[0 ... prefixLen2 - 1]`.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - The nested loops execute `M * N` iterations (`prefixLen1` from `1` to `M`,
     *   `prefixLen2` from `1` to `N`).
     * - Inside the inner loop, every operation (character lookup, equality check,
     *   `Math.max`, and array assignment) runs in O(1) time -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - `dp` allocates a 2D primitive integer array of size `(M + 1) * (N + 1)`
     *   (~4 MB for M = 1000, N = 1000) -> O(M * N) heap space.
     * - Recursion stack space is O(1).
     */
    public int longestCommonSubsequenceTabulation2D(String firstText, String secondText) {
        if (firstText == null || secondText == null || firstText.isEmpty() || secondText.isEmpty()) {
            return 0;
        }

        int length1 = firstText.length();
        int length2 = secondText.length();

        // dp[i][j] = LCS length of `firstText[0..i-1]` and `secondText[0..j-1]`.
        // Row 0 and Column 0 remain 0 by default in Java (empty prefix base cases).
        int[][] dp = new int[length1 + 1][length2 + 1];

        for (int prefixLen1 = 1; prefixLen1 <= length1; prefixLen1++) {
            char charFromFirst = firstText.charAt(prefixLen1 - 1);

            for (int prefixLen2 = 1; prefixLen2 <= length2; prefixLen2++) {
                char charFromSecond = secondText.charAt(prefixLen2 - 1);

                if (charFromFirst == charFromSecond) {
                    // Characters match: add 1 to the top-left diagonal subproblem
                    int previousDiagonalLcs = dp[prefixLen1 - 1][prefixLen2 - 1];
                    dp[prefixLen1][prefixLen2] = 1 + previousDiagonalLcs;
                } else {
                    // Characters differ: inherit the longer LCS from either top or left cell
                    int lcsWithoutFirstChar = dp[prefixLen1 - 1][prefixLen2];
                    int lcsWithoutSecondChar = dp[prefixLen1][prefixLen2 - 1];

                    dp[prefixLen1][prefixLen2] = Math.max(lcsWithoutFirstChar, lcsWithoutSecondChar);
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
     * We collapse the `(M + 1) x (N + 1)` table into a SINGLE 1D rolling array
     * `rollingRow` of length `min(M, N) + 1`, using a scalar variable
     * `prevDiagonalLcs` to preserve the top-left diagonal value before
     * overwriting `rollingRow[col]`!
     * 
     * Assigning the shorter string to `colText` keeps auxiliary memory bounded
     * to `O(min(M, N))` even when one string is much longer than the other.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - Outer loop runs `max(M, N)` times; inner loop runs `min(M, N)` times,
     *   executing O(1) operations per cell -> O(M * N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(min(M, N))
     * - `rollingRow` allocates a single 1D primitive `int[]` array of size
     *   `min(M, N) + 1` (~4 KB for N = 1000 — a 1000x memory reduction over 2D DP).
     */
    public int longestCommonSubsequenceSpaceOptimized(String firstText, String secondText) {
        if (firstText == null || secondText == null || firstText.isEmpty() || secondText.isEmpty()) {
            return 0;
        }

        // Ensure `colText` is always the SHORTER string so `rollingRow` uses O(min(M, N)) space
        String rowText = (firstText.length() >= secondText.length()) ? firstText : secondText;
        String colText = (firstText.length() >= secondText.length()) ? secondText : firstText;

        int numRows = rowText.length();
        int numCols = colText.length();

        // rollingRow[col] stores the LCS length for the current prefix of `rowText`
        // paired with `colText[0 ... col - 1]`
        int[] rollingRow = new int[numCols + 1];

        for (int row = 1; row <= numRows; row++) {
            char currentRowChar = rowText.charAt(row - 1);

            // At the start of each row (col = 0), the top-left diagonal `dp[row - 1][0]` is 0
            int prevDiagonalLcs = 0;

            for (int col = 1; col <= numCols; col++) {
                char currentColChar = colText.charAt(col - 1);

                // Save `rollingRow[col]` BEFORE overwriting it; right now it holds
                // `dp[row - 1][col]` (cell above), and for `col + 1` it becomes `prevDiagonalLcs`!
                int lcsFromAbove = rollingRow[col];

                if (currentRowChar == currentColChar) {
                    // Characters match: extend the saved top-left diagonal LCS by 1
                    rollingRow[col] = 1 + prevDiagonalLcs;
                } else {
                    // Characters differ: choose the larger of top (`lcsFromAbove`) vs. left (`rollingRow[col - 1]`)
                    int lcsFromLeft = rollingRow[col - 1];
                    rollingRow[col] = Math.max(lcsFromAbove, lcsFromLeft);
                }

                // Advance `prevDiagonalLcs` to the old value of `rollingRow[col]` for `col + 1`
                prevDiagonalLcs = lcsFromAbove;
            }
        }

        return rollingRow[numCols];
    }

    /**
     * ========================================================================
     * APPROACH 5: Reconstructing the Actual LCS String (L4/L5 Follow-Up Bonus)
     * ========================================================================
     * Idea: A classic interview follow-up is: "Now return one actual Longest
     * Common Subsequence string, not just its length."
     * 
     * Using the completed 2D `dp` table from Approach 3, we start at the
     * bottom-right corner `(length1, length2)` and walk backward to `(0, 0)`:
     *   - If `firstText.charAt(row - 1) == secondText.charAt(col - 1)`, this
     *     character is part of the LCS! Append it and step diagonally to
     *     `(row - 1, col - 1)`.
     *   - Otherwise, step toward whichever neighbor (`dp[row - 1][col]` or
     *     `dp[row][col - 1]`) has the larger DP value.
     *   - Reverse the collected characters at the end.
     * 
     * TIME COMPLEXITY REASONING: O(M * N)
     * - Building the 2D `dp` table takes O(M * N) time.
     * - Backtracking from `(M, N)` to `(0, 0)` decrements `row` or `col` on
     *   every step, taking at most `M + N` iterations -> O(M + N) time.
     * - Overall time complexity is O(M * N).
     * 
     * SPACE COMPLEXITY REASONING: O(M * N)
     * - Requires the full `(M + 1) x (N + 1)` DP table in memory to trace
     *   parent transitions -> O(M * N) space.
     *   (Note: Hirschberg's Algorithm can even reconstruct the LCS string in
     *   O(min(M, N)) space using divide-and-conquer, though standard 2D
     *   backtracking is the expected L4/L5 implementation.)
     */
    public String reconstructLongestCommonSubsequence(String firstText, String secondText) {
        if (firstText == null || secondText == null || firstText.isEmpty() || secondText.isEmpty()) {
            return "";
        }

        int length1 = firstText.length();
        int length2 = secondText.length();
        int[][] dp = new int[length1 + 1][length2 + 1];

        // Step 1: Populate the full 2D DP table
        for (int prefixLen1 = 1; prefixLen1 <= length1; prefixLen1++) {
            char charFromFirst = firstText.charAt(prefixLen1 - 1);

            for (int prefixLen2 = 1; prefixLen2 <= length2; prefixLen2++) {
                char charFromSecond = secondText.charAt(prefixLen2 - 1);

                if (charFromFirst == charFromSecond) {
                    dp[prefixLen1][prefixLen2] = 1 + dp[prefixLen1 - 1][prefixLen2 - 1];
                } else {
                    dp[prefixLen1][prefixLen2] = Math.max(
                        dp[prefixLen1 - 1][prefixLen2],
                        dp[prefixLen1][prefixLen2 - 1]
                    );
                }
            }
        }

        // Step 2: Walk backward from `(length1, length2)` to recover matched characters
        StringBuilder reversedLcsBuilder = new StringBuilder(dp[length1][length2]);
        int row = length1;
        int col = length2;

        while (row > 0 && col > 0) {
            char charFromFirst = firstText.charAt(row - 1);
            char charFromSecond = secondText.charAt(col - 1);

            if (charFromFirst == charFromSecond) {
                // Matched character belongs to the LCS; move diagonally up-left
                reversedLcsBuilder.append(charFromFirst);
                row--;
                col--;
            } else if (dp[row - 1][col] >= dp[row][col - 1]) {
                // Optimal subproblem came from moving up (skipping `firstText[row - 1]`)
                row--;
            } else {
                // Optimal subproblem came from moving left (skipping `secondText[col - 1]`)
                col--;
            }
        }

        // Characters were appended in reverse order during backtracking
        return reversedLcsBuilder.reverse().toString();
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new LongestCommonSubsequence();

        record TestCase(String text1, String text2, int expectedLen, String expectedSubseq) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase("abcde", "ace", 3, "ace"),             // Example 1
            new TestCase("abc", "abc", 3, "abc"),               // Example 2: identical strings
            new TestCase("abc", "def", 0, ""),                  // Example 3: completely disjoint
            new TestCase("xab", "abx", 2, "ab"),                // Breaks naive left-to-right greedy
            new TestCase("z", "z", 1, "z"),                     // Single character match
            new TestCase("bsbininm", "jmjkbkjkv", 1, "b")       // Repeated characters with single match
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("text1    : \"" + tc.text1 + "\"");
            System.out.println("text2    : \"" + tc.text2 + "\"");
            System.out.println("Expected : " + tc.expectedLen + " (\"" + tc.expectedSubseq + "\")");

            // Guard plain recursion against exponential O(2^(M+N)) blowup on longer strings
            if (tc.text1.length() + tc.text2.length() <= 16) {
                System.out.println("Recursive (Brute)  : " + solver.longestCommonSubsequenceRecursive(tc.text1, tc.text2));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^(M+N)) for M+N > 16)");
            }

            System.out.println("Memoization        : " + solver.longestCommonSubsequenceMemo(tc.text1, tc.text2));
            System.out.println("Tabulation 2D      : " + solver.longestCommonSubsequenceTabulation2D(tc.text1, tc.text2));
            System.out.println("Space Optimized 1D : " + solver.longestCommonSubsequenceSpaceOptimized(tc.text1, tc.text2));
            System.out.println("Reconstructed LCS  : \"" + solver.reconstructLongestCommonSubsequence(tc.text1, tc.text2) + "\"");
            System.out.println();
        }
    }
}









































import java.util.Arrays;

class LongestCommonSubsequence {

    /*
     * LeetCode 1143: Longest Common Subsequence
     *
     * Given two strings, find the length of their longest
     * common subsequence.
     *
     * A subsequence preserves relative order but may skip
     * characters.
     *
     * Approaches:
     * 1. Pure recursion
     * 2. Top-down memoization
     * 3. Bottom-up tabulation
     * 4. Space optimization using two rows
     * 5. Space optimization using one row
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    /*
     * STATE:
     *
     * solve(firstStringIndex, secondStringIndex)
     *
     * Returns the LCS length between:
     *
     * text1[0 .. firstStringIndex - 1]
     * text2[0 .. secondStringIndex - 1]
     *
     * We use prefix lengths rather than character indices.
     *
     * BASE CASE:
     *
     * If either prefix is empty, no common subsequence exists.
     *
     *     solve(0, j) = 0
     *     solve(i, 0) = 0
     *
     * TRANSITION:
     *
     * If the last characters match:
     *
     *     text1[i - 1] == text2[j - 1]
     *
     * We can include this character in the common subsequence.
     *
     *     solve(i, j) = 1 + solve(i - 1, j - 1)
     *
     * Otherwise, we have two choices:
     *
     * 1. Ignore the last character of text1.
     * 2. Ignore the last character of text2.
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

    public int longestCommonSubsequenceRecursion(
            String text1,
            String text2) {

        return solveRecursion(
                text1,
                text2,
                text1.length(),
                text2.length()
        );
    }

    private int solveRecursion(
            String text1,
            String text2,
            int firstStringIndex,
            int secondStringIndex) {

        // An empty prefix cannot have a common subsequence.
        if (firstStringIndex == 0 || secondStringIndex == 0) {
            return 0;
        }

        // Compare the last characters of the current prefixes.
        char firstCharacter =
                text1.charAt(firstStringIndex - 1);

        char secondCharacter =
                text2.charAt(secondStringIndex - 1);


        if (firstCharacter == secondCharacter) {

            /*
             * The characters match.
             *
             * Include this character in the LCS and solve
             * the two remaining prefixes.
             */
            return 1 + solveRecursion(
                    text1,
                    text2,
                    firstStringIndex - 1,
                    secondStringIndex - 1
            );
        }

        /*
         * The characters do not match.
         *
         * Option 1:
         * Skip the current character in text1.
         *
         * Option 2:
         * Skip the current character in text2.
         *
         * Take the better result.
         */
        int skipFirstStringCharacter = solveRecursion(
                text1,
                text2,
                firstStringIndex - 1,
                secondStringIndex
        );

        int skipSecondStringCharacter = solveRecursion(
                text1,
                text2,
                firstStringIndex,
                secondStringIndex - 1
        );

        return Math.max(
                skipFirstStringCharacter,
                skipSecondStringCharacter
        );
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================

    /*
     * The recursive solution recalculates the same prefix states
     * many times.
     *
     * We cache:
     *
     * memo[i][j] = LCS length between the first i characters
     *              of text1 and the first j characters of text2.
     *
     * -1 means the state has not been calculated yet.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(n * m) memo + O(n + m) recursion stack.
     */

    public int longestCommonSubsequenceMemoization(
            String text1,
            String text2) {

        int firstStringLength = text1.length();
        int secondStringLength = text2.length();

        int[][] memo = new int[
                firstStringLength + 1
        ][
                secondStringLength + 1
        ];

        // -1 indicates an uncomputed state.
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemo(
                text1,
                text2,
                firstStringLength,
                secondStringLength,
                memo
        );
    }

    private int solveMemo(
            String text1,
            String text2,
            int firstStringIndex,
            int secondStringIndex,
            int[][] memo) {

        // Empty prefix means no common subsequence.
        if (firstStringIndex == 0 || secondStringIndex == 0) {
            return 0;
        }

        // Return the previously calculated result.
        if (memo[firstStringIndex][secondStringIndex] != -1) {
            return memo[firstStringIndex][secondStringIndex];
        }

        char firstCharacter =
                text1.charAt(firstStringIndex - 1);

        char secondCharacter =
                text2.charAt(secondStringIndex - 1);


        if (firstCharacter == secondCharacter) {

            memo[firstStringIndex][secondStringIndex] =
                    1 + solveMemo(
                            text1,
                            text2,
                            firstStringIndex - 1,
                            secondStringIndex - 1,
                            memo
                    );

        } else {

            int skipFirstStringCharacter = solveMemo(
                    text1,
                    text2,
                    firstStringIndex - 1,
                    secondStringIndex,
                    memo
            );

            int skipSecondStringCharacter = solveMemo(
                    text1,
                    text2,
                    firstStringIndex,
                    secondStringIndex - 1,
                    memo
            );

            memo[firstStringIndex][secondStringIndex] =
                    Math.max(
                            skipFirstStringCharacter,
                            skipSecondStringCharacter
                    );
        }

        return memo[firstStringIndex][secondStringIndex];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP TABULATION
    // ============================================================

    /*
     * We convert the recursive states into an iterative DP table.
     *
     * STATE:
     *
     * dp[i][j] = LCS length between:
     *
     * - first i characters of text1
     * - first j characters of text2
     *
     * BASE CASE:
     *
     * dp[0][j] = 0
     * dp[i][0] = 0
     *
     * Java initializes int arrays with zero, so no extra
     * initialization is required.
     *
     * ITERATION DIRECTION:
     *
     * Process i from 1 to text1.length().
     * Process j from 1 to text2.length().
     *
     * Each state depends on:
     *
     * - dp[i - 1][j - 1]
     * - dp[i - 1][j]
     * - dp[i][j - 1]
     *
     * These values are already calculated when moving
     * top to bottom and left to right.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(n * m)
     */

    public int longestCommonSubsequenceTabulation(
            String text1,
            String text2) {

        int firstStringLength = text1.length();
        int secondStringLength = text2.length();

        int[][] dp = new int[
                firstStringLength + 1
        ][
                secondStringLength + 1
        ];

        for (int firstStringIndex = 1;
             firstStringIndex <= firstStringLength;
             firstStringIndex++) {

            for (int secondStringIndex = 1;
                 secondStringIndex <= secondStringLength;
                 secondStringIndex++) {

                char firstCharacter =
                        text1.charAt(firstStringIndex - 1);

                char secondCharacter =
                        text2.charAt(secondStringIndex - 1);


                if (firstCharacter == secondCharacter) {

                    /*
                     * Matching characters:
                     *
                     * Include this character and add 1 to the
                     * LCS of the previous prefixes.
                     */
                    dp[firstStringIndex][secondStringIndex] =
                            1 + dp[
                                    firstStringIndex - 1
                            ][
                                    secondStringIndex - 1
                            ];

                } else {

                    /*
                     * Mismatch:
                     *
                     * Either exclude the current character
                     * from text1 or exclude it from text2.
                     *
                     * Take the maximum LCS length.
                     */
                    dp[firstStringIndex][secondStringIndex] =
                            Math.max(
                                    dp[
                                            firstStringIndex - 1
                                    ][
                                            secondStringIndex
                                    ],
                                    dp[
                                            firstStringIndex
                                    ][
                                            secondStringIndex - 1
                                    ]
                            );
                }
            }
        }

        // LCS of both complete strings.
        return dp[firstStringLength][secondStringLength];
    }


    // ============================================================
    // APPROACH 4: SPACE OPTIMIZATION USING TWO ROWS
    // ============================================================

    /*
     * Notice that dp[i][j] depends only on:
     *
     * - Previous row: dp[i - 1][j - 1], dp[i - 1][j]
     * - Current row: dp[i][j - 1]
     *
     * So we only need:
     *
     * previousRow[] = results for the previous text1 prefix
     * currentRow[]  = results for the current text1 prefix
     *
     * After calculating the current row, we swap the arrays.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(m)
     */

    public int longestCommonSubsequenceTwoRows(
            String text1,
            String text2) {

        int firstStringLength = text1.length();
        int secondStringLength = text2.length();

        int[] previousRow = new int[secondStringLength + 1];
        int[] currentRow = new int[secondStringLength + 1];

        for (int firstStringIndex = 1;
             firstStringIndex <= firstStringLength;
             firstStringIndex++) {

            for (int secondStringIndex = 1;
                 secondStringIndex <= secondStringLength;
                 secondStringIndex++) {

                char firstCharacter =
                        text1.charAt(firstStringIndex - 1);

                char secondCharacter =
                        text2.charAt(secondStringIndex - 1);


                if (firstCharacter == secondCharacter) {

                    currentRow[secondStringIndex] =
                            1 + previousRow[secondStringIndex - 1];

                } else {

                    currentRow[secondStringIndex] =
                            Math.max(
                                    previousRow[secondStringIndex],
                                    currentRow[secondStringIndex - 1]
                            );
                }
            }

            // Swap row references instead of copying array values.
            int[] temporaryRow = previousRow;
            previousRow = currentRow;
            currentRow = temporaryRow;

            /*
             * currentRow is now the old previousRow.
             *
             * Clear it before reusing it for the next iteration.
             * Column 0 must remain 0 because an empty prefix
             * cannot have a common subsequence.
             */
            Arrays.fill(currentRow, 0);
        }

        return previousRow[secondStringLength];
    }


    // ============================================================
    // APPROACH 5: SPACE OPTIMIZATION USING ONE ROW
    // ============================================================

    /*
     * We can reduce the space even further to one array.
     *
     * STATE:
     *
     * dp[j] = LCS length between the current prefix of text1
     *         and the first j characters of text2.
     *
     * Before updating dp[j]:
     *
     * dp[j]     represents previous row, same column.
     * dp[j - 1] represents current row, previous column.
     *
     * But for a matching character, we need the previous row's
     * previous column:
     *
     * dp[i - 1][j - 1]
     *
     * That value gets overwritten during left-to-right iteration.
     *
     * So we preserve it in a variable called diagonal.
     *
     * At the beginning of every new row:
     *
     * diagonal = 0
     *
     * This represents dp[i - 1][0].
     *
     * ITERATION DIRECTION:
     *
     * We MUST iterate secondStringIndex from left to right.
     *
     * Why?
     *
     * dp[j - 1] needs to represent the current row's previous
     * column when calculating a mismatch.
     *
     * If we iterate right to left, dp[j - 1] would still
     * represent the previous row, causing incorrect results.
     *
     * Time Complexity:
     * O(n * m)
     *
     * Space Complexity:
     * O(m)
     */

    public int longestCommonSubsequenceOneRow(
            String text1,
            String text2) {

        int firstStringLength = text1.length();
        int secondStringLength = text2.length();

        int[] dp = new int[secondStringLength + 1];

        for (int firstStringIndex = 1;
             firstStringIndex <= firstStringLength;
             firstStringIndex++) {

            /*
             * diagonal represents the previous row's
             * previous column.
             *
             * Initially it represents dp[i - 1][0] = 0.
             */
            int diagonal = 0;

            for (int secondStringIndex = 1;
                 secondStringIndex <= secondStringLength;
                 secondStringIndex++) {

                /*
                 * Save the old dp[j] before overwriting it.
                 *
                 * Old dp[j] = previous row, same column.
                 *
                 * After updating dp[j], this saved value will
                 * become the diagonal for the next column.
                 */
                int previousRowSameColumn = dp[secondStringIndex];

                char firstCharacter =
                        text1.charAt(firstStringIndex - 1);

                char secondCharacter =
                        text2.charAt(secondStringIndex - 1);


                if (firstCharacter == secondCharacter) {

                    /*
                     * Match:
                     *
                     * dp[i][j] = dp[i - 1][j - 1] + 1
                     *
                     * diagonal is dp[i - 1][j - 1].
                     */
                    dp[secondStringIndex] = diagonal + 1;

                } else {

                    /*
                     * Mismatch:
                     *
                     * dp[i][j] = max(
                     *     dp[i - 1][j],
                     *     dp[i][j - 1]
                     * )
                     *
                     * dp[j]     is old previous row, same column.
                     * dp[j - 1] is already updated current row.
                     */
                    dp[secondStringIndex] = Math.max(
                            dp[secondStringIndex],
                            dp[secondStringIndex - 1]
                    );
                }

                /*
                 * Advance diagonal for the next column.
                 *
                 * The old dp[j] is exactly the previous row's
                 * value needed as the next diagonal.
                 */
                diagonal = previousRowSameColumn;
            }
        }

        return dp[secondStringLength];
    }
}



















































import java.util.Arrays;

class LongestCommonSubsequence {

    public int longestCommonSubsequence(String text1, String text2) {
        int[][] memo = new int[text1.length()][text2.length()];
        for (int i = 0; i < text1.length(); i++) {
            Arrays.fill(memo[i], -1);
        }
        return helper(text1, text2, 0, 0, memo);
    }

    // 💡 How it works:
    // The recursion checks if the characters at indices i and j match.
    // If they do → include the character in LCS and move both pointers.
    // If not → try skipping one character from either string and take the maximum.
    // Memoization prevents recomputation of subproblems.
    // 🧠 Time & Space:
    // Time: O(m × n) (because we memoize each (i, j) pair)
    // Space: O(m × n) for memo + O(m + n) for recursion stack
    private int helper(String text1, String text2, int i, int j, int[][] memo) {
        if (i >= text1.length() || j >= text2.length())
            return 0;
        if (memo[i][j] != -1)
            return memo[i][j];
        if (text1.charAt(i) == text2.charAt(j)) {
            // Characters match → move both pointers back
            memo[i][j] = 1 + helper(text1, text2, i + 1, j + 1, memo);
        } else {
            // Try skipping one character from either string
            memo[i][j] = Math.max(
                    helper(text1, text2, i + 1, j, memo),
                    helper(text1, text2, i, j + 1, memo));
        }
        return memo[i][j];
    }

}

class LongestCommonSubsequence2 {

    // Time complexity: O(m × n)
    // Space complexity: O(m × n)
    public int longestCommonSubsequence(String text1, String text2) {
        int m = text1.length();
        int n = text2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[m][n];
    }

}

class LongestCommonSubsequence3 {

    // Time complexity: O(m × n)
    // Space complexity: O(m × n)
    public int longestCommonSubsequence(String text1, String text2) {
        int m = text1.length(), n = text2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (text1.charAt(i) == text2.charAt(j)) {
                    dp[i][j] = 1 + dp[i + 1][j + 1];
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
                }
            }
        }
        return dp[0][0];
    }

}
