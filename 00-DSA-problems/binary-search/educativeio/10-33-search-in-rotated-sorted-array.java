import java.util.*;

class SearchInRotatedSortedArray {

    public static void main(String[] args) {
        int[] nums = {4,5,6,7,0,1,2};
        int target = 0;

        System.out.println(search(nums, target)); // Expected: 4
    }

    /**
     * ============================================================
     * 🔥 SEARCH IN ROTATED SORTED ARRAY (BINARY SEARCH)
     * ============================================================
     *
     * Core Idea:
     * - Array is rotated, but one half is always sorted
     * - Use this property to discard half of the search space
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     */
    public static int search(int[] nums, int target) {

        int low = 0;
        int high = nums.length - 1;

        int answerIndex = -1; // Explicit result variable (your preferred style)

        while (low <= high) {

            int mid = low + (high - low) / 2;

            // 🎯 Found target
            if (nums[mid] == target) {
                answerIndex = mid;
                break;
            }

            /**
             * --------------------------------------------------------
             * 🧠 Step 1: Identify which half is sorted
             * --------------------------------------------------------
             */

            // ✅ LEFT HALF SORTED
            if (nums[low] <= nums[mid]) {

                /**
                 * ----------------------------------------------------
                 * 🧠 Step 2: Check if target lies in LEFT sorted half
                 * ----------------------------------------------------
                 */
                if (nums[low] <= target && target < nums[mid]) {
                    // 🎯 Target is in left half → discard right
                    high = mid - 1;
                } else {
                    // ❌ Target not in left → go right
                    low = mid + 1;
                }
            }
            // ✅ RIGHT HALF SORTED
            else {

                /**
                 * ----------------------------------------------------
                 * 🧠 Step 2: Check if target lies in RIGHT sorted half
                 * ----------------------------------------------------
                 */
                if (nums[mid] < target && target <= nums[high]) {
                    // 🎯 Target is in right half → discard left
                    low = mid + 1;
                } else {
                    // ❌ Target not in right → go left
                    high = mid - 1;
                }
            }
        }

        return answerIndex;
    }
}








































/**
 * Problem Statement:
 * Given a sorted integer array `nums` that has been rotated by an arbitrary number of positions,
 * and an integer `target`, return the index of `target` in the array. 
 * If `target` does not exist, return -1.
 * 
 * Constraints:
 * - All values in nums are unique.
 * - 1 <= nums.length <= 1000
 * - -10^4 <= nums[i], target <= 10^4
 * - Expected time complexity is O(log N).
 */
class SearchRotatedSortedArray {

    /**
     * SOLUTION 1: One-Pass Iterative Binary Search (Optimal)
     * 
     * Time Complexity: O(log N)
     * Space Complexity: O(1)
     * 
     * VISUAL EXPLANATION:
     * When you divide a rotated sorted array into two halves using a `mid` index, 
     * at least ONE of those two halves will ALWAYS be strictly sorted.
     * 
     * Array: [ 176, 188, 199, 200, 210, 222, 1, 10, 20, 47 ] 
     * Target: 20
     * 
     * Iteration 1:
     * L = 0, H = 9, Mid = 4.  nums[mid] = 210.
     * Is the Left Half [176 to 210] sorted? YES (nums[L] <= nums[mid]).
     * Does the target (20) fall in this sorted Left Half (between 176 and 210)? NO.
     * So, the target MUST be in the Right Half. Set L = mid + 1 = 5.
     * 
     * Iteration 2:
     * L = 5, H = 9, Mid = 7. nums[mid] = 10.
     * Is the Left Half [222 to 10] sorted? NO.
     * That means the Right Half [10 to 47] MUST be sorted.
     * Does the target (20) fall in this sorted Right Half (between 10 and 47)? YES.
     * So, set L = mid + 1 = 8.
     * 
     * Iteration 3:
     * L = 8, H = 9, Mid = 8. nums[mid] = 20.
     * Target matches nums[mid]. Result is found!
     */
    public static int searchOnePassIterative(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;
        int result = -1; // Explicit result variable as requested

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                result = mid; // Store answer
                break;        // Exit loop
            }

            // Check if the left half is strictly sorted
            if (nums[low] <= nums[mid]) {
                // If target is within the bounds of the sorted left half
                if (target >= nums[low] && target < nums[mid]) {
                    high = mid - 1; // Discard right half
                } else {
                    low = mid + 1;  // Discard left half
                }
            } 
            // If the left half isn't sorted, the right half MUST be sorted
            else {
                // If target is within the bounds of the sorted right half
                if (target > nums[mid] && target <= nums[high]) {
                    low = mid + 1;  // Discard left half
                } else {
                    high = mid - 1; // Discard right half
                }
            }
        }

        return result;
    }

    /**
     * SOLUTION 2: Two-Pass Binary Search (Optimal)
     * 
     * Time Complexity: O(log N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Phase 1: Use Binary Search to find the index of the smallest element (the "pivot").
     * Phase 2: Once the pivot is found, the array is logically split into two fully sorted sub-arrays.
     *          We check which sub-array the target belongs to and perform a standard Binary Search there.
     */
    public static int searchTwoPass(int[] nums, int target) {
        if (nums.length == 0) return -1;
        
        // --- Phase 1: Find Pivot (Index of smallest element) ---
        int low = 0;
        int high = nums.length - 1;
        int pivot = 0; // Default assuming array is not rotated
        
        while (low <= high) {
            int mid = low + (high - low) / 2;
            
            // If mid element is less than the first element, the pivot is to the left (or is mid)
            if (nums[mid] < nums[0]) {
                pivot = mid;
                high = mid - 1;
            } else {
                // Otherwise, pivot is to the right
                low = mid + 1;
            }
        }
        
        // --- Phase 2: Binary Search in the correct sorted half ---
        if (pivot == 0) {
            // Array was not rotated
            return binarySearch(nums, target, 0, nums.length - 1);
        } else if (target >= nums[0] && target <= nums[pivot - 1]) {
            // Target is in the left rotated portion
            return binarySearch(nums, target, 0, pivot - 1);
        } else {
            // Target is in the right rotated portion
            return binarySearch(nums, target, pivot, nums.length - 1);
        }
    }

    // Helper for Solution 2 using the explicit result format
    private static int binarySearch(int[] nums, int target, int low, int high) {
        int result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                result = mid;
                break;
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    /**
     * SOLUTION 3: Recursive Binary Search (O(log N))
     * 
     * Time Complexity: O(log N)
     * Space Complexity: O(log N) - Recursive call stack overhead.
     * 
     * EXPLANATION:
     * Converts the One-Pass logic into a recursive function, tracking the `result` 
     * explicitly through the method parameters.
     */
    public static int searchRecursiveWrapper(int[] nums, int target) {
        return searchRecursive(nums, target, 0, nums.length - 1, -1);
    }

    private static int searchRecursive(int[] nums, int target, int low, int high, int currentResult) {
        int result = currentResult;

        if (low > high) {
            return result; // Base case: boundaries crossed
        }

        int mid = low + (high - low) / 2;

        if (nums[mid] == target) {
            return mid; // Return immediately upon finding
        }

        if (nums[low] <= nums[mid]) {
            // Left half is sorted
            if (target >= nums[low] && target < nums[mid]) {
                result = searchRecursive(nums, target, low, mid - 1, result);
            } else {
                result = searchRecursive(nums, target, mid + 1, high, result);
            }
        } else {
            // Right half is sorted
            if (target > nums[mid] && target <= nums[high]) {
                result = searchRecursive(nums, target, mid + 1, high, result);
            } else {
                result = searchRecursive(nums, target, low, mid - 1, result);
            }
        }

        return result;
    }

    /**
     * SOLUTION 4: Linear Search using Java Streams (Sub-optimal for sorted/rotated arrays)
     * 
     * Time Complexity: O(N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Demonstrates modern Java functional paradigms. While this ignores the O(log N) 
     * time complexity requirement, it is highly concise and robust.
     */
    public static int searchStream(int[] nums, int target) {
        return IntStream.range(0, nums.length)
                .filter(i -> nums[i] == target)
                .findFirst()
                .orElse(-1);
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * Java Record introduced to elegantly hold our test parameters.
     */
    public record TestCase(int[] nums, int target, int expected) {}

    public static void main(String[] args) {
        // Defined Test Cases based on constraints and rotations
        TestCase[] testCases = {
            new TestCase(new int[]{176, 188, 199, 200, 210, 222, 1, 10, 20, 47, 59, 63, 75, 88, 99, 107, 120, 133, 155, 162}, 20, 8),
            new TestCase(new int[]{4, 5, 6, 7, 0, 1, 2}, 0, 4), // Target in right portion
            new TestCase(new int[]{4, 5, 6, 7, 0, 1, 2}, 3, -1), // Target does not exist
            new TestCase(new int[]{1}, 0, -1),                   // Single element, missing
            new TestCase(new int[]{1}, 1, 0),                    // Single element, found
            new TestCase(new int[]{5, 1, 3}, 5, 0),              // Target is the first element
            new TestCase(new int[]{1, 2, 3, 4, 5, 6}, 4, 3)      // Not rotated at all
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            
            int resOnePass   = searchOnePassIterative(tc.nums(), tc.target());
            int resTwoPass   = searchTwoPass(tc.nums(), tc.target());
            int resRecursive = searchRecursiveWrapper(tc.nums(), tc.target());
            int resStream    = searchStream(tc.nums(), tc.target());

            boolean passed = (resOnePass == tc.expected()) &&
                             (resTwoPass == tc.expected()) &&
                             (resRecursive == tc.expected()) &&
                             (resStream == tc.expected());

            // Limit array printing length for neatness
            String arrStr = Arrays.toString(tc.nums());
            if (arrStr.length() > 30) arrStr = arrStr.substring(0, 27) + "...]";

            System.out.printf("Test %d | Target: %-4d | Array: %-30s -> Expected: %-2d | Passed: %b%n",
                    i + 1, tc.target(), arrStr, tc.expected(), passed);
            
            if (!passed) {
                System.out.printf("   [Failed] OnePass: %d, TwoPass: %d, Recursive: %d, Stream: %d%n",
                        resOnePass, resTwoPass, resRecursive, resStream);
            }
        }
    }
}










































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 33: SEARCH IN ROTATED SORTED ARRAY
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * There is an integer array `nums` sorted in ascending order (with distinct
 * values). Prior to being passed to your function, `nums` is possibly left
 * rotated at an unknown index `k` (1 <= k < nums.length) such that the resulting
 * array is `[nums[k], nums[k+1], ..., nums[n-1], nums[0], nums[1], ..., nums[k-1]]`.
 * Given the array `nums` after the possible rotation and an integer `target`,
 * return the index of `target` if it is in `nums`, or `-1` if it is not in `nums`.
 * You must write an algorithm with O(log n) runtime complexity.
 *
 * Example 1: nums = [4, 5, 6, 7, 0, 1, 2], target = 0 -> 4
 * Example 2: nums = [4, 5, 6, 7, 0, 1, 2], target = 3 -> -1
 * Example 3: nums = [1], target = 0                   -> -1
 *
 * Constraints:
 * - 1 <= nums.length <= 5000
 * - -10^4 <= nums[i] <= 10^4
 * - All values of `nums` are unique (strictly increasing within each sorted piece).
 * - `nums` is an ascending array that is possibly rotated (`k = 0` / unrotated is possible!).
 * - -10^4 <= target <= 10^4
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Are all elements in `nums` strictly unique (no duplicates)?
 *    -> Critical: uniqueness guarantees `nums[low] <= nums[mid]` unambiguously tells us whether `[low, mid]` is sorted; duplicates (LeetCode 81) break this when `nums[low] == nums[mid] == nums[high]`.
 * 2. Can `nums` be completely unrotated (`k == 0`, e.g., `[1, 2, 3, 4, 5]`)?
 *    -> Prevents assuming a pivot drop always exists inside `(0, n - 1)` and ensures our logic handles monotonically increasing arrays cleanly.
 * 3. What should be returned if `target` is absent or if `nums` is empty/null?
 *    -> Confirms `-1` is the sentinel return value for missing targets and defensive empty checks.
 * 4. Should we return the index in the *rotated* array `nums` (not the original unrotated index)?
 *    -> Confirms `4` (index of `0` in `[4, 5, 6, 7, 0, 1, 2]`), not `0`.
 * 5. Is `nums` read-only, and are we restricted to O(1) auxiliary space (no unrotating into a copy)?
 *    -> Rules out allocating an O(N) auxiliary unrotated array and steers directly toward in-place O(log N) binary search.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * Locate `target` in an array consisting of at most two ascending pieces
 * (`[high-segment ... pivot-max]` followed by `[pivot-min ... low-segment]`).
 * The binding constraint is **O(log N) runtime**, which forbids scanning all
 * elements linearly in O(N).
 *
 * --- APPROACH 1: Linear Scan (Brute Force) ---
 * 0. Idea & Intuition:
 *    Walk from index `0` to `n - 1` and return `i` as soon as `nums[i] == target`.
 * 1. What I'd naturally try:
 *    `for (int i = 0; i < nums.length; i++) if (nums[i] == target) return i; return -1;`
 * 2. Why it works:
 *    Inspecting every index guarantees finding `target` regardless of where the
 *    rotation pivot sits.
 * 3. Why it's too slow/costly:
 *    Completely ignores the piecewise sorted structure of `nums` and violates
 *    the mandatory O(log N) requirement.
 * 4. What work is being repeated / wasted:
 *    Checking every index one-by-one even when comparing `target` against a
 *    sorted half's endpoints `[nums[low], nums[mid]]` could discard half the
 *    array in one step.
 * 5. Property/observation that removes the bottleneck:
 *    A rotated sorted array is just **two sorted subarrays** joined at the
 *    minimum element (`pivot`). If we find `pivot` first, we know exactly
 *    which sorted subarray can hold `target` and can run vanilla binary search!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (`target` absent or at `n - 1`), the loop inspects all N elements.
 *    Space Complexity: O(1) — because only one primitive loop index `i` is allocated.
 *
 * --- APPROACH 2: Two-Pass Binary Search — Find Pivot First, Then Search Half (Intermediate) ---
 * 0. Idea & Intuition:
 *    Pass 1: Use binary search to find `pivotIdx` (the index of the minimum
 *    element, where rotation occurred).
 *    Pass 2: Now `[0, pivotIdx - 1]` and `[pivotIdx, n - 1]` are both purely
 *    ascending! Compare `target` with `nums[n - 1]` to pick which sorted slice
 *    to run standard binary search on.
 * 1. What I'd naturally try:
 *    Find `pivotIdx` via binary search comparing `nums[mid]` with `nums[n - 1]`,
 *    then run standard binary search on `[0, pivotIdx - 1]` or `[pivotIdx, n - 1]`.
 * 2. Why it works:
 *    Every element in `[0, pivotIdx - 1]` is strictly greater than `nums[n - 1]`,
 *    while every element in `[pivotIdx, n - 1]` is `<= nums[n - 1]`. Splitting at
 *    `pivotIdx` restores standard monotonic binary search.
 * 3. Why it's suboptimal (practical / constant-factor drawback):
 *    Asymptotically it *is* O(log N) time and O(1) space, so it passes!
 *    However, it requires **two separate binary searches** (up to `2 log2 N`
 *    comparisons) and careful boundary wiring when `pivotIdx == 0` (unrotated
 *    array, where `[0, pivotIdx - 1]` is empty).
 * 4. What work is being repeated:
 *    We don't actually need to locate the exact pivot index before making progress!
 *    At *any* midpoint `mid` in a single binary search, **at least one of the two
 *    halves (`[low, mid]` or `[mid, high]`) is guaranteed to be completely sorted!**
 * 5. Property/observation that removes the bottleneck:
 *    Because there is at most *one* rotation drop (`max -> min`) in the entire
 *    array, splitting `[low, high]` at `mid` puts that single drop in *at most one*
 *    half. Therefore, the other half has no drop—it is strictly ascending!
 *    We can test whether the sorted half contains `target` using simple range
 *    bounds (`nums[low] <= target < nums[mid]` or `nums[mid] < target <= nums[high]`)
 *    and discard half the array on every single step in **one pass**!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(log N) — because two sequential binary searches take `O(log N) + O(log N) = O(log N)` time.
 *    Space Complexity: O(1) — because only primitive integer pointers are used.
 *
 * --- APPROACH 3: Single-Pass Binary Search by Identifying the Sorted Half (Optimal) ---
 * 0. Idea & Intuition:
 *    Maintain `[low, high]` and an explicit `int answer = -1;`.
 *    At each `mid`:
 *    1. If `nums[mid] == target`, record `answer = mid` and `break` (values are unique!).
 *    2. Otherwise, check which half is sorted:
 *       - **Case A (`nums[low] <= nums[mid]`):** The left half `[low, mid]` is
 *         strictly sorted! Check if `target` lies inside `[nums[low], nums[mid])`:
 *         - If `nums[low] <= target && target < nums[mid]` -> `high = mid - 1`
 *         - Else -> `low = mid + 1`
 *       - **Case B (`nums[low] > nums[mid]`):** The pivot drop is inside `[low, mid]`,
 *         which guarantees the right half `[mid, high]` is strictly sorted!
 *         Check if `target` lies inside `(nums[mid], nums[high]]`:
 *         - If `nums[mid] < target && target <= nums[high]` -> `low = mid + 1`
 *         - Else -> `high = mid - 1`
 * 1. What I'd naturally try:
 *    One `while (low <= high)` loop with the exact `if (nums[low] <= nums[mid])`
 *    branch above and explicit `answer = -1` returned at the end.
 * 2. Why it works:
 *    In a sorted array rotated at most once with distinct elements, for any
 *    `low <= mid <= high`, either `nums[low] <= nums[mid]` (meaning no drop
 *    occurred between `low` and `mid`, so every value in `[low, mid]` is
 *    monotonically ordered between `nums[low]` and `nums[mid]`) or `nums[low] > nums[mid]`
 *    (meaning the sole drop lies in `[low, mid]`, so `[mid, high]` has no drop
 *    and is monotonically ordered between `nums[mid]` and `nums[high]`).
 *    Testing membership in the *sorted* half is exact, so we never discard the
 *    side containing `target`.
 * 3. Why it's fast/lean enough:
 *    Halves the search space on every single iteration in **one pass** (~13
 *    iterations max for `N = 5000`), using zero extra memory.
 * 4. What work is being repeated:
 *    None—each comparison eliminates half of the remaining candidates.
 * 5. Final Cost:
 *    Time Complexity: O(log N) — because a single binary search loop halves `[low, high]` on every step (`ceil(log2(N + 1))` iterations, O(1) work per step).
 *    Space Complexity: O(1) — because only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`) are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Single-Pass Binary Search identifying the sorted half, with an
 *    explicit `answer = -1` variable).
 *    Why: It is cleaner, shorter (~22 lines), faster in constant factors than
 *    two-pass pivot search, handles unrotated arrays (`k = 0`) seamlessly
 *    without special cases, and avoids post-loop `low`/`high` confusion.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - Unrotated array (`k == 0`):
 *   e.g., `nums = [1, 2, 3, 4, 5], target = 4` -> `nums[low] <= nums[mid]` is always true; behaves identically to standard binary search -> returns `3`.
 * - Single-element array (`nums.length == 1`):
 *   e.g., `nums = [1], target = 0 -> -1`; `nums = [1], target = 1 -> 0`.
 * - Two-element array (critical for `nums[low] <= nums[mid]` when `low == mid`!):
 *   e.g., `nums = [3, 1], target = 1` -> at `low=0, high=1`, `mid = 0 == low`.
 *   Because we use `<=` (`nums[low] <= nums[mid]`, i.e., `3 <= 3` TRUE), left half `[0, 0]` is treated as sorted; `3 <= 1 && 1 < 3` is FALSE -> moves `low = mid + 1 = 1` -> finds `1`!
 *   (Using `<` instead of `<=` here would treat `[3, 1]` as right-sorted and fail!)
 * - Target at the pivot maximum or pivot minimum:
 *   e.g., `nums = [4, 5, 6, 7, 0, 1, 2]`, `target = 7` (index 3) and `target = 0` (index 4).
 * - Target at index `0` or index `n - 1`:
 *   e.g., `nums = [4, 5, 6, 7, 0, 1, 2]`, `target = 4` (index 0) and `target = 2` (index 6).
 * - Target smaller than min, larger than max, or falling in the gap between `nums[n - 1]` and `nums[0]`:
 *   e.g., `nums = [4, 5, 6, 7, 0, 1, 2], target = 3` -> returns `-1`.
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "When I split a rotated sorted array at `mid`, can *both* halves
 * contain the rotation break?"
 * Correctness intuition: No! Because the array was rotated at most once, there
 * is at most **one** index where `nums[i] > nums[i + 1]`. That single break
 * lies either left of `mid` or right of `mid`—never both. Therefore, **at least
 * one half (`[low, mid]` or `[mid, high]`) is guaranteed to be normally sorted**,
 * letting us check in O(1) whether `target` sits inside that sorted interval.
 *
 * VISUAL EXAMPLE (ASCII Diagram on `nums = [4, 5, 6, 7, 0, 1, 2]`, `target = 0`):
 *
 *   Index:     0   1   2   3   4   5   6
 *   Value:   [ 4,  5,  6,  7 | 0,  1,  2 ]
 *             \_____________/ \_________/
 *              ascending #1     ascending #2
 *              (all >= 4)       (all <= 2)
 *
 *   Step 1: low=0 (4), mid=3 (7), high=6 (2)
 *           `nums[low]=4 <= nums[mid]=7` -> Left half `[4, 5, 6, 7]` is SORTED!
 *           Is `target=0` in `[4, 7)`? NO (`0 < 4`) -> Discard left, `low = 4`.
 *
 *   Step 2: low=4 (0), mid=5 (1), high=6 (2)
 *           `nums[low]=0 <= nums[mid]=1` -> Left half `[0, 1]` is SORTED!
 *           Is `target=0` in `[0, 1)`? YES (`0 <= 0 < 1`) -> Discard right, `high = 4`.
 *
 *   Step 3: low=4 (0), mid=4 (0), high=4 (0)
 *           `nums[mid] == target` (0 == 0) -> `answer = 4`, break!
 *
 * DRY RUN (Optimal Single-Pass Binary Search on `nums = [4, 5, 6, 7, 0, 1, 2]`, `target = 0`):
 *   | Iter | low | high | mid | nums[low] | nums[mid] | nums[high] | Sorted Half & Range Check                      | Action           | answer |
 *   |------|-----|------|-----|-----------|-----------|------------|------------------------------------------------|------------------|--------|
 *   | init |  0  |  6   |  -  |     -     |     -     |     -      | Initialize `answer = -1`                       | Search `[0, 6]`  |   -1   |
 *   |  1   |  0  |  6   |  3  |     4     |     7     |     2      | `4 <= 7` (Left sorted); `0 in [4, 7)` is FALSE | `low = 3 + 1 = 4`|   -1   |
 *   |  2   |  4  |  6   |  5  |     0     |     1     |     2      | `0 <= 1` (Left sorted); `0 in [0, 1)` is TRUE  | `high = 5 - 1 = 4`|  -1   |
 *   |  3   |  4  |  4   |  4  |     0     |     0     |     0      | `nums[4] == 0` -> Exact match!                 | `answer = 4`, break|  4   |
 *
 *   Edge Case Dry Run (`nums = [3, 1]`, `target = 1` — 2-element rotated array):
 *   | Iter | low | high | mid | nums[low] | nums[mid] | nums[high] | Sorted Half & Range Check                      | Action           | answer |
 *   |------|-----|------|-----|-----------|-----------|------------|------------------------------------------------|------------------|--------|
 *   |  1   |  0  |  1   |  0  |     3     |     3     |     1      | `3 <= 3` (Left sorted); `1 in [3, 3)` is FALSE | `low = 0 + 1 = 1`|   -1   |
 *   |  2   |  1  |  1   |  1  |     1     |     1     |     1      | `nums[1] == 1` -> Exact match!                 | `answer = 1`, break|  1   |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Writing `if (nums[low] < nums[mid])` instead of `if (nums[low] <= nums[mid])`:
 *    - **Fatal bug when `low == mid`!** Whenever `high == low + 1` (e.g., `nums = [3, 1]`, `target = 1`), integer division gives `mid == low`, so `nums[low] == nums[mid]`. With strict `<`, execution falls into the `else` branch, assumes `[mid, high]` (`[3, 1]`) is sorted, checks `3 < 1 && 1 <= 1` (FALSE), and moves `high = mid - 1 = -1`, missing `1` completely!
 *    - **Fix:** Always use `<=` (`nums[low] <= nums[mid]`).
 * 2. Using strict inequality on the outer boundary (`nums[low] < target` instead of `nums[low] <= target`, or `target < nums[high]` instead of `target <= nums[high]`):
 *    - If `target` sits right at `nums[low]` or `nums[high]`, strict `<` excludes the endpoint and searches the wrong half!
 *    - **Fix:** Include the outer endpoint (`nums[low] <= target && target < nums[mid]`, and `nums[mid] < target && target <= nums[high]`).
 * 3. Forgetting that `nums` might NOT be rotated (`k == 0`):
 *    - Some pivot-finding implementations divide by zero or index `pivot - 1 = -1` when the array is unrotated (`[1, 2, 3]`). Single-pass sorted-half binary search handles unrotated arrays with zero special cases.
 *
 * PATTERN RECOGNITION:
 * - "When you see a sorted array with a single structural disruption (rotation) and need O(log N) search, think **Modified Binary Search: Identify the Intact Sorted Half at `mid` and Test Range Membership**."
 * - Transfers directly to:
 *   1. LeetCode 81: Search in Rotated Sorted Array II (with duplicates—add `if (nums[low] == nums[mid] && nums[mid] == nums[high]) { low++; high--; continue; }`).
 *   2. LeetCode 153: Find Minimum in Rotated Sorted Array (find the pivot itself by comparing `nums[mid]` against `nums[high]`).
 *   3. LeetCode 162: Find Peak Element (discard the non-promising half by comparing `nums[mid]` with its neighbor).
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "A linear scan takes O(N), and finding the rotation pivot first followed by a
 * second binary search takes two passes of O(log N). We can actually do this in
 * a single O(log N) binary search pass. The key observation is that when we split
 * `[low, high]` at `mid`, because there is at most one rotation drop in the array,
 * at least one of the two halves—either `[low, mid]` or `[mid, high]`—must be
 * completely sorted. I'll maintain an explicit `answer` variable initialized to `-1`.
 * At each step, if `nums[mid] == target`, I record `answer = mid` and stop.
 * Otherwise, if `nums[low] <= nums[mid]`, the left half is sorted, so I check
 * if `target` falls in `[nums[low], nums[mid])` to decide whether to go left or
 * right; if not, the right half is sorted, so I check if `target` falls in
 * `(nums[mid], nums[high]]`. That cuts the search space in half every iteration
 * for O(log N) time and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * ----------------------------------------------------------------------------
 * Q1: What if `nums` MAY contain duplicate elements (LeetCode 81)?
 * A1: When `nums[low] == nums[mid] && nums[mid] == nums[high]` (e.g., `[1, 0, 1, 1, 1]`
 *     vs `[1, 1, 1, 0, 1]`), we cannot tell which half is sorted! In that specific
 *     case, shrink both ends inward (`low++`, `high--`) to peel off duplicate
 *     boundaries while keeping `target` safe (since `nums[mid] != target` was
 *     already checked). Average time remains O(log N), worst-case becomes O(N)
 *     when nearly all elements are identical.
 *
 * Q2: How would you find the minimum element (or rotation count `k`) instead of a target?
 * A2: Initialize `int answer = nums[0];` and compare `nums[mid]` with `nums[high]`:
 *     if `nums[mid] <= nums[high]`, `[mid, high]` is sorted so `nums[mid]` is a
 *     candidate minimum (`answer = Math.min(answer, nums[mid])`, `high = mid - 1`);
 *     otherwise the drop is strictly to the right (`low = mid + 1`). Still O(log N)
 *     time and O(1) space (LeetCode 153).
 *
 * Q3: What if `nums` was rotated `r` times to the *right* instead of `k` times to the *left*?
 * A3: Right-rotating by `r` positions produces the exact same structure as left-rotating
 *     by `(n - r) % n` positions—two ascending segments—so our exact algorithm works
 *     without changing a single line!
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class SearchInRotatedSortedArray {

    /**
     * APPROACH 1: Linear Scan (Brute Force)
     *
     * Time Complexity:  O(N) — checks every element from index 0 to N - 1 in worst case.
     * Space Complexity: O(1) — uses only one integer index variable `i`.
     */
    public static int searchLinear(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return -1;
        }
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) {
                return i;
            }
        }
        return -1;
    }

    /**
     * APPROACH 2: Two-Pass Binary Search — Locate Pivot Minimum, Then Binary Search Target (Intermediate)
     *
     * Time Complexity:  O(log N) — Pass 1 finds the minimum element's index in O(log N),
     *                   Pass 2 runs standard binary search on the chosen sorted segment in O(log N).
     * Space Complexity: O(1) — uses only primitive integer pointers.
     */
    public static int searchTwoPass(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return -1;
        }

        int n = nums.length;
        // Pass 1: Find the index of the smallest element (rotation pivot) using explicit `answer`.
        int low = 0;
        int high = n - 1;
        int pivotIdx = 0;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] <= nums[n - 1]) {
                // `mid` lies in the second sorted segment (or array is unrotated);
                // record `mid` as candidate minimum and look left for an even smaller element.
                pivotIdx = mid;
                high = mid - 1;
            } else {
                // `nums[mid] > nums[n - 1]` means `mid` is in the first (higher) segment;
                // the pivot drop must lie strictly to the right.
                low = mid + 1;
            }
        }

        // Pass 2: Choose whichever sorted subarray can contain `target` and run standard binary search.
        if (target >= nums[pivotIdx] && target <= nums[n - 1]) {
            return binarySearchRange(nums, pivotIdx, n - 1, target);
        } else {
            return binarySearchRange(nums, 0, pivotIdx - 1, target);
        }
    }

    private static int binarySearchRange(int[] nums, int low, int high, int target) {
        int answer = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                answer = mid;
                break;
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return answer;
    }

    /**
     * APPROACH 3: Single-Pass Binary Search on Sorted Half with Explicit `answer` (Optimal)
     *
     * Step-by-step Complexity:
     * - Initialization: O(1) time, O(1) space.
     * - Single Binary Search Loop: O(log N) iterations; each step determines the sorted half
     *   and performs O(1) range comparisons to discard half the remaining search space.
     *
     * Total Time Complexity:  O(log N) — at most `ceil(log2(N + 1))` iterations (~13 for N = 5000).
     * Total Space Complexity: O(1) — uses only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`).
     */
    public static int searchOptimal(int[] nums, int target) {
        if (nums == null || nums.length == 0) {
            return -1;
        }

        int low = 0;
        int high = nums.length - 1;

        // Explicit `answer` variable initialized to -1 (returned if `target` is never found).
        // Concrete example: nums = [4, 5, 6, 7, 0, 1, 2], target = 0 -> updates to 4 at mid=4 and breaks.
        int answer = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                answer = mid;
                break;
            }

            // Determine which half of `[low, high]` has NO rotation break and is strictly sorted.
            // Use `<=` (not `<`) so a 2-element window where `mid == low` treats `[low, mid]` as sorted.
            if (nums[low] <= nums[mid]) {
                // Left half `[low, mid]` is strictly sorted in ascending order.
                if (nums[low] <= target && target < nums[mid]) {
                    // `target` lies inside the sorted left interval -> discard right half.
                    high = mid - 1;
                } else {
                    // `target` is outside `[nums[low], nums[mid])` -> must lie in right half.
                    low = mid + 1;
                }
            } else {
                // Rotation drop lies in `[low, mid]`, so right half `[mid, high]` is strictly sorted.
                if (nums[mid] < target && target <= nums[high]) {
                    // `target` lies inside the sorted right interval -> discard left half.
                    low = mid + 1;
                } else {
                    // `target` is outside `(nums[mid], nums[high]]` -> must lie in left half.
                    high = mid - 1;
                }
            }
        }

        return answer;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] nums, int target, int expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Target in right segment", new int[]{4, 5, 6, 7, 0, 1, 2}, 0, 4),
            new TestCase("Example 2: Target missing in gap", new int[]{4, 5, 6, 7, 0, 1, 2}, 3, -1),
            new TestCase("Example 3: Single element (missing)", new int[]{1}, 0, -1),
            new TestCase("Edge: Single element (found)", new int[]{1}, 1, 0),
            new TestCase("Edge: Unrotated array (k = 0)", new int[]{1, 2, 3, 4, 5}, 4, 3),
            new TestCase("Edge: Two-element rotated (target right)", new int[]{3, 1}, 1, 1),
            new TestCase("Edge: Two-element rotated (target left)", new int[]{3, 1}, 3, 0),
            new TestCase("Edge: Target is pivot maximum", new int[]{4, 5, 6, 7, 0, 1, 2}, 7, 3),
            new TestCase("Edge: Target is first element (idx 0)", new int[]{4, 5, 6, 7, 0, 1, 2}, 4, 0),
            new TestCase("Edge: Target is last element (idx n-1)", new int[]{4, 5, 6, 7, 0, 1, 2}, 2, 6),
            new TestCase("Edge: Negative values included", new int[]{5, 10, -8, -4, -1, 0, 2}, -4, 3)
        );

        System.out.println("Running cross-checks across Linear, Two-Pass, and Single-Pass Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            int resLinear = searchLinear(tc.nums(), tc.target());
            int resTwoPass = searchTwoPass(tc.nums(), tc.target());
            int resOptimal = searchOptimal(tc.nums(), tc.target());

            boolean passed = (resLinear == tc.expected())
                          && (resTwoPass == tc.expected())
                          && (resOptimal == tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + tc.expected()
                    + ", got linear=" + resLinear
                    + ", twoPass=" + resTwoPass
                    + ", optimal=" + resOptimal
                );
            }

            System.out.printf("PASS | %-38s | nums=%-28s target=%-3d -> %d%n",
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
 *   Single-Pass Modified Binary Search (identifying which half `[low, mid]` or
 *   `[mid, high]` is intact/sorted at each step) with an explicit `answer` variable.
 *
 * - Key Observation:
 *   Rotating a sorted array once introduces at most one drop (`max -> min`).
 *   Splitting `[low, high]` at `mid` puts that drop in at most one half, so
 *   **at least one half is guaranteed to be strictly sorted**—allowing O(1)
 *   range membership checks (`nums[low] <= target < nums[mid]` or
 *   `nums[mid] < target <= nums[high]`) to discard half the array every iteration.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY at least one half is always sorted and how testing if
 *     `target` sits inside the sorted half cleanly decides whether to go left
 *     or right.
 *   * Memorize using `nums[low] <= nums[mid]` (with `<=`, not `<`) so 2-element
 *     windows where `mid == low` classify `[low, mid]` as sorted instead of
 *     falling into the right-sorted branch.
 *
 * - Most Common Trap:
 *   Writing `nums[low] < nums[mid]` (strict `<`), which breaks on 2-element
 *   rotated arrays like `[3, 1]` when `target = 1`.
 *
 * - One-Line Mental Trigger:
 *   "Rotated sorted array + unique elements -> one half at `mid` is always sorted;
 *   check `nums[low] <= nums[mid]`, test if `target` lies inside that sorted range,
 *   and cut the other half away."
 * ============================================================================
 */

