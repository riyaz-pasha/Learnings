
import java.util.Arrays;

/*
 * Problem Statement: You are the owner of a Shipment company. You use conveyor
 * belts to ship packages from one port to another. The packages must be shipped
 * within 'd' days.
 * The weights of the packages are given in an array 'of weights'. The packages
 * are loaded on the conveyor belts every day in the same order as they appear
 * in the array. The loaded weights must not exceed the maximum weight capacity
 * of the ship.
 * Find out the least-weight capacity so that you can ship all the packages
 * within 'd' days.
 */

class CapacityToShipPackagesWithinDDays {

    public int leastWeightCapacity(int[] weights, int numberOfDays) {
        int low = 1, high = Arrays.stream(weights).max().getAsInt();
        int result = high;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int totalDays = this.getDaysRequired(weights, mid);
            if (totalDays <= numberOfDays) {
                result = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return result;
    }

    private int getDaysRequired(int[] weights, int capacity) {
        int totalDays = 1; // First day.
        int load = 0;
        for (int weight : weights) {
            if (load + weight > capacity) {
                totalDays++; // move to next day
                load = weight; // load the weight.
            } else {
                // load the weight on the same day.
                load += weight;
            }
        }

        return totalDays;
    }

    public int leastWeightCapacity2(int[] weights, int numberOfDays) {
        int low = 1, high = Arrays.stream(weights).max().getAsInt();

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int totalDays = this.getDaysRequired(weights, mid);
            if (totalDays <= numberOfDays) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return low;
    }

}






















































/*
 * Algorithm:
 * 
 * First, we will find the maximum element i.e. max(weights[]), and the
 * summation i.e. sum(weights[]) of the given array.
 * 
 * Place the 2 pointers i.e. low and high: Initially, we will place the
 * pointers. The pointer low will point to max(weights[]) and the high will
 * point to sum(weights[]).
 * 
 * Calculate the ‘mid’: Now, inside the loop, we will calculate the value of
 * ‘mid’ using the following formula:
 * mid = (low+high) // 2 ( ‘//’ refers to integer division)
 * 
 * Eliminate the halves based on the number of days required for the capacity
 * ‘mid’:
 * We will pass the potential capacity, represented by the variable 'mid', to
 * the 'findDays()' function. This function will return the number of days
 * required to ship all the weights for the particular capacity, ‘mid’.
 * 
 * - If munerOfDays <= d: On satisfying this condition, we can conclude that the
 * number ‘mid’ is one of our possible answers. But we want the minimum number.
 * So, we will eliminate the right half and consider the left half(i.e. high =
 * mid-1).
 * 
 * - Otherwise, the value mid is smaller than the number we want. This means the
 * numbers greater than ‘mid’ should be considered and the right half of ‘mid’
 * consists of such numbers. So, we will eliminate the left half and consider
 * the right half(i.e. low = mid+1).
 * 
 * Finally, outside the loop, we will return the value of low as the pointer
 * will be pointing to the answer.
 * 
 * Time Complexity: O(N * log(sum(weights[]) - max(weights[]) + 1)), where
 * sum(weights[]) = summation of all the weights, max(weights[]) = maximum of
 * all the weights, N = size of the weights array.
 * Reason: We are applying binary search on the range [max(weights[]),
 * sum(weights[])]. For every possible answer ‘mid’, we are calling findDays()
 * function. Now, inside the findDays() function, we are using a loop that runs
 * for N times.
 * 
 * Space Complexity: O(1) as we are not using any extra space to solve this
 * problem.
 */

class ShipPackages {

    /**
     * Problem:
     * Ship all packages within <= d days.
     * Each day, total shipped weight cannot exceed capacity.
     *
     * Return the MINIMUM capacity required.
     *
     * ---------------------------------------------------------
     * Why Binary Search on Answer?
     *
     * We are minimizing capacity.
     *
     * If capacity C is enough to ship within d days,
     * then any capacity > C will also work.
     *
     * So feasibility is monotonic:
     *    false false false true true true ...
     *
     * Hence we binary search the smallest capacity that works.
     *
     * ---------------------------------------------------------
     * Search space:
     * low  = max(weights)  (must carry the heaviest package)
     * high = sum(weights)  (can carry everything in one day)
     *
     * Time Complexity: O(n log(sum(weights)))
     * Space Complexity: O(1)
     */
    public int shipWithinDays(int[] weights, int d) {

        int low = getMax(weights);
        int high = getSum(weights);

        // result stores the best valid capacity found so far
        int result = high;

        while (low <= high) {

            int mid = low + (high - low) / 2;

            // Check if we can ship with capacity = mid
            if (canShip(weights, d, mid)) {

                // mid is a valid capacity
                result = mid;

                // try to find smaller valid capacity
                high = mid - 1;
            } else {
                // mid is too small (need more capacity)
                low = mid + 1;
            }
        }

        return result;
    }

    /**
     * Feasibility check:
     * Can we ship all packages within <= d days with given capacity?
     *
     * Greedy Strategy:
     * - Keep loading packages in current day until capacity exceeds.
     * - Then start a new day.
     *
     * This greedy approach uses minimum possible days for this capacity.
     *
     * Time: O(n)
     */
    private boolean canShip(int[] weights, int d, int capacity) {

        int days = 1;            // start with day 1
        int currentWeight = 0;   // current day's total weight

        for (int w : weights) {

            // If adding this package exceeds capacity, ship next day
            if (currentWeight + w > capacity) {
                days++;
                currentWeight = 0;
            }

            currentWeight += w;

            // If days already exceeded d, no need to continue
            if (days > d) {
                return false;
            }
        }

        return true;
    }

    private int getMax(int[] weights) {
        int max = 0;
        for (int w : weights) {
            max = Math.max(max, w);
        }
        return max;
    }

    private int getSum(int[] weights) {
        int total = 0;
        for (int w : weights) {
            total += w;
        }
        return total;
    }
}


















































import java.util.Arrays;
import java.util.Random;

/**
 * LeetCode 1011 - Capacity To Ship Packages Within D Days
 *
 * PROBLEM
 * -------
 * We are given an array `weights`. The packages must be shipped in the same
 * order in which they appear in the array. We must ship every package within
 * at most `daysAllowed` days.
 *
 * On any one day:
 *   - We may ship a consecutive sequence of the remaining packages.
 *   - We cannot split a package across days.
 *   - The sum of the package weights shipped that day cannot exceed the
 *     ship's capacity.
 *
 * Return the MINIMUM ship capacity that allows all packages to be shipped
 * within `daysAllowed` days.
 *
 * Example:
 *   weights = [3, 2, 2, 4, 1, 4], daysAllowed = 3
 *   answer = 6
 *
 * This file contains:
 *   1. Brute-force linear search over possible capacities.
 *   2. Optimized binary search on the answer.
 *   3. A greedy feasibility check shared by both approaches.
 *   4. Detailed reasoning, monotonicity proof, dry run, and complexity analysis.
 *   5. A small test harness that compares brute force and binary search.
 */
public class ShipPackages {

    // -------------------------------------------------------------------------
    // APPROACH 1: BRUTE FORCE - LINEAR SEARCH OVER CAPACITIES
    // -------------------------------------------------------------------------

    /**
     * Tries each possible capacity in increasing order and returns the first
     * capacity that can ship all packages within `daysAllowed` days.
     *
     * WHY DOES THIS SEARCH INCREASINGLY?
     * ---------------------------------
     * We are asked for the MINIMUM valid capacity. Therefore, testing
     * maxWeight, maxWeight + 1, maxWeight + 2, ... guarantees that the first
     * feasible capacity is the smallest feasible capacity.
     *
     * SEARCH RANGE:
     *   low  = max(weights)
     *   high = sum(weights)
     *
     * We cannot use a capacity smaller than the heaviest package, because a
     * package cannot be split and must fit on the ship by itself.
     *
     * The sum of all package weights is always sufficient: the ship can carry
     * every package in one day. Since the problem asks for at most D days, a
     * one-day solution is also valid.
     *
     * TIME COMPLEXITY:
     *   Let n = weights.length and S = sum(weights).
     *   Finding max and sum takes O(n).
     *   There are at most (S - maxWeight + 1) candidate capacities. Each
     *   feasibility check takes O(n).
     *   Total: O(n * (S - maxWeight + 1)), commonly written O(n * S).
     *
     * SPACE COMPLEXITY:
     *   O(1) auxiliary space. The feasibility function uses only a few
     *   variables and does not allocate another data structure.
     *
     * NOTE:
     *   This is useful to understand correctness and to test the optimized
     *   implementation on small inputs. It is too slow for large constraints.
     */
    public static int shipWithinDaysBruteForce(int[] weights, int daysAllowed) {
        validateInput(weights, daysAllowed);

        long maxWeight = getMaxWeight(weights);
        long totalWeight = getTotalWeight(weights);

        // Test every possible capacity from the smallest physically possible
        // capacity to the capacity that can carry everything in one day.
        for (long capacity = maxWeight; capacity <= totalWeight; capacity++) {
            if (canShipWithinDays(weights, daysAllowed, capacity)) {
                return (int) capacity;
            }
        }

        // The loop must find an answer because totalWeight is always feasible
        // when daysAllowed >= 1. This is a defensive fallback.
        throw new IllegalStateException("No feasible capacity found");
    }


    // -------------------------------------------------------------------------
    // APPROACH 2: BINARY SEARCH ON THE ANSWER (OPTIMAL)
    // -------------------------------------------------------------------------

    /**
     * Finds the minimum ship capacity that allows all packages to be shipped
     * within `daysAllowed` days.
     *
     * IMPORTANT:
     * We are NOT binary-searching the weights array. The array is not required
     * to be sorted. We are binary-searching the numeric range of possible
     * answers: the ship capacity.
     *
     * SEARCH SPACE:
     *   low  = max(weights)
     *   high = sum(weights)
     *
     * WHY low = max(weights)?
     * -----------------------
     * Every package must be shipped whole. If the heaviest package weighs 10,
     * a capacity of 9 or less cannot carry that package, regardless of how many
     * days are available. Therefore, every capacity below max(weights) is
     * impossible and can be excluded immediately.
     *
     * WHY high = sum(weights)?
     * ------------------------
     * If the ship can carry the sum of all package weights, it can carry every
     * package in one day. One day is within any valid positive day limit.
     * Therefore, high is guaranteed to be feasible.
     *
     * BINARY SEARCH PATTERN: FIRST TRUE
     * ---------------------------------
     * For a candidate capacity C, define:
     *
     *   feasible(C) = can all packages be shipped in at most D days
     *                 when the ship capacity is C?
     *
     * As capacity increases, shipping never becomes harder. Thus the answers
     * look like:
     *
     *   Capacity:  4   5   6   7   8   9  10  ...
     *   Feasible:  F   F   T   T   T   T   T  ...
     *
     * We need the FIRST TRUE capacity.
     *
     * WHY KEEP AN EXPLICIT `answer` VARIABLE?
     * ----------------------------------------
     * When `mid` is feasible, it is a valid answer, so save it. But a smaller
     * capacity might also work. Search left using high = mid - 1.
     *
     * When `mid` is infeasible, capacity is too small. Every smaller capacity
     * is also infeasible, so search right using low = mid + 1.
     *
     * TIME COMPLEXITY:
     *   Let n = weights.length and S = sum(weights).
     *   Finding max and sum takes O(n).
     *   Binary search performs O(log(S - maxWeight + 1)) feasibility checks.
     *   Each check scans at most n packages: O(n).
     *
     *   Total: O(n * log(S - maxWeight + 1)), commonly written O(n log S).
     *
     * SPACE COMPLEXITY:
     *   O(1) auxiliary space. Binary search is iterative and uses only a fixed
     *   number of variables.
     */
    public static int shipWithinDays(int[] weights, int daysAllowed) {
        validateInput(weights, daysAllowed);

        long low = getMaxWeight(weights);
        long high = getTotalWeight(weights);

        // `high` is guaranteed feasible because the ship can carry all
        // packages in one day when its capacity equals their total weight.
        long answer = high;

        // Find the FIRST capacity for which canShipWithinDays(...) is true.
        while (low <= high) {
            // This midpoint formula avoids the potential overflow of
            // (low + high) / 2 when low and high are large.
            long mid = low + (high - low) / 2;

            if (canShipWithinDays(weights, daysAllowed, mid)) {
                // mid works, so it is a candidate answer.
                answer = mid;

                // Try to find a smaller capacity. mid itself is already
                // recorded, so we can safely exclude it from future search.
                high = mid - 1;
            } else {
                // mid does not work. A smaller capacity can only make the
                // situation worse, so discard mid and everything to its left.
                low = mid + 1;
            }
        }

        // The input constraints for this problem guarantee that the answer
        // fits in an int. We use long internally for safe sum calculations.
        return (int) answer;
    }


    // -------------------------------------------------------------------------
    // SHARED GREEDY FEASIBILITY CHECK
    // -------------------------------------------------------------------------

    /**
     * Returns true if all packages can be shipped in at most `daysAllowed`
     * days using a ship with the given `capacity`.
     *
     * GREEDY STRATEGY:
     * ----------------
     * Process packages from left to right, preserving their given order.
     * For each day, load as many consecutive packages as possible without
     * exceeding the capacity.
     *
     * When the next package does not fit:
     *   1. Finish the current day.
     *   2. Start a new day.
     *   3. Put that package on the new day.
     *
     * WHY IS THIS GREEDY STRATEGY OPTIMAL FOR A FIXED CAPACITY?
     * --------------------------------------------------------
     * For a fixed capacity, taking the longest possible prefix on the first
     * day cannot make the remaining problem harder:
     *
     *   - Packages must remain in their original order.
     *   - Every package has positive weight.
     *   - If the next package would exceed capacity, it cannot be placed on
     *     the current day in ANY valid schedule with this capacity.
     *   - Ending the day earlier would only move one or more packages to later
     *     days; it cannot reduce the number of days needed.
     *
     * The same reasoning applies to every subsequent day. Therefore, the
     * greedy scan uses the MINIMUM possible number of days for this capacity.
     *
     * This is exactly what a binary-search feasibility check needs: if this
     * minimum day count is <= daysAllowed, a valid schedule exists; otherwise,
     * no schedule can fit within the allowed number of days.
     *
     * WHY DO WE START WITH daysUsed = 1?
     * ----------------------------------
     * At least one day is needed because the input contains at least one
     * package. We begin filling the first day's shipment.
     *
     * WHY RESET currentLoad TO THE NEXT PACKAGE'S WEIGHT?
     * ----------------------------------------------------
     * When a package does not fit, it becomes the first package of the next
     * day. We must start that day's load with this package's weight.
     *
     * WHY IS THE EARLY EXIT SAFE?
     * --------------------------
     * Once daysUsed > daysAllowed, the current capacity has already failed.
     * Processing more packages cannot reduce the number of days already used,
     * so we can return false immediately.
     *
     * TIME COMPLEXITY: O(n), because each package is processed at most once.
     * SPACE COMPLEXITY: O(1), because only a few counters are maintained.
     */
    private static boolean canShipWithinDays(
            int[] weights,
            int daysAllowed,
            long capacity) {

        int daysUsed = 1;
        long currentLoad = 0L;

        for (int weight : weights) {

            // If this package does not fit in today's remaining capacity,
            // finish today and start a new day with this package.
            if (currentLoad + weight > capacity) {
                daysUsed++;

                // The package that caused the overflow is NOT lost. It is the
                // first package shipped on the newly started day.
                currentLoad = 0L;
            }

            currentLoad += weight;

            // We already need more days than allowed. No future package can
            // reduce daysUsed, so this capacity is definitely infeasible.
            if (daysUsed > daysAllowed) {
                return false;
            }
        }

        return true;
    }


    // -------------------------------------------------------------------------
    // HELPER METHODS
    // -------------------------------------------------------------------------

    /** Returns the heaviest package. O(n) time, O(1) space. */
    private static long getMaxWeight(int[] weights) {
        long maxWeight = 0L;
        for (int weight : weights) {
            maxWeight = Math.max(maxWeight, weight);
        }
        return maxWeight;
    }

    /** Returns the sum of all package weights. O(n) time, O(1) space. */
    private static long getTotalWeight(int[] weights) {
        long totalWeight = 0L;
        for (int weight : weights) {
            totalWeight += weight;
        }
        return totalWeight;
    }

    /**
     * Basic defensive validation. LeetCode's constraints already guarantee
     * these conditions, but validating them makes this standalone example
     * safer to reuse.
     */
    private static void validateInput(int[] weights, int daysAllowed) {
        if (weights == null || weights.length == 0) {
            throw new IllegalArgumentException("weights must be non-null and non-empty");
        }
        if (daysAllowed < 1) {
            throw new IllegalArgumentException("daysAllowed must be at least 1");
        }
        for (int weight : weights) {
            if (weight <= 0) {
                throw new IllegalArgumentException("package weights must be positive");
            }
        }
    }


    // -------------------------------------------------------------------------
    // HOW TO IDENTIFY BINARY SEARCH ON THE ANSWER IN AN INTERVIEW
    // -------------------------------------------------------------------------
    /*
     * Ask these questions in order:
     *
     * 1. Am I optimizing a numeric value?
     *      Yes. We need the minimum ship capacity.
     *
     * 2. Can I check a proposed answer X efficiently?
     *      Yes. Simulate shipping with capacity X and count the days required.
     *
     * 3. Does making X larger move feasibility in only one direction?
     *      Yes. More capacity cannot require more days.
     *
     * 4. What does the boolean answer pattern look like?
     *      Too-small capacities are false; sufficiently large capacities are
     *      true. The pattern is FALSE ... FALSE, TRUE ... TRUE.
     *
     * 5. Which boundary do I need?
     *      The minimum capacity that works: the FIRST TRUE.
     *
     * 6. What are the tightest useful bounds?
     *      low = max(weights), high = sum(weights).
     *
     * This reasoning is reusable for problems such as:
     *   - Koko Eating Bananas: minimum eating speed.
     *   - Minimum Days to Make Bouquets: minimum day.
     *   - Smallest Divisor Given a Threshold: minimum divisor.
     *   - Split Array Largest Sum: minimize the largest subarray sum.
     *
     * The exact feasibility function and greedy rule change from problem to
     * problem, but the answer-space binary-search reasoning is the same.
     */


    // -------------------------------------------------------------------------
    // DRY RUN: weights = [3, 2, 2, 4, 1, 4], daysAllowed = 3
    // -------------------------------------------------------------------------
    /*
     * First establish the answer range:
     *
     *   max(weights) = 4  -> low = 4
     *   sum(weights) = 16 -> high = 16
     *
     * Binary-search iterations:
     *
     *   1) low=4, high=16, mid=10
     *      Capacity 10:
     *        Day 1: 3 + 2 + 2 = 7; next package 4 would make 11, so stop.
     *        Day 2: 4 + 1 + 4 = 9.
     *      Days used = 2 <= 3 -> FEASIBLE.
     *      Save answer=10; search left: high=9.
     *
     *   2) low=4, high=9, mid=6
     *      Capacity 6:
     *        Day 1: 3 + 2 = 5; next package 2 would make 7, so stop.
     *        Day 2: 2 + 4 = 6; next package 1 would make 7, so stop.
     *        Day 3: 1 + 4 = 5.
     *      Days used = 3 <= 3 -> FEASIBLE.
     *      Save answer=6; search left: high=5.
     *
     *   3) low=4, high=5, mid=4
     *      Capacity 4:
     *        Day 1: 3; package 2 does not fit.
     *        Day 2: 2 + 2 = 4; package 4 does not fit.
     *        Day 3: 4; package 1 does not fit.
     *        Day 4: 1; package 4 does not fit.
     *        Day 5: 4.
     *      Days used = 5 > 3 -> INFEASIBLE.
     *      Search right: low=5.
     *
     *   4) low=5, high=5, mid=5
     *      Capacity 5:
     *        Day 1: 3 + 2 = 5.
     *        Day 2: 2; package 4 does not fit after it.
     *        Day 3: 4 + 1 = 5.
     *        Day 4: 4.
     *      Days used = 4 > 3 -> INFEASIBLE.
     *      Search right: low=6.
     *
     *   Now low=6, high=5, so the loop ends.
     *   The smallest feasible capacity saved in answer is 6.
     *
     * Result: 6
     */


    // -------------------------------------------------------------------------
    // TEST HARNESS
    // -------------------------------------------------------------------------

    private record TestCase(int[] weights, int daysAllowed, int expected) {}

    public static void main(String[] args) {
        TestCase[] testCases = {
            new TestCase(new int[]{3, 2, 2, 4, 1, 4}, 3, 6),
            new TestCase(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5, 15),
            new TestCase(new int[]{1, 2, 3, 4, 5}, 5, 5),
            new TestCase(new int[]{3, 2, 2, 4, 1, 4}, 1, 16),
            new TestCase(new int[]{10}, 1, 10),
            new TestCase(new int[]{10, 10, 10, 10}, 2, 20)
        };

        System.out.println("--- Example Tests ---");
        for (int i = 0; i < testCases.length; i++) {
            TestCase testCase = testCases[i];

            int bruteForceResult = shipWithinDaysBruteForce(
                    testCase.weights(), testCase.daysAllowed());
            int binarySearchResult = shipWithinDays(
                    testCase.weights(), testCase.daysAllowed());

            boolean passed = bruteForceResult == testCase.expected()
                    && binarySearchResult == testCase.expected();

            System.out.printf(
                    "Test %d | weights=%-32s days=%d | expected=%d | brute=%d | binary=%d | passed=%b%n",
                    i + 1,
                    Arrays.toString(testCase.weights()),
                    testCase.daysAllowed(),
                    testCase.expected(),
                    bruteForceResult,
                    binarySearchResult,
                    passed);

            if (!passed) {
                throw new AssertionError("Example test failed at index " + i);
            }
        }

        // Randomized cross-check:
        // For small arrays, brute force is fast enough to act as a correctness
        // reference. Compare its answer against binary search on many inputs.
        System.out.println("\n--- Randomized Cross-Check ---");
        Random random = new Random(42);
        int trials = 2_000;

        for (int trial = 0; trial < trials; trial++) {
            int n = 1 + random.nextInt(10);
            int[] weights = new int[n];
            for (int i = 0; i < n; i++) {
                weights[i] = 1 + random.nextInt(20);
            }

            int daysAllowed = 1 + random.nextInt(n);

            int bruteForceResult = shipWithinDaysBruteForce(weights, daysAllowed);
            int binarySearchResult = shipWithinDays(weights, daysAllowed);

            if (bruteForceResult != binarySearchResult) {
                throw new AssertionError(
                        "Mismatch on trial " + trial
                                + ": weights=" + Arrays.toString(weights)
                                + ", daysAllowed=" + daysAllowed
                                + ", bruteForce=" + bruteForceResult
                                + ", binarySearch=" + binarySearchResult);
            }
        }

        System.out.println("All " + trials + " randomized cross-checks passed.");
    }
}

