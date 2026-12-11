import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Maximum Length of Pair Chain (LeetCode 646)
 * You are given an array of `n` pairs `pairs` where `pairs[i] = [left_i, right_i]`
 * and `left_i < right_i`.
 * 
 * A pair `p2 = [c, d]` follows a pair `p1 = [a, b]` if `b < c`. A chain of pairs
 * can be formed in this fashion.
 * 
 * Return the length of the longest chain that can be formed.
 * You do not need to use up all the given intervals, and you can select pairs
 * in any order.
 * 
 * Constraints:
 * n == pairs.length
 * 1 <= n <= 1000
 * -1000 <= left_i < right_i <= 1000
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem sits directly at the intersection of
 * Longest Increasing Subsequence (LIS) Dynamic Programming and Classic Greedy
 * Interval Scheduling.
 * 
 * Q: "Is the chaining condition strict inequality (`b < c`) or non-strict (`b <= c`)?"
 * A: Strict inequality (`b < c`). For example, `[1, 2]` CANNOT chain into `[2, 3]`
 *    because `2 < 2` is false.
 * 
 * Q: "Can we reorder the pairs freely, or must we respect their original array indices?"
 * A: The problem explicitly allows selecting pairs in ANY order. Sorting the
 *    pairs first unlocks both O(N^2) LIS Dynamic Programming and O(N log N)
 *    Greedy Interval Scheduling.
 * 
 * Q: "Why should we sort by the END coordinate (`right_i`) rather than the START
 *     coordinate (`left_i`) for the Greedy solution?"
 * A: CRITICAL SENIOR INSIGHT — INTERVAL SCHEDULING EXCHANGE ARGUMENT:
 *    Suppose `pairs = [[1, 100], [2, 3], [4, 5]]`.
 *    - Sorting by `left_i` picks `[1, 100]` first, blocking `[2, 3]` and `[4, 5]`
 *      (chain length = 1).
 *    - Sorting by `right_i` picks `[2, 3]` first because finishing as early as
 *      possible maximizes the remaining coordinate space for future pairs! That
 *      allows us to chain `[2, 3] -> [4, 5]` (chain length = 2).
 *    By a classic exchange argument, replacing any first pair in an optimal chain
 *    with the pair having the smallest `right_i` yields a valid chain of equal
 *    or greater length.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "We can solve this at three distinct efficiency tiers:
 *  1. DP / LIS Paradigm (O(N^2) Time, O(N) Space):
 *     Sort pairs by `left_i` ascending. Define `dp[i]` as the longest chain
 *     ending at `pairs[i]`. For every earlier pair `j < i`, if `pairs[j][1] < pairs[i][0]`,
 *     we can extend `dp[j]` to `dp[j] + 1`.
 *  2. Greedy Interval Scheduling (O(N log N) Time, O(1) Auxiliary Space):
 *     Sort pairs by `right_i` ascending. Greedily append every pair whose
 *     `left_i` is strictly greater than `lastChainEnd`, updating `lastChainEnd`.
 *  3. Coordinate-Bucketed Greedy (O(N + V) Time, O(V) Space):
 *     Since coordinates are bounded in `[-1000, 1000]` (`V = 2001`), we can
 *     bucket each `right_i` to its largest `left_i` to achieve linear O(N + V)
 *     runtime without comparison sorting."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Greedy Sorted by End Coordinate)
 * ----------------------------------------------------------------------------
 * Example: pairs = [[1, 2], [7, 8], [4, 5], [2, 3]]
 * 
 * Step 1: Sort ascending by `right` (second element):
 *   Sorted pairs = [ [1, 2], [2, 3], [4, 5], [7, 8] ]
 * 
 * Step 2: Sweep left-to-right tracking `lastChainEnd`:
 *   - Init: `lastChainEnd = -INF`, `chainLength = 0`
 *   - Pair [1, 2]: `1 > -INF` (Valid!) -> pick [1, 2], `lastChainEnd = 2`, `chainLength = 1`
 *   - Pair [2, 3]: `2 > 2` is FALSE     -> skip [2, 3] (overlaps at endpoint 2)
 *   - Pair [4, 5]: `4 > 2` (Valid!)    -> pick [4, 5], `lastChainEnd = 5`, `chainLength = 2`
 *   - Pair [7, 8]: `7 > 5` (Valid!)    -> pick [7, 8], `lastChainEnd = 8`, `chainLength = 3`
 * 
 * Final Answer: 3 (`[1, 2] -> [4, 5] -> [7, 8]`).
 */
public class MaximumLengthOfPairChain {

    /**
     * Helper method to clone and sort pairs ascending by their start coordinate `pair[0]`
     * (breaking ties by end coordinate `pair[1]`) without mutating the caller's input array.
     */
    private int[][] cloneAndSortByStart(int[][] pairs) {
        int totalPairs = pairs.length;
        int[][] sortedPairs = new int[totalPairs][2];

        for (int index = 0; index < totalPairs; index++) {
            sortedPairs[index][0] = pairs[index][0];
            sortedPairs[index][1] = pairs[index][1];
        }

        Arrays.sort(sortedPairs, (firstPair, secondPair) -> {
            if (firstPair[0] != secondPair[0]) {
                return Integer.compare(firstPair[0], secondPair[0]);
            }
            return Integer.compare(firstPair[1], secondPair[1]);
        });

        return sortedPairs;
    }

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: Sort the pairs by start coordinate so valid chains flow strictly
     * from left to right. At each index, explore both decisions:
     *   1. Skip the current pair.
     *   2. Include the current pair (if its start coordinate is strictly greater
     *      than the end coordinate of the previously chosen pair).
     * 
     * TIME COMPLEXITY REASONING: O(N log N + 2^N)
     * - Cloning and sorting `N` pairs takes O(N log N) time.
     * - At each of the `N` indices, the recursion branches into up to 2 recursive
     *   calls (skip vs. include), producing a binary recursion tree of depth `N`
     *   with up to O(2^N) nodes, each performing O(1) work.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `sortedPairs` stores a copy of `N` pairs -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack space.
     */
    public int findLongestChainRecursive(int[][] pairs) {
        if (pairs == null || pairs.length == 0) {
            return 0;
        }

        int[][] sortedPairs = cloneAndSortByStart(pairs);

        // Pass `previousPairIndex = -1` to indicate no pair has been selected yet
        return solveRecursive(sortedPairs, 0, -1);
    }

    /**
     * Recursive helper returning the longest valid chain achievable from
     * `sortedPairs[currentIndex ... end]` given `previousPairIndex` as the tail.
     */
    private int solveRecursive(int[][] sortedPairs, int currentIndex, int previousPairIndex) {
        // BASE CASE: All pairs have been considered; no further pairs can be added
        if (currentIndex == sortedPairs.length) {
            return 0;
        }

        // Universe 1: Skip the current pair and advance to the next index
        int chainLengthIfSkipped = solveRecursive(sortedPairs, currentIndex + 1, previousPairIndex);

        // Universe 2: Include the current pair if it can legally follow `previousPairIndex`
        int chainLengthIfIncluded = 0;
        int currentPairStart = sortedPairs[currentIndex][0];

        boolean hasNoPreviousPair = (previousPairIndex == -1);
        boolean canFollowPreviousPair = !hasNoPreviousPair
                && (sortedPairs[previousPairIndex][1] < currentPairStart);

        if (hasNoPreviousPair || canFollowPreviousPair) {
            // Gain 1 pair in the chain and update `previousPairIndex` to `currentIndex`
            chainLengthIfIncluded = 1 + solveRecursive(sortedPairs, currentIndex + 1, currentIndex);
        }

        // Return whichever decision yields the longer chain
        return Math.max(chainLengthIfSkipped, chainLengthIfIncluded);
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Different subsets of earlier pairs frequently end at the exact same
     * `previousPairIndex` when arriving at `currentIndex`. By shifting `previousPairIndex`
     * by `+1` (mapping `-1 -> 0` and `0..N-1 -> 1..N`), we cache every state
     * `(currentIndex, previousPairIndex + 1)` in a 2D `memoTable`.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Sorting takes O(N log N) time.
     * - There are `N * (N + 1)` unique `(currentIndex, previousPairIndex + 1)` states.
     * - Each state is evaluated at most once and transitions in O(1) time -> O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N^2)
     * - `memoTable` allocates an `N x (N + 1)` integer matrix -> O(N^2) heap space.
     * - `sortedPairs` takes O(N) heap space and the recursion stack reaches depth O(N),
     *   both dominated by O(N^2).
     */
    public int findLongestChainMemo(int[][] pairs) {
        if (pairs == null || pairs.length == 0) {
            return 0;
        }

        int totalPairs = pairs.length;
        int[][] sortedPairs = cloneAndSortByStart(pairs);

        // memoTable[currentIndex][previousPairIndex + 1] caches the longest chain
        // starting at `currentIndex` when the last picked pair was `previousPairIndex`.
        int[][] memoTable = new int[totalPairs][totalPairs + 1];
        for (int[] rowArray : memoTable) {
            Arrays.fill(rowArray, -1);
        }

        return solveMemo(sortedPairs, 0, -1, memoTable);
    }

    /**
     * Top-down memoized helper to compute the longest chain from `(currentIndex, previousPairIndex)`.
     */
    private int solveMemo(int[][] sortedPairs, int currentIndex, int previousPairIndex, int[][] memoTable) {
        if (currentIndex == sortedPairs.length) {
            return 0;
        }

        // Offset `previousPairIndex` by +1 so `-1` maps cleanly to column index `0`
        int shiftedPrevIndex = previousPairIndex + 1;

        // Cache Hit: Return previously computed result in O(1) time
        if (memoTable[currentIndex][shiftedPrevIndex] != -1) {
            return memoTable[currentIndex][shiftedPrevIndex];
        }

        // Choice 1: Skip the current pair
        int chainLengthIfSkipped = solveMemo(sortedPairs, currentIndex + 1, previousPairIndex, memoTable);

        // Choice 2: Include the current pair if compatible with `previousPairIndex`
        int chainLengthIfIncluded = 0;
        int currentPairStart = sortedPairs[currentIndex][0];

        boolean hasNoPreviousPair = (previousPairIndex == -1);
        boolean canFollowPreviousPair = !hasNoPreviousPair
                && (sortedPairs[previousPairIndex][1] < currentPairStart);

        if (hasNoPreviousPair || canFollowPreviousPair) {
            chainLengthIfIncluded = 1 + solveMemo(sortedPairs, currentIndex + 1, currentIndex, memoTable);
        }

        int bestChainLength = Math.max(chainLengthIfSkipped, chainLengthIfIncluded);

        // Store the result in `memoTable` before returning
        memoTable[currentIndex][shiftedPrevIndex] = bestChainLength;
        return bestChainLength;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (1D LIS Tabulation)
     * ========================================================================
     * Idea: Sort pairs ascending by start coordinate `pair[0]`. Define
     * `longestChainEndingAt[i]` as the maximum length of a valid chain whose
     * final pair is `sortedPairs[i]`.
     * 
     * For each pair `i`, scan all earlier pairs `j < i`. Whenever `sortedPairs[j][1] < sortedPairs[i][0]`,
     * pair `i` can extend the chain ending at `j`.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Cloning and sorting `N` pairs takes O(N log N) time.
     * - The nested loops execute `N * (N - 1) / 2` iterations, performing O(1)
     *   comparisons and updates per iteration -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `sortedPairs` uses O(N) space and `longestChainEndingAt` uses a 1D integer
     *   array of size `N` -> O(N) total space (improving from O(N^2) in Memoization).
     */
    public int findLongestChainTabulation(int[][] pairs) {
        if (pairs == null || pairs.length == 0) {
            return 0;
        }

        int totalPairs = pairs.length;
        int[][] sortedPairs = cloneAndSortByStart(pairs);

        // longestChainEndingAt[i] = max chain length ending specifically with `sortedPairs[i]`
        int[] longestChainEndingAt = new int[totalPairs];

        // Every individual pair forms a valid chain of length 1 by itself
        Arrays.fill(longestChainEndingAt, 1);

        int globalMaxChainLength = 1;

        for (int currentIndex = 1; currentIndex < totalPairs; currentIndex++) {
            int currentPairStart = sortedPairs[currentIndex][0];

            for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
                int previousPairEnd = sortedPairs[prevIndex][1];

                // Check strict chaining condition: `b < c`
                boolean canChainAfterPrevious = (previousPairEnd < currentPairStart);

                if (canChainAfterPrevious) {
                    int candidateChainLength = longestChainEndingAt[prevIndex] + 1;
                    if (candidateChainLength > longestChainEndingAt[currentIndex]) {
                        longestChainEndingAt[currentIndex] = candidateChainLength;
                    }
                }
            }

            // Track the longest chain found across all ending positions
            if (longestChainEndingAt[currentIndex] > globalMaxChainLength) {
                globalMaxChainLength = longestChainEndingAt[currentIndex];
            }
        }

        return globalMaxChainLength;
    }

    /**
     * ========================================================================
     * APPROACH 4: Greedy Interval Scheduling (L4/L5 Optimal Target)
     * ========================================================================
     * Idea: Sort the pairs ascending by their END coordinate (`pair[1]`).
     * Greedily select the pair that finishes earliest, set `lastChainEnd` to its
     * end coordinate, and scan forward—picking every subsequent pair whose
     * start coordinate `pair[0]` is strictly greater than `lastChainEnd`.
     * 
     * TIME COMPLEXITY REASONING: O(N log N)
     * - Cloning and sorting `N` pairs by `pair[1]` takes O(N log N) time using
     *   TimSort / Dual-Pivot Quicksort.
     * - The subsequent linear scan visits each of the `N` pairs once, performing
     *   O(1) comparisons per pair -> O(N) time.
     * - Overall time complexity is dominated by sorting: O(N log N).
     * 
     * SPACE COMPLEXITY REASONING: O(N) (or O(1) auxiliary if in-place sort is allowed)
     * - Cloning the input to avoid side-effects uses O(N) space. If sorting `pairs`
     *   in place is permitted by the interviewer, auxiliary space drops to O(log N)
     *   for the sorting call stack and O(1) extra variables.
     */
    public int findLongestChainGreedy(int[][] pairs) {
        if (pairs == null || pairs.length == 0) {
            return 0;
        }

        int totalPairs = pairs.length;
        int[][] sortedByEnd = new int[totalPairs][2];
        for (int index = 0; index < totalPairs; index++) {
            sortedByEnd[index][0] = pairs[index][0];
            sortedByEnd[index][1] = pairs[index][1];
        }

        // Sort ascending by end coordinate `pair[1]` so we always commit to the
        // interval that frees up the timeline earliest
        Arrays.sort(sortedByEnd, Comparator.comparingInt(pair -> pair[1]));

        int chainLength = 0;
        // Initialize `lastChainEnd` below the minimum possible coordinate (-1000)
        int lastChainEnd = Integer.MIN_VALUE;

        for (int[] currentPair : sortedByEnd) {
            int currentPairStart = currentPair[0];
            int currentPairEnd = currentPair[1];

            // If this pair starts strictly after our current chain ends, append it
            boolean canAppendPair = (currentPairStart > lastChainEnd);

            if (canAppendPair) {
                chainLength++;
                lastChainEnd = currentPairEnd;
            }
        }

        return chainLength;
    }

    /**
     * ========================================================================
     * APPROACH 5: Coordinate-Bucketed Greedy (L5 Linear-Time Bonus)
     * ========================================================================
     * Idea: Because the problem constraints bound all coordinates to `[-1000, 1000]`,
     * there are only `V = 2001` possible end coordinates.
     * 
     * If two pairs share the EXACT same end coordinate `right`, we only care about
     * the one with the LARGEST start coordinate `left` (since a larger `left` is
     * easier to attach after an earlier pair, while both advance `lastChainEnd` to
     * the exact same `right`).
     * 
     * By recording `maxStartForEnd[right + 1000]` in a single pass and sweeping
     * `right` from `-1000` to `1000`, we completely eliminate comparison sorting!
     * 
     * TIME COMPLEXITY REASONING: O(N + V)
     * - Where `N` is the number of pairs and `V = 2001` is the coordinate range.
     * - Initializing the bucket array takes O(V) time.
     * - Populating buckets from `pairs` takes O(N) time.
     * - Sweeping across all `V` possible end coordinates takes O(V) time -> O(N + V).
     * 
     * SPACE COMPLEXITY REASONING: O(V)
     * - `maxStartForEnd` allocates a fixed-size integer array of length `2001` -> O(V)
     *   (effectively O(1) constant memory relative to `N`).
     */
    public int findLongestChainBucketedGreedy(int[][] pairs) {
        if (pairs == null || pairs.length == 0) {
            return 0;
        }

        final int OFFSET = 1000;
        final int RANGE_SIZE = 2001; // Covers [-1000, 1000] inclusive
        final int UNSET = Integer.MIN_VALUE;

        // maxStartForEnd[right + OFFSET] stores the largest `left` among all pairs
        // ending at `right`
        int[] maxStartForEnd = new int[RANGE_SIZE];
        Arrays.fill(maxStartForEnd, UNSET);

        for (int[] currentPair : pairs) {
            int pairStart = currentPair[0];
            int pairEnd = currentPair[1];
            int bucketIndex = pairEnd + OFFSET;

            if (pairStart > maxStartForEnd[bucketIndex]) {
                maxStartForEnd[bucketIndex] = pairStart;
            }
        }

        int chainLength = 0;
        int lastChainEnd = Integer.MIN_VALUE;

        // Sweep end coordinates in strictly increasing order from -1000 to 1000
        for (int bucketIndex = 0; bucketIndex < RANGE_SIZE; bucketIndex++) {
            int bestStartAtThisEnd = maxStartForEnd[bucketIndex];

            // Skip end coordinates that have no pairs ending on them
            if (bestStartAtThisEnd == UNSET) {
                continue;
            }

            if (bestStartAtThisEnd > lastChainEnd) {
                chainLength++;
                int actualEndCoordinate = bucketIndex - OFFSET;
                lastChainEnd = actualEndCoordinate;
            }
        }

        return chainLength;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new MaximumLengthOfPairChain();

        record TestCase(int[][] pairs, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[][]{{1, 2}, {2, 3}, {3, 4}}, 2),                  // Example 1: strict inequality blocks [2,3]
            new TestCase(new int[][]{{1, 2}, {7, 8}, {4, 5}}, 3),                  // Example 2: unsorted input
            new TestCase(new int[][]{{1, 100}, {2, 3}, {4, 5}}, 2),                // Breaks start-time sorting greedy
            new TestCase(new int[][]{{-10, -8}, {-6, -4}, {-5, 0}, {1, 2}}, 3),    // Negative coordinates
            new TestCase(new int[][]{{5, 10}}, 1)                                  // Single pair edge case
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Pairs    : " + Arrays.deepToString(tc.pairs));
            System.out.println("Expected : " + tc.expected);

            if (tc.pairs.length <= 15) {
                System.out.println("Recursive (Brute)  : " + solver.findLongestChainRecursive(tc.pairs));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 15)");
            }

            System.out.println("Memoization        : " + solver.findLongestChainMemo(tc.pairs));
            System.out.println("Tabulation (LIS)   : " + solver.findLongestChainTabulation(tc.pairs));
            System.out.println("Greedy (Sort End)  : " + solver.findLongestChainGreedy(tc.pairs));
            System.out.println("Bucketed O(N + V)  : " + solver.findLongestChainBucketedGreedy(tc.pairs));
            System.out.println();
        }
    }
}
















































import java.util.Arrays;
import java.util.Comparator;

class MaxLenOfPairChain {

    public int findLongestChain(int[][] pairs) {
        int n = pairs.length;
        Arrays.sort(pairs, (a, b) -> Integer.compare(a[1], b[1]));

        int len = 1;
        int lastEnd = pairs[0][1];
        for (int i = 1; i < n; i++) {
            if (lastEnd < pairs[i][0]) {
                len++;
                lastEnd = pairs[i][1];
            }
        }
        return len;
    }

    // Time: O(n log n) — due to sorting.
    // Space: O(1) — no extra memory used.
    public int findLongestChain2(int[][] pairs) {
        // Sort by end value (right side of the pair)
        Arrays.sort(pairs, Comparator.comparingInt(a -> a[1]));

        int currentEnd = Integer.MIN_VALUE;
        int chainLength = 0;

        for (int[] pair : pairs) {
            if (pair[0] > currentEnd) {
                chainLength++;
                currentEnd = pair[1];
            }
        }

        return chainLength;
    }

    // Time: O(n²) — due to recursion with memoization.
    // Space: O(n²) for memoization table + O(n) recursion stack.
    public int findLongestChain3(int[][] pairs) {
        // Sort pairs by starting value
        Arrays.sort(pairs, Comparator.comparingInt(a -> a[0]));

        int n = pairs.length;
        // memo[i] = longest chain starting from index i
        Integer[][] memo = new Integer[n][n + 1]; // prevIdx can be -1 to n-1

        return dfs(0, -1, pairs, memo);
    }

    private int dfs(int currIdx, int prevIdx, int[][] pairs, Integer[][] memo) {
        if (currIdx == pairs.length) {
            return 0;
        }

        if (memo[currIdx][prevIdx + 1] != null) {
            return memo[currIdx][prevIdx + 1];
        }

        // Option 1: Skip current pair
        int skip = dfs(currIdx + 1, prevIdx, pairs, memo);

        // Option 2: Take current pair if valid
        int take = 0;
        if (prevIdx == -1 || pairs[prevIdx][1] < pairs[currIdx][0]) {
            take = 1 + dfs(currIdx + 1, currIdx, pairs, memo);
        }

        memo[currIdx][prevIdx + 1] = Math.max(skip, take);
        return memo[currIdx][prevIdx + 1];
    }

}
