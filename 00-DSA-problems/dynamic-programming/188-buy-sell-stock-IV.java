import java.util.Arrays;

public class BuySellStockIV {

    /*
     * ============================================================
     * PROBLEM: BEST TIME TO BUY AND SELL STOCK IV
     * LEETCODE 188
     * ============================================================
     *
     * Given prices[] and at most k transactions:
     *
     * A transaction consists of:
     *     1. Buying one stock.
     *     2. Selling that stock later.
     *
     * We cannot hold multiple stocks simultaneously.
     *
     * Goal:
     *     Maximize total profit using at most k transactions.
     *
     *
     * CORE DP STATE:
     *
     * findProfit(day, hasStock, transactionsRemaining)
     *
     * Returns the maximum future profit obtainable starting
     * from the current day and state.
     *
     * hasStock = 0:
     *     We currently do not own stock.
     *
     * hasStock = 1:
     *     We currently own stock.
     *
     * transactionsRemaining:
     *     Number of additional SELL operations allowed.
     *
     * A transaction is considered completed when we SELL.
     *
     *
     * IMPORTANT:
     *
     * Buying subtracts the purchase price from profit.
     * Selling adds the selling price to profit.
     *
     * Example:
     *
     * Buy at 2:
     *     Profit = -2
     *
     * Sell at 8:
     *     Profit = -2 + 8 = 6
     *
     * Final profit = 6.
     */


    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * STATE:
     *
     * findProfit(day, hasStock, t)
     *
     * We explore all possible choices:
     *
     * If we do not own stock:
     *
     *     BUY:
     *         Pay today's price.
     *         Move to the next day holding stock.
     *
     *     SKIP:
     *         Do nothing.
     *         Move to the next day without stock.
     *
     * If we own stock:
     *
     *     SELL:
     *         Receive today's price.
     *         Complete one transaction.
     *         Move to the next day without stock.
     *
     *     HOLD:
     *         Do nothing.
     *         Move to the next day still holding stock.
     *
     *
     * TRANSITIONS:
     *
     * Not holding stock:
     *
     * buy = -prices[day]
     *       + findProfit(day + 1, 1, t)
     *
     * skip = findProfit(day + 1, 0, t)
     *
     * answer = max(buy, skip)
     *
     *
     * Holding stock:
     *
     * sell = prices[day]
     *        + findProfit(day + 1, 0, t - 1)
     *
     * hold = findProfit(day + 1, 1, t)
     *
     * answer = max(sell, hold)
     *
     *
     * BASE CASE:
     *
     * If we reach the end of the array:
     *     No more profit can be generated.
     *
     * If t == 0:
     *     No more selling transactions are allowed.
     *
     * Return 0.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(2^n) approximately.
     *
     * At each day we explore two choices.
     *
     * SPACE COMPLEXITY:
     *
     * O(n) recursion stack.
     *
     * This approach is useful for understanding the decisions,
     * but it is not efficient for large inputs.
     */
    public static int maxProfitRecursive(
            int k,
            int[] prices) {

        return findProfitRecursive(
                prices,
                0,
                0,
                k
        );
    }

    private static int findProfitRecursive(
            int[] prices,
            int day,
            int hasStock,
            int transactionsRemaining) {

        int n = prices.length;

        // No days remain, so no future profit is possible.
        if (day == n) {
            return 0;
        }

        // No more transactions can be completed.
        if (transactionsRemaining == 0) {
            return 0;
        }

        // --------------------------------------------------------
        // STATE 1: We currently do not own stock.
        // --------------------------------------------------------
        if (hasStock == 0) {

            // BUY:
            // Pay today's price and own stock from tomorrow.
            int buy =
                    -prices[day]
                    + findProfitRecursive(
                            prices,
                            day + 1,
                            1,
                            transactionsRemaining
                    );

            // SKIP:
            // Do nothing and remain without stock.
            int skip =
                    findProfitRecursive(
                            prices,
                            day + 1,
                            0,
                            transactionsRemaining
                    );

            // Choose the better decision.
            return Math.max(buy, skip);
        }

        // --------------------------------------------------------
        // STATE 2: We currently own stock.
        // --------------------------------------------------------

        // SELL:
        // Receive today's price.
        // Selling completes one transaction, so decrement t.
        int sell =
                prices[day]
                + findProfitRecursive(
                        prices,
                        day + 1,
                        0,
                        transactionsRemaining - 1
                );

        // HOLD:
        // Keep the stock and decide again tomorrow.
        int hold =
                findProfitRecursive(
                        prices,
                        day + 1,
                        1,
                        transactionsRemaining
                );

        // Choose the better decision.
        return Math.max(sell, hold);
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (MEMOIZATION)
     * ============================================================
     *
     * Pure recursion calculates the same state repeatedly.
     *
     * A state is uniquely identified by:
     *
     *     day
     *     hasStock
     *     transactionsRemaining
     *
     * Therefore we cache:
     *
     * memo[day][hasStock][t]
     *
     * Meaning:
     *
     *     Maximum future profit starting from day,
     *     with the given holding state and t transactions left.
     *
     *
     * INITIALIZATION:
     *
     * Fill memo with -1.
     *
     * Since prices are positive and our best future profit
     * cannot be negative, -1 can safely represent
     * an uncomputed state.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(n * k)
     *
     * Number of states:
     *
     *     n * 2 * (k + 1)
     *
     * Each state performs constant work.
     *
     * SPACE COMPLEXITY:
     *
     * O(n * k) memo table
     * O(n) recursion stack
     */
    public static int maxProfitMemoization(
            int k,
            int[] prices) {

        int n = prices.length;

        // No prices or no transactions means no profit.
        if (n == 0 || k == 0) {
            return 0;
        }

        int[][][] memo =
                new int[n][2][k + 1];

        // -1 means the state has not been calculated.
        for (int[][] day : memo) {
            Arrays.fill(day[0], -1);
            Arrays.fill(day[1], -1);
        }

        return findProfitMemoization(
                prices,
                0,
                0,
                k,
                memo
        );
    }

    private static int findProfitMemoization(
            int[] prices,
            int day,
            int hasStock,
            int transactionsRemaining,
            int[][][] memo) {

        int n = prices.length;

        // Base case: no days remain.
        if (day == n) {
            return 0;
        }

        // Base case: no transactions remain.
        if (transactionsRemaining == 0) {
            return 0;
        }

        // Return the previously computed answer.
        if (memo[day][hasStock][transactionsRemaining] != -1) {

            return memo[day][hasStock][transactionsRemaining];
        }

        int answer;

        if (hasStock == 0) {

            // BUY: Pay today's price.
            int buy =
                    -prices[day]
                    + findProfitMemoization(
                            prices,
                            day + 1,
                            1,
                            transactionsRemaining,
                            memo
                    );

            // SKIP: Do nothing today.
            int skip =
                    findProfitMemoization(
                            prices,
                            day + 1,
                            0,
                            transactionsRemaining,
                            memo
                    );

            answer = Math.max(buy, skip);

        } else {

            // SELL: Complete one transaction.
            int sell =
                    prices[day]
                    + findProfitMemoization(
                            prices,
                            day + 1,
                            0,
                            transactionsRemaining - 1,
                            memo
                    );

            // HOLD: Continue owning stock.
            int hold =
                    findProfitMemoization(
                            prices,
                            day + 1,
                            1,
                            transactionsRemaining,
                            memo
                    );

            answer = Math.max(sell, hold);
        }

        // Cache the result for this state.
        memo[day][hasStock][transactionsRemaining] = answer;

        return answer;
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * We convert the recursive states into a DP table.
     *
     * dp[day][hasStock][t]
     *
     * Meaning:
     *
     *     Maximum future profit starting from day,
     *     with the given holding state and t transactions left.
     *
     *
     * RECURSIVE DEPENDENCIES:
     *
     * BUY:
     *
     * dp[day][0][t]
     *     = max(
     *           -prices[day] + dp[day + 1][1][t],
     *           dp[day + 1][0][t]
     *       )
     *
     *
     * SELL:
     *
     * dp[day][1][t]
     *     = max(
     *           prices[day] + dp[day + 1][0][t - 1],
     *           dp[day + 1][1][t]
     *       )
     *
     *
     * WHY day + 1?
     *
     * Every decision consumes today's action.
     *
     * Whether we buy, sell, hold, or skip, the next
     * decision happens on the next day.
     *
     *
     * WHY t - 1 ONLY WHEN SELLING?
     *
     * A transaction is a completed buy-sell pair.
     *
     * Buying starts a transaction.
     * Selling completes it.
     *
     * We count completed transactions, so decrement on SELL.
     *
     *
     * BASE CASE:
     *
     * dp[n][0][t] = 0
     * dp[n][1][t] = 0
     *
     * No days remain, so there is no future profit.
     *
     * Also:
     *
     * dp[day][0][0] = 0
     * dp[day][1][0] = 0
     *
     * If no transactions remain, there is no future
     * completed transaction.
     *
     * Java initializes the DP table with zero, so these
     * base cases are already satisfied.
     *
     *
     * ITERATION ORDER:
     *
     * day:
     *     n - 1 down to 0
     *
     * t:
     *     1 up to k
     *
     * Each day depends only on day + 1, which is already
     * calculated because we traverse days backward.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(n * k)
     *
     * SPACE COMPLEXITY:
     *
     * O(n * k)
     */
    public static int maxProfitTabulation(
            int k,
            int[] prices) {

        int n = prices.length;

        if (n == 0 || k == 0) {
            return 0;
        }

        int[][][] dp =
                new int[n + 1][2][k + 1];

        // dp[n][...][...] is 0 by Java's default initialization.
        // dp[...][...][0] is also 0 by default.

        // Process days from last to first.
        for (int day = n - 1; day >= 0; day--) {

            // We need at least one transaction available.
            for (int t = 1; t <= k; t++) {

                // ------------------------------------------------
                // STATE 1: Not holding stock.
                // ------------------------------------------------

                // BUY:
                // Pay today's price and continue holding tomorrow.
                int buy =
                        -prices[day]
                        + dp[day + 1][1][t];

                // SKIP:
                // Continue without stock tomorrow.
                int skip =
                        dp[day + 1][0][t];

                dp[day][0][t] =
                        Math.max(buy, skip);


                // ------------------------------------------------
                // STATE 2: Holding stock.
                // ------------------------------------------------

                // SELL:
                // Receive today's price.
                // Selling completes one transaction.
                int sell =
                        prices[day]
                        + dp[day + 1][0][t - 1];

                // HOLD:
                // Continue holding tomorrow.
                int hold =
                        dp[day + 1][1][t];

                dp[day][1][t] =
                        Math.max(sell, hold);
            }
        }

        // Start on day 0 without owning stock,
        // with k transactions available.
        return dp[0][0][k];
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED BOTTOM-UP DP
     * ============================================================
     *
     * OBSERVATION:
     *
     * The full 3D DP table stores every day.
     *
     * But day d only depends on day d + 1.
     *
     * Therefore, we only need:
     *
     *     nextDay[hasStock][t]
     *     currentDay[hasStock][t]
     *
     * After calculating all states for the current day,
     * we replace nextDay with currentDay.
     *
     *
     * TRANSITIONS:
     *
     * currentDay[0][t]
     *     = max(
     *           -prices[day] + nextDay[1][t],
     *           nextDay[0][t]
     *       )
     *
     * currentDay[1][t]
     *     = max(
     *           prices[day] + nextDay[0][t - 1],
     *           nextDay[1][t]
     *       )
     *
     *
     * WHY TWO ARRAYS?
     *
     * We must preserve the values from day + 1 while
     * calculating the values for day.
     *
     * If we overwrite nextDay directly, we may accidentally
     * use states from the current day instead of the next day.
     *
     *
     * TIME COMPLEXITY:
     *
     * O(n * k)
     *
     * SPACE COMPLEXITY:
     *
     * O(k)
     */
    public static int maxProfitSpaceOptimized(
            int k,
            int[] prices) {

        int n = prices.length;

        if (n == 0 || k == 0) {
            return 0;
        }

        // nextDay represents DP states for day + 1.
        int[][] nextDay =
                new int[2][k + 1];

        // currentDay represents DP states for day.
        int[][] currentDay =
                new int[2][k + 1];

        // Process days backward.
        for (int day = n - 1; day >= 0; day--) {

            // t = 0 is always 0.
            // We only calculate states with transactions available.
            for (int t = 1; t <= k; t++) {

                // --------------------------------------------
                // Not holding stock: BUY or SKIP.
                // --------------------------------------------

                int buy =
                        -prices[day]
                        + nextDay[1][t];

                int skip =
                        nextDay[0][t];

                currentDay[0][t] =
                        Math.max(buy, skip);


                // --------------------------------------------
                // Holding stock: SELL or HOLD.
                // --------------------------------------------

                int sell =
                        prices[day]
                        + nextDay[0][t - 1];

                int hold =
                        nextDay[1][t];

                currentDay[1][t] =
                        Math.max(sell, hold);
            }

            /*
             * All states for this day are calculated.
             *
             * This day becomes the nextDay for the preceding day.
             *
             * Swap array references instead of copying values.
             */
            int[][] temp = nextDay;
            nextDay = currentDay;
            currentDay = temp;
        }

        // After processing day 0:
        // nextDay contains the DP states for day 0.
        return nextDay[0][k];
    }


    /*
     * ============================================================
     * APPROACH 5: UNLIMITED TRANSACTIONS OPTIMIZATION
     * ============================================================
     *
     * IMPORTANT OPTIMIZATION FOR LARGE k:
     *
     * Maximum possible completed transactions:
     *
     *     floor(n / 2)
     *
     * We need at least two days for a buy-sell pair.
     *
     * If:
     *
     *     k >= n / 2
     *
     * Then the transaction limit is effectively unlimited.
     *
     * In this case, we can take every positive price increase.
     *
     * Example:
     *
     * prices = [1, 5, 3, 8]
     *
     * Buy at 1, sell at 5: profit = 4
     * Buy at 3, sell at 8: profit = 5
     *
     * Total profit = 9
     *
     * Equivalent calculation:
     *
     *     max(0, prices[i] - prices[i - 1])
     *
     * for every day i > 0.
     *
     *
     * WHY DOES THIS WORK?
     *
     * With unlimited transactions, every upward price movement
     * can be captured by buying before the increase and selling
     * after it.
     *
     * Consecutive increases can be combined into one transaction
     * or split into multiple transactions without changing
     * the total profit.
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
     * For smaller k, use the normal O(n * k) DP.
     */
    public static int maxProfitOptimizedForLargeK(
            int k,
            int[] prices) {

        int n = prices.length;

        if (n == 0 || k == 0) {
            return 0;
        }

        // If the transaction limit is effectively unlimited,
        // use the greedy sum of positive price differences.
        if (k >= n / 2) {

            int profit = 0;

            for (int day = 1; day < n; day++) {

                int priceDifference =
                        prices[day] - prices[day - 1];

                if (priceDifference > 0) {
                    profit += priceDifference;
                }
            }

            return profit;
        }

        // Otherwise, the transaction limit matters.
        return maxProfitSpaceOptimized(k, prices);
    }


    /*
     * ============================================================
     * MAIN METHOD
     * ============================================================
     */
    public static void main(String[] args) {

        int k = 2;

        int[] prices = {
                3, 2, 6, 5, 0, 3
        };

        System.out.println(
                "Pure Recursion: "
                + maxProfitRecursive(k, prices)
        );

        System.out.println(
                "Memoization: "
                + maxProfitMemoization(k, prices)
        );

        System.out.println(
                "Tabulation: "
                + maxProfitTabulation(k, prices)
        );

        System.out.println(
                "Space Optimized: "
                + maxProfitSpaceOptimized(k, prices)
        );

        System.out.println(
                "Large K Optimization: "
                + maxProfitOptimizedForLargeK(k, prices)
        );
    }
}
















































import java.util.Arrays;

class BuySellStockWithTxLimit {

    public int maxProfit(int k, int[] prices) {
        int n = prices.length;
        int[][][] memo = new int[n][2][k + 1];
        for (int[][] row : memo) {
            Arrays.fill(row[0], -1);
            Arrays.fill(row[1], -1);
        }
        return findProfit(k, prices, 0, 0, memo);
    }

    private int findProfit(int k, int[] prices, int day, int hasStock, int[][][] memo) {
        if (day >= prices.length || k == 0) {
            return 0;
        }
        if (memo[day][hasStock][k] != -1) {
            return memo[day][hasStock][k];
        }
        if (hasStock == 1) {
            int sellProfit = prices[day] + findProfit(k - 1, prices, day + 1, 0, memo);
            int hold = findProfit(k, prices, day + 1, 1, memo);

            memo[day][hasStock][k] = Math.max(sellProfit, hold);
        } else {
            int buyProfit = (-prices[day]) + findProfit(k, prices, day + 1, 1, memo);
            int skip = findProfit(k, prices, day + 1, 0, memo);
            memo[day][hasStock][k] = Math.max(buyProfit, skip);
        }
        return memo[day][hasStock][k];
    }

}

class BuySellStock4_2 {

    public int maxProfit(int k, int[] prices) {
        int n = prices.length;
        int[][][] dp = new int[n + 1][2][k + 1];

        for (int day = n - 1; day >= 0; day--) {
            for (int hasStock = 0; hasStock <= 1; hasStock++) {
                for (int t = 1; t <= k; t++) {
                    if (hasStock == 1) {
                        int sell = prices[day] + dp[day + 1][0][t - 1];
                        int hold = dp[day + 1][1][t];
                        dp[day][1][t] = Math.max(sell, hold);
                    } else {
                        int buy = (-prices[day]) + dp[day + 1][1][t];
                        int skip = dp[day + 1][0][t];
                        dp[day][0][t] = Math.max(buy, skip);
                    }
                }
            }
        }
        return dp[0][0][k];
    }

}

class BuySellStock4 {

    public int maxProfit(int k, int[] prices) {
        int n = prices.length;
        int[][][] dp = new int[n + 1][2][k + 1];

        for (int day = n - 1; day >= 0; day--) {
            for (int t = 1; t <= k; t++) {

                int sell = prices[day] + dp[day + 1][0][t - 1];
                int hold = dp[day + 1][1][t];
                dp[day][1][t] = Math.max(sell, hold);

                int buy = (-prices[day]) + dp[day + 1][1][t];
                int skip = dp[day + 1][0][t];
                dp[day][0][t] = Math.max(buy, skip);

            }
        }
        return dp[0][0][k];

    }

}
