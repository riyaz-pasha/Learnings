import java.util.Arrays;

public class CoinChangeWays {

    /*
     * LeetCode 518: Coin Change II
     *
     * Goal:
     * Count the number of combinations that make up amount.
     *
     * Each coin denomination can be used unlimited times.
     *
     * IMPORTANT:
     * Order does NOT matter.
     *
     * [1, 2] and [2, 1] are considered the same combination.
     *
     * Approaches:
     * 1. Pure Recursion
     * 2. Top-Down DP (Memoization)
     * 3. Bottom-Up DP (2D Tabulation)
     * 4. Bottom-Up DP (1D Space Optimization)
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public int changeRecursion(int amount, int[] coins) {

        return helperRecursion(amount, coins, 0);
    }

    /*
     * State:
     *
     * helperRecursion(remainingAmount, coins, index)
     *
     * Returns the number of combinations to construct
     * remainingAmount using coins[index ... end].
     *
     * At every coin:
     *
     * 1. Skip the current coin.
     * 2. Take the current coin and stay at the same index.
     *
     * Staying at the same index allows unlimited reuse.
     *
     * Moving forward when skipping ensures that we never
     * revisit a previously skipped coin.
     */

    private int helperRecursion(
            int amount,
            int[] coins,
            int index) {

        // Exactly constructed the target amount.
        //
        // There is one valid way to construct zero:
        // choose nothing more.
        //
        // This is not zero ways.
        // It represents one completed combination.
        if (amount == 0) {
            return 1;
        }

        // The amount became negative, so this path is invalid.
        if (amount < 0) {
            return 0;
        }

        // No coin denominations remain.
        // We cannot construct a positive remaining amount.
        if (index == coins.length) {
            return 0;
        }

        // OPTION 1: SKIP THE CURRENT COIN
        //
        // We do not use coins[index].
        // Move to the next denomination.
        int waysWithoutCurrent = helperRecursion(
                amount,
                coins,
                index + 1
        );

        // OPTION 2: TAKE THE CURRENT COIN
        //
        // Reduce the remaining amount by the current coin.
        //
        // IMPORTANT:
        // Keep the same index because we can reuse this coin.
        int waysWithCurrent = helperRecursion(
                amount - coins[index],
                coins,
                index
        );

        // The two choices represent disjoint sets of combinations.
        // Therefore, add their counts.
        return waysWithoutCurrent + waysWithCurrent;
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // ============================================================

    public int changeMemoization(int amount, int[] coins) {

        /*
         * memo[remainingAmount][index]
         *
         * Stores the number of combinations to construct
         * remainingAmount using coins[index ... end].
         *
         * -1 means not calculated yet.
         */

        int[][] memo = new int[amount + 1][coins.length + 1];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return helperMemoized(amount, coins, 0, memo);
    }

    private int helperMemoized(
            int amount,
            int[] coins,
            int index,
            int[][] memo) {

        // One completed combination.
        if (amount == 0) {
            return 1;
        }

        // Invalid amount.
        if (amount < 0) {
            return 0;
        }

        // No denominations remain.
        if (index == coins.length) {
            return 0;
        }

        // Return the cached answer if this state was solved before.
        if (memo[amount][index] != -1) {
            return memo[amount][index];
        }

        // OPTION 1: SKIP CURRENT COIN
        //
        // Move to the next denomination.
        int waysWithoutCurrent = helperMemoized(
                amount,
                coins,
                index + 1,
                memo
        );

        // OPTION 2: TAKE CURRENT COIN
        //
        // Use the current denomination and remain at the same index.
        int waysWithCurrent = 0;

        if (amount >= coins[index]) {

            waysWithCurrent = helperMemoized(
                    amount - coins[index],
                    coins,
                    index,
                    memo
            );
        }

        // Store the answer for this state.
        memo[amount][index] =
                waysWithoutCurrent + waysWithCurrent;

        return memo[amount][index];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP (2D TABULATION)
    // ============================================================

    public int changeTabulation(int amount, int[] coins) {

        /*
         * dp[index][sum]
         *
         * Represents:
         *
         * Number of combinations to construct sum
         * using coins[index ... end].
         *
         * This state follows the recursive definition directly.
         */

        int[][] dp = new int[coins.length + 1][amount + 1];

        /*
         * BASE CASE:
         *
         * dp[index][0] = 1
         *
         * For every coin index, there is exactly one way
         * to construct amount 0:
         *
         * Choose nothing.
         */

        for (int index = 0; index <= coins.length; index++) {
            dp[index][0] = 1;
        }

        /*
         * When no coins remain:
         *
         * dp[coins.length][sum] = 0 for sum > 0
         *
         * This is already handled by Java's default
         * initialization of the DP array to zero.
         */

        // Process coins from last to first.
        for (int index = coins.length - 1; index >= 0; index--) {

            int coin = coins[index];

            // Solve every amount from 1 to target.
            for (int sum = 1; sum <= amount; sum++) {

                // OPTION 1: SKIP CURRENT COIN
                //
                // Move to the next denomination.
                int waysWithoutCurrent = dp[index + 1][sum];

                // OPTION 2: TAKE CURRENT COIN
                //
                // If we take the current coin:
                //
                // We reduce the amount by coin.
                //
                // We stay at the same index because
                // the denomination can be reused.
                int waysWithCurrent = 0;

                if (sum >= coin) {
                    waysWithCurrent = dp[index][sum - coin];
                }

                // Total combinations = skip + take.
                dp[index][sum] =
                        waysWithoutCurrent + waysWithCurrent;
            }
        }

        // We can use any denomination starting from index 0.
        return dp[0][amount];
    }


    // ============================================================
    // APPROACH 4: BOTTOM-UP DP (1D SPACE OPTIMIZATION)
    // ============================================================

    public int changeSpaceOptimized(int amount, int[] coins) {

        /*
         * dp[sum]
         *
         * Represents the number of combinations to construct sum
         * using the coin denominations processed so far.
         */

        int[] dp = new int[amount + 1];

        // One way to construct amount 0:
        // choose nothing.
        dp[0] = 1;

        /*
         * OUTER LOOP: COINS
         *
         * Process one denomination at a time.
         *
         * This ensures that we count combinations rather
         * than permutations.
         */

        for (int coin : coins) {

            /*
             * INNER LOOP: AMOUNTS IN ASCENDING ORDER
             *
             * We start at coin because smaller amounts
             * cannot use this denomination.
             *
             * ASCENDING order allows unlimited reuse.
             *
             * dp[sum - coin] may already contain combinations
             * that use the current coin.
             *
             * We can extend those combinations by adding
             * another copy of the same coin.
             */

            for (int sum = coin; sum <= amount; sum++) {

                /*
                 * Every combination that constructs sum - coin
                 * can be extended by appending this coin.
                 *
                 * Therefore, add those combinations to dp[sum].
                 *
                 * dp[sum] already contains combinations that
                 * do not use the current coin.
                 */

                dp[sum] += dp[sum - coin];
            }
        }

        return dp[amount];
    }


    // ============================================================
    // MAIN METHOD
    // ============================================================

    public static void main(String[] args) {

        CoinChangeWays solution = new CoinChangeWays();

        int amount = 5;
        int[] coins = {1, 2, 5};

        System.out.println(
                "Recursion: " +
                solution.changeRecursion(amount, coins)
        );

        System.out.println(
                "Memoization: " +
                solution.changeMemoization(amount, coins)
        );

        System.out.println(
                "Tabulation: " +
                solution.changeTabulation(amount, coins)
        );

        System.out.println(
                "Space Optimized: " +
                solution.changeSpaceOptimized(amount, coins)
        );

        // Expected output:
        //
        // Recursion: 4
        // Memoization: 4
        // Tabulation: 4
        // Space Optimized: 4
    }
}

















































import java.util.Arrays;

class CoinChangeWays {

    public int change(int amount, int[] coins) {
        int[][] memo = new int[amount + 1][coins.length + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return helper(amount, coins, 0, memo);
    }

    private int helper(int amount, int[] coins, int index, int[][] memo) {
        if (amount == 0) {
            return 1; // Found one valid combination
        }
        if (amount < 0 || index == coins.length) {
            return 0; // Invalid combination
        }
        if (memo[amount][index] != -1) {
            return memo[amount][index];
        }

        // Option 1: Don't use the current coin at index
        int waysWithoutCurrent = helper(amount, coins, index + 1, memo);

        // Option 2: Use the current coin at index (if possible)
        int waysWithCurrent = 0;
        if (amount >= coins[index]) {
            waysWithCurrent = helper(amount - coins[index], coins, index, memo);
        }

        return memo[amount][index] = waysWithoutCurrent + waysWithCurrent;
    }

}

class CoinChangeWays2 {

    // Time Complexity: O(amount × coins.length)
    // Space Complexity: O(amount)
    public int change(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;

        for (int coin : coins) {
            for (int i = coin; i <= amount; i++) {
                dp[i] += dp[i - coin];
            }
        }
        return dp[amount];
    }

    // Tracing for amount = 5, coins = {1, 2, 5}:

    // Initial dp array: [1, 0, 0, 0, 0, 0]

    // Iterating through coins:

    // coin = 1:
    // i = 1: dp[1] += dp[1 - 1] = dp[0] = 1. dp[1] = 1.
    // (Combinations for amount 1: {1})
    // i = 2: dp[2] += dp[2 - 1] = dp[1] = 1. dp[2] = 1.
    // (Combinations for amount 2 using only coin 1: {1,1})
    // i = 3: dp[3] += dp[3 - 1] = dp[2] = 1. dp[3] = 1.
    // (Combinations for amount 3 using only coin 1: {1,1,1})
    // i = 4: dp[4] += dp[4 - 1] = dp[3] = 1. dp[4] = 1.
    // (Combinations for amount 4 using only coin 1: {1,1,1,1})
    // i = 5: dp[5] += dp[5 - 1] = dp[4] = 1. dp[5] = 1.
    // (Combinations for amount 5 using only coin 1: {1,1,1,1,1})
    // dp array after coin 1: [1, 1, 1, 1, 1, 1]

    // coin = 2:
    // i = 2: dp[2] += dp[2 - 2] = dp[0] = 1. dp[2] = 1 (old value) + 1 = 2.
    // (Combinations for amount 2: {1,1}, {2})
    // i = 3: dp[3] += dp[3 - 2] = dp[1] = 1. dp[3] = 1 (old value) + 1 = 2.
    // (Combinations for amount 3: {1,1,1}, {1,2})
    // i = 4: dp[4] += dp[4 - 2] = dp[2] = 2. dp[4] = 1 (old value) + 2 = 3.
    // (Combinations for amount 4: {1,1,1,1}, {1,1,2}, {2,2})
    // i = 5: dp[5] += dp[5 - 2] = dp[3] = 2. dp[5] = 1 (old value) + 2 = 3.
    // (Combinations for amount 5: {1,1,1,1,1}, {1,1,1,2}, {1,2,2})
    // dp array after coin 2: [1, 1, 2, 2, 3, 3]

    // coin = 5:
    // i = 5: dp[5] += dp[5 - 5] = dp[0] = 1. dp[5] = 3 (old value) + 1 = 4.
    // (Combinations for amount 5: {1,1,1,1,1}, {1,1,1,2}, {1,2,2}, {5})
    // dp array after coin 5: [1, 1, 2, 2, 3, 4]

}
