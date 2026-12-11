import java.util.Arrays;

public class LongestPalindromicSubsequence {

    /*
     * LeetCode 516: Longest Palindromic Subsequence
     *
     * Pattern:
     *   Interval DP
     *   Recursion on left and right boundaries
     *
     * Goal:
     *   Find the maximum length of a palindromic subsequence.
     *
     * A subsequence preserves relative order, but characters
     * do not need to be contiguous.
     *
     * Approaches:
     *   1. Pure Recursion
     *   2. Top-Down DP (Memoization)
     *   3. Bottom-Up DP (2D Tabulation)
     *   4. Bottom-Up DP (1D Space Optimization)
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public static int longestPalindromeSubseqRecursive(String s) {

        if (s == null || s.length() == 0) {
            return 0;
        }

        return solveRecursive(s, 0, s.length() - 1);
    }

    /*
     * State:
     *
     * solveRecursive(s, left, right)
     *
     * Returns the length of the longest palindromic subsequence
     * within the interval s[left ... right].
     *
     * We make decisions based on the two boundary characters.
     */

    private static int solveRecursive(String s, int left, int right) {

        // BASE CASE 1:
        //
        // If left > right, the interval is empty.
        // No characters remain, so the answer is 0.
        if (left > right) {
            return 0;
        }

        // BASE CASE 2:
        //
        // If left == right, exactly one character remains.
        //
        // A single character is always a palindrome.
        // Its length is 1.
        if (left == right) {
            return 1;
        }

        // CASE 1: BOUNDARY CHARACTERS MATCH
        //
        // If the first and last characters match,
        // we can use both as the outer boundaries
        // of a palindromic subsequence.
        //
        // Example:
        //
        //   b c a c b
        //   ^       ^
        //   b       b
        //
        // The two matching b characters contribute 2.
        // We then solve the inner interval.
        //
        // Recurrence:
        //
        // LPS(left, right)
        //     = 2 + LPS(left + 1, right - 1)
        //
        if (s.charAt(left) == s.charAt(right)) {

            return 2 + solveRecursive(
                    s,
                    left + 1,
                    right - 1
            );
        }

        // CASE 2: BOUNDARY CHARACTERS DO NOT MATCH
        //
        // We cannot use both boundary characters
        // as the two ends of the same palindrome.
        //
        // Therefore, we explore two possibilities:
        //
        // 1. Discard the left character.
        // 2. Discard the right character.
        //
        // Recurrence:
        //
        // LPS(left, right)
        //     = max(
        //           LPS(left + 1, right),
        //           LPS(left, right - 1)
        //       )

        // Option 1: Ignore the left character.
        int dropLeft = solveRecursive(
                s,
                left + 1,
                right
        );

        // Option 2: Ignore the right character.
        int dropRight = solveRecursive(
                s,
                left,
                right - 1
        );

        // Return the better result.
        return Math.max(dropLeft, dropRight);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // ============================================================

    public static int longestPalindromeSubseqMemoization(String s) {

        if (s == null || s.length() == 0) {
            return 0;
        }

        int length = s.length();

        /*
         * memo[left][right]
         *
         * Stores the LPS length for the interval s[left ... right].
         *
         * -1 means the state has not yet been calculated.
         *
         * We only need states where left <= right.
         */

        int[][] memo = new int[length][length];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemoized(s, 0, length - 1, memo);
    }

    private static int solveMemoized(
            String s,
            int left,
            int right,
            int[][] memo) {

        // Empty interval.
        if (left > right) {
            return 0;
        }

        // Single character.
        if (left == right) {
            return 1;
        }

        // Return the cached answer if this interval
        // has already been solved.
        if (memo[left][right] != -1) {
            return memo[left][right];
        }

        int result;

        // Matching boundary characters.
        if (s.charAt(left) == s.charAt(right)) {

            result = 2 + solveMemoized(
                    s,
                    left + 1,
                    right - 1,
                    memo
            );

        } else {

            // Option 1: Drop left.
            int dropLeft = solveMemoized(
                    s,
                    left + 1,
                    right,
                    memo
            );

            // Option 2: Drop right.
            int dropRight = solveMemoized(
                    s,
                    left,
                    right - 1,
                    memo
            );

            result = Math.max(dropLeft, dropRight);
        }

        // Cache the answer for this interval.
        memo[left][right] = result;

        return result;
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP (2D TABULATION)
    // ============================================================

    public static int longestPalindromeSubseqTabulation(String s) {

        if (s == null || s.length() == 0) {
            return 0;
        }

        int length = s.length();

        /*
         * dp[left][right]
         *
         * Represents:
         *
         * The length of the longest palindromic subsequence
         * within s[left ... right].
         *
         * IMPORTANT:
         *
         * This is an interval DP.
         *
         * We solve smaller intervals first and then use
         * their results to solve larger intervals.
         */

        int[][] dp = new int[length][length];

        // BASE CASE:
        //
        // Every single character is a palindrome of length 1.
        //
        // dp[i][i] = 1
        //
        // These states represent intervals of length 1.
        for (int i = 0; i < length; i++) {
            dp[i][i] = 1;
        }

        /*
         * INTERVAL LENGTH
         *
         * Start with intervals of length 2.
         * Then solve length 3, 4, 5, and so on.
         *
         * Why?
         *
         * dp[left][right] depends on:
         *
         *   dp[left + 1][right - 1]  // shorter inner interval
         *   dp[left + 1][right]      // interval shorter by 1
         *   dp[left][right - 1]      // interval shorter by 1
         *
         * Therefore, all smaller intervals must be solved first.
         */

        for (int intervalLength = 2;
             intervalLength <= length;
             intervalLength++) {

            // Generate every interval of this length.
            //
            // Example for intervalLength = 3:
            //
            // [0, 2]
            // [1, 3]
            // [2, 4]
            //
            // right = left + intervalLength - 1
            for (int left = 0;
                 left + intervalLength <= length;
                 left++) {

                int right = left + intervalLength - 1;

                // CASE 1: Boundary characters match.
                if (s.charAt(left) == s.charAt(right)) {

                    /*
                     * Both boundary characters contribute 2.
                     *
                     * The remaining answer comes from
                     * the inner interval.
                     *
                     * If intervalLength == 2:
                     *
                     * left + 1 > right - 1
                     *
                     * The inner interval is empty.
                     *
                     * Its contribution is 0.
                     *
                     * We handle this naturally because
                     * dp[left + 1][right - 1] would not
                     * represent a valid interval.
                     */

                    if (intervalLength == 2) {
                        dp[left][right] = 2;
                    } else {
                        dp[left][right] =
                                2 + dp[left + 1][right - 1];
                    }

                } else {

                    /*
                     * CASE 2: Boundary characters differ.
                     *
                     * Option 1:
                     *   Drop left.
                     *
                     * Option 2:
                     *   Drop right.
                     *
                     * Take the maximum.
                     */

                    int dropLeft = dp[left + 1][right];

                    int dropRight = dp[left][right - 1];

                    dp[left][right] =
                            Math.max(dropLeft, dropRight);
                }
            }
        }

        // The entire string is the interval [0 ... length - 1].
        return dp[0][length - 1];
    }


    // ============================================================
    // APPROACH 4: BOTTOM-UP DP (1D SPACE OPTIMIZATION)
    // ============================================================

    public static int longestPalindromeSubseqSpaceOptimized(String s) {

        if (s == null || s.length() == 0) {
            return 0;
        }

        int length = s.length();

        /*
         * dp[right]
         *
         * During the iteration for a fixed left boundary,
         * dp[right] represents the LPS length of:
         *
         *   s[left ... right]
         *
         * We process left from right to left.
         *
         * Why?
         *
         * The recurrence depends on:
         *
         *   dp[right]     -> previous row: dp[left + 1][right]
         *   dp[right - 1] -> current row:  dp[left][right - 1]
         *   diagonal      -> previous row: dp[left + 1][right - 1]
         *
         * We can preserve the diagonal using one variable.
         */

        int[] dp = new int[length];

        // Start with left at the final character.
        //
        // A single character has LPS length 1.
        dp[length - 1] = 1;

        // Process left boundary from right to left.
        for (int left = length - 2; left >= 0; left--) {

            // Every single-character interval is length 1.
            dp[left] = 1;

            /*
             * diagonal stores the OLD value of:
             *
             * dp[right - 1]
             *
             * Before updating dp[right], this is equivalent to:
             *
             * dp[left + 1][right - 1]
             *
             * Initially, for right = left + 1,
             * the inner interval is empty, so diagonal = 0.
             */

            int diagonal = 0;

            // Process right boundary from left to right.
            for (int right = left + 1;
                 right < length;
                 right++) {

                // Preserve the previous-row value before overwriting.
                int previousRowValue = dp[right];

                // Matching boundaries.
                if (s.charAt(left) == s.charAt(right)) {

                    // The two boundary characters contribute 2.
                    // diagonal is the old inner-interval result.
                    dp[right] = 2 + diagonal;

                } else {

                    /*
                     * dp[right] before update:
                     *   dp[left + 1][right]
                     *
                     * dp[right - 1] after its update:
                     *   dp[left][right - 1]
                     *
                     * Take the maximum of these two possibilities.
                     */

                    dp[right] = Math.max(
                            dp[right],
                            dp[right - 1]
                    );
                }

                // Move the diagonal forward.
                //
                // The old dp[right] becomes the inner-interval
                // value needed for the next right boundary.
                diagonal = previousRowValue;
            }
        }

        // dp[length - 1] represents the entire string.
        return dp[length - 1];
    }


    // ============================================================
    // MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        String s = "bbabcbcab";

        System.out.println(
                "Recursion: " +
                longestPalindromeSubseqRecursive(s)
        );

        System.out.println(
                "Memoization: " +
                longestPalindromeSubseqMemoization(s)
        );

        System.out.println(
                "Tabulation: " +
                longestPalindromeSubseqTabulation(s)
        );

        System.out.println(
                "Space Optimized: " +
                longestPalindromeSubseqSpaceOptimized(s)
        );

        // Expected output:
        //
        // Recursion: 7
        // Memoization: 7
        // Tabulation: 7
        // Space Optimized: 7
    }
}
















































class LongestPalindromicSubsequence {

    public int longestPalindromeSubseq(String s) {
        int n = s.length();
        int[][] dp = new int[n][n];
        return helper(s, 0, n - 1, dp);
    }

    private int helper(String s, int left, int right, int[][] dp) {
        if (left > right)
            return 0;
        if (left == right)
            return 1;
        if (dp[left][right] != 0)
            return dp[left][right];
        if (s.charAt(left) == s.charAt(right)) {
            dp[left][right] = 2 + helper(s, left + 1, right - 1, dp);
        } else {
            dp[left][right] = Math.max(
                    helper(s, left + 1, right, dp),
                    helper(s, left, right - 1, dp));
        }
        return dp[left][right];
    }

}

class LongestPalindromicSubsequence2 {

    public int longestPalindromeSubseq(String s) {
        int n = s.length();

        // dp[i][j] will store the length of the longest palindromic subsequence in
        // s[i..j]
        int[][] dp = new int[n][n];

        // Every single character is a palindrome of length 1
        for (int i = 0; i < n; i++) {
            dp[i][i] = 1;
        }

        // Fill the table for substrings of length 2 to n
        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1; // endpoint of substring

                if (s.charAt(i) == s.charAt(j)) {
                    if (len == 2) {
                        dp[i][j] = 2; // e.g., "aa"
                    } else {
                        dp[i][j] = dp[i + 1][j - 1] + 2;
                    }
                } else {
                    // Take the max by excluding either end
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j - 1]);
                }
            }
        }

        // Final result: longest palindromic subsequence from s[0..n-1]
        return dp[0][n - 1];
    }

}
