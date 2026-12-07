# **904. Fruit Into Baskets — Sliding Window**

**Difficulty:** Medium\
**Pattern:** Sliding Window + HashMap\
**Optimal Time Complexity:** \\(O(n)\\)\
**Optimal Space Complexity:** \\(O(1)\\) — at most two distinct fruit types.

## **0. Simplifying the Problem**

You are given an integer array where each number represents a fruit type.

You have:

- Exactly two baskets.
- Each basket can store only one distinct fruit type.
- Each basket can hold unlimited fruits.
- You must pick one fruit from every consecutive tree.
- You can start at any index and move only towards the right.

**Your task:** Find the longest contiguous subarray containing at most two distinct numbers.

In other words:

> Find the length of the longest subarray with at most two distinct elements.

For example:

```
fruits = [1, 2, 3, 2, 2]

             ┌─────────┐
             1  2  3  2  2
             └─────────┘
               2  3  2  2

Answer = 4
```

The longest valid subarray is `[2, 3, 2, 2]`.

## **1. Clarifying Questions to Ask the Interviewer**

| Question                                                             | Why clarify?                                                                     |
| -------------------------------------------------------------------- | -------------------------------------------------------------------------------- |
| Can I start from any index?                                          | Determines whether we need to consider every possible starting position.         |
| Must the selected trees be consecutive?                              | Establishes that this is a contiguous subarray problem.                          |
| Can a basket hold unlimited fruits of its assigned type?             | Confirms that only distinct fruit types matter, not their frequencies.           |
| Can the input array be empty?                                        | Determines whether empty-input handling is required. Constraints say no.         |
| Should I return the maximum number of fruits or the actual subarray? | Determines whether we only track the maximum length or also preserve boundaries. |

**Important observation:** We need at most two distinct fruit types, not exactly two.

For example:

```
[1, 1, 1, 1]
```

This is valid because using only one basket is perfectly fine.

## **2. Core Intuition — Sliding Window**

Think of maintaining a window:

```
[left ... right]
```

The window represents the consecutive trees from which we are currently collecting fruits.

Our invariant is:

**The current window must contain at most two distinct fruit types.**

We use two pointers:

- `left`: beginning of the window.
- `right`: end of the window.

We expand the window by moving `right`.

Whenever we encounter a new fruit type:

- If there are at most two distinct types, everything is valid.
- If there are three distinct types, move `left` forward until only two distinct types remain.

At every valid window, update the maximum length.

### **Visual walkthrough**

Consider:

```
fruits = [1, 2, 3, 2, 2]
```

Initially:

```
left = 0
right = 0
```

**Step 1: Include fruit 1**

```
[1]
```

Distinct types = `{1}`

Valid. Maximum = 1.

**Step 2: Include fruit 2**

```
[1, 2]
```

Distinct types = `{1, 2}`

Valid. Maximum = 2.

**Step 3: Include fruit 3**

```
[1, 2, 3]
```

Distinct types = `{1, 2, 3}`

Invalid! We have three distinct fruit types.

Move `left` forward until only two distinct types remain.

```
[1, 2, 3]
    ↑
   left
```

Remove fruit `1`.

Now:

```
[2, 3]
```

Valid. Maximum = 2.

**Step 4: Include fruit 2**

```
[2, 3, 2]
```

Valid. Maximum = 3.

**Step 5: Include fruit 2**

```
[2, 3, 2, 2]
```

Valid. Maximum = 4.

Final answer:

```
4
```

### **Mermaid visualization**

\#chatgpt-mermaid-\_r_2np\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_2np\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_2np\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_2np\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_2np\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_2np\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_2np\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_2np\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_2np\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_2np\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2np\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2np\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_2np\_ p{margin:0;}#chatgpt-mermaid-\_r_2np\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_2np\_ .label text,#chatgpt-mermaid-\_r_2np\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ .node rect,#chatgpt-mermaid-\_r_2np\_ .node circle,#chatgpt-mermaid-\_r_2np\_ .node ellipse,#chatgpt-mermaid-\_r_2np\_ .node polygon,#chatgpt-mermaid-\_r_2np\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .rough-node .label text,#chatgpt-mermaid-\_r_2np\_ .node .label text,#chatgpt-mermaid-\_r_2np\_ .image-shape .label,#chatgpt-mermaid-\_r_2np\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_2np\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .rough-node .label,#chatgpt-mermaid-\_r_2np\_ .node .label,#chatgpt-mermaid-\_r_2np\_ .image-shape .label,#chatgpt-mermaid-\_r_2np\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_2np\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_2np\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2np\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2np\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_2np\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_2np\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_2np\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_2np\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_2np\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_2np\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_2np\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_2np\_ .icon-shape,#chatgpt-mermaid-\_r_2np\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_2np\_ .icon-shape p,#chatgpt-mermaid-\_r_2np\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_2np\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_2np\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_2np\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_2np\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_2np\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_2np\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_2np\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_2np\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_2np\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2np\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_2np\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_2np\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_2np\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_2np\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_2np\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_2np\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .node rect,#chatgpt-mermaid-\_r_2np\_ .node circle,#chatgpt-mermaid-\_r_2np\_ .node ellipse,#chatgpt-mermaid-\_r_2np\_ .node polygon,#chatgpt-mermaid-\_r_2np\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_2np\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_2np\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_2np\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_2np\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_2np\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Expand window: move rightAdd fruits[right] to frequencymapDistinct types 2?Remove fruits[left]Move left forwardUpdate maximum windowlengthMore elements?Return maximumYesNoYesNo

# **3. All Possible Solutions**

## **Approach 1: Brute Force — Generate Every Subarray**

### **Idea**

Consider every possible starting index.

For each starting index:

1. Extend the subarray towards the right.
2. Maintain the distinct fruit types.
3. If distinct types exceed two, stop extending.
4. Otherwise, update the maximum length.

### **Java 24 Solution**

```java
import java.util.*;

class Solution {

    public int totalFruit(int[] fruits) {

        int n = fruits.length;
        int maxLength = 0;

        // Try every possible starting position.
        for (int left = 0; left < n; left++) {

            // Stores the distinct fruit types in the current subarray.
            Set<Integer> types = new HashSet<>();

            // Extend the subarray towards the right.
            for (int right = left; right < n; right++) {

                types.add(fruits[right]);

                // We cannot use more than two baskets.
                // Therefore, this subarray is invalid.
                if (types.size() > 2) {
                    break;
                }

                // Current subarray is valid.
                maxLength = Math.max(
                    maxLength,
                    right - left + 1
                );
            }
        }

        return maxLength;
    }
}
```

### **Complexity Analysis**

- **Time:** \\(O(n^2)\\) expected.
  - Outer loop executes \\(n\\) times.
  - Inner loop can execute up to \\(n\\) times.
  - HashSet insertion takes \\(O(1)\\) expected time.
- **Space:** \\(O(1)\\).
  - The HashSet can contain at most three elements because we stop immediately after detecting the third distinct type.

**Problem:** For \\(n = 10^5\\), quadratic complexity is too slow.

We need a better approach.

## **Approach 2: Sliding Window + HashMap**

This is the standard optimal solution.

### **Idea**

Instead of generating every possible subarray independently, reuse the previous window.

Maintain a frequency map:

```
fruit type -> frequency inside current window
```

For example:

```
fruits = [1, 2, 1, 2]

frequency = {
    1: 2,
    2: 2
}
```

When expanding the window, increment the frequency.

When shrinking the window, decrement the frequency.

**Important:** When a fruit's frequency becomes zero, remove that fruit type from the map.

Otherwise, the map would incorrectly count a fruit type that is no longer inside the window.

### **Java 24 Solution**

```java
import java.util.*;

class Solution {

    public int totalFruit(int[] fruits) {

        // Maps each fruit type to its frequency inside the window.
        Map<Integer, Integer> frequency = new HashMap<>();

        int left = 0;
        int maxLength = 0;

        // Expand the window one element at a time.
        for (int right = 0; right < fruits.length; right++) {

            // Include the current fruit in the window.
            frequency.merge(fruits[right], 1, Integer::sum);

            // If we have more than two distinct fruit types,
            // shrink the window from the left.
            while (frequency.size() > 2) {

                int fruit = fruits[left];

                // Remove one occurrence of the leftmost fruit.
                frequency.merge(fruit, -1, Integer::sum);

                // Remove the fruit type completely when its
                // frequency becomes zero.
                if (frequency.get(fruit) == 0) {
                    frequency.remove(fruit);
                }

                left++;
            }

            // At this point, the window contains at most
            // two distinct fruit types.
            maxLength = Math.max(
                maxLength,
                right - left + 1
            );
        }

        return maxLength;
    }
}
```

### **Complexity Analysis**

**Time Complexity:&#x20;**\\(O(n)\\)

Why?

- The `right` pointer moves from index `0` to `n - 1`: exactly \\(n\\) movements.
- The `left` pointer also moves only forward.
- Across the entire algorithm, `left` moves at most \\(n\\) times.
- HashMap operations (`merge`, `get`, `remove`) take \\(O(1)\\) expected time.

Therefore:

\\[ O(n+n)=O(2n)=O(n) \\]

**Space Complexity:&#x20;**\\(O(1)\\)

- The HashMap contains at most three distinct fruit types temporarily.
- Once the window becomes valid again, it contains at most two.
- Therefore, auxiliary space is constant.

### **Why is this optimal?**

Every element must potentially be examined to determine the maximum window.

Therefore, we have a lower bound of:

\\[ \Omega(n) \\]

Our algorithm achieves \\(O(n)\\).

Hence, the solution is asymptotically optimal.

## **Approach 3: Sliding Window Without HashMap (Most Interesting)**

This is a useful interview optimization.

Notice something important:

We only need to track **two distinct fruit types**.

Instead of using a HashMap, we can explicitly maintain:

- `firstType`: First fruit type.
- `secondType`: Second fruit type.
- `secondCount`: Number of consecutive occurrences of the second type at the end of the window.
- `currentLength`: Current valid window length.

Why is `secondCount` sufficient?

Consider:

```
[1, 1, 2, 2, 2]
```

Suppose we encounter a third type:

```
[1, 1, 2, 2, 2, 3]
```

We need to remove all the leading `1`s.

After removing them, we can preserve the trailing consecutive sequence of `2`s.

The new window becomes:

```
[2, 2, 2, 3]
```

This is possible because the second fruit type occupies the suffix of the previous window.

### **Java 24 Solution**

```java
class Solution {

    public int totalFruit(int[] fruits) {

        int firstType = -1;
        int secondType = -1;

        // Number of consecutive secondType elements
        // at the end of the current window.
        int secondCount = 0;

        // Length of the current valid window.
        int currentLength = 0;

        int maxLength = 0;

        for (int fruit : fruits) {

            if (fruit == firstType || fruit == secondType) {

                // The fruit already belongs to one of our baskets.
                currentLength++;

            } else {

                // A third fruit type appeared.
                // We can only retain the consecutive suffix
                // containing the previous secondType,
                // followed by the new fruit.
                currentLength = secondCount + 1;

                // The old secondType becomes the new firstType.
                firstType = secondType;
            }

            // Update the consecutive suffix length.
            if (fruit == secondType) {

                secondCount++;

            } else {

                // A different fruit breaks the consecutive
                // sequence of secondType.
                secondCount = 1;
                secondType = fruit;
            }

            maxLength = Math.max(maxLength, currentLength);
        }

        return maxLength;
    }
}
```

### **Complexity Analysis**

**Time:&#x20;**\\(O(n)\\)

- We traverse the array exactly once.
- Each iteration performs a constant number of comparisons and assignments.

**Space:&#x20;**\\(O(1)\\)

- We maintain only four integer variables.
- No additional data structures are required.

### **Understanding the variable transitions**

Consider:

```
fruits = [1, 2, 1, 2, 3]
```

| Fruit | firstType | secondType | secondCount | currentLength |
| ----- | --------- | ---------- | ----------- | ------------- |
| 1     | -1        | 1          | 1           | 1             |
| 2     | 1         | 2          | 1           | 2             |
| 1     | 1         | 2          | 1           | 3             |
| 2     | 1         | 2          | 2           | 4             |
| 3     | 2         | 3          | 1           | 3             |

When `3` arrives, the previous valid window is:

```
[1, 2, 1, 2]
```

The trailing consecutive sequence of the previous second type (`2`) is:

```
[2]
```

Therefore, the new window length is:

```
secondCount + 1 = 2 + 1 = 3
```

Wait: in this example, `secondCount` is 2 because the last two elements are `[1, 2]`? No. The last consecutive sequence of `secondType = 2` is only `[2]` in `[1, 2, 1, 2]` if we look at the suffix. The table's `secondCount` becomes 2 after the last `2` because the previous `1` changed the tracked second type. Let's trace the actual algorithm carefully:

- After `[1,2,1,2]`, `secondType` is `2`, and `secondCount` is `1`.
- When `3` arrives, `currentLength = 1 + 1 = 2`.
- The new valid window is `[2,3]`.

Final maximum remains 4.

# **4. Comparing All Approaches**

| Approach                       | Time         | Auxiliary Space | Notes                                    |
| ------------------------------ | ------------ | --------------- | ---------------------------------------- |
| Brute Force                    | \\(O(n^2)\\) | \\(O(1)\\)      | Try every starting position              |
| Sliding Window + HashMap       | \\(O(n)\\)   | \\(O(1)\\)      | Easiest optimal solution to explain      |
| Sliding Window without HashMap | \\(O(n)\\)   | \\(O(1)\\)      | Optimized for exactly two distinct types |

**My interview recommendation:** Start with brute force to establish the problem, then derive the HashMap sliding window. Present the constant-space approach as an optimization or follow-up.

The HashMap approach is usually the best balance between readability, correctness, and generalizability.

# **5. Edge Cases to Watch Out For**

| Input             | Expected Output | Reason                           |
| ----------------- | --------------- | -------------------------------- |
| `[1]`             | 1               | Single tree                      |
| `[1,1,1,1]`       | 4               | Only one distinct type           |
| `[1,2,1,2]`       | 4               | Exactly two types                |
| `[1,2,3]`         | 2               | Three distinct types             |
| `[1,2,3,2,2]`     | 4               | Best window starts after index 0 |
| `[1,2,3,4,5]`     | 2               | Every adjacent pair is valid     |
| `[0,0,1,1,2,2]`   | 4               | Best window is `[1,1,2,2]`       |
| `[1,2,2,2,3,3,3]` | 6               | Best window is `[2,2,2,3,3,3]`   |

# **6. Interviewer Follow-Up Questions**

### **Q1. What if we are allowed to have K baskets instead of two?**

The exact same sliding window approach works.

Replace:

```java
while (frequency.size() > 2)
```

with:

```java
while (frequency.size() > k)
```

Complete generalized implementation:

```java
import java.util.*;

class Solution {

    public int longestSubarrayWithKDistinct(int[] nums, int k) {

        Map<Integer, Integer> frequency = new HashMap<>();

        int left = 0;
        int maxLength = 0;

        for (int right = 0; right < nums.length; right++) {

            frequency.merge(nums[right], 1, Integer::sum);

            // Maintain at most K distinct elements.
            while (frequency.size() > k) {

                int value = nums[left];

                frequency.merge(value, -1, Integer::sum);

                if (frequency.get(value) == 0) {
                    frequency.remove(value);
                }

                left++;
            }

            maxLength = Math.max(maxLength, right - left + 1);
        }

        return maxLength;
    }
}
```

- Time: \\(O(n)\\) expected.
- Space: \\(O(\min(n,k+1))\\) for the frequency map.

### **Q2. What if we need exactly two distinct fruit types?**

We can modify the answer update condition:

```java
if (frequency.size() == 2) {
    maxLength = Math.max(maxLength, right - left + 1);
}
```

The window maintenance remains unchanged.

### **Q3. What if we need to return the actual subarray instead of its length?**

Track the starting index whenever we discover a larger window.

```java
if (right - left + 1 > maxLength) {
    maxLength = right - left + 1;
    start = left;
}
```

Then return:

```java
return Arrays.copyOfRange(fruits, start, start + maxLength);
```

### **Q4. Why do we use&#x20;**`while`**&#x20;instead of&#x20;**`if`**&#x20;when shrinking the window?**

Because removing one element might not be sufficient to make the window valid.

For example:

```
[1, 2, 3, 4]
```

When `4` arrives, we have four distinct types.

We must keep shrinking until only two distinct types remain.

A `while` loop guarantees that the window invariant is restored before updating the answer.

### **Q5. Why can we safely move the left pointer forward without moving it backward?**

Because expanding the right boundary never makes an invalid window valid by itself.

Once an element is excluded from the left side, it never needs to be reconsidered as part of a future window starting at an earlier index.

The sliding window exploits this monotonic movement to achieve linear time.

### **Q6. Why is the HashMap space complexity O(1), even though we use a HashMap?**

Because the number of distinct elements is bounded.

The map can temporarily contain three types when a new fruit is inserted, but the shrinking loop restores it to at most two.

Thus, the maximum number of map entries is three, independent of input size.

## **7. Final Interview Takeaway**

Remember this general sliding window pattern:

```java
for (int right = 0; right < n; right++) {

    // 1. Expand the window.
    add(nums[right]);

    // 2. Restore the window condition.
    while (windowIsInvalid()) {
        remove(nums[left]);
        left++;
    }

    // 3. Update the answer.
    answer = Math.max(answer, right - left + 1);
}
```

For Fruit Into Baskets:

- Window condition: At most two distinct elements.
- Data structure: HashMap for frequencies.
- Expand: Move `right`.
- Shrink: Move `left` while distinct types exceed two.
- Answer: Maximum window length.

**The key insight:** Whenever a problem asks for the longest contiguous subarray satisfying a condition that can be maintained while expanding and shrinking boundaries, consider the variable-size sliding window pattern.
