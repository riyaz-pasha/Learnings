import java.util.Arrays;

/*
 * Problem Statement: Given an integer array ‘A’ of size ‘N’ and an integer ‘K'.
 * Split the array ‘A’ into ‘K’ non-empty subarrays such that the largest sum of
 * any subarray is minimized. Your task is to return the minimized largest sum
 * of the split.
 * A subarray is a contiguous part of the array.
 * 
 * Examples
 * Example 1:
 * Input Format: N = 5, a[] = {1,2,3,4,5}, k = 3
 * Result: 6
 * Explanation: There are many ways to split the array a[] into k consecutive
 * subarrays. The best way to do this is to split the array a[] into [1, 2, 3],
 * [4], and [5], where the largest sum among the three subarrays is only 6.
 * 
 * Example 2:
 * Input Format: N = 3, a[] = {3,5,1}, k = 3
 * Result: 5
 * Explanation: There is only one way to split the array a[] into 3 subarrays,
 * i.e., [3], [5], and [1]. The largest sum among these subarrays is 5.
 */

class SplitArrayLargestSum {

    /**
     * Problem (LC 410):
     * Split the array into exactly k non-empty contiguous subarrays
     * such that the largest subarray sum is minimized.
     *
     * Return that minimized largest subarray sum.
     *
     * Example:
     * nums = [7,2,5,10,8], k = 2
     *
     * Possible split:
     *   [7,2,5] and [10,8]
     *   sums = 14 and 18
     *   largest = 18
     *
     * Answer = 18
     *
     * ---------------------------------------------------------
     * Why Binary Search on Answer?
     *
     * We are minimizing the "largest subarray sum".
     *
     * If we choose a value X as the maximum allowed subarray sum,
     * we can check:
     *
     *   "Can we split the array into <= k subarrays such that each
     *    subarray sum is <= X?"
     *
     * Monotonic property:
     *   - If X works, then any larger X will also work.
     *   - If X does not work, any smaller X will also fail.
     *
     * So feasibility is monotonic:
     *   false false false true true true ...
     *
     * Hence binary search on X.
     *
     * ---------------------------------------------------------
     * Search Space:
     * low  = max(nums)   (because no subarray can have sum < max element)
     * high = sum(nums)   (one subarray containing everything)
     *
     * ---------------------------------------------------------
     * Time Complexity:
     *   O(n log(sum(nums)))
     *
     * Space Complexity:
     *   O(1)
     */
    public int largestSubarraySumMinimized(int[] nums, int k) {

        // If k > n, impossible because each subarray must be non-empty
        if (k > nums.length) {
            return -1;
        }

        int low = Arrays.stream(nums).max().getAsInt();  // minimum possible answer
        int high = Arrays.stream(nums).sum();            // maximum possible answer

        // Binary search for the FIRST feasible maximum subarray sum
        while (low <= high) {

            int mid = low + (high - low) / 2;

            // If max allowed sum is mid, how many subarrays do we need?
            int subarraysNeeded = getSubArraysNeededCount(nums, mid);

            // If we need MORE than k subarrays, it means mid is too small.
            // We must increase max allowed sum.
            if (subarraysNeeded > k) {
                low = mid + 1;
            }
            // If we can split into <= k subarrays, mid is feasible.
            // Try smaller value to minimize answer.
            else {
                high = mid - 1;
            }
        }

        // low will be the minimum feasible maximum subarray sum
        return low;
    }

    /**
     * Given a limit maxSum, compute how many subarrays are required
     * if we split greedily.
     *
     * Greedy logic:
     * - Keep adding elements to current subarray until adding next element
     *   would exceed maxSum.
     * - Then start a new subarray.
     *
     * This greedy approach creates the MINIMUM number of subarrays
     * possible for that maxSum.
     *
     * Example:
     * nums = [7,2,5,10,8], maxSum = 18
     *
     * subarray1: 7+2+5 = 14
     * next add 10 -> would become 24 (exceeds 18) => new subarray
     * subarray2: 10+8 = 18
     *
     * subarraysNeeded = 2
     *
     * Time Complexity: O(n)
     */
    private int getSubArraysNeededCount(int[] nums, int maxSum) {

        int count = 1;        // start with first subarray
        long currentSum = 0;  // sum of current subarray

        for (int num : nums) {

            // if we can include num in current subarray
            if (currentSum + num <= maxSum) {
                currentSum += num;
            }
            // else we need a new subarray starting at num
            else {
                count++;
                currentSum = num;
            }
        }

        return count;
    }
}












































import java.util.Arrays;
import java.util.Random;

/**
 * LeetCode 410 - Split Array Largest Sum
 *
 * PROBLEM
 * -------
 * Given an array of non-negative integers, split it into exactly k non-empty,
 * contiguous subarrays. Minimize the largest sum among those k subarrays.
 * Return that minimum possible largest subarray sum.
 *
 * Example:
 *   nums = [7, 2, 5, 10, 8], k = 2
 *   One optimal split is [7, 2, 5] | [10, 8].
 *   The subarray sums are 14 and 18, so the largest sum is 18.
 *   No valid split can make the largest sum smaller than 18.
 *
 * IMPORTANT ASSUMPTION
 * --------------------
 * The standard problem constraints have nums[i] >= 0 (LeetCode 410 uses
 * positive integers). The greedy feasibility check and its proof below rely
 * on non-negative values. With negative values, adding another element could
 * reduce a running sum, so the greedy method would no longer be valid.
 *
 * This file contains:
 *   1. Brute force / linear search over possible answers.
 *   2. Binary search on the answer with an EXPLICIT result variable.
 *   3. The shared greedy feasibility check.
 *   4. Detailed reasoning, monotonicity, dry run, and complexity analysis.
 *   5. A small test harness that cross-checks brute force and binary search.
 */
public class SplitArrayLargestSum {

    // ========================================================================
    // APPROACH 1: BRUTE FORCE - LINEAR SEARCH OVER THE ANSWER SPACE
    // ========================================================================

    /**
     * Brute-force solution.
     *
     * IDEA
     * ----
     * We know the answer must be between:
     *
     *   low  = max(nums)
     *   high = sum(nums)
     *
     * Try every possible maximum allowed subarray sum in increasing order.
     * For each candidate limit, greedily calculate the minimum number of
     * subarrays required. The first candidate requiring at most k subarrays
     * is the smallest feasible answer.
     *
     * WHY DOES THE FIRST FEASIBLE CANDIDATE GIVE THE ANSWER?
     * ------------------------------------------------------
     * We examine limits in ascending order. Therefore, when a limit succeeds,
     * every smaller possible limit has already failed. The successful limit
     * must be the minimum feasible maximum subarray sum.
     *
     * TIME COMPLEXITY
     * ---------------
     * Let:
     *   n = nums.length
     *   S = sum(nums)
     *   M = max(nums)
     *
     * There are at most (S - M + 1) candidate limits. Each feasibility check
     * scans the array once, taking O(n).
     *
     *   O(n * (S - M + 1)) = O(n * S) in the usual simplified notation.
     *
     * This is too slow when S is large. It is useful for understanding the
     * problem and as a correctness oracle for small randomized tests.
     *
     * SPACE COMPLEXITY
     * ----------------
     * O(1) auxiliary space. We use only a fixed number of variables and do
     * not create additional arrays or collections.
     *
     * INPUT CONTRACT
     * --------------
     * Returns -1 when k is outside [1, nums.length]. Throws an exception for
     * a null/empty array or a negative element.
     */
    public static int splitArrayBruteForce(int[] nums, int k) {
        validateInput(nums);

        int n = nums.length;
        if (k < 1 || k > n) {
            return -1;
        }

        long low = 0L;   // Will become max(nums).
        long high = 0L;  // Will become sum(nums).

        for (int value : nums) {
            low = Math.max(low, value);
            high += value;
        }

        // Try every candidate maximum sum from smallest to largest.
        for (long candidateLimit = low; candidateLimit <= high; candidateLimit++) {

            // If the minimum number of groups needed is <= k, this limit is
            // feasible. Since we scan upward, it is the smallest feasible one.
            if (canSplitIntoAtMostKSubarrays(nums, k, candidateLimit)) {
                return Math.toIntExact(candidateLimit);
            }
        }

        // For non-negative values and 1 <= k <= n, sum(nums) is always feasible:
        // put every element into one subarray, then split further if necessary.
        // This return is defensive; normal valid inputs always return earlier.
        return -1;
    }


    // ========================================================================
    // APPROACH 2: BINARY SEARCH ON THE ANSWER (OPTIMAL)
    // ========================================================================

    /**
     * Optimal solution: binary search for the minimum feasible largest sum.
     *
     * IMPORTANT: This version deliberately uses an explicit `result` variable,
     * as requested. It follows the classic FIRST TRUE pattern with
     * `while (low <= high)`.
     *
     * WHY BINARY SEARCH ON THE ANSWER?
     * --------------------------------
     * We are not searching for an element in nums. We are searching for a
     * numeric answer: the maximum sum that any one subarray is allowed to have.
     *
     * For a candidate limit X, ask:
     *
     *   "Can I split the array into exactly k non-empty contiguous subarrays,
     *    with every subarray sum <= X?"
     *
     * We implement the check by calculating the MINIMUM number of subarrays
     * required under limit X. If that minimum is <= k, then X is feasible.
     * The explanation of why this also satisfies EXACTLY k is below.
     *
     * SEARCH SPACE: WHY THESE BOUNDS?
     * -------------------------------
     * low = max(nums)
     *   Every element belongs to some subarray. Therefore, the subarray
     *   containing the largest individual element must have sum at least that
     *   element. A maximum limit smaller than max(nums) is impossible.
     *
     * high = sum(nums)
     *   This limit allows all elements to fit into one subarray. Since
     *   1 <= k <= n and all values are non-negative, we can split that one
     *   subarray into k non-empty pieces without increasing any piece's sum.
     *   Therefore, sum(nums) is always a feasible upper bound.
     *
     * WHY AN EXPLICIT `result`?
     * -------------------------
     * Whenever mid is feasible, record it as a valid answer. Then search left
     * for a smaller feasible value. At the end, result contains the smallest
     * feasible candidate found.
     *
     * TIME COMPLEXITY
     * ---------------
     * Finding max(nums) and sum(nums): O(n).
     * Binary search performs O(log(S - M + 1)) checks, where each check is O(n).
     *
     *   O(n + n * log(S - M + 1)) = O(n * log S)
     *
     * SPACE COMPLEXITY
     * ----------------
     * O(1) auxiliary space. The search uses a fixed number of scalar variables.
     */
    public static int splitArrayBinarySearch(int[] nums, int k) {
        validateInput(nums);

        int n = nums.length;
        if (k < 1 || k > n) {
            return -1;
        }

        long low = 0L;
        long high = 0L;

        // Build the answer-space boundaries in one pass.
        for (int value : nums) {
            low = Math.max(low, value); // Minimum possible answer.
            high += value;             // Maximum possible answer.
        }

        // `high` is guaranteed feasible for valid input, so it is a safe
        // initial answer. The long type protects the sum and midpoint math.
        long result = high;

        // FIRST TRUE binary search:
        // Feasibility has the shape false, false, ..., true, true, ...
        while (low <= high) {

            // Safer than (low + high) / 2 because low + high could overflow.
            long mid = low + (high - low) / 2;

            if (canSplitIntoAtMostKSubarrays(nums, k, mid)) {

                // mid works, so it is a candidate answer.
                result = mid;

                // We want the MINIMUM feasible limit. Try smaller values.
                // mid itself has already been saved, so it can be excluded.
                high = mid - 1;

            } else {

                // mid is too small: even the minimum number of subarrays
                // required exceeds k. Larger limits are needed.
                low = mid + 1;
            }
        }

        // The answer is guaranteed to fit in int under the original problem's
        // constraints. Math.toIntExact makes that assumption explicit rather
        // than silently truncating if this method is reused with larger data.
        return Math.toIntExact(result);
    }


    // ========================================================================
    // SHARED GREEDY FEASIBILITY CHECK
    // ========================================================================

    /**
     * Checks whether nums can be split into AT MOST k contiguous subarrays,
     * each having sum <= maxAllowedSum.
     *
     * GREEDY STRATEGY
     * ---------------
     * Process the array from left to right, preserving its order.
     * Keep adding the next element to the current subarray while doing so does
     * not exceed maxAllowedSum. When the next element would exceed the limit,
     * close the current subarray and start a new one with that next element.
     *
     * WHY IS THIS GREEDY STRATEGY OPTIMAL FOR A FIXED LIMIT?
     * ------------------------------------------------------
     * For a fixed maxAllowedSum and non-negative elements, taking the longest
     * possible prefix for the first subarray cannot hurt:
     *
     *   - The greedy first subarray ends as far right as possible while staying
     *     within the limit.
     *   - Any other valid first subarray can end no later than the greedy one.
     *   - Therefore, after the first cut, greedy has no more remaining elements
     *     than any alternative first cut.
     *   - Applying the same argument to the remaining suffix shows that greedy
     *     uses the minimum possible number of subarrays.
     *
     * This is why `subarraysNeeded <= k` is the correct feasibility condition.
     *
     * WHY DOES "AT MOST k" WORK WHEN THE PROBLEM SAYS "EXACTLY k"?
     * ------------------------------------------------------------
     * The problem requires exactly k non-empty subarrays. The greedy check
     * computes the minimum required count, call it g.
     *
     * If g <= k and k <= n, we can split existing subarrays into smaller
     * non-empty contiguous pieces until the count becomes exactly k:
     *   - Every split increases the number of subarrays by exactly one.
     *   - Since there are n elements, we can keep splitting while the count
     *     is below k; there will be a subarray containing at least two elements.
     *   - With non-negative elements, splitting a subarray cannot make either
     *     resulting piece's sum larger than the original subarray's sum.
     *     Thus, the maximum-sum limit remains satisfied.
     *
     * Conversely, if an exact-k split exists, the minimum number required
     * cannot be greater than k. Hence:
     *
     *   Exactly k subarrays are possible under limit X
     *       <=> minimum subarrays required under X <= k
     *
     * EARLY EXIT
     * -----------
     * As soon as subarraysNeeded > k, return false. Processing more elements
     * can only keep the count the same or increase it; it can never decrease.
     *
     * TIME COMPLEXITY: O(n), because we scan each element at most once.
     * SPACE COMPLEXITY: O(1), because we use only two counters/sums.
     */
    private static boolean canSplitIntoAtMostKSubarrays(
            int[] nums, int k, long maxAllowedSum) {

        int subarraysNeeded = 1; // At least one subarray is needed for non-empty nums.
        long currentSum = 0L;   // Sum of the subarray currently being built.

        for (int num : nums) {

            // If this element fits, greedily keep it in the current subarray.
            if (currentSum + num <= maxAllowedSum) {
                currentSum += num;
            } else {
                // It does not fit. Close the previous subarray and begin a new
                // one at this element. This preserves contiguous order.
                subarraysNeeded++;
                currentSum = num;

                // We already need too many subarrays. The candidate limit fails.
                if (subarraysNeeded > k) {
                    return false;
                }
            }
        }

        // If the minimum needed count is <= k, we can split some groups further
        // to obtain exactly k non-empty groups (because k <= nums.length).
        return true;
    }


    // ========================================================================
    // HOW TO IDENTIFY MONOTONICITY / BINARY SEARCH ON THE ANSWER
    // ========================================================================

    /*
     * THINKING PROCESS FOR AN INTERVIEW
     * ---------------------------------
     * 1. Identify what is being minimized:
     *      The largest sum among all subarrays.
     *
     * 2. Turn an optimization question into a decision question:
     *      Pick a candidate maximum sum X and ask whether a valid split exists.
     *
     * 3. Find a practical way to check the candidate:
     *      Greedily take the longest prefix that fits. This gives the minimum
     *      number of subarrays needed under X.
     *
     * 4. Check how feasibility changes when X changes:
     *      If X works, any larger limit also works because it never makes an
     *      existing subarray violate the limit. More formally, the minimum
     *      required number of subarrays cannot increase when the limit grows.
     *
     * 5. Recognize the monotonic pattern:
     *      X:          small ------------------------------> large
     *      feasible:   false false false true true true ...
     *
     * 6. Identify the boundary we need:
     *      We need the FIRST TRUE: the smallest maximum-sum limit that works.
     *
     * 7. Choose binary-search movements:
     *      If mid is feasible: save it and search left (high = mid - 1).
     *      If mid is infeasible: search right (low = mid + 1).
     *
     * MONOTONICITY PROOF
     * ------------------
     * Let need(X) be the minimum number of contiguous subarrays required when
     * no subarray may have sum greater than X.
     *
     * If X1 <= X2, every subarray that fits under X1 also fits under X2.
     * Increasing the allowed limit cannot force us to use more subarrays.
     * Therefore:
     *
     *      need(X2) <= need(X1)
     *
     * Feasible(X) is defined as need(X) <= k. Once this becomes true, it stays
     * true for every larger X. That is the monotonicity required by binary
     * search on the answer.
     *
     * RELATED PROBLEMS WITH THE SAME GENERAL PATTERN
     * ----------------------------------------------
     * - Capacity To Ship Packages Within D Days
     * - Allocate Minimum Number of Pages
     * - Koko Eating Bananas (the feasibility check is different)
     * - Minimum Days to Make Bouquets (the feasibility check is different)
     *
     * Split Array Largest Sum and Book Allocation share the same core structure:
     * minimize the largest sum while preserving contiguous order.
     */


    // ========================================================================
    // HELPER: INPUT VALIDATION
    // ========================================================================

    /**
     * Validates assumptions used by the greedy proof and binary search.
     * The original LeetCode problem guarantees a non-empty array of positive
     * integers. We allow zero as well, since the algorithm also works for
     * non-negative values.
     */
    private static void validateInput(int[] nums) {
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("nums must be non-null and non-empty");
        }

        for (int num : nums) {
            if (num < 0) {
                throw new IllegalArgumentException(
                        "This greedy solution requires non-negative array elements");
            }
        }
    }


    // ========================================================================
    // DETAILED DRY RUN
    // ========================================================================

    /*
     * Example:
     *   nums = [7, 2, 5, 10, 8]
     *   k = 2
     *
     * Search bounds:
     *   low  = max(nums) = 10
     *   high = sum(nums) = 32
     *   result = 32 (a guaranteed feasible upper bound)
     *
     * Iteration 1:
     *   low=10, high=32, mid=21
     *   Greedy grouping under limit 21:
     *      [7, 2, 5] = 14
     *      [10, 8]   = 18
     *   Need 2 subarrays. 2 <= k, so 21 is feasible.
     *   result=21, high=20.
     *
     * Iteration 2:
     *   low=10, high=20, mid=15
     *   Greedy grouping under limit 15:
     *      [7, 2, 5] = 14
     *      [10]      = 10
     *      [8]       = 8
     *   Need 3 subarrays. 3 > k, so 15 is infeasible.
     *   low=16.
     *
     * Iteration 3:
     *   low=16, high=20, mid=18
     *   Greedy grouping under limit 18:
     *      [7, 2, 5] = 14
     *      [10, 8]   = 18
     *   Need 2 subarrays. Feasible.
     *   result=18, high=17.
     *
     * Iteration 4:
     *   low=16, high=17, mid=16
     *   Greedy grouping under limit 16:
     *      [7, 2, 5] = 14
     *      [10]      = 10
     *      [8]       = 8
     *   Need 3 subarrays. Infeasible.
     *   low=17.
     *
     * Iteration 5:
     *   low=17, high=17, mid=17
     *   Greedy grouping under limit 17:
     *      [7, 2, 5] = 14
     *      [10]      = 10
     *      [8]       = 8
     *   Need 3 subarrays. Infeasible.
     *   low=18.
     *
     * Now low=18 > high=17, so the loop ends.
     * The explicit result variable is 18. Return 18.
     *
     * Notice the boundary:
     *   17 -> false
     *   18 -> true
     *   19 and above -> true
     *
     * Therefore 18 is the FIRST TRUE and the minimum feasible answer.
     */


    // ========================================================================
    // TEST HARNESS
    // ========================================================================

    /**
     * Java record representing one test case.
     * Records are available in Java 16 and later.
     */
    private record TestCase(int[] nums, int k, int expected) {
    }

    public static void main(String[] args) {
        TestCase[] testCases = {
                new TestCase(new int[]{7, 2, 5, 10, 8}, 2, 18),
                new TestCase(new int[]{1, 2, 3, 4, 5}, 3, 6),
                new TestCase(new int[]{3, 5, 1}, 3, 5),
                new TestCase(new int[]{1, 4, 4}, 3, 4),
                new TestCase(new int[]{2, 3, 1, 2, 4, 3}, 5, 4),
                new TestCase(new int[]{5, 5, 5, 5}, 1, 20),
                new TestCase(new int[]{5, 5, 5, 5}, 4, 5),
                new TestCase(new int[]{0, 0, 0, 0}, 2, 0)
        };

        System.out.println("--- Example and boundary tests ---");
        for (int i = 0; i < testCases.length; i++) {
            TestCase test = testCases[i];

            int bruteForce = splitArrayBruteForce(test.nums(), test.k());
            int binarySearch = splitArrayBinarySearch(test.nums(), test.k());

            boolean passed = bruteForce == test.expected()
                    && binarySearch == test.expected();

            System.out.printf(
                    "Test %d | nums=%-22s | k=%d | expected=%d | brute=%d | binary=%d | %s%n",
                    i + 1,
                    Arrays.toString(test.nums()),
                    test.k(),
                    test.expected(),
                    bruteForce,
                    binarySearch,
                    passed ? "PASSED" : "FAILED"
            );

            if (!passed) {
                throw new AssertionError("Test failed at index " + i);
            }
        }

        // Randomized cross-check:
        // Small arrays keep brute force fast. We compare the optimal binary
        // search answer against the slower brute-force answer for each trial.
        System.out.println("\n--- Randomized cross-check ---");
        Random random = new Random(42); // Fixed seed makes tests reproducible.
        int trials = 2_000;

        for (int trial = 0; trial < trials; trial++) {
            int n = 1 + random.nextInt(8);
            int[] nums = new int[n];

            for (int i = 0; i < n; i++) {
                nums[i] = random.nextInt(20); // Non-negative values: 0..19.
            }

            int k = 1 + random.nextInt(n);

            int bruteForce = splitArrayBruteForce(nums, k);
            int binarySearch = splitArrayBinarySearch(nums, k);

            if (bruteForce != binarySearch) {
                throw new AssertionError(String.format(
                        "Mismatch on trial %d: nums=%s, k=%d, brute=%d, binary=%d",
                        trial,
                        Arrays.toString(nums),
                        k,
                        bruteForce,
                        binarySearch
                ));
            }
        }

        System.out.println("All " + trials + " randomized cross-checks passed.");
    }
}

