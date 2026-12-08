# **2486. Append Characters to String to Make Subsequence**

**Difficulty:** Medium\
**Pattern:** Two Pointers / Greedy\
**Key concept:** Match characters in order and append only the unmatched suffix of `t`.

## **0. Understand the problem**

We are given two strings:

- `s`: The original string.
- `t`: The target string that we want to make a subsequence of `s`.

We are allowed to **append characters only to the end of&#x20;**`s`.

Our task is to find the minimum number of characters we need to append so that `t` becomes a subsequence of the modified `s`.

Remember:

A subsequence does not need to be contiguous. Characters only need to appear in the same relative order.

### **Example 1**

```
s = "coaching"
t = "coding"
```

Let's match characters of `t` against `s`.

```
s = c o a c h i n g
    ↑   ↑     ↑

t = c o d i n g
    ✓ ✓   ✓ ✓ ✓
```

We successfully matched:

```
c → o → i → n → g
```

But we couldn't match `d`.

Actually, after matching `c` and `o`, we need `d`, but it doesn't exist in the remaining part of `s`.

Since we can only append characters to the end, we must append the entire unmatched suffix of `t`:

```
Append = "ding"
```

Final:

```
s = "coachingding"
t = "coding"
```

Answer = **4**

### **The most important observation**

Once we fail to match a character in `t`, we cannot continue matching subsequent characters using the existing `s`.

Why?

Because appended characters can only go at the end of `s`.

Therefore, the answer is simply:

```
Length of t - Number of characters successfully matched
```

## **1. Clarifying questions to ask the interviewer**

| Question                                         | Why clarify?                                                                    |
| ------------------------------------------------ | ------------------------------------------------------------------------------- |
| Can we append characters only at the end of `s`? | This determines whether a greedy two-pointer solution works.                    |
| Can characters in `t` be skipped?                | No, subsequence requires every character of `t` in order.                       |
| Are both strings lowercase English letters?      | Helps determine whether specialized character-based optimizations are possible. |
| Can `t` already be a subsequence of `s`?         | Yes, in that case the answer is zero.                                           |

The given constraints guarantee lowercase English letters and lengths up to \\(10^5\\).

## **2. Core intuition: Two Pointers + Greedy**

We need to answer one question:

**How many characters from the beginning of&#x20;**`t`**&#x20;can we match inside&#x20;**`s`**&#x20;while maintaining their order?**

Use two pointers:

- `i` → traverses `s`.
- `j` → traverses `t`.

### **Mental model**

Imagine `t` is a checklist.

We must complete the checklist from left to right.

For every character in `s`:

1. Check whether it matches the current required character in `t`.
2. If it matches, mark that character as completed and move `j`.
3. Otherwise, ignore the character in `s`.
4. Continue until `s` is exhausted.

At the end:

- `j` tells us how many characters of `t` were matched.
- `t.length() - j` tells us how many characters remain.

### **Visual walkthrough**

```
s = "coaching"
t = "coding"

Initially:
i = 0
j = 0

s[i] = c, t[j] = c
Match! j++

s[i] = o, t[j] = o
Match! j++

s[i] = a, t[j] = d
No match. Ignore 'a'.

s[i] = c, t[j] = d
No match. Ignore 'c'.

s[i] = h, t[j] = d
No match. Ignore 'h'.

s[i] = i, t[j] = d
No match. Ignore 'i'.

s[i] = n, t[j] = d
No match. Ignore 'n'.

s[i] = g, t[j] = d
No match. Ignore 'g'.

End of s.
```

Final pointer positions:

```
s = coaching
t = coding
       ↑
       j = 2
```

We matched `"co"`.

Unmatched suffix:

```
t.substring(2) = "ding"
```

Answer:

```
t.length() - j
= 6 - 2
= 4
```

### **Why does greedy work?**

We always match the earliest possible occurrence of the next required character.

Suppose we need to match:

```
t = "abc"
```

And:

```
s = "aaxbyc"
```

Matching the first available `a` is always at least as good as matching a later `a`.

Why?

Because choosing an earlier occurrence leaves more characters in `s` available for matching the remaining characters of `t`.

This is the greedy principle:

**Always match the next required character at its earliest possible position.**

## **3. Edge cases**

| Input                   | Output | Explanation                                            |
| ----------------------- | ------ | ------------------------------------------------------ |
| `s = "abcde", t = "a"`  | 0      | Entire target is matched.                              |
| `s = "z", t = "abcde"`  | 5      | No characters match.                                   |
| `s = "abc", t = "abc"`  | 0      | Exact match.                                           |
| `s = "abc", t = "abcd"` | 1      | Only `d` remains.                                      |
| `s = "aaaa", t = "aaa"` | 0      | Repeated characters match.                             |
| `s = "abc", t = "cba"`  | 2      | Only `c` matches.                                      |
| `s = "ab", t = "ba"`    | 1      | `b` cannot be matched after `a` in the required order. |

# **4. All possible solutions in Java 24**

## **Approach 1: Brute Force — Generate subsequences**

**Idea:** Try to find the longest prefix of `t` that is a subsequence of `s`.

For every prefix length, independently check whether that prefix is a subsequence.

We can use binary search over the prefix length because if a prefix is a subsequence, every shorter prefix is also a subsequence.

```java
class Solution {

    public int appendCharacters(String s, String t) {

        /*
         * BRUTE FORCE WITH BINARY SEARCH
         *
         * Mental model:
         *
         * Find the maximum prefix length k such that:
         *
         * t.substring(0, k) is a subsequence of s.
         *
         * If a prefix of length k is matchable,
         * every prefix shorter than k is also matchable.
         *
         * Therefore, the property is monotonic,
         * and binary search can find the maximum k.
         */

        int low = 0;
        int high = t.length();

        while (low < high) {

            int mid = low + (high - low + 1) / 2;

            if (isSubsequence(s, t, mid)) {

                // This prefix is matchable.
                // Try finding a longer prefix.
                low = mid;

            } else {

                // This prefix is not matchable.
                // Search for a shorter prefix.
                high = mid - 1;
            }
        }

        /*
         * low = maximum number of characters matched.
         *
         * Remaining characters must be appended.
         */
        return t.length() - low;
    }

    private boolean isSubsequence(
            String s,
            String t,
            int prefixLength
    ) {

        int i = 0;
        int j = 0;

        while (i < s.length() && j < prefixLength) {

            if (s.charAt(i) == t.charAt(j)) {
                j++;
            }

            i++;
        }

        return j == prefixLength;
    }
}
```

**Complexity analysis:**

Let:

- `n` = length of `s`.
- `m` = length of `t`.
- Time: \\(O(n \log m)\\).
  - Binary search performs \\(O(\log m)\\) iterations.
  - Each subsequence check takes \\(O(n)\\) time.
- Auxiliary space: \\(O(1)\\).
  - Only a constant number of pointers and variables are used.

This is better than checking every possible prefix, but it is still unnecessary work.

We can solve the problem in one pass.

## **Approach 2: Optimal — Two Pointers (Recommended)**

This is the cleanest and optimal solution.

```java
class Solution {

    public int appendCharacters(String s, String t) {

        /*
         * OPTIMAL APPROACH: TWO POINTERS + GREEDY
         *
         * Goal:
         *
         * Find how many characters from the beginning of t
         * can be matched as a subsequence inside s.
         *
         * i -> Current character in s.
         * j -> Next character we need to match in t.
         *
         * GREEDY OBSERVATION:
         *
         * Always match the earliest available occurrence
         * of the next required character.
         *
         * Why?
         *
         * Matching an earlier occurrence leaves more room
         * for matching the remaining characters of t.
         *
         * We never need to backtrack.
         */

        int i = 0;
        int j = 0;

        /*
         * Traverse s and t simultaneously.
         *
         * We stop when:
         *
         * 1. s is exhausted, OR
         * 2. Every character of t has been matched.
         */
        while (i < s.length() && j < t.length()) {

            /*
             * Check whether the current character in s
             * matches the next required character in t.
             */
            if (s.charAt(i) == t.charAt(j)) {

                /*
                 * Match found!
                 *
                 * We have successfully matched one more
                 * character from the target string.
                 *
                 * Move to the next required character.
                 */
                j++;
            }

            /*
             * Always move forward in s.
             *
             * Whether a character matches or not,
             * we never need to revisit it.
             */
            i++;
        }

        /*
         * IMPORTANT:
         *
         * j represents the number of characters successfully
         * matched from the beginning of t.
         *
         * Therefore:
         *
         * t.length() - j
         *
         * represents the unmatched suffix of t.
         *
         * Since we can append characters only at the end of s,
         * we must append exactly this remaining suffix.
         *
         * No smaller number can work because these characters
         * are still required to complete t.
         */

        return t.length() - j;
    }
}
```

### **Dry run**

Input:

```
s = "coaching"
t = "coding"
```

| Step | `s[i]` | `t[j]` | Match? | `i` | `j` |
| ---- | ------ | ------ | ------ | --- | --- |
| 1    | c      | c      | Yes    | 1   | 1   |
| 2    | o      | o      | Yes    | 2   | 2   |
| 3    | a      | d      | No     | 3   | 2   |
| 4    | c      | d      | No     | 4   | 2   |
| 5    | h      | d      | No     | 5   | 2   |
| 6    | i      | d      | No     | 6   | 2   |
| 7    | n      | d      | No     | 7   | 2   |
| 8    | g      | d      | No     | 8   | 2   |

At the end:

```
j = 2
t.length() = 6

Answer = 6 - 2 = 4
```

### **Complexity analysis**

Let:

- `n` = length of `s`.
- `m` = length of `t`.

**Time Complexity:&#x20;**\\(O(n + m)\\)

- Pointer `i` moves at most `n` times.
- Pointer `j` moves at most `m` times.
- Both pointers only move forward.
- No nested loops or repeated scans are involved.

More precisely, the algorithm performs at most `n` iterations, so its running time is \\(O(n)\\), which is also bounded by \\(O(n+m)\\).

**Auxiliary Space Complexity:&#x20;**\\(O(1)\\)

- We use only two integer pointers.
- No additional arrays, hash maps, or collections.
- No substring creation.

This is optimal because, in the worst case, we must inspect every character of `s`.

## **5. Another way to remember the solution**

Think of `j` as a progress counter.

```
t = "coding"

j = 0 → Need 'c'
j = 1 → Need 'o'
j = 2 → Need 'd'
j = 3 → Need 'i'
j = 4 → Need 'n'
j = 5 → Need 'g'
j = 6 → Everything matched!
```

Every time we find the required character in `s`, increment `j`.

At the end:

```
return t.length() - j;
```

**Golden rule:**

Whenever a problem asks you to make one string a subsequence of another, immediately consider two pointers.

# **6. Interviewer follow-up questions and answers**

### **Q1. Why can't we use a sliding window?**

A sliding window is generally useful when we need to identify a contiguous subarray or substring.

Here, subsequences do not need to be contiguous.

For example:

```
s = "aXbYc"
t = "abc"
```

The answer is zero, even though `"abc"` is not a contiguous substring.

Two pointers are more appropriate.

### **Q2. Why do we stop when&#x20;**`j == t.length()`**?**

Because every character in `t` has already been matched.

Appending additional characters would be unnecessary.

Therefore, we can stop immediately.

### **Q3. What if characters occur multiple times?**

The algorithm handles duplicates naturally.

Example:

```
s = "aaaa"
t = "aaa"
```

Each occurrence of `a` matches the next required occurrence.

Answer = 0.

### **Q4. Can we solve this using a HashMap?**

Yes, but it is unnecessary.

A HashMap could store character positions, but we still need to preserve the order of matching.

The two-pointer approach achieves the same objective without additional memory.

### **Q5. Can we solve this using binary search?**

Yes.

We can binary search for the maximum prefix of `t` that is a subsequence of `s`.

However, each binary-search iteration requires another subsequence check.

Complexity:

- Binary search: \\(O(n \log m)\\).
- Two pointers: \\(O(n+m)\\).

Two pointers are better.

### **Q6. What is the key greedy property?**

We always choose the earliest possible occurrence of the next required character.

This leaves the largest possible remaining portion of `s` available for matching subsequent characters.

Choosing a later occurrence cannot improve our ability to match the remaining target characters.

### **Q7. What if we are allowed to insert characters anywhere in&#x20;**`s`**&#x20;instead of only appending?**

That is a different problem.

If arbitrary insertion is allowed, we can insert missing characters between existing characters to preserve the order of `t`.

The answer would no longer necessarily be the unmatched suffix length.

### **Q8. What if we need to return the actual characters to append instead of their count?**

We can return the unmatched suffix:

```java
class Solution {

    public String charactersToAppend(String s, String t) {

        int i = 0;
        int j = 0;

        while (i < s.length() && j < t.length()) {

            if (s.charAt(i) == t.charAt(j)) {
                j++;
            }

            i++;
        }

        // Everything from index j onward must be appended.
        return t.substring(j);
    }
}
```

For:

```
s = "coaching"
t = "coding"
```

Output:

```
"ding"
```

## **7. Final interview summary**

| Approach                          | Time Complexity   | Space Complexity |
| --------------------------------- | ----------------- | ---------------- |
| Binary search + subsequence check | \\(O(n \log m)\\) | \\(O(1)\\)       |
| Two pointers + greedy             | \\(O(n)\\)        | \\(O(1)\\)       |

**What to remember:**

1. We cannot modify the existing order of `s`.
2. We need to match a prefix of `t` inside `s`.
3. Use two pointers to match characters greedily.
4. `j` represents the number of successfully matched characters.
5. Return `t.length() - j`.

**The entire problem boils down to one line:**

```java
return t.length() - j;
```

The real intelligence is understanding why `j` represents the longest prefix of `t` that can be matched as a subsequence of `s`.
