/*
 * Problem Statement: A monkey is given ‘n’ piles of bananas, whereas the 'ith'
 * pile has ‘a[i]’ bananas. An integer ‘h’ is also given, which denotes the time
 * (in hours) for all the bananas to be eaten.
 * 
 * Each hour, the monkey chooses a non-empty pile of bananas and eats ‘k’
 * bananas. If the pile contains less than ‘k’ bananas, then the monkey consumes
 * all the bananas and won’t eat any more bananas in that hour.
 * 
 * Find the minimum number of bananas ‘k’ to eat per hour so that the monkey can
 * eat all the bananas within ‘h’ hours.
 */





/**
 * Koko Eating Bananas - Brute Force and Binary Search on the Answer
 *
 * Problem summary
 * --------------
 * There are several banana piles. Koko chooses a positive integer eating speed k
 * (bananas per hour). In each hour, she chooses ONE pile and eats up to k bananas
 * from that pile. If fewer than k bananas remain in that pile, she finishes that
 * pile and does not use the unused part of that hour on another pile.
 *
 * Given piles[] and a deadline h, find the MINIMUM integer speed k that lets Koko
 * finish every pile within h hours.
 *
 * Example:
 *     piles = [3, 6, 7, 11], h = 8
 *     answer = 4
 *
 * This file contains:
 *   1. Brute force: test every possible speed from 1 to max(piles).
 *   2. Binary search: exploit the monotonicity of the answer space.
 *   3. A common feasibility helper: canEatAll(...).
 *
 * IMPORTANT IDEA
 * --------------
 * For a FIXED speed k, a pile containing p bananas takes ceil(p / k) hours.
 * Therefore, the total hours needed are:
 *
 *     hours(k) = sum over every pile p of ceil(p / k)
 *
 * Koko can finish at speed k exactly when:
 *
 *     hours(k) <= h
 *
 * We use integer arithmetic for the ceiling:
 *
 *     ceil(p / k) = 1 + (p - 1) / k, for p >= 1 and k >= 1
 *
 * This avoids floating-point calculations and avoids the possible overflow in
 * the often-used expression (p + k - 1) / k.
 */
public class MonkeyBananas {

    /**
     * -------------------------------------------------------------------------
     * APPROACH 1: BRUTE FORCE / LINEAR SEARCH OVER THE ANSWER
     * -------------------------------------------------------------------------
     *
     * Intuition
     * ---------
     * The answer is an integer eating speed. Instead of searching the input array
     * for an element, we search all possible ANSWERS (speeds).
     *
     * The smallest meaningful speed is 1 banana per hour.
     * The largest speed we ever need to consider is max(piles): at that speed,
     * Koko can finish each non-empty pile in one hour. A speed larger than the
     * largest pile cannot reduce the time below one hour per pile.
     *
     * So, try:
     *
     *     k = 1, 2, 3, ..., max(piles)
     *
     * For every k, calculate how many hours are needed. The first speed whose
     * required time is <= h is the minimum valid speed, so return it immediately.
     *
     * Why is returning the first valid speed correct?
     * ------------------------------------------------
     * We examine speeds in increasing order. Every smaller speed has already
     * failed. Therefore, the first speed that succeeds is necessarily the
     * minimum speed that succeeds.
     *
     * Time complexity
     * ---------------
     * Let:
     *   n = number of piles
     *   M = maximum pile size
     *
     * We may test M different speeds. Each feasibility test scans up to n piles.
     *
     *     O(n * M)
     *
     * Space complexity: O(1) extra space. We only use a few variables.
     *
     * This is correct, but can be too slow when M is large (for example, 10^9).
     */
    public static int minEatingSpeedBruteForce(int[] piles, int h) {
        validateInput(piles, h);

        if (piles.length == 0) {
            return 0; // No piles means no bananas need to be eaten.
        }

        // It takes at least one hour to finish each non-empty pile because Koko
        // cannot switch piles during an hour. If h < number of piles, no speed
        // can finish all piles in time.
        if (h < piles.length) {
            return -1;
        }

        int maxPile = getMax(piles);

        // Try every possible positive speed, starting from the slowest speed.
        for (int speed = 1; speed <= maxPile; speed++) {

            // The first feasible speed is the minimum feasible speed.
            if (canEatAll(piles, speed, h)) {
                return speed;
            }
        }

        // With h >= piles.length, maxPile is guaranteed to be feasible.
        // This return is a defensive fallback.
        return -1;
    }


    /**
     * -------------------------------------------------------------------------
     * APPROACH 2: BINARY SEARCH ON THE ANSWER
     * -------------------------------------------------------------------------
     *
     * Why can binary search be used here?
     * -----------------------------------
     * We are not searching for a value inside piles[]. We are searching for the
     * minimum speed that satisfies a condition. This is commonly called
     * "binary search on the answer" or "binary search over a monotonic predicate".
     *
     * Define a predicate:
     *
     *     canFinish(k) = canEatAll(piles, k, h)
     *
     * Now consider what happens as speed k increases:
     *
     *   - At a smaller speed, Koko needs more hours (or the same number).
     *   - At a larger speed, Koko needs fewer hours (or the same number).
     *
     * Therefore:
     *
     *   If speed k is feasible, every speed greater than k is also feasible.
     *   If speed k is not feasible, every speed smaller than k is also not feasible.
     *
     * The predicate has this shape:
     *
     *     speed:       1  2  3  4  5  6  7  8 ...
     *     feasible:    F  F  F  T  T  T  T  T ...
     *                            ^
     *                       first true
     *
     * Our task is to find the FIRST TRUE value.
     * Binary search can find that boundary in O(log M) checks instead of trying
     * all M speeds.
     *
     * WHY ARE low AND high CHOSEN THIS WAY?
     * -------------------------------------
     * low = 1
     *   - Speed must be a positive integer.
     *   - A speed of 0 would never consume bananas, so it is not a valid answer.
     *   - Thus, 1 is the smallest possible answer.
     *
     * high = max(piles)
     *   - Let M be the largest pile.
     *   - At speed M, Koko can finish every pile in one hour per pile because
     *     every pile has size <= M.
     *   - So total time is exactly piles.length hours.
     *   - Under the problem's usual constraint h >= piles.length, this speed is
     *     always feasible.
     *   - Any speed above M is unnecessary: it still takes at least one hour for
     *     every pile, so it cannot improve the total hours.
     *
     * Therefore the minimum answer is guaranteed to be in [1, max(piles)].
     *
     * WHY DOES THE BINARY SEARCH MOVE THIS WAY?
     * ----------------------------------------
     * Suppose mid is feasible:
     *
     *     canEatAll(piles, mid, h) == true
     *
     * We have found a speed that works, but it may be larger than necessary.
     * Keep it as a candidate and search the smaller half:
     *
     *     result = mid
     *     high = mid - 1
     *
     * Suppose mid is not feasible:
     *
     *     canEatAll(piles, mid, h) == false
     *
     * This speed is too slow. Every speed smaller than mid is also too slow
     * because smaller speeds cannot finish sooner. Discard the lower half:
     *
     *     low = mid + 1
     *
     * WHY DO WE NEED result?
     * ---------------------
     * We use the inclusive binary-search template (low <= high).
     * When mid is feasible, we record it because it is a valid answer. Then we
     * move left to search for a smaller valid answer.
     *
     * The search may finish after low has crossed high. At that point, result
     * contains the smallest feasible speed encountered.
     *
     * Time complexity
     * ---------------
     * The search interval contains at most M possible speeds. Each iteration
     * approximately halves the interval, so there are O(log M) iterations.
     * Each feasibility check scans at most n piles: O(n).
     *
     *     O(n * log M)
     *
     * Space complexity: O(1) extra space.
     */
    public static int minEatingSpeedBinarySearch(int[] piles, int h) {
        validateInput(piles, h);

        if (piles.length == 0) {
            return 0;
        }

        // At least one hour is required per pile. If the deadline is smaller
        // than the number of piles, there is no possible eating speed.
        if (h < piles.length) {
            return -1;
        }

        // Search only within the range of meaningful answers.
        int low = 1;                 // Minimum valid positive eating speed.
        int high = getMax(piles);    // A speed this large is always sufficient.

        // high is feasible when h >= piles.length, so it is a valid fallback.
        int result = high;

        // Inclusive binary search. Continue while at least one candidate speed
        // remains in the search interval [low, high].
        while (low <= high) {

            // Overflow-safe midpoint calculation.
            // Avoid (low + high) / 2 because low + high could overflow int.
            int mid = low + (high - low) / 2;

            if (canEatAll(piles, mid, h)) {
                // mid works. Store it as a candidate answer.
                result = mid;

                // Since we need the MINIMUM feasible speed, try smaller speeds.
                // mid itself has already been recorded, so exclude it from the
                // remaining search interval.
                high = mid - 1;
            } else {
                // mid is too slow. Smaller speeds require at least as much time,
                // so they cannot work either. Search only larger speeds.
                low = mid + 1;
            }
        }

        return result;
    }


    /**
     * -------------------------------------------------------------------------
     * FEASIBILITY CHECK: CAN KOKO FINISH AT A GIVEN SPEED?
     * -------------------------------------------------------------------------
     *
     * This helper answers a YES/NO question for one fixed speed.
     *
     * For each pile:
     *
     *     hoursForThisPile = ceil(pile / speed)
     *
     * Why the ceiling?
     * ----------------
     * Suppose a pile has 7 bananas and speed = 3.
     *
     *   Hour 1: eat 3, 4 remain.
     *   Hour 2: eat 3, 1 remains.
     *   Hour 3: eat 1, pile is finished.
     *
     * The number of hours is 3, which is ceil(7 / 3).
     *
     * Why do we ADD the hours for all piles?
     * --------------------------------------
     * Koko can work on only one pile in a given hour. If she finishes a small
     * pile before the hour ends, she cannot use the leftover time on another pile.
     * Every pile therefore consumes its own whole number of hours, and the total
     * is the sum of those per-pile hour counts.
     *
     * Why is this calculation optimal / "greedy"?
     * -------------------------------------------
     * For a fixed speed, there is no meaningful choice that can reduce the hours
     * needed for an individual pile: she can eat at most `speed` bananas in an
     * hour, so a pile of size p needs at least ceil(p / speed) hours. Eating at
     * that maximum rate on the selected pile achieves exactly that lower bound.
     * Since an hour cannot be shared between piles, summing these individual
     * minimum hour counts gives the minimum possible total time.
     *
     * This is not a greedy scheduling problem where we compare many competing
     * choices. The per-pile time is forced once speed is fixed; the key operation
     * is counting the minimum required hours.
     *
     * Why use long for totalHours?
     * ---------------------------
     * There may be many piles, and the sum of their required hours can exceed
     * Integer.MAX_VALUE for general inputs. A long prevents overflow from making
     * an impossible speed look feasible.
     *
     * We can return false early as soon as totalHours > h. More piles can only
     * increase the total, so scanning the remaining piles is unnecessary.
     *
     * Time complexity: O(n) in the worst case, where n is piles.length.
     * Space complexity: O(1).
     */
    private static boolean canEatAll(int[] piles, int speed, int h) {
        long totalHours = 0;

        for (int pile : piles) {

            // Exact integer equivalent of ceil(pile / speed), for positive values:
            //
            //     ceil(pile / speed) = 1 + (pile - 1) / speed
            //
            // Use 1L and 1L in the expression so the calculation is performed
            // using long arithmetic.
            long hoursForThisPile = 1L + (pile - 1L) / speed;

            totalHours += hoursForThisPile;

            // Early termination: we already know this speed misses the deadline.
            if (totalHours > h) {
                return false;
            }
        }

        return totalHours <= h;
    }


    /**
     * Returns the largest pile size.
     *
     * This gives the upper bound for the answer. The caller handles an empty
     * array before relying on this method.
     *
     * Time: O(n)
     * Space: O(1)
     */
    private static int getMax(int[] piles) {
        int max = 0;

        for (int pile : piles) {
            max = Math.max(max, pile);
        }

        return max;
    }


    /**
     * Basic input validation for this standalone example.
     * The usual coding-interview problem guarantees positive pile sizes and a
     * positive deadline. Reject invalid values instead of silently producing a
     * misleading result.
     */
    private static void validateInput(int[] piles, int h) {
        if (piles == null) {
            throw new IllegalArgumentException("piles must not be null");
        }

        if (h < 0) {
            throw new IllegalArgumentException("h must not be negative");
        }

        for (int pile : piles) {
            if (pile <= 0) {
                throw new IllegalArgumentException("Every pile must be positive");
            }
        }
    }


    /**
     * -------------------------------------------------------------------------
     * HOW TO RECOGNIZE BINARY SEARCH ON THE ANSWER IN AN INTERVIEW
     * -------------------------------------------------------------------------
     *
     * Use this thought process:
     *
     * 1. Identify what the question asks you to MINIMIZE or MAXIMIZE.
     *      Here: minimize eating speed.
     *
     * 2. Ask whether you can test a candidate answer efficiently.
     *      Here: for a proposed speed k, calculate required hours and compare
     *      them with h. This check is O(n).
     *
     * 3. Ask what happens when the candidate answer gets larger.
     *      Here: increasing speed cannot increase the required hours.
     *
     * 4. Check whether feasibility changes only once.
     *      Here: speeds are infeasible first, then feasible forever:
     *
     *          F F F F T T T T T
     *
     * 5. Find the boundary where the predicate changes.
     *      Here: find the FIRST speed for which canEatAll(...) is true.
     *
     * 6. Establish tight, valid bounds.
     *      Here: low = 1, high = max(piles).
     *
     * 7. Select the binary-search template based on the boundary you need.
     *      Here: first true, using low <= high and a result variable.
     *
     * Common clues in problem statements:
     *   - minimum capacity / speed / rate that completes a task;
     *   - maximum allowed value that still satisfies a constraint;
     *   - minimum time, capacity, bandwidth, or processing rate;
     *   - a candidate value can be checked with a yes/no function;
     *   - once a candidate works, all larger (or all smaller) candidates work.
     *
     * Important: "minimize" or "maximize" alone does NOT prove binary search is
     * applicable. You need both an efficient feasibility check and monotonicity.
     *
     * Typical related problems include:
     *   - Koko Eating Bananas: minimum speed;
     *   - Capacity To Ship Packages Within D Days: minimum capacity;
     *   - Minimum Number of Days to Make m Bouquets: minimum day;
     *   - Split Array Largest Sum: minimize the maximum subarray sum;
     *   - Magnetic Force Between Two Balls: maximize the minimum distance
     *     (the true/false direction is reversed, but the predicate is monotonic).
     */


    /**
     * Demonstrates both approaches and prints a small walkthrough.
     */
    public static void main(String[] args) {
        int[] piles = {3, 6, 7, 11};
        int h = 8;

        int bruteForceAnswer = minEatingSpeedBruteForce(piles, h);
        int binarySearchAnswer = minEatingSpeedBinarySearch(piles, h);

        System.out.println("Brute force answer : " + bruteForceAnswer);
        System.out.println("Binary search answer: " + binarySearchAnswer);

        // A small feasibility table helps visualize the monotonic answer space.
        // For these piles:
        //
        // speed = 3:
        //   ceil(3/3) + ceil(6/3) + ceil(7/3) + ceil(11/3)
        //   = 1 + 2 + 3 + 4 = 10 hours -> NOT feasible (10 > 8)
        //
        // speed = 4:
        //   ceil(3/4) + ceil(6/4) + ceil(7/4) + ceil(11/4)
        //   = 1 + 2 + 2 + 3 = 8 hours -> feasible
        //
        // Thus speed 4 works. Since speed 3 does not work and feasibility is
        // monotonic, 4 is the first feasible speed and is the minimum answer.
        System.out.println("\nFeasibility by speed:");
        for (int speed = 1; speed <= getMax(piles); speed++) {
            System.out.printf("speed %2d -> %s%n",
                    speed,
                    canEatAll(piles, speed, h) ? "FEASIBLE" : "NOT FEASIBLE");
        }
    }
}






















































class KokoEatingBananas {

    /*
     * Time Complexity: O(N * log(max(a[]))), where max(a[]) is the maximum element
     * in the array and N = size of the array.
     * Reason: We are applying Binary search for the range [1, max(a[])], and for
     * every value of ‘mid’, we are traversing the entire array inside the function
     * named calculateTotalHours().
     * 
     * Space Complexity: O(1) as we are not using any extra space to solve this
     * problem.
     */
    public int minimumRateToEatBananas(int[] nums, int h) {
        int low = 1, high = this.findMax(nums);
        int ans = high;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int totalHours = this.calculateTotalHours(nums, mid);
            if (totalHours <= h) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    public int minimumRateToEatBananas2(int[] v, int h) {
        int low = 1, high = findMax(v);

        // apply binary search:
        while (low <= high) {
            int mid = (low + high) / 2;
            int totalH = this.calculateTotalHours(v, mid);
            if (totalH <= h) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }

    private int calculateTotalHours(int[] nums, int hourly) {
        int totalHours = 0;
        for (int num : nums) {
            totalHours += (Math.ceil((double) num / (double) hourly));
        }
        return totalHours;
    }

    public int findMax(int[] nums) {
        int maxi = Integer.MIN_VALUE;
        int n = nums.length;
        // find the maximum:
        for (int i = 0; i < n; i++) {
            maxi = Math.max(maxi, nums[i]);
        }
        // return Arrays.stream(nums).max().getAsInt();
        return maxi;
    }

}

class MonkeyBananas {

    public static int minEatingSpeed(int[] piles, int h) {
        int low = 1;
        int high = getMax(piles);
        int result = high;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (canEatAll(piles, mid, h)) {
                result = mid;
                high = mid - 1; // try to minimize k
            } else {
                low = mid + 1; // increase k
            }
        }

        return result;
    }

    // Helper to find max pile size
    private static int getMax(int[] piles) {
        int max = Integer.MIN_VALUE;
        for (int pile : piles) {
            max = Math.max(max, pile);
        }
        return max;
    }

    // Helper to check if monkey can eat all with speed k
    private static boolean canEatAll(int[] piles, int k, int h) {
        int totalTime = 0;
        for (int pile : piles) {
            totalTime += Math.ceil((double) pile / k);
        }
        return totalTime <= h;
    }

    public static void main(String[] args) {
        int[] piles = { 3, 6, 7, 11 };
        int h = 8;
        System.out.println(minEatingSpeed(piles, h)); // Output: 4
    }

}

/*
 * Algorithm:
 * First, we will find the maximum element in the given array i.e. max(a[]).
 * Place the 2 pointers i.e. low and high: Initially, we will place the
 * pointers. The pointer low will point to 1 and the high will point to
 * max(a[]).
 * 
 * Calculate the ‘mid’: Now, inside the loop, we will calculate the value of
 * ‘mid’ using the following formula:
 * mid = (low+high) // 2 ( ‘//’ refers to integer division)
 * 
 * Eliminate the halves based on the time required if Koko eats ‘mid’
 * bananas/hr:
 * We will first calculate the total time(required to consume all the bananas in
 * the array) i.e. totalH using the function calculateTotalHours(a[], mid):
 * 
 * If totalH <= h: On satisfying this condition, we can conclude that the number
 * ‘mid’ is one of our possible answers. But we want the minimum number. So, we
 * will eliminate the right half and consider the left half(i.e. high = mid-1).
 * 
 * Otherwise, the value mid is smaller than the number we want(as the totalH >
 * h). This means the numbers greater than ‘mid’ should be considered and the
 * right half of ‘mid’ consists of such numbers. So, we will eliminate the left
 * half and consider the right half(i.e. low = mid+1).
 * 
 * Finally, outside the loop, we will return the value of low as the pointer
 * will be pointing to the answer.
 * The steps from 2-4 will be inside a loop and the loop will continue until low
 * crosses high.
 */

// | Metric | Value |
// | ---------------- | ------------------- |
// | Time Complexity | O(n \* log(max(a))) |
// | Space Complexity | O(1) |
