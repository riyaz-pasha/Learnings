import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Longest Palindromic Substring (LeetCode 5)
 * Given a string `s`, return the longest palindromic substring in `s`.
 * 
 * A string is palindromic if it reads the same forward and backward.
 * A substring is a contiguous non-empty sequence of characters within a string.
 * 
 * Constraints:
 * 1 <= s.length <= 1000
 * s consists of only digits and English letters.
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests your ability to compare three 
 * distinct algorithmic paradigms for palindromes and articulate their time/space 
 * trade-offs clearly.
 * 
 * Q: "If multiple palindromic substrings share the maximum length, does it 
 *     matter which one I return?"
 * A: No. For example, in "babad", both "bab" and "aba" have length 3 and are 
 *    valid answers.
 * 
 * Q: "Is the input case-sensitive, and can it include digits?"
 * A: Yes—constraints specify digits and English letters (both uppercase and 
 *    lowercase), so 'A' != 'a'. Standard character equality (`==`) handles this 
 *    directly without normalization.
 * 
 * Q: "Why is 'Expand Around Center' usually preferred over 2D DP in interviews, 
 *     even though both run in O(N^2) time?"
 * A: CRITICAL SENIOR INSIGHT:
 *    1. Space Efficiency: 2D DP allocates an N x N boolean table using O(N^2) 
 *       memory (~1 MB for N = 1000), whereas Expand Around Center uses O(1) 
 *       auxiliary space—just a few integer pointers.
 *    2. Best/Average-Case Pruning: 2D DP always populates all N*(N+1)/2 states 
 *       regardless of input. Expand Around Center aborts immediately on the 
 *       first character mismatch, running in near O(N) time on typical strings 
 *       with short palindromes.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Every palindrome mirrors itself symmetrically around a central point.
 *  - Odd-length palindromes (e.g., 'aba') mirror around a single character.
 *  - Even-length palindromes (e.g., 'abba') mirror around the gap between two 
 *    adjacent characters.
 * 
 * For a string of length N, there are N single-character centers and N - 1 
 * between-character centers, giving 2N - 1 total centers.
 * 
 * At each center, we expand two pointers outward (`leftPointer` and `rightPointer`) 
 * as long as they stay within bounds and their characters match. Whenever we 
 * discover a palindrome longer than our best so far, we record its start index 
 * and length."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Expand Around Center)
 * ----------------------------------------------------------------------------
 * Example: inputString = "babad" (length = 5)
 * 
 * centerIndex = 0 ('b'):
 *   - Odd  (0, 0) -> "b" (length 1) -> New Best: start=0, len=1 ("b")
 *   - Even (0, 1) -> 'b' != 'a' (length 0)
 * 
 * centerIndex = 1 ('a'):
 *   - Odd  (1, 1) -> expand to (0, 2) -> "bab" (length 3) -> New Best: start=0, len=3 ("bab")
 *   - Even (1, 2) -> 'a' != 'b' (length 0)
 * 
 * centerIndex = 2 ('b'):
 *   - Odd  (2, 2) -> expand to (1, 3) -> "aba" (length 3) -> Ties best (3), keep first
 *   - Even (2, 3) -> 'b' != 'a' (length 0)
 * 
 * centerIndex = 3 ('a'):
 *   - Odd  (3, 3) -> "a" (length 1)
 *   - Even (3, 4) -> 'a' != 'd' (length 0)
 * 
 * centerIndex = 4 ('d'):
 *   - Odd  (4, 4) -> "d" (length 1)
 *   - Even (4, 5) -> out of bounds (length 0)
 * 
 * Final Answer: inputString.substring(0, 0 + 3) = "bab".
 */
public class LongestPalindromicSubstring {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Generate every possible substring `[startIndex ... endIndex]` and 
     * recursively verify whether it is a palindrome by comparing outer characters 
     * and shrinking inward.
     * 
     * TIME COMPLEXITY REASONING: O(N^3)
     * - There are N * (N + 1) / 2 = O(N^2) distinct `(startIndex, endIndex)` pairs.
     * - For each pair, `isPalindromeRecursive` takes up to O(N / 2) = O(N) recursive 
     *   steps in the worst case (e.g., a string of identical characters like "aaaa...").
     * - Multiplying pair count by verification cost gives O(N^2) * O(N) = O(N^3).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No auxiliary data structures are allocated.
     * - However, `isPalindromeRecursive` shrinks the range by 2 characters per call, 
     *   creating a recursion call stack of depth up to N / 2 = O(N).
     */
    public String longestPalindromeRecursive(String inputString) {
        // Handle null or empty inputs defensively
        if (inputString == null || inputString.isEmpty()) {
            return "";
        }

        int stringLength = inputString.length();

        // Track the starting index and length of the longest palindrome found so far.
        // Any single character at index 0 is trivially a palindrome of length 1.
        int bestStartIndex = 0;
        int bestLength = 1;

        // Iterate over every possible starting index of a candidate substring
        for (int startIndex = 0; startIndex < stringLength; startIndex++) {
            // Iterate over every possible ending index >= startIndex
            for (int endIndex = startIndex; endIndex < stringLength; endIndex++) {
                // Compute the length of the current candidate substring
                int candidateLength = endIndex - startIndex + 1;

                // Optimization: Only run the expensive palindrome check if this 
                // candidate can actually beat our current best length
                if (candidateLength > bestLength) {
                    boolean isCandidateValid = isPalindromeRecursive(inputString, startIndex, endIndex);

                    if (isCandidateValid) {
                        bestStartIndex = startIndex;
                        bestLength = candidateLength;
                    }
                }
            }
        }

        // Extract and return the longest palindromic substring using the recorded bounds
        int bestEndExclusive = bestStartIndex + bestLength;
        return inputString.substring(bestStartIndex, bestEndExclusive);
    }

    /**
     * Recursive helper that verifies whether `inputString[leftIndex ... rightIndex]`
     * is a valid palindrome.
     */
    private boolean isPalindromeRecursive(String inputString, int leftIndex, int rightIndex) {
        // BASE CASE: If pointers meet (odd length) or cross (even length), 
        // all outer character pairs matched successfully.
        if (leftIndex >= rightIndex) {
            return true;
        }

        // Check if the two outermost characters match
        char leftChar = inputString.charAt(leftIndex);
        char rightChar = inputString.charAt(rightIndex);

        if (leftChar != rightChar) {
            return false;
        }

        // Outer characters match; recursively verify the remaining inner substring
        return isPalindromeRecursive(inputString, leftIndex + 1, rightIndex - 1);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Notice that `isPalindromeRecursive("ababa", 0, 4)` checks `(1, 3)` 
     * and `(2, 2)`, which are the exact same subproblems evaluated when checking 
     * `startIndex = 1, endIndex = 3`. By caching the boolean result of every 
     * `(leftIndex, rightIndex)` pair in a 2D `memoTable`, each subproblem is 
     * solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are N^2 possible `(leftIndex, rightIndex)` states in `memoTable`.
     * - Thanks to memoization, each state transitions in O(1) time (comparing two 
     *   characters and making at most one recursive lookup).
     * - The nested loops iterate over O(N^2) pairs, each performing an O(1) 
     *   amortized lookup -> Total time is O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `memoTable` requires an N x N matrix of `Boolean` references -> O(N^2) heap space.
     * - Recursion stack depth is at most N / 2 -> O(N), which is dominated by O(N^2).
     */
    public String longestPalindromeMemo(String inputString) {
        if (inputString == null || inputString.isEmpty()) {
            return "";
        }

        int stringLength = inputString.length();

        // memoTable[left][right] stores:
        //   null  -> state has not been evaluated yet
        //   true  -> inputString[left ... right] is a palindrome
        //   false -> inputString[left ... right] is NOT a palindrome
        Boolean[][] memoTable = new Boolean[stringLength][stringLength];

        int bestStartIndex = 0;
        int bestLength = 1;

        for (int startIndex = 0; startIndex < stringLength; startIndex++) {
            for (int endIndex = startIndex; endIndex < stringLength; endIndex++) {
                int candidateLength = endIndex - startIndex + 1;

                // Only query the memoized check if this substring is longer than our best
                if (candidateLength > bestLength) {
                    boolean isCandidateValid = isPalindromeMemo(inputString, startIndex, endIndex, memoTable);

                    if (isCandidateValid) {
                        bestStartIndex = startIndex;
                        bestLength = candidateLength;
                    }
                }
            }
        }

        int bestEndExclusive = bestStartIndex + bestLength;
        return inputString.substring(bestStartIndex, bestEndExclusive);
    }

    /**
     * Top-down memoized helper to check if `inputString[leftIndex ... rightIndex]`
     * is a palindrome in O(1) amortized time.
     */
    private boolean isPalindromeMemo(String inputString, int leftIndex, int rightIndex, Boolean[][] memoTable) {
        // Base case: single character or empty interior range is always a palindrome
        if (leftIndex >= rightIndex) {
            return true;
        }

        // Return cached result immediately if this subproblem was already solved
        if (memoTable[leftIndex][rightIndex] != null) {
            return memoTable[leftIndex][rightIndex];
        }

        char leftChar = inputString.charAt(leftIndex);
        char rightChar = inputString.charAt(rightIndex);

        boolean result;
        if (leftChar != rightChar) {
            // Mismatch at the boundaries immediately disqualifies the substring
            result = false;
        } else {
            // Boundaries match; inherit palindrome validity from the inner substring
            result = isPalindromeMemo(inputString, leftIndex + 1, rightIndex - 1, memoTable);
        }

        // Store the computed boolean in the cache before returning
        memoTable[leftIndex][rightIndex] = result;
        return result;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Tabulation 2D)
     * ========================================================================
     * Idea: Eliminate recursion stack overhead by filling an N x N boolean table 
     * iteratively. Because `isPalindromeTable[startIndex][endIndex]` depends on 
     * `isPalindromeTable[startIndex + 1][endIndex - 1]` (row below, column left), 
     * we iterate `startIndex` BACKWARD from `stringLength - 1` down to `0`, and 
     * `endIndex` FORWARD from `startIndex` to `stringLength - 1`.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - The outer loop runs N times (`startIndex` from N - 1 down to 0).
     * - The inner loop runs up to N times (`endIndex` from `startIndex` to N - 1).
     * - Inside the inner loop, every operation (char lookup, array read/write) is O(1).
     * - Total iterations = N * (N + 1) / 2 -> strictly O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `isPalindromeTable` is a primitive `boolean[N][N]` grid -> O(N^2) space.
     * - Unlike Memoization, there is no recursion call stack overhead (O(1) stack).
     */
    public String longestPalindromeTabulation(String inputString) {
        if (inputString == null || inputString.isEmpty()) {
            return "";
        }

        int stringLength = inputString.length();

        // isPalindromeTable[start][end] is true iff inputString[start ... end] is a palindrome
        boolean[][] isPalindromeTable = new boolean[stringLength][stringLength];

        int bestStartIndex = 0;
        int bestLength = 1;

        // Iterate `startIndex` backward so `startIndex + 1` is already computed
        for (int startIndex = stringLength - 1; startIndex >= 0; startIndex--) {
            // Iterate `endIndex` forward so `endIndex - 1` is already computed
            for (int endIndex = startIndex; endIndex < stringLength; endIndex++) {
                // Check whether the outer boundary characters match
                char startChar = inputString.charAt(startIndex);
                char endChar = inputString.charAt(endIndex);
                boolean outerCharsMatch = (startChar == endChar);

                // Calculate the inclusive length of the substring [startIndex ... endIndex]
                int substringLength = endIndex - startIndex + 1;

                // Substrings of length 1 ("a"), 2 ("aa"), or 3 ("aba") only require 
                // matching outer characters because their interior has 0 or 1 character.
                boolean isShortSubstring = (substringLength <= 3);

                // For substrings of length >= 4, the inner substring [startIndex + 1 ... endIndex - 1]
                // must also be a valid palindrome.
                boolean isInnerCorePalindrome = !isShortSubstring && isPalindromeTable[startIndex + 1][endIndex - 1];

                // Mark as palindrome if outer characters match and the core is valid
                if (outerCharsMatch && (isShortSubstring || isInnerCorePalindrome)) {
                    isPalindromeTable[startIndex][endIndex] = true;

                    // Update our global best bounds if we found a strictly longer palindrome
                    if (substringLength > bestLength) {
                        bestStartIndex = startIndex;
                        bestLength = substringLength;
                    }
                }
            }
        }

        int bestEndExclusive = bestStartIndex + bestLength;
        return inputString.substring(bestStartIndex, bestEndExclusive);
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized Expand Around Center (L4/L5 Interview Target)
     * ========================================================================
     * Idea: Instead of storing an N x N table of all substring states, treat 
     * every index (and every gap between adjacent indices) as a palindrome center 
     * and expand outward until characters mismatch or boundaries are hit.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are N single-character centers and N - 1 between-character centers, 
     *   giving 2N - 1 = O(N) total centers.
     * - For each center, `expandFromCenter` advances `leftPointer` and `rightPointer` 
     *   at most N / 2 steps outward -> O(N) worst-case work per center.
     * - Multiplying O(N) centers by O(N) expansion gives O(N^2) worst-case time 
     *   (e.g., "aaaa..."), while terminating in O(1) per center on random strings.
     * 
     * SPACE COMPLEXITY REASONING: O(1) Auxiliary Space
     * - We only maintain a fixed set of primitive integer variables (`bestStartIndex`, 
     *   `bestLength`, `leftPointer`, `rightPointer`) regardless of input size.
     * - (Note: The returned substring itself takes O(N) space for the output string.)
     */
    public String longestPalindromeExpandCenter(String inputString) {
        if (inputString == null || inputString.isEmpty()) {
            return "";
        }

        int stringLength = inputString.length();
        int bestStartIndex = 0;
        int bestLength = 1;

        for (int centerIndex = 0; centerIndex < stringLength; centerIndex++) {
            // Case 1: Odd-length palindromes centered at a single character (e.g., "racecar")
            int oddPalindromeLength = expandFromCenter(inputString, centerIndex, centerIndex);

            // Case 2: Even-length palindromes centered between `centerIndex` and `centerIndex + 1` (e.g., "abba")
            int evenPalindromeLength = expandFromCenter(inputString, centerIndex, centerIndex + 1);

            // Select the longer palindrome discovered from this center position
            int currentMaxLength = Math.max(oddPalindromeLength, evenPalindromeLength);

            // If this center produced a new longest palindrome, compute its start index
            if (currentMaxLength > bestLength) {
                // Mathematical derivation for both odd and even lengths:
                // - Odd  (len = 3, center = 1): (3 - 1) / 2 = 1 -> start = 1 - 1 = 0
                // - Even (len = 4, center = 1): (4 - 1) / 2 = 1 -> start = 1 - 1 = 0
                int halfLengthBeforeCenter = (currentMaxLength - 1) / 2;
                bestStartIndex = centerIndex - halfLengthBeforeCenter;
                bestLength = currentMaxLength;
            }
        }

        int bestEndExclusive = bestStartIndex + bestLength;
        return inputString.substring(bestStartIndex, bestEndExclusive);
    }

    /**
     * Expands outward from `[initialLeft ... initialRight]` while characters match
     * and returns the exact length of the maximal palindrome around this center.
     */
    private int expandFromCenter(String inputString, int initialLeft, int initialRight) {
        int stringLength = inputString.length();
        int leftPointer = initialLeft;
        int rightPointer = initialRight;

        // Expand outward one character on each side as long as indices are valid and characters match
        while (leftPointer >= 0
                && rightPointer < stringLength
                && inputString.charAt(leftPointer) == inputString.charAt(rightPointer)) {
            leftPointer--;
            rightPointer++;
        }

        // Loop terminates when `leftPointer` and `rightPointer` have stepped ONE position 
        // past the valid palindrome boundaries.
        // Valid palindrome indices are `[leftPointer + 1 ... rightPointer - 1]`.
        // Length = (rightPointer - 1) - (leftPointer + 1) + 1 = rightPointer - leftPointer - 1.
        int validPalindromeLength = rightPointer - leftPointer - 1;
        return validPalindromeLength;
    }

    /**
     * ========================================================================
     * APPROACH 5: Manacher's Algorithm (L5 Linear-Time Bonus)
     * ========================================================================
     * Idea: Expand Around Center re-scans characters inside already-discovered 
     * palindromes. Manacher's Algorithm eliminates redundant comparisons by:
     *   1. Inserting boundary delimiters (`#`) between every character so both 
     *      odd and even palindromes become odd-length palindromes centered on 
     *      a single array index, plus sentinels (`^` and `$`) to avoid bounds checks.
     *   2. Tracking the rightmost palindrome window `[currentWindowCenter, currentWindowRightEdge]`.
     *      Any index `i` inside this window has a symmetric `mirrorIndex` on the 
     *      left side of `currentWindowCenter`, allowing us to initialize `palindromeRadii[i]` 
     *      without re-comparing characters already known to match!
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - Building `transformedChars` takes O(2N + 3) = O(N) time.
     * - In the main loop, `currentWindowRightEdge` only ever moves strictly to the 
     *   right. Every execution of the inner `while` loop increments `palindromeRadii[i]` 
     *   and subsequently pushes `currentWindowRightEdge` forward by 1. Since 
     *   `currentWindowRightEdge` cannot exceed `2N + 2`, the inner `while` loop 
     *   executes at most O(N) times TOTAL across the entire algorithm!
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `transformedChars` has size `2N + 3` -> O(N) space.
     * - `palindromeRadii` has size `2N + 3` -> O(N) space.
     */
    public String longestPalindromeManacher(String inputString) {
        if (inputString == null || inputString.isEmpty()) {
            return "";
        }

        int originalLength = inputString.length();

        // Step 1: Transform `inputString` into sentinel-padded delimiter format.
        // Example: "aba" -> "^#a#b#a#$" (length = 2 * 3 + 3 = 9)
        int transformedLength = 2 * originalLength + 3;
        char[] transformedChars = new char[transformedLength];
        transformedChars[0] = '^'; // Start sentinel (never matches end sentinel '$')
        transformedChars[transformedLength - 1] = '$'; // End sentinel

        for (int index = 0; index < originalLength; index++) {
            int hashPosition = 2 * index + 1;
            int charPosition = 2 * index + 2;
            transformedChars[hashPosition] = '#';
            transformedChars[charPosition] = inputString.charAt(index);
        }
        // Place trailing '#' before the end sentinel '$'
        transformedChars[transformedLength - 2] = '#';

        // Step 2: Compute palindrome radius at every index in `transformedChars`.
        // Because of '#' separators, `palindromeRadii[i]` equals the exact length 
        // of the corresponding palindrome in `inputString`!
        int[] palindromeRadii = new int[transformedLength];
        int currentWindowCenter = 0;
        int currentWindowRightEdge = 0;

        int maxPalindromeRadius = 0;
        int maxPalindromeCenter = 0;

        // Loop skips sentinels at index 0 ('^') and index `transformedLength - 1` ('$')
        for (int index = 1; index < transformedLength - 1; index++) {
            // Find the symmetric mirror index of `index` across `currentWindowCenter`
            int mirrorIndex = 2 * currentWindowCenter - index;

            // If `index` lies inside the rightmost known palindrome boundary, we can safely 
            // reuse its mirror's radius up to the boundary edge without re-checking characters
            if (index < currentWindowRightEdge) {
                int distanceToRightEdge = currentWindowRightEdge - index;
                palindromeRadii[index] = Math.min(distanceToRightEdge, palindromeRadii[mirrorIndex]);
            }

            // Attempt to expand the palindrome centered at `index` beyond its initial radius.
            // Sentinels '^' and '$' at the ends prevent out-of-bounds array accesses.
            while (transformedChars[index + 1 + palindromeRadii[index]]
                    == transformedChars[index - 1 - palindromeRadii[index]]) {
                palindromeRadii[index]++;
            }

            // If this palindrome extends past `currentWindowRightEdge`, update the active window
            int thisPalindromeRightEdge = index + palindromeRadii[index];
            if (thisPalindromeRightEdge > currentWindowRightEdge) {
                currentWindowCenter = index;
                currentWindowRightEdge = thisPalindromeRightEdge;
            }

            // Record the global maximum radius and its center index
            if (palindromeRadii[index] > maxPalindromeRadius) {
                maxPalindromeRadius = palindromeRadii[index];
                maxPalindromeCenter = index;
            }
        }

        // Step 3: Map `(maxPalindromeCenter, maxPalindromeRadius)` back to indices in `inputString`
        int leftBoundaryInTransformed = maxPalindromeCenter - maxPalindromeRadius;
        int originalStartIndex = leftBoundaryInTransformed / 2;
        int originalEndExclusive = originalStartIndex + maxPalindromeRadius;

        return inputString.substring(originalStartIndex, originalEndExclusive);
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new LongestPalindromicSubstring();

        record TestCase(String input, List<String> validOutputs) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase("babad", List.of("bab", "aba")),         // Odd-length palindrome
            new TestCase("cbbd", List.of("bb")),                  // Even-length palindrome
            new TestCase("a", List.of("a")),                      // Single character edge case
            new TestCase("ac", List.of("a", "c")),                // No multi-char palindrome
            new TestCase("racecar", List.of("racecar")),          // Entire string is palindrome
            new TestCase("forgeeksskeegfor", List.of("geeksskeeg")),
            new TestCase("abacdfgdcaba", List.of("aba"))          // LCS trap test case!
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Input         : \"" + tc.input + "\"");
            System.out.println("Valid Answers : " + tc.validOutputs);

            System.out.println("Recursive (Brute) : \"" + solver.longestPalindromeRecursive(tc.input) + "\"");
            System.out.println("Memoization       : \"" + solver.longestPalindromeMemo(tc.input) + "\"");
            System.out.println("Tabulation 2D     : \"" + solver.longestPalindromeTabulation(tc.input) + "\"");
            System.out.println("Expand Center     : \"" + solver.longestPalindromeExpandCenter(tc.input) + "\"");
            System.out.println("Manacher O(N)     : \"" + solver.longestPalindromeManacher(tc.input) + "\"");
            System.out.println();
        }
    }
}

















































class LongestPalindromeSubstring {

    public String longestPalindrome(String s) {
        if (s.length() <= 1)
            return s;

        String maxStr = s.substring(0, 1);
        for (int i = 0; i < s.length(); i++) {
            String odd = expandFromCenter(s, i, i);
            String even = expandFromCenter(s, i, i + 1);
            if (odd.length() > maxStr.length())
                maxStr = odd;
            if (even.length() > maxStr.length())
                maxStr = even;
        }

        return maxStr;
    }

    private String expandFromCenter(String s, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            left--;
            right++;
        }
        return s.substring(left + 1, right);
    }

}

class LongestPalindromeSubstring11 {

    // 🧮 Complexity:
    // Time: O(n²)
    // Space: O(1)
    public String longestPalindrome(String s) {
        if (s == null || s.length() < 1)
            return "";

        int start = 0, end = 0;

        for (int i = 0; i < s.length(); i++) {
            int len1 = expandFromCenter(s, i, i); // odd length
            int len2 = expandFromCenter(s, i, i + 1); // even length
            int len = Math.max(len1, len2);

            if (len > end - start) {
                start = i - (len - 1) / 2;
                end = i + len / 2;
            }
        }

        return s.substring(start, end + 1);
    }

    private int expandFromCenter(String s, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            left--;
            right++;
        }
        return right - left - 1;
    }

}

class LongestPalindromeSubstring2 {

    public String longestPalindrome(String s) {
        int n = s.length();
        if (n <= 1)
            return s;

        int start = 0, maxLen = 1;

        boolean[][] dp = new boolean[n][n];
        for (int diag = 0; diag < n; diag++) {
            dp[diag][diag] = true;
        }

        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + (len - 1);
                if (s.charAt(i) == s.charAt(j)) {
                    if (len == 2 || dp[i + 1][j - 1]) {
                        dp[i][j] = true;
                        if (len > maxLen) {
                            maxLen = len;
                            start = i;
                        }
                    }
                }
            }
        }

        return s.substring(start, start + maxLen);
    }

}

/*
 * Longest Palindromic Substring — Dynamic Programming Approach
 * -------------------------------------------------------------
 *
 * 🎯 Goal:
 *   - Find the longest substring in a given string `s` that reads the same forward and backward.
 *
 * 💡 Core Idea:
 *   - Use a 2D DP table: dp[i][j] is true if the substring s[i..j] is a palindrome.
 *
 * 🧠 Reasoning:
 *   - A string is a palindrome if:
 *       1. The first and last characters match, i.e., s[i] == s[j]
 *       2. The inner substring s[i+1..j-1] is also a palindrome
 *   - We build from short substrings to longer ones so inner results are already computed.
 *
 * ✅ Base Cases:
 *   - All substrings of length 1 are palindromes → dp[i][i] = true
 *   - Substrings of length 2 are palindromes if both characters match → dp[i][i+1] = (s[i] == s[i+1])
 *
 * 🔁 Recurrence:
 *   - For substring s[i..j] (length ≥ 3):
 *       dp[i][j] = true if s[i] == s[j] and dp[i+1][j-1] == true
 *
 * 📦 Tracking:
 *   - Track the start index and max length whenever a longer palindrome is found.
 *
 * 🔍 Example Trace (s = "babad"):
 *     i\j  0 1 2 3 4
 *         b a b a d
 *      0  T F T F F
 *      1    T F T F
 *      2      T F F
 *      3        T F
 *      4          T
 *   - Longest palindromic substring = "bab" or "aba"
 *
 * 🧮 Complexity:
 *   - Time: O(n²) → We fill half of an n x n table
 *   - Space: O(n²) → To store the DP table
 *
 * 📌 Easy to Remember:
 *   1. Palindromes grow from inside → out
 *   2. Expand when ends match and middle is a palindrome
 *   3. Fill table diagonally by increasing substring length
 *
 * 🛠 Tip:
 *   - Always check shorter substrings first so inner results are available for longer ones
 */

class LongestPalindromicSubstring {

    // Time Complexity: O(N^2)
    // Space Complexity: O(N^2)
    public String longestPalindrome(String s) {
        if (s == null || s.length() < 1) {
            return "";
        }

        int n = s.length();
        boolean[][] dp = new boolean[n][n];

        int maxLength = 0;
        int startIndex = 0;

        // Base cases: Substrings of length 1
        for (int i = 0; i < n; i++) {
            dp[i][i] = true;
            if (1 > maxLength) {
                maxLength = 1;
                startIndex = i;
            }
        }

        // Base cases: Substrings of length 2
        for (int i = 0; i < n - 1; i++) {
            if (s.charAt(i) == s.charAt(i + 1)) {
                dp[i][i + 1] = true;
                if (2 > maxLength) {
                    maxLength = 2;
                    startIndex = i;
                }
            }
        }

        // Fill the DP table for lengths from 3 to n
        // 'length' represents the current length of the substring
        for (int length = 3; length <= n; length++) {
            // 'i' represents the starting index of the substring
            for (int i = 0; i <= n - length; i++) {
                // 'j' represents the ending index of the substring
                int j = i + length - 1;

                // Check if the outer characters match AND the inner substring is a palindrome
                if (s.charAt(i) == s.charAt(j) && dp[i + 1][j - 1]) {
                    dp[i][j] = true;
                    // If a longer palindrome is found, update maxLength and startIndex
                    if (length > maxLength) {
                        maxLength = length;
                        startIndex = i;
                    }
                }
            }
        }

        // Return the longest palindromic substring using startIndex and maxLength
        return s.substring(startIndex, startIndex + maxLength);
    }

    public static void main(String[] args) {
        LongestPalindromicSubstring solver = new LongestPalindromicSubstring();

        // Test cases
        System.out.println("String: babad -> Longest Palindrome: "
                + solver.longestPalindrome("babad"));
        // Expected:
        // "bab" or
        // "aba"
        System.out.println("String: cbbd -> Longest Palindrome: "
                + solver.longestPalindrome("cbbd"));
        // Expected: "bb"
        System.out.println("String: a -> Longest Palindrome: "
                + solver.longestPalindrome("a"));
        // Expected: "a"
        System.out.println("String: ac -> Longest Palindrome: "
                + solver.longestPalindrome("ac"));
        // Expected: "a" or
        // "c"
        System.out.println("String: racecar -> Longest Palindrome: "
                + solver.longestPalindrome("racecar"));
        // Expected:
        // "racecar"
        System.out.println(
                "String: forgeeksskeegfor -> Longest Palindrome: "
                        + solver.longestPalindrome("forgeeksskeegfor"));
        // Expected:
        // "geeksskeeg"
    }
}

/*
 * Longest Palindromic Substring — Manacher’s Algorithm (O(n) Time)
 * -----------------------------------------------------------------
 *
 * 🎯 Goal:
 *   - Find the longest palindromic substring in linear time, O(n).
 *
 * 💡 Key Insight:
 *   - Every palindrome has symmetry. By keeping track of the center and right edge of 
 *     the currently known longest palindrome, we can reduce unnecessary comparisons.
 *
 * 🔄 Preprocessing:
 *   - Transform the string `s` by inserting a special character (e.g. '#') between each character
 *     and at the beginning and end. This handles both odd and even length palindromes uniformly.
 *     Example: "abba" → "^#a#b#b#a#$"
 *
 * 🧠 Core Idea:
 *   - Use an array `P[i]` to store the radius of the palindrome centered at position `i` 
 *     in the transformed string.
 *   - Maintain two variables:
 *       - `center`: Center of the current right-most palindrome
 *       - `right`: Right edge (farthest reach) of that palindrome
 *   - For each position `i`:
 *       1. Mirror `i_mirror = 2 * center - i`
 *       2. If `i` is within the current right boundary:
 *           Set `P[i] = min(right - i, P[i_mirror])`
 *       3. Expand around `i` to find the maximum radius of palindrome centered at `i`
 *       4. Update `center` and `right` if the palindrome at `i` goes beyond `right`
 *
 * 🧮 Example Trace:
 *   For s = "abba", transformed = "^#a#b#b#a#$"
 *   Index:        0 1 2 3 4 5 6 7 8 9 10 11 12
 *   Char:         ^ # a # b # b # a # $ 
 *   Palindrome:     0 1 0 3 0 1 0 3 0 1
 *   Max center = 7 → longest palindrome radius = 3
 *   Start index in original string = (centerIndex - maxLen) / 2
 *
 * 🚀 Final Step:
 *   - Extract the original substring from `s` using the center and length of the max palindrome
 *
 * 🧠 Complexity:
 *   - Time: O(n)
 *   - Space: O(n) → for transformed string and radius array
 *
 * 📌 Easy to Remember:
 *   1. Insert `#` to normalize even/odd cases
 *   2. Use symmetry to avoid redundant expansions
 *   3. Expand only when necessary, track farthest right reach
 *
 * 🧠 Summary in One Line:
 *   Expand around centers with a twist: reuse previously known palindromes via symmetry.
 */

class LongestPalindromicSubstring5 {

    public String longestPalindrome(String s) {
        if (s == null || s.length() == 0) return "";

        // Step 1: Preprocess the string to handle even/odd length uniformly
        StringBuilder t = new StringBuilder("^");  // Start sentinel
        for (char c : s.toCharArray()) {
            t.append('#').append(c);
        }
        t.append("#$");  // End sentinel
        String str = t.toString();
        int n = str.length();

        // Step 2: Array to store the radius of palindrome at each center
        int[] p = new int[n];
        int center = 0, right = 0;

        // Step 3: Core logic
        for (int i = 1; i < n - 1; i++) {
            int mirror = 2 * center - i;

            // If i is within the right boundary, use mirror's radius as starting point
            if (i < right) {
                p[i] = Math.min(right - i, p[mirror]);
            }

            // Try to expand around i
            while (str.charAt(i + (p[i] + 1)) == str.charAt(i - (p[i] + 1))) {
                p[i]++;
            }

            // Update center and right if expanded palindrome goes beyond right
            if (i + p[i] > right) {
                center = i;
                right = i + p[i];
            }
        }

        // Step 4: Find the maximum palindrome length and its center
        int maxLen = 0, centerIndex = 0;
        for (int i = 1; i < n - 1; i++) {
            if (p[i] > maxLen) {
                maxLen = p[i];
                centerIndex = i;
            }
        }

        // Step 5: Convert back to original string indices
        int start = (centerIndex - maxLen) / 2;
        return s.substring(start, start + maxLen);
    }

}
