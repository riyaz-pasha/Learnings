# **1792. Maximum Average Pass Ratio**

**Difficulty:** Medium\
**Pattern:** Greedy + Priority Queue (Max Heap)

## **0. Simplify the problem statement**

We are given multiple classes.

Each class has:

- `passi`: Number of students who will pass.
- `totali`: Total number of students.

We also have `extraStudents` additional students.

**Important condition:** Every additional student is guaranteed to pass, regardless of which class they join.

Our goal is to distribute these extra students among the classes so that the **average pass ratio across all classes is maximized**.

The pass ratio of a class is:

\\[ PassRatio = \frac{pass}{total} \\]

### **Example**

```
classes = [[1,2], [3,5], [2,2]]
extraStudents = 2
```

Initially:

| Class | Passed | Total | Pass Ratio |
| ----- | ------ | ----- | ---------- |
| 1     | 1      | 2     | 0.50       |
| 2     | 3      | 5     | 0.60       |
| 3     | 2      | 2     | 1.00       |

We have two additional students.

What happens if we assign both to Class 1?

```
Class 1: (1 + 2) / (2 + 2) = 3/4 = 0.75

Class 2: 3/5 = 0.60

Class 3: 2/2 = 1.00
```

Average:

\\[ \frac{0.75+0.60+1.00}{3}=0.78333 \\]

Answer: `0.78333`

The interesting question is:

**How do we decide which class should receive the next extra student?**

# **1. Clarifying questions to ask the interviewer**

Before coding, consider asking:

**Q1. Can an extra student be assigned to any class, including a class that already has a 100% pass ratio?**

Why clarify?

A class with a 100% pass ratio cannot improve further, so assigning additional students to it would be wasteful.

**Q2. Can multiple extra students be assigned to the same class?**

Why clarify?

Yes, this is allowed. We must account for the fact that the benefit of assigning another student to a class changes after every assignment.

**Q3. Are we maximizing the sum of pass ratios or their average?**

Why clarify?

The average is:

\\[ Average = \frac{SumOfRatios}{NumberOfClasses} \\]

Since the number of classes is fixed, maximizing the sum also maximizes the average.

**Q4. What precision is expected?**

Why clarify?

The answer is accepted within `10^-5`, so we should use `double` for floating-point calculations.

# **2. Core idea: Greedy + Max Heap**

## **Step 1: Understand the key observation**

Suppose we have two classes:

```
Class A = [1, 2]
Class B = [3, 5]
```

We have one extra student.

Which class should receive that student?

We should assign the student to the class that produces the **maximum increase in pass ratio**.

This increase is called the *marginal gain*.

### **Step 2: Calculate the marginal gain**

Suppose a class currently has:

- `pass` students passing.
- `total` students in total.

Its current pass ratio is:

\\[ CurrentRatio = \frac{pass}{total} \\]

After adding one guaranteed passing student:

\\[ NewRatio = \frac{pass+1}{total+1} \\]

The improvement is:

\\[ Gain = NewRatio - CurrentRatio \\]

Therefore:

\\[ Gain = \frac{pass+1}{total+1} - \frac{pass}{total} \\]

Simplifying:

\\[ Gain = \frac{(pass+1)total-pass(total+1)} {total(total+1)} \\]

\\[ \boxed{Gain = \frac{total-pass}{total(total+1)}} \\]

This is the most important formula in this problem.

### **Why does this formula matter?**

It tells us exactly how much improvement we get by assigning one extra student to a particular class.

Let's calculate it.

| Class     | Current Ratio | Gain          |
| --------- | ------------- | ------------- |
| A = [1,2] | 0.50          | 1/6 = 0.1667  |
| B = [3,5] | 0.60          | 2/30 = 0.0667 |
| C = [2,2] | 1.00          | 0             |

Clearly, Class A provides the highest improvement.

Therefore, assign the extra student to Class A.

## **Step 3: Why do we need a Max Heap?**

Imagine there are 100,000 classes and 100,000 extra students.

For every extra student, we need to identify the class with the maximum marginal gain.

A straightforward approach would scan all classes every time.

That would take:

\\[ O(N \times K) \\]

Where:

- `N` = number of classes.
- `K` = number of extra students.

Instead, we use a **Max Heap (PriorityQueue)**.

The heap always gives us the class with the highest marginal gain.

Java's `PriorityQueue` is a min heap by default, so we reverse the comparison.

## **Step 4: The greedy algorithm**

For every extra student:

1. Remove the class with the maximum marginal gain.
2. Assign one extra student to that class.
3. Update its passing students and total students.
4. Recalculate its marginal gain.
5. Insert the updated class back into the heap.

After assigning all extra students:

1. Remove every class from the heap.
2. Calculate its final pass ratio.
3. Add all ratios.
4. Divide by the number of classes.

### **Visualizing the algorithm**

\#chatgpt-mermaid-\_r_c54\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_c54\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_c54\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_c54\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_c54\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_c54\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_c54\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_c54\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_c54\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_c54\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_c54\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_c54\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_c54\_ p{margin:0;}#chatgpt-mermaid-\_r_c54\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_c54\_ .label text,#chatgpt-mermaid-\_r_c54\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ .node rect,#chatgpt-mermaid-\_r_c54\_ .node circle,#chatgpt-mermaid-\_r_c54\_ .node ellipse,#chatgpt-mermaid-\_r_c54\_ .node polygon,#chatgpt-mermaid-\_r_c54\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .rough-node .label text,#chatgpt-mermaid-\_r_c54\_ .node .label text,#chatgpt-mermaid-\_r_c54\_ .image-shape .label,#chatgpt-mermaid-\_r_c54\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_c54\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .rough-node .label,#chatgpt-mermaid-\_r_c54\_ .node .label,#chatgpt-mermaid-\_r_c54\_ .image-shape .label,#chatgpt-mermaid-\_r_c54\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_c54\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_c54\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_c54\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_c54\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_c54\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_c54\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_c54\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_c54\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_c54\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_c54\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_c54\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_c54\_ .icon-shape,#chatgpt-mermaid-\_r_c54\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_c54\_ .icon-shape p,#chatgpt-mermaid-\_r_c54\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_c54\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_c54\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_c54\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_c54\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_c54\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_c54\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_c54\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_c54\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_c54\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_c54\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_c54\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_c54\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_c54\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_c54\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_c54\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_c54\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .node rect,#chatgpt-mermaid-\_r_c54\_ .node circle,#chatgpt-mermaid-\_r_c54\_ .node ellipse,#chatgpt-mermaid-\_r_c54\_ .node polygon,#chatgpt-mermaid-\_r_c54\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_c54\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_c54\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_c54\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_c54\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_c54\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Initialize Max HeapInsert every class with itsgainExtra students remaining?Extract class with maximumgainAdd one passing studentRecalculate marginal gainInsert updated classCalculate final pass ratiosReturn averageYesNo

# **3. Edge cases to watch out for**

| Edge case                            | Expected behavior                                               |
| ------------------------------------ | --------------------------------------------------------------- |
| One class only                       | All extra students go to that class.                            |
| All classes have 100% pass ratio     | Any assignment produces no improvement.                         |
| One class has a very low pass ratio  | It may receive multiple extra students.                         |
| All classes have identical ratios    | Choose the class with the greatest marginal gain.               |
| Large number of classes and students | Use a PriorityQueue instead of scanning all classes repeatedly. |

**Important:** Do not assume the class with the lowest current pass ratio always deserves the next student.

The correct decision is based on the marginal gain, not the current ratio.

# **4. All possible solutions**

## **Approach 1: Brute Force — Scan all classes for every student**

### **Intuition**

For every extra student:

- Calculate the marginal gain of every class.
- Find the class with the maximum gain.
- Assign the student to it.
- Repeat.

This directly implements our greedy strategy without using a heap.

```java

class Solution {

    public double maxAverageRatio(int[][] classes, int extraStudents) {

        int n = classes.length;

        // We process each extra student individually.
        // For every student, we search all classes to find
        // the class that provides the maximum marginal gain.

        for (int student = 0; student < extraStudents; student++) {

            int bestClass = -1;
            double maxGain = -1.0;

            for (int i = 0; i < n; i++) {

                int pass = classes[i][0];
                int total = classes[i][1];

                // Marginal gain:
                // (pass + 1) / (total + 1) - pass / total
                //
                // Simplified formula:
                // (total - pass) / (total * (total + 1))

                double gain =
                        (double) (total - pass) /
                        (total * (total + 1.0));

                // Remember the class that gives the
                // maximum improvement.
                if (gain > maxGain) {
                    maxGain = gain;
                    bestClass = i;
                }
            }

            // Assign the extra student to the best class.
            classes[bestClass][0]++;
            classes[bestClass][1]++;
        }

        // Calculate the final average pass ratio.
        double sum = 0.0;

        for (int[] clazz : classes) {
            sum += (double) clazz[0] / clazz[1];
        }

        return sum / n;
    }
}

```

### **Complexity analysis**

Let:

- `N` = number of classes.
- `K` = number of extra students.

**Time Complexity:**

\\[ O(N \times K) \\]

Why?

- For each of the `K` extra students, we scan all `N` classes.
- Calculating the final average requires another `O(N)`.

Total:

\\[ O(NK+N)=O(NK) \\]

**Space Complexity:**

\\[ O(1) \\]

We modify the input array directly and use only a constant number of additional variables.

**Problem:** With `N = 100,000` and `K = 100,000`, this approach is too slow.

We need something better.

## **Approach 2: Optimal — Greedy + Max Heap**

This is the expected solution for this problem.

### **Intuition**

Instead of searching through every class for every extra student, maintain all classes in a Max Heap.

The heap is ordered by marginal gain.

The class with the highest marginal gain stays at the top.

Every time we assign a student:

1. Extract the best class.
2. Update its pass and total counts.
3. Recalculate its gain.
4. Insert it back.

### **Java 24 Solution**

We will use a Java `record` to represent a class and its current marginal gain.

```java

import java.util.PriorityQueue;

class Solution {

    // Immutable representation of a class.
    //
    // pass  = number of students who pass.
    // total = total number of students.
    // gain  = improvement in pass ratio if one more
    //         guaranteed-passing student joins this class.
    //
    // Records are useful here because each heap entry
    // represents a snapshot of a class's current state.
    private record ClassInfo(
            int pass,
            int total,
            double gain
    ) {}

    // Calculates the marginal gain of assigning
    // one additional guaranteed-passing student.
    private double calculateGain(int pass, int total) {

        // Current ratio:
        // pass / total
        //
        // New ratio:
        // (pass + 1) / (total + 1)
        //
        // Gain:
        // (pass + 1) / (total + 1) - pass / total
        //
        // Simplified:
        // (total - pass) / (total * (total + 1))
        //
        // The cast to double is important because
        // we need floating-point division.

        return (double) (total - pass) /
                (total * (total + 1.0));
    }

    public double maxAverageRatio(
            int[][] classes,
            int extraStudents
    ) {

        int n = classes.length;

        // Java PriorityQueue is a MIN HEAP by default.
        //
        // We reverse the comparison using Double.compare
        // so that the class with the HIGHEST marginal gain
        // appears at the top.
        //
        // We compare only the gain because that determines
        // which class should receive the next student.

        PriorityQueue<ClassInfo> maxHeap =
                new PriorityQueue<>(
                        (a, b) -> Double.compare(b.gain(), a.gain())
                );

        // STEP 1: Initialize the heap.
        //
        // Calculate the marginal gain of every class
        // and insert it into the heap.
        //
        // Heap ordering:
        // Highest gain -> Top of heap.

        for (int[] clazz : classes) {

            int pass = clazz[0];
            int total = clazz[1];

            double gain = calculateGain(pass, total);

            maxHeap.offer(
                    new ClassInfo(pass, total, gain)
            );
        }

        // STEP 2: Distribute all extra students.
        //
        // Greedy decision:
        // Always assign the next student to the class
        // with the maximum CURRENT marginal gain.
        //
        // IMPORTANT:
        // After assigning a student, the gain changes.
        // Therefore, we must update and reinsert the class.

        for (int i = 0; i < extraStudents; i++) {

            // Remove the class with the highest marginal gain.
            ClassInfo best = maxHeap.poll();

            // Assign one guaranteed-passing student.
            int newPass = best.pass() + 1;
            int newTotal = best.total() + 1;

            // Calculate the new marginal gain.
            //
            // Notice that we calculate this AFTER updating
            // the pass and total counts.
            double newGain = calculateGain(
                    newPass,
                    newTotal
            );

            // Insert the updated class back into the heap.
            //
            // Its position will be determined by its
            // newly calculated marginal gain.
            maxHeap.offer(
                    new ClassInfo(
                            newPass,
                            newTotal,
                            newGain
                    )
            );
        }

        // STEP 3: Calculate the final average pass ratio.
        //
        // All extra students have now been assigned.
        // Every heap entry represents a class's final state.

        double totalPassRatio = 0.0;

        while (!maxHeap.isEmpty()) {

            ClassInfo current = maxHeap.poll();

            // Calculate the final pass ratio of this class.
            double ratio =
                    (double) current.pass() / current.total();

            totalPassRatio += ratio;
        }

        // Average = Sum of all class pass ratios / Number of classes.
        return totalPassRatio / n;
    }
}

```

# **5. Dry run of the optimal approach**

Input:

```
classes = new int[][] {
    {1, 2},
    {3, 5},
    {2, 2}
};

extraStudents = 2;
```

### **Step 1: Initialize the Max Heap**

Calculate the marginal gain for each class.

| Class | Pass | Total | Marginal Gain |
| ----- | ---- | ----- | ------------- |
| A     | 1    | 2     | 0.166667      |
| B     | 3    | 5     | 0.066667      |
| C     | 2    | 2     | 0.000000      |

Heap (conceptually):

```
             A (0.166667)
             /          \
    B (0.066667)       C (0.000000)
```

### **Step 2: Assign the first extra student**

Remove the top element.

```
Selected: A = [1, 2]
```

Assign one student:

```
A = [2, 3]
```

Calculate its new gain:

\\[ Gain = \frac{3-2}{3 \times 4} \\]

\\[ Gain = 0.083333 \\]

Reinsert A.

Updated heap:

| Class | Pass | Total | Marginal Gain |
| ----- | ---- | ----- | ------------- |
| A     | 2    | 3     | 0.083333      |
| B     | 3    | 5     | 0.066667      |
| C     | 2    | 2     | 0.000000      |

### **Step 3: Assign the second extra student**

Again, extract the class with the highest gain.

```
Selected: A = [2, 3]
```

Assign another student:

```
A = [3, 4]
```

Its new gain becomes:

\\[ Gain = \frac{4-3}{4 \times 5} \\]

\\[ Gain = 0.05 \\]

Reinsert it.

Final class states:

| Class | Pass | Total | Final Ratio |
| ----- | ---- | ----- | ----------- |
| A     | 3    | 4     | 0.75        |
| B     | 3    | 5     | 0.60        |
| C     | 2    | 2     | 1.00        |

### **Step 4: Calculate the final average**

\\[ Average = \frac{0.75+0.60+1.00}{3} \\]

\\[ \boxed{0.78333} \\]

Output:

```
0.7833333333
```

# **6. Why does the greedy approach work?**

This is an important interview discussion.

We are repeatedly choosing the class that produces the largest immediate improvement.

But why is this globally optimal?

The key observation is that **the marginal gain decreases as we add more students to the same class**.

Consider a class with `pass = p` and `total = t`.

Its marginal gain is:

\\[ G(p,t)=\frac{t-p}{t(t+1)} \\]

After adding one guaranteed-passing student:

\\[ G(p+1,t+1) = \frac{t-p}{(t+1)(t+2)} \\]

Since:

\\[ (t+1)(t+2)>t(t+1) \\]

we get:

\\[ G(p+1,t+1)\<G(p,t) \\]

Unless the gain is already zero, in which case it remains zero.

**Meaning:** The more extra students we assign to a class, the less benefit each subsequent student provides.

This is the diminishing marginal return property.

### **Why does this justify greedy?**

Think of each class as having a sequence of possible gains:

```
Class A: 0.1667 -> 0.0833 -> 0.0500 -> ...
Class B: 0.0667 -> 0.0500 -> 0.0400 -> ...
Class C: 0.0000 -> 0.0000 -> 0.0000 -> ...
```

Each sequence is decreasing.

We need to select exactly `K` gains across all classes.

The maximum possible total improvement is obtained by selecting the globally largest `K` available gains.

The Max Heap performs precisely this operation:

- It exposes the largest currently available gain.
- After selecting it, it exposes the next gain from that same class.
- It compares that new gain against all other classes' available gains.

Therefore, the greedy algorithm always selects the globally best next improvement.

This proves optimality.

# **7. Complexity analysis of the optimal approach**

Let:

- `N` = number of classes.
- `K` = number of extra students.

| Operation               | Time Complexity   |
| ----------------------- | ----------------- |
| Initialize heap         | \\(O(N \log N)\\) |
| Extract maximum         | \\(O(\log N)\\)   |
| Insert updated class    | \\(O(\log N)\\)   |
| Repeat for K students   | \\(O(K \log N)\\) |
| Calculate final average | \\(O(N \log N)\\) |

Total time complexity:

\\[ O(N\log N+K\log N+N\log N) \\]

Simplifying:

\\[ \boxed{O((N+K)\log N)} \\]

Space complexity:

\\[ \boxed{O(N)} \\]

Why?

The heap stores exactly one entry per class.

Each time we remove an entry, we insert its updated version. Therefore, the heap size never exceeds `N`.

**This comfortably handles the constraints of 100,000 classes and 100,000 extra students.**

# **8. Interviewer follow-up questions**

### **Q1. Why can't we simply assign extra students to the class with the lowest pass ratio?**

Because the lowest current pass ratio does not necessarily imply the highest marginal gain.

For example:

```
Class A = [1, 2]
Class B = [49, 100]
```

Class A has a ratio of `0.5`, while Class B has `0.49`.

Although B has a lower ratio, its marginal gain is:

```
A: 1 / (2 * 3)   = 0.166667
B: 51 / (100 * 101) = 0.00505
```

A is actually the better choice.

We must compare marginal gains, not current ratios.

### **Q2. Why do we recalculate the gain after every assignment?**

Because the marginal gain changes whenever we add a student.

The class that was previously the best choice might no longer be the best choice.

Failing to recalculate the gain can produce an incorrect distribution.

### **Q3. Why use&#x20;**`double`**&#x20;instead of&#x20;**`float`**?**

`double` provides approximately 15–16 decimal digits of precision, whereas `float` provides approximately 6–7.

Since the answer must be accurate within `10^-5`, `double` is the appropriate choice.

### **Q4. Can we use a TreeSet instead of PriorityQueue?**

Yes.

A `TreeSet` can maintain classes sorted by marginal gain, allowing us to remove the maximum and insert updated entries.

However:

- We must handle duplicate gains carefully.
- We need unique identifiers to distinguish classes with equal gains.
- It adds unnecessary complexity.

A `PriorityQueue` is simpler and more natural for this problem.

### **Q5. What happens if every class already has a 100% pass ratio?**

Every marginal gain is zero.

Assigning students anywhere will not change the average.

The algorithm still works correctly.

### **Q6. Can we optimize heap initialization?**

Yes.

Instead of inserting all elements individually in `O(N log N)`, we can first construct a collection of all entries and use the `PriorityQueue` collection constructor, which heapifies the collection in `O(N)` time.

This improves initialization, although the overall complexity remains:

\\[ O(N+K\log N) \\]

### **Q7. What is the most important pattern to remember?**

**Greedy + Max Heap based on marginal gain.**

Whenever a problem asks:

- We have multiple candidates.
- We repeatedly choose one candidate.
- Each choice produces some benefit.
- That benefit changes after choosing the candidate.
- We want to maximize the total benefit.

Think about:

1. Can I calculate the marginal gain?
2. Does the gain change after an operation?
3. Can a Max Heap efficiently maintain the candidate with the highest current gain?

If yes, Greedy + Priority Queue is a strong candidate.

# **9. Final interview summary**

| Approach                                    | Time Complexity      | Space Complexity |
| ------------------------------------------- | -------------------- | ---------------- |
| Brute Force Greedy                          | \\(O(NK)\\)          | \\(O(1)\\)       |
| Greedy + Max Heap                           | \\(O((N+K)\log N)\\) | \\(O(N)\\)       |
| Greedy + Heap with linear heap construction | \\(O(N+K\log N)\\)   | \\(O(N)\\)       |

**What you should remember:**

1. Don't choose the class with the lowest pass ratio.
2. Choose the class with the highest marginal gain.
3. Marginal gain is:

   \\[\
   \boxed{\frac{total-pass}{total(total+1)}}\
   \\]
4. Use a Max Heap to retrieve the best class efficiently.
5. After assigning a student, update the class and recalculate its gain.
6. Finally, calculate the average of all class ratios.

**One-line mental model:**

> Every extra student should go to the class where that student produces the greatest immediate improvement in the pass ratio. Use a Max Heap to make that decision efficiently.
