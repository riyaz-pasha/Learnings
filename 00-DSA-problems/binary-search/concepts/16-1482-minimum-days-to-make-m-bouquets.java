/*
 * Problem Statement: You are given 'N’ roses and you are also given an array
 * 'arr' where 'arr[i]' denotes that the 'ith' rose will bloom on the 'arr[i]th'
 * day.
 * You can only pick already bloomed roses that are adjacent to make a bouquet.
 * You are also told that you require exactly 'k' adjacent bloomed roses to make
 * a single bouquet.
 * Find the minimum number of days required to make at least ‘m' bouquets each
 * containing 'k' roses. Return -1 if it is not possible.
 */

class MinimumDaysToMakeMBouquets {

    public int minDays(int[] nums, int k, int m) {
        int n = nums.length;
        if ((long) (m * k) > n) {
            return -1;
        }

        int[] minAndMax = this.minMax(nums);
        int low = minAndMax[0], high = minAndMax[1];
        int result = high;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (this.possible(nums, k, m, mid)) {
                result = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return result;
    }

    public boolean possible(int[] arr, int m, int k, int day) {
        int n = arr.length; // Size of the array
        int cnt = 0;
        int noOfB = 0;
        // Count the number of bouquets:
        for (int i = 0; i < n; i++) {
            if (arr[i] <= day) {
                cnt++;
            } else {
                noOfB += (cnt / k);
                cnt = 0;
            }
        }
        noOfB += (cnt / k);
        return noOfB >= m;
    }

    private int[] minMax(int[] nums) {
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int num : nums) {
            min = Math.min(min, num);
            max = Math.max(max, num);
        }
        return new int[] { min, max };
    }

    public int roseGarden(int[] arr, int k, int m) {
        long val = (long) m * k;
        int n = arr.length; // Size of the array
        if (val > n)
            return -1; // Impossible case.
        // Find maximum and minimum:
        int mini = Integer.MAX_VALUE, maxi = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            mini = Math.min(mini, arr[i]);
            maxi = Math.max(maxi, arr[i]);
        }

        // Apply binary search:
        int low = mini, high = maxi;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (this.possible(arr, m, k, mid)) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }

}















































class RoseBouquets {

    /**
     * Problem:
     * Given bloomDay[i] = day when flower i blooms.
     * We need to make exactly m bouquets.
     * Each bouquet needs k adjacent bloomed flowers.
     *
     * Return the minimum day such that we can make at least m bouquets.
     *
     * -------------------------------------------------------------
     * KEY INTERVIEW INSIGHT (Binary Search on Answer):
     *
     * Keywords / cues that suggest Binary Search on Answer:
     *
     * 1) "minimum day" / "minimum time" / "minimum capacity"
     *      -> We are minimizing a numeric answer.
     *
     * 2) We can check feasibility:
     *      "If I pick a day X, can I make m bouquets?"
     *      -> This gives a boolean function feasible(X).
     *
     * 3) Monotonic property exists:
     *      If day X works, then any day > X will also work,
     *      because more flowers will bloom with more days.
     *
     * This creates a pattern:
     *      false false false true true true true
     * which is exactly where binary search applies.
     *
     * -------------------------------------------------------------
     * Time Complexity:
     *   Binary Search runs log(maxDay) times (~log(1e9) ≈ 30)
     *   Each feasibility check scans the array: O(n)
     *   Total: O(n log 1e9) = O(n log maxDay)
     *
     * Space Complexity:
     *   O(1)
     */
    public int minDays(int[] bloomDay, int m, int k) {

        int n = bloomDay.length;

        // -------------------------------------------------------------
        // Quick impossible check:
        // If total flowers needed (m*k) is greater than available flowers,
        // we can never form m bouquets.
        // -------------------------------------------------------------
        if ((long) m * k > n) {
            return -1;
        }

        // -------------------------------------------------------------
        // Binary Search on Answer:
        //
        // low  = minimum possible day
        // high = maximum possible day
        //
        // We can take:
        // low = 1
        // high = 1e9 (constraints)
        //
        // More optimized:
        // low = min(bloomDay)
        // high = max(bloomDay)
        // (but 1..1e9 also works fine)
        // -------------------------------------------------------------
        int low = 1;
        int high = (int) 1e9;

        int result = -1;

        // -------------------------------------------------------------
        // Binary Search for FIRST TRUE:
        //
        // We want the smallest day such that:
        //   canMakeBouquets(day) == true
        //
        // So whenever mid is possible, we try smaller (high = mid - 1)
        // -------------------------------------------------------------
        while (low <= high) {

            int mid = low + (high - low) / 2;

            // Check if it's possible to make m bouquets by day=mid
            if (canMakeBouquets(bloomDay, m, k, mid)) {

                // mid is a valid day, store it
                result = mid;

                // Try to find an even smaller valid day
                high = mid - 1;
            } else {
                // mid is too small (not enough flowers bloomed yet)
                low = mid + 1;
            }
        }

        return result;
    }

    /**
     * Feasibility function:
     * Returns true if we can make at least m bouquets on or before 'day'.
     *
     * How we check:
     * -------------------------------------------------------------
     * We scan bloomDay array:
     * - if bloomDay[i] <= day, the flower is bloomed, so it can be used.
     * - we count consecutive bloomed flowers (adjacent requirement).
     *
     * Every time consecutive bloomed flowers reach k:
     * - we form 1 bouquet
     * - reset adjacency count to 0 (because those flowers are used)
     *
     * Example:
     * bloomDay = [1,10,3,10,2]
     * day = 3
     *
     * bloomed status = [Y, N, Y, N, Y]
     * adjacency runs:
     *   Y -> 1
     *   N -> reset
     *   Y -> 1
     *   N -> reset
     *   Y -> 1
     *
     * If k=1, bouquets=3
     * If k=2, bouquets=0
     *
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */
    private boolean canMakeBouquets(int[] bloomDay, int m, int k, int day) {

        int bouquets = 0;
        int adjacent = 0;

        for (int bloom : bloomDay) {

            // flower is bloomed and can be used
            if (bloom <= day) {
                adjacent++;

                // once we collect k adjacent flowers -> one bouquet formed
                if (adjacent == k) {
                    bouquets++;
                    adjacent = 0; // reset for next bouquet

                    // small optimization: if already enough bouquets, stop early
                    if (bouquets >= m) {
                        return true;
                    }
                }
            }
            // flower is not bloomed yet -> adjacency breaks
            else {
                adjacent = 0;
            }
        }

        return bouquets >= m;
    }
}












































/**
 * LeetCode 1482 - Minimum Number of Days to Make m Bouquets
 *
 * Problem:
 * --------
 * We are given:
 *
 *   bloomDay[i] = the day on which flower i blooms.
 *   m           = the exact number of bouquets we need to make.
 *   k           = the number of ADJACENT flowers required for one bouquet.
 *
 * A flower can be used on day D only when bloomDay[i] <= D.
 * A flower can be used in at most one bouquet.
 * Flowers used by the same bouquet must be adjacent in the original array.
 *
 * Return the minimum day on which it is possible to make exactly m bouquets.
 * Return -1 if it is impossible.
 *
 * IMPORTANT:
 * The feasibility function checks whether we can make AT LEAST m bouquets.
 * This is equivalent to making EXACTLY m bouquets: if we can make more than
 * m disjoint bouquets, we can simply choose any m of them and leave the rest
 * unused.
 *
 * This file demonstrates two approaches:
 *
 *   1. Brute Force: try every possible day from min(bloomDay) to max(bloomDay).
 *   2. Binary Search on Answer: find the FIRST day for which making m bouquets
 *      becomes possible.
 */
public class RoseBouquets {

    // ========================================================================
    // APPROACH 1: BRUTE FORCE / LINEAR SEARCH OVER POSSIBLE DAYS
    // ========================================================================
    /**
     * Idea:
     * -----
     * We want the minimum day. The most direct approach is to try days in
     * increasing order and stop at the first day on which we can make enough
     * bouquets.
     *
     * We do not need to start at day 1 or continue forever:
     *
     *   - Before min(bloomDay), no flower has bloomed. Making a bouquet is
     *     impossible.
     *
     *   - After max(bloomDay), no additional flower will bloom. The set of
     *     available flowers will be exactly the same as it was on maxDay.
     *
     * Therefore, every potentially useful answer lies in:
     *
     *          [ min(bloomDay), max(bloomDay) ]
     *
     * Algorithm:
     * ----------
     * 1. First check whether we have enough flowers in total.
     *    Each bouquet requires k different flowers, so m * k flowers are
     *    required. If m * k > n, the answer is impossible.
     *
     * 2. Find the minimum and maximum bloom days.
     *
     * 3. Try each day in increasing order.
     *
     * 4. For each day, call canMakeBouquets(...).
     *
     * 5. Return the first day that passes the feasibility check.
     *
     * Why does the first feasible day give the minimum?
     * --------------------------------------------------
     * Because we examine days in increasing order. Every earlier day has
     * already been checked and found infeasible. Therefore, the first day
     * that succeeds is necessarily the minimum valid day.
     *
     * Time Complexity:
     * ----------------
     * Let:
     *   n = number of flowers
     *   D = max(bloomDay) - min(bloomDay) + 1
     *
     * Finding minDay and maxDay: O(n)
     * One feasibility check:     O(n)
     * Number of days checked:    at most D
     *
     * Total: O(n + n * D) = O(n * D)
     *
     * If the bloom-day range is large (for example, close to 10^9), this
     * approach is too slow. That is the reason to look for binary search on
     * the answer.
     *
     * Space Complexity: O(1)
     * We use only a fixed number of variables; no extra array or collection.
     */
    public static int minDaysBruteForce(int[] bloomDay, int m, int k) {

        int n = bloomDay.length;

        // ------------------------------------------------------------
        // Step 1: Check whether enough flowers exist at all.
        // ------------------------------------------------------------
        // Every bouquet consumes k distinct flowers.
        // For m bouquets, at least m * k flowers are necessary.
        //
        // Cast to long BEFORE multiplying. If m and k are large, m * k
        // using int arithmetic could overflow and produce an incorrect
        // result.
        if ((long) m * k > n) {
            return -1;
        }

        // ------------------------------------------------------------
        // Step 2: Find the useful search boundaries.
        // ------------------------------------------------------------
        int minDay = Integer.MAX_VALUE;
        int maxDay = Integer.MIN_VALUE;

        for (int day : bloomDay) {
            minDay = Math.min(minDay, day);
            maxDay = Math.max(maxDay, day);
        }

        // ------------------------------------------------------------
        // Step 3: Try every possible day in increasing order.
        // ------------------------------------------------------------
        // We start from minDay because no flowers are bloomed earlier.
        // We stop at maxDay because all flowers have bloomed by then.
        //
        // The problem constraints keep bloom days within a safe int range.
        for (int day = minDay; day <= maxDay; day++) {

            // Can we make at least m bouquets by this day?
            if (canMakeBouquets(bloomDay, m, k, day)) {

                // Since days are checked from smallest to largest,
                // this is the minimum feasible day.
                return day;
            }
        }

        // With m * k <= n, maxDay should be feasible because every flower
        // has bloomed by then. Keep this return as a defensive fallback.
        return -1;
    }


    // ========================================================================
    // APPROACH 2: BINARY SEARCH ON ANSWER
    // ========================================================================
    /**
     * Main idea:
     * ----------
     * Instead of checking every day one by one, ask:
     *
     *   "If I choose day X, is it possible to make at least m bouquets?"
     *
     * This question has a boolean answer:
     *
     *   canMakeBouquets(X) -> true or false
     *
     * More importantly, this boolean answer is MONOTONIC as X increases.
     *
     * If a day X is feasible, every later day is also feasible because
     * flowers that have already bloomed remain bloomed. More days can only
     * make additional flowers available; they cannot make an existing
     * bouquet invalid.
     *
     * Thus, the answer space looks like:
     *
     *        Day:       1  2  3  4  5  6  7  8  9
     *        Possible:  F  F  F  F  T  T  T  T  T
     *                                ^
     *                         first feasible day
     *
     * This is the FIRST TRUE binary-search pattern.
     *
     * Why low = min(bloomDay)?
     * ------------------------
     * Before the earliest bloom day, zero flowers have bloomed, so making
     * any bouquet is impossible. There is no reason to search below minDay.
     *
     * Why high = max(bloomDay)?
     * -------------------------
     * By maxDay, every flower has bloomed. If m * k <= n, we can take the
     * first k flowers for one bouquet, the next k for another, and so on.
     * These groups are adjacent, disjoint, and provide at least m bouquets.
     * Therefore maxDay is guaranteed to be feasible after the impossible
     * case has been ruled out.
     *
     * We could also use the problem's broad constraints, such as 1..10^9.
     * Using the actual minimum and maximum values in the input is tighter
     * and can reduce the number of binary-search iterations.
     *
     * Binary-search decisions:
     * ------------------------
     * If mid is feasible:
     *   - mid is a valid answer.
     *   - Save it in result.
     *   - Search the smaller days: high = mid - 1.
     *
     * If mid is infeasible:
     *   - mid is too early; not enough usable adjacent flowers exist.
     *   - Every earlier day is also infeasible.
     *   - Search larger days: low = mid + 1.
     *
     * We explicitly store result because we are searching for the minimum
     * feasible day (the first true position).
     *
     * Time Complexity:
     * ----------------
     * Let D = maxDay - minDay + 1.
     *
     * Finding minDay and maxDay: O(n)
     * Each feasibility check:    O(n)
     * Binary-search iterations:  O(log D)
     *
     * Total: O(n + n * log D) = O(n * log D)
     *
     * Since bloom days are at most 10^9 in the usual constraints,
     * log2(10^9) is approximately 30. So we perform about 30 array scans
     * instead of potentially scanning once for every day in the range.
     *
     * Space Complexity: O(1)
     * Binary search and the feasibility check use only a fixed number of
     * additional variables.
     */
    public static int minDaysBinarySearch(int[] bloomDay, int m, int k) {

        int n = bloomDay.length;

        // ------------------------------------------------------------
        // Step 1: Rule out impossible inputs.
        // ------------------------------------------------------------
        // We need m * k distinct flowers.
        // Adjacent placement may make the problem harder, but it cannot
        // reduce this minimum total-flower requirement.
        if ((long) m * k > n) {
            return -1;
        }

        // ------------------------------------------------------------
        // Step 2: Find the tightest possible answer range.
        // ------------------------------------------------------------
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;

        for (int day : bloomDay) {
            low = Math.min(low, day);
            high = Math.max(high, day);
        }

        // At this point:
        //   low  = earliest day on which even one flower can be bloomed.
        //   high = day by which every flower is definitely bloomed.
        //
        // The minimum feasible answer must lie somewhere in [low, high].

        int result = -1;

        // ------------------------------------------------------------
        // Step 3: Binary search for the FIRST TRUE day.
        // ------------------------------------------------------------
        while (low <= high) {

            // Overflow-safe midpoint calculation.
            // It avoids calculating (low + high) directly.
            int mid = low + (high - low) / 2;

            // Is it possible to make at least m bouquets by day mid?
            if (canMakeBouquets(bloomDay, m, k, mid)) {

                // TRUE means mid is a valid answer.
                result = mid;

                // But perhaps an earlier day is also feasible.
                // Keep searching the left half to minimize the answer.
                high = mid - 1;

            } else {

                // FALSE means day mid is too early.
                // Since feasibility is monotonic, every day <= mid is
                // also infeasible. Discard the left half, including mid.
                low = mid + 1;
            }
        }

        return result;
    }


    // ========================================================================
    // SHARED GREEDY FEASIBILITY CHECK
    // ========================================================================
    /**
     * Question answered by this method:
     * ---------------------------------
     * "By the given day, can we make at least m non-overlapping bouquets,
     *  with exactly k adjacent bloomed flowers in each bouquet?"
     *
     * A flower has bloomed by 'day' when:
     *
     *       bloomDay[i] <= day
     *
     * We scan from left to right and count consecutive bloomed flowers.
     *
     * Variables:
     * ----------
     * adjacent:
     *   Number of consecutive bloomed flowers in the current run that have
     *   not yet been assigned to a bouquet.
     *
     * bouquets:
     *   Number of disjoint bouquets formed so far.
     *
     * Scan rules:
     * -----------
     * 1. If bloomDay[i] <= day:
     *      The flower is available. Increase adjacent.
     *
     * 2. When adjacent == k:
     *      We have k consecutive available flowers, so form one bouquet.
     *      Increase bouquets and reset adjacent to 0 because those k flowers
     *      have now been consumed and cannot be reused.
     *
     * 3. If bloomDay[i] > day:
     *      The flower is not available. It breaks the consecutive run.
     *      Reset adjacent to 0.
     *
     * 4. As soon as bouquets >= m:
     *      Return true. We do not need to inspect the rest of the array.
     *
     * WHY DOES THE GREEDY CHOICE WORK?
     * --------------------------------
     * This is an important interview question.
     *
     * Consider a consecutive run of L bloomed flowers, with no unbloomed
     * flower between them. Since every bouquet needs k adjacent flowers,
     * the maximum number of disjoint bouquets from this run is:
     *
     *                         floor(L / k)
     *
     * The greedy scan takes the first k flowers, then the next k flowers,
     * and continues. It therefore creates exactly floor(L / k) bouquets.
     * No strategy can create more, because each bouquet consumes k distinct
     * flowers from this run.
     *
     * An unbloomed flower separates one run from the next. A bouquet cannot
     * cross that position, so each run can be considered independently.
     * The greedy scan obtains the maximum possible number from every run.
     * Therefore, it obtains the maximum possible total number of bouquets.
     *
     * Another way to see the greedy choice:
     * - Taking the leftmost k available adjacent flowers is safe.
     * - It consumes the earliest possible block.
     * - It leaves the remaining suffix of the run available for later groups.
     * - Delaying the first bouquet cannot create more room or more flowers.
     *
     * WHY IS "AT LEAST m" ENOUGH WHEN THE PROBLEM SAYS "EXACTLY m"?
     * -------------------------------------------------------------
     * The greedy method constructs disjoint bouquets. If it can construct
     * 4 disjoint bouquets and the requirement is exactly 3, we can simply
     * select any 3 of those 4 bouquets. We do not have to use every bloomed
     * flower. Therefore:
     *
     *       maximum possible bouquets >= m
     *
     * is precisely the feasibility condition.
     *
     * Time Complexity: O(n)
     * Each flower is visited at most once.
     *
     * Space Complexity: O(1)
     * Only adjacent and bouquets are maintained.
     */
    private static boolean canMakeBouquets(int[] bloomDay, int m, int k, int day) {

        int bouquets = 0;
        int adjacent = 0;

        for (int bloom : bloomDay) {

            // --------------------------------------------------------
            // Case 1: This flower has bloomed by the chosen day.
            // --------------------------------------------------------
            if (bloom <= day) {

                // Extend the current consecutive bloomed run.
                adjacent++;

                // We have collected k adjacent, unused flowers.
                if (adjacent == k) {

                    // Use these k flowers to create one bouquet.
                    bouquets++;

                    // Reset because flowers cannot be reused.
                    // The next bouquet must use flowers after this group.
                    adjacent = 0;

                    // We only need at least m bouquets.
                    // Stop early once the requirement is satisfied.
                    if (bouquets >= m) {
                        return true;
                    }
                }

            } else {

                // ----------------------------------------------------
                // Case 2: This flower has NOT bloomed yet.
                // ----------------------------------------------------
                // It breaks adjacency. A bouquet cannot use flowers from
                // both sides of this unavailable position.
                adjacent = 0;
            }
        }

        // The complete scan may finish without reaching m bouquets.
        return bouquets >= m;
    }


    // ========================================================================
    // MAIN METHOD: SAMPLE EXECUTION AND A SMALL DRY RUN
    // ========================================================================
    public static void main(String[] args) {

        int[] bloomDay = { 1, 10, 3, 10, 2 };
        int m = 2;
        int k = 2;

        System.out.println("Brute force answer: "
                + minDaysBruteForce(bloomDay, m, k));

        System.out.println("Binary search answer: "
                + minDaysBinarySearch(bloomDay, m, k));

        // Expected output:
        // Brute force answer: 10
        // Binary search answer: 10
        //
        // Why is the answer 10?
        // ---------------------
        // bloomDay = [1, 10, 3, 10, 2]
        // m = 2 bouquets
        // k = 2 adjacent flowers per bouquet
        //
        // On day 3:
        //   Index:         0  1  2  3  4
        //   bloomDay:      1 10  3 10  2
        //   Bloomed?:      Y  N  Y  N  Y
        //
        // The unbloomed flowers at indices 1 and 3 break adjacency.
        // We have three isolated bloomed flowers, but no pair of adjacent
        // bloomed flowers. Therefore, we can make 0 bouquets.
        //
        // On day 10:
        //   Index:         0  1  2  3  4
        //   Bloomed?:      Y  Y  Y  Y  Y
        //
        // Greedy grouping with k = 2:
        //   Bouquet 1: indices [0, 1]
        //   Bouquet 2: indices [2, 3]
        //   Unused:    index  [4]
        //
        // We can make exactly 2 bouquets, so day 10 is feasible.
        // No earlier day is feasible; therefore, the minimum day is 10.
    }
}

/*
 * ============================================================================
 * HOW TO RECOGNIZE BINARY SEARCH ON THE ANSWER IN AN INTERVIEW
 * ============================================================================
 *
 * Use this thought process rather than memorizing individual problems.
 *
 * STEP 1: Identify what the problem asks you to minimize or maximize.
 *
 * Here:
 *   We need to MINIMIZE the day on which m bouquets can be made.
 *
 * Other common answer variables include:
 *   - Minimum eating speed
 *   - Minimum ship capacity
 *   - Minimum time to complete jobs
 *   - Maximum minimum distance between placed objects
 *
 * STEP 2: Ask whether a candidate answer can be checked.
 *
 * Here, choose a day X and ask:
 *   "Can I make at least m bouquets by day X?"
 *
 * If we can answer this question efficiently with a boolean function,
 * we have a feasibility predicate:
 *
 *       feasible(X) = canMakeBouquets(..., X)
 *
 * STEP 3: Check whether the predicate is monotonic.
 *
 * Ask:
 *   "If X works, what happens when I increase X?"
 *
 * Here, increasing the day cannot make a bloomed flower unbloom.
 * The set of available flowers only grows. Any bouquet arrangement that
 * worked on day X will still work on a later day.
 *
 * Therefore:
 *
 *       X is feasible  =>  every day greater than X is feasible
 *
 * The boolean pattern is:
 *
 *       FALSE FALSE FALSE TRUE TRUE TRUE TRUE
 *
 * STEP 4: Decide which boundary you need.
 *
 * The problem asks for the MINIMUM feasible day, so find the FIRST TRUE.
 *
 * First True template:
 *
 *       if (feasible(mid)) {
 *           result = mid;
 *           high = mid - 1;  // Try to find an earlier true.
 *       } else {
 *           low = mid + 1;   // Move toward possible days.
 *       }
 *
 * STEP 5: Prove the feasibility check itself is correct.
 *
 * Binary search is only as correct as its predicate. Here, the left-to-right
 * greedy scan counts the maximum number of disjoint groups of k consecutive
 * bloomed flowers. That makes the feasibility check both correct and O(n).
 *
 * KEY DISTINCTION:
 *   Binary search on answer finds the best DAY.
 *   Greedy scanning checks whether that DAY is feasible.
 *
 * These are two separate ideas working together:
 *   1. Binary Search on Answer -> efficiently searches the numeric day space.
 *   2. Greedy -> efficiently counts the maximum bouquets for one candidate day.
 */


