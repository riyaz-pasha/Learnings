import java.util.Arrays;

class MinCostForTickets {

    /*
     * LeetCode 983: Minimum Cost For Tickets
     *
     * We are given:
     * - days[]: sorted travel days
     * - costs[]: prices of 1-day, 7-day, and 30-day passes
     *
     * A pass can cover consecutive calendar days.
     * We need the minimum total cost to cover every travel day.
     *
     * Approaches:
     * 1. Pure recursion using travel-day index
     * 2. Top-down memoization using travel-day index
     * 3. Bottom-up DP using travel-day index
     * 4. Bottom-up DP using calendar days (your approach)
     * 5. Calendar-day DP with O(1) auxiliary space
     */


    // ============================================================
    // APPROACH 1: PURE RECURSION
    // ============================================================

    /*
     * STATE:
     *
     * solve(index) = minimum cost required to cover all travel days
     * starting from days[index] through the end.
     *
     * At each travel day, we can buy:
     * - 1-day pass
     * - 7-day pass
     * - 30-day pass
     *
     * A pass covers the current travel day and potentially several
     * following travel days.
     *
     * Instead of processing every day covered by a pass, we jump
     * directly to the next travel day not covered by that pass.
     *
     * BASE CASE:
     *
     * If index == days.length, all travel days are covered.
     * Therefore, the remaining cost is 0.
     *
     * TRANSITION:
     *
     * For a pass with duration D:
     *
     * 1. Buy the pass on days[index].
     * 2. It covers calendar days:
     *      days[index] through days[index] + D - 1
     * 3. Find the first travel day >= days[index] + D.
     * 4. Recursively solve from that travel day.
     *
     * Time Complexity:
     * Exponential in the worst case due to repeated subproblems.
     *
     * Space Complexity:
     * O(n) recursion stack in the worst case.
     */

    public int mincostTicketsRecursion(int[] days, int[] costs) {

        return solveRecursion(days, costs, 0);
    }

    private int solveRecursion(int[] days, int[] costs, int index) {

        // All travel days have been covered.
        if (index == days.length) {
            return 0;
        }

        int currentTravelDay = days[index];

        // Option 1: Buy a 1-day pass.
        int nextIndexAfter1DayPass =
                findNextTravelDay(days, index, currentTravelDay + 1);

        int cost1 =
                costs[0] +
                solveRecursion(days, costs, nextIndexAfter1DayPass);


        // Option 2: Buy a 7-day pass.
        int nextIndexAfter7DayPass =
                findNextTravelDay(days, index, currentTravelDay + 7);

        int cost7 =
                costs[1] +
                solveRecursion(days, costs, nextIndexAfter7DayPass);


        // Option 3: Buy a 30-day pass.
        int nextIndexAfter30DayPass =
                findNextTravelDay(days, index, currentTravelDay + 30);

        int cost30 =
                costs[2] +
                solveRecursion(days, costs, nextIndexAfter30DayPass);


        // Choose the cheapest of the three options.
        return Math.min(cost1, Math.min(cost7, cost30));
    }


    /*
     * Finds the first travel day whose value is >= targetDay.
     *
     * A pass starting on currentTravelDay with duration D covers:
     *
     * currentTravelDay ... currentTravelDay + D - 1
     *
     * So the next uncovered travel day must be:
     *
     * >= currentTravelDay + D
     *
     * This simple linear search is sufficient for the recursive
     * and memoized approaches.
     */
    private int findNextTravelDay(
            int[] days,
            int startIndex,
            int targetDay) {

        int index = startIndex;

        while (index < days.length && days[index] < targetDay) {
            index++;
        }

        return index;
    }


    // ============================================================
    // APPROACH 2: TOP-DOWN MEMOIZATION
    // ============================================================

    /*
     * The recursive approach may solve the same index repeatedly.
     *
     * For example, different pass choices may eventually lead to
     * the same next travel-day index.
     *
     * Since solve(index) always returns the same answer for the
     * same index, we can cache it.
     *
     * memo[index] = minimum cost required to cover travel days
     * starting from days[index].
     *
     * Time Complexity:
     * O(n^2) with the linear next-day search.
     *
     * There are O(n) states, and each state performs up to three
     * linear searches.
     *
     * Space Complexity:
     * O(n) memo + O(n) recursion stack.
     */

    public int mincostTicketsMemoization(int[] days, int[] costs) {

        int[] memo = new int[days.length];

        // -1 means the state has not been calculated yet.
        Arrays.fill(memo, -1);

        return solveMemo(days, costs, 0, memo);
    }

    private int solveMemo(
            int[] days,
            int[] costs,
            int index,
            int[] memo) {

        if (index == days.length) {
            return 0;
        }

        // Return the cached answer if already calculated.
        if (memo[index] != -1) {
            return memo[index];
        }

        int currentTravelDay = days[index];

        int nextIndex1 =
                findNextTravelDay(days, index, currentTravelDay + 1);

        int nextIndex7 =
                findNextTravelDay(days, index, currentTravelDay + 7);

        int nextIndex30 =
                findNextTravelDay(days, index, currentTravelDay + 30);


        int cost1 =
                costs[0] +
                solveMemo(days, costs, nextIndex1, memo);

        int cost7 =
                costs[1] +
                solveMemo(days, costs, nextIndex7, memo);

        int cost30 =
                costs[2] +
                solveMemo(days, costs, nextIndex30, memo);


        memo[index] = Math.min(cost1, Math.min(cost7, cost30));

        return memo[index];
    }


    // ============================================================
    // APPROACH 3: BOTTOM-UP DP USING TRAVEL-DAY INDEX
    // ============================================================

    /*
     * This is the iterative version of the memoized solution.
     *
     * STATE:
     *
     * dp[index] = minimum cost required to cover travel days
     * starting from days[index].
     *
     * This is a suffix DP.
     *
     * BASE CASE:
     *
     * dp[n] = 0
     *
     * where n = days.length.
     *
     * No travel days remain after index n.
     *
     * ITERATION DIRECTION:
     *
     * We process indices from n - 1 down to 0.
     *
     * Each state depends on future indices, so those future states
     * must be calculated first.
     *
     * Time Complexity:
     * O(n^2) using linear searches.
     *
     * Space Complexity:
     * O(n).
     */

    public int mincostTicketsTravelDayDP(int[] days, int[] costs) {

        int n = days.length;

        // dp[n] = 0 because no travel days remain.
        int[] dp = new int[n + 1];

        // Process travel days from last to first.
        for (int index = n - 1; index >= 0; index--) {

            int currentTravelDay = days[index];

            int nextIndex1 =
                    findNextTravelDay(days, index, currentTravelDay + 1);

            int nextIndex7 =
                    findNextTravelDay(days, index, currentTravelDay + 7);

            int nextIndex30 =
                    findNextTravelDay(days, index, currentTravelDay + 30);


            int cost1 = costs[0] + dp[nextIndex1];

            int cost7 = costs[1] + dp[nextIndex7];

            int cost30 = costs[2] + dp[nextIndex30];


            dp[index] = Math.min(cost1, Math.min(cost7, cost30));
        }

        // Starting from the first travel day means index 0.
        return dp[0];
    }


    // ============================================================
    // APPROACH 4: BOTTOM-UP DP USING CALENDAR DAYS
    // ============================================================

    /*
     * This is your approach.
     *
     * STATE:
     *
     * dp[day] = minimum cost required to cover all travel days
     * from day 1 through day.
     *
     * We build the answer forward, one calendar day at a time.
     *
     * If today is NOT a travel day:
     *
     *     dp[day] = dp[day - 1]
     *
     * No pass needs to be purchased today.
     *
     * If today IS a travel day:
     *
     * We must ensure that today's travel is covered.
     *
     * Option 1:
     * Buy a 1-day pass today.
     * Previous days are covered by dp[day - 1].
     *
     * Option 2:
     * Buy a 7-day pass today.
     * Previous travel days before the pass starts are covered
     * by dp[day - 7].
     *
     * Option 3:
     * Buy a 30-day pass today.
     * Previous travel days before the pass starts are covered
     * by dp[day - 30].
     *
     * The pass bought today covers today's travel and the
     * following days within its duration.
     *
     * Time Complexity:
     * O(D), where D is the last travel day.
     *
     * Space Complexity:
     * O(D) for dp and travelDays.
     */

    public int mincostTicketsCalendarDP(int[] days, int[] costs) {

        int lastDay = days[days.length - 1];

        int[] dp = new int[lastDay + 1];

        boolean[] travelDays = new boolean[lastDay + 1];

        // Mark the days on which we actually travel.
        for (int day : days) {
            travelDays[day] = true;
        }

        // Calculate the minimum cost for every calendar day.
        for (int day = 1; day <= lastDay; day++) {

            // No travel today.
            // The minimum cost remains the same as yesterday.
            if (!travelDays[day]) {

                dp[day] = dp[day - 1];

            } else {

                // Buy a 1-day pass covering today's travel.
                int cost1 =
                        dp[Math.max(0, day - 1)] + costs[0];

                // Buy a 7-day pass covering today's travel.
                int cost7 =
                        dp[Math.max(0, day - 7)] + costs[1];

                // Buy a 30-day pass covering today's travel.
                int cost30 =
                        dp[Math.max(0, day - 30)] + costs[2];


                // Choose the cheapest pass.
                dp[day] = Math.min(cost1, Math.min(cost7, cost30));
            }
        }

        return dp[lastDay];
    }


    // ============================================================
    // APPROACH 5: CALENDAR-DAY DP WITH O(1) AUXILIARY SPACE
    // ============================================================

    /*
     * The calendar-day DP only needs the previous 30 days of
     * information to calculate the current state.
     *
     * Therefore, we do not need to store the entire dp[] array.
     *
     * We maintain a circular buffer of 31 positions.
     *
     * Why 31?
     *
     * At day D, we may need:
     * - dp[D - 1]
     * - dp[D - 7]
     * - dp[D - 30]
     *
     * A buffer of 31 lets us store dp[D] without overwriting
     * dp[D - 30] before we use it.
     *
     * We also use a boolean travelDays array to identify travel
     * days. Since the problem guarantees days <= 365, this is
     * bounded by a small constant.
     *
     * Time Complexity:
     * O(D).
     *
     * Space Complexity:
     * O(1) auxiliary DP space, with a bounded travelDays array.
     */

    public int mincostTicketsCalendarSpaceOptimized(
            int[] days,
            int[] costs) {

        int lastDay = days[days.length - 1];

        boolean[] travelDays = new boolean[lastDay + 1];

        for (int day : days) {
            travelDays[day] = true;
        }

        // Circular buffer stores DP values for recent days.
        int[] dp = new int[31];

        for (int day = 1; day <= lastDay; day++) {

            int currentIndex = day % 31;

            int previousDayIndex = (day - 1) % 31;
            int previous7DaysIndex = Math.max(0, day - 7) % 31;
            int previous30DaysIndex = Math.max(0, day - 30) % 31;


            if (!travelDays[day]) {

                dp[currentIndex] = dp[previousDayIndex];

            } else {

                int cost1 =
                        dp[previousDayIndex] + costs[0];

                int cost7 =
                        dp[previous7DaysIndex] + costs[1];

                int cost30 =
                        dp[previous30DaysIndex] + costs[2];


                dp[currentIndex] =
                        Math.min(cost1, Math.min(cost7, cost30));
            }
        }

        return dp[lastDay % 31];
    }
}
















































class MinCostForTickets {

    // ✅ Time and Space Complexity
    // Time: O(365) = O(1) practically
    // Space: O(365) = O(1) practically
    public int mincostTickets(int[] days, int[] costs) {
        int lastDay = days[days.length - 1];
        int[] dp = new int[lastDay + 1];
        boolean[] travelDays = new boolean[lastDay + 1];
        for (int day : days) {
            travelDays[day] = true;
        }

        for (int day = 1; day <= lastDay; day++) {
            if (!travelDays[day]) {
                dp[day] = dp[day - 1]; // no travel, no extra cost
            } else {
                int cost1 = dp[Math.max(0, day - 1)] + costs[0];
                int cost7 = dp[Math.max(0, day - 7)] + costs[1];
                int cost30 = dp[Math.max(0, day - 30)] + costs[2];
                dp[day] = Math.min(cost1, Math.min(cost7, cost30));
            }
        }

        return dp[lastDay];
    }

}
