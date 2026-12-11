# **LeetCode 518 — Coin Change II (Dynamic Programming)**

This problem is extremely important because it teaches a fundamental DP concept:

**Counting combinations instead of finding minimum values or checking possibility.**

You have already encountered Coin Change (322). Although both problems look similar, their DP states and transitions represent different things.

Let's build the intuition from scratch so you understand why the solution works rather than memorize it.

## **1. First, understand what the problem is asking**

Given:

```
amount = 5
coins = [1, 2, 5]
```

We need to find how many different combinations can produce `5`.

Possible combinations:

```
1 + 1 + 1 + 1 + 1
2 + 1 + 1 + 1
2 + 2 + 1
5
```

Answer = `4`.

Notice something important:

```
2 + 1 + 1 + 1
1 + 2 + 1 + 1
1 + 1 + 2 + 1
1 + 1 + 1 + 2
```

These are NOT four different combinations.

They are all the same combination because the order of coins doesn't matter.

This is the most important distinction in this problem.

## **2. Why can't we simply use recursion?**

Let's think about how we would solve this manually.

For every coin, we have two choices:

1. Pick the coin.
2. Don't pick the coin.

For example:

```
coins = [1, 2, 5]
amount = 5
```

We can visualize the decision:

```
                  Amount = 5
                 /          \
              Pick 1       Skip 1
              /                \
          Amount 4           Amount 5
```

Continue making decisions until we either:

- Reach amount `0`: Found a valid combination.
- Go below `0`: Invalid combination.
- Run out of coins while amount is positive: Invalid combination.

This gives us a recursive solution.

But there is a problem.

### **The duplicate combinations problem**

Suppose we allow ourselves to pick any coin at every recursive step.

```
Pick 1 → Pick 2
Pick 2 → Pick 1
```

Both generate:

```
1 + 2
```

We have counted the same combination twice!

How do we prevent this?

**We need to control the order in which we consider coins.**

## **3. The key intuition: Process coins in a fixed order**

Instead of allowing arbitrary coin selection, process coins one by one.

For every coin, decide:

- How many times can I use this coin?
- What if I don't use this coin?

For example:

```
coins = [1, 2, 5]
```

First consider coin `1`.

Then consider coin `2`.

Finally consider coin `5`.

Once we move to the next coin, we never go back to a previous coin.

This means:

```
1 → 2 → 5
```

is allowed.

But:

```
2 → 1
```

is not allowed.

Why does this help?

Because every combination now has exactly one canonical representation.

For example:

```
1 + 2 + 2
```

Can only be generated in this order:

```
1 → 2 → 2
```

We cannot generate:

```
2 → 1 → 2
```

or:

```
2 → 2 → 1
```

Therefore, we avoid duplicate combinations!

**This is the fundamental idea behind Coin Change II.**

## **4. Define the DP state**

Let's use a one-dimensional DP array.

```
dp[amount]
```

Meaning:

**The number of different combinations that can make the given amount using the coins processed so far.**

For example:

```
dp[5] = 4;
```

means there are four combinations to make amount `5` using the coins processed so far.

Initially, we have:

```
dp[0] = 1;
```

Why?

There is exactly one way to make amount zero:

```
Choose nothing.
```

This is extremely important.

Think about it:

If we want to make amount `5` using coin `5`, we need to know how many ways we can make:

```
5 - 5 = 0
```

There is one way to make zero, so we can create one new combination:

```
5
```

If `dp[0]` were zero, we would never be able to build combinations from zero.

All other amounts initially have zero ways:

```
dp = [1, 0, 0, 0, 0, 0]
```

## **5. Understand the transition**

Suppose we are processing coin `2`.

We want to calculate the number of ways to make amount `4`.

There are two possibilities:

**Option 1: Don't use coin 2**

Keep the combinations we already knew before processing coin `2`.

**Option 2: Use coin 2**

If we use coin `2`, we need to make the remaining amount:

```
4 - 2 = 2
```

The number of ways to make `2` tells us how many new combinations we can construct by adding coin `2`.

Therefore:

\\[ dp[4] = dp[4] + dp[2] \\]

More generally:

\\[ \boxed{dp[a] = dp[a] + dp[a-coin]} \\]

Where:

- `dp[a]` = existing combinations without using the current coin.
- `dp[a - coin]` = combinations that can be extended by using the current coin.

We add them because these two groups are mutually exclusive.

## **6. Why must we iterate forward?**

This is probably the most important implementation detail.

Consider:

```
coins = [2]
amount = 4
```

Initially:

```
dp = [1, 0, 0, 0, 0]
```

We process coin `2`.

We iterate from `2` to `4`.

**At amount 2:**

```
dp[2] += dp[0]

dp[2] = 0 + 1 = 1
```

Now:

```
dp = [1, 0, 1, 0, 0]
```

**At amount 4:**

```
dp[4] += dp[2]

dp[4] = 0 + 1 = 1
```

Now:

```
dp = [1, 0, 1, 0, 1]
```

What happened?

We used the newly calculated `dp[2]` to construct amount `4`.

That represents:

```
2 + 2
```

This is exactly what we want because we have an unlimited number of each coin.

### **What if we iterate backward?**

Suppose we iterate from `4` down to `2`.

At amount `4`:

```
dp[4] += dp[2]

dp[4] = 0 + 0 = 0
```

Because `dp[2]` hasn't been calculated yet!

Then we calculate amount `2`.

Final result:

```
dp = [1, 0, 1, 0, 0]
```

We completely missed:

```
2 + 2
```

Therefore:

**Forward iteration allows us to reuse the current coin multiple times.**

This is the same principle used in Unbounded Knapsack.

## **7. Complete dry run**

Let's solve:

```
amount = 5
coins = [1, 2, 5]
```

Initially:

```
        0  1  2  3  4  5

dp =   [1, 0, 0, 0, 0, 0]
```

### **Step 1: Process coin = 1**

We iterate from `1` to `5`.

| Amount | Calculation    | dp |
| ------ | -------------- | -- |
| 1      | dp[1] += dp[0] | 1  |
| 2      | dp[2] += dp[1] | 1  |
| 3      | dp[3] += dp[2] | 1  |
| 4      | dp[4] += dp[3] | 1  |
| 5      | dp[5] += dp[4] | 1  |

Result:

```
dp = [1, 1, 1, 1, 1, 1]
```

Interpretation:

Using only coin `1`, there is exactly one way to make every amount.

```
0 = {}
1 = {1}
2 = {1,1}
3 = {1,1,1}
4 = {1,1,1,1}
5 = {1,1,1,1,1}
```

### **Step 2: Process coin = 2**

Now iterate from `2` to `5`.

| Amount | Calculation    | dp |
| ------ | -------------- | -- |
| 2      | dp[2] += dp[0] | 2  |
| 3      | dp[3] += dp[1] | 2  |
| 4      | dp[4] += dp[2] | 3  |
| 5      | dp[5] += dp[3] | 3  |

Result:

```
dp = [1, 1, 2, 2, 3, 3]
```

Let's understand these values.

For amount `4`:

Previously, we had:

```
1 + 1 + 1 + 1
```

Now we can also use coin `2`:

```
2 + 1 + 1
2 + 2
```

Total = 3 combinations.

For amount `5`:

```
1 + 1 + 1 + 1 + 1
2 + 1 + 1 + 1
2 + 2 + 1
```

Total = 3 combinations.

### **Step 3: Process coin = 5**

Now iterate from `5` to `5`.

| Amount | Calculation    | dp |
| ------ | -------------- | -- |
| 5      | dp[5] += dp[0] | 4  |

Result:

```
dp = [1, 1, 2, 2, 3, 4]
```

Our answer:

```
dp[5] = 4;
```

Draw 2 of 2Available125Group43

\\(\binom{5}{2}=\frac{5!}{2!(5-2)!}=10\\)

After all 2 draws finish, their numerical order shows one combination; changing draw order does not create a new one.

Options

Draws

Give feedback

## **8. Java implementation**

```

class Solution {
    public int change(int amount, int[] coins) {

        int[] dp = new int[amount + 1];

        // One way to make amount 0: choose nothing
        dp[0] = 1;

        // Process each coin
        for (int coin : coins) {

            // Forward iteration allows unlimited reuse
            for (int a = coin; a <= amount; a++) {

                dp[a] += dp[a - coin];
            }
        }

        return dp[amount];
    }
}

```

### **Complexity analysis**

Let:

- `n` = number of coins.
- `A` = target amount.

**Time Complexity:**

\\[ O(n \times A) \\]

We process every coin and iterate through the amounts for each coin.

**Space Complexity:**

\\[ O(A) \\]

We maintain one DP array of size `amount + 1`.

## **9. Why is this different from Coin Change (LeetCode 322)?**

This is a very important comparison.

Both problems have:

- Unlimited coin usage.
- A target amount.
- Dynamic programming.

But they ask different questions.

| Property         | Coin Change (322)                  | Coin Change II (518)   |
| ---------------- | ---------------------------------- | ---------------------- |
| Goal             | Minimum number of coins            | Number of combinations |
| DP meaning       | Minimum coins needed               | Number of ways         |
| Initial state    | `dp[0] = 0`                        | `dp[0] = 1`            |
| Transition       | `min(dp[a], 1 + dp[a-coin])`       | `dp[a] += dp[a-coin]`  |
| Coin loop        | Usually amount outer or coin outer | Coin outer             |
| Amount direction | Forward for unbounded              | Forward for unbounded  |

The biggest difference is what the DP value represents.

In 322:

```
How many coins do I need at minimum?
```

In 518:

```
How many different combinations exist?
```

### **Why does Coin Change II put coins in the outer loop?**

Because we want combinations, not permutations.

Compare:

```
// Combinations
for (int coin : coins) {
    for (int a = coin; a <= amount; a++) {
        dp[a] += dp[a - coin];
    }
}
```

With:

```
// Permutations (order matters)
for (int a = 1; a <= amount; a++) {
    for (int coin : coins) {
        if (a >= coin) {
            dp[a] += dp[a - coin];
        }
    }
}
```

The first version establishes a fixed order of coin types.

The second allows different orders of selecting coins, so it counts permutations.

For example, with:

```
coins = [1, 2]
amount = 3
```

Combinations:

```
1 + 1 + 1
1 + 2

Answer = 2
```

Permutations:

```
1 + 1 + 1
1 + 2
2 + 1

Answer = 3
```

This distinction is extremely useful in DP problems.

## **10. The mental framework to remember**

Whenever you encounter a DP problem involving selecting items, ask these questions:

| Question                      | What it tells you          |
| ----------------------------- | -------------------------- |
| Does order matter?            | Combination vs permutation |
| Can I reuse an item?          | Unbounded vs 0/1 selection |
| Am I counting ways?           | Sum the possibilities      |
| Am I finding minimum/maximum? | Use min/max transition     |
| Am I checking existence?      | Boolean OR transition      |

For Coin Change II:

```
1. Order doesn't matter.
2. Coins can be reused infinitely.
3. We need to count combinations.
```

Therefore:

```
Coin outer loop
Amount inner loop
Forward iteration
Addition transition
dp[0] = 1
```

**The one idea I want you to truly understand:**

The outer coin loop controls which coin types are allowed. The inner forward amount loop allows the current coin to be reused. Together, they ensure every combination is counted exactly once.

Once you understand those two loops, Coin Change II is no longer something you need to memorize.
