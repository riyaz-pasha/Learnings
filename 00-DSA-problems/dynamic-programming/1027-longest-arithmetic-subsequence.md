# **1027. Longest Arithmetic Subsequence**

**Difficulty:** Medium\
**Pattern:** Dynamic Programming (1D / 2D DP + HashMap)\
**Optimal Approach:** Dynamic Programming with HashMap\
**Time Complexity:** \\(O(N^2)\\)\
**Space Complexity:** \\(O(N \times D)\\), where \\(D\\) is the number of distinct differences.

## **0. Simplifying the Problem Statement**

We are given an integer array `nums`.

We need to find the **longest subsequence whose consecutive elements have the same difference**.

A sequence is arithmetic if:

- The difference between the second and first elements is `d`.
- The difference between the third and second elements is also `d`.
- This continues for every consecutive pair.

For example:

```
nums = [9, 4, 7, 2, 10]
```

Possible arithmetic subsequences:

```
[4, 7, 10]  → differences: +3, +3
[9, 7]      → difference: -2
[9, 7, 5]   → not possible in this array
```

The longest arithmetic subsequence is:

```
[4, 7, 10]

Answer = 3
```

**Important:** A subsequence does not need to be contiguous. We can skip elements, but we must preserve their original relative order.

## **1. Clarifying Questions to Ask the Interviewer**

| Question                                                        | Why clarify?                                                         |
| --------------------------------------------------------------- | -------------------------------------------------------------------- |
| Can the array contain duplicates?                               | Yes, duplicates can create arithmetic sequences with difference `0`. |
| Can elements be negative?                                       | This determines the possible difference range.                       |
| Is the input guaranteed to contain at least two elements?       | Helps establish the minimum valid answer.                            |
| Do we need to return the actual subsequence or only its length? | Determines whether we need to maintain reconstruction information.   |
| Can we assume the input fits within Java's `int` range?         | Helps choose between `int` and `long` for differences.               |

For this problem, the constraints establish:

- \\(2 \leq N \leq 1500\\)
- \\(0 \leq nums[i] \leq 500\\)
- We only need to return the length.

Therefore, `int` is sufficient for the difference.

## **2. Core Idea and Intuition**

The most important observation is:

**An arithmetic subsequence is completely determined by its last element and its common difference.**

Suppose we have:

```
nums = [3, 6, 9, 12]
```

Consider the subsequence:

```
[3, 6, 9]
```

Its common difference is `3`.

Now, when we encounter `12`, we can extend this subsequence:

```
[3, 6, 9] + [12]

= [3, 6, 9, 12]
```

The common difference remains `3`.

This suggests that instead of remembering entire subsequences, we only need to remember:

1. The ending index.
2. The common difference.
3. The maximum length achievable with that combination.

### **The DP state**

Define:

```
dp[i][diff]
```

Meaning:

**The length of the longest arithmetic subsequence ending at index&#x20;**`i`**&#x20;with common difference&#x20;**`diff`**.**

For every pair of indices `j` and `i`, where `j < i`:

```
diff = nums[i] - nums[j];
```

We have two possibilities.

**Case 1: An existing subsequence can be extended.**

If we already have an arithmetic subsequence ending at `j` with the same difference:

```
dp[j][diff] = 3
```

Then:

```
dp[i][diff] = 4
```

**Case 2: No existing subsequence exists.**

We can always create a new arithmetic subsequence using two elements:

```
[nums[j], nums[i]]
```

Therefore:

```
dp[i][diff] = 2
```

### **Visual example**

For:

```
nums = [3, 6, 9, 12]
```

The progression for difference `3` looks like this:

\\(a_n = a_1 + (n - 1)d\\)

\\(a\_{4}=3+(4-1)\cdot3=12\\)

\\(a_1\\)

\\(d\\)

\\(n\\)

0123456789101112131415Term 13

Give feedback

```
Index:       0   1   2   3
Value:       3   6   9  12

dp[1][3] = 2       [3, 6]
dp[2][3] = 3       [3, 6, 9]
dp[3][3] = 4       [3, 6, 9, 12]

Answer = 4
```

## **3. DP Transition**

For every pair `(j, i)`:

\\[ diff = nums[i] - nums[j] \\]

The transition is:

\\[ dp[i][diff] = dp[j][diff] + 1 \\]

If no previous state exists:

\\[ dp[i][diff] = 2 \\]

Combining both:

\\[ \boxed{ dp[i][diff] = dp[j][diff] + 1 } \\]

Here, an uninitialized state is treated as having length `1`, so adding the current element produces length `2`.

The answer is:

\\[ \boxed{\max(dp[i][diff])} \\]

## **4. All Possible Solutions**

### **Approach 1: Brute Force — Generate All Subsequences**

**Idea:**

Generate every possible subsequence and check whether it is arithmetic.

For each subsequence:

1. Check whether it contains at least two elements.
2. Calculate the difference between the first two elements.
3. Verify that every subsequent difference is identical.
4. Update the maximum length.

```java
import java.util.*;

class Solution {

    public int longestArithSeqLength(int[] nums) {

        int n = nums.length;
        int[] answer = {2};

        // WHY:
        // Every possible subsequence can be represented by a bitmask.
        // A set bit means that the corresponding array element is selected.
        //
        // There are 2^N possible subsequences.
        //
        // We examine every subsequence and verify whether it is arithmetic.

        generateSubsequences(nums, 0, new ArrayList<>(), answer);

        return answer[0];
    }

    private void generateSubsequences(
            int[] nums,
            int index,
            List<Integer> current,
            int[] answer) {

        // WHY:
        // Once all elements have been considered, validate the subsequence.
        if (index == nums.length) {

            if (current.size() < 2) {
                return;
            }

            int diff = current.get(1) - current.get(0);

            for (int i = 2; i < current.size(); i++) {

                if (current.get(i) - current.get(i - 1) != diff) {
                    return;
                }
            }

            answer[0] = Math.max(answer[0], current.size());
            return;
        }

        // Choice 1: Include the current element.
        current.add(nums[index]);

        generateSubsequences(nums, index + 1, current, answer);

        // Backtracking: Undo the include choice.
        current.removeLast();

        // Choice 2: Exclude the current element.
        generateSubsequences(nums, index + 1, current, answer);
    }
}

/*
 * TIME COMPLEXITY:
 *
 * O(2^N * N)
 *
 * There are 2^N possible subsequences.
 * Checking each subsequence takes O(N) time in the worst case.
 *
 * SPACE COMPLEXITY:
 *
 * O(N)
 *
 * Recursion depth is N and the current subsequence can contain N elements.
 *
 * VERDICT:
 * Not suitable for N <= 1500.
 */
```

### **Approach 2: Dynamic Programming — 2D Array**

This approach uses a 2D DP array instead of a HashMap.

The constraints provide:

```
0 <= nums[i] <= 500
```

Therefore:

```
-500 <= nums[i] - nums[j] <= 500
```

We can use an offset of `500` to convert negative differences into valid array indices.

For example:

| Difference | Array index |
| ---------- | ----------- |
| -500       | 0           |
| -3         | 497         |
| 0          | 500         |
| 3          | 503         |
| 500        | 1000        |

Define:

```
dp[i][diff + 500]
```

as the longest arithmetic subsequence ending at index `i` with difference `diff`.

```java
class Solution {

    public int longestArithSeqLength(int[] nums) {

        int n = nums.length;

        // WHY:
        // Values are between 0 and 500.
        // Therefore, differences range from -500 to +500.
        //
        // Adding 500 shifts every difference into [0, 1000].
        int OFFSET = 500;

        int[][] dp = new int[n][1001];

        // Every pair of elements can form an arithmetic subsequence
        // of length 2.
        int answer = 2;

        for (int i = 0; i < n; i++) {

            for (int j = 0; j < i; j++) {

                int diff = nums[i] - nums[j];

                int diffIndex = diff + OFFSET;

                // WHY:
                // If a subsequence already ends at j with the same
                // difference, extend it by including nums[i].
                //
                // Otherwise, start a new subsequence using nums[j]
                // and nums[i], whose length is 2.
                dp[i][diffIndex] = dp[j][diffIndex] + 1;

                answer = Math.max(answer, dp[i][diffIndex]);
            }
        }

        return answer;
    }
}

/*
 * TIME COMPLEXITY:
 *
 * O(N^2)
 *
 * Outer loop runs N times.
 * Inner loop runs at most N times.
 * Every transition takes O(1).
 *
 * Total = O(N^2).
 *
 * SPACE COMPLEXITY:
 *
 * O(N * 1001)
 *
 * We allocate an N x 1001 integer matrix.
 *
 * Since 1001 is a constant determined by the constraints:
 * Space complexity = O(N).
 *
 * ADVANTAGE:
 * Fast lookup and simple implementation.
 *
 * DISADVANTAGE:
 * Uses a fixed difference range and wastes memory when many
 * difference values are never encountered.
 */
```

### **Approach 3: Optimal Dynamic Programming — HashMap**

This is the most flexible solution.

Instead of allocating a fixed-size difference array, we maintain a HashMap for every index.

```
dp[i] = HashMap<difference, longestLength>
```

For every pair `(j, i)`:

```
int diff = nums[i] - nums[j];
```

We check:

```
dp[j].getOrDefault(diff, 1) + 1
```

Why default to `1`?

Because if no subsequence exists ending at `j` with that difference, we consider `nums[j]` as a single starting element.

Adding `nums[i]` creates a subsequence of length `2`.

### **Java 24 Solution**

```java
import java.util.*;

class Solution {

    public int longestArithSeqLength(int[] nums) {

        int n = nums.length;

        // WHY:
        // Each index owns a HashMap.
        //
        // dp[i].get(diff) represents:
        // The longest arithmetic subsequence ending at index i
        // with common difference diff.
        //
        // Example:
        // dp[3].get(3) = 4
        //
        // Means there exists an arithmetic subsequence of length 4
        // ending at nums[3], having common difference 3.
        List<Map<Integer, Integer>> dp = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            dp.add(new HashMap<>());
        }

        // Minimum possible answer is 2 because N >= 2.
        int answer = 2;

        // WHY:
        // i represents the ending index of the subsequence.
        for (int i = 0; i < n; i++) {

            // WHY:
            // j must be smaller than i because a subsequence
            // must preserve the original array order.
            for (int j = 0; j < i; j++) {

                // The common difference of the pair nums[j], nums[i].
                int diff = nums[i] - nums[j];

                // WHY:
                // Look for an existing arithmetic subsequence
                // ending at j with the same common difference.
                //
                // If found, extend its length.
                // Otherwise, start a new subsequence of length 2.
                int previousLength = dp.get(j).getOrDefault(diff, 1);

                int currentLength = previousLength + 1;

                // WHY:
                // Store the best subsequence ending at i
                // with this particular difference.
                //
                // There can be multiple previous indices j that
                // produce the same difference. We must retain
                // the maximum length.
                dp.get(i).merge(
                    diff,
                    currentLength,
                    Math::max
                );

                // Maintain the global maximum.
                answer = Math.max(answer, currentLength);
            }
        }

        return answer;
    }
}

/*
 * TIME COMPLEXITY:
 *
 * O(N^2) expected.
 *
 * Outer loop:
 *    N iterations.
 *
 * Inner loop:
 *    At most N - 1 iterations.
 *
 * Each iteration performs:
 *    1. Difference calculation: O(1).
 *    2. HashMap lookup: O(1) expected.
 *    3. HashMap insertion/update: O(1) expected.
 *
 * Therefore:
 *    O(N^2) expected time.
 *
 * SPACE COMPLEXITY:
 *
 * O(N * D)
 *
 * D = number of distinct differences stored per index.
 *
 * Each index can have at most N - 1 different differences.
 *
 * Therefore, worst-case space complexity is:
 *    O(N^2).
 *
 * ADVANTAGES:
 *    1. No hardcoded difference range.
 *    2. Handles negative and positive differences naturally.
 *    3. Stores only differences that actually occur.
 *    4. Optimal O(N^2) expected time for this DP formulation.
 */
```

## **5. Dry Run of the Optimal Approach**

Consider:

```
nums = [9, 4, 7, 2, 10]
```

Initially, every DP map is empty.

We process every pair `(j, i)`.

| i | j | nums[j] | nums[i] | Difference | DP length |
| - | - | ------- | ------- | ---------- | --------- |
| 1 | 0 | 9       | 4       | -5         | 2         |
| 2 | 0 | 9       | 7       | -2         | 2         |
| 2 | 1 | 4       | 7       | 3          | 2         |
| 3 | 0 | 9       | 2       | -7         | 2         |
| 3 | 1 | 4       | 2       | -2         | 2         |
| 3 | 2 | 7       | 2       | -5         | 2         |
| 4 | 0 | 9       | 10      | 1          | 2         |
| 4 | 1 | 4       | 10      | 6          | 2         |
| 4 | 2 | 7       | 10      | 3          | 3         |
| 4 | 3 | 2       | 10      | 8          | 2         |

Pay special attention to this transition:

```
nums = [9, 4, 7, 2, 10]

j = 2
i = 4

nums[j] = 7
nums[i] = 10

diff = 10 - 7 = 3
```

Previously:

```
dp[2][3] = 2

Subsequence = [4, 7]
```

Now:

```
dp[4][3] = dp[2][3] + 1
          = 2 + 1
          = 3
```

We have extended:

```
[4, 7] + [10]

= [4, 7, 10]
```

Therefore:

```
Answer = 3
```

## **6. Edge Cases to Watch Out For**

| Input                      | Expected | Explanation                |
| -------------------------- | -------- | -------------------------- |
| `[1, 2]`                   | 2        | Minimum valid input        |
| `[5, 5, 5, 5]`             | 4        | Difference is zero         |
| `[1, 3, 5, 7, 9]`          | 5        | Entire array is arithmetic |
| `[9, 7, 5, 3, 1]`          | 5        | Negative difference        |
| `[1, 5, 2, 8, 3]`          | 3        | Non-contiguous subsequence |
| `[20, 1, 15, 3, 10, 5, 8]` | 4        | Negative common difference |

**Important interview pitfalls:**

1. Do not assume the common difference is positive.
2. Do not forget difference `0`.
3. Do not sort the array. Sorting changes the original subsequence order.
4. Do not use `dp[i][diff] = dp[j][diff] + 1` without initializing the missing state correctly.
5. Do not confuse subsequences with subarrays.

## **7. Interviewer Follow-Up Questions**

**Q1. Why do we need both the ending index and common difference in the DP state?**

Because knowing only the ending index is insufficient.

For example:

```
[1, 3, 5, 7]
```

At the same ending index, we might have different arithmetic subsequences with different common differences.

The future extension depends on matching the common difference.

Therefore, both pieces of information are necessary.

**Q2. Why can't we use a normal 1D DP array?**

A 1D DP array would store only the longest sequence ending at index `i`.

However, two sequences ending at the same index may have different common differences.

We need to distinguish them to determine which sequences can be extended.

Hence, we use a second dimension representing the difference.

**Q3. Why is the DP transition based on previous index&#x20;**`j`**?**

An arithmetic subsequence ending at `i` must have a previous element at some index `j < i`.

We calculate the difference between these two elements and extend an existing sequence ending at `j` with that same difference.

**Q4. Can we solve this using binary search?**

Not directly with the standard approach.

Unlike problems where elements are sorted and a target value can be searched efficiently, this problem must preserve original subsequence ordering and account for many possible common differences.

The DP approach naturally handles these dependencies.

**Q5. Can we return the actual longest arithmetic subsequence instead of its length?**

Yes.

Maintain an additional predecessor array or predecessor map that stores which previous index generated the best DP state.

Also maintain:

- Best ending index.
- Best common difference.
- Best sequence length.

Then backtrack through the predecessor information to reconstruct the subsequence.

**Q6. What happens if the input contains negative numbers?**

Nothing changes in the HashMap solution.

Differences can be positive, negative, or zero.

The HashMap supports all integer difference values.

**Q7. What is the difference between the 2D array and HashMap approaches?**

| Property             | 2D Array            | HashMap                      |
| -------------------- | ------------------- | ---------------------------- |
| Time                 | \\(O(N^2)\\)        | \\(O(N^2)\\) expected        |
| Space                | \\(O(N \times R)\\) | \\(O(N \times D)\\)          |
| Difference range     | Fixed               | Flexible                     |
| Negative differences | Requires offset     | Natural                      |
| Memory allocation    | Fixed               | Only encountered differences |
| Lookup               | Direct indexing     | Hash lookup                  |

Here, `R` is the fixed difference range and `D` is the number of distinct differences per index.

## **8. Final Interview Recommendation**

For this problem, I would present the solutions in this order:

1. **Brute Force:** Generate all subsequences — establishes the problem space but is exponential.
2. **2D DP Array:** Uses the bounded input values to map differences into an array.
3. **DP + HashMap:** The most flexible optimal solution.

My recommended interview implementation is **DP + HashMap**.

The key takeaway to remember:

> Whenever a subsequence depends on the relationship between its previous element and current element, consider making that relationship part of the DP state.

For this problem, that relationship is the common difference.

**Remember the pattern:**

```
dp[i].get(diff)
```

\= Longest arithmetic subsequence ending at index `i` with difference `diff`.

```
dp[i].put(diff, dp[j].getOrDefault(diff, 1) + 1);
```

\= Extend the previous arithmetic subsequence, or start a new one of length two.
