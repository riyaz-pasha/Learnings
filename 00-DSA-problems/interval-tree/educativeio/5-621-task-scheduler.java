import java.util.*;

/**
 * ================================================================================
 *  GOOGLE-STYLE MOCK INTERVIEW WALKTHROUGH
 *  Problem: "Task Scheduler" (LeetCode 621)
 * ================================================================================
 *  This single file documents the *entire* interview process end-to-end:
 *  understanding, clarification, examples, every viable approach (worst to best),
 *  a comparison table, the recommended approach, a production-quality deep dive,
 *  a manual dry run, a closing summary, follow-ups, and common candidate traps.
 *
 *  All code compiles under a modern JDK (21+/24+). Run main() to cross-validate
 *  every implementation against each other on a shared set of test cases.
 * ================================================================================
 */
class TaskScheduler {

    /* ============================================================================
     * SECTION 1: RESTATE THE PROBLEM
     * ============================================================================
     *
     * In my own words:
     *   I'm given a list of CPU tasks, each labeled with an uppercase letter
     *   A-Z (so at most 26 distinct task TYPES, though many tasks of the same
     *   type can repeat in the input). I also get a non-negative integer `n`,
     *   the mandatory "cooldown" — after running a task of a given type, I
     *   cannot run another task of that SAME type until at least `n` other
     *   intervals (tasks or idle slots) have passed.
     *
     *   Each task takes exactly 1 CPU interval (unit time). In any interval,
     *   the CPU either executes some task or sits idle. I may reorder tasks
     *   freely (the input order is NOT the execution order — I just need to
     *   decide a legal schedule). I must return the MINIMUM total number of
     *   intervals (including idle ones) needed to finish every task in the
     *   input, honoring the cooldown constraint for every task type.
     *
     * Inputs:
     *   - tasks: char[] (or String), 1 <= tasks.length <= 10^3, values in 'A'..'Z'
     *   - n: int, 0 <= n <= 100 (cooldown length between same-type tasks)
     *
     * Output:
     *   - A single int: the minimum number of CPU intervals to complete all tasks.
     *
     * Key implicit assumptions I'm calling out:
     *   - We only need the COUNT of intervals, not the actual schedule itself
     *     (though every approach below can be extended to reconstruct one).
     *   - "n other intervals" includes idle slots, not just other tasks — i.e.
     *     idle time also satisfies the cooldown.
     *   - There is exactly one CPU (single-core). No parallel execution.
     */


    /* ============================================================================
     * SECTION 2: CLARIFYING QUESTIONS  (with assumed answers)
     * ============================================================================
     *
     * Q1. Is `tasks` guaranteed non-empty and only uppercase A-Z, per constraints?
     *     A: Yes, per constraints (1 <= length <= 1000, uppercase letters only).
     *        I will still defensively validate null/empty in production code.
     *
     * Q2. Can n be 0? What does that mean operationally?
     *     A: Yes, 0 <= n <= 100. n = 0 means no cooldown at all — answer is
     *        simply tasks.length, since tasks can run back-to-back.
     *
     * Q3. Does "n intervals between same task" mean n intervals must ELAPSE
     *     (i.e., the next same task can run at time t + n + 1), or must the
     *     same task wait until it has been idle-or-other for n intervals?
     *     A: Standard LeetCode semantics: if task A runs at time t, the next
     *        occurrence of A can run no earlier than time t + n + 1. E.g. with
     *        n = 2: A _ _ A is legal (positions 0 and 3), A _ A is not.
     *
     * Q4. Do I need to return the actual schedule (sequence of tasks/idles),
     *     or just the count of intervals?
     *     A: Just the minimum count. I'll mention the schedule is easily
     *        derivable as an extension.
     *
     * Q5. Is there only a single CPU, or could there be multiple cores /
     *     concurrent execution?
     *     A: Single CPU — one task (or idle) per interval, strictly sequential.
     *
     * Q6. Are all 26 letters possible task types, or could the "alphabet" be
     *     larger (e.g., lowercase, digits, multi-char task IDs)?
     *     A: Only uppercase A-Z per constraints, so at most 26 distinct types.
     *        This lets me use a fixed-size array instead of a general hash map.
     *
     * Q7. Should the solution be optimized for time, space, or code clarity
     *     first, given this is an interview setting?
     *     A: I'll present a correctness-first simulation, then optimize to the
     *        best asymptotic and constant-factor solution, explaining the
     *        trade-off at each step — that's what's being evaluated.
     *
     * Q8. Are ties among task frequencies (e.g., two letters both being most
     *     frequent) something I need to handle explicitly?
     *     A: Yes — this is actually the crux of correctness. My formula must
     *        count how many task types share the maximum frequency, not just
     *        identify one of them.
     */


    /* ============================================================================
     * SECTION 3: EXAMPLES & EDGE CASES
     * ============================================================================
     *
     * Example 1 (normal case):
     *   tasks = "AAABBB", n = 2
     *   One optimal schedule: A B idle A B idle A B  -> 8 intervals.
     *   (A and B each need to be 3 apart from their own repeats; interleaving
     *    them with idle slots fills the gaps.)
     *   Expected output: 8
     *
     * Example 2 (edge case — no cooldown):
     *   tasks = "AAABBB", n = 0
     *   No cooldown needed at all, so we just run every task back-to-back:
     *   A A A B B B (or any order) -> 6 intervals.
     *   Expected output: 6  (this shows the "idle formula" must be capped
     *   below by tasks.length — no idle time is ever required when there
     *   are enough OTHER distinct tasks, or when n = 0.)
     *
     * Example 3 (boundary / tie-breaking case — many task types, no idle needed):
     *   tasks = "ABCDE", n = 2
     *   All distinct — plenty of "filler" tasks exist to cover any cooldown,
     *   so no idle time is ever forced: A B C D E -> 5 intervals.
     *   Expected output: 5  (demonstrates that when max frequency = 1, i.e.
     *   nothing repeats, the cooldown constraint is trivially satisfied.)
     *
     * Example 4 (boundary — extreme skew, heavy idling forced):
     *   tasks = "AAAAAAABC" (seven A's, one B, one C), n = 2
     *   A needs 2 slots of "breathing room" after every occurrence except the
     *   last. With only 2 filler tasks (B, C) available, most of that
     *   breathing room must be idle time.
     *   Expected output: 19  (worked out precisely in the Dry Run section).
     */


    /* ============================================================================
     * SECTION 4 & 5: ALL POSSIBLE APPROACHES
     *  (naive -> optimal, annotated with paradigm, complexity, pros/cons, when to use)
     * ============================================================================ */


    /* --------------------------------------------------------------------------
     * APPROACH 1: Brute-Force Simulation via Max-Heap + Cooldown Queue
     * --------------------------------------------------------------------------
     * Core idea:
     *   Simulate the CPU tick by tick. At every interval, greedily run whichever
     *   AVAILABLE task type currently has the highest remaining count (this
     *   greedy choice is safe: running the most frequent task first leaves the
     *   most "room" to interleave everything else before it must repeat).
     *   Tasks that just ran get parked in a cooldown queue with the timestamp
     *   at which they become eligible again.
     *
     * Paradigm: Greedy + Priority Queue (max-heap) simulation, plus hashing
     *   (frequency counting via a fixed-size array standing in for a hash map).
     *
     * Time Complexity: O(T log 26), where T is the total number of intervals
     *   in the final schedule. Since the heap holds at most 26 elements, log 26
     *   is a constant, so effectively O(T) ~= O(N) for this problem's bounds
     *   (T is bounded by the same formula Approach 3 computes directly).
     * Space Complexity: O(26) for the heap + cooldown queue = O(1) relative to N.
     *
     * Pros:
     *   - Directly models the real-world process; easy to reason about and to
     *     extend into actually reconstructing the schedule.
     *   - Provably correct via the exchange-argument greedy justification
     *     (always doing the most-constrained task first never hurts).
     * Cons:
     *   - More code, more edge cases to get right live (heap re-insertion
     *     timing, cooldown queue draining) under interview pressure.
     *   - Slower constant factor than the closed-form formula for large T.
     *
     * When to use: Great as your FIRST correct solution to establish trust and
     *   to set up the reasoning that leads to the optimal formula. Also the
     *   right choice if the interviewer asks you to output the actual schedule.
     * -------------------------------------------------------------------------- */
    public static int leastIntervalBruteForceHeap(char[] tasks, int n) {
        // Frequency count via a fixed-size array (equivalent to hashing on 26 keys).
        int[] frequency = new int[26];
        for (char task : tasks) {
            frequency[task - 'A']++;
        }

        // Max-heap keyed on remaining count so we always schedule the most
        // frequent still-available task type first.
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        for (int count : frequency) {
            if (count > 0) {
                maxHeap.offer(count);
            }
        }

        int elapsedIntervals = 0;
        // Each entry: {remainingCount, intervalAtWhichItReenters}
        Queue<int[]> coolingDown = new LinkedList<>();

        while (!maxHeap.isEmpty() || !coolingDown.isEmpty()) {
            elapsedIntervals++;

            if (!maxHeap.isEmpty()) {
                int remainingAfterThisRun = maxHeap.poll() - 1;
                if (remainingAfterThisRun > 0) {
                    coolingDown.offer(new int[]{remainingAfterThisRun, elapsedIntervals + n});
                }
            }
            // else: nothing is eligible this tick -> CPU is idle (we still counted the interval).

            // Release every task whose cooldown expires exactly at this interval.
            while (!coolingDown.isEmpty() && coolingDown.peek()[1] == elapsedIntervals) {
                maxHeap.offer(coolingDown.poll()[0]);
            }
        }

        return elapsedIntervals;
    }


    /* --------------------------------------------------------------------------
     * APPROACH 2: Sorting-Based Greedy ("Chunking" / Idle-Slot Fill)
     * --------------------------------------------------------------------------
     * Core idea:
     *   Sort the 26 frequency counts descending. Picture laying out
     *   (maxFrequency - 1) full "rows" of width (n + 1), one row per repeat of
     *   the most frequent task, followed by a final partial row. This carves
     *   out (maxFrequency - 1) * n guaranteed idle slots. Then greedily use
     *   every OTHER task type to fill those idle slots instead of leaving them
     *   idle -- each other type can contribute at most (maxFrequency - 1) of
     *   its occurrences to the idle rows (one per row, since it also can't
     *   repeat within the same row without violating some other cooldown).
     *   Whatever idle capacity is left over after filling is unavoidable idle
     *   time.
     *
     * Paradigm: Sorting + Greedy layout reasoning.
     *
     * Time Complexity: O(N) to count + O(26 log 26) to sort, which is O(1)
     *   since 26 is a fixed constant -> overall O(N).
     * Space Complexity: O(26) = O(1) for the frequency/sorted arrays.
     *
     * Pros:
     *   - Very visual/intuitive to explain on a whiteboard ("rows and gaps").
     *   - Same asymptotic complexity as the optimal formula.
     * Cons:
     *   - The sort is unnecessary work: we only ever need the max and the
     *     count of ties at the max, not a full ordering of all 26 counts.
     *   - Slightly more code than the direct formula for the same result.
     *
     * When to use: A good middle ground if you want a visual "gap filling"
     *   narrative but don't want to reason through the max-only formula
     *   directly. In practice, prefer Approach 3 once you see the pattern.
     * -------------------------------------------------------------------------- */
    public static int leastIntervalSortingGreedy(char[] tasks, int n) {
        int[] frequency = new int[26];
        for (char task : tasks) {
            frequency[task - 'A']++;
        }

        // Sort descending so index 0 is the most frequent task type.
        Integer[] sortedFrequency = Arrays.stream(frequency).boxed().toArray(Integer[]::new);
        Arrays.sort(sortedFrequency, Collections.reverseOrder());

        int maxFrequency = sortedFrequency[0];
        // Guaranteed idle slots carved out by the most frequent task's cooldowns.
        int idleSlots = (maxFrequency - 1) * n;

        // Let every other task type fill as much of that idle capacity as it can.
        for (int i = 1; i < 26 && sortedFrequency[i] > 0; i++) {
            idleSlots -= Math.min(sortedFrequency[i], maxFrequency - 1);
        }

        idleSlots = Math.max(idleSlots, 0); // Can't have negative idle time.
        return tasks.length + idleSlots;
    }


    /* --------------------------------------------------------------------------
     * APPROACH 3 (OPTIMAL): Hashing + Closed-Form Math Formula
     * --------------------------------------------------------------------------
     * Core idea:
     *   We don't need the full sorted order of all 26 frequencies -- only two
     *   numbers matter: the maximum frequency (maxFrequency) and how many
     *   distinct task types share that maximum (countOfMaxFrequency).
     *
     *   The most frequent task type forces (maxFrequency - 1) "gaps" of width
     *   (n + 1) between its own occurrences, plus one final slot for its last
     *   occurrence. If MULTIPLE task types tie for the max frequency, each of
     *   them needs one slot in that same final row (they can't help fill each
     *   other's cooldown gaps since they're equally constrained), giving:
     *
     *       formulaBasedLength = (maxFrequency - 1) * (n + 1) + countOfMaxFrequency
     *
     *   This is a LOWER BOUND forced purely by the most-constrained task(s).
     *   However, if there are enough OTHER distinct task types to fill every
     *   gap with real work, no idle time is needed at all, and the true
     *   answer is simply tasks.length. Hence:
     *
     *       answer = max(tasks.length, formulaBasedLength)
     *
     * Paradigm: Greedy correctness argument + Hashing (frequency counting via
     *   fixed-size array in place of a HashMap<Character, Integer>).
     *
     * Time Complexity: O(N) -- one pass to count frequencies, one constant
     *   O(26) pass to find max, one constant O(26) pass to count ties.
     * Space Complexity: O(26) = O(1), independent of N.
     *
     * Pros:
     *   - Optimal asymptotic AND constant factor: no heap, no sort, no queue.
     *   - Short, easy to verify, easy to state as a closed-form proof.
     * Cons:
     *   - The correctness proof (why the "chunking" lower bound is also
     *     achievable) is non-trivial to derive from scratch under pressure --
     *     it's the kind of thing you want to have reasoned through before
     *     the interview, or build up to via Approaches 1 and 2.
     *   - Doesn't directly give you the schedule itself (only the count).
     *
     * When to use: This is the production-quality answer -- optimal in every
     *   dimension, and what you should converge on for the final interview
     *   answer after demonstrating the reasoning behind it.
     * -------------------------------------------------------------------------- */
    public static int leastIntervalOptimal(char[] tasks, int n) {
        int[] frequency = new int[26];
        for (char task : tasks) {
            frequency[task - 'A']++;
        }

        int maxFrequency = 0;
        for (int count : frequency) {
            maxFrequency = Math.max(maxFrequency, count);
        }

        int countOfMaxFrequency = 0;
        for (int count : frequency) {
            if (count == maxFrequency) {
                countOfMaxFrequency++;
            }
        }

        int formulaBasedLength = (maxFrequency - 1) * (n + 1) + countOfMaxFrequency;
        return Math.max(tasks.length, formulaBasedLength);
    }


    /* ============================================================================
     * SECTION 6: PARADIGMS CONSIDERED AND RULED OUT
     * ============================================================================
     *
     * - Two Pointer / Sliding Window: Not applicable. There's no contiguous
     *   subarray/window property being expanded or shrunk -- the problem is
     *   about scheduling a whole multiset of tasks under a global cooldown
     *   constraint, not about a moving range over the input.
     *
     * - Divide and Conquer: Not applicable. There's no clean way to split the
     *   task multiset into independent subproblems that recombine cheaply --
     *   every task type's placement interacts with every other type through
     *   the shared timeline.
     *
     * - Dynamic Programming: Not needed. A DP over (time elapsed, per-type
     *   cooldown state) is theoretically expressible but has an intractable
     *   state space for no benefit, since the greedy "chunking" argument
     *   yields a proven-optimal closed-form answer in O(N). DP would be
     *   strictly worse here and is a common over-engineering trap.
     *
     * - Tree / Graph Traversal: Not applicable. There's no hierarchical or
     *   graph relationship between tasks to traverse.
     *
     * - Binary Search: Not the natural fit. One COULD binary search on the
     *   candidate answer T and check feasibility in O(26) per check, but that
     *   adds a log factor for no gain when a direct O(N) formula exists.
     *
     * - Monotonic Stack / Deque: Not applicable. There's no need to maintain
     *   a monotonic ordering over a positional sequence; the decision is
     *   driven purely by aggregate frequency counts.
     *
     * - Trie / Segment Tree: Not applicable. The alphabet is fixed at 26
     *   symbols, handled trivially with a fixed-size array -- no prefix or
     *   range-query structure is needed.
     */


    /* ============================================================================
     * SECTION 7: APPROACHES COMPARISON TABLE
     * ============================================================================
     *
     * Approach                          | Time         | Space  | Best For                        | Limitations
     * ----------------------------------|--------------|--------|---------------------------------|--------------------------------------------
     * 1. Brute-Force Heap Simulation    | O(T log 26)  | O(26)  | Proving correctness; producing   | Larger constant factor; more code/edge
     *    (Greedy + PQ)                  | ~= O(N)      |        | the actual schedule, not just    | cases to get right live.
     *                                   |              |        | the count.                       |
     * ----------------------------------|--------------|--------|---------------------------------|--------------------------------------------
     * 2. Sorting-Based Greedy           | O(N +        | O(26)  | Whiteboard-friendly "rows and    | Sorting is unnecessary work; we only ever
     *    (Chunking)                     | 26 log 26)   |        | gaps" visualization.             | need the max and its tie count.
     *                                   | ~= O(N)      |        |                                   |
     * ----------------------------------|--------------|--------|---------------------------------|--------------------------------------------
     * 3. Hashing + Math Formula         | O(N)         | O(26)  | Final production answer: optimal | Requires a clear correctness proof for the
     *    (OPTIMAL)                      |              | = O(1) | in time, space, and code size.   | chunking lower bound / achievability.
     */


    /* ============================================================================
     * SECTION 8: RECOMMENDED APPROACH FOR THE INTERVIEW
     * ============================================================================
     *
     * I would present Approach 3 (Hashing + Math Formula) as my FINAL answer,
     * but I would not jump straight to it cold. My interview strategy:
     *
     *   1. State the brute-force simulation (Approach 1) out loud as the
     *      obviously-correct baseline, to show I understand the mechanics of
     *      the cooldown constraint and can reason about greedy correctness
     *      (always run the most-constrained task first).
     *   2. Observe that the simulation's behavior has a predictable SHAPE --
     *      the most frequent task dictates a lower bound on idle time -- and
     *      derive the chunking argument (Approach 2) as the bridge from
     *      "simulate it" to "compute it directly."
     *   3. Recognize that sorting all 26 buckets is overkill -- only the max
     *      and the count of ties at the max matter -- and collapse to the
     *      O(N), O(1)-extra-space formula (Approach 3).
     *
     * This progression demonstrates exactly what interviewers are evaluating:
     * not just landing on the optimal answer, but the reasoning path that
     * gets there, plus the judgment to proactively pitch the optimization
     * before being asked "can you do better?" I'd code Approach 3 as my
     * submitted solution, with Approach 1 sketched verbally/on the whiteboard
     * as justification.
     */


    /* ============================================================================
     * SECTION 9: DEEP DIVE -- PRODUCTION-QUALITY OPTIMAL SOLUTION
     * ============================================================================ */

    /**
     * Computes the minimum number of CPU intervals required to execute all
     * given tasks, honoring a mandatory cooldown of {@code n} intervals
     * between any two executions of the same task type.
     *
     * <p><b>Algorithm:</b> Frequency-count the tasks (fixed 26-slot array,
     * since inputs are restricted to 'A'-'Z'). The task type(s) with the
     * highest frequency dictate a hard lower bound on the schedule length:
     * {@code (maxFrequency - 1) * (n + 1) + countOfMaxFrequency}. If there
     * are enough other distinct task types to fill every cooldown gap with
     * real work, no idle slots are needed at all, so the true answer is the
     * larger of that lower bound and simply {@code tasks.length}.
     *
     * @param tasks array of uppercase task-type characters ('A'-'Z'); must be
     *              non-null and non-empty per problem constraints
     * @param n     mandatory cooldown between repeats of the same task type;
     *              must be non-negative
     * @return the minimum number of CPU intervals (including any forced idle
     *         slots) needed to complete every task
     * @throws IllegalArgumentException if {@code tasks} is null/empty or
     *                                  {@code n} is negative
     */
    public static int leastIntervalProduction(char[] tasks, int n) {
        // --- Defensive validation: fail fast on contract violations. ---
        if (tasks == null || tasks.length == 0) {
            throw new IllegalArgumentException("tasks must be non-null and non-empty");
        }
        if (n < 0) {
            throw new IllegalArgumentException("n (cooldown) must be non-negative");
        }

        // --- Step 1: Frequency count. Fixed-size array stands in for a hash
        //     map since the alphabet is provably limited to 26 uppercase
        //     letters -- this avoids boxing/hashing overhead entirely. ---
        final int ALPHABET_SIZE = 26;
        int[] taskTypeFrequency = new int[ALPHABET_SIZE];
        for (char task : tasks) {
            taskTypeFrequency[task - 'A']++;
        }

        // --- Step 2: Identify the maximum frequency among all task types.
        //     This is the single most-constrained task type -- it dictates
        //     the tightest lower bound on total schedule length. ---
        int maxFrequency = 0;
        for (int frequency : taskTypeFrequency) {
            if (frequency > maxFrequency) {
                maxFrequency = frequency;
            }
        }

        // --- Step 3: Count how many distinct task types are tied at that
        //     maximum frequency. Each tied type needs its own slot in the
        //     final "row" of the schedule, since they're equally
        //     constrained and can't absorb each other's cooldown gaps. ---
        int countOfMaxFrequency = 0;
        for (int frequency : taskTypeFrequency) {
            if (frequency == maxFrequency) {
                countOfMaxFrequency++;
            }
        }

        // --- Step 4: Compute the "chunking" lower bound. (maxFrequency - 1)
        //     full cycles of width (n + 1), plus one final partial row
        //     holding every tied max-frequency task type. ---
        int chunkingLowerBound = (maxFrequency - 1) * (n + 1) + countOfMaxFrequency;

        // --- Step 5: The true answer is never less than simply running
        //     every task once (no idle time is EVER required beyond what's
        //     forced by the most frequent type). ---
        return Math.max(tasks.length, chunkingLowerBound);
    }


    /* ============================================================================
     * SECTION 10: DRY RUN / TRACE (using the optimal solution)
     * ============================================================================
     *
     * Example: tasks = "AAAAAAABC" (A x7, B x1, C x1), n = 2
     *
     * Step 1 -- Frequency count (taskTypeFrequency array, only non-zero shown):
     *     'A' -> 7
     *     'B' -> 1
     *     'C' -> 1
     *   (all other 23 letters remain 0)
     *
     * Step 2 -- Find maxFrequency:
     *     Scan all 26 slots -> maxFrequency = 7  (from 'A')
     *
     * Step 3 -- Count ties at maxFrequency:
     *     Scan all 26 slots for frequency == 7 -> only 'A' matches
     *     countOfMaxFrequency = 1
     *
     * Step 4 -- Compute chunking lower bound:
     *     chunkingLowerBound = (maxFrequency - 1) * (n + 1) + countOfMaxFrequency
     *                        = (7 - 1) * (2 + 1) + 1
     *                        = 6 * 3 + 1
     *                        = 19
     *
     * Step 5 -- Compare against tasks.length:
     *     tasks.length = 9
     *     answer = max(9, 19) = 19
     *
     * Sanity-check via a concrete legal schedule (A B C idle idle repeated):
     *     A B C _ _ A B C _ _ A _ _ A _ _ A _ _ A
     *     positions:  0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18
     *   Every 'A' pair is exactly 3 apart (satisfies n = 2), and total
     *   length is 19, confirming the formula's output.
     *
     * Final trace result: leastIntervalProduction("AAAAAAABC", 2) == 19
     */


    /* ============================================================================
     * SECTION 11: CLOSING SUMMARY
     * ============================================================================
     *
     * - All three approaches are correct and share the same O(N) asymptotic
     *   time complexity for this problem's bounds, but they differ sharply
     *   in constant factor and code complexity:
     *     Approach 1 (heap simulation) is the most "obviously correct" and
     *       the most extensible (it naturally generalizes to reconstructing
     *       the actual schedule), at the cost of more moving parts.
     *     Approach 2 (sorting) is a useful conceptual stepping stone but
     *       does strictly more work (a sort) than necessary.
     *     Approach 3 (math formula) is the leanest: O(N) time, O(1) extra
     *       space, and the fewest lines of code -- the right final answer.
     *
     * - Key assumption baked into the optimal formula: the alphabet is fixed
     *   at 26 uppercase letters. If that assumption changes (see Follow-Ups),
     *   the fixed-size array becomes a HashMap, but the formula's LOGIC is
     *   unchanged.
     *
     * - Known limitation: the optimal formula returns only the interval
     *   COUNT, not a concrete schedule. Reconstructing an actual schedule
     *   requires falling back to something like Approach 1's simulation (or
     *   directly materializing the "chunking" layout from Approach 2).
     */


    /* ============================================================================
     * SECTION 12: FOLLOW-UP QUESTIONS AN INTERVIEWER MIGHT ASK
     * ============================================================================
     *
     * 1. "Can you now also return the actual schedule (not just the count)?"
     *    -> Extend Approach 1: instead of just tracking counts in the heap,
     *       track (taskChar, remainingCount) pairs and append the executed
     *       char (or '.' for idle) to an output list each tick.
     *
     * 2. "What if the task alphabet isn't limited to 26 uppercase letters
     *    (e.g., arbitrary strings as task IDs)?"
     *    -> Swap the fixed-size int[26] array for a HashMap<String, Integer>
     *       frequency count; the max/tie-count/formula logic is unchanged.
     *
     * 3. "What if different task TYPES have different cooldown periods
     *    (not a single global n)?"
     *    -> The clean closed-form formula breaks down because different
     *       types now impose different constraints; this pushes you back
     *       toward the heap-based simulation (Approach 1), now storing a
     *       per-type cooldown alongside each entry.
     *
     * 4. "What if we have multiple CPUs (k-way parallel execution)?"
     *    -> Generalizes to a scheduling problem across k machines; the
     *       single-formula approach no longer directly applies. You'd adapt
     *       the heap simulation to pop up to k tasks per tick (subject to
     *       their individual cooldowns) or model it as a more general
     *       load-balancing / interval-scheduling problem.
     *
     * 5. "Tasks arrive online/in a stream rather than all upfront -- can you
     *    still schedule optimally?"
     *    -> No longer possible to compute a global closed-form answer up
     *       front; you'd need an online/greedy heuristic (e.g., always run
     *       the currently-most-frequent-and-eligible task) which may not be
     *       provably optimal without knowing future arrivals.
     *
     * 6. "n can now be as large as 10^9 (or tasks.length up to 10^7) --
     *    does your solution still hold up?"
     *    -> The O(N) formula approach is unaffected by n's magnitude (n only
     *       appears in an O(1) arithmetic expression), but the heap
     *       simulation (Approach 1) would become far too slow since it
     *       ticks once per interval, T ~ maxFrequency * n -- reinforcing
     *       why the closed-form formula is the right production choice.
     */


    /* ============================================================================
     * SECTION 13: WHAT CANDIDATES TYPICALLY MISS
     * ============================================================================
     *
     * 1. Forgetting the outer max(tasks.length, formulaBasedLength) guard.
     *    Candidates often return the chunking formula directly, which is
     *    WRONG whenever there are enough distinct filler tasks to eliminate
     *    idle time entirely (see Example 3: "ABCDE", n=2 -> formula alone
     *    would need care to not under/over count; the guard is what
     *    guarantees correctness in the "no repeats" regime).
     *
     * 2. Off-by-one in the chunking formula: writing
     *    (maxFrequency) * (n + 1) instead of (maxFrequency - 1) * (n + 1).
     *    The "-1" matters because the LAST occurrence of the max-frequency
     *    task doesn't need a trailing cooldown gap after it.
     *
     * 3. Only tracking ONE task type at the max frequency instead of
     *    COUNTING TIES. If two or more letters share the max frequency
     *    (e.g., Example 1: A and B both appear 3 times), each needs its own
     *    slot in the final row -- missing this undercounts the answer.
     *
     * 4. Reaching for Dynamic Programming or an explicit search over
     *    schedules because the problem "smells" like scheduling/DP. This
     *    problem has a clean greedy/counting solution; over-engineering
     *    with DP wastes interview time and usually doesn't even lead to a
     *    correct or efficient solution given the state-space size.
     */


    /* ============================================================================
     * CROSS-VALIDATION TEST HARNESS
     * ============================================================================
     * Runs all three implementations against a shared set of test cases and
     * asserts they agree with each other and with hand-computed expected
     * values, exactly as I'd sanity-check my solution live in an interview.
     * ============================================================================ */
    public static void main(String[] args) {
        record TestCase(String tasks, int n, int expected) {}

        List<TestCase> testCases = List.of(
                new TestCase("AAABBB", 2, 8),   // Example 1: normal case
                new TestCase("AAABBB", 0, 6),   // Example 2: no cooldown
                new TestCase("ABCDE", 2, 5),    // Example 3: all distinct, no idle forced
                new TestCase("AAAAAAABC", 2, 19), // Example 4: extreme skew, heavy idling
                new TestCase("A", 5, 1),        // single task, large cooldown irrelevant
                new TestCase("AA", 0, 2),       // two identical tasks, zero cooldown
                new TestCase("AA", 1, 3),       // two identical tasks: A _ A
                new TestCase("AAAA", 3, 13)     // (4-1)*(3+1)+1 = 13, tasks.length=4 -> max=13
        );

        int passed = 0;
        for (TestCase testCase : testCases) {
            char[] taskArray = testCase.tasks().toCharArray();

            int resultBruteForce = leastIntervalBruteForceHeap(taskArray, testCase.n());
            int resultSorting = leastIntervalSortingGreedy(taskArray, testCase.n());
            int resultOptimal = leastIntervalOptimal(taskArray, testCase.n());
            int resultProduction = leastIntervalProduction(taskArray, testCase.n());

            boolean allAgree = resultBruteForce == testCase.expected()
                    && resultSorting == testCase.expected()
                    && resultOptimal == testCase.expected()
                    && resultProduction == testCase.expected();

            System.out.printf(
                    "tasks=%-12s n=%-3d expected=%-4d brute=%-4d sorting=%-4d optimal=%-4d production=%-4d -> %s%n",
                    testCase.tasks(), testCase.n(), testCase.expected(),
                    resultBruteForce, resultSorting, resultOptimal, resultProduction,
                    allAgree ? "PASS" : "FAIL"
            );

            if (allAgree) {
                passed++;
            }
        }

        System.out.printf("%n%d / %d test cases passed across all four implementations.%n",
                passed, testCases.size());
    }
}

























































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

/*
 * LeetCode 621: Task Scheduler
 *
 * Given an array of tasks represented by uppercase characters and a
 * cooldown period n, return the minimum number of CPU intervals needed
 * to execute all tasks.
 *
 * Rules:
 * 1. Each interval can execute at most one task.
 * 2. The CPU can execute a task or remain idle.
 * 3. Two occurrences of the same task must have at least n intervals
 *    between their executions.
 *
 * Example:
 * tasks = ['A','A','A','B','B','B'], n = 2
 *
 * One valid optimal schedule:
 *
 * A -> B -> Idle -> A -> B -> Idle -> A -> B
 *
 * Result: 8
 *
 * Why is the cooldown important?
 *
 * If n = 2, after executing A, we need two intervals before executing A again.
 *
 * A -> _ -> _ -> A
 *        2 idle/task intervals
 *
 * Therefore, the minimum distance between consecutive occurrences of
 * the same task is n + 1.
 *
 * Let:
 * N = total number of tasks.
 * K = number of distinct task types (at most 26).
 * F = maximum frequency of any task.
 * C = number of task types having frequency F.
 *
 * We use Java records for immutable task representations and Comparators
 * with method references for readable PriorityQueue ordering.
 */
class Solution {

    // Represents a task type and its remaining execution count.
    private record TaskFrequency(char task, int remaining) {}

    // Represents a task waiting for its cooldown to finish.
    private record CoolingTask(
        char task,
        int remaining,
        int availableAt
    ) {}

    // Max Heap: task with the highest remaining frequency comes first.
    // If frequencies tie, task character provides deterministic ordering.
    private static final Comparator<TaskFrequency> HIGHEST_FREQUENCY_FIRST =
        Comparator.comparingInt(TaskFrequency::remaining)
                  .reversed()
                  .thenComparingInt(TaskFrequency::task);

    // Compare cooldown entries by the time they become available.
    private static final Comparator<CoolingTask> EARLIEST_RELEASE_FIRST =
        Comparator.comparingInt(CoolingTask::availableAt);

    // Build a frequency array for uppercase English letters.
    private static int[] buildFrequencyCounts(char[] tasks) {
        int[] frequencies = new int[26];

        for (char task : tasks) {
            frequencies[task - 'A']++;
        }

        return frequencies;
    }

    // Build a max heap containing one entry per distinct task type.
    private static PriorityQueue<TaskFrequency> buildMaxHeap(
        int[] frequencies
    ) {
        PriorityQueue<TaskFrequency> maxHeap =
            new PriorityQueue<>(HIGHEST_FREQUENCY_FIRST);

        for (int taskCode = 0; taskCode < frequencies.length; taskCode++) {
            if (frequencies[taskCode] > 0) {
                maxHeap.offer(
                    new TaskFrequency(
                        (char) ('A' + taskCode),
                        frequencies[taskCode]
                    )
                );
            }
        }

        return maxHeap;
    }

    // ================================================================
    // APPROACH 1: GREEDY SIMULATION + FREQUENCY SCANNING
    // ================================================================
    /*
     * Intuition:
     *
     * At every time interval, execute the available task with the highest
     * remaining frequency.
     *
     * Why choose the highest frequency?
     *
     * A task with many remaining occurrences is more likely to cause idle
     * intervals in the future.
     *
     * Executing it as early as possible gives its cooldown time to elapse
     * while other tasks are being executed.
     *
     * We maintain:
     *
     * 1. remainingCounts[task]:
     *    Number of executions remaining for each task.
     *
     * 2. nextAvailableTime[task]:
     *    Earliest time when that task can execute again.
     *
     * 3. currentTime:
     *    Current CPU time.
     *
     * At each iteration:
     *
     * 1. Scan all task types.
     * 2. Among available tasks, select the one with the highest frequency.
     * 3. If no task is available, jump directly to the earliest availability
     *    time instead of incrementing time one interval at a time.
     * 4. Execute the selected task.
     * 5. Decrease its remaining frequency.
     * 6. Update its next available time to currentTime + n + 1.
     *
     * Example:
     *
     * tasks = [A,A,A,B,B,B], n = 2
     *
     * Initial frequencies:
     * A = 3, B = 3
     *
     * Time 0:
     * A and B are available.
     * Both have frequency 3. Choose A.
     * Remaining: A=2, B=3.
     * A becomes available again at time 3.
     *
     * Time 1:
     * B is available and has frequency 3.
     * Execute B.
     * Remaining: A=2, B=2.
     * B becomes available again at time 4.
     *
     * Time 2:
     * Neither task is available.
     * Jump directly to time 3.
     *
     * Time 3:
     * Execute A.
     * Remaining: A=1, B=2.
     *
     * Time 4:
     * Execute B.
     *
     * Time 5:
     * Neither task is available.
     * Jump to time 6.
     *
     * Time 6:
     * Execute A.
     *
     * Time 7:
     * Execute B.
     *
     * All tasks are completed.
     * Answer = 8.
     *
     * Why jump instead of incrementing time?
     *
     * If n is very large, incrementing time one by one would waste time
     * processing idle intervals.
     *
     * We can directly jump to the earliest nextAvailableTime among the
     * remaining tasks.
     *
     * Time Complexity:
     *
     * Let:
     * N = total number of tasks.
     * K = number of distinct task types.
     *
     * Every task is executed exactly once.
     * Every execution scans all 26 task types.
     *
     * There can also be at most O(N) idle-time jumps because every jump
     * is followed by at least one task becoming available and executing.
     *
     * Total: O(N * 26) = O(N * K) when considering the distinct task types.
     *
     * Since K <= 26, this is effectively O(N) for this problem.
     *
     * Space Complexity:
     * O(26) for frequency and availability arrays.
     * O(1) auxiliary space because the alphabet size is fixed.
     *
     * When to use:
     * - Good for understanding greedy scheduling.
     * - Good baseline simulation without a PriorityQueue.
     * - Suitable when the number of possible task types is very small.
     *
     * Disadvantage:
     * We scan all task types repeatedly instead of efficiently retrieving
     * the task with the highest frequency.
     */
    public int leastIntervalFrequencyScan(char[] tasks, int cooldown) {
        if (tasks.length == 0) {
            return 0;
        }

        int[] remainingCounts = buildFrequencyCounts(tasks);

        // Earliest time at which each task type can execute again.
        int[] nextAvailableTime = new int[26];

        int remainingTasks = tasks.length;
        int currentTime = 0;

        while (remainingTasks > 0) {
            int selectedTaskCode = -1;

            // Track the earliest time any remaining task becomes available.
            int earliestAvailableTime = Integer.MAX_VALUE;

            // Find the available task with the highest remaining frequency.
            for (int taskCode = 0; taskCode < 26; taskCode++) {
                if (remainingCounts[taskCode] == 0) {
                    continue;
                }

                if (nextAvailableTime[taskCode] <= currentTime) {
                    // This task is available.
                    // Prefer the task with the highest remaining frequency.
                    if (selectedTaskCode == -1 ||
                        remainingCounts[taskCode] >
                        remainingCounts[selectedTaskCode]) {

                        selectedTaskCode = taskCode;
                    }
                } else {
                    // This task is still cooling down.
                    earliestAvailableTime = Math.min(
                        earliestAvailableTime,
                        nextAvailableTime[taskCode]
                    );
                }
            }

            if (selectedTaskCode == -1) {
                // No task can execute right now.
                // Jump directly to the earliest task availability.
                currentTime = earliestAvailableTime;
                continue;
            }

            // Execute the selected task.
            remainingCounts[selectedTaskCode]--;
            remainingTasks--;

            // If executed at time t, the next execution is allowed at t+n+1.
            nextAvailableTime[selectedTaskCode] =
                currentTime + cooldown + 1;

            currentTime++;
        }

        return currentTime;
    }

    // ================================================================
    // APPROACH 2: GREEDY + MAX HEAP + COOLDOWN QUEUE
    // ================================================================
    /*
     * Intuition:
     *
     * This improves Approach 1 by using a Max Heap to retrieve the task
     * having the highest remaining frequency in O(log K).
     *
     * We maintain two collections:
     *
     * 1. availableTasks:
     *    Max Heap containing tasks that can execute now.
     *    Highest remaining frequency comes first.
     *
     * 2. coolingTasks:
     *    Queue containing tasks that are currently cooling down.
     *    Each entry stores the time at which the task becomes available.
     *
     * Why use a Queue for cooling tasks instead of another PriorityQueue?
     *
     * Every task is executed at an increasing currentTime.
     * Its release time is currentTime + cooldown.
     *
     * Therefore, tasks enter the cooldown queue in non-decreasing release
     * time order.
     *
     * An ArrayDeque is sufficient because the earliest release is always
     * at the front.
     *
     * Algorithm:
     *
     * 1. Insert every distinct task type into the Max Heap.
     * 2. At each currentTime, release all tasks whose cooldown has expired.
     * 3. If the Max Heap is empty, jump to the earliest release time.
     * 4. Otherwise, remove the task with the highest remaining frequency.
     * 5. Execute it and decrement its remaining frequency.
     * 6. Increase currentTime.
     * 7. If occurrences remain, put the task into the cooldown queue.
     *
     * Important cooldown calculation:
     *
     * Suppose a task executes at time 5 and cooldown = 2.
     *
     * Schedule:
     * Time 5: A
     * Time 6: B or idle
     * Time 7: C or idle
     * Time 8: A can execute again.
     *
     * After executing A:
     * currentTime becomes 6.
     * availableAt = currentTime + cooldown = 6 + 2 = 8.
     *
     * Therefore, the task is released at time 8.
     *
     * Example:
     *
     * tasks = [A,A,A,B,B,B], cooldown = 2
     *
     * Initially:
     * Max Heap: A(3), B(3)
     * Cooldown Queue: []
     *
     * Time 0:
     * Execute A.
     * A(2) becomes available at time 3.
     * Max Heap: B(3)
     *
     * Time 1:
     * Execute B.
     * B(2) becomes available at time 4.
     * Max Heap: []
     *
     * Time 2:
     * No available tasks.
     * Jump to time 3.
     *
     * Time 3:
     * Release A(2).
     * Execute A.
     * A(1) becomes available at time 6.
     *
     * Time 4:
     * Release B(2).
     * Execute B.
     * B(1) becomes available at time 7.
     *
     * Time 5:
     * No available tasks.
     * Jump to time 6.
     *
     * Time 6:
     * Release A(1).
     * Execute A. A is completed.
     *
     * Time 7:
     * Release B(1).
     * Execute B. B is completed.
     *
     * Total intervals = 8.
     *
     * Time Complexity:
     *
     * Let K be the number of distinct task types and N the number of tasks.
     *
     * Building the initial Max Heap: O(K log K).
     *
     * Each execution:
     * - Poll from Max Heap: O(log K).
     * - Reinsert after cooldown: O(log K).
     * - Add/remove from ArrayDeque: O(1).
     *
     * Every task occurrence is executed exactly once.
     * Therefore, there are O(N) heap operations.
     *
     * Overall: O(N log K).
     *
     * Idle time is skipped directly, so it does not add O(answer) work.
     *
     * Space Complexity:
     * Max Heap contains at most K task types.
     * Cooldown Queue contains at most K task types.
     *
     * Overall: O(K).
     *
     * When to use:
     * - When you want to simulate an actual CPU scheduler.
     * - When you need to construct a valid execution order.
     * - When task types or cooldown behavior may be generalized.
     * - A standard greedy + PriorityQueue interview solution.
     *
     * Advantage:
     * More efficient task selection than frequency scanning.
     * Also demonstrates how to combine a Max Heap with a cooldown Queue.
     */
    public int leastIntervalMaxHeapAndQueue(char[] tasks, int cooldown) {
        if (tasks.length == 0) {
            return 0;
        }

        int[] frequencies = buildFrequencyCounts(tasks);

        // Max Heap: always select the task with the highest remaining count.
        PriorityQueue<TaskFrequency> availableTasks =
            buildMaxHeap(frequencies);

        // Tasks are inserted in non-decreasing release-time order.
        Deque<CoolingTask> coolingTasks = new ArrayDeque<>();

        int currentTime = 0;

        while (!availableTasks.isEmpty() || !coolingTasks.isEmpty()) {

            // Release every task whose cooldown has expired.
            while (!coolingTasks.isEmpty() &&
                   coolingTasks.peekFirst().availableAt() <= currentTime) {

                CoolingTask releasedTask = coolingTasks.removeFirst();

                availableTasks.offer(
                    new TaskFrequency(
                        releasedTask.task(),
                        releasedTask.remaining()
                    )
                );
            }

            if (availableTasks.isEmpty()) {
                // All remaining tasks are cooling down.
                // No reason to simulate each idle interval separately.
                currentTime = coolingTasks.peekFirst().availableAt();
                continue;
            }

            // Choose the task with the highest remaining frequency.
            TaskFrequency selectedTask = availableTasks.poll();

            int remainingCount = selectedTask.remaining() - 1;

            // Execute the task in the current interval.
            currentTime++;

            if (remainingCount > 0) {
                // The task has more occurrences.
                // It can execute again after n complete intervals.
                int nextAvailableTime = currentTime + cooldown;

                coolingTasks.addLast(
                    new CoolingTask(
                        selectedTask.task(),
                        remainingCount,
                        nextAvailableTime
                    )
                );
            }
        }

        return currentTime;
    }

    // ================================================================
    // APPROACH 3: GREEDY + MAX HEAP + CYCLES OF (n+1)
    // ================================================================
    /*
     * Intuition:
     *
     * Instead of simulating individual time intervals and maintaining
     * a cooldown queue, divide the schedule into cycles of length n+1.
     *
     * Why n+1?
     *
     * The same task cannot execute again until n intervals have passed.
     * Therefore, a task executed at the beginning of a cycle cannot
     * execute again within that cycle.
     *
     * During each cycle:
     * - Execute at most n+1 different task types.
     * - Always select the task having the highest remaining frequency.
     * - Temporarily store the executed tasks with remaining occurrences.
     * - Reinsert them into the Max Heap after the cycle ends.
     *
     * Why temporarily store executed tasks?
     *
     * A task cannot execute twice within the same cycle.
     * If we immediately reinsert it into the Max Heap, we might execute
     * the same task again before its cooldown expires.
     *
     * Example:
     *
     * tasks = [A,A,A,B,B,B], n = 2
     *
     * Cycle length = n+1 = 3.
     *
     * CYCLE 1:
     *
     * Max Heap: A(3), B(3)
     *
     * Slot 0: Execute A. Remaining A=2.
     * Slot 1: Execute B. Remaining B=2.
     * Slot 2: No task is available in the heap.
     *
     * Temporary list: A(2), B(2).
     * Reinsert after the cycle.
     *
     * Elapsed time = 3.
     *
     * CYCLE 2:
     *
     * Slot 0: Execute A. Remaining A=1.
     * Slot 1: Execute B. Remaining B=1.
     * Slot 2: Idle.
     *
     * Temporary list: A(1), B(1).
     * Reinsert after the cycle.
     *
     * Elapsed time = 3.
     *
     * CYCLE 3:
     *
     * Slot 0: Execute A. Completed.
     * Slot 1: Execute B. Completed.
     *
     * All tasks are completed.
     *
     * Elapsed time = 2.
     *
     * Total = 3 + 3 + 2 = 8.
     *
     * IMPORTANT OPTIMIZATION:
     *
     * We do not always need to count a complete n+1 cycle.
     *
     * If all tasks finish during the current cycle, there is no reason
     * to count the remaining idle slots.
     *
     * Example:
     * tasks = [A,B,C], n = 5
     *
     * We execute A, B, C and finish.
     * Answer = 3, not 6.
     *
     * Therefore:
     * If tasks remain after the cycle, add n+1.
     * Otherwise, add only the number of tasks executed in that cycle.
     *
     * Time Complexity:
     *
     * Building the Max Heap: O(K log K).
     *
     * Every task occurrence is removed from the heap exactly once.
     * Each removal costs O(log K).
     * Reinserting remaining task counts also costs O(log K).
     *
     * The temporary list holds at most K task types.
     *
     * Overall: O(N log K).
     *
     * Space Complexity:
     * Max Heap: O(K).
     * Temporary list: O(K).
     *
     * Overall: O(K).
     *
     * When to use:
     * - When you want a simple simulation based on fixed cooldown cycles.
     * - When you do not need to maintain explicit release timestamps.
     * - Useful for understanding how the n+1 scheduling frame works.
     *
     * Difference from Approach 2:
     * Approach 2 simulates time and maintains a cooldown queue.
     * Approach 3 processes tasks in batches of n+1 intervals.
     *
     * Both have O(N log K) time and O(K) auxiliary space.
     */
    public int leastIntervalMaxHeapByCycles(char[] tasks, int cooldown) {
        if (tasks.length == 0) {
            return 0;
        }

        int[] frequencies = buildFrequencyCounts(tasks);

        PriorityQueue<TaskFrequency> maxHeap = buildMaxHeap(frequencies);

        int totalIntervals = 0;

        while (!maxHeap.isEmpty()) {

            // Tasks executed in this cycle cannot be selected again
            // until the current cycle has finished.
            List<TaskFrequency> executedTasks = new ArrayList<>();

            int executedInCycle = 0;

            // A complete cycle contains at most n+1 intervals.
            for (int slot = 0;
                 slot <= cooldown && !maxHeap.isEmpty();
                 slot++) {

                TaskFrequency selectedTask = maxHeap.poll();

                int remainingCount = selectedTask.remaining() - 1;

                // Store only tasks that still have occurrences remaining.
                if (remainingCount > 0) {
                    executedTasks.add(
                        new TaskFrequency(
                            selectedTask.task(),
                            remainingCount
                        )
                    );
                }

                executedInCycle++;
            }

            // All tasks from the cycle can become candidates again.
            // Their cooldown has now elapsed.
            maxHeap.addAll(executedTasks);

            if (maxHeap.isEmpty()) {
                // Every task has finished.
                // Do not count unnecessary trailing idle intervals.
                totalIntervals += executedInCycle;
            } else {
                // More tasks remain.
                // The complete n+1 cycle must elapse before a task
                // executed in this cycle can be scheduled again.
                totalIntervals += cooldown + 1;
            }
        }

        return totalIntervals;
    }

    // ================================================================
    // APPROACH 4: MATHEMATICAL FORMULA (OPTIMAL)
    // ================================================================
    /*
     * Intuition:
     *
     * We do not actually need to simulate the schedule.
     *
     * The answer can be derived directly from task frequencies.
     *
     * The key observation:
     *
     * The most frequent task determines how much spacing is required.
     *
     * Suppose:
     * tasks = [A,A,A,A,B,B,C]
     * cooldown = 2
     *
     * Frequencies:
     * A = 4
     * B = 2
     * C = 1
     *
     * A is the most frequent task, appearing 4 times.
     *
     * The four occurrences of A must have at least two intervals
     * between consecutive executions.
     *
     * Therefore, the minimum possible structure is:
     *
     * A -> _ -> _ -> A -> _ -> _ -> A -> _ -> _ -> A
     *
     * There are:
     * maxFrequency - 1 = 3 gaps between consecutive A occurrences.
     *
     * Each gap needs:
     * cooldown = 2 intervals.
     *
     * There are also four occurrences of A.
     *
     * Minimum frame:
     *
     * (maxFrequency - 1) * (cooldown + 1) + 1
     *
     * = (4 - 1) * (2 + 1) + 1
     * = 10
     *
     * We can fill the empty slots with B and C:
     *
     * A -> B -> C -> A -> B -> Idle -> A -> Idle -> Idle -> A
     *
     * Total = 10.
     *
     * But what happens when multiple tasks share the maximum frequency?
     *
     * Example:
     * tasks = [A,A,A,B,B,B]
     * cooldown = 2
     *
     * Frequencies:
     * A = 3
     * B = 3
     *
     * maxFrequency = 3
     * countOfMaxFrequency = 2
     *
     * We need to account for both A and B in the final group.
     *
     * Formula:
     * (maxFrequency - 1) * (cooldown + 1) + countOfMaxFrequency
     *
     * = (3 - 1) * (2 + 1) + 2
     * = 8
     *
     * Schedule:
     * A -> B -> Idle -> A -> B -> Idle -> A -> B
     *
     * Answer = 8.
     *
     * THE FINAL FORMULA:
     *
     * Let:
     * N = total number of tasks.
     * F = maximum frequency of any task.
     * C = number of task types having frequency F.
     * n = cooldown.
     *
     * minimumFrameLength = (F - 1) * (n + 1) + C
     *
     * Answer = max(N, minimumFrameLength)
     *
     * WHY max(N, minimumFrameLength)?
     *
     * Case 1: Not enough tasks to fill the frame.
     *
     * Example:
     * tasks = [A,A,A,B,B,B], n = 2
     *
     * N = 6.
     * Frame length = 8.
     *
     * At least two idle intervals are necessary.
     * Answer = max(6,8) = 8.
     *
     * Case 2: Enough tasks to fill the frame.
     *
     * Example:
     * tasks = [A,A,A,B,B,B,C,D], n = 2
     *
     * N = 8.
     * Frame length = 8.
     *
     * C and D fill the available slots.
     * No idle intervals are necessary.
     * Answer = max(8,8) = 8.
     *
     * Case 3: Many additional tasks.
     *
     * Example:
     * tasks = [A,A,A,B,B,B,C,C,D,D,E,E], n = 2
     *
     * N = 12.
     * Frame length = 8.
     *
     * There are enough tasks to fill every interval.
     * Answer = max(12,8) = 12.
     *
     * WHY IS THIS OPTIMAL?
     *
     * 1. Lower bound:
     *    A task with maximum frequency F must execute F times.
     *    Between its consecutive executions, at least n intervals must pass.
     *    Therefore, the schedule needs at least (F-1)*(n+1) intervals,
     *    with the final group accounting for C equally frequent tasks.
     *
     *    So the answer cannot be smaller than:
     *    (F-1)*(n+1)+C.
     *
     * 2. Total task count:
     *    We obviously need at least N intervals to execute N tasks.
     *
     * 3. Achievability:
     *    Arrange the maximum-frequency tasks into the frame and fill
     *    available gaps with other tasks.
     *    If tasks run out before the frame is filled, the remaining
     *    positions must be idle.
     *    Otherwise, all positions can be filled.
     *
     * Therefore, max(N, frameLength) is both a lower bound and achievable.
     *
     * Time Complexity:
     *
     * 1. Build frequency array:
     *    O(N).
     *
     * 2. Find maximum frequency:
     *    Scan 26 entries: O(26).
     *
     * 3. Count how many tasks have the maximum frequency:
     *    Scan 26 entries: O(26).
     *
     * Overall: O(N + 26) = O(N).
     *
     * Space Complexity:
     * O(26) for the frequency array.
     * Since the alphabet size is fixed, this is O(1) auxiliary space.
     *
     * When to use:
     * - BEST APPROACH for LeetCode 621.
     * - When only the minimum number of intervals is required.
     * - When we do not need to construct the actual task execution order.
     * - When the input has fixed task types and uniform cooldown.
     *
     * Advantage:
     * No simulation, no sorting, no heap and no idle-time processing.
     * It achieves O(N) time and O(1) auxiliary space.
     */
    public int leastIntervalMath(char[] tasks, int cooldown) {
        if (tasks.length == 0) {
            return 0;
        }

        int[] frequencies = buildFrequencyCounts(tasks);

        int maximumFrequency = 0;

        // Find the maximum frequency among all task types.
        for (int frequency : frequencies) {
            maximumFrequency = Math.max(maximumFrequency, frequency);
        }

        int countOfMaximumFrequency = 0;

        // Count how many task types have this maximum frequency.
        for (int frequency : frequencies) {
            if (frequency == maximumFrequency) {
                countOfMaximumFrequency++;
            }
        }

        // Minimum frame required to separate the most frequent tasks.
        // Use long for intermediate arithmetic to avoid integer overflow.
        long minimumFrameLength =
            (long) (maximumFrequency - 1) * (cooldown + 1)
            + countOfMaximumFrequency;

        // Either the frame requires idle intervals, or the remaining tasks
        // are sufficient to fill the entire schedule.
        return (int) Math.max(
            (long) tasks.length,
            minimumFrameLength
        );
    }

    // ================================================================
    // LEETCODE SUBMISSION METHOD
    // ================================================================
    /*
     * The problem only asks for the minimum number of intervals.
     *
     * We do not need to construct the actual execution sequence.
     * Therefore, the mathematical formula is the best solution.
     */
    public int leastInterval(char[] tasks, int n) {
        return leastIntervalMath(tasks, n);
    }

    // ================================================================
    // APPROACH COMPARISON
    // ================================================================
    /*
     * Let:
     * N = total number of tasks.
     * K = number of distinct task types (K <= 26).
     * F = maximum frequency.
     *
     * +------------------------------+------------------+----------------+
     * | Approach                     | Time             | Auxiliary Space|
     * +------------------------------+------------------+----------------+
     * | Greedy Frequency Scanning    | O(N*K)           | O(K)           |
     * | Max Heap + Cooldown Queue    | O(N log K)       | O(K)           |
     * | Max Heap + Cycles            | O(N log K)       | O(K)           |
     * | Mathematical Formula         | O(N + K)         | O(K)           |
     * +------------------------------+------------------+----------------+
     *
     * Since K <= 26, the mathematical solution is effectively:
     * Time: O(N)
     * Auxiliary Space: O(1)
     *
     * WHICH APPROACH SHOULD YOU USE?
     *
     * 1. GREEDY FREQUENCY SCANNING:
     *    Best for understanding the scheduling decision.
     *    At each time, choose the available task with the highest frequency.
     *    Useful when the task alphabet is very small.
     *
     * 2. MAX HEAP + COOLDOWN QUEUE:
     *    Best when you want to simulate actual scheduling.
     *    Efficiently selects available tasks and tracks cooldown release times.
     *    Useful when you need to construct a valid execution order.
     *
     * 3. MAX HEAP + CYCLES:
     *    A cleaner simulation when cooldown periods naturally divide
     *    execution into groups of n+1 intervals.
     *    Avoids maintaining explicit cooldown timestamps.
     *
     * 4. MATHEMATICAL FORMULA:
     *    BEST FOR THE ACTUAL PROBLEM.
     *    Requires only task frequencies.
     *    No simulation or PriorityQueue is needed.
     *    O(N) time and O(1) auxiliary space.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * First explain the greedy idea:
     * "Always execute the available task with the highest remaining frequency."
     *
     * Then show the Max Heap simulation.
     * This demonstrates your ability to model scheduling with a PriorityQueue.
     *
     * Finally derive the frequency formula:
     * "The most frequent task determines the minimum required spacing.
     * We calculate the minimum frame length and compare it with the total
     * number of tasks."
     *
     * KEY PATTERNS TO REMEMBER:
     *
     * Task Scheduler:
     *    Frequency Counting + Greedy + Max Heap / Mathematics.
     *
     * Reorganize String:
     *    Frequency Counting + Max Heap + Greedy.
     *
     * Rearrange String k Distance Apart:
     *    Frequency Counting + Max Heap + Cooldown Queue.
     *
     * Distant Barcodes:
     *    Frequency Counting + Max Heap + Greedy.
     *
     * These problems share the core idea:
     * Schedule the most frequent remaining element first so that its
     * required separation time can be satisfied while other elements
     * are being processed.
     */
}

