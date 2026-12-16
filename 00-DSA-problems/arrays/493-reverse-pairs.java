class ReversePairs {

    // Approach 1: Brute Force - O(n^2) time, O(1) space
    public int reversePairsBruteForce(int[] nums) {
        int count = 0;
        int n = nums.length;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                // Check if arr[i] > 2 * arr[j]
                // Use long to avoid integer overflow
                if ((long) nums[i] > 2L * (long) nums[j]) {
                    count++;
                }
            }
        }

        return count;
    }

    // Approach 2: Merge Sort Based - O(n log n) time, O(n) space
    public int reversePairsMergeSort(int[] nums) {
        return mergeSort(nums, 0, nums.length - 1);
    }

    private int mergeSort(int[] nums, int left, int right) {
        if (left >= right) {
            return 0;
        }

        int mid = left + (right - left) / 2;
        int count = 0;

        // Count reverse pairs in left and right halves
        count += mergeSort(nums, left, mid);
        count += mergeSort(nums, mid + 1, right);

        // Count reverse pairs across the two halves
        count += countReversePairs(nums, left, mid, right);

        // Merge the two sorted halves
        merge(nums, left, mid, right);

        return count;
    }

    private int countReversePairs(int[] nums, int left, int mid, int right) {
        int count = 0;
        int j = mid + 1;

        // For each element in left half, count elements in right half
        // that satisfy the condition
        for (int i = left; i <= mid; i++) {
            while (j <= right && (long) nums[i] > 2L * (long) nums[j]) {
                j++;
            }
            count += (j - (mid + 1));
        }

        return count;
    }

    private void merge(int[] nums, int left, int mid, int right) {
        int[] temp = new int[right - left + 1];
        int i = left, j = mid + 1, k = 0;

        while (i <= mid && j <= right) {
            if (nums[i] <= nums[j]) {
                temp[k++] = nums[i++];
            } else {
                temp[k++] = nums[j++];
            }
        }

        while (i <= mid) {
            temp[k++] = nums[i++];
        }

        while (j <= right) {
            temp[k++] = nums[j++];
        }

        for (i = left, k = 0; i <= right; i++, k++) {
            nums[i] = temp[k];
        }
    }

    // Approach 3: Using Binary Indexed Tree (Fenwick Tree)
    // O(n log n) time, O(n) space
    public int reversePairsBIT(int[] nums) {
        int n = nums.length;
        if (n == 0)
            return 0;

        // Create array with all values and 2*values for coordinate compression
        long[] allValues = new long[n * 2];
        for (int i = 0; i < n; i++) {
            allValues[i] = nums[i];
            allValues[i + n] = 2L * nums[i];
        }

        // Sort and compress coordinates
        java.util.Arrays.sort(allValues);
        java.util.Map<Long, Integer> compress = new java.util.HashMap<>();
        int idx = 0;
        for (long val : allValues) {
            if (!compress.containsKey(val)) {
                compress.put(val, ++idx);
            }
        }

        int[] bit = new int[idx + 2];
        int count = 0;

        // Process from right to left
        for (int i = n - 1; i >= 0; i--) {
            // Query how many numbers are less than nums[i]
            count += query(bit, compress.get((long) nums[i]) - 1);
            // Update with 2*nums[i]
            update(bit, compress.get(2L * nums[i]));
        }

        return count;
    }

    private void update(int[] bit, int idx) {
        while (idx < bit.length) {
            bit[idx]++;
            idx += idx & (-idx);
        }
    }

    private int query(int[] bit, int idx) {
        int sum = 0;
        while (idx > 0) {
            sum += bit[idx];
            idx -= idx & (-idx);
        }
        return sum;
    }

    // Test cases
    public static void main(String[] args) {
        ReversePairs solution = new ReversePairs();

        // Test case 1
        int[] nums1 = { 1, 3, 2, 3, 1 };
        System.out.println("Test 1: " + solution.reversePairsMergeSort(nums1)); // Expected: 2

        // Test case 2
        int[] nums2 = { 2, 4, 3, 5, 1 };
        System.out.println("Test 2: " + solution.reversePairsMergeSort(nums2)); // Expected: 3

        // Test case 3
        int[] nums3 = { 5, 4, 3, 2, 1 };
        System.out.println("Test 3: " + solution.reversePairsMergeSort(nums3)); // Expected: 4

        // Test case 4 - Edge case with large numbers
        int[] nums4 = { 2147483647, 2147483647, 2147483647, 2147483647, 2147483647, 2147483647 };
        System.out.println("Test 4: " + solution.reversePairsMergeSort(nums4)); // Expected: 0
    }
}

























































/*
 * LeetCode 493: Reverse Pairs
 *
 * A reverse pair is a pair of indices (i, j) satisfying:
 *
 *      i < j
 *      nums[i] > 2 * nums[j]
 *
 *
 * APPROACH: MERGE SORT + TWO POINTERS
 *
 * Time Complexity:  O(n log n)
 * Space Complexity: O(n)
 *
 *
 * CORE IDEA:
 *
 * Divide the array into two halves.
 *
 * 1. Count reverse pairs completely inside the left half.
 * 2. Count reverse pairs completely inside the right half.
 * 3. Count reverse pairs crossing the two halves.
 * 4. Merge both sorted halves.
 *
 * Why can we count cross pairs efficiently?
 *
 * After the two recursive calls, both halves are independently
 * sorted in ascending order.
 *
 * Left:  [1, 3, 5]
 * Right: [1, 2, 3]
 *
 * We need to count pairs satisfying:
 *
 *      leftValue > 2 * rightValue
 *
 * Since both halves are sorted, we can use a two-pointer technique.
 *
 *
 * IMPORTANT:
 *
 * We must count cross pairs BEFORE merging the two halves.
 * Otherwise, we would lose the distinction between the original
 * left and right halves.
 */
class Solution {

    public int reversePairs(int[] nums) {

        // An empty array or an array with one element cannot
        // contain a pair of indices satisfying i < j.
        if (nums == null || nums.length < 2) {
            return 0;
        }

        /*
         * Allocate ONE temporary array for the entire merge sort.
         *
         * Why?
         *
         * Every merge operation can reuse this same array.
         * This avoids repeatedly allocating temporary arrays
         * during recursive calls.
         *
         * Its size is n, so auxiliary array space is O(n).
         */
        int[] temp = new int[nums.length];

        /*
         * Array indices range from:
         *
         *      0 to nums.length - 1
         *
         * Therefore, the initial range is:
         *
         *      [0, nums.length - 1]
         *
         * Use long internally because the number of pairs can
         * become large.
         */
        long totalReversePairs =
                sortAndCount(nums, temp, 0, nums.length - 1);

        /*
         * LeetCode's method signature requires an int.
         *
         * Under LeetCode 493 constraints (n <= 50,000), the
         * maximum possible number of pairs is:
         *
         *      n * (n - 1) / 2
         *      = 50,000 * 49,999 / 2
         *      = 1,249,975,000
         *
         * This fits within the int range.
         *
         * For a general-purpose implementation without this
         * constraint, expose a long return type instead.
         */
        return (int) totalReversePairs;
    }


    /*
     * Recursively:
     *
     * 1. Sort and count the left half.
     * 2. Sort and count the right half.
     * 3. Count cross-half reverse pairs.
     * 4. Merge the two sorted halves.
     *
     * Returns the total number of reverse pairs inside [low, high].
     *
     * IMPORTANT:
     *
     * After this method returns, nums[low ... high] is sorted
     * in ascending order.
     */
    private long sortAndCount(
            int[] nums,
            int[] temp,
            int low,
            int high) {

        /*
         * Base case:
         *
         * [low, high] contains zero or one element.
         *
         * Such a range cannot contain a reverse pair because
         * we need two different indices i and j with i < j.
         *
         * Using >= handles both an empty range and a single
         * element range.
         */
        if (low >= high) {
            return 0L;
        }

        /*
         * Find the midpoint.
         *
         * Equivalent to (low + high) / 2, but this expression
         * avoids potential integer overflow in low + high.
         *
         * The range is divided into:
         *
         * Left half:  [low, mid]
         * Right half: [mid + 1, high]
         *
         * Why mid + 1?
         *
         * Both ranges use inclusive endpoints.
         * The left range ends at mid, so the next index starts
         * immediately after mid.
         */
        int mid = low + (high - low) / 2;


        // STEP 1: Count reverse pairs completely inside the left half.
        //
        // After this call, nums[low ... mid] is sorted.
        long count = sortAndCount(nums, temp, low, mid);


        // STEP 2: Count reverse pairs completely inside the right half.
        //
        // After this call, nums[mid + 1 ... high] is sorted.
        count += sortAndCount(nums, temp, mid + 1, high);


        /*
         * STEP 3: Count cross-half reverse pairs.
         *
         * We only consider pairs where:
         *
         *      i belongs to the left half.
         *      j belongs to the right half.
         *
         * Both halves are already sorted because of the
         * recursive calls above.
         */
        count += countCrossPairs(nums, low, mid, high);


        /*
         * STEP 4: Merge both sorted halves.
         *
         * After merging, the entire range [low, high] is sorted.
         *
         * This sorted range will be used by the parent recursive
         * call when it counts its own cross-half pairs.
         */
        merge(nums, temp, low, mid, high);


        return count;
    }


    /*
     * COUNT CROSS-HALF REVERSE PAIRS
     *
     * We need to count pairs satisfying:
     *
     *      nums[i] > 2 * nums[j]
     *
     * where:
     *
     *      low <= i <= mid
     *      mid + 1 <= j <= high
     *
     *
     * EXAMPLE:
     *
     * Left half:  [1, 3, 5]
     * Right half: [1, 2, 3]
     *
     * We iterate through the LEFT half.
     *
     * For each left element, count how many elements in the
     * RIGHT half satisfy:
     *
     *      leftValue > 2 * rightValue
     *
     * Because the right half is sorted, valid right elements
     * always form a PREFIX.
     *
     *
     * WHY A PREFIX?
     *
     * Consider leftValue = 5:
     *
     * Right half: [1, 2, 3]
     *
     *      5 > 2 * 1  -> true
     *      5 > 2 * 2  -> true
     *      5 > 2 * 3  -> false
     *
     * Therefore:
     *
     *      Valid right elements = [1, 2]
     *
     * They form a continuous prefix of the sorted right half.
     *
     *
     * WHY DOES THE RIGHT POINTER NEVER MOVE BACKWARDS?
     *
     * The left half is sorted:
     *
     *      1 <= 3 <= 5
     *
     * As we move through the left half, leftValue can only
     * increase or remain equal.
     *
     * Therefore, the condition:
     *
     *      leftValue > 2 * rightValue
     *
     * can become true for additional right elements.
     *
     * Previously valid right elements remain valid.
     *
     * Consequently, the boundary of the valid right prefix
     * can only move FORWARD.
     *
     * We do not need to reset the right pointer for each
     * left element.
     *
     * This is what makes the counting operation O(n)
     * instead of O(n * n).
     */
    private long countCrossPairs(
            int[] nums,
            int low,
            int mid,
            int high) {

        long count = 0L;

        /*
         * First index of the right half.
         *
         * Left half:  [low, mid]
         * Right half: [mid + 1, high]
         *
         * Because mid is included in the left half,
         * the right half starts at mid + 1.
         */
        int rightStart = mid + 1;


        /*
         * This pointer represents:
         *
         *      The FIRST right-side index that DOES NOT
         *      satisfy the reverse-pair condition for the
         *      current left element.
         *
         * Initially, no right elements have been checked,
         * so it starts at rightStart.
         *
         * IMPORTANT:
         *
         * Declare this pointer OUTSIDE the for loop.
         * Do not reset it for every left element.
         */
        int firstNonMatchingRightIndex = rightStart;


        /*
         * Process every element in the LEFT half.
         *
         * The condition is <= mid because mid is an
         * inclusive boundary.
         */
        for (int leftIndex = low;
             leftIndex <= mid;
             leftIndex++) {

            /*
             * Move the right pointer while the current
             * right element satisfies:
             *
             *      nums[leftIndex] > 2 * nums[rightIndex]
             *
             * Why use 2L?
             *
             * nums[rightIndex] is an int.
             *
             * Multiplying two ints can overflow before the
             * comparison happens.
             *
             * 2L forces the multiplication to happen using long.
             *
             * Casting is important for correctness when array
             * elements contain large positive or negative values.
             */
            while (firstNonMatchingRightIndex <= high
                    && (long) nums[leftIndex]
                    > 2L * nums[firstNonMatchingRightIndex]) {

                firstNonMatchingRightIndex++;
            }


            /*
             * At this point:
             *
             * All right elements BEFORE firstNonMatchingRightIndex
             * satisfy the reverse-pair condition.
             *
             * All right elements FROM firstNonMatchingRightIndex
             * onwards do not satisfy the condition.
             *
             * The valid right-side indices are:
             *
             *      rightStart,
             *      rightStart + 1,
             *      ...
             *      firstNonMatchingRightIndex - 1
             *
             *
             * HOW MANY ELEMENTS ARE IN THIS PREFIX?
             *
             *      firstNonMatchingRightIndex - rightStart
             *
             * Example:
             *
             *      rightStart = 3
             *      firstNonMatchingRightIndex = 5
             *
             * Valid indices:
             *
             *      3, 4
             *
             * Number of elements:
             *
             *      5 - 3 = 2
             *
             *
             * WHY NO +1 HERE?
             *
             * firstNonMatchingRightIndex is EXCLUSIVE.
             *
             * The last valid index is one less than that
             * pointer, so subtracting the start index directly
             * already gives the correct count.
             *
             *
             * If the pointer reaches high + 1:
             *
             *      count = (high + 1) - rightStart
             *
             * This correctly counts every element in the
             * right half.
             */
            long validRightElements =
                    firstNonMatchingRightIndex - rightStart;

            count += validRightElements;
        }

        return count;
    }


    /*
     * MERGE TWO SORTED HALVES
     *
     * Before calling this method:
     *
     *      nums[low ... mid]       is sorted.
     *      nums[mid + 1 ... high]  is sorted.
     *
     * After calling this method:
     *
     *      nums[low ... high] is sorted.
     *
     * This is a standard merge operation from merge sort.
     */
    private void merge(
            int[] nums,
            int[] temp,
            int low,
            int mid,
            int high) {

        /*
         * Pointer for the left sorted half.
         *
         * The left half is [low, mid].
         */
        int leftPointer = low;


        /*
         * Pointer for the right sorted half.
         *
         * The right half is [mid + 1, high].
         */
        int rightPointer = mid + 1;


        /*
         * Pointer indicating where the next smallest element
         * should be written in the temporary array.
         *
         * We use the original array indices in temp rather
         * than starting from index 0.
         */
        int writePointer = low;


        /*
         * Compare the current elements of both halves.
         *
         * Move the smaller element into temp.
         *
         * Continue while BOTH halves still contain elements.
         *
         * <= mid and <= high are used because both ranges
         * have inclusive upper boundaries.
         */
        while (leftPointer <= mid && rightPointer <= high) {

            if (nums[leftPointer] <= nums[rightPointer]) {

                // Left element is smaller or equal.
                temp[writePointer] = nums[leftPointer];

                leftPointer++;

            } else {

                // Right element is smaller.
                temp[writePointer] = nums[rightPointer];

                rightPointer++;
            }

            writePointer++;
        }


        /*
         * The main loop stops when at least one half becomes empty.
         *
         * There may still be remaining elements in the left half.
         *
         * Copy them directly because they are already sorted.
         */
        while (leftPointer <= mid) {

            temp[writePointer] = nums[leftPointer];

            leftPointer++;
            writePointer++;
        }


        /*
         * Similarly, copy any remaining elements from the right half.
         */
        while (rightPointer <= high) {

            temp[writePointer] = nums[rightPointer];

            rightPointer++;
            writePointer++;
        }


        /*
         * Copy the merged range back into the original array.
         *
         * Why start at low?
         *
         * We used the original array indices when writing into temp.
         *
         * Therefore, the merged elements are stored in:
         *
         *      temp[low ... high]
         *
         * Why index <= high?
         *
         * high is an inclusive boundary.
         *
         * We must copy high itself as well.
         */
        for (int index = low; index <= high; index++) {

            nums[index] = temp[index];
        }
    }
}


/*
 * ================================================================
 * COMPLEXITY ANALYSIS
 * ================================================================
 *
 * LET n = NUMBER OF ELEMENTS IN THE ARRAY.
 *
 *
 * 1. TIME COMPLEXITY: O(n log n)
 *
 * Consider the recursive division.
 *
 *              n
 *           /     \
 *         n/2     n/2
 *        /  \     /  \
 *      n/4  n/4 n/4  n/4
 *
 * The array is divided approximately log2(n) times.
 *
 * At every recursion level, we perform two linear operations:
 *
 * A. COUNT CROSS PAIRS:
 *
 * The left pointer processes at most n elements.
 * The right pointer moves forward at most n times.
 *
 * Therefore, cross-pair counting is O(n) for a range of size n.
 *
 * The right pointer is NOT reset for every left element.
 * This is critical.
 *
 * If we reset the pointer for every left element, counting
 * could become O(n^2) for a range.
 *
 *
 * B. MERGING:
 *
 * Every element is visited and copied at most once.
 *
 * Therefore, merging takes O(n).
 *
 *
 * Work at each recursion level:
 *
 *      O(n) for counting + O(n) for merging
 *      = O(n)
 *
 * Number of levels:
 *
 *      O(log n)
 *
 * Total:
 *
 *      O(n) * O(log n)
 *      = O(n log n)
 *
 *
 * Equivalently, the recurrence is:
 *
 *      T(n) = 2T(n / 2) + O(n)
 *
 * By the Master Theorem:
 *
 *      T(n) = O(n log n)
 *
 *
 * 2. AUXILIARY SPACE: O(n)
 *
 * A. Temporary array:
 *
 *      int[] temp = new int[n]
 *
 *      O(n) space.
 *
 * B. Recursion stack:
 *
 * The recursion divides the array approximately in half
 * at every level.
 *
 * Maximum recursion depth:
 *
 *      O(log n)
 *
 * Therefore, recursion stack space is O(log n).
 *
 * Total auxiliary space:
 *
 *      O(n) + O(log n)
 *      = O(n)
 *
 *
 * IMPORTANT:
 *
 * We reuse one temporary array throughout the algorithm.
 * We do not allocate a new temporary array for every merge.
 *
 *
 * 3. INPUT ARRAY MODIFICATION
 *
 * The algorithm sorts the original nums array in ascending order.
 *
 * If the original order must be preserved, pass a copy of the
 * input array instead.
 */









































/*
 * LeetCode 493: Reverse Pairs
 *
 * A reverse pair is a pair of indices (i, j) satisfying:
 *
 *      i < j
 *      nums[i] > 2 * nums[j]
 *
 * We use Merge Sort to solve this in O(n log n) time.
 *
 *
 * IMPORTANT:
 *
 * During merge sort, after recursively sorting both halves:
 *
 *      Left half:  nums[low ... mid]
 *      Right half: nums[mid + 1 ... high]
 *
 * Both halves are independently sorted in ascending order.
 *
 * We need to count pairs where:
 *
 *      i belongs to the left half
 *      j belongs to the right half
 *
 * We have TWO different ways to count these cross-half pairs.
 *
 * Both are correct.
 *
 * ================================================================
 * VARIANT 1: FIX LEFT ELEMENT, MOVE RIGHT POINTER
 * ================================================================
 *
 *      for each left element:
 *
 *          while (rightPointer satisfies reverse pair condition):
 *              rightPointer++;
 *
 *          count += rightPointer - rightStart;
 *
 *
 * ================================================================
 * VARIANT 2: FIX RIGHT ELEMENT, MOVE LEFT POINTER
 * ================================================================
 *
 *      for each right element:
 *
 *          while (leftPointer does NOT satisfy reverse pair condition):
 *              leftPointer++;
 *
 *          count += mid - leftPointer + 1;
 *
 *
 * Both achieve O(n) time for cross-pair counting.
 */
class Solution {

    public int reversePairs(int[] nums) {

        if (nums == null || nums.length < 2) {
            return 0;
        }

        // One reusable temporary array for the entire merge sort.
        int[] temp = new int[nums.length];

        long result = mergeSort(nums, temp, 0, nums.length - 1);

        return (int) result;
    }


    /*
     * MERGE SORT
     *
     * Returns the number of reverse pairs in [low, high].
     *
     * Also ensures that nums[low ... high] is sorted
     * before returning.
     */
    private long mergeSort(
            int[] nums,
            int[] temp,
            int low,
            int high) {

        // Zero or one element cannot form a reverse pair.
        if (low >= high) {
            return 0L;
        }

        int mid = low + (high - low) / 2;

        // Step 1: Count reverse pairs inside the left half.
        long count = mergeSort(nums, temp, low, mid);

        // Step 2: Count reverse pairs inside the right half.
        count += mergeSort(nums, temp, mid + 1, high);


        /*
         * Step 3: Count reverse pairs crossing the two halves.
         *
         * CHOOSE EITHER VARIANT 1 OR VARIANT 2.
         *
         * Do NOT call both methods because that would count
         * the same cross pairs twice.
         */


        // VARIANT 1: Fix LEFT element, move RIGHT pointer.
        count += countCrossPairsLeftToRight(nums, low, mid, high);


        // VARIANT 2: Fix RIGHT element, move LEFT pointer.
        //
        // To use this variant instead, comment out the
        // Variant 1 line above and uncomment this line.
        //
        // count += countCrossPairsRightToLeft(nums, low, mid, high);


        /*
         * Step 4: Merge the two sorted halves.
         *
         * Counting MUST happen before merging because we need
         * to distinguish the original left and right halves.
         */
        merge(nums, temp, low, mid, high);

        return count;
    }


    // ================================================================
    // VARIANT 1: FIX LEFT ELEMENT, MOVE RIGHT POINTER
    // ================================================================

    /*
     * THIS IS YOUR ORIGINAL IMPLEMENTATION.
     *
     * Core idea:
     *
     * Fix an element in the LEFT half.
     * Count how many elements in the RIGHT half satisfy:
     *
     *      nums[leftIndex] > 2 * nums[rightIndex]
     *
     *
     * EXAMPLE:
     *
     * Left:  [1, 3, 5]
     * Right: [1, 2, 3]
     *
     *
     * DRY RUN:
     *
     * rightStart = 3
     * rightPointer = 3
     *
     *
     * ITERATION 1:
     *
     * leftValue = 1
     *
     * Check:
     *
     *      1 > 2 * 1 ?
     *
     *      1 > 2 -> false
     *
     * rightPointer remains at index 3.
     *
     * Valid right elements = 0
     *
     * Count = 3 - 3 = 0
     *
     *
     * ITERATION 2:
     *
     * leftValue = 3
     *
     * Check:
     *
     *      3 > 2 * 1 ?
     *
     *      3 > 2 -> true
     *
     * Move rightPointer from index 3 to index 4.
     *
     * Now:
     *
     *      3 > 2 * 2 ?
     *
     *      3 > 4 -> false
     *
     * Stop.
     *
     * Valid right elements:
     *
     *      [1]
     *
     * Count = 4 - 3 = 1
     *
     *
     * ITERATION 3:
     *
     * leftValue = 5
     *
     * IMPORTANT:
     *
     * We DO NOT reset rightPointer to index 3.
     *
     * It is already at index 4.
     *
     * Check:
     *
     *      5 > 2 * 2 ?
     *
     *      5 > 4 -> true
     *
     * Move rightPointer to index 5.
     *
     * Now:
     *
     *      5 > 2 * 3 ?
     *
     *      5 > 6 -> false
     *
     * Stop.
     *
     * Valid right elements:
     *
     *      [1, 2]
     *
     * Count = 5 - 3 = 2
     *
     *
     * TOTAL:
     *
     *      0 + 1 + 2 = 3 reverse pairs.
     *
     *
     * WHY DOES THE RIGHT POINTER ONLY MOVE FORWARD?
     *
     * The left half is sorted:
     *
     *      [1, 3, 5]
     *
     * As leftValue increases, more right-side elements
     * can potentially satisfy:
     *
     *      leftValue > 2 * rightValue
     *
     * Therefore, the boundary of the valid right-side
     * prefix can only move forward.
     *
     * We never need to move rightPointer backwards.
     */
    private long countCrossPairsLeftToRight(
            int[] nums,
            int low,
            int mid,
            int high) {

        long count = 0L;

        /*
         * First index of the right half.
         *
         * Left:  [low, mid]
         * Right: [mid + 1, high]
         *
         * Therefore:
         */
        int rightStart = mid + 1;


        /*
         * This pointer identifies the FIRST right-side element
         * that does NOT satisfy the reverse-pair condition
         * for the current left element.
         *
         * Initially, no elements have been processed.
         *
         * Therefore, it starts at rightStart.
         *
         * IMPORTANT:
         *
         * Declare this OUTSIDE the for loop.
         *
         * If declared inside, it would reset for every left
         * element, destroying the two-pointer optimization.
         */
        int rightPointer = rightStart;


        // Fix each element in the left half.
        for (int leftIndex = low; leftIndex <= mid; leftIndex++) {

            /*
             * Find the first right-side element that does not
             * satisfy:
             *
             *      nums[leftIndex] > 2 * nums[rightPointer]
             *
             * Every element BEFORE rightPointer is valid.
             */
            while (rightPointer <= high
                    && (long) nums[leftIndex] > 2L * nums[rightPointer]) {

                rightPointer++;
            }


            /*
             * COUNT CALCULATION
             *
             * Valid right-side indices:
             *
             *      rightStart
             *      rightStart + 1
             *      ...
             *      rightPointer - 1
             *
             * Why does rightPointer itself not get included?
             *
             * Because it is the FIRST NON-MATCHING index.
             *
             *
             * Number of valid elements:
             *
             *      rightPointer - rightStart
             *
             *
             * Example:
             *
             *      rightStart  = 3
             *      rightPointer = 5
             *
             * Valid indices = 3, 4
             *
             * Number = 5 - 3 = 2
             *
             *
             * WHY NO +1?
             *
             * Because rightPointer represents an exclusive
             * boundary. The subtraction already gives the
             * number of elements.
             */
            count += (rightPointer - rightStart);
        }

        return count;
    }


    // ================================================================
    // VARIANT 2: FIX RIGHT ELEMENT, MOVE LEFT POINTER
    // ================================================================

    /*
     * THIS IS THE APPROACH IN YOUR PASTED FILE'S APPROACH 2 AND 3.
     *
     * Core idea:
     *
     * Fix an element in the RIGHT half.
     *
     * Find all elements in the LEFT half satisfying:
     *
     *      nums[leftIndex] > 2 * nums[rightIndex]
     *
     *
     * EXAMPLE:
     *
     * Left:  [1, 3, 5]
     * Right: [1, 2, 3]
     *
     *
     * DRY RUN:
     *
     * leftPointer = 0
     *
     *
     * ITERATION 1:
     *
     * rightValue = 1
     *
     * We need:
     *
     *      leftValue > 2 * 1
     *
     *      leftValue > 2
     *
     * Start from the beginning of the left half.
     *
     * Check:
     *
     *      1 <= 2 -> true
     *
     * Move leftPointer to index 1.
     *
     * Check:
     *
     *      3 <= 2 -> false
     *
     * Stop.
     *
     * Valid left elements:
     *
     *      [3, 5]
     *
     * Count = mid - leftPointer + 1
     *
     *       = 2 - 1 + 1
     *
     *       = 2
     *
     *
     * ITERATION 2:
     *
     * rightValue = 2
     *
     * We need:
     *
     *      leftValue > 2 * 2
     *
     *      leftValue > 4
     *
     * IMPORTANT:
     *
     * Do not reset leftPointer to index 0.
     *
     * It is already at index 1.
     *
     * Check:
     *
     *      3 <= 4 -> true
     *
     * Move leftPointer to index 2.
     *
     * Check:
     *
     *      5 <= 4 -> false
     *
     * Stop.
     *
     * Valid left elements:
     *
     *      [5]
     *
     * Count = 2 - 2 + 1 = 1
     *
     *
     * ITERATION 3:
     *
     * rightValue = 3
     *
     * We need:
     *
     *      leftValue > 2 * 3
     *
     *      leftValue > 6
     *
     * Check:
     *
     *      5 <= 6 -> true
     *
     * Move leftPointer to index 3.
     *
     * Now leftPointer = mid + 1.
     *
     * No valid left elements remain.
     *
     * Count = 2 - 3 + 1 = 0
     *
     *
     * TOTAL:
     *
     *      2 + 1 + 0 = 3 reverse pairs.
     *
     *
     * WHY DOES THE LEFT POINTER ONLY MOVE FORWARD?
     *
     * The right half is sorted:
     *
     *      [1, 2, 3]
     *
     * As rightValue increases, the threshold:
     *
     *      2 * rightValue
     *
     * also increases.
     *
     * Therefore, more elements in the sorted left half
     * become INVALID because they satisfy:
     *
     *      leftValue <= 2 * rightValue
     *
     * The boundary between invalid and valid elements
     * moves only forward.
     *
     * We never need to move leftPointer backwards.
     */
    private long countCrossPairsRightToLeft(
            int[] nums,
            int low,
            int mid,
            int high) {

        long count = 0L;


        /*
         * Points to the FIRST element in the left half that
         * satisfies the reverse-pair condition for the
         * current right element.
         *
         * Initially, start from the beginning of the left half.
         */
        int leftPointer = low;


        // Fix each element in the right half.
        for (int rightIndex = mid + 1;
             rightIndex <= high;
             rightIndex++) {

            /*
             * Move leftPointer past elements that DO NOT
             * satisfy the reverse-pair condition.
             *
             * Original condition:
             *
             *      nums[leftPointer] > 2 * nums[rightIndex]
             *
             * Its negation is:
             *
             *      nums[leftPointer] <= 2 * nums[rightIndex]
             *
             * Therefore, while this condition is true,
             * the current left element is NOT a valid pair.
             *
             * Move forward until we find the first valid element.
             */
            while (leftPointer <= mid
                    && (long) nums[leftPointer] <= 2L * nums[rightIndex]) {

                leftPointer++;
            }


            /*
             * COUNT CALCULATION
             *
             * Because the left half is sorted:
             *
             * Every element BEFORE leftPointer is INVALID.
             *
             * Every element FROM leftPointer through mid is VALID.
             *
             *
             * Valid left-side indices:
             *
             *      leftPointer
             *      leftPointer + 1
             *      ...
             *      mid
             *
             *
             * Number of elements:
             *
             *      mid - leftPointer + 1
             *
             *
             * WHY +1?
             *
             * Both leftPointer and mid are INCLUDED.
             *
             * For an inclusive range [start, end]:
             *
             *      Number of elements = end - start + 1
             *
             *
             * Example:
             *
             *      leftPointer = 1
             *      mid = 2
             *
             * Valid indices = 1, 2
             *
             * Count = 2 - 1 + 1 = 2
             *
             *
             * WHAT IF leftPointer = mid + 1?
             *
             * This means every left element is invalid.
             *
             * Count becomes:
             *
             *      mid - (mid + 1) + 1
             *
             *      = 0
             *
             * This is why we do not need an additional
             * condition around the count calculation.
             */
            count += (mid - leftPointer + 1);
        }

        return count;
    }


    // ================================================================
    // MERGE TWO SORTED HALVES
    // ================================================================

    /*
     * Merge:
     *
     *      Left:  nums[low ... mid]
     *      Right: nums[mid + 1 ... high]
     *
     * Both halves are already sorted.
     *
     * Result:
     *
     *      nums[low ... high] becomes sorted.
     */
    private void merge(
            int[] nums,
            int[] temp,
            int low,
            int mid,
            int high) {

        int leftPointer = low;
        int rightPointer = mid + 1;

        int writePointer = low;


        // Compare and copy the smaller element.
        while (leftPointer <= mid && rightPointer <= high) {

            if (nums[leftPointer] <= nums[rightPointer]) {

                temp[writePointer++] = nums[leftPointer++];

            } else {

                temp[writePointer++] = nums[rightPointer++];
            }
        }


        // Copy remaining left-side elements.
        while (leftPointer <= mid) {

            temp[writePointer++] = nums[leftPointer++];
        }


        // Copy remaining right-side elements.
        while (rightPointer <= high) {

            temp[writePointer++] = nums[rightPointer++];
        }


        // Copy the merged range back to the original array.
        for (int index = low; index <= high; index++) {

            nums[index] = temp[index];
        }
    }
}


/*
 * ================================================================
 * COMPARISON OF BOTH CROSS-PAIR COUNTING VARIANTS
 * ================================================================
 *
 * Example:
 *
 *      Left:  [1, 3, 5]
 *      Right: [1, 2, 3]
 *
 *
 * VARIANT 1: FIX LEFT, MOVE RIGHT
 *
 *      left = 1  -> valid right elements = 0
 *      left = 3  -> valid right elements = 1
 *      left = 5  -> valid right elements = 2
 *
 *      Total = 3
 *
 *      Count formula:
 *
 *          rightPointer - rightStart
 *
 *
 * VARIANT 2: FIX RIGHT, MOVE LEFT
 *
 *      right = 1 -> valid left elements = 2
 *      right = 2 -> valid left elements = 1
 *      right = 3 -> valid left elements = 0
 *
 *      Total = 3
 *
 *      Count formula:
 *
 *          mid - leftPointer + 1
 *
 *
 * ================================================================
 * WHY BOTH ARE O(n)
 * ================================================================
 *
 * VARIANT 1:
 *
 *      - The for loop processes at most n left elements.
 *      - rightPointer moves forward at most n times.
 *
 *      Total: O(n) + O(n) = O(n)
 *
 *
 * VARIANT 2:
 *
 *      - The for loop processes at most n right elements.
 *      - leftPointer moves forward at most n times.
 *
 *      Total: O(n) + O(n) = O(n)
 *
 *
 * Neither pointer moves backwards.
 *
 *
 * ================================================================
 * COMPLETE MERGE SORT COMPLEXITY
 * ================================================================
 *
 * At every recursion level:
 *
 *      Cross-pair counting: O(n)
 *      Merging:             O(n)
 *
 * Number of recursion levels: O(log n)
 *
 * Therefore:
 *
 *      O(n log n)
 *
 *
 * Auxiliary space:
 *
 *      Temporary array: O(n)
 *      Recursion stack: O(log n)
 *
 *      Total: O(n)
 */



































import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

/*
 * LeetCode 493: Reverse Pairs
 *
 * Problem:
 * Given an integer array nums, return the number of reverse pairs.
 *
 * A reverse pair is a pair (i, j) such that:
 *
 *      0 <= i < j < nums.length
 *      nums[i] > 2 * nums[j]
 *
 * Example:
 * nums = [1, 3, 2, 3, 1]
 *
 * Reverse pairs:
 * (3, 1) -> nums[1] = 3, nums[4] = 1
 * (3, 1) -> nums[3] = 3, nums[4] = 1
 *
 * Answer = 2
 *
 * IMPORTANT:
 * Use long when evaluating 2 * nums[j].
 *
 * Why?
 * nums[j] can be as large as Integer.MAX_VALUE or as small as
 * Integer.MIN_VALUE.
 *
 * Multiplying an int by 2 can overflow.
 *
 * Correct:
 *      (long) nums[i] > 2L * nums[j]
 *
 * Incorrect:
 *      nums[i] > 2 * nums[j]
 *
 *
 * APPROACHES COVERED:
 *
 * 1. Brute Force - check every pair.
 * 2. Merge Sort - count reverse pairs while merging. OPTIMAL.
 * 3. Merge Sort - count cross pairs using a separate pointer.
 * 4. Fenwick Tree (BIT) + Coordinate Compression.
 * 5. Segment Tree + Coordinate Compression.
 * 6. Balanced BST using TreeMap.
 *
 * Complexity summary:
 *
 * Approach                  Time Complexity       Auxiliary Space
 * ----------------------------------------------------------------
 * Brute Force               O(n^2)                O(1)
 * Merge Sort                O(n log n)            O(n)
 * Merge Sort (two pointers) O(n log n)            O(n)
 * Fenwick Tree              O(n log n)            O(n)
 * Segment Tree              O(n log n)            O(n)
 * TreeMap                   O(n^2) worst case     O(n)
 *
 * RECOMMENDATION:
 * Master the merge sort approach first.
 *
 * It is the most important interview solution because it combines:
 * - Divide and conquer.
 * - Counting pairs across two sorted halves.
 * - Two-pointer reasoning.
 * - Merge sort's O(n log n) complexity.
 */


/* ================================================================
   APPROACH 1: BRUTE FORCE
   ================================================================

   IDEA:
   Check every possible pair (i, j).

   For every index i:
       Check all indices j > i.
       If nums[i] > 2 * nums[j], increment the answer.

   Example:
       nums = [1, 3, 2, 3, 1]

       i = 0, nums[i] = 1
           j = 1 -> 1 > 6? No
           j = 2 -> 1 > 4? No
           j = 3 -> 1 > 6? No
           j = 4 -> 1 > 2? No

       i = 1, nums[i] = 3
           j = 2 -> 3 > 4? No
           j = 3 -> 3 > 6? No
           j = 4 -> 3 > 2? Yes -> answer = 1

       i = 2, nums[i] = 2
           j = 3 -> 2 > 6? No
           j = 4 -> 2 > 2? No

       i = 3, nums[i] = 3
           j = 4 -> 3 > 2? Yes -> answer = 2

   WHY O(n^2)?
   The outer loop executes n times.
   For each i, the inner loop checks the remaining elements.

   Number of comparisons:
       (n - 1) + (n - 2) + ... + 1
       = n * (n - 1) / 2
       = O(n^2)

   SPACE: O(1)
   We only maintain a counter.
   No additional data structure is required.

   LIMITATION:
   For n = 100,000:
       Number of comparisons is approximately 5 billion.

   This is too slow.
*/
class BruteForceSolution {

    public int reversePairs(int[] nums) {

        int n = nums.length;
        int count = 0;

        for (int i = 0; i < n; i++) {

            for (int j = i + 1; j < n; j++) {

                // Cast to long to prevent integer overflow.
                if ((long) nums[i] > 2L * nums[j]) {
                    count++;
                }
            }
        }

        return count;
    }
}


/* ================================================================
   APPROACH 2: MERGE SORT - COUNT DURING MERGING
   OPTIMAL SOLUTION
   ================================================================

   CORE IDEA:
   Divide the array into two halves.

   Recursively count reverse pairs in:
       1. Left half.
       2. Right half.
       3. Pairs where i belongs to the left half and j belongs
          to the right half.

   Then merge both sorted halves.

   WHY DOES THIS WORK?

   Suppose the array is divided as:

       Left:  [1, 3, 5]
       Right: [1, 2, 3]

   After recursively processing both halves, each half is sorted.

   We need to count pairs satisfying:

       nums[i] > 2 * nums[j]

   where:
       i belongs to the left half.
       j belongs to the right half.

   Because both halves are sorted, we can use two pointers.

   IMPORTANT OBSERVATION:

   For a fixed left element nums[i], if:

       nums[i] > 2 * nums[j]

   then every element after nums[j] in the right half also
   satisfies the condition.

   Why?

   The right half is sorted in ascending order.

       nums[j] <= nums[j + 1] <= nums[j + 2] ...

   Therefore:

       2 * nums[j] <= 2 * nums[j + 1] <= ...

   So if nums[i] > 2 * nums[j], it is not necessarily true that
   the condition holds for later elements.

   Instead, for a fixed right element, if a left element satisfies
   the condition, all earlier left elements also satisfy it.

   This is the direction we exploit.

   Example:

       Left:  [1, 3, 5]
       Right: [1, 2, 3]

       For right value 1:
           Left values greater than 2 * 1 = 2:
               3, 5
           Count = 2

       For right value 2:
           Left values greater than 2 * 2 = 4:
               5
           Count = 1

       For right value 3:
           Left values greater than 2 * 3 = 6:
               None
           Count = 0

       Total cross pairs = 3

   We maintain a pointer in the left half.
   For each right element, move the pointer while:

       leftPointer <= mid
       AND
       nums[leftPointer] <= 2 * nums[right]

   Once the pointer stops:
       All left elements from leftPointer to mid satisfy:
           nums[left] > 2 * nums[right]

       Number of valid pairs:
           mid - leftPointer + 1

   WHY IS THE POINTER NOT RESET?

   Both halves are sorted.

   As we move through the right half in ascending order,
   the threshold 2 * nums[right] is non-decreasing.

   Therefore, the first left element that is greater than the
   threshold can only move forward.

   We never need to move the pointer backward.

   MERGING:
   After counting cross pairs, perform a normal merge operation
   so the current range becomes sorted.

   WHY O(n log n)?

   Recurrence:

       T(n) = 2T(n / 2) + O(n)

   Explanation:
       - Two recursive calls process two halves.
       - Counting cross pairs takes O(n) in total.
       - Merging takes O(n).

   There are log n levels of recursion.
   At each level, the total amount of work is O(n).

       O(n) * O(log n) = O(n log n)

   SPACE: O(n)
       - Temporary array for merging: O(n).
       - Recursion stack: O(log n).
       - Total: O(n) + O(log n) = O(n).

   NOTE:
   The answer can be as large as n * (n - 1) / 2.
   For n = 100,000, this exceeds the int range.
   Use long internally, then cast to int for this problem's
   constraints (the LeetCode return type is int).
*/
class MergeSortSolution {

    public int reversePairs(int[] nums) {

        if (nums == null || nums.length < 2) {
            return 0;
        }

        int[] temp = new int[nums.length];

        // Use long internally to safely count pairs.
        long count = mergeSort(nums, temp, 0, nums.length - 1);

        return (int) count;
    }

    private long mergeSort(int[] nums, int[] temp, int low, int high) {

        // A range with zero or one element cannot contain a pair.
        if (low >= high) {
            return 0;
        }

        int mid = low + (high - low) / 2;

        // Step 1: Count reverse pairs completely inside the left half.
        long count = mergeSort(nums, temp, low, mid);

        // Step 2: Count reverse pairs completely inside the right half.
        count += mergeSort(nums, temp, mid + 1, high);

        /*
         * Step 3: Count cross reverse pairs.
         *
         * i belongs to the left half.
         * j belongs to the right half.
         *
         * Since both halves are already sorted, use two pointers.
         */
        int j = mid + 1;

        for (int i = low; i <= mid; i++) {

            /*
             * Move j while the current right element satisfies:
             *
             *      nums[i] > 2 * nums[j]
             *
             * This loop is one way to count cross pairs, but note
             * that the pointer direction here is not suitable for
             * resetting j for every i.
             *
             * Since i increases, nums[i] increases. The valid
             * right-side prefix can only grow.
             *
             * We count the number of valid right elements for
             * each left element.
             */
        }

        /*
         * Correct cross-pair counting:
         *
         * Fix each right element and find the first left element
         * that is greater than twice that right element.
         *
         * This is the correct monotonic pointer direction.
         */
        int i = low;

        for (int right = mid + 1; right <= high; right++) {

            while (i <= mid && (long) nums[i] <= 2L * nums[right]) {
                i++;
            }

            // All left elements from i through mid are valid.
            count += (mid - i + 1);
        }

        // Step 4: Merge the two sorted halves.
        merge(nums, temp, low, mid, high);

        return count;
    }

    private void merge(int[] nums, int[] temp,
                       int low, int mid, int high) {

        int i = low;
        int j = mid + 1;
        int k = low;

        // Merge both sorted halves in ascending order.
        while (i <= mid && j <= high) {

            if (nums[i] <= nums[j]) {
                temp[k++] = nums[i++];
            } else {
                temp[k++] = nums[j++];
            }
        }

        // Copy any remaining elements from the left half.
        while (i <= mid) {
            temp[k++] = nums[i++];
        }

        // Copy any remaining elements from the right half.
        while (j <= high) {
            temp[k++] = nums[j++];
        }

        // Copy the merged range back into the original array.
        for (int index = low; index <= high; index++) {
            nums[index] = temp[index];
        }
    }
}


/* ================================================================
   APPROACH 3: MERGE SORT - SEPARATE CROSS-PAIR COUNTING METHOD
   ================================================================

   This is another clean implementation of the same optimal idea.

   Difference from Approach 2:
       - Cross-pair counting is extracted into a separate method.
       - The merge operation is also separate.
       - The recursive method becomes easier to read.

   This is often the clearest interview implementation.

   CROSS-PAIR COUNTING:

       Left half:  [1, 3, 5]
       Right half: [1, 2, 3]

   Start:
       i = 0 (left half)
       j = 3 (right half start)

   For each right element:

       right = 1
       1 <= 2 * 1 -> move i to 1
       3 <= 2 * 1? No
       Valid left elements = [3, 5]
       Count = 3 - 1 = 2

       right = 2
       3 <= 2 * 2? No
       Valid left elements = [3, 5]
       Wait: 3 > 4 is false, so this example needs i to advance.

   The key is that the pointer advances based on the threshold.
   For right = 2, the left value 3 is not valid, but 5 is.
   Therefore i advances to index 2 and contributes 1.

   right = 3
       5 <= 6 -> advance i beyond mid.
       Count = 0.

   Total = 3.

   The pointer only moves forward because the right values
   increase and therefore the threshold increases.

   COMPLEXITY:
       Time: O(n log n)
       Space: O(n)
*/
class MergeSortSeparateCountSolution {

    public int reversePairs(int[] nums) {

        if (nums == null || nums.length < 2) {
            return 0;
        }

        int[] temp = new int[nums.length];

        return (int) sortAndCount(nums, temp, 0, nums.length - 1);
    }

    private long sortAndCount(int[] nums, int[] temp,
                              int low, int high) {

        if (low >= high) {
            return 0;
        }

        int mid = low + (high - low) / 2;

        long count = 0;

        count += sortAndCount(nums, temp, low, mid);
        count += sortAndCount(nums, temp, mid + 1, high);

        // Count pairs where i is in the left half and j is in right.
        count += countCrossPairs(nums, low, mid, high);

        // Merge only after counting cross pairs.
        mergeSortedHalves(nums, temp, low, mid, high);

        return count;
    }

    private long countCrossPairs(int[] nums,
                                 int low, int mid, int high) {

        long count = 0;

        int i = low;

        /*
         * Both halves are sorted before this method is called.
         *
         * Iterate through right-half elements in ascending order.
         *
         * For each right element:
         *      Find the first left element satisfying:
         *          nums[i] > 2 * nums[j]
         *
         * Because left is sorted:
         *      Every left element from i to mid is valid.
         *
         * Because right is sorted:
         *      The pointer i never needs to move backward.
         */
        for (int j = mid + 1; j <= high; j++) {

            while (i <= mid && (long) nums[i] <= 2L * nums[j]) {
                i++;
            }

            /*
             * Valid left indices:
             *
             *      i, i + 1, ..., mid
             *
             * Number of elements:
             *
             *      mid - i + 1
             *
             * If i > mid, this becomes zero or negative.
             * In practice, i can be mid + 1, giving zero.
             */
            count += (mid - i + 1);
        }

        return count;
    }

    private void mergeSortedHalves(int[] nums, int[] temp,
                                   int low, int mid, int high) {

        int left = low;
        int right = mid + 1;
        int index = low;

        while (left <= mid && right <= high) {

            if (nums[left] <= nums[right]) {
                temp[index++] = nums[left++];
            } else {
                temp[index++] = nums[right++];
            }
        }

        while (left <= mid) {
            temp[index++] = nums[left++];
        }

        while (right <= high) {
            temp[index++] = nums[right++];
        }

        for (int k = low; k <= high; k++) {
            nums[k] = temp[k];
        }
    }
}


/* ================================================================
   APPROACH 4: FENWICK TREE (BINARY INDEXED TREE)
               + COORDINATE COMPRESSION
   ================================================================

   IDEA:
   Process the array from right to left.

   For every nums[i], we need to count how many elements to its
   right satisfy:

       nums[i] > 2 * nums[j]

   Rearranging:

       nums[j] < nums[i] / 2

   But integer division and negative numbers make direct division
   error-prone.

   Instead, query for values strictly smaller than nums[i] / 2
   using the equivalent threshold:

       2 * nums[j] < nums[i]

   We can find the number of values x satisfying:

       2 * x < nums[i]

   by binary-searching the sorted unique values for the first
   value where:

       2 * x >= nums[i]

   The number of values before that position is the count.

   WHY COORDINATE COMPRESSION?

   Fenwick Tree works with indices 1..m, not arbitrary values
   such as -2,000,000,000 or 1,500,000,000.

   Steps:
       1. Copy all values and sort them.
       2. Remove duplicates.
       3. Assign each distinct value a rank.
       4. Use the rank as the Fenwick Tree index.

   PROCESSING RIGHT TO LEFT:

       nums = [1, 3, 2, 3, 1]

       Process 1:
           No elements to its right.
           Count = 0.
           Insert 1.

       Process 3:
           Query values x where 2*x < 3.
           Existing values: [1]
           2*1 < 3 -> true.
           Count = 1.
           Insert 3.

       Process 2:
           Query values x where 2*x < 2.
           Existing values: [1, 3]
           2*1 < 2 -> false.
           Count = 0.
           Insert 2.

       Process 3:
           Query values x where 2*x < 3.
           Existing values: [1, 2, 3]
           Only 1 qualifies.
           Count = 1.
           Insert 3.

       Process 1:
           No existing value qualifies.
           Count = 0.

       Total = 2.

   FENWICK OPERATIONS:

       update(index, +1):
           Insert one occurrence of a value.

       query(index):
           Return the number of inserted values with rank <= index.

   WHY O(n log n)?

       Sorting values: O(n log n)
       Each element:
           Binary search: O(log n)
           Fenwick query: O(log n)
           Fenwick update: O(log n)

       Total: O(n log n)

   SPACE: O(n)
       Compressed values + Fenwick Tree.
*/
class FenwickTreeSolution {

    public int reversePairs(int[] nums) {

        int n = nums.length;

        if (n < 2) {
            return 0;
        }

        // Step 1: Coordinate compression.
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        // Remove duplicates in-place.
        int uniqueCount = 0;

        for (int value : sorted) {

            if (uniqueCount == 0 || sorted[uniqueCount - 1] != value) {
                sorted[uniqueCount++] = value;
            }
        }

        // Step 2: Create Fenwick Tree.
        FenwickTree bit = new FenwickTree(uniqueCount);

        long count = 0;

        // Step 3: Process from right to left.
        for (int i = n - 1; i >= 0; i--) {

            /*
             * Find the first compressed value x satisfying:
             *
             *      2 * x >= nums[i]
             *
             * All values before that index satisfy:
             *
             *      2 * x < nums[i]
             *
             * These are exactly the values forming reverse pairs
             * with nums[i].
             */
            int firstInvalidIndex = lowerBoundTwice(sorted,
                                                    uniqueCount,
                                                    nums[i]);

            /*
             * Fenwick Tree indices are 1-based.
             *
             * The firstInvalidIndex is a zero-based array position.
             *
             * Number of compressed values before it:
             *      firstInvalidIndex
             *
             * Their Fenwick indices are:
             *      1 through firstInvalidIndex
             *
             * Therefore query(firstInvalidIndex) gives the count.
             */
            count += bit.query(firstInvalidIndex);

            /*
             * Insert the current nums[i] so that elements to its
             * left can count it.
             *
             * Find its compressed rank.
             */
            int rank = lowerBound(sorted, uniqueCount, nums[i]);

            // Convert zero-based rank to 1-based Fenwick index.
            bit.update(rank + 1, 1);
        }

        return (int) count;
    }

    /*
     * Returns the first index where:
     *
     *      2 * sorted[index] >= target
     *
     * This is a lower-bound binary search over the condition
     * 2 * sorted[index] >= target.
     *
     * long multiplication is essential to avoid overflow.
     */
    private int lowerBoundTwice(int[] sorted, int size, int target) {

        int low = 0;
        int high = size;

        while (low < high) {

            int mid = low + (high - low) / 2;

            if (2L * sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    /*
     * Standard lower bound:
     * Returns the first index where sorted[index] >= target.
     */
    private int lowerBound(int[] sorted, int size, int target) {

        int low = 0;
        int high = size;

        while (low < high) {

            int mid = low + (high - low) / 2;

            if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    static class FenwickTree {

        private final int[] tree;
        private final int n;

        FenwickTree(int n) {
            this.n = n;
            this.tree = new int[n + 1];
        }

        /*
         * Add delta to the value at index.
         *
         * index += index & -index
         *
         * Moves to the next Fenwick node responsible for
         * maintaining a range that includes this position.
         *
         * Time: O(log n)
         */
        void update(int index, int delta) {

            while (index <= n) {

                tree[index] += delta;

                index += index & -index;
            }
        }

        /*
         * Returns the sum of positions [1, index].
         *
         * index -= index & -index
         *
         * Moves toward parent Fenwick nodes that together
         * represent the prefix sum.
         *
         * Time: O(log n)
         */
        int query(int index) {

            int sum = 0;

            while (index > 0) {

                sum += tree[index];

                index -= index & -index;
            }

            return sum;
        }
    }
}


/* ================================================================
   APPROACH 5: SEGMENT TREE + COORDINATE COMPRESSION
   ================================================================

   IDEA:
   This uses the same processing order and coordinate compression
   as the Fenwick Tree approach.

   Process nums from right to left.

   For every nums[i]:
       1. Find the number of already inserted values x where
          2 * x < nums[i].
       2. Query the Segment Tree for the sum over that rank range.
       3. Insert nums[i] by incrementing its rank's frequency.

   Segment Tree supports:
       - Point update: O(log n)
       - Range sum query: O(log n)

   DIFFERENCE FROM FENWICK TREE:

   Fenwick Tree:
       Simpler and more memory-efficient for prefix sums.

   Segment Tree:
       More flexible.
       Can support a wider variety of range queries and updates.

   COMPLEXITY:
       Coordinate compression: O(n log n)
       n queries: O(n log n)
       n updates: O(n log n)

       Total: O(n log n)

   SPACE: O(n)
       Compressed array: O(n)
       Segment Tree: O(n)
*/
class SegmentTreeSolution {

    public int reversePairs(int[] nums) {

        int n = nums.length;

        if (n < 2) {
            return 0;
        }

        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        // Remove duplicates.
        int uniqueCount = 0;

        for (int value : sorted) {

            if (uniqueCount == 0 || sorted[uniqueCount - 1] != value) {
                sorted[uniqueCount++] = value;
            }
        }

        SegmentTree segmentTree = new SegmentTree(uniqueCount);

        long count = 0;

        // Process from right to left.
        for (int i = n - 1; i >= 0; i--) {

            // Find the number of values x satisfying 2*x < nums[i].
            int queryEnd = lowerBoundTwice(sorted,
                                           uniqueCount,
                                           nums[i]);

            /*
             * Query ranks:
             *      0 through queryEnd - 1
             *
             * Segment Tree uses zero-based indices here.
             */
            if (queryEnd > 0) {
                count += segmentTree.query(0, queryEnd - 1);
            }

            // Find compressed rank of nums[i].
            int rank = lowerBound(sorted, uniqueCount, nums[i]);

            // Insert current value by incrementing its frequency.
            segmentTree.update(rank, 1);
        }

        return (int) count;
    }

    private int lowerBoundTwice(int[] sorted, int size, int target) {

        int low = 0;
        int high = size;

        while (low < high) {

            int mid = low + (high - low) / 2;

            if (2L * sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    private int lowerBound(int[] sorted, int size, int target) {

        int low = 0;
        int high = size;

        while (low < high) {

            int mid = low + (high - low) / 2;

            if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    static class SegmentTree {

        private final int n;
        private final int[] tree;

        SegmentTree(int n) {

            this.n = n;

            // 4*n is a safe allocation size for a recursive segment tree.
            this.tree = new int[4 * n];
        }

        /*
         * Public point-update method.
         *
         * index: compressed rank to update.
         * delta: amount to add to that rank's frequency.
         */
        void update(int index, int delta) {
            update(1, 0, n - 1, index, delta);
        }

        private void update(int node, int start, int end,
                            int index, int delta) {

            // Reached the leaf representing the target rank.
            if (start == end) {
                tree[node] += delta;
                return;
            }

            int mid = start + (end - start) / 2;

            if (index <= mid) {
                update(node * 2, start, mid, index, delta);
            } else {
                update(node * 2 + 1, mid + 1, end, index, delta);
            }

            // Recalculate the parent sum after updating a child.
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        /*
         * Public range-sum query.
         *
         * Returns the sum of frequencies in [left, right].
         */
        int query(int left, int right) {

            if (left > right) {
                return 0;
            }

            return query(1, 0, n - 1, left, right);
        }

        private int query(int node, int start, int end,
                          int left, int right) {

            // No overlap between this node's range and query range.
            if (right < start || end < left) {
                return 0;
            }

            // Complete overlap: use the stored sum directly.
            if (left <= start && end <= right) {
                return tree[node];
            }

            int mid = start + (end - start) / 2;

            int leftSum = query(node * 2,
                                start,
                                mid,
                                left,
                                right);

            int rightSum = query(node * 2 + 1,
                                 mid + 1,
                                 end,
                                 left,
                                 right);

            return leftSum + rightSum;
        }
    }
}


/* ================================================================
   APPROACH 6: TREEMAP (ORDERED MAP)
   ================================================================

   IDEA:
   Process the array from right to left.

   Maintain the frequency of elements already seen in a TreeMap.

   For every nums[i]:
       Count all existing values x where:
           2 * x < nums[i]

   TreeMap keeps keys sorted, but Java TreeMap does not directly
   provide an efficient count of keys in a range.

   We can iterate through the keys and count qualifying values.

   This is straightforward but can take O(n^2) overall.

   WHY NOT O(n log n)?

   TreeMap operations such as:
       get()
       put()
       remove()
       ceilingKey()
       floorKey()

   take O(log n).

   However, counting all keys below a threshold requires iteration.
   In the worst case, that iteration takes O(n) per element.

   Total worst-case time:
       O(n^2)

   SPACE:
       O(n) distinct keys.

   This is useful for understanding ordered maps, but it is not
   competitive with merge sort or Fenwick Tree for this problem.
*/
class TreeMapSolution {

    public int reversePairs(int[] nums) {

        TreeMap<Integer, Integer> frequencies = new TreeMap<>();

        long count = 0;

        // Process from right to left.
        for (int i = nums.length - 1; i >= 0; i--) {

            /*
             * Iterate over all values already seen.
             *
             * Count each occurrence satisfying:
             *      nums[i] > 2 * value
             *
             * The multiplication is performed using long.
             */
            for (Map.Entry<Integer, Integer> entry
                    : frequencies.entrySet()) {

                int value = entry.getKey();

                if ((long) nums[i] > 2L * value) {

                    // Add the frequency, not just one.
                    count += entry.getValue();
                } else {

                    /*
                     * TreeMap keys are sorted in ascending order.
                     *
                     * If this value does not satisfy the condition,
                     * larger values cannot satisfy it either.
                     *
                     * Therefore, stop iterating.
                     */
                    break;
                }
            }

            // Insert current value for elements to its left.
            frequencies.merge(nums[i], 1, Integer::sum);
        }

        return (int) count;
    }
}


/* ================================================================
   IMPORTANT MERGE SORT DRY RUN
   ================================================================

   Input:
       nums = [1, 3, 2, 3, 1]

   Initial split:

                  [1, 3, 2, 3, 1]
                    /         \
               [1, 3, 2]    [3, 1]

   Recursively sort and count each half.

   Eventually consider:

       Left:  [1, 3, 2] -> sorted as [1, 2, 3]
       Right: [3, 1]    -> sorted as [1, 3]

   Count cross pairs:

       Left  = [1, 2, 3]
       Right = [1, 3]

       i = 0

       j = 3, right value = 1

           nums[i] = 1
           1 <= 2 * 1 -> true
           i = 1

           nums[i] = 2
           2 <= 2 * 1 -> true
           i = 2

           nums[i] = 3
           3 <= 2 * 1 -> false

           Valid left elements:
               [3]

           Cross pairs added = 1

       j = 4, right value = 3

           nums[i] = 3
           3 <= 2 * 3 -> true
           i = 3

           i > mid, so no more valid left elements.

           Cross pairs added = 0

       Total cross pairs = 1

   IMPORTANT:
   The actual recursive split boundaries determine which elements
   are paired at each merge level. Every valid pair is counted
   exactly once:
       - Either both indices are in the left half.
       - Or both indices are in the right half.
       - Or i is in the left half and j is in the right half.

   No pair can belong to more than one of these categories.


   ================================================================
   COMMON MISTAKES AND INTERVIEW NOTES
   ================================================================

   1. FORGETTING INTEGER OVERFLOW

      Incorrect:
          nums[i] > 2 * nums[j]

      Correct:
          (long) nums[i] > 2L * nums[j]

      Always promote before multiplication.

   2. USING NORMAL INVERSION-COUNT LOGIC

      Standard inversion:
          nums[i] > nums[j]

      Reverse pair:
          nums[i] > 2 * nums[j]

      The merge-sort structure is similar, but the counting
      condition is different.

   3. COUNTING AFTER MERGING

      Count cross pairs before merging.

      Once the halves are merged, their original left/right
      membership is lost.

   4. RESETTING THE TWO-POINTER FOR EVERY ELEMENT

      The pointer can be reused because both halves are sorted.
      Resetting it can turn the counting phase into O(n^2).

   5. USING int FOR THE INTERNAL COUNT

      Maximum possible pair count:

          n * (n - 1) / 2

      For n = 100,000:

          100,000 * 99,999 / 2
          = 4,999,950,000

      This exceeds Integer.MAX_VALUE.

      Use long for intermediate counting.

      LeetCode's constraints ensure the final answer fits int.

   6. WHY IS THE MERGE SORT APPROACH O(n log n)?

      At each recursion level:
          All subarrays together contain n elements.

      Therefore:
          Work per level = O(n)

      Number of levels:
          log2(n)

      Total:
          O(n log n)

      Auxiliary array:
          O(n)

      Recursion stack:
          O(log n)

      Total auxiliary space:
          O(n)


   ================================================================
   FINAL RECOMMENDATION
   ================================================================

   Priority order for interview preparation:

   1. Merge Sort with separate countCrossPairs() method.
      Best combination of clarity and optimal complexity.

   2. Fenwick Tree + Coordinate Compression.
      Important for range-counting problems and offline queries.

   3. Segment Tree + Coordinate Compression.
      Useful when the problem needs more flexible range operations.

   4. Brute Force.
      Always derive this first to establish the condition.

   5. TreeMap.
      Understand the ordered-map idea, but avoid it for large input.

   The key pattern to recognize:

       Count pairs satisfying a relationship between i and j,
       where i < j, and the relationship is monotonic.

   Merge sort is especially useful when:
       - You need to count pairs across two halves.
       - The halves can be sorted recursively.
       - Sorting allows a two-pointer counting step.

   Related problems:
       - 315. Count of Smaller Numbers After Self
       - 327. Count of Range Sum
       - 493. Reverse Pairs
       - 2426. Number of Pairs Satisfying Inequality
       - 1885. Count Pairs in Two Arrays
*/
