import java.util.*;

/**
 * ============================================================
 * 🔥 FIND PEAK ELEMENT — BINARY SEARCH (INTERVIEW TEMPLATE)
 * ============================================================
 *
 * Idea:
 * -----
 * We don't search for the peak directly.
 * Instead, we check slope direction:
 *
 * If nums[mid] > nums[mid + 1]:
 *      ↓ descending slope → peak is on LEFT (including mid)
 *
 * If nums[mid] < nums[mid + 1]:
 *      ↑ ascending slope → peak is on RIGHT
 *
 * WHY THIS WORKS?
 * --------------
 * Because array ends with -∞ on both sides,
 * a peak MUST exist.
 *
 * ============================================================
 */
class FindPeakElement {

    public static int findPeakElement(int[] nums) {

        int low = 0;
        int high = nums.length - 1;

        int answerIndex = -1; // stores potential peak

        while (low <= high) {

            int mid = low + (high - low) / 2;

            /**
             * Handle boundary safely:
             * Treat nums[n] as -∞
             */
            boolean isDescending = (mid == nums.length - 1) || (nums[mid] > nums[mid + 1]);

            if (isDescending) {
                /**
                 * We are on descending slope:
                 * Peak exists on LEFT (including mid)
                 */
                answerIndex = mid;   // possible peak
                high = mid - 1;      // try to find earlier peak
            } else {
                /**
                 * Ascending slope:
                 * Peak lies on RIGHT
                 */
                low = mid + 1;
            }
        }

        return answerIndex;
    }

    public static void main(String[] args) {
        int[] nums = {1, 2, 3, 1};

        System.out.println(findPeakElement(nums)); // Output: 2
    }
}











































/**
 * Problem Statement:
 * Given a 0-indexed integer array `nums`, find a peak element and return its index.
 * A peak element is an element that is strictly greater than its neighbors.
 * Virtual boundaries exist: nums[-1] = nums[n] = -∞.
 * If there are multiple peaks, returning the index of ANY peak is acceptable.
 * 
 * Target Complexity: O(log n)
 * 
 * Constraints:
 * - 1 <= nums.length <= 1000
 * - -2^31 <= nums[i] <= 2^31 - 1
 * - nums[i] != nums[i + 1] for all valid i.
 */
class FindPeakElement2 {

    /**
     * SOLUTION 1: Iterative Binary Search (Optimal)
     * 
     * Time Complexity: O(log n)
     * Space Complexity: O(1)
     * 
     * VISUAL EXPLANATION & LOGIC:
     * How can we use Binary Search on an UNSORTED array? 
     * Because we only need to find a "local" maximum, we can follow the upward slope.
     * 
     * Imagine the array as a terrain profile:
     * nums: [1, 2, 1, 3, 5, 6, 4]
     * 
     * Let's pick a mid point. mid = 3, nums[mid] = 3.
     * Compare it to its right neighbor: nums[mid + 1] = 5.
     * Since 3 < 5, the terrain is SLOPING UPWARD to the right. 
     * Because the boundary on the far right is -∞, if we keep going up, we MUST 
     * eventually hit a peak (either inside the array or at the very last element).
     * So, we discard the left half and move right: low = mid + 1.
     * 
     * If the terrain was SLOPING DOWNWARD (nums[mid] > nums[mid + 1]), 
     * then a peak must exist to the left (or mid itself is the peak).
     * 
     * By explicitly evaluating both neighbors, we can accurately lock in the `result`.
     */
    public static int findPeakIterative(int[] nums) {
        int n = nums.length;
        if (n == 1) return 0; // Single element is always a peak
        
        int low = 0;
        int high = n - 1;
        int result = -1; // Explicit result variable as requested

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Check if mid is strictly greater than its left and right neighbors (if they exist)
            boolean leftSmaller = (mid == 0 || nums[mid] > nums[mid - 1]);
            boolean rightSmaller = (mid == n - 1 || nums[mid] > nums[mid + 1]);

            if (leftSmaller && rightSmaller) {
                // We found a peak!
                result = mid;
                break;
            } else if (!rightSmaller) {
                // Slope is rising to the right, so a peak MUST exist in the right half
                low = mid + 1;
            } else {
                // Slope is falling to the right (rising to the left), peak MUST exist in left half
                high = mid - 1;
            }
        }

        return result;
    }

    /**
     * SOLUTION 2: Recursive Binary Search (O(log n))
     * 
     * Time Complexity: O(log n)
     * Space Complexity: O(log n) - Recursive call stack overhead.
     * 
     * EXPLANATION:
     * Translates the iterative binary search logic into a recursive function.
     * Passes the `result` explicitly down the call stack.
     */
    public static int findPeakRecursiveWrapper(int[] nums) {
        if (nums.length == 1) return 0;
        return findPeakRecursive(nums, 0, nums.length - 1, -1);
    }

    private static int findPeakRecursive(int[] nums, int low, int high, int currentResult) {
        int result = currentResult;

        if (low > high) {
            return result; // Base case
        }

        int n = nums.length;
        int mid = low + (high - low) / 2;

        boolean leftSmaller = (mid == 0 || nums[mid] > nums[mid - 1]);
        boolean rightSmaller = (mid == n - 1 || nums[mid] > nums[mid + 1]);

        if (leftSmaller && rightSmaller) {
            return mid; // Return immediately upon finding a peak
        } else if (!rightSmaller) {
            // Target is to the right
            result = findPeakRecursive(nums, mid + 1, high, result);
        } else {
            // Target is to the left
            result = findPeakRecursive(nums, low, mid - 1, result);
        }

        return result;
    }

    /**
     * SOLUTION 3: Linear Search (O(n))
     * 
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Since nums[-1] is -∞, the array starts by either going up or down.
     * We just scan from left to right. The first time the sequence drops 
     * (nums[i] > nums[i+1]), it means we just crested a hill. That index `i` is a peak.
     * If it never drops, the last element is the peak.
     */
    public static int findPeakLinear(int[] nums) {
        int result = nums.length - 1; // Default to the last element

        for (int i = 0; i < nums.length - 1; i++) {
            if (nums[i] > nums[i + 1]) {
                result = i;
                break;
            }
        }

        return result;
    }

    /**
     * SOLUTION 4: Linear Search using Java Streams
     * 
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Demonstrates modern Java functional paradigms using IntStream. 
     * Finds the first index where the element is greater than the next element.
     */
    public static int findPeakStream(int[] nums) {
        return IntStream.range(0, nums.length - 1)
                .filter(i -> nums[i] > nums[i + 1])
                .findFirst()
                .orElse(nums.length - 1); // If no drop is found, the last element is the peak
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * A Java Record that maps out the input array. 
     * Note: Because multiple peaks can exist and algorithms might find different ones, 
     * we don't hardcode an 'expected' index. Instead, we write a verifier method.
     */
    public record TestCase(int[] nums) {}

    /**
     * Verifier method to check if a returned index is a valid peak.
     */
    private static boolean isValidPeak(int[] nums, int index) {
        if (index < 0 || index >= nums.length) return false;
        boolean leftSmaller = (index == 0 || nums[index] > nums[index - 1]);
        boolean rightSmaller = (index == nums.length - 1 || nums[index] > nums[index + 1]);
        return leftSmaller && rightSmaller;
    }

    public static void main(String[] args) {
        // Defined Test Cases reflecting boundaries, multiple peaks, and slopes
        TestCase[] testCases = {
            new TestCase(new int[]{1, 2, 3, 1}),             // Single clear peak in middle
            new TestCase(new int[]{1, 2, 1, 3, 5, 6, 4}),    // Multiple peaks (index 1 and 5)
            new TestCase(new int[]{1, 2, 3, 4, 5}),          // Strictly increasing (last element is peak)
            new TestCase(new int[]{5, 4, 3, 2, 1}),          // Strictly decreasing (first element is peak)
            new TestCase(new int[]{1}),                      // Single element array
            new TestCase(new int[]{2, 1}),                   // Two elements, decreasing
            new TestCase(new int[]{1, 2})                    // Two elements, increasing
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            int[] arr = tc.nums();
            
            int resIterative = findPeakIterative(arr);
            int resRecursive = findPeakRecursiveWrapper(arr);
            int resLinear    = findPeakLinear(arr);
            int resStream    = findPeakStream(arr);

            boolean passed = isValidPeak(arr, resIterative) &&
                             isValidPeak(arr, resRecursive) &&
                             isValidPeak(arr, resLinear) &&
                             isValidPeak(arr, resStream);

            // Formatting output for neatness
            String arrStr = Arrays.toString(arr);
            if (arrStr.length() > 25) arrStr = arrStr.substring(0, 22) + "...]";

            System.out.printf("Test %d | Array: %-25s | Iterative Peak Index: %-2d | Passed: %b%n",
                    i + 1, arrStr, resIterative, passed);
            
            if (!passed) {
                System.out.printf("   [Failed] Iter: %d (Valid: %b), Rec: %d, Lin: %d, Stream: %d%n",
                        resIterative, isValidPeak(arr, resIterative), resRecursive, resLinear, resStream);
            }
        }
    }
}









































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 162: FIND PEAK ELEMENT
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * A peak element is an element that is strictly greater than its neighbors.
 * Given a 0-indexed integer array `nums`, find a peak element, and return its
 * index. If the array contains multiple peaks, return the index to any of the
 * peaks.
 * You may imagine that `nums[-1] = nums[n] = -infinity`. In other words, an
 * element is always considered to be strictly greater than a neighbor that is
 * outside the array.
 * You must write an algorithm that runs in O(log n) time.
 *
 * Example 1: nums = [1, 2, 3, 1]          -> 2  (nums[2] = 3 > 2 and 3 > 1)
 * Example 2: nums = [1, 2, 1, 3, 5, 6, 4] -> 5  (or 1; nums[5] = 6, nums[1] = 2)
 *
 * Constraints:
 * - 1 <= nums.length <= 1000
 * - -2^31 <= nums[i] <= 2^31 - 1
 * - `nums[i] != nums[i + 1]` for all valid `i` (no adjacent duplicates!).
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Are adjacent elements guaranteed to be strictly unequal (`nums[i] != nums[i + 1]`)?
 *    -> Crucial: without equal neighbors (`[2, 2, 2]`), every slope strictly rises or falls, guaranteeing an O(log N) binary search direction; equal neighbors create flat plateaus where O(log N) fails.
 * 2. Should we return the **index** of a peak element rather than its value?
 *    -> Prevents returning `nums[answer]` instead of `answer`, especially since multiple distinct peaks can have different values.
 * 3. When multiple peaks exist, can we return **any** valid peak index (no tie-breaking like leftmost or global maximum required)?
 *    -> Confirms we can stop at the first peak found rather than searching the entire array for the tallest or earliest peak (which would force O(N)).
 * 4. Do boundary elements (`index 0` and `index n - 1`) only need to beat their single inside neighbor because `nums[-1] = nums[n] = -infinity`?
 *    -> Ensures a single-element array `[x]` returns index `0`, and strictly monotonic arrays `[1, 2, 3]` or `[3, 2, 1]` have valid boundary peaks.
 * 5. Can `nums[i]` take the full 32-bit signed integer range including `Integer.MIN_VALUE` (`-2^31`)?
 *    -> Rules out using `Integer.MIN_VALUE` as a sentinel for `nums[-1]` / `nums[n]` (since `nums[0]` itself could equal `Integer.MIN_VALUE` and would tie instead of beating `-infinity`!).
 * 6. Is `nums` read-only, and are we expected to use O(1) auxiliary space?
 *    -> Confirms iterative in-place index pointers (`low`, `high`, `mid`, `answer`) rather than recursion (O(log N) stack) or auxiliary structures.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * Find *any* local maximum index in an **unsorted** array where adjacent values
 * never tie and boundaries drop off to `-infinity`. The binding constraint is
 * **O(log N) runtime**, which forbids inspecting every element in O(N)—meaning
 * we must apply binary search even though `nums` is NOT sorted!
 *
 * --- APPROACH 1: Full Neighbor-Check Scan (Brute Force) ---
 * 0. Idea & Intuition:
 *    Visit every index `i` from `0` to `n - 1` and explicitly verify both
 *    conditions: `(i == 0 || nums[i] > nums[i - 1])` AND
 *    `(i == n - 1 || nums[i] > nums[i + 1])`. Return the first `i` that passes.
 * 1. What I'd naturally try:
 *    A single `for` loop checking both left and right neighbor conditions at
 *    every index `i`.
 * 2. Why it works:
 *    Directly tests the mathematical definition of a peak at every position, and
 *    since any finite array with `-infinity` ends has at least one maximum, it
 *    is guaranteed to return a valid index.
 * 3. Why it's too slow/costly:
 *    When the peak sits at `n - 1` (e.g., `[1, 2, 3, ..., N]`), it inspects all
 *    `N` elements in O(N) time, violating the required O(log N) complexity.
 * 4. What work is being repeated / wasted:
 *    Checking `nums[i] > nums[i - 1]` at every step! If we walked from `0` to
 *    `i` without already returning, we *already know* `nums[i - 1] < nums[i]`!
 * 5. Property/observation that removes the bottleneck:
 *    First, we only ever need to check the *right* neighbor (`nums[i] > nums[i + 1]`)
 *    during a left-to-right scan. Second—and far deeper—if `nums[mid] < nums[mid + 1]`,
 *    the array is currently **climbing uphill** to the right. Because the array
 *    must eventually drop to `-infinity` at index `n`, that uphill climb *must*
 *    hit a peak somewhere in `[mid + 1, n - 1]`!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (peak at index `N - 1`), the loop checks all N elements and both neighbors at each index.
 *    Space Complexity: O(1) — because only one primitive loop index `i` is allocated.
 *
 * --- APPROACH 2: Single-Condition First-Drop Scan (Intermediate Linear) ---
 * 0. Idea & Intuition:
 *    Start at `i = 0`. Since `nums[-1] = -infinity`, `0` already beats its left
 *    boundary. Walk right while the sequence climbs (`nums[i] < nums[i + 1]`).
 *    The very first index `i` where `nums[i] > nums[i + 1]` beats both its left
 *    neighbor (because we climbed up to `i`) and its right neighbor (`nums[i + 1]`)!
 *    If we reach `n - 1` still climbing, `n - 1` beats `n - 2` and `nums[n] = -infinity`.
 * 1. What I'd naturally try:
 *    `for (int i = 0; i < nums.length - 1; i++) if (nums[i] > nums[i + 1]) return i; return nums.length - 1;`
 * 2. Why it works:
 *    Every step `0 -> 1 -> ... -> i` verified `nums[k - 1] < nums[k]`, so the
 *    first downward step `nums[i] > nums[i + 1]` is guaranteed to be a peak.
 * 3. Why it's too slow/costly:
 *    Still O(N) worst-case when `nums` is strictly increasing (`[1, 2, ..., N]`),
 *    failing the mandatory O(log N) requirement.
 * 4. What work is being repeated:
 *    Climbing uphill one step at a time (`i = 0, 1, 2, ...`) instead of jumping
 *    to `mid` and asking "am I currently on an uphill slope or a downhill slope?"
 * 5. Property/observation that removes the bottleneck:
 *    **Guaranteed Existence via Boundary Drop-off (`nums[-1] = nums[n] = -infinity`):**
 *    At any `mid` in `[0, n - 2]`, compare `nums[mid]` with `nums[mid + 1]`:
 *    - **Uphill (`nums[mid] < nums[mid + 1]`):** `mid + 1` is strictly higher
 *      than `mid`. Even if the array keeps climbing all the way to `n - 1`,
 *      `nums[n] = -infinity` forces a drop at `n - 1`. Therefore, `[mid + 1, high]`
 *      is *mathematically guaranteed* to contain at least one peak! We can discard
 *      `[low, mid]` completely (`low = mid + 1`).
 *    - **Downhill (`nums[mid] > nums[mid + 1]`):** `mid` is already strictly
 *      higher than `mid + 1`! Even if the array climbed all the way from `low`
 *      to `mid`, `nums[low - 1]` (or `-infinity` at `0`) is lower, so `[low, mid]`
 *      is *mathematically guaranteed* to contain at least one peak (possibly `mid`
 *      itself!). We save `answer = mid` and search `[low, mid - 1]`!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because on a strictly ascending array `[1, 2, ..., N]`, the loop performs `N - 1` iterations before returning `N - 1`.
 *    Space Complexity: O(1) — because only one primitive loop index `i` is used.
 *
 * --- APPROACH 3: Binary Search on Slope Direction with Explicit `answer` (Optimal) ---
 * 0. Idea & Intuition:
 *    Notice how clean this becomes with an explicit `answer` variable:
 *    Initialize `int answer = nums.length - 1;` (which is the exact answer if
 *    every probe `mid` in `[0, n - 2]` is uphill!).
 *    Binary search `low = 0` to `high = nums.length - 2`:
 *    - If `nums[mid] > nums[mid + 1]` (downhill slope):
 *      `mid` beats its right neighbor! So `mid` is a valid candidate peak (or
 *      an earlier peak exists to its left). Record `answer = mid` and shrink
 *      left (`high = mid - 1`).
 *    - Else (`nums[mid] < nums[mid + 1]`, uphill slope):
 *      `mid` cannot be a peak, and a peak is guaranteed to exist in `[mid + 1, n - 1]`.
 *      Move right (`low = mid + 1`).
 * 1. What I'd naturally try:
 *    Search `[0, n - 2]` with `int answer = n - 1;`, saving `answer = mid` whenever
 *    `nums[mid] > nums[mid + 1]` and moving `high = mid - 1`, otherwise `low = mid + 1`.
 * 2. Why it works:
 *    Maintain the loop invariant: **at the start of every iteration, either a
 *    peak exists inside `[low, high]`, OR `answer` is already a valid peak!**
 *    - Initially, `answer = n - 1` is a valid peak if `nums[n - 2] < nums[n - 1]`;
 *      otherwise a peak exists in `[0, n - 2]`.
 *    - When `nums[mid] > nums[mid + 1]`: if `mid == low` (or `nums[mid - 1] < nums[mid]`),
 *      `mid` itself is a peak, so setting `answer = mid` captures a true peak;
 *      otherwise `nums[mid - 1] > nums[mid]`, which guarantees a peak inside
 *      `[low, mid - 1]`. Either way, the invariant holds!
 *    - When `nums[mid] < nums[mid + 1]`: `nums[mid + 1] > nums[mid]`, so either
 *      `mid + 1 == high` (if `high == n - 2`, `mid + 1 = n - 1`, which is `answer`!)
 *      or a peak exists inside `[mid + 1, high]`. The invariant holds!
 *    - When `low > high`, `[low, high]` is empty, so `answer` MUST be a valid peak!
 * 3. Why it's fast/lean enough:
 *    Cuts `[0, N - 2]` in half every step (~10 iterations for `N = 1000`, ~30
 *    iterations for `N = 10^9`), with zero auxiliary memory.
 * 4. What work is being repeated:
 *    None—each comparison eliminates half of the remaining indices.
 * 5. Practical implementation note (Iterative vs Recursive):
 *    Iterative binary search runs in O(1) space; recursive binary search uses
 *    O(log N) call-stack space. Always prefer iterative here.
 * 6. Final Cost:
 *    Time Complexity: O(log N) — because binary search halves the range `[0, N - 2]` on every step (`ceil(log2(N))` iterations, O(1) work per iteration).
 *    Space Complexity: O(1) — because only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`) are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Iterative Binary Search on Slope Direction with explicit
 *    `int answer = nums.length - 1`).
 *    Why: It meets the mandatory O(log N) runtime with O(1) space, avoids
 *    `mid + 1` out-of-bounds checks completely by bounding `high = n - 2`, handles
 *    `n == 1` and strictly ascending arrays automatically via `answer = n - 1`,
 *    and avoids `high = mid` infinite-loop / post-loop pointer bugs.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - Single-element array (`nums.length == 1`):
 *   e.g., `nums = [42]` -> `high = -1`, loop skipped, `answer = 0` returned immediately.
 * - Strictly increasing array (peak at `n - 1`):
 *   e.g., `nums = [1, 2, 3, 4, 5]` -> `nums[mid] < nums[mid + 1]` always true -> `answer` stays `4` -> returns `4`.
 * - Strictly decreasing array (peak at `0`):
 *   e.g., `nums = [5, 4, 3, 2, 1]` -> `nums[mid] > nums[mid + 1]` always true -> `answer` updates down to `0` -> returns `0`.
 * - Two-element arrays (ascending & descending):
 *   e.g., `nums = [1, 2] -> 1`; `nums = [2, 1] -> 0`.
 * - Multiple peaks (valley in middle):
 *   e.g., `nums = [3, 1, 3]` -> returns `0` or `2` (both valid peaks).
 * - `Integer.MIN_VALUE` (`-2147483648`) at array boundaries:
 *   e.g., `nums = [Integer.MIN_VALUE]` -> returns `0`; `nums = [Integer.MIN_VALUE, Integer.MIN_VALUE + 1]` -> returns `1`.
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "How can binary search work on an **unsorted** array?"
 * Correctness intuition: Binary search does NOT require a sorted array—it
 * only requires a **decisive rule that eliminates half the search space while
 * guaranteeing a valid answer survives in the remaining half**! Because both
 * ends of `nums` drop to `-infinity` and adjacent values never tie, any
 * uphill step (`nums[mid] < nums[mid + 1]`) guarantees a peak to the right,
 * and any downhill step (`nums[mid] > nums[mid + 1]`) guarantees a peak at
 * `mid` or to its left.
 *
 * VISUAL EXAMPLE (ASCII Diagram on `nums = [1, 2, 1, 3, 5, 6, 4]`):
 *
 *   Height profile:
 *                        6 (idx 5) <-- PEAK
 *                      5   4 (idx 6)
 *                    3
 *       2 (idx 1) <-- PEAK
 *     1       1
 *   -inf                         -inf
 *   idx: 0   1   2   3   4   5   6
 *
 *   Step 1: low=0, high=5 -> mid=2 (val=1), mid+1=3 (val=3):
 *           `1 < 3` (UPHILL!) -> peak guaranteed in `[3..6]` -> `low = 3`.
 *   Step 2: low=3, high=5 -> mid=4 (val=5), mid+1=5 (val=6):
 *           `5 < 6` (UPHILL!) -> peak guaranteed in `[5..6]` -> `low = 5`.
 *   Step 3: low=5, high=5 -> mid=5 (val=6), mid+1=6 (val=4):
 *           `6 > 4` (DOWNHILL!) -> save `answer = 5`, `high = 4` -> loop ends -> returns `5`!
 *
 * DRY RUN (Optimal Approach on `nums = [1, 2, 1, 3, 5, 6, 4]`, `n = 7`):
 *   | Iter | low | high | mid | nums[mid] | nums[mid+1] | Slope Direction (`nums[mid] > nums[mid+1]`) | Action                    | answer |
 *   |------|-----|------|-----|-----------|-------------|---------------------------------------------|---------------------------|--------|
 *   | init |  0  |  5   |  -  |     -     |      -      | Initialize `answer = n - 1 = 6`             | Search `[0, n - 2]`       |   6    |
 *   |  1   |  0  |  5   |  2  |     1     |      3      | `1 > 3` FALSE (Uphill -> go right)          | `low = 2 + 1 = 3`         |   6    |
 *   |  2   |  3  |  5   |  4  |     5     |      6      | `5 > 6` FALSE (Uphill -> go right)          | `low = 4 + 1 = 5`         |   6    |
 *   |  3   |  5  |  5   |  5  |     6     |      4      | `6 > 4` TRUE  (Downhill -> save & go left)  | `answer = 5`, `high = 4`  |   5    |
 *   | end  |  5  |  4   |  -  |     -     |      -      | `low > high` -> terminate, return `answer`  | Return `5` (`nums[5] = 6`)|   5    |
 *
 *   Second Dry Run (Strictly Descending: `nums = [5, 4, 3, 2, 1]`, `n = 5`):
 *   | Iter | low | high | mid | nums[mid] | nums[mid+1] | Slope Direction (`nums[mid] > nums[mid+1]`) | Action                    | answer |
 *   |------|-----|------|-----|-----------|-------------|---------------------------------------------|---------------------------|--------|
 *   | init |  0  |  3   |  -  |     -     |      -      | Initialize `answer = 4`                     | Search `[0, 3]`           |   4    |
 *   |  1   |  0  |  3   |  1  |     4     |      3      | `4 > 3` TRUE  (Downhill)                    | `answer = 1`, `high = 0`  |   1    |
 *   |  2   |  0  |  0   |  0  |     5     |      4      | `5 > 4` TRUE  (Downhill)                    | `answer = 0`, `high = -1` |   0    |
 *   | end  |  0  | -1   |  -  |     -     |      -      | `low > high` -> terminate, return `answer`  | Return `0` (`nums[0] = 5`)|   0    |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Checking `nums[mid - 1]` and `nums[mid + 1]` inside the loop without boundary guards:
 *    - When `mid == 0` or `mid == n - 1`, accessing `nums[mid - 1]` or `nums[mid + 1]` throws `ArrayIndexOutOfBoundsException`!
 *    - **Fix:** Search `low = 0` to `high = nums.length - 2` and initialize `int answer = nums.length - 1;`. Every `mid` in `[0, n - 2]` is guaranteed to have a valid right neighbor `mid + 1 <= n - 1`, and you never even need to inspect `nums[mid - 1]`!
 * 2. Using `Integer.MIN_VALUE` as a sentinel for `nums[-1]` or `nums[n]`:
 *    - Constraint `-2^31 <= nums[i] <= 2^31 - 1` explicitly allows `nums[0] == Integer.MIN_VALUE`! Comparing `nums[0] > Integer.MIN_VALUE` would evaluate to `false` (`-2^31 > -2^31` is false) and fail on `nums = [Integer.MIN_VALUE]`.
 * 3. Assuming `nums` has only ONE peak (like a bitonic / mountain array):
 *    - `nums` can zigzag up and down many times (`[1, 3, 2, 4, 1, 5, 2]`). Even though multiple peaks exist, always stepping uphill (`low = mid + 1` when `nums[mid] < nums[mid + 1]`) still converges on a valid peak in O(log N)!
 *
 * PATTERN RECOGNITION:
 * - "When you see a local extremum / boundary condition with `-infinity` endpoints and `nums[i] != nums[i + 1]`, think **Binary Search on Local Slope (`nums[mid]` vs `nums[mid + 1]`)**—even on an unsorted array!"
 * - Transfers directly to:
 *   1. LeetCode 852: Peak Index in a Mountain Array (exact same slope-comparison binary search).
 *   2. LeetCode 1901: Find a Peak Element II (2D matrix peak: find the column max in `mid` row, then move toward the larger vertical neighbor in O(M log N) time).
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "Even though `nums` is not sorted, we can still achieve O(log N) using binary
 * search by looking at the local slope at `mid`. Because `nums[-1]` and `nums[n]`
 * are treated as `-infinity` and adjacent elements are never equal, if we are
 * on an uphill slope—meaning `nums[mid] < nums[mid + 1]`—the array has to drop
 * back down to `-infinity` at the right end, so at least one peak is guaranteed
 * to exist in `[mid + 1, n - 1]`. Conversely, if we are on a downhill slope—
 * `nums[mid] > nums[mid + 1]`—then `mid` already beats its right neighbor, so
 * either `mid` itself is a peak or one exists to its left. To keep index access
 * completely bounds-safe, I'll initialize an explicit `answer` variable to
 * `n - 1` and binary search `mid` over `[0, n - 2]`. Whenever `nums[mid] > nums[mid + 1]`,
 * I record `answer = mid` and search left (`high = mid - 1`); otherwise I search
 * right (`low = mid + 1`). That gives us O(log N) time and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * ----------------------------------------------------------------------------
 * Q1: What if adjacent elements CAN be equal (`nums[i] == nums[i + 1]`)?
 * A1: O(log N) is no longer possible in the worst case! Consider an array of `N - 1`
 *     copies of `1` with a single `2` hidden at an unknown index (`[1, 1, ..., 2, ..., 1]`).
 *     At `mid`, `nums[mid] == nums[mid + 1] == 1` gives zero information about
 *     whether `2` is to the left or right, forcing an O(N) linear scan in the
 *     worst case.
 *
 * Q2: How would you find the **global maximum** peak (the tallest peak) instead
 *     of *any* local peak?
 * A2: Because an arbitrary unsorted array can have multiple peaks of arbitrary
 *     heights hidden in either half (`[10, 1, 2, 1, 99]`), binary search can drop
 *     into a smaller local peak (`10`) and miss the global peak (`99`). Finding
 *     the global maximum requires inspecting all `N` elements in O(N) time and
 *     O(1) space.
 *
 * Q3: How does this generalize to a 2D grid (`M x N` matrix, LeetCode 1901)?
 * A3: Binary search on rows (`low = 0, high = M - 1`): at `midRow`, scan all `N`
 *     columns in O(N) time to find the column `maxCol` with the largest value in
 *     `midRow`. Compare `mat[midRow][maxCol]` against `mat[midRow + 1][maxCol]`:
 *     if `mat[midRow][maxCol] > mat[midRow + 1][maxCol]`, record `answerRow = midRow`
 *     and search upper rows (`high = midRow - 1`), else search lower rows
 *     (`low = midRow + 1`). Total time: O(N log M) (or O(M log N) by splitting
 *     the longer dimension).
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class FindPeakElement {

    /**
     * APPROACH 1: Full Neighbor-Check Scan (Brute Force)
     *
     * Time Complexity:  O(N) — inspects every index from 0 to N - 1 in the worst case.
     * Space Complexity: O(1) — uses only primitive integer index `i`.
     */
    public static int findPeakBruteForce(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            boolean greaterThanLeft = (i == 0) || (nums[i] > nums[i - 1]);
            boolean greaterThanRight = (i == n - 1) || (nums[i] > nums[i + 1]);
            if (greaterThanLeft && greaterThanRight) {
                return i;
            }
        }
        return -1; // Unreachable given problem constraints.
    }

    /**
     * APPROACH 2: First-Downhill-Step Linear Scan (Intermediate)
     *
     * Time Complexity:  O(N) — returns early at the first drop, but scans all N
     *                   elements when `nums` is strictly ascending.
     * Space Complexity: O(1) — uses only primitive loop index `i`.
     */
    public static int findPeakFirstDrop(int[] nums) {
        for (int i = 0; i < nums.length - 1; i++) {
            // Since we climbed past `0 .. i - 1` without dropping, `nums[i] > nums[i - 1]` already holds.
            // Thus the first index where `nums[i] > nums[i + 1]` is guaranteed to be a local peak.
            if (nums[i] > nums[i + 1]) {
                return i;
            }
        }
        // Never dropped -> strictly ascending array -> last element beats `nums[n - 2]` and `-infinity`.
        return nums.length - 1;
    }

    /**
     * APPROACH 3: Binary Search on Local Slope with Explicit `answer` Variable (Optimal)
     *
     * Step-by-step Complexity:
     * - Initialization: O(1) time, O(1) space.
     * - Binary Search Loop: O(log N) iterations over `[0, N - 2]`; each iteration performs
     *   a single O(1) comparison `nums[mid] > nums[mid + 1]`.
     *
     * Total Time Complexity:  O(log N) — halves `[0, N - 2]` on every step (~10 steps for N = 1000).
     * Total Space Complexity: O(1) — uses only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`).
     */
    public static int findPeakOptimal(int[] nums) {
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("Input array must be non-empty.");
        }

        int low = 0;
        // Upper bound is `nums.length - 2` so `mid + 1` is ALWAYS in bounds (`<= nums.length - 1`).
        int high = nums.length - 2;

        // Explicit `answer` variable initialized to `nums.length - 1`:
        // Covers `nums.length == 1` (loop skipped -> returns 0) and strictly ascending arrays
        // where every `mid` has `nums[mid] < nums[mid + 1]` (returns `n - 1`).
        // Concrete example: nums = [1, 2, 1, 3, 5, 6, 4] -> `answer` starts at 6, updates to 5 at mid=4/5, and is returned.
        int answer = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] > nums[mid + 1]) {
                // Downhill slope: `mid` is strictly greater than its right neighbor `mid + 1`.
                // Either `mid` itself is a peak, or an earlier peak exists in `[low, mid - 1]`.
                // Save `mid` as our best-so-far candidate and keep searching left.
                answer = mid;
                high = mid - 1;
            } else {
                // Uphill slope (`nums[mid] < nums[mid + 1]`, since adjacent values never tie):
                // Because `nums[n] = -infinity`, climbing upward guarantees a peak in `[mid + 1, n - 1]`.
                low = mid + 1;
            }
        }

        return answer;
    }

    /**
     * Helper to validate that a returned index `idx` is a genuine peak in `nums`,
     * since multiple peaks may exist and different valid algorithms may return different peaks.
     */
    private static boolean isValidPeak(int[] nums, int idx) {
        if (idx < 0 || idx >= nums.length) {
            return false;
        }
        boolean leftOk = (idx == 0) || (nums[idx] > nums[idx - 1]);
        boolean rightOk = (idx == nums.length - 1) || (nums[idx] > nums[idx + 1]);
        return leftOk && rightOk;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] nums) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Single mountain peak", new int[]{1, 2, 3, 1}),
            new TestCase("Example 2: Multiple peaks", new int[]{1, 2, 1, 3, 5, 6, 4}),
            new TestCase("Edge: Single element array", new int[]{42}),
            new TestCase("Edge: Strictly increasing (peak at n-1)", new int[]{1, 2, 3, 4, 5}),
            new TestCase("Edge: Strictly decreasing (peak at 0)", new int[]{5, 4, 3, 2, 1}),
            new TestCase("Edge: Two elements ascending", new int[]{1, 2}),
            new TestCase("Edge: Two elements descending", new int[]{2, 1}),
            new TestCase("Edge: Valley with two boundary peaks", new int[]{10, 2, 10}),
            new TestCase("Edge: Integer.MIN_VALUE boundary", new int[]{Integer.MIN_VALUE}),
            new TestCase("Edge: Integer.MIN_VALUE climbing", new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE + 1})
        );

        System.out.println("Running cross-checks across Brute Force, First-Drop Scan, and Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            int idxBrute = findPeakBruteForce(tc.nums());
            int idxDrop = findPeakFirstDrop(tc.nums());
            int idxOptimal = findPeakOptimal(tc.nums());

            boolean passed = isValidPeak(tc.nums(), idxBrute)
                          && isValidPeak(tc.nums(), idxDrop)
                          && isValidPeak(tc.nums(), idxOptimal);

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "] on " + Arrays.toString(tc.nums())
                    + ": got brute=" + idxBrute
                    + ", drop=" + idxDrop
                    + ", optimal=" + idxOptimal
                );
            }

            System.out.printf("PASS | %-38s | nums=%-26s -> idx=%d (val=%d)%n",
                tc.name(), Arrays.toString(tc.nums()), idxOptimal, tc.nums()[idxOptimal]);
        }

        System.out.println("\nAll " + testCases.size() + " test cases returned valid peaks across all 3 approaches!");
    }
}

/*
 * ----------------------------------------------------------------------------
 * 7. SUMMARY
 * ----------------------------------------------------------------------------
 * - Core Pattern:
 *   Binary Search on Local Slope (`nums[mid]` vs `nums[mid + 1]`) over `[0, n - 2]`
 *   with an explicit `answer` variable initialized to `n - 1`.
 *
 * - Key Observation:
 *   Binary search doesn't require global sortedness—only a rule that discards
 *   half the array while preserving a guaranteed solution. Because `nums[-1] = nums[n] = -infinity`
 *   and `nums[i] != nums[i + 1]`, climbing uphill (`nums[mid] < nums[mid + 1]`)
 *   guarantees a peak to the right, while stepping downhill (`nums[mid] > nums[mid + 1]`)
 *   guarantees a peak at `mid` or to its left.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY stepping toward the higher neighbor (`mid + 1` when uphill,
 *     `mid` or left when downhill) never misses a peak.
 *   * Memorize bounding `high = nums.length - 2` with `int answer = nums.length - 1;`
 *     so `nums[mid + 1]` never goes out of bounds and `n == 1` / ascending
 *     arrays require zero special-case `if` branches.
 *
 * - Most Common Trap:
 *   Checking `nums[mid - 1]` and `nums[mid + 1]` directly inside binary search
 *   without bounding `high = n - 2`, causing `ArrayIndexOutOfBoundsException`
 *   at `mid = 0` or `mid = n - 1` (or failing when `nums[0] == Integer.MIN_VALUE`).
 *
 * - One-Line Mental Trigger:
 *   "Unsorted array + any peak in O(log N) -> search `[0, n-2]` with `answer = n-1`;
 *   if `nums[mid] > nums[mid+1]`, save `answer = mid` and go left, else go right."
 * ============================================================================
 */
