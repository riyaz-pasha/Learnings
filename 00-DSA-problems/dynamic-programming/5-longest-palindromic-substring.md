# **5. Longest Palindromic Substring**

**LeetCode 5 | Medium | Dynamic Programming | Two Pointers**

## **0. Simplify the problem statement**

We are given a string `s`. We need to find the **longest contiguous substring that reads the same forward and backward.**

A palindrome reads identically in both directions.

Examples:

- `"aba"` → Palindrome.
- `"abba"` → Palindrome.
- `"abc"` → Not a palindrome.
- `"a"` → Palindrome.

**Important distinction: Substring vs. Subsequence**

- Substring: Characters must be contiguous.
- Subsequence: Characters can be non-contiguous.

For example, in `"babad"`:

- `"bab"` is a valid substring.
- `"aba"` is also a valid substring.
- `"bad"` is not a palindrome.

We can return either `"bab"` or `"aba"`.

## **1. Clarifying questions to ask the interviewer**

| Question                                            | Why clarify?                                                                                |
| --------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| Can the input be empty?                             | Determines whether we need to handle an empty string. Constraints say length is at least 1. |
| Can there be multiple longest palindromes?          | We need to know whether returning any one of them is acceptable.                            |
| Is the substring case-sensitive?                    | Determines whether `'A'` and `'a'` are considered equal.                                    |
| What is the maximum input length?                   | Helps choose between brute force, DP, and linear-time approaches.                           |
| Do we need the actual substring or just its length? | Returning the substring requires tracking its starting index and length.                    |

Given the constraints:

- `1 <= s.length <= 1000`
- Characters are English letters and digits.
- We can return any longest palindrome.

An \\(O(N^2)\\) solution is efficient enough.

# **2. Core intuition and mental models**

There are three important approaches:

1. Brute Force – Generate every substring and check whether it is a palindrome.
2. Dynamic Programming – Reuse previously calculated palindrome information.
3. Expand Around Center – Start from the center and expand outward.

There is also Manacher's Algorithm, which solves the problem in \\(O(N)\\).

Let's understand each approach.

## **Approach 1: Brute Force**

### **Mental model**

A string of length `N` contains:

\\[ \frac{N(N+1)}{2} \\]

possible substrings.

We can:

1. Generate every possible substring.
2. Check whether each substring is a palindrome.
3. Track the longest palindrome found.

For example:

`s = "babad"`

Possible substrings include:

```
b
ba
bab
baba
babad

a
ab
aba
abad

b
ba
bad

a
ad

d
```

Among these, `"bab"` and `"aba"` are palindromes of maximum length.

### **Java 24 implementation**

```java
class Solution {

    public String longestPalindrome(String s) {

        int n = s.length();

        // Initially, a single character is always a palindrome.
        int maxLength = 1;
        int start = 0;

        // Generate every possible starting index.
        for (int i = 0; i < n; i++) {

            // Generate every possible ending index.
            for (int j = i; j < n; j++) {

                // Length of the current substring.
                int length = j - i + 1;

                // We only need to check substrings that
                // can improve our current best answer.
                if (length <= maxLength) {
                    continue;
                }

                // Check whether s[i...j] is a palindrome.
                if (isPalindrome(s, i, j)) {

                    // Update the longest palindrome.
                    maxLength = length;
                    start = i;
                }
            }
        }

        // Extract the longest palindromic substring.
        return s.substring(start, start + maxLength);
    }

    private boolean isPalindrome(String s, int left, int right) {

        // Compare characters from both ends.
        while (left < right) {

            // If characters don't match, it is not a palindrome.
            if (s.charAt(left) != s.charAt(right)) {
                return false;
            }

            left++;
            right--;
        }

        return true;
    }
}
```

### **Complexity analysis**

Let `N` be the length of the string.

- Number of possible substrings: \\(O(N^2)\\).
- Checking whether one substring is a palindrome: \\(O(N)\\).

Therefore:

**Time Complexity:**

\\[ O(N^2) \times O(N) = O(N^3) \\]

**Space Complexity:**

\\[ O(1) \\]

We use only a few variables. Java's `substring()` creates the final result, which requires \\(O(N)\\) space in the worst case.

**Verdict:** Simple but inefficient.

# **Approach 2: Dynamic Programming**

This is an important approach because it teaches us how to reuse previously computed results.

## **Core intuition**

Instead of repeatedly checking whether an entire substring is a palindrome, let's remember which substrings are already known to be palindromes.

Define:

\\[ dp[i][j] \\]

as:

**Whether the substring from index&#x20;**`i`**&#x20;to index&#x20;**`j`**&#x20;is a palindrome.**

There are three situations.

### **Case 1: Single character**

Every single character is a palindrome.

```
a
```

Therefore:

\\[ dp[i][i] = true \\]

### **Case 2: Two characters**

Two characters form a palindrome if both are equal.

```
aa → true
ab → false
```

Therefore:

\\[ dp[i][j] = (s[i] == s[j]) \\]

when `j - i == 1`.

### **Case 3: More than two characters**

Consider:

```
c a b a c
```

The substring `"cabac"` is a palindrome if:

1. The first and last characters match.
2. The substring between them is also a palindrome.

For example:

```
c a b a c
↑       ↑

Remaining substring:
  a b a
  ↑   ↑
```

This gives us the recurrence:

\\[ dp[i][j] = (s[i] == s[j]) \land dp[i+1][j-1] \\]

This recurrence is applicable when:

\\[ j-i > 1 \\]

Combining all cases:

\\[ dp[i][j] = \begin{cases} true & \text{if } i=j\\\ s[i]=s[j] & \text{if } j-i=1\\\ s[i]=s[j] \land dp[i+1][j-1] & \text{otherwise} \end{cases} \\]

## **Why should we fill the DP table by increasing substring length?**

This is the most important part.

To calculate:

\\[ dp[i][j] \\]

we need:

\\[ dp[i+1][j-1] \\]

The inner substring is shorter than the current substring.

Therefore, we must calculate smaller substrings first.

Our order:

```
Length 1 → Length 2 → Length 3 → Length 4 → ...
```

### **Visual example**

For:

```
s = "babad"
```

We first mark all single characters as palindromes.

Then check substrings of length 2:

```
ba → false
ab → false
ba → false
ad → false
```

Then length 3:

```
bab → true
aba → true
bad → false
```

We discover that the maximum palindrome length is 3.

## **Java 24 implementation**

```java
class Solution {

    public String longestPalindrome(String s) {

        int n = s.length();

        /*
         * dp[i][j] represents whether substring s[i...j]
         * is a palindrome.
         *
         * We use a boolean matrix because each state
         * represents a true/false palindrome decision.
         */
        boolean[][] dp = new boolean[n][n];

        int start = 0;
        int maxLength = 1;

        /*
         * Process substrings in increasing order of length.
         *
         * WHY?
         *
         * dp[i][j] depends on dp[i + 1][j - 1].
         * Therefore, shorter substrings must be calculated first.
         */
        for (int len = 1; len <= n; len++) {

            // Try every possible starting index.
            for (int i = 0; i + len <= n; i++) {

                // Calculate the ending index.
                int j = i + len - 1;

                /*
                 * CASE 1: Single character.
                 *
                 * Every single character is a palindrome.
                 */
                if (len == 1) {

                    dp[i][j] = true;

                }

                /*
                 * CASE 2: Two characters.
                 *
                 * A two-character substring is a palindrome
                 * if both characters are equal.
                 */
                else if (len == 2) {

                    dp[i][j] = s.charAt(i) == s.charAt(j);

                }

                /*
                 * CASE 3: Length greater than two.
                 *
                 * A substring is a palindrome if:
                 *
                 * 1. Its first and last characters match.
                 * 2. Its inner substring is a palindrome.
                 */
                else {

                    dp[i][j] =
                            s.charAt(i) == s.charAt(j)
                            && dp[i + 1][j - 1];

                }

                /*
                 * If the current substring is a palindrome
                 * and is longer than our previous answer,
                 * update the answer.
                 */
                if (dp[i][j] && len > maxLength) {

                    maxLength = len;
                    start = i;
                }
            }
        }

        // Return the longest palindromic substring.
        return s.substring(start, start + maxLength);
    }
}
```

### **Complexity analysis**

**Time Complexity:**

\\[ O(N^2) \\]

We have:

- `N` possible substring lengths.
- At most `N` starting positions for each length.
- Constant-time work per DP state.

Total:

\\[ O(N \times N) = O(N^2) \\]

**Space Complexity:**

\\[ O(N^2) \\]

The boolean DP matrix stores information for every possible pair of indices.

**Verdict:** Efficient, but requires quadratic extra memory.

# **Approach 3: Expand Around Center (Optimal practical solution)**

This is generally the solution I would recommend presenting in an interview.

## **Core intuition**

Here's the key observation:

**Every palindrome has a center.**

For example:

```
Odd-length palindrome:

    a b a
      ↑
    Center


Even-length palindrome:

    a b b a
      ↑ ↑
     Center
```

There are exactly two types of centers.

### **Type 1: Odd-length palindrome**

A single character is the center.

Example:

```
b a b
  ↑
Center
```

We start with:

```
left = i;
right = i;
```

Then expand outward while both characters match.

### **Type 2: Even-length palindrome**

The center is between two characters.

Example:

```
c b b d
   ↑ ↑
  Center
```

We start with:

```
left = i;
right = i + 1;
```

Then expand outward.

## **How expansion works**

Consider:

```
s = "babad"
```

We choose index `1`, which contains `'a'`.

Initially:

```
b a b a d
  ↑
```

Expand outward:

```
b a b a d
↑   ↑
```

Both characters are `'b'`.

Expand again:

```
b a b a d
```

The next characters are out of bounds, so we stop.

We found `"bab"`.

Now consider the even-length example:

```
s = "cbbd"
```

Choose the center between the two `'b'` characters.

```
c b b d
  ↑ ↑
```

The characters match, so we expand.

We find `"bb"`.

## **Why does this approach work?**

Instead of checking every possible substring, we check every possible center.

For a string of length `N`:

- There are `N` odd-length centers.
- There are `N - 1` even-length centers.

Total:

\\[ N + (N-1) = 2N-1 \\]

Each center can expand at most `N` positions.

Therefore:

\\[ O(N^2) \\]

The crucial improvement over brute force is that we don't repeatedly compare every character pair of every substring.

We also don't need a DP matrix.

## **Java 24 implementation**

```java
class Solution {

    public String longestPalindrome(String s) {

        int n = s.length();

        /*
         * Initially, every single character is a palindrome.
         *
         * Therefore, the minimum possible answer has length 1.
         */
        int start = 0;
        int maxLength = 1;

        /*
         * Every index can represent:
         *
         * 1. An odd-length palindrome center.
         * 2. The left side of an even-length palindrome center.
         *
         * Hence, we examine both types of centers.
         */
        for (int i = 0; i < n; i++) {

            /*
             * CASE 1: Odd-length palindrome.
             *
             * Example: "racecar"
             *
             *              e
             *            /   \
             *           c     c
             *
             * Start with left == right.
             */
            int[] odd = expandAroundCenter(s, i, i);

            /*
             * CASE 2: Even-length palindrome.
             *
             * Example: "abba"
             *
             *             b b
             *
             * The center lies between two characters.
             */
            int[] even = expandAroundCenter(s, i, i + 1);

            /*
             * Determine which expansion produced
             * the longer palindrome.
             */
            int[] best = (odd[1] - odd[0] + 1)
                    >= (even[1] - even[0] + 1)
                    ? odd
                    : even;

            int currentLength = best[1] - best[0] + 1;

            /*
             * Update the global answer if we found
             * a longer palindromic substring.
             */
            if (currentLength > maxLength) {

                maxLength = currentLength;
                start = best[0];
            }
        }

        /*
         * substring(start, end) uses an exclusive end index.
         *
         * Therefore, we use start + maxLength.
         */
        return s.substring(start, start + maxLength);
    }

    private int[] expandAroundCenter(String s, int left, int right) {

        /*
         * Expand as long as:
         *
         * 1. Both pointers remain within string boundaries.
         * 2. Characters at both pointers are equal.
         *
         * Every successful expansion preserves palindrome symmetry.
         */
        while (left >= 0
                && right < s.length()
                && s.charAt(left) == s.charAt(right)) {

            left--;
            right++;
        }

        /*
         * IMPORTANT:
         *
         * The last expansion failed because either:
         * - The characters didn't match, or
         * - A pointer crossed the boundary.
         *
         * Therefore, move back one position on both sides.
         *
         * The actual palindrome is:
         *
         * [left + 1 ... right - 1]
         */
        return new int[]{left + 1, right - 1};
    }
}
```

### **Complexity analysis**

Let `N` be the length of the string.

**Time Complexity:**

\\[ O(N^2) \\]

Explanation:

- We examine `2N - 1` possible centers.
- Each expansion takes at most `O(N)` time.
- Therefore, total complexity is `O(N²)`.

**Space Complexity:**

\\[ O(1) \\]

We use only a constant number of variables and pointers.

The returned substring requires output storage, which can take `O(N)` space.

**Verdict:** Best practical solution for this problem.

# **Approach 4: Manacher's Algorithm**

This is the advanced solution.

It finds the longest palindromic substring in linear time.

\\[ O(N) \\]

### **Core intuition**

Expand Around Center can repeatedly examine overlapping palindrome regions.

Manacher's Algorithm avoids this redundant work by maintaining information about previously discovered palindromes.

It uses:

- A transformed string.
- A palindrome radius array.
- The center of the rightmost palindrome.
- The right boundary of that palindrome.
- Mirror symmetry.

### **Step 1: Transform the string**

We insert separators between characters and at both ends.

For example:

```
Original:  a b b a

Transformed: # a # b # b # a #
```

This allows us to handle odd-length and even-length palindromes uniformly.

### **Step 2: Maintain the rightmost palindrome**

We maintain:

```
center
right
```

Where:

- `center` is the center of the rightmost palindrome discovered.
- `right` is its right boundary.

### **Step 3: Use mirror symmetry**

For the current index `i`, calculate its mirror position:

\\[ mirror = 2 \times center - i \\]

If `i` lies inside the rightmost palindrome, we can initialize its palindrome radius using previously computed information.

\\[ P[i] = \min(right-i,\ P[mirror]) \\]

Then expand further whenever possible.

### **Java 24 implementation**

```java
class Solution {

    public String longestPalindrome(String s) {

        /*
         * Transform the string.
         *
         * Example:
         *
         * Original:    abba
         * Transformed: #a#b#b#a#
         *
         * This makes odd and even palindromes
         * behave uniformly.
         */
        StringBuilder transformed = new StringBuilder("#");

        for (char c : s.toCharArray()) {

            transformed.append(c);
            transformed.append('#');
        }

        String t = transformed.toString();

        int n = t.length();

        /*
         * p[i] represents the palindrome radius
         * around index i in the transformed string.
         */
        int[] p = new int[n];

        /*
         * center = center of the rightmost palindrome.
         *
         * right = right boundary of that palindrome.
         */
        int center = 0;
        int right = 0;

        int maxLength = 0;
        int centerIndex = 0;

        for (int i = 0; i < n; i++) {

            /*
             * Find the mirror position of i
             * around the current center.
             */
            int mirror = 2 * center - i;

            /*
             * If i lies inside the rightmost palindrome,
             * we can reuse information from its mirror.
             */
            if (i < right) {

                p[i] = Math.min(right - i, p[mirror]);
            }

            /*
             * Expand around the current center.
             *
             * The separator transformation means
             * both odd and even palindromes are handled
             * using the same logic.
             */
            while (i + p[i] + 1 < n
                    && i - p[i] - 1 >= 0
                    && t.charAt(i + p[i] + 1)
                    == t.charAt(i - p[i] - 1)) {

                p[i]++;
            }

            /*
             * If this palindrome extends farther right,
             * update our rightmost palindrome.
             */
            if (i + p[i] > right) {

                center = i;
                right = i + p[i];
            }

            /*
             * Track the longest palindrome found.
             */
            if (p[i] > maxLength) {

                maxLength = p[i];
                centerIndex = i;
            }
        }

        /*
         * Convert the center in the transformed string
         * back to the original string.
         *
         * For this transformation:
         * - Original palindrome length = p[centerIndex].
         * - Original starting index = (centerIndex - maxLength) / 2.
         */
        int start = (centerIndex - maxLength) / 2;

        return s.substring(start, start + maxLength);
    }
}
```

### **Complexity analysis**

**Time Complexity:**

\\[ O(N) \\]

Although expansion is performed at every position, Manacher's algorithm ensures that the right boundary only moves forward.

Previously discovered palindrome information is reused through mirror symmetry.

Consequently, the total expansion work is linear.

**Space Complexity:**

\\[ O(N) \\]

We maintain:

- The transformed string.
- The palindrome radius array.

**Verdict:** Theoretically optimal, but more complicated than necessary for `N <= 1000`.

# **3. Compare all approaches**

| Approach             | Time Complexity | Auxiliary Space |
| -------------------- | --------------- | --------------- |
| Brute Force          | \\(O(N^3)\\)    | \\(O(1)\\)      |
| Dynamic Programming  | \\(O(N^2)\\)    | \\(O(N^2)\\)    |
| Expand Around Center | \\(O(N^2)\\)    | \\(O(1)\\)      |
| Manacher's Algorithm | \\(O(N)\\)      | \\(O(N)\\)      |

My recommendation:

- **Interview:** Expand Around Center.
- **Dynamic Programming practice:** Understand the DP recurrence.
- **Advanced algorithm interview:** Manacher's Algorithm.

# **4. Edge cases to watch out for**

| Input       | Expected output      | Reason                      |
| ----------- | -------------------- | --------------------------- |
| `"a"`       | `"a"`                | Single character            |
| `"aa"`      | `"aa"`               | Even-length palindrome      |
| `"ab"`      | `"a"` or `"b"`       | No palindrome longer than 1 |
| `"racecar"` | `"racecar"`          | Entire string is palindrome |
| `"abba"`    | `"abba"`             | Even-length palindrome      |
| `"babad"`   | `"bab"` or `"aba"`   | Multiple longest answers    |
| `"abcdef"`  | Any single character | No repeated characters      |
| `"aaaa"`    | `"aaaa"`             | Entire string is palindrome |

**Important implementation pitfalls:**

1. Don't forget even-length palindrome centers.
2. Don't use `left <= right` as your only expansion condition; the bounds must also be checked.
3. In the expansion approach, after the loop, the valid palindrome is `[left + 1, right - 1]`.
4. Java's `substring(start, end)` excludes `end`.
5. Initialize the maximum palindrome length to `1`, since the constraints guarantee a non-empty string.

# **5. Interviewer follow-up questions**

### **Q1. Why do we need both odd and even centers?**

Because palindromes can have two different structures.

```
Odd:  aba
       ↑

Even: abba
      ↑↑
```

If we only consider single-character centers, we will miss even-length palindromes such as `"abba"`.

### **Q2. Why is Expand Around Center better than DP?**

Both take \\(O(N^2)\\) time.

However:

- DP requires \\(O(N^2)\\) auxiliary space.
- Expand Around Center requires \\(O(1)\\) auxiliary space.

Therefore, Expand Around Center is generally preferable.

### **Q3. Can we solve this in O(N)?**

Yes. Manacher's Algorithm achieves linear time using palindrome radii and mirror symmetry.

### **Q4. Why can't we use binary search on palindrome length?**

Palindrome existence is not monotonic with respect to substring length.

For example:

```
s = "abac"

Length 1: Palindrome exists.
Length 2: Palindrome exists.
Length 3: Palindrome exists.
Length 4: No palindrome.
```

More importantly, a palindrome of length `L` does not guarantee that a palindrome of length `L - 1` exists as a substring at the same location or elsewhere under a simple monotonic predicate.

Therefore, ordinary binary search on length is not directly applicable.

### **Q5. What if the interviewer asks for the number of palindromic substrings instead?**

Use the same Expand Around Center technique.

Instead of tracking the longest palindrome, increment a counter every time a valid expansion occurs.

This is the idea behind LeetCode 647 – Palindromic Substrings.

### **Q6. What if the interviewer asks for the longest palindromic subsequence?**

That is a different problem.

- Longest Palindromic Substring: Characters must be contiguous.
- Longest Palindromic Subsequence: Characters do not need to be contiguous.

For the subsequence problem, use interval DP.

See LeetCode 516 – Longest Palindromic Subsequence.

# **6. Final interview recommendation**

If I were interviewing you, I would expect you to arrive at **Expand Around Center**.

The explanation I'd want to hear is:

> Every palindrome has a center. The center can either be a single character or the gap between two characters. We iterate over every possible center and expand outward while the characters match. We maintain the longest palindrome's starting index and length.
>
> There are `2N - 1` possible centers, and each expansion takes at most O(N) time. Therefore, the total time complexity is O(N²), with O(1) auxiliary space.

**The one thing to remember:**

```
Palindrome = Expand from the center.

Odd center:  (i, i)
Even center: (i, i + 1)
```

This mental model makes the problem much easier to recognize and solve.
