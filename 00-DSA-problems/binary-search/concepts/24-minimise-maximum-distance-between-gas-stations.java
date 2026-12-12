import java.util.Arrays;
import java.util.PriorityQueue;

/*
 * Problem Statement: You are given a sorted array ‘arr’ of length ‘n’, which
 * contains positive integer positions of ‘n’ gas stations on the X-axis. You
 * are also given an integer ‘k’. You have to place 'k' new gas stations on the
 * X-axis. You can place them anywhere on the non-negative side of the X-axis,
 * even on non-integer positions. Let 'dist' be the maximum value of the
 * distance between adjacent gas stations after adding k new gas stations.
 * Find the minimum value of ‘dist’.
 * 
 * Note: Answers within 10^-6 of the actual answer will be accepted. For
 * example, if the actual answer is 0.65421678124, it is okay to return
 * 0.654216. Our answer will be accepted if that is the same as the actual
 * answer up to the 6th decimal place.
 * 
 * Examples
 * 
 * Example 1:
 * Input Format: N = 5, arr[] = {1,2,3,4,5}, k = 4
 * Result: 0.5
 * Explanation: One of the possible ways to place 4 gas stations is
 * {1,1.5,2,2.5,3,3.5,4,4.5,5}. Thus the maximum difference between adjacent gas
 * stations is 0.5. Hence, the value of ‘dist’ is 0.5. It can be shown that
 * there is no possible way to add 4 gas stations in such a way that the value
 * of ‘dist’ is lower than this.
 * Example 2:
 * Input Format: N = 10, arr[] = {1,2,3,4,5,6,7,8,9,10}, k = 1
 * Result: 1
 * Explanation: One of the possible ways to place 1 gas station is
 * {1,1.5,2,3,4,5,6,7,8,9,10}. Thus the maximum difference between adjacent gas
 * stations is still 1. Hence, the value of ‘dist’ is 1. It can be shown that
 * there is no possible way to add 1 gas station in such a way that the value of
 * ‘dist’ is lower than this.
 */


class MinimiseMaximumDistanceBetweenGasStations4 {

    /**
     * We store each gap segment info:
     *
     * gapIndex represents the gap between:
     *   arr[gapIndex] and arr[gapIndex + 1]
     *
     * maxSegmentLength = current maximum segment length for this gap
     * after inserting some extra stations in this gap.
     */
    static class Gap implements Comparable<Gap> {

        double maxSegmentLength;
        int gapIndex;

        Gap(double maxSegmentLength, int gapIndex) {
            this.maxSegmentLength = maxSegmentLength;
            this.gapIndex = gapIndex;
        }

        /**
         * MaxHeap based on maxSegmentLength.
         * We always want to pick the gap that currently has the largest segment,
         * because that is the bottleneck.
         */
        @Override
        public int compareTo(Gap other) {
            return Double.compare(other.maxSegmentLength, this.maxSegmentLength);
        }
    }

    /**
     * Heap-based greedy solution:
     *
     * Idea:
     * Always insert the next gas station into the gap that currently has
     * the largest maximum segment length.
     *
     * Example:
     * arr = [1, 10], k = 2
     *
     * gap = 9
     * insert 1 station -> segments = 2 -> max segment = 9/2 = 4.5
     * insert 2 station -> segments = 3 -> max segment = 9/3 = 3.0
     *
     * Time Complexity:
     *   O((n + k) log n)
     *
     * Space Complexity:
     *   O(n)
     */
    public double minimizeMaxDistanceBetter(int[] arr, int k) {

        int n = arr.length;

        // how many extra stations inserted in each gap
        int[] inserted = new int[n - 1];

        PriorityQueue<Gap> pq = new PriorityQueue<>();

        // Initially, each gap has 0 inserted stations,
        // so max segment length = full gap length
        for (int i = 0; i < n - 1; i++) {
            double gapLength = arr[i + 1] - arr[i];
            pq.offer(new Gap(gapLength, i));
        }

        // Insert k new gas stations
        for (int station = 1; station <= k; station++) {

            // Pick the gap with largest current segment
            Gap worstGap = pq.poll();
            int idx = worstGap.gapIndex;

            // Insert one station into this gap
            inserted[idx]++;

            // Original gap length remains same
            double gapLength = arr[idx + 1] - arr[idx];

            // If inserted[idx] = x, gap is split into (x+1) segments
            double newMaxSegment = gapLength / (inserted[idx] + 1);

            // Push updated gap back
            pq.offer(new Gap(newMaxSegment, idx));
        }

        // After k insertions, the answer is the maximum segment length among all gaps
        return pq.peek().maxSegmentLength;
    }
}


class MinimiseMaximumDistanceBetweenGasStations {

    class DistanceBetweenStations implements Comparable<DistanceBetweenStations> {

        double distance;
        int stationStartIndex;

        public DistanceBetweenStations(double distance, int stationStartIndex) {
            this.distance = distance;
            this.stationStartIndex = stationStartIndex;
        }

        @Override
        public int compareTo(DistanceBetweenStations other) {
            return Double.compare(other.distance, this.distance);
        }
    }

    public double minimizeMaxDistanceBetter(int[] arr, int k) {
        int n = arr.length;
        int[] gasStationsToBeAddedInBetween = new int[n - 1];

        PriorityQueue<DistanceBetweenStations> pq = new PriorityQueue<>();

        for (int i = 0; i < n - 1; i++) {
            pq.offer(new DistanceBetweenStations(arr[i + 1] - arr[i], i));
        }

        for (int nextGasStation = 1; nextGasStation <= k; nextGasStation++) {
            DistanceBetweenStations nextGasStationInsertAt = pq.poll();
            int nextGasStationInsertStartIndex = nextGasStationInsertAt.stationStartIndex;

            gasStationsToBeAddedInBetween[nextGasStationInsertStartIndex]++;

            double intialDifferenceBetweenStations = arr[nextGasStationInsertStartIndex + 1]
                    - arr[nextGasStationInsertStartIndex];
            double newDistance = intialDifferenceBetweenStations / (double) (nextGasStationInsertAt.distance + 1);
            pq.offer(new DistanceBetweenStations(newDistance, nextGasStationInsertStartIndex));
        }
        return pq.peek().distance;
    }

}

class MinimiseMaximumDistanceBetweenGasStations2 {

    class DistanceBetweenStations implements Comparable<DistanceBetweenStations> {
        double maxSubSegmentDistance;
        int stationStartIndex;
        int numDivisions;

        public DistanceBetweenStations(double maxSubSegmentDistance, int stationStartIndex, int numDivisions) {
            this.maxSubSegmentDistance = maxSubSegmentDistance;
            this.stationStartIndex = stationStartIndex;
            this.numDivisions = numDivisions;
        }

        @Override
        public int compareTo(DistanceBetweenStations other) {
            return Double.compare(other.maxSubSegmentDistance, this.maxSubSegmentDistance); // max-heap
        }
    }

    public double minimizeMaxDistanceBetter(int[] arr, int k) {
        int n = arr.length;

        PriorityQueue<DistanceBetweenStations> pq = new PriorityQueue<>();

        for (int i = 0; i < n - 1; i++) {
            double initialGap = arr[i + 1] - arr[i];
            pq.offer(new DistanceBetweenStations(initialGap, i, 1)); // 1 segment initially
        }

        for (int j = 0; j < k; j++) {
            DistanceBetweenStations segment = pq.poll();
            segment.numDivisions++; // Add one gas station, so one more segment

            double totalGap = arr[segment.stationStartIndex + 1] - arr[segment.stationStartIndex];
            double newMaxSubSegmentDistance = totalGap / segment.numDivisions;

            pq.offer(new DistanceBetweenStations(newMaxSubSegmentDistance, segment.stationStartIndex,
                    segment.numDivisions));
        }

        return pq.peek().maxSubSegmentDistance;
    }

}




















































class MinimiseMaximumDistanceBetweenGasStations3 {

    /**
     * Problem:
     * Given positions of gas stations (sorted array arr),
     * add k more stations such that the maximum distance between
     * adjacent stations is minimized.
     *
     * ---------------------------------------------------------
     * Why Binary Search on Answer?
     *
     * We want to MINIMIZE the maximum distance.
     *
     * If a distance D is possible (can place <= k stations),
     * then any bigger distance also works.
     *
     * So feasibility is monotonic:
     *    false false false true true true ...
     *
     * Hence binary search on distance.
     *
     * ---------------------------------------------------------
     * Time Complexity:
     *   O(n log(maxGap / precision))
     *
     * Space Complexity:
     *   O(1)
     */
    public static double minimizeMaxDistanceOptimal(int[] arr, int k) {

        int n = arr.length;

        double low = 0.0;
        double high = 0.0;

        // maximum gap is the upper bound
        for (int i = 0; i < n - 1; i++) {
            high = Math.max(high, arr[i + 1] - arr[i]);
        }

        double precision = 1e-6;

        while (high - low > precision) {

            double mid = (low + high) / 2.0;

            int requiredStations = numberOfGasStationsRequired(arr, mid);

            // If we need more than k stations, mid is too small (too strict)
            if (requiredStations > k) {
                low = mid;
            }
            // Otherwise mid is feasible, try smaller distance
            else {
                high = mid;
            }
        }

        return high;
    }

    /**
     * Returns how many extra stations are needed so that
     * no adjacent distance exceeds "dist".
     *
     * For each gap = arr[i] - arr[i-1]:
     *
     * segments needed = ceil(gap / dist)
     * stations needed = segments - 1
     *
     * Example:
     * gap = 10, dist = 3
     * ceil(10/3) = 4 segments
     * stations = 4 - 1 = 3
     */
    private static int numberOfGasStationsRequired(int[] arr, double dist) {

        int count = 0;

        for (int i = 1; i < arr.length; i++) {

            double gap = arr[i] - arr[i - 1];

            // ceil(gap / dist) - 1
            int stationsNeeded = (int) Math.ceil(gap / dist) - 1;

            count += stationsNeeded;
        }

        return count;
    }
}

















































class MinimizeMaxDistance {

    /**
     * BRUTE FORCE APPROACH
     * Algorithm:
     * 1. For each of the k gas stations to place:
     * 2. Find the section with maximum distance between consecutive stations
     * 3. Place one gas station in the middle of that section
     * 4. Repeat until all k stations are placed
     * 5. Return the maximum distance after placing all stations
     * 
     * Time Complexity: O(k * n) - for each of k stations, we scan n gaps
     * Space Complexity: O(n-1) - to store gap counts
     */
    public static double minimizeMaxDistanceBruteForce(int[] arr, int k) {
        int n = arr.length;
        int[] howMany = new int[n - 1]; // howMany[i] = number of stations between arr[i] and arr[i+1]

        // Place k gas stations one by one
        for (int gasStations = 1; gasStations <= k; gasStations++) {
            double maxSection = -1;
            int maxInd = -1;

            // Find the maximum section
            for (int i = 0; i < n - 1; i++) {
                double diff = arr[i + 1] - arr[i];
                double sectionLength = diff / (double) (howMany[i] + 1);
                if (sectionLength > maxSection) {
                    maxSection = sectionLength;
                    maxInd = i;
                }
            }

            // Insert the gas station
            howMany[maxInd]++;
        }

        // Find the maximum distance after placing all stations
        double maxAns = -1;
        for (int i = 0; i < n - 1; i++) {
            double diff = arr[i + 1] - arr[i];
            double sectionLength = diff / (double) (howMany[i] + 1);
            maxAns = Math.max(maxAns, sectionLength);
        }

        return maxAns;
    }

    /**
     * BETTER APPROACH - Using Priority Queue (Max Heap)
     * Algorithm:
     * 1. Calculate initial gaps between consecutive stations
     * 2. Use a max heap to always get the section with maximum current distance
     * 3. For each of k stations, place it in the section with max distance
     * 4. Update the heap after each placement
     * 5. Return the maximum distance after all placements
     * 
     * Time Complexity: O(n log n + k log n) - heap operations
     * Space Complexity: O(n) - for heap and arrays
     */
    public static double minimizeMaxDistanceBetter(int[] arr, int k) {
        int n = arr.length;
        int[] howMany = new int[n - 1];

        // Priority queue to store {current_max_distance, index}
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, b) -> Double.compare(b[0], a[0]));

        // Insert the first n-1 gaps into the priority queue
        for (int i = 0; i < n - 1; i++) {
            pq.add(new double[] { arr[i + 1] - arr[i], i });
        }

        // Pick and place k gas stations
        for (int gasStations = 1; gasStations <= k; gasStations++) {
            double[] top = pq.poll();
            int secInd = (int) top[1];

            // Insert the current gas station
            howMany[secInd]++;

            double inidiff = arr[secInd + 1] - arr[secInd];
            double newSecLen = inidiff / (double) (howMany[secInd] + 1);
            pq.add(new double[] { newSecLen, secInd });
        }

        return pq.peek()[0];
    }

    /**
     * OPTIMAL APPROACH - Binary Search on Answer
     * Algorithm:
     * 1. Binary search on the possible answer (maximum distance)
     * 2. For each mid value, check if it's possible to place k stations
     * 3. To check: for each gap, calculate how many stations needed to make max
     * distance <= mid
     * 4. If total stations needed <= k, then mid is achievable
     * 5. Use binary search to find the minimum achievable maximum distance
     * 
     * Time Complexity: O(n * log(max_distance * 10^6)) - binary search with
     * precision
     * Space Complexity: O(1) - only using variables
     */
    public static double minimizeMaxDistanceOptimal(int[] arr, int k) {
        int n = arr.length;
        double low = 0;
        double high = 0;

        // Find the maximum gap to set the upper bound
        for (int i = 0; i < n - 1; i++) {
            high = Math.max(high, (double) (arr[i + 1] - arr[i]));
        }

        // Apply binary search
        double diff = 1e-6; // precision requirement
        while (high - low > diff) {
            double mid = (low + high) / 2.0;
            int cnt = numberOfGasStationsRequired(arr, mid);
            if (cnt > k) {
                low = mid;
            } else {
                high = mid;
            }
        }

        return high;
    }

    /**
     * Helper function to count gas stations required for a given maximum distance
     */
    private static int numberOfGasStationsRequired(int[] arr, double dist) {
        int n = arr.length;
        int cnt = 0;
        for (int i = 1; i < n; i++) {
            int numberInBetween = (int) ((arr[i] - arr[i - 1]) / dist);
            if ((arr[i] - arr[i - 1]) == (dist * numberInBetween)) {
                numberInBetween--;
            }
            cnt += numberInBetween;
        }
        return cnt;
    }

    private static int numberOfGasStationsRequired2(int[] arr, double dist) {
        int count = 0;
        for (int i = 1; i < arr.length; i++) {
            double gap = arr[i] - arr[i - 1];
            count += (int) Math.ceil(gap / dist) - 1;
        }
        return count;
    }

    // Demonstration and test cases
    public static void main(String[] args) {
        System.out.println("=== Minimize Maximum Distance Between Gas Stations ===\n");

        // Test case 1
        int[] arr1 = { 1, 2, 3, 4, 5 };
        int k1 = 4;
        System.out.println("Test Case 1:");
        System.out.println("Array: " + Arrays.toString(arr1));
        System.out.println("K = " + k1);
        System.out.println("Expected: 0.5");

        double result1_brute = minimizeMaxDistanceBruteForce(arr1.clone(), k1);
        double result1_better = minimizeMaxDistanceBetter(arr1.clone(), k1);
        double result1_optimal = minimizeMaxDistanceOptimal(arr1.clone(), k1);

        System.out.printf("Brute Force: %.6f\n", result1_brute);
        System.out.printf("Better: %.6f\n", result1_better);
        System.out.printf("Optimal: %.6f\n", result1_optimal);
        System.out.println();

        // Test case 2
        int[] arr2 = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        int k2 = 1;
        System.out.println("Test Case 2:");
        System.out.println("Array: " + Arrays.toString(arr2));
        System.out.println("K = " + k2);
        System.out.println("Expected: 1.0");

        double result2_brute = minimizeMaxDistanceBruteForce(arr2.clone(), k2);
        double result2_better = minimizeMaxDistanceBetter(arr2.clone(), k2);
        double result2_optimal = minimizeMaxDistanceOptimal(arr2.clone(), k2);

        System.out.printf("Brute Force: %.6f\n", result2_brute);
        System.out.printf("Better: %.6f\n", result2_better);
        System.out.printf("Optimal: %.6f\n", result2_optimal);
        System.out.println();

        // Test case 3 - Custom
        int[] arr3 = { 1, 7 };
        int k3 = 2;
        System.out.println("Test Case 3:");
        System.out.println("Array: " + Arrays.toString(arr3));
        System.out.println("K = " + k3);
        System.out.println("Expected: 2.0");

        double result3_brute = minimizeMaxDistanceBruteForce(arr3.clone(), k3);
        double result3_better = minimizeMaxDistanceBetter(arr3.clone(), k3);
        double result3_optimal = minimizeMaxDistanceOptimal(arr3.clone(), k3);

        System.out.printf("Brute Force: %.6f\n", result3_brute);
        System.out.printf("Better: %.6f\n", result3_better);
        System.out.printf("Optimal: %.6f\n", result3_optimal);
        System.out.println();

        // Performance comparison
        System.out.println("=== Time Complexity Analysis ===");
        System.out.println("Brute Force: O(k * n) - For each station, scan all gaps");
        System.out.println("Better (Heap): O(n log n + k log n) - Heap operations");
        System.out.println("Optimal (Binary Search): O(n * log(range)) - Most efficient");
        System.out.println();

        // Explanation of optimal approach
        System.out.println("=== Binary Search Logic ===");
        System.out.println("1. Search space: [0, max_gap] where max_gap is largest distance");
        System.out.println("2. For each mid value, check if achievable with k stations");
        System.out.println("3. To check: count stations needed to make all gaps <= mid");
        System.out.println("4. If stations_needed <= k, then mid is achievable");
        System.out.println("5. Binary search finds minimum achievable maximum distance");
    }
}

/*
 * DETAILED EXPLANATION:
 * 
 * BRUTE FORCE APPROACH:
 * 1. Use an array howMany[] to track stations between each pair of consecutive
 * original stations
 * 2. For each of k stations to place:
 * - Find the section with maximum current distance
 * - Place one station in that section (increment howMany[i])
 * 3. After placing all stations, find the maximum distance
 * 4. Time: O(k*n), Space: O(n)
 * 
 * BETTER APPROACH (Priority Queue):
 * 1. Use a max heap to always get the section with maximum distance
 * 2. Initially add all gaps to the heap
 * 3. For each station to place:
 * - Extract section with max distance
 * - Place station there (update count)
 * - Recalculate new distance and add back to heap
 * 4. Time: O(n log n + k log n), Space: O(n)
 * 
 * OPTIMAL APPROACH (Binary Search):
 * 1. Binary search on the answer (maximum distance)
 * 2. Search range: [0, maximum_initial_gap]
 * 3. For each mid value, check if it's achievable:
 * - For each gap, calculate stations needed: floor(gap_length / mid)
 * - If total stations needed <= k, mid is achievable
 * 4. Find minimum achievable maximum distance
 * 5. Time: O(n * log(range)), Space: O(1)
 * 
 * KEY INSIGHT for Binary Search:
 * - If we can achieve maximum distance 'd', we can also achieve any distance >
 * d
 * - This monotonic property allows binary search
 * - We're searching for the minimum value of maximum distance
 * 
 * The optimal approach is most efficient for large inputs!
 */















































import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =============================================================================
 * MINIMISE THE MAXIMUM DISTANCE BETWEEN GAS STATIONS
 * =============================================================================
 *
 * Problem statement
 * -----------------
 * We are given the sorted positions of existing gas stations. We may add at
 * most k new gas stations anywhere between existing consecutive stations.
 * Return the minimum possible value of the maximum distance between any two
 * adjacent stations after adding those k stations.
 *
 * Example:
 *   arr = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
 *   k   = 9
 *
 * There are nine existing gaps, each of length 1. By adding one station in
 * every gap, each original gap becomes two gaps of length 0.5.
 * Therefore the minimum possible maximum adjacent distance is 0.5.
 *
 * Important assumptions (matching the usual problem constraints):
 *   1. arr is non-null, non-empty, and sorted in non-decreasing order.
 *   2. k >= 0.
 *   3. New stations may be placed at real-valued positions.
 *   4. We are minimizing the maximum gap; the answer can be fractional.
 *
 * This file contains three ways to solve the problem:
 *   1. Brute force: repeatedly scan all gaps and split the currently largest one.
 *   2. Priority Queue: perform the same greedy operation using a max heap.
 *   3. Binary Search on Answer: binary-search the allowed maximum distance.
 *
 * The binary-search solution is the recommended approach when k is large.
 */
public class MinimiseMaximumDistanceBetweenGasStations {

    // Required absolute precision for the returned double answer.
    // The final answer is within approximately 1e-6 of the true minimum.
    private static final double PRECISION = 1e-6;

    /**
     * -------------------------------------------------------------------------
     * APPROACH 1: BRUTE FORCE GREEDY (LINEAR SCAN FOR EVERY NEW STATION)
     * -------------------------------------------------------------------------
     *
     * Idea
     * ----
     * We place the new stations one at a time.
     *
     * For each original gap, remember how many stations have already been
     * inserted into that gap.
     *
     * If an original gap has length G and we have inserted s stations into it,
     * it is divided into (s + 1) smaller segments. The best possible way to
     * place those s stations is evenly, making the largest segment:
     *
     *                    G / (s + 1)
     *
     * Therefore, on each iteration:
     *   1. Inspect every original gap.
     *   2. Calculate its current largest segment: gap / (stationsAdded + 1).
     *   3. Find the gap with the largest current segment.
     *   4. Add the next station to that gap.
     *
     * After all k stations have been placed, the largest remaining segment
     * across all original gaps is the answer produced by this greedy approach.
     *
     * Why choose the currently largest segment?
     * -----------------------------------------
     * The objective is to minimize the largest segment anywhere. The gap that
     * currently has the largest segment is the bottleneck. Splitting a smaller
     * segment cannot improve that current bottleneck, while splitting the
     * largest one can reduce it.
     *
     * This is the straightforward greedy implementation. It is correct, but
     * repeatedly scanning all gaps is expensive when k is large.
     *
     * Time Complexity:
     *   O(k * n), where n is arr.length.
     *   There are n - 1 original gaps. For each of k added stations, we scan
     *   all gaps to find the one with the largest current segment.
     *
     * Space Complexity:
     *   O(n), for the stationsAdded array (one counter per original gap).
     */
    public static double minimizeMaxDistanceBruteForce(int[] arr, int k) {
        validateInput(arr, k);

        int numberOfGaps = arr.length - 1;
        if (numberOfGaps <= 0 || k == 0) {
            return getMaximumOriginalGap(arr);
        }

        // stationsAdded[i] = number of new stations inserted into gap i.
        // Gap i is the interval between arr[i] and arr[i + 1].
        int[] stationsAdded = new int[numberOfGaps];

        // Place the k new stations one by one.
        for (int station = 0; station < k; station++) {

            int gapToSplit = -1;
            double largestCurrentSegment = -1.0;

            // Find the original gap whose current largest segment is largest.
            for (int i = 0; i < numberOfGaps; i++) {
                double originalGap = (double) arr[i + 1] - arr[i];
                double currentLargestSegment = originalGap / (stationsAdded[i] + 1.0);

                if (currentLargestSegment > largestCurrentSegment) {
                    largestCurrentSegment = currentLargestSegment;
                    gapToSplit = i;
                }
            }

            // If every original gap is zero, adding a station cannot change
            // the answer. There is no meaningful positive-length gap to split.
            if (gapToSplit == -1 || largestCurrentSegment == 0.0) {
                break;
            }

            // Add one station to the gap currently creating the largest segment.
            stationsAdded[gapToSplit]++;
        }

        // Calculate the largest segment remaining after all placements.
        double answer = 0.0;

        for (int i = 0; i < numberOfGaps; i++) {
            double originalGap = (double) arr[i + 1] - arr[i];
            double largestSegmentInThisGap = originalGap / (stationsAdded[i] + 1.0);
            answer = Math.max(answer, largestSegmentInThisGap);
        }

        return answer;
    }

    /**
     * -------------------------------------------------------------------------
     * APPROACH 2: GREEDY WITH A PRIORITY QUEUE (MAX HEAP)
     * -------------------------------------------------------------------------
     *
     * Idea
     * ----
     * This performs exactly the same greedy operation as the brute-force
     * approach, but avoids scanning every gap to find the largest one.
     *
     * Store one entry per original gap in a max heap. The heap's priority is
     * the current largest segment produced by that gap:
     *
     *                  originalGap / (stationsAdded + 1)
     *
     * For each of the k new stations:
     *   1. Remove the gap with the largest current segment.
     *   2. Increase its stationsAdded count by one.
     *   3. Insert the updated gap back into the heap.
     *
     * At the end, the maximum segment at the top of the heap is the answer.
     *
     * Time Complexity:
     *   O(n + k log n) when the initial heap is built from a collection.
     *   Building the list of n - 1 gaps is O(n), heap construction is O(n),
     *   and each of the k station placements performs one poll and one offer,
     *   each taking O(log n).
     *
     * Space Complexity:
     *   O(n), for the heap containing one entry per original gap.
     *
     * This approach is often taught as the improved greedy solution. Binary
     * search is usually preferable when k is very large because its iteration
     * count depends on the required precision rather than directly on k.
     */
    public static double minimizeMaxDistancePriorityQueue(int[] arr, int k) {
        validateInput(arr, k);

        int numberOfGaps = arr.length - 1;
        if (numberOfGaps <= 0 || k == 0) {
            return getMaximumOriginalGap(arr);
        }

        // Each heap entry represents one original gap and how many stations
        // have been inserted into that gap so far.
        List<GapState> initialGaps = new ArrayList<>(numberOfGaps);

        for (int i = 0; i < numberOfGaps; i++) {
            double gapLength = (double) arr[i + 1] - arr[i];
            initialGaps.add(new GapState(i, gapLength, 0));
        }

        // Max heap: the entry with the largest current segment comes first.
        PriorityQueue<GapState> maxHeap = new PriorityQueue<>(
                initialGaps.size(),
                Comparator.comparingDouble(GapState::largestSegment).reversed()
                        .thenComparingInt(GapState::gapIndex)
        );
        maxHeap.addAll(initialGaps);

        // Place each new station into the gap that currently has the largest
        // resulting segment. This is the same greedy choice as Approach 1.
        for (int station = 0; station < k; station++) {
            GapState largestGap = maxHeap.poll();

            // All gaps are zero-length. No placement can reduce the answer.
            if (largestGap == null || largestGap.originalGap() == 0.0) {
                break;
            }

            // One more station divides this original gap into one additional
            // segment. The new best equalized segment length is G / (s + 2).
            GapState updatedGap = new GapState(
                    largestGap.gapIndex(),
                    largestGap.originalGap(),
                    largestGap.stationsAdded() + 1
            );

            maxHeap.offer(updatedGap);
        }

        // The heap top is the largest segment among all original gaps.
        return maxHeap.isEmpty() ? 0.0 : maxHeap.peek().largestSegment();
    }

    /**
     * Immutable state for one original gap, used by the priority-queue method.
     *
     * largestSegment() is the maximum sub-gap remaining when the stations
     * assigned to this original gap are optimally spaced evenly.
     */
    private record GapState(int gapIndex, double originalGap, int stationsAdded) {
        double largestSegment() {
            return originalGap / (stationsAdded + 1.0);
        }
    }

    /**
     * -------------------------------------------------------------------------
     * APPROACH 3: BINARY SEARCH ON ANSWER (RECOMMENDED FOR LARGE k)
     * -------------------------------------------------------------------------
     *
     * Core idea
     * ---------
     * Instead of deciding where to put each station directly, guess the answer:
     *
     *   "Can we make every adjacent distance <= D using at most k new stations?"
     *
     * This is a boolean feasibility question. We can calculate the minimum
     * number of stations required for a proposed maximum distance D.
     *
     * Search space
     * ------------
     * low = 0.0
     *   A distance cannot be negative. Zero is a convenient lower boundary.
     *   For a positive original gap, a maximum distance of exactly zero is not
     *   achievable with a finite number of added stations.
     *
     * high = maximum original adjacent gap
     *   We can always choose to add no stations. The largest distance is then
     *   simply the largest original gap. Therefore high is guaranteed feasible.
     *
     * Why does the answer lie in this interval?
     *   Adding stations can only split existing gaps; it cannot make the largest
     *   gap larger. Thus the optimum is between zero and the original maximum.
     *
     * Feasibility / station-count formula
     * -----------------------------------
     * Consider one original gap of length G. Suppose we want every resulting
     * segment to have length at most D.
     *
     * We need at least:
     *
     *                    ceil(G / D)
     *
     * segments. Since t added stations create t + 1 segments:
     *
     *       stations needed = ceil(G / D) - 1
     *
     * Example:
     *   G = 10, D = 3
     *   Required segments = ceil(10 / 3) = 4
     *   Required new stations = 4 - 1 = 3
     *
     * Apply this independently to every original gap and sum the required
     * stations. If the total is <= k, D is feasible.
     *
     * Monotonicity
     * ------------
     * If D is feasible, any larger allowed distance is also feasible: a larger
     * maximum gap makes the requirement less restrictive and cannot require
     * more new stations.
     *
     * If D is infeasible, any smaller distance is also infeasible.
     *
     * Therefore the answer-space pattern is:
     *
     *       D:          small ----------------------> large
     *       feasible:   false false false true true true
     *
     * We need the FIRST TRUE boundary: the smallest feasible maximum distance.
     *
     * Floating-point binary search
     * ----------------------------
     * Unlike integer answer-space problems, we cannot do high = mid - 1 or
     * low = mid + 1. Distances are continuous values.
     *
     *   If mid is feasible:     result = mid; high = mid;
     *   If mid is infeasible:                 low = mid;
     *
     * We stop when high - low <= PRECISION.
     *
     * Explicit result variable
     * -----------------------
     * result starts at high because high is guaranteed feasible. Whenever mid
     * is feasible, we save it and move high down. Therefore result always
     * stores a known-feasible candidate and is returned at the end.
     *
     * Time Complexity:
     *   O(n * log(maxGap / PRECISION)). Each feasibility check scans all n - 1
     *   gaps, and binary search performs approximately
     *   log2(maxGap / PRECISION) iterations.
     *
     * Space Complexity:
     *   O(1) auxiliary space.
     */
    public static double minimizeMaxDistanceBinarySearch(int[] arr, int k) {
        validateInput(arr, k);

        if (arr.length <= 1 || k == 0) {
            return getMaximumOriginalGap(arr);
        }

        // The lower boundary is zero: no negative distance is meaningful.
        double low = 0.0;

        // The largest existing gap is a guaranteed feasible upper boundary.
        double high = getMaximumOriginalGap(arr);

        // If all existing positions are identical, every gap is already zero.
        if (high == 0.0) {
            return 0.0;
        }

        // Explicit answer tracking:
        // high is feasible because adding zero stations already keeps every
        // original gap <= high.
        double result = high;

        // Continue until the remaining interval is within the requested
        // absolute precision.
        while (high - low > PRECISION) {

            double mid = low + (high - low) / 2.0;

            // Is this maximum allowed distance achievable with at most k
            // additional stations?
            if (canAchieveMaximumDistance(arr, k, mid)) {

                // Feasible: save this known-valid candidate.
                result = mid;

                // Try a smaller maximum distance.
                // Keep mid as the feasible upper boundary.
                high = mid;

            } else {

                // Infeasible: the allowed distance is too small.
                // We must increase it. Keep mid as the lower boundary.
                low = mid;
            }
        }

        return result;
    }

    /**
     * Feasibility check for a proposed maximum adjacent distance.
     *
     * Returns true when at most k additional stations are sufficient.
     *
     * For every original gap G:
     *   minimum stations needed = ceil(G / maxDistance) - 1
     *
     * We stop early as soon as the required number exceeds k. Remaining gaps
     * can only add more required stations, so continuing cannot change false
     * into true.
     *
     * Time Complexity: O(n), where n = arr.length.
     * Space Complexity: O(1).
     */
    private static boolean canAchieveMaximumDistance(
            int[] arr, int k, double maxDistance) {

        // A zero or negative allowed distance cannot handle a positive gap.
        // Binary search calls this helper with a positive midpoint whenever
        // the original maximum gap is positive.
        if (maxDistance <= 0.0) {
            return getMaximumOriginalGap(arr) == 0.0;
        }

        long stationsUsed = 0L;

        for (int i = 1; i < arr.length; i++) {

            double gap = (double) arr[i] - arr[i - 1];

            // No new station is needed for a zero-length gap.
            if (gap == 0.0) {
                continue;
            }

            // ceil(gap / maxDistance) segments require one fewer stations.
            // Math.ceil is used because positions and the candidate distance
            // are doubles. The result is checked against the remaining station
            // budget before converting it to long.
            double requiredAsDouble = Math.ceil(gap / maxDistance) - 1.0;

            long remainingBudget = (long) k - stationsUsed;

            // Early exit prevents unnecessary work and avoids accumulating a
            // count larger than k.
            if (requiredAsDouble > remainingBudget) {
                return false;
            }

            stationsUsed += (long) requiredAsDouble;
        }

        return stationsUsed <= k;
    }

    /**
     * Finds the largest distance between adjacent existing stations.
     * This is the upper bound for the binary-search approach and the initial
     * answer when no additional stations are placed.
     *
     * Time Complexity: O(n).
     * Space Complexity: O(1).
     */
    private static double getMaximumOriginalGap(int[] arr) {
        double maximumGap = 0.0;

        for (int i = 1; i < arr.length; i++) {
            maximumGap = Math.max(maximumGap, (double) arr[i] - arr[i - 1]);
        }

        return maximumGap;
    }

    /**
     * Basic input validation. The standard problem guarantees sorted positions,
     * but checking this explicitly makes the standalone file easier to reuse.
     */
    private static void validateInput(int[] arr, int k) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("arr must be non-null and non-empty");
        }
        if (k < 0) {
            throw new IllegalArgumentException("k must be non-negative");
        }
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[i - 1]) {
                throw new IllegalArgumentException("arr must be sorted in non-decreasing order");
            }
        }
    }

    // -------------------------------------------------------------------------
    // DETAILED DRY RUN: BINARY SEARCH
    // -------------------------------------------------------------------------
    // Input:
    //   arr = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
    //   k = 9
    //
    // There are nine original gaps, each of length 1.
    // low = 0.0, high = 1.0, result = 1.0.
    //
    // Iteration 1:
    //   mid = 0.5
    //   Each gap needs ceil(1 / 0.5) - 1 = 1 new station.
    //   Total required = 9, which is <= k. Feasible.
    //   result = 0.5, high = 0.5.
    //
    // Iteration 2:
    //   mid = 0.25
    //   Each gap needs ceil(1 / 0.25) - 1 = 3 new stations.
    //   Total required = 27, which is > k. Infeasible.
    //   low = 0.25.
    //
    // Iteration 3:
    //   mid = 0.375
    //   Each gap needs ceil(1 / 0.375) - 1 = 2 new stations.
    //   Total required = 18, which is > k. Infeasible.
    //   low = 0.375.
    //
    // Iteration 4:
    //   mid = 0.4375
    //   Each gap needs ceil(1 / 0.4375) - 1 = 2 new stations.
    //   Total required = 18, which is > k. Infeasible.
    //   low = 0.4375.
    //
    // Iteration 5:
    //   mid = 0.46875
    //   Each gap needs ceil(1 / 0.46875) - 1 = 2 new stations.
    //   Total required = 18, which is > k. Infeasible.
    //   low = 0.46875.
    //
    // The interval keeps shrinking around 0.5. Once its width is <= 1e-6,
    // the algorithm stops and returns the latest feasible result, approximately
    // 0.5.

    // -------------------------------------------------------------------------
    // TESTING
    // -------------------------------------------------------------------------

    private record TestCase(int[] positions, int stationsToAdd, double expected) {}

    public static void main(String[] args) {

        TestCase[] testCases = {
                // Nine equal gaps. One new station in every gap gives 0.5.
                new TestCase(
                        new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10},
                        9,
                        0.5
                ),

                // Gaps are 4, 4, and 1. Two placements split the two largest gaps.
                new TestCase(
                        new int[]{1, 5, 9, 10},
                        2,
                        2.0
                ),

                // No new stations: return the original maximum gap.
                new TestCase(
                        new int[]{1, 5, 10},
                        0,
                        5.0
                ),

                // One large gap of length 10, split into two equal segments.
                new TestCase(
                        new int[]{0, 10},
                        1,
                        5.0
                ),

                // One large gap of length 10, split into four equal segments.
                new TestCase(
                        new int[]{0, 10},
                        3,
                        2.5
                ),

                // Duplicate positions create a zero-length gap.
                new TestCase(
                        new int[]{2, 2, 8},
                        1,
                        3.0
                ),

                // A single existing station has no adjacent gap.
                new TestCase(
                        new int[]{7},
                        5,
                        0.0
                )
        };

        System.out.println("--- Example Tests ---");

        for (int i = 0; i < testCases.length; i++) {
            TestCase testCase = testCases[i];

            double bruteForce = minimizeMaxDistanceBruteForce(
                    testCase.positions(), testCase.stationsToAdd());
            double priorityQueue = minimizeMaxDistancePriorityQueue(
                    testCase.positions(), testCase.stationsToAdd());
            double binarySearch = minimizeMaxDistanceBinarySearch(
                    testCase.positions(), testCase.stationsToAdd());

            boolean passed = closeEnough(bruteForce, testCase.expected(), 1e-9)
                    && closeEnough(priorityQueue, testCase.expected(), 1e-9)
                    && closeEnough(binarySearch, testCase.expected(), 2 * PRECISION);

            System.out.printf(
                    "Test %d | arr=%s | k=%d | expected=%.8f | brute=%.8f | heap=%.8f | binary=%.8f | passed=%b%n",
                    i + 1,
                    java.util.Arrays.toString(testCase.positions()),
                    testCase.stationsToAdd(),
                    testCase.expected(),
                    bruteForce,
                    priorityQueue,
                    binarySearch,
                    passed
            );

            if (!passed) {
                throw new AssertionError("Example test failed at index " + i);
            }
        }

        // Randomized cross-check:
        // For small k, the O(n*k) greedy scan and heap greedy method should
        // produce the same result. Binary search should be within PRECISION.
        java.util.Random random = new java.util.Random(42);
        int randomizedTrials = 2_000;

        for (int trial = 0; trial < randomizedTrials; trial++) {
            int n = 2 + random.nextInt(8); // 2 through 9 stations
            int[] positions = new int[n];
            positions[0] = random.nextInt(5);

            // Generate sorted positions. Zero increments deliberately allow
            // duplicate station positions as well as positive gaps.
            for (int i = 1; i < n; i++) {
                positions[i] = positions[i - 1] + random.nextInt(10);
            }

            int k = random.nextInt(11); // 0 through 10 new stations

            double bruteForce = minimizeMaxDistanceBruteForce(positions, k);
            double priorityQueue = minimizeMaxDistancePriorityQueue(positions, k);
            double binarySearch = minimizeMaxDistanceBinarySearch(positions, k);

            if (!closeEnough(bruteForce, priorityQueue, 1e-9)
                    || !closeEnough(bruteForce, binarySearch, 2 * PRECISION)) {
                throw new AssertionError(
                        "Randomized mismatch. positions="
                                + java.util.Arrays.toString(positions)
                                + ", k=" + k
                                + ", bruteForce=" + bruteForce
                                + ", priorityQueue=" + priorityQueue
                                + ", binarySearch=" + binarySearch
                );
            }
        }

        System.out.println("All " + randomizedTrials + " randomized cross-checks passed.");
    }

    private static boolean closeEnough(double actual, double expected, double tolerance) {
        return Math.abs(actual - expected) <= tolerance;
    }
}

