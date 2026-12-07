# **1838. Frequency of the Most Frequent Element**

**Difficulty:** Medium\
**Pattern:** Sorting + Sliding Window + Two Pointers + Greedy

## **0. Simplifying the problem**

You are given:

- An integer array `nums`.
- An integer `k`, representing the maximum number of increment operations available.

In one operation, you can increment any element by `1`.

Your goal is to make as many elements as possible equal to the same number using at most `k` operations.

**Important observations:**

1. You can only increment elements, never decrement them.
2. You can increment an element multiple times.
3. You can choose any target value, but it is optimal to consider making elements equal to an existing element's value.
4. We want the maximum number of elements that can become equal.

For example:

```
nums = [1, 2, 4]
k = 5
```

We can make every element equal to `4`:

```
1 -> 4   (3 operations)
2 -> 4   (2 operations)
4 -> 4   (0 operations)

Total = 5 operations
```

Result:

```
[4, 4, 4]

Answer = 3
```

## **1. Clarifying questions to ask the interviewer**

Before solving, clarify:

**Q1. Can we decrement elements?**

Why ask: This determines whether we can freely choose any target or must choose a target greater than or equal to all elements being modified.

Answer: No. We can only increment.

**Q2. Can we increment the same element multiple times?**

Why ask: Determines whether `k` represents total increments or the number of elements we can modify.

Answer: Yes. `k` is the total number of increments across all elements.

**Q3. Do we need to use exactly&#x20;**`k`**&#x20;operations?**

Why ask: Determines whether unused operations are allowed.

Answer: No. We can use at most `k` operations.

**Q4. Can the target value be any integer?**

Why ask: Determines whether we need to search over arbitrary target values.

Answer: Yes, but an optimal target can always be chosen from the original array.

# **2. Core intuition: Sorting + Sliding Window**

The most important observation is:

**To make multiple elements equal using only increments, we should make them equal to the largest element among them.**

Consider:

```
nums = [1, 2, 4]
```

If we want to make all three elements equal, the best target is `4`.

We cannot make `4` equal to `2` because decrementing is not allowed.

### **Step 1: Sort the array**

```
Original: [1, 2, 4]

Sorted:   [1, 2, 4]
```

Sorting helps us identify groups of elements that can be converted to the same target.

Consider:

```
nums = [1, 2, 4, 7]
```

Suppose we want to make the elements in this window equal:

```
[1, 2, 4]
```

We make everything equal to `4`.

Cost:

```
(4 - 1) + (4 - 2) + (4 - 4)

= 3 + 2 + 0

= 5
```

In general, for a sorted window `[left ... right]`, the target is `nums[right]`.

The number of operations required is:

\\[ cost = nums[right] \times windowSize - windowSum \\]

Where:

\\[ windowSize = right-left+1 \\]

And:

\\[ windowSum = \sum\_{i=left}^{right} nums[i] \\]

Therefore:

\\[ \boxed{cost = nums[right] \times (right-left+1)-windowSum} \\]

If:

\\[ cost \leq k \\]

The entire window can be converted into equal elements.

## **3. Understanding the sliding window**

Let's use:

```
nums = [1, 2, 4, 7]
k = 5
```

After sorting:

```
[1, 2, 4, 7]
```

We maintain:

- `left`: beginning of the window.
- `right`: end of the window.
- `windowSum`: sum of elements inside the window.
- `maxFrequency`: largest valid window size.

### **Iteration 1**

```
left = 0
right = 0

Window = [1]

Target = 1

Cost = 1 * 1 - 1 = 0
```

Valid.

```
maxFrequency = 1
```

### **Iteration 2**

```
left = 0
right = 1

Window = [1, 2]

Target = 2

Cost = 2 * 2 - (1 + 2)
     = 4 - 3
     = 1
```

Valid because `1 <= 5`.

```
maxFrequency = 2
```

### **Iteration 3**

```
left = 0
right = 2

Window = [1, 2, 4]

Target = 4

Cost = 4 * 3 - (1 + 2 + 4)
     = 12 - 7
     = 5
```

Valid.

```
maxFrequency = 3
```

### **Iteration 4**

```
left = 0
right = 3

Window = [1, 2, 4, 7]

Target = 7

Cost = 7 * 4 - (1 + 2 + 4 + 7)
     = 28 - 14
     = 14
```

Invalid because `14 > 5`.

We need to shrink the window from the left.

Remove `1`:

```
left = 1

Window = [2, 4, 7]

Cost = 7 * 3 - (2 + 4 + 7)
     = 21 - 13
     = 8
```

Still invalid.

Remove `2`:

```
left = 2

Window = [4, 7]

Cost = 7 * 2 - (4 + 7)
     = 14 - 11
     = 3
```

Valid.

```
maxFrequency = max(3, 2) = 3
```

Final answer:

```
3
```

## **4. Visualizing the algorithm**

\#chatgpt-mermaid-\_r_3f9\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_3f9\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_3f9\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_3f9\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_3f9\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_3f9\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_3f9\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_3f9\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_3f9\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_3f9\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_3f9\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_3f9\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_3f9\_ p{margin:0;}#chatgpt-mermaid-\_r_3f9\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_3f9\_ .label text,#chatgpt-mermaid-\_r_3f9\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ .node rect,#chatgpt-mermaid-\_r_3f9\_ .node circle,#chatgpt-mermaid-\_r_3f9\_ .node ellipse,#chatgpt-mermaid-\_r_3f9\_ .node polygon,#chatgpt-mermaid-\_r_3f9\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .rough-node .label text,#chatgpt-mermaid-\_r_3f9\_ .node .label text,#chatgpt-mermaid-\_r_3f9\_ .image-shape .label,#chatgpt-mermaid-\_r_3f9\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_3f9\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .rough-node .label,#chatgpt-mermaid-\_r_3f9\_ .node .label,#chatgpt-mermaid-\_r_3f9\_ .image-shape .label,#chatgpt-mermaid-\_r_3f9\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_3f9\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_3f9\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_3f9\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_3f9\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_3f9\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_3f9\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_3f9\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_3f9\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_3f9\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_3f9\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_3f9\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_3f9\_ .icon-shape,#chatgpt-mermaid-\_r_3f9\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_3f9\_ .icon-shape p,#chatgpt-mermaid-\_r_3f9\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_3f9\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_3f9\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_3f9\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_3f9\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_3f9\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_3f9\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_3f9\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_3f9\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_3f9\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_3f9\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_3f9\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_3f9\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_3f9\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_3f9\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_3f9\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_3f9\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .node rect,#chatgpt-mermaid-\_r_3f9\_ .node circle,#chatgpt-mermaid-\_r_3f9\_ .node ellipse,#chatgpt-mermaid-\_r_3f9\_ .node polygon,#chatgpt-mermaid-\_r_3f9\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_3f9\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_3f9\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_3f9\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_3f9\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_3f9\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}StartSort numsInitialize left = 0, sum = 0Expand right pointerAdd nums[right] to sumCalculate required operationsCost k?Remove nums[left] from sumIncrement leftUpdate maximum windowsizeMore elements?Return maximum frequencyYesNoYesNo

# **5. All possible solutions**

## **Solution 1: Brute Force**

**Idea:** Try every possible target element and count how many elements can be converted to it.

For each target:

1. Consider every other element.
2. Calculate how many increments are required.
3. Count how many elements can be converted within `k` operations.
4. Return the maximum count.

We can sort the array first and use the sorted order to consider elements smaller than or equal to the target.

```java
import java.util.Arrays;

class Solution {

    public int maxFrequency(int[] nums, int k) {

        // Sorting allows us to consider only elements <= target.
        Arrays.sort(nums);

        int n = nums.length;
        int answer = 1;

        // Try every element as the target value.
        for (int targetIndex = 0; targetIndex < n; targetIndex++) {

            int operations = k;
            int frequency = 0;

            // Traverse backwards because the closest smaller
            // elements are the cheapest ones to increment.
            for (int i = targetIndex; i >= 0; i--) {

                int cost = nums[targetIndex] - nums[i];

                // If we cannot afford this element, stop.
                // Earlier elements are even smaller and cannot
                // be cheaper to convert.
                if (cost > operations) {
                    break;
                }

                operations -= cost;
                frequency++;
            }

            answer = Math.max(answer, frequency);
        }

        return answer;
    }
}
```

**Complexity:**

- Sorting: `O(n log n)`.
- Nested loops: `O(n²)` worst case.
- Total time: `O(n²)`.
- Auxiliary space: `O(log n)` for sorting implementation stack space (implementation-dependent).

This solution is too slow for `n = 100,000`.

## **Solution 2: Sorting + Prefix Sum + Binary Search**

**Idea:** Instead of checking every possible window size, use binary search to find the largest feasible window.

The key observation is:

If a window of size `x` can be converted into equal elements, then a smaller window size can also be converted.

Therefore, feasibility is monotonic.

For a particular target index `right`, suppose we want a window of size `length`.

Its left boundary is:

\\[ left = right-length+1 \\]

Using prefix sums:

\\[ windowSum = prefix[right+1]-prefix[left] \\]

Required operations:

\\[ cost = nums[right]\times length-windowSum \\]

We binary-search the maximum valid window length.

```java
import java.util.Arrays;

class Solution {

    public int maxFrequency(int[] nums, int k) {

        Arrays.sort(nums);

        int n = nums.length;

        // Prefix sum allows O(1) window-sum queries.
        long[] prefix = new long[n + 1];

        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + nums[i];
        }

        int answer = 1;

        // Try every element as the target.
        for (int right = 0; right < n; right++) {

            int low = 1;
            int high = right + 1;

            // Binary search the maximum valid window size.
            while (low <= high) {

                int length = low + (high - low) / 2;

                int left = right - length + 1;

                long windowSum =
                        prefix[right + 1] - prefix[left];

                long cost =
                        (long) nums[right] * length - windowSum;

                if (cost <= k) {

                    answer = Math.max(answer, length);

                    // Try a larger window.
                    low = length + 1;

                } else {

                    // Try a smaller window.
                    high = length - 1;
                }
            }
        }

        return answer;
    }
}
```

**Complexity:**

- Sorting: `O(n log n)`.
- Prefix sum construction: `O(n)`.
- For each of `n` target elements, binary search takes `O(log n)`.
- Total time: `O(n log n)`.
- Auxiliary space: `O(n)` for prefix sums, excluding sorting stack space.

This is efficient, but we can do better.

## **Solution 3: Optimal — Sorting + Sliding Window**

This is the preferred interview solution.

**Why is sliding window better than binary search?**

In the binary search approach, we independently search for the best window size for every target.

But notice something important:

As `right` moves forward, the optimal `left` boundary never needs to move backward.

We can reuse the previous window instead of searching from scratch.

That is exactly what sliding window does.

```java
import java.util.Arrays;

class Solution {

    public int maxFrequency(int[] nums, int k) {

        // Step 1: Sort the array.
        // This ensures nums[right] is the largest element
        // in every window [left, right].
        Arrays.sort(nums);

        int left = 0;

        // Stores the sum of elements in the current window.
        long windowSum = 0;

        int maxFrequency = 1;

        // Step 2: Expand the window using the right pointer.
        for (int right = 0; right < nums.length; right++) {

            // Include the newly added element.
            windowSum += nums[right];

            /*
             * Target = nums[right]
             *
             * Window size = right - left + 1
             *
             * To make every element equal to nums[right]:
             *
             * Required operations =
             * nums[right] * windowSize - windowSum
             *
             * If required operations > k, the current window
             * is invalid, so shrink it from the left.
             */
            while (
                (long) nums[right] * (right - left + 1)
                        - windowSum > k
            ) {

                // Remove the leftmost element from the window.
                windowSum -= nums[left];

                left++;
            }

            /*
             * At this point, the window is valid.
             *
             * Every element in [left, right] can be converted
             * into nums[right] using at most k operations.
             *
             * Therefore, the window size represents a valid
             * frequency.
             */
            int currentFrequency = right - left + 1;

            maxFrequency = Math.max(
                    maxFrequency,
                    currentFrequency
            );
        }

        return maxFrequency;
    }
}
```

### **Complexity Analysis**

Let `n` be the number of elements.

| Operation               | Time complexity |
| ----------------------- | --------------- |
| Sorting                 | `O(n log n)`    |
| Right pointer traversal | `O(n)`          |
| Left pointer traversal  | `O(n)`          |
| Window cost calculation | `O(1)`          |

**Overall time complexity:**

\\[ \boxed{O(n\log n)} \\]

**Auxiliary space complexity:**

\\[ \boxed{O(\log n)} \\]

The auxiliary space is for the sorting implementation's stack space (implementation-dependent).

The sliding window itself uses `O(1)` additional space.

### **Why is the sliding window O(n)?**

Although there is a nested `while` loop, it does not make the algorithm `O(n²)`.

- `right` moves from `0` to `n - 1` exactly once.
- `left` only moves forward.
- `left` can move at most `n` times.

Therefore, the total number of pointer movements is at most `2n`.

Hence:

\\[ O(n)+O(n)=O(n) \\]

After sorting, the sliding window takes linear time.

# **6. Important edge cases**

| Input                      | Expected output | Explanation                   |
| -------------------------- | --------------- | ----------------------------- |
| `nums = [5], k = 1`        | 1               | Only one element              |
| `nums = [1,2,3], k = 0`    | 1               | Cannot increment anything     |
| `nums = [1,1,1], k = 0`    | 3               | All elements already equal    |
| `nums = [1,2,4], k = 5`    | 3               | All can become 4              |
| `nums = [1,4,8,13], k = 5` | 2               | Maximum frequency is 2        |
| `nums = [3,9,6], k = 2`    | 1               | No two elements can be equal  |
| `nums = [1,1,2,2], k = 0`  | 2               | Two occurrences of each value |

### **Important: Integer overflow**

This is a particularly important interview detail.

Consider:

```java
nums[right] * (right - left + 1)
```

Even though `nums[i]` is an integer, multiplication can overflow an `int`.

Use:

```java
(long) nums[right] * (right - left + 1)
```

Also, use `long` for `windowSum`.

# **7. Interviewer follow-up questions**

### **Q1. Why do we need sorting?**

Because we can only increment elements.

After sorting, every element in a window is less than or equal to its rightmost element.

Therefore, we can use the rightmost element as the target without considering decrement operations.

### **Q2. Why do we always choose&#x20;**`nums[right]`**&#x20;as the target?**

Because it is the largest element in the current sorted window.

Choosing a smaller target would require decrementing larger elements, which is not allowed.

Choosing a larger target would require additional increments without improving the frequency.

Therefore, `nums[right]` is the cheapest valid target for the entire window.

### **Q3. Why do we use a&#x20;**`while`**&#x20;loop instead of an&#x20;**`if`**&#x20;statement?**

Because removing one element might not be sufficient to make the window valid.

We must continue shrinking until:

\\[ nums[right]\times windowSize-windowSum \leq k \\]

### **Q4. Why is the left pointer never moved backwards?**

As the right pointer increases, the target value is non-decreasing.

If a particular window size was too expensive for an earlier target, extending the window with a larger target cannot make that same window cheaper.

Therefore, we only need to move `left` forward.

### **Q5. Can we solve this without sorting?**

Yes. We could use frequency counting because the constraints specify:

```
1 <= nums[i] <= 100000
```

A frequency array can be used to process values in increasing order.

However, sorting is simpler and more general.

### **Q6. Why do we use&#x20;**`long`**&#x20;instead of&#x20;**`int`**?**

Because the product:

\\[ nums[right]\times windowSize \\]

can exceed the maximum value of a Java `int`.

Using `long` prevents overflow in the cost calculation.

### **Q7. Can we use a HashMap to solve this?**

A HashMap alone does not provide the ordering needed to efficiently identify the best target and its smaller candidates.

We would still need an ordering mechanism, such as sorting the distinct values.

# **8. Final interview takeaway**

Remember this mental model:

**Sort → Expand → Calculate cost → Shrink if necessary → Update answer.**

The most important formula is:

\\[ \boxed{cost = target \times windowSize-windowSum} \\]

For this problem:

```java
while ((long) nums[right] * (right - left + 1) - windowSum > k) {
    windowSum -= nums[left++];
}

maxFrequency = Math.max(maxFrequency, right - left + 1);
```

**My recommendation:** In an interview, start with the brute-force idea briefly, explain why sorting creates a natural target, derive the cost formula, and then arrive at the optimal sliding-window solution.

The key skill being tested is recognizing that a seemingly complicated increment operation can be represented by a simple sliding-window cost formula.
