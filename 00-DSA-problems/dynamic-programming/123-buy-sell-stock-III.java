import java.util.Arrays;

class BuySellStockMax3 {

    /*
     * ============================================================
     * PROBLEM: BEST TIME TO BUY AND SELL STOCK III (LeetCode 123)
     * ============================================================
     *
     * Given an array prices where prices[i] represents the stock
     * price on day i, find the maximum profit.
     *
     * You are allowed to complete AT MOST TWO TRANSACTIONS.
     *
     * A transaction consists of:
     *
     * 1. Buying one stock.
     * 2. Selling that stock later.
     *
     * RULES:
     *
     * - You cannot hold multiple stocks simultaneously.
     * - You must sell before buying again.
     * - You can complete at most two buy-sell transactions.
     * - You can choose to do nothing on any day.
     *
     * Example:
     *
     * prices = [3, 3, 5, 0, 0, 3, 1, 4]
     *
     * Transaction 1:
     * Buy at 0, sell at 3
     * Profit = 3
     *
     * Transaction 2:
     * Buy at 1, sell at 4
     * Profit = 3
     *
     * Total profit = 6
     *
     * ------------------------------------------------------------
     * CORE DP IDEA
     * ------------------------------------------------------------
     *
     * On every day, we need to know:
     *
     * 1. Which day are we currently processing?
     * 2. Are we currently holding a stock?
     * 3. How many transactions have we completed?
     *
     * These three values completely describe our state.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * findMaxProfit(day, holdingStock, transactionsCompleted)
     *
     * represents:
     *
     * Maximum additional profit we can earn starting from
     * the given day, assuming:
     *
     * - holdingStock tells us whether we currently own a stock.
     * - transactionsCompleted tells us how many sell operations
     *   have already completed transactions.
     *
     * holdingStock:
     *
     * 0 -> We do not currently hold a stock.
     * 1 -> We currently hold a stock.
     *
     * transactionsCompleted:
     *
     * 0 -> No transaction completed yet.
     * 1 -> One transaction completed.
     * 2 -> Two transactions completed.
     *
     * ------------------------------------------------------------
     * WHY COUNT SELL OPERATIONS?
     * ------------------------------------------------------------
     *
     * A transaction is completed when we SELL.
     *
     * Buying starts a transaction.
     * Selling completes it.
     *
     * Therefore, we increment transactionsCompleted when selling.
     *
     * We do not increment it while buying.
     *
     * ------------------------------------------------------------
     * ACTIONS
     * ------------------------------------------------------------
     *
     * CASE 1: NOT HOLDING A STOCK
     *
     * We have two choices:
     *
     * A. BUY:
     *
     *    We pay prices[day].
     *
     *    Profit contribution = -prices[day]
     *
     *    After buying:
     *
     *    holdingStock = 1
     *    transactionsCompleted remains unchanged
     *
     * B. SKIP:
     *
     *    We do nothing.
     *
     *    Profit contribution = 0
     *
     *    State remains:
     *
     *    holdingStock = 0
     *    transactionsCompleted unchanged
     *
     * ------------------------------------------------------------
     * CASE 2: HOLDING A STOCK
     * ------------------------------------------------------------
     *
     * We have two choices:
     *
     * A. SELL:
     *
     *    We receive prices[day].
     *
     *    Profit contribution = +prices[day]
     *
     *    After selling:
     *
     *    holdingStock = 0
     *    transactionsCompleted = transactionsCompleted + 1
     *
     * B. HOLD:
     *
     *    We do nothing.
     *
     *    Profit contribution = 0
     *
     *    State remains:
     *
     *    holdingStock = 1
     *    transactionsCompleted unchanged
     *
     * ------------------------------------------------------------
     * TRANSITIONS
     * ------------------------------------------------------------
     *
     * If holdingStock == 0:
     *
     * BUY:
     * -prices[day] + helper(day + 1, 1, transactionsCompleted)
     *
     * SKIP:
     * helper(day + 1, 0, transactionsCompleted)
     *
     * Therefore:
     *
     * dp[day][0][transactionsCompleted] =
     *
     * max(
     *     -prices[day] + dp[day + 1][1][transactionsCompleted],
     *     dp[day + 1][0][transactionsCompleted]
     * )
     *
     * ------------------------------------------------------------
     *
     * If holdingStock == 1:
     *
     * SELL:
     * prices[day] + helper(day + 1, 0, transactionsCompleted + 1)
     *
     * HOLD:
     * helper(day + 1, 1, transactionsCompleted)
     *
     * Therefore:
     *
     * dp[day][1][transactionsCompleted] =
     *
     * max(
     *     prices[day] + dp[day + 1][0][transactionsCompleted + 1],
     *     dp[day + 1][1][transactionsCompleted]
     * )
     *
     * ------------------------------------------------------------
     * BASE CASES
     * ------------------------------------------------------------
     *
     * CASE 1: No days remain.
     *
     * If day == prices.length:
     *
     * Return 0.
     *
     * There are no future actions that can generate profit.
     *
     * Any stock still being held at the end cannot generate
     * additional profit because it has not been sold.
     *
     * CASE 2: Two transactions are already completed.
     *
     * If transactionsCompleted == 2:
     *
     * Return 0.
     *
     * We are not allowed to complete any more transactions.
     *
     * ------------------------------------------------------------
     * INITIAL STATE
     * ------------------------------------------------------------
     *
     * We begin at:
     *
     * day = 0
     * holdingStock = 0
     * transactionsCompleted = 0
     *
     * We have no stock and have not completed any transactions.
     *
     * The answer is:
     *
     * helper(0, 0, 0)
     *
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * We explore every possible sequence of buy, sell, and skip
     * decisions.
     *
     * At each day:
     *
     * - If not holding, choose BUY or SKIP.
     * - If holding, choose SELL or HOLD.
     *
     * We recursively calculate the profit from the next day
     * for every possible choice.
     *
     * We return the maximum profit.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(2^n)
     *
     * At every day, recursion can branch into two choices.
     *
     * There can be exponentially many paths in the recursion tree.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * Maximum recursion depth is n.
     *
     * No DP table is allocated.
     */

    public int maxProfitRecursive(int[] prices) {

        int totalDays = prices.length;

        // Start on day 0.
        //
        // We initially:
        // - Do not hold a stock.
        // - Have completed zero transactions.
        return findMaxProfitRecursive(
                prices,
                0,
                0,
                0,
                totalDays
        );
    }

    private int findMaxProfitRecursive(
            int[] prices,
            int day,
            int holdingStock,
            int transactionsCompleted,
            int totalDays
    ) {

        // BASE CASE 1:
        //
        // No days remain.
        //
        // We cannot perform any more actions.
        // Therefore, no additional profit can be earned.
        if (day == totalDays) {
            return 0;
        }

        // BASE CASE 2:
        //
        // We have already completed two transactions.
        //
        // No additional transactions are allowed.
        if (transactionsCompleted == 2) {
            return 0;
        }

        // CASE 1:
        //
        // We currently do NOT hold a stock.
        //
        // We can either:
        //
        // 1. BUY the stock.
        // 2. SKIP the current day.
        if (holdingStock == 0) {

            // OPTION 1: BUY
            //
            // Buying costs prices[day].
            //
            // Therefore, the immediate profit is negative.
            //
            // After buying:
            // holdingStock becomes 1.
            //
            // The number of completed transactions remains unchanged.
            int buyProfit =
                    -prices[day]
                            + findMaxProfitRecursive(
                                    prices,
                                    day + 1,
                                    1,
                                    transactionsCompleted,
                                    totalDays
                            );

            // OPTION 2: SKIP
            //
            // Do nothing today.
            //
            // We still do not hold a stock.
            // The number of completed transactions remains unchanged.
            int skipProfit =
                    findMaxProfitRecursive(
                            prices,
                            day + 1,
                            0,
                            transactionsCompleted,
                            totalDays
                    );

            // Choose the action that gives the maximum profit.
            return Math.max(buyProfit, skipProfit);
        }

        // CASE 2:
        //
        // We currently HOLD a stock.
        //
        // We can either:
        //
        // 1. SELL the stock.
        // 2. HOLD the stock and wait.
        else {

            // OPTION 1: SELL
            //
            // Selling gives us prices[day].
            //
            // Immediate profit = prices[day]
            //
            // After selling:
            // holdingStock becomes 0.
            //
            // We have completed one transaction,
            // so transactionsCompleted increases by 1.
            int sellProfit =
                    prices[day]
                            + findMaxProfitRecursive(
                                    prices,
                                    day + 1,
                                    0,
                                    transactionsCompleted + 1,
                                    totalDays
                            );

            // OPTION 2: HOLD
            //
            // We do not sell today.
            //
            // We continue holding the stock.
            //
            // The transaction count remains unchanged.
            int holdProfit =
                    findMaxProfitRecursive(
                            prices,
                            day + 1,
                            1,
                            transactionsCompleted,
                            totalDays
                    );

            // Choose whether to sell today or continue holding.
            return Math.max(sellProfit, holdProfit);
        }
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (RECURSION + MEMOIZATION)
     * ============================================================
     *
     * Pure recursion repeatedly calculates the same states.
     *
     * For example:
     *
     * findMaxProfit(day = 5, holdingStock = 0, count = 1)
     *
     * can be reached through different buy/sell/skip decisions.
     *
     * But its answer is always the same:
     *
     * Maximum profit from day 5 onward,
     * given that we do not hold a stock and have completed
     * one transaction.
     *
     * Therefore, calculate each state only once.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * memo[day][holdingStock][transactionsCompleted]
     *
     * stores the maximum additional profit possible from
     * the given state.
     *
     * ------------------------------------------------------------
     * WHY memo[n][2][3]?
     * ------------------------------------------------------------
     *
     * First dimension:
     *
     * n days means day indices from 0 to n - 1.
     *
     * We allocate n rows because the base case day == n
     * returns before memo is accessed.
     *
     * Second dimension:
     *
     * holdingStock can be 0 or 1.
     *
     * Third dimension:
     *
     * transactionsCompleted can be 0, 1, or 2.
     *
     * The count == 2 base case returns before memo access.
     *
     * ------------------------------------------------------------
     * WHY INITIALIZE WITH -1?
     * ------------------------------------------------------------
     *
     * Every valid maximum profit is non-negative because
     * we can always choose to skip all actions.
     *
     * Therefore:
     *
     * -1 means that the state has not been computed.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * There are:
     *
     * n * 2 * 3 = 6n
     *
     * possible states.
     *
     * Each state performs O(1) work.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n) memoization table.
     * O(n) recursion stack.
     *
     * Total: O(n)
     */

    public int maxProfitMemoization(int[] prices) {

        int totalDays = prices.length;

        // memo[day][holdingStock][transactionsCompleted]
        //
        // Stores the maximum additional profit possible
        // from each state.
        int[][][] memo = new int[totalDays][2][3];

        // Initialize every state to -1.
        //
        // -1 means the state has not been calculated.
        for (int day = 0; day < totalDays; day++) {

            for (int holdingStock = 0; holdingStock <= 1; holdingStock++) {

                Arrays.fill(memo[day][holdingStock], -1);
            }
        }

        // Initial state:
        //
        // day = 0
        // holdingStock = 0
        // transactionsCompleted = 0
        return findMaxProfitMemoization(
                prices,
                0,
                0,
                0,
                totalDays,
                memo
        );
    }

    private int findMaxProfitMemoization(
            int[] prices,
            int day,
            int holdingStock,
            int transactionsCompleted,
            int totalDays,
            int[][][] memo
    ) {

        // BASE CASE 1:
        //
        // No days remain.
        if (day == totalDays) {
            return 0;
        }

        // BASE CASE 2:
        //
        // We already completed two transactions.
        if (transactionsCompleted == 2) {
            return 0;
        }

        // If the state was already calculated,
        // return the cached result.
        if (memo[day][holdingStock][transactionsCompleted] != -1) {

            return memo[day][holdingStock][transactionsCompleted];
        }

        // We are not holding a stock.
        //
        // Choices:
        // BUY or SKIP.
        if (holdingStock == 0) {

            // BUY:
            //
            // Pay today's price.
            // Move to the next day holding a stock.
            int buyProfit =
                    -prices[day]
                            + findMaxProfitMemoization(
                                    prices,
                                    day + 1,
                                    1,
                                    transactionsCompleted,
                                    totalDays,
                                    memo
                            );

            // SKIP:
            //
            // Move to the next day without buying.
            int skipProfit =
                    findMaxProfitMemoization(
                            prices,
                            day + 1,
                            0,
                            transactionsCompleted,
                            totalDays,
                            memo
                    );

            // Cache the best result for this state.
            memo[day][holdingStock][transactionsCompleted] =
                    Math.max(buyProfit, skipProfit);
        }

        // We are holding a stock.
        //
        // Choices:
        // SELL or HOLD.
        else {

            // SELL:
            //
            // Receive today's price.
            // Complete one transaction.
            // Move to the next day without holding a stock.
            int sellProfit =
                    prices[day]
                            + findMaxProfitMemoization(
                                    prices,
                                    day + 1,
                                    0,
                                    transactionsCompleted + 1,
                                    totalDays,
                                    memo
                            );

            // HOLD:
            //
            // Continue holding the stock.
            // Do not complete a transaction yet.
            int holdProfit =
                    findMaxProfitMemoization(
                            prices,
                            day + 1,
                            1,
                            transactionsCompleted,
                            totalDays,
                            memo
                    );

            // Cache the best result for this state.
            memo[day][holdingStock][transactionsCompleted] =
                    Math.max(sellProfit, holdProfit);
        }

        // Return the computed result.
        return memo[day][holdingStock][transactionsCompleted];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (3D TABULATION)
     * ============================================================
     *
     * Instead of recursion, we calculate every DP state
     * iteratively from the last day toward the first day.
     *
     * ------------------------------------------------------------
     * DP STATE
     * ------------------------------------------------------------
     *
     * dp[day][holdingStock][transactionsCompleted]
     *
     * represents:
     *
     * Maximum additional profit starting from day,
     * given the current holding state and completed
     * transaction count.
     *
     * ------------------------------------------------------------
     * BASE CASE
     * ------------------------------------------------------------
     *
     * We need an additional day after the last actual day.
     *
     * dp[n][holdingStock][transactionsCompleted] = 0
     *
     * This represents:
     *
     * No days remain, so no additional profit can be earned.
     *
     * Java automatically initializes the last day row
     * to zero because it is an int array.
     *
     * ------------------------------------------------------------
     * WHY ITERATE BACKWARD?
     * ------------------------------------------------------------
     *
     * The current day depends on the next day:
     *
     * dp[day + 1][...]
     *
     * Therefore, we must calculate the next day before
     * calculating the current day.
     *
     * We process:
     *
     * n - 1
     * n - 2
     * ...
     * 0
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * If holdingStock == 0:
     *
     * BUY:
     * -prices[day] + dp[day + 1][1][transactionsCompleted]
     *
     * SKIP:
     * dp[day + 1][0][transactionsCompleted]
     *
     * If holdingStock == 1:
     *
     * SELL:
     * prices[day] + dp[day + 1][0][transactionsCompleted + 1]
     *
     * HOLD:
     * dp[day + 1][1][transactionsCompleted]
     *
     * ------------------------------------------------------------
     * WHY transactionsCompleted < 2?
     * ------------------------------------------------------------
     *
     * We only need to calculate states where:
     *
     * transactionsCompleted = 0 or 1.
     *
     * When count == 2, the base case returns zero.
     *
     * The DP array still has a third count dimension
     * so that selling the second transaction can safely
     * access dp[day + 1][0][2].
     *
     * ------------------------------------------------------------
     * ANSWER
     * ------------------------------------------------------------
     *
     * dp[0][0][0]
     *
     * We start on day 0, holding no stock,
     * with zero completed transactions.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * Each day has a constant number of states.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * The 3D table contains n * 2 * 3 states.
     */

    public int maxProfitTabulation(int[] prices) {

        int totalDays = prices.length;

        // dp[day][holdingStock][transactionsCompleted]
        //
        // Stores the maximum additional profit possible
        // from the specified state.
        //
        // totalDays + 1 is required because day == totalDays
        // represents the state where no days remain.
        int[][][] dp = new int[totalDays + 1][2][3];

        // BASE CASE:
        //
        // dp[totalDays][holdingStock][transactionsCompleted] = 0
        //
        // Java initializes all int values to zero.
        //
        // We do not need to explicitly initialize the final row.

        // Process days from the last day toward the first day.
        for (int day = totalDays - 1; day >= 0; day--) {

            // We can either hold a stock or not hold a stock.
            for (int holdingStock = 0; holdingStock <= 1; holdingStock++) {

                // We only calculate states where fewer than
                // two transactions have been completed.
                for (int transactionsCompleted = 0;
                     transactionsCompleted < 2;
                     transactionsCompleted++) {

                    // CASE 1:
                    //
                    // We are not holding a stock.
                    //
                    // Choices:
                    // BUY or SKIP.
                    if (holdingStock == 0) {

                        // BUY:
                        //
                        // Pay today's price.
                        //
                        // Tomorrow we hold a stock.
                        //
                        // Completed transaction count is unchanged.
                        int buyProfit =
                                -prices[day]
                                        + dp[day + 1][1][transactionsCompleted];

                        // SKIP:
                        //
                        // Do nothing today.
                        //
                        // Tomorrow we still do not hold a stock.
                        int skipProfit =
                                dp[day + 1][0][transactionsCompleted];

                        // Store the maximum profit for this state.
                        dp[day][holdingStock][transactionsCompleted] =
                                Math.max(buyProfit, skipProfit);
                    }

                    // CASE 2:
                    //
                    // We are holding a stock.
                    //
                    // Choices:
                    // SELL or HOLD.
                    else {

                        // SELL:
                        //
                        // Receive today's price.
                        //
                        // Tomorrow we no longer hold a stock.
                        //
                        // One transaction is completed.
                        int sellProfit =
                                prices[day]
                                        + dp[day + 1][0][transactionsCompleted + 1];

                        // HOLD:
                        //
                        // Keep the stock.
                        //
                        // Tomorrow we are still holding it.
                        //
                        // Transaction count remains unchanged.
                        int holdProfit =
                                dp[day + 1][1][transactionsCompleted];

                        // Store the maximum profit for this state.
                        dp[day][holdingStock][transactionsCompleted] =
                                Math.max(sellProfit, holdProfit);
                    }
                }
            }
        }

        // Initial state:
        //
        // Day 0
        // Not holding a stock
        // Zero completed transactions
        return dp[0][0][0];
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP (2 DAY STATES)
     * ============================================================
     *
     * The 3D tabulation solution uses:
     *
     * O(n) space.
     *
     * But observe the transition:
     *
     * dp[day][holdingStock][transactionsCompleted]
     *
     * depends only on:
     *
     * dp[day + 1][...]
     *
     * We do not need to store every day.
     *
     * We only need:
     *
     * 1. The DP state for the next day.
     * 2. The DP state for the current day.
     *
     * ------------------------------------------------------------
     * STATE
     * ------------------------------------------------------------
     *
     * nextDay[holdingStock][transactionsCompleted]
     *
     * represents the maximum profit possible starting
     * from the next day.
     *
     * currentDay[holdingStock][transactionsCompleted]
     *
     * represents the maximum profit possible starting
     * from the current day.
     *
     * ------------------------------------------------------------
     * INITIALIZATION
     * ------------------------------------------------------------
     *
     * Initially, nextDay represents the state after
     * the last actual day.
     *
     * No days remain.
     *
     * Therefore:
     *
     * nextDay[holdingStock][transactionsCompleted] = 0
     *
     * ------------------------------------------------------------
     * TRANSITION
     * ------------------------------------------------------------
     *
     * For each day:
     *
     * Calculate all currentDay states using nextDay states.
     *
     * After finishing the current day:
     *
     * nextDay = currentDay
     *
     * Then move to the previous day.
     *
     * ------------------------------------------------------------
     * WHY CREATE A NEW currentDay ARRAY?
     * ------------------------------------------------------------
     *
     * We must calculate every current-day state using
     * values from the next day.
     *
     * If we overwrite nextDay while calculating currentDay,
     * some transitions might accidentally use values
     * from the current day instead of the next day.
     *
     * Therefore, we calculate into a separate array.
     *
     * Once the entire current day is calculated,
     * it becomes the nextDay state for the next iteration.
     *
     * ------------------------------------------------------------
     * TIME COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(n)
     *
     * Each day contains a constant number of states.
     *
     * ------------------------------------------------------------
     * SPACE COMPLEXITY
     * ------------------------------------------------------------
     *
     * O(1)
     *
     * We store two arrays of size 2 * 3.
     *
     * The memory usage does not grow with the number of days.
     */

    public int maxProfitSpaceOptimized(int[] prices) {

        int totalDays = prices.length;

        // nextDay[holdingStock][transactionsCompleted]
        //
        // Initially represents the state after the last day.
        //
        // No days remain, so all values are zero.
        int[][] nextDay = new int[2][3];

        // Process the days backward.
        for (int day = totalDays - 1; day >= 0; day--) {

            // Store the results for the current day separately.
            //
            // We must not overwrite nextDay until every state
            // for the current day has been calculated.
            int[][] currentDay = new int[2][3];

            // Calculate states where no stock is held
            // and states where a stock is held.
            for (int holdingStock = 0; holdingStock <= 1; holdingStock++) {

                // We only need transaction counts 0 and 1.
                //
                // Count 2 is a terminal state with zero
                // additional profit.
                for (int transactionsCompleted = 0;
                     transactionsCompleted < 2;
                     transactionsCompleted++) {

                    // CASE 1:
                    //
                    // We are not holding a stock.
                    //
                    // Choices:
                    // BUY or SKIP.
                    if (holdingStock == 0) {

                        // BUY:
                        //
                        // Pay today's price.
                        //
                        // Next day we hold a stock.
                        //
                        // Completed transactions remain unchanged.
                        int buyProfit =
                                -prices[day]
                                        + nextDay[1][transactionsCompleted];

                        // SKIP:
                        //
                        // Do nothing today.
                        //
                        // Next day we still do not hold a stock.
                        int skipProfit =
                                nextDay[0][transactionsCompleted];

                        // Store the best profit for this state.
                        currentDay[holdingStock][transactionsCompleted] =
                                Math.max(buyProfit, skipProfit);
                    }

                    // CASE 2:
                    //
                    // We are holding a stock.
                    //
                    // Choices:
                    // SELL or HOLD.
                    else {

                        // SELL:
                        //
                        // Receive today's price.
                        //
                        // Next day we no longer hold a stock.
                        //
                        // One transaction is completed.
                        int sellProfit =
                                prices[day]
                                        + nextDay[0][transactionsCompleted + 1];

                        // HOLD:
                        //
                        // Continue holding the stock.
                        //
                        // Next day we still hold a stock.
                        //
                        // Completed transaction count is unchanged.
                        int holdProfit =
                                nextDay[1][transactionsCompleted];

                        // Store the best profit for this state.
                        currentDay[holdingStock][transactionsCompleted] =
                                Math.max(sellProfit, holdProfit);
                    }
                }
            }

            // The current day has now been completely calculated.
            //
            // It becomes the nextDay state when processing
            // the previous day.
            nextDay = currentDay;
        }

        // Initial state:
        //
        // Day 0
        // Not holding a stock
        // Zero completed transactions
        //
        // nextDay now contains the results for day 0.
        return nextDay[0][0];
    }
}


















































import java.util.Arrays;

class BuySellStockMax3 {

    public int maxProfit(int[] prices) {
        int n = prices.length;
        int[][][] memo = new int[n][2][3];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < 2; j++) {
                Arrays.fill(memo[i][j], -1);
            }
        }
        return findMaxProfit(prices, 0, 0, 0, memo);
    }

    private int findMaxProfit(int[] prices, int day, int hasStock, int count, int[][][] memo) {
        if (day >= prices.length || count >= 2) {
            return 0;
        }
        if (memo[day][hasStock][count] != -1) {
            return memo[day][hasStock][count];
        }
        if (hasStock == 1) {
            int sellProfit = prices[day] + findMaxProfit(prices, day + 1, 0, count + 1, memo);
            int doNothing = findMaxProfit(prices, day + 1, 1, count, memo);
            memo[day][hasStock][count] = Math.max(sellProfit, doNothing);
        } else {
            int buyProfit = (-prices[day]) + findMaxProfit(prices, day + 1, 1, count, memo);
            int doNothing = findMaxProfit(prices, day + 1, 0, count, memo);
            memo[day][hasStock][count] = Math.max(buyProfit, doNothing);
        }
        return memo[day][hasStock][count];
    }

}

class BuySellStockMax3_1 {

    public int maxProfit(int[] prices) {
        int n = prices.length;
        int[][][] dp = new int[n + 1][2][3];

        for (int day = n - 1; day >= 0; day--) {
            for (int hasStock = 0; hasStock <= 1; hasStock++) {
                for (int txnCount = 0; txnCount < 2; txnCount++) {
                    if (hasStock == 1) {
                        int sell = prices[day] + dp[day + 1][0][txnCount + 1];
                        int hold = dp[day + 1][1][txnCount];
                        dp[day][hasStock][txnCount] = Math.max(
                                sell, hold);
                    } else {
                        int buy = -prices[day] + dp[day + 1][1][txnCount];
                        int skip = dp[day + 1][0][txnCount];
                        dp[day][hasStock][txnCount] = Math.max(
                                buy, skip);
                    }
                }
            }
        }
        return dp[0][0][0];
    }
}

// If we have a stock:
// 💰 Sell it today → gain + prices[day], go to hasStock=0,txnCount+1
// 😐 Hold it → stay at hasStock=1, same txnCount

// If we don’t have a stock:
// 💸 Buy it today → spend-prices[day], go to hasStock=1, same txnCount
// 🛑 Do nothing → stay at hasStock=0, same txnCount

class BuySellStockMax3_3 {
    public int maxProfit(int[] prices) {
        int buy1 = Integer.MAX_VALUE, sell1 = 0;
        int buy2 = Integer.MAX_VALUE, sell2 = 0;
        for (int price : prices) {
            buy1 = Math.min(buy1, price);
            sell1 = Math.max(sell1, price - buy1);
            buy2 = Math.min(buy2, price - sell1);
            sell2 = Math.max(sell2, price - buy2);
        }
        return sell2;
    }
}

class BuySellStockMax3_4 {
    public int maxProfit(int[] prices) {
        int buy1 = Integer.MIN_VALUE, sell1 = 0;
        int buy2 = Integer.MIN_VALUE, sell2 = 0;
        for (int price : prices) {
            buy1 = Math.max(buy1, -price);
            sell1 = Math.max(sell1, buy1 + price);
            buy2 = Math.max(buy2, sell1 - price);
            sell2 = Math.max(sell2, buy2 + price);
        }
        return sell2;
    }
}

// 🧠 Understanding the Problem Deeply
// You can make at most two transactions, and you can’t overlap them.
// This is equivalent to:
// “Pick two non-overlapping windows (buy low, sell high) to maximize total
// profit.”
// If you were allowed only 1 transaction, the best strategy is simple:
// Track the lowest price so far, and at each point check price - minPrice.

// 🔄 Break the Problem into Two Transactions
// Now extend this:
// First, track the best 1st transaction profit you can make up to today.

// Then, use the profit from the 1st transaction as an offset to do the 2nd
// transaction.

// Let’s walk through this idea using variables:

// ✅ Step-by-Step Intuition
// Step 1: Track the best profit from the first transaction
// buy1 = max(-price): we want to buy low
// sell1 = max(sell1, price + buy1): sell for max profit

// buy1 = lowest price so far (but as -price, because we eventually want to add
// it during sell)

// sell1 = maximum profit we could get from the first sell

// Step 2: Use the profit from the first sell to do the second buy
// Now the trick: we use the profit from the first transaction as a discount for
// our second buy:
// buy2 = max(buy2, sell1 - price)

// Here’s the intuition:
// I already made sell1 profit.

// Now I want to buy again — effectively, I’m reducing the cost of this buy by
// my previous gain.

// Step 3: Track second sell
// sell2 = max(sell2, buy2 + price)

// Just like before — we sell to lock in the second profit.

// 🧱 Putting It All Together
// int buy1 = Integer.MIN_VALUE;
// int sell1 = 0;
// int buy2 = Integer.MIN_VALUE;
// int sell2 = 0;

// for (int price : prices) {
// buy1 = Math.max(buy1, -price); // Best price to buy first stock
// sell1 = Math.max(sell1, buy1 + price); // Best profit from first sell
// buy2 = Math.max(buy2, sell1 - price); // Use profit from 1st to buy 2nd
// sell2 = Math.max(sell2, buy2 + price); // Final sell to get total profit
// }
// return sell2;

// 🔁 Analogy
// Think of it as reinvesting:
// First investment: buy low, sell high → pocket some profit.

// Take the profit, reinvest into second stock.

// Sell again.

// It’s greedy in that at each day you're just updating the best scenario so far
// for each phase of the two transactions.

// ✨ Summary
// This is a distilled version of DP:
// Instead of using a table to track all states, we only track the best state at
// each stage using 4 variables.

// It works because the states are linear and transitions are simple.
