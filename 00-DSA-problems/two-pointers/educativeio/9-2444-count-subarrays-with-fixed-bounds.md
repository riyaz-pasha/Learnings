# **LeetCode 2444. Count Subarrays With Fixed Bounds**

**Difficulty:** Hard\
**Pattern:** Sliding Window + Three Indices (Last Seen Positions)

## **0. Simplify the problem statement**

You are given:

- An integer array `nums`.
- An integer `minK`.
- An integer `maxK`.

You need to count the number of **contiguous subarrays** satisfying BOTH conditions:

1. The minimum element of the subarray must be exactly `minK`.
2. The maximum element of the subarray must be exactly `maxK`.

In other words, every valid subarray must:

- Contain at least one occurrence of `minK`.
- Contain at least one occurrence of `maxK`.
- Not contain any element smaller than `minK`.
- Not contain any element greater than `maxK`.

### **Example**

```
nums = [1, 3, 5, 2, 7, 5]
minK = 1
maxK = 5
```

Valid subarrays include:

```
[1, 3, 5]
[1, 3, 5, 2]
```

Why?

Both contain `1` and `5`, and every element lies within `[1, 5]`.

But:

```
[1, 3]
```

is invalid because it does not contain `5`.

```
[3, 5]
```

is invalid because it does not contain `1`.

```
[1, 3, 5, 2, 7]
```

is invalid because `7 > maxK`.

**Our goal:** Count all valid contiguous subarrays, not just find their lengths.

## **1. Clarifying questions to ask the interviewer**

| Question                                        | Why clarify?                                                                                     |
| ----------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| Can the array contain negative numbers?         | To understand the input domain.                                                                  |
| Can `minK == maxK`?                             | Important for handling the case where one value satisfies both minimum and maximum requirements. |
| Can the array contain duplicates?               | We must correctly handle multiple occurrences of the boundary values.                            |
| What should happen if no valid subarray exists? | Confirm that the answer should be zero.                                                          |
| Can the answer exceed the `int` range?          | Determines whether we need `long`.                                                               |

The important observation: The answer can be quadratic in the array length, so we should use `long` for the result.

## **2. Core intuition: Three Last-Seen Indices**

This is the most important part of the problem.

Instead of generating every possible subarray and checking its minimum and maximum, ask:

**If a subarray ends at index&#x20;**`i`**, how many valid subarrays can I form by choosing different starting indices?**

We can answer this in O(1) using three indices.

Maintain:

```
int lastMin = -1;
int lastMax = -1;
int lastInvalid = -1;
```

Their meanings:

| Variable      | Meaning                                                      |
| ------------- | ------------------------------------------------------------ |
| `lastMin`     | Most recent index where `nums[i] == minK`                    |
| `lastMax`     | Most recent index where `nums[i] == maxK`                    |
| `lastInvalid` | Most recent index where the value was outside `[minK, maxK]` |

Let's understand why these three indices are sufficient.

### **2.1 First understand the invalid boundary**

Suppose:

```
nums = [1, 3, 5, 2, 7, 5]
minK = 1
maxK = 5
```

Consider the element `7` at index `4`.

Since:

```
7 > maxK
```

No valid subarray ending at index `4` can include this `7`.

In fact, any subarray starting at index `0`, `1`, `2`, `3`, or `4` and ending at index `4` is invalid.

Therefore:

```
lastInvalid = 4;
```

Any future valid subarray must start strictly after index `4`.

This gives us our first restriction:

\\[ start > lastInvalid \\]

### **2.2 Now understand the minimum and maximum boundaries**

Consider:

```
nums = [1, 3, 5, 2]
```

We have:

```
minK = 1
maxK = 5
```

At index `3`:

```
lastMin = 0
lastMax = 2
lastInvalid = -1
```

We want to count valid subarrays ending at index `3`.

Let's enumerate their possible starting positions:

| Start | Subarray    | Valid?           |
| ----- | ----------- | ---------------- |
| 0     | `[1,3,5,2]` | Yes              |
| 1     | `[3,5,2]`   | No: missing 1    |
| 2     | `[5,2]`     | No: missing 1    |
| 3     | `[2]`       | No: missing both |

Only one valid subarray exists.

Why?

A valid subarray must include:

- The latest occurrence of `minK`.
- The latest occurrence of `maxK`.

The latest occurrence of these two values is at:

\\[ \max(lastMin,lastMax)=\max(0,2)=2 \\]

Therefore, the starting index must be at or before index `0`, because we need to include both boundary values.

More generally:

\\[ start \leq \min(lastMin,lastMax) \\]

Notice the difference:

- `lastInvalid` gives the earliest allowed starting position.
- `min(lastMin, lastMax)` gives the latest allowed starting position.

Combining both:

\\[ lastInvalid < start \leq \min(lastMin,lastMax) \\]

The number of valid starting positions is therefore:

\\[ \boxed{\max(0,\min(lastMin,lastMax)-lastInvalid)} \\]

This is the entire trick!

### **2.3 Why do we take the minimum of&#x20;**`lastMin`**&#x20;and&#x20;**`lastMax`**?**

This is a very important detail.

Suppose:

```
nums = [1, 3, 5, 2, 1, 4, 5]
```

At index `6`:

```
lastMin = 4
lastMax = 6
```

The most recent occurrence of `minK` is at index `4`.

The most recent occurrence of `maxK` is at index `6`.

To include BOTH values, our starting index cannot be greater than `4`.

For example:

```
Start at 4: [1, 4, 5]       Valid
Start at 5: [4, 5]          Invalid (missing 1)
Start at 6: [5]             Invalid (missing 1)
```

So:

\\[ \min(4,6)=4 \\]

The smaller index determines the latest possible starting position.

**Memory trick: The older of the two required boundary occurrences decides how far right we can move the starting pointer.**

### **2.4 Visualize the valid starting positions**

Suppose:

```
lastInvalid = 2
lastMin     = 5
lastMax     = 7
```

Then:

```
Index:       0  1  2  3  4  5  6  7  8
                         |        |
                         5        7
```

The starting index must satisfy:

```
start > 2
start <= 5
```

Possible starting positions:

```
3, 4, 5
```

Therefore:

```
Number of valid subarrays ending at index 8 = 3
```

Mathematically:

\\[ \min(5,7)-2=3 \\]

### **2.5 The complete algorithm**

For every index `i`:

1. If the current number is outside `[minK, maxK]`, update `lastInvalid`.
2. If the current number equals `minK`, update `lastMin`.
3. If the current number equals `maxK`, update `lastMax`.
4. Count all valid subarrays ending at this index:

\\[ count_i=\max(0,\min(lastMin,lastMax)-lastInvalid) \\]

5\. Add this count to the answer.

The final answer is:

\\[ \boxed{ Answer=\sum\_{i=0}^{n-1} \max(0,\min(lastMin,lastMax)-lastInvalid) } \\]

All three indices are updated while scanning from left to right.

## **3. Dry run with a complete example**

Input:

```
nums = [1, 3, 5, 2, 7, 5]
minK = 1
maxK = 5
```

Initially:

```
lastMin = -1
lastMax = -1
lastInvalid = -1
answer = 0
```

| i | nums[i] | lastMin | lastMax | lastInvalid | Valid subarrays ending here | Added |
| - | ------- | ------- | ------- | ----------- | --------------------------- | ----- |
| 0 | 1       | 0       | -1      | -1          | None                        | 0     |
| 1 | 3       | 0       | -1      | -1          | None                        | 0     |
| 2 | 5       | 0       | 2       | -1          | `[1,3,5]`                   | 1     |
| 3 | 2       | 0       | 2       | -1          | `[1,3,5,2]`                 | 1     |
| 4 | 7       | 0       | 2       | 4           | None                        | 0     |
| 5 | 5       | 0       | 5       | 4           | None                        | 0     |

Final answer:

```
1 + 1 = 2
```

Output:

```
2
```

Notice what happens at index `5`.

Even though we encountered `5`, the most recent `1` is at index `0`, but the last invalid element is at index `4`.

Therefore:

\\[ \min(0,5)-4=-4 \\]

After applying `max(0, -4)`, we add zero.

This is exactly why we need `lastInvalid`.

## **4. All solutions in Java 24**

### **Approach 1: Brute Force — O(n²)**

**Mental model:** Generate every subarray, maintain its minimum and maximum, and check whether they match `minK` and `maxK`.

We can optimize brute force slightly: once an element goes outside the permitted range, extending the current subarray cannot make it valid again. Therefore, break immediately.

```java

class Solution {

    public long countSubarrays(int[] nums, int minK, int maxK) {

        int n = nums.length;
        long answer = 0;

        // Fix every possible starting index.
        for (int start = 0; start < n; start++) {

            int currentMin = Integer.MAX_VALUE;
            int currentMax = Integer.MIN_VALUE;

            // Extend the subarray one element at a time.
            for (int end = start; end < n; end++) {

                int value = nums[end];

                // Update the minimum and maximum of the current subarray.
                currentMin = Math.min(currentMin, value);
                currentMax = Math.max(currentMax, value);

                // If an element is outside [minK, maxK],
                // extending this subarray can never make it valid.
                if (value < minK || value > maxK) {
                    break;
                }

                // A subarray is valid only when BOTH its minimum
                // and maximum exactly match the required boundaries.
                if (currentMin == minK && currentMax == maxK) {
                    answer++;
                }
            }
        }

        return answer;
    }
}

/*
TIME COMPLEXITY: O(n^2)
- Outer loop considers n starting positions.
- Inner loop can examine up to n elements.
- Updating minimum and maximum takes O(1).
- Worst case occurs when every element is within the permitted range.

SPACE COMPLEXITY: O(1)
- Only a few variables are maintained.
- No additional data structures are used.

DRAWBACK:
- We repeatedly examine overlapping subarrays.
- The same elements participate in many different calculations.
- With n = 100,000, quadratic complexity is too slow.
*/

```

### **Approach 2: Optimal — Sliding Window / Three Indices — O(n)**

This is the recommended interview solution.

We don't actually need a traditional sliding window with explicit `left` and `right` pointers.

Instead, we remember the most recent positions of three important events:

1. Encountering `minK`.
2. Encountering `maxK`.
3. Encountering an invalid element.

The three indices implicitly represent the boundaries of all valid windows ending at the current index.

```java

class Solution {

    public long countSubarrays(int[] nums, int minK, int maxK) {

        // Most recent occurrence of minK.
        int lastMin = -1;

        // Most recent occurrence of maxK.
        int lastMax = -1;

        // Most recent index containing a value outside [minK, maxK].
        int lastInvalid = -1;

        // Use long because the answer can be O(n^2).
        long answer = 0;

        for (int i = 0; i < nums.length; i++) {

            int value = nums[i];

            // STEP 1:
            // An element outside the permitted range makes
            // every subarray containing it invalid.
            //
            // Therefore, no valid subarray ending at the current
            // or future positions can start at or before this index,
            // unless a future invalid index moves the boundary further.
            if (value < minK || value > maxK) {
                lastInvalid = i;
            }

            // STEP 2:
            // Remember the latest position of the required minimum.
            if (value == minK) {
                lastMin = i;
            }

            // STEP 3:
            // Remember the latest position of the required maximum.
            if (value == maxK) {
                lastMax = i;
            }

            // IMPORTANT:
            // We deliberately use two independent if statements.
            // When minK == maxK, both positions must be updated.
            //
            // STEP 4:
            // To construct a valid subarray ending at i:
            //
            // A. Starting index must be greater than lastInvalid.
            //    Otherwise, the subarray contains an invalid element.
            //
            // B. Starting index must be <= lastMin.
            //    Otherwise, the subarray misses the latest required minK.
            //
            // C. Starting index must be <= lastMax.
            //    Otherwise, the subarray misses the latest required maxK.
            //
            // Combining B and C:
            // start <= min(lastMin, lastMax)
            //
            // Combining A, B and C:
            // lastInvalid < start <= min(lastMin, lastMax)
            //
            // Number of possible starting positions:
            // min(lastMin, lastMax) - lastInvalid
            //
            // If this value is negative or zero, no valid
            // starting position exists.

            int rightmostValidStart = Math.min(lastMin, lastMax);

            int validStarts = rightmostValidStart - lastInvalid;

            answer += Math.max(0, validStarts);
        }

        return answer;
    }
}

/*
TIME COMPLEXITY: O(n)

- We traverse the array exactly once.
- Each iteration performs:
    1. A constant number of comparisons.
    2. A constant number of assignments.
    3. Two Math.min/Math.max operations.
    4. One addition to the answer.
- Every operation takes O(1).
- Total: O(n).

SPACE COMPLEXITY: O(1)

- lastMin, lastMax, lastInvalid and answer are maintained.
- No arrays, maps, sets, or other data structures are required.
- Auxiliary space is constant.

WHY THIS IS OPTIMAL:

- We must inspect every element at least once: Omega(n).
- Our algorithm processes every element exactly once: O(n).
- Therefore, the algorithm achieves optimal O(n) time.

IMPORTANT JAVA DETAIL:

- The return type is long, not int.
- For an array of length n, the maximum possible number
  of non-empty subarrays is n * (n + 1) / 2.
- For n = 100,000, this equals 5,000,050,000.
- This exceeds Integer.MAX_VALUE.
*/

```

## **5. Edge cases to remember**

| Case                             | Input                                 | Expected output | Reason                      |
| -------------------------------- | ------------------------------------- | --------------- | --------------------------- |
| All elements equal to boundaries | `[1,1,1,1]`, minK=1, maxK=1           | 10              | Every subarray is valid     |
| Missing minimum                  | `[2,3,5]`, minK=1, maxK=5             | 0               | No occurrence of minK       |
| Missing maximum                  | `[1,2,3]`, minK=1, maxK=5             | 0               | No occurrence of maxK       |
| Invalid element in between       | `[1,7,5]`, minK=1, maxK=5             | 0               | Cannot include 7            |
| Multiple occurrences             | `[1,5,1,5]`, minK=1, maxK=5           | 6               | Multiple valid combinations |
| Only two elements                | `[1,5]`, minK=1, maxK=5               | 1               | Entire array is valid       |
| Large array                      | 100,000 occurrences of 1, minK=maxK=1 | 5,000,050,000   | Requires long               |

### **Particularly important:&#x20;**`minK == maxK`

Consider:

```
nums = [1, 1, 1, 1]
minK = 1
maxK = 1
```

Every possible subarray is valid.

The number of subarrays is:

\\[ \frac{n(n+1)}{2} \\]

For four elements:

\\[ \frac{4 \times 5}{2}=10 \\]

Our optimal algorithm handles this automatically.

At index `i`, both `lastMin` and `lastMax` become `i`.

Therefore:

\\[ count_i=i-lastInvalid \\]

Since `lastInvalid = -1`:

\\[ count_i=i+1 \\]

Total:

\\[ 1+2+3+4=10 \\]

**Interview warning:** Do not use `else if` when updating `lastMin` and `lastMax`. Both conditions must be checked independently.

## **6. Interviewer follow-up questions**

### **Q1. Why do we use&#x20;**`min(lastMin, lastMax)`**&#x20;instead of&#x20;**`max(lastMin, lastMax)`**?**

Because the starting index must include both required boundary elements.

Suppose:

```
lastMin = 3
lastMax = 7
```

If we start at index `4`, we lose the required minimum at index `3`.

Therefore, the starting index cannot exceed `3`.

Hence:

```
Math.min(lastMin, lastMax)
```

The earlier of the two latest occurrences determines the boundary.

### **Q2. Why do we use&#x20;**`lastInvalid = i`**?**

Because an element outside `[minK, maxK]` makes every subarray containing it invalid.

For a subarray ending at `i`, its starting index must be strictly greater than the last invalid index.

```
start > lastInvalid
```

### **Q3. Why do we add the count at every index instead of maintaining one global window?**

Because we are counting subarrays, not finding the longest valid subarray.

Every subarray has exactly one ending index.

If we calculate the number of valid subarrays ending at each index and add them, we count every valid subarray exactly once.

### **Q4. Can we solve this using a conventional sliding window?**

Yes.

One alternative is to use the identity:

\\[ FixedBounds = AtMost(maxK) - AtMost(maxK-1) \\]

However, this alone does not enforce the presence of `minK`. You would need an additional counting condition or a more elaborate formulation.

The three-index technique is much simpler and gives O(n) time with O(1) space.

### **Q5. Can we use an&#x20;**`int`**&#x20;for the answer?**

No.

For `n = 100000`:

\\[ \frac{100000 \times 100001}{2} =5,000,050,000 \\]

This exceeds the maximum signed 32-bit integer.

Always use `long`.

### **Q6. Why is this considered a sliding-window problem when there is no left pointer?**

A sliding window does not always require explicitly maintaining `left` and `right`.

Here:

- `i` acts as the right boundary.
- `lastInvalid + 1` represents the earliest possible starting position.
- `min(lastMin, lastMax)` represents the latest possible starting position.

We calculate all valid windows ending at `i` without explicitly iterating over their starting positions.

This is sometimes called an **implicit sliding window**.

## **7. The most important takeaway — Remember this pattern**

Whenever a problem asks:

- Count subarrays satisfying certain required elements.
- Reject subarrays containing certain invalid elements.
- Count all valid subarrays ending at every index.

Think about maintaining **last-seen positions**.

For this particular problem, remember just three variables:

```
int lastMin = -1;
int lastMax = -1;
int lastInvalid = -1;
```

And one formula:

```
answer += Math.max(
    0,
    Math.min(lastMin, lastMax) - lastInvalid
);
```

The entire O(n) solution comes from understanding this inequality:

\\[ \boxed{ lastInvalid < start \leq \min(lastMin,lastMax) } \\]

**My recommendation for interviews:** First explain why the valid starting indices form a continuous range. Then derive the inequality. Finally, derive the counting formula. This is much stronger than simply memorizing three variables and one line of code.
