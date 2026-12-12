import java.util.*;

/**
 * ================================================================
 * 🔥 Kth Missing Positive — ULTIMATE INTERVIEW FILE
 * ================================================================
 *
 * This file is designed for:
 *   ✔ Deep understanding
 *   ✔ Interview recall
 *   ✔ Debugging clarity
 *
 * ---------------------------------------------------------------
 * 🧠 PROBLEM RECALL (ALWAYS START HERE IN INTERVIEW)
 * ---------------------------------------------------------------
 *
 * Given:
 *   - Sorted array of POSITIVE integers
 *   - Strictly increasing
 *
 * Goal:
 *   Find the Kth missing positive number
 *
 * ---------------------------------------------------------------
 * 🧠 THINKING STEP 1 — BRUTE FORCE IDEA
 * ---------------------------------------------------------------
 *
 * Missing sequence:
 *   1,2,3,4,5,6,...
 *
 * Compare with array:
 *   arr = [2,3,4,7,11]
 *
 * Missing:
 *   [1,5,6,8,9,10,...]
 *
 * Brute force:
 *   Walk numbers → skip present → count missing
 *   ❌ O(n + k)
 *
 * ---------------------------------------------------------------
 * 🧠 THINKING STEP 2 — OPTIMIZATION IDEA
 * ---------------------------------------------------------------
 *
 * Instead of generating missing numbers,
 * we COUNT how many are missing BEFORE a position.
 *
 * ---------------------------------------------------------------
 * 🔥 KEY FORMULA (MOST IMPORTANT LINE IN THIS PROBLEM)
 *
 *   missing(i) = arr[i] - (i + 1)
 *
 * ---------------------------------------------------------------
 * WHY THIS WORKS?
 *
 * If NO numbers were missing:
 *   arr[i] should be (i + 1)
 *
 * But actual is arr[i]
 *
 * So difference = missing count
 *
 * ---------------------------------------------------------------
 * 🧠 EXAMPLE
 *
 * arr = [2,3,4,7,11]
 *
 * index   expected   actual   missing
 * -----------------------------------
 *   0        1         2        1
 *   1        2         3        1
 *   2        3         4        1
 *   3        4         7        3
 *   4        5        11        6
 *
 * Notice:
 *   missing array = [1,1,1,3,6]
 *
 * 👉 MONOTONIC (non-decreasing)
 *
 * ---------------------------------------------------------------
 * 🧠 KEY INSIGHT → BINARY SEARCH
 * ---------------------------------------------------------------
 *
 * We search on INDEX, not values.
 *
 * We want:
 *
 *   FIRST index where missing(i) >= k
 *
 * OR
 *
 *   LAST index where missing(i) < k
 *
 * ---------------------------------------------------------------
 * 🎯 INVARIANT (VERY IMPORTANT)
 * ---------------------------------------------------------------
 *
 * During binary search:
 *
 *   Left side → missing < k
 *   Right side → missing >= k
 *
 * ---------------------------------------------------------------
 */
class KthMissingPositiveMaster {

    /**
     * ============================================================
     * ✅ APPROACH 1:
     * FIRST index where missing >= k
     * ============================================================
     *
     * 🔥 MINDSET:
     * "Find boundary where missing crosses k"
     *
     * ------------------------------------------------------------
     * LOOP INVARIANT:
     *
     *   low  → region where answer is NOT yet found
     *   high → region where answer MAY exist
     *
     * answerIndex:
     *   stores best candidate seen so far
     *
     * ------------------------------------------------------------
     */
    public static int findKthPositive_V1(int[] arr, int k) {

        // Start of search space
        int low = 0;

        // End of search space
        int high = arr.length - 1;

        /**
         * WHY default = arr.length ?
         *
         * Means:
         *   If we never find missing >= k inside array,
         *   answer lies AFTER the array.
         */
        int answerIndex = arr.length;

        while (low <= high) {

            /**
             * WHY this formula?
             *
             * Prevents overflow vs (low + high)/2
             */
            int mid = low + (high - low) / 2;

            /**
             * 🔥 CORE LINE
             *
             * missing numbers BEFORE index mid
             */
            int missing = arr[mid] - (mid + 1);

            /**
             * CASE 1:
             * missing >= k
             *
             * Means:
             *   We have already crossed kth missing
             *
             * So:
             *   mid is a VALID candidate
             *   but maybe earlier index also works
             *
             * 👉 Move LEFT
             */
            if (missing >= k) {

                // Store candidate
                answerIndex = mid;

                // Try to find smaller index
                high = mid - 1;
            }

            /**
             * CASE 2:
             * missing < k
             *
             * Means:
             *   We haven't reached kth missing yet
             *
             * 👉 Move RIGHT
             */
            else {
                low = mid + 1;
            }
        }

        /**
         * 🔥 FINAL FORMULA
         *
         * answer = k + answerIndex
         *
         * WHY?
         *
         * Before answer:
         *   present numbers = answerIndex
         *   missing numbers = k
         *
         * position = present + missing
         */
        return k + answerIndex;
    }


    /**
     * ============================================================
     * ✅ APPROACH 2:
     * LAST index where missing < k
     * ============================================================
     *
     * 🔥 MINDSET:
     * "Find last safe position before kth missing"
     *
     * ------------------------------------------------------------
     * LOOP INVARIANT:
     *
     *   answerIndex always holds:
     *     last index where missing < k
     *
     * ------------------------------------------------------------
     */
    public static int findKthPositive_V2(int[] arr, int k) {

        int low = 0;
        int high = arr.length - 1;

        /**
         * WHY -1?
         *
         * Means:
         *   No element satisfies missing < k
         *   → kth missing lies BEFORE array
         */
        int answerIndex = -1;

        while (low <= high) {

            int mid = low + (high - low) / 2;

            int missing = arr[mid] - (mid + 1);

            /**
             * CASE 1:
             * missing < k
             *
             * Means:
             *   kth missing NOT reached yet
             *
             * So:
             *   mid is valid
             *   but maybe we can go further right
             */
            if (missing < k) {

                answerIndex = mid;

                low = mid + 1;
            }

            /**
             * CASE 2:
             * missing >= k
             *
             * Means:
             *   kth missing already reached
             *
             * 👉 Move LEFT
             */
            else {
                high = mid - 1;
            }
        }

        /**
         * EDGE CASE:
         *
         * If answerIndex = -1:
         *   kth missing is before arr[0]
         *
         * Example:
         *   arr = [5,6,7], k = 3
         *   missing = [1,2,3]
         *
         * Answer = 3
         */
        if (answerIndex == -1) {
            return k;
        }

        /**
         * Missing count till answerIndex
         */
        int missingAtIndex = arr[answerIndex] - (answerIndex + 1);

        /**
         * Remaining missing numbers needed
         */
        int remaining = k - missingAtIndex;

        /**
         * FINAL STEP:
         *
         * Extend from arr[answerIndex]
         */
        return arr[answerIndex] + remaining;
    }


    /**
     * ============================================================
     * 🧪 DRY RUN (MANDATORY FOR INTERVIEW)
     * ============================================================
     *
     * arr = [2,3,4,7,11], k = 5
     *
     * missing:
     *   [1,1,1,3,6]
     *
     * We want first index where missing >= 5
     *
     * That is index = 4
     *
     * answer = k + index = 5 + 4 = 9
     *
     * ------------------------------------------------------------
     */


    public static void main(String[] args) {

        int[] arr = {2, 3, 4, 7, 11};
        int k = 5;

        System.out.println(findKthPositive_V1(arr, k));
        System.out.println(findKthPositive_V2(arr, k));
    }
}















































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 1539: KTH MISSING POSITIVE NUMBER
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * Given an array `arr` of positive integers sorted in a strictly increasing
 * order, and an integer `k`.
 * Return the `k`-th positive integer that is missing from this array.
 *
 * Example 1: arr = [2, 3, 4, 7, 11], k = 5 -> 9
 *   Explanation: Missing positives are [1, 5, 6, 8, 9, 10, 12, ...]. The 5th is 9.
 * Example 2: arr = [1, 2, 3, 4], k = 2     -> 6
 *   Explanation: Missing positives are [5, 6, 7, ...]. The 2nd is 6.
 *
 * Constraints:
 * - 1 <= arr.length <= 1000
 * - 1 <= arr[i] <= 1000
 * - 1 <= k <= 1000
 * - arr[i] < arr[j] for 1 <= i < j <= arr.length (strictly increasing, positive)
 *
 * Follow-up: Could you solve this problem in less than O(n) complexity?
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Are "positive integers" strictly 1-indexed (`1, 2, 3, ...`), excluding `0`?
 *    -> Prevents an off-by-one shift where `0` is counted as the first missing integer (`arr[i] - i` vs `arr[i] - (i + 1)`).
 * 2. Is `arr` guaranteed to be strictly increasing (no duplicates), or merely non-decreasing?
 *    -> Strict monotonicity (`arr[i] < arr[i+1]`) guarantees that `arr[i] - (i + 1)` accurately counts missing numbers without needing duplicate deduplication.
 * 3. Can `k` exceed the number of gaps *inside* `arr` (i.e., the answer lies past `arr[n - 1]`)?
 *    -> Confirms we must handle trailing missing integers beyond the last element (e.g., `arr = [1, 2, 3, 4], k = 2 -> 6`).
 * 4. Can `arr` be empty (`arr.length == 0`) or null in test cases beyond the stated constraint `1 <= arr.length`?
 *    -> Defensive handling: if `arr` is empty, the `k`-th missing positive integer is trivially `k`.
 * 5. Are `arr[i]` and `k` bounded within standard 32-bit `int` range, or could `k + arr.length` overflow `int`?
 *    -> With constraints `<= 1000`, `int` never overflows; in general unbounded settings, `long` would prevent overflow on `k + idx + 1`.
 * 6. Is `arr` read-only, and are we expected to achieve O(log N) time and O(1) auxiliary space?
 *    -> Directly addresses the follow-up ("less than O(n) complexity") and rules out O(N) auxiliary sets/arrays.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * We want the `k`-th positive integer absent from a strictly increasing array
 * `arr`. The follow-up explicitly asks for sub-linear (< O(N)) runtime, which
 * rules out scanning every element of `arr` or counting candidate integers one
 * by one.
 *
 * --- APPROACH 1: Count Up Candidate Integers One-by-One (Brute Force) ---
 * 0. Idea & Intuition:
 *    Walk through natural positive numbers `candidate = 1, 2, 3, ...` while
 *    tracking a pointer `idx` into `arr`. If `candidate == arr[idx]`, it is
 *    present—advance `idx`. Otherwise, it is missing—decrement `k` until `k == 0`.
 * 1. What I'd naturally try:
 *    A `while (k > 0)` loop incrementing `candidate` from `1` upward and comparing
 *    against `arr[idx]`.
 * 2. Why it works:
 *    Because `arr` is sorted in strictly increasing order, marching `candidate`
 *    and `idx` together in lockstep visits every positive integer in order and
 *    identifies exact absences without needing a HashSet.
 * 3. Why it's too slow/costly:
 *    It steps through *every* integer up to the answer (`N + K` steps). Even
 *    though constraints here are `<= 1000`, if `arr[0] = 10^9` and `k = 10^9`,
 *    this loop runs two billion iterations!
 * 4. What work is being repeated / wasted:
 *    Checking integers one by one inside contiguous runs of present numbers
 *    (e.g., `[1, 2, 3, ..., 1000]`) or huge empty gaps (`[1, 1000000]`).
 * 5. Property/observation that removes the bottleneck:
 *    Every element `arr[i]` that *is* present in `arr` simply pushes the `k`-th
 *    missing integer one slot further to the right!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N + K) — because `candidate` increments once per present element (up to N) and once per missing element (K) until K reaches 0.
 *    Space Complexity: O(1) — because only primitive counters (`candidate`, `idx`, `remaining`) are maintained.
 *
 * --- APPROACH 2: Linear Array Scan / "Shifting `k`" (Intermediate) ---
 * 0. Idea & Intuition:
 *    Start assuming the answer is `k` (which would be true if `arr` were empty).
 *    Scan `arr` from left to right: every time we see an element `num <= currentAnswer`,
 *    that number occupies one of the slots we counted, so it pushes our answer
 *    forward by 1 (`currentAnswer++`). Once `num > currentAnswer`, no remaining
 *    element can affect `currentAnswer`, so we stop!
 *    (Equivalently: at index `i`, `missingBefore = arr[i] - (i + 1)`; find the
 *    first index where `missingBefore >= k`.)
 * 1. What I'd naturally try:
 *    `int answer = k; for (int num : arr) { if (num <= answer) answer++; else break; }`
 * 2. Why it works:
 *    Think of placing `arr`'s elements onto the number line `1, 2, 3, ...`.
 *    Initially, the `k`-th open slot is at position `k`. Each array element at
 *    or before our current target slot fills one slot, shifting the `k`-th open
 *    slot right by 1. Any element strictly greater than the shifted target sits
 *    after it and cannot displace it.
 * 3. Why it's too slow/costly:
 *    When `k` is large (e.g., `k >= arr[N - 1]`), the loop inspects all N
 *    elements of `arr`, which is O(N) — failing the "< O(N)" follow-up.
 * 4. What work is being repeated:
 *    We inspect indices `0, 1, 2, ...` sequentially even though we only care
 *    about the *boundary* where `missingBefore(i) = arr[i] - (i + 1)` crosses `k`.
 * 5. Property/observation that removes the bottleneck:
 *    Because `arr` is strictly increasing (`arr[i+1] >= arr[i] + 1`), the
 *    function `missingBefore(i) = arr[i] - (i + 1)` is monotonically
 *    non-decreasing! Whenever a condition is monotonic over array indices, we
 *    can binary search for the exact transition boundary in O(log N).
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (`arr[N - 1] <= k + N - 1`), the `for` loop iterates over all N elements of `arr`.
 *    Space Complexity: O(1) — because only one primitive integer (`answer`) is stored.
 *
 * --- APPROACH 3: Binary Search on Missing Count with Explicit `answer` (Optimal) ---
 * 0. Idea & Intuition:
 *    At any index `mid`, how many positive integers are missing strictly before
 *    `arr[mid]`?
 *    If nothing were missing, index `mid` (0-based) would hold `mid + 1`.
 *    Because it actually holds `arr[mid]`, exactly `missing = arr[mid] - (mid + 1)`
 *    positive integers are missing to its left.
 *    We want the *rightmost* index `mid` where `missing < k`. If such a `mid`
 *    exists, the `k`-th missing number sits right after `arr[mid]`:
 *        `arr[mid] + (k - missing) = arr[mid] + k - (arr[mid] - mid - 1) = k + mid + 1`.
 *    If *no* index has `missing < k` (even `arr[0]` already has `>= k` missing
 *    numbers before it), the answer is simply `k`!
 * 1. What I'd naturally try:
 *    Initialize `int answer = k;` (the default when all `k` missing numbers precede
 *    `arr[0]`). Run binary search over `[0, n - 1]`: whenever `arr[mid] - (mid + 1) < k`,
 *    update `answer = k + mid + 1` and search right (`low = mid + 1`) to see if
 *    a later index still has `< k` missing numbers before it; otherwise search left
 *    (`high = mid - 1`). Return `answer`.
 * 2. Why it works:
 *    `missing(i) = arr[i] - (i + 1)` is non-decreasing. Every time we find
 *    `missing(mid) < k`, `mid` is a valid anchor, so `k + mid + 1` is our best
 *    candidate so far, and moving `low = mid + 1` searches for an even larger
 *    valid anchor. When the loop terminates, `answer` holds the exact result
 *    for the rightmost valid anchor—or `k` if no anchor had `missing < k`.
 * 3. Why it's fast/lean enough:
 *    Cuts the search range in half on every step: for `N = 1000`, it takes at
 *    most 10 iterations, and for `N = 10^9`, at most 30 iterations, with zero
 *    extra memory.
 * 4. What work is being repeated:
 *    None—each comparison eliminates half of the remaining indices.
 * 5. Final Cost:
 *    Time Complexity: O(log N) — because binary search halves the index range `[0, N - 1]` on every iteration (`ceil(log2(N + 1))` steps), beating O(N).
 *    Space Complexity: O(1) — because only fixed primitive `int` variables (`low`, `high`, `mid`, `missing`, `answer`) are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Binary Search with explicit `answer = k`).
 *    Why: It directly answers the follow-up in O(log N) time and O(1) space,
 *    avoids post-loop `low`/`high` boundary arithmetic (`low + k` vs `high + 1 + k`)
 *    by maintaining an explicit `answer` variable initialized to `k`, and takes
 *    ~15 lines of crystal-clear code.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - All `k` missing integers lie BEFORE `arr[0]`:
 *   e.g., `arr = [5, 6, 7], k = 2` -> `missing(0) = 4 >= 2` -> `answer` stays `2` -> returns `2`.
 * - All `k` missing integers lie AFTER `arr[n - 1]` (no internal gaps):
 *   e.g., `arr = [1, 2, 3, 4], k = 2` -> `missing(3) = 0 < 2` -> `answer = 2 + 3 + 1 = 6` -> returns `6`.
 * - Single-element array where `k`-th missing is before `arr[0]`:
 *   e.g., `arr = [2], k = 1` -> `missing(0) = 1 >= 1` -> returns `1`.
 * - Single-element array where `k`-th missing is after `arr[0]`:
 *   e.g., `arr = [2], k = 2` -> `missing(0) = 1 < 2` -> `answer = 2 + 0 + 1 = 3` -> returns `3`.
 * - `k`-th missing lands immediately before an array element (`missing(mid) == k` at right boundary):
 *   e.g., `arr = [2, 3, 4, 7, 11], k = 3` -> `missing(2) = 1 < 3` (`answer = 6`), `missing(3) = 3 >= 3` -> returns `6`.
 * - `k = 1` when `arr[0] == 1` vs `arr[0] > 1`:
 *   e.g., `arr = [1, 3], k = 1` -> returns `2`; `arr = [2, 3], k = 1` -> returns `1`.
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "At index `i`, how many positive numbers *should* be to the left
 * of `arr[i]`, and how many are *actually* there?"
 * Correctness intuition: In a complete list `[1, 2, 3, ...]`, the value at
 * 0-based index `i` is `i + 1`. Because `arr` is strictly increasing, every
 * missing positive integer `< arr[i]` pushes `arr[i]` rightward by 1 position.
 * Therefore, `arr[i] - (i + 1)` is the *exact* count of missing positive
 * integers smaller than `arr[i]`, and it never decreases as `i` grows.
 *
 * VISUAL EXAMPLE (ASCII Diagram on `arr = [2, 3, 4, 7, 11]`, `k = 5`):
 *
 *   Index (i):          0    1    2    3     4
 *   Actual arr[i]:    [ 2,   3,   4,   7,   11 ]
 *   Expected (i+1):   [ 1,   2,   3,   4,    5 ]
 *   Missing before:   [ 1,   1,   1,   3,    6 ]   <-- monotonic!
 *                                      ^     ^
 *                         last index < 5     first index >= 5
 *
 *   At i = 3: `arr[3] = 7`, and 3 positives (`1, 5, 6`) are missing before 7.
 *   We need the 5th missing positive, which is `5 - 3 = 2` missing steps past 7:
 *     7 -> (8 is 4th missing) -> (9 is 5th missing) => 7 + (5 - 3) = 9 = k + 3 + 1.
 *
 * DRY RUN (Optimal Binary Search on `arr = [2, 3, 4, 7, 11]`, `k = 5`):
 *   | Iter | low | high | mid | arr[mid] | missing = arr[mid]-(mid+1) | Condition (`missing < 5`) | answer (= k+mid+1) |
 *   |------|-----|------|-----|----------|----------------------------|---------------------------|--------------------|
 *   | init |  0  |  4   |  -  |    -     |             -              | Initialize `answer = k`   |         5          |
 *   |  1   |  0  |  4   |  2  |    4     | `4 - 3 = 1`                | `1 < 5` (true) -> `low=3` | `5 + 2 + 1 = 8`    |
 *   |  2   |  3  |  4   |  3  |    7     | `7 - 4 = 3`                | `3 < 5` (true) -> `low=4` | `5 + 3 + 1 = 9`    |
 *   |  3   |  4  |  4   |  4  |   11     | `11 - 5 = 6`               | `6 < 5` (false)-> `high=3`|         9          |
 *   | end  |  4  |  3   |  -  |    -     |             -              | `low > high` -> return    |         9          |
 *
 *   Edge Case Dry Run (`arr = [5, 6, 7]`, `k = 2` — all missing precede `arr[0]`):
 *   | Iter | low | high | mid | arr[mid] | missing = arr[mid]-(mid+1) | Condition (`missing < 2`) | answer |
 *   |------|-----|------|-----|----------|----------------------------|---------------------------|--------|
 *   | init |  0  |  2   |  -  |    -     |             -              | Initialize `answer = k`   |   2    |
 *   |  1   |  0  |  2   |  1  |    6     | `6 - 2 = 4`                | `4 < 2` (false)-> `high=0`|   2    |
 *   |  2   |  0  |  0   |  0  |    5     | `5 - 1 = 4`                | `4 < 2` (false)-> `high=-1`|  2    |
 *   | end  |  0  | -1   |  -  |    -     |             -              | `low > high` -> return    |   2    |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Confusing `arr[mid] - mid` with `arr[mid] - (mid + 1)`:
 *    - `arr` is 0-indexed while positive integers start at `1`. At `mid = 0` with `arr[0] = 1`, `1 - 0 = 1` would wrongly claim 1 positive number is missing before `1`! Always subtract `(mid + 1)`.
 * 2. Returning `low + k` vs `high + k` without understanding why:
 *    - Memorizing `return low + k;` breaks if you slightly alter loop bounds (`high = n` vs `high = n - 1`). Initializing `int answer = k;` and updating `answer = k + mid + 1;` whenever `missing < k` is self-proving and immune to loop-bound bugs.
 * 3. Using `Arrays.binarySearch(arr, k)`:
 *    - Searching for the *value* `k` in `arr` doesn't work because `k` is a *count* of missing items, not a target value in `arr`.
 *
 * PATTERN RECOGNITION:
 * - "When you have a strictly increasing array and need to find the `k`-th missing element, think **Binary Search on the Derived Monotonic Function `missing(i) = arr[i] - (i + 1)`**."
 * - Transfers directly to:
 *   1. LeetCode 1060: Missing Element in Sorted Array (same formula, except missing numbers start from `arr[0]` instead of `1`: `missing(i) = arr[i] - arr[0] - i`).
 *   2. Any sorted-array problem where a predicate on `(arr[i], i)` is monotonic even though `arr[i]` itself isn't the search target.
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "A straightforward approach is to start `answer = k` and walk through `arr`,
 * incrementing `answer` every time we see an element `<= answer`, which takes
 * O(N) time. To get below O(N), notice that at any 0-based index `i`, if no
 * positive integers were missing, `arr[i]` would be `i + 1`. So the exact number
 * of missing positive integers before `arr[i]` is `arr[i] - (i + 1)`. Because
 * `arr` is strictly increasing, this missing count is monotonically non-decreasing.
 * I can initialize an explicit `answer` variable to `k`—which covers the case
 * where even `arr[0]` has at least `k` missing numbers before it—and run binary
 * search to find the rightmost index `mid` where `arr[mid] - (mid + 1) < k`.
 * Whenever that holds, I update `answer = k + mid + 1` and search the right half;
 * otherwise I search the left half. That gives us O(log N) time and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * ----------------------------------------------------------------------------
 * Q1: What if missing integers start from `arr[0]` instead of `1` (LeetCode 1060)?
 * A1: Replace `missing = arr[mid] - (mid + 1)` with `missing = arr[mid] - arr[0] - mid`,
 *     and initialize `answer = arr[0] + k`. When `missing < k`, update
 *     `answer = arr[0] + k + mid` and move `low = mid + 1`. Still O(log N) time, O(1) space.
 *
 * Q2: What if `arr` is sorted in non-decreasing order (duplicates ARE allowed)?
 * A2: `arr[i] - (i + 1)` breaks when duplicates exist because duplicates don't
 *     advance the distinct positive count. You would either deduplicate first in
 *     O(N) or use a linear scan skipping duplicates (`if (num == prev) continue;`),
 *     making sub-linear O(log N) impossible in the worst case (e.g., all elements identical).
 *
 * Q3: What if `arr` is immutable and we receive `Q` queries with different `k` values?
 * A3: Each query runs our exact binary search independently in O(log N) time and
 *     O(1) extra space—total O(Q log N) time with zero preprocessing overhead.
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class KthMissingPositiveNumber {

    /**
     * APPROACH 1: Candidate Counting (Brute Force)
     *
     * Time Complexity:  O(N + K) — increments `candidate` once for every present element
     *                   encountered (up to N) and once for every missing positive (K).
     * Space Complexity: O(1) — uses only primitive counters (`candidate`, `idx`, `missingCount`).
     */
    public static int findKthPositiveBruteForce(int[] arr, int k) {
        int candidate = 1;
        int idx = 0;
        int missingCount = 0;

        while (true) {
            if (idx < arr.length && arr[idx] == candidate) {
                // `candidate` exists in `arr`, so consume this array element and move on.
                idx++;
            } else {
                // `candidate` is absent from `arr`, so it counts as a missing positive.
                missingCount++;
                if (missingCount == k) {
                    return candidate;
                }
            }
            candidate++;
        }
    }

    /**
     * APPROACH 2: Linear Scan / Shifting `k` (Intermediate)
     *
     * Time Complexity:  O(N) — in the worst case (`arr[N - 1] <= k + N - 1`), inspects all N elements.
     * Space Complexity: O(1) — stores only a single `int answer`.
     */
    public static int findKthPositiveLinear(int[] arr, int k) {
        // Start with `k`: if every number in `arr` is > k, none of them shift the k-th missing number.
        // Concrete example: arr = [2, 3, 4, 7, 11], k = 5 -> answer shifts 5 -> 6 (at 2) -> 7 (at 3) -> 8 (at 4) -> 9 (at 7), then stops at 11.
        int answer = k;

        for (int num : arr) {
            if (num <= answer) {
                // `num` occupies one of the positive slots <= `answer`, pushing the k-th missing slot right by 1.
                answer++;
            } else {
                // Because `arr` is strictly increasing, all subsequent elements are also > `answer`.
                break;
            }
        }

        return answer;
    }

    /**
     * APPROACH 3: Binary Search on Missing Count with Explicit `answer` (Optimal)
     *
     * Step-by-step Complexity:
     * - Initialization: O(1) time, O(1) space.
     * - Binary Search Loop: O(log N) iterations; each iteration performs O(1) arithmetic.
     *
     * Total Time Complexity:  O(log N) — halves the search window `[0, N - 1]` on every step (~10 steps for N = 1000).
     * Total Space Complexity: O(1) — uses only fixed primitive `int` variables (`low`, `high`, `mid`, `missingBefore`, `answer`).
     */
    public static int findKthPositiveOptimal(int[] arr, int k) {
        if (arr == null || arr.length == 0) {
            return k;
        }

        int low = 0;
        int high = arr.length - 1;

        // Explicit `answer` variable initialized to `k`:
        // Handles the edge case where even `arr[0]` already has >= k missing numbers before it
        // (e.g., arr = [5, 6, 7], k = 2 -> loop never enters `missingBefore < k`, returns 2).
        int answer = k;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // At 0-based index `mid`, positive integers 1..(mid + 1) would sit here if nothing were missing.
            // Thus `arr[mid] - (mid + 1)` is the exact count of missing positives strictly before `arr[mid]`.
            int missingBefore = arr[mid] - (mid + 1);

            if (missingBefore < k) {
                // `mid` has fewer than `k` missing numbers before it, so the k-th missing number lies AFTER `arr[mid]`.
                // Remaining missing steps needed after `arr[mid]` = `k - missingBefore`.
                // `arr[mid] + (k - (arr[mid] - (mid + 1)))` simplifies cleanly to `k + mid + 1`.
                answer = k + mid + 1;

                // Keep searching right to see if a later index also satisfies `missingBefore < k`.
                low = mid + 1;
            } else {
                // `mid` already has at least `k` missing numbers before it, so the k-th missing lies strictly left of `arr[mid]`.
                high = mid - 1;
            }
        }

        return answer;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] arr, int k, int expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Standard gaps", new int[]{2, 3, 4, 7, 11}, 5, 9),
            new TestCase("Example 2: No internal gaps", new int[]{1, 2, 3, 4}, 2, 6),
            new TestCase("Edge: All k missing before arr[0]", new int[]{5, 6, 7}, 2, 2),
            new TestCase("Edge: Single element (missing before)", new int[]{2}, 1, 1),
            new TestCase("Edge: Single element (missing after)", new int[]{2}, 2, 3),
            new TestCase("Edge: Lands right before element", new int[]{2, 3, 4, 7, 11}, 3, 6),
            new TestCase("Edge: k = 1 with arr[0] = 1", new int[]{1, 3, 5}, 1, 2),
            new TestCase("Edge: k = 1 with arr[0] > 1", new int[]{3, 4, 5}, 1, 1),
            new TestCase("Edge: Max constraint bounds", new int[]{1000}, 1000, 1001)
        );

        System.out.println("Running cross-checks across Brute Force, Linear Scan, and Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            int resBrute = findKthPositiveBruteForce(tc.arr(), tc.k());
            int resLinear = findKthPositiveLinear(tc.arr(), tc.k());
            int resOptimal = findKthPositiveOptimal(tc.arr(), tc.k());

            boolean passed = (resBrute == tc.expected())
                          && (resLinear == tc.expected())
                          && (resOptimal == tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + tc.expected()
                    + ", got brute=" + resBrute
                    + ", linear=" + resLinear
                    + ", optimal=" + resOptimal
                );
            }

            System.out.printf("PASS | %-38s | arr=%-18s k=%-4d -> %d%n",
                tc.name(), Arrays.toString(tc.arr()), tc.k(), resOptimal);
        }

        System.out.println("\nAll " + testCases.size() + " test cases passed across all 3 approaches!");
    }
}

/*
 * ----------------------------------------------------------------------------
 * 7. SUMMARY
 * ----------------------------------------------------------------------------
 * - Core Pattern:
 *   Binary Search on a Derived Monotonic Quantity (`missingBefore(i) = arr[i] - (i + 1)`)
 *   using an explicit `answer` variable.
 *
 * - Key Observation:
 *   In a 0-indexed strictly increasing array of positive integers, `arr[i] - (i + 1)`
 *   counts the exact number of positive integers missing before `arr[i]`. Finding
 *   the rightmost index `mid` where `missingBefore(mid) < k` directly yields the
 *   answer `arr[mid] + (k - missingBefore(mid)) = k + mid + 1`.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY `arr[i] - (i + 1)` equals the missing count before `arr[i]`
 *     and why `arr[mid] + (k - missingBefore)` simplifies to `k + mid + 1`.
 *   * Memorize initializing `int answer = k;` so the "all missing numbers precede
 *     `arr[0]`" case works automatically without post-loop `if` checks.
 *
 * - Most Common Trap:
 *   Using `arr[mid] - mid` instead of `arr[mid] - (mid + 1)` (forgetting that
 *   positive numbers start at `1` while array indices start at `0`).
 *
 * - One-Line Mental Trigger:
 *   "Strictly increasing positive array + k-th missing -> `missing = arr[mid] - (mid + 1)`;
 *   while `missing < k`, save `answer = k + mid + 1` and push right."
 * ============================================================================
 */

