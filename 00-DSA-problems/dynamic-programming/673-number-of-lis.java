import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Number of Longest Increasing Subsequence (LeetCode 673)
 * Given an integer array `nums`, return the number of longest increasing
 * subsequences.
 * 
 * Notice that the sequence has to be STRICTLY increasing (`a < b`).
 * 
 * Constraints:
 * 1 <= nums.length <= 2000
 * -10^6 <= nums[i] <= 10^6
 * The answer is guaranteed to fit inside a 32-bit integer.
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests whether you can augment standard
 * Longest Increasing Subsequence (LIS) state with parallel path-counting state.
 * 
 * Q: "Is the increasing condition strict (`nums[j] < nums[i]`) or non-strict?"
 * A: Strictly increasing (`nums[j] < nums[i]`). Equal elements cannot extend
 *    each other (e.g., `[2, 2, 2, 2, 2]` has max LIS length 1, appearing 5 times).
 * 
 * Q: "Why do we need TWO DP arrays instead of just one?"
 * A: CRITICAL SENIOR INSIGHT — DUAL STATE TRACKING:
 *    Tracking only `lengths[i]` tells us HOW LONG the longest subsequence ending
 *    at index `i` is, but loses how many distinct paths achieved that length.
 *    Therefore, we maintain two synchronized arrays for every index `i`:
 *      1. `lengths[i]`: length of the longest strictly increasing subsequence
 *         ending specifically at `nums[i]`.
 *      2. `counts[i]`: number of distinct strictly increasing subsequences of
 *         that exact maximum length `lengths[i]` ending at `nums[i]`.
 * 
 * Q: "Can we solve this in O(N log N) time if N scales up to 10^5?"
 * A: Yes! At L5, mentioning that this scales from O(N^2) DP to O(N log N) using
 *    either Coordinate Compression + Fenwick Tree (BIT) / Segment Tree, OR
 *    Patience Sorting buckets with prefix sums, signals deep algorithmic range.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Initialize every index `i` with `lengths[i] = 1` and `counts[i] = 1`
 * (each element alone forms 1 subsequence of length 1).
 * 
 * For each index `i` from `1` to `N - 1`, scan all earlier indices `j < i`:
 * If `nums[j] < nums[i]`, candidate sequences ending at `j` can extend to `i`
 * with new length `candidateLength = lengths[j] + 1`:
 *   - Case 1 (`candidateLength > lengths[i]`):
 *     We discovered a STRICTLY LONGER subsequence ending at `i`!
 *     Update `lengths[i] = candidateLength` and reset `counts[i] = counts[j]`
 *     (all previous shorter paths ending at `i` are discarded).
 *   - Case 2 (`candidateLength == lengths[i]`):
 *     We discovered ANOTHER equally long way to reach `lengths[i]`!
 *     Accumulate `counts[i] += counts[j]`.
 * 
 * Finally, find `globalMaxLength = max(lengths)` and sum `counts[i]` for every
 * index `i` where `lengths[i] == globalMaxLength`."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 1D Tabulation)
 * ----------------------------------------------------------------------------
 * Example: nums = [1, 3, 5, 4, 7]
 * 
 * Index:    0    1    2    3    4
 * nums:   [ 1,   3,   5,   4,   7 ]
 * 
 * Init:
 * lengths:[ 1,   1,   1,   1,   1 ]
 * counts: [ 1,   1,   1,   1,   1 ]
 * 
 * i = 1 (val = 3):
 *   - j = 0 (1 < 3): candLen = 2 > 1 -> lengths[1] = 2, counts[1] = counts[0] = 1
 * 
 * i = 2 (val = 5):
 *   - j = 0 (1 < 5): candLen = 2 > 1 -> lengths[2] = 2, counts[2] = 1
 *   - j = 1 (3 < 5): candLen = 3 > 2 -> lengths[2] = 3, counts[2] = counts[1] = 1
 * 
 * i = 3 (val = 4):
 *   - j = 0 (1 < 4): candLen = 2 > 1 -> lengths[3] = 2, counts[3] = 1
 *   - j = 1 (3 < 4): candLen = 3 > 2 -> lengths[3] = 3, counts[3] = counts[1] = 1
 *   - j = 2 (5 < 4): false
 * 
 * i = 4 (val = 7):
 *   - j = 0 (1 < 7): candLen = 2 > 1 -> lengths[4] = 2, counts[4] = 1
 *   - j = 1 (3 < 7): candLen = 3 > 2 -> lengths[4] = 3, counts[4] = 1
 *   - j = 2 (5 < 7): candLen = 4 > 3 -> lengths[4] = 4, counts[4] = counts[2] = 1
 *   - j = 3 (4 < 7): candLen = 4 == 4 -> lengths[4] stays 4, counts[4] += counts[3] -> 1 + 1 = 2!
 * 
 * Final arrays:
 * lengths: [ 1, 2, 3, 3, 4 ]
 * counts:  [ 1, 1, 1, 1, 2 ]
 * 
 * globalMaxLength = 4 -> only index 4 has length 4 -> Answer = counts[4] = 2.
 */
public class NumberOfLongestIncreasingSubsequence {

    /**
     * Helper class representing a `(maxLength, pathCount)` pair for a subproblem.
     * Using an explicit value object avoids awkward `int[2]` index magic numbers
     * in recursive and memoized solutions.
     */
    private static class SequenceInfo {
        final int maxLength;
        final int wayCount;

        SequenceInfo(int maxLength, int wayCount) {
            this.maxLength = maxLength;
            this.wayCount = wayCount;
        }
    }

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: For every starting index `startIndex`, recursively explore all
     * larger elements `nextIndex > startIndex` (`nums[nextIndex] > nums[startIndex]`)
     * to compute both the maximum LIS length starting at `startIndex` and the
     * number of paths achieving that length.
     * 
     * TIME COMPLEXITY REASONING: O(2^N)
     * - Without caching, each index `i` branches to up to `N - i - 1` subsequent
     *   indices. On a strictly increasing array `[1, 2, ..., N]`, the recurrence
     *   T(i) = 1 + sum_{j > i} T(j) satisfies T(i) = 2 * T(i + 1), generating
     *   O(2^N) recursive calls across the tree.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No heap cache is allocated.
     * - Each recursive step strictly advances `currentIndex` forward, bounding
     *   the maximum recursion call stack depth to `N` frames -> O(N) space.
     */
    public int findNumberOfLISRecursive(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0;
        }

        int arrayLength = nums.length;
        int globalMaxLength = 0;
        int totalLongestWays = 0;

        // Evaluate every index as a potential starting element of an LIS
        for (int startIndex = 0; startIndex < arrayLength; startIndex++) {
            SequenceInfo infoFromStart = solveRecursive(nums, startIndex);

            if (infoFromStart.maxLength > globalMaxLength) {
                // Found a strictly longer LIS overall; reset the global way counter
                globalMaxLength = infoFromStart.maxLength;
                totalLongestWays = infoFromStart.wayCount;
            } else if (infoFromStart.maxLength == globalMaxLength) {
                // Found another starting point achieving the same global max length
                totalLongestWays += infoFromStart.wayCount;
            }
        }

        return totalLongestWays;
    }

    /**
     * Recursive helper returning `(maxLength, wayCount)` for the longest strictly
     * increasing subsequences STARTING specifically at `nums[currentIndex]`.
     */
    private SequenceInfo solveRecursive(int[] nums, int currentIndex) {
        // Base state: `nums[currentIndex]` by itself forms 1 subsequence of length 1
        int bestLengthFromHere = 1;
        int bestWaysFromHere = 1;

        int currentValue = nums[currentIndex];

        // Try extending the subsequence with every strictly larger element to the right
        for (int nextIndex = currentIndex + 1; nextIndex < nums.length; nextIndex++) {
            int nextValue = nums[nextIndex];

            if (nextValue > currentValue) {
                SequenceInfo suffixInfo = solveRecursive(nums, nextIndex);
                int candidateLength = 1 + suffixInfo.maxLength;

                if (candidateLength > bestLengthFromHere) {
                    // Strictly longer path found; adopt its length and path count
                    bestLengthFromHere = candidateLength;
                    bestWaysFromHere = suffixInfo.wayCount;
                } else if (candidateLength == bestLengthFromHere) {
                    // Equally long path found; add its distinct paths to our total
                    bestWaysFromHere += suffixInfo.wayCount;
                }
            }
        }

        return new SequenceInfo(bestLengthFromHere, bestWaysFromHere);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Cache the `SequenceInfo(maxLength, wayCount)` computed for each
     * `currentIndex` in `memoTable[currentIndex]`, so every index's suffix LIS
     * is solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are `N` distinct states (`currentIndex` from `0` to `N - 1`).
     * - Each state is computed once and cached in `memoTable`.
     * - Computing state `i` scans `N - i - 1` elements to its right, doing O(1)
     *   work per element -> sum_{i=0..N-1} (N - i - 1) = O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `memoTable` stores `N` `SequenceInfo` references -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` -> O(N) stack space.
     */
    public int findNumberOfLISMemo(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0;
        }

        int arrayLength = nums.length;
        SequenceInfo[] memoTable = new SequenceInfo[arrayLength];

        int globalMaxLength = 0;
        int totalLongestWays = 0;

        for (int startIndex = 0; startIndex < arrayLength; startIndex++) {
            SequenceInfo infoFromStart = solveMemo(nums, startIndex, memoTable);

            if (infoFromStart.maxLength > globalMaxLength) {
                globalMaxLength = infoFromStart.maxLength;
                totalLongestWays = infoFromStart.wayCount;
            } else if (infoFromStart.maxLength == globalMaxLength) {
                totalLongestWays += infoFromStart.wayCount;
            }
        }

        return totalLongestWays;
    }

    /**
     * Top-down memoized helper returning `(maxLength, wayCount)` starting at `currentIndex`.
     */
    private SequenceInfo solveMemo(int[] nums, int currentIndex, SequenceInfo[] memoTable) {
        // Cache Hit: Return the precomputed SequenceInfo in O(1) time
        if (memoTable[currentIndex] != null) {
            return memoTable[currentIndex];
        }

        int bestLengthFromHere = 1;
        int bestWaysFromHere = 1;
        int currentValue = nums[currentIndex];

        for (int nextIndex = currentIndex + 1; nextIndex < nums.length; nextIndex++) {
            int nextValue = nums[nextIndex];

            if (nextValue > currentValue) {
                SequenceInfo suffixInfo = solveMemo(nums, nextIndex, memoTable);
                int candidateLength = 1 + suffixInfo.maxLength;

                if (candidateLength > bestLengthFromHere) {
                    bestLengthFromHere = candidateLength;
                    bestWaysFromHere = suffixInfo.wayCount;
                } else if (candidateLength == bestLengthFromHere) {
                    bestWaysFromHere += suffixInfo.wayCount;
                }
            }
        }

        SequenceInfo computedInfo = new SequenceInfo(bestLengthFromHere, bestWaysFromHere);
        memoTable[currentIndex] = computedInfo;
        return computedInfo;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (Dual-Array Tabulation — L4/L5 Target)
     * ========================================================================
     * Idea: Maintain two 1D primitive arrays of length `N`:
     *   - `lisLengths[i]`: length of the longest strictly increasing subsequence
     *     ending at `nums[i]`.
     *   - `lisCounts[i]`: number of distinct strictly increasing subsequences
     *     of length `lisLengths[i]` ending at `nums[i]`.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Initializing both arrays takes O(N) time.
     * - The nested loops execute `N * (N - 1) / 2` iterations (`currentIndex`
     *   from `1` to `N - 1`, `prevIndex` from `0` to `currentIndex - 1`),
     *   performing O(1) comparisons and updates per iteration -> O(N^2) time.
     * - The final reduction scan takes O(N) time -> overall O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - Two primitive `int[]` arrays of size `N` (`lisLengths` and `lisCounts`)
     *   use `2 * N` integers (~16 KB for N = 2000) -> O(N) space.
     * - Note: Just like standard LIS, we cannot collapse these 1D arrays to O(1)
     *   because index `i` must inspect all prior indices `0 .. i - 1`.
     */
    public int findNumberOfLISTabulation(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0;
        }

        int arrayLength = nums.length;

        // lisLengths[i] = max length of strictly increasing subsequence ending at `i`
        int[] lisLengths = new int[arrayLength];

        // lisCounts[i] = number of distinct subsequences achieving `lisLengths[i]` at `i`
        int[] lisCounts = new int[arrayLength];

        // Every single element is a valid increasing subsequence of length 1 with count 1
        Arrays.fill(lisLengths, 1);
        Arrays.fill(lisCounts, 1);

        int globalMaxLength = 1;

        for (int currentIndex = 1; currentIndex < arrayLength; currentIndex++) {
            int currentValue = nums[currentIndex];

            for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
                int prevValue = nums[prevIndex];

                // Verify strict inequality condition before extending
                boolean isStrictlyIncreasing = (prevValue < currentValue);
                if (!isStrictlyIncreasing) {
                    continue;
                }

                int candidateLength = lisLengths[prevIndex] + 1;

                if (candidateLength > lisLengths[currentIndex]) {
                    // Found a strictly longer subsequence ending at `currentIndex`:
                    // update length and overwrite count with `lisCounts[prevIndex]`
                    lisLengths[currentIndex] = candidateLength;
                    lisCounts[currentIndex] = lisCounts[prevIndex];
                } else if (candidateLength == lisLengths[currentIndex]) {
                    // Found another distinct subsequence tying the best length at `currentIndex`:
                    // accumulate its path count
                    lisCounts[currentIndex] += lisCounts[prevIndex];
                }
            }

            // Track the maximum LIS length seen anywhere in the array so far
            if (lisLengths[currentIndex] > globalMaxLength) {
                globalMaxLength = lisLengths[currentIndex];
            }
        }

        // Sum the counts of all ending positions that achieved `globalMaxLength`
        int totalLongestWays = 0;
        for (int index = 0; index < arrayLength; index++) {
            if (lisLengths[index] == globalMaxLength) {
                totalLongestWays += lisCounts[index];
            }
        }

        return totalLongestWays;
    }

    /**
     * ========================================================================
     * APPROACH 4: Fenwick Tree / Binary Indexed Tree (L5 O(N log N) Bonus)
     * ========================================================================
     * Idea: In Approach 3, scanning all `prevIndex < currentIndex` with
     * `nums[prevIndex] < nums[currentIndex]` is simply a **prefix range query**
     * over value ranks!
     * 
     * By coordinate-compressing `nums` into ranks `1 .. M` (where `M <= N`),
     * a Binary Indexed Tree (Fenwick Tree) storing `(maxLength, totalWays)`
     * pairs can:
     *   1. Query the best `(maxLength, totalWays)` among all values strictly
     *      less than `rank` (`queryPrefix(rank - 1)`) in O(log N) time.
     *   2. Update `rank` with `(bestPrevLength + 1, bestPrevWays)` in O(log N) time.
     * 
     * TIME COMPLEXITY REASONING: O(N log N)
     * - Coordinate compression (cloning, sorting, and binary searching ranks)
     *   takes O(N log N) time.
     * - For each of the `N` elements, we execute one BIT prefix query and one
     *   BIT point update, each traversing O(log M) = O(log N) tree nodes -> O(N log N).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `sortedUniqueValues` takes O(N) space.
     * - `treeMaxLengths` and `treeWayCounts` arrays of size `M + 1` take O(N) space.
     */
    public int findNumberOfLISFenwickTree(int[] nums) {
        if (nums == null || nums.length == 0) {
            return 0;
        }

        // Step 1: Coordinate compression — map arbitrary values in [-10^6, 10^6]
        // to dense 1-based ranks `1 .. uniqueCount`
        int[] sortedUniqueValues = Arrays.stream(nums).distinct().sorted().toArray();
        int uniqueCount = sortedUniqueValues.length;

        // Fenwick Tree arrays (1-indexed) storing the best (length, count) per rank node
        int[] treeMaxLengths = new int[uniqueCount + 1];
        int[] treeWayCounts = new int[uniqueCount + 1];

        for (int currentValue : nums) {
            // Find 1-based rank of `currentValue` via binary search
            int zeroBasedRank = Arrays.binarySearch(sortedUniqueValues, currentValue);
            int rank = zeroBasedRank + 1;

            // Query all strictly smaller values (`1 .. rank - 1`) for the best prefix LIS
            SequenceInfo bestPrefix = queryFenwickPrefix(rank - 1, treeMaxLengths, treeWayCounts);

            int newLength = bestPrefix.maxLength + 1;
            int newWays = Math.max(1, bestPrefix.wayCount);

            // Insert `(newLength, newWays)` at `rank` and propagate up the Fenwick Tree
            updateFenwickPoint(rank, newLength, newWays, treeMaxLengths, treeWayCounts);
        }

        // Query the entire rank range `1 .. uniqueCount` for the global maximum LIS count
        SequenceInfo globalResult = queryFenwickPrefix(uniqueCount, treeMaxLengths, treeWayCounts);
        return globalResult.wayCount;
    }

    /**
     * Queries the Fenwick Tree over ranks `[1 ... maxRank]` to find the maximum
     * LIS length and the total number of ways to achieve it.
     */
    private SequenceInfo queryFenwickPrefix(int maxRank, int[] treeMaxLengths, int[] treeWayCounts) {
        int bestLength = 0;
        int totalWays = 0;

        for (int index = maxRank; index > 0; index -= (index & -index)) {
            int nodeLength = treeMaxLengths[index];
            int nodeWays = treeWayCounts[index];

            if (nodeLength > bestLength) {
                bestLength = nodeLength;
                totalWays = nodeWays;
            } else if (nodeLength == bestLength && nodeLength > 0) {
                totalWays += nodeWays;
            }
        }

        return new SequenceInfo(bestLength, totalWays);
    }

    /**
     * Updates the Fenwick Tree at `rank` (and all covering parent nodes) with a
     * newly discovered `(candidateLength, candidateWays)` pair.
     */
    private void updateFenwickPoint(
        int rank,
        int candidateLength,
        int candidateWays,
        int[] treeMaxLengths,
        int[] treeWayCounts
    ) {
        for (int index = rank; index < treeMaxLengths.length; index += (index & -index)) {
            if (candidateLength > treeMaxLengths[index]) {
                treeMaxLengths[index] = candidateLength;
                treeWayCounts[index] = candidateWays;
            } else if (candidateLength == treeMaxLengths[index]) {
                treeWayCounts[index] += candidateWays;
            }
        }
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new NumberOfLongestIncreasingSubsequence();

        record TestCase(int[] nums, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[]{1, 3, 5, 4, 7}, 2),              // Example 1: [1,3,5,7] and [1,3,4,7]
            new TestCase(new int[]{2, 2, 2, 2, 2}, 5),              // Example 2: all equal -> 5 sequences of length 1
            new TestCase(new int[]{1, 2, 4, 3, 5, 4, 7, 2}, 3),     // Multiple branching paths
            new TestCase(new int[]{5, 4, 3, 2, 1}, 5),              // Strictly decreasing -> 5 sequences of length 1
            new TestCase(new int[]{1, 2, 3, 4, 5}, 1),              // Strictly increasing -> 1 sequence of length 5
            new TestCase(new int[]{-10, -5, -8, 0}, 2)              // Negative values
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Input    : " + Arrays.toString(tc.nums));
            System.out.println("Expected : " + tc.expected);

            if (tc.nums.length <= 15) {
                System.out.println("Recursive (Brute)  : " + solver.findNumberOfLISRecursive(tc.nums));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 15)");
            }

            System.out.println("Memoization        : " + solver.findNumberOfLISMemo(tc.nums));
            System.out.println("Tabulation 1D      : " + solver.findNumberOfLISTabulation(tc.nums));
            System.out.println("Fenwick Tree O(NlgN): " + solver.findNumberOfLISFenwickTree(tc.nums));
            System.out.println();
        }
    }
}














































import java.util.Arrays;

public class NumberOfLongestIncreasingSubsequences {

    /*
     * LeetCode 673: Number of Longest Increasing Subsequences
     *
     * Pattern:
     *   Dynamic Programming
     *   Longest Increasing Subsequence
     *   Counting Optimal Subsequences
     *
     * Goal:
     *   Return the number of strictly increasing subsequences
     *   having the maximum possible length.
     *
     * IMPORTANT:
     *   Subsequences are distinguished by their selected indices.
     *
     *   Strictly increasing means:
     *       nums[j] < nums[i]
     *
     *   Equal values cannot extend one another.
     *
     * Approaches:
     *   1. Pure Recursion
     *   2. Top-Down DP (Memoization)
     *   3. Bottom-Up DP (Tabulation)
     *
     * Recommended:
     *   Bottom-Up O(n^2) DP.
     */


    // ============================================================
    // HELPER CLASS: STORE LENGTH AND NUMBER OF WAYS
    // ============================================================

    /*
     * Used by recursive approaches.
     *
     * length:
     *   Maximum length achievable from the current state.
     *
     * count:
     *   Number of ways to achieve that maximum length.
     */
    private static class Result {

        int length;
        int count;

        Result(int length, int count) {
            this.length = length;
            this.count = count;
        }
    }


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public static int findNumberOfLISRecursion(int[] nums) {

        int n = nums.length;

        // Global maximum LIS length.
        int longestLength = 0;

        // Number of subsequences having the global maximum length.
        int totalCount = 0;

        /*
         * We calculate the best increasing subsequence
         * ending at every index.
         *
         * Every index can serve as the final element
         * of a longest increasing subsequence.
         */
        for (int endIndex = 0; endIndex < n; endIndex++) {

            Result result = solveEndingAt(nums, endIndex);

            // Found a globally longer subsequence.
            if (result.length > longestLength) {

                longestLength = result.length;

                // Only subsequences ending at this index
                // achieve the newly discovered maximum.
                totalCount = result.count;

            } else if (result.length == longestLength) {

                // Another ending index achieves the same
                // global maximum length.
                //
                // These are different index subsequences,
                // so add their counts.
                totalCount += result.count;
            }
        }

        return totalCount;
    }

    /*
     * State:
     *
     * solveEndingAt(nums, endIndex)
     *
     * Returns:
     *
     *   1. Maximum LIS length ending exactly at endIndex.
     *   2. Number of LIS achieving that length and ending there.
     *
     * We try every possible previous index.
     *
     * If nums[previousIndex] < nums[endIndex],
     * we can append nums[endIndex] to a subsequence
     * ending at previousIndex.
     */

    private static Result solveEndingAt(
            int[] nums,
            int endIndex) {

        /*
         * Base case:
         *
         * The element itself forms an increasing subsequence
         * of length 1.
         *
         * There is exactly one such subsequence:
         * the single element at endIndex.
         */
        int bestLength = 1;
        int bestCount = 1;

        // Examine every possible previous element.
        for (int previousIndex = 0;
             previousIndex < endIndex;
             previousIndex++) {

            // Strictly increasing condition.
            if (nums[previousIndex] < nums[endIndex]) {

                /*
                 * Recursively calculate the best subsequences
                 * ending at previousIndex.
                 */
                Result previousResult =
                        solveEndingAt(nums, previousIndex);

                // Appending nums[endIndex] increases length by 1.
                int candidateLength =
                        previousResult.length + 1;

                // CASE 1:
                // We discovered a longer subsequence.
                if (candidateLength > bestLength) {

                    bestLength = candidateLength;

                    // All optimal subsequences ending at
                    // previousIndex can be extended.
                    bestCount = previousResult.count;

                }

                // CASE 2:
                // We discovered another way to achieve
                // the same optimal length.
                else if (candidateLength == bestLength) {

                    // These subsequences have different
                    // preceding index choices.
                    bestCount += previousResult.count;
                }
            }
        }

        return new Result(bestLength, bestCount);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // ============================================================

    public static int findNumberOfLISMemoization(int[] nums) {

        int n = nums.length;

        /*
         * memo[i] stores the Result for the LIS ending at i.
         *
         * Each index has only one result:
         *
         *   Best length ending at i
         *   Number of ways to achieve that length ending at i
         *
         * Null means the state has not yet been calculated.
         */
        Result[] memo = new Result[n];

        int longestLength = 0;
        int totalCount = 0;

        // Solve every possible ending index.
        for (int endIndex = 0; endIndex < n; endIndex++) {

            Result result =
                    solveEndingAtMemoized(nums, endIndex, memo);

            // Found a longer global LIS.
            if (result.length > longestLength) {

                longestLength = result.length;
                totalCount = result.count;

            } else if (result.length == longestLength) {

                // Another endpoint produces an LIS
                // of the same global length.
                totalCount += result.count;
            }
        }

        return totalCount;
    }

    private static Result solveEndingAtMemoized(
            int[] nums,
            int endIndex,
            Result[] memo) {

        // Return the cached answer if this ending index
        // has already been calculated.
        if (memo[endIndex] != null) {
            return memo[endIndex];
        }

        // Every element by itself forms an LIS of length 1.
        int bestLength = 1;
        int bestCount = 1;

        // Try every previous index.
        for (int previousIndex = 0;
             previousIndex < endIndex;
             previousIndex++) {

            // Only strictly smaller values can precede nums[endIndex].
            if (nums[previousIndex] < nums[endIndex]) {

                // Calculate or retrieve the previous state.
                Result previousResult =
                        solveEndingAtMemoized(
                                nums,
                                previousIndex,
                                memo
                        );

                int candidateLength =
                        previousResult.length + 1;

                // Found a longer subsequence ending here.
                if (candidateLength > bestLength) {

                    bestLength = candidateLength;

                    // Every optimal subsequence ending at
                    // previousIndex can be extended by this value.
                    bestCount = previousResult.count;

                }

                // Found another optimal way to achieve
                // the same length.
                else if (candidateLength == bestLength) {

                    // Add the ways from this previous index.
                    bestCount += previousResult.count;
                }
            }
        }

        // Store both the optimal length and its count.
        memo[endIndex] = new Result(bestLength, bestCount);

        return memo[endIndex];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // ============================================================

    public static int findNumberOfLISTabulation(int[] nums) {

        int n = nums.length;

        /*
         * length[i]:
         *
         * Length of the longest strictly increasing
         * subsequence ending at index i.
         *
         * count[i]:
         *
         * Number of strictly increasing subsequences
         * of length length[i] ending at index i.
         */

        int[] length = new int[n];
        int[] count = new int[n];

        /*
         * BASE CASE:
         *
         * Every element can form a subsequence by itself.
         *
         * Therefore:
         *
         * length[i] = 1
         * count[i]  = 1
         */
        Arrays.fill(length, 1);
        Arrays.fill(count, 1);

        // Process each index as the potential final element.
        for (int i = 0; i < n; i++) {

            // Try every previous index.
            for (int j = 0; j < i; j++) {

                /*
                 * STRICTLY INCREASING CONDITION:
                 *
                 * nums[j] must be smaller than nums[i].
                 *
                 * Equal values cannot extend the subsequence.
                 */
                if (nums[j] < nums[i]) {

                    /*
                     * Candidate subsequence:
                     *
                     * An LIS ending at j, followed by nums[i].
                     *
                     * Its length is:
                     *
                     * length[j] + 1
                     */
                    int candidateLength = length[j] + 1;

                    // ------------------------------------------------
                    // CASE 1: FOUND A LONGER SUBSEQUENCE
                    // ------------------------------------------------

                    if (candidateLength > length[i]) {

                        /*
                         * The new candidate is better than
                         * everything previously found for i.
                         *
                         * Update the best length.
                         */
                        length[i] = candidateLength;

                        /*
                         * Every optimal subsequence ending at j
                         * can be extended by nums[i].
                         *
                         * Since this is a NEW best length,
                         * discard the counts from shorter
                         * subsequences ending at i.
                         *
                         * Copy the count from j.
                         */
                        count[i] = count[j];
                    }

                    // ------------------------------------------------
                    // CASE 2: FOUND ANOTHER WAY TO ACHIEVE
                    //          THE SAME LONGEST LENGTH
                    // ------------------------------------------------

                    else if (candidateLength == length[i]) {

                        /*
                         * This candidate achieves the same
                         * optimal length ending at i.
                         *
                         * Its preceding index j may be different
                         * from the previous candidates.
                         *
                         * Therefore, these are additional
                         * distinct subsequences.
                         *
                         * Add their count.
                         */
                        count[i] += count[j];
                    }

                    // ------------------------------------------------
                    // CASE 3: SHORTER CANDIDATE
                    // ------------------------------------------------

                    /*
                     * If candidateLength < length[i],
                     * this candidate cannot contribute to
                     * the longest subsequences ending at i.
                     *
                     * So we do nothing.
                     */
                }
            }
        }

        // --------------------------------------------------------
        // FIND THE GLOBAL LIS LENGTH
        // --------------------------------------------------------

        /*
         * The global LIS can end at any index.
         *
         * Therefore, the overall LIS length is:
         *
         * max(length[i])
         */
        int longestLength = 0;

        for (int i = 0; i < n; i++) {
            longestLength = Math.max(longestLength, length[i]);
        }

        // --------------------------------------------------------
        // COUNT ALL SUBSEQUENCES HAVING THE GLOBAL LIS LENGTH
        // --------------------------------------------------------

        int totalCount = 0;

        for (int i = 0; i < n; i++) {

            /*
             * Only indices whose ending LIS length equals
             * the global maximum contribute to the answer.
             */
            if (length[i] == longestLength) {

                totalCount += count[i];
            }
        }

        return totalCount;
    }


    // ============================================================
    // MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        int[] nums = {1, 3, 5, 4, 7};

        System.out.println(
                "Recursion: " +
                findNumberOfLISRecursion(nums)
        );

        System.out.println(
                "Memoization: " +
                findNumberOfLISMemoization(nums)
        );

        System.out.println(
                "Tabulation: " +
                findNumberOfLISTabulation(nums)
        );

        // Expected output:
        //
        // Recursion: 2
        // Memoization: 2
        // Tabulation: 2

        int[] nums2 = {2, 2, 2, 2, 2};

        System.out.println(
                "Duplicate Values: " +
                findNumberOfLISTabulation(nums2)
        );

        // Expected output:
        //
        // Duplicate Values: 5
    }
}

























































import java.util.Arrays;

class NumberOfLIS {

    // Time: O(n²)
    // Space: O(n)
    public int findNumberOfLIS(int[] nums) {
        int n = nums.length;
        if (n == 0)
            return 0;
        int[] lens = new int[n];
        int[] counts = new int[n];
        Arrays.fill(lens, 1);
        Arrays.fill(counts, 1);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (nums[i] > nums[j]) {
                    if (lens[j] + 1 > lens[i]) {
                        lens[i] = lens[j] + 1;
                        counts[i] = counts[j];
                    } else if (lens[j] + 1 == lens[i]) {
                        counts[i] += counts[j];
                    }
                }
            }
        }
        int max = 0;
        for (int len : lens) {
            max = Math.max(len, max);
        }
        int res = 0;
        for (int i = 0; i < n; i++) {
            if (lens[i] == max)
                res += counts[i];
        }
        return res;
    }

}
