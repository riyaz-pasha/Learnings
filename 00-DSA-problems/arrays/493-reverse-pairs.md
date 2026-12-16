# **493. Reverse Pairs — Hard**

**LeetCode:** [493. Reverse Pairs](https://leetcode.com/problems/reverse-pairs/description/?utm_source=chatgpt.com)

## **0. Simplifying the problem statement**

You are given an integer array `nums`.

Count the number of pairs `(i, j)` satisfying:

1. `i < j` — the first element must appear before the second element.
2. `nums[i] > 2 * nums[j]` — the first element must be strictly greater than twice the second element.

Return the total number of such pairs.

**Important:** This is NOT the same as counting ordinary inversions (`nums[i] > nums[j]`).

### **Example 1**

```
Input: nums = [1, 3, 2, 3, 1]

Output: 2
```

The valid pairs are:

| Pair (i, j) | Values | Condition |
| ----------- | ------ | --------- |
| (1, 4)      | (3, 1) | 3 > 2 × 1 |
| (3, 4)      | (3, 1) | 3 > 2 × 1 |

Therefore, answer = `2`.

### **Example 2**

```
Input: nums = [2, 4, 3, 5, 1]

Output: 3
```

Valid pairs:

- `(4, 1)` → 4 > 2 × 1
- `(3, 1)` → 3 > 2 × 1
- `(5, 1)` → 5 > 2 × 1

Answer = `3`.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Can the array contain negative numbers?**

   Why: Negative numbers affect comparisons involving multiplication by 2. We must not assume all values are positive.
2. **Can the array contain duplicates?**

   Why: The condition is strictly `>`, not `>=`. Equal values must be handled correctly.
3. **What are the constraints on array length and element values?**

   Why: This determines whether an \\(O(n^2)\\) solution is acceptable and whether integer overflow is possible.
4. **Can we modify the input array?**

   Why: Merge sort naturally rearranges elements. We need to know whether modifying the input is allowed.
5. **Should the result be returned as an integer?**

   Why: The number of pairs can reach \\(n(n-1)/2\\), so we should consider overflow.

## **2. Core idea and intuition**

There are several approaches, but the optimal interview solution uses **Modified Merge Sort**.

The important observation:

Instead of checking every possible pair, divide the array into two halves.

```
                [1, 3, 2, 3, 1]
                       |
                Divide into halves
                  /          \
             [1, 3, 2]      [3, 1]
```

Every valid pair belongs to exactly one of three categories:

1. Both elements are in the left half.
2. Both elements are in the right half.
3. The first element is in the left half and the second is in the right half.

Recursively count the first two categories.

Then efficiently count cross-half reverse pairs.

Finally, merge the two sorted halves.

### **The key observation**

After recursively sorting both halves:

```
Left:  [1, 3, 4]
Right: [1, 2, 3]
```

We need to count pairs satisfying:

```
left[i] > 2 * right[j]
```

Since both halves are sorted, we can use a monotonically increasing pointer.

For every element in the left half:

- Move the right pointer while `left[i] > 2 * right[j]`.
- All right-side elements before that pointer satisfy the condition.
- Add the number of those elements to our answer.

The right pointer never needs to move backward.

This makes cross-pair counting linear rather than quadratic.

### **Step-by-step walkthrough**

Consider:

```
nums = [1, 3, 2, 3, 1]
```

The merge sort process eventually produces:

```
Left half:  [1, 3, 3]
Right half: [1, 2]
```

Now count cross-half pairs.

| Left value | Right values satisfying `left > 2 * right` | Count |
| ---------- | ------------------------------------------ | ----- |
| 1          | None                                       | 0     |
| 3          | 1                                          | 1     |
| 3          | 1                                          | 1     |

Total cross pairs = `2`.

Then merge both sorted halves:

```
[1, 3, 3] + [1, 2]

Merged = [1, 1, 2, 3, 3]
```

Notice an important distinction:

**Counting reverse pairs and merging sorted elements are two different operations.**

We must count using `left[i] > 2L * right[j]`, but merge using ordinary ascending order.

### **Why does the two-pointer approach work?**

Suppose:

```
Left  = [2, 4, 7, 10]
Right = [1, 3, 5]
```

For each left element, the qualifying right elements form a prefix because the right half is sorted.

We can visualize the qualifying elements:

```
Left = 7

Right = [1, 3, 5]
         ✓  ✓  ✗

7 > 2 * 1  ✓
7 > 2 * 3  ✓
7 > 2 * 5  ✗
```

When we move to a larger left element, the number of qualifying right elements cannot decrease.

Therefore, we don't reset the right pointer.

This is the reason cross-pair counting takes `O(n)` per merge operation.

## **3. Edge cases to watch out for**

| Input                     | Expected output | Reason                               |
| ------------------------- | --------------- | ------------------------------------ |
| `[1]`                     | 0               | Only one element                     |
| `[1, 2]`                  | 0               | No reverse pair                      |
| `[2, 1]`                  | 0               | 2 is not strictly greater than 2     |
| `[3, 1]`                  | 1               | 3 > 2                                |
| `[5, 4, 3, 2, 1]`         | 4               | Descending sequence                  |
| `[-5, -5]`                | 1               | -5 > -10                             |
| `[-1, -2]`                | 1               | -1 > -4                              |
| `[Integer.MAX_VALUE, -1]` | 1               | Integer multiplication overflow risk |
| `[Integer.MIN_VALUE, -1]` | 0               | -2147483648 is not greater than -2   |

**Two particularly important pitfalls:**

1. Always use `2L * nums[j]`, not `2 * nums[j]`. Multiplication must happen in `long` to avoid integer overflow.
2. Do not use `>=`. The condition is strictly greater than.

# **4. All approaches in Java 24**

## **Approach 1: Brute Force — Nested Loops**

### **Intuition**

Check every possible pair `(i, j)` where `i < j`.

If:

```java
nums[i] > 2L * nums[j]
```

increment the answer.

```java

class Solution {

    public int reversePairs(int[] nums) {

        int n = nums.length;

        // long is used for the count to make the implementation
        // safe even if the input constraints are extended.
        long count = 0;

        // Fix the first index.
        for (int i = 0; i < n; i++) {

            // Only consider elements appearing after i.
            // This guarantees the condition i < j.
            for (int j = i + 1; j < n; j++) {

                // Cast to long BEFORE multiplication.
                // Otherwise, 2 * nums[j] could overflow an int.
                if ((long) nums[i] > 2L * nums[j]) {
                    count++;
                }
            }
        }

        // Under LeetCode's constraints, the maximum possible
        // count is 1,249,975,000, which fits in an int.
        return (int) count;
    }
}

/*
TIME COMPLEXITY: O(n^2)

- Outer loop executes n times.
- Inner loop executes at most n - 1 times.
- Total comparisons = n * (n - 1) / 2.
- Therefore, O(n^2).

SPACE COMPLEXITY: O(1)

- Only a few variables are used.
- No additional data structures are required.

INTERVIEW VERDICT:
- Easiest solution to explain.
- Useful as a baseline and for testing.
- Not acceptable for n = 50,000 because quadratic
  complexity results in approximately 1.25 billion comparisons.
*/

```

## **Approach 2: Modified Merge Sort — Optimal Solution**

This is the solution I would recommend presenting in an interview.

### **Mental model**

Merge sort already divides the array into smaller sorted portions.

We exploit those sorted portions to count reverse pairs efficiently.

At every recursive call:

1. Count reverse pairs entirely inside the left half.
2. Count reverse pairs entirely inside the right half.
3. Count reverse pairs crossing the two halves.
4. Merge both halves into sorted order.

The recurrence is:

\\[ T(n)=2T(n/2)+O(n) \\]

Therefore:

\\[ T(n)=O(n\log n) \\]

### **Java 24 implementation**

```java

class Solution {

    public int reversePairs(int[] nums) {

        int n = nums.length;

        // One reusable temporary array avoids allocating
        // a new array at every recursive merge operation.
        int[] temp = new int[n];

        // Use long internally for safe counting.
        return (int) mergeSort(nums, temp, 0, n - 1);
    }

    private long mergeSort(
            int[] nums,
            int[] temp,
            int left,
            int right
    ) {

        // Base case:
        // A single element cannot form a pair.
        if (left >= right) {
            return 0;
        }

        int mid = left + (right - left) / 2;

        // STEP 1: Recursively count reverse pairs
        // completely contained in the left half.
        long count = mergeSort(
                nums, temp, left, mid
        );

        // STEP 2: Recursively count reverse pairs
        // completely contained in the right half.
        count += mergeSort(
                nums, temp, mid + 1, right
        );

        // At this point:
        // nums[left ... mid] is sorted.
        // nums[mid + 1 ... right] is sorted.

        // STEP 3: Count cross-half reverse pairs.
        // IMPORTANT: Do this BEFORE merging.
        count += countCrossPairs(
                nums, left, mid, right
        );

        // STEP 4: Merge the two sorted halves.
        merge(nums, temp, left, mid, right);

        return count;
    }

    private long countCrossPairs(
            int[] nums,
            int left,
            int mid,
            int right
    ) {

        long count = 0;

        // i traverses the sorted left half.
        // j traverses the sorted right half.
        int j = mid + 1;

        // For every left element, find how many
        // right elements satisfy:
        //
        // nums[i] > 2 * nums[j]
        //
        // Since the right half is sorted, qualifying
        // elements form a prefix of that half.
        for (int i = left; i <= mid; i++) {

            // Move j forward while the condition holds.
            //
            // Use 2L to prevent integer overflow.
            //
            // j never moves backward because increasing
            // nums[i] cannot decrease the number of
            // qualifying elements in the right half.
            while (j <= right &&
                    (long) nums[i] > 2L * nums[j]) {

                j++;
            }

            // Every element from mid + 1 to j - 1
            // forms a valid reverse pair with nums[i].
            //
            // Number of qualifying elements:
            // j - (mid + 1)
            count += j - (mid + 1);
        }

        return count;
    }

    private void merge(
            int[] nums,
            int[] temp,
            int left,
            int mid,
            int right
    ) {

        int i = left;
        int j = mid + 1;
        int k = left;

        // Merge both sorted halves using ordinary
        // ascending-order comparison.
        //
        // Notice this comparison is NOT the reverse-pair
        // condition. Counting has already been completed.
        while (i <= mid && j <= right) {

            if (nums[i] <= nums[j]) {
                temp[k++] = nums[i++];
            } else {
                temp[k++] = nums[j++];
            }
        }

        // Copy remaining elements from the left half.
        while (i <= mid) {
            temp[k++] = nums[i++];
        }

        // Copy remaining elements from the right half.
        while (j <= right) {
            temp[k++] = nums[j++];
        }

        // Copy the merged sorted range back into nums.
        System.arraycopy(
                temp,
                left,
                nums,
                left,
                right - left + 1
        );
    }
}

/*
TIME COMPLEXITY: O(n log n)

Let T(n) represent the time required for n elements.

1. Divide:
   Two recursive calls operate on approximately n/2 elements.

2. Count cross pairs:
   O(n).

   Although there is a for loop and a while loop,
   the important observation is that j only moves forward.

   Across the entire countCrossPairs invocation:
   - i moves at most n/2 times.
   - j moves at most n/2 times.

   Therefore, total work is O(n), NOT O(n^2).

3. Merge:
   O(n), because every element is processed once.

Recurrence:

   T(n) = 2T(n/2) + O(n)

Using the Master Theorem:

   T(n) = O(n log n)

SPACE COMPLEXITY: O(n)

1. Temporary array: O(n).
2. Recursive call stack: O(log n).
3. Total auxiliary space: O(n).

WHY THIS IS OPTIMAL:
- We avoid examining every possible pair.
- We exploit sorted halves.
- Each merge level processes all elements in linear time.
- The approach comfortably handles n = 50,000.

INTERVIEW VERDICT:
This is the preferred solution.
*/

```

## **Approach 3: Fenwick Tree (Binary Indexed Tree) + Coordinate Compression**

This is another optimal `O(n log n)` solution and a good interviewer follow-up.

### **Intuition**

Instead of dividing the array, process it from **right to left**.

Why?

For an element at index `i`, we need to count elements appearing after it that satisfy:

\\[ nums[i] > 2 \times nums[j] \\]

If we scan from right to left, we have already processed all elements to the right of `i`.

Maintain a Fenwick Tree containing the doubled values of those elements:

```
nums = [1, 3, 2, 3, 1]

Scan from right to left:

Step 1: Process 1
        Tree contains [2]

Step 2: Process 3
        Count inserted values < 3
        Insert 6

Step 3: Process 2
        Count inserted values < 2
        Insert 4

Step 4: Process 3
        Count inserted values < 3
        Insert 6

Step 5: Process 1
        Count inserted values < 1
        Insert 2
```

The important transformation is:

Instead of querying:

```
nums[i] > 2 * nums[j]
```

We query:

```
2 * nums[j] < nums[i]
```

This is a classic Fenwick Tree prefix-counting problem.

### **Why coordinate compression?**

Fenwick Trees work with positive integer indices, not arbitrary values such as:

```
[-2147483648, 2147483647]
```

We therefore:

1. Calculate `2L * nums[i]` for every element.
2. Store these values in an array.
3. Sort the array.
4. Remove duplicates.
5. Use binary search to find compressed positions.

We use `long[]` because doubled integer values can exceed the `int` range.

### **Java 24 implementation**

```java

import java.util.Arrays;

class Solution {

    public int reversePairs(int[] nums) {

        int n = nums.length;

        // Store all doubled values.
        // long is essential because 2 * Integer.MAX_VALUE
        // exceeds the maximum int value.
        long[] coordinates = new long[n];

        for (int i = 0; i < n; i++) {
            coordinates[i] = 2L * nums[i];
        }

        // Sort the values to prepare coordinate compression.
        Arrays.sort(coordinates);

        // Remove duplicates in-place.
        int size = 0;

        for (long value : coordinates) {

            if (size == 0 ||
                    coordinates[size - 1] != value) {

                coordinates[size++] = value;
            }
        }

        // Fenwick Tree uses 1-based indexing.
        FenwickTree bit = new FenwickTree(size);

        long count = 0;

        // Process from right to left.
        // Everything already inserted belongs to an index j > i.
        for (int i = n - 1; i >= 0; i--) {

            // Find the first coordinate >= nums[i].
            //
            // The number of compressed coordinates strictly
            // smaller than nums[i] is the returned index.
            //
            // Fenwick prefix query gives the frequency of
            // inserted doubled values strictly smaller than
            // nums[i].
            int position = lowerBound(
                    coordinates, size, nums[i]
            );

            count += bit.query(position);

            // Insert 2 * nums[i] into the Fenwick Tree.
            //
            // Find its compressed index and convert it
            // into a 1-based Fenwick Tree position.
            int insertPosition = lowerBound(
                    coordinates, size, 2L * nums[i]
            ) + 1;

            bit.update(insertPosition, 1);
        }

        return (int) count;
    }

    // Returns the first index where arr[index] >= target.
    //
    // This also works when target is outside the array range.
    private int lowerBound(
            long[] arr,
            int size,
            long target
    ) {

        int low = 0;
        int high = size;

        while (low < high) {

            int mid = low + (high - low) / 2;

            if (arr[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    // Fenwick Tree supports:
    // 1. Point frequency updates.
    // 2. Prefix frequency queries.
    static class FenwickTree {

        private final int[] tree;
        private final int n;

        FenwickTree(int n) {
            this.n = n;
            this.tree = new int[n + 1];
        }

        // Add delta to the frequency at index.
        void update(int index, int delta) {

            while (index <= n) {

                tree[index] += delta;

                // Move to the next responsible Fenwick node.
                index += index & -index;
            }
        }

        // Return the sum of frequencies from index 1
        // through the given index, inclusive.
        int query(int index) {

            int sum = 0;

            while (index > 0) {

                sum += tree[index];

                // Move to the parent Fenwick node.
                index -= index & -index;
            }

            return sum;
        }
    }
}

/*
TIME COMPLEXITY: O(n log n)

1. Generate doubled values: O(n).
2. Sort coordinates: O(n log n).
3. Coordinate compression: O(n).
4. For every element:
   - Binary search: O(log n).
   - Fenwick prefix query: O(log n).
   - Fenwick update: O(log n).

Total: O(n log n).

SPACE COMPLEXITY: O(n)

1. Coordinate array: O(n).
2. Fenwick Tree: O(n).
3. No recursion stack.

WHY IT WORKS:

When processing nums[i] from right to left,
the Fenwick Tree contains exactly the doubled values
of elements whose original indices are greater than i.

Therefore, querying values strictly smaller than nums[i]
counts exactly the valid reverse pairs involving i.

INTERVIEW VERDICT:

- Optimal asymptotic complexity.
- Demonstrates knowledge of coordinate compression.
- Demonstrates Fenwick Tree prefix queries.
- More implementation complexity than merge sort.
*/

```

## **5. Comparing all approaches**

| Approach                   | Time       | Auxiliary Space | Recommended? |
| -------------------------- | ---------- | --------------- | ------------ |
| Brute force                | O(n²)      | O(1)            | No           |
| Modified Merge Sort        | O(n log n) | O(n)            | **Yes**      |
| Fenwick Tree + Compression | O(n log n) | O(n)            | Yes          |

### **Which solution should you choose in an interview?**

My recommendation:

1. Start with brute force to establish the problem.
2. Explain why it is too slow.
3. Introduce merge sort and the three categories of pairs.
4. Explain the monotonic two-pointer optimization.
5. Implement modified merge sort.

The Fenwick Tree approach is a great alternative if the interviewer asks whether the problem can be solved without merge sort.

## **6. Interviewer follow-up questions and answers**

### **Q1. Why can't we simply count inversions using normal merge sort?**

Because a normal inversion uses:

```
nums[i] > nums[j]
```

But this problem requires:

```
nums[i] > 2L * nums[j]
```

The ordinary inversion-counting condition is different. We need a separate cross-pair counting step before merging.

### **Q2. Why must we count reverse pairs before merging?**

Because we need to preserve the original division:

```
Left half  = elements originally before the midpoint
Right half = elements originally after the midpoint
```

This guarantees that every cross-half pair satisfies `i < j`.

After merging, the original half boundaries no longer represent the same elements.

### **Q3. Why does the right pointer never move backward?**

Both halves are sorted.

As we iterate through the left half in ascending order, the left value never decreases.

If a right-side element satisfies:

```
nums[i] > 2L * nums[j]
```

it will also satisfy the condition for every subsequent, larger left-side value.

Therefore, previously qualifying right elements remain qualifying.

### **Q4. Why do we add&#x20;**`j - (mid + 1)`**?**

Because `j` points to the first right-side element that does not satisfy the condition.

All elements before `j` satisfy it.

Therefore:

```
count += j - (mid + 1);
```

counts all valid right-side elements for the current left element.

### **Q5. What happens with negative numbers?**

The approach still works.

For example:

```
nums[i] = -5
nums[j] = -5

-5 > 2 * -5
-5 > -10

true
```

Sorting and the two-pointer property remain valid because multiplication by positive `2` preserves ordering.

### **Q6. Why use&#x20;**`2L * nums[j]`**&#x20;instead of&#x20;**`2 * nums[j]`**?**

Because Java integer arithmetic can overflow.

For example:

```
int value = Integer.MAX_VALUE;

System.out.println(2 * value);   // Overflow
System.out.println(2L * value);  // Correct
```

The `L` promotes the multiplication to `long` before it happens.

### **Q7. Can we solve this using a normal Binary Search Tree?**

Yes.

We can scan from right to left and maintain an ordered multiset of doubled values.

For each element, query how many inserted values are strictly smaller than it, then insert its doubled value.

A balanced BST with subtree-size information supports these operations in `O(log n)`.

Java's standard `TreeSet` alone is insufficient because it does not support efficient rank queries or duplicate frequencies.

### **Q8. Can we make merge sort iterative?**

Yes.

We can implement bottom-up merge sort:

```
Merge individual elements
       ↓
Merge groups of size 2
       ↓
Merge groups of size 4
       ↓
Merge groups of size 8
       ↓
Continue until the entire array is sorted
```

The cross-pair counting logic remains exactly the same.

This removes recursive call-stack usage while retaining `O(n log n)` time and `O(n)` auxiliary space.

### **Q9. What is the maximum possible answer? Can&#x20;**`int`**&#x20;overflow?**

Given the constraint:

\\[ n \leq 50,000 \\]

The maximum possible number of index pairs is:

\\[ \frac{n(n-1)}{2} \\]

\\[ =\frac{50,000 \times 49,999}{2} \\]

\\[ =1,249,975,000 \\]

This fits within Java's `int` maximum (`2,147,483,647`).

However, using `long` internally is a good defensive programming practice.

### **Q10. Is O(n log n) optimal?**

For the standard comparison-based approach, `O(n log n)` is the expected optimal solution.

Both merge sort and Fenwick Tree achieve this complexity.

## **7. Final interview takeaway**

Remember this pattern:

**Whenever you need to count pairs satisfying a custom comparison condition, think about sorting + two pointers.**

For this problem:

```
Reverse Pairs
     |
     v
Divide array into two halves
     |
     v
Recursively sort both halves
     |
     v
Count cross-half pairs using two pointers
     |
     v
Merge both halves
     |
     v
Return total count
```

The most important code to remember is:

```java
for (int i = left; i <= mid; i++) {

    while (j <= right &&
            (long) nums[i] > 2L * nums[j]) {
        j++;
    }

    count += j - (mid + 1);
}
```

**Interview recommendation:** Master the modified merge sort solution. It is concise, efficient, handles negative numbers and integer overflow correctly, and demonstrates divide-and-conquer reasoning.

Reference: [LeetCode 493 — Reverse Pairs](https://leetcode.com/problems/reverse-pairs/?utm_source=chatgpt.com).&#x20;

[image](https://www.google.com/s2/favicons?domain=https://leetcode.com\&sz=32)

LeetCode+1

