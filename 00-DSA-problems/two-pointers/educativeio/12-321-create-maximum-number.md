# **321. Create Maximum Number — Hard**

**Pattern: Greedy + Monotonic Stack + Two Pointers + Lexicographical Comparison**

This is a classic hard problem because it combines three independent algorithmic problems:

1. **Subsequence selection:** Choose the maximum possible subsequence of a particular length from an array.
2. **Merging:** Merge two selected subsequences while preserving their relative order.
3. **Optimal partitioning:** Decide how many digits to select from each array.

The key insight is:

> Don't try to construct the answer directly. Enumerate how many digits to take from each array, independently construct the best subsequences, and then optimally merge them.

This decomposition makes the problem manageable.

## **0. Simplify the problem statement**

You have two arrays containing digits:

```
nums1 = [3, 4, 6, 5]
nums2 = [9, 1, 2, 5, 8, 3]
k = 5
```

You need to construct an array containing exactly `5` digits.

There are three important rules:

1. You can pick digits from either array.
2. The relative order of selected digits from the same array must remain unchanged.
3. Among all valid arrays of length `k`, return the lexicographically largest one.

**What does lexicographically largest mean?**

Compare two arrays from left to right.

At the first position where they differ, the array with the larger digit wins.

For example:

```
[9, 8, 6, 5, 3]
[9, 7, 9, 8, 5]
```

The first digits are equal (`9`).

The second digits differ:

```
8 > 7
```

Therefore:

```
[9, 8, 6, 5, 3] is larger.
```

Notice that we don't care whether the second array has a larger sum. We care about the earliest differing digit.

### **What makes this problem difficult?**

Suppose we select:

```
nums1: [6, 5]
nums2: [9, 8, 3]
```

We still need to decide how to interleave them.

Possible merges include:

```
[9, 8, 6, 5, 3]
[9, 6, 8, 5, 3]
[6, 9, 8, 5, 3]
```

All preserve the internal order of both arrays, but only one is optimal.

We need to solve this merging problem correctly.

## **1. Clarifying questions to ask the interviewer**

| Question                                                         | Why clarify?                                                                |
| ---------------------------------------------------------------- | --------------------------------------------------------------------------- |
| Can we select zero digits from either array?                     | Yes, potentially. One array may contribute all `k` digits.                  |
| Must the selected digits preserve their original relative order? | Yes. This determines that we need subsequences, not arbitrary combinations. |
| Are the values always between 0 and 9?                           | Yes. This confirms we are working with decimal digits.                      |
| Can `k` equal `m + n`?                                           | Yes. In that case, every digit must be selected.                            |
| What does maximum mean: numerical or lexicographical?            | We need lexicographical comparison of equal-length digit arrays.            |
| Can the input arrays be modified?                                | Useful to clarify whether we should work on copies.                         |

The constraints are:

- `1 <= m, n <= 500`
- `1 <= k <= m + n`
- Every digit is between `0` and `9`.

These constraints make an \\(O(k(m+n)^2)\\) solution potentially acceptable, depending on implementation, but we can do better in practice with linear-time subsequence extraction and merging.

## **2. Core intuition — Break the problem into three smaller problems**

Think of the problem as three independent decisions.

### **Decision 1: How many digits should come from each array?**

Suppose:

```
nums1 = [3, 4, 6, 5]       length = 4
nums2 = [9, 1, 2, 5, 8, 3] length = 6

k = 5
```

We must select exactly five digits.

Possible distributions:

| From nums1 | From nums2 | Total |
| ---------- | ---------- | ----- |
| 0          | 5          | 5     |
| 1          | 4          | 5     |
| 2          | 3          | 5     |
| 3          | 2          | 5     |
| 4          | 1          | 5     |

We cannot take more digits than an array contains.

Therefore, the valid range for the number selected from `nums1` is:

\\[ \max(0,k-n) \leq x \leq \min(k,m) \\]

Where:

- `x` = number of digits selected from `nums1`.
- `k - x` = number of digits selected from `nums2`.

**Important:** We must examine every valid distribution because the optimal answer might use more digits from either array.

### **Decision 2: What is the maximum subsequence of a given length?**

Suppose:

```
nums = [3, 4, 6, 5]
```

We need to select three digits.

Possible subsequences include:

```
[3, 4, 6]
[3, 4, 5]
[3, 6, 5]
[4, 6, 5]
```

The maximum subsequence is:

```
[4, 6, 5]
```

Why?

We want larger digits as early as possible.

This is exactly the problem solved by a **monotonic decreasing stack with greedy deletion**.

### **Decision 3: How do we merge two maximum subsequences?**

Suppose we have:

```
A = [6, 5]
B = [9, 8, 3]
```

We need to merge them without changing the relative order inside either array.

The correct greedy strategy is:

- Compare the remaining suffixes of both arrays.
- Select the digit from the lexicographically larger suffix.
- Advance the pointer in that array.
- Repeat until all digits are consumed.

Why compare entire suffixes instead of just the current digits?

Consider:

```
A = [6, 7]
B = [6, 0]
```

Both current digits are `6`.

If we compare only the current digits, we cannot decide.

But:

```
A remaining suffix = [6, 7]
B remaining suffix = [6, 0]

[6, 7] > [6, 0]
```

Therefore, we should take from `A`.

This is one of the most important details in this problem.

## **3. Visualize the complete algorithm**

\#chatgpt-mermaid-\_r_99t\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_99t\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_99t\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_99t\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_99t\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_99t\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_99t\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_99t\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_99t\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_99t\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_99t\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_99t\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_99t\_ p{margin:0;}#chatgpt-mermaid-\_r_99t\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_99t\_ .label text,#chatgpt-mermaid-\_r_99t\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ .node rect,#chatgpt-mermaid-\_r_99t\_ .node circle,#chatgpt-mermaid-\_r_99t\_ .node ellipse,#chatgpt-mermaid-\_r_99t\_ .node polygon,#chatgpt-mermaid-\_r_99t\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .rough-node .label text,#chatgpt-mermaid-\_r_99t\_ .node .label text,#chatgpt-mermaid-\_r_99t\_ .image-shape .label,#chatgpt-mermaid-\_r_99t\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_99t\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .rough-node .label,#chatgpt-mermaid-\_r_99t\_ .node .label,#chatgpt-mermaid-\_r_99t\_ .image-shape .label,#chatgpt-mermaid-\_r_99t\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_99t\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_99t\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_99t\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_99t\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_99t\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_99t\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_99t\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_99t\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_99t\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_99t\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_99t\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_99t\_ .icon-shape,#chatgpt-mermaid-\_r_99t\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_99t\_ .icon-shape p,#chatgpt-mermaid-\_r_99t\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_99t\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_99t\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_99t\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_99t\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_99t\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_99t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_99t\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_99t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_99t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_99t\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_99t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_99t\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_99t\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_99t\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_99t\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_99t\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .node rect,#chatgpt-mermaid-\_r_99t\_ .node circle,#chatgpt-mermaid-\_r_99t\_ .node ellipse,#chatgpt-mermaid-\_r_99t\_ .node polygon,#chatgpt-mermaid-\_r_99t\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_99t\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_99t\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_99t\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_99t\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_99t\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Input: nums1, nums2, kEnumerate valid split xSelect x maximum digitsfrom nums1Select k-x maximum digitsfrom nums2Merge both subsequencesCompare merged result withbest answerMore splits?Return maximum answerYesNo

Let's understand each component deeply before combining them.

## **4. Solution 1: Brute force — Enumerate everything**

The most straightforward approach is to generate every valid possibility.

For each valid distribution:

1. Generate every subsequence of the required length from `nums1`.
2. Generate every subsequence of the required length from `nums2`.
3. Generate every possible order-preserving interleaving of those two subsequences.
4. Compare every generated result and retain the largest.

For example:

```
A = [6, 5]
B = [9, 8]
```

All possible order-preserving merges:

```
[6, 5, 9, 8]
[6, 9, 5, 8]
[6, 9, 8, 5]
[9, 6, 5, 8]
[9, 6, 8, 5]
[9, 8, 6, 5]
```

The maximum is:

```
[9, 8, 6, 5]
```

### **Java 24 implementation**

```

import java.util.*;

class BruteForceSolution {

    public int[] maxNumber(int[] nums1, int[] nums2, int k) {

        int[] best = new int[k];

        // A boolean is used because the initial zero-filled array
        // is not necessarily a valid candidate.
        boolean[] found = {false};

        int m = nums1.length;
        int n = nums2.length;

        // Enumerate every valid distribution of k digits.
        for (int take1 = Math.max(0, k - n);
             take1 <= Math.min(k, m);
             take1++) {

            int take2 = k - take1;

            // Generate every subsequence of the required lengths.
            List<int[]> subsequences1 =
                    generateSubsequences(nums1, take1);

            List<int[]> subsequences2 =
                    generateSubsequences(nums2, take2);

            // Try every pair of subsequences.
            for (int[] a : subsequences1) {
                for (int[] b : subsequences2) {

                    // Generate every valid interleaving.
                    generateAllMerges(
                            a, 0,
                            b, 0,
                            new int[k], 0,
                            best, found
                    );
                }
            }
        }

        return best;
    }

    private List<int[]> generateSubsequences(
            int[] nums, int length) {

        List<int[]> result = new ArrayList<>();

        generateSubsequences(
                nums, 0,
                new int[length], 0,
                result
        );

        return result;
    }

    private void generateSubsequences(
            int[] nums,
            int index,
            int[] current,
            int size,
            List<int[]> result) {

        // We have selected the required number of digits.
        if (size == current.length) {
            result.add(current.clone());
            return;
        }

        // Not enough elements remain to complete the subsequence.
        if (nums.length - index < current.length - size) {
            return;
        }

        for (int i = index; i < nums.length; i++) {

            current[size] = nums[i];

            generateSubsequences(
                    nums, i + 1,
                    current, size + 1,
                    result
            );
        }
    }

    private void generateAllMerges(
            int[] a, int i,
            int[] b, int j,
            int[] current, int position,
            int[] best,
            boolean[] found) {

        // All k digits have been selected.
        if (position == current.length) {

            if (!found[0] || compare(current, best) > 0) {
                System.arraycopy(
                        current, 0,
                        best, 0,
                        current.length
                );

                found[0] = true;
            }

            return;
        }

        // We can take the next digit from array A.
        if (i < a.length) {
            current[position] = a[i];

            generateAllMerges(
                    a, i + 1,
                    b, j,
                    current, position + 1,
                    best, found
            );
        }

        // We can also take the next digit from array B.
        if (j < b.length) {
            current[position] = b[j];

            generateAllMerges(
                    a, i,
                    b, j + 1,
                    current, position + 1,
                    best, found
            );
        }
    }

    private int compare(int[] a, int[] b) {

        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) {
                return Integer.compare(a[i], b[i]);
            }
        }

        return 0;
    }
}

```

**Complexity analysis**

Let:

- \\(m\\) = length of `nums1`.
- \\(n\\) = length of `nums2`.
- \\(k\\) = required output length.

The number of subsequences of length `x` from an array of length `m` is:

\\[ \binom{m}{x} \\]

For each pair of subsequences, the number of valid interleavings is:

\\[ \binom{k}{x} \\]

Consequently, this approach has combinatorial/exponential growth.

- **Time:** Exponential in the input sizes.
- **Space:** Exponential in the worst case because we store all generated subsequences, plus \\(O(k)\\) recursion depth and temporary arrays.

This approach is useful for understanding the search space, but it is completely impractical for the given constraints.

## **5. Solution 2: Greedy subsequence selection + greedy merging**

Now let's eliminate the unnecessary exploration.

Instead of generating every subsequence, we directly generate the maximum subsequence of a given length.

Instead of generating every merge, we directly choose the lexicographically better remaining suffix.

These are the two optimizations that make the problem efficient.

### **Part A: Find the maximum subsequence using a monotonic stack**

Suppose:

```
nums = [3, 4, 6, 5]
k = 3
```

We must remove:

\\[ remove = 4-3=1 \\]

We can remove exactly one digit.

Our objective is to make the earliest possible digit as large as possible.

Consider the following decisions:

**Step 1**

```
Current digit = 3
Stack = []
```

Push `3`.

```
Stack = [3]
```

**Step 2**

```
Current digit = 4
Stack = [3]
```

Since `4 > 3`, keeping `3` would be disadvantageous.

Remove `3` and push `4`.

```
Stack = [4]
```

We have used our one deletion.

**Step 3**

```
Current digit = 6
Stack = [4]
```

No deletions remain.

Push `6`.

```
Stack = [4, 6]
```

**Step 4**

```
Current digit = 5
Stack = [4, 6]
```

Push `5`.

```
Stack = [4, 6, 5]
```

Final result:

```
[4, 6, 5]
```

### **Why does this greedy approach work?**

Imagine the stack contains:

```
[3, 5]
```

And the next digit is:

```
8
```

If we have deletions remaining, should we keep `3` or `5`?

No.

The `8` is larger than both, and moving it earlier produces a better lexicographical result.

Therefore, remove smaller preceding digits until:

- The stack is empty, or
- The stack's last digit is greater than or equal to the current digit, or
- We have exhausted our deletion budget.

This maintains a decreasing stack.

### **Java implementation: Maximum subsequence**

```

class MaximumSubsequence {

    public int[] maxSubsequence(int[] nums, int k) {

        int n = nums.length;

        // Number of digits that we are allowed to discard.
        int remove = n - k;

        // The stack stores the selected digits.
        // Its decreasing property helps us maximize
        // the earliest possible digits.
        int[] stack = new int[n];

        int top = -1;

        for (int digit : nums) {

            // If the current digit is larger than the last
            // selected digit, removing the smaller digit
            // improves the lexicographical result.
            //
            // We must also have deletions remaining.
            while (top >= 0
                    && remove > 0
                    && stack[top] < digit) {

                top--;
                remove--;
            }

            // Select the current digit.
            stack[++top] = digit;
        }

        // Copy exactly k selected digits.
        // If deletions remained, they are effectively
        // removed from the end by taking only k digits.
        return java.util.Arrays.copyOf(stack, k);
    }
}

```

**Important edge case:**

```
nums = [9, 8, 7, 6]
k = 2
```

We need to remove two digits.

No incoming digit is larger than the previous digit, so the while loop never executes.

The stack becomes:

```
[9, 8, 7, 6]
```

But we return only the first two digits:

```
[9, 8]
```

This is correct because when the array is already decreasing, removing digits from the end is optimal.

**Complexity:**

- Time: \\(O(n)\\). Each element is pushed once and removed at most once.
- Auxiliary space: \\(O(n)\\) for the stack.
- Output space: \\(O(k)\\).

### **Part B: Merge two subsequences optimally**

Suppose:

```
A = [6, 7]
B = [6, 0]
```

We need to merge them.

A tempting approach is:

```
if (A[i] > B[j]) {
    take A[i];
} else {
    take B[j];
}
```

But what happens when both current digits are equal?

```
A[i] = 6
B[j] = 6
```

Choosing either one based only on the current digit can produce the wrong result.

We must compare the entire remaining suffixes.

**Example**

```
A = [6, 7]
B = [6, 0]
```

Compare:

```
A remaining = [6, 7]
B remaining = [6, 0]
```

First digits are equal.

Compare second digits:

```
7 > 0
```

Therefore:

```
A remaining > B remaining
```

Take `A[0]`.

Now:

```
A remaining = [7]
B remaining = [6, 0]
```

Take `7`.

Then take `6`, followed by `0`.

Final result:

```
[6, 7, 6, 0]
```

### **Why compare suffixes rather than just current digits?**

Because the current digit doesn't contain enough information to decide which array should contribute next.

The future digits break ties.

This is the fundamental mental model:

> When two candidate prefixes are equal, look ahead until you find the first differing digit.

### **What if one suffix is a prefix of another?**

Consider:

```
A = [6, 7]
B = [6]
```

The suffixes are:

```
[6, 7]
[6]
```

They share the first digit, but `B` ends.

The longer suffix is lexicographically larger:

```
[6, 7] > [6]
```

Why?

When all common digits are equal, the longer sequence wins under this problem's merge decision.

This also ensures that the remaining digits from the longer suffix are preferred when necessary.

### **Java implementation: Optimal merge**

```

class MergeSubsequences {

    public int[] merge(int[] a, int[] b) {

        int total = a.length + b.length;

        int[] result = new int[total];

        int i = 0;
        int j = 0;

        for (int position = 0; position < total; position++) {

            // Compare the complete remaining suffixes.
            //
            // Select from A when A's remaining suffix is
            // lexicographically greater than or equal to B's.
            if (greaterOrEqual(a, i, b, j)) {

                result[position] = a[i];
                i++;

            } else {

                result[position] = b[j];
                j++;
            }
        }

        return result;
    }

    private boolean greaterOrEqual(
            int[] a, int i,
            int[] b, int j) {

        // Skip equal digits until we find a difference
        // or one of the suffixes gets exhausted.
        while (i < a.length && j < b.length) {

            if (a[i] != b[j]) {
                return a[i] > b[j];
            }

            i++;
            j++;
        }

        // If B is exhausted, A is at least as large.
        // This also handles the case where both are exhausted.
        //
        // If A is exhausted first, B is larger.
        return i < a.length || j == b.length;
    }
}

```

Notice that `greaterOrEqual()` does not simply compare two digits. It compares entire suffixes.

That distinction is essential for passing difficult test cases.

## **6. Solution 3: Complete optimal interview solution**

Now combine all three components:

1. Enumerate every valid distribution of digits.
2. Extract the maximum subsequence from each array using a monotonic stack.
3. Merge both subsequences using lexicographical suffix comparison.
4. Keep the largest merged result.

### **Step 1: Enumerate valid distributions**

Suppose:

```
nums1.length = 4
nums2.length = 6
k = 5
```

The number of digits selected from `nums1` must satisfy:

\\[ \max(0,k-n) \leq x \leq \min(k,m) \\]

Substituting:

\\[ \max(0,5-6) \leq x \leq \min(5,4) \\]

\\[ 0 \leq x \leq 4 \\]

Therefore, we try:

```
take1 = 0, take2 = 5
take1 = 1, take2 = 4
take1 = 2, take2 = 3
take1 = 3, take2 = 2
take1 = 4, take2 = 1
```

### **Step 2: Find maximum subsequences**

For every distribution, independently extract the best subsequence from each array.

### **Step 3: Merge them**

Use the suffix comparison strategy we discussed.

### **Step 4: Update the answer**

Compare the current merged array with the best answer.

If the current array is lexicographically larger, replace the answer.

### **Complete Java 24 implementation**

This is the implementation I would recommend writing in an interview.

```

import java.util.Arrays;

class Solution {

    public int[] maxNumber(int[] nums1, int[] nums2, int k) {

        int m = nums1.length;
        int n = nums2.length;

        // The final answer must contain exactly k digits.
        int[] best = new int[k];

        // Enumerate every valid number of digits selected
        // from nums1.
        //
        // Minimum:
        // We must take enough digits from nums1 if nums2
        // alone does not contain k digits.
        //
        // Maximum:
        // We cannot take more than k digits or more than
        // the available digits in nums1.
        int minTake1 = Math.max(0, k - n);
        int maxTake1 = Math.min(k, m);

        for (int take1 = minTake1;
             take1 <= maxTake1;
             take1++) {

            int take2 = k - take1;

            // STEP 1:
            // Select the lexicographically maximum subsequence
            // of the required length from each input array.
            int[] subsequence1 =
                    maxSubsequence(nums1, take1);

            int[] subsequence2 =
                    maxSubsequence(nums2, take2);

            // STEP 2:
            // Merge the two maximum subsequences.
            // The merge must preserve the relative order
            // of digits within each subsequence.
            int[] candidate =
                    merge(subsequence1, subsequence2);

            // STEP 3:
            // Retain the lexicographically largest candidate.
            if (greater(candidate, 0, best, 0)) {

                best = candidate;
            }
        }

        return best;
    }

    // -------------------------------------------------------
    // STEP 1: MAXIMUM SUBSEQUENCE
    // -------------------------------------------------------

    private int[] maxSubsequence(int[] nums, int k) {

        int n = nums.length;

        // We must discard exactly n-k digits.
        int remove = n - k;

        // Monotonic decreasing stack.
        int[] stack = new int[n];

        int top = -1;

        for (int digit : nums) {

            // If the incoming digit is greater than the
            // previous selected digit, remove the smaller
            // digit whenever we still have deletion budget.
            //
            // Why?
            // A larger digit appearing earlier produces a
            // lexicographically larger subsequence.
            while (top >= 0
                    && remove > 0
                    && stack[top] < digit) {

                top--;
                remove--;
            }

            // Keep the current digit.
            stack[++top] = digit;
        }

        // If deletions remain, the original sequence was
        // already decreasing in those remaining positions.
        // Removing from the end is optimal.
        //
        // Return exactly k digits.
        return Arrays.copyOf(stack, k);
    }

    // -------------------------------------------------------
    // STEP 2: MERGE TWO MAXIMUM SUBSEQUENCES
    // -------------------------------------------------------

    private int[] merge(int[] a, int[] b) {

        int[] result = new int[a.length + b.length];

        int i = 0;
        int j = 0;

        for (int position = 0;
             position < result.length;
             position++) {

            // Compare remaining suffixes, not just
            // the current digits.
            //
            // Taking from the lexicographically greater
            // suffix gives the optimal next choice.
            if (greater(a, i, b, j)) {

                result[position] = a[i++];

            } else {

                result[position] = b[j++];
            }
        }

        return result;
    }

    // -------------------------------------------------------
    // STEP 3: LEXICOGRAPHICAL COMPARISON
    // -------------------------------------------------------

    private boolean greater(
            int[] a, int i,
            int[] b, int j) {

        // Compare digits until:
        // 1. We encounter different digits.
        // 2. One of the arrays is exhausted.
        while (i < a.length && j < b.length) {

            if (a[i] != b[j]) {
                return a[i] > b[j];
            }

            i++;
            j++;
        }

        // If b is exhausted while a still has digits,
        // a is lexicographically greater.
        //
        // If both are exhausted, the sequences are equal.
        // Returning true handles equality safely.
        //
        // If a is exhausted but b is not, b is greater.
        return i < a.length || j == b.length;
    }
}

```

## **7. Dry run with Example 1**

Input:

```
nums1 = [3, 4, 6, 5]
nums2 = [9, 1, 2, 5, 8, 3]
k = 5
```

Valid distributions:

| Take from nums1 | Take from nums2 |
| --------------- | --------------- |
| 0               | 5               |
| 1               | 4               |
| 2               | 3               |
| 3               | 2               |
| 4               | 1               |

Let's examine the interesting distributions.

### **Distribution 1: Take 2 from nums1 and 3 from nums2**

From `nums1`:

```
[3, 4, 6, 5]
```

Need 2 digits.

Remove 2 digits.

The maximum subsequence is:

```
[6, 5]
```

From `nums2`:

```
[9, 1, 2, 5, 8, 3]
```

Need 3 digits.

Remove 3 digits.

The maximum subsequence is:

```
[9, 8, 3]
```

Now merge:

```
A = [6, 5]
B = [9, 8, 3]
```

Compare suffixes:

| A remaining | B remaining | Decision      |
| ----------- | ----------- | ------------- |
| [6, 5]      | [9, 8, 3]   | Take 9 from B |
| [6, 5]      | [8, 3]      | Take 8 from B |
| [6, 5]      | [3]         | Take 6 from A |
| [5]         | [3]         | Take 5 from A |
| []          | [3]         | Take 3 from B |

Result:

```
[9, 8, 6, 5, 3]
```

### **Distribution 2: Take 3 from nums1 and 2 from nums2**

Maximum subsequences:

```
nums1 -> [4, 6, 5]
nums2 -> [9, 8]
```

Merge:

```
[9, 8, 4, 6, 5]
```

Compare:

```
[9, 8, 6, 5, 3]
[9, 8, 4, 6, 5]
```

The first two digits are equal.

At the third digit:

```
6 > 4
```

Therefore, Distribution 1 wins.

### **Final answer**

```
[9, 8, 6, 5, 3]
```

## **8. Important edge cases**

These are particularly useful interview test cases.

| Case                           | Input                       | Expected output | What it tests                                |
| ------------------------------ | --------------------------- | --------------- | -------------------------------------------- |
| Take everything                | `[6,7]`, `[6,0,4]`, `k=5`   | `[6,7,6,0,4]`   | No deletions                                 |
| Take everything from one array | `[9,1,2]`, `[3,4]`, `k=3`   | `[9,2,3]`       | Zero digits from second array can be optimal |
| Equal current digits           | `[6,7]`, `[6,0]`, `k=4`     | `[6,7,6,0]`     | Compare complete suffixes                    |
| Descending array               | `[9,8,7,6]`, `[1,2]`, `k=2` | `[9,8]`         | Remaining deletions                          |
| Repeated digits                | `[3,3,3]`, `[3,3]`, `k=4`   | `[3,3,3,3]`     | Equal digit handling                         |
| Single digit                   | `[9]`, `[1]`, `k=1`         | `[9]`           | Minimum output size                          |

**One particularly important test:**

```
nums1 = [3, 9]
nums2 = [8, 9]
k = 3
```

Maximum subsequences:

```
A = [9]
B = [8, 9]
```

Merge:

```
[9, 8, 9]
```

Expected output:

```
[9, 8, 9]
```

This demonstrates why selecting the largest available digit globally at each step is insufficient: we must respect the ordering constraints and compare remaining suffixes.

## **9. Time and space complexity**

Let's calculate the complexity carefully.

Let:

- \\(m\\) = length of `nums1`.
- \\(n\\) = length of `nums2`.
- \\(k\\) = required output length.
- \\(S\\) = number of valid distributions, where \\(S \leq k+1\\).

### **A. Maximum subsequence extraction**

For each array:

```
while (top >= 0 && remove > 0 && stack[top] < digit)
```

Every digit is:

- Pushed exactly once.
- Popped at most once.

Therefore:

\\[ O(m+n) \\]

for extracting both subsequences for one distribution.

### **B. Merging**

The result contains exactly `k` digits.

For each output digit, we may compare the remaining suffixes.

A suffix comparison can take \\(O(k)\\) in the worst case.

We perform at most \\(k\\) such comparisons.

Therefore:

\\[ O(k^2) \\]

per distribution.

### **C. Enumerating distributions**

There are at most \\(k+1\\) distributions.

Therefore, total time:

\\[ O((k+1)(m+n+k^2)) \\]

Simplifying:

\\[ \boxed{O(k(m+n)+k^3)} \\]

### **Space complexity**

- Maximum subsequence arrays: \\(O(m+n)\\) allocated in the straightforward implementation, although each selected result has at most \\(k\\) elements.
- Merge result: \\(O(k)\\).
- Best answer: \\(O(k)\\).
- Recursion: \\(O(1)\\), since the solution is iterative.

The auxiliary space excluding input arrays is:

\\[ \boxed{O(m+n+k)} \\]

The implementation can reduce temporary allocations, but this does not change the asymptotic complexity.

### **Complexity summary**

| Component               | Time                          | Space          |
| ----------------------- | ----------------------------- | -------------- |
| Maximum subsequence     | \\(O(m+n)\\)                  | \\(O(m+n)\\)   |
| Merge                   | \\(O(k^2)\\)                  | \\(O(k)\\)     |
| Compare candidates      | \\(O(k)\\)                    | \\(O(1)\\)     |
| Enumerate distributions | At most \\(O(k)\\) iterations | —              |
| **Overall**             | \\(O(k(m+n)+k^3)\\)           | \\(O(m+n+k)\\) |

The important optimization is that we never enumerate all subsequences or all possible merges.

## **10. Interviewer follow-up questions**

### **Q1. Why can't we simply select the largest k digits from both arrays?**

Because we must preserve the relative order of digits within each original array.

Example:

```
nums1 = [3, 9, 1]
```

Selecting the largest two digits gives:

```
[9, 3]
```

But this is invalid because `3` appeared before `9` in the original array.

The valid maximum subsequence is:

```
[9, 1]
```

### **Q2. Why do we enumerate every possible distribution?**

Because the optimal answer does not necessarily use the same number of digits from both arrays.

One distribution might produce the largest first digit, while another might produce a better second digit.

We cannot safely choose the distribution based on array lengths or maximum individual digits.

### **Q3. Why does the monotonic stack remove smaller preceding digits?**

Because a larger digit appearing earlier always improves the lexicographical result, provided we have enough deletion budget to remove the smaller digit.

The greedy stack maintains the largest possible prefix.

### **Q4. Why must we compare suffixes when merging?**

Because equal current digits do not tell us which array should contribute next.

Example:

```
A = [6, 7]
B = [6, 0]
```

Comparing only current digits gives a tie.

Comparing suffixes reveals:

```
[6, 7] > [6, 0]
```

Therefore, choosing from A is optimal.

### **Q5. What happens if both suffixes are identical?**

Either choice produces an equivalent result.

Our implementation chooses from A when the suffixes are equal.

```
return i < a.length || j == b.length;
```

This also correctly handles the situation where one suffix is a prefix of another.

### **Q6. Can we optimize the suffix comparison further?**

Yes.

The current implementation repeatedly scans suffixes. In the worst case, this makes merging \\(O(k^2)\\).

We can preprocess suffix comparisons using techniques such as:

- Longest Common Prefix (LCP).
- Suffix arrays.
- Ranking suffixes.

This can reduce the cost of repeated suffix comparisons, although the implementation becomes considerably more complicated.

For this problem's constraints, the standard greedy implementation is the practical interview solution.

### **Q7. Why is the algorithm greedy but still globally optimal?**

Because we don't make one global greedy decision across both original arrays.

Instead, we divide the problem:

1. Enumerate every possible distribution.
2. Greedily find the optimal subsequence for each distribution.
3. Greedily merge those subsequences using lexicographical suffix comparison.
4. Compare every distribution's final result.

We explore all possible distributions while avoiding exponential exploration inside each distribution.

## **11. The mental model to remember permanently**

This problem is really three LeetCode patterns combined.

| Problem requirement                           | Pattern to remember               |
| --------------------------------------------- | --------------------------------- |
| Select maximum digits while preserving order  | Monotonic decreasing stack        |
| Combine two selected sequences                | Greedy merge                      |
| Resolve equal current digits                  | Lexicographical suffix comparison |
| Decide how many digits each array contributes | Enumerate valid partitions        |
| Select the globally best result               | Lexicographical comparison        |

Remember this simple sequence:

```
PARTITION → PICK → MERGE → COMPARE
```

Or visualize it as:

```
                  nums1       nums2
                    |           |
                    v           v
              Maximum Subsequence
                    |           |
                    v           v
                 [6, 5]      [9, 8, 3]
                    \           /
                     \         /
                      v       v
                    Greedy Merge
                         |
                         v
                 [9, 8, 6, 5, 3]
                         |
                         v
                  Compare with best
                         |
                         v
                   Update answer
```

**My recommendation for interviews:** Master the three helper methods independently before attempting the complete solution:

1. `maxSubsequence()` — monotonic stack.
2. `greater()` — lexicographical suffix comparison.
3. `merge()` — greedy merging.

Once these three methods are clear, the main method is simply enumerating valid distributions and keeping the best candidate.

The most important trap to remember is: **When merging, never compare only the current digits. Compare the entire remaining suffixes.**
