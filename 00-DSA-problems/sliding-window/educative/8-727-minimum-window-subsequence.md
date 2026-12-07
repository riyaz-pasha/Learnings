# **LeetCode 727 — Minimum Window Subsequence**

**Difficulty:** Hard\
**Topics:** Dynamic Programming, Two Pointers, Strings

Problem: [727. Minimum Window Subsequence](https://leetcode.com/problems/minimum-window-subsequence/description/?utm_source=chatgpt.com)

## **0. Understand the problem**

We are given two strings:

- `s1`: The source string.
- `s2`: The target string.

We need to find the **shortest contiguous substring of&#x20;**`s1` in which `s2` appears as a subsequence.

Remember the difference:

- **Substring:** Characters must be contiguous.
- **Subsequence:** Characters must appear in the same relative order, but they don't need to be contiguous.

If multiple minimum-length windows exist, return the leftmost one.

If no valid window exists, return `""`.

### **Example 1**

```
s1 = "abcdebdde"
s2 = "bde"

Output = "bcde"
```

Why?

The substring `"bcde"` contains `"bde"` as a subsequence:

```
s1 window: b c d e
s2:        b   d e
```

We can skip `c` because subsequence matching allows skipping characters.

### **Example 2**

```
s1 = "jmeqksfrs"
s2 = "u"

Output = ""
```

Because `u` does not exist in `s1`.

## **1. Clarifying questions to ask the interviewer**

1. **Can&#x20;**`s2`**&#x20;contain repeated characters?**

   Why: We must preserve the order and frequency of characters while matching. For example, `"aab"` requires two occurrences of `a`.
2. **If multiple windows have the same minimum length, should we return the leftmost?**

   Why: This determines how we update our best answer. The problem specifies that we should return the leftmost window.
3. **Can the input strings be empty?**

   Why: Helps establish boundary conditions and avoid invalid indexing.
4. **Are comparisons case-sensitive?**

   Why: Determines whether `'A'` and `'a'` should be treated as different characters.
5. **What are the input size constraints?**

   Why: Helps choose between brute force, dynamic programming, and optimized two-pointer approaches.

## **2. Core intuition**

The important observation is:

**We need to match&#x20;**`s2`**&#x20;as a subsequence, while minimizing the length of the contiguous window in&#x20;**`s1`**.**

There are two useful ways to approach this:

1. Dynamic Programming: Track the starting index of a subsequence match.
2. Two Pointers: Find a complete match, then move backward to shrink the window.

We'll explore both, along with brute force.

## **3. Approach 1: Brute Force — Try Every Starting Position**

### **Intuition**

Instead of generating every substring explicitly, consider every possible starting position in `s1`.

For each starting position:

1. Start matching `s2` from its first character.
2. Move forward through `s1`.
3. Whenever a character matches the next required character in `s2`, advance the target pointer.
4. Once all characters of `s2` are matched, we have found the shortest valid window starting at this position.
5. Update the global answer.

Why is the first valid ending position sufficient?

For a fixed starting index, the earliest ending index that completes `s2` necessarily produces the shortest valid window starting there.

### **Java 24 implementation**

```java
class Solution {

    public String minWindow(String s1, String s2) {

        int n = s1.length();
        int m = s2.length();

        int bestStart = -1;
        int bestLength = Integer.MAX_VALUE;

        // Try every possible starting position in s1.
        for (int start = 0; start < n; start++) {

            int j = 0;

            // Expand the window until we match all of s2.
            for (int end = start; end < n; end++) {

                // Match the next required character of s2.
                if (s1.charAt(end) == s2.charAt(j)) {
                    j++;
                }

                // All characters of s2 have been matched.
                if (j == m) {

                    int currentLength = end - start + 1;

                    // Update only for strictly shorter windows.
                    // Since starts are processed left to right,
                    // equal-length windows retain the leftmost answer.
                    if (currentLength < bestLength) {
                        bestLength = currentLength;
                        bestStart = start;
                    }

                    // No need to expand this starting position further.
                    break;
                }
            }

            // Optional optimization:
            // No future window can be shorter than m.
            // If we already found a window of length m,
            // it must be globally optimal.
            if (bestLength == m) {
                break;
            }
        }

        return bestStart == -1
                ? ""
                : s1.substring(bestStart, bestStart + bestLength);
    }
}
```

### **Complexity analysis**

Let:

- `n = s1.length()`
- `m = s2.length()`

**Time Complexity: O(n²)**

- We consider at most `n` starting positions.
- For each starting position, we may scan the remaining portion of `s1`.
- In the worst case, we examine approximately:

\\[ n+(n-1)+(n-2)+\dots+1 \\]

\\[ = \frac{n(n+1)}{2}=O(n^2) \\]

Each character comparison takes O(1).

**Space Complexity: O(1)**

We only use a few pointers and integer variables.

The returned substring is the output, not auxiliary space.

**Limitation:** With `n = 20,000`, quadratic time can be too expensive.

## **4. Approach 2: Two Pointers — Forward Matching + Backward Shrinking**

This is an intuitive and important interview approach.

### **Core intuition**

Think of the algorithm as two phases:

**Phase 1: Expand forward until we find a valid window.**

We use two pointers:

- `i`: Current position in `s1`.
- `j`: Current position in `s2`.

Whenever:

```
s1.charAt(i) == s2.charAt(j)
```

we advance `j`.

Once `j == s2.length()`, we have successfully matched the entire target subsequence.

**Phase 2: Shrink backward to minimize the window.**

Now we know that the current ending position produces a valid window.

But the window might contain unnecessary characters at the beginning.

So we start moving backward:

- Start from the current ending position in `s1`.
- Start matching `s2` from its last character.
- Whenever characters match, move both pointers backward.
- Continue until we have matched every character of `s2`.

The resulting starting position is the latest possible starting position for that ending index.

That gives us the smallest valid window for that ending index.

### **Visual example**

```
s1 = a b c d e b d d e
s2 = b d e
```

Forward matching:

```
s1 = a b c d e
       |   | |
s2 =   b   d e
```

We found a valid window:

```
b c d e
```

Now shrink backward:

```
s1 = a b c d e
       |   | |
s2 =   b   d e
```

We move backward from `e`, then `d`, then `b`.

The resulting window is:

```
bcde
```

We record it and continue searching for another valid window.

### **Java 24 implementation**

```java
class Solution {

    public String minWindow(String s1, String s2) {

        int n = s1.length();
        int m = s2.length();

        int bestStart = -1;
        int bestLength = Integer.MAX_VALUE;

        int i = 0;

        // Phase 1: Move forward through s1 and match s2.
        while (i < n) {

            int j = 0;

            // Find the next occurrence of the complete subsequence.
            while (i < n && j < m) {

                if (s1.charAt(i) == s2.charAt(j)) {
                    j++;
                }

                i++;
            }

            // We reached the end without matching all of s2.
            if (j < m) {
                break;
            }

            // The valid subsequence ends at i - 1.
            int end = i - 1;

            // Phase 2: Shrink backward to find the latest
            // possible starting position for this ending index.
            j = m - 1;

            while (j >= 0) {

                if (s1.charAt(i - 1) == s2.charAt(j)) {
                    j--;
                }

                i--;
            }

            // i is now the minimum valid starting index.
            int start = i;
            int currentLength = end - start + 1;

            // Strictly shorter preserves the leftmost tie.
            if (currentLength < bestLength) {
                bestLength = currentLength;
                bestStart = start;
            }

            // Resume searching from start + 1.
            // This allows overlapping candidate windows.
            i = start + 1;
        }

        return bestStart == -1
                ? ""
                : s1.substring(bestStart, bestStart + bestLength);
    }
}
```

### **Why do we resume from&#x20;**`start + 1`**?**

This is an important detail.

Suppose we found:

```
s1 = abcdebdde
s2 = bde
```

The first window is:

```
bcde
```

After shrinking backward, its starting position is `1`.

We resume from index `2`, not from the old ending position.

Why?

Because another potentially better window may begin inside the previous window.

If we resume from the ending position, we might skip valid overlapping windows.

### **Complexity analysis**

**Time Complexity: O(n × m) worst case.**

- Forward matching scans `s1`.
- Whenever a complete subsequence is found, backward shrinking scans at most `m` matched characters, although it may also skip characters between matches.
- In the worst case, there can be O(n) candidate matches, each requiring O(n) backward scanning in a loose bound.

A safe worst-case bound for this particular implementation is **O(n²)**, not O(n × m).

**Space Complexity: O(1)**

Only pointers and integer variables are maintained.

**Interview takeaway:** This approach is easy to explain and uses constant extra space, but repeated backward scans can be expensive.

## **5. Approach 3: Dynamic Programming — 2D DP**

Now let's derive a more systematic solution.

### **Core intuition**

Instead of repeatedly checking whether a window contains `s2`, let's remember where a matching subsequence starts.

Define:

```
dp[i][j]
```

Meaning:

**The starting index in&#x20;**`s1`**&#x20;of a subsequence matching the first&#x20;**`j + 1`**&#x20;characters of&#x20;**`s2`**, with the match ending at position&#x20;**`i`**&#x20;in&#x20;**`s1`**.**

If no such subsequence exists, store `-1`.

For example:

```
s1 = abcde
s2 = bde
```

When we process the character `e` at index `4`, we want to know:

Where did the matching subsequence `bde` start?

The answer is index `1`.

Therefore:

```
dp[4][2] = 1
```

### **State transition**

Suppose we are processing:

```
s1[i]
s2[j]
```

There are two possibilities.

**Case 1: Characters do not match**

```
s1.charAt(i) != s2.charAt(j)
```

We cannot extend the subsequence using the current character.

Therefore:

```
dp[i][j] = dp[i - 1][j];
```

We carry forward the previous state.

**Case 2: Characters match**

```
s1.charAt(i) == s2.charAt(j)
```

There are two subcases.

If `j == 0`:

We have matched the first character of `s2`.

Therefore, the subsequence starts at the current index:

```
dp[i][0] = i;
```

If `j > 0`:

We need the previous character of `s2` to have been matched before the current position.

Therefore:

```
dp[i][j] = dp[i - 1][j - 1];
```

### **Recurrence**

\\[ dp[i][j] = \begin{cases} i & j=0 \text{ and characters match}\\\ dp[i-1][j-1] & \text{characters match}\\\ dp[i-1][j] & \text{otherwise} \end{cases} \\]

We initialize unavailable states to `-1`.

### **Java 24 implementation**

```java
class Solution {

    public String minWindow(String s1, String s2) {

        int n = s1.length();
        int m = s2.length();

        // dp[i][j] stores the starting index of a subsequence
        // matching s2[0...j], ending exactly at s1[i].
        //
        // -1 means no such subsequence exists.
        int[][] dp = new int[n][m];

        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }

        int bestStart = -1;
        int bestLength = Integer.MAX_VALUE;

        for (int i = 0; i < n; i++) {

            for (int j = 0; j < m; j++) {

                // Current characters match.
                if (s1.charAt(i) == s2.charAt(j)) {

                    if (j == 0) {

                        // First character of s2:
                        // A new subsequence starts at i.
                        dp[i][j] = i;

                    } else if (i > 0) {

                        // Extend a subsequence ending at i - 1
                        // that already matched s2[0...j-1].
                        dp[i][j] = dp[i - 1][j - 1];
                    }

                } else if (i > 0) {

                    // Current character cannot extend the match.
                    // Preserve the previous row's result.
                    dp[i][j] = dp[i - 1][j];
                }

                // If the final character of s2 is matched,
                // we have a complete valid window ending at i.
                if (j == m - 1 && dp[i][j] != -1) {

                    int start = dp[i][j];
                    int currentLength = i - start + 1;

                    if (currentLength < bestLength) {
                        bestLength = currentLength;
                        bestStart = start;
                    }
                }
            }
        }

        return bestStart == -1
                ? ""
                : s1.substring(bestStart, bestStart + bestLength);
    }
}
```

### **Complexity analysis**

Let `n = s1.length()` and `m = s2.length()`.

**Time Complexity: O(n × m)**

We process every cell of the DP table exactly once.

There are `n × m` cells.

Each cell requires constant-time operations.

**Space Complexity: O(n × m)**

We maintain a two-dimensional DP table of size `n × m`.

This is efficient enough for the given constraints, but we can reduce the memory consumption.

## **6. Approach 4: Optimized Dynamic Programming — 1D DP (Recommended)**

This is the approach I would recommend presenting as the optimal solution in an interview.

We reduce the 2D DP table to a one-dimensional array.

### **Core intuition**

We don't need to remember the entire DP table.

For each prefix of `s2`, we only need to remember:

**The latest starting index of a subsequence matching that prefix.**

Why the latest starting index?

Because for a fixed ending position, a later starting position means a shorter window.

Define:

```
dp[j]
```

Meaning:

The latest starting index of a subsequence matching `s2[0...j]` found so far while processing `s1`.

If no match exists, store `-1`.

### **State transitions**

Suppose:

```
s1[i] = 'd'
s2    = "bde"
```

We process `s2` backward.

Why backward?

Imagine:

```
s1 = "bb"
s2 = "bb"
```

If we process `s2` from left to right, the first `b` in `s1` could update `dp[0]`, and then the same `b` could immediately update `dp[1]`.

That would incorrectly allow one character to match two characters in `s2`.

Processing backward prevents this.

**Case 1:&#x20;**`j == 0`

We matched the first character of `s2`.

```
dp[0] = i;
```

A new subsequence starts at the current index.

**Case 2:&#x20;**`j > 0`

We matched a later character of `s2`.

If the previous prefix exists:

```
dp[j] = dp[j - 1];
```

We extend the existing subsequence.

Because we process backward, `dp[j - 1]` still represents a match using characters before the current `s1[i]`.

### **Visual walkthrough**

Consider:

```
s1 = "abcdebdde"
s2 = "bde"
```

Initially:

```
dp = [-1, -1, -1]
       b   d   e
```

Process `b` at index 1:

```
dp = [1, -1, -1]
```

Process `d` at index 3:

```
dp = [1, 1, -1]
```

Process `e` at index 4:

```
dp = [1, 1, 1]
```

We have found:

```
start = dp[2] = 1
end   = 4
```

Window:

```
s1.substring(1, 5) = "bcde"
```

Continue processing the remaining characters to find potentially shorter windows.

### **Java 24 implementation**

```java
class Solution {

    public String minWindow(String s1, String s2) {

        int n = s1.length();
        int m = s2.length();

        // dp[j] stores the latest starting index of a subsequence
        // matching s2[0...j] found so far.
        //
        // -1 means that the corresponding prefix has not been matched.
        int[] dp = new int[m];

        Arrays.fill(dp, -1);

        int bestStart = -1;
        int bestLength = Integer.MAX_VALUE;

        // Process every character of s1.
        for (int i = 0; i < n; i++) {

            // IMPORTANT: Process s2 backward.
            // This prevents the current s1 character from being
            // reused to match multiple positions in s2.
            for (int j = m - 1; j >= 0; j--) {

                // We can only update a DP state when characters match.
                if (s1.charAt(i) != s2.charAt(j)) {
                    continue;
                }

                if (j == 0) {

                    // Matched the first character of s2.
                    // A new subsequence starts at index i.
                    dp[0] = i;

                } else if (dp[j - 1] != -1) {

                    // Extend the already matched prefix.
                    // Inherit its starting index.
                    dp[j] = dp[j - 1];
                }

                // We have matched the final character of s2.
                // Therefore, a complete valid window exists.
                if (j == m - 1 && dp[j] != -1) {

                    int start = dp[j];
                    int currentLength = i - start + 1;

                    // Update only if strictly shorter.
                    // Equal lengths retain the earlier starting position.
                    if (currentLength < bestLength) {

                        bestLength = currentLength;
                        bestStart = start;
                    }
                }
            }
        }

        // No valid subsequence was found.
        if (bestStart == -1) {
            return "";
        }

        return s1.substring(bestStart, bestStart + bestLength);
    }
}
```

### **Complexity analysis**

Let:

- `n = s1.length()`
- `m = s2.length()`

**Time Complexity: O(n × m)**

We have two nested loops:

- Outer loop processes all `n` characters of `s1`.
- Inner loop processes all `m` characters of `s2`.

Each iteration performs constant-time operations.

Therefore:

\\[ T(n,m)=O(n \times m) \\]

With the given constraints:

```
n <= 20,000
m <= 100
```

Maximum DP iterations:

\\[ 20,000 \times 100 = 2,000,000 \\]

This is efficient.

**Space Complexity: O(m)**

We maintain one array of size `m`.

```
int[] dp = new int[m];
```

No 2D table is required.

### **Why is this better than 2D DP?**

| Approach                    | Time             | Auxiliary space |
| --------------------------- | ---------------- | --------------- |
| Brute force                 | O(n²)            | O(1)            |
| Forward + backward pointers | O(n²) worst case | O(1)            |
| 2D DP                       | O(n × m)         | O(n × m)        |
| 1D DP                       | O(n × m)         | O(m)            |

The 1D DP solution is the best balance of predictable performance and memory usage.

## **7. Edge cases to watch out for**

| Input                  | Expected output | Reason                                |
| ---------------------- | --------------- | ------------------------------------- |
| `"abcdebdde"`, `"bde"` | `"bcde"`        | Standard example                      |
| `"abc"`, `"abc"`       | `"abc"`         | Exact match                           |
| `"abc"`, `"ac"`        | `"abc"`         | Subsequence with skipped character    |
| `"abc"`, `"d"`         | `""`            | Target character missing              |
| `"aaaaa"`, `"aa"`      | `"aa"`          | Repeated characters                   |
| `"aaaaa"`, `"aaa"`     | `"aaa"`         | Repeated target characters            |
| `"abcde"`, `"e"`       | `"e"`           | Single-character target               |
| `"abc"`, `"abcd"`      | `""`            | Target longer than source             |
| `"abcdebdde"`, `"bde"` | `"bcde"`        | Equal-length windows; choose leftmost |

**Important implementation pitfalls:**

1. Always iterate `j` backward in the 1D DP solution.
2. Initialize all DP entries to `-1`, not `0`, because index zero is a valid starting position.
3. Update the answer only when the new window is strictly shorter.
4. Remember that Java's `substring(start, end)` excludes `end`.
5. Check whether a complete subsequence was found before accessing its starting position.

## **8. Correctness intuition for optimized DP**

We can establish correctness using three observations.

**Observation 1:&#x20;**`dp[j]`**&#x20;always represents a valid subsequence match.**

- `dp[0]` is initialized when we find `s2[0]`.
- `dp[j]` is updated only when `s1[i] == s2[j]` and a previous prefix match exists.
- Therefore, every updated state corresponds to a valid subsequence.

**Observation 2: Backward iteration prevents character reuse.**

When processing `s1[i]`, `dp[j - 1]` has not yet been updated using the current character because we iterate backward.

Therefore, one character cannot match multiple positions in `s2`.

**Observation 3: We retain the latest starting index.**

For a matching prefix, a later starting position is always preferable because it produces a shorter window for the same ending position.

Whenever we complete `s2`, we calculate the window length and update the global minimum.

Because we update only for strictly shorter windows, equal-length answers preserve the leftmost occurrence.

Thus, the algorithm returns the shortest valid window with the required tie-breaking rule.

## **9. Interviewer follow-up questions**

### **Q1. Why can't we use the standard Minimum Window Substring sliding window algorithm?**

Minimum Window Substring (LeetCode 76) only cares about character frequencies.

For example:

```
s1 = "bde"
s2 = "bde"
```

Frequency-based sliding window works because the order does not matter.

But consider:

```
s1 = "deb"
s2 = "bde"
```

All required characters exist with the correct frequencies, but `"deb"` does not contain `"bde"` as a subsequence.

Here, ordering is essential.

Therefore, a frequency map and standard sliding-window validity condition are insufficient.

### **Q2. Why do we iterate through&#x20;**`s2`**&#x20;backward in 1D DP?**

To prevent using the same character of `s1` multiple times.

Consider:

```
s1 = "b"
s2 = "bb"
```

If we iterate forward:

1. Match the first `b`: `dp[0] = 0`.
2. Match the second `b`: `dp[1] = dp[0] = 0`.

We incorrectly conclude that `"b"` contains `"bb"`.

Backward iteration prevents this because `dp[0]` is not updated until after `dp[1]` has been processed.

### **Q3. Why do we store starting indices instead of boolean values?**

A boolean only tells us whether a subsequence exists.

But we need to minimize the window length.

For example:

```
s1 = "abcde"
s2 = "bde"
```

Knowing that `"bde"` exists is insufficient.

We also need to know where its matching subsequence started.

Storing the starting index allows us to calculate:

```
int length = end - start + 1;
```

### **Q4. Why do we store the latest starting index?**

Suppose we have two valid ways to match the same target prefix:

```
Earlier start = 2
Later start   = 5
```

For the same ending index:

```
Window 1 length = end - 2 + 1
Window 2 length = end - 5 + 1
```

The second window is shorter.

Therefore, retaining the latest starting index is the right optimization.

### **Q5. Can we solve this using recursion?**

Yes.

We can define a recursive state using:

```
solve(i, j)
```

where:

- `i` is the current index in `s1`.
- `j` is the current index in `s2`.

At each step, we either skip a character in `s1` or match it when possible.

However, without memoization, repeated states cause exponential work.

With memoization, we can achieve polynomial complexity, but the iterative DP is simpler and avoids recursion overhead.

### **Q6. Can we optimize the DP further using character positions?**

Yes.

We can preprocess the next occurrence of each character in `s1`.

For every index and character, store the next position where that character occurs.

Then, for each candidate starting position, greedily find the next matching character of `s2`.

This is useful when there are many queries against the same `s1`.

However, preprocessing requires additional memory, and for this problem's constraints, 1D DP is a simpler choice.

### **Q7. What happens if&#x20;**`s2`**&#x20;contains repeated characters?**

Nothing special is required.

For example:

```
s1 = "abcabc"
s2 = "aabc"
```

Backward DP iteration ensures that each occurrence in `s1` is used at most once.

Repeated characters are handled naturally.

### **Q8. What if the interviewer asks for the shortest window ending at every position?**

That is exactly the information the DP maintains.

When processing position `i`, if `s1[i]` matches the final character of `s2` and the previous prefix can be matched, we have a valid window ending at `i`.

The latest starting index gives the shortest such window.

## **10. Final interview recommendation**

I would present the solutions in this order:

| Priority | Approach                    | Time             | Space    |
| -------- | --------------------------- | ---------------- | -------- |
| 1        | Brute force                 | O(n²)            | O(1)     |
| 2        | Forward + backward pointers | O(n²) worst case | O(1)     |
| 3        | 2D DP                       | O(n × m)         | O(n × m) |
| 4        | 1D DP                       | O(n × m)         | O(m)     |

**My recommendation: Use 1D DP as the final interview solution.**

Three things to remember:

1. Store the starting index rather than a boolean.
2. Iterate over `s2` backward to prevent character reuse.
3. Update the answer only when the window is strictly shorter to preserve the leftmost tie.

The most important mental model is:

**For every prefix of the target subsequence, remember the latest possible starting position. When the final character matches, calculate the window length and update the global minimum.**

### **Further reading**

- [LeetCode 727 — DP explanation and implementations](https://leetcode.doocs.org/en/lc/727/?utm_source=chatgpt.com)
- [LeetCode 76 — Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/?utm_source=chatgpt.com)

The key distinction between LeetCode 76 and 727 is that **76 tracks frequencies, whereas 727 tracks subsequence ordering.**
