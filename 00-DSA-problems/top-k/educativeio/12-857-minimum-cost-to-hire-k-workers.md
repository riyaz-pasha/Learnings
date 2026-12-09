# **857. Minimum Cost to Hire K Workers**

**Difficulty:** Hard\
**Pattern:** Greedy + Sorting + Max Heap\
**Key technique:** Fix a ratio, then maintain the K smallest qualities using a Max Heap.

This is a classic problem where the optimal solution combines **sorting by wage-to-quality ratio and a max heap**.

## **0. Simplify the problem statement**

We have `n` workers.

Each worker has:

- `quality[i]`: How much work they contribute.
- `wage[i]`: Minimum money they expect to receive.

We need to hire **exactly K workers**.

There are two rules:

1. Every worker must receive at least their minimum expected wage.
2. Everyone must be paid using the same rate per unit of quality.

For example:

| Worker | Quality | Minimum wage | Minimum wage / quality |
| ------ | ------- | ------------ | ---------------------- |
| A      | 10      | 70           | 7                      |
| B      | 20      | 50           | 2.5                    |
| C      | 5       | 30           | 6                      |

If we hire A and C:

- A has quality 10 and must receive at least 70.
- C has quality 5 and must receive at least 30.

Because payment must be proportional to quality:

- A receives 70.
- C receives 35.

Total = 105.

**Our goal:** Find the group of exactly K workers with the minimum possible total payment.

## **1. Clarifying questions to ask the interviewer**

Before solving, clarify:

**Q1. Must we hire exactly K workers or at least K workers?**

Why: The problem explicitly says exactly K. Hiring additional workers could change the optimal result.

**Q2. Can workers receive more than their minimum wage?**

Why: Yes. The proportional payment rule might force some workers to receive more than their individual minimum wage.

**Q3. Can the answer be decimal?**

Why: Yes. Since payments are proportional, the answer can be fractional. We should use `double`.

**Q4. Is the input size large enough to require better than O(n²)?**

Why: Since `n <= 10^4`, an O(n log n) solution is preferable.

## **2. Core idea and intuition**

The most important observation is:

**Every worker in the group must receive the same wage-to-quality ratio.**

Let's understand this mathematically.

Suppose the common payment rate is `R`.

Then worker `i` receives:

\\[ payment_i = quality_i \times R \\]

But every worker must receive at least their minimum wage:

\\[ quality_i \times R \ge wage_i \\]

Rearranging:

\\[ R \ge \frac{wage_i}{quality_i} \\]

Therefore, for a selected group, the common rate must be at least the maximum wage-to-quality ratio among all selected workers.

So the minimum possible rate for a particular group is:

\\[ R = \max\left(\frac{wage_i}{quality_i}\right) \\]

And the total payment becomes:

\\[ Total = R \times \sum quality_i \\]

This gives us the fundamental formula:

\\[ \boxed{ Cost = \max(Ratio) \times Sum(Qualities) } \\]

Now the problem becomes:

**Find exactly K workers such that the maximum ratio multiplied by the sum of their qualities is minimized.**

### **The important greedy observation**

Suppose we sort workers by their wage-to-quality ratio in ascending order.

Imagine we are currently considering worker C, whose ratio is 6.

That means we can only consider workers with ratios less than or equal to 6 if we want C's ratio to be the maximum ratio.

Among those workers, what should we optimize?

We want the smallest possible sum of K qualities.

Therefore:

**For every possible maximum ratio, choose the K workers with the smallest qualities among all workers encountered so far.**

How do we efficiently maintain the K smallest qualities?

Use a **Max Heap**.

Why Max Heap?

Because we want to remove the largest quality whenever we have more than K workers.

The heap's root always contains the largest quality among the currently selected workers.

## **3. Visualize the optimal approach**

Our algorithm has two independent responsibilities:

1. Sorting determines the payment rate.
2. The Max Heap determines which K workers give us the smallest quality sum.

```
                 Workers
                    |
                    v
       Calculate wage / quality ratio
                    |
                    v
       Sort by ratio (ascending)
                    |
                    v
          Process workers one by one
                    |
                    v
          Add quality to Max Heap
                    |
                    v
             Heap size > K?
               /       \
             Yes        No
              |          |
              v          |
       Remove largest    |
          quality         |
               \         /
                v       v
          Heap size == K?
                    |
                   Yes
                    |
                    v
       Calculate ratio * quality sum
                    |
                    v
             Update minimum cost
```

### **Example walkthrough**

Input:

```
quality = [10, 20, 5]
wage    = [70, 50, 30]
k = 2
```

Calculate ratios:

| Worker | Quality | Wage | Ratio |
| ------ | ------- | ---- | ----- |
| A      | 10      | 70   | 7     |
| B      | 20      | 50   | 2.5   |
| C      | 5       | 30   | 6     |

Sort by ratio:

| Order | Worker | Quality | Ratio |
| ----- | ------ | ------- | ----- |
| 1     | B      | 20      | 2.5   |
| 2     | C      | 5       | 6     |
| 3     | A      | 10      | 7     |

We need K = 2.

**Iteration 1: Worker B**

- Add quality 20.
- Heap = `[20]`
- Size is less than K.
- Cannot calculate an answer yet.

**Iteration 2: Worker C**

- Add quality 5.
- Heap = `[20, 5]`
- Quality sum = 25.
- Current maximum ratio = 6.

Cost:

\\[ 6 \times 25 = 150 \\]

Current answer = 150.

**Iteration 3: Worker A**

- Add quality 10.
- Heap = `[20, 5, 10]`
- Heap size is 3, greater than K = 2.
- Remove the largest quality, which is 20.

Now:

- Heap = `[10, 5]`
- Quality sum = 15.
- Current maximum ratio = 7.

Cost:

\\[ 7 \times 15 = 105 \\]

Current answer = 105.

Final answer:

```
105.00000
```

Notice that we found the optimal group: A and C.

## **4. All possible solutions**

### **Approach 1: Brute Force — Generate all combinations**

**Idea:**

Try every possible combination of K workers.

For each combination:

1. Find the maximum wage-to-quality ratio.
2. Calculate the sum of qualities.
3. Multiply both values.
4. Update the minimum cost.

```java
import java.util.*;

class Solution {

    public double mincostToHireWorkers(
            int[] quality, int[] wage, int k) {

        int n = quality.length;

        double[] best = {Double.MAX_VALUE};

        // Generate all combinations of exactly K workers.
        backtrack(
            quality,
            wage,
            k,
            0,
            0,
            0,
            0.0,
            best
        );

        return best[0];
    }

    private void backtrack(
            int[] quality,
            int[] wage,
            int k,
            int start,
            int selected,
            int qualitySum,
            double maxRatio,
            double[] best) {

        // We have selected exactly K workers.
        if (selected == k) {

            // The minimum valid common rate is the
            // maximum wage-to-quality ratio.
            double cost = qualitySum * maxRatio;

            best[0] = Math.min(best[0], cost);
            return;
        }

        // Not enough remaining workers to complete the group.
        if (quality.length - start < k - selected) {
            return;
        }

        for (int i = start; i < quality.length; i++) {

            double ratio = (double) wage[i] / quality[i];

            // Select this worker.
            backtrack(
                quality,
                wage,
                k,
                i + 1,
                selected + 1,
                qualitySum + quality[i],
                Math.max(maxRatio, ratio),
                best
            );
        }
    }
}
```

**Complexity analysis:**

- Time: \\(O(\binom{n}{k} \times k)\\) in the straightforward combination-based analysis, including selection and evaluation.
- Auxiliary space: \\(O(k)\\) recursion depth.

Why inefficient?

The number of combinations can become enormous.

For example, when n = 10,000 and k = 5,000, brute force is completely impractical.

### **Approach 2: Sorting + Brute Force over K-sized groups**

We can improve our reasoning by sorting workers by ratio first.

However, we could still enumerate combinations of K workers.

This does not fundamentally solve the combinatorial explosion.

The important optimization is to avoid generating combinations altogether.

### **Approach 3: Optimal — Sorting + Max Heap**

This is the solution expected in a senior-level interview.

**Key observations:**

1. Sort workers by wage-to-quality ratio.
2. The current worker's ratio represents the maximum allowed ratio for the selected group.
3. Maintain the K smallest qualities among all workers processed so far.
4. Calculate the cost whenever the heap contains exactly K workers.

### **Java 24 solution**

```java

import java.util.*;

class Solution {

    // A record keeps each worker's information together.
    // Records are immutable and provide concise data carriers.
    private record Worker(
        int quality,
        int wage,
        double ratio
    ) {}

    public double mincostToHireWorkers(
            int[] quality,
            int[] wage,
            int k) {

        int n = quality.length;

        // --------------------------------------------------
        // STEP 1: Build workers with their wage/quality ratio.
        // --------------------------------------------------

        Worker[] workers = new Worker[n];

        for (int i = 0; i < n; i++) {

            double ratio = (double) wage[i] / quality[i];

            workers[i] = new Worker(
                quality[i],
                wage[i],
                ratio
            );
        }

        // --------------------------------------------------
        // STEP 2: Sort workers by ratio in ascending order.
        // --------------------------------------------------

        // Why?
        // When processing worker i, every previously processed
        // worker has a ratio <= worker i's ratio.
        //
        // Therefore, worker i's ratio is the maximum ratio
        // for any group formed using the processed workers.
        //
        // This gives us the minimum common payment rate
        // required for that group.

        Arrays.sort(
            workers,
            Comparator.comparingDouble(Worker::ratio)
        );

        // --------------------------------------------------
        // STEP 3: Create a Max Heap based on quality.
        // --------------------------------------------------

        // Java PriorityQueue is a Min Heap by default.
        // Reverse the comparator to create a Max Heap.
        //
        // The root always contains the largest quality.
        //
        // We need the K smallest qualities, so whenever
        // heap size exceeds K, remove the largest quality.

        PriorityQueue<Integer> maxHeap =
            new PriorityQueue<>(Comparator.reverseOrder());

        // Maintains the sum of qualities currently in the heap.
        long qualitySum = 0;

        // Stores the minimum total payment found so far.
        double minCost = Double.MAX_VALUE;

        // --------------------------------------------------
        // STEP 4: Process workers in ascending ratio order.
        // --------------------------------------------------

        for (Worker worker : workers) {

            // Add current worker's quality.
            maxHeap.offer(worker.quality());

            qualitySum += worker.quality();

            // --------------------------------------------------
            // STEP 5: Maintain exactly K smallest qualities.
            // --------------------------------------------------

            // If more than K workers are present,
            // remove the worker with the largest quality.
            //
            // Why?
            // For the current maximum ratio, we want
            // the smallest possible sum of K qualities.
            //
            // Removing the largest quality greedily
            // maintains those K smallest qualities.

            if (maxHeap.size() > k) {

                qualitySum -= maxHeap.poll();
            }

            // --------------------------------------------------
            // STEP 6: Calculate the cost when we have K workers.
            // --------------------------------------------------

            if (maxHeap.size() == k) {

                // Current worker's ratio is the maximum ratio
                // among all workers processed so far.
                //
                // Minimum common payment rate = current ratio.
                //
                // Total payment =
                // maximum ratio * sum of K smallest qualities.

                double currentCost =
                    worker.ratio() * qualitySum;

                // Update the global minimum.
                minCost = Math.min(minCost, currentCost);
            }
        }

        return minCost;
    }
}

```

## **5. Why does the greedy approach work?**

This is the most important part to explain in an interview.

We need to establish two facts.

**Fact 1: The maximum ratio determines the minimum payment rate.**

For any selected group S:

\\[ R \ge \frac{wage_i}{quality_i} \\]

for every worker in S.

Therefore:

\\[ R = \max\_{i \in S}\frac{wage_i}{quality_i} \\]

is the cheapest possible common payment rate.

**Fact 2: For a fixed maximum ratio, selecting the K smallest qualities is optimal.**

Suppose the maximum ratio is fixed at R.

The total cost is:

\\[ Cost = R \times \sum quality_i \\]

Since R is fixed and positive, minimizing cost is equivalent to minimizing the sum of qualities.

Therefore, selecting the K smallest qualities among eligible workers is optimal.

Our sorted traversal considers every possible maximum ratio.

When we reach worker i, all previously processed workers have ratios no greater than the current worker's ratio.

The Max Heap gives us the K smallest qualities among those workers.

Thus, we evaluate the optimal group for every possible maximum ratio.

Taking the minimum across all iterations gives the global optimum.

## **6. Edge cases to watch out for**

| Edge case                            | Expected behavior                                                 |
| ------------------------------------ | ----------------------------------------------------------------- |
| k = 1                                | Choose the worker with minimum wage because quality cancels out.  |
| k = n                                | All workers must be hired; use the maximum ratio across everyone. |
| All ratios equal                     | Choose the K smallest qualities.                                  |
| All qualities equal                  | Choose workers with the K smallest wage requirements.             |
| Multiple workers have the same ratio | Any ordering among equal ratios works.                            |
| Large quality sum                    | Use `long` to avoid integer overflow.                             |
| Fractional payment                   | Use `double` for the final answer.                                |

**Important Java detail:**

Always write:

```
double ratio = (double) wage[i] / quality[i];
```

Do not write:

```
double ratio = wage[i] / quality[i];
```

The second expression performs integer division before converting the result to `double`.

## **7. Complexity analysis**

Let:

- N = number of workers.
- K = number of workers to hire.

| Operation            | Time complexity |
| -------------------- | --------------- |
| Build worker objects | O(N)            |
| Calculate ratios     | O(N)            |
| Sort workers         | O(N log N)      |
| Insert into heap     | O(log K)        |
| Remove from heap     | O(log K)        |
| Process all workers  | O(N log K)      |

**Overall time complexity:**

\\[ \boxed{O(N\log N + N\log K)} \\]

Since K cannot exceed N:

\\[ \boxed{O(N\log N)} \\]

**Space complexity:**

- Worker array: O(N).
- Max Heap: O(K).
- Sorting auxiliary space: implementation-dependent, typically O(N) worst case for object sorting.

Overall:

\\[ \boxed{O(N)} \\]

This comfortably handles N = 10,000.

## **8. Interviewer follow-up questions**

**Q1. Why do we sort by ratio instead of wage or quality?**

Because the maximum wage-to-quality ratio determines the minimum common payment rate. Sorting by ratio allows us to consider every possible maximum rate systematically.

**Q2. Why use a Max Heap instead of a Min Heap?**

We need to maintain the K smallest qualities. When a new worker arrives and the heap exceeds K, we must remove the largest quality. A Max Heap gives O(log K) removal of that element.

**Q3. Why not simply choose the K workers with the smallest qualities overall?**

Because the payment rate also matters.

A worker with a very high wage-to-quality ratio can force the entire group to receive a higher rate.

We must optimize both the quality sum and the maximum ratio.

**Q4. Why is the current worker's ratio the maximum ratio?**

Because workers are processed in ascending ratio order. Every previously processed worker has a ratio less than or equal to the current worker's ratio.

**Q5. What happens when two workers have the same ratio?**

Nothing special. Both workers have the same payment rate requirement. Either processing order is valid.

**Q6. Can we use a TreeMap instead of a Max Heap?**

Yes, but it is unnecessary. A Max Heap directly supports our required operations: insert a quality, inspect the maximum, and remove the maximum.

**Q7. Why do we use a long for qualitySum?**

To protect against integer overflow when summing worker qualities. Although the current constraints are relatively small, using `long` is good defensive programming.

**Q8. Can we optimize the solution further?**

The solution already achieves O(N log N), which is asymptotically optimal for this sorting-based approach. The heap operations are also efficient.

## **9. What to remember for interviews**

This problem is an excellent example of combining sorting with a heap.

Remember this reusable pattern:

| Situation                                      | Technique                            |
| ---------------------------------------------- | ------------------------------------ |
| A sorted value determines a constraint or cost | Sort by that value                   |
| Need K smallest elements dynamically           | Max Heap                             |
| Need K largest elements dynamically            | Min Heap                             |
| Need the sum of selected elements              | Maintain a running sum               |
| Need minimum cost across possible constraints  | Evaluate and update a global minimum |

**The one-line mental model:**

> Sort by wage/quality ratio to fix the payment rate, then use a Max Heap to maintain the K smallest qualities and minimize the total payment.

This is the key insight behind LeetCode 857.
