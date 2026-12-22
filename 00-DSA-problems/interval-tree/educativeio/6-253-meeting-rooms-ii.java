import java.util.*;

/*
 * ================================================================================================
 * GOOGLE-STYLE MOCK INTERVIEW: "MEETING ROOMS II"
 * ================================================================================================
 *
 * This single file walks through the entire interview lifecycle for the problem below, exactly
 * as it should be presented in a real onsite/virtual Google interview: understanding, examples,
 * a full sweep of applicable paradigms, complexity analysis, a production-quality optimal
 * solution, a manual trace, and interviewer follow-ups.
 *
 * Every "section" below is a labeled block comment. Runnable code lives in the class body.
 * ================================================================================================
 */

class MeetingRoomsII {

    /*
     * ============================================================================================
     * SECTION 1 — RESTATE THE PROBLEM
     * ============================================================================================
     *
     * In my own words:
     *   I'm given a list of meetings, each with a start time and an end time. I need to figure out
     *   the minimum number of conference rooms required so that every meeting can be scheduled
     *   without two meetings using the same room at the same time.
     *
     * Key detail that changes the problem subtly:
     *   The end time is EXCLUSIVE. That means a meeting [1, 5) occupies the room during
     *   [1, 5) — NOT including instant 5. So a meeting [5, 10) can start the very moment the
     *   first one ends, using the SAME room. Two meetings [1,5) and [5,10) do NOT conflict.
     *   This affects every comparison I write: I must treat "end == start" as "no overlap"
     *   (i.e., use <=, not <, when freeing a room at a boundary).
     *
     * Inputs:
     *   - intervals: int[][] where intervals[i] = {start_i, end_i}
     *   - 1 <= intervals.length <= 10^3
     *   - 0 <= start_i < end_i <= 10^6
     *   - Implicitly: start_i < end_i is guaranteed (no zero-length or malformed meetings)
     *
     * Output:
     *   - A single integer: the minimum number of rooms needed to host all meetings simultaneously
     *     with no room double-booked at any instant.
     *
     * Assumptions I'll state explicitly (and validate in Section 2):
     *   - Meetings are 1-indexed conceptually but stored 0-indexed in the array.
     *   - The array is NOT guaranteed to be sorted by start time.
     *   - There is no requirement to report WHICH meeting goes in WHICH room — just the count.
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 2 — CLARIFYING QUESTIONS (with assumed answers)
     * ============================================================================================
     *
     * 1. Q: Is the end time strictly exclusive for ALL meetings, or could there be a mix?
     *    A: Exclusive for all meetings, consistently. [1,5) and [5,9) never conflict.
     *
     * 2. Q: Can `intervals` be empty?
     *    A: Constraints say length >= 1, but I'll defensively handle an empty array by
     *       returning 0 rather than throwing.
     *
     * 3. Q: Can two meetings have identical start and end times (exact duplicates)?
     *    A: Yes, duplicates are allowed and should be treated as a genuine conflict
     *       (they need separate rooms since they fully overlap).
     *
     * 4. Q: Are start/end times always non-negative integers, and is there an upper bound I can
     *       exploit (e.g., for a counting/bucket approach)?
     *    A: Yes — 0 <= start < end <= 10^6. That bound is small enough to make a sweep-line /
     *       difference-array approach with an array of size ~10^6 viable in both time and space.
     *
     * 5. Q: Do I need to return which room each meeting is assigned to, or just the count?
     *    A: Just the minimum count of rooms.
     *
     * 6. Q: Is the input array mutable — am I allowed to sort it in place, or must I preserve
     *       the original order for the caller?
     *    A: Assume I should NOT mutate the caller's array; I'll copy indices/times before sorting.
     *
     * 7. Q: Should the solution be thread-safe / handle concurrent calls?
     *    A: No concurrency requirement — this is a single-threaded, single-call computation.
     *
     * 8. Q: What's the expected scale in a follow-up (is n=10^3 the true ceiling, or could this
     *       be pushed to 10^5–10^6 in a follow-up)?
     *    A: For this problem n <= 10^3, so even an O(n^2) approach technically passes, but I'll
     *       still aim for the optimal O(n log n) solution since that's what's expected, and I'll
     *       discuss how it scales in the follow-up section.
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 3 — EXAMPLES & EDGE CASES
     * ============================================================================================
     *
     * Example 1 (Normal case):
     *   intervals = [[0,30], [5,10], [15,20]]
     *   - [0,30) is one long meeting.
     *   - [5,10) and [15,20) both fall inside [0,30) but don't overlap each other.
     *   - At time 5..10, two meetings are active ([0,30) and [5,10)) -> need 2 rooms.
     *   - At time 15..20, two meetings are active ([0,30) and [15,20)) -> still 2 rooms.
     *   Answer: 2
     *
     * Example 2 (Edge case — no overlap at all, touching boundaries):
     *   intervals = [[1,5], [5,10], [10,15]]
     *   - Because end is exclusive, [1,5) ends exactly when [5,10) starts — same room reusable.
     *   - Same logic for [5,10) -> [10,15).
     *   Answer: 1
     *   This is the case most candidates get WRONG if they use strict "<" instead of "<=" when
     *   comparing end-of-one-meeting to start-of-next during the sweep.
     *
     * Example 3 (Boundary / tie-breaking case — everyone overlaps at one instant, plus duplicates):
     *   intervals = [[0,10], [0,10], [5,15], [5,7]]
     *   - At time 5..7, ALL FOUR meetings are simultaneously active.
     *   - Duplicates [0,10] and [0,10] each need their own room.
     *   Answer: 4
     *   This tests: (a) duplicate intervals count as independent conflicts, and
     *   (b) correct handling when multiple starts and ends collide at the same timestamp
     *   (tie-breaking rule: process ALL end events at a timestamp before start events at that
     *   same timestamp, consistent with the exclusive-end semantics).
     *
     * Additional edge cases I'll test in code (see main()):
     *   - Single meeting: [[5,10]]                     -> 1
     *   - All identical meetings: [[2,4],[2,4],[2,4]]   -> 3
     *   - All disjoint meetings: [[1,2],[3,4],[5,6]]    -> 1
     *   - Empty array: []                               -> 0
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 4 & 5 — ALL POSSIBLE APPROACHES (paradigm sweep)
     * ============================================================================================
     *
     * Paradigms considered and whether they apply:
     *
     *   Brute force / naive           -> APPLICABLE (Approach 1)
     *   Sorting-based                 -> APPLICABLE (Approach 2 — chronological ordering)
     *   Hashing / counting            -> APPLICABLE (Approach 4 — difference array over time domain)
     *   Two pointer / sliding window  -> APPLICABLE (Approach 2 IS a two-pointer sweep on sorted
     *                                     start/end arrays)
     *   Heap / priority queue         -> APPLICABLE (Approach 3 — classic textbook solution)
     *   Binary search                 -> Not a standalone paradigm here; at best it's a minor
     *                                     helper (e.g., binary-searching a sorted end-time list
     *                                     inside a room-count structure), but it doesn't change
     *                                     the asymptotic complexity or lead anywhere better than
     *                                     Approaches 2/3. Skipped as its own approach.
     *   Divide and conquer            -> NOT NATURALLY APPLICABLE. There's no clean way to merge
     *                                     "max overlap counts" from two halves of an unsorted
     *                                     interval list in less than the cost of just sorting the
     *                                     whole thing, so D&C buys nothing over sorting.
     *   Dynamic programming           -> NOT APPLICABLE. There's no optimal-substructure /
     *                                     overlapping-subproblems relationship here — the answer
     *                                     is a global maximum of concurrently active intervals,
     *                                     which is a counting/sweep problem, not a DP one.
     *   Tree / graph traversal        -> NOT NATURALLY APPLICABLE. Meetings aren't naturally
     *                                     nodes/edges of a graph we need to traverse; modeling it
     *                                     as an interval graph and finding max clique would be
     *                                     massive overkill for what a sweep line solves in
     *                                     O(n log n).
     *   Monotonic stack / deque       -> NOT APPLICABLE. Monotonic stacks solve "next greater/
     *                                     smaller element" style problems; there's no monotonic
     *                                     ordering property to exploit for counting concurrent
     *                                     intervals.
     *   Trie / segment tree / BIT     -> POSSIBLE BUT OVERKILL. A segment tree with range-add /
     *                                     range-max could track "concurrent meetings" over the
     *                                     time domain, matching the difference-array idea but
     *                                     with O(n log(maxTime)) instead of O(maxTime) — useful
     *                                     only if the time domain were far larger (e.g., 10^18)
     *                                     and had to be coordinate-compressed. Given max = 10^6,
     *                                     the plain difference array (Approach 4) already does
     *                                     this in O(maxTime) with a simpler implementation, so a
     *                                     segment tree adds complexity without benefit here.
     *
     * Four approaches are implemented below, from naive to optimal.
     * ============================================================================================
     */

    /*
     * --------------------------------------------------------------------------------------------
     * APPROACH 1: Brute Force — Pairwise Overlap Counting
     * --------------------------------------------------------------------------------------------
     * Core idea:
     *   For every meeting i, count how many OTHER meetings overlap with it at the instant it
     *   starts. The maximum such count (+1 for the meeting itself) across all meetings is a lower
     *   bound on rooms needed. Because "maximum simultaneous overlap" is always achieved at the
     *   start time of *some* meeting, checking overlaps at each meeting's start time is sufficient
     *   to find the true maximum concurrency.
     *
     * Data structure / paradigm: none beyond nested loops — pure brute force.
     *
     * Time Complexity: O(n^2) — for each of n meetings, scan all n meetings to count overlaps.
     * Space Complexity: O(1) extra (ignoring input storage).
     *
     * Pros:
     *   - Trivial to reason about and verify by hand; almost no room for implementation bugs.
     *   - Good as a warm-up / correctness baseline to cross-check optimal solutions against.
     * Cons:
     *   - Quadratic time — won't scale past a few thousand meetings.
     *   - Doesn't generalize well to follow-up variants (e.g., streaming input).
     *
     * When to use in practice:
     *   Only as a sanity-check baseline in tests, or if n is guaranteed tiny (e.g., n <= ~200).
     *   Never as the "final answer" in an interview once an optimal approach is expected.
     * --------------------------------------------------------------------------------------------
     */
    public static int minMeetingRoomsBruteForce(int[][] intervals) {
        if (intervals == null || intervals.length == 0) {
            return 0;
        }

        int maxConcurrentMeetings = 0;

        // For each meeting, treat its start time as a probe instant and count how many
        // meetings (including itself) are active at that instant.
        for (int probeIndex = 0; probeIndex < intervals.length; probeIndex++) {
            int probeInstant = intervals[probeIndex][0];
            int concurrentAtProbe = 0;

            for (int[] meeting : intervals) {
                int meetingStart = meeting[0];
                int meetingEnd = meeting[1]; // exclusive
                // A meeting is active at probeInstant if meetingStart <= probeInstant < meetingEnd.
                if (meetingStart <= probeInstant && probeInstant < meetingEnd) {
                    concurrentAtProbe++;
                }
            }

            maxConcurrentMeetings = Math.max(maxConcurrentMeetings, concurrentAtProbe);
        }

        return maxConcurrentMeetings;
    }

    /*
     * --------------------------------------------------------------------------------------------
     * APPROACH 2: Chronological Ordering — Two Pointers over Sorted Start/End Arrays
     * --------------------------------------------------------------------------------------------
     * Core idea:
     *   Split each meeting into a start event and an end event. Sort all start times and all
     *   end times independently. Walk through start times in order; each time a new meeting
     *   starts, check whether the earliest-ending currently-occupied room has already freed up
     *   (i.e., its end time <= this start time). If so, reuse that room (advance the end pointer);
     *   otherwise, we need a brand-new room. Track the running count and its maximum.
     *
     * Data structure / paradigm: sorting + two-pointer sweep.
     *
     * Time Complexity: O(n log n) — dominated by sorting the two arrays of size n.
     * Space Complexity: O(n) — two auxiliary arrays of start/end times.
     *
     * Pros:
     *   - Optimal time complexity, and arguably the cleanest, most interview-friendly proof of
     *     correctness (it's a direct simulation of "rooms freeing up over time").
     *   - No heap bookkeeping — just two integer arrays and two indices.
     * Cons:
     *   - Slightly less "obviously extensible" than the heap approach if a follow-up asks you to
     *     also report room ASSIGNMENTS (heap tracks this more naturally via a priority queue of
     *     "room becomes free at time X").
     *
     * When to use in practice:
     *   This is my preferred production choice when I only need the COUNT of rooms — it avoids
     *   heap overhead and is very easy to reason about and test.
     * --------------------------------------------------------------------------------------------
     */
    public static int minMeetingRoomsChronologicalOrdering(int[][] intervals) {
        if (intervals == null || intervals.length == 0) {
            return 0;
        }

        int meetingCount = intervals.length;
        int[] startTimes = new int[meetingCount];
        int[] endTimes = new int[meetingCount];

        for (int i = 0; i < meetingCount; i++) {
            startTimes[i] = intervals[i][0];
            endTimes[i] = intervals[i][1];
        }

        Arrays.sort(startTimes);
        Arrays.sort(endTimes);

        int startPointer = 0;
        int endPointer = 0;
        int roomsInUse = 0;
        int maxRoomsNeeded = 0;

        while (startPointer < meetingCount) {
            // A meeting is starting. First check if it can reuse a room that has already
            // freed up. Because end is EXCLUSIVE, a room freeing at time T can be reused by a
            // meeting starting at time T — hence "<=" here, not "<".
            if (startTimes[startPointer] >= endTimes[endPointer]) {
                // Earliest-ending occupied room is free by now: reuse it.
                roomsInUse--;
                endPointer++;
            }

            // Either way, this meeting now occupies a room (new or reused).
            roomsInUse++;
            maxRoomsNeeded = Math.max(maxRoomsNeeded, roomsInUse);
            startPointer++;
        }

        return maxRoomsNeeded;
    }

    /*
     * --------------------------------------------------------------------------------------------
     * APPROACH 3: Min-Heap of End Times (Priority Queue) — Classic Textbook Solution
     * --------------------------------------------------------------------------------------------
     * Core idea:
     *   Sort meetings by start time. Maintain a min-heap keyed by end time, where each heap entry
     *   represents a room currently in use and the time it becomes free. For each meeting in
     *   start-time order: if the room with the earliest free time is already free (its end time
     *   <= this meeting's start time), pop it and reuse that room (update its end time to this
     *   meeting's end time). Otherwise, push a brand-new room. The heap's size at any point is the
     *   number of rooms currently in use; the maximum size reached is the answer.
     *
     * Data structure / paradigm: sorting + min-heap (priority queue) — greedy room reuse.
     *
     * Time Complexity: O(n log n) — sorting is O(n log n); each of n meetings does at most one
     *   heap push and one heap pop, each O(log n).
     * Space Complexity: O(n) — heap holds up to n room end-times in the worst case.
     *
     * Pros:
     *   - This is the canonical, most widely recognized solution for "Meeting Rooms II" — an
     *     interviewer will immediately recognize the pattern and it generalizes cleanly to
     *     related problems (e.g., "k employees needed", "CPU task scheduling with cooldown").
     *   - Naturally extends to report room ASSIGNMENTS if asked as a follow-up (store room IDs
     *     in the heap entries).
     * Cons:
     *   - Slightly more code/machinery than Approach 2 for the same asymptotic complexity.
     *   - Heap operations have higher constant factors than simple array index bumps.
     *
     * When to use in practice:
     *   This is the approach I will PRESENT FIRST in the interview (see Section 8 for why), and
     *   it's the one I'll polish into production quality in Section 9.
     * --------------------------------------------------------------------------------------------
     */
    public static int minMeetingRoomsMinHeap(int[][] intervals) {
        if (intervals == null || intervals.length == 0) {
            return 0;
        }

        // Sort meetings by start time so we process them in chronological order.
        int[][] sortedMeetings = intervals.clone();
        Arrays.sort(sortedMeetings, Comparator.comparingInt(meeting -> meeting[0]));

        // Min-heap of end times: the room that frees up soonest is always at the top.
        PriorityQueue<Integer> roomEndTimes = new PriorityQueue<>();

        for (int[] meeting : sortedMeetings) {
            int meetingStart = meeting[0];
            int meetingEnd = meeting[1];

            // If the earliest-freeing room is already free (end <= start, exclusive-end rule),
            // reuse it instead of allocating a new one.
            if (!roomEndTimes.isEmpty() && roomEndTimes.peek() <= meetingStart) {
                roomEndTimes.poll();
            }

            // Either allocate a new room or re-occupy the reused one, tracked by this meeting's
            // end time.
            roomEndTimes.offer(meetingEnd);
        }

        // Heap size at the end equals the peak number of rooms simultaneously in use, because we
        // only ever remove a room when it's reused (never shrinking below the true concurrent
        // peak) and every meeting adds exactly one entry.
        return roomEndTimes.size();
    }

    /*
     * --------------------------------------------------------------------------------------------
     * APPROACH 4: Sweep Line via Difference (Counting) Array — Hashing/Counting-based
     * --------------------------------------------------------------------------------------------
     * Core idea:
     *   Because start/end times are bounded (0 <= time <= 10^6), allocate a "delta" array over
     *   the entire time domain. For each meeting [start, end), increment delta[start] by 1 (a
     *   room becomes occupied) and decrement delta[end] by 1 (a room becomes free at that exact
     *   instant, consistent with exclusive end). Then take a running prefix sum across the delta
     *   array; the maximum prefix sum at any instant is the peak number of concurrently active
     *   meetings, i.e., the answer.
     *
     * Data structure / paradigm: counting / difference array (a bucket-based relative of hashing —
     *   we're using direct-address counting instead of a hash map because the key domain is small
     *   and dense enough to index directly).
     *
     * Time Complexity: O(n + maxTime) — O(n) to populate the delta array, O(maxTime) to sweep it.
     *   With maxTime = 10^6 this is extremely fast in practice, though technically NOT purely a
     *   function of n alone.
     * Space Complexity: O(maxTime) — a fixed array sized to the time domain, regardless of n.
     *
     * Pros:
     *   - Very simple to implement correctly, and naturally handles the exclusive-end rule cleanly
     *     (decrement lands exactly on the end instant).
     *   - No sorting or heap machinery — just array increments and a linear scan.
     * Cons:
     *   - Space usage depends on the VALUE RANGE of the timestamps, not just on n. If times were
     *     up to 10^9 or 10^18 instead of 10^6, this approach would need coordinate compression
     *     first (mapping the sparse timestamps to a dense 0..2n-1 range) to stay memory-feasible —
     *     at which point its complexity converges to O(n log n) anyway, i.e., no better than
     *     Approaches 2/3.
     *   - Wastes memory when n is tiny but the max timestamp is large (e.g., 3 meetings with a
     *     timestamp of 10^6 still allocates a million-entry array).
     *
     * When to use in practice:
     *   Great when the time domain is known to be small/dense (e.g., minute-of-day scheduling,
     *   0..1440). Given this problem's explicit bound of 10^6, it's a perfectly valid optimal
     *   approach, but I'd default to Approach 2 or 3 since they're insensitive to the value range.
     * --------------------------------------------------------------------------------------------
     */
    public static int minMeetingRoomsSweepLineCounting(int[][] intervals) {
        if (intervals == null || intervals.length == 0) {
            return 0;
        }

        int maxTimeBound = 0;
        for (int[] meeting : intervals) {
            maxTimeBound = Math.max(maxTimeBound, meeting[1]); // end times are the largest values
        }

        // delta[t] = net change in "active meeting count" at instant t.
        // Sized to maxTimeBound + 1 so the decrement at the largest end time is always in range.
        int[] delta = new int[maxTimeBound + 1];

        for (int[] meeting : intervals) {
            int meetingStart = meeting[0];
            int meetingEnd = meeting[1]; // exclusive
            delta[meetingStart] += 1;   // a room becomes occupied at meetingStart
            delta[meetingEnd] -= 1;     // that room becomes free exactly at meetingEnd
        }

        int currentActiveMeetings = 0;
        int maxActiveMeetings = 0;

        for (int timeInstant = 0; timeInstant <= maxTimeBound; timeInstant++) {
            currentActiveMeetings += delta[timeInstant];
            maxActiveMeetings = Math.max(maxActiveMeetings, currentActiveMeetings);
        }

        return maxActiveMeetings;
    }

    /*
     * ============================================================================================
     * SECTION 7 — APPROACHES COMPARISON TABLE
     * ============================================================================================
     *
     * Approach                          | Time            | Space        | Best For                          | Limitations
     * ----------------------------------|-----------------|--------------|-----------------------------------|--------------------------------------------
     * 1. Brute Force (pairwise)         | O(n^2)          | O(1)         | Baseline / correctness oracle      | Doesn't scale; not interview-final-answer
     * 2. Chronological Ordering (2-ptr) | O(n log n)      | O(n)         | Production use, count-only queries | Less natural if room IDs must be reported
     * 3. Min-Heap (Priority Queue)      | O(n log n)      | O(n)         | Interview-standard, extensible     | Slightly more code/constant factor than #2
     * 4. Sweep Line / Difference Array  | O(n + maxTime)  | O(maxTime)   | Small/dense bounded time domains   | Space tied to value range, not n; needs
     *                                    |                 |              |                                    | coordinate compression if range is huge
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 8 — RECOMMENDED APPROACH FOR THE INTERVIEW
     * ============================================================================================
     *
     * I would present APPROACH 3 (Min-Heap of End Times) as my primary solution, then proactively
     * mention Approach 2 (Chronological Ordering) as a space/constant-factor optimization I could
     * swap in if room *assignment* isn't needed — this is the same "anchor on a well-known correct
     * solution, then pitch the optimization" narrative strategy that works well for showing
     * structural insight rather than just pattern-matching.
     *
     * Why the heap approach as the anchor:
     *   - It is THE canonical solution interviewers expect for "Meeting Rooms II" — recognizing
     *     and articulating the greedy "reuse the earliest-freeing room" invariant is exactly what's
     *     being evaluated.
     *   - It generalizes immediately to natural follow-ups (reporting room assignments, k-server
     *     style problems, CPU scheduling with cooldowns) without restructuring the algorithm.
     *   - It's fast to code correctly under interview pressure: sort + single loop + heap push/pop.
     *
     * Why I'd still mention Approach 2:
     *   - Same O(n log n) time, but O(n) space with lower constant factors (plain arrays, no heap
     *     allocations per operation) — a good "I know how to squeeze this further" remark.
     *
     * Why NOT approach 4 as the primary pitch despite being technically optimal for this bound:
     *   - Its complexity secretly depends on maxTime, not just n; a good interviewer will probe
     *     "what if timestamps were up to 10^9?" and I'd rather lead with an approach whose
     *     complexity is a clean function of n alone, then mention Approach 4 as a nice bounded-
     *     domain trick.
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 9 — DEEP DIVE: OPTIMAL SOLUTION (PRODUCTION-QUALITY)
     * ============================================================================================
     * Polished version of Approach 3, the min-heap solution, with full Javadoc and defensive
     * input validation suitable for a production codebase.
     * ============================================================================================
     */

    /**
     * Computes the minimum number of meeting rooms required to schedule all given meetings
     * without any two meetings sharing a room at the same instant.
     *
     * <p>End times are treated as exclusive: a meeting {@code [a, b)} does not conflict with a
     * meeting {@code [b, c)} that starts exactly when the first one ends.
     *
     * @param intervals array of meetings, where each meeting is {@code {start, end}} with
     *                  {@code 0 <= start < end}. Must not be {@code null}; individual entries
     *                  must not be {@code null} and must have length 2.
     * @return the minimum number of rooms needed; {@code 0} if {@code intervals} is empty.
     * @throws IllegalArgumentException if {@code intervals} is {@code null}, or any entry is
     *                                   {@code null}, malformed, or has {@code start >= end}.
     */
    public static int minMeetingRoomsOptimal(int[][] intervals) {
        if (intervals == null) {
            throw new IllegalArgumentException("intervals must not be null");
        }
        if (intervals.length == 0) {
            return 0; // No meetings, no rooms needed.
        }

        // Defensive validation: fail fast on malformed input rather than producing a silently
        // wrong answer. In a real production system, garbage input should never pass unnoticed.
        for (int[] meeting : intervals) {
            if (meeting == null || meeting.length != 2) {
                throw new IllegalArgumentException("Each meeting must be a non-null {start, end} pair");
            }
            if (meeting[0] >= meeting[1]) {
                throw new IllegalArgumentException(
                        "start must be strictly less than end: got [" + meeting[0] + ", " + meeting[1] + ")");
            }
        }

        // Sort a COPY of the input by start time so we never mutate the caller's array.
        int[][] meetingsByStartTime = intervals.clone();
        Arrays.sort(meetingsByStartTime, Comparator.comparingInt(meeting -> meeting[0]));

        // Min-heap keyed by "when does this occupied room become free". The room at the top of
        // the heap is always the one that frees up soonest.
        PriorityQueue<Integer> roomFreeAtTime = new PriorityQueue<>(meetingsByStartTime.length);

        int peakRoomsInUse = 0;

        for (int[] meeting : meetingsByStartTime) {
            int meetingStart = meeting[0];
            int meetingEnd = meeting[1];

            // Reuse the earliest-freeing room if it has already freed up by the time this
            // meeting starts. Exclusive-end semantics mean "freed at meetingStart" still counts
            // as free (hence <=, not <).
            if (!roomFreeAtTime.isEmpty() && roomFreeAtTime.peek() <= meetingStart) {
                roomFreeAtTime.poll();
            }

            // Occupy a room (new or just-freed) until this meeting's end time.
            roomFreeAtTime.offer(meetingEnd);

            // The heap's current size is the number of rooms simultaneously occupied right now;
            // track the running peak.
            peakRoomsInUse = Math.max(peakRoomsInUse, roomFreeAtTime.size());
        }

        return peakRoomsInUse;
    }

    /*
     * ============================================================================================
     * SECTION 10 — DRY RUN / TRACE (using the optimal min-heap solution)
     * ============================================================================================
     *
     * Tracing intervals = [[0,30], [5,10], [15,20]] through minMeetingRoomsOptimal:
     *
     * Step 0: Validate input -> all start < end, OK. Sort by start time:
     *         meetingsByStartTime = [[0,30], [5,10], [15,20]]  (already sorted here)
     *         roomFreeAtTime = {}  (empty heap)
     *         peakRoomsInUse = 0
     *
     * Step 1: meeting = [0, 30]
     *         heap is empty -> cannot reuse.
     *         offer(30) -> roomFreeAtTime = {30}
     *         peakRoomsInUse = max(0, 1) = 1
     *
     * Step 2: meeting = [5, 10]
     *         heap.peek() = 30; is 30 <= 5? No -> cannot reuse, need a new room.
     *         offer(10) -> roomFreeAtTime = {10, 30}
     *         peakRoomsInUse = max(1, 2) = 2
     *
     * Step 3: meeting = [15, 20]
     *         heap.peek() = 10; is 10 <= 15? Yes -> reuse! poll() -> roomFreeAtTime = {30}
     *         offer(20) -> roomFreeAtTime = {20, 30}
     *         peakRoomsInUse = max(2, 2) = 2   (size stayed at 2: one popped, one pushed)
     *
     * Final result: peakRoomsInUse = 2   -> matches Example 1's expected answer.
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 11 — CLOSING SUMMARY
     * ============================================================================================
     *
     * All four approaches are correct; they differ in complexity profile and code shape:
     *   - Brute force (O(n^2)) is a correctness oracle, never a final answer at scale.
     *   - Chronological ordering and min-heap are both O(n log n) / O(n) and are the two
     *     legitimate "optimal" answers for this problem; the heap version is the more commonly
     *     expected interview answer and extends more naturally to room-assignment follow-ups.
     *   - The difference-array sweep is O(n + maxTime) / O(maxTime) — asymptotically excellent
     *     given this problem's explicit 10^6 bound, but its cost is tied to the VALUE RANGE of
     *     timestamps rather than purely to n, so it degrades (or requires coordinate compression)
     *     if that bound were relaxed.
     *
     * Known limitations / assumptions of the final production solution
     * (minMeetingRoomsOptimal):
     *   - Assumes start < end strictly for every meeting (validated defensively, throws otherwise).
     *   - Assumes timestamps fit in a Java int; times up to 10^6 comfortably do.
     *   - Not thread-safe for concurrent mutation of the input array during execution (a private
     *     sorted copy is made, but this is a single-threaded, single-call computation as clarified
     *     in Section 2).
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 12 — FOLLOW-UP QUESTIONS AN INTERVIEWER MIGHT ASK
     * ============================================================================================
     *
     * 1. "Can you also return which room each meeting is assigned to, not just the count?"
     *    -> Extend the heap to store (endTime, roomId) pairs; when reusing, assign the popped
     *       room's ID to the new meeting; when allocating fresh, assign the next unused room ID.
     *
     * 2. "What if meetings arrive as a live stream and you must answer 'rooms needed so far' after
     *     each new meeting, without re-processing everything?"
     *    -> Maintain the heap incrementally in an online fashion; each new meeting does one
     *       O(log n) heap operation instead of a full re-sort, but you lose the ability to
     *       "look ahead" at meetings that haven't arrived yet — the running peak is only valid
     *       up to the meetings seen so far.
     *
     * 3. "What if the time domain could be up to 10^18 instead of 10^6?"
     *    -> Approach 4 (difference array) becomes infeasible as-is; you'd coordinate-compress the
     *       timestamps first (sort unique times, map to dense indices), which effectively turns
     *       it back into an O(n log n) solution — no better than Approaches 2/3.
     *
     * 4. "Can you solve it with O(1) extra space (ignoring the input and output)?"
     *    -> Not while preserving O(n log n) time and needing to track concurrently active rooms,
     *       unless in-place sorting of the original array (and reuse of the array itself as
     *       scratch space) is allowed; even then, the heap or start/end pointers still need O(n)
     *       conceptually. Discuss the trade-off rather than claiming a false O(1) solution.
     *
     * 5. "How would this change if meetings could be cancelled/rescheduled after the fact?"
     *    -> A static offline algorithm no longer suffices; you'd want a dynamic interval data
     *       structure (e.g., a balanced BST / order-statistics tree keyed by time, or an
     *       interval tree) supporting insert/delete with O(log n) updates to the running max
     *       concurrency.
     *
     * 6. "What if some meetings have priority and lower-priority meetings can be dropped instead
     *     of adding a new room, given a fixed room budget?"
     *    -> This becomes a weighted interval scheduling / room-budgeted admission problem, which
     *       shifts toward greedy-by-priority or DP-based interval scheduling depending on the
     *       exact objective (maximize meetings held vs. maximize priority sum).
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * SECTION 13 — WHAT CANDIDATES TYPICALLY MISS
     * ============================================================================================
     *
     * 1. Exclusive-end off-by-one errors: using strict "<" instead of "<=" when deciding whether a
     *    room has freed up. This silently over-counts rooms whenever a meeting starts exactly when
     *    another ends (Example 2 above is designed to expose this bug immediately).
     *
     * 2. Assuming input is pre-sorted by start time. Many candidates write correct sweep logic but
     *    forget to sort first, producing wrong answers on unsorted test data (which is the default
     *    assumption per Section 1/2).
     *
     * 3. Forgetting that duplicate/identical intervals are legitimate independent conflicts (they
     *    are NOT collapsed into one meeting) — Example 3 is designed to catch this.
     *
     * 4. Confusing "count how many meetings overlap with meeting i" with "count how many meetings
     *    are active at any GIVEN INSTANT" in the brute-force approach — the correct probe instants
     *    are the meeting START times (concurrency peaks always occur at a start event), not
     *    arbitrary or end-time instants. Probing only end times, or probing the wrong instant
     *    entirely, produces an undercount.
     * ============================================================================================
     */

    /*
     * ============================================================================================
     * TEST HARNESS — cross-validates all four approaches against each other on the same inputs.
     * ============================================================================================
     */
    public static void main(String[] args) {
        List<int[][]> testCases = new ArrayList<>();
        List<Integer> expected = new ArrayList<>();

        // Example 1: normal case
        testCases.add(new int[][]{{0, 30}, {5, 10}, {15, 20}});
        expected.add(2);

        // Example 2: edge case — touching boundaries, exclusive end means no overlap
        testCases.add(new int[][]{{1, 5}, {5, 10}, {10, 15}});
        expected.add(1);

        // Example 3: boundary / tie-breaking case — everyone overlaps, plus duplicates
        testCases.add(new int[][]{{0, 10}, {0, 10}, {5, 15}, {5, 7}});
        expected.add(4);

        // Single meeting
        testCases.add(new int[][]{{5, 10}});
        expected.add(1);

        // All identical meetings
        testCases.add(new int[][]{{2, 4}, {2, 4}, {2, 4}});
        expected.add(3);

        // All disjoint meetings
        testCases.add(new int[][]{{1, 2}, {3, 4}, {5, 6}});
        expected.add(1);

        // Empty array
        testCases.add(new int[][]{});
        expected.add(0);

        boolean allPassed = true;

        for (int testIndex = 0; testIndex < testCases.size(); testIndex++) {
            int[][] input = testCases.get(testIndex);
            int expectedRooms = expected.get(testIndex);

            int bruteForceResult = minMeetingRoomsBruteForce(input);
            int chronologicalResult = minMeetingRoomsChronologicalOrdering(input);
            int heapResult = minMeetingRoomsMinHeap(input);
            int sweepLineResult = minMeetingRoomsSweepLineCounting(input);
            int optimalResult = minMeetingRoomsOptimal(input);

            boolean testPassed =
                    bruteForceResult == expectedRooms
                            && chronologicalResult == expectedRooms
                            && heapResult == expectedRooms
                            && sweepLineResult == expectedRooms
                            && optimalResult == expectedRooms;

            allPassed &= testPassed;

            System.out.printf(
                    "Test %d: input=%s expected=%d | bruteForce=%d chronological=%d heap=%d sweepLine=%d optimal=%d -> %s%n",
                    testIndex + 1,
                    Arrays.deepToString(input),
                    expectedRooms,
                    bruteForceResult,
                    chronologicalResult,
                    heapResult,
                    sweepLineResult,
                    optimalResult,
                    testPassed ? "PASS" : "FAIL");
        }

        System.out.println();
        System.out.println(allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED");
    }
}


























































import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/*
 * LeetCode 253: Meeting Rooms II
 *
 * Given an array of meeting intervals, find the minimum number of conference
 * rooms required to hold all meetings.
 *
 * Example:
 * intervals = [[0,30],[5,10],[15,20]]
 *
 * Output: 2
 *
 * Explanation:
 *
 * Meeting [0,30]  -> Room 1
 * Meeting [5,10]  -> Room 2
 * Meeting [15,20] -> Room 2 (reuses the room after [5,10] ends)
 *
 * At most two meetings are happening simultaneously, so we need 2 rooms.
 *
 * Important:
 * Meetings are treated as half-open intervals [start,end).
 *
 * This means a meeting ending at time 10 and another starting at time 10
 * can use the same room.
 *
 * Therefore, a room becomes available when:
 * previousMeeting.end() <= nextMeeting.start()
 *
 * Key observation:
 * The minimum number of rooms required is equal to the maximum number
 * of meetings happening simultaneously at any point in time.
 *
 * We use Java records for immutable meeting representations and
 * Comparator.comparingInt() with method references for sorting and heaps.
 */
class Solution {

    // Immutable representation of a meeting (Java 16+).
    private record Meeting(int start, int end) {

        // Convert LeetCode's int[] representation into a Meeting record.
        private static Meeting from(int[] interval) {
            return new Meeting(interval[0], interval[1]);
        }
    }

    // Represents the time when a room becomes available.
    private record RoomAvailability(int endTime) {}

    // Represents a meeting boundary for Sweep Line processing.
    // +1 = meeting starts.
    // -1 = meeting ends.
    private record Event(int time, int delta) {}

    // Sort meetings by start time, then by end time.
    private static final Comparator<Meeting> MEETING_START_ORDER =
        Comparator.comparingInt(Meeting::start)
                  .thenComparingInt(Meeting::end);

    // Sort meetings by end time, then by start time.
    private static final Comparator<Meeting> MEETING_END_ORDER =
        Comparator.comparingInt(Meeting::end)
                  .thenComparingInt(Meeting::start);

    // Min Heap comparator: room with the earliest ending meeting comes first.
    private static final Comparator<RoomAvailability> EARLIEST_ROOM_FIRST =
        Comparator.comparingInt(RoomAvailability::endTime);

    // Events are sorted by time.
    // For the same timestamp, end events (-1) come before start events (+1).
    // This allows a meeting ending at t to release its room for a meeting
    // starting at t.
    private static final Comparator<Event> EVENT_ORDER =
        Comparator.comparingInt(Event::time)
                  .thenComparingInt(Event::delta);

    // Convert int[][] into a collection of Meeting records.
    private static List<Meeting> toMeetings(int[][] intervals) {
        List<Meeting> meetings = new ArrayList<>(intervals.length);

        for (int[] interval : intervals) {
            meetings.add(Meeting.from(interval));
        }

        return meetings;
    }

    // Returns meetings sorted by their starting time.
    private static List<Meeting> getMeetingsSortedByStart(
        int[][] intervals
    ) {
        List<Meeting> meetings = toMeetings(intervals);
        meetings.sort(MEETING_START_ORDER);
        return meetings;
    }

    // ================================================================
    // APPROACH 1: SORTING + BRUTE FORCE ROOM ASSIGNMENT
    // ================================================================
    /*
     * Intuition:
     *
     * Sort all meetings by their starting time.
     *
     * Maintain a list containing the ending time of the latest meeting
     * assigned to each room.
     *
     * For every new meeting:
     *
     * 1. Check all existing rooms.
     * 2. If a room's end time <= current meeting's start time,
     *    that room is available.
     * 3. Reuse the first available room by updating its end time.
     * 4. If no room is available, create a new room.
     *
     * Why does this work?
     *
     * We process meetings in increasing starting-time order.
     * Therefore, when we process a meeting, all previously processed
     * meetings have already been assigned to rooms.
     *
     * If any room has an ending time <= current.start(), the previous
     * meeting in that room has finished, so we can reuse that room.
     *
     * We do not need to choose the room that becomes available earliest.
     * Any available room works because all rooms are interchangeable.
     *
     * Example:
     *
     * Input: [[0,30],[5,10],[15,20]]
     *
     * After sorting:
     * [[0,30],[5,10],[15,20]]
     *
     * Initially:
     * roomEndTimes = []
     *
     * Process [0,30]:
     * No room exists.
     * Create Room 1.
     * roomEndTimes = [30]
     *
     * Process [5,10]:
     * Check Room 1:
     * 30 <= 5? No.
     * Create Room 2.
     * roomEndTimes = [30,10]
     *
     * Process [15,20]:
     * Check Room 1:
     * 30 <= 15? No.
     *
     * Check Room 2:
     * 10 <= 15? Yes.
     *
     * Reuse Room 2.
     * roomEndTimes = [30,20]
     *
     * Result = 2 rooms.
     *
     * Another example:
     *
     * Input: [[1,5],[2,3],[3,4]]
     *
     * [1,5] -> Room 1.
     * [2,3] -> Room 2.
     * [3,4] -> Room 2 because 3 <= 3.
     *
     * Result = 2 rooms.
     *
     * Time Complexity:
     *
     * Let N = number of meetings and R = number of rooms created.
     *
     * 1. Converting intervals: O(N).
     * 2. Sorting meetings: O(N log N).
     * 3. Assigning rooms:
     *    For every meeting, we may scan all R existing rooms.
     *    O(N * R).
     *
     * In the worst case, all meetings overlap, so R = N.
     * Therefore, room assignment takes O(N²).
     *
     * Overall: O(N log N + N²) = O(N²).
     *
     * Space Complexity:
     * O(N) for the sorted meetings.
     * O(R) for room ending times.
     *
     * Overall: O(N).
     *
     * When to use:
     * - Good for understanding the basic room assignment process.
     * - Useful as a starting point before introducing a Min Heap.
     *
     * Disadvantage:
     * Repeatedly scanning all rooms is expensive.
     * A Min Heap can find the earliest available room more efficiently.
     */
    public int minMeetingRoomsBruteForce(int[][] intervals) {
        if (intervals.length == 0) {
            return 0;
        }

        List<Meeting> meetings = getMeetingsSortedByStart(intervals);

        // Store the ending time of the latest meeting assigned to each room.
        List<Integer> roomEndTimes = new ArrayList<>();

        for (Meeting currentMeeting : meetings) {
            boolean roomFound = false;

            // Search for any room whose previous meeting has finished.
            for (int roomIndex = 0;
                 roomIndex < roomEndTimes.size();
                 roomIndex++) {

                int previousMeetingEnd = roomEndTimes.get(roomIndex);

                if (previousMeetingEnd <= currentMeeting.start()) {
                    // This room is available.
                    // Assign the current meeting and update its ending time.
                    roomEndTimes.set(roomIndex, currentMeeting.end());

                    roomFound = true;
                    break;
                }
            }

            if (!roomFound) {
                // Every existing room is occupied.
                // We must allocate a new room.
                roomEndTimes.add(currentMeeting.end());
            }
        }

        // Each entry represents one room.
        return roomEndTimes.size();
    }

    // ================================================================
    // APPROACH 2: SORTING + MIN HEAP
    // ================================================================
    /*
     * Intuition:
     *
     * This improves the brute-force room assignment approach.
     *
     * Instead of scanning all rooms to find an available one, maintain
     * a Min Heap ordered by the ending time of each room's current meeting.
     *
     * The root of the Min Heap always represents the room that becomes
     * available earliest.
     *
     * Why do we need the earliest ending room?
     *
     * Meetings are processed in increasing starting-time order.
     *
     * Suppose the current meeting starts at time 15.
     *
     * Existing room end times:
     * [30, 10, 12, 20]
     *
     * The earliest ending room is Room 2 with end time 10.
     *
     * Since 10 <= 15, at least one room is available.
     *
     * Also, because 10 is the smallest ending time, every room with
     * an ending time <= 10 is also available.
     *
     * However, we must remove ALL expired meetings, not just one.
     *
     * Why?
     *
     * Example:
     * Meetings:
     * [1,2], [1,3], [3,4]
     *
     * Before processing [3,4], heap = [2,3].
     *
     * Both rooms have become available at time 3:
     * 2 <= 3
     * 3 <= 3
     *
     * If we remove only one expired meeting, the other stale entry
     * will incorrectly make us think a room is still occupied.
     *
     * Therefore, repeatedly remove expired meetings from the heap.
     *
     * Algorithm:
     *
     * 1. Sort meetings by start time.
     * 2. Create a Min Heap containing room ending times.
     * 3. For each meeting:
     *
     *    a. Remove every meeting whose end <= current.start().
     *       Those rooms are now available.
     *
     *    b. Insert current.end() into the Min Heap.
     *
     *    c. Update the maximum heap size.
     *
     * 4. The maximum heap size encountered is the minimum number of rooms.
     *
     * Example:
     *
     * Input: [[0,30],[5,10],[15,20]]
     *
     * After sorting:
     * [[0,30],[5,10],[15,20]]
     *
     * Initially:
     * Min Heap = []
     *
     * Process [0,30]:
     * Heap is empty.
     * Insert 30.
     * Heap = [30].
     * Rooms required = 1.
     *
     * Process [5,10]:
     * Smallest end = 30.
     * 30 <= 5? No.
     * Insert 10.
     * Heap = [10,30].
     * Rooms required = 2.
     *
     * Process [15,20]:
     * Smallest end = 10.
     * 10 <= 15? Yes. Remove it.
     *
     * Heap = [30].
     *
     * Smallest end = 30.
     * 30 <= 15? No.
     *
     * Insert 20.
     * Heap = [20,30].
     * Rooms required = 2.
     *
     * Answer = 2.
     *
     * Why is the heap size the number of currently occupied rooms?
     *
     * Before inserting a meeting, we remove all meetings that have ended.
     * Therefore, every remaining heap entry represents a meeting that
     * is still occupying its room.
     *
     * Adding the current meeting increases the number of occupied rooms
     * by exactly one.
     *
     * The maximum heap size is therefore the maximum number of
     * simultaneous meetings.
     *
     * Time Complexity:
     *
     * Let N = number of meetings.
     *
     * 1. Sorting:
     *    O(N log N).
     *
     * 2. Heap insertion:
     *    N meetings, each inserted once.
     *    O(N log N).
     *
     * 3. Heap removal:
     *    Every meeting is removed at most once.
     *    O(N log N).
     *
     * Although the while loop is nested inside the for loop, it does
     * NOT result in O(N²).
     *
     * Why?
     * Every meeting enters the heap once and leaves the heap at most once.
     * Across the entire algorithm, there are at most N insertions and N
     * removals.
     *
     * Overall: O(N log N).
     *
     * Space Complexity:
     * O(N) for the sorted meeting collection.
     * O(N) for the Min Heap in the worst case.
     *
     * Overall: O(N).
     *
     * When to use:
     * - BEST GENERAL-PURPOSE APPROACH.
     * - When you want to track actual room availability.
     * - When the problem involves allocating reusable resources.
     * - When you need to extend the solution to track room assignments.
     *
     * Advantage:
     * Finding the earliest available room takes O(log N) instead of
     * scanning every room.
     */
    public int minMeetingRoomsMinHeap(int[][] intervals) {
        if (intervals.length == 0) {
            return 0;
        }

        List<Meeting> meetings = getMeetingsSortedByStart(intervals);

        // Min Heap stores the ending time of each currently occupied room.
        // The room whose meeting ends earliest is always at the root.
        PriorityQueue<RoomAvailability> minHeap =
            new PriorityQueue<>(EARLIEST_ROOM_FIRST);

        int maximumRoomsRequired = 0;

        for (Meeting currentMeeting : meetings) {

            // Release every room whose meeting has already finished.
            // Because this is a Min Heap, all expired meetings are at its root.
            while (!minHeap.isEmpty() &&
                   minHeap.peek().endTime() <= currentMeeting.start()) {

                minHeap.poll();
            }

            // Assign a room to the current meeting.
            // Its room becomes available again at currentMeeting.end().
            minHeap.offer(
                new RoomAvailability(currentMeeting.end())
            );

            // The heap contains exactly the currently occupied rooms.
            maximumRoomsRequired = Math.max(
                maximumRoomsRequired,
                minHeap.size()
            );
        }

        return maximumRoomsRequired;
    }

    // ================================================================
    // APPROACH 3: SORTING + TWO POINTERS (OPTIMAL)
    // ================================================================
    /*
     * Intuition:
     *
     * We do not actually need to maintain individual rooms.
     *
     * We only need to know the maximum number of meetings happening
     * simultaneously.
     *
     * Instead of sorting complete intervals and maintaining a heap,
     * separate all meeting start times and end times into two sorted lists.
     *
     * Maintain two pointers:
     *
     * startIndex -> next meeting start time.
     * endIndex   -> earliest meeting end time not yet processed.
     *
     * Process meeting start times in sorted order.
     *
     * For every new meeting:
     *
     * 1. Check whether any previous meetings have already ended.
     *
     *    While:
     *    meetingsByEnd[endIndex].end() <= currentMeeting.start()
     *
     *    Decrease the number of active meetings and advance endIndex.
     *
     * 2. The current meeting starts.
     *    Increase the active meeting count.
     *
     * 3. Update the maximum number of active meetings.
     *
     * The maximum active count is the minimum number of rooms needed.
     *
     * Why does this work?
     *
     * We process starts in chronological order.
     *
     * At every start time, we first remove all meetings that have ended.
     * The remaining meetings are exactly those still occupying rooms.
     *
     * Then we add the current meeting.
     *
     * Therefore, activeMeetings represents the number of simultaneously
     * running meetings immediately after the current meeting starts.
     *
     * Example:
     *
     * Input: [[0,30],[5,10],[15,20]]
     *
     * Sorted starts:
     * [0,5,15]
     *
     * Sorted ends:
     * [10,20,30]
     *
     * Initially:
     * activeMeetings = 0
     * maximumRooms = 0
     *
     * ITERATION 1:
     * Current start = 0
     * Earliest end = 10
     *
     * 10 <= 0? No.
     *
     * No meetings end before this meeting starts.
     * activeMeetings = 1.
     * maximumRooms = 1.
     *
     * ITERATION 2:
     * Current start = 5
     * Earliest end = 10
     *
     * 10 <= 5? No.
     *
     * activeMeetings = 2.
     * maximumRooms = 2.
     *
     * ITERATION 3:
     * Current start = 15
     * Earliest end = 10
     *
     * 10 <= 15? Yes.
     * One meeting has ended.
     *
     * activeMeetings = 1.
     * Advance endIndex.
     *
     * Next end = 20.
     * 20 <= 15? No.
     *
     * Current meeting starts:
     * activeMeetings = 2.
     * maximumRooms = 2.
     *
     * Result = 2.
     *
     * IMPORTANT: Why use a WHILE loop to release meetings?
     *
     * Consider:
     * [[1,2],[1,3],[1,4],[5,6]]
     *
     * At time 5, all three previously active meetings have ended.
     *
     * We must advance the end pointer three times, not just once.
     *
     * The while loop releases every completed meeting before counting
     * the current meeting.
     *
     * WHY DON'T WE NEED A MIN HEAP?
     *
     * The end times are already stored in sorted order.
     *
     * The Min Heap approach dynamically finds the earliest ending meeting.
     * Here, we sort all end times once and use a pointer to retrieve them.
     *
     * The end pointer always points to the earliest unprocessed end time.
     *
     * Time Complexity:
     *
     * Let N = number of meetings.
     *
     * 1. Building the collections:
     *    O(N).
     *
     * 2. Sorting by start:
     *    O(N log N).
     *
     * 3. Sorting by end:
     *    O(N log N).
     *
     * 4. Two-pointer traversal:
     *    The start pointer advances N times.
     *    The end pointer advances at most N times.
     *    Total: O(N).
     *
     * Overall: O(N log N).
     *
     * Space Complexity:
     * O(N) for meetingsByStart.
     * O(N) for meetingsByEnd.
     *
     * Overall: O(N).
     *
     * When to use:
     * - BEST APPROACH when you only need the minimum room count.
     * - When you want to avoid the additional Min Heap operations.
     * - When you only need to calculate maximum simultaneous overlap.
     *
     * Advantage:
     * Very simple after recognizing that the answer is maximum concurrency.
     * Uses sorting and a linear two-pointer scan.
     */
    public int minMeetingRoomsTwoPointers(int[][] intervals) {
        if (intervals.length == 0) {
            return 0;
        }

        List<Meeting> meetings = toMeetings(intervals);

        // Create two independently sorted collections.
        // The original input is not modified.
        List<Meeting> meetingsByStart = new ArrayList<>(meetings);
        List<Meeting> meetingsByEnd = new ArrayList<>(meetings);

        meetingsByStart.sort(MEETING_START_ORDER);
        meetingsByEnd.sort(MEETING_END_ORDER);

        int endIndex = 0;
        int activeMeetings = 0;
        int maximumRoomsRequired = 0;

        // Process every meeting in increasing start-time order.
        for (Meeting currentMeeting : meetingsByStart) {

            // Release all meetings that have ended before or exactly
            // when the current meeting starts.
            while (endIndex < meetingsByEnd.size() &&
                   meetingsByEnd.get(endIndex).end() <=
                   currentMeeting.start()) {

                activeMeetings--;
                endIndex++;
            }

            // The current meeting starts, so it occupies one more room.
            activeMeetings++;

            // Track the maximum number of simultaneous meetings.
            maximumRoomsRequired = Math.max(
                maximumRoomsRequired,
                activeMeetings
            );
        }

        return maximumRoomsRequired;
    }

    // ================================================================
    // APPROACH 4: SWEEP LINE + SORTED EVENTS
    // ================================================================
    /*
     * Intuition:
     *
     * Think of every meeting as two events:
     *
     * Meeting [start,end):
     *
     * (start,+1) -> A meeting starts.
     * (end,-1)   -> A meeting ends.
     *
     * Sort all events by timestamp.
     *
     * Maintain activeMeetings:
     *
     * When a meeting starts:
     * activeMeetings++
     *
     * When a meeting ends:
     * activeMeetings--
     *
     * The answer is the maximum value of activeMeetings at any point.
     *
     * This is the Sweep Line algorithm.
     *
     * Why does it work?
     *
     * Imagine a vertical line moving from left to right across the timeline.
     *
     * Every time the line crosses a meeting's starting point, one more
     * meeting becomes active.
     *
     * Every time it crosses a meeting's ending point, one meeting
     * becomes inactive.
     *
     * The maximum number of active meetings encountered is the minimum
     * number of rooms required.
     *
     * IMPORTANT: EVENT ORDER WHEN TIMESTAMPS ARE EQUAL
     *
     * Since meetings are half-open intervals [start,end), a meeting
     * ending at time t releases its room before a meeting starting at t.
     *
     * Therefore, for equal timestamps:
     *
     * End event (-1) must be processed before start event (+1).
     *
     * Our Comparator:
     *
     * Comparator.comparingInt(Event::time)
     *           .thenComparingInt(Event::delta)
     *
     * Since -1 < +1, end events are processed first.
     *
     * Example:
     * Meetings = [[1,5],[5,10]]
     *
     * Events:
     * (1,+1)
     * (5,-1)
     * (5,+1)
     * (10,-1)
     *
     * Process:
     *
     * Time 1: active = 1, maximum = 1.
     * Time 5: active = 0.
     * Time 5: active = 1, maximum = 1.
     * Time 10: active = 0.
     *
     * Answer = 1.
     *
     * If we processed start before end at time 5, we would temporarily
     * count two simultaneous meetings and incorrectly return 2.
     *
     * Example:
     *
     * Input: [[0,30],[5,10],[15,20]]
     *
     * Events after sorting:
     *
     * (0,+1)
     * (5,+1)
     * (10,-1)
     * (15,+1)
     * (20,-1)
     * (30,-1)
     *
     * Process:
     *
     * Time 0: active = 1, maximum = 1.
     * Time 5: active = 2, maximum = 2.
     * Time 10: active = 1, maximum = 2.
     * Time 15: active = 2, maximum = 2.
     * Time 20: active = 1, maximum = 2.
     * Time 30: active = 0, maximum = 2.
     *
     * Answer = 2.
     *
     * Time Complexity:
     *
     * Let N = number of meetings.
     *
     * 1. Event generation:
     *    Two events per meeting.
     *    O(2N) = O(N).
     *
     * 2. Sorting:
     *    Sort 2N events.
     *    O(2N log(2N)) = O(N log N).
     *
     * 3. Processing:
     *    Every event is processed once.
     *    O(N).
     *
     * Overall: O(N log N).
     *
     * Space Complexity:
     * O(2N) = O(N) for events.
     *
     * When to use:
     * - When you want to understand the Sweep Line pattern.
     * - When a problem involves events and active intervals.
     * - When extending the problem to track resource utilization,
     *   concurrent users, active sessions or overlapping reservations.
     *
     * Disadvantage:
     * It creates two events per meeting and sorts all of them.
     * For this problem, the two-pointer approach is simpler.
     */
    public int minMeetingRoomsSweepLine(int[][] intervals) {
        if (intervals.length == 0) {
            return 0;
        }

        List<Event> events = new ArrayList<>(intervals.length * 2);

        // Generate start and end events for every meeting.
        for (int[] interval : intervals) {
            events.add(new Event(interval[0], 1));
            events.add(new Event(interval[1], -1));
        }

        // Sort chronologically.
        // At equal timestamps, process end events before start events.
        events.sort(EVENT_ORDER);

        int activeMeetings = 0;
        int maximumRoomsRequired = 0;

        for (Event event : events) {

            // Update the number of currently active meetings.
            activeMeetings += event.delta();

            // The maximum active count is the number of rooms required.
            maximumRoomsRequired = Math.max(
                maximumRoomsRequired,
                activeMeetings
            );
        }

        return maximumRoomsRequired;
    }

    // ================================================================
    // APPROACH 5: MATHEMATICAL / FREQUENCY COUNTING AFTER COORDINATE SORT
    // ================================================================
    /*
     * Intuition:
     *
     * This is essentially the Sweep Line approach without explicitly
     * creating Event objects.
     *
     * We create two arrays:
     * starts = all meeting start times.
     * ends   = all meeting end times.
     *
     * Sort both arrays independently.
     *
     * Then use two pointers:
     *
     * If starts[startIndex] < ends[endIndex]:
     *     A new meeting starts before the earliest active meeting ends.
     *     We need one additional room.
     *
     * Otherwise:
     *     The earliest meeting has ended.
     *     A room can be reused.
     *     Advance the end pointer.
     *
     * This is another way to implement the two-pointer solution.
     *
     * The record-based approach above is more expressive and avoids
     * primitive-array sorting, so the previous approach is preferable
     * given our preferred Java style.
     *
     * Included here as a useful alternative when working directly with
     * primitive arrays.
     *
     * Time Complexity: O(N log N).
     * Space Complexity: O(N).
     *
     * When to use:
     * When primitive arrays are preferred and you want a compact
     * implementation with no PriorityQueue or record allocations.
     */

    // ================================================================
    // LEETCODE SUBMISSION METHOD
    // ================================================================
    /*
     * The two-pointer approach is recommended when we only need the
     * minimum number of rooms.
     *
     * It directly calculates the maximum number of overlapping meetings.
     * No heap or explicit room assignment is necessary.
     */
    public int minMeetingRooms(int[][] intervals) {
        return minMeetingRoomsTwoPointers(intervals);
    }

    // ================================================================
    // APPROACH COMPARISON
    // ================================================================
    /*
     * Let:
     * N = number of meetings.
     * R = maximum number of simultaneous meetings.
     *
     * +----------------------------+------------------+----------------+
     * | Approach                   | Time             | Space          |
     * +----------------------------+------------------+----------------+
     * | Brute Force Room Assignment| O(N^2)           | O(N)           |
     * | Sorting + Min Heap         | O(N log N)       | O(N)           |
     * | Sorting + Two Pointers     | O(N log N)       | O(N)           |
     * | Sweep Line                 | O(N log N)       | O(N)           |
     * +----------------------------+------------------+----------------+
     *
     * WHICH APPROACH SHOULD YOU USE?
     *
     * 1. BRUTE FORCE:
     *    Use to understand how rooms can be reused.
     *    Sort meetings and scan existing room end times.
     *    Simple, but worst-case O(N^2).
     *
     * 2. MIN HEAP:
     *    Best when you need to actually allocate rooms.
     *    The heap always identifies the room becoming available earliest.
     *    O(N log N) time.
     *
     * 3. TWO POINTERS:
     *    BEST WHEN ONLY THE MINIMUM NUMBER OF ROOMS IS REQUIRED.
     *    Separate and sort start/end times.
     *    Count active meetings using two pointers.
     *    O(N log N) time.
     *
     * 4. SWEEP LINE:
     *    Best for understanding event-based interval processing.
     *    Useful for more general concurrency and resource-utilization problems.
     *    O(N log N) time.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Start with the basic greedy idea:
     * "Sort meetings by start time and reuse a room when its previous
     * meeting has ended."
     *
     * Then introduce a Min Heap:
     * "Instead of checking all rooms, keep their ending times in a Min Heap
     * so that I can efficiently retrieve the earliest available room."
     *
     * Finally, explain the two-pointer optimization:
     * "Since I only need the maximum number of simultaneous meetings,
     * I can sort start and end times separately and count active meetings."
     *
     * KEY PATTERN CONNECTIONS:
     *
     * Meeting Rooms I:
     *    Sorting + Check Adjacent Intervals.
     *
     * Meeting Rooms II:
     *    Sorting + Min Heap / Two Pointers / Sweep Line.
     *
     * Employee Free Time:
     *    K-Way Merge + Min Heap / Merge Intervals.
     *
     * Minimum Number of Arrows to Burst Balloons:
     *    Sorting + Greedy Intervals.
     *
     * My Calendar III:
     *    Sweep Line / Ordered Events.
     *
     * Car Pooling:
     *    Difference Array / Sweep Line.
     *
     * Maximum Number of Events That Can Be Attended:
     *    Sorting + Min Heap + Greedy.
     *
     * CORE INTERVIEW INSIGHT:
     *
     * Minimum rooms required = maximum number of simultaneously active meetings.
     *
     * Whenever you see a problem asking for the minimum number of rooms,
     * machines, resources or processors required to handle overlapping
     * intervals, consider:
     *
     * 1. Sorting + Min Heap.
     * 2. Sorting + Two Pointers.
     * 3. Sweep Line + Events.
     */
}

