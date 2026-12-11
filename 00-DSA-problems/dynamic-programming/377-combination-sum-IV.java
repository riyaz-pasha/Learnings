import java.util.Arrays;

public class CombinationSumIV {

    /*
     * LeetCode 377: Combination Sum IV
     *
     * Given distinct positive integers nums and target,
     * count the number of ordered sequences whose sum equals target.
     *
     * IMPORTANT:
     * [1, 2] and [2, 1] are considered different sequences.
     *
     * Approaches:
     * 1. Pure Recursion
     * 2. Top-Down DP (Memoization)
     * 3. Bottom-Up DP (Tabulation)
     *
     * Time Complexity:
     *   Recursion: Exponential
     *   Memoization: O(target * nums.length)
     *   Tabulation: O(target * nums.length)
     *
     * Space Complexity:
     *   Recursion: O(target) stack in the worst case
     *   Memoization: O(target) cache + recursion stack
     *   Tabulation: O(target)
     */

    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public static int combinationSum4Recursion(int[] nums, int target) {

        return countWaysRecursive(nums, target);
    }

    /*
     * State:
     *
     * countWaysRecursive(remainingTarget)
     *
     * Returns the number of ordered sequences that sum to
     * remainingTarget.
     *
     * At each recursive step, we choose the NEXT number in
     * the sequence.
     *
     * Because we can choose any number at every step,
     * different orderings are naturally counted separately.
     */

    private static int countWaysRecursive(int[] nums, int remainingTarget) {

        // Base case:
        // There is exactly one way to construct sum 0:
        // choose nothing (the empty sequence).
        //
        // This contributes one valid way when the previous
        // choices have exactly reached the target.
        if (remainingTarget == 0) {
            return 1;
        }

        // We cannot construct a negative remaining sum because
        // all nums values are positive.
        if (remainingTarget < 0) {
            return 0;
        }

        int totalWays = 0;

        // Try every number as the next element of the sequence.
        for (int num : nums) {

            // Choose num and recursively construct the remaining sum.
            //
            // Example:
            // remainingTarget = 4, num = 1
            // We need to construct the remaining sum 3.
            totalWays += countWaysRecursive(nums, remainingTarget - num);
        }

        return totalWays;
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // ============================================================

    public static int combinationSum4Memoization(int[] nums, int target) {

        // memo[sum] stores the number of ways to construct sum.
        //
        // -1 means the state has not yet been calculated.
        int[] memo = new int[target + 1];

        Arrays.fill(memo, -1);

        // There is one way to construct sum 0: the empty sequence.
        memo[0] = 1;

        return countWaysMemoized(nums, target, memo);
    }

    private static int countWaysMemoized(
            int[] nums,
            int remainingTarget,
            int[] memo) {

        // We have reached the target exactly.
        if (remainingTarget == 0) {
            return 1;
        }

        // Positive numbers cannot construct a negative sum.
        if (remainingTarget < 0) {
            return 0;
        }

        // If this state has already been calculated,
        // return the cached result instead of recalculating it.
        if (memo[remainingTarget] != -1) {
            return memo[remainingTarget];
        }

        int totalWays = 0;

        // Try each possible next number in the sequence.
        for (int num : nums) {

            // Count the sequences that complete the remaining sum.
            totalWays += countWaysMemoized(
                    nums,
                    remainingTarget - num,
                    memo
            );
        }

        // Store the result so this remainingTarget is solved once.
        memo[remainingTarget] = totalWays;

        return totalWays;
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // ============================================================

    public static int combinationSum4Tabulation(int[] nums, int target) {

        /*
         * dp[sum] represents:
         *
         * The number of ORDERED sequences that sum to 'sum'.
         *
         * We calculate dp[0], dp[1], dp[2] ... dp[target].
         */

        int[] dp = new int[target + 1];

        // One way to construct sum 0:
        // choose no numbers.
        dp[0] = 1;

        // Outer loop: choose the sum that we are currently solving.
        //
        // We solve smaller sums first because dp[sum - num]
        // must already be calculated.
        for (int sum = 1; sum <= target; sum++) {

            // Inner loop: try every possible LAST number
            // of a sequence whose total is 'sum'.
            for (int num : nums) {

                // We cannot use num if it is larger than sum.
                if (num <= sum) {

                    /*
                     * Suppose:
                     * sum = 4
                     * num = 2
                     *
                     * Every sequence that constructs sum 2 can
                     * be extended by appending 2 to construct sum 4.
                     *
                     * dp[2] = 2:
                     *   [1, 1]
                     *   [2]
                     *
                     * Append 2:
                     *   [1, 1, 2]
                     *   [2, 2]
                     *
                     * These are two distinct sequences.
                     *
                     * Therefore:
                     * dp[4] += dp[2]
                     */
                    dp[sum] += dp[sum - num];
                }
            }
        }

        return dp[target];
    }


    // ============================================================
    // MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        int[] nums = {1, 2, 3};
        int target = 4;

        System.out.println(
                "Recursion: " +
                combinationSum4Recursion(nums, target)
        );

        System.out.println(
                "Memoization: " +
                combinationSum4Memoization(nums, target)
        );

        System.out.println(
                "Tabulation: " +
                combinationSum4Tabulation(nums, target)
        );

        // Expected output:
        //
        // Recursion: 7
        // Memoization: 7
        // Tabulation: 7
    }
}
















































import java.util.Arrays;

// Given an array of distinct integers nums and a target integer target, 
// return the number of possible combinations that add up to target.

class CombinationSumIV {

    // Time: O(target × nums.length)
    // Space: O(target) for memoization
    public int combinationSum4(int[] nums, int target) {
        int[] dp = new int[target + 1];
        Arrays.sort(nums);

        // There's exactly 1 way to reach target 0 (use no numbers)
        dp[0] = 1;

        for (int i = 1; i <= target; i++) {
            for (int j = 0; j < nums.length && nums[j] <= i; j++) {
                dp[i] += dp[i - nums[j]];
            }
        }
        return dp[target];
    }

    /*
     * We are given nums = [1, 2, 3], and target = 4.
     * 
     * We use a dp array where dp[i] represents the number of combinations to make
     * sum i.
     * Initialize dp[0] = 1 because there's one way to make sum 0 — by choosing
     * nothing.
     * 
     * Start computing from dp[1] to dp[4]:
     * 
     * ------------------------------------------------
     * i = 1:
     * Try num = 1: 1 - 1 = 0 → dp[1] += dp[0] → dp[1] = 1
     * Try num = 2: 1 - 2 < 0 → skip
     * Try num = 3: 1 - 3 < 0 → skip
     * Result: dp[1] = 1
     * 
     * ------------------------------------------------
     * i = 2:
     * Try num = 1: 2 - 1 = 1 → dp[2] += dp[1] = 1 → dp[2] = 1
     * Try num = 2: 2 - 2 = 0 → dp[2] += dp[0] = 1 → dp[2] = 2
     * Try num = 3: 2 - 3 < 0 → skip
     * Result: dp[2] = 2
     * 
     * // Combinations for 2: [1,1], [2]
     * 
     * ------------------------------------------------
     * i = 3:
     * Try num = 1: 3 - 1 = 2 → dp[3] += dp[2] = 2 → dp[3] = 2
     * Try num = 2: 3 - 2 = 1 → dp[3] += dp[1] = 1 → dp[3] = 3
     * Try num = 3: 3 - 3 = 0 → dp[3] += dp[0] = 1 → dp[3] = 4
     * Result: dp[3] = 4
     * 
     * // Combinations for 3: [1,1,1], [1,2], [2,1], [3]
     * 
     * ------------------------------------------------
     * i = 4:
     * Try num = 1: 4 - 1 = 3 → dp[4] += dp[3] = 4 → dp[4] = 4
     * Try num = 2: 4 - 2 = 2 → dp[4] += dp[2] = 2 → dp[4] = 6
     * Try num = 3: 4 - 3 = 1 → dp[4] += dp[1] = 1 → dp[4] = 7
     * Result: dp[4] = 7
     * 
     * // Combinations for 4:
     * // [1,1,1,1], [1,1,2], [1,2,1], [2,1,1], [2,2], [1,3], [3,1]
     * 
     * Final Answer: dp[4] = 7
     */

}

class Solution2 {

    public int combinationSumUnique(int[] nums, int target) {
        return backtrack(nums, target, 0);
    }

    private int backtrack(int[] nums, int remain, int start) {
        if (remain == 0)
            return 1;
        if (remain < 0)
            return 0;

        int count = 0;
        for (int i = start; i < nums.length; i++) {
            count += backtrack(nums, remain - nums[i], i); // reuse allowed
        }
        return count;
    }

}

class Solution3 {

    private int[] dp;
    private int[] nums;

    public int combinationSum4(int[] nums, int target) {
        this.nums = nums;
        this.dp = new int[target + 1];
        Arrays.fill(this.dp, -1);
        this.dp[0] = 1;
        Arrays.sort(this.nums); // Optional optimization
        return solve(target);
    }

    private int solve(int remaining) {
        if (remaining < 0) {
            return 0;
        }
        if (dp[remaining] != -1) {
            return dp[remaining];
        }
        int count = 0;
        for (int num : nums) {
            if (remaining >= num) {
                count += solve(remaining - num);
            } else {
                break; // Optimization due to sorted nums
            }
        }
        dp[remaining] = count;
        return count;
    }

}
