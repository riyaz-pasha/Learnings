import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Find the Longest Valid Obstacle Course at Each Position (LC 1964)
 * You want to build some obstacle courses. You are given a 0-indexed integer
 * array `obstacles` of length `n`, where `obstacles[i]` describes the height
 * of the ith obstacle.
 * 
 * For every index `i` between `0` and `n - 1` (inclusive), find the length of
 * the longest obstacle course in `obstacles` such that:
 *   1. You choose any number of obstacles between `0` and `i` inclusive.
 *   2. You MUST include the ith obstacle in the course (as the final element).
 *   3. You must put the chosen obstacles in the same relative order as they
 *      appear in `obstacles`.
 *   4. Every obstacle (except the first) is taller than OR the same height as
 *      the obstacle immediately before it (`prevHeight <= currHeight`).
 * 
 * Return an array `ans` of length `n`, where `ans[i]` is the length of the
 * longest valid obstacle course ending at index `i`.
 * 
 * Constraints:
 * n == obstacles.length
 * 1 <= n <= 10^5
 * 1 <= obstacles[i] <= 10^7
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this problem tests whether you can adapt standard
 * Longest Increasing Subsequence (LIS) Patience Sorting from **strictly
 * increasing** (`<`) to **non-decreasing** (`<=`), while recording the per-index
 * subsequence length at every position rather than only the global maximum.
 * 
 * Q: "How does this differ from standard Longest Increasing Subsequence (LC 300)?"
 * A: Two crucial differences:
 *      1. **Non-Decreasing Condition (`<=` instead of `<`)**: Equal heights
 *         can extend an existing obstacle course (e.g., `[2, 2]` has length 2).
 *         In Binary Search Patience Sorting, this means we must find the
 *         **Upper Bound** (first element strictly greater than `currentHeight`)
 *         instead of the Lower Bound (first element greater than or equal to).
 *      2. **Per-Position Output (`ans[i]` for every `i`)**: Unlike LC 300,
 *         which only asks for the overall length at the end of the array, here
 *         we must record the exact length ending at index `i` immediately upon
 *         placing `obstacles[i]` into the `tails` array (`insertionIndex + 1`).
 * 
 * Q: "Why is O(N^2) DP insufficient for the given constraints?"
 * A: Because `n <= 10^5`. An O(N^2) nested scan performs `~5 * 10^9` comparisons,
 *    which exceeds typical 1–2 second time limits. We must reduce the inner
 *    predecessor search from O(N) to O(log N) using Binary Search (or a
 *    Fenwick Tree / Segment Tree), achieving O(N log N) overall runtime.
 * 
 * Q: "Can `obstacles[i]` values be large (`10^7`), and how does that affect
 *     Fenwick Tree vs. Patience Sorting?"
 * A: Patience Sorting + Binary Search operates directly on `obstacles[i]`
 *    values without needing coordinate compression or value-range arrays,
 *    running in O(N log N) time and O(N) space with minimal constant overhead.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "For every index `i`, we want the length of the Longest Non-Decreasing
 * Subsequence (LNDS) ending specifically at `obstacles[i]`.
 * 
 * Maintain an auxiliary array `smallestEndingHeights` where:
 *   `smallestEndingHeights[lenIdx]` = the smallest possible ending height among
 *   all valid non-decreasing obstacle courses of length `lenIdx + 1` discovered
 *   within `obstacles[0 ... i - 1]`.
 * 
 * Invariant: `smallestEndingHeights[0 ... activeCount - 1]` is sorted in
 * non-decreasing order (`smallestEndingHeights[0] <= smallestEndingHeights[1] <= ...`).
 * 
 * When processing `currentHeight = obstacles[i]`:
 *   1. Use Binary Search (Upper Bound) to locate the smallest index
 *      `insertionIndex` in `[0, activeCount)` such that
 *      `smallestEndingHeights[insertionIndex] > currentHeight`.
 *      - All indices `0 .. insertionIndex - 1` have ending heights `<= currentHeight`,
 *        meaning `currentHeight` can legally extend a course of length `insertionIndex`
 *        into a course of length `insertionIndex + 1`.
 *   2. Place `currentHeight` at `smallestEndingHeights[insertionIndex]` (either
 *      extending `activeCount` by 1 if `insertionIndex == activeCount`, or
 *      lowering the tail height for length `insertionIndex + 1` so future
 *      obstacles have an easier threshold to clear).
 *   3. Record `longestCourseAt[i] = insertionIndex + 1`."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Patience Sorting + Upper Bound Binary Search)
 * ----------------------------------------------------------------------------
 * Example: obstacles = [3, 1, 5, 6, 4, 2]
 * 
 * i = 0, height = 3:
 *   - Upper bound of 3 in [] -> index 0
 *   - tails = [3] (activeCount = 1)
 *   - ans[0] = 0 + 1 = 1
 * 
 * i = 1, height = 1:
 *   - Upper bound of 1 in [3] -> index 0 (since 3 > 1)
 *   - Replace tails[0] with 1 -> tails = [1] (activeCount = 1)
 *   - ans[1] = 0 + 1 = 1
 * 
 * i = 2, height = 5:
 *   - Upper bound of 5 in [1] -> index 1 (all elements <= 5)
 *   - Append at index 1 -> tails = [1, 5] (activeCount = 2)
 *   - ans[2] = 1 + 1 = 2
 * 
 * i = 3, height = 6:
 *   - Upper bound of 6 in [1, 5] -> index 2
 *   - Append at index 2 -> tails = [1, 5, 6] (activeCount = 3)
 *   - ans[3] = 2 + 1 = 3
 * 
 * i = 4, height = 4:
 *   - Upper bound of 4 in [1, 5, 6] -> index 1 (since 5 > 4)
 *   - Replace tails[1] with 4 -> tails = [1, 4, 6] (activeCount = 3)
 *   - ans[4] = 1 + 1 = 2  (course [1, 4] has length 2)
 * 
 * i = 5, height = 2:
 *   - Upper bound of 2 in [1, 4, 6] -> index 1 (since 4 > 2)
 *   - Replace tails[1] with 2 -> tails = [1, 2, 6] (activeCount = 3)
 *   - ans[5] = 1 + 1 = 2  (course [1, 2] has length 2)
 * 
 * Final Answer: [1, 1, 2, 3, 2, 2].
 */
public class LongestValidObstacleCourse {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: For each target ending position `endIndex` from `0` to `n - 1`,
     * recursively compute the longest non-decreasing subsequence ending
     * specifically at `endIndex` by branching to every earlier index `prevIndex < endIndex`
     * whose height satisfies `obstacles[prevIndex] <= obstacles[endIndex]`.
     * 
     * TIME COMPLEXITY REASONING: O(2^N)
     * - Let `N = obstacles.length`.
     * - For a target index `i`, in the worst case (a non-decreasing array like
     *   `[1, 2, 3, ..., N]`), `solveEndingAtRecursive(i)` calls
     *   `solveEndingAtRecursive(j)` for every `0 <= j < i`.
     * - That follows the recurrence `T(i) = 1 + sum_{j=0..i-1} T(j) = 2^i`, so
     *   computing all indices up to `N - 1` executes sum_{i=0..N-1} 2^i = O(2^N)
     *   total recursive calls, with O(1) work per branch.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - Aside from the required `resultLengths[N]` output array, no auxiliary
     *   heap cache structures are allocated.
     * - Each recursive call strictly decrements `currentIndex` by at least 1,
     *   bounding the recursion call stack depth to at most `N` frames -> O(N)
     *   auxiliary stack space.
     */
    public int[] longestObstacleCourseAtEachPositionRecursive(int[] obstacles) {
        if (obstacles == null || obstacles.length == 0) {
            return new int[0];
        }

        int totalObstacles = obstacles.length;
        int[] resultLengths = new int[totalObstacles];

        // Compute the longest valid obstacle course ending at each position independently
        for (int targetIndex = 0; targetIndex < totalObstacles; targetIndex++) {
            resultLengths[targetIndex] = solveEndingAtRecursive(obstacles, targetIndex);
        }

        return resultLengths;
    }

    /**
     * Recursive helper returning the length of the longest non-decreasing
     * obstacle course ending specifically at `obstacles[currentIndex]`.
     */
    private int solveEndingAtRecursive(int[] obstacles, int currentIndex) {
        // Base length is 1 because `obstacles[currentIndex]` alone forms a valid 1-element course
        int bestLengthEndingHere = 1;
        int currentHeight = obstacles[currentIndex];

        // Inspect all earlier obstacles `prevIndex < currentIndex`
        for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
            int previousHeight = obstacles[prevIndex];

            // Verify the non-decreasing height requirement (`prevHeight <= currHeight`)
            boolean canExtendFromPrevious = (previousHeight <= currentHeight);

            if (canExtendFromPrevious) {
                int prefixCourseLength = solveEndingAtRecursive(obstacles, prevIndex);
                int candidateLength = prefixCourseLength + 1;

                if (candidateLength > bestLengthEndingHere) {
                    bestLengthEndingHere = candidateLength;
                }
            }
        }

        return bestLengthEndingHere;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Notice that `solveEndingAtRecursive(k)` is called repeatedly across
     * multiple larger target indices. By caching the result for each `currentIndex`
     * in `memoTable[currentIndex]`, every position's optimal course length is
     * computed at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - There are `N` unique states (`currentIndex` from `0` to `N - 1`).
     * - Once computed, subsequent queries for `currentIndex` return from
     *   `memoTable` in O(1) time.
     * - Computing state `i` iterates over `i` earlier indices (`prevIndex` from
     *   `0` to `i - 1`), performing O(1) work per index -> sum_{i=0..N-1} i = O(N^2).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `memoTable` allocates a 1D primitive `int[]` array of size `N` -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack space.
     */
    public int[] longestObstacleCourseAtEachPositionMemo(int[] obstacles) {
        if (obstacles == null || obstacles.length == 0) {
            return new int[0];
        }

        int totalObstacles = obstacles.length;

        // memoTable[i] caches the longest valid course length ending at index `i`
        int[] memoTable = new int[totalObstacles];
        Arrays.fill(memoTable, -1);

        int[] resultLengths = new int[totalObstacles];

        for (int targetIndex = 0; targetIndex < totalObstacles; targetIndex++) {
            resultLengths[targetIndex] = solveEndingAtMemo(obstacles, targetIndex, memoTable);
        }

        return resultLengths;
    }

    /**
     * Top-down memoized helper returning the longest valid obstacle course
     * ending at `currentIndex`.
     */
    private int solveEndingAtMemo(int[] obstacles, int currentIndex, int[] memoTable) {
        // Cache Hit: Return the already-computed course length in O(1) time
        if (memoTable[currentIndex] != -1) {
            return memoTable[currentIndex];
        }

        int bestLengthEndingHere = 1;
        int currentHeight = obstacles[currentIndex];

        for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
            int previousHeight = obstacles[prevIndex];
            boolean canExtendFromPrevious = (previousHeight <= currentHeight);

            if (canExtendFromPrevious) {
                int prefixCourseLength = solveEndingAtMemo(obstacles, prevIndex, memoTable);
                int candidateLength = prefixCourseLength + 1;

                if (candidateLength > bestLengthEndingHere) {
                    bestLengthEndingHere = candidateLength;
                }
            }
        }

        // Save the finalized result in `memoTable` before returning
        memoTable[currentIndex] = bestLengthEndingHere;
        return bestLengthEndingHere;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (1D Tabulation)
     * ========================================================================
     * Idea: Build the `longestCourseAt[i]` array iteratively from left to right
     * (`i = 0` to `n - 1`), eliminating recursion stack overhead.
     * 
     * TIME COMPLEXITY REASONING: O(N^2)
     * - Initializing `longestCourseAt` takes O(N) time.
     * - The nested loops execute `N * (N - 1) / 2` iterations (`currentIndex`
     *   from `1` to `N - 1`, `prevIndex` from `0` to `currentIndex - 1`),
     *   performing O(1) comparisons and assignments per pair -> O(N^2) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(1) Auxiliary Space (excluding output array)
     * - We compute results directly inside the returned `longestCourseAt[N]`
     *   array using only scalar loop variables -> O(1) extra space.
     */
    public int[] longestObstacleCourseAtEachPositionTabulation(int[] obstacles) {
        if (obstacles == null || obstacles.length == 0) {
            return new int[0];
        }

        int totalObstacles = obstacles.length;

        // longestCourseAt[i] = max length of a non-decreasing course ending at index `i`
        int[] longestCourseAt = new int[totalObstacles];

        // Every single obstacle forms a valid course of length 1 by itself
        Arrays.fill(longestCourseAt, 1);

        for (int currentIndex = 1; currentIndex < totalObstacles; currentIndex++) {
            int currentHeight = obstacles[currentIndex];

            for (int prevIndex = 0; prevIndex < currentIndex; prevIndex++) {
                int previousHeight = obstacles[prevIndex];

                // Check whether `obstacles[currentIndex]` can follow `obstacles[prevIndex]`
                boolean isNonDecreasing = (previousHeight <= currentHeight);

                if (isNonDecreasing) {
                    int candidateLength = longestCourseAt[prevIndex] + 1;
                    if (candidateLength > longestCourseAt[currentIndex]) {
                        longestCourseAt[currentIndex] = candidateLength;
                    }
                }
            }
        }

        return longestCourseAt;
    }

    /**
     * ========================================================================
     * APPROACH 4: Patience Sorting + Upper Bound Binary Search (L4/L5 Optimal)
     * ========================================================================
     * Idea: Maintain `smallestEndingHeights[0 ... activeTailCount - 1]`, where
     * `smallestEndingHeights[k]` stores the minimum ending height among all
     * valid non-decreasing obstacle courses of length `k + 1` seen so far.
     * 
     * Because `smallestEndingHeights` is maintained in sorted non-decreasing
     * order, for each `currentHeight = obstacles[i]`:
     *   1. Binary search for the **Upper Bound** (`insertionIndex`): the first
     *      position in `[0, activeTailCount)` whose value is strictly greater
     *      than `currentHeight` (`smallestEndingHeights[pos] > currentHeight`).
     *   2. Write `smallestEndingHeights[insertionIndex] = currentHeight`. If
     *      `insertionIndex == activeTailCount`, increment `activeTailCount`.
     *   3. The longest valid course ending at `i` has length `insertionIndex + 1`!
     * 
     * TIME COMPLEXITY REASONING: O(N log N)
     * - The outer loop processes each of the `N` obstacles once.
     * - For each obstacle, `findUpperBoundIndex` executes binary search over
     *   at most `activeTailCount <= N` elements, taking O(log N) iterations
     *   and O(1) work per iteration -> O(N log N) total time (handles N = 10^5
     *   in ~15 milliseconds).
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `smallestEndingHeights` allocates a 1D primitive `int[]` array of size
     *   `N` (~400 KB for N = 10^5) -> O(N) auxiliary heap space.
     */
    public int[] longestObstacleCourseAtEachPositionBinarySearch(int[] obstacles) {
        if (obstacles == null || obstacles.length == 0) {
            return new int[0];
        }

        int totalObstacles = obstacles.length;
        int[] longestCourseAt = new int[totalObstacles];

        // smallestEndingHeights[lenIdx] stores the smallest tail height among all
        // valid non-decreasing courses of length `lenIdx + 1` found so far.
        int[] smallestEndingHeights = new int[totalObstacles];
        int activeTailCount = 0;

        for (int index = 0; index < totalObstacles; index++) {
            int currentHeight = obstacles[index];

            // Locate the first index where `smallestEndingHeights[pos] > currentHeight`.
            // Every element before `insertionIndex` is `<= currentHeight`, so `currentHeight`
            // can legally extend a course of length `insertionIndex` to `insertionIndex + 1`.
            int insertionIndex = findUpperBoundIndex(
                smallestEndingHeights,
                activeTailCount,
                currentHeight
            );

            // Place `currentHeight` at `insertionIndex` (either extending the active tails
            // or tightening an existing tail height for future obstacles)
            smallestEndingHeights[insertionIndex] = currentHeight;

            if (insertionIndex == activeTailCount) {
                activeTailCount++;
            }

            // Since `insertionIndex` is 0-based, the course length ending at `index` is `insertionIndex + 1`
            longestCourseAt[index] = insertionIndex + 1;
        }

        return longestCourseAt;
    }

    /**
     * Binary search helper returning the **Upper Bound** index in
     * `sortedArray[0 ... searchLength - 1]`: the smallest index `pos` such that
     * `sortedArray[pos] > targetValue` (or `searchLength` if all elements are
     * `<= targetValue`).
     */
    private int findUpperBoundIndex(int[] sortedArray, int searchLength, int targetValue) {
        int low = 0;
        int high = searchLength;

        while (low < high) {
            int mid = low + ((high - low) >>> 1);
            int midValue = sortedArray[mid];

            if (midValue <= targetValue) {
                // Equal heights are valid in a non-decreasing course, so keep searching right
                low = mid + 1;
            } else {
                // `midValue > targetValue`: `mid` is a candidate upper bound; search left half
                high = mid;
            }
        }

        return low;
    }

    /**
     * ========================================================================
     * APPROACH 5: Coordinate Compression + Fenwick Tree (L5 Alternative O(N log N))
     * ========================================================================
     * Idea: Another classic L5 technique for 1D subsequence DP is modeling
     * "best course length among all previous obstacles with height `<= currentHeight`"
     * as a **Prefix Range Maximum Query**!
     * 
     * Because `1 <= obstacles[i] <= 10^7`, we first **coordinate-compress** the
     * unique heights in `obstacles` into dense 1-based ranks `1 .. M` (`M <= N`).
     * Then, as we scan `obstacles` left-to-right:
     *   1. Query the Fenwick Tree over prefix `[1 ... rank]` for the maximum
     *      course length achieved by any height `<= currentHeight`.
     *   2. Set `courseLength = maxPrefixLength + 1`.
     *   3. Update the Fenwick Tree at `rank` with `courseLength`.
     * 
     * (Note: Prefix Maximum works cleanly in a Fenwick Tree because updates
     * are monotonic—`courseLength` values are positive and we only ever take
     * `Math.max` over prefixes `[1 ... rank]`.)
     * 
     * TIME COMPLEXITY REASONING: O(N log N)
     * - Coordinate compression (deduplicating, sorting, and binary searching
     *   ranks) takes O(N log N) time.
     * - For each of the `N` obstacles, we execute one Fenwick prefix max query
     *   and one Fenwick point update, each traversing O(log M) = O(log N) nodes
     *   -> O(N log N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `sortedUniqueHeights` takes O(N) space.
     * - `fenwickMaxTree` allocates a 1D primitive `int[]` array of size `M + 1 <= N + 1`
     *   -> O(N) auxiliary heap space.
     */
    public int[] longestObstacleCourseAtEachPositionFenwickTree(int[] obstacles) {
        if (obstacles == null || obstacles.length == 0) {
            return new int[0];
        }

        int totalObstacles = obstacles.length;
        int[] longestCourseAt = new int[totalObstacles];

        // Step 1: Coordinate compression — map heights in [1, 10^7] to 1-based ranks `1 .. uniqueCount`
        int[] sortedUniqueHeights = Arrays.stream(obstacles).distinct().sorted().toArray();
        int uniqueCount = sortedUniqueHeights.length;

        // 1-indexed Fenwick Tree storing prefix maximum course lengths
        int[] fenwickMaxTree = new int[uniqueCount + 1];

        for (int index = 0; index < totalObstacles; index++) {
            int currentHeight = obstacles[index];

            // Find 1-based rank of `currentHeight` via binary search
            int zeroBasedRank = Arrays.binarySearch(sortedUniqueHeights, currentHeight);
            int rank = zeroBasedRank + 1;

            // Query max course length among all previously seen obstacles with rank <= `rank`
            int bestPreviousLength = queryFenwickPrefixMax(fenwickMaxTree, rank);
            int currentCourseLength = bestPreviousLength + 1;

            longestCourseAt[index] = currentCourseLength;

            // Propagate `currentCourseLength` up the Fenwick Tree at `rank`
            updateFenwickPrefixMax(fenwickMaxTree, rank, currentCourseLength);
        }

        return longestCourseAt;
    }

    /**
     * Queries the Fenwick Tree for the maximum value across ranks `[1 ... maxRank]`.
     */
    private int queryFenwickPrefixMax(int[] fenwickMaxTree, int maxRank) {
        int maxLength = 0;

        for (int index = maxRank; index > 0; index -= (index & -index)) {
            if (fenwickMaxTree[index] > maxLength) {
                maxLength = fenwickMaxTree[index];
            }
        }

        return maxLength;
    }

    /**
     * Updates the Fenwick Tree at `rank` (and all covering parent nodes) with `newValue`.
     */
    private void updateFenwickPrefixMax(int[] fenwickMaxTree, int rank, int newValue) {
        for (int index = rank; index < fenwickMaxTree.length; index += (index & -index)) {
            if (newValue > fenwickMaxTree[index]) {
                fenwickMaxTree[index] = newValue;
            }
        }
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new LongestValidObstacleCourse();

        record TestCase(int[] obstacles, int[] expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[]{1, 2, 3, 2}, new int[]{1, 2, 3, 3}),               // Example 1
            new TestCase(new int[]{2, 2, 1}, new int[]{1, 2, 1}),                     // Example 2: equal heights allowed
            new TestCase(new int[]{3, 1, 5, 6, 4, 2}, new int[]{1, 1, 2, 3, 2, 2}),   // Example 3
            new TestCase(new int[]{5, 5, 5, 5}, new int[]{1, 2, 3, 4}),               // All identical elements
            new TestCase(new int[]{5, 4, 3, 2, 1}, new int[]{1, 1, 1, 1, 1}),         // Strictly decreasing heights
            new TestCase(new int[]{10000000}, new int[]{1})                           // Single max-height obstacle
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Obstacles : " + Arrays.toString(tc.obstacles));
            System.out.println("Expected  : " + Arrays.toString(tc.expected));

            // Guard plain O(2^N) recursion against exponential blowup on larger inputs
            if (tc.obstacles.length <= 15) {
                System.out.println("Recursive (Brute)  : " + Arrays.toString(
                    solver.longestObstacleCourseAtEachPositionRecursive(tc.obstacles)));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 15)");
            }

            System.out.println("Memoization        : " + Arrays.toString(
                solver.longestObstacleCourseAtEachPositionMemo(tc.obstacles)));
            System.out.println("Tabulation 1D      : " + Arrays.toString(
                solver.longestObstacleCourseAtEachPositionTabulation(tc.obstacles)));
            System.out.println("Binary Search Optimal: " + Arrays.toString(
                solver.longestObstacleCourseAtEachPositionBinarySearch(tc.obstacles)));
            System.out.println("Fenwick Tree O(NlgN) : " + Arrays.toString(
                solver.longestObstacleCourseAtEachPositionFenwickTree(tc.obstacles)));
            System.out.println();
        }
    }
}









































import java.util.Arrays;

public class FindLongestValidObstacleCourseAtEachPosition {

    /*
     * LeetCode 1964
     *
     * Find the Longest Valid Obstacle Course at Each Position
     *
     * The subsequence must be NON-DECREASING:
     *
     *     previousObstacle <= currentObstacle
     *
     * We need the longest valid subsequence ending at EVERY index.
     *
     * Approaches:
     *
     * 1. Pure recursion
     * 2. Top-down memoization
     * 3. Bottom-up O(n^2) DP
     * 4. O(n log n) DP + Binary Search
     *
     * Recommended:
     *
     *     O(n log n) DP + Upper Bound Binary Search
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================
    //
    // This approach computes the longest valid subsequence
    // ending at a particular target index.
    //
    // We must include obstacles[targetIndex].
    //
    // We recursively consider every earlier index that can
    // precede the target obstacle.
    //
    // Time Complexity:  Exponential in the worst case
    // Space Complexity: O(n) recursion stack
    //
    // This approach is useful for understanding the recurrence,
    // but is not suitable for the actual constraints.

    public static int[] longestObstacleCourseAtEachPositionRecursion(
            int[] obstacles) {

        int arrayLength = obstacles.length;

        int[] answer = new int[arrayLength];

        for (int targetIndex = 0;
             targetIndex < arrayLength;
             targetIndex++) {

            answer[targetIndex] = solveRecursion(
                    obstacles,
                    targetIndex
            );
        }

        return answer;
    }

    private static int solveRecursion(
            int[] obstacles,
            int targetIndex) {

        // Every valid course must include the target obstacle.
        //
        // The obstacle by itself forms a course of length 1.
        int longestCourseEndingAtTarget = 1;

        // Try every earlier obstacle as a possible predecessor.
        for (int previousIndex = 0;
             previousIndex < targetIndex;
             previousIndex++) {

            // Non-decreasing condition:
            //
            // previous obstacle <= target obstacle
            if (obstacles[previousIndex] <= obstacles[targetIndex]) {

                int courseEndingAtPrevious =
                        solveRecursion(
                                obstacles,
                                previousIndex
                        );

                longestCourseEndingAtTarget = Math.max(
                        longestCourseEndingAtTarget,
                        courseEndingAtPrevious + 1
                );
            }
        }

        return longestCourseEndingAtTarget;
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n) memo + O(n) recursion stack
    //
    // STATE:
    //
    // memo[i] = longest non-decreasing subsequence
    //           ending at index i.
    //
    // Each index has only one answer.
    //
    // The recursive method scans earlier indices to find
    // the best valid predecessor.
    //
    // Memoization prevents recalculating the same ending-index
    // state repeatedly.

    public static int[] longestObstacleCourseAtEachPositionMemoization(
            int[] obstacles) {

        int arrayLength = obstacles.length;

        int[] memo = new int[arrayLength];

        Arrays.fill(memo, -1);

        int[] answer = new int[arrayLength];

        for (int targetIndex = 0;
             targetIndex < arrayLength;
             targetIndex++) {

            answer[targetIndex] = solveMemoization(
                    obstacles,
                    targetIndex,
                    memo
            );
        }

        return answer;
    }

    private static int solveMemoization(
            int[] obstacles,
            int targetIndex,
            int[] memo) {

        // Return the cached result if already computed.
        if (memo[targetIndex] != -1) {
            return memo[targetIndex];
        }

        // Target obstacle by itself forms a course of length 1.
        int longestCourseEndingAtTarget = 1;

        for (int previousIndex = 0;
             previousIndex < targetIndex;
             previousIndex++) {

            // Earlier obstacle can precede the target
            // if it is smaller or equal.
            if (obstacles[previousIndex] <= obstacles[targetIndex]) {

                int courseEndingAtPrevious =
                        solveMemoization(
                                obstacles,
                                previousIndex,
                                memo
                        );

                longestCourseEndingAtTarget = Math.max(
                        longestCourseEndingAtTarget,
                        courseEndingAtPrevious + 1
                );
            }
        }

        memo[targetIndex] = longestCourseEndingAtTarget;

        return longestCourseEndingAtTarget;
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP O(n^2) DP
    // ============================================================
    //
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n)
    //
    // STATE:
    //
    // dp[i] = length of the longest non-decreasing
    //         subsequence ending exactly at index i.
    //
    // BASE CASE:
    //
    // dp[i] = 1
    //
    // Because the obstacle at i can always form a course alone.
    //
    // TRANSITION:
    //
    // For every earlier index j:
    //
    // If obstacles[j] <= obstacles[i]:
    //
    // dp[i] = max(dp[i], dp[j] + 1)
    //
    // We process left to right because dp[i] depends
    // only on earlier states dp[j].

    public static int[] longestObstacleCourseAtEachPositionTabulation(
            int[] obstacles) {

        int arrayLength = obstacles.length;

        int[] dp = new int[arrayLength];

        int[] answer = new int[arrayLength];

        for (int currentIndex = 0;
             currentIndex < arrayLength;
             currentIndex++) {

            // The current obstacle alone forms a valid course.
            dp[currentIndex] = 1;

            // Try every earlier obstacle as a predecessor.
            for (int previousIndex = 0;
                 previousIndex < currentIndex;
                 previousIndex++) {

                // Non-decreasing subsequence condition.
                if (obstacles[previousIndex] <= obstacles[currentIndex]) {

                    dp[currentIndex] = Math.max(
                            dp[currentIndex],
                            dp[previousIndex] + 1
                    );
                }
            }

            // We need the answer ending at this exact index,
            // not just the global LIS length.
            answer[currentIndex] = dp[currentIndex];
        }

        return answer;
    }


    // ============================================================
    // APPROACH 4: OPTIMAL O(n log n) DP + BINARY SEARCH
    // ============================================================
    //
    // Time Complexity:  O(n log n)
    // Space Complexity: O(n)
    //
    // tails[length - 1] stores:
    //
    // The SMALLEST possible ending obstacle value among
    // non-decreasing subsequences of the given length.
    //
    // IMPORTANT:
    //
    // tails is NOT necessarily an actual subsequence of obstacles.
    //
    // It is a compact DP structure that maintains the best
    // possible ending values for each achievable length.
    //
    // For each current obstacle:
    //
    // 1. Find the first tails element STRICTLY GREATER
    //    than the current obstacle.
    //
    // 2. Replace that element with current obstacle.
    //
    // 3. If no greater element exists, append current obstacle.
    //
    // 4. The resulting position + 1 is the longest
    //    non-decreasing subsequence ending at this index.
    //
    // WHY STRICTLY GREATER?
    //
    // Because equal obstacles are allowed.
    //
    // Example:
    //
    // obstacles = [2, 2, 2]
    //
    // Correct answer = [1, 2, 3]
    //
    // We must allow every 2 to extend the existing sequence.
    //
    // Therefore we use UPPER BOUND:
    //
    // Find the first element > currentObstacle.
    //
    // For strictly increasing LIS, we would instead use
    // LOWER BOUND:
    //
    // Find the first element >= currentObstacle.

    public static int[] longestObstacleCourseAtEachPosition(
            int[] obstacles) {

        int arrayLength = obstacles.length;

        int[] answer = new int[arrayLength];

        // tails[length - 1] is the smallest ending obstacle
        // value possible for a non-decreasing course
        // having the corresponding length.
        int[] tails = new int[arrayLength];

        // Number of valid subsequence lengths currently tracked.
        int longestCourseLength = 0;

        for (int currentIndex = 0;
             currentIndex < arrayLength;
             currentIndex++) {

            int currentObstacle = obstacles[currentIndex];

            // Find the first tails element strictly greater
            // than the current obstacle.
            //
            // If it exists, replacing it improves the ending
            // value of a course of that length.
            //
            // If it does not exist, currentObstacle can extend
            // the longest existing course by one.

            int insertionPosition = upperBound(
                    tails,
                    longestCourseLength,
                    currentObstacle
            );

            // Store the current obstacle at the discovered position.
            tails[insertionPosition] = currentObstacle;

            // If insertionPosition == longestCourseLength,
            // we have extended the longest achievable course.
            //
            // Example:
            //
            // tails = [1, 3, 5]
            // currentObstacle = 6
            //
            // upperBound returns 3.
            //
            // tails becomes [1, 3, 5, 6]
            // longestCourseLength becomes 4.

            if (insertionPosition == longestCourseLength) {
                longestCourseLength++;
            }

            // The course ending at currentIndex has length
            // insertionPosition + 1.
            //
            // This is the required answer at every position.
            answer[currentIndex] = insertionPosition + 1;
        }

        return answer;
    }


    // ============================================================
    // UPPER BOUND BINARY SEARCH
    // ============================================================
    //
    // Returns the first index in tails[0 ... size - 1]
    // whose value is STRICTLY GREATER than target.
    //
    // If no such value exists, returns size.
    //
    // The tails array is maintained in non-decreasing order.
    //
    // Example:
    //
    // tails  = [1, 3, 5, 5, 8]
    // target = 5
    //
    // Returns index 4, because tails[4] = 8 is the
    // first element strictly greater than 5.
    //
    // We do NOT return index 2 or 3 because those values
    // are equal to target, and equal values are allowed
    // to extend a non-decreasing subsequence.

    private static int upperBound(
            int[] tails,
            int size,
            int target) {

        int leftBoundary = 0;

        int rightBoundary = size;

        // Search within the half-open interval:
        //
        // [leftBoundary, rightBoundary)
        //
        // The interval includes leftBoundary but excludes
        // rightBoundary.

        while (leftBoundary < rightBoundary) {

            int middleIndex =
                    leftBoundary
                    + (rightBoundary - leftBoundary) / 2;

            if (tails[middleIndex] <= target) {

                // tails[middleIndex] can be part of a
                // non-decreasing subsequence ending at target.
                //
                // We need the FIRST element strictly greater,
                // so continue searching to the right.
                leftBoundary = middleIndex + 1;

            } else {

                // tails[middleIndex] is strictly greater
                // than target.
                //
                // This could be our answer, but an earlier
                // greater element might exist.
                rightBoundary = middleIndex;
            }
        }

        // leftBoundary is the first index whose value > target.
        //
        // If every element <= target, leftBoundary == size.
        return leftBoundary;
    }


    // ============================================================
    // MAIN METHOD FOR LOCAL TESTING
    // ============================================================

    public static void main(String[] args) {

        int[] firstExample = {1, 2, 3, 2};

        System.out.println(
                Arrays.toString(
                        longestObstacleCourseAtEachPosition(firstExample)
                )
        ); // [1, 2, 3, 3]


        int[] secondExample = {2, 2, 1};

        System.out.println(
                Arrays.toString(
                        longestObstacleCourseAtEachPosition(secondExample)
                )
        ); // [1, 2, 1]


        int[] thirdExample = {3, 1, 5, 6, 4, 2};

        System.out.println(
                Arrays.toString(
                        longestObstacleCourseAtEachPosition(thirdExample)
                )
        ); // [1, 1, 2, 3, 2, 2]


        int[] fourthExample = {2, 2, 2};

        System.out.println(
                Arrays.toString(
                        longestObstacleCourseAtEachPosition(fourthExample)
                )
        ); // [1, 2, 3]
    }
}




















































import java.util.Arrays;

class FindLongestValidObstacleCourse {

    // O(n log n)
    public int[] longestObstacleCourseAtEachPosition(int[] obstacles) {
        int n = obstacles.length;
        int[] result = new int[n];
        int[] lis = new int[n];
        int len = 0;

        for (int i = 0; i < n; i++) {
            int idx = binarySearch(lis, 0, len, obstacles[i]);
            lis[idx] = obstacles[i];
            if (idx == len) {
                len++;
            }
            result[i] = idx + 1;
        }
        return result;
    }

    // Binary search to find first position in lis where value > target
    private int binarySearch(int[] arr, int left, int right, int target) {
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] <= target) { // allow equal values for non-decreasing sequence
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        return left;
    }

    public int[] longestObstacleCourseAtEachPosition2(int[] obstacles) {
        int n = obstacles.length;
        int[] result = new int[n];
        int[] lis = new int[n]; // Stores the smallest tail of all non-decreasing subsequences
        int len = 0;

        for (int i = 0; i < n; i++) {
            int obstacle = obstacles[i];
            // Find the index where the current obstacle can be inserted
            // to maintain a non-decreasing order. binarySearch returns
            // -(insertion point) - 1 if the element is not found.
            int idx = Arrays.binarySearch(lis, 0, len, obstacle);

            if (idx < 0) {
                // Element not found, get the insertion point
                idx = -(idx + 1);
            }

            // Place the current obstacle at the found index
            lis[idx] = obstacle;

            // If the insertion point is at the end of the current LIS,
            // it means we've extended the longest non-decreasing subsequence.
            if (idx == len) {
                len++;
            }

            // The length of the longest non-decreasing subsequence ending at
            // the current position is the insertion index + 1.
            result[i] = idx + 1;
        }

        return result;
    }

    // Time complexity: O(n²).
    // Space complexity: O(n).
    public int[] longestObstacleCourseAtEachPosition3(int[] obstacles) {
        int n = obstacles.length;
        int[] ans = new int[n];

        // For each position i, find the longest non-decreasing subsequence ending at i
        for (int i = 0; i < n; i++) {
            ans[i] = 1; // At minimum, the course at i includes the obstacle i itself
            for (int j = 0; j < i; j++) {
                if (obstacles[j] <= obstacles[i]) {
                    // If obstacles[j] is less than or equal, we can extend subsequence ending at j
                    ans[i] = Math.max(ans[i], ans[j] + 1);
                }
            }
        }

        return ans;
    }

}
