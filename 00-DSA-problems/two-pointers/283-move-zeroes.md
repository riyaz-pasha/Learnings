# **LeetCode 283. Move Zeroes**

**Difficulty:** Easy\
**Topics:** Array, Two Pointers\
**Core pattern:** Two Pointers / In-place Array Manipulation

The problem looks simple, but it teaches an important interview concept: **how to modify an array in-place while minimizing unnecessary write operations.**

Let's explore all the important approaches, from brute force to optimal.

# **0. Simplify the problem**

You are given an integer array.

Your job is to:

1. Move all zeroes to the end.
2. Maintain the relative order of all non-zero elements.
3. Modify the original array (in-place).
4. Do not create another array.

Example:

```
Input:  [0, 1, 0, 3, 12]
Output: [1, 3, 12, 0, 0]
```

Notice:

- `1` comes before `3`, and `3` comes before `12` in the original array.
- Their relative order must remain unchanged.
- All zeroes must be at the end.

Another example:

```
Input:  [4, 0, 5, 0, 2]

Output: [4, 5, 2, 0, 0]
```

**Important:** We are not sorting the array. We are preserving the order of non-zero elements.

# **1. Clarifying questions to ask the interviewer**

| Question                                                       | Why ask?                                                                              |
| -------------------------------------------------------------- | ------------------------------------------------------------------------------------- |
| Can the array contain negative numbers?                        | To confirm that every non-zero integer, including negative values, must be preserved. |
| Must the relative order of non-zero elements remain unchanged? | This determines whether an unstable swapping approach is acceptable.                  |
| Must we modify the original array?                             | To confirm the in-place requirement.                                                  |
| Can we use O(1) extra space?                                   | To understand the space constraint.                                                   |
| Should we minimize the number of write operations?             | The follow-up explicitly asks us to minimize operations.                              |

The problem already specifies most of these requirements, but clarifying them demonstrates good interview communication.

# **2. All possible approaches**

We will explore five approaches:

| Approach                             | Time Complexity | Auxiliary Space |
| ------------------------------------ | --------------- | --------------- |
| 1. Create an extra array             | O(n)            | O(n)            |
| 2. Repeated shifting                 | O(n²)           | O(1)            |
| 3. Two pointers with swapping        | O(n)            | O(1)            |
| 4. Two-pass compaction and filling   | O(n)            | O(1)            |
| 5. Optimal single-pass write pointer | O(n)            | O(1)            |

Approaches 4 and 5 are closely related. Approach 5 is the version I would recommend in an interview when minimizing writes is important.

# **3. Approach 1: Brute Force — Use an Extra Array**

### **Intuition**

The easiest way to solve this problem is:

1. Create another array.
2. Copy all non-zero elements into it.
3. Leave the remaining positions as zero.
4. Copy the result back into the original array.

Java initializes integer arrays with zeroes, so we don't need to explicitly insert zeroes.

### **Code**

```java
class Solution {

    public void moveZeroes(int[] nums) {

        // Create a temporary array.
        // Java initializes every element to zero.
        int[] temp = new int[nums.length];

        // Points to the next position where a non-zero
        // element should be placed.
        int index = 0;

        // First pass:
        // Copy all non-zero elements while preserving
        // their original relative order.
        for (int num : nums) {

            if (num != 0) {
                temp[index++] = num;
            }
        }

        // Second pass:
        // Copy the rearranged elements back into the
        // original array because the problem requires
        // an in-place modification.
        System.arraycopy(temp, 0, nums, 0, nums.length);
    }
}
```

### **Dry run**

```
nums = [0, 1, 0, 3, 12]

Initially:
temp = [0, 0, 0, 0, 0]

Read 0:
Skip.

Read 1:
temp = [1, 0, 0, 0, 0]

Read 0:
Skip.

Read 3:
temp = [1, 3, 0, 0, 0]

Read 12:
temp = [1, 3, 12, 0, 0]

Copy back:

nums = [1, 3, 12, 0, 0]
```

### **Complexity**

- **Time:** O(n)
  - One traversal to collect non-zero elements.
  - One array copy of n elements.
- **Auxiliary Space:** O(n)
  - We create a temporary array of size n.

**Interviewer perspective:** This is easy to implement, but it violates the O(1) auxiliary-space expectation of an in-place solution.

# **4. Approach 2: Repeated Shifting**

### **Intuition**

Whenever we encounter a zero:

1. Shift every element after that zero one position to the left.
2. Put zero at the last position.
3. Continue searching for other zeroes.

This approach uses no additional array, but shifting is expensive.

### **Code**

```java
class Solution {

    public void moveZeroes(int[] nums) {

        int n = nums.length;

        int i = 0;

        while (i < n) {

            // If the current element is non-zero,
            // nothing needs to be changed.
            if (nums[i] != 0) {
                i++;
                continue;
            }

            // We found a zero.
            // Shift every subsequent element one position left.
            for (int j = i; j < n - 1; j++) {
                nums[j] = nums[j + 1];
            }

            // Place the removed zero at the end.
            nums[n - 1] = 0;

            // Important:
            // Do NOT increment i here.
            //
            // After shifting, another zero might have moved
            // into the current position.
            // We must inspect that position again.
            //
            // Also, n must be reduced because the last
            // position is now a finalized zero.
            n--;
        }
    }
}
```

### **Dry run**

```
Input: [0, 1, 0, 3, 12]

Find zero at index 0.

Shift left:
[1, 0, 3, 12, 0]

Find zero at index 1.

Shift left:
[1, 3, 12, 0, 0]

Remaining elements are non-zero.

Output:
[1, 3, 12, 0, 0]
```

### **Complexity**

- **Time:** O(n²) in the worst case.
  - Each zero can trigger shifting of multiple elements.
  - For an array containing many zeroes at the beginning, the total work is quadratic.
- **Auxiliary Space:** O(1).
  - Only a few variables are used.

**Why is this inefficient?**

Consider:

```
[0, 0, 0, 0, 1]
```

We repeatedly shift the same elements.

We are doing unnecessary work because the same elements are moved multiple times.

# **5. Approach 3: Two Pointers — Swap Non-Zero Elements**

### **Intuition**

Instead of shifting elements, we can use two pointers.

- `i`: scans every element.
- `j`: points to the next position where a non-zero element should go.

Whenever `nums[i]` is non-zero:

- Swap `nums[i]` with `nums[j]`.
- Increment `j`.

Why does this work?

`j` always represents the position where the next non-zero element belongs.

Everything before `j` is already in its correct position.

### **Visualization**

```
Input: [0, 1, 0, 3, 12]

i = scanning pointer
j = next non-zero destination
```

Initially:

```
[0, 1, 0, 3, 12]
 j
```

Read `0`.

Skip it.

Read `1`.

Swap `nums[i]` and `nums[j]`.

```
[1, 0, 0, 3, 12]
    j
```

Read `0`.

Skip it.

Read `3`.

Swap:

```
[1, 3, 0, 0, 12]
       j
```

Read `12`.

Swap:

```
[1, 3, 12, 0, 0]
           j
```

Result:

```
[1, 3, 12, 0, 0]
```

### **Code**

```java
class Solution {

    public void moveZeroes(int[] nums) {

        // i scans the entire array.
        // j tracks the next position for a non-zero element.
        int j = 0;

        for (int i = 0; i < nums.length; i++) {

            // We only care about non-zero elements.
            if (nums[i] != 0) {

                // Swap only when the two pointers differ.
                // If i == j, the element is already in
                // its correct position.
                if (i != j) {

                    int temp = nums[i];
                    nums[i] = nums[j];
                    nums[j] = temp;
                }

                // We have successfully placed one non-zero
                // element in its correct position.
                j++;
            }
        }
    }
}
```

### **Complexity**

- **Time:** O(n).
  - The scanning pointer traverses the array exactly once.
  - Every iteration performs at most one swap.
- **Auxiliary Space:** O(1).
  - Only two pointers and a temporary variable are used.

### **Important observation**

This approach is already optimal in terms of asymptotic time and space complexity.

However, the follow-up asks:

**Could you minimize the total number of operations done?**

We can improve the number of write operations further.

# **6. Approach 4: Two-Pass Compaction + Zero Filling**

### **Intuition**

Think of the array as having two sections:

```
[ Non-zero elements | Zero elements ]
```

We first compact all non-zero elements toward the beginning.

Then fill the remaining positions with zeroes.

The important difference from swapping is that we only overwrite positions when necessary.

### **Code**

```java
class Solution {

    public void moveZeroes(int[] nums) {

        int write = 0;

        // PASS 1:
        // Move all non-zero elements to the beginning.
        for (int read = 0; read < nums.length; read++) {

            if (nums[read] != 0) {

                // Avoid unnecessary writes when the element
                // is already in its correct position.
                if (read != write) {
                    nums[write] = nums[read];
                }

                write++;
            }
        }

        // PASS 2:
        // Everything from write onwards must be zero.
        while (write < nums.length) {
            nums[write] = 0;
            write++;
        }
    }
}
```

### **Dry run**

Input:

```
[0, 1, 0, 3, 12]
```

Initially:

```
write = 0
```

Read `0`:

```
Skip.
```

Read `1`:

```
nums[0] = 1

[1, 1, 0, 3, 12]
    write = 1
```

Read `0`:

```
Skip.
```

Read `3`:

```
nums[1] = 3

[1, 3, 0, 3, 12]
       write = 2
```

Read `12`:

```
nums[2] = 12

[1, 3, 12, 3, 12]
           write = 3
```

Now fill the remaining positions with zeroes:

```
[1, 3, 12, 0, 0]
```

Notice that overwriting earlier positions does not cause problems because the write pointer never moves ahead of the read pointer.

### **Complexity**

- **Time:** O(n).
  - First pass: O(n).
  - Second pass: O(n).
  - Total: O(n) + O(n) = O(n).
- **Auxiliary Space:** O(1).

This approach is very efficient and easy to understand.

# **7. Approach 5: Optimal — Single-Pass Write Pointer**

This is the approach I would recommend in an interview.

### **Core mental model**

Imagine that the array has two regions:

```
| Processed non-zero elements | Unprocessed elements |
0                             write
```

We maintain a pointer called `write`.

**Invariant:**

Every position before `write` contains a non-zero element in its correct relative order.

When we encounter a non-zero element:

- Place it at `write`.
- Move `write` forward.

When we encounter zero:

\- Do nothing.

At the end, all positions from `write` onward must be zero.

But here is the interesting part:

**We don't even need to fill the remaining positions with zeroes in another pass if we use swaps.**

We can swap each non-zero element into its correct position.

This is the single-pass swapping solution from Approach 3, with an important optimization: skip self-swaps.

### **Code**

```java
class Solution {

    public void moveZeroes(int[] nums) {

        // write points to the next position where
        // a non-zero element should be placed.
        int write = 0;

        // Read each element exactly once.
        for (int read = 0; read < nums.length; read++) {

            // Zeroes are ignored.
            // We only process non-zero elements.
            if (nums[read] != 0) {

                // If read and write differ, the current
                // non-zero element must be moved.
                //
                // The element at write is guaranteed to be zero
                // because all non-zero elements before write
                // have already been processed.
                if (read != write) {

                    // Swap the current non-zero element
                    // with the zero at the destination.
                    int temp = nums[write];
                    nums[write] = nums[read];
                    nums[read] = temp;
                }

                // This position is now finalized.
                write++;
            }
        }
    }
}
```

This is equivalent to Approach 3, but expressed using `read` and `write` terminology to make the invariant clearer.

### **Why is this optimal?**

Let's understand with an example.

```
Input: [0, 1, 0, 3, 12]
```

Initially:

```
write = 0
```

| Read | Value | Action            | Array          |
| ---- | ----- | ----------------- | -------------- |
| 0    | 0     | Skip              | `[0,1,0,3,12]` |
| 1    | 1     | Swap with index 0 | `[1,0,0,3,12]` |
| 2    | 0     | Skip              | `[1,0,0,3,12]` |
| 3    | 3     | Swap with index 1 | `[1,3,0,0,12]` |
| 4    | 12    | Swap with index 2 | `[1,3,12,0,0]` |

Final result:

```
[1, 3, 12, 0, 0]
```

### **Complexity**

- **Time:** O(n).
  - We traverse the array exactly once.
  - Each element is examined once.
  - Each non-zero element causes at most one swap.
- **Auxiliary Space:** O(1).
  - No additional data structures are created.

### **Why does this minimize operations?**

Let's distinguish between two kinds of operations:

1. Comparisons: checking whether an element is zero.
2. Writes: modifying array positions.

Every element must be inspected at least once in the general case, so O(n) scanning is unavoidable.

For the swapping implementation:

- If a non-zero element is already in the correct position, we perform no write.
- If it is not in the correct position, we move it using one swap.

The number of swaps is exactly the number of non-zero elements that originally had at least one zero before them.

This is minimal among solutions based on individual non-zero element movements.

# **8. An even simpler optimal implementation: Write + Fill**

There is another implementation that is particularly easy to explain and is often preferred in interviews.

```java
class Solution {

    public void moveZeroes(int[] nums) {

        int write = 0;

        // Move non-zero elements to the front.
        for (int num : nums) {

            if (num != 0) {
                nums[write++] = num;
            }
        }

        // Fill all remaining positions with zero.
        while (write < nums.length) {
            nums[write++] = 0;
        }
    }
}
```

This is the implementation I would choose if the interviewer values simplicity and readability.

**Important distinction:** This version writes every non-zero element, including elements already in their correct positions. The previous swap version avoids self-swaps, and the conditional two-pass version avoids those unnecessary writes as well.

# **9. Edge cases**

Make sure you can handle these cases confidently.

| Input           | Output          | Reason                  |
| --------------- | --------------- | ----------------------- |
| `[0]`           | `[0]`           | Single zero             |
| `[1]`           | `[1]`           | Single non-zero         |
| `[0,0,0]`       | `[0,0,0]`       | All zeroes              |
| `[1,2,3]`       | `[1,2,3]`       | No zeroes               |
| `[0,1,2]`       | `[1,2,0]`       | Zero at beginning       |
| `[1,2,0]`       | `[1,2,0]`       | Zero at end             |
| `[0,0,1,2]`     | `[1,2,0,0]`     | Multiple leading zeroes |
| `[1,0,0,2,0,3]` | `[1,2,3,0,0,0]` | Multiple zeroes         |
| `[-1,0,-2,0,3]` | `[-1,-2,3,0,0]` | Negative values         |

The most important edge case to test is an array with no zeroes. Your algorithm should avoid unnecessary modifications.

# **10. Interview follow-up questions and answers**

### **Q1. Why can't we simply sort the array?**

Sorting would change the relative order of non-zero elements.

For example:

```
Input:  [3, 0, 1, 2]

Required: [3, 1, 2, 0]

Sorting:  [0, 1, 2, 3]
```

The problem requires stable ordering, not sorting.

### **Q2. Why does the write pointer never become greater than the read pointer?**

Because `write` increments only when we encounter a non-zero element.

The read pointer processes every element, while the write pointer processes only non-zero elements.

Therefore:

```
write <= read + 1
```

More precisely, immediately before processing `nums[read]`, `write <= read`.

This guarantees that we never overwrite an unprocessed element.

### **Q3. Why does swapping preserve relative order?**

Consider the non-zero elements:

```
[4, 7, 2]
```

The read pointer encounters them in exactly this order.

Each encountered non-zero element is placed at the next available destination.

Therefore, the resulting sequence remains:

```
[4, 7, 2]
```

The relative order is preserved.

### **Q4. Can we solve it using a single pointer?**

Yes, using the two-pass compaction approach.

The first pointer tracks the next write position, and a for-each loop scans the elements.

However, conceptually, there are still two roles: reading and writing.

### **Q5. Can we minimize the number of swaps?**

Yes.

Only swap when:

```
read != write
```

If both pointers are equal, the element is already in its correct position.

### **Q6. What is the maximum number of swaps?**

For an array of length `n`, the maximum is:

```
Number of non-zero elements
```

More precisely, the number of swaps is the number of non-zero elements that originally have at least one zero before them.

For example:

```
[0, 0, 1, 2, 3]
```

Three swaps are needed.

```
[1, 2, 3, 0, 0]
```

### **Q7. Can this algorithm be used for other problems?**

Absolutely. The same read/write pointer pattern is useful for:

- Remove Element (LeetCode 27).
- Remove Duplicates from Sorted Array (LeetCode 26).
- Move all negative numbers to one side.
- Partition an array based on a condition.
- Remove unwanted elements in-place.

# **11. Final interview comparison**

| Approach                         | Time  | Space | Stable? | Recommendation                           |
| -------------------------------- | ----- | ----- | ------- | ---------------------------------------- |
| Extra array                      | O(n)  | O(n)  | Yes     | Simple but violates in-place expectation |
| Repeated shifting                | O(n²) | O(1)  | Yes     | Avoid                                    |
| Swap with two pointers           | O(n)  | O(1)  | Yes     | Excellent                                |
| Two-pass compaction              | O(n)  | O(1)  | Yes     | Excellent                                |
| Single-pass conditional swapping | O(n)  | O(1)  | Yes     | Excellent                                |

## **My recommendation**

For an interview, remember these three things:

1. **Brute force:** Shift elements whenever you find zero — O(n²).
2. **Better:** Use a read pointer and a write pointer to compact non-zero elements.
3. **Optimal:** Use conditional swapping to avoid unnecessary writes.

The most important mental model is:

```
write = position where the next non-zero belongs

read = position currently being examined

If nums[read] != 0:
    Move it to nums[write]
    Increment write

Otherwise:
    Ignore it
```

**One pattern worth remembering:** Whenever a problem asks you to remove, move, filter, or rearrange elements in-place while preserving relative order, immediately consider the **Read Pointer + Write Pointer (Slow-Fast Pointers)** technique.
