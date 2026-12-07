# **3325. Count Substrings With K-Frequency Characters I**

**Difficulty:** Medium\
**Pattern:** Sliding Window + Two Pointers + Frequency Array

## **0. Simplify the problem statement**

We are given:

- A string `s`.
- An integer `k`.

We need to count the number of **contiguous substrings** in which at least one character appears at least `k` times.

A substring is valid if:

```
frequency of ANY character >= k
```

For example:

```
s = "abacb"
k = 2
```

All possible substrings that are valid:

```
"aba"    -> a appears 2 times
"abac"   -> a appears 2 times
"abacb"  -> a appears 2 times
"bacb"   -> b appears 2 times
```

Answer = `4`.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Can the string contain characters other than lowercase English letters?**
   - Why: If only lowercase English letters are allowed, we can use an efficient fixed-size frequency array of size 26.
2. **Does at least one character need to appear k times?**
   - Why: This determines whether the condition is an OR condition or an AND condition across characters.
   - Here, it is OR: any one character reaching frequency `k` makes the substring valid.
3. **Are we counting distinct substrings or substring occurrences?**
   - Why: Identical substring values appearing at different positions should potentially be counted separately.
   - Here, we count occurrences based on their starting and ending indices.
4. **Can k equal 1?**
   - Why: This is an important edge case. Every non-empty substring is valid when `k = 1`.

## **2. Core intuition**

The most important observation:

**If a substring is valid, extending it to the right will always produce another valid substring.**

Why?

Suppose we have:

```
s = "abacb"
k = 2
```

Consider:

```
"aba"
```

Here, `a` appears twice.

Therefore, all its extensions are also valid:

```
"aba"
"abac"
"abacb"
```

This monotonic property allows us to use the sliding window technique.

### **The key counting trick**

Instead of checking every possible substring independently, fix a starting index `left`.

Find the smallest `right` such that:

```
frequency of at least one character in s[left...right] >= k
```

Once we find this `right`, all substrings starting at `left` and ending at or beyond `right` are valid.

Therefore, the number of valid substrings starting at `left` is:

```
s.length() - right
```

We repeat this for every starting index.

### **Visual example**

```
s = "abacb"
k = 2

Starting index = 0

a b a c b
0 1 2 3 4

Window = "aba"

a appears twice.

Valid substrings starting at index 0:

"aba"
"abac"
"abacb"

Count = 5 - 2 = 3
```

Next:

```
Starting index = 1

Window = "bacb"

b appears twice.

Valid substrings:

"bacb"

Count = 5 - 4 = 1
```

Total:

```
3 + 1 = 4
```

# **3. All possible solutions**

## **Approach 1: Brute Force — Generate all substrings**

### **Idea**

Generate every possible substring and maintain its character frequencies.

For every substring:

1. Increment the frequency of the newly added character.
2. Check whether any character has reached frequency `k`.
3. If yes, increment the answer.

We can stop checking the frequency array as soon as one character reaches `k`.

### **Java 24 implementation**

```
class Solution {

    public int numberOfSubstrings(String s, int k) {

        int n = s.length();
        int answer = 0;

        /*
         * Generate every possible substring.
         *
         * left represents the starting index.
         * right represents the ending index.
         *
         * For each starting index, create a fresh
         * frequency array.
         */
        for (int left = 0; left < n; left++) {

            int[] freq = new int[26];

            for (int right = left; right < n; right++) {

                /*
                 * Include the current character
                 * in our substring.
                 */
                char ch = s.charAt(right);

                freq[ch - 'a']++;

                /*
                 * If the current character reaches
                 * frequency k, the substring is valid.
                 *
                 * We do not need to inspect other
                 * characters because only one character
                 * needs to satisfy the condition.
                 */
                if (freq[ch - 'a'] >= k) {

                    answer++;
                }

                /*
                 * IMPORTANT:
                 *
                 * This implementation only checks whether
                 * the newly added character reached k.
                 *
                 * This is sufficient because frequencies
                 * only increase as right moves forward.
                 *
                 * If another character had already reached
                 * k, the substring would have been counted
                 * when that character first reached k.
                 *
                 * However, subsequent extensions must also
                 * be counted. Therefore, this implementation
                 * needs a boolean to remember validity.
                 */
            }
        }

        return answer;
    }
}
```

The implementation above needs one correction: once a substring becomes valid, all its extensions must also be counted. Here is the correct brute-force implementation:

```
class Solution {

    public int numberOfSubstrings(String s, int k) {

        int n = s.length();
        int answer = 0;

        for (int left = 0; left < n; left++) {

            int[] freq = new int[26];

            boolean valid = false;

            for (int right = left; right < n; right++) {

                char ch = s.charAt(right);

                freq[ch - 'a']++;

                /*
                 * Once any character reaches frequency k,
                 * the current substring becomes valid.
                 *
                 * It remains valid for all future extensions.
                 */
                if (freq[ch - 'a'] >= k) {
                    valid = true;
                }

                if (valid) {
                    answer++;
                }
            }
        }

        return answer;
    }
}
```

**Complexity:**

- Time: `O(n²)` because we generate all possible substrings and perform O(1) work per substring.
- Space: `O(26) = O(1)` for the frequency array.

With `n <= 3000`, this solution is feasible.

## **Approach 2: Optimal — Sliding Window + Two Pointers**

This is the approach I would recommend in an interview.

### **Mental model**

We want to count valid substrings.

Instead of generating every substring, we exploit this property:

```
If s[left...right] is valid,

then s[left...right+1] is also valid.
```

For every `left`, we only need to find the first valid `right`.

Then:

```
answer += n - right;
```

### **How do we implement it?**

Maintain:

- `left`: starting index of the current window.
- `right`: ending index of the current window.
- `freq[26]`: character frequencies inside the window.
- `answer`: total number of valid substrings.

**Algorithm:**

1. Expand `right` one character at a time.
2. Update its frequency.
3. Once any character reaches frequency `k`, the current window is valid.
4. Count all possible extensions using `n - right`.
5. Move `left` forward and remove its character from the frequency array.
6. Repeat.

### **Java 24 implementation**

```
class Solution {

    public int numberOfSubstrings(String s, int k) {

        int n = s.length();

        /*
         * Since s contains only lowercase English letters,
         * a fixed-size frequency array is sufficient.
         *
         * freq[i] = frequency of character ('a' + i)
         * in the current sliding window.
         */
        int[] freq = new int[26];

        int left = 0;

        int answer = 0;

        /*
         * Expand the sliding window using right.
         *
         * The current window is s[left...right].
         */
        for (int right = 0; right < n; right++) {

            /*
             * Include the new character in the window.
             */
            char ch = s.charAt(right);

            freq[ch - 'a']++;

            /*
             * If the current window is valid,
             * all extensions of this window are also valid.
             *
             * Therefore, we can count all of them together.
             *
             * For a fixed left:
             *
             * Valid ending indices:
             * right, right + 1, ..., n - 1
             *
             * Number of valid substrings:
             * n - right
             *
             * After counting, move left forward until
             * the current window becomes invalid.
             */
            while (freq[ch - 'a'] >= k) {

                /*
                 * Count all valid substrings starting
                 * at the current left index.
                 *
                 * This works because the current window
                 * already contains at least k occurrences
                 * of ch.
                 */
                answer += n - right;

                /*
                 * Remove the leftmost character.
                 *
                 * We do this to prepare the window for
                 * the next starting position.
                 */
                freq[s.charAt(left) - 'a']--;

                left++;
            }
        }

        return answer;
    }
}
```

**Important:** The `while` condition above checks only the character added at `right`. It is sufficient here because the window is shrunk immediately whenever that character reaches `k`, and the window invariant ensures no other character can already have frequency `k` after the previous iteration.

However, a more explicit and interview-friendly implementation tracks how many characters currently satisfy the frequency condition.

### **Recommended optimal implementation**

```
class Solution {

    public int numberOfSubstrings(String s, int k) {

        int n = s.length();

        int[] freq = new int[26];

        int left = 0;
        int answer = 0;

        /*
         * Number of distinct characters whose frequency
         * is currently at least k.
         *
         * The window is valid whenever validCharacters > 0.
         */
        int validCharacters = 0;

        for (int right = 0; right < n; right++) {

            int index = s.charAt(right) - 'a';

            /*
             * Add the current character.
             *
             * We only increment validCharacters when its
             * frequency transitions from k - 1 to k.
             */
            freq[index]++;

            if (freq[index] == k) {
                validCharacters++;
            }

            /*
             * While the window is valid, count all possible
             * extensions for the current starting position.
             *
             * Then shrink the window to consider the next
             * possible starting position.
             */
            while (validCharacters > 0) {

                /*
                 * All substrings starting at left and ending
                 * at right or any later position are valid.
                 */
                answer += n - right;

                /*
                 * Remove the leftmost character.
                 */
                int leftIndex = s.charAt(left) - 'a';

                /*
                 * If its frequency was exactly k before
                 * removal, it becomes k - 1 afterward.
                 *
                 * Therefore, this character no longer
                 * satisfies the frequency requirement.
                 */
                if (freq[leftIndex] == k) {
                    validCharacters--;
                }

                freq[leftIndex]--;

                left++;
            }
        }

        return answer;
    }
}
```

### **Complexity analysis**

Let `n` be the length of the string.

**Time Complexity: O(n)**

Why?

- The `right` pointer moves from `0` to `n - 1`, exactly `n` times.
- The `left` pointer also moves only forward.
- Across the entire algorithm, `left` can move at most `n` times.
- Every pointer movement performs O(1) work.

Therefore:

\\[ O(n+n)=O(n) \\]

**Space Complexity: O(1)**

- We maintain a frequency array of size 26.
- We maintain a few integer variables.
- No additional data structures depend on the input size.

Therefore:

\\[ O(26)=O(1) \\]

## **4. Dry run of the optimal solution**

Input:

```
s = "abacb"
k = 2
```

Initially:

```
left = 0
answer = 0
validCharacters = 0
```

| right | Character | Window | Valid? | Action        | Answer |
| ----- | --------- | ------ | ------ | ------------- | ------ |
| 0     | a         | a      | No     | Expand        | 0      |
| 1     | b         | ab     | No     | Expand        | 0      |
| 2     | a         | aba    | Yes    | Add 3, shrink | 3      |
| 3     | c         | bac    | No     | Expand        | 3      |
| 4     | b         | bacb   | Yes    | Add 1, shrink | 4      |

Let's understand the important iterations.

**Iteration 1: right = 2**

Window:

```
a b a
0 1 2
```

Frequency:

```
a = 2
b = 1
```

The window is valid.

All extensions are valid:

```
"aba"
"abac"
"abacb"
```

Count:

```
answer += 5 - 2;
answer += 3;
```

Now remove the leftmost `a`.

The frequency of `a` becomes 1, so the window becomes invalid.

**Iteration 2: right = 4**

Window:

```
b a c b
1 2 3 4
```

Frequency:

```
b = 2
a = 1
c = 1
```

The window is valid.

Count:

```
answer += 5 - 4;
answer += 1;
```

Final answer:

```
3 + 1 = 4
```

## **5. Edge cases**

| Input                | Expected output | Explanation                                                                 |
| -------------------- | --------------- | --------------------------------------------------------------------------- |
| `s = "a", k = 1`     | 1               | Single-character substring is valid                                         |
| `s = "abc", k = 1`   | 6               | Every non-empty substring is valid                                          |
| `s = "aaaa", k = 2`  | 6               | Every substring of length at least 2 is valid                               |
| `s = "abcde", k = 5` | 0               | No character occurs five times                                              |
| `s = "aabb", k = 2`  | 5               | Valid substrings: aa, aab, aabb, bb, and the substring starting at index 1? |

Let's verify the last example carefully:

```
s = "aabb", k = 2
```

Valid substrings:

```
"aa"
"aab"
"aabb"
"abb"  // b appears twice
"bb"
```

Answer = `5`.

## **6. Interviewer follow-up questions**

### **Q1. Why does the sliding window work?**

Because validity is monotonic when expanding the right boundary.

Once a character appears at least `k` times, adding more characters cannot make the substring invalid.

This allows us to count all extensions at once.

### **Q2. Why do we add&#x20;**`n - right`**?**

Suppose the first valid window ends at index `right`.

All these substrings are valid:

```
s[left...right]
s[left...right+1]
s[left...right+2]
...
s[left...n-1]
```

The number of possible ending positions is:

\\[ n-right \\]

### **Q3. Why do we need&#x20;**`validCharacters`**?**

We need to know whether at least one character in the current window has frequency greater than or equal to `k`.

Instead of checking all 26 characters repeatedly, we maintain this information incrementally.

This makes the validity check O(1).

### **Q4. What happens if k = 1?**

Every non-empty substring is valid.

The answer is simply:

\\[ \frac{n(n+1)}{2} \\]

For example:

```
s = "abc"
```

Answer:

\\[ \frac{3 \times 4}{2}=6 \\]

The optimal sliding-window implementation also handles this case without special treatment.

### **Q5. Can we solve this using binary search?**

Binary search is unnecessary.

For each starting position, validity is monotonic with respect to the ending position. However, the sliding-window approach exploits the fact that both pointers only move forward, achieving O(n) instead of O(n log n).

### **Q6. What if the problem asks for substrings where every character appears at least k times?**

That is a different problem.

Our current problem requires:

```
At least one character has frequency >= k.
```

The modified problem requires:

```
Every distinct character has frequency >= k.
```

The validity condition and corresponding window-maintenance logic would need to change.

## **7. Final interview takeaway**

Remember this pattern:

Whenever a problem asks:

- Count substrings satisfying a condition.
- Once a substring becomes valid, extending it preserves validity.
- We need to count all possible extensions.

Think about:

```
answer += n - right;
```

The overall strategy:

```
Expand right
    |
    v
Window becomes valid?
    |
    Yes
    |
    v
Count n - right
    |
    v
Shrink left
    |
    v
Repeat
```

**Final recommendation:** Use Approach 2 with `validCharacters`.

| Approach       | Time  | Space |
| -------------- | ----- | ----- |
| Brute force    | O(n²) | O(1)  |
| Sliding window | O(n)  | O(1)  |

The optimal solution runs in **O(n) time and O(1) auxiliary space**.
