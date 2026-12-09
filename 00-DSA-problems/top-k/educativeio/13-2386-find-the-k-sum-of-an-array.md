# **2386. Find the K-Sum of an Array**

**Difficulty:** Hard\
**Pattern:** Greedy + Sorting + Max Heap (PriorityQueue)\
**Key technique:** Transform the problem into finding the K-th smallest subset sum of absolute values.

## **0. Understand the problem**

We are given an integer array containing positive and negative numbers.

We need to:

- Choose any subsequence (including the empty subsequence).
- Calculate its sum.
- Consider all possible subsequence sums, including duplicates.
- Return the K-th largest sum.

For an array of size `n`, there are \\(2^n\\) possible subsequences.

Obviously, generating all subsequences is too expensive when `n` can be as large as \\(10^5\\).

### **Example**

```
nums = [2, 4, -2]
k = 5
```

All possible subsequence sums:

| Subsequence | Sum |
| ----------- | --- |
| []          | 0   |
| [2]         | 2   |
| [4]         | 4   |
| [-2]        | -2  |
| [2, 4]      | 6   |
| [2, -2]     | 0   |
| [4, -2]     | 2   |
| [2, 4, -2]  | 4   |

Sorted in descending order:

```
6, 4, 4, 2, 2, 0, 0, -2
```

The 5th largest sum is `2`.

## **1. Clarifying questions to ask the interviewer**

Before coding, clarify:

1. **Are duplicate subsequence sums counted separately?**

   Yes. The problem explicitly says the K-th largest sum is not necessarily distinct. This matters because we cannot simply store unique sums in a Set.
2. **Is the empty subsequence allowed?**

   Yes. Its sum is zero. This is important because zero is always a valid subsequence sum.
3. **Can the array contain negative numbers and zeros?**

   Yes. We need to handle all three types.
4. **What are the constraints on K?**

   \\(1 \leq k \leq \min(2000, 2^n)\\).

   This is a major clue: we only need to generate the first K largest sums, not all \\(2^n\\) sums.
5. **Can the answer exceed the Java&#x20;**`int`**&#x20;range?**

   Yes. Since there can be up to \\(10^5\\) elements, each with absolute value up to \\(10^9\\), we must use `long`.

## **2. Core intuition: Transform the problem**

This is the most important part of the problem.

Instead of directly generating the K-th largest subsequence sum, we transform the problem into generating the K-th smallest subset sum of absolute values.

### **Step 1: Find the maximum possible subsequence sum**

Think about each element independently.

- If an element is positive, including it increases the sum.
- If an element is negative, excluding it avoids decreasing the sum.
- If an element is zero, either choice has no impact.

Therefore, the maximum possible subsequence sum is:

\\[ maxSum = \sum\_{nums[i] > 0} nums[i] \\]

For example:

```
nums = [2, 4, -2]

Maximum sum = 2 + 4 = 6
```

The subsequence responsible for this sum is:

```
[2, 4]
```

### **Step 2: Represent every other subsequence sum as a deduction**

Starting with the maximum sum, we can generate every other subsequence sum by removing some positive elements or adding some negative elements.

Both operations reduce the maximum sum.

Consider:

```
nums = [2, 4, -2]

Maximum sum = 6
```

To obtain another subsequence sum:

- Excluding `2` reduces the sum by `2`.
- Excluding `4` reduces the sum by `4`.
- Including `-2` reduces the sum by `2`.

Notice something interesting:

Every operation reduces the maximum sum by the absolute value of an element.

Therefore, define:

```
absNums = [2, 4, 2]
```

Every subsequence sum of the original array can be represented as:

\\[ originalSum = maxSum - deduction \\]

Where `deduction` is a subset sum of `absNums`.

**This is the key mathematical transformation.**

Since subtracting a larger number produces a smaller result:

- Largest original sum = smallest deduction.
- Second-largest original sum = second-smallest deduction.
- K-th largest original sum = K-th smallest deduction.

Thus:

\\[ \boxed{Answer = maxSum - KthSmallestSubsetSum(absNums)} \\]

### **Step 3: Example of the transformation**

Original array:

```
nums = [2, 4, -2]
```

Maximum subsequence sum:

```
maxSum = 6
```

Absolute values, sorted:

```
absNums = [2, 2, 4]
```

All subset sums of `absNums`:

```
0, 2, 2, 4, 4, 6, 6, 8
```

Now subtract each from `maxSum`:

```
6 - 0 = 6
6 - 2 = 4
6 - 2 = 4
6 - 4 = 2
6 - 4 = 2
6 - 6 = 0
6 - 6 = 0
6 - 8 = -2
```

We get:

```
Original sums: 6, 4, 4, 2, 2, 0, 0, -2
```

Exactly what we wanted!

### **Step 4: How do we find the K-th smallest subset sum efficiently?**

We could generate all subset sums of `absNums`, but that would still take exponential time.

Instead, use a **Min Heap** to generate subset sums in increasing order.

First, sort the absolute values:

```
a = [2, 2, 4]
```

The smallest subset sums begin with:

```
0
2
2
4
4
6
6
8
```

We already know the first smallest subset sum is `0` (the empty subset).

We need to generate the remaining sums in increasing order.

**Important observation:** We don't need to generate every subset. We only generate the next smallest candidates using a heap.

### **Step 5: The two heap transitions**

Represent a heap state as:

```
record State(long sum, int index) {}
```

Here:

- `sum` = current subset sum.
- `index` = index of the last selected element.

Initially:

```
Heap = [(2, 0)]
```

This represents the subset `{2}`.

When we remove a state `(sum, i)`, we generate two possible next states.

**Transition 1: Add the next element**

\\[ newSum = sum + a[i+1] \\]

This means we add the next element to the existing subset.

**Transition 2: Replace the last selected element**

\\[ newSum = sum - a[i] + a[i+1] \\]

This means we remove the previously selected element and replace it with the next element.

Why do we need both transitions?

Because we want to enumerate all possible subsets without explicitly generating every combination.

Let's walk through the example.

Initially:

```
a = [2, 2, 4]

Heap:
(2, 0)
```

Pop `(2, 0)`.

Generate:

```
Transition 1:
2 + 2 = 4

Transition 2:
2 - 2 + 2 = 2
```

Heap:

```
(2, 1)
(4, 1)
```

Pop `(2, 1)`.

Generate:

```
Transition 1:
2 + 4 = 6

Transition 2:
2 - 2 + 4 = 4
```

Heap:

```
(4, 1)
(4, 2)
(6, 2)
```

Notice that duplicate sums are preserved. This is necessary because the problem counts duplicate subsequence sums separately.

### **Visualize the subset generation**

\#chatgpt-mermaid-\_r_jcp\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_jcp\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_jcp\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_jcp\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_jcp\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_jcp\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_jcp\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_jcp\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_jcp\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_jcp\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_jcp\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_jcp\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_jcp\_ p{margin:0;}#chatgpt-mermaid-\_r_jcp\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_jcp\_ .label text,#chatgpt-mermaid-\_r_jcp\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ .node rect,#chatgpt-mermaid-\_r_jcp\_ .node circle,#chatgpt-mermaid-\_r_jcp\_ .node ellipse,#chatgpt-mermaid-\_r_jcp\_ .node polygon,#chatgpt-mermaid-\_r_jcp\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .rough-node .label text,#chatgpt-mermaid-\_r_jcp\_ .node .label text,#chatgpt-mermaid-\_r_jcp\_ .image-shape .label,#chatgpt-mermaid-\_r_jcp\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_jcp\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .rough-node .label,#chatgpt-mermaid-\_r_jcp\_ .node .label,#chatgpt-mermaid-\_r_jcp\_ .image-shape .label,#chatgpt-mermaid-\_r_jcp\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_jcp\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_jcp\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_jcp\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_jcp\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_jcp\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_jcp\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_jcp\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_jcp\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_jcp\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_jcp\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_jcp\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_jcp\_ .icon-shape,#chatgpt-mermaid-\_r_jcp\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_jcp\_ .icon-shape p,#chatgpt-mermaid-\_r_jcp\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_jcp\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_jcp\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_jcp\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_jcp\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_jcp\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_jcp\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_jcp\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_jcp\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_jcp\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_jcp\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_jcp\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_jcp\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_jcp\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_jcp\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_jcp\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_jcp\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .node rect,#chatgpt-mermaid-\_r_jcp\_ .node circle,#chatgpt-mermaid-\_r_jcp\_ .node ellipse,#chatgpt-mermaid-\_r_jcp\_ .node polygon,#chatgpt-mermaid-\_r_jcp\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_jcp\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_jcp\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_jcp\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_jcp\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_jcp\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Empty subset: 0Subset {2}: 2Subset {2,2}: 4Subset {2}: 2 (alternativeoccurrence)Generate next candidatesGenerate next candidates

The heap guarantees that the smallest available candidate is always processed first.

**One subtle but important point:** The empty subset is not inserted into the heap. We account for it separately as the first smallest subset sum.

## **3. All solutions**

### **Approach 1: Brute force — Generate every subsequence**

**Idea:** Generate all \\(2^n\\) subsequence sums, sort them in descending order, and return the K-th element.

```java

import java.util.*;

class Solution {

    public long kSumBruteForce(int[] nums, int k) {

        // Every element has two choices: include it or exclude it.
        // Therefore, there are exactly 2^n subsequences.
        //
        // We store every sum because duplicate sums must be counted
        // separately. A Set would produce an incorrect answer.
        //
        // This implementation is intended only for small arrays.

        List<Long> sums = new ArrayList<>();

        // Generate all possible subsequence sums recursively.
        generate(nums, 0, 0L, sums);

        // Sort in descending order to directly obtain the K-th largest.
        sums.sort(Comparator.reverseOrder());

        return sums.get(k - 1);
    }

    private void generate(
            int[] nums,
            int index,
            long currentSum,
            List<Long> sums) {

        // Once every element has been considered, we have constructed
        // one complete subsequence.
        if (index == nums.length) {
            sums.add(currentSum);
            return;
        }

        // Choice 1: Exclude the current element.
        generate(nums, index + 1, currentSum, sums);

        // Choice 2: Include the current element.
        generate(
                nums,
                index + 1,
                currentSum + nums[index],
                sums
        );
    }

    // Time Complexity:
    // O(2^n * n) in the worst case.
    // There are 2^n subsequences and sorting them costs
    // O(2^n * log(2^n)) = O(n * 2^n).
    // Therefore, total time is O(n * 2^n).
    //
    // Space Complexity:
    // O(2^n) for storing all subsequence sums.
    // O(n) recursion stack.
    // Total: O(2^n).
}

```

**Why this is not acceptable?**

With `n = 100000`, generating all subsequences is impossible.

We need to exploit the fact that `k <= 2000`.

### **Approach 2: Optimal — Sorting + Min Heap**

This is the solution expected in a senior-level interview.

```java

import java.util.*;

class Solution {

    // A heap state represents one non-empty subset of the sorted
    // absolute values.
    //
    // sum   = sum of the represented subset.
    // index = index of the last selected element.
    //
    // Java records provide an immutable, concise representation.
    private record State(long sum, int index) {}

    public long kSum(int[] nums, int k) {

        int n = nums.length;

        // ---------------------------------------------------------
        // STEP 1: Calculate the maximum possible subsequence sum.
        // ---------------------------------------------------------
        //
        // To maximize the sum:
        // - Include every positive number.
        // - Exclude every negative number.
        // - Zero can be included or excluded without changing the sum.
        //
        // Use long because the total sum can exceed Integer.MAX_VALUE.
        long maxSum = 0L;

        // Convert every number to its absolute value.
        // Each absolute value represents the cost of deviating from
        // the maximum possible subsequence sum.
        long[] a = new long[n];

        for (int i = 0; i < n; i++) {

            if (nums[i] > 0) {
                maxSum += nums[i];
            }

            // The constraints guarantee that Math.abs(int) is safe
            // for every input value.
            a[i] = Math.abs((long) nums[i]);
        }

        // ---------------------------------------------------------
        // STEP 2: Sort absolute values in ascending order.
        // ---------------------------------------------------------
        //
        // We want to generate subset sums in increasing order.
        // Sorting allows us to generate the next candidates using
        // only the next element in the array.
        Arrays.sort(a);

        // ---------------------------------------------------------
        // STEP 3: Handle the first smallest subset sum.
        // ---------------------------------------------------------
        //
        // The empty subset has sum 0 and is always the smallest
        // possible subset sum because all elements in a are >= 0.
        //
        // Therefore:
        // K = 1 -> smallest deduction is 0.
        // Answer = maxSum - 0.
        if (k == 1) {
            return maxSum;
        }

        // ---------------------------------------------------------
        // STEP 4: Initialize a MIN HEAP.
        // ---------------------------------------------------------
        //
        // We do not insert the empty subset into the heap.
        // It has already been accounted for as the first smallest sum.
        //
        // Every non-empty subset has a unique representation in the
        // generation process, even when multiple subsets have equal sums.
        //
        // The heap orders states by their subset sum.
        PriorityQueue<State> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingLong(State::sum)
                );

        // The smallest non-empty subset is the singleton containing
        // the smallest absolute value.
        minHeap.offer(new State(a[0], 0));

        // ---------------------------------------------------------
        // STEP 5: Extract the K-th smallest subset sum.
        // ---------------------------------------------------------
        //
        // The empty subset is rank 1.
        //
        // We already handled it, so we need only k - 1 heap removals.
        //
        // Every removal gives us the next smallest subset sum.
        for (int rank = 2; rank <= k; rank++) {

            // Extract the smallest currently available subset sum.
            State current = minHeap.poll();

            long sum = current.sum();
            int i = current.index();

            // -----------------------------------------------------
            // TRANSITION 1: Add the next element.
            // -----------------------------------------------------
            //
            // Existing subset:
            // { ... , a[i] }
            //
            // New subset:
            // { ... , a[i], a[i + 1] }
            //
            // New sum = sum + a[i + 1].
            //
            // This generates a subset that extends the current subset.
            if (i + 1 < n) {

                minHeap.offer(
                        new State(
                                sum + a[i + 1],
                                i + 1
                        )
                );

                // -------------------------------------------------
                // TRANSITION 2: Replace the last selected element.
                // -------------------------------------------------
                //
                // Existing subset:
                // { ... , a[i] }
                //
                // New subset:
                // { ... , a[i + 1] }
                // with all earlier selected elements unchanged.
                //
                // Remove a[i] and add a[i + 1].
                //
                // New sum = sum - a[i] + a[i + 1].
                //
                // This transition is essential for generating
                // subsets that do not contain a[i].
                minHeap.offer(
                        new State(
                                sum - a[i] + a[i + 1],
                                i + 1
                        )
                );
            }
        }

        // The last extracted subset sum is the K-th smallest deduction.
        //
        // Original K-th largest subsequence sum:
        //
        // maxSum - K-th smallest deduction.
        State kth = minHeap.poll();

        return maxSum - kth.sum();
    }

    // -------------------------------------------------------------
    // TIME COMPLEXITY:
    //
    // Let n = nums.length.
    //
    // 1. Calculating maxSum and absolute values: O(n).
    //
    // 2. Sorting absolute values: O(n log n).
    //
    // 3. Heap processing:
    //    We perform k - 1 extractions.
    //    Each extraction inserts at most two new states.
    //    Heap size is O(k).
    //    Each insertion/removal costs O(log k).
    //
    //    Total heap processing: O(k log k).
    //
    // Overall:
    // O(n log n + k log k).
    //
    // SPACE COMPLEXITY:
    //
    // 1. Absolute values array: O(n).
    // 2. PriorityQueue: O(k), because we generate at most
    //    two candidates per extraction.
    //
    // Overall auxiliary space: O(n + k).
    //
    // Since k <= 2000, heap processing is very efficient.
}

```

**Important implementation detail:** The K-th state is the state removed during the final iteration. We must save its sum rather than poll the heap one additional time.

Here is the corrected final implementation:

```java

import java.util.*;

class Solution {

    private record State(long sum, int index) {}

    public long kSum(int[] nums, int k) {

        int n = nums.length;
        long maxSum = 0L;
        long[] a = new long[n];

        for (int i = 0; i < n; i++) {
            if (nums[i] > 0) {
                maxSum += nums[i];
            }

            a[i] = Math.abs((long) nums[i]);
        }

        Arrays.sort(a);

        // The empty subset is the smallest deduction: 0.
        // Therefore, it represents the first largest original sum.
        if (k == 1) {
            return maxSum;
        }

        PriorityQueue<State> minHeap =
                new PriorityQueue<>(
                        Comparator.comparingLong(State::sum)
                );

        // First non-empty subset: {a[0]}.
        minHeap.offer(new State(a[0], 0));

        long kthSmallest = 0L;

        // Rank 1 (empty subset) is already accounted for.
        for (int rank = 2; rank <= k; rank++) {

            // Extract the next smallest subset sum.
            State current = minHeap.poll();

            long sum = current.sum();
            int i = current.index();

            // Save the current rank's sum.
            // On the final iteration, this becomes the K-th smallest.
            kthSmallest = sum;

            if (i + 1 < n) {

                // Transition 1: Include the next element.
                minHeap.offer(
                        new State(sum + a[i + 1], i + 1)
                );

                // Transition 2: Replace the last element with
                // the next element.
                minHeap.offer(
                        new State(
                                sum - a[i] + a[i + 1],
                                i + 1
                        )
                );
            }
        }

        return maxSum - kthSmallest;
    }

    // TIME:
    // O(n log n + k log k)
    // Sorting takes O(n log n).
    // We perform k - 1 heap removals and at most 2(k - 1)
    // insertions, each costing O(log k).
    //
    // SPACE:
    // O(n + k)
    // O(n) for the absolute values array.
    // O(k) for the heap.
}

```

## **4. Edge cases to watch out for**

| Input                      | k | Expected output | Reason                        |
| -------------------------- | - | --------------- | ----------------------------- |
| `[1]`                      | 1 | 1               | Maximum sum                   |
| `[1]`                      | 2 | 0               | Empty subsequence             |
| `[-1]`                     | 1 | 0               | Empty subsequence             |
| `[-1]`                     | 2 | -1              | Include negative element      |
| `[0, 0]`                   | 3 | 0               | Duplicate sums count          |
| `[2, 2, 2]`                | 4 | 2               | Multiple equal sums           |
| `[2, 4, -2]`               | 5 | 2               | Standard example              |
| `[1000000000, 1000000000]` | 1 | 2000000000      | Use `long` for general safety |

**Particularly important:**

1. **Duplicate sums:** Never use a `Set` to store subset sums.
2. **All negative numbers:** `maxSum` will be zero.
3. **All zeros:** Every subsequence sum is zero, but there are still \\(2^n\\) occurrences.
4. **Large values:** Use `long` for sums and heap states.
5. **K = 1:** Return `maxSum` immediately.

## **5. Why does the optimal approach work?**

Let's establish correctness using three observations.

**Observation 1: Maximum subsequence sum**

The maximum possible sum is obtained by including all positive elements and excluding all negative elements.

Therefore:

\\[ maxSum = \sum \max(0, nums[i]) \\]

**Observation 2: Every subsequence corresponds to a subset of absolute values**

Starting from `maxSum`:

- Excluding a positive element costs its absolute value.
- Including a negative element costs its absolute value.

Thus:

\\[ subsequenceSum = maxSum - subsetSum(absNums) \\]

This is a one-to-one correspondence between subsequence choices and choices of absolute values, including distinct choices that produce equal sums.

**Observation 3: The heap generates subset sums in increasing order**

For a sorted array:

\\[ a[0] \leq a[1] \leq \dots \leq a[n-1] \\]

Every non-empty subset has a unique representation through the two transitions:

- Extend the subset by selecting the next element.
- Replace its last selected element with the next element.

Starting with `{a[0]}`, these transitions generate every non-empty subset exactly once.

The min heap always extracts the smallest currently available candidate. Consequently, extraction order is nondecreasing.

Therefore, after accounting for the empty subset as rank 1, the K-th extracted heap state represents the K-th smallest deduction.

Hence:

\\[ \boxed{Answer = maxSum - kthSmallestDeduction} \\]

## **6. Interviewer follow-up questions**

**Q1. Why do we need two transitions instead of just adding the next element?**

Because adding the next element alone cannot generate every possible subset.

For example, consider:

```
[2, 4, 6]
```

We need to generate `{2, 6}`.

After generating `{2, 4}`, we must be able to replace `4` with `6`.

That's exactly what the second transition does:

\\[ sum - a[i] + a[i+1] \\]

**Q2. Why use a Min Heap instead of a Max Heap?**

Because we transformed the original problem into finding the K-th smallest subset sum.

A Min Heap ensures that the smallest available candidate is processed first.

**Q3. Why don't we insert the empty subset into the heap?**

The empty subset has sum zero and is guaranteed to be the smallest subset sum because all absolute values are non-negative.

We account for it separately as rank 1.

This also makes the initialization simpler.

**Q4. Can duplicate subset sums occur?**

Absolutely.

For example:

```
a = [2, 2]

Subset sums:
0, 2, 2, 4
```

Both `{a[0]}` and `{a[1]}` produce sum `2`.

We must preserve both occurrences.

That's why we insert heap states without deduplicating their sums.

**Q5. Why sort the absolute values?**

Sorting makes it possible to generate subsets systematically using only the next element.

Without sorting, the two-transition generation strategy would not guarantee that every subset is generated in the required order.

**Q6. Why is the heap size O(k)?**

Initially, there is one state.

Each extraction generates at most two new states.

We perform only `k - 1` extractions.

Therefore, the number of inserted states and the maximum heap size are bounded by O(k).

**Q7. What happens if all numbers are negative?**

Example:

```
nums = [-2, -3, -4]
```

The maximum subsequence sum is zero (empty subsequence).

Absolute values:

```
[2, 3, 4]
```

The K-th largest original sum is simply the negative of the K-th smallest subset sum of these absolute values.

The same algorithm works without modification.

## **7. Complexity comparison**

| Approach           | Time complexity            | Space complexity |
| ------------------ | -------------------------- | ---------------- |
| Brute force        | \\(O(n \cdot 2^n)\\)       | \\(O(2^n)\\)     |
| Sorting + Min Heap | \\(O(n\log n + k\log k)\\) | \\(O(n+k)\\)     |

## **8. Senior interviewer takeaway**

The most important learning from this problem is recognizing the transformation:

```
K-th Largest Subsequence Sum
             |
             v
Find Maximum Subsequence Sum
             |
             v
Convert Numbers to Absolute Values
             |
             v
Sort Absolute Values
             |
             v
K-th Smallest Subset Sum
             |
             v
Min Heap + Two Transitions
             |
             v
maxSum - kthSmallest
```

**Three patterns to remember:**

1. **Maximum sum transformation:** Start with the maximum possible sum and treat every other choice as a deduction.
2. **Order reversal:** Finding the K-th largest value can sometimes be transformed into finding the K-th smallest value.
3. **Heap-based enumeration:** When the problem asks for the K-th smallest/largest result among exponentially many possibilities, but K is small, consider generating candidates in sorted order using a heap.

**My interview recommendation:** Spend most of your explanation time on the absolute-value transformation and the two heap transitions. Those are the two insights that make this Hard problem solvable efficiently.
