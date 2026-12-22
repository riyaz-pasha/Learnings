import java.util.*;

/**
 * =====================================================================================
 * GOOGLE-STYLE MOCK INTERVIEW: MERGE INTERVALS (LeetCode 56)
 * =====================================================================================
 *
 * This file is structured as a complete interview walkthrough, following the standard
 * 13-section deep-dive format:
 *   1. Problem Restatement
 *   2. Clarifying Questions
 *   3. Examples & Edge Cases
 *   4/5/6. All Possible Solutions (paradigm sweep)
 *   7. Comparison Table
 *   8. Recommended Interview Approach
 *   9. Deep Dive: Optimal Solution
 *  10. Dry Run / Trace
 *  11. Closing Summary
 *  12. Follow-Up Questions
 *  13. Common Candidate Mistakes
 *
 * Compile & run:
 *   javac MergeIntervals.java && java MergeIntervals
 * =====================================================================================
 */
class MergeIntervals {

    /*
     * =================================================================================
     * SECTION 1: RESTATE THE PROBLEM
     * =================================================================================
     *
     * In plain language: I'm given a list of closed intervals [start, end], where
     * start <= end for each interval. Two intervals "overlap" if they share at least
     * one point in common -- this includes the boundary case where one interval's end
     * equals another's start (e.g. [1,4] and [4,5] overlap at the point 4). My job is
     * to collapse all overlapping intervals into the smallest possible set of
     * non-overlapping intervals that still covers exactly the same set of points as
     * the original input.
     *
     * Inputs:
     *   - int[][] intervals, where intervals[i] = {start_i, end_i}
     *
     * Outputs:
     *   - int[][] representing the merged, non-overlapping intervals
     *   - Order of the output is expected to be sorted by start time (this is the
     *     conventional LeetCode contract, and I'll confirm it as a clarifying question)
     *
     * Constraints (as given):
     *   - 1 <= intervals.length <= 10^3
     *   - intervals[i].length == 2
     *   - 0 <= start_i <= end_i <= 10^4
     *
     * Key implicit assumptions I should verify:
     *   - Intervals are closed on both ends (inclusive), so touching endpoints count
     *     as overlapping and must be merged.
     *   - The input is NOT guaranteed to be sorted.
     *   - Duplicate or fully-contained intervals are possible and must collapse
     *     correctly.
     */

    /*
     * =================================================================================
     * SECTION 2: CLARIFYING QUESTIONS
     * =================================================================================
     *
     * Q1: Are intervals closed (inclusive) on both endpoints, so that [1,4] and [4,5]
     *     count as overlapping and should merge into [1,5]?
     *     ASSUMED ANSWER: Yes, closed intervals; touching at a single point counts
     *     as an overlap and must be merged. This matches the given constraint
     *     start_i <= end_i (no invalid/empty intervals).
     *
     * Q2: Is the input array guaranteed to be sorted by start time, or in any
     *     particular order?
     *     ASSUMED ANSWER: No guarantee of any ordering. I must sort myself.
     *
     * Q3: Can intervals be duplicates, or can one interval be fully contained within
     *     another (e.g. [1,10] and [2,3])?
     *     ASSUMED ANSWER: Yes, both are possible and must be handled correctly by
     *     the merge logic (the containment case naturally falls out of taking a
     *     running max of the end time).
     *
     * Q4: What should the output order be -- sorted by start time, or does order not
     *     matter as long as the interval set is correct?
     *     ASSUMED ANSWER: Sorted ascending by start time, matching LeetCode's
     *     expected output format and general intuition for interval problems.
     *
     * Q5: Is the input array allowed to be empty, and if so what should I return?
     *     ASSUMED ANSWER: Per constraints, length >= 1, so I don't strictly need to
     *     handle empty input, but I will defensively return an empty array rather
     *     than throwing, since it costs nothing and is safer in production code.
     *
     * Q6: Are negative start/end values possible?
     *     ASSUMED ANSWER: No -- constraints guarantee 0 <= start_i <= end_i <= 10^4,
     *     so all values are small non-negative integers. This means I don't need
     *     `long` for overflow protection here (unlike some other interval/sum
     *     problems I've worked on), since 10^4 is nowhere near int overflow range.
     *
     * Q7: Should the original input array be mutated, or should I return a new
     *     array/list and leave the input untouched?
     *     ASSUMED ANSWER: Return a new structure; don't mutate the caller's array,
     *     since that's a common source of subtle bugs and surprises for callers.
     *
     * Q8: Is this a one-shot batch call, or do intervals arrive as a stream and I
     *     need to support incremental insertion (i.e. the "Insert Interval" variant)?
     *     ASSUMED ANSWER: One-shot batch call on a fixed input array. I'll mention
     *     the streaming/insert variant as a follow-up extension, not the core ask.
     */

    /*
     * =================================================================================
     * SECTION 3: EXAMPLES & EDGE CASES
     * =================================================================================
     *
     * Example 1 (Normal case, unsorted input, multiple overlaps):
     *   Input:  [[1,3],[8,10],[2,6],[15,18]]
     *   Sorted: [[1,3],[2,6],[8,10],[15,18]]
     *   Trace:  [1,3] and [2,6] overlap (2 <= 3) -> merge to [1,6]
     *           [1,6] and [8,10] do NOT overlap (8 > 6) -> emit [1,6], start new [8,10]
     *           [8,10] and [15,18] do NOT overlap (15 > 10) -> emit [8,10], start new [15,18]
     *   Output: [[1,6],[8,10],[15,18]]
     *
     * Example 2 (Boundary / touching case -- the trap most candidates miss):
     *   Input:  [[1,4],[4,5]]
     *   Trace:  4 <= 4 is true -> intervals TOUCH at the single point x=4, so they
     *           must merge, even though neither interval is "inside" the other.
     *   Output: [[1,5]]
     *   This is the classic off-by-one trap: using strict `<` instead of `<=` in the
     *   overlap check would incorrectly leave these as two separate intervals.
     *
     * Example 3 (Edge case: single interval, and full containment):
     *   Input:  [[1,4]]                      -> Output: [[1,4]]  (nothing to merge)
     *   Input:  [[1,10],[2,3],[4,5]]          -> Output: [[1,10]] (both inner intervals
     *           are fully swallowed by the first; this is why I take max(end) rather
     *           than just overwriting the end -- otherwise [4,5] would incorrectly
     *           shrink the merged interval's end back down)
     */

    /*
     * =================================================================================
     * SECTION 4-6: ALL POSSIBLE SOLUTIONS (Paradigm Sweep)
     * =================================================================================
     *
     * Applicable paradigms:
     *   - Brute force (pairwise merge-and-restart)      -> Approach 1
     *   - Sorting-based sweep                            -> Approach 2 (OPTIMAL)
     *   - Hashing / coordinate marking                   -> Approach 3
     *
     * Paradigms explicitly ruled out (naming them signals structured thinking):
     *   - Two pointer / sliding window: doesn't apply -- there's no single array of
     *     values to slide a window over; intervals must first be ordered by start
     *     time before any linear scan makes sense, which is exactly what the sorting
     *     approach already does. Sliding window is for contiguous subarray/substring
     *     problems with a monotonic cost function, not interval merging.
     *   - Divide and conquer: technically possible (split, recursively merge halves,
     *     merge the boundary), but it only matches sort's O(n log n) at best with
     *     added implementation complexity -- no asymptotic win, so not worth it here.
     *   - Greedy: the sort-and-sweep approach IS a greedy algorithm (greedily extend
     *     the current merged interval whenever possible) -- I'll fold this into
     *     Approach 2 rather than listing it separately.
     *   - Dynamic programming: no overlapping subproblems or optimal substructure to
     *     exploit here; there's no "choice" to optimize over, just a merge condition.
     *   - Tree / graph traversal: no natural graph structure unless you explicitly
     *     build an interval overlap graph (see Approach 4 as a theoretical curiosity).
     *   - Heap / priority queue: relevant for the *streaming* variant (see follow-ups)
     *     where intervals arrive over time and you need the next-earliest-start
     *     efficiently, but adds unnecessary O(log n) overhead for a static batch
     *     input that we can just sort once.
     *   - Binary search: useful for the "Insert Interval" variant to locate insertion
     *     point in an already-sorted list, but the base merge problem doesn't have a
     *     pre-sorted structure to binary search into.
     *   - Monotonic stack/deque: actually a valid *implementation detail* for the
     *     sweep -- I use an explicit stack-like "last merged interval" pattern in
     *     Approach 2, which is conceptually a monotonic stack of non-overlapping
     *     intervals ordered by start time.
     *   - Trie / segment tree: massive overkill for this problem size (n <= 10^3,
     *     values <= 10^4); no prefix/range-query structure is being asked for.
     */

    // ---------------------------------------------------------------------------------
    // Approach 1: Brute Force (Repeated Pairwise Merge)
    // ---------------------------------------------------------------------------------
    /*
     * Core idea: Repeatedly scan all pairs of intervals. Whenever two overlap, merge
     * them into one and restart the scan. Keep going until a full pass finds no more
     * overlapping pairs. This is the "prove correctness with the dumbest possible
     * method" baseline -- I would state this first in an interview purely to lock in
     * a mental model of correctness, not to actually code it out fully unless asked.
     *
     * Paradigm: brute force / fixed-point iteration.
     *
     * Time Complexity: O(n^3) worst case -- O(n^2) pairs scanned per pass, and up to
     *   O(n) passes/merges can occur before reaching a fixed point.
     * Space Complexity: O(n) for the working list of intervals (ignoring output).
     *
     * Pros:
     *   - Trivial to reason about; obviously correct since it directly implements the
     *     "merge two intervals if they overlap" definition with no cleverness.
     * Cons:
     *   - Cubic time is unacceptable even for n = 10^3 (up to ~10^9 operations).
     *   - Ugly to implement cleanly (mutating a list while iterating it).
     *
     * When to use: Never in production or as a final interview answer -- only as a
     * sanity-check baseline stated verbally, or for tiny n in a non-performance-
     * critical script.
     */
    public static int[][] mergeBruteForce(int[][] intervals) {
        if (intervals.length == 0) return new int[0][];

        // Use a mutable list so we can merge-and-restart easily.
        List<int[]> working = new ArrayList<>();
        for (int[] interval : intervals) {
            working.add(new int[]{interval[0], interval[1]});
        }

        boolean mergedSomething = true;
        while (mergedSomething) {
            mergedSomething = false;

            outerLoop:
            for (int i = 0; i < working.size(); i++) {
                for (int j = i + 1; j < working.size(); j++) {
                    int[] intervalA = working.get(i);
                    int[] intervalB = working.get(j);

                    // Overlap condition for closed intervals: they share a point iff
                    // A.start <= B.end AND B.start <= A.end.
                    boolean overlaps = intervalA[0] <= intervalB[1] && intervalB[0] <= intervalA[1];

                    if (overlaps) {
                        int mergedStart = Math.min(intervalA[0], intervalB[0]);
                        int mergedEnd = Math.max(intervalA[1], intervalB[1]);

                        // Remove B first (higher index) to keep index i valid.
                        working.remove(j);
                        working.remove(i);
                        working.add(new int[]{mergedStart, mergedEnd});

                        mergedSomething = true;
                        break outerLoop; // restart the scan from a clean state
                    }
                }
            }
        }

        // Sort final result by start time for a deterministic, conventional output.
        working.sort((a, b) -> Integer.compare(a[0], b[0]));
        return working.toArray(new int[0][]);
    }

    // ---------------------------------------------------------------------------------
    // Approach 2: Sort by Start Time + Linear Sweep (OPTIMAL)
    // ---------------------------------------------------------------------------------
    /*
     * Core idea: Sort intervals by start time. Then walk through them once, keeping
     * a "current merged interval" (conceptually the top of a monotonic stack of
     * finalized, non-overlapping intervals). For each new interval, if its start is
     * <= the current merged interval's end, they overlap (or touch) -- extend the
     * current merged interval's end to the max of the two ends. Otherwise, the
     * current merged interval is finalized; push it to the result and start a new
     * "current" with this interval.
     *
     * Paradigm: sorting + greedy linear sweep (equivalently, a monotonic stack of
     * non-overlapping intervals ordered by start time).
     *
     * Time Complexity: O(n log n), dominated by the sort. The sweep itself is O(n).
     * Space Complexity: O(n) for the sorted copy and the output list. (O(log n) to
     *   O(n) additional for the sort's internal recursion/temp arrays depending on
     *   the sort algorithm used, which is implementation detail, not asymptotically
     *   significant here.)
     *
     * Pros:
     *   - Optimal time complexity for this problem (you provably cannot merge
     *     intervals without at least sorting them -- the problem is sorting-hard).
     *   - Simple, linear, easy to trace and explain -- ideal for whiteboard coding.
     *   - Naturally handles containment (max of ends) and touching (<=) correctly.
     * Cons:
     *   - None significant for this problem's constraints; if the input were already
     *     guaranteed sorted, you could drop to O(n) time by skipping the sort.
     *
     * When to use: This is the approach I would write in a real interview -- it's
     * optimal, clean, and demonstrates the key insight (sort first, then a single
     * greedy pass suffices) without unnecessary machinery.
     */
    public static int[][] mergeOptimal(int[][] intervals) {
        if (intervals.length == 0) return new int[0][];

        // Defensive copy + sort by start time; never mutate the caller's array.
        int[][] sortedIntervals = intervals.clone();
        Arrays.sort(sortedIntervals, Comparator.comparingInt(interval -> interval[0]));

        List<int[]> mergedResult = new ArrayList<>();
        int[] currentMerged = sortedIntervals[0].clone();

        for (int index = 1; index < sortedIntervals.length; index++) {
            int[] candidate = sortedIntervals[index];

            if (candidate[0] <= currentMerged[1]) {
                // Overlaps or touches the current merged interval -- extend it.
                // Must take max(), not just overwrite, to correctly handle full
                // containment (e.g. current=[1,10], candidate=[2,3]).
                currentMerged[1] = Math.max(currentMerged[1], candidate[1]);
            } else {
                // No overlap -- finalize the current merged interval and start fresh.
                mergedResult.add(currentMerged);
                currentMerged = candidate.clone();
            }
        }
        mergedResult.add(currentMerged); // don't forget the last one!

        return mergedResult.toArray(new int[0][]);
    }

    // ---------------------------------------------------------------------------------
    // Approach 3: Hashing / Coordinate Marking (Bucket Sweep)
    // ---------------------------------------------------------------------------------
    /*
     * Core idea: Since endpoints are bounded (0 <= value <= 10^4), we can allocate a
     * boolean array covering the entire value range, mark every integer point covered
     * by any interval, then scan left to right and extract maximal contiguous runs of
     * marked points as the merged intervals.
     *
     * Paradigm: hashing/bucketing by coordinate value (a form of counting-sort-like
     * marking, not true hashing, but grouped here since it uses direct-address
     * mapping the way a hash table would for small bounded keys).
     *
     * Time Complexity: O(n * R + R), where R is the coordinate range (up to 10^4).
     *   Marking each interval's points costs O(interval length), which sums to O(n*R)
     *   in the worst case (e.g. n intervals all spanning [0, 10^4]).
     * Space Complexity: O(R) for the marking array.
     *
     * Pros:
     *   - Conceptually simple; easy to get right for integer-bounded inputs.
     * Cons:
     *   - Only works because constraints bound values to <= 10^4 -- breaks
     *     immediately if endpoints were floating point or unbounded (e.g. 10^9),
     *     unlike Approach 2 which is agnostic to value range.
     *   - Strictly worse than Approach 2 in the general case: O(n*R) can be far
     *     worse than O(n log n) when R >> n (e.g. n=10, R=10^4).
     *
     * When to use: Only pedagogically, or if you specifically need per-point
     * coverage information as a byproduct. Not something I'd choose over Approach 2
     * in a real interview -- I include it here to show the paradigm was considered
     * and consciously ruled out, not overlooked.
     */
    public static int[][] mergeCoordinateMarking(int[][] intervals) {
        if (intervals.length == 0) return new int[0][];

        int maxEnd = 0;
        for (int[] interval : intervals) {
            maxEnd = Math.max(maxEnd, interval[1]);
        }

        boolean[] covered = new boolean[maxEnd + 2]; // +2 for a safe sentinel boundary
        for (int[] interval : intervals) {
            for (int point = interval[0]; point <= interval[1]; point++) {
                covered[point] = true;
            }
        }

        List<int[]> mergedResult = new ArrayList<>();
        int pointer = 0;
        while (pointer < covered.length) {
            if (covered[pointer]) {
                int runStart = pointer;
                while (pointer < covered.length && covered[pointer]) {
                    pointer++;
                }
                mergedResult.add(new int[]{runStart, pointer - 1});
            } else {
                pointer++;
            }
        }

        return mergedResult.toArray(new int[0][]);
    }

    /*
     * =================================================================================
     * SECTION 7: APPROACHES COMPARISON TABLE
     * =================================================================================
     *
     * | Approach                        | Time         | Space | Best For                | Limitations                              |
     * |----------------------------------|--------------|-------|--------------------------|-------------------------------------------|
     * | 1. Brute Force (pairwise merge)  | O(n^3)       | O(n)  | Verbal baseline only     | Far too slow; awkward mutation logic      |
     * | 2. Sort + Linear Sweep (OPTIMAL) | O(n log n)   | O(n)  | General-purpose, interview| None significant for given constraints   |
     * | 3. Coordinate Marking (bucketing)| O(n*R + R)   | O(R)  | Small bounded ranges only| Breaks for large/unbounded/float endpoints|
     *
     * (R = value range of endpoints, here bounded by 10^4 per the problem constraints)
     */

    /*
     * =================================================================================
     * SECTION 8: RECOMMENDED APPROACH FOR INTERVIEW
     * =================================================================================
     *
     * I would present Approach 2 (Sort by Start Time + Linear Sweep) as my final
     * answer, following the standard "safe-then-optimal" interview flow:
     *
     *   1. State the brute-force pairwise-merge idea verbally in ~20 seconds to show
     *      I understand the problem's correctness condition, but explicitly say I
     *      won't code it because it's cubic and clearly not what's being tested.
     *   2. Immediately pivot to the key insight: "If I sort by start time first, I
     *      only ever need to compare each interval to the *most recently finalized*
     *      merged interval -- a single linear pass suffices." This is the moment
     *      that demonstrates the core algorithmic insight interviewers are listening
     *      for.
     *   3. Code Approach 2 directly as the final solution.
     *
     * Why this is the right call:
     *   - Optimality: O(n log n) is provably optimal here -- you cannot merge
     *     intervals without effectively sorting them, so this is the best possible
     *     asymptotic complexity for the general (unbounded value range) version.
     *   - Clarity: the greedy sweep is easy to state, easy to code without bugs, and
     *     easy to trace live on a whiteboard -- exactly what's wanted in a 30-45
     *     minute interview slot.
     *   - Coding speed: this is maybe 15-20 lines of core logic, leaving time for
     *     clarifying questions, testing, and follow-ups.
     *   - I would explicitly mention Approach 3 (coordinate marking) exists but is
     *     strictly worse in the general case and only viable because of this
     *     problem's specific small bound on endpoint values -- this shows awareness
     *     of the paradigm without wasting interview time coding an inferior solution.
     */

    /*
     * =================================================================================
     * SECTION 9: DEEP DIVE -- OPTIMAL SOLUTION (Production-Quality)
     * =================================================================================
     */

    /**
     * Merges all overlapping intervals in the input and returns the minimal set of
     * non-overlapping intervals that covers the same set of points, sorted by start
     * time.
     * <p>
     * Two closed intervals {@code [a, b]} and {@code [c, d]} are considered
     * overlapping (and are merged) if they share at least one point in common,
     * including the boundary case where {@code c == b} (i.e. they merely touch).
     * <p>
     * Algorithm: sort by start time, then perform a single greedy linear sweep,
     * extending a running "current merged interval" whenever the next interval's
     * start falls within (or at) its end, and finalizing it otherwise.
     *
     * @param intervals array of {@code [start, end]} pairs; not mutated by this
     *                  method. Each interval must satisfy {@code start <= end}.
     * @return a new array of merged, non-overlapping intervals sorted by start time.
     *         Returns an empty array if {@code intervals} is empty.
     * @throws IllegalArgumentException if any interval is malformed (wrong length,
     *                                  or start > end), since silently "fixing" bad
     *                                  input would hide caller bugs.
     */
    public static int[][] mergeIntervalsOptimal(int[][] intervals) {
        // Defensive validation -- production code shouldn't silently trust input,
        // even though the stated constraints guarantee well-formed intervals.
        Objects.requireNonNull(intervals, "intervals must not be null");
        for (int[] interval : intervals) {
            if (interval == null || interval.length != 2) {
                throw new IllegalArgumentException("Each interval must be a length-2 array.");
            }
            if (interval[0] > interval[1]) {
                throw new IllegalArgumentException(
                    "Invalid interval: start (" + interval[0] + ") > end (" + interval[1] + ")"
                );
            }
        }

        if (intervals.length == 0) {
            return new int[0][];
        }
        if (intervals.length == 1) {
            // Trivial fast path: nothing to merge, but still return a fresh copy.
            return new int[][]{intervals[0].clone()};
        }

        // Step 1: Defensive copy + sort by start time. We never mutate the caller's
        // array -- copying each row protects both the array-of-arrays structure and
        // the individual interval contents from later in-place mutation below.
        int[][] sortedIntervals = new int[intervals.length][];
        for (int index = 0; index < intervals.length; index++) {
            sortedIntervals[index] = intervals[index].clone();
        }
        Arrays.sort(sortedIntervals, Comparator.comparingInt(interval -> interval[0]));

        // Step 2: Greedy linear sweep. `currentMerged` plays the role of the top of a
        // monotonic stack of finalized, non-overlapping intervals -- we only ever
        // need to compare against it, never against older finalized intervals,
        // because the sort guarantees start times are non-decreasing.
        List<int[]> mergedResult = new ArrayList<>(sortedIntervals.length);
        int[] currentMerged = sortedIntervals[0];

        for (int index = 1; index < sortedIntervals.length; index++) {
            int[] candidateInterval = sortedIntervals[index];

            // Overlap/touch check: since sortedIntervals is sorted by start,
            // candidateInterval.start >= currentMerged.start is already guaranteed.
            // We only need to check whether it starts at or before currentMerged's
            // end to know if it overlaps or touches.
            if (candidateInterval[0] <= currentMerged[1]) {
                // Extend using max(), NOT direct assignment -- this correctly
                // handles full containment, e.g. currentMerged=[1,10],
                // candidateInterval=[2,3] must leave the end at 10, not shrink to 3.
                currentMerged[1] = Math.max(currentMerged[1], candidateInterval[1]);
            } else {
                // No overlap: currentMerged is final. Emit it and start fresh.
                mergedResult.add(currentMerged);
                currentMerged = candidateInterval;
            }
        }
        // The last currentMerged never gets a chance to be "finalized" inside the
        // loop, since finalization only happens when a *later* non-overlapping
        // interval is found -- so we must add it explicitly after the loop ends.
        mergedResult.add(currentMerged);

        return mergedResult.toArray(new int[0][]);
    }

    /*
     * =================================================================================
     * SECTION 10: DRY RUN / TRACE
     * =================================================================================
     *
     * Tracing mergeIntervalsOptimal on Example 1: [[1,3],[8,10],[2,6],[15,18]]
     *
     * Step 0 (after sort by start time):
     *   sortedIntervals = [[1,3], [2,6], [8,10], [15,18]]
     *   currentMerged   = [1,3]
     *   mergedResult    = []
     *
     * Step 1 (index=1, candidateInterval=[2,6]):
     *   Check: candidate.start (2) <= currentMerged.end (3)? YES -> overlap.
     *   currentMerged.end = max(3, 6) = 6
     *   currentMerged   = [1,6]
     *   mergedResult    = []
     *
     * Step 2 (index=2, candidateInterval=[8,10]):
     *   Check: candidate.start (8) <= currentMerged.end (6)? NO -> no overlap.
     *   Finalize currentMerged: mergedResult = [[1,6]]
     *   currentMerged   = [8,10]
     *
     * Step 3 (index=3, candidateInterval=[15,18]):
     *   Check: candidate.start (15) <= currentMerged.end (10)? NO -> no overlap.
     *   Finalize currentMerged: mergedResult = [[1,6], [8,10]]
     *   currentMerged   = [15,18]
     *
     * Step 4 (loop ends):
     *   Add final currentMerged: mergedResult = [[1,6], [8,10], [15,18]]
     *
     * Final Output: [[1,6], [8,10], [15,18]]   <-- matches expected result.
     */

    /*
     * =================================================================================
     * SECTION 11: CLOSING SUMMARY
     * =================================================================================
     *
     * - Brute force (O(n^3)) proves correctness conceptually but is never viable to
     *   actually code or ship.
     * - Sort + linear sweep (O(n log n) time, O(n) space) is optimal for the general
     *   problem and is what I'd write in an interview or in production.
     * - Coordinate marking (O(n*R)) is a valid alternative ONLY because this specific
     *   problem bounds endpoint values to <= 10^4; it does not generalize and is
     *   strictly worse when the value range is large relative to n.
     *
     * Known limitations / assumptions of the final solution:
     *   - Assumes closed intervals where touching endpoints (start == previous end)
     *     count as overlapping, per the problem's implicit convention.
     *   - Assumes int is sufficient for interval bounds (constraints guarantee
     *     values <= 10^4, far below Integer overflow range, so no `long` needed here
     *     -- unlike accumulation-heavy problems where I'd default to `long`).
     *   - Throws on malformed input (start > end, wrong array shape) rather than
     *     silently normalizing it, which is the right call for a public API surface.
     */

    /*
     * =================================================================================
     * SECTION 12: FOLLOW-UP QUESTIONS
     * =================================================================================
     *
     * 1. "Insert Interval" variant: given an already-sorted, already-merged list of
     *    intervals, insert one new interval and merge as needed in O(n) time without
     *    re-sorting. (This is LeetCode 57 -- a natural extension.)
     *
     * 2. What if intervals arrive as a continuous stream and you need to query the
     *    current merged state at any time? (Suggests a balanced BST / TreeMap keyed
     *    by start time, or a heap-based approach for efficient incremental updates.)
     *
     * 3. What if n could be up to 10^7 and endpoint values up to 10^9 -- does your
     *    approach still hold? (Sort + sweep still works at O(n log n); coordinate
     *    marking would become infeasible due to memory.)
     *
     * 4. How would you parallelize this across multiple machines for a very large
     *    interval set (e.g. merge intervals within shards, then merge across shard
     *    boundaries)?
     *
     * 5. Can you find the minimum number of intervals to remove to make the rest
     *    non-overlapping, instead of merging them? (This is a related but distinct
     *    greedy interval-scheduling problem, LeetCode 435.)
     *
     * 6. What if instead of merging, you needed to find all intervals that overlap
     *    with a given query interval efficiently, across many repeated queries?
     *    (Suggests an interval tree or segment tree for O(log n + k) query time.)
     */

    /*
     * =================================================================================
     * SECTION 13: WHAT CANDIDATES TYPICALLY MISS
     * =================================================================================
     *
     * 1. Using strict `<` instead of `<=` in the overlap check. Since intervals are
     *    closed, touching at a single shared point (e.g. [1,4] and [4,5]) still
     *    counts as an overlap and must be merged. This is the single most common bug
     *    on this problem.
     *
     * 2. Overwriting the merged interval's end directly instead of taking
     *    max(currentEnd, candidateEnd). This silently produces wrong answers when a
     *    later interval is fully contained within the current merged interval (e.g.
     *    current=[1,10], next=[2,3] -- overwriting would incorrectly shrink the end
     *    to 3).
     *
     * 3. Forgetting to sort the input first. Candidates sometimes jump straight to a
     *    single linear pass assuming input order reflects start-time order, which
     *    fails the moment the input isn't pre-sorted (and nothing in the problem
     *    statement guarantees that it is).
     *
     * 4. Forgetting to append the final "currentMerged" interval after the loop ends.
     *    Since finalization inside the loop only triggers when a *later*
     *    non-overlapping interval is found, the very last merged interval never gets
     *    flushed unless you explicitly add it once the loop completes -- an easy
     *    off-by-one to miss under interview pressure.
     */

    /*
     * =================================================================================
     * TEST HARNESS: cross-validates all three approaches against each other and
     * against hand-verified expected outputs.
     * =================================================================================
     */
    public static void main(String[] args) {
        List<TestCase> testCases = List.of(
            new TestCase(
                "Normal case: multiple overlaps, unsorted input",
                new int[][]{{1, 3}, {8, 10}, {2, 6}, {15, 18}},
                new int[][]{{1, 6}, {8, 10}, {15, 18}}
            ),
            new TestCase(
                "Boundary case: touching intervals must merge",
                new int[][]{{1, 4}, {4, 5}},
                new int[][]{{1, 5}}
            ),
            new TestCase(
                "Edge case: single interval, nothing to merge",
                new int[][]{{1, 4}},
                new int[][]{{1, 4}}
            ),
            new TestCase(
                "Edge case: full containment requires max(), not overwrite",
                new int[][]{{1, 10}, {2, 3}, {4, 5}},
                new int[][]{{1, 10}}
            ),
            new TestCase(
                "Non-overlapping intervals stay separate",
                new int[][]{{1, 4}, {5, 6}},
                new int[][]{{1, 4}, {5, 6}}
            ),
            new TestCase(
                "Duplicate intervals collapse to one",
                new int[][]{{1, 4}, {1, 4}},
                new int[][]{{1, 4}}
            ),
            new TestCase(
                "Single-point intervals",
                new int[][]{{0, 0}, {0, 0}},
                new int[][]{{0, 0}}
            ),
            new TestCase(
                "Everything merges into one giant interval",
                new int[][]{{5, 7}, {1, 3}, {2, 4}, {6, 8}, {9, 10}, {10, 11}},
                new int[][]{{1, 4}, {5, 8}, {9, 11}}
            )
        );

        int passCount = 0;
        for (TestCase testCase : testCases) {
            int[][] bruteResult = mergeBruteForce(testCase.input());
            int[][] optimalResult = mergeIntervalsOptimal(testCase.input());
            int[][] markingResult = mergeCoordinateMarking(testCase.input());

            boolean bruteOk = deepEqualsUnordered(bruteResult, testCase.expected());
            boolean optimalOk = deepEqualsUnordered(optimalResult, testCase.expected());
            boolean markingOk = deepEqualsUnordered(markingResult, testCase.expected());

            boolean allOk = bruteOk && optimalOk && markingOk;
            passCount += allOk ? 1 : 0;

            System.out.printf(
                "[%s] %s%n  expected=%s%n  bruteForce=%s (%s)%n  optimal=%s (%s)%n  coordinateMarking=%s (%s)%n%n",
                allOk ? "PASS" : "FAIL",
                testCase.description(),
                render(testCase.expected()),
                render(bruteResult), bruteOk ? "ok" : "MISMATCH",
                render(optimalResult), optimalOk ? "ok" : "MISMATCH",
                render(markingResult), markingOk ? "ok" : "MISMATCH"
            );
        }

        System.out.printf("Summary: %d/%d test cases passed across all three approaches.%n",
            passCount, testCases.size());

        // Randomized fuzz test cross-validating the optimal solution against brute
        // force, mirroring the standard validation workflow used throughout this
        // problem set (Python fuzzing wasn't needed here since this problem is
        // small enough to fuzz directly in Java, but the discipline is the same).
        runFuzzTest(2000);
    }

    /** Simple record representing a single named test case with expected output. */
    private record TestCase(String description, int[][] input, int[][] expected) {
    }

    /**
     * Compares two interval arrays for equality, treating them as sets of intervals
     * (order-independent) since some approaches may not naturally sort their output
     * even though mergeIntervalsOptimal always does.
     */
    private static boolean deepEqualsUnordered(int[][] actual, int[][] expected) {
        if (actual.length != expected.length) return false;
        int[][] sortedActual = actual.clone();
        int[][] sortedExpected = expected.clone();
        Arrays.sort(sortedActual, Comparator.comparingInt(interval -> interval[0]));
        Arrays.sort(sortedExpected, Comparator.comparingInt(interval -> interval[0]));
        for (int index = 0; index < sortedActual.length; index++) {
            if (!Arrays.equals(sortedActual[index], sortedExpected[index])) return false;
        }
        return true;
    }

    private static String render(int[][] intervals) {
        StringBuilder builder = new StringBuilder("[");
        for (int index = 0; index < intervals.length; index++) {
            builder.append(Arrays.toString(intervals[index]));
            if (index != intervals.length - 1) builder.append(", ");
        }
        return builder.append("]").toString();
    }

    /**
     * Randomized fuzz test: generates random interval sets and verifies that the
     * optimal solution agrees with the brute-force reference implementation.
     */
    private static void runFuzzTest(int trialCount) {
        Random random = new Random(42); // fixed seed for reproducibility
        int mismatchCount = 0;

        for (int trial = 0; trial < trialCount; trial++) {
            int intervalCount = 1 + random.nextInt(12);
            int[][] randomIntervals = new int[intervalCount][2];
            for (int index = 0; index < intervalCount; index++) {
                int start = random.nextInt(21);
                int end = start + random.nextInt(21 - start);
                randomIntervals[index] = new int[]{start, end};
            }

            int[][] bruteResult = mergeBruteForce(randomIntervals);
            int[][] optimalResult = mergeIntervalsOptimal(randomIntervals);

            if (!deepEqualsUnordered(bruteResult, optimalResult)) {
                mismatchCount++;
                System.out.println("FUZZ MISMATCH on input " + render(randomIntervals)
                    + " -> brute=" + render(bruteResult) + " optimal=" + render(optimalResult));
            }
        }

        System.out.printf("Fuzz test: %d/%d trials matched brute force reference.%n",
            trialCount - mismatchCount, trialCount);
    }
}






















































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/*
 * LeetCode 56: Merge Intervals
 *
 * Given intervals, merge all overlapping intervals and return the resulting
 * non-overlapping intervals.
 *
 * Example:
 * Input:  [[1,3],[2,6],[8,10],[15,18]]
 * Output: [[1,6],[8,10],[15,18]]
 *
 * Important:
 * Intervals are closed intervals [start, end].
 * [1,4] and [4,6] overlap at coordinate 4, so merge them.
 * [1,4] and [5,6] do not overlap, so keep them separate.
 *
 * We use a record to represent an interval instead of repeatedly accessing
 * int[] elements through indexes.
 */
public class MergeIntervals {

    private record Interval(int start, int end) {}

    // Converts the input int[][] into records and sorts by start, then end.
    // Comparator.comparingInt(Interval::start) avoids index-based comparators.
    private static List<Interval> getSortedIntervals(int[][] intervals) {
        List<Interval> sorted = new ArrayList<>(intervals.length);

        for (int[] interval : intervals) {
            sorted.add(new Interval(interval[0], interval[1]));
        }

        sorted.sort(
            Comparator.comparingInt(Interval::start)
                      .thenComparingInt(Interval::end)
        );

        return sorted;
    }

    // Converts a list of interval records back into LeetCode's required int[][].
    private static int[][] toArray(List<Interval> intervals) {
        int[][] result = new int[intervals.size()][2];

        for (int i = 0; i < intervals.size(); i++) {
            Interval interval = intervals.get(i);
            result[i][0] = interval.start();
            result[i][1] = interval.end();
        }

        return result;
    }

    // ================================================================
    // APPROACH 1: COORDINATE MARKING
    // ================================================================
    /*
     * Intuition:
     * Instead of comparing intervals with each other, represent the coordinate
     * range using a boolean array.
     *
     * covered[i] = true means that the corresponding coordinate is covered
     * by at least one input interval.
     *
     * After marking all intervals, consecutive covered coordinates form
     * a merged interval.
     *
     * IMPORTANT CORRECTION TO THE BASIC COORDINATE-MARKING APPROACH:
     *
     * Simply marking every integer coordinate from start to end is incorrect
     * for the standard interval problem.
     *
     * For example:
     * [[1,2],[3,4]]
     *
     * Marking integer coordinates produces:
     * 1 2 3 4
     *
     * All positions are marked consecutively, so a basic scan incorrectly
     * returns [1,4]. But [1,2] and [3,4] do not overlap.
     *
     * Solution:
     * Scale every coordinate by 2.
     *
     * Original coordinate 1 becomes index 2.
     * Original coordinate 1.5 becomes index 3.
     * Original coordinate 2 becomes index 4.
     *
     * Now:
     * [1,2] marks indexes 2,3,4.
     * [3,4] marks indexes 6,7,8.
     *
     * Index 5 is unmarked, correctly separating the intervals.
     *
     * Scaling by 2 is sufficient because this problem has integer endpoints.
     * It gives us a midpoint between any two distinct integer coordinates.
     *
     * Example:
     * Input: [[1,3],[2,6],[8,10],[15,18]]
     *
     * [1,3] marks indexes 2 through 6.
     * [2,6] marks indexes 4 through 12.
     * Their marked ranges overlap, producing one continuous run: 2 through 12.
     * Converting back gives [1,6].
     *
     * [8,10] and [15,18] form two separate runs.
     *
     * Time Complexity:
     * Let M be the maximum endpoint and n be the number of intervals.
     *
     * 1. Finding maxEnd takes O(n).
     * 2. Marking coordinates takes:
     *    O(sum of (2 * (end - start) + 1)) across all intervals.
     * 3. Scanning the boolean array takes O(M).
     *
     * Overall: O(n + M + sum of interval lengths).
     *
     * Space Complexity: O(M).
     * The boolean array requires approximately 2 * M positions.
     *
     * When to use:
     * Only when coordinates are non-negative, integer-valued and within
     * a small bounded range. This is suitable for dense, limited coordinate
     * spaces, but not for large or arbitrary coordinate values.
     */
    public static int[][] mergeCoordinateMarking(int[][] intervals) {
        if (intervals.length == 0) {
            return new int[0][];
        }

        // LeetCode 56 guarantees non-negative, bounded integer endpoints.
        int maxEnd = 0;

        for (int[] interval : intervals) {
            maxEnd = Math.max(maxEnd, interval[1]);
        }

        // Scaling by 2 allows us to distinguish adjacent but non-overlapping
        // integer intervals. Index 2 * coordinate represents that coordinate.
        boolean[] covered = new boolean[2 * maxEnd + 1];

        // Mark every scaled coordinate covered by each interval.
        // Arrays.fill marks the range [from, to), so use to + 1.
        for (int[] interval : intervals) {
            int from = 2 * interval[0];
            int to = 2 * interval[1];

            Arrays.fill(covered, from, to + 1, true);
        }

        List<Interval> merged = new ArrayList<>();
        int pointer = 0;

        // Every continuous run of true values represents one merged interval.
        while (pointer < covered.length) {

            if (!covered[pointer]) {
                pointer++;
                continue;
            }

            int runStart = pointer;

            // Move until the current continuous covered region ends.
            while (pointer < covered.length && covered[pointer]) {
                pointer++;
            }

            int runEnd = pointer - 1;

            // Convert scaled indexes back to original coordinates.
            // Both boundaries are even because interval endpoints are integers.
            merged.add(new Interval(runStart / 2, runEnd / 2));
        }

        return toArray(merged);
    }

    // ================================================================
    // APPROACH 2: SORTING + GREEDY MERGING (OPTIMAL)
    // ================================================================
    /*
     * Intuition:
     * Sorting makes the merging process straightforward.
     *
     * Sort intervals by their starting coordinate.
     *
     * Once sorted, we only need to compare the next interval with the
     * interval currently being merged.
     *
     * Why does sorting help?
     *
     * Consider:
     * [[8,10],[1,3],[15,18],[2,6]]
     *
     * After sorting:
     * [[1,3],[2,6],[8,10],[15,18]]
     *
     * We now know that no future interval can start before the current one.
     * Therefore, we only need to compare the next interval's start with
     * the current merged interval's end.
     *
     * Merging conditions:
     *
     * 1. next.start() <= current.end()
     *    The intervals overlap, including sharing an endpoint.
     *    Merge them by extending the current end:
     *    current.end = max(current.end, next.end)
     *
     * 2. next.start() > current.end()
     *    There is a gap between the intervals.
     *    Add the current interval to the result and start a new one.
     *
     * Example dry run:
     *
     * Sorted input: [[1,3],[2,6],[8,10],[15,18]]
     *
     * Initially:
     * current = [1,3]
     *
     * Compare [2,6]:
     * 2 <= 3, so they overlap.
     * current = [1,max(3,6)] = [1,6]
     *
     * Compare [8,10]:
     * 8 > 6, so there is no overlap.
     * Add [1,6] to the result.
     * current = [8,10]
     *
     * Compare [15,18]:
     * 15 > 10, so there is no overlap.
     * Add [8,10] to the result.
     * current = [15,18]
     *
     * Finally, add the remaining current interval.
     *
     * Result: [[1,6],[8,10],[15,18]]
     *
     * IMPORTANT: Use Math.max() when extending the end.
     *
     * Consider:
     * [[1,10],[2,3]]
     *
     * The second interval is completely contained in the first.
     * Overwriting current.end with next.end would incorrectly produce [1,3].
     * Math.max(10,3) correctly preserves [1,10].
     *
     * Time Complexity:
     * 1. Converting input to records takes O(n).
     * 2. Sorting takes O(n log n).
     * 3. Merging takes O(n), because every interval is visited once.
     * 4. Converting the result to int[][] takes O(n).
     *
     * Overall: O(n log n).
     *
     * Space Complexity: O(n).
     * We create a list of records, a result list and the output array.
     * The original input is not modified.
     *
     * This is the best general-purpose approach for LeetCode 56.
     */
    public static int[][] mergeOptimal(int[][] intervals) {
        if (intervals.length == 0) {
            return new int[0][];
        }

        // Create independent records and sort them by start coordinate.
        // The caller's original int[][] is not modified.
        List<Interval> sorted = getSortedIntervals(intervals);

        List<Interval> merged = new ArrayList<>();

        // Start with the first interval as the current merged interval.
        Interval current = sorted.get(0);

        for (int i = 1; i < sorted.size(); i++) {
            Interval next = sorted.get(i);

            if (next.start() <= current.end()) {
                // Overlap detected.
                // Extend the current interval only when the next one ends later.
                current = new Interval(
                    current.start(),
                    Math.max(current.end(), next.end())
                );
            } else {
                // No overlap.
                // Finalize the current interval and begin a new one.
                merged.add(current);
                current = next;
            }
        }

        // The final current interval is not added inside the loop.
        // Always remember to add it after processing all intervals.
        merged.add(current);

        return toArray(merged);
    }

    // ================================================================
    // APPROACH 3: SORTING + STACK
    // ================================================================
    /*
     * Intuition:
     * This approach uses the same sorting idea as the optimal approach.
     * The difference is that we use a stack to maintain merged intervals.
     *
     * Why a stack?
     * Since intervals are sorted by their starting coordinates, a newly
     * processed interval can only overlap with the most recently merged
     * interval. If it does not overlap with the stack's top, it cannot
     * overlap with any earlier interval either.
     *
     * Algorithm:
     *
     * 1. Sort intervals by start coordinate.
     * 2. Iterate over the sorted intervals.
     * 3. If the stack is empty, push the interval.
     * 4. Otherwise, compare the current interval with the stack's top:
     *
     *    a. If stack top's end < current.start:
     *       No overlap. Push the current interval.
     *
     *    b. Otherwise:
     *       They overlap. Pop the previous interval, merge them using
     *       Math.max(), and push the merged interval.
     *
     * We use addLast(), peekLast() and removeLast() so the last element
     * behaves as the top of the stack.
     *
     * Example:
     * Input: [[1,3],[2,6],[8,10],[15,18]]
     *
     * Sorted input:
     * [[1,3],[2,6],[8,10],[15,18]]
     *
     * Process [1,3]:
     * Stack: [[1,3]]
     *
     * Process [2,6]:
     * Stack top = [1,3]
     * 2 <= 3, so they overlap.
     * Pop [1,3], merge into [1,6], push it.
     * Stack: [[1,6]]
     *
     * Process [8,10]:
     * Stack top = [1,6]
     * 8 > 6, so there is no overlap.
     * Push [8,10].
     * Stack: [[1,6],[8,10]]
     *
     * Process [15,18]:
     * Stack top = [8,10]
     * 15 > 10, so there is no overlap.
     * Push [15,18].
     * Stack: [[1,6],[8,10],[15,18]]
     *
     * The stack now contains the merged intervals in sorted order.
     *
     * Time Complexity:
     * 1. Converting and sorting intervals takes O(n log n).
     * 2. Each interval is pushed once.
     * 3. Each overlapping interval causes at most one pop.
     * 4. Converting the stack into the output takes O(n).
     *
     * Overall: O(n log n).
     *
     * Space Complexity: O(n).
     * The sorted records and stack can each contain O(n) intervals.
     * The output array also requires O(n) space.
     *
     * When to use:
     * Useful when the problem naturally requires stack operations or when
     * you want to maintain the merged results using an explicit stack.
     *
     * For this particular problem, it does not improve the time or space
     * complexity over the greedy approach.
     */
    public static int[][] mergeUsingStack(int[][] intervals) {
        if (intervals.length == 0) {
            return new int[0][];
        }

        // Sorting is essential. Without it, comparing only against the
        // stack's top would not be sufficient to merge all intervals.
        List<Interval> sorted = getSortedIntervals(intervals);

        Deque<Interval> stack = new ArrayDeque<>();

        for (Interval current : sorted) {

            if (stack.isEmpty()) {
                // The first interval has nothing to merge with.
                stack.addLast(current);
                continue;
            }

            Interval previous = stack.peekLast();

            if (previous.end() < current.start()) {
                // The current interval starts after the previous one ends.
                // They are disjoint, so preserve both intervals.
                stack.addLast(current);
            } else {
                // The intervals overlap, including when they share an endpoint.
                // Remove the previous interval and replace it with their union.
                stack.removeLast();

                Interval merged = new Interval(
                    previous.start(),
                    Math.max(previous.end(), current.end())
                );

                stack.addLast(merged);
            }
        }

        // addLast() preserves sorted order from first to last.
        return toArray(new ArrayList<>(stack));
    }

    // ================================================================
    // WHICH APPROACH SHOULD YOU USE?
    // ================================================================
    /*
     * | Approach                  | Time Complexity | Space Complexity |
     * |---------------------------|-----------------|------------------|
     * | Coordinate Marking        | Coordinate-based| O(M)             |
     * | Sorting + Greedy Merging  | O(n log n)      | O(n)             |
     * | Sorting + Stack           | O(n log n)      | O(n)             |
     *
     * M = maximum coordinate range.
     * n = number of input intervals.
     *
     * 1. COORDINATE MARKING:
     *    Use only when coordinates are small, non-negative integers and
     *    the coordinate range is sufficiently dense.
     *    Avoid it when coordinates are huge or arbitrary.
     *
     * 2. SORTING + GREEDY MERGING:
     *    BEST CHOICE for the standard Merge Intervals problem.
     *    Sorting gives a predictable order, and a single current interval
     *    is enough to merge everything in one pass.
     *    It is simpler and has less overhead than using a stack.
     *
     * 3. SORTING + STACK:
     *    Correct, but does not provide an asymptotic advantage here.
     *    Prefer it when a stack is naturally useful for additional
     *    processing or when extending the problem with stack-based logic.
     *
     * INTERVIEW RECOMMENDATION:
     *    Lead with Sorting + Greedy Merging.
     *
     *    The key observation to explain:
     *    "After sorting by start coordinate, I only need to compare each
     *    interval with the end of the current merged interval. If they
     *    overlap, extend the end; otherwise, finalize the current interval
     *    and start a new one."
     *
     *    This gives O(n log n) time, dominated by sorting, followed by
     *    a single O(n) merging pass.
     */
}


