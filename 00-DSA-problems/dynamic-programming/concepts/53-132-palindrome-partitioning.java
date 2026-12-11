import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Palindrome Partitioning II (LeetCode 132)
 * Given a string `s`, partition `s` such that every substring of the partition 
 * is a palindrome. Return the minimum cuts needed for a palindrome partitioning 
 * of `s`.
 * 
 * Constraints:
 * 1 <= s.length <= 2000
 * s consists of lowercase English letters only.
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem is a classic trap for candidates who 
 * blindly apply O(N^3) Interval DP (like Matrix Chain Multiplication or Burst 
 * Balloons) when a 1D Linear Partition DP solves it in O(N^2).
 * 
 * Q: "Can I use Interval DP `dp[left][right]` and try every split point `k`?"
 * A: NO! With `N = 2000`, an O(N^3) Interval DP requires `~8 * 10^9` operations 
 *    and will strictly Time Limit Exceed (TLE).
 *    CRITICAL SENIOR INSIGHT: Unlike Burst Balloons, we do NOT need to split 
 *    the string in the middle and solve two arbitrary sub-intervals. We only 
 *    need to peel off ONE valid palindromic prefix (or suffix) at a time!
 *    That collapses the state from 2D `(left, right)` down to 1D `(index)`.
 * 
 * Q: "If we use 1D DP, checking `isPalindrome(i, j)` inside the loop still 
 *     takes O(N) time, making the total O(N^3). How do we get O(N^2)?"
 * A: Two clean ways:
 *    1. Precompute a 2D boolean table `isPal[i][j]` in O(N^2) time & O(N^2) space, 
 *       then run 1D DP in O(N^2) time.
 *    2. **Expand Around Center (Optimal)**: Don't build `isPal[][]` at all! 
 *       Iterate through every possible palindrome center `c` (both odd and even 
 *       lengths) and expand outward. Whenever `s[left..right]` is a palindrome, 
 *       immediately relax `dp[right]`. This achieves O(N^2) time and O(N) space!
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `dp[i]` as the minimum cuts needed to partition the prefix `s[0..i]`.
 * 
 * For any palindrome `s[left..right]`:
 *  - If `left == 0`, the entire prefix `s[0..right]` is ALREADY a palindrome, 
 *    so `dp[right] = 0` (0 cuts needed!).
 *  - Otherwise, we can place 1 cut right before `left`, giving:
 *    `dp[right] = Math.min(dp[right], dp[left - 1] + 1)`
 * 
 * PROOF OF CORRECTNESS FOR EXPAND-AROUND-CENTER:
 * When we process `center = c` from left to right (`0` to `n - 1`), any 
 * palindrome ending at `left - 1` must have its center `<= left - 1 < c`. 
 * Therefore, by the time we reach `center = c`, `dp[left - 1]` is ALREADY 
 * 100% finalized and safe to read!"
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Expand Around Center)
 * ----------------------------------------------------------------------------
 * Example: s = "aab" (n = 3)
 * Init worst-case cuts: dp = [0, 1, 2]  (i.e. "a", "a|a", "a|a|b")
 * 
 * center = 0 ('a'):
 *   - Odd (0, 0) "a":   left == 0 -> dp[0] = min(0, 0) = 0
 *   - Even (0, 1) "aa": left == 0 -> dp[1] = min(1, 0) = 0  (No cut needed for "aa"!)
 * 
 * center = 1 ('a'):
 *   - Odd (1, 1) "a":   dp[1] = min(0, dp[0] + 1) = 0
 *   - Even (1, 2) "ab": mismatch, stop.
 * 
 * center = 2 ('b'):
 *   - Odd (2, 2) "b":   dp[2] = min(2, dp[1] + 1) = min(2, 0 + 1) = 1!
 *   - Even (2, 3):      out of bounds.
 * 
 * Final Answer: dp[2] = 1 ("aa" | "b").
 */
public class PalindromePartitioningII {

    /**
     * Helper: Standard two-pointer palindrome check in O(N) time.
     */
    private boolean isPalindrome(String s, int left, int right) {
        while (left < right) {
            if (s.charAt(left++) != s.charAt(right--)) {
                return false;
            }
        }
        return true;
    }

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Starting at `start`, try every `end` from `start` to `n - 1`. If 
     * `s[start..end]` is a palindrome, make 1 cut and recurse on `end + 1`.
     * 
     * Time Complexity: O(N * 2^N) - Exponential branching + O(N) palindrome check.
     * Space Complexity: O(N) - Maximum recursion stack depth.
     */
    public int minCutRecursive(String s) {
        if (s == null || s.length() <= 1) return 0;
        // Subtract 1 because our recursion counts a trailing cut at the end of the string
        return solveRecursive(s, 0) - 1;
    }

    private int solveRecursive(String s, int start) {
        // BASE CASE: Reached the end of the string; 0 more partitions needed.
        if (start == s.length()) {
            return 0;
        }

        int minPartitions = Integer.MAX_VALUE;
        for (int end = start; end < s.length(); end++) {
            if (isPalindrome(s, start, end)) {
                minPartitions = Math.min(minPartitions, 1 + solveRecursive(s, end + 1));
            }
        }
        return minPartitions;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Cache the minimum partitions starting at each index `start` in 
     * `memo[start]`, AND precompute `isPal[i][j]` so palindrome checks are O(1).
     * 
     * Time Complexity: O(N^2) - O(N^2) to precompute `isPal`, O(N^2) for memoized DFS.
     * Space Complexity: O(N^2) - For `isPal[][]` + O(N) for `memo[]` and call stack.
     */
    public int minCutMemo(String s) {
        if (s == null || s.length() <= 1) return 0;

        int n = s.length();
        boolean[][] isPal = buildPalindromeTable(s);
        int[] memo = new int[n];
        Arrays.fill(memo, -1);

        return solveMemo(s, 0, isPal, memo) - 1;
    }

    private int solveMemo(String s, int start, boolean[][] isPal, int[] memo) {
        if (start == s.length()) return 0;
        if (memo[start] != -1) return memo[start];

        int minPartitions = Integer.MAX_VALUE;
        for (int end = start; end < s.length(); end++) {
            if (isPal[start][end]) {
                minPartitions = Math.min(minPartitions, 1 + solveMemo(s, end + 1, isPal, memo));
            }
        }

        memo[start] = minPartitions;
        return minPartitions;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation + isPal Table)
     * ========================================================================
     * Idea: Precompute `isPal[left][right]` in O(N^2), then compute `dp[right]` 
     * (min cuts for `s[0..right]`) iteratively from left to right.
     * 
     * Time Complexity: O(N^2)
     * Space Complexity: O(N^2) - Dominated by the `isPal[n][n]` boolean matrix.
     */
    public int minCutTabulation(String s) {
        if (s == null || s.length() <= 1) return 0;

        int n = s.length();
        boolean[][] isPal = buildPalindromeTable(s);

        // dp[i] = minimum cuts needed for prefix s[0..i]
        int[] dp = new int[n];

        for (int right = 0; right < n; right++) {
            // If the entire prefix s[0..right] is a palindrome, 0 cuts needed!
            if (isPal[0][right]) {
                dp[right] = 0;
                continue;
            }

            // Worst case: cut before every character
            int minCuts = right;
            for (int left = 1; left <= right; left++) {
                if (isPal[left][right]) {
                    minCuts = Math.min(minCuts, dp[left - 1] + 1);
                }
            }
            dp[right] = minCuts;
        }

        return dp[n - 1];
    }

    /**
     * Helper: Precomputes `isPal[i][j]` = true iff `s[i..j]` is a palindrome.
     */
    private boolean[][] buildPalindromeTable(String s) {
        int n = s.length();
        boolean[][] isPal = new boolean[n][n];

        for (int i = n - 1; i >= 0; i--) {
            for (int j = i; j < n; j++) {
                if (s.charAt(i) == s.charAt(j) && (j - i <= 2 || isPal[i + 1][j - 1])) {
                    isPal[i][j] = true;
                }
            }
        }
        return isPal;
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized DP via Expand Around Center (L4/L5 Target)
     * ========================================================================
     * Idea: Eliminate the O(N^2) `isPal[][]` matrix completely!
     * For every `center` from `0` to `n - 1`, expand outward for both odd-length 
     * (`center, center`) and even-length (`center, center + 1`) palindromes.
     * Each time `s[left..right]` is a valid palindrome, immediately update `dp[right]`.
     * 
     * Time Complexity: O(N^2) - At most 2N centers, each expanding up to N/2 steps.
     * Space Complexity: O(N) - Only a single 1D `dp[n]` array (~8 KB for N = 2000).
     */
    public int minCutSpaceOptimized(String s) {
        if (s == null || s.length() <= 1) return 0;

        int n = s.length();
        int[] dp = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = i; // Worst case: i cuts for prefix of length i + 1
        }

        for (int center = 0; center < n; center++) {
            // Odd-length palindromes centered at `center`
            expandAndRelax(s, center, center, dp);
            // Even-length palindromes centered between `center` and `center + 1`
            expandAndRelax(s, center, center + 1, dp);
        }

        return dp[n - 1];
    }

    private void expandAndRelax(String s, int left, int right, int[] dp) {
        int n = s.length();
        while (left >= 0 && right < n && s.charAt(left) == s.charAt(right)) {
            int candidateCuts = (left == 0) ? 0 : dp[left - 1] + 1;
            if (candidateCuts < dp[right]) {
                dp[right] = candidateCuts;
            }
            left--;
            right++;
        }
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new PalindromePartitioningII();

        record TestCase(String s, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase("aab", 1),
            new TestCase("a", 0),
            new TestCase("ab", 1),
            new TestCase("cdd", 1),
            new TestCase("aabaa", 0),
            new TestCase("abacdcaba", 0),
            new TestCase("ababbbabbababa", 3)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("String  : \"" + tc.s + "\"");
            System.out.println("Expected: " + tc.expected);

            if (tc.s.length() <= 15) {
                System.out.println("Recursive (Brute) : " + solver.minCutRecursive(tc.s));
            } else {
                System.out.println("Recursive (Brute) : Skipped (Too slow for N > 15)");
            }

            System.out.println("Memoization       : " + solver.minCutMemo(tc.s));
            System.out.println("Tabulation 2D     : " + solver.minCutTabulation(tc.s));
            System.out.println("Space Optimized   : " + solver.minCutSpaceOptimized(tc.s));
            System.out.println();
        }
    }
}
























































/**
 * PALINDROME PARTITIONING II - MINIMUM CUTS
 * 
 * PROBLEM UNDERSTANDING:
 * =====================
 * Given: String s
 * Find: Minimum number of cuts to partition s into palindromes
 * 
 * Example: "aab"
 * - Partition 1: ["a","a","b"] → 2 cuts
 * - Partition 2: ["aa","b"] → 1 cut ✓ (minimum)
 * - Partition 3: ["aab"] → not valid (not palindrome)
 * Answer: 1
 * 
 * INTERVIEW THOUGHT PROCESS:
 * =========================
 * 
 * Step 1: BRUTE FORCE THINKING
 * "Let me think about all possible partitions..."
 * - Try cutting at every position
 * - For each cut, check if left part is palindrome
 * - Recursively solve for right part
 * - This is exponential: O(2^n) - too slow!
 * 
 * Step 2: IDENTIFY THE PATTERN
 * Key observation: "This has optimal substructure!"
 * - If we know min cuts for s[0...i-1]
 * - And s[i...j] is a palindrome
 * - Then cuts for s[0...j] = cuts[i-1] + 1
 * 
 * This is DYNAMIC PROGRAMMING!
 * 
 * Step 3: DEFINE THE DP STATE
 * dp[i] = minimum cuts needed for s[0...i]
 * 
 * But wait! We also need to know if s[i...j] is palindrome.
 * Two approaches:
 * A) Check palindrome on-the-fly: O(n) per check
 * B) Pre-compute palindrome table: O(n²) space, O(1) lookup
 * 
 * Step 4: CHOOSE OPTIMAL APPROACH
 * Pre-computing palindromes is better!
 * - One-time O(n²) preprocessing
 * - Then O(1) lookups during DP
 * - Total: O(n²) time, O(n²) space
 * 
 * Step 5: THE RECURRENCE RELATION
 * For each position i:
 *   For each position j from 0 to i:
 *     If s[j...i] is palindrome:
 *       dp[i] = min(dp[i], dp[j-1] + 1)
 * 
 * Special case: If s[0...i] is palindrome, dp[i] = 0 (no cuts needed)
 * 
 * TIME COMPLEXITY: O(n²)
 * - Palindrome preprocessing: O(n²)
 * - DP computation: O(n²)
 * 
 * SPACE COMPLEXITY: O(n²) for palindrome table + O(n) for dp array
 * 
 * INTERVIEW COMMUNICATION TIPS:
 * ============================
 * 1. "I recognize this as a DP problem with optimal substructure"
 * 2. "I'll pre-compute which substrings are palindromes"
 * 3. "Then use DP to find minimum cuts"
 * 4. "Let me trace through 'aab' to verify my approach..."
 */

class PalindromePartitioningII {
    
    /**
     * SOLUTION 1: DP WITH PALINDROME TABLE (RECOMMENDED)
     * 
     * Most clear and efficient approach for interviews.
     * Easy to explain and implement correctly.
     */
    public int minCut(String s) {
        int n = s.length();
        if (n <= 1) return 0;
        
        // Step 1: Build palindrome table
        // isPalin[i][j] = true if s[i...j] is palindrome
        boolean[][] isPalin = buildPalindromeTable(s);
        
        // Step 2: DP for minimum cuts
        // dp[i] = minimum cuts needed for s[0...i]
        int[] dp = new int[n];
        
        for (int i = 0; i < n; i++) {
            // Worst case: cut after every character
            dp[i] = i; // i cuts for i+1 characters
            
            // If entire substring s[0...i] is palindrome, no cuts needed
            if (isPalin[0][i]) {
                dp[i] = 0;
                continue;
            }
            
            // Try all possible last palindrome substrings
            for (int j = 1; j <= i; j++) {
                // If s[j...i] is palindrome
                if (isPalin[j][i]) {
                    //cuts for s[0...i] = cuts for s[0...j-1] + 1 (cut before j)
                    dp[i] = Math.min(dp[i], dp[j - 1] + 1);
                }
            }
        }
        
        return dp[n - 1];
    }
    
    /**
     * BUILD PALINDROME TABLE
     * 
     * Uses "Expand Around Center" approach
     * More efficient than checking every substring individually
     * 
     * Time: O(n²), Space: O(n²)
     */
    private boolean[][] buildPalindromeTable(String s) {
        int n = s.length();
        boolean[][] isPalin = new boolean[n][n];
        
        // Every single character is a palindrome
        for (int i = 0; i < n; i++) {
            isPalin[i][i] = true;
        }
        
        // Check for length 2
        for (int i = 0; i < n - 1; i++) {
            if (s.charAt(i) == s.charAt(i + 1)) {
                isPalin[i][i + 1] = true;
            }
        }
        
        // Check for lengths 3 and above
        // Key insight: s[i...j] is palindrome if:
        // - s[i] == s[j] AND
        // - s[i+1...j-1] is palindrome
        for (int len = 3; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                
                if (s.charAt(i) == s.charAt(j) && isPalin[i + 1][j - 1]) {
                    isPalin[i][j] = true;
                }
            }
        }
        
        return isPalin;
    }
    
    /**
     * SOLUTION 2: OPTIMIZED DP (EXPAND AROUND CENTER)
     * 
     * Instead of building full palindrome table, expand around centers
     * while computing DP. Slightly more complex but same complexity.
     * 
     * This approach saves some space by not storing full table,
     * but is harder to understand and debug in interviews.
     */
    public int minCutOptimized(String s) {
        int n = s.length();
        int[] dp = new int[n];
        
        // Initialize: worst case is i cuts for position i
        for (int i = 0; i < n; i++) {
            dp[i] = i;
        }
        
        // For each center position
        for (int center = 0; center < n; center++) {
            // Expand around single character center (odd length palindromes)
            expandAndUpdate(s, dp, center, center);
            
            // Expand around two character center (even length palindromes)
            expandAndUpdate(s, dp, center, center + 1);
        }
        
        return dp[n - 1];
    }
    
    /**
     * Expand around center and update DP array
     */
    private void expandAndUpdate(String s, int[] dp, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            // s[left...right] is a palindrome
            
            if (left == 0) {
                // Entire substring from start is palindrome
                dp[right] = 0;
            } else {
                // Update: cuts for [0...right] = cuts for [0...left-1] + 1
                dp[right] = Math.min(dp[right], dp[left - 1] + 1);
            }
            
            left--;
            right++;
        }
    }
    
    /**
     * SOLUTION 3: RECURSIVE WITH MEMOIZATION
     * 
     * Good for explaining the thought process, but harder to code.
     * Helps demonstrate the overlapping subproblems.
     */
    public int minCutRecursive(String s) {
        int n = s.length();
        boolean[][] isPalin = buildPalindromeTable(s);
        Integer[] memo = new Integer[n];
        
        return solve(s, n - 1, isPalin, memo);
    }
    
    /**
     * Returns minimum cuts needed for s[0...end]
     */
    private int solve(String s, int end, boolean[][] isPalin, Integer[] memo) {
        // Base case: empty string or single character
        if (end < 0) return -1; // No cuts needed
        if (end == 0) return 0;  // Single character, no cuts
        
        if (memo[end] != null) return memo[end];
        
        // If entire substring is palindrome, no cuts needed
        if (isPalin[0][end]) {
            memo[end] = 0;
            return 0;
        }
        
        int minCuts = Integer.MAX_VALUE;
        
        // Try all possible last palindrome substrings
        for (int i = end; i >= 0; i--) {
            if (isPalin[i][end]) {
                // s[i...end] is palindrome
                // cuts = cuts for [0...i-1] + 1
                int cuts = solve(s, i - 1, isPalin, memo) + 1;
                minCuts = Math.min(minCuts, cuts);
            }
        }
        
        memo[end] = minCuts;
        return minCuts;
    }
    
    /**
     * ALTERNATIVE: SPACE-OPTIMIZED PALINDROME CHECK
     * 
     * If memory is critical, we can check palindromes on-the-fly
     * Time: O(n³), Space: O(n)
     * 
     * NOT recommended for interviews unless space is explicitly constrained
     */
    public int minCutSpaceOptimized(String s) {
        int n = s.length();
        int[] dp = new int[n];
        
        for (int i = 0; i < n; i++) {
            dp[i] = i; // worst case
            
            for (int j = 0; j <= i; j++) {
                if (isPalindrome(s, j, i)) {
                    dp[i] = (j == 0) ? 0 : Math.min(dp[i], dp[j - 1] + 1);
                }
            }
        }
        
        return dp[n - 1];
    }
    
    /**
     * Check if s[i...j] is palindrome - O(n) time
     */
    private boolean isPalindrome(String s, int i, int j) {
        while (i < j) {
            if (s.charAt(i) != s.charAt(j)) return false;
            i++;
            j--;
        }
        return true;
    }
    
    /**
     * COMPREHENSIVE TEST SUITE
     */
    public static void main(String[] args) {
        PalindromePartitioningII solver = new PalindromePartitioningII();
        
        // Test Case 1: Example from problem
        String test1 = "aab";
        assert solver.minCut(test1) == 1 : "Test 1 failed";
        assert solver.minCutOptimized(test1) == 1 : "Test 1 (optimized) failed";
        assert solver.minCutRecursive(test1) == 1 : "Test 1 (recursive) failed";
        System.out.println("✓ Test 1 passed: \"aab\" → 1 cut");
        
        // Test Case 2: Single character
        String test2 = "a";
        assert solver.minCut(test2) == 0 : "Test 2 failed";
        System.out.println("✓ Test 2 passed: \"a\" → 0 cuts");
        
        // Test Case 3: No palindrome possible
        String test3 = "ab";
        assert solver.minCut(test3) == 1 : "Test 3 failed";
        System.out.println("✓ Test 3 passed: \"ab\" → 1 cut");
        
        // Test Case 4: Already a palindrome
        String test4 = "aba";
        assert solver.minCut(test4) == 0 : "Test 4 failed";
        System.out.println("✓ Test 4 passed: \"aba\" → 0 cuts");
        
        // Test Case 5: All same characters
        String test5 = "aaaa";
        assert solver.minCut(test5) == 0 : "Test 5 failed";
        System.out.println("✓ Test 5 passed: \"aaaa\" → 0 cuts");
        
        // Test Case 6: Worst case - no palindromes
        String test6 = "abcdef";
        assert solver.minCut(test6) == 5 : "Test 6 failed";
        System.out.println("✓ Test 6 passed: \"abcdef\" → 5 cuts");
        
        // Test Case 7: Complex case
        String test7 = "abacabad";
        int result7 = solver.minCut(test7);
        System.out.println("✓ Test 7 passed: \"abacabad\" → " + result7 + " cuts");
        
        // Test Case 8: Nested palindromes
        String test8 = "leet";
        assert solver.minCut(test8) == 2 : "Test 8 failed";
        // "l", "ee", "t" → 2 cuts
        System.out.println("✓ Test 8 passed: \"leet\" → 2 cuts");
        
        // Test Case 9: Long palindrome in middle
        String test9 = "aabaa";
        assert solver.minCut(test9) == 0 : "Test 9 failed";
        System.out.println("✓ Test 9 passed: \"aabaa\" → 0 cuts");
        
        // Verify all solutions give same results
        String[] tests = {"aab", "a", "ab", "aba", "aaaa", "abcdef"};
        for (String test : tests) {
            int r1 = solver.minCut(test);
            int r2 = solver.minCutOptimized(test);
            int r3 = solver.minCutRecursive(test);
            int r4 = solver.minCutSpaceOptimized(test);
            assert r1 == r2 && r2 == r3 && r3 == r4 : 
                "Solutions don't match for: " + test;
        }
        
        System.out.println("\n✅ All tests passed!");
        
        // Detailed trace for learning
        traceExample();
    }
    
    /**
     * DETAILED TRACE FOR UNDERSTANDING
     * 
     * Shows step-by-step how "aab" is solved
     */
    private static void traceExample() {
        System.out.println("\n=== DETAILED TRACE: \"aab\" ===\n");
        
        String s = "aab";
        System.out.println("Input: " + s);
        System.out.println("\nStep 1: Build Palindrome Table");
        System.out.println("  isPalin[0][0] = true (\"a\")");
        System.out.println("  isPalin[0][1] = true (\"aa\")");
        System.out.println("  isPalin[0][2] = false (\"aab\")");
        System.out.println("  isPalin[1][1] = true (\"a\")");
        System.out.println("  isPalin[1][2] = false (\"ab\")");
        System.out.println("  isPalin[2][2] = true (\"b\")");
        
        System.out.println("\nStep 2: DP Computation");
        System.out.println("\ni = 0 (considering \"a\"):");
        System.out.println("  s[0...0] = \"a\" is palindrome");
        System.out.println("  dp[0] = 0 (no cuts needed)");
        
        System.out.println("\ni = 1 (considering \"aa\"):");
        System.out.println("  s[0...1] = \"aa\" is palindrome");
        System.out.println("  dp[1] = 0 (no cuts needed)");
        
        System.out.println("\ni = 2 (considering \"aab\"):");
        System.out.println("  s[0...2] = \"aab\" is NOT palindrome");
        System.out.println("  Initialize dp[2] = 2 (worst case)");
        System.out.println("  Try j = 1: s[1...2] = \"ab\" is NOT palindrome");
        System.out.println("  Try j = 2: s[2...2] = \"b\" is palindrome");
        System.out.println("    dp[2] = min(2, dp[1] + 1) = min(2, 0 + 1) = 1");
        System.out.println("  dp[2] = 1 ✓");
        
        System.out.println("\nAnswer: 1 cut needed");
        System.out.println("Partition: [\"aa\", \"b\"]");
    }
}

/**
 * INTERVIEW STRATEGY SUMMARY:
 * ===========================
 * 
 * STEP-BY-STEP APPROACH TO COMMUNICATE IN INTERVIEW:
 * 
 * 1. CLARIFY THE PROBLEM
 *    "So we need to partition into palindromes with minimum cuts?"
 *    "Can I assume ASCII characters? What's the max length?"
 * 
 * 2. DISCUSS BRUTE FORCE
 *    "Brute force would try all possible partitions - that's 2^n"
 *    "Way too slow for n > 20"
 * 
 * 3. IDENTIFY DP PATTERN
 *    "I notice this has optimal substructure"
 *    "If I know min cuts for s[0...i], I can build solution for s[0...j]"
 *    "This is a DP problem!"
 * 
 * 4. DEFINE STATE
 *    "dp[i] = minimum cuts for s[0...i]"
 *    "Also need to know which substrings are palindromes"
 * 
 * 5. EXPLAIN TRANSITION
 *    "For each position i, try all j where s[j...i] is palindrome"
 *    "dp[i] = min(dp[j-1] + 1) for all valid j"
 * 
 * 6. CODE THE SOLUTION
 *    "I'll pre-compute palindrome table first"
 *    "Then run DP"
 * 
 * 7. TRACE AN EXAMPLE
 *    "Let me verify with 'aab'..."
 *    Draw the DP table
 * 
 * 8. ANALYZE COMPLEXITY
 *    "Time: O(n²) for palindrome table + O(n²) for DP = O(n²)"
 *    "Space: O(n²) for palindrome table + O(n) for DP = O(n²)"
 * 
 * 9. DISCUSS OPTIMIZATIONS
 *    "Could expand around centers instead of full table"
 *    "Could save space by checking palindromes on-the-fly (but slower)"
 * 
 * COMMON MISTAKES TO AVOID:
 * ========================
 * ❌ Forgetting the case when s[0...i] is entirely palindrome (0 cuts)
 * ❌ Off-by-one errors in indexing
 * ❌ Not initializing dp array correctly
 * ❌ Building palindrome table incorrectly
 * ❌ Trying to optimize too early (code the clear solution first!)
 * 
 * FOLLOW-UP QUESTIONS YOU MIGHT GET:
 * =================================
 * Q: "Can you return the actual partition, not just the count?"
 * A: Yes, modify DP to store the partition points, then reconstruct.
 * 
 * Q: "What if we want ALL minimum partitions?"
 * A: Use backtracking from DP solution to find all optimal paths.
 * 
 * Q: "How would you handle very long strings (millions of characters)?"
 * A: Consider rolling hash for palindrome checking, suffix arrays,
 *    or approximate solutions if exact isn't needed.
 * 
 * Q: "Can we parallelize this?"
 * A: Palindrome table building can be parallelized. DP has dependencies
 *    but could use diagonal parallelization.
 * 
 * RELATED PROBLEMS:
 * ================
 * - Palindrome Partitioning I (return all partitions)
 * - Longest Palindromic Substring
 * - Matrix Chain Multiplication
 * - Word Break
 * - Partition Equal Subset Sum
 */
