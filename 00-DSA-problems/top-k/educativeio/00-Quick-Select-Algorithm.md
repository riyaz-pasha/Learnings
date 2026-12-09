# **Quick Select Algorithm — build the intuition, don't memorize it**

The easiest way to understand Quick Select is to start with one question:

**Suppose I have an unsorted array, and I want to find the 5th smallest element. Do I really need to sort the entire array?**

No. And that observation is the entire idea behind Quick Select.

Let's derive it step by step.

## **1. The problem Quick Select solves**

Imagine this array:

```
[9, 1, 8, 2, 7, 3, 6, 4, 5]
```

Suppose I ask you to find the **4th smallest element**.

The obvious solution is to sort the array:

```
[1, 2, 3, 4, 5, 6, 7, 8, 9]
          ^
       Answer: 4
```

But think about what sorting actually did.

It arranged *every single element* in its correct position.

We didn't need that much work!

We only needed to establish which element belongs at position 4.

What if we could partially arrange the array, identify the position of one element, and then use that information to eliminate unnecessary work?

That's exactly what Quick Select does.

## **2. The most important idea: Partitioning**

Quick Select is built around a technique called **partitioning**.

Let's say we choose `5` as our pivot.

Our objective is to rearrange the array so that:

- Every element smaller than or equal to `5` is on its left.
- Every element greater than `5` is on its right.
- The pivot itself is placed between those two groups.

Conceptually:

```
Before:

[9, 1, 8, 2, 7, 3, 6, 4, 5]

                  Pivot = 5


After partitioning:

[1, 2, 3, 4, 5, 8, 6, 9, 7]
             ^
           Pivot
```

Notice something very important.

We haven't sorted the array!

The elements on either side are still unsorted:

```
Left:  [1, 2, 3, 4]
Right: [8, 6, 9, 7]
```

But we have established something extremely valuable:

**The pivot&#x20;**`5`**&#x20;is now in its correct position in a completely sorted version of the array.**

Why?

Because:

- Four elements are less than or equal to `5`.
- All the remaining elements are greater than `5`.
- Therefore, `5` belongs at index `4` (zero-based indexing).

No matter how we rearrange the elements on either side, `5` will remain at index `4` in the sorted array.

This is the key insight.

We don't know the exact positions of the other elements, but we know the pivot's position!

## **3. How does knowing the pivot's position help?**

Let's return to our original question:

Find the 4th smallest element.

Our array after partitioning is:

```
Index:  0  1  2  3  4  5  6  7  8

Array: [1, 2, 3, 4, 5, 8, 6, 9, 7]
                   ^
               Pivot index = 4
```

We want the 4th smallest element.

Remember:

- 1st smallest → index 0
- 2nd smallest → index 1
- 3rd smallest → index 2
- 4th smallest → index 3

Our target index is `3`.

But our pivot is already at index `4`.

What does that tell us?

The pivot is too far to the right. The 4th smallest element must be somewhere on its left.

Therefore:

```
Discard the pivot and everything to its right.

[1, 2, 3, 4] | 5 | [8, 6, 9, 7]
  Search here
```

We don't care about the right side anymore!

We have reduced our problem from 9 elements to 4 elements.

Now we repeat the same process on the remaining part.

That's Quick Select.

## **4. Let's understand the complete algorithm with an example**

We'll use:

```
Array = [9, 1, 8, 2, 7, 3, 6, 4, 5]

Find the 6th smallest element.
```

First, convert the requested position into an array index:

```
k = 6

targetIndex = k - 1 = 5
```

Our target is index `5`.

### **Step 1: First partition**

Choose the last element, `5`, as our pivot.

After partitioning:

```
[1, 2, 3, 4, 5, 8, 6, 9, 7]
             ^
           Pivot
```

The pivot is at index `4`.

Compare:

```
Target index = 5
Pivot index  = 4
```

Our target is to the right of the pivot.

Therefore:

```
Discard everything on the left, including the pivot.

[1, 2, 3, 4, 5] | [8, 6, 9, 7]
                   Search here
```

We know the answer is not in the discarded section.

### **Step 2: Partition the remaining section**

Our current search range:

```
[8, 6, 9, 7]
```

Choose `7` as our pivot.

After partitioning:

```
[1, 2, 3, 4, 5, 6, 7, 9, 8]
                         ^
                    Pivot index = 6
```

Now compare:

```
Target index = 5
Pivot index  = 6
```

Our target is to the left of the pivot.

So we discard the pivot and everything to its right.

```
[1, 2, 3, 4, 5] | [6] | [7, 9, 8]
                  ^
              Search here
```

### **Step 3: We have our answer**

Our remaining range contains one element:

```
[6]
```

Therefore:

```
6th smallest element = 6
```

Notice what we achieved.

We found the 6th smallest element without sorting the array.

We never needed to know whether `8`, `9`, or any other element was in its final sorted position.

We only needed to keep narrowing down the range containing our target.

## **5. Now derive the actual Quick Select algorithm**

At this point, the algorithm should feel fairly natural.

We need three things:

1. A target index: the position we are looking for.
2. A current search range: the part of the array that could still contain our answer.
3. A partition operation: choose a pivot and determine its position.

The logic becomes:

```java
quickSelect(array, targetIndex):

    left = 0
    right = array.length - 1

    while left <= right:

        pivotIndex = partition(array, left, right)

        if pivotIndex == targetIndex:
            return array[pivotIndex]

        else if targetIndex < pivotIndex:
            right = pivotIndex - 1

        else:
            left = pivotIndex + 1
```

That's the basic algorithm.

Read the comparisons carefully:

| Situation                       | What it means          | What we do   |
| ------------------------------- | ---------------------- | ------------ |
| Target index equals pivot index | Found the answer       | Return pivot |
| Target index is smaller         | Answer is on the left  | Search left  |
| Target index is greater         | Answer is on the right | Search right |

The crucial difference from sorting is that **we continue searching only one side**.

Quick Sort needs to process both sides. Quick Select only needs the side containing our target.

Let's understand why that makes it faster.

## **6. Why is Quick Select faster than Quick Sort?**

Consider an array containing 1,000 elements.

### **Quick Sort**

Quick Sort partitions the array and recursively sorts both sides.

Conceptually:

```
                    1000 elements
                    /           \
               500 elements   499 elements
                /    \          /    \
              ...    ...      ...    ...
```

It keeps working until the entire array is sorted.

Its average time complexity is:

\\[ O(n\log n) \\]

### **Quick Select**

Quick Select also partitions the array.

But suppose we want the median.

After partitioning, assume the pivot lands around the middle:

```
                  1000 elements
                 /            \
           500 elements     499 elements
```

Since the target is in only one of these halves, we completely discard the other half.

```
                  1000 elements
                       |
                  Partition
                       |
                 500 elements
                       |
                  Partition
                       |
                 250 elements
                       |
                  Partition
                       |
                 125 elements
                       |
                      ...
```

The amount of work is approximately:

\\[ n + \frac{n}{2} + \frac{n}{4} + \frac{n}{8} + \cdots \\]

This geometric series adds up to less than \\(2n\\).

So the average time complexity is:

\\[ \boxed{O(n)} \\]

That's why Quick Select is generally faster when you need one particular position rather than a completely sorted array.

**Important:** The partition operation itself still examines the elements in the current search range. Quick Select becomes faster because it avoids repeatedly processing the other side.

## **7. How does partitioning actually work in code?**

Understanding partitioning is important because Quick Select depends on it.

Let's implement a simple version first, called **Lomuto partitioning**.

Our goal:

- Use the last element as the pivot.
- Move elements smaller than or equal to the pivot to the left.
- Place the pivot immediately after those elements.

Consider:

```
[9, 1, 8, 2, 7, 3, 6, 4, 5]
```

Pivot = `5`.

We use two pointers:

- `j`: scans the array.
- `i`: marks the position where the next smaller-or-equal element should go.

Initially:

```
i = -1
j = 0
```

Why is `i = -1`?

Because we haven't found any elements smaller than or equal to the pivot yet.

The rule is simple:

**Whenever we find an element smaller than or equal to the pivot, move it into the next available position on the left.**

Let's visualize it.

Initial state:

```
[9, 1, 8, 2, 7, 3, 6, 4, 5]
 ^
 j

Pivot = 5
i = -1
```

`9 > 5`, so leave it alone.

Move `j` forward.

```
[9, 1, 8, 2, 7, 3, 6, 4, 5]
    ^
    j
```

`1 <= 5`, so move it to the next position on the left.

Increment `i` and swap `array[i]` with `array[j]`.

```
[1, 9, 8, 2, 7, 3, 6, 4, 5]
```

Now `i = 0`.

Continue scanning:

- `8 > 5`: do nothing.
- `2 <= 5`: move it to the next left position.
- `7 > 5`: do nothing.
- `3 <= 5`: move it to the next left position.
- `6 > 5`: do nothing.
- `4 <= 5`: move it to the next left position.

Our array becomes:

```
[1, 2, 3, 4, 7, 8, 6, 9, 5]
                      ^
                 Pivot = 5
```

Now we have finished scanning all elements except the pivot.

We know that everything before `i` is smaller than or equal to the pivot.

Everything after `i` is greater than the pivot.

So we swap the pivot with the next position, `i + 1`.

Final result:

```
[1, 2, 3, 4, 5, 8, 6, 9, 7]
             ^
          Pivot
```

The pivot is now in its correct position.

### **Lomuto partition implementation in Java**

```java
static int partition(int[] nums, int left, int right) {

    int pivot = nums[right];

    int i = left - 1;

    for (int j = left; j < right; j++) {

        if (nums[j] <= pivot) {
            i++;

            swap(nums, i, j);
        }
    }

    // Place pivot in its correct position.
    swap(nums, i + 1, right);

    return i + 1;
}

static void swap(int[] nums, int i, int j) {

    int temp = nums[i];
    nums[i] = nums[j];
    nums[j] = temp;
}
```

The important invariant to understand is:

```
[left ... i]     <= pivot

[i + 1 ... j - 1] > pivot

[j ... right - 1] unknown

[right]           pivot
```

Every iteration either expands the left group or simply advances the scanning pointer.

Once the loop finishes, there are no unknown elements left.

We put the pivot between the two groups.

That's partitioning.

## **8. Complete Quick Select implementation in Java**

Now let's combine the partition operation with the Quick Select logic.

The simple Lomuto implementation above is great for learning, but it has a weakness: arrays containing many duplicate values can cause particularly unbalanced partitions.

A useful improvement is **three-way partitioning**.

### **Why three-way partitioning?**

Imagine this array:

```
[5, 5, 5, 5, 5, 5, 5]
```

Suppose our pivot is `5`.

With ordinary Lomuto partitioning, we place all equal elements on one side of the pivot. This can result in repeatedly reducing the search range by just one element.

But all elements have the same value!

We should be able to identify that immediately.

Three-way partitioning divides the array into three groups:

```
Elements smaller than pivot
Elements equal to pivot
Elements greater than pivot
```

For example:

```
Array:

[8, 3, 5, 2, 5, 9, 5, 1]

Pivot = 5

After three-way partition:

[3, 2, 1] [5, 5, 5] [8, 9]

    <        ==        >
```

Now suppose we want the 4th smallest element.

The sorted positions are:

```
Index:  0  1  2  3  4  5  6  7

        1  2  3  5  5  5  8  9
                  ^^^^^
```

The equal section occupies indices `3` through `5`.

If our target index falls anywhere in that section, we immediately know the answer is `5`.

We don't need any more partitioning!

This is particularly useful when working with arrays containing many duplicates.

### **The three-way partition implementation**

We use three pointers:

- `less`: boundary of elements smaller than the pivot.
- `scan`: current element being inspected.
- `greater`: boundary of elements greater than the pivot.

Their regions are:

```
[ left ... less-1 ]   < pivot

[ less ... scan-1 ]   = pivot

[ scan ... greater ]  unknown

[ greater+1 ... right ] > pivot
```

We continue while `scan <= greater`.

There are three possibilities:

**Case 1: Current element is smaller than the pivot.**

Swap it into the smaller section, then advance both `less` and `scan`.

**Case 2: Current element is greater than the pivot.**

Swap it into the greater section, then decrease `greater`.

Do not advance `scan` yet! The element swapped in from the right hasn't been inspected.

**Case 3: Current element equals the pivot.**

It is already in the correct section. Just advance `scan`.

Here's the complete Java implementation:

```java
import java.util.concurrent.ThreadLocalRandom;

public class QuickSelect {

    // Find the kth smallest element (k is 1-based).
    public static int kthSmallest(int[] nums, int k) {

        if (nums == null || k < 1 || k > nums.length) {
            throw new IllegalArgumentException("Invalid input");
        }

        return quickSelect(nums, k - 1);
    }

    // Find the kth largest element (k is 1-based).
    public static int kthLargest(int[] nums, int k) {

        if (nums == null || k < 1 || k > nums.length) {
            throw new IllegalArgumentException("Invalid input");
        }

        return quickSelect(nums, nums.length - k);
    }

    private static int quickSelect(int[] nums, int targetIndex) {

        int left = 0;
        int right = nums.length - 1;

        while (left <= right) {

            // Choose a random pivot from the current range.
            int pivotIndex = ThreadLocalRandom.current()
                    .nextInt(left, right + 1);

            int pivot = nums[pivotIndex];

            // Three-way partitioning.
            int less = left;
            int scan = left;
            int greater = right;

            while (scan <= greater) {

                if (nums[scan] < pivot) {

                    swap(nums, less, scan);

                    less++;
                    scan++;

                } else if (nums[scan] > pivot) {

                    swap(nums, scan, greater);

                    greater--;

                } else {

                    scan++;
                }
            }

            // The three regions are now:
            //
            // [left ... less-1]   < pivot
            // [less ... greater]  = pivot
            // [greater+1 ... right] > pivot

            if (targetIndex < less) {

                // Search the smaller section.
                right = less - 1;

            } else if (targetIndex > greater) {

                // Search the greater section.
                left = greater + 1;

            } else {

                // Target belongs to the equal section.
                return pivot;
            }
        }

        throw new IllegalStateException("Selection failed");
    }

    private static void swap(int[] nums, int i, int j) {

        int temp = nums[i];
        nums[i] = nums[j];
        nums[j] = temp;
    }
}
```

### **What should you notice in this implementation?**

There are a few important details.

**1. Why do we use a random pivot?**

If we always select the last element as the pivot, certain input patterns can produce very unbalanced partitions.

For example, consider an already sorted array:

```
[1, 2, 3, 4, 5, 6, 7, 8]
```

Always selecting the last element can repeatedly leave us with a partition containing just one fewer element.

Random pivot selection makes such consistently poor partitions much less likely.

**2. Why do we use&#x20;**`targetIndex`**&#x20;throughout the algorithm?**

Because partitioning rearranges the array, but it doesn't change the position we're searching for.

For example, the 4th smallest element is always at index `3` in sorted order.

We don't need to recalculate that index after every partition.

**3. Why do we return the pivot when the target is between&#x20;**`less`**&#x20;and&#x20;**`greater`**?**

Because every element in that entire range is equal to the pivot.

It doesn't matter which position in that range our target refers to. Its value is the pivot.

**4. Does Quick Select modify the original array?**

Yes. The partitioning operation rearranges the array in place.

If you need to preserve the original array, pass a copy:

```
int[] copy = nums.clone();

int answer = QuickSelect.kthSmallest(copy, 4);
```

## **9. Kth smallest vs Kth largest — an important interview detail**

This is a common source of confusion.

Suppose we have:

```
[7, 2, 9, 4, 1, 6, 3, 8, 5]
```

Sorted:

```
[1, 2, 3, 4, 5, 6, 7, 8, 9]
```

For 1-based `k`:

| Requirement  | Target index |
| ------------ | ------------ |
| 1st smallest | `k - 1 = 0`  |
| 3rd smallest | `k - 1 = 2`  |
| 5th smallest | `k - 1 = 4`  |
| 1st largest  | `n - k = 8`  |
| 3rd largest  | `n - k = 6`  |
| 5th largest  | `n - k = 4`  |

Why?

Because the largest element is at the end of the sorted array.

So:

\\[ \boxed{\text{kth smallest index} = k - 1} \\]

\\[ \boxed{\text{kth largest index} = n - k} \\]

For example, finding the 3rd largest element is equivalent to finding the element at index:

\\[ 9 - 3 = 6 \\]

That element is `7`.

You don't need a separate algorithm for kth largest. Just change the target index.

## **10. Time and space complexity**

Let's understand the complexity rather than just memorizing it.

| Case               | Time complexity | Reason                                          |
| ------------------ | --------------- | ----------------------------------------------- |
| Best               | \\(O(n)\\)      | Target is found after one partition             |
| Average / Expected | \\(O(n)\\)      | Only one side is processed after each partition |
| Worst              | \\(O(n^2)\\)    | Repeatedly extremely unbalanced partitions      |

Why is the average complexity \\(O(n)\\)?

Consider reasonably balanced partitions:

```
n
n/2
n/4
n/8
n/16
...
```

The work is:

\\[ n + \frac{n}{2} + \frac{n}{4} + \cdots < 2n \\]

Therefore:

\\[ O(n) \\]

Why can the worst case become \\(O(n^2)\\)?

Imagine every partition leaves only one fewer element to search:

```
n
n - 1
n - 2
n - 3
...
```

The work becomes:

\\[ n + (n-1) + (n-2) + \cdots + 1 \\]

Which is:

\\[ O(n^2) \\]

Random pivot selection reduces the likelihood of consistently bad partitions.

**Space complexity:**

Our Java implementation uses an iterative loop and partitions the existing array.

Therefore:

- Auxiliary space: \\(O(1)\\).
- It does not create additional arrays for each partition.
- It does not use recursive call-stack space.

## **11. Where should you actually use Quick Select?**

Once you understand its purpose, recognizing when to use it becomes much easier.

Think of problems that ask you to find an element based on its position in sorted order, without necessarily requiring the entire array to be sorted.

### **Example 1: Kth Largest Element in an Array**

Given:

```
[3, 2, 1, 5, 6, 4]

Find the 2nd largest element.
```

Sorted array:

```
[1, 2, 3, 4, 5, 6]
```

Answer: `5`.

You could use Quick Select with:

```
targetIndex = nums.length - k;
```

This is a classic Quick Select interview problem.

### **Example 2: Finding the median**

Suppose:

```
[9, 2, 7, 1, 5, 3, 8]
```

Sorted:

```
[1, 2, 3, 5, 7, 8, 9]
```

The median is `5`.

You don't need to sort all seven elements.

Just find the element at index:

```
nums.length / 2
```

For an even-sized array, there are two middle elements. Under the conventional numerical median definition, take the average of the elements at indices `n/2 - 1` and `n/2`. You can find both using selection, or find one and then determine the other appropriately.

### **Example 3: Top K elements**

Suppose you have:

```
[10, 3, 5, 7, 2, 9, 1, 8]
```

You want the top 3 largest elements.

The sorted array would be:

```
[1, 2, 3, 5, 7, 8, 9, 10]
```

The top 3 are:

```
[8, 9, 10]
```

Quick Select can partition the array so that the three largest elements are grouped together.

You then have the top three elements without sorting the entire array.

Note that those three elements aren't necessarily sorted. If you need them in order, sort just those three.

### **Example 4: K closest points to the origin**

Suppose you have several points:

```
(1, 2)
(5, 5)
(2, 1)
(8, 9)
(3, 3)
```

You need the 3 points closest to the origin.

Calculate squared distance:

\\[ distance = x^2 + y^2 \\]

You can use Quick Select to partition the points according to their distance and identify the three closest points.

You avoid calculating square roots and avoid sorting every point.

## **12. When should you choose Quick Select instead of other approaches?**

Quick Select isn't always the right choice.

Here's a useful comparison:

| Requirement                                              | Good choice          |
| -------------------------------------------------------- | -------------------- |
| Find kth smallest/largest in an unsorted array           | Quick Select         |
| Find the median of an unsorted array                     | Quick Select         |
| Find top K elements in an array                          | Quick Select or Heap |
| Find the entire sorted order                             | Sorting              |
| Continuously maintain the largest K elements in a stream | Heap                 |
| Need guaranteed worst-case linear selection              | Median of Medians    |

One particularly important distinction:

**Quick Select is useful when you have an existing collection and want to select an order statistic.**

A heap is often more appropriate when data arrives continuously and you need to maintain the top K elements as it arrives.

## **13. The mental model to take away**

Forget the implementation for a moment.

Imagine you're searching for the 5th smallest person based on height.

You pick one person as your reference.

You arrange everyone so that:

- Shorter people are on the left.
- Taller people are on the right.

Now you know exactly how many people are shorter than or equal to your reference person.

That tells you the reference person's position in sorted order.

Suppose you wanted the 5th smallest person, but your reference person is the 7th smallest.

Do you need to examine the taller people?

No!

Your answer must be among the shorter people.

So you discard the reference person and everyone taller, and repeat the same process on the shorter group.

This is Quick Select.

The entire algorithm comes from one observation:

**When partitioning places a pivot at its correct sorted position, we know which side contains our target. We only need to continue searching that side.**

Remember these three concepts, and you can reconstruct the algorithm whenever you need it:

1. **Partition:** Put the pivot in its correct sorted position.
2. **Compare:** Compare the pivot's position with the target index.
3. **Narrow down:** Continue only in the section that contains the target.

You don't need to memorize a complicated algorithm. The implementation follows directly from those three decisions.
