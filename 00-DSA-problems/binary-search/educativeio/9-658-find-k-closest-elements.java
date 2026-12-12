import java.util.*;

class KClosest {

    /*
     * ================================================================
     * PROBLEM, RESTATED IN MY OWN WORDS
     * ================================================================
     * Given a SORTED array `nums`, find the `k` elements closest to
     * `target`, and return them in sorted order. On a distance tie,
     * prefer the smaller value.
     *
     * ================================================================
     * STEP 1 — WHY BRUTE FORCE ISN'T GOOD ENOUGH (but is worth saying)
     * ================================================================
     * Naive idea: sort all n elements by (distance to target, value),
     * take the first k, then re-sort those k back into array order.
     * That's O(n log n). It works, but it throws away the fact that
     * `nums` is ALREADY sorted. We should be able to use that.
     *
     * ================================================================
     * STEP 2 — THE KEY INSIGHT: the answer is always a CONTIGUOUS WINDOW
     * ================================================================
     * Because nums is sorted, if some value `a` and some value `c`
     * (with a < c) both belong in our answer, then every value `b`
     * strictly between them (a < b < c) must be at LEAST as close to
     * target as a or c is. So we'd never "skip over" b while keeping
     * both a and c. That means the k closest elements always sit
     * next to each other in the array — a window of size k.
     *
     * This reframes the problem:
     *   "pick k closest elements"   -->   "pick the best window of size k"
     *
     * ================================================================
     * STEP 3 — HOW MANY WINDOWS ARE THERE?
     * ================================================================
     * A window is defined entirely by its starting index.
     * Valid starting indices range from 0 to (n - k), inclusive.
     * That's only (n - k + 1) windows — way fewer than "all subsets."
     * We binary search over THIS range (starting indices), not over
     * the array values themselves.
     *
     * ================================================================
     * STEP 4 — COMPARING TWO ADJACENT WINDOWS (the heart of the trick)
     * ================================================================
     * Take window starting at `mid` vs window starting at `mid + 1`:
     *
     *   Window A (start = mid):    nums[mid]   ... nums[mid+k-1]
     *   Window B (start = mid+1):  nums[mid+1] ... nums[mid+k]
     *
     * They share (k-1) elements in the middle. The ONLY difference:
     *   - A has one extra element on the LEFT   -> nums[mid]
     *   - B has one extra element on the RIGHT  -> nums[mid+k]
     *
     * So deciding "is A or B better" collapses into ONE comparison:
     *   is nums[mid] (left outsider) farther from target,
     *   or is nums[mid+k] (right outsider) farther from target?
     *   Whichever is farther is the "weak link" we drop.
     *
     * Since the region we search keeps nums[mid] <= target <= nums[mid+k]
     * (true once we're near the optimal window), we can compare plain
     * differences instead of absolute values:
     *
     *   leftGap  = target - nums[mid]      (how far target is from left edge)
     *   rightGap = nums[mid + k] - target  (how far target is from right outsider)
     *
     *   if leftGap > rightGap  -> left edge is the weak link -> shift window right
     *   else                   -> right side is the weak link (or tie) -> keep left,
     *                              try to shrink further left
     *
     * TIE-BREAK CHECK: on leftGap == rightGap, we fall into the "else"
     * branch, i.e. we KEEP the smaller value (nums[mid], the left edge).
     * That's exactly the tie-break rule the problem wants — it falls
     * out for free, we don't need special-case code for it.
     *
     * ================================================================
     * STEP 5 — WHY BINARY SEARCH IS VALID HERE (monotonicity)
     * ================================================================
     * As `mid` increases, the window slides right. The answer to
     * "is the left edge the weak link?" flips from false -> true at
     * most once and then STAYS true (once the window has drifted far
     * enough right that left is clearly worse, sliding further right
     * only makes that more true). That single monotonic flip is
     * exactly the condition binary search needs to be correct.
     *
     * ================================================================
     * MENTAL MODEL (say this out loud in an interview)
     * ================================================================
     * "At each step, I'm not comparing whole windows — I'm asking
     *  one question: which edge of my current window is the weak
     *  link, and can I trade it away for something better?"
     *
     * ================================================================
     * COMPLEXITY
     * ================================================================
     * Time:  O(log(n - k))  for the search   +  O(k) to copy out the window
     * Space: O(k) for the output list (O(1) extra beyond that)
     */
    public static List<Integer> findClosestElements(int[] nums, int k, int target) {

        int n = nums.length;

        // low/high range over WINDOW START INDICES, not array values.
        // Highest valid start is (n - k) so the window nums[start .. start+k-1]
        // never runs off the end of the array.
        int low = 0;
        int high = n - k;

        // Track the best starting index found so far. We keep updating
        // this every time we find a window that's "good enough" and
        // then keep trying to find an even better (further left) one.
        int answerStart = 0;

        while (low <= high) {

            int mid = low + (high - low) / 2;

            // Left outsider of the CURRENT window (its own leftmost element)
            // Right outsider = first element just past the current window
            int leftGap = target - nums[mid];         // distance from left edge to target
            int rightGap = nums[mid + k] - target;     // distance from target to right outsider

            if (leftGap > rightGap) {
                // Left edge is farther from target than the right outsider is.
                // That means shifting the window one step right (dropping the
                // left edge, picking up the right outsider) gets us closer.
                low = mid + 1;
            } else {
                // Right outsider is farther (or exactly tied). This window,
                // starting at mid, is at least as good as anything we've
                // seen -> record it as a candidate, then keep searching
                // LEFT in case an even better (or equally good but smaller)
                // window exists.
                answerStart = mid;
                high = mid - 1;
            }
        }

        // Build the final answer from the best starting index found.
        List<Integer> result = new ArrayList<>();
        for (int i = answerStart; i < answerStart + k; i++) {
            result.add(nums[i]);
        }
        return result;
    }

    /*
     * ================================================================
     * DRY RUN — traced fully, matching the code above line-by-line
     * ================================================================
     *
     * nums = [-20, -15, -5, 3, 8, 10, 12, 15, 25, 40]
     * idx  =    0    1   2  3  4  5   6   7   8   9
     * n = 10, k = 4, target = 11
     *
     * Valid window starts: 0 .. (n - k) = 0 .. 6
     * low = 0, high = 6, answerStart = 0
     *
     * ---- Iteration 1 ----
     * mid = (0 + 6) / 2 = 3
     * window at mid=3 -> nums[3..6] = [3, 8, 10, 12]
     * right outsider   -> nums[mid + k] = nums[7] = 15
     *
     * leftGap  = target - nums[mid] = 11 - 3  = 8
     * rightGap = nums[mid+k] - target = 15 - 11 = 4
     *
     * leftGap(8) > rightGap(4)?  YES
     * -> left edge (3) is the weak link -> shift right
     * -> low = mid + 1 = 4
     * (answerStart stays 0 for now, will be overwritten later)
     *
     * ---- Iteration 2 ----
     * low = 4, high = 6
     * mid = (4 + 6) / 2 = 5
     * window at mid=5 -> nums[5..8] = [10, 12, 15, 25]
     * right outsider   -> nums[mid + k] = nums[9] = 40
     *
     * leftGap  = 11 - nums[5] = 11 - 10 = 1
     * rightGap = nums[9] - 11 = 40 - 11 = 29
     *
     * leftGap(1) > rightGap(29)? NO
     * -> right outsider (40) is the weak link -> keep left, try to shrink further
     * -> answerStart = 5
     * -> high = mid - 1 = 4
     *
     * ---- Iteration 3 ----
     * low = 4, high = 4
     * mid = (4 + 4) / 2 = 4
     * window at mid=4 -> nums[4..7] = [8, 10, 12, 15]
     * right outsider   -> nums[mid + k] = nums[8] = 25
     *
     * leftGap  = 11 - nums[4] = 11 - 8 = 3
     * rightGap = nums[8] - 11 = 25 - 11 = 14
     *
     * leftGap(3) > rightGap(14)? NO
     * -> right outsider (25) is the weak link -> keep left, try to shrink further
     * -> answerStart = 4
     * -> high = mid - 1 = 3
     *
     * ---- Loop check ----
     * low = 4, high = 3 -> low > high -> loop ends
     *
     * Final answerStart = 4
     * Result window: nums[4..7] = [8, 10, 12, 15]
     *
     * ---- Sanity check against brute force distances from target=11 ----
     *   -20 -> 31   -15 -> 26   -5 -> 16   3 -> 8
     *    8  -> 3     10 -> 1    12 -> 1   15 -> 4
     *    25 -> 14    40 -> 29
     * 4 smallest distances (tie-break smaller value first): 10, 12, 8, 15
     * sorted back into array order -> [8, 10, 12, 15]  ✅ matches
     *
     * ================================================================
     * NOTE on this loop style vs the "low < high, high = mid" style
     * ================================================================
     * This version uses `while (low <= high)` with `high = mid - 1` and
     * an explicit `answerStart` that gets overwritten with better and
     * better candidates as the search narrows. It's functionally
     * equivalent to the `while (low < high) { high = mid; }` style —
     * just a different bookkeeping convention. Pick ONE convention and
     * be consistent; mixing them is the most common source of bugs
     * (infinite loops or off-by-one misses) in this pattern.
     */

    /*
     * ================================================================
     * ALTERNATIVE APPROACH — MAX-HEAP OF SIZE k
     * ================================================================
     *
     * STEP 1 — WHERE THIS APPROACH FITS
     * ------------------------------------------------------------
     * The binary search solution above LEANS HARD on the array being
     * sorted (that's what makes "the answer is a contiguous window"
     * true in the first place). If nums were NOT sorted, that entire
     * argument falls apart, and binary search on window-start doesn't
     * even make sense.
     *
     * The heap approach doesn't care whether nums is sorted. It's the
     * general tool for "give me the k best items out of a stream by
     * some score" — so it's worth having in your pocket even though
     * it's asymptotically worse here, because THIS problem happens to
     * hand you a sorted array for free.
     *
     * Say this explicitly in an interview:
     *   "Since nums is sorted, binary search on the window gets me
     *    O(log(n-k) + k). If it weren't sorted, or if elements were
     *    arriving as a stream, I'd reach for a heap instead, at
     *    O(n log k)."
     *
     * STEP 2 — THE CORE IDEA
     * ------------------------------------------------------------
     * Maintain a MAX-heap (by distance to target) of size at most k.
     *
     *   - Push every element in.
     *   - The moment the heap exceeds size k, pop the WORST element
     *     (largest distance from target — and on a tie, the larger
     *     value, since we prefer to keep smaller values).
     *
     * After processing all n elements, whatever remains in the heap
     * is exactly the k closest elements — because at every point we
     * only ever evicted the single worst element seen so far, and the
     * heap always had room for a genuinely better replacement.
     *
     * Why a MAX-heap and not a MIN-heap? Because we want O(log k) access
     * to the WORST element currently kept, so we can throw it out fast
     * when something better shows up. A min-heap would give us fast
     * access to the BEST element, which isn't what we need to evict.
     *
     * STEP 3 — TIE-BREAK REASONING
     * ------------------------------------------------------------
     * Problem rule: on equal distance, prefer the SMALLER value.
     * That means, among equally-bad-distance elements, the LARGER
     * value is the one we want to evict first. So in the heap
     * ordering: same distance -> larger value should sort as "worse"
     * (closer to the top, first to be popped).
     *
     * STEP 4 — WHY A record INSTEAD OF RAW Integer
     * ------------------------------------------------------------
     * The version that heaps raw Integers and recomputes
     * Math.abs(value - target) inside the comparator recalculates
     * that distance on EVERY comparison during heap sift-up/down —
     * wasted work, since the distance for a given value never changes.
     *
     * Precomputing distance once per element and storing (value, distance)
     * together removes that redundant work, and using a `record` here
     * is a clean fit: this is exactly the "small immutable bundle of
     * data with no behavior" case records exist for.
     *
     * STEP 5 — COMPLEXITY
     * ------------------------------------------------------------
     * Time:  O(n log k)   — n elements, each heap op is O(log k)
     * Space: O(k)          — heap never holds more than k elements
     *
     * Compare to binary search: O(log(n-k) + k) time, O(k) space.
     * For large n and small k, binary search wins by a lot — this is
     * a good number to say out loud if asked "which would you pick."
     *
     * STEP 6 — EDGE CASE WORTH MENTIONING
     * ------------------------------------------------------------
     * Math.abs(Integer.MIN_VALUE) overflows (there's no positive
     * counterpart to Integer.MIN_VALUE in a 32-bit int). Given this
     * problem's constraints (values bounded to +/-10^4), it can't
     * actually happen here — but naming the edge case unprompted is
     * the kind of thing that separates "solved the problem" from
     * "understands the data types."
     */

    // Small immutable bundle: a value paired with its precomputed
    // distance to target, so we never recompute Math.abs mid-heap-op.
    private record NumDist(int value, int distance) {}

    public static List<Integer> findClosestElementsHeap(int[] nums, int k, int target) {

        // MAX-heap ordered so the WORST element (to evict) is always
        // at the head:
        //   - larger distance  -> worse -> comes first
        //   - on tie, larger value -> worse -> comes first
        PriorityQueue<NumDist> maxHeap = new PriorityQueue<>(
            (a, b) -> {
                if (a.distance() == b.distance()) {
                    return b.value() - a.value();   // larger value evicted first on tie
                }
                return b.distance() - a.distance();  // larger distance evicted first
            }
        );

        for (int num : nums) {
            maxHeap.offer(new NumDist(num, Math.abs(num - target)));
            if (maxHeap.size() > k) {
                maxHeap.poll();   // evict the current worst element
            }
        }

        // Heap now holds exactly the k closest elements, but in heap
        // order (not array order) -> extract values and sort.
        List<Integer> result = new ArrayList<>();
        for (NumDist nd : maxHeap) {
            result.add(nd.value());
        }
        Collections.sort(result);
        return result;
    }

    /*
     * ================================================================
     * DRY RUN — heap approach, same example as before
     * ================================================================
     * nums = [-20, -15, -5, 3, 8, 10, 12, 15, 25, 40], k = 4, target = 11
     *
     * distances: -20->31  -15->26  -5->16  3->8  8->3
     *             10->1    12->1    15->4  25->14  40->29
     *
     * Walk left to right, heap capped at size 4 (showing heap CONTENTS
     * as a set of (value, distance) — exact internal tree order doesn't
     * matter, only "what's in vs out"):
     *
     *  process -20 (d=31): heap = {-20}
     *  process -15 (d=26): heap = {-20,-15}
     *  process  -5 (d=16): heap = {-20,-15,-5}
     *  process   3 (d=8):  heap = {-20,-15,-5,3}          size==4, full
     *  process   8 (d=3):  push 8 -> size 5 -> evict worst.
     *                      worst = largest distance = -20 (d=31) -> evict
     *                      heap = {-15,-5,3,8}
     *  process  10 (d=1):  push 10 -> size 5 -> evict worst.
     *                      worst = -15 (d=26) -> evict
     *                      heap = {-5,3,8,10}
     *  process  12 (d=1):  push 12 -> size 5 -> evict worst.
     *                      worst = -5 (d=16) -> evict
     *                      heap = {3,8,10,12}
     *  process  15 (d=4):  push 15 -> size 5 -> evict worst.
     *                      worst = 3 (d=8) -> evict
     *                      heap = {8,10,12,15}
     *  process  25 (d=14): push 25 -> size 5 -> evict worst.
     *                      worst = 25 itself (d=14, largest among
     *                      {8,10,12,15,25} = {3,1,1,4,14}) -> evict 25
     *                      heap = {8,10,12,15}   (unchanged)
     *  process  40 (d=29): push 40 -> size 5 -> evict worst.
     *                      worst = 40 (d=29) -> evict
     *                      heap = {8,10,12,15}   (unchanged)
     *
     * Final heap contents: {8, 10, 12, 15}
     * Sorted -> [8, 10, 12, 15]  ✅ matches binary search result
     *
     * Notice this approach DID touch every element (all 10), unlike
     * binary search which skipped the far-left region entirely after
     * one comparison. That's the O(n log k) vs O(log(n-k)) difference
     * made concrete.
     */

    // Quick manual test harness
    public static void main(String[] args) {
        int[] nums = {-20, -15, -5, 3, 8, 10, 12, 15, 25, 40};
        int k = 4;
        int target = 11;

        System.out.println("Binary search: " + findClosestElements(nums, k, target));
        System.out.println("Heap approach: " + findClosestElementsHeap(nums, k, target));
        // Both expected: [8, 10, 12, 15]
    }
}

















































/**
 * Problem Statement:
 * Given a sorted integer array `nums`, two integers `k` and `target`.
 * Return `k` number of integers that are closest to the `target` value.
 * The output must be sorted in ascending order.
 * 
 * Rules for "closer":
 * - |a - target| < |b - target|
 * - If |a - target| == |b - target|, `a` is closer if a < b.
 * 
 * Constraints:
 * - 1 <= k <= nums.length <= 10^3
 * - -10^4 <= nums[i], target <= 10^4
 * - nums is sorted in ascending order.
 */
class KClosest2 {

    /**
     * SOLUTION 1: Binary Search for the Window Start (Optimal)
     * 
     * Time Complexity: O(log(N - K) + K)
     * Space Complexity: O(1) (excluding the output list)
     * 
     * VISUAL EXPLANATION:
     * Instead of searching for the element, we search for the STARTING INDEX of our k-sized window.
     * The valid range for the starting index is [0, nums.length - k].
     * 
     * Array: [1, 2, 3, 4, 5], k = 4, target = 3
     * 
     * Let's say mid = 0. Window would be [1, 2, 3, 4]. The next potential element is at mid + k = 4 (value 5).
     * We compare the element dropping out of the window (nums[mid] = 1) with the element coming in (nums[mid+k] = 5).
     * Distance of 1 to target 3 is 2. Distance of 5 to target 3 is 2.
     * Since distances are equal, the smaller value (1) wins. So window starting at 0 is better.
     * 
     * Mathematical trick: 
     * `target - nums[mid] > nums[mid + k] - target` 
     * This automatically handles absolute distances because the array is sorted.
     */
    public static List<Integer> findClosestElements(int[] nums, int k, int target) {
        int low = 0;
        int high = nums.length - k;
        
        // Explicit result variable to store the starting index of our k-window
        int result = high; 

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Check if the element at mid + k is strictly closer to target than the element at mid
            if (mid + k < nums.length && (target - nums[mid] > nums[mid + k] - target)) {
                // The right side is better, shift window start to the right
                low = mid + 1;
            } else {
                // The left side (mid) is better or equal. Save it, and try to find an even earlier valid window
                result = mid;
                high = mid - 1;
            }
        }

        // Collect the k elements starting from our determined 'result' index
        List<Integer> closestElements = new ArrayList<>(k);
        for (int i = result; i < result + k; i++) {
            closestElements.add(nums[i]);
        }
        return closestElements;
    }

    /**
     * SOLUTION 2: Binary Search + Expand Around Center
     * 
     * Time Complexity: O(log N + K)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * 1. Use Binary Search to find the insertion point of `target`.
     * 2. Set two pointers: left = insert_point - 1, right = insert_point.
     * 3. Expand the window outward `k` times by comparing the left and right elements.
     */
    public static List<Integer> findClosestElementsExpand(int[] nums, int k, int target) {
        int low = 0;
        int high = nums.length - 1;
        int insertPos = nums.length; // Explicit result variable for BS

        // Step 1: Find the insertion position of target
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= target) {
                insertPos = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        // Step 2 & 3: Expand outward from the insertion position
        int left = insertPos - 1;
        int right = insertPos;

        while (k > 0) {
            if (left < 0) {
                right++;
            } else if (right >= nums.length) {
                left--;
            } else {
                int leftDist = Math.abs(nums[left] - target);
                int rightDist = Math.abs(nums[right] - target);

                // Tie goes to the left (smaller value)
                if (leftDist <= rightDist) {
                    left--;
                } else {
                    right++;
                }
            }
            k--;
        }

        // Collect elements from left+1 to right-1
        List<Integer> resultList = new ArrayList<>();
        for (int i = left + 1; i < right; i++) {
            resultList.add(nums[i]);
        }
        return resultList;
    }

    /**
     * SOLUTION 3: Two Pointers (Shrinking Window)
     * 
     * Time Complexity: O(N)
     * Space Complexity: O(1)
     * 
     * EXPLANATION:
     * Put pointers at the start and end of the array. The window size is N.
     * We need a window size of K.
     * Simply compare the start and end elements, and shrink the window from the side 
     * that has the element furthest from the target.
     */
    public static List<Integer> findClosestElementsShrink(int[] nums, int k, int target) {
        int low = 0;
        int high = nums.length - 1;

        // Shrink the bounds until the distance between them is exactly k - 1
        while (high - low >= k) {
            int leftDist = Math.abs(nums[low] - target);
            int rightDist = Math.abs(nums[high] - target);

            // If right element is further or equal distance, drop it (because tie favors smaller element)
            if (leftDist <= rightDist) {
                high--;
            } else {
                low++;
            }
        }

        List<Integer> resultList = new ArrayList<>(k);
        for (int i = low; i <= high; i++) {
            resultList.add(nums[i]);
        }
        return resultList;
    }

    /**
     * SOLUTION 4: Java Streams / Custom Sorting
     * 
     * Time Complexity: O(N log N)
     * Space Complexity: O(N)
     * 
     * EXPLANATION:
     * Using Java's stream API, we can define a custom comparator that ranks elements
     * primarily by distance to target, and secondarily by value.
     * We slice the top `k` elements, and then sort them normally to fulfill the return format.
     */
    public static List<Integer> findClosestElementsStream(int[] nums, int k, int target) {
        return Arrays.stream(nums)
                .boxed() // Convert int to Integer
                .sorted((a, b) -> {
                    int diffA = Math.abs(a - target);
                    int diffB = Math.abs(b - target);
                    if (diffA == diffB) {
                        return Integer.compare(a, b); // Tie breaker
                    }
                    return Integer.compare(diffA, diffB); // Sort by closeness
                })
                .limit(k) // Take the k closest
                .sorted() // Sort ascending for final output
                .toList(); // Available in Java 16+
    }

    // ==========================================
    // TESTING FRAMEWORK USING JAVA RECORDS
    // ==========================================

    /**
     * Java Record to cleanly map input arrays, targets, k values, and expected outputs.
     */
    public record TestCase(int[] nums, int k, int target, List<Integer> expected) {}

    public static void main(String[] args) {
        // Defining test cases based on constraints
        TestCase[] testCases = {
            new TestCase(new int[]{1, 2, 3, 4, 5}, 4, 3, List.of(1, 2, 3, 4)),
            new TestCase(new int[]{1, 2, 3, 4, 5}, 4, -1, List.of(1, 2, 3, 4)), // Target way to the left
            new TestCase(new int[]{1, 2, 3, 4, 5}, 4, 10, List.of(2, 3, 4, 5)), // Target way to the right
            new TestCase(new int[]{1, 1, 1, 10, 10, 10}, 1, 9, List.of(10)),    // Close to cluster on right
            new TestCase(new int[]{10, 20, 30, 40, 50}, 2, 35, List.of(30, 40)) // Exact middle, favors smaller
        };

        System.out.println("--- Running Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase tc = testCases[i];
            
            List<Integer> resWindowBS = findClosestElements(tc.nums(), tc.k(), tc.target());
            List<Integer> resExpand   = findClosestElementsExpand(tc.nums(), tc.k(), tc.target());
            List<Integer> resShrink   = findClosestElementsShrink(tc.nums(), tc.k(), tc.target());
            List<Integer> resStream   = findClosestElementsStream(tc.nums(), tc.k(), tc.target());

            boolean passed = resWindowBS.equals(tc.expected()) &&
                             resExpand.equals(tc.expected()) &&
                             resShrink.equals(tc.expected()) &&
                             resStream.equals(tc.expected());

            System.out.printf("Test %d | Array: %-18s | k: %d | Target: %-2d -> Expected: %s | Passed: %b%n",
                    i + 1, Arrays.toString(tc.nums()), tc.k(), tc.target(), tc.expected(), passed);
            
            if (!passed) {
                System.out.printf("   [Failed] WindowBS: %s, Expand: %s, Shrink: %s, Stream: %s%n",
                        resWindowBS, resExpand, resShrink, resStream);
            }
        }
    }
}

















































import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * ============================================================================
 * LEETCODE 658: FIND K CLOSEST ELEMENTS
 * ============================================================================
 *
 * ----------------------------------------------------------------------------
 * 0. PROBLEM STATEMENT
 * ----------------------------------------------------------------------------
 * Given a sorted integer array `arr`, and two integers `k` and `x`, return the
 * `k` closest integers to `x` in the array. The result should also be sorted
 * in ascending order.
 *
 * An integer `a` is closer to `x` than an integer `b` if:
 * - |a - x| < |b - x|, or
 * - |a - x| == |b - x| and a < b  (ties break toward the smaller value/left)
 *
 * Example 1: arr = [1, 2, 3, 4, 5], k = 4, x = 3     -> [1, 2, 3, 4]
 * Example 2: arr = [1, 1, 2, 3, 4, 5], k = 4, x = -1 -> [1, 1, 2, 3]
 *
 * Constraints:
 * - 1 <= k <= arr.length
 * - 1 <= arr.length <= 10^4
 * - `arr` is sorted in ascending order (duplicates ARE allowed, e.g. [1, 1, 2...]).
 * - -10^4 <= arr[i], x <= 10^4
 *
 * ----------------------------------------------------------------------------
 * 1. CLARIFYING QUESTIONS (Ask before writing code)
 * ----------------------------------------------------------------------------
 * 1. Is `arr` guaranteed to be sorted in non-decreasing (ascending) order with duplicates allowed?
 *    -> Confirms two critical facts: (a) the `k` closest elements MUST form a contiguous subarray of length `k`, and (b) duplicate values (`[1, 1, 2]`) require careful tie-breaking (`arr[mid]` vs `arr[mid + k]`).
 * 2. How should distance ties (`|a - x| == |b - x|`) be broken?
 *    -> Problem specifies `a < b` wins (prefer the left/smaller element), which dictates using `<=` (`x - arr[mid] <= arr[mid + k] - x`) instead of `<` when comparing window boundaries.
 * 3. Can `x` be completely absent from `arr`, smaller than `arr[0]`, or larger than `arr[n - 1]`?
 *    -> Ensures we don't assume `x` exists in `arr` and handles boundary clamping cleanly (`[0 .. k-1]` when `x <= arr[0]`, `[n-k .. n-1]` when `x >= arr[n-1]`).
 * 4. Is `1 <= k <= arr.length` strictly guaranteed, or could `k == 0` / `arr` be empty?
 *    -> Avoids unnecessary edge-case ambiguity while confirming `n - k >= 0` is always a valid binary search upper bound for the window's start index.
 * 5. Are values small enough (`-10^4 <= arr[i], x <= 10^4`) that `x - arr[mid]` never overflows `int`?
 *    -> With `10^4`, `int` is completely safe; in general unbounded 32-bit `int` inputs, `(long) x - arr[mid]` prevents subtraction overflow.
 *
 * ----------------------------------------------------------------------------
 * 2. THE REASONING JOURNEY (Discovering Optimal from Brute Force)
 * ----------------------------------------------------------------------------
 * What is actually being asked & the binding constraint:
 * We need `k` elements from a sorted array `arr` that minimize distance to `x`
 * (ties broken by smaller value), returned in ascending order. Because `arr` is
 * sorted, the `k` closest elements are guaranteed to be a **contiguous window
 * of length `k`** starting at some index `start` in `[0, N - k]`. While
 * `N <= 10^4` lets O(N log N) pass, an interviewer expects us to exploit
 * sortedness down to **O(log(N - k) + k)** time and **O(1)** auxiliary space.
 *
 * --- APPROACH 1: Custom Comparator Sort by Distance (Brute Force) ---
 * 0. Idea & Intuition:
 *    Ignore that `arr` is sorted. Box all elements into a `List<Integer>`, sort
 *    them using the exact tie-breaking comparator (`|a - x|`, then `a`), take
 *    the first `k` items, and re-sort those `k` items in ascending order.
 * 1. What I'd naturally try:
 *    Convert `arr` to `List<Integer>`, sort by `Comparator.comparingInt((Integer a) -> Math.abs(a - x)).thenComparingInt(a -> a)`,
 *    slice `subList(0, k)`, and call `Collections.sort(...)`.
 * 2. Why it works:
 *    Directly implements the problem's exact definition of closeness and output ordering.
 * 3. Why it's too slow/costly:
 *    It completely ignores that `arr` is already sorted! Sorting all N elements
 *    costs O(N log N) time and O(N) extra memory for boxed `Integer` objects.
 * 4. What work is being repeated / wasted:
 *    Re-sorting N numbers that are already sorted, and evaluating elements far
 *    away from `x` that could never belong to the closest `k`.
 * 5. Property/observation that removes the bottleneck:
 *    Because `arr` is sorted, if an element `arr[i]` is included, any element
 *    between `arr[i]` and `x` is strictly closer to `x` and must ALSO be
 *    included. Thus the answer is always a contiguous slice `arr[left ... right]`
 *    of length `k`!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N log N + k log k) — because sorting all N boxed elements takes O(N log N) and sorting the selected k elements back into ascending order takes O(k log k).
 *    Space Complexity: O(N) — because boxing all N primitives into a `List<Integer>` (plus TimSort merge buffer) allocates O(N) auxiliary memory.
 *
 * --- APPROACH 2: Two-Pointer Shrinking from Both Ends (Intermediate) ---
 * 0. Idea & Intuition:
 *    Start with the widest possible window `[left = 0, right = N - 1]` containing
 *    all N elements. While the window has more than `k` elements (`right - left + 1 > k`),
 *    evict whichever endpoint (`arr[left]` or `arr[right]`) is farther from `x`.
 *    On a tie (`|arr[left] - x| == |arr[right] - x|`), keep `arr[left]` (the smaller
 *    number) and evict `arr[right]`.
 * 1. What I'd naturally try:
 *    `int left = 0, right = arr.length - 1;`
 *    `while (right - left + 1 > k) { if (Math.abs(arr[left] - x) <= Math.abs(arr[right] - x)) right--; else left++; }`
 * 2. Why it works:
 *    At every step, the maximum distance to `x` among remaining elements sits at
 *    either `left` or `right`. Removing the worse endpoint preserves the invariant
 *    that the surviving subarray still contains the optimal `k`-element window,
 *    and leaves the elements already in ascending order!
 * 3. Why it's too slow/costly:
 *    When `N = 10^5` and `k = 1`, we shrink one element per step, executing
 *    `N - k` iterations — O(N) time instead of O(log N).
 * 4. What work is being repeated:
 *    Stepping `left++` or `right--` one slot at a time across thousands of
 *    elements instead of jumping straight to the optimal window's starting index!
 * 5. Property/observation that removes the bottleneck:
 *    Instead of shrinking down to a window of length `k`, view the problem as:
 *    **"Find the best starting index `start` in `[0, N - k]` for a fixed-size
 *    sliding window `arr[start ... start + k - 1]`."**
 *    Compare window starting at `mid` (`[mid ... mid + k - 1]`) against the
 *    window shifted one step right (`[mid + 1 ... mid + k]`): they share `k - 1`
 *    identical elements (`mid + 1` through `mid + k - 1`) and differ ONLY at
 *    their outer endpoints: `arr[mid]` vs `arr[mid + k]`!
 * 6. Cost & transition to next approach:
 *    Time Complexity: O(N) — because the `while` loop shrinks the window by 1 element per step for `N - k` iterations, plus O(k) to copy the output list.
 *    Space Complexity: O(1) — auxiliary space beyond the k-element output list (only `left` and `right` pointers are used).
 *
 * --- APPROACH 3: Binary Search for Window Start Index with Explicit `answer` (Optimal) ---
 * 0. Idea & Intuition:
 *    Every candidate answer is uniquely determined by its starting index
 *    `start` in `[0, N - k]`.
 *    At any candidate index `mid` in `[0, N - k - 1]`, compare the two competing
 *    edge elements of adjacent windows `[mid .. mid + k - 1]` and `[mid + 1 .. mid + k]`:
 *      - Left edge: `arr[mid]` (distance `x - arr[mid]` when `x` is between them)
 *      - Right edge: `arr[mid + k]` (distance `arr[mid + k] - x`)
 *    Notice we intentionally do NOT use `Math.abs(...)`! Why?
 *      - Case A: `x` is left of `arr[mid]` (`x <= arr[mid] <= arr[mid + k]`):
 *        `x - arr[mid] <= 0 <= arr[mid + k] - x`, so `x - arr[mid] <= arr[mid + k] - x` is TRUE -> `arr[mid]` wins (move left!).
 *      - Case B: `x` is between `arr[mid]` and `arr[mid + k]`:
 *        `x - arr[mid]` is exact left distance and `arr[mid + k] - x` is exact right distance!
 *        If `x - arr[mid] <= arr[mid + k] - x`, `arr[mid]` is closer (or tied, and smaller wins!) -> `mid` is valid (`answer = mid`), check even earlier starts (`high = mid - 1`).
 *        Otherwise `arr[mid + k]` is strictly closer -> `mid` is too far left, must shift right (`low = mid + 1`).
 *      - Case C: `x` is right of `arr[mid + k]` (`arr[mid] <= arr[mid + k] <= x`):
 *        `x - arr[mid] >= arr[mid + k] - x`, and because `arr[mid] == arr[mid + k]` could happen with duplicates (`[1, 1, 1, 1]`, `x = 5`), signed difference `x - arr[mid] > arr[mid + k] - x` is FALSE (`0 > 0` is false -> wait: when `arr[mid] == arr[mid + k] < x`, `x - arr[mid] == arr[mid + k] - x` is FALSE because right side is negative! Specifically `x - arr[mid] > 0 > arr[mid + k] - x`!), so `x - arr[mid] <= arr[mid + k] - x` evaluates to FALSE -> forces `low = mid + 1`!
 *    **That signed comparison `x - arr[mid] <= arr[mid + k] - x` handles ALL three cases—including duplicate plateaus—without a single bug!**
 * 1. What I'd naturally try:
 *    Initialize `int answer = arr.length - k;` (the rightmost valid window start,
 *    used if every `mid` prefers shifting right). Search `low = 0` to
 *    `high = arr.length - k - 1`. Whenever `x - arr[mid] <= arr[mid + k] - x`,
 *    record `answer = mid` and search left (`high = mid - 1`); otherwise search
 *    right (`low = mid + 1`). Finally, collect `arr[answer ... answer + k - 1]`.
 * 2. Why it works:
 *    The function `f(mid) = (x - arr[mid]) - (arr[mid + k] - x) = 2x - arr[mid] - arr[mid + k]`
 *    is monotonically non-increasing as `mid` increases (since `arr[mid]` and
 *    `arr[mid + k]` both increase). Thus `x - arr[mid] <= arr[mid + k] - x`
 *    transitions monotonically from `false` to `true`, and binary search finds
 *    the exact first `mid` where `arr[mid]` beats `arr[mid + k]`.
 * 3. Why it's fast/lean enough:
 *    Binary search runs over `N - k` positions in O(log(N - k)) steps (~14 steps
 *    for `N = 10^4`), followed by a single linear copy of `k` elements.
 * 4. What work is being repeated:
 *    None—optimal lower bound since we must inspect `k` elements just to build
 *    the returned `List<Integer>` of size `k`.
 * 5. Final Cost:
 *    Time Complexity: O(log(N - k) + k) — because binary search takes O(log(N - k)) iterations over `[0, N - k - 1]`, and building the output list copies `k` elements in O(k) time.
 *    Space Complexity: O(1) — auxiliary space (excluding the required `k`-element output `List<Integer>`), using only fixed `int` variables (`low`, `high`, `mid`, `answer`).
 *
 * WHICH ONE WOULD I WRITE IN A 45-MINUTE INTERVIEW?
 * -> Approach 3 (Binary Search for window start index with explicit `answer`).
 *    Why: It achieves the optimal O(log(N - k) + k) runtime with O(1) auxiliary
 *    space, avoids the notorious `Math.abs` duplicate-plateau trap by using the
 *    signed inequality `x - arr[mid] <= arr[mid + k] - x`, and uses an explicit
 *    `answer` variable so there is zero doubt about post-loop pointer state.
 *    (Mention Approach 2 first in 20 seconds to show intuition, then write Approach 3!)
 *
 * ----------------------------------------------------------------------------
 * 3. EDGE CASES
 * ----------------------------------------------------------------------------
 * - `x` smaller than all elements in `arr`:
 *   e.g., `arr = [1, 1, 2, 3, 4, 5], k = 4, x = -1` -> `x - arr[mid] <= arr[mid + k] - x` is always true -> `answer` reaches `0` -> `[1, 1, 2, 3]`.
 * - `x` larger than all elements in `arr`:
 *   e.g., `arr = [1, 2, 3, 4, 5], k = 3, x = 100` -> condition is always false -> `answer` stays at initial `N - k = 2` -> `[3, 4, 5]`.
 * - All elements identical (`arr = [1, 1, 1, 1, 1], k = 3, x = 5` or `x = -5`):
 *   - When `x = 5` (to the right): `5 - 1 <= 1 - 5` (`4 <= -4` is false) -> moves right to `answer = 2` -> `[1, 1, 1]`.
 *   - When `x = -5` (to the left): `-5 - 1 <= 1 - (-5)` (`-6 <= 6` is true) -> moves left to `answer = 0` -> `[1, 1, 1]`.
 *   (Using `Math.abs` here would fail when `x = 5` because `|5 - 1| <= |1 - 5|` would be `4 <= 4` true and wrongly move left!)
 * - `k == arr.length` (entire array returned):
 *   e.g., `arr = [1, 2, 3], k = 3, x = 2` -> `high = -1`, loop doesn't run, `answer = 0` -> returns `[1, 2, 3]`.
 * - `k == 1` (single closest element):
 *   e.g., `arr = [1, 3, 5], k = 1, x = 2` -> tie between `1` and `3`, smaller `1` wins -> `[1]`.
 * - Exact distance tie between left and right neighbors:
 *   e.g., `arr = [1, 2, 3, 4, 5], k = 4, x = 3` -> at `mid = 0`, `arr[0]=1` vs `arr[4]=5`: `3 - 1 <= 5 - 3` (`2 <= 2` true) -> keeps `1`, returns `[1, 2, 3, 4]`.
 *
 * ----------------------------------------------------------------------------
 * 4. KEY INSIGHT, EXAMPLES, DRY RUN, PITFALLS, PATTERNS & INTERVIEW SCRIPT
 * ----------------------------------------------------------------------------
 * KEY INSIGHT:
 * Ask yourself: "Instead of picking `k` elements individually, what if I binary
 * search for the **starting index `start`** of the `k`-length window—comparing
 * the element I'd drop on the left (`arr[mid]`) against the element I'd gain
 * on the right (`arr[mid + k]`)?"
 * Correctness intuition: Shifting a window of length `k` from `mid` to `mid + 1`
 * keeps `arr[mid + 1 ... mid + k - 1]` unchanged and swaps `arr[mid]` out for
 * `arr[mid + k]`. Using the *signed* comparison `x - arr[mid] <= arr[mid + k] - x`
 * (without `Math.abs`) accurately ranks `arr[mid]` vs `arr[mid + k]` whether `x`
 * lies to the left, inside, or to the right of the window—even across long runs
 * of duplicate numbers.
 *
 * VISUAL EXAMPLE (ASCII Diagram on `arr = [1, 2, 3, 4, 5]`, `k = 4`, `x = 3`):
 *
 *   Indices:       0    1    2    3    4
 *   Values:      [ 1,   2,   3,   4,   5 ]     (N = 5, k = 4 -> valid start in [0, 1])
 *
 *   Compare `mid = 0` window `[1, 2, 3, 4]` vs `mid + 1 = 1` window `[2, 3, 4, 5]`:
 *                  |<---- window 0 ---->|
 *                [ 1,   2,   3,   4,   5 ]
 *                       |<---- window 1 ---->|
 *                  ^                   ^
 *              arr[mid]=1         arr[mid+k]=5
 *
 *   Signed distance check at `x = 3`:
 *     Left edge (`arr[0] = 1`):  `x - arr[0] = 3 - 1 = 2`
 *     Right edge (`arr[4] = 5`): `arr[4] - x = 5 - 3 = 2`
 *     Is `2 <= 2`? YES -> `arr[0]` wins tie (`1 < 5`), so `answer = 0` -> `[1, 2, 3, 4]`.
 *
 * DRY RUN (Optimal Binary Search on `arr = [1, 2, 3, 4, 5]`, `k = 4`, `x = 3`):
 *   | Iter | low | high | mid | arr[mid] | arr[mid+k] | x - arr[mid] <= arr[mid+k] - x | Action                        | answer |
 *   |------|-----|------|-----|----------|------------|--------------------------------|-------------------------------|--------|
 *   | init |  0  |  0   |  -  |    -     |     -      | Initialize `answer = N - k = 1`| Range `[0, N - k - 1] = [0,0]`|   1    |
 *   |  1   |  0  |  0   |  0  |    1     |     5      | `3 - 1 (2) <= 5 - 3 (2)` TRUE  | Save `answer = 0`, `high = -1`|   0    |
 *   | end  |  0  | -1   |  -  |    -     |     -      | `low > high` -> return slice   | Copy `arr[0..3]` = `[1,2,3,4]`|   0    |
 *
 *   Second Dry Run (Duplicate Plateau Trap: `arr = [1, 1, 1, 10, 10, 10]`, `k = 1`, `x = 9`):
 *   `N = 6, k = 1 -> valid window starts [0..5], search [0..4], initial answer = 5`:
 *   | Iter | low | high | mid | arr[mid] | arr[mid+1] | x - arr[mid] <= arr[mid+1] - x | Action                        | answer |
 *   |------|-----|------|-----|----------|------------|--------------------------------|-------------------------------|--------|
 *   | init |  0  |  4   |  -  |    -     |     -      | Initialize `answer = 5`        | Window size `k = 1`           |   5    |
 *   |  1   |  0  |  4   |  2  |    1     |    10      | `9 - 1 (8) <= 10 - 9 (1)` FALSE| Shift right: `low = 3`        |   5    |
 *   |  2   |  3  |  4   |  3  |   10     |    10      | `9 - 10 (-1) <= 10 - 9 (1)` TRUE| Save `answer = 3`, `high = 2` |   3    |
 *   | end  |  3  |  2   |  -  |    -     |     -      | `low > high` -> return slice   | Copy `arr[3..3]` = `[10]`     |   3    |
 *   (Notice how at Iter 2, `arr[3] == arr[4] == 10` and `x = 9` was to their left:
 *    `-1 <= 1` evaluated TRUE and correctly pushed `answer` to the leftmost `10` at index 3!)
 *
 * PITFALLS (Tempting Mistakes & How to Avoid Them):
 * 1. Using `Math.abs(x - arr[mid]) <= Math.abs(arr[mid + k] - x)` inside binary search:
 *    - **Fatal bug on duplicate runs!** Suppose `arr = [1, 1, 2, 2, 2, 2, 2, 3, 3]`, `k = 3`, `x = 3`.
 *      At `mid = 2`, `arr[2] = 2` and `arr[5] = 2`. Both have `|3 - 2| = 1`!
 *      `Math.abs` sees `1 <= 1` (TRUE) and moves *left* away from `x = 3` toward `1`, returning `[1, 2, 2]` instead of `[2, 3, 3]`!
 *    - **Fix:** Always use the signed comparison `x - arr[mid] <= arr[mid + k] - x`. When `x = 3` is to the right of `arr[2] = 2` and `arr[5] = 2`, `3 - 2 <= 2 - 3` is `1 <= -1` (FALSE), correctly forcing the window right toward `x = 3`!
 * 2. Searching `high = arr.length - k` instead of `high = arr.length - k - 1`:
 *    - If `mid == arr.length - k`, then `arr[mid + k]` accesses `arr[arr.length]`, throwing `ArrayIndexOutOfBoundsException`!
 *    - **Fix:** Search `low = 0` to `high = arr.length - k - 1` and initialize `int answer = arr.length - k;`.
 * 3. Finding `x` with binary search first, then expanding two pointers outward `k` times:
 *    - Works in O(log N + k), which is also fast, but requires messy boundary checks (`left >= 0`, `right < n`, tie-breaking logic) compared to the clean 12-line window-start binary search.
 *
 * PATTERN RECOGNITION:
 * - "When you see a sorted array and want a contiguous `k`-length subarray optimizing a boundary property, think **Binary Search on the Window's Starting Index `start` in `[0, N - k]`**."
 * - Transfers directly to:
 *   1. LeetCode 1539 / LeetCode 34: Boundary-seeking binary search with an explicit `answer` variable.
 *   2. Any fixed-width `k` optimal window problem on sorted data where shifting `mid -> mid + 1` swaps `arr[mid]` for `arr[mid + k]`.
 *
 * INTERVIEW SCRIPT (How to say this out loud):
 * "Because `arr` is sorted in ascending order, the `k` closest elements to `x`
 * must form a contiguous subarray of length `k`. A two-pointer approach starting
 * at both ends and shrinking inward until `k` elements remain takes O(N) time.
 * To optimize to O(log(N - k) + k), I can binary search directly for the
 * starting index `start` of the `k`-element window, which must lie in `[0, N - k]`.
 * At any candidate index `mid` in `[0, N - k - 1]`, shifting the window from
 * `mid` to `mid + 1` drops `arr[mid]` and adds `arr[mid + k]`. Using the signed
 * comparison `x - arr[mid] <= arr[mid + k] - x`—which handles ties and duplicate
 * plateaus without `Math.abs` ambiguity—if `arr[mid]` is better or tied, I record
 * `answer = mid` and search left (`high = mid - 1`); otherwise I search right
 * (`low = mid + 1`). Finally, I return the `k` elements starting at `answer`.
 * That gives us O(log(N - k) + k) time and O(1) auxiliary space."
 *
 * ----------------------------------------------------------------------------
 * 5. FOLLOW-UPS
 * ----------------------------------------------------------------------------
 * Q1: What if `arr` is NOT sorted?
 * A1: We lose contiguous window structure. Use a Max-Heap (`PriorityQueue<Integer>`)
 *     of size `k` ordered by farthest distance first (and larger value first on
 *     ties), scanning all N elements in O(N log k) time and O(k) space, then sort
 *     the `k` survivors in O(k log k) time. (Or Quickselect in O(N) average time.)
 *
 * Q2: What if we want the result sorted by *closeness to `x`* rather than in
 *     ascending order?
 * A2: First find the contiguous window `arr[answer ... answer + k - 1]` in
 *     O(log(N - k)) time. Inside that window, locate the closest element to `x`
 *     and merge outward with two pointers in O(k) time—still O(log N + k) total!
 *
 * Q3: What if `arr` is an immutable stream or stored on disk where random access
 *     is expensive, and `k` is small?
 * A3: Maintain a `Deque<Integer>` of size `k` while streaming left-to-right:
 *     once the deque holds `k` elements, compare the incoming element `num`
 *     against `deque.peekFirst()`. If `Math.abs(num - x) < Math.abs(deque.peekFirst() - x)`,
 *     pop from front and push `num` at back; once `num > x` and `num` fails to
 *     beat `peekFirst()`, terminate early! Uses O(k) space and single-pass streaming.
 *
 * ----------------------------------------------------------------------------
 * 6. JAVA CODE (Idiomatic Java 21+, Self-Contained & Runnable)
 * ----------------------------------------------------------------------------
 */
public class FindKClosestElements {

    /**
     * APPROACH 1: Custom Comparator Sort (Brute Force)
     *
     * Time Complexity:  O(N log N + k log k) — boxes and sorts all N elements by distance,
     *                   then re-sorts the top `k` elements in ascending order.
     * Space Complexity: O(N) — stores all N boxed `Integer` objects in an auxiliary `ArrayList`.
     */
    public static List<Integer> findClosestElementsSort(int[] arr, int k, int x) {
        List<Integer> boxed = new ArrayList<>(arr.length);
        for (int num : arr) {
            boxed.add(num);
        }

        // Sort by |a - x| ascending; break ties by smaller integer value `a`.
        boxed.sort(
            Comparator.comparingInt((Integer a) -> Math.abs(a - x))
                      .thenComparingInt(a -> a)
        );

        List<Integer> result = new ArrayList<>(boxed.subList(0, k));
        // Problem requires the final `k` elements to be returned in ascending order.
        result.sort(Comparator.naturalOrder());
        return result;
    }

    /**
     * APPROACH 2: Two-Pointer Shrinking from Both Ends (Intermediate)
     *
     * Time Complexity:  O(N) — shrinks window by 1 element per step (`N - k` steps), then copies `k` items.
     * Space Complexity: O(1) — auxiliary space (excluding the `k`-element output list).
     */
    public static List<Integer> findClosestElementsTwoPointers(int[] arr, int k, int x) {
        int left = 0;
        int right = arr.length - 1;

        // Evict the farther endpoint until the window size drops to `k`.
        while (right - left + 1 > k) {
            // On distance tie, keep `arr[left]` (smaller value) and drop `arr[right]`.
            if (Math.abs(arr[left] - x) <= Math.abs(arr[right] - x)) {
                right--;
            } else {
                left++;
            }
        }

        List<Integer> result = new ArrayList<>(k);
        for (int i = left; i <= right; i++) {
            result.add(arr[i]);
        }
        return result;
    }

    /**
     * APPROACH 3: Binary Search on Window Starting Index with Explicit `answer` (Optimal)
     *
     * Step-by-step Complexity:
     * - Binary Search Loop: O(log(N - k)) iterations over `[0, N - k - 1]`; O(1) per iteration.
     * - Output Construction: O(k) time to copy `arr[answer ... answer + k - 1]` into `ArrayList`.
     *
     * Total Time Complexity:  O(log(N - k) + k) — logarithmic search plus linear copy of `k` elements.
     * Total Space Complexity: O(1) — auxiliary space (only primitive `int` pointers `low`, `high`, `mid`, `answer`).
     */
    public static List<Integer> findClosestElementsOptimal(int[] arr, int k, int x) {
        int n = arr.length;

        // The starting index of a `k`-length window must lie in `[0, n - k]`.
        // We search `mid` over `[0, n - k - 1]` so `mid + k` is strictly `< n` (always in bounds).
        int low = 0;
        int high = n - k - 1;

        // Explicit `answer` variable initialized to `n - k` (the rightmost valid window start):
        // Covers `k == n` (loop skipped, `answer = 0`) and `x >= arr[n - 1]` (every `mid` shifts right).
        // Concrete example: arr = [1, 2, 3, 4, 5], k = 4, x = 3 -> `answer` starts at 1, updates to 0 at mid=0.
        int answer = n - k;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Compare window `[mid .. mid + k - 1]` vs `[mid + 1 .. mid + k]`.
            // They share `k - 1` elements and differ ONLY at `arr[mid]` vs `arr[mid + k]`.
            // IMPORTANT: Use signed difference (NOT `Math.abs`) so duplicate plateaus
            // (where `arr[mid] == arr[mid + k]`) still move toward `x` properly!
            if (x - arr[mid] <= arr[mid + k] - x) {
                // `arr[mid]` is closer to `x` than `arr[mid + k]` (or tied, so smaller `arr[mid]` wins).
                // Record `mid` as a valid window start and search left for an even earlier valid start.
                answer = mid;
                high = mid - 1;
            } else {
                // `arr[mid + k]` is strictly closer to `x`; discard `mid` and everything left of it.
                low = mid + 1;
            }
        }

        // Collect the contiguous `k`-length window starting at `answer`.
        List<Integer> result = new ArrayList<>(k);
        for (int i = answer; i < answer + k; i++) {
            result.add(arr[i]);
        }
        return result;
    }

    // Java 21+ record for clean, self-documenting test cases.
    private record TestCase(String name, int[] arr, int k, int x, List<Integer> expected) {}

    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase("Example 1: Tie-break left", new int[]{1, 2, 3, 4, 5}, 4, 3, List.of(1, 2, 3, 4)),
            new TestCase("Example 2: x smaller than min", new int[]{1, 1, 2, 3, 4, 5}, 4, -1, List.of(1, 1, 2, 3)),
            new TestCase("Edge: x larger than max", new int[]{1, 2, 3, 4, 5}, 3, 100, List.of(3, 4, 5)),
            new TestCase("Edge: Duplicate plateau (x right)", new int[]{1, 1, 2, 2, 2, 2, 2, 3, 3}, 3, 3, List.of(2, 3, 3)),
            new TestCase("Edge: Duplicate plateau (x left)", new int[]{1, 1, 1, 10, 10, 10}, 1, 9, List.of(10)),
            new TestCase("Edge: All identical elements", new int[]{5, 5, 5, 5, 5}, 3, 10, List.of(5, 5, 5)),
            new TestCase("Edge: k == arr.length", new int[]{2, 4, 6}, 3, 5, List.of(2, 4, 6)),
            new TestCase("Edge: k == 1 with tie", new int[]{1, 3, 5}, 1, 2, List.of(1)),
            new TestCase("Edge: Negative numbers & x = 0", new int[]{-5, -2, 0, 1, 4}, 3, 0, List.of(-2, 0, 1))
        );

        System.out.println("Running cross-checks across Custom Sort, Two Pointers, and Optimal Binary Search...\n");

        for (TestCase tc : testCases) {
            List<Integer> resSort = findClosestElementsSort(tc.arr(), tc.k(), tc.x());
            List<Integer> resTwoPtr = findClosestElementsTwoPointers(tc.arr(), tc.k(), tc.x());
            List<Integer> resOptimal = findClosestElementsOptimal(tc.arr(), tc.k(), tc.x());

            boolean passed = resSort.equals(tc.expected())
                          && resTwoPtr.equals(tc.expected())
                          && resOptimal.equals(tc.expected());

            if (!passed) {
                throw new AssertionError(
                    "FAILED [" + tc.name() + "]: expected " + tc.expected()
                    + ", got sort=" + resSort
                    + ", twoPtr=" + resTwoPtr
                    + ", optimal=" + resOptimal
                );
            }

            System.out.printf("PASS | %-34s | arr=%-26s k=%d, x=%-3d -> %s%n",
                tc.name(), Arrays.toString(tc.arr()), tc.k(), tc.x(), resOptimal);
        }

        System.out.println("\nAll " + testCases.size() + " test cases passed across all 3 approaches!");
    }
}

/*
 * ----------------------------------------------------------------------------
 * 7. SUMMARY
 * ----------------------------------------------------------------------------
 * - Core Pattern:
 *   Binary Search on Fixed-Length Window Start Index (`start` in `[0, N - k]`)
 *   with an explicit `answer` variable.
 *
 * - Key Observation:
 *   Because `arr` is sorted, the `k` closest elements always form a contiguous
 *   window `[start ... start + k - 1]`. Shifting `mid -> mid + 1` swaps `arr[mid]`
 *   for `arr[mid + k]`, and the signed inequality `x - arr[mid] <= arr[mid + k] - x`
 *   monotonically identifies the optimal starting index in O(log(N - k)) time.
 *
 * - Worth Memorizing vs. Understanding:
 *   * Understand WHY `x - arr[mid] <= arr[mid + k] - x` uses signed differences
 *     rather than `Math.abs(...)` (to prevent duplicate plateaus from moving in
 *     the wrong direction).
 *   * Memorize searching `low = 0` to `high = n - k - 1` with `int answer = n - k;`
 *     so `arr[mid + k]` is always in bounds and the trailing window edge case
 *     is handled automatically.
 *
 * - Most Common Trap:
 *   Wrapping both sides in `Math.abs(...)`, which breaks whenever `arr[mid] == arr[mid + k]`
 *   on a duplicate run and causes binary search to drift away from `x`.
 *
 * - One-Line Mental Trigger:
 *   "Sorted array + k closest elements -> binary search window start `mid` in `[0, n-k-1]`;
 *   if `x - arr[mid] <= arr[mid + k] - x`, save `answer = mid` and move left."
 * ============================================================================
 */
