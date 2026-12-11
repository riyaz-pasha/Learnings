# **LeetCode 494 — Target Sum (Java)**

This is a very important problem because it connects **Recursion → Backtracking → Dynamic Programming → 0/1 Knapsack → Subset Sum**.

I want you to understand two approaches:

1. **Recursive approach:** Understand the actual problem and build the intuition.
2. **DP transformation:** Understand how we convert the problem into a Subset Sum problem and why it works.

Don't start by memorizing a DP formula. Let's derive it.

# **1. Understand the problem first**

Given:

```
nums = [1, 1, 1, 1, 1]
target = 3
```

For every number, we have exactly two choices:

- Add it (`+`)
- Subtract it (`-`)

For example:

```
+1 +1 +1 +1 -1 = 3
+1 +1 +1 -1 +1 = 3
+1 +1 -1 +1 +1 = 3
+1 -1 +1 +1 +1 = 3
-1 +1 +1 +1 +1 = 3
```

There are 5 valid expressions.

**The important observation:**

Every number gives us two choices, and we need to count how many combinations of choices produce the target.

This immediately suggests recursion/backtracking.

# **2. Approach 1: Recursion (build the intuition)**

Think about what happens at every index.

For every number, we have two possibilities:

```
             nums[index]
              /       \
             +         -
            /           \
        Explore       Explore
         +nums        -nums
```

We need to explore both possibilities.

### **Define the recursive state**

We need two pieces of information:

- `index`: Which number are we currently processing?
- `sum`: What is our current calculated sum?

Our recursive function:

```
countWays(nums, index, sum, target)
```

### **Base case**

When we have processed all numbers:

```
if (index == nums.length) {
    return sum == target ? 1 : 0;
}
```

Why return 1 or 0?

Remember, we are counting valid expressions.

- If the expression produces the target, we found one valid way.
- Otherwise, this expression is invalid.

### **Recursive choices**

At every index, explore both possibilities.

```
int add = countWays(nums, index + 1, sum + nums[index], target);

int subtract = countWays(nums, index + 1, sum - nums[index], target);

return add + subtract;
```

Why add the results?

Because we want the total number of valid expressions from both branches.

### **Complete Java solution**

```java

class Solution {

    public int findTargetSumWays(int[] nums, int target) {
        return solve(nums, 0, 0, target);
    }

    private int solve(int[] nums, int index, int sum, int target) {

        // Processed all numbers
        if (index == nums.length) {
            return sum == target ? 1 : 0;
        }

        // Choice 1: Add current number
        int add = solve(
            nums, index + 1, sum + nums[index], target
        );

        // Choice 2: Subtract current number
        int subtract = solve(
            nums, index + 1, sum - nums[index], target
        );

        return add + subtract;
    }
}

```

### **Complexity**

For every element, we have two choices.

For `n` elements:

\\[ 2 \times 2 \times 2 \times \dots = 2^n \\]

- Time: \\(O(2^n)\\)
- Recursion stack: \\(O(n)\\)

With `n = 20`, this is manageable, but we can do better using DP.

# **3. Approach 2: Memoization (Top-Down DP)**

Let's understand why recursion has repeated work.

Consider:

```
nums = [1, 1, 1, 1]
```

Different paths can reach the same state.

For example:

```
+1 -1 = 0
-1 +1 = 0
```

Both reach:

```
index = 2
sum = 0
```

From this point onward, the remaining problem is exactly the same!

We don't need to calculate it twice.

We can store the answer for:

```
(index, sum)
```

This is the key idea of memoization.

### **The complication: Negative sums**

Our current sum can be negative.

For example:

```
-1 -1 -1 = -3
```

But Java arrays cannot have negative indices.

We need to convert the sum into a valid array index.

Since:

\\[ S = \sum nums[i] \\]

The possible sums range from:

\\[ -S \text{ to } +S \\]

We can use an offset of `S`.

So:

\\[ mappedIndex = sum + S \\]

For example, if `S = 5`:

| Actual sum | Array index |
| ---------- | ----------- |
| -5         | 0           |
| -4         | 1           |
| -3         | 2           |
| 0          | 5           |
| 3          | 8           |
| 5          | 10          |

### **Java solution**

```java

class Solution {

    int[][] dp;

    public int findTargetSumWays(int[] nums, int target) {

        int total = 0;

        for (int num : nums) {
            total += num;
        }

        dp = new int[nums.length][2 * total + 1];

        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }

        return solve(nums, 0, 0, target, total);
    }

    private int solve(
        int[] nums, int index, int sum,
        int target, int offset
    ) {

        if (index == nums.length) {
            return sum == target ? 1 : 0;
        }

        int mappedIndex = sum + offset;

        if (dp[index][mappedIndex] != -1) {
            return dp[index][mappedIndex];
        }

        int add = solve(
            nums, index + 1, sum + nums[index],
            target, offset
        );

        int subtract = solve(
            nums, index + 1, sum - nums[index],
            target, offset
        );

        return dp[index][mappedIndex] = add + subtract;
    }
}

```

Don't forget:

```
import java.util.Arrays;
```

### **Complexity**

Let `S` be the sum of all array elements.

- States: \\(O(n \times 2S)\\)
- Work per state: \\(O(1)\\)
- Time: \\(O(n \times S)\\)
- Space: \\(O(n \times S)\\)

Now let's look at an even more interesting transformation.

# **4. Approach 3: Convert Target Sum into Subset Sum**

This is the most important part of the problem.

Instead of thinking about adding and subtracting numbers, let's divide the array into two groups.

- Positive group: Numbers assigned `+`
- Negative group: Numbers assigned `-`

Let's define:

- `P` = Sum of positive numbers
- `N` = Sum of negative numbers (using their positive magnitudes)

For example:

```
nums = [1, 2, 3, 4]
```

One possible assignment:

```
+1 +2 -3 +4
```

Then:

```
P = 1 + 2 + 4 = 7
N = 3
```

Our target is:

\\[ P-N=target \\]

But every number belongs to exactly one of these groups.

Therefore:

\\[ P+N=S \\]

Where `S` is the total sum of the array.

We now have two equations:

\\[ P-N=target \\]

\\[ P+N=S \\]

Add both equations:

\\[ 2P=S+target \\]

Therefore:

\\[ \boxed{P=\frac{S+target}{2}} \\]

**This is the key transformation.**

Instead of finding plus/minus assignments, we need to find subsets whose sum equals:

\\[ \boxed{(S+target)/2} \\]

That is a classic **Subset Sum Count** problem!

## **5. Why does this transformation work?**

Let's verify with the example.

```
nums = [1, 1, 1, 1, 1]
target = 3
```

Total sum:

\\[ S=5 \\]

Required positive subset sum:

\\[ P=\frac{5+3}{2}=4 \\]

So our problem becomes:

**How many subsets of&#x20;**`[1,1,1,1,1]`**&#x20;have a sum of 4?**

The answer is 5.

```
[1, 1, 1, 1]  -> Choose any 4 of the 5 ones
```

There are exactly 5 such subsets.

Each selected element gets `+`, and each unselected element gets `-`.

For example:

```
Selected:   [1, 1, 1, 1]
Unselected: [1]

Expression: +1 +1 +1 +1 -1 = 3
```

This gives us exactly the same answer!

# **6. Important edge cases in the transformation**

Before implementing DP, we need to check two conditions.

### **Condition 1: Target cannot exceed total sum**

Suppose:

```
nums = [1, 2, 3]
target = 10
```

The maximum possible sum is 6.

The minimum possible sum is -6.

So if:

\\[ |target|>S \\]

The answer is immediately 0.

### **Condition 2: S + target must be even**

Remember:

\\[ P=\frac{S+target}{2} \\]

The sum of a subset must be an integer.

Therefore, if:

\\[ (S+target)\\%2 \neq 0 \\]

There is no valid solution.

Example:

```
nums = [1, 2, 3]
target = 1

S = 6

P = (6 + 1) / 2
  = 3.5
```

Impossible!

So our initial checks are:

```
if (Math.abs(target) > total) return 0;

if ((total + target) % 2 != 0) return 0;
```

# **7. Subset Sum Count using 1D DP**

Now we have:

```
nums = [1, 1, 1, 1, 1]
requiredSum = 4
```

We need to count subsets that produce the required sum.

Let's build the DP from scratch.

### **What should DP represent?**

Define:

```
dp[s]
```

as:

**The number of ways to select elements from the numbers processed so far to obtain sum&#x20;**`s`**.**

Initially:

```
dp[0] = 1;
```

Why?

There is exactly one way to make sum zero: choose nothing.

All other sums have zero ways.

For required sum 4:

```
dp = [1, 0, 0, 0, 0]
```

### **Process each number**

Suppose:

```
nums = [1]
```

We have two choices:

1. Don't select 1.
2. Select 1.

Before processing:

```
dp[0] = 1
```

After processing:

```
dp[0] = 1
dp[1] = 1
```

Now:

```
dp = [1, 1, 0, 0, 0]
```

The meaning:

- One way to make 0: Don't select 1.
- One way to make 1: Select 1.

### **Now process another 1**

Before:

```
dp = [1, 1, 0, 0, 0]
```

We can:

- Not select the new 1.
- Select the new 1.

For every sum `s`, the recurrence is:

\\[ dp[s]=dp[s]+dp[s-num] \\]

Why?

- `dp[s]`: Ways that already made sum `s` without selecting the current number.
- `dp[s-num]`: Ways that made `s-num`, to which we add the current number.

Let's calculate:

```
Current number = 1
```

| Sum | Calculation   | New ways |
| --- | ------------- | -------- |
| 2   | dp[2] + dp[1] | 1        |
| 1   | dp[1] + dp[0] | 2        |

After processing the second 1:

```
dp = [1, 2, 1, 0, 0]
```

Notice something interesting:

There are 2 ways to make sum 1 because we have two different elements, even though both have the same value.

This is important: **We count different element selections, not just different numerical combinations.**

# **8. Why do we iterate backwards?**

This is one of the most important details in 0/1 Knapsack.

Our recurrence is:

```
dp[s] += dp[s - num];
```

Suppose we process:

```
num = 2
```

And our DP is:

```
dp = [1, 0, 0, 0, 0]
```

We want to use this number only once.

If we iterate forward:

```
for (int s = num; s <= target; s++)
```

Then:

```
dp[2] = dp[2] + dp[0] = 1
dp[4] = dp[4] + dp[2] = 1
```

Oops!

We used the same number 2 twice:

```
2
2 + 2
```

But the problem says each array element can only be used once.

That's why we iterate backwards:

```
for (int s = target; s >= num; s--)
```

Now, when calculating `dp[s]`, the value `dp[s-num]` still represents the state before processing the current number.

This ensures that every element is used at most once.

**Remember this distinction:**

| Problem                             | Iteration direction |
| ----------------------------------- | ------------------- |
| 0/1 Knapsack (each element once)    | Backward            |
| Unbounded Knapsack (reuse elements) | Forward             |

# **9. Final Java Solution — 1D DP**

```java

class Solution {

    public int findTargetSumWays(int[] nums, int target) {

        int total = 0;

        for (int num : nums) {
            total += num;
        }

        // Target outside the possible range
        if (Math.abs(target) > total) {
            return 0;
        }

        // Required subset sum must be an integer
        if ((total + target) % 2 != 0) {
            return 0;
        }

        int requiredSum = (total + target) / 2;

        // dp[s] = Number of subsets having sum s
        int[] dp = new int[requiredSum + 1];

        // One way to make sum 0: select nothing
        dp[0] = 1;

        for (int num : nums) {

            // Backward traversal: use each element once
            for (int s = requiredSum; s >= num; s--) {

                dp[s] += dp[s - num];
            }
        }

        return dp[requiredSum];
    }
}

```

**Complexity:**

- Time: \\(O(n \times (S+target)/2)\\), bounded by \\(O(nS)\\).
- Space: \\(O((S+target)/2)\\), bounded by \\(O(S)\\).

# **10. One special case: What if nums contains zero?**

This is worth understanding because it is a common DP mistake.

Consider:

```
nums = [0, 0, 1]
target = 1
```

There are four valid expressions:

```
+0 +0 +1
+0 -0 +1
-0 +0 +1
-0 -0 +1
```

Why four?

Because every zero has two choices:

```
+0
-0
```

Both produce the same sum, but they represent different expressions.

Our DP handles this automatically.

When `num = 0`:

```java
for (int s = requiredSum; s >= 0; s--) {
    dp[s] += dp[s];
}
```

Every count doubles!

That is exactly what we want.

# **11. How to recognize this pattern in interviews**

This problem teaches you a very useful transformation.

When you see:

- Every element must be assigned either `+` or `-`.
- You need to reach a particular target.
- You need to count the number of assignments.

Think about dividing elements into two groups:

```
Positive group (P)
Negative group (N)
```

Then derive:

\\[ P-N=target \\]

\\[ P+N=S \\]

Which gives:

\\[ P=\frac{S+target}{2} \\]

Now recognize the underlying problem:

**Count subsets with a given sum → 0/1 Knapsack (Count Ways).**

# **12. Final mental model**

Keep these connections clear:

| Problem type         | DP meaning                     | Transition               |
| -------------------- | ------------------------------ | ------------------------ |
| Subset Sum (boolean) | Can we make sum `s`?           | `dp[s] \\|= dp[s-num]`   |
| Count Subsets        | How many ways to make `s`?     | `dp[s] += dp[s-num]`     |
| Target Sum           | How many sign assignments?     | Convert to Count Subsets |
| 0/1 Knapsack         | Each element used at most once | Iterate backwards        |

The most important thing to take away:

**Don't memorize the Target Sum formula. Derive it from the two groups.**

Once you understand why:

\\[ P-N=target \\]

and:

\\[ P+N=S \\]

the subset-sum transformation becomes natural.

**A good next exercise:** Try solving LeetCode 416 (Partition Equal Subset Sum) and LeetCode 494 (Target Sum) side by side. They use the same underlying subset-sum thinking, but ask different questions.

