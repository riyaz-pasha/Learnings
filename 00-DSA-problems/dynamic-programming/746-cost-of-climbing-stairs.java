import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Min Cost Climbing Stairs (LeetCode 746)
 * You are given an integer array `cost` where `cost[i]` is the cost of the 
 * ith step on a staircase. Once you pay the cost, you can either climb ONE 
 * or TWO steps.
 * 
 * You can either start from the step with index 0, or the step with index 1.
 * Return the minimum cost to reach the top of the staircase, which is the 
 * position just past the last step (index `cost.length`).
 * 
 * Constraints:
 * 2 <= cost.length <= 1000
 * 0 <= cost[i] <= 999
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 1. INTERVIEW APPROACH & CLARIFYING QUESTIONS
 * ----------------------------------------------------------------------------
 * In an L4/L5 interview, this foundational 1D Dynamic Programming problem 
 * tests how cleanly you define state boundaries (specifically the difference 
 * between "arriving at step `i`" vs. "paying to leave step `i`").
 * 
 * Q: "Do we pay `cost[i]` when we LAND on step `i`, or when we STEP OFF step `i`?"
 * A: We pay `cost[i]` when we STEP OFF (depart from) step `i` to climb 1 or 2 
 *    steps forward. Landing on step 0 or step 1 initially is free (`0` cost), 
 *    and the "top" of the staircase (`index == cost.length`) has no step cost 
 *    of its own—once we reach `cost.length`, we are finished.
 * 
 * Q: "Can `cost[i]` be `0`, and can the total cost overflow a 32-bit `int`?"
 * A: Yes, `cost[i]` can be `0` (so memoization caches should use `-1` as an 
 *    unvisited sentinel rather than `0`). With `cost.length <= 1000` and 
 *    `cost[i] <= 999`, the maximum possible total cost is `1000 * 999 = 999,000`, 
 *    which fits comfortably inside a signed 32-bit `int`.
 * 
 * Q: "Why doesn't a local Greedy strategy (always picking the cheaper of the 
 *     next 1 or 2 steps) work?"
 * A: Consider `cost = [10, 15, 20, 5]`. From index 0, index 1 (`15`) looks 
 *    cheaper than index 2 (`20`), yet taking index 2 (`10 + 20 = 30`) lets 
 *    you jump directly to the top (`index 4`), whereas taking index 1 (`10 + 15`) 
 *    forces you onto either index 2 (`+20 = 45`) or index 3 (`+5 = 30`). On 
 *    longer stairs like `[1, 100, 1, 1, 1, 100, 1]`, local greedy choices can 
 *    land you directly on `100` traps. DP evaluates all paths globally.
 *
 * ----------------------------------------------------------------------------
 * 2. RESTATING THE PROBLEM & IDENTIFYING THE SOLUTION
 * ----------------------------------------------------------------------------
 * "Define `minCostToReach[step]` as the minimum cumulative cost required to 
 * arrive at `step` (before paying `cost[step]` to leave it).
 * 
 * - BASE CASES:
 *   Since we may start on either index 0 or index 1 at no charge:
 *     `minCostToReach[0] = 0`
 *     `minCostToReach[1] = 0`
 * 
 * - RECURRENCE (for `step` from `2` up to `totalSteps`):
 *   To arrive at `step`, we must have climbed either:
 *     1. ONE step from `step - 1` (paying `minCostToReach[step - 1] + cost[step - 1]`), OR
 *     2. TWO steps from `step - 2` (paying `minCostToReach[step - 2] + cost[step - 2]`).
 * 
 *   Taking the minimum of these two options gives:
 *     `minCostToReach[step] = Math.min(
 *         minCostToReach[step - 1] + cost[step - 1],
 *         minCostToReach[step - 2] + cost[step - 2]
 *     )`
 * 
 *   Because `step` depends only on `step - 1` and `step - 2`, we can collapse 
 *   the 1D DP array into two scalar variables for O(N) time and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 3. VISUALIZATION & TRACING (Bottom-Up 1D & O(1) Space)
 * ----------------------------------------------------------------------------
 * Example: stepCosts = [10, 15, 20] (totalSteps = 3, top is index 3)
 * 
 * Step Index:        0      1      2      3 (Top)
 * stepCosts:      [ 10,    15,    20 ]   (no cost at Top)
 * 
 * Init:
 *   minCostToReach[0] = 0  (can start here free)
 *   minCostToReach[1] = 0  (can start here free)
 * 
 * step = 2:
 *   - From step 1 (1-step climb): minCostToReach[1] + stepCosts[1] = 0 + 15 = 15
 *   - From step 0 (2-step climb): minCostToReach[0] + stepCosts[0] = 0 + 10 = 10
 *   -> minCostToReach[2] = min(15, 10) = 10
 * 
 * step = 3 (Top):
 *   - From step 2 (1-step climb): minCostToReach[2] + stepCosts[2] = 10 + 20 = 30
 *   - From step 1 (2-step climb): minCostToReach[1] + stepCosts[1] =  0 + 15 = 15
 *   -> minCostToReach[3] = min(30, 15) = 15
 * 
 * Final Answer: minCostToReach[3] = 15.
 */
public class MinCostClimbingStairs {

    /**
     * ========================================================================
     * APPROACH 1: Plain Recursion (Brute Force)
     * ========================================================================
     * Idea: From any `currentStep`, pay `stepCosts[currentStep]` and recursively 
     * branch into climbing 1 step (`currentStep + 1`) or 2 steps (`currentStep + 2`) 
     * until reaching or passing `totalSteps`. Take the cheaper of starting at 
     * index 0 vs. starting at index 1.
     * 
     * TIME COMPLEXITY REASONING: O(2^N)
     * - Let `N = stepCosts.length`.
     * - At every step `i`, the function makes two recursive calls: `(i + 1)` 
     *   and `(i + 2)`.
     * - This forms a binary recursion tree of depth `N` (similar to the naive 
     *   Fibonacci recursion tree), resulting in O(2^N) total recursive calls, 
     *   with O(1) arithmetic work per call.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - No auxiliary heap data structures are allocated.
     * - The deepest path takes 1 step per recursive call from `0` to `N`, 
     *   creating a call stack of maximum depth `N` frames -> O(N) stack space.
     */
    public int minCostClimbingStairsRecursive(int[] stepCosts) {
        // Defensive guard for null or undersized input arrays
        if (stepCosts == null || stepCosts.length == 0) {
            return 0;
        }
        if (stepCosts.length == 1) {
            return stepCosts[0];
        }

        // Evaluate the minimum total cost starting from index 0
        int costStartingAtZero = solveFromStepRecursive(stepCosts, 0);

        // Evaluate the minimum total cost starting from index 1
        int costStartingAtOne = solveFromStepRecursive(stepCosts, 1);

        // Return whichever starting step leads to the cheaper overall climb
        return Math.min(costStartingAtZero, costStartingAtOne);
    }

    /**
     * Recursive helper returning the minimum cost to reach the top (`stepCosts.length`)
     * starting from `currentStep` (including paying `stepCosts[currentStep]`).
     */
    private int solveFromStepRecursive(int[] stepCosts, int currentStep) {
        int topStepIndex = stepCosts.length;

        // BASE CASE: If we have reached or stepped past the top index, 
        // zero additional cost is required.
        if (currentStep >= topStepIndex) {
            return 0;
        }

        // Cost incurred to depart from `currentStep`
        int currentStepFee = stepCosts[currentStep];

        // Branch 1: Climb 1 step forward to `currentStep + 1`
        int remainingCostOneStep = solveFromStepRecursive(stepCosts, currentStep + 1);

        // Branch 2: Climb 2 steps forward to `currentStep + 2`
        int remainingCostTwoSteps = solveFromStepRecursive(stepCosts, currentStep + 2);

        // Pick the cheaper continuation and add today's departure fee
        int cheapestContinuation = Math.min(remainingCostOneStep, remainingCostTwoSteps);
        return currentStepFee + cheapestContinuation;
    }

    /**
     * ========================================================================
     * APPROACH 2: Top-Down Dynamic Programming (Memoization)
     * ========================================================================
     * Idea: Climbing 1 step from index 0 lands on index 1, which overlaps 
     * directly with starting at index 1 (and similarly for every subsequent 
     * step `i`). By caching the minimum cost from each `currentStep` to the 
     * top in `memoTable[currentStep]`, each step is solved at most once.
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - There are `N` distinct states (`currentStep` from `0` to `N - 1`).
     * - Thanks to `memoTable`, the body of `solveFromStepMemo` executes once 
     *   per state and returns in O(1) time on all subsequent visits.
     * - Each state performs O(1) work (two recursive lookups, one `Math.min`, 
     *   and one addition) -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `memoTable` allocates a 1D integer array of length `N` -> O(N) heap space.
     * - The recursion call stack reaches a maximum depth of `N` frames -> O(N) stack space.
     * - Combined auxiliary space is O(N) + O(N) = O(N).
     */
    public int minCostClimbingStairsMemo(int[] stepCosts) {
        if (stepCosts == null || stepCosts.length == 0) {
            return 0;
        }
        if (stepCosts.length == 1) {
            return stepCosts[0];
        }

        int totalSteps = stepCosts.length;

        // memoTable[i] caches the minimum cost to reach the top starting from step `i`
        int[] memoTable = new int[totalSteps];

        // Use -1 as the unvisited sentinel because valid step costs can be 0
        Arrays.fill(memoTable, -1);

        int costStartingAtZero = solveFromStepMemo(stepCosts, 0, memoTable);
        int costStartingAtOne = solveFromStepMemo(stepCosts, 1, memoTable);

        return Math.min(costStartingAtZero, costStartingAtOne);
    }

    /**
     * Top-down memoized helper returning the minimum cost from `currentStep` to the top.
     */
    private int solveFromStepMemo(int[] stepCosts, int currentStep, int[] memoTable) {
        int topStepIndex = stepCosts.length;

        // Base Case: Reached or surpassed the top of the staircase
        if (currentStep >= topStepIndex) {
            return 0;
        }

        // Cache Hit: Return the precomputed minimum cost in O(1) time
        if (memoTable[currentStep] != -1) {
            return memoTable[currentStep];
        }

        int currentStepFee = stepCosts[currentStep];

        // Compute optimal remaining cost via 1-step and 2-step climbs
        int remainingCostOneStep = solveFromStepMemo(stepCosts, currentStep + 1, memoTable);
        int remainingCostTwoSteps = solveFromStepMemo(stepCosts, currentStep + 2, memoTable);

        int cheapestContinuation = Math.min(remainingCostOneStep, remainingCostTwoSteps);
        int totalCostFromHere = currentStepFee + cheapestContinuation;

        // Store the result in `memoTable` before returning
        memoTable[currentStep] = totalCostFromHere;
        return totalCostFromHere;
    }

    /**
     * ========================================================================
     * APPROACH 3: Bottom-Up Dynamic Programming (1D Tabulation)
     * ========================================================================
     * Idea: Eliminate recursion stack overhead by iteratively computing 
     * `minCostToReach[step]` from `step = 2` up to `totalSteps` (the top).
     * 
     * `minCostToReach[step]` represents the minimum cost required to LAND on 
     * `step` (before paying `stepCosts[step]`).
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - Allocating and initializing the array takes O(N) time.
     * - The `for` loop executes `N - 1` iterations (`step` from `2` to `N`), 
     *   performing a constant number of array reads, additions, and comparisons 
     *   per iteration -> O(N) total time.
     * 
     * SPACE COMPLEXITY REASONING: O(N)
     * - `minCostToReach` allocates a 1D primitive integer array of size `N + 1` 
     *   -> O(N) heap space.
     * - Unlike Memoization, recursion stack space is O(1).
     */
    public int minCostClimbingStairsTabulation(int[] stepCosts) {
        if (stepCosts == null || stepCosts.length == 0) {
            return 0;
        }
        if (stepCosts.length == 1) {
            return stepCosts[0];
        }

        int totalSteps = stepCosts.length;

        // minCostToReach[i] = minimum cumulative cost to arrive at index `i`.
        // Size is `totalSteps + 1` so index `totalSteps` represents the top of the stairs.
        int[] minCostToReach = new int[totalSteps + 1];

        // Base Cases: Starting at step 0 or step 1 costs 0 to land there
        minCostToReach[0] = 0;
        minCostToReach[1] = 0;

        // Iteratively compute the cheapest arrival cost for each step up to the top
        for (int step = 2; step <= totalSteps; step++) {
            // Option 1: Arrive from `step - 1` via a 1-step climb
            int costViaSingleStep = minCostToReach[step - 1] + stepCosts[step - 1];

            // Option 2: Arrive from `step - 2` via a 2-step climb
            int costViaDoubleStep = minCostToReach[step - 2] + stepCosts[step - 2];

            // Record the cheaper of the two ways to arrive at `step`
            minCostToReach[step] = Math.min(costViaSingleStep, costViaDoubleStep);
        }

        // `minCostToReach[totalSteps]` holds the minimum cost to reach the top
        return minCostToReach[totalSteps];
    }

    /**
     * ========================================================================
     * APPROACH 4: Space-Optimized 1D DP (O(1) Space — L4/L5 Interview Target)
     * ========================================================================
     * Idea: In 1D Tabulation, computing `minCostToReach[step]` ONLY reads the 
     * two immediately preceding states: `minCostToReach[step - 1]` and 
     * `minCostToReach[step - 2]`.
     * 
     * Instead of allocating an `O(N)` array, we maintain two rolling scalar 
     * variables (`costTwoStepsBack` and `costOneStepBack`) and slide them 
     * forward one step at a time!
     * 
     * TIME COMPLEXITY REASONING: O(N)
     * - The single loop runs `N - 1` iterations (`step` from `2` to `N`), 
     *   executing O(1) arithmetic and comparison operations per step -> O(N) time.
     * 
     * SPACE COMPLEXITY REASONING: O(1)
     * - Uses strictly a fixed number of primitive integer variables (`costTwoStepsBack`, 
     *   `costOneStepBack`, `currentStepMinCost`) with zero heap allocations -> O(1) space.
     */
    public int minCostClimbingStairsSpaceOptimized(int[] stepCosts) {
        if (stepCosts == null || stepCosts.length == 0) {
            return 0;
        }
        if (stepCosts.length == 1) {
            return stepCosts[0];
        }

        int totalSteps = stepCosts.length;

        // Rolling state variables representing `dp[step - 2]` and `dp[step - 1]`.
        // Both start at 0 because landing on step 0 or step 1 initially is free.
        int costTwoStepsBack = 0;
        int costOneStepBack = 0;

        // Advance step-by-step from index 2 up to `totalSteps` (the top)
        for (int step = 2; step <= totalSteps; step++) {
            // Total cost if we climb 1 step from `step - 1`
            int optionFromOneStepBack = costOneStepBack + stepCosts[step - 1];

            // Total cost if we climb 2 steps from `step - 2`
            int optionFromTwoStepsBack = costTwoStepsBack + stepCosts[step - 2];

            // Cheapest cost to arrive at `step`
            int currentStepMinCost = Math.min(optionFromOneStepBack, optionFromTwoStepsBack);

            // Slide the two-element window forward for the next iteration
            costTwoStepsBack = costOneStepBack;
            costOneStepBack = currentStepMinCost;
        }

        // After the loop finishes at `step == totalSteps`, `costOneStepBack` holds the answer
        return costOneStepBack;
    }

    /**
     * ========================================================================
     * MAIN METHOD FOR TESTING
     * ========================================================================
     */
    public static void main(String[] args) {
        var solver = new MinCostClimbingStairs();

        record TestCase(int[] cost, int expected) {}

        List<TestCase> testCases = Arrays.asList(
            new TestCase(new int[]{10, 15, 20}, 15),                          // Example 1: start at 1, jump 2 to top
            new TestCase(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}, 6),   // Example 2: weave around 100s
            new TestCase(new int[]{0, 0, 0, 0}, 0),                           // Zero-cost steps edge case
            new TestCase(new int[]{5, 10}, 5),                                // Minimum length (2 steps)
            new TestCase(new int[]{10, 15, 20, 5}, 30)                        // Breaks local greedy choice
        );

        int caseNum = 1;
        for (TestCase tc : testCases) {
            System.out.println("---- Test Case " + caseNum++ + " ----");
            System.out.println("Costs    : " + Arrays.toString(tc.cost));
            System.out.println("Expected : " + tc.expected);

            // Guard plain recursion against exponential O(2^N) blowup on large arrays
            if (tc.cost.length <= 25) {
                System.out.println("Recursive (Brute)  : " + solver.minCostClimbingStairsRecursive(tc.cost));
            } else {
                System.out.println("Recursive (Brute)  : Skipped (Exponential O(2^N) for N > 25)");
            }

            System.out.println("Memoization        : " + solver.minCostClimbingStairsMemo(tc.cost));
            System.out.println("Tabulation 1D      : " + solver.minCostClimbingStairsTabulation(tc.cost));
            System.out.println("Space Optimized    : " + solver.minCostClimbingStairsSpaceOptimized(tc.cost));
            System.out.println();
        }
    }
}








































import java.util.Arrays;

public class MinCostClimbingStairs {

    /*
     * ============================================================
     * APPROACH 1: PURE RECURSION
     * ============================================================
     *
     * State:
     * solve(cost, index) = minimum cost to reach stair index,
     *                      including the cost of that stair.
     *
     * We can start from stair 0 or stair 1.
     *
     * For index >= 2:
     *     We can reach it from index - 1 or index - 2.
     *
     *     solve(index) =
     *         cost[index] + min(
     *             solve(index - 1),
     *             solve(index - 2)
     *         )
     *
     * Final answer:
     *     min(solve(n - 1), solve(n - 2))
     *
     * Base cases:
     *     solve(0) = cost[0]
     *     solve(1) = cost[1]
     *
     * Time Complexity:
     *     O(2^n) in the loose upper-bound analysis.
     *     Many subproblems are recomputed.
     *
     * Space Complexity:
     *     O(n) recursion stack in the worst case.
     */
    public static int minCostRecursion(int[] cost) {
        int n = cost.length;

        return Math.min(
                solveRecursion(cost, n - 1),
                solveRecursion(cost, n - 2)
        );
    }

    private static int solveRecursion(int[] cost, int index) {

        // Starting directly from stair 0 is allowed.
        if (index == 0) {
            return cost[0];
        }

        // Starting directly from stair 1 is allowed.
        if (index == 1) {
            return cost[1];
        }

        // Reach this stair from either the previous stair
        // or the stair two positions before it.
        return cost[index] + Math.min(
                solveRecursion(cost, index - 1),
                solveRecursion(cost, index - 2)
        );
    }


    /*
     * ============================================================
     * APPROACH 2: TOP-DOWN DP (MEMOIZATION)
     * ============================================================
     *
     * The recursion repeatedly solves the same index.
     *
     * For example:
     *     solve(5) calls solve(4) and solve(3)
     *     solve(4) calls solve(3) and solve(2)
     *
     *     solve(3) is calculated multiple times.
     *
     * Store the result for each index after calculating it.
     *
     * memo[index] = minimum cost to reach stair index
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(n) memo array + O(n) recursion stack
     *     Overall O(n)
     */
    public static int minCostMemoization(int[] cost) {
        int n = cost.length;

        int[] memo = new int[n];

        // -1 means this state has not been calculated.
        Arrays.fill(memo, -1);

        return Math.min(
                solveMemo(cost, n - 1, memo),
                solveMemo(cost, n - 2, memo)
        );
    }

    private static int solveMemo(int[] cost, int index, int[] memo) {

        if (index == 0) {
            return cost[0];
        }

        if (index == 1) {
            return cost[1];
        }

        // Return the cached result if we already solved this state.
        if (memo[index] != -1) {
            return memo[index];
        }

        memo[index] = cost[index] + Math.min(
                solveMemo(cost, index - 1, memo),
                solveMemo(cost, index - 2, memo)
        );

        return memo[index];
    }


    /*
     * ============================================================
     * APPROACH 3: BOTTOM-UP DP (TABULATION)
     * ============================================================
     *
     * Convert the recursive recurrence into iterative DP.
     *
     * dp[i] = minimum cost to arrive at stair i,
     *         including cost[i].
     *
     * Base cases:
     *     dp[0] = cost[0]
     *     dp[1] = cost[1]
     *
     * Transition:
     *     dp[i] = cost[i] + min(dp[i - 1], dp[i - 2])
     *
     * We calculate states from left to right because
     * dp[i] depends on dp[i - 1] and dp[i - 2].
     *
     * Notice:
     *     dp has size n, not n + 1.
     *
     *     We only calculate costs for actual stairs.
     *     The top is handled separately in the final answer.
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(n)
     */
    public static int minCostTabulation(int[] cost) {
        int n = cost.length;

        int[] dp = new int[n];

        // We may start directly on either of the first two stairs.
        dp[0] = cost[0];
        dp[1] = cost[1];

        for (int i = 2; i < n; i++) {

            // Reach stair i from stair i - 1 or stair i - 2.
            int minimumPreviousCost = Math.min(
                    dp[i - 1],
                    dp[i - 2]
            );

            // We must also pay the cost of stair i itself.
            dp[i] = cost[i] + minimumPreviousCost;
        }

        // The top is one position beyond the final stair.
        // We can reach it from either of the final two stairs.
        return Math.min(dp[n - 1], dp[n - 2]);
    }


    /*
     * ============================================================
     * APPROACH 4: SPACE-OPTIMIZED DP
     * ============================================================
     *
     * Observe the recurrence:
     *
     *     dp[i] = cost[i] + min(dp[i - 1], dp[i - 2])
     *
     * To calculate dp[i], we only need:
     *
     *     dp[i - 1] -> previous stair's minimum cost
     *     dp[i - 2] -> two stairs before's minimum cost
     *
     * We do not need the entire dp array.
     *
     * Variables:
     *
     *     twoStepsBack = dp[i - 2]
     *     oneStepBack  = dp[i - 1]
     *
     * After calculating current:
     *
     *     twoStepsBack = oneStepBack
     *     oneStepBack  = current
     *
     * At the end:
     *
     *     oneStepBack = dp[n - 1]
     *     twoStepsBack = dp[n - 2]
     *
     * Therefore, answer = min(oneStepBack, twoStepsBack)
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(1)
     */
    public static int minCostSpaceOptimized(int[] cost) {
        int n = cost.length;

        // Base states: minimum cost to arrive at stair 0 and stair 1.
        int twoStepsBack = cost[0];
        int oneStepBack = cost[1];

        for (int i = 2; i < n; i++) {

            // Calculate the minimum cost to arrive at current stair.
            int current = cost[i] + Math.min(
                    oneStepBack,
                    twoStepsBack
            );

            // Shift the previous states forward.
            twoStepsBack = oneStepBack;
            oneStepBack = current;
        }

        // Reach the top from either of the last two stairs.
        return Math.min(oneStepBack, twoStepsBack);
    }


    /*
     * ============================================================
     * APPROACH 5: DP DIRECTLY ON THE DESTINATION
     * ============================================================
     *
     * A slightly different state definition:
     *
     * dp[i] = minimum cost required to reach position i,
     *         where position i is the next position to step onto.
     *
     * If we are standing at position i:
     *
     *     We pay cost[i] and move to i + 1 or i + 2.
     *
     * But the destination n is past the final stair,
     * so dp[n] and dp[n + 1] have no additional cost.
     *
     * We can define:
     *
     *     dp[n]     = 0
     *     dp[n + 1] = 0
     *
     * Then:
     *
     *     dp[i] = cost[i] + min(dp[i + 1], dp[i + 2])
     *
     * We can start from stair 0 or stair 1:
     *
     *     answer = min(dp[0], dp[1])
     *
     * This is the backward / suffix DP formulation.
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(n)
     */
    public static int minCostBackwardTabulation(int[] cost) {
        int n = cost.length;

        // n is the top; n + 1 is also a harmless virtual state.
        int[] dp = new int[n + 2];

        // Both virtual destination states have zero additional cost.
        dp[n] = 0;
        dp[n + 1] = 0;

        // Calculate from the last stair backward to the first.
        for (int i = n - 1; i >= 0; i--) {

            // Pay for current stair and choose the cheaper next state.
            dp[i] = cost[i] + Math.min(
                    dp[i + 1],
                    dp[i + 2]
            );
        }

        // We may begin at stair 0 or stair 1.
        return Math.min(dp[0], dp[1]);
    }


    /*
     * ============================================================
     * APPROACH 6: BACKWARD DP WITH O(1) SPACE
     * ============================================================
     *
     * In backward DP:
     *
     *     dp[i] = cost[i] + min(dp[i + 1], dp[i + 2])
     *
     * We only need the two states to the right.
     *
     * nextOne = dp[i + 1]
     * nextTwo = dp[i + 2]
     *
     * After calculating current:
     *
     *     nextTwo = nextOne
     *     nextOne = current
     *
     * Finally:
     *
     *     nextOne = dp[0]
     *     nextTwo = dp[1]
     *
     * Answer = min(dp[0], dp[1])
     *
     * Time Complexity:
     *     O(n)
     *
     * Space Complexity:
     *     O(1)
     */
    public static int minCostBackwardSpaceOptimized(int[] cost) {
        int n = cost.length;

        // dp[n] = 0 and dp[n + 1] = 0.
        // Both virtual positions are beyond the staircase.
        int nextOne = 0;
        int nextTwo = 0;

        for (int i = n - 1; i >= 0; i--) {

            int current = cost[i] + Math.min(
                    nextOne,
                    nextTwo
            );

            // Move the window of two future states backward.
            nextTwo = nextOne;
            nextOne = current;
        }

        // After the loop:
        // nextOne = dp[0]
        // nextTwo = dp[1]
        return Math.min(nextOne, nextTwo);
    }


    public static void main(String[] args) {

        int[] cost1 = {10, 15, 20};

        System.out.println(minCostRecursion(cost1));             // 15
        System.out.println(minCostMemoization(cost1));           // 15
        System.out.println(minCostTabulation(cost1));            // 15
        System.out.println(minCostSpaceOptimized(cost1));         // 15
        System.out.println(minCostBackwardTabulation(cost1));     // 15
        System.out.println(minCostBackwardSpaceOptimized(cost1)); // 15

        int[] cost2 = {1, 100, 1, 1, 1, 100, 1, 1, 100, 1};

        System.out.println(minCostSpaceOptimized(cost2));        // 6
    }
}
















































class ClimbingStairsCost {

    // O(n) time and space
    public int minCostClimbingStairs(int[] cost) {
        int n = cost.length;
        int[] dp = new int[n + 2];
        dp[n] = 0;
        dp[n + 1] = 0;
        for (int i = n - 1; i >= 0; i--) {
            dp[i] = cost[i] + Math.min(dp[i + 1], dp[i + 2]);
        }
        return Math.min(dp[0], dp[1]);
    }

    public int minCostClimbingStairs3(int[] cost) {
        int n = cost.length;
        if (n == 0)
            return 0;
        if (n == 1)
            return cost[0];

        int[] dp = new int[n];
        dp[0] = cost[0];
        dp[1] = cost[1];

        for (int i = 2; i < n; i++) {
            dp[i] = cost[i] + Math.min(dp[i - 1], dp[i - 2]);
        }

        return Math.min(dp[n - 1], dp[n - 2]);
    }

    // O(n) time and O(1) space
    public int minCostClimbingStairs2(int[] cost) {
        int n = cost.length;
        int oneStep = 0, twoSteps = 0;
        for (int i = n - 1; i >= 0; i--) {
            int minCost = cost[i] + Math.min(oneStep, twoSteps);
            twoSteps = oneStep;
            oneStep = minCost;
        }
        return Math.min(oneStep, twoSteps);
    }

    public int minCostClimbingStairs4(int[] cost) {
        int n = cost.length;
        int a = cost[0], b = cost[1];

        for (int i = 2; i < n; i++) {
            int c = cost[i] + Math.min(a, b);
            a = b;
            b = c;
        }

        return Math.min(a, b);
    }

}
