# **Sliding Window in DSA — From Beginner to Advanced (Java)**

The goal is not to memorize a collection of sliding-window templates. It is to understand **why a window works, when it is valid to move its boundaries, and how to derive the algorithm from the problem itself**.

Once you understand those three things, fixed-size windows, variable-size windows, frequency-map problems, longest and shortest subarrays, and even advanced monotonic-deque problems become variations of the same idea.

We'll build the concept in layers:

1. The fundamental idea and intuition.
2. How to recognize sliding-window problems.
3. Fixed-size windows.
4. Variable-size windows.
5. The two major variable-window strategies: *at most* and *at least*.
6. Frequency maps, strings, and subarrays.
7. Advanced windows: monotonic deque, multiple constraints, and counting.
8. Java implementation patterns and common mistakes.
9. How to approach an unfamiliar interview problem.
10. A practice roadmap.

# **1. First understand the fundamental problem**

Imagine you have an array:

```
arr = [2, 1, 5, 1, 3, 2]
```

You are asked:

> Find the maximum sum of any 3 consecutive elements.

A straightforward way is to calculate the sum of every group of three elements.

```
[2, 1, 5] = 8
[1, 5, 1] = 7
[5, 1, 3] = 9
[1, 3, 2] = 6
```

The answer is `9`.

The brute-force approach is:

```
int maxSum = Integer.MIN_VALUE;

for (int i = 0; i <= arr.length - 3; i++) {

    int sum = 0;

    for (int j = i; j < i + 3; j++) {
        sum += arr[j];
    }

    maxSum = Math.max(maxSum, sum);
}
```

The problem is not correctness. The problem is repeated work.

Look carefully at the windows:

```
Window 1: [2, 1, 5]  Sum = 8
Window 2:    [1, 5, 1]  Sum = 7
Window 3:       [5, 1, 3]  Sum = 9
Window 4:          [1, 3, 2]  Sum = 6
```

When we move from the first window to the second:

```
[2, 1, 5]
   [1, 5, 1]
```

What changed?

- `2` left the window.
- `1` entered the window.
- `1` and `5` remained.

We don't need to calculate the entire sum again.

We already know the old sum is `8`.

Therefore:

```
New sum = Old sum - outgoing element + incoming element

        = 8 - 2 + 1
        = 7
```

This is the central insight.

**A sliding window avoids recomputing information that is already known. It updates the result using only what entered and left the window.**

## **1.1 Visualizing the window**

Think of a window as a range inside an array.

```
Index:  0  1  2  3  4  5
Array: [2, 1, 5, 1, 3, 2]
        └─────┘
          Window
```

The two boundaries are:

- `left`: first element inside the window.
- `right`: last element inside the window.

The window is:

\\[ [left, right] \\]

Its size is:

\\[ right-left+1 \\]

Why `+1`?

Because both boundaries are included.

For example, the window `[1, 3]` contains indices `1, 2, 3`, which is three elements:

\\[ 3-1+1=3 \\]

Our entire technique revolves around maintaining this range and its useful information.

## **1.2 The three questions behind every sliding window**

Whenever you see a possible sliding-window problem, ask:

**Question 1: What does my window represent?**

For example:

- A group of exactly `k` elements.
- A subarray whose sum is within a limit.
- A substring containing at most two distinct characters.
- A range containing all required characters.

**Question 2: What information must I maintain about the window?**

For example:

- Sum.
- Product.
- Frequency of each character.
- Number of distinct elements.
- Maximum or minimum.
- Number of elements satisfying a condition.

**Question 3: When should the window expand or shrink?**

This is the most important question.

The window is not automatically a valid solution just because you can move two pointers.

You need a reason for moving each boundary and a way to maintain the information efficiently.

# **2. What exactly is a sliding window?**

A sliding window is a technique for processing a contiguous range of elements while maintaining some information about that range.

There are two primary forms:

| Type                 | Window size           | Main idea                                  |
| -------------------- | --------------------- | ------------------------------------------ |
| Fixed-size window    | Constant, usually `k` | Move the window by one position at a time. |
| Variable-size window | Changes dynamically   | Expand or shrink according to a condition. |

A useful way to visualize them:

```
FIXED-SIZE WINDOW

[ a b c ] d e f
  a [ b c d ] e f
  a b [ c d e ] f
  a b c [ d e f ]


VARIABLE-SIZE WINDOW

[ a b ] c d e
[ a b c ] d e
[ a b c d ] e
    [ c d ] e
      [ d e ]
```

There is an important distinction:

**Every sliding window uses a contiguous range, but not every two-pointer algorithm is a sliding-window algorithm.**

For example, the classic two-pointer approach for two-sum in a sorted array often moves pointers inward from opposite ends. That is not the usual sliding-window pattern.

Sliding windows typically maintain a range with `left` and `right` moving forward.

# **3. When should you think of sliding window?**

Before learning the variations, understand the signals that suggest this pattern.

## **3.1 Signal 1: The problem asks about a contiguous subarray or substring**

Examples:

- Maximum sum of a subarray of size `k`.
- Minimum length subarray whose sum is at least `target`.
- Longest substring without repeating characters.
- Number of subarrays with at most `k` distinct elements.
- Smallest substring containing all characters of another string.

The words *contiguous*, *consecutive*, *subarray*, and *substring* are important clues.

Why?

Because a contiguous range can be represented with just two boundaries:

```
Array:  [3, 2, 1, 4, 5, 2, 6]
             └─────────┘
              One range
```

We don't need to track an arbitrary collection of indices.

However, these keywords are clues, not proof. Some contiguous-subarray problems need prefix sums, dynamic programming, or another technique.

## **3.2 Signal 2: You are repeatedly calculating something over overlapping ranges**

Suppose the problem asks you to find the maximum average of `k` consecutive elements.

The ranges overlap:

```
[1, 3, 5]
   [3, 5, 2]
      [5, 2, 6]
```

If you calculate each range independently, you repeatedly process the same elements.

Ask yourself:

> When I move from one range to the next, can I remove the contribution of the outgoing element and add the incoming element?

If yes, a fixed-size window is a strong candidate.

## **3.3 Signal 3: The problem asks for the longest or shortest valid contiguous range**

These are particularly strong signals for a variable-size window.

Examples:

- Longest substring without repeating characters.
- Longest subarray with sum at most `k`.
- Smallest subarray with sum at least `k`.
- Longest substring containing at most `k` distinct characters.

The typical thinking is:

- Expand the window to include more elements.
- If the window becomes invalid, shrink it.
- Record the best valid window.

Or, for some minimum-length problems:

- Expand until the window becomes valid.
- Then shrink it as much as possible while it remains valid.

The exact order depends on the objective.

## **3.4 Signal 4: You can update the window's state incrementally**

This is the condition that makes the technique efficient.

Suppose the window has a sum:

\\[ sum' = sum - arr[left] + arr[right+1] \\]

That is easy.

Suppose the window tracks character frequencies:

```
Window: "aabca"

a -> 3
b -> 1
c -> 1
```

When a character enters, increment its frequency.

When a character leaves, decrement its frequency.

That is also easy.

But suppose the problem asks for the median of every moving window. Maintaining the median is more complicated. You may need two heaps or an ordered multiset rather than a basic window sum.

**The key test is not merely whether a window exists. It is whether you can maintain the required information efficiently as its boundaries move.**

# **4. Fixed-size sliding window**

Let's start with the simplest and most important form.

## **4.1 What is a fixed-size window?**

Suppose you are given:

```
arr = [2, 1, 5, 1, 3, 2]
k = 3
```

Find the maximum sum of any `k` consecutive elements.

The window must always contain exactly three elements.

Its size is:

\\[ right-left+1=k \\]

The window moves from left to right.

```
Array: [2, 1, 5, 1, 3, 2]

Step 1:
        [2, 1, 5] 1  3  2
         sum = 8

Step 2:
         2 [1, 5, 1] 3  2
             sum = 7

Step 3:
         2  1 [5, 1, 3] 2
                 sum = 9

Step 4:
         2  1  5 [1, 3, 2]
                     sum = 6
```

We need to maintain:

- Current window sum.
- Maximum sum encountered.

## **4.2 Deriving the algorithm instead of memorizing it**

Think about the first window.

```
[2, 1, 5]
```

We calculate its sum once.

Then move the window one position to the right.

```
[2, 1, 5]
   [1, 5, 1]
```

The new window has everything from the old window except its first element, plus one new element.

So:

\\[ newSum=oldSum-outgoing+incoming \\]

That is the entire algorithm.

### **Java implementation**

```

public static int maxSumSubarray(int[] arr, int k) {

    if (arr == null || k <= 0 || k > arr.length) {
        throw new IllegalArgumentException("Invalid window size");
    }

    int windowSum = 0;

    // 1. Build the first window.
    for (int i = 0; i < k; i++) {
        windowSum += arr[i];
    }

    int maxSum = windowSum;

    // 2. Slide the window.
    for (int right = k; right < arr.length; right++) {

        // Remove the element leaving the window.
        windowSum -= arr[right - k];

        // Add the element entering the window.
        windowSum += arr[right];

        maxSum = Math.max(maxSum, windowSum);
    }

    return maxSum;
}

```

Let's understand this line carefully:

```
windowSum -= arr[right - k];
```

Why `right - k`?

Suppose `k = 3`.

We have:

```
Index:  0  1  2  3  4  5
Array: [2, 1, 5, 1, 3, 2]
```

We initially process indices `0, 1, 2`.

The next incoming element is at index `3`.

The outgoing element must be the first element of the previous window: index `0`.

```
right     = 3
right - k = 3 - 3 = 0
```

For the next iteration:

```
right = 4
right - k = 4 - 3 = 1
```

Index `1` leaves.

So `right - k` always identifies the element leaving the current fixed-size window.

## **4.3 A more general left/right implementation**

The previous implementation is optimized for fixed-size sums. It doesn't explicitly maintain `left`.

You can also use the general boundary representation:

```

public static int maxSumSubarray(int[] arr, int k) {

    if (arr == null || k <= 0 || k > arr.length) {
        throw new IllegalArgumentException("Invalid input");
    }

    int left = 0;
    long windowSum = 0;
    long maxSum = Long.MIN_VALUE;

    for (int right = 0; right < arr.length; right++) {

        // Expand: include arr[right].
        windowSum += arr[right];

        // Shrink if the window becomes larger than k.
        if (right - left + 1 > k) {
            windowSum -= arr[left];
            left++;
        }

        // Process only complete windows of size k.
        if (right - left + 1 == k) {
            maxSum = Math.max(maxSum, windowSum);
        }
    }

    return Math.toIntExact(maxSum);
}

```

This is useful because it introduces a reusable structure:

```
1. Expand right.
2. Shrink left if necessary.
3. Process the window.
```

For fixed windows, we shrink whenever the size exceeds `k`.

## **4.4 When is fixed-size sliding window applicable?**

Common problem statements:

| Problem asks                                      | What to maintain                 |
| ------------------------------------------------- | -------------------------------- |
| Maximum sum of `k` consecutive elements           | Sum                              |
| Minimum sum of `k` consecutive elements           | Sum                              |
| Maximum average of `k` consecutive elements       | Sum, then divide by `k`          |
| Number of occurrences of an anagram               | Character frequencies            |
| First negative number in every window of size `k` | Queue of negative indices        |
| Maximum element in every window of size `k`       | Monotonic deque                  |
| Number of distinct elements in every window       | Frequency map and distinct count |

Notice something important.

The *window size* stays fixed, but the information we maintain can be completely different.

That means fixed-size sliding window is not synonymous with "window sum."

It is a framework for maintaining information over a fixed-size contiguous range.

## **4.5 Fixed-size example: Count distinct elements in every window**

Input:

```
arr = [1, 2, 1, 3, 4, 2, 3]
k = 4
```

The windows are:

```
[1, 2, 1, 3] -> 3 distinct: {1, 2, 3}
[2, 1, 3, 4] -> 4 distinct: {1, 2, 3, 4}
[1, 3, 4, 2] -> 4 distinct: {1, 2, 3, 4}
[3, 4, 2, 3] -> 3 distinct: {2, 3, 4}
```

We can maintain a frequency map.

When an element enters:

```
freq.put(num, freq.getOrDefault(num, 0) + 1);
```

When an element leaves:

- Decrement its frequency.
- If the frequency becomes zero, remove it from the map.

The number of keys in the map is the number of distinct elements.

```

public static List<Integer> distinctInEveryWindow(int[] arr, int k) {

    if (arr == null || k <= 0 || k > arr.length) {
        throw new IllegalArgumentException("Invalid input");
    }

    Map<Integer, Integer> freq = new HashMap<>();
    List<Integer> result = new ArrayList<>();

    int left = 0;

    for (int right = 0; right < arr.length; right++) {

        // Add incoming element.
        freq.put(arr[right], freq.getOrDefault(arr[right], 0) + 1);

        // Maintain window size k.
        if (right - left + 1 > k) {

            int outgoing = arr[left];

            int count = freq.get(outgoing) - 1;

            if (count == 0) {
                freq.remove(outgoing);
            } else {
                freq.put(outgoing, count);
            }

            left++;
        }

        // Record result for complete windows.
        if (right - left + 1 == k) {
            result.add(freq.size());
        }
    }

    return result;
}

```

Complexity:

- Time: \\(O(n)\\) expected, assuming average \\(O(1)\\) hash-map operations.
- Space: \\(O(k)\\) for the frequency map.

Why isn't it \\(O(n \times k)\\)?

Because each array element:

- Enters the window exactly once.
- Leaves the window at most once.

We update the map only when something enters or leaves.

This is a fundamental complexity argument that appears throughout sliding-window problems.

# **5. Variable-size sliding window**

Now comes the more interesting part.

In a fixed-size window, you always know the window size.

In a variable-size window, you don't know the final size beforehand.

You decide how large the window should be based on a condition.

Consider:

```
arr = [2, 1, 5, 2, 3, 2]
target = 7
```

Problem:

> Find the minimum length of a contiguous subarray whose sum is at least 7.

Here are some possible subarrays:

```
[2, 1, 5]       sum = 8, length = 3
[5, 2]          sum = 7, length = 2
[2, 3, 2]       sum = 7, length = 3
```

The answer is `2`, because `[5, 2]` satisfies the condition with the minimum length.

## **5.1 Why not use fixed-size windows?**

Because the required size is unknown.

We are looking for the smallest possible range.

The window may have:

- Two elements.
- Three elements.
- Four elements.
- Or more.

We need to dynamically adjust its boundaries.

## **5.2 First understand expansion**

Initially:

```
left = 0
right = 0

Window = [2]
Sum = 2
```

Is the sum at least `7`?

No.

We need more elements.

Expand the right boundary:

```
[2, 1]
Sum = 3
```

Still invalid.

Expand again:

```
[2, 1, 5]
Sum = 8
```

Now the window satisfies the condition.

We have found a valid window of length `3`.

But the problem asks for the minimum length.

Can we improve it?

Yes.

Try removing the first element.

```
[1, 5]
Sum = 6
```

Now it is invalid.

So removing that element made the window too small.

We can continue expanding again.

## **5.3 The important insight: Shrink after becoming valid**

The logic is:

- If the window is invalid, expand it.
- If the window is valid, record the answer and try shrinking it.
- Keep shrinking while the condition remains satisfied.

Why?

Because we want the shortest valid range.

The current range may contain unnecessary elements at its beginning.

Removing them might give us a shorter valid answer.

This gives us the fundamental variable-window template for minimum-length problems.

### **Java implementation**

```

public static int minSubarrayLen(int target, int[] arr) {

    if (arr == null) {
        throw new IllegalArgumentException("Array cannot be null");
    }

    int left = 0;
    int minLength = Integer.MAX_VALUE;
    long windowSum = 0;

    for (int right = 0; right < arr.length; right++) {

        // Expand the window.
        windowSum += arr[right];

        // Shrink while the window is valid.
        while (windowSum >= target) {

            int currentLength = right - left + 1;
            minLength = Math.min(minLength, currentLength);

            // Remove the leftmost element.
            windowSum -= arr[left];
            left++;
        }
    }

    return minLength == Integer.MAX_VALUE ? 0 : minLength;
}

```

For this particular algorithm, the usual assumption is that array elements are **non-negative**.

That assumption is extremely important. We'll examine why shortly.

## **5.4 Dry run: Understand every movement**

Input:

```
arr = [2, 1, 5, 2, 3, 2]
target = 7
```

| `right` | Added | Window sum | Window    | Action                  |
| ------- | ----- | ---------- | --------- | ----------------------- |
| 0       | 2     | 2          | `[2]`     | Invalid; expand         |
| 1       | 1     | 3          | `[2,1]`   | Invalid; expand         |
| 2       | 5     | 8          | `[2,1,5]` | Valid; record length 3  |
| 2       | —     | 6          | `[1,5]`   | Invalid after shrinking |
| 3       | 2     | 8          | `[1,5,2]` | Valid; record length 3  |
| 3       | —     | 7          | `[5,2]`   | Valid; record length 2  |
| 3       | —     | 2          | `[2]`     | Invalid after shrinking |
| 4       | 3     | 5          | `[2,3]`   | Invalid; expand         |
| 5       | 2     | 7          | `[2,3,2]` | Valid; record length 3  |
| 5       | —     | 5          | `[3,2]`   | Invalid after shrinking |

The minimum length is `2`.

The important observation is that `right` never moves backward and `left` never moves backward.

Both pointers move in one direction.

That is why the algorithm is efficient.

# **6. The two major variable-window strategies**

This is where many people get confused.

There are two common patterns:

1. Expand, then shrink while invalid.
2. Expand, then shrink while valid.

They are not contradictory. They solve different optimization objectives.

Let's derive both.

## **6.1 Pattern A: Longest valid window**

Example:

> Find the length of the longest substring containing no repeated characters.

Input:

```
s = "abcabcbb"
```

We want the longest range that satisfies:

```
No character appears more than once.
```

Think about what we want.

We want the window to be as large as possible, but it must remain valid.

So:

- Expand the window.
- If it becomes invalid, shrink until valid again.
- Whenever it is valid, update the maximum length.

The structure is:

```
Expand right
    |
    v
Window valid?
   /    \
 Yes     No
  |       |
Update   Shrink left
  |       |
  └───────┘
      |
  Continue
```

Java implementation using a frequency map:

```

public static int lengthOfLongestSubstring(String s) {

    if (s == null) {
        throw new IllegalArgumentException("String cannot be null");
    }

    Map<Character, Integer> freq = new HashMap<>();

    int left = 0;
    int maxLength = 0;

    for (int right = 0; right < s.length(); right++) {

        char current = s.charAt(right);

        // Expand.
        freq.put(current, freq.getOrDefault(current, 0) + 1);

        // Restore validity.
        while (freq.get(current) > 1) {

            char outgoing = s.charAt(left);

            freq.put(outgoing, freq.get(outgoing) - 1);
            left++;
        }

        // The window is now valid.
        maxLength = Math.max(maxLength, right - left + 1);
    }

    return maxLength;
}

```

Let's visualize:

```
s = "abcabcbb"

Step 1: "a"       Valid
Step 2: "ab"      Valid
Step 3: "abc"     Valid
Step 4: "abca"    Invalid: repeated 'a'

Shrink:
        "bca"     Valid

Continue:
        "bcab"    Invalid: repeated 'b'

Shrink:
        "cab"     Valid

Continue:
        "cabc"    Invalid: repeated 'c'

Shrink:
        "abc"     Valid

...
```

The maximum length is `3`.

### **Why do we shrink only while invalid?**

Because shrinking a valid window can only make it smaller.

Our goal is the longest valid window.

We should not make the window smaller unnecessarily.

We shrink only when we have to restore validity.

## **6.2 Pattern B: Shortest valid window**

Example:

> Find the minimum size of a subarray with sum greater than or equal to `target`.

We want the smallest window that satisfies the condition.

So:

- Expand until the window becomes valid.
- Record its length.
- Shrink while it remains valid.
- Continue expanding.

The structure is:

```
Expand right
    |
    v
Window valid?
   /    \
 No      Yes
 |        |
Expand   Record answer
          |
       Shrink left
          |
      Still valid?
       /      \
      Yes      No
       |        |
    Record    Expand
    again     right
```

### **The difference in one table**

| Objective             | What do you do when the window is...    |
| --------------------- | --------------------------------------- |
| Longest valid window  | Shrink while invalid; record when valid |
| Shortest valid window | Record and shrink while valid           |

This is one of the most useful distinctions to remember.

But don't mechanically assume that every longest/shortest problem has this structure. The condition must support the required movement. We'll discuss this limitation in Section 8.

# **7. The most important concept: Why can we safely move the left pointer?**

Understanding this will make variable sliding windows much easier.

Consider:

```
arr = [2, 1, 5, 2, 3, 2]
target = 7
```

We know the window:

```
[2, 1, 5]
```

has sum `8`.

Suppose all numbers are non-negative.

If we remove the leftmost element:

```
[1, 5]
```

the sum becomes `6`.

We know that removing an element cannot increase the sum.

Adding an element cannot decrease the sum.

This gives us a predictable relationship:

```
Expand window  -> sum stays same or increases.
Shrink window  -> sum stays same or decreases.
```

This is why we can use the window boundaries to search for a valid range efficiently.

## **7.1 What happens with negative numbers?**

Consider:

```
arr = [4, -3, 5]
target = 6
```

The window sum is:

```
[4, -3, 5] = 6
```

It is valid.

Now remove `4`:

```
[-3, 5] = 2
```

The sum decreases.

But consider a different situation:

```
arr = [-5, 10, -2]
target = 8
```

The window:

```
[-5, 10] = 5
```

is invalid.

Adding another element:

```
[-5, 10, -2] = 3
```

It becomes even smaller.

More importantly, removing elements can increase the sum when those elements are negative.

So the relationship between expanding/shrinking and the sum is no longer predictable.

**The standard minimum-subarray-sum sliding window relies on non-negative values. It is not generally correct for arrays containing negative values.**

This is a critical lesson:

> Sliding window is not chosen simply because the problem involves a contiguous subarray. It is chosen when boundary movements have a predictable effect on the window state or when a different data structure lets us maintain the required information.

For arbitrary integers, minimum-length subarray sum problems often need prefix sums plus a monotonic deque. We'll learn that later.

# **8. A deeper way to identify valid variable windows**

Let's formalize the concept.

A window has some state:

\\[ S(left,right) \\]

For example:

- Window sum.
- Number of distinct characters.
- Maximum frequency.
- Number of zeroes.
- Number of negative values.

We also have a condition:

\\[ valid(S) \\]

Examples:

\\[ sum \leq K \\]

\\[ distinctCharacters \leq K \\]

\\[ zeroCount \leq K \\]

\\[ maxFrequency \leq K \\]

For the common variable-window techniques, you want to understand how the condition behaves when the window changes.

## **8.1 Monotonicity: The property that makes many windows work**

Consider the condition:

> The window contains at most two distinct characters.

Suppose the current window is:

```
"ab"
```

It contains two distinct characters.

Now expand:

```
"abc"
```

It contains three distinct characters, so it is invalid.

If we shrink from the left:

```
"bc"
```

It contains two distinct characters again, so it is valid.

Here's the useful property:

- When you expand a window, the number of distinct elements cannot decrease.
- When you shrink a window, the number of distinct elements cannot increase.

Therefore, we can restore validity by moving the left boundary forward.

This predictable behavior is the foundation of many longest-valid-window problems.

## **8.2 Validity as a boundary**

For a fixed right endpoint, imagine examining all possible left endpoints.

```
left endpoint:  0  1  2  3  4  5
                |  |  |  |  |  |
                -----------------
                invalid invalid valid valid valid valid
```

For conditions such as "at most `k` distinct elements", the valid starting positions form a continuous range.

Once a starting position becomes valid, starting farther to the right will not introduce new elements into the range. It can only remove elements.

This creates a useful boundary.

We don't need to test every possible left endpoint independently.

We move `left` forward until we reach the valid region.

That is how an \\(O(n^2)\\) search can become \\(O(n)\\).

## **8.3 Why is the complexity O(n), even with a while loop inside a for loop?**

Consider:

```
for (int right = 0; right < n; right++) {

    while (invalid) {
        left++;
    }

}
```

At first glance, you might think:

\\[ O(n^2) \\]

because there is a loop inside another loop.

But examine pointer movement:

- `right` goes from `0` to `n - 1`: at most `n` movements.
- `left` also goes from `0` to `n - 1`: at most `n` movements.

The `while` loop does not restart `left` from zero for every `right`.

Across the entire algorithm, `left` can move forward at most `n` times.

Total work:

\\[ O(n)+O(n)=O(n) \\]

This is called **amortized analysis**.

The important point is that the total number of pointer movements is linear, even though individual iterations may perform multiple shrinks.

# **9. Frequency maps: The most useful tool for string windows**

Many sliding-window problems are not about sums.

They ask questions about character occurrences.

Examples:

- Does the window contain repeated characters?
- Does it contain at most `k` distinct characters?
- Does it contain every character in a target string?
- Is the current window an anagram of a pattern?

For these, frequency maps are essential.

## **9.1 Understand the frequency map**

Consider:

```
s = "aabcb"
```

The frequency map is:

```
a -> 2
b -> 2
c -> 1
```

When a character enters the window:

```
freq.put(ch, freq.getOrDefault(ch, 0) + 1);
```

When a character leaves:

```
int count = freq.get(ch) - 1;

if (count == 0) {
    freq.remove(ch);
} else {
    freq.put(ch, count);
}
```

Removing zero-frequency entries is useful because:

```
freq.size()
```

then represents the number of distinct characters in the window.

You can use an array instead of a map when the character set is restricted.

For example, lowercase English letters can be stored in:

```
int[] freq = new int[26];
```

And accessed using:

```
freq[ch - 'a']++;
```

This is generally faster and simpler than a hash map when the input alphabet is known.

## **9.2 Longest substring with at most K distinct characters**

Problem:

> Find the length of the longest substring containing at most `k` distinct characters.

Example:

```
s = "eceba"
k = 2
```

Possible windows:

```
"ece" -> distinct = {e, c} -> valid
"eceb" -> distinct = {e, c, b} -> invalid
```

We want the longest valid window.

Logic:

- Add the new character.
- If distinct count exceeds `k`, shrink from the left.
- Record the maximum length.

```

public static int longestSubstringKDistinct(String s, int k) {

    if (s == null || k < 0) {
        throw new IllegalArgumentException("Invalid input");
    }

    Map<Character, Integer> freq = new HashMap<>();

    int left = 0;
    int maxLength = 0;

    for (int right = 0; right < s.length(); right++) {

        char ch = s.charAt(right);

        freq.put(ch, freq.getOrDefault(ch, 0) + 1);

        while (freq.size() > k) {

            char outgoing = s.charAt(left);
            int count = freq.get(outgoing) - 1;

            if (count == 0) {
                freq.remove(outgoing);
            } else {
                freq.put(outgoing, count);
            }

            left++;
        }

        maxLength = Math.max(maxLength, right - left + 1);
    }

    return maxLength;
}

```

For `k = 0`, no non-empty window is valid, so the answer is `0`.

Complexity:

- Time: \\(O(n)\\) expected.
- Space: \\(O(\min(n, |\Sigma|))\\), where \\(|\Sigma|\\) is the character alphabet size.

## **9.3 Longest substring with exactly K distinct characters**

A common variation:

> Find the longest substring containing exactly `k` distinct characters.

Can you simply change:

```
while (freq.size() > k)
```

to:

```
while (freq.size() != k)
```

No.

Why?

Suppose the current window has only one distinct character, but `k = 2`.

It is not valid, but shrinking it will not help. It will make the window even smaller.

We need to expand until we have at least `k` distinct characters, then shrink whenever there are more than `k`.

The correct structure is:

```
while (freq.size() > k) {
    // Shrink
}

if (freq.size() == k) {
    // Record answer
}
```

Full implementation:

```

public static int longestSubstringExactlyKDistinct(String s, int k) {

    if (s == null || k <= 0) {
        return 0;
    }

    Map<Character, Integer> freq = new HashMap<>();

    int left = 0;
    int maxLength = -1;

    for (int right = 0; right < s.length(); right++) {

        char ch = s.charAt(right);
        freq.put(ch, freq.getOrDefault(ch, 0) + 1);

        while (freq.size() > k) {

            char outgoing = s.charAt(left);
            int count = freq.get(outgoing) - 1;

            if (count == 0) {
                freq.remove(outgoing);
            } else {
                freq.put(outgoing, count);
            }

            left++;
        }

        if (freq.size() == k) {
            maxLength = Math.max(maxLength, right - left + 1);
        }
    }

    return maxLength;
}

```

The `-1` means no valid substring exists.

### **Important distinction**

| Requirement         | Window condition   |
| ------------------- | ------------------ |
| At most K distinct  | `freq.size() <= k` |
| Exactly K distinct  | `freq.size() == k` |
| At least K distinct | `freq.size() >= k` |

"Exactly K" often becomes easier to solve using "at most K". We'll use that idea for counting subarrays later.

# **10. The famous "Minimum Window Substring" problem**

This problem brings several important sliding-window concepts together.

Problem:

Given:

```
s = "ADOBECODEBANC"
t = "ABC"
```

Find the smallest substring of `s` that contains all characters of `t`, including the required frequency of each character.

Answer:

```
"BANC"
```

Why is this an interesting problem?

Because the condition is not simply:

```
distinct characters >= 3
```

We need the correct frequencies.

For example:

```
t = "AABC"
```

A valid window must contain:

```
A -> at least 2
B -> at least 1
C -> at least 1
```

A window containing only one `A` is not valid.

## **10.1 Build the requirement map**

For:

```
t = "ABC"
```

The required frequencies are:

```
A -> 1
B -> 1
C -> 1
```

Now expand a window over `s`.

We need to determine when the current window satisfies all requirements.

Let's maintain:

- `need`: required character frequencies.
- `have`: current window frequencies.
- `formed`: number of distinct required characters whose frequency requirement is satisfied.
- `required`: total number of distinct characters required.

The condition is:

\\[ formed=required \\]

For example:

```
need:
A -> 1
B -> 1
C -> 1

have:
A -> 2
B -> 1
C -> 1

formed = 3
required = 3
```

The window is valid.

Notice that `formed` counts satisfied character requirements, not total characters.

## **10.2 Why do we need&#x20;**`formed`**?**

Imagine checking the entire frequency map every time the window changes.

That could require scanning all required characters repeatedly.

Instead, we update `formed` only when a character crosses its required frequency threshold.

When adding a character:

```
if (have[ch] == need[ch]) {
    formed++;
}
```

When removing a character:

```
if (have[ch] < need[ch]) {
    formed--;
}
```

We only need to scan the map once to build requirements.

### **Java implementation**

This version assumes ASCII characters, using arrays for simplicity.

```

public static String minWindow(String s, String t) {

    if (s == null || t == null || t.isEmpty() || s.length() < t.length()) {
        return "";
    }

    int[] need = new int[128];
    int[] have = new int[128];

    int required = 0;

    for (int i = 0; i < t.length(); i++) {
        char ch = t.charAt(i);

        if (need[ch] == 0) {
            required++;
        }

        need[ch]++;
    }

    int formed = 0;
    int left = 0;

    int minLength = Integer.MAX_VALUE;
    int bestStart = 0;

    for (int right = 0; right < s.length(); right++) {

        char incoming = s.charAt(right);
        have[incoming]++;

        if (need[incoming] > 0 && have[incoming] == need[incoming]) {
            formed++;
        }

        // Shrink while all requirements are satisfied.
        while (formed == required) {

            int currentLength = right - left + 1;

            if (currentLength < minLength) {
                minLength = currentLength;
                bestStart = left;
            }

            char outgoing = s.charAt(left);

            have[outgoing]--;

            if (need[outgoing] > 0 && have[outgoing] < need[outgoing]) {
                formed--;
            }

            left++;
        }
    }

    if (minLength == Integer.MAX_VALUE) {
        return "";
    }

    return s.substring(bestStart, bestStart + minLength);
}

```

Complexity:

- Time: \\(O(|s|+|t|)\\).
- Space: \\(O(1)\\) for a fixed ASCII alphabet.

For arbitrary Unicode text, use a suitable character representation and frequency map rather than assuming all characters fit in `0..127`.

## **10.3 Recognize this variation**

When a problem says:

- Contains all characters of another string.
- Covers every required element.
- Contains a required multiset.
- Find the smallest range that satisfies frequency requirements.

Think:

```
Frequency map
+
Expand until valid
+
Shrink while valid
```

This is one of the most important minimum-window patterns.

# **11. Counting subarrays: At most K, Exactly K, and At least K**

Now let's move into an advanced but extremely useful technique.

Problems may ask:

> Count the number of subarrays that satisfy a condition.

This is different from finding the longest or shortest window.

You don't just need the best window. You need to count all valid subarrays efficiently.

## **11.1 Why counting is harder**

Consider:

```
arr = [1, 2, 1]
```

Suppose we want to count all subarrays containing at most two distinct elements.

The valid subarrays are:

```
[1]
[2]
[1]
[1, 2]
[2, 1]
[1, 2, 1]
```

Answer: `6`.

How do we count these without generating every subarray?

The important insight:

**When a window ending at&#x20;**`right`**&#x20;is valid, every smaller suffix of that window is also valid for an "at most K" condition.**

For:

```
[1, 2, 1]
left = 0
right = 2
```

The valid subarrays ending at index `2` are:

```
[1]
[2, 1]
[1, 2, 1]
```

That is:

\\[ right-left+1=2-0+1=3 \\]

So each time we have a valid at-most-K window, we can add:

\\[ right-left+1 \\]

to the count.

This is a powerful pattern.

## **11.2 Count subarrays with at most K distinct elements**

```

public static long subarraysAtMostKDistinct(int[] arr, int k) {

    if (arr == null) {
        throw new IllegalArgumentException("Array cannot be null");
    }

    if (k < 0) {
        return 0;
    }

    Map<Integer, Integer> freq = new HashMap<>();

    int left = 0;
    long count = 0;

    for (int right = 0; right < arr.length; right++) {

        int incoming = arr[right];
        freq.put(incoming, freq.getOrDefault(incoming, 0) + 1);

        while (freq.size() > k) {

            int outgoing = arr[left];
            int frequency = freq.get(outgoing) - 1;

            if (frequency == 0) {
                freq.remove(outgoing);
            } else {
                freq.put(outgoing, frequency);
            }

            left++;
        }

        // Count all valid subarrays ending at right.
        count += right - left + 1;
    }

    return count;
}

```

## **11.3 Why does&#x20;**`right - left + 1`**&#x20;work?**

Suppose the current valid window is:

```
Index:  0  1  2  3  4
Array: [a, b, c, d, e]
             └─────┘
              Window
```

Here:

```
left = 2
right = 4
```

The valid subarrays ending at index `4` are:

```
[e]
[d, e]
[c, d, e]
```

Count:

\\[ 4-2+1=3 \\]

Any subarray starting before `left` would include an invalid portion, because the earlier window was already too large in terms of distinct elements.

Therefore, these are exactly the valid subarrays ending at `right`.

## **11.4 Count subarrays with exactly K distinct elements**

A common problem:

> Count all subarrays containing exactly `k` distinct integers.

Trying to maintain "exactly `k`" directly can be awkward.

Instead, use this mathematical identity:

\\[ \boxed{Exactly(K)=AtMost(K)-AtMost(K-1)} \\]

Why does this work?

Suppose:

```
At most 3 distinct:
    10 subarrays

At most 2 distinct:
    6 subarrays
```

The subarrays that have at most two distinct elements appear in both counts.

Subtract them.

What remains are the subarrays with exactly three distinct elements:

\\[ 10-6=4 \\]

Java:

```

public static long subarraysWithKDistinct(int[] arr, int k) {

    if (k <= 0) {
        return 0;
    }

    return subarraysAtMostKDistinct(arr, k)
         - subarraysAtMostKDistinct(arr, k - 1);
}

```

This technique is incredibly useful.

It appears in:

- Exactly K distinct integers.
- Binary subarrays with sum equal to K.
- Subarrays with exactly K odd numbers.
- Substrings with exactly K distinct characters.

The general transformation is:

\\[ \boxed{Exactly(K)=AtMost(K)-AtMost(K-1)} \\]

But the helper function needs to represent the correct "at most" condition for the specific problem.

## **11.5 Example: Binary subarrays with sum exactly K**

Suppose:

```
arr = [1, 0, 1, 0, 1]
k = 2
```

We want the number of subarrays whose sum is exactly `2`.

Because all elements are non-negative, the window sum can be maintained using sliding window.

We can write:

\\[ ExactlySum(K)=AtMostSum(K)-AtMostSum(K-1) \\]

```

public static long binarySubarraysWithSum(int[] arr, int goal) {

    if (goal < 0) {
        return 0;
    }

    return countSubarraysWithSumAtMost(arr, goal)
         - countSubarraysWithSumAtMost(arr, goal - 1);
}

private static long countSubarraysWithSumAtMost(int[] arr, int limit) {

    if (limit < 0) {
        return 0;
    }

    int left = 0;
    long sum = 0;
    long count = 0;

    for (int right = 0; right < arr.length; right++) {

        sum += arr[right];

        while (sum > limit) {
            sum -= arr[left];
            left++;
        }

        count += right - left + 1;
    }

    return count;
}

```

This works because a binary array contains only non-negative values.

With arbitrary negative numbers, this sliding-window counting strategy would not work in general.

# **12. When the usual sliding window fails**

This section is important because it prevents you from applying the pattern incorrectly.

Not every subarray problem can be solved by moving `left` and `right`.

## **12.1 Negative numbers break ordinary sum windows**

Problem:

> Find the shortest subarray whose sum is at least `k`.

Input:

```
arr = [2, -1, 2]
k = 3
```

The complete window has sum `3`.

But if the array has negative values, expanding the window can reduce the sum, and shrinking it can increase the sum.

That breaks the usual monotonic behavior.

For arbitrary positive and negative numbers, a standard solution is:

```
Prefix sums + Monotonic deque
```

We'll cover it in the advanced section.

## **12.2 When the objective depends on an order statistic**

Problem:

> Find the median of every window of size `k`.

A simple sum or frequency count is not enough.

You need a structure that can efficiently maintain ordered values.

Possible tools include:

- Two heaps with lazy deletion.
- A balanced ordered structure.
- A Fenwick tree when values can be coordinate-compressed.

This is still a moving-window problem, but the window state needs a more powerful data structure.

## **12.3 When the range is not contiguous**

Problem:

> Find any combination of elements whose sum equals `k`.

This is not a sliding-window problem merely because it involves an array.

The elements do not have to be contiguous.

You may need:

- Hashing.
- Backtracking.
- Dynamic programming.
- Meet in the middle.

**Sliding window is fundamentally about contiguous ranges.**

## **12.4 When there is no efficient way to repair the window**

Suppose a condition becomes invalid after adding an element, but removing elements from the left cannot reliably restore validity.

Then the ordinary expand/shrink pattern may not apply.

You need to analyze the property, not just copy a template.

# **13. Advanced sliding windows: Monotonic deque**

Now let's study a very important advanced pattern.

Problem:

> Find the maximum element in every subarray of size `k`.

Input:

```
arr = [1, 3, -1, -3, 5, 3, 6, 7]
k = 3
```

Expected result:

```
[3, 3, 5, 5, 6, 7]
```

The windows are:

```
[1, 3, -1]    -> 3
[3, -1, -3]   -> 3
[-1, -3, 5]   -> 5
[-3, 5, 3]    -> 5
[5, 3, 6]     -> 6
[3, 6, 7]     -> 7
```

## **13.1 Why is a normal sliding window insufficient?**

For a sum, we know how to update:

```
New sum = Old sum - outgoing + incoming
```

But for a maximum, suppose:

```
Window = [5, 2, 4]
Maximum = 5
```

Now `5` leaves:

```
Window = [2, 4]
```

What is the new maximum?

We cannot recover it from the previous maximum alone.

We need to know the next-largest candidate.

A naive approach would scan the entire window every time, giving:

\\[ O(nk) \\]

We need something better.

## **13.2 The key observation**

Suppose we have:

```
[5, 2, 4]
```

When the new value `4` enters, the value `2` becomes irrelevant for future maximum calculations as long as `4` remains in the window.

Why?

- `4` is larger than `2`.
- `4` entered later.
- `4` will leave later than `2`.

So `2` can never be the maximum of a future window before `4` leaves.

We can discard it.

This gives us the concept of a **monotonic decreasing deque**.

The deque stores indices of potential maximum elements, with their corresponding values arranged in decreasing order.

Example:

```
Values: [5, 2, 4]

Deque values:
5, 4
```

The values decrease from front to back.

The front is always the maximum.

## **13.3 Operations**

For every incoming index `right`:

1. Remove indices from the front that are outside the window.
2. Remove indices from the back whose values are smaller than or equal to the incoming value.
3. Add the incoming index at the back.
4. The front now represents the maximum.

Why remove smaller values from the back?

Because they are dominated by the newer, larger value.

Why remove expired indices from the front?

Because they are no longer inside the current window.

## **13.4 Java implementation**

```

public static int[] maxSlidingWindow(int[] nums, int k) {

    if (nums == null || k <= 0 || k > nums.length) {
        throw new IllegalArgumentException("Invalid input");
    }

    int n = nums.length;

    int[] result = new int[n - k + 1];

    Deque<Integer> deque = new ArrayDeque<>();

    for (int right = 0; right < n; right++) {

        // 1. Remove indices outside the current window.
        while (!deque.isEmpty() && deque.peekFirst() <= right - k) {
            deque.pollFirst();
        }

        // 2. Remove dominated values from the back.
        while (!deque.isEmpty()
                && nums[deque.peekLast()] <= nums[right]) {
            deque.pollLast();
        }

        // 3. Insert current index.
        deque.offerLast(right);

        // 4. Record maximum once the first full window exists.
        if (right >= k - 1) {
            result[right - k + 1] = nums[deque.peekFirst()];
        }
    }

    return result;
}

```

## **13.5 Why store indices instead of values?**

Because we need to know when an element leaves the window.

Suppose the deque contains:

```
[5, 4, 2]
```

If we only store values, it becomes harder to distinguish duplicate values and identify their positions.

Indices solve both problems:

```
Deque indices: [1, 4, 5]
Values:        [5, 4, 2]
```

We can check whether an index is outside the current window:

```
deque.peekFirst() <= right - k
```

## **13.6 Complexity**

Each index:

- Enters the deque once.
- Leaves the deque at most once.

Therefore:

- Time: \\(O(n)\\).
- Space: \\(O(k)\\).

The monotonic deque is one of the most important advanced sliding-window tools.

## **13.7 Minimum in every window**

For minimum values, reverse the comparison.

Use a monotonically increasing deque:

```
while (!deque.isEmpty()
        && nums[deque.peekLast()] >= nums[right]) {
    deque.pollLast();
}
```

The front will represent the minimum.

# **14. Advanced: Shortest subarray with sum at least K, including negative numbers**

Now let's solve a problem where the normal sliding window fails.

Problem:

```
arr = [2, -1, 2]
k = 3
```

Find the shortest non-empty subarray whose sum is at least `k`.

The answer is `3`.

We cannot rely on the ordinary window-sum logic because negative numbers break its monotonicity.

We need:

```
Prefix sum + Monotonic deque
```

## **14.1 Start with prefix sums**

Define:

\\[ prefix[i]=arr[0]+arr[1]+\dots+arr[i-1] \\]

Use an extra position:

```
arr:    [2, -1, 2]

prefix: [0, 2, 1, 3]
index:   0  1  2  3
```

The sum of the subarray from index `i` to `j - 1` is:

\\[ prefix[j]-prefix[i] \\]

We want:

\\[ prefix[j]-prefix[i]\geq K \\]

Rearranging:

\\[ prefix[i]\leq prefix[j]-K \\]

For every ending position `j`, we need to find an earlier prefix position `i` that meets this condition and gives the shortest distance:

\\[ j-i \\]

## **14.2 Why a deque?**

We maintain candidate prefix indices.

Two rules help us:

**Rule 1: If the current prefix makes an earlier prefix redundant, remove the earlier prefix from the back.**

If:

\\[ prefix[j]\leq prefix[last] \\]

then the newer prefix is smaller or equal and occurs later.

It is at least as good for future subarrays because:

- It requires an equal or smaller prefix value.
- It gives a shorter distance to future endpoints.

So we can discard the older candidate.

**Rule 2: While the front produces a valid subarray, calculate its length and remove that front.**

The current prefix may satisfy:

\\[ prefix[j]-prefix[front]\geq K \\]

Record the length and move forward.

## **14.3 Java implementation**

```

public static int shortestSubarrayAtLeastK(int[] nums, int k) {

    int n = nums.length;

    long[] prefix = new long[n + 1];

    for (int i = 0; i < n; i++) {
        prefix[i + 1] = prefix[i] + nums[i];
    }

    Deque<Integer> deque = new ArrayDeque<>();

    int minLength = n + 1;

    for (int right = 0; right <= n; right++) {

        // Find valid subarrays ending at right.
        while (!deque.isEmpty()
                && prefix[right] - prefix[deque.peekFirst()] >= k) {

            int left = deque.pollFirst();
            minLength = Math.min(minLength, right - left);
        }

        // Remove dominated prefix sums.
        while (!deque.isEmpty()
                && prefix[right] <= prefix[deque.peekLast()]) {

            deque.pollLast();
        }

        deque.offerLast(right);
    }

    return minLength == n + 1 ? -1 : minLength;
}

```

Complexity:

- Time: \\(O(n)\\).
- Space: \\(O(n)\\).

This is a good example of a broader lesson:

**Sometimes the right solution is still a moving window, but the state-maintenance technique must change.**

Don't force a simple sum-based window onto an input that contains negative numbers.

# **15. Java sliding-window templates worth understanding**

Templates are useful after you understand the reasoning behind them.

Don't memorize every implementation. Understand what must change in each one.

## **15.1 Fixed-size window**

Use when the window must contain exactly `k` elements.

```
int left = 0;
long state = 0;

for (int right = 0; right < arr.length; right++) {

    // Add incoming element.
    add(arr[right]);

    if (right - left + 1 > k) {

        // Remove outgoing element.
        remove(arr[left]);
        left++;
    }

    if (right - left + 1 == k) {

        // Process the complete window.
    }
}
```

Here, `add()` and `remove()` are placeholders for updating your actual state.

## **15.2 Longest valid window**

Use when you want the largest window satisfying a condition.

```
int left = 0;
int best = 0;

for (int right = 0; right < n; right++) {

    add(arr[right]);

    while (windowIsInvalid()) {
        remove(arr[left]);
        left++;
    }

    // Window is valid here.
    best = Math.max(best, right - left + 1);
}
```

## **15.3 Shortest valid window**

Use when you want the smallest valid window and shrinking preserves the ability to find an optimal answer.

```
int left = 0;
int best = Integer.MAX_VALUE;

for (int right = 0; right < n; right++) {

    add(arr[right]);

    while (windowIsValid()) {

        best = Math.min(best, right - left + 1);

        remove(arr[left]);
        left++;
    }
}
```

## **15.4 Count valid windows**

Use when every suffix of the current valid window is also valid.

```
int left = 0;
long count = 0;

for (int right = 0; right < n; right++) {

    add(arr[right]);

    while (windowIsInvalid()) {
        remove(arr[left]);
        left++;
    }

    count += right - left + 1;
}
```

**Important:** These are reasoning templates, not universal copy-paste solutions. You must verify that the problem's condition has the necessary behavior.

# **16. More important sliding-window problem patterns**

Let's connect the concepts to common interview problems. The best way to master sliding windows is to learn to recognize the underlying pattern, even when the problem statement looks different.

## **16.1 Maximum consecutive ones after flipping at most K zeroes**

Problem:

Given a binary array, you can change at most `k` zeroes into ones. Find the maximum number of consecutive ones.

Example:

```
arr = [1, 1, 0, 0, 1, 1, 1, 0]
k = 2
```

We need the longest contiguous range containing at most two zeroes.

Why?

Because we can flip those zeroes into ones.

Instead of actually modifying the array, maintain:

```
zeroCount <= k
```

This is the same pattern as "longest substring with at most K distinct characters", but our state is a zero count instead of a frequency map.

### **Java**

```

public static int longestOnes(int[] nums, int k) {

    int left = 0;
    int zeroCount = 0;
    int maxLength = 0;

    for (int right = 0; right < nums.length; right++) {

        if (nums[right] == 0) {
            zeroCount++;
        }

        while (zeroCount > k) {

            if (nums[left] == 0) {
                zeroCount--;
            }

            left++;
        }

        maxLength = Math.max(maxLength, right - left + 1);
    }

    return maxLength;
}

```

**Pattern recognition:**

The problem is not really about flipping zeroes. It is about finding the longest window with at most `k` elements of a particular type.

Other variations:

- Longest substring with at most `k` replacements.
- Longest subarray with at most `k` bad elements.
- Longest range with at most `k` operations needed to fix it.

The same reasoning applies whenever you can express the validity condition using an incrementally maintained count.

## **16.2 Fruit Into Baskets**

Problem:

You have an array where every element represents a type of fruit.

You can collect fruit from a contiguous range, but you can carry at most two types.

Find the maximum number of fruits you can collect.

Example:

```
fruits = [1, 2, 1, 2, 3, 2, 2]
```

This is simply:

> Find the longest subarray with at most two distinct values.

Why?

- Each fruit type is one distinct value.
- Each basket can hold one type.
- You have two baskets.
- Therefore, the window can have at most two distinct values.

### **Java**

```

public static int totalFruit(int[] fruits) {

    Map<Integer, Integer> freq = new HashMap<>();

    int left = 0;
    int maxFruits = 0;

    for (int right = 0; right < fruits.length; right++) {

        int fruit = fruits[right];

        freq.put(fruit, freq.getOrDefault(fruit, 0) + 1);

        while (freq.size() > 2) {

            int outgoing = fruits[left];
            int count = freq.get(outgoing) - 1;

            if (count == 0) {
                freq.remove(outgoing);
            } else {
                freq.put(outgoing, count);
            }

            left++;
        }

        maxFruits = Math.max(maxFruits, right - left + 1);
    }

    return maxFruits;
}

```

**Pattern recognition:**

When you see "at most two types", "two categories", or "two distinct values", think:

```
Frequency map + longest valid window
```

The number `2` is not special. The same solution works for any `k`.

## **16.3 Longest repeating character replacement**

Problem:

Given a string and an integer `k`, you can replace at most `k` characters with any other uppercase English character.

Find the length of the longest substring that can be converted into a string containing only one repeated character.

Example:

```
s = "AABABBA"
k = 1
```

Answer:

```
4
```

Consider:

```
"AABA"
```

We have:

```
A -> 3
B -> 1
```

To make all characters equal, change the one `B` to `A`.

That takes one replacement.

The number of replacements required for a window is:

\\[ windowLength-maxFrequency \\]

Why?

Suppose a window has:

```
A -> 4
B -> 2
C -> 1
```

The most frequent character is `A`, with frequency `4`.

We keep the four `A`s and replace the other three characters.

So:

\\[ replacements=7-4=3 \\]

The window is valid when:

\\[ \boxed{windowLength-maxFrequency\leq k} \\]

### **Java implementation**

```

public static int characterReplacement(String s, int k) {

    int[] freq = new int[26];

    int left = 0;
    int maxFrequency = 0;
    int maxLength = 0;

    for (int right = 0; right < s.length(); right++) {

        char ch = s.charAt(right);
        freq[ch - 'A']++;

        maxFrequency = Math.max(
            maxFrequency,
            freq[ch - 'A']
        );

        int windowLength = right - left + 1;

        while (windowLength - maxFrequency > k) {

            char outgoing = s.charAt(left);
            freq[outgoing - 'A']--;

            left++;

            windowLength = right - left + 1;
        }

        maxLength = Math.max(maxLength, windowLength);
    }

    return maxLength;
}

```

### **An interesting optimization**

Notice that we never decrease `maxFrequency` when shrinking the window.

That means `maxFrequency` may represent the highest frequency seen in a previous window, not necessarily the exact maximum frequency in the current window.

Why can this still work for finding the maximum length?

Because we only need to discover whether a window can achieve a new maximum length.

If the recorded maximum frequency came from an earlier window, it can make the current window appear more promising than it really is. But it cannot cause us to return an incorrect, unattainable maximum length: a newly recorded length still corresponds to a real window encountered by the algorithm, and if the current maximum frequency is smaller, the algorithm may simply postpone shrinking until a later right boundary.

This optimization is specific to this maximum-length problem and this validity condition.

**Do not blindly use stale maximum frequencies in every frequency-based window problem.** For problems that need the exact current maximum, or where you must record a valid current window, you must maintain it accurately, potentially with a frequency-of-frequencies structure or another data structure.

# **17. Anagram and permutation windows**

These problems are important because they combine fixed-size windows with frequency maps.

## **17.1 Find all anagrams of a pattern**

Problem:

Given:

```
s = "cbaebabacd"
p = "abc"
```

Find all starting indices where an anagram of `p` appears in `s`.

Answer:

```
[0, 6]
```

Why?

Because:

```
"cba" -> anagram of "abc"
"bac" -> anagram of "abc"
```

Anagrams have two properties:

1. Their lengths are equal.
2. Their character frequencies are equal.

Therefore, the problem becomes:

- Build the frequency of `p`.
- Maintain a window of exactly `p.length()` characters in `s`.
- Compare the frequencies.

### **Simple Java solution**

```

public static List<Integer> findAnagrams(String s, String p) {

    List<Integer> result = new ArrayList<>();

    if (s == null || p == null || p.isEmpty() || p.length() > s.length()) {
        return result;
    }

    int[] need = new int[26];
    int[] window = new int[26];

    for (int i = 0; i < p.length(); i++) {
        need[p.charAt(i) - 'a']++;
    }

    int k = p.length();
    int left = 0;

    for (int right = 0; right < s.length(); right++) {

        window[s.charAt(right) - 'a']++;

        // Keep the window size at most k.
        if (right - left + 1 > k) {
            window[s.charAt(left) - 'a']--;
            left++;
        }

        // Check complete windows.
        if (right - left + 1 == k
                && Arrays.equals(need, window)) {

            result.add(left);
        }
    }

    return result;
}

```

Complexity:

- Building frequency: \\(O(k)\\).
- There are \\(O(n)\\) windows.
- Each comparison examines 26 entries.

Since the alphabet size is constant:

\\[ O(n\times26)=O(n) \\]

Space:

\\[ O(26)=O(1) \\]

### **Can we avoid comparing all 26 frequencies each time?**

Yes.

You can maintain a count of matched frequency requirements, as in Minimum Window Substring.

Or maintain a difference array and count how many character frequencies still differ.

For a fixed 26-character alphabet, the simpler comparison is often perfectly acceptable.

## **17.2 Permutation in String**

Problem:

Given two strings `s1` and `s2`, determine whether `s2` contains any permutation of `s1`.

Example:

```
s1 = "ab"
s2 = "eidbaooo"
```

Answer:

```
true
```

Because the substring `"ba"` is a permutation of `"ab"`.

This is exactly the same problem as checking whether a fixed-size window has the same frequency distribution as the pattern.

**Pattern recognition:**

When the statement includes:

- Anagram.
- Permutation of a string.
- Rearrangement of characters.
- Same character frequencies.

Think:

```
Fixed-size window + Frequency count
```

# **18. Sliding-window product problems**

Another common variation is product instead of sum.

Problem:

> Given an array of positive integers, count the number of contiguous subarrays whose product is less than `k`.

Example:

```
nums = [10, 5, 2, 6]
k = 100
```

Answer:

```
8
```

The product of a window is:

\\[ product'=product\times incoming \\]

When the product becomes too large, remove elements from the left:

\\[ product'=product/outgoing \\]

This works because all numbers are positive.

Adding a positive number by multiplication cannot decrease the product when elements are at least `1`.

### **Java implementation**

```

public static int numSubarrayProductLessThanK(int[] nums, int k) {

    if (k <= 1) {
        return 0;
    }

    int left = 0;
    long product = 1;
    int count = 0;

    for (int right = 0; right < nums.length; right++) {

        product *= nums[right];

        while (product >= k && left <= right) {
            product /= nums[left];
            left++;
        }

        count += right - left + 1;
    }

    return count;
}

```

The same counting insight applies:

Once the current window has product less than `k`, all its suffixes ending at `right` also have product less than `k`.

Therefore:

\\[ count+=right-left+1 \\]

**Important assumptions:** This implementation is intended for positive integer elements (in particular, values of at least `1`). Handle `k <= 1` as shown. With zero or negative elements, the product-based validity behavior changes and this template is not generally applicable.

# **19. More advanced counting: Subarrays with a score less than K**

Consider this problem:

> Count subarrays whose score is less than `k`, where the score is the sum of the subarray multiplied by its length.

The score is:

\\[ score=(sum)\times(length) \\]

Example:

```
arr = [2, 1, 4]
k = 10
```

Suppose the current window is:

```
[2, 1]
```

Then:

```
sum = 3
length = 2

score = 3 * 2 = 6
```

We need:

\\[ sum\times length\<k \\]

For positive array elements:

- Expanding increases or preserves sum.
- Expanding increases length.
- Therefore, the score does not decrease.
- Shrinking reduces or preserves the score.

This means ordinary variable-size sliding window applies.

### **Java**

```

public static long countSubarraysWithScoreLessThanK(
        int[] nums, long k) {

    int left = 0;
    long sum = 0;
    long count = 0;

    for (int right = 0; right < nums.length; right++) {

        sum += nums[right];

        while (left <= right
                && sum * (right - left + 1L) >= k) {

            sum -= nums[left];
            left++;
        }

        count += right - left + 1L;
    }

    return count;
}

```

This is a good example of why you should derive the condition instead of looking only for the words "sum" or "subarray."

A window is useful because the calculated score behaves monotonically as we expand and shrink.

# **20. Multiple conditions in one window**

Some problems combine several constraints.

Example:

> Find the longest substring with:
>
> - At most 2 distinct characters.
> - At most 3 occurrences of a particular character.
> - No more than 4 vowels.

You can maintain multiple pieces of state:

```
Map<Character, Integer> freq = new HashMap<>();

int vowelCount = 0;
int specialCharCount = 0;
```

When a character enters, update every relevant state.

When a character leaves, reverse those updates.

Then define validity as the conjunction of all conditions:

\\[ valid = (distinct\leq2) \land(vowels\leq4) \land(specialCount\leq3) \\]

Shrink while any constraint is violated.

Conceptually:

```
while (freq.size() > 2
        || vowelCount > 4
        || specialCharCount > 3) {

    remove(s.charAt(left));
    left++;
}
```

This pattern is powerful.

The difficulty is not moving the window. It is carefully maintaining all the constraints without losing synchronization.

**Practical rule:** Every time you add or remove an element, update all state variables that depend on that element.

# **21. Two pointers vs sliding window**

These two techniques are closely related, which often causes confusion.

| Two pointers                                | Sliding window                                   |
| ------------------------------------------- | ------------------------------------------------ |
| Uses two indices/pointers                   | Uses two boundaries for a range                  |
| Pointers can move in different directions   | Usually both boundaries move forward             |
| Can process pairs or sorted arrays          | Typically processes contiguous ranges            |
| May not maintain a window's aggregate state | Usually maintains state about the current window |
| Example: Two Sum II                         | Example: Longest substring without repeats       |

Example: Two Sum II, sorted array:

```
[1, 2, 4, 6, 8]
 L           R
```

You move pointers according to the sum:

- Sum too small: move `L` right.
- Sum too large: move `R` left.

This is a two-pointer technique, not a sliding window in the usual sense.

Example: longest substring:

```
"abcabc"

 L  R
[ a b c ]
```

You maintain a contiguous range and adjust its boundaries according to validity.

That is a sliding window.

A useful relationship is:

**Sliding window is a specialized two-pointer technique for maintaining a contiguous range.**

# **22. How to derive a solution in an interview**

Now let's build a practical thought process. This is more valuable than memorizing solutions.

Suppose the interviewer gives you an unfamiliar problem involving an array or string.

Follow these steps.

## **Step 1: Identify whether the problem involves a contiguous range**

Look for:

- Subarray.
- Substring.
- Consecutive elements.
- Continuous segment.
- A range of adjacent elements.

Ask:

> Do the selected elements have to be next to each other?

If the answer is no, ordinary sliding window is probably not the appropriate pattern.

## **Step 2: Identify the objective**

Classify it.

| Objective                                             | Typical window                        |
| ----------------------------------------------------- | ------------------------------------- |
| Maximum/minimum over exactly `k` consecutive elements | Fixed-size                            |
| Longest range satisfying a condition                  | Variable-size, shrink while invalid   |
| Shortest range satisfying a condition                 | Variable-size, shrink while valid     |
| Count all ranges satisfying an at-most condition      | Variable-size plus `right - left + 1` |
| Every window's maximum/minimum                        | Fixed-size plus monotonic deque       |
| Smallest range satisfying frequency requirements      | Variable-size plus frequency map      |

This gives you a starting point.

## **Step 3: Identify the state**

Ask:

> What information do I need to know whether my current window is valid or to calculate the answer?

Examples:

| Condition                     | State                                        |
| ----------------------------- | -------------------------------------------- |
| Sum at most K                 | `sum`                                        |
| Product below K               | `product`                                    |
| No repeated character         | Frequency map                                |
| At most K distinct elements   | Frequency map and distinct count             |
| At most K zeroes              | `zeroCount`                                  |
| All target characters present | Required/current frequency and matched count |
| Maximum in each window        | Monotonic deque                              |

Don't store information that you don't need.

## **Step 4: Decide how to update the state**

When an element enters:

```
add(incoming);
```

When an element leaves:

```
remove(outgoing);
```

Try to make both operations efficient.

Ideally:

\\[ O(1) \\]

If adding/removing an element requires scanning the entire window, your solution may lose its linear complexity.

## **Step 5: Check the validity behavior**

This is the most important reasoning step.

Ask:

> What happens to the condition when I expand the right boundary?

And:

> What happens when I shrink the left boundary?

For example:

| Condition                               | Expand right             | Shrink left              |
| --------------------------------------- | ------------------------ | ------------------------ |
| Sum of non-negative numbers             | Non-decreasing           | Non-increasing           |
| Number of distinct elements             | Non-decreasing           | Non-increasing           |
| Zero count                              | Non-decreasing           | Non-increasing           |
| Product of positive integers at least 1 | Non-decreasing           | Non-increasing           |
| Sum with arbitrary negative values      | Can increase or decrease | Can increase or decrease |

This helps you decide whether the normal window strategy is valid.

## **Step 6: Decide where to update the answer**

This depends on the objective.

**Longest valid:**

```
while (invalid) {
    shrink();
}

updateMaximum();
```

**Shortest valid:**

```
while (valid) {
    updateMinimum();
    shrink();
}
```

**Count at most:**

```
while (invalid) {
    shrink();
}

count += right - left + 1;
```

**Fixed-size:**

```
if (windowSize == k) {
    updateAnswer();
}
```

**Maximum/minimum of each fixed-size window:**

Use a monotonic deque.

## **Step 7: Prove that the pointers never need to move backward**

A useful question is:

> Once I discard an element from the left, could it become necessary again later?

For a conventional longest-window problem with an at-most constraint, if the discarded element is the reason the current window is invalid, then keeping it in a later, larger window cannot help.

For minimum-window problems, once a valid window is found, moving the left boundary to try a smaller valid range is also justified because future right endpoints will only extend beyond the current one.

If you cannot establish why a discarded starting point is permanently unnecessary, you may not have a correct sliding-window algorithm.

## **Step 8: Derive complexity**

Check the total pointer movement:

```
right moves forward at most n times.
left moves forward at most n times.
```

If every add/remove operation is \\(O(1)\\) expected time, total time is:

\\[ O(n) \\]

Then calculate auxiliary space:

- A few variables: \\(O(1)\\).
- Frequency map: up to \\(O(k)\\) or \\(O(|\Sigma|)\\).
- Deque: up to \\(O(k)\\) for a fixed window, or \\(O(n)\\) in other variants.

# **23. Common mistakes and how to avoid them**

These mistakes are responsible for many incorrect sliding-window solutions.

## **Mistake 1: Using&#x20;**`if`**&#x20;instead of&#x20;**`while`

Incorrect:

```
if (sum > k) {
    sum -= arr[left];
    left++;
}
```

Correct for a typical at-most constraint:

```
while (sum > k) {
    sum -= arr[left];
    left++;
}
```

Why?

One removal may not be sufficient.

Example:

```
window sum = 50
limit = 10
```

Removing one element might reduce the sum to `40`, which is still invalid.

Keep shrinking until validity is restored.

## **Mistake 2: Updating the answer before restoring validity**

For longest-valid-window problems, this is wrong:

```
add(arr[right]);

maxLength = Math.max(maxLength, right - left + 1);

while (invalid) {
    shrink();
}
```

You might record an invalid window.

Correct:

```
add(arr[right]);

while (invalid) {
    shrink();
}

maxLength = Math.max(maxLength, right - left + 1);
```

For shortest-valid-window problems, the opposite ordering is needed: record while the window is valid, then shrink.

## **Mistake 3: Forgetting to remove zero-frequency map entries**

Incorrect:

```
freq.put(ch, freq.get(ch) - 1);
```

If the count becomes zero, the character still exists as a map key.

Then:

```
freq.size()
```

will give the wrong number of distinct elements.

Correct:

```
int count = freq.get(ch) - 1;

if (count == 0) {
    freq.remove(ch);
} else {
    freq.put(ch, count);
}
```

## **Mistake 4: Using sliding window with negative numbers without proving correctness**

A sum-based window often relies on non-negative values.

With negative values, expanding might reduce the sum and shrinking might increase it.

Do not assume the ordinary template is correct.

Consider prefix sums, hash maps, or a monotonic deque instead.

## **Mistake 5: Confusing exactly K with at most K**

For an at-most problem:

```
while (distinct > k) {
    shrink();
}
```

For exactly K:

```
while (distinct > k) {
    shrink();
}

if (distinct == k) {
    recordAnswer();
}
```

For counting exactly K, the more general solution is often:

```
atMost(k) - atMost(k - 1)
```

## **Mistake 6: Incorrect window-size calculations**

The correct inclusive window length is:

```
right - left + 1
```

A frequent error is forgetting `+1`.

For example:

```
left = 2
right = 5

Elements: indices 2, 3, 4, 5

Count = 5 - 2 + 1 = 4
```

## **Mistake 7: Not handling edge cases**

Check:

- Empty array/string.
- `k <= 0`.
- `k > n`.
- No valid subarray.
- Negative target.
- Duplicate characters or values.
- Very large sums/products.
- Integer overflow.

For Java, use `long` when sums or counts might exceed the range of `int`.

For example, the maximum count of subarrays can be:

\\[ \frac{n(n+1)}{2} \\]

That can exceed `Integer.MAX_VALUE`.

## **Mistake 8: Trying to use a single universal template**

A fixed-size window, longest-valid window, minimum-valid window, and monotonic-deque window have different invariants.

The code may look similar, but the conditions and timing of answer updates are different.

First identify the objective. Then choose the template.

# **24. How to prove a sliding-window solution is correct**

This is especially useful in interviews and when you are unsure whether the pattern actually works.

A sliding-window algorithm usually needs to establish three properties.

## **24.1 The window invariant**

An invariant is something that must remain true at a particular point in the algorithm.

For example, in longest substring with at most `k` distinct characters:

After this code:

```
while (freq.size() > k) {
    remove(s.charAt(left));
    left++;
}
```

The invariant is:

\\[ freq.size()\leq k \\]

Whenever we update the maximum length, the window is valid.

That proves we never record an invalid window.

## **24.2 Every possible candidate is considered**

For a longest-window problem, consider the optimal subarray ending at index `right`.

Because the validity condition is an at-most constraint, the algorithm moves `left` only when it must remove enough elements to restore validity.

It therefore retains the earliest valid starting position for that `right`.

That gives the longest valid window ending at `right`.

Since every possible ending position is processed, the maximum over these windows is the global optimum.

For minimum-window problems, the reasoning is different: while the current window is valid, we record it and keep moving `left` to explore shorter valid candidates. The algorithm doesn't discard a potentially better answer without considering it.

## **24.3 No unnecessary repeated work**

Both pointers move only forward.

```
left:  0 -> 1 -> 2 -> 3 -> ... -> n
right: 0 -> 1 -> 2 -> 3 -> ... -> n
```

Neither moves backward.

Therefore, there are at most `2n` pointer movements.

This is why the usual complexity is linear rather than quadratic.

# **25. Advanced data structures used with sliding windows**

Not every sliding-window problem can be solved using only variables and frequency maps.

Sometimes the challenge is maintaining a more complicated property efficiently.

Here is an overview of the important combinations.

| Problem                                                   | Data structure                | Why?                                 |
| --------------------------------------------------------- | ----------------------------- | ------------------------------------ |
| Window sum                                                | Variable                      | Add incoming, subtract outgoing      |
| Distinct values                                           | HashMap                       | Maintain frequencies                 |
| First negative element                                    | Queue / Deque                 | Track negative indices               |
| Window maximum                                            | Monotonic decreasing deque    | Maintain maximum candidates          |
| Window minimum                                            | Monotonic increasing deque    | Maintain minimum candidates          |
| Window median                                             | Two heaps or ordered multiset | Maintain order statistics            |
| Count subarrays with exactly K                            | Sliding window + subtraction  | Difference of two at-most counts     |
| Shortest subarray with sum at least K, arbitrary integers | Prefix sums + monotonic deque | Ordinary sum window is not monotonic |

A particularly useful one to understand is finding the first negative element in every fixed-size window.

## **25.1 First negative number in every window**

Input:

```
arr = [12, -1, -7, 8, -15, 30, 16, 28]
k = 3
```

Windows and answers:

```
[12, -1, -7]   -> -1
[-1, -7, 8]    -> -1
[-7, 8, -15]   -> -7
[8, -15, 30]   -> -15
[-15, 30, 16]  -> -15
[30, 16, 28]   -> None
```

We don't need to inspect every element of each window.

Keep the indices of negative elements in a deque.

For each new element:

1. If it is negative, add its index.
2. Remove indices that have left the window.
3. If the deque is not empty, the first negative is at its front.

Java:

```
public static List<Integer> firstNegativeInEveryWindow(
        int[] arr, int k) {

    if (arr == null || k <= 0 || k > arr.length) {
        throw new IllegalArgumentException("Invalid input");
    }

    Deque<Integer> negatives = new ArrayDeque<>();
    List<Integer> result = new ArrayList<>();

    int left = 0;

    for (int right = 0; right < arr.length; right++) {

        // Track negative element indices.
        if (arr[right] < 0) {
            negatives.offerLast(right);
        }

        // Remove expired indices.
        if (!negatives.isEmpty() && negatives.peekFirst() < left) {
            negatives.pollFirst();
        }

        // Process complete windows.
        if (right - left + 1 == k) {

            result.add(
                negatives.isEmpty()
                    ? 0
                    : arr[negatives.peekFirst()]
            );

            left++;
        }
    }

    return result;
}
```

Here `0` represents the absence of a negative number.

The important idea is that the deque contains only the elements we might need as answers.

This is a recurring optimization strategy: **don't maintain the entire window when you only need certain candidates from it.**

## **25.2 Sliding-window median**

For a median, maintaining a normal frequency map is not enough.

Imagine:

```
Window = [1, 3, 5, 7, 9]
Median = 5
```

When `1` leaves and `10` enters:

```
Window = [3, 5, 7, 9, 10]
Median = 7
```

We need to maintain the ordering of elements as the window changes.

A common solution uses two heaps:

```
          Upper half
          Min Heap

              7
             / \
            9  10


          Lower half
          Max Heap

              5
             / \
            3   ...
```

Maintain:

- Max-heap for the lower half.
- Min-heap for the upper half.
- Their sizes differ by at most one.
- The median comes from the heap roots.

The complication is removing arbitrary outgoing elements from heaps. Java's `PriorityQueue.remove(Object)` takes linear time in the worst case.

Common solutions use **lazy deletion**:

- Mark outgoing values as expired.
- Remove expired values when they reach a heap's top.
- Keep heap sizes balanced using valid elements.

This is a reminder that the overall pattern can be a sliding window even when maintaining the window state requires a more advanced data structure.

# **26. How to choose between sliding window and other subarray techniques**

A very useful interview skill is knowing when to stop trying sliding window.

Consider these common alternatives.

| Problem characteristic                                 | Technique to consider                           |
| ------------------------------------------------------ | ----------------------------------------------- |
| Fixed-size contiguous range, incremental state         | Fixed sliding window                            |
| Variable-size range with monotonic validity            | Variable sliding window                         |
| Count exactly K using an at-most property              | Two sliding-window counts                       |
| Arbitrary negative numbers and sum constraints         | Prefix sums + deque or other prefix-sum methods |
| Count subarrays whose sum equals K, arbitrary integers | Prefix sums + HashMap                           |
| Maximum sum contiguous subarray                        | Kadane's algorithm                              |
| Range minimum/maximum queries over a static array      | Sparse table or segment tree                    |
| Dynamic range sum/min/max queries                      | Fenwick tree or segment tree                    |
| Non-contiguous selection                               | DP, backtracking, hashing, etc.                 |

For example:

### **Problem A**

> Find the number of subarrays whose sum equals K.

When all elements are positive, a sliding-window approach may work.

But with arbitrary negative numbers, use prefix sums and a hash map.

Why?

For each position `j`, we need to count earlier prefixes satisfying:

\\[ prefix[j]-prefix[i]=K \\]

Rearrange:

\\[ prefix[i]=prefix[j]-K \\]

A hash map stores the number of times each prefix sum has occurred.

This works regardless of negative numbers.

### **Problem B**

> Find the maximum sum of a contiguous subarray.

Think of Kadane's algorithm.

Why?

We need to decide whether extending the current subarray is better than starting a new one. This is a different optimization strategy.

### **Problem C**

> Find the maximum element in every window of size K.

Think of a monotonic deque.

Why?

We need to preserve potential maximum candidates rather than only a single aggregate value.

Learning these distinctions prevents overusing one technique.

# **27. A compact pattern-recognition cheat sheet**

This is a good section to revisit before DSA interviews.

| Problem statement                                         | Think of                       | Main condition/state         |
| --------------------------------------------------------- | ------------------------------ | ---------------------------- |
| Maximum sum of K consecutive elements                     | Fixed window                   | Maintain sum                 |
| Minimum average of K consecutive elements                 | Fixed window                   | Maintain sum                 |
| Number of distinct values in every K-sized range          | Fixed window                   | Frequency map                |
| First negative in every K-sized range                     | Fixed window + deque           | Negative indices             |
| Maximum/minimum in every K-sized range                    | Fixed window + monotonic deque | Candidate indices            |
| Find anagrams in a string                                 | Fixed window + frequency       | Exact frequency match        |
| Longest substring without repeating characters            | Variable window                | No frequency above 1         |
| Longest substring with at most K distinct                 | Variable window                | `distinct <= K`              |
| Longest substring with exactly K distinct                 | Variable window                | `distinct == K`              |
| Longest subarray with at most K zeroes                    | Variable window                | `zeroCount <= K`             |
| Maximum consecutive ones after K flips                    | Variable window                | `zeroCount <= K`             |
| Minimum subarray sum at least K, non-negative values      | Variable window                | `sum >= K`                   |
| Minimum substring containing target characters            | Variable window                | All frequencies satisfied    |
| Count subarrays with at most K distinct                   | Variable window                | Add `right - left + 1`       |
| Count subarrays with exactly K distinct                   | Two at-most counts             | `atMost(K) - atMost(K-1)`    |
| Count binary subarrays with sum K                         | Two at-most counts             | Difference of counts         |
| Count subarrays with product below K                      | Variable window                | `product < K`                |
| Longest repeating character after K changes               | Variable window                | `length - maxFrequency <= K` |
| Shortest subarray with sum at least K, arbitrary integers | Prefix sum + monotonic deque   | Prefix-sum candidates        |
| Median of every window                                    | Sliding window + two heaps     | Ordered elements             |

# **28. A practical practice roadmap (Beginner → Advanced)**

Don't solve these randomly. Practice in an order where each problem teaches a new variation.

These are standard LeetCode problems, with their IDs for easy lookup.

## **Level 1: Understand the basic window**

Focus: fixed-size windows, updating state, and understanding why repeated work can be avoided.

| Problem                                                                              | What you learn                  |
| ------------------------------------------------------------------------------------ | ------------------------------- |
| Maximum Average Subarray I — 643                                                     | Fixed-size window sum           |
| Number of Sub-arrays of Size K and Average Greater than or Equal to Threshold — 1343 | Fixed-size window and counting  |
| Contains Duplicate II — 219                                                          | Bounded index range and hashing |
| Find All Anagrams in a String — 438                                                  | Fixed-size frequency window     |
| Permutation in String — 567                                                          | Frequency equality              |

**Move on when:** You can implement a fixed-size sum and a frequency-based window without looking at a template.

## **Level 2: Basic variable windows**

Focus: expanding, shrinking, and maintaining valid windows.

| Problem                                              | What you learn                    |
| ---------------------------------------------------- | --------------------------------- |
| Minimum Size Subarray Sum — 209                      | Shrink while valid                |
| Longest Substring Without Repeating Characters — 3   | Shrink while invalid              |
| Max Consecutive Ones III — 1004                      | At most K bad elements            |
| Fruit Into Baskets — 904                             | At most K distinct                |
| Longest Substring with At Most K Distinct Characters | Frequency maps and longest window |

**Move on when:** You understand exactly why one problem shrinks while valid and another shrinks while invalid.

## **Level 3: Frequency and counting**

Focus: understanding the state, exact-K transformations, and counting all valid suffixes.

| Problem                                       | What you learn                                   |
| --------------------------------------------- | ------------------------------------------------ |
| Longest Repeating Character Replacement — 424 | Frequency-based validity                         |
| Subarrays with K Different Integers — 992     | Exactly K = At most K − At most K−1              |
| Binary Subarrays With Sum — 930               | At-most counting transformation                  |
| Count Number of Nice Subarrays — 1248         | Exactly K odd elements                           |
| Minimum Window Substring — 76                 | Frequency requirements and shrinking while valid |

**Move on when:** You can derive the `atMost(k)` helper independently and explain why `right - left + 1` counts all valid subarrays ending at `right`.

## **Level 4: Advanced window maintenance**

Focus: maintaining candidates and using different data structures.

| Problem                                                           | What you learn                                               |
| ----------------------------------------------------------------- | ------------------------------------------------------------ |
| Sliding Window Maximum — 239                                      | Monotonic decreasing deque                                   |
| Minimum Operations to Reduce X to Zero — 1658                     | Transform the problem into a longest subarray                |
| Subarray Product Less Than K — 713                                | Product-based counting                                       |
| Sliding Window Median — 480                                       | Two heaps and lazy deletion                                  |
| Shortest Subarray with Sum at Least K — 862                       | Prefix sums and monotonic deque                              |
| Count Subarrays Where Max Element Appears at Least K Times — 2962 | Count valid subarrays using a different boundary observation |
| Count Subarrays With Score Less Than K — 2302                     | Custom window score                                          |

A good target is to solve the levels in order, without looking at solutions first.

# **29. Test your understanding**

Before considering the pattern mastered, make sure you can answer these questions without looking back.

**Conceptual questions**

1. Why is sliding window more efficient than recalculating every subarray?
2. Why does a fixed-size window remove the outgoing element and add the incoming element?
3. What is the difference between fixed-size and variable-size windows?
4. Why do we use `while` instead of `if` when restoring validity?
5. Why does a longest-valid-window problem generally shrink while invalid?
6. Why does a shortest-valid-window problem generally shrink while valid?
7. Why does ordinary sum-based sliding window fail for arbitrary negative values?
8. Why is the average complexity \\(O(n)\\) even when a `while` loop exists inside a `for` loop?
9. Why does `right - left + 1` count all valid subarrays ending at `right` for an at-most constraint?
10. Why does `exactly(K) = atMost(K) - atMost(K - 1)`?
11. Why do monotonic deques store indices instead of just values?
12. When should you replace sliding window with prefix sums or another technique?

**Implementation exercises**

Try writing each of these without referring to the code above:

1. Maximum sum of K consecutive elements.
2. Longest substring without repeating characters.
3. Longest subarray containing at most K zeroes.
4. Count subarrays with exactly K distinct values.
5. Minimum window substring.
6. Maximum element in every K-sized window.

For each implementation, explain the following in your own words:

```
1. What does the window represent?
2. What state am I maintaining?
3. What happens when an element enters?
4. What happens when an element leaves?
5. What makes the window invalid?
6. When do I update the answer?
7. Why is it correct to move left forward permanently?
8. Why is the time complexity O(n)?
```

# **30. The mental model I want you to remember**

Don't remember sliding window as a list of problems.

Remember this mental model:

Imagine you are looking through a moving rectangular frame over an array.

```
Array:
[2, 1, 5, 2, 3, 2, 4, 1]

             ┌─────────┐
             │         │
[2, 1, 5, 2, 3, 2, 4, 1]
             └─────────┘
                Window
```

You maintain some knowledge about what's inside that frame.

For example:

```
Window state:
    Sum = 12
    Distinct = 3
    Zeroes = 1
    Maximum = 5
```

When the frame moves:

- Something leaves.
- Something enters.
- You update your knowledge.
- You decide whether the current frame is useful.

The entire technique is about **avoiding unnecessary recomputation by maintaining the state of a moving contiguous range**.

There are four foundational patterns:

| Pattern          | How to think                                                              |
| ---------------- | ------------------------------------------------------------------------- |
| Fixed-size       | I must maintain exactly K elements.                                       |
| Longest valid    | Expand; when invalid, shrink; record valid windows.                       |
| Shortest valid   | Expand until valid; record; shrink while still valid.                     |
| Counting at most | Restore validity, then count all valid suffixes using `right - left + 1`. |

And two important advanced extensions:

| Extension                     | When to use                                                                            |
| ----------------------------- | -------------------------------------------------------------------------------------- |
| Monotonic deque               | When you need the maximum/minimum of each moving window efficiently.                   |
| Prefix sums + monotonic deque | When arbitrary negative values destroy the monotonic behavior of ordinary sum windows. |

## **My recommended way to approach every new problem**

Use this sequence:

```
Is it a contiguous subarray/substring?
               |
               v
        Is the size fixed?
          /         \
        Yes          No
         |            |
    Fixed Window   Identify the objective
                      |
               ┌──────┼────────┐
               |      |        |
            Longest Shortest  Count
               |      |        |
          Shrink if  Shrink   At-most
           invalid  if valid  counting
               |      |        |
               └──────┼────────┘
                      |
               Identify window state
                      |
               Can it be updated
                 incrementally?
                      |
                 Check whether
               shrinking/expanding
                is logically safe
                      |
                 Choose data
                  structure
                      |
                 Prove O(n)
```

The most important habit is to **prove why moving the left pointer forward is safe** before implementing the algorithm. That is the difference between understanding sliding window and merely recognizing its code.

My suggestion for mastering it: start with *Maximum Average Subarray I*, *Longest Substring Without Repeating Characters*, and *Minimum Size Subarray Sum*. For each, derive the pointers and window invariant from scratch before writing Java. Once those three feel natural, the more advanced variations become much easier.
