# **646. Maximum Length of Pair Chain**

**Difficulty:** Medium\
**Pattern:** Greedy, Sorting, Dynamic Programming, Longest Increasing Subsequence

## **0. Simplify the problem statement**

You are given several pairs:

```
pairs = [[1, 2], [2, 3], [3, 4]]
```

You need to select the maximum number of pairs such that every selected pair follows the previous pair.

A pair `[c, d]` can follow `[a, b]` only when:

```
b < c
```

Notice that the condition is **strictly less than**, not less than or equal to.

For example:

```
[1, 2] -> [3, 4]   Valid (2 < 3)
[1, 2] -> [2, 3]   Invalid (2 is not less than 2)
```

We don't need to use every pair. We can choose whichever pairs produce the longest chain.

**Example:**

```
Input:  [[1,2], [2,3], [3,4]]

Possible chain:
[1,2] -> [3,4]

Answer: 2
```

## **1. Clarifying questions to ask the interviewer**

| Question                                                  | Why clarify?                                                                     |
| --------------------------------------------------------- | -------------------------------------------------------------------------------- |
| Can pairs be rearranged?                                  | To establish whether sorting is allowed. Yes, they can be selected in any order. |
| Is the condition strictly `previous.end < next.start`?    | To avoid accidentally allowing overlapping pairs.                                |
| Must we use every pair?                                   | No. We can skip pairs.                                                           |
| Can coordinates be negative?                              | Yes, so avoid assuming all values are positive.                                  |
| Do we need to return the actual chain or just its length? | The problem only asks for the length.                                            |

## **2. Core intuition: Greedy algorithm**

The most important observation:

**Always select the pair that finishes earliest among the available pairs.**

Why?

Imagine you have two possible pairs:

```
A = [1, 10]
B = [2, 3]
```

Which one should we choose?

If we select A, our next pair must start after `10`.

If we select B, our next pair only needs to start after `3`.

Therefore, choosing B gives us more flexibility to select future pairs.

This leads to the greedy strategy:

1. Sort pairs by their ending value in ascending order.
2. Select the pair that finishes earliest.
3. For every subsequent pair, check whether its starting value is greater than the ending value of the previously selected pair.
4. If valid, select it and update the previous ending value.
5. Return the number of selected pairs.

### **Visualize the greedy strategy**

Input:

```
[[1,2], [2,3], [3,4]]
```

After sorting by ending value:

```
[1,2]
[2,3]
[3,4]
```

Selection:

```
[1,2] -> SELECT

[2,3] -> REJECT
         Because 2 < 2 is false.

[3,4] -> SELECT
         Because 2 < 3 is true.
```

Final chain:

```
[1,2] -> [3,4]

Answer = 2
```

### **Why is this greedy strategy optimal?**

Suppose we have two possible choices for the first pair:

```
A = [1, 5]
B = [2, 3]
```

Since B finishes earlier, choosing B cannot make the remaining problem harder.

Any pair that can follow A must start after 5.

But every pair that follows A can also follow B because:

```
3 < 5
```

Therefore, choosing B preserves at least as many future possibilities as choosing A.

This is called the **Greedy Exchange Argument**.

By repeatedly choosing the earliest finishing compatible pair, we obtain an optimal chain.

## **3. Edge cases**

| Input                  | Expected output | Reason                         |
| ---------------------- | --------------- | ------------------------------ |
| `[[1,2]]`              | 1               | Only one pair                  |
| `[[1,2],[2,3]]`        | 1               | Strict inequality              |
| `[[1,2],[3,4]]`        | 2               | Both can be selected           |
| `[[1,10],[2,3],[4,5]]` | 2               | Prefer shorter finishing pairs |
| `[[-5,-3],[-2,0]]`     | 2               | Negative coordinates           |
| `[[1,5],[2,6],[3,7]]`  | 1               | All pairs overlap              |

# **4. All possible solutions**

We will explore three approaches:

1. Brute Force: Recursion
2. Dynamic Programming: O(N²)
3. Greedy: O(N log N) — Optimal

## **Approach 1: Brute Force (Recursion)**

### **Intuition**

At every pair, we have two choices:

- Include the current pair if it is compatible with the previously selected pair.
- Skip the current pair.

We explore both possibilities and return the maximum chain length.

We sort by starting value to make the recursive traversal easier, although sorting is not essential for correctness.

```java
import java.util.Arrays;

class Solution {

    public int findLongestChain(int[][] pairs) {

        // Sorting is optional for brute force.
        // It makes the recursive traversal easier to understand.
        Arrays.sort(pairs, (a, b) -> Integer.compare(a[0], b[0]));

        return solve(pairs, 0, Integer.MIN_VALUE);
    }

    private int solve(int[][] pairs, int index, int previousEnd) {

        // ---------------------------------------------------------
        // BASE CASE
        // ---------------------------------------------------------
        // We have considered all pairs.
        // No more pairs can be added.
        if (index == pairs.length) {
            return 0;
        }

        // ---------------------------------------------------------
        // CHOICE 1: SKIP THE CURRENT PAIR
        // ---------------------------------------------------------
        // We decide not to include pairs[index].
        // Move to the next pair without changing previousEnd.
        int skip = solve(pairs, index + 1, previousEnd);

        // ---------------------------------------------------------
        // CHOICE 2: INCLUDE THE CURRENT PAIR
        // ---------------------------------------------------------
        int take = 0;

        // A pair can be included only when:
        // previousEnd < currentPairStart.
        //
        // Integer.MIN_VALUE is used initially to indicate that
        // no previous pair has been selected.
        if (previousEnd < pairs[index][0]) {

            // Include the current pair.
            // Its ending value becomes the new previousEnd.
            take = 1 + solve(
                    pairs,
                    index + 1,
                    pairs[index][1]
            );
        }

        // ---------------------------------------------------------
        // RETURN THE BETTER CHOICE
        // ---------------------------------------------------------
        return Math.max(take, skip);
    }

    // -------------------------------------------------------------
    // COMPLEXITY ANALYSIS
    // -------------------------------------------------------------
    //
    // Let N = number of pairs.
    //
    // Time Complexity:
    // O(2^N + N log N)
    //
    // At every index, we potentially explore two choices:
    // Take or Skip.
    //
    // This creates a binary recursion tree with O(2^N) nodes.
    // Sorting costs O(N log N).
    //
    // Overall: O(2^N).
    //
    // Space Complexity:
    // O(N)
    //
    // Recursion depth can reach N.
    // Sorting is generally performed in place by Java's array sort.
    //
    // This approach is inefficient because it repeatedly explores
    // equivalent subproblems.
}
```

**Problem with this approach:** We repeatedly calculate the same subproblems.

We can improve this using Dynamic Programming.

## **Approach 2: Dynamic Programming (O(N²))**

### **Intuition**

This problem has a strong resemblance to the **Longest Increasing Subsequence (LIS)** problem.

In LIS:

```
Find the longest increasing subsequence.
```

Here:

```
Find the longest chain of compatible pairs.
```

We can define:

```
dp[i] = Length of the longest chain ending at pair i.
```

Initially:

```
dp[i] = 1;
```

Because every individual pair forms a chain of length 1.

Now, for every pair `i`, examine all previous pairs `j`.

If:

```
pairs[j][1] < pairs[i][0]
```

Then pair `i` can follow pair `j`.

Therefore:

```
dp[i] = Math.max(dp[i], dp[j] + 1);
```

Finally:

```
answer = max(dp[i]);
```

### **Dry run**

Input:

```
pairs = [[1,2], [2,3], [3,4]]
```

Sort by starting value:

```
[1,2]
[2,3]
[3,4]
```

Initial DP:

```
dp = [1, 1, 1]
```

Process `[2,3]`:

```
[1,2] -> [2,3]

2 < 2 is false.

dp[1] = 1
```

Process `[3,4]`:

```
[1,2] -> [3,4]

2 < 3 is true.

dp[2] = dp[0] + 1 = 2
```

Final DP:

```
dp = [1, 1, 2]
```

Answer:

```
2
```

### **Java 24 implementation**

```java
import java.util.Arrays;

class Solution {

    public int findLongestChain(int[][] pairs) {

        int n = pairs.length;

        // ---------------------------------------------------------
        // STEP 1: SORT PAIRS BY STARTING VALUE
        // ---------------------------------------------------------
        // Sorting ensures that when processing pair i,
        // all pairs before i have already been considered.
        //
        // This allows us to build chains from left to right.
        Arrays.sort(pairs, (a, b) -> Integer.compare(a[0], b[0]));

        // ---------------------------------------------------------
        // STEP 2: DEFINE DP STATE
        // ---------------------------------------------------------
        // dp[i] represents the maximum chain length ending at i.
        //
        // Every individual pair forms a valid chain of length 1.
        int[] dp = new int[n];
        Arrays.fill(dp, 1);

        // Stores the maximum chain length found so far.
        int answer = 1;

        // ---------------------------------------------------------
        // STEP 3: TRANSITION
        // ---------------------------------------------------------
        for (int i = 0; i < n; i++) {

            // Consider every pair before i.
            for (int j = 0; j < i; j++) {

                // Check whether pair i can follow pair j.
                //
                // IMPORTANT:
                // The condition is strictly less than.
                // Equality is NOT allowed.
                if (pairs[j][1] < pairs[i][0]) {

                    // Extend the best chain ending at j.
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }

            // Update the global answer.
            answer = Math.max(answer, dp[i]);
        }

        return answer;
    }

    // -------------------------------------------------------------
    // COMPLEXITY ANALYSIS
    // -------------------------------------------------------------
    //
    // Time Complexity:
    // O(N log N + N²)
    //
    // Sorting: O(N log N).
    //
    // DP:
    // Outer loop executes N times.
    // Inner loop executes at most N times.
    //
    // Total DP work: O(N²).
    //
    // Overall: O(N²).
    //
    // Space Complexity:
    // O(N)
    //
    // The DP array stores N states.
    // No additional recursion stack is required.
}
```

### **Why is this better than recursion?**

The recursive approach explores many combinations.

Dynamic Programming avoids recalculating the best chain ending at a particular pair.

Instead, we calculate each state once and reuse its result.

However, we still compare every pair against every previous pair.

Can we eliminate that inner loop?

Yes! This is where Greedy comes in.

## **Approach 3: Greedy + Sorting (O(N log N))**

This is the optimal solution.

### **Mental model**

Imagine you are scheduling activities.

Each pair represents an activity:

```
[start, end]
```

You want to attend the maximum number of non-overlapping activities.

Which activity should you choose first?

The one that finishes earliest.

Why?

Because finishing early leaves the maximum amount of remaining time for future activities.

This is exactly the classic **Activity Selection Problem**.

### **Algorithm**

**Step 1:** Sort pairs by ending value.

**Step 2:** Select the first pair because it finishes earliest.

**Step 3:** Maintain the ending value of the last selected pair.

**Step 4:** For every remaining pair:

```
if (currentStart > previousEnd)
```

Select it and update `previousEnd`.

**Step 5:** Return the number of selected pairs.

### **Dry run**

Input:

```
pairs = [[1,2], [2,3], [3,4]]
```

Sorted by ending value:

```
[1,2]
[2,3]
[3,4]
```

Initially:

```
count = 0
previousEnd = Integer.MIN_VALUE
```

| Current pair | Condition     | Action | Count |
| ------------ | ------------- | ------ | ----- |
| `[1,2]`      | MIN_VALUE < 1 | Select | 1     |
| `[2,3]`      | 2 < 2         | Skip   | 1     |
| `[3,4]`      | 2 < 3         | Select | 2     |

Final answer:

```
2
```

### **Java 24 implementation (Interview-ready)**

```java
import java.util.Arrays;

class Solution {

    public int findLongestChain(int[][] pairs) {

        // ---------------------------------------------------------
        // STEP 1: SORT BY ENDING VALUE
        // ---------------------------------------------------------
        // Greedy principle:
        // Always prefer the pair that finishes earliest.
        //
        // Why?
        // An earlier finishing pair leaves more room for
        // selecting subsequent pairs.
        //
        // Integer.compare is preferred over subtraction because
        // subtraction-based comparators can overflow.
        Arrays.sort(
                pairs,
                (a, b) -> Integer.compare(a[1], b[1])
        );

        // ---------------------------------------------------------
        // STEP 2: INITIALIZE GREEDY VARIABLES
        // ---------------------------------------------------------

        // Number of pairs selected in the chain.
        int count = 0;

        // Ending value of the previously selected pair.
        //
        // Initially, no pair has been selected.
        // Since constraints guarantee coordinates >= -1000,
        // Integer.MIN_VALUE is a safe initial sentinel.
        int previousEnd = Integer.MIN_VALUE;

        // ---------------------------------------------------------
        // STEP 3: GREEDY SELECTION
        // ---------------------------------------------------------
        for (int[] pair : pairs) {

            int currentStart = pair[0];
            int currentEnd = pair[1];

            // Check whether the current pair can follow
            // the previously selected pair.
            //
            // STRICT inequality is important:
            // previousEnd < currentStart.
            if (previousEnd < currentStart) {

                // Select this pair.
                count++;

                // Update the endpoint of the selected pair.
                previousEnd = currentEnd;
            }

            // Otherwise, skip this pair.
            //
            // Since we sorted by ending value, skipping a pair
            // that cannot follow our current choice is safe.
        }

        return count;
    }

    // -------------------------------------------------------------
    // COMPLEXITY ANALYSIS
    // -------------------------------------------------------------
    //
    // Time Complexity:
    // O(N log N)
    //
    // Sorting:
    // O(N log N).
    //
    // Greedy traversal:
    // O(N).
    //
    // Total:
    // O(N log N) + O(N)
    // = O(N log N).
    //
    // Space Complexity:
    // O(log N) auxiliary space for the sorting implementation
    // used by Java's primitive/object array sorting mechanisms
    // depends on the sorting implementation and comparator form.
    //
    // The algorithm itself uses O(1) additional space.
    //
    // We modify the input array by sorting it in place.
}
```

## **5. Comparing all approaches**

| Approach            | Time Complexity | Auxiliary Space        | Technique        |
| ------------------- | --------------- | ---------------------- | ---------------- |
| Brute Force         | O(2^N)          | O(N)                   | Recursion        |
| Dynamic Programming | O(N²)           | O(N)                   | LIS-style DP     |
| Greedy              | O(N log N)      | O(1) algorithmic state | Sorting + Greedy |

**Which approach should you present in an interview?**

I would explain the DP approach first if the interviewer wants to understand your problem-solving progression, then derive the greedy optimization.

For the final implementation, use Greedy.

## **6. Mermaid visualization**

\#chatgpt-mermaid-\_r_76s\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_76s\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_76s\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_76s\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_76s\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_76s\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_76s\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_76s\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_76s\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_76s\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_76s\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_76s\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_76s\_ p{margin:0;}#chatgpt-mermaid-\_r_76s\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_76s\_ .label text,#chatgpt-mermaid-\_r_76s\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ .node rect,#chatgpt-mermaid-\_r_76s\_ .node circle,#chatgpt-mermaid-\_r_76s\_ .node ellipse,#chatgpt-mermaid-\_r_76s\_ .node polygon,#chatgpt-mermaid-\_r_76s\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .rough-node .label text,#chatgpt-mermaid-\_r_76s\_ .node .label text,#chatgpt-mermaid-\_r_76s\_ .image-shape .label,#chatgpt-mermaid-\_r_76s\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_76s\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .rough-node .label,#chatgpt-mermaid-\_r_76s\_ .node .label,#chatgpt-mermaid-\_r_76s\_ .image-shape .label,#chatgpt-mermaid-\_r_76s\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_76s\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_76s\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_76s\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_76s\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_76s\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_76s\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_76s\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_76s\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_76s\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_76s\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_76s\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_76s\_ .icon-shape,#chatgpt-mermaid-\_r_76s\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_76s\_ .icon-shape p,#chatgpt-mermaid-\_r_76s\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_76s\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_76s\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_76s\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_76s\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_76s\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_76s\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_76s\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_76s\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_76s\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_76s\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_76s\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_76s\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_76s\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_76s\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_76s\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_76s\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .node rect,#chatgpt-mermaid-\_r_76s\_ .node circle,#chatgpt-mermaid-\_r_76s\_ .node ellipse,#chatgpt-mermaid-\_r_76s\_ .node polygon,#chatgpt-mermaid-\_r_76s\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_76s\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_76s\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_76s\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_76s\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_76s\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Input pairsSort by ending valueInitialize count = 0Initialize previousEndProcess next pairpreviousEnd < currentStart?Select pairIncrement countUpdate previousEndMore pairs?Return countYesNoYesNo

## **7. Interviewer follow-up questions**

### **Q1. Why do we sort by ending value instead of starting value?**

Because our objective is to maximize the number of pairs selected.

Choosing the earliest finishing pair leaves the maximum remaining space for future pairs.

Sorting by starting value does not guarantee this property.

For example:

```
[[1,10], [2,3], [4,5]]
```

Sorting by starting value gives:

```
[1,10], [2,3], [4,5]
```

If we greedily select the first pair, we get only one pair.

Sorting by ending value gives:

```
[2,3], [4,5], [1,10]
```

We select:

```
[2,3] -> [4,5]
```

Answer = 2.

### **Q2. What happens if we use&#x20;**`<=`**&#x20;instead of&#x20;**`<`**?**

It produces an incorrect result.

Consider:

```
[[1,2], [2,3]]
```

The pairs cannot form a chain because:

```
2 < 2
```

is false.

Using `<=` would incorrectly return 2 instead of 1.

### **Q3. Can we solve this using Binary Search?**

The problem resembles LIS, but the standard greedy binary-search LIS technique does not directly apply because we are dealing with intervals and compatibility depends on the previous endpoint.

The straightforward optimal solution here is sorting by ending value followed by greedy selection.

### **Q4. Is this problem related to Activity Selection?**

Yes.

In Activity Selection:

- Each activity has a start and finish time.
- We want to select the maximum number of non-overlapping activities.
- We greedily choose the activity that finishes earliest.

Maximum Length of Pair Chain is essentially the same problem.

### **Q5. Can multiple pairs have the same ending value?**

Yes.

For example:

```
[[1,5], [2,5], [6,8]]
```

After sorting, we can select either `[1,5]` or `[2,5]`, followed by `[6,8]`.

The maximum chain length is 2.

The order between pairs with equal ending values does not affect the answer.

### **Q6. Can we use a TreeMap or PriorityQueue?**

We could, but neither improves the asymptotic complexity.

Sorting once and traversing the array is simpler and more efficient in practice.

## **8. Final interview takeaway**

Remember this pattern:

**When selecting the maximum number of non-overlapping intervals, sort by the ending time and greedily select the earliest finishing compatible interval.**

This pattern appears in:

- Activity Selection Problem
- Maximum Length of Pair Chain
- Non-overlapping Intervals
- Minimum Number of Arrows to Burst Balloons (related interval greedy pattern)
- Meeting Room Scheduling (related interval problems)

The key insight is:

**Finishing earlier gives us more opportunities to select future intervals.**
