import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Longest Arithmetic Subsequence of Given Difference (LC 1218)
 * Given an integer array `arr` and an integer `difference`, return the length
 * of the longest subsequence in `arr` which is an arithmetic sequence such that
 * the difference between adjacent elements in the subsequence equals `difference`.
 * 
 * A subsequence is a sequence derived from `arr` by deleting some or no elements
 * without changing the order of the remaining elements.
 * 
 * Constraints:
 * 1 <= arr.length <= 10^5
 * -10^4 <= arr[i], difference <= 10^4
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests how you transform an O(N^2) Longest
 * Increasing Subsequence (LIS) scan into a single-pass O(N) Value-Indexed DP
 * whenever the predecessor relationship is an exact equality (`prevVal = currVal - diff`).
 * 
 * Q: "Why can't we use an O(N^2) nested-loop DP like LeetCode 1027 (Longest
 *     Arithmetic Subsequence)?"
 * A: Look at the input size constraint: `arr.length <= 10^5`!
 *    - In LeetCode 1027, `N <= 1500` and `difference` is unknown, so we have to
 *      scan all `j < i` (`~1.1 * 10^6` pairs).
 *    - Here, `N = 10^5`, so an O(N^2) algorithm performs `~5 * 10^9` operations
 *      and strictly Time Limits Exceeds (TLE).
 *    - Because `difference` is FIXED, for any `currentValue = arr[i]`, we do
 *      NOT need to scan all earlier indices `j < i`! There is only ONE exact
 *      value that can precede `currentValue`:
 *        `requiredPreviousValue = currentValue - difference`
 *      By indexing our DP table by **element value** instead of **array index**,
 *      we look up the longest chain ending at `requiredPreviousValue` in O(1) time!
 * 
 * Q: "What if `difference == 0` and `arr` contains duplicate elements?"
 * A: Suppose `arr = [5, 5, 5]` and `difference = 0`.
 *    - Index 0 (`5`): `requiredPreviousValue = 5 - 0 = 5` (not seen yet -> length 1).
 *      Store `dp[5] = 1`.
 *    - Index 1 (`5`): `requiredPreviousValue = 5 - 0 = 5` (exists with length 1 -> length 2).
 *      Update `dp[5] = 2`.
 *    - Index 2 (`5`): `requiredPreviousValue = 5 - 0 = 5` (exists with length 2 -> length 3).
 *      Update `dp[5] = 3`.
 *    Because we look up `dp[requiredPreviousValue]` BEFORE overwriting `dp[currentValue]`,
 *    `difference == 0` works seamlessly without any special-case branching!
 * 
 * Q: "What if `arr` contains multiple occurrences of the same value when
 *     `difference != 0` (e.g., `arr = [3, 5, 3, 5, 7], difference = 2`)?"
 * A: At index 2 (`3`), `dp[3] = Math.max(old dp[3], dp[1] + 1) = 1`, which
 *    preserves the best length ending at `3`. Even simpler: any earlier
 *    occurrence of `v` has at least as many future elements after it as a later
 *    occurrence of `v`, so `dp[v]` is monotonically non-decreasing as we sweep
 *    left-to-right!
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `longestEndingAtValue[v]` as the length of the longest arithmetic
 * subsequence with step `difference` ending specifically at value `v` among
 * all elements processed so far.
 * 
 * As we iterate left-to-right through `currentValue` in `arr`:
 *   1. Compute the unique predecessor value needed to extend an existing chain:
 *        `requiredPreviousValue = currentValue - difference`
 *   2. Query `previousChainLength = longestEndingAtValue.getOrDefault(requiredPreviousValue, 0)`.
 *   3. Extending that chain with `currentValue` gives `candidateLength = previousChainLength + 1`.
 *      (If `requiredPreviousValue` was never seen before, `previousChainLength` is 0,
 *       so `candidateLength` naturally defaults to `0 + 1 = 1`.)
 *   4. Record `longestEndingAtValue[currentValue] = candidateLength` and update
 *      `globalMaxLength = Math.max(globalMaxLength, candidateLength)`."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Value-Indexed DP)
 * ----------------------------------------------------------------------------
 * Example: arr = [1, 5, 7, 8, 5, 3, 4, 2, 1], difference = -2
 * 
 * Sweep left-to-right (`requiredPreviousValue = currentValue - (-2) = currentValue + 2`):
 *   - idx 0, val = 1: needs  3 -> not found (0) -> dp[1] = 1, max = 1
 *   - idx 1, val = 5: needs  7 -> not found (0) -> dp[5] = 1, max = 1
 *   - idx 2, val = 7: needs  9 -> not found (0) -> dp[7] = 1, max = 1
 *   - idx 3, val = 8: needs 10 -> not found (0) -> dp[8] = 1, max = 1
 *   - idx 4, val = 5: needs  7 -> found dp[7]=1 -> dp[5] = 2, max = 2  ([7, 5])
 *   - idx 5, val = 3: needs  5 -> found dp[5]=2 -> dp[3] = 3, max = 3  ([7, 5, 3])
 *   - idx 6, val = 4: needs  6 -> not found (0) -> dp[4] = 1, max = 3
 *   - idx 7, val = 2: needs  4 -> found dp[4]=1 -> dp[2] = 2, max = 3  ([4, 2])
 *   - idx 8, val = 1: needs  3 -> found dp[3]=3 -> dp[1] = 4, max = 4  ([7, 5, 3, 1])
 * 
 * Final Answer: 4.
 */
public class LongestArithmeticSubsequenceOfGivenDifference {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Treat every index `startIndex` as the first element of a candidate
     * arithmetic subsequence. From `currentIndex`, scan forward for every
     * later element equal to `arr[currentIndex] + difference` and recursively
     * compute the longest continuation from there.
     * 
     * TIME COMPLEXITY REASONING: O(2^N)
     * - Let `N = arr.length`.
     * - In the worst case where `difference == 0` and all elements are equal
     *   (e.g., `[5, 5, 5, ..., 5]`), index `i` matches all `N - i - 1` later
     *   indices. The recurrence `T(i) = 1 + sum_{j = i+1 .. N-1} T(j)` simplifies
     *   to `T(i) = 2 * T(i + 1)`, resulting in O(2^N) recursive calls across the
     *   recursion tree, with O(1) work per call.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No heap cache structures are allocated.
     * - Every recursive step strictly advances `currentIndex` forward by at
     *   least 1, bounding the maximum recursion call stack depth to `N` frames
     *   -> O(N) stack space.
     */
    public int longestSubsequenceRecursive(int[] numbers, int difference) {
        if (numbers == null || numbers.length == 0) {
            return 0;
        }

        int arrayLength = numbers.length;
        int globalMaxLength = 1;

        // Evaluate every index as a potential starting element of the subsequence
        for (int startIndex = 0; startIndex < arrayLength; startIndex++) {
            int lengthFromStart = solveFromIndexRecursive(numbers, startIndex, difference);

            if (lengthFromStart > globalMaxLength) {
                globalMaxLength = lengthFromStart;
            }
        }

        return globalMaxLength;
    }

    /**
     * Recursive helper returning the maximum length of an arithmetic subsequence
     * with step `difference` STARTING specifically at `numbers[currentIndex]`.
     */
    private int solveFromIndexRecursive(int[] numbers, int currentIndex, int difference) {
        // Base length is 1 (`numbers[currentIndex]` itself forms a valid 1-element sequence)
        int bestLengthFromHere = 1;

        int currentValue = numbers[currentIndex];
        int expectedNextValue = currentValue + difference;

        // Scan forward through all subsequent indices for valid next elements
        for (int nextIndex = currentIndex + 1; nextIndex < numbers.length; nextIndex++) {
            if (numbers[nextIndex] == expectedNextValue) {
                int suffixLength = solveFromIndexRecursive(numbers, nextIndex, difference);
                int candidateLength = 1 + suffixLength;

                if (candidateLength > bestLengthFromHere) {
                    bestLengthFromHere = candidateLength;
                }
            }
        }

        return bestLengthFromHere;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Index-Based Memoization)
     * ========================================================================
     * Idea: Cache the longest arithmetic subsequence starting at each `currentIndex`
     * in a 1D `memoTable[currentIndex]`, eliminating redundant suffix traversals.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are `N` unique states (`currentIndex` from `0` to `N - 1`).
     * - Each state is computed once and cached in `memoTable`.
     * - Computing state `i` scans all `N - i - 1` elements to its right to find
     *   matches, doing O(1) work per element -> sum_{i=0..N-1} (N - i - 1) = O(N^2).
     *   (Note: While O(N^2) improves dramatically over O(2^N), it still exceeds
     *   time limits when `N = 10^5`—motivating Value-Indexed DP in Approach 3.)
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `memoTable` allocates a 1D primitive `int[]` array of size `N` -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack space.
     */
    public int longestSubsequenceMemo(int[] numbers, int difference) {
        if (numbers == null || numbers.length == 0) {
            return 0;
        }

        int arrayLength = numbers.length;

        // memoTable[i] caches the longest arithmetic subsequence starting at index `i`
        int[] memoTable = new int[arrayLength];
        Arrays.fill(memoTable, -1);

        int globalMaxLength = 1;

        for (int startIndex = 0; startIndex < arrayLength; startIndex++) {
            int lengthFromStart = solveFromIndexMemo(numbers, startIndex, difference, memoTable);

            if (lengthFromStart > globalMaxLength) {
                globalMaxLength = lengthFromStart;
            }
        }

        return globalMaxLength;
    }

    /**
     * Top-down memoized helper returning the longest arithmetic subsequence
     * starting at `currentIndex`.
     */
    private int solveFromIndexMemo(
        int[] numbers,
        int currentIndex,
        int difference,
        int[] memoTable
    ) {
        // Cache Hit: Return the already-computed length in O(1) time
        if (memoTable[currentIndex] != -1) {
            return memoTable[currentIndex];
        }

        int bestLengthFromHere = 1;
        int currentValue = numbers[currentIndex];
        int expectedNextValue = currentValue + difference;

        for (int nextIndex = currentIndex + 1; nextIndex < numbers.length; nextIndex++) {
            if (numbers[nextIndex] == expectedNextValue) {
                int suffixLength = solveFromIndexMemo(numbers, nextIndex, difference, memoTable);
                int candidateLength = 1 + suffixLength;

                if (candidateLength > bestLengthFromHere) {
                    bestLengthFromHere = candidateLength;
                }
            }
        }

        // Cache the finalized result before returning
        memoTable[currentIndex] = bestLengthFromHere;
        return bestLengthFromHere;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Value-Indexed HashMap DP (L4/L5 General Target)
     * ========================================================================
     * Idea: Flip the DP state from **index-based** (`dp[index]`) to **value-based**
     * (`longestEndingAtValue.get(value)`).
     * 
     * As we sweep left-to-right across `numbers`:
     *   - For `currentValue`, the ONLY value that can precede it in a valid
     *     subsequence is `requiredPreviousValue = currentValue - difference`.
     *   - Look up `previousChainLength = longestEndingAtValue.getOrDefault(requiredPreviousValue, 0)`
     *     in O(1) expected time.
     *   - The longest chain ending at `currentValue` becomes `previousChainLength + 1`.
     * 
     * Why is this general solution critical? It works for ANY 32-bit integer
     * values (`-10^9 <= arr[i] <= 10^9`) without needing value-range bounds!
     * 
     * TIME COMPLEXITY REASONING: O(N) Expected
     * - We perform a single linear pass over the `N` elements of `numbers`.
     * - For each element, we execute one `HashMap.getOrDefault` and one
     *   `HashMap.put`, each running in O(1) expected amortized time -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - In the worst case where all `N` elements in `numbers` are distinct,
     *   `longestEndingAtValue` stores `N` key-value entries -> O(N) heap space.
     */
    public int longestSubsequenceHashMap(int[] numbers, int difference) {
        if (numbers == null || numbers.length == 0) {
            return 0;
        }

        // Maps `elementValue -> length of longest arithmetic subsequence ending at elementValue`
        Map<Integer, Integer> longestEndingAtValue = new HashMap<>(numbers.length);

        int globalMaxLength = 1;

        for (int currentValue : numbers) {
            // Compute the exact predecessor value required by the arithmetic progression
            int requiredPreviousValue = currentValue - difference;

            // Retrieve the best chain length ending at `requiredPreviousValue` (0 if none exists)
            int previousChainLength = longestEndingAtValue.getOrDefault(requiredPreviousValue, 0);

            // Extending that chain by `currentValue` increases its length by 1
            int updatedChainLength = previousChainLength + 1;

            // Store the updated chain length ending at `currentValue`
            longestEndingAtValue.put(currentValue, updatedChainLength);

            // Track the overall longest subsequence seen so far
            if (updatedChainLength > globalMaxLength) {
                globalMaxLength = updatedChainLength;
            }
        }

        return globalMaxLength;
    }

    /**
     * ========================================================================
     * APPROACH 4: Value-Offset Primitive Array DP (L5 Low-Latency Target)
     * ========================================================================
     * Idea: Exploit the problem's tight value bounds (`-10^4 <= arr[i], difference <= 10^4`).
     * Instead of allocating a `HashMap` with `Integer` autoboxing, hash table
     * bucket arrays, and `Map.Entry` node objects, map every possible array value
     * `v` in `[-10_000, +10_000]` directly into a dense primitive `int[]` array
     * of size `20_001` via `index = v + 10_000`!
     * 
     * Notice the boundary check on `requiredPreviousValue = currentValue - difference`:
     * Because `currentValue` and `difference` can each be `+/-10,000`, their
     * difference can range from `-20,000` to `+20,000`. If `requiredPreviousValue`
     * falls outside `[-10_000, +10_000]`, it is guaranteed NOT to exist anywhere
     * in `numbers`, so `previousChainLength` is immediately `0`.
     * 
     * TIME COMPLEXITY REASONING: O(N + V)
     * - Where `N = numbers.length` and `V = 20,001` (the fixed value domain size).
     * - Allocating and zero-initializing `longestEndingAtValue` takes O(V) time.
     * - The single pass over `numbers` executes `N` iterations, performing O(1)
     *   primitive array reads and writes with zero object allocation -> O(N + V)
     *   time (typically ~5x–8x faster than `HashMap` in JVM benchmarks).
     * 
     * SPACE COMPLEXITY REASONING: O(V) = O(1) Auxiliary Space
     * - `longestEndingAtValue` allocates a fixed-size primitive `int[20_001]` array
     *   (~80 KB regardless of whether `N` is 10 or 100,000) -> O(V) space.
     */
    public int longestSubsequenceOffsetArray(int[] numbers, int difference) {
        if (numbers == null || numbers.length == 0) {
            return 0;
        }

        final int MIN_ALLOWED_VALUE = -10_000;
        final int MAX_ALLOWED_VALUE = 10_000;
        final int VALUE_OFFSET = 10_000;
        final int DOMAIN_SIZE = MAX_ALLOWED_VALUE - MIN_ALLOWED_VALUE + 1; // 20,001

        // longestEndingAtValue[v + VALUE_OFFSET] stores the longest arithmetic subsequence
        // ending at value `v` (initialized to 0 by default in Java)
        int[] longestEndingAtValue = new int[DOMAIN_SIZE];

        int globalMaxLength = 1;

        for (int currentValue : numbers) {
            int requiredPreviousValue = currentValue - difference;

            // Check whether `requiredPreviousValue` lies within the valid element domain
            int previousChainLength = 0;
            boolean isPredecessorInDomain = (requiredPreviousValue >= MIN_ALLOWED_VALUE)
                    && (requiredPreviousValue <= MAX_ALLOWED_VALUE);

            if (isPredecessorInDomain) {
                int predecessorBucketIndex = requiredPreviousValue + VALUE_OFFSET;
                previousChainLength = longestEndingAtValue[predecessorBucketIndex];
            }

            int updatedChainLength = previousChainLength + 1;

            // Write the updated chain length into `currentValue`'s direct-mapped bucket
            int currentBucketIndex = currentValue + VALUE_OFFSET;
            longestEndingAtValue[currentBucketIndex] = updatedChainLength;

            if (updatedChainLength > globalMaxLength) {
                globalMaxLength = updatedChainLength;
            }
        }

        return globalMaxLength;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new LongestArithmeticSubsequenceOfGivenDifference();

        record TestCase(int[] arr, int difference, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[]{1, 2, 3, 4}, 1, 4),                      // Example 1: positive diff (+1)
            new TestCase(new int[]{1, 3, 5, 7}, 1, 1),                      // Example 2: no matching step -> length 1
            new TestCase(new int[]{1, 5, 7, 8, 5, 3, 4, 2, 1}, -2, 4),      // Example 3: negative diff (-2) -> [7,5,3,1]
            new TestCase(new int[]{5, 5, 5, 5}, 0, 4),                      // Zero difference with duplicates
            new TestCase(new int[]{3, 0, -3, 4, -4, 7, 6}, 3, 2),           // Mixed signs ([-3, 0, 3] not in order -> [3, 6] or [4, 7])
            new TestCase(new int[]{-10000, 0, 10000}, 10000, 3),            // Extreme domain boundary values
            new TestCase(new int[]{10000, -10000}, -20000, 2)               // Extreme difference boundary (-20,000)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Array      : " + Arrays.toString(tc.arr));
            System.out.println("Difference : " + tc.difference);
            System.out.println("Expected   : " + tc.expected);

            // Guard plain O(2^N) recursion against exponential blowup on larger arrays
            if (tc.arr.length <= 15) {
                System.out.println("Recursive (Brute)  : " + solver.longestSubsequenceRecursive(tc.arr, tc.difference));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 15)");
            }

            System.out.println("Memoization        : " + solver.longestSubsequenceMemo(tc.arr, tc.difference));
            System.out.println("HashMap DP O(N)    : " + solver.longestSubsequenceHashMap(tc.arr, tc.difference));
            System.out.println("Offset Array O(N+V): " + solver.longestSubsequenceOffsetArray(tc.arr, tc.difference));
            System.out.println();
        }
    }
}








































import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class LongestArithmeticSubsequenceGivenDifference {

    /*
     * LeetCode 1218:
     * Longest Arithmetic Subsequence of Given Difference
     *
     * An arithmetic subsequence must satisfy:
     *
     *     nextElement = previousElement + difference
     *
     * Since difference is given, we can solve this problem
     * much more efficiently than the general arithmetic subsequence problem.
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================
    //
    // Time Complexity:  O(2^n) approximately
    // Space Complexity: O(n) recursion stack
    //
    // At every index, we have two choices:
    //
    // 1. Skip the current element.
    // 2. Take the current element if it follows the required difference.
    //
    // State:
    //
    // solve(index, previousIndex)
    //
    // Returns the maximum number of elements we can select from
    // index onward, given that the previously selected element
    // is at previousIndex.
    //
    // previousIndex = -1 means we have not selected any element yet.

    public static int longestSubsequenceRecursion(int[] arr, int difference) {

        return solveRecursion(arr, difference, 0, -1);
    }

    private static int solveRecursion(
            int[] arr,
            int difference,
            int currentIndex,
            int previousSelectedIndex) {

        // All elements have been considered.
        if (currentIndex == arr.length) {
            return 0;
        }

        // Choice 1: Skip the current element.
        int skipCurrentElement = solveRecursion(
                arr,
                difference,
                currentIndex + 1,
                previousSelectedIndex
        );

        int takeCurrentElement = 0;

        // Choice 2: Take the current element.
        //
        // We can always take the first element because there
        // is no previous element to constrain it.
        //
        // Otherwise, it must follow the required difference.
        if (previousSelectedIndex == -1
                || arr[currentIndex] - arr[previousSelectedIndex] == difference) {

            takeCurrentElement = 1 + solveRecursion(
                    arr,
                    difference,
                    currentIndex + 1,
                    currentIndex
            );
        }

        return Math.max(skipCurrentElement, takeCurrentElement);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2) memoization + O(n) recursion stack
    //
    // The recursive state depends on:
    //
    // currentIndex
    // previousSelectedIndex
    //
    // There are O(n^2) possible states.
    //
    // We use previousSelectedIndex + 1 as the second dimension
    // because previousSelectedIndex can be -1.
    //
    // Example:
    //
    // previousSelectedIndex = -1 -> memo[][0]
    // previousSelectedIndex =  0 -> memo[][1]
    // previousSelectedIndex =  1 -> memo[][2]

    public static int longestSubsequenceMemoization(
            int[] arr,
            int difference) {

        int arrayLength = arr.length;

        int[][] memo = new int[arrayLength][arrayLength + 1];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemoization(
                arr,
                difference,
                0,
                -1,
                memo
        );
    }

    private static int solveMemoization(
            int[] arr,
            int difference,
            int currentIndex,
            int previousSelectedIndex,
            int[][] memo) {

        if (currentIndex == arr.length) {
            return 0;
        }

        int memoColumn = previousSelectedIndex + 1;

        if (memo[currentIndex][memoColumn] != -1) {
            return memo[currentIndex][memoColumn];
        }

        // Choice 1: Skip current element.
        int skipCurrentElement = solveMemoization(
                arr,
                difference,
                currentIndex + 1,
                previousSelectedIndex,
                memo
        );

        int takeCurrentElement = 0;

        // Choice 2: Take current element if it is valid.
        if (previousSelectedIndex == -1
                || arr[currentIndex] - arr[previousSelectedIndex] == difference) {

            takeCurrentElement = 1 + solveMemoization(
                    arr,
                    difference,
                    currentIndex + 1,
                    currentIndex,
                    memo
            );
        }

        memo[currentIndex][memoColumn] =
                Math.max(skipCurrentElement, takeCurrentElement);

        return memo[currentIndex][memoColumn];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP TABULATION
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2)
    //
    // We can define:
    //
    // dp[i][j] = maximum valid subsequence length considering
    //           elements from index i onward, when the last
    //           selected element is at index j.
    //
    // The second dimension uses j = -1 to represent no previous
    // element, so we shift it by 1 in the array.
    //
    // This is the bottom-up equivalent of the memoized recursion.
    //
    // Since the recursive state moves from index to index + 1,
    // we fill the table from right to left.

    public static int longestSubsequenceTabulation(
            int[] arr,
            int difference) {

        int arrayLength = arr.length;

        int[][] dp = new int[arrayLength + 1][arrayLength + 1];

        // Base case:
        //
        // dp[arrayLength][previousIndex + 1] = 0
        //
        // When no elements remain, no more elements can be selected.
        //
        // Java initializes these values to 0 automatically.

        for (int currentIndex = arrayLength - 1;
             currentIndex >= 0;
             currentIndex--) {

            for (int previousSelectedIndex = currentIndex - 1;
                 previousSelectedIndex >= -1;
                 previousSelectedIndex--) {

                int memoColumn = previousSelectedIndex + 1;

                // Choice 1: Skip current element.
                int skipCurrentElement =
                        dp[currentIndex + 1][memoColumn];

                int takeCurrentElement = 0;

                // Choice 2: Take current element if valid.
                if (previousSelectedIndex == -1
                        || arr[currentIndex] - arr[previousSelectedIndex]
                        == difference) {

                    takeCurrentElement = 1
                            + dp[currentIndex + 1][currentIndex + 1];
                }

                dp[currentIndex][memoColumn] =
                        Math.max(skipCurrentElement, takeCurrentElement);
            }
        }

        // Starting at index 0 with no previous selected element.
        return dp[0][0];
    }


    // ============================================================
    // APPROACH 4: HASHMAP DP — OPTIMAL APPROACH
    // ============================================================
    //
    // Time Complexity:  O(n) expected
    // Space Complexity: O(n)
    //
    // This is the recommended LeetCode solution.
    //
    // Instead of remembering the previous selected INDEX,
    // we remember the longest subsequence ending at each VALUE.
    //
    // DP STATE:
    //
    // dp[value] = length of the longest valid arithmetic
    //             subsequence ending with value.
    //
    // For currentValue:
    //
    // We need the previous value:
    //
    // previousValue = currentValue - difference
    //
    // If a sequence ending at previousValue exists,
    // we can extend it by currentValue.
    //
    // Otherwise, currentValue starts a new sequence of length 1.
    //
    // IMPORTANT:
    //
    // We process the array from left to right.
    // Therefore, the stored sequence for previousValue
    // always comes from elements occurring earlier in arr.
    //
    // This preserves subsequence order automatically.

    public static int longestSubsequenceHashMap(
            int[] arr,
            int difference) {

        Map<Integer, Integer> dp = new HashMap<>();

        int longestSubsequenceLength = 0;

        for (int currentValue : arr) {

            // To append currentValue, the preceding value
            // must be currentValue - difference.
            int previousValue = currentValue - difference;

            // If a sequence ends at previousValue,
            // extend it by currentValue.
            //
            // If no such sequence exists, getOrDefault returns 0,
            // so currentValue starts a sequence of length 1.
            int currentSequenceLength =
                    dp.getOrDefault(previousValue, 0) + 1;

            // Store the longest sequence ending at currentValue.
            //
            // For a fixed difference, this computed length is
            // at least as good as any earlier sequence ending
            // at the same value, because the earlier sequence
            // could also be extended using the same predecessor.
            dp.put(currentValue, currentSequenceLength);

            // Update the global maximum.
            longestSubsequenceLength = Math.max(
                    longestSubsequenceLength,
                    currentSequenceLength
            );
        }

        return longestSubsequenceLength;
    }


    // ============================================================
    // MAIN METHOD FOR LOCAL TESTING
    // ============================================================

    public static void main(String[] args) {

        int[] firstExample = {1, 2, 3, 4};
        int firstDifference = 1;

        System.out.println(
                longestSubsequenceHashMap(firstExample, firstDifference)
        ); // 4


        int[] secondExample = {1, 3, 5, 7};
        int secondDifference = 1;

        System.out.println(
                longestSubsequenceHashMap(secondExample, secondDifference)
        ); // 1


        int[] thirdExample = {1, 5, 7, 8, 5, 3, 4, 2, 1};
        int thirdDifference = -2;

        System.out.println(
                longestSubsequenceHashMap(thirdExample, thirdDifference)
        ); // 4
    }
}


















































import java.util.HashMap;
import java.util.Map;

class LongestSubsequenceOfGivenDifference {

    // Time: O(n) — we traverse arr once and do constant-time work per element.
    // Space: O(n) — for the HashMap storing intermediate results.
    public int longestSubsequence(int[] arr, int difference) {
        Map<Integer, Integer> dp = new HashMap<>();
        int maxLength = 0;

        for (int num : arr) {
            int prev = num - difference;
            int len = dp.getOrDefault(prev, 0) + 1;
            dp.put(num, len);
            maxLength = Math.max(maxLength, len);
        }

        return maxLength;
    }

}




/**
 * LONGEST ARITHMETIC SUBSEQUENCE WITH GIVEN DIFFERENCE
 * 
 * Given an integer array arr and an integer difference, return the length of the 
 * longest subsequence in arr which is an arithmetic sequence such that the difference 
 * between adjacent elements in the subsequence equals difference.
 * 
 * ===============================================================================
 * KEY INSIGHT:
 * ===============================================================================
 * For each element arr[i], we need to find if there exists an element (arr[i] - difference)
 * that appeared before it. If yes, we can extend that arithmetic sequence.
 * 
 * We use a HashMap to store: key = element value, value = length of longest 
 * arithmetic sequence ending at that element.
 * 
 * ===============================================================================
 * ALGORITHM APPROACH:
 * ===============================================================================
 * 1. Use HashMap<Integer, Integer> where:
 *    - Key: element value
 *    - Value: length of longest arithmetic subsequence ending with this element
 * 
 * 2. For each element arr[i]:
 *    - Check if (arr[i] - difference) exists in map
 *    - If yes: dp[arr[i]] = dp[arr[i] - difference] + 1
 *    - If no: dp[arr[i]] = 1 (start new sequence)
 *    - Update maximum length
 * 
 * ===============================================================================
 * EXAMPLE TRACE: arr = [1, 2, 3, 4], difference = 1
 * ===============================================================================
 * 
 * Initial: dp = {}, maxLen = 0
 * 
 * Process arr[0] = 1:
 * - Look for (1 - 1) = 0 in dp: NOT FOUND
 * - dp[1] = 1
 * - maxLen = max(0, 1) = 1
 * - State: dp = {1: 1}, maxLen = 1
 * 
 * Process arr[1] = 2:
 * - Look for (2 - 1) = 1 in dp: FOUND dp[1] = 1
 * - dp[2] = dp[1] + 1 = 1 + 1 = 2
 * - maxLen = max(1, 2) = 2
 * - State: dp = {1: 1, 2: 2}, maxLen = 2
 * 
 * Process arr[2] = 3:
 * - Look for (3 - 1) = 2 in dp: FOUND dp[2] = 2
 * - dp[3] = dp[2] + 1 = 2 + 1 = 3
 * - maxLen = max(2, 3) = 3
 * - State: dp = {1: 1, 2: 2, 3: 3}, maxLen = 3
 * 
 * Process arr[3] = 4:
 * - Look for (4 - 1) = 3 in dp: FOUND dp[3] = 3
 * - dp[4] = dp[3] + 1 = 3 + 1 = 4
 * - maxLen = max(3, 4) = 4
 * - State: dp = {1: 1, 2: 2, 3: 3, 4: 4}, maxLen = 4
 * 
 * Result: 4 (sequence: [1, 2, 3, 4])
 * 
 * ===============================================================================
 * EXAMPLE TRACE: arr = [1, 3, 5, 7], difference = 1
 * ===============================================================================
 * 
 * Process arr[0] = 1: dp[1] = 1, maxLen = 1
 * Process arr[1] = 3: Look for 2, NOT FOUND, dp[3] = 1, maxLen = 1
 * Process arr[2] = 5: Look for 4, NOT FOUND, dp[5] = 1, maxLen = 1
 * Process arr[3] = 7: Look for 6, NOT FOUND, dp[7] = 1, maxLen = 1
 * 
 * Result: 1 (no arithmetic sequence possible with difference = 1)
 * 
 * ===============================================================================
 * EXAMPLE TRACE: arr = [1, 5, 7, 8, 5, 3, 4, 2, 1], difference = -2
 * ===============================================================================
 * 
 * Process arr[0] = 1: dp[1] = 1, maxLen = 1
 * Process arr[1] = 5: Look for 7, NOT FOUND, dp[5] = 1, maxLen = 1
 * Process arr[2] = 7: Look for 9, NOT FOUND, dp[7] = 1, maxLen = 1
 * Process arr[3] = 8: Look for 10, NOT FOUND, dp[8] = 1, maxLen = 1
 * Process arr[4] = 5: Already exists, dp[5] = max(1, 1) = 1, maxLen = 1
 * Process arr[5] = 3: Look for 5, FOUND dp[5] = 1, dp[3] = 2, maxLen = 2
 * Process arr[6] = 4: Look for 6, NOT FOUND, dp[4] = 1, maxLen = 2
 * Process arr[7] = 2: Look for 4, FOUND dp[4] = 1, dp[2] = 2, maxLen = 2
 * Process arr[8] = 1: Look for 3, FOUND dp[3] = 2, dp[1] = 3, maxLen = 3
 * 
 * Result: 4 (sequence could be [7, 5, 3, 1] with difference = -2)
 */
