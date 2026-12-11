import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Longest Arithmetic Subsequence (LeetCode 1027)
 * Given an array `nums` of integers, return the length of the longest
 * arithmetic subsequence in `nums`.
 * 
 * Note that:
 * - A subsequence is an array derived from another array by deleting some or no
 *   elements without changing the order of the remaining elements.
 * - A sequence `seq` is arithmetic if `seq[i + 1] - seq[i]` are all equal to
 *   the same constant value (`commonDifference`) for all `0 <= i < seq.length - 1`.
 * 
 * Constraints:
 * 2 <= nums.length <= 1500
 * 0 <= nums[i] <= 500
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests how you extend 1D Longest Increasing
 * Subsequence (LIS) into a 2D state space where the second dimension is a
 * derived invariant (`commonDifference`) rather than a fixed input bound.
 * 
 * Q: "Can the common difference be negative or zero?"
 * A: Yes!
 *    - Positive difference: `[3, 6, 9, 12]` (`diff = +3`)
 *    - Zero difference: `[7, 7, 7]` (`diff = 0`)
 *    - Negative difference: `[20, 15, 10, 5]` (`diff = -5`)
 *    Any pair of two elements `(nums[j], nums[i])` with `j < i` automatically
 *    forms a valid arithmetic subsequence of length 2 with `diff = nums[i] - nums[j]`.
 * 
 * Q: "Why does standard 1D LIS (`dp[i]` = max length ending at `i`) fail here?"
 * A: In standard LIS, knowing the ending element `nums[i]` is enough because any
 *    smaller predecessor `nums[j] < nums[i]` can extend into `nums[i]`. Here,
 *    extending a sequence into `nums[i]` depends on the **step size** (`diff`)
 *    established by earlier elements! Thus, our DP state MUST track BOTH the
 *    ending index `i` AND the `commonDifference`: `dp[i][diff]`.
 * 
 * Q: "Should I use `HashMap<Integer, Integer>[]` or a primitive 2D array `int[N][1001]`?"
 * A: CRITICAL SENIOR INSIGHT — VALUE-BOUNDED ARRAY VS. HASHMAP TRADE-OFF:
 *    - Notice the constraint `0 <= nums[i] <= 500`! That means every possible
 *      `commonDifference = nums[i] - nums[j]` lies strictly within `[-500, +500]`
 *      (only `1001` distinct differences).
 *    - Shifting `diff` by `+500` maps `[-500, +500]` to array indices `[0, 1000]`.
 *      A primitive `int[N][1001]` avoids `Integer` autoboxing, hash collisions,
 *      and `HashMap.Node` allocations—making it ~5x–10x faster in Java!
 *    - However, if an interviewer relaxes the constraint to `-10^9 <= nums[i] <= 10^9`,
 *      a `10^9`-wide array would OutOfMemoryError, so `Map<Integer, Integer>[]`
 *      becomes the required general solution. Presenting BOTH shows senior mastery.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `dp[currentIndex][diff]` as the length of the longest arithmetic
 * subsequence ending specifically at `nums[currentIndex]` with common difference
 * `diff`.
 * 
 * For every pair of indices `(prevIndex, currentIndex)` where `0 <= prevIndex < currentIndex`:
 *   1. Compute `diff = nums[currentIndex] - nums[prevIndex]`.
 *   2. Check if there is already a chain ending at `prevIndex` with that exact
 *      same `diff`:
 *        - If YES (`dp[prevIndex][diff] >= 2`), we append `nums[currentIndex]`
 *          to extend that chain to length `dp[prevIndex][diff] + 1`.
 *        - If NO (`dp[prevIndex][diff] == 0`), the pair `(nums[prevIndex], nums[currentIndex])`
 *          itself initiates a brand-new arithmetic subsequence of length `2`.
 *   3. Update `dp[currentIndex][diff] = Math.max(dp[currentIndex][diff], candidateLength)`
 *      and maintain `globalMaxLength`."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 2D Tabulation)
 * ----------------------------------------------------------------------------
 * Example: nums = [9, 4, 7, 2, 10]
 * 
 * index = 0 (val = 9):
 *   - No earlier elements.
 * 
 * index = 1 (val = 4):
 *   - prev = 0 (val = 9): diff = 4 - 9 = -5  -> dp[1][-5] = 2  ([9, 4])
 * 
 * index = 2 (val = 7):
 *   - prev = 0 (val = 9): diff = 7 - 9 = -2  -> dp[2][-2] = 2  ([9, 7])
 *   - prev = 1 (val = 4): diff = 7 - 4 = +3  -> dp[2][+3] = 2  ([4, 7])
 * 
 * index = 3 (val = 2):
 *   - prev = 0 (val = 9): diff = 2 - 9 = -7  -> dp[3][-7] = 2  ([9, 2])
 *   - prev = 1 (val = 4): diff = 2 - 4 = -2  -> dp[3][-2] = 2  ([4, 2])
 *   - prev = 2 (val = 7): diff = 2 - 7 = -5  -> dp[3][-5] = 2  ([7, 2])
 * 
 * index = 4 (val = 10):
 *   - prev = 0 (val = 9): diff = 10 - 9 = +1 -> dp[4][+1] = 2  ([9, 10])
 *   - prev = 1 (val = 4): diff = 10 - 4 = +6 -> dp[4][+6] = 2  ([4, 10])
 *   - prev = 2 (val = 7): diff = 10 - 7 = +3 -> dp[2][+3] exists (len 2)!
 *     -> dp[4][+3] = dp[2][+3] + 1 = 3!  ([4, 7, 10])
 *   - prev = 3 (val = 2): diff = 10 - 2 = +8 -> dp[4][+8] = 2  ([2, 10])
 * 
 * Final Answer: globalMaxLength = 3.
 */
public class LongestArithmeticSubsequence {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Every arithmetic subsequence of length >= 2 is uniquely determined by
     * its first two elements `(nums[firstIndex], nums[secondIndex])`, which lock
     * in `commonDifference = nums[secondIndex] - nums[firstIndex]`.
     * 
     * We test every starting pair `(firstIndex, secondIndex)` (`firstIndex < secondIndex`)
     * and recursively scan forward for the next element matching `lastValue + commonDifference`.
     * 
     * TIME COMPLEXITY REASONING: O(N^3)
     * - There are `N * (N - 1) / 2 = O(N^2)` starting pairs `(firstIndex, secondIndex)`.
     * - For each starting pair, `extendSequenceRecursive` scans forward through
     *   at most `N` remaining elements in a single linear chain (no branching
     *   because once a matching `nextValue` is found, extending greedily to the
     *   earliest occurrence is always optimal) -> O(N) work per starting pair.
     * - Multiplying O(N^2) pairs by O(N) scan depth gives O(N^3) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No heap cache arrays are allocated.
     * - Each recursive call strictly increases `searchStartIndex` by at least 1,
     *   giving a maximum recursion call stack depth of `N` frames -> O(N) stack space.
     */
    public int longestArithSeqLengthRecursive(int[] nums) {
        if (nums == null || nums.length < 2) {
            return (nums == null) ? 0 : nums.length;
        }

        int arrayLength = nums.length;
        // Any 2 elements in the array form an arithmetic subsequence of length at least 2
        int globalMaxLength = 2;

        // Try every valid pair `(firstIndex, secondIndex)` to anchor the sequence's step size
        for (int firstIndex = 0; firstIndex < arrayLength - 1; firstIndex++) {
            for (int secondIndex = firstIndex + 1; secondIndex < arrayLength; secondIndex++) {
                int commonDifference = nums[secondIndex] - nums[firstIndex];

                // Start with length 2 (`nums[firstIndex]` and `nums[secondIndex]`) and
                // count how many additional matching elements appear after `secondIndex`
                int additionalElements = countExtensionsRecursive(
                    nums,
                    secondIndex + 1,
                    nums[secondIndex],
                    commonDifference
                );

                int totalSequenceLength = 2 + additionalElements;
                if (totalSequenceLength > globalMaxLength) {
                    globalMaxLength = totalSequenceLength;
                }
            }
        }

        return globalMaxLength;
    }

    /**
     * Recursive helper that scans `nums[searchIndex ... end]` and returns the maximum
     * number of subsequent elements continuing an arithmetic progression from
     * `previousValue` with step `commonDifference`.
     */
    private int countExtensionsRecursive(
        int[] nums,
        int searchIndex,
        int previousValue,
        int commonDifference
    ) {
        // BASE CASE: Reached the end of the array; no more elements can be appended
        if (searchIndex == nums.length) {
            return 0;
        }

        int expectedNextValue = previousValue + commonDifference;

        // Scan forward for the earliest index matching `expectedNextValue`.
        // (Picking the earliest occurrence leaves the widest remaining suffix for future elements.)
        for (int currentIndex = searchIndex; currentIndex < nums.length; currentIndex++) {
            if (nums[currentIndex] == expectedNextValue) {
                return 1 + countExtensionsRecursive(
                    nums,
                    currentIndex + 1,
                    expectedNextValue,
                    commonDifference
                );
            }
        }

        // No element matching `expectedNextValue` exists in the remaining suffix
        return 0;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Define `solveFromIndexMemo(currentIndex, diffOffset)` as the longest
     * arithmetic subsequence STARTING at `currentIndex` with step `commonDifference`.
     * 
     * By caching `(currentIndex, diffOffset)` in a 2D `memoTable`, whenever two
     * different starting pairs land on the exact same `(currentIndex, commonDifference)`
     * continuation, we return the precomputed suffix length in O(1) time.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Let `N = nums.length` and `D = 2 * MAX_VAL + 1 = 1001` (possible differences).
     * - Even though `memoTable` has `N * D` cells, a state `(currentIndex, diffOffset)`
     *   is ONLY ever queried when `diff = nums[j] - nums[currentIndex]` for some `j > currentIndex`.
     * - Across all `N` indices, there are at most `N * (N - 1) / 2 = O(N^2)` pairs,
     *   and each state transitions to the next matching element in O(1) amortized
     *   time -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N * D) = O(N * V)
     * - Where `V = max(nums) - min(nums)` (at most 500, so `D = 1001`).
     * - `memoTable` allocates `N * 1001` integers (~6 MB for N = 1500) -> O(N * V) heap space.
     * - Recursion stack depth is at most `N` frames -> O(N) stack space.
     */
    public int longestArithSeqLengthMemo(int[] nums) {
        if (nums == null || nums.length < 2) {
            return (nums == null) ? 0 : nums.length;
        }

        int arrayLength = nums.length;

        // Dynamically determine min and max values so the offset table is tightly sized
        int minValue = Integer.MAX_VALUE;
        int maxValue = Integer.MIN_VALUE;
        for (int value : nums) {
            minValue = Math.min(minValue, value);
            maxValue = Math.max(maxValue, value);
        }

        int maxAbsDiff = maxValue - minValue;
        int diffOffset = maxAbsDiff;
        int totalDiffBuckets = 2 * maxAbsDiff + 1;

        // memoTable[index][diff + diffOffset] stores the longest arithmetic subsequence
        // starting at `index` with step `diff` (0 means uncomputed).
        int[][] memoTable = new int[arrayLength][totalDiffBuckets];

        int globalMaxLength = 2;

        // Try every pair `(firstIndex, secondIndex)` to determine a candidate `commonDifference`
        for (int firstIndex = 0; firstIndex < arrayLength - 1; firstIndex++) {
            for (int secondIndex = firstIndex + 1; secondIndex < arrayLength; secondIndex++) {
                int commonDifference = nums[secondIndex] - nums[firstIndex];

                // Total length = 1 (for `firstIndex`) + longest chain starting at `secondIndex`
                int totalLength = 1 + solveFromIndexMemo(
                    nums,
                    secondIndex,
                    commonDifference,
                    diffOffset,
                    memoTable
                );

                if (totalLength > globalMaxLength) {
                    globalMaxLength = totalLength;
                }
            }
        }

        return globalMaxLength;
    }

    /**
     * Top-down memoized helper returning the longest arithmetic subsequence
     * STARTING at `currentIndex` with step `commonDifference`.
     */
    private int solveFromIndexMemo(
        int[] nums,
        int currentIndex,
        int commonDifference,
        int diffOffset,
        int[][] memoTable
    ) {
        int shiftedDiffIndex = commonDifference + diffOffset;

        // Cache Hit: Return the already-computed suffix length in O(1) time
        if (memoTable[currentIndex][shiftedDiffIndex] != 0) {
            return memoTable[currentIndex][shiftedDiffIndex];
        }

        // Base length is 1 (`nums[currentIndex]` itself)
        int bestLengthFromHere = 1;
        int expectedNextValue = nums[currentIndex] + commonDifference;

        // Find the earliest occurrence of `expectedNextValue` after `currentIndex`
        for (int nextIndex = currentIndex + 1; nextIndex < nums.length; nextIndex++) {
            if (nums[nextIndex] == expectedNextValue) {
                bestLengthFromHere = 1 + solveFromIndexMemo(
                    nums,
                    nextIndex,
                    commonDifference,
                    diffOffset,
                    memoTable
                );
                break; // Earliest match is strictly optimal; no need to check later duplicates
            }
        }

        // Cache and return the finalized length
        memoTable[currentIndex][shiftedDiffIndex] = bestLengthFromHere;
        return bestLengthFromHere;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Offset 2D Array — L4/L5 Target)
     * ========================================================================
     * Idea: Build `dp[currentIndex][shiftedDiff]` iteratively from left to right.
     * 
     * Because `0 <= nums[i] <= 500`, the difference `nums[currentIndex] - nums[prevIndex]`
     * is bounded within `[-maxAbsDiff, +maxAbsDiff]` (at most `[-500, +500]`).
     * By adding `diffOffset = maxAbsDiff`, every possible difference maps directly
     * to a non-negative column index in `[0, 2 * maxAbsDiff]`, enabling O(1)
     * primitive array reads and writes without object allocation overhead.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Finding `minValue` and `maxValue` takes O(N) time.
     * - The nested loops execute `N * (N - 1) / 2` iterations (`currentIndex`
     *   from `1` to `N - 1`, `prevIndex` from `0` to `currentIndex - 1`).
     * - Inside the inner loop, computing `diff`, indexing into `dp`, and updating
     *   `globalMaxLength` all execute in O(1) time -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N * V)
     * - Where `V = max(nums) - min(nums) <= 500`.
     * - `dp` allocates a primitive `int[N][2 * V + 1]` table (~6 MB worst-case
     *   for N = 1500, V = 500) -> O(N * V) space.
     * - Note: Just like LIS, we cannot collapse the `N` rows to O(1) because
     *   `currentIndex` must query arbitrary earlier rows `prevIndex < currentIndex`.
     */
    public int longestArithSeqLengthTabulationArray(int[] nums) {
        if (nums == null || nums.length < 2) {
            return (nums == null) ? 0 : nums.length;
        }

        int arrayLength = nums.length;

        // Compute the exact value range in `nums` to allocate the tightest possible 2D array
        int minValue = Integer.MAX_VALUE;
        int maxValue = Integer.MIN_VALUE;
        for (int value : nums) {
            if (value < minValue) minValue = value;
            if (value > maxValue) maxValue = value;
        }

        int maxAbsDiff = maxValue - minValue;
        int diffOffset = maxAbsDiff;
        int totalDiffBuckets = 2 * maxAbsDiff + 1;

        // dp[i][diff + diffOffset] = longest arithmetic subsequence ending at `i` with step `diff`.
        // Default value `0` indicates no subsequence of length >= 2 has ended at `i` with `diff` yet.
        int[][] dp = new int[arrayLength][totalDiffBuckets];

        int globalMaxLength = 2;

        for (int currentIndex = 1; currentIndex < arrayLength; currentIndex++) {
            int currentValue = nums[currentIndex];

            for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
                int prevValue = nums[prevIndex];

                // Compute common difference and shift it into valid non-negative array bounds
                int commonDifference = currentValue - prevValue;
                int shiftedDiffIndex = commonDifference + diffOffset;

                // Look up if an arithmetic chain with this exact `commonDifference` already ended at `prevIndex`
                int prevChainLength = dp[prevIndex][shiftedDiffIndex];

                // If `prevChainLength == 0`, `(prevValue, currentValue)` starts a new chain of length 2.
                // Otherwise, `currentValue` extends the existing chain to `prevChainLength + 1`.
                int candidateChainLength = (prevChainLength == 0) ? 2 : prevChainLength + 1;

                // Keep the longest chain found so far ending at `(currentIndex, commonDifference)`
                if (candidateChainLength > dp[currentIndex][shiftedDiffIndex]) {
                    dp[currentIndex][shiftedDiffIndex] = candidateChainLength;
                }

                // Update global maximum length across the entire array
                if (candidateChainLength > globalMaxLength) {
                    globalMaxLength = candidateChainLength;
                }
            }
        }

        return globalMaxLength;
    }

    /**
     * ========================================================================
     * APPROACH 4: Bottom-Up HashMap Tabulation (Unbounded Value-Range Variant)
     * ========================================================================
     * Idea: What if an interviewer removes the `0 <= nums[i] <= 500` constraint
     * and allows arbitrary 32-bit integers (`-10^9 <= nums[i] <= 10^9`)?
     * 
     * In that scenario, an offset array would require billions of columns.
     * Instead, we replace each row with a `HashMap<Integer, Integer>` mapping
     * `commonDifference -> longestChainLengthEndingHere`, storing ONLY the
     * differences that actually occur!
     * 
     * TIME COMPLEXITY REASONING: O(N^2) Expected
     * - The nested loops perform `N * (N - 1) / 2` iterations.
     * - Each iteration executes O(1) expected-time `HashMap.getOrDefault` and
     *   `HashMap.put` operations -> O(N^2) expected time (with higher constant
     *   factor than Approach 3 due to autoboxing and hash table overhead).
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - Across `N` HashMaps, at most `N * (N - 1) / 2` distinct `(index, diff)`
     *   entries can ever be inserted -> O(N^2) heap space regardless of how huge
     *   `max(nums) - min(nums)` is!
     */
    public int longestArithSeqLengthTabulationHashMap(int[] nums) {
        if (nums == null || nums.length < 2) {
            return (nums == null) ? 0 : nums.length;
        }

        int arrayLength = nums.length;

        // dpMaps[i] maps `commonDifference -> max length of arithmetic subsequence ending at i`
        @SuppressWarnings("unchecked")
        Map<Integer, Integer>[] dpMaps = new HashMap[arrayLength];
        for (int index = 0; index < arrayLength; index++) {
            dpMaps[index] = new HashMap<>();
        }

        int globalMaxLength = 2;

        for (int currentIndex = 1; currentIndex < arrayLength; currentIndex++) {
            int currentValue = nums[currentIndex];
            Map<Integer, Integer> currentMap = dpMaps[currentIndex];

            for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
                int prevValue = nums[prevIndex];
                int commonDifference = currentValue - prevValue;

                // Default to 1 if `prevIndex` had no prior chain with `commonDifference`,
                // so adding 1 produces length 2 for the pair `(prevValue, currentValue)`
                int prevChainLength = dpMaps[prevIndex].getOrDefault(commonDifference, 1);
                int candidateChainLength = prevChainLength + 1;

                int existingLength = currentMap.getOrDefault(commonDifference, 0);
                if (candidateChainLength > existingLength) {
                    currentMap.put(commonDifference, candidateChainLength);
                }

                if (candidateChainLength > globalMaxLength) {
                    globalMaxLength = candidateChainLength;
                }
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
        var solver = new LongestArithmeticSubsequence();

        record TestCase(int[] nums, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[]{3, 6, 9, 12}, 4),              // Example 1: entire array (+3)
            new TestCase(new int[]{9, 4, 7, 2, 10}, 3),           // Example 2: [4, 7, 10] (+3)
            new TestCase(new int[]{20, 1, 15, 3, 10, 5, 8}, 4),   // Example 3: [20, 15, 10, 5] (-5)
            new TestCase(new int[]{7, 7, 7, 7}, 4),               // Zero common difference (0)
            new TestCase(new int[]{10, 20}, 2),                   // Minimum array length (2)
            new TestCase(new int[]{0, 500, 0, 500}, 2)            // Extreme max diff (+/-500)
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Input    : " + Arrays.toString(tc.nums));
            System.out.println("Expected : " + tc.expected);

            // Guard plain O(N^3) recursion on large inputs
            if (tc.nums.length <= 50) {
                System.out.println("Recursive (Brute)   : " + solver.longestArithSeqLengthRecursive(tc.nums));
            } else {
                System.out.println("Recursive (Brute)   : Skipped (O(N^3) for N > 50)");
            }

            System.out.println("Memoization         : " + solver.longestArithSeqLengthMemo(tc.nums));
            System.out.println("Tabulation (Array)  : " + solver.longestArithSeqLengthTabulationArray(tc.nums));
            System.out.println("Tabulation (HashMap): " + solver.longestArithSeqLengthTabulationHashMap(tc.nums));
            System.out.println();
        }
    }
}










































import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

class LongestArithmeticSubsequence {

    /*
     * LeetCode 1027: Longest Arithmetic Subsequence
     *
     * Given an integer array, find the length of the longest
     * arithmetic subsequence.
     *
     * A subsequence preserves the original index order.
     *
     * Approaches:
     * 1. Pure recursion using the last two indices
     * 2. Top-down memoization
     * 3. Bottom-up DP using HashMaps
     * 4. Bottom-up DP using a fixed difference range
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    /*
     * STATE:
     *
     * solve(i, j) = length of the longest arithmetic subsequence
     * ending at nums[i] and nums[j], with i < j.
     *
     * The common difference is:
     *
     *     diff = nums[j] - nums[i]
     *
     * To extend this sequence, we need an earlier index k such that:
     *
     *     k < i
     *
     *     nums[i] - nums[k] == diff
     *
     * Rearranging:
     *
     *     nums[k] == nums[i] - diff
     *
     * If such a k exists, we can extend the subsequence ending
     * at (k, i) by appending nums[j].
     *
     *     solve(i, j) = solve(k, i) + 1
     *
     * If no valid k exists, the pair nums[i], nums[j] itself
     * forms an arithmetic subsequence of length 2.
     *
     * BASE CASE:
     *
     * Any two elements form an arithmetic sequence.
     * Therefore, the minimum answer for a pair is 2.
     *
     * We scan all previous k values and take the maximum.
     *
     * Time Complexity:
     * O(n^3) in the worst case.
     *
     * There are O(n^2) pairs, and each pair scans O(n) previous
     * indices.
     *
     * Space Complexity:
     * O(n) recursion stack in the worst case.
     */

    public int longestArithSeqLengthRecursion(int[] nums) {

        int n = nums.length;
        int answer = 2;

        // Every pair of indices can form an arithmetic sequence.
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                answer = Math.max(
                        answer,
                        solveRecursion(nums, i, j)
                );
            }
        }

        return answer;
    }

    private int solveRecursion(int[] nums, int i, int j) {

        int difference = nums[j] - nums[i];

        // At minimum, nums[i] and nums[j] form a sequence of length 2.
        int bestLength = 2;

        // Search for a previous element that can extend this pair.
        for (int k = 0; k < i; k++) {

            // Check whether nums[k], nums[i], nums[j]
            // have the same arithmetic difference.
            if (nums[i] - nums[k] == difference) {

                // Extend the arithmetic subsequence ending at (k, i).
                int candidateLength =
                        solveRecursion(nums, k, i) + 1;

                bestLength = Math.max(bestLength, candidateLength);
            }
        }

        return bestLength;
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================

    /*
     * The recursive state solve(i, j) always produces the same
     * result for the same pair of indices.
     *
     * So we can cache:
     *
     *     memo[i][j] = longest arithmetic subsequence ending
     *                  at nums[i] and nums[j]
     *
     * This avoids recomputing the same pair.
     *
     * However, every state still scans previous k indices.
     *
     * Time Complexity:
     * O(n^3) worst case.
     *
     * Memoization reduces repeated recursive calculations,
     * but the O(n) search for previous indices remains.
     *
     * Space Complexity:
     * O(n^2) memo + O(n) recursion stack.
     */

    public int longestArithSeqLengthMemoization(int[] nums) {

        int n = nums.length;

        int[][] memo = new int[n][n];

        int answer = 2;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                answer = Math.max(
                        answer,
                        solveMemo(nums, i, j, memo)
                );
            }
        }

        return answer;
    }

    private int solveMemo(
            int[] nums,
            int i,
            int j,
            int[][] memo) {

        // Non-zero means this pair has already been calculated.
        if (memo[i][j] != 0) {
            return memo[i][j];
        }

        int difference = nums[j] - nums[i];

        // Every pair is an arithmetic subsequence of length 2.
        int bestLength = 2;

        for (int k = 0; k < i; k++) {

            if (nums[i] - nums[k] == difference) {

                int candidateLength =
                        solveMemo(nums, k, i, memo) + 1;

                bestLength = Math.max(bestLength, candidateLength);
            }
        }

        memo[i][j] = bestLength;

        return bestLength;
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP USING HASHMAP
    // ============================================================

    /*
     * This is the standard optimized solution.
     *
     * Instead of storing the answer for every pair (i, j),
     * we store the best subsequence ending at each index
     * for every possible difference.
     *
     * STATE:
     *
     * dp[j].get(diff) = length of the longest arithmetic
     * subsequence ending at index j with common difference diff.
     *
     * Consider a pair (i, j):
     *
     *     diff = nums[j] - nums[i]
     *
     * We want to append nums[j] to an arithmetic subsequence
     * ending at index i with the same difference.
     *
     * If:
     *
     *     dp[i].get(diff) = previousLength
     *
     * Then:
     *
     *     dp[j].put(diff, previousLength + 1)
     *
     * If no previous subsequence exists, nums[i] and nums[j]
     * themselves form a sequence of length 2.
     *
     * So:
     *
     *     previousLength = dp[i].getOrDefault(diff, 1)
     *
     * Why default to 1?
     *
     * It represents the single element nums[i].
     *
     * We then append nums[j], producing length 2.
     *
     * ITERATION:
     *
     * For every j:
     *     Consider every earlier i < j.
     *
     * This guarantees that subsequence indices remain in order.
     *
     * Time Complexity:
     * O(n^2) expected, assuming average O(1) HashMap operations.
     *
     * Space Complexity:
     * O(n^2) in the worst case.
     */

    public int longestArithSeqLengthHashMap(int[] nums) {

        int n = nums.length;

        /*
         * Each index has its own map.
         *
         * dp[j] stores:
         * difference -> best sequence length ending at index j
         */
        Map<Integer, Integer>[] dp = new HashMap[n];

        for (int i = 0; i < n; i++) {
            dp[i] = new HashMap<>();
        }

        int answer = 2;

        // j is the final index of the pair.
        for (int j = 0; j < n; j++) {

            // i is the previous index.
            for (int i = 0; i < j; i++) {

                int difference = nums[j] - nums[i];

                /*
                 * Find the best sequence ending at i
                 * with this same difference.
                 *
                 * If it doesn't exist, nums[i] alone is a
                 * valid starting point of length 1.
                 */
                int previousLength =
                        dp[i].getOrDefault(difference, 1);

                // Append nums[j] to the previous sequence.
                int currentLength = previousLength + 1;

                /*
                 * There may be multiple pairs producing the
                 * same difference and ending at j.
                 *
                 * Keep the longest sequence for this state.
                 */
                dp[j].put(
                        difference,
                        Math.max(
                                dp[j].getOrDefault(difference, 0),
                                currentLength
                        )
                );

                answer = Math.max(answer, currentLength);
            }
        }

        return answer;
    }


    // ============================================================
    // APPROACH 4: BOTTOM-UP DP USING FIXED DIFFERENCE RANGE
    // ============================================================

    /*
     * The problem constraints say:
     *
     *     0 <= nums[i] <= 500
     *
     * Therefore, the possible difference range is:
     *
     *     -500 <= difference <= 500
     *
     * We can use a 2D array instead of HashMaps.
     *
     * STATE:
     *
     * dp[index][difference + OFFSET]
     *
     * stores the length of the longest arithmetic subsequence
     * ending at index with the specified difference.
     *
     * OFFSET:
     *
     * We use OFFSET = 500 to convert negative differences
     * into valid array indices.
     *
     * Examples:
     *
     * difference = -500 -> index 0
     * difference =    0 -> index 500
     * difference =  500 -> index 1000
     *
     * TRANSITION:
     *
     * For every pair i < j:
     *
     *     difference = nums[j] - nums[i]
     *
     * The previous sequence ending at i with this difference
     * can be extended by nums[j].
     *
     *     dp[j][difference + OFFSET]
     *         = dp[i][difference + OFFSET] + 1
     *
     * We initialize every state to 1.
     *
     * Why 1?
     *
     * A single element can serve as the starting point of a
     * sequence with any future difference.
     *
     * Thus, extending that singleton gives a pair of length 2.
     *
     * Time Complexity:
     * O(n^2).
     *
     * Space Complexity:
     * O(n * 1001).
     *
     * This array-based solution is often faster than HashMaps
     * because it avoids hashing and map allocations.
     */

    public int longestArithSeqLengthFixedRange(int[] nums) {

        int n = nums.length;

        int OFFSET = 500;

        int DIFFERENCE_RANGE = 1001;

        int[][] dp = new int[n][DIFFERENCE_RANGE];

        /*
         * Initialize every state to 1.
         *
         * A singleton sequence has length 1 and can be extended
         * later using any arithmetic difference.
         */
        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], 1);
        }

        int answer = 2;

        for (int j = 0; j < n; j++) {

            for (int i = 0; i < j; i++) {

                int difference = nums[j] - nums[i];

                int differenceIndex = difference + OFFSET;

                /*
                 * Extend the longest sequence ending at i
                 * with the same difference.
                 *
                 * Because dp[i][differenceIndex] is initialized
                 * to 1, this also correctly handles the case
                 * where the previous sequence is just nums[i].
                 */
                int currentLength =
                        dp[i][differenceIndex] + 1;

                /*
                 * Multiple earlier indices may generate the
                 * same difference ending at j.
                 *
                 * Preserve the maximum length.
                 */
                dp[j][differenceIndex] = Math.max(
                        dp[j][differenceIndex],
                        currentLength
                );

                answer = Math.max(answer, currentLength);
            }
        }

        return answer;
    }
}



















































import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

class LongestArithmeticSubsequence2 {

    // Time: O(n²) because we check all pairs.
    // Space: O(n²) in the worst case, due to DP storage.
    public int longestArithSeqLength(int[] nums) {
        int n = nums.length;
        if (n <= 2)
            return n;

        // dp[i]: Map from difference -> length of arithmetic subsequence ending at i
        Map<Integer, Integer>[] dp = new HashMap[n];
        int maxLen = 2; // Minimum arithmetic subsequence length

        for (int i = 0; i < n; i++) {
            dp[i] = new HashMap<>();

            for (int j = 0; j < i; j++) {
                int diff = nums[i] - nums[j];

                // Length of subsequence with this difference ending at j
                int len = dp[j].getOrDefault(diff, 1);

                // Extend subsequence ending at j by nums[i]
                dp[i].put(diff, len + 1);

                maxLen = Math.max(maxLen, dp[i].get(diff));
            }
        }

        return maxLen;
    }

}

/**
 * LONGEST ARITHMETIC SUBSEQUENCE - ANY DIFFERENCE
 * 
 * Given an array nums of integers, return the length of the longest arithmetic 
 * subsequence in nums.
 * 
 * Unlike the previous problem, here we DON'T know the difference beforehand.
 * We need to consider ALL possible differences between pairs of elements.
 * 
 * ===============================================================================
 * KEY INSIGHT:
 * ===============================================================================
 * For any arithmetic subsequence, we need at least 2 elements to determine the 
 * difference. So we can:
 * 1. Consider every pair of elements (i, j) where i < j
 * 2. The difference = nums[j] - nums[i]
 * 3. Use DP to extend this arithmetic sequence beyond j
 * 
 * DP State: dp[i][diff] = length of longest arithmetic subsequence ending at 
 * index i with difference 'diff'
 * 
 * ===============================================================================
 * ALGORITHM APPROACH:
 * ===============================================================================
 * 1. Use array of HashMaps: dp[i] = Map<difference, length>
 * 2. For each pair (i, j) where i < j:
 *    - Calculate diff = nums[j] - nums[i]
 *    - dp[j][diff] = dp[i][diff] + 1 (or 2 if dp[i][diff] doesn't exist)
 * 3. Track maximum length across all positions and differences
 * 
 * ===============================================================================
 * EXAMPLE TRACE: nums = [3, 6, 9, 12]
 * ===============================================================================
 * 
 * Initial: dp = [{}, {}, {}, {}], maxLen = 2
 * 
 * i=0, j=1: nums[0]=3, nums[1]=6
 * - diff = 6 - 3 = 3
 * - dp[0][3] doesn't exist, so dp[1][3] = 2
 * - dp = [{}, {3: 2}, {}, {}], maxLen = 2
 * 
 * i=0, j=2: nums[0]=3, nums[2]=9
 * - diff = 9 - 3 = 6
 * - dp[0][6] doesn't exist, so dp[2][6] = 2
 * - dp = [{}, {3: 2}, {6: 2}, {}], maxLen = 2
 * 
 * i=1, j=2: nums[1]=6, nums[2]=9
 * - diff = 9 - 6 = 3
 * - dp[1][3] = 2, so dp[2][3] = dp[1][3] + 1 = 3
 * - dp = [{}, {3: 2}, {6: 2, 3: 3}, {}], maxLen = 3
 * 
 * i=0, j=3: nums[0]=3, nums[3]=12
 * - diff = 12 - 3 = 9
 * - dp[0][9] doesn't exist, so dp[3][9] = 2
 * - dp = [{}, {3: 2}, {6: 2, 3: 3}, {9: 2}], maxLen = 3
 * 
 * i=1, j=3: nums[1]=6, nums[3]=12
 * - diff = 12 - 6 = 6
 * - dp[1][6] doesn't exist, so dp[3][6] = 2
 * - dp = [{}, {3: 2}, {6: 2, 3: 3}, {9: 2, 6: 2}], maxLen = 3
 * 
 * i=2, j=3: nums[2]=9, nums[3]=12
 * - diff = 12 - 9 = 3
 * - dp[2][3] = 3, so dp[3][3] = dp[2][3] + 1 = 4
 * - dp = [{}, {3: 2}, {6: 2, 3: 3}, {9: 2, 6: 2, 3: 4}], maxLen = 4
 * 
 * Result: 4 (sequence: [3, 6, 9, 12] with difference = 3)
 * 
 * ===============================================================================
 * EXAMPLE TRACE: nums = [9, 4, 7, 2, 10]
 * ===============================================================================
 * 
 * Let's trace some key pairs:
 * 
 * i=0, j=1: diff = 4-9 = -5, dp[1][-5] = 2
 * i=0, j=2: diff = 7-9 = -2, dp[2][-2] = 2
 * i=1, j=2: diff = 7-4 = 3, dp[2][3] = 2
 * i=1, j=3: diff = 2-4 = -2, dp[3][-2] = 2
 * i=2, j=3: diff = 2-7 = -5, dp[3][-5] = 2
 * 
 * Key insight: i=0,j=2 gives diff=-2, and i=1,j=3 also gives diff=-2
 * But they don't form a sequence: 9->7 (diff=-2), 4->2 (diff=-2)
 * However: i=2,j=4: diff = 10-7 = 3, dp[4][3] = dp[2][3] + 1 = 3
 * This gives sequence: [4, 7, 10] with difference = 3
 * 
 * Maximum length will be 3.
 */

/**
 * LONGEST ARITHMETIC SUBSEQUENCE
 * 
 * PROBLEM UNDERSTANDING:
 * ---------------------
 * Given an array of integers, find the length of the longest subsequence where
 * consecutive elements have the same difference (arithmetic progression).
 * 
 * Key Points:
 * - Subsequence: Can skip elements but maintain order
 * - Arithmetic: All consecutive differences are equal
 * - We need LENGTH, not the actual subsequence
 * 
 * INTERVIEW APPROACH - HOW TO SOLVE THIS:
 * ---------------------------------------
 * 
 * Step 1: UNDERSTAND THE PROBLEM
 * - Draw examples: [3,6,9,12] -> diff=3, length=4
 * - What makes it arithmetic? Same difference throughout
 * - Subsequence vs subarray? Can skip elements!
 * 
 * Step 2: THINK ABOUT BRUTE FORCE
 * - Try all possible subsequences? 2^n subsequences - too slow
 * - For each pair of elements, try to extend with same difference
 * 
 * Step 3: RECOGNIZE THE PATTERN
 * - This is a DYNAMIC PROGRAMMING problem
 * - Why? We have optimal substructure:
 *   * If we know longest arithmetic seq ending at position j with diff d,
 *   * We can extend it to position i if nums[i] - nums[j] == d
 * 
 * Step 4: DEFINE THE STATE
 * - dp[i][diff] = length of longest arithmetic subsequence ending at index i
 *                 with common difference 'diff'
 * - This captures: position + the difference that got us here
 * 
 * Step 5: STATE TRANSITION
 * - For each pair (j, i) where j < i:
 *   * Calculate diff = nums[i] - nums[j]
 *   * If there's already a sequence ending at j with this diff, extend it
 *   * Otherwise, start a new sequence of length 2
 * 
 * Step 6: IMPLEMENTATION CHOICE
 * - Can't use 2D array for diff (range too large: -500 to 500 for each pair)
 * - Use HashMap: Map<Integer, Integer> where key=diff, value=length
 * - Array of HashMaps: dp[i] = HashMap for position i
 */


class LongestArithmeticSubsequence {
    
    /**
     * APPROACH 1: DYNAMIC PROGRAMMING WITH HASHMAP
     * Time Complexity: O(n²)
     * Space Complexity: O(n²) - worst case all different differences
     * 
     * INTUITION:
     * - For each element, track all possible arithmetic sequences ending at it
     * - Key insight: A sequence is defined by its ending position and common difference
     * - dp[i].get(diff) = length of longest arithmetic seq ending at i with difference 'diff'
     * 
     * WHY THIS WORKS:
     * - When we process element i, we've already computed all sequences ending before it
     * - For each previous element j, we can form/extend a sequence with diff = nums[i] - nums[j]
     * - If j already had a sequence with this diff, we extend it
     * - Otherwise, we start a new 2-element sequence
     */
    public int longestArithSeqLength(int[] nums) {
        int n = nums.length;
        if (n <= 2) return n; // Base case: array of length 0,1,2 is arithmetic
        
        // dp[i] = HashMap where key=difference, value=length of sequence ending at i
        Map<Integer, Integer>[] dp = new HashMap[n];
        
        // Initialize each position with an empty map
        for (int i = 0; i < n; i++) {
            dp[i] = new HashMap<>();
        }
        
        int maxLength = 2; // Minimum length is 2 (any two elements form arithmetic seq)
        
        // For each position i
        for (int i = 1; i < n; i++) {
            // Look at all previous positions j
            for (int j = 0; j < i; j++) {
                // Calculate the difference between current and previous element
                int diff = nums[i] - nums[j];
                
                // How long is the arithmetic sequence ending at j with this diff?
                // If it exists, we extend it. Otherwise, start new sequence of length 2.
                int lengthAtJ = dp[j].getOrDefault(diff, 1);
                
                // Extend the sequence to position i
                int lengthAtI = lengthAtJ + 1;
                
                // Store the length for this difference at position i
                dp[i].put(diff, lengthAtI);
                
                // Update global maximum
                maxLength = Math.max(maxLength, lengthAtI);
            }
        }
        
        return maxLength;
    }
    
    /**
     * APPROACH 2: OPTIMIZED DP WITH 2D ARRAY (When value range is small)
     * Time Complexity: O(n²)
     * Space Complexity: O(n * maxDiff) where maxDiff is range of differences
     * 
     * WHEN TO USE:
     * - If the problem specifies a small range of values (e.g., 0 to 500)
     * - Array access is faster than HashMap operations
     * - Trade memory for speed
     * 
     * LIMITATION:
     * - Differences can range from (min-max) to (max-min)
     * - For general case, this could be huge (e.g., -10000 to 10000)
     * - Need to offset negative differences
     */
    public int longestArithSeqLength2DArray(int[] nums) {
        int n = nums.length;
        if (n <= 2) return n;
        
        // Find min and max to determine difference range
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int num : nums) {
            min = Math.min(min, num);
            max = Math.max(max, num);
        }
        
        // Difference range: (min - max) to (max - min)
        int diffRange = max - min;
        int offset = max; // To handle negative differences
        
        // dp[i][diff + offset] = length of arithmetic seq ending at i with difference diff
        int[][] dp = new int[n][2 * diffRange + 1];
        
        int maxLength = 2;
        
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                int diff = nums[i] - nums[j];
                int diffIndex = diff + offset;
                
                // If no sequence exists at j with this diff, start with length 2
                int lengthAtJ = dp[j][diffIndex] == 0 ? 1 : dp[j][diffIndex];
                int lengthAtI = lengthAtJ + 1;
                
                dp[i][diffIndex] = lengthAtI;
                maxLength = Math.max(maxLength, lengthAtI);
            }
        }
        
        return maxLength;
    }
    
    /**
     * APPROACH 3: BRUTE FORCE (For Understanding)
     * Time Complexity: O(n³)
     * Space Complexity: O(1)
     * 
     * PURPOSE:
     * - Educational: Shows the naive approach
     * - Helps understand the problem
     * - DO NOT use in interview unless asked for brute force first
     * 
     * IDEA:
     * - For each pair of starting elements
     * - Try to extend the sequence greedily
     * - Count the maximum length
     */
    public int longestArithSeqLengthBruteForce(int[] nums) {
        int n = nums.length;
        if (n <= 2) return n;
        
        int maxLength = 2;
        
        // Try every pair as starting point
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int diff = nums[j] - nums[i];
                int length = 2; // We have at least two elements
                int last = nums[j];
                
                // Try to extend this sequence
                for (int k = j + 1; k < n; k++) {
                    if (nums[k] - last == diff) {
                        length++;
                        last = nums[k];
                    }
                }
                
                maxLength = Math.max(maxLength, length);
            }
        }
        
        return maxLength;
    }
    
    /**
     * COMMON MISTAKES TO AVOID IN INTERVIEWS:
     * ----------------------------------------
     * 
     * 1. CONFUSING SUBARRAY vs SUBSEQUENCE
     *    - Subarray: contiguous elements
     *    - Subsequence: can skip elements (but maintain order)
     *    Example: [1,5,2,3] -> [1,2,3] is valid subsequence but not subarray
     * 
     * 2. FORGETTING EDGE CASES
     *    - Empty array: return 0
     *    - Single element: return 1
     *    - Two elements: always return 2 (any two form arithmetic seq)
     * 
     * 3. OFF-BY-ONE ERRORS
     *    - When initializing: any single element is arithmetic sequence of length 1
     *    - When extending: we add 1 to previous length
     * 
     * 4. NOT CONSIDERING NEGATIVE DIFFERENCES
     *    - [10, 7, 4, 1] has diff = -3
     *    - Your solution must handle negative differences
     * 
     * 5. HASH MAP INITIALIZATION
     *    - Using getOrDefault correctly
     *    - Initial value should be 1, not 0 (single element = length 1)
     * 
     * 6. INTEGER OVERFLOW
     *    - When computing differences, be aware of int limits
     *    - For this problem, constraints usually prevent overflow
     */
    
    /**
     * INTERVIEW COMMUNICATION TIPS:
     * -----------------------------
     * 
     * 1. START WITH EXAMPLES
     *    "Let me trace through example [20,1,15,3,10,5,8]:
     *     - [20,15,10,5] has diff=-5, length=4
     *     - [1,3,5] has diff=2, length=3"
     * 
     * 2. EXPLAIN YOUR THINKING
     *    "I notice this is a subsequence problem with optimal substructure.
     *     If I know the longest sequence ending at position j, I can extend it
     *     to position i if the difference matches."
     * 
     * 3. DISCUSS TRADEOFFS
     *    "I could use a 2D array if the value range is small, but HashMap
     *     is more general and handles any integer range."
     * 
     * 4. MENTION COMPLEXITY UPFRONT
     *    "This will be O(n²) time because we need to check all pairs.
     *     Space is O(n²) worst case for the HashMaps."
     * 
     * 5. TEST WITH EXAMPLES
     *    "Let me verify with [3,6,9,12]:
     *     - At index 1: diff=3 with index 0, length=2
     *     - At index 2: diff=3 with index 1, extend to length=3
     *     - At index 3: diff=3 with index 2, extend to length=4 ✓"
     */
    
    /**
     * FOLLOW-UP QUESTIONS YOU MIGHT GET:
     * ----------------------------------
     * 
     * Q1: Can you optimize space complexity?
     * A: The HashMap approach is already optimal for general case.
     *    We need to store all possible (position, difference) pairs.
     *    Can't reduce below O(n²) without losing information.
     * 
     * Q2: What if we need to return the actual subsequence, not just length?
     * A: Store parent pointers: Map<Integer, Integer> parent[i].get(diff) = j
     *    Then backtrack from the position with max length.
     * 
     * Q3: Can we do better than O(n²)?
     * A: No, we fundamentally need to check all pairs to find all possible
     *    differences. This is optimal for the general case.
     * 
     * Q4: What if array is sorted?
     * A: Still O(n²). Sorting doesn't help because subsequences can skip elements.
     * 
     * Q5: What about arithmetic progressions with more than one difference?
     * A: That would be a different problem. Current problem requires constant difference.
     */
    
    // ==================== TEST CASES ====================
    
    public static void main(String[] args) {
        LongestArithmeticSubsequence solution = new LongestArithmeticSubsequence();
        
        // Test Case 1: Complete arithmetic sequence
        int[] test1 = {3, 6, 9, 12};
        System.out.println("Test 1: " + Arrays.toString(test1));
        System.out.println("Expected: 4, Got: " + solution.longestArithSeqLength(test1));
        System.out.println("Explanation: Whole array [3,6,9,12] with diff=3\n");
        
        // Test Case 2: Mixed sequence
        int[] test2 = {9, 4, 7, 2, 10};
        System.out.println("Test 2: " + Arrays.toString(test2));
        System.out.println("Expected: 3, Got: " + solution.longestArithSeqLength(test2));
        System.out.println("Explanation: [4,7,10] with diff=3\n");
        
        // Test Case 3: Negative differences
        int[] test3 = {20, 1, 15, 3, 10, 5, 8};
        System.out.println("Test 3: " + Arrays.toString(test3));
        System.out.println("Expected: 4, Got: " + solution.longestArithSeqLength(test3));
        System.out.println("Explanation: [20,15,10,5] with diff=-5\n");
        
        // Test Case 4: All same elements
        int[] test4 = {5, 5, 5, 5};
        System.out.println("Test 4: " + Arrays.toString(test4));
        System.out.println("Expected: 4, Got: " + solution.longestArithSeqLength(test4));
        System.out.println("Explanation: All elements with diff=0\n");
        
        // Test Case 5: No long arithmetic sequence
        int[] test5 = {1, 7, 3, 5};
        System.out.println("Test 5: " + Arrays.toString(test5));
        System.out.println("Expected: 2, Got: " + solution.longestArithSeqLength(test5));
        System.out.println("Explanation: Any two elements form length 2\n");
        
        // Test Case 6: Edge case - two elements
        int[] test6 = {10, 20};
        System.out.println("Test 6: " + Arrays.toString(test6));
        System.out.println("Expected: 2, Got: " + solution.longestArithSeqLength(test6));
        System.out.println("Explanation: Two elements always form arithmetic seq\n");
        
        // Comparing all approaches
        System.out.println("=== COMPARING ALL APPROACHES ===");
        int[] testCompare = {20, 1, 15, 3, 10, 5, 8};
        System.out.println("Array: " + Arrays.toString(testCompare));
        System.out.println("HashMap approach: " + solution.longestArithSeqLength(testCompare));
        System.out.println("2D Array approach: " + solution.longestArithSeqLength2DArray(testCompare));
        System.out.println("Brute Force approach: " + solution.longestArithSeqLengthBruteForce(testCompare));
    }
}

/**
 * FINAL INTERVIEW CHECKLIST:
 * --------------------------
 * ✓ Understand the problem (subsequence, arithmetic, length)
 * ✓ Identify it as DP problem
 * ✓ Define state clearly: dp[i][diff]
 * ✓ Explain state transition logic
 * ✓ Handle edge cases
 * ✓ Discuss time/space complexity
 * ✓ Code cleanly with good variable names
 * ✓ Test with examples
 * ✓ Be ready for follow-up questions
 * 
 * TIME TO SOLVE: Aim for 20-25 minutes
 * - 5 min: Understanding + examples
 * - 10 min: Explaining approach + coding
 * - 5 min: Testing + discussing complexity
 * - 5 min: Follow-up questions
 */
