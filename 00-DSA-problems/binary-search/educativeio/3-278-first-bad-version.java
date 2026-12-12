import java.util.stream.IntStream;

/**
 * Mock API Base Class (Simulates the environment for the problem)
 */
class VersionControl {
    // This variable simulates the backend system knowing the first bad version.
    protected int actualFirstBadVersion;

    public void setFirstBadVersion(int badVersion) {
        this.actualFirstBadVersion = badVersion;
    }

    /**
     * The mock API provided by the problem statement.
     * @param version the version number to check
     * @return true if the version is bad, false otherwise
     */
    public boolean isBadVersion(int version) {
        return version >= actualFirstBadVersion;
    }
}

/**
 * Problem Statement:
 * You have `n` versions [1, 2, ..., n]. If a version is bad, all versions after it are bad.
 * Find the FIRST bad version using the `isBadVersion(version)` API.
 * Minimize the number of API calls.
 * 
 * Constraints:
 * 1 <= bad <= n <= 10^5
 */
class FirstBadVersionSolutions extends VersionControl {

    /**
     * SOLUTION 1: Iterative Binary Search (Optimal)
     * 
     * Time Complexity: O(log N) - Minimizes API calls by halving the search space.
     * Space Complexity: O(1) - Constant space used.
     * 
     * VISUAL EXPLANATION:
     * n = 5, First Bad Version = 4
     * Array conceptually looks like: [F, F, F, T, T] (F = Good, T = Bad)
     * 
     * Iteration 1:
     * [ 1(F), 2(F), 3(F), 4(T), 5(T) ]   result = -1
     *   L             M           H
     * mid = 3, isBadVersion(3) == false.
     * All versions before and including 3 are good. Look right. L = 4.
     * 
     * Iteration 2:
     * [ 1(F), 2(F), 3(F), 4(T), 5(T) ]   result = -1
     *                       L/M   H
     * mid = 4, isBadVersion(4) == true.
     * This is a bad version, so store it as a potential answer (result = 4).
     * To see if it's the *first* bad version, look left. H = 3.
     * 
     * Loop ends because L (4) > H (3). 
     * Final Result: 4
     */
    public int firstBadVersionIterative(int n) {
        int low = 1;
        int high = n;
        
        int result = -1; // Explicit result variable as requested

        while (low <= high) {
            // Safe calculation to prevent integer overflow for large 'n'
            int mid = low + (high - low) / 2;

            if (isBadVersion(mid)) {
                result = mid;   // Record current bad version
                high = mid - 1; // Discard right half, search left for an earlier one
            } else {
                low = mid + 1;  // Discard left half, search right
            }
        }

        return result;
    }

    /**
     * SOLUTION 2: Recursive Binary Search (O(log N))
     * 
     * Time Complexity: O(log N)
     * Space Complexity: O(log N) - Call stack overhead.
     * 
     * EXPLANATION:
     * Translates the optimal iterative approach into a recursive one.
     * The `result` is passed along through the recursive calls.
     */
    public int firstBadVersionRecursiveWrapper(int n) {
        return firstBadVersionRecursive(1, n, -1);
    }

    private int firstBadVersionRecursive(int low, int high, int currentResult) {
        int result = currentResult; // Explicit result variable

        if (low > high) {
            return result; // Base case: search space is exhausted
        }

        int mid = low + (high - low) / 2;

        if (isBadVersion(mid)) {
            // Found a bad version, save it and search left
            result = firstBadVersionRecursive(low, mid - 1, mid);
        } else {
            // Version is good, carry current result and search right
            result = firstBadVersionRecursive(mid + 1, high, result);
        }

        return result;
    }

    /**
     * SOLUTION 3: Linear Scan using Java Streams (Sub-optimal)
     * 
     * Time Complexity: O(N) - Makes an API call for every version until it hits a bad one.
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Showcases modern Java Streams logic. Checks versions strictly 1 by 1.
     * While correct, this will result in too many API calls for large 'n' 
     * and would likely cause a "Time Limit Exceeded" error on a coding platform.
     */
    public int firstBadVersionStream(int n) {
        int result = IntStream.rangeClosed(1, n)
                .filter(this::isBadVersion) // Method reference to the API
                .findFirst()
                .orElse(-1);
                
        return result;
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * Java Record to structure the test cases.
     * n = total versions, expected = the actual first bad version.
     */
    public record TestCase(int n, int expected) {}

    public static void main(String[] args) {
        FirstBadVersionSolutions solver = new FirstBadVersionSolutions();

        TestCase[] testCases = {
            new TestCase(5, 4),           // Standard case
            new TestCase(1, 1),           // Single version, it is bad
            new TestCase(100000, 1),      // First version is bad in a large set
            new TestCase(100000, 100000), // Last version is bad in a large set
            new TestCase(10, 7)           // Random middle case
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            
            // Configure the mock API for this specific test case
            solver.setFirstBadVersion(tc.expected());
            
            // Run all solution variations
            int resIterative = solver.firstBadVersionIterative(tc.n());
            int resRecursive = solver.firstBadVersionRecursiveWrapper(tc.n());
            int resStream    = solver.firstBadVersionStream(tc.n());

            boolean passed = (resIterative == tc.expected()) &&
                             (resRecursive == tc.expected()) &&
                             (resStream == tc.expected());

            System.out.printf("Test %d | Total Versions: %-6d | Expected First Bad: %-6d | Passed: %b%n",
                    i + 1, tc.n(), tc.expected(), passed);
            
            if (!passed) {
                System.out.printf("   [Failed] Iterative: %d, Recursive: %d, Stream: %d%n",
                        resIterative, resRecursive, resStream);
            }
        }
    }
}










/**
 * ============================================================================
 * 0. PROBLEM STATEMENT
 * ============================================================================
 * LeetCode 278: First Bad Version (Easy)
 *
 * You are a product manager and currently leading a team to develop a new product.
 * Unfortunately, the latest version of your product fails the quality check.
 * Since each version is developed based on the previous version, all the versions
 * after a bad version are also bad.
 *
 * Suppose you have n versions [1, 2, ..., n] and you want to find out the first
 * bad one, which causes all the following ones to be bad.
 *
 * You are given an API `boolean isBadVersion(int version)` which returns whether
 * `version` is bad. Implement a function to find the first bad version. You should
 * minimize the number of calls to the API.
 *
 * Example 1:
 *   Input: n = 5, bad = 4
 *   Output: 4
 *   Explanation:
 *     isBadVersion(3) -> false
 *     isBadVersion(5) -> true
 *     isBadVersion(4) -> true
 *     Then 4 is the first bad version.
 *
 * Example 2:
 *   Input: n = 1, bad = 1
 *   Output: 1
 *
 * Constraints:
 *   1 <= bad <= n <= 2^31 - 1  (Note: 2147483647, Integer.MAX_VALUE)
 *
 * ============================================================================
 * 1. CLARIFYING QUESTIONS
 * ============================================================================
 * 1. Is it guaranteed that at least one bad version exists in [1..n]?
 *    - Why it matters: If all versions could be good, we'd need a sentinel return
 *      value (like -1); the constraint `1 <= bad <= n` guarantees a valid answer exists.
 * 2. Are versions 1-indexed (from 1 to n) rather than 0-indexed?
 *    - Why it matters: Prevents off-by-one initialization errors on our search boundaries (`low = 1`).
 * 3. Can `n` reach `Integer.MAX_VALUE` (2^31 - 1)?
 *    - Why it matters: Computing `(low + high) / 2` will overflow a signed 32-bit `int`
 *      when `low + high > 2,147,483,647`, forcing us to use `low + (high - low) / 2`.
 * 4. Does `isBadVersion(v)` have any side effects or rate limits beyond minimizing call count?
 *    - Why it matters: Confirms the API is pure/idempotent and that Big-O API call count
 *      is our primary optimization metric (though avoiding duplicate calls is also good practice).
 * 5. Can `n` be 0 or negative?
 *    - Why it matters: Eliminates the need for defensive empty-range guards at the top of the method.
 *
 * ============================================================================
 * 2. THE REASONING JOURNEY (CORE REQUIREMENT)
 * ============================================================================
 * What is actually being asked & the binding constraint:
 * We have an implicit boolean array of size `n` where every version before `bad` is `false`
 * (good) and every version from `bad` to `n` is `true` (bad). We want the smallest index
 * returning `true`, minimizing calls to `isBadVersion`. Because `n` can be up to 2^31 - 1
 * (~2.14 billion), any linear scan making O(n) API calls will time out (TLE).
 *
 * --- Approach 1: Linear Scan (Brute Force) ---
 * 0. Idea / Intuition: Check versions one by one starting from version 1 until the very
 *    first version reports `true`.
 * 1. What I'd naturally try: A simple `for (int v = 1; v <= n; v++)` loop calling `isBadVersion(v)`.
 * 2. Why it works: Since we test in strictly increasing order 1, 2, 3..., the very first `v`
 *    that returns `true` must be the earliest bad version.
 * 3. Why it's too slow/costly: When `n = 2^31 - 1` and `bad = 2^31 - 1`, we make ~2.14 billion
 *    API calls. Even at 10^8 operations/sec, that takes >20 seconds and fails with Time Limit Exceeded.
 * 4. What work is being repeated: Checking every single version sequentially ignores the
 *    structural guarantee that all good versions sit to the left of all bad versions.
 * 5. What property removes that bottleneck: **Monotonicity**. The sequence of results
 *    `[false, false, ..., false, true, true, ..., true]` is sorted (monotonically non-decreasing).
 * 6. How that leads to the next approach: Instead of stepping by 1, we can jump in larger
 *    blocks or halve the search space.
 *    - Time Complexity: O(n) — because in the worst case (`bad == n`), we invoke `isBadVersion`
 *      once for every integer from 1 to `n`.
 *    - Space Complexity: O(1) — because we only store a single loop counter variable `v`.
 *
 * --- Approach 2: Jump Search (Block Stepping — Intermediate Improvement) ---
 * 0. Idea / Intuition: Instead of checking every version, jump ahead by a fixed step size `k`
 *    (specifically `k = sqrt(n)`) until we overshoot into the bad region, then linearly scan
 *    backwards/forwards within that single block of size `sqrt(n)`.
 * 1. What I'd naturally try: Test `1, 1 + sqrt(n), 1 + 2*sqrt(n), ...` until `isBadVersion`
 *    returns `true`, then scan the previous `sqrt(n)` versions one by one.
 * 2. Why it works: Monotonicity guarantees that if version `x` is good and `x + k` is bad,
 *    the first bad version is trapped inside `[x + 1, x + k]`.
 * 3. Why it's still suboptimal: When `n = 2^31 - 1`, `sqrt(n) ≈ 46,340`. In the worst case,
 *    we make ~46,340 jumps plus ~46,340 linear checks (~92,680 API calls). While much faster
 *    than 2 billion, we are still linearly scanning inside the final block instead of applying
 *    the exact same "jump and halve" insight recursively.
 * 4. What work is being repeated: Inside the candidate block of size `sqrt(n)`, we revert to
 *    checking elements one by one instead of cutting the remaining range in half.
 * 5. What property removes that bottleneck: Every sub-interval of a monotonic array is *also*
 *    monotonic. Cutting the interval in half at every single step eliminates 50% of candidates
 *    per API call instead of a fixed `sqrt(n)` slice.
 * 6. How that leads to the next approach: Halving the interval `[low, high]` at its midpoint `mid`
 *    every time directly yields Binary Search.
 *    - Time Complexity: O(sqrt(n)) — because we take at most `n / sqrt(n) = sqrt(n)` coarse jumps
 *      and at most `sqrt(n)` fine linear steps inside the bracketed block.
 *    - Space Complexity: O(1) — because we only maintain integer pointers for the current block bounds.
 *
 * --- Approach 3: Binary Search (Optimal) ---
 * 0. Idea / Intuition: Maintain a search range `[low, high]` known to contain the first bad version.
 *    Probe the middle element `mid`.
 *    - If `isBadVersion(mid)` is `true`: `mid` could be the answer, OR an even earlier version
 *      to its left could be bad. Record `answer = mid` and discard everything to the right (`high = mid - 1`).
 *    - If `isBadVersion(mid)` is `false`: `mid` and everything before it are good. Discard
 *      the left half (`low = mid + 1`).
 * 1. What I'd naturally try: Standard iterative binary search tracking `low = 1`, `high = n`,
 *    and an explicit `answer = n` variable.
 * 2. Why it works: At every iteration, the invariant holds: every version `< low` is verified good,
 *    and `answer` holds the smallest version verified bad so far (with everything `> high` already
 *    explored or ruled out). When `low > high`, `answer` must be the exact transition boundary.
 * 3. Why it's fast/lean enough: Even for `n = 2^31 - 1`, `log2(2^31 - 1) = 31`. We find the exact
 *    answer in at most 31 API calls!
 * 4. What work is being repeated: None — each API call bisects the remaining uncertainty.
 * 5. Time & Space Breakdown:
 *    - Time Complexity: O(log n) — because each call to `isBadVersion(mid)` eliminates half of the
 *      remaining search space `[low, high]`, terminating in at most `floor(log2(n)) + 1` iterations.
 *    - Space Complexity: O(1) — because we use an iterative loop with only four primitive `int`
 *      variables (`low`, `high`, `mid`, `answer`) and zero auxiliary data structures or call stack frames.
 *
 * (Note on Recursive vs. Iterative Binary Search: Both have O(log n) time, but recursive binary
 * search uses O(log n) call stack frames (~31 frames here). Iterative binary search uses O(1)
 * space, has zero function-call overhead, and is cleaner to write.)
 *
 * WHICH ONE I'D WRITE IN A 45-MINUTE INTERVIEW:
 * Iterative Binary Search with an explicit `answer` variable. It hits the theoretical lower bound
 * of O(log n) API calls, uses O(1) memory, avoids integer overflow via `low + (high - low) / 2`,
 * and eliminates off-by-one boundary anxiety because `answer` explicitly captures the best valid
 * candidate whenever `isBadVersion(mid)` returns `true`.
 *
 * ============================================================================
 * 3. EDGE CASES
 * ============================================================================
 * - `n = 1, bad = 1`: Single-element search space; loop runs once (`mid = 1`), sets `answer = 1`, exits.
 * - `bad = 1` (First version is bad): Every `isBadVersion(mid)` call returns `true`, walking `high`
 *   all the way down to `0` while updating `answer` down to `1`.
 * - `bad = n` (Only the very last version is bad): Every `isBadVersion(mid)` call returns `false`
 *   until `low == high == n`, where `mid = n` returns `true` and sets `answer = n`.
 * - `n = Integer.MAX_VALUE` (`2,147,483,647`) and `bad = Integer.MAX_VALUE`:
 *   Tests 32-bit signed integer overflow when `low` and `high` are both near `2^31 - 1`.
 *   `(low + high) / 2` would wrap negative and throw an infinite loop / invalid argument;
 *   `low + (high - low) / 2` stays safely within `int` bounds.
 *
 * ============================================================================
 * 4. KEY INSIGHT, DIAGRAM, DRY RUN, PITFALLS, PATTERN & INTERVIEW SCRIPT
 * ============================================================================
 * KEY INSIGHT:
 * Ask yourself: "When I probe `mid` and find it is BAD, can I throw `mid` away?"
 * No! Unlike standard exact-match binary search where `mid` is either the target or discarded,
 * `mid` here is a *valid candidate* for the first bad version — there might just be an earlier
 * bad version to its left. Saving `answer = mid` and then searching `[low, mid - 1]` guarantees
 * we never lose the best candidate seen so far while strictly shrinking the search interval.
 *
 * ASCII DIAGRAM (n = 7, bad = 5):
 *   Version:   1     2     3     4     5     6     7
 *   Status:  [ G ] [ G ] [ G ] [ G ] [ B ] [ B ] [ B ]
 *              ^                 ^     ^           ^
 *             low               mid   bad         high
 *
 *   Step 1: low=1, high=7 -> mid=4 (Good). Everything <= 4 is Good -> move low = mid + 1 = 5.
 *   Step 2: low=5, high=7 -> mid=6 (Bad).  Save answer=6, look left -> move high = mid - 1 = 5.
 *   Step 3: low=5, high=5 -> mid=5 (Bad).  Save answer=5, look left -> move high = mid - 1 = 4.
 *   Loop terminates (low=5 > high=4). Return answer = 5.
 *
 * DRY RUN 1: Typical Case (`n = 5, bad = 4`)
 *   Initial: low = 1, high = 5, answer = 5
 *   +------+-----+------+-----+-------------------+--------+---------+--------+
 *   | Iter | low | high | mid | isBadVersion(mid) | Action | new low | new hi |
 *   +------+-----+------+-----+-------------------+--------+---------+--------+
 *   |  1   |  1  |  5   |  3  | false (Good)      | go R   |    4    |   5    |
 *   |  2   |  4  |  5   |  4  | true  (Bad)       | ans=4  |    4    |   3    |
 *   +------+-----+------+-----+-------------------+--------+---------+--------+
 *   Loop ends because `low (4) > high (3)`. Returns `answer = 4` (2 API calls).
 *
 * DRY RUN 2: Boundary / Overflow Edge Case (`n = 2147483647, bad = 2147483647`)
 *   Initial: low = 1, high = 2147483647, answer = 2147483647
 *   - Iter 1: mid = 1 + (2147483647 - 1)/2 = 1073741824 -> false -> low = 1073741825
 *   - Iter 2: mid = 1073741825 + (2147483647 - 1073741825)/2 = 1610612736 -> false -> low = 1610612737
 *     (Notice: `1073741825 + 2147483647` would have overflowed `int` to `-1073741824`!)
 *   - ... continues halving for 29 more iterations until:
 *   - Iter 31: low = 2147483647, high = 2147483647 -> mid = 2147483647 -> true -> answer = 2147483647, high = 2147483646.
 *   Loop ends (`low > high`). Returns `answer = 2147483647` (31 API calls).
 *
 * PITFALLS:
 * 1. Integer Overflow: Writing `int mid = (low + high) / 2;` fails when `n > 2^30`.
 *    Always write `int mid = low + (high - low) / 2;` (or `int mid = (low + high) >>> 1;`).
 * 2. Infinite Loop with `high = mid`: If you write `while (low < high)` and `high = mid`
 *    without updating `low = mid + 1` properly, or use `while (low <= high)` with `high = mid`,
 *    `low == high == mid` loops forever. Using `while (low <= high)` with `high = mid - 1`
 *    and an explicit `answer` variable guarantees strict progress on every single iteration.
 * 3. Returning `low` without understanding why: While `low` happens to land on the answer at
 *    termination, tracking an explicit `answer` variable makes the invariant self-documenting
 *    and prevents bugs when adapting the template to "last good version" or "not found" variants.
 *
 * PATTERN RECOGNITION:
 * - "When you see a monotonic predicate (`false, false, ..., true, true`) over an ordered range
 *   and need the first `true` (or last `false`), think Binary Search on Answer / Boundary."
 * - Transfers directly to:
 *   1. LeetCode 34: Find First and Last Position of Element in Sorted Array (lower_bound / upper_bound)
 *   2. LeetCode 875 / 1011: Koko Eating Bananas / Capacity To Ship Packages Within D Days
 *      (Binary Search on Answer space where `canFinish(speed)` is monotonic)
 *
 * INTERVIEW SCRIPT (HOW TO SAY IT OUT LOUD):
 * "Since every version after a bad version is also bad, the versions form a monotonic sequence
 * of `false`s followed by `true`s, and we're looking for the first `true`. A linear scan would
 * take O(n) API calls, which is too slow since `n` can be up to 2^31 - 1. Instead, we can use
 * binary search on the range `[1, n]`. At each step, we compute `mid = low + (high - low) / 2` to
 * avoid integer overflow. If `isBadVersion(mid)` is true, `mid` is a candidate for the first bad
 * version, so we record it in `answer` and keep searching left with `high = mid - 1`. If it's false,
 * all versions up to `mid` are good, so we search right with `low = mid + 1`. Each call halves the
 * search space, giving us O(log n) time and O(1) space."
 *
 * ============================================================================
 * 5. FOLLOW-UPS
 * ============================================================================
 * Q1: What if `n` is unknown (an infinite or unbounded stream of versions, e.g., `1, 2, 3, ...`
 *     with no upper bound given)?
 * A1: Use **Exponential Search** first to bracket the answer: probe `1, 2, 4, 8, 16, ...` (`bound *= 2`)
 *     until `isBadVersion(bound)` returns `true`. That takes O(log(bad)) calls and establishes
 *     `low = bound / 2 + 1` and `high = bound`, after which standard binary search finds the exact
 *     version in another O(log(bad)) calls.
 *
 * Q2: What if `isBadVersion(v)` is flaky and occasionally returns a false negative (says a bad
 *     version is good with small probability `p`), or false positive?
 * A2: If calls are noisy, a single wrong branch in binary search permanently discards the true
 *     boundary. We can mitigate this by either (a) repeating `isBadVersion(mid)` `k` times and
 *     taking a majority vote (multiplying API calls by `k`), or (b) backtracking / widening the
 *     search window by a constant factor when a contradiction is detected (noisy binary search).
 *
 * Q3: What if `isBadVersion(v)` costs different amounts depending on `v` (e.g., testing newer
 *     versions takes more compute time than older ones)?
 * A3: Standard midpoint `0.5` minimizes worst-case *count* of calls, not total *cost*. Using
 *     Dynamic Programming (for small `n`) or an asymmetric split ratio (golden-section / weighted
 *     bisection, probing closer to `low` than `high`) minimizes worst-case cumulative cost.
 *
 * Q4: What if you also want the *last good version*?
 * A4: Since all versions are contiguous integers `1..n`, if `firstBad > 1`, the last good version
 *     is simply `firstBad - 1`. If `firstBad == 1`, there is no good version (return `-1` or `0`).
 * ============================================================================
 */
public class FirstBadVersionStudyNote {

    /**
     * Mock base class simulating LeetCode's VersionControl API so this file
     * compiles and runs standalone with call-count instrumentation.
     */
    static class VersionControl {
        private final int firstBad;
        private int apiCallCount = 0;

        public VersionControl(int firstBad) {
            this.firstBad = firstBad;
        }

        // Simulates the black-box API: returns true if version >= firstBad.
        protected boolean isBadVersion(int version) {
            apiCallCount++;
            return version >= firstBad;
        }

        public int getApiCallCount() {
            return apiCallCount;
        }

        public void resetCallCount() {
            apiCallCount = 0;
        }
    }

    static class Solution extends VersionControl {

        public Solution(int firstBad) {
            super(firstBad);
        }

        /**
         * Approach 2 (Intermediate): Jump Search in blocks of sqrt(n).
         * Included for comparison against Binary Search on moderate inputs.
         *
         * Time Complexity:  O(sqrt(n)) API calls
         * Space Complexity: O(1) auxiliary memory
         */
        public int firstBadVersionJumpSearch(int n) {
            // Step size of sqrt(n) balances coarse jumps against fine linear steps.
            // Example: for n = 25, step = 5 -> checks 1, 6, 11, 16, 21...
            int step = (int) Math.sqrt(n);
            if (step < 1) {
                step = 1;
            }

            int prevGood = 0;
            int curr = 1;

            // Phase 1: Jump forward in blocks of `step` until we land on a bad version.
            while (curr <= n && !isBadVersion(curr)) {
                prevGood = curr;
                // Guard against integer overflow when `curr + step` exceeds Integer.MAX_VALUE.
                if (curr > n - step) {
                    curr = n + 1;
                    break;
                }
                curr += step;
            }

            // Phase 2: The first bad version is guaranteed to lie in [prevGood + 1, min(curr, n)].
            // Scan linearly forward from the last known good version + 1.
            int limit = Math.min(curr, n);
            for (int v = prevGood + 1; v <= limit; v++) {
                if (isBadVersion(v)) {
                    return v;
                }
            }

            return n;
        }

        /**
         * Approach 3 (Optimal): Iterative Binary Search with an explicit `answer` variable.
         *
         * Time Complexity:  O(log n) — halves the candidate range on every API call.
         * Space Complexity: O(1)     — uses only 4 primitive `int` variables.
         */
        public int firstBadVersion(int n) {
            // `low` and `high` define the active closed search interval [low, high].
            // Example (n = 5, bad = 4): initially [1, 5].
            int low = 1;
            int high = n;

            // Explicit `answer` variable tracks the earliest version confirmed bad so far.
            // Initialized to `n` because problem constraints guarantee 1 <= bad <= n.
            int answer = n;

            while (low <= high) {
                // Compute midpoint without `low + high` overflow when n approaches 2^31 - 1.
                // Example: low = 1_500_000_000, high = 2_000_000_000 -> mid = 1_750_000_000.
                int mid = low + (high - low) / 2;

                if (isBadVersion(mid)) {
                    // `mid` is bad, so `mid` is a valid candidate for the first bad version.
                    // Record it, then discard `mid` and everything to its right to see if
                    // an even earlier bad version exists in [low, mid - 1].
                    answer = mid;
                    high = mid - 1;
                } else {
                    // `mid` is good. By monotonicity, every version in [low, mid] is also good,
                    // so the first bad version must lie strictly to the right in [mid + 1, high].
                    low = mid + 1;
                }
            }

            // Once `low > high`, every index has been partitioned:
            // [1 .. answer - 1] are verified good, and `answer` is the smallest bad version.
            return answer;
        }
    }

    // ========================================================================
    // TEST HARNESS & VERIFICATION
    // ========================================================================
    private static void runTest(String label, int n, int expectedBad, boolean runJumpSearch) {
        Solution solver = new Solution(expectedBad);

        int binaryResult = solver.firstBadVersion(n);
        int binaryCalls = solver.getApiCallCount();
        assert binaryResult == expectedBad
                : label + " Binary Search failed: expected " + expectedBad + ", got " + binaryResult;

        if (runJumpSearch) {
            solver.resetCallCount();
            int jumpResult = solver.firstBadVersionJumpSearch(n);
            int jumpCalls = solver.getApiCallCount();
            assert jumpResult == expectedBad
                    : label + " Jump Search failed: expected " + expectedBad + ", got " + jumpResult;

            System.out.printf("%-32s | n=%-10d | ans=%-10d | Binary calls=%-2d | Jump calls=%d%n",
                    label, n, binaryResult, binaryCalls, jumpCalls);
        } else {
            System.out.printf("%-32s | n=%-10d | ans=%-10d | Binary calls=%-2d | Jump calls=skipped (too slow)%n",
                    label, n, binaryResult, binaryCalls);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== LeetCode 278: First Bad Version Verification ===");
        runTest("Example 1 (Typical)", 5, 4, true);
        runTest("Example 2 (Single Element)", 1, 1, true);
        runTest("Edge: First version is bad", 10_000, 1, true);
        runTest("Edge: Last version is bad", 10_000, 10_000, true);
        runTest("Edge: Even length, middle bad", 100, 50, true);
        runTest("Edge: Odd length, middle bad", 101, 51, true);
        runTest("Edge: MAX_VALUE overflow check", Integer.MAX_VALUE, Integer.MAX_VALUE, false);
        runTest("Edge: MAX_VALUE, bad = 1", Integer.MAX_VALUE, 1, false);
        runTest("Edge: MAX_VALUE, bad = mid-1", Integer.MAX_VALUE, 1_073_741_823, false);
        System.out.println("All assertions passed!");
    }
}

/*
 * ============================================================================
 * 6. DETAILED TIME & SPACE COMPLEXITIES (SUMMARY TABLE)
 * ============================================================================
 * 1. Linear Scan (Brute Force):
 *    - Time:  O(n)       — up to `n` calls to `isBadVersion` when `bad == n`.
 *    - Space: O(1)       — single loop counter.
 *
 * 2. Jump Search (Block Stepping):
 *    - Time:  O(sqrt(n)) — up to `sqrt(n)` block jumps + `sqrt(n)` linear scan steps.
 *    - Space: O(1)       — constant primitive pointers.
 *
 * 3. Iterative Binary Search (Optimal):
 *    - Time:  O(log n)   — at most `floor(log2(n)) + 1` calls (<= 31 calls for n = 2^31 - 1).
 *    - Space: O(1)       — 4 primitive `int` variables (`low`, `high`, `mid`, `answer`).
 *
 * ============================================================================
 * 7. SHORT SUMMARY
 * ============================================================================
 * - Core Pattern: Binary Search on a Monotonic Predicate (`false...false, true...true`).
 * - Key Observation: Because every version after a bad version is also bad, checking `mid`
 *   discards half the remaining versions — and saving `answer = mid` when `isBadVersion(mid)`
 *   is true lets us safely keep searching left (`high = mid - 1`) without losing our candidate.
 * - Memorize vs. Understand:
 *   * Understand WHY `answer = mid; high = mid - 1;` works (a bad `mid` is a valid candidate,
 *     not something to skip).
 *   * Memorize `low + (high - low) / 2` to prevent 32-bit signed integer overflow.
 * - Most Common Trap: Writing `(low + high) / 2`, which overflows `int` when `n` approaches
 *   `2^31 - 1` (`2,147,483,647`), causing a negative array/API index or infinite loop.
 * - One-Line Mental Trigger: "Monotonic false-to-true transition -> binary search, save `answer = mid`
 *   on `true` and move `high = mid - 1`."
 * ============================================================================
 */
