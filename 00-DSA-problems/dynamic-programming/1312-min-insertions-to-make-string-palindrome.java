import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Minimum Insertion Steps to Make a String Palindrome (LC 1312)
 * Given a string `s`, in one step you can insert ANY character at ANY index
 * of the string.
 * 
 * Return the minimum number of steps (insertions) required to make `s` a
 * palindrome.
 * 
 * A Palindrome String is one that reads the same backward as well as forward.
 * 
 * Constraints:
 * 1 <= s.length <= 500
 * s consists of lowercase English letters.
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests two complementary insights:
 * direct two-pointer Interval DP from the outside in, and recognizing its
 * algebraic equivalence to Longest Palindromic Subsequence (LPS) / LCS.
 * 
 * Q: "If we were allowed to DELETE characters instead of INSERTING characters,
 *     would the minimum number of operations change?"
 * A: No! Deleting an unmatched character from one side of the string is
 *    symmetrical to inserting its matching twin on the opposite side. Every
 *    character that does NOT belong to the Longest Palindromic Subsequence
 *    (LPS) of `s` needs exactly one mirror partner inserted, giving the
 *    fundamental identity:
 *      `minInsertions(s) == minDeletions(s) == s.length() - LPS(s)`
 * 
 * Q: "Why is direct Outside-In Interval DP (`solve(left, right)`) even cleaner
 *     than reversing the string and calling LCS?"
 * A: Direct Interval DP works directly on `s` without allocating a reversed
 *    copy of the string, skips matched outer characters immediately in one
 *    step, and naturally scales down to `O(N)` auxiliary space via a 1D
 *    rolling array.
 * 
 * Q: "Can a Greedy approach solve this in O(N) time?"
 * A: No. Consider `s = "mbadm"`. Outer characters `'m'` and `'m'` match,
 *    leaving `"bad"`. At `'b'` vs. `'d'`, we cannot tell locally whether
 *    inserting `'b'` on the right or `'d'` on the left leads to more future
 *    matches (here both happen to yield 2, but on `"abca"` vs `"abcda"`,
 *    choosing the wrong side forfeits inner matches). We must evaluate both
 *    branches via Dynamic Programming.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `minInsertionsDP[left][right]` as the minimum number of character
 * insertions needed to turn the substring `s[left ... right]` into a palindrome.
 * 
 * - BASE CASE:
 *   If `left >= right`, the substring has length 1 (`left == right`) or length 0
 *   (`left > right`). Both are already palindromes, requiring `0` insertions.
 * 
 * - RECURRENCE (for `left < right`):
 *   - Case 1 (`s.charAt(left) == s.charAt(right)`):
 *     The two outermost characters already mirror each other! Zero insertions
 *     are needed at the boundary; we simply inherit the cost of fixing the
 *     inner substring:
 *       `minInsertionsDP[left][right] = minInsertionsDP[left + 1][right - 1]`
 *   - Case 2 (`s.charAt(left) != s.charAt(right)`):
 *     The outer characters mismatch. We have two symmetric ways to fix the
 *     outer boundary using 1 insertion:
 *       1. Insert a copy of `s[left]` immediately after `right` (+1 step),
 *          leaving `s[left + 1 ... right]` to be resolved.
 *       2. Insert a copy of `s[right]` immediately before `left` (+1 step),
 *          leaving `s[left ... right - 1]` to be resolved.
 *     Taking the cheaper option gives:
 *       `minInsertionsDP[left][right] = 1 + Math.min(
 *           minInsertionsDP[left + 1][right],
 *           minInsertionsDP[left][right - 1]
 *       )`"
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D Tabulation)
 * ----------------------------------------------------------------------------
 * Example: inputString = "mbadm" (indices 0..4)
 * 
 * We fill `dp[left][right]` with `left` moving BACKWARD (4 -> 0) and `right`
 * moving FORWARD (`left + 1` -> 4):
 * 
 *          col 0('m')  col 1('b')  col 2('a')  col 3('d')  col 4('m')
 *        +-----------------------------------------------------------
 * row 0('m') |    0           1           2           3           2
 * row 1('b') |    0           0           1           2           3
 * row 2('a') |    0           0           0           1           2
 * row 3('d') |    0           0           0           0           1
 * row 4('m') |    0           0           0           0           0
 * 
 * Key Cell Walkthrough:
 * - (2, 3) "ad": 'a' != 'd' -> 1 + min(dp[3][3]=0, dp[2][2]=0) = 1
 * - (1, 3) "bad": 'b' != 'd' -> 1 + min(dp[2][3]=1, dp[1][2]=1) = 2
 * - (0, 4) "mbadm": 'm' == 'm' -> inherit diagonal dp[1][3] = 2!
 * 
 * Final Answer: dp[0][4] = 2 (e.g., "mbdadbm" or "mdbabdm").
 */
public class MinimumInsertionStepsToMakeAStringPalindrome {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Use two pointers (`leftIndex` and `rightIndex`) starting at the
     * outer ends of `inputString`. If the characters match, shrink both pointers
     * inward with 0 insertions; if they mismatch, branch into both single-insertion
     * choices and return the smaller total step count.
     * 
     * TIME COMPLEXITY REASONING: O(2^N)
     * - Let `N = inputString.length()`.
     * - Each recursive call reduces the substring length `(rightIndex - leftIndex + 1)`
     *   by at least 1 (by 2 on a match, or by 1 on a mismatch), giving a maximum
     *   recursion tree depth of `N`.
     * - Whenever outer characters mismatch, the call branches into 2 recursive
     *   sub-calls, producing up to O(2^N) recursive calls in the worst case
     *   (e.g., a string with all distinct characters like `"abcdef"`), with O(1)
     *   work per call.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No auxiliary heap data structures are allocated.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N)
     *   stack space.
     */
    public int minInsertionsRecursive(String inputString) {
        if (inputString == null || inputString.length() <= 1) {
            return 0;
        }

        int lastIndex = inputString.length() - 1;
        return solveRangeRecursive(inputString, 0, lastIndex);
    }

    /**
     * Recursive helper returning the minimum insertions needed to turn
     * `inputString[leftIndex ... rightIndex]` into a palindrome.
     */
    private int solveRangeRecursive(String inputString, int leftIndex, int rightIndex) {
        // BASE CASE: Single character (`leftIndex == rightIndex`) or empty range
        // (`leftIndex > rightIndex`) is already a palindrome; 0 insertions needed.
        if (leftIndex >= rightIndex) {
            return 0;
        }

        char leftChar = inputString.charAt(leftIndex);
        char rightChar = inputString.charAt(rightIndex);

        // CASE 1 (Match): Outer characters already mirror each other;
        // solve the inner substring `[leftIndex + 1 ... rightIndex - 1]` at 0 added cost.
        if (leftChar == rightChar) {
            int innerInsertions = solveRangeRecursive(inputString, leftIndex + 1, rightIndex - 1);
            return innerInsertions;
        }

        // CASE 2 (Mismatch): Try both single-insertion repairs:
        // Option A: Insert a twin of `leftChar` at the right end -> resolve `[leftIndex + 1 ... rightIndex]`
        int insertionsIfMatchLeft = solveRangeRecursive(inputString, leftIndex + 1, rightIndex);

        // Option B: Insert a twin of `rightChar` at the left end -> resolve `[leftIndex ... rightIndex - 1]`
        int insertionsIfMatchRight = solveRangeRecursive(inputString, leftIndex, rightIndex - 1);

        int cheaperSubproblem = Math.min(insertionsIfMatchLeft, insertionsIfMatchRight);
        return 1 + cheaperSubproblem;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different insertion sequences frequently arrive at the exact same
     * inner substring `[leftIndex ... rightIndex]`. Caching every solved
     * `(leftIndex, rightIndex)` pair in a 2D `memoTable` ensures each substring
     * range is computed at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are `N * (N + 1) / 2 = O(N^2)` valid `(leftIndex, rightIndex)`
     *   states where `0 <= leftIndex <= rightIndex < N`.
     * - Once computed, subsequent queries for `(leftIndex, rightIndex)` return
     *   from `memoTable` in O(1) time.
     * - Each state executes O(1) work (character comparison, at most two recursive
     *   lookups, and a `Math.min`) -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `memoTable` allocates an `N x N` primitive integer matrix -> O(N^2) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N)
     *   stack space, which is dominated by O(N^2).
     */
    public int minInsertionsMemo(String inputString) {
        if (inputString == null || inputString.length() <= 1) {
            return 0;
        }

        int stringLength = inputString.length();

        // memoTable[left][right] caches min insertions for `inputString[left ... right]`
        int[][] memoTable = new int[stringLength][stringLength];

        // Fill with -1 as the unvisited sentinel because 0 is a valid insertion count
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, -1);
        }

        return solveRangeMemo(inputString, 0, stringLength - 1, memoTable);
    }

    /**
     * Top-down memoized helper returning the minimum insertions for
     * `inputString[leftIndex ... rightIndex]`.
     */
    private int solveRangeMemo(
        String inputString,
        int leftIndex,
        int rightIndex,
        int[][] memoTable
    ) {
        if (leftIndex >= rightIndex) {
            return 0;
        }

        // Cache Hit: Return the already-computed result in O(1) time
        if (memoTable[leftIndex][rightIndex] != -1) {
            return memoTable[leftIndex][rightIndex];
        }

        char leftChar = inputString.charAt(leftIndex);
        char rightChar = inputString.charAt(rightIndex);
        int computedInsertions;

        if (leftChar == rightChar) {
            // Outer characters match: inherit the inner subproblem's result directly
            computedInsertions = solveRangeMemo(inputString, leftIndex + 1, rightIndex - 1, memoTable);
        } else {
            // Outer characters mismatch: pay 1 insertion and pick the cheaper sub-range
            int insertionsIfMatchLeft = solveRangeMemo(inputString, leftIndex + 1, rightIndex, memoTable);
            int insertionsIfMatchRight = solveRangeMemo(inputString, leftIndex, rightIndex - 1, memoTable);

            int cheaperSubproblem = Math.min(insertionsIfMatchLeft, insertionsIfMatchRight);
            computedInsertions = 1 + cheaperSubproblem;
        }

        // Store the result in `memoTable` before returning
        memoTable[leftIndex][rightIndex] = computedInsertions;
        return computedInsertions;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Build an `N x N` DP table iteratively without recursion stack overhead.
     * Because `dp[left][right]` depends on:
     *   - `dp[left + 1][right - 1]` (row below, column left)
     *   - `dp[left + 1][right]`     (row below, same column)
     *   - `dp[left][right - 1]`     (same row, column left)
     * we iterate `left` BACKWARD from `stringLength - 2` down to `0`, and `right`
     * FORWARD from `left + 1` up to `stringLength - 1`.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - The nested loops visit all `N * (N - 1) / 2` upper-triangular pairs
     *   `(left, right)` with `left < right`.
     * - Inside the inner loop, every operation (character lookup, equality check,
     *   `Math.min`, and array assignment) executes in O(1) time -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `dp` allocates a 2D primitive integer array of size `N x N` (~1 MB for
     *   N = 500) -> O(N^2) heap space.
     * - Recursion stack space is O(1).
     */
    public int minInsertionsTabulation2D(String inputString) {
        if (inputString == null || inputString.length() <= 1) {
            return 0;
        }

        int stringLength = inputString.length();

        // dp[left][right] = min insertions needed to make `inputString[left ... right]` a palindrome.
        // Diagonal entries `dp[i][i]` and lower-triangle entries `dp[i][j]` (i > j) remain 0 by default.
        int[][] dp = new int[stringLength][stringLength];

        // Iterate `left` backward so row `left + 1` is already finalized
        for (int left = stringLength - 2; left >= 0; left--) {
            char leftChar = inputString.charAt(left);

            // Iterate `right` forward so column `right - 1` is already finalized
            for (int right = left + 1; right < stringLength; right++) {
                char rightChar = inputString.charAt(right);

                if (leftChar == rightChar) {
                    // Characters match: inherit the bottom-left diagonal state
                    int innerSubproblemCost = dp[left + 1][right - 1];
                    dp[left][right] = innerSubproblemCost;
                } else {
                    // Characters mismatch: pay 1 insertion and take the cheaper neighbor
                    int dropLeftCost = dp[left + 1][right];
                    int dropRightCost = dp[left][right - 1];

                    dp[left][right] = 1 + Math.min(dropLeftCost, dropRightCost);
                }
            }
        }

        return dp[0][stringLength - 1];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 1D Rolling Array DP (L4/L5 Interview Target)
     * ========================================================================
     * Idea: In 2D Tabulation, computing row `left` ONLY reads values from row
     * `left + 1` and the newly computed cells to the left in the current row!
     * 
     * We collapse the `N x N` table into a SINGLE 1D array `rollingRow` of
     * length `N`, using a scalar variable `prevBottomLeftDiagonal` to preserve
     * `dp[left + 1][right - 1]` right before `rollingRow[right]` gets overwritten!
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Outer loop runs `N - 1` times; inner loop runs `N - left - 1` times,
     *   performing O(1) operations per pair -> `N * (N - 1) / 2` iterations
     *   -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `rollingRow` allocates a single 1D primitive `int[]` array of size `N`
     *   (2 KB for N = 500 — a 500x memory reduction over 2D DP).
     */
    public int minInsertionsSpaceOptimized(String inputString) {
        if (inputString == null || inputString.length() <= 1) {
            return 0;
        }

        int stringLength = inputString.length();

        // rollingRow[right] holds `dp[left][right]` for the current `left` row being computed.
        // Initially represents the bottom-most row (`left = stringLength - 1`), which is all 0s.
        int[] rollingRow = new int[stringLength];

        for (int left = stringLength - 2; left >= 0; left--) {
            char leftChar = inputString.charAt(left);

            // At the start of row `left` (where `right = left + 1`), the diagonal
            // `dp[left + 1][left]` represents an empty range (`left + 1 > left`), which is 0.
            int prevBottomLeftDiagonal = 0;

            for (int right = left + 1; right < stringLength; right++) {
                char rightChar = inputString.charAt(right);

                // Save `rollingRow[right]` BEFORE overwriting it; right now it holds
                // `dp[left + 1][right]` (cell directly below), and for `right + 1`
                // it becomes `prevBottomLeftDiagonal` (`dp[left + 1][right]`)!
                int costFromBelow = rollingRow[right];

                if (leftChar == rightChar) {
                    // Outer characters match: inherit the saved diagonal `dp[left + 1][right - 1]`
                    rollingRow[right] = prevBottomLeftDiagonal;
                } else {
                    // Outer characters mismatch: take min of below (`dp[left + 1][right]`)
                    // vs. left (`rollingRow[right - 1]`, already updated in this row pass)
                    int costFromLeft = rollingRow[right - 1];
                    rollingRow[right] = 1 + Math.min(costFromBelow, costFromLeft);
                }

                // Advance `prevBottomLeftDiagonal` for the next column `right + 1`
                prevBottomLeftDiagonal = costFromBelow;
            }
        }

        return rollingRow[stringLength - 1];
    }

    /**
     * ========================================================================
     * APPROACH 5: LCS Dual Reduction & Palindrome Reconstruction (L5 Follow-Up)
     * ========================================================================
     * Idea:
     *   1. Mathematical Identity:
     *      `minInsertions(s) = s.length() - LCS(s, reverse(s))`
     *      Any character included in the Longest Palindromic Subsequence (LPS)
     *      already has a symmetric counterpart and needs 0 insertions; every
     *      remaining character needs 1 matching insertion on the opposite side.
     *   2. Interview Follow-Up ("Construct one resulting palindrome string"):
     *      Using the completed 2D `dp` table from Approach 3, we can walk from
     *      `(0, stringLength - 1)` inward with two pointers (`left` and `right`)
     *      to build the actual minimum-insertion palindrome in O(N) time!
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Reversing the string takes O(N) time; running space-optimized LCS takes
     *   O(N^2) time; reconstructing the palindrome takes O(N^2) to build the
     *   DP table plus O(N) steps to assemble the output string -> O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N) for length calculation; O(N^2) for reconstruction.
     */
    public int minInsertionsViaLCS(String inputString) {
        if (inputString == null || inputString.length() <= 1) {
            return 0;
        }

        int stringLength = inputString.length();
        String reversedString = new StringBuilder(inputString).reverse().toString();

        // Compute Longest Palindromic Subsequence (LPS) length via 1D space-optimized LCS
        int[] rollingLcsRow = new int[stringLength + 1];

        for (int row = 1; row <= stringLength; row++) {
            char forwardChar = inputString.charAt(row - 1);
            int prevDiagonalLcs = 0;

            for (int col = 1; col <= stringLength; col++) {
                char backwardChar = reversedString.charAt(col - 1);
                int lcsFromAbove = rollingLcsRow[col];

                if (forwardChar == backwardChar) {
                    rollingLcsRow[col] = 1 + prevDiagonalLcs;
                } else {
                    rollingLcsRow[col] = Math.max(lcsFromAbove, rollingLcsRow[col - 1]);
                }

                prevDiagonalLcs = lcsFromAbove;
            }
        }

        int longestPalindromicSubseqLength = rollingLcsRow[stringLength];
        return stringLength - longestPalindromicSubseqLength;
    }

    /**
     * Follow-Up Helper: Reconstructs one valid palindrome of minimum length
     * by backtracking through the 2D `minInsertionsTabulation2D` table.
     */
    public String reconstructMinimumPalindrome(String inputString) {
        if (inputString == null || inputString.length() <= 1) {
            return (inputString == null) ? "" : inputString;
        }

        int stringLength = inputString.length();
        int[][] dp = new int[stringLength][stringLength];

        // Step 1: Populate the 2D DP table
        for (int left = stringLength - 2; left >= 0; left--) {
            char leftChar = inputString.charAt(left);
            for (int right = left + 1; right < stringLength; right++) {
                char rightChar = inputString.charAt(right);
                if (leftChar == rightChar) {
                    dp[left][right] = dp[left + 1][right - 1];
                } else {
                    dp[left][right] = 1 + Math.min(dp[left + 1][right], dp[left][right - 1]);
                }
            }
        }

        // Step 2: Walk inward from `(0, stringLength - 1)` building left and right halves
        int finalPalindromeLength = stringLength + dp[0][stringLength - 1];
        char[] palindromeChars = new char[finalPalindromeLength];

        int srcLeft = 0;
        int srcRight = stringLength - 1;
        int destLeft = 0;
        int destRight = finalPalindromeLength - 1;

        while (srcLeft <= srcRight) {
            if (srcLeft == srcRight) {
                // Middle character of an odd-length palindrome
                palindromeChars[destLeft] = inputString.charAt(srcLeft);
                break;
            }

            char leftChar = inputString.charAt(srcLeft);
            char rightChar = inputString.charAt(srcRight);

            if (leftChar == rightChar) {
                // Characters already match: place at both ends and shrink inward
                palindromeChars[destLeft++] = leftChar;
                palindromeChars[destRight--] = rightChar;
                srcLeft++;
                srcRight--;
            } else if (dp[srcLeft + 1][srcRight] <= dp[srcLeft][srcRight - 1]) {
                // Optimal move inserted a twin of `leftChar` on the right
                palindromeChars[destLeft++] = leftChar;
                palindromeChars[destRight--] = leftChar;
                srcLeft++;
            } else {
                // Optimal move inserted a twin of `rightChar` on the left
                palindromeChars[destLeft++] = rightChar;
                palindromeChars[destRight--] = rightChar;
                srcRight--;
            }
        }

        return new String(palindromeChars);
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new MinimumInsertionStepsToMakeAStringPalindrome();

        record TestCase(String s, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase("zzazz", 0),           // Example 1: already a palindrome
            new TestCase("mbadm", 2),           // Example 2: outer 'm's match, inner "bad" needs 2
            new TestCase("leetcode", 5),        // Example 3: "leetcodocteel"
            new TestCase("a", 0),               // Edge case: single character
            new TestCase("ab", 1),              // Two distinct characters -> "aba" or "bab"
            new TestCase("abcda", 2),           // Outer match + asymmetric interior
            new TestCase("zjveiiwvc", 5)        // General mixed string
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Input    : \"" + tc.s + "\"");
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential O(2^N) blowup on longer strings
            if (tc.s.length() <= 15) {
                System.out.println("Recursive (Brute)  : " + solver.minInsertionsRecursive(tc.s));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 15)");
            }

            System.out.println("Memoization        : " + solver.minInsertionsMemo(tc.s));
            System.out.println("Tabulation 2D      : " + solver.minInsertionsTabulation2D(tc.s));
            System.out.println("Space Optimized 1D : " + solver.minInsertionsSpaceOptimized(tc.s));
            System.out.println("Via LCS Reduction  : " + solver.minInsertionsViaLCS(tc.s));
            System.out.println("Built Palindrome   : \"" + solver.reconstructMinimumPalindrome(tc.s) + "\"");
            System.out.println();
        }
    }
}











































import java.util.Arrays;

public class MinimumInsertionStepsToMakePalindrome {

    /*
     * LeetCode 1312:
     * Minimum Insertion Steps to Make a String Palindrome
     *
     * We can solve this using:
     *
     * 1. Pure recursion
     * 2. Top-down memoization
     * 3. Bottom-up interval DP
     * 4. Space-optimized interval DP
     * 5. Longest Palindromic Subsequence (LPS) transformation
     *
     * Recommended approach:
     * Space-optimized interval DP or LPS transformation.
     *
     * Time:  O(n^2)
     * Space: O(n)
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================
    //
    // Time Complexity:  Exponential
    // Space Complexity: O(n) recursion stack
    //
    // STATE:
    //
    // solve(leftIndex, rightIndex)
    //
    // Returns the minimum insertions needed to make
    // s[leftIndex ... rightIndex] a palindrome.
    //
    // BASE CASES:
    //
    // leftIndex >= rightIndex
    //
    // Empty substring or single character:
    // already a palindrome, so 0 insertions.
    //
    // TRANSITIONS:
    //
    // If boundary characters match:
    //
    // solve(leftIndex + 1, rightIndex - 1)
    //
    // Otherwise:
    //
    // 1 + min(
    //     solve(leftIndex + 1, rightIndex),
    //     solve(leftIndex, rightIndex - 1)
    // )
    //
    // WHY +1?
    //
    // When boundary characters differ, we must insert
    // at least one character to match one of them.
    //
    // We then solve the smaller remaining substring.

    public static int minInsertionsRecursion(String s) {

        return solveRecursion(s, 0, s.length() - 1);
    }

    private static int solveRecursion(
            String s,
            int leftIndex,
            int rightIndex) {

        // Empty substring or single character.
        if (leftIndex >= rightIndex) {
            return 0;
        }

        // Matching boundary characters can be kept
        // as the outer pair of the palindrome.
        if (s.charAt(leftIndex) == s.charAt(rightIndex)) {

            return solveRecursion(
                    s,
                    leftIndex + 1,
                    rightIndex - 1
            );
        }

        // Option 1:
        // Insert a copy of the left character at the right end.
        //
        // Remaining problem:
        // s[leftIndex + 1 ... rightIndex]

        int insertMatchingLeftCharacter =
                1 + solveRecursion(
                        s,
                        leftIndex + 1,
                        rightIndex
                );


        // Option 2:
        // Insert a copy of the right character at the left end.
        //
        // Remaining problem:
        // s[leftIndex ... rightIndex - 1]

        int insertMatchingRightCharacter =
                1 + solveRecursion(
                        s,
                        leftIndex,
                        rightIndex - 1
                );

        return Math.min(
                insertMatchingLeftCharacter,
                insertMatchingRightCharacter
        );
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2) memo + O(n) recursion stack
    //
    // There are only O(n^2) distinct substring states.
    //
    // memo[leftIndex][rightIndex]
    //
    // Stores the minimum insertions required to make
    // s[leftIndex ... rightIndex] a palindrome.
    //
    // We use -1 to indicate that a state has not been computed.
    //
    // Valid answers are always >= 0, so -1 is safe.

    public static int minInsertionsMemoization(String s) {

        int stringLength = s.length();

        int[][] memo = new int[stringLength][stringLength];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemoization(
                s,
                0,
                stringLength - 1,
                memo
        );
    }

    private static int solveMemoization(
            String s,
            int leftIndex,
            int rightIndex,
            int[][] memo) {

        if (leftIndex >= rightIndex) {
            return 0;
        }

        // Return cached answer if already computed.
        if (memo[leftIndex][rightIndex] != -1) {
            return memo[leftIndex][rightIndex];
        }

        int minimumInsertions;

        // If both boundary characters match,
        // solve only the inner substring.
        if (s.charAt(leftIndex) == s.charAt(rightIndex)) {

            minimumInsertions = solveMemoization(
                    s,
                    leftIndex + 1,
                    rightIndex - 1,
                    memo
            );

        } else {

            // Insert a copy of the left character at the end.
            int insertMatchingLeftCharacter =
                    1 + solveMemoization(
                            s,
                            leftIndex + 1,
                            rightIndex,
                            memo
                    );

            // Insert a copy of the right character at the beginning.
            int insertMatchingRightCharacter =
                    1 + solveMemoization(
                            s,
                            leftIndex,
                            rightIndex - 1,
                            memo
                    );

            minimumInsertions = Math.min(
                    insertMatchingLeftCharacter,
                    insertMatchingRightCharacter
            );
        }

        memo[leftIndex][rightIndex] = minimumInsertions;

        return minimumInsertions;
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP TABULATION
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2)
    //
    // STATE:
    //
    // dp[leftIndex][rightIndex]
    //
    // Minimum insertions required to make
    // s[leftIndex ... rightIndex] a palindrome.
    //
    // BASE CASE:
    //
    // Single character substring:
    //
    // dp[i][i] = 0
    //
    // Empty substring is also considered to require 0 insertions.
    //
    // ITERATION ORDER:
    //
    // leftIndex moves from right to left.
    // rightIndex moves from leftIndex + 1 to right.
    //
    // This ensures smaller substrings are solved first.
    //
    // For example, when calculating dp[1][4],
    // we already know:
    //
    // dp[2][4]
    // dp[1][3]
    // dp[2][3]

    public static int minInsertionsTabulation(String s) {

        int stringLength = s.length();

        int[][] dp = new int[stringLength][stringLength];

        // Single-character substrings are already palindromes.
        //
        // Java initializes dp[i][i] to 0 automatically.

        for (int leftIndex = stringLength - 2;
             leftIndex >= 0;
             leftIndex--) {

            for (int rightIndex = leftIndex + 1;
                 rightIndex < stringLength;
                 rightIndex++) {

                // If boundary characters match,
                // no insertion is needed for these two characters.
                if (s.charAt(leftIndex) == s.charAt(rightIndex)) {

                    dp[leftIndex][rightIndex] =
                            dp[leftIndex + 1][rightIndex - 1];

                } else {

                    // Insert a matching copy of the left character.
                    int insertMatchingLeftCharacter =
                            1 + dp[leftIndex + 1][rightIndex];

                    // Insert a matching copy of the right character.
                    int insertMatchingRightCharacter =
                            1 + dp[leftIndex][rightIndex - 1];

                    dp[leftIndex][rightIndex] = Math.min(
                            insertMatchingLeftCharacter,
                            insertMatchingRightCharacter
                    );
                }
            }
        }

        // The answer for the entire string.
        return dp[0][stringLength - 1];
    }


    // ============================================================
    // APPROACH 4: SPACE-OPTIMIZED INTERVAL DP
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n)
    //
    // We compress the 2D DP table into a single array.
    //
    // dp[rightIndex] represents the previous row's state:
    //
    // dp[leftIndex + 1][rightIndex]
    //
    // While processing the current leftIndex,
    // we update dp[rightIndex] from left to right.
    //
    // Before overwriting dp[rightIndex], it contains:
    //
    // dp[leftIndex + 1][rightIndex]
    //
    // The value dp[rightIndex - 1] has already been updated
    // for the current leftIndex and represents:
    //
    // dp[leftIndex][rightIndex - 1]
    //
    // We also preserve the previous diagonal using:
    //
    // diagonal = dp[leftIndex + 1][rightIndex - 1]
    //
    // This is the state needed when the boundary characters match.

    public static int minInsertionsSpaceOptimized(String s) {

        int stringLength = s.length();

        int[] dp = new int[stringLength];

        // Process left boundary from right to left.
        for (int leftIndex = stringLength - 2;
             leftIndex >= 0;
             leftIndex--) {

            // Before processing rightIndex = leftIndex + 1,
            // the diagonal state corresponds to the empty
            // substring between the two boundary characters.
            //
            // Empty substring requires 0 insertions.
            int diagonal = 0;

            // Process right boundary from left to right.
            for (int rightIndex = leftIndex + 1;
                 rightIndex < stringLength;
                 rightIndex++) {

                // Save the previous row's value before overwriting.
                //
                // Before update:
                // dp[rightIndex] = dp[leftIndex + 1][rightIndex]
                int previousRowSameColumn = dp[rightIndex];

                if (s.charAt(leftIndex) == s.charAt(rightIndex)) {

                    // Matching boundaries:
                    //
                    // dp[leftIndex][rightIndex]
                    //     = dp[leftIndex + 1][rightIndex - 1]
                    //
                    // The diagonal variable holds this value.

                    dp[rightIndex] = diagonal;

                } else {

                    // Mismatch:
                    //
                    // Insert a copy of left character:
                    // 1 + dp[leftIndex + 1][rightIndex]
                    //
                    // Insert a copy of right character:
                    // 1 + dp[leftIndex][rightIndex - 1]

                    int insertMatchingLeftCharacter =
                            1 + previousRowSameColumn;

                    int insertMatchingRightCharacter =
                            1 + dp[rightIndex - 1];

                    dp[rightIndex] = Math.min(
                            insertMatchingLeftCharacter,
                            insertMatchingRightCharacter
                    );
                }

                // Move the diagonal forward.
                //
                // For the next rightIndex, the old
                // dp[leftIndex + 1][rightIndex] becomes
                // the required diagonal state.
                diagonal = previousRowSameColumn;
            }
        }

        // After processing leftIndex = 0,
        // dp[stringLength - 1] contains the answer.
        return dp[stringLength - 1];
    }


    // ============================================================
    // APPROACH 5: LONGEST PALINDROMIC SUBSEQUENCE
    // ============================================================
    //
    // Minimum Insertions = String Length - LPS Length
    //
    // Why?
    //
    // We can preserve a longest palindromic subsequence
    // already present in the string.
    //
    // Every character not in that subsequence can be matched
    // by inserting a corresponding character on the opposite side.
    //
    // Therefore, the number of insertions required is exactly
    // the number of characters outside the LPS.
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n)

    public static int minInsertionsUsingLPS(String s) {

        int stringLength = s.length();

        int longestPalindromicSubsequenceLength =
                longestPalindromicSubsequenceSpaceOptimized(s);

        return stringLength - longestPalindromicSubsequenceLength;
    }


    // ============================================================
    // SPACE-OPTIMIZED LONGEST PALINDROMIC SUBSEQUENCE
    // ============================================================
    //
    // dp[rightIndex] represents the LPS length of
    // s[leftIndex ... rightIndex].
    //
    // When characters match:
    //
    // LPS = 2 + LPS of inner substring
    //
    // When they don't match:
    //
    // LPS = max(
    //     LPS after removing left character,
    //     LPS after removing right character
    // )
    //
    // diagonal stores the old dp[leftIndex + 1][rightIndex - 1].
    //
    // This is the same interval-DP compression technique
    // used in the earlier Longest Palindromic Subsequence problem.

    public static int longestPalindromicSubsequenceSpaceOptimized(
            String s) {

        int stringLength = s.length();

        int[] dp = new int[stringLength];

        // A single character is a palindrome of length 1.
        Arrays.fill(dp, 1);

        for (int leftIndex = stringLength - 2;
             leftIndex >= 0;
             leftIndex--) {

            // Empty inner substring has LPS length 0.
            int diagonal = 0;

            for (int rightIndex = leftIndex + 1;
                 rightIndex < stringLength;
                 rightIndex++) {

                // Preserve the old state:
                //
                // dp[leftIndex + 1][rightIndex]
                int previousRowSameColumn = dp[rightIndex];

                if (s.charAt(leftIndex) == s.charAt(rightIndex)) {

                    // Matching boundary characters
                    // can both be included in the palindrome.
                    dp[rightIndex] = 2 + diagonal;

                } else {

                    // Either exclude the left character
                    // or exclude the right character.
                    dp[rightIndex] = Math.max(
                            previousRowSameColumn,
                            dp[rightIndex - 1]
                    );
                }

                // Update diagonal for the next rightIndex.
                diagonal = previousRowSameColumn;
            }
        }

        return dp[stringLength - 1];
    }


    // ============================================================
    // MAIN METHOD FOR LOCAL TESTING
    // ============================================================

    public static void main(String[] args) {

        System.out.println(
                minInsertionsSpaceOptimized("zzazz")
        ); // 0

        System.out.println(
                minInsertionsSpaceOptimized("mbadm")
        ); // 2

        System.out.println(
                minInsertionsSpaceOptimized("leetcode")
        ); // 5

        System.out.println(
                minInsertionsUsingLPS("mbadm")
        ); // 2
    }
}


















































import java.util.Arrays;

class MinInsertionsForPalindrome {

    public int minInsertions(String s) {
        int n = s.length();
        int[][] memo = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(memo[i], -1);
        }
        return helper(s, 0, s.length() - 1, memo);
    }

    private int helper(String s, int start, int end, int[][] memo) {
        if (start >= end) {
            return 0;
        }
        if (memo[start][end] != -1) {
            return memo[start][end];
        }
        if (s.charAt(start) == s.charAt(end)) {
            memo[start][end] = helper(s, start + 1, end - 1, memo);
        } else {
            memo[start][end] = Math.min(
                    1 + helper(s, start + 1, end, memo),
                    1 + helper(s, start, end - 1, memo));
        }
        return memo[start][end];
    }

}

class MinInsertionsToPalindrome2 {

    public int minInsertions(String s) {
        int n = s.length();
        // Reverse of the original string
        String rev = new StringBuilder(s).reverse().toString();

        // LCS between s and reversed s = Longest Palindromic Subsequence
        return n - longestCommonSubsequence(s, rev);
    }

    private int longestCommonSubsequence(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];

        // Standard LCS DP table fill
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        return dp[m][n];
    }

}

class MinInsertionsToPalindrome3 {

    public int minInsertions(String s) {
        int n = s.length();
        int[][] dp = new int[n][n];

        // dp[i][j] = minimum insertions to make s[i..j] a palindrome
        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                if (s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = dp[i + 1][j - 1]; // no insertion needed
                } else {
                    dp[i][j] = Math.min(dp[i + 1][j], dp[i][j - 1]) + 1;
                }
            }
        }

        return dp[0][n - 1];
    }

}
