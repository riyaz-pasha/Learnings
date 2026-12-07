# Prefix Sum: Beginner to Master (Java)

## Chapter 1: The Core Idea

**The problem:** You have an array. You get many questions like "what is the sum from index `l` to `r`?"

**Slow way:** loop from `l` to `r` every time. That is O(n) per query. With `q` queries, it is O(n·q).

**Prefix sum way:** do one pass first and store running totals. After that, every query costs O(1).

```
nums    = [ 3,  1,  4,  1,  5,  9 ]
index      0   1   2   3   4   5

prefix  = [ 0,  3,  4,  8,  9, 14, 23 ]
index      0   1   2   3   4   5   6
```

`prefix[i]` means: **sum of the first `i` elements** (indices `0` to `i-1`).

## Chapter 2: The Intuition

Think of a car's **odometer**.

- At 9 AM the odometer says 100 km.
- At 1 PM it says 340 km.
- How far did you drive between 9 AM and 1 PM? `340 - 100 = 240 km`.

You never added up each small trip. You just subtracted two stored totals.

That is the whole pattern:

```
sum(l..r) = (total up to r) - (total before l)
```

```
nums:      [ a0  a1  a2  a3  a4  a5 ]
            |---------------|          prefix up to a4   (big)
            |------|                   prefix before a2   (small)
                    |-------|          what we want = big - small
```

**Key insight:** a range is "a big prefix with a small prefix cut off."

## Chapter 3: Building It in Java

### Why `n + 1` size?

We add a leading `0`. This means `prefix[0] = 0` (empty prefix). Without it, you need special `if (l == 0)` checks everywhere. With it, one formula works for all queries.

```java
public class PrefixSum {
    private final int[] prefix;

    public PrefixSum(int[] nums) {
        int n = nums.length;
        prefix = new int[n + 1];          // prefix[0] = 0
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + nums[i];
        }
    }

    // sum of nums[l..r], both inclusive
    public int rangeSum(int l, int r) {
        return prefix[r + 1] - prefix[l];
    }
}
```

### The formula (memorize this)

```
sum(l, r) = prefix[r + 1] - prefix[l]
```

### Dry run

```
nums   = [3, 1, 4, 1, 5, 9]
prefix = [0, 3, 4, 8, 9, 14, 23]

sum(2, 4) = nums[2] + nums[3] + nums[4] = 4 + 1 + 5 = 10
          = prefix[5] - prefix[2]
          = 14 - 4
          = 10  ✔
```

### Complexity

| Step | Time | Space |
|---|---|---|
| Build | O(n) | O(n) |
| Each query | O(1) | none extra |

**Overflow warning:** if values are large (up to 10⁹ and n up to 10⁵), the sum can pass `int` range. Use `long[] prefix`.

## Chapter 4: How to Identify This Pattern

Ask yourself these questions when you read a problem.

**Trigger words and shapes:**

- "Sum of a **subarray** / **range** / **segment**"
- "**Many queries** on the same array" (and the array does not change)
- "Count subarrays with sum = K"
- "Subarray sum **divisible** by K"
- "Longest / shortest subarray with some sum or balance"
- "Equal number of 0s and 1s"
- "Add a value to a **range** many times" (difference array)
- "Sum of a **rectangle** in a matrix" (2D prefix)
- "Everything **except** current element" (prefix + suffix)
- Brute force is O(n²) because of "for each start, for each end, compute sum"

**The mental test:**

> "Am I recomputing a sum over a range again and again?"
> If yes, store running totals.

**Decision flow:**

```mermaid
flowchart TD
    A[Problem mentions subarray / range / segment?] -->|No| Z[Probably not prefix sum]
    A -->|Yes| B{Array changes between queries?}
    B -->|Yes, point updates| C[Fenwick Tree / Segment Tree]
    B -->|No| D{What is asked?}
    D -->|Sum of given ranges| E[Plain prefix sum]
    D -->|Count / find subarrays with sum K| F[Prefix sum + HashMap]
    D -->|Divisible by K| G[Prefix sum + remainder map]
    D -->|Equal 0s and 1s, balance| H[Convert to +1/-1, then prefix + map]
    D -->|Many range updates, read at end| I[Difference array]
    D -->|Matrix rectangle sum| J[2D prefix sum]
    D -->|Product except self| K[Prefix + suffix product]
    D -->|Negatives and shortest subarray| L[Prefix + monotonic deque]
```

## Chapter 5: Why This Works for "Count Subarrays" (The Big Leap)

This is where most people get stuck. Take it slowly.

**Problem:** count subarrays whose sum is exactly `K`.

A subarray `(i..j)` has sum K when:

```
prefix[j+1] - prefix[i] = K
```

Rearrange:

```
prefix[i] = prefix[j+1] - K
```

So at each position, ask: **"How many earlier prefix sums equal (current prefix − K)?"**

Each such earlier prefix is the start of a valid subarray ending here.

```
prefix:   p0   p1   p2   p3   p4
                              ^
                           current

Looking back for any earlier p such that:  current - p = K
                                           p = current - K
```

We keep a HashMap `prefixSum -> how many times seen`.

### Java: Subarray Sum Equals K (LeetCode 560)

```java
public int subarraySum(int[] nums, int k) {
    Map<Integer, Integer> freq = new HashMap<>();
    freq.put(0, 1);              // empty prefix: IMPORTANT
    int sum = 0, count = 0;

    for (int x : nums) {
        sum += x;                                    // current prefix
        count += freq.getOrDefault(sum - k, 0);      // how many starts work
        freq.merge(sum, 1, Integer::sum);            // record current prefix
    }
    return count;
}
```

### Why `freq.put(0, 1)`?

It represents the empty prefix. Without it, you miss subarrays that start at index 0.

Example: `nums = [3]`, `k = 3`. At `sum = 3`, we look for `sum - k = 0`. If `0` is not in the map, we miss the answer.

### Why check first, insert after?

If you insert the current prefix first, then with `k = 0` you would match the prefix with itself and count an empty subarray. **Order: query, then insert.**

### Dry run

```
nums = [1, 2, 3, -3, 3],  k = 3

freq = {0:1}, sum=0, count=0

x=1  sum=1   look for -2 -> 0      count=0   freq={0:1, 1:1}
x=2  sum=3   look for  0 -> 1      count=1   freq={0:1, 1:1, 3:1}
x=3  sum=6   look for  3 -> 1      count=2   freq={..., 6:1}
x=-3 sum=3   look for  0 -> 1      count=3   freq={..., 3:2}
x=3  sum=6   look for  3 -> 2      count=5   freq={..., 6:2}

answer = 5
```

### Why not sliding window here?

Sliding window needs **all numbers to be positive** (so the sum only grows when you extend). With negatives, the sum can go up and down, so you cannot decide when to shrink. Prefix sum + map works with negatives.

```
Rule of thumb:
  all positive + "sum >= target / <= target"  ->  sliding window (or prefix + binary search)
  negatives allowed                           ->  prefix sum + HashMap
```

## Chapter 6: Transform the Problem, Then Use Prefix Sum

Many problems do not mention "sum" at all. You **convert** them into a sum problem.

### 6.1 Equal 0s and 1s (LeetCode 525)

Treat `0` as `-1` and `1` as `+1`. Equal counts means the sum is `0`.

```java
public int findMaxLength(int[] nums) {
    Map<Integer, Integer> first = new HashMap<>();
    first.put(0, -1);                 // prefix 0 seen "before index 0"
    int sum = 0, best = 0;

    for (int i = 0; i < nums.length; i++) {
        sum += (nums[i] == 1) ? 1 : -1;
        if (first.containsKey(sum)) {
            best = Math.max(best, i - first.get(sum));
        } else {
            first.put(sum, i);        // store FIRST occurrence only
        }
    }
    return best;
}
```

**Why first occurrence?** For the **longest** subarray, you want the earliest start. For **counting**, you store frequency. For **longest**, you store first index.

```
Same prefix value at index a and index b  =>  subarray (a+1 .. b) sums to 0
```

### 6.2 Count Number of Nice Subarrays (LeetCode 1248)

"Exactly K odd numbers." Convert each number: odd → 1, even → 0. Now it is "subarray sum equals K". Use the same map code.

### 6.3 Binary Subarrays With Sum (LeetCode 930)

Already 0/1. Direct use of Chapter 5.

### 6.4 Longest Well-Performing Interval (LeetCode 1124)

Hours > 8 → +1, else → -1. Find the longest subarray with sum > 0. Use first-occurrence map, checking `sum-1`, or a monotonic stack.

## Chapter 7: Prefix Sum with Modulo

**Problem:** count subarrays whose sum is divisible by `K` (LeetCode 974).

Two prefixes with the **same remainder** mean the subarray between them is divisible by K:

```
(prefix[j] - prefix[i]) % K == 0
    <=>  prefix[j] % K == prefix[i] % K
```

```java
public int subarraysDivByK(int[] nums, int k) {
    int[] cnt = new int[k];
    cnt[0] = 1;                       // empty prefix has remainder 0
    int sum = 0, res = 0;

    for (int x : nums) {
        sum = ((sum + x) % k + k) % k;   // fix negative remainders
        res += cnt[sum];
        cnt[sum]++;
    }
    return res;
}
```

**Java trap:** `-1 % 5` is `-1` in Java, not `4`. Always do `((a % k) + k) % k`.

### Continuous Subarray Sum (LeetCode 523)

Subarray of length **at least 2** with sum multiple of K. Store the **first index** of each remainder:

```java
public boolean checkSubarraySum(int[] nums, int k) {
    Map<Integer, Integer> first = new HashMap<>();
    first.put(0, -1);
    int sum = 0;
    for (int i = 0; i < nums.length; i++) {
        sum = (sum + nums[i]) % k;
        if (first.containsKey(sum)) {
            if (i - first.get(sum) >= 2) return true;   // length check
        } else {
            first.put(sum, i);       // do NOT overwrite: keep earliest
        }
    }
    return false;
}
```

## Chapter 8: Prefix Sum on Other Operations

The idea is not limited to `+`. Any operation that has an **inverse** works.

| Operation | Inverse | Range formula |
|---|---|---|
| Sum (+) | subtract (−) | `p[r+1] - p[l]` |
| XOR (^) | XOR (^) | `p[r+1] ^ p[l]` |
| Product (×) | divide (÷) | `p[r+1] / p[l]` (careful with zeros) |
| Count of a char | subtract | `cnt[r+1][c] - cnt[l][c]` |

**Min / Max / GCD have no inverse**, so plain prefix does not give range queries. Use sparse table or segment tree.

### 8.1 Prefix XOR

```java
int[] px = new int[n + 1];
for (int i = 0; i < n; i++) px[i + 1] = px[i] ^ arr[i];
int rangeXor(int l, int r) { return px[r + 1] ^ px[l]; }
```

"Count subarrays with XOR = K" uses the same map trick as Chapter 5, with `^` instead of `-`: look for `curr ^ K`.

### 8.2 Prefix count of characters

Problem: "How many times does `'a'` appear in `s[l..r]`?"

```java
int[][] cnt = new int[n + 1][26];
for (int i = 0; i < n; i++) {
    for (int c = 0; c < 26; c++) cnt[i + 1][c] = cnt[i][c];
    cnt[i + 1][s.charAt(i) - 'a']++;
}
// count of char c in [l, r]:
int freq = cnt[r + 1][c] - cnt[l][c];
```

## Chapter 9: Prefix + Suffix (Product of Array Except Self)

**Problem (LeetCode 238):** for each `i`, the product of all elements except `nums[i]`, **without division**.

Idea: answer[i] = (product of everything left of i) × (product of everything right of i).

```
nums:    [ 1,  2,  3,  4 ]
left:    [ 1,  1,  2,  6 ]     product of elements before i
right:   [24, 12,  4,  1 ]     product of elements after i
answer:  [24, 12,  8,  6 ]
```

O(1) extra space version:

```java
public int[] productExceptSelf(int[] nums) {
    int n = nums.length;
    int[] res = new int[n];
    res[0] = 1;
    for (int i = 1; i < n; i++) res[i] = res[i - 1] * nums[i - 1];   // left products

    int right = 1;
    for (int i = n - 1; i >= 0; i--) {
        res[i] *= right;          // multiply by right product
        right *= nums[i];
    }
    return res;
}
```

### Pivot Index (LeetCode 724)

Find `i` where left sum equals right sum.

```java
public int pivotIndex(int[] nums) {
    int total = 0;
    for (int x : nums) total += x;
    int left = 0;
    for (int i = 0; i < nums.length; i++) {
        if (left == total - left - nums[i]) return i;
        left += nums[i];
    }
    return -1;
}
```

## Chapter 10: Difference Array (Prefix Sum in Reverse)

**Problem:** many operations of the form "add `v` to every element in range `[l, r]`". Then read the final array.

Naive: each update is O(n). With `q` updates, O(n·q).

**Trick:** store the *changes* at the borders only.

```
Want: add +5 to indices 2..4 in an array of length 7

diff:   [0, 0, +5, 0, 0, -5, 0, 0]
                ^          ^
              start      r+1 (cancel)

Prefix sum of diff:
result: [0, 0,  5, 5, 5,  0, 0]
```

**Why it works:** prefix sum "spreads" the `+5` to everything after index 2, and the `-5` at index 5 stops it.

```java
public int[] applyUpdates(int n, int[][] updates) {   // each: {l, r, v}
    int[] diff = new int[n + 1];                      // n+1 so r+1 is safe
    for (int[] u : updates) {
        diff[u[0]] += u[2];
        diff[u[1] + 1] -= u[2];
    }
    int[] res = new int[n];
    int run = 0;
    for (int i = 0; i < n; i++) {
        run += diff[i];
        res[i] = run;
    }
    return res;
}
```

Each update becomes O(1). Total O(n + q).

**Classic problems:** Corporate Flight Bookings (1109), Car Pooling (1094), Range Addition (370), Meeting Rooms II (sweep-line cousin).

**Relationship:**

```
prefix sum   : array  -> running totals
difference   : array  -> changes between neighbors
They are inverses of each other.
```

## Chapter 11: 2D Prefix Sum

**Problem (LeetCode 304):** sum of any rectangle in a matrix in O(1).

Define `p[i][j]` = sum of the rectangle from `(0,0)` to `(i-1, j-1)`.

### Build: inclusion-exclusion

```
p[i+1][j+1] = p[i][j+1] + p[i+1][j] - p[i][j] + m[i][j]
```

```
+-----------+-----+
|     A     |  B  |
|           |     |
+-----------+-----+
|     C     |  X  |      p(X) = A + B + C + X
+-----------+-----+      p[i][j+1] = A+B,  p[i+1][j] = A+C,  p[i][j] = A
                          A is counted twice, so subtract it once
```

### Query: rectangle (r1,c1) to (r2,c2)

```
+------------+----------------+
|     A      |       B        |
|            |                |
+------------+----------------+
|     C      |    TARGET      |
|            |                |
+------------+----------------+

TARGET = whole - (A+B) - (A+C) + A
```

```java
class NumMatrix {
    private final int[][] p;

    public NumMatrix(int[][] m) {
        int rows = m.length, cols = m[0].length;
        p = new int[rows + 1][cols + 1];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                p[i + 1][j + 1] = p[i][j + 1] + p[i + 1][j] - p[i][j] + m[i][j];
            }
        }
    }

    public int sumRegion(int r1, int c1, int r2, int c2) {
        return p[r2 + 1][c2 + 1] - p[r1][c2 + 1] - p[r2 + 1][c1] + p[r1][c1];
    }
}
```

Build O(rows × cols), query O(1).

**Extension:** 2D difference array for "add v to a rectangle" updates.

## Chapter 12: Advanced Patterns

### 12.1 Prefix Sum + Binary Search

When all numbers are **positive**, the prefix array is **strictly increasing**, so you can binary search it.

**Minimum Size Subarray Sum (LeetCode 209):** shortest subarray with sum ≥ target.

```java
public int minSubArrayLen(int target, int[] nums) {
    int n = nums.length;
    long[] p = new long[n + 1];
    for (int i = 0; i < n; i++) p[i + 1] = p[i] + nums[i];

    int best = Integer.MAX_VALUE;
    for (int i = 0; i < n; i++) {
        long need = p[i] + target;
        int j = lowerBound(p, need);          // first index with p[j] >= need
        if (j <= n) best = Math.min(best, j - i);
    }
    return best == Integer.MAX_VALUE ? 0 : best;
}

private int lowerBound(long[] a, long key) {
    int lo = 0, hi = a.length;
    while (lo < hi) {
        int mid = (lo + hi) >>> 1;
        if (a[mid] >= key) hi = mid; else lo = mid + 1;
    }
    return lo;
}
```

(Sliding window does this in O(n), but this shows the idea.)

### 12.2 Prefix Sum + Monotonic Deque (Negatives Allowed)

**Shortest Subarray with Sum at Least K (LeetCode 862).** Negatives break both sliding window and binary search. The prefix array is not sorted anymore.

Two observations:

1. If `p[i] <= p[j]` for `j < i`, then `j` is never a better start than `i` for any future end. So pop `j`.
2. If `p[i] - p[front] >= K`, then `front` has given its best answer. Pop it.

```java
public int shortestSubarray(int[] nums, int k) {
    int n = nums.length;
    long[] p = new long[n + 1];
    for (int i = 0; i < n; i++) p[i + 1] = p[i] + nums[i];

    Deque<Integer> dq = new ArrayDeque<>();   // indices, p increasing
    int best = n + 1;

    for (int i = 0; i <= n; i++) {
        while (!dq.isEmpty() && p[i] - p[dq.peekFirst()] >= k) {
            best = Math.min(best, i - dq.pollFirst());
        }
        while (!dq.isEmpty() && p[i] <= p[dq.peekLast()]) {
            dq.pollLast();
        }
        dq.addLast(i);
    }
    return best <= n ? best : -1;
}
```

### 12.3 Prefix Sum + Sorting / Merge Sort / BIT

**Count of Range Sum (LeetCode 327):** count subarrays whose sum lies in `[lo, hi]`.

For each `j`, count earlier `i` with `lo <= p[j] - p[i] <= hi`. That is counting values in a range among earlier prefixes. Use merge sort during counting, or a Fenwick tree with coordinate compression.

### 12.4 Prefix Sum on a Circular Array

Double the array (or use modulo indexing):

```
nums = [a, b, c]  ->  conceptual: [a, b, c, a, b, c]
```

Build the prefix on the doubled array. A circular subarray becomes a normal one. Example: Maximum Sum Circular Subarray (918) uses `max(maxKadane, total - minKadane)`.

### 12.5 When the Array Changes: Fenwick Tree

Plain prefix sum fails if you update values between queries, because one update changes O(n) prefix cells.

| Need | Use |
|---|---|
| Static array, range sum | Prefix sum |
| Point update + range sum | Fenwick (BIT) / Segment Tree |
| Range update + point read | Difference array (offline), or BIT |
| Range update + range sum | Segment Tree with lazy propagation |

## Chapter 13: Common Mistakes

1. **Forgetting `map.put(0, 1)`** (or `-1` for first-index problems). You miss subarrays starting at index 0.
2. **Off-by-one in the formula.** With an `n+1` prefix: `p[r+1] - p[l]`. With an `n` prefix, you need the `l == 0` special case. Pick one style and stay with it.
3. **Integer overflow.** Use `long` when sums can exceed ~2×10⁹.
4. **Negative modulo in Java.** Normalize with `((x % k) + k) % k`.
5. **Insert-before-query bug** in the HashMap approach. Always query first.
6. **Overwriting first-index** in "longest" problems. Only `put` if absent.
7. **Using sliding window with negatives.** It silently gives wrong answers.
8. **Product prefix with zeros.** Division breaks. Use the prefix × suffix method.
9. **Using prefix sum when the array is mutable.** Switch to BIT or segment tree.

## Chapter 14: Pattern Cheat Sheet

```
+--------------------------------------+------------------------------------+
| Problem shape                        | Tool                               |
+--------------------------------------+------------------------------------+
| Many range-sum queries, static array | p[r+1] - p[l]                      |
| Count subarrays with sum = K         | prefix + HashMap (count)           |
| Longest subarray with sum = K        | prefix + HashMap (first index)     |
| Sum divisible by K                   | prefix % K + count array           |
| Equal 0s and 1s / balance            | map to +1/-1, then prefix + map    |
| Exactly K odds / K ones              | map to 0/1, then prefix + map      |
| XOR of ranges / subarray XOR = K     | prefix XOR (+ map)                 |
| Everything except self               | prefix * suffix                    |
| Many range additions                 | difference array                   |
| Rectangle sum in matrix              | 2D prefix                          |
| Shortest subarray, positives         | sliding window / prefix + bsearch  |
| Shortest subarray, negatives         | prefix + monotonic deque           |
| Updates between queries              | Fenwick / Segment Tree             |
+--------------------------------------+------------------------------------+
```

## Chapter 15: Thought Process Template

Use this every time:

1. **Spot the repeated work.** Am I summing ranges again and again?
2. **Define the prefix clearly.** "`p[i]` = sum of the first `i` elements." Say it in words.
3. **Write the condition for a valid subarray** in terms of two prefixes: `p[j] - p[i] = something`.
4. **Rearrange** to isolate the earlier one: `p[i] = p[j] - something`.
5. **Decide what to store:** count (how many), first index (longest), last index (shortest), or just existence.
6. **Initialize** the empty prefix.
7. **Check negatives, overflow, and modulo.**
8. **Dry run** on a tiny example, including one with negatives and one with `k = 0`.

## Chapter 16: Practice Roadmap

**Level 1: Basics**
- 303 Range Sum Query – Immutable
- 724 Find Pivot Index
- 1480 Running Sum of 1D Array
- 304 Range Sum Query 2D – Immutable

**Level 2: Prefix + HashMap**
- 560 Subarray Sum Equals K
- 525 Contiguous Array
- 974 Subarray Sums Divisible by K
- 523 Continuous Subarray Sum
- 930 Binary Subarrays With Sum
- 1248 Count Number of Nice Subarrays
- 437 Path Sum III (prefix sum on a tree path)

**Level 3: Prefix/Suffix and Difference Array**
- 238 Product of Array Except Self
- 1109 Corporate Flight Bookings
- 1094 Car Pooling
- 370 Range Addition
- 1074 Number of Submatrices That Sum to Target (2D → 1D reduction + map)

**Level 4: Advanced**
- 862 Shortest Subarray with Sum at Least K
- 325 Maximum Size Subarray Sum Equals k
- 1124 Longest Well-Performing Interval
- 327 Count of Range Sum
- 918 Maximum Sum Circular Subarray

## Final Summary

- Prefix sum = **store running totals so a range becomes a subtraction**.
- The `n+1` array with a leading `0` removes all edge cases.
- "Count/longest subarray with property" = **two equal (or related) prefixes** → use a HashMap.
- Hidden prefix problems appear after **transforming** values (0 → −1, odd → 1, modulo).
- **Difference array** is the reverse trick for range updates.
- **2D prefix** uses inclusion-exclusion.
- Negatives kill sliding window. Mutable arrays kill plain prefix.
- Always check: empty prefix, overflow, negative modulo, insert order.

If you want, tell me which level feels weakest after reading this and I will give you a step-by-step walkthrough of 2 to 3 problems from it. I can also put this whole guide into an editable doc.
