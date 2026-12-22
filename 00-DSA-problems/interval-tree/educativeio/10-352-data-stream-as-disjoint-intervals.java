import java.util.*;

/*
================================================================================
 GOOGLE ONSITE MOCK INTERVIEW TRANSCRIPT
 Problem: LeetCode 352 — "Data Stream as Disjoint Intervals" (Summary Ranges)
 Track: Coding / Data Structures & Algorithms
 Target level: Senior SWE
================================================================================
*/

/*
================================================================================
 SECTION 1: RESTATE THE PROBLEM
================================================================================
 In my own words:

 I'm asked to design a class that ingests a STREAM of non-negative integers,
 one value at a time via addNum(value), and at any point can answer
 getIntervals(): "what is the current set of numbers I've seen so far,
 expressed as the minimal list of disjoint closed intervals [start_i, end_i],
 sorted by start_i?"

 Key properties:
   - The underlying "set" of numbers seen is a SET, not a multiset — duplicate
     addNum(value) calls must not change the summary (idempotent insert).
   - Two numbers x and x+1 both present means they belong to the SAME interval
     (numbers are "connected" if consecutive integers).
   - Every returned interval is disjoint from every other (no overlap, and by
     construction no adjacency either — if intervals were adjacent they'd have
     already been merged into one).
   - Output must be sorted ascending by start_i.

 Inputs / Outputs:
   - Constructor: no input, initializes empty stream.
   - addNum(int value): 0 <= value <= 10^4. Returns nothing (void).
   - getIntervals(): returns List<int[]> (or int[][]) of [start_i, end_i] pairs.

 Scale:
   - Up to 3 * 10^4 total calls to addNum + getIntervals combined.
   - Up to 100 of those calls are getIntervals() specifically (so addNum
     dominates the call volume — this matters for choosing where to spend
     complexity budget).

 Implicit assumption I'm confirming: this is an ONLINE / incremental problem
 (values trickle in over time interleaved with queries), NOT a batch problem
 where I get the whole array up front and just print merged intervals once
 (that would be trivial: sort once, merge once, done). The "stream" framing
 is the whole point — it forces me to think about incremental maintenance.
================================================================================
*/

/*
================================================================================
 SECTION 2: CLARIFYING QUESTIONS  (ask these before writing code)
================================================================================
 Q1. Is the value domain truly fixed at [0, 10^4], or could that bound change
     in a follow-up (e.g., int range, or unbounded long)?
     ASSUMED ANSWER: Treat [0, 10^4] as a hard constraint for the main
     solution, but be ready to discuss what changes if it's relaxed.

 Q2. Can addNum be called with a value it has already seen? Should duplicates
     be silently ignored?
     ASSUMED ANSWER: Yes, duplicates will occur, and must be silently
     ignored — the summary must stay identical to the "set so far".

 Q3. Does getIntervals() need to return a fresh snapshot each call, or can I
     hand back a live/cached reference that the caller might read after more
     addNum calls mutate it?
     ASSUMED ANSWER: Return a fresh, independent snapshot every call; the
     caller must not see it change out from under them later.

 Q4. What exact output shape is expected — inclusive [start, end] pairs, with
     a single isolated value represented as [v, v]?
     ASSUMED ANSWER: Yes — inclusive ranges, singletons as [v, v].

 Q5. Do I need to support concurrent addNum/getIntervals calls from multiple
     threads, or is this single-threaded?
     ASSUMED ANSWER: Single-threaded for the core solution; concurrency is
     fair game as a follow-up discussion, not a requirement to build now.

 Q6. Is there a hard per-call latency requirement, or is amortized cost across
     the whole call sequence acceptable?
     ASSUMED ANSWER: Amortized/aggregate cost across all ~3*10^4 calls is
     what matters; no single-call real-time SLA.

 Q7. Since intervals are disjoint, can two returned intervals ever share the
     same start_i, requiring a tie-break rule?
     ASSUMED ANSWER: No — disjointness guarantees unique starts, so "sorted
     by start_i" has no ties to break. Good to confirm out loud so I'm not
     over-engineering a comparator.

 Q8. Should I optimize primarily for O(number of intervals) memory/work
     rather than O(number of distinct values), given getIntervals() is called
     far less often (<=100 times) than addNum (<=3*10^4 times)?
     ASSUMED ANSWER: Yes — the interviewer wants to see that asymmetry
     reflected in the chosen data structure.
================================================================================
*/

/*
================================================================================
 SECTION 3: EXAMPLES & EDGE CASES
================================================================================
 Example 1 (NORMAL CASE — classic trace):
   addNum(1) -> [[1,1]]
   addNum(3) -> [[1,1],[3,3]]
   addNum(7) -> [[1,1],[3,3],[7,7]]
   addNum(2) -> [[1,3],[7,7]]                 (2 bridges 1 and 3)
   addNum(6) -> [[1,3],[6,7]]                 (6 attaches to 7 from the left)
   getIntervals() -> [[1,3],[6,7]]

 Example 2 (EDGE CASE — empty stream):
   new SummaryRanges(); getIntervals() -> []   (no addNum calls yet at all)

 Example 3 (BOUNDARY / TIE CASE — domain extremes + duplicate + exact-gap
 fill, which forces the "merge on both sides" branch that many candidates
 miss):
   addNum(0)     -> [[0,0]]                    (lower bound of domain)
   addNum(0)     -> [[0,0]]                    (duplicate must be a no-op)
   addNum(10000) -> [[0,0],[10000,10000]]      (upper bound of domain)
   addNum(9999)  -> [[0,0],[9999,10000]]       (extends the right interval)
   addNum(1)     -> [[0,1],[9999,10000]]       (extends the left interval)
   Then later, filling the exact single-value gap between two intervals
   forces a two-sided merge, e.g. continuing:
   addNum(2), addNum(3), ..., addNum(9998) eventually addNum(9998) fuses
   [0..9997] and [9999,10000] into one interval [0,10000] the moment the last
   gap value is inserted — this "merge-both-neighbors-and-delete-one-entry"
   case is the trickiest branch to implement correctly.
================================================================================
*/

/*
================================================================================
 SECTION 4-6: ALL POSSIBLE APPROACHES
 (paradigms genuinely applicable to this problem, naive -> optimal)
================================================================================

 Paradigms deliberately SKIPPED, with justification:
   - Dynamic Programming: N/A. There's no optimization objective with
     overlapping subproblems / optimal substructure here — this is pure
     online set-merge bookkeeping, not a "best value" computation.
   - Greedy (as a standalone paradigm): N/A as a *choice-among-alternatives*
     technique — there is no decision point with competing options to
     greedily pick from; the merge outcome for a given value is fully
     deterministic given the current interval set, not a greedy heuristic.
   - Tree / Graph traversal: N/A. There's no explicit graph to walk (the
     Union-Find approach below uses a *forest* internally, but that's a
     bookkeeping structure, not something we traverse/search over).
   - Heap / Priority Queue: N/A. Nothing here resembles "give me the
     current min/max/kth" — order is fully maintained structurally instead.
   - Divide & Conquer: N/A. The stream arrives incrementally; there's no
     static array to recursively split, and D&C doesn't help maintain
     state across incremental updates.
   - Monotonic Stack / Deque: N/A. No sliding-window or "next greater
     element"-style monotonic property to exploit.
   - Trie / Segment Tree: Technically possible (a segment tree over the
     bounded domain [0, 10^4] could track "is this value present" plus
     support range queries), but it adds real implementation complexity
     for *no* asymptotic win over the TreeMap/Union-Find approaches below
     given this problem's exact requirements. Worth mentioning as a natural
     extension point if the interviewer asks for range-sum-style queries
     (see Follow-Up Questions).
================================================================================
*/

class SummaryRangesInterviewPrep {

    /* ----------------------------------------------------------------------
     * APPROACH 1: Brute Force — Unsorted Set + Sort-on-Query
     * ----------------------------------------------------------------------
     * Core idea: Just remember every distinct value we've ever seen in a
     * HashSet (dedup is free). On every getIntervals() call, dump the set
     * into a list, sort it from scratch, then do a single linear pass to
     * glue together consecutive runs into intervals.
     *
     * Data structure / paradigm: Hashing (HashSet) + sorting.
     *
     * Time complexity:
     *   addNum:        O(1) average (HashSet insert).
     *   getIntervals:  O(n log n) EVERY call, where n = distinct values seen
     *                  so far — we re-sort from scratch each time, throwing
     *                  away all work from previous queries.
     * Space complexity: O(n) to store all distinct values.
     *
     * Pros:
     *   - Trivial to write correctly under interview pressure.
     *   - Great as a correctness ORACLE to stress-test smarter approaches
     *     against (see stress test in main()).
     * Cons:
     *   - Wasteful: recomputes the entire sort/merge on every query even if
     *     nothing changed between two getIntervals() calls.
     *   - Doesn't exploit "getIntervals() is called far less than addNum()".
     * When to use: as a warm-up answer to show you can solve it at all, or
     * as a verification oracle — never as your final answer in a Google
     * interview once you've identified the value/interval-count asymmetry.
     * ------------------------------------------------------------------- */
    static class BruteForceOracle {
        private final Set<Integer> seenValues = new HashSet<>();

        void addNum(int value) {
            seenValues.add(value); // Set semantics handle de-duplication for free.
        }

        List<int[]> getIntervals() {
            List<Integer> sortedValues = new ArrayList<>(seenValues);
            Collections.sort(sortedValues); // O(n log n) — recomputed every call, by design ("brute").

            List<int[]> mergedIntervals = new ArrayList<>();
            int index = 0;
            while (index < sortedValues.size()) {
                int intervalStart = sortedValues.get(index);
                int intervalEnd = intervalStart;
                // Extend the run while the next value is exactly one greater.
                while (index + 1 < sortedValues.size()
                        && sortedValues.get(index + 1) == intervalEnd + 1) {
                    intervalEnd = sortedValues.get(++index);
                }
                mergedIntervals.add(new int[]{intervalStart, intervalEnd});
                index++;
            }
            return mergedIntervals;
        }
    }

    /* ----------------------------------------------------------------------
     * APPROACH 2: Sorted Array + Binary Search Insertion
     * ----------------------------------------------------------------------
     * Core idea: Keep a single ArrayList<Integer> that is ALWAYS sorted and
     * duplicate-free. On addNum, binary search for the insertion point and
     * insert there. On getIntervals, the array is already sorted, so a
     * single linear scan builds the merged intervals — no re-sorting needed.
     *
     * Data structure / paradigm: Binary search + sorted array maintenance.
     * This is the approach that most directly demonstrates the "binary
     * search" dimension of the problem.
     *
     * Time complexity:
     *   addNum:       O(log n) to locate the slot (Collections.binarySearch),
     *                 but O(n) worst case to physically shift elements to
     *                 make room for the insert (ArrayList.add(index, val)).
     *                 So addNum is O(n) overall, dominated by the shift.
     *   getIntervals: O(n) single linear pass (array already sorted).
     * Space complexity: O(n) for the array of distinct values.
     *
     * Pros:
     *   - Conceptually simple: "sorted array, binary search where to put
     *     the new element."
     *   - getIntervals() never needs to re-sort, unlike Approach 1.
     *   - Good cache locality (contiguous array) versus tree-based structures.
     * Cons:
     *   - The insertion shift is O(n) worst case, so with up to 3*10^4
     *     addNum calls this can degrade toward O(n^2) total in the worst
     *     case (e.g., inserting in reverse sorted order every time).
     *   - Still O(n) — proportional to distinct VALUES, not to the (often
     *     much smaller) number of INTERVALS.
     * When to use: fine for small/bounded workloads, or when you want
     * predictable array-based memory layout and don't expect adversarial
     * insertion order. Not the interview-optimal answer here.
     * ------------------------------------------------------------------- */
    static class SortedArrayBinarySearchApproach {
        private final List<Integer> sortedDistinctValues = new ArrayList<>();

        void addNum(int value) {
            int searchResult = Collections.binarySearch(sortedDistinctValues, value);
            if (searchResult >= 0) {
                return; // Value already present -> duplicate -> no-op.
            }
            int insertionPoint = -(searchResult) - 1; // Standard binarySearch "not found" decoding.
            sortedDistinctValues.add(insertionPoint, value); // O(n) worst-case shift.
        }

        List<int[]> getIntervals() {
            List<int[]> mergedIntervals = new ArrayList<>();
            int index = 0;
            while (index < sortedDistinctValues.size()) {
                int intervalStart = sortedDistinctValues.get(index);
                int intervalEnd = intervalStart;
                while (index + 1 < sortedDistinctValues.size()
                        && sortedDistinctValues.get(index + 1) == intervalEnd + 1) {
                    intervalEnd = sortedDistinctValues.get(++index);
                }
                mergedIntervals.add(new int[]{intervalStart, intervalEnd});
                index++;
            }
            return mergedIntervals;
        }
    }

    /* ----------------------------------------------------------------------
     * APPROACH 3: Sorted Set (TreeSet<Integer>)
     * ----------------------------------------------------------------------
     * Core idea: Swap the array for a balanced-BST-backed TreeSet, which
     * gives O(log n) insertion WITHOUT the O(n) shifting cost of an array,
     * while still iterating in sorted order for getIntervals().
     *
     * Data structure / paradigm: Balanced BST (red-black tree) via TreeSet;
     * this is "hashing-based" thinking evolved into "sorted-structure"
     * thinking, and also leans on binary-search-style tree operations
     * internally.
     *
     * Time complexity:
     *   addNum:       O(log n) (TreeSet.add is a red-black tree insert;
     *                 duplicate handling is automatic via Set semantics).
     *   getIntervals: O(n) — must still walk every distinct value to find
     *                 where runs break, even if there are only a handful of
     *                 intervals covering thousands of values.
     * Space complexity: O(n).
     *
     * Pros:
     *   - Fixes Approach 2's O(n) insertion cost -> true O(log n) addNum.
     *   - Still simple to reason about; no shifting logic to get wrong.
     * Cons:
     *   - getIntervals() is still O(n), proportional to distinct VALUES
     *     rather than to the number of INTERVALS — wasteful when the stream
     *     is highly clustered (e.g. 30,000 consecutive integers = 1
     *     interval, yet we still touch all 30,000 entries on every query).
     * When to use: a solid middle-ground answer if you want to show
     * incremental improvement over the brute force before landing on the
     * fully optimal interval-based approach.
     * ------------------------------------------------------------------- */
    static class SortedSetApproach {
        private final TreeSet<Integer> distinctValues = new TreeSet<>();

        void addNum(int value) {
            distinctValues.add(value); // TreeSet dedups automatically, O(log n).
        }

        List<int[]> getIntervals() {
            List<int[]> mergedIntervals = new ArrayList<>();
            Integer runStart = null;
            Integer runPrev = null;
            for (int currentValue : distinctValues) { // in-order traversal = sorted order
                if (runStart == null) {
                    runStart = currentValue;
                    runPrev = currentValue;
                } else if (currentValue == runPrev + 1) {
                    runPrev = currentValue; // extend current run
                } else {
                    mergedIntervals.add(new int[]{runStart, runPrev}); // close current run
                    runStart = currentValue;
                    runPrev = currentValue;
                }
            }
            if (runStart != null) {
                mergedIntervals.add(new int[]{runStart, runPrev}); // flush final run
            }
            return mergedIntervals;
        }
    }

    /* ----------------------------------------------------------------------
     * APPROACH 4 (RECOMMENDED / OPTIMAL): TreeMap of Intervals (start -> end)
     * ----------------------------------------------------------------------
     * Core idea: Stop tracking individual VALUES altogether — directly
     * maintain the INTERVALS themselves in a TreeMap<Integer,Integer>
     * keyed by start_i, mapping to end_i. On addNum(value), use
     * floorEntry/higherEntry (both O(log m), m = number of intervals) to:
     *   (a) detect if `value` is already covered by an existing interval
     *       (duplicate) -> no-op,
     *   (b) detect if `value` is adjacent to the interval on its left
     *       (extends it rightward),
     *   (c) detect if `value` is adjacent to the interval on its right
     *       (extends it leftward),
     *   (d) both (b) and (c) at once -> fuse two intervals into one and
     *       delete the now-redundant right entry,
     *   (e) neither -> insert a brand-new singleton interval [value, value].
     *
     * Data structure / paradigm: Balanced BST (TreeMap / red-black tree)
     * used directly as an INTERVAL container, not a value container. This
     * is the key insight that separates this approach from Approach 3.
     *
     * Time complexity:
     *   addNum:       O(log m), where m = number of CURRENT intervals
     *                 (m <= n, often m << n for clustered streams).
     *   getIntervals: O(m) — just copy the TreeMap's entries; no scanning
     *                 of individual values at all.
     * Space complexity: O(m) — proportional to interval COUNT, not to the
     * number of distinct values ever inserted. This is strictly better
     * than Approaches 1-3 whenever the stream clusters into few intervals.
     *
     * Pros:
     *   - Both operations are near-optimal and scale with the RIGHT
     *     quantity (interval count), matching the problem's actual shape.
     *   - Directly answers Clarifying Question 8 (optimize for interval
     *     count, since getIntervals is rare but addNum is frequent).
     * Cons:
     *   - More intricate merge logic (4 branches) -> more surface area for
     *     off-by-one bugs (see "What Candidates Typically Miss").
     * When to use: this is the production-grade, interview-optimal answer
     * for the general (possibly unbounded-domain) version of this problem.
     * ------------------------------------------------------------------- */
    static class TreeMapIntervalApproach {
        private final TreeMap<Integer, Integer> intervalsByStart = new TreeMap<>();

        void addNum(int value) {
            Map.Entry<Integer, Integer> floorEntry = intervalsByStart.floorEntry(value);
            if (floorEntry != null && floorEntry.getValue() >= value) {
                return; // `value` already falls inside an existing interval -> duplicate.
            }

            boolean mergesWithLeftNeighbor = floorEntry != null && floorEntry.getValue() == value - 1;
            Map.Entry<Integer, Integer> higherEntry = intervalsByStart.higherEntry(value);
            boolean mergesWithRightNeighbor = higherEntry != null && higherEntry.getKey() == value + 1;

            if (mergesWithLeftNeighbor && mergesWithRightNeighbor) {
                // `value` is the single missing link between two intervals -> fuse them.
                intervalsByStart.put(floorEntry.getKey(), higherEntry.getValue());
                intervalsByStart.remove(higherEntry.getKey());
            } else if (mergesWithLeftNeighbor) {
                intervalsByStart.put(floorEntry.getKey(), value); // extend left interval's end rightward.
            } else if (mergesWithRightNeighbor) {
                int extendedEnd = higherEntry.getValue();
                intervalsByStart.remove(higherEntry.getKey()); // old start key is no longer correct.
                intervalsByStart.put(value, extendedEnd);      // re-key under the new, smaller start.
            } else {
                intervalsByStart.put(value, value); // brand-new isolated singleton interval.
            }
        }

        List<int[]> getIntervals() {
            List<int[]> result = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : intervalsByStart.entrySet()) {
                result.add(new int[]{entry.getKey(), entry.getValue()});
            }
            return result; // TreeMap iteration is already sorted by key (start_i).
        }
    }

    /* ----------------------------------------------------------------------
     * APPROACH 5 (BONUS / ADVANCED STRUCTURE): Union-Find over Bounded Domain
     * ----------------------------------------------------------------------
     * Core idea: The problem constraint 0 <= value <= 10^4 gives us a fixed,
     * small, KNOWN domain. That means we can allocate arrays sized to the
     * domain up front and use a Disjoint Set Union (DSU) forest where each
     * interval's canonical root is always its RIGHTMOST member. On
     * addNum(value): mark it visited, then union it with value-1 and/or
     * value+1 if they're already visited, always attaching the smaller
     * (left) root under the larger (right) root so the root stays the
     * interval's rightmost point. A side map tracks each root's interval
     * START, updated on every union.
     *
     * Data structure / paradigm: Union-Find / Disjoint Set Union with path
     * compression, exploiting the problem's bounded-domain constraint —
     * this is the "did you notice the tight bound?" bonus answer.
     *
     * Time complexity:
     *   addNum:       O(alpha(n)) amortized (~O(1) in practice) thanks to
     *                 path compression — the fastest addNum of all five
     *                 approaches, and this matters because addNum is called
     *                 up to 3*10^4 times versus getIntervals' <=100 times.
     *   getIntervals: O(m log m), m = current interval count — we must sort
     *                 the (root -> start) entries by start since DSU roots
     *                 don't come out in any particular order.
     * Space complexity: O(V) for the parent/visited arrays (V = domain size,
     *                 a fixed 10,002 here) plus O(m) for the start map.
     *
     * Pros:
     *   - Fastest possible addNum among all approaches shown.
     *   - Nicely demonstrates constraint-driven design — a strong signal in
     *     a senior interview.
     * Cons:
     *   - ONLY works because the domain is small and known ahead of time;
     *     does not generalize to arbitrary/unbounded integer streams (see
     *     Follow-Up Questions).
     *   - More moving parts (DSU + auxiliary start map) than the TreeMap
     *     approach, and getIntervals needs an explicit sort.
     * When to use: propose this as a "given the constraint, here's an even
     * faster addNum" bonus after presenting Approach 4, especially since
     * this exact problem's call ratio (30,000 addNum : 100 getIntervals)
     * rewards optimizing addNum aggressively.
     * ------------------------------------------------------------------- */
    static class UnionFindBoundedApproach {
        private static final int MAX_VALUE = 10_000;
        private final int[] parent;          // DSU parent pointers, sized with a safety buffer.
        private final boolean[] isVisited;   // has this exact value been added before?
        private final Map<Integer, Integer> intervalStartOfRoot; // root (rightmost val) -> interval start

        UnionFindBoundedApproach() {
            // +2 buffer so checking value+1 at value == MAX_VALUE never goes out of array bounds.
            parent = new int[MAX_VALUE + 2];
            isVisited = new boolean[MAX_VALUE + 2];
            intervalStartOfRoot = new HashMap<>();
            for (int i = 0; i < parent.length; i++) {
                parent[i] = i; // everyone starts as their own root.
            }
        }

        private int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]]; // path halving for near-O(1) amortized find.
                x = parent[x];
            }
            return x;
        }

        // Attaches root(a) underneath root(b); root(b) survives. We always call this so that
        // `b` is the more-rightward element, keeping the surviving root == interval's rightmost value.
        private void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            int mergedStart = Math.min(
                    intervalStartOfRoot.getOrDefault(rootA, a),
                    intervalStartOfRoot.getOrDefault(rootB, b));
            parent[rootA] = rootB;
            intervalStartOfRoot.remove(rootA);
            intervalStartOfRoot.put(rootB, mergedStart);
        }

        void addNum(int value) {
            if (value < 0 || value > MAX_VALUE) {
                throw new IllegalArgumentException("value out of the bounded domain [0, " + MAX_VALUE + "]");
            }
            if (isVisited[value]) {
                return; // duplicate -> no-op.
            }
            isVisited[value] = true;
            intervalStartOfRoot.put(value, value); // starts life as its own singleton interval.

            if (isVisited[value + 1]) {
                union(value, value + 1); // fuse with the interval to the right.
            }
            if (value - 1 >= 0 && isVisited[value - 1]) {
                union(value - 1, value); // fuse with the interval to the left (using the *updated* root of `value`).
            }
        }

        List<int[]> getIntervals() {
            List<int[]> result = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : intervalStartOfRoot.entrySet()) {
                int root = entry.getKey();     // root == rightmost value of the interval, by construction.
                int start = entry.getValue();
                result.add(new int[]{start, root});
            }
            result.sort((left, right) -> Integer.compare(left[0], right[0])); // DSU roots aren't naturally ordered.
            return result;
        }
    }

    /*
    ============================================================================
     SECTION 7: APPROACHES COMPARISON TABLE
    ============================================================================
     Approach                         | Time (addNum / getIntervals)     | Space  | Best For                                  | Limitations
     ----------------------------------|-----------------------------------|--------|--------------------------------------------|------------------------------------------
     1. Brute Force (sort-on-query)    | O(1) avg  / O(n log n) every call | O(n)   | Quick correctness oracle, warm-up answer   | Re-sorts from scratch every getIntervals()
     2. Sorted Array + Binary Search   | O(n) worst / O(n)                 | O(n)   | Small/bounded workloads, cache locality     | O(n) shift on insert can degrade to O(n^2)
     3. Sorted Set (TreeSet)           | O(log n) / O(n)                   | O(n)   | Simple incremental de-dup, no shifting cost | getIntervals scales with values, not intervals
     4. TreeMap of Intervals (OPTIMAL) | O(log m) / O(m)                   | O(m)   | General production answer, any domain size  | Trickiest merge logic (4 branches)
     5. Union-Find (bounded domain)    | O(alpha(n)) ~O(1) / O(m log m)    | O(V+m) | Maximizing addNum throughput under a known,
                                                                                       small, fixed domain                        | Requires a bounded/known domain up front
     (n = distinct values seen so far; m = current number of disjoint intervals, m <= n; V = fixed domain size)
    ============================================================================
    */

    /*
    ============================================================================
     SECTION 8: RECOMMENDED APPROACH FOR THE INTERVIEW
    ============================================================================
     I would present APPROACH 4 (TreeMap of Intervals) as my primary answer:

       - It directly stores what the problem actually asks for (intervals),
         rather than individual values, so both operations scale with the
         quantity that matters (m = interval count) instead of the
         (potentially much larger) count of raw values seen.
       - It's a general solution that does NOT depend on the value domain
         being small/bounded — it would still work correctly if the
         constraint were relaxed to arbitrary 32/64-bit integers, which
         signals robustness to the interviewer.
       - It's implementable cleanly in ~20-25 lines using only
         java.util.TreeMap, which is fast to code correctly under time
         pressure and easy to narrate branch-by-branch while writing it.
       - It strikes the right clarity/optimality balance expected at a
         senior level: not the most naive thing that works, but also not
         over-engineered relative to what the constraints demand.

     After landing on Approach 4, I would proactively mention APPROACH 5
     (Union-Find over the bounded domain) as a "given we know 0 <= value <=
     10^4, here's how I'd push addNum even closer to O(1) if that ratio of
     30,000 addNum calls to only 100 getIntervals calls turned out to matter
     in practice" — this demonstrates awareness of the specific constraints
     given, which is exactly the kind of depth Google interviewers reward,
     without over-committing to it as the primary/default answer since it
     sacrifices generality for that speed.
    ============================================================================
    */

    /*
    ============================================================================
     SECTION 9: DEEP DIVE — PRODUCTION-QUALITY OPTIMAL SOLUTION
    ============================================================================
     This is the fully polished version of Approach 4, written the way I'd
     leave it in the final minutes of the interview: defensive input
     validation, exhaustive comments on every branch, and matching the exact
     class/method names LeetCode expects for this problem.
    ============================================================================
    */
    static class SummaryRanges {

        // Keyed by each interval's start_i, valued by that interval's end_i.
        // Invariant maintained at all times: for any two entries (s1,e1) and
        // (s2,e2) with s1 < s2, we always have e1 + 1 < s2 (strictly disjoint
        // AND non-adjacent — adjacent intervals are always merged immediately).
        private final TreeMap<Integer, Integer> intervalsByStart;

        public SummaryRanges() {
            this.intervalsByStart = new TreeMap<>();
        }

        public void addNum(int value) {
            if (value < 0) {
                // Defensive check: the stated constraint guarantees non-negative
                // input, but a production method shouldn't silently corrupt
                // state if that invariant is ever violated upstream.
                throw new IllegalArgumentException("addNum expects a non-negative value, got: " + value);
            }

            // Step 1: find the interval (if any) whose start is <= value —
            // the only candidate that could already CONTAIN value, or that
            // could be extended from the left to reach value.
            Map.Entry<Integer, Integer> intervalAtOrBeforeValue = intervalsByStart.floorEntry(value);

            // Step 2: if that interval's end already reaches at least `value`,
            // then `value` is already a member of the stream -> idempotent no-op.
            if (intervalAtOrBeforeValue != null && intervalAtOrBeforeValue.getValue() >= value) {
                return;
            }

            // Step 3: determine adjacency to the left neighbor (the interval we
            // just looked up) and to the right neighbor (the very next interval
            // by start, if one exists).
            boolean touchesLeftNeighbor =
                    intervalAtOrBeforeValue != null && intervalAtOrBeforeValue.getValue() == value - 1;

            Map.Entry<Integer, Integer> nextIntervalByStart = intervalsByStart.higherEntry(value);
            boolean touchesRightNeighbor =
                    nextIntervalByStart != null && nextIntervalByStart.getKey() == value + 1;

            // Step 4: apply exactly one of the four possible merge outcomes.
            if (touchesLeftNeighbor && touchesRightNeighbor) {
                // `value` is the last missing integer bridging two previously
                // separate intervals -> fuse them into a single interval and
                // discard the now-redundant right-hand entry.
                int fusedStart = intervalAtOrBeforeValue.getKey();
                int fusedEnd = nextIntervalByStart.getValue();
                intervalsByStart.put(fusedStart, fusedEnd);
                intervalsByStart.remove(nextIntervalByStart.getKey());

            } else if (touchesLeftNeighbor) {
                // Simply stretch the left interval's end forward by one.
                intervalsByStart.put(intervalAtOrBeforeValue.getKey(), value);

            } else if (touchesRightNeighbor) {
                // Stretch the right interval's start backward by one. Because
                // the map is keyed by start, this requires removing the old
                // key and re-inserting under the new (smaller) key.
                int preservedEnd = nextIntervalByStart.getValue();
                intervalsByStart.remove(nextIntervalByStart.getKey());
                intervalsByStart.put(value, preservedEnd);

            } else {
                // `value` doesn't touch anything -> it becomes its own brand
                // new singleton interval [value, value].
                intervalsByStart.put(value, value);
            }
        }

        public List<int[]> getIntervals() {
            // Fresh snapshot every call, per Clarifying Question 3 — callers
            // must never observe a previously returned list mutate later.
            List<int[]> snapshot = new ArrayList<>(intervalsByStart.size());
            for (Map.Entry<Integer, Integer> interval : intervalsByStart.entrySet()) {
                snapshot.add(new int[]{interval.getKey(), interval.getValue()});
            }
            return snapshot; // TreeMap.entrySet() iterates in ascending key order already.
        }
    }

    /*
    ============================================================================
     SECTION 10: DRY RUN / TRACE  (Example 1 from Section 3, using SummaryRanges)
    ============================================================================
     State shown as the TreeMap's contents { start -> end } after each call.

     Initial:                              {}

     addNum(1):
       floorEntry(1) = null -> no left neighbor, no right neighbor.
       Action: insert singleton.           {1: 1}

     addNum(3):
       floorEntry(3) = (1,1); 1 < 3 so not a duplicate.
       touchesLeftNeighbor: 1 == 3-1? No (1 != 2).
       higherEntry(3) = null -> no right neighbor.
       Action: insert singleton.           {1: 1, 3: 3}

     addNum(7):
       floorEntry(7) = (3,3); not a duplicate (3 < 7).
       touchesLeftNeighbor: 3 == 6? No.
       higherEntry(7) = null.
       Action: insert singleton.           {1: 1, 3: 3, 7: 7}

     addNum(2):
       floorEntry(2) = (1,1); 1 < 2, not a duplicate.
       touchesLeftNeighbor: 1 == 2-1=1? YES.
       higherEntry(2) = (3,3); touchesRightNeighbor: 3 == 2+1=3? YES.
       Action: BOTH-SIDES MERGE -> fusedStart=1, fusedEnd=3; remove key 3.
                                            {1: 3, 7: 7}

     addNum(6):
       floorEntry(6) = (1,3); 3 < 6, not a duplicate.
       touchesLeftNeighbor: 3 == 5? No.
       higherEntry(6) = (7,7); touchesRightNeighbor: 7 == 6+1=7? YES.
       Action: RIGHT MERGE -> remove key 7, insert (6,7).
                                            {1: 3, 6: 7}

     getIntervals():
       Walk entries in ascending key order -> [[1,3],[6,7]]   MATCHES Example 1.
    ============================================================================
    */

    /*
    ============================================================================
     SECTION 11: CLOSING SUMMARY
    ============================================================================
     - All five approaches are functionally correct; they differ only in
       where they spend complexity budget, and in whether they exploit the
       problem's specific constraints.
     - Approaches 1-3 all pay a cost proportional to the number of DISTINCT
       VALUES seen (n), which can be far larger than the number of INTERVALS
       (m) once the stream clusters — this is the central inefficiency the
       optimal approach eliminates.
     - Approach 4 (TreeMap of Intervals) is the right general-purpose,
       domain-agnostic answer: O(log m) addNum, O(m) getIntervals, O(m) space.
     - Approach 5 (Union-Find) trades generality for even faster addNum by
       leaning on the problem's stated bounded domain [0, 10^4] — a valid
       trade-off to surface but not to lead with, since it stops working the
       moment that bound is relaxed.
     - Known limitations / assumptions baked into SummaryRanges (Section 9):
         * Assumes single-threaded access (Clarifying Question 5).
         * Assumes value >= 0 is enforced by the caller / stream source, with
           a defensive IllegalArgumentException as a backstop.
         * Assumes "duplicate insert is a silent no-op" is the desired
           semantics (Clarifying Question 2), not an error condition.
    ============================================================================
    */

    /*
    ============================================================================
     SECTION 12: FOLLOW-UP QUESTIONS AN INTERVIEWER MIGHT ASK
    ============================================================================
     1. "What if the value domain were NOT bounded (e.g., arbitrary 32-bit or
        64-bit integers)?" -> Union-Find (Approach 5) stops being viable since
        it needs domain-sized arrays; TreeMap (Approach 4) is unaffected and
        remains the correct general answer.
     2. "Now support removeNum(value) as well." -> Discuss how this changes
        the data structure choice: TreeMap intervals can be SPLIT (an
        interval [3,9] minus value 6 becomes [3,5] and [7,9]), which is more
        delicate than the pure-merge logic shown here.
     3. "Can getIntervals() report just the COUNT of intervals in O(1)
        instead of the full list?" -> Maintain a running intervalCount field,
        incremented/decremented alongside the TreeMap mutations, instead of
        computing size() or iterating.
     4. "What if addNum/getIntervals can be called concurrently from multiple
        threads?" -> Discuss ConcurrentSkipListMap as a lock-free-ish
        drop-in replacement for TreeMap, versus coarse-grained locking, and
        the trade-offs (throughput vs. correctness guarantees on snapshots).
     5. "Support a rangeSum(start, end) query — sum of all numbers added that
        fall within [start, end]." -> This is where a Fenwick tree / segment
        tree over the bounded domain becomes genuinely justified, unlike in
        the base problem.
     6. "What if this needs to scale beyond one machine's memory (billions of
        addNum calls, needs persistence)?" -> Discuss sharding intervals by
        value range across nodes, write-ahead logging for durability, and
        periodic compaction of the interval store.
    ============================================================================
    */

    /*
    ============================================================================
     SECTION 13: WHAT CANDIDATES TYPICALLY MISS
    ============================================================================
     1. Forgetting the duplicate check entirely (or getting it wrong) — e.g.
        checking `floorEntry.getKey() == value` instead of
        `floorEntry.getValue() >= value`. The former only catches duplicates
        that happen to be an interval's START, missing duplicates that are
        interior/end values of a larger interval (like re-adding 2 to [1,3]).
     2. The "merge BOTH sides" branch (Section 3's boundary example) is the
        one most candidates skip or get wrong under time pressure — many
        implementations only check left-OR-right and forget that fusing two
        intervals requires DELETING the now-redundant right-hand entry, not
        just updating the left one (which would silently leave a stale,
        duplicate/overlapping entry in the map).
     3. Off-by-one errors in the adjacency checks: using
        `floorEntry.getValue() == value` (should be `value - 1`) or
        `higherEntry.getKey() == value` (should be `value + 1`) — these are
        easy to typo and both compile fine, but silently produce wrong
        merges (or fail to merge adjacent intervals at all).
     4. In the bounded-domain Union-Find approach specifically: forgetting
        the `value - 1 >= 0` guard before checking `isVisited[value - 1]`,
        causing an ArrayIndexOutOfBoundsException the first time addNum(0)
        is called — a classic boundary bug at the domain's lower edge.
    ============================================================================
    */

    // ------------------------------------------------------------------------
    // DEMONSTRATION + RANDOMIZED STRESS TEST (run with `java -ea` to enable
    // the assertions used throughout, per established verification practice).
    // ------------------------------------------------------------------------

    public static void main(String[] args) {
        System.out.println("=== Example demonstrations ===");
        demonstrateExamples();

        System.out.println();
        System.out.println("=== Dry run trace (Section 10) reproduced programmatically ===");
        runDryRunTrace();

        System.out.println();
        System.out.println("=== Randomized stress test: all 5 approaches vs. brute-force oracle ===");
        runRandomizedStressTest();

        System.out.println();
        System.out.println("All demonstrations and stress tests completed successfully.");
    }

    private static void demonstrateExamples() {
        // Example 1: normal case.
        SummaryRanges example1 = new SummaryRanges();
        for (int value : new int[]{1, 3, 7, 2, 6}) {
            example1.addNum(value);
        }
        System.out.println("Example 1 (normal): " + intervalsToString(example1.getIntervals()));
        assert intervalsToString(example1.getIntervals()).equals("[[1,3],[6,7]]") : "Example 1 mismatch!";

        // Example 2: empty stream edge case.
        SummaryRanges example2 = new SummaryRanges();
        System.out.println("Example 2 (empty stream): " + intervalsToString(example2.getIntervals()));
        assert example2.getIntervals().isEmpty() : "Example 2 should be empty!";

        // Example 3: boundary + duplicate + domain extremes.
        SummaryRanges example3 = new SummaryRanges();
        example3.addNum(0);
        example3.addNum(0);      // duplicate, must be a no-op
        example3.addNum(10000);
        example3.addNum(9999);
        example3.addNum(1);
        System.out.println("Example 3 (boundary/duplicate): " + intervalsToString(example3.getIntervals()));
        assert intervalsToString(example3.getIntervals()).equals("[[0,1],[9999,10000]]") : "Example 3 mismatch!";
    }

    private static void runDryRunTrace() {
        SummaryRanges tracedInstance = new SummaryRanges();
        int[] streamValues = {1, 3, 7, 2, 6};
        for (int value : streamValues) {
            tracedInstance.addNum(value);
            System.out.println("  after addNum(" + value + "): " + intervalsToString(tracedInstance.getIntervals()));
        }
        assert intervalsToString(tracedInstance.getIntervals()).equals("[[1,3],[6,7]]") : "Dry run trace mismatch!";
    }

    private static void runRandomizedStressTest() {
        final int NUM_TRIALS = 2000;
        final int OPERATIONS_PER_TRIAL = 60;
        final int VALUE_DOMAIN_MAX = 10_000; // matches problem constraint, required by Approach 5.
        Random random = new Random(42); // fixed seed for reproducibility.

        for (int trial = 0; trial < NUM_TRIALS; trial++) {
            BruteForceOracle oracle = new BruteForceOracle();
            SortedArrayBinarySearchApproach sortedArrayImpl = new SortedArrayBinarySearchApproach();
            SortedSetApproach sortedSetImpl = new SortedSetApproach();
            TreeMapIntervalApproach treeMapImpl = new TreeMapIntervalApproach();
            UnionFindBoundedApproach unionFindImpl = new UnionFindBoundedApproach();

            StringBuilder operationLog = new StringBuilder(); // for a debuggable assertion message.

            for (int operation = 0; operation < OPERATIONS_PER_TRIAL; operation++) {
                // Bias toward addNum (matches the real call-ratio: addNum >> getIntervals).
                boolean isGetIntervalsCall = random.nextInt(10) == 0;

                if (isGetIntervalsCall) {
                    operationLog.append("get;");
                    String oracleResult = intervalsToString(oracle.getIntervals());
                    assert oracleResult.equals(intervalsToString(sortedArrayImpl.getIntervals()))
                            : "Trial " + trial + " SortedArray mismatch. Ops: " + operationLog;
                    assert oracleResult.equals(intervalsToString(sortedSetImpl.getIntervals()))
                            : "Trial " + trial + " SortedSet mismatch. Ops: " + operationLog;
                    assert oracleResult.equals(intervalsToString(treeMapImpl.getIntervals()))
                            : "Trial " + trial + " TreeMap mismatch. Ops: " + operationLog;
                    assert oracleResult.equals(intervalsToString(unionFindImpl.getIntervals()))
                            : "Trial " + trial + " UnionFind mismatch. Ops: " + operationLog;
                } else {
                    int value = random.nextInt(VALUE_DOMAIN_MAX + 1); // [0, 10000] inclusive.
                    operationLog.append("add(").append(value).append(");");
                    oracle.addNum(value);
                    sortedArrayImpl.addNum(value);
                    sortedSetImpl.addNum(value);
                    treeMapImpl.addNum(value);
                    unionFindImpl.addNum(value);
                }
            }

            // Always verify final state at the end of each trial too.
            String finalOracleResult = intervalsToString(oracle.getIntervals());
            assert finalOracleResult.equals(intervalsToString(sortedArrayImpl.getIntervals()))
                    : "Trial " + trial + " final SortedArray mismatch. Ops: " + operationLog;
            assert finalOracleResult.equals(intervalsToString(sortedSetImpl.getIntervals()))
                    : "Trial " + trial + " final SortedSet mismatch. Ops: " + operationLog;
            assert finalOracleResult.equals(intervalsToString(treeMapImpl.getIntervals()))
                    : "Trial " + trial + " final TreeMap mismatch. Ops: " + operationLog;
            assert finalOracleResult.equals(intervalsToString(unionFindImpl.getIntervals()))
                    : "Trial " + trial + " final UnionFind mismatch. Ops: " + operationLog;
        }

        System.out.println("  " + NUM_TRIALS + " randomized trials x " + OPERATIONS_PER_TRIAL
                + " ops each, cross-validated across all 4 non-oracle approaches vs. the brute-force oracle: PASS");
    }

    // Canonical string form "[[s1,e1],[s2,e2],...]" used to compare interval lists across approaches.
    private static String intervalsToString(List<int[]> intervals) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < intervals.size(); i++) {
            if (i > 0) {
                builder.append(",");
            }
            int[] interval = intervals.get(i);
            builder.append("[").append(interval[0]).append(",").append(interval[1]).append("]");
        }
        builder.append("]");
        return builder.toString();
    }
}

































































/**
 * ============================================================
 *                SUMMARY RANGES (ALL APPROACHES)
 * ============================================================
 *
 * Problem:
 * --------
 * Maintain a stream of numbers and return disjoint intervals.
 *
 * Example:
 * addNum(1) -> [1,1]
 * addNum(3) -> [1,1], [3,3]
 * addNum(2) -> [1,3]   (merge happens)
 *
 * ------------------------------------------------------------
 * 🧠 INTERVIEW THOUGHT PROCESS:
 * ------------------------------------------------------------
 *
 * Every new number can:
 *
 * 1. Start a new interval
 * 2. Extend an existing interval
 * 3. Merge two intervals
 *
 * So we need:
 *   - Find closest LEFT interval
 *   - Find closest RIGHT interval
 *
 * 👉 That leads to:
 *     TreeMap (Sorted Map) with floorKey() and ceilingKey()
 *
 * ------------------------------------------------------------
 * APPROACHES INCLUDED:
 * ------------------------------------------------------------
 *
 * 1. TreeMap (Optimal & Interview Preferred)
 * 2. TreeSet + Rebuild Intervals
 * 3. Boolean Array (Constraint-Based Optimization)
 *
 * ------------------------------------------------------------
 */


/* ============================================================
 *  APPROACH 1: TreeMap (BEST / INTERVIEW STANDARD)
 * ============================================================
 *
 * Idea:
 * -----
 * Store intervals as:
 *   start -> end
 *
 * Why TreeMap?
 * ------------
 * - Sorted order maintained automatically
 * - floorKey(value) -> left interval
 * - ceilingKey(value) -> right interval
 *
 * We handle 4 cases:
 *
 * 1. Already covered
 * 2. Merge both intervals
 * 3. Extend left interval
 * 4. Extend right interval
 * 5. Create new interval
 *
 * ------------------------------------------------------------
 * Time Complexity:
 *   addNum()       -> O(log N)
 *   getIntervals() -> O(N)
 *
 * Space Complexity:
 *   O(N)
 * ------------------------------------------------------------
 */
class SummaryRangesTreeMap {

    private TreeMap<Integer, Integer> map;

    public SummaryRangesTreeMap() {
        map = new TreeMap<>();
    }

    public void addNum(int value) {

        // Find closest intervals
        Integer left = map.floorKey(value);
        Integer right = map.ceilingKey(value);

        // Case 1: Already inside an interval
        if (left != null && map.get(left) >= value) {
            return; // duplicate / already covered
        }

        boolean mergeLeft = (left != null && map.get(left) + 1 == value);
        boolean mergeRight = (right != null && right - 1 == value);

        // Case 2: Merge both sides
        if (mergeLeft && mergeRight) {
            int newStart = left;
            int newEnd = map.get(right);

            map.put(newStart, newEnd);
            map.remove(right);
        }
        // Case 3: Extend left
        else if (mergeLeft) {
            map.put(left, map.get(left) + 1);
        }
        // Case 4: Extend right
        else if (mergeRight) {
            int rightEnd = map.get(right);
            map.remove(right);
            map.put(value, rightEnd);
        }
        // Case 5: New interval
        else {
            map.put(value, value);
        }
    }

    public int[][] getIntervals() {
        int[][] res = new int[map.size()][2];
        int i = 0;

        for (var entry : map.entrySet()) {
            res[i][0] = entry.getKey();
            res[i][1] = entry.getValue();
            i++;
        }

        return res;
    }
}


/* ============================================================
 *  APPROACH 2: TreeSet + BUILD INTERVALS
 * ============================================================
 *
 * Idea:
 * -----
 * Store all numbers in sorted order using TreeSet.
 *
 * When getIntervals() is called:
 *   -> Scan and build intervals
 *
 * ------------------------------------------------------------
 * Why this works:
 * ------------------------------------------------------------
 * TreeSet keeps numbers sorted.
 * So consecutive numbers form intervals.
 *
 * ------------------------------------------------------------
 * Downsides:
 * ------------------------------------------------------------
 * - Rebuild intervals every time → expensive
 * - Not optimal when getIntervals() is frequent
 *
 * ------------------------------------------------------------
 * Time Complexity:
 *   addNum()       -> O(log N)
 *   getIntervals() -> O(N)
 *
 * Space Complexity:
 *   O(N)
 * ------------------------------------------------------------
 */
class SummaryRangesTreeSet {

    private TreeSet<Integer> set;

    public SummaryRangesTreeSet() {
        set = new TreeSet<>();
    }

    public void addNum(int value) {
        set.add(value); // duplicates automatically ignored
    }

    public int[][] getIntervals() {

        List<int[]> res = new ArrayList<>();

        Integer start = null;
        Integer prev = null;

        for (int num : set) {

            // Start new interval
            if (start == null) {
                start = num;
            }
            // Break in continuity -> close previous interval
            else if (num != prev + 1) {
                res.add(new int[]{start, prev});
                start = num;
            }

            prev = num;
        }

        // Add last interval
        if (start != null) {
            res.add(new int[]{start, prev});
        }

        return res.toArray(new int[res.size()][]);
    }
}


/* ============================================================
 *  APPROACH 3: BOOLEAN ARRAY (CONSTRAINT OPTIMIZED)
 * ============================================================
 *
 * Idea:
 * -----
 * Since values are limited (0 <= value <= 10^4),
 * we can use a boolean array.
 *
 * ------------------------------------------------------------
 * How it works:
 * ------------------------------------------------------------
 * - Mark presence using boolean array
 * - Scan array to build intervals
 *
 * ------------------------------------------------------------
 * When to use:
 * ------------------------------------------------------------
 * - When constraints are small
 * - Memory is not a concern
 *
 * ------------------------------------------------------------
 * Downsides:
 * ------------------------------------------------------------
 * - Fixed size memory
 * - Always scans entire array
 *
 * ------------------------------------------------------------
 * Time Complexity:
 *   addNum()       -> O(1)
 *   getIntervals() -> O(MAX_RANGE) ≈ O(10^4)
 *
 * Space Complexity:
 *   O(10^4)
 * ------------------------------------------------------------
 */
class SummaryRangesArray {

    private boolean[] seen;

    public SummaryRangesArray() {
        seen = new boolean[10001]; // max value constraint
    }

    public void addNum(int value) {
        seen[value] = true;
    }

    public int[][] getIntervals() {

        List<int[]> res = new ArrayList<>();
        int i = 0;

        while (i < seen.length) {

            if (!seen[i]) {
                i++;
                continue;
            }

            int start = i;

            // expand interval
            while (i < seen.length && seen[i]) {
                i++;
            }

            res.add(new int[]{start, i - 1});
        }

        return res.toArray(new int[res.size()][]);
    }
}
































































import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.TreeSet;

/*
 * LeetCode 352: Data Stream as Disjoint Intervals
 *
 * Design a data structure that continuously receives integers and maintains
 * a sorted collection of disjoint intervals representing all numbers seen.
 *
 * Operations:
 *
 * SummaryRanges():
 *     Initialize an empty data stream.
 *
 * addNum(value):
 *     Add a number to the stream.
 *
 * getIntervals():
 *     Return all numbers seen so far as sorted, non-overlapping intervals.
 *
 * Example:
 *
 * addNum(1)
 * getIntervals() -> [[1,1]]
 *
 * addNum(3)
 * getIntervals() -> [[1,1],[3,3]]
 *
 * addNum(7)
 * getIntervals() -> [[1,1],[3,3],[7,7]]
 *
 * addNum(2)
 * getIntervals() -> [[1,3],[7,7]]
 *
 * addNum(6)
 * getIntervals() -> [[1,3],[6,7]]
 *
 * Important observations:
 *
 * 1. Duplicate numbers must not create duplicate intervals.
 * 2. Consecutive numbers must be merged.
 * 3. Adding a number can:
 *    - Create a completely new interval.
 *    - Extend an existing interval on the left.
 *    - Extend an existing interval on the right.
 *    - Merge two existing intervals into one.
 *    - Do nothing if the number already exists.
 *
 * Example of merging two intervals:
 *
 * Existing intervals: [[1,3],[5,8]]
 * Add: 4
 *
 * 4 is adjacent to both intervals.
 * Result: [[1,8]]
 *
 * Constraints:
 * 0 <= value <= 10^4
 * At most 3 * 10^4 calls to addNum() and getIntervals().
 * At most 100 calls to getIntervals().
 *
 * We use Java records for immutable interval representations and
 * Comparator.comparingInt() with method references.
 */
class SummaryRanges {

    private static final int MAX_VALUE = 10_000;

    // Immutable representation of an interval (Java 16+).
    private record Interval(int start, int end) {}

    // Sort intervals by start, then by end.
    private static final Comparator<Interval> INTERVAL_ORDER =
        Comparator.comparingInt(Interval::start)
                  .thenComparingInt(Interval::end);

    // Convert a collection of interval records into LeetCode's int[][] format.
    private static int[][] toArray(List<Interval> intervals) {
        int[][] result = new int[intervals.size()][2];

        for (int index = 0; index < intervals.size(); index++) {
            Interval interval = intervals.get(index);
            result[index][0] = interval.start();
            result[index][1] = interval.end();
        }

        return result;
    }

    // ================================================================
    // APPROACH 1: BOOLEAN ARRAY / PRESENCE MARKING
    // ================================================================
    /*
     * Intuition:
     *
     * The problem guarantees:
     * 0 <= value <= 10000.
     *
     * Therefore, we can represent every possible number using a boolean array.
     *
     * present[value] = true means the number has been added.
     *
     * addNum(value):
     *     Simply mark the value as present.
     *
     * getIntervals():
     *     Scan the boolean array and group consecutive true values.
     *
     * Example:
     *
     * addNum(1), addNum(3), addNum(7), addNum(2), addNum(6)
     *
     * Boolean representation:
     *
     * Value:    0 1 2 3 4 5 6 7
     * Present:  0 1 1 1 0 0 1 1
     *
     * Scan:
     * 1,2,3 -> [1,3]
     * 4,5   -> absent
     * 6,7   -> [6,7]
     *
     * Result:
     * [[1,3],[6,7]]
     *
     * Why is this approach efficient?
     *
     * Adding a number does not require finding its position in a collection.
     * We directly access its array index.
     *
     * getIntervals() performs a single scan and groups consecutive values.
     *
     * Time Complexity:
     *
     * addNum(value):
     *     Direct array access.
     *     O(1).
     *
     * getIntervals():
     *     Scan at most MAX_VALUE + 1 positions.
     *     O(U), where U = maximum possible value.
     *
     * Space Complexity:
     *     O(U) for the boolean array.
     *
     * Since U = 10000 is fixed, space is effectively O(1).
     *
     * When to use:
     * - When the value range is small and bounded.
     * - When addNum() is called frequently.
     * - When getIntervals() is called relatively infrequently.
     *
     * Advantage:
     * Extremely fast insertion: O(1).
     *
     * Disadvantage:
     * Every getIntervals() call scans the coordinate range even when
     * very few numbers have been inserted.
     */
    static class BooleanArrayApproach {

        private final boolean[] present = new boolean[MAX_VALUE + 1];

        // Highest value inserted so far. Avoid scanning unused array positions.
        private int maximumValueSeen = -1;

        public void addNum(int value) {
            // Duplicate insertion has no effect.
            present[value] = true;

            maximumValueSeen = Math.max(maximumValueSeen, value);
        }

        public int[][] getIntervals() {
            List<Interval> intervals = new ArrayList<>();

            int currentValue = 0;

            while (currentValue <= maximumValueSeen) {

                // Skip values that have not been inserted.
                if (!present[currentValue]) {
                    currentValue++;
                    continue;
                }

                // Beginning of a consecutive group.
                int intervalStart = currentValue;

                // Consume all consecutive present values.
                while (currentValue <= maximumValueSeen &&
                       present[currentValue]) {
                    currentValue++;
                }

                // currentValue is now the first absent value.
                // Therefore, the previous value was the interval's end.
                int intervalEnd = currentValue - 1;

                intervals.add(new Interval(intervalStart, intervalEnd));
            }

            return toArray(intervals);
        }
    }

    // ================================================================
    // APPROACH 2: TREE SET + SCANNING
    // ================================================================
    /*
     * Intuition:
     *
     * Instead of a boolean array, maintain all inserted numbers in a TreeSet.
     *
     * TreeSet:
     * - Automatically keeps elements sorted.
     * - Automatically removes duplicates.
     * - Supports O(log N) insertion.
     *
     * addNum(value):
     *     Insert the number into the TreeSet.
     *
     * getIntervals():
     *     Iterate through the sorted numbers.
     *     Group consecutive numbers into intervals.
     *
     * Example:
     *
     * Insert:
     * 1, 3, 7, 2, 6
     *
     * TreeSet:
     * [1,2,3,6,7]
     *
     * Iterate:
     *
     * 1 -> Start interval [1,1].
     * 2 -> Consecutive, extend to [1,2].
     * 3 -> Consecutive, extend to [1,3].
     * 6 -> Gap detected, finalize [1,3].
     *      Start [6,6].
     * 7 -> Consecutive, extend to [6,7].
     *
     * Result:
     * [[1,3],[6,7]]
     *
     * Why use TreeSet instead of HashSet?
     *
     * A HashSet provides fast insertion but does not maintain sorted order.
     * We would need to sort all numbers during every getIntervals() call.
     *
     * TreeSet maintains sorted order continuously.
     *
     * Time Complexity:
     *
     * Let N = number of distinct inserted numbers.
     *
     * addNum():
     *     TreeSet insertion takes O(log N).
     *
     * getIntervals():
     *     Traverse all N numbers once.
     *     O(N).
     *
     * Space Complexity:
     *     O(N) for storing distinct numbers.
     *
     * When to use:
     * - When you want a simple collection-based implementation.
     * - When you need sorted unique numbers.
     * - When implementation simplicity matters more than optimized retrieval.
     *
     * Disadvantage:
     * Stores individual numbers instead of intervals.
     * Even if millions of numbers form only a few intervals, all numbers
     * still occupy separate TreeSet entries.
     */
    static class TreeSetApproach {

        private final TreeSet<Integer> numbers = new TreeSet<>();

        public void addNum(int value) {
            // TreeSet automatically ignores duplicate values.
            numbers.add(value);
        }

        public int[][] getIntervals() {
            List<Interval> intervals = new ArrayList<>();

            Integer intervalStart = null;
            Integer previousValue = null;

            // TreeSet provides numbers in ascending order.
            for (int currentValue : numbers) {

                if (intervalStart == null) {
                    // First number starts the first interval.
                    intervalStart = currentValue;
                } else if ((long) currentValue > (long) previousValue + 1) {
                    // A gap exists between the previous and current numbers.
                    // Finalize the previous interval.
                    intervals.add(
                        new Interval(intervalStart, previousValue)
                    );

                    // Start a new interval.
                    intervalStart = currentValue;
                }

                // Update the previous number.
                previousValue = currentValue;
            }

            // Add the final interval.
            if (intervalStart != null) {
                intervals.add(
                    new Interval(intervalStart, previousValue)
                );
            }

            return toArray(intervals);
        }
    }

    // ================================================================
    // APPROACH 3: SORTED ARRAYLIST + BINARY SEARCH
    // ================================================================
    /*
     * Intuition:
     *
     * Maintain a sorted ArrayList of disjoint, non-adjacent intervals.
     *
     * Instead of storing every number, store only the merged intervals.
     *
     * Example:
     *
     * Current intervals:
     * [[1,3],[7,9],[15,18]]
     *
     * addNum(5):
     * [[1,3],[5,5],[7,9],[15,18]]
     *
     * addNum(6):
     * [5,5] and [7,9] become connected through 6.
     *
     * Result:
     * [[1,3],[5,9],[15,18]]
     *
     * addNum(4):
     * [1,3] and [5,9] become connected through 4.
     *
     * Result:
     * [[1,9],[15,18]]
     *
     * Key observation:
     *
     * Because intervals are sorted and disjoint, their end coordinates
     * are also sorted.
     *
     * We can use binary search to find the first interval that might
     * overlap or be adjacent to the inserted value.
     *
     * Find the first interval satisfying:
     *
     * interval.end() + 1 >= value
     *
     * Why end + 1?
     *
     * We want to find an interval that either:
     * 1. Already contains value.
     * 2. Ends immediately before value.
     *
     * Once we find the candidate:
     *
     * Case 1: No candidate exists.
     *     Append [value,value].
     *
     * Case 2: Candidate starts after value + 1.
     *     There is a gap.
     *     Insert [value,value] before the candidate.
     *
     * Case 3: Candidate overlaps or is adjacent.
     *     Merge value with the candidate.
     *     Continue merging subsequent intervals while:
     *
     *     next.start() <= mergedEnd + 1
     *
     *     This may merge multiple intervals.
     *
     * BINARY SEARCH:
     *
     * We search for the first interval whose end + 1 >= value.
     *
     * Maintain an explicit answer variable:
     * candidateIndex = intervals.size()
     *
     * When a valid candidate is found:
     * - Record its index.
     * - Search the left half for an earlier candidate.
     *
     * Return candidateIndex, not left or right.
     *
     * Example:
     *
     * Current intervals:
     * [[1,3],[7,9],[15,18]]
     *
     * addNum(5):
     *
     * First interval:
     * 3 + 1 >= 5? No.
     *
     * Second interval:
     * 9 + 1 >= 5? Yes.
     *
     * Candidate = [7,9].
     *
     * Is 7 <= 5 + 1?
     * No.
     *
     * Insert [5,5] before it.
     *
     * Result:
     * [[1,3],[5,5],[7,9],[15,18]]
     *
     * Now addNum(6):
     *
     * First interval whose end + 1 >= 6 is [5,5].
     *
     * [5,5] is adjacent to 6.
     * Merge into [5,6].
     *
     * Next interval is [7,9].
     * 7 <= 6 + 1, so merge it too.
     *
     * Result:
     * [[1,3],[5,9],[15,18]]
     *
     * Time Complexity:
     *
     * Let K = current number of disjoint intervals.
     *
     * addNum():
     *     Binary search: O(log K).
     *     Merging/removing intervals: O(K) in the worst case.
     *     ArrayList insertion/removal may shift O(K) elements.
     *
     *     Overall: O(K).
     *
     * getIntervals():
     *     Convert all K intervals into int[][].
     *     O(K).
     *
     * Space Complexity:
     *     O(K) for the interval list.
     *
     * When to use:
     * - When you want to maintain merged intervals directly.
     * - When you want to practice Binary Search + Interval Merging.
     * - When K is small and ArrayList operations are acceptable.
     *
     * Disadvantage:
     * Even though binary search finds the position efficiently,
     * ArrayList insertion and deletion may require shifting elements.
     *
     * A TreeMap avoids this linear shifting and gives O(log K) insertion.
     */
    static class SortedListApproach {

        private final List<Interval> intervals = new ArrayList<>();

        // Find the first interval whose end + 1 >= value.
        //
        // The interval ends are sorted in ascending order because
        // intervals are sorted and non-overlapping.
        private int findFirstConnectableInterval(int value) {
            int left = 0;
            int right = intervals.size() - 1;

            // Explicit answer variable.
            // If no suitable interval exists, return intervals.size().
            int candidateIndex = intervals.size();

            while (left <= right) {
                int middle = left + (right - left) / 2;

                Interval candidate = intervals.get(middle);

                if ((long) candidate.end() + 1 >= value) {
                    // Found a possible interval.
                    // Save it and search left for an earlier candidate.
                    candidateIndex = middle;
                    right = middle - 1;
                } else {
                    // This interval and all earlier intervals end too early.
                    left = middle + 1;
                }
            }

            // Return the explicit answer, not left or right.
            return candidateIndex;
        }

        public void addNum(int value) {

            // Locate the first interval that may overlap or touch value.
            int candidateIndex = findFirstConnectableInterval(value);

            if (candidateIndex == intervals.size()) {
                // Every existing interval ends before value - 1.
                // No interval can be merged.
                intervals.add(new Interval(value, value));
                return;
            }

            Interval candidate = intervals.get(candidateIndex);

            if ((long) candidate.start() > (long) value + 1) {
                // The candidate starts at least two positions after value.
                // There is a gap, so insert a separate interval.
                intervals.add(
                    candidateIndex,
                    new Interval(value, value)
                );
                return;
            }

            // If the candidate already contains value, nothing changes.
            if (candidate.start() <= value && candidate.end() >= value) {
                return;
            }

            // The candidate overlaps or is adjacent to the new value.
            int mergedStart = Math.min(candidate.start(), value);
            int mergedEnd = Math.max(candidate.end(), value);

            // Remove the candidate because it will be replaced by the
            // potentially larger merged interval.
            intervals.remove(candidateIndex);

            // Merge every subsequent interval that overlaps or is adjacent.
            // Removing at candidateIndex keeps the next interval at the
            // same index, so we do not need to increment it after removal.
            while (candidateIndex < intervals.size()) {
                Interval next = intervals.get(candidateIndex);

                if ((long) next.start() > (long) mergedEnd + 1) {
                    // A gap exists. No later interval can be merged either.
                    break;
                }

                mergedEnd = Math.max(mergedEnd, next.end());

                // Merge and remove the interval.
                intervals.remove(candidateIndex);
            }

            // Insert the final merged interval at the original position.
            intervals.add(
                candidateIndex,
                new Interval(mergedStart, mergedEnd)
            );
        }

        public int[][] getIntervals() {
            return toArray(intervals);
        }
    }

    // ================================================================
    // APPROACH 4: TREE MAP + INTERVAL MERGING (OPTIMAL)
    // ================================================================
    /*
     * Intuition:
     *
     * This is the most important approach for the follow-up.
     *
     * Maintain a TreeMap:
     *
     * Key   = interval start.
     * Value = Interval(start,end).
     *
     * The TreeMap stores intervals in ascending start order.
     *
     * Example:
     *
     * {
     *     1  -> [1,3],
     *     7  -> [7,9],
     *     15 -> [15,18]
     * }
     *
     * The key allows us to efficiently find:
     *
     * floorEntry(value):
     *     Interval having the largest start <= value.
     *
     * ceilingEntry(value):
     *     Interval having the smallest start >= value.
     *
     * We only need to inspect these two neighboring intervals.
     *
     * WHY ONLY TWO INTERVALS?
     *
     * Because the TreeMap maintains sorted, disjoint and non-adjacent intervals.
     *
     * Any interval before the floor entry ends even earlier.
     * Any interval after the ceiling entry starts even later.
     *
     * Therefore, only the nearest left and right intervals can possibly
     * overlap or be adjacent to the newly inserted value.
     *
     * Four important cases:
     *
     * CASE 1: VALUE ALREADY EXISTS.
     *
     * Existing:
     * [[1,5],[10,15]]
     *
     * addNum(3):
     *
     * floorEntry(3) -> [1,5].
     *
     * Since 3 <= 5, the value is already covered.
     * Do nothing.
     *
     * CASE 2: MERGE WITH LEFT INTERVAL.
     *
     * Existing:
     * [[1,3],[7,9]]
     *
     * addNum(4):
     *
     * left  = [1,3]
     * right = [7,9]
     *
     * left.end + 1 = 4.
     *
     * The new value is adjacent to the left interval.
     *
     * Result:
     * [[1,4],[7,9]]
     *
     * CASE 3: MERGE WITH RIGHT INTERVAL.
     *
     * Existing:
     * [[1,3],[7,9]]
     *
     * addNum(6):
     *
     * right.start = 7.
     *
     * 6 + 1 = 7.
     *
     * The new value is adjacent to the right interval.
     *
     * Result:
     * [[1,3],[6,9]]
     *
     * CASE 4: MERGE BOTH LEFT AND RIGHT INTERVALS.
     *
     * Existing:
     * [[1,3],[5,8]]
     *
     * addNum(4):
     *
     * left.end + 1 = 4.
     * value + 1 = 5 = right.start.
     *
     * The new value bridges both intervals.
     *
     * Merge:
     * [1,3] + 4 + [5,8]
     *
     * Result:
     * [[1,8]]
     *
     * CASE 5: CREATE A NEW INTERVAL.
     *
     * Existing:
     * [[1,3],[7,9]]
     *
     * addNum(5):
     *
     * 3 + 1 != 5.
     * 5 + 1 != 7.
     *
     * It is not adjacent to either interval.
     *
     * Result:
     * [[1,3],[5,5],[7,9]]
     *
     * DETAILED ALGORITHM:
     *
     * 1. Find the interval on the left:
     *    leftEntry = intervals.floorEntry(value).
     *
     * 2. If leftEntry contains value:
     *    left.end >= value.
     *    The value is already present.
     *    Return immediately.
     *
     * 3. Find the interval on the right:
     *    rightEntry = intervals.ceilingEntry(value).
     *
     * 4. Check adjacency:
     *
     *    connectsLeft:
     *        left.end + 1 == value.
     *
     *    connectsRight:
     *        value + 1 == right.start.
     *
     * 5. Handle the four combinations:
     *
     *    Both:
     *        Remove left and right.
     *        Insert their combined interval.
     *
     *    Left only:
     *        Extend the left interval's end to value.
     *
     *    Right only:
     *        Remove the right entry.
     *        Insert a new interval starting at value.
     *
     *    Neither:
     *        Insert [value,value].
     *
     * WHY IS THIS BETTER THAN ARRAYLIST?
     *
     * ArrayList:
     * - Binary search finds the position in O(log K).
     * - Insertion and deletion can shift O(K) elements.
     *
     * TreeMap:
     * - floorEntry() takes O(log K).
     * - ceilingEntry() takes O(log K).
     * - Insertions and removals take O(log K).
     *
     * The number of TreeMap operations for each addNum() is constant.
     *
     * Time Complexity:
     *
     * Let K = current number of disjoint intervals.
     *
     * addNum():
     *     floorEntry: O(log K).
     *     ceilingEntry: O(log K).
     *     At most two removals and one insertion: O(log K).
     *
     *     Overall: O(log K).
     *
     * getIntervals():
     *     Iterate through K disjoint intervals.
     *     O(K).
     *
     * Space Complexity:
     *     O(K) because only disjoint intervals are stored.
     *
     * When to use:
     * - BEST GENERAL-PURPOSE SOLUTION.
     * - When the stream contains many numbers but relatively few intervals.
     * - When addNum() must be efficient.
     * - When the number of merges can be large.
     *
     * IMPORTANT FOLLOW-UP:
     *
     * What if there are lots of merges and the number of disjoint intervals
     * is small compared to the total number of inserted numbers?
     *
     * TreeMap is particularly suitable.
     *
     * Example:
     *
     * Insert 1, 2, 3, 4, ..., 10000.
     *
     * TreeSet stores 10000 individual numbers.
     *
     * TreeMap stores only:
     * {
     *     1 -> [1,10000]
     * }
     *
     * Only one interval is maintained.
     *
     * Therefore:
     * addNum = O(log K), where K is the number of disjoint intervals.
     * getIntervals = O(K).
     *
     * This avoids storing every individual number.
     */
    private final NavigableMap<Integer, Interval> intervalsByStart =
        new TreeMap<>();

    public SummaryRanges() {
        // Initialize an empty ordered interval map.
    }

    public void addNum(int value) {

        // Find the closest interval whose start is <= value.
        Map.Entry<Integer, Interval> leftEntry =
            intervalsByStart.floorEntry(value);

        // Case 1: value is already contained in the left interval.
        // No modification is required.
        if (leftEntry != null &&
            leftEntry.getValue().end() >= value) {
            return;
        }

        // Find the closest interval whose start is >= value.
        Map.Entry<Integer, Interval> rightEntry =
            intervalsByStart.ceilingEntry(value);

        // Determine whether the new number connects to the left interval.
        boolean connectsLeft =
            leftEntry != null &&
            (long) leftEntry.getValue().end() + 1 == value;

        // Determine whether the new number connects to the right interval.
        boolean connectsRight =
            rightEntry != null &&
            (long) value + 1 == rightEntry.getKey();

        if (connectsLeft && connectsRight) {
            // CASE 4: The new value bridges two existing intervals.
            //
            // Example:
            // [1,3], add 4, [5,8]
            //
            // Result:
            // [1,8]
            int mergedStart = leftEntry.getKey();
            int mergedEnd = rightEntry.getValue().end();

            // Remove both old intervals.
            intervalsByStart.remove(leftEntry.getKey());
            intervalsByStart.remove(rightEntry.getKey());

            // Insert the newly merged interval.
            intervalsByStart.put(
                mergedStart,
                new Interval(mergedStart, mergedEnd)
            );

        } else if (connectsLeft) {
            // CASE 2: Extend the left interval.
            //
            // Example:
            // [1,3], add 4
            //
            // Result:
            // [1,4]
            int intervalStart = leftEntry.getKey();

            intervalsByStart.put(
                intervalStart,
                new Interval(intervalStart, value)
            );

        } else if (connectsRight) {
            // CASE 3: Extend the right interval backwards.
            //
            // Example:
            // add 6, [7,9]
            //
            // Result:
            // [6,9]
            int intervalEnd = rightEntry.getValue().end();

            // The old start key changes from rightEntry.getKey() to value.
            intervalsByStart.remove(rightEntry.getKey());

            intervalsByStart.put(
                value,
                new Interval(value, intervalEnd)
            );

        } else {
            // CASE 5: No overlap or adjacency.
            //
            // Create a new independent interval.
            intervalsByStart.put(
                value,
                new Interval(value, value)
            );
        }
    }

    public int[][] getIntervals() {
        // TreeMap values are already sorted by interval start.
        // No additional sorting is required.
        return toArray(new ArrayList<>(intervalsByStart.values()));
    }

    // ================================================================
    // APPROACH 5: UNION FIND / DISJOINT SET UNION
    // ================================================================
    /*
     * Intuition:
     *
     * This approach models consecutive numbers as connected components.
     *
     * Every inserted number represents a node.
     *
     * If value-1 exists:
     *     Union(value,value-1).
     *
     * If value+1 exists:
     *     Union(value,value+1).
     *
     * Every connected component represents one continuous interval.
     *
     * Example:
     *
     * Insert 1:
     * Component: {1}
     *
     * Insert 3:
     * Components: {1}, {3}
     *
     * Insert 2:
     * 2 is adjacent to both 1 and 3.
     *
     * Union(2,1).
     * Union(2,3).
     *
     * Component:
     * {1,2,3}
     *
     * Its interval representation is [1,3].
     *
     * To maintain the boundaries of each component, store:
     *
     * componentMinimum[root]
     * componentMaximum[root]
     *
     * When merging components, update these boundaries.
     *
     * Algorithm:
     *
     * addNum(value):
     * 1. Ignore the value if it already exists.
     * 2. Create a new singleton component.
     * 3. If value-1 exists, union with it.
     * 4. If value+1 exists, union with it.
     *
     * getIntervals():
     * 1. Scan the bounded value range.
     * 2. Find the root of every present value.
     * 3. Output an interval only when the current value equals
     *    componentMinimum[root].
     *
     * Why does this work?
     *
     * We only connect adjacent numbers.
     *
     * Therefore, every connected component contains a continuous sequence
     * of integer values.
     *
     * Its minimum and maximum values define the complete interval.
     *
     * Example:
     *
     * Insert:
     * 1,3,7,2,6
     *
     * Components:
     * {1,2,3}
     * {6,7}
     *
     * Boundaries:
     * [1,3]
     * [6,7]
     *
     * Result:
     * [[1,3],[6,7]]
     *
     * Time Complexity:
     *
     * Let U = maximum possible value.
     *
     * addNum():
     *     At most two Union operations and one initialization.
     *     With path compression and union by size:
     *     O(alpha(U)) amortized.
     *
     * getIntervals():
     *     Scan all U possible values.
     *     Each find operation takes amortized O(alpha(U)).
     *
     *     Overall: O(U * alpha(U)).
     *
     * Space Complexity:
     *     O(U) for parent, size, minimum, maximum and presence information.
     *
     * When to use:
     * - When you want to practice Union Find.
     * - When inserted values connect neighboring components.
     * - When the value domain is bounded.
     *
     * Disadvantage:
     * getIntervals() requires scanning the entire value domain.
     *
     * It is not as efficient as TreeMap when the universe is large
     * but only a few intervals exist.
     *
     * This approach is mainly useful for understanding the Union Find
     * connection to dynamic interval grouping.
     */
    static class UnionFindApproach {

        private final int[] parent = new int[MAX_VALUE + 1];
        private final int[] componentSize = new int[MAX_VALUE + 1];
        private final int[] componentMinimum = new int[MAX_VALUE + 1];
        private final int[] componentMaximum = new int[MAX_VALUE + 1];

        public UnionFindApproach() {
            // -1 means that the number has not been inserted.
            Arrays.fill(parent, -1);
        }

        private int find(int value) {
            // Path compression.
            if (parent[value] != value) {
                parent[value] = find(parent[value]);
            }

            return parent[value];
        }

        private void union(int firstValue, int secondValue) {
            int firstRoot = find(firstValue);
            int secondRoot = find(secondValue);

            if (firstRoot == secondRoot) {
                return;
            }

            // Union by size keeps the tree shallow.
            if (componentSize[firstRoot] < componentSize[secondRoot]) {
                int temporaryRoot = firstRoot;
                firstRoot = secondRoot;
                secondRoot = temporaryRoot;
            }

            parent[secondRoot] = firstRoot;

            componentSize[firstRoot] += componentSize[secondRoot];

            // Update the boundaries of the merged connected component.
            componentMinimum[firstRoot] = Math.min(
                componentMinimum[firstRoot],
                componentMinimum[secondRoot]
            );

            componentMaximum[firstRoot] = Math.max(
                componentMaximum[firstRoot],
                componentMaximum[secondRoot]
            );
        }

        public void addNum(int value) {

            // Ignore duplicate insertions.
            if (parent[value] != -1) {
                return;
            }

            // Create a new singleton component.
            parent[value] = value;
            componentSize[value] = 1;
            componentMinimum[value] = value;
            componentMaximum[value] = value;

            // Connect to the previous number if it exists.
            if (value > 0 && parent[value - 1] != -1) {
                union(value, value - 1);
            }

            // Connect to the next number if it exists.
            if (value < MAX_VALUE && parent[value + 1] != -1) {
                union(value, value + 1);
            }
        }

        public int[][] getIntervals() {
            List<Interval> intervals = new ArrayList<>();

            // Scanning in ascending order automatically produces sorted output.
            for (int value = 0; value <= MAX_VALUE; value++) {

                if (parent[value] == -1) {
                    continue;
                }

                int root = find(value);

                // Each connected component is emitted exactly once,
                // at the position of its minimum value.
                if (componentMinimum[root] == value) {
                    intervals.add(
                        new Interval(
                            componentMinimum[root],
                            componentMaximum[root]
                        )
                    );
                }
            }

            return toArray(intervals);
        }
    }

    // ================================================================
    // APPROACH COMPARISON
    // ================================================================
    /*
     * Let:
     * N = number of distinct inserted numbers.
     * K = number of current disjoint intervals.
     * U = maximum possible value (10000).
     *
     * +----------------------+----------------------+------------------+
     * | Approach             | addNum()             | getIntervals()   |
     * +----------------------+----------------------+------------------+
     * | Boolean Array        | O(1)                 | O(U)             |
     * | TreeSet              | O(log N)             | O(N)             |
     * | Sorted ArrayList     | O(K)                 | O(K)             |
     * | TreeMap              | O(log K)             | O(K)             |
     * | Union Find           | O(alpha(U))          | O(U alpha(U))    |
     * +----------------------+----------------------+------------------+
     *
     * Space Complexity:
     *
     * Boolean Array: O(U)
     * TreeSet:       O(N)
     * Sorted List:   O(K)
     * TreeMap:       O(K)
     * Union Find:    O(U)
     *
     * WHICH APPROACH SHOULD YOU USE?
     *
     * 1. BOOLEAN ARRAY:
     *    Best when the value domain is small and bounded.
     *    addNum() is O(1).
     *    getIntervals() scans the domain.
     *
     * 2. TREESET:
     *    Best when you want a straightforward sorted set of individual values.
     *    Duplicate handling and ordering are automatic.
     *
     * 3. SORTED ARRAYLIST:
     *    Useful for practicing binary search and interval merging.
     *    Binary search finds the candidate efficiently, but insertion
     *    and deletion still require shifting elements.
     *
     * 4. TREEMAP:
     *    BEST GENERAL-PURPOSE APPROACH.
     *    Stores intervals instead of individual numbers.
     *    addNum() takes O(log K).
     *    getIntervals() takes O(K).
     *
     * 5. UNION FIND:
     *    Useful for practicing dynamic connectivity and connected components.
     *    Not the best data structure for retrieving interval summaries.
     *
     * IMPORTANT FOLLOW-UP:
     *
     * What if there are lots of merges and the number of disjoint intervals
     * is small compared to the size of the data stream?
     *
     * USE TREEMAP.
     *
     * Example:
     * Add every number from 1 through 10000.
     *
     * TreeSet:
     * Stores 10000 individual numbers.
     *
     * TreeMap:
     * Stores only one interval:
     * 1 -> [1,10000]
     *
     * The number of stored entries is proportional to K, not N.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * First explain the Boolean Array approach because the constraints
     * have a small bounded value range.
     *
     * Then introduce TreeSet to maintain sorted unique values.
     *
     * Finally derive the TreeMap optimization:
     *
     * "Instead of storing every inserted number, I can directly maintain
     * disjoint intervals. For an inserted number, only the nearest interval
     * on the left and right can possibly be affected."
     *
     * Explain floorEntry() and ceilingEntry().
     *
     * Handle the four cases:
     * 1. Already contained.
     * 2. Merge left.
     * 3. Merge right.
     * 4. Merge both.
     *
     * This is the most important interview solution.
     *
     * KEY PATTERN CONNECTIONS:
     *
     * Data Stream as Disjoint Intervals:
     *     TreeMap + Ordered Intervals.
     *
     * Summary Ranges:
     *     Sorting / HashSet / Consecutive Grouping.
     *
     * Merge Intervals:
     *     Sorting + Greedy Merging.
     *
     * Count Days Without Meetings:
     *     Sorting + Gap Counting.
     *
     * Range Module:
     *     TreeMap / Ordered Intervals.
     *
     * Count Integers in Intervals:
     *     TreeMap / Interval Merging.
     *
     * Union Find:
     *     Dynamic Connected Components.
     *
     * CORE INTERVIEW INSIGHT:
     *
     * When maintaining a dynamic set of numbers as disjoint intervals:
     *
     * 1. Store intervals ordered by their start.
     * 2. Find the closest interval to the left using floorEntry().
     * 3. Find the closest interval to the right using ceilingEntry().
     * 4. Check whether the new number overlaps or is adjacent to either.
     * 5. Merge the affected intervals.
     *
     * This turns an operation over individual numbers into an operation
     * over the much smaller set of disjoint intervals.
     *
     * LEETCODE SUBMISSION:
     * The outer SummaryRanges class above uses the TreeMap implementation.
     */
}



