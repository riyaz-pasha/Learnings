/*
 * Given an integer array arr and a target value target, return the integer
 * value such that when we change all the integers larger than value in the
 * given array to be equal to value, the sum of the array gets as close as
 * possible (in absolute difference) to target.
 * 
 * In case of a tie, return the minimum such integer.
 * 
 * Notice that the answer is not neccesarilly a number from arr.
 * 
 * 
 * 
 * Example 1:
 * 
 * Input: arr = [4,9,3], target = 10
 * Output: 3
 * Explanation: When using 3 arr converts to [3, 3, 3] which sums 9 and that's
 * the optimal answer.
 * Example 2:
 * 
 * Input: arr = [2,3,5], target = 10
 * Output: 5
 * Example 3:
 * 
 * Input: arr = [60864,25176,27249,21296,20204], target = 56803
 * Output: 11361
 */

import java.util.Arrays;

class ArrayValueClosestToTarget {

    public int findBestValue(int[] arr, int target) {
        int low = 0, high = Arrays.stream(arr).max().getAsInt();
        int bestVal = 0;
        int minDiff = Integer.MAX_VALUE;

        while (low <= high) {
            int mid = (low + high) / 2;
            int sum = computeSum(arr, mid);
            int diff = Math.abs(sum - target);

            if (diff < minDiff || (diff == minDiff && mid < bestVal)) {
                minDiff = diff;
                bestVal = mid;
            }

            if (sum < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return bestVal;
    }

    private int computeSum(int[] arr, int value) {
        int sum = 0;
        for (int num : arr) {
            sum += Math.min(num, value);
        }
        return sum;
    }

    // Test it
    public static void main(String[] args) {
        ArrayValueClosestToTarget solver = new ArrayValueClosestToTarget();

        System.out.println(solver.findBestValue(new int[] { 4, 9, 3 }, 10)); // Output: 3
        System.out.println(solver.findBestValue(new int[] { 2, 3, 5 }, 10)); // Output: 5
        System.out.println(solver.findBestValue(new int[] { 60864, 25176, 27249, 21296, 20204 }, 56803)); // Output:
                                                                                                          // 11361
    }

}



















































import java.util.Arrays;
import java.util.Random;

/**
 * ============================================================================
 * LEETCODE 1300: SUM OF MUTATED ARRAY CLOSEST TO TARGET
 * ============================================================================
 *
 * PROBLEM STATEMENT
 * -----------------
 * Given an integer array arr and an integer target, choose an integer value.
 * Replace every arr[i] that is greater than value with value. In other words,
 * the mutated value of an element is:
 *
 *                  min(arr[i], value)
 *
 * Return the integer value whose mutated-array sum is closest to target.
 * If two values produce the same absolute difference from target, return the
 * SMALLER value.
 *
 * The answer does not have to be an element of arr.
 *
 * Example:
 *   arr    = [4, 9, 3]
 *   target = 10
 *
 *   value = 3 -> mutated array = [3, 3, 3] -> sum = 9  -> difference = 1
 *   value = 4 -> mutated array = [4, 4, 3] -> sum = 11 -> difference = 1
 *
 * Both values are equally close to target. The tie rule asks us to return the
 * smaller value, so the answer is 3.
 *
 * ASSUMPTIONS (matching the problem constraints)
 * ----------------------------------------------
 * - arr is non-null and non-empty.
 * - All arr[i] values are non-negative.
 * - target is non-negative.
 * - The selected value is a non-negative integer.
 *
 * This file contains:
 *   1. Brute-force linear search over every possible value.
 *   2. Optimal binary search for the first value whose mutated sum >= target.
 *   3. A detailed explanation of monotonicity and why only two candidates
 *      around the crossing point need to be compared.
 *   4. Dry run, complexity analysis, edge cases, and randomized validation.
 */
class ArrayValueClosestToTarget {

    // ========================================================================
    // APPROACH 1: BRUTE FORCE — TRY EVERY POSSIBLE MUTATION VALUE
    // ========================================================================
    /**
     * IDEA
     * ----
     * The chosen value does not need to exist in arr. However, we never need
     * to try a value larger than max(arr):
     *
     * - If value >= max(arr), no element changes.
     * - Every such value produces the same original-array sum.
     * - max(arr) is the smallest value in that group, so larger values can
     *   never be preferable (especially because ties choose the smaller one).
     *
     * Therefore, every useful answer is in the integer range [0, max(arr)].
     *
     * Brute-force plan:
     *   1. Try candidate values 0, 1, 2, ..., max(arr).
     *   2. Compute sum(min(arr[i], candidateValue)).
     *   3. Calculate abs(mutatedSum - target).
     *   4. Keep the candidate with the smallest difference.
     *   5. When differences tie, keep the smaller candidate value.
     *
     * Why is the first/each candidate not automatically the answer?
     * ----------------------------------------------------------------
     * Unlike the earlier "minimize a feasible capacity" problems, this is not
     * simply a first-true feasibility problem. We are minimizing an ABSOLUTE
     * DIFFERENCE. A candidate can produce a sum below target or above target.
     * We must compare the distances on both sides.
     *
     * TIME COMPLEXITY:
     *   Let n = arr.length and M = max(arr).
     *   There are M + 1 candidate values. Computing one mutated sum costs O(n).
     *   Total: O(n * M).
     *
     * SPACE COMPLEXITY:
     *   O(1) auxiliary space. We only use counters and running sums.
     *
     * This approach is easy to understand and is useful as a correctness
     * reference for testing, but it can be too slow when M is large.
     */
    public static int findBestValueBruteForce(int[] arr, int target) {
        validateInput(arr, target);

        int maxValue = findMaximum(arr);

        int bestValue = 0;
        long smallestDifference = Long.MAX_VALUE;

        // Use long for the loop variable so candidateValue++ cannot overflow
        // if maxValue happens to be Integer.MAX_VALUE.
        for (long candidate = 0; candidate <= maxValue; candidate++) {
            int candidateValue = (int) candidate;

            // Mutate each element conceptually with min(arr[i], candidateValue)
            // and calculate the total sum. We do not need to build a new array.
            long mutatedSum = computeMutatedSum(arr, candidateValue);

            // Difference must be long because the running sum is long.
            long difference = Math.abs(mutatedSum - (long) target);

            // Primary objective: minimize absolute difference.
            // Tie-breaker: choose the smaller candidate value.
            if (difference < smallestDifference
                    || (difference == smallestDifference && candidateValue < bestValue)) {
                smallestDifference = difference;
                bestValue = candidateValue;
            }
        }

        return bestValue;
    }


    // ========================================================================
    // APPROACH 2: BINARY SEARCH ON THE ANSWER — OPTIMAL
    // ========================================================================
    /**
     * CORE OBSERVATION: THE MUTATED SUM IS MONOTONIC
     * ------------------------------------------------
     * Define:
     *
     *   sum(value) = sum over i of min(arr[i], value)
     *
     * Consider increasing value from x to x + 1.
     * For every element:
     *
     *   min(arr[i], x + 1) >= min(arr[i], x)
     *
     * Therefore:
     *
     *   sum(x + 1) >= sum(x)
     *
     * The mutated sum can only INCREASE or stay the same as value increases.
     * It can never decrease.
     *
     * Example: arr = [4, 9, 3]
     *
     *   value       mutated array       sum
     *     0            [0,0,0]             0
     *     1            [1,1,1]             3
     *     2            [2,2,2]             6
     *     3            [3,3,3]             9
     *     4            [4,4,3]            11
     *     5            [4,5,3]            12
     *     6            [4,6,3]            13
     *     7            [4,7,3]            14
     *     8            [4,8,3]            15
     *     9            [4,9,3]            16
     *
     * The sum moves monotonically upward.
     *
     * WHAT ARE WE BINARY-SEARCHING FOR?
     * ---------------------------------
     * Search for the SMALLEST value such that:
     *
     *   sum(value) >= target
     *
     * This is a FIRST TRUE / LOWER-BOUND search with the pattern:
     *
     *   sum(value) < target:  FALSE FALSE FALSE FALSE
     *   sum(value) >= target: TRUE  TRUE  TRUE  TRUE
     *
     * Why does finding this crossing help with an absolute-difference goal?
     * ---------------------------------------------------------------------
     * Let crossing be the first value where sum(value) >= target.
     *
     * There are two relevant candidates:
     *
     *   A. crossing:
     *      It is the smallest value on the at-or-above-target side. Any larger
     *      value has a sum that is at least as large, so it cannot be closer
     *      to target than crossing.
     *
     *   B. crossing - 1:
     *      It is the largest value on the below-target side. Any smaller
     *      value has a sum no greater than this candidate, so it cannot be
     *      closer to target than crossing - 1.
     *
     * Hence, the global answer must be one of these two neighboring values.
     * Compare their absolute differences and choose the smaller value on a tie.
     *
     * IMPORTANT EDGE CASE — target >= original sum:
     * ---------------------------------------------
     * max(arr) produces the original array unchanged, hence the largest
     * possible mutated sum. If target >= original sum, no candidate can get
     * closer by choosing a smaller value. Therefore max(arr) is the answer.
     * This also handles target == original sum exactly.
     *
     * SEARCH SPACE:
     *   low  = 0          (smallest allowed mutation value)
     *   high = max(arr)   (at this value, no element changes)
     *
     * BINARY SEARCH TEMPLATE WITH AN EXPLICIT RESULT VARIABLE:
     *   int firstAtOrAboveTarget = high; // high is known to be feasible
     *
     *   while (low <= high) {
     *       mid = low + (high - low) / 2;
     *
     *       if (sum(mid) >= target) {
     *           firstAtOrAboveTarget = mid; // save this valid candidate
     *           high = mid - 1;             // search for an earlier TRUE
     *       } else {
     *           low = mid + 1;              // mid is below target
     *       }
     *   }
     *
     * Here we use the inclusive [low, high] template and explicitly save
     * every feasible midpoint. This differs from the low < high lower-bound
     * template: because we track the best TRUE candidate in a separate
     * variable, we can safely discard mid with high = mid - 1 after saving it.
     * We deliberately do NOT assume that the final low pointer is the answer.
     *
     * TIME COMPLEXITY:
     *   Finding max(arr) and originalSum costs O(n).
     *   Binary search performs O(log(M + 1)) iterations, where M = max(arr).
     *   Each iteration computes the mutated sum in O(n).
     *   Total: O(n log(M + 1)).
     *
     * SPACE COMPLEXITY:
     *   O(1) auxiliary space.
     */
    public static int findBestValue(int[] arr, int target) {
        validateInput(arr, target);

        int maxValue = 0;
        long originalSum = 0L;

        // One pass computes both the upper bound and the original sum.
        for (int num : arr) {
            maxValue = Math.max(maxValue, num);
            originalSum += num;
        }

        // At maxValue, the mutated array is exactly the original array.
        // No smaller cap can produce a larger sum, so this is optimal when
        // target is equal to or greater than originalSum.
        if ((long) target >= originalSum) {
            return maxValue;
        }

        // Search for the first value whose mutated sum is >= target.
        int low = 0;
        int high = maxValue;

        // EXPLICIT RESULT TRACKING:
        // We already know maxValue is feasible:
        // sum(maxValue) == originalSum > target (the target >= originalSum
        // case was returned above). Therefore, initialize the best known
        // TRUE candidate to maxValue.
        int firstAtOrAboveTarget = maxValue;

        while (low <= high) {
            // Overflow-safe midpoint calculation.
            int mid = low + (high - low) / 2;

            long mutatedSum = computeMutatedSum(arr, mid);

            if (mutatedSum >= target) {
                // mid is a TRUE / feasible candidate: its sum has reached
                // the target. Save it explicitly before discarding it from
                // the remaining search interval.
                firstAtOrAboveTarget = mid;

                // We want the FIRST true value, so search smaller values.
                // mid itself has already been saved in firstAtOrAboveTarget.
                high = mid - 1;
            } else {
                // mid is FALSE: its sum is still below target.
                // Since the sum is non-decreasing, every value <= mid is
                // also below target. Search the right half.
                low = mid + 1;
            }
        }

        // IMPORTANT:
        // We do not use low as the crossing answer. The first TRUE candidate
        // was explicitly maintained in firstAtOrAboveTarget throughout search.
        //
        // The only possible best value below the target is its immediate
        // predecessor. Clamp at zero because the answer cannot be negative.
        int bestBelowTarget = Math.max(0, firstAtOrAboveTarget - 1);

        long sumBelow = computeMutatedSum(arr, bestBelowTarget);
        long sumAtOrAbove = computeMutatedSum(arr, firstAtOrAboveTarget);

        long differenceBelow = Math.abs(sumBelow - (long) target);
        long differenceAtOrAbove = Math.abs(sumAtOrAbove - (long) target);

        // Explicit result variable makes the tie-breaking rule visible.
        int result;

        if (differenceBelow <= differenceAtOrAbove) {
            // <= is intentional: when differences tie, choose the smaller cap.
            result = bestBelowTarget;
        } else {
            result = firstAtOrAboveTarget;
        }

        return result;
    }


    // ========================================================================
    // SHARED HELPER: MUTATED SUM
    // ========================================================================
    /**
     * Computes:
     *
     *   sum(min(arr[i], value))
     *
     * We do not actually modify arr. For each element, we simply add the
     * smaller of the original element and the candidate cap.
     *
     * Why return long?
     * The sum of many integer elements can exceed Integer.MAX_VALUE even though
     * each individual arr[i] and target fit in an int. Using long prevents
     * overflow and keeps the absolute-difference calculation safe.
     *
     * Time:  O(n)
     * Space: O(1)
     */
    private static long computeMutatedSum(int[] arr, int value) {
        long sum = 0L;

        for (int num : arr) {
            sum += Math.min(num, value);
        }

        return sum;
    }


    // ========================================================================
    // DRY RUN — EXAMPLE 1
    // ========================================================================
    /*
     * Input:
     *   arr = [4, 9, 3]
     *   target = 10
     *
     * Initial search range:
     *   low = 0
     *   high = 9
     *
     * We search for the first value whose mutated sum >= 10.
     *
     * Iteration 1:
     *   mid = 0 + (9 - 0) / 2 = 4
     *   sum(4) = min(4,4) + min(9,4) + min(3,4)
     *          = 4 + 4 + 3 = 11
     *   11 >= 10, so the crossing is at 4 or somewhere to its left.
     *   high = 4
     *
     * Iteration 2:
     *   low = 0, high = 4
     *   mid = 2
     *   sum(2) = 2 + 2 + 2 = 6
     *   6 < 10, so the crossing must be to the right.
     *   low = 3
     *
     * Iteration 3:
     *   low = 3, high = 4
     *   mid = 3
     *   sum(3) = 3 + 3 + 3 = 9
     *   9 < 10, so low = 4
     *
     * Iteration 3:
     *   low = 3, high = 4
     *   mid = 3
     *   sum(3) = 3 + 3 + 3 = 9
     *   9 < 10, so low = 4
     *
     * Search ends after the next loop-condition check:
     *   low = 4, high = 3
     *   firstAtOrAboveTarget = 4 (explicitly saved when mid = 4 was feasible)
     *
     * Notice: we use firstAtOrAboveTarget, not the final low pointer, to obtain
     * the crossing value. The result variable remains correct independently
     * of how the search interval closes.
     *
     * Compare the two neighboring candidates:
     *
     *   candidate 3 -> mutated sum = 9  -> difference = |9 - 10|  = 1
     *   candidate 4 -> mutated sum = 11 -> difference = |11 - 10| = 1
     *
     * Differences tie. The problem asks for the smaller value.
     * Therefore result = 3.
     */


    // ========================================================================
    // INPUT VALIDATION
    // ========================================================================
    private static void validateInput(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("arr must be non-null and non-empty");
        }

        if (target < 0) {
            throw new IllegalArgumentException("target must be non-negative");
        }

        for (int num : arr) {
            if (num < 0) {
                throw new IllegalArgumentException("arr values must be non-negative");
            }
        }
    }

    private static int findMaximum(int[] arr) {
        int maxValue = 0;
        for (int num : arr) {
            maxValue = Math.max(maxValue, num);
        }
        return maxValue;
    }


    // ========================================================================
    // TESTING — EXAMPLES, EDGE CASES, AND RANDOMIZED CROSS-CHECKS
    // ========================================================================
    private record TestCase(int[] arr, int target, int expected) {
    }

    public static void main(String[] args) {
        TestCase[] testCases = {
            new TestCase(new int[] {4, 9, 3}, 10, 3),
            new TestCase(new int[] {2, 3, 5}, 10, 5),
            new TestCase(new int[] {60864, 25176, 27249, 21296, 20204}, 56803, 11361),
            new TestCase(new int[] {1, 2, 3}, 0, 0),
            new TestCase(new int[] {1, 2, 3}, 6, 3),
            new TestCase(new int[] {1, 2, 3}, 10, 3),
            new TestCase(new int[] {5}, 3, 3),
            new TestCase(new int[] {5, 5, 5}, 8, 3)
        };

        System.out.println("--- Deterministic Test Cases ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase testCase = testCases[i];

            int binaryResult = findBestValue(testCase.arr(), testCase.target());
            int bruteForceResult = findBestValueBruteForce(testCase.arr(), testCase.target());

            boolean passed = binaryResult == testCase.expected()
                    && bruteForceResult == testCase.expected();

            System.out.printf(
                "Test %d | arr=%-45s target=%-8d expected=%-8d binary=%-8d brute=%-8d passed=%b%n",
                i + 1,
                Arrays.toString(testCase.arr()),
                testCase.target(),
                testCase.expected(),
                binaryResult,
                bruteForceResult,
                passed
            );

            if (!passed) {
                throw new AssertionError("Deterministic test failed at test " + (i + 1));
            }
        }

        // Randomized validation: compare the optimized binary-search solution
        // against the straightforward brute-force implementation.
        // Small values keep brute force inexpensive.
        Random random = new Random(42);
        int randomTrials = 2_000;

        for (int trial = 0; trial < randomTrials; trial++) {
            int n = 1 + random.nextInt(15);
            int[] arr = new int[n];

            int maxPossibleValue = 1 + random.nextInt(50);
            long total = 0L;

            for (int i = 0; i < n; i++) {
                arr[i] = random.nextInt(maxPossibleValue + 1);
                total += arr[i];
            }

            // Random targets both below and above the original array sum.
            int target = random.nextInt((int) Math.min(1_000L, total + 100L) + 1);

            int binaryResult = findBestValue(arr, target);
            int bruteForceResult = findBestValueBruteForce(arr, target);

            if (binaryResult != bruteForceResult) {
                throw new AssertionError(
                    "Randomized mismatch: arr=" + Arrays.toString(arr)
                    + ", target=" + target
                    + ", binary=" + binaryResult
                    + ", bruteForce=" + bruteForceResult
                );
            }
        }

        System.out.println("All " + randomTrials + " randomized cross-checks passed.");
    }
}

