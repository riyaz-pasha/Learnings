# **436. Find Right Interval — Medium**

## **0. Simplifying the Problem**

We are given `n` intervals. Each interval has:

- `start`: Where the interval begins.
- `end`: Where the interval ends.

For every interval `i`, we need to find another interval `j` satisfying:

1. `start[j] >= end[i]`.
2. Among all intervals satisfying condition 1, choose the one with the **smallest start value**.
3. Return the original index `j` of that interval.
4. If no such interval exists, return `-1`.

**Important observations:**

- An interval can be its own right interval.
- Start values are guaranteed to be unique.
- The answer must contain original indices, not sorted positions.

### **Example walkthrough**

```
intervals = [[3,4], [2,3], [1,2]]
```

| Original index | Interval | End | Right interval  |
| -------------- | -------- | --- | --------------- |
| 0              | [3,4]    | 4   | -1              |
| 1              | [2,3]    | 3   | Index 0 ([3,4]) |
| 2              | [1,2]    | 2   | Index 1 ([2,3]) |

Output:

```
[-1, 0, 1]
```

## **1. Clarifying Questions to Ask the Interviewer**

Before coding, clarify:

1. **Are start values guaranteed to be unique?**

   Yes, according to the constraints. This means we can directly map each start value to its original index without handling duplicates.
2. **Can an interval be its own right interval?**

   Yes. If its start is greater than or equal to its end, it can qualify. In particular, zero-length intervals can match themselves.
3. **Should we return the sorted position or original index?**

   Original index. This is important because sorting changes interval positions.
4. **Can interval boundaries be negative?**

   Yes. Start and end values range from `-10^6` to `10^6`. Therefore, we should not assume non-negative values.
5. **What is the expected complexity?**

   With `n <= 20,000`, an `O(n log n)` solution is appropriate.

## **2. Core Idea and Intuition**

The key observation:

**We don't need to compare every interval against every other interval. We only need to find the smallest start value that is greater than or equal to the current interval's end.**

This is exactly a **Lower Bound / Binary Search** problem.

Imagine sorting all intervals by their start values.

For every interval:

- Take its ending point.
- Search for the first starting point that is greater than or equal to that ending point.
- Return the original index associated with that starting point.

### **Mental model**

Suppose:

```
intervals = [[1,4], [2,3], [3,4]]
```

First, extract and sort the starting points while preserving original indices.

```
Start:          1    2    3
Original index: 0    1    2
```

Now process each interval.

**Interval [1,4]\:**

Find the smallest start >= 4.

```
1    2    3
         No valid start
```

Answer: `-1`.

**Interval [2,3]\:**

Find the smallest start >= 3.

```
1    2    3
         ^
```

Answer: `2`.

**Interval [3,4]\:**

Find the smallest start >= 4.

No valid start.

Answer: `-1`.

Final output:

```
[-1, 2, -1]
```

### **Visual representation**

\#chatgpt-mermaid-\_r_fib\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_fib\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_fib\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_fib\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_fib\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_fib\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_fib\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_fib\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_fib\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_fib\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_fib\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_fib\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_fib\_ p{margin:0;}#chatgpt-mermaid-\_r_fib\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_fib\_ .label text,#chatgpt-mermaid-\_r_fib\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ .node rect,#chatgpt-mermaid-\_r_fib\_ .node circle,#chatgpt-mermaid-\_r_fib\_ .node ellipse,#chatgpt-mermaid-\_r_fib\_ .node polygon,#chatgpt-mermaid-\_r_fib\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .rough-node .label text,#chatgpt-mermaid-\_r_fib\_ .node .label text,#chatgpt-mermaid-\_r_fib\_ .image-shape .label,#chatgpt-mermaid-\_r_fib\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_fib\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .rough-node .label,#chatgpt-mermaid-\_r_fib\_ .node .label,#chatgpt-mermaid-\_r_fib\_ .image-shape .label,#chatgpt-mermaid-\_r_fib\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_fib\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_fib\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_fib\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_fib\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_fib\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_fib\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_fib\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_fib\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_fib\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_fib\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_fib\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_fib\_ .icon-shape,#chatgpt-mermaid-\_r_fib\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_fib\_ .icon-shape p,#chatgpt-mermaid-\_r_fib\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_fib\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_fib\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_fib\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_fib\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_fib\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_fib\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_fib\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_fib\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_fib\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_fib\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_fib\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_fib\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_fib\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_fib\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_fib\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_fib\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .node rect,#chatgpt-mermaid-\_r_fib\_ .node circle,#chatgpt-mermaid-\_r_fib\_ .node ellipse,#chatgpt-mermaid-\_r_fib\_ .node polygon,#chatgpt-mermaid-\_r_fib\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_fib\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_fib\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_fib\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_fib\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_fib\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Input intervalsExtract start and originalindexSort by start valueFor each original intervalBinary search for first start =endFound?Store original indexStore -1Return answerYesNo

# **3. All Possible Solutions**

## **Approach 1: Brute Force — Nested Loops**

### **Intuition**

For every interval `i`:

1. Examine every other interval `j`.
2. Check whether `start[j] >= end[i]`.
3. Among valid intervals, track the one with the smallest starting point.
4. Store its original index.

### **Java 24 Code**

```java

import java.util.Arrays;

class Solution {

    public int[] findRightInterval(int[][] intervals) {

        int n = intervals.length;

        // Every answer initially is -1 because we haven't found
        // a valid right interval yet.
        int[] answer = new int[n];
        Arrays.fill(answer, -1);

        // For every interval, independently search for its
        // right interval.
        for (int i = 0; i < n; i++) {

            // Tracks the smallest valid starting point.
            int smallestStart = Integer.MAX_VALUE;

            // Examine every interval as a potential candidate.
            for (int j = 0; j < n; j++) {

                // A right interval must start at or after
                // the current interval's ending point.
                if (intervals[j][0] >= intervals[i][1]) {

                    // We need the valid interval having
                    // the smallest possible starting point.
                    if (intervals[j][0] < smallestStart) {

                        smallestStart = intervals[j][0];

                        // Store the ORIGINAL index, not a sorted index.
                        answer[i] = j;
                    }
                }
            }
        }

        return answer;
    }
}

```

### **Complexity Analysis**

\- **Time Complexity: O(n²)**

- Outer loop executes `n` times.
- Inner loop executes `n` times for each outer iteration.
- Total comparisons = `n * n`.

\- **Space Complexity: O(n)**

- Output array requires `O(n)` space.
- No additional data structure is required.

**Why is this not optimal?**

For `n = 20,000`, we perform up to 400 million comparisons.

We can improve this by sorting and using binary search.

## **Approach 2: Sorting + Linear Search**

### **Intuition**

Instead of checking all intervals in their original order:

1. Create an array containing each interval's start and original index.
2. Sort this array by start value.
3. For every interval, scan the sorted array from the beginning.
4. The first start greater than or equal to the current end is the answer.

Why does this work?

Because the array is sorted in ascending order, the first valid starting point is automatically the smallest valid starting point.

### **Java 24 Code**

```java

import java.util.Arrays;

class Solution {

    // Represents a starting point and its original interval index.
    private record StartIndex(int start, int originalIndex) {}

    public int[] findRightInterval(int[][] intervals) {

        int n = intervals.length;

        StartIndex[] sortedStarts = new StartIndex[n];

        // Preserve the original index before sorting.
        for (int i = 0; i < n; i++) {
            sortedStarts[i] = new StartIndex(intervals[i][0], i);
        }

        // Sort intervals by their starting points.
        Arrays.sort(
            sortedStarts,
            (a, b) -> Integer.compare(a.start(), b.start())
        );

        int[] answer = new int[n];
        Arrays.fill(answer, -1);

        // Process every interval in its ORIGINAL order.
        for (int i = 0; i < n; i++) {

            int end = intervals[i][1];

            // Scan sorted starting points.
            for (StartIndex candidate : sortedStarts) {

                // Since starts are sorted, the first valid
                // candidate is the optimal right interval.
                if (candidate.start() >= end) {

                    answer[i] = candidate.originalIndex();

                    break;
                }
            }
        }

        return answer;
    }
}

```

### **Complexity Analysis**

- **Time Complexity: O(n²)**
  - Sorting takes `O(n log n)`.
  - For each of `n` intervals, we may scan all `n` starting points.
  - Total: `O(n log n + n²) = O(n²)`.
- **Space Complexity: O(n)**
  - `StartIndex[]` requires `O(n)`.
  - Answer array requires `O(n)`.

**Can we improve the linear scan?**

Yes! Since the starting points are sorted, we can use binary search to find the first valid starting point.

## **Approach 3: Sorting + Binary Search (Optimal)**

This is the recommended interview solution.

### **Intuition**

We already know:

- Starting points are sorted.
- We need the smallest starting point greater than or equal to the current ending point.

This is the classic **Lower Bound** operation.

Lower Bound finds:

```
First index where array[index] >= target
```

Consider:

```
Sorted starts = [1, 2, 3, 6, 8, 10]

Target = 5
```

We need:

```
[1, 2, 3, 6, 8, 10]
          ^
```

The answer is `6`, because it is the smallest value greater than or equal to `5`.

### **Binary Search Visualization**

```
Sorted starts = [1, 2, 3, 6, 8, 10]
Target = 5

Step 1:
left = 0, right = 5
mid = 2
arr[mid] = 3

3 < 5
Move left to mid + 1

Step 2:
left = 3, right = 5
mid = 4
arr[mid] = 8

8 >= 5
Move right to mid

Step 3:
left = 3, right = 4
mid = 3
arr[mid] = 6

6 >= 5
Move right to mid

Step 4:
left = 3, right = 3

Return index 3.
```

### **Java 24 Code — Recommended**

```java

import java.util.Arrays;

class Solution {

    // Stores a starting point together with its original index.
    //
    // Why do we need originalIndex?
    // Sorting changes the positions of intervals.
    // However, the problem requires returning original indices.
    private record StartIndex(int start, int originalIndex) {}

    public int[] findRightInterval(int[][] intervals) {

        int n = intervals.length;

        // -------------------------------------------------
        // STEP 1: Extract starting points and original indices.
        // -------------------------------------------------

        StartIndex[] sortedStarts = new StartIndex[n];

        for (int i = 0; i < n; i++) {

            sortedStarts[i] = new StartIndex(
                intervals[i][0],
                i
            );
        }

        // -------------------------------------------------
        // STEP 2: Sort by starting point.
        // -------------------------------------------------

        // Integer.compare avoids integer overflow that could
        // occur with subtraction-based comparators.
        Arrays.sort(
            sortedStarts,
            (a, b) -> Integer.compare(a.start(), b.start())
        );

        // -------------------------------------------------
        // STEP 3: Find the right interval for every interval.
        // -------------------------------------------------

        int[] answer = new int[n];

        // -1 represents the case where no right interval exists.
        Arrays.fill(answer, -1);

        for (int i = 0; i < n; i++) {

            // We need the smallest starting point >= this end.
            int target = intervals[i][1];

            // Find the first position satisfying:
            // sortedStarts[position].start() >= target
            int position = lowerBound(sortedStarts, target);

            // If position == n, no starting point satisfies
            // the required condition.
            if (position < n) {

                // Return the ORIGINAL interval index.
                answer[i] = sortedStarts[position].originalIndex();
            }
        }

        return answer;
    }

    // -----------------------------------------------------
    // LOWER BOUND BINARY SEARCH
    // -----------------------------------------------------
    //
    // Returns the first index where start >= target.
    //
    // If no such index exists, returns n.
    //
    private int lowerBound(StartIndex[] sortedStarts, int target) {

        int left = 0;
        int right = sortedStarts.length;

        // Search within the half-open interval [left, right).
        //
        // Using right = n allows us to return n naturally
        // when no valid starting point exists.
        while (left < right) {

            int mid = left + (right - left) / 2;

            if (sortedStarts[mid].start() < target) {

                // Current start is too small.
                // Search in the right half.
                left = mid + 1;

            } else {

                // Current start is valid.
                // But there might be an earlier valid start.
                // Therefore, continue searching left.
                right = mid;
            }
        }

        // left == right.
        // This is the first position where start >= target,
        // or n if no such position exists.
        return left;
    }
}

```

### **Complexity Analysis**

Let `n` represent the number of intervals.

**Time Complexity: O(n log n)**

There are two major operations:

1. Building the `StartIndex[]` array:
   - `n` iterations.
   - Complexity: `O(n)`.
2. Sorting:
   - Sorting `n` elements.
   - Complexity: `O(n log n)`.
3. Binary searches:
   - We perform one binary search per interval.
   - Each binary search takes `O(log n)`.
   - Total: `O(n log n)`.

Therefore:

\\[ O(n) + O(n\log n) + O(n\log n) = O(n\log n) \\]

**Space Complexity: O(n)**

- `StartIndex[]`: `O(n)`.
- Answer array: `O(n)`.
- Binary search uses `O(1)` auxiliary space.
- Java's object sorting implementation may use additional temporary space.

Overall auxiliary storage is `O(n)`.

# **4. Another Optimal Implementation — TreeMap**

There is another elegant way to solve this problem using `TreeMap`.

### **Intuition**

A `TreeMap` maintains keys in sorted order.

We can store:

```
start -> original index
```

For every interval, we need the smallest key greater than or equal to its end.

Java provides exactly this operation:

```
ceilingEntry(target)
```

It returns the entry with the smallest key greater than or equal to the target.

### **Java 24 Code**

```java

import java.util.TreeMap;
import java.util.Map;

class Solution {

    public int[] findRightInterval(int[][] intervals) {

        int n = intervals.length;

        // TreeMap maintains all starting points in sorted order.
        //
        // Key   = interval starting point
        // Value = original interval index
        TreeMap<Integer, Integer> startToIndex = new TreeMap<>();

        // Build the mapping.
        for (int i = 0; i < n; i++) {

            startToIndex.put(intervals[i][0], i);
        }

        int[] answer = new int[n];

        // Process intervals in original order.
        for (int i = 0; i < n; i++) {

            int target = intervals[i][1];

            // ceilingEntry returns the smallest key >= target.
            Map.Entry<Integer, Integer> candidate =
                startToIndex.ceilingEntry(target);

            // No valid right interval exists.
            if (candidate == null) {

                answer[i] = -1;

            } else {

                // Return the original interval index.
                answer[i] = candidate.getValue();
            }
        }

        return answer;
    }
}

```

### **Complexity Analysis**

- **Time Complexity: O(n log n)**
  - Insert `n` elements into TreeMap: `O(n log n)`.
  - Each `ceilingEntry()` operation: `O(log n)`.
  - Perform `n` ceiling queries: `O(n log n)`.
- **Space Complexity: O(n)**
  - TreeMap stores `n` entries.
  - Answer array stores `n` results.

### **Which optimal solution should you choose?**

| Approach                | Time       | Space | Recommendation            |
| ----------------------- | ---------- | ----- | ------------------------- |
| Brute Force             | O(n²)      | O(n)  | Explain first             |
| Sorting + Linear Search | O(n²)      | O(n)  | Intermediate optimization |
| Sorting + Binary Search | O(n log n) | O(n)  | **Best interview choice** |
| TreeMap                 | O(n log n) | O(n)  | Elegant alternative       |

I recommend **Sorting + Binary Search** because it demonstrates sorting, lower bound, index preservation, and binary search reasoning explicitly.

# **5. Important Edge Cases**

| Scenario                | Input                 | Expected Output |
| ----------------------- | --------------------- | --------------- |
| Single interval         | `[[1,2]]`             | `[-1]`          |
| Exact boundary match    | `[[1,2],[2,3]]`       | `[1,-1]`        |
| Negative values         | `[[-3,-1],[-1,0]]`    | `[1,-1]`        |
| No valid right interval | `[[1,5],[2,6]]`       | `[-1,-1]`       |
| Self as right interval  | `[[1,1]]`             | `[0]`           |
| Unsorted input          | `[[3,4],[1,2],[5,6]]` | `[2,0,-1]`      |

### **Particularly Important: Self as Right Interval**

Consider:

```
intervals = [[1,1]]
```

We need a starting point greater than or equal to `1`.

The interval itself starts at `1`.

Therefore:

```
Output = [0]
```

Our lower-bound implementation handles this automatically because we use `>=`, not `>`.

# **6. Interviewer Follow-Up Questions and Answers**

### **Q1. Why do we need to preserve original indices?**

Because sorting changes the order of intervals.

The problem explicitly asks for original indices.

For example:

```
Original:
Index 0 -> [3,4]
Index 1 -> [1,2]

After sorting:
Index 0 -> [1,2]
Index 1 -> [3,4]
```

The sorted position of `[3,4]` is `1`, but its original index is `0`.

Therefore, we store both the starting point and original index.

### **Q2. Why do we use Lower Bound instead of ordinary Binary Search?**

Ordinary binary search searches for an exact match.

But our requirement is:

```
Find the smallest start >= target.
```

The target might not exist in the array.

Lower Bound handles both situations:

- Exact match exists: returns its first position.
- Exact match doesn't exist: returns the insertion position.
- No valid element exists: returns `n`.

### **Q3. Why is the condition&#x20;**`>=`**&#x20;and not&#x20;**`>`**?**

The problem explicitly allows:

```
start[j] >= end[i]
```

An interval starting exactly where another interval ends is a valid right interval.

For example:

```
[1,2] -> [2,3]
```

Therefore, we must use `>=`.

### **Q4. Can we solve this using a PriorityQueue?**

A PriorityQueue could maintain starting points in sorted extraction order, but it does not naturally support finding the smallest element greater than or equal to an arbitrary target.

We would need additional data structures or repeated processing.

Sorting + Binary Search is simpler and more efficient for this problem.

### **Q5. Why not use HashMap?**

A HashMap provides efficient exact-key lookup.

However, we need the smallest key greater than or equal to a target.

HashMap does not maintain sorted keys and cannot efficiently answer this query directly.

TreeMap is appropriate when we need ordered-key operations.

### **Q6. What if start values were not unique?**

The current problem guarantees unique starting points.

If duplicates were allowed, we would need to define which original interval index to return when multiple intervals share the smallest valid start.

For example:

```
[2, 5] -> index 0
[2, 7] -> index 1
```

Both have the same starting point.

If the interviewer specifies the smallest original index as the tie-breaker, we can store the minimum original index for each starting point.

### **Q7. Can we use Arrays.binarySearch()?**

We can, but it is not ideal.

`Arrays.binarySearch()` does not guarantee which matching position is returned when duplicates exist.

Also, when the target isn't found, it returns a negative encoded insertion point.

We would need additional handling.

Implementing Lower Bound explicitly makes the intended behavior clear and avoids these complications.

### **Q8. What is the biggest optimization in this problem?**

The biggest optimization is recognizing that:

- We don't need to compare intervals against all other intervals.
- We only care about their starting points.
- Sorting those starting points transforms the problem into a Lower Bound query.

This reduces the complexity from:

\\[ O(n^2) \rightarrow O(n\log n) \\]

## **7. Final Interview Takeaway**

Remember this problem as a classic application of **Sorting + Lower Bound Binary Search**.

Whenever an interviewer asks:

> Find the smallest element greater than or equal to a given target.

Think immediately:

```
1. Sort the values.
2. Preserve associated original indices if needed.
3. Apply Lower Bound Binary Search.
4. Return the associated result.
```

**The most important line of the solution is:**

```java
if (sortedStarts[mid].start() < target) {
    left = mid + 1;
} else {
    right = mid;
}
```

This is the heart of Lower Bound Binary Search: find the first position whose value is greater than or equal to the target.

