import java.util.*;

class SingleNonDuplicate {

    /**
     * ============================================================
     * 🔥 Find Single Element in Sorted Array (Binary Search)
     * ============================================================
     *
     * Intuition:
     * ----------
     * - Elements appear in pairs except one.
     * - Before the single element → pairs start at EVEN index.
     * - After the single element → pairs start at ODD index.
     *
     * We find the FIRST index where this pattern breaks.
     *
     * ------------------------------------------------------------
     * Monotonic Function:
     * ------------------------------------------------------------
     * Define:
     *   isValidPair(mid)
     *
     * True  → still in left (valid pairing region)
     * False → pattern broken → answer lies here or left
     *
     * So we are searching for:
     * 👉 FIRST FALSE
     *
     * ------------------------------------------------------------
     * Time  : O(log n)
     * Space : O(1)
     * ============================================================
     */
    public static int singleNonDuplicate(int[] nums) {

        int low = 0;
        int high = nums.length - 1;

        int answer = -1; // explicitly track result (your preferred style)

        while (low <= high) {

            int mid = low + (high - low) / 2;

            // ----------------------------------------------------
            // Edge Case: If mid itself is the answer
            // ----------------------------------------------------
            boolean isLeftSame = (mid > 0 && nums[mid] == nums[mid - 1]);
            boolean isRightSame = (mid < nums.length - 1 && nums[mid] == nums[mid + 1]);

            // If not equal to neighbors → unique element
            if (!isLeftSame && !isRightSame) {
                answer = nums[mid];
                break;
            }

            // ----------------------------------------------------
            // Normalize mid to EVEN index
            // (So we always check first element of pair)
            // ----------------------------------------------------
            if (mid % 2 == 1) {
                mid--; // shift to even index
            }

            // ----------------------------------------------------
            // Check if pair is valid
            // ----------------------------------------------------
            if (nums[mid] == nums[mid + 1]) {
                // Valid pair → unique element is on RIGHT side
                low = mid + 2;
            } else {
                // Broken pair → this could be answer
                answer = nums[mid]; // store candidate
                high = mid - 1;
            }
        }

        return answer;
    }

    // ------------------------------------------------------------
    // Driver
    // ------------------------------------------------------------
    public static void main(String[] args) {

        int[] nums = {1,1,2,3,3,4,4,8,8};

        System.out.println(singleNonDuplicate(nums)); // Output: 2
    }
}











































/**
 * Problem Statement:
 * You are given a sorted array of integers, `nums`, where all integers appear twice 
 * except for one. Find and return the single integer that appears only once.
 * 
 * Target Complexity: 
 * Time: O(log N)
 * Space: O(1)
 * 
 * Constraints:
 * - 1 <= nums.length <= 10^3 (The length will always be odd)
 * - 0 <= nums[i] <= 10^3
 */
class SingleElementInSortedArray {

    /**
     * SOLUTION 1: Iterative Binary Search (Optimal)
     * 
     * Time Complexity: O(log N)
     * Space Complexity: O(1)
     * 
     * VISUAL EXPLANATION & LOGIC:
     * We can exploit the indices of the array. Since every element appears twice 
     * (except one), the pairs follow a specific index pattern.
     * 
     * Array:   [ 1, 1, 2, 3, 3, 4, 4, 8, 8 ]
     * Indices: [ 0, 1, 2, 3, 4, 5, 6, 7, 8 ]
     * 
     * Notice the index pairs before the single element (2 at index 2):
     * - (0, 1): 1st element of pair is at an EVEN index.
     * 
     * Notice the index pairs after the single element:
     * - (3, 4): 1st element of pair is at an ODD index.
     * - (5, 6): 1st element of pair is at an ODD index.
     * 
     * Rule to find which half the single element is in:
     * If we are at `mid`, and the pair starts at an EVEN index and ends at an ODD index,
     * the sequence is intact. The single element MUST be to the right.
     * Otherwise, the sequence is broken, and the single element is to the left (or is `mid`).
     * 
     * To prevent OutOfBounds when checking mid-1 or mid+1, we evaluate the outer boundaries
     * first, then run binary search strictly from index 1 to n-2.
     */
    public static int singleNonDuplicateIterative(int[] nums) {
        int n = nums.length;
        
        // Edge Cases
        if (n == 1) return nums[0]; // Only one element in the array
        if (nums[0] != nums[1]) return nums[0]; // Single element is at the very beginning
        if (nums[n - 1] != nums[n - 2]) return nums[n - 1]; // Single element is at the very end
        
        // Binary search on the inner elements
        int low = 1;
        int high = n - 2;
        int result = -1; // Explicit result variable

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // If mid element is different from both neighbors, we found the target
            if (nums[mid] != nums[mid - 1] && nums[mid] != nums[mid + 1]) {
                result = nums[mid];
                break;
            }

            // We are on the LEFT side of the single element if:
            // - mid is even AND mid is the first part of a pair (nums[mid] == nums[mid+1])
            // - mid is odd AND mid is the second part of a pair (nums[mid] == nums[mid-1])
            if ((mid % 2 == 0 && nums[mid] == nums[mid + 1]) || 
                (mid % 2 == 1 && nums[mid] == nums[mid - 1])) {
                // The single element is further to the right
                low = mid + 1;
            } else {
                // The single element is on the left
                high = mid - 1;
            }
        }

        return result;
    }

    /**
     * SOLUTION 2: Recursive Binary Search (Optimal O(log N))
     * 
     * Time Complexity: O(log N)
     * Space Complexity: O(log N) - Recursive call stack overhead.
     * 
     * EXPLANATION:
     * Transforms the iterative parity logic into a recursive function.
     * It uses a wrapper method to handle the boundary conditions before recurring.
     */
    public static int singleNonDuplicateRecursiveWrapper(int[] nums) {
        int n = nums.length;
        if (n == 1) return nums[0];
        if (nums[0] != nums[1]) return nums[0];
        if (nums[n - 1] != nums[n - 2]) return nums[n - 1];

        return singleNonDuplicateRecursive(nums, 1, n - 2, -1);
    }

    private static int singleNonDuplicateRecursive(int[] nums, int low, int high, int currentResult) {
        int result = currentResult; // explicit tracking variable

        if (low > high) {
            return result; // Base case: crossed boundaries
        }

        int mid = low + (high - low) / 2;

        // Check if mid is the single element
        if (nums[mid] != nums[mid - 1] && nums[mid] != nums[mid + 1]) {
            return nums[mid]; // Return immediately when found
        }

        // Parity logic to divide search space
        if ((mid % 2 == 0 && nums[mid] == nums[mid + 1]) || 
            (mid % 2 == 1 && nums[mid] == nums[mid - 1])) {
            result = singleNonDuplicateRecursive(nums, mid + 1, high, result);
        } else {
            result = singleNonDuplicateRecursive(nums, low, mid - 1, result);
        }

        return result;
    }

    /**
     * SOLUTION 3: Bitwise XOR (Sub-optimal Time, Optimal Space)
     * 
     * Time Complexity: O(N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * While this violates the O(log N) constraint, XOR is the classic mathematical 
     * approach to "find the single number" problems. 
     * Properties of XOR:
     * - A ^ A = 0
     * - A ^ 0 = A
     * By XORing all numbers, every pair cancels out to 0, leaving only the single element.
     */
    public static int singleNonDuplicateXOR(int[] nums) {
        int result = 0;
        for (int num : nums) {
            result ^= num;
        }
        return result;
    }

    /**
     * SOLUTION 4: Java Streams with Reduction (Functional Approach)
     * 
     * Time Complexity: O(N)
     * Space Complexity: O(1) overhead
     * 
     * EXPLANATION:
     * Uses Java Streams to apply the bitwise XOR reduction functionally.
     * This iterates over the entire array but provides extremely clean syntax.
     */
    public static int singleNonDuplicateStream(int[] nums) {
        return Arrays.stream(nums)
                .reduce(0, (a, b) -> a ^ b);
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * A Java Record that maps out the input array and the expected output.
     */
    public record TestCase(int[] nums, int expected) {}

    public static void main(String[] args) {
        // Defined Test Cases based on constraints and edge cases
        TestCase[] testCases = {
            new TestCase(new int[]{1, 1, 2, 3, 3, 4, 4, 8, 8}, 2), // Standard case in middle
            new TestCase(new int[]{3, 3, 7, 7, 10, 11, 11}, 10),   // Single element toward the end
            new TestCase(new int[]{1}, 1),                         // Smallest possible array
            new TestCase(new int[]{1, 2, 2}, 1),                   // Single element is the first element
            new TestCase(new int[]{2, 2, 3}, 3),                   // Single element is the last element
            new TestCase(new int[]{1, 1, 2, 2, 3, 3, 4, 4, 5}, 5)  // Large sequence, last is single
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            
            int resIterative = singleNonDuplicateIterative(tc.nums());
            int resRecursive = singleNonDuplicateRecursiveWrapper(tc.nums());
            int resXOR       = singleNonDuplicateXOR(tc.nums());
            int resStream    = singleNonDuplicateStream(tc.nums());

            boolean passed = (resIterative == tc.expected()) &&
                             (resRecursive == tc.expected()) &&
                             (resXOR == tc.expected()) &&
                             (resStream == tc.expected());

            System.out.printf("Test %d | Array Length: %-2d | Expected: %-2d | Passed: %b%n",
                    i + 1, tc.nums().length, tc.expected(), passed);
            
            if (!passed) {
                System.out.printf("   [Failed on %s] Iterative: %d, Recursive: %d, XOR: %d, Stream: %d%n",
                        Arrays.toString(tc.nums()), resIterative, resRecursive, resXOR, resStream);
            }
        }
    }
}













































import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 540: SINGLE ELEMENT IN A SORTED ARRAY
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * You are given a sorted array consisting of only integers where every element
 * appears exactly twice, except for one element which appears exactly once.
 * Return the single element that appears only once.
 * Your solution must run in O(log n) time and O(1) space.
 *
 * Example 1: nums = [1, 1, 2, 3, 3, 4, 4, 8, 8] -> 2
 * Example 2: nums = [3, 3, 7, 7, 10, 11, 11]    -> 10
 *
 * Constraints:
 * - 1 <= nums.length <= 10^5
 * - 0 <= nums[i] <= 10^5
 * - `nums` is sorted in non-decreasing order; length is guaranteed odd (`2k + 1`).
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Are all duplicate elements guaranteed to appear *exactly* twice (not three times or any odd count)?
 *    -> Ensures the even/odd index pairing invariant holds (`(even, odd)` before the single element, `(odd, even)` after) and XOR cancels pairs cleanly.
 * 2. Is `nums.length` guaranteed to be odd and `>= 1` (never empty or malformed with zero/two singletons)?
 *    -> Confirms a unique valid answer always exists and `nums.length == 1` is the smallest valid input.
 * 3. Can negative integers appear in `nums` (even though constraints state `0 <= nums[i] <= 10^5`)?
 *    -> Guarantees we rely on equality/index parity rather than sign-bit tricks or sentinel negative values like `-1`.
 * 4. Is `nums` strictly sorted in non-decreasing order so identical elements are always adjacent?
 *    -> Crucial: without sortedness, O(log N) is impossible because the singleton could hide anywhere in O(N) locations.
 * 5. Should `nums` be treated as read-only?
 *    -> Confirms we must not mutate `nums` and must stay within O(1) auxiliary space.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * Find the sole unpaired integer in a sorted array of length `2k + 1`. The
 * binding constraint is simultaneous **O(log N) time** and **O(1) space**,
 * which rules out inspecting every element (O(N)) or using a HashMap/Set (O(N) space).
 *
 * --- APPROACH 1: Bitwise XOR Reduction (Brute Force / Unsorted Baseline) ---
 * 0. Idea & Intuition:
 *    XOR has two magic identities: `x ^ x = 0` and `x ^ 0 = x`, and it is
 *    commutative and associative. XOR-ing every element in `nums` cancels out
 *    all pairs to `0`, leaving only the single unpaired element.
 * 1. What I'd naturally try:
 *    `int xor = 0; for (int num : nums) xor ^= num; return xor;`
 * 2. Why it works:
 *    Every element appearing twice contributes `a ^ a = 0`, leaving `0 ^ single = single`.
 * 3. Why it's too slow/costly:
 *    It ignores the fact that `nums` is **sorted**, visiting all N elements in
 *    O(N) time instead of the required O(log N) time.
 * 4. What work is being repeated / wasted:
 *    Scanning all 100,000 elements sequentially when sortedness lets us jump to
 *    the middle and discard half the array in one comparison.
 * 5. Property/observation that removes the bottleneck:
 *    Because identical elements are adjacent in a sorted array, we can check
 *    pairs in steps of 2—or even better, inspect how the single element
 *    disrupts index parity (`even` vs `odd` indices) across the whole array!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because the loop must XOR every one of the N elements in `nums`.
 *    Space Complexity: O(1) — because only a single accumulator `int xor` is stored.
 *
 * --- APPROACH 2: Adjacent Pair Stepping (Intermediate Linear) ---
 * 0. Idea & Intuition:
 *    Since `nums` is sorted, duplicates sit next to each other at `(0, 1)`,
 *    `(2, 3)`, `(4, 5)`, and so on. Walk `i` by `2` (`i = 0, 2, 4, ...`); the
 *    first even index `i` where `nums[i] != nums[i + 1]` must be the single
 *    element! If all pairs match up to `n - 2`, the last element `nums[n - 1]`
 *    is the singleton.
 * 1. What I'd naturally try:
 *    `for (int i = 0; i < nums.length - 1; i += 2) if (nums[i] != nums[i + 1]) return nums[i];`
 * 2. Why it works:
 *    Before the single element, every pair starts at an even index and ends at
 *    an odd index. The single element itself sits at an even index and does not
 *    match its right neighbor.
 * 3. Why it's too slow/costly:
 *    If the single element is at the end of the array (`index N - 1`), we still
 *    perform `N / 2` checks — which is still O(N), violating O(log N).
 * 4. What work is being repeated:
 *    Checking pairs one by one from index 0 instead of checking the index-parity
 *    rule at `mid` via binary search!
 * 5. Property/observation that removes the bottleneck:
 *    Look at the invariant discovered in Approach 2:
 *    - **Left of the single element:** every pair starts at an **even** index and ends at an **odd** index (`nums[even] == nums[even + 1]`).
 *    - **At or right of the single element:** the single element takes 1 slot, shifting every subsequent pair so pairs start at an **odd** index and end at an **even** index (`nums[odd] == nums[odd + 1]`)!
 *    This gives a crisp monotonic boolean predicate for binary search!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because in the worst case (single element at `N - 1`), the loop performs `(N - 1) / 2` iterations.
 *    Space Complexity: O(1) — because only the loop index `i` is allocated.
 *
 * --- APPROACH 3: Binary Search on Index-Parity Shift with Explicit `answer` (Optimal) ---
 * 0. Idea & Intuition:
 *    For any `mid`, snap `mid` to the even index of its candidate pair (`if (mid % 2 == 1) mid--;`).
 *    Now compare `nums[mid]` with `nums[mid + 1]`:
 *    - If `nums[mid] == nums[mid + 1]`: the `(even, odd)` pairing is still intact!
 *      That proves the single element cannot be at `mid` or `mid + 1` or anywhere
 *      to their left—it MUST lie strictly to the right (`low = mid + 2`).
 *    - If `nums[mid] != nums[mid + 1]`: the `(even, odd)` pairing is already broken!
 *      Either `nums[mid]` *itself* is the single element, OR the single element
 *      already happened earlier to the left. So `nums[mid]` is a valid candidate
 *      (`answer = nums[mid]`), and we shrink left (`high = mid - 1`) to check
 *      if the pairing broke even earlier!
 * 1. What I'd naturally try:
 *    Maintain `int answer = nums[nums.length - 1];` (safe default if the singleton
 *    is the final element), run binary search over `[0, nums.length - 2]`,
 *    snap `mid` to even (`mid -= (mid & 1)`), and whenever `nums[mid] != nums[mid + 1]`,
 *    record `answer = nums[mid]` and move `high = mid - 1`; otherwise move `low = mid + 2`.
 * 2. Why it works:
 *    Every even index `e` in `[0, n - 2]` has a well-defined right neighbor `e + 1`
 *    (so `nums[e + 1]` can never go out of bounds!).
 *    - Before the single element `S`, `nums[e] == nums[e + 1]` is always `true`.
 *    - At `S` (which is always at an even index!) and for every even index `e > S`
 *      after `S`, `nums[e] != nums[e + 1]` is always `true` (because `e` holds the
 *      second copy of one pair and `e + 1` holds the first copy of the next pair!).
 *    Thus `nums[e] != nums[e + 1]` transitions monotonically from `false` to `true`
 *    at the exact index of `S`. Saving `answer = nums[mid]` whenever `nums[mid] != nums[mid + 1]`
 *    and shrinking `high = mid - 1` converges on the leftmost broken even index—which
 *    is guaranteed to be `S`!
 * 3. Why it's fast/lean enough:
 *    Each iteration halves the search interval, taking at most ~17 iterations for
 *    `N = 10^5` with zero extra memory.
 * 4. What work is being repeated:
 *    None—each comparison eliminates half of the remaining indices.
 * 5. Final Cost:
 *    Time Complexity: O(log N) — because binary search halves the range `[0, N - 2]` on every step (`ceil(log2(N))` iterations, O(1) work per step).
 *    Space Complexity: O(1) — because only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`) are allocated.
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Binary Search with even-snapped `mid` and explicit `answer`).
 *    Why: It is the only approach meeting O(log N) time and O(1) space. Snapping
 *    `mid` to an even index inside `[0, n - 2]` makes `nums[mid + 1]` 100% bounds-safe,
 *    and maintaining an explicit `answer` variable avoids any off-by-one confusion
 *    about whether `low` or `high` holds the answer when the loop ends.
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - Single-element array (`nums.length == 1`):
 *   e.g., `nums = [7]` -> `high = -1`, loop doesn't run, default `answer = nums[0] = 7` returned immediately.
 * - Single element at index `0` (very first element):
 *   e.g., `nums = [1, 2, 2, 3, 3]` -> `nums[0] != nums[1]` breaks immediately at index 0 -> returns `1`.
 * - Single element at index `n - 1` (very last element):
 *   e.g., `nums = [1, 1, 2, 2, 9]` -> all even pairs in `[0, n - 2]` match -> `answer` stays initialized to `nums[n - 1] = 9` -> returns `9`.
 * - Single element right in the middle (at an even index):
 *   e.g., `nums = [1, 1, 2, 3, 3]` -> index `2` -> returns `2`.
 * - Zero values (`0`) present in array (since `0 <= nums[i] <= 10^5`):
 *   e.g., `nums = [0, 1, 1]` or `[0, 0, 1]` -> works cleanly because we compare `nums[mid] != nums[mid + 1]`, never treating `0` as empty.
 * - All duplicate values equal around singleton (impossible per constraints, since every other value appears *exactly* twice, so adjacent pairs are distinct values).
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "How does inserting one extra element into an array of pairs
 * change the indices of every pair after it?"
 * Correctness intuition: Before the single element, pairs occupy `(even, odd)`
 * indices (`0-1, 2-3, ...`), so `nums[even] == nums[even + 1]`. Because the single
 * element takes up 1 index, it must sit at an even index, and every pair after it
 * gets shifted by +1 onto `(odd, even)` indices (`3-4, 5-6, ...`), forcing
 * `nums[even] != nums[even + 1]` for every even index from the single element onward!
 *
 * VISUAL EXAMPLE (ASCII Diagram on `nums = [1, 1, 2, 3, 3, 4, 4, 8, 8]`):
 *
 *   Index:     0   1   2   3   4   5   6   7   8
 *   Value:   [ 1,  1,  2,  3,  3,  4,  4,  8,  8 ]
 *             \____/   ^  \____/  \____/  \____/
 *             (0,1)  SINGLE (3,4)  (5,6)   (7,8)
 *            even-odd  idx=2 odd-even odd-even odd-even
 *
 *   Check `nums[e] == nums[e + 1]` at even indices `e = 0, 2, 4, 6`:
 *     e = 0: nums[0]==nums[1] (1==1) -> TRUE  (intact -> singleton is RIGHT)
 *     e = 2: nums[2]==nums[3] (2==3) -> FALSE (broken -> singleton is HERE or LEFT)
 *     e = 4: nums[4]==nums[5] (3==4) -> FALSE (broken -> singleton is HERE or LEFT)
 *     e = 6: nums[6]==nums[7] (4==8) -> FALSE (broken -> singleton is HERE or LEFT)
 *   Notice the pattern of `nums[e] != nums[e + 1]`: `[false, true, true, true]`!
 *   The FIRST `true` (`e = 2`) is ALWAYS the single element!
 *
 * DRY RUN (Optimal Binary Search on `nums = [1, 1, 2, 3, 3, 4, 4, 8, 8]`, `n = 9`):
 *   | Iter | low | high | raw mid | even mid | nums[mid] vs nums[mid+1] | Action                                       | answer |
 *   |------|-----|------|---------|----------|--------------------------|----------------------------------------------|--------|
 *   | init |  0  |  7   |    -    |    -     |            -             | Initialize `answer = nums[8] = 8`            |   8    |
 *   |  1   |  0  |  7   |    3    |    2     | `nums[2]=2 != nums[3]=3` | Broken! Save `answer = 2`, `high = 2 - 1 = 1`|   2    |
 *   |  2   |  0  |  1   |    0    |    0     | `nums[0]=1 == nums[1]=1` | Intact! Move right: `low = 0 + 2 = 2`        |   2    |
 *   | end  |  2  |  1   |    -    |    -     |            -             | `low > high` -> terminate, return `answer`   |   2    |
 *
 *   Second Trace (`nums = [3, 3, 7, 7, 10, 11, 11]`, `n = 7`):
 *   | Iter | low | high | raw mid | even mid | nums[mid] vs nums[mid+1] | Action                                       | answer |
 *   |------|-----|------|---------|----------|--------------------------|----------------------------------------------|--------|
 *   | init |  0  |  5   |    -    |    -     |            -             | Initialize `answer = nums[6] = 11`           |   11   |
 *   |  1   |  0  |  5   |    2    |    2     | `nums[2]=7 == nums[3]=7` | Intact! Move right: `low = 2 + 2 = 4`        |   11   |
 *   |  2   |  4  |  5   |    4    |    4     | `nums[4]=10 != nums[5]=11`| Broken! Save `answer = 10`, `high = 4 - 1 = 3`|  10   |
 *   | end  |  4  |  3   |    -    |    -     |            -             | `low > high` -> terminate, return `answer`   |   10   |
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Checking `nums[mid + 1]` without snapping `mid` to even or keeping `high <= n - 2`:
 *    - If `mid` can equal `n - 1`, `nums[mid + 1]` throws `ArrayIndexOutOfBoundsException`.
 *    - Fix: Search `low = 0` to `high = nums.length - 2` (which is always odd, so `mid` snapped down to even is at most `n - 3`, making `mid + 1 <= n - 2` completely safe!), and initialize `answer = nums[nums.length - 1]`.
 * 2. Setting `high = mid` with `mid = (low + high) / 2` and forgetting `mid--`:
 *    - If `mid` is odd and you do `mid--`, `mid` decreases by 1; if you then set `high = mid`, when `low = 0, high = 1`, `mid` snaps to `0` (`high = 0`), which works, EXCEPT if `nums[0] == nums[1]` and you only did `low = mid + 1` instead of `low = mid + 2`: `low` would become `1`, `mid` would snap back to `0` (`1 - 1 = 0`), causing an **infinite loop**!
 *    - Fix: Always advance `low = mid + 2` (skipping the entire verified pair `(mid, mid + 1)`) and shrink `high = mid - 1` (discarding `mid`, since we already saved `answer = nums[mid]`).
 * 3. Trying to use XOR in O(log N):
 *    - You cannot compute range XOR without prefix XORs, which would cost O(N) time and space to build.
 *
 * PATTERN RECOGNITION:
 * - "When you see a sorted array of pairs with one anomaly and need O(log N) time, think **Binary Search on Index-Parity Invariant (`even` vs `odd` pair alignment)**."
 * - Transfers directly to:
 *   1. Finding a missing element in a sorted array of consecutive pairs (`[1, 1, 2, 2, 3, 4, 4]`).
 *   2. Any sorted array where an insertion/deletion shifts global index parity (`i % 2`) from a specific point onward.
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "Ignoring sortedness, XOR-ing all elements finds the single value in O(N) time
 * and O(1) space, and stepping by 2 finds the first mismatched pair in O(N).
 * To achieve O(log N), notice how the single element affects index parity:
 * before the single element, every duplicate pair starts at an even index and
 * ends at an odd index, so `nums[even] == nums[even + 1]`. Because the single
 * element occupies one slot, it sits at an even index and shifts every pair
 * after it to `(odd, even)` indices, breaking `nums[even] == nums[even + 1]`
 * from that point onward. I'll initialize an explicit `answer` variable to
 * `nums[n - 1]`—covering the case where the single element is at the very end—and
 * binary search even indices in `[0, n - 2]`. Whenever `nums[mid] != nums[mid + 1]`,
 * I save `answer = nums[mid]` and search left (`high = mid - 1`); otherwise the
 * pairing is intact so I skip the pair and search right (`low = mid + 2`).
 * That gives us O(log N) time and O(1) space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * ----------------------------------------------------------------------------
 * Q1: What if the array is NOT sorted, and we still want the single element?
 * A1: Without sortedness, we cannot eliminate half the array in O(1), so O(log N)
 *     is impossible. Approach 1 (bitwise XOR reduction: `xor ^= num`) solves the
 *     unsorted problem in optimal O(N) time and O(1) space.
 *
 * Q2: What if every element appears *three* times except for one element that
 *     appears once, and the array is sorted?
 * A2: The same index-modulo trick generalizes from mod 2 to mod 3! Before the
 *     single element, every triplet starts at an index `i % 3 == 0` with
 *     `nums[i] == nums[i + 2]`. Snap `mid` down to a multiple of 3
 *     (`mid -= mid % 3`), check `nums[mid] == nums[mid + 2]`, and shrink left
 *     or jump `low = mid + 3` in O(log N) time and O(1) space.
 *
 * Q3: What if there are *two* distinct single elements in a sorted array where
 *     all other elements appear twice?
 * A3: Between the two single elements `S1` and `S2`, parity shifts by +1 (so
 *     pairs align on `(odd, even)`), and after `S2` parity shifts by +2 (back
 *     to `(even, odd)`!). Because the predicate is no longer monotonic across the
 *     whole array, single-pass binary search cannot separate `S1` and `S2` in
 *     O(log N); instead, XOR-ing all elements gives `S1 ^ S2` in O(N) time and
 *     O(1) space (LeetCode 260).
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class SingleElementInSortedArray {

    /**
     * APPROACH 1: Bitwise XOR Reduction (Brute Force / Baseline)
     *
     * Time Complexity:  O(N) — visits all N elements in `nums`.
     * Space Complexity: O(1) — maintains only one integer accumulator `xor`.
     */
    public static int singleNonDuplicateXor(int[] nums) {
        int xor = 0;
        for (int num : nums) {
            xor ^= num;
        }
        return xor;
    }

    /**
     * APPROACH 2: Adjacent Pair Stepping (Intermediate Linear)
     *
     * Time Complexity:  O(N) — steps by 2 up to `N - 2`, taking `(N - 1) / 2` steps in worst case.
     * Space Complexity: O(1) — uses only loop index `i`.
     */
    public static int singleNonDuplicatePairStep(int[] nums) {
        for (int i = 0; i < nums.length - 1; i += 2) {
            if (nums[i] != nums[i + 1]) {
                return nums[i];
            }
        }
        // If every pair in [0, n - 2] matched, the final element is the singleton.
        return nums[nums.length - 1];
    }

    /**
     * APPROACH 3: Binary Search on Index-Parity Shift with Explicit `answer` (Optimal)
     *
     * Step-by-step Complexity:
     * - Initialization: O(1) time, O(1) space.
     * - Binary Search Loop: O(log N) iterations; each iteration snaps `mid` to even
     *   and performs one comparison in O(1) time.
     *
     * Total Time Complexity:  O(log N) — halves `[0, N - 2]` on every step (~17 steps for N = 10^5).
     * Total Space Complexity: O(1) — uses only fixed primitive `int` variables (`low`, `high`, `mid`, `answer`).
     */
    public static int singleNonDuplicateOptimal(int[] nums) {
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("Input array must be non-empty.");
        }

        int low = 0;
        // Upper bound is `nums.length - 2` so that any even `mid <= high` is guaranteed
        // to have a valid right neighbor `mid + 1 <= nums.length - 1` (never out of bounds).
        int high = nums.length - 2;

        // Explicit `answer` variable initialized to `nums[nums.length - 1]`:
        // Covers both `nums.length == 1` (loop skipped) and the case where every pair
        // in `[0, n - 2]` is intact so the single element is the very last element.
        int answer = nums[nums.length - 1];

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Snap `mid` to the even index of its pair so we always test `(even, odd)` alignment.
            // Using bitmask `(mid & 1)` works cleanly for all non-negative indices (`mid % 2 == 1`).
            mid -= (mid & 1);

            if (nums[mid] != nums[mid + 1]) {
                // The `(even, odd)` pairing is already broken here!
                // Either `nums[mid]` itself is the single element, or the single element
                // occurred earlier to the left. Record `nums[mid]` and search left.
                answer = nums[mid];
                high = mid - 1;
            } else {
                // `nums[mid] == nums[mid + 1]` means `(even, odd)` pairing is still intact.
                // Both `mid` and `mid + 1` belong to a valid pair, so skip past both of them.
                low = mid + 2;
            }
        }

        return answer;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] nums, int expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Singleton at index 2", new int[]{1, 1, 2, 3, 3, 4, 4, 8, 8}, 2),
            new TestCase("Example 2: Singleton at index 4", new int[]{3, 3, 7, 7, 10, 11, 11}, 10),
            new TestCase("Edge: Single-element array", new int[]{7}, 7),
            new TestCase("Edge: Singleton at first index (0)", new int[]{1, 2, 2, 3, 3}, 1),
            new TestCase("Edge: Singleton at last index (n-1)", new int[]{1, 1, 2, 2, 9}, 9),
            new TestCase("Edge: Three elements (first single)", new int[]{0, 5, 5}, 0),
            new TestCase("Edge: Three elements (last single)", new int[]{5, 5, 9}, 9),
            new TestCase("Edge: Zeroes included", new int[]{0, 0, 1, 1, 2, 3, 3}, 2),
            new TestCase("Edge: Large values at constraint", new int[]{99998, 99998, 99999, 100000, 100000}, 99999)
        );

        System.out.println("Running cross-checks across XOR, Pair-Step, and Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            int resXor = singleNonDuplicateXor(tc.nums());
            int resStep = singleNonDuplicatePairStep(tc.nums());
            int resOptimal = singleNonDuplicateOptimal(tc.nums());

            boolean passed = (resXor == tc.expected())
                          && (resStep == tc.expected())
                          && (resOptimal == tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + tc.expected()
                    + ", got xor=" + resXor
                    + ", step=" + resStep
                    + ", optimal=" + resOptimal
                );
            }

            System.out.printf("PASS | %-36s | nums=%-32s -> %d%n",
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
 *   Binary Search on Index-Parity Invariant (snapping `mid` to an even index
 *   and testing pair alignment `nums[mid] != nums[mid + 1]`) with an explicit
 *   `answer` variable.
 *
 * - Key Observation:
 *   Before the single element, every duplicate pair sits at `(even, odd)`
 *   indices (`nums[even] == nums[even + 1]`). The single element itself always
 *   sits at an even index and shifts all subsequent pairs to `(odd, even)`,
 *   making `nums[even] != nums[even + 1]` monotonically `false -> true` starting
 *   at the single element.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY snapping `mid` to even (`mid -= (mid & 1)`) makes
 *     `nums[mid] == nums[mid + 1]` a clean binary decision, and why `low = mid + 2`
 *     avoids an infinite loop.
 *   * Memorize initializing `int answer = nums[nums.length - 1];` and searching
 *     `[0, nums.length - 2]` so `mid + 1` is always in bounds and the trailing
 *     singleton edge case works automatically.
 *
 * - Most Common Trap:
 *   Advancing `low = mid + 1` instead of `low = mid + 2` after snapping `mid`
 *   to even—when `low = 0, high = 1`, `mid` snaps back to `0` and loops forever.
 *
 * - One-Line Mental Trigger:
 *   "Sorted array of pairs + 1 singleton -> snap `mid` to even; if `nums[mid] == nums[mid+1]`
 *   jump `low = mid + 2`, else save `answer = nums[mid]` and shrink `high = mid - 1`."
 * ============================================================================
 */
