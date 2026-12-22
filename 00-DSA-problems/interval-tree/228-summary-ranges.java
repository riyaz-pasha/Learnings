import java.util.*;
/*
 * You are given a sorted unique integer array nums.
 * A range [a,b] is the set of all integers from a to b (inclusive).
 * 
 * Return the smallest sorted list of ranges that cover all the numbers in the
 * array exactly. That is, each element of nums is covered by exactly one of the
 * ranges, and there is no integer x such that x is in one of the ranges but not
 * in nums.
 * 
 * Each range [a,b] in the list should be output as:
 * 
 * "a->b" if a != b
 * "a" if a == b
 * 
 * Example 1:
 * Input: nums = [0,1,2,4,5,7]
 * Output: ["0->2","4->5","7"]
 * Explanation: The ranges are:
 * [0,2] --> "0->2"
 * [4,5] --> "4->5"
 * [7,7] --> "7"
 * 
 * Example 2:
 * Input: nums = [0,2,3,4,6,8,9]
 * Output: ["0","2->4","6","8->9"]
 * Explanation: The ranges are:
 * [0,0] --> "0"
 * [2,4] --> "2->4"
 * [6,6] --> "6"
 * [8,9] --> "8->9"
 */

class SummaryRanges {

    /**
     * Solution 1: Two-pointer approach (Most intuitive)
     * Time Complexity: O(n)
     * Space Complexity: O(1) excluding output
     */
    public List<String> summaryRanges1(int[] nums) {
        List<String> result = new ArrayList<>();
        if (nums == null || nums.length == 0) {
            return result;
        }

        int start = 0;

        for (int end = 0; end < nums.length; end++) {
            // Check if we've reached the end or found a gap
            if (end == nums.length - 1 || nums[end + 1] != nums[end] + 1) {
                // Add range to result
                if (start == end) {
                    result.add(String.valueOf(nums[start]));
                } else {
                    result.add(nums[start] + "->" + nums[end]);
                }
                start = end + 1;
            }
        }

        return result;
    }

    /**
     * Solution 2: Single pass with tracking (Clean and efficient)
     * Time Complexity: O(n)
     * Space Complexity: O(1) excluding output
     */
    public List<String> summaryRanges2(int[] nums) {
        List<String> result = new ArrayList<>();
        if (nums.length == 0)
            return result;

        int rangeStart = nums[0];

        for (int i = 1; i <= nums.length; i++) {
            // Check if we're at the end or there's a gap
            if (i == nums.length || nums[i] != nums[i - 1] + 1) {
                int rangeEnd = nums[i - 1];
                if (rangeStart == rangeEnd) {
                    result.add(String.valueOf(rangeStart));
                } else {
                    result.add(rangeStart + "->" + rangeEnd);
                }

                // Update start for next range
                if (i < nums.length) {
                    rangeStart = nums[i];
                }
            }
        }

        return result;
    }

    /**
     * Solution 3: StringBuilder optimization (For better string performance)
     * Time Complexity: O(n)
     * Space Complexity: O(1) excluding output
     */
    public List<String> summaryRanges3(int[] nums) {
        List<String> result = new ArrayList<>();
        if (nums.length == 0)
            return result;

        int start = 0;

        for (int i = 1; i <= nums.length; i++) {
            if (i == nums.length || nums[i] != nums[i - 1] + 1) {
                StringBuilder sb = new StringBuilder();
                sb.append(nums[start]);

                if (start != i - 1) {
                    sb.append("->").append(nums[i - 1]);
                }

                result.add(sb.toString());
                start = i;
            }
        }

        return result;
    }

    /**
     * Solution 4: Functional approach using streams (Java 8+)
     * Time Complexity: O(n)
     * Space Complexity: O(n) for intermediate collections
     */
    public List<String> summaryRanges4(int[] nums) {
        if (nums.length == 0)
            return new ArrayList<>();

        List<String> result = new ArrayList<>();
        int start = 0;

        for (int i = 0; i < nums.length; i++) {
            if (i == nums.length - 1 || nums[i + 1] - nums[i] > 1) {
                result.add(formatRange(nums[start], nums[i]));
                start = i + 1;
            }
        }

        return result;
    }

    private String formatRange(int start, int end) {
        return start == end ? String.valueOf(start) : start + "->" + end;
    }

    /**
     * Solution 5: Handle edge cases explicitly
     * Time Complexity: O(n)
     * Space Complexity: O(1) excluding output
     */
    public List<String> summaryRanges5(int[] nums) {
        List<String> result = new ArrayList<>();

        // Handle empty array
        if (nums == null || nums.length == 0) {
            return result;
        }

        // Handle single element
        if (nums.length == 1) {
            result.add(String.valueOf(nums[0]));
            return result;
        }

        int left = 0;

        for (int right = 1; right < nums.length; right++) {
            // Check for gap or overflow protection
            if ((long) nums[right] - nums[right - 1] != 1) {
                addRange(result, nums[left], nums[right - 1]);
                left = right;
            }
        }

        // Add the last range
        addRange(result, nums[left], nums[nums.length - 1]);

        return result;
    }

    private void addRange(List<String> result, int start, int end) {
        if (start == end) {
            result.add(String.valueOf(start));
        } else {
            result.add(start + "->" + end);
        }
    }

    // Test cases
    public static void main(String[] args) {
        SummaryRanges solution = new SummaryRanges();

        // Test case 1
        int[] nums1 = { 0, 1, 2, 4, 5, 7 };
        System.out.println("Input: " + Arrays.toString(nums1));
        System.out.println("Output: " + solution.summaryRanges1(nums1));
        System.out.println("Expected: [0->2, 4->5, 7]");
        System.out.println();

        // Test case 2
        int[] nums2 = { 0, 2, 3, 4, 6, 8, 9 };
        System.out.println("Input: " + Arrays.toString(nums2));
        System.out.println("Output: " + solution.summaryRanges1(nums2));
        System.out.println("Expected: [0, 2->4, 6, 8->9]");
        System.out.println();

        // Test case 3: Single element
        int[] nums3 = { 1 };
        System.out.println("Input: " + Arrays.toString(nums3));
        System.out.println("Output: " + solution.summaryRanges1(nums3));
        System.out.println("Expected: [1]");
        System.out.println();

        // Test case 4: Empty array
        int[] nums4 = {};
        System.out.println("Input: " + Arrays.toString(nums4));
        System.out.println("Output: " + solution.summaryRanges1(nums4));
        System.out.println("Expected: []");
        System.out.println();

        // Test case 5: All consecutive
        int[] nums5 = { 1, 2, 3, 4, 5 };
        System.out.println("Input: " + Arrays.toString(nums5));
        System.out.println("Output: " + solution.summaryRanges1(nums5));
        System.out.println("Expected: [1->5]");
        System.out.println();

        // Test case 6: No consecutive numbers
        int[] nums6 = { 1, 3, 5, 7, 9 };
        System.out.println("Input: " + Arrays.toString(nums6));
        System.out.println("Output: " + solution.summaryRanges1(nums6));
        System.out.println("Expected: [1, 3, 5, 7, 9]");
    }

}








































class SummaryRanges2 {

    public List<String> summaryRanges(int[] nums) {
        List<String> summary = new ArrayList<>();
        int index = 0;
        while (index < nums.length) {
            StringBuilder str = new StringBuilder();
            str.append(nums[index]);
            int count = 0;
            while (index < nums.length - 1 && nums[index + 1] == (nums[index] + 1)) {
                index++;
                count++;
            }
            if (count > 0) {
                str.append("->").append(nums[index]);
            }
            summary.add(str.toString());
            index++;
        }
        return summary;
    }

}































































































import java.util.ArrayList;
import java.util.List;

/*
 * LeetCode 228: Summary Ranges
 *
 * Given a sorted array of unique integers, return the smallest sorted
 * list of ranges that covers all numbers exactly once.
 *
 * Example 1:
 * Input:  [0,1,2,4,5,7]
 * Output: ["0->2","4->5","7"]
 *
 * Explanation:
 * 0,1,2 are consecutive -> "0->2"
 * 4,5 are consecutive   -> "4->5"
 * 7 has no consecutive neighbor -> "7"
 *
 * Example 2:
 * Input:  [0,2,3,4,6,8,9]
 * Output: ["0","2->4","6","8->9"]
 *
 * Important properties:
 * 1. Input is already sorted in ascending order.
 * 2. All numbers are unique.
 * 3. Consecutive numbers belong to the same range.
 * 4. Non-consecutive numbers start a new range.
 * 5. A single number must be represented as "value", not "value->value".
 *
 * Key observation:
 * We only need to identify where consecutive sequences begin and end.
 *
 * We use Java records (Java 16+) for immutable range representation.
 * No Comparator or additional sorting is required because the input
 * is already sorted.
 */
class Solution {

    // Immutable representation of a range.
    private record Range(int start, int end) {

        // Format according to the problem's requirements.
        private String toOutputString() {
            if (start == end) {
                return String.valueOf(start);
            }

            return start + "->" + end;
        }
    }

    // Helper to format a range without creating an intermediate object.
    private static String formatRange(int start, int end) {
        if (start == end) {
            return String.valueOf(start);
        }

        return start + "->" + end;
    }

    // ================================================================
    // APPROACH 1: SINGLE PASS + TRACK RANGE START AND PREVIOUS VALUE
    // ================================================================
    /*
     * Intuition:
     *
     * Since the array is sorted, consecutive numbers will always appear
     * next to each other.
     *
     * We only need two variables:
     *
     * rangeStart = first number of the current consecutive range.
     * previous   = last number currently belonging to the range.
     *
     * For every new number:
     *
     * Case 1: Current number is consecutive.
     *
     * current == previous + 1
     *
     * Extend the current range by updating previous.
     *
     * Case 2: Current number is NOT consecutive.
     *
     * current != previous + 1
     *
     * The previous range is complete.
     * Add it to the result.
     * Start a new range from the current number.
     *
     * Finally, add the last pending range after the loop.
     *
     * Example:
     *
     * nums = [0,1,2,4,5,7]
     *
     * Initially:
     * rangeStart = 0
     * previous = 0
     *
     * ITERATION 1:
     * current = 1
     *
     * 1 == 0 + 1
     * Consecutive.
     * previous = 1
     *
     * Current range: [0,1]
     *
     * ITERATION 2:
     * current = 2
     *
     * 2 == 1 + 1
     * Consecutive.
     * previous = 2
     *
     * Current range: [0,2]
     *
     * ITERATION 3:
     * current = 4
     *
     * 4 != 2 + 1
     * Gap detected.
     *
     * Finalize [0,2].
     * Add "0->2".
     *
     * Start a new range:
     * rangeStart = 4
     * previous = 4
     *
     * ITERATION 4:
     * current = 5
     *
     * 5 == 4 + 1
     * Consecutive.
     * previous = 5
     *
     * Current range: [4,5]
     *
     * ITERATION 5:
     * current = 7
     *
     * 7 != 5 + 1
     * Gap detected.
     *
     * Finalize [4,5].
     * Add "4->5".
     *
     * Start a new range:
     * rangeStart = 7
     * previous = 7
     *
     * After the loop:
     * Finalize [7,7].
     * Add "7".
     *
     * Result:
     * ["0->2","4->5","7"]
     *
     * IMPORTANT: WHY ADD THE LAST RANGE AFTER THE LOOP?
     *
     * A range is added only when a gap is detected.
     *
     * But consider:
     * nums = [1,2,3]
     *
     * Every number is consecutive.
     * No gap is encountered.
     *
     * Therefore, the loop never finalizes the range.
     * We must explicitly add the last pending range.
     *
     * IMPORTANT: WHY USE LONG IN THE CONSECUTIVE CHECK?
     *
     * Instead of:
     * current == previous + 1
     *
     * We use:
     * (long) current == (long) previous + 1
     *
     * This avoids integer overflow when previous is Integer.MAX_VALUE.
     *
     * Time Complexity:
     *
     * Let N = nums.length.
     *
     * 1. The loop processes elements from index 1 to N-1.
     *    Exactly N-1 iterations.
     *    O(N).
     *
     * 2. Every range is added exactly once.
     *    Across all ranges, total output construction is O(N).
     *
     * Overall: O(N).
     *
     * Space Complexity:
     * O(1) auxiliary space for rangeStart and previous.
     * O(K) output entries, where K is the number of ranges.
     *
     * Total including output: O(K), excluding the output strings' characters.
     *
     * When to use:
     * - BEST APPROACH for this problem.
     * - When input is already sorted.
     * - When you need to group consecutive values.
     * - Simple, efficient and easy to explain in interviews.
     */
    public List<String> summaryRangesSinglePass(int[] nums) {
        List<String> result = new ArrayList<>();

        if (nums.length == 0) {
            return result;
        }

        // First number starts the initial range.
        int rangeStart = nums[0];

        // Last number currently belonging to the range.
        int previous = nums[0];

        // Start from index 1 because nums[0] initializes the first range.
        for (int index = 1; index < nums.length; index++) {
            int current = nums[index];

            if ((long) current == (long) previous + 1) {
                // Current number is consecutive.
                // Extend the existing range.
                previous = current;
            } else {
                // A gap exists.
                // Finalize the previous consecutive range.
                result.add(formatRange(rangeStart, previous));

                // Start a new range from the current number.
                rangeStart = current;
                previous = current;
            }
        }

        // Finalize the last range because there may not be a gap afterward.
        result.add(formatRange(rangeStart, previous));

        return result;
    }

    // ================================================================
    // APPROACH 2: TWO POINTERS + FIND MAXIMAL CONSECUTIVE RUNS
    // ================================================================
    /*
     * Intuition:
     *
     * Instead of maintaining rangeStart and previous separately, use
     * two pointers to identify the boundaries of each consecutive run.
     *
     * startIndex = beginning of the current range.
     * endIndex   = end of the current range.
     *
     * Algorithm:
     *
     * 1. Initialize startIndex = 0.
     * 2. Set endIndex = startIndex.
     * 3. Keep extending endIndex while the next number is consecutive.
     * 4. Once a gap is found:
     *    - nums[startIndex] is the range start.
     *    - nums[endIndex] is the range end.
     * 5. Add the formatted range.
     * 6. Move startIndex to endIndex + 1.
     * 7. Repeat until all numbers are processed.
     *
     * The important difference from Approach 1:
     *
     * Approach 1 processes one element at a time and detects gaps.
     *
     * Approach 2 explicitly expands each maximal consecutive sequence
     * before moving to the next one.
     *
     * Example:
     *
     * nums = [0,1,2,4,5,7]
     *
     * Initially:
     * startIndex = 0
     * endIndex = 0
     *
     * ITERATION 1:
     *
     * nums[endIndex] = 0
     * nums[endIndex+1] = 1
     *
     * 1 == 0 + 1
     * Move endIndex = 1.
     *
     * nums[endIndex+1] = 2
     * 2 == 1 + 1
     * Move endIndex = 2.
     *
     * nums[endIndex+1] = 4
     * 4 != 2 + 1
     *
     * Consecutive sequence ends.
     *
     * Range:
     * [nums[0],nums[2]] = [0,2]
     *
     * Add "0->2".
     *
     * Move:
     * startIndex = 3.
     * endIndex = 3.
     *
     * ITERATION 2:
     *
     * nums[3] = 4
     * nums[4] = 5
     *
     * 5 == 4 + 1
     * Move endIndex = 4.
     *
     * Next value = 7.
     * 7 != 5 + 1.
     *
     * Range:
     * [4,5]
     *
     * Add "4->5".
     *
     * Move:
     * startIndex = 5.
     * endIndex = 5.
     *
     * ITERATION 3:
     *
     * Only one element remains: 7.
     *
     * endIndex cannot advance.
     *
     * Range:
     * [7,7]
     *
     * Add "7".
     *
     * Final result:
     * ["0->2","4->5","7"]
     *
     * WHY DOES THIS NOT BECOME O(N^2)?
     *
     * There is a while loop inside another while loop.
     * However, endIndex only moves forward.
     *
     * Every array element is visited by endIndex at most once.
     *
     * startIndex jumps directly to endIndex + 1.
     *
     * Across all iterations, the total number of endIndex increments
     * cannot exceed N-1.
     *
     * Therefore, total work is O(N), not O(N^2).
     *
     * Time Complexity:
     * O(N).
     *
     * Each element is examined at most a constant number of times.
     *
     * Space Complexity:
     * O(1) auxiliary space.
     * O(K) output entries.
     *
     * When to use:
     * - When you want to explicitly identify maximal consecutive groups.
     * - When similar problems require processing entire groups or segments.
     * - When extending the logic to calculate each group's length or sum.
     *
     * Both approaches have identical asymptotic complexity.
     * Approach 1 is slightly more concise.
     */
    public List<String> summaryRangesTwoPointers(int[] nums) {
        List<String> result = new ArrayList<>();

        int numberCount = nums.length;
        int startIndex = 0;

        while (startIndex < numberCount) {

            // Initially, the range contains only the starting element.
            int endIndex = startIndex;

            // Extend the range while consecutive numbers continue.
            while (endIndex + 1 < numberCount &&
                   (long) nums[endIndex + 1] == (long) nums[endIndex] + 1) {

                endIndex++;
            }

            // The maximal consecutive range is now identified.
            int rangeStart = nums[startIndex];
            int rangeEnd = nums[endIndex];

            // A singleton is formatted as "value".
            // A range with multiple values is formatted as "start->end".
            Range currentRange = new Range(rangeStart, rangeEnd);
            result.add(currentRange.toOutputString());

            // Move directly to the first element after this range.
            startIndex = endIndex + 1;
        }

        return result;
    }

    // ================================================================
    // APPROACH 3: BUILD RANGE RECORDS FIRST, THEN FORMAT OUTPUT
    // ================================================================
    /*
     * Intuition:
     *
     * This approach separates two responsibilities:
     *
     * 1. Identify consecutive ranges.
     * 2. Convert those ranges into strings.
     *
     * Instead of directly generating strings while scanning, we first
     * create a List<Range>.
     *
     * Example:
     *
     * nums = [0,1,2,4,5,7]
     *
     * First pass:
     *
     * List<Range>:
     * [
     *     Range(0,2),
     *     Range(4,5),
     *     Range(7,7)
     * ]
     *
     * Second pass:
     *
     * Convert each Range:
     * Range(0,2) -> "0->2"
     * Range(4,5) -> "4->5"
     * Range(7,7) -> "7"
     *
     * Result:
     * ["0->2","4->5","7"]
     *
     * Why might this separation be useful?
     *
     * Suppose another part of the application needs:
     * - Range start and end.
     * - Range length.
     * - Range membership checks.
     * - Different output formats.
     *
     * Keeping ranges as structured records makes these operations easier.
     *
     * Time Complexity:
     *
     * 1. Identify all consecutive groups: O(N).
     * 2. Convert K records into strings: O(K).
     *
     * Overall: O(N).
     *
     * Space Complexity:
     * O(K) for the intermediate Range records.
     * O(K) for the result collection.
     *
     * When to use:
     * - When ranges need to be reused beyond string formatting.
     * - When separating data processing from presentation is valuable.
     * - When extending the problem with additional range operations.
     *
     * Disadvantage:
     * Uses an additional collection and pass.
     * Not necessary for the original LeetCode problem.
     */
    public List<String> summaryRangesUsingRecords(int[] nums) {
        List<Range> ranges = new ArrayList<>();

        int numberCount = nums.length;
        int startIndex = 0;

        // PHASE 1: Identify consecutive ranges.
        while (startIndex < numberCount) {

            int endIndex = startIndex;

            // Find the end of the current consecutive sequence.
            while (endIndex + 1 < numberCount &&
                   (long) nums[endIndex + 1] == (long) nums[endIndex] + 1) {
                endIndex++;
            }

            // Store the range as a structured record.
            ranges.add(
                new Range(
                    nums[startIndex],
                    nums[endIndex]
                )
            );

            // Continue from the next unprocessed number.
            startIndex = endIndex + 1;
        }

        // PHASE 2: Convert records into the required string representation.
        List<String> result = new ArrayList<>(ranges.size());

        for (Range range : ranges) {
            result.add(range.toOutputString());
        }

        return result;
    }

    // ================================================================
    // LEETCODE SUBMISSION METHOD
    // ================================================================
    /*
     * Use the single-pass solution.
     *
     * The input is already sorted and contains unique values.
     * There is no reason to sort again or use a TreeMap, HashMap or Heap.
     *
     * Time: O(N).
     * Auxiliary space: O(1), excluding output.
     */
    public List<String> summaryRanges(int[] nums) {
        return summaryRangesSinglePass(nums);
    }

    // ================================================================
    // EDGE CASES
    // ================================================================
    /*
     * CASE 1: Empty input
     *
     * nums = []
     * Output = []
     *
     * CASE 2: Single element
     *
     * nums = [5]
     * Output = ["5"]
     *
     * CASE 3: All consecutive
     *
     * nums = [1,2,3,4,5]
     * Output = ["1->5"]
     *
     * CASE 4: No consecutive elements
     *
     * nums = [1,3,5,7]
     * Output = ["1","3","5","7"]
     *
     * CASE 5: Multiple consecutive groups
     *
     * nums = [0,1,2,4,5,7,8,9]
     * Output = ["0->2","4->5","7->9"]
     *
     * CASE 6: Negative numbers
     *
     * nums = [-5,-4,-3,0,1,3]
     * Output = ["-5->-3","0->1","3"]
     *
     * CASE 7: Integer boundaries
     *
     * nums = [Integer.MAX_VALUE-1,Integer.MAX_VALUE]
     * Output = ["2147483646->2147483647"]
     *
     * Using long in the consecutive check prevents overflow when
     * adding 1 to Integer.MAX_VALUE.
     */

    // ================================================================
    // APPROACH COMPARISON
    // ================================================================
    /*
     * Let:
     * N = number of elements.
     * K = number of resulting ranges.
     *
     * +-----------------------------+------------------+----------------+
     * | Approach                    | Time             | Auxiliary Space|
     * +-----------------------------+------------------+----------------+
     * | Single Pass                 | O(N)             | O(1)           |
     * | Two Pointers                | O(N)             | O(1)           |
     * | Range Records + Formatting  | O(N)             | O(K)           |
     * +-----------------------------+------------------+----------------+
     *
     * Output space O(K) is excluded from auxiliary space.
     *
     * WHICH APPROACH SHOULD YOU USE?
     *
     * 1. SINGLE PASS:
     *    BEST APPROACH.
     *    Maintain rangeStart and previous.
     *    Finalize a range whenever a gap is found.
     *    Simple and efficient.
     *
     * 2. TWO POINTERS:
     *    Equally optimal.
     *    Explicitly expands each maximal consecutive sequence.
     *    Useful when processing groups or segments.
     *
     * 3. RANGE RECORDS:
     *    Useful when range information is needed separately from its
     *    string representation.
     *    Slightly more space because of the intermediate collection.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Explain the key observation:
     *
     * "Since the input is sorted, all consecutive values appear next
     * to each other. I can maintain the start of the current range and
     * extend it until I encounter a gap. At that point, I finalize
     * the range and start another one."
     *
     * Complexity:
     * O(N) time and O(1) auxiliary space.
     *
     * IMPORTANT CONNECTION TO OTHER INTERVAL PROBLEMS:
     *
     * Summary Ranges:
     *     Sorted Array + Consecutive Grouping.
     *
     * Merge Intervals:
     *     Sort + Greedy + Merge Overlapping Ranges.
     *
     * Remove Covered Intervals:
     *     Sort + Greedy + Maximum End.
     *
     * Count Days Without Meetings:
     *     Sort + Greedy + Gap Counting.
     *
     * Data Stream as Disjoint Intervals:
     *     TreeMap + Dynamic Interval Merging.
     *
     * Employee Free Time:
     *     K-Way Merge + Min Heap.
     *
     * CORE INTERVIEW INSIGHT:
     *
     * Whenever the input is sorted and the problem asks you to group
     * consecutive elements:
     *
     * 1. Maintain the beginning of the current group.
     * 2. Compare the current element with the previous element.
     * 3. Extend the group when the required relationship holds.
     * 4. Finalize the group when the relationship breaks.
     * 5. Remember to finalize the last group after the loop.
     *
     * Do not introduce sorting, binary search, TreeMap or PriorityQueue
     * when a single linear scan is sufficient.
     */
}



