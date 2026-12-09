# **1167. Minimum Cost to Connect Sticks**

**Difficulty:** Medium\
**Topics:** Greedy, Heap, Priority Queue\
**Pattern:** Greedy + Min Heap (Huffman Coding)

## **0. Simplify the problem statement**

You are given an array of stick lengths.

You can combine any two sticks:

- The cost of combining two sticks is their sum.
- The two sticks become one new stick whose length is also their sum.
- Continue until only one stick remains.
- Return the minimum possible total cost.

**Example:**

```
Input: sticks = [2, 4, 3]

Step 1:
Combine 2 and 3.
Cost = 2 + 3 = 5

Remaining sticks = [4, 5]

Step 2:
Combine 4 and 5.
Cost = 4 + 5 = 9

Remaining sticks = [9]

Total cost = 5 + 9 = 14

Output: 14
```

The important observation:

**A stick that is combined early can contribute to the cost multiple times because the resulting stick might be combined again.**

Our goal is to minimize this repeated contribution.

## **1. Clarifying questions to ask the interviewer**

| Question                                                | Why clarify?                                         |
| ------------------------------------------------------- | ---------------------------------------------------- |
| Can we combine any two sticks, or only adjacent sticks? | Determines whether greedy or interval DP is needed.  |
| Are stick lengths always positive?                      | Helps establish assumptions about merging.           |
| What should we return if there is only one stick?       | No merge is required, so the answer should be 0.     |
| Can the total cost exceed the integer range?            | Determines whether we need `long` instead of `int`.  |
| Must we modify the original array?                      | Determines whether additional storage is acceptable. |

For this problem, we assume:

- Any two sticks can be combined.
- Stick lengths are positive.
- One stick requires zero operations.
- We can use additional memory.
- We should use `long` for safe accumulation.

## **2. Core intuition: Always combine the two smallest sticks**

This is a classic **Greedy + Min Heap** problem.

Let's understand why.

Suppose:

```
sticks = [1, 8, 3, 5]
```

Consider two possibilities.

**Strategy A: Combine the largest sticks first**

```
8 + 5 = 13       Cost = 13
13 + 3 = 16      Cost = 16
16 + 1 = 17      Cost = 17

Total = 46
```

**Strategy B: Combine the smallest sticks first**

```
1 + 3 = 4        Cost = 4
4 + 5 = 9        Cost = 9
9 + 8 = 17       Cost = 17

Total = 30
```

Clearly:

```
46 > 30
```

Therefore, combining smaller sticks first gives us a better result.

### **Why does this greedy strategy work?**

Think about how often each stick contributes to the total cost.

Suppose we combine:

```
1 + 3 = 4
4 + 5 = 9
9 + 8 = 17
```

The original sticks contribute:

```
1 → 3 times
3 → 3 times
5 → 2 times
8 → 1 time
```

Smaller sticks can tolerate being combined earlier because their contribution is relatively cheap.

Larger sticks should ideally participate in fewer operations.

This is the same greedy principle used in **Huffman Coding**.

### **Mental model**

Imagine a competition:

- Every time two sticks are merged, we pay their combined length.
- We want the cheapest possible merge at every stage.
- After merging, the new stick must participate in future decisions.
- Therefore, we need a data structure that always gives us the two smallest sticks.

That data structure is a **Min Heap**.

### **Visual representation**

\#chatgpt-mermaid-\_r_g80\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_g80\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_g80\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_g80\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_g80\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_g80\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_g80\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_g80\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_g80\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_g80\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g80\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g80\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_g80\_ p{margin:0;}#chatgpt-mermaid-\_r_g80\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_g80\_ .label text,#chatgpt-mermaid-\_r_g80\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ .node rect,#chatgpt-mermaid-\_r_g80\_ .node circle,#chatgpt-mermaid-\_r_g80\_ .node ellipse,#chatgpt-mermaid-\_r_g80\_ .node polygon,#chatgpt-mermaid-\_r_g80\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .rough-node .label text,#chatgpt-mermaid-\_r_g80\_ .node .label text,#chatgpt-mermaid-\_r_g80\_ .image-shape .label,#chatgpt-mermaid-\_r_g80\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_g80\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .rough-node .label,#chatgpt-mermaid-\_r_g80\_ .node .label,#chatgpt-mermaid-\_r_g80\_ .image-shape .label,#chatgpt-mermaid-\_r_g80\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_g80\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_g80\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g80\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g80\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_g80\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_g80\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_g80\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_g80\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_g80\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_g80\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g80\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_g80\_ .icon-shape,#chatgpt-mermaid-\_r_g80\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_g80\_ .icon-shape p,#chatgpt-mermaid-\_r_g80\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_g80\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_g80\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_g80\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_g80\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_g80\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_g80\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_g80\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_g80\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_g80\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g80\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_g80\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g80\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_g80\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_g80\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_g80\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_g80\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .node rect,#chatgpt-mermaid-\_r_g80\_ .node circle,#chatgpt-mermaid-\_r_g80\_ .node ellipse,#chatgpt-mermaid-\_r_g80\_ .node polygon,#chatgpt-mermaid-\_r_g80\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_g80\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_g80\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_g80\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_g80\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g80\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Initial: 1, 8, 3, 5Extract 1 and 3Merge = 4, Cost = 4Remaining: 4, 5, 8Extract 4 and 5Merge = 9, Cost = 9Remaining: 8, 9Extract 8 and 9Merge = 17, Cost = 17Total Cost = 30

## **3. All possible solutions**

We will explore three approaches, from brute force to optimal.

### **Approach 1: Brute Force — Repeatedly find the two smallest**

**Idea:**

1. Find the smallest element.
2. Remove it.
3. Find the next smallest element.
4. Remove it.
5. Merge them.
6. Add the merged value to the total cost.
7. Insert the merged value back.
8. Repeat until one element remains.

We can use an `ArrayList` and scan it to find the minimum elements.

```java
import java.util.*;

class Solution {

    public long connectSticks(int[] sticks) {

        // Convert the input array into a mutable list.
        List<Long> list = new ArrayList<>();

        for (int stick : sticks) {
            list.add((long) stick);
        }

        long totalCost = 0;

        // We need exactly n - 1 merges to combine n sticks.
        while (list.size() > 1) {

            // Find the smallest stick.
            int minIndex1 = 0;

            for (int i = 1; i < list.size(); i++) {
                if (list.get(i) < list.get(minIndex1)) {
                    minIndex1 = i;
                }
            }

            // Remove the smallest stick.
            long first = list.remove(minIndex1);

            // Find the second smallest stick.
            int minIndex2 = 0;

            for (int i = 1; i < list.size(); i++) {
                if (list.get(i) < list.get(minIndex2)) {
                    minIndex2 = i;
                }
            }

            // Remove the second smallest stick.
            long second = list.remove(minIndex2);

            // Merge the two sticks.
            long merged = first + second;

            // Every merge contributes its cost to the answer.
            totalCost += merged;

            // The merged stick becomes available for future merges.
            list.add(merged);
        }

        return totalCost;
    }
}
```

**Complexity analysis:**

Let n be the number of sticks.

- Finding the first minimum: O(n).
- Finding the second minimum: O(n).
- Removing elements from an ArrayList: O(n) in the worst case.
- Inserting the merged element at the end: O(1) amortized.
- We perform n - 1 merges.

Therefore:

- **Time Complexity:** O(n²).
- **Space Complexity:** O(n), because we maintain a list of sticks.

This approach is correct but inefficient for large inputs.

### **Approach 2: Sorting after every merge**

**Idea:**

Instead of scanning the entire list manually, maintain a sorted collection.

1. Sort the sticks.
2. Remove the first two elements.
3. Merge them.
4. Add the merged stick.
5. Sort again.
6. Repeat.

Because the collection is sorted, the two smallest sticks are always at the beginning.

```java
import java.util.*;

class Solution {

    public long connectSticks(int[] sticks) {

        List<Long> list = new ArrayList<>();

        for (int stick : sticks) {
            list.add((long) stick);
        }

        long totalCost = 0;

        // Initially sort all sticks in ascending order.
        Collections.sort(list);

        while (list.size() > 1) {

            // The first two elements are the smallest.
            long first = list.remove(0);
            long second = list.remove(0);

            // Merge the two smallest sticks.
            long merged = first + second;

            // Add the merging cost.
            totalCost += merged;

            // Insert the newly created stick.
            list.add(merged);

            // Restore the sorted order for the next iteration.
            Collections.sort(list);
        }

        return totalCost;
    }
}
```

**Complexity analysis:**

- Initial sorting: O(n log n).
- Each merge requires sorting the remaining elements: O(n log n) in the worst case.
- There are n - 1 merges.

Therefore:

- **Time Complexity:** O(n² log n).
- **Space Complexity:** O(n).

This is actually worse than the previous approach.

We are repeatedly sorting the entire collection just to retrieve two minimum elements.

Can we maintain the minimum elements efficiently without sorting everything?

Yes. This is exactly what a Min Heap does.

### **Approach 3: Optimal — Greedy + Min Heap**

**This is the expected interview solution.**

A Min Heap maintains the smallest element at its root.

Java provides a built-in `PriorityQueue`, which behaves as a Min Heap by default.

```
PriorityQueue<Integer> minHeap = new PriorityQueue<>();
```

Important operations:

| Operation      | Time Complexity |
| -------------- | --------------- |
| `offer(value)` | O(log n)        |
| `poll()`       | O(log n)        |
| `peek()`       | O(1)            |
| `size()`       | O(1)            |

### **Algorithm**

1. Insert all stick lengths into a Min Heap.
2. While the heap contains more than one element:
   - Extract the smallest stick.
   - Extract the second smallest stick.
   - Merge both sticks.
   - Add the merged length to the total cost.
   - Insert the merged stick back into the heap.
3. Return the total cost.

### **Java 24 solution**

```java
import java.util.PriorityQueue;

class Solution {

    public int connectSticks(int[] sticks) {

        /*
         * WHY LONG?
         *
         * Every merge contributes its cost to the final answer.
         * The cumulative cost can be larger than Integer.MAX_VALUE
         * for sufficiently large input constraints.
         *
         * Therefore, use long for both merged lengths and total cost.
         */

        // WHY PRIORITY QUEUE?
        //
        // We repeatedly need the two smallest sticks.
        // A Min Heap allows us to retrieve the smallest element
        // efficiently without sorting the entire collection.
        PriorityQueue<Long> minHeap = new PriorityQueue<>();

        // Step 1: Insert all original sticks into the Min Heap.
        //
        // Building the heap through repeated insertion costs O(n log n).
        // Java's PriorityQueue does not expose a public heapify operation
        // for primitive arrays, so we use offer().
        for (int stick : sticks) {
            minHeap.offer((long) stick);
        }

        // Stores the sum of all individual merging costs.
        long totalCost = 0;

        /*
         * WHY minHeap.size() > 1?
         *
         * We need at least two sticks to perform a merge.
         *
         * Once only one stick remains, all sticks have been connected.
         *
         * For n original sticks, exactly n - 1 merges are performed.
         */
        while (minHeap.size() > 1) {

            // Step 2: Extract the smallest stick.
            //
            // poll() removes and returns the root of the Min Heap.
            // Time complexity: O(log n).
            long first = minHeap.poll();

            // Step 3: Extract the second smallest stick.
            long second = minHeap.poll();

            // Step 4: Merge the two smallest sticks.
            //
            // The resulting stick has length first + second.
            // The cost of this operation is also first + second.
            long merged = first + second;

            // Step 5: Add the current merging cost.
            //
            // IMPORTANT:
            // We add the cost of EVERY merge, not just the final stick length.
            totalCost += merged;

            // Step 6: Insert the newly created stick back into the heap.
            //
            // WHY?
            // The merged stick is still available for future merges.
            // It must participate in subsequent greedy decisions.
            //
            // Time complexity: O(log n).
            minHeap.offer(merged);
        }

        // Only one combined stick remains.
        // Return the minimum total merging cost.
        return Math.toIntExact(totalCost);
    }
}
```

**Important LeetCode signature correction:**

The actual LeetCode problem expects:

```java
class Solution {
    public int connectSticks(int[] sticks) {
        // Implementation
    }
}
```

The solution above uses `Math.toIntExact()` because LeetCode's constraints guarantee that the result fits in an `int`.

If solving a generalized version with potentially larger constraints, change the return type to `long` and return `totalCost` directly.

### **Complexity analysis**

Let n be the original number of sticks.

**Time Complexity: O(n log n)**

Breakdown:

| Operation               | Frequency | Cost          |
| ----------------------- | --------- | ------------- |
| Insert original sticks  | n         | O(log n) each |
| Extract smallest        | n - 1     | O(log n) each |
| Extract second smallest | n - 1     | O(log n) each |
| Insert merged stick     | n - 1     | O(log n) each |

There are exactly n - 1 merge operations.

Therefore:

\\[ O(n\log n)+O((n-1)\log n) \\]

Ignoring constants:

\\[ \boxed{O(n\log n)} \\]

**Space Complexity: O(n)**

The PriorityQueue initially contains n elements.

After each merge, two elements are removed and one is inserted.

The heap size decreases by exactly one per iteration.

Therefore, the maximum auxiliary space is:

\\[ \boxed{O(n)} \\]

## **4. Dry run of the optimal solution**

Input:

```
sticks = [1, 8, 3, 5]
```

Initial Min Heap:

```
[1, 3, 5, 8]
```

| Iteration | First | Second | Merged | Total Cost | Remaining sticks |
| --------- | ----- | ------ | ------ | ---------- | ---------------- |
| 1         | 1     | 3      | 4      | 4          | [4, 5, 8]        |
| 2         | 4     | 5      | 9      | 13         | [8, 9]           |
| 3         | 8     | 9      | 17     | 30         | [17]             |

Final answer:

```
Output = 30
```

Notice that after every merge, we insert the newly created stick back into the Min Heap.

This is the most important implementation detail.

## **5. Edge cases to watch out for**

| Input             | Expected output | Explanation                  |
| ----------------- | --------------- | ---------------------------- |
| `[5]`             | 0               | Already one stick.           |
| `[1, 2]`          | 3               | Only one merge required.     |
| `[1, 1, 1, 1]`    | 8               | Merge 1+1, 1+1, then 2+2.    |
| `[100, 200, 300]` | 900             | Merge 100+200, then 300+300. |
| `[2, 4, 3]`       | 14              | Standard example.            |
| `[1, 8, 3, 5]`    | 30              | Multiple greedy decisions.   |

### **Common mistakes**

**1. Using a Max Heap instead of a Min Heap**

Incorrect:

```java
PriorityQueue<Integer> pq =
    new PriorityQueue<>(Collections.reverseOrder());
```

We need the two smallest elements, not the largest.

**2. Forgetting to insert the merged stick back**

Incorrect:

```java
long merged = pq.poll() + pq.poll();
totalCost += merged;
```

The merged stick must be inserted back because it is still part of the collection.

**3. Returning the final stick length**

Incorrect:

```java
return pq.peek();
```

We need the sum of all merging costs, not the final stick length.

**4. Using int for cumulative cost without checking constraints**

Use `long` internally to avoid integer overflow.

## **6. Why is the greedy approach optimal?**

An interviewer may ask you to justify why choosing the two smallest sticks always produces the minimum total cost.

The deeper connection is to **Huffman Coding**.

Think of every merge as creating a parent node with two child nodes.

For example:

```
Original sticks: 1, 3, 5, 8

                 17
                /  \
               9    8
              / \
             4   5
            / \
           1   3
```

The total merging cost is:

\\[ (1+3)+(1+3+5)+(1+3+5+8) \\]

More generally, each original stick contributes to the final cost once for every merge level it appears in.

To minimize total cost, smaller sticks should be allowed to appear deeper in the merge tree, while larger sticks should appear closer to the root.

The Huffman greedy theorem establishes that there exists an optimal merge tree in which the two smallest weights are sibling leaves at the deepest level.

We can therefore combine those two smallest sticks first, replace them with their sum, and recursively solve the smaller problem.

This proves the greedy strategy.

## **7. Interviewer follow-up questions and answers**

**Q1. Why do we need a Min Heap?**

Because we repeatedly need the two smallest elements.

A Min Heap supports extracting the minimum in O(log n), avoiding repeated sorting or scanning.

**Q2. How many merge operations are performed for n sticks?**

Exactly n - 1.

Every merge reduces the number of sticks by one.

Starting with n sticks, we need n - 1 reductions to reach one stick.

**Q3. What happens if there is only one stick?**

No merging is required.

The answer is 0.

**Q4. Can we solve this using sorting instead of a heap?**

Yes, but repeatedly sorting after every merge costs O(n² log n).

A heap is more efficient because it maintains the minimum element dynamically.

**Q5. Is this related to Huffman Coding?**

Yes.

Both problems use the same greedy strategy:

- Select the two smallest weights.
- Combine them.
- Insert their combined weight back.
- Repeat until one element remains.

**Q6. Can we optimize heap construction?**

Yes.

Java's `PriorityQueue` constructor can accept a collection:

```
PriorityQueue<Long> pq = new PriorityQueue<>(collection);
```

This constructs the heap using bottom-up heapification in O(n), rather than inserting n elements individually in O(n log n).

**Q7. What if we are allowed to merge only adjacent sticks?**

Then this greedy solution is no longer guaranteed to work.

The problem changes into an interval dynamic programming problem.

We would use:

\\[ dp[i][j] \\]

to represent the minimum cost of merging sticks from index i to j.

**Q8. What is the difference between this problem and connecting cities with minimum cost?**

This problem is not Minimum Spanning Tree (MST).

- Here, merging two components costs the sum of their weights.
- In MST, connecting two vertices costs the weight of an edge.
- This problem uses Huffman-style greedy merging.
- MST problems generally use Kruskal's or Prim's algorithms.

## **8. Final interview takeaway**

Remember this pattern:

**Whenever a problem repeatedly asks you to combine the two smallest elements and insert their combined result back into the collection, think of Greedy + Min Heap.**

| Approach                        | Time           | Space    |
| ------------------------------- | -------------- | -------- |
| Brute force (repeated scanning) | O(n²)          | O(n)     |
| Sorting after every merge       | O(n² log n)    | O(n)     |
| Min Heap (optimal)              | **O(n log n)** | **O(n)** |

**One-line interview explanation:**

"I use a Min Heap to repeatedly extract the two smallest sticks, merge them, add their combined length to the total cost, and insert the merged stick back. This greedy strategy is optimal because it is equivalent to the Huffman coding construction. The overall time complexity is O(n log n), and space complexity is O(n)."

For further reading: [NeetCode – Minimum Cost to Connect Sticks](https://neetcode.io/solutions/minimum-cost-to-connect-sticks?utm_source=chatgpt.com) and [Detailed problem and solution](https://leetcode.doocs.org/en/lc/1167/?utm_source=chatgpt.com).
