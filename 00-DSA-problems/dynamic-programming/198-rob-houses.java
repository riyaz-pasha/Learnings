import java.util.Arrays;

public class HouseRobber {

    /*
     * ============================================================
     * PROBLEM: HOUSE ROBBER
     * LEETCODE 198
     * ============================================================
     *
     * We are given an array nums[] where nums[i] represents
     * the money available in house i.
     *
     * We cannot rob two adjacent houses.
     *
     * Goal:
     *     Maximize the total amount of money robbed.
     *
     * CORE DECISION:
     *
     * At every house, we have two choices:
     *
     *     1. ROB the current house.
     *     2. SKIP the current house.
     *
     * If we rob house i:
     *
     *     We cannot rob house i + 1.
     *     So our next decision happens at i + 2.
     *
     * If we skip house i:
     *
     *     We can decide whether to rob house i + 1.
     *
     * This creates overlapping subproblems and optimal
     * substructure, making it a Dynamic Programming problem.
     */


    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * STATE:
     *
     * robFrom(index)
     *
     * Returns the maximum amount of money we can rob
     * starting from house index and continuing to the end.
     *
     *
     * CHOICE 1: ROB
     *
     * If we rob house index:
     *
     *     We earn nums[index].
     *
     *     We cannot rob the adjacent house index + 1.
     *
     *     Therefore, our next decision happens at index + 2.
     *
     *     rob = nums[index] + robFrom(index + 2)
     *
     *
     * CHOICE 2: SKIP
     *
     * If we skip house index:
     *
     *     We earn nothing from this house.
     *
     *     We can consider the next house.
     *
     *     skip = robFrom(index + 1)
     *
     *
     * TRANSITION:
     *
     *     robFrom(index) = max(rob, skip)
     *
     *
     * BASE CASE:
     *
     * If index >= n:
     *
     *     We have no houses left.
     *
     *     Therefore, maximum additional money = 0.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(2^n) approximately.
     *
     * Each state may recursively explore two choices.
     * Many states are calculated repeatedly.
     *
     * SPACE COMPLEXITY:
     *
     * O(n) recursion stack.
     *
     * This approach is useful for understanding the decisions,
     * but not suitable for larger inputs.
     */
    public static int robRecursive(int[] nums) {

        return robFromRecursive(nums, 0);
    }

    private static int robFromRecursive(
            int[] nums,
            int index) {

        int n = nums.length;

        // No houses remain.
        if (index >= n) {
            return 0;
        }

        // --------------------------------------------------------
        // CHOICE 1: ROB THE CURRENT HOUSE
        // --------------------------------------------------------

        // Earn the money in the current house.
        //
        // Since adjacent houses cannot be robbed,
        // continue from index + 2.
        int rob =
                nums[index]
                + robFromRecursive(nums, index + 2);


        // --------------------------------------------------------
        // CHOICE 2: SKIP THE CURRENT HOUSE
        // --------------------------------------------------------

        // Do not rob this house.
        //
        // We are free to consider the next house.
        int skip =
                robFromRecursive(nums, index + 1);


        // Choose the decision producing maximum money.
        return Math.max(rob, skip);
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (MEMOIZATION)
     * ============================================================
     *
     * OBSERVATION:
     *
     * The recursive solution repeatedly calculates the same
     * robFrom(index) states.
     *
     * For example:
     *
     * robFrom(0)
     *     -> robFrom(1)
     *     -> robFrom(2)
     *     -> robFrom(3)
     *
     * robFrom(1) may calculate robFrom(2) again.
     *
     * But robFrom(index) always has the same answer because
     * the remaining houses and rules are unchanged.
     *
     * Therefore, we cache the result.
     *
     *
     * STATE:
     *
     * memo[index] = maximum money obtainable starting
     *               from house index.
     *
     *
     * INITIALIZATION:
     *
     * memo[index] = -1
     *
     * Since nums[i] >= 0, the optimal answer cannot be negative.
     *
     * Therefore, -1 safely indicates an uncomputed state.
     *
     *
     * TRANSITION:
     *
     * rob  = nums[index] + memo[index + 2]
     * skip = memo[index + 1]
     *
     * memo[index] = max(rob, skip)
     *
     *
     * TIME COMPLEXITY:
     *
     * O(n)
     *
     * Each index is calculated at most once.
     *
     * SPACE COMPLEXITY:
     *
     * O(n) memoization array
     * O(n) recursion stack
     */
    public static int robMemoization(int[] nums) {

        int n = nums.length;

        // memo[i] stores the best result starting at house i.
        int[] memo = new int[n];

        // -1 means the state has not been calculated yet.
        Arrays.fill(memo, -1);

        return robFromMemoization(nums, 0, memo);
    }

    private static int robFromMemoization(
            int[] nums,
            int index,
            int[] memo) {

        int n = nums.length;

        // No houses remain.
        if (index >= n) {
            return 0;
        }

        // Return the cached result if available.
        if (memo[index] != -1) {
            return memo[index];
        }

        // --------------------------------------------------------
        // CHOICE 1: ROB
        // --------------------------------------------------------

        // Rob the current house.
        // Continue from index + 2 to avoid adjacent robbery.
        int rob =
                nums[index]
                + robFromMemoization(
                        nums,
                        index + 2,
                        memo
                );


        // --------------------------------------------------------
        // CHOICE 2: SKIP
        // --------------------------------------------------------

        // Skip the current house.
        // Continue from the next house.
        int skip =
                robFromMemoization(
                        nums,
                        index + 1,
                        memo
                );


        // Store the best result for this state.
        memo[index] = Math.max(rob, skip);

        return memo[index];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * Instead of solving the problem recursively from index 0,
     * we calculate smaller subproblems first.
     *
     * We process houses from left to right.
     *
     *
     * STATE:
     *
     * dp[i] = maximum money obtainable from houses
     *         0 through i.
     *
     * This state represents the BEST result among all possible
     * choices for the prefix ending at house i.
     *
     *
     * CHOICE 1: ROB HOUSE i
     *
     * If we rob house i:
     *
     *     We earn nums[i].
     *
     *     We cannot rob house i - 1.
     *
     *     Therefore, the best result from earlier houses
     *     is dp[i - 2].
     *
     *     rob = nums[i] + dp[i - 2]
     *
     *
     * CHOICE 2: SKIP HOUSE i
     *
     * If we skip house i:
     *
     *     The best result remains the best result
     *     from houses 0 through i - 1.
     *
     *     skip = dp[i - 1]
     *
     *
     * TRANSITION:
     *
     *     dp[i] = max(nums[i] + dp[i - 2], dp[i - 1])
     *
     *
     * BASE CASES:
     *
     * dp[0] = nums[0]
     *
     * Only the first house is available.
     *
     * dp[1] = max(nums[0], nums[1])
     *
     * With two adjacent houses, we can rob only one.
     *
     *
     * WHY START FROM i = 2?
     *
     * The recurrence accesses dp[i - 1] and dp[i - 2].
     *
     * Both values are available after initializing dp[0]
     * and dp[1].
     *
     *
     * TIME COMPLEXITY:
     *
     * O(n)
     *
     * SPACE COMPLEXITY:
     *
     * O(n)
     */
    public static int robTabulation(int[] nums) {

        int n = nums.length;

        // The problem guarantees n >= 1.
        if (n == 1) {
            return nums[0];
        }

        int[] dp = new int[n];

        // Base case:
        // If only house 0 is available, rob it.
        dp[0] = nums[0];

        // Base case:
        // For two adjacent houses, rob the richer one.
        dp[1] = Math.max(nums[0], nums[1]);

        // Calculate the optimal result for every prefix.
        for (int i = 2; i < n; i++) {

            // ----------------------------------------------------
            // CHOICE 1: ROB HOUSE i
            // ----------------------------------------------------

            // If we rob house i, we cannot rob i - 1.
            //
            // Therefore, we combine nums[i] with the best
            // result ending at least two positions earlier.
            int rob =
                    nums[i] + dp[i - 2];


            // ----------------------------------------------------
            // CHOICE 2: SKIP HOUSE i
            // ----------------------------------------------------

            // If we skip house i, we retain the best result
            // from the previous prefix.
            int skip =
                    dp[i - 1];


            // Store the better decision.
            dp[i] = Math.max(rob, skip);
        }

        // Best result from the entire array.
        return dp[n - 1];
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP
     * ============================================================
     *
     * OBSERVATION:
     *
     * The tabulation recurrence is:
     *
     *     dp[i] = max(nums[i] + dp[i - 2], dp[i - 1])
     *
     * To calculate dp[i], we only need:
     *
     *     dp[i - 1]
     *     dp[i - 2]
     *
     * We do not need the entire DP array.
     *
     *
     * VARIABLES:
     *
     * twoHousesBack:
     *     dp[i - 2]
     *
     * oneHouseBack:
     *     dp[i - 1]
     *
     * current:
     *     dp[i]
     *
     *
     * TRANSITION:
     *
     *     rob = nums[i] + twoHousesBack
     *
     *     skip = oneHouseBack
     *
     *     current = max(rob, skip)
     *
     *
     * UPDATE:
     *
     * After calculating current:
     *
     *     twoHousesBack = oneHouseBack
     *
     *     oneHouseBack = current
     *
     * This prepares the variables for the next house.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(n)
     *
     * SPACE COMPLEXITY:
     *
     * O(1)
     *
     * This is the optimal practical solution.
     */
    public static int robSpaceOptimized(int[] nums) {

        int n = nums.length;

        // Only one house exists.
        // Robbing it gives the maximum possible result.
        if (n == 1) {
            return nums[0];
        }

        // Best result when considering only house 0.
        int twoHousesBack = nums[0];

        // Best result when considering houses 0 and 1.
        int oneHouseBack =
                Math.max(nums[0], nums[1]);

        // Start calculating from house 2.
        for (int i = 2; i < n; i++) {

            // ----------------------------------------------------
            // CHOICE 1: ROB HOUSE i
            // ----------------------------------------------------

            // If we rob house i, we cannot rob house i - 1.
            //
            // So we combine today's money with the optimal
            // result from two houses back.
            int rob =
                    nums[i] + twoHousesBack;


            // ----------------------------------------------------
            // CHOICE 2: SKIP HOUSE i
            // ----------------------------------------------------

            // If we skip house i, we retain the best result
            // from the previous house.
            int skip =
                    oneHouseBack;


            // Best result considering houses 0 through i.
            int current =
                    Math.max(rob, skip);


            // ----------------------------------------------------
            // SHIFT THE DP WINDOW
            // ----------------------------------------------------

            // Previous dp[i - 1] becomes dp[i - 2]
            // for the next iteration.
            twoHousesBack = oneHouseBack;

            // Current dp[i] becomes dp[i - 1]
            // for the next iteration.
            oneHouseBack = current;
        }

        // oneHouseBack contains the optimal result
        // for the entire array.
        return oneHouseBack;
    }


    /*
     * ============================================================
     * MAIN METHOD: TEST ALL APPROACHES
     * ============================================================
     */
    public static void main(String[] args) {

        int[] nums1 = {1, 2, 3, 1};

        int[] nums2 = {2, 7, 9, 3, 1};

        int[] nums3 = {2};

        System.out.println("Example 1: [1, 2, 3, 1]");

        System.out.println(
                "Recursion      : "
                + robRecursive(nums1)
        );

        System.out.println(
                "Memoization    : "
                + robMemoization(nums1)
        );

        System.out.println(
                "Tabulation     : "
                + robTabulation(nums1)
        );

        System.out.println(
                "Space Optimized: "
                + robSpaceOptimized(nums1)
        );

        System.out.println();

        System.out.println("Example 2: [2, 7, 9, 3, 1]");

        System.out.println(
                "Recursion      : "
                + robRecursive(nums2)
        );

        System.out.println(
                "Memoization    : "
                + robMemoization(nums2)
        );

        System.out.println(
                "Tabulation     : "
                + robTabulation(nums2)
        );

        System.out.println(
                "Space Optimized: "
                + robSpaceOptimized(nums2)
        );

        System.out.println();

        System.out.println("Example 3: [2]");

        System.out.println(
                "Space Optimized: "
                + robSpaceOptimized(nums3)
        );
    }
}
















































class RobHouses {
    // O(n) time and space
    public int rob2(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n + 2];
        dp[n] = 0;
        dp[n + 1] = 0;
        for (int i = n - 1; i >= 0; i--) {
            dp[i] = Math.max(dp[i + 1], dp[i + 2] + nums[i]);
        }
        return dp[0];
    }

    public int rob3(int[] nums) {
        int n = nums.length;
        if (n == 0)
            return 0;
        if (n == 1)
            return nums[0];
        if (n == 2)
            return Math.max(nums[0], nums[1]);

        int[] dp = new int[n];
        dp[0] = nums[0];
        dp[1] = Math.max(nums[0], nums[1]);

        for (int i = 2; i < n; i++) {
            dp[i] = Math.max(dp[i - 1], nums[i] + dp[i - 2]);
        }

        return dp[n - 1];
    }

    // O(n) time and O(1) space
    public int rob(int[] nums) {
        int n = nums.length;
        int prev1 = 0;
        int prev2 = 0;
        int temp = 0;
        for (int i = n - 1; i >= 0; i--) {
            temp = Math.max(prev1, prev2 + nums[i]);
            prev2 = prev1;
            prev1 = temp;
        }
        return prev1;
    }

    public int rob4(int[] nums) {
        int n = nums.length;
        if (n == 0)
            return 0;
        if (n == 1)
            return nums[0];
        int prev1 = Math.max(nums[0], nums[1]);
        int prev2 = nums[0];

        for (int i = 2; i < n; i++) {
            int curr = Math.max(prev1, nums[i] + prev2);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    public int robRecursive(int[] nums) {
        return robRecursive(nums, nums.length - 1);
    }

    private int robRecursive(int[] nums, int i) {
        if (i < 0)
            return 0;
        return Math.max(nums[i] + robRecursive(nums, i - 2), robRecursive(nums, i - 1));
    }
}
