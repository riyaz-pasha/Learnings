# **312. Burst Balloons — Hard**

**Pattern: Dynamic Programming | Interval DP | Partition DP**

The key to solving this problem is to change how we think about bursting balloons.

Instead of asking:

> Which balloon should I burst first?

Ask:

> Which balloon should I burst LAST in a given interval?

That single change makes the problem solvable using interval dynamic programming.

# **0. Simplify the problem statement**

You are given an array of balloons. Each balloon has a number.

When you burst a balloon, you earn:

\\[ coins = left \times current \times right \\]

Where:

- `left` = value of the nearest remaining balloon on the left.
- `current` = value of the balloon being burst.
- `right` = value of the nearest remaining balloon on the right.
- If there is no balloon on either side, use `1`.

**Important:** Once you burst a balloon, it disappears. Therefore, the neighbors of the remaining balloons can change.

Our goal is to choose the bursting order that maximizes the total coins.

### **Example**

```
nums = [3, 1, 5, 8]
```

One optimal sequence:

```
Burst 1: 3 * 1 * 5 = 15

Remaining: [3, 5, 8]

Burst 5: 3 * 5 * 8 = 120

Remaining: [3, 8]

Burst 3: 1 * 3 * 8 = 24

Remaining: [8]

Burst 8: 1 * 8 * 1 = 8
```

Total:

```
15 + 120 + 24 + 8 = 167
```

Answer: `167`

# **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

**Q1. Can the balloon values be zero?**

Why?

- Yes, the constraints allow zero.
- We must not assume every balloon contributes positive coins.
- Our DP should handle zero naturally.

**Q2. Can we burst balloons in any order?**

Why?

- Yes. There is no restriction on the bursting order.
- This allows us to explore different partitions of an interval.

**Q3. What should happen when a balloon is at either boundary?**

Why?

- The problem explicitly says to treat missing neighbors as balloons with value `1`.
- We can simplify the implementation by adding `1` at both ends of the array.

**Q4. What is the maximum array size?**

Why?

- `n <= 300`.
- This makes an \\(O(n^3)\\) interval DP solution practical.
- An exponential solution is obviously too expensive.

# **2. Core intuition — Think about the LAST balloon**

This is the most important part of the problem.

## **Why thinking about the first balloon is difficult**

Consider:

```
[3, 1, 5, 8]
```

Suppose we decide to burst `1` first.

We earn:

```
3 * 1 * 5 = 15
```

Now the array becomes:

```
[3, 5, 8]
```

Notice something important:

The coins earned by bursting `5` depend on whether `1` was already burst.

Therefore, if we try to calculate the value of bursting each balloon independently, it becomes difficult because the neighbors keep changing.

## **The trick: Think about the LAST balloon**

Let's add virtual balloons with value `1` at both ends.

Original:

```
[3, 1, 5, 8]
```

Transformed:

```
[1, 3, 1, 5, 8, 1]
```

Now consider an interval:

```
[3, 1, 5, 8]
```

Suppose we decide that balloon `5` will be burst LAST.

What does the array look like immediately before bursting `5`?

```
[1, 5, 1]
```

Why?

Because every other balloon inside the interval has already been burst.

Therefore, when we burst `5`, its neighbors are guaranteed to be:

```
left  = 1
right = 1
```

Coins earned:

```
1 * 5 * 1 = 5
```

More generally, if we consider an interval `(left, right)` and choose `k` as the last balloon to burst:

```
       left        k        right
         |         |           |
         v         v           v
        [L]       [K]         [R]
```

The coins earned by bursting `k` last are:

\\[ nums[left] \times nums[k] \times nums[right] \\]

The beautiful part:

- Everything to the left of `k` can be solved independently.
- Everything to the right of `k` can be solved independently.
- Both sides are completely burst before `k` is burst.
- Therefore, `k`'s neighbors remain `left` and `right`.

This gives us the recurrence.

## **Visualize the partition**

Suppose we have:

```
[1, 3, 1, 5, 8, 1]
```

Consider the interval between indices `0` and `5`.

Choose index `3` (value `5`) as the last balloon.

```
       Left interval      Last       Right interval

       [3, 1]               5             [8]

  1 ----------- 5 ------------------------- 1
  ^             ^                           ^
  left          k                         right
```

The optimal answer becomes:

```
Best(left side)
+
Best(right side)
+
Coins from bursting k last
```

This is interval DP.

# **3. DP state and recurrence**

First, create a new array with virtual boundary balloons.

```
nums = [3, 1, 5, 8]

arr  = [1, 3, 1, 5, 8, 1]
```

Let:

\\[ dp[left][right] \\]

Represent the maximum coins we can collect by bursting all balloons strictly between `left` and `right`.

**Important:** The boundary balloons themselves are NOT burst.

For example:

```
arr = [1, 3, 1, 5, 8, 1]

dp[0][3]
```

Means:

```
Burst balloons at indices 1 and 2.

Keep indices 0 and 3 as boundaries.
```

### **Transition**

Try every balloon `k` between `left` and `right` as the LAST balloon.

\\[ dp[left][right] = \max\_{left < k < right} \begin{cases} dp[left][k] \\\ + dp[k][right] \\\ + arr[left] \times arr[k] \times arr[right] \end{cases} \\]

In Java:

```
dp[left][right] = Math.max(
    dp[left][right],
    dp[left][k] + dp[k][right]
        + arr[left] * arr[k] * arr[right]
);
```

### **Base case**

If there are no balloons between `left` and `right`:

```
left + 1 == right
```

Then:

```
dp[left][right] = 0;
```

This is automatically handled by initializing the DP array with zeros.

### **Final answer**

We want to burst every original balloon.

Therefore:

```
dp[0][n + 1]
```

# **4. Dry run**

Input:

```
nums = [3, 1, 5, 8]
```

Transformed:

```
arr = [1, 3, 1, 5, 8, 1]
```

We calculate intervals from smaller to larger.

### **Interval containing one balloon**

For `dp[0][2]`, the only balloon is `3`.

```
1, 3, 1
```

Coins:

```
1 * 3 * 1 = 3
```

Therefore:

```
dp[0][2] = 3
```

For `dp[1][3]`, the only balloon is `1`.

```
3, 1, 5
```

Coins:

```
3 * 1 * 5 = 15
```

Therefore:

```
dp[1][3] = 15
```

Similarly:

```
dp[2][4] = 40
dp[3][5] = 40
```

### **Interval containing two balloons**

Consider:

```
dp[0][3]
```

Interval:

```
[1, 3, 1, 5]
```

We have two choices for the last balloon.

**Choice 1: Burst 3 last**

```
dp[0][1] + dp[1][3] + 1 * 3 * 5

= 0 + 15 + 15

= 15
```

**Choice 2: Burst 1 last**

```
dp[0][2] + dp[2][3] + 1 * 1 * 5

= 3 + 0 + 5

= 8
```

Choose the maximum:

```
dp[0][3] = 15
```

### **Final interval**

Eventually, we calculate:

```
dp[0][5]
```

The maximum possible coins are:

```
167
```

# **5. All possible solutions**

## **Solution 1: Brute Force — Try every bursting order**

The most straightforward approach:

1. Pick any balloon.
2. Calculate the coins earned.
3. Remove that balloon.
4. Recursively solve the remaining array.
5. Return the maximum among all possible choices.

This explores every possible bursting order.

```
class Solution {

    public int maxCoins(int[] nums) {

        // Convert the input into a mutable list because each recursive
        // call needs to remove a different balloon.
        List<Integer> balloons = new ArrayList<>();

        for (int num : nums) {
            balloons.add(num);
        }

        return bruteForce(balloons);
    }

    private int bruteForce(List<Integer> balloons) {

        // Base case:
        // No balloons remain, so no more coins can be collected.
        if (balloons.isEmpty()) {
            return 0;
        }

        int maxCoins = 0;

        // Try every remaining balloon as the NEXT balloon to burst.
        for (int i = 0; i < balloons.size(); i++) {

            int left = (i == 0)
                    ? 1
                    : balloons.get(i - 1);

            int right = (i == balloons.size() - 1)
                    ? 1
                    : balloons.get(i + 1);

            int current = balloons.get(i);

            // Coins earned by bursting the current balloon.
            int coins = left * current * right;

            // Temporarily remove the selected balloon.
            balloons.remove(i);

            // Recursively solve the remaining problem.
            int remainingCoins = bruteForce(balloons);

            // Restore the balloon so other choices can be explored.
            balloons.add(i, current);

            // Keep the best possible bursting order.
            maxCoins = Math.max(
                    maxCoins,
                    coins + remainingCoins
            );
        }

        return maxCoins;
    }
}
```

**Complexity analysis:**

- Time: \\(O(n!)\\) — We explore all possible permutations of bursting orders. There are \\(n!\\) possible orders.
- Space: \\(O(n)\\) — Maximum recursion depth is `n`; the mutable list also stores at most `n` elements.

**Problem:** This becomes infeasible even for moderately large inputs.

## **Solution 2: Memoization — Top-down Interval DP**

We improve the brute-force solution by recognizing that many subproblems are repeated.

However, there is an important observation:

We should not memoize based on the current remaining array because different bursting orders create many different states.

Instead, we use the LAST balloon insight.

Define:

```
dp[left][right]
```

As the maximum coins obtainable by bursting all balloons between the two boundaries.

We recursively calculate the answer and cache it.

```
class Solution {

    public int maxCoins(int[] nums) {

        int n = nums.length;

        // Add virtual boundary balloons with value 1.
        int[] arr = new int[n + 2];

        arr[0] = 1;
        arr[n + 1] = 1;

        for (int i = 0; i < n; i++) {
            arr[i + 1] = nums[i];
        }

        // -1 indicates that the interval has not been computed yet.
        // All valid answers are non-negative, so -1 is a safe marker.
        int[][] memo = new int[n + 2][n + 2];

        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }

        return solve(0, n + 1, arr, memo);
    }

    private int solve(
            int left,
            int right,
            int[] arr,
            int[][] memo
    ) {

        // No balloons exist between these boundaries.
        // Therefore, no coins can be collected.
        if (left + 1 == right) {
            return 0;
        }

        // Return the previously computed answer.
        if (memo[left][right] != -1) {
            return memo[left][right];
        }

        int maxCoins = 0;

        // Try every balloon between left and right
        // as the LAST balloon to burst.
        for (int k = left + 1; k < right; k++) {

            // Solve the left and right independent intervals.
            int leftCoins = solve(left, k, arr, memo);

            int rightCoins = solve(k, right, arr, memo);

            // Since k is burst LAST, its neighbors are guaranteed
            // to be the two interval boundaries.
            int currentCoins =
                    arr[left] * arr[k] * arr[right];

            // Combine the optimal results of both intervals.
            int totalCoins =
                    leftCoins + rightCoins + currentCoins;

            maxCoins = Math.max(maxCoins, totalCoins);
        }

        // Cache the optimal answer for this interval.
        return memo[left][right] = maxCoins;
    }
}
```

### **Complexity analysis**

There are:

- \\(O(n^2)\\) possible intervals `(left, right)`.
- For each interval, we try at most \\(O(n)\\) choices for the last balloon.

Therefore:

**Time complexity:**

\\[ O(n^3) \\]

**Space complexity:**

\\[ O(n^2) + O(n) \\]

- \\(O(n^2)\\) for the memoization table.
- \\(O(n)\\) for the maximum recursion stack.

Overall:

\\[ \boxed{O(n^3)\text{ time},\ O(n^2)\text{ space}} \\]

This is already optimal for the standard interval DP approach.

## **Solution 3: Bottom-up DP — Tabulation (Optimal)**

We can eliminate recursion by calculating smaller intervals first.

The recurrence remains exactly the same.

The only difference is the order in which we calculate the states.

### **Why increasing interval length?**

Consider:

```
dp[left][right]
```

It depends on:

```
dp[left][k]
dp[k][right]
```

Both intervals are strictly smaller than the current interval.

Therefore, we must calculate smaller intervals before larger intervals.

We iterate over interval lengths:

```
Length 1
Length 2
Length 3
...
Length n
```

### **Visual representation**

\#chatgpt-mermaid-\_r_2kj\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_2kj\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_2kj\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_2kj\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_2kj\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_2kj\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_2kj\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_2kj\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_2kj\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_2kj\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2kj\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2kj\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_2kj\_ p{margin:0;}#chatgpt-mermaid-\_r_2kj\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_2kj\_ .label text,#chatgpt-mermaid-\_r_2kj\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ .node rect,#chatgpt-mermaid-\_r_2kj\_ .node circle,#chatgpt-mermaid-\_r_2kj\_ .node ellipse,#chatgpt-mermaid-\_r_2kj\_ .node polygon,#chatgpt-mermaid-\_r_2kj\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .rough-node .label text,#chatgpt-mermaid-\_r_2kj\_ .node .label text,#chatgpt-mermaid-\_r_2kj\_ .image-shape .label,#chatgpt-mermaid-\_r_2kj\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_2kj\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .rough-node .label,#chatgpt-mermaid-\_r_2kj\_ .node .label,#chatgpt-mermaid-\_r_2kj\_ .image-shape .label,#chatgpt-mermaid-\_r_2kj\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_2kj\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_2kj\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2kj\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2kj\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_2kj\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_2kj\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_2kj\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_2kj\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_2kj\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_2kj\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2kj\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_2kj\_ .icon-shape,#chatgpt-mermaid-\_r_2kj\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_2kj\_ .icon-shape p,#chatgpt-mermaid-\_r_2kj\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_2kj\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_2kj\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_2kj\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_2kj\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_2kj\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_2kj\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_2kj\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_2kj\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_2kj\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2kj\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_2kj\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2kj\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_2kj\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_2kj\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_2kj\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_2kj\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .node rect,#chatgpt-mermaid-\_r_2kj\_ .node circle,#chatgpt-mermaid-\_r_2kj\_ .node ellipse,#chatgpt-mermaid-\_r_2kj\_ .node polygon,#chatgpt-mermaid-\_r_2kj\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_2kj\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_2kj\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_2kj\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_2kj\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2kj\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Add virtual 1s at both endsInitialize dp[n+2][n+2]Start with interval length 1Select left and rightboundariesTry every k as the lastballoondp[left][k] + dp[k][right] +arr[left]\*arr[k]\*arr[right]Keep maximumMore intervals?Return dp[0][n+1]YesNo

### **Java 24 — Optimal implementation**

```
class Solution {

    public int maxCoins(int[] nums) {

        int n = nums.length;

        // ---------------------------------------------------------
        // STEP 1: PREPROCESSING
        // ---------------------------------------------------------

        // Add virtual balloons with value 1 at both boundaries.
        //
        // Why?
        // The problem says that a missing neighbor should be treated
        // as a balloon with value 1.
        //
        // Adding these boundaries means we no longer need special
        // boundary checks while calculating coins.
        //
        // Original:   [3, 1, 5, 8]
        // Transformed:[1, 3, 1, 5, 8, 1]
        //
        // Original balloon i is now at index i + 1.

        int[] arr = new int[n + 2];

        arr[0] = 1;
        arr[n + 1] = 1;

        for (int i = 0; i < n; i++) {
            arr[i + 1] = nums[i];
        }

        // ---------------------------------------------------------
        // STEP 2: DP DEFINITION
        // ---------------------------------------------------------

        // dp[left][right] represents the maximum coins obtainable
        // by bursting ALL balloons strictly between left and right.
        //
        // The balloons at left and right are NOT burst.
        //
        // Example:
        // arr = [1, 3, 1, 5, 8, 1]
        //
        // dp[0][3] means:
        // Burst balloons at indices 1 and 2.
        // Keep indices 0 and 3 as boundaries.
        //
        // Initially, every entry is 0.
        //
        // This automatically handles the base case:
        // If left + 1 == right, there are no balloons to burst,
        // so the answer is 0.

        int[][] dp = new int[n + 2][n + 2];

        // ---------------------------------------------------------
        // STEP 3: PROCESS INTERVALS BY INCREASING LENGTH
        // ---------------------------------------------------------

        // length represents the number of ORIGINAL balloons
        // inside the current interval.
        //
        // We start from 1 because single-balloon intervals are
        // the smallest non-empty subproblems.
        //
        // We go up to n because we eventually need to solve
        // the interval containing all n original balloons.

        for (int length = 1; length <= n; length++) {

            // For an interval containing 'length' balloons,
            // right = left + length + 1.
            //
            // left can range from 0 to n - length.
            //
            // Example:
            // length = 1
            // Possible intervals:
            // (0, 2), (1, 3), (2, 4), (3, 5)

            for (int left = 0;
                 left <= n - length;
                 left++) {

                int right = left + length + 1;

                // Start with 0.
                // All valid coin totals are non-negative because
                // nums[i] >= 0.
                int maxCoins = 0;

                // -------------------------------------------------
                // STEP 4: TRY EVERY POSSIBLE LAST BALLOON
                // -------------------------------------------------

                // k must be strictly between left and right.
                //
                // We assume that k is the LAST balloon burst
                // inside the current interval.
                //
                // Once all other balloons in this interval
                // have been burst, the remaining arrangement is:
                //
                // arr[left], arr[k], arr[right]
                //
                // Therefore, the coins earned by bursting k are:
                //
                // arr[left] * arr[k] * arr[right]

                for (int k = left + 1; k < right; k++) {

                    // Maximum coins obtained from the left interval.
                    //
                    // This solves all balloons between left and k.
                    int leftCoins = dp[left][k];

                    // Maximum coins obtained from the right interval.
                    //
                    // This solves all balloons between k and right.
                    int rightCoins = dp[k][right];

                    // Coins earned by bursting k LAST.
                    //
                    // IMPORTANT:
                    // We use arr[left] and arr[right] as neighbors,
                    // not arr[k - 1] and arr[k + 1].
                    //
                    // Why?
                    // Because every balloon between left and k,
                    // and between k and right, has already been burst.
                    int currentCoins =
                            arr[left] * arr[k] * arr[right];

                    // Combine:
                    //
                    // Optimal left interval
                    // + Optimal right interval
                    // + Coins from bursting k last.
                    int totalCoins =
                            leftCoins + rightCoins + currentCoins;

                    // Keep the best possible choice of last balloon.
                    maxCoins = Math.max(maxCoins, totalCoins);
                }

                // Store the optimal result for this interval.
                dp[left][right] = maxCoins;
            }
        }

        // ---------------------------------------------------------
        // STEP 5: RETURN FINAL ANSWER
        // ---------------------------------------------------------

        // dp[0][n + 1] represents bursting every original balloon
        // while keeping the two virtual boundary balloons.
        return dp[0][n + 1];
    }
}
```

### **Complexity analysis**

Let `n` be the number of original balloons.

**Time complexity:&#x20;**\\(O(n^3)\\)

We have three nested loops:

1. `length`: At most `n` iterations.
2. `left`: At most `n` iterations.
3. `k`: At most `n` iterations.

Therefore:

\\[ O(n \times n \times n) = O(n^3) \\]

**Space complexity:&#x20;**\\(O(n^2)\\)

We maintain a two-dimensional DP table of dimensions:

\\[ (n+2) \times (n+2) \\]

Therefore:

\\[ O(n^2) \\]

There is no recursive call stack in the bottom-up implementation.

**For n = 300:**

- DP table contains approximately 91,000 entries.
- The algorithm performs approximately \\(O(300^3)\\) operations.
- This is practical for the given constraints.

# **6. Edge cases to watch out for**

| Input           | Expected output | Reason                            |
| --------------- | --------------- | --------------------------------- |
| `[1]`           | `1`             | Only one balloon                  |
| `[1,5]`         | `10`            | Either balloon can be burst first |
| `[0]`           | `0`             | Balloon contributes zero          |
| `[0,0,0]`       | `0`             | Every possible order gives zero   |
| `[1,1,1]`       | `3`             | Each balloon contributes one      |
| `[3,1,5,8]`     | `167`           | Standard example                  |
| `[100,100,100]` | `1010000`       | Large coin values                 |

### **Common mistakes**

**Mistake 1: Thinking about the first balloon instead of the last.**

When thinking about the first balloon, its future neighbors depend on the subsequent bursting order.

Thinking about the last balloon makes its neighbors predictable.

**Mistake 2: Using&#x20;**`arr[k - 1]`**&#x20;and&#x20;**`arr[k + 1]`**.**

Incorrect:

```
int coins = arr[k - 1] * arr[k] * arr[k + 1];
```

Correct:

```
int coins = arr[left] * arr[k] * arr[right];
```

The adjacent original indices are not necessarily the remaining neighbors.

**Mistake 3: Incorrect DP state definition.**

Remember:

```
dp[left][right]
```

Means all balloons STRICTLY BETWEEN the boundaries.

**Mistake 4: Incorrect iteration order.**

Smaller intervals must be calculated first.

Use increasing interval length.

**Mistake 5: Forgetting virtual boundary balloons.**

Without adding `1` at both ends, you need additional boundary handling.

**Mistake 6: Using the wrong final state.**

Correct:

```
dp[0][n + 1]
```

Not:

```
dp[0][n]
```

Because the transformed array contains two extra boundary balloons.

**Mistake 7: Integer overflow in generalized constraints.**

For the given constraints, `int` is safe.

Maximum possible answer is bounded by approximately:

\\[ 300 \times 100^3 = 300,000,000 \\]

However, if constraints increase substantially, use `long` for the DP table and multiplication.

# **7. Interviewer follow-up questions**

### **Q1. Why does choosing the last balloon work?**

Because when a balloon is burst last in an interval, every other balloon inside that interval has already disappeared.

Its remaining neighbors are therefore exactly the interval boundaries.

This makes the coins earned by bursting it independent of the order used to solve the left and right intervals.

### **Q2. Why can we solve the left and right intervals independently?**

Suppose `k` is the last balloon.

```
left interval | k | right interval
```

All balloons in the left interval can be burst without affecting the internal structure of the right interval, and vice versa.

The two intervals share only the boundary balloon `k`, which is not burst until both intervals are completed.

Therefore:

\\[ dp[left][k] + dp[k][right] \\]

can be combined safely.

### **Q3. Why is this interval DP instead of ordinary linear DP?**

In ordinary linear DP, a state often depends on a small number of neighboring states.

Here, the answer for an interval depends on every possible partition point `k`.

We must consider all possible ways to divide an interval into two smaller intervals.

That is the characteristic structure of interval DP.

### **Q4. Why do we use a 2D DP array?**

Because our state is defined by two boundaries:

```
left
right
```

A single index cannot uniquely identify the subproblem.

### **Q5. Can we optimize the space complexity?**

The standard implementation uses \\(O(n^2)\\) space.

Every interval can potentially depend on many other intervals, and the straightforward interval DP requires storing these results.

There is no simple reduction to one-dimensional DP because we need answers for different pairs of boundaries.

### **Q6. Can we use a greedy approach?**

No.

Choosing the balloon with the largest or smallest value first does not guarantee the maximum total coins.

The value earned by bursting a balloon depends on which neighbors remain at that moment.

Different bursting orders can produce very different results.

### **Q7. Why is the algorithm&#x20;**\\(O(n^3)\\)**?**

Because:

- There are \\(O(n^2)\\) possible intervals.
- For each interval, we try \\(O(n)\\) possible last balloons.

Therefore:

\\[ O(n^2) \times O(n) = O(n^3) \\]

### **Q8. Is memoization or tabulation better in an interview?**

Both have the same asymptotic complexity:

| Approach             | Time         | Space        |
| -------------------- | ------------ | ------------ |
| Brute force          | \\(O(n!)\\)  | \\(O(n)\\)   |
| Top-down memoization | \\(O(n^3)\\) | \\(O(n^2)\\) |
| Bottom-up tabulation | \\(O(n^3)\\) | \\(O(n^2)\\) |

I would explain the memoized solution first because it follows naturally from the recurrence.

Then implement bottom-up tabulation to demonstrate control over DP iteration order and avoid recursion overhead.

# **8. Final interview takeaway**

The most important lesson from Burst Balloons is a powerful interval DP technique:

**When choosing the first operation makes the problem complicated, try choosing the LAST operation instead.**

Why?

Because the last operation often has predictable boundaries.

Remember this pattern:

```
1. Add virtual boundaries if necessary.

2. Define:
   dp[left][right] = optimal answer inside an interval.

3. Try every k as the LAST element.

4. Combine:
   left subproblem
   + right subproblem
   + contribution of k.

5. Process smaller intervals before larger intervals.
```

The recurrence to remember:

\\[ \boxed{ dp[l][r] = \max\_{l\<k\<r} \left( dp[l][k] + dp[k][r] + arr[l]\cdot arr[k]\cdot arr[r] \right) } \\]

**Final recommendation:** In an interview, focus most of your explanation on why selecting the last balloon makes the left and right subproblems independent. Once that intuition is clear, the DP recurrence and implementation become straightforward.
