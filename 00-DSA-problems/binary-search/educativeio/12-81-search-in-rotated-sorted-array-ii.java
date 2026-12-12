import java.util.*;

class SearchInRotatedArrayWithDuplicates {

    /**
     * 🔥 Problem:
     * Search target in rotated sorted array with duplicates
     *
     * ---------------------------------------------------------
     * 🧠 Core Observations:
     *
     * 1. Normally, one half is sorted:
     *      if (nums[low] <= nums[mid]) → left is sorted
     *      else → right is sorted
     *
     * 2. BUT duplicates break this:
     *      nums[low] == nums[mid] == nums[high]
     *      → cannot determine sorted half
     *
     * 3. Solution:
     *      shrink search space safely:
     *      low++, high--
     *
     * ---------------------------------------------------------
     * ⏱ Time Complexity:
     *   Best / Average → O(log n)
     *   Worst (all duplicates) → O(n)
     *
     * 📦 Space Complexity:
     *   O(1)
     */
    public static boolean search(int[] nums, int target) {

        int low = 0;
        int high = nums.length - 1;

        boolean answer = false; // Explicit result tracking

        while (low <= high) {

            int mid = low + (high - low) / 2;

            // 🎯 Found target
            if (nums[mid] == target) {
                answer = true;
                break;
            }

            /**
             * ❗ Ambiguous case due to duplicates
             *
             * Example:
             * [2, 2, 2, 3, 2]
             *
             * low = mid = high → cannot decide sorted side
             */
            if (nums[low] == nums[mid] && nums[mid] == nums[high]) {
                low++;
                high--;
                continue;
            }

            /**
             * ✅ LEFT HALF IS SORTED
             */
            if (nums[low] <= nums[mid]) {

                // Check if target lies in left sorted portion
                if (nums[low] <= target && target < nums[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }

            /**
             * ✅ RIGHT HALF IS SORTED
             */
            else {

                // Check if target lies in right sorted portion
                if (nums[mid] < target && target <= nums[high]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }

        return answer;
    }

    public static void main(String[] args) {

        int[] arr = {47, 78, 90, 901, 10, 30, 40, 42, 42};

        System.out.println(search(arr, 42)); // true
        System.out.println(search(arr, 100)); // false
    }
}












































/**
 * Problem Statement:
 * You are required to find an integer value `t` in an array `arr` of non-distinct integers.
 * The array was sorted in non-descending order, then rotated around some unknown pivot.
 * Return TRUE if `t` exists in the array, and FALSE otherwise.
 * Minimize the number of operations.
 * 
 * Constraints:
 * - 1 <= arr.length <= 1000
 * - -10^4 <= arr[i], t <= 10^4
 * - arr may contain duplicates.
 */
class SearchRotatedSortedArrayDuplicates {

    /**
     * SOLUTION 1: Iterative Binary Search (Optimal Average Case)
     * 
     * Time Complexity: O(log N) average, O(N) worst case (if all elements are duplicates).
     * Space Complexity: O(1)
     * 
     * VISUAL EXPLANATION & LOGIC:
     * When duplicates are present, dividing the array might give us identical values 
     * at `low`, `mid`, and `high`. 
     * 
     * Example of the problem:
     * Array A: [3, 1, 2, 3, 3, 3, 3] -> arr[low] = 3, arr[mid] = 3, arr[high] = 3
     * Array B: [3, 3, 3, 3, 1, 2, 3] -> arr[low] = 3, arr[mid] = 3, arr[high] = 3
     * In both cases, mid is 3. But in A, the unsorted part is on the left. In B, it's on the right.
     * We cannot decide which way to go!
     * 
     * The Fix:
     * If arr[low] == arr[mid] == arr[high], we simply shrink the search space from both ends 
     * (low++, high--) because we know arr[low] and arr[high] are NOT the target (checked prior), 
     * so it's safe to discard them.
     * 
     * If they are not all equal, at least one half of the array will be strictly sorted, 
     * allowing standard binary search logic to proceed.
     */
    public static boolean searchIterative(int[] arr, int t) {
        int low = 0;
        int high = arr.length - 1;
        
        // Explicit result variable as requested
        boolean result = false; 

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (arr[mid] == t) {
                result = true; // Match found
                break;         // Exit loop immediately
            }

            // CRITICAL STEP FOR DUPLICATES: 
            // If we can't determine which half is sorted, shrink the window.
            if (arr[low] == arr[mid] && arr[mid] == arr[high]) {
                low++;
                high--;
            } 
            // Check if the left half is sorted
            else if (arr[low] <= arr[mid]) {
                // If target falls strictly within the sorted left half
                if (t >= arr[low] && t < arr[mid]) {
                    high = mid - 1; // Discard right half
                } else {
                    low = mid + 1;  // Discard left half
                }
            } 
            // Otherwise, the right half MUST be sorted
            else {
                // If target falls strictly within the sorted right half
                if (t > arr[mid] && t <= arr[high]) {
                    low = mid + 1;  // Discard left half
                } else {
                    high = mid - 1; // Discard right half
                }
            }
        }

        return result;
    }

    /**
     * SOLUTION 2: Recursive Binary Search
     * 
     * Time Complexity: O(log N) average, O(N) worst case.
     * Space Complexity: O(log N) average, O(N) worst case - Recursive call stack.
     * 
     * EXPLANATION:
     * Translates the iterative binary search logic into a recursive function.
     * The boolean `result` is explicitly tracked and passed back through the returns.
     */
    public static boolean searchRecursiveWrapper(int[] arr, int t) {
        return searchRecursive(arr, t, 0, arr.length - 1, false);
    }

    private static boolean searchRecursive(int[] arr, int t, int low, int high, boolean currentResult) {
        boolean result = currentResult;

        if (low > high) {
            return result; // Base case: boundaries crossed
        }

        int mid = low + (high - low) / 2;

        if (arr[mid] == t) {
            return true; // Return true immediately up the call stack
        }

        // Handle duplicates
        if (arr[low] == arr[mid] && arr[mid] == arr[high]) {
            result = searchRecursive(arr, t, low + 1, high - 1, result);
        } 
        // Left half is sorted
        else if (arr[low] <= arr[mid]) {
            if (t >= arr[low] && t < arr[mid]) {
                result = searchRecursive(arr, t, low, mid - 1, result);
            } else {
                result = searchRecursive(arr, t, mid + 1, high, result);
            }
        } 
        // Right half is sorted
        else {
            if (t > arr[mid] && t <= arr[high]) {
                result = searchRecursive(arr, t, mid + 1, high, result);
            } else {
                result = searchRecursive(arr, t, low, mid - 1, result);
            }
        }

        return result;
    }

    /**
     * SOLUTION 3: Linear Search using Java Streams
     * 
     * Time Complexity: O(N) strict
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Demonstrates modern Java functional paradigms. 
     * While this ignores the binary search optimization, it handles the worst-case O(N) 
     * scenario identical to Binary Search but with highly concise syntax.
     */
    public static boolean searchStream(int[] arr, int t) {
        return Arrays.stream(arr).anyMatch(num -> num == t);
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * A Java Record that neatly groups an input array, target, and expected output.
     */
    public record TestCase(int[] arr, int t, boolean expected) {}

    public static void main(String[] args) {
        // Defined Test Cases reflecting edge cases, duplicates, and standard rotations
        TestCase[] testCases = {
            new TestCase(new int[]{47, 78, 90, 901, 10, 30, 40, 42, 42}, 42, true), // Standard rotation
            new TestCase(new int[]{2, 5, 6, 0, 0, 1, 2}, 0, true),                  // Exists in right half
            new TestCase(new int[]{2, 5, 6, 0, 0, 1, 2}, 3, false),                 // Does not exist
            new TestCase(new int[]{1, 0, 1, 1, 1}, 0, true),                        // Duplicate heavy, unsorted left
            new TestCase(new int[]{1, 1, 1, 0, 1}, 0, true),                        // Duplicate heavy, unsorted right
            new TestCase(new int[]{2, 2, 2, 2, 2}, 2, true),                        // All elements are the same
            new TestCase(new int[]{2, 2, 2, 2, 2}, 3, false),                       // All elements same, target missing
            new TestCase(new int[]{1}, 1, true),                                    // Single element
            new TestCase(new int[]{1}, 0, false)                                    // Single element, missing
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            
            boolean resIterative = searchIterative(tc.arr(), tc.t());
            boolean resRecursive = searchRecursiveWrapper(tc.arr(), tc.t());
            boolean resStream    = searchStream(tc.arr(), tc.t());

            boolean passed = (resIterative == tc.expected()) &&
                             (resRecursive == tc.expected()) &&
                             (resStream == tc.expected());

            // Limit array printing length for neat terminal output
            String arrStr = Arrays.toString(tc.arr());
            if (arrStr.length() > 30) arrStr = arrStr.substring(0, 27) + "...]";

            System.out.printf("Test %d | Target: %-4d | Array: %-30s -> Expected: %-5b | Passed: %b%n",
                    i + 1, tc.t(), arrStr, tc.expected(), passed);
            
            if (!passed) {
                System.out.printf("   [Failed] Iterative: %b, Recursive: %b, Stream: %b%n",
                        resIterative, resRecursive, resStream);
            }
        }
    }
}












































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 81: SEARCH IN ROTATED SORTED ARRAY II
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * There is an integer array `nums` sorted in non-decreasing order (not
 * necessarily with distinct values).
 * Before being passed to your function, `nums` is rotated at an unknown pivot
 * index `k` (`0 <= k < nums.length`) such that the resulting array is
 * `[nums[k], nums[k+1], ..., nums[n-1], nums[0], nums[1], ..., nums[k-1]]`.
 * Given the array `nums` after the rotation and an integer `target`, return
 * `true` if `target` is in `nums`, or `false` if it is not in `nums`.
 * You must decrease the overall operation steps as much as possible.
 *
 * Example 1: nums = [2, 5, 6, 0, 0, 1, 2], target = 0 -> true
 * Example 2: nums = [2, 5, 6, 0, 0, 1, 2], target = 3 -> false
 *
 * Constraints:
 * - 1 <= nums.length <= 5000
 * - -10^4 <= nums[i] <= 10^4
 * - `nums` is guaranteed to be rotated at some pivot (`k = 0` unrotated is included).
 * - -10^4 <= target <= 10^4
 *
 * Follow-up:
 * This problem is similar to Search in Rotated Sorted Array (LC 33), but `nums`
 * may contain duplicates. Would this affect the runtime complexity? How and why?
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Notice the return type is `boolean` (`true`/`false`) rather than an index—is that because duplicate target values make the index non-unique?
 *    -> Confirms `boolean` return (`true` if any occurrence matches `target`) and prevents wasting effort trying to find a first/last index.
 * 2. Can `nums` be rotated at `k = 0` (i.e., completely unrotated / already sorted in non-decreasing order)?
 *    -> Ensures our algorithm works seamlessly on `[1, 1, 2, 3]` without assuming a strict drop `nums[i] > nums[i + 1]` exists.
 * 3. Can duplicates wrap around the rotation boundary so `nums[0] == nums[n - 1]`?
 *    -> Confirms inputs like `[1, 0, 1, 1, 1]` and `[1, 1, 1, 0, 1]` are valid—the exact cases where `nums[low] == nums[mid] == nums[high]` breaks LC 33's sorted-half check.
 * 4. Can negative integers and zero appear in both `nums` and `target`?
 *    -> Constraints allow `-10^4 <= nums[i], target <= 10^4`, so we rely solely on value comparisons and never use sentinel values.
 * 5. Is `nums` read-only, and should we keep auxiliary space at O(1)?
 *    -> Rules out copying into a `HashSet` (O(N) space) or sorting `nums` in-place.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * Determine whether `target` exists in a rotated non-decreasing array where
 * duplicate elements are permitted. We want O(log N) steps whenever possible,
 * while gracefully handling duplicate wrap-around plateaus without missing `target`.
 *
 * --- APPROACH 1: Linear Scan (Brute Force) ---
 * 0. Idea & Intuition:
 *    Walk from index `0` to `n - 1` and return `true` as soon as `nums[i] == target`.
 * 1. What I'd naturally try:
 *    `for (int num : nums) if (num == target) return true; return false;`
 * 2. Why it works:
 *    Checking every index trivially finds `target` regardless of duplicates or rotation.
 * 3. Why it's too slow/costly:
 *    Always performs up to `N` comparisons even when `nums` has distinct or
 *    mostly distinct elements where binary search finishes in `~log2(N)` steps—
 *    failing "decrease the overall operation steps as much as possible."
 * 4. What work is being repeated / wasted:
 *    Inspecting elements one by one when knowing one half is sorted lets us
 *    discard half the array in O(1).
 * 5. Property/observation that removes the bottleneck:
 *    Just like LC 33, splitting `[low, high]` at `mid` usually reveals one
 *    non-decreasing half whose boundary values `[nums[low], nums[mid]]` or
 *    `[nums[mid], nums[high]]` tell us whether `target` can live there.
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (`target` absent or at `N - 1`), the loop inspects all N elements on every input.
 *    Space Complexity: O(1) — because only one loop variable `num` is used.
 *
 * --- APPROACH 2: Hybrid Deduplicate-Edges + Standard LC 33 Binary Search (Intermediate) ---
 * 0. Idea & Intuition:
 *    Why did LC 33 fail when duplicates were added? Only when duplicates wrap
 *    around both ends so `nums[low] == nums[high]`! If we first trim duplicate
 *    elements from `high` while `high > low && nums[high] == nums[low]`, then
 *    `nums[low] != nums[high]` is restored (unless all elements are equal), and
 *    LC 33's exact single-pass binary search works untouched!
 * 1. What I'd naturally try:
 *    `while (high > low && nums[high] == nums[low]) high--;` followed by LC 33.
 * 2. Why it works:
 *    Any element trimmed from `high` had the exact same value as `nums[low]`,
 *    so removing those duplicate copies cannot erase `target` from `[low, high]`.
 *    Once `nums[low] != nums[high]`, the wrap-around ambiguity disappears completely!
 * 3. Why it's slightly less clean than handling ties inside the loop:
 *    Both have identical O(log N) average / O(N) worst-case complexity, but
 *    doing an upfront `while` loop separates the duplicate-peeling logic from
 *    the binary search invariant—whereas peeling inside the binary search loop
 *    (Approach 3) handles both initial wrap-around duplicates *and* inner
 *    sub-window duplicates uniformly in one loop.
 * 4. What work is being repeated:
 *    In Approach 3, whenever `nums[low] == nums[mid] && nums[mid] == nums[high]`,
 *    we shrink both ends inward (`low++`, `high--`) inside the main loop.
 * 5. Property/observation that removes the bottleneck:
 *    At any `mid`, after checking `nums[mid] == target`:
 *    - If `nums[low] == nums[mid] && nums[mid] == nums[high]`: we cannot tell
 *      which half is sorted, AND we already know `nums[low]` and `nums[high]`
 *      do NOT equal `target` (because they equal `nums[mid] != target`!). Thus
 *      shrinking *both* `low++` and `high--` is 100% safe!
 *    - Otherwise, at least one endpoint differs from `nums[mid]`, which restores
 *      LC 33's guarantee: either `nums[low] <= nums[mid]` (left half `[low, mid]`
 *      is non-decreasing) or `nums[low] > nums[mid]` (right half `[mid, high]`
 *      is non-decreasing)!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(log N) average, O(N) worst-case — because trimming wrap-around duplicates takes O(N) when all elements match, followed by O(log N) binary search.
 *    Space Complexity: O(1) — because only primitive integer pointers are used.
 *
 * --- APPROACH 3: Single-Pass Modified Binary Search with Duplicate Tie-Shrinking & Explicit `answer` (Optimal) ---
 * 0. Idea & Intuition:
 *    Maintain `[low, high]` and an explicit `boolean answer = false;`.
 *    At each `mid`:
 *    1. If `nums[mid] == target`, record `answer = true` and `break`.
 *    2. If `nums[low] == nums[mid] && nums[mid] == nums[high]`:
 *       Both endpoints equal `nums[mid]` (which `!= target`), so neither
 *       endpoint can be `target`, and neither side can be proven sorted.
 *       Shrink both ends: `low++`, `high--`.
 *    3. Else if `nums[low] <= nums[mid]`:
 *       Left half `[low, mid]` is guaranteed non-decreasing!
 *       - If `nums[low] <= target && target < nums[mid]`, search left (`high = mid - 1`).
 *       - Else search right (`low = mid + 1`).
 *    4. Else (`nums[low] > nums[mid]`):
 *       The rotation drop is in `[low, mid]`, so right half `[mid, high]` is
 *       guaranteed non-decreasing!
 *       - If `nums[mid] < target && target <= nums[high]`, search right (`low = mid + 1`).
 *       - Else search left (`high = mid - 1`).
 * 1. What I'd naturally try:
 *    The exact 4-step `while (low <= high)` loop above returning `answer`.
 * 2. Why it works:
 *    - When `nums[low] == nums[mid] == nums[high]`, since `nums[mid] != target`,
 *      neither `nums[low]` nor `nums[high]` equals `target`, so `low++` and `high--`
 *      strictly shrinks the window without ever discarding `target`.
 *    - Whenever NOT all three are equal:
 *      - Suppose `nums[low] <= nums[mid]`. Could `[low, mid]` contain the rotation
 *        drop? Only if the array wrapped all the way around to the *same* value
 *        `nums[low] == nums[mid]`, which would force every element in `[mid, high]`
 *        to also equal `nums[low]` (`nums[mid] == nums[high]`)—already handled by
 *        step 2! Therefore, in step 3, `nums[low] <= nums[mid]` *strictly guarantees*
 *        that `[low, mid]` is non-decreasing!
 *      - Symmetrically, `nums[low] > nums[mid]` guarantees the single drop lies in
 *        `[low, mid]`, so `[mid, high]` is non-decreasing.
 * 3. Why it's fast/lean enough:
 *    Whenever `nums[low] == nums[mid] == nums[high]` does not occur, each step
 *    halves the search interval in O(log N); when duplicates force tie-shrinking,
 *    it steps inward by 2 elements per iteration (`N / 2` steps worst-case),
 *    which is asymptotically optimal for duplicate-filled arrays.
 * 4. What work is being repeated:
 *    None—every step either cuts the remaining interval in half or eliminates
 *    two verified non-target endpoints.
 * 5. Final Cost:
 *    Time Complexity: O(log N) average / distinct elements, O(N) worst-case — because non-colliding steps halve `[low, high]` in O(log N), while `nums[low] == nums[mid] == nums[high]` shrinks the window by 2 per iteration (`N / 2` steps when `nums` is all identical values like `[1, 1, ..., 1]` and `target = 0`).
 *    Space Complexity: O(1) — because only fixed primitive variables (`low`, `high`, `mid`, `answer`) are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Single-Pass Modified Binary Search with `nums[low] == nums[mid] == nums[high]`
 *    shrinking and explicit `boolean answer = false`).
 *    Why: It builds directly on LC 33 with one 4-line guard, handles both outer
 *    and inner duplicate plateaus cleanly inside a single loop, runs in O(log N)
 *    average / O(N) worst-case time with O(1) space, and makes explaining the
 *    follow-up trivial.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - All elements identical (target absent vs present):
 *   - `nums = [1, 1, 1, 1, 1], target = 0` -> shrinks `low++, high--` until `low > high` -> returns `false`.
 *   - `nums = [1, 1, 1, 1, 1], target = 1` -> immediately hits `nums[mid] == target` -> returns `true`.
 * - Single non-duplicate target hidden inside wrap-around duplicates (left vs right):
 *   - `nums = [1, 0, 1, 1, 1], target = 0` -> `low=0, mid=2, high=4` all equal `1`; `low++, high--` narrows to `[0, 1, 1]` -> returns `true`.
 *   - `nums = [1, 1, 1, 0, 1], target = 0` -> `low=0, mid=2, high=4` all equal `1`; `low++, high--` narrows to `[1, 0]` -> returns `true`.
 * - Unrotated array (`k = 0`) with duplicates:
 *   - `nums = [1, 1, 2, 2, 3, 3], target = 2` -> returns `true`; `target = 4` -> returns `false`.
 * - Single-element array (`n = 1`):
 *   - `nums = [5], target = 5 -> true`; `nums = [5], target = 0 -> false`.
 * - Two-element rotated array with duplicates or distinct values:
 *   - `nums = [3, 1], target = 1 -> true`; `nums = [1, 1], target = 0 -> false`.
 * - Target sits right at `nums[low]`, `nums[high]`, or rotation pivot:
 *   - `nums = [2, 5, 6, 0, 0, 1, 2]`, `target = 2` (both ends), `target = 6` (peak), `target = 0` (pivot min).
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "In LC 33, `nums[low] <= nums[mid]` guaranteed `[low, mid]` was
 * sorted. What is the *only* situation where `nums[low] <= nums[mid]` can be
 * true even though `[low, mid]` contains the rotation drop?"
 * Correctness intuition: If the rotation drop lies inside `[low, mid]`, the
 * sequence goes down at the drop and climbs back up afterward—so it can only
 * reach `nums[mid] >= nums[low]` if `nums[low] == nums[mid]` AND the entire
 * rest of the array `[mid, high]` stays flat at that same plateau value
 * (`nums[low] == nums[mid] == nums[high]`)! Once we peel off that exact
 * three-way tie (`low++`, `high--`) after confirming `nums[mid] != target`,
 * `nums[low] <= nums[mid]` once again guarantees `[low, mid]` is sorted.
 *
 * VISUAL EXAMPLE (ASCII Diagram showing why `nums[low] == nums[mid] == nums[high]` breaks LC 33):
 *
 *   Case A (`target = 0` is LEFT of mid):    Case B (`target = 0` is RIGHT of mid):
 *   Index:   0   1   2   3   4               Index:   0   1   2   3   4
 *   Value: [ 1,  0,  1,  1,  1 ]             Value: [ 1,  1,  1,  0,  1 ]
 *            ^       ^       ^                        ^       ^       ^
 *           low     mid     high                     low     mid     high
 *
 *   In BOTH cases: `nums[low] == 1`, `nums[mid] == 1`, `nums[high] == 1`, `target = 0`!
 *   - LC 33 would see `nums[low] <= nums[mid]` (`1 <= 1`), assume `[0..2]` is sorted,
 *     see `0 < 1`, discard `[0..2]`, and FAIL on Case A!
 *   - Because `nums[mid] == 1 != 0`, neither `nums[low]` nor `nums[high]` can be `0`.
 *     Shrinking `low++` and `high--` reduces both cases safely until one side differs!
 *
 * DRY RUN (Optimal Approach on `nums = [1, 0, 1, 1, 1]`, `target = 0`):
 *   | Iter | low | high | mid | nums[low] | nums[mid] | nums[high] | Branch & Reasoning                             | Action              | answer |
 *   |------|-----|------|-----|-----------|-----------|------------|------------------------------------------------|---------------------|--------|
 *   | init |  0  |  4   |  -  |     -     |     -     |     -      | Initialize `answer = false`                    | Search `[0, 4]`     | false  |
 *   |  1   |  0  |  4   |  2  |     1     |     1     |     1      | `nums[2] != 0`; 3-way tie `1 == 1 == 1`        | `low = 1, high = 3` | false  |
 *   |  2   |  1  |  3   |  2  |     0     |     1     |     1      | `nums[2] != 0`; `nums[1]=0 <= nums[2]=1` (L sorted); `0 in [0,1)` TRUE | `high = 2 - 1 = 1` | false |
 *   |  3   |  1  |  1   |  1  |     0     |     0     |     0      | `nums[1] == 0` -> Exact match!                 | `answer = true`, break | true |
 *
 *   Second Dry Run (`nums = [2, 5, 6, 0, 0, 1, 2]`, `target = 3` — absent):
 *   | Iter | low | high | mid | nums[low] | nums[mid] | nums[high] | Branch & Reasoning                             | Action              | answer |
 *   |------|-----|------|-----|-----------|-----------|------------|------------------------------------------------|---------------------|--------|
 *   |  1   |  0  |  6   |  3  |     2     |     0     |     2      | `0 != 3`; `2 > 0` (R sorted); `3 in (0, 2]` FALSE | `high = 3 - 1 = 2` | false |
 *   |  2   |  0  |  2   |  1  |     2     |     5     |     6      | `5 != 3`; `2 <= 5` (L sorted); `3 in [2, 5)` TRUE | `high = 1 - 1 = 0` | false |
 *   |  3   |  0  |  0   |  0  |     2     |     2     |     2      | `2 != 3`; 3-way tie `2 == 2 == 2`              | `low = 1, high = -1`| false  |
 *   | end  |  1  | -1   |  -  |     -     |     -     |     -      | `low > high` -> terminate, return `answer`     | Return `false`      | false  |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Forgetting to check `nums[mid] == target` *before* the `nums[low] == nums[mid] && nums[mid] == nums[high]` shrink:
 *    - Suppose `nums = [1, 1, 1]`, `target = 1`: if you shrank `low++` and `high--` *before* checking `nums[mid] == target`, on `[1, 1]` (`low=0, mid=0, high=1`), `low++` becomes `1` and `high--` becomes `0`, skipping right over `target`!
 *    - **Fix:** Always check `if (nums[mid] == target)` as the very first line inside the `while` loop.
 * 2. Using `nums[low] < nums[mid]` instead of `nums[low] <= nums[mid]`:
 *    - Just like LC 33, when `low == mid` (2-element window `[3, 1]`, `target = 1`), `nums[low] == nums[mid]` while `nums[mid] != nums[high]`. Strict `<` falls into the wrong half and misses `target`.
 *    - **Fix:** Keep `nums[low] <= nums[mid]` after the 3-way tie check.
 * 3. Only doing `low++` (or only `high--`) on the 3-way tie:
 *    - Doing only one is valid too, though doing both `low++` and `high--` cuts the duplicate plateau twice as fast (`N / 2` steps instead of `N`) and is completely safe because *both* `nums[low]` and `nums[high]` equal `nums[mid] != target`.
 *
 * PATTERN RECOGNITION:
 * - "When you see a rotated sorted array with duplicates, think **LC 33 Sorted-Half Binary Search + Three-Way Tie Peeling (`nums[low] == nums[mid] == nums[high]` -> `low++`, `high--`)**."
 * - Transfers directly to:
 *   1. LeetCode 33: Search in Rotated Sorted Array (exact same code without the 3-way tie branch).
 *   2. LeetCode 154: Find Minimum in Rotated Sorted Array II (duplicates force linear endpoint peeling on ties, degrading worst-case time from O(log N) to O(N)).
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "In Search in Rotated Sorted Array without duplicates, at every `mid` at least
 * one half—`[low, mid]` or `[mid, high]`—is guaranteed to be sorted, so we can
 * check if `target` lies inside the sorted half and discard the other half in
 * O(log N). When duplicates are allowed, there is one case where we can't tell
 * which half is sorted: when `nums[low] == nums[mid] == nums[high]`, such as
 * `[1, 0, 1, 1, 1]` versus `[1, 1, 1, 0, 1]`. Because we check `nums[mid] == target`
 * first, if we hit that three-way tie we know `nums[low]` and `nums[high]` are
 * also not equal to `target`, so we can safely shrink both ends inward (`low++`
 * and `high--`). Once that tie breaks, standard sorted-half binary search resumes.
 * That gives us O(log N) average time, O(N) worst-case time when nearly all
 * elements are identical, and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS (Including the Problem's Official Follow-Up)
 * ----------------------------------------------------------------------------
 * Q1 (Official Follow-up): Would allowing duplicates affect the runtime complexity? How and why?
 * A1: **Yes—worst-case runtime degrades from O(log N) to O(N)**, while average-case
 *     runtime on arrays without massive duplicate runs remains O(log N), and
 *     auxiliary space remains O(1).
 *     *Why:* When `nums[low] == nums[mid] == nums[high]` (for example, `N - 1`
 *     copies of `1` with a single `0` hidden at an arbitrary position, and
 *     `target = 0`), no O(1) comparison at `low`, `mid`, or `high` can reveal
 *     which half hides `0`. We can only peel off 2 elements per step (`low++`,
 *     `high--`), requiring `N / 2 = O(N)` steps in the worst case—which is
 *     information-theoretically optimal since an adversary can place `0` at any
 *     uninspected index.
 *
 * Q2: What if we want to return the **first** (lowest) index of `target` instead of `boolean`?
 * A2: In the presence of duplicates, finding the exact first index in O(log N) is
 *     impossible in the worst case (e.g., `[1, 1, ..., 1]`, `target = 1` requires
 *     checking whether `target` wraps around from index `n - 1` to index `0`).
 *     A linear scan from `0` to `n - 1` returning the first `i` where
 *     `nums[i] == target` takes O(N) time and O(1) space and is optimal.
 *
 * Q3: How would you handle multiple search queries (`Q` queries) on the same
 *     rotated sorted array with duplicates?
 * A3: If `Q` is large, find the true rotation pivot `k` once in O(N) time (using
 *     linear pivot-drop scan or LC 154), then answer every query in guaranteed
 *     worst-case **O(log N)** time by running two standard binary searches on the
 *     two sorted segments `[0, k - 1]` and `[k, n - 1]`! Total time becomes
 *     O(N + Q log N) instead of O(Q * N).
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class SearchInRotatedSortedArrayII {

    /**
     * APPROACH 1: Linear Scan (Brute Force)
     *
     * Time Complexity:  O(N) — inspects up to all N elements unconditionally.
     * Space Complexity: O(1) — uses only one loop variable `num`.
     */
    public static boolean searchLinear(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return false;
        }
        for (int num : nums) {
            if (num == target) {
                return true;
            }
        }
        return false;
    }

    /**
     * APPROACH 2: Trim Wrap-Around Duplicates + Standard LC 33 Binary Search (Intermediate)
     *
     * Time Complexity:  O(log N) average, O(N) worst-case (when all elements equal `nums[0]`).
     * Space Complexity: O(1) — uses only primitive integer pointers.
     */
    public static boolean searchTrimEdges(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return false;
        }

        int low = 0;
        int high = nums.length - 1;
        boolean answer = false;

        // Peel trailing duplicates equal to `nums[0]` so wrap-around ambiguity (`nums[low] == nums[high]`) disappears.
        while (high > low && nums[high] == nums[low]) {
            high--;
        }

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                answer = true;
                break;
            }

            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target < nums[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            } else {
                if (nums[mid] < target && target <= nums[high]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }

        return answer;
    }

    /**
     * APPROACH 3: Single-Pass Modified Binary Search with 3-Way Tie Peeling & Explicit `answer` (Optimal)
     *
     * Step-by-step Complexity:
     * - Initialization: O(1) time, O(1) space.
     * - Single Binary Search Loop:
     *   - Distinct / non-colliding steps: halves `[low, high]` -> O(log N) iterations.
     *   - 3-way tie steps (`nums[low] == nums[mid] == nums[high]`): shrinks `low++` and `high--`
     *     by 2 elements per step -> up to `N / 2 = O(N)` iterations when all elements are equal.
     *
     * Total Time Complexity:  O(log N) average / distinct elements; O(N) worst-case on duplicate-filled arrays.
     * Total Space Complexity: O(1) — uses only fixed primitive variables (`low`, `high`, `mid`, `answer`).
     */
    public static boolean searchOptimal(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return false;
        }

        int low = 0;
        int high = nums.length - 1;

        // Explicit `answer` variable initialized to `false` (returned if `target` is never found).
        // Concrete example: nums = [2, 5, 6, 0, 0, 1, 2], target = 0 -> updates to `true` at mid=3 and breaks.
        boolean answer = false;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // MUST check `nums[mid] == target` BEFORE shrinking `low++` / `high--` on a 3-way tie,
            // otherwise a 1- or 2-element window `[target, target]` would skip right past `target`!
            if (nums[mid] == target) {
                answer = true;
                break;
            }

            if (nums[low] == nums[mid] && nums[mid] == nums[high]) {
                // Ambiguous duplicate plateau (e.g., `[1, 0, 1, 1, 1]` vs `[1, 1, 1, 0, 1]`):
                // We cannot tell which half is sorted, AND because `nums[mid] != target`,
                // neither `nums[low]` nor `nums[high]` can equal `target`. Safely shrink both ends.
                low++;
                high--;
            } else if (nums[low] <= nums[mid]) {
                // Left half `[low, mid]` is guaranteed non-decreasing.
                if (nums[low] <= target && target < nums[mid]) {
                    // `target` sits inside `[nums[low], nums[mid])` -> discard right half.
                    high = mid - 1;
                } else {
                    // `target` is outside `[nums[low], nums[mid])` -> search right half.
                    low = mid + 1;
                }
            } else {
                // Rotation drop lies in `[low, mid]`, so right half `[mid, high]` is guaranteed non-decreasing.
                if (nums[mid] < target && target <= nums[high]) {
                    // `target` sits inside `(nums[mid], nums[high]]` -> discard left half.
                    low = mid + 1;
                } else {
                    // `target` is outside `(nums[mid], nums[high]]` -> search left half.
                    high = mid - 1;
                }
            }
        }

        return answer;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] nums, int target, boolean expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Target present with dups", new int[]{2, 5, 6, 0, 0, 1, 2}, 0, true),
            new TestCase("Example 2: Target missing with dups", new int[]{2, 5, 6, 0, 0, 1, 2}, 3, false),
            new TestCase("Edge: 3-way tie, target in left half", new int[]{1, 0, 1, 1, 1}, 0, true),
            new TestCase("Edge: 3-way tie, target in right half", new int[]{1, 1, 1, 0, 1}, 0, true),
            new TestCase("Edge: All identical (target absent)", new int[]{1, 1, 1, 1, 1}, 0, false),
            new TestCase("Edge: All identical (target present)", new int[]{1, 1, 1, 1, 1}, 1, true),
            new TestCase("Edge: Unrotated with duplicates", new int[]{1, 1, 2, 2, 3, 3}, 2, true),
            new TestCase("Edge: Single element (found)", new int[]{5}, 5, true),
            new TestCase("Edge: Single element (missing)", new int[]{5}, 0, false),
            new TestCase("Edge: Two elements rotated", new int[]{3, 1}, 1, true),
            new TestCase("Edge: Two identical elements", new int[]{1, 1}, 1, true),
            new TestCase("Edge: Negative numbers with dups", new int[]{-2, -2, 0, 3, -5, -5, -2}, -5, true)
        );

        System.out.println("Running cross-checks across Linear, Trim-Edges, and Single-Pass Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            boolean resLinear = searchLinear(tc.nums(), tc.target());
            boolean resTrim = searchTrimEdges(tc.nums(), tc.target());
            boolean resOptimal = searchOptimal(tc.nums(), tc.target());

            boolean passed = (resLinear == tc.expected())
                          && (resTrim == tc.expected())
                          && (resOptimal == tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + tc.expected()
                    + ", got linear=" + resLinear
                    + ", trim=" + resTrim
                    + ", optimal=" + resOptimal
                );
            }

            System.out.printf("PASS | %-40s | nums=%-28s target=%-3d -> %b%n",
                tc.name(), Arrays.toString(tc.nums()), tc.target(), resOptimal);
        }

        System.out.println("\nAll " + testCases.size() + " test cases passed across all 3 approaches!");
    }
}

/*
 * ----------------------------------------------------------------------------
 * 7. SUMMARY
 * ----------------------------------------------------------------------------
 * - Core Pattern:
 *   Single-Pass Modified Binary Search (LC 33's sorted-half check) augmented with
 *   three-way tie peeling (`nums[low] == nums[mid] == nums[high]` -> `low++, high--`)
 *   and an explicit `boolean answer` variable.
 *
 * - Key Observation:
 *   Duplicates only break LC 33's sorted-half deduction when `nums[low] == nums[mid] == nums[high]`.
 *   Once `nums[mid] != target` is verified, neither `nums[low]` nor `nums[high]`
 *   can be `target`, so shrinking both endpoints (`low++`, `high--`) safely
 *   eliminates the ambiguity—at the cost of degrading worst-case runtime from
 *   O(log N) to O(N) on duplicate-packed arrays.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY `nums[low] == nums[mid] == nums[high]` is the sole failure
 *     mode of LC 33 (`[1, 0, 1, 1, 1]` vs `[1, 1, 1, 0, 1]`) and why shrinking
 *     both endpoints is safe only *after* checking `nums[mid] == target`.
 *   * Memorize keeping `nums[low] <= nums[mid]` (with `<=`) for the left-sorted
 *     branch after the 3-way tie check.
 *
 * - Most Common Trap:
 *   Placing `if (nums[low] == nums[mid] && nums[mid] == nums[high]) { low++; high--; }`
 *   *before* `if (nums[mid] == target)`—which skips right over `target` when
 *   `nums = [1, 1]` and `target = 1`.
 *
 * - One-Line Mental Trigger:
 *   "Rotated sorted array + duplicates -> check `nums[mid] == target` first;
 *   if `nums[low] == nums[mid] == nums[high]`, peel `low++, high--`; else run
 *   standard LC 33 sorted-half binary search."
 * ============================================================================
 */
