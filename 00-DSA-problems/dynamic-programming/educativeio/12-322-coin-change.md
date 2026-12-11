# **LeetCode 322 — Coin Change (Dynamic Programming)**

This is a classic **Unbounded Knapsack / Dynamic Programming** problem.

The most important thing is to understand *why* we use DP, how we define the state, and how we arrive at the recurrence. Once that clicks, you won't need to memorize the solution.

Let's build the intuition from scratch.

## **1. Understand the actual problem**

You are given:

- `coins = [1, 2, 5]`
- `amount = 11`

You need to make exactly 11 using the available coins.

There are multiple possibilities:

```
5 + 5 + 1       = 11  → 3 coins
5 + 2 + 2 + 2   = 11  → 4 coins
2 + 2 + 2 + 2 + 2 + 1 = 11 → 6 coins
1 + 1 + ... + 1 = 11  → 11 coins
```

We need the **minimum number of coins**.

Notice two important things:

1. We can use a denomination multiple times.
2. We are optimizing something (minimum number of coins).

This is a strong indication that Dynamic Programming might be useful.

## **2. Start with the decision-making process**

Imagine you are trying to make an amount of 11.

What is your first decision?

You can choose any available coin:

```
Choose 1 → Remaining amount = 10
Choose 2 → Remaining amount = 9
Choose 5 → Remaining amount = 6
```

After choosing one coin, you have exactly the same problem again:

> What is the minimum number of coins required to make the remaining amount?

This is the key observation.

We can express the problem recursively:

\\[ f(amount) = 1 + \min \begin{cases} f(amount-1)\\\ f(amount-2)\\\ f(amount-5) \end{cases} \\]

Only consider a choice if the remaining amount is non-negative.

In general:

\\[ f(a) = 1 + \min\_{c \in coins} f(a-c) \\]

Where:

- \\(a\\) is the remaining amount.
- \\(c\\) is the coin we choose.
- `1` represents the coin we just selected.

**Why does this work?**

Because after selecting a coin, the optimal solution must consist of:

- The coin we selected.
- The optimal solution for the remaining amount.

If the remaining solution were not optimal, we could replace it with a better one and improve our original solution.

That's optimal substructure.

## **3. Recursion: Build the solution first**

Let's implement the recursive idea in Java.

```java

class Solution {
    public int coinChange(int[] coins, int amount) {
        int result = solve(coins, amount);

        return result == Integer.MAX_VALUE ? -1 : result;
    }

    private int solve(int[] coins, int amount) {

        // We successfully made the amount.
        if (amount == 0) {
            return 0;
        }

        // We cannot make a negative amount.
        if (amount < 0) {
            return Integer.MAX_VALUE;
        }

        int minCoins = Integer.MAX_VALUE;

        for (int coin : coins) {

            int remaining = solve(coins, amount - coin);

            if (remaining != Integer.MAX_VALUE) {
                minCoins = Math.min(minCoins, 1 + remaining);
            }
        }

        return minCoins;
    }
}

```

This solution is logically correct, but computationally inefficient.

### **Why is recursion inefficient?**

Consider:

```
coins = [1, 2, 5]
amount = 11
```

We explore:

```
                         11
                    /    |    \
                   10    9     6
                 / | \  /|\   /|\
                ... ... ...  ...
```

Notice that the same remaining amounts occur repeatedly.

For example:

```
solve(6)
    ├── solve(5)
    ├── solve(4)
    └── solve(1)

solve(7)
    ├── solve(6)  ← Repeated!
    ├── solve(5)  ← Repeated!
    └── solve(2)
```

We are solving the same subproblems multiple times.

**DP insight: If a subproblem has already been solved, why solve it again?**

Let's store its answer.

## **4. Recursion + Memoization (Top-Down DP)**

We need to remember:

```
dp[a] = Minimum coins required to make amount a.
```

For example:

```
dp[0]  = 0
dp[1]  = 1
dp[2]  = 1
dp[3]  = 2
dp[4]  = 2
dp[5]  = 1
dp[11] = 3
```

Instead of recalculating `solve(5)` every time, we retrieve `dp[5]`.

### **Java implementation**

```java

class Solution {
    public int coinChange(int[] coins, int amount) {
        int[] dp = new int[amount + 1];

        Arrays.fill(dp, -1);

        int result = solve(coins, amount, dp);

        return result == Integer.MAX_VALUE ? -1 : result;
    }

    private int solve(int[] coins, int amount, int[] dp) {

        if (amount == 0) {
            return 0;
        }

        if (amount < 0) {
            return Integer.MAX_VALUE;
        }

        // Already calculated?
        if (dp[amount] != -1) {
            return dp[amount];
        }

        int minCoins = Integer.MAX_VALUE;

        for (int coin : coins) {

            int remaining = solve(coins, amount - coin, dp);

            if (remaining != Integer.MAX_VALUE) {
                minCoins = Math.min(minCoins, 1 + remaining);
            }
        }

        return dp[amount] = minCoins;
    }
}

```

### **Complexity**

Let:

- `A` = amount
- `N` = number of coin denominations

Each amount from `0` to `A` is computed at most once.

For every amount, we iterate over all `N` coins.

- **Time:** \\(O(A \times N)\\)
- **Space:** \\(O(A)\\) for memoization and recursion stack.

## **5. Bottom-Up DP (Tabulation)**

Now let's understand how to eliminate recursion entirely.

We already know:

\\[ dp[a] = \text{minimum coins required for amount } a \\]

And our recurrence:

\\[ dp[a] = 1 + \min\_{c \in coins} dp[a-c] \\]

Provided \\(a-c \geq 0\\) and the remaining amount is achievable.

### **Step 1: Identify the base case**

How many coins do we need to make amount zero?

Zero.

\\[ dp[0] = 0 \\]

### **Step 2: Initialize the DP array**

```
int[] dp = new int[amount + 1];
```

Initially, Java fills the array with zeroes.

But zero means we can make every amount using zero coins, which is incorrect.

What value should represent an impossible or not-yet-achievable amount?

We use:

```java
Arrays.fill(dp, amount + 1);
```

Why `amount + 1`?

Because the maximum number of coins required for any achievable amount is `amount`, assuming the smallest denomination is at least 1.

Therefore, `amount + 1` is guaranteed to be larger than any valid answer.

Then:

```
dp[0] = 0;
```

Our initial state:

```
Amount:  0   1   2   3   4   5   6   7   8   9   10  11
dp:      0   ∞   ∞   ∞   ∞   ∞   ∞   ∞   ∞   ∞   ∞   ∞
```

Here, `∞` represents `amount + 1`.

### **Step 3: Build answers using smaller answers**

Let's calculate the minimum coins for every amount.

For each amount, try every available coin.

```java
for (int a = 1; a <= amount; a++) {

    for (int coin : coins) {

        if (a >= coin) {

            dp[a] = Math.min(
                dp[a],
                1 + dp[a - coin]
            );
        }
    }
}
```

Why do we process amounts in increasing order?

Because when calculating `dp[a]`, we need previously calculated states like:

```
dp[a - 1]
dp[a - 2]
dp[a - 5]
```

These smaller amounts must already be available.

### **Step 4: Dry run**

Input:

```
coins = [1, 2, 5]
amount = 11
```

Initially:

```
dp[0] = 0
Everything else = ∞
```

Let's calculate:

| Amount | Using coin 1 | Using coin 2 | Using coin 5 | Minimum |
| ------ | ------------ | ------------ | ------------ | ------- |
| 1      | 1            | —            | —            | 1       |
| 2      | 2            | 1            | —            | 1       |
| 3      | 2            | 2            | —            | 2       |
| 4      | 3            | 2            | —            | 2       |
| 5      | 3            | 3            | 1            | 1       |
| 6      | 2            | 2            | 2            | 2       |
| 7      | 3            | 2            | 3            | 2       |
| 8      | 3            | 3            | 2            | 2       |
| 9      | 3            | 3            | 3            | 3       |
| 10     | 4            | 3            | 2            | 2       |
| 11     | 3            | 3            | 3            | 3       |

For example, when calculating `dp[11]`:

**Choose coin 1:**

```
1 + dp[10]
= 1 + 2
= 3
```

**Choose coin 2:**

```
1 + dp[9]
= 1 + 3
= 4
```

**Choose coin 5:**

```
1 + dp[6]
= 1 + 2
= 3
```

Take the minimum:

\\[ dp[11] = \min(3,4,3) = 3 \\]

Answer = `3`.

One optimal combination is:

```
5 + 5 + 1 = 11
```

## **6. Final Java Solution (Recommended)**

This is the standard bottom-up solution I recommend understanding and implementing.

```java

import java.util.Arrays;

class Solution {
    public int coinChange(int[] coins, int amount) {

        // dp[a] = minimum coins needed to make amount a
        int[] dp = new int[amount + 1];

        // Represents an impossible amount.
        Arrays.fill(dp, amount + 1);

        // Base case: zero coins needed for amount zero.
        dp[0] = 0;

        // Calculate answers for amounts 1 to amount.
        for (int a = 1; a <= amount; a++) {

            // Try choosing every available coin.
            for (int coin : coins) {

                if (a >= coin) {

                    dp[a] = Math.min(
                        dp[a],
                        1 + dp[a - coin]
                    );
                }
            }
        }

        return dp[amount] > amount ? -1 : dp[amount];
    }
}

```

**Complexity:**

| Metric | Complexity          | Reason              |
| ------ | ------------------- | ------------------- |
| Time   | \\(O(A \times N)\\) | A amounts × N coins |
| Space  | \\(O(A)\\)          | DP array            |

Where `A = amount` and `N = coins.length`.

## **7. Why is this an Unbounded Knapsack problem?**

This is an important connection.

Knapsack problems generally have:

- Items with some value or weight.
- A capacity or target.
- A decision about which items to select.

Here:

| Knapsack concept | Coin Change              |
| ---------------- | ------------------------ |
| Items            | Coins                    |
| Item weight      | Coin denomination        |
| Capacity         | Amount                   |
| Item selection   | Choose a coin            |
| Optimization     | Minimize number of coins |
| Item reuse       | Unlimited                |

Why *unbounded*?

Because you can use the same coin unlimited times.

For example:

```
coins = [1, 2, 5]

11 = 5 + 5 + 1
```

We used the 5-denomination coin twice.

That's why this belongs to the Unbounded Knapsack family.

## **8. Important: Why does loop order matter?**

You might encounter two different implementations.

**Approach A: Amount first, coins second**

```java
for (int a = 1; a <= amount; a++) {
    for (int coin : coins) {
        if (a >= coin) {
            dp[a] = Math.min(dp[a], 1 + dp[a - coin]);
        }
    }
}
```

**Approach B: Coins first, amount second**

```java
for (int coin : coins) {
    for (int a = coin; a <= amount; a++) {
        dp[a] = Math.min(dp[a], 1 + dp[a - coin]);
    }
}
```

Both work for this minimum-coin problem.

Why?

- In Approach A, each amount considers every possible last coin.
- In Approach B, each coin progressively updates the best answers, allowing unlimited reuse because we iterate amounts forwards.

This is different from 0/1 Knapsack, where each item can only be used once. In a one-dimensional 0/1 Knapsack DP, we generally iterate capacities backwards to prevent reusing the current item.

Understanding this distinction is very useful for recognizing DP patterns.

## **9. How to recognize this pattern in interviews**

When you see a problem, ask yourself:

1. Can I make a decision at each step?
2. Does each decision reduce the remaining problem?
3. Can I express the answer using answers to smaller subproblems?
4. Are the same subproblems being solved repeatedly?
5. Can an item or choice be reused?

For Coin Change:

| Question                           | Answer                     |
| ---------------------------------- | -------------------------- |
| Is there a choice?                 | Which coin to pick         |
| Does the state shrink?             | Remaining amount decreases |
| Is there optimal substructure?     | Yes                        |
| Are there overlapping subproblems? | Yes                        |
| Can choices repeat?                | Yes                        |
| DP pattern                         | Unbounded Knapsack         |

## **10. Test your understanding**

Before moving on, try answering these questions without looking at the solution.

**Q1.** Why do we initialize `dp` with `amount + 1` instead of `Integer.MAX_VALUE`?

**Q2.** Why is `dp[0] = 0`?

**Q3.** Why do we use:

```
1 + dp[a - coin]
```

instead of:

```
dp[a - coin]
```

**Q4.** Why can we reuse the same coin in this implementation?

**Q5.** Suppose:

```
coins = [2, 5]
amount = 3
```

Walk through the DP array. Why does the final answer become `-1`?

**The most important takeaway:** Don't think of Coin Change as trying different combinations of coins. Think of it as finding the cheapest way to reach an amount using already-solved smaller amounts.

That shift in thinking is the foundation of Dynamic Programming.
