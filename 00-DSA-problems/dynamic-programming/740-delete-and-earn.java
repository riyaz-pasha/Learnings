import java.util.Arrays;

/**
 * LeetCode 740: Delete and Earn
 *
 * Pattern:
 * Frequency Aggregation + House Robber DP
 *
 *
 * ================================================================
 * PROBLEM STATEMENT
 * ================================================================
 *
 * Given an integer array nums, we can repeatedly pick a number x
 * and delete it to earn x points.
 *
 * After choosing x, every occurrence of x - 1 and x + 1
 * must also be deleted.
 *
 * We want to maximize the total points.
 *
 *
 * Example 1:
 *
 * nums = [3, 4, 2]
 *
 * Choose 4:
 *     Earn 4 points.
 *     All 3s are deleted.
 *
 * Remaining:
 *     [2]
 *
 * Choose 2:
 *     Earn 2 points.
 *
 * Total = 6
 *
 *
 * Example 2:
 *
 * nums = [2, 2, 3, 3, 3, 4]
 *
 * Choose 3:
 *     Earn 3 points for each occurrence of 3.
 *     All 2s and 4s are deleted.
 *
 * Total points from choosing all 3s:
 *     3 * 3 = 9
 *
 * Answer = 9
 *
 *
 * Constraints:
 *
 * 1 <= nums.length <= 2 * 10^4
 * 1 <= nums[i] <= 10^4
 *
 *
 * ================================================================
 * CORE OBSERVATION 1: AGGREGATE FREQUENCIES
 * ================================================================
 *
 * Suppose nums contains:
 *
 * [2, 2, 2, 3, 3, 4]
 *
 * If we decide to choose the number 2:
 *
 * We can earn:
 *
 * 2 + 2 + 2 = 6 points
 *
 * But choosing 2 deletes every 3.
 *
 * Therefore, we should not think about individual occurrences
 * of a number independently.
 *
 * Instead, aggregate all occurrences of the same number.
 *
 *
 * Define:
 *
 * points[x] = total points earned by choosing every occurrence of x
 *
 * points[x] = x * frequency[x]
 *
 *
 * Example:
 *
 * nums = [2, 2, 2, 3, 3, 4]
 *
 * points[2] = 2 * 3 = 6
 * points[3] = 3 * 2 = 6
 * points[4] = 4 * 1 = 4
 *
 * Now our problem becomes:
 *
 * Choose values from the number line to maximize points.
 *
 * If we choose x, we cannot choose x - 1 or x + 1.
 *
 * But we can choose x - 2, x - 3, etc.
 *
 *
 * ================================================================
 * CORE OBSERVATION 2: THIS IS HOUSE ROBBER
 * ================================================================
 *
 * House Robber problem:
 *
 * Each house has some money.
 *
 * If we rob a house, we cannot rob its immediate neighbor.
 *
 *
 * Delete and Earn:
 *
 * Each number has some points.
 *
 * If we choose a number x, we cannot choose x - 1 or x + 1.
 *
 *
 * The relationship is:
 *
 * House Robber:
 *
 *     House 0, House 1, House 2, House 3, ...
 *
 * Delete and Earn:
 *
 *     Number 0, Number 1, Number 2, Number 3, ...
 *
 *
 * Choosing number x is equivalent to robbing house x.
 *
 * points[x] is equivalent to the money in house x.
 *
 *
 * ================================================================
 * DP STATE
 * ================================================================
 *
 * Let:
 *
 * solve(x) = maximum points we can earn using values
 *            from x through maxValue.
 *
 *
 * At every value x, we have two choices:
 *
 * OPTION 1: TAKE x
 *
 * If we choose x:
 *
 *     We earn points[x].
 *
 *     We cannot choose x + 1.
 *
 * Therefore, we move directly to x + 2.
 *
 * Total:
 *
 *     points[x] + solve(x + 2)
 *
 *
 * OPTION 2: SKIP x
 *
 * If we do not choose x:
 *
 *     We move to x + 1.
 *
 * Total:
 *
 *     solve(x + 1)
 *
 *
 * RECURRENCE:
 *
 * solve(x) = max(
 *     points[x] + solve(x + 2),
 *     solve(x + 1)
 * )
 *
 *
 * BASE CASE:
 *
 * If x > maxValue:
 *
 *     No values remain.
 *
 *     Return 0.
 *
 *
 * ================================================================
 * APPROACH 1: PURE RECURSION
 * ================================================================
 *
 * We directly implement the recurrence.
 *
 *
 * TIME COMPLEXITY:
 *
 * O(2^maxValue) as a loose upper bound.
 *
 * Each state may branch into:
 *
 *     TAKE
 *     SKIP
 *
 * The same states are recalculated repeatedly.
 *
 *
 * SPACE COMPLEXITY:
 *
 * O(maxValue)
 *
 * The maximum recursion depth is proportional to maxValue.
 *
 * This is inefficient because overlapping subproblems
 * are repeatedly solved.
 *
 *
 * ================================================================
 * APPROACH 2: TOP-DOWN DP / MEMOIZATION
 * ================================================================
 *
 * We store the result of each state.
 *
 * memo[x] = maximum points obtainable starting from value x.
 *
 * Every state is computed at most once.
 *
 *
 * TIME COMPLEXITY:
 *
 * O(maxValue)
 *
 * Each state performs O(1) work.
 *
 *
 * SPACE COMPLEXITY:
 *
 * O(maxValue) memoization array
 * O(maxValue) recursion stack
 *
 * Total:
 *
 * O(maxValue)
 *
 *
 * ================================================================
 * APPROACH 3: BOTTOM-UP TABULATION
 * ================================================================
 *
 * We calculate the answer for smaller suffixes first.
 *
 * State:
 *
 * dp[x] = maximum points obtainable using values
 *         from x through maxValue.
 *
 *
 * Recurrence:
 *
 * dp[x] = max(
 *     points[x] + dp[x + 2],
 *     dp[x + 1]
 * )
 *
 *
 * Base cases:
 *
 * dp[maxValue + 1] = 0
 * dp[maxValue + 2] = 0
 *
 *
 * Iteration:
 *
 * x = maxValue down to 1.
 *
 * Why backward?
 *
 * dp[x] depends on:
 *
 *     dp[x + 1]
 *     dp[x + 2]
 *
 * These states must already be computed.
 *
 *
 * TIME COMPLEXITY:
 *
 * O(maxValue)
 *
 *
 * SPACE COMPLEXITY:
 *
 * O(maxValue)
 *
 *
 * ================================================================
 * APPROACH 4: SPACE-OPTIMIZED DP
 * ================================================================
 *
 * We do not need the entire dp array.
 *
 * At index x, we only need:
 *
 *     dp[x + 1]
 *     dp[x + 2]
 *
 * Therefore, two variables are sufficient.
 *
 *
 * Let:
 *
 * nextOne = dp[x + 1]
 *
 * nextTwo = dp[x + 2]
 *
 *
 * Current state:
 *
 * current = max(
 *     points[x] + nextTwo,
 *     nextOne
 * )
 *
 *
 * After computing current:
 *
 * nextTwo = nextOne
 * nextOne = current
 *
 *
 * TIME COMPLEXITY:
 *
 * O(maxValue)
 *
 *
 * SPACE COMPLEXITY:
 *
 * O(1) DP space
 *
 * Note:
 *
 * We still need the points array to aggregate frequencies.
 *
 * Therefore, total auxiliary space is O(maxValue),
 * but the DP-specific extra space is O(1).
 *
 *
 * ================================================================
 * COMPLETE JAVA IMPLEMENTATION
 * ================================================================
 */

class Solution {

    // ============================================================
    // HELPER: AGGREGATE THE POINTS FOR EACH VALUE
    // ============================================================
    //
    // points[x] = x * frequency[x]
    //
    // If x appears multiple times, choosing x allows us to earn
    // the value of every occurrence of x.
    //
    // Example:
    //
    // nums = [2, 2, 2, 3, 4]
    //
    // points[2] = 6
    // points[3] = 3
    // points[4] = 4
    //
    // We then solve the House Robber problem over this array.
    //
    // TIME:
    // O(n + maxValue)
    //
    // SPACE:
    // O(maxValue)
    // ============================================================

    private int[] buildPointsArray(int[] nums) {

        int maxValue = 0;

        // --------------------------------------------------------
        // Find the maximum value in nums.
        //
        // We need an array indexed by the actual values.
        // --------------------------------------------------------

        for (int num : nums) {
            maxValue = Math.max(maxValue, num);
        }

        // --------------------------------------------------------
        // points[x] will contain the total points from choosing x.
        //
        // Array size is maxValue + 1 because values range from
        // 0 through maxValue.
        //
        // Index 0 is unused under the given constraints.
        // --------------------------------------------------------

        int[] points = new int[maxValue + 1];

        // --------------------------------------------------------
        // Aggregate all occurrences of each number.
        //
        // Every occurrence of x contributes x points.
        //
        // Therefore:
        //
        // points[x] += x
        //
        // Equivalent to:
        //
        // points[x] = x * frequency[x]
        // --------------------------------------------------------

        for (int num : nums) {
            points[num] += num;
        }

        return points;
    }


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================
    //
    // State:
    //
    // solve(points, value)
    //
    // Maximum points obtainable using values from value onward.
    //
    //
    // TAKE:
    //
    // Earn points[value].
    //
    // Since value + 1 cannot be selected,
    // continue from value + 2.
    //
    // TAKE = points[value] + solve(value + 2)
    //
    //
    // SKIP:
    //
    // Do not select value.
    //
    // Continue from value + 1.
    //
    // SKIP = solve(value + 1)
    //
    //
    // RECURRENCE:
    //
    // solve(value) = max(TAKE, SKIP)
    //
    //
    // TIME:
    // O(2^maxValue) as a loose upper bound.
    //
    // SPACE:
    // O(maxValue) recursion stack.
    // ============================================================

    public int deleteAndEarnRecursive(int[] nums) {

        int[] points = buildPointsArray(nums);

        int maxValue = points.length - 1;

        return solveRecursive(points, 1, maxValue);
    }

    private int solveRecursive(
            int[] points,
            int value,
            int maxValue) {

        // --------------------------------------------------------
        // BASE CASE:
        //
        // No values remain to consider.
        //
        // We cannot earn any additional points.
        // --------------------------------------------------------

        if (value > maxValue) {
            return 0;
        }

        // --------------------------------------------------------
        // OPTION 1: TAKE CURRENT VALUE
        //
        // Earn all points associated with this value.
        //
        // Because choosing value deletes value + 1,
        // we skip directly to value + 2.
        // --------------------------------------------------------

        int take =
                points[value]
                        + solveRecursive(
                                points,
                                value + 2,
                                maxValue
                        );

        // --------------------------------------------------------
        // OPTION 2: SKIP CURRENT VALUE
        //
        // Do not earn points from this value.
        //
        // We are free to consider the next value.
        // --------------------------------------------------------

        int skip =
                solveRecursive(
                        points,
                        value + 1,
                        maxValue
                );

        // --------------------------------------------------------
        // Return the best choice.
        // --------------------------------------------------------

        return Math.max(take, skip);
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP / MEMOIZATION
    // ============================================================
    //
    // State:
    //
    // memo[value] = maximum points obtainable from value onward.
    //
    // The pure recursive solution repeatedly recalculates
    // the same states.
    //
    // For example:
    //
    // solve(5) may be reached through multiple choices.
    //
    // Its answer never changes.
    //
    // We store it once and reuse it.
    //
    //
    // TIME:
    //
    // O(maxValue)
    //
    // Every state is calculated at most once.
    //
    //
    // SPACE:
    //
    // O(maxValue) memo array
    // O(maxValue) recursion stack
    //
    // Total O(maxValue).
    // ============================================================

    public int deleteAndEarnMemoization(int[] nums) {

        int[] points = buildPointsArray(nums);

        int maxValue = points.length - 1;

        // --------------------------------------------------------
        // memo[value]:
        //
        // Maximum points obtainable from value onward.
        //
        // -1 means the state has not been computed yet.
        //
        // All valid answers are non-negative, so -1 is a
        // safe sentinel.
        // --------------------------------------------------------

        int[] memo = new int[maxValue + 1];

        Arrays.fill(memo, -1);

        return solveMemoized(
                points,
                1,
                maxValue,
                memo
        );
    }

    private int solveMemoized(
            int[] points,
            int value,
            int maxValue,
            int[] memo) {

        // --------------------------------------------------------
        // BASE CASE:
        //
        // We have passed the maximum value.
        // --------------------------------------------------------

        if (value > maxValue) {
            return 0;
        }

        // --------------------------------------------------------
        // Return the cached result if this state was solved.
        // --------------------------------------------------------

        if (memo[value] != -1) {
            return memo[value];
        }

        // --------------------------------------------------------
        // OPTION 1: TAKE
        //
        // Select current value.
        //
        // Earn points[value].
        //
        // Skip value + 1 and continue from value + 2.
        // --------------------------------------------------------

        int take =
                points[value]
                        + solveMemoized(
                                points,
                                value + 2,
                                maxValue,
                                memo
                        );

        // --------------------------------------------------------
        // OPTION 2: SKIP
        //
        // Continue from value + 1.
        // --------------------------------------------------------

        int skip =
                solveMemoized(
                        points,
                        value + 1,
                        maxValue,
                        memo
                );

        // --------------------------------------------------------
        // Store the best answer for this state.
        // --------------------------------------------------------

        memo[value] = Math.max(take, skip);

        return memo[value];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP / TABULATION
    // ============================================================
    //
    // State:
    //
    // dp[value] = maximum points obtainable from value onward.
    //
    //
    // RECURRENCE:
    //
    // dp[value] = max(
    //     points[value] + dp[value + 2],
    //     dp[value + 1]
    // )
    //
    //
    // BASE CASE:
    //
    // dp[maxValue + 1] = 0
    // dp[maxValue + 2] = 0
    //
    // No values remain beyond maxValue.
    //
    //
    // ITERATION ORDER:
    //
    // Process from maxValue down to 1.
    //
    // Why?
    //
    // dp[value] depends on:
    //
    //     dp[value + 1]
    //     dp[value + 2]
    //
    // These larger-index states must be computed first.
    //
    //
    // TIME:
    // O(maxValue)
    //
    // SPACE:
    // O(maxValue)
    // ============================================================

    public int deleteAndEarnTabulation(int[] nums) {

        int[] points = buildPointsArray(nums);

        int maxValue = points.length - 1;

        // --------------------------------------------------------
        // We need two extra positions:
        //
        // dp[maxValue + 1] = 0
        // dp[maxValue + 2] = 0
        //
        // This avoids boundary checks when using value + 1
        // and value + 2.
        // --------------------------------------------------------

        int[] dp = new int[maxValue + 3];

        // --------------------------------------------------------
        // Java initializes the array to zero.
        //
        // Therefore:
        //
        // dp[maxValue + 1] = 0
        // dp[maxValue + 2] = 0
        //
        // Both base cases are already satisfied.
        // --------------------------------------------------------

        // --------------------------------------------------------
        // Process values backward.
        //
        // Current value depends on the two states ahead of it.
        // --------------------------------------------------------

        for (int value = maxValue; value >= 1; value--) {

            // ----------------------------------------------------
            // OPTION 1: TAKE
            //
            // Earn points[value].
            //
            // Since value + 1 is forbidden,
            // continue from value + 2.
            // ----------------------------------------------------

            int take =
                    points[value] + dp[value + 2];

            // ----------------------------------------------------
            // OPTION 2: SKIP
            //
            // Continue from value + 1.
            // ----------------------------------------------------

            int skip =
                    dp[value + 1];

            // ----------------------------------------------------
            // Store the maximum points obtainable from this value.
            // ----------------------------------------------------

            dp[value] = Math.max(take, skip);
        }

        // --------------------------------------------------------
        // We start considering values from 1.
        //
        // Therefore, dp[1] is the final answer.
        // --------------------------------------------------------

        return dp[1];
    }


    // ============================================================
    // APPROACH 4: SPACE-OPTIMIZED DP
    // ============================================================
    //
    // The tabulation solution only needs:
    //
    // dp[value + 1]
    // dp[value + 2]
    //
    // We do not need the complete array.
    //
    //
    // Let:
    //
    // nextOne = dp[value + 1]
    //
    // nextTwo = dp[value + 2]
    //
    //
    // Current state:
    //
    // current = max(
    //     points[value] + nextTwo,
    //     nextOne
    // )
    //
    //
    // After computing current:
    //
    // nextTwo = nextOne
    // nextOne = current
    //
    //
    // TIME:
    // O(maxValue)
    //
    // DP SPACE:
    // O(1)
    //
    // The points array still requires O(maxValue) space.
    // ============================================================

    public int deleteAndEarnSpaceOptimized(int[] nums) {

        int[] points = buildPointsArray(nums);

        int maxValue = points.length - 1;

        // --------------------------------------------------------
        // Base cases:
        //
        // dp[maxValue + 1] = 0
        // dp[maxValue + 2] = 0
        //
        // nextOne represents dp[value + 1].
        // nextTwo represents dp[value + 2].
        // --------------------------------------------------------

        int nextOne = 0;
        int nextTwo = 0;

        // --------------------------------------------------------
        // Process from maxValue down to 1.
        // --------------------------------------------------------

        for (int value = maxValue; value >= 1; value--) {

            // ----------------------------------------------------
            // TAKE:
            //
            // Earn points[value].
            //
            // Continue from value + 2.
            //
            // nextTwo currently represents dp[value + 2].
            // ----------------------------------------------------

            int take =
                    points[value] + nextTwo;

            // ----------------------------------------------------
            // SKIP:
            //
            // Continue from value + 1.
            //
            // nextOne currently represents dp[value + 1].
            // ----------------------------------------------------

            int skip =
                    nextOne;

            // ----------------------------------------------------
            // Calculate the current DP state.
            // ----------------------------------------------------

            int current =
                    Math.max(take, skip);

            // ----------------------------------------------------
            // Shift the rolling DP variables.
            //
            // Before:
            //
            // nextOne = dp[value + 1]
            // nextTwo = dp[value + 2]
            //
            // After:
            //
            // nextOne = dp[value]
            // nextTwo = dp[value + 1]
            //
            // These are exactly the states needed
            // for the next iteration.
            // ----------------------------------------------------

            nextTwo = nextOne;
            nextOne = current;
        }

        // --------------------------------------------------------
        // After processing value = 1:
        //
        // nextOne represents dp[1].
        //
        // This is the maximum total points.
        // --------------------------------------------------------

        return nextOne;
    }


    // ============================================================
    // APPROACH 5: CLASSIC HOUSE ROBBER FORMULATION
    // ============================================================
    //
    // This is another common way to write the same DP.
    //
    // Instead of defining dp[value] as the maximum answer
    // from value onward, define:
    //
    // dp[value] = maximum points obtainable using values
    //             from 1 through value.
    //
    //
    // This formulation processes values forward.
    //
    //
    // OPTION 1: TAKE CURRENT VALUE
    //
    // If we choose value:
    //
    // We earn points[value].
    //
    // We cannot choose value - 1.
    //
    // Therefore, we combine it with dp[value - 2].
    //
    // TAKE = points[value] + dp[value - 2]
    //
    //
    // OPTION 2: SKIP CURRENT VALUE
    //
    // We do not choose value.
    //
    // The best answer remains dp[value - 1].
    //
    // SKIP = dp[value - 1]
    //
    //
    // RECURRENCE:
    //
    // dp[value] = max(
    //     points[value] + dp[value - 2],
    //     dp[value - 1]
    // )
    //
    //
    // BASE CASES:
    //
    // dp[0] = 0
    //
    // dp[1] = points[1]
    //
    // Because values are positive and choosing 1 cannot
    // conflict with any smaller positive value.
    //
    //
    // TIME:
    // O(maxValue)
    //
    // SPACE:
    // O(maxValue)
    // ============================================================

    public int deleteAndEarnHouseRobberTabulation(int[] nums) {

        int[] points = buildPointsArray(nums);

        int maxValue = points.length - 1;

        // --------------------------------------------------------
        // dp[value]:
        //
        // Maximum points obtainable using values from 1 to value.
        // --------------------------------------------------------

        int[] dp = new int[maxValue + 1];

        // --------------------------------------------------------
        // BASE CASE:
        //
        // We cannot earn points from value 0.
        // --------------------------------------------------------

        dp[0] = 0;

        // --------------------------------------------------------
        // BASE CASE:
        //
        // If the maximum value is at least 1,
        // choosing value 1 gives points[1].
        //
        // Under the problem constraints, maxValue >= 1.
        // --------------------------------------------------------

        dp[1] = points[1];

        // --------------------------------------------------------
        // Process values from 2 through maxValue.
        // --------------------------------------------------------

        for (int value = 2; value <= maxValue; value++) {

            // ----------------------------------------------------
            // OPTION 1: TAKE CURRENT VALUE
            //
            // Earn points[value].
            //
            // We cannot choose value - 1.
            //
            // Therefore, combine with dp[value - 2].
            // ----------------------------------------------------

            int take =
                    points[value] + dp[value - 2];

            // ----------------------------------------------------
            // OPTION 2: SKIP CURRENT VALUE
            //
            // Best answer remains dp[value - 1].
            // ----------------------------------------------------

            int skip =
                    dp[value - 1];

            // ----------------------------------------------------
            // Choose the best.
            // ----------------------------------------------------

            dp[value] =
                    Math.max(take, skip);
        }

        // --------------------------------------------------------
        // dp[maxValue] contains the maximum points.
        // --------------------------------------------------------

        return dp[maxValue];
    }


    // ============================================================
    // MAIN METHOD FOR TESTING
    // ============================================================

    public static void main(String[] args) {

        Solution solution = new Solution();

        int[] nums1 = {3, 4, 2};

        System.out.println(
                "Recursive: "
                        + solution.deleteAndEarnRecursive(nums1)
        );

        System.out.println(
                "Memoization: "
                        + solution.deleteAndEarnMemoization(nums1)
        );

        System.out.println(
                "Tabulation: "
                        + solution.deleteAndEarnTabulation(nums1)
        );

        System.out.println(
                "Space Optimized: "
                        + solution.deleteAndEarnSpaceOptimized(nums1)
        );

        System.out.println(
                "House Robber Tabulation: "
                        + solution.deleteAndEarnHouseRobberTabulation(nums1)
        );

        // Expected output:
        //
        // 6
        //
        // --------------------------------------------------------
        // Second example:
        // --------------------------------------------------------

        int[] nums2 = {2, 2, 3, 3, 3, 4};

        System.out.println(
                "Example 2: "
                        + solution.deleteAndEarnSpaceOptimized(nums2)
        );

        // Expected output:
        //
        // 9
    }
}


/*
====================================================================
DRY RUN: nums = [3, 4, 2]
====================================================================

STEP 1: AGGREGATE POINTS

nums = [3, 4, 2]

points[2] = 2
points[3] = 3
points[4] = 4

All other points are zero.

Number line:

Value:       1   2   3   4
Points:      0   2   3   4


STEP 2: BOTTOM-UP DP

We define:

dp[x] = maximum points obtainable using values x onward.

Base cases:

dp[5] = 0
dp[6] = 0


VALUE 4:

TAKE:
points[4] + dp[6]
= 4 + 0
= 4

SKIP:
dp[5]
= 0

dp[4] = max(4, 0) = 4


VALUE 3:

TAKE:
points[3] + dp[5]
= 3 + 0
= 3

SKIP:
dp[4]
= 4

dp[3] = max(3, 4) = 4


VALUE 2:

TAKE:
points[2] + dp[4]
= 2 + 4
= 6

SKIP:
dp[3]
= 4

dp[2] = max(6, 4) = 6


VALUE 1:

TAKE:
points[1] + dp[3]
= 0 + 4
= 4

SKIP:
dp[2]
= 6

dp[1] = max(4, 6) = 6


ANSWER:

dp[1] = 6


The optimal choice is:

Choose 2 and 4.

They are not adjacent, so choosing both is allowed.

Total points = 2 + 4 = 6.


====================================================================
DRY RUN: nums = [2, 2, 3, 3, 3, 4]
====================================================================

AGGREGATED POINTS:

points[2] = 2 * 2 = 4
points[3] = 3 * 3 = 9
points[4] = 4 * 1 = 4


Number line:

Value:       1   2   3   4
Points:      0   4   9   4


Choosing 3 gives:

9 points.

Because 3 is selected:
2 and 4 cannot be selected.

Choosing 2 and 4 gives:

4 + 4 = 8 points.

Therefore:

Maximum = 9


====================================================================
COMPLEXITY SUMMARY
====================================================================

Let:

n = nums.length
M = maximum value in nums


PREPROCESSING:

Finding maximum:
O(n)

Building points array:
O(n)

Initializing points array:
O(M)

Total preprocessing:
O(n + M)


1. PURE RECURSION

DP Time:
O(2^M) as a loose upper bound.

Preprocessing:
O(n + M)

Total Time:
O(n + M + 2^M)

Space:
O(M) recursion stack
O(M) points array

Total Auxiliary Space:
O(M)


2. MEMOIZATION

DP Time:
O(M)

Preprocessing:
O(n + M)

Total Time:
O(n + M)

Space:
O(M) memo array
O(M) recursion stack
O(M) points array

Total Auxiliary Space:
O(M)


3. TABULATION

DP Time:
O(M)

Preprocessing:
O(n + M)

Total Time:
O(n + M)

Space:
O(M) points array
O(M) DP array

Total Auxiliary Space:
O(M)


4. SPACE-OPTIMIZED DP

DP Time:
O(M)

Preprocessing:
O(n + M)

Total Time:
O(n + M)

DP Space:
O(1)

Points Array:
O(M)

Total Auxiliary Space:
O(M)


5. CLASSIC HOUSE ROBBER TABULATION

DP Time:
O(M)

Preprocessing:
O(n + M)

Total Time:
O(n + M)

Space:
O(M) points array
O(M) DP array

Total Auxiliary Space:
O(M)


====================================================================
INTERVIEW TAKEAWAYS
====================================================================

1. Do not process duplicate numbers independently.

   Aggregate them into:
       points[x] = x * frequency[x]


2. Choosing x forbids x - 1 and x + 1.

   This creates the same adjacency restriction as House Robber.


3. The fundamental recurrence is:

       dp[x] = max(
           points[x] + dp[x + 2],
           dp[x + 1]
       )


4. The backward DP state means:

       dp[x] = best answer from x onward


5. The forward DP state means:

       dp[x] = best answer using values up to x


6. The backward recurrence uses x + 2 when taking x.

   The forward recurrence uses x - 2 when taking x.

   Both are the same DP viewed from opposite directions.


7. Given the constraint nums[i] <= 10^4,
   an array indexed by values is efficient.


8. If the maximum value were extremely large but only a few
   distinct numbers existed, allocating an array up to maxValue
   could become wasteful.

   In that situation, sorting distinct values and using a
   gap-aware DP or TreeMap would be a better alternative.


9. The recommended interview solution is:

       Frequency aggregation
       +
       House Robber space-optimized DP


10. Complexity:

       Time  = O(n + M)
       Space = O(M)

   where M is the maximum number in nums.
====================================================================
*/
















































import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

class DeleteAndEarn {
    public int deleteAndEarn2(int[] nums) {
        SortedMap<Integer, Integer> numMap = new TreeMap<Integer, Integer>();
        for (int i = 0; i < nums.length; i++) {
            numMap.put(nums[i], numMap.getOrDefault(nums[i], 0) + nums[i]);
        }

        Integer maxNum = numMap.lastKey();
        int[] dp = new int[maxNum + 3];
        dp[maxNum + 1] = 0;
        dp[maxNum + 2] = 0;
        for (int i = maxNum; i >= 0; i--) {
            dp[i] = Math.max(numMap.getOrDefault(i, 0) + dp[i + 2], dp[i + 1]);
        }
        return dp[0];
    }

    public int deleteAndEarn1(int[] nums) {
        SortedMap<Integer, Integer> numMap = new TreeMap<Integer, Integer>();
        for (int i = 0; i < nums.length; i++) {
            numMap.put(nums[i], numMap.getOrDefault(nums[i], 0) + nums[i]);
        }

        Integer maxNum = numMap.lastKey();
        int last1 = 0;
        int last2 = 0;
        int current = 0;
        for (int i = maxNum; i >= 0; i--) {
            current = Math.max(numMap.getOrDefault(i, 0) + last2, last1);
            last2 = last1;
            last1 = current;
        }
        return current;
    }

    public int deleteAndEarn3(int[] nums) {
        SortedMap<Integer, Integer> numMap = new TreeMap<Integer, Integer>();
        for (int num : nums) {
            // numMap.put(num, numMap.getOrDefault(num, 0) + num);
            numMap.merge(num, num, Integer::sum);
        }

        int prevKey = -1, take = 0, skip = 0;
        for (int key : numMap.keySet()) {
            if (key == prevKey + 1) {
                int newTake = skip + numMap.get(key);
                int newSkip = Math.max(take, skip);
                take = newTake;
                skip = newSkip;
            } else {
                int prevMax = Math.max(skip, take);
                take = prevMax + numMap.get(key);
                skip = prevMax;
            }
            prevKey = key;
        }
        return Math.max(take, skip);
    }

    public int deleteAndEarn(int[] nums) {
        int maxNum = Integer.MIN_VALUE;
        for (int num : nums) {
            maxNum = Math.max(maxNum, num);
        }

        int[] points = new int[maxNum + 1];
        for (int num : nums) {
            points[num] += num;
        }

        int take = 0, skip = 0, newTake = 0;
        for (int i = 0; i <= maxNum; i++) {
            newTake = skip + points[i];
            skip = Math.max(take, skip);
            take = newTake;
        }

        return Math.max(take, skip);
    }

    public int deleteAndEarn5(int[] nums) {
        if (nums.length == 0)
            return 0;

        int max = 0;
        for (int num : nums) {
            max = Math.max(max, num);
        }

        int[] points = new int[max + 1];
        for (int num : nums) {
            points[num] += num;
        }

        int[] dp = new int[max + 1];
        dp[0] = points[0];
        dp[1] = Math.max(points[0], points[1]);

        for (int i = 2; i <= max; i++) {
            dp[i] = Math.max(dp[i - 1], dp[i - 2] + points[i]);
        }

        return dp[max];
    }

    public int deleteAndEarn6(int[] nums) {
        if (nums.length == 0)
            return 0;

        int max = 0;
        for (int num : nums) {
            max = Math.max(max, num);
        }

        int[] points = new int[max + 1];
        for (int num : nums) {
            points[num] += num;
        }

        int prev2 = points[0], prev1 = Math.max(points[0], points[1]);
        for (int i = 2; i <= max; i++) {
            int curr = Math.max(prev1, prev2 + points[i]);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

}
// newTake -> 0+0=0 -> 0 -> 0+2=2 -> 0+3=3 -> 2+4=6
// newSkip -> 0,0=0 -> 0 -> 0 -> 2,0=2 -> 3,2=3
// take -> 0 -> 0 -> 2 -> 3 -> 6
// skip -> 0 -> 0 -> 0 -> 2 -> 3

// [2,2,3,3,3,4]
// [2:4,3:9,4:1]
// newTake -> 0 -> 0 -> 0+4=4 -> 0+9=9 -> 4+4=8
// skip -> 0 -> 0 -> 0,0=0 -> 0,4=4 -> 9
// take -> 0 -> 0 -> 4 -> 9 -> 8

// [8,10,4,9,1,3,5,9,4,10] -> 37
// [1:1,2:0,3:3,4:8,5:5,6:0,7:0,8:8,9:18,10:20]
// newTake -> 0 -> 0+1=1 -> 0+0=0 -> 1+3=4 -> 1+8=9 -> 4+5=9 -> 9+0=9 -> 9+0=9
// -> 9+8=17 -> 9+18=27 -> 17+20=37
// skip -> 0 -> 0 -> 1 -> 1 -> 4 -> 9 -> 9 -> 9 -> 9 -> 17 -> 27
// take -> 0 -> 1 -> 0 -> 4 -> 9 -> 9 -> 9 -> 9 -> 17 -> 27 -> 37
