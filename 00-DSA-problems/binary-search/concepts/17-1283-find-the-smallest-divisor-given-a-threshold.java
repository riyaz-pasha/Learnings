
import java.util.Arrays;

/*
 * Problem Statement: You are given an array of integers 'arr' and an integer
 * i.e. a threshold value 'limit'. Your task is to find the smallest positive
 * integer divisor, such that upon dividing all the elements of the given array
 * by it, the sum of the division's result is less than or equal to the given
 * threshold value.
 */

class FindTheSmallestDivisor {

    public int smallestDivisor(int[] nums, int limit) {
        int low = 1, high = Arrays.stream(nums).max().getAsInt();
        int result = high;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (this.sumOfDivisors(nums, mid) <= limit) {
                result = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return result;
    }

    private int sumOfDivisors(int[] nums, int div) {
        int sum = 0;
        for (int num : nums) {
            sum += Math.ceil((double) num / div);
        }
        return sum;
    }

    public int smallestDivisor2(int[] nums, int limit) {
        int low = 1, high = Arrays.stream(nums).max().getAsInt();

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (this.sumOfDivisors(nums, mid) <= limit) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return low;
    }

}











































import java.util.Arrays;
import java.util.Random;

/**
 * ============================================================================
 * LEETCODE 1283 - FIND THE SMALLEST DIVISOR GIVEN A THRESHOLD
 * ============================================================================
 *
 * PROBLEM STATEMENT
 * ----------------
 * Given an array of positive integers nums and an integer threshold, find the
 * smallest positive integer divisor d such that:
 *
 *     ceil(nums[0] / d) + ceil(nums[1] / d) + ... + ceil(nums[n - 1] / d)
 *         <= threshold
 *
 * Every division is rounded UP to the nearest integer.
 *
 * Example:
 *     nums      = [1, 2, 5, 9]
 *     threshold = 6
 *
 *     divisor = 5:
 *       ceil(1 / 5) + ceil(2 / 5) + ceil(5 / 5) + ceil(9 / 5)
 *       =    1     +    1     +    1     +    2
 *       = 5, which is <= 6.
 *
 *     The smallest valid divisor is 5.
 *
 * IMPORTANT CONSTRAINTS (LeetCode 1283)
 * ------------------------------------
 *     1 <= nums.length <= 50,000
 *     1 <= nums[i] <= 1,000,000
 *     nums.length <= threshold <= 1,000,000
 *
 * The constraint threshold >= nums.length guarantees that an answer exists.
 *
 * ============================================================================
 * THE TWO APPROACHES IN THIS FILE
 * ============================================================================
 *
 * 1. BRUTE FORCE: try divisors 1, 2, 3, ... until one is valid.
 *    Time:  O(n * max(nums))
 *    Space: O(1)
 *
 * 2. BINARY SEARCH ON ANSWER: find the first divisor that is valid.
 *    Time:  O(n * log(max(nums)))
 *    Space: O(1)
 *
 * The binary-search approach is the solution to use for the given constraints.
 *
 * NOTE ABOUT GREEDY:
 * ------------------
 * There is no greedy choice to make in this problem. For a chosen divisor,
 * every array element contributes one independent ceiling-division value.
 * We simply calculate and sum those values. The optimization is over the
 * divisor answer space, using its monotonic property.
 */
public class SmallestDivisor {

    public static void main(String[] args) {
        runExamples();
        runRandomizedVerification();
    }

    // ========================================================================
    // APPROACH 1: BRUTE FORCE / LINEAR SEARCH OVER POSSIBLE DIVISORS
    // ========================================================================

    /**
     * IDEA
     * ----
     * We need the SMALLEST divisor that satisfies the threshold.
     *
     * The most direct approach is to try every possible divisor in increasing
     * order:
     *
     *     divisor = 1
     *     divisor = 2
     *     divisor = 3
     *     ...
     *
     * For each candidate divisor, calculate:
     *
     *     sum = sum of ceil(nums[i] / divisor) for every i
     *
     * If sum <= threshold, the candidate works. Because we are checking
     * candidates from smallest to largest, the FIRST valid candidate must be
     * the smallest valid divisor. We can return immediately.
     *
     * WHY DOES THE SEARCH STOP AT max(nums)?
     * --------------------------------------
     * Let maxValue = max(nums).
     *
     * If divisor = maxValue, every nums[i] is positive and <= maxValue.
     * Therefore:
     *
     *     0 < nums[i] / maxValue <= 1
     *
     * After rounding up, every element contributes exactly 1.
     * So the total sum becomes nums.length.
     *
     * The problem guarantees threshold >= nums.length. Therefore,
     * divisor = maxValue is always valid, and we never need to test a larger
     * divisor.
     *
     * WHY IS BRUTE FORCE TOO SLOW?
     * ----------------------------
     * Let:
     *     n = nums.length
     *     M = max(nums)
     *
     * We may test M divisors. Each test can scan all n elements.
     *
     *     Time = O(n * M)
     *     Space = O(1)
     *
     * In the worst case, n = 50,000 and M = 1,000,000. That can mean up to
     * 50,000 * 1,000,000 = 50 billion element operations, which is too slow.
     *
     * This approach is useful for understanding the problem and as a
     * correctness reference for small test cases, but not as the final
     * solution for the given constraints.
     */
    public static int smallestDivisorBruteForce(int[] nums, int threshold) {
        validateInput(nums, threshold);

        // The answer cannot be larger than max(nums), as explained above.
        int maxValue = getMax(nums);

        // Try possible divisors in ascending order.
        for (int divisor = 1; divisor <= maxValue; divisor++) {

            // Check whether this candidate keeps the total ceiling-sum
            // within the allowed threshold.
            if (isValid(nums, threshold, divisor)) {

                // Because candidates are tested from smallest to largest,
                // this is guaranteed to be the smallest valid divisor.
                return divisor;
            }
        }

        // Under the problem constraints this line is unreachable because
        // divisor = maxValue is guaranteed to be valid.
        return -1;
    }

    // ========================================================================
    // APPROACH 2: BINARY SEARCH ON THE ANSWER (OPTIMAL)
    // ========================================================================

    /**
     * CORE IDEA
     * ---------
     * We are NOT searching for an element inside nums.
     * We are searching for the smallest possible DIVISOR.
     *
     * Search space:
     *
     *     [1, 2, 3, ..., max(nums)]
     *
     * For any candidate divisor d, we can ask a yes/no question:
     *
     *     Can this divisor make the ceiling-sum <= threshold?
     *
     * Define:
     *
     *     isValid(d) =
     *         true  when sum(ceil(nums[i] / d)) <= threshold
     *         false otherwise
     *
     * We will prove below that this boolean function is monotonic:
     *
     *     false false false false true true true true
     *                          ^
     *                    first valid divisor
     *
     * We need the FIRST TRUE position, so we use the standard first-true
     * binary-search template.
     *
     * WHY low = 1?
     * ------------
     * The divisor must be a positive integer.
     *
     *     divisor = 0  -> division by zero, invalid
     *     divisor = 1  -> smallest legal positive divisor
     *
     * Therefore, the smallest possible answer is 1.
     *
     * WHY high = max(nums)?
     * ---------------------
     * Let maxValue = max(nums).
     *
     * If divisor = maxValue, every positive nums[i] is <= divisor.
     * Thus every ceiling division is exactly 1:
     *
     *     ceil(nums[i] / maxValue) = 1
     *
     * The total becomes nums.length. Since the problem guarantees
     * threshold >= nums.length, maxValue is always a valid divisor.
     *
     * So:
     *
     *     low  = 1          // smallest legal divisor
     *     high = max(nums)  // guaranteed-valid upper bound
     *
     * WHY DO WE STORE answer?
     * -----------------------
     * We are looking for the smallest valid divisor.
     *
     * When mid is valid:
     *   - mid is a possible answer.
     *   - Save it in answer.
     *   - But a smaller divisor might also be valid.
     *   - Continue searching left: high = mid - 1.
     *
     * When mid is invalid:
     *   - Its ceiling-sum is too large.
     *   - Smaller divisors make the sum equal or larger, so they cannot work.
     *   - Search right: low = mid + 1.
     *
     * Time Complexity:
     *   Finding max(nums): O(n)
     *   Binary-search iterations: O(log M), where M = max(nums)
     *   Each validity check: O(n)
     *   Total: O(n + n log M) = O(n log M)
     *
     * Space Complexity: O(1) auxiliary space.
     */
    public static int smallestDivisorBinarySearch(int[] nums, int threshold) {
        validateInput(nums, threshold);

        int low = 1;
        int high = getMax(nums);

        // high is guaranteed to be valid because threshold >= nums.length.
        // Initializing answer to high gives us a valid fallback answer.
        int answer = high;

        // Search while at least one candidate remains.
        while (low <= high) {

            // Safe midpoint calculation; avoids (low + high) overflow.
            int mid = low + (high - low) / 2;

            if (isValid(nums, threshold, mid)) {

                // CASE 1: mid is valid.
                //
                // It may be the smallest valid divisor, so remember it.
                answer = mid;

                // We want the SMALLEST valid divisor.
                // Check whether any divisor smaller than mid also works.
                high = mid - 1;

            } else {

                // CASE 2: mid is invalid.
                //
                // The sum is greater than threshold. A smaller divisor
                // cannot help because dividing by a smaller number makes
                // every ceiling-division term equal or larger.
                // Therefore, discard mid and everything to its left.
                low = mid + 1;
            }
        }

        // The search is over. 'answer' contains the first valid divisor.
        return answer;
    }

    // ========================================================================
    // FEASIBILITY CHECK: DOES A GIVEN DIVISOR WORK?
    // ========================================================================

    /**
     * Returns true when:
     *
     *     sum(ceil(nums[i] / divisor)) <= threshold
     *
     * WHY IS THIS CHECK O(n)?
     * -----------------------
     * We visit each array element once and calculate its contribution to the
     * total. No sorting, extra array, or other data structure is required.
     *
     * WHY USE LONG FOR sum?
     * ---------------------
     * At divisor = 1, the sum is simply the sum of all nums[i].
     *
     * With the constraints:
     *     n      <= 50,000
     *     nums[i] <= 1,000,000
     *
     * The sum could be as large as:
     *     50,000 * 1,000,000 = 50,000,000,000
     *
     * This is larger than Integer.MAX_VALUE (about 2.1 billion).
     * Therefore, an int accumulator could overflow and produce an incorrect
     * result. Use long.
     *
     * WHY CAN WE RETURN EARLY WHEN sum > threshold?
     * -----------------------------------------------
     * Every remaining contribution is positive. The running sum can only
     * increase as we process more elements; it can never come back down.
     * Once sum > threshold, the candidate divisor is definitely invalid.
     * We can stop scanning immediately.
     *
     * Complexity:
     *   Time:  O(n) worst case; possibly less with early termination.
     *   Space: O(1).
     */
    private static boolean isValid(int[] nums, int threshold, int divisor) {
        long sum = 0L;

        for (int num : nums) {

            // Add ceil(num / divisor) to the running sum.
            sum += ceilDivide(num, divisor);

            // Early exit: the sum cannot decrease after this point.
            if (sum > threshold) {
                return false;
            }
        }

        return true;
    }

    // ========================================================================
    // CEILING DIVISION: HOW TO ROUND UP WITHOUT floating-point arithmetic
    // ========================================================================

    /**
     * For positive integers a and b:
     *
     *     ceil(a / b) = (a + b - 1) / b
     *
     * Java integer division truncates the fractional part, which is equivalent
     * to floor division for positive numbers. Adding b - 1 before dividing
     * makes the result round up when a is not exactly divisible by b.
     *
     * Example 1: a = 7, b = 3
     *     (7 + 3 - 1) / 3 = 9 / 3 = 3
     *     Mathematical ceiling of 7 / 3 = 2.33... is 3.
     *
     * Example 2: a = 10, b = 2
     *     (10 + 2 - 1) / 2 = 11 / 2 = 5
     *     The division is exact, so the answer remains 5.
     *
     * A common incorrect formula is (a / b) + 1. It incorrectly turns exact
     * divisions such as 10 / 2 into 6. The formula above handles both exact
     * and non-exact divisions correctly.
     *
     * The cast to long before addition makes the arithmetic robust even if
     * this helper is reused with larger positive int values.
     */
    private static long ceilDivide(int a, int b) {
        return ((long) a + b - 1) / b;
    }

    /**
     * Computes the complete ceiling-sum for a divisor.
     *
     * This helper is mainly useful for explanations, dry runs, and tests.
     * Unlike isValid(...), it does not stop early when the threshold is
     * exceeded because it returns the actual complete sum.
     *
     * Time:  O(n)
     * Space: O(1)
     */
    private static long computeCeilingSum(int[] nums, int divisor) {
        long sum = 0L;

        for (int num : nums) {
            sum += ceilDivide(num, divisor);
        }

        return sum;
    }

    // ========================================================================
    // UNDERSTANDING MONOTONICITY: THE KEY TO BINARY SEARCH ON ANSWER
    // ========================================================================

    /**
     * HOW TO THINK ABOUT MONOTONICITY IN AN INTERVIEW
     * ------------------------------------------------
     * Step 1: Identify what the answer represents.
     *         Here, the answer is a positive integer divisor.
     *
     * Step 2: Ask whether a candidate answer can be checked.
     *         For a chosen divisor d, calculate the ceiling-sum and check
     *         whether it is <= threshold.
     *
     * Step 3: Ask what happens when the candidate answer increases.
     *         If d becomes larger, each nums[i] is divided by a larger number.
     *         Its quotient can only become smaller or stay the same.
     *         Rounding up preserves that non-increasing relationship.
     *
     * Step 4: Translate that observation into a boolean pattern.
     *
     *         Divisor:  1  2  3  4  5  6  7  8  9
     *         Valid?:   F  F  F  F  T  T  T  T  T
     *
     *         Once a divisor becomes valid, every larger divisor is valid too.
     *         This is the monotonicity needed for binary search.
     *
     * Step 5: Match the required boundary.
     *         The question asks for the SMALLEST valid divisor.
     *         Therefore, find the FIRST TRUE, not the last true.
     *
     * FORMAL MONOTONICITY REASONING
     * -----------------------------
     * Take any two positive divisors d1 and d2 where d1 < d2.
     * For every positive number x:
     *
     *     ceil(x / d1) >= ceil(x / d2)
     *
     * Summing this inequality for all elements gives:
     *
     *     sum(ceil(nums[i] / d1)) >= sum(ceil(nums[i] / d2))
     *
     * So the total ceiling-sum is monotonically NON-INCREASING as the
     * divisor increases.
     *
     * Consequently:
     *   - If d1 is valid, every d2 > d1 is also valid.
     *   - If d2 is invalid, every d1 < d2 is also invalid.
     *
     * This is exactly why the binary-search branches are correct.
     *
     * IMPORTANT DISTINCTION:
     * ----------------------
     * The numeric sum is non-increasing as divisor increases.
     * The boolean predicate is non-decreasing:
     *     false -> true
     *
     * The first-true boundary is the smallest divisor that satisfies the
     * threshold.
     */
    private static void explainMonotonicityInCommentsOnly() {
        // Intentionally empty. The complete explanation is in the method's
        // Javadoc so it remains alongside the algorithm in this Java file.
    }

    // ========================================================================
    // DETAILED DRY RUN
    // ========================================================================

    /**
     * Input:
     *     nums      = [1, 2, 5, 9]
     *     threshold = 6
     *
     * Search space:
     *     low  = 1
     *     high = max(nums) = 9
     *
     * Binary-search trace (while low <= high):
     *
     * ITERATION 1
     * ------------
     *     low = 1, high = 9
     *     mid = 1 + (9 - 1) / 2 = 5
     *
     *     divisor = 5:
     *       ceil(1 / 5) = 1
     *       ceil(2 / 5) = 1
     *       ceil(5 / 5) = 1
     *       ceil(9 / 5) = 2
     *
     *     sum = 1 + 1 + 1 + 2 = 5
     *     5 <= 6 -> VALID
     *
     *     Save answer = 5.
     *     We need a smaller valid divisor, so high = mid - 1 = 4.
     *
     *     New range: [1, 4]
     *
     * ITERATION 2
     * ------------
     *     low = 1, high = 4
     *     mid = 1 + (4 - 1) / 2 = 2
     *
     *     divisor = 2:
     *       ceil(1 / 2) = 1
     *       ceil(2 / 2) = 1
     *       ceil(5 / 2) = 3
     *       ceil(9 / 2) = 5
     *
     *     sum = 1 + 1 + 3 + 5 = 10
     *     10 > 6 -> INVALID
     *
     *     Divisor 2 is too small. Smaller divisors cannot work either.
     *     So low = mid + 1 = 3.
     *
     *     New range: [3, 4]
     *
     * ITERATION 3
     * ------------
     *     low = 3, high = 4
     *     mid = 3 + (4 - 3) / 2 = 3
     *
     *     divisor = 3:
     *       ceil(1 / 3) = 1
     *       ceil(2 / 3) = 1
     *       ceil(5 / 3) = 2
     *       ceil(9 / 3) = 3
     *
     *     sum = 1 + 1 + 2 + 3 = 7
     *     7 > 6 -> INVALID
     *
     *     Move right: low = mid + 1 = 4.
     *
     *     New range: [4, 4]
     *
     * ITERATION 4
     * ------------
     *     low = 4, high = 4
     *     mid = 4
     *
     *     divisor = 4:
     *       ceil(1 / 4) = 1
     *       ceil(2 / 4) = 1
     *       ceil(5 / 4) = 2
     *       ceil(9 / 4) = 3
     *
     *     sum = 1 + 1 + 2 + 3 = 7
     *     7 > 6 -> INVALID
     *
     *     Move right: low = mid + 1 = 5.
     *
     *     Now low = 5 and high = 4, so the loop ends.
     *
     * Final answer = 5.
     *
     * Notice the boundary:
     *     divisor 1, 2, 3, 4 -> invalid
     *     divisor 5, 6, 7, 8, 9 -> valid
     *
     * The first valid divisor is 5.
     */
    private static void explainDryRunInCommentsOnly() {
        // Intentionally empty. See the detailed trace above.
    }

    // ========================================================================
    // SUPPORTING METHODS
    // ========================================================================

    /** Returns the maximum element in nums. Time: O(n), Space: O(1). */
    private static int getMax(int[] nums) {
        int maxValue = Integer.MIN_VALUE;

        for (int num : nums) {
            maxValue = Math.max(maxValue, num);
        }

        return maxValue;
    }

    /**
     * The original problem guarantees valid input and threshold >= nums.length.
     * These defensive checks make the methods safer when reused elsewhere.
     *
     * If threshold < nums.length, no answer exists: every positive element
     * contributes at least 1 for every positive divisor, so the sum can never
     * be smaller than nums.length.
     */
    private static void validateInput(int[] nums, int threshold) {
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("nums must be non-null and non-empty");
        }

        for (int num : nums) {
            if (num <= 0) {
                throw new IllegalArgumentException("All nums elements must be positive");
            }
        }

        if (threshold < nums.length) {
            throw new IllegalArgumentException(
                    "No valid divisor exists when threshold < nums.length");
        }
    }

    // ========================================================================
    // COMPARISON: BRUTE FORCE VS BINARY SEARCH
    // ========================================================================

    /**
     * +----------------------+----------------------+----------------------+
     * | Approach             | Time                 | Extra Space          |
     * +----------------------+----------------------+----------------------+
     * | Brute force           | O(n * M)             | O(1)                 |
     * | Binary search answer | O(n * log M)         | O(1)                 |
     * +----------------------+----------------------+----------------------+
     *
     * n = nums.length
     * M = max(nums)
     *
     * WHY BINARY SEARCH IS A BIG IMPROVEMENT
     * --------------------------------------
     * Brute force may test up to M different divisors.
     * Binary search tests only O(log M) divisors because it discards half of
     * the remaining candidate range after every feasibility check.
     *
     * With M = 1,000,000:
     *     Linear search may test up to 1,000,000 divisors.
     *     Binary search needs about 20 iterations.
     *
     * Each tested divisor still requires an O(n) scan, but reducing the number
     * of tested divisors from M to log M makes the solution efficient.
     */
    private static void approachComparisonInCommentsOnly() {
        // Intentionally empty. See the comparison above.
    }

    // ========================================================================
    // TESTING
    // ========================================================================

    private record TestCase(int[] nums, int threshold, int expected) { }

    private static void runExamples() {
        TestCase[] testCases = {
                new TestCase(new int[]{1, 2, 5, 9}, 6, 5),
                new TestCase(new int[]{44, 22, 33, 11, 1}, 5, 44),
                new TestCase(new int[]{1, 2, 5, 9}, 100, 1),
                new TestCase(new int[]{1, 1, 1, 1}, 4, 1),
                new TestCase(new int[]{1_000_000}, 1, 1_000_000),
                new TestCase(new int[]{10}, 3, 4)
        };

        System.out.println("--- Example Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase testCase = testCases[i];

            int binaryResult = smallestDivisorBinarySearch(
                    testCase.nums(), testCase.threshold());

            // Brute force is deliberately skipped for very large maximum
            // values because it is expected to be slow.
            int maxValue = getMax(testCase.nums());
            boolean bruteForceWasRun = maxValue <= 10_000;
            int bruteResult = bruteForceWasRun
                    ? smallestDivisorBruteForce(testCase.nums(), testCase.threshold())
                    : -1;

            boolean passed = binaryResult == testCase.expected()
                    && (!bruteForceWasRun || bruteResult == testCase.expected());

            System.out.printf(
                    "Test %d | nums=%s | threshold=%d | expected=%d | binary=%d",
                    i + 1,
                    Arrays.toString(testCase.nums()),
                    testCase.threshold(),
                    testCase.expected(),
                    binaryResult);

            if (bruteForceWasRun) {
                System.out.printf(" | brute=%d", bruteResult);
            } else {
                System.out.print(" | brute=skipped (large search space)");
            }

            System.out.println(" | passed=" + passed);

            if (!passed) {
                throw new AssertionError("Example test failed at index " + i);
            }
        }
    }

    /**
     * Randomized cross-check:
     * For small arrays and small values, run both brute force and binary search
     * and confirm that they always return the same answer.
     *
     * This does not prove correctness mathematically, but it is a useful way to
     * catch implementation mistakes in the binary-search boundaries or the
     * ceiling-division calculation.
     */
    private static void runRandomizedVerification() {
        Random random = new Random(42);
        int trials = 2_000;

        for (int trial = 0; trial < trials; trial++) {
            int n = 1 + random.nextInt(12);
            int[] nums = new int[n];

            for (int i = 0; i < n; i++) {
                nums[i] = 1 + random.nextInt(50);
            }

            // threshold must be at least n so that a valid answer exists.
            int threshold = n + random.nextInt(100);

            int bruteResult = smallestDivisorBruteForce(nums, threshold);
            int binaryResult = smallestDivisorBinarySearch(nums, threshold);

            if (bruteResult != binaryResult) {
                throw new AssertionError(
                        "Mismatch on trial " + trial
                                + ", nums=" + Arrays.toString(nums)
                                + ", threshold=" + threshold
                                + ", brute=" + bruteResult
                                + ", binary=" + binaryResult);
            }
        }

        System.out.println("All " + trials + " randomized cross-checks passed.");
    }
}
















































/*
 * Algorithm:
 * If n > threshold: If the minimum summation i.e. n > threshold value, the
 * answer does not exist. In this case, we will return -1.
 * 
 * Next, we will find the maximum element i.e. max(arr[]) in the given array.
 * 
 * Place the 2 pointers i.e. low and high: Initially, we will place the
 * pointers. The pointer low will point to 1 and the high will point to
 * max(arr[]).
 * 
 * Calculate the ‘mid’: Now, inside the loop, we will calculate the value of
 * ‘mid’ using the following formula:
 * mid = (low+high) // 2 ( ‘//’ refers to integer division)
 * 
 * Eliminate the halves based on the summation of division results:
 * We will pass the potential divisor, represented by the variable 'mid', to the
 * 'sumByD()' function. This function will return the summation result of the
 * division values.
 * 
 * - If result <= threshold: On satisfying this condition, we can conclude that
 * the number ‘mid’ is one of our possible answers. But we want the minimum
 * number. So, we will eliminate the right half and consider the left half(i.e.
 * high = mid-1).
 * 
 * - Otherwise, the value mid is smaller than the number we want. This means the
 * numbers greater than ‘mid’ should be considered and the right half of ‘mid’
 * consists of such numbers. So, we will eliminate the left half and consider
 * the right half(i.e. low = mid+1).
 * 
 * Finally, outside the loop, we will return the value of low as the pointer
 * will be pointing to the answer.
 * 
 * Time Complexity: O(log(max(arr[]))*N), where max(arr[]) = maximum element in
 * the array, N = size of the array.
 * Reason: We are applying binary search on our answers that are in the range of
 * [1, max(arr[])]. For every possible divisor ‘mid’, we call the sumByD()
 * function. Inside that function, we are traversing the entire array, which
 * results in O(N).
 * 
 * Space Complexity: O(1) as we are not using any extra space to solve this
 * problem.
 */


class FindTheSmallestDivisor2 {

    /**
     * Problem:
     * Find the smallest divisor d such that:
     *
     *   ceil(nums[0] / d) + ceil(nums[1] / d) + ... <= limit
     *
     * ---------------------------------------------------------
     * Why Binary Search on Answer?
     *
     * We are asked to find the "smallest divisor" => minimum value.
     *
     * If divisor d works (sum <= limit),
     * then any larger divisor (d+1, d+2, ...) will also work,
     * because dividing by a larger number makes each term smaller.
     *
     * So feasibility is monotonic:
     *   false false false true true true ...
     *
     * Hence we apply Binary Search on divisor.
     *
     * ---------------------------------------------------------
     * Time Complexity:
     *   O(n log(max(nums)))
     *
     * Space Complexity:
     *   O(1)
     */
    public int smallestDivisor(int[] nums, int limit) {

        int low = 1;
        int high = Arrays.stream(nums).max().getAsInt();

        // Binary search for the FIRST divisor that satisfies condition
        while (low <= high) {

            int mid = low + (high - low) / 2;

            // if divisor mid is valid, try smaller
            if (sum(nums, mid) <= limit) {
                high = mid - 1;
            }
            // else divisor is too small, sum too large, try bigger
            else {
                low = mid + 1;
            }
        }

        // low ends at the smallest valid divisor
        return low;
    }

    /**
     * Returns:
     *   ceil(nums[0]/div) + ceil(nums[1]/div) + ...
     *
     * Important trick:
     *   ceil(a / b) can be computed without floating point as:
     *
     *   (a + b - 1) / b
     *
     * Example:
     *   ceil(10/3) = 4
     *   (10 + 3 - 1) / 3 = 12/3 = 4
     */
    private long sum(int[] nums, int div) {

        long total = 0;

        for (int num : nums) {
            total += (num + div - 1) / div; // integer ceil division
        }

        return total;
    }
}
