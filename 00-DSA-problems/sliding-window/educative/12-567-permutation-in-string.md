# **567. Permutation in String**

**LeetCode Medium | Sliding Window | Fixed-Size Window | Frequency Counting**

## **0. Simplify the problem statement**

We are given two strings:

- `s1`: The string whose permutations we are looking for.
- `s2`: The string in which we need to find a permutation of `s1`.

We need to return `true` if **any substring of&#x20;**`s2`**&#x20;is an anagram (permutation) of&#x20;**`s1`.

Otherwise, return `false`.

### **Important observations**

1. A permutation contains exactly the same characters as the original string.
2. The order of characters does not matter.
3. The length of every permutation must equal `s1.length()`.
4. We are looking for a contiguous substring, not a subsequence.

### **Example**

```
s1 = "ab"
s2 = "eidbaooo"
```

All possible permutations of `"ab"` are:

```
"ab"
"ba"
```

Now examine substrings of length 2 in `s2`:

```
ei
id
db
ba  <-- Found!
ao
oo
```

Since `"ba"` is a permutation of `"ab"`, return `true`.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

| Question                                                       | Why ask?                                                                         |
| -------------------------------------------------------------- | -------------------------------------------------------------------------------- |
| Are characters restricted to lowercase English letters?        | Determines whether we can use a fixed-size array of 26 instead of a HashMap.     |
| Must the matching substring be contiguous?                     | Distinguishes substring from subsequence.                                        |
| Can `s1` be longer than `s2`?                                  | If yes, we can immediately return false.                                         |
| Are empty strings possible?                                    | Clarifies edge-case behavior. The given constraints guarantee non-empty strings. |
| Do we need to return the matching substring or just a boolean? | Helps avoid unnecessary substring construction.                                  |

For this problem, the constraints establish that both strings contain only lowercase English letters and have lengths between 1 and 10,000.

## **2. Core intuition: Fixed-size sliding window**

This is a classic **Fixed-Size Sliding Window + Frequency Counting** problem.

The most important observation:

If `s1` has length `k`, every permutation of `s1` must also have length `k`.

Therefore, instead of generating all permutations, we can examine every window of size `k` in `s2`.

### **Mental model**

Imagine a window of size `s1.length()` moving across `s2`.

For every window, check whether its character frequencies match those of `s1`.

We don't care about character order.

For example:

```
s1 = "ab"
```

Its frequency array is:

```
a = 1
b = 1
```

The window `"ba"` has:

```
a = 1
b = 1
```

Therefore, they represent the same permutation.

### **Visualizing the sliding window**

```
s1 = "ab"
s2 = "eidbaooo"

Window size = 2

Initially:

e i d b a o o o
-----
 e i

Slide right:

e i d b a o o o
  -----
   i d

Slide right:

e i d b a o o o
    -----
     d b

Slide right:

e i d b a o o o
      -----
       b a

Found permutation!
```

### **Algorithm**

1. Let `k = s1.length()`.
2. If `k > s2.length()`, return `false`.
3. Build a frequency array for `s1`.
4. Build a frequency array for the first `k` characters of `s2`.
5. Compare both frequency arrays.
6. Slide the window one position at a time:
   - Remove the outgoing character.
   - Add the incoming character.
   - Compare frequencies again.
7. If frequencies match, return `true`.
8. If no window matches, return `false`.

## **3. Solutions: Brute force to optimal**

### **Approach 1: Generate all permutations (Brute Force)**

**Idea:** Generate every possible permutation of `s1` and check whether it exists in `s2`.

For example:

```
s1 = "abc"

Permutations:
abc
acb
bac
bca
cab
cba
```

Check whether any of these strings occurs in `s2`.

```java
import java.util.*;

class Solution {

    public boolean checkInclusion(String s1, String s2) {

        // Every permutation has the same length as s1.
        // If s1 is longer than s2, a match is impossible.
        if (s1.length() > s2.length()) {
            return false;
        }

        Set<String> permutations = new HashSet<>();

        // Generate all permutations of s1.
        generatePermutations(
            s1.toCharArray(),
            0,
            permutations
        );

        // Check whether any permutation occurs in s2.
        for (String permutation : permutations) {

            if (s2.contains(permutation)) {
                return true;
            }
        }

        return false;
    }

    private void generatePermutations(
        char[] chars,
        int index,
        Set<String> result
    ) {

        // All positions have been assigned.
        if (index == chars.length) {
            result.add(new String(chars));
            return;
        }

        for (int i = index; i < chars.length; i++) {

            // Choose the character at position i.
            swap(chars, index, i);

            // Recursively generate permutations
            // for the remaining positions.
            generatePermutations(chars, index + 1, result);

            // Backtrack to restore the original arrangement.
            swap(chars, index, i);
        }
    }

    private void swap(char[] chars, int i, int j) {

        char temp = chars[i];
        chars[i] = chars[j];
        chars[j] = temp;
    }
}
```

**Complexity analysis:**

- Time: \\(O(k! \cdot k + k! \cdot n \cdot k)\\) in the worst case, where `k = s1.length()` and `n = s2.length()`. This accounts for generating permutations and searching for them.
- Space: \\(O(k! \cdot k)\\) for storing all permutations.

**Why not use it?**

Generating permutations is extremely expensive. We don't actually need to know the permutations; we only need to know whether the character frequencies match.

### **Approach 2: Sorting + Fixed-Size Sliding Window**

**Idea:** Two strings are permutations of each other if their sorted character arrays are equal.

For example:

```
s1 = "abc"
window = "bca"

Sorted s1    = "abc"
Sorted window = "abc"

Therefore, they are permutations.
```

We can sort `s1` once and sort every window of `s2`.

```java
import java.util.Arrays;

class Solution {

    public boolean checkInclusion(String s1, String s2) {

        int k = s1.length();
        int n = s2.length();

        if (k > n) {
            return false;
        }

        // Sort s1 once.
        char[] target = s1.toCharArray();
        Arrays.sort(target);

        // Examine every window of size k.
        for (int left = 0; left <= n - k; left++) {

            // Extract and sort the current window.
            char[] window = s2.substring(left, left + k)
                               .toCharArray();

            Arrays.sort(window);

            // Equal sorted arrays imply equal character frequencies.
            if (Arrays.equals(target, window)) {
                return true;
            }
        }

        return false;
    }
}
```

**Complexity analysis:**

Let:

- `n` = length of `s2`
- `k` = length of `s1`
- Time: \\(O(k\log k + (n-k+1)k\log k)\\), which simplifies to \\(O(nk\log k)\\).
- Space: \\(O(k)\\) for the temporary window array and sorted target array.

**Why not optimal?**

We repeatedly sort overlapping windows.

When the window moves one position, only two characters change:

- One character leaves.
- One character enters.

Sorting the entire window again is unnecessary work.

### **Approach 3: Sliding Window + Frequency Array**

This is the standard optimal solution.

**Core idea:**

Because the input contains only lowercase English letters, we can use an integer array of size 26.

Each position represents one character:

```
Index:  0  1  2  3  4 ... 25
Char:   a  b  c  d  e ...  z
```

For example:

```
s1 = "aabc"

Frequency:

a = 2
b = 1
c = 1
```

We maintain two frequency arrays:

- `s1Freq`: Character frequencies of `s1`.
- `windowFreq`: Character frequencies of the current window in `s2`.

Whenever the arrays match, we found a permutation.

#### **Java 24 implementation**

```java
class Solution {

    public boolean checkInclusion(String s1, String s2) {

        int k = s1.length();
        int n = s2.length();

        // A permutation cannot be longer than the string
        // in which we are searching.
        if (k > n) {
            return false;
        }

        // Only lowercase English letters are allowed.
        // Therefore, 26 positions are sufficient.
        int[] s1Freq = new int[26];
        int[] windowFreq = new int[26];

        // Step 1: Calculate character frequencies of s1.
        for (int i = 0; i < k; i++) {

            s1Freq[s1.charAt(i) - 'a']++;

            // Build the frequency array for the first
            // window of s2 simultaneously.
            windowFreq[s2.charAt(i) - 'a']++;
        }

        // Step 2: Check the initial window.
        if (matches(s1Freq, windowFreq)) {
            return true;
        }

        // Step 3: Slide the fixed-size window.
        for (int right = k; right < n; right++) {

            // The current window starts at right - k.
            // Remove the character that is leaving.
            char outgoing = s2.charAt(right - k);

            windowFreq[outgoing - 'a']--;

            // Add the new character entering the window.
            char incoming = s2.charAt(right);

            windowFreq[incoming - 'a']++;

            // Check whether the current window is
            // a permutation of s1.
            if (matches(s1Freq, windowFreq)) {
                return true;
            }
        }

        return false;
    }

    private boolean matches(int[] a, int[] b) {

        // Compare all 26 character frequencies.
        // Equal frequencies mean the two strings
        // contain exactly the same characters.
        for (int i = 0; i < 26; i++) {

            if (a[i] != b[i]) {
                return false;
            }
        }

        return true;
    }
}
```

#### **Dry run**

```
s1 = "ab"
s2 = "eidbaooo"
```

Target frequency:

```
a = 1
b = 1
```

Initial window:

```
Window = "ei"

a = 0
b = 0
e = 1
i = 1

Not a match.
```

Move the window:

| Window | Operation           | Match? |
| ------ | ------------------- | ------ |
| `ei`   | Initial window      | No     |
| `id`   | Remove `e`, add `d` | No     |
| `db`   | Remove `i`, add `b` | No     |
| `ba`   | Remove `d`, add `a` | Yes    |

We return `true` as soon as we find `"ba"`.

#### **Complexity analysis**

Let:

- `n` = length of `s2`.
- `k` = length of `s1`.
- `ALPHABET_SIZE = 26`.

**Time complexity:**

1. Building the two frequency arrays takes \\(O(k)\\).
2. There are at most \\(n-k\\) window movements.
3. Each movement performs:
   - One decrement: \\(O(1)\\).
   - One increment: \\(O(1)\\).
   - Frequency comparison: \\(O(26) = O(1)\\).

Total:

\\[ O(k + 26(n-k)) = O(n) \\]

**Space complexity:**

Two frequency arrays of size 26:

\\[ O(26) = O(1) \\]

This is the optimal solution for the given constraints.

### **Approach 4: Optimized Sliding Window using Match Count**

We can improve the frequency-array approach further.

In Approach 3, every window movement compares all 26 frequencies.

But what if we maintain a variable that tells us how many character frequencies currently match?

Instead of comparing all 26 positions repeatedly, we update this variable only when a character's frequency changes.

#### **Core intuition**

Initially, we have 26 characters.

Suppose:

```
s1Freq:
a = 1
b = 1

windowFreq:
a = 0
b = 0
```

For every character, we compare:

```
a: 1 != 0
b: 1 != 0
```

The remaining 24 characters match because both frequencies are zero.

Therefore:

```
matches = 24
```

When all 26 character frequencies match:

```
matches == 26
```

We have found a permutation.

#### **How to update matches?**

Suppose the outgoing character is `a`.

Before decrementing its frequency, check whether it was already matching.

- If it was matching, decrement `matches`.
- Decrement its frequency.
- If it matches again after decrementing, increment `matches`.

Apply the same logic when adding the incoming character.

#### **Java 24 implementation**

```java
class Solution {

    private static final int ALPHABET_SIZE = 26;

    public boolean checkInclusion(String s1, String s2) {

        int k = s1.length();
        int n = s2.length();

        // Impossible to find a permutation if s1 is longer.
        if (k > n) {
            return false;
        }

        int[] freq = new int[ALPHABET_SIZE];

        // Store the required character frequencies.
        for (int i = 0; i < k; i++) {
            freq[s1.charAt(i) - 'a']++;
        }

        // Subtract the frequencies of the initial window.
        // A zero value means that the frequencies match
        // for that particular character.
        for (int i = 0; i < k; i++) {
            freq[s2.charAt(i) - 'a']--;
        }

        // Initially count how many of the 26 characters
        // have equal frequencies in s1 and the window.
        int matches = 0;

        for (int count : freq) {
            if (count == 0) {
                matches++;
            }
        }

        // All 26 character frequencies match.
        if (matches == ALPHABET_SIZE) {
            return true;
        }

        // Start sliding the window.
        for (int right = k; right < n; right++) {

            // Character leaving the window.
            int outgoing = s2.charAt(right - k) - 'a';

            // Before modifying the frequency, remove its
            // previous contribution to the match count.
            if (freq[outgoing] == 0) {
                matches--;
            }

            // Removing a character from the window means
            // its difference from the target increases.
            freq[outgoing]++;

            // Check whether the frequency matches again.
            if (freq[outgoing] == 0) {
                matches++;
            }

            // Character entering the window.
            int incoming = s2.charAt(right) - 'a';

            // Remove the old contribution.
            if (freq[incoming] == 0) {
                matches--;
            }

            // Adding a character to the window decreases
            // its frequency difference from the target.
            freq[incoming]--;

            // Add its new contribution.
            if (freq[incoming] == 0) {
                matches++;
            }

            // All 26 character frequencies match.
            if (matches == ALPHABET_SIZE) {
                return true;
            }
        }

        return false;
    }
}
```

#### **Why does this work?**

Here, `freq[c]` represents:

```
requiredFrequency[c] - currentWindowFrequency[c]
```

Therefore:

```
freq[c] == 0
```

means that character's frequency matches.

We maintain the number of positions where this difference is zero.

A permutation exists exactly when all 26 differences are zero.

#### **Complexity analysis**

**Time complexity:**

- Building the frequency array: \\(O(k)\\).
- Calculating initial matches: \\(O(26)\\).
- Sliding the window: \\(O(n-k)\\).
- Each slide performs a constant number of operations.

Total:

\\[ O(k + 26 + n-k) = O(n) \\]

**Space complexity:**

One array of 26 integers:

\\[ O(26) = O(1) \\]

This avoids scanning all 26 frequencies after every window movement.

## **4. Edge cases to consider**

| Input                          | Expected | Reason                          |
| ------------------------------ | -------- | ------------------------------- |
| `s1 = "a"`, `s2 = "a"`         | `true`   | Exact match                     |
| `s1 = "a"`, `s2 = "b"`         | `false`  | Different characters            |
| `s1 = "ab"`, `s2 = "ba"`       | `true`   | Reverse permutation             |
| `s1 = "ab"`, `s2 = "eidbaooo"` | `true`   | Match in middle                 |
| `s1 = "ab"`, `s2 = "eidboaoo"` | `false`  | No valid permutation            |
| `s1 = "abc"`, `s2 = "ab"`      | `false`  | `s1` is longer                  |
| `s1 = "aabc"`, `s2 = "caba"`   | `true`   | Duplicate character frequencies |
| `s1 = "abc"`, `s2 = "bbbca"`   | `true`   | Match near the end              |

**Important:** Always handle duplicate characters correctly. Comparing sets of characters is insufficient.

For example:

```
s1 = "aab"
window = "abb"
```

Both contain the same distinct characters, but their frequencies differ.

Therefore, they are not permutations.

## **5. Interviewer follow-up questions**

**Q1. Why do we use a fixed-size sliding window?**

Because every permutation of `s1` has exactly the same length as `s1`. We never need to examine windows of other lengths.

**Q2. Why is a frequency array better than a HashMap?**

The input is restricted to lowercase English letters. A fixed-size array provides direct indexing, avoids hashing overhead, and uses constant space.

**Q3. Why can't we use a HashSet?**

A set only tracks whether a character exists, not how many times it occurs.

For example, `"aab"` and `"abb"` have the same distinct characters but different frequencies.

**Q4. Can we solve this using variable-size sliding window?**

A fixed-size window is more natural because the required substring length is already known.

A variable-size window would introduce unnecessary complexity.

**Q5. What if the input contains uppercase letters or arbitrary Unicode characters?**

We cannot safely use an array of size 26.

Alternatives include:

- `HashMap<Character, Integer>` for general UTF-16 code units.
- Code-point-based frequency maps for full Unicode code-point handling.

**Q6. Can we solve this without comparing all 26 frequencies each time?**

Yes. Maintain a `matches` counter, as demonstrated in Approach 4.

**Q7. What is the difference between LeetCode 567 and LeetCode 438 (Find All Anagrams in a String)?**

| Feature         | 567. Permutation in String | 438. Find All Anagrams |
| --------------- | -------------------------- | ---------------------- |
| Output          | Boolean                    | List of indices        |
| Goal            | Find any permutation       | Find every anagram     |
| Window size     | Fixed                      | Fixed                  |
| Frequency array | Yes                        | Yes                    |
| Early return    | Yes                        | No                     |

**Q8. What is the optimal time and space complexity?**

- Time: \\(O(n)\\), where `n` is the length of `s2`.
- Auxiliary space: \\(O(1)\\), because we use a fixed-size array of 26 integers.

## **6. Which solution should you present in an interview?**

| Approach                         | Time              | Space      | Recommendation               |
| -------------------------------- | ----------------- | ---------- | ---------------------------- |
| Generate permutations            | Factorial         | Factorial  | Avoid                        |
| Sorting + Sliding Window         | \\(O(nk\log k)\\) | \\(O(k)\\) | Improvement over brute force |
| Frequency Array + Sliding Window | \\(O(n)\\)        | \\(O(1)\\) | **Best interview solution**  |
| Match Count Optimization         | \\(O(n)\\)        | \\(O(1)\\) | Further optimization         |

### **My recommendation**

Present **Approach 3 first**.

It is:

- Easy to explain.
- Easy to implement.
- Efficient.
- Very difficult to get wrong.
- Optimal in asymptotic time and space complexity.

Then, if the interviewer asks whether you can avoid comparing all 26 frequencies after each window movement, introduce **Approach 4 (Match Count Optimization)**.

### **The key pattern to remember**

```
Permutation in String
        |
        v
Same character frequencies?
        |
        v
Fixed-size sliding window
        |
        v
Frequency array of size 26
        |
        v
Remove outgoing character
Add incoming character
        |
        v
Compare frequencies
        |
        v
Match found? Return true
```

**Interview takeaway:** Whenever a problem asks you to find an anagram or permutation of a string inside another string, immediately think:

**Fixed-size Sliding Window + Character Frequency Counting.**
