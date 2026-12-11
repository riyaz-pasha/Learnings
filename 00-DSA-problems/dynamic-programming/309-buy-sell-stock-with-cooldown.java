
import java.util.Arrays;

/**
 * LeetCode 309 - Best Time to Buy and Sell Stock with Cooldown
 *
 * Given an array prices where prices[i] is the stock price on day i,
 * find the maximum profit.
 *
 * Rules:
 * 1. You can buy and sell multiple times.
 * 2. You can hold at most one stock at a time.
 * 3. After selling a stock, you must wait one day before buying again.
 *
 * Example:
 *
 * prices = [1, 2, 3, 0, 2]
 *
 * Buy day 0:  price = 1
 * Sell day 1: price = 2, profit = 1
 * Cooldown day 2
 * Buy day 3:  price = 0
 * Sell day 4: price = 2, profit = 2
 *
 * Total profit = 3
 *
 * ============================================================
 * APPROACHES
 * ============================================================
 *
 * 1. Pure Recursion
 * 2. Top-Down DP (Memoization)
 * 3. Bottom-Up DP (Tabulation)
 * 4. Bottom-Up DP (Space Optimized - Three States)
 *
 * ============================================================
 * CORE INTUITION
 * ============================================================
 *
 * This is a state-based DP problem.
 *
 * At any given day, we can be in one of two fundamental positions:
 *
 * - Holding a stock
 * - Not holding a stock
 *
 * However, the cooldown rule makes the "not holding" state
 * insufficient by itself.
 *
 * We need to distinguish whether we just sold a stock.
 *
 * Therefore, we use three states:
 *
 * HOLD:
 * Maximum profit when currently holding a stock.
 *
 * SOLD:
 * Maximum profit when we sold a stock today.
 *
 * REST:
 * Maximum profit when not holding a stock and not selling today.
 *
 * The cooldown restriction is enforced by allowing a purchase
 * only from the REST state.
 *
 * ============================================================
 * STATE TRANSITIONS
 * ============================================================
 *
 * HOLD:
 *
 * Either:
 * 1. Continue holding the stock.
 * 2. Buy a stock today, coming from REST yesterday.
 *
 * hold = max(
 *     previousHold,
 *     previousRest - priceToday
 * )
 *
 * SOLD:
 *
 * We must have been holding a stock yesterday.
 *
 * sold = previousHold + priceToday
 *
 * REST:
 *
 * Either:
 * 1. Continue resting.
 * 2. Move into rest after selling yesterday.
 *
 * rest = max(
 *     previousRest,
 *     previousSold
 * )
 *
 * IMPORTANT:
 *
 * Every transition uses PREVIOUS DAY states.
 *
 * We must preserve previous values before updating the states.
 *
 * ============================================================
 * APPROACH 1: PURE RECURSION
 * ============================================================
 *
 * State:
 *
 * solve(day, holding)
 *
 * If holding:
 *
 * OPTION 1: Hold the stock.
 * solve(day + 1, true)
 *
 * OPTION 2: Sell today.
 * prices[day] + solve(day + 2, false)
 *
 * Why day + 2?
 *
 * Selling today requires a cooldown tomorrow.
 * Therefore, the next allowed buying day is day + 2.
 *
 * If not holding:
 *
 * OPTION 1: Skip today.
 * solve(day + 1, false)
 *
 * OPTION 2: Buy today.
 * -prices[day] + solve(day + 1, true)
 *
 * Base case:
 *
 * If day >= n, no more actions are possible.
 * Return 0.
 *
 * Time Complexity: Exponential
 * Space Complexity: O(n) recursion stack
 */
public class Solution {

    // --------------------------------------------------------
    // APPROACH 1: PURE RECURSION
    // --------------------------------------------------------

    public int maxProfitRecursive(int[] prices) {

        if (prices == null || prices.length == 0) {
            return 0;
        }

        return solveRecursive(prices, 0, false);
    }

    private int solveRecursive(
            int[] prices,
            int day,
            boolean holdingStock) {

        // No days remain.
        if (day >= prices.length) {
            return 0;
        }

        // ----------------------------------------------------
        // CASE 1: WE ARE HOLDING A STOCK
        // ----------------------------------------------------

        if (holdingStock) {

            // OPTION 1:
            // Do nothing today and continue holding.
            int holdStock =
                    solveRecursive(prices, day + 1, true);

            // OPTION 2:
            // Sell the stock today.
            //
            // We receive prices[day].
            //
            // After selling, the next day is a cooldown day.
            // Therefore, jump to day + 2.
            int sellStock =
                    prices[day]
                    + solveRecursive(prices, day + 2, false);

            return Math.max(holdStock, sellStock);
        }

        // ----------------------------------------------------
        // CASE 2: WE ARE NOT HOLDING A STOCK
        // ----------------------------------------------------

        // OPTION 1:
        // Skip today and remain without a stock.
        int skip =
                solveRecursive(prices, day + 1, false);

        // OPTION 2:
        // Buy today.
        //
        // Buying costs prices[day], so profit decreases.
        int buy =
                -prices[day]
                + solveRecursive(prices, day + 1, true);

        return Math.max(skip, buy);
    }


    // --------------------------------------------------------
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // --------------------------------------------------------

    /**
     * The recursive solution repeatedly computes the same states.
     *
     * The state is determined by:
     *
     * - day
     * - holdingStock (false or true)
     *
     * Therefore, there are at most 2 * n states.
     *
     * memo[day][0] = maximum profit starting at day when not holding
     * memo[day][1] = maximum profit starting at day when holding
     *
     * -1 means the state has not been computed.
     *
     * Note:
     * All valid answers are non-negative or may be negative
     * in the holding state. Since -1 could be a valid state
     * value, we use a separate boolean computed array.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n) memo + O(n) recursion stack
     */

    public int maxProfitMemoization(int[] prices) {

        if (prices == null || prices.length == 0) {
            return 0;
        }

        int n = prices.length;

        // Two states:
        // 0 = not holding a stock
        // 1 = holding a stock
        int[][] memo = new int[n][2];

        // Track whether each state has already been computed.
        boolean[][] computed = new boolean[n][2];

        return solveMemo(prices, 0, 0, memo, computed);
    }

    private int solveMemo(
            int[] prices,
            int day,
            int holdingStock,
            int[][] memo,
            boolean[][] computed) {

        // No days remain.
        if (day >= prices.length) {
            return 0;
        }

        // Return cached result if available.
        if (computed[day][holdingStock]) {
            return memo[day][holdingStock];
        }

        int result;

        // ----------------------------------------------------
        // STATE 1: HOLDING A STOCK
        // ----------------------------------------------------

        if (holdingStock == 1) {

            // Option 1: Continue holding.
            int holdStock =
                    solveMemo(
                            prices,
                            day + 1,
                            1,
                            memo,
                            computed
                    );

            // Option 2: Sell today.
            //
            // day + 2 enforces the cooldown.
            int sellStock =
                    prices[day]
                    + solveMemo(
                            prices,
                            day + 2,
                            0,
                            memo,
                            computed
                    );

            result = Math.max(holdStock, sellStock);
        }

        // ----------------------------------------------------
        // STATE 0: NOT HOLDING A STOCK
        // ----------------------------------------------------

        else {

            // Option 1: Skip today.
            int skip =
                    solveMemo(
                            prices,
                            day + 1,
                            0,
                            memo,
                            computed
                    );

            // Option 2: Buy today.
            int buy =
                    -prices[day]
                    + solveMemo(
                            prices,
                            day + 1,
                            1,
                            memo,
                            computed
                    );

            result = Math.max(skip, buy);
        }

        // Store the computed result.
        memo[day][holdingStock] = result;
        computed[day][holdingStock] = true;

        return result;
    }


    // --------------------------------------------------------
    // APPROACH 3: BOTTOM-UP DP (TABULATION)
    // --------------------------------------------------------

    /**
     * We convert the recursive states into a DP table.
     *
     * dp[day][0] = maximum profit from day onward
     *              when not holding a stock.
     *
     * dp[day][1] = maximum profit from day onward
     *              when holding a stock.
     *
     * We process days backwards because:
     *
     * dp[day] depends on:
     *
     * - dp[day + 1]
     * - dp[day + 2]
     *
     * Base cases:
     *
     * dp[n][0] = 0
     * dp[n][1] = 0
     *
     * dp[n + 1][0] = 0
     * dp[n + 1][1] = 0
     *
     * The extra row n + 1 handles the day + 2 transition
     * when selling near the end of the array.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     */

    public int maxProfitTabulation(int[] prices) {

        if (prices == null || prices.length == 0) {
            return 0;
        }

        int n = prices.length;

        // Two states:
        // 0 = not holding
        // 1 = holding
        //
        // n + 2 rows allow safe access to day + 2.
        int[][] dp = new int[n + 2][2];

        // Base cases:
        //
        // After the last day, no more profit can be generated.
        dp[n][0] = 0;
        dp[n][1] = 0;

        dp[n + 1][0] = 0;
        dp[n + 1][1] = 0;

        // Process days from last day to first day.
        for (int day = n - 1; day >= 0; day--) {

            // ------------------------------------------------
            // STATE 0: NOT HOLDING A STOCK
            // ------------------------------------------------

            // OPTION 1:
            // Skip today.
            int skip =
                    dp[day + 1][0];

            // OPTION 2:
            // Buy today.
            //
            // Buying costs prices[day].
            // After buying, we are holding the stock tomorrow.
            int buy =
                    -prices[day]
                    + dp[day + 1][1];

            dp[day][0] = Math.max(skip, buy);

            // ------------------------------------------------
            // STATE 1: HOLDING A STOCK
            // ------------------------------------------------

            // OPTION 1:
            // Continue holding.
            int holdStock =
                    dp[day + 1][1];

            // OPTION 2:
            // Sell today.
            //
            // We receive prices[day].
            //
            // Cooldown means the next allowed action day
            // is day + 2.
            int sellStock =
                    prices[day]
                    + dp[day + 2][0];

            dp[day][1] = Math.max(holdStock, sellStock);
        }

        // We start on day 0 without holding any stock.
        return dp[0][0];
    }


    // --------------------------------------------------------
    // APPROACH 4: SPACE OPTIMIZED DP (O(1) SPACE)
    // --------------------------------------------------------

    /**
     * We do not need the entire dp table.
     *
     * Each day depends only on:
     *
     * - day + 1
     * - day + 2
     *
     * Therefore, we can maintain constant-size variables.
     *
     * BACKWARD DP VARIABLES:
     *
     * nextDayNotHolding:
     * dp[day + 1][0]
     *
     * nextDayHolding:
     * dp[day + 1][1]
     *
     * twoDaysAheadNotHolding:
     * dp[day + 2][0]
     *
     * For each day:
     *
     * currentNotHolding =
     *     max(nextDayNotHolding,
     *         -price + nextDayHolding)
     *
     * currentHolding =
     *     max(nextDayHolding,
     *         price + twoDaysAheadNotHolding)
     *
     * Then shift the variables.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */

    public int maxProfitSpaceOptimized(int[] prices) {

        if (prices == null || prices.length == 0) {
            return 0;
        }

        int n = prices.length;

        // Base state at day n:
        //
        // No future profit can be generated.
        int nextDayNotHolding = 0;
        int nextDayHolding = 0;

        // Represents dp[day + 2][0].
        //
        // Initially, day = n - 1.
        // Therefore, day + 2 = n + 1.
        int twoDaysAheadNotHolding = 0;

        // Process days backwards.
        for (int day = n - 1; day >= 0; day--) {

            int currentNotHolding;
            int currentHolding;

            // -----------------------------------------------
            // STATE 0: NOT HOLDING A STOCK
            // -----------------------------------------------

            // Option 1: Skip today.
            int skip =
                    nextDayNotHolding;

            // Option 2: Buy today.
            int buy =
                    -prices[day]
                    + nextDayHolding;

            currentNotHolding =
                    Math.max(skip, buy);

            // -----------------------------------------------
            // STATE 1: HOLDING A STOCK
            // -----------------------------------------------

            // Option 1: Continue holding.
            int holdStock =
                    nextDayHolding;

            // Option 2: Sell today.
            //
            // The cooldown requires us to use the state
            // from two days ahead.
            int sellStock =
                    prices[day]
                    + twoDaysAheadNotHolding;

            currentHolding =
                    Math.max(holdStock, sellStock);

            // -----------------------------------------------
            // SHIFT STATES FOR THE NEXT ITERATION
            // -----------------------------------------------

            // The current day becomes the next day
            // for the next backward iteration.
            twoDaysAheadNotHolding = nextDayNotHolding;

            nextDayNotHolding = currentNotHolding;
            nextDayHolding = currentHolding;
        }

        // We start on day 0 without holding a stock.
        return nextDayNotHolding;
    }


    // --------------------------------------------------------
    // APPROACH 5: THREE-STATE DP (YOUR SPACE-OPTIMIZED MODEL)
    // --------------------------------------------------------

    /**
     * This is the three-state formulation you provided.
     *
     * HOLD:
     * Maximum profit when holding a stock.
     *
     * SOLD:
     * Maximum profit when selling a stock today.
     *
     * REST:
     * Maximum profit when resting today and not holding.
     *
     * Transitions:
     *
     * hold = max(prevHold, prevRest - price)
     *
     * sold = prevHold + price
     *
     * rest = max(prevRest, prevSold)
     *
     * IMPORTANT:
     *
     * Buy only from prevRest.
     *
     * We do not buy from prevSold because that would allow
     * buying immediately after selling, violating cooldown.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */

    public int maxProfitThreeStates(int[] prices) {

        if (prices == null || prices.length == 0) {
            return 0;
        }

        // Day 0 initialization.
        //
        // We can buy on day 0.
        int hold = -prices[0];

        // We cannot actually sell on day 0.
        int sold = 0;

        // We can rest on day 0.
        int rest = 0;

        for (int day = 1; day < prices.length; day++) {

            // Preserve previous-day states.
            //
            // These are necessary because all transitions
            // must use values from the previous day.
            int previousHold = hold;
            int previousSold = sold;
            int previousRest = rest;

            // HOLD:
            //
            // Either continue holding,
            // or buy today from yesterday's REST state.
            hold = Math.max(
                    previousHold,
                    previousRest - prices[day]
            );

            // SOLD:
            //
            // Sell today using a stock held yesterday.
            sold = previousHold + prices[day];

            // REST:
            //
            // Either continue resting,
            // or enter rest after selling yesterday.
            rest = Math.max(
                    previousRest,
                    previousSold
            );
        }

        // We cannot finish while holding a stock.
        //
        // Therefore, compare SOLD and REST.
        return Math.max(sold, rest);
    }


    // --------------------------------------------------------
    // MAIN METHOD FOR TESTING
    // --------------------------------------------------------

    public static void main(String[] args) {

        Solution solution = new Solution();

        int[] prices = {1, 2, 3, 0, 2};

        System.out.println(
                "Pure Recursion       : "
                + solution.maxProfitRecursive(prices)
        );

        System.out.println(
                "Memoization          : "
                + solution.maxProfitMemoization(prices)
        );

        System.out.println(
                "Tabulation           : "
                + solution.maxProfitTabulation(prices)
        );

        System.out.println(
                "Space Optimized      : "
                + solution.maxProfitSpaceOptimized(prices)
        );

        System.out.println(
                "Three-State DP       : "
                + solution.maxProfitThreeStates(prices)
        );

        // Expected output for every approach:
        //
        // 3
    }
}

/*
 * ============================================================
 * COMPLEXITY COMPARISON
 * ============================================================
 *
 * Approach                  Time       Auxiliary Space
 * ------------------------------------------------------------
 * Pure Recursion            O(2^n)     O(n) stack
 * Memoization               O(n)        O(n) + stack
 * Tabulation                O(n)        O(n)
 * Space Optimized DP        O(n)        O(1)
 * Three-State DP            O(n)        O(1)
 *
 * ============================================================
 * INTERVIEW TAKEAWAY
 * ============================================================
 *
 * PATTERN:
 * State-based Dynamic Programming
 *
 * KEY CONSTRAINT:
 * Cooldown after selling
 *
 * RECURSIVE STATE:
 * day + holdingStock
 *
 * RECURSIVE SELL TRANSITION:
 * price[day] + solve(day + 2, notHolding)
 *
 * The day + 2 jump is the most important detail.
 *
 * SPACE-OPTIMIZED TRANSITION:
 *
 * hold = max(prevHold, prevRest - price)
 * sold = prevHold + price
 * rest = max(prevRest, prevSold)
 *
 * BEST FOR INTERVIEWS:
 *
 * 1. Derive the recursive state.
 * 2. Explain why selling jumps to day + 2.
 * 3. Add memoization.
 * 4. Convert to bottom-up DP.
 * 5. Optimize space.
 *
 * Your three-state solution is a particularly elegant
 * O(n) time and O(1) space implementation.
 */

















































import java.util.Arrays;

class BuySellStocksWithCooldown {

    public int maxProfit(int[] prices) {
        int n = prices.length;
        int[][] memo = new int[n][2];
        for (int i = 0; i < n; i++) {
            Arrays.fill(memo[i], -1);
        }
        return findMaxProfit(prices, 0, 0, memo);
    }

    private int findMaxProfit(int[] prices, int day, int hasStock, int[][] memo) {
        if (day >= prices.length) {
            return 0;
        }
        if (memo[day][hasStock] != -1) {
            return memo[day][hasStock];
        }
        int res;
        if (hasStock == 1) {
            int sellProfit = prices[day] + findMaxProfit(prices, day + 2, 0, memo);
            int doNothing = findMaxProfit(prices, day + 1, 1, memo);
            res = Math.max(sellProfit, doNothing);
        } else {
            int buyProfit = -prices[day] + findMaxProfit(prices, day + 1, 1, memo);
            int doNothing = findMaxProfit(prices, day + 1, 0, memo);
            res = Math.max(buyProfit, doNothing);
        }
        memo[day][hasStock] = res;
        return res;
    }

    public int maxProfit2(int[] prices) {
        int n = prices.length;
        if (n == 0)
            return 0;

        int[][] dp = new int[n + 2][2]; // +2 to safely handle cooldown case (day+2)

        for (int day = n - 1; day >= 0; day--) {
            // Case 0: Not holding a stock
            int buy = -prices[day] + dp[day + 1][1]; // Buy today
            int skipBuy = dp[day + 1][0]; // Do nothing
            dp[day][0] = Math.max(buy, skipBuy);

            // Case 1: Holding a stock
            int sell = prices[day] + dp[day + 2][0]; // Sell today and cooldown tomorrow
            int skipSell = dp[day + 1][1]; // Do nothing
            dp[day][1] = Math.max(sell, skipSell);
        }

        return dp[0][0]; // Start at day 0, not holding a stock
    }

    public int maxProfit3(int[] prices) {
        int n = prices.length;
        if (n == 0)
            return 0;

        int[] buy = new int[n]; // Max profit on day i if we buy/hold
        int[] sell = new int[n]; // Max profit on day i if we sell
        int[] cooldown = new int[n]; // Max profit on day i if we cooldown

        // Base cases
        buy[0] = -prices[0]; // If we buy on day 0
        sell[0] = 0; // Can't sell on day 0
        cooldown[0] = 0; // No profit on cooldown

        for (int i = 1; i < n; i++) {
            buy[i] = Math.max(buy[i - 1], cooldown[i - 1] - prices[i]); // buy or continue holding
            sell[i] = buy[i - 1] + prices[i]; // sell today
            cooldown[i] = Math.max(cooldown[i - 1], sell[i - 1]); // stay in cooldown or just sold
        }

        // The max profit will be the best of cooldown or sell on last day
        return Math.max(sell[n - 1], cooldown[n - 1]);
    }

}

// ✅ Key Idea: DP with States
// At every day i, we maintain 3 states:
// Hold: Max profit if you currently hold a stock.
// Sold: Max profit if you just sold today.
// Rest: Max profit if you're in cooldown (or resting, no stock).

class StockWithCooldown {

    // Time: O(n) — one pass
    // Space: O(1) — constant space (we don’t need to store arrays)
    public int maxProfit(int[] prices) {
        if (prices.length == 0)
            return 0;

        int n = prices.length;
        int hold = -prices[0]; // We bought stock on day 0
        int sold = 0; // We sold nothing yet
        int rest = 0; // Doing nothing

        for (int i = 1; i < n; i++) {
            int prevHold = hold;
            int prevSold = sold;
            int prevRest = rest;

            // Either keep holding or buy today (only if we rested yesterday)
            hold = Math.max(prevHold, prevRest - prices[i]);

            // Sell today: we must have been holding stock
            sold = prevHold + prices[i];

            // Rest today: either we rested yesterday or just sold
            rest = Math.max(prevRest, prevSold);
        }

        // The result must be in either rest or sold (can't end on a buy)
        return Math.max(sold, rest);
    }

    public int maxProfit2(int[] prices) {
        int n = prices.length;
        if (n == 0)
            return 0;

        int[][] dp = new int[n][3];

        // Base case: day 0
        dp[0][0] = -prices[0]; // Bought stock
        dp[0][1] = 0; // Can't sell on day 0
        dp[0][2] = 0; // Resting, no action

        for (int i = 1; i < n; i++) {
            // Hold: either we were already holding or we buy today from cooldown
            dp[i][0] = Math.max(dp[i - 1][0], dp[i - 1][2] - prices[i]);

            // Sell: only if we were holding yesterday
            dp[i][1] = dp[i - 1][0] + prices[i];

            // Rest: either we were resting or just sold
            dp[i][2] = Math.max(dp[i - 1][1], dp[i - 1][2]);
        }

        // On the last day, we can’t end in 'holding' state
        return Math.max(dp[n - 1][1], dp[n - 1][2]);
    }

}
