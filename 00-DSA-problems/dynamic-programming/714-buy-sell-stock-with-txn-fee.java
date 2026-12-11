import java.util.Arrays;

/**
 * LeetCode 714: Best Time to Buy and Sell Stock with Transaction Fee
 *
 * ================================================================
 * PROBLEM STATEMENT
 * ================================================================
 *
 * You are given an integer array prices where prices[i] represents
 * the price of a stock on the i-th day.
 *
 * You are also given an integer fee representing the transaction fee.
 *
 * You can complete as many transactions as you like:
 *
 *     Buy one stock.
 *     Sell that stock.
 *
 * However, you must sell the stock before buying another one.
 *
 * The transaction fee is charged once per completed transaction,
 * when selling the stock.
 *
 * Return the maximum profit you can achieve.
 *
 *
 * Example:
 *
 * prices = [1, 3, 2, 8, 4, 9]
 * fee = 2
 *
 * Transaction 1:
 * Buy at 1
 * Sell at 8
 * Profit = 8 - 1 - 2 = 5
 *
 * Transaction 2:
 * Buy at 4
 * Sell at 9
 * Profit = 9 - 4 - 2 = 3
 *
 * Total profit = 5 + 3 = 8
 *
 *
 * ================================================================
 * CORE DP IDEA
 * ================================================================
 *
 * At any given day, we are in one of two states:
 *
 * STATE 0: NOT HOLDING A STOCK
 *
 * We can:
 *     1. Buy the stock today.
 *     2. Do nothing.
 *
 *
 * STATE 1: HOLDING A STOCK
 *
 * We can:
 *     1. Sell the stock today.
 *     2. Do nothing.
 *
 *
 * We define:
 *
 * solve(day, hasStock)
 *
 * as the maximum additional profit we can earn starting from
 * the given day and stock-holding state.
 *
 * hasStock = 0 -> No stock currently held.
 * hasStock = 1 -> Currently holding a stock.
 *
 *
 * ================================================================
 * APPROACH 1: PURE RECURSION
 * ================================================================
 *
 * STATE:
 *
 * solve(day, hasStock)
 *
 *
 * BASE CASE:
 *
 * If day == prices.length:
 *
 * No more trading days remain.
 *
 * Return 0.
 *
 *
 * CASE 1: CURRENTLY HOLDING A STOCK
 *
 * We have two choices:
 *
 * OPTION A: SELL TODAY
 *
 * Selling gives:
 *
 * prices[day] - fee
 *
 * After selling, we are no longer holding a stock.
 *
 * Total:
 *
 * prices[day] - fee + solve(day + 1, 0)
 *
 *
 * OPTION B: DO NOTHING
 *
 * Continue holding the stock.
 *
 * Total:
 *
 * solve(day + 1, 1)
 *
 *
 * Choose the maximum:
 *
 * max(
 *     prices[day] - fee + solve(day + 1, 0),
 *     solve(day + 1, 1)
 * )
 *
 *
 * CASE 2: NOT HOLDING A STOCK
 *
 * OPTION A: BUY TODAY
 *
 * Buying costs prices[day].
 *
 * Therefore, buying contributes negative profit:
 *
 * -prices[day]
 *
 * After buying, we are holding a stock.
 *
 * Total:
 *
 * -prices[day] + solve(day + 1, 1)
 *
 *
 * OPTION B: DO NOTHING
 *
 * Continue without holding a stock.
 *
 * Total:
 *
 * solve(day + 1, 0)
 *
 *
 * Choose the maximum:
 *
 * max(
 *     -prices[day] + solve(day + 1, 1),
 *     solve(day + 1, 0)
 * )
 *
 *
 * TIME COMPLEXITY:
 *
 * O(2^n) as a loose exponential upper bound.
 *
 * There are n days, and each recursive state can branch
 * into two choices.
 *
 * The same states are recalculated many times.
 *
 *
 * SPACE COMPLEXITY:
 *
 * O(n)
 *
 * Maximum recursion depth is n.
 *
 * No additional DP table is used.
 */
class BuySellStockWithTxFee {

    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    public int maxProfitRecursive(int[] prices, int fee) {

        return findMaxProfitRecursive(
                prices,
                fee,
                0,
                0
        );
    }

    private int findMaxProfitRecursive(
            int[] prices,
            int fee,
            int day,
            int hasStock) {

        // --------------------------------------------------------
        // BASE CASE:
        //
        // No trading days remain.
        //
        // We cannot perform any more actions.
        // --------------------------------------------------------

        if (day >= prices.length) {
            return 0;
        }

        // --------------------------------------------------------
        // CASE 1:
        // Currently holding a stock.
        //
        // Option A: Sell today.
        // Option B: Continue holding.
        // --------------------------------------------------------

        if (hasStock == 1) {

            // ----------------------------------------------------
            // SELL:
            //
            // Selling price - transaction fee
            //
            // After selling, we move to the state where
            // we do not hold a stock.
            // ----------------------------------------------------

            int sellProfit =
                    prices[day] - fee
                            + findMaxProfitRecursive(
                                    prices,
                                    fee,
                                    day + 1,
                                    0
                            );

            // ----------------------------------------------------
            // DO NOTHING:
            //
            // Continue holding the stock.
            // ----------------------------------------------------

            int doNothing =
                    findMaxProfitRecursive(
                            prices,
                            fee,
                            day + 1,
                            1
                    );

            // ----------------------------------------------------
            // Choose the action with maximum profit.
            // ----------------------------------------------------

            return Math.max(sellProfit, doNothing);
        }

        // --------------------------------------------------------
        // CASE 2:
        // Currently not holding a stock.
        //
        // Option A: Buy today.
        // Option B: Do nothing.
        // --------------------------------------------------------

        else {

            // ----------------------------------------------------
            // BUY:
            //
            // Buying costs prices[day].
            //
            // Therefore, we subtract the price.
            //
            // After buying, we move to the holding state.
            // ----------------------------------------------------

            int buyProfit =
                    -prices[day]
                            + findMaxProfitRecursive(
                                    prices,
                                    fee,
                                    day + 1,
                                    1
                            );

            // ----------------------------------------------------
            // DO NOTHING:
            //
            // Continue without holding a stock.
            // ----------------------------------------------------

            int doNothing =
                    findMaxProfitRecursive(
                            prices,
                            fee,
                            day + 1,
                            0
                    );

            // ----------------------------------------------------
            // Choose the action with maximum profit.
            // ----------------------------------------------------

            return Math.max(buyProfit, doNothing);
        }
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN DP / MEMOIZATION
    // ============================================================
    //
    // The recursive solution repeatedly solves the same states.
    //
    // Example:
    //
    // findMaxProfit(day = 3, hasStock = 0)
    //
    // may be reached through different previous trading decisions.
    //
    // But the maximum future profit from day 3 when not holding
    // a stock is always the same.
    //
    // Therefore, we store each computed result.
    //
    //
    // STATE:
    //
    // memo[day][hasStock]
    //
    // hasStock = 0 -> Not holding stock.
    // hasStock = 1 -> Holding stock.
    //
    //
    // TIME COMPLEXITY:
    //
    // Number of states = n * 2 = 2n
    //
    // Each state performs O(1) work.
    //
    // Total = O(n)
    //
    //
    // SPACE COMPLEXITY:
    //
    // Memoization table = O(n)
    //
    // Recursion stack = O(n)
    //
    // Total = O(n)
    // ============================================================

    public int maxProfitMemoization(int[] prices, int fee) {

        int n = prices.length;

        // --------------------------------------------------------
        // memo[day][0] -> Maximum profit starting at day
        //                 when we do not hold a stock.
        //
        // memo[day][1] -> Maximum profit starting at day
        //                 when we hold a stock.
        //
        // -1 means the state has not been computed yet.
        // --------------------------------------------------------

        int[][] memo = new int[n][2];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        // --------------------------------------------------------
        // Initially:
        //
        // Day = 0
        // Not holding any stock = 0
        //
        // We want the maximum profit from this initial state.
        // --------------------------------------------------------

        return findMaxProfitMemoized(
                prices,
                fee,
                0,
                0,
                memo
        );
    }

    private int findMaxProfitMemoized(
            int[] prices,
            int fee,
            int day,
            int hasStock,
            int[][] memo) {

        // --------------------------------------------------------
        // BASE CASE:
        //
        // No trading days remain.
        // --------------------------------------------------------

        if (day >= prices.length) {
            return 0;
        }

        // --------------------------------------------------------
        // If this state has already been computed,
        // return the stored answer.
        // --------------------------------------------------------

        if (memo[day][hasStock] != -1) {
            return memo[day][hasStock];
        }

        int result;

        // --------------------------------------------------------
        // CASE 1:
        // Currently holding a stock.
        // --------------------------------------------------------

        if (hasStock == 1) {

            // ----------------------------------------------------
            // Option A:
            // Sell today and pay the transaction fee.
            //
            // After selling, we no longer hold a stock.
            // ----------------------------------------------------

            int sellProfit =
                    prices[day] - fee
                            + findMaxProfitMemoized(
                                    prices,
                                    fee,
                                    day + 1,
                                    0,
                                    memo
                            );

            // ----------------------------------------------------
            // Option B:
            // Do nothing and continue holding.
            // ----------------------------------------------------

            int doNothing =
                    findMaxProfitMemoized(
                            prices,
                            fee,
                            day + 1,
                            1,
                            memo
                    );

            result = Math.max(sellProfit, doNothing);
        }

        // --------------------------------------------------------
        // CASE 2:
        // Currently not holding a stock.
        // --------------------------------------------------------

        else {

            // ----------------------------------------------------
            // Option A:
            // Buy today.
            //
            // Buying subtracts the stock price from profit.
            // ----------------------------------------------------

            int buyProfit =
                    -prices[day]
                            + findMaxProfitMemoized(
                                    prices,
                                    fee,
                                    day + 1,
                                    1,
                                    memo
                            );

            // ----------------------------------------------------
            // Option B:
            // Do nothing and remain without a stock.
            // ----------------------------------------------------

            int doNothing =
                    findMaxProfitMemoized(
                            prices,
                            fee,
                            day + 1,
                            0,
                            memo
                    );

            result = Math.max(buyProfit, doNothing);
        }

        // --------------------------------------------------------
        // Store the answer for this state.
        // --------------------------------------------------------

        memo[day][hasStock] = result;

        return result;
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP / TABULATION
    // ============================================================
    //
    // We convert the recursive recurrence into an iterative DP.
    //
    //
    // STATE:
    //
    // dp[day][0] = Maximum profit from day onward
    //              when NOT holding a stock.
    //
    // dp[day][1] = Maximum profit from day onward
    //              when HOLDING a stock.
    //
    //
    // TRANSITIONS:
    //
    // dp[day][0] =
    //     max(
    //         -prices[day] + dp[day + 1][1],  // Buy
    //          dp[day + 1][0]                // Do nothing
    //     )
    //
    //
    // dp[day][1] =
    //     max(
    //         prices[day] - fee + dp[day + 1][0], // Sell
    //         dp[day + 1][1]                     // Do nothing
    //     )
    //
    //
    // BASE CASE:
    //
    // dp[n][0] = 0
    // dp[n][1] = 0
    //
    // No more days remain.
    //
    //
    // ITERATION ORDER:
    //
    // Current day depends on day + 1.
    //
    // Therefore, process:
    //
    // n - 1, n - 2, ..., 0
    //
    //
    // TIME COMPLEXITY:
    //
    // O(n)
    //
    // Two states are computed for each day.
    //
    //
    // SPACE COMPLEXITY:
    //
    // O(n)
    //
    // We store two states per day.
    // ============================================================

    public int maxProfitTabulation(int[] prices, int fee) {

        int n = prices.length;

        // --------------------------------------------------------
        // dp[day][0] -> Maximum profit when not holding stock.
        // dp[day][1] -> Maximum profit when holding stock.
        //
        // We allocate n + 1 rows.
        //
        // The extra row represents day n, when no trading
        // days remain.
        // --------------------------------------------------------

        int[][] dp = new int[n + 1][2];

        // --------------------------------------------------------
        // BASE CASE:
        //
        // At day n, there are no future trading opportunities.
        //
        // Both states are initialized to zero.
        //
        // dp[n][0] = 0
        // dp[n][1] = 0
        //
        // Java automatically initializes int arrays to zero.
        // --------------------------------------------------------

        // --------------------------------------------------------
        // Fill DP from the last day toward the first.
        // --------------------------------------------------------

        for (int day = n - 1; day >= 0; day--) {

            // ----------------------------------------------------
            // STATE 0:
            // We are NOT holding a stock.
            //
            // Option A: Buy today.
            // Option B: Do nothing.
            // ----------------------------------------------------

            int buyProfit =
                    -prices[day] + dp[day + 1][1];

            int doNothingWithoutStock =
                    dp[day + 1][0];

            dp[day][0] = Math.max(
                    buyProfit,
                    doNothingWithoutStock
            );

            // ----------------------------------------------------
            // STATE 1:
            // We ARE holding a stock.
            //
            // Option A: Sell today.
            // Option B: Do nothing.
            // ----------------------------------------------------

            int sellProfit =
                    prices[day] - fee + dp[day + 1][0];

            int doNothingWhileHolding =
                    dp[day + 1][1];

            dp[day][1] = Math.max(
                    sellProfit,
                    doNothingWhileHolding
            );
        }

        // --------------------------------------------------------
        // Initially:
        //
        // Day = 0
        // Not holding stock
        //
        // Therefore, return dp[0][0].
        // --------------------------------------------------------

        return dp[0][0];
    }


    // ============================================================
    // APPROACH 4: SPACE-OPTIMIZED DP
    // ============================================================
    //
    // In the previous approach, the current day's states
    // depend only on the next day's states.
    //
    // We do not need the complete DP table.
    //
    // We only need two variables:
    //
    // hold:
    //     Maximum profit from the current state onward
    //     when holding a stock.
    //
    // cash:
    //     Maximum profit from the current state onward
    //     when not holding a stock.
    //
    //
    // Because we process days backward:
    //
    // hold = dp[day][1]
    // cash = dp[day][0]
    //
    // We can update both variables using the values
    // from the next day.
    //
    //
    // INITIALIZATION:
    //
    // At day n, no days remain.
    //
    // hold = 0
    // cash = 0
    //
    //
    // TRANSITIONS:
    //
    // currentHold =
    //     max(
    //         prices[day] - fee + nextCash, // Sell
    //         nextHold                    // Do nothing
    //     )
    //
    //
    // currentCash =
    //     max(
    //         -prices[day] + nextHold, // Buy
    //         nextCash                // Do nothing
    //     )
    //
    //
    // IMPORTANT:
    //
    // We must calculate both current states using the
    // next day's values.
    //
    // Therefore, save the previous values before updating.
    //
    //
    // TIME COMPLEXITY:
    //
    // O(n)
    //
    //
    // SPACE COMPLEXITY:
    //
    // O(1)
    //
    // Only a constant number of variables are used.
    // ============================================================

    public int maxProfitSpaceOptimizedBackward(int[] prices, int fee) {

        // --------------------------------------------------------
        // At day n, no future trading days remain.
        //
        // Both states have zero future profit.
        // --------------------------------------------------------

        int nextHold = 0;
        int nextCash = 0;

        // --------------------------------------------------------
        // Process days backward.
        // --------------------------------------------------------

        for (int day = prices.length - 1; day >= 0; day--) {

            // ----------------------------------------------------
            // Calculate the current holding state.
            //
            // Option A: Sell today.
            // Option B: Continue holding.
            //
            // Both options use next day's values.
            // ----------------------------------------------------

            int currentHold = Math.max(
                    prices[day] - fee + nextCash,
                    nextHold
            );

            // ----------------------------------------------------
            // Calculate the current cash state.
            //
            // Option A: Buy today.
            // Option B: Do nothing.
            //
            // Both options use next day's values.
            // ----------------------------------------------------

            int currentCash = Math.max(
                    -prices[day] + nextHold,
                    nextCash
            );

            // ----------------------------------------------------
            // Move one day backward.
            //
            // Today's values become the next day's values
            // for the next iteration.
            // ----------------------------------------------------

            nextHold = currentHold;
            nextCash = currentCash;
        }

        // --------------------------------------------------------
        // Initially, we do not own a stock.
        //
        // Therefore, return the cash state.
        // --------------------------------------------------------

        return nextCash;
    }


    // ============================================================
    // APPROACH 5: FORWARD DP WITH TWO VARIABLES
    // ============================================================
    //
    // This is the approach used in your maxProfit2() method.
    //
    // Instead of calculating the maximum future profit from
    // each day backward, we calculate the maximum profit
    // achievable up to each day.
    //
    //
    // STATE:
    //
    // hold:
    //     Maximum profit achievable up to the current day
    //     while holding one stock.
    //
    // cash:
    //     Maximum profit achievable up to the current day
    //     while holding no stock.
    //
    //
    // INITIALIZATION:
    //
    // Day 0:
    //
    // hold = -prices[0]
    //
    // We buy the stock on day 0.
    // Profit is negative because we paid for the stock.
    //
    // cash = 0
    //
    // We do nothing on day 0.
    //
    //
    // TRANSITIONS:
    //
    // NEW HOLD:
    //
    // We can:
    //
    // 1. Continue holding the stock we already owned.
    // 2. Buy today's stock using the previous cash state.
    //
    // hold =
    //     max(
    //         prevHold,
    //         prevCash - prices[day]
    //     )
    //
    //
    // NEW CASH:
    //
    // We can:
    //
    // 1. Continue not holding stock.
    // 2. Sell the stock we held previously.
    //
    // cash =
    //     max(
    //         prevCash,
    //         prevHold + prices[day] - fee
    //     )
    //
    //
    // IMPORTANT:
    //
    // Both transitions must use previous day's values.
    //
    // If we update hold first and then use the new hold
    // to calculate cash, we may accidentally use states
    // from the same day in a way that is not intended.
    //
    // Saving prevHold and prevCash makes the transitions clear.
    //
    //
    // FINAL ANSWER:
    //
    // cash
    //
    // We must finish without holding a stock.
    //
    //
    // TIME COMPLEXITY:
    //
    // O(n)
    //
    //
    // SPACE COMPLEXITY:
    //
    // O(1)
    // ============================================================

    public int maxProfitSpaceOptimizedForward(int[] prices, int fee) {

        int n = prices.length;

        // --------------------------------------------------------
        // Handle empty input.
        //
        // There are no trading opportunities.
        // --------------------------------------------------------

        if (n == 0) {
            return 0;
        }

        // --------------------------------------------------------
        // INITIAL STATES AFTER DAY 0:
        //
        // hold = -prices[0]
        //
        // We bought one stock on day 0.
        //
        // cash = 0
        //
        // We did nothing on day 0.
        // --------------------------------------------------------

        int hold = -prices[0];
        int cash = 0;

        // --------------------------------------------------------
        // Process the remaining days.
        // --------------------------------------------------------

        for (int day = 1; day < n; day++) {

            // ----------------------------------------------------
            // Save previous day's values.
            //
            // Both new states must be calculated from
            // the previous day's states.
            // ----------------------------------------------------

            int previousHold = hold;
            int previousCash = cash;

            // ----------------------------------------------------
            // NEW HOLD STATE:
            //
            // Option A:
            // Continue holding the stock.
            //
            // Profit = previousHold
            //
            // Option B:
            // Buy today's stock.
            //
            // We must be in the previous cash state to buy.
            //
            // Profit = previousCash - prices[day]
            //
            // Choose the maximum.
            // ----------------------------------------------------

            hold = Math.max(
                    previousHold,
                    previousCash - prices[day]
            );

            // ----------------------------------------------------
            // NEW CASH STATE:
            //
            // Option A:
            // Continue without holding stock.
            //
            // Profit = previousCash
            //
            // Option B:
            // Sell the stock we held previously.
            //
            // Profit =
            // previousHold + prices[day] - fee
            //
            // The transaction fee is charged on selling.
            //
            // Choose the maximum.
            // ----------------------------------------------------

            cash = Math.max(
                    previousCash,
                    previousHold + prices[day] - fee
            );
        }

        // --------------------------------------------------------
        // We should finish without holding a stock.
        //
        // cash represents the maximum profit in that state.
        // --------------------------------------------------------

        return cash;
    }


    // ============================================================
    // MAIN METHOD FOR TESTING
    // ============================================================

    public static void main(String[] args) {

        BuySellStockWithTxFee solution =
                new BuySellStockWithTxFee();

        int[] prices = {1, 3, 2, 8, 4, 9};
        int fee = 2;

        System.out.println(
                "Pure Recursion: "
                        + solution.maxProfitRecursive(prices, fee)
        );

        System.out.println(
                "Memoization: "
                        + solution.maxProfitMemoization(prices, fee)
        );

        System.out.println(
                "Tabulation: "
                        + solution.maxProfitTabulation(prices, fee)
        );

        System.out.println(
                "Backward Space Optimized: "
                        + solution.maxProfitSpaceOptimizedBackward(prices, fee)
        );

        System.out.println(
                "Forward Space Optimized: "
                        + solution.maxProfitSpaceOptimizedForward(prices, fee)
        );

        // Expected output for all approaches:
        //
        // 8
        //
        // Buy at 1, sell at 8:
        // Profit = 8 - 1 - 2 = 5
        //
        // Buy at 4, sell at 9:
        // Profit = 9 - 4 - 2 = 3
        //
        // Total = 8
    }
}


/*
====================================================================
COMPLEXITY SUMMARY
====================================================================

Let n = prices.length


APPROACH 1: PURE RECURSION

Time Complexity:
O(2^n) as a loose exponential upper bound.

Space Complexity:
O(n) recursion stack.


APPROACH 2: MEMOIZATION

Time Complexity:
O(n)

Space Complexity:
O(n) memoization table
O(n) recursion stack

Total:
O(n)


APPROACH 3: TABULATION

Time Complexity:
O(n)

Space Complexity:
O(n)


APPROACH 4: BACKWARD SPACE OPTIMIZATION

Time Complexity:
O(n)

Space Complexity:
O(1)


APPROACH 5: FORWARD SPACE OPTIMIZATION

Time Complexity:
O(n)

Space Complexity:
O(1)


====================================================================
IMPORTANT INTERVIEW OBSERVATIONS
====================================================================

1. This is a two-state DP problem.

2. We do not need to track the exact buying price.
   The buying cost is already reflected in the profit
   of the holding state.

3. Buying subtracts the stock price:
       buy = -prices[day]

4. Selling adds the stock price and subtracts the fee:
       sell = prices[day] - fee

5. The transaction fee can be charged on buying instead,
   but it must be charged exactly once per transaction.
   The optimal profit remains the same.

6. We must use previous states for both transitions.

7. We return the cash state because finishing with an
   unsold stock is not a completed-profit strategy.

8. The most interview-friendly solution is the forward
   two-variable DP.

9. The most generalizable solution is the memoized
   recursion with the state:
       (day, hasStock)

10. Both forward and backward space-optimized DP are O(n)
    time and O(1) extra space.
====================================================================
*/
















































import java.util.Arrays;

class BuySellStockWithTxFee {

    public int maxProfit(int[] prices, int fee) {
        int n = prices.length;
        int[][] memo = new int[n][2];
        for (int i = 0; i < n; i++) {
            Arrays.fill(memo[i], -1);
        }

        return findMaxProfit(prices, fee, 0, 0, memo);
    }

    private int findMaxProfit(int[] prices, int fee, int day, int hasStock, int[][] memo) {
        if (day >= prices.length) {
            return 0;
        }
        if (memo[day][hasStock] != -1) {
            return memo[day][hasStock];
        }
        int res;
        if (hasStock == 1) {
            int sellProfit = (prices[day] - fee) + findMaxProfit(prices, fee, day + 1, 0, memo);
            int doNothing = findMaxProfit(prices, fee, day + 1, 1, memo);
            res = Math.max(sellProfit, doNothing);
        } else {
            int buyProfit = (-prices[day]) + findMaxProfit(prices, fee, day + 1, 1, memo);
            int doNothing = findMaxProfit(prices, fee, day + 1, 0, memo);
            res = Math.max(buyProfit, doNothing);
        }
        memo[day][hasStock] = res;
        return res;
    }

    // Time: O(n)
    // Space: O(1) (only two variables)
    // Use Dynamic Programming with 2 states:
    // hold: max profit if we’re currently holding a stock
    // profit: max profit if we’re not holding a stock
    public int maxProfit2(int[] prices, int fee) {
        int n = prices.length;
        if (n == 0)
            return 0;

        int hold = -prices[0]; // Holding a stock after day 0
        int profit = 0; // No stock in hand after day 0

        for (int i = 1; i < n; i++) {
            // Save previous state
            int prevHold = hold;
            int prevProfit = profit;

            // Update state
            hold = Math.max(prevHold, prevProfit - prices[i]); // buy
            profit = Math.max(prevProfit, prevHold + prices[i] - fee); // sell
        }

        return profit; // Max profit should be when not holding any stock
    }
}
