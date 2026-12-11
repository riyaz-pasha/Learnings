import java.util.*;

/**
 * LeetCode 322 - Coin Change
 *
 * Given an integer array coins representing coin denominations
 * and an integer amount, return the minimum number of coins
 * required to make up that amount.
 *
 * If the amount cannot be formed, return -1.
 *
 * You may use each coin denomination unlimited times.
 *
 * Example 1:
 *
 * coins = [1, 2, 5]
 * amount = 11
 *
 * 11 = 5 + 5 + 1
 *
 * Answer = 3
 *
 * Example 2:
 *
 * coins = [2]
 * amount = 3
 *
 * Cannot form 3 using denomination 2.
 *
 * Answer = -1
 *
 * Example 3:
 *
 * coins = [1]
 * amount = 0
 *
 * Answer = 0
 *
 * ============================================================
 * APPROACHES
 * ============================================================
 *
 * 1. Pure Recursion
 * 2. Top-Down DP (Memoization using Map)
 * 3. Top-Down DP (Memoization using Array)
 * 4. Bottom-Up DP (2D Tabulation)
 * 5. Bottom-Up DP (1D Space Optimized)
 * 6. BFS (Shortest Path)
 *
 * ============================================================
 * CORE INTUITION
 * ============================================================
 *
 * This is the Minimum Coin Change problem.
 *
 * We have different coin denominations.
 *
 * We can use each denomination unlimited times.
 *
 * We need to minimize the number of coins required
 * to form the target amount.
 *
 * Example:
 *
 * coins = [1, 2, 5]
 * amount = 11
 *
 * Possible choices for the final coin:
 *
 * 1:
 *   We need to form 10 using minimum coins.
 *
 * 2:
 *   We need to form 9 using minimum coins.
 *
 * 5:
 *   We need to form 6 using minimum coins.
 *
 * We try every possible final coin and choose
 * the one that gives the minimum count.
 *
 * ============================================================
 * DP STATE
 * ============================================================
 *
 * dp[x] = minimum number of coins required to form amount x.
 *
 * Base Case:
 *
 * dp[0] = 0
 *
 * Zero coins are needed to form amount zero.
 *
 * Transition:
 *
 * dp[x] = min(dp[x], 1 + dp[x - coin])
 *
 * For every coin <= x:
 *
 * 1. Select the coin.
 * 2. Reduce the remaining amount by coin.
 * 3. Solve the remaining amount optimally.
 * 4. Add one to count the coin selected.
 *
 * ============================================================
 * IMPORTANT SENTINEL VALUE
 * ============================================================
 *
 * We use Integer.MAX_VALUE to represent an impossible state.
 *
 * For example:
 *
 * coins = [2]
 * amount = 3
 *
 * We cannot form amount 1.
 *
 * Therefore:
 *
 * dp[1] = Integer.MAX_VALUE
 *
 * If we blindly calculate:
 *
 * Integer.MAX_VALUE + 1
 *
 * It overflows and becomes a negative integer.
 *
 * Therefore, we MUST check:
 *
 * if (remainingResult != Integer.MAX_VALUE)
 *
 * before adding one.
 *
 * An alternative is to use:
 *
 * amount + 1
 *
 * as infinity.
 *
 * Since the coin denomination 1 is not guaranteed,
 * amount + 1 is a safe upper sentinel:
 *
 * Any achievable amount can always be formed using
 * at most amount coins, provided coin 1 is available.
 *
 * If amount is not achievable, amount + 1 remains
 * a value larger than any valid answer.
 *
 * ============================================================
 * APPROACH 1: PURE RECURSION
 * ============================================================
 *
 * State:
 *
 * solve(amount)
 *
 * Base Cases:
 *
 * amount == 0:
 *   Return 0.
 *
 * amount < 0:
 *   Return infinity because this amount is invalid.
 *
 * Transition:
 *
 * For every coin:
 *
 * solve(amount - coin) + 1
 *
 * Return the minimum.
 *
 * Time Complexity:
 *
 * Exponential in the worst case.
 *
 * Space Complexity:
 *
 * O(amount) recursion stack in the worst case.
 */

public class Solution {

    // --------------------------------------------------------
    // APPROACH 1: PURE RECURSION
    // --------------------------------------------------------

    public int coinChangeRecursive(int[] coins, int amount) {

        int result = solveRecursive(coins, amount);

        // If the result is infinity, amount is impossible.
        return result == Integer.MAX_VALUE ? -1 : result;
    }

    private int solveRecursive(int[] coins, int remainingAmount) {

        // Base case:
        // Zero amount requires zero coins.
        if (remainingAmount == 0) {
            return 0;
        }

        // Negative amount cannot be formed.
        if (remainingAmount < 0) {
            return Integer.MAX_VALUE;
        }

        int minimumCoins = Integer.MAX_VALUE;

        // Try every denomination as the final coin.
        for (int coin : coins) {

            // Form the remaining amount after selecting this coin.
            int remainingResult =
                    solveRecursive(coins, remainingAmount - coin);

            // Avoid Integer.MAX_VALUE + 1 overflow.
            if (remainingResult != Integer.MAX_VALUE) {

                // Add one for the coin selected.
                int totalCoins = remainingResult + 1;

                minimumCoins =
                        Math.min(minimumCoins, totalCoins);
            }
        }

        return minimumCoins;
    }


    // --------------------------------------------------------
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION USING MAP)
    // --------------------------------------------------------

    /**
     * This is the approach from your original code.
     *
     * memo[amount] = minimum coins required to form amount.
     *
     * We cache results for each remaining amount.
     *
     * Why Map?
     *
     * We only store states that are actually reached.
     *
     * Why can we use amount as the only state?
     *
     * Because the available coin denominations do not change.
     * Every recursive call can use every denomination.
     *
     * Therefore, the answer depends only on remaining amount.
     *
     * Time Complexity:
     *
     * O(amount * coins.length)
     *
     * Each amount state is computed once.
     * Each state tries all coin denominations.
     *
     * Space Complexity:
     *
     * O(amount) memo + O(amount) recursion stack.
     */

    public int coinChangeMemoMap(int[] coins, int amount) {

        Map<Integer, Integer> memo = new HashMap<>();

        int result = solveMemoMap(coins, amount, memo);

        return result == Integer.MAX_VALUE ? -1 : result;
    }

    private int solveMemoMap(
            int[] coins,
            int remainingAmount,
            Map<Integer, Integer> memo) {

        // Base case.
        if (remainingAmount == 0) {
            return 0;
        }

        // Invalid state.
        if (remainingAmount < 0) {
            return Integer.MAX_VALUE;
        }

        // Return previously computed state.
        if (memo.containsKey(remainingAmount)) {
            return memo.get(remainingAmount);
        }

        int minimumCoins = Integer.MAX_VALUE;

        // Try every possible final coin.
        for (int coin : coins) {

            int remainingResult =
                    solveMemoMap(
                            coins,
                            remainingAmount - coin,
                            memo
                    );

            // Avoid integer overflow.
            if (remainingResult != Integer.MAX_VALUE) {

                int totalCoins = remainingResult + 1;

                minimumCoins =
                        Math.min(minimumCoins, totalCoins);
            }
        }

        // Cache the minimum number of coins for this amount.
        memo.put(remainingAmount, minimumCoins);

        return minimumCoins;
    }


    // --------------------------------------------------------
    // APPROACH 3: TOP-DOWN DP (MEMOIZATION USING ARRAY)
    // --------------------------------------------------------

    /**
     * Instead of a Map, we use an array.
     *
     * memo[x] = minimum coins required to form x.
     *
     * Since all states are between 0 and amount,
     * an array is a natural fit.
     *
     * We initialize memo with -1.
     *
     * -1 means the state has not been computed.
     *
     * Important:
     *
     * An impossible state is stored as Integer.MAX_VALUE.
     *
     * This is different from -1:
     *
     * -1:
     *   State not computed yet.
     *
     * Integer.MAX_VALUE:
     *   State computed, but impossible.
     *
     * Time Complexity:
     *
     * O(amount * coins.length)
     *
     * Space Complexity:
     *
     * O(amount) memo + O(amount) recursion stack.
     */

    public int coinChangeMemoArray(int[] coins, int amount) {

        int[] memo = new int[amount + 1];

        // -1 means not computed.
        Arrays.fill(memo, -1);

        // Base case.
        memo[0] = 0;

        int result =
                solveMemoArray(coins, amount, memo);

        return result == Integer.MAX_VALUE ? -1 : result;
    }

    private int solveMemoArray(
            int[] coins,
            int remainingAmount,
            int[] memo) {

        // Base case.
        if (remainingAmount == 0) {
            return 0;
        }

        // Negative amount is invalid.
        if (remainingAmount < 0) {
            return Integer.MAX_VALUE;
        }

        // Return cached result.
        if (memo[remainingAmount] != -1) {
            return memo[remainingAmount];
        }

        int minimumCoins = Integer.MAX_VALUE;

        // Try every denomination.
        for (int coin : coins) {

            int remainingResult =
                    solveMemoArray(
                            coins,
                            remainingAmount - coin,
                            memo
                    );

            if (remainingResult != Integer.MAX_VALUE) {

                int totalCoins = remainingResult + 1;

                minimumCoins =
                        Math.min(minimumCoins, totalCoins);
            }
        }

        // Cache the result.
        memo[remainingAmount] = minimumCoins;

        return minimumCoins;
    }


    // --------------------------------------------------------
    // APPROACH 4: BOTTOM-UP DP (2D TABULATION)
    // --------------------------------------------------------

    /**
     * This is the classic Unbounded Knapsack formulation.
     *
     * dp[coinIndex][amount] =
     *
     * Minimum coins required to form amount
     * using denominations from index 0 through coinIndex.
     *
     * We process one coin denomination at a time.
     *
     * OPTION 1: DO NOT USE CURRENT COIN
     *
     * dp[coinIndex - 1][amount]
     *
     * We solve the amount using previously processed coins.
     *
     * OPTION 2: USE CURRENT COIN
     *
     * 1 + dp[coinIndex][amount - coin]
     *
     * Notice we remain on the SAME ROW.
     *
     * Why?
     *
     * Because the current coin can be used unlimited times.
     *
     * Example:
     *
     * coins = [2]
     * amount = 6
     *
     * We must be able to select:
     *
     * 2 + 2 + 2
     *
     * Therefore, the transition uses the current row.
     *
     * Time Complexity:
     *
     * O(amount * coins.length)
     *
     * Space Complexity:
     *
     * O(amount * coins.length)
     */

    public int coinChangeTabulation2D(int[] coins, int amount) {

        int numberOfCoins = coins.length;

        // amount + 1 is a safe infinity value.
        //
        // Any valid answer cannot exceed amount,
        // because the smallest positive denomination is at least 1.
        int infinity = amount + 1;

        int[][] dp =
                new int[numberOfCoins][amount + 1];

        // Initialize all states as impossible.
        for (int coinIndex = 0;
             coinIndex < numberOfCoins;
             coinIndex++) {

            Arrays.fill(dp[coinIndex], infinity);
        }

        // Zero amount requires zero coins,
        // regardless of which denominations are available.
        for (int coinIndex = 0;
             coinIndex < numberOfCoins;
             coinIndex++) {

            dp[coinIndex][0] = 0;
        }

        // Process every denomination.
        for (int coinIndex = 0;
             coinIndex < numberOfCoins;
             coinIndex++) {

            int coin = coins[coinIndex];

            // Try to form every positive amount.
            for (int currentAmount = 1;
                 currentAmount <= amount;
                 currentAmount++) {

                // OPTION 1:
                // Do not use the current coin.
                //
                // We can only use previously processed coins.
                if (coinIndex > 0) {

                    dp[coinIndex][currentAmount] =
                            dp[coinIndex - 1][currentAmount];
                }

                // OPTION 2:
                // Use the current coin.
                if (currentAmount >= coin) {

                    // Stay on the current row because
                    // the current denomination can be reused.
                    int remainingCoins =
                            dp[coinIndex][currentAmount - coin];

                    // If remaining amount is achievable,
                    // add one for the current coin.
                    if (remainingCoins != infinity) {

                        int takeCurrentCoin =
                                1 + remainingCoins;

                        dp[coinIndex][currentAmount] =
                                Math.min(
                                        dp[coinIndex][currentAmount],
                                        takeCurrentCoin
                                );
                    }
                }
            }
        }

        int result =
                dp[numberOfCoins - 1][amount];

        return result == infinity ? -1 : result;
    }


    // --------------------------------------------------------
    // APPROACH 5: BOTTOM-UP DP (1D SPACE OPTIMIZED)
    // --------------------------------------------------------

    /**
     * State:
     *
     * dp[x] = minimum number of coins required to form x.
     *
     * Base:
     *
     * dp[0] = 0
     *
     * Transition:
     *
     * dp[x] = min(dp[x], 1 + dp[x - coin])
     *
     * We process each coin denomination.
     *
     * Then we process amounts in ASCENDING order.
     *
     * WHY ASCENDING?
     *
     * Because each coin can be reused unlimited times.
     *
     * Example:
     *
     * coins = [2]
     * amount = 6
     *
     * Processing coin 2:
     *
     * dp[2] = 1 + dp[0] = 1
     *
     * dp[4] = 1 + dp[2] = 2
     *
     * dp[6] = 1 + dp[4] = 3
     *
     * dp[2] is already updated when dp[4] is calculated.
     *
     * This allows the same coin to be used repeatedly.
     *
     * If we iterated amounts backwards,
     * we would not be able to reuse the current coin
     * within the same pass.
     *
     * Time Complexity:
     *
     * O(amount * coins.length)
     *
     * Space Complexity:
     *
     * O(amount)
     *
     * This is the standard optimal DP implementation.
     */

    public int coinChangeTabulation1D(int[] coins, int amount) {

        // amount + 1 represents an impossible state.
        int infinity = amount + 1;

        int[] dp = new int[amount + 1];

        // Initially assume every positive amount is impossible.
        Arrays.fill(dp, infinity);

        // Zero amount requires zero coins.
        dp[0] = 0;

        // Process each denomination.
        for (int coin : coins) {

            // ASCENDING order is important.
            //
            // It allows unlimited reuse of the current coin.
            for (int currentAmount = coin;
                 currentAmount <= amount;
                 currentAmount++) {

                // Form currentAmount by selecting this coin
                // and forming the remaining amount optimally.
                int remainingCoins =
                        dp[currentAmount - coin];

                // If the remaining amount is achievable,
                // we can add one coin.
                if (remainingCoins != infinity) {

                    int takeCurrentCoin =
                            1 + remainingCoins;

                    dp[currentAmount] =
                            Math.min(
                                    dp[currentAmount],
                                    takeCurrentCoin
                            );
                }
            }
        }

        // If dp[amount] is still infinity,
        // no combination of denominations can form amount.
        return dp[amount] == infinity ? -1 : dp[amount];
    }


    // --------------------------------------------------------
    // APPROACH 6: BFS (SHORTEST PATH)
    // --------------------------------------------------------

    /**
     * This problem can also be viewed as a shortest path problem.
     *
     * Suppose:
     *
     * coins = [1, 2, 5]
     * amount = 11
     *
     * Start from amount 11.
     *
     * Subtract any coin:
     *
     * 11 -> 10  (subtract 1)
     * 11 -> 9   (subtract 2)
     * 11 -> 6   (subtract 5)
     *
     * Each subtraction represents using one coin.
     *
     * We want to reach zero with the fewest subtractions.
     *
     * Therefore:
     *
     * - Each remaining amount is a graph node.
     * - An edge exists from x to x - coin.
     * - Each edge has cost 1.
     * - BFS finds the shortest path from amount to zero.
     *
     * BFS explores states level by level.
     *
     * Level 1:
     * One coin used.
     *
     * Level 2:
     * Two coins used.
     *
     * The first time we reach zero,
     * we have found the minimum number of coins.
     *
     * Time Complexity:
     *
     * O(amount * coins.length)
     *
     * Space Complexity:
     *
     * O(amount)
     */

    public int coinChangeBFS(int[] coins, int amount) {

        if (amount == 0) {
            return 0;
        }

        // visited[x] means remainder x has been explored.
        boolean[] visited = new boolean[amount + 1];

        Queue<Integer> queue = new LinkedList<>();

        // Start from the target amount.
        queue.offer(amount);

        visited[amount] = true;

        // Number of coins used so far.
        int level = 0;

        while (!queue.isEmpty()) {

            // Process every state at the current BFS level.
            int levelSize = queue.size();

            level++;

            for (int i = 0; i < levelSize; i++) {

                int currentAmount = queue.poll();

                // Try every coin as the next subtraction.
                for (int coin : coins) {

                    int nextAmount =
                            currentAmount - coin;

                    // Negative amounts are invalid.
                    if (nextAmount < 0) {
                        continue;
                    }

                    // Reaching zero means we formed the amount.
                    if (nextAmount == 0) {
                        return level;
                    }

                    // Avoid revisiting the same remainder.
                    if (!visited[nextAmount]) {

                        visited[nextAmount] = true;

                        queue.offer(nextAmount);
                    }
                }
            }
        }

        // If BFS cannot reach zero, amount is impossible.
        return -1;
    }


    // --------------------------------------------------------
    // MAIN METHOD FOR TESTING
    // --------------------------------------------------------

    public static void main(String[] args) {

        Solution solution = new Solution();

        int[] coins1 = {1, 2, 5};
        int amount1 = 11;

        int[] coins2 = {2};
        int amount2 = 3;

        int[] coins3 = {1};
        int amount3 = 0;

        int[] coins4 = {186, 419, 83, 408};
        int amount4 = 6249;

        System.out.println("Example 1:");

        System.out.println(
                "Recursive       : "
                + solution.coinChangeRecursive(coins1, amount1)
        );

        System.out.println(
                "Memo Map        : "
                + solution.coinChangeMemoMap(coins1, amount1)
        );

        System.out.println(
                "Memo Array      : "
                + solution.coinChangeMemoArray(coins1, amount1)
        );

        System.out.println(
                "2D Tabulation   : "
                + solution.coinChangeTabulation2D(coins1, amount1)
        );

        System.out.println(
                "1D Tabulation   : "
                + solution.coinChangeTabulation1D(coins1, amount1)
        );

        System.out.println(
                "BFS             : "
                + solution.coinChangeBFS(coins1, amount1)
        );

        // Expected output: 3

        System.out.println();

        System.out.println("Example 2:");

        System.out.println(
                solution.coinChangeTabulation1D(coins2, amount2)
        );

        // Expected output: -1

        System.out.println();

        System.out.println("Example 3:");

        System.out.println(
                solution.coinChangeTabulation1D(coins3, amount3)
        );

        // Expected output: 0

        System.out.println();

        System.out.println("Larger Example:");

        System.out.println(
                solution.coinChangeTabulation1D(coins4, amount4)
        );

        // Expected output: 20
    }
}

/*
 * ============================================================
 * COMPLEXITY COMPARISON
 * ============================================================
 *
 * Approach                  Time                  Space
 * ------------------------------------------------------------
 * Pure Recursion            Exponential            O(amount) stack
 * Memo Map                  O(amount * C)           O(amount) + stack
 * Memo Array                O(amount * C)           O(amount) + stack
 * 2D Tabulation              O(amount * C)           O(amount * C)
 * 1D Tabulation              O(amount * C)           O(amount)
 * BFS                       O(amount * C)           O(amount)
 *
 * C = number of coin denominations.
 *
 * ============================================================
 * WHICH APPROACH SHOULD YOU USE?
 * ============================================================
 *
 * For understanding:
 *
 * Pure Recursion -> Memoization -> Tabulation -> Optimization
 *
 * For a standard interview solution:
 *
 * 1D Bottom-Up DP is usually the best choice.
 *
 * It provides:
 *
 * O(amount * C) time
 * O(amount) space
 *
 * ============================================================
 * IMPORTANT GREEDY OBSERVATION
 * ============================================================
 *
 * Greedy does NOT work for arbitrary coin denominations.
 *
 * Example:
 *
 * coins = [1, 3, 4]
 * amount = 6
 *
 * Greedy:
 *
 * Select 4.
 * Remaining amount = 2.
 *
 * Select 1.
 * Remaining amount = 1.
 *
 * Select 1.
 *
 * Total = 3 coins.
 *
 * Optimal:
 *
 * 3 + 3 = 6
 *
 * Total = 2 coins.
 *
 * Therefore, choosing the largest available coin
 * at every step does not guarantee the optimal answer.
 *
 * ============================================================
 * INTERVIEW TAKEAWAY
 * ============================================================
 *
 * Pattern:
 *
 * Minimum Coin Change / Unbounded Knapsack
 *
 * State:
 *
 * dp[amount] = minimum coins required to form amount
 *
 * Transition:
 *
 * dp[amount] =
 *     min(dp[amount], 1 + dp[amount - coin])
 *
 * Base:
 *
 * dp[0] = 0
 *
 * Impossible state:
 *
 * amount + 1
 *
 * Iteration:
 *
 * Coins outer loop.
 * Amount ascending inner loop.
 *
 * Why ascending?
 *
 * Unlimited reuse of the current denomination.
 *
 * Why not descending?
 *
 * Descending iteration prevents the current coin
 * from being reused within the same iteration,
 * which is the behavior of 0/1 Knapsack.
 */
















































import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

class CoinChangeI {

    // ✅ Time & Space Complexity
    // Time: O(amount × n), where n = number of coins
    // Space: O(amount)
    public int coinChange(int[] coins, int amount) {
        int max = amount + 1;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, max); // Fill with a value larger than any possible answer
        dp[0] = 0; // Base case: 0 coins needed to make amount 0

        for (int i = 1; i <= amount; i++) {
            for (int coin : coins) {
                if (i - coin >= 0) {
                    dp[i] = Math.min(dp[i], dp[i - coin] + 1);
                }
            }
        }

        return dp[amount] == max ? -1 : dp[amount];
    }

    // Tracing the coinChange method with `coins = {1, 2, 5}` and `amount = 11`

    // 1. Initialization:
    // - `amount` = 11
    // - `max` = `amount + 1` = 12
    // - `dp` array is created with size `amount + 1` (i.e., 12 elements).
    // - `Arrays.fill(dp, max)`: All elements are initialized to 12.
    // `dp = [12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12]`
    // - `dp[0] = 0`: Base case set.
    // `dp = [0, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12]`

    // 2. Outer loop: `for (int i = 1; i <= amount; i++)`

    // --- `i = 1` (Calculating `dp[1]`) ---
    // - Inner loop: `for (int coin : coins)`
    // - `coin = 1`:
    // - `if (1 - 1 >= 0)` is true.
    // - `dp[1] = Math.min(dp[1], dp[1 - 1] + 1)`
    // - `dp[1] = Math.min(12, dp[0] + 1)`
    // - `dp[1] = Math.min(12, 0 + 1) = 1`
    // `dp = [0, **1**, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12]`
    // - `coin = 2`: `if (1 - 2 >= 0)` is false.
    // - `coin = 5`: `if (1 - 5 >= 0)` is false.
    // - `dp[1]` is now 1.

    // --- `i = 2` (Calculating `dp[2]`) ---
    // - Inner loop:
    // - `coin = 1`:
    // - `if (2 - 1 >= 0)` is true.
    // - `dp[2] = Math.min(dp[2], dp[2 - 1] + 1)`
    // - `dp[2] = Math.min(12, dp[1] + 1)`
    // - `dp[2] = Math.min(12, 1 + 1) = 2`
    // `dp = [0, 1, **2**, 12, 12, 12, 12, 12, 12, 12, 12, 12]`
    // - `coin = 2`:
    // - `if (2 - 2 >= 0)` is true.
    // - `dp[2] = Math.min(dp[2], dp[2 - 2] + 1)`
    // - `dp[2] = Math.min(2, dp[0] + 1)`
    // - `dp[2] = Math.min(2, 0 + 1) = 1` (Using one '2' coin is better than two '1'
    // coins)
    // `dp = [0, 1, **1**, 12, 12, 12, 12, 12, 12, 12, 12, 12]`
    // - `coin = 5`: `if (2 - 5 >= 0)` is false.
    // - `dp[2]` is now 1.

    // --- `i = 3` (Calculating `dp[3]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[3] = Math.min(12, dp[2] + 1) = Math.min(12, 1 + 1) = 2`
    // `dp = [0, 1, 1, **2**, 12, 12, 12, 12, 12, 12, 12, 12]`
    // - `coin = 2`: `dp[3] = Math.min(2, dp[1] + 1) = Math.min(2, 1 + 1) = 2` (No
    // change)
    // - `coin = 5`: `if (3 - 5 >= 0)` is false.
    // - `dp[3]` is now 2.

    // --- `i = 4` (Calculating `dp[4]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[4] = Math.min(12, dp[3] + 1) = Math.min(12, 2 + 1) = 3`
    // - `coin = 2`: `dp[4] = Math.min(3, dp[2] + 1) = Math.min(3, 1 + 1) = 2`
    // `dp = [0, 1, 1, 2, **2**, 12, 12, 12, 12, 12, 12, 12]`
    // - `coin = 5`: `if (4 - 5 >= 0)` is false.
    // - `dp[4]` is now 2.

    // --- `i = 5` (Calculating `dp[5]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[5] = Math.min(12, dp[4] + 1) = Math.min(12, 2 + 1) = 3`
    // - `coin = 2`: `dp[5] = Math.min(3, dp[3] + 1) = Math.min(3, 2 + 1) = 3`
    // - `coin = 5`: `dp[5] = Math.min(3, dp[0] + 1) = Math.min(3, 0 + 1) = 1`
    // `dp = [0, 1, 1, 2, 2, **1**, 12, 12, 12, 12, 12, 12]`
    // - `dp[5]` is now 1.

    // --- `i = 6` (Calculating `dp[6]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[6] = Math.min(12, dp[5] + 1) = Math.min(12, 1 + 1) = 2`
    // - `coin = 2`: `dp[6] = Math.min(2, dp[4] + 1) = Math.min(2, 2 + 1) = 2`
    // - `coin = 5`: `dp[6] = Math.min(2, dp[1] + 1) = Math.min(2, 1 + 1) = 2`
    // `dp = [0, 1, 1, 2, 2, 1, **2**, 12, 12, 12, 12, 12]`
    // - `dp[6]` is now 2.

    // --- `i = 7` (Calculating `dp[7]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[7] = Math.min(12, dp[6] + 1) = Math.min(12, 2 + 1) = 3`
    // - `coin = 2`: `dp[7] = Math.min(3, dp[5] + 1) = Math.min(3, 1 + 1) = 2`
    // - `coin = 5`: `dp[7] = Math.min(2, dp[2] + 1) = Math.min(2, 1 + 1) = 2`
    // `dp = [0, 1, 1, 2, 2, 1, 2, **2**, 12, 12, 12, 12]`
    // - `dp[7]` is now 2.

    // --- `i = 8` (Calculating `dp[8]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[8] = Math.min(12, dp[7] + 1) = Math.min(12, 2 + 1) = 3`
    // - `coin = 2`: `dp[8] = Math.min(3, dp[6] + 1) = Math.min(3, 2 + 1) = 3`
    // - `coin = 5`: `dp[8] = Math.min(3, dp[3] + 1) = Math.min(3, 2 + 1) = 3`
    // `dp = [0, 1, 1, 2, 2, 1, 2, 2, **3**, 12, 12, 12]`
    // - `dp[8]` is now 3.

    // --- `i = 9` (Calculating `dp[9]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[9] = Math.min(12, dp[8] + 1) = Math.min(12, 3 + 1) = 4`
    // - `coin = 2`: `dp[9] = Math.min(4, dp[7] + 1) = Math.min(4, 2 + 1) = 3`
    // - `coin = 5`: `dp[9] = Math.min(3, dp[4] + 1) = Math.min(3, 2 + 1) = 3`
    // `dp = [0, 1, 1, 2, 2, 1, 2, 2, 3, **3**, 12, 12]`
    // - `dp[9]` is now 3.

    // --- `i = 10` (Calculating `dp[10]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[10] = Math.min(12, dp[9] + 1) = Math.min(12, 3 + 1) = 4`
    // - `coin = 2`: `dp[10] = Math.min(4, dp[8] + 1) = Math.min(4, 3 + 1) = 4`
    // - `coin = 5`: `dp[10] = Math.min(4, dp[5] + 1) = Math.min(4, 1 + 1) = 2`
    // `dp = [0, 1, 1, 2, 2, 1, 2, 2, 3, 3, **2**, 12]`
    // - `dp[10]` is now 2.

    // --- `i = 11` (Calculating `dp[11]`) ---
    // - Inner loop:
    // - `coin = 1`: `dp[11] = Math.min(12, dp[10] + 1) = Math.min(12, 2 + 1) = 3`
    // - `coin = 2`: `dp[11] = Math.min(3, dp[9] + 1) = Math.min(3, 3 + 1) = 3`
    // - `coin = 5`: `dp[11] = Math.min(3, dp[6] + 1) = Math.min(3, 2 + 1) = 3`
    // `dp = [0, 1, 1, 2, 2, 1, 2, 2, 3, 3, 2, **3**]`
    // - `dp[11]` is now 3.

    // 3. Final Return Value:
    // - `dp[amount]` is `dp[11]`, which is 3.
    // - `dp[amount] == max` (i.e., `3 == 12`) is false.
    // - Therefore, the method returns `dp[amount]`, which is **3**.

    // Conclusion: The minimum number of coins to make amount 11 using {1, 2, 5} is
    // 3 (e.g., using two 5-dollar coins and one 1-dollar coin).

}

class CoinChangeBFS {

    // Time Complexity: O(amount × n), where n is number of coin types
    // Space Complexity: O(amount) for queue and visited set
    public int coinChange(int[] coins, int amount) {
        if (amount == 0)
            return 0;

        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        queue.offer(0); // Start from amount 0
        visited.add(0);
        int level = 0; // Represents number of coins used

        while (!queue.isEmpty()) {
            int size = queue.size();
            level++; // One more coin used
            for (int i = 0; i < size; i++) {
                int curr = queue.poll();
                for (int coin : coins) {
                    int next = curr + coin;
                    if (next == amount) {
                        return level; // Found shortest path
                    }
                    if (next < amount && !visited.contains(next)) {
                        visited.add(next);
                        queue.offer(next);
                    }
                }
            }
        }

        return -1; // No combination found
    }

}

class CoinChange2 {

    public int coinChange(int[] coins, int amount) {
        Map<Integer, Integer> memo = new HashMap<>();
        int result = dp(amount, coins, memo);
        return result == Integer.MAX_VALUE ? -1 : result;
    }

    private int dp(int amount, int[] coins, Map<Integer, Integer> memo) {
        // Base cases
        if (amount == 0)
            return 0;
        if (amount < 0)
            return Integer.MAX_VALUE;
        if (memo.containsKey(amount))
            return memo.get(amount);

        int min = Integer.MAX_VALUE;
        for (int coin : coins) {
            int res = dp(amount - coin, coins, memo);
            if (res != Integer.MAX_VALUE) {
                min = Math.min(min, res + 1); // add current coin
            }
        }

        memo.put(amount, min);
        return min;
    }

}
