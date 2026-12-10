# **131. Palindrome Partitioning — Backtracking**

**Difficulty:** Medium\
**Pattern:** Backtracking + Recursion + Palindrome Checking

## **0. Simplify the problem statement**

We are given a string `s`.

We need to split the string into multiple contiguous substrings such that **every substring is a palindrome**.

We must return **all possible valid partitions**.

A palindrome is a string that reads the same forward and backward.

For example:

- `"a"` → palindrome
- `"aa"` → palindrome
- `"aba"` → palindrome
- `"abc"` → not a palindrome

**Example:**

```
Input: s = "aab"

Output:
[
    ["a", "a", "b"],
    ["aa", "b"]
]
```

Why only these two?

Possible ways to partition `"aab"`:

| Partition         | Valid? | Reason                      |
| ----------------- | ------ | --------------------------- |
| `["a", "a", "b"]` | Yes    | All are palindromes         |
| `["a", "ab"]`     | No     | `"ab"` is not a palindrome  |
| `["aa", "b"]`     | Yes    | Both are palindromes        |
| `["aab"]`         | No     | `"aab"` is not a palindrome |

Our goal is to explore all possible partitions and collect only valid ones.

## **1. Clarifying questions to ask the interviewer**

Before coding, clarify:

**Q1. Should we return all possible valid partitions or just the count?**

Why: Returning all partitions requires storing the actual combinations, not just counting them.

**Q2. Must every substring be contiguous?**

Why: A partition normally means splitting the original string without rearranging or skipping characters.

**Q3. Can the input contain uppercase letters, spaces, or special characters?**

Why: This determines whether palindrome comparison needs special normalization.

**Q4. What is the maximum input length?**

Why: The constraint `n <= 16` makes exponential backtracking practical.

For this problem, we can assume:

- All characters are lowercase English letters.
- Every character must belong to exactly one partition.
- The order of characters must remain unchanged.
- We need every valid partition.

## **2. Core intuition: Backtracking**

Think of the problem as making decisions about where to cut the string.

At every index, we have multiple choices:

1. Take one character.
2. Take two characters.
3. Take three characters.
4. Continue until the end of the string.

However, we only make a choice if the selected substring is a palindrome.

For `"aab"`:

```
                    ""
              /     |      \
            "a"    "aa"   "aab"
             |       |       |
            ...     "b"    Invalid
```

Let's explore the valid branches.

**Branch 1:**

```
"a" → "a" → "b"

["a", "a", "b"]
```

**Branch 2:**

```
"aa" → "b"

["aa", "b"]
```

Both are valid partitions.

### **The backtracking mental model**

At every recursive call:

- `start` tells us where the next substring should begin.
- Try every possible ending index.
- Check whether the substring is a palindrome.
- If yes, add it to our current partition.
- Recursively solve the remaining string.
- Undo the choice (backtrack).

The most important idea:

**We only move forward when the selected substring is a palindrome.**

## **3. Backtracking decision tree**

For `s = "aab"`:

\#chatgpt-mermaid-\_r_klk\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_klk\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_klk\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_klk\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_klk\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_klk\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_klk\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_klk\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_klk\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_klk\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_klk\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_klk\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_klk\_ p{margin:0;}#chatgpt-mermaid-\_r_klk\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_klk\_ .label text,#chatgpt-mermaid-\_r_klk\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ .node rect,#chatgpt-mermaid-\_r_klk\_ .node circle,#chatgpt-mermaid-\_r_klk\_ .node ellipse,#chatgpt-mermaid-\_r_klk\_ .node polygon,#chatgpt-mermaid-\_r_klk\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .rough-node .label text,#chatgpt-mermaid-\_r_klk\_ .node .label text,#chatgpt-mermaid-\_r_klk\_ .image-shape .label,#chatgpt-mermaid-\_r_klk\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_klk\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .rough-node .label,#chatgpt-mermaid-\_r_klk\_ .node .label,#chatgpt-mermaid-\_r_klk\_ .image-shape .label,#chatgpt-mermaid-\_r_klk\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_klk\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_klk\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_klk\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_klk\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_klk\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_klk\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_klk\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_klk\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_klk\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_klk\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_klk\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_klk\_ .icon-shape,#chatgpt-mermaid-\_r_klk\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_klk\_ .icon-shape p,#chatgpt-mermaid-\_r_klk\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_klk\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_klk\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_klk\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_klk\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_klk\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_klk\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_klk\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_klk\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_klk\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_klk\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_klk\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_klk\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_klk\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_klk\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_klk\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_klk\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .node rect,#chatgpt-mermaid-\_r_klk\_ .node circle,#chatgpt-mermaid-\_r_klk\_ .node ellipse,#chatgpt-mermaid-\_r_klk\_ .node polygon,#chatgpt-mermaid-\_r_klk\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_klk\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_klk\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_klk\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_klk\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_klk\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Start: index 0Choose 'a'Choose 'aa'Choose 'aab'Start: index 1Choose 'a'Choose 'ab' - InvalidChoose 'b'Add [a, a, b]Start: index 2Choose 'b'Add [aa, b]Invalid

Notice that `"ab"` and `"aab"` are rejected because they are not palindromes.

# **4. All possible solutions**

## **Approach 1: Brute Force — Generate all partitions, then validate**

### **Intuition**

Generate every possible way to split the string.

For each complete partition:

- Check whether every substring is a palindrome.
- If yes, add the partition to the answer.

For a string of length `n`, there are `n - 1` possible positions between characters where we can cut.

Each position has two choices:

- Cut.
- Don't cut.

Therefore, there are:

\\[ 2^{n-1} \\]

possible partitions.

### **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public List<List<String>> partition(String s) {

        List<List<String>> result = new ArrayList<>();

        generatePartitions(
            s,
            0,
            new ArrayList<>(),
            result
        );

        return result;
    }

    private void generatePartitions(
        String s,
        int start,
        List<String> current,
        List<List<String>> result
    ) {

        // If start reaches the string length, we have generated
        // one complete partition.
        //
        // At this point, validate whether every substring
        // in the partition is a palindrome.
        if (start == s.length()) {

            if (isValidPartition(current)) {

                // Create a copy because current is reused
                // and modified during backtracking.
                result.add(new ArrayList<>(current));
            }

            return;
        }

        // Try every possible ending position for the next substring.
        for (int end = start; end < s.length(); end++) {

            String substring = s.substring(start, end + 1);

            // Make a choice.
            current.add(substring);

            // Explore the remaining string.
            generatePartitions(
                s,
                end + 1,
                current,
                result
            );

            // Undo the choice.
            current.remove(current.size() - 1);
        }
    }

    private boolean isValidPartition(List<String> partition) {

        for (String str : partition) {

            if (!isPalindrome(str)) {
                return false;
            }
        }

        return true;
    }

    private boolean isPalindrome(String str) {

        int left = 0;
        int right = str.length() - 1;

        while (left < right) {

            if (str.charAt(left) != str.charAt(right)) {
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

Let `n` be the length of the string.

- Number of possible partitions: \\(2^{n-1}\\).
- Each partition contains at most `n` substrings.
- Validating a partition can take \\(O(n^2)\\) in the worst case because palindrome checks may repeatedly scan substrings.

**Time Complexity:**

\\[ O(2^n \cdot n^2) \\]

**Auxiliary Space Complexity:**

\\[ O(n) \\]

This is the recursion depth plus the current partition, excluding the output.

**Why is this not optimal?**

We generate invalid partitions completely before discovering that they are invalid.

We should reject invalid choices as early as possible.

That brings us to backtracking with pruning.

## **Approach 2: Backtracking with palindrome pruning (Optimal interview approach)**

### **Intuition**

Instead of generating every possible partition, check whether a substring is a palindrome before choosing it.

If it is not a palindrome, immediately skip that choice.

For `"aab"`:

At index `0`:

| Substring | Palindrome? | Action  |
| --------- | ----------- | ------- |
| `"a"`     | Yes         | Explore |
| `"aa"`    | Yes         | Explore |
| `"aab"`   | No          | Skip    |

This avoids exploring unnecessary recursive branches.

### **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public List<List<String>> partition(String s) {

        List<List<String>> result = new ArrayList<>();

        backtrack(
            s,
            0,
            new ArrayList<>(),
            result
        );

        return result;
    }

    private void backtrack(
        String s,
        int start,
        List<String> current,
        List<List<String>> result
    ) {

        // BASE CASE:
        //
        // When start == s.length(), we have successfully
        // partitioned the entire string.
        //
        // Every substring added to current is already
        // guaranteed to be a palindrome.
        if (start == s.length()) {

            // Store a snapshot because current will be
            // modified when recursion returns.
            result.add(new ArrayList<>(current));

            return;
        }

        // Try all possible substrings starting at index start.
        for (int end = start; end < s.length(); end++) {

            // Consider substring s[start ... end].
            //
            // If it is not a palindrome, there is no reason
            // to explore the remaining string using this choice.
            if (!isPalindrome(s, start, end)) {
                continue;
            }

            // STEP 1: CHOOSE
            //
            // Select the palindrome and add it to our partition.
            current.add(s.substring(start, end + 1));

            // STEP 2: EXPLORE
            //
            // Start the next partition immediately after end.
            //
            // end + 1 ensures:
            // - No character is skipped.
            // - No character is reused.
            // - Original character order is maintained.
            backtrack(
                s,
                end + 1,
                current,
                result
            );

            // STEP 3: UNCHOOSE (BACKTRACK)
            //
            // Remove the last selected substring.
            //
            // This allows us to explore another possible
            // ending position for the current substring.
            current.remove(current.size() - 1);
        }
    }

    private boolean isPalindrome(
        String s,
        int left,
        int right
    ) {

        // Two-pointer palindrome check.
        //
        // Compare characters from both ends and move inward.
        while (left < right) {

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

### **Dry run**

Input:

```
s = "aab"
```

Initially:

```
start = 0
current = []
```

**Iteration 1: Choose&#x20;**`"a"`

```
isPalindrome(0, 0) = true

current = ["a"]

backtrack(start = 1)
```

Now at index `1`.

**Choose&#x20;**`"a"`

```
isPalindrome(1, 1) = true

current = ["a", "a"]

backtrack(start = 2)
```

Now at index `2`.

**Choose&#x20;**`"b"`

```
isPalindrome(2, 2) = true

current = ["a", "a", "b"]

backtrack(start = 3)
```

We reached the end.

Add:

```
["a", "a", "b"]
```

Now recursion returns and backtracking happens:

```
current = ["a", "a"]
current = ["a"]
current = []
```

**Iteration 2: Choose&#x20;**`"aa"`

Back at index `0`.

```
isPalindrome(0, 1) = true

current = ["aa"]

backtrack(start = 2)
```

Choose `"b"`:

```
current = ["aa", "b"]
```

Reached the end.

Add:

```
["aa", "b"]
```

Final result:

```
[
    ["a", "a", "b"],
    ["aa", "b"]
]
```

### **Complexity analysis**

Let `n` be the length of the string.

**Time Complexity:**

Worst-case:

\\[ O(n \cdot 2^n) \\]

Explanation:

- There are \\(2^{n-1}\\) possible partitions.
- For each possible choice, palindrome checking takes up to \\(O(n)\\).
- Creating substrings and copying valid partitions also contribute to the total work.

More precisely, this is an output-sensitive exponential algorithm. In the worst case, when all characters are identical, the number of valid partitions is \\(2^{n-1}\\), and the total size of the returned output is \\(O(n \cdot 2^n)\\).

**Auxiliary Space Complexity:**

\\[ O(n) \\]

- Recursion depth: \\(O(n)\\).
- Current partition: \\(O(n)\\).
- No additional data structure for palindrome lookup.

Excluding the output space.

## **Approach 3: Optimal — Backtracking + Dynamic Programming (Palindrome Precomputation)**

This is the approach I would recommend presenting as the most optimized implementation.

### **Why introduce Dynamic Programming?**

Look at our previous solution.

Every time we check:

```
isPalindrome(s, start, end)
```

We compare characters again.

But the same substring might be checked multiple times during recursion.

Can we precompute whether every substring is a palindrome?

Yes!

We use a 2D boolean array:

```
boolean[][] palindrome;
```

Meaning:

```
palindrome[i][j] = true
```

if the substring `s[i...j]` is a palindrome.

### **DP recurrence**

A substring is a palindrome if:

1. Its first and last characters are equal.
2. The substring between them is also a palindrome.

Mathematically:

\\[ dp[i][j] = (s[i] == s[j]) \land dp[i+1][j-1] \\]

There are two important base cases:

**Case 1: Single character**

Every single character is a palindrome.

\\[ dp[i][i] = true \\]

**Case 2: Two characters**

Two characters form a palindrome if they are equal.

\\[ dp[i][i+1] = (s[i] == s[i+1]) \\]

For longer substrings, use the recurrence.

### **Example:&#x20;**`"aab"`

Our DP table will look like:

| i | j | Substring | Palindrome? |
| - | - | --------- | ----------- |
| 0 | 0 | `"a"`     | true        |
| 0 | 1 | `"aa"`    | true        |
| 0 | 2 | `"aab"`   | false       |
| 1 | 1 | `"a"`     | true        |
| 1 | 2 | `"ab"`    | false       |
| 2 | 2 | `"b"`     | true        |

Now palindrome checking becomes:

```
palindrome[start][end]
```

This takes \\(O(1)\\) time.

### **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public List<List<String>> partition(String s) {

        int n = s.length();

        // STEP 1: PRECOMPUTE PALINDROMES
        //
        // palindrome[i][j] tells us whether substring
        // s[i...j] is a palindrome.
        //
        // This avoids repeatedly checking the same substrings
        // during backtracking.
        boolean[][] palindrome = new boolean[n][n];

        buildPalindromeTable(s, palindrome);

        // STEP 2: BACKTRACKING
        //
        // Explore only substrings that are already known
        // to be palindromes.
        List<List<String>> result = new ArrayList<>();

        backtrack(
            s,
            0,
            palindrome,
            new ArrayList<>(),
            result
        );

        return result;
    }

    private void buildPalindromeTable(
        String s,
        boolean[][] palindrome
    ) {

        int n = s.length();

        // IMPORTANT:
        // We process substrings by increasing length.
        //
        // This guarantees that when we calculate
        // palindrome[i][j], the inner substring
        // palindrome[i + 1][j - 1] is already computed.

        for (int len = 1; len <= n; len++) {

            for (int i = 0; i + len <= n; i++) {

                int j = i + len - 1;

                // CASE 1: Single character.
                // Every single character is a palindrome.
                if (len == 1) {

                    palindrome[i][j] = true;
                }

                // CASE 2: Two characters.
                // Both characters must be equal.
                else if (len == 2) {

                    palindrome[i][j] =
                        s.charAt(i) == s.charAt(j);
                }

                // CASE 3: More than two characters.
                //
                // The outer characters must match,
                // and the inner substring must be a palindrome.
                else {

                    palindrome[i][j] =
                        s.charAt(i) == s.charAt(j)
                        && palindrome[i + 1][j - 1];
                }
            }
        }
    }

    private void backtrack(
        String s,
        int start,
        boolean[][] palindrome,
        List<String> current,
        List<List<String>> result
    ) {

        // BASE CASE:
        //
        // All characters have been included in our partition.
        //
        // Since we only selected palindromic substrings,
        // current is guaranteed to be valid.
        if (start == s.length()) {

            // Add a deep-enough copy of the current partition.
            //
            // ArrayList<String> copy is sufficient because
            // String objects are immutable.
            result.add(new ArrayList<>(current));

            return;
        }

        // Try every possible ending index.
        for (int end = start; end < s.length(); end++) {

            // O(1) palindrome lookup using precomputed DP.
            if (!palindrome[start][end]) {
                continue;
            }

            // CHOOSE:
            // Add the valid palindrome to the current partition.
            current.add(s.substring(start, end + 1));

            // EXPLORE:
            // Recursively partition the remaining suffix.
            backtrack(
                s,
                end + 1,
                palindrome,
                current,
                result
            );

            // UNCHOOSE:
            // Remove the last choice to explore other possibilities.
            current.remove(current.size() - 1);
        }
    }
}
```

### **Complexity analysis**

Let `n` be the length of the input string.

**1. DP preprocessing**

We visit every possible pair `(i, j)`.

There are:

\\[ \frac{n(n+1)}{2} \\]

possible substrings.

Each DP calculation takes constant time.

Therefore:

\\[ O(n^2) \\]

**2. Backtracking**

There are at most:

\\[ 2^{n-1} \\]

possible partitions.

Palindrome validation now takes \\(O(1)\\) per choice.

However, constructing substrings and copying valid partitions still takes time proportional to their lengths.

Worst-case total:

\\[ O(n \cdot 2^n) \\]

**Overall Time Complexity:**

\\[ \boxed{O(n^2 + n \cdot 2^n)} \\]

**Auxiliary Space Complexity:**

\\[ \boxed{O(n^2)} \\]

Breakdown:

| Component           | Space        |
| ------------------- | ------------ |
| DP palindrome table | \\(O(n^2)\\) |
| Recursion stack     | \\(O(n)\\)   |
| Current partition   | \\(O(n)\\)   |
| Result              | Excluded     |

Output space can itself be exponential:

\\[ O(n \cdot 2^n) \\]

when every substring is a palindrome, such as `"aaaaaaaa"`.

# **5. Comparison of all approaches**

| Approach                        | Time Complexity            | Auxiliary Space | Main drawback                |
| ------------------------------- | -------------------------- | --------------- | ---------------------------- |
| Brute Force                     | \\(O(n^2 \cdot 2^n)\\)     | \\(O(n)\\)      | Generates invalid partitions |
| Backtracking + palindrome check | \\(O(n \cdot 2^n)\\)       | \\(O(n)\\)      | Rechecks palindromes         |
| Backtracking + DP               | \\(O(n^2 + n \cdot 2^n)\\) | \\(O(n^2)\\)    | Uses additional DP memory    |

**My interview recommendation:**

Present Approach 2 first because it demonstrates the backtracking pattern clearly.

Then optimize it using Approach 3.

The DP + Backtracking approach is the strongest implementation because palindrome checks become \\(O(1)\\).

# **6. Important edge cases**

| Input   | Expected output              | Reason                                       |
| ------- | ---------------------------- | -------------------------------------------- |
| `"a"`   | `[["a"]]`                    | Single character                             |
| `"aa"`  | `[["a","a"],["aa"]]`         | Both individual and combined are palindromes |
| `"ab"`  | `[["a","b"]]`                | Combined string is not palindrome            |
| `"aaa"` | 4 partitions                 | Every possible substring is palindrome       |
| `"abc"` | `[["a","b","c"]]`            | No longer palindrome exists                  |
| `"aab"` | `[["a","a","b"],["aa","b"]]` | Standard example                             |

### **Interesting edge case:&#x20;**`"aaa"`

Output:

```
[
    ["a", "a", "a"],
    ["a", "aa"],
    ["aa", "a"],
    ["aaa"]
]
```

There are:

\\[ 2^{3-1} = 4 \\]

possible partitions.

Since every substring is a palindrome, all partitions are valid.

This is also a useful example to explain why the problem has exponential output complexity.

# **7. Interviewer follow-up questions**

### **Q1. Why do we need backtracking?**

Because we need to explore all possible valid partitions.

A greedy approach that always chooses the longest palindrome would miss other valid answers.

For `"aab"`:

- Choosing `"aa"` gives `["aa", "b"]`.
- Choosing `"a"` gives `["a", "a", "b"]`.

Both must be returned.

### **Q2. Why do we use&#x20;**`end + 1`**&#x20;in recursion?**

Because the selected substring is:

```
s.substring(start, end + 1)
```

Java's substring end index is exclusive.

Therefore, the next unprocessed character is at index `end + 1`.

This ensures:

- No overlapping substrings.
- No skipped characters.
- Original order is maintained.

### **Q3. Why do we remove the last element?**

```
current.remove(current.size() - 1);
```

This is the undo operation.

Suppose we select `"a"` first.

We explore all possible partitions starting with `"a"`.

Once that exploration finishes, we remove `"a"` so we can try `"aa"`.

Without this operation, previous choices would incorrectly affect subsequent branches.

### **Q4. Why do we copy&#x20;**`current`**&#x20;when adding it to the result?**

```
result.add(new ArrayList<>(current));
```

Because `current` is a mutable list reused throughout recursion.

If we directly add it:

```
result.add(current);
```

all result entries would reference the same list.

When backtracking modifies that list, previously stored answers would also change.

Creating a copy prevents this problem.

### **Q5. Can we optimize palindrome checking without DP?**

Yes.

We can use two pointers to check a substring in \\(O(n)\\).

That is Approach 2.

Alternatively, we can expand around centers or use Manacher's algorithm for more advanced palindrome preprocessing, but the \\(O(n^2)\\) DP table is simpler and very effective for this problem.

### **Q6. Can we solve this using pure Dynamic Programming?**

We can use DP to determine whether substrings are palindromes.

However, the problem asks for all possible partitions, not just whether a valid partition exists or how many exist.

Therefore, we still need backtracking (or an equivalent enumeration mechanism) to construct every answer.

### **Q7. What happens if all characters are identical?**

For example:

```
s = "aaaa"
```

Every substring is a palindrome.

The number of valid partitions is:

\\[ 2^{n-1} \\]

This is the worst case for the number of generated answers.

No algorithm can avoid the cost of producing all these answers.

### **Q8. Why is DP + Backtracking better than memoization alone?**

Memoization can avoid repeating computations, but we still need to enumerate every valid partition.

The palindrome DP table specifically eliminates repeated palindrome checks.

Backtracking handles the actual construction of the answers.

They solve two different parts of the problem.

# **8. Final interview takeaway**

Remember this reusable pattern:

```
Backtracking:
    1. Start from an index.
    2. Try every possible next choice.
    3. Validate the choice.
    4. Choose.
    5. Explore recursively.
    6. Undo the choice.
```

For Palindrome Partitioning:

```
Choice      = Select a substring
Validation  = Is it a palindrome?
Explore     = Partition the remaining suffix
Backtrack   = Remove the selected substring
Base case   = Reached the end of the string
```

**The key insight:** This is fundamentally a backtracking problem. Dynamic Programming is an optimization that makes palindrome validation faster.

If you remember one thing for the interview, remember:

**Choose → Explore → Unchoose**, and only explore valid palindrome substrings.
