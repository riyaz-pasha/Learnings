
class CountInversions {

    // ==================== BRUTE FORCE APPROACH ====================
    // Time Complexity: O(N^2)
    // Space Complexity: O(1)
    public int countInversionsBruteForce(int[] arr) {
        int n = arr.length;
        int count = 0;

        // Check all pairs (i, j) where i < j
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                // If arr[i] > arr[j], it's an inversion
                if (arr[i] > arr[j]) {
                    count++;
                }
            }
        }

        return count;
    }

    // ==================== OPTIMAL APPROACH (MERGE SORT) ====================
    // Time Complexity: O(N log N)
    // Space Complexity: O(N)

    /**
     * Main function to count inversions using merge sort
     */
    public int numberOfInversions(int[] arr) {
        return mergeSort(arr, 0, arr.length - 1);
    }

    /**
     * Recursive merge sort function that counts inversions
     * 
     * @param arr  The array to sort
     * @param low  Starting index
     * @param high Ending index
     * @return Count of inversions in the range [low, high]
     */
    private int mergeSort(int[] arr, int low, int high) {
        int cnt = 0;

        // Base case: single element or invalid range
        if (low >= high) {
            return cnt;
        }

        int mid = low + (high - low) / 2;

        // Count inversions in left half
        cnt += mergeSort(arr, low, mid);

        // Count inversions in right half
        cnt += mergeSort(arr, mid + 1, high);

        // Count inversions during merge (cross inversions)
        cnt += merge(arr, low, mid, high);

        return cnt;
    }

    /**
     * Merge two sorted halves and count inversions
     * 
     * @param arr  The array
     * @param low  Starting index of left half
     * @param mid  Ending index of left half
     * @param high Ending index of right half
     * @return Count of inversions between the two halves
     */
    private int merge(int[] arr, int low, int mid, int high) {
        // Temporary array to store merged result
        int[] temp = new int[high - low + 1];

        int left = low; // Pointer for left half
        int right = mid + 1; // Pointer for right half
        int k = 0; // Pointer for temp array

        int cnt = 0; // Inversion count

        // Merge elements in sorted order
        while (left <= mid && right <= high) {
            if (arr[left] <= arr[right]) {
                // No inversion: left element is smaller
                temp[k++] = arr[left++];
            } else {
                // Inversion found!
                // All remaining elements in left half (left to mid)
                // are greater than arr[right]
                temp[k++] = arr[right++];
                cnt += (mid - left + 1);
            }
        }

        // Copy remaining elements from left half
        while (left <= mid) {
            temp[k++] = arr[left++];
        }

        // Copy remaining elements from right half
        while (right <= high) {
            temp[k++] = arr[right++];
        }

        // Copy merged elements back to original array
        for (int i = low; i <= high; i++) {
            arr[i] = temp[i - low];
        }

        return cnt;
    }

    // ==================== HELPER METHODS ====================

    /**
     * Print all inversion pairs (for debugging/understanding)
     */
    public void printInversions(int[] arr) {
        int n = arr.length;
        System.out.println("Inversion pairs:");

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (arr[i] > arr[j]) {
                    System.out.println("(" + arr[i] + ", " + arr[j] + ")");
                }
            }
        }
    }
}


































































/*
 * ================================================================
 * COUNT INVERSIONS
 * ================================================================
 *
 * Given an array, count the number of inversions.
 *
 * An inversion is a pair of indices (i, j) satisfying:
 *
 *      i < j
 *      arr[i] > arr[j]
 *
 *
 * EXAMPLE:
 *
 *      arr = [5, 3, 2, 4, 1]
 *
 * Inversion pairs:
 *
 *      (5, 3)
 *      (5, 2)
 *      (5, 4)
 *      (5, 1)
 *      (3, 2)
 *      (3, 1)
 *      (2, 1)
 *      (4, 1)
 *
 * Total inversions = 8
 *
 *
 * APPROACHES:
 *
 * 1. Brute Force:
 *      Check every possible pair (i, j).
 *
 *      Time:  O(n^2)
 *      Space: O(1)
 *
 * 2. Merge Sort:
 *      Count inversions while merging two sorted halves.
 *
 *      Time:  O(n log n)
 *      Space: O(n)
 *
 *
 * IMPORTANT:
 *
 * We use long for counting because the maximum number of
 * inversions is:
 *
 *      n * (n - 1) / 2
 *
 * For sufficiently large arrays, this exceeds Integer.MAX_VALUE.
 */
class CountInversions {


    // ================================================================
    // APPROACH 1: BRUTE FORCE
    // ================================================================

    /*
     * CORE IDEA:
     *
     * Check every possible pair of indices (i, j).
     *
     * An inversion exists when:
     *
     *      i < j
     *      arr[i] > arr[j]
     *
     *
     * EXAMPLE:
     *
     *      arr = [5, 3, 2, 4, 1]
     *
     *      i = 0, j = 1:
     *
     *          5 > 3 -> true -> inversion
     *
     *      i = 0, j = 2:
     *
     *          5 > 2 -> true -> inversion
     *
     *      i = 0, j = 3:
     *
     *          5 > 4 -> true -> inversion
     *
     *      i = 0, j = 4:
     *
     *          5 > 1 -> true -> inversion
     *
     * Continue checking all remaining pairs.
     *
     *
     * WHY j = i + 1?
     *
     * We need i < j.
     *
     * Therefore, for every i, j must start immediately
     * after i.
     *
     * This also avoids:
     *
     *      1. Comparing an element with itself.
     *      2. Counting pairs in the reverse direction.
     *      3. Counting the same pair twice.
     *
     *
     * WHY i < n AND j < n?
     *
     * Array indices range from 0 to n - 1.
     *
     * Therefore, the last valid index is n - 1.
     */
    public long countInversionsBruteForce(int[] arr) {

        if (arr == null || arr.length < 2) {
            return 0L;
        }

        int n = arr.length;

        long inversionCount = 0L;


        // Choose the first index of the pair.
        for (int firstIndex = 0; firstIndex < n; firstIndex++) {


            /*
             * Choose the second index.
             *
             * Start from firstIndex + 1 because:
             *
             *      firstIndex < secondIndex
             */
            for (int secondIndex = firstIndex + 1;
                 secondIndex < n;
                 secondIndex++) {


                /*
                 * Check the inversion condition:
                 *
                 *      arr[firstIndex] > arr[secondIndex]
                 *
                 * STRICTLY greater than.
                 *
                 * Equal elements do NOT form inversions.
                 *
                 * Example:
                 *
                 *      [2, 2]
                 *
                 *      2 > 2 -> false
                 *
                 * Therefore, inversion count = 0.
                 */
                if (arr[firstIndex] > arr[secondIndex]) {

                    inversionCount++;
                }
            }
        }

        return inversionCount;
    }


    /*
     * BRUTE FORCE COMPLEXITY ANALYSIS
     *
     * TIME: O(n^2)
     *
     * Outer loop executes n times.
     *
     * Inner loop executes approximately:
     *
     *      n - 1 times for i = 0
     *      n - 2 times for i = 1
     *      n - 3 times for i = 2
     *      ...
     *      1 time  for i = n - 2
     *
     * Total comparisons:
     *
     *      (n - 1) + (n - 2) + ... + 2 + 1
     *
     *      = n * (n - 1) / 2
     *
     *      = (n^2 - n) / 2
     *
     * Ignoring constants and lower-order terms:
     *
     *      O(n^2)
     *
     *
     * SPACE: O(1)
     *
     * We only use:
     *
     *      firstIndex
     *      secondIndex
     *      inversionCount
     *
     * No additional data structure is created.
     *
     * The original array is NOT modified.
     */


    // ================================================================
    // APPROACH 2: OPTIMAL - MERGE SORT
    // ================================================================

    /*
     * CORE IDEA:
     *
     * Divide the array into two halves.
     *
     * Count inversions in:
     *
     *      1. Left half.
     *      2. Right half.
     *      3. Across the two halves.
     *
     * Then merge the two sorted halves.
     *
     *
     * WHY DOES THIS WORK?
     *
     * After recursively sorting both halves:
     *
     *      Left half is sorted.
     *      Right half is sorted.
     *
     * Now we can count cross inversions efficiently
     * during the merge operation.
     *
     *
     * EXAMPLE:
     *
     *      Left:  [2, 5, 8]
     *      Right: [1, 3, 6]
     *
     * Both halves are sorted.
     *
     * We need to count pairs where:
     *
     *      leftValue > rightValue
     *
     * Consider:
     *
     *      leftValue = 2
     *      rightValue = 1
     *
     *      2 > 1 -> true
     *
     * Therefore, (2, 1) is an inversion.
     *
     * Now consider:
     *
     *      leftValue = 5
     *      rightValue = 1
     *
     *      5 > 1 -> true
     *
     * But because the LEFT half is sorted:
     *
     *      [2, 5, 8]
     *
     * We know:
     *
     *      5 > 1
     *      8 > 1
     *
     * Therefore, we have TWO inversions involving rightValue = 1:
     *
     *      (5, 1)
     *      (8, 1)
     *
     * We can count both in O(1) time:
     *
     *      mid - leftPointer + 1
     *
     * THIS IS THE KEY OPTIMIZATION.
     *
     *
     * ================================================================
     * WHY COUNT DURING MERGING?
     * ================================================================
     *
     * During merge:
     *
     *      Left:  [2, 5, 8]
     *      Right: [1, 3, 6]
     *
     * Compare the smallest remaining elements.
     *
     * If:
     *
     *      leftValue <= rightValue
     *
     * There are no cross inversions involving the current
     * left element and any remaining right element.
     *
     * Why?
     *
     * The right half is sorted, so the current right element
     * is the smallest remaining right element.
     *
     * If leftValue <= rightValue, then leftValue is also
     * <= every remaining right element.
     *
     *
     * But if:
     *
     *      leftValue > rightValue
     *
     * Then every remaining element in the LEFT half is
     * also greater than rightValue because the left half
     * is sorted.
     *
     * Number of remaining left elements:
     *
     *      mid - leftPointer + 1
     *
     * Add all of them to the inversion count.
     *
     *
     * IMPORTANT:
     *
     * Use <= when comparing the elements during merging.
     *
     * This ensures duplicate elements are NOT counted
     * as inversions.
     */
    public long numberOfInversions(int[] arr) {

        if (arr == null || arr.length < 2) {
            return 0L;
        }

        /*
         * Allocate ONE temporary array.
         *
         * Why not create a new temporary array in every merge?
         *
         * Every recursive call can reuse this same array.
         *
         * This reduces repeated memory allocations.
         *
         * Size:
         *
         *      n
         *
         * Auxiliary space:
         *
         *      O(n)
         */
        int[] temp = new int[arr.length];


        /*
         * Initial range:
         *
         *      [0, n - 1]
         *
         * Why n - 1?
         *
         * Array indices are zero-based.
         *
         * For an array of size n:
         *
         *      First index = 0
         *      Last index  = n - 1
         *
         * The recursive method returns the total inversion
         * count and sorts the original array.
         */
        return mergeSort(arr, temp, 0, arr.length - 1);
    }


    /*
     * RECURSIVE MERGE SORT
     *
     * Returns the total number of inversions in:
     *
     *      arr[low ... high]
     *
     * Also sorts this range in ascending order.
     *
     *
     * THREE TYPES OF INVERSIONS:
     *
     *      1. Completely inside the left half.
     *      2. Completely inside the right half.
     *      3. Crossing between the left and right halves.
     *
     * Every inversion belongs to exactly one of these categories.
     */
    private long mergeSort(
            int[] arr,
            int[] temp,
            int low,
            int high) {

        /*
         * BASE CASE:
         *
         * A range with zero or one element cannot contain
         * an inversion.
         *
         * Why?
         *
         * We need two different indices i and j such that:
         *
         *      i < j
         *
         * Therefore, a single element cannot form an inversion.
         *
         * low >= high handles:
         *
         *      low == high -> one element.
         *      low > high  -> empty range.
         */
        if (low >= high) {
            return 0L;
        }


        /*
         * Find the middle index.
         *
         * We divide the current range into:
         *
         *      Left:  [low, mid]
         *      Right: [mid + 1, high]
         *
         * Why mid + 1?
         *
         * The left range includes mid.
         * The right range must therefore start at the next index.
         *
         * The two ranges are:
         *
         *      Non-overlapping.
         *      Contiguous.
         *      Together covering the complete range [low, high].
         *
         *
         * Why this midpoint formula?
         *
         *      low + (high - low) / 2
         *
         * It avoids potential overflow from:
         *
         *      (low + high) / 2
         */
        int mid = low + (high - low) / 2;


        long inversionCount = 0L;


        // STEP 1:
        // Count inversions completely inside the LEFT half.
        //
        // After this call:
        //
        //      arr[low ... mid] is sorted.
        //
        // Also returns the number of inversions within this range.
        inversionCount += mergeSort(arr, temp, low, mid);


        // STEP 2:
        // Count inversions completely inside the RIGHT half.
        //
        // After this call:
        //
        //      arr[mid + 1 ... high] is sorted.
        //
        inversionCount += mergeSort(arr, temp, mid + 1, high);


        /*
         * STEP 3:
         *
         * Count cross inversions while merging the two sorted halves.
         *
         * These are inversions where:
         *
         *      i belongs to the left half.
         *      j belongs to the right half.
         *
         * Since both halves are already sorted, we can count
         * multiple inversions at once.
         */
        inversionCount += mergeAndCountInversions(
                arr, temp, low, mid, high
        );


        /*
         * IMPORTANT:
         *
         * After merging, arr[low ... high] is sorted.
         *
         * This is required by the parent recursive call.
         */
        return inversionCount;
    }


    /*
     * MERGE TWO SORTED HALVES AND COUNT CROSS INVERSIONS
     *
     * Before calling:
     *
     *      Left:  arr[low ... mid]      -> sorted
     *      Right: arr[mid + 1 ... high] -> sorted
     *
     * After calling:
     *
     *      arr[low ... high]            -> sorted
     *
     *
     * THE MOST IMPORTANT LOGIC:
     *
     * If:
     *
     *      arr[leftPointer] > arr[rightPointer]
     *
     * Then:
     *
     *      All remaining elements from leftPointer to mid
     *      are greater than arr[rightPointer].
     *
     * Why?
     *
     * Because the LEFT half is sorted in ascending order.
     *
     * Therefore:
     *
     *      arr[leftPointer]
     *          <= arr[leftPointer + 1]
     *          <= ...
     *          <= arr[mid]
     *
     * Since even the smallest remaining left element is
     * greater than arr[rightPointer], all the remaining
     * left elements are also greater.
     *
     * Number of new inversions:
     *
     *      mid - leftPointer + 1
     */
    private long mergeAndCountInversions(
            int[] arr,
            int[] temp,
            int low,
            int mid,
            int high) {

        /*
         * Pointer for the left sorted half:
         *
         *      [low, mid]
         */
        int leftPointer = low;


        /*
         * Pointer for the right sorted half:
         *
         *      [mid + 1, high]
         */
        int rightPointer = mid + 1;


        /*
         * Write pointer for the temporary array.
         *
         * We use the original array indices in temp.
         *
         * Therefore, it starts at low, not zero.
         */
        int writePointer = low;


        // Count cross inversions for this merge operation.
        long crossInversionCount = 0L;


        /*
         * Continue while BOTH halves have remaining elements.
         *
         * Why <= mid?
         *
         * mid is the inclusive ending index of the left half.
         *
         * Why <= high?
         *
         * high is the inclusive ending index of the right half.
         */
        while (leftPointer <= mid && rightPointer <= high) {


            /*
             * CASE 1:
             *
             * Left element is smaller than OR EQUAL TO right element.
             *
             *      arr[leftPointer] <= arr[rightPointer]
             *
             *
             * WHY NO INVERSION?
             *
             * The right half is sorted.
             *
             * Therefore, arr[rightPointer] is the smallest
             * remaining element in the right half.
             *
             * If:
             *
             *      arr[leftPointer] <= arr[rightPointer]
             *
             * Then arr[leftPointer] is also <= every remaining
             * element in the right half.
             *
             * So there cannot be a cross inversion involving
             * this left element and any remaining right element.
             *
             * We can safely copy the left element.
             *
             *
             * WHY <= AND NOT < ?
             *
             * Inversions require STRICTLY greater values.
             *
             * Equal values do NOT form inversions.
             *
             * Example:
             *
             *      Left:  [2]
             *      Right: [2]
             *
             *      2 > 2 -> false
             *
             * Therefore, we must take the left element when
             * both elements are equal.
             */
            if (arr[leftPointer] <= arr[rightPointer]) {

                temp[writePointer] = arr[leftPointer];

                leftPointer++;
                writePointer++;
            }


            /*
             * CASE 2:
             *
             * Left element is GREATER than right element.
             *
             *      arr[leftPointer] > arr[rightPointer]
             *
             *
             * THIS IS WHERE WE COUNT MULTIPLE INVERSIONS.
             *
             *
             * EXAMPLE:
             *
             *      Left:  [2, 5, 8]
             *      Right: [1, 3, 6]
             *
             * Current pointers:
             *
             *      leftPointer  -> 5
             *      rightPointer -> 1
             *
             * Check:
             *
             *      5 > 1 -> true
             *
             *
             * Since the left half is sorted:
             *
             *      5, 8
             *
             * Both elements are greater than 1.
             *
             * Therefore, we have TWO inversions:
             *
             *      (5, 1)
             *      (8, 1)
             *
             * Instead of checking these elements individually,
             * count them together.
             *
             *
             * COUNT FORMULA:
             *
             *      mid - leftPointer + 1
             *
             *
             * WHY +1?
             *
             * Consider:
             *
             *      leftPointer = 1
             *      mid = 2
             *
             * Remaining left indices:
             *
             *      1, 2
             *
             * Both endpoints are INCLUDED.
             *
             * For an inclusive range [start, end]:
             *
             *      Number of elements = end - start + 1
             *
             * Therefore:
             *
             *      2 - 1 + 1 = 2
             *
             *
             * WHAT HAPPENS AFTER COUNTING?
             *
             * We copy the RIGHT element into temp.
             *
             * Why?
             *
             * The right element is smaller and must appear
             * before the remaining left elements in sorted order.
             *
             * We increment rightPointer because this right element
             * has now been processed.
             *
             * Notice that leftPointer DOES NOT MOVE.
             *
             * Why?
             *
             * The current left element may still form an
             * inversion with another right element.
             *
             * We must compare it again with the next right element.
             *
             */
            else {

                temp[writePointer] = arr[rightPointer];

                /*
                 * Count all remaining left elements as inversions
                 * with the current right element.
                 */
                crossInversionCount += (mid - leftPointer + 1);


                // Current right element has been processed.
                rightPointer++;

                // Next position in the temporary array.
                writePointer++;
            }
        }


        /*
         * STEP 2:
         *
         * Copy any remaining elements from the LEFT half.
         *
         * Why are there no additional inversions?
         *
         * The right half has been completely processed.
         *
         * All remaining left elements are already sorted.
         *
         * They can simply be copied.
         *
         * Notice that we do not count inversions here.
         *
         * Every cross inversion involving a right-side element
         * was already counted when that right element was selected.
         */
        while (leftPointer <= mid) {

            temp[writePointer] = arr[leftPointer];

            leftPointer++;
            writePointer++;
        }


        /*
         * STEP 3:
         *
         * Copy any remaining elements from the RIGHT half.
         *
         * No additional inversions are counted here either.
         *
         * All elements remaining in the left half have already
         * been processed or counted against these right elements.
         */
        while (rightPointer <= high) {

            temp[writePointer] = arr[rightPointer];

            rightPointer++;
            writePointer++;
        }


        /*
         * STEP 4:
         *
         * Copy the merged elements back into the original array.
         *
         * The merged range is:
         *
         *      temp[low ... high]
         *
         * Therefore, copy using:
         *
         *      low <= index <= high
         *
         * Why not start from zero?
         *
         * We wrote into temp using original array indices.
         *
         * For example:
         *
         *      low = 3
         *      high = 6
         *
         * The merged elements are stored at:
         *
         *      temp[3], temp[4], temp[5], temp[6]
         *
         * So we copy exactly that range.
         */
        for (int index = low; index <= high; index++) {

            arr[index] = temp[index];
        }


        return crossInversionCount;
    }


    // ================================================================
    // HELPER: PRINT ALL INVERSION PAIRS
    // ================================================================

    /*
     * Useful for understanding and debugging.
     *
     * Prints:
     *
     *      1. Original indices.
     *      2. Corresponding values.
     *
     *
     * WHY PRINT INDICES AS WELL AS VALUES?
     *
     * Consider:
     *
     *      arr = [5, 3, 5, 1]
     *
     * There are two different occurrences of value 5.
     *
     * Printing indices helps distinguish them.
     *
     *
     * IMPORTANT:
     *
     * This method does NOT modify the array.
     *
     * If you want to print inversions from the original array,
     * call this method BEFORE calling numberOfInversions(),
     * because the merge-sort method sorts the input array.
     */
    public void printInversions(int[] arr) {

        if (arr == null || arr.length < 2) {
            System.out.println("No inversions.");
            return;
        }

        int n = arr.length;

        boolean foundInversion = false;

        System.out.println("Inversion pairs:");


        // Choose the first index.
        for (int firstIndex = 0; firstIndex < n; firstIndex++) {


            // Choose the second index such that firstIndex < secondIndex.
            for (int secondIndex = firstIndex + 1;
                 secondIndex < n;
                 secondIndex++) {


                if (arr[firstIndex] > arr[secondIndex]) {

                    foundInversion = true;

                    System.out.println(
                            "Indices: (" + firstIndex + ", " + secondIndex + ")"
                            + " | Values: ("
                            + arr[firstIndex] + ", " + arr[secondIndex] + ")"
                    );
                }
            }
        }


        if (!foundInversion) {
            System.out.println("No inversions.");
        }
    }


    // ================================================================
    // OPTIONAL: NON-MUTATING OPTIMAL VERSION
    // ================================================================

    /*
     * The normal merge-sort implementation sorts the original array.
     *
     * What if we want to preserve the original array?
     *
     * Pass a copy to the sorting algorithm.
     *
     * Complexity:
     *
     * Time:  O(n log n)
     * Space: O(n)
     *
     * The extra copy still requires O(n) space.
     */
    public long numberOfInversionsWithoutModifyingInput(int[] arr) {

        if (arr == null || arr.length < 2) {
            return 0L;
        }

        int[] copy = arr.clone();

        int[] temp = new int[copy.length];

        return mergeSort(copy, temp, 0, copy.length - 1);
    }


    // ================================================================
    // COMPLETE COMPLEXITY ANALYSIS
    // ================================================================

    /*
     * BRUTE FORCE:
     *
     * TIME: O(n^2)
     *
     * We examine every possible pair:
     *
     *      n * (n - 1) / 2
     *
     * SPACE: O(1)
     *
     * No additional array or recursive calls.
     *
     *
     * MERGE SORT:
     *
     * TIME: O(n log n)
     *
     * Recurrence:
     *
     *      T(n) = 2T(n / 2) + O(n)
     *
     * Explanation:
     *
     *      2T(n / 2):
     *          Recursively process left and right halves.
     *
     *      O(n):
     *          Merge both halves and count cross inversions.
     *
     * Number of recursion levels:
     *
     *      O(log n)
     *
     * Work at each level:
     *
     *      O(n)
     *
     * Total:
     *
     *      O(n log n)
     *
     *
     * SPACE:
     *
     *      Temporary array: O(n)
     *
     *      Recursion stack: O(log n)
     *
     * Total:
     *
     *      O(n) + O(log n)
     *      = O(n)
     *
     *
     * MAXIMUM POSSIBLE INVERSION COUNT:
     *
     *      n * (n - 1) / 2
     *
     * This happens when the array is sorted in descending order.
     *
     * Example:
     *
     *      [5, 4, 3, 2, 1]
     *
     * Every earlier element is greater than every later element.
     *
     * For n = 100,000:
     *
     *      100,000 * 99,999 / 2
     *      = 4,999,950,000
     *
     * This EXCEEDS Integer.MAX_VALUE.
     *
     * Therefore, use long for the inversion count.
     */
}
