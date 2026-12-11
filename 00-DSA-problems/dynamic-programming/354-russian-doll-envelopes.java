import java.util.Arrays;
import java.util.Comparator;

/**
 * LeetCode 354 - Russian Doll Envelopes
 *
 * Given envelopes[i] = [width, height],
 * find the maximum number of envelopes that can be nested.
 *
 * An envelope can fit inside another envelope if:
 *
 * outer.width  > inner.width
 * outer.height > inner.height
 *
 * Rotation is not allowed.
 *
 * Example:
 *
 * envelopes = [[5,4], [6,4], [6,7], [2,3]]
 *
 * Valid nesting:
 *
 * [2,3] -> [5,4] -> [6,7]
 *
 * Answer = 3
 *
 * ============================================================
 * APPROACHES
 * ============================================================
 *
 * 1. Pure Recursion
 * 2. Top-Down DP (Memoization)
 * 3. Bottom-Up DP (O(n^2))
 * 4. LIS with Binary Search (O(n log n))
 * 5. LIS with Binary Search + Subsequence Reconstruction
 *
 * IMPORTANT:
 *
 * Approaches 1, 2, and 3 are useful for understanding DP,
 * but they are not practical for n = 100,000.
 *
 * Approach 4 is the recommended interview solution.
 *
 * ============================================================
 * CORE PROBLEM TRANSFORMATION
 * ============================================================
 *
 * Originally, every envelope has TWO dimensions:
 *
 * width and height.
 *
 * We need:
 *
 * width strictly increasing
 * AND
 * height strictly increasing
 *
 * This looks like a 2D Longest Increasing Subsequence problem.
 *
 * We can simplify it by sorting envelopes by width.
 *
 * After sorting by width ascending:
 *
 * If we select envelopes with strictly increasing heights,
 * their widths will also increase, provided we handle
 * equal widths correctly.
 *
 * Therefore, the problem becomes:
 *
 * Find the Longest Strictly Increasing Subsequence
 * of envelope heights.
 *
 * ============================================================
 * CRITICAL SORTING RULE
 * ============================================================
 *
 * Sort by:
 *
 * 1. Width ASCENDING
 * 2. Height DESCENDING when widths are equal
 *
 * Comparator:
 *
 * width ascending:
 *     Integer.compare(a[0], b[0])
 *
 * height descending:
 *     Integer.compare(b[1], a[1])
 *
 * WHY HEIGHT DESCENDING FOR EQUAL WIDTHS?
 *
 * Consider:
 *
 * [2,3]
 * [2,4]
 * [2,5]
 *
 * These envelopes have equal widths.
 *
 * None can fit inside another because width must be strictly
 * greater as well.
 *
 * If we sorted heights ascending:
 *
 * 3, 4, 5
 *
 * LIS would incorrectly choose all three.
 *
 * But if we sort heights descending:
 *
 * 5, 4, 3
 *
 * A strictly increasing LIS can choose at most one.
 *
 * This correctly prevents equal-width envelopes
 * from being included together.
 *
 * ============================================================
 * APPROACH 1: PURE RECURSION
 * ============================================================
 *
 * State:
 *
 * solve(currentIndex, previousIndex)
 *
 * currentIndex:
 * The envelope currently being considered.
 *
 * previousIndex:
 * The last envelope selected in the nesting sequence.
 *
 * We have two choices:
 *
 * OPTION 1: SKIP CURRENT ENVELOPE
 *
 * solve(currentIndex + 1, previousIndex)
 *
 * OPTION 2: TAKE CURRENT ENVELOPE
 *
 * Only if it can fit inside the previous selected envelope:
 *
 * solve(currentIndex + 1, currentIndex) + 1
 *
 * Since the envelopes are sorted by width ascending,
 * the remaining condition is:
 *
 * envelopes[currentIndex][1] >
 * envelopes[previousIndex][1]
 *
 * Width is already handled by sorting,
 * with equal-width envelopes ordered descending by height.
 *
 * Base Case:
 *
 * currentIndex == n
 *
 * No envelopes remain.
 *
 * Return 0.
 *
 * Time Complexity:
 *
 * O(2^n) upper bound.
 *
 * Space Complexity:
 *
 * O(n) recursion stack.
 */

public class Solution {

    // ========================================================
    // COMMON SORTING METHOD
    // ========================================================

    /**
     * Sort widths ascending.
     * For equal widths, sort heights descending.
     *
     * We create a copy so that the original input
     * is not modified by these methods.
     */
    private int[][] sortEnvelopes(int[][] envelopes) {

        int[][] sorted = new int[envelopes.length][2];

        for (int i = 0; i < envelopes.length; i++) {
            sorted[i] = envelopes[i].clone();
        }

        Arrays.sort(
                sorted,
                (a, b) -> {

                    // Primary ordering:
                    // Width ascending.
                    int widthComparison =
                            Integer.compare(a[0], b[0]);

                    if (widthComparison != 0) {
                        return widthComparison;
                    }

                    // Secondary ordering:
                    // Height descending for equal widths.
                    return Integer.compare(b[1], a[1]);
                }
        );

        return sorted;
    }


    // ========================================================
    // APPROACH 1: PURE RECURSION
    // ========================================================

    public int maxEnvelopesRecursive(int[][] envelopes) {

        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        int[][] sorted = sortEnvelopes(envelopes);

        return solveRecursive(sorted, 0, -1);
    }

    private int solveRecursive(
            int[][] envelopes,
            int currentIndex,
            int previousIndex) {

        int n = envelopes.length;

        // No envelopes remain.
        if (currentIndex == n) {
            return 0;
        }

        // ----------------------------------------------------
        // OPTION 1: SKIP CURRENT ENVELOPE
        // ----------------------------------------------------

        int skip =
                solveRecursive(
                        envelopes,
                        currentIndex + 1,
                        previousIndex
                );

        // ----------------------------------------------------
        // OPTION 2: TAKE CURRENT ENVELOPE
        // ----------------------------------------------------

        int take = 0;

        // If previousIndex == -1,
        // we have not selected any envelope yet.
        //
        // Therefore, the current envelope can be selected
        // as the first envelope.
        if (previousIndex == -1
                || envelopes[currentIndex][1]
                > envelopes[previousIndex][1]) {

            take =
                    1 + solveRecursive(
                            envelopes,
                            currentIndex + 1,
                            currentIndex
                    );
        }

        return Math.max(skip, take);
    }


    // ========================================================
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // ========================================================

    /**
     * The recursive solution repeatedly computes
     * the same states.
     *
     * State:
     *
     * solve(currentIndex, previousIndex)
     *
     * We cache the result using:
     *
     * memo[currentIndex][previousIndex + 1]
     *
     * Why previousIndex + 1?
     *
     * previousIndex can be -1 when no envelope has been selected.
     *
     * Array indexes cannot be negative.
     *
     * So:
     *
     * previousIndex = -1 -> column 0
     * previousIndex =  0 -> column 1
     * previousIndex =  1 -> column 2
     *
     * This gives us n + 1 possible previousIndex states.
     *
     * Time Complexity:
     *
     * O(n^2)
     *
     * There are O(n^2) states and each state
     * performs constant work apart from recursive lookups.
     *
     * Space Complexity:
     *
     * O(n^2) memo + O(n) recursion stack.
     *
     * WARNING:
     *
     * For n = 100,000, an n * n memo array is impossible
     * to fit into normal memory.
     *
     * This approach is for understanding DP,
     * not for the given maximum constraints.
     */

    public int maxEnvelopesMemoization(int[][] envelopes) {

        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        int[][] sorted = sortEnvelopes(envelopes);

        int n = sorted.length;

        // n rows and n + 1 columns.
        //
        // The extra column represents previousIndex = -1.
        int[][] memo = new int[n][n + 1];

        // Zero means not computed.
        //
        // Every valid answer for a non-empty suffix
        // is at least 0, so we use -1 as uncomputed.
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solveMemo(sorted, 0, -1, memo);
    }

    private int solveMemo(
            int[][] envelopes,
            int currentIndex,
            int previousIndex,
            int[][] memo) {

        int n = envelopes.length;

        if (currentIndex == n) {
            return 0;
        }

        // Convert previousIndex into a valid array column.
        int memoColumn = previousIndex + 1;

        // Return previously computed state.
        if (memo[currentIndex][memoColumn] != -1) {
            return memo[currentIndex][memoColumn];
        }

        // OPTION 1:
        // Skip current envelope.
        int skip =
                solveMemo(
                        envelopes,
                        currentIndex + 1,
                        previousIndex,
                        memo
                );

        // OPTION 2:
        // Take current envelope if it can fit.
        int take = 0;

        if (previousIndex == -1
                || envelopes[currentIndex][1]
                > envelopes[previousIndex][1]) {

            take =
                    1 + solveMemo(
                            envelopes,
                            currentIndex + 1,
                            currentIndex,
                            memo
                    );
        }

        int result = Math.max(skip, take);

        // Cache the answer.
        memo[currentIndex][memoColumn] = result;

        return result;
    }


    // ========================================================
    // APPROACH 3: BOTTOM-UP DP (O(n^2))
    // ========================================================

    /**
     * This is the classical LIS dynamic programming solution.
     *
     * After sorting:
     *
     * dp[i] = length of the longest increasing subsequence
     *         of heights that ENDS at envelope i.
     *
     * Every envelope can form a sequence of length 1
     * by itself.
     *
     * Therefore:
     *
     * dp[i] = 1
     *
     * For every previous envelope j < i:
     *
     * If:
     *
     * envelopes[j][1] < envelopes[i][1]
     *
     * then envelope i can be placed outside envelope j.
     *
     * Transition:
     *
     * dp[i] = max(dp[i], dp[j] + 1)
     *
     * We must consider all previous envelopes.
     *
     * Time Complexity:
     *
     * O(n^2)
     *
     * Space Complexity:
     *
     * O(n)
     *
     * This is much better than recursion,
     * but still too slow for n = 100,000.
     */

    public int maxEnvelopesTabulation(int[][] envelopes) {

        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        int[][] sorted = sortEnvelopes(envelopes);

        int n = sorted.length;

        // dp[i] = longest increasing sequence
        // ending at envelope i.
        int[] dp = new int[n];

        // Every envelope can be selected individually.
        Arrays.fill(dp, 1);

        int maximumLength = 1;

        // Consider each envelope as the final envelope
        // of a possible nesting sequence.
        for (int currentIndex = 0;
             currentIndex < n;
             currentIndex++) {

            // Try every envelope before currentIndex.
            for (int previousIndex = 0;
                 previousIndex < currentIndex;
                 previousIndex++) {

                // Height must strictly increase.
                //
                // Width is already handled by sorting.
                // Equal widths are handled by descending height.
                if (sorted[previousIndex][1]
                        < sorted[currentIndex][1]) {

                    // Extend the best sequence ending at previousIndex.
                    dp[currentIndex] =
                            Math.max(
                                    dp[currentIndex],
                                    dp[previousIndex] + 1
                            );
                }
            }

            maximumLength =
                    Math.max(
                            maximumLength,
                            dp[currentIndex]
                    );
        }

        return maximumLength;
    }


    // ========================================================
    // APPROACH 4: LIS WITH BINARY SEARCH (O(n log n))
    // ========================================================

    /**
     * This is the recommended solution.
     *
     * After sorting envelopes:
     *
     * We only need the Longest Strictly Increasing
     * Subsequence of heights.
     *
     * We use an array:
     *
     * tails[length - 1] =
     * smallest possible ending height of an increasing
     * subsequence of the given length.
     *
     * Example:
     *
     * heights = [3, 4, 5, 1, 2, 6]
     *
     * Process 3:
     *
     * tails = [3]
     *
     * Process 4:
     *
     * tails = [3, 4]
     *
     * Process 5:
     *
     * tails = [3, 4, 5]
     *
     * Process 1:
     *
     * Replace 3 with 1.
     *
     * tails = [1, 4, 5]
     *
     * Process 2:
     *
     * Replace 4 with 2.
     *
     * tails = [1, 2, 5]
     *
     * Process 6:
     *
     * Append 6.
     *
     * tails = [1, 2, 5, 6]
     *
     * LIS length = 4.
     *
     * IMPORTANT:
     *
     * tails is NOT necessarily an actual subsequence.
     *
     * It stores the smallest possible tail for each
     * subsequence length.
     *
     * WHY DOES THIS HELP?
     *
     * A smaller tail gives us more opportunities
     * to extend a subsequence in the future.
     *
     * For each height:
     *
     * 1. Find the first tails element >= height.
     * 2. Replace it with height.
     * 3. If no such element exists, append height.
     *
     * This is LOWER BOUND binary search.
     *
     * WHY LOWER BOUND?
     *
     * We need a STRICTLY increasing subsequence.
     *
     * If height equals an existing tail,
     * it must replace that tail rather than extend
     * the sequence.
     *
     * Time Complexity:
     *
     * Sorting: O(n log n)
     * LIS:     O(n log n)
     *
     * Total: O(n log n)
     *
     * Space Complexity:
     *
     * O(n) for the sorted copy and tails array.
     */

    public int maxEnvelopesLIS(int[][] envelopes) {

        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        // Step 1:
        // Sort by width ascending and height descending.
        int[][] sorted = sortEnvelopes(envelopes);

        int n = sorted.length;

        // tails[i] stores the smallest ending height
        // of an increasing subsequence of length i + 1.
        int[] tails = new int[n];

        // Current number of subsequence lengths represented.
        int lisLength = 0;

        // Step 2:
        // Apply LIS to the heights.
        for (int[] envelope : sorted) {

            int height = envelope[1];

            // Find the first position whose value >= height.
            //
            // This is lower bound binary search.
            //
            // It maintains a strictly increasing LIS.
            int left = 0;
            int right = lisLength;

            while (left < right) {

                int middle = left + (right - left) / 2;

                if (tails[middle] < height) {

                    // Current tail is smaller.
                    // We can extend beyond this position.
                    left = middle + 1;

                } else {

                    // tails[middle] >= height.
                    //
                    // This is a possible replacement position.
                    right = middle;
                }
            }

            int position = left;

            // Replace the smallest tail >= height.
            //
            // A smaller tail is always preferable
            // for future subsequence extensions.
            tails[position] = height;

            // If position == lisLength,
            // we have extended the longest subsequence.
            if (position == lisLength) {
                lisLength++;
            }
        }

        return lisLength;
    }


    // ========================================================
    // APPROACH 5: LIS + BINARY SEARCH + RECONSTRUCTION
    // ========================================================

    /**
     * This approach also finds the LIS length in O(n log n),
     * but additionally reconstructs one actual nesting chain.
     *
     * The regular tails array is not itself an actual
     * subsequence.
     *
     * To reconstruct one, we maintain:
     *
     * tailsIndex[length - 1] =
     * index of the envelope currently representing
     * the smallest tail for this subsequence length.
     *
     * previousIndex[i] =
     * index of the envelope that precedes envelope i
     * in the reconstructed chain.
     *
     * When we place an envelope at position p:
     *
     * If p == 0:
     * It starts a sequence.
     *
     * Otherwise:
     * Its predecessor is tailsIndex[p - 1].
     *
     * At the end:
     *
     * Start from tailsIndex[lisLength - 1].
     *
     * Follow previousIndex backward.
     *
     * This gives one actual increasing subsequence.
     *
     * Time Complexity:
     *
     * O(n log n)
     *
     * Space Complexity:
     *
     * O(n)
     */

    public int[][] maxEnvelopesLISWithReconstruction(
            int[][] envelopes) {

        if (envelopes == null || envelopes.length == 0) {
            return new int[0][2];
        }

        int[][] sorted = sortEnvelopes(envelopes);

        int n = sorted.length;

        int[] tails = new int[n];

        // tailsIndex[length - 1] stores the index
        // of the envelope representing this LIS length.
        int[] tailsIndex = new int[n];

        // previousIndex[i] stores the predecessor
        // of envelope i in the reconstructed sequence.
        int[] previousIndex = new int[n];

        // -1 means there is no predecessor.
        Arrays.fill(previousIndex, -1);

        int lisLength = 0;

        for (int currentIndex = 0;
             currentIndex < n;
             currentIndex++) {

            int height = sorted[currentIndex][1];

            // Lower bound:
            // Find first tails value >= height.
            int left = 0;
            int right = lisLength;

            while (left < right) {

                int middle = left + (right - left) / 2;

                if (tails[middle] < height) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }

            int position = left;

            // If we are extending a subsequence,
            // link this envelope to the previous length.
            if (position > 0) {

                previousIndex[currentIndex] =
                        tailsIndex[position - 1];
            }

            // Update the smallest tail for this length.
            tails[position] = height;

            // Record which envelope represents this length.
            tailsIndex[position] = currentIndex;

            // Extend LIS if necessary.
            if (position == lisLength) {
                lisLength++;
            }
        }

        // ----------------------------------------------------
        // RECONSTRUCT THE ACTUAL NESTING CHAIN
        // ----------------------------------------------------

        int[] sequenceIndices = new int[lisLength];

        // Start with the final envelope of the longest chain.
        int currentIndex =
                tailsIndex[lisLength - 1];

        // Follow predecessor links backwards.
        for (int position = lisLength - 1;
             position >= 0;
             position--) {

            sequenceIndices[position] = currentIndex;

            currentIndex =
                    previousIndex[currentIndex];
        }

        // Convert sequence indices into envelope pairs.
        int[][] result = new int[lisLength][2];

        for (int i = 0; i < lisLength; i++) {

            int index = sequenceIndices[i];

            result[i][0] = sorted[index][0];
            result[i][1] = sorted[index][1];
        }

        return result;
    }


    // ========================================================
    // MAIN METHOD FOR TESTING
    // ========================================================

    public static void main(String[] args) {

        Solution solution = new Solution();

        int[][] envelopes1 = {
                {5, 4},
                {6, 4},
                {6, 7},
                {2, 3}
        };

        int[][] envelopes2 = {
                {1, 1},
                {1, 1},
                {1, 1}
        };

        int[][] envelopes3 = {
                {1, 10},
                {2, 9},
                {3, 8},
                {4, 7},
                {5, 6},
                {6, 5},
                {7, 4},
                {8, 3},
                {9, 2},
                {10, 1}
        };

        System.out.println("Example 1:");

        System.out.println(
                "Recursive       : "
                + solution.maxEnvelopesRecursive(envelopes1)
        );

        System.out.println(
                "Memoization     : "
                + solution.maxEnvelopesMemoization(envelopes1)
        );

        System.out.println(
                "Tabulation      : "
                + solution.maxEnvelopesTabulation(envelopes1)
        );

        System.out.println(
                "Optimized LIS   : "
                + solution.maxEnvelopesLIS(envelopes1)
        );

        // Expected answer: 3

        System.out.println();

        System.out.println("Example 2:");

        System.out.println(
                "Optimized LIS   : "
                + solution.maxEnvelopesLIS(envelopes2)
        );

        // Expected answer: 1

        System.out.println();

        System.out.println("Example 3:");

        System.out.println(
                "Optimized LIS   : "
                + solution.maxEnvelopesLIS(envelopes3)
        );

        // Expected answer: 1

        System.out.println();

        System.out.println("Reconstructed nesting chain:");

        int[][] chain =
                solution.maxEnvelopesLISWithReconstruction(
                        envelopes1
                );

        for (int[] envelope : chain) {

            System.out.println(
                    "[" + envelope[0] + ", " + envelope[1] + "]"
            );
        }

        // One possible answer:
        //
        // [2, 3]
        // [5, 4]
        // [6, 7]
    }
}

/*
 * ============================================================
 * COMPLEXITY COMPARISON
 * ============================================================
 *
 * Approach                  Time          Space
 * ------------------------------------------------------------
 * Pure Recursion            O(2^n)        O(n) stack
 * Memoization               O(n^2)        O(n^2) + stack
 * Tabulation                O(n^2)        O(n)
 * LIS + Binary Search       O(n log n)    O(n)
 * LIS + Reconstruction      O(n log n)    O(n)
 *
 * ============================================================
 * INTERVIEW TAKEAWAY
 * ============================================================
 *
 * PATTERN:
 *
 * 2D Longest Increasing Subsequence
 *
 * TRANSFORMATION:
 *
 * Sort envelopes:
 *
 * Width ASCENDING
 * Height DESCENDING for equal widths
 *
 * Then find LIS of heights.
 *
 * WHY HEIGHT DESCENDING?
 *
 * Prevents envelopes with equal widths from being
 * selected together in an increasing height subsequence.
 *
 * DP STATE:
 *
 * dp[i] = LIS length ending at envelope i
 *
 * TRANSITION:
 *
 * dp[i] = max(dp[i], dp[j] + 1)
 *
 * if height[j] < height[i]
 *
 * OPTIMIZATION:
 *
 * Replace O(n^2) LIS DP with binary search on tails.
 *
 * BINARY SEARCH:
 *
 * Find the first tails value >= current height.
 *
 * This is lower bound, not upper bound.
 *
 * STRICTLY INCREASING LIS:
 *
 * Equal heights must replace existing tails,
 * not extend the subsequence.
 *
 * BEST SOLUTION FOR THE CONSTRAINTS:
 *
 * O(n log n) sorting + LIS.
 */
















































import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * RUSSIAN DOLL ENVELOPES
 * 
 * PROBLEM UNDERSTANDING:
 * ---------------------
 * Given envelopes with [width, height], find the maximum number of envelopes
 * that can be nested inside each other (Russian doll style).
 * 
 * Rules:
 * - Envelope A fits into B if: A.width < B.width AND A.height < B.height
 * - Both dimensions must be strictly smaller (not equal)
 * - Cannot rotate envelopes
 * 
 * CRITICAL INSIGHT:
 * ----------------
 * This is a 2D version of the "Longest Increasing Subsequence" (LIS) problem!
 * 
 * The challenge: We have TWO dimensions (width and height) instead of one.
 * 
 * INTERVIEW APPROACH - HOW TO SOLVE THIS:
 * ---------------------------------------
 * 
 * Step 1: RECOGNIZE THE PATTERN
 * "I notice this is similar to finding the longest increasing subsequence,
 *  but with 2D constraints instead of 1D."
 * 
 * Step 2: KEY INSIGHT - REDUCE 2D TO 1D
 * "If I can fix one dimension (width), I only need to solve for the other (height)!"
 * 
 * How?
 * - Sort envelopes by width (ascending)
 * - For same width, sort by height (DESCENDING) - this is crucial!
 * - Then find LIS on heights
 * 
 * Step 3: WHY DESCENDING HEIGHT FOR SAME WIDTH?
 * This is the MOST IMPORTANT trick in this problem!
 * 
 * Example: envelopes = [[3,4], [3,5], [6,7]]
 * 
 * Wrong approach (sort both ascending):
 * After sort: [[3,4], [3,5], [6,7]]
 * Heights: [4, 5, 7] -> LIS = 3 (WRONG! Can't nest [3,4] and [3,5])
 * 
 * Correct approach (width asc, height desc for same width):
 * After sort: [[3,5], [3,4], [6,7]]
 * Heights: [5, 4, 7] -> LIS = 2 (CORRECT! [3,4] -> [6,7])
 * 
 * Why? When widths are same, we can't nest them. By sorting heights descending,
 * we prevent them from being in the same increasing subsequence!
 * 
 * Step 4: SOLVE LIS PROBLEM
 * Once sorted correctly, it's just finding LIS on the height values.
 * 
 * TWO APPROACHES FOR LIS:
 * 1. DP: O(n²) - easier to code, good for small n
 * 2. Binary Search + Greedy: O(n log n) - optimal, trickier
 */


class RussianDollEnvelopes {
    
    /**
     * APPROACH 1: OPTIMAL SOLUTION - SORTING + LIS WITH BINARY SEARCH
     * Time Complexity: O(n log n) - sorting O(n log n) + LIS O(n log n)
     * Space Complexity: O(n) - for the LIS array
     * 
     * THIS IS THE SOLUTION YOU SHOULD GIVE IN AN INTERVIEW
     * 
     * ALGORITHM:
     * 1. Sort envelopes by width (ascending), height (descending for same width)
     * 2. Extract heights into array
     * 3. Find LIS on heights using binary search
     * 
     * WHY BINARY SEARCH FOR LIS?
     * - We maintain an array 'lis' where lis[i] = smallest tail element 
     *   of all increasing subsequences of length i+1
     * - For each new height:
     *   * If larger than all elements: extend the longest subsequence
     *   * Otherwise: find the smallest element >= height and replace it
     *     (this potentially creates a better subsequence for future elements)
     */
    public int maxEnvelopes(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }
        
        int n = envelopes.length;
        
        // Step 1: Sort - CRITICAL PART!
        // Sort by width ascending, and by height descending when widths are equal
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) {
                return b[1] - a[1]; // Same width: sort height DESCENDING
            }
            return a[0] - b[0]; // Different width: sort width ASCENDING
        });
        
        // Step 2: Extract heights
        int[] heights = new int[n];
        for (int i = 0; i < n; i++) {
            heights[i] = envelopes[i][1];
        }
        
        // Step 3: Find LIS on heights
        return lengthOfLIS(heights);
    }
    
    /**
     * LONGEST INCREASING SUBSEQUENCE - BINARY SEARCH APPROACH
     * 
     * INTUITION:
     * Maintain array 'lis' where lis[i] = smallest ending element of all
     * increasing subsequences of length (i+1)
     * 
     * Example: [10, 9, 2, 5, 3, 7, 101, 18]
     * 
     * Process 10: lis = [10]
     * Process 9:  lis = [9]  (replace 10, better to have smaller tail)
     * Process 2:  lis = [2]  (replace 9)
     * Process 5:  lis = [2, 5]  (5 > 2, extend)
     * Process 3:  lis = [2, 3]  (replace 5, better tail for length 2)
     * Process 7:  lis = [2, 3, 7]  (extend)
     * Process 101: lis = [2, 3, 7, 101]  (extend)
     * Process 18: lis = [2, 3, 7, 18]  (replace 101)
     * 
     * Result: length = 4
     * 
     * WHY THIS WORKS:
     * - We want lis[i] to be as small as possible so future elements
     *   have better chance of extending the subsequence
     * - Binary search finds the position to update efficiently
     */
    private int lengthOfLIS(int[] nums) {
        int[] lis = new int[nums.length];
        int length = 0; // Current length of LIS
        
        for (int num : nums) {
            // Binary search for the position to insert/update
            // We want to find the leftmost element >= num
            int index = binarySearch(lis, 0, length, num);
            
            lis[index] = num;
            
            // If we inserted at the end, increase length
            if (index == length) {
                length++;
            }
        }
        
        return length;
    }
    
    /**
     * Binary search to find insertion position
     * Returns the index of the smallest element >= target
     * If all elements < target, returns length (insert at end)
     */
    private int binarySearch(int[] lis, int left, int right, int target) {
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (lis[mid] < target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        return left;
    }
    
    /**
     * APPROACH 2: DYNAMIC PROGRAMMING (O(n²))
     * Time Complexity: O(n²) - O(n log n) sort + O(n²) DP
     * Space Complexity: O(n)
     * 
     * WHEN TO USE:
     * - Small input size (n < 1000)
     * - Need to track actual envelopes in sequence (can extend to store path)
     * - Easier to understand and explain
     * 
     * ALGORITHM:
     * dp[i] = max number of envelopes ending at position i
     * For each envelope i, check all previous envelopes j:
     *   - If envelope j can fit into i, dp[i] = max(dp[i], dp[j] + 1)
     */
    public int maxEnvelopesDP(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }
        
        int n = envelopes.length;
        
        // Sort by width ascending, height descending for same width
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) {
                return b[1] - a[1];
            }
            return a[0] - b[0];
        });
        
        // dp[i] = max envelopes ending at i
        int[] dp = new int[n];
        Arrays.fill(dp, 1); // Each envelope is at least a sequence of 1
        
        int maxEnvelopes = 1;
        
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                // Can envelope j fit into envelope i?
                // After our sort, we only need to check heights
                // (widths are already in order, with same widths having desc heights)
                if (envelopes[j][1] < envelopes[i][1]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            maxEnvelopes = Math.max(maxEnvelopes, dp[i]);
        }
        
        return maxEnvelopes;
    }
    
    /**
     * APPROACH 3: BRUTE FORCE WITH 2D DP (NO SORTING OPTIMIZATION)
     * Time Complexity: O(n²)
     * Space Complexity: O(n)
     * 
     * PURPOSE:
     * - Educational: Shows approach without the sorting trick
     * - Less efficient but more straightforward
     * - Good for understanding the base problem
     * 
     * LIMITATION:
     * - Doesn't leverage the sorting optimization
     * - Must check both width AND height for each pair
     */
    public int maxEnvelopesBruteForce(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }
        
        int n = envelopes.length;
        
        // Sort for consistency (but not using the height trick)
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) {
                return a[1] - b[1]; // Both ascending
            }
            return a[0] - b[0];
        });
        
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        
        int maxEnvelopes = 1;
        
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                // Check BOTH dimensions
                if (envelopes[j][0] < envelopes[i][0] && 
                    envelopes[j][1] < envelopes[i][1]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            maxEnvelopes = Math.max(maxEnvelopes, dp[i]);
        }
        
        return maxEnvelopes;
    }
    
    /**
     * COMMON MISTAKES TO AVOID IN INTERVIEWS:
     * ----------------------------------------
     * 
     * 1. SORTING BOTH DIMENSIONS ASCENDING
     *    ❌ Arrays.sort(envelopes, (a,b) -> a[0] == b[0] ? a[1] - b[1] : a[0] - b[0])
     *    ✓ Arrays.sort(envelopes, (a,b) -> a[0] == b[0] ? b[1] - a[1] : a[0] - b[0])
     *    The height MUST be descending for same widths!
     * 
     * 2. ALLOWING EQUAL DIMENSIONS
     *    - Problem states BOTH must be strictly greater
     *    - [3,4] cannot fit into [3,5] or [4,4]
     * 
     * 3. FORGETTING EDGE CASES
     *    - Empty array: return 0
     *    - Single envelope: return 1
     *    - All same size: return 1
     * 
     * 4. NOT RECOGNIZING AS LIS PROBLEM
     *    - The key insight is reducing 2D to 1D via sorting
     *    - If you miss this, you'll struggle with the solution
     * 
     * 5. BINARY SEARCH IMPLEMENTATION ERRORS
     *    - Off-by-one errors in binary search
     *    - Wrong comparison (< vs <=)
     *    - Not handling the "insert at end" case
     * 
     * 6. THINKING YOU CAN ROTATE
     *    - Problem explicitly states no rotation
     *    - [3,4] is different from [4,3]
     */
    
    /**
     * INTERVIEW COMMUNICATION STRATEGY:
     * ---------------------------------
     * 
     * PHASE 1: PROBLEM UNDERSTANDING (2-3 min)
     * "Let me make sure I understand:
     *  - We have envelopes with width and height
     *  - One fits in another only if BOTH dimensions are strictly smaller
     *  - We want the maximum nesting depth
     *  - Cannot rotate envelopes
     *  
     *  This reminds me of the Longest Increasing Subsequence problem,
     *  but with 2D constraints instead of 1D."
     * 
     * PHASE 2: KEY INSIGHT (3-4 min)
     * "The key insight is to reduce this 2D problem to 1D:
     *  
     *  If I sort by width, I fix one dimension. Then I just need to find
     *  the longest increasing subsequence in the heights.
     *  
     *  But there's a catch: if two envelopes have the same width, they
     *  can't nest regardless of height. So I need to sort heights in
     *  DESCENDING order for same widths. This prevents them from being
     *  in the same increasing subsequence."
     * 
     * PHASE 3: SOLUTION APPROACH (1-2 min)
     * "My approach:
     *  1. Sort envelopes by width (asc), then height (desc for same width)
     *  2. Find LIS on the height values
     *  3. Use binary search for O(n log n) LIS algorithm
     *  
     *  Time: O(n log n), Space: O(n)"
     * 
     * PHASE 4: CODING (10-12 min)
     * - Write clean, well-commented code
     * - Explain as you go
     * - Handle edge cases upfront
     * 
     * PHASE 5: TESTING (3-4 min)
     * Walk through example: [[5,4],[6,4],[6,7],[2,3]]
     * 
     * After sort: [[2,3],[5,4],[6,7],[6,4]]
     * Heights: [3, 4, 7, 4]
     * LIS process:
     *   - 3: lis=[3]
     *   - 4: lis=[3,4]
     *   - 7: lis=[3,4,7]
     *   - 4: lis=[3,4,7] (4 replaces 7, but length stays 3)
     * Answer: 3 ✓
     */
    
    /**
     * VARIATIONS AND FOLLOW-UP QUESTIONS:
     * -----------------------------------
     * 
     * Q1: What if you need to return the actual sequence of envelopes?
     * A: Modify DP approach to store parent pointers:
     *    parent[i] = j means envelope i comes after envelope j
     *    Backtrack from the position with max length
     * 
     * Q2: What if envelopes could be rotated?
     * A: For each envelope, consider both orientations [w,h] and [h,w]
     *    Then solve as before (but be careful of duplicates)
     * 
     * Q3: What if we have 3D boxes instead of 2D envelopes?
     * A: Much harder! Can't reduce to LIS easily.
     *    Would need O(n²) DP checking all three dimensions.
     * 
     * Q4: Can we optimize space complexity?
     * A: The LIS array is already O(n) and necessary.
     *    Can't do better without losing information.
     * 
     * Q5: Why not just sort by area and find increasing sequence?
     * A: Counterexample: [3,8] has area 24, [4,5] has area 20
     *    [4,5] fits in [3,8]? No! Width 4 > 3.
     *    Area doesn't capture the 2D constraint correctly.
     */
    
    /**
     * TIPS FOR GETTING TO THE OPTIMAL SOLUTION:
     * ------------------------------------------
     * 
     * 1. START WITH BRUTE FORCE
     *    - "I could check every pair and build a graph..."
     *    - "Then find longest path... that's complex"
     * 
     * 2. RECOGNIZE THE PATTERN
     *    - "Wait, this feels like LIS but with extra constraints"
     *    - "How can I leverage what I know about LIS?"
     * 
     * 3. THINK ABOUT SORTING
     *    - "If I fix one dimension, I reduce the problem"
     *    - "Sort by width... then what about height?"
     * 
     * 4. THE KEY TRICK (This is where most people get stuck!)
     *    - "Same width envelopes can't nest"
     *    - "How do I prevent them being in the same sequence?"
     *    - "Aha! Sort heights descending for same width!"
     * 
     * 5. OPTIMIZE THE LIS
     *    - "Standard LIS is O(n²) with DP"
     *    - "Can use binary search to get O(n log n)"
     * 
     * If you can't remember the sorting trick, it's okay to:
     * - Implement the O(n²) DP solution first (still correct!)
     * - Mention the O(n log n) optimization exists
     * - Show you understand the tradeoffs
     */
    
    // ==================== HELPER: LIS WITH PATH RECONSTRUCTION ====================
    
    /**
     * Bonus: Return actual envelope sequence, not just count
     */
    public List<int[]> maxEnvelopesWithPath(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return new ArrayList<>();
        }
        
        int n = envelopes.length;
        
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) return b[1] - a[1];
            return a[0] - b[0];
        });
        
        int[] dp = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dp, 1);
        Arrays.fill(parent, -1);
        
        int maxLength = 1;
        int maxIndex = 0;
        
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (envelopes[j][1] < envelopes[i][1]) {
                    if (dp[j] + 1 > dp[i]) {
                        dp[i] = dp[j] + 1;
                        parent[i] = j;
                    }
                }
            }
            if (dp[i] > maxLength) {
                maxLength = dp[i];
                maxIndex = i;
            }
        }
        
        // Reconstruct path
        List<int[]> result = new ArrayList<>();
        int curr = maxIndex;
        while (curr != -1) {
            result.add(envelopes[curr]);
            curr = parent[curr];
        }
        Collections.reverse(result);
        
        return result;
    }
    
    // ==================== TEST CASES ====================
    
    public static void main(String[] args) {
        RussianDollEnvelopes solution = new RussianDollEnvelopes();
        
        // Test Case 1: Standard case
        int[][] test1 = {{5,4},{6,4},{6,7},{2,3}};
        System.out.println("Test 1: [[5,4],[6,4],[6,7],[2,3]]");
        System.out.println("Expected: 3");
        System.out.println("Binary Search: " + solution.maxEnvelopes(test1));
        System.out.println("DP: " + solution.maxEnvelopesDP(test1));
        System.out.println("Explanation: [2,3] -> [5,4] -> [6,7]\n");
        
        // Test Case 2: All same size
        int[][] test2 = {{1,1},{1,1},{1,1}};
        System.out.println("Test 2: [[1,1],[1,1],[1,1]]");
        System.out.println("Expected: 1");
        System.out.println("Binary Search: " + solution.maxEnvelopes(test2));
        System.out.println("Explanation: Cannot nest any\n");
        
        // Test Case 3: Already sorted
        int[][] test3 = {{1,2},{2,3},{3,4},{4,5}};
        System.out.println("Test 3: [[1,2],[2,3],[3,4],[4,5]]");
        System.out.println("Expected: 4");
        System.out.println("Binary Search: " + solution.maxEnvelopes(test3));
        System.out.println("Explanation: All can nest\n");
        
        // Test Case 4: Same width, different heights
        int[][] test4 = {{1,3},{1,4},{1,5},{1,6}};
        System.out.println("Test 4: [[1,3],[1,4],[1,5],[1,6]]");
        System.out.println("Expected: 1");
        System.out.println("Binary Search: " + solution.maxEnvelopes(test4));
        System.out.println("Explanation: Same width, cannot nest\n");
        
        // Test Case 5: Decreasing sequence
        int[][] test5 = {{5,5},{4,4},{3,3},{2,2},{1,1}};
        System.out.println("Test 5: [[5,5],[4,4],[3,3],[2,2],[1,1]]");
        System.out.println("Expected: 1");
        System.out.println("Binary Search: " + solution.maxEnvelopes(test5));
        System.out.println("Explanation: Decreasing, cannot nest forward\n");
        
        // Test Case 6: Complex case demonstrating sorting importance
        int[][] test6 = {{4,5},{4,6},{6,7},{2,3},{1,1}};
        System.out.println("Test 6: [[4,5],[4,6],[6,7],[2,3],[1,1]]");
        System.out.println("Expected: 4");
        System.out.println("Binary Search: " + solution.maxEnvelopes(test6));
        System.out.println("Explanation: [1,1] -> [2,3] -> [4,5] -> [6,7]");
        System.out.println("Note: [4,6] is excluded due to same width as [4,5]\n");
        
        // Test with path reconstruction
        System.out.println("=== PATH RECONSTRUCTION ===");
        List<int[]> path = solution.maxEnvelopesWithPath(test1);
        System.out.print("Envelope sequence for test1: ");
        for (int[] env : path) {
            System.out.print("[" + env[0] + "," + env[1] + "] ");
        }
        System.out.println("\n");
        
        // Comparing approaches
        System.out.println("=== PERFORMANCE COMPARISON ===");
        int[][] largTest = new int[1000][2];
        Random rand = new Random(42);
        for (int i = 0; i < 1000; i++) {
            largTest[i][0] = rand.nextInt(1000);
            largTest[i][1] = rand.nextInt(1000);
        }
        
        long start = System.nanoTime();
        int result1 = solution.maxEnvelopes(largTest);
        long time1 = System.nanoTime() - start;
        
        start = System.nanoTime();
        int result2 = solution.maxEnvelopesDP(largTest);
        long time2 = System.nanoTime() - start;
        
        System.out.println("Array size: 1000");
        System.out.println("Binary Search O(n log n): " + result1 + " (" + time1/1_000_000.0 + " ms)");
        System.out.println("DP O(n²): " + result2 + " (" + time2/1_000_000.0 + " ms)");
        System.out.println("Speedup: " + String.format("%.2fx", (double)time2/time1));
    }
}

/**
 * FINAL INTERVIEW CHECKLIST:
 * --------------------------
 * ✓ Recognize as 2D LIS problem
 * ✓ Explain sorting strategy (width asc, height desc for ties)
 * ✓ Explain WHY descending height for same width
 * ✓ Implement LIS correctly (binary search or DP)
 * ✓ Handle edge cases (empty, single, all same)
 * ✓ Test with provided examples
 * ✓ Discuss time/space complexity
 * ✓ Be ready for follow-ups (path reconstruction, rotations, 3D)
 * 
 * TIME TO SOLVE: Aim for 25-30 minutes
 * - 3 min: Understanding problem
 * - 4 min: Recognizing pattern and key insight
 * - 2 min: Explaining approach
 * - 12 min: Coding
 * - 4 min: Testing
 * - 5 min: Follow-up discussion
 * 
 * DIFFICULTY: Hard (but becomes Medium if you know the sorting trick!)
 * 
 * KEY TAKEAWAY:
 * The sorting trick (descending height for same width) is the KEY insight
 * that makes this problem solvable. Without it, you'll struggle to reduce
 * the 2D problem to 1D. This is a great example of how clever preprocessing
 * (sorting) can simplify a complex problem!
 */










































class RussianDollEnvelopes2 {

    // Approach 1: Direct 2D DP - O(n^2) time, O(n) space
    public int maxEnvelopes(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        int n = envelopes.length;

        // Sort by width ascending, and if widths are equal, sort by height ascending
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) {
                return a[1] - b[1]; // height ascending when widths are equal
            }
            return a[0] - b[0]; // width ascending
        });

        // dp[i] represents the maximum number of envelopes ending at index i
        int[] dp = new int[n];
        Arrays.fill(dp, 1); // Each envelope can form a sequence of length 1

        int maxCount = 1;

        // For each envelope, check all previous envelopes
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                // Check if envelope j can fit into envelope i
                if (envelopes[j][0] < envelopes[i][0] && envelopes[j][1] < envelopes[i][1]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            maxCount = Math.max(maxCount, dp[i]);
        }

        return maxCount;
    }

    // Approach 2: DP with LIS optimization - O(n log n) time
    public int maxEnvelopesOptimized(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        // Sort by width ascending, and if widths are equal, sort by height descending
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) {
                return b[1] - a[1]; // height descending when widths are equal
            }
            return a[0] - b[0]; // width ascending
        });

        // Extract heights and find LIS using DP with binary search
        int[] heights = new int[envelopes.length];
        for (int i = 0; i < envelopes.length; i++) {
            heights[i] = envelopes[i][1];
        }

        return lengthOfLIS(heights);
    }

    // DP-based LIS with binary search - O(n log n)
    private int lengthOfLIS(int[] nums) {
        List<Integer> tails = new ArrayList<>();

        for (int num : nums) {
            int pos = binarySearch(tails, num);
            if (pos == tails.size()) {
                tails.add(num);
            } else {
                tails.set(pos, num);
            }
        }

        return tails.size();
    }

    // Binary search to find the position where num should be inserted
    private int binarySearch(List<Integer> tails, int target) {
        int left = 0, right = tails.size();

        while (left < right) {
            int mid = left + (right - left) / 2;
            if (tails.get(mid) < target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }

        return left;
    }

}

// Step 1: Sort the envelopes
// Sort by width in ascending order.
// If two envelopes have the same width, sort by height in descending order.
// This prevents envelopes with the same width from being incorrectly nested by height.

// Example Input: [[5,4], [6,4], [6,7], [2,3]]
// After sorting: [[2,3], [5,4], [6,7], [6,4]]
// Notice that for width 6, (6,7) comes before (6,4) because of height descending.

// Step 2: Extract the heights to apply Longest Increasing Subsequence (LIS) on them.
// heights = [3, 4, 7, 4]

// Step 3: Initialize an array 'lis' to store the end elements of potential increasing subsequences.
// Initialize length = 0

// Iterate through each height:
// 1. height = 3
//    - lis is empty. Place 3 at index 0.
//    - lis = [3], length = 1

// 2. height = 4
//    - 4 > last element in lis (3). Append 4.
//    - lis = [3, 4], length = 2

// 3. height = 7
//    - 7 > last element in lis (4). Append 7.
//    - lis = [3, 4, 7], length = 3

// 4. height = 4
//    - 4 is not greater than last element in lis (7).
//    - Binary search gives index 1 (4 replaces existing 4 to keep LIS minimal).
//    - lis remains [3, 4, 7], length = 3

// Final length of LIS is 3 → Maximum envelopes that can be Russian dolled = 3
