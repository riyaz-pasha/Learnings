import java.util.*;

/**
 * LeetCode 279 - Perfect Squares
 *
 * Given n, return the minimum number of perfect squares whose sum is n.
 *
 * Example:
 * n = 12
 * 12 = 4 + 4 + 4
 * Answer = 3
 *
 * n = 13
 * 13 = 4 + 9
 * Answer = 2
 *
 * ============================================================
 * APPROACHES COVERED
 * ============================================================
 *
 * 1. Pure Recursion
 * 2. Top-Down DP (Memoization)
 * 3. Bottom-Up DP (2D Tabulation)
 * 4. Bottom-Up DP (1D Space Optimized)
 * 5. BFS (Shortest Path)
 * 6. Number Theory (Mathematical Optimization)
 *
 * ============================================================
 * CORE DP INTUITION
 * ============================================================
 *
 * We can think of perfect squares as coin denominations:
 *
 * 1, 4, 9, 16, 25, ...
 *
 * We can use each square multiple times.
 *
 * We want the minimum number of coins/squares required to form n.
 *
 * This is exactly the Minimum Coin Change problem with:
 *
 * - Coin denominations = perfect squares
 * - Target amount = n
 * - Objective = minimum number of coins
 * - Each coin can be used unlimited times
 *
 * ============================================================
 * DP STATE
 * ============================================================
 *
 * dp[x] = minimum number of perfect squares required to form x.
 *
 * Base Case:
 *
 * dp[0] = 0
 *
 * We need zero squares to form zero.
 *
 * Transition:
 *
 * For every perfect square square <= x:
 *
 * dp[x] = min(dp[x], 1 + dp[x - square])
 *
 * Explanation:
 *
 * Suppose we decide to use square as the final square.
 *
 * Then the remaining amount is:
 *
 * x - square
 *
 * We need the minimum number of squares to form that remainder.
 *
 * Therefore:
 *
 * 1 + dp[x - square]
 *
 * represents:
 *
 * - One square that we just selected
 * - Minimum squares needed for the remaining amount
 *
 * We try every possible final square and take the minimum.
 *
 * ============================================================
 * WHY THIS IS UNBOUNDED KNAPSACK / MINIMUM COIN CHANGE
 * ============================================================
 *
 * Each perfect square can be selected more than once.
 *
 * For example, to form 12:
 *
 * 12 = 4 + 4 + 4
 *
 * We can select square 4 repeatedly.
 *
 * This is not 0/1 Knapsack because a square is not restricted
 * to being selected only once.
 *
 * The recurrence uses:
 *
 * dp[x - square]
 *
 * rather than a previous item-only state.
 *
 * ============================================================
 * APPROACH 1: PURE RECURSION
 * ============================================================
 *
 * Try every perfect square as the final square.
 *
 * For each square:
 *
 * 1 + solve(remaining - square)
 *
 * Return the minimum.
 *
 * Time Complexity:
 * Exponential in the worst case.
 *
 * Space Complexity:
 * O(n) recursion stack in the worst case.
 *
 * This approach repeatedly solves the same subproblems.
 */
class Solution {

    // --------------------------------------------------------
    // APPROACH 1: PURE RECURSION
    // --------------------------------------------------------

    public static int numSquaresRecursive(int n) {

        // Base case:
        // Zero can be formed using zero perfect squares.
        if (n == 0) {
            return 0;
        }

        int minimumCount = Integer.MAX_VALUE;

        // Try every perfect square <= n.
        for (int squareRoot = 1;
             squareRoot * squareRoot <= n;
             squareRoot++) {

            int square = squareRoot * squareRoot;

            // Select this square once.
            // Then recursively form the remaining amount.
            int remainingCount = numSquaresRecursive(n - square);

            // Add one for the square we selected.
            int totalCount = 1 + remainingCount;

            minimumCount = Math.min(minimumCount, totalCount);
        }

        return minimumCount;
    }


    // --------------------------------------------------------
    // APPROACH 2: TOP-DOWN DP (MEMOIZATION)
    // --------------------------------------------------------

    /**
     * memo[x] = minimum number of perfect squares needed for x.
     *
     * We cache the answer for each remainder.
     *
     * Without memoization, the same remainder can be computed
     * many times through different combinations of squares.
     *
     * With memoization, each remainder is solved only once.
     *
     * Time Complexity:
     * O(n * sqrt(n))
     *
     * There are n states.
     * For each state, we try at most sqrt(n) perfect squares.
     *
     * Space Complexity:
     * O(n) memo array + O(n) recursion stack.
     */

    public static int numSquaresMemoization(int n) {

        // -1 means the state has not been computed yet.
        int[] memo = new int[n + 1];

        Arrays.fill(memo, -1);

        // Base case is handled inside the recursive method.
        memo[0] = 0;

        return solveMemo(n, memo);
    }

    private static int solveMemo(int remaining, int[] memo) {

        // Base case:
        // No squares are needed to form zero.
        if (remaining == 0) {
            return 0;
        }

        // Return previously computed result.
        if (memo[remaining] != -1) {
            return memo[remaining];
        }

        int minimumCount = Integer.MAX_VALUE;

        // Try every possible perfect square.
        for (int squareRoot = 1;
             squareRoot * squareRoot <= remaining;
             squareRoot++) {

            int square = squareRoot * squareRoot;

            // Select this square and solve the remainder.
            int remainingCount = solveMemo(remaining - square, memo);

            int totalCount = 1 + remainingCount;

            minimumCount = Math.min(minimumCount, totalCount);
        }

        // Store the result for future use.
        memo[remaining] = minimumCount;

        return minimumCount;
    }


    // --------------------------------------------------------
    // APPROACH 3: BOTTOM-UP DP (2D TABULATION)
    // --------------------------------------------------------

    /**
     * dp[squareIndex][amount] =
     * minimum number of squares needed to form amount
     * using square denominations from index 0 through squareIndex.
     *
     * This is the classic unbounded minimum coin change DP.
     *
     * Rows represent available perfect square denominations.
     * Columns represent target amounts.
     *
     * Example square denominations for n = 12:
     *
     * 1, 4, 9
     *
     * We process one denomination at a time.
     *
     * Transition:
     *
     * OPTION 1: Do not use current square.
     *
     * dp[squareIndex - 1][amount]
     *
     * OPTION 2: Use current square at least once.
     *
     * 1 + dp[squareIndex][amount - square]
     *
     * Notice we remain on the SAME row when taking a square.
     *
     * Why?
     *
     * Because the same square can be used again.
     *
     * This is the unbounded knapsack transition.
     *
     * Time Complexity:
     * O(n * sqrt(n))
     *
     * Space Complexity:
     * O(n * sqrt(n))
     */

    public static int numSquaresTabulation2D(int n) {

        // Generate all perfect square denominations <= n.
        List<Integer> squares = new ArrayList<>();

        for (int squareRoot = 1;
             squareRoot * squareRoot <= n;
             squareRoot++) {

            squares.add(squareRoot * squareRoot);
        }

        int numberOfSquares = squares.size();

        // A large value represents an impossible/uninitialized state.
        int infinity = n + 1;

        int[][] dp = new int[numberOfSquares][n + 1];

        // Initialize all states to infinity.
        for (int squareIndex = 0;
             squareIndex < numberOfSquares;
             squareIndex++) {

            Arrays.fill(dp[squareIndex], infinity);
        }

        // Zero can always be formed using zero squares.
        for (int squareIndex = 0;
             squareIndex < numberOfSquares;
             squareIndex++) {

            dp[squareIndex][0] = 0;
        }

        // Process each perfect square denomination.
        for (int squareIndex = 0;
             squareIndex < numberOfSquares;
             squareIndex++) {

            int square = squares.get(squareIndex);

            // Try to form every amount from 1 through n.
            for (int amount = 1; amount <= n; amount++) {

                // OPTION 1:
                // Do not use the current square.
                //
                // We can only use previously processed squares.
                if (squareIndex > 0) {

                    dp[squareIndex][amount] =
                            dp[squareIndex - 1][amount];
                }

                // OPTION 2:
                // Use the current square if it fits.
                if (amount >= square) {

                    // Stay on the current row.
                    // This allows the current square to be used
                    // multiple times.
                    int previousAmount =
                            dp[squareIndex][amount - square];

                    int takeCurrentSquare =
                            1 + previousAmount;

                    dp[squareIndex][amount] =
                            Math.min(
                                    dp[squareIndex][amount],
                                    takeCurrentSquare
                            );
                }
            }
        }

        // The final row considers every perfect square.
        return dp[numberOfSquares - 1][n];
    }


    // --------------------------------------------------------
    // APPROACH 4: BOTTOM-UP DP (1D SPACE OPTIMIZED)
    // --------------------------------------------------------

    /**
     * We can eliminate the squareIndex dimension.
     *
     * dp[amount] =
     * minimum number of perfect squares needed to form amount.
     *
     * Initialize:
     *
     * dp[0] = 0
     * dp[amount] = infinity for all positive amounts
     *
     * For each perfect square:
     *
     * for amount = square to n:
     *
     *     dp[amount] =
     *         min(dp[amount], 1 + dp[amount - square])
     *
     * WHY ITERATE AMOUNT IN ASCENDING ORDER?
     *
     * Because we want to reuse the current square.
     *
     * Suppose square = 4.
     *
     * When we compute dp[8], we can use dp[4].
     *
     * dp[4] may already have been updated using square 4
     * during the current iteration.
     *
     * That allows:
     *
     * 8 = 4 + 4
     *
     * If we iterated backwards, dp[4] would not yet have
     * been updated using the current square in this pass.
     *
     * This is the standard unbounded knapsack direction.
     *
     * Time Complexity:
     * O(n * sqrt(n))
     *
     * Space Complexity:
     * O(n)
     */

    public static int numSquaresTabulation1D(int n) {

        int infinity = n + 1;

        int[] dp = new int[n + 1];

        // Initially, we assume every positive amount is impossible.
        Arrays.fill(dp, infinity);

        // Zero requires zero squares.
        dp[0] = 0;

        // Process every perfect square.
        for (int squareRoot = 1;
             squareRoot * squareRoot <= n;
             squareRoot++) {

            int square = squareRoot * squareRoot;

            // ASCENDING iteration is important.
            //
            // It allows the current square to be reused
            // multiple times.
            for (int amount = square; amount <= n; amount++) {

                // Use the current square once and form
                // the remaining amount using dp[amount - square].
                int takeCurrentSquare =
                        1 + dp[amount - square];

                // Compare against the best solution found so far.
                dp[amount] =
                        Math.min(dp[amount], takeCurrentSquare);
            }
        }

        return dp[n];
    }


    // --------------------------------------------------------
    // APPROACH 5: BFS (SHORTEST PATH)
    // --------------------------------------------------------

    /**
     * This problem can also be modeled as a shortest path problem.
     *
     * Consider n = 12.
     *
     * Start from 12.
     *
     * Subtract any perfect square:
     *
     * 12 -> 11   (subtract 1)
     * 12 -> 8    (subtract 4)
     * 12 -> 3    (subtract 9)
     *
     * Each subtraction represents selecting one square.
     *
     * We want to reach zero using the fewest subtractions.
     *
     * Therefore:
     *
     * - Each amount is a graph node.
     * - An edge exists from amount to amount - square.
     * - Every edge has cost 1.
     * - BFS finds the shortest path from n to 0.
     *
     * BFS visits states level by level.
     *
     * Level 1:
     * One square selected.
     *
     * Level 2:
     * Two squares selected.
     *
     * Level 3:
     * Three squares selected.
     *
     * The first time we reach zero, we have the minimum answer.
     *
     * Time Complexity:
     * O(n * sqrt(n)) in the worst case.
     *
     * Space Complexity:
     * O(n)
     */

    public static int numSquaresBFS(int n) {

        // visited[x] means remainder x has already been explored.
        boolean[] visited = new boolean[n + 1];

        Queue<Integer> queue = new LinkedList<>();

        // Start BFS from n.
        queue.offer(n);

        visited[n] = true;

        // Number of squares/subtractions used so far.
        int level = 0;

        while (!queue.isEmpty()) {

            // All states currently in the queue belong
            // to the same BFS level.
            int levelSize = queue.size();

            level++;

            // Process every state at this level.
            for (int i = 0; i < levelSize; i++) {

                int currentAmount = queue.poll();

                // Try subtracting every perfect square.
                for (int squareRoot = 1;
                     squareRoot * squareRoot <= currentAmount;
                     squareRoot++) {

                    int square = squareRoot * squareRoot;

                    int nextAmount = currentAmount - square;

                    // Reaching zero means we found a solution
                    // using exactly 'level' perfect squares.
                    if (nextAmount == 0) {
                        return level;
                    }

                    // Avoid exploring the same remainder again.
                    if (!visited[nextAmount]) {

                        visited[nextAmount] = true;

                        queue.offer(nextAmount);
                    }
                }
            }
        }

        // Every positive integer can be represented
        // as a sum of perfect squares.
        return -1;
    }


    // --------------------------------------------------------
    // APPROACH 6: NUMBER THEORY (MATHEMATICAL OPTIMIZATION)
    // --------------------------------------------------------

    /**
     * This is a much faster mathematical solution.
     *
     * Lagrange's Four Square Theorem:
     *
     * Every positive integer can be represented as the sum
     * of at most FOUR perfect squares.
     *
     * Therefore the answer must be one of:
     *
     * 1, 2, 3, 4
     *
     * We can determine which one applies.
     *
     * STEP 1:
     * Check whether n itself is a perfect square.
     *
     * If yes, answer = 1.
     *
     * STEP 2:
     * Check whether n can be represented as the sum of
     * two perfect squares.
     *
     * Iterate:
     *
     * a = 0 to sqrt(n)
     *
     * If n - a*a is also a perfect square:
     *
     * n = a*a + b*b
     *
     * Answer = 2.
     *
     * STEP 3:
     * Apply Legendre's Three-Square Theorem.
     *
     * A positive integer can be represented as the sum
     * of three squares unless it has the form:
     *
     * 4^a * (8b + 7)
     *
     * So repeatedly divide n by 4 while divisible by 4.
     *
     * If the reduced number modulo 8 equals 7:
     *
     * Answer = 4.
     *
     * Otherwise:
     *
     * Answer = 3.
     *
     * WHY CAN WE RETURN 3?
     *
     * We already ruled out:
     *
     * - One square
     * - Two squares
     *
     * And Legendre's theorem says the reduced number
     * is not a four-square-required number.
     *
     * Therefore exactly three squares are sufficient.
     *
     * Time Complexity:
     * O(sqrt(n))
     *
     * Space Complexity:
     * O(1)
     *
     * This is the most efficient practical approach here.
     */

    public static int numSquaresNumberTheory(int n) {

        // STEP 1:
        // Is n itself a perfect square?
        int squareRoot = (int) Math.sqrt(n);

        if (squareRoot * squareRoot == n) {
            return 1;
        }

        // STEP 2:
        // Can n be expressed as the sum of two squares?
        //
        // n = a*a + b*b
        //
        // Iterate a from 0 to sqrt(n).
        // The remaining part must be a perfect square.
        for (int a = 0; a * a <= n; a++) {

            int remaining = n - a * a;

            int b = (int) Math.sqrt(remaining);

            if (b * b == remaining) {
                return 2;
            }
        }

        // STEP 3:
        // Legendre's Three-Square Theorem.
        //
        // If n is of the form:
        //
        // 4^a * (8b + 7)
        //
        // then exactly four squares are required,
        // assuming we already ruled out one and two squares.

        int reducedNumber = n;

        // Remove all factors of 4.
        while (reducedNumber % 4 == 0) {
            reducedNumber /= 4;
        }

        // Numbers congruent to 7 modulo 8 require four squares.
        if (reducedNumber % 8 == 7) {
            return 4;
        }

        // We already ruled out 1 and 2.
        // Three squares are sufficient by Legendre's theorem.
        return 3;
    }


    // --------------------------------------------------------
    // MAIN METHOD FOR LOCAL TESTING
    // --------------------------------------------------------

    public static void main(String[] args) {

        int n1 = 12;
        int n2 = 13;
        int n3 = 1;
        int n4 = 7;
        int n5 = 28;
        int n6 = 100;

        System.out.println("n = " + n1);
        System.out.println("Recursive       : " + numSquaresRecursive(n1));
        System.out.println("Memoization     : " + numSquaresMemoization(n1));
        System.out.println("2D Tabulation   : " + numSquaresTabulation2D(n1));
        System.out.println("1D Tabulation   : " + numSquaresTabulation1D(n1));
        System.out.println("BFS             : " + numSquaresBFS(n1));
        System.out.println("Number Theory   : " + numSquaresNumberTheory(n1));

        System.out.println();

        System.out.println("n = " + n2);
        System.out.println("1D Tabulation   : " + numSquaresTabulation1D(n2));
        System.out.println("Number Theory   : " + numSquaresNumberTheory(n2));

        System.out.println();

        System.out.println("n = " + n3);
        System.out.println("Number Theory   : " + numSquaresNumberTheory(n3));

        System.out.println();

        System.out.println("n = " + n4);
        System.out.println("Number Theory   : " + numSquaresNumberTheory(n4));

        System.out.println();

        System.out.println("n = " + n5);
        System.out.println("Number Theory   : " + numSquaresNumberTheory(n5));

        System.out.println();

        System.out.println("n = " + n6);
        System.out.println("Number Theory   : " + numSquaresNumberTheory(n6));
    }
}

/*
 * ============================================================
 * APPROACH COMPARISON
 * ============================================================
 *
 * Approach                  Time              Space
 * ------------------------------------------------------------
 * Pure Recursion            Exponential       O(n) stack
 * Memoization               O(n * sqrt(n))    O(n) + stack
 * 2D Tabulation             O(n * sqrt(n))    O(n * sqrt(n))
 * 1D Tabulation             O(n * sqrt(n))    O(n)
 * BFS                       O(n * sqrt(n))    O(n)
 * Number Theory             O(sqrt(n))        O(1)
 *
 * ============================================================
 * INTERVIEW TAKEAWAY
 * ============================================================
 *
 * DP PATTERN:
 *
 * Minimum Coin Change / Unbounded Knapsack
 *
 * STATE:
 *
 * dp[x] = minimum squares required to form x
 *
 * TRANSITION:
 *
 * dp[x] = min(dp[x], 1 + dp[x - square])
 *
 * ITERATION DIRECTION:
 *
 * Ascending amount iteration allows unlimited reuse
 * of the current square.
 *
 * BEST GENERAL DP SOLUTION:
 *
 * 1D Tabulation
 *
 * BEST MATHEMATICAL SOLUTION:
 *
 * Number Theory
 *
 * For this specific problem, number theory gives:
 *
 * O(sqrt(n)) time
 * O(1) extra space
 *
 * The number-theory approach is faster, but the DP solution
 * is more general and transfers directly to other
 * minimum-coin-change problems.
 */
















































import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

class PerfectSquares {

    // Time: O(n × √n)
    // Space: O(n)
    public int numSquares(int n) {
        int[] dp = new int[n + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;

        for (int num = 1; num <= n; num++) {
            for (int i = 1; (i * i) <= num; i++) {
                dp[num] = Math.min(dp[num], 1 + dp[num - (i * i)]);
            }
        }
        return dp[n];
    }

}

class PerfectSquaresBFS {

    public int numSquares(int n) {
        if (n <= 0)
            return 0;

        Queue<Integer> queue = new LinkedList<>();
        boolean[] visited = new boolean[n + 1];
        queue.offer(0);
        visited[0] = true;
        int level = 0;

        while (!queue.isEmpty()) {
            level++; // One more step added
            int size = queue.size();

            for (int i = 0; i < size; i++) {
                int curr = queue.poll();

                // Try all square numbers from 1^2 up to the point we don't exceed n
                for (int j = 1; j * j <= n; j++) {
                    int next = curr + j * j;
                    if (next == n)
                        return level;
                    if (next > n)
                        break;

                    if (!visited[next]) {
                        visited[next] = true;
                        queue.offer(next);
                    }
                }
            }
        }

        return -1; // Should never happen
    }

}
// 🔍 Example
// For n = 13:
// - Level 1: 1, 4, 9
// - Level 2: 1+4=5, 4+4=8, 9+1=10, etc.
// - Eventually, 4+9 = 13 → found at level 2
// Output: 2
// 🧠 Time & Space Complexity
// Time Complexity: ~O(n × √n), each level may enqueue many numbers.
// Space Complexity: O(n) for the visited array and queue.

class PerfectSquaresBFS2 {

    public int numSquares(int n) {
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        queue.offer(n);
        int level = 0;

        int currentNum, size, nextNum;
        while (!queue.isEmpty()) {
            size = queue.size();
            level++;
            for (int i = 0; i < size; i++) {
                currentNum = queue.poll();
                for (int j = 1; (j * j) <= currentNum; j++) {
                    nextNum = currentNum - (j * j);
                    if (nextNum == 0)
                        return level;
                    if (!visited.contains(nextNum)) {
                        queue.offer(nextNum);
                        visited.add(nextNum);
                    }
                }
            }
        }
        return level;
    }

}
