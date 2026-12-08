# **1537. Get the Maximum Score**

**Difficulty:** Hard\
**Pattern:** Two Pointers + Greedy + Segment Sum\
**Optimal Time Complexity:** \\(O(n+m)\\)\
**Optimal Space Complexity:** \\(O(1)\\)

# **0. Simplify the Problem Statement**

You are given two **sorted arrays containing distinct integers**.

You can start from either array and travel from left to right.

The interesting rule is:

Whenever you encounter a number that exists in both arrays, you can switch from your current array to the other array.

Your goal is to collect the maximum possible sum.

You cannot:

- Move backwards.
- Skip elements within the array you are currently traversing.
- Switch arrays at arbitrary positions.
- Collect the same common element twice.

You can switch only at common elements.

**In simple words:**

Imagine two roads with some common intersections.

- You can start on either road.
- Between intersections, each road has its own sequence of numbers.
- At an intersection, you can choose which road to take next.
- You want to choose the road segments that give you the maximum total sum.

The key observation is:

**Between two common elements, you must choose one entire segment. Choose the segment with the larger sum.**

That's the foundation of the optimal solution.

# **1. Clarifying Questions to Ask the Interviewer**

| Question                                         | Why clarify?                                                        |
| ------------------------------------------------ | ------------------------------------------------------------------- |
| Are both arrays sorted?                          | Enables the two-pointer technique.                                  |
| Are elements distinct within each array?         | Avoids duplicate-handling complexity.                               |
| Can an element appear in both arrays?            | These are the switching points.                                     |
| Can we start from either array?                  | Determines whether we need to consider both starting possibilities. |
| Can we switch only at common elements?           | Defines the valid traversal.                                        |
| Should we return the answer modulo \\(10^9+7\\)? | Prevents integer overflow and matches the expected output.          |
| Can array lengths reach \\(10^5\\)?              | Helps determine whether an \\(O(n+m)\\) solution is necessary.      |

The given constraints establish that a linear solution is sufficient.

# **2. Core Intuition: Divide the Arrays into Segments**

This is the most important part of the problem.

Instead of thinking about individual elements, think about **segments between common elements**.

Consider:

```
nums1 = [2, 4, 5, 8, 10]
nums2 = [4, 6, 8, 9]
```

The common elements are:

```
4 and 8
```

These common elements divide both arrays into segments.

Visualize them:

```
nums1:  2 | 4 | 5 | 8 | 10
nums2:    | 4 | 6 | 8 | 9
```

The segments are:

| Segment         | nums1 | Sum | nums2 | Sum |
| --------------- | ----- | --- | ----- | --- |
| Before 4        | [2]   | 2   | []    | 0   |
| Between 4 and 8 | [5]   | 5   | [6]   | 6   |
| After 8         | [10]  | 10  | [9]   | 9   |

At every common element, we can switch arrays.

Therefore, we independently choose the maximum-sum segment between consecutive common elements.

Our choices:

```
Before 4:
max(2, 0) = 2

Between 4 and 8:
max(5, 6) = 6

After 8:
max(10, 9) = 10
```

Common elements:

```
4 + 8
```

Total:

```
2 + 4 + 6 + 8 + 10 = 30
```

Maximum score:

```
30
```

One optimal path is:

```
nums1: 2 -> 4
                 \
                  6 -> 8
                        \
                         10

nums2:       4 -> 6 -> 8 -> 9
```

We start in `nums1`, switch to `nums2` at `4`, and switch back to `nums1` at `8`.

Result:

```
[2, 4, 6, 8, 10]
```

**Important mental model:**

The common elements are checkpoints. Between two checkpoints, choose the road with the larger sum.

You don't need to explore every possible path!

# **3. Optimal Approach: Two Pointers + Greedy**

We use:

- `i` to traverse `nums1`.
- `j` to traverse `nums2`.
- `sum1` to accumulate elements from the current segment of `nums1`.
- `sum2` to accumulate elements from the current segment of `nums2`.
- `result` to maintain the maximum score.

## **Why two pointers?**

Both arrays are sorted.

At every iteration, compare:

```
nums1[i] and nums2[j]
```

There are three possibilities.

### **Case 1: nums1[i] < nums2[j]**

```
if (nums1[i] < nums2[j])
```

The current element in `nums1` is smaller.

Since arrays are sorted, this element cannot appear later in `nums2`.

Therefore, we accumulate it in `sum1` and advance `i`.

Example:

```
nums1 = [2, 4, 5, 8]
nums2 = [4, 6, 8]

             i
nums1 = [2, 4, 5, 8]
             j
nums2 = [4, 6, 8]
```

Actually, if we compare `2` and `4`, we accumulate `2` and advance the first pointer.

We continue until both pointers reach the same common element.

### **Case 2: nums1[i] > nums2[j]**

```
else if (nums1[i] > nums2[j])
```

The current element in `nums2` is smaller.

Accumulate it in `sum2` and advance `j`.

### **Case 3: nums1[i] == nums2[j]**

This is the most important case.

We have encountered a common element.

We can switch arrays here.

We have two possible segment sums:

```
sum1
sum2
```

Choose the larger one and add the common element exactly once.

```
result += Math.max(sum1, sum2) + nums1[i];
```

Then reset both segment sums:

```
sum1 = 0;
sum2 = 0;
```

And advance both pointers:

```
i++;
j++;
```

Why reset?

Because we have completed the current segment and are now starting a completely new segment.

# **4. Complete Dry Run**

Let's execute the algorithm using Example 1.

```
nums1 = [2, 4, 5, 8, 10]
nums2 = [4, 6, 8, 9]
```

Initially:

```
i = 0
j = 0

sum1 = 0
sum2 = 0
result = 0
```

### **Step 1: Compare 2 and 4**

```
2 < 4
```

Accumulate in `sum1`.

```
sum1 = 2
sum2 = 0
```

Move `i`.

### **Step 2: Compare 4 and 4**

Common element!

Choose:

```
max(sum1, sum2) = max(2, 0) = 2
```

Add the common element `4`.

```
result = 0 + 2 + 4 = 6
```

Reset:

```
sum1 = 0
sum2 = 0
```

Move both pointers.

### **Step 3: Compare 5 and 6**

```
5 < 6
```

Accumulate in `sum1`.

```
sum1 = 5
```

Move `i`.

### **Step 4: Compare 8 and 6**

```
8 > 6
```

Accumulate in `sum2`.

```
sum2 = 6
```

Move `j`.

### **Step 5: Compare 8 and 8**

Common element!

Choose:

```
max(5, 6) = 6
```

Add common element `8`.

```
result = 6 + 6 + 8 = 20
```

Reset both sums.

Move both pointers.

### **Step 6: Compare 10 and 9**

```
10 > 9
```

Accumulate in `sum2`.

```
sum2 = 9
```

Move `j`.

Now `j` reaches the end.

### **Step 7: Process remaining elements**

The remaining elements in `nums1` and `nums2` must also be considered.

```
sum1 = 0
sum2 = 9
```

Accumulate the remaining `10` from `nums1`.

```
sum1 = 10
```

Finally:

```
result += max(sum1, sum2)

result = 20 + max(10, 9)
       = 30
```

Answer:

```
30
```

## **Complete dry-run table**

| Step    | nums1[i] | nums2[j] | sum1 | sum2 | result |
| ------- | -------- | -------- | ---- | ---- | ------ |
| Initial | 2        | 4        | 0    | 0    | 0      |
| 1       | 4        | 4        | 2    | 0    | 0      |
| 2       | 5        | 6        | 0    | 0    | 6      |
| 3       | 8        | 6        | 5    | 0    | 6      |
| 4       | 8        | 8        | 5    | 6    | 6      |
| 5       | 10       | 9        | 0    | 0    | 20     |
| 6       | End      | 9        | 10   | 9    | 20     |
| Final   |          |          | 10   | 9    | 30     |

# **5. All Possible Solutions in Java 24**

## **Approach 1: Brute Force — Enumerate Every Valid Path**

**Mental model:** Generate every possible path by making a choice at each common element.

At every common element, we can:

- Continue in the current array.
- Switch to the other array.

We explore both possibilities using recursion.

This approach is useful for understanding the problem, but it is not suitable for the given constraints.

```java
import java.util.*;

class SolutionBruteForce {

    private static final long MOD = 1_000_000_007L;

    public int maxSum(int[] nums1, int[] nums2) {

        // Enumerate valid paths starting from either array.
        long answer = Math.max(
            dfs(nums1, nums2, 0, 0, 0),
            dfs(nums2, nums1, 0, 0, 0)
        );

        return (int) (answer % MOD);
    }

    private long dfs(
        int[] current,
        int[] other,
        int i,
        int j,
        long currentSum
    ) {

        // Once the current array is exhausted, we can finish
        // the path using the remaining elements of that array.
        if (i == current.length) {

            long sum = currentSum;

            for (int k = j; k < other.length; k++) {
                sum += other[k];
            }

            return sum;
        }

        // Find the next common element between the two arrays.
        // This implementation deliberately uses a simple scan
        // to illustrate the brute-force approach.
        int nextCommon = -1;
        int otherIndex = -1;

        for (int k = i; k < current.length; k++) {

            for (int l = j; l < other.length; l++) {

                if (current[k] == other[l]) {
                    nextCommon = k;
                    otherIndex = l;
                    break;
                }
            }

            if (nextCommon != -1) {
                break;
            }
        }

        // No more common elements:
        // We must finish along the current array.
        if (nextCommon == -1) {

            long sum = currentSum;

            for (int k = i; k < current.length; k++) {
                sum += current[k];
            }

            return sum;
        }

        // Sum the segment before the common element.
        long segmentSum = currentSum;

        for (int k = i; k < nextCommon; k++) {
            segmentSum += current[k];
        }

        // Include the common element exactly once.
        long switchPoint = current[nextCommon];

        // Option 1:
        // Continue in the current array.
        long stay = dfs(
            current,
            other,
            nextCommon + 1,
            otherIndex + 1,
            segmentSum + switchPoint
        );

        // Option 2:
        // Switch to the other array.
        // The remaining segment is now traversed in the other array.
        long switchPath = dfs(
            other,
            current,
            otherIndex + 1,
            nextCommon + 1,
            segmentSum + switchPoint
        );

        return Math.max(stay, switchPath);

        /*
         * TIME COMPLEXITY:
         *
         * O(n * m * 2^c) in this straightforward implementation,
         * where c is the number of common elements.
         *
         * The nested scans locate common elements, and recursion
         * explores alternative choices at common elements.
         *
         * SPACE COMPLEXITY:
         *
         * O(c) recursion stack in the worst case.
         *
         * This is not viable when both arrays have length 10^5.
         */
    }
}
```

**Important:** This brute-force implementation is primarily illustrative. Its repeated scanning and recursive exploration are unnecessary. We can do much better by exploiting sorted order.

## **Approach 2: HashSet + Segment Traversal**

Another way is to put all elements of one array into a `HashSet`.

Then traverse the other array to identify common elements.

However, we still need to calculate the segment sums in both arrays.

A HashSet can identify common elements in expected \\(O(1)\\) lookup time, but it does not eliminate the need to traverse both arrays.

We can implement this approach as follows:

```java
import java.util.*;

class SolutionHashSet {

    private static final long MOD = 1_000_000_007L;

    public int maxSum(int[] nums1, int[] nums2) {

        // Store all elements of nums2 for quick membership checks.
        Set<Integer> set = new HashSet<>();

        for (int num : nums2) {
            set.add(num);
        }

        // Find the common elements in nums1.
        List<Integer> common = new ArrayList<>();

        for (int num : nums1) {

            if (set.contains(num)) {
                common.add(num);
            }
        }

        long sum1 = 0;
        long sum2 = 0;
        long result = 0;

        int i = 0;
        int j = 0;

        // Process each common element as a segment boundary.
        for (int commonValue : common) {

            // Accumulate nums1 until the common element.
            while (i < nums1.length &&
                   nums1[i] != commonValue) {

                sum1 += nums1[i++];
            }

            // Accumulate nums2 until the common element.
            while (j < nums2.length &&
                   nums2[j] != commonValue) {

                sum2 += nums2[j++];
            }

            // Choose the better segment and include the
            // common element exactly once.
            result = (result + Math.max(sum1, sum2)
                      + commonValue) % MOD;

            // Skip the common element in both arrays.
            i++;
            j++;

            // Start accumulating the next segment.
            sum1 = 0;
            sum2 = 0;
        }

        // Handle elements after the last common element.
        while (i < nums1.length) {
            sum1 += nums1[i++];
        }

        while (j < nums2.length) {
            sum2 += nums2[j++];
        }

        result = (result + Math.max(sum1, sum2)) % MOD;

        return (int) result;

        /*
         * TIME COMPLEXITY:
         *
         * O(n + m) expected.
         *
         * Building the HashSet takes O(m).
         * Finding common elements takes O(n) expected.
         * Traversing both arrays takes O(n + m).
         *
         * SPACE COMPLEXITY:
         *
         * O(m + c).
         *
         * HashSet requires O(m).
         * Common-element list requires O(c).
         *
         * This works, but uses additional memory unnecessarily.
         */
    }
}
```

This solution is linear, but we can remove the HashSet entirely.

Why?

Because both arrays are already sorted!

## **Approach 3: Optimal — Two Pointers + Greedy**

This is the solution you should write in an interview.

```java

class Solution {

    private static final long MOD = 1_000_000_007L;

    public int maxSum(int[] nums1, int[] nums2) {

        int i = 0;
        int j = 0;

        // Sum of elements in the current segment of nums1.
        long sum1 = 0;

        // Sum of elements in the current segment of nums2.
        long sum2 = 0;

        // Maximum score accumulated from completed segments.
        long result = 0;

        // Traverse both arrays simultaneously.
        while (i < nums1.length && j < nums2.length) {

            if (nums1[i] < nums2[j]) {

                // nums1[i] cannot appear later in nums2 because
                // nums2 is sorted and its current element is larger.
                //
                // Therefore, this element belongs exclusively
                // to the current nums1 segment.
                sum1 += nums1[i];

                i++;

            } else if (nums1[i] > nums2[j]) {

                // nums2[j] cannot appear later in nums1.
                //
                // Accumulate it in the current nums2 segment.
                sum2 += nums2[j];

                j++;

            } else {

                // COMMON ELEMENT FOUND!
                //
                // We have reached a checkpoint where switching
                // between the arrays is possible.
                //
                // We must choose the segment with the larger sum.
                // Add the common element exactly once.
                result = (result + Math.max(sum1, sum2)
                          + nums1[i]) % MOD;

                // Both current segments are now complete.
                // Start fresh segments after this common element.
                sum1 = 0;
                sum2 = 0;

                // Consume the common element from BOTH arrays.
                // This prevents counting it twice.
                i++;
                j++;
            }
        }

        // One array might have remaining elements.
        //
        // These elements form the final segment.
        // Accumulate everything remaining in nums1.
        while (i < nums1.length) {
            sum1 += nums1[i++];
        }

        // Accumulate everything remaining in nums2.
        while (j < nums2.length) {
            sum2 += nums2[j++];
        }

        // Choose the larger final segment.
        result = (result + Math.max(sum1, sum2)) % MOD;

        return (int) result;

        /*
         * TIME COMPLEXITY: O(n + m)
         *
         * n = nums1.length
         * m = nums2.length
         *
         * Pointer i moves only forward.
         * Pointer j moves only forward.
         *
         * Every element of nums1 is visited exactly once.
         * Every element of nums2 is visited exactly once.
         *
         * Therefore:
         *
         * O(n + m)
         *
         * SPACE COMPLEXITY: O(1)
         *
         * We only use:
         * i, j, sum1, sum2, result.
         *
         * No additional arrays, collections, recursion,
         * or sorting are required.
         *
         * WHY GREEDY IS OPTIMAL:
         *
         * Common elements divide both arrays into independent
         * segments.
         *
         * At every common element, we can switch arrays.
         *
         * Therefore, we can independently choose the segment
         * with the larger sum.
         *
         * A smaller segment can never improve the result because
         * switching is allowed again at the next common element.
         *
         * Thus, choosing max(sum1, sum2) at every checkpoint
         * produces the globally maximum score.
         */
    }
}

```

# **6. Why Does Greedy Always Work?**

This is a very important interview question.

A common concern is:

**What if choosing the larger segment now prevents us from choosing a better segment later?**

It doesn't.

Let's understand why.

Suppose we have two common elements:

```
        Common A                  Common B
           |                         |
nums1:     A ---- segment1 ---------- B
nums2:     A ---- segment2 ---------- B
```

At `A`, we can choose either array.

At `B`, we can switch again.

Therefore, whichever segment we choose between `A` and `B`, we will have access to both arrays again at `B`.

The decision for the current segment cannot affect the choices available in future segments.

Mathematically, suppose the segment sums are:

\\[ S_1^{(k)}, S_2^{(k)} \\]

for segment \\(k\\).

The maximum contribution from that segment is:

\\[ \max(S_1^{(k)}, S_2^{(k)}) \\]

If there are \\(c\\) common elements, the total answer is:

\\[ \boxed{ \sum\_{k=0}^{c} \max(S_1^{(k)},S_2^{(k)}) + \sum\_{r=1}^{c} common_r } \\]

This is possible because every common element acts as a switching point.

**Remember this principle:**

When decisions are independent across segments, and you can switch freely at segment boundaries, maximizing each segment independently maximizes the entire path.

# **7. Edge Cases to Watch Out For**

### **Edge Case 1: No common elements**

```
nums1 = [1, 2, 3]
nums2 = [4, 5, 6]
```

There are no switching points.

We must choose the array with the larger sum.

```
sum1 = 6
sum2 = 15

Answer = 15
```

Our final remaining-segment logic handles this.

### **Edge Case 2: Both arrays are identical**

```
nums1 = [1, 2, 3]
nums2 = [1, 2, 3]
```

Every element is common.

Each common element is counted exactly once.

```
Answer = 6
```

### **Edge Case 3: One array is a subset of another**

```
nums1 = [1, 3, 5, 7]
nums2 = [3, 5]
```

At each common element, the algorithm chooses the better segment.

The final remaining segment is also considered.

```
Answer = 16
```

Path:

```
1 -> 3 -> 5 -> 7
```

### **Edge Case 4: Common element at the beginning**

```
nums1 = [5, 10, 20]
nums2 = [5, 15, 20]
```

The initial segment sums are both zero.

We immediately process the common element `5`.

### **Edge Case 5: Common element at the end**

```
nums1 = [1, 3, 10]
nums2 = [2, 3, 10]
```

The final common element must be counted exactly once.

Our algorithm handles this naturally.

### **Edge Case 6: Large values and integer overflow**

Constraints:

```
nums1.length <= 10^5
nums2.length <= 10^5

nums1[i] <= 10^7
nums2[i] <= 10^7
```

Maximum possible sum:

\\[ 10^5 \times 10^7 = 10^{12} \\]

This exceeds the maximum value of Java's `int`.

Therefore, use:

```
long sum1;
long sum2;
long result;
```

Do not use `int` for accumulated sums.

# **8. Interviewer Follow-up Questions and Answers**

### **Q1. Why do we need two pointers?**

Because both arrays are sorted.

We can determine which element is smaller and advance only that pointer.

This lets us identify common elements in one linear traversal without using extra memory.

### **Q2. Why do we advance both pointers when elements are equal?**

Because the common element must be counted only once.

It also represents the end of the current segment in both arrays.

Advancing both pointers moves us to the next independent segment.

### **Q3. Why do we reset sum1 and sum2?**

Because a common element marks the boundary between two segments.

Once we choose the maximum contribution from the current segment, that segment is complete.

The next segment must start with fresh sums.

### **Q4. Why do we add the common element separately?**

Because it belongs to both arrays.

If we include it in both segment sums, we risk counting it twice.

Instead:

```
Math.max(sum1, sum2) + commonElement
```

This counts it exactly once.

### **Q5. Why can't we simply choose the array with the larger total sum?**

Because we can switch arrays multiple times.

The optimal path may use:

- The first segment from `nums1`.
- The second segment from `nums2`.
- The third segment from `nums1`.

Example:

```
nums1 = [2, 4, 5, 8, 10]
nums2 = [4, 6, 8, 9]
```

Choosing one entire array gives:

```
nums1 = 29
nums2 = 27
```

But switching gives:

```
2 + 4 + 6 + 8 + 10 = 30
```

### **Q6. Why do we use modulo only when adding to result?**

The segment sums need to be compared using their actual values.

If we apply modulo to `sum1` and `sum2`, their relative magnitudes can change.

For example:

```
sum1 = 1,000,000,008
sum2 = 1
```

After modulo:

```
sum1 = 1
sum2 = 1
```

The comparison becomes incorrect.

Therefore:

- Keep segment sums as actual `long` values.
- Apply modulo when updating the accumulated result.

### **Q7. Can we use binary search instead of two pointers?**

Yes, we could search for common elements using binary search.

However, that would take approximately:

\\[ O(n\log m) \\]

The two-pointer approach is better:

\\[ O(n+m) \\]

Because both arrays are sorted, two pointers are the natural optimal solution.

### **Q8. Can we solve this using dynamic programming?**

Yes, but it is unnecessary.

You could formulate a DP state representing the maximum score after reaching a common element.

However, because each segment is independent, the transition simplifies to:

\\[ dp[k] = dp[k-1] + \max(S_1^{(k)},S_2^{(k)}) + common_k \\]

This recurrence can be implemented using constant space.

The two-pointer greedy algorithm essentially performs this DP without explicitly maintaining a DP array.

### **Q9. What if the arrays contain duplicate elements?**

The current problem guarantees strictly increasing arrays.

If duplicates were allowed, the definition of switching and counting unique values would need clarification.

We would need to handle matching occurrences carefully rather than assuming each common value appears once in each array.

### **Q10. What if there are three sorted arrays?**

The problem becomes more complicated.

At a common switching point, we would need to compare the segment sums across all available arrays.

However, switching rules and the definition of shared checkpoints would need to be clearly specified.

# **9. Final Interview Cheat Sheet**

| Concept            | Remember                                         |
| ------------------ | ------------------------------------------------ |
| Pattern            | Two Pointers + Greedy                            |
| Why sorted arrays? | Identify smaller element and advance its pointer |
| Switching point    | Common element                                   |
| `sum1`             | Current segment sum of first array               |
| `sum2`             | Current segment sum of second array              |
| At common element  | Add `max(sum1, sum2) + common`                   |
| Reset              | Set both sums to zero                            |
| Final step         | Add maximum remaining segment                    |
| Time               | \\(O(n+m)\\)                                     |
| Space              | \\(O(1)\\)                                       |

## **The 5-line logic to memorize**

```java
if (nums1[i] < nums2[j])
    sum1 += nums1[i++];

else if (nums1[i] > nums2[j])
    sum2 += nums2[j++];

else {
    result += Math.max(sum1, sum2) + nums1[i];
    sum1 = sum2 = 0;
    i++;
    j++;
}
```

After the loop:

```java
result += Math.max(remainingSum1, remainingSum2);
```

Remember the underlying idea rather than memorizing the code:

**Accumulate → Meet at common element → Choose maximum segment → Reset → Repeat.**

That's the entire problem.
