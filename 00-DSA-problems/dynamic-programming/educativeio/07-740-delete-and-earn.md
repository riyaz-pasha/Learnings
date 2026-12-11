# **740. Delete and Earn**

**Difficulty:** Medium\
**Pattern:** Dynamic Programming → House Robber\
**Core concept:** Frequency Aggregation + Take or Skip DP

## **0. Simplify the problem statement**

You are given an array of integers.

You can pick any number `x`:

- Earn `x` points.
- All occurrences of `x` are deleted.
- All occurrences of `x - 1` and `x + 1` are also deleted.

You can repeat this operation until no useful elements remain.

Your goal is to maximize the total points.

**The important observation:**

If you pick a number `x`, you should pick all occurrences of `x` together because they all contribute points, and deleting one occurrence of `x` does not delete other occurrences of `x`.

Therefore:

- If `x` appears `freq[x]` times, selecting it gives `x * freq[x]` points.
- But selecting `x` prevents you from selecting `x - 1` and `x + 1`.

This transforms the original problem into a much simpler one.

### **Example**

```
nums = [2, 2, 3, 3, 3, 4]
```

Calculate the total points for each distinct number:

| Number | Frequency | Total points |
| ------ | --------- | ------------ |
| 2      | 2         | 4            |
| 3      | 3         | 9            |
| 4      | 1         | 4            |

Now we have:

```
Number:       2    3    4
Points:       4    9    4
```

We need to maximize our points without selecting adjacent numbers.

Possible choices:

- Select `2`: Earn 4, cannot select 3.
- Select `3`: Earn 9, cannot select 2 or 4.
- Select `2` and `4`: Earn 4 + 4 = 8.

Answer = **9**.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. Can the input contain duplicate numbers?
   - Yes, duplicates are allowed. We need to aggregate their contribution.
2. Can numbers be negative or zero?
   - Constraints say numbers are between 1 and 10,000. This allows us to use a frequency array.
3. Can we choose not to delete some elements?
   - Yes. We only need to maximize the points, so choosing fewer numbers is allowed.
4. Do we need to return the maximum score or the actual selected numbers?
   - The requirement is only to return the maximum score.

These clarifications help determine the data structure and DP formulation.

## **2. Core intuition: This is House Robber!**

This is the most important connection.

Recall the classic **House Robber** problem:

- Each house contains some money.
- Robbing a house prevents robbing its adjacent houses.
- Maximize the money collected.

Here:

- Each number represents a house.
- Its total points represent the money inside the house.
- Selecting number `x` prevents selecting `x - 1` and `x + 1`.

The mapping is:

| Delete and Earn       | House Robber              |
| --------------------- | ------------------------- |
| Number `x`            | House `x`                 |
| `x * frequency[x]`    | Money in house            |
| Cannot select `x - 1` | Cannot rob previous house |
| Cannot select `x + 1` | Cannot rob next house     |

Therefore, we can solve Delete and Earn using House Robber DP.

### **The DP decision**

For every number `i`, we have two choices:

**Choice 1: Take**

If we select `i`, we cannot select `i - 1`.

Therefore:

```
take = dp[i - 2] + points[i];
```

**Choice 2: Skip**

If we skip `i`, we retain the best answer from the previous number.

```
skip = dp[i - 1];
```

Our recurrence becomes:

\\[ dp[i] = \max(dp[i-1], dp[i-2] + points[i]) \\]

Where:

- `dp[i]` = maximum points we can earn considering numbers from `1` through `i`.
- `points[i]` = `i * frequency[i]`.

### **Visual representation**

For:

```
nums = [2, 2, 3, 3, 3, 4]
```

Our aggregated array:

```
Index:       0   1   2   3   4
Points:      0   0   4   9   4
```

DP calculation:

| i | points[i] | Take | Skip | dp[i] |
| - | --------- | ---- | ---- | ----- |
| 0 | 0         | -    | -    | 0     |
| 1 | 0         | 0    | 0    | 0     |
| 2 | 4         | 4    | 0    | 4     |
| 3 | 9         | 9    | 4    | 9     |
| 4 | 4         | 8    | 9    | 9     |

Final answer = `dp[4] = 9`.

## **3. Edge cases**

| Input           | Expected output | Reason                         |
| --------------- | --------------- | ------------------------------ |
| `[1]`           | 1               | Only one element               |
| `[2,2,2]`       | 6               | All duplicates can be selected |
| `[1,2,3]`       | 4               | Select 1 and 3                 |
| `[2,2,3,3,3,4]` | 9               | Select all occurrences of 3    |
| `[1,3,5,7]`     | 16              | No adjacent values             |
| `[10000]`       | 10000           | Maximum allowed value          |

# **4. All possible solutions**

## **Approach 1: Brute Force (Recursive)**

### **Intuition**

At every number, we have two choices:

1. Take the current number and move two positions backward.
2. Skip the current number and move one position backward.

Explore both possibilities and return the maximum.

```java

class Solution {

    public int deleteAndEarn(int[] nums) {

        // First aggregate the contribution of every number.
        // points[x] = x * frequency[x].
        int[] points = new int[10001];

        for (int num : nums) {
            points[num] += num;
        }

        return solve(points, 10000);
    }

    private int solve(int[] points, int index) {

        // Base case:
        // No numbers left to consider.
        if (index <= 0) {
            return 0;
        }

        // Choice 1: Take the current number.
        //
        // If we take index, we cannot take index - 1.
        // Therefore, we jump directly to index - 2.
        int take = points[index] + solve(points, index - 2);

        // Choice 2: Skip the current number.
        //
        // We can consider the immediately previous number.
        int skip = solve(points, index - 1);

        // Return the better choice.
        return Math.max(take, skip);
    }
}

```

**Complexity:**

- Time: O(M × 2^M) in the worst case, where M is the maximum number considered. More precisely, the recursion explores exponentially many paths, with O(2^M) calls.
- Space: O(M) for the recursion stack.

This solution has overlapping subproblems and repeats calculations.

For example, `solve(index - 2)` can be evaluated multiple times.

We can optimize this using memoization.

## **Approach 2: Top-Down DP (Memoization)**

### **Intuition**

The recursive solution is correct, but it recalculates the same states repeatedly.

We introduce a `dp` array.

```
dp[i] = maximum points considering numbers 1 through i
```

Whenever we calculate a state, we store the result.

If the same state is requested again, we return the stored result.

```java

import java.util.Arrays;

class Solution {

    public int deleteAndEarn(int[] nums) {

        int[] points = new int[10001];

        for (int num : nums) {
            points[num] += num;
        }

        // -1 means the state has not been calculated.
        int[] memo = new int[10001];
        Arrays.fill(memo, -1);

        return solve(points, 10000, memo);
    }

    private int solve(int[] points, int index, int[] memo) {

        // Base case.
        if (index <= 0) {
            return 0;
        }

        // Return the previously computed result.
        if (memo[index] != -1) {
            return memo[index];
        }

        // Choice 1: Take current number.
        // Taking index prevents taking index - 1.
        int take = points[index] + solve(points, index - 2, memo);

        // Choice 2: Skip current number.
        int skip = solve(points, index - 1, memo);

        // Store the optimal result for this state.
        return memo[index] = Math.max(take, skip);
    }
}

```

**Complexity:**

Let M be the maximum number in the input.

- Time: O(N + M).
  - O(N) to build the points array.
  - O(M) to calculate each DP state once.
- Space: O(M).
  - O(M) for the memoization array.
  - O(M) maximum recursion stack.

This is much better than brute force.

However, we can eliminate recursion entirely.

## **Approach 3: Bottom-Up DP (Tabulation)**

### **Intuition**

Instead of starting from the maximum number and recursively solving smaller problems, we solve the problem from smaller numbers to larger numbers.

We know:

```
dp[0] = 0
dp[1] = points[1]
```

Then:

\\[ dp[i] = \max(dp[i-1], dp[i-2] + points[i]) \\]

We calculate every state iteratively.

```java

class Solution {

    public int deleteAndEarn(int[] nums) {

        // Step 1: Aggregate points.
        int[] points = new int[10001];

        for (int num : nums) {
            points[num] += num;
        }

        // Step 2: Create the DP array.
        int[] dp = new int[10001];

        // Base cases:
        // dp[0] = 0.
        // dp[1] = points[1].
        dp[1] = points[1];

        // Step 3: Calculate the optimal answer.
        for (int i = 2; i <= 10000; i++) {

            // Choice 1: Skip current number.
            int skip = dp[i - 1];

            // Choice 2: Take current number.
            // We must skip the immediately previous number.
            int take = dp[i - 2] + points[i];

            // Store the better decision.
            dp[i] = Math.max(take, skip);
        }

        return dp[10000];
    }
}

```

**Complexity:**

- Time: O(N + M).
  - O(N) to aggregate frequencies.
  - O(M) to fill the DP array.
- Space: O(M) for the points array and O(M) for the DP array.

This is an optimal time complexity for the bounded input range, but we can optimize space.

## **Approach 4: Space Optimized DP (Optimal)**

### **Intuition**

Look at our recurrence again:

\\[ dp[i] = \max(dp[i-1], dp[i-2] + points[i]) \\]

Notice something important.

To calculate `dp[i]`, we only need:

- `dp[i - 1]`
- `dp[i - 2]`

We don't need the entire DP array.

Therefore, we can maintain only two variables:

```
prev1 = dp[i - 1]
prev2 = dp[i - 2]
```

At every iteration:

```
current = Math.max(prev1, prev2 + points[i]);
```

Then shift:

```
prev2 = prev1;
prev1 = current;
```

### **Dry run**

Input:

```
nums = [2, 2, 3, 3, 3, 4]
```

Aggregated points:

```
points[2] = 4
points[3] = 9
points[4] = 4
```

Starting state:

```
prev2 = 0
prev1 = 0
```

At `i = 2`:

```
take = 0 + 4 = 4
skip = 0

current = 4
```

Update:

```
prev2 = 0
prev1 = 4
```

At `i = 3`:

```
take = 0 + 9 = 9
skip = 4

current = 9
```

Update:

```
prev2 = 4
prev1 = 9
```

At `i = 4`:

```
take = 4 + 4 = 8
skip = 9

current = 9
```

Update:

```
prev2 = 9
prev1 = 9
```

Final answer:

```
9
```

### **Java 24 Solution**

```java

class Solution {

    public int deleteAndEarn(int[] nums) {

        // Step 1: Aggregate points for every distinct number.
        //
        // If a number x appears multiple times, selecting x earns
        // x points for every occurrence.
        //
        // Therefore:
        // points[x] = x * frequency[x].
        //
        // The maximum possible number is 10,000.
        int[] points = new int[10001];

        for (int num : nums) {
            points[num] += num;
        }

        // Step 2: Space-optimized House Robber DP.
        //
        // prev2 represents dp[i - 2].
        // prev1 represents dp[i - 1].
        //
        // Initially:
        // dp[0] = 0.
        // dp[1] = max(0, points[1]).
        //
        // Since all input numbers are positive, points[1] is
        // non-negative, so initializing both to zero works.
        int prev2 = 0;
        int prev1 = 0;

        // Step 3: Process every possible number.
        for (int i = 1; i <= 10000; i++) {

            // Choice 1: Skip number i.
            //
            // We retain the best result from the previous number.
            int skip = prev1;

            // Choice 2: Take number i.
            //
            // Taking i means we cannot take i - 1.
            // Therefore, add its points to dp[i - 2].
            int take = prev2 + points[i];

            // Select whichever choice gives maximum points.
            int current = Math.max(take, skip);

            // Shift the DP states for the next iteration.
            //
            // Old prev1 becomes the new prev2.
            // Current answer becomes the new prev1.
            prev2 = prev1;
            prev1 = current;
        }

        // prev1 contains dp[10000].
        return prev1;
    }
}

```

### **Complexity analysis**

Let:

- N = number of elements in `nums`.
- M = maximum possible value in `nums` (10,000).

**Time Complexity: O(N + M)**

1. Creating the frequency/points array: O(M).
2. Iterating through the input array: O(N).
3. Running the DP loop: O(M).

Total:

\\[ O(N+M) \\]

Since M is bounded by 10,000, this is effectively linear in the input size for these constraints.

**Space Complexity: O(M)**

- `points` array requires O(M).
- DP uses only two integer variables, requiring O(1).

Total:

\\[ O(M) \\]

The DP portion itself uses O(1) auxiliary space.

# **5. Comparison of all approaches**

| Approach              | Time Complexity | Auxiliary Space | Recommendation  |
| --------------------- | --------------- | --------------- | --------------- |
| Brute Force Recursion | O(2^M)          | O(M)            | Not recommended |
| Memoization           | O(N + M)        | O(M)            | Good            |
| Tabulation            | O(N + M)        | O(M)            | Better          |
| Space Optimized DP    | O(N + M)        | O(M)            | Best            |

**Interview recommendation:** Present the House Robber connection first, implement the bottom-up solution, and then optimize the DP space using two variables.

# **6. Interviewer follow-up questions**

### **Q1. Why can we aggregate duplicate numbers?**

Suppose:

```
nums = [3, 3, 3]
```

Selecting one occurrence of `3` earns 3 points but does not delete other occurrences of `3`.

We can select all three occurrences and earn 9 points.

Therefore, treating all occurrences as one group with value:

```
points[3] = 3 * 3;
```

is always optimal.

### **Q2. Why is this problem equivalent to House Robber?**

Because selecting a number `x` prevents selecting its immediate neighbors.

This is exactly the constraint in House Robber: selecting one house prevents selecting adjacent houses.

### **Q3. What if the numbers are not consecutive?**

For example:

```
nums = [2, 100, 1000]
```

There are no conflicts between these numbers.

Our frequency-based DP still works because missing numbers simply have zero points.

We could also optimize further by sorting distinct numbers and using a DP that checks whether consecutive values conflict.

### **Q4. What if numbers can be much larger than 10,000?**

A frequency array might become inefficient.

Instead, use a `TreeMap<Integer, Integer>` or sort the distinct numbers.

For sparse values, we should process only existing numbers rather than iterating through every integer up to the maximum value.

### **Q5. Can we solve it using a greedy algorithm?**

Not reliably.

Choosing the number with the highest immediate points can produce a suboptimal answer.

For example:

```
nums = [2, 2, 3, 3, 3, 4]
```

Choosing 3 gives 9, while choosing 2 and 4 gives 8.

The decision must consider the optimal combination of current and previous choices, which is why DP is appropriate.

### **Q6. Can we return the actual numbers selected, not just the maximum points?**

Yes.

Maintain a `take`/`skip` decision for each DP state, or reconstruct the selected numbers by walking backward through the DP array.

When reconstructing:

- If taking `i` produces a better result, select `i` and move to `i - 2`.
- Otherwise, move to `i - 1`.

### **Q7. What is the most important pattern to recognize?**

**Whenever selecting an element prevents selecting its adjacent values, think about House Robber DP.**

The transformation is:

```
Original array
      |
      v
Aggregate duplicate values
      |
      v
Convert each number into its total points
      |
      v
Selecting x prevents selecting x - 1 and x + 1
      |
      v
House Robber DP
      |
      v
Take or Skip
```

**Final takeaway:** Delete and Earn is not really an array deletion problem. It is a House Robber problem disguised as an array problem. The key interview skill is recognizing that aggregating duplicates transforms the problem into a familiar DP pattern.
