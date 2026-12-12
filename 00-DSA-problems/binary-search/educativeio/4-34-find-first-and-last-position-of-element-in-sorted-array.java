import java.util.*;

/**
 * Problem: Find First and Last Position of Element in Sorted Array
 *
 * Idea:
 *  - Run Binary Search twice:
 *      1. Find first occurrence (left boundary)
 *      2. Find last occurrence (right boundary)
 *
 * WHY IT WORKS?
 *  - Array is sorted → duplicates are adjacent
 *  - Binary search helps us shrink towards boundaries
 *
 * IMPORTANT (Interview Tip):
 *  - Do NOT return immediately when target found
 *  - Instead, update answer and continue searching
 *
 * Time Complexity: O(log n)
 * Space Complexity: O(1)
 */
class FirstLastPosition {

    public static void main(String[] args) {
        int[] nums = {5, 7, 7, 8, 8, 10};
        int target = 8;

        int[] result = searchRange(nums, target);
        System.out.println(Arrays.toString(result)); // [3, 4]
    }

    public static int[] searchRange(int[] nums, int target) {

        int first = findFirst(nums, target);
        int last = findLast(nums, target);

        return new int[]{first, last};
    }

    /**
     * Find FIRST occurrence of target
     *
     * Idea:
     *  - If nums[mid] == target:
     *      → store answer
     *      → move LEFT to find earlier occurrence
     */
    private static int findFirst(int[] nums, int target) {

        int low = 0, high = nums.length - 1;
        int answer = -1; // IMPORTANT: explicit answer variable (your preferred style)

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                answer = mid;      // store possible answer
                high = mid - 1;   // move left to find earlier occurrence
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return answer;
    }

    /**
     * Find LAST occurrence of target
     *
     * Idea:
     *  - If nums[mid] == target:
     *      → store answer
     *      → move RIGHT to find later occurrence
     */
    private static int findLast(int[] nums, int target) {

        int low = 0, high = nums.length - 1;
        int answer = -1; // explicit answer variable

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                answer = mid;     // store possible answer
                low = mid + 1;   // move right to find later occurrence
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return answer;
    }
}









































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 34: FIND FIRST AND LAST POSITION OF ELEMENT IN SORTED ARRAY
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * Given an array of integers `nums` sorted in non-decreasing order, find the
 * starting and ending position of a given `target` value.
 * If `target` is not found in the array, return `[-1, -1]`.
 * You must write an algorithm with O(log n) runtime complexity.
 *
 * Example 1: nums = [5, 7, 7, 8, 8, 10], target = 8  -> [3, 4]
 * Example 2: nums = [5, 7, 7, 8, 8, 10], target = 6  -> [-1, -1]
 * Example 3: nums = [], target = 0                   -> [-1, -1]
 *
 * Constraints:
 * - 0 <= nums.length <= 10^5
 * - -10^9 <= nums[i] <= 10^9
 * - `nums` is a non-decreasing array (sorted, duplicates allowed).
 * - -10^9 <= target <= 10^9
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Can the array be empty (`nums.length == 0`) or null?
 *    -> Prevents NullPointerException / out-of-bounds access on `nums[0]`; tells us to handle length 0 immediately by returning `[-1, -1]`.
 * 2. Are duplicate values allowed, and can the entire array consist of `target`?
 *    -> Confirms why standard binary search (which stops at *any* match) isn't enough and exposes the O(N) worst-case trap of linear expansion.
 * 3. What should be returned when `target` appears only once in the array?
 *    -> Clarifies whether `[idx, idx]` is expected (both start and end equal that single index) rather than `[idx, -1]`.
 * 4. Is "non-decreasing" strictly ascending or ascending with equal neighbors?
 *    -> Non-decreasing (`nums[i] <= nums[i+1]`) explicitly permits contiguous blocks of identical values, which defines our target range.
 * 5. Are 0-based indices expected in the returned 2-element array?
 *    -> Avoids off-by-one discrepancies in output format (`[3, 4]` vs 1-based `[4, 5]`).
 * 6. Can `nums` be modified, or should it be treated as read-only?
 *    -> Confirms we must not mutate `nums` (e.g., sentinel injection) and should stick to O(1) read-only index pointers.
 * 7. Will this function be called once per array, or will there be many queries on the same static array?
 *    -> A single query favors direct O(log N) binary search with O(1) space; millions of queries on a static array might justify precomputing a HashMap<Integer, int[]> in O(N) for O(1) lookups.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * Because `nums` is sorted in non-decreasing order, all occurrences of `target`
 * are guaranteed to sit in one contiguous block `[firstIdx ... lastIdx]`.
 * The binding constraint is the explicit requirement for O(log N) runtime,
 * which immediately rules out touching every element (O(N)) when N = 10^5.
 *
 * --- APPROACH 1: Linear Scan (Brute Force) ---
 * 0. Idea & Intuition:
 *    Walk from left to right. The first time we see `target`, record `first`.
 *    Keep updating `last` every time we see `target` again (or scan from the
 *    back for `last`).
 * 1. What I'd naturally try:
 *    A single `for` loop from `i = 0` to `n - 1` tracking `first` and `last`.
 * 2. Why it works:
 *    Visiting every index guarantees we never miss the earliest or latest match.
 * 3. Why it's too slow/costly:
 *    It completely ignores the "sorted" property of `nums` and violates the
 *    O(log N) requirement. On N = 10^5 elements where `target` is near the
 *    end (or absent), it performs 100,000 comparisons instead of ~17.
 * 4. What work is being repeated / wasted:
 *    Checking elements one by one when knowing `nums[mid] < target` already
 *    proves that *every* element to the left of `mid` is also `< target`.
 * 5. Property/observation that removes the bottleneck:
 *    Monotonicity (`nums[i] <= nums[i+1]`): comparing `target` against the
 *    middle element lets us discard half of the remaining candidates at once.
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (target absent or at index N-1), the loop inspects all N elements once.
 *    Space Complexity: O(1) — because only two integer index variables (`first`, `last`) and the 2-element output array are allocated.
 *
 * --- APPROACH 2: Standard Binary Search + Two-Pointer Outward Expansion ---
 * 0. Idea & Intuition:
 *    Use standard binary search to land on *any* index `idx` where
 *    `nums[idx] == target`, then walk `left--` and `right++` linearly until
 *    the values stop equaling `target`.
 * 1. What I'd naturally try:
 *    Write vanilla binary search (`if (nums[mid] == target) break;`) and then
 *    expand outward with two `while` loops.
 * 2. Why it works:
 *    Since `nums` is sorted, all duplicates of `target` are adjacent to `idx`,
 *    so walking left and right until a boundary is hit finds the exact edges.
 * 3. Why it's too slow/costly:
 *    If `target` occurs K times, expansion takes O(K) steps. When almost the
 *    entire array is `target` (e.g., `[8, 8, 8, ..., 8]`), K = N, degrading
 *    runtime back to O(N)!
 * 4. What work is being repeated:
 *    After landing on `mid`, walking left one step at a time (`mid-1, mid-2...`)
 *    ignores that the subarray `[low ... mid - 1]` is *also* sorted!
 * 5. Property/observation that removes the bottleneck:
 *    We don't have to stop binary search when `nums[mid] == target`!
 *    If we see `nums[mid] == target`, we can save `mid` as a candidate answer
 *    and *keep binary searching* the left half to see if an even earlier
 *    occurrence exists (and symmetrically on the right half for the last).
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(log N + K) worst-case O(N) — because finding any match takes O(log N), while outward expansion walks across all K duplicate elements (K = N when all elements equal target).
 *    Space Complexity: O(1) — because only constant-space index pointers (`low`, `high`, `mid`, `left`, `right`) are used.
 *
 * --- APPROACH 3: Two Focused Binary Searches with Explicit `answer` Variable (Optimal) ---
 * 0. Idea & Intuition:
 *    Split the problem into two clean, independent questions:
 *    (a) "What is the leftmost index `i` where `nums[i] == target`?"
 *    (b) "What is the rightmost index `i` where `nums[i] == target`?"
 *    Run binary search twice—once biased left, once biased right—recording
 *    `answer = mid` whenever `nums[mid] == target` instead of returning early.
 * 1. What I'd naturally try:
 *    Write a helper `findBound(nums, target, findFirst)` that maintains an
 *    explicit `int answer = -1` variable. When `nums[mid] == target`, store
 *    `answer = mid` and shrink the search space toward the desired edge
 *    (`high = mid - 1` for first; `low = mid + 1` for last).
 * 2. Why it works:
 *    Every time `nums[mid] == target`, `mid` is a valid occurrence, so we
 *    record it in `answer`. Moving `high = mid - 1` discards `mid` and
 *    everything to its right, guaranteeing any future match found in the
 *    remaining window has a strictly smaller index. When `low > high`, `answer`
 *    holds the leftmost match (or `-1` if no match was ever seen). Symmetric
 *    logic holds for `low = mid + 1`.
 * 3. Why it's fast/lean enough:
 *    Even if all 100,000 elements equal `target`, each binary search cuts the
 *    window in half every iteration (~17 steps each = ~34 steps total), with
 *    zero auxiliary memory.
 * 4. What work is being repeated:
 *    None asymptotically—at most one tiny micro-optimization is skipping the
 *    second binary search if the first binary search returns `-1` (if there
 *    is no first position, there cannot be a last position).
 * 5. Practical implementation note (Iterative vs Recursive):
 *    Both give O(log N) time, but iterative binary search uses O(1) space
 *    whereas recursive binary search uses O(log N) call-stack frames. Always
 *    prefer iterative here.
 * 6. Final Cost:
 *    Time Complexity: O(log N) — because we execute at most two standard binary searches over length N, halving the search interval `[low, high]` on every iteration (`2 * ceil(log2(N + 1))` steps).
 *    Space Complexity: O(1) — because only a fixed set of primitive `int` variables (`low`, `high`, `mid`, `answer`) and the 2-element result array are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Two iterative binary searches via a unified `findBound` helper
 *    with an explicit `answer` variable).
 *    Why: It meets the strict O(log N) worst-case constraint even on all-duplicate
 *    inputs, uses O(1) space, avoids duplicate code bugs by sharing one loop,
 *    and maintaining an explicit `answer` variable completely eliminates the
 *    classic `low` vs `high` post-loop confusion under interview pressure.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - Empty array: `nums = []`, `target = 0` -> must immediately return `[-1, -1]` without indexing out of bounds.
 * - Single-element array (match): `nums = [8]`, `target = 8` -> returns `[0, 0]`.
 * - Single-element array (no match): `nums = [8]`, `target = 5` -> returns `[-1, -1]`.
 * - All elements equal `target`: `nums = [8, 8, 8, 8, 8]`, `target = 8` -> returns `[0, 4]` (exposes O(N) degradation in hybrid expansion).
 * - Target smaller than minimum element: `nums = [5, 7, 8]`, `target = 2` -> `answer` never updated, returns `[-1, -1]`.
 * - Target larger than maximum element: `nums = [5, 7, 8]`, `target = 12` -> `answer` never updated, returns `[-1, -1]`.
 * - Target strictly between existing values: `nums = [5, 7, 7, 8, 8, 10]`, `target = 6` -> binary search narrows to empty window without ever hitting `nums[mid] == target`, returns `[-1, -1]`.
 * - Target appears exactly once in middle: `nums = [5, 7, 8, 10]`, `target = 8` -> returns `[2, 2]`.
 * - Boundary index values (`-10^9` and `10^9`) & large `N` (`10^5`): `low + (high - low) / 2` avoids integer overflow (good habit even though `N <= 10^5`).
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "When `nums[mid] == target`, why do I stop searching—and what
 * happens if I instead record `mid` as my best-so-far answer and keep cutting
 * the array toward the boundary I care about?"
 * Correctness intuition: Because `nums` is sorted, if `nums[mid] == target`
 * and we search for the *first* occurrence, nothing at index `> mid` can ever
 * be the first occurrence. Recording `answer = mid` and setting `high = mid - 1`
 * preserves the invariant that `answer` is always the smallest index equal to
 * `target` seen so far, while `[low, high]` contains every remaining index
 * strictly smaller than `answer` that could possibly equal `target`.
 *
 * VISUAL EXAMPLE (ASCII Diagram on `nums = [5, 7, 7, 8, 8, 10]`, `target = 8`):
 *
 *   Index:     0     1     2     3     4     5
 *   Value:   [ 5,    7,    7,    8,    8,   10 ]
 *                                ^     ^
 *                            first=3  last=4
 *
 *   Pass 1 (Find First):
 *     [5, 7, 7, 8, 8, 10]   low=0, high=5 -> mid=2 (val=7 < 8) -> move right: low=3
 *              [8, 8, 10]   low=3, high=5 -> mid=4 (val=8 == 8) -> answer=4, keep searching left! high=3
 *              [8]          low=3, high=3 -> mid=3 (val=8 == 8) -> answer=3, keep searching left! high=2
 *     low=3 > high=2 -> loop ends -> first = 3
 *
 *   Why Approach 2 (Expand Outward) Fails Complexity on All-Duplicates:
 *     Index:   0   1   2   3   4   5   6   7
 *     Value: [ 8,  8,  8,  8,  8,  8,  8,  8 ], target = 8
 *                      ^
 *               mid=3 lands here in 1 step,
 *               then walks <-- 3 steps left and 4 steps right --> O(N) work!
 *
 * DRY RUN (Optimal Approach on `nums = [5, 7, 7, 8, 8, 10]`, `target = 8`):
 *
 *   Search 1: `findBound(nums, 8, findFirst = true)`
 *   | Iter | low | high | mid | nums[mid] | Action                                       | answer |
 *   |------|-----|------|-----|-----------|----------------------------------------------|--------|
 *   | init |  0  |  5   |  -  |     -     | Initialize window `[0, 5]`, `answer = -1`    |   -1   |
 *   |  1   |  0  |  5   |  2  |     7     | `7 < 8` -> target is right -> `low = 3`      |   -1   |
 *   |  2   |  3  |  5   |  4  |     8     | `8 == 8` -> save `answer = 4`, `high = 3`    |    4   |
 *   |  3   |  3  |  3   |  3  |     8     | `8 == 8` -> save `answer = 3`, `high = 2`    |    3   |
 *   | end  |  3  |  2   |  -  |     -     | `low > high` -> terminate, return `3`        |    3   |
 *
 *   Search 2: `findBound(nums, 8, findFirst = false)`
 *   | Iter | low | high | mid | nums[mid] | Action                                       | answer |
 *   |------|-----|------|-----|-----------|----------------------------------------------|--------|
 *   | init |  0  |  5   |  -  |     -     | Initialize window `[0, 5]`, `answer = -1`    |   -1   |
 *   |  1   |  0  |  5   |  2  |     7     | `7 < 8` -> target is right -> `low = 3`      |   -1   |
 *   |  2   |  3  |  5   |  4  |     8     | `8 == 8` -> save `answer = 4`, `low = 5`     |    4   |
 *   |  3   |  5  |  5   |  5  |    10     | `10 > 8` -> target is left -> `high = 4`     |    4   |
 *   | end  |  5  |  4   |  -  |     -     | `low > high` -> terminate, return `4`        |    4   |
 *   Result: `[3, 4]`.
 *
 *   Edge Case Dry Run (`nums = [5, 7, 7, 8, 8, 10]`, `target = 6` — absent):
 *   | Iter | low | high | mid | nums[mid] | Action                                       | answer |
 *   |------|-----|------|-----|-----------|----------------------------------------------|--------|
 *   |  1   |  0  |  5   |  2  |     7     | `7 > 6` -> target is left -> `high = 1`      |   -1   |
 *   |  2   |  0  |  1   |  0  |     5     | `5 < 6` -> target is right -> `low = 1`      |   -1   |
 *   |  3   |  1  |  1   |  1  |     7     | `7 > 6` -> target is left -> `high = 0`      |   -1   |
 *   | end  |  1  |  0   |  -  |     -     | `low > high` -> `answer` stayed `-1` -> `[-1,-1]`| -1 |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Returning `low` or `high` directly at loop termination:
 *    - Tempting because "lower bound" templates often return `low`.
 *    - Why it fails: If `target` is greater than all elements (`nums=[1,2]`, `target=5`), `low` ends up equal to `nums.length` (`2`), requiring extra post-loop bounds and equality checks (`if (low == n || nums[low] != target)`). Keeping an explicit `answer = -1` variable avoids all post-loop boundary bugs.
 * 2. Infinite loop when using `low = mid` without upper-mid rounding:
 *    - If you write `low = mid` with `mid = low + (high - low) / 2`, then when `low = 3, high = 4`, `mid` evaluates to `3`, so `low = mid` makes zero progress forever!
 *    - Fix: Always shrink strictly (`low = mid + 1` or `high = mid - 1`) and store `mid` in `answer` before discarding `mid`.
 * 3. Stopping as soon as `nums[mid] == target` and expanding linearly:
 *    - Looks O(log N) on small examples with 2 duplicates, silently degrades to O(N) on arrays of identical elements.
 * 4. Integer overflow in `(low + high) / 2`:
 *    - Always compute `low + (high - low) / 2` as muscle memory for large arrays.
 *
 * PATTERN RECOGNITION:
 * - "When you see a sorted array with duplicates and need the first/last occurrence, boundary, or count of a value, think **Binary Search on Answer with Candidate Tracking (`answer = mid` + keep shrinking)**."
 * - Transfers directly to:
 *   1. LeetCode 278: First Bad Version (find leftmost `true` in `[false, ..., false, true, ..., true]`).
 *   2. LeetCode 35 / `lower_bound` & `upper_bound`: Search Insert Position / floor & ceiling in sorted arrays.
 *   3. Binary Search on Answer Space (e.g., LeetCode 875 Koko Eating Bananas, LeetCode 1011 Capacity To Ship Packages): find minimum valid capacity by saving `answer = mid` and setting `high = mid - 1`.
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "Since `nums` is sorted in non-decreasing order, all occurrences of `target` form
 * one contiguous subarray. A linear scan takes O(N), and finding any match via
 * binary search and expanding outward linearly can still degrade to O(N) if the
 * whole array is filled with `target`. Instead, I'll run two binary searches:
 * one to find the leftmost index of `target`, and one to find the rightmost index.
 * In both searches, whenever `nums[mid] == target`, I won't stop—I'll record
 * `mid` in an explicit `answer` variable initialized to `-1`, and then keep
 * narrowing the search window to the left (`high = mid - 1`) for the first
 * position, or to the right (`low = mid + 1`) for the last position. If the first
 * search returns `-1`, I can immediately return `[-1, -1]` without running the
 * second search. Running two binary searches over N elements gives us O(log N)
 * time and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * ----------------------------------------------------------------------------
 * Q1: How would you find the total number of occurrences of `target` in `nums`?
 * A1: Call our `searchRangeOptimal(nums, target)` to get `[first, last]`. If
 *     `first == -1`, return `0`; otherwise return `last - first + 1`. Still
 *     O(log N) time and O(1) space.
 *
 * Q2: What if `nums` is an infinite sorted stream/array where `nums.length` is unknown?
 * A2: First find a finite upper bound by exponential doubling: start with `low = 0`,
 *     `high = 1`, and while `get(high) < target`, set `low = high` and `high *= 2`.
 *     Once `get(high) >= target`, run our exact same two binary searches inside
 *     `[low, high]`. Time remains O(log P) where P is the target's position.
 *
 * Q3: What if the sorted array was rotated at an unknown pivot (and may have duplicates)?
 * A3: We lose global monotonicity. Without duplicates (LeetCode 33), we can still
 *     determine which half is sorted in O(log N). With duplicates (LeetCode 81),
 *     `nums[low] == nums[mid] == nums[high]` forces `low++` and `high--`, making
 *     worst-case time O(N).
 *
 * Q4: What if the array is static, fits in memory, and we must answer Q = 10^6 queries?
 * A4: Precompute a `HashMap<Integer, int[]>` mapping each distinct value to its
 *     `[first, last]` pair in one O(N) pass, answering each query in O(1) time
 *     (total O(N + Q) time, O(U) space where U is unique values).
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class FindFirstAndLastPosition {

    /**
     * APPROACH 1: Linear Scan (Brute Force)
     *
     * Time Complexity:  O(N) — scans every element from index 0 to N - 1 once.
     * Space Complexity: O(1) — uses only two integer pointers (`first`, `last`) and the 2-element result array.
     */
    public static int[] searchRangeLinear(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return new int[]{-1, -1};
        }

        // e.g., for nums = [5, 7, 7, 8, 8, 10], target = 8 -> first becomes 3, last becomes 4
        int first = -1;
        int last = -1;

        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) {
                // Only lock in `first` on the very first match we encounter.
                if (first == -1) {
                    first = i;
                }
                // Keep updating `last` on every subsequent match until the block ends.
                last = i;
            } else if (nums[i] > target) {
                // Minor pruning: since `nums` is sorted, no later index can equal `target`.
                break;
            }
        }

        return new int[]{first, last};
    }

    /**
     * APPROACH 2: Standard Binary Search + Linear Outward Expansion (Intermediate)
     *
     * Time Complexity:  O(log N + K), worst-case O(N) — binary search finds one match in O(log N),
     *                   but expanding left and right steps through all K duplicates (K = N if all elements match).
     * Space Complexity: O(1) — uses only fixed primitive index variables (`low`, `high`, `mid`, `left`, `right`).
     */
    public static int[] searchRangeHybridExpand(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return new int[]{-1, -1};
        }

        int low = 0;
        int high = nums.length - 1;
        // Explicit `answer` variable records any matching index discovered during binary search.
        int answer = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                answer = mid;
                break; // Stops at the first hit, which is why we must expand linearly next.
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        if (answer == -1) {
            return new int[]{-1, -1};
        }

        // Walk outward from `answer` until hitting different values or array boundaries.
        int left = answer;
        while (left - 1 >= 0 && nums[left - 1] == target) {
            left--;
        }

        int right = answer;
        while (right + 1 < nums.length && nums[right + 1] == target) {
            right++;
        }

        return new int[]{left, right};
    }

    /**
     * APPROACH 3: Two Focused Binary Searches with Explicit `answer` Variable (Optimal)
     *
     * Step-by-step Complexity:
     * - Step 1 (`findBound(..., true)`):  O(log N) time, O(1) space — halves `[0, N-1]` until `low > high`.
     * - Step 2 (Early exit check):        O(1) time, O(1) space — skips second search if target is absent.
     * - Step 3 (`findBound(..., false)`): O(log N) time, O(1) space — halves `[0, N-1]` until `low > high`.
     *
     * Total Time Complexity:  O(log N) — at most two binary searches, ~2 * log2(N) comparisons.
     * Total Space Complexity: O(1) — iterative loops with constant primitive local variables.
     */
    public static int[] searchRangeOptimal(int[] nums, int target) {
        // Guard against null or empty input before computing `nums.length - 1`.
        if (nums == null || nums.length == 0) {
            return new int[]{-1, -1};
        }

        // 1. Find the leftmost index where `nums[i] == target`.
        int first = findBound(nums, target, true);

        // If `target` does not exist at all, skip the second binary search immediately.
        if (first == -1) {
            return new int[]{-1, -1};
        }

        // 2. Find the rightmost index where `nums[i] == target`.
        int last = findBound(nums, target, false);

        return new int[]{first, last};
    }

    /**
     * Binary search helper that locates either the first (`findFirst == true`)
     * or last (`findFirst == false`) occurrence of `target` in sorted `nums`.
     *
     * Follows the explicit `answer` variable pattern: whenever `nums[mid] == target`,
     * we save `answer = mid` and continue narrowing toward the desired boundary,
     * returning `answer` cleanly after the loop exits.
     */
    private static int findBound(int[] nums, int target, boolean findFirst) {
        int low = 0;
        int high = nums.length - 1;
        // Concrete example on nums = [5, 7, 7, 8, 8, 10], target = 8, findFirst = true:
        // `answer` starts at -1, updates to 4 at mid=4, then updates to 3 at mid=3, and is returned.
        int answer = -1;

        while (low <= high) {
            // Prevents potential integer overflow compared to `(low + high) / 2`.
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                // Record this valid occurrence, then keep searching for an even better boundary.
                answer = mid;
                if (findFirst) {
                    // Discard `mid` and everything right of `mid` to see if an earlier match exists.
                    high = mid - 1;
                } else {
                    // Discard `mid` and everything left of `mid` to see if a later match exists.
                    low = mid + 1;
                }
            } else if (nums[mid] < target) {
                // `mid` is too small; target can only lie strictly to the right.
                low = mid + 1;
            } else {
                // `mid` is too large; target can only lie strictly to the left.
                high = mid - 1;
            }
        }

        return answer;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] nums, int target, int[] expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Standard duplicates", new int[]{5, 7, 7, 8, 8, 10}, 8, new int[]{3, 4}),
            new TestCase("Example 2: Target missing in middle", new int[]{5, 7, 7, 8, 8, 10}, 6, new int[]{-1, -1}),
            new TestCase("Example 3: Empty array", new int[]{}, 0, new int[]{-1, -1}),
            new TestCase("Edge: Single element (found)", new int[]{8}, 8, new int[]{0, 0}),
            new TestCase("Edge: Single element (missing)", new int[]{8}, 5, new int[]{-1, -1}),
            new TestCase("Edge: All elements equal target", new int[]{8, 8, 8, 8, 8}, 8, new int[]{0, 4}),
            new TestCase("Edge: Target smaller than min", new int[]{5, 7, 8, 10}, 1, new int[]{-1, -1}),
            new TestCase("Edge: Target larger than max", new int[]{5, 7, 8, 10}, 99, new int[]{-1, -1}),
            new TestCase("Edge: Single occurrence in middle", new int[]{2, 4, 6, 8, 10}, 6, new int[]{2, 2}),
            new TestCase("Edge: Negative numbers", new int[]{-10, -5, -5, -5, 0, 3}, -5, new int[]{1, 3})
        );

        System.out.println("Running cross-checks across Linear, Hybrid-Expand, and Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            int[] resLinear = searchRangeLinear(tc.nums(), tc.target());
            int[] resHybrid = searchRangeHybridExpand(tc.nums(), tc.target());
            int[] resOptimal = searchRangeOptimal(tc.nums(), tc.target());

            boolean passed = Arrays.equals(resLinear, tc.expected())
                          && Arrays.equals(resHybrid, tc.expected())
                          && Arrays.equals(resOptimal, tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + Arrays.toString(tc.expected())
                    + ", got linear=" + Arrays.toString(resLinear)
                    + ", hybrid=" + Arrays.toString(resHybrid)
                    + ", optimal=" + Arrays.toString(resOptimal)
                );
            }

            System.out.printf("PASS | %-34s | nums=%-20s target=%-3d -> %s%n",
                tc.name(), Arrays.toString(tc.nums()), tc.target(), Arrays.toString(resOptimal));
        }

        System.out.println("\nAll " + testCases.size() + " test cases passed across all 3 approaches!");
    }
}

/*
 * ----------------------------------------------------------------------------
 * 7. SUMMARY
 * ----------------------------------------------------------------------------
 * - Core Pattern:
 *   Boundary-seeking Binary Search (running two separate binary searches—one
 *   biased left, one biased right—with an explicit `answer` variable).
 *
 * - Key Observation:
 *   In a non-decreasing array, all copies of `target` form one contiguous
 *   block. Finding `nums[mid] == target` does not mean we are done—it means
 *   `mid` is a valid candidate (`answer = mid`), and we must keep discarding
 *   the opposite half (`high = mid - 1` or `low = mid + 1`) to push toward
 *   the block's true edge.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY `nums[mid] == target` updates `answer = mid` and still
 *     moves `high = mid - 1` (for first) or `low = mid + 1` (for last).
 *   * Memorize the explicit `int answer = -1;` pattern so you never struggle
 *     to remember whether `low` or `high` holds the valid index after `low > high`.
 *
 * - Most Common Trap:
 *   Stopping binary search at the first match and expanding outward linearly
 *   (`left--`, `right++`), which looks fast on small tests but degrades to
 *   O(N) when all elements equal `target`.
 *
 * - One-Line Mental Trigger:
 *   "Sorted array + duplicate boundaries in O(log N) -> don't stop on a hit;
 *   save `answer = mid` and keep cutting toward the edge you want."
 * ============================================================================
 */
