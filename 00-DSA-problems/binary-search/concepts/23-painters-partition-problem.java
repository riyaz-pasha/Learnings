/*
 * Problem Statement: Given an array/list of length ‘N’, where the array/list
 * represents the boards and each element of the given array/list represents the
 * length of each board. Some ‘K’ numbers of painters are available to paint
 * these boards. Consider that each unit of a board takes 1 unit of time to
 * paint. You are supposed to return the area of the minimum time to get this
 * job done of painting all the ‘N’ boards under the constraint that any painter
 * will only paint the continuous sections of boards.
 * 
 * Example 1:
 * Input Format: N = 4, boards[] = {5, 5, 5, 5}, k = 2
 * Result: 10
 * Explanation: We can divide the boards into 2 equal-sized partitions, so each
 * painter gets 10 units of the board and the total time taken is 10.
 * 
 * Example 2:
 * Input Format: N = 4, boards[] = {10, 20, 30, 40}, k = 2
 * Result: 60
 * Explanation: We can divide the first 3 boards for one painter and the last
 * board for the second painter.
 */

import java.util.Collections;
import java.util.List;

class PaintersPartitionProblem {

    public int findLargestMinDistance(List<Integer> boards, int numberOfPainters) {
        if (numberOfPainters > boards.size()) {
            return -1;
        }

        int low = Collections.max(boards);
        int high = boards.stream().mapToInt(Integer::intValue).sum();

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int paintersNeeded = this.getPainterNeededCount(boards, mid);
            if (paintersNeeded > numberOfPainters) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return low;
    }

    private int getPainterNeededCount(List<Integer> boards, int maxTime) {
        int paintersNeeded = 1;
        long timeTakenByThePainter = 0;
        for (int boardLen : boards) {
            if (timeTakenByThePainter + boardLen <= maxTime) {
                timeTakenByThePainter += boardLen;
            } else {
                paintersNeeded++;
                timeTakenByThePainter = boardLen;
            }
        }
        return paintersNeeded;
    }

}














































class PainterPartition {

    /**
     * Problem:
     * Given boards[] where boards[i] = length/time of board i.
     * We have k painters.
     *
     * Rules:
     * - Each painter paints contiguous boards only.
     * - A board cannot be split between painters.
     *
     * Goal:
     * Minimize the maximum time taken by any painter.
     *
     * Example:
     * boards = [10, 20, 30, 40], k = 2
     *
     * Best partition:
     *   Painter1: [10,20,30] -> 60
     *   Painter2: [40]       -> 40
     *
     * Answer = 60
     *
     * ---------------------------------------------------------
     * Why Binary Search on Answer?
     *
     * We want the MINIMUM possible maxTime.
     *
     * If a maxTime = X is feasible (we can paint with k painters),
     * then any larger maxTime (X+1, X+2, ...) is also feasible.
     *
     * Feasibility is monotonic:
     *   false false false true true true ...
     *
     * So we binary search for the smallest feasible maxTime.
     *
     * ---------------------------------------------------------
     * Search Space:
     * low  = max(boards)  (a painter must at least paint the largest board)
     * high = sum(boards)  (one painter paints everything)
     *
     * Time Complexity:
     *   O(n log(sum(boards)))
     *
     * Space Complexity:
     *   O(1)
     */
    public int findMinTime(int[] boards, int k) {

        int low = 0;   // minimum possible answer
        int high = 0;  // maximum possible answer

        // Compute search boundaries
        for (int board : boards) {
            low = Math.max(low, board); // cannot be less than largest board
            high += board;              // one painter paints everything
        }

        int result = -1;

        // Binary search for FIRST feasible maxTime
        while (low <= high) {

            int mid = low + (high - low) / 2;

            // Can we paint all boards with maxTime = mid?
            if (isPossible(boards, k, mid)) {

                // mid works, store as candidate answer
                result = mid;

                // try smaller maxTime (minimize answer)
                high = mid - 1;
            } else {

                // mid does not work, need more allowed time
                low = mid + 1;
            }
        }

        return result;
    }

    /**
     * Feasibility Check:
     * Can we paint all boards using <= k painters such that
     * no painter paints more than maxTime?
     *
     * Greedy Approach:
     * - Assign boards in order to current painter.
     * - If adding a board exceeds maxTime, assign it to next painter.
     *
     * This greedy strategy uses the minimum number of painters
     * possible for the given maxTime.
     *
     * Example:
     * boards = [10,20,30,40], maxTime = 50
     *
     * Painter1: 10+20 = 30
     * add 30 -> would be 60 > 50 => new painter
     * Painter2: 30
     * add 40 -> would be 70 > 50 => new painter
     * Painter3: 40
     *
     * painters needed = 3
     *
     * If k=2 => NOT possible.
     *
     * Time Complexity: O(n)
     */
    public boolean isPossible(int[] boards, int k, int maxTime) {

        int painterCount = 1; // start with first painter
        int currentTime = 0;  // time assigned to current painter

        for (int board : boards) {

            // If a single board itself is bigger than maxTime,
            // then it is impossible to assign.
            if (board > maxTime) {
                return false;
            }

            // If current painter cannot take this board, assign to next painter
            if (currentTime + board > maxTime) {
                painterCount++;
                currentTime = board; // new painter starts with this board

                // If painters exceed k, not feasible
                if (painterCount > k) {
                    return false;
                }
            } else {
                // assign board to current painter
                currentTime += board;
            }
        }

        return true;
    }
}


/*
 * Time Complexity: O(N * log(sum(arr[])-max(arr[])+1)), where N = size of the
 * array, sum(arr[]) = sum of all array elements, max(arr[]) = maximum of all
 * array elements.
 * Reason: We are applying binary search on [max(arr[]), sum(arr[])]. Inside the
 * loop, we are calling the countPainters() function for the value of ‘mid’.
 * Now, inside the countPainters() function, we are using a loop that runs for N
 * times.
 * 
 * Space Complexity: O(1) as we are not using any extra space to solve this
 * problem.
 */









































import java.util.Arrays;
import java.util.Random;

/**
 * ============================================================================
 * PAINTER'S PARTITION PROBLEM — BINARY SEARCH ON THE ANSWER
 * ============================================================================
 *
 * Problem:
 * --------
 * We are given an array boards[], where boards[i] is the time/length required
 * to paint board i, and an integer k representing the number of painters.
 *
 * Rules:
 * 1. Every board must be painted completely by exactly one painter.
 * 2. A board cannot be split between painters.
 * 3. Each painter must receive a contiguous sequence of boards.
 * 4. All painters work in parallel, so the total completion time is the
 *    maximum time assigned to any one painter.
 *
 * Goal:
 * Minimize the maximum time assigned to any painter.
 *
 * Return:
 * The minimum possible maximum painting time, or -1 if the allocation is
 * impossible (for example, when k > boards.length, because every painter must
 * receive at least one board).
 *
 * Assumption used by the greedy algorithm:
 * Board times are non-negative. The usual problem constraints make them
 * positive. The implementation rejects negative values because the greedy
 * feasibility argument and the bounds rely on non-negative board times.
 *
 * Example:
 * boards = [10, 20, 30, 40], k = 2
 *
 * One optimal allocation:
 * Painter 1: [10, 20, 30] -> 60
 * Painter 2: [40]         -> 40
 *
 * Completion time = max(60, 40) = 60.
 * Answer = 60.
 *
 * ============================================================================
 * APPROACH 1: BRUTE FORCE — LINEAR SEARCH OVER THE ANSWER
 * ============================================================================
 *
 * The answer is a maximum time limit X. What are its possible values?
 *
 * LOW  = max(boards)
 *        At least one painter must paint the largest individual board. Hence,
 *        no valid maximum time can be smaller than the largest board.
 *
 * HIGH = sum(boards)
 *        In the extreme case, one painter paints every board. Therefore, the
 *        total sum is always a sufficient upper bound when k >= 1.
 *
 * Brute-force idea:
 * 1. Try every candidate maximum time X from LOW to HIGH.
 * 2. For each X, greedily calculate the minimum number of painters needed.
 * 3. If that number is <= k, X is feasible.
 * 4. Return the first feasible X, because candidates are tested in increasing
 *    order and we want the minimum feasible maximum time.
 *
 * Time complexity:
 *   Let n = number of boards and S = sum(boards).
 *   Finding min/max bounds takes O(n).
 *   There are at most (S - max(boards) + 1) candidate times. Each feasibility
 *   check takes O(n).
 *   Total: O(n * (S - max(boards) + 1)), commonly simplified to O(n * S).
 *
 * Space complexity: O(1) auxiliary space.
 *
 * This is useful for understanding and testing, but can be too slow when S is
 * large.
 *
 * ============================================================================
 * APPROACH 2: BINARY SEARCH ON THE ANSWER — OPTIMAL
 * ============================================================================
 *
 * Instead of trying every possible time one by one, exploit monotonicity.
 *
 * Define:
 *   feasible(X) = Can we paint all boards using at most k painters, while
 *                 assigning no painter more than X total time?
 *
 * Monotonicity:
 * - If X is feasible, every larger limit is also feasible. A larger limit
 *   never makes an existing allocation invalid.
 * - If X is not feasible, every smaller limit is also not feasible.
 *
 * Therefore the answer space has this shape:
 *   X:          small -------------------------------> large
 *   feasible:   false false false true true true true
 *                                  ^
 *                           first feasible X
 *
 * We need the FIRST TRUE position, so use the standard binary-search pattern:
 *
 * if (feasible(mid)) {
 *     result = mid;       // mid works; remember it
 *     high = mid - 1;      // search for a smaller feasible time
 * } else {
 *     low = mid + 1;       // mid is too small; search larger times
 * }
 *
 * Why these bounds?
 * LOW  = max(boards): a single board cannot be split, so some painter must
 *        take at least the largest board's time.
 * HIGH = sum(boards): one painter can paint all boards, so this is feasible
 *        for any valid k >= 1.
 *
 * Why keep an explicit result variable?
 * HIGH is known to be feasible before the search starts. We initialize
 * result = high, then update it every time we find a feasible mid. This makes
 * the best valid answer explicit and avoids relying on a post-loop pointer
 * interpretation.
 *
 * Time complexity:
 *   Finding LOW and HIGH: O(n).
 *   Binary-search iterations: O(log(S - max(boards) + 1)), at most O(log S).
 *   Each feasibility check: O(n).
 *   Total: O(n log S).
 *
 * Space complexity: O(1) auxiliary space.
 *
 * ============================================================================
 * WHY DOES THE GREEDY FEASIBILITY CHECK WORK?
 * ============================================================================
 *
 * For a fixed maximum time X:
 * - Start with the first painter.
 * - Give that painter the longest consecutive sequence of remaining boards
 *   whose total time does not exceed X.
 * - When the next board would exceed X, start the next painter with that board.
 * - Continue until all boards are assigned.
 *
 * This greedy procedure uses the MINIMUM number of painters for the chosen X.
 *
 * Intuition / exchange argument:
 * Consider any valid allocation under limit X. Its first painter must receive
 * a prefix of the array. Greedy gives the first painter the longest prefix that
 * fits under X, so greedy's first painter cannot finish earlier in the array
 * than the first painter in any other valid allocation. Applying the same
 * reasoning to the remaining suffix shows that greedy never needs more
 * painters than another valid allocation. Thus, if greedy needs more than k
 * painters, no allocation can fit within k painters; if greedy needs at most
 * k, an allocation within the limit exists.
 *
 * EARLY EXIT:
 * Once the greedy scan needs more than k painters, return false immediately.
 * Each later board can only keep the painter count the same or increase it;
 * it can never reduce the number already required.
 *
 * ============================================================================
 * IMPORTANT: EXACTLY k PAINTERS VS. AT MOST k PAINTERS
 * ============================================================================
 *
 * The problem asks for exactly k non-empty painter groups, but the feasibility
 * function checks whether at most k painters are needed. Why is that okay?
 *
 * When 1 <= k <= n and board times are non-negative:
 * - Suppose greedy uses p painters, where p <= k.
 * - If p < k, at least one painter must have at least two boards. Otherwise,
 *   p painters would hold exactly p boards, contradicting p < k <= n.
 * - Split one painter's contiguous group into two non-empty contiguous groups.
 *   This preserves board order, does not split a board, and cannot increase
 *   either group's time because all board times are non-negative.
 * - Repeat until there are exactly k non-empty groups.
 *
 * Therefore, an allocation using at most k painters can be refined into one
 * using exactly k painters without increasing the maximum time.
 *
 * This equivalence would need reconsideration if negative board times were
 * allowed or if k > n.
 *
 * ============================================================================
 * DRY RUN: boards = [10, 20, 30, 40], k = 2
 * ============================================================================
 *
 * LOW = max(boards) = 40
 * HIGH = sum(boards) = 100
 * result = 100
 *
 * Iteration 1: low=40, high=100, mid=70
 *   Painter 1: 10 + 20 + 30 = 60; adding 40 would exceed 70.
 *   Painter 2: 40.
 *   Painters needed = 2. Feasible.
 *   result=70, high=69.
 *
 * Iteration 2: low=40, high=69, mid=54
 *   Painter 1: 10 + 20 = 30; adding 30 would exceed 54.
 *   Painter 2: 30; adding 40 would exceed 54.
 *   Painter 3: 40.
 *   Painters needed = 3 > 2. Not feasible.
 *   low=55.
 *
 * Iteration 3: low=55, high=69, mid=62
 *   Painter 1: 10 + 20 + 30 = 60.
 *   Painter 2: 40.
 *   Painters needed = 2. Feasible.
 *   result=62, high=61.
 *
 * Iteration 4: low=55, high=61, mid=58
 *   Painter 1: 10 + 20 = 30.
 *   Painter 2: 30; adding 40 would exceed 58.
 *   Painter 3: 40.
 *   Painters needed = 3 > 2. Not feasible.
 *   low=59.
 *
 * Iteration 5: low=59, high=61, mid=60
 *   Painter 1: 10 + 20 + 30 = 60.
 *   Painter 2: 40.
 *   Painters needed = 2. Feasible.
 *   result=60, high=59.
 *
 * Now low=59 > high=59? No: low=59 and high=59, so one final iteration:
 * mid=59. Greedy needs 3 painters, so low becomes 60.
 * Then low=60 > high=59 and the loop ends. result=60.
 *
 * Answer = 60.
 *
 * Note: The loop trace above uses the same inclusive [low, high] template as
 * the implementation. The final single-candidate check at 59 is important: it
 * proves that 59 is infeasible and 60 is the first feasible value.
 *
 * ============================================================================
 * RELATED PROBLEMS / SAME CORE PATTERN
 * ============================================================================
 * 1. Book Allocation Problem
 * 2. Capacity To Ship Packages Within D Days
 * 3. Split Array Largest Sum (LeetCode 410)
 *
 * All use:
 * - Search over a numeric answer (a maximum allowed load/time/sum).
 * - A greedy O(n) feasibility check.
 * - Monotonic feasibility and first-true binary search.
 *
 * ============================================================================
 */
public class PainterPartition {

    /**
     * Describes one test input. Records are available in Java 16+.
     */
    public record TestCase(int[] boards, int painters, long expected) {}

    // ------------------------------------------------------------------------
    // APPROACH 1: BRUTE FORCE / LINEAR SEARCH
    // ------------------------------------------------------------------------

    /**
     * Tries every possible maximum painting time in increasing order.
     *
     * @return minimum possible maximum time, or -1 if allocation is impossible
     *
     * Time:  O(n * (sum - max + 1)) = O(n * S) in the usual simplified form.
     * Space: O(1) auxiliary space.
     */
    public static long findMinTimeBruteForce(int[] boards, int k) {
        validateInput(boards, k);

        if (k > boards.length) {
            return -1L;
        }

        long low = 0L;
        long high = 0L;

        // Compute the tightest possible lower and upper bounds.
        for (int board : boards) {
            low = Math.max(low, board);
            high += board;
        }

        // Try candidate maximum times in ascending order.
        for (long candidateTime = low; candidateTime <= high; candidateTime++) {
            if (isPossible(boards, k, candidateTime)) {
                // First feasible candidate is necessarily the minimum answer.
                return candidateTime;
            }
        }

        // high is always feasible for valid k, so this line is defensive only.
        return -1L;
    }

    // ------------------------------------------------------------------------
    // APPROACH 2: BINARY SEARCH ON ANSWER (OPTIMAL, EXPLICIT RESULT)
    // ------------------------------------------------------------------------

    /**
     * Finds the minimum possible maximum painting time using binary search.
     *
     * IMPORTANT: This version deliberately keeps an explicit result variable.
     *
     * @return minimum possible maximum time, or -1 if k > boards.length
     *
     * Time:  O(n * log(S - max + 1)) = O(n log S).
     * Space: O(1) auxiliary space.
     */
    public static long findMinTimeBinarySearch(int[] boards, int k) {
        validateInput(boards, k);

        // Every painter must receive at least one board.
        if (k > boards.length) {
            return -1L;
        }

        long low = 0L;   // Will become max(boards).
        long high = 0L;  // Will become sum(boards).

        for (int board : boards) {
            low = Math.max(low, board);
            high += board;
        }

        // HIGH is guaranteed feasible: one painter can paint all boards.
        // Keep the best feasible answer found so far explicitly.
        long result = high;

        // Find the FIRST feasible maximum time.
        while (low <= high) {
            // Overflow-safe midpoint calculation.
            long mid = low + (high - low) / 2;

            if (isPossible(boards, k, mid)) {
                // mid is feasible. Record it as our current best answer.
                result = mid;

                // We want the MINIMUM feasible time, so search left.
                // mid itself has already been saved; it can be excluded.
                high = mid - 1;
            } else {
                // mid is too small: even the minimum-painter greedy allocation
                // needs more than k painters. Search larger allowed times.
                low = mid + 1;
            }
        }

        // result contains the smallest feasible candidate encountered.
        return result;
    }

    // ------------------------------------------------------------------------
    // SHARED GREEDY FEASIBILITY CHECK
    // ------------------------------------------------------------------------

    /**
     * Can we paint all boards using at most k painters if no painter may
     * receive more than maxTime total work?
     *
     * Greedy rule:
     * Keep assigning consecutive boards to the current painter for as long as
     * the next board fits. When it does not fit, start the next painter.
     *
     * @return true if the minimum required painter count is <= k
     *
     * Time:  O(n), because every board is visited once.
     * Space: O(1), because only a few counters are maintained.
     */
    private static boolean isPossible(int[] boards, int k, long maxTime) {
        int paintersUsed = 1;
        long currentPainterTime = 0L;

        for (int board : boards) {
            // Defensive check: a board cannot be divided between painters.
            if (board > maxTime) {
                return false;
            }

            // Can this board be appended to the current painter's contiguous
            // group without crossing the allowed maximum time?
            if (currentPainterTime + board <= maxTime) {
                currentPainterTime += board;
            } else {
                // It does not fit. Start the next painter with this board.
                paintersUsed++;
                currentPainterTime = board;

                // We already need too many painters. Later boards cannot make
                // the number of painters decrease, so stop immediately.
                if (paintersUsed > k) {
                    return false;
                }
            }
        }

        return true;
    }

    // ------------------------------------------------------------------------
    // OPTIONAL: RETURN THE GREEDY ALLOCATION FOR LEARNING / DRY RUNS
    // ------------------------------------------------------------------------

    /**
     * Prints the greedy contiguous groups for a supplied maximum time.
     * This is only a demonstration helper; the binary-search solution does
     * not need to construct or store the groups.
     *
     * Time: O(n). Space: O(1) auxiliary space (prints groups as it scans).
     */
    public static void printGreedyAllocation(int[] boards, long maxTime) {
        if (boards == null || boards.length == 0) {
            System.out.println("No boards to allocate.");
            return;
        }

        int painterNumber = 1;
        long currentPainterTime = 0L;
        StringBuilder currentGroup = new StringBuilder("[");

        for (int i = 0; i < boards.length; i++) {
            int board = boards[i];

            if (board > maxTime) {
                System.out.println("Impossible: board " + board + " exceeds maxTime " + maxTime);
                return;
            }

            if (currentPainterTime + board > maxTime) {
                currentGroup.append("]");
                System.out.println("Painter " + painterNumber + ": " + currentGroup
                        + " -> " + currentPainterTime);

                painterNumber++;
                currentPainterTime = 0L;
                currentGroup = new StringBuilder("[");
            }

            if (currentGroup.length() > 1) {
                currentGroup.append(", ");
            }
            currentGroup.append(board);
            currentPainterTime += board;
        }

        currentGroup.append("]");
        System.out.println("Painter " + painterNumber + ": " + currentGroup
                + " -> " + currentPainterTime);
    }

    // ------------------------------------------------------------------------
    // INPUT VALIDATION
    // ------------------------------------------------------------------------

    /**
     * The standard Painter's Partition problem uses positive board lengths.
     * This implementation permits zero as well, but rejects negative values.
     * Negative values would invalidate the greedy and monotonicity reasoning.
     */
    private static void validateInput(int[] boards, int k) {
        if (boards == null || boards.length == 0) {
            throw new IllegalArgumentException("boards must be non-null and non-empty");
        }
        if (k < 1) {
            throw new IllegalArgumentException("k must be at least 1");
        }
        for (int board : boards) {
            if (board < 0) {
                throw new IllegalArgumentException("Board times must be non-negative");
            }
        }
    }

    // ------------------------------------------------------------------------
    // TESTING: EXAMPLES, EDGE CASES, AND RANDOMIZED CROSS-CHECKS
    // ------------------------------------------------------------------------

    public static void main(String[] args) {
        TestCase[] testCases = {
                // Main example: [10,20,30] | [40] -> max(60,40) = 60.
                new TestCase(new int[]{10, 20, 30, 40}, 2, 60L),

                // One painter paints all boards.
                new TestCase(new int[]{10, 20, 30, 40}, 1, 100L),

                // One painter per board: the answer is the largest board.
                new TestCase(new int[]{10, 20, 30, 40}, 4, 40L),

                // More painters than boards is impossible.
                new TestCase(new int[]{10, 20, 30}, 4, -1L),

                // Single board and single painter.
                new TestCase(new int[]{75}, 1, 75L),

                // Zero-valued boards are supported by this implementation.
                new TestCase(new int[]{0, 0, 0}, 2, 0L),

                // Sum exceeds Integer.MAX_VALUE; long arithmetic is required.
                new TestCase(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, 1,
                        2L * Integer.MAX_VALUE)
        };

        System.out.println("--- Example and Boundary Tests ---");
        for (int i = 0; i < testCases.length; i++) {
            TestCase test = testCases[i];
            long bruteForce = findMinTimeBruteForce(test.boards(), test.painters());
            long binarySearch = findMinTimeBinarySearch(test.boards(), test.painters());

            boolean passed = bruteForce == test.expected()
                    && binarySearch == test.expected();

            System.out.printf(
                    "Test %d | boards=%-30s | k=%d | expected=%d | brute=%d | binary=%d | %s%n",
                    i + 1,
                    Arrays.toString(test.boards()),
                    test.painters(),
                    test.expected(),
                    bruteForce,
                    binarySearch,
                    passed ? "PASS" : "FAIL"
            );

            if (!passed) {
                throw new AssertionError("Example test failed at index " + i);
            }
        }

        // Randomized comparison: brute force acts as a correctness oracle for
        // small arrays, and binary search must return the same answer.
        System.out.println("\n--- Randomized Cross-Checks ---");
        Random random = new Random(42);
        int trials = 2_000;

        for (int trial = 0; trial < trials; trial++) {
            int n = 1 + random.nextInt(8);
            int[] boards = new int[n];

            for (int i = 0; i < n; i++) {
                boards[i] = random.nextInt(21); // values from 0 through 20
            }

            int k = 1 + random.nextInt(n); // keep k valid for an allocation

            long bruteForce = findMinTimeBruteForce(boards, k);
            long binarySearch = findMinTimeBinarySearch(boards, k);

            if (bruteForce != binarySearch) {
                throw new AssertionError(
                        "Mismatch at trial " + trial
                                + ", boards=" + Arrays.toString(boards)
                                + ", k=" + k
                                + ", bruteForce=" + bruteForce
                                + ", binarySearch=" + binarySearch
                );
            }
        }

        System.out.println("All " + trials + " randomized cross-checks passed.");

        System.out.println("\n--- Greedy Allocation Example: maxTime = 60 ---");
        printGreedyAllocation(new int[]{10, 20, 30, 40}, 60L);
    }
}

