import java.util.Arrays;

class DistinctSubsequences {

    /*
     * ============================================================
     * PROBLEM: DISTINCT SUBSEQUENCES (LeetCode 115)
     * ============================================================
     *
     * Given two strings s and t, return the number of distinct
     * subsequences of s that equal t.
     *
     * A subsequence is formed by deleting zero or more characters
     * without changing the relative order of remaining characters.
     *
     * Example:
     *
     * s = "rabbbit"
     * t = "rabbit"
     *
     * Output = 3
     *
     * Three different ways to select characters from s form t.
     *
     * ------------------------------------------------------------
     * CORE DP IDEA
     * ------------------------------------------------------------
     *
     * We process characters from source string s and target string t.
     *
     * If s[i] == t[j], we have TWO choices:
     *
     * 1. MATCH:
     *    Use s[i] to match t[j].
     *    Move both pointers forward.
     *
     *    helper(s, t, i + 1, j + 1)
     *
     * 2. SKIP:
     *    Ignore s[i].
     *    Try to match t[j] using later characters of s.
     *
     *    helper(s, t, i + 1, j)
     *
     * Therefore:
     *
     * helper(i, j) =
     *     helper(i + 1, j + 1) + helper(i + 1, j)
     *
     * If s[i] != t[j], we cannot match these characters.
     * We must skip s[i].
     *
     * helper(i, j) = helper(i + 1, j)
     *
     * ------------------------------------------------------------
     * BASE CASES
     * ------------------------------------------------------------
     *
     * CASE 1: Target string is completely matched.
     *
     * If j == t.length(), we have successfully formed t.
     *
     * There is exactly ONE way to form an empty remaining target:
     * select nothing more.
     *
     * Return 1.
     *
     * CASE 2: Source string is exhausted before target.
     *
     * If i == s.length() but j < t.length(), some target characters
     * are still unmatched.
     *
     * We cannot form the remaining target.
     *
     * Return 0.
     *
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * State:
     *
     * helper(i, j) = number of ways to form t[j...] using s[i...]
     *
     * We explore every possible match/skip decision.
     *
     * This approach is easy to understand but recomputes many
     * identical subproblems.
     *
     * Time Complexity:
     * O(2^(m+n)) upper bound for the recursion tree.
     *
     * More tightly, the number of branches is bounded by the
     * possible skip/match decisions over source positions.
     * A loose exponential upper bound is sufficient to describe
     * the non-memoized recursion.
     *
     * Space Complexity:
     * O(m+n) recursion stack in the worst case.
     *
     * No DP table is allocated.
     */

    public int numDistinctRecursive(String s, String t) {

        int sourceLength = s.length();
        int targetLength = t.length();

        return helperRecursive(
                s,
                t,
                0,
                0,
                sourceLength,
                targetLength
        );
    }

    private int helperRecursive(
            String s,
            String t,
            int sourceIndex,
            int targetIndex,
            int sourceLength,
            int targetLength
    ) {

        // Base case 1:
        // We matched every character of the target.
        //
        // This represents one valid way to form t.
        if (targetIndex == targetLength) {
            return 1;
        }

        // Base case 2:
        // Source is exhausted, but target still has characters.
        //
        // We cannot form the remaining target.
        if (sourceIndex == sourceLength) {
            return 0;
        }

        // If current characters match, we have two choices:
        //
        // Choice 1: Match these characters.
        // Advance both source and target pointers.
        //
        // Choice 2: Skip the source character.
        // Advance only the source pointer.
        if (s.charAt(sourceIndex) == t.charAt(targetIndex)) {

            int matchCurrentCharacters = helperRecursive(
                    s,
                    t,
                    sourceIndex + 1,
                    targetIndex + 1,
                    sourceLength,
                    targetLength
            );

            int skipCurrentSourceCharacter = helperRecursive(
                    s,
                    t,
                    sourceIndex + 1,
                    targetIndex,
                    sourceLength,
                    targetLength
            );

            // Both choices represent independent ways to form t.
            return matchCurrentCharacters + skipCurrentSourceCharacter;
        }

        // Characters do not match.
        //
        // We cannot use s[sourceIndex] to match t[targetIndex].
        // Skip the source character and try again.
        return helperRecursive(
                s,
                t,
                sourceIndex + 1,
                targetIndex,
                sourceLength,
                targetLength
        );
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
     * ============================================================
     *
     * The recursive solution may reach the same state multiple times.
     *
     * For example:
     *
     * helper(3, 2)
     *
     * might be called from multiple different match/skip paths.
     *
     * But the answer for helper(3, 2) is always the same:
     *
     * Number of ways to form t[2...] using s[3...]
     *
     * Therefore, calculate each state only once and cache its answer.
     *
     * DP STATE:
     *
     * memo[i][j] =
     * Number of ways to form t[j...] using s[i...]
     *
     * DIMENSIONS:
     *
     * sourceLength + 1
     * targetLength + 1
     *
     * The extra row and column represent exhausted strings.
     *
     * INITIALIZATION:
     *
     * memo[i][j] = -1 means the state has not been calculated.
     *
     * We use -1 because valid answers are non-negative.
     *
     * TIME COMPLEXITY:
     * O(m * n)
     *
     * There are O(m * n) states.
     * Each state performs O(1) work apart from recursive calls
     * to other states, which are cached.
     *
     * SPACE COMPLEXITY:
     * O(m * n) memoization table
     * O(m + n) recursion stack
     *
     * Total: O(m * n)
     */

    public int numDistinctMemoization(String s, String t) {

        int sourceLength = s.length();
        int targetLength = t.length();

        // memo[sourceIndex][targetIndex] stores the number of ways
        // to form the remaining target using the remaining source.
        int[][] memo = new int[sourceLength + 1][targetLength + 1];

        // -1 indicates that this state has not been computed yet.
        for (int sourceIndex = 0; sourceIndex <= sourceLength; sourceIndex++) {
            Arrays.fill(memo[sourceIndex], -1);
        }

        return helperMemoization(
                s,
                t,
                0,
                0,
                sourceLength,
                targetLength,
                memo
        );
    }

    private int helperMemoization(
            String s,
            String t,
            int sourceIndex,
            int targetIndex,
            int sourceLength,
            int targetLength,
            int[][] memo
    ) {

        // Base case 1:
        // Target is completely matched.
        //
        // Return 1 because we have found one valid way.
        if (targetIndex == targetLength) {
            return 1;
        }

        // Base case 2:
        // Source is exhausted while target remains unmatched.
        //
        // Return 0 because no valid subsequence exists.
        if (sourceIndex == sourceLength) {
            return 0;
        }

        // If this state has already been calculated,
        // reuse its answer instead of exploring it again.
        if (memo[sourceIndex][targetIndex] != -1) {
            return memo[sourceIndex][targetIndex];
        }

        // Current source and target characters match.
        //
        // We can either:
        //
        // 1. Match them.
        // 2. Skip the source character.
        if (s.charAt(sourceIndex) == t.charAt(targetIndex)) {

            int matchCurrentCharacters = helperMemoization(
                    s,
                    t,
                    sourceIndex + 1,
                    targetIndex + 1,
                    sourceLength,
                    targetLength,
                    memo
            );

            int skipCurrentSourceCharacter = helperMemoization(
                    s,
                    t,
                    sourceIndex + 1,
                    targetIndex,
                    sourceLength,
                    targetLength,
                    memo
            );

            // Store the sum of both independent possibilities.
            memo[sourceIndex][targetIndex] =
                    matchCurrentCharacters + skipCurrentSourceCharacter;

        } else {

            // Characters do not match.
            //
            // Only option: skip the current source character.
            memo[sourceIndex][targetIndex] = helperMemoization(
                    s,
                    t,
                    sourceIndex + 1,
                    targetIndex,
                    sourceLength,
                    targetLength,
                    memo
            );
        }

        // Return the computed and cached answer.
        return memo[sourceIndex][targetIndex];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * Instead of solving states recursively, we calculate them
     * iteratively using a 2D DP table.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * dp[sourcePrefixLength][targetPrefixLength] =
     *
     * Number of ways to form the first targetPrefixLength
     * characters of t using the first sourcePrefixLength
     * characters of s.
     *
     * IMPORTANT:
     *
     * We use PREFIX LENGTHS instead of string indexes.
     *
     * For example:
     *
     * dp[4][2]
     *
     * means:
     *
     * Number of ways to form t.substring(0, 2)
     * using s.substring(0, 4).
     *
     * ------------------------------------------------------------
     * WHY dp[m + 1][n + 1]?
     * ------------------------------------------------------------
     *
     * We need to represent:
     *
     * 0 characters from s
     * 0 characters from t
     *
     * Therefore, we need indices from 0 to m and 0 to n.
     *
     * Array dimensions:
     *
     * (m + 1) x (n + 1)
     *
     * ------------------------------------------------------------
     * BASE CASE 1: EMPTY TARGET
     * ------------------------------------------------------------
     *
     * dp[i][0] = 1
     *
     * An empty target can be formed from any source prefix
     * by selecting no characters.
     *
     * Example:
     *
     * s = "abc"
     * t = ""
     *
     * There is exactly one way to form the empty target:
     * select nothing.
     *
     * ------------------------------------------------------------
     * BASE CASE 2: EMPTY SOURCE, NON-EMPTY TARGET
     * ------------------------------------------------------------
     *
     * dp[0][j] = 0 for j > 0
     *
     * We cannot form a non-empty target using an empty source.
     *
     * This is already handled by Java's default initialization
     * of int arrays to zero.
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * Let:
     *
     * sourcePrefixLength = i
     * targetPrefixLength = j
     *
     * Current characters:
     *
     * s.charAt(i - 1)
     * t.charAt(j - 1)
     *
     * Why i - 1 and j - 1?
     *
     * Because DP indexes represent PREFIX LENGTHS.
     *
     * A prefix of length i contains characters:
     *
     * s[0], s[1], ..., s[i - 1]
     *
     * Therefore, its final character is at index i - 1.
     *
     * CASE 1: Characters match.
     *
     * We can skip the current source character:
     *
     * dp[i - 1][j]
     *
     * Or match it with the final target character:
     *
     * dp[i - 1][j - 1]
     *
     * Therefore:
     *
     * dp[i][j] = dp[i - 1][j] + dp[i - 1][j - 1]
     *
     * CASE 2: Characters do not match.
     *
     * We cannot match the current source character
     * with the final target character.
     *
     * Therefore, skip the current source character:
     *
     * dp[i][j] = dp[i - 1][j]
     *
     * ------------------------------------------------------------
     * WHY i STARTS AT 1 AND j STARTS AT 1?
     * ------------------------------------------------------------
     *
     * Row 0 and column 0 are base cases.
     *
     * We start from 1 to process non-empty prefixes.
     *
     * ------------------------------------------------------------
     * WHY RETURN dp[m][n]?
     * ------------------------------------------------------------
     *
     * dp[m][n] represents:
     *
     * Number of ways to form the entire target t
     * using the entire source s.
     *
     * This is exactly what the problem asks.
     *
     * TIME COMPLEXITY:
     * O(m * n)
     *
     * SPACE COMPLEXITY:
     * O(m * n)
     */

    public int numDistinctTabulation(String s, String t) {

        int sourceLength = s.length();
        int targetLength = t.length();

        // dp[i][j] represents the number of ways to form
        // the first j characters of t using the first i
        // characters of s.
        int[][] dp = new int[sourceLength + 1][targetLength + 1];

        // Base case:
        //
        // An empty target can always be formed by selecting
        // zero characters from any source prefix.
        //
        // Therefore:
        //
        // dp[i][0] = 1
        //
        // This includes dp[0][0] = 1.
        for (int sourcePrefixLength = 0;
             sourcePrefixLength <= sourceLength;
             sourcePrefixLength++) {

            dp[sourcePrefixLength][0] = 1;
        }

        // Java automatically initializes dp[0][j] to zero
        // for j > 0.
        //
        // This means an empty source cannot form a non-empty target.

        // Build the DP table from smaller prefixes to larger prefixes.
        for (int sourcePrefixLength = 1;
             sourcePrefixLength <= sourceLength;
             sourcePrefixLength++) {

            for (int targetPrefixLength = 1;
                 targetPrefixLength <= targetLength;
                 targetPrefixLength++) {

                // The current characters are the final characters
                // of the respective prefixes.
                //
                // Because prefix lengths are 1-based in the DP,
                // the actual string indexes are length - 1.
                char sourceCharacter =
                        s.charAt(sourcePrefixLength - 1);

                char targetCharacter =
                        t.charAt(targetPrefixLength - 1);

                if (sourceCharacter == targetCharacter) {

                    // Choice 1: Skip the current source character.
                    //
                    // Number of ways to form the target prefix
                    // using the previous source prefix.
                    int skipSourceCharacter =
                            dp[sourcePrefixLength - 1][targetPrefixLength];

                    // Choice 2: Match the current source character
                    // with the current target character.
                    //
                    // We must first form the target prefix without
                    // its last character using the previous
                    // source prefix.
                    int matchCurrentCharacters =
                            dp[sourcePrefixLength - 1][targetPrefixLength - 1];

                    // Both choices represent distinct subsequences.
                    dp[sourcePrefixLength][targetPrefixLength] =
                            skipSourceCharacter + matchCurrentCharacters;

                } else {

                    // Characters do not match.
                    //
                    // We must skip the current source character.
                    dp[sourcePrefixLength][targetPrefixLength] =
                            dp[sourcePrefixLength - 1][targetPrefixLength];
                }
            }
        }

        // Entire target formed using entire source.
        return dp[sourceLength][targetLength];
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP (1D ARRAY)
     * ============================================================
     *
     * The 2D tabulation solution uses:
     *
     * O(m * n) space
     *
     * But observe the transition:
     *
     * dp[i][j] depends only on:
     *
     * dp[i - 1][j]
     * dp[i - 1][j - 1]
     *
     * Both values belong to the PREVIOUS ROW.
     *
     * We do not need to keep all previous rows.
     *
     * We can store the DP state in a single 1D array.
     *
     * ------------------------------------------------------------
     * 1D DP STATE
     * ------------------------------------------------------------
     *
     * dp[j] =
     *
     * Number of ways to form the first j characters
     * of t using the source characters processed so far.
     *
     * ------------------------------------------------------------
     * INITIALIZATION
     * ------------------------------------------------------------
     *
     * dp[0] = 1
     *
     * An empty target can always be formed by selecting nothing.
     *
     * All other dp[j] initially equal zero because no source
     * characters have been processed yet.
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * For each source character:
     *
     * If sourceCharacter == t.charAt(j - 1):
     *
     * dp[j] = dp[j] + dp[j - 1]
     *
     * Here:
     *
     * dp[j]     = ways to form target prefix by skipping
     *             the current source character.
     *
     * dp[j - 1] = ways to form the shorter target prefix
     *             before matching the current source character.
     *
     * ------------------------------------------------------------
     * WHY TARGET LOOP GOES RIGHT TO LEFT?
     * ------------------------------------------------------------
     *
     * This is extremely important.
     *
     * We are updating a single array.
     *
     * Suppose we iterate from left to right.
     *
     * dp[j - 1] might already contain the answer for the CURRENT
     * source character instead of the PREVIOUS source characters.
     *
     * This could accidentally reuse the same source character
     * multiple times to form the target.
     *
     * That would count invalid subsequences.
     *
     * Therefore, we iterate from targetLength down to 1.
     *
     * This ensures dp[j - 1] still represents the previous
     * source-processing state when dp[j] is updated.
     *
     * ------------------------------------------------------------
     * EXAMPLE
     * ------------------------------------------------------------
     *
     * s = "a"
     * t = "aa"
     *
     * Initially:
     *
     * dp = [1, 0, 0]
     *
     * Process source character 'a'.
     *
     * Iterate right to left:
     *
     * j = 2:
     * t[1] == 'a'
     * dp[2] = dp[2] + dp[1] = 0 + 0 = 0
     *
     * j = 1:
     * t[0] == 'a'
     * dp[1] = dp[1] + dp[0] = 0 + 1 = 1
     *
     * Final:
     *
     * dp = [1, 1, 0]
     *
     * We correctly get zero ways to form "aa" from "a".
     *
     * If we had iterated left to right:
     *
     * dp[1] would become 1.
     * Then dp[2] would become dp[2] + dp[1] = 1.
     *
     * That incorrectly reuses the same 'a' twice.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(m * n)
     *
     * We process every source character and every target position.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * Only one DP array of targetLength + 1 is used.
     */

    public int numDistinctSpaceOptimized(String s, String t) {

        int sourceLength = s.length();
        int targetLength = t.length();

        // dp[j] represents the number of ways to form
        // the first j characters of t using source characters
        // processed so far.
        int[] dp = new int[targetLength + 1];

        // Base case:
        //
        // There is exactly one way to form an empty target:
        // select no characters.
        dp[0] = 1;

        // Process each character of the source string.
        for (int sourceIndex = 0;
             sourceIndex < sourceLength;
             sourceIndex++) {

            char sourceCharacter = s.charAt(sourceIndex);

            // Iterate from RIGHT TO LEFT.
            //
            // This prevents the current source character
            // from being reused more than once during
            // the same iteration.
            for (int targetPrefixLength = targetLength;
                 targetPrefixLength >= 1;
                 targetPrefixLength--) {

                // The final character of the target prefix
                // is at index targetPrefixLength - 1.
                char targetCharacter =
                        t.charAt(targetPrefixLength - 1);

                // If characters match, we can either:
                //
                // 1. Skip the source character:
                //    Existing dp[targetPrefixLength]
                //
                // 2. Match the source character:
                //    Add dp[targetPrefixLength - 1]
                //
                // If they do not match, dp[targetPrefixLength]
                // remains unchanged, representing the skip choice.
                if (sourceCharacter == targetCharacter) {

                    dp[targetPrefixLength] +=
                            dp[targetPrefixLength - 1];
                }
            }
        }

        // Number of ways to form the entire target string.
        return dp[targetLength];
    }
}

















































class DistinctSubsequences {

    public int numDistinct(String s, String t) {
        int m = s.length();
        int n = t.length();
        int[][] memo = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) {
            for (int j = 0; j <= n; j++) {
                memo[i][j] = -1;
            }
        }
        return helper(s, t, 0, 0, memo);
    }

    private int helper(String s, String t, int i, int j, int[][] memo) {
        if (memo[i][j] != -1)
            return memo[i][j];
        if (j == t.length()) {
            return 1;
        }
        if (i >= s.length()) {
            return 0;
        }
        if (s.charAt(i) == t.charAt(j)) {
            memo[i][j] = helper(s, t, i + 1, j + 1, memo) + helper(s, t, i + 1, j, memo);
        } else {
            memo[i][j] = helper(s, t, i + 1, j, memo);
        }
        return memo[i][j];
    }

    // Time: O(m * n)
    // Space: O(m * n)
    public int numDistinct2(String s, String t) {
        int m = s.length();
        int n = t.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base case: An empty t can be formed by any prefix of s
        for (int i = 0; i <= m; i++) {
            dp[i][0] = 1;
        }

        // Fill the DP table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + dp[i - 1][j];
                } else {
                    dp[i][j] = dp[i - 1][j];
                }
            }
        }

        return dp[m][n];
    }

    public int numDistinct3(String s, String t) {
        int m = s.length(), n = t.length();
        int[][] dp = new int[m + 1][n + 1];

        // An empty t can always be formed from any prefix of s
        for (int i = 0; i <= m; i++) {
            dp[i][n] = 1;
        }

        // Fill the table bottom-up
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                dp[i][j] = dp[i + 1][j]; // Skip s[i]
                if (s.charAt(i) == t.charAt(j)) {
                    dp[i][j] += dp[i + 1][j + 1]; // Match s[i] with t[j]
                }
            }
        }

        return dp[0][0];
    }

}



















class DistinctSubsequencesV1 {

    public int numDistinct(String s, String t) {
        return helper(s, t, 0, 0);
    }

    private int helper(String s, String t, int i, int j) {
        if (j == t.length())
            return 1;
        if (i >= s.length())
            return 0;
        if (s.charAt(i) == t.charAt(j)) {
            return helper(s, t, i + 1, j + 1) + helper(s, t, i + 1, j);
        }
        return helper(s, t, i + 1, j);
    }

}
