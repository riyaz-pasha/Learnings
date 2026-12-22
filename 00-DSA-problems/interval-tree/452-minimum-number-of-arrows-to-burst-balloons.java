import java.util.*;
/*
 * There are some spherical balloons taped onto a flat wall that represents the
 * XY-plane. The balloons are represented as a 2D integer array points where
 * points[i] = [xstart, xend] denotes a balloon whose horizontal diameter
 * stretches between xstart and xend. You do not know the exact y-coordinates of
 * the balloons.
 * 
 * Arrows can be shot up directly vertically (in the positive y-direction) from
 * different points along the x-axis. A balloon with xstart and xend is burst by
 * an arrow shot at x if xstart <= x <= xend. There is no limit to the number of
 * arrows that can be shot. A shot arrow keeps traveling up infinitely, bursting
 * any balloons in its path.
 * 
 * Given the array points, return the minimum number of arrows that must be shot
 * to burst all balloons.
 * 
 * Example 1:
 * Input: points = [[10,16],[2,8],[1,6],[7,12]]
 * Output: 2
 * Explanation: The balloons can be burst by 2 arrows:
 * - Shoot an arrow at x = 6, bursting the balloons [2,8] and [1,6].
 * - Shoot an arrow at x = 11, bursting the balloons [10,16] and [7,12].
 * 
 * Example 2:
 * Input: points = [[1,2],[3,4],[5,6],[7,8]]
 * Output: 4
 * Explanation: One arrow needs to be shot for each balloon for a total of 4
 * arrows.
 * 
 * Example 3:
 * Input: points = [[1,2],[2,3],[3,4],[4,5]]
 * Output: 2
 * Explanation: The balloons can be burst by 2 arrows:
 * - Shoot an arrow at x = 2, bursting the balloons [1,2] and [2,3].
 * - Shoot an arrow at x = 4, bursting the balloons [3,4] and [4,5].
 */

class Solution {

    /**
     * Approach 1: Greedy Algorithm with Sorting by End Points
     * Time Complexity: O(n log n) - due to sorting
     * Space Complexity: O(1) - only using constant extra space
     */
    public int findMinArrowShots(int[][] points) {
        if (points == null || points.length == 0) {
            return 0;
        }

        // Sort balloons by their end points
        Arrays.sort(points, (a, b) -> Integer.compare(a[1], b[1]));

        int arrows = 1;
        int arrowPos = points[0][1]; // Position the first arrow at the end of first balloon

        for (int i = 1; i < points.length; i++) {
            // If current balloon's start is after the arrow position,
            // we need a new arrow
            if (points[i][0] > arrowPos) {
                arrows++;
                arrowPos = points[i][1]; // Position new arrow at end of current balloon
            }
        }

        return arrows;
    }

    /**
     * Approach 2: Alternative Greedy with Overlap Tracking
     * Time Complexity: O(n log n)
     * Space Complexity: O(1)
     */
    public int findMinArrowShots2(int[][] points) {
        if (points == null || points.length == 0) {
            return 0;
        }

        // Sort by end points
        Arrays.sort(points, (a, b) -> Integer.compare(a[1], b[1]));

        int arrows = 0;
        int i = 0;

        while (i < points.length) {
            arrows++;
            int currentEnd = points[i][1];

            // Skip all balloons that can be burst by current arrow
            while (i < points.length && points[i][0] <= currentEnd) {
                i++;
            }
        }

        return arrows;
    }

    /**
     * Approach 3: Using Interval Merging Concept
     * Time Complexity: O(n log n)
     * Space Complexity: O(1)
     */
    public int findMinArrowShots3(int[][] points) {
        if (points == null || points.length == 0) {
            return 0;
        }

        // Sort by start points
        Arrays.sort(points, (a, b) -> Integer.compare(a[0], b[0]));

        int arrows = 1;
        int end = points[0][1];

        for (int i = 1; i < points.length; i++) {
            if (points[i][0] <= end) {
                // Overlapping balloons - update the common end to minimum
                end = Math.min(end, points[i][1]);
            } else {
                // No overlap - need new arrow
                arrows++;
                end = points[i][1];
            }
        }

        return arrows;
    }

    // Test cases
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test case 1
        int[][] points1 = { { 10, 16 }, { 2, 8 }, { 1, 6 }, { 7, 12 } };
        System.out.println("Test 1: " + solution.findMinArrowShots(points1)); // Expected: 2

        // Test case 2
        int[][] points2 = { { 1, 2 }, { 3, 4 }, { 5, 6 }, { 7, 8 } };
        System.out.println("Test 2: " + solution.findMinArrowShots(points2)); // Expected: 4

        // Test case 3
        int[][] points3 = { { 1, 2 }, { 2, 3 }, { 3, 4 }, { 4, 5 } };
        System.out.println("Test 3: " + solution.findMinArrowShots(points3)); // Expected: 2

        // Edge cases
        int[][] points4 = { { 1, 10 } };
        System.out.println("Test 4 (single balloon): " + solution.findMinArrowShots(points4)); // Expected: 1

        int[][] points5 = { { 1, 5 }, { 1, 5 }, { 1, 5 } };
        System.out.println("Test 5 (identical balloons): " + solution.findMinArrowShots(points5)); // Expected: 1

        // Test with negative coordinates
        int[][] points6 = { { -10, -5 }, { -7, -2 }, { -3, 1 }, { 0, 5 } };
        System.out.println("Test 6 (negative coords): " + solution.findMinArrowShots(points6)); // Expected: 3
    }

}

/**
 * EXPLANATION:
 * 
 * The problem is essentially about finding the minimum number of points that
 * can
 * "cover" all given intervals. This is a classic greedy algorithm problem.
 * 
 * Key Insights:
 * 1. If we shoot an arrow at position x, it will burst all balloons whose
 * intervals
 * contain x (i.e., xstart <= x <= xend).
 * 2. To minimize arrows, we want each arrow to burst as many balloons as
 * possible.
 * 3. The optimal strategy is to always shoot at the rightmost position that
 * still
 * covers the current balloon.
 * 
 * Algorithm (Approach 1 - Recommended):
 * 1. Sort balloons by their end points
 * 2. Shoot first arrow at the end of the first balloon
 * 3. For each subsequent balloon:
 * - If its start is after the current arrow position, shoot a new arrow
 * - Otherwise, the current arrow already covers this balloon
 * 
 * Why sort by end points?
 * - By shooting at the end of the earliest-ending balloon, we maximize the
 * chance
 * of hitting subsequent balloons
 * - This greedy choice is optimal because any arrow position to the right would
 * not hit the current balloon, and any position to the left might miss future
 * balloons
 * 
 * Time Complexity: O(n log n) due to sorting
 * Space Complexity: O(1) excluding the input array
 */











































































































import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
 * LeetCode 452: Minimum Number of Arrows to Burst Balloons
 *
 * Given balloons represented by horizontal intervals [start,end], find
 * the minimum number of vertical arrows required to burst all balloons.
 *
 * An arrow shot at position x bursts a balloon when:
 *
 * balloon.start() <= x <= balloon.end()
 *
 * IMPORTANT:
 * These are CLOSED intervals. Both endpoints are inclusive.
 * An arrow at x can burst a balloon ending at x and another balloon
 * starting at x.
 *
 * Example 1:
 * Input: [[10,16],[2,8],[1,6],[7,12]]
 * Output: 2
 *
 * Explanation:
 *
 * Sort by end:
 * [[1,6],[2,8],[7,12],[10,16]]
 *
 * Arrow 1 at position 6:
 * Bursts [1,6] and [2,8].
 *
 * Arrow 2 at position 12:
 * Bursts [7,12] and [10,16].
 *
 * Total arrows = 2.
 *
 * Example 2:
 * Input: [[1,2],[3,4],[5,6],[7,8]]
 * Output: 4
 *
 * No two balloons overlap, so each requires a separate arrow.
 *
 * Example 3:
 * Input: [[1,2],[2,3],[3,4],[4,5]]
 * Output: 2
 *
 * Arrow at 2 bursts [1,2] and [2,3].
 * Arrow at 4 bursts [3,4] and [4,5].
 *
 * Important:
 * 1. Balloons can overlap.
 * 2. One arrow can burst multiple overlapping balloons.
 * 3. We need the minimum number of points that collectively hit every interval.
 *
 * CORE PATTERN:
 * Interval Scheduling / Greedy / Sorting by End.
 *
 * We use Java records for immutable balloon representations and
 * Comparator.comparingInt() with method references.
 */
class Solution {

    // Immutable balloon interval representation (Java 16+).
    private record Balloon(int start, int end) {

        private static Balloon from(int[] values) {
            return new Balloon(values[0], values[1]);
        }
    }

    // Sort by end ascending, then start ascending.
    // The earliest-ending balloon is processed first.
    private static final Comparator<Balloon> BY_END_ASC =
        Comparator.comparingInt(Balloon::end)
                  .thenComparingInt(Balloon::start);

    // Alternative ordering: start ascending, then end ascending.
    private static final Comparator<Balloon> BY_START_ASC =
        Comparator.comparingInt(Balloon::start)
                  .thenComparingInt(Balloon::end);

    // Convert int[][] into immutable Balloon records.
    private static List<Balloon> toBalloonList(int[][] points) {
        List<Balloon> balloons = new ArrayList<>(points.length);

        for (int[] values : points) {
            balloons.add(Balloon.from(values));
        }

        return balloons;
    }

    // ================================================================
    // APPROACH 1: GREEDY WITHOUT SORTING (REPEATED SCANNING)
    // ================================================================
    /*
     * Intuition:
     *
     * Apply the greedy strategy directly without sorting.
     *
     * Key observation:
     *
     * Find the balloon having the smallest ending coordinate.
     * Shoot an arrow at its end coordinate.
     * Remove every balloon that this arrow bursts.
     * Repeat until all balloons are burst.
     *
     * Why choose the smallest ending coordinate?
     *
     * Consider:
     * [[1,6],[2,8],[7,12],[10,16]]
     *
     * The balloon [1,6] ends earliest.
     *
     * Any valid solution must shoot at some position x within [1,6].
     *
     * Instead of choosing an arbitrary x, choose x = 6.
     *
     * This is safe because:
     *
     * Consider another balloon containing x:
     * [a,b], where a <= x <= b.
     *
     * Since [1,6] has the globally smallest ending coordinate:
     * b >= 6.
     *
     * Also:
     * a <= x <= 6.
     *
     * Therefore:
     * a <= 6 <= b.
     *
     * So choosing position 6 bursts every balloon that any valid
     * arrow position x within [1,6] could burst.
     *
     * We can safely choose the earliest ending point.
     *
     * Algorithm:
     *
     * 1. Maintain boolean[] burst to track already burst balloons.
     * 2. Find the unburst balloon having the smallest end.
     * 3. Shoot an arrow at that balloon's end.
     * 4. Scan all unburst balloons.
     * 5. Mark every balloon containing the arrow position as burst.
     * 6. Repeat until all balloons are burst.
     *
     * Example:
     *
     * points = [[1,6],[2,8],[7,12],[10,16]]
     *
     * Initially:
     * burst = [false,false,false,false]
     * arrows = 0
     *
     * ITERATION 1:
     *
     * Find the unburst balloon with minimum end:
     * [1,6].
     *
     * Arrow position = 6.
     *
     * Check all balloons:
     * [1,6]   -> contains 6, burst.
     * [2,8]   -> contains 6, burst.
     * [7,12]  -> does not contain 6.
     * [10,16] -> does not contain 6.
     *
     * burst = [true,true,false,false]
     * arrows = 1
     *
     * ITERATION 2:
     *
     * Remaining balloons:
     * [7,12], [10,16].
     *
     * Minimum ending coordinate = 12.
     *
     * Arrow position = 12.
     *
     * [7,12]  -> burst.
     * [10,16] -> burst.
     *
     * burst = [true,true,true,true]
     * arrows = 2
     *
     * All balloons are burst.
     *
     * Result = 2.
     *
     * Time Complexity:
     *
     * Let N = number of balloons.
     *
     * Each iteration performs two scans:
     *
     * 1. Find the unburst balloon with the minimum ending coordinate.
     *    O(N).
     *
     * 2. Find all balloons containing the chosen arrow position.
     *    O(N).
     *
     * At least one balloon is burst in every iteration.
     * Therefore, there can be at most N iterations.
     *
     * Overall: O(N * N) = O(N²).
     *
     * Space Complexity:
     * O(N) for the converted Balloon records.
     * O(N) for the burst tracking array.
     *
     * Overall: O(N).
     *
     * When to use:
     * - Useful for understanding the greedy decision.
     * - Good baseline before introducing sorting.
     * - Useful when explaining why choosing the smallest ending coordinate
     *   is optimal.
     *
     * Disadvantage:
     * Repeatedly scans all balloons.
     * Sorting allows us to make the same greedy decisions in one pass.
     */
    public int findMinArrowShotsBruteForce(int[][] points) {
        if (points.length == 0) {
            return 0;
        }

        List<Balloon> balloons = toBalloonList(points);

        // Tracks whether each balloon has already been burst.
        boolean[] burst = new boolean[balloons.size()];

        int remainingBalloons = balloons.size();
        int arrows = 0;

        while (remainingBalloons > 0) {

            // Find the unburst balloon having the earliest ending coordinate.
            int earliestEnd = Integer.MAX_VALUE;

            for (int index = 0; index < balloons.size(); index++) {

                if (!burst[index]) {
                    earliestEnd = Math.min(
                        earliestEnd,
                        balloons.get(index).end()
                    );
                }
            }

            // The optimal arrow position for this greedy iteration.
            int arrowPosition = earliestEnd;

            // Shoot one arrow and burst every balloon containing this position.
            for (int index = 0; index < balloons.size(); index++) {

                if (burst[index]) {
                    continue;
                }

                Balloon balloon = balloons.get(index);

                if (balloon.start() <= arrowPosition &&
                    arrowPosition <= balloon.end()) {

                    burst[index] = true;
                    remainingBalloons--;
                }
            }

            arrows++;
        }

        return arrows;
    }

    // ================================================================
    // APPROACH 2: SORT BY END + GREEDY (OPTIMAL)
    // ================================================================
    /*
     * Intuition:
     *
     * This optimizes Approach 1.
     *
     * Instead of repeatedly searching for the balloon with the earliest
     * ending coordinate, sort all balloons by end ascending.
     *
     * Once sorted, the earliest-ending balloon is always available
     * at the current position.
     *
     * Maintain:
     *
     * arrows = number of arrows used.
     * arrowPosition = position of the most recently shot arrow.
     * hasArrow = whether an arrow has already been shot.
     *
     * Algorithm:
     *
     * 1. Sort balloons by end ascending.
     * 2. Process balloons in sorted order.
     * 3. For every balloon:
     *
     *    Case 1:
     *    No arrow has been shot yet.
     *
     *    Shoot the first arrow at current.end().
     *
     *    Case 2:
     *    current.start() <= arrowPosition.
     *
     *    The current balloon contains the previous arrow.
     *    No new arrow is required.
     *
     *    Case 3:
     *    current.start() > arrowPosition.
     *
     *    The current balloon starts after the previous arrow.
     *    It cannot be burst by the previous arrow.
     *    Shoot a new arrow at current.end().
     *
     * WHY DOES CHECKING ONLY current.start() > arrowPosition WORK?
     *
     * Because balloons are sorted by end ascending.
     *
     * The current balloon's end is always >= the previous arrow position.
     *
     * Why?
     * The previous arrow was shot at the ending coordinate of an
     * earlier balloon, and every subsequent balloon has an equal
     * or greater ending coordinate.
     *
     * Therefore, the only possible reason the current balloon does not
     * contain the previous arrow is:
     *
     * current.start() > arrowPosition.
     *
     * We do not need to check current.end() separately.
     *
     * EXAMPLE DRY RUN:
     *
     * Input:
     * [[10,16],[2,8],[1,6],[7,12]]
     *
     * After sorting by end ascending:
     * [[1,6],[2,8],[7,12],[10,16]]
     *
     * Initially:
     * arrows = 0
     * hasArrow = false
     *
     * ITERATION 1:
     *
     * current = [1,6]
     *
     * No arrow exists.
     * Shoot at position 6.
     *
     * arrows = 1
     * arrowPosition = 6
     *
     * ITERATION 2:
     *
     * current = [2,8]
     *
     * Is current.start() > arrowPosition?
     * 2 > 6? No.
     *
     * Previous arrow at 6 bursts this balloon.
     * No new arrow.
     *
     * ITERATION 3:
     *
     * current = [7,12]
     *
     * Is current.start() > arrowPosition?
     * 7 > 6? Yes.
     *
     * Previous arrow cannot burst this balloon.
     * Shoot a new arrow at position 12.
     *
     * arrows = 2
     * arrowPosition = 12
     *
     * ITERATION 4:
     *
     * current = [10,16]
     *
     * Is current.start() > arrowPosition?
     * 10 > 12? No.
     *
     * Previous arrow at 12 bursts this balloon.
     *
     * No new arrow.
     *
     * Final result = 2.
     *
     * WHY IS THIS GREEDY OPTIMAL?
     *
     * Consider the balloon with the smallest ending coordinate.
     *
     * Any valid solution must use an arrow inside that balloon.
     *
     * Let the earliest ending coordinate be E.
     *
     * Suppose an optimal solution shoots an arrow at position X inside
     * that balloon.
     *
     * Since X <= E, every other balloon containing X must also contain E:
     *
     * other.start <= X <= E
     * E <= other.end
     *
     * The final inequality holds because E is the smallest ending
     * coordinate among remaining balloons.
     *
     * Therefore, moving the arrow from X to E does not lose any balloon
     * that the original arrow could burst.
     *
     * Hence, there exists an optimal solution that shoots at E.
     *
     * We can remove all balloons hit by that arrow and repeat the
     * same argument.
     *
     * This establishes the greedy choice at every step.
     *
     * Time Complexity:
     *
     * Let N = number of balloons.
     *
     * 1. Convert to records:
     *    O(N).
     *
     * 2. Sort by ending coordinate:
     *    O(N log N).
     *
     * 3. Single greedy scan:
     *    Every balloon is visited exactly once.
     *    O(N).
     *
     * Overall:
     * O(N log N).
     *
     * Space Complexity:
     * O(N) for the copied Balloon records.
     * Sorting may also require implementation-dependent temporary space.
     *
     * Auxiliary space: O(N).
     *
     * When to use:
     * - BEST APPROACH for this problem.
     * - When minimizing the number of points needed to cover intervals.
     * - When the input is unordered.
     * - When you want a simple and provably optimal greedy solution.
     */
    public int findMinArrowShotsGreedyByEnd(int[][] points) {
        if (points.length == 0) {
            return 0;
        }

        // Work on a separate collection so the caller's input is not modified.
        List<Balloon> sortedBalloons = toBalloonList(points);

        // Sort by ending coordinate ascending.
        // Always process the balloon that forces the earliest arrow position.
        sortedBalloons.sort(BY_END_ASC);

        int arrows = 0;

        // Position of the most recently shot arrow.
        int arrowPosition = 0;

        // A separate flag avoids using a coordinate sentinel.
        // This is safe even when balloon coordinates can be negative.
        boolean hasArrow = false;

        for (Balloon current : sortedBalloons) {

            if (!hasArrow || current.start() > arrowPosition) {
                // Either this is the first balloon or the current balloon
                // starts after the previous arrow.
                //
                // The previous arrow cannot burst this balloon.
                //
                // Greedy choice:
                // Shoot at current.end(), the earliest possible ending point.
                arrowPosition = current.end();

                arrows++;
                hasArrow = true;
            }

            // Otherwise:
            // current.start() <= arrowPosition.
            //
            // Since balloons are sorted by end ascending:
            // current.end() >= arrowPosition.
            //
            // Therefore, the current balloon contains the previous arrow.
            // No additional arrow is needed.
        }

        return arrows;
    }

    // ================================================================
    // APPROACH 3: SORT BY START + GREEDY INTERSECTION
    // ================================================================
    /*
     * Intuition:
     *
     * This is an alternative optimal greedy strategy.
     *
     * Instead of sorting by end and remembering the last arrow position,
     * sort balloons by start ascending and maintain the intersection
     * of the current group of overlapping balloons.
     *
     * Maintain:
     *
     * intersectionEnd = smallest ending coordinate among balloons
     *                   in the current overlapping group.
     *
     * Because balloons are sorted by start ascending, the current
     * balloon's start is the largest starting coordinate encountered
     * in the current group.
     *
     * Therefore, the common intersection of the current group exists
     * as long as:
     *
     * current.start() <= intersectionEnd.
     *
     * Algorithm:
     *
     * 1. Sort balloons by start ascending.
     * 2. Initialize intersectionEnd using the first balloon's end.
     * 3. For every subsequent balloon:
     *
     *    Case 1:
     *    current.start() <= intersectionEnd.
     *
     *    The current balloon intersects the common intersection
     *    of the current group.
     *
     *    Update:
     *    intersectionEnd = min(intersectionEnd,current.end()).
     *
     *    Case 2:
     *    current.start() > intersectionEnd.
     *
     *    The current balloon does not intersect the common intersection
     *    of the previous group.
     *
     *    Therefore:
     *    - The previous group needs one arrow.
     *    - Shoot that arrow at intersectionEnd.
     *    - Start a new group using the current balloon.
     *
     * 4. Count one arrow for the final group.
     *
     * Why maintain the minimum end?
     *
     * We want one arrow position that lies inside EVERY balloon in
     * the current group.
     *
     * The common intersection is:
     *
     * [maximumStart, minimumEnd].
     *
     * Since the balloons are sorted by start ascending:
     * maximumStart is the current balloon's start.
     *
     * Therefore, only minimumEnd needs to be maintained.
     *
     * EXAMPLE DRY RUN:
     *
     * Input:
     * [[10,16],[2,8],[1,6],[7,12]]
     *
     * After sorting by start:
     * [[1,6],[2,8],[7,12],[10,16]]
     *
     * Initially:
     * intersectionEnd = 6
     * arrows = 0
     *
     * ITERATION 1:
     *
     * First balloon = [1,6].
     * Current intersection = [1,6].
     *
     * ITERATION 2:
     *
     * current = [2,8]
     *
     * 2 <= 6.
     *
     * They share a common intersection:
     * [2,6].
     *
     * Update:
     * intersectionEnd = min(6,8) = 6.
     *
     * Both balloons can be burst by one arrow anywhere in [2,6].
     *
     * ITERATION 3:
     *
     * current = [7,12]
     *
     * 7 > 6.
     *
     * No position can burst both the previous group and this balloon.
     *
     * Finalize previous group:
     * Shoot one arrow at position 6.
     *
     * arrows = 1.
     *
     * Start a new group:
     * intersectionEnd = 12.
     *
     * ITERATION 4:
     *
     * current = [10,16]
     *
     * 10 <= 12.
     *
     * Common intersection:
     * [10,12].
     *
     * Update:
     * intersectionEnd = min(12,16) = 12.
     *
     * One arrow can burst both [7,12] and [10,16].
     *
     * After the loop:
     * Shoot one arrow for the final group.
     *
     * arrows = 2.
     *
     * Result = 2.
     *
     * WHY IS THIS GREEDY OPTIMAL?
     *
     * Suppose the current group's common intersection is:
     *
     * [maximumStart, intersectionEnd].
     *
     * The next balloon starts after intersectionEnd.
     *
     * Therefore, no arrow can burst every balloon in the existing group
     * AND the new balloon.
     *
     * In particular, one of the previous balloons ends at intersectionEnd.
     * Since the next balloon starts after that point, it cannot share an
     * arrow with that previous balloon.
     *
     * Hence, we must start a new group and use another arrow.
     *
     * Choosing intersectionEnd for the previous group is safe because
     * it lies inside every balloon in that group.
     *
     * This gives an optimal partition into groups, each requiring
     * exactly one arrow.
     *
     * Time Complexity:
     *
     * 1. Convert records:
     *    O(N).
     *
     * 2. Sort by starting coordinate:
     *    O(N log N).
     *
     * 3. Single scan:
     *    O(N).
     *
     * Overall: O(N log N).
     *
     * Space Complexity:
     * O(N) for copied Balloon records.
     *
     * When to use:
     * - When you want to reason using common intersections.
     * - When solving interval grouping problems.
     * - When a group of intervals must share one common point.
     *
     * Difference from Approach 2:
     *
     * Sort by end:
     *     Choose the earliest ending point as the arrow.
     *     Track the last arrow position.
     *
     * Sort by start:
     *     Maintain the common intersection of the current group.
     *     Track the minimum ending coordinate.
     *
     * Both are equally optimal.
     *
     * For interviews, sorting by end is generally easier to explain.
     */
    public int findMinArrowShotsGreedyByStart(int[][] points) {
        if (points.length == 0) {
            return 0;
        }

        List<Balloon> sortedBalloons = toBalloonList(points);

        // Sort by starting coordinate ascending.
        sortedBalloons.sort(BY_START_ASC);

        // The minimum ending coordinate of the current group's intersection.
        int intersectionEnd = sortedBalloons.get(0).end();

        int arrows = 0;

        for (int index = 1; index < sortedBalloons.size(); index++) {
            Balloon current = sortedBalloons.get(index);

            if (current.start() <= intersectionEnd) {
                // The current balloon overlaps the common intersection
                // of the existing group.
                //
                // Shrink the common intersection if necessary.
                intersectionEnd = Math.min(
                    intersectionEnd,
                    current.end()
                );
            } else {
                // The current balloon does not overlap the previous group's
                // common intersection.
                //
                // One arrow is required for the previous group.
                arrows++;

                // Start a new group with the current balloon.
                intersectionEnd = current.end();
            }
        }

        // The final group also requires one arrow.
        arrows++;

        return arrows;
    }

    // ================================================================
    // APPROACH 4: SORTING + GREEDY (IN-PLACE ARRAY VARIANT)
    // ================================================================
    /*
     * Intuition:
     *
     * This is the same algorithm as Approach 2.
     *
     * The only difference:
     * Instead of converting the input into a List<Balloon>, sort the
     * original int[][] array directly.
     *
     * Sort:
     * 1. End ascending.
     * 2. Start ascending.
     *
     * Maintain the last arrow position.
     *
     * If current.start > arrowPosition:
     *     Shoot another arrow at current.end.
     *
     * Otherwise:
     *     The previous arrow bursts this balloon.
     *
     * Example:
     * [[10,16],[2,8],[1,6],[7,12]]
     *
     * Sorted:
     * [[1,6],[2,8],[7,12],[10,16]]
     *
     * Arrow at 6:
     * Bursts [1,6] and [2,8].
     *
     * Arrow at 12:
     * Bursts [7,12] and [10,16].
     *
     * Result = 2.
     *
     * Time Complexity:
     * Sorting: O(N log N).
     * Greedy scan: O(N).
     *
     * Overall: O(N log N).
     *
     * Space Complexity:
     * Object-array sorting generally requires O(log N) auxiliary stack
     * space, although implementation details may vary.
     *
     * When to use:
     * - When modifying the original input is acceptable.
     * - When you want to avoid allocating a separate List of records.
     *
     * Disadvantage:
     * Mutates the caller's original input.
     *
     * The record-based implementation is preferable when avoiding
     * input mutation is important.
     */
    public int findMinArrowShotsInPlace(int[][] points) {
        if (points.length == 0) {
            return 0;
        }

        // Sort directly by end ascending, then start ascending.
        // This modifies the original input array.
        java.util.Arrays.sort(
            points,
            Comparator.<int[]>comparingInt(interval -> interval[1])
                      .thenComparingInt(interval -> interval[0])
        );

        int arrows = 0;
        int arrowPosition = 0;
        boolean hasArrow = false;

        for (int[] current : points) {

            if (!hasArrow || current[0] > arrowPosition) {
                // A new arrow is required.
                // Always choose the earliest possible ending coordinate.
                arrowPosition = current[1];
                arrows++;
                hasArrow = true;
            }
        }

        return arrows;
    }

    // ================================================================
    // LEETCODE SUBMISSION METHOD
    // ================================================================
    /*
     * Use Sorting by End + Greedy.
     *
     * The earliest-ending balloon determines the best arrow position.
     * Once sorted, a single scan is sufficient.
     *
     * Time: O(N log N).
     * Auxiliary space: O(N) for the copied interval records.
     */
    public int findMinArrowShots(int[][] points) {
        return findMinArrowShotsGreedyByEnd(points);
    }

    // ================================================================
    // APPROACH COMPARISON
    // ================================================================
    /*
     * Let N = number of balloons.
     *
     * +-----------------------------+------------------+----------------+
     * | Approach                    | Time             | Space          |
     * +-----------------------------+------------------+----------------+
     * | Repeated Greedy Scanning    | O(N^2)           | O(N)           |
     * | Sort End + Greedy           | O(N log N)       | O(N)           |
     * | Sort Start + Intersection  | O(N log N)       | O(N)           |
     * | In-Place Sort + Greedy      | O(N log N)       | O(log N)*      |
     * +-----------------------------+------------------+----------------+
     *
     * *In-place sorting space depends on the sorting implementation.
     *
     * WHICH APPROACH SHOULD YOU USE?
     *
     * 1. REPEATED GREEDY SCANNING:
     *    Useful for understanding why the earliest ending balloon
     *    determines the arrow position.
     *    O(N^2), so not recommended for large inputs.
     *
     * 2. SORT BY END + GREEDY:
     *    BEST APPROACH.
     *    Sort by ending coordinate ascending.
     *    Shoot at the earliest possible endpoint.
     *    Reuse the arrow whenever the next balloon contains it.
     *    O(N log N).
     *
     * 3. SORT BY START + INTERSECTION:
     *    Equally optimal.
     *    Maintain the intersection of the current overlapping group.
     *    Shoot one arrow whenever the common intersection becomes empty.
     *    O(N log N).
     *
     * 4. IN-PLACE SORTING:
     *    Same optimal greedy idea but modifies the original input.
     *    Useful when an additional collection is unnecessary.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Start with the brute-force observation:
     * "For the balloon that ends earliest, any valid solution must
     * place an arrow somewhere inside it."
     *
     * Then make the greedy choice:
     * "I can safely place the arrow at that balloon's ending coordinate
     * because this position maximizes the number of remaining balloons
     * that the arrow can burst."
     *
     * Sort by end ascending and process each balloon once.
     *
     * The resulting complexity is O(N log N), dominated by sorting.
     *
     * IMPORTANT: WHY NOT SORT BY START AND SHOOT AT EVERY NEW START?
     *
     * That would not be optimal.
     *
     * Example:
     * [[1,100],[2,3],[4,5]]
     *
     * Sorting by start gives:
     * [[1,100],[2,3],[4,5]]
     *
     * Shooting at the start of every non-overlapping-looking interval
     * may waste arrows.
     *
     * Instead, either:
     * - Sort by end and choose the earliest ending coordinate, or
     * - Sort by start and maintain the common intersection.
     *
     * KEY PATTERN CONNECTIONS:
     *
     * Minimum Number of Arrows to Burst Balloons:
     *     Sort by End + Greedy Interval Stabbing.
     *
     * Non-overlapping Intervals:
     *     Sort by End + Greedy Selection.
     *
     * Maximum Number of Events That Can Be Attended:
     *     Sort by Start + Min Heap.
     *
     * Meeting Rooms II:
     *     Sort + Min Heap / Two Pointers / Sweep Line.
     *
     * Merge Intervals:
     *     Sort by Start + Maintain Maximum End.
     *
     * Employee Free Time:
     *     K-Way Merge + Min Heap.
     *
     * CORE INTERVIEW INSIGHT:
     *
     * There are two closely related interval greedy patterns:
     *
     * 1. INTERVAL SELECTION:
     *    Select the maximum number of mutually non-overlapping intervals.
     *    Sort by end ascending.
     *
     * 2. INTERVAL STABBING:
     *    Select the minimum number of points that hit every interval.
     *    Sort by end ascending and choose the earliest ending coordinate.
     *
     * Both are based on the same greedy principle:
     * Process the interval that ends earliest first.
     *
     * Remember:
     * This problem uses inclusive intervals [start,end].
     * Therefore, the condition is:
     *
     * current.start() > arrowPosition
     *
     * A new arrow is required only when the current start is STRICTLY
     * greater than the previous arrow position.
     *
     * If current.start() == arrowPosition, the previous arrow still
     * bursts the current balloon.
     */
}





