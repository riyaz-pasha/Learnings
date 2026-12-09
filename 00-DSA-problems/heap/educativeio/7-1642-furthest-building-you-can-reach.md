# **1642. Furthest Building You Can Reach**

**Difficulty:** Medium\
**Pattern:** Greedy + Priority Queue (Min Heap)\
**Key concept:** Use ladders for the largest climbs and bricks for the smallest climbs.

## **0. Simplify the problem**

You are given:

- `heights[]`: Heights of buildings.
- `bricks`: Number of bricks available.
- `ladders`: Number of ladders available.

You start at building `0` and want to reach the furthest possible building.

When moving from building `i` to `i + 1`:

1. If the next building is shorter or equal in height, you pay nothing.
2. If the next building is taller, you must pay the height difference using either:
   - Bricks: Pay exactly the height difference.
   - Ladder: Pay one ladder, regardless of the height difference.

**Our objective:** Allocate bricks and ladders optimally to reach the maximum building index.

### **Example**

```
heights = [4, 2, 7, 6, 9, 14, 12]
bricks = 5
ladders = 1
```

Calculate the upward climbs:

```
4 -> 2   = No cost
2 -> 7   = 5
7 -> 6   = No cost
6 -> 9   = 3
9 -> 14  = 5
14 -> 12 = No cost
```

We have three upward climbs:

```
Climbs = [5, 3, 5]
```

We have:

- 5 bricks.
- 1 ladder.

The optimal allocation:

| Climb | Resource |
| ----- | -------- |
| 5     | Bricks   |
| 3     | Bricks   |
| 5     | Ladder   |

But we cannot afford both 5 and 3 using only 5 bricks.

Therefore, we can reach building `4`, but cannot reach building `5`.

Answer: `4`.

# **1. Clarifying questions to ask the interviewer**

Before solving, clarify these points:

**Q1. Can we use multiple ladders on different climbs?**

Yes. Each ladder can be used for exactly one upward climb.

Why ask? This establishes that ladders are consumable resources.

**Q2. Can a ladder cover any height difference?**

Yes. A ladder can cover an upward climb of any size.

Why ask? This is the key reason we should reserve ladders for expensive climbs.

**Q3. Do we need to use bricks or ladders immediately when climbing?**

Conceptually, yes, but we can decide which resource to assign optimally.

Why ask? This allows us to think about resource allocation globally rather than greedily committing to bricks too early.

**Q4. Can we move backward?**

No. We move only from building `i` to building `i + 1`.

Why ask? This establishes that we process buildings from left to right.

# **2. Core idea: Greedy + Min Heap**

This is the most important part of the problem.

## **2.1 First, understand the greedy observation**

Suppose we encounter these upward climbs:

```
[5, 3, 8, 2, 10]
```

We have:

```
Bricks = 10
Ladders = 2
```

Which climbs should receive ladders?

Obviously:

```
10 and 8
```

Why?

Because:

- Using bricks for a climb of `2` is cheap.
- Using bricks for a climb of `3` is cheap.
- Using bricks for a climb of `5` is reasonable.
- Using bricks for a climb of `10` is expensive.

Therefore:

**Always use ladders for the largest upward climbs and bricks for the smallest upward climbs.**

This is the central greedy insight.

## **2.2 But how do we know which climbs are the largest?**

We process buildings from left to right.

Initially, we don't know what future climbs will look like.

For example:

```
Climbs encountered so far:

[5, 3, 8]
```

Suppose we have two ladders.

We should assign them to:

```
8 and 5
```

The climb of `3` uses bricks.

Now imagine we encounter another climb:

```
10
```

Our climbs become:

```
[5, 3, 8, 10]
```

We now have four upward climbs but only two ladders.

The optimal ladder allocation becomes:

```
10 and 8
```

We must reconsider our earlier decisions!

This is why a Priority Queue is useful.

## **2.3 Why Min Heap instead of Max Heap?**

We want to retain the largest `ladders` climbs.

A Min Heap helps us identify the smallest climb among the climbs currently assigned ladders.

Whenever we encounter a new upward climb:

1. Assume we use a ladder for this climb.
2. Insert the climb into the Min Heap.
3. If the heap contains more than `ladders` elements:
   - Remove the smallest climb.
   - Pay for that climb using bricks.

Why remove the smallest?

Because among all climbs assigned ladders, the smallest is the least valuable ladder allocation.

We would rather use that ladder on a larger climb.

### **Mental model**

Think of ladders as reserved tickets for the most expensive climbs.

The Min Heap maintains the currently selected ladder climbs.

If we have more selected climbs than available ladders, we evict the cheapest one and pay for it with bricks.

# **3. Dry run with Priority Queue**

Let's use Example 1.

```
heights = [4, 2, 7, 6, 9, 14, 12];
bricks = 5;
ladders = 1;
```

We use a Min Heap.

| Building transition | Climb | Min Heap | Bricks remaining | Action                 |
| ------------------- | ----- | -------- | ---------------- | ---------------------- |
| 4 → 2               | 0     | []       | 5                | No cost                |
| 2 → 7               | 5     | [5]      | 5                | Use ladder             |
| 7 → 6               | 0     | [5]      | 5                | No cost                |
| 6 → 9               | 3     | [3, 5]   | 2                | Evict 3, use bricks    |
| 9 → 14              | 5     | [5, 5]   | -3               | Evict 5, cannot afford |

We stop at building `4`.

**Answer = 4.**

Notice something important:

When we encountered the climb of `3`, we initially allocated a ladder to it.

But when the climb of `5` appeared, we reassigned the ladder to the larger climb.

This is exactly what makes the algorithm optimal.

# **4. All possible solutions**

We'll explore three approaches:

1. Brute Force: Try all possible resource allocations.
2. Greedy + Sorting: Sort all climbs and allocate ladders to the largest.
3. Greedy + Min Heap: Make optimal decisions dynamically.

## **Approach 1: Brute Force (Backtracking)**

### **Intuition**

At every upward climb, we have two choices:

- Use bricks.
- Use a ladder.

We recursively explore both possibilities.

If either resource allocation allows us to continue, we explore the next building.

We return the furthest reachable building.

```java
class Solution {

    public int furthestBuilding(
            int[] heights,
            int bricks,
            int ladders
    ) {
        return dfs(heights, 0, bricks, ladders);
    }

    private int dfs(
            int[] heights,
            int index,
            int bricks,
            int ladders
    ) {

        // If we have reached the last building,
        // there are no more transitions to process.
        if (index == heights.length - 1) {
            return index;
        }

        // Calculate the upward climb required
        // to move from the current building to the next.
        int climb = heights[index + 1] - heights[index];

        // Moving downwards or staying at the same height
        // does not consume any resources.
        if (climb <= 0) {
            return dfs(
                    heights,
                    index + 1,
                    bricks,
                    ladders
            );
        }

        // Option 1: Use bricks if sufficient bricks remain.
        int brickResult = -1;

        if (bricks >= climb) {
            brickResult = dfs(
                    heights,
                    index + 1,
                    bricks - climb,
                    ladders
            );
        }

        // Option 2: Use a ladder if available.
        int ladderResult = -1;

        if (ladders > 0) {
            ladderResult = dfs(
                    heights,
                    index + 1,
                    bricks,
                    ladders - 1
            );
        }

        // Return the furthest building reachable
        // through either resource allocation.
        return Math.max(brickResult, ladderResult);
    }
}
```

**Complexity:**

- Time: \\(O(2^n)\\) in the worst case because each upward climb can branch into two choices.
- Space: \\(O(n)\\) recursion stack depth.

**Why is this inefficient?**

The same combinations of buildings and remaining resources can be explored repeatedly.

With up to \\(10^5\\) buildings, exponential complexity is completely impractical.

We need a smarter approach.

## **Approach 2: Greedy + Sorting**

### **Intuition**

There is an interesting observation:

If we knew all upward climbs beforehand, we could simply:

1. Calculate every positive climb.
2. Sort the climbs in ascending order.
3. Assign ladders to the largest climbs.
4. Assign bricks to the remaining smaller climbs.
5. Find the first building where bricks become insufficient.

For example:

```
Climbs = [5, 3, 8, 2, 10]

Sorted = [2, 3, 5, 8, 10]
```

Suppose:

```
Ladders = 2
```

We reserve ladders for:

```
8 and 10
```

Bricks must pay for:

```
2 + 3 + 5 = 10
```

If we have 10 bricks, we can afford all the climbs.

### **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public int furthestBuilding(
            int[] heights,
            int bricks,
            int ladders
    ) {

        // Store each upward climb along with the building
        // transition where that climb occurs.
        record Climb(int index, int cost) {}

        List<Climb> climbs = new ArrayList<>();

        // Step 1: Calculate all upward climbs.
        for (int i = 0; i < heights.length - 1; i++) {

            int climb = heights[i + 1] - heights[i];

            // Downward and equal-height transitions are free.
            if (climb > 0) {
                climbs.add(new Climb(i, climb));
            }
        }

        // Step 2: Sort climbs by their cost in ascending order.
        // We want to reserve ladders for the largest climbs.
        climbs.sort(
                Comparator.comparingInt(Climb::cost)
        );

        // Step 3: The first (size - ladders) climbs
        // are the ones that must be paid using bricks.
        //
        // Since we sorted in ascending order,
        // these are the smallest climbs.
        int bricksUsed = 0;

        int brickPaidClimbs =
                Math.max(0, climbs.size() - ladders);

        // We must still respect the original building order.
        // Therefore, sorting alone cannot directly tell us
        // where we first become unable to proceed.
        //
        // This approach is useful for understanding the greedy
        // allocation, but needs a prefix-based feasibility check.
        //
        // Check each building prefix independently below.

        for (int i = 0; i < heights.length - 1; i++) {

            List<Integer> prefixClimbs = new ArrayList<>();

            // Collect all upward climbs up to this transition.
            for (int j = 0; j <= i; j++) {

                int climb = heights[j + 1] - heights[j];

                if (climb > 0) {
                    prefixClimbs.add(climb);
                }
            }

            // Sort the current prefix.
            prefixClimbs.sort(Integer::compareTo);

            // Ladders cover the largest climbs in this prefix.
            bricksUsed = 0;

            int countPaidByBricks =
                    Math.max(0, prefixClimbs.size() - ladders);

            for (int j = 0; j < countPaidByBricks; j++) {
                bricksUsed += prefixClimbs.get(j);
            }

            // If we cannot afford the cheapest required brick
            // allocation, we cannot reach the next building.
            if (bricksUsed > bricks) {
                return i;
            }
        }

        // Every building is reachable.
        return heights.length - 1;
    }
}
```

**Complexity:**

- Time: \\(O(n^2 \log n)\\) because we repeatedly collect and sort climbs for each prefix.
- Space: \\(O(n)\\) for the climb collections.

This approach correctly illustrates the greedy allocation, but is inefficient because we repeatedly sort the same climbs.

Can we avoid sorting everything again?

Yes! This leads us to the optimal solution.

## **Approach 3: Greedy + Min Heap (Optimal)**

This is the solution I would recommend in an interview.

### **Intuition**

We process buildings from left to right.

For every upward climb:

1. Put its cost into a Min Heap.
2. If the heap size exceeds the number of ladders:
   - Remove the smallest climb.
   - Pay for it using bricks.
3. If bricks become negative, we cannot reach the next building.
4. Return the current building index.

### **Why does this work?**

The Min Heap maintains the largest `ladders` upward climbs encountered so far.

Consider:

```
Climbs = [5, 3, 8, 2, 10]
Ladders = 2
```

Heap evolution:

```
Encounter 5:

Heap = [5]

Encounter 3:

Heap = [3, 5]

Encounter 8:

Heap = [5, 8]
Evicted = 3

Encounter 2:

Heap = [5, 8]
Evicted = 2

Encounter 10:

Heap = [8, 10]
Evicted = 5
```

Final allocation:

```
Ladders -> 8, 10
Bricks  -> 5, 3, 2
```

The heap continuously maintains the optimal ladder allocation.

### **Java 24 implementation**

```java
import java.util.PriorityQueue;

class Solution {

    public int furthestBuilding(
            int[] heights,
            int bricks,
            int ladders
    ) {

        // Min Heap stores the upward climbs currently
        // assigned to ladders.
        //
        // Why Min Heap?
        // We want to quickly identify the smallest climb
        // among the climbs currently assigned ladders.
        //
        // If we have more ladder-assigned climbs than ladders,
        // we must evict the smallest climb and pay for it
        // using bricks.
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        // Process buildings from left to right.
        for (int i = 0; i < heights.length - 1; i++) {

            // Calculate the height difference required
            // to reach the next building.
            int climb = heights[i + 1] - heights[i];

            // Moving downwards or staying at the same height
            // requires neither bricks nor ladders.
            if (climb <= 0) {
                continue;
            }

            // Initially assume that we use a ladder
            // for the current upward climb.
            minHeap.offer(climb);

            // We can assign ladders to at most 'ladders' climbs.
            //
            // If heap size exceeds available ladders,
            // we must pay for one climb using bricks.
            if (minHeap.size() > ladders) {

                // Remove the smallest climb.
                //
                // This is the cheapest climb among all climbs
                // currently assigned ladders.
                //
                // Using bricks for this climb preserves ladders
                // for larger climbs, which is optimal.
                int bricksRequired = minHeap.poll();

                // Pay for the evicted climb using bricks.
                bricks -= bricksRequired;
            }

            // If bricks become negative, we cannot afford
            // the current required allocation.
            //
            // We have successfully reached building i,
            // but cannot reach building i + 1.
            if (bricks < 0) {
                return i;
            }
        }

        // We successfully crossed every transition.
        return heights.length - 1;
    }
}
```

### **Complexity analysis**

Let `n` be the number of buildings and `L` be the number of ladders.

**Time Complexity:&#x20;**\\(O(n \log(L+1))\\)

- We iterate through all `n - 1` transitions: \\(O(n)\\).
- Every positive climb is inserted into the heap: \\(O(\log(L+1))\\) amortized per insertion.
- Whenever the heap exceeds the ladder count, we remove its minimum: \\(O(\log(L+1))\\).
- At any point, the heap contains at most `L + 1` elements.

Therefore:

\\[ O(n\log(L+1)) \\]

When `L = 0`, the heap never needs to retain any elements after processing a climb. The complexity is effectively \\(O(n)\\).

**Space Complexity:&#x20;**\\(O(\min(n,L+1))\\)

The heap contains at most `L + 1` elements and cannot contain more than the number of upward climbs.

Therefore:

\\[ O(\min(n,L+1)) \\]

# **5. Edge cases to watch out for**

| Scenario                     | Input                                   | Expected output |
| ---------------------------- | --------------------------------------- | --------------- |
| Only one building            | `[10]`, bricks=0, ladders=0             | 0               |
| No upward climbs             | `[5,4,3,2]`, bricks=0, ladders=0        | 3               |
| Only ladders                 | `[1,5,10]`, bricks=0, ladders=2         | 2               |
| No ladders                   | `[1,5,10]`, bricks=4, ladders=0         | 0               |
| Exactly enough bricks        | `[1,5,10]`, bricks=9, ladders=0         | 2               |
| More ladders than climbs     | `[1,5,10]`, bricks=0, ladders=5         | 2               |
| Very large height difference | `[1,1000000]`, bricks=999999, ladders=0 | 1               |

**Important integer overflow consideration:**

The constraints allow:

```
bricks <= 1_000_000_000
```

The climb itself fits into an `int` because heights are at most `1_000_000`.

The running brick balance also remains within the `int` range for valid input because we stop as soon as it becomes negative.

However, if you choose to calculate the total cost of all climbs before making decisions, use `long` to avoid overflow.

# **6. Interviewer follow-up questions**

### **Q1. Why do we use a Min Heap instead of a Max Heap?**

We want to preserve the largest climbs for ladders.

Whenever we exceed the ladder capacity, we need to identify the smallest climb currently assigned a ladder.

A Min Heap gives us that element in \\(O(\log n)\\) time for removal and \\(O(1)\\) time for peeking.

A Max Heap would give us the largest climb, which is precisely the opposite of what we need to evict.

### **Q2. Why can't we simply use ladders for the first few climbs?**

Because we don't know whether future climbs will be larger.

Example:

```
Climbs = [3, 5, 20]
Ladders = 1
```

If we permanently assign the ladder to the first climb:

```
Ladder -> 3
Bricks -> 5 + 20 = 25
```

But the optimal allocation is:

```
Ladder -> 20
Bricks -> 3 + 5 = 8
```

The Min Heap allows us to revise earlier decisions.

### **Q3. What happens when ladders = 0?**

Every upward climb must be paid for using bricks.

The heap receives each climb, immediately removes it, and deducts its cost from bricks.

The algorithm still works without any special handling.

### **Q4. What happens when ladders are greater than the number of upward climbs?**

The heap never exceeds the ladder limit.

Every upward climb receives a ladder, so bricks are never consumed.

### **Q5. Can we solve this using a Max Heap?**

Yes.

An alternative approach is:

1. Pay for every upward climb using bricks.
2. Store each climb in a Max Heap.
3. Whenever bricks become negative, use a ladder to refund the largest climb paid for so far.
4. If no ladders remain, return the previous building.

This works because we initially assume all climbs use bricks and progressively replace the most expensive brick payments with ladders.

```java
import java.util.PriorityQueue;

class Solution {

    public int furthestBuilding(
            int[] heights,
            int bricks,
            int ladders
    ) {

        // Max Heap stores the largest climbs paid using bricks.
        PriorityQueue<Integer> maxHeap =
                new PriorityQueue<>((a, b) -> Integer.compare(b, a));

        for (int i = 0; i < heights.length - 1; i++) {

            int climb = heights[i + 1] - heights[i];

            // Downward or equal transitions are free.
            if (climb <= 0) {
                continue;
            }

            // Initially assume we pay for every climb using bricks.
            bricks -= climb;

            // Remember this climb so that we can potentially
            // replace its brick payment with a ladder.
            maxHeap.offer(climb);

            // If we run out of bricks, replace the largest
            // previous brick payment with a ladder.
            if (bricks < 0 && ladders > 0) {

                // Refund the largest climb.
                bricks += maxHeap.poll();

                // Consume one ladder.
                ladders--;
            }

            // If bricks are still negative, no feasible
            // allocation exists for this transition.
            if (bricks < 0) {
                return i;
            }
        }

        return heights.length - 1;
    }
}
```

**Complexity:**

- Time: \\(O(n\log n)\\).
- Space: \\(O(n)\\).

This is also a valid greedy solution, although the Min Heap approach is more memory-efficient when the number of ladders is small.

### **Q6. Why is the greedy algorithm guaranteed to be optimal?**

Consider any prefix of buildings containing `k` upward climbs.

We need to assign ladders to at most `L` climbs.

Since every ladder saves exactly the brick cost of its assigned climb, maximizing the number of buildings reachable is equivalent to maximizing the total bricks saved.

The maximum savings come from selecting the `L` largest climbs.

Therefore:

\\[ \text{Minimum Bricks Required} = \text{Sum of All Climbs} - \text{Sum of Largest L Climbs} \\]

The Min Heap maintains exactly those largest `L` climbs.

Consequently, at every prefix, it uses the minimum possible number of bricks.

If even this optimal allocation requires more bricks than we have, no other allocation can reach the next building.

That proves the greedy strategy.

# **7. Final interview takeaway**

Remember this pattern:

**When you have limited special resources and want to reserve them for the most expensive operations, consider a heap.**

For this problem:

| Concept                 | Role                                           |
| ----------------------- | ---------------------------------------------- |
| Greedy                  | Give ladders to the largest climbs             |
| Min Heap                | Identify the smallest ladder-assigned climb    |
| Priority Queue          | Dynamically maintain optimal ladder allocation |
| Left-to-right traversal | Determine the furthest reachable building      |

**The one-line algorithm to remember:**

> Assume every upward climb gets a ladder. Whenever the number of ladder-assigned climbs exceeds the available ladders, remove the smallest climb and pay for it using bricks. If bricks become negative, return the current building.

**Recommended interview solution:** Greedy + Min Heap.

It achieves \\(O(n\log(L+1))\\) time and \\(O(\min(n,L+1))\\) space, making it particularly efficient when the number of ladders is small.

