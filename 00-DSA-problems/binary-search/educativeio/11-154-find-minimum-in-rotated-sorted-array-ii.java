import java.util.*;

class FindMinimumInRotatedArrayWithDuplicates {

    /**
     * ================================================================
     * 🔥 Find Minimum in Rotated Sorted Array (WITH DUPLICATES)
     * ================================================================
     *
     * Core Idea:
     * ----------
     * We use Binary Search, but duplicates introduce ambiguity.
     *
     * Instead of strict partitioning, we:
     *   - Compare nums[mid] with nums[high]
     *   - Decide which side to explore
     *   - Shrink space when duplicates block decision
     *
     * WHY compare with HIGH?
     * ----------------------
     * Because HIGH is always part of a valid sorted region (or equal),
     * making it reliable for comparison.
     *
     * ================================================================
     */

    public static int findMin(int[] nums) {

        int low = 0;
        int high = nums.length - 1;

        int answer = Integer.MAX_VALUE; // Explicit tracking (as per your preference)

        while (low <= high) {

            int mid = low + (high - low) / 2;

            // Update answer (track minimum seen so far)
            answer = Math.min(answer, nums[mid]);

            /**
             * Case 1:
             * nums[mid] < nums[high]
             *
             * Right half is sorted.
             * So minimum must be in LEFT side (including mid).
             */
            if (nums[mid] < nums[high]) {
                high = mid - 1;
            }

            /**
             * Case 2:
             * nums[mid] > nums[high]
             *
             * Minimum lies in RIGHT half (excluding mid).
             */
            else if (nums[mid] > nums[high]) {
                low = mid + 1;
            }

            /**
             * Case 3 (IMPORTANT):
             * nums[mid] == nums[high]
             *
             * We cannot decide the side.
             * So we safely shrink search space.
             *
             * WHY safe?
             * Because nums[high] == nums[mid],
             * removing high does NOT remove the minimum.
             */
            else {
                high--; // shrink
            }
        }

        return answer;
    }

    public static void main(String[] args) {
        int[] nums = {2, 2, 2, 0, 1};
        System.out.println(findMin(nums)); // Output: 0
    }
}










































/**
 * Problem Statement:
 * You are given an array `nums` of length n that was originally sorted in ascending order.
 * The array has been rotated between 1 and n times. It MAY contain duplicate elements.
 * Return the minimum element in the array.
 * 
 * Constraints:
 * - 1 <= nums.length <= 1000
 * - -1000 <= nums[i] <= 1000
 * - nums is sorted and rotated between 1 and n times.
 */
class FindMinRotatedSortedArrayDuplicates {

    /**
     * SOLUTION 1: Iterative Binary Search (Optimal Average Case)
     * 
     * Time Complexity: O(log N) average, O(N) worst case (if all elements are duplicates).
     * Space Complexity: O(1)
     * 
     * VISUAL EXPLANATION & LOGIC:
     * We compare the middle element (`nums[mid]`) with the rightmost element (`nums[high]`).
     * 
     * Array: [ 3, 3, 3, 1, 3 ]
     * 
     * Scenario A: nums[mid] < nums[high]
     * The right half is strictly sorted. The minimum must be `mid` or somewhere to the left.
     * We discard the right half.
     * 
     * Scenario B: nums[mid] > nums[high]
     * The minimum MUST be in the right half because the rotation boundary is there.
     * We discard the left half.
     * 
     * Scenario C: nums[mid] == nums[high]
     * We cannot be sure which half contains the minimum. 
     * E.g., [3, 1, 3, 3, 3] vs [3, 3, 3, 1, 3]
     * However, since nums[mid] == nums[high], we know nums[high] has a duplicate.
     * We can safely discard just `nums[high]` by doing high--. 
     * This shrinks the search space safely without missing the minimum.
     * 
     * Tracking the result:
     * Instead of relying on pointer states at the end, we simply update an explicit 
     * `result` variable with Math.min() at every step.
     */
    public static int findMinIterative(int[] nums) {
        int low = 0;
        int high = nums.length - 1;
        
        // Explicit result variable as requested, initialized to the first element
        int result = nums[0]; 

        while (low <= high) {
            int mid = low + (high - low) / 2;
            
            // Keep track of the minimum element seen so far explicitly
            result = Math.min(result, nums[mid]);

            if (nums[mid] < nums[high]) {
                // Minimum is in the left half, so discard the right half
                high = mid - 1;
            } else if (nums[mid] > nums[high]) {
                // Minimum is in the right half, discard the left half
                low = mid + 1;
            } else {
                // Duplicates found (nums[mid] == nums[high]).
                // We aren't sure which half holds the minimum, but since we 
                // have a duplicate at mid, dropping `high` is entirely safe.
                high--;
            }
        }

        return result;
    }

    /**
     * SOLUTION 2: Recursive Binary Search
     * 
     * Time Complexity: O(log N) average, O(N) worst case.
     * Space Complexity: O(log N) average, O(N) worst case - Recursive call stack overhead.
     * 
     * EXPLANATION:
     * Translates the iterative binary search logic into a recursive function.
     * The `result` is explicitly passed and updated through the recursive calls.
     */
    public static int findMinRecursiveWrapper(int[] nums) {
        return findMinRecursive(nums, 0, nums.length - 1, nums[0]);
    }

    private static int findMinRecursive(int[] nums, int low, int high, int currentResult) {
        if (low > high) {
            return currentResult; // Base case: search space exhausted
        }

        int mid = low + (high - low) / 2;
        int result = Math.min(currentResult, nums[mid]); // Explicitly track minimum

        if (nums[mid] < nums[high]) {
            result = findMinRecursive(nums, low, mid - 1, result);
        } else if (nums[mid] > nums[high]) {
            result = findMinRecursive(nums, mid + 1, high, result);
        } else {
            result = findMinRecursive(nums, low, high - 1, result);
        }

        return result;
    }

    /**
     * SOLUTION 3: Linear Search (Simple Array Traversal)
     * 
     * Time Complexity: O(N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * A straightforward traversal of the array to find the minimum element.
     * While this ignores the binary search optimization, it is highly robust and 
     * actually matches the worst-case time complexity of the optimal solution.
     */
    public static int findMinLinear(int[] nums) {
        int min = nums[0];
        for (int num : nums) {
            if (num < min) {
                min = num;
            }
        }
        return min;
    }

    /**
     * SOLUTION 4: Linear Search using Java Streams
     * 
     * Time Complexity: O(N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Demonstrates modern Java functional paradigms using Streams. 
     * It relies on built-in reductions to elegantly find the minimum value.
     */
    public static int findMinStream(int[] nums) {
        return Arrays.stream(nums)
                .min()
                .orElseThrow(() -> new IllegalArgumentException("Array cannot be empty"));
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * A Java Record that neatly groups an input array and its expected output.
     */
    public record TestCase(int[] nums, int expected) {}

    public static void main(String[] args) {
        // Defined Test Cases reflecting edge cases, duplicates, and standard rotations
        TestCase[] testCases = {
            new TestCase(new int[]{5, 7, 11, 0, 2, 3, 3}, 0), // Standard rotation with duplicates
            new TestCase(new int[]{3, 3, 3, 1, 3}, 1),        // Duplicate heavy, min near end
            new TestCase(new int[]{3, 1, 3, 3, 3}, 1),        // Duplicate heavy, min near start
            new TestCase(new int[]{2, 2, 2, 2, 2}, 2),        // All elements are the same
            new TestCase(new int[]{1, 2, 3, 4, 5}, 1),        // Array is not rotated
            new TestCase(new int[]{5, 1, 2, 3, 4}, 1),        // Rotated exactly once
            new TestCase(new int[]{1}, 1)                     // Single element array
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            
            int resIterative = findMinIterative(tc.nums());
            int resRecursive = findMinRecursiveWrapper(tc.nums());
            int resLinear    = findMinLinear(tc.nums());
            int resStream    = findMinStream(tc.nums());

            boolean passed = (resIterative == tc.expected()) &&
                             (resRecursive == tc.expected()) &&
                             (resLinear == tc.expected()) &&
                             (resStream == tc.expected());

            // Limit array printing length for neat terminal output
            String arrStr = Arrays.toString(tc.nums());
            if (arrStr.length() > 30) arrStr = arrStr.substring(0, 27) + "...]";

            System.out.printf("Test %d | Array: %-30s -> Expected: %-2d | Passed: %b%n",
                    i + 1, arrStr, tc.expected(), passed);
            
            if (!passed) {
                System.out.printf("   [Failed] Iterative: %d, Recursive: %d, Linear: %d, Stream: %d%n",
                        resIterative, resRecursive, resLinear, resStream);
            }
        }
    }
}










































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 154: FIND MINIMUM IN ROTATED SORTED ARRAY II
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * Suppose an array of length `n` sorted in ascending order is rotated between
 * `1` and `n` times. For example, `nums = [0, 1, 4, 4, 5, 6, 7]` might become:
 * - `[4, 5, 6, 7, 0, 1, 4]` if rotated 4 times.
 * - `[0, 1, 4, 4, 5, 6, 7]` if rotated 7 times (effectively unrotated).
 *
 * Given the sorted rotated array `nums` that **may contain duplicates**, return
 * the **minimum element** of this array.
 * You must decrease the overall operation steps as much as possible.
 *
 * Example 1: nums = [1, 3, 5]          -> 1
 * Example 2: nums = [2, 2, 2, 0, 1]    -> 0
 *
 * Constraints:
 * - n == nums.length
 * - 1 <= n <= 5000
 * - -5000 <= nums[i] <= 5000
 * - `nums` is sorted and rotated between 1 and `n` times.
 *
 * Follow-up:
 * This problem is similar to Find Minimum in Rotated Sorted Array (LC 153),
 * but `nums` may contain duplicates. Would this affect the runtime complexity?
 * How and why?
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Should we return the minimum **value** itself (`nums[minIdx]`) rather than its index?
 *    -> Crucial because when duplicates exist (e.g., `[2, 0, 0, 1]`), the value `0` is unique, whereas the index is ambiguous (`1` vs `2`) and impossible to pinpoint in O(log N) when duplicates wrap around both ends.
 * 2. Can `nums` be rotated `n` times (i.e., completely unrotated / already sorted)?
 *    -> Prevents assuming a pivot drop `nums[i] > nums[i + 1]` always exists inside `(0, n - 1)` and ensures our logic works on `[1, 3, 5]`.
 * 3. Can duplicates wrap around the rotation boundary so `nums[0] == nums[n - 1]`?
 *    -> Confirms inputs like `[3, 3, 1, 3]` or `[2, 2, 2, 0, 2]` are valid, which directly breaks standard LC 153 binary search (`nums[mid] == nums[high]`).
 * 4. Can `nums` contain negative numbers or zeroes?
 *    -> Constraints allow `-5000 <= nums[i] <= 5000`, so we must initialize `answer = nums[0]` (never `0` or `-1` sentinel).
 * 5. Can `nums` be modified in-place, or must we treat it as read-only with O(1) extra space?
 *    -> Confirms we should use read-only index pointers (`low`, `high`, `mid`) rather than sorting or deduplicating into a new structure.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * Find the smallest integer in a rotated non-decreasing array where duplicate
 * values are permitted. We want sub-linear O(log N) operations whenever possible,
 * while remaining 100% accurate when duplicate plateaus hide the rotation pivot.
 *
 * --- APPROACH 1: Full Linear Scan (Brute Force) ---
 * 0. Idea & Intuition:
 *    Ignore rotation and sortedness completely; scan every element from `0` to
 *    `n - 1` and track the running minimum.
 * 1. What I'd naturally try:
 *    `int min = nums[0]; for (int num : nums) min = Math.min(min, num); return min;`
 * 2. Why it works:
 *    Inspecting all `N` elements trivially encounters the global minimum.
 * 3. Why it's too slow/costly:
 *    It performs `N` comparisons even on arrays with few or no duplicates where
 *    binary search could finish in `log2(N)` steps—violating "decrease the
 *    overall operation steps as much as possible."
 * 4. What work is being repeated / wasted:
 *    Checking every element one by one when `nums[mid] < nums[high]` proves the
 *    entire right subarray `[mid + 1 ... high]` is `>= nums[mid]` and can be
 *    discarded immediately.
 * 5. Property/observation that removes the bottleneck:
 *    Because `nums` consists of at most two non-decreasing segments, comparing
 *    `nums[mid]` against `nums[high]` tells us which side of `mid` holds the
 *    minimum whenever `nums[mid] != nums[high]`.
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because the loop visits all N elements unconditionally on every input.
 *    Space Complexity: O(1) — because only one primitive `int min` variable is stored.
 *
 * --- APPROACH 2: Linear Pivot-Drop Scan (Intermediate Early-Exit) ---
 * 0. Idea & Intuition:
 *    In a sorted rotated array, values never decrease *except* at the single
 *    rotation boundary (`nums[i - 1] > nums[i]`). Walk from `i = 1` to `n - 1`:
 *    the very first time `nums[i] < nums[i - 1]`, `nums[i]` MUST be the minimum!
 *    If no drop ever happens, the array was rotated `n` times, so `nums[0]` is
 *    the minimum.
 * 1. What I'd naturally try:
 *    `for (int i = 1; i < nums.length; i++) if (nums[i] < nums[i - 1]) return nums[i]; return nums[0];`
 * 2. Why it works:
 *    Rotation splits a non-decreasing sequence into two non-decreasing pieces
 *    where every element in the second piece is `<=` every element in the first
 *    piece, so the sole downward step marks the global minimum.
 * 3. Why it's too slow/costly:
 *    When the minimum sits near the end (e.g., `[2, 2, 2, 2, 2, 1]`) or the
 *    array is unrotated (`[1, 2, 3, ..., N]`), it still scans all `N` elements
 *    in O(N) time instead of jumping logarithmically.
 * 4. What work is being repeated:
 *    Stepping index-by-index across huge sorted blocks instead of jumping to
 *    `mid` and halving the candidate interval.
 * 5. Property/observation that removes the bottleneck:
 *    Compare `nums[mid]` with the right endpoint `nums[high]`:
 *    - If `nums[mid] < nums[high]`: the suffix `[mid ... high]` is non-decreasing,
 *      so nothing strictly after `mid` can be smaller than `nums[mid]`. We save
 *      `nums[mid]` and discard `[mid ... high]` (`high = mid - 1`).
 *    - If `nums[mid] > nums[high]`: `nums[mid]` is in the higher left segment
 *      while `nums[high]` is in the lower right segment, so the rotation drop
 *      MUST lie strictly inside `(mid ... high]` (`low = mid + 1`).
 *    - If `nums[mid] == nums[high]`: duplicates obscure which side holds the
 *      drop (e.g., `[3, 1, 3, 3, 3]` vs `[3, 3, 3, 1, 3]`), **HOWEVER**, since
 *      `nums[mid] == nums[high]` and we already recorded `nums[mid]` in `answer`,
 *      discarding `nums[high]` (`high--`) cannot possibly lose the minimum!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (unrotated array or minimum at index `N - 1`), the loop inspects all N elements.
 *    Space Complexity: O(1) — because only the loop index `i` is allocated.
 *
 * --- APPROACH 3: Modified Binary Search Comparing `nums[mid]` vs `nums[high]` with Explicit `answer` (Optimal) ---
 * 0. Idea & Intuition:
 *    Maintain `[low, high]` and an explicit `int answer = nums[0];`.
 *    At each step, compute `mid = low + (high - low) / 2` and immediately update
 *    `answer = Math.min(answer, nums[mid])` so `nums[mid]` is safely captured
 *    before we ever shrink the window past `mid`. Then branch into 3 cases:
 *      1. `nums[mid] < nums[high]` -> right side `[mid, high]` is sorted, so
 *         nothing in `(mid, high]` beats `nums[mid]`; search left (`high = mid - 1`).
 *      2. `nums[mid] > nums[high]` -> drop is strictly to the right of `mid`;
 *         search right (`low = mid + 1`).
 *      3. `nums[mid] == nums[high]` -> cannot discard half safely, so safely
 *         peel off the redundant right endpoint (`high--`).
 * 1. What I'd naturally try:
 *    The exact 3-branch binary search loop above with `answer = Math.min(answer, nums[mid])`.
 * 2. Why it works:
 *    - Whenever `nums[mid] < nums[high]`, `[mid, high]` has no rotation drop
 *      (if a drop existed in `[mid, high]`, the array would wrap around and
 *      require `nums[mid] >= nums[high]`). Thus `nums[mid]` is the minimum of
 *      `[mid, high]`, already saved in `answer`, and only `[low, mid - 1]` can
 *      contain a smaller element.
 *    - Whenever `nums[mid] > nums[high]`, a drop *must* occur between `mid` and
 *      `high`, so the global minimum lies in `[mid + 1, high]`.
 *    - Whenever `nums[mid] == nums[high]`, `nums[high]` is a duplicate of a
 *      value (`nums[mid]`) we have already captured in `answer`. Removing `high`
 *      (`high--`) preserves the invariant that if a strictly smaller value
 *      exists anywhere in `nums`, at least one copy of it remains inside `[low, high]`.
 * 3. Why it's fast/lean enough:
 *    On arrays with distinct or moderately repeated elements, it runs in true
 *    **O(log N)** (~13 steps for `N = 5000`), and only degrades gracefully to
 *    O(N) when inputs are packed with identical duplicates like `[2, 2, ..., 0, 2]`,
 *    which is theoretically optimal (an adversary can hide a single `0` at any
 *    index among `N - 1` copies of `2`, requiring `N` inspections in the worst case).
 * 4. What work is being repeated:
 *    None—every step either cuts the search window in half or eliminates one
 *    verified-redundant duplicate endpoint.
 * 5. Final Cost:
 *    Time Complexity: O(log N) average / distinct elements, O(N) worst-case — because each `nums[mid] != nums[high]` step halves `[low, high]` in O(log N), while `nums[mid] == nums[high]` shrinks `high` by 1 per step, taking N steps when all elements are equal (e.g., `[2, 2, ..., 2]`).
 *    Space Complexity: O(1) — because only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`) are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Modified Binary Search comparing `nums[mid]` vs `nums[high]`
 *    with an explicit `answer` variable).
 *    Why: It achieves optimal O(log N) average / O(N) worst-case time with O(1)
 *    space, avoids the classic `high = mid` infinite-loop trap by recording
 *    `answer = Math.min(answer, nums[mid])` before setting `high = mid - 1`,
 *    and directly sets up a crisp answer to the problem's follow-up question.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - All elements identical: `nums = [2, 2, 2, 2, 2]` -> degrades cleanly via `high--` in N steps, returns `2`.
 * - Single `0` hidden in a sea of duplicates (left vs right of `mid`):
 *   - `nums = [3, 1, 3, 3, 3]` (minimum in left half despite `nums[mid] == nums[high]`) -> returns `1`.
 *   - `nums = [3, 3, 3, 1, 3]` (minimum in right half despite `nums[mid] == nums[high]`) -> returns `1`.
 * - Unrotated array (`k = n` rotations):
 *   - `nums = [1, 3, 5]` -> `nums[mid] < nums[high]` shrinks left until `low == high == 0`, returns `1`.
 * - Single-element array (`n = 1`):
 *   - `nums = [-5000]` -> `answer` initialized to `nums[0] = -5000`, returns `-5000`.
 * - Two-element rotated & unrotated arrays:
 *   - `nums = [3, 1]` -> returns `1`; `nums = [1, 3]` -> returns `1`; `nums = [2, 2]` -> returns `2`.
 * - Duplicates wrapping around both `nums[0]` and `nums[n - 1]`:
 *   - `nums = [2, 2, 2, 0, 1, 2]` -> `nums[0] == nums[n - 1] == 2`, returns `0`.
 * - All negative values:
 *   - `nums = [-2, -1, -5, -4, -3]` -> returns `-5`.
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "Why compare `nums[mid]` against `nums[high]` instead of
 * `nums[low]`—and when `nums[mid] == nums[high]`, why is `high--` guaranteed safe?"
 * Correctness intuition:
 * 1. Comparing against `nums[high]` cleanly distinguishes the sorted right tail
 *    (`nums[mid] < nums[high]`) from the wrapped pivot drop (`nums[mid] > nums[high]`),
 *    even when the array is unrotated (`[1, 3, 5]` has `nums[mid] < nums[high]`,
 *    whereas `nums[low] < nums[mid]` is true for BOTH unrotated `[1, 3, 5]` and
 *    rotated `[3, 4, 5, 1, 2]`!).
 * 2. When `nums[mid] == nums[high]`, `nums[high]` is an exact duplicate of
 *    `nums[mid]`. Once we record `answer = Math.min(answer, nums[mid])`, dropping
 *    `high` (`high--`) never discards a unique minimum—because even if `nums[high]`
 *    *was* the minimum value, `nums[mid]` already gave us that exact value!
 *
 * VISUAL EXAMPLE (ASCII Diagram showing why `nums[mid] == nums[high]` cannot discard half):
 *
 *   Case A (min is LEFT of mid):          Case B (min is RIGHT of mid):
 *   Index:   0   1   2   3   4            Index:   0   1   2   3   4
 *   Value: [ 3,  1,  3,  3,  3 ]          Value: [ 3,  3,  3,  1,  3 ]
 *            ^       ^       ^                     ^       ^       ^
 *           low     mid     high                  low     mid     high
 *
 *   In BOTH cases: `nums[low] == 3`, `nums[mid] == 3`, `nums[high] == 3`!
 *   No O(1) comparison can distinguish Case A from Case B, so we save
 *   `answer = min(answer, nums[mid])` and safely step `high--` by 1!
 *
 * DRY RUN (Optimal Approach on `nums = [2, 2, 2, 0, 1]`, `n = 5`):
 *   | Iter | low | high | mid | nums[mid] | nums[high] | Comparison & Branch                         | Action                   | answer |
 *   |------|-----|------|-----|-----------|------------|---------------------------------------------|--------------------------|--------|
 *   | init |  0  |  4   |  -  |     -     |     -      | Initialize `answer = nums[0] = 2`           | Search `[0, 4]`          |   2    |
 *   |  1   |  0  |  4   |  2  |     2     |     1      | `2 > 1` (`nums[mid] > nums[high]`)          | `low = 2 + 1 = 3`        |   2    |
 *   |  2   |  3  |  4   |  3  |     0     |     1      | `0 < 1` (`nums[mid] < nums[high]`)          | `answer = 0`, `high = 2` |   0    |
 *   | end  |  3  |  2   |  -  |     -     |     -      | `low > high` -> terminate, return `answer`  | Return `0`               |   0    |
 *
 *   Second Dry Run (Ambiguous Duplicates: `nums = [3, 1, 3, 3, 3]`, `n = 5`):
 *   | Iter | low | high | mid | nums[mid] | nums[high] | Comparison & Branch                         | Action                   | answer |
 *   |------|-----|------|-----|-----------|------------|---------------------------------------------|--------------------------|--------|
 *   | init |  0  |  4   |  -  |     -     |     -      | Initialize `answer = nums[0] = 3`           | Search `[0, 4]`          |   3    |
 *   |  1   |  0  |  4   |  2  |     3     |     3      | `3 == 3` (ambiguous!)                       | `answer = 3`, `high = 3` |   3    |
 *   |  2   |  0  |  3   |  1  |     1     |     3      | `1 < 3` (`nums[mid] < nums[high]`)          | `answer = 1`, `high = 0` |   1    |
 *   |  3   |  0  |  0   |  0  |     3     |     3      | `3 == 3` (ambiguous!)                       | `answer = 1`, `high = -1`|   1    |
 *   | end  |  0  | -1   |  -  |     -     |     -      | `low > high` -> terminate, return `answer`  | Return `1`               |   1    |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Comparing `nums[mid]` against `nums[low]` instead of `nums[high]`:
 *    - Suppose `nums[low] < nums[mid]`: in `[1, 3, 5]` (unrotated), the minimum is to the *left* (`1`), whereas in `[3, 4, 5, 1, 2]` (rotated), the minimum is to the *right* (`1`)! `nums[low] < nums[mid]` cannot tell them apart without an extra `nums[low] < nums[high]` check.
 *    - Comparing against `nums[high]` has **zero** ambiguity: `nums[mid] < nums[high]` *always* means `[mid, high]` is sorted (go left), and `nums[mid] > nums[high]` *always* means the drop is in `(mid, high]` (go right).
 * 2. Setting `high = mid - 1` when `nums[mid] < nums[high]` **without** saving `nums[mid]` in `answer` first:
 *    - If `nums[mid]` itself *is* the minimum (e.g., `nums = [3, 1, 2]`, `mid = 1`), setting `high = mid - 1` discards index `1`! Updating `answer = Math.min(answer, nums[mid])` at the top of every iteration guarantees `nums[mid]` is never lost.
 * 3. Trying to jump `low++` and `high--` together when `nums[mid] == nums[high]`:
 *    - **Fatal bug!** Unlike LC 81 (where we already checked `nums[mid] != target`), here `nums[low]` might NOT equal `nums[mid]`! For example, in `nums = [1, 3, 3]`, `low=0 (1), mid=1 (3), high=2 (3)`: `nums[mid] == nums[high]` is true, so doing `low++` would skip right past `nums[0] = 1`! Only decrement `high--` (the endpoint verified equal to `nums[mid]`).
 *
 * PATTERN RECOGNITION:
 * - "When you see a rotated sorted array with duplicates, think **Binary Search Comparing `nums[mid]` with `nums[high]` + Safe Single-Step Shrink (`high--`) on Ties**."
 * - Transfers directly to:
 *   1. LeetCode 153: Find Minimum in Rotated Sorted Array (identical algorithm without the `nums[mid] == nums[high]` branch).
 *   2. LeetCode 81: Search in Rotated Sorted Array II (when `nums[low] == nums[mid] == nums[high]`, peel endpoints linearly, degrading worst-case from O(log N) to O(N)).
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "In a rotated sorted array without duplicates, we compare `nums[mid]` against
 * `nums[high]` to cut the search space in half: if `nums[mid] < nums[high]`, the
 * right half is sorted so the minimum is at `mid` or to its left; if
 * `nums[mid] > nums[high]`, the rotation drop is strictly to the right of `mid`.
 * When duplicates are allowed, we add a third case: `nums[mid] == nums[high]`.
 * Here we can't tell which half contains the drop—for instance `[3, 1, 3, 3, 3]`
 * versus `[3, 3, 3, 1, 3]`—so we can't safely discard half the array. However,
 * if we maintain an explicit `answer` variable initialized to `nums[0]` and
 * update `answer = Math.min(answer, nums[mid])` on every step, then whenever
 * `nums[mid] == nums[high]`, we've already captured `nums[high]`'s value via
 * `nums[mid]`, so decrementing `high--` is 100% safe. This runs in O(log N)
 * time on average and O(N) in the worst case when nearly all elements are
 * identical, using O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS (Including the Problem's Official Follow-Up)
 * ----------------------------------------------------------------------------
 * Q1 (Official Follow-up): Would allowing duplicates affect the runtime complexity? How and why?
 * A1: **Yes—worst-case time complexity degrades from O(log N) to O(N)** (while
 *     average case on arrays with few duplicates remains O(log N), and space stays
 *     O(1)).
 *     *Why:* When `nums[mid] == nums[high]`, no O(1) check can reveal whether
 *     the minimum lies to the left or right of `mid` (compare `[2, 0, 2, 2, 2]`
 *     vs `[2, 2, 2, 0, 2]`). Thus we can only eliminate one element (`high--`)
 *     instead of half the array. In fact, by an information-theoretic adversary
 *     argument, if an array consists of `N - 1` copies of `2` and a single `0`
 *     placed at an arbitrary index, *any* deterministic algorithm must inspect
 *     up to `N` elements in the worst case to find `0`.
 *
 * Q2: How would you find the **index** of the minimum element (if multiple copies
 *     of the minimum exist, say the first occurrence)?
 * A2: You cannot find the index in O(log N) when duplicates wrap around (e.g.,
 *     `[0, 1, 0, 0, 0]` vs `[0, 0, 0, 1, 0]`—the start of the minimum block is
 *     at index `2` vs index `4`, hidden inside identical `0`s). A linear scan
 *     tracking the earliest index of the minimum (or the rotation drop index)
 *     in O(N) time is required.
 *
 * Q3: How would you find the **maximum** element in this same rotated sorted
 *     array with duplicates?
 * A3: Symmetrically compare `nums[mid]` against `nums[low]` while updating
 *     `answer = Math.max(answer, nums[mid])`: if `nums[mid] > nums[low]`, `[low, mid]`
 *     is sorted so search right (`low = mid + 1`); if `nums[mid] < nums[low]`,
 *     the peak is strictly left (`high = mid - 1`); if `nums[mid] == nums[low]`,
 *     safely advance `low++`. Still O(log N) average, O(N) worst-case, O(1) space.
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class FindMinimumInRotatedSortedArrayII {

    /**
     * APPROACH 1: Full Linear Scan (Brute Force)
     *
     * Time Complexity:  O(N) — unconditionally scans all N elements.
     * Space Complexity: O(1) — stores only one primitive `int min`.
     */
    public static int findMinLinear(int[] nums) {
        int min = nums[0];
        for (int num : nums) {
            if (num < min) {
                min = num;
            }
        }
        return min;
    }

    /**
     * APPROACH 2: Linear Pivot-Drop Scan (Intermediate Early-Exit)
     *
     * Time Complexity:  O(N) — returns early at the rotation drop, but scans all N
     *                   elements if the array is unrotated or the drop is at `N - 1`.
     * Space Complexity: O(1) — uses only primitive loop index `i`.
     */
    public static int findMinPivotDropScan(int[] nums) {
        for (int i = 1; i < nums.length; i++) {
            // In a rotated non-decreasing array, the only downward step marks the minimum.
            if (nums[i] < nums[i - 1]) {
                return nums[i];
            }
        }
        // No drop found means the array was rotated N times (effectively unrotated).
        return nums[0];
    }

    /**
     * APPROACH 3: Modified Binary Search with Explicit `answer` Variable (Optimal)
     *
     * Step-by-step Complexity:
     * - Initialization: O(1) time, O(1) space.
     * - Binary Search Loop:
     *   - Distinct / non-colliding steps (`nums[mid] != nums[high]`): halves `[low, high]` -> O(log N) steps.
     *   - Ambiguous duplicate steps (`nums[mid] == nums[high]`): decrements `high--` by 1 -> up to O(N) steps
     *     when nearly all elements are identical (e.g., `[2, 2, 2, ..., 2]`).
     *
     * Total Time Complexity:  O(log N) average / distinct elements; O(N) worst-case on all-duplicate arrays.
     * Total Space Complexity: O(1) — uses only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`).
     */
    public static int findMinOptimal(int[] nums) {
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("Input array must be non-empty.");
        }

        int low = 0;
        int high = nums.length - 1;

        // Explicit `answer` variable initialized to `nums[0]` (valid element in `nums`).
        // Concrete example: nums = [2, 2, 2, 0, 1] -> `answer` starts at 2, updates to 0 at mid=3, and is returned.
        int answer = nums[0];

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Always capture `nums[mid]` before shrinking the search window past `mid`,
            // so even if `mid` itself holds the minimum, we never lose it when setting `high = mid - 1`.
            answer = Math.min(answer, nums[mid]);

            if (nums[mid] < nums[high]) {
                // Right segment `[mid, high]` has no rotation drop and is non-decreasing,
                // so every element in `(mid, high]` is >= `nums[mid]` (already recorded in `answer`).
                // Discard `[mid, high]` and search strictly to the left.
                high = mid - 1;
            } else if (nums[mid] > nums[high]) {
                // `nums[mid]` sits on the higher left plateau while `nums[high]` sits on the
                // lower right plateau, so the pivot drop must lie strictly in `(mid, high]`.
                low = mid + 1;
            } else {
                // `nums[mid] == nums[high]`: duplicate ambiguity (e.g., `[3, 1, 3, 3, 3]` vs `[3, 3, 3, 1, 3]`).
                // Since `nums[high]` equals `nums[mid]` (already saved in `answer`), removing `high`
                // cannot lose the minimum value. Do NOT increment `low++` because `nums[low]` wasn't checked!
                high--;
            }
        }

        return answer;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] nums, int expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Unrotated distinct", new int[]{1, 3, 5}, 1),
            new TestCase("Example 2: Rotated with duplicates", new int[]{2, 2, 2, 0, 1}, 0),
            new TestCase("Edge: Ambiguous duplicates (min left)", new int[]{3, 1, 3, 3, 3}, 1),
            new TestCase("Edge: Ambiguous duplicates (min right)", new int[]{3, 3, 3, 1, 3}, 1),
            new TestCase("Edge: All elements identical", new int[]{2, 2, 2, 2, 2}, 2),
            new TestCase("Edge: Wrap-around duplicates", new int[]{2, 2, 2, 0, 1, 2}, 0),
            new TestCase("Edge: Single element (negative)", new int[]{-5000}, -5000),
            new TestCase("Edge: Two elements rotated", new int[]{3, 1}, 1),
            new TestCase("Edge: Two elements unrotated", new int[]{1, 3}, 1),
            new TestCase("Edge: Minimum at very last index", new int[]{2, 2, 2, 2, 0}, 0),
            new TestCase("Edge: Tricky [1, 3, 3] low != mid == high", new int[]{1, 3, 3}, 1)
        );

        System.out.println("Running cross-checks across Linear, Pivot-Drop Scan, and Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            int resLinear = findMinLinear(tc.nums());
            int resDropScan = findMinPivotDropScan(tc.nums());
            int resOptimal = findMinOptimal(tc.nums());

            boolean passed = (resLinear == tc.expected())
                          && (resDropScan == tc.expected())
                          && (resOptimal == tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + tc.expected()
                    + ", got linear=" + resLinear
                    + ", dropScan=" + resDropScan
                    + ", optimal=" + resOptimal
                );
            }

            System.out.printf("PASS | %-40s | nums=%-24s -> %d%n",
                tc.name(), Arrays.toString(tc.nums()), resOptimal);
        }

        System.out.println("\nAll " + testCases.size() + " test cases passed across all 3 approaches!");
    }
}

/*
 * ----------------------------------------------------------------------------
 * 7. SUMMARY
 * ----------------------------------------------------------------------------
 * - Core Pattern:
 *   Modified Binary Search comparing `nums[mid]` against `nums[high]`, with a
 *   safe single-step shrink (`high--`) on duplicate ties (`nums[mid] == nums[high]`)
 *   and an explicit `answer` variable.
 *
 * - Key Observation:
 *   `nums[mid] < nums[high]` guarantees `[mid, high]` is non-decreasing (search left),
 *   `nums[mid] > nums[high]` guarantees the pivot drop lies in `(mid, high]` (search right),
 *   and `nums[mid] == nums[high]` hides which half holds the drop—forcing `high--`,
 *   which degrades worst-case time from O(log N) to O(N) on all-duplicate inputs.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY duplicates degrade worst-case complexity to O(N) (`[3, 1, 3, 3, 3]`
 *     vs `[3, 3, 3, 1, 3]` are indistinguishable at `mid` and `high`).
 *   * Memorize capturing `answer = Math.min(answer, nums[mid])` at the top of
 *     the loop so you can safely write `high = mid - 1` (avoiding `high = mid`
 *     infinite loops) and `high--` without losing `nums[mid]`.
 *
 * - Most Common Trap:
 *   Doing `low++` alongside `high--` when `nums[mid] == nums[high]`—on `[1, 3, 3]`,
 *   `nums[low]` (`1`) != `nums[mid]` (`3`), so `low++` skips right past the minimum!
 *
 * - One-Line Mental Trigger:
 *   "Rotated sorted array + duplicates -> save `answer = min(answer, nums[mid])`,
 *   compare `nums[mid]` vs `nums[high]`, and on equality shrink only `high--`."
 * ============================================================================
 */
