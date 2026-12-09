# **683. K Empty Slots — LeetCode Hard**

**Pattern:** Sliding Window + Monotonic Property / Bucket-like Array Traversal

The key to this problem is recognizing that we don't need to simulate flowers blooming day by day. Instead, we can transform the problem into finding a valid window in an array.

## **0. Simplify the problem**

You are given:

- `bulbs[i]` represents the position of the bulb that blooms on day `i + 1`.
- `k` is the number of empty slots required between two blooming bulbs.

We need to find the **earliest day** when there are two bloomed bulbs such that:

1. Both bulbs are ON.
2. Exactly `k` positions exist between them.
3. Every position between them is OFF.

In other words, if two bulbs bloom at positions `left` and `right`:

\\[ right-left-1=k \\]

And every bulb between them must still be OFF.

Return the earliest day satisfying this condition. If no such day exists, return `-1`.

### **Example**

```
bulbs = [1, 3, 2]
k = 1
```

Blooming sequence:

| Day | Position blooming | Garden state |
| --- | ----------------- | ------------ |
| 1   | 1                 | ON, OFF, OFF |
| 2   | 3                 | ON, OFF, ON  |
| 3   | 2                 | ON, ON, ON   |

On day 2:

```
Position:  1    2    3
State:    ON   OFF   ON
```

There is exactly one empty slot between the two blooming bulbs.

Answer: `2`.

## **1. Clarifying questions to ask the interviewer**

1. **Are bulb positions unique?**

   Why: If positions can repeat, the problem's interpretation changes. The original problem guarantees a permutation of positions from `1` to `n`.
2. **Does the empty-slot requirement mean exactly&#x20;**`k`**&#x20;positions?**

   Why: We must distinguish exactly `k` empty slots from at least `k` empty slots.
3. **Should we return the earliest day or the earliest pair of positions?**

   Why: Multiple pairs might satisfy the condition on different days. We need the minimum blooming day.
4. **What should we return if no valid pair exists?**

   Why: The expected answer is `-1`.
5. **What are the input constraints?**

   Why: They determine whether an \\(O(n^2)\\), \\(O(n \log n)\\), or \\(O(n)\\) approach is appropriate.

## **2. Core intuition — Transform bloom order into bloom days**

The most important observation:

**Instead of tracking which bulbs are ON on each day, track the day on which each bulb turns ON.**

Create a new array:

```
bulbs = [1, 3, 2]

days[position - 1] = day on which that position blooms

days = [1, 3, 2]
```

Now:

```
Position:  1  2  3
Day:       1  3  2
```

Suppose we want `k = 1`.

We need two endpoints separated by `k + 1 = 2` positions.

```
Index:       0    1    2
Position:    1    2    3
Bloom day:   1    3    2
             L         R
```

For this window to be valid:

- The left bulb must bloom.
- The right bulb must bloom.
- Every bulb between them must bloom strictly later than both endpoints.

Mathematically:

\\[ days[i] > \max(days[L],days[R]) \\]

for every \\(L < i < R\\).

Why?

Because the two endpoints must already be ON while all the bulbs between them are still OFF.

The day on which this pair becomes valid is:

\\[ \max(days[L],days[R]) \\]

Our objective is to minimize this value.

### **The window visualization**

For `k = 2`:

```
L       Empty slots       R
|----|----|----|----|
  0    1    2    3    4

Window size = k + 2 = 4
Distance between endpoints = k + 1 = 3
```

We examine windows with exactly `k + 2` positions.

### **Why sliding window works**

Imagine we have:

```
days = [1, 8, 3, 9, 2, 7]
k = 2
```

Consider the first window:

```
[1, 8, 3, 9]

 L           R
```

The interior values are `8` and `3`.

The endpoint days are `1` and `9`.

Since `3 < 9`, the bulb at that interior position blooms before the right endpoint.

Therefore, this window is invalid.

More importantly, that interior bulb acts as a boundary.

We can discard the previous left endpoint and start looking from this interior bulb.

This is the critical optimization:

**When an interior bulb blooms before either endpoint, it invalidates the current window and becomes a candidate boundary for the next window.**

If every interior bulb blooms after both endpoints, we have found a valid pair.

## **3. Edge cases**

| Input / situation                      | Expected behavior                      |
| -------------------------------------- | -------------------------------------- |
| `k = 0`                                | Two adjacent bulbs must bloom          |
| `k = n - 1`                            | Impossible; return `-1`                |
| `k > n - 2`                            | Return `-1` immediately                |
| `n = 1`                                | Return `-1`                            |
| No valid pair                          | Return `-1`                            |
| Multiple valid pairs                   | Return the earliest day                |
| Interior bulb blooms early             | Invalidate the current window          |
| Both endpoints bloom on different days | Return the maximum of their bloom days |

A particularly important edge case:

```
bulbs = [1, 2, 3]
k = 1
```

There are never two ON bulbs with an OFF bulb between them.

Answer: `-1`.

## **4. All possible solutions**

### **Approach 1: Brute force — Simulate each day**

**Mental model:** Turn on one bulb each day. Since only one bulb changes state, any newly created valid pair must contain the bulb that just turned ON.

For the newly activated bulb:

1. Check whether a bulb exists exactly `k + 1` positions to its left.
2. Check whether a bulb exists exactly `k + 1` positions to its right.
3. Verify that all bulbs between the two endpoints are OFF.
4. Return the current day if either condition is satisfied.

```

class Solution {

    public int kEmptySlots(int[] bulbs, int k) {

        int n = bulbs.length;

        // There must be at least k + 2 positions to form two endpoints
        // with exactly k positions between them.
        if (k > n - 2) {
            return -1;
        }

        // Tracks whether each bulb position is currently ON.
        // Positions are 1-indexed in the problem.
        boolean[] on = new boolean[n + 1];

        // Simulate blooming one bulb per day.
        for (int day = 0; day < n; day++) {

            int current = bulbs[day];

            // Turn ON the current bulb.
            on[current] = true;

            int left = current - k - 1;
            int right = current + k + 1;

            // Check whether the required left endpoint exists and
            // every bulb between it and current is still OFF.
            if (left >= 1 && on[left]) {

                boolean valid = true;

                for (int pos = left + 1; pos < current; pos++) {

                    // An already blooming interior bulb invalidates
                    // this pair.
                    if (on[pos]) {
                        valid = false;
                        break;
                    }
                }

                if (valid) {
                    return day + 1;
                }
            }

            // Check whether the required right endpoint exists and
            // every bulb between current and right is still OFF.
            if (right <= n && on[right]) {

                boolean valid = true;

                for (int pos = current + 1; pos < right; pos++) {

                    if (on[pos]) {
                        valid = false;
                        break;
                    }
                }

                if (valid) {
                    return day + 1;
                }
            }
        }

        return -1;
    }
}

```

**Complexity analysis:**

- Time: \\(O(n \times k)\\), which is \\(O(n^2)\\) in the worst case.
  - We process all `n` days.
  - For each day, we inspect at most two ranges of length `k`.
  - Each range requires at most `k` operations.
- Space: \\(O(n)\\) for the boolean array.

**Limitation:** We repeatedly inspect positions that could have been processed more efficiently.

### **Approach 2: TreeSet — Maintain already blooming positions**

**Mental model:** Instead of checking every position, maintain all currently blooming bulb positions in a sorted set.

When a new bulb blooms at position `x`:

- Find the closest blooming bulb on its left.
- Find the closest blooming bulb on its right.
- Check whether either is exactly `k + 1` positions away.

Why are we checking only the nearest neighbors?

Because if a farther bulb is exactly `k + 1` positions away, there cannot be another already blooming bulb between the two endpoints.

Therefore, the nearest blooming neighbor is sufficient.

```java

import java.util.TreeSet;

class Solution {

    public int kEmptySlots(int[] bulbs, int k) {

        int n = bulbs.length;

        if (k > n - 2) {
            return -1;
        }

        // TreeSet maintains all blooming positions in sorted order.
        TreeSet<Integer> blooming = new TreeSet<>();

        for (int day = 0; day < n; day++) {

            int current = bulbs[day];

            // Find the nearest already blooming bulb on the left.
            Integer left = blooming.lower(current);

            // Find the nearest already blooming bulb on the right.
            Integer right = blooming.higher(current);

            // If the closest left bulb is exactly k + 1 positions away,
            // all k positions between them must be OFF.
            if (left != null && current - left == k + 1) {
                return day + 1;
            }

            // Similarly, check the closest right bulb.
            if (right != null && right - current == k + 1) {
                return day + 1;
            }

            // Insert the current bulb after checking its neighbors.
            blooming.add(current);
        }

        return -1;
    }
}

```

**Complexity analysis:**

- Time: \\(O(n \log n)\\).
  - `lower()` takes \\(O(\log n)\\).
  - `higher()` takes \\(O(\log n)\\).
  - `add()` takes \\(O(\log n)\\).
  - We perform these operations for every bulb.
- Space: \\(O(n)\\) for the TreeSet.

**Interview observation:** This is a very clean solution if you already know Java's `TreeSet` and its predecessor/successor operations.

### **Approach 3: Fenwick Tree (Binary Indexed Tree)**

**Mental model:** Maintain the number of blooming bulbs at every position using a Fenwick Tree.

When a bulb at position `x` blooms:

1. Update the Fenwick Tree at position `x`.
2. Check whether the position `x - (k + 1)` is already ON.
3. If yes, query whether there are any blooming bulbs between these two positions.
4. Perform the symmetric check for `x + (k + 1)`.

The important operation is the range sum:

\\[ rangeSum(L+1,R-1) \\]

If the result is zero, all interior bulbs are OFF.

We use:

\\[ prefixSum(R)-prefixSum(L) \\]

because the Fenwick Tree stores `1` for every blooming position.

```java

class Solution {

    static class FenwickTree {

        private final int[] tree;
        private final int n;

        FenwickTree(int n) {
            this.n = n;
            this.tree = new int[n + 1];
        }

        // Add delta to the frequency at position index.
        // Each update takes O(log n).
        void update(int index, int delta) {

            while (index <= n) {

                tree[index] += delta;

                // Move to the next Fenwick node.
                index += index & -index;
            }
        }

        // Returns the number of blooming bulbs in [1, index].
        // Each prefix query takes O(log n).
        int query(int index) {

            int sum = 0;

            while (index > 0) {

                sum += tree[index];

                // Move to the parent Fenwick node.
                index -= index & -index;
            }

            return sum;
        }

        // Returns the number of blooming bulbs strictly between L and R.
        int rangeQuery(int L, int R) {
            return query(R) - query(L);
        }
    }

    public int kEmptySlots(int[] bulbs, int k) {

        int n = bulbs.length;

        if (k > n - 2) {
            return -1;
        }

        FenwickTree bit = new FenwickTree(n);

        for (int day = 0; day < n; day++) {

            int current = bulbs[day];

            // Activate the current bulb.
            bit.update(current, 1);

            int left = current - k - 1;
            int right = current + k + 1;

            // Check the left endpoint.
            // It must already be blooming.
            if (left >= 1 && bit.query(left) - bit.query(left - 1) == 1) {

                // No blooming bulbs must exist strictly between
                // the left endpoint and current position.
                if (bit.rangeQuery(left, current - 1) == 0) {
                    return day + 1;
                }
            }

            // Check the right endpoint.
            if (right <= n && bit.query(right) - bit.query(right - 1) == 1) {

                // No blooming bulbs must exist strictly between
                // current position and the right endpoint.
                if (bit.rangeQuery(current, right - 1) == 0) {
                    return day + 1;
                }
            }
        }

        return -1;
    }
}

```

**Complexity analysis:**

- Time: \\(O(n \log n)\\).
  - Each bulb requires one Fenwick update.
  - We perform a constant number of prefix/range queries.
  - Each operation takes \\(O(\log n)\\).
- Space: \\(O(n)\\) for the Fenwick Tree.

**Interview observation:** This approach demonstrates how a range-query data structure can solve dynamic interval problems.

### **Approach 4: Optimal — Sliding Window**

This is the approach I would recommend presenting in the interview.

**Mental model:**

Transform the original array into a bloom-day array.

Then examine windows of size `k + 2`.

For each window:

- The first and last positions are potential endpoints.
- Every interior position must bloom later than both endpoints.
- If the condition holds, calculate the day on which both endpoints are ON.

The clever part is avoiding unnecessary comparisons.

**Algorithm:**

1. Construct `days[]`.
2. Initialize `left = 0` and `right = k + 1`.
3. Traverse the interior of the window.
4. If an interior bulb blooms before either endpoint:
   - The current window is invalid.
   - Move `left` to that interior position.
   - Recalculate `right`.
5. If all interior bulbs bloom later than both endpoints:
   - Update the answer using `max(days[left], days[right])`.
   - Move the window forward by setting `left = right`.

```java

class Solution {

    public int kEmptySlots(int[] bulbs, int k) {

        int n = bulbs.length;

        // Two endpoints and k empty positions require k + 2 bulbs.
        if (k > n - 2) {
            return -1;
        }

        // STEP 1: Transform blooming order into blooming days.
        //
        // days[i] = day on which the bulb at position i + 1 blooms.
        //
        // Example:
        // bulbs = [1, 3, 2]
        // days  = [1, 3, 2]
        //
        // This transformation lets us reason about all days
        // without simulating the garden.

        int[] days = new int[n];

        for (int day = 0; day < n; day++) {
            days[bulbs[day] - 1] = day + 1;
        }

        // STEP 2: Initialize the sliding window.
        //
        // The endpoints must have exactly k positions between them.
        //
        // Therefore:
        // right - left = k + 1.

        int left = 0;
        int right = k + 1;

        // Stores the earliest valid blooming day.
        int answer = Integer.MAX_VALUE;

        // STEP 3: Examine windows while both endpoints are valid.
        while (right < n) {

            int index = left + 1;

            // STEP 4: Check all interior positions.
            //
            // Every interior bulb must bloom AFTER both endpoints.
            //
            // days[index] > max(days[left], days[right])
            //
            // If this condition fails, the current window is invalid.

            while (index < right) {

                if (days[index] < days[left] ||
                    days[index] < days[right]) {

                    // IMPORTANT OPTIMIZATION:
                    //
                    // This interior bulb blooms before at least one
                    // endpoint.
                    //
                    // Therefore, it cannot remain OFF when both
                    // endpoints have bloomed.
                    //
                    // It also acts as a boundary for future windows.
                    //
                    // We can safely discard the previous left boundary
                    // and restart from this invalidating position.

                    left = index;
                    right = left + k + 1;

                    break;
                }

                // This interior bulb satisfies the condition.
                index++;
            }

            // STEP 5: If index reached right, every interior bulb
            // blooms later than both endpoints.
            //
            // Therefore, the current window is valid.
            //
            // Both endpoints are ON on:
            //
            // max(days[left], days[right])
            //
            // All interior bulbs are still OFF on that day.

            if (index == right) {

                int validDay = Math.max(days[left], days[right]);

                answer = Math.min(answer, validDay);

                // The previous right endpoint becomes the next
                // candidate left endpoint.
                //
                // This skips unnecessary overlapping windows.
                left = right;
                right = left + k + 1;
            }
        }

        // STEP 6: Return the earliest valid day.
        return answer == Integer.MAX_VALUE ? -1 : answer;
    }
}

```

**Complexity analysis:**

- Time: \\(O(n)\\).
  - Constructing the bloom-day array takes \\(O(n)\\).
  - The sliding window uses two pointers.
  - When an interior bulb invalidates a window, `left` jumps directly to that position.
  - When a window is valid, `left` jumps directly to `right`.
  - Each position is processed at most once as the window advances.
  - Therefore, the total traversal is linear.
- Space: \\(O(n)\\).
  - We create one auxiliary `days` array of size `n`.
  - The sliding window itself uses \\(O(1)\\) additional space.

**Why is this optimal?**

We must inspect the input to determine the blooming order, which requires \\(O(n)\\) time.

Our algorithm achieves \\(O(n)\\) time and \\(O(n)\\) space.

We cannot asymptotically improve the time complexity because reading the input itself requires \\(O(n)\\).

## **5. Dry run of the optimal approach**

Consider:

```
bulbs = [1, 3, 2]
k = 1
```

### **Step 1: Construct days array**

```
bulbs = [1, 3, 2]

days = [1, 3, 2]
```

### **Step 2: Initialize pointers**

```
left  = 0
right = k + 1 = 2
```

Window:

```
Index:       0    1    2
days:        1    3    2
             L         R
```

### **Step 3: Check interior positions**

Only one interior position exists: index `1`.

```
days[1] = 3
days[0] = 1
days[2] = 2
```

Check:

```
3 > max(1, 2)

3 > 2

TRUE
```

All interior positions bloom after both endpoints.

Therefore, the window is valid.

### **Step 4: Calculate the answer**

```
answer = max(days[left], days[right])

       = max(1, 2)

       = 2
```

Return:

```
2
```

## **6. Comparison of all approaches**

| Approach               | Time complexity                 | Space complexity |
| ---------------------- | ------------------------------- | ---------------- |
| Brute force simulation | \\(O(nk)\\), worst \\(O(n^2)\\) | \\(O(n)\\)       |
| TreeSet                | \\(O(n\log n)\\)                | \\(O(n)\\)       |
| Fenwick Tree           | \\(O(n\log n)\\)                | \\(O(n)\\)       |
| Sliding Window         | \\(O(n)\\)                      | \\(O(n)\\)       |

My recommendation:

- Start with brute force to demonstrate the basic understanding.
- Explain TreeSet to show how maintaining ordered active positions helps.
- Present sliding window as the optimal solution.
- Mention Fenwick Tree as an alternative data-structure-based solution.

## **7. Interviewer follow-up questions and answers**

**Q1. Why do we create a&#x20;**`days[]`**&#x20;array instead of simulating each day?**

Because the problem is fundamentally about comparing blooming times at different positions.

Once we know when each bulb blooms, we can determine whether a window is valid without maintaining the garden's state for every day.

**Q2. Why must the window size be&#x20;**`k + 2`**?**

Because we need:

- One left endpoint.
- `k` interior positions.
- One right endpoint.

Therefore:

\\[ windowSize = k+2 \\]

**Q3. Why do we use&#x20;**`max(days[left], days[right])`**?**

Both endpoints must be ON.

The first day when both are ON is the later of their two blooming days.

Therefore:

\\[ validDay = \max(days[left],days[right]) \\]

**Q4. Why does an interior bulb invalidate the window if it blooms before either endpoint?**

Because that bulb would already be ON when both endpoints are ON.

But the problem requires every interior bulb to remain OFF.

**Q5. Why can we jump&#x20;**`left`**&#x20;directly to the invalidating index?**

Suppose an interior bulb at position `i` blooms before one of the current endpoints.

For any candidate window starting before `i` and ending after `i`, that bulb would still be inside the window and would invalidate it.

Therefore, there is no need to reconsider those starting positions.

Position `i` becomes the next possible left boundary.

**Q6. Why do we move&#x20;**`left = right`**&#x20;after finding a valid window?**

Once a window is valid, its right endpoint can become the left endpoint of another candidate window.

Any candidate starting between the previous left and right would contain the previous right endpoint as an interior position. That bulb blooms no later than the previous valid window's endpoints, so such a candidate cannot produce a better result.

This allows us to skip those overlapping candidates.

**Q7. Can we solve this with a monotonic deque?**

Yes. The problem can also be viewed as checking whether the minimum bloom day among the interior positions is greater than both endpoint bloom days.

A sliding minimum structure such as a monotonic deque can maintain this minimum for fixed-size windows.

However, the boundary-jumping sliding-window solution is simpler and achieves the same \\(O(n)\\) time complexity with less implementation overhead.

**Q8. What happens when&#x20;**`k = 0`**?**

The endpoints must be adjacent.

The window has size two, so there are no interior positions to inspect.

Every adjacent pair is a valid candidate, and the answer is the minimum of the maximum bloom days of adjacent positions.

**Q9. Can we binary-search the answer day?**

Not directly using a straightforward monotonic feasibility check.

Although a valid configuration may exist on a particular day, it can disappear on later days when an interior bulb blooms.

Therefore, feasibility is not necessarily monotonic with respect to time.

**Q10. What is the most important optimization in this problem?**

The boundary jump.

Instead of checking every possible window independently, we use an invalidating interior bulb to eliminate multiple candidate windows.

That is what makes the sliding-window solution linear.

## **8. Final interview takeaway**

Remember this transformation:

```
Original problem:
Find two ON bulbs with exactly k OFF bulbs between them.

                    ↓

Transform:
days[position] = blooming day of that position.

                    ↓

Window:
left ... right
right - left = k + 1

                    ↓

Validity:
Every interior days[i] > max(days[left], days[right]).

                    ↓

Answer:
Minimum max(days[left], days[right]).
```

**The pattern to remember:** When a problem asks for two endpoints with a fixed distance and imposes a condition on all elements between them, consider transforming the input and using a fixed-size sliding window with boundary jumping.

This is the optimal solution I would use in a senior-level Java interview.

**Reference:** [LeetCode 683 — K Empty Slots: problem and alternative solutions](https://leetcode.doocs.org/en/lc/683/?utm_source=chatgpt.com).
