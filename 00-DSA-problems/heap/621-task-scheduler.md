# **621. Task Scheduler**

**Difficulty:** Medium\
**Pattern:** Greedy + Frequency Counting / Max Heap\
**Key insight:** Schedule the most frequent tasks first and use idle intervals only when necessary.

## **0. Simplify the problem**

We are given:

- `tasks`: An array of tasks represented by uppercase letters (`A-Z`).
- `n`: The minimum number of intervals that must exist between two executions of the same task.

We need to return the **minimum number of CPU intervals** required to execute all tasks.

Each interval can:

1. Execute one task.
2. Remain idle.

### **Example**

```
tasks = ["A","A","A","B","B","B"]
n = 2
```

We cannot execute `A` again until at least two intervals have passed.

A valid schedule:

```
Interval:  1   2     3     4   5     6     7   8
Task:      A   B   idle    A   B   idle    A   B
```

Answer: `8`

Notice that idle intervals are unavoidable because we don't have enough different tasks to fill the gaps.

## **1. Clarifying questions to ask the interviewer**

| Question                                                            | Why clarify?                                        |
| ------------------------------------------------------------------- | --------------------------------------------------- |
| Can tasks execute in any order?                                     | Determines whether we can use greedy scheduling.    |
| Can an interval be idle?                                            | Confirms that idle intervals are allowed.           |
| Does `n` represent the number of intervals between identical tasks? | Avoids off-by-one errors.                           |
| Are task labels limited to uppercase English letters?               | Allows a fixed-size frequency array of 26 elements. |
| Can `n = 0`?                                                        | When zero, there are no cooldown restrictions.      |

The problem explicitly answers these questions, but mentioning them demonstrates good interview communication.

## **2. Core intuition: Most frequent task determines the schedule**

The most important observation:

**The task with the highest frequency creates the most scheduling restrictions.**

Suppose:

```
A = 3
B = 3
C = 1

n = 2
```

We have three occurrences of `A` and `B`.

We can construct a schedule by placing the most frequent tasks first:

```
A B _ | A B _ | A B
```

Here:

- `_` represents an idle interval.
- Each repeated task has two intervals between executions.
- There are three occurrences of the most frequent task.

The schedule length is 8.

### **Deriving the mathematical formula**

Let:

- `maxFreq` = Maximum frequency of any task.
- `maxCount` = Number of task types having that maximum frequency.
- `N` = Total number of tasks.
- `n` = Cooldown interval.

Imagine the most frequent task appears `maxFreq` times.

We need to create `maxFreq - 1` gaps between its occurrences.

Each gap must have:

```
n + 1 intervals
```

Why `n + 1`?

Because the gap consists of:

- One interval for another task (or a placeholder).
- `n` additional intervals before the same task can execute again.

The arrangement looks like:

```
A _ _ | A _ _ | A
```

For `n = 2`:

```
A B C | A B C | A
```

There are `maxFreq - 1` full blocks, each having `n + 1` positions.

The last occurrence of the most frequent task forms the final part.

Therefore:

\\[ \text{FrameLength} = (maxFreq-1)(n+1)+maxCount \\]

Why add `maxCount`?

Because multiple tasks may share the maximum frequency.

Example:

```
A = 3
B = 3
```

We can arrange:

```
A B _ | A B _ | A B
```

Both `A` and `B` must occupy the final frequency layer.

Thus, we add `maxCount`.

However, we cannot always use idle intervals.

If there are enough different tasks, we can fill every interval.

Therefore, the final answer is:

\\[ \boxed{ \text{Answer} = \max(N,(maxFreq-1)(n+1)+maxCount) } \\]

This is the optimal mathematical solution.

## **3. Visualizing the formula**

Example:

```
tasks = ["A","A","A","B","B","B"]
n = 2
```

Frequency table:

```
A -> 3
B -> 3
```

Therefore:

```
maxFreq  = 3
maxCount = 2
N        = 6
n        = 2
```

Calculate:

```
FrameLength = (3 - 1) * (2 + 1) + 2
            = 2 * 3 + 2
            = 8

Answer = max(6, 8)
       = 8
```

Another example:

```
tasks = ["A","B","C","D"]
n = 2
```

Here:

```
maxFreq = 1
maxCount = 4
N = 4
```

Formula:

```
FrameLength = (1 - 1) * 3 + 4
            = 4

Answer = max(4, 4)
       = 4
```

No idle intervals are required.

# **4. All possible solutions (Java 24)**

## **Approach 1: Brute Force — Simulate every possible scheduling choice**

**Mental model:** At every interval, try every currently available task and choose a schedule that finishes in the minimum time.

We can use backtracking with memoization.

The state consists of:

- Remaining frequency of every task.
- Cooldown remaining for every task.

For each state, try every task whose cooldown is zero.

This is conceptually useful but computationally expensive.

```java
import java.util.*;

class Solution {

    /*
     * BRUTE FORCE: BACKTRACKING
     *
     * Idea:
     * 1. Track remaining occurrences of each task.
     * 2. Track cooldown remaining for each task.
     * 3. At each interval, try every available task.
     * 4. If no task is available, execute an idle interval.
     * 5. Return the minimum completion time.
     *
     * Memoization can avoid recalculating identical states.
     *
     * Time Complexity:
     * Exponential in the number of tasks in the general case.
     * Every scheduling choice can create another recursive branch.
     *
     * Space Complexity:
     * O(N * numberOfStates) for recursion and memoization.
     *
     * This approach is not practical for N = 10^4.
     */

    private int dfs(
            int[] remaining,
            int[] cooldown,
            int totalRemaining,
            int n,
            Map<String, Integer> memo
    ) {

        if (totalRemaining == 0) {
            return 0;
        }

        // Encode the current state for memoization.
        String key = Arrays.toString(remaining)
                   + Arrays.toString(cooldown);

        if (memo.containsKey(key)) {
            return memo.get(key);
        }

        int best = Integer.MAX_VALUE;
        boolean executed = false;

        for (int task = 0; task < 26; task++) {

            if (remaining[task] == 0 || cooldown[task] > 0) {
                continue;
            }

            executed = true;

            remaining[task]--;

            // Time passes by one interval.
            // All existing cooldowns decrease by one.
            int[] nextCooldown = cooldown.clone();

            for (int i = 0; i < 26; i++) {
                nextCooldown[i] = Math.max(0, nextCooldown[i] - 1);
            }

            // The executed task receives a cooldown of n.
            nextCooldown[task] = n;

            int current = 1 + dfs(
                    remaining,
                    nextCooldown,
                    totalRemaining - 1,
                    n,
                    memo
            );

            best = Math.min(best, current);

            remaining[task]++;
        }

        if (!executed) {

            int[] nextCooldown = cooldown.clone();

            for (int i = 0; i < 26; i++) {
                nextCooldown[i] = Math.max(0, nextCooldown[i] - 1);
            }

            best = 1 + dfs(
                    remaining,
                    nextCooldown,
                    totalRemaining,
                    n,
                    memo
            );
        }

        memo.put(key, best);

        return best;
    }
}
```

**Interview note:** This is a conceptual brute-force approach, not something we would implement for the given constraints. The number of possible states makes it impractical.

## **Approach 2: Greedy + Max Heap (PriorityQueue)**

This is an intuitive simulation-based solution.

### **Mental model**

At every interval:

1. Pick the task with the highest remaining frequency.
2. Execute it.
3. Decrease its frequency.
4. Put it into a temporary cooldown queue.
5. Once its cooldown expires, make it available again.

Why use a max heap?

Because we want to execute the task with the highest remaining frequency first.

Why a cooldown queue?

Because a task that has just executed cannot be selected again until its cooldown expires.

### **Java 24 solution**

```java
import java.util.*;

class Solution {

    public int leastInterval(char[] tasks, int n) {

        /*
         * GREEDY + MAX HEAP
         *
         * Step 1: Count the frequency of every task.
         *
         * Since there are only 26 uppercase English letters,
         * we use a fixed-size array.
         *
         * Time: O(N)
         * Space: O(26) = O(1)
         */

        int[] frequency = new int[26];

        for (char task : tasks) {
            frequency[task - 'A']++;
        }

        /*
         * Step 2: Create a max heap.
         *
         * Higher frequency tasks receive higher priority.
         *
         * The heap stores remaining task frequencies.
         *
         * Time to construct: O(26 log 26)
         * Space: O(26)
         */

        PriorityQueue<Integer> maxHeap =
                new PriorityQueue<>(Comparator.reverseOrder());

        for (int freq : frequency) {
            if (freq > 0) {
                maxHeap.offer(freq);
            }
        }

        /*
         * Step 3: Maintain a cooldown queue.
         *
         * Each entry stores:
         *
         * remaining frequency of task
         * time when the task becomes available again
         *
         * We use a record because it makes the data structure
         * explicit and readable in modern Java.
         */

        record CoolingTask(int remaining, int availableAt) {}

        Queue<CoolingTask> coolingQueue = new ArrayDeque<>();

        int time = 0;

        /*
         * Step 4: Simulate CPU intervals.
         *
         * At each interval:
         * - Release tasks whose cooldown has expired.
         * - Execute the highest-frequency available task.
         * - Otherwise, CPU remains idle.
         */

        while (!maxHeap.isEmpty() || !coolingQueue.isEmpty()) {

            time++;

            // Release all tasks whose cooldown has expired.
            while (!coolingQueue.isEmpty()
                    && coolingQueue.peek().availableAt() <= time) {

                CoolingTask ready = coolingQueue.poll();

                maxHeap.offer(ready.remaining());
            }

            // Execute the highest-frequency available task.
            if (!maxHeap.isEmpty()) {

                int remaining = maxHeap.poll();

                remaining--;

                // If the task still has occurrences remaining,
                // move it into cooldown.
                if (remaining > 0) {

                    coolingQueue.offer(
                            new CoolingTask(
                                    remaining,
                                    time + n + 1
                            )
                    );
                }
            }

            /*
             * If maxHeap is empty, the current interval is idle.
             *
             * We still increment time because idle intervals
             * count toward the total execution time.
             */
        }

        return time;
    }
}
```

### **Complexity analysis**

Let:

- `N` = Total number of tasks.
- `K` = Number of distinct task types (at most 26).

| Operation                 | Complexity |
| ------------------------- | ---------- |
| Frequency counting        | O(N)       |
| Heap construction         | O(K log K) |
| Heap insertion/removal    | O(log K)   |
| Cooldown queue operations | O(1)       |

Each task is inserted into and removed from the heap at most once per execution.

Therefore:

- **Time:** O(N log K)
- **Space:** O(K)

Since `K <= 26`, this is effectively O(N) time and O(1) auxiliary space for this particular problem.

**Important:** The simulation may iterate through idle intervals too, but the total number of intervals is bounded by O(N × (n + 1)) in this approach's general parameterization. With the given `n <= 100`, it remains practical.

## **Approach 3: Optimal — Frequency Counting + Mathematical Greedy**

This is the solution I would recommend presenting in an interview.

### **Mental model**

We don't actually need to simulate every CPU interval.

Instead, we calculate the minimum number of intervals mathematically.

The most frequent task determines the minimum spacing structure.

Other tasks either:

- Fill the available gaps.
- Or leave some idle intervals.

Hence:

\\[ \boxed{ \max(N,(maxFreq-1)(n+1)+maxCount) } \\]

### **Java 24 solution**

```java

class Solution {

    public int leastInterval(char[] tasks, int n) {

        /*
         * OPTIMAL APPROACH:
         * FREQUENCY COUNTING + MATHEMATICAL GREEDY
         *
         * Intuition:
         *
         * The most frequent task creates the strongest
         * cooldown restrictions.
         *
         * We construct an imaginary scheduling frame using
         * the maximum frequency.
         *
         * Example:
         *
         * tasks = A A A B B B
         * n = 2
         *
         * Frequencies:
         * A = 3
         * B = 3
         *
         * One valid arrangement:
         *
         * A B _ | A B _ | A B
         *
         * Total = 8 intervals.
         *
         * --------------------------------------------------
         * STEP 1: Count frequencies.
         * --------------------------------------------------
         *
         * There are only 26 possible task labels.
         *
         * Therefore, a fixed-size array is sufficient.
         *
         * Time: O(N)
         * Space: O(26) = O(1)
         */

        int[] frequency = new int[26];

        for (char task : tasks) {
            frequency[task - 'A']++;
        }

        /*
         * --------------------------------------------------
         * STEP 2: Find maximum frequency.
         * --------------------------------------------------
         *
         * maxFreq:
         * Maximum number of occurrences of any task.
         *
         * Example:
         * A = 3, B = 3, C = 2
         *
         * maxFreq = 3
         *
         * Time: O(26) = O(1)
         */

        int maxFreq = 0;

        for (int freq : frequency) {
            maxFreq = Math.max(maxFreq, freq);
        }

        /*
         * --------------------------------------------------
         * STEP 3: Count how many tasks have maxFreq.
         * --------------------------------------------------
         *
         * Example:
         * A = 3, B = 3, C = 2
         *
         * maxCount = 2
         *
         * Why is this important?
         *
         * All tasks having maximum frequency must occupy
         * the final frequency layer.
         *
         * For example:
         *
         * A B _ | A B _ | A B
         *
         * Both A and B occupy the final layer.
         *
         * Time: O(26) = O(1)
         */

        int maxCount = 0;

        for (int freq : frequency) {

            if (freq == maxFreq) {
                maxCount++;
            }
        }

        /*
         * --------------------------------------------------
         * STEP 4: Calculate the minimum scheduling frame.
         * --------------------------------------------------
         *
         * Formula:
         *
         * (maxFreq - 1) * (n + 1) + maxCount
         *
         * Explanation:
         *
         * maxFreq - 1:
         * Number of gaps between occurrences of the
         * most frequent task.
         *
         * n + 1:
         * Number of positions in each complete scheduling
         * block, including the task itself.
         *
         * maxCount:
         * Number of tasks that share the maximum frequency.
         *
         * Example:
         *
         * maxFreq = 3
         * maxCount = 2
         * n = 2
         *
         * Frame:
         *
         * A B _ | A B _ | A B
         *
         * Frame length:
         *
         * (3 - 1) * (2 + 1) + 2
         * = 2 * 3 + 2
         * = 8
         *
         * --------------------------------------------------
         * STEP 5: Compare with total number of tasks.
         * --------------------------------------------------
         *
         * Why do we use Math.max()?
         *
         * The formula represents the minimum frame required
         * by the most frequent tasks.
         *
         * However, if we have enough other tasks, we can
         * fill all idle positions.
         *
         * In that situation, the actual answer is simply N.
         *
         * Therefore:
         *
         * Answer = max(N, frameLength)
         *
         * Time: O(1)
         */

        int frameLength =
                (maxFreq - 1) * (n + 1) + maxCount;

        return Math.max(tasks.length, frameLength);
    }
}

```

### **Complexity analysis**

Let `N` be the total number of tasks and `K = 26`.

| Operation                 | Time |
| ------------------------- | ---- |
| Build frequency array     | O(N) |
| Find maximum frequency    | O(K) |
| Count maximum frequencies | O(K) |
| Calculate result          | O(1) |

**Overall:**

- Time Complexity: O(N + 26) = **O(N)**
- Auxiliary Space Complexity: O(26) = **O(1)**

This is optimal because we must inspect every task at least once.

## **5. Edge cases to watch out for**

| Input                            | Expected output | Explanation                            |
| -------------------------------- | --------------- | -------------------------------------- |
| `["A"], n=0`                     | 1               | Only one task                          |
| `["A","A","A"], n=0`             | 3               | No cooldown                            |
| `["A","B","C"], n=2`             | 3               | All tasks are different                |
| `["A","A","A","A"], n=2`         | 10              | Two idle intervals between repetitions |
| `["A","A","B","B"], n=2`         | 5               | Multiple maximum-frequency tasks       |
| `["A","B","C","D"], n=10`        | 4               | No repeated task                       |
| `["A","A","A","B","B","B"], n=2` | 8               | Classic example                        |

**Common mistakes:**

1. Using `n` instead of `n + 1` in the formula.
2. Forgetting to count all tasks sharing the maximum frequency.
3. Returning only the calculated frame length without comparing it with `tasks.length`.
4. Confusing the number of intervals between repeated tasks with the number of positions in a scheduling block.

## **6. Interviewer follow-up questions**

**Q1. Why do we need&#x20;**`maxCount`**&#x20;in the formula?**

Because multiple tasks can have the same maximum frequency.

For example:

```
A = 3
B = 3
```

Both tasks must occupy the final frequency layer.

Without `maxCount`, we would underestimate the required schedule length.

**Q2. Why do we use&#x20;**`Math.max(N, frameLength)`**?**

Because the frame calculation accounts for cooldown restrictions.

If enough different tasks exist, they can fill the idle slots.

The CPU cannot finish in fewer than `N` intervals because every task requires one interval.

Therefore, the answer must be at least `N`.

**Q3. What happens when&#x20;**`n = 0`**?**

There are no cooldown restrictions.

The answer is simply:

```
tasks.length
```

The mathematical formula also handles this case correctly.

**Q4. Why is the greedy approach correct?**

The most frequent tasks impose the strongest spacing requirements.

The mathematical arrangement creates the minimum possible schedule dictated by those tasks.

All remaining tasks can be placed into available positions. If there are insufficient tasks to fill those positions, idle intervals are necessary.

Thus, the maximum of the frame length and total task count gives the optimal answer.

**Q5. Can we solve this using only a sorting algorithm?**

Yes.

We could sort the frequencies in descending order and identify:

- The maximum frequency.
- How many frequencies equal the maximum.

But sorting 26 elements is unnecessary. A simple frequency array traversal is more efficient.

**Q6. What if task labels are not limited to 26 uppercase letters?**

We can replace the frequency array with a `HashMap<Character, Integer>` or a more general map keyed by task type.

The greedy formula remains unchanged.

## **7. Final interview comparison**

| Approach            | Time Complexity | Space Complexity | Recommendation           |
| ------------------- | --------------- | ---------------- | ------------------------ |
| Backtracking        | Exponential     | Exponential      | Conceptual only          |
| Greedy + Max Heap   | O(N log K)      | O(K)             | Good simulation approach |
| Frequency + Formula | O(N)            | O(1)             | **Best solution**        |

### **What I would say in the interview**

"I'll first count the frequency of each task. The most frequent task determines the minimum spacing structure because it creates the strongest cooldown constraints.

I'll find the maximum frequency and count how many tasks share that frequency.

Using these values, I can calculate the minimum scheduling frame as `(maxFreq - 1) * (n + 1) + maxCount`.

However, if we have enough other tasks to fill all idle positions, the actual execution time is just the total number of tasks.

Therefore, the answer is the maximum of the total task count and the calculated frame length.

This gives us O(N) time and O(1) auxiliary space because there are only 26 possible task types."

**My recommendation:** Master the mathematical formula first. Understand the max-heap simulation second. The formula is the optimal solution expected in a strong LeetCode interview.













































-----------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------
















# **621. Task Scheduler — Greedy + Max Heap (Detailed Explanation)**

Let's understand this approach from scratch. The key is to understand **why we use a Max Heap, why we need a Cooldown Queue, and how CPU time moves forward.**

## **1. First understand the problem**

Suppose:

```
tasks = ['A', 'A', 'A', 'B', 'B', 'B'];
n = 2;
```

Rules:

- We can execute only one task per interval.
- After executing `A`, we cannot execute `A` again for the next 2 intervals.
- We can execute other tasks or remain idle.

One valid schedule:

```
Time:  1   2     3     4   5     6     7   8
       A   B   idle    A   B   idle    A   B
```

Answer = `8`.

Our goal is to construct a schedule that finishes in minimum time.

## **2. Core intuition: Why Greedy?**

Imagine we have these remaining tasks:

```
A = 4
B = 3
C = 2
D = 1
```

Which task should we execute first?

We should prefer `A`, because it appears most frequently.

**Why?**

Because the most frequent task has the highest chance of causing idle intervals.

If we postpone `A`, we might run out of other tasks while `A` is still waiting for its cooldown.

Therefore:

> Always prioritize the available task having the highest remaining frequency.

This is exactly what a **Max Heap** does.

But there is one problem.

After executing `A`, we cannot immediately execute `A` again.

We need another data structure to remember when `A` becomes available.

That's where the **Cooldown Queue** comes in.

We need two data structures:

| Data structure | Responsibility                                           |
| -------------- | -------------------------------------------------------- |
| Max Heap       | Stores available tasks, highest frequency first          |
| Cooldown Queue | Stores tasks temporarily unavailable because of cooldown |

## **3. Understand the two data structures**

### **A. Max Heap**

Suppose our frequencies are:

```
A = 3
B = 2
C = 1
```

Our Max Heap contains:

```
        3 (A)
       /     \
    2 (B)   1 (C)
```

We always remove the highest frequency task.

For example:

```
PriorityQueue<Integer> maxHeap =
        new PriorityQueue<>(Comparator.reverseOrder());
```

This is a max heap.

One implementation detail: our earlier code stores only frequencies, not task labels. That's sufficient for calculating the minimum time because tasks with identical frequencies are interchangeable.

### **B. Cooldown Queue**

Suppose we execute `A` at time `1`, and `n = 2`.

When can we execute `A` again?

```
Time 1: A executes
Time 2: Cooldown
Time 3: Cooldown
Time 4: A can execute again
```

Therefore:

```
availableAt = currentTime + n + 1;
```

For our example:

```
availableAt = 1 + 2 + 1;
// 4
```

We store this information in a record:

```
record CoolingTask(int remaining, int availableAt) {}
```

For example:

```
Cooling Queue:

[
    (2, 4)
]
```

Meaning:

- Two occurrences of this task remain.
- It becomes available at time 4.

We don't need to store its label because we only care about the remaining frequency.

## **4. Let's dry run the complete algorithm**

Input:

```
tasks = ['A', 'A', 'A', 'B', 'B', 'B'];
n = 2;
```

Initial frequencies:

```
A = 3
B = 3
```

Initial data structures:

```
Max Heap:
[3, 3]

Cooldown Queue:
[]

Time = 0
```

For clarity, assume the first `3` represents A and the second represents B.

### **Iteration 1 — Time = 1**

Take the highest-frequency task from the heap.

```
Max Heap: [3, 3]
```

Execute A.

Its remaining frequency becomes:

```
A = 2
```

A cannot execute again until time 4.

Move it to the cooldown queue.

```
Max Heap:
[3]

Cooldown Queue:
[(A, 2, 4)]

Time = 1
```

Here `(A, 2, 4)` means:

```
Task = A
Remaining frequency = 2
Available at = 4
```

### **Iteration 2 — Time = 2**

A is still cooling down.

But B is available.

Execute B.

```
B = 2
```

B becomes available at:

```
2 + 2 + 1 = 5
```

Data structures:

```
Max Heap:
[]

Cooldown Queue:
[
    (A, 2, 4),
    (B, 2, 5)
]

Time = 2
```

### **Iteration 3 — Time = 3**

Check the cooldown queue.

```
A availableAt = 4
B availableAt = 5
```

Neither task is available.

Max Heap is empty.

What should the CPU do?

**Remain idle.**

We still increment time.

```
Max Heap:
[]

Cooldown Queue:
[
    (A, 2, 4),
    (B, 2, 5)
]

Time = 3
```

This is an important point:

Even when no task executes, CPU time must advance.

### **Iteration 4 — Time = 4**

Check the cooldown queue.

A has:

```
availableAt = 4
```

Since:

```
availableAt <= time
```

A is ready.

Remove A from the cooldown queue and insert it into the Max Heap.

```
Max Heap:
[2]

Cooldown Queue:
[
    (B, 2, 5)
]
```

Execute A.

Its remaining frequency becomes:

```
A = 1
```

It becomes available again at:

```
4 + 2 + 1 = 7
```

Updated structures:

```
Max Heap:
[]

Cooldown Queue:
[
    (B, 2, 5),
    (A, 1, 7)
]

Time = 4
```

### **Iteration 5 — Time = 5**

B becomes available.

Move B from the cooldown queue to the Max Heap.

Execute B.

```
B = 1
```

Its next available time:

```
5 + 2 + 1 = 8
```

Updated structures:

```
Max Heap:
[]

Cooldown Queue:
[
    (A, 1, 7),
    (B, 1, 8)
]

Time = 5
```

### **Iteration 6 — Time = 6**

Neither task is available.

Therefore, CPU remains idle.

```
Time = 6
```

### **Iteration 7 — Time = 7**

A becomes available.

Execute A.

Its remaining frequency becomes zero.

We don't put it back into the cooldown queue because no more A tasks remain.

```
Max Heap:
[]

Cooldown Queue:
[
    (B, 1, 8)
]

Time = 7
```

### **Iteration 8 — Time = 8**

B becomes available.

Execute B.

Its remaining frequency becomes zero.

```
Max Heap:
[]

Cooldown Queue:
[]

Time = 8
```

Both data structures are empty.

We are done!

**Final Answer = 8**

### **Complete dry-run visualization**

```
Time:          1   2     3     4   5     6     7   8
Execution:     A   B   IDLE    A   B   IDLE    A   B
```

# **5. Complete Java 24 solution with detailed comments**

This is the implementation I recommend understanding and remembering.

```java

import java.util.*;

class Solution {

    public int leastInterval(char[] tasks, int n) {

        /*
         * STEP 1: FREQUENCY COUNTING
         *
         * Count how many times each task appears.
         *
         * Example:
         * A, A, A, B, B, B
         *
         * frequency[A] = 3
         * frequency[B] = 3
         *
         * There are only 26 uppercase English letters.
         *
         * Time: O(N)
         * Space: O(26) = O(1)
         */

        int[] frequency = new int[26];

        for (char task : tasks) {
            frequency[task - 'A']++;
        }


        /*
         * STEP 2: CREATE MAX HEAP
         *
         * Store the frequencies of all available tasks.
         *
         * Why Max Heap?
         *
         * We want to execute the task having the highest
         * remaining frequency first.
         *
         * This is a greedy choice.
         *
         * Example:
         * A = 3, B = 2, C = 1
         *
         * Max Heap = [3, 2, 1]
         *
         * poll() always returns the largest frequency.
         *
         * We store only frequencies because the actual
         * task labels are not needed for calculating time.
         *
         * Time: O(K log K) for inserting K distinct tasks.
         * Space: O(K)
         */

        PriorityQueue<Integer> maxHeap =
                new PriorityQueue<>(Comparator.reverseOrder());

        for (int freq : frequency) {

            if (freq > 0) {
                maxHeap.offer(freq);
            }
        }


        /*
         * STEP 3: CREATE COOLDOWN QUEUE
         *
         * After executing a task, it cannot be executed
         * again until its cooldown expires.
         *
         * We need to remember:
         *
         * 1. Remaining occurrences of that task.
         * 2. The time when that task becomes available.
         *
         * Example:
         *
         * Task A executed at time 1.
         * n = 2.
         *
         * A becomes available at:
         *
         * 1 + 2 + 1 = 4
         *
         * So we store:
         *
         * (remaining = 2, availableAt = 4)
         *
         * ArrayDeque provides efficient queue operations.
         */

        record CoolingTask(int remaining, int availableAt) {}

        Queue<CoolingTask> coolingQueue = new ArrayDeque<>();


        /*
         * STEP 4: START CPU CLOCK
         *
         * Every iteration represents exactly one CPU interval.
         *
         * Even if the CPU is idle, time still increases.
         */

        int time = 0;


        /*
         * STEP 5: SIMULATE SCHEDULING
         *
         * Continue while at least one task exists:
         *
         * - Either available in maxHeap.
         * - Or waiting in coolingQueue.
         *
         * When both become empty, every task is completed.
         */

        while (!maxHeap.isEmpty() || !coolingQueue.isEmpty()) {

            // One CPU interval passes.
            time++;


            /*
             * STEP 5A: RELEASE COOLDOWN TASKS
             *
             * Check whether any task has completed its cooldown.
             *
             * If:
             *
             * availableAt <= time
             *
             * The task is ready to execute again.
             *
             * Move it from cooldownQueue to maxHeap.
             *
             * Why use while instead of if?
             *
             * Multiple tasks might become available at
             * the same time.
             */

            while (!coolingQueue.isEmpty()
                    && coolingQueue.peek().availableAt() <= time) {

                CoolingTask readyTask = coolingQueue.poll();

                // Task becomes available again.
                maxHeap.offer(readyTask.remaining());
            }


            /*
             * STEP 5B: EXECUTE THE MOST FREQUENT AVAILABLE TASK
             *
             * If Max Heap is not empty:
             *
             * Take the task with the highest frequency.
             *
             * Execute it once.
             *
             * Decrease its remaining frequency by one.
             */

            if (!maxHeap.isEmpty()) {

                int remaining = maxHeap.poll();

                remaining--;


                /*
                 * STEP 5C: PUT TASK INTO COOLDOWN
                 *
                 * If remaining > 0:
                 *
                 * More occurrences of this task must execute.
                 *
                 * However, it cannot execute immediately.
                 *
                 * Its next available time is:
                 *
                 * currentTime + n + 1
                 *
                 * Example:
                 *
                 * currentTime = 1
                 * n = 2
                 *
                 * availableAt = 4
                 *
                 * We put it into cooldownQueue.
                 */

                if (remaining > 0) {

                    coolingQueue.offer(
                            new CoolingTask(
                                    remaining,
                                    time + n + 1
                            )
                    );
                }
            }

            /*
             * STEP 5D: IDLE INTERVAL
             *
             * If maxHeap is empty:
             *
             * No task is currently available.
             *
             * We do nothing here.
             *
             * But time has already been incremented.
             *
             * This interval represents CPU idle time.
             *
             * Example:
             *
             * Time 3:
             * A available at 4.
             * B available at 5.
             *
             * No task can execute at time 3.
             *
             * Therefore, the CPU remains idle.
             */
        }


        /*
         * STEP 6: RETURN TOTAL TIME
         *
         * Both data structures are empty.
         *
         * All tasks have been executed.
         *
         * The time variable includes:
         *
         * - Actual task execution intervals.
         * - Idle intervals.
         *
         * Therefore, time is our answer.
         */

        return time;
    }
}

```

## **6. Understand the most important three lines**

If you remember only three things from this solution, remember these:

**1. Always execute the task with the highest remaining frequency.**

```java
int remaining = maxHeap.poll();
```

This is our greedy decision.

**2. Calculate when the task becomes available again.**

```
time + n + 1
```

This handles the cooldown restriction.

**3. Move the task back into the heap when its cooldown expires.**

```java
if (coolingQueue.peek().availableAt() <= time) {
    // Move task back to maxHeap.
}
```

This makes the task available for future execution.

## **7. Complexity analysis**

Let:

- `N` = Total number of tasks.
- `K` = Number of distinct task types (maximum 26).
- `T` = Total CPU intervals, including idle intervals.

| Operation                        | Complexity |
| -------------------------------- | ---------- |
| Frequency counting               | O(N)       |
| Building Max Heap                | O(K log K) |
| Each heap insertion/removal      | O(log K)   |
| Cooldown queue insertion/removal | O(1)       |
| CPU simulation                   | O(T)       |

Every task execution causes at most one heap removal and one cooldown insertion (unless it is its final occurrence).

Therefore:

- **Time Complexity:** O(N + T + N log K)
- **Space Complexity:** O(K)

Since `K <= 26` and `n <= 100`, the simulation is efficient for the given constraints.

## **8. Common interviewer follow-ups**

**Q1. Why do we need both a Max Heap and a Queue?**

They solve two different problems:

- Max Heap: Which available task should we execute next?
- Queue: Which unavailable task will become available next?

One handles priority; the other handles cooldown.

**Q2. Why do we use&#x20;**`time + n + 1`**&#x20;instead of&#x20;**`time + n`**?**

Because `n` represents the number of intervals *between* two executions.

If A executes at time 1 and `n = 2`, the next A must execute at time 4.

```
1: A
2: Idle / another task
3: Idle / another task
4: A
```

**Q3. Why do we check the cooldown queue before executing a task?**

Because a task whose cooldown expires at the current time must be available for execution in that interval.

**Q4. Why do we use&#x20;**`while`**&#x20;when releasing tasks from the cooldown queue?**

Multiple tasks may become available at the same time. We must release all of them before choosing the next task.

**Q5. Can we use a normal queue instead of a priority queue for available tasks?**

Not if we want to implement this greedy strategy efficiently. We need to prioritize the highest remaining frequency, which is exactly what the Max Heap provides.

## **9. Final mental model**

Remember this simple flow:

\#chatgpt-mermaid-\_r_hs0\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_hs0\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_hs0\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_hs0\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_hs0\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_hs0\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_hs0\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_hs0\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_hs0\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_hs0\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hs0\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hs0\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_hs0\_ p{margin:0;}#chatgpt-mermaid-\_r_hs0\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_hs0\_ .label text,#chatgpt-mermaid-\_r_hs0\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ .node rect,#chatgpt-mermaid-\_r_hs0\_ .node circle,#chatgpt-mermaid-\_r_hs0\_ .node ellipse,#chatgpt-mermaid-\_r_hs0\_ .node polygon,#chatgpt-mermaid-\_r_hs0\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .rough-node .label text,#chatgpt-mermaid-\_r_hs0\_ .node .label text,#chatgpt-mermaid-\_r_hs0\_ .image-shape .label,#chatgpt-mermaid-\_r_hs0\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_hs0\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .rough-node .label,#chatgpt-mermaid-\_r_hs0\_ .node .label,#chatgpt-mermaid-\_r_hs0\_ .image-shape .label,#chatgpt-mermaid-\_r_hs0\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_hs0\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_hs0\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hs0\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hs0\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_hs0\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_hs0\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_hs0\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_hs0\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_hs0\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_hs0\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hs0\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_hs0\_ .icon-shape,#chatgpt-mermaid-\_r_hs0\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_hs0\_ .icon-shape p,#chatgpt-mermaid-\_r_hs0\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_hs0\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_hs0\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_hs0\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_hs0\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_hs0\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_hs0\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_hs0\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_hs0\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_hs0\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hs0\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_hs0\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hs0\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_hs0\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_hs0\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_hs0\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_hs0\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .node rect,#chatgpt-mermaid-\_r_hs0\_ .node circle,#chatgpt-mermaid-\_r_hs0\_ .node ellipse,#chatgpt-mermaid-\_r_hs0\_ .node polygon,#chatgpt-mermaid-\_r_hs0\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_hs0\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_hs0\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_hs0\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_hs0\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hs0\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Start CPU intervalIncrement timeRelease tasks whosecooldown expiredMax Heap empty?Pick highest frequency taskExecute task and decreasefrequencyOccurrences remaining?Put task into cooldown queueTask completedBoth structures empty?CPU remains idleReturn total timeNoYesNoYesNoYes

**The one-sentence interview explanation:**

"We use a Max Heap to greedily execute the available task with the highest remaining frequency, and a cooldown queue to temporarily hold executed tasks until their cooldown expires. We simulate CPU time, including idle intervals, until both data structures become empty."

**My advice:** First master the dry run with `A=3, B=3, n=2`. Once you understand why A goes into cooldown at time 1 and returns at time 4, the entire algorithm becomes much easier.







































Your solution is **correct, optimal in practice, and actually a little simpler to understand than the previous Max Heap + Cooldown Queue implementation.**

It uses a different greedy simulation technique called **Cycle-Based Greedy Scheduling**.

The key difference:

- Previous approach: Track exactly when each task becomes available using a cooldown queue.
- Your approach: Divide scheduling into fixed-size cycles of `n + 1` intervals and execute as many different tasks as possible in each cycle.

Let's understand why it works.

# **1. Core intuition: What is a cycle?**

Suppose:

```
tasks = ['A', 'A', 'A', 'B', 'B', 'B'];
n = 2;
```

Since `n = 2`, the same task must have two intervals between executions.

Therefore, each cycle has:

```
cycle = n + 1 = 3;
```

A cycle contains three CPU intervals.

We want to execute different tasks within each cycle.

For example:

```
Cycle 1       Cycle 2       Cycle 3

A   B   _     A   B   _     A   B
```

Here:

- A executes once per cycle.
- B executes once per cycle.
- `_` represents an idle interval.

Why is this valid?

Because the distance between two executions of A is 3 intervals, meaning there are exactly 2 intervals between them.

```
A B idle A
1 2  3   4
```

This satisfies the cooldown requirement.

**The key greedy decision:**

In each cycle, execute the tasks with the highest remaining frequencies first.

That's why we use a Max Heap.

# **2. Understand your code step by step**

Let's use:

```
tasks = ['A', 'A', 'A', 'B', 'B', 'B'];
n = 2;
```

Initial frequencies:

```
A = 3
B = 3
```

Max Heap:

```
[3, 3]
```

Initially:

```
int time = 0;
```

## **Cycle 1**

Your code:

```
List<Integer> temp = new ArrayList<>();
int cycle = n + 1;
```

Therefore:

```
cycle = 3
temp = []
```

We have three available CPU intervals.

### **First iteration**

```
int count = maxHeap.poll();
```

Take A (frequency 3).

Execute it once:

```
if (count - 1 > 0) {
    temp.add(count - 1);
}
```

Remaining frequency:

```
A = 2
```

Store it temporarily:

```
temp = [2]
```

Increment time:

```
time++;  // 1
cycle--; // 2
```

### **Second iteration**

Take B (frequency 3).

Execute it once.

```
B = 2
```

Store it:

```
temp = [2, 2]
```

Update:

```
time = 2
cycle = 1
```

### **Third iteration**

Heap is empty.

Therefore, the inner loop stops.

We have executed only two tasks, but the cycle had three intervals.

```
Cycle 1:

A B _
```

Current state:

```
time = 2
cycle = 1
temp = [2, 2]
```

Now execute:

```
for (int t : temp) {
    maxHeap.offer(t);
}
```

Put remaining frequencies back into the heap.

```
Max Heap = [2, 2]
```

Now comes the most important part:

```
if (!maxHeap.isEmpty()) {
    time += cycle;
}
```

The heap is not empty, meaning tasks are still pending.

We must complete the remaining interval of this cycle.

Therefore:

```
time = 2 + 1 = 3
```

We have accounted for the idle interval.

## **Cycle 2**

Start another cycle.

```
cycle = 3
time = 3
maxHeap = [2, 2]
```

Execute A:

```
A = 1
time = 4
cycle = 2
temp = [1]
```

Execute B:

```
B = 1
time = 5
cycle = 1
temp = [1, 1]
```

Heap becomes empty.

Inner loop stops.

Current schedule:

```
A B _ | A B _
```

Push remaining frequencies back:

```
Max Heap = [1, 1]
```

Since the heap is not empty:

```
time += cycle;
```

Therefore:

```
time = 5 + 1 = 6
```

## **Cycle 3**

Start another cycle.

```
cycle = 3
time = 6
maxHeap = [1, 1]
```

Execute A:

```
A = 0
time = 7
```

Don't add it to temp because no occurrences remain.

Execute B:

```
B = 0
time = 8
```

Again, don't add it to temp.

Now:

```
Max Heap = []
temp = []
```

The inner loop stops because the heap is empty.

Push nothing back.

This time:

```
if (!maxHeap.isEmpty())
```

is false.

Therefore, we do not add any remaining idle intervals.

Final answer:

```
8
```

# **3. Visualize the complete execution**

| Cycle | Execution  | Remaining Heap | Time |
| ----- | ---------- | -------------- | ---- |
| 1     | A, B, Idle | [2, 2]         | 3    |
| 2     | A, B, Idle | [1, 1]         | 6    |
| 3     | A, B       | []             | 8    |

Final schedule:

```
Time:       1   2     3     4   5     6     7   8
Task:       A   B   IDLE    A   B   IDLE    A   B
```

Answer = `8`.

# **4. Why do we need the temp list?**

This is one of the most important parts of your implementation.

Consider:

```
while (cycle > 0 && !maxHeap.isEmpty()) {

    int count = maxHeap.poll();

    if (count - 1 > 0) {
        temp.add(count - 1);
    }
}
```

You might wonder:

Why not immediately put the remaining frequency back into the Max Heap?

For example:

```
maxHeap.offer(count - 1);
```

**Because that task would become available immediately within the same cycle.**

That violates the cooldown requirement.

Consider:

```
A = 4
B = 1
n = 2
```

If we immediately reinsert A:

```
Cycle:
A A A
```

This would execute A three times without respecting the cooldown.

Instead, we temporarily remove executed tasks from the heap and store their remaining frequencies in `temp`.

Only after completing the cycle do we put them back.

This ensures that a task executes at most once per cycle.

```
Max Heap
    |
    | Poll task
    v
Execute task once
    |
    | Remaining frequency > 0
    v
Temporary List
    |
    | Cycle completed
    v
Back to Max Heap
```

**Remember: The temp list represents tasks that have executed in the current cycle and cannot be selected again during that cycle.**

# **5. Why do we add&#x20;**`cycle`**&#x20;to time only when the heap is not empty?**

Your code:

```
if (!maxHeap.isEmpty()) {
    time += cycle;
}
```

This is a clever optimization.

Let's understand it.

Initially:

```
int cycle = n + 1;
```

Suppose:

```
n = 2
cycle = 3
```

### **Case 1: All cycle positions are used**

Suppose we have:

```
A B C
```

Then:

```
time = 3
cycle = 0
```

Nothing needs to be added.

### **Case 2: Only two positions are used**

Suppose:

```
A B _
```

Then:

```
time = 2
cycle = 1
```

If tasks are still pending, we must account for the remaining idle interval.

```
time += cycle;
```

Result:

```
time = 3
```

### **Case 3: Only two positions are used, but no tasks remain**

Suppose:

```
A B
```

We don't need to wait for the remaining cycle position.

Why?

Because all tasks are completed!

Adding an idle interval would unnecessarily increase our answer.

That's why we check:

```
if (!maxHeap.isEmpty())
```

This condition is essential.

# **6. Another example: When there are no idle intervals**

Consider:

```
tasks = ['A', 'A', 'B', 'C', 'D'];
n = 2;
```

Frequencies:

```
A = 2
B = 1
C = 1
D = 1
```

Max Heap:

```
[2, 1, 1, 1]
```

Cycle size:

```
3
```

### **Cycle 1**

Execute:

```
A B C
```

Remaining:

```
A = 1
D = 1
```

Time = 3.

### **Cycle 2**

Execute:

```
A D
```

Time = 5.

Final schedule:

```
A B C | A D
```

Answer = `5`.

Notice that the second cycle is not completed because all tasks are finished.

No unnecessary idle intervals are added.

# **7. Your solution — Improved Java 24 version**

Your implementation is correct. I would make just one small improvement: use `Integer.compare()` instead of subtraction in the comparator.

```java

import java.util.*;

class Solution {

    public int leastInterval(char[] tasks, int n) {

        // STEP 1: Count the frequency of each task.
        // There are only 26 possible uppercase task labels.
        int[] freq = new int[26];

        for (char task : tasks) {
            freq[task - 'A']++;
        }

        // STEP 2: Create a Max Heap.
        // The task with the highest remaining frequency
        // should execute first in every cycle.
        PriorityQueue<Integer> maxHeap =
                new PriorityQueue<>((a, b) -> Integer.compare(b, a));

        for (int f : freq) {
            if (f > 0) {
                maxHeap.offer(f);
            }
        }

        int time = 0;

        // STEP 3: Process tasks cycle by cycle.
        // Every cycle contains n + 1 CPU intervals.
        while (!maxHeap.isEmpty()) {

            // Stores tasks executed in the current cycle.
            // They cannot be reused until the next cycle.
            List<Integer> temp = new ArrayList<>();

            int cycle = n + 1;

            // Execute different available tasks in this cycle.
            while (cycle > 0 && !maxHeap.isEmpty()) {

                // Select the task with maximum remaining frequency.
                int count = maxHeap.poll();

                // Execute this task once.
                count--;

                // If more occurrences remain, temporarily store them.
                if (count > 0) {
                    temp.add(count);
                }

                // One CPU interval has been consumed.
                time++;
                cycle--;
            }

            // Tasks become eligible for selection in the next cycle.
            for (int remaining : temp) {
                maxHeap.offer(remaining);
            }

            // If tasks are still pending, we must account for
            // unused positions in the current cycle as idle time.
            //
            // If no tasks remain, we must NOT add these intervals,
            // because the CPU can stop immediately.
            if (!maxHeap.isEmpty()) {
                time += cycle;
            }
        }

        return time;
    }
}

```

# **8. Complexity analysis**

Let:

- `N` = Total number of tasks.
- `K` = Number of distinct task types (maximum 26).
- `C` = Number of cycles.

**Time complexity: O(N log K)**

Explanation:

1. Frequency counting takes O(N).
2. Building the heap takes O(K log K) using individual insertions.
3. Each task execution requires one heap removal.
4. Each unfinished task is reinserted after its cycle.
5. There are at most O(N) task executions and O(N) heap insertions.

Therefore, total time is O(N log K).

**Space complexity: O(K)**

- Frequency array: O(26).
- Max Heap: O(K).
- Temporary list: O(K).

Since K is at most 26, auxiliary space is O(1) for this problem.

# **9. Compare your approach with the previous approach**

Both approaches use a Max Heap, but their cooldown management differs.

| Feature        | Cooldown Queue Approach           | Your Cycle-Based Approach         |
| -------------- | --------------------------------- | --------------------------------- |
| Max Heap       | Yes                               | Yes                               |
| Cooldown Queue | Yes                               | No                                |
| Temporary List | No                                | Yes                               |
| Time tracking  | Individual availability times     | Fixed-size cycles                 |
| Complexity     | O(N log K + T)                    | O(N log K)                        |
| Implementation | Slightly more involved            | Simpler                           |
| Mental model   | Track when tasks become available | Execute different tasks per cycle |

### **Which one should you prefer in interviews?**

**I would recommend your cycle-based solution.**

Reasons:

1. Fewer moving parts.
2. No need to maintain individual cooldown timestamps.
3. No need to reason about queue availability.
4. Naturally handles idle intervals.
5. Easy to dry-run and explain.

One important distinction: this cycle-based implementation is not the mathematical formula solution. It is a separate greedy simulation approach.

**Final mental model to remember:**

- Max Heap → Pick the most frequent remaining task.
- Cycle (`n + 1`) → Execute different tasks within the cooldown window.
- Temp List → Prevent already-executed tasks from being reused in the same cycle.
- Remaining cycle positions → Count as idle only if tasks are still pending.

Once these four ideas are clear, you understand the entire algorithm.
