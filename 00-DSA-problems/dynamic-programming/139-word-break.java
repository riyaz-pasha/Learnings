import java.util.HashSet;
import java.util.List;
import java.util.Set;

class WordBreak {

    /*
     * ============================================================
     * PROBLEM: WORD BREAK (LeetCode 139)
     * ============================================================
     *
     * Given a string s and a dictionary of words wordDict,
     * determine whether s can be segmented into one or more
     * dictionary words.
     *
     * A dictionary word may be reused multiple times.
     *
     * Example:
     *
     * s = "leetcode"
     * wordDict = ["leet", "code"]
     *
     * Output = true
     *
     * Segmentation:
     * "leet" + "code"
     *
     * ------------------------------------------------------------
     * CORE DP IDEA
     * ------------------------------------------------------------
     *
     * We need to determine whether the string can be divided
     * into valid dictionary words.
     *
     * Instead of trying to construct every possible segmentation,
     * we ask:
     *
     * Can we segment the prefix before the current word?
     *
     * For example:
     *
     * s = "leetcode"
     *
     * Suppose the final word is "code".
     *
     * If:
     *
     * "code" exists in the dictionary
     *
     * AND
     *
     * "leet" can already be segmented
     *
     * THEN:
     *
     * "leetcode" can be segmented.
     *
     * This gives us the DP transition.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * canBreak(startIndex)
     *
     * means:
     *
     * Can we segment the substring s[startIndex...n-1]
     * into dictionary words?
     *
     * We try every possible next word:
     *
     * s[startIndex...endIndex]
     *
     * If this substring exists in the dictionary,
     * we recursively check the remaining suffix.
     *
     * ------------------------------------------------------------
     * BASE CASE
     * ------------------------------------------------------------
     *
     * If startIndex == s.length():
     *
     * We have successfully segmented the entire string.
     *
     * Return true.
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * For every possible endIndex:
     *
     * 1. Extract the substring s[startIndex...endIndex].
     *
     * 2. Check whether it exists in the dictionary.
     *
     * 3. If it exists, recursively check the remaining suffix.
     *
     * If both conditions are true:
     *
     * return true.
     *
     * If no valid segmentation is found:
     *
     * return false.
     *
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * We try every possible next word.
     *
     * For each valid dictionary word, we recursively check
     * whether the remaining suffix can be segmented.
     *
     * This approach is simple but may explore many repeated
     * subproblems.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(2^n) recursive calls in the worst case.
     *
     * At each position, we may try many possible partitions.
     *
     * The number of possible ways to divide a string into
     * pieces is exponential.
     *
     * Dictionary lookup and substring creation add further
     * overhead.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n) recursion stack.
     *
     * O(D) for the dictionary set, where D is the total
     * number of characters in dictionary words.
     */

    public boolean wordBreakRecursive(String s, List<String> wordDict) {

        // Convert the dictionary to a HashSet.
        //
        // HashSet provides average O(1) membership lookup
        // for a word, excluding the cost of creating the substring.
        Set<String> dictionary = new HashSet<>(wordDict);

        // Start checking from the first character.
        return canBreakRecursive(
                s,
                0,
                dictionary
        );
    }

    private boolean canBreakRecursive(
            String s,
            int startIndex,
            Set<String> dictionary
    ) {

        // BASE CASE:
        //
        // We reached the end of the string.
        //
        // This means every character has been successfully
        // covered by dictionary words.
        //
        // Empty remaining suffix is always valid.
        if (startIndex == s.length()) {
            return true;
        }

        // Try every possible endpoint for the next word.
        //
        // Example:
        //
        // s = "leetcode"
        // startIndex = 0
        //
        // Possible candidates:
        //
        // "l"
        // "le"
        // "lee"
        // "leet"
        // "leetc"
        // ...
        for (int endIndex = startIndex + 1;
             endIndex <= s.length();
             endIndex++) {

            // Extract the candidate word.
            //
            // substring(startIndex, endIndex) includes
            // startIndex but excludes endIndex.
            //
            // Therefore, the candidate length is:
            //
            // endIndex - startIndex
            String candidateWord =
                    s.substring(startIndex, endIndex);

            // If the candidate is a dictionary word,
            // we can try using it as the next segment.
            if (dictionary.contains(candidateWord)) {

                // Check whether the remaining suffix
                // can also be segmented.
                //
                // If the suffix is valid, the whole string
                // can be segmented.
                if (canBreakRecursive(
                        s,
                        endIndex,
                        dictionary
                )) {

                    return true;
                }
            }
        }

        // No possible next word produced a valid segmentation.
        return false;
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
     * ============================================================
     *
     * Pure recursion may repeatedly solve the same suffix.
     *
     * For example:
     *
     * canBreak(4)
     *
     * means:
     *
     * Can the substring s[4...n-1] be segmented?
     *
     * Different segmentation paths may reach startIndex = 4.
     *
     * But the answer is always the same because the remaining
     * suffix is always the same.
     *
     * Therefore, we cache the result for every startIndex.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * memo[startIndex] =
     *
     * Whether the suffix s[startIndex...n-1]
     * can be segmented into dictionary words.
     *
     * ------------------------------------------------------------
     * INITIALIZATION
     * ------------------------------------------------------------
     *
     * memo[index] = null
     *
     * means that this state has not been calculated.
     *
     * Boolean values:
     *
     * true  -> suffix can be segmented
     * false -> suffix cannot be segmented
     *
     * We use Boolean instead of boolean because Boolean
     * can represent null as an uncomputed state.
     *
     * ------------------------------------------------------------
     * BASE CASE
     * ------------------------------------------------------------
     *
     * startIndex == n:
     *
     * Return true.
     *
     * The empty suffix is successfully segmented.
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * Try every possible next word.
     *
     * If:
     *
     * candidateWord exists in dictionary
     *
     * AND
     *
     * canBreak(endIndex) == true
     *
     * THEN:
     *
     * memo[startIndex] = true
     *
     * Otherwise, if every candidate fails:
     *
     * memo[startIndex] = false
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2) state transitions in the worst case.
     *
     * There are n suffix states.
     *
     * Each state tries up to n possible word endpoints.
     *
     * Dictionary lookup is average O(1), excluding
     * substring construction and hashing costs.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n) memoization array.
     * O(n) recursion stack.
     * O(D) dictionary storage.
     *
     * Total auxiliary DP space: O(n).
     */

    public boolean wordBreakMemoization(String s, List<String> wordDict) {

        int stringLength = s.length();

        // Dictionary lookup using HashSet.
        Set<String> dictionary = new HashSet<>(wordDict);

        // memo[startIndex] represents whether the suffix
        // starting at startIndex can be segmented.
        //
        // null means not calculated yet.
        Boolean[] memo = new Boolean[stringLength + 1];

        // Start from the first character.
        return canBreakMemoization(
                s,
                0,
                dictionary,
                memo
        );
    }

    private boolean canBreakMemoization(
            String s,
            int startIndex,
            Set<String> dictionary,
            Boolean[] memo
    ) {

        // BASE CASE:
        //
        // We reached the end of the string.
        //
        // The entire string has been segmented successfully.
        if (startIndex == s.length()) {
            return true;
        }

        // If this suffix has already been calculated,
        // return its cached answer.
        if (memo[startIndex] != null) {
            return memo[startIndex];
        }

        // Try every possible next word.
        for (int endIndex = startIndex + 1;
             endIndex <= s.length();
             endIndex++) {

            // Extract the candidate dictionary word.
            String candidateWord =
                    s.substring(startIndex, endIndex);

            // If this substring is a dictionary word,
            // try to segment the remaining suffix.
            if (dictionary.contains(candidateWord)) {

                boolean remainingSuffixCanBreak =
                        canBreakMemoization(
                                s,
                                endIndex,
                                dictionary,
                                memo
                        );

                // If the remaining suffix is valid,
                // the current suffix is also valid.
                if (remainingSuffixCanBreak) {

                    memo[startIndex] = true;

                    return true;
                }
            }
        }

        // None of the possible next words produced
        // a valid segmentation.
        //
        // Cache false so we do not solve this suffix again.
        memo[startIndex] = false;

        return false;
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * Instead of recursively checking suffixes,
     * we iteratively build answers for prefixes.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * dp[prefixLength] =
     *
     * Whether the prefix:
     *
     * s.substring(0, prefixLength)
     *
     * can be segmented into dictionary words.
     *
     * ------------------------------------------------------------
     * WHY prefixLength INSTEAD OF CHARACTER INDEX?
     * ------------------------------------------------------------
     *
     * We use prefix LENGTHS.
     *
     * For example:
     *
     * dp[4]
     *
     * means:
     *
     * Can the first four characters of s be segmented?
     *
     * This corresponds to:
     *
     * s.substring(0, 4)
     *
     * which contains characters at indexes:
     *
     * 0, 1, 2, 3
     *
     * ------------------------------------------------------------
     * WHY dp[n + 1]?
     * ------------------------------------------------------------
     *
     * We need to represent prefix lengths:
     *
     * 0, 1, 2, ..., n
     *
     * Therefore, the array size is n + 1.
     *
     * ------------------------------------------------------------
     * BASE CASE
     * ------------------------------------------------------------
     *
     * dp[0] = true
     *
     * An empty prefix can always be segmented.
     *
     * We select zero words to form the empty prefix.
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * Suppose we are calculating dp[endIndex].
     *
     * We try every possible starting point for the
     * final word.
     *
     * Let:
     *
     * startIndex = beginning of the final word
     * endIndex   = end of the prefix being checked
     *
     * The final word is:
     *
     * s.substring(startIndex, endIndex)
     *
     * The prefix before this word is:
     *
     * s.substring(0, startIndex)
     *
     * If:
     *
     * dp[startIndex] == true
     *
     * AND
     *
     * s.substring(startIndex, endIndex) exists
     * in the dictionary
     *
     * THEN:
     *
     * dp[endIndex] = true
     *
     * This means:
     *
     * The prefix before the final word is valid,
     * and the final word is also valid.
     *
     * Therefore, the complete prefix is valid.
     *
     * ------------------------------------------------------------
     * WHY dp[startIndex]?
     * ------------------------------------------------------------
     *
     * Because dp[startIndex] represents the prefix
     * before the candidate final word.
     *
     * Example:
     *
     * s = "leetcode"
     *
     * Suppose:
     *
     * startIndex = 4
     * endIndex = 8
     *
     * Candidate final word:
     *
     * s.substring(4, 8) = "code"
     *
     * Prefix before it:
     *
     * s.substring(0, 4) = "leet"
     *
     * If dp[4] is true and "code" is in the dictionary,
     * then dp[8] is true.
     *
     * ------------------------------------------------------------
     * WHY RETURN dp[n]?
     * ------------------------------------------------------------
     *
     * dp[n] represents whether the entire string
     * can be segmented.
     *
     * This is exactly what the problem asks.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n^2) candidate transitions in the worst case.
     *
     * Each prefix tries all possible final word positions.
     *
     * Substring creation and hashing can add character-processing
     * overhead. The O(n^2) figure is the usual DP transition
     * count when dictionary membership is treated as O(1).
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n) DP array.
     * O(D) dictionary storage.
     *
     * No recursion stack is used.
     */

    public boolean wordBreakTabulation(String s, List<String> wordDict) {

        int stringLength = s.length();

        // Dictionary membership lookup.
        Set<String> dictionary = new HashSet<>(wordDict);

        // dp[prefixLength] represents whether the prefix
        // s.substring(0, prefixLength) can be segmented.
        boolean[] dp = new boolean[stringLength + 1];

        // BASE CASE:
        //
        // An empty prefix is always valid.
        dp[0] = true;

        // Calculate whether every prefix can be segmented.
        //
        // We build from smaller prefixes to larger prefixes.
        for (int endIndex = 1;
             endIndex <= stringLength;
             endIndex++) {

            // Try every possible starting point
            // for the final dictionary word.
            //
            // Candidate final word:
            //
            // s.substring(startIndex, endIndex)
            for (int startIndex = 0;
                 startIndex < endIndex;
                 startIndex++) {

                // If the prefix before the candidate word
                // cannot be segmented, this starting point
                // cannot produce a valid segmentation.
                if (!dp[startIndex]) {
                    continue;
                }

                // Extract the candidate final word.
                String candidateWord =
                        s.substring(startIndex, endIndex);

                // If the candidate is a dictionary word
                // and the preceding prefix is valid,
                // then the complete prefix is valid.
                if (dictionary.contains(candidateWord)) {

                    dp[endIndex] = true;

                    // No need to check other possible
                    // final words for this prefix.
                    break;
                }
            }
        }

        // Can the entire string be segmented?
        return dp[stringLength];
    }


    /*
     * ============================================================
     * APPROACH 4: BOTTOM-UP DP (OPTIMIZED USING MAX WORD LENGTH)
     * ============================================================
     *
     * The previous tabulation solution checks every possible
     * starting point for every prefix.
     *
     * This can perform O(n^2) candidate checks.
     *
     * But observe:
     *
     * A dictionary word cannot be longer than the longest
     * word in the dictionary.
     *
     * Let:
     *
     * maxWordLength = maximum length of any dictionary word
     *
     * Then for a prefix ending at endIndex, we only need to
     * consider starting positions within maxWordLength
     * characters of endIndex.
     *
     * ------------------------------------------------------------
     * EXAMPLE
     * ------------------------------------------------------------
     *
     * s = "applepenapple"
     *
     * wordDict = ["apple", "pen"]
     *
     * maxWordLength = 5
     *
     * While calculating a prefix ending at position 10,
     * we do not need to try candidate words longer than 5.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * dp[endIndex] =
     *
     * Whether s.substring(0, endIndex)
     * can be segmented.
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * We try candidate word lengths from:
     *
     * 1 to maxWordLength
     *
     * Let:
     *
     * startIndex = endIndex - candidateWordLength
     *
     * Candidate word:
     *
     * s.substring(startIndex, endIndex)
     *
     * If:
     *
     * dp[startIndex] == true
     *
     * AND
     *
     * candidate word exists in dictionary
     *
     * THEN:
     *
     * dp[endIndex] = true
     *
     * ------------------------------------------------------------
     * WHY CALCULATE maxWordLength?
     * ------------------------------------------------------------
     *
     * If the dictionary contains only short words,
     * there is no reason to examine long candidate substrings.
     *
     * This reduces the number of candidate transitions.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * Let:
     *
     * n = length of s
     * L = maximum dictionary word length
     *
     * Number of candidate checks:
     *
     * O(n * L)
     *
     * This is an improvement over O(n^2) when L is much
     * smaller than n.
     *
     * However, Java substring creation and hashing process
     * characters, so a conservative character-processing
     * bound is O(n * L^2) in the worst case.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n) DP array.
     * O(D) dictionary storage.
     *
     * No recursion stack is used.
     */

    public boolean wordBreakOptimized(String s, List<String> wordDict) {

        int stringLength = s.length();

        // Store dictionary words in a HashSet
        // for efficient membership lookup.
        Set<String> dictionary = new HashSet<>(wordDict);

        // Find the maximum length of any dictionary word.
        //
        // We never need to check candidate words
        // longer than this.
        int maxWordLength = 0;

        for (String dictionaryWord : wordDict) {

            maxWordLength = Math.max(
                    maxWordLength,
                    dictionaryWord.length()
            );
        }

        // dp[endIndex] represents whether the prefix
        // s.substring(0, endIndex) can be segmented.
        boolean[] dp = new boolean[stringLength + 1];

        // Empty prefix is always valid.
        dp[0] = true;

        // Build the DP table from left to right.
        for (int endIndex = 1;
             endIndex <= stringLength;
             endIndex++) {

            // We only need to check word lengths up to
            // maxWordLength.
            //
            // A candidate word cannot begin before index 0.
            int minimumStartIndex = Math.max(
                    0,
                    endIndex - maxWordLength
            );

            // Try every possible starting point for the
            // final dictionary word, within the allowed length.
            for (int startIndex = endIndex - 1;
                 startIndex >= minimumStartIndex;
                 startIndex--) {

                // If the preceding prefix is not valid,
                // this candidate cannot complete a valid
                // segmentation.
                if (!dp[startIndex]) {
                    continue;
                }

                // Candidate final word:
                //
                // s.substring(startIndex, endIndex)
                String candidateWord =
                        s.substring(startIndex, endIndex);

                // If the candidate is a dictionary word,
                // the entire prefix can be segmented.
                if (dictionary.contains(candidateWord)) {

                    dp[endIndex] = true;

                    // We found a valid final word.
                    // No more candidates are needed.
                    break;
                }
            }
        }

        // Return whether the entire string can be segmented.
        return dp[stringLength];
    }
}
















































import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class WordBreak {

    public boolean wordBreak(String s, List<String> wordDict) {
        Set<String> words = new HashSet<>(wordDict);
        return canSegment(s, words);
    }

    private boolean canSegment(String s, Set<String> words) {
        if (s.isEmpty())
            return true;
        for (int i = 1; i <= s.length(); i++) {
            String prefix = s.substring(0, i);
            String suffix = s.substring(i);
            if (words.contains(prefix) && canSegment(suffix, words)) {
                return true;
            }
        }
        return false;
    }

}

class WordBreak2 {

    public boolean wordBreak(String s, List<String> wordDict) {
        Set<String> words = new HashSet<>(wordDict);
        Map<String, Boolean> memo = new HashMap<>();
        return canSegment(s, words, memo);
    }

    private boolean canSegment(String s, Set<String> words, Map<String, Boolean> memo) {
        if (memo.containsKey(s))
            return memo.get(s);
        if (s.isEmpty())
            return true;
        for (int i = 1; i <= s.length(); i++) {
            String prefix = s.substring(0, i);
            String suffix = s.substring(i);
            if (words.contains(prefix) && canSegment(suffix, words, memo)) {
                memo.put(s, true);
                return true;
            }
        }
        memo.put(s, false);
        return false;
    }

}

class WordBreak3 {

    // ⏱️ Time & Space Complexity
    // Time: O(n²), where n = s.length()
    // (due to substring calls inside two nested loops)
    // Space: O(n + k), where n is for dp[], and k is the size of the dictionary set
    public boolean wordBreak(String s, List<String> wordDict) {
        Set<String> wordSet = new HashSet<>(wordDict);
        int n = s.length();

        boolean[] dp = new boolean[n + 1];
        dp[0] = true;

        for (int i = 1; i <= n; i++) {
            for (int j = 0; j < i; j++) {
                String word = s.substring(j, i);
                if (dp[j] && wordSet.contains(word)) {
                    dp[i] = true;
                    break;
                }
            }
        }

        return dp[n];
    }

}

/*
 * Problem: Word Break
 * Given a string 's' and a dictionary 'wordDict', determine if 's' can be segmented
 * into a space-separated sequence of one or more dictionary words.
 *
 * Key Constraints:
 * - Words in the dictionary can be reused.
 * - Order matters: we must match the full string.
 *
 * Approach: Dynamic Programming (Bottom-Up)
 * 
 * Idea:
 * - Use a boolean array dp[] where dp[i] indicates whether the substring s[0..i-1]
 *   can be segmented using words from wordDict.
 * - dp[0] = true, meaning an empty string is trivially segmentable.
 *
 * Transition:
 * - For each index i from 1 to s.length(), check every j < i.
 * - If dp[j] is true and s[j..i-1] is in the dictionary, then dp[i] = true.
 * - Break early to avoid unnecessary checks once a valid segmentation is found.
 *
 * Why it works:
 * - We're building up the solution from smaller substrings to larger ones.
 * - At every point, we ask: "Is there a previous cut (at j) that leads to a valid
 *   segmentation of the rest (s[j..i-1])?"
 * 
 * Optimization:
 * - Use a HashSet for wordDict to allow O(1) lookups.
 *
 * Time Complexity: O(n^2) where n = length of the string (due to nested loops and substring)
 * Space Complexity: O(n) for the dp array (+ O(k) for the word set where k is total characters in dict)
 *
 * Example:
 * s = "applepenapple"
 * wordDict = ["apple", "pen"]
 * dp builds up like:
 * dp[0] = true
 * dp[5] = true ("apple")
 * dp[8] = true ("pen")
 * dp[13] = true ("apple")
 * Final answer: dp[13] = true => "apple pen apple" is valid
 *
 * Easy way to remember:
 * - Build solutions from the left
 * - At each step i, check all cuts j < i
 * - If left part is valid (dp[j]) and right part is in dict → mark dp[i] = true
 */
